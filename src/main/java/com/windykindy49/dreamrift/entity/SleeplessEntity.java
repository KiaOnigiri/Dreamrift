package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;

/**
 * One of the Sleepless. From afar a traveller with a lantern; close by, the lantern is its eyes. It cannot bear that anyone sleeps:
 * it wakes every sleeper around it and walks to them. It keeps to dark forests and swamps at night, and comes for whoever holds back the dawn.
 */
public class SleeplessEntity extends HostileEntity {
    public static double WAKE_RADIUS = 10.0;
    private BlockPos quarry;

    public SleeplessEntity(EntityType<? extends SleeplessEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 6;
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return HostileEntity.createHostileAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 24.0).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 4.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.27).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0);
    }

    public static boolean canSpawn(EntityType<SleeplessEntity> type, ServerWorldAccess world, SpawnReason reason, BlockPos pos, Random random) {
        return !world.toServerWorld().isDay() && HostileEntity.canSpawnInDark(type, world, reason, pos, random);
    }

    public void setQuarry(BlockPos quarry) {
        this.quarry = quarry;
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new GoToBodyGoal());
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.8));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 12.0F));
        this.goalSelector.add(7, new LookAroundGoal(this));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        ServerWorld world = (ServerWorld)this.getWorld();
        if (world.isDay() && world.isSkyVisible(this.getBlockPos()) && this.age % 20 == 0) {
            // it does not burn: daylight simply has no place for it
            world.spawnParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getBodyY(0.5), this.getZ(), 20, 0.3, 0.6, 0.3, 0.01);
            this.discard();
            return;
        }
        if (this.age % 40 == 0) {
            boolean woke = false;
            for (Entity e : world.getOtherEntities(this, this.getBoundingBox().expand(WAKE_RADIUS), e -> Slumber.sleeps(e) && !(e instanceof SleepingBodyEntity))) {
                woke |= Slumber.rouse(e);
            }
            if (woke) {
                world.playSound(null, this.getBlockPos(), ModSounds.SLEEPLESS_WAKE, SoundCategory.HOSTILE, 1.0F, 1.0F);
            }
        }
    }

    /** Walks to the nearest sleeping body, or to the place it was sent to, and strikes the body: the blow is what wakes its owner. */
    private final class GoToBodyGoal extends Goal {
        private SleepingBodyEntity body;
        private int repath;

        GoToBodyGoal() {
            this.setControls(EnumSet.of(Control.MOVE, Control.LOOK));
        }

        @Override
        public boolean canStart() {
            if (SleeplessEntity.this.getTarget() != null) {
                return false;
            }
            List<SleepingBodyEntity> near = SleeplessEntity.this.getWorld().getEntitiesByClass(SleepingBodyEntity.class, SleeplessEntity.this.getBoundingBox().expand(24.0), e -> !e.isRemoved());
            this.body = near.isEmpty() ? null : near.get(0);
            for (SleepingBodyEntity b : near) {
                if (b.squaredDistanceTo(SleeplessEntity.this) < this.body.squaredDistanceTo(SleeplessEntity.this)) {
                    this.body = b;
                }
            }
            return this.body != null || SleeplessEntity.this.quarry != null;
        }

        @Override
        public boolean shouldContinue() {
            return SleeplessEntity.this.getTarget() == null && (this.body != null && !this.body.isRemoved() || this.body == null && SleeplessEntity.this.quarry != null);
        }

        @Override
        public void tick() {
            SleeplessEntity self = SleeplessEntity.this;
            if (this.body != null) {
                self.getLookControl().lookAt(this.body, 30.0F, 30.0F);
                if (this.repath-- <= 0) {
                    this.repath = 10;
                    self.getNavigation().startMovingTo(this.body, 1.0);
                }
                if (self.squaredDistanceTo(this.body) < 4.0) {
                    self.swingHand(net.minecraft.util.Hand.MAIN_HAND);
                    this.body.damage(self.getDamageSources().mobAttack(self), (float)self.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE));
                    this.body = null;
                    self.quarry = null;
                }
            } else if (self.quarry != null) {
                if (this.repath-- <= 0) {
                    this.repath = 20;
                    self.getNavigation().startMovingTo(self.quarry.getX() + 0.5, self.quarry.getY(), self.quarry.getZ() + 0.5, 1.0);
                }
                if (self.quarry.isWithinDistance(self.getPos(), 3.0)) {
                    self.quarry = null;
                }
            }
        }

        @Override
        public void stop() {
            this.body = null;
        }
    }

    @Override
    public boolean tryAttack(Entity target) {
        boolean hit = super.tryAttack(target);
        if (hit && target instanceof LivingEntity living) {
            Slumber.rouse(living);
        }
        return hit;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (this.quarry != null) {
            nbt.put("Quarry", NbtHelper.fromBlockPos(this.quarry));
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("Quarry")) {
            this.quarry = NbtHelper.toBlockPos(nbt.getCompound("Quarry"));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.SLEEPLESS_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.SLEEPLESS_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SLEEPLESS_DEATH;
    }

    @Override
    protected void playStepSound(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        this.playSound(ModSounds.SLEEPLESS_STEP, 0.2F, 0.95F + this.random.nextFloat() * 0.1F);
    }
}
