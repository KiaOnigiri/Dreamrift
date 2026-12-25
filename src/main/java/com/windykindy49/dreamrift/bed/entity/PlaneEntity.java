package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.item.BedItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** The paper plane, with somebody on it. It goes where one looks, always a little downwards; nose down it gathers speed, and gives it back when the nose is lifted. */
public class PlaneEntity extends Ride {
    /** How fast it sinks when it is let glide, in blocks a tick, and how fast it then goes. */
    public static double SINKS = 0.075, GLIDES = 0.62;
    private double pace = 0.75;
    private int still;
    public float roll, rollWas;

    public PlaneEntity(EntityType<? extends PlaneEntity> type, World world) {
        super(type, world);
    }

    public void launch(LivingEntity by) {
        this.pace = 0.8;
        this.setVelocity(by.getRotationVec(1.0F).multiply(0.8));
    }

    @Override
    protected void initDataTracker() {
    }

    @Override
    protected double[] seat(int n) {
        return new double[]{-0.1, 0.12};
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return !this.hasPassengers();
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (!this.getWorld().isClient() && !this.hasPassengers()) {
            this.pickUp(player);
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    private void pickUp(PlayerEntity player) {
        if (!this.isRemoved()) {
            this.discard();
            BedThings.give(player, new ItemStack(BedItems.PLANE));
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (!this.getWorld().isClient() && source.getAttacker() instanceof PlayerEntity player && !this.hasPassengers()) {
            this.pickUp(player);
            return true;
        }
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        this.follow();
        this.rollWas = this.roll;
        LivingEntity pilot = this.getControllingPassenger();
        if (this.isLogicalSideForUpdatingMovement()) {
            if (this.isOnGround()) {
                this.pace *= 0.82;
            } else if (pilot != null) {
                float yaw = MathHelper.clamp(MathHelper.wrapDegrees(pilot.getYaw() - this.getYaw()), -4.5F, 4.5F), pitch = MathHelper.clamp(MathHelper.clamp(pilot.getPitch(), -30.0F, 55.0F) - this.getPitch(), -3.0F, 3.0F);
                this.setYaw(this.getYaw() + yaw);
                this.setPitch(this.getPitch() + pitch);
            }
            double p = Math.toRadians(this.getPitch());
            // nose down it gathers speed; nose up it spends it
            this.pace += Math.sin(p) * 0.035 + (GLIDES - this.pace) * 0.012;
            this.pace = MathHelper.clamp(this.pace, 0.0, 1.7);
            double lift = MathHelper.clamp(this.pace / GLIDES, 0.0, 1.0);
            Vec3d nose = Vec3d.fromPolar(this.getPitch(), this.getYaw()).multiply(this.pace);
            double fall = SINKS + (1.0 - lift) * 0.4;
            this.setVelocity(nose.x, this.isOnGround() ? -0.08 : nose.y - fall, nose.z);
            this.move(MovementType.SELF, this.getVelocity());
            if (this.horizontalCollision) {
                this.pace *= 0.3;
            }
        } else {
            this.setVelocity(Vec3d.ZERO);
        }
        this.roll += (MathHelper.clamp(MathHelper.wrapDegrees(this.getYaw() - this.prevYaw) * 7.0F, -38.0F, 38.0F) - this.roll) * 0.18F;
        if (!this.getWorld().isClient()) {
            this.still = this.gone().lengthSquared() < 0.004 ? this.still + 1 : 0;
            if (pilot != null) {
                pilot.fallDistance = 0.0F;
                if (pilot instanceof net.minecraft.server.network.ServerPlayerEntity sp && sp.networkHandler != null) {
                    // a server where nobody may fly takes a plane whose nose is up for one who cheats
                    ((com.windykindy49.dreamrift.mixin.bed.FloatingAccessor)sp.networkHandler).dreamrift$vehicleFloats(0);
                }
            }
            // (in the air it only stands still when nothing has been heard of its pilot for a moment)
            if (this.still > (this.getWorld().isSpaceEmpty(this, this.getBoundingBox().expand(0.12)) ? 60 : 8)) {
                // landed: whoever flew it has it in their hand again
                Entity by = this.getFirstPassenger();
                this.removeAllPassengers();
                if (by instanceof PlayerEntity player) {
                    this.pickUp(player);
                } else if (this.age > 1200) {
                    this.dropStack(new ItemStack(BedItems.PLANE));
                    this.discard();
                }
            }
        }
    }

    @Override
    protected void fall(double heightDifference, boolean onGround, net.minecraft.block.BlockState state, net.minecraft.util.math.BlockPos landedPosition) {
        this.fallDistance = 0.0F;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }
}
