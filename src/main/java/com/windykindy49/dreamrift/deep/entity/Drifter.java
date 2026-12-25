package com.windykindy49.dreamrift.deep.entity;

import com.windykindy49.dreamrift.deep.Deep;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** What swims in the deep: it weighs nothing, goes where it is of a mind to with a push now and then, and stays in the water. */
public abstract class Drifter extends MobEntity {
    /** How much of its going is left after a tick. */
    protected double glides = 0.90;

    protected Drifter(EntityType<? extends Drifter> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    @Override
    public void travel(Vec3d input) {
        if (this.isLogicalSideForUpdatingMovement()) {
            this.move(MovementType.SELF, this.getVelocity());
            this.setVelocity(this.getVelocity().multiply(this.glides));
            if (this.horizontalCollision && !this.getWorld().isClient()) {
                this.addVelocity(0.0, 0.02, 0.0);                             // something stands in the way: over it
            }
        }
        this.updateLimbs(false);
    }

    /** Leans on the water towards a spot, this hard. */
    protected void push(Vec3d to, double hard) {
        Vec3d v = to.subtract(this.getPos());
        double l = v.length();
        if (l > 1.0E-3) {
            this.addVelocity(v.x / l * hard, v.y / l * hard, v.z / l * hard);
        }
    }

    /** Whether nothing but water lies the next so many blocks of the way there. */
    protected boolean clear(Vec3d to, double far) {
        Vec3d from = this.getPos().add(0.0, this.getHeight() * 0.5, 0.0), way = to.subtract(from);
        Vec3d there = from.add(way.normalize().multiply(Math.min(far, way.length())));
        return this.water(there) && this.getWorld().raycast(new net.minecraft.world.RaycastContext(from, there, net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, this))
            .getType() == net.minecraft.util.hit.HitResult.Type.MISS;
    }

    /** A way past what stands between here and there: over it if there is water above, else by its side, else under it. */
    protected Vec3d past(Vec3d to) {
        Vec3d way = to.subtract(this.getPos()).normalize(), side = new Vec3d(-way.z, 0.0, way.x);
        for (Vec3d v : new Vec3d[]{new Vec3d(0.0, 1.0, 0.0), side, side.negate(), new Vec3d(0.0, -1.0, 0.0)}) {
            if (this.clear(this.getPos().add(v.multiply(1.6)), 1.6)) {
                return this.getPos().add(v.multiply(4.0)).add(way.multiply(0.6));
            }
        }
        return this.getPos();
    }

    /** Turns to the way it goes, so much at a time. */
    protected void heed(Vec3d way, float turn) {
        double flat = Math.sqrt(way.x * way.x + way.z * way.z);
        if (flat > 1.0E-3) {
            float yaw = (float)(MathHelper.atan2(way.z, way.x) * 180.0 / Math.PI) - 90.0F;
            this.setYaw(this.getYaw() + MathHelper.clamp(MathHelper.wrapDegrees(yaw - this.getYaw()), -turn, turn));
        }
        float pitch = (float)(-MathHelper.atan2(way.y, Math.max(flat, 1.0E-3)) * 180.0 / Math.PI);
        this.setPitch(MathHelper.clamp(this.getPitch() + MathHelper.clamp(pitch - this.getPitch(), -turn, turn), -60.0F, 60.0F));
        this.bodyYaw = this.getYaw();
        this.headYaw = this.getYaw();
    }

    /** Whether there is open water at this spot. */
    protected boolean water(Vec3d at) {
        BlockPos p = BlockPos.ofFloored(at);
        return this.getWorld().getBlockState(p).getCollisionShape(this.getWorld(), p).isEmpty() && (!Deep.is(this.getWorld()) || p.getY() < Deep.SURFACE - 1 && Deep.wet(this.getWorld(), p));
    }

    /** Somewhere about to go to. */
    protected Vec3d wander(double far, double up) {
        for (int i = 0; i < 10; i++) {
            Vec3d at = this.getPos().add((this.random.nextDouble() - 0.5) * 2.0 * far, (this.random.nextDouble() - 0.5) * 2.0 * up, (this.random.nextDouble() - 0.5) * 2.0 * far);
            if (this.water(at) && this.water(at.add(0.0, -1.5, 0.0))) {
                return at;
            }
        }
        return this.getPos();
    }

    @Override
    public boolean canBreatheInWater() {
        return true;
    }

    @Override
    protected void fall(double heightDifference, boolean onGround, net.minecraft.block.BlockState state, BlockPos landedPosition) {
    }

    @Override
    public boolean isPushedByFluids() {
        return false;
    }

    /** Fast on the harpoon of a bell it does nothing. */
    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || HarpoonEntity.holds(this, this.getWorld());
    }

    @Override
    public boolean isClimbing() {
        return false;
    }

    @Override
    protected void pushAway(Entity entity) {
    }

    /** What cannot be hurt but by one who builds, or by the end of the world. */
    protected static boolean ends(DamageSource source) {
        return source.isOf(DamageTypes.OUT_OF_WORLD) || source.isOf(DamageTypes.GENERIC_KILL) || source.isSourceCreativePlayer();
    }
}
