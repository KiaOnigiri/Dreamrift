package com.windykindy49.dreamrift.quiet;

import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.event.GameEvent;

/**
 * How somebody who comes for the sleeper gets along: from spot to spot, always the way the field of the island says. They walk, open doors, climb, rise in the shadow of a floor; and where something is in the way they go
 * on in it as a shade, and come out of it on the other side. It is all the same to them: they are no slower in a wall, in water or on their way up than on a meadow. In a wall no hand reaches them, but whatever stands guard does.
 */
public final class Stride {
    public static final byte WALKS = 0, CLIMBS = 1, SEEPS = 2, SWIMS = 3;
    /** How much faster they go up than on: as the field has it. */
    private static final double RISES = Field.STEP / (double)Field.UP;
    private final MobEntity who;
    private final Field.Gait gait;
    private byte how = WALKS;
    private int to = -1, still, lost, door;
    /** Whether they are on their way back, to where they came up. */
    private boolean back;
    private Vec3d was = Vec3d.ZERO, start;
    /** Everybody keeps a little to one side, so that they do not come in single file. */
    private final double ox, oz;

    /** For whoever goes on foot. */
    public static Stride onFoot(MobEntity who) {
        return new Stride(who, Field.Gait.FOOT);
    }

    /** For whoever is heard on boards, and cannot set a foot on what is soft. */
    public static Stride onBoards(MobEntity who) {
        return new Stride(who, Field.Gait.BOARDS);
    }

    /** For whoever is only moving air, and is stopped by whatever stops air. */
    public static Stride inAir(MobEntity who) {
        return new Stride(who, Field.Gait.AIR);
    }

    Stride(MobEntity who, Field.Gait gait) {
        this.who = who;
        this.gait = gait;
        this.ox = (who.getRandom().nextDouble() - 0.5) * 0.5;
        this.oz = (who.getRandom().nextDouble() - 0.5) * 0.5;
    }

    /** Walking, climbing, in a wall, or in water. */
    public byte how() {
        return this.how;
    }

    /** Where they are among the spots of the island. */
    int spot(Island land) {
        return land.index(MathHelper.floor(this.who.getX()), MathHelper.floor(this.who.getY() + 0.55), MathHelper.floor(this.who.getZ()));
    }

    private Vec3d middle(Island land, int spot) {
        BlockPos p = land.at(spot);
        return new Vec3d(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
    }

    private void how(byte now) {
        if (this.how != now) {
            this.how = now;
            this.who.noClip = now == SEEPS;
            this.who.setNoGravity(now != WALKS);
            if (now == WALKS) {
                this.who.fallDistance = 0.0F;
            }
        }
    }

    /** How far they get in a tick when they go as fast as they go. (As the game reckons it: their pace counts twice over, and what the ground takes of it is taken off.) */
    private double speed(double pace) {
        double s = this.who.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED) * pace;
        return MathHelper.clamp(2.16 * s * s, 0.03, 0.4);
    }

    /** Out of whatever they are in, back to where they came from: they have been struck there. */
    boolean thrown(Island land) {
        if (this.how != SEEPS || this.start == null) {
            return false;
        }
        this.who.setPosition(this.start);
        this.how(WALKS);
        this.still = 0;
        return true;
    }

    void rest() {
        this.how(WALKS);
        this.who.getNavigation().stop();
    }

    /** They are not on their way to the sleeper now: whatever they do instead, they do it like anybody else, and not in a wall. */
    public void leaves() {
        if (this.how == SEEPS && this.start != null) {
            this.who.setPosition(this.start);
        }
        this.how(WALKS);
        this.still = this.lost = this.door = 0;
    }

    /** They stand where they are; in a wall they stay in it. */
    public void stays() {
        this.who.getNavigation().stop();
        if (this.how == WALKS) {
            this.who.setVelocity(this.who.getVelocity().multiply(0.3, 1.0, 0.3));
        } else {
            this.who.setVelocity(Vec3d.ZERO);
        }
    }

    /** On foot to some place or other, by the ways of the game itself. */
    public void heads(Vec3d to, double pace) {
        this.leaves();
        if (this.who.age % 8 == 0 || this.who.getNavigation().isIdle()) {
            // (to the very spot: left to itself it would think a block off near enough)
            this.who.getNavigation().startMovingAlong(this.who.getNavigation().findPathTo(BlockPos.ofFloored(to), 0), pace);
        }
    }

    /** They turn round, and make for where they came from; or they come on again. */
    public void back(boolean now) {
        if (this.back != now) {
            this.back = now;
            this.leaves();
        }
    }

    /** They have been set down elsewhere. */
    public void moved() {
        this.how(WALKS);
        this.start = null;
        this.was = this.who.getPos();
        this.still = this.lost = this.door = 0;
    }

    /** Once a tick; {@code pace} is how fast they go beside their own pace. True when they are by the sleeper. */
    public boolean tick(Duty duty, double pace) {
        Island land = duty.island;
        Field field = this.back ? duty.back() : duty.field(this.gait);
        if (!field.ready() || !(this.who.getWorld() instanceof ServerWorld world)) {
            return false;
        }
        if (this.how == SEEPS) {
            this.seep(land, field, pace);
            return false;
        }
        int at = this.spot(land);
        if (at >= 0 && field.solid(at) && field.far(at + Field.LAYER) != Field.NO && !field.solid(at + Field.LAYER)) {
            at += Field.LAYER;
        }
        int far = field.far(at);
        if (far == Field.NO) {
            if (++this.lost > 60) {
                this.lost = 0;
                duty.astray(this.who);
            }
            this.how(WALKS);
            return false;
        }
        this.lost = 0;
        if (far == 0) {
            if (field.held(at)) {
                this.rest();
            } else {
                // (there is no floor beside this bed: they hang in the shadow of it)
                this.how(CLIMBS);
                this.who.setVelocity(Vec3d.ZERO);
                this.who.fallDistance = 0.0F;
            }
            return true;
        }
        int way = field.way(at), next = Field.go(at, way);
        Vec3d here = this.who.getPos();
        if (this.gait == Field.Gait.BOARDS && field.soft(next) && !field.soft(at)) {
            // here it goes no farther
            this.how(WALKS);
            this.still = 0;
            this.was = here;
            this.stays();
            return false;
        }
        // ---- whoever gets nowhere goes through what is in the way
        if (this.who.age % 10 == 0) {
            boolean stands = here.squaredDistanceTo(this.was) < 0.12 * 0.12;
            this.still = stands && !this.holds() ? this.still + 1 : 0;
            this.was = here;
        }
        if (field.solid(next) || this.still >= 2) {
            this.still = 0;
            this.into(next, here);
            return false;
        }
        byte ground = field.ground(next);
        if ((ground & Field.DOOR) != 0) {
            this.open(world, land.at(next));
            if (++this.door > 12) {
                // (a door that does not open to them is a wall)
                this.door = 0;
                this.into(next, here);
                return false;
            }
        } else {
            this.door = 0;
        }
        double speed = this.speed(pace);
        Vec3d mid = this.middle(land, next);
        if ((field.ground(at) & Field.WET) != 0 && (this.who.isTouchingWater() || this.who.isInLava())) {
            this.how(SWIMS);
            Vec3d to = mid.add(0.0, 0.15, 0.0).subtract(here);
            // (what the water takes of it is given back: they are no slower in it)
            this.who.setVelocity(this.who.getVelocity().multiply(this.who.isTouchingWater() ? 1.25 : 2.0).lerp(to.normalize().multiply(speed), 0.5));
            this.who.fallDistance = 0.0F;
            this.faces(to);
            return false;
        }
        if (way == Field.RISE) {
            this.how(CLIMBS);
            Vec3d own = this.middle(land, at);
            this.who.setVelocity((own.x - here.x) * 0.25, speed * RISES, (own.z - here.z) * 0.25);
            this.who.fallDistance = 0.0F;
            return false;
        }
        boolean held = field.held(at) || this.who.isOnGround();
        if (way == Field.SINK) {
            this.how(WALKS);
            Vec3d own = this.middle(land, at);
            this.who.setVelocity((own.x - here.x) * 0.3, this.who.getVelocity().y, (own.z - here.z) * 0.3);
            return false;
        }
        if (!held || this.how == CLIMBS && here.y < mid.y - 0.05) {
            // off the top of a wall, over a gap no wider than a step: there is dark enough in it to tread on
            this.how(CLIMBS);
            Vec3d to = mid.subtract(here);
            double flat = Math.sqrt(to.x * to.x + to.z * to.z), step = Math.min(flat, speed);
            double up = MathHelper.clamp(mid.y + 0.02 - here.y, -0.2, speed * RISES);
            this.who.setVelocity(flat < 1.0E-4 ? 0.0 : to.x / flat * (up > 0.04 ? step * 0.2 : step), up, flat < 1.0E-4 ? 0.0 : to.z / flat * (up > 0.04 ? step * 0.2 : step));
            this.faces(to);
            this.who.fallDistance = 0.0F;
            return false;
        }
        this.how(WALKS);
        Vec3d aim = this.ahead(land, field, at, next, here);
        this.who.getMoveControl().moveTo(aim.x, aim.y, aim.z, pace);
        if (this.still >= 2 && this.who.isOnGround()) {
            this.who.getJumpControl().setActive();
        }
        return false;
    }

    private int here(Island land, Field field) {
        int at = this.spot(land);
        if (this.gait == Field.Gait.AIR) {
            // (it hangs a little over the way: of the spots under it that is the one from which it is nearest)
            int best = at;
            for (int n = 1, on = at - Field.LAYER; n <= 4 && on >= 0 && !field.solid(on); n++, on -= Field.LAYER) {
                if (field.far(on) < Field.NO && field.far(on) + n * Field.FALL < field.far(best)) {
                    best = on;
                }
            }
            return best;
        }
        return at >= 0 && field.solid(at) && !field.solid(at + Field.LAYER) ? at + Field.LAYER : at;
    }

    /** Whether they are by the bed. */
    public boolean arrived(Duty duty) {
        Field field = duty.field(this.gait);
        return field.ready() && field.far(this.here(duty.island, field)) == 0;
    }

    /** Whether there is a floor under them, whatever the game says of it. */
    public boolean rests(Duty duty) {
        Field field = duty.field(this.gait);
        int at = this.here(duty.island, field);
        return at >= 0 && field.held(at) && this.who.getY() - duty.island.at(at).getY() < 0.1;
    }

    /** For whoever leaps: where to come down, so many spots on at the most, over whatever can be leapt over. Null if there is no leaping here: they are by the bed, or before a wall. */
    public Vec3d leap(Duty duty, int most) {
        Island land = duty.island;
        Field field = duty.field(this.gait);
        int at = this.here(land, field), on = at, best = -1;
        for (int n = 0; field.ready() && n < most * 3; n++) {
            int way = field.way(on);
            if (way < 0 || way == Field.RISE) {
                break;
            }
            on = Field.go(on, way);
            if (field.solid(on) || (field.ground(on) & Field.PASS) == 0 || (field.ground(on) & Field.WET) != 0) {
                break;
            }
            BlockPos a = land.at(at), b = land.at(on);
            if (Math.max(Math.abs(a.getX() - b.getX()), Math.abs(a.getZ() - b.getZ())) > most || b.getY() - a.getY() > 1 || a.getY() - b.getY() > 12) {
                break;
            }
            if (field.held(on)) {
                best = on;
            }
        }
        return best < 0 ? null : this.middle(land, best).add(this.ox * 0.7, 0.0, this.oz * 0.7);
    }

    /** For whoever drifts: where to, some way on. Null if it is there; and if what is next is shut to it, or there is no way at all. */
    public Vec3d drifts(Duty duty) {
        Island land = duty.island;
        Field field = duty.field(this.gait);
        int at = this.here(land, field), on = at;
        for (int n = 0; field.ready() && n < 3; n++) {
            int way = field.way(on);
            if (way < 0) {
                break;
            }
            int next = Field.go(on, way);
            if ((field.ground(next) & Field.PASS) == 0 || field.draped(next)) {
                break;
            }
            on = next;
            if (way > 7) {
                break;
            }
        }
        return on == at ? null : this.middle(land, on).add(0.0, 0.35, 0.0);
    }

    /** The floor by this spot, no higher than a step up and no further than a fall one gets up from; null if there is none, or something is in the way. */
    public Vec3d under(Duty duty, Vec3d spot) {
        Island land = duty.island;
        Field field = duty.field(this.gait);
        for (int dy = 1; field.ready() && dy > -6; dy--) {
            int at = land.index(MathHelper.floor(spot.x), MathHelper.floor(spot.y + 0.1) + dy, MathHelper.floor(spot.z));
            if (at >= 0 && !field.solid(at) && (field.ground(at) & Field.PASS) != 0 && field.held(at)) {
                return new Vec3d(spot.x, land.at(at).getY(), spot.z);
            }
        }
        return null;
    }

    /** Whether something has hold of them: then they stay where they are held, and do not think that a wall is in their way. */
    private boolean holds() {
        return this.who.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED) < 0.06 || this.who.isLeashed() || this.who.hasVehicle();
    }

    private void faces(Vec3d to) {
        if (to.x * to.x + to.z * to.z > 1.0E-4) {
            float yaw = (float)(MathHelper.atan2(to.z, to.x) * 57.2957795) - 90.0F;
            this.who.setYaw(MathHelper.stepUnwrappedAngleTowards(this.who.getYaw(), yaw, 12.0F));
            this.who.bodyYaw = this.who.getYaw();
        }
    }

    /** What to walk towards: not the very next spot but as far on as one can go straight. */
    private Vec3d ahead(Island land, Field field, int at, int next, Vec3d here) {
        int far = next, last = next;
        for (int n = 0; n < 4; n++) {
            int way = field.way(last);
            if (way < 0 || way > 7) {
                break;
            }
            int on = Field.go(last, way);
            if (field.solid(on) || (field.ground(on) & Field.PASS) == 0 || !field.held(on) || !this.straight(land, field, here, this.middle(land, on))) {
                break;
            }
            last = far = on;
        }
        Vec3d aim = this.middle(land, far);
        // (and a little to one's own side, where there is room)
        int side = Field.go(far, this.ox > 0.0 ? 0 : 1), other = Field.go(far, this.oz > 0.0 ? 2 : 3);
        return aim.add((field.ground(side) & Field.PASS) != 0 && field.held(side) ? this.ox : 0.0, 0.0, (field.ground(other) & Field.PASS) != 0 && field.held(other) ? this.oz : 0.0);
    }

    private boolean straight(Island land, Field field, Vec3d a, Vec3d b) {
        double far = Math.sqrt((b.x - a.x) * (b.x - a.x) + (b.z - a.z) * (b.z - a.z));
        int steps = MathHelper.ceil(far / 0.35);
        int y = MathHelper.floor(b.y + 0.05);
        for (int s = 0; s <= steps; s++) {
            double x = MathHelper.lerp(s / (double)steps, a.x, b.x), z = MathHelper.lerp(s / (double)steps, a.z, b.z);
            // (as wide as their shoulders)
            for (int q = 0; q < 4; q++) {
                int c = land.index(MathHelper.floor(x + ((q & 1) == 0 ? 0.3 : -0.3)), y, MathHelper.floor(z + ((q & 2) == 0 ? 0.3 : -0.3)));
                if (c < 0 || (field.ground(c) & Field.PASS) == 0 || !field.held(c) || this.gait == Field.Gait.BOARDS && field.soft(c)) {
                    return false;
                }
            }
        }
        return true;
    }

    // ------------------------------------------------------------------------------------------------ into a wall, and out of it

    private void into(int next, Vec3d here) {
        this.start = here;
        this.how(SEEPS);
        this.who.setVelocity(Vec3d.ZERO);
        this.who.getNavigation().stop();
        this.who.getMoveControl().moveTo(here.x, here.y, here.z, 0.0);
        this.on(here, next);
    }

    /** From here to that spot. */
    private void on(Vec3d from, int next) {
        this.to = next;
        this.start = from;
    }

    /** In a wall: a shade that slides on, as fast as it would go outside of it. */
    private void seep(Island land, Field field, double pace) {
        if (this.holds() && this.who.age % 4 != 0) {
            return;
        }
        double go = this.speed(pace);
        for (int n = 0; go > 0.0 && n < 3; n++) {
            Vec3d a = this.who.getPos(), b = this.middle(land, this.to);
            double far = a.distanceTo(b);
            this.faces(b.subtract(a));
            if (far > go) {
                this.who.setPosition(a.add(b.subtract(a).multiply(go / far)));
                go = 0.0;
            } else {
                this.who.setPosition(b);
                go -= far;
                int way = field.way(this.to);
                if (!field.solid(this.to) || way < 0) {
                    this.how(WALKS);
                    this.was = b;
                    break;
                }
                int next = Field.go(this.to, way);
                if (this.gait == Field.Gait.BOARDS && field.soft(next) && !field.soft(this.to)) {
                    // (beyond the wall there lies a carpet: it stays in the wall)
                    break;
                }
                this.on(b, next);
            }
        }
        this.who.setVelocity(Vec3d.ZERO);
        this.who.fallDistance = 0.0F;
    }

    /** Whether the block they are in is seen from outside, so that a stain comes up on it. */
    public BlockPos wall(Island land) {
        return this.how != SEEPS || this.to < 0 ? null : land.at(this.to);
    }

    private void open(ServerWorld world, BlockPos at) {
        if (this.who.squaredDistanceTo(at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5) > 2.4) {
            return;
        }
        BlockState state = world.getBlockState(at);
        if (state.getBlock() instanceof DoorBlock door && !state.get(DoorBlock.OPEN)) {
            BlockPos low = state.get(DoorBlock.HALF) == DoubleBlockHalf.LOWER ? at : at.down();
            BlockState under = world.getBlockState(low);
            if (under.getBlock() instanceof DoorBlock) {
                door.setOpen(this.who, world, under, low, true);
            }
        } else if (state.getBlock() instanceof FenceGateBlock && !state.get(FenceGateBlock.OPEN)) {
            world.setBlockState(at, state.with(FenceGateBlock.OPEN, true), 10);
            world.playSound(null, at, SoundEvents.BLOCK_FENCE_GATE_OPEN, SoundCategory.BLOCKS, 1.0F, 0.85F);
            world.emitGameEvent(this.who, GameEvent.BLOCK_OPEN, at);
        }
    }
}
