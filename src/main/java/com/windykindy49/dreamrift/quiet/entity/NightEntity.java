package com.windykindy49.dreamrift.quiet.entity;

import com.windykindy49.dreamrift.guard.Mind;
import com.windykindy49.dreamrift.quiet.Duty;
import com.windykindy49.dreamrift.quiet.NightComer;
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
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** What all of them have in common who come by night: they want to get to whoever sleeps, by the way the island says; there they do what is theirs to do; and they are only dreamt of. */
public abstract class NightEntity extends HostileEntity implements NightComer {
    private static final TrackedData<Byte> HOW = DataTracker.registerData(NightEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final TrackedData<Boolean> THERE = DataTracker.registerData(NightEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    protected final Stride stride = this.goes();
    protected final Mind mind = new Mind(this, this);
    /** On the side of whoever looks: how far it has gone into a wall. */
    public float sunk, sunkBefore;

    protected NightEntity(EntityType<? extends NightEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 0;
        this.setStepHeight(1.0F);
    }

    protected static DefaultAttributeContainer.Builder made(double life, double pace) {
        return HostileEntity.createHostileAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, life).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 1.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, pace).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 12.0);
    }

    /** By what ways it goes. */
    protected Stride goes() {
        return Stride.onFoot(this);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(HOW, Stride.WALKS);
        this.dataTracker.startTracking(THERE, false);
    }

    @Override
    protected void initGoals() {
    }

    @Override
    protected void mobTick() {
        Duty duty = Duty.of(this);
        this.dataTracker.set(HOW, this.stride.how());
        if (duty == null) {
            return;
        }
        if (this.mind.tick()) {
            this.there(false);
            this.kept(duty);
            return;
        }
        this.comes(duty);
    }

    /** Once a tick, when nothing keeps it: on its way, or there. */
    protected abstract void comes(Duty duty);

    /** Once a tick, when something does. */
    protected void kept(Duty duty) {
    }

    protected void there(boolean now) {
        if (this.dataTracker.get(THERE) != now) {
            this.dataTracker.set(THERE, now);
        }
    }

    @Override
    public boolean there() {
        return this.dataTracker.get(THERE);
    }

    public byte how() {
        return this.dataTracker.get(HOW);
    }

    protected void faces(Vec3d at, float quick) {
        double x = at.x - this.getX(), z = at.z - this.getZ();
        if (x * x + z * z > 1.0E-4) {
            this.setYaw(MathHelper.stepUnwrappedAngleTowards(this.getYaw(), (float)(MathHelper.atan2(z, x) * 57.2957795) - 90.0F, quick));
            this.bodyYaw = this.headYaw = this.getYaw();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.sunkBefore = this.sunk;
            this.sunk = MathHelper.stepTowards(this.sunk, this.how() == Stride.SEEPS ? 1.0F : 0.0F, 0.09F);
        }
    }

    // ------------------------------------------------------------------------------------------------ to whoever stands in its way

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

    @Override
    public void heads(Vec3d to, double pace) {
        this.stride.heads(to, pace);
    }

    @Override
    public void stays() {
        this.stride.stays();
    }

    @Override
    public void moved() {
        this.stride.moved();
    }

    @Override
    public int light() {
        return 2;
    }

    // ------------------------------------------------------------------------------------------------ what a dream is not hurt by

    protected static boolean nothing(DamageSource source, float amount) {
        return !NightComer.felt(source, amount);
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return !nothing(source, amount) && super.damage(source, amount);
    }

    /** What it suffers of its own nature, and by nobody's hand: a shadow wastes away in the light. */
    protected final boolean wastes(float amount) {
        return super.damage(this.getDamageSources().magic(), amount);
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
        return super.isGlowing() || this.getWorld().isClient() && this.how() == Stride.SEEPS;
    }

    @Override
    public int getTeamColorValue() {
        return this.how() == Stride.SEEPS ? NightComer.SHADE : super.getTeamColorValue();
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        Duty duty = Duty.of(this);
        if (duty != null) {
            duty.fell(this);
        }
    }

    @Override
    public boolean canBreatheInWater() {
        return true;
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
