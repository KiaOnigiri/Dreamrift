package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.plane.Plane;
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
import net.minecraft.entity.mob.AmbientEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * A firefly of dreams. Harmless. On the common plane they gather at rifts and show the way to them: one flies ahead of a walker towards
 * the nearest sleeper, and waits when the walker falls behind. Where a wandering nightmare has gone by, the fireflies lie dark on the
 * stream, and that is its trail.
 */
public class DreamFireflyEntity extends AmbientEntity {
    private static final TrackedData<Boolean> DARK = DataTracker.registerData(DreamFireflyEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    /** How long a dark one lies before it is gone: a trail five minutes old is cold. */
    public static int TRAIL_LASTS = 6000;
    private BlockPos goal;
    private Vec3d anchor;
    private int think, lonely, darkFor;

    public DreamFireflyEntity(EntityType<? extends DreamFireflyEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 2.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(DARK, false);
    }

    public boolean isDark() {
        return this.dataTracker.get(DARK);
    }

    /** It goes out: a nightmare has passed. */
    public void setDark(boolean dark) {
        if (dark && !this.isDark() && this.getWorld() instanceof ServerWorld world) {
            world.spawnParticles(ModParticles.NIGHTMARE_DUST, this.getX(), this.getY() + 0.1, this.getZ(), 5, 0.1, 0.1, 0.1, 0.0);
        }
        this.dataTracker.set(DARK, dark);
    }

    /** The rift this one is flying to, if any. */
    public BlockPos getGoal() {
        return this.goal;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isDark()) {
            this.setVelocity(Vec3d.ZERO);
            return;
        }
        this.setVelocity(this.getVelocity().multiply(0.9));
        if (this.getWorld().isClient() && (this.age + this.getId()) % 7 == 0) {
            this.getWorld().addParticle(ModParticles.DREAM_DUST, this.getX(), this.getY() + 0.1, this.getZ(), 0.0, -0.005, 0.0);
        }
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (this.isDark()) {
            if (++this.darkFor > TRAIL_LASTS) {
                this.discard();
            }
            return;
        }
        if (this.anchor == null) {
            this.anchor = this.getPos();
        }
        PlayerEntity near = this.getWorld().getClosestPlayer(this.getX(), this.getY(), this.getZ(), 64.0, false);
        if (near == null) {
            if (++this.lonely > 600) {
                this.discard();
            }
            return;
        }
        this.lonely = 0;
        if (this.think-- <= 0) {
            this.think = 60;
            this.goal = Plane.is(this.getWorld()) ? Plane.nearestRift(this.getX(), this.getZ(), 128.0) : null;
        }
        float t = this.age * 0.06F + this.getId() * 1.7F;
        Vec3d want;
        double speed = 0.16;
        if (this.goal != null) {
            Vec3d at = Vec3d.ofBottomCenter(this.goal).add(0.0, 1.4, 0.0);
            double mine = this.getPos().distanceTo(at), theirs = near.getPos().distanceTo(at);
            if (mine < 3.0) {
                // there: it circles the rift
                want = at.add(MathHelper.cos(t) * 1.7, MathHelper.sin(t * 1.3F) * 0.6, MathHelper.sin(t) * 1.7);
                speed = 0.1;
            } else if (this.squaredDistanceTo(near) < 24.0 * 24.0 && mine < theirs - 7.0) {
                // the walker has fallen behind: it waits, bobbing
                want = this.getPos().add(MathHelper.cos(t) * 0.6, MathHelper.sin(t * 1.3F) * 0.4, MathHelper.sin(t) * 0.6);
                speed = 0.05;
            } else {
                want = at.add(0.0, MathHelper.sin(t) * 0.5, 0.0);
            }
        } else {
            want = this.anchor.add(MathHelper.cos(t * 0.5F) * 3.0, 1.0 + MathHelper.sin(t * 0.8F) * 0.8, MathHelper.sin(t * 0.37F) * 3.0);
            speed = 0.08;
        }
        Vec3d to = want.subtract(this.getPos());
        if (to.lengthSquared() > 1.0e-4) {
            Vec3d v = to.normalize().multiply(Math.min(speed, to.length()));
            this.setVelocity(this.getVelocity().multiply(0.6).add(v.multiply(0.4)));
            this.setYaw((float)(MathHelper.atan2(v.z, v.x) * 180.0 / Math.PI) - 90.0F);
        }
    }

    @Override
    public boolean cannotDespawn() {
        return true;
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
    protected void pushAway(net.minecraft.entity.Entity entity) {
    }

    @Override
    protected void tickCramming() {
    }

    @Override
    public boolean canAvoidTraps() {
        return true;
    }

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }

    @Override
    protected float getSoundVolume() {
        return 0.3F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isDark() ? null : ModSounds.FIREFLY_CHIME;
    }

    @Override
    public int getMinAmbientSoundDelay() {
        return 220;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.FIREFLY_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.FIREFLY_DEATH;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putBoolean("Dark", this.isDark());
        nbt.putInt("DarkFor", this.darkFor);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.dataTracker.set(DARK, nbt.getBoolean("Dark"));
        this.darkFor = nbt.getInt("DarkFor");
    }

    /** A dream held out to it: fed in three sleeps running, a firefly binds itself to the one who fed it. */
    @Override
    protected net.minecraft.util.ActionResult interactMob(PlayerEntity player, net.minecraft.util.Hand hand) {
        if (hand == net.minecraft.util.Hand.MAIN_HAND && !this.isDark() && player.getMainHandStack().isOf(com.windykindy49.dreamrift.registry.ModItems.DREAM)) {
            if (player instanceof net.minecraft.server.network.ServerPlayerEntity sp) {
                com.windykindy49.dreamrift.core.Companions.feed(sp, CompanionEntity.FIREFLY, this);
            }
            return net.minecraft.util.ActionResult.success(this.getWorld().isClient());
        }
        return super.interactMob(player, hand);
    }
}
