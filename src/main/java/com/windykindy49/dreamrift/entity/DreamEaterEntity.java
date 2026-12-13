package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.plane.NestRun;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.List;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The Eater of Dreams. It lies asleep on the round floor of its nest until someone steps onto it. Awake, it goes after whoever is
 * nearest, slowly, over the holes it has eaten as over the floor; most of a blow is lost in its hide. A seed of nightmare put into its
 * mouth stuns it, and so does being torn open from inside: while it is stunned a blow lands whole.
 */
public class DreamEaterEntity extends HostileEntity {
    public static final int ASLEEP = 0, AWAKE = 1, STUNNED = 2;
    private static final TrackedData<Integer> STATE = DataTracker.registerData(DreamEaterEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Float> JAW = DataTracker.registerData(DreamEaterEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private final ServerBossBar bar = new ServerBossBar(Text.translatable("entity.dreamrift.dream_eater"), BossBar.Color.RED, BossBar.Style.NOTCHED_12);
    private NestRun run;
    private int stun, seedWait, strike, snap, level = 1, orphan;
    private boolean tearing;
    /** How far open its mouth is drawn, this tick and the one before. */
    public float jawNow, jawBefore;

    public DreamEaterEntity(EntityType<? extends DreamEaterEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.setPersistent();
        this.experiencePoints = 0;
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return HostileEntity.createHostileAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, NestRun.LIFE).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 9.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.0).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 40.0).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(STATE, ASLEEP);
        this.dataTracker.startTracking(JAW, 0.0F);
    }

    public int state() {
        return this.dataTracker.get(STATE);
    }

    public boolean asleep() {
        return this.state() == ASLEEP;
    }

    public boolean stunned() {
        return this.state() == STUNNED;
    }

    public float jaw() {
        return this.dataTracker.get(JAW);
    }

    /** How far it opens its mouth: 0 shut, 1 as wide as it goes. */
    public void jaw(float open) {
        this.dataTracker.set(JAW, open);
    }

    public int level() {
        return this.level;
    }

    /** Whose nest it lies in. */
    public void bind(NestRun run) {
        this.run = run;
    }

    /** It wakes, with so much life, as strong as those who woke it have made it. */
    public void rouse(float life, int level) {
        this.level = level;
        this.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(life);
        this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(7.0 + 2.0 * level);
        this.setHealth(life);
        this.dataTracker.set(STATE, AWAKE);
        if (this.getWorld() instanceof ServerWorld world) {
            for (ServerPlayerEntity p : world.getPlayers()) {
                if (p.squaredDistanceTo(this) < 96.0 * 96.0) {
                    this.bar.addPlayer(p);
                }
            }
        }
    }

    public void stun(int ticks) {
        if (this.asleep() || !this.isAlive()) {
            return;
        }
        this.stun = Math.max(this.stun, ticks);
        this.dataTracker.set(STATE, STUNNED);
        this.jaw(0.4F);
        this.playSound(ModSounds.EATER_STUNNED, 2.0F, 1.0F);
    }

    /** It is hurt from inside: its hide is no help against that. */
    public void torn(float amount, ServerPlayerEntity by) {
        this.tearing = true;
        this.damage(this.getDamageSources().playerAttack(by), amount);
        this.tearing = false;
    }

    public void unsee(ServerPlayerEntity player) {
        this.bar.removePlayer(player);
    }

    @Override
    public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
        if (!this.asleep()) {
            this.bar.addPlayer(player);
        }
    }

    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        this.bar.removePlayer(player);
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (this.getWorld().isClient()) {
            return false;
        }
        if (source.isOf(DamageTypes.GENERIC_KILL)) {
            return super.damage(source, amount);
        }
        if (this.asleep() || source.getAttacker() == null) {
            return false;
        }
        if (source.getAttacker() instanceof ServerPlayerEntity by && this.run != null) {
            this.run.fought(by);
        }
        return super.damage(source, this.tearing || this.stunned() ? amount : amount * NestRun.HIDE);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.jawBefore = this.jawNow;
            float want = this.jaw();
            if (this.state() == AWAKE && want < 0.05F) {
                // it breathes with its mouth a little open
                want = 0.08F + 0.05F * MathHelper.sin(this.age * 0.09F);
            }
            this.jawNow += (want - this.jawNow) * 0.25F;
            if (this.stunned() && this.age % 2 == 0) {
                this.getWorld().addParticle(ModParticles.NIGHTMARE_DUST, this.getParticleX(0.6), this.getY() + 2.5 + this.random.nextDouble(), this.getParticleZ(0.6), 0.0, 0.03, 0.0);
            } else if (!this.asleep() && this.age % 4 == 0) {
                this.getWorld().addParticle(ModParticles.DREAM_DUST, this.getParticleX(0.5), this.getY() + 0.3 + this.random.nextDouble() * 3.0, this.getParticleZ(0.5), 0.0, 0.01, 0.0);
            }
        }
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        this.bar.setPercent(MathHelper.clamp(this.getHealth() / this.getMaxHealth(), 0.0F, 1.0F));
        if (this.run == null) {
            // an Eater with no nest about it is a thing left over: it is gone
            if (++this.orphan > 100) {
                this.discard();
            }
            return;
        }
        this.setVelocity(Vec3d.ZERO);
        if (this.asleep()) {
            return;
        }
        if (this.stunned()) {
            if (--this.stun <= 0) {
                this.dataTracker.set(STATE, AWAKE);
                this.jaw(0.0F);
                this.seedWait = NestRun.SEED_AGAIN;
            }
            return;
        }
        if (this.seedWait > 0) {
            this.seedWait--;
        }
        if (this.snap > 0 && --this.snap == 0 && this.jaw() == 0.55F) {
            this.jaw(0.0F);
        }
        if (NestRun.still) {
            return;
        }
        List<ServerPlayerEntity> prey = this.run.prey();
        ServerPlayerEntity nearest = null;
        for (ServerPlayerEntity p : prey) {
            if (nearest == null || p.squaredDistanceTo(this) < nearest.squaredDistanceTo(this)) {
                nearest = p;
            }
        }
        if (nearest == null) {
            return;
        }
        Vec3d to = nearest.getPos().subtract(this.getPos()).multiply(1.0, 0.0, 1.0);
        double far = to.length();
        float yaw = (float)(MathHelper.atan2(to.z, to.x) * 180.0 / Math.PI) - 90.0F;
        this.setYaw(yaw);
        this.setBodyYaw(yaw);
        this.setHeadYaw(yaw);
        if (far > 2.6) {
            // it does not leave its floor, eaten or not
            Vec3d step = to.normalize().multiply(0.1 + 0.015 * this.level);
            Vec3d mid = this.run.middle(), next = this.getPos().add(step);
            if (next.subtract(mid).multiply(1.0, 0.0, 1.0).length() <= NestRun.FLOOR_R - 2.0) {
                this.setPosition(next.x, mid.y, next.z);
            }
        }
        if (this.strike > 0) {
            this.strike--;
        } else if (far < 3.6 && Math.abs(nearest.getY() - this.getY()) < 3.5) {
            this.strike = 30;
            this.snap = 8;
            if (this.jaw() == 0.0F) {
                this.jaw(0.55F);
            }
            nearest.damage(this.getDamageSources().mobAttack(this), (float)this.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE));
            this.playSound(ModSounds.EATER_BITES, 1.2F, 1.3F);
        }
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack held = player.getStackInHand(hand);
        if (!held.isOf(ModItems.NIGHTMARE_SEED) || this.asleep()) {
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity sp) {
            if (this.stunned() || this.seedWait > 0) {
                sp.sendMessage(Text.translatable("message.dreamrift.eater.not_hungry").formatted(Formatting.GRAY), true);
                return ActionResult.CONSUME;
            }
            if (!sp.isCreative()) {
                held.decrement(1);
            }
            if (this.run != null) {
                this.run.fought(sp);
            }
            this.stun(NestRun.STUN_SEED);
            sp.sendMessage(Text.translatable("message.dreamrift.eater.seed").formatted(Formatting.GOLD), true);
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        this.bar.clearPlayers();
        if (this.run != null && !this.getWorld().isClient()) {
            this.run.won();
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        this.bar.clearPlayers();
        super.remove(reason);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.asleep() ? ModSounds.EATER_SLEEPS : ModSounds.EATER_AMBIENT;
    }

    @Override
    public int getMinAmbientSoundDelay() {
        return 120;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.EATER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.EATER_DIES;
    }

    @Override
    protected float getSoundVolume() {
        return 2.0F;
    }

    @Override
    public boolean shouldSave() {
        return false;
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
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushAway(net.minecraft.entity.Entity entity) {
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource source) {
        return false;
    }

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }

    @Override
    public boolean canUsePortals() {
        return false;
    }
}
