package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.core.TerrorFight;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.UUID;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The shadow of the Night Terror, which stands in the nightmare its sleepers share. It has the shape of the Terror and none of its
 * tricks: it walks and it strikes, and now and then it is suddenly where the dreamer is. Wounding it opens the body in the waking world;
 * felling it strikes the body down and wakes every sleeper of the fight.
 */
public class TerrorShadowEntity extends HostileEntity {
    private UUID boss;
    private int leapIn = 120;

    public TerrorShadowEntity(EntityType<? extends TerrorShadowEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 0;
        this.setPersistent();
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return HostileEntity.createHostileAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 50.0).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 6.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 40.0).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.7);
    }

    public void setup(UUID boss, int level, int players) {
        this.boss = boss;
        double health = (50.0 + 25.0 * (Math.max(1, players) - 1)) * (1.0 + 0.3 * (level - 1));
        this.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(health);
        this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(5.0 + level);
        this.setHealth((float)health);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.0, true));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 24.0F));
        this.targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, false));
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        LivingEntity target = this.getTarget();
        if (target != null && --this.leapIn <= 0 && this.squaredDistanceTo(target) > 5.0 * 5.0) {
            // it is a shadow: it does not have to cross the floor
            this.leapIn = 140 + this.random.nextInt(80);
            ServerWorld world = (ServerWorld)this.getWorld();
            world.spawnParticles(ModParticles.NIGHTMARE_DUST, this.getX(), this.getBodyY(0.5), this.getZ(), 24, 0.4, 0.9, 0.4, 0.02);
            Vec3d behind = target.getPos().subtract(target.getRotationVec(1.0F).multiply(2.5, 0.0, 2.5));
            if (world.getBlockState(net.minecraft.util.math.BlockPos.ofFloored(behind).down()).isSolidBlock(world, net.minecraft.util.math.BlockPos.ofFloored(behind).down())) {
                this.requestTeleport(behind.x, target.getY(), behind.z);
                this.playSound(ModSounds.NIGHTMARE_LUNGE, 1.2F, 0.8F);
            }
        }
        if (this.getY() < this.getWorld().getBottomY() + 60 && this.age % 20 == 0 && this.boss != null) {
            // it cannot be pushed out of the dream: it comes back to the middle of the hall
            net.minecraft.util.math.BlockPos o = com.windykindy49.dreamrift.core.DreamWorld.origin(fightPlot());
            this.requestTeleport(o.getX() + 0.5, o.getY(), o.getZ() + 3.5);
        }
    }

    private int fightPlot() {
        TerrorFight f = TerrorFight.byBoss(this.boss);
        return f == null ? 0 : f.plot;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean hurt = super.damage(source, amount);
        if (hurt && !this.getWorld().isClient()) {
            TerrorFight f = TerrorFight.byBoss(this.boss);
            if (f != null) {
                f.shadowWounded((ServerWorld)this.getWorld(), source.getAttacker());
            }
        }
        return hurt;
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (!this.getWorld().isClient()) {
            TerrorFight f = TerrorFight.byBoss(this.boss);
            if (f != null) {
                f.shadowDown(this.getServer());
            }
        }
    }

    @Override
    public boolean canHaveStatusEffect(net.minecraft.entity.effect.StatusEffectInstance effect) {
        return effect.getEffectType() != ModEffects.SLEEP && effect.getEffectType() != ModEffects.DROWSINESS && super.canHaveStatusEffect(effect);
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
        return false;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (this.boss != null) {
            nbt.putUuid("Boss", this.boss);
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.boss = nbt.containsUuid("Boss") ? nbt.getUuid("Boss") : null;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.TERROR_SHADOW_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.TERROR_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.TERROR_DEATH;
    }

    /** On Peaceful the game takes its monsters away. This one stands in a place of the mod that is built upon it, and stays: its blow does no harm there, as the game has it. */
    @Override
    protected boolean isDisallowedInPeaceful() {
        return false;
    }
}
