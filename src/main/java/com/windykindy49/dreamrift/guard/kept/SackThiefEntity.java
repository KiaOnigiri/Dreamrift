package com.windykindy49.dreamrift.guard.kept;

import com.windykindy49.dreamrift.entity.SleeplessEntity;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** A small one with a sack on its back. It comes for what lies about at night, in a straight line and through whatever there is, breaks a piece off, and is away with it. It would sooner run than fight. */
public class SackThiefEntity extends SleeplessEntity {
    private static final TrackedData<Boolean> LOADED = DataTracker.registerData(SackThiefEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final EntityAttributeModifier WEIGHT = new EntityAttributeModifier(UUID.fromString("6c1b5d0e-7f0a-4a53-9d5d-5f1a53ac0d11"), "sack", -0.2, EntityAttributeModifier.Operation.MULTIPLY_TOTAL);
    /** For the eyes: how full its sack is. */
    public float full, wasFull;

    public SackThiefEntity(EntityType<? extends SackThiefEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 3;
    }

    static DefaultAttributeContainer.Builder thief() {
        return HostileEntity.createHostileAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 12.0).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 2.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.31).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 16.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(LOADED, false);
    }

    public boolean loaded() {
        return this.dataTracker.get(LOADED);
    }

    /** With something in its sack it is slower: whoever runs after it catches it. */
    void loads(boolean now) {
        this.dataTracker.set(LOADED, now);
        EntityAttributeInstance pace = this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        pace.removeModifier(WEIGHT.getId());
        if (now) {
            pace.addTemporaryModifier(WEIGHT);
        }
    }

    /** It does not fight. */
    @Override
    public void setTarget(LivingEntity target) {
        super.setTarget(null);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        // (one that has nothing to do here keeps out of everybody's way)
        this.goalSelector.add(1, new FleeEntityGoal<>(this, PlayerEntity.class, 8.0F, 1.0, 1.2) {
            @Override
            public boolean canStart() {
                return !SackThiefEntity.this.pulls() && super.canStart();
            }
        });
    }

    @Override
    public void tick() {
        super.tick();
        this.wasFull = this.full;
        this.full += ((this.loaded() ? 1.0F : 0.0F) - this.full) * 0.3F;
    }

    @Override
    protected boolean wakes() {
        return false;
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (this.pulls()) {
            Comers.forgets(this);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return KeptThings.THIEF_MUTTERS;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return KeptThings.THIEF_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return KeptThings.THIEF_DIES;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(KeptThings.THIEF_STEPS, 0.25F, 0.95F + this.random.nextFloat() * 0.1F);
    }
}
