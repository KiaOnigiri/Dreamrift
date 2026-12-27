package com.windykindy49.dreamrift.hotel.entity;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.hotel.Cloakroom;
import com.windykindy49.dreamrift.hotel.Found;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelEntities;
import com.windykindy49.dreamrift.hotel.HotelGuest;
import com.windykindy49.dreamrift.hotel.HotelItems;
import com.windykindy49.dreamrift.hotel.HotelScreens;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.Stash;
import com.windykindy49.dreamrift.hotel.Stay;
import com.windykindy49.dreamrift.hotel.Tremble;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModTags;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ai.NoPenaltyTargeting;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * A bellhop: three suitcases one on another, on thin legs, a cap on top; from the crack under the uppermost lid a pair of eyes looks out. He runs up
 * and holds out a hand. Given a tip he carries things and shows where something is hidden; given nothing he snatches one thing and runs.
 */
public class BellhopEntity extends HotelStaff {
    /** What he is about: standing idle; running up to a guest; holding out a hand; carrying for a guest; pointing at a hiding place; running off with something; bowing before he goes; bringing something; standing before a door with it. */
    public static final int IDLE = 0, COMES = 1, ASKS = 2, CARRIES = 3, POINTS = 4, RUNS = 5, BOWS = 6, SERVES = 7, WAITS = 8, LURKS = 9, TRIPS = 10;
    /** How long he waits with his hand out, and how long he runs, in ticks. */
    public static int PATIENCE = 140, RUN = 400;
    private static final TrackedData<Integer> STATE = DataTracker.registerData(BellhopEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<ItemStack> HOLDS = DataTracker.registerData(BellhopEntity.class, TrackedDataHandlerRegistry.ITEM_STACK);

    /** Whether one who passes for luggage has an eye open. */
    private static final TrackedData<Boolean> PEEKS = DataTracker.registerData(BellhopEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private Room lair;
    private int near;
    private UUID guest;
    private int since;
    private boolean lesson;
    /** He stands behind a door with a supper: whoever sent him takes him away again. */
    private boolean sent;
    private BlockPos shows;
    private Room shownIn;
    private final SimpleInventory bag = new SimpleInventory(9);
    /** For the eyes: ticks in the present state. */
    public int stateAge;
    /** And how far he has got up from among the luggage: 0 stands on the floor and is shut, 1 is on his feet and looks out. */
    public float stood = 1.0F, stoodBefore = 1.0F;
    private int stateSeen;

    public BellhopEntity(EntityType<? extends BellhopEntity> type, World world) {
        super(type, world);
        this.setStepHeight(1.0F);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(STATE, IDLE);
        this.dataTracker.startTracking(HOLDS, ItemStack.EMPTY);
        this.dataTracker.startTracking(PEEKS, true);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(5, new net.minecraft.entity.ai.goal.WanderAroundGoal(this, 0.7) {
            @Override
            public boolean canStart() {
                return BellhopEntity.this.state() == IDLE && super.canStart();
            }
        });
        this.goalSelector.add(6, new net.minecraft.entity.ai.goal.LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
    }

    public int state() {
        return this.dataTracker.get(STATE);
    }

    private void state(int state) {
        this.dataTracker.set(STATE, state);
        this.since = 0;
    }

    /** What he holds up for all to see: what he took, or what he brings. */
    public ItemStack holds() {
        return this.dataTracker.get(HOLDS);
    }

    /** Whether what he holds is a supper on a tray: that is not held up, but held out. */
    public boolean serving() {
        return this.holds().isOf(HotelItems.SUPPER);
    }

    // ------------------------------------------------------------------------------------------------ what he is told

    /** Comes for a tip. At a first meeting he gives back what he took by himself. */
    public void come(Lodger l, boolean lesson) {
        this.guest = l.id;
        this.lesson = lesson;
        this.state(COMES);
        this.playSound(HotelSounds.BELLHOP_LOCKS, 1.0F, 1.0F);
    }

    /** Stands about in a room and passes for luggage. */
    public void lurk(Room room) {
        this.lair = room;
        this.dataTracker.set(PEEKS, false);
        this.state(LURKS);
    }

    /** The hall of the master, if he has rung for him. Whoever tips him there has somebody who knows where the key of that case is kept. */
    private com.windykindy49.dreamrift.hotel.room.Fight hall;

    public void hall(com.windykindy49.dreamrift.hotel.room.Fight hall) {
        this.hall = hall;
    }

    private void trip() {
        com.windykindy49.dreamrift.hotel.entity.ManagerEntity boss = this.hall == null ? null : this.hall.boss();
        if (boss == null || this.since > 200) {
            this.vanish();
            return;
        }
        this.go(boss.getPos(), 1.7);
        if (this.squaredDistanceTo(boss) < 6.5) {
            this.playSound(HotelSounds.BELLHOP_GRABS, 1.4F, 1.0F);
            this.hall.felled();
            this.state(BOWS);
        }
    }

    /** Whether his eyes are to be seen under the lid. */
    public boolean peeks() {
        return this.state() != LURKS || this.dataTracker.get(PEEKS);
    }

    /** Closer, while nobody looks; and when he is close enough, a hand. */
    private void creep() {
        if (this.lair == null || this.lair.closed()) {
            this.discard();
            return;
        }
        Lodger to = null;
        boolean seen = false;
        for (Lodger l : this.lair.here()) {
            ServerPlayerEntity p = l.player();
            if (l.crossing() || p.isSpectator() || p.isCreative()) {
                continue;
            }
            seen |= com.windykindy49.dreamrift.hotel.Unseen.sees(p, this.getBoundingBox()) && p.canSee(this);
            // (whoever has one of them carry for them is let be by the rest)
            if (of(l).isEmpty() && !com.windykindy49.dreamrift.hotel.waking.Livery.whole(p) && (to == null || p.squaredDistanceTo(this) < to.player().squaredDistanceTo(this))) {
                to = l;
            }
        }
        if (seen || to == null || to.player().squaredDistanceTo(this) > 400.0) {
            this.near = 0;
            this.getNavigation().stop();
            this.setVelocity(0.0, this.getVelocity().y, 0.0);
            if (this.dataTracker.get(PEEKS)) {
                this.dataTracker.set(PEEKS, false);
                if (seen) {
                    this.playSound(HotelSounds.SUITCASE_CLOSES, 0.35F, 1.5F);
                }
            }
            return;
        }
        ServerPlayerEntity p = to.player();
        this.dataTracker.set(PEEKS, true);
        double d = this.squaredDistanceTo(p);
        if (this.age % (d < 20.0 ? 16 : 34) == 0) {
            this.playSound(HotelSounds.BELLHOP_LOCKS, d < 20.0 ? 0.8F : 0.35F, 1.1F);
        }
        if (d > 4.4 || !this.canSee(p)) {
            this.near = 0;
            this.go(p.getPos(), 0.62);
            return;
        }
        this.getNavigation().stop();
        this.face(p.getPos(), 20.0F);
        if (++this.near == 1) {
            // there is time to turn round
            this.playSound(HotelSounds.BELLHOP_LOCKS, 1.0F, 0.8F);
            Tremble.fright(to, 6.0F);
        } else if (this.near > 26) {
            this.guest = p.getUuid();
            this.snatch(p);
        }
    }

    /** Brings somebody a thing of their own out of the cloakroom, in whatever dream they are. */
    public void serve(ServerPlayerEntity to, ItemStack stack) {
        this.guest = to.getUuid();
        this.dataTracker.set(HOLDS, stack.copy());
        this.state(SERVES);
        this.playSound(HotelSounds.BELLHOP_LOCKS, 1.0F, 1.0F);
    }

    /** Stands before a door with a supper until it is opened. */
    public void await(ServerPlayerEntity to, ItemStack stack) {
        this.guest = to.getUuid();
        this.sent = true;
        this.dataTracker.set(HOLDS, stack);
        this.state(WAITS);
        this.playSound(HotelSounds.BELLHOP_LOCKS, 0.7F, 1.1F);
    }

    /** It is opened. */
    public void opened(ServerPlayerEntity to) {
        this.guest = to.getUuid();
        this.state(SERVES);
        this.playSound(HotelSounds.BELLHOP_LOCKS, 0.8F, 1.3F);
    }

    /** Whether he has given it, and has bowed. */
    public boolean bowed() {
        return this.state() == BOWS && this.since > 32;
    }

    /** Goes, with whatever he has brought. */
    public void leave() {
        this.dataTracker.set(HOLDS, ItemStack.EMPTY);
        this.discard();
    }

    private ServerPlayerEntity guest() {
        return this.guest == null || this.getServer() == null ? null : this.getServer().getPlayerManager().getPlayer(this.guest);
    }

    // ------------------------------------------------------------------------------------------------ what he does

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            if (this.state() != this.stateSeen) {
                this.stateSeen = this.state();
                this.stateAge = 0;
            } else {
                this.stateAge++;
            }
            // up on his feet with a look round, or down among the cases with his lid shut
            this.stoodBefore = this.stood;
            this.stood = MathHelper.clamp(this.stood + (this.peeks() ? 0.34F : -0.5F), 0.0F, 1.0F);
            return;
        }
        if (this.frozen()) {
            this.getNavigation().stop();
            this.setVelocity(0.0, this.getVelocity().y, 0.0);
            return;
        }
        this.since++;
        ServerPlayerEntity p = this.guest();
        int st = this.state();
        if (st == LURKS) {
            this.creep();
            return;
        }
        if (st == TRIPS) {
            this.trip();
            return;
        }
        if (st != IDLE && st != BOWS && (p == null || p.getWorld() != this.getWorld())) {
            // the one he was here for is gone
            this.vanish();
            return;
        }
        if (this.getVelocity().horizontalLengthSquared() > 0.004 && this.age % (st == RUNS ? 4 : 6) == 0) {
            this.playSound(HotelSounds.BELLHOP_STEPS, st == RUNS ? 0.9F : 0.6F, 0.9F + this.random.nextFloat() * 0.2F);
        }
        switch (st) {
            case COMES -> {
                this.getLookControl().lookAt(p);
                if (this.squaredDistanceTo(p) < 6.8 && this.canSee(p)) {
                    this.getNavigation().stop();
                    this.state(ASKS);
                    this.playSound(HotelSounds.BELLHOP_LOCKS, 0.8F, 1.2F);
                    com.windykindy49.dreamrift.hotel.room.Staff.met(p, "bellhop");
                    if (com.windykindy49.dreamrift.hotel.waking.Livery.whole(p)) {
                        // of one of the house's own nothing is asked: he takes orders
                        Hotel.grant(p, "one_of_us");
                        this.playSound(HotelSounds.BELLHOP_PLEASED, 1.0F, 1.0F);
                        this.shownIn = null;
                        this.state(CARRIES);
                    }
                } else {
                    this.go(p.getPos(), 1.15);
                    if (this.since > 160) {
                        this.beside(p);
                    }
                }
            }
            case ASKS -> {
                int patience = com.windykindy49.dreamrift.hotel.Further.patience(PATIENCE, this);
                this.face(p.getPos(), 20.0F);
                if (this.squaredDistanceTo(p) > 12.0) {
                    this.go(p.getPos(), 1.0);
                } else {
                    this.getNavigation().stop();
                }
                // he drums on his lid when he has waited for half his time, and louder just before he has had enough
                if (this.since == patience / 2 || this.since == patience * 4 / 5) {
                    this.playSound(HotelSounds.BELLHOP_LOCKS, 1.0F, 0.8F);
                }
                if (this.since > patience) {
                    this.snatch(p);
                }
            }
            case CARRIES -> this.carry(p);
            case POINTS -> {
                Lodger l = Stay.lodger(p);
                // (whoever goes on without looking is not waited for)
                if (this.shows == null || this.since > 160 || l != null && l.room != null && l.room != this.shownIn) {
                    this.state(CARRIES);
                } else {
                    Vec3d at = this.shows.toCenterPos();
                    if (this.squaredDistanceTo(at) > 3.2) {
                        this.go(at, 1.1);
                    } else {
                        this.getNavigation().stop();
                        this.face(at, 20.0F);
                        if (this.since % 24 == 0) {
                            this.playSound(HotelSounds.BELLHOP_LOCKS, 0.6F, 1.4F);
                            ((ServerWorld)this.getWorld()).spawnParticles(ModParticles.DREAM_DUST, at.x, at.y + 0.5, at.z, 5, 0.3, 0.3, 0.3, 0.0);
                        }
                    }
                }
            }
            case RUNS -> {
                if (this.getNavigation().isIdle() || this.since % 20 == 0) {
                    Vec3d away = NoPenaltyTargeting.findFrom(this, 9, 3, p.getPos());
                    if (away != null) {
                        this.getNavigation().startMovingTo(away.x, away.y, away.z, 1.35);
                    }
                }
                if (this.lesson && this.since > 100) {
                    // the first time it was only to show how it is
                    this.caught(p, false);
                } else if (this.since > RUN) {
                    this.lose();
                }
            }
            case BOWS -> {
                this.getNavigation().stop();
                if (this.since > 34 && !this.sent) {
                    this.vanish();
                }
            }
            case SERVES -> {
                this.getLookControl().lookAt(p);
                // (out of a doorway he holds it out from where he stands: he is too broad for it with the leaf open)
                if (this.squaredDistanceTo(p) < (this.sent ? 30.0 : 5.0)) {
                    this.getNavigation().stop();
                    this.face(p.getPos(), 30.0F);
                    if (this.since > 20) {
                        this.handOver(p);
                    }
                } else if (this.sent && this.since < 160) {
                    this.getNavigation().stop();
                    this.face(p.getPos(), 20.0F);
                    if (this.since % 40 == 30) {
                        this.playSound(HotelSounds.BELLHOP_LOCKS, 0.9F, 1.2F);
                    }
                } else {
                    this.go(p.getPos(), 1.3);
                    if (this.since > 120) {
                        this.beside(p);
                    }
                }
            }
            case WAITS -> {
                this.getNavigation().stop();
                this.face(this.getPos().add(0.0, 0.0, 2.0), 180.0F);
            }
            default -> {
            }
        }
    }

    private void handOver(ServerPlayerEntity p) {
        ItemStack stack = this.holds();
        this.dataTracker.set(HOLDS, ItemStack.EMPTY);
        this.toss(p, stack);
        this.playSound(HotelSounds.BELLHOP_PLEASED, 1.0F, 1.0F);
        this.state(BOWS);
    }

    private void go(Vec3d to, double speed) {
        if (this.getNavigation().isIdle() || this.age % 8 == 0) {
            this.getNavigation().startMovingTo(to.x, to.y, to.z, speed);
        }
    }

    /** Out of breath, he is suddenly there. */
    private void beside(PlayerEntity p) {
        Vec3d back = Vec3d.fromPolar(0.0F, p.getYaw()).multiply(-1.3);
        this.puff();
        this.refreshPositionAndAngles(p.getX() + back.x, p.getY(), p.getZ() + back.z, p.getYaw(), 0.0F);
        this.since = 0;
    }

    private void puff() {
        if (this.getWorld() instanceof ServerWorld w) {
            w.spawnParticles(net.minecraft.particle.ParticleTypes.POOF, this.getX(), this.getBodyY(0.5), this.getZ(), 10, 0.3, 0.5, 0.3, 0.01);
        }
    }

    public void vanish() {
        this.puff();
        this.discard();
    }

    // ---- carrying

    private static List<? extends BellhopEntity> of(Lodger l) {
        return l.stay.world.getEntitiesByType(HotelEntities.BELLHOP, e -> e.isAlive() && l.id.equals(e.guest) && (e.state() == CARRIES || e.state() == POINTS));
    }

    /** A guest has been taken from one place to quite another: whoever carries for them comes out of the same curtain. */
    public static void along(Lodger l) {
        ServerPlayerEntity p = l.player();
        for (BellhopEntity b : of(l)) {
            b.state(CARRIES);
            b.beside(p);
        }
    }

    /** The guest leaves the hotel in good order: what is being carried for them goes to the cloakroom first. */
    public static void handIn(Lodger l) {
        ServerPlayerEntity p = l.player();
        for (BellhopEntity b : of(l)) {
            b.setDown(p);
            b.vanish();
        }
    }

    private void carry(ServerPlayerEntity p) {
        Lodger l = Stay.lodger(p);
        Room r = l == null ? null : l.room;
        if (r != null && r.lane == null) {
            // the lobby or a landing: he runs up to the desk and sets everything down in the cloakroom behind it
            Room.Place desk = r.spot("porter");
            Vec3d at = desk == null ? p.getPos() : Vec3d.ofBottomCenter(desk.pos().offset(desk.facing(), 3));
            if (this.squaredDistanceTo(at) > 3.0 && this.since < 200) {
                this.go(at, 1.35);
                return;
            }
            this.getNavigation().stop();
            if (desk != null) {
                this.face(desk.floor(), 180.0F);
            }
            this.setDown(p);
            this.playSound(HotelSounds.BELLHOP_PLEASED, 1.0F, 1.0F);
            this.state(BOWS);
            return;
        }
        double d = this.squaredDistanceTo(p);
        if (d > 196.0 || r != null && !r.contains(this.getPos()) && this.since > 60 && d > 25.0) {
            this.beside(p);
        } else if (d > 9.0) {
            this.go(p.getPos(), d > 49.0 ? 1.4 : 1.1);
        } else if (d < 5.0) {
            this.getNavigation().stop();
            this.face(p.getPos(), 12.0F);
        }
        if (r != null && r != this.shownIn && r.contains(this.getPos())) {
            this.shownIn = r;
            for (Stash s : r.stashes.values()) {
                if (!s.opened && !s.items.isEmpty()) {
                    // he knows the house, and what he shows is worth the walk
                    if (!s.hasKey()) {
                        s.items.addAll(Stash.roll(r, "tip"));
                    }
                    this.shows = s.pos;
                    this.state(POINTS);
                    return;
                }
            }
        }
    }

    private void setDown(ServerPlayerEntity p) {
        HotelGuest g = HotelGuest.of(p);
        List<ItemStack> store = new ArrayList<>(g.store());
        for (int i = 0; i < this.bag.size(); i++) {
            ItemStack s = this.bag.removeStack(i);
            if (s.isEmpty()) {
                continue;
            }
            boolean put = false;
            if (!s.isIn(Found.STAYS)) {
                for (int j = 0; j < Cloakroom.places(g) && !put; j++) {
                    if (store.get(j).isEmpty()) {
                        store.set(j, Found.own(s));
                        put = true;
                    }
                }
            }
            if (!put && !p.getInventory().insertStack(s)) {
                p.dropItem(s, false);
            }
        }
        g.setStore(store);
    }

    // ---- taking

    private void snatch(ServerPlayerEntity p) {
        List<Integer> can = new ArrayList<>();
        for (int i = 0; i < p.getInventory().main.size(); i++) {
            ItemStack s = p.getInventory().main.get(i);
            if (!s.isEmpty() && !s.isIn(ModTags.CROSSES_LAYERS) && !s.isOf(HotelItems.KEY) && !s.isOf(HotelItems.CARD)) {
                can.add(i);
            }
        }
        if (can.isEmpty() || p.isCreative()) {
            this.playSound(HotelSounds.BELLHOP_LOCKS, 1.0F, 0.7F);
            this.state(BOWS);
            return;
        }
        int slot = can.get(this.random.nextInt(can.size()));
        ItemStack s = p.getInventory().main.get(slot);
        p.getInventory().main.set(slot, ItemStack.EMPTY);
        this.dataTracker.set(HOLDS, s);
        this.playSound(HotelSounds.BELLHOP_GRABS, 1.2F, 1.0F);
        this.state(RUNS);
        Lodger l = Stay.lodger(p);
        if (l != null) {
            Tremble.fright(l, 12.0F);
        }
    }

    /** Caught up with: he gives it back, and something for the trouble. */
    private void caught(ServerPlayerEntity p, boolean bonus) {
        ItemStack s = this.holds();
        this.dataTracker.set(HOLDS, ItemStack.EMPTY);
        this.toss(p, s);
        Stay stay = this.stay();
        if (bonus && stay != null) {
            this.toss(p, Found.mark(new ItemStack(HotelItems.TIP, 2 + this.random.nextInt(2)), stay));
            Hotel.grant(p, "caught_bellhop");
        }
        this.playSound(HotelSounds.BELLHOP_PLEASED, 1.0F, 0.9F);
        this.state(BOWS);
    }

    /** He got away with it: it can be had back from the lost and found. */
    private void lose() {
        ItemStack s = this.holds();
        this.dataTracker.set(HOLDS, ItemStack.EMPTY);
        this.toLost(List.of(s));
        this.vanish();
    }

    private void toss(ServerPlayerEntity p, ItemStack s) {
        if (s.isEmpty()) {
            return;
        }
        Vec3d v = p.getPos().add(0.0, 0.6, 0.0).subtract(this.getPos().add(0.0, 1.0, 0.0)).multiply(0.14);
        ItemEntity e = new ItemEntity(this.getWorld(), this.getX(), this.getY() + 1.0, this.getZ(), s, v.x, 0.18, v.z);
        e.setPickupDelay(6);
        e.setNeverDespawn();
        this.getWorld().spawnEntity(e);
    }

    /** Things of a guest who is not there to take them. */
    private void toLost(List<ItemStack> stacks) {
        Dreamer d = this.guest == null || this.getServer() == null ? null : DreamerState.peek(this.getServer(), this.guest);
        if (d == null) {
            return;
        }
        HotelGuest g = HotelGuest.of(d);
        List<ItemStack> lost = new ArrayList<>(g.lost());
        for (ItemStack s : stacks) {
            if (s.isEmpty() || s.isIn(Found.STAYS)) {
                continue;
            }
            Found.own(s);
            for (int i = 0; i < lost.size(); i++) {
                if (lost.get(i).isEmpty()) {
                    lost.set(i, s.copy());
                    break;
                }
            }
        }
        g.setLost(lost);
        DreamerState.of(this.getServer()).markDirty();
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!this.getWorld().isClient() && !this.isRemoved() && reason.shouldDestroy()) {
            ItemStack held = this.holds();
            if (!held.isEmpty() && !this.sent) {
                if (this.state() == SERVES) {
                    this.backToStore(held);
                } else {
                    this.toLost(List.of(held));
                }
                this.dataTracker.set(HOLDS, ItemStack.EMPTY);
            }
            List<ItemStack> rest = new ArrayList<>();
            for (int i = 0; i < this.bag.size(); i++) {
                rest.add(this.bag.removeStack(i));
            }
            this.toLost(rest);
        }
        super.remove(reason);
    }

    /** What could not be handed over goes back on its hook, and the errand does not count. */
    private void backToStore(ItemStack s) {
        Dreamer d = this.guest == null || this.getServer() == null ? null : DreamerState.peek(this.getServer(), this.guest);
        if (d == null) {
            return;
        }
        HotelGuest g = HotelGuest.of(d);
        List<ItemStack> store = new ArrayList<>(g.store());
        for (int i = 0; i < Cloakroom.places(g); i++) {
            if (store.get(i).isEmpty()) {
                store.set(i, s.copy());
                g.setStore(store);
                g.setServed(-1L);
                DreamerState.of(this.getServer()).markDirty();
                return;
            }
        }
        this.toLost(List.of(s));
    }

    // ------------------------------------------------------------------------------------------------ hands laid on him

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) {
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity p) {
            boolean his = p.getUuid().equals(this.guest);
            switch (this.state()) {
                case COMES, ASKS, LURKS -> {
                    if (this.onDuty() && HotelScreens.pay(p, 1)) {
                        this.guest = p.getUuid();
                        this.playSound(HotelSounds.BELLHOP_PLEASED, 1.0F, 1.0F);
                        this.state(this.hall != null ? TRIPS : CARRIES);
                        this.shownIn = null;
                        Hotel.grant(p, "tipped");
                        Hotel.learn(p, "hotel_tips");
                    } else {
                        this.playSound(HotelSounds.BELLHOP_LOCKS, 0.8F, 0.75F);
                        p.sendMessage(Text.translatable("message.dreamrift.hotel.poor"), true);
                    }
                }
                case CARRIES, POINTS -> {
                    if (his) {
                        p.openHandledScreen(new SimpleNamedScreenHandlerFactory((id, inv, who) -> new GenericContainerScreenHandler(ScreenHandlerType.GENERIC_9X1, id, inv, this.bag, 1),
                            Text.translatable("screen.dreamrift.hotel_bag")));
                        this.playSound(HotelSounds.SUITCASE_OPENS, 0.8F, 1.0F);
                    }
                }
                case RUNS -> this.caught(p, !this.lesson);
                case SERVES -> {
                    if (his) {
                        this.handOver(p);
                    }
                }
                case IDLE -> this.playSound(HotelSounds.BELLHOP_LOCKS, 0.8F, 1.0F);
                default -> {
                }
            }
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    @Override
    public boolean handleAttack(Entity attacker) {
        if (attacker instanceof ServerPlayerEntity p && this.state() == RUNS && this.onDuty()) {
            this.caught(p, !this.lesson);
            return true;
        }
        return this.state() != IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return HotelSounds.BELLHOP_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return HotelSounds.BELLHOP_HURT;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound n) {
        super.writeCustomDataToNbt(n);
        n.putInt("State", this.state());
        if (this.guest != null) {
            n.putUuid("Guest", this.guest);
        }
        n.put("Holds", this.holds().writeNbt(new NbtCompound()));
        DefaultedList<ItemStack> list = DefaultedList.ofSize(9, ItemStack.EMPTY);
        for (int i = 0; i < 9; i++) {
            list.set(i, this.bag.getStack(i));
        }
        Inventories.writeNbt(n, list);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound n) {
        super.readCustomDataFromNbt(n);
        this.dataTracker.set(STATE, n.getInt("State"));
        if (n.containsUuid("Guest")) {
            this.guest = n.getUuid("Guest");
        }
        this.dataTracker.set(HOLDS, ItemStack.fromNbt(n.getCompound("Holds")));
        DefaultedList<ItemStack> list = DefaultedList.ofSize(9, ItemStack.EMPTY);
        Inventories.readNbt(n, list);
        for (int i = 0; i < 9; i++) {
            this.bag.setStack(i, list.get(i));
        }
    }

    /** Whether he is still on an errand for somebody who dreams. */
    boolean busy() {
        ServerPlayerEntity p = this.guest();
        return p != null && SleepManager.isDreaming(p);
    }

    public UUID guestId() {
        return this.guest;
    }
}
