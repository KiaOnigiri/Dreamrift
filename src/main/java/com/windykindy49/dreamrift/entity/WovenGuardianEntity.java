package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.core.Loom;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.UUID;

/**
 * A woven guardian: a figure of thread that stands by its post in the dream of the Weaver who set the post up. It goes for whoever has
 * come into that dream unasked and is within reach of its post: a player it strikes, the night guest it lays hold of. With no one to go
 * for it walks back to its post. It can be cut down, and is there again the next night.
 */
public class WovenGuardianEntity extends PathAwareEntity {
    /** How far from its post it goes for someone, how near it has to be to strike, and how long between blows. */
    public static double REACH = 24.0, STRIKES_AT = 2.3;
    public static int STRIKES_EVERY = 20;
    public static float BLOW = 5.0F;
    public static final net.minecraft.registry.RegistryKey<net.minecraft.entity.damage.DamageType> BLOW_TYPE = net.minecraft.registry.RegistryKey.of(net.minecraft.registry.RegistryKeys.DAMAGE_TYPE,
        com.windykindy49.dreamrift.Dreamrift.id("woven_guardian"));
    private static final TrackedData<Boolean> ROUSED = DataTracker.registerData(WovenGuardianEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private UUID owner;
    private BlockPos post;
    private int wait;

    public WovenGuardianEntity(EntityType<? extends WovenGuardianEntity> type, World world) {
        super(type, world);
        this.setStepHeight(1.0F);
        this.experiencePoints = 0;
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 30.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.32).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48.0)
            .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.6).add(EntityAttributes.GENERIC_ARMOR, 6.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(ROUSED, false);
    }

    /** Whose dream it guards, and by which post. */
    public void stand(UUID owner, BlockPos post) {
        this.owner = owner;
        this.post = post.toImmutable();
    }

    public UUID getOwner() {
        return this.owner;
    }

    public BlockPos getPost() {
        return this.post;
    }

    /** Whether it has someone to go for. */
    public boolean isRoused() {
        return this.dataTracker.get(ROUSED);
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (this.wait > 0) {
            this.wait--;
        }
        if (this.age % 5 != 0 || !(this.getWorld() instanceof ServerWorld world) || this.owner == null || this.post == null) {
            return;
        }
        LivingEntity quarry = null;
        double best = Double.MAX_VALUE;
        for (ServerPlayerEntity p : world.getPlayers()) {
            if (this.owner.equals(Loom.unasked(p)) && p.getBlockPos().getSquaredDistance(this.post) <= REACH * REACH && p.squaredDistanceTo(this) < best) {
                best = p.squaredDistanceTo(this);
                quarry = p;
            }
        }
        UninvitedEntity guest = com.windykindy49.dreamrift.core.Uninvited.walker(this.owner);
        if (guest != null && guest.getWorld() == world && this.owner.equals(Loom.unasked(guest)) && guest.getBlockPos().getSquaredDistance(this.post) <= REACH * REACH && guest.squaredDistanceTo(this) < best) {
            best = guest.squaredDistanceTo(this);
            quarry = guest;
        }
        if (this.isRoused() != (quarry != null)) {
            this.dataTracker.set(ROUSED, quarry != null);
            if (quarry != null) {
                this.playSound(ModSounds.GUARDIAN_WAKES, 1.0F, 1.0F);
            }
        }
        if (quarry == null) {
            // back to the post
            double home = this.getBlockPos().getSquaredDistance(this.post);
            if (home > 48.0 * 48.0) {
                this.refreshPositionAndAngles(this.post.getX() + 0.5, this.post.getY(), this.post.getZ() + 1.5, this.getYaw(), 0.0F);
            } else if (home > 4.0 && this.getNavigation().isIdle()) {
                this.getNavigation().startMovingTo(this.post.getX() + 0.5, this.post.getY(), this.post.getZ() + 0.5, 0.8);
            }
            return;
        }
        this.getLookControl().lookAt(quarry, 30.0F, 30.0F);
        if (best > STRIKES_AT * STRIKES_AT) {
            this.getNavigation().startMovingTo(quarry, 1.15);
            return;
        }
        this.getNavigation().stop();
        if (this.wait > 0) {
            return;
        }
        this.wait = STRIKES_EVERY;
        this.strike(world, quarry);
    }

    /** It lays about it: a player is struck, the night guest is laid hold of. */
    public void strike(ServerWorld world, LivingEntity quarry) {
        this.swingHand(net.minecraft.util.Hand.MAIN_HAND);
        this.playSound(ModSounds.GUARDIAN_STRIKES, 1.0F, 0.9F + this.random.nextFloat() * 0.2F);
        if (quarry instanceof UninvitedEntity guest) {
            Loom.seize(this, guest);
        } else if (quarry instanceof ServerPlayerEntity p) {
            // its blow is the same in every world, easy or hard: it is a thing of the dream, not a beast of the night
            net.minecraft.entity.damage.DamageSource blow = new net.minecraft.entity.damage.DamageSource(world.getRegistryManager().get(net.minecraft.registry.RegistryKeys.DAMAGE_TYPE).entryOf(BLOW_TYPE), this);
            if (p.damage(blow, BLOW)) {
                p.takeKnockback(0.6, this.getX() - p.getX(), this.getZ() - p.getZ());
                p.velocityModified = true;
            }
            Loom.struck(this, p);
        }
        world.spawnParticles(ModParticles.DREAM_DUST, quarry.getX(), quarry.getBodyY(0.6), quarry.getZ(), 8, 0.2, 0.3, 0.2, 0.02);
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        // its own Weaver cannot hurt it by a slip of the hand: the post is taken up instead
        if (source.getAttacker() instanceof ServerPlayerEntity p && p.getUuid().equals(this.owner)) {
            return false;
        }
        return super.damage(source, amount);
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (this.getWorld() instanceof ServerWorld world) {
            world.spawnParticles(ModParticles.DREAM_DUST, this.getX(), this.getBodyY(0.5), this.getZ(), 30, 0.3, 0.7, 0.3, 0.03);
        }
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    public boolean shouldSave() {
        // it is put up with the dream every night, not written down with the ground
        return false;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.GUARDIAN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.GUARDIAN_FALLS;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isRoused() ? ModSounds.GUARDIAN_AMBIENT : null;
    }

    @Override
    protected void playStepSound(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        this.playSound(ModSounds.GUARDIAN_STEP, 0.25F, 0.95F + this.random.nextFloat() * 0.1F);
    }
}
