package com.windykindy49.dreamrift.quiet.entity;

import com.windykindy49.dreamrift.quiet.Comer;
import com.windykindy49.dreamrift.quiet.Duty;
import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.quiet.Stride;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The mosquito that rings by one's ear. It flies straight to the ear of whoever sleeps, and no wall is in its way; there it settles and drinks, and what it drinks is sleep: the belly
 * fills with it and shines. It weighs nothing, and one good slap is the end of it.
 */
public class MosquitoEntity extends HostileEntity implements Comer {
    /** How much of the depth of a sleep its ringing takes in a second, and how much each sting. */
    public static double RINGS = 0.9, STINGS = 2.4;
    private static final TrackedData<Boolean> SITS = DataTracker.registerData(MosquitoEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Byte> FULL = DataTracker.registerData(MosquitoEntity.class, TrackedDataHandlerRegistry.BYTE);
    private final float way, wide;
    private int dazed, drinks;
    /** On the side of whoever looks: how far its legs are drawn in, and how full it is. */
    public float legs, legsBefore, full, fullBefore, roll, rollBefore;

    public MosquitoEntity(EntityType<? extends MosquitoEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 0;
        this.setNoGravity(true);
        this.noClip = true;
        this.way = this.random.nextFloat() * 6.28F;
        this.wide = 0.7F + this.random.nextFloat() * 0.7F;
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return HostileEntity.createHostileAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 2.0).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 1.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.2).add(EntityAttributes.GENERIC_FLYING_SPEED, 0.2);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(SITS, false);
        this.dataTracker.startTracking(FULL, (byte)0);
    }

    @Override
    protected void initGoals() {
    }

    @Override
    protected void mobTick() {
        Duty duty = Duty.of(this);
        if (duty == null) {
            return;
        }
        // (whatever holds it fast, holds it: a thread, or sleep)
        double pace = this.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED) / 0.2;
        if (pace < 0.2) {
            this.sits(false);
            this.setVelocity(this.getVelocity().multiply(0.6));
            return;
        }
        Vec3d ear = duty.head().add(0.0, 0.22, 0.0), to = ear.subtract(this.getPos());
        double far = to.length();
        if (this.dazed > 0) {
            // struck, and not dead: it tumbles through the air, and does not know where it is
            this.dazed--;
            this.sits(false);
            this.setVelocity(this.getVelocity().multiply(0.9).add((this.random.nextDouble() - 0.5) * 0.05, -0.004, (this.random.nextDouble() - 0.5) * 0.05));
            return;
        }
        if (far < 0.45) {
            this.sits(true);
            this.setVelocity(to.multiply(0.4));
            this.setYaw(this.getYaw() + 0.4F);
            duty.beset((float)RINGS / 20.0F);
            if (++this.drinks % 54 == 0) {
                duty.beset((float)STINGS);
                duty.stirs();
                this.dataTracker.set(FULL, (byte)Math.min(100, this.dataTracker.get(FULL) + 25));
                this.playSound(QuietThings.BITE, 0.6F, 0.95F + this.random.nextFloat() * 0.1F);
            }
            return;
        }
        this.sits(false);
        float t = this.age * 0.21F + this.way;
        // from afar it comes high and wide of the way, now on this side and now on that; near by it comes down
        double loose = MathHelper.clamp((far - 0.8) / 7.0, 0.0, 1.0), high = MathHelper.clamp((far - 3.0) / 9.0, 0.0, 1.0) * 2.6;
        Vec3d flat = new Vec3d(-to.z, 0.0, to.x).normalize();
        Vec3d aim = to.add(0.0, high, 0.0).normalize().multiply(0.17 * pace)
            .add(flat.multiply(MathHelper.sin(t) * 0.12 * this.wide * loose)).add(0.0, (MathHelper.sin(t * 1.7F + 1.0F) * 0.07 + MathHelper.sin(t * 5.3F) * 0.03) * loose, 0.0);
        this.setVelocity(this.getVelocity().lerp(aim, 0.22));
        float yaw = (float)(MathHelper.atan2(this.getVelocity().z, this.getVelocity().x) * 57.2957795) - 90.0F;
        this.setYaw(MathHelper.stepUnwrappedAngleTowards(this.getYaw(), yaw, 16.0F));
        this.bodyYaw = this.getYaw();
        this.headYaw = this.getYaw();
    }

    private void sits(boolean now) {
        if (this.dataTracker.get(SITS) != now) {
            this.dataTracker.set(SITS, now);
        }
    }

    @Override
    public void travel(Vec3d movementInput) {
        if (this.isLogicalSideForUpdatingMovement()) {
            this.move(net.minecraft.entity.MovementType.SELF, this.getVelocity());
        }
        this.updateLimbs(false);
    }

    @Override
    public void tick() {
        this.noClip = true;
        super.tick();
        if (this.getWorld().isClient()) {
            this.legsBefore = this.legs;
            this.fullBefore = this.full;
            this.rollBefore = this.roll;
            this.legs += ((this.there() ? 1.0F : 0.0F) - this.legs) * 0.2F;
            this.full += (this.dataTracker.get(FULL) / 100.0F - this.full) * 0.1F;
            this.roll += (MathHelper.clamp(MathHelper.wrapDegrees(this.getYaw() - this.prevYaw) * 2.4F, -28.0F, 28.0F) - this.roll) * 0.2F;
        }
    }

    @Override
    public boolean there() {
        return this.dataTracker.get(SITS);
    }

    @Override
    public Stride stride() {
        return null;
    }

    @Override
    public int light() {
        return 1;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (source.isOf(DamageTypes.DROWN) || source.isOf(DamageTypes.IN_WALL) || source.isOf(DamageTypes.FALL) || source.isOf(DamageTypes.CRAMMING)) {
            return false;
        }
        boolean hurt = super.damage(source, amount);
        if (hurt) {
            this.dazed = 26;
        }
        return hurt;
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        Duty duty = Duty.of(this);
        if (duty != null) {
            duty.fell(this);
        }
    }

    @Override
    protected void updatePostDeath() {
        // it crumples up, and comes down like a leaf
        this.setNoGravity(false);
        this.noClip = false;
        if (!this.getWorld().isClient()) {
            this.setVelocity(this.getVelocity().multiply(0.8).add(0.0, -0.02, 0.0));
            this.move(net.minecraft.entity.MovementType.SELF, this.getVelocity());
        }
        super.updatePostDeath();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushAway(net.minecraft.entity.Entity entity) {
    }

    @Override
    public boolean canBreatheInWater() {
        return true;
    }

    @Override
    protected void fall(double heightDifference, boolean onGround, BlockState state, BlockPos landedPosition) {
    }

    @Override
    protected MoveEffect getMoveEffect() {
        return MoveEffect.NONE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return QuietThings.SQUASHED;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return QuietThings.SQUASHED;
    }

    @Override
    public boolean shouldDropXp() {
        return false;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    protected boolean isDisallowedInPeaceful() {
        return false;
    }
}
