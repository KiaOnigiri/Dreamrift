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
    /** The way she walks up and down for as long as the room stands, if she is on watch in it; where she is on it; and where she has seen a lamp come on. */
    private final List<Vec3d> beat = new ArrayList<>();
    private int leg, back = 1, light;
    private Vec3d lamp;
    /** Whether she has made sure that somebody only pretends: it is no use to lie there any more. */
    private boolean sure;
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

    /** The hall of the master, if he has rung for her: there she puts one of them to bed, whoever it is that is up, and goes. If all the guests lie, there is only one left who does not. */
    private com.windykindy49.dreamrift.hotel.room.Fight hall;

    public void hall(Room room, com.windykindy49.dreamrift.hotel.room.Fight hall) {
        this.room = room;
        this.hall = hall;
        this.lesson = true;
    }

    /** Whether nobody of the guests is up. */
    private boolean asleep() {
        for (Lodger l : this.room.here()) {
            if (this.hall.guests().contains(l.id) && !own(l) && !l.lies() && !l.hidden) {
                return false;
            }
        }
        return true;
    }

    private void hall() {
        ManagerEntity boss = this.hall.boss();
        if (boss == null || this.here > 330) {
            this.discard();
            return;
        }
        if (this.state() == GOES) {
            // out by the way she came, which here is thin air
            if (this.since > 30) {
                ((ServerWorld)this.getWorld()).spawnParticles(ParticleTypes.POOF, this.getX(), this.getBodyY(0.6), this.getZ(), 14, 0.4, 0.8, 0.4, 0.01);
                this.discard();
            }
            return;
        }
        if (this.state() == WALKS && this.asleep()) {
            this.whom(null);
            this.face(boss.getPos(), 14.0F);
            if (this.age % 5 == 0) {
                this.getNavigation().startMovingTo(boss.getX(), boss.getY(), boss.getZ(), 1.5);
            }
            if (this.squaredDistanceTo(boss) < 7.0) {
                this.playSound(HotelSounds.MATRON_TUCKS, 1.6F, 1.0F);
                this.hall.felled();
                this.state(GOES);
            }
            return;
        }
        switch (this.state()) {
            case WALKS -> {
                Lodger best = null;
                for (Lodger l : this.room.here()) {
                    if (this.hall.guests().contains(l.id) && !own(l) && !l.lies() && !l.hidden && (best == null || l.player().squaredDistanceTo(this) < best.player().squaredDistanceTo(this))) {
                        best = l;
                    }
                }
                if (best != null) {
                    this.found(best);
                }
            }
            case FINDS -> this.find();
            case LISTENS -> this.listen();
            case BENDS -> this.state(WALKS);
            case TUCKS -> {
                if (this.since == 25 && this.one != null && this.one.player() != null) {
                    this.hall.tucked(this.one.player());
                }
                this.tuck();
            }
            default -> {
                if (this.since > 30) {
                    this.whom(null);
                    this.state(GOES);
                }
            }
        }
    }

    /** Has her walk up and down a room for as long as it stands. */
    public void watch(Room room, List<Vec3d> way) {
        this.room = room;
        this.beat.addAll(way);
    }

    /** A lamp has come on. Whoever is on watch looks who has come by it. */
    public void lamp(Vec3d at) {
        if (!this.beat.isEmpty() && this.state() == WALKS && this.squaredDistanceTo(at) < 400.0) {
            this.lamp = at;
            this.light = 0;
            this.playSound(HotelSounds.MATRON_KEYS, 0.8F, 1.1F);
        }
    }

    /** For checks: what she has in mind while she is on watch. */
    public String mind() {
        return this.beat.isEmpty() ? "" : "for " + this.since + " leg " + this.leg + (this.back > 0 ? "+" : "-") + (this.lamp == null ? "" : " lamp " + this.light) + (this.getNavigation().isIdle() ? " idle" : " to " + this.getNavigation().getTargetPos());
    }

    /** Up and down between the beds; and to every lamp that has come on, to see who is there. */
    private void patrol() {
        if (this.lamp != null) {
            if (++this.light < 16) {
                // first she only turns her head
                this.getNavigation().stop();
                this.face(this.lamp, 14.0F);
                return;
            }
            Vec3d to = new Vec3d(this.lamp.x, this.getY(), this.lamp.z);
            if (this.squaredDistanceTo(to) < 6.0 || this.light > 130) {
                this.getNavigation().stop();
                if (this.light > 130 || this.age % 34 == 0) {
                    this.lamp = null;
                }
            } else if (this.getNavigation().isIdle() || this.age % 12 == 0) {
                this.getNavigation().startMovingTo(to.x, to.y, to.z, 0.95);
            }
            return;
        }
        // whoever sleeps right by her way is looked at, once
        for (Lodger l : this.room.here()) {
            if (l.lies() && !own(l) && !this.seen.contains(l) && l.player().squaredDistanceTo(this) < 7.0) {
                this.whom(l);
                l.turned = Math.min(l.turned, STIRS * 0.5F);
                this.getNavigation().stop();
                this.state(BENDS);
                return;
            }
        }
        Vec3d to = this.beat.get(this.leg);
        double off = this.squaredDistanceTo(to.x, this.getY(), to.z);
        // (a way is at its end up to a step and a half before what it leads to)
        if (off < 1.4 || off < 4.5 && this.getNavigation().isIdle()) {
            if (this.beat.size() > 1) {
                if (this.leg + this.back < 0 || this.leg + this.back >= this.beat.size()) {
                    this.back = -this.back;
                }
                this.leg += this.back;
            }
        } else if (this.getNavigation().isIdle() || this.age % 20 == 0) {
            this.getNavigation().startMovingTo(to.x, to.y, to.z, 0.7);
        }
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
        if (this.hall != null) {
            this.hall();
            return;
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

    /** Whether she takes no notice of somebody: one who stands there in the coat of the house, or is not to be touched. */
    private static boolean own(Lodger l) {
        ServerPlayerEntity p = l.player();
        return p == null || p.isCreative() || p.isSpectator() || l.crossing() || Livery.coated(p) && l.still > 10 || Livery.whole(p);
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
        if (!this.beat.isEmpty()) {
            this.whom(null);
            this.patrol();
            return;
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
            this.sure = l.lies();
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
            this.sure = false;
            this.whom(null);
            this.state(this.next() == null ? GOES : WALKS);
            return;
        }
        ServerPlayerEntity p = l.player();
        this.look(l);
        if (l.lies() && !this.sure) {
            // under the blanket in time, and she is not quite sure any more
            this.heard = l.turned = 0.0F;
            this.state(LISTENS);
            return;
        }
        if (this.since < com.windykindy49.dreamrift.hotel.Further.patience(MERCY, this)) {
            return;
        }
        if (this.age % 5 == 0) {
            this.getNavigation().startMovingTo(p, 1.55);
        }
        if (p.squaredDistanceTo(this) < 3.6) {
            this.getNavigation().stop();
            this.sure = false;
            if (l.hidden || l.lies()) {
                p.stopRiding();
            }
            l.heldBy = this;
            this.playSound(HotelSounds.MATRON_TUCKS, 1.3F, 1.0F);
            HotelNet.wipe(p, HotelNet.SHEET, true);
            Tremble.fright(l, 20.0F);
            this.state(TUCKS);
        } else if (this.since > 300) {
            this.sure = false;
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
            this.seen.addAll(this.room.here());
            this.state(SCOLDS);
        } else {
            this.whom(null);
            this.state(WALKS);
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        }
    }

    /** Out by the door she came by. */
    private void go() {
        if (!this.beat.isEmpty()) {
            // (she does not go while she is on watch)
            this.state(WALKS);
            return;
        }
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
