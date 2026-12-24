package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.item.BedItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** The clockwork car. It takes two; it goes for as long as it is wound, and it is wound by its key, by hand a little or with the great key all the way. */
public class CarEntity extends Ride {
    private static final TrackedData<Integer> WOUND = DataTracker.registerData(CarEntity.class, TrackedDataHandlerRegistry.INTEGER);
    /** How long a car that is fully wound goes, in ticks. */
    public static int WINDS = 1600;
    /** How fast it goes, in blocks a tick. */
    public static double PACE = 0.62;
    private double pace;
    private float turning;
    public float wheels, wheelsWas, key, keyWas, lean;

    public CarEntity(EntityType<? extends CarEntity> type, World world) {
        super(type, world);
        this.setStepHeight(1.05F);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(WOUND, 0);
    }

    public int wound() {
        return this.dataTracker.get(WOUND);
    }

    public void wind(int by) {
        this.dataTracker.set(WOUND, MathHelper.clamp(this.wound() + by, 0, WINDS));
    }

    @Override
    protected double[] seat(int n) {
        return new double[]{n == 0 ? 0.25 : -0.75, 0.55};
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengerList().size() < 2;
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        ItemStack held = player.getStackInHand(hand);
        if (hand == Hand.OFF_HAND) {
            return ActionResult.PASS;
        }
        if (held.isOf(BedItems.KEY) || player.isSneaking() && held.isEmpty() && this.wound() < WINDS / 4) {
            if (!this.getWorld().isClient()) {
                this.wind(held.isOf(BedItems.KEY) ? WINDS / 5 : WINDS / 12);
                this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), BedSounds.CAR_WIND, SoundCategory.PLAYERS, 0.8F, 0.8F + this.wound() / (float)WINDS * 0.5F);
            }
            return ActionResult.success(this.getWorld().isClient());
        }
        if (player.isSneaking()) {
            // taken up again
            if (!this.getWorld().isClient() && !this.hasPassengers()) {
                this.discard();
                BedThings.give(player, new ItemStack(BedItems.CAR));
            }
            return ActionResult.success(this.getWorld().isClient());
        }
        return this.getWorld().isClient() ? ActionResult.SUCCESS : this.mount(player) ? ActionResult.CONSUME : ActionResult.PASS;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (!this.getWorld().isClient() && !this.isRemoved() && source.getAttacker() instanceof PlayerEntity player && !this.hasPassengers()) {
            this.discard();
            BedThings.give(player, new ItemStack(BedItems.CAR));
            return true;
        }
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        this.follow();
        LivingEntity driver = this.getControllingPassenger();
        this.wheelsWas = this.wheels;
        this.keyWas = this.key;
        if (this.isLogicalSideForUpdatingMovement()) {
            Vec3d want = driver == null || this.wound() <= 0 ? Vec3d.ZERO : asked(driver);
            // it goes by its spring: forwards hard, backwards slowly
            double goal = want.z > 0.0 ? PACE : want.z < 0.0 ? -PACE * 0.4 : 0.0;
            this.pace += (goal - this.pace) * (Math.abs(goal) > Math.abs(this.pace) ? 0.07 : 0.05);
            double grip = MathHelper.clamp(this.pace / PACE * 1.6, -1.0, 1.0);
            this.turning += ((float)(want.x > 0.0 ? -1.0 : want.x < 0.0 ? 1.0 : 0.0) * 5.2F - this.turning) * 0.25F;
            this.setYaw(this.getYaw() + this.turning * (float)grip);
            Vec3d ahead = Vec3d.fromPolar(0.0F, this.getYaw()), v = this.getVelocity();
            this.setVelocity(ahead.x * this.pace, v.y - 0.07, ahead.z * this.pace);
            this.move(MovementType.SELF, this.getVelocity());
            if (this.horizontalCollision) {
                this.pace *= -0.25;
            }
            if (this.isOnGround() && this.getVelocity().y < 0.0) {
                this.setVelocity(this.getVelocity().multiply(1.0, 0.0, 1.0));
            }
        } else {
            this.setVelocity(Vec3d.ZERO);
        }
        double gone = (this.getX() - this.prevX) * -MathHelper.sin(this.getYaw() * 0.017453292F) + (this.getZ() - this.prevZ) * MathHelper.cos(this.getYaw() * 0.017453292F);
        this.wheels += (float)gone * 110.0F;
        this.key -= (float)Math.abs(gone) * 40.0F;
        this.lean += (MathHelper.clamp(MathHelper.wrapDegrees(this.getYaw() - this.prevYaw) * 1.4F, -9.0F, 9.0F) - this.lean) * 0.3F;
        if (!this.getWorld().isClient()) {
            boolean goes = Math.abs(gone) > 0.03 && driver != null;
            if (goes) {
                this.wind(-1);
                if (this.age % 12 == 0) {
                    com.windykindy49.dreamrift.bed.night.Child.loud(this, 0.3F);
                    this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), BedSounds.CAR_GO, SoundCategory.PLAYERS, 0.35F, 0.85F + (float)Math.abs(gone) * 0.5F);
                }
                // what it drives into is thrown aside
                for (LivingEntity e : this.getWorld().getEntitiesByClass(LivingEntity.class, this.getBoundingBox().expand(0.4), e -> e.isAlive() && !this.isConnectedThroughVehicle(e) && (e instanceof Foe || e instanceof net.minecraft.entity.mob.HostileEntity))) {
                    if (e.damage(this.getDamageSources().mobProjectile(this, driver), (float)Math.min(8.0, Math.abs(gone) * 12.0))) {
                        Vec3d push = e.getPos().subtract(this.getPos()).multiply(1.0, 0.0, 1.0).normalize();
                        e.addVelocity(push.x * 0.6, 0.35, push.z * 0.6);
                    }
                }
            }
        }
    }

    @Override
    public void updatePassengerPosition(Entity passenger, PositionUpdater updater) {
        super.updatePassengerPosition(passenger, updater);
        this.turnWith(passenger, this.getYaw() - this.prevYaw);
    }

    @Override
    protected void fall(double heightDifference, boolean onGround, net.minecraft.block.BlockState state, net.minecraft.util.math.BlockPos landedPosition) {
        this.fallDistance = 0.0F;
        for (Entity e : this.getPassengerList()) {
            e.fallDistance = Math.min(e.fallDistance, 3.0F);
        }
    }

    @Override
    public ItemStack getPickBlockStack() {
        return new ItemStack(BedItems.CAR);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        this.dataTracker.set(WOUND, nbt.getInt("wound"));
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putInt("wound", this.wound());
    }
}
