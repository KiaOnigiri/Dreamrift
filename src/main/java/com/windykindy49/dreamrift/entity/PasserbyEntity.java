package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * A passer-by: a faceless shape that walks the streams. Harmless. It is always on its way to the nearest rift, or, where there is none,
 * down the stream to where the sleepers are. Come right up to it and it melts.
 */
public class PasserbyEntity extends PathAwareEntity {
    private static final TrackedData<Integer> MELT = DataTracker.registerData(PasserbyEntity.class, TrackedDataHandlerRegistry.INTEGER);
    public static int MELTS_IN = 24;
    /** How fast it walks over a tear, in blocks a tick: at a walk. */
    public static double OVER_A_TEAR = 0.11;
    private int think, lonely;
    /** Its way over a tear in the stream, while it is on it: it walks on as if the stream were still there. */
    private com.windykindy49.dreamrift.plane.Tears.Crossing crossing;

    public PasserbyEntity(EntityType<? extends PasserbyEntity> type, World world) {
        super(type, world);
        this.setStepHeight(1.0F);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 10.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.2).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 96.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(MELT, 0);
    }

    /** How far gone it is: 0 for whole, {@link #MELTS_IN} for nothing left. */
    public int getMelt() {
        return this.dataTracker.get(MELT);
    }

    public void melt() {
        if (this.getMelt() == 0) {
            this.dataTracker.set(MELT, 1);
            this.getNavigation().stop();
            this.playSound(ModSounds.PASSERBY_MELT, 0.8F, 0.9F + this.random.nextFloat() * 0.2F);
        }
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        int melt = this.getMelt();
        if (melt > 0) {
            if (this.getWorld() instanceof ServerWorld world && melt % 3 == 0) {
                world.spawnParticles(ModParticles.DREAM_DUST, this.getX(), this.getBodyY(0.5), this.getZ(), 3, 0.2, 0.5, 0.2, 0.01);
            }
            if (melt >= MELTS_IN) {
                this.discard();
            } else {
                this.dataTracker.set(MELT, melt + 1);
            }
            return;
        }
        PlayerEntity near = this.getWorld().getClosestPlayer(this.getX(), this.getY(), this.getZ(), 72.0, false);
        if (near == null) {
            if (++this.lonely > 400) {
                this.discard();
            }
            return;
        }
        if (this.crossing != null) {
            if (com.windykindy49.dreamrift.plane.Tears.carry(this, this.crossing)) {
                if (this.age % 3 == 0 && this.getWorld() instanceof ServerWorld world) {
                    world.spawnParticles(ModParticles.DREAM_DUST, this.getX(), this.getY() + 0.05, this.getZ(), 2, 0.15, 0.0, 0.15, 0.0);
                }
            } else {
                this.crossing = null;
                this.think = 0;
            }
        } else if (this.hasNoGravity()) {
            // (it was put away in the middle of a tear: it comes back as one who walks)
            this.setNoGravity(false);
        }
        this.lonely = 0;
        if (this.squaredDistanceTo(near) < 2.5 * 2.5 && !near.isSpectator()) {
            if (near instanceof net.minecraft.server.network.ServerPlayerEntity seen) {
                com.windykindy49.dreamrift.core.Sonnik.learn(seen, "passersby");
            }
            this.melt();
            return;
        }
        if (this.crossing != null || this.think-- > 0 && !this.getNavigation().isIdle()) {
            return;
        }
        this.think = 60;
        if (!Plane.is(this.getWorld())) {
            return;
        }
        BlockPos rift = Plane.nearestRift(this.getX(), this.getZ(), 96.0);
        if (rift != null) {
            if (rift.isWithinDistance(this.getPos(), 2.2)) {
                // it has come where it was going
                this.melt();
                return;
            }
            // (a tear in the stream between it and its rift does not stop it)
            this.crossing = com.windykindy49.dreamrift.plane.Tears.begin(this, rift.getX() + 0.5, rift.getZ() + 0.5, true, OVER_A_TEAR, 0.0);
            if (this.crossing != null || this.getNavigation().startMovingTo(rift.getX() + 0.5, rift.getY(), rift.getZ() + 0.5, 1.0)) {
                return;
            }
        }
        // no rift within reach: down the stream, to where the sleepers are
        Vec3d flow = PlaneField.flow(this.getX(), this.getZ());
        if (flow.lengthSquared() < 1.0e-6) {
            flow = new Vec3d(-this.getX(), 0.0, -this.getZ());
        }
        flow = flow.normalize().multiply(12.0);
        BlockPos on = PlaneField.nearestStream((int)Math.floor(this.getX() + flow.x), (int)Math.floor(this.getZ() + flow.z), 8);
        if (on != null) {
            this.crossing = com.windykindy49.dreamrift.plane.Tears.begin(this, this.getX() + flow.x, this.getZ() + flow.z, true, OVER_A_TEAR, 0.0);
            if (this.crossing == null) {
                this.getNavigation().startMovingTo(on.getX() + 0.5, on.getY() + 1.0, on.getZ() + 0.5, 1.0);
            }
        }
    }

    /** Whether it is walking over a tear in a stream just now. */
    public boolean crossing() {
        return this.crossing != null;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (source.isOf(net.minecraft.entity.damage.DamageTypes.OUT_OF_WORLD) || source.isOf(net.minecraft.entity.damage.DamageTypes.GENERIC_KILL)) {
            return super.damage(source, amount);
        }
        if (!this.getWorld().isClient()) {
            this.melt();
        }
        return false;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushAway(net.minecraft.entity.Entity entity) {
    }

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.PASSERBY_AMBIENT;
    }

    @Override
    protected float getSoundVolume() {
        return 0.45F;
    }

    @Override
    public int getMinAmbientSoundDelay() {
        return 320;
    }
}
