package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.TerrorFight;
import com.windykindy49.dreamrift.item.MidnightItems;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.List;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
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
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

/**
 * The Night Terror, the boss of the waking world. It is called at the altar of the Black Crypt and does not leave its hall.
 *
 * <p>It puts the light out around itself, and in the dark nothing wounds it: the light has to be brought back. It puts those who stand in
 * the dark to sleep; they fight its shadow in a nightmare, and while the shadow is being wounded, or lies beaten, the body here is open
 * whatever the light. When everyone who fights it is asleep it does not touch them: it hangs over them and mends.
 */
public class NightTerrorEntity extends HostileEntity {
    public static final int CHASE = 0, RISE = 1, DIM = 2, LULL = 3, STUNNED = 4, FEED = 5;
    private static final TrackedData<Integer> STATE = DataTracker.registerData(NightTerrorEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> VEILED = DataTracker.registerData(NightTerrorEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Integer> AIM = DataTracker.registerData(NightTerrorEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private final ServerBossBar bar = new ServerBossBar(Text.translatable("entity.dreamrift.night_terror"), BossBar.Color.PURPLE, BossBar.Style.NOTCHED_10);
    private BlockPos altar = BlockPos.ORIGIN;
    private int level = 1, players = 1;
    private int stateTicks, dimIn = 160, lullIn = 260, strikeIn;
    private boolean placed;

    public NightTerrorEntity(EntityType<? extends NightTerrorEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 120;
        this.setNoGravity(true);
        this.bar.setDarkenSky(true);
        this.setPersistent();
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return HostileEntity.createHostileAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 300.0).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 9.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48.0).add(EntityAttributes.GENERIC_ARMOR, 6.0)
            .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0);
    }

    /** Where it was called, how many times its caller has beaten it before (plus one), and how many came to fight it. */
    public void setup(BlockPos altar, int level, int players) {
        this.altar = altar.toImmutable();
        this.level = MathHelper.clamp(level, 1, 3);
        this.players = Math.max(1, players);
        this.placed = true;
        double health = (300.0 + 150.0 * (this.players - 1)) * (1.0 + 0.4 * (this.level - 1));
        this.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(health);
        this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(7.0 + 2.0 * this.level);
        this.setHealth((float)health);
        this.setState(RISE);
    }

    public BlockPos getAltar() {
        return this.altar;
    }

    public int getLevel() {
        return this.level;
    }

    public int getPlayers() {
        return this.players;
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(STATE, CHASE);
        this.dataTracker.startTracking(VEILED, true);
        this.dataTracker.startTracking(AIM, 0);
    }

    public int getState() {
        return this.dataTracker.get(STATE);
    }

    private void setState(int state) {
        this.dataTracker.set(STATE, state);
        this.stateTicks = 0;
    }

    /** In the dark, with its shadow whole: nothing wounds it now. */
    public boolean isVeiled() {
        return this.dataTracker.get(VEILED);
    }

    /** The one it is putting to sleep, for the thread of dark that is drawn to them. */
    public int getAim() {
        return this.dataTracker.get(AIM);
    }

    @Override
    protected void initGoals() {
    }

    private boolean inLight() {
        return this.getWorld().getLightLevel(LightType.BLOCK, this.getBlockPos()) >= 7 || this.getWorld().getLightLevel(LightType.BLOCK, this.getBlockPos().up(2)) >= 7;
    }

    private static boolean inDark(LivingEntity e) {
        return e.getWorld().getLightLevel(LightType.BLOCK, e.getBlockPos()) < 8;
    }

    private void glide(Vec3d to, double speed) {
        Vec3d d = to.subtract(this.getPos());
        double len = d.length();
        Vec3d v = len < 0.3 ? Vec3d.ZERO : d.multiply(Math.min(speed, len) / len);
        this.setVelocity(this.getVelocity().multiply(0.6).add(v.multiply(0.4)));
        if (len > 0.5) {
            float yaw = (float)(MathHelper.atan2(d.z, d.x) * 180.0 / Math.PI) - 90.0F;
            this.setYaw(MathHelper.wrapDegrees(this.getYaw() + MathHelper.clamp(MathHelper.wrapDegrees(yaw - this.getYaw()), -12.0F, 12.0F)));
            this.bodyYaw = this.getYaw();
            this.headYaw = this.getYaw();
        }
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        ServerWorld world = (ServerWorld)this.getWorld();
        if (!this.placed) {
            // not called at an altar: wherever it stands is its hall
            this.setup(this.getBlockPos().down(2), this.level, this.players);
        }
        TerrorFight fight = TerrorFight.of(this);
        long now = world.getServer().getOverworld().getTime();
        Vec3d home = Vec3d.ofCenter(this.altar).add(0.0, 2.2, 0.0);
        if (this.age % 20 == 0) {
            fight.second(this);
            if (this.isRemoved()) {
                return;
            }
            for (ServerPlayerEntity p : world.getPlayers()) {
                if (p.squaredDistanceTo(home) < 48.0 * 48.0) {
                    this.bar.addPlayer(p);
                } else {
                    this.bar.removePlayer(p);
                }
            }
        }
        this.bar.setPercent(this.getHealth() / this.getMaxHealth());
        boolean stunned = fight.stunned(now);
        boolean veiled = this.getState() == RISE || !(this.inLight() || fight.open(now));
        if (veiled != this.isVeiled()) {
            this.dataTracker.set(VEILED, veiled);
        }
        this.bar.setColor(veiled ? BossBar.Color.PURPLE : BossBar.Color.RED);
        this.stateTicks++;
        List<ServerPlayerEntity> awake = world.getPlayers(p -> p.isAlive() && !p.isSpectator() && !p.isCreative() && p.squaredDistanceTo(home) < 26.0 * 26.0);

        if (stunned) {
            if (this.getState() != STUNNED) {
                this.setState(STUNNED);
                this.playSound(ModSounds.TERROR_STUNNED, 2.0F, 1.0F);
            }
            // struck down: it sinks to the floor and lies there
            this.glide(new Vec3d(this.getX(), this.altar.getY() + 1.0, this.getZ()), 0.15);
            if (this.age % 4 == 0) {
                world.spawnParticles(ModParticles.NIGHTMARE_DUST, this.getX(), this.getBodyY(0.5), this.getZ(), 3, 0.5, 0.8, 0.5, 0.01);
            }
            return;
        }
        if (this.getState() == STUNNED) {
            this.setState(CHASE);
        }
        if (this.getState() == RISE) {
            this.glide(home, 0.05);
            if (this.stateTicks > 60) {
                this.setState(CHASE);
                this.playSound(ModSounds.TERROR_CALLS, 2.5F, 1.0F);
            }
            return;
        }
        if (awake.isEmpty()) {
            // everyone sleeps: it does not touch a sleeper, it hangs over them and mends
            if (this.getState() != FEED) {
                this.setState(FEED);
            }
            SleepingBodyEntity over = null;
            for (java.util.UUID id : fight.sleepers) {
                SleepingBodyEntity b = SleepManager.body(id);
                if (b != null && b.getWorld() == world) {
                    over = b;
                    break;
                }
            }
            this.glide(over == null ? home : over.getPos().add(0.0, 2.6, 0.0), 0.12);
            if (!fight.sleepers.isEmpty() && this.age % 20 == 0 && !fight.open(now)) {
                this.heal(1.0F + this.level);
                world.spawnParticles(ModParticles.NIGHTMARE_DUST, this.getX(), this.getBodyY(0.3), this.getZ(), 6, 0.3, 0.6, 0.3, 0.01);
            }
            return;
        }
        if (this.getState() == FEED) {
            this.setState(CHASE);
        }
        ServerPlayerEntity target = null;
        for (ServerPlayerEntity p : awake) {
            if (target == null || p.squaredDistanceTo(this) < target.squaredDistanceTo(this)) {
                target = p;
            }
        }
        this.setTarget(target);

        if (this.getState() == DIM) {
            this.glide(this.getPos(), 0.0);
            if (this.stateTicks == 30) {
                int out = fight.dim(world, this.getPos());
                this.playSound(ModSounds.LIGHT_DIES, 2.5F, 0.7F);
                world.spawnParticles(ParticleTypes.SQUID_INK, this.getX(), this.getBodyY(0.6), this.getZ(), 40 + out * 10, 1.2, 1.0, 1.2, 0.08);
            }
            if (this.stateTicks > 45) {
                this.setState(CHASE);
            }
            return;
        }
        if (this.getState() == LULL) {
            ServerPlayerEntity aimed = world.getEntityById(this.getAim()) instanceof ServerPlayerEntity p ? p : null;
            this.glide(this.getPos(), 0.0);
            if (aimed == null || !aimed.isAlive() || aimed.squaredDistanceTo(this) > 20.0 * 20.0) {
                this.setState(CHASE);
                return;
            }
            this.getLookControl().lookAt(aimed);
            if (this.stateTicks % 4 == 0) {
                Vec3d a = this.getPos().add(0.0, 2.0, 0.0), b = aimed.getEyePos();
                for (int i = 1; i < 8; i++) {
                    Vec3d p = a.lerp(b, i / 8.0);
                    world.spawnParticles(ModParticles.SAND_CLOUD, p.x, p.y, p.z, 1, 0.05, 0.05, 0.05, 0.0);
                }
            }
            if (this.stateTicks >= 60) {
                // light is the only shelter from it, and the lantern of vigil
                if (inDark(aimed) && this.canSee(aimed) && !Slumber.immune(aimed) && !aimed.hasStatusEffect(ModEffects.WEARINESS) && !SleepManager.isAsleep(aimed)) {
                    aimed.sendMessage(Text.translatable("message.dreamrift.terror.lulled").formatted(Formatting.DARK_PURPLE), true);
                    Slumber.putToSleep(aimed);
                } else {
                    world.playSound(null, aimed.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE, SoundCategory.HOSTILE, 1.0F, 1.6F);
                }
                this.setState(CHASE);
            }
            return;
        }

        // hunting: it drifts to the nearest of those awake and strikes
        if (--this.dimIn <= 0) {
            this.dimIn = 320 - 50 * this.level;
            this.setState(DIM);
            this.playSound(ModSounds.TERROR_FEEDS, 2.0F, 1.0F);
            return;
        }
        if (--this.lullIn <= 0) {
            this.lullIn = 420 - 60 * this.level;
            ServerPlayerEntity pick = null;
            for (ServerPlayerEntity p : awake) {
                if (inDark(p) && !MidnightItems.vigil(p) && !p.hasStatusEffect(ModEffects.WEARINESS) && this.canSee(p)) {
                    pick = p;
                    break;
                }
            }
            if (pick != null) {
                this.dataTracker.set(AIM, pick.getId());
                this.setState(LULL);
                this.playSound(ModSounds.TERROR_LULL, 2.0F, 1.0F);
                return;
            }
        }
        Vec3d to = target.getPos().add(0.0, 0.4, 0.0);
        Vec3d fromHome = to.subtract(home);
        double far = Math.sqrt(fromHome.x * fromHome.x + fromHome.z * fromHome.z);
        if (far > 12.0) {
            // it does not leave its hall
            to = new Vec3d(home.x + fromHome.x / far * 12.0, MathHelper.clamp(to.y, this.altar.getY() + 0.5, this.altar.getY() + 6.0), home.z + fromHome.z / far * 12.0);
        }
        this.glide(to, 0.2 + 0.03 * this.level);
        if (this.strikeIn > 0) {
            this.strikeIn--;
        } else if (this.squaredDistanceTo(target) < 3.0 * 3.0) {
            this.strikeIn = 32 - 4 * this.level;
            this.swingHand(net.minecraft.util.Hand.MAIN_HAND);
            this.tryAttack(target);
            this.playSound(ModSounds.NIGHTMARE_STRIKE, 1.2F, 0.7F);
        }
    }

    @Override
    public void tickMovement() {
        super.tickMovement();
        if (this.getWorld().isClient()) {
            if (this.isVeiled() && this.age % 2 == 0) {
                this.getWorld().addParticle(ParticleTypes.SMOKE, this.getParticleX(0.7), this.getRandomBodyY(), this.getParticleZ(0.7), 0.0, -0.02, 0.0);
            }
            if (!this.isVeiled() && this.age % 5 == 0) {
                this.getWorld().addParticle(ModParticles.NIGHTMARE_DUST, this.getParticleX(0.6), this.getRandomBodyY(), this.getParticleZ(0.6), 0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (source.isOf(DamageTypes.GENERIC_KILL) || source.isOf(DamageTypes.OUT_OF_WORLD)) {
            return super.damage(source, amount);
        }
        if (this.getWorld().isClient()) {
            return false;
        }
        if (this.isVeiled()) {
            if (source.getAttacker() instanceof ServerPlayerEntity p) {
                this.playSound(ModSounds.TERROR_VEIL, 1.4F, 0.9F + this.random.nextFloat() * 0.2F);
                ((ServerWorld)this.getWorld()).spawnParticles(ParticleTypes.SQUID_INK, this.getX(), this.getBodyY(0.6), this.getZ(), 8, 0.3, 0.4, 0.3, 0.03);
                p.sendMessage(Text.translatable("message.dreamrift.terror.veiled").formatted(Formatting.GRAY), true);
            }
            return false;
        }
        if (this.getState() == STUNNED) {
            amount *= 1.5F;
        }
        boolean hurt = super.damage(source, amount);
        if (hurt && source.getAttacker() instanceof ServerPlayerEntity p) {
            TerrorFight.of(this).participants.add(p.getUuid());
        }
        return hurt;
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (!this.getWorld().isClient()) {
            this.bar.clearPlayers();
            TerrorFight.of(this).win(this);
        }
    }

    @Override
    public void onRemoved() {
        super.onRemoved();
    }

    @Override
    public void remove(RemovalReason reason) {
        this.bar.clearPlayers();
        super.remove(reason);
    }

    @Override
    public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
    }

    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        this.bar.removePlayer(player);
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canHaveStatusEffect(net.minecraft.entity.effect.StatusEffectInstance effect) {
        return effect.getEffectType() != ModEffects.SLEEP && effect.getEffectType() != ModEffects.DROWSINESS && super.canHaveStatusEffect(effect);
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
    public boolean canUsePortals() {
        return false;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.put("Altar", NbtHelper.fromBlockPos(this.altar));
        nbt.putInt("Level", this.level);
        nbt.putInt("Players", this.players);
        nbt.putBoolean("Placed", this.placed);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.altar = NbtHelper.toBlockPos(nbt.getCompound("Altar"));
        this.level = MathHelper.clamp(nbt.getInt("Level"), 1, 3);
        this.players = Math.max(1, nbt.getInt("Players"));
        this.placed = nbt.getBoolean("Placed");
        if (this.hasCustomName()) {
            this.bar.setName(this.getDisplayName());
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.TERROR_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.TERROR_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.TERROR_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return 2.0F;
    }

    @Override
    public int getMinAmbientSoundDelay() {
        return 130;
    }
}
