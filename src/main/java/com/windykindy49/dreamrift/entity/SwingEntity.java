package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.registry.ModSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * A swing whose ropes go up into the sky and are fastened to nothing. It rocks a little by itself; under someone who sits on it, it goes higher and higher, out over the
 * edge of the islet and back. Where it hangs is known to both sides, and how high it goes is told; the rest each side reckons for itself, so that it never stutters.
 */
public class SwingEntity extends Entity {
    /** How long the ropes are as far as the swinging goes. */
    public static final float ROPE = 13.0F;
    private static final float LEAST = 0.05F, MOST = 0.66F;
    private static final TrackedData<Float> X = DataTracker.registerData(SwingEntity.class, TrackedDataHandlerRegistry.FLOAT), Y = DataTracker.registerData(SwingEntity.class, TrackedDataHandlerRegistry.FLOAT),
        Z = DataTracker.registerData(SwingEntity.class, TrackedDataHandlerRegistry.FLOAT), TURN = DataTracker.registerData(SwingEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private float wide = LEAST, prevWide = LEAST, phase, prevPhase;

    public SwingEntity(EntityType<? extends SwingEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.setNoGravity(true);
    }

    /** Hangs it so that at rest its seat is at this place and it swings the way of this angle. */
    public void hang(Vec3d seat, float yaw) {
        this.refreshPositionAndAngles(seat.x, seat.y, seat.z, yaw, 0.0F);
        this.dataTracker.set(X, (float)(seat.x - Math.floor(seat.x / 1024.0) * 1024.0));
        this.dataTracker.set(Y, (float)seat.y);
        this.dataTracker.set(Z, (float)seat.z);
        this.dataTracker.set(TURN, yaw);
    }

    /** The place the seat has when it hangs still. */
    public Vec3d rest() {
        return new Vec3d(Math.floor(this.getX() / 1024.0) * 1024.0 + this.dataTracker.get(X), this.dataTracker.get(Y), this.dataTracker.get(Z));
    }

    public float turn() {
        return this.dataTracker.get(TURN);
    }

    /** How far it leans just now, in radians. */
    public float lean(float delta) {
        return MathHelper.lerp(delta, this.prevWide, this.wide) * MathHelper.sin(MathHelper.lerp(delta, this.prevPhase, this.phase));
    }

    public Vec3d seat(float delta) {
        float a = this.lean(delta), r = this.turn() * 0.017453292F;
        Vec3d rest = this.rest();
        double out = MathHelper.sin(a) * ROPE;
        return new Vec3d(rest.x - MathHelper.sin(r) * out, rest.y + (1.0F - MathHelper.cos(a)) * ROPE, rest.z + MathHelper.cos(r) * out);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(X, 0.0F);
        this.dataTracker.startTracking(Y, 0.0F);
        this.dataTracker.startTracking(Z, 0.0F);
        this.dataTracker.startTracking(TURN, 0.0F);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.dataTracker.get(Y) == 0.0F) {
            return;
        }
        this.prevWide = this.wide;
        this.prevPhase = this.phase;
        float before = MathHelper.sin(this.phase);
        this.wide += this.hasPassengers() ? (MOST - this.wide) * 0.006F : (LEAST - this.wide) * 0.01F;
        this.phase += 0.075F;
        if (this.phase > 6.2831855F) {
            this.phase -= 6.2831855F;
            this.prevPhase -= 6.2831855F;
        }
        Vec3d at = this.seat(1.0F);
        this.setPosition(at);
        if (!this.getWorld().isClient() && this.wide > 0.14F && before * MathHelper.sin(this.phase) < 0.0F) {
            this.playSound(ModSounds.SWING_CREAK, 0.35F + this.wide * 0.6F, 0.9F + this.random.nextFloat() * 0.2F);
        }
    }

    /** The other side reckons for itself where it is. */
    @Override
    public void updateTrackedPositionAndAngles(double x, double y, double z, float yaw, float pitch, int steps, boolean interpolate) {
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (player.shouldCancelInteraction() || this.hasPassengers()) {
            return ActionResult.PASS;
        }
        if (!this.getWorld().isClient()) {
            return player.startRiding(this) ? ActionResult.CONSUME : ActionResult.PASS;
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public double getMountedHeightOffset() {
        return -0.12;
    }

    @Override
    public Vec3d updatePassengerForDismount(LivingEntity passenger) {
        Vec3d rest = this.rest();
        return new Vec3d(rest.x, Math.floor(rest.y) + 0.01, rest.z);
    }

    @Override
    public boolean canHit() {
        return !this.isRemoved();
    }

    @Override
    public boolean shouldRender(double distance) {
        return distance < 90.0 * 90.0;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        if (nbt.contains("RestY")) {
            this.dataTracker.set(X, nbt.getFloat("RestX"));
            this.dataTracker.set(Y, nbt.getFloat("RestY"));
            this.dataTracker.set(Z, nbt.getFloat("RestZ"));
            this.dataTracker.set(TURN, nbt.getFloat("Turn"));
        }
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putFloat("RestX", this.dataTracker.get(X));
        nbt.putFloat("RestY", this.dataTracker.get(Y));
        nbt.putFloat("RestZ", this.dataTracker.get(Z));
        nbt.putFloat("Turn", this.dataTracker.get(TURN));
    }
}
