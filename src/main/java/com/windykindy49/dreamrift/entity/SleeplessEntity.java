package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;

/**
 * One of the Sleepless. From afar a traveller with a lantern; close by, the lantern is its eyes. It cannot bear that anyone sleeps:
 * it wakes every sleeper around it and walks to them. It keeps to dark forests and swamps at night, and comes for whoever holds back the dawn.
 */
public class SleeplessEntity extends HostileEntity {
    public static double WAKE_RADIUS = 10.0;
    /** What its hands are doing: nothing, pulling at a thread from where it stands, or drawing a nail. */
    private static final net.minecraft.entity.data.TrackedData<Byte> HANDS = net.minecraft.entity.data.DataTracker.registerData(SleeplessEntity.class, net.minecraft.entity.data.TrackedDataHandlerRegistry.BYTE);
    /** Whether it is no larger than a toy just now. */
    private static final net.minecraft.entity.data.TrackedData<Boolean> SMALL = net.minecraft.entity.data.DataTracker.registerData(SleeplessEntity.class, net.minecraft.entity.data.TrackedDataHandlerRegistry.BOOLEAN);
    public static final float TOY = 0.42F;
    /** Whether it is inside a wall just now, or in a hill: a shade that goes on. */
    private static final net.minecraft.entity.data.TrackedData<Boolean> SHADE = net.minecraft.entity.data.DataTracker.registerData(SleeplessEntity.class, net.minecraft.entity.data.TrackedDataHandlerRegistry.BOOLEAN);
    /** Whether it goes straight on through whatever there is, for there is no way as short as that; how long it takes no offence any more; and how dark it is, for the one who sees it. */
    private boolean slides;
    /** Whether it goes about what it has come for just now: something may have taken hold of it, or have called it away. */
    private boolean bent;
    private int calm;
    private float sunk, sunkBefore;
    /** How small it looks: it takes a moment. */
    private float shrunk, shrunkBefore;
    private BlockPos quarry;
    /** The nail it has come to draw, how near it has been to it, and how long it has come no nearer. */
    private BlockPos nail;
    private double nearest = Double.MAX_VALUE;
    private int still;

    public SleeplessEntity(EntityType<? extends SleeplessEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 6;
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return HostileEntity.createHostileAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 24.0).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 4.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.27).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0);
    }

    public static boolean canSpawn(EntityType<SleeplessEntity> type, ServerWorldAccess world, SpawnReason reason, BlockPos pos, Random random) {
        return !world.toServerWorld().isDay() && HostileEntity.canSpawnInDark(type, world, reason, pos, random);
    }

    public void setQuarry(BlockPos quarry) {
        this.quarry = quarry;
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(HANDS, (byte)0);
        this.dataTracker.startTracking(SMALL, false);
        this.dataTracker.startTracking(SHADE, false);
    }

    public boolean small() {
        return this.dataTracker.get(SMALL);
    }

    /** By a drawing pin as large as this one it is no larger than whoever plays with such things; farther off it is what it was. Small, it is as easily broken as a toy. */
    public void shrink(boolean small) {
        if (small != this.small()) {
            this.dataTracker.set(SMALL, small);
            this.calculateDimensions();
            this.playSound(ModSounds.SLEEPLESS_SHRINKS, 0.8F, small ? 1.15F : 0.75F);
        }
    }

    @Override
    public void onTrackedDataSet(net.minecraft.entity.data.TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (SMALL.equals(data)) {
            this.calculateDimensions();
        }
    }

    @Override
    public net.minecraft.entity.EntityDimensions getDimensions(net.minecraft.entity.EntityPose pose) {
        net.minecraft.entity.EntityDimensions own = super.getDimensions(pose);
        // (they are of a kind that keeps its size, and would not be scaled for the asking)
        return this.small() ? net.minecraft.entity.EntityDimensions.fixed(own.width * TOY, own.height * TOY) : own;
    }

    @Override
    public float getSoundPitch() {
        return super.getSoundPitch() * (this.small() ? 1.7F : 1.0F);
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return (!this.pulls() || byHand(source)) && super.damage(source, this.small() ? amount * 3.0F : amount);
    }

    /** One that has come for the nail is out of reach of everything that is only there: lava, a fall, water, an anvil, powder, a trap that shoots by itself. Only somebody's hand reaches it, and a guard. */
    public static boolean byHand(DamageSource source) {
        return source.isIn(net.minecraft.registry.tag.DamageTypeTags.BYPASSES_INVULNERABILITY) || !source.isIn(net.minecraft.registry.tag.DamageTypeTags.IS_EXPLOSION) && (source.getAttacker() instanceof LivingEntity
            || source.getTypeRegistryEntry().getKey().map(k -> k.getValue().getNamespace().equals(com.windykindy49.dreamrift.Dreamrift.ID)).orElse(false));
    }

    @Override
    public void tick() {
        super.tick();
        this.shrunkBefore = this.shrunk;
        this.shrunk = net.minecraft.util.math.MathHelper.clamp(this.shrunk + (this.small() ? 0.12F : -0.12F), 0.0F, 1.0F);
        this.sunkBefore = this.sunk;
        this.sunk = net.minecraft.util.math.MathHelper.clamp(this.sunk + (this.dataTracker.get(SHADE) ? 0.14F : -0.09F), 0.0F, 1.0F);
    }

    /** How much of a shade it is: 0 out in the open, 1 in a wall. */
    public float sunk(float delta) {
        return net.minecraft.util.math.MathHelper.lerp(delta, this.sunkBefore, this.sunk);
    }

    /** How large it is drawn: 1 as it is, {@link #TOY} when it is small. */
    public float drawn(float delta) {
        float k = net.minecraft.util.math.MathHelper.lerp(delta, this.shrunkBefore, this.shrunk);
        return net.minecraft.util.math.MathHelper.lerp(k * k * (3.0F - 2.0F * k), 1.0F, TOY);
    }

    public int hands() {
        return this.dataTracker.get(HANDS);
    }

    /** It comes for the nail that holds the moon, and for nobody, unless it is struck. */
    public void pullAt(BlockPos nail) {
        this.nail = nail;
        this.nearest = Double.MAX_VALUE;
        this.still = 0;
        if (nail == null) {
            this.dataTracker.set(HANDS, (byte)0);
        }
    }

    public boolean pulls() {
        return this.nail != null;
    }

    public boolean pullsAt(BlockPos nail) {
        return nail != null && nail.equals(this.nail);
    }

    // ------------------------------------------------------------------------------------------------ straight on

    /** How far it gets in a tick, on foot: and it is no faster and no slower where it goes through a wall. */
    private double pace() {
        double s = this.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        return s * s / 0.454;
    }

    /** Whether there is a way on foot to the nail that is not much longer than the straight line, and dry, and safe: if there is it is walked, and one sees it come. */
    private boolean walks(net.minecraft.entity.ai.pathing.Path way, double far) {
        if (way == null || !way.reachesTarget() || way.getLength() > far * 1.35 + 4.0) {
            return false;
        }
        for (int i = way.getCurrentNodeIndex(); i < way.getLength(); i++) {
            net.minecraft.entity.ai.pathing.PathNodeType t = way.getNode(i).type;
            if (t != net.minecraft.entity.ai.pathing.PathNodeType.WALKABLE && t != net.minecraft.entity.ai.pathing.PathNodeType.OPEN && t != net.minecraft.entity.ai.pathing.PathNodeType.WATER_BORDER) {
                return false;
            }
        }
        return true;
    }

    /** Whether it has its body in something solid. */
    private boolean within() {
        return !this.getWorld().isSpaceEmpty(this, this.getBoundingBox().contract(0.05));
    }

    private void slides(boolean now) {
        this.slides = now;
        this.noClip = now;
    }

    /** Something has called it aside: out in the open it goes on foot, like anybody. */
    public void onFoot() {
        if (this.slides && !this.within()) {
            this.slides(false);
        }
    }

    /** One step straight on, through whatever there is: along the ground wherever there is some to tread on, else by and by up or down to where it is bound for. */
    private void slide(net.minecraft.util.math.Vec3d to, double near) {
        double dx = to.x - this.getX(), dz = to.z - this.getZ(), far = Math.sqrt(dx * dx + dz * dz), pace = far <= near ? 0.0 : Math.min(this.pace(), far - near);
        double x = far < 1.0E-3 ? 0.0 : dx / far * pace, z = far < 1.0E-3 ? 0.0 : dz / far * pace, y = this.getY();
        // (where it lies as high over it as it is far away, or higher, there is nothing for it but to go up through the air: a pillar is no farther off than a meadow)
        double over = to.y - y, foot = this.pace();
        double ground = Math.abs(over) > Math.max(0.0, far - near) + 1.0 ? Double.NaN : this.ground(this.getX() + x, y, this.getZ() + z);
        double up = !Double.isNaN(ground) ? net.minecraft.util.math.MathHelper.clamp(ground - y, -0.35, 0.35) : far - near > Math.abs(over) ? over * pace / (far - near) : net.minecraft.util.math.MathHelper.clamp(over, -foot, foot);
        // (whoever is struck is thrown back in a wall as well, and gathers itself in half a second)
        net.minecraft.util.math.Vec3d v = this.getVelocity(), want = new net.minecraft.util.math.Vec3d(x, up, z);
        this.setVelocity(this.hurtTime > 0 ? v.add(want.subtract(v).multiply(0.25)) : want);
        if (pace > 0.0) {
            float yaw = (float)(net.minecraft.util.math.MathHelper.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
            this.setYaw(net.minecraft.util.math.MathHelper.stepUnwrappedAngleTowards(this.getYaw(), yaw, 12.0F));
            this.bodyYaw = this.getYaw();
        }
    }

    /** What it could tread on at this spot, a step higher or lower at the most, with room above it; not a number if there is nothing. */
    private double ground(double x, double y, double z) {
        World world = this.getWorld();
        net.minecraft.util.math.Box body = this.getBoundingBox().offset(x - this.getX(), 0.0, z - this.getZ()).contract(0.05, 0.0, 0.05);
        double best = Double.NaN;
        for (int c = net.minecraft.util.math.MathHelper.floor(y + 1.3); c >= net.minecraft.util.math.MathHelper.floor(y - 2.3); c--) {
            BlockPos p = BlockPos.ofFloored(x, c, z);
            net.minecraft.util.shape.VoxelShape shape = world.getBlockState(p).getCollisionShape(world, p);
            if (shape.isEmpty()) {
                continue;
            }
            double top = c + shape.getMax(net.minecraft.util.math.Direction.Axis.Y);
            if (Math.abs(top - y) <= 1.3 && (Double.isNaN(best) || Math.abs(top - y) < Math.abs(best - y)) && world.isSpaceEmpty(this, body.offset(0.0, top + 0.01 - y, 0.0))) {
                best = top;
            }
        }
        return best;
    }

    @Override
    public void travel(net.minecraft.util.math.Vec3d input) {
        if (this.slides && !this.getWorld().isClient()) {
            this.fallDistance = 0.0F;
            this.move(net.minecraft.entity.MovementType.SELF, this.getVelocity());
            this.updateLimbs(false);
        } else {
            super.travel(input);
        }
    }

    /** One that has come for the nail is not to be led about by the nose: it turns on whoever strikes it from close by, for a moment, and has done with it as soon as they are off again. */
    @Override
    public void setTarget(LivingEntity target) {
        super.setTarget(this.pulls() && target != null && (this.calm > 0 || target.squaredDistanceTo(this) > 36.0) ? null : target);
    }

    @Override
    public boolean startRiding(Entity entity, boolean force) {
        return !this.pulls() && super.startRiding(entity, force);
    }

    @Override
    public void slowMovement(net.minecraft.block.BlockState state, net.minecraft.util.math.Vec3d by) {
        if (!this.pulls()) {
            super.slowMovement(state, by);
        }
    }

    @Override
    public boolean isPushedByFluids() {
        return !this.pulls() && super.isPushedByFluids();
    }

    /** Five ticks of its coming: 0 while it is on its way or has somebody to see to, 2 when it has the nail in its hands; 1 when it gets no nearer, and pulls at the thread from where it stands. */
    public int pulling(net.minecraft.util.math.Vec3d at) {
        int how = 0;
        if (this.getTarget() == null) {
            double dx = this.getX() - at.x, dz = this.getZ() - at.z, far = Math.sqrt(dx * dx + dz * dz);
            if (far < 2.3 && Math.abs(this.getY() - at.y) < 2.5) {
                how = 2;
            } else if (far < this.nearest - 0.5) {
                this.nearest = far;
                this.still = 0;
            } else {
                this.still += 5;
                how = this.still > 160 ? 1 : 0;
            }
        }
        this.dataTracker.set(HANDS, (byte)how);
        return how;
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new PullGoal());
        this.goalSelector.add(1, new GoToBodyGoal());
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.8));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 12.0F));
        this.goalSelector.add(7, new LookAroundGoal(this));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, 10, true, false, e -> !com.windykindy49.dreamrift.quiet.QuietGear.capped(e)) {
            @Override
            public boolean canStart() {
                return !SleeplessEntity.this.pulls() && super.canStart();
            }
        });
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        ServerWorld world = (ServerWorld)this.getWorld();
        if (this.pulls()) {
            this.calm = Math.max(0, this.calm - 1);
            LivingEntity by = this.getTarget();
            if (by != null && (by.squaredDistanceTo(this) > 49.0 || this.squaredDistanceTo(this.nail.toCenterPos()) > 40.0 * 40.0)) {
                super.setTarget(null);
                this.calm = 100;
            }
        }
        if (this.slides) {
            boolean in = this.within();
            if (!this.pulls() || this.getTarget() != null || !this.bent) {
                // it has something else to see to now: out of the wall, and then it is one like the others
                if (in) {
                    this.slide(this.getTarget() != null ? this.getTarget().getPos() : this.getPos().add(this.getRotationVector().multiply(4.0, 0.0, 4.0)), 0.0);
                } else {
                    this.slides(false);
                }
            }
            this.shade(in);
        } else {
            this.shade(false);
        }
        if (world.isDay() && world.isSkyVisible(this.getBlockPos()) && this.age % 20 == 0) {
            // it does not burn: daylight simply has no place for it
            world.spawnParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getBodyY(0.5), this.getZ(), 20, 0.3, 0.6, 0.3, 0.01);
            this.discard();
            return;
        }
        if (this.age % 40 == 0 && this.wakes()) {
            boolean woke = false;
            for (Entity e : world.getOtherEntities(this, this.getBoundingBox().expand(WAKE_RADIUS), e -> Slumber.sleeps(e) && !(e instanceof SleepingBodyEntity))) {
                woke |= Slumber.rouse(e);
            }
            if (woke) {
                world.playSound(null, this.getBlockPos(), ModSounds.SLEEPLESS_WAKE, SoundCategory.HOSTILE, 1.0F, 1.0F);
            }
        }
    }

    /** Whether it cannot bear that anybody sleeps: it wakes them, and goes for their bodies. */
    protected boolean wakes() {
        return true;
    }

    /** It goes into a wall, or comes out of it: something dark is left on it for a moment. */
    private void shade(boolean in) {
        if (in == this.dataTracker.get(SHADE)) {
            return;
        }
        this.dataTracker.set(SHADE, in);
        ((ServerWorld)this.getWorld()).spawnParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getBodyY(0.5), this.getZ(), 10, 0.35, 0.6, 0.35, 0.01);
        ((ServerWorld)this.getWorld()).spawnParticles(ModParticles.NIGHT_DUST, this.getX(), this.getBodyY(0.5), this.getZ(), 14, 0.4, 0.7, 0.4, 0.02);
        this.playSound(ModSounds.SLEEPLESS_SEEPS, 0.7F, (in ? 0.9F : 1.05F) + this.random.nextFloat() * 0.1F);
    }

    /** Walks to the nail, and takes hold of it. */
    private final class PullGoal extends Goal {
        private int repath;

        PullGoal() {
            this.setControls(EnumSet.of(Control.MOVE, Control.LOOK));
        }

        @Override
        public boolean canStart() {
            return SleeplessEntity.this.nail != null && SleeplessEntity.this.getTarget() == null;
        }

        @Override
        public void start() {
            SleeplessEntity.this.bent = true;
        }

        @Override
        public void stop() {
            SleeplessEntity.this.bent = false;
        }

        @Override
        public void tick() {
            SleeplessEntity self = SleeplessEntity.this;
            if (self.nail == null) {
                return;
            }
            double x = self.nail.getX() + 0.5, y = self.nail.getY(), z = self.nail.getZ() + 0.5;
            // (whoever has it in their hands looks at it; whoever pulls at the thread looks where the thread goes)
            self.getLookControl().lookAt(x, y + (self.hands() == 1 ? 12.0 : 0.6), z, 30.0F, 30.0F);
            double dx = x - self.getX(), dz = z - self.getZ(), far = Math.sqrt(dx * dx + dz * dz);
            boolean there = far < 1.8 && Math.abs(y - self.getY()) < 1.8;
            if (there) {
                self.getNavigation().stop();
                this.repath = 0;
            } else if (this.repath-- <= 0) {
                this.repath = 20;
                net.minecraft.entity.ai.pathing.Path way = self.slides && self.within() ? null : self.getNavigation().findPathTo(self.nail, 1);
                if (self.walks(way, far)) {
                    self.slides(false);
                    self.getNavigation().startMovingAlong(way, 1.0);
                } else {
                    self.getNavigation().stop();
                    self.slides(true);
                }
            }
            if (self.slides) {
                self.slide(new net.minecraft.util.math.Vec3d(x, y, z), 1.5);
            }
        }

        @Override
        public boolean shouldRunEveryTick() {
            return true;
        }
    }

    /** Walks to the nearest sleeping body, or to the place it was sent to, and strikes the body: the blow is what wakes its owner. */
    private final class GoToBodyGoal extends Goal {
        private SleepingBodyEntity body;
        private int repath;

        GoToBodyGoal() {
            this.setControls(EnumSet.of(Control.MOVE, Control.LOOK));
        }

        @Override
        public boolean canStart() {
            if (SleeplessEntity.this.getTarget() != null || SleeplessEntity.this.pulls() || !SleeplessEntity.this.wakes()) {
                return false;
            }
            List<SleepingBodyEntity> near = SleeplessEntity.this.getWorld().getEntitiesByClass(SleepingBodyEntity.class, SleeplessEntity.this.getBoundingBox().expand(24.0), e -> !e.isRemoved() && !com.windykindy49.dreamrift.quiet.Quiet.shunned(e.getServer(), e.getOwner()));
            this.body = near.isEmpty() ? null : near.get(0);
            for (SleepingBodyEntity b : near) {
                if (b.squaredDistanceTo(SleeplessEntity.this) < this.body.squaredDistanceTo(SleeplessEntity.this)) {
                    this.body = b;
                }
            }
            return this.body != null || SleeplessEntity.this.quarry != null;
        }

        @Override
        public boolean shouldContinue() {
            return SleeplessEntity.this.getTarget() == null && (this.body != null && !this.body.isRemoved() || this.body == null && SleeplessEntity.this.quarry != null);
        }

        @Override
        public void tick() {
            SleeplessEntity self = SleeplessEntity.this;
            if (this.body != null) {
                self.getLookControl().lookAt(this.body, 30.0F, 30.0F);
                if (this.repath-- <= 0) {
                    this.repath = 10;
                    self.getNavigation().startMovingTo(this.body, 1.0);
                }
                if (self.squaredDistanceTo(this.body) < 4.0) {
                    self.swingHand(net.minecraft.util.Hand.MAIN_HAND);
                    this.body.damage(self.getDamageSources().mobAttack(self), (float)self.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE));
                    this.body = null;
                    self.quarry = null;
                }
            } else if (self.quarry != null) {
                if (this.repath-- <= 0) {
                    this.repath = 20;
                    self.getNavigation().startMovingTo(self.quarry.getX() + 0.5, self.quarry.getY(), self.quarry.getZ() + 0.5, 1.0);
                }
                if (self.quarry.isWithinDistance(self.getPos(), 3.0)) {
                    self.quarry = null;
                }
            }
        }

        @Override
        public void stop() {
            this.body = null;
        }
    }

    @Override
    public boolean tryAttack(Entity target) {
        boolean hit = super.tryAttack(target);
        if (hit && target instanceof LivingEntity living) {
            Slumber.rouse(living);
        }
        return hit;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (this.quarry != null) {
            nbt.put("Quarry", NbtHelper.fromBlockPos(this.quarry));
        }
        if (this.nail != null) {
            nbt.put("Nail", NbtHelper.fromBlockPos(this.nail));
        }
        nbt.putBoolean("Small", this.small());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("Quarry")) {
            this.quarry = NbtHelper.toBlockPos(nbt.getCompound("Quarry"));
        }
        this.nail = nbt.contains("Nail") ? NbtHelper.toBlockPos(nbt.getCompound("Nail")) : null;
        this.dataTracker.set(SMALL, nbt.getBoolean("Small"));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.SLEEPLESS_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.SLEEPLESS_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SLEEPLESS_DEATH;
    }

    @Override
    protected void playStepSound(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        this.playSound(ModSounds.SLEEPLESS_STEP, 0.2F, 0.95F + this.random.nextFloat() * 0.1F);
    }
}
