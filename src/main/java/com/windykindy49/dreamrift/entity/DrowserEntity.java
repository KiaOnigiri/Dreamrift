package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * A little cloud of sand and mist with a light inside that hangs over sleepers at night. It leaves everyone alone; struck, it showers
 * the striker with sleepy sand. It is gone at dawn.
 */
public class DrowserEntity extends PathAwareEntity {
    private BlockPos anchor;
    private LivingEntity grudge;
    private int grudgeTicks;
    private int throwCooldown;
    private float phase;

    public DrowserEntity(EntityType<? extends DrowserEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.phase = this.random.nextFloat() * 6.28F;
        this.experiencePoints = 3;
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 14.0).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 16.0);
    }

    public void setAnchor(BlockPos anchor) {
        this.anchor = anchor;
    }

    public boolean isAngry() {
        return this.grudgeTicks > 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            if (this.random.nextInt(2) == 0) {
                this.getWorld().addParticle(ModParticles.SAND_CLOUD, this.getParticleX(0.7), this.getY() + this.random.nextDouble() * 0.9, this.getParticleZ(0.7), 0.0, -0.02, 0.0);
            }
        }
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        ServerWorld world = (ServerWorld)this.getWorld();
        if (world.isDay() && !this.isPersistent()) {
            world.spawnParticles(ModParticles.SAND_CLOUD, this.getX(), this.getY() + 0.5, this.getZ(), 24, 0.4, 0.4, 0.4, 0.02);
            this.discard();
            return;
        }
        if (this.anchor == null) {
            this.anchor = this.getBlockPos().down(2);
        }
        this.phase += 0.05F;
        Vec3d hover = new Vec3d(this.anchor.getX() + 0.5 + MathHelper.cos(this.phase) * 1.2, this.anchor.getY() + 2.6 + MathHelper.sin(this.phase * 0.7F) * 0.3,
            this.anchor.getZ() + 0.5 + MathHelper.sin(this.phase) * 1.2);
        Vec3d to = hover.subtract(this.getPos());
        Vec3d v = this.getVelocity().multiply(0.85).add(to.multiply(0.02));
        if (v.lengthSquared() > 0.04) {
            v = v.normalize().multiply(0.2);
        }
        this.setVelocity(v);
        if (this.grudgeTicks > 0) {
            this.grudgeTicks--;
            if (this.grudge == null || !this.grudge.isAlive() || this.grudge.squaredDistanceTo(this) > 256.0) {
                this.grudgeTicks = 0;
            } else {
                this.getLookControl().lookAt(this.grudge, 30.0F, 30.0F);
                if (this.throwCooldown-- <= 0 && this.canSee(this.grudge)) {
                    this.throwCooldown = 35;
                    SleepySandEntity sand = new SleepySandEntity(world, this);
                    Vec3d aim = this.grudge.getEyePos().subtract(this.getEyePos());
                    sand.setVelocity(aim.x, aim.y + aim.horizontalLength() * 0.12, aim.z, 0.9F, 4.0F);
                    world.spawnEntity(sand);
                    world.playSound(null, this.getBlockPos(), ModSounds.DROWSER_SAND, SoundCategory.NEUTRAL, 0.8F, 1.0F);
                }
            }
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean hurt = super.damage(source, amount);
        if (hurt && source.getAttacker() instanceof LivingEntity attacker && attacker != this) {
            this.grudge = attacker;
            this.grudgeTicks = 200;
            this.throwCooldown = 10;
        }
        return hurt;
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void fall(double heightDifference, boolean onGround, BlockState state, BlockPos landedPosition) {
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (this.anchor != null) {
            nbt.put("Anchor", NbtHelper.fromBlockPos(this.anchor));
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("Anchor")) {
            this.anchor = NbtHelper.toBlockPos(nbt.getCompound("Anchor"));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.DROWSER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.DROWSER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.DROWSER_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return 0.5F;
    }
}
