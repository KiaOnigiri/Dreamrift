package com.windykindy49.dreamrift.quiet.entity;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.quiet.QuietLearn;
import com.windykindy49.dreamrift.quiet.QuietMore;
import com.windykindy49.dreamrift.quiet.QuietThings;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.ai.control.FlightMoveControl;
import net.minecraft.entity.ai.goal.FlyGoal;
import net.minecraft.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SitGoal;
import net.minecraft.entity.ai.pathing.BirdNavigation;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.EntityView;
import net.minecraft.world.World;

/**
 * Who comes out of a cocoon by which somebody has sat till morning. By day it sits with its wings shut and is hardly there; by night it carries whoever has sat by it wherever they look, for as long as its wings bear them. When
 * they do not any more it comes down, but it lets nobody fall.
 */
public class MoonMothEntity extends TameableEntity {
    /** How fast it flies with somebody on it, in blocks a tick; for how long, in ticks; and how much faster than that it has rested. */
    public static double FLIES = 0.5, RESTS = 2.2;
    public static int BEARS = 900;
    /** What it likes to be given. */
    private static final TagKey<Item> LIKES = TagKey.of(RegistryKeys.ITEM, Dreamrift.id("quiet_moon_moth_food"));
    private static final TrackedData<Integer> STRENGTH = DataTracker.registerData(MoonMothEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> DAZZLED = DataTracker.registerData(MoonMothEntity.class, TrackedDataHandlerRegistry.BOOLEAN), HATCHING = DataTracker.registerData(MoonMothEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private int hatched, aloft;
    private double risen;
    /** On the side of whoever looks: how far its wings are shut, where they are in their beat, and how it leans in a turn. */
    public float folds = 1.0F, foldsBefore = 1.0F, beat, beatBefore, roll, rollBefore, fresh, freshBefore;

    public MoonMothEntity(EntityType<? extends MoonMothEntity> type, World world) {
        super(type, world);
        this.moveControl = new FlightMoveControl(this, 12, false) {
            @Override
            public void tick() {
                // (with somebody on it, it goes where they look, and by nothing else)
                if (!MoonMothEntity.this.hasPassengers()) {
                    super.tick();
                }
            }
        };
        this.experiencePoints = 0;
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 24.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.2).add(EntityAttributes.GENERIC_FLYING_SPEED, 0.5);
    }

    @Override
    protected EntityNavigation createNavigation(World world) {
        BirdNavigation nav = new BirdNavigation(this, world);
        nav.setCanPathThroughDoors(false);
        nav.setCanSwim(false);
        return nav;
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(STRENGTH, BEARS);
        this.dataTracker.startTracking(DAZZLED, false);
        this.dataTracker.startTracking(HATCHING, false);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new SitGoal(this));
        this.goalSelector.add(2, new FollowOwnerGoal(this, 1.0, 9.0F, 4.0F, true) {
            @Override
            public boolean canStart() {
                return MoonMothEntity.this.wakes() && super.canStart();
            }
        });
        this.goalSelector.add(4, new FlyGoal(this, 1.0) {
            @Override
            public boolean canStart() {
                return MoonMothEntity.this.wakes() && super.canStart();
            }
        });
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
    }

    /** It has only just come out: its wings are small and wet yet, and grow while one looks. */
    public void hatches(UUID by) {
        this.setTamed(true);
        this.setOwnerUuid(by);
        this.setPersistent();
        this.hatched = 100;
        this.dataTracker.set(HATCHING, true);
    }

    /** Whether it has come out only a moment ago. */
    public boolean hatching() {
        return this.dataTracker.get(HATCHING);
    }

    /** Whether it is its time: by night, and wherever no day comes to. */
    private boolean wakes() {
        return this.hatched <= 0 && !this.dataTracker.get(DAZZLED);
    }

    /** For how much longer its wings bear somebody, 1 to 0. */
    public float strength() {
        return MathHelper.clamp(this.dataTracker.get(STRENGTH) / (float)Math.max(1, BEARS), 0.0F, 1.0F);
    }

    /** Whether it would take somebody up now: not by day, and not when it has only just come down for want of strength. */
    private boolean willing() {
        return !this.dataTracker.get(DAZZLED) && this.strength() > 0.12F;
    }

    /** Whether it can bear them any longer; if not it goes down with them, and gently. */
    private boolean bears() {
        return this.dataTracker.get(STRENGTH) > 0 && !this.dataTracker.get(DAZZLED);
    }

    // ------------------------------------------------------------------------------------------------ hands laid on it

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack held = player.getStackInHand(hand);
        if (hand != Hand.MAIN_HAND || player.isSpectator()) {
            return ActionResult.PASS;
        }
        if (this.isBreedingItem(held) && (this.getHealth() < this.getMaxHealth() || this.strength() < 0.98F)) {
            if (!this.getWorld().isClient()) {
                this.heal(6.0F);
                this.dataTracker.set(STRENGTH, Math.min(BEARS, this.dataTracker.get(STRENGTH) + BEARS / 3));
                if (!player.getAbilities().creativeMode) {
                    // (out of a bottle it drinks the honey, and not the bottle)
                    ItemStack rest = held.getItem().hasRecipeRemainder() ? new ItemStack(held.getItem().getRecipeRemainder()) : ItemStack.EMPTY;
                    held.decrement(1);
                    if (!rest.isEmpty()) {
                        player.getInventory().offerOrDrop(rest);
                    }
                }
                this.playSound(QuietMore.MOON_MOTH_SIPS, 0.8F, 0.95F + this.random.nextFloat() * 0.1F);
            }
            return ActionResult.success(this.getWorld().isClient());
        }
        if (!this.isOwner(player) || this.hatched > 0) {
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity p) {
            if (player.isSneaking()) {
                this.setSitting(!this.isSitting());
                this.getNavigation().stop();
                this.playSound(QuietMore.MOON_MOTH_RUSTLES, 0.7F, 1.0F);
            } else if (!this.willing()) {
                this.playSound(QuietMore.MOON_MOTH_RUSTLES, 0.7F, 0.9F);
            } else if (!this.hasPassengers() && !SleepManager.isAsleep(p)) {
                this.setSitting(false);
                this.setInSittingPose(false);
                this.getNavigation().stop();
                p.startRiding(this);
                this.risen = this.getY();
            }
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return stack.isIn(LIKES);
    }

    // ------------------------------------------------------------------------------------------------ in the air

    @Override
    public LivingEntity getControllingPassenger() {
        return this.getFirstPassenger() instanceof PlayerEntity p ? p : null;
    }

    @Override
    public double getMountedHeightOffset() {
        return 0.5;
    }

    @Override
    protected void updatePassengerPosition(Entity passenger, PositionUpdater updater) {
        super.updatePassengerPosition(passenger, updater);
        passenger.fallDistance = 0.0F;
    }

    @Override
    protected void tickControlled(PlayerEntity rider, Vec3d input) {
        super.tickControlled(rider, input);
        // (it turns its whole length, and takes a moment for it)
        this.setYaw(MathHelper.stepUnwrappedAngleTowards(this.getYaw(), rider.getYaw(), 9.0F));
        this.setPitch(MathHelper.lerp(0.2F, this.getPitch(), rider.getPitch() * 0.6F));
        this.bodyYaw = this.headYaw = this.getYaw();
    }

    @Override
    protected Vec3d getControlledMovementInput(PlayerEntity rider, Vec3d input) {
        return new Vec3d(rider.sidewaysSpeed, 0.0, rider.forwardSpeed);
    }

    /** With somebody on it: where they look. With nobody, as birds do. */
    @Override
    public void travel(Vec3d input) {
        if (!(this.getControllingPassenger() instanceof PlayerEntity rider)) {
            super.travel(input);
            return;
        }
        this.setNoGravity(true);
        if (this.isLogicalSideForUpdatingMovement()) {
            Vec3d look = Vec3d.fromPolar(rider.getPitch(), rider.getYaw()), side = Vec3d.fromPolar(0.0F, rider.getYaw() - 90.0F);
            Vec3d want = look.multiply(input.z > 0.0 ? FLIES * input.z : FLIES * 0.35 * input.z).add(side.multiply(FLIES * 0.35 * input.x));
            if (!this.bears()) {
                // down, and the slower the nearer the ground is
                want = new Vec3d(want.x * 0.55, -0.16, want.z * 0.55);
            } else if (input.lengthSquared() < 1.0E-4) {
                // (on the ground it stays there; in the air it goes up and down where it is)
                want = new Vec3d(0.0, this.isOnGround() ? -0.05 : -0.015 + MathHelper.sin(this.age * 0.2F) * 0.02, 0.0);
            }
            if (this.isTouchingWater()) {
                want = want.add(0.0, 0.12, 0.0);
            }
            this.setVelocity(this.getVelocity().lerp(want, 0.13));
            this.move(MovementType.SELF, this.getVelocity());
        }
        this.fallDistance = 0.0F;
        this.updateLimbs(false);
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        ServerWorld world = (ServerWorld)this.getWorld();
        if (this.hatched > 0 && --this.hatched == 0) {
            this.dataTracker.set(HATCHING, false);
        }
        if (this.age % 20 == this.getId() % 20) {
            boolean bright = world.getDimension().hasSkyLight() && world.isDay() && world.isSkyVisible(this.getBlockPos().up()) || world.hasRain(this.getBlockPos().up());
            this.dataTracker.set(DAZZLED, bright);
        }
        boolean air = !this.isOnGround() && !this.isTouchingWater();
        int has = this.dataTracker.get(STRENGTH);
        if (this.hasPassengers() && air) {
            this.aloft++;
            if (this.aloft % 2 == 0 && has > 0) {
                this.dataTracker.set(STRENGTH, Math.max(0, has - 2));
                if (has <= 160 && has > 158) {
                    this.playSound(QuietMore.MOON_MOTH_TIRES, 1.0F, 1.0F);
                }
            }
            if (this.aloft % 20 == 10 && this.getFirstPassenger() instanceof ServerPlayerEntity p) {
                QuietLearn.grant(p, "moon_moth");
                if (this.getY() - this.risen > 60.0) {
                    QuietLearn.grant(p, "moon_high");
                }
            }
        } else {
            this.aloft = 0;
            this.risen = this.getY();
            if (has < BEARS) {
                this.dataTracker.set(STRENGTH, Math.min(BEARS, has + Math.max(1, (int)Math.round(RESTS))));
            }
        }
        if (this.hasPassengers()) {
            // (the game asks here whether somebody hangs in the air who has no business there)
            this.setNoGravity(true);
        } else if (!this.wakes()) {
            // it lets itself down wherever it is, and shuts its wings
            this.getNavigation().stop();
        }
    }

    @Override
    public void tickMovement() {
        super.tickMovement();
        Vec3d v = this.getVelocity();
        if (!this.hasPassengers() && !this.isOnGround() && v.y < 0.0) {
            this.setVelocity(v.multiply(1.0, 0.6, 1.0));
        }
    }

    /** Whoever leaves it in the air has the dust of its wings on them, and comes down as a feather does, from however high up. */
    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (passenger instanceof ServerPlayerEntity p && p.isAlive() && !this.isOnGround()) {
            // (whoever comes down so slowly gets some way to the side too: the lowest ground round about counts, and not the hill they are above)
            int low = Integer.MAX_VALUE;
            for (int x = -24; x <= 24; x += 12) {
                for (int z = -24; z <= 24; z += 12) {
                    low = Math.min(low, this.getWorld().getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, p.getBlockX() + x, p.getBlockZ() + z));
                }
            }
            double high = p.getY() - low;
            // (a feather gets about a block farther down in two ticks, once it falls as fast as it does)
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, Math.max(200, (int)(high * 2.1) + 80), 0, false, false, true));
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient()) {
            return;
        }
        this.foldsBefore = this.folds;
        this.beatBefore = this.beat;
        this.rollBefore = this.roll;
        this.freshBefore = this.fresh;
        this.fresh = Math.min(1.0F, this.fresh + 0.011F);
        boolean air = !this.isOnGround();
        this.folds += ((air ? 0.0F : 1.0F) - this.folds) * 0.12F;
        // one long beat and another; downwards it only spreads them
        double up = this.getY() - this.prevY;
        this.beat += air ? MathHelper.clamp(0.26F + (float)up * 0.7F + (this.hasPassengers() ? 0.08F : 0.0F), 0.10F, 0.62F) : 0.02F;
        this.roll += (MathHelper.clamp(MathHelper.wrapDegrees(this.getYaw() - this.prevYaw) * 3.0F, -28.0F, 28.0F) - this.roll) * 0.15F;
        if (air && MathHelper.floor(this.beatBefore / MathHelper.TAU) != MathHelper.floor(this.beat / MathHelper.TAU)) {
            this.getWorld().playSound(this.getX(), this.getY(), this.getZ(), QuietMore.MOON_MOTH_WINGS, this.getSoundCategory(), 0.6F, 0.9F + this.random.nextFloat() * 0.15F, false);
        }
        if (air && this.random.nextInt(3) == 0) {
            this.getWorld().addParticle(QuietThings.MOON, this.getX() + (this.random.nextDouble() - 0.5) * 2.4, this.getY() + 0.3, this.getZ() + (this.random.nextDouble() - 0.5) * 2.4, 0.0, -0.015, 0.0);
        }
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void fall(double heightDifference, boolean onGround, BlockState state, BlockPos landedPosition) {
    }

    @Override
    public boolean isClimbing() {
        return false;
    }

    @Override
    public boolean canBeLeashedBy(PlayerEntity player) {
        return !this.hasPassengers() && super.canBeLeashedBy(player);
    }

    // ------------------------------------------------------------------------------------------------ what is kept of it

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("Strength", this.dataTracker.get(STRENGTH));
        nbt.putInt("Hatched", this.hatched);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("Strength")) {
            this.dataTracker.set(STRENGTH, nbt.getInt("Strength"));
        }
        this.hatched = nbt.getInt("Hatched");
    }

    @Override
    public PassiveEntity createChild(ServerWorld world, PassiveEntity entity) {
        return null;
    }

    @Override
    public EntityView method_48926() {
        return this.getWorld();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isOnGround() ? QuietMore.MOON_MOTH_RUSTLES : null;
    }

    @Override
    public int getMinAmbientSoundDelay() {
        return 260;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return QuietMore.MOON_MOTH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return QuietMore.MOON_MOTH_HURT;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }
}
