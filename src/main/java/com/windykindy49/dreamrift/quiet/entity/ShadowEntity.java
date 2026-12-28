package com.windykindy49.dreamrift.quiet.entity;

import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Mind;
import com.windykindy49.dreamrift.quiet.Duty;
import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.quiet.Stride;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

/**
 * The shadow that sits down on one's chest, so that one can neither wake nor sleep. It comes flat along the floor, and has no face. No blow goes home on it: light does. In the light of a lamp it shrinks,
 * and whoever has a torch in their hand need only stand by it.
 */
public class ShadowEntity extends NightEntity {
    /** How much of the depth of a sleep its weight takes in a second; from how much light on it dwindles; how near a lamp in somebody's hand has to be; and how much of its life a second of light takes. */
    public static double WEIGHS = 1.3, HELD = 4.6, BURNS = 4.0;
    public static int LIGHT = 8;
    private static final TrackedData<Boolean> SITS = DataTracker.registerData(ShadowEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> LIT = DataTracker.registerData(ShadowEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    /** On the side of whoever looks: how far it has sat up on the bed, and how much it shrinks from the light. */
    public float sits, sitsBefore, lit, litBefore;

    public ShadowEntity(EntityType<? extends ShadowEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return made(14.0, 0.15);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(SITS, false);
        this.dataTracker.startTracking(LIT, false);
    }

    /** Whether it sits on whoever sleeps. */
    public boolean sits() {
        return this.dataTracker.get(SITS);
    }

    /** Nobody hears a shadow: neither as it comes, nor as it dwindles in the light. */
    @Override
    public boolean occludeVibrationSignals() {
        return true;
    }

    @Override
    public EntityDimensions getDimensions(EntityPose pose) {
        return this.sits() ? EntityDimensions.changing(1.1F, 0.8F) : super.getDimensions(pose);
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (SITS.equals(data)) {
            this.calculateDimensions();
        }
    }

    @Override
    protected void comes(Duty duty) {
        boolean there = this.sits() || this.stride.tick(duty, 1.0);
        if (there && !this.sits() && !duty.weighed(this)) {
            this.dataTracker.set(SITS, true);
            this.noClip = true;
            this.setNoGravity(true);
            this.playSound(QuietThings.WEIGHS_DOWN, 0.9F, 1.0F);
        }
        this.there(there);
        if (this.sits()) {
            Vec3d on = duty.chest();
            this.setVelocity(Vec3d.ZERO);
            this.setPosition(this.getPos().lerp(on, 0.18));
            this.setYaw(duty.along());
            this.bodyYaw = this.headYaw = this.getYaw();
            duty.weighs(this);
            duty.beset((float)WEIGHS / 20.0F);
            if (this.age % 62 == 0) {
                this.playSound(QuietThings.BREATHES_HEAVILY, 0.8F, 0.95F + this.random.nextFloat() * 0.1F);
            }
        }
        this.burns();
    }

    @Override
    protected void kept(Duty duty) {
        this.rises();
        this.burns();
    }

    private void rises() {
        if (this.sits()) {
            this.dataTracker.set(SITS, false);
            this.noClip = false;
            this.setNoGravity(false);
            this.setPosition(this.getPos().add(0.0, 0.1, 0.0));
        }
    }

    /** How much light falls on it. */
    private boolean lamplit() {
        World w = this.getWorld();
        if (w.getLightLevel(LightType.BLOCK, BlockPos.ofFloored(this.getX(), this.getY() + 0.3, this.getZ())) >= LIGHT) {
            return true;
        }
        for (PlayerEntity p : w.getPlayers()) {
            if (!p.isSpectator() && p.squaredDistanceTo(this) < HELD * HELD && (lamp(p.getStackInHand(Hand.MAIN_HAND)) || lamp(p.getStackInHand(Hand.OFF_HAND)))) {
                return true;
            }
        }
        return false;
    }

    /** Whether something in one's hand gives light enough: whatever would, set down. */
    public static boolean lamp(ItemStack stack) {
        return stack.getItem() instanceof BlockItem b && b.getBlock().getDefaultState().getLuminance() >= 10 || stack.isOf(net.minecraft.item.Items.LAVA_BUCKET);
    }

    private void burns() {
        boolean now = this.lamplit() || Foes.marked(this);
        this.dataTracker.set(LIT, now);
        if (now && this.age % 5 == 0 && this.getWorld() instanceof ServerWorld world) {
            world.spawnParticles(QuietThings.MIST, this.getX(), this.getBodyY(0.5), this.getZ(), 2, 0.25, 0.1, 0.25, 0.01);
            this.wastes((float)(BURNS / 4.0));
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (nothing(source, amount)) {
            return false;
        }
        if (source.isOf(DamageTypes.GENERIC_KILL) || source.isIn(net.minecraft.registry.tag.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.damage(source, amount);
        }
        if (source.isIn(QuietThings.OF_LIGHT)) {
            // (a seed of light goes home)
            return super.damage(source, amount);
        }
        // a blow goes through it, and it closes again behind it
        if (!this.getWorld().isClient() && source.getAttacker() != null) {
            this.playSound(QuietThings.THROUGH, 0.5F, 0.9F + this.random.nextFloat() * 0.2F);
        }
        return false;
    }

    @Override
    public boolean feels(Blow with) {
        return with == Blow.LIGHT;
    }

    /** Nothing holds a shadow that is not cast by light; and it goes where there is none. */
    @Override
    public float yields(Mind.Way way) {
        return switch (way) {
            case HELD -> 0.5F;
            case ASLEEP -> 0.0F;
            case TURNED -> 1.5F;
            default -> 1.0F;
        };
    }

    @Override
    public void takeKnockback(double strength, double x, double z) {
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushAway(net.minecraft.entity.Entity entity) {
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.sitsBefore = this.sits;
            this.litBefore = this.lit;
            this.sits += ((this.sits() ? 1.0F : 0.0F) - this.sits) * 0.12F;
            this.lit += ((this.dataTracker.get(LIT) ? 1.0F : 0.0F) - this.lit) * 0.2F;
        }
    }

    @Override
    public void onDeath(DamageSource source) {
        this.rises();
        super.onDeath(source);
    }

    @Override
    protected MoveEffect getMoveEffect() {
        return MoveEffect.NONE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return QuietThings.SHRINKS;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return QuietThings.MELT;
    }

    /** Whether it goes up a wall: there it stands, and lies flat everywhere else. */
    public boolean climbs() {
        return this.how() == Stride.CLIMBS || this.how() == Stride.SEEPS;
    }
}
