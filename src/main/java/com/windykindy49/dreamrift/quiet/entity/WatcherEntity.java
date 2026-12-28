package com.windykindy49.dreamrift.quiet.entity;

import com.windykindy49.dreamrift.entity.SleeplessEntity;
import com.windykindy49.dreamrift.guard.Mind;
import com.windykindy49.dreamrift.quiet.Duty;
import com.windykindy49.dreamrift.quiet.NightComer;
import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.quiet.Stride;
import java.util.EnumSet;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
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

/** One of the Sleepless, as it comes by night to one who is watched over: it bends down over the bed and whispers, and does not leave off. */
public class WatcherEntity extends SleeplessEntity implements NightComer {
    /** How much of the depth of a sleep its whisper takes in a second; how strong it is, and what strikes it back does. */
    public static double WHISPERS = 1.5, STRENGTH = 16.0;
    private static final TrackedData<Byte> HOW = DataTracker.registerData(WatcherEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final TrackedData<Boolean> THERE = DataTracker.registerData(WatcherEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    private final Stride stride = Stride.onFoot(this);
    private final Mind mind = new Mind(this, this);
    private int angry;
    /** On the side of whoever looks: how far it has gone into a wall, and how far it bends over. */
    public float sunk, sunkBefore, bent, bentBefore;

    public WatcherEntity(EntityType<? extends WatcherEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 0;
        this.setStepHeight(1.0F);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return HostileEntity.createHostileAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 16.0).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 3.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.21).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 12.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(HOW, Stride.WALKS);
        this.dataTracker.startTracking(THERE, false);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new MeleeAttackGoal(this, 1.15, false));
        this.goalSelector.add(2, new Come());
        this.targetSelector.add(1, new RevengeGoal(this) {
            /** Whoever strikes one is struck back, but not by the cradle of a child. */
            @Override
            public boolean canStart() {
                Duty duty = Duty.of(WatcherEntity.this);
                return (duty == null || !duty.gentle()) && super.canStart();
            }
        });
    }

    /** By the way the island says, to the bed; and there it stays. */
    private final class Come extends Goal {
        Come() {
            this.setControls(EnumSet.of(Control.MOVE, Control.LOOK, Control.JUMP));
        }

        @Override
        public boolean canStart() {
            return WatcherEntity.this.getTarget() == null && WatcherEntity.this.mind.way() == null && Duty.of(WatcherEntity.this) != null;
        }

        @Override
        public boolean shouldRunEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            WatcherEntity self = WatcherEntity.this;
            Duty duty = Duty.of(self);
            if (duty == null) {
                return;
            }
            boolean there = self.stride.tick(duty, 1.0);
            self.dataTracker.set(THERE, there);
            if (there) {
                Vec3d head = duty.head();
                self.getLookControl().lookAt(head.x, head.y, head.z, 30.0F, 40.0F);
                self.setYaw(MathHelper.stepUnwrappedAngleTowards(self.getYaw(), (float)(MathHelper.atan2(head.z - self.getZ(), head.x - self.getX()) * 57.2957795) - 90.0F, 14.0F));
                self.bodyYaw = self.getYaw();
                duty.beset((float)WHISPERS / 20.0F);
                if ((self.age + self.getId() * 7) % 58 == 0) {
                    self.playSound(QuietThings.WHISPER, 0.7F, 0.9F + self.random.nextFloat() * 0.2F);
                }
            }
        }

        @Override
        public void stop() {
            WatcherEntity.this.dataTracker.set(THERE, false);
        }
    }

    @Override
    protected void mobTick() {
        this.mind.tick();
        if (this.getTarget() != null && (++this.angry > 90 || this.getTarget().squaredDistanceTo(this) > 49.0)) {
            // (it has not come for them)
            this.setTarget(null);
            this.setAttacker(null);
            this.angry = 0;
        }
        this.dataTracker.set(HOW, this.stride.how());
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.sunkBefore = this.sunk;
            this.bentBefore = this.bent;
            this.sunk = MathHelper.stepTowards(this.sunk, this.how() == Stride.SEEPS ? 1.0F : 0.0F, 0.09F);
            this.bent += ((this.there() ? 1.0F : 0.0F) - this.bent) * 0.14F;
        }
    }

    public byte how() {
        return this.dataTracker.get(HOW);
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

    /** It has not slept for so long that it does not know how to; but it can be taught, for a while. */
    @Override
    public float yields(Mind.Way way) {
        return way == Mind.Way.ASLEEP ? 0.5F : 1.0F;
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

    /** In a wall that is no thicker than a plank it bulges out on both sides: there one can get at it. */
    @Override
    public EntityDimensions getDimensions(EntityPose pose) {
        return this.dataTracker.get(HOW) == Stride.SEEPS ? EntityDimensions.changing(1.24F, 1.95F) : super.getDimensions(pose);
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (HOW.equals(data)) {
            this.calculateDimensions();
        }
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
        return 2;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean hurt = NightComer.felt(source, amount) && super.damage(source, amount);
        if (hurt) {
            this.angry = 0;
        }
        return hurt;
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

    /** On Peaceful, too, somebody may keep a watch. */
    @Override
    protected boolean isDisallowedInPeaceful() {
        return false;
    }
}
