package com.windykindy49.dreamrift.guard.kept;

import com.windykindy49.dreamrift.entity.SleeplessEntity;
import com.windykindy49.dreamrift.registry.ModParticles;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** A hare that is made of dusk, and as hard to hold: walls are nothing to it, and struck it is a puff of dust. It harms nobody; but it has a good nose, and a flower lasts it for one bite. */
public class DuskHareEntity extends SleeplessEntity {
    public DuskHareEntity(EntityType<? extends DuskHareEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 1;
    }

    static DefaultAttributeContainer.Builder hare() {
        return HostileEntity.createHostileAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 3.0).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 0.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.33).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 16.0);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.add(1, new FleeEntityGoal<>(this, PlayerEntity.class, 8.0F, 1.0, 1.3) {
            @Override
            public boolean canStart() {
                return !DuskHareEntity.this.pulls() && super.canStart();
            }
        });
    }

    @Override
    public void setTarget(LivingEntity target) {
        super.setTarget(null);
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
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (this.getWorld() instanceof ServerWorld w) {
            w.spawnParticles(ModParticles.NIGHT_DUST, this.getX(), this.getBodyY(0.6), this.getZ(), 18, 0.25, 0.2, 0.25, 0.03);
            this.discard();
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return KeptThings.HARE_SNIFFS;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return KeptThings.HARE_GONE;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return KeptThings.HARE_GONE;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(KeptThings.HARE_HOPS, 0.2F, 0.95F + this.random.nextFloat() * 0.1F);
    }
}
