package com.windykindy49.dreamrift.quiet.guards;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Through;
import com.windykindy49.dreamrift.quiet.Duty;
import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.quiet.QuietWorld;
import com.windykindy49.dreamrift.quiet.Stripes;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * A cat on duty. It sits bolt upright on its cushion with its tail about its paws, and only its head moves; whatever is small and flies or creeps it takes with one leap. Creepers keep away from it as from any cat, and
 * whoever sits near it gets well by its purring. At four in the morning it forgets itself for a while.
 */
public class WatchCatEntity extends CatEntity {
    /** What it takes for its own to deal with; how far off, how hard, and how long it needs after each, in blocks, hearts and ticks. */
    public static final TagKey<EntityType<?>> PREY = TagKey.of(RegistryKeys.ENTITY_TYPE, Dreamrift.id("quiet_cat_prey"));
    public static double SEES = 9.0, STRIKES = 7.0;
    public static int BREATH = 46;
    /** How much of the depth of a sleep its purring gives in a second. */
    public static double PURRS = 0.25;
    private BlockPos post;
    private LivingEntity prey;
    private int rest, leaps, wild;

    public WatchCatEntity(EntityType<? extends WatchCatEntity> type, World world) {
        super(type, world);
        this.setPersistent();
        this.setStepHeight(1.0F);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return CatEntity.createCatAttributes().add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new SwimGoal(this));
    }

    void post(BlockPos at) {
        this.post = at.toImmutable();
    }

    @Override
    public void mobTick() {
        super.mobTick();
        ServerWorld world = (ServerWorld)this.getWorld();
        if (this.post != null && !Ground.lies(world, this.post)) {
            return;
        }
        // (and there is one of them to a cushion: if another has come in its place while it was away, that one is on duty)
        if (this.post == null || !(world.getBlockEntity(this.post) instanceof CatPostBlock.Cushion c) || !c.taken() || !c.knows(this)) {
            this.discard();
            return;
        }
        if (Foes.down(world, this.post)) {
            // somebody has run over its cushion: it is off, and comes back when it is sorry for itself no longer
            this.runs(world, 1.5);
            return;
        }
        boolean minds = c.onDuty(world), dream = QuietWorld.is(world);
        long tod = dream ? 0L : world.getTimeOfDay() % 24000L;
        boolean night = dream || tod > 12000L && tod < 23500L;
        if (!dream && minds && tod >= 22000L && tod < 22300L) {
            // it is four, and there is no holding it
            this.wild = 20;
        }
        if (this.wild > 0) {
            this.wild--;
            this.runs(world, 1.8);
            return;
        }
        Vec3d at = Vec3d.ofBottomCenter(this.post).add(0.0, 0.25, 0.0);
        if (this.rest > 0) {
            this.rest--;
        }
        if (minds && night && this.prey == null && this.rest <= 0 && this.age % 4 == 0) {
            this.prey = this.finds(world, at);
        }
        if (this.prey != null) {
            this.takes(world);
            return;
        }
        double off = this.getPos().squaredDistanceTo(at);
        if (off > 0.09) {
            this.setInSittingPose(false);
            this.setInSleepingPose(false);
            if (this.slips(world, at)) {
                return;
            }
            if (off < 1.4) {
                this.getNavigation().stop();
                this.getMoveControl().moveTo(at.x, at.y, at.z, 0.7);
                if (this.isOnGround() && at.y > this.getY() + 0.1) {
                    this.setVelocity((at.x - this.getX()) * 0.2, 0.25, (at.z - this.getZ()) * 0.2);
                }
            } else if (this.getNavigation().isIdle() && !this.getNavigation().startMovingTo(at.x, at.y, at.z, 1.1) && this.age % 200 == 0) {
                this.refreshPositionAndAngles(at.x, at.y, at.z, this.getYaw(), 0.0F);
            }
            return;
        }
        this.getNavigation().stop();
        this.setVelocity(0.0, this.getVelocity().y, 0.0);
        // by day it sleeps there like any cat; by night it sits
        this.setInSleepingPose(!night);
        this.setInSittingPose(night);
        float yaw = world.getBlockState(this.post).get(GuardBlock.FACING).asRotation();
        this.setYaw(yaw);
        this.bodyYaw = yaw;
        if (minds && this.age % 40 == 0) {
            this.purrs(world);
        }
    }

    private void purrs(ServerWorld world) {
        this.playSound(SoundEvents.ENTITY_CAT_PURR, 0.45F, 0.96F + this.random.nextFloat() * 0.08F);
        if (QuietWorld.is(world)) {
            Duty duty = Duty.of(this);
            if (duty != null && duty.head().squaredDistanceTo(this.getPos()) < 49.0) {
                duty.soothes("cat", 40, (float)PURRS * 2.0F);
            }
        }
        for (PlayerEntity p : world.getEntitiesByClass(PlayerEntity.class, this.getBoundingBox().expand(5.0, 2.5, 5.0), p -> p.isAlive() && !p.isSpectator() && p.getHealth() < p.getMaxHealth())) {
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 60, 0, true, false, true));
        }
    }

    private LivingEntity finds(ServerWorld world, Vec3d at) {
        LivingEntity best = null;
        double sees = SEES * Stripes.better(world, this.post), least = sees * sees;
        for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, new Box(this.post).expand(sees, sees * 0.6, sees), e -> e.isAlive() && e.getType().isIn(PREY))) {
            double far = e.squaredDistanceTo(at);
            if (far < least && (QuietWorld.is(world) || this.canSee(e))) {
                least = far;
                best = e;
            }
        }
        return best;
    }

    /** One leap, and it has it; or it has not, and looks as if it had not wanted it. */
    private void takes(ServerWorld world) {
        LivingEntity e = this.prey;
        if (!e.isAlive() || e.squaredDistanceTo(Vec3d.ofCenter(this.post)) > (SEES * 1.25 + 4.0) * (SEES * 1.25 + 4.0) || ++this.leaps > 90) {
            this.prey = null;
            this.leaps = 0;
            this.rest = 20;
            return;
        }
        this.setInSittingPose(false);
        this.setInSleepingPose(false);
        this.getLookControl().lookAt(e, 60.0F, 60.0F);
        double far = Math.sqrt(this.squaredDistanceTo(e.getX(), e.getBodyY(0.5), e.getZ()));
        if (far >= 1.5 && this.slips(world, new Vec3d(e.getX(), e.getBodyY(0.3), e.getZ()))) {
            return;
        }
        if (far < 1.5) {
            Through.softly(e, world.getDamageSources().mobAttack(this), (float)(STRIKES * Stripes.grim(world, this.post)));
            world.playSound(null, this.getX(), this.getY(), this.getZ(), QuietThings.THROUGH, SoundCategory.NEUTRAL, 0.4F, 1.5F);
            this.prey = null;
            this.leaps = 0;
            // (one that has learnt it hardly draws breath between one leap and the next)
            this.rest = Stripes.knows(world, this.post) ? BREATH / 3 : BREATH;
            return;
        }
        if (far < 5.0 && this.isOnGround()) {
            Vec3d to = e.getPos().add(0.0, e.getHeight() * 0.5, 0.0).subtract(this.getPos());
            double t = Math.max(5.0, far * 2.2);
            this.setVelocity(to.x / t * 1.25, MathHelper.clamp(to.y / t + 0.04 * t, 0.22, 0.85), to.z / t * 1.25);
            this.setYaw((float)(MathHelper.atan2(to.z, to.x) * 57.2957795) - 90.0F);
        } else if (this.isOnGround()) {
            this.getNavigation().startMovingTo(e, 1.7);
        }
    }

    /** In a dream there is no wall for a cat that has seen something behind it: it is through, and through again when it goes back to its cushion. */
    private boolean slips(ServerWorld world, Vec3d to) {
        Vec3d from = this.getPos().add(0.0, 0.3, 0.0);
        Vec3d off = to.subtract(this.getPos());
        double far = off.length();
        if (!QuietWorld.is(world) || far < 0.35 || world.isSpaceEmpty(this) && !this.behind(world, from, to)) {
            this.still();
            return false;
        }
        if (!this.noClip) {
            this.getNavigation().stop();
            com.windykindy49.dreamrift.quiet.Ripple.along(world, this, from, to.add(0.0, 0.3, 0.0));
        }
        this.noClip = true;
        this.setNoGravity(true);
        this.setVelocity(off.multiply(Math.min(1.0, 0.42 / far)));
        this.setYaw((float)(MathHelper.atan2(off.z, off.x) * 57.2957795) - 90.0F);
        return true;
    }

    private boolean behind(ServerWorld world, Vec3d from, Vec3d to) {
        return world.raycast(new net.minecraft.world.RaycastContext(from, to.add(0.0, 0.3, 0.0), net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, this))
            .getType() != net.minecraft.util.hit.HitResult.Type.MISS;
    }

    private void still() {
        if (this.noClip) {
            this.noClip = false;
            this.setNoGravity(false);
        }
    }

    private void runs(ServerWorld world, double pace) {
        this.setInSittingPose(false);
        this.setInSleepingPose(false);
        if (this.getNavigation().isIdle()) {
            double a = this.random.nextDouble() * Math.PI * 2.0, r = 3.0 + this.random.nextDouble() * 6.0;
            this.getNavigation().startMovingTo(this.post.getX() + 0.5 + Math.cos(a) * r, this.post.getY(), this.post.getZ() + 0.5 + Math.sin(a) * r, pace);
        }
        if (this.age % 7 == 0 && this.getVelocity().horizontalLengthSquared() > 0.01) {
            world.playSound(null, this.getX(), this.getY(), this.getZ(), QuietThings.GALLOPS, SoundCategory.NEUTRAL, 0.6F, 0.95F + this.random.nextFloat() * 0.1F);
        }
    }

    /** It is on duty: one may stroke it, and that is all. */
    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand == Hand.MAIN_HAND && player.getStackInHand(hand).isEmpty()) {
            if (!this.getWorld().isClient()) {
                this.getWorld().sendEntityStatus(this, (byte)18);
                this.playSound(SoundEvents.ENTITY_CAT_PURREOW, 0.6F, 1.0F);
            }
            return ActionResult.success(this.getWorld().isClient());
        }
        return ActionResult.PASS;
    }

    /** A blow frightens it off, and does it no harm: in a while it is back on its cushion. */
    @Override
    public boolean damage(DamageSource source, float amount) {
        if (source.isOf(DamageTypes.GENERIC_KILL) || source.isOf(DamageTypes.OUT_OF_WORLD)) {
            return super.damage(source, amount);
        }
        if (!this.getWorld().isClient() && source.getAttacker() != null && this.wild <= 0) {
            this.playSound(SoundEvents.ENTITY_CAT_HISS, 0.8F, 1.0F);
            this.prey = null;
            this.wild = 100;
        }
        return false;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (this.post != null) {
            nbt.put("Post", NbtHelper.fromBlockPos(this.post));
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("Post")) {
            this.post = NbtHelper.toBlockPos(nbt.getCompound("Post"));
        }
    }

    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) {
        return false;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    public boolean canBeLeashedBy(PlayerEntity player) {
        return false;
    }

    @Override
    public boolean canBreedWith(net.minecraft.entity.passive.AnimalEntity other) {
        return false;
    }

    @Override
    public boolean shouldDropXp() {
        return false;
    }

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }
}
