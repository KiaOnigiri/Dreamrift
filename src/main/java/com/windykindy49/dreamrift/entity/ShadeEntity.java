package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

/** A shadow that walks a dream. It wears the shape of whatever the dreamer fears: the creature that killed them, or something from another world. */
public class ShadeEntity extends HostileEntity {
    private static final TrackedData<String> SOURCE = DataTracker.registerData(ShadeEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<Boolean> FROM_DIARY = DataTracker.registerData(ShadeEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    private boolean bedside;

    public ShadeEntity(EntityType<? extends ShadeEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 0;
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return HostileEntity.createHostileAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 24.0).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 4.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.27).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(SOURCE, "minecraft:zombie");
        this.dataTracker.startTracking(FROM_DIARY, false);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.8));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 10.0F));
        this.goalSelector.add(7, new LookAroundGoal(this));
        this.targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    public void setSource(EntityType<?> type) {
        this.dataTracker.set(SOURCE, Registries.ENTITY_TYPE.getId(type).toString());
    }

    public EntityType<?> getSource() {
        return Registries.ENTITY_TYPE.get(new Identifier(this.dataTracker.get(SOURCE)));
    }

    /** Makes this the Shade that stains raise by a bed: weak, it wakes the sleeper and is gone by morning. Nothing falls from it. */
    public void setBedside() {
        this.bedside = true;
        this.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(8.0);
        this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(1.0);
        this.setHealth(8.0F);
    }

    public boolean isBedside() {
        return this.bedside;
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (!this.bedside) {
            return;
        }
        if (this.getWorld().isDay() || this.age > 2400) {
            this.discard();
            return;
        }
        if (this.age % 10 == 0) {
            java.util.List<com.windykindy49.dreamrift.entity.SleepingBodyEntity> bodies = this.getWorld().getEntitiesByClass(com.windykindy49.dreamrift.entity.SleepingBodyEntity.class,
                this.getBoundingBox().expand(10.0), e -> !e.isRemoved());
            if (!bodies.isEmpty()) {
                com.windykindy49.dreamrift.entity.SleepingBodyEntity body = bodies.get(0);
                this.getNavigation().startMovingTo(body, 1.0);
                if (this.squaredDistanceTo(body) < 3.5) {
                    this.swingHand(net.minecraft.util.Hand.MAIN_HAND);
                    body.damage(this.getDamageSources().mobAttack(this), 1.0F);
                }
            }
        }
    }

    @Override
    protected boolean shouldDropLoot() {
        return !this.bedside;
    }

    /**
     * On Peaceful the game takes its monsters away. A Shade of a dream stands where the dream put it, and stays; the one that three
     * stains raise by a bed in the waking world comes of itself to do harm, and goes as the game's monsters go.
     */
    @Override
    protected boolean isDisallowedInPeaceful() {
        return this.bedside;
    }

    /** Whoever has a badge for courage from under the bed is struck the more lightly in their own dream. */
    @Override
    public boolean tryAttack(net.minecraft.entity.Entity target) {
        net.minecraft.entity.attribute.EntityAttributeInstance blow = this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE);
        double was = blow.getBaseValue();
        blow.setBaseValue(was * com.windykindy49.dreamrift.bed.Badges.shade(target));
        boolean struck = super.tryAttack(target);
        blow.setBaseValue(was);
        return struck;
    }

    public void setFromDiary(boolean fromDiary) {
        this.dataTracker.set(FROM_DIARY, fromDiary);
    }

    public boolean isFromDiary() {
        return this.dataTracker.get(FROM_DIARY);
    }

    @Override
    public void tickMovement() {
        super.tickMovement();
        if (this.getWorld().isClient() && this.random.nextInt(3) == 0) {
            this.getWorld().addParticle(ModParticles.NIGHTMARE_DUST, this.getParticleX(0.5), this.getRandomBodyY(), this.getParticleZ(0.5), 0.0, 0.02, 0.0);
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putString("Source", this.dataTracker.get(SOURCE));
        nbt.putBoolean("FromDiary", this.isFromDiary());
        nbt.putBoolean("Bedside", this.bedside);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("Source")) {
            this.dataTracker.set(SOURCE, nbt.getString("Source"));
        }
        this.setFromDiary(nbt.getBoolean("FromDiary"));
        if (nbt.getBoolean("Bedside")) {
            this.setBedside();
        }
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource source) {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.SHADE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.SHADE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SHADE_DEATH;
    }
}
