package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvent;
import net.minecraft.world.World;

/**
 * A keeper of the abode of sleepwalkers. It walks its rounds asleep and harms no one, until it is woken: by a blow, by someone running
 * near, by someone walking right up to it. Awake it strikes; left alone a while, it drifts back into its sleep.
 */
public class SleepwalkerEntity extends HostileEntity {
    private static final TrackedData<Boolean> AWAKE = DataTracker.registerData(SleepwalkerEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private int calm;

    public SleepwalkerEntity(EntityType<? extends SleepwalkerEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 6;
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return HostileEntity.createHostileAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 26.0).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 5.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 20.0).add(EntityAttributes.GENERIC_ARMOR, 2.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(AWAKE, false);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.15, false) {
            @Override
            public boolean canStart() {
                return SleepwalkerEntity.this.isAwake() && super.canStart();
            }

            @Override
            public boolean shouldContinue() {
                return SleepwalkerEntity.this.isAwake() && super.shouldContinue();
            }
        });
        this.goalSelector.add(5, new WanderAroundGoal(this, 0.55, 40));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F) {
            @Override
            public boolean canStart() {
                return SleepwalkerEntity.this.isAwake() && super.canStart();
            }
        });
    }

    public boolean isAwake() {
        return this.dataTracker.get(AWAKE);
    }

    /** Asleep on its feet: what the spindle, the spinning wheel and dream sight take for a sleeper. */
    public boolean isSleepwalking() {
        return !this.isAwake() && this.isAlive();
    }

    public void wake(LivingEntity by) {
        if (!this.isAwake()) {
            this.dataTracker.set(AWAKE, true);
            this.playSound(ModSounds.SLEEPLESS_WAKE, 0.8F, 0.7F);
        }
        this.calm = 0;
        if (by != null && !(by instanceof PlayerEntity p && (p.isCreative() || p.isSpectator()))) {
            this.setTarget(by);
        }
    }

    public void lull() {
        this.dataTracker.set(AWAKE, false);
        this.setTarget(null);
        this.getNavigation().stop();
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (this.hasStatusEffect(ModEffects.SLEEP)) {
            // sand lays even a waking keeper down; it wakes into its old walk
            if (this.isAwake()) {
                this.lull();
            }
            return;
        }
        if (this.isAwake()) {
            LivingEntity target = this.getTarget();
            if (target == null || !target.isAlive() || this.squaredDistanceTo(target) > 24.0 * 24.0) {
                this.setTarget(null);
                if (++this.calm > 300) {
                    this.lull();
                }
            } else {
                this.calm = 0;
            }
        } else if (this.age % 5 == 0) {
            PlayerEntity near = this.getWorld().getClosestPlayer(this.getX(), this.getY(), this.getZ(), 5.0, e -> e instanceof PlayerEntity p && !p.isCreative() && !p.isSpectator()
                && !com.windykindy49.dreamrift.item.MidnightItems.quiet(p) && (p.isSprinting() || !p.isSneaking() && p.squaredDistanceTo(this) < 2.5 * 2.5));
            if (near != null) {
                this.wake(near);
            }
        }
    }

    @Override
    public void tickMovement() {
        super.tickMovement();
        if (this.getWorld().isClient() && !this.isAwake() && this.age % 30 == 0) {
            this.getWorld().addParticle(ModParticles.ZZZ, this.getX(), this.getY() + this.getHeight() + 0.2, this.getZ(), 0.01, 0.03, 0.0);
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean hurt = super.damage(source, amount);
        if (hurt && !this.getWorld().isClient() && source.getAttacker() instanceof LivingEntity by) {
            this.wake(by);
        } else if (hurt && !this.getWorld().isClient()) {
            this.wake(null);
        }
        return hurt;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putBoolean("Awake", this.isAwake());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.dataTracker.set(AWAKE, nbt.getBoolean("Awake"));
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
    protected SoundEvent getAmbientSound() {
        return this.isAwake() ? ModSounds.SLEEPLESS_AMBIENT : ModSounds.SLEEPWALKER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.SLEEPWALKER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SLEEPWALKER_DEATH;
    }

    @Override
    protected void playStepSound(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        this.playSound(ModSounds.SLEEPWALKER_STEP, 0.18F, 0.95F + this.random.nextFloat() * 0.1F);
    }

    @Override
    public int getMinAmbientSoundDelay() {
        return this.isAwake() ? 80 : 200;
    }
}
