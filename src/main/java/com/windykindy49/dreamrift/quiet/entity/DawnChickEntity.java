package com.windykindy49.dreamrift.quiet.entity;

import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Mind;
import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.quiet.block.UnfadingCandleBlock;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SitGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PhantomEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.EntityView;
import net.minecraft.world.World;

/**
 * Who comes out of an egg out of a dream: a chick with a very small sun in its throat, and half the shell on its head yet. It never grows up. It goes where the one goes who has sat by it, or sits on their head; it peeps when something
 * is coming that means harm, and looks that way; phantoms keep off from it. And at sunrise it crows, as well as it can: whatever cannot bear the sun feels that. If the worst comes to the worst it is an egg again.
 */
public class DawnChickEntity extends TameableEntity {
    /** How far off it notices whoever means harm, and how long it is quiet after it has said so, in ticks; how far its crow goes; and how far off a phantom keeps. */
    public static double NOTICES = 14.0, CROWS = 20.0, KEEPS = 16.0;
    public static int QUIET = 110;
    private static final TrackedData<Integer> PERCH = DataTracker.registerData(DawnChickEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Byte> VOICE = DataTracker.registerData(DawnChickEntity.class, TrackedDataHandlerRegistry.BYTE);
    private int quiet, hatched, sings;
    private long crowed = -1L;
    /** Which day it was when it last looked, or -1 if it has not looked yet. */
    private long saw = -1L;
    /** On the side of whoever looks: how wide open its beak is, how far its wings are up. */
    public float open, openBefore, wings, wingsBefore, flap, flapBefore;

    public DawnChickEntity(EntityType<? extends DawnChickEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 0;
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 12.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.27);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(PERCH, 0);
        this.dataTracker.startTracking(VOICE, (byte)0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new EscapeDangerGoal(this, 1.4));
        this.goalSelector.add(2, new SitGoal(this));
        this.goalSelector.add(4, new FollowOwnerGoal(this, 1.15, 5.0F, 2.0F, false));
        this.goalSelector.add(6, new WanderAroundFarGoal(this, 0.9));
        this.goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 7.0F));
        this.goalSelector.add(8, new LookAroundGoal(this));
    }

    /** It has only just come out, and the first it sees is whoever has sat by it. */
    public void hatches(UUID by) {
        this.setTamed(true);
        this.setOwnerUuid(by);
        this.setPersistent();
        this.hatched = 60;
        this.setVelocity(0.0, 0.36, 0.0);
    }

    // ------------------------------------------------------------------------------------------------ on somebody's head

    public PlayerEntity perch() {
        int id = this.dataTracker.get(PERCH);
        return id != 0 && this.getWorld().getEntityById(id) instanceof PlayerEntity p && p.isAlive() && !p.isSpectator() ? p : null;
    }

    private void leavesPerch() {
        this.dataTracker.set(PERCH, 0);
        this.setNoGravity(false);
        this.fallDistance = 0.0F;
    }

    private void sits(PlayerEntity on) {
        this.setVelocity(Vec3d.ZERO);
        this.fallDistance = 0.0F;
        double high = on.isInSneakingPose() ? 1.40 : on.getPose() == EntityPose.STANDING ? 1.80 : on.getHeight() + 0.05;
        this.setPosition(on.getX(), on.getY() + high, on.getZ());
        this.setYaw(on.getYaw());
        this.bodyYaw = on.headYaw;
        this.headYaw = on.headYaw;
    }

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack held = player.getStackInHand(hand);
        if (hand != Hand.MAIN_HAND) {
            return ActionResult.PASS;
        }
        if (this.isBreedingItem(held) && this.getHealth() < this.getMaxHealth()) {
            if (!this.getWorld().isClient()) {
                this.heal(4.0F);
                if (!player.getAbilities().creativeMode) {
                    held.decrement(1);
                }
                this.says(QuietThings.CHICK_HAPPY, 1.0F);
            }
            return ActionResult.success(this.getWorld().isClient());
        }
        if (!this.isOwner(player)) {
            return ActionResult.PASS;
        }
        if (!this.getWorld().isClient()) {
            if (this.dataTracker.get(PERCH) != 0) {
                this.leavesPerch();
                Vec3d to = player.getPos().add(player.getRotationVec(1.0F).multiply(0.9, 0.0, 0.9));
                this.refreshPositionAfterTeleport(to.x, player.getY() + 0.3, to.z);
            } else if (player.isSneaking()) {
                this.setSitting(false);
                this.setInSittingPose(false);
                this.dataTracker.set(PERCH, player.getId());
                this.setNoGravity(true);
                this.getNavigation().stop();
                this.says(QuietThings.CHICK_HAPPY, 1.0F);
            } else {
                this.setSitting(!this.isSitting());
                this.getNavigation().stop();
                this.says(QuietThings.CHICK_PEEPS, 1.0F);
            }
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    private void says(SoundEvent sound, float volume) {
        this.playSound(sound, volume, 0.95F + this.random.nextFloat() * 0.1F);
        this.dataTracker.set(VOICE, (byte)12);
        this.sings = 12;
    }

    // ------------------------------------------------------------------------------------------------ what it is good for

    @Override
    protected void mobTick() {
        super.mobTick();
        if (this.sings > 0 && --this.sings == 0) {
            this.dataTracker.set(VOICE, (byte)0);
        }
        ServerWorld world = (ServerWorld)this.getWorld();
        PlayerEntity on = this.perch();
        if (this.dataTracker.get(PERCH) != 0) {
            // (nobody takes it into a dream: where they fall asleep it sits down beside them)
            if (on == null || on.hasVehicle() && on.getVehicle() instanceof SeatEntity || on.isSleeping() || on instanceof net.minecraft.server.network.ServerPlayerEntity p && SleepManager.isAsleep(p)) {
                this.leavesPerch();
            }
        }
        if (this.hatched > 0) {
            this.hatched--;
            if (this.hatched % 20 == 10) {
                this.says(QuietThings.CHICK_PEEPS, 0.9F);
                this.getJumpControl().setActive();
            }
            return;
        }
        if (this.quiet > 0) {
            this.quiet--;
        }
        if (this.age % 10 != this.getId() % 10 || Foes.hushed(world, this.getPos())) {
            return;
        }
        this.keepsOff(world);
        this.notices(world);
        long tod = world.getTimeOfDay() % 24000L, day = world.getTimeOfDay() / 24000L;
        // (if somebody has slept the end of the night away it crows when it sees that it is day)
        boolean late = this.saw >= 0L && day == this.saw + 1L && tod < 200L && this.crowed != this.saw;
        this.saw = day;
        if ((late || tod >= 23000L && tod < 23600L && this.crowed != day) && world.getDimension().hasSkyLight()) {
            this.crowed = late ? day - 1L : day;
            this.crows(world);
        }
    }

    private void keepsOff(ServerWorld world) {
        for (PhantomEntity p : world.getEntitiesByClass(PhantomEntity.class, this.getBoundingBox().expand(KEEPS), e -> e.isAlive() && !e.hasCustomName())) {
            if (p.getTarget() == null || p.getTarget().squaredDistanceTo(this) < KEEPS * KEEPS) {
                p.setTarget(null);
                Mind.of(p).turn(this.getPos(), 40);
            }
        }
    }

    /** Somebody comes who means harm: it peeps, and looks that way. */
    private void notices(ServerWorld world) {
        if (this.quiet > 0 || this.isSitting() && this.getOwner() != null && this.squaredDistanceTo(this.getOwner()) > 400.0) {
            return;
        }
        HostileEntity best = null;
        double least = NOTICES * NOTICES;
        for (HostileEntity e : world.getEntitiesByClass(HostileEntity.class, this.getBoundingBox().expand(NOTICES, 6.0, NOTICES), e -> e.isAlive() && !e.isAiDisabled() && !e.isLeashed())) {
            double far = e.squaredDistanceTo(this);
            if (far < least) {
                least = far;
                best = e;
            }
        }
        if (best == null) {
            return;
        }
        this.quiet = QUIET;
        this.getLookControl().lookAt(best, 60.0F, 60.0F);
        this.says(QuietThings.CHICK_WARNS, 1.0F);
        // three sparks towards where it is
        Vec3d to = best.getPos().add(0.0, best.getHeight() * 0.5, 0.0).subtract(this.getPos()).normalize();
        world.spawnParticles(QuietThings.MOON, this.getX() + to.x * 0.7, this.getY() + 0.5 + to.y * 0.7, this.getZ() + to.z * 0.7, 0, to.x, to.y, to.z, 0.16);
        world.spawnParticles(QuietThings.MOON, this.getX() + to.x * 1.3, this.getY() + 0.5 + to.y * 1.3, this.getZ() + to.z * 1.3, 0, to.x, to.y, to.z, 0.16);
        world.spawnParticles(QuietThings.MOON, this.getX() + to.x * 1.9, this.getY() + 0.5 + to.y * 1.9, this.getZ() + to.z * 1.9, 0, to.x, to.y, to.z, 0.16);
    }

    /** It is a cockerel after all. What cannot bear the sun catches fire a little before it would have, and nightmares take themselves off. */
    private void crows(ServerWorld world) {
        this.setInSittingPose(false);
        this.says(QuietThings.CHICK_CROWS, 1.4F);
        this.dataTracker.set(VOICE, (byte)34);
        this.sings = 34;
        for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, this.getBoundingBox().expand(CROWS), e -> e.isAlive())) {
            if (e.getGroup() == EntityGroup.UNDEAD && e instanceof HostileEntity && !e.hasCustomName()) {
                e.setOnFireFor(6);
            } else if (e instanceof MobEntity m && m.getType().isIn(UnfadingCandleBlock.SHUNS)) {
                Mind.of(m).turn(this.getPos(), 160);
            } else if (e instanceof PlayerEntity p && this.isOwner(p)) {
                p.heal(4.0F);
            }
        }
        world.spawnParticles(QuietThings.MOON, this.getX(), this.getY() + 0.6, this.getZ(), 12, 0.3, 0.3, 0.3, 0.04);
    }

    // ------------------------------------------------------------------------------------------------ and what it is

    @Override
    public void tick() {
        super.tick();
        PlayerEntity on = this.perch();
        if (on != null) {
            this.sits(on);
        }
        if (this.getWorld().isClient()) {
            this.openBefore = this.open;
            this.wingsBefore = this.wings;
            this.flapBefore = this.flap;
            int voice = this.dataTracker.get(VOICE);
            this.open += ((voice > 0 ? 1.0F : 0.0F) - this.open) * 0.4F;
            boolean air = !this.isOnGround() && on == null;
            this.wings += ((air || voice > 20 ? 1.0F : 0.0F) - this.wings) * 0.3F;
            this.flap += air ? 1.4F : voice > 20 ? 0.9F : 0.0F;
        }
        if (!this.isOnGround() && this.getVelocity().y < 0.0 && on == null) {
            this.setVelocity(this.getVelocity().multiply(1.0, 0.72, 1.0));
        }
    }

    @Override
    public void travel(Vec3d movementInput) {
        if (this.dataTracker.get(PERCH) == 0) {
            super.travel(movementInput);
        }
    }

    @Override
    public boolean isPushable() {
        return this.dataTracker.get(PERCH) == 0 && super.isPushable();
    }

    @Override
    protected void pushAway(net.minecraft.entity.Entity entity) {
        if (this.dataTracker.get(PERCH) == 0) {
            super.pushAway(entity);
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (source.getAttacker() instanceof PlayerEntity p && this.isOwner(p) && !p.isSneaking()) {
            // (nobody does that on purpose)
            return false;
        }
        if (this.dataTracker.get(PERCH) != 0 && source.getAttacker() != null) {
            this.leavesPerch();
        }
        return super.damage(source, amount);
    }

    @Override
    protected void dropLoot(DamageSource source, boolean causedByPlayer) {
        this.dropStack(new ItemStack(QuietThings.EGG_ITEM));
    }

    @Override
    protected boolean shouldDropLoot() {
        return true;
    }

    @Override
    protected void fall(double heightDifference, boolean onGround, BlockState state, BlockPos landedPosition) {
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return stack.isIn(net.minecraft.registry.tag.ItemTags.VILLAGER_PLANTABLE_SEEDS) || stack.isOf(Items.WHEAT_SEEDS) || stack.isOf(Items.MELON_SEEDS) || stack.isOf(Items.PUMPKIN_SEEDS);
    }

    @Override
    public boolean canBreedWith(net.minecraft.entity.passive.AnimalEntity other) {
        return false;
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
    protected float getActiveEyeHeight(EntityPose pose, EntityDimensions dimensions) {
        return dimensions.height * 0.72F;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putLong("crowed", this.crowed);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.crowed = nbt.contains("crowed") ? nbt.getLong("crowed") : -1L;
        this.setNoGravity(false);
    }

    @Override
    public SoundCategory getSoundCategory() {
        return SoundCategory.NEUTRAL;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.random.nextInt(3) == 0 ? QuietThings.CHICK_HAPPY : QuietThings.CHICK_PEEPS;
    }

    @Override
    public int getMinAmbientSoundDelay() {
        return 340;
    }

    @Override
    protected float getSoundVolume() {
        return 0.5F;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return QuietThings.CHICK_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return QuietThings.CHICK_HURT;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(net.minecraft.sound.SoundEvents.ENTITY_CHICKEN_STEP, 0.08F, 1.5F);
    }

    /** How its wings beat, for whoever looks. */
    public float beats(float delta) {
        return MathHelper.sin(MathHelper.lerp(delta, this.flapBefore, this.flap)) * 0.5F + 0.5F;
    }
}
