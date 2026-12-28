package com.windykindy49.dreamrift.quiet.guards;

import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.guard.Dreamt;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Mind;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.guard.Through;
import com.windykindy49.dreamrift.quiet.Duty;
import com.windykindy49.dreamrift.quiet.Guards;
import com.windykindy49.dreamrift.quiet.QuietLearn;
import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.quiet.QuietWorld;
import com.windykindy49.dreamrift.quiet.Stripes;
import com.windykindy49.dreamrift.registry.ModEffects;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The plush giant: a golem, as somebody has sewn him who was fond of him. Of an evening he sits down in the doorway with a sigh. Whoever comes who has no business there is taken into both arms, and he does not let go of them for
 * a good while. Nobody has ever heard him do it. By day one may sit on his shoulders and be carried about, and by night sleep in his lap.
 */
public class PlushEntity extends PathAwareEntity implements Dreamt {
    /** How near somebody has to come for him to get up; how near for him to lay his arms about them; and how far from his place he goes for that, in blocks. */
    public static double NOTICES = 7.0, REACHES = 2.2, GOES = 3.5;
    /** How many he can hold at once, for how long, and how long his arms rest then, in ticks; and how hard he hugs, in halves of a heart a second. */
    public static int AT_ONCE = 2, HOLDS = 100, RESTS = 90;
    public static double HUGS = 2.0;

    public static final int SITS = 0, STANDS = 1, HOLDING = 2, CARRIES = 3;
    private static final String ROLL = "entity.dreamrift.quiet_plush_giant";
    private static final TrackedData<Byte> STATE = DataTracker.registerData(PlushEntity.class, TrackedDataHandlerRegistry.BYTE);
    /** Whether he makes room for a friend just now. */
    private static final TrackedData<Boolean> LETS = DataTracker.registerData(PlushEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    private Vec3d home;
    private float homeYaw;
    private UUID owner;
    private BlockPos post;
    private final List<LivingEntity> held = new ArrayList<>();
    /** What he has learnt by standing guard: how much longer he holds them, how many more, and how much harder he hugs. */
    private double longer = 1.0, harder = 1.0;
    private int more;
    private int since, rests, lets, still;
    private boolean alone;
    /** He is only dreamt of, because he sits by that house awake: there is no moonlight in him, and he is on no roll. */
    private boolean dreamt;
    /** On the side of whoever looks: how far he sits, how far his arms are about somebody, and how he breathes; each now and a tick ago. */
    public float sits = 1.0F, sitsBefore = 1.0F, arms, armsBefore;

    public PlushEntity(EntityType<? extends PlushEntity> type, World world) {
        super(type, world);
        this.setStepHeight(1.1F);
        this.setPersistent();
        this.experiencePoints = 0;
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 60.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.26).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 16.0)
            .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 1.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(STATE, (byte)SITS);
        this.dataTracker.startTracking(LETS, false);
    }

    public int state() {
        return this.dataTracker.get(STATE);
    }

    private void state(int now) {
        if (this.state() != now) {
            this.dataTracker.set(STATE, (byte)now);
            this.since = 0;
            if (now == SITS) {
                this.playSound(QuietThings.PLUSH_SIGHS, 0.7F, 0.96F + this.random.nextFloat() * 0.08F);
            } else if (now == STANDS) {
                this.playSound(QuietThings.PLUSH_SEAMS, 0.6F, 0.95F + this.random.nextFloat() * 0.1F);
            }
        }
    }

    public UUID owner() {
        return this.owner;
    }

    /** The place by which he is on the roll; null as long as he is not. */
    public BlockPos post() {
        return this.post;
    }

    /** Whom he has in his arms. */
    public int holds() {
        return this.held.size();
    }

    /** He is set down here by this one, and this is his place from now on. */
    public void sets(ServerPlayerEntity by, Vec3d at, float yaw) {
        this.owner = by.getUuid();
        this.home = at;
        this.homeYaw = yaw;
        this.refreshPositionAndAngles(at.x, at.y, at.z, yaw, 0.0F);
        this.bodyYaw = this.headYaw = this.prevBodyYaw = this.prevHeadYaw = yaw;
        this.enroll();
    }

    @Override
    public void dreamt(Vec3d off) {
        this.dreamt = true;
        this.home = this.home == null ? null : this.home.add(off);
        this.post = null;
    }

    /** One line on the roll of those who stand guard; it is written anew now and then, for he has no block to stand for him. */
    private void enroll() {
        if (this.getWorld() instanceof ServerWorld world && !this.dreamt) {
            BlockPos at = BlockPos.ofFloored(this.home);
            if (this.post == null || !ROLL.equals(Muster.who(world, this.post)) || !this.post.isWithinDistance(at, 3.0)) {
                this.leaves(world);
                while (Muster.who(world, at) != null && !ROLL.equals(Muster.who(world, at))) {
                    at = at.up();
                }
                this.post = at;
            }
            Muster.enter(world, this.post, this.owner, ROLL, world.getServer().getOverworld().getTime() + 2400L);
        }
    }

    private void leaves(ServerWorld world) {
        String who = this.post == null ? null : Muster.who(world, this.post);
        if (this.post != null && (who == null || ROLL.equals(who))) {
            Muster.leave(world, this.post);
        }
        this.post = null;
    }

    // ------------------------------------------------------------------------------------------------ what he does

    @Override
    protected void mobTick() {
        super.mobTick();
        ServerWorld world = (ServerWorld)this.getWorld();
        this.since++;
        this.rests = Math.max(0, this.rests - 1);
        boolean dream = QuietWorld.is(world);
        if (this.home == null) {
            this.home = this.getPos();
            this.homeYaw = this.getYaw();
        }
        if (this.age % 600 == 1) {
            this.enroll();
        }
        if (this.age % 40 == 2) {
            BlockPos at = this.post != null ? this.post : BlockPos.ofFloored(this.home);
            this.longer = Stripes.better(world, at);
            this.harder = Stripes.grim(world, at);
            this.more = Stripes.knows(world, at) ? 1 : 0;
        }
        this.lets = Math.max(0, this.lets - 1);
        if (this.age % 3 == 0) {
            this.passes(world);
        }
        if (this.hasPassengers()) {
            this.lose(world, false);
            this.state(CARRIES);
            return;
        }
        if (this.state() == CARRIES) {
            // here he has been brought, and here he stays
            this.home = this.getPos();
            this.homeYaw = this.getYaw();
            this.enroll();
            this.state(STANDS);
        }
        if (this.age % 10 == 0) {
            this.alone = !Muster.attended(world, this.getPos(), this.owner);
        }
        if (this.age % 80 == 0 && this.getHealth() < this.getMaxHealth() && this.state() == SITS) {
            this.heal(1.0F);
        }
        if (Foes.hushed(world, this.getPos()) || this.alone) {
            this.lose(world, true);
            this.goesHome();
            return;
        }
        if (!this.held.isEmpty()) {
            this.hugs(world);
            return;
        }
        LivingEntity who = this.rests > 0 && this.state() != SITS ? null : this.finds(world);
        if (who == null) {
            if (this.rests <= 0) {
                this.goesHome();
            }
            return;
        }
        this.state(STANDS);
        this.faces(who.getPos(), 24.0F);
        if (this.squaredDistanceTo(who) <= REACHES * REACHES + who.getWidth()) {
            this.getNavigation().stop();
            if (this.since > 5) {
                this.takes(world);
            }
        } else if (who.squaredDistanceTo(this.home) <= (GOES + REACHES) * (GOES + REACHES)) {
            this.getMoveControl().moveTo(who.getX(), this.getY(), who.getZ(), 1.0);
        }
    }

    private void faces(Vec3d at, float quick) {
        double x = at.x - this.getX(), z = at.z - this.getZ();
        if (x * x + z * z > 0.01) {
            this.turnsTo((float)(MathHelper.atan2(z, x) * 57.2957795) - 90.0F, quick);
        }
    }

    private void turnsTo(float yaw, float quick) {
        this.setYaw(MathHelper.stepUnwrappedAngleTowards(this.getYaw(), yaw, quick));
        this.bodyYaw = this.headYaw = this.getYaw();
    }

    private void goesHome() {
        double far = this.getPos().multiply(1.0, 0.0, 1.0).squaredDistanceTo(this.home.multiply(1.0, 0.0, 1.0));
        if (far > 0.12 && this.still < 200) {
            this.state(STANDS);
            this.still++;
            if (far > 9.0 && this.getNavigation().isIdle()) {
                this.getNavigation().startMovingTo(this.home.x, this.home.y, this.home.z, 1.0);
            } else if (far <= 9.0) {
                this.getNavigation().stop();
                this.getMoveControl().moveTo(this.home.x, this.home.y, this.home.z, 0.9);
            }
            return;
        }
        if (far > 0.12) {
            // (he cannot get back to it, and sits down where he is)
            this.home = this.getPos();
        }
        this.still = 0;
        this.getNavigation().stop();
        this.setVelocity(0.0, this.getVelocity().y, 0.0);
        this.turnsTo(this.homeYaw, 12.0F);
        if (this.state() == STANDS && this.since > 24) {
            this.state(SITS);
        }
    }

    /** Whom he would rather have in his arms than in the house. What only flies past overhead is none of his. */
    private boolean minds(LivingEntity e) {
        return e != this && Foes.monster(e) && Mind.lets(e, Mind.Way.HELD) && !this.held.contains(e) && !e.hasVehicle() && e.getWidth() < 1.9F && e.getY() < this.getY() + 2.6 && e.getY() > this.getY() - 1.6;
    }

    private LivingEntity finds(ServerWorld world) {
        if (this.age % 4 != 0 && this.state() == SITS) {
            return null;
        }
        LivingEntity best = null;
        double least = NOTICES * NOTICES;
        for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, this.getBoundingBox().expand(NOTICES, 2.0, NOTICES), this::minds)) {
            double far = e.squaredDistanceTo(this);
            if (far < least && (far < 9.0 && Through.shown(e) || Through.sees(world, this.getEyePos(), e))) {
                least = far;
                best = e;
            }
        }
        return best;
    }

    /** Both his arms about them. */
    private void takes(ServerWorld world) {
        for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, this.getBoundingBox().expand(REACHES, 1.0, REACHES), this::minds)) {
            if (this.held.size() < AT_ONCE + this.more && e.squaredDistanceTo(this) <= REACHES * REACHES + e.getWidth() && e instanceof MobEntity m && Mind.of(m).hold((int)(HOLDS * this.longer))) {
                this.held.add(e);
                m.setTarget(null);
            }
        }
        if (!this.held.isEmpty()) {
            this.state(HOLDING);
            this.playSound(QuietThings.PLUSH_HUGS, 0.9F, 0.95F + this.random.nextFloat() * 0.1F);
            ServerPlayerEntity by = this.owner == null ? null : world.getServer().getPlayerManager().getPlayer(this.owner);
            if (by != null) {
                QuietLearn.grant(by, "hugged");
            }
        }
    }

    private void hugs(ServerWorld world) {
        this.getNavigation().stop();
        this.setVelocity(0.0, this.getVelocity().y, 0.0);
        this.held.removeIf(e -> !e.isAlive() || e.isRemoved() || e.getWorld() != world || e.squaredDistanceTo(this) > 16.0);
        float yaw = this.bodyYaw * 0.017453292F;
        for (int i = 0; i < this.held.size(); i++) {
            LivingEntity e = this.held.get(i);
            // (against his belly, one beside the other)
            double side = this.held.size() == 1 || i == 2 ? 0.0 : i % 2 == 0 ? -0.36 : 0.36, before = 0.72 + e.getWidth() * 0.35;
            Vec3d to = this.getPos().add(-MathHelper.sin(yaw) * before + MathHelper.cos(yaw) * side, 0.12, MathHelper.cos(yaw) * before + MathHelper.sin(yaw) * side);
            e.setVelocity(Vec3d.ZERO);
            e.fallDistance = 0.0F;
            e.setPosition(e.getPos().lerp(to, 0.35));
            if (e instanceof CreeperEntity c) {
                // (he thinks better of it)
                c.setFuseSpeed(-1);
            }
            if (this.since % 20 == 10) {
                Through.presses(e, this.getDamageSources().mobAttack(this), (float)(HUGS * this.harder));
            }
        }
        if (this.since % 34 == 20) {
            this.playSound(QuietThings.PLUSH_SEAMS, 0.35F, 0.85F + this.random.nextFloat() * 0.1F);
        }
        if (this.held.isEmpty() || this.since >= HOLDS * this.longer) {
            this.lose(world, true);
            this.state(STANDS);
        }
    }

    /** He opens his arms; whoever is still there is put back a good way from the door. */
    private void lose(ServerWorld world, boolean rests) {
        if (this.held.isEmpty()) {
            return;
        }
        float yaw = this.bodyYaw * 0.017453292F;
        for (LivingEntity e : this.held) {
            if (e.isAlive() && !e.isRemoved() && e.getWorld() == world && e instanceof MobEntity m) {
                Mind.of(m).release();
                m.setVelocity(-MathHelper.sin(yaw) * 0.55, 0.26, MathHelper.cos(yaw) * 0.55);
                m.velocityModified = true;
            }
        }
        this.held.clear();
        if (rests) {
            this.rests = RESTS;
        }
    }

    /** A friend wants to go by: he draws in his belly, and there is room. */
    private void passes(ServerWorld world) {
        for (ServerPlayerEntity p : world.getPlayers(p -> p.isAlive() && p.squaredDistanceTo(this) < 1.75 * 1.75)) {
            if (this.owner == null || Foes.friend(p, this.owner) || QuietWorld.is(world)) {
                this.lets = 14;
            }
        }
        boolean now = this.lets > 0;
        if (this.dataTracker.get(LETS) != now) {
            this.dataTracker.set(LETS, now);
        }
    }

    /** He is a door that lives: whoever does not belong there does not get past him. */
    @Override
    public boolean isCollidable() {
        return this.isAlive() && !this.dataTracker.get(LETS) && !this.hasPassengers();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushAway(Entity entity) {
    }

    // ------------------------------------------------------------------------------------------------ hands laid on him

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack in = player.getStackInHand(hand);
        if (hand != Hand.MAIN_HAND || player.isSpectator()) {
            return ActionResult.PASS;
        }
        if (in.isIn(net.minecraft.registry.tag.ItemTags.WOOL) && this.getHealth() < this.getMaxHealth()) {
            if (!this.getWorld().isClient()) {
                this.heal(20.0F);
                in.decrement(player.getAbilities().creativeMode ? 0 : 1);
                this.playSound(QuietThings.PLUSH_SEAMS, 0.8F, 1.2F);
            }
            return ActionResult.success(this.getWorld().isClient());
        }
        if (!in.isEmpty()) {
            return ActionResult.PASS;
        }
        if (!(player instanceof ServerPlayerEntity p)) {
            return ActionResult.SUCCESS;
        }
        boolean dream = QuietWorld.is(this.getWorld());
        if (!dream && this.owner != null && !Foes.friend(p, this.owner)) {
            p.sendMessage(Text.translatable("message.dreamrift.quiet.plush.not_yours", Foes.name(p.getServer(), this.owner)), true);
            return ActionResult.CONSUME;
        }
        if (p.isSneaking()) {
            this.taken(p, dream);
        } else if (dream || this.hasPassengers()) {
            return ActionResult.CONSUME;
        } else if (Duty.dark(p.getServerWorld()) && SleepManager.isAwakened(p) && !p.hasStatusEffect(ModEffects.WEARINESS) && !SleepManager.isAsleep(p)) {
            // in his lap one sleeps as well as in any bed
            float yaw = this.bodyYaw * 0.017453292F;
            this.lose(p.getServerWorld(), false);
            this.turnsTo(this.homeYaw, 360.0F);
            p.teleport(p.getServerWorld(), this.getX() - MathHelper.sin(yaw) * 0.75, this.getY() + 0.62, this.getZ() + MathHelper.cos(yaw) * 0.75, this.bodyYaw + 90.0F, 0.0F);
            Slumber.putToSleep(p);
            QuietLearn.grant(p, "lap");
        } else {
            this.lose(p.getServerWorld(), false);
            p.startRiding(this);
            this.state(CARRIES);
        }
        return ActionResult.SUCCESS;
    }

    /** Somebody takes him under their arm. */
    private void taken(ServerPlayerEntity p, boolean dream) {
        ServerWorld world = p.getServerWorld();
        if (dream && !Duty.sets(world, p.getX())) {
            return;
        }
        this.lose(world, false);
        this.leaves(world);
        ItemStack s = new ItemStack(QuietThings.PLUSH_ITEM);
        if (this.hasCustomName()) {
            s.setCustomName(this.getCustomName());
        }
        if (!p.getAbilities().creativeMode || p.getInventory().count(QuietThings.PLUSH_ITEM) == 0) {
            p.getInventory().offerOrDrop(s);
        }
        if (!this.dreamt) {
            Guards.back(p);
        }
        world.playSound(null, this.getX(), this.getY(), this.getZ(), QuietThings.PLUSH_HUGS, SoundCategory.NEUTRAL, 0.8F, 1.2F);
        world.spawnParticles(QuietThings.FLUFF, this.getX(), this.getBodyY(0.5), this.getZ(), 12, 0.5, 0.7, 0.5, 0.02);
        this.discard();
    }

    // ------------------------------------------------------------------------------------------------ on his shoulders

    @Override
    public LivingEntity getControllingPassenger() {
        return this.getFirstPassenger() instanceof PlayerEntity p ? p : null;
    }

    @Override
    protected void tickControlled(PlayerEntity controllingPlayer, Vec3d movementInput) {
        super.tickControlled(controllingPlayer, movementInput);
        this.setRotation(controllingPlayer.getYaw(), controllingPlayer.getPitch() * 0.3F);
        this.prevYaw = this.bodyYaw = this.headYaw = this.getYaw();
    }

    @Override
    protected Vec3d getControlledMovementInput(PlayerEntity controllingPlayer, Vec3d movementInput) {
        float along = controllingPlayer.forwardSpeed;
        return new Vec3d(controllingPlayer.sidewaysSpeed * 0.4F, 0.0, along < 0.0F ? along * 0.4F : along);
    }

    /** (He takes his time.) */
    @Override
    protected float getSaddledSpeed(PlayerEntity controllingPlayer) {
        return (float)this.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED) * 0.42F;
    }

    @Override
    public double getMountedHeightOffset() {
        return 1.15;
    }

    /** (Behind his head, and with a leg on either side of it.) */
    @Override
    protected void updatePassengerPosition(Entity passenger, PositionUpdater positionUpdater) {
        float yaw = this.bodyYaw * 0.017453292F;
        positionUpdater.accept(passenger, this.getX() + MathHelper.sin(yaw) * 0.30, this.getY() + this.getMountedHeightOffset() + passenger.getHeightOffset(), this.getZ() - MathHelper.cos(yaw) * 0.30);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return !this.hasPassengers() && passenger instanceof PlayerEntity;
    }

    // ------------------------------------------------------------------------------------------------ what he is made of

    /** He cannot be hurt by whoever is fond of him, nor by a fall, nor choke in a wall: he is stuffed. Fire is another matter. */
    @Override
    public boolean damage(DamageSource source, float amount) {
        if (source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.isOf(DamageTypes.GENERIC_KILL)) {
            return super.damage(source, amount);
        }
        if (QuietWorld.is(this.getWorld()) || source.isIn(DamageTypeTags.IS_FALL) || source.isIn(DamageTypeTags.IS_DROWNING) || source.isOf(DamageTypes.IN_WALL) || source.isOf(DamageTypes.CACTUS) || source.isOf(DamageTypes.SWEET_BERRY_BUSH)
            || source.getAttacker() instanceof ServerPlayerEntity p && (this.owner == null || Foes.friend(p, this.owner))) {
            return false;
        }
        return super.damage(source, source.isIn(DamageTypeTags.IS_FIRE) ? amount * 2.0F : amount * 0.5F);
    }

    /** His seams have given way; but he is only to be stuffed anew, and set up again. (He is nobody's prey: it is all the same to him whether beasts leave anything in this world.) */
    @Override
    protected void dropInventory() {
        ItemStack s = new ItemStack(QuietThings.PLUSH_ITEM);
        if (this.hasCustomName()) {
            s.setCustomName(this.getCustomName());
        }
        this.dropStack(s);
        if (this.getWorld() instanceof ServerWorld world) {
            this.leaves(world);
            world.spawnParticles(QuietThings.FLUFF, this.getX(), this.getBodyY(0.5), this.getZ(), 40, 0.6, 0.9, 0.6, 0.06);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.sitsBefore = this.sits;
            this.armsBefore = this.arms;
            int s = this.state();
            this.sits = MathHelper.stepTowards(this.sits, s == SITS ? 1.0F : 0.0F, 0.07F);
            this.arms = MathHelper.stepTowards(this.arms, s == HOLDING ? 1.0F : 0.0F, 0.14F);
            if (this.age <= 1) {
                this.sits = this.sitsBefore = s == SITS ? 1.0F : 0.0F;
            }
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (this.getWorld() instanceof ServerWorld world && !this.held.isEmpty()) {
            this.lose(world, false);
        }
        super.remove(reason);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (this.owner != null) {
            nbt.putUuid("Owner", this.owner);
        }
        if (this.home != null) {
            nbt.putDouble("HomeX", this.home.x);
            nbt.putDouble("HomeY", this.home.y);
            nbt.putDouble("HomeZ", this.home.z);
            nbt.putFloat("HomeYaw", this.homeYaw);
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.owner = nbt.containsUuid("Owner") ? nbt.getUuid("Owner") : null;
        if (nbt.contains("HomeX")) {
            this.home = new Vec3d(nbt.getDouble("HomeX"), nbt.getDouble("HomeY"), nbt.getDouble("HomeZ"));
            this.homeYaw = nbt.getFloat("HomeYaw");
        }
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
    public ItemStack getPickBlockStack() {
        return new ItemStack(QuietThings.PLUSH_ITEM);
    }

    @Override
    protected void playStepSound(BlockPos pos, net.minecraft.block.BlockState state) {
        this.playSound(QuietThings.PLUSH_STEPS, 0.22F, 0.95F + this.random.nextFloat() * 0.1F);
    }

    /** (Nobody has ever heard him; a sculk sensor has not either.) */
    @Override
    protected MoveEffect getMoveEffect() {
        return MoveEffect.SOUNDS;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return QuietThings.PLUSH_SEAMS;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return QuietThings.PLUSH_SIGHS;
    }
}
