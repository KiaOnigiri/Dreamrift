package com.windykindy49.dreamrift.hotel.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** The great hand of the dial in the floor of the ballroom. In the last hour it goes round, knee-high, and whoever does not hop over it is swept along. It is turned by the fight. */
public class ClockHandEntity extends Entity {
    public static final float LONG = 16.5F;
    private static final TrackedData<Float> ANGLE = DataTracker.registerData(ClockHandEntity.class, TrackedDataHandlerRegistry.FLOAT);
    /** For the eyes: where it points, and how much of it has risen out of the floor. */
    public float angle, angleBefore, up, upBefore;

    public ClockHandEntity(EntityType<? extends ClockHandEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.setNoGravity(true);
        this.ignoreCameraFrustum = true;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(ANGLE, 0.0F);
    }

    /** Where it points, in degrees, as a yaw. */
    public float points() {
        return this.dataTracker.get(ANGLE);
    }

    public void points(float yaw) {
        this.dataTracker.set(ANGLE, yaw);
    }

    /** How far somebody stands from it across, and along it: less than nought across is where it has yet to come. */
    public Vec3d across(Vec3d at) {
        Vec3d d = at.subtract(this.getPos()), along = Vec3d.fromPolar(0.0F, this.points()), side = Vec3d.fromPolar(0.0F, this.points() + 90.0F);
        return new Vec3d(d.dotProduct(side), d.y, d.dotProduct(along));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.angleBefore = this.age < 3 ? this.points() : this.angle;
            float to = this.points();
            this.angle = this.angleBefore + MathHelper.wrapDegrees(to - this.angleBefore) * (this.age < 3 ? 0.0F : 0.6F);
            this.upBefore = this.up;
            this.up = Math.min(1.0F, this.up + 0.05F);
        }
    }

    @Override
    public Box getVisibilityBoundingBox() {
        return this.getBoundingBox().expand(LONG, 1.0, LONG);
    }

    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound n) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound n) {
    }
}
