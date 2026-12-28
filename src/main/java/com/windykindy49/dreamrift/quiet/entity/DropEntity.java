package com.windykindy49.dreamrift.quiet.entity;

import com.windykindy49.dreamrift.guard.Mind;
import com.windykindy49.dreamrift.quiet.Duty;
import com.windykindy49.dreamrift.quiet.NightComer;
import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.quiet.Stride;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;

/**
 * A drop out of a tap that is not shut. All of them come down on one beat, and it grows quicker as the hour goes by. Every fall is heard, unless there is something soft where it falls. Between
 * two beats it stands and trembles, and inside of it one sees the room upside down.
 */
public class DropEntity extends HostileEntity implements NightComer {
    /** How much of the depth of a sleep each fall by the very bed takes, besides what is heard of it. */
    public static double DRIPS = 1.7;
    private static final TrackedData<Byte> LEAPS = DataTracker.registerData(DropEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final TrackedData<Byte> HOW = DataTracker.registerData(DropEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final TrackedData<Boolean> THERE = DataTracker.registerData(DropEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    private final Stride stride = Stride.onFoot(this);
    private final Mind mind = new Mind(this, this);
    private Vec3d from, to;
    private int air, whole;
    private double high;
    /** On the side of whoever looks: how it is drawn out, or pressed flat. */
    public float drawn, drawnBefore, sunk, sunkBefore;
    private float spring;

    public DropEntity(EntityType<? extends DropEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 0;
        this.setStepHeight(1.0F);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return HostileEntity.createHostileAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 8.0).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 1.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.18).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 12.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(LEAPS, (byte)0);
        this.dataTracker.startTracking(HOW, Stride.WALKS);
        this.dataTracker.startTracking(THERE, false);
    }

    @Override
    protected void initGoals() {
    }

    /** Whether it is in the air now, on its way to where it falls. */
    public boolean airborne() {
        return this.dataTracker.get(LEAPS) % 2 != 0;
    }

    private void airborne(boolean now) {
        if (this.airborne() != now) {
            this.dataTracker.set(LEAPS, (byte)((this.dataTracker.get(LEAPS) + 1) & 127));
        }
    }

    @Override
    protected void mobTick() {
        Duty duty = Duty.of(this);
        this.dataTracker.set(HOW, this.stride.how());
        if (duty == null) {
            return;
        }
        if (this.to != null) {
            this.flies(duty);
            return;
        }
        this.airborne(false);
        if (this.mind.tick()) {
            this.dataTracker.set(THERE, false);
            return;
        }
        if (this.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED) < 0.05) {
            return;
        }
        boolean walks = this.stride.how() == Stride.WALKS;
        if (walks && (this.isOnGround() || this.stride.rests(duty))) {
            this.setVelocity(this.getVelocity().multiply(0.4, 1.0, 0.4));
            int left = duty.toBeat(), most = Math.min(13, Math.max(7, duty.beatLasts() - 6));
            Vec3d next = this.stride.leap(duty, 3);
            this.dataTracker.set(THERE, next == null && this.stride.arrived(duty));
            if (next != null || this.there()) {
                if (left == most) {
                    this.leaps(next == null ? this.getPos() : next, most);
                }
                return;
            }
        }
        // (into a wall and out of it, up along something, through water: as everybody does, and no slower than it leaps)
        this.stride.tick(duty, 1.35);
    }

    private void leaps(Vec3d to, int ticks) {
        this.from = this.getPos();
        this.to = to;
        this.air = 0;
        this.whole = ticks;
        double far = Math.sqrt((to.x - this.from.x) * (to.x - this.from.x) + (to.z - this.from.z) * (to.z - this.from.z));
        this.high = 0.75 + far * 0.22 + Math.max(0.0, to.y - this.from.y) * 0.5;
        this.setNoGravity(true);
        this.airborne(true);
        if (far > 0.1) {
            this.setYaw((float)(MathHelper.atan2(to.z - this.from.z, to.x - this.from.x) * 57.2957795) - 90.0F);
            this.bodyYaw = this.headYaw = this.getYaw();
        }
    }

    private void flies(Duty duty) {
        this.air++;
        float t = this.air / (float)this.whole;
        Vec3d at = this.from.lerp(this.to, t).add(0.0, 4.0 * this.high * t * (1.0 - t), 0.0);
        this.setVelocity(Vec3d.ZERO);
        this.fallDistance = 0.0F;
        this.setPosition(at);
        if (this.air >= this.whole) {
            this.falls(duty);
        }
    }

    private void falls(Duty duty) {
        this.to = null;
        this.setNoGravity(false);
        this.airborne(false);
        ServerWorld world = (ServerWorld)this.getWorld();
        BlockPos under = BlockPos.ofFloored(this.getX(), this.getY() - 0.05, this.getZ()), in = this.getBlockPos();
        BlockState on = world.getBlockState(in).isAir() ? world.getBlockState(under) : world.getBlockState(in);
        boolean soft = on.isIn(net.minecraft.registry.tag.BlockTags.DAMPENS_VIBRATIONS);
        world.playSound(null, this.getX(), this.getY(), this.getZ(), QuietThings.PLIP, SoundCategory.HOSTILE, soft ? 0.12F : 0.8F, 0.94F + this.random.nextFloat() * 0.12F);
        world.spawnParticles(QuietThings.WET, this.getX(), this.getY() + 0.1, this.getZ(), soft ? 2 : 6, 0.15, 0.05, 0.15, 0.08);
        world.emitGameEvent(GameEvent.HIT_GROUND, this.getPos(), GameEvent.Emitter.of(this, on));
        if (duty.splashed(this.getPos())) {
            // (it has fallen into a flame, or on thirsty ground)
            duty.gone(this);
            world.spawnParticles(QuietThings.WET, this.getX(), this.getY() + 0.2, this.getZ(), 14, 0.2, 0.15, 0.2, 0.1);
            world.playSound(null, this.getX(), this.getY(), this.getZ(), QuietThings.BURST, SoundCategory.HOSTILE, 0.6F, 1.0F);
            this.discard();
            return;
        }
        if (this.there() && !soft) {
            duty.beset((float)DRIPS);
            duty.stirs();
        }
    }

    /** Whatever throws it, it falls like anything else. */
    @Override
    public void takeKnockback(double strength, double x, double z) {
        this.drops();
        super.takeKnockback(strength, x, z);
    }

    private void drops() {
        if (this.to != null) {
            this.to = null;
            this.setNoGravity(false);
            this.airborne(false);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.drawnBefore = this.drawn;
            this.sunkBefore = this.sunk;
            this.sunk = MathHelper.stepTowards(this.sunk, this.dataTracker.get(HOW) == Stride.SEEPS ? 1.0F : 0.0F, 0.09F);
            // it is a drop: it draws itself out as it goes up and comes down, and is pressed flat where it falls
            double up = this.getY() - this.prevY;
            float want = this.airborne() ? 0.35F + (float)Math.min(0.5, Math.abs(up) * 1.6) : 0.0F;
            this.spring += (want - this.drawn) * 0.42F;
            this.spring *= this.airborne() ? 0.55F : 0.80F;
            this.drawn = MathHelper.clamp(this.drawn + this.spring, -0.62F, 0.9F);
        }
    }

    @Override
    public void onTrackedDataSet(net.minecraft.entity.data.TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (LEAPS.equals(data) && this.getWorld().isClient() && !this.airborne()) {
            this.spring = -0.62F;
        }
    }

    @Override
    public boolean there() {
        return this.dataTracker.get(THERE);
    }

    @Override
    public Stride stride() {
        return this.stride;
    }

    @Override
    public Mind mind() {
        return this.mind;
    }

    @Override
    public Vec3d wants() {
        return Duty.wanted(this);
    }

    /** In the air there is no holding it, nor calling to it: only where it stands and trembles. */
    @Override
    public float yields(Mind.Way way) {
        return this.airborne() && way != Mind.Way.LOST ? 0.0F : way == Mind.Way.ASLEEP ? 0.7F : 1.0F;
    }

    /** It leaps there on the same beat as all the others. */
    @Override
    public void heads(Vec3d to, double pace) {
        this.stride.leaves();
        Duty duty = Duty.of(this);
        if (duty == null || !this.isOnGround()) {
            return;
        }
        this.setVelocity(this.getVelocity().multiply(0.4, 1.0, 0.4));
        int left = duty.toBeat(), most = Math.min(13, Math.max(7, duty.beatLasts() - 6));
        if (left == most) {
            Vec3d off = to.subtract(this.getPos()), flat = new Vec3d(off.x, 0.0, off.z);
            double far = Math.min(2.6 * pace, flat.length());
            Vec3d down = this.stride.under(duty, this.getPos().add(flat.normalize().multiply(far)));
            if (down != null) {
                this.leaps(down, most);
            }
        }
    }

    @Override
    public void stays() {
        this.stride.stays();
    }

    @Override
    public void moved() {
        this.drops();
        this.stride.moved();
    }

    // ---- nothing but whoever watches, and whatever stands guard, harms one of these, or holds it

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushAway(Entity entity) {
    }

    @Override
    public boolean collidesWith(Entity other) {
        return false;
    }

    @Override
    public boolean isPushedByFluids() {
        return false;
    }

    @Override
    public void slowMovement(BlockState state, Vec3d multiplier) {
    }

    @Override
    protected float getVelocityMultiplier() {
        return 1.0F;
    }

    @Override
    public boolean bypassesLandingEffects() {
        return true;
    }

    @Override
    public void onBubbleColumnCollision(boolean drag) {
    }

    @Override
    public void onBubbleColumnSurfaceCollision(boolean drag) {
    }

    @Override
    public boolean startRiding(Entity entity, boolean force) {
        return false;
    }

    @Override
    public boolean canBeLeashedBy(PlayerEntity player) {
        return false;
    }

    @Override
    public boolean addStatusEffect(StatusEffectInstance effect, Entity source) {
        return NightComer.takes(effect, source) && super.addStatusEffect(effect, source);
    }

    /** Whoever is in something solid is to be seen by everybody who watches, as an outline. */
    @Override
    public boolean isGlowing() {
        return super.isGlowing() || this.getWorld().isClient() && this.dataTracker.get(HOW) == Stride.SEEPS;
    }

    @Override
    public int getTeamColorValue() {
        return this.dataTracker.get(HOW) == Stride.SEEPS ? NightComer.SHADE : super.getTeamColorValue();
    }

    @Override
    public int light() {
        return 1;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return NightComer.felt(source, amount) && super.damage(source, amount);
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        this.drops();
        if (this.getWorld() instanceof ServerWorld world) {
            world.spawnParticles(QuietThings.WET, this.getX(), this.getBodyY(0.5), this.getZ(), 26, 0.25, 0.25, 0.25, 0.16);
        }
        Duty duty = Duty.of(this);
        if (duty != null) {
            duty.fell(this);
        }
    }

    @Override
    protected void updatePostDeath() {
        // it is burst, and there is nothing to lie there
        if (++this.deathTime >= 3 && !this.getWorld().isClient()) {
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
    public boolean canBreatheInWater() {
        return true;
    }

    @Override
    protected MoveEffect getMoveEffect() {
        return MoveEffect.NONE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return QuietThings.PLIP;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return QuietThings.BURST;
    }

    @Override
    public boolean shouldDropXp() {
        return false;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    protected boolean isDisallowedInPeaceful() {
        return false;
    }
}
