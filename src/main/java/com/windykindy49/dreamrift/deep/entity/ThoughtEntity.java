package com.windykindy49.dreamrift.deep.entity;

import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Memory;
import com.windykindy49.dreamrift.deep.vigil.Vigil;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** One of the thoughts that come when one would sleep: a small moth with one eye, which goes round one's head and says the same thing over and over. A light in its eye puts it to sleep, and so does a blow. */
public class ThoughtEntity extends Drifter {
    /** How many different ones there are. */
    public static final int LINES = 14;
    private static final TrackedData<Integer> LINE = DataTracker.registerData(ThoughtEntity.class, TrackedDataHandlerRegistry.INTEGER), DROWSY = DataTracker.registerData(ThoughtEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private int whom = -1, rest = 20, lit;
    /** For the picture. */
    public float drowsy, prevDrowsy;

    public ThoughtEntity(EntityType<? extends ThoughtEntity> type, World world) {
        super(type, world);
        this.glides = 0.86;
        this.experiencePoints = 1;
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 5.0).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(LINE, 0);
        this.dataTracker.startTracking(DROWSY, 0);
    }

    /** Which one it is, and whom it has come to. */
    public void of(int line, PlayerEntity whom) {
        this.dataTracker.set(LINE, Math.floorMod(line, LINES));
        this.whom = whom.getId();
    }

    public int line() {
        return this.dataTracker.get(LINE);
    }

    /** Whether its eye has closed: it sinks, and is gone. */
    public boolean sleeps() {
        return this.dataTracker.get(DROWSY) != 0;
    }

    /** A light falls on it for one tick more. */
    public void lit() {
        this.lit += 3;
        if (this.lit > Vigil.SHUTS * 3) {
            this.nods();
        }
    }

    /** Its eye closes. */
    public void nods() {
        if (!this.sleeps()) {
            this.dataTracker.set(DROWSY, 1);
            this.rest = 50;
            this.playSound(DeepSounds.INSOMNIA_SHUT, 0.7F, 1.5F);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.prevDrowsy = this.drowsy;
            this.drowsy += ((this.sleeps() ? 1.0F : 0.0F) - this.drowsy) * 0.2F;
        }
    }

    @Override
    protected void mobTick() {
        ServerWorld world = (ServerWorld)this.getWorld();
        this.lit = Math.max(0, this.lit - 1);
        this.rest--;
        if (this.sleeps()) {
            this.setVelocity(this.getVelocity().multiply(0.8).add(MathHelper.sin(this.age * 0.2F) * 0.006, -0.012, 0.0));
            if (this.rest <= 0) {
                world.spawnParticles(DeepThings.MOTH, this.getX(), this.getY() + 0.3, this.getZ(), 6, 0.2, 0.2, 0.2, 0.02);
                this.discard();
            }
            return;
        }
        if (!(world.getEntityById(this.whom) instanceof PlayerEntity p) || !p.isAlive() || p.isSpectator() || p.squaredDistanceTo(this) > 64.0 * 64.0 || this.age > 900 || !Deep.is(world)) {
            this.dataTracker.set(DROWSY, 1);
            this.rest = 40;
            return;
        }
        // round the head, in and out, and now and then right at it
        double a = this.age * 0.09 + this.getId() * 2.1, r = 2.1 + 0.9 * Math.sin(this.age * 0.05 + this.getId());
        Vec3d eye = p.getEyePos(), to = this.rest < 0 ? eye : eye.add(Math.cos(a) * r, 0.5 + 0.7 * Math.sin(a * 1.7), Math.sin(a) * r);
        this.push(to, this.squaredDistanceTo(p) > 90.0 ? 0.075 : this.rest < 0 ? 0.06 : 0.045);
        this.heed(p.getEyePos().subtract(this.getPos()), 24.0F);
        if (this.rest < 0 && this.getBoundingBox().expand(0.2).intersects(p.getBoundingBox())) {
            this.rest = 44 + this.random.nextInt(30);
            p.damage(this.getDamageSources().mobAttack(this), Vigil.THOUGHT_HURTS);
            Memory.take(p, 3);
            this.push(p.getEyePos(), -0.35);
        } else if (this.rest < -60) {
            this.rest = 30;
        }
        if (this.age % 110 == this.getId() % 110) {
            this.playSound(DeepSounds.THOUGHT, 0.6F, 1.15F + this.random.nextFloat() * 0.3F);
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return !this.sleeps() && super.damage(source, amount);
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (source.getAttacker() instanceof ServerPlayerEntity) {
            ((ServerWorld)this.getWorld()).spawnParticles(DeepThings.MOTH, this.getX(), this.getY() + 0.3, this.getZ(), 5, 0.2, 0.2, 0.2, 0.02);
        }
    }

    @Override
    public boolean canTarget(LivingEntity target) {
        return target instanceof PlayerEntity;
    }

    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return DeepSounds.THOUGHT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return DeepSounds.INSOMNIA_SHUT;
    }

    @Override
    public SoundCategory getSoundCategory() {
        return SoundCategory.HOSTILE;
    }
}
