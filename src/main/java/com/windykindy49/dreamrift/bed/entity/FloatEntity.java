package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.room.Theme;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** What floats, for whoever cannot swim for long: a little boat, a saucer that has come down on water, a swan, a rubber dinosaur, a tub. One can stand on it, and two can sit in it. */
public class FloatEntity extends Ride {
    private static final TrackedData<Byte> THEME = DataTracker.registerData(FloatEntity.class, TrackedDataHandlerRegistry.BYTE);
    private double pace;
    private float turning;
    /** For whoever looks: how far it dips, and to which side. */
    public float rock, rockWas;

    public FloatEntity(EntityType<? extends FloatEntity> type, World world) {
        super(type, world);
        this.setStepHeight(0.6F);
    }

    public void of(Theme theme) {
        this.dataTracker.set(THEME, (byte)theme.ordinal());
    }

    public Theme theme() {
        return Theme.of(this.dataTracker.get(THEME));
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(THEME, (byte)0);
    }

    @Override
    protected double[] seat(int n) {
        return new double[]{n == 0 ? 0.5 : -0.9, 0.55};
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengerList().size() < 2;
    }

    @Override
    public boolean isCollidable() {
        return true;
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (hand == Hand.OFF_HAND) {
            return ActionResult.PASS;
        }
        return this.getWorld().isClient() ? ActionResult.SUCCESS : this.mount(player) ? ActionResult.CONSUME : ActionResult.PASS;
    }

    /** How high the water stands over its keel, or nothing where there is none. */
    private double water() {
        double top = -1.0;
        for (int y = MathHelper.floor(this.getY()) - 1; y <= MathHelper.floor(this.getY()) + 3; y++) {
            BlockPos p = new BlockPos(MathHelper.floor(this.getX()), y, MathHelper.floor(this.getZ()));
            FluidState f = this.getWorld().getFluidState(p);
            if (f.isIn(FluidTags.WATER)) {
                top = y + f.getHeight(this.getWorld(), p) - this.getY();
            }
        }
        return top;
    }

    @Override
    public void tick() {
        super.tick();
        this.follow();
        this.rockWas = this.rock;
        LivingEntity who = this.getControllingPassenger();
        if (this.isLogicalSideForUpdatingMovement()) {
            double deep = this.water();
            Vec3d want = who == null ? Vec3d.ZERO : asked(who), v = this.getVelocity();
            boolean floats = deep > 0.0;
            double goal = !floats ? 0.0 : want.z > 0.0 ? 0.42 : want.z < 0.0 ? -0.16 : 0.0;
            this.pace += (goal - this.pace) * 0.06;
            this.turning += ((float)(want.x > 0.0 ? -1.0 : want.x < 0.0 ? 1.0 : 0.0) * (floats ? 4.4F : 0.0F) - this.turning) * 0.2F;
            this.setYaw(this.getYaw() + this.turning);
            Vec3d ahead = Vec3d.fromPolar(0.0F, this.getYaw());
            double up = floats ? v.y * 0.72 + MathHelper.clamp(deep - 0.55, -0.3, 1.2) * 0.10 : v.y - 0.06;
            this.setVelocity(ahead.x * this.pace, up, ahead.z * this.pace);
            this.move(MovementType.SELF, this.getVelocity());
            if (this.horizontalCollision) {
                this.pace *= -0.3;
            }
            if (this.isOnGround() && this.getVelocity().y < 0.0) {
                this.setVelocity(this.getVelocity().multiply(1.0, 0.0, 1.0));
            }
        } else {
            this.setVelocity(Vec3d.ZERO);
        }
        this.rock += (MathHelper.wrapDegrees(this.getYaw() - this.prevYaw) * 1.6F - this.rock) * 0.2F;
        for (Entity e : this.getPassengerList()) {
            e.fallDistance = 0.0F;
        }
    }

    @Override
    public void updatePassengerPosition(Entity passenger, PositionUpdater updater) {
        super.updatePassengerPosition(passenger, updater);
        this.turnWith(passenger, this.getYaw() - this.prevYaw);
    }

    @Override
    protected void fall(double heightDifference, boolean onGround, net.minecraft.block.BlockState state, BlockPos landedPosition) {
        this.fallDistance = 0.0F;
    }

    @Override
    public boolean isPushedByFluids() {
        return false;
    }

    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }
}
