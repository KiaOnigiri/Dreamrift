package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/**
 * A nightmare in the flesh. It has no mind of its own: the rule of the nightmare moves it. It can be struck down, which only drives
 * the nightmare off till the next night.
 */
public class NightmareEntity extends HostileEntity {
    public static final int HEART = 0, CHASE = 1, SILENCE = 2, DOUBLE = 3, MIRE = 4;
    private static final TrackedData<Integer> MODE = DataTracker.registerData(NightmareEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> LOWERED = DataTracker.registerData(NightmareEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> HELD = DataTracker.registerData(NightmareEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Optional<UUID>> FACE = DataTracker.registerData(NightmareEntity.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);
    private int hitCooldown;
    private int moveIn;

    public NightmareEntity(EntityType<? extends NightmareEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 0;
        this.setPersistent();
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return HostileEntity.createHostileAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 60.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.27)
            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 6.0).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 96.0).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0)
            .add(EntityAttributes.GENERIC_ARMOR, 4.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(MODE, HEART);
        this.dataTracker.startTracking(LOWERED, false);
        this.dataTracker.startTracking(HELD, false);
        this.dataTracker.startTracking(FACE, Optional.empty());
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(8, new LookAtEntityGoal(this, PlayerEntity.class, 48.0F));
    }

    public int getMode() {
        return this.dataTracker.get(MODE);
    }

    public void setMode(int mode) {
        this.dataTracker.set(MODE, mode);
    }

    /** The double has lowered its blade. */
    public boolean isLowered() {
        return this.dataTracker.get(LOWERED);
    }

    public void setLowered(boolean lowered) {
        this.dataTracker.set(LOWERED, lowered);
    }

    /** Held in place by a look. */
    public boolean isHeld() {
        return this.dataTracker.get(HELD);
    }

    /** Whose face the double wears. */
    public UUID getFace() {
        return this.dataTracker.get(FACE).orElse(null);
    }

    public void setFace(UUID face) {
        this.dataTracker.set(FACE, Optional.ofNullable(face));
    }

    /** Goes after {@code target} at this many times its own pace. */
    public void pursue(Entity target, double pace) {
        if (com.windykindy49.dreamrift.bed.Badges.unnoticed(target)) {
            // (it has not noticed them yet)
            this.stand(false);
            return;
        }
        this.dataTracker.set(HELD, false);
        if (--this.moveIn <= 0 || this.getNavigation().isIdle()) {
            this.moveIn = 6;
            this.getNavigation().startMovingTo(target, pace);
        }
        this.getLookControl().lookAt(target, 30.0F, 30.0F);
    }

    public void goTo(double x, double y, double z, double pace) {
        this.dataTracker.set(HELD, false);
        if (--this.moveIn <= 0 || this.getNavigation().isIdle()) {
            this.moveIn = 6;
            this.getNavigation().startMovingTo(x, y, z, pace);
        }
    }

    /** Stands where it is; {@code held} when it is a look that holds it. */
    public void stand(boolean held) {
        this.dataTracker.set(HELD, held);
        this.getNavigation().stop();
        this.setVelocity(0.0, this.getVelocity().y, 0.0);
        this.moveIn = 0;
    }

    /** Strikes if the victim is within reach and the last blow is far enough behind. */
    public boolean strike(LivingEntity victim, float damage) {
        if (this.hitCooldown > 0 || this.squaredDistanceTo(victim) > 6.3 || !this.isAlive() || com.windykindy49.dreamrift.bed.Badges.unnoticed(victim)) {
            return false;
        }
        this.hitCooldown = 30;
        this.swingHand(Hand.MAIN_HAND);
        if (!com.windykindy49.dreamrift.bed.Badges.takes(victim)) {
            victim.damage(this.getDamageSources().mobAttack(this), damage);
        }
        this.playSound(ModSounds.NIGHTMARE_STRIKE, 1.0F, 1.0F);
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.hitCooldown > 0) {
            this.hitCooldown--;
        }
        if (this.getWorld().isClient() && this.getMode() != DOUBLE && this.age % 2 == 0) {
            this.getWorld().addParticle(ModParticles.NIGHTMARE_DUST, this.getParticleX(0.6), this.getRandomBodyY(), this.getParticleZ(0.6), 0.0, 0.01, 0.0);
        }
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return this.getMode() == DOUBLE && !source.isOf(net.minecraft.entity.damage.DamageTypes.GENERIC_KILL) && !source.isOf(net.minecraft.entity.damage.DamageTypes.OUT_OF_WORLD)
            || super.isInvulnerableTo(source);
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean isFireImmune() {
        return true;
    }

    /** On Peaceful the game takes its monsters away. This one stands in a place of the mod that is built upon it, and stays: its blow does no harm there, as the game has it. */
    @Override
    protected boolean isDisallowedInPeaceful() {
        return false;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }

    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.getMode() == DOUBLE ? null : ModSounds.NIGHTMARE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.NIGHTMARE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.NIGHTMARE_DEATH;
    }

    @Override
    public int getMinAmbientSoundDelay() {
        return 160;
    }

    @Override
    protected void playStepSound(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        this.playSound(ModSounds.NIGHTMARE_STEP, 0.3F, 0.95F + this.random.nextFloat() * 0.1F);
    }
}
