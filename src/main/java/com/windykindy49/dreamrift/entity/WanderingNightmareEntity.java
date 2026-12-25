package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModSounds;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * A wandering nightmare of the common plane. It has no rule to it and nothing to solve: it is a beast, and it is fought. It goes from
 * rift to rift along the streams and falls on any dreamer it sees. Fireflies go out where it passes, and lie dark on the stream behind
 * it: by that trail it is hunted.
 */
public class WanderingNightmareEntity extends HostileEntity {
    public static final Identifier LOOT = Dreamrift.id("entities/wandering_nightmare"), LOOT_NEW_MOON = Dreamrift.id("entities/wandering_nightmare_new_moon");
    /** A dark firefly is left every so many blocks of its way. */
    public static double TRAIL_STEP = 7.0;
    public static final Identifier LOOT_WEAK = Dreamrift.id("entities/weak_nightmare");
    /** The weak kind that nests in the ruins of forgotten dreams: smaller, soon killed, and it keeps to its ruin. */
    private static final net.minecraft.entity.data.TrackedData<Boolean> WEAK = net.minecraft.entity.data.DataTracker.registerData(WanderingNightmareEntity.class,
        net.minecraft.entity.data.TrackedDataHandlerRegistry.BOOLEAN);
    /** The great one of an invasion: many times the size, and it does not go until it is beaten. */
    private static final net.minecraft.entity.data.TrackedData<Boolean> GREAT = net.minecraft.entity.data.DataTracker.registerData(WanderingNightmareEntity.class,
        net.minecraft.entity.data.TrackedDataHandlerRegistry.BOOLEAN);
    private final net.minecraft.entity.boss.ServerBossBar bar = new net.minecraft.entity.boss.ServerBossBar(net.minecraft.text.Text.translatable("entity.dreamrift.great_nightmare"),
        net.minecraft.entity.boss.BossBar.Color.PURPLE, net.minecraft.entity.boss.BossBar.Style.NOTCHED_10);
    private int call;
    private BlockPos home;
    /** Which reach of the Source it came to be in; 0 for one of anywhere else. */
    public int sourceLevel;
    private Vec3d trail;
    private BlockPos visited;
    private int think, lonely;
    /** Its leap over a narrow tear in the stream, while it is in the air; and whether a wide one has turned it to go the other way along its stream. */
    private com.windykindy49.dreamrift.plane.Tears.Crossing crossing;
    private boolean turned;
    /** The rift it has set out for, and how far that was. */
    private BlockPos aim;
    private double aimFar;
    /** How fast it goes over a tear it leaps, in blocks a tick, and how high the leap takes it. */
    public static double LEAP_PACE = 0.32, LEAP_ARC = 0.9;

    public WanderingNightmareEntity(EntityType<? extends WanderingNightmareEntity> type, World world) {
        super(type, world);
        this.setStepHeight(1.0F);
        this.experiencePoints = 0;
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return HostileEntity.createHostileAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 40.0).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 6.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 28.0).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.4);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new MeleeAttackGoal(this, 1.25, true));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 12.0F));
        this.goalSelector.add(7, new LookAroundGoal(this));
        this.targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, 10, true, false, e -> e instanceof ServerPlayerEntity p && SleepManager.isDreaming(p)
            && PlaneField.backwaterNear(p.getX(), p.getZ(), 2.0) == null
            // one who has the fourth star of the Guardian is noticed from half as far
            && this.distanceTo(p) <= this.getAttributeValue(EntityAttributes.GENERIC_FOLLOW_RANGE) * com.windykindy49.dreamrift.bed.Badges.noticed(p)
            && (!com.windykindy49.dreamrift.core.Stars.has(p, "guardian", 4) || this.squaredDistanceTo(p) <= this.getAttributeValue(EntityAttributes.GENERIC_FOLLOW_RANGE)
                * this.getAttributeValue(EntityAttributes.GENERIC_FOLLOW_RANGE) * 0.25)));
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(WEAK, false);
        this.dataTracker.startTracking(GREAT, false);
    }

    public boolean isWeak() {
        return this.dataTracker.get(WEAK);
    }

    public boolean isGreat() {
        return this.dataTracker.get(GREAT);
    }

    /** Makes it the Great Nightmare of an invasion, with so much of its life left. */
    public void enlarge(float health) {
        this.dataTracker.set(GREAT, true);
        this.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(com.windykindy49.dreamrift.core.Invasion.HEALTH);
        this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(10.0);
        this.getAttributeInstance(EntityAttributes.GENERIC_FOLLOW_RANGE).setBaseValue(40.0);
        this.getAttributeInstance(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE).setBaseValue(1.0);
        this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.27);
        this.setHealth(Math.max(1.0F, Math.min(health, com.windykindy49.dreamrift.core.Invasion.HEALTH)));
        this.setCustomName(net.minecraft.text.Text.translatable("entity.dreamrift.great_nightmare"));
        this.setPersistent();
        this.calculateDimensions();
    }

    @Override
    public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
        if (this.isGreat()) {
            this.bar.addPlayer(player);
        }
    }

    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        this.bar.removePlayer(player);
    }

    @Override
    public boolean damage(net.minecraft.entity.damage.DamageSource source, float amount) {
        if (this.isGreat() && !this.getWorld().isClient()) {
            // it is brought down by those who fight it and by nothing else
            if (source.getAttacker() == null && !source.isOf(net.minecraft.entity.damage.DamageTypes.GENERIC_KILL)) {
                return false;
            }
            if (source.getAttacker() instanceof ServerPlayerEntity by) {
                com.windykindy49.dreamrift.core.Invasion.fought(by);
            }
        }
        return super.damage(source, amount);
    }

    @Override
    public boolean shouldSave() {
        // the great one is kept by the invasion itself, not by the ground it stands on
        return !this.isGreat() && super.shouldSave();
    }

    @Override
    public void remove(RemovalReason reason) {
        this.bar.clearPlayers();
        super.remove(reason);
    }

    /** Makes it one of the weak kind, nesting about this spot. */
    public void weaken(BlockPos home) {
        this.dataTracker.set(WEAK, true);
        this.home = home;
        this.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(12.0);
        this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(3.0);
        this.getAttributeInstance(EntityAttributes.GENERIC_FOLLOW_RANGE).setBaseValue(12.0);
        this.setHealth(12.0F);
        this.calculateDimensions();
    }

    @Override
    public void onTrackedDataSet(net.minecraft.entity.data.TrackedData<?> data) {
        if (WEAK.equals(data) || GREAT.equals(data)) {
            this.calculateDimensions();
        }
        super.onTrackedDataSet(data);
    }

    @Override
    public net.minecraft.entity.EntityDimensions getDimensions(net.minecraft.entity.EntityPose pose) {
        net.minecraft.entity.EntityDimensions full = super.getDimensions(pose);
        return this.isWeak() ? net.minecraft.entity.EntityDimensions.fixed(full.width * 0.65F, full.height * 0.65F)
            : this.isGreat() ? net.minecraft.entity.EntityDimensions.fixed(full.width * 1.6F, full.height * 2.2F) : full;
    }

    /** Whether the moon of the waking world is new: then there are more of them, they are stronger, and each carries a trophy. */
    public static boolean newMoon(World world) {
        return world.getServer() != null && com.windykindy49.dreamrift.plane.Nights.is(world.getServer(), com.windykindy49.dreamrift.plane.Nights.NEW_MOON);
    }

    @Override
    public void tick() {
        super.tick();
        // the great one smokes: the dark comes off it as it stands, and falls behind it as it walks
        if (this.getWorld().isClient() && this.isGreat() && this.isAlive()) {
            for (int n = 0; n < 2; n++) {
                this.getWorld().addParticle(com.windykindy49.dreamrift.registry.ModParticles.NIGHTMARE_DUST, this.getParticleX(0.6), this.getY() + this.random.nextDouble() * this.getHeight(),
                    this.getParticleZ(0.6), 0.0, 0.02 + this.random.nextDouble() * 0.03, 0.0);
            }
        }
    }

    /** Nothing shoves the great one: on a stream two blocks wide a shove is a fall, and the one it calls would push it off its own road. */
    @Override
    public boolean isPushable() {
        return !this.isGreat() && super.isPushable();
    }

    /**
     * Where one of its pack comes out of its shadow: a place to stand two to four blocks from it, with as much ground about it as
     * there is, and of such places the one nearest its prey. Its own place if there is none: then the two stand in one another.
     */
    private BlockPos shadow(ServerWorld world) {
        BlockPos best = this.getBlockPos();
        if (!Plane.is(world)) {
            return best;
        }
        LivingEntity prey = this.getTarget();
        double bestScore = -1.0;
        BlockPos.Mutable at = new BlockPos.Mutable();
        for (int dz = -4; dz <= 4; dz++) {
            for (int dx = -4; dx <= 4; dx++) {
                int far = dx * dx + dz * dz, x = this.getBlockX() + dx, z = this.getBlockZ() + dz;
                if (far < 4 || far > 16 || !PlaneField.firm(x, z)) {
                    continue;
                }
                int y = PlaneField.level(x, z) + 1;
                if (Math.abs(y - this.getBlockY()) > 2 || world.getBlockState(at.set(x, y - 1, z)).getCollisionShape(world, at).isEmpty()
                    || !world.getBlockState(at.set(x, y, z)).getCollisionShape(world, at).isEmpty() || !world.getBlockState(at.set(x, y + 1, z)).getCollisionShape(world, at).isEmpty()) {
                    continue;
                }
                int room = 0;
                for (int nz = -1; nz <= 1; nz++) {
                    for (int nx = -1; nx <= 1; nx++) {
                        room += PlaneField.firm(x + nx, z + nz) && Math.abs(PlaneField.level(x + nx, z + nz) + 1 - y) <= 1 ? 1 : 0;
                    }
                }
                double score = room * 100.0 - (prey == null ? far : prey.squaredDistanceTo(x + 0.5, y, z + 0.5)) * 0.01;
                if (score > bestScore) {
                    bestScore = score;
                    best = new BlockPos(x, y, z);
                }
            }
        }
        return best;
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (!(this.getWorld() instanceof ServerWorld world)) {
            return;
        }
        if (this.crossing != null) {
            if (com.windykindy49.dreamrift.plane.Tears.carry(this, this.crossing)) {
                return;
            }
            this.crossing = null;
            this.think = 0;
        } else if (this.hasNoGravity()) {
            // (it was put away in the middle of a leap)
            this.setNoGravity(false);
        }
        // a narrow tear in the stream does not keep it from whom it hunts: it leaps it. A wide one does
        if (this.age % 5 == 0 && this.getTarget() != null && !this.isWeak()) {
            this.crossing = com.windykindy49.dreamrift.plane.Tears.begin(this, this.getTarget().getX(), this.getTarget().getZ(), false, LEAP_PACE, LEAP_ARC);
            if (this.crossing != null) {
                this.playSound(ModSounds.WANDERER_BITE, 0.6F, 0.6F);
                return;
            }
        }
        if (this.isWeak()) {
            // it keeps to its ruin: it lets go of whoever leaves it, and walks about in it
            if (this.age % 10 != 0 || this.home == null) {
                return;
            }
            LivingEntity prey = this.getTarget();
            if (prey != null && prey.getBlockPos().getSquaredDistance(this.home) > 14.0 * 14.0) {
                this.setTarget(null);
                prey = null;
            }
            if (prey == null && (this.think-- <= 0 || this.getBlockPos().getSquaredDistance(this.home) > 10.0 * 10.0)) {
                this.think = 8 + this.random.nextInt(8);
                this.getNavigation().startMovingTo(this.home.getX() + 0.5 + this.random.nextInt(11) - 5, this.home.getY(), this.home.getZ() + 0.5 + this.random.nextInt(11) - 5, 0.7);
            }
            if (world.getClosestPlayer(this.getX(), this.getY(), this.getZ(), 96.0, false) == null && ++this.lonely > 120) {
                this.discard();
            }
            return;
        }
        if (this.isGreat()) {
            if (this.getY() < PlaneField.level(this.getBlockX(), this.getBlockZ()) - 24) {
                com.windykindy49.dreamrift.core.Invasion.lost(this);
                this.discard();
                return;
            }
            this.bar.setPercent(this.getHealth() / this.getMaxHealth());
            // it does not walk alone: now and then, while it has someone to hunt, another comes out of its shadow
            if (this.getTarget() != null && ++this.call >= com.windykindy49.dreamrift.core.Invasion.CALLS_EVERY) {
                this.call = 0;
                if (world.getEntitiesByClass(WanderingNightmareEntity.class, this.getBoundingBox().expand(24.0), w -> !w.isGreat() && w.isAlive()).size() < com.windykindy49.dreamrift.core.Invasion.PACK) {
                    com.windykindy49.dreamrift.plane.PlaneLife.wanderer(world, this.shadow(world), false);
                    this.playSound(com.windykindy49.dreamrift.registry.ModSounds.GREAT_ROAR, 2.0F, 0.9F + this.random.nextFloat() * 0.2F);
                }
            }
        }
        // its trail: fireflies near it go out, and one lies dark on the stream at every few steps of its way
        if (this.trail == null) {
            this.trail = this.getPos();
        }
        if (this.age % 10 == 0) {
            for (DreamFireflyEntity fly : world.getEntitiesByClass(DreamFireflyEntity.class, this.getBoundingBox().expand(5.0), f -> !f.isDark())) {
                fly.setDark(true);
                fly.setPosition(fly.getX(), this.getY() + 0.05, fly.getZ());
            }
            if (this.isOnGround() && this.getPos().squaredDistanceTo(this.trail) >= TRAIL_STEP * TRAIL_STEP) {
                this.trail = this.getPos();
                DreamFireflyEntity dead = ModEntities.DREAM_FIREFLY.create(world);
                dead.refreshPositionAndAngles(this.getX(), this.getY() + 0.05, this.getZ(), this.random.nextFloat() * 360.0F, 0.0F);
                dead.setDark(true);
                world.spawnEntity(dead);
            }
        }
        // a quiet backwater is closed to it: it lets go of whoever has reached one, and if it is carried into one itself it makes its way out
        if (Plane.is(world) && this.age % 10 == 0) {
            LivingEntity prey = this.getTarget();
            if (prey != null && PlaneField.backwaterNear(prey.getX(), prey.getZ(), 2.0) != null) {
                this.setTarget(null);
                this.getNavigation().stop();
            }
            PlaneField.Backwater pool = PlaneField.backwaterNear(this.getX(), this.getZ(), 4.0);
            if (pool != null) {
                this.setTarget(null);
                double dx = this.getX() - (pool.x() + 0.5), dz = this.getZ() - (pool.z() + 0.5), far = Math.max(0.5, Math.sqrt(dx * dx + dz * dz));
                BlockPos out = PlaneField.nearestStream((int)Math.floor(pool.x() + dx / far * (pool.radius() + 14.0)), (int)Math.floor(pool.z() + dz / far * (pool.radius() + 14.0)), 10);
                if (out != null) {
                    this.getNavigation().startMovingTo(out.getX() + 0.5, out.getY() + 1.0, out.getZ() + 0.5, 1.2);
                }
                this.think = 60;
                return;
            }
        }
        if (this.getTarget() != null) {
            this.lonely = 0;
            return;
        }
        if (world.getClosestPlayer(this.getX(), this.getY(), this.getZ(), 96.0, false) == null) {
            if (++this.lonely > (this.isGreat() ? com.windykindy49.dreamrift.core.Invasion.FADES_AFTER : 1200)) {
                if (this.isGreat()) {
                    // with no one near it is not there to be seen; but it is abroad still, as strong as it was left
                    com.windykindy49.dreamrift.core.Invasion.fade(this);
                }
                this.discard();
            }
            return;
        }
        this.lonely = 0;
        if (this.think-- > 0 && !this.getNavigation().isIdle()) {
            return;
        }
        this.think = 80;
        if (!Plane.is(world)) {
            return;
        }
        // from rift to rift
        BlockPos rift = Plane.nearestRiftBut(this.getX(), this.getZ(), 128.0, this.visited);
        if (rift != null) {
            if (rift.isWithinDistance(this.getPos(), 4.0)) {
                this.visited = rift;
                return;
            }
            com.windykindy49.dreamrift.plane.PlaneField.Tear before = com.windykindy49.dreamrift.plane.Tears.before(this, rift.getX() + 0.5, rift.getZ() + 0.5);
            double far = Math.sqrt(rift.getSquaredDistance(this.getPos()));
            if (before != null && before.wide() || rift.equals(this.aim) && far > this.aimFar - 1.0) {
                // a wide tear lies between it and that rift, or it has set out for it already and is no nearer: it gives that one up
                this.visited = rift;
                this.aim = null;
            } else {
                this.aim = rift;
                this.aimFar = far;
                this.crossing = com.windykindy49.dreamrift.plane.Tears.begin(this, rift.getX() + 0.5, rift.getZ() + 0.5, false, LEAP_PACE, LEAP_ARC);
                if (this.crossing != null || this.getNavigation().startMovingTo(rift.getX() + 0.5, rift.getY(), rift.getZ() + 0.5, 0.8)) {
                    return;
                }
            }
        }
        // or along the stream, up it as soon as down it
        Vec3d flow = PlaneField.flow(this.getX(), this.getZ());
        if (flow.lengthSquared() < 1.0e-6) {
            flow = new Vec3d(this.random.nextDouble() - 0.5, 0.0, this.random.nextDouble() - 0.5);
        }
        flow = flow.normalize().multiply(this.getId() % 2 == 0 != this.turned ? 14.0 : -14.0);
        // where the stream is torn wide ahead of it, it turns and goes the other way along it
        PlaneField.Tear ahead = PlaneField.tearNear(this.getX() + flow.x * 0.5, this.getZ() + flow.z * 0.5, 7.0);
        if (ahead != null && ahead.wide()) {
            double[] here = ahead.place(this.getX(), this.getZ()), there = ahead.place(this.getX() + flow.x, this.getZ() + flow.z);
            if (Math.abs(here[1]) <= 6.0 && Math.abs(there[0]) < Math.abs(here[0])) {
                this.turned = !this.turned;
                flow = flow.multiply(-1.0);
            }
        }
        BlockPos on = PlaneField.nearestStream((int)Math.floor(this.getX() + flow.x), (int)Math.floor(this.getZ() + flow.z), 8);
        if (on != null) {
            this.crossing = com.windykindy49.dreamrift.plane.Tears.begin(this, on.getX() + 0.5, on.getZ() + 0.5, false, LEAP_PACE, LEAP_ARC);
            if (this.crossing == null) {
                this.getNavigation().startMovingTo(on.getX() + 0.5, on.getY() + 1.0, on.getZ() + 0.5, 0.8);
            }
        }
    }

    /** Whether it is in the air over a tear in a stream just now. */
    public boolean crossing() {
        return this.crossing != null;
    }

    @Override
    protected boolean shouldDropLoot() {
        // what the great one leaves is shared out among those who fought it, not dropped
        return !this.isGreat() && super.shouldDropLoot();
    }

    @Override
    public Identifier getLootTableId() {
        return this.isWeak() ? LOOT_WEAK : newMoon(this.getWorld()) ? LOOT_NEW_MOON : LOOT;
    }

    @Override
    public boolean tryAttack(net.minecraft.entity.Entity target) {
        boolean hit = super.tryAttack(target);
        if (hit && target instanceof ServerPlayerEntity bitten) {
            com.windykindy49.dreamrift.core.Sonnik.learn(bitten, "wanderers");
        }
        if (hit) {
            this.playSound(ModSounds.WANDERER_BITE, 1.0F, 0.9F + this.random.nextFloat() * 0.2F);
        }
        return hit;
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (this.isGreat()) {
            if (this.getWorld() instanceof ServerWorld world) {
                this.bar.clearPlayers();
                com.windykindy49.dreamrift.core.Invasion.slain(world, this);
            }
        } else if (!this.getWorld().isClient() && source.getAttacker() instanceof ServerPlayerEntity player && this.isWeak()) {
            com.windykindy49.dreamrift.core.DreamerState.of(player).bump("ruin_nightmares", 1);
        } else if (!this.getWorld().isClient() && source.getAttacker() instanceof ServerPlayerEntity player) {
            com.windykindy49.dreamrift.plane.SandmanShop.slain(player);
            if (this.sourceLevel > 0) {
                com.windykindy49.dreamrift.plane.Source.spoils(player, this, this.sourceLevel);
            }
        }
    }

    /** It keeps to the streams: a way that ends in a fall into the void is no way for it. */
    @Override
    public int getSafeFallDistance() {
        return 2;
    }

    /**
     * Nor does it go over an edge by itself. It is wider than a block, and on a bridge of the spool, which is one block wide, or on the tongue of a torn stream it goes with a part of
     * itself over the void: where such a way turns, a step or a hop would take it past the turn, and it would be gone. So whatever would leave nothing under it is cut short, as the step
     * of one who walks with care is, and it goes on along the edge. A blow throws it off still, and over a narrow tear it leaps.
     */
    @Override
    protected Vec3d adjustMovementForSneaking(Vec3d movement, net.minecraft.entity.MovementType type) {
        boolean thrown = this.hurtTime > 0 || !this.isOnGround() && this.getAttacker() != null && this.age - this.getLastAttackedTime() < 40;
        if (type != net.minecraft.entity.MovementType.SELF || this.crossing != null || thrown || this.footing(movement.x, movement.z) || !this.footing(0.0, 0.0)) {
            return movement;
        }
        double x = movement.x, z = movement.z;
        while (x != 0.0 && !this.footing(x, 0.0)) {
            x = shorter(x);
        }
        while (z != 0.0 && !this.footing(0.0, z)) {
            z = shorter(z);
        }
        if (x != 0.0 && z != 0.0 && !this.footing(x, z)) {
            // at the inside of a corner it goes on the way it has further to go, and not across
            return Math.abs(movement.x) >= Math.abs(movement.z) ? new Vec3d(x, movement.y, 0.0) : new Vec3d(0.0, movement.y, z);
        }
        return new Vec3d(x, movement.y, z);
    }

    private static double shorter(double step) {
        return Math.abs(step) <= 0.05 ? 0.0 : step - Math.copySign(0.05, step);
    }

    /** Whether there would be something under a part of it, a step up or no more than one terrace down, if it were so far from where it is. */
    private boolean footing(double dx, double dz) {
        Box now = this.getBoundingBox();
        return !this.getWorld().isSpaceEmpty(this, new Box(now.minX + dx, now.minY - 4.5, now.minZ + dz, now.maxX + dx, now.minY + this.getStepHeight(), now.maxZ + dz));
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource source) {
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
    public boolean canHaveStatusEffect(net.minecraft.entity.effect.StatusEffectInstance effect) {
        return effect.getEffectType() != com.windykindy49.dreamrift.registry.ModEffects.SLEEP && effect.getEffectType() != com.windykindy49.dreamrift.registry.ModEffects.DROWSINESS
            && super.canHaveStatusEffect(effect);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        // a great one growls whatever it does; a common one sniffs about until it has found someone
        return this.isGreat() ? ModSounds.GREAT_AMBIENT : this.getTarget() == null && this.random.nextBoolean() ? ModSounds.WANDERER_SNIFF : ModSounds.WANDERER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isGreat() ? ModSounds.GREAT_HURT : ModSounds.WANDERER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.WANDERER_DEATH;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (this.visited != null) {
            nbt.putLong("Visited", this.visited.asLong());
        }
        if (this.isWeak() && this.home != null) {
            nbt.putLong("Nest", this.home.asLong());
        }
        if (this.sourceLevel > 0) {
            nbt.putInt("SourceLevel", this.sourceLevel);
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.visited = nbt.contains("Visited") ? BlockPos.fromLong(nbt.getLong("Visited")) : null;
        if (nbt.contains("Nest")) {
            this.weaken(BlockPos.fromLong(nbt.getLong("Nest")));
        }
        this.sourceLevel = nbt.getInt("SourceLevel");
    }

    @Override
    protected void playStepSound(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        this.playSound(this.isGreat() ? ModSounds.GREAT_STEP : ModSounds.WANDERER_STEP, this.isGreat() ? 1.0F : 0.22F, 0.95F + this.random.nextFloat() * 0.1F);
    }
}
