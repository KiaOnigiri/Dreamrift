package com.windykindy49.dreamrift.hotel.entity;

import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.hotel.Found;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelItems;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.Tremble;
import com.windykindy49.dreamrift.hotel.block.Furniture;
import com.windykindy49.dreamrift.hotel.waking.Livery;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The Matron: nearly three blocks of wet sheets, a pillowcase drawn smooth where a face would be, and at her belt the keys of the whole house, which are heard two rooms off. After lights out
 * everybody sleeps. Whoever lies and does not stir has a sweet put on the pillow; whoever does not is put to bed, and tucked in so tightly that they wake.
 */
public class MatronEntity extends HotelStaff {
    /** On her rounds; bent over somebody who sleeps; she has heard something; she has found somebody up; she tucks them in; she wags a finger; she goes. */
    public static final int WALKS = 0, BENDS = 1, LISTENS = 2, FINDS = 3, TUCKS = 4, SCOLDS = 5, GOES = 6;
    /** For how long one may still get into bed when she has seen that one is not in it, in ticks. */
    public static int MERCY = 34;
    /** By how many degrees one may move one's head under her eyes before she listens; and how many more are too many. */
    public static float STIRS = 55.0F, WAKES = 40.0F;
    private static final TrackedData<Integer> STATE = DataTracker.registerData(MatronEntity.class, TrackedDataHandlerRegistry.INTEGER);
    /** Whom she has to do with, by number of entity; 0 for nobody. */
    private static final TrackedData<Integer> WHOM = DataTracker.registerData(MatronEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private Room room;
    private boolean lesson;
    private final List<Lodger> seen = new ArrayList<>();
    private Lodger one;
    private int since, stuck, here;
    private float heard;
    /** For the eyes: ticks in the present state. */
    public int stateAge;
    private int stateSeen;

    public MatronEntity(EntityType<? extends MatronEntity> type, World world) {
        super(type, world);
        this.setStepHeight(1.1F);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(STATE, WALKS);
        this.dataTracker.startTracking(WHOM, 0);
    }

    @Override
    protected void initGoals() {
    }

    public int state() {
        return this.dataTracker.get(STATE);
    }

    private void state(int s) {
        this.dataTracker.set(STATE, s);
        this.since = 0;
    }

    /** The one she bends over, or has found. For the eyes. */
    public net.minecraft.entity.Entity whom() {
        int id = this.dataTracker.get(WHOM);
        return id == 0 ? null : this.getWorld().getEntityById(id);
    }

    private void whom(Lodger l) {
        this.one = l;
        this.dataTracker.set(WHOM, l == null || l.player() == null ? 0 : l.player().getId());
    }

    /** Lets her into a room, by the door she stands in. In a first meeting she only wags a finger. */
    public void round(Room room, boolean lesson) {
        this.room = room;
        this.lesson = lesson;
    }

    // ------------------------------------------------------------------------------------------------ what she does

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
            if (this.age % 9 == 0) {
                this.getWorld().addParticle(ParticleTypes.FALLING_WATER, this.getX() + (this.random.nextDouble() - 0.5) * 0.8, this.getY() + 0.4 + this.random.nextDouble() * 1.4, this.getZ() + (this.random.nextDouble() - 0.5) * 0.8, 0.0, 0.0, 0.0);
            }
            return;
        }
        if (this.room == null) {
            if (this.onDuty() && this.age > 40) {
                this.discard();
            }
            return;
        }
        if (this.room.closed()) {
            this.free();
            this.discard();
            return;
        }
        if (this.frozen()) {
            this.getNavigation().stop();
            return;
        }
        this.since++;
        this.here++;
        if (this.getVelocity().horizontalLengthSquared() > 4.0E-4 && this.age % 13 == 0) {
            this.playSound(HotelSounds.MATRON_STEPS, 0.8F, 0.95F + this.random.nextFloat() * 0.1F);
        }
        if (this.state() <= LISTENS && this.age % 37 == 0) {
            this.playSound(HotelSounds.MATRON_KEYS, 0.6F, 0.95F + this.random.nextFloat() * 0.1F);
        }
        if (this.state() == WALKS && this.age % 170 == 60) {
            this.playSound(HotelSounds.MATRON_HUMS, 0.7F, 1.0F);
        }
        switch (this.state()) {
            case WALKS -> this.walk();
            case BENDS -> this.bend();
            case LISTENS -> this.listen();
            case FINDS -> this.find();
            case TUCKS -> this.tuck();
            case SCOLDS -> {
                this.look(this.one);
                if (this.since > 50) {
                    this.whom(null);
                    this.state(GOES);
                }
            }
            default -> this.go();
        }
    }

    /** Whether this one is as they should be at this hour. */
    private boolean sleeps(Lodger l) {
        return l.lies() && l.turned < STIRS;
    }

    /** Whether she takes no notice of somebody: one who stands there in the coat of the house, or is not to be touched. */
    private static boolean own(Lodger l) {
        ServerPlayerEntity p = l.player();
        return p == null || p.isCreative() || p.isSpectator() || l.crossing() || Livery.coated(p) && l.still > 10;
    }

    private void walk() {
        // somebody is up, and she can see it, or stands so near that she need not
        for (Lodger l : this.room.here()) {
            if (own(l) || l.lies() || l.heldBy != null) {
                continue;
            }
            double d = l.player().squaredDistanceTo(this);
            if (this.here > 26 && (d < 9.0 || d < 169.0 && !l.hidden && this.before(l) && this.canSee(l.player()))) {
                this.found(l);
                return;
            }
        }
        if (this.one == null || this.one.room != this.room || this.one.player() == null) {
            this.whom(this.next());
            this.stuck = 0;
            if (this.one == null) {
                if (this.here > 60) {
                    this.state(GOES);
                }
                return;
            }
        }
        Vec3d to = this.one.player().getPos();
        if (this.squaredDistanceTo(to.x, this.getY(), to.z) < 3.4) {
            this.getNavigation().stop();
            if (this.one.lies()) {
                this.one.turned = Math.min(this.one.turned, STIRS * 0.5F);
                this.state(BENDS);
            } else {
                this.found(this.one);
            }
            return;
        }
        if (this.getNavigation().isIdle() || this.age % 15 == 0) {
            this.getNavigation().startMovingTo(to.x, to.y, to.z, 0.82);
        }
        if (++this.stuck > 260) {
            this.seen.add(this.one);
            this.whom(null);
        }
    }

    /** Whether somebody is on the side her pillowcase is turned to. */
    private boolean before(Lodger l) {
        Vec3d d = l.player().getPos().subtract(this.getPos()).multiply(1.0, 0.0, 1.0).normalize();
        return d.dotProduct(Vec3d.fromPolar(0.0F, this.getYaw())) > 0.1;
    }

    /** The nearest of those she has not looked at. */
    private Lodger next() {
        Lodger best = null;
        double d = 1.0E9;
        for (Lodger l : this.room.here()) {
            if (this.seen.contains(l) || own(l)) {
                continue;
            }
            double q = l.player().squaredDistanceTo(this);
            if (q < d) {
                d = q;
                best = l;
            }
        }
        return best;
    }

    /** Bent over a bed, with her face a hand's breadth from another. */
    private void bend() {
        Lodger l = this.one;
        if (l == null || l.player() == null || l.room != this.room) {
            this.state(WALKS);
            return;
        }
        this.look(l);
        if (!l.lies()) {
            this.found(l);
            return;
        }
        if (l.turned > STIRS) {
            this.heard = l.turned;
            this.state(LISTENS);
            this.playSound(HotelSounds.MATRON_FINDS, 0.5F, 0.7F);
            Tremble.fright(l, 8.0F);
            return;
        }
        if (this.since == 30) {
            Tremble.fright(l, 5.0F);
        }
        if (this.since > 56) {
            // sleeps like a child
            this.seen.add(l);
            ServerPlayerEntity p = l.player();
            ItemEntity sweet = new ItemEntity(this.getWorld(), p.getX(), p.getY() + 0.5, p.getZ(), Found.mark(new ItemStack(HotelItems.MINT), this.room.stay), 0.0, 0.1, 0.0);
            sweet.setPickupDelay(20);
            this.getWorld().spawnEntity(sweet);
            this.room.sound(p.getPos(), HotelSounds.SIGN, SoundCategory.PLAYERS, 0.4F, 1.4F);
            Hotel.grant(p, "slept_well");
            this.whom(null);
            this.state(WALKS);
        }
    }

    /** She has heard a spring creak, and waits for another. */
    private void listen() {
        Lodger l = this.one;
        if (l == null || l.player() == null || l.room != this.room) {
            this.state(WALKS);
            return;
        }
        this.look(l);
        if (!l.lies() || l.turned > this.heard + WAKES) {
            this.found(l);
        } else if (this.since > 46) {
            l.turned = 0.0F;
            this.state(BENDS);
        } else {
            this.heard = Math.min(this.heard, l.turned + 4.0F);
        }
    }

    private void found(Lodger l) {
        this.whom(l);
        this.state(FINDS);
        this.getNavigation().stop();
        this.playSound(HotelSounds.MATRON_FINDS, 1.4F, 1.0F);
        Tremble.fright(l, 16.0F);
    }

    /** She has found somebody up. There is a moment left to lie down; then she comes. */
    private void find() {
        Lodger l = this.one;
        if (l == null || l.player() == null || l.room != this.room || own(l)) {
            this.whom(null);
            this.state(this.next() == null ? GOES : WALKS);
            return;
        }
        ServerPlayerEntity p = l.player();
        this.look(l);
        if (l.lies()) {
            // under the blanket in time, and she is not quite sure any more
            this.heard = l.turned = 0.0F;
            this.state(LISTENS);
            return;
        }
        if (this.since < MERCY) {
            return;
        }
        if (this.age % 5 == 0) {
            this.getNavigation().startMovingTo(p, 1.55);
        }
        if (p.squaredDistanceTo(this) < 3.6) {
            this.getNavigation().stop();
            if (l.hidden) {
                p.stopRiding();
            }
            l.heldBy = this;
            this.playSound(HotelSounds.MATRON_TUCKS, 1.3F, 1.0F);
            HotelNet.wipe(p, HotelNet.SHEET, true);
            Tremble.fright(l, 20.0F);
            this.state(TUCKS);
        } else if (this.since > 300) {
            this.state(GOES);
        }
    }

    /** Round and round with the sheet. */
    private void tuck() {
        Lodger l = this.one;
        ServerPlayerEntity p = l == null ? null : l.player();
        if (p == null || l.heldBy != this) {
            this.state(GOES);
            return;
        }
        this.look(l);
        p.setVelocity(Vec3d.ZERO);
        p.velocityModified = true;
        if (this.since < 26) {
            return;
        }
        l.heldBy = null;
        if (this.lesson) {
            HotelNet.wipe(p, HotelNet.SHEET, false);
            p.sendMessage(Text.translatable("message.dreamrift.hotel.matron_lesson"), true);
            this.seen.addAll(this.room.here());
            this.state(SCOLDS);
        } else {
            p.sendMessage(Text.translatable("message.dreamrift.hotel.tucked_in").formatted(Formatting.RED), false);
            this.whom(null);
            this.state(WALKS);
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        }
    }

    /** Out by the door she came by. */
    private void go() {
        Vec3d door = Vec3d.ofBottomCenter(this.room.entrance());
        if (this.squaredDistanceTo(door) < 2.2 || this.since > 240) {
            this.room.sound(door, HotelSounds.DOOR_CLOSES, SoundCategory.BLOCKS, 0.8F, 0.9F);
            this.room.sound(door.add(0.0, 0.0, -2.0), HotelSounds.MATRON_KEYS_FAR, SoundCategory.HOSTILE, 0.8F, 1.0F);
            this.discard();
        } else if (this.getNavigation().isIdle() || this.age % 20 == 0) {
            this.getNavigation().startMovingTo(door.x, door.y, door.z, 0.9);
        }
    }

    private void look(Lodger l) {
        if (l != null && l.player() != null) {
            this.face(l.player().getPos(), 12.0F);
        }
    }

    private void free() {
        for (Lodger l : this.room.stay.lodgers.values()) {
            if (l.heldBy == this) {
                l.heldBy = null;
                if (l.player() != null) {
                    HotelNet.wipe(l.player(), HotelNet.SHEET, false);
                }
            }
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (this.room != null && !this.getWorld().isClient()) {
            this.free();
        }
        super.remove(reason);
    }

    /** She parts the sheets she walks through, and shuts a wardrobe that stands open. */
    @Override
    protected void mobTick() {
        super.mobTick();
        if (this.age % 20 == 0 && this.getWorld() instanceof ServerWorld w) {
            for (BlockPos p : BlockPos.iterate(this.getBlockPos().add(-1, 0, -1), this.getBlockPos().add(1, 1, 1))) {
                BlockState st = w.getBlockState(p);
                if (st.getBlock() instanceof Furniture.Wardrobe && st.get(Furniture.OPEN) && this.state() == WALKS) {
                    Furniture.Wardrobe.open(w, Furniture.Tall.base(st, p.toImmutable()), false);
                }
            }
        }
    }

    @Override
    public Box getVisibilityBoundingBox() {
        return super.getVisibilityBoundingBox().expand(0.8, 0.0, 0.8).stretch(0.0, 1.2, 0.0);
    }
}
