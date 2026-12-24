package com.windykindy49.dreamrift.bed.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Something one rides and steers: whoever steers it moves it on their own side of the game, everybody else is told where it is. */
public abstract class Ride extends Entity {
    private int steps;
    private double toX, toY, toZ, toYaw, toPitch;
    private Vec3d was;

    protected Ride(EntityType<?> type, World world) {
        super(type, world);
        this.intersectionChecked = true;
    }

    @Override
    public LivingEntity getControllingPassenger() {
        return this.getFirstPassenger() instanceof LivingEntity l ? l : null;
    }

    @Override
    public boolean canHit() {
        return !this.isRemoved();
    }

    @Override
    public void updateTrackedPositionAndAngles(double x, double y, double z, float yaw, float pitch, int steps, boolean interpolate) {
        this.toX = x;
        this.toY = y;
        this.toZ = z;
        this.toYaw = yaw;
        this.toPitch = pitch;
        this.steps = 4;
    }

    /** Glides to where the server says it is, where it is not steered from here. */
    protected void follow() {
        if (this.isLogicalSideForUpdatingMovement()) {
            this.steps = 0;
            this.updateTrackedPosition(this.getX(), this.getY(), this.getZ());
        }
        if (this.steps > 0) {
            double x = this.getX() + (this.toX - this.getX()) / this.steps, y = this.getY() + (this.toY - this.getY()) / this.steps, z = this.getZ() + (this.toZ - this.getZ()) / this.steps;
            this.setYaw(this.getYaw() + MathHelper.wrapDegrees((float)this.toYaw - this.getYaw()) / this.steps);
            this.setPitch(this.getPitch() + ((float)this.toPitch - this.getPitch()) / this.steps);
            this.steps--;
            this.setPosition(x, y, z);
            this.setRotation(this.getYaw(), this.getPitch());
        }
    }

    /**
     * How far it has come since this was last asked, a tick ago. Whoever steers it moves it on their own side of the game, and what they say comes in
     * between the server's ticks: what the game itself keeps as the place before is by then the place it is at.
     */
    protected Vec3d gone() {
        Vec3d now = this.getPos(), by = this.was == null ? Vec3d.ZERO : now.subtract(this.was);
        this.was = now;
        return by.lengthSquared() > 16.0 ? Vec3d.ZERO : by;
    }

    /** What the one who steers asks for: along, and to the side. */
    protected static Vec3d asked(LivingEntity who) {
        return new Vec3d(who.sidewaysSpeed, 0.0, who.forwardSpeed);
    }

    /** Where each of those who ride sits, from the middle of it: along, up. */
    protected abstract double[] seat(int n);

    @Override
    protected void updatePassengerPosition(Entity passenger, PositionUpdater updater) {
        int n = this.getPassengerList().indexOf(passenger);
        if (n < 0) {
            return;
        }
        double[] s = this.seat(n);
        Vec3d ahead = Vec3d.fromPolar(0.0F, this.getYaw());
        updater.accept(passenger, this.getX() + ahead.x * s[0], this.getY() + s[1] + passenger.getHeightOffset(), this.getZ() + ahead.z * s[0]);
    }

    /** The head may turn, but not all the way round. */
    protected void turnWith(Entity passenger, float by) {
        passenger.setYaw(passenger.getYaw() + by);
        passenger.setHeadYaw(passenger.getHeadYaw() + by);
        passenger.setBodyYaw(this.getYaw());
        float off = MathHelper.wrapDegrees(passenger.getYaw() - this.getYaw()), held = MathHelper.clamp(off, -110.0F, 110.0F);
        passenger.prevYaw += held - off;
        passenger.setYaw(passenger.getYaw() + held - off);
        passenger.setHeadYaw(passenger.getYaw());
    }

    protected boolean mount(PlayerEntity player) {
        return !player.shouldCancelInteraction() && !this.getWorld().isClient() && player.startRiding(this);
    }
}
