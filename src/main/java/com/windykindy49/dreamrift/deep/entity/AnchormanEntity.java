package com.windykindy49.dreamrift.deep.entity;

import com.windykindy49.dreamrift.deep.Anchorage;
import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepDeeds;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Diver;
import com.windykindy49.dreamrift.deep.Memory;
import com.windykindy49.dreamrift.deep.Ocean;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The Anchorman: a crab that has pulled somebody's anchor out of the ground and carries it about on its back. It throws a hook on a chain, winds in whoever hangs on it, and pinches a piece of
 * memory out of them; whoever comes close by themselves has the anchor brought down on them. Its shell turns nearly everything aside. But the anchor hangs by the same chain as the hook: break that,
 * or strike while the anchor is lifted, and it falls on the crab, whose shell springs open.
 */
public class AnchormanEntity extends Drifter {
    /** How far it throws, how long it holds on (ticks), how long it lies under its anchor. */
    public static int REACHES = 26, HOLDS_FOR = 300, LIES_FOR = 160;
    /** What its claws, its anchor, and the anchor on itself take in health; how much memory a pinch takes, in hundredths; what is left of a blow on its shell, in hundredths. */
    public static float PINCHES = 5.0F, CRUSHES = 9.0F, FALLS_FOR = 8.0F;
    public static int TAKES = 8, SHELL_LEAVES = 25;
    /** Ticks it needs to lift the anchor. */
    public static final int LIFTS = 24, AIMS = 16;
    public static final int WALKS = 0, THROWS = 1, HAULS = 2, SMASHES = 3, LIES = 4;
    private static final TrackedData<Integer> MODE = DataTracker.registerData(AnchormanEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private int ticks, calm = 40, tired;
    private Vec3d to;
    private HookEntity hook;
    // for the picture: how long it has done what it does, how far its legs have gone
    public int modeAge;
    public float walked, prevWalked, pinch, prevPinch;

    public AnchormanEntity(EntityType<? extends AnchormanEntity> type, World world) {
        super(type, world);
        this.glides = 0.62;
        this.setStepHeight(1.1F);
        this.experiencePoints = 20;
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 60.0).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0).add(EntityAttributes.GENERIC_ARMOR, 4.0).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(MODE, WALKS);
    }

    public int mode() {
        return this.dataTracker.get(MODE);
    }

    private void mode(int mode) {
        this.dataTracker.set(MODE, mode);
        this.ticks = 0;
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (MODE.equals(data)) {
            this.modeAge = 0;
        }
    }

    /** Where the chain leaves its claw. */
    public Vec3d claw(float delta) {
        float yaw = MathHelper.lerpAngleDegrees(delta, this.prevBodyYaw, this.bodyYaw) * 0.017453292F;
        double side = -1.05, ahead = 1.15;
        return this.getLerpedPos(delta).add(-MathHelper.sin(yaw) * ahead - MathHelper.cos(yaw) * side, 0.95, MathHelper.cos(yaw) * ahead - MathHelper.sin(yaw) * side);
    }

    // ---- what it does
    @Override
    public void tick() {
        super.tick();
        this.modeAge++;
        if (this.getWorld().isClient()) {
            this.prevWalked = this.walked;
            this.walked += (float)Math.sqrt(MathHelper.square(this.getX() - this.prevX) + MathHelper.square(this.getZ() - this.prevZ));
            this.prevPinch = this.pinch;
            this.pinch = Math.max(0.0F, this.pinch - 0.12F);
        }
    }

    @Override
    public void handleStatus(byte status) {
        if (status == 61) {
            this.pinch = this.prevPinch = 1.0F;
        } else {
            super.handleStatus(status);
        }
    }

    @Override
    protected void mobTick() {
        ServerWorld world = (ServerWorld)this.getWorld();
        this.ticks++;
        this.addVelocity(0.0, this.isOnGround() ? -0.02 : -0.06, 0.0);
        if (this.calm > 0) {
            this.calm--;
        }
        if (this.tired > 0) {
            this.tired--;
        }
        if (Deep.is(world) && Deep.layer(this.getY()) != Anchorage.LAYER && this.age > 40) {
            this.discard();                                                  // it has walked off the edge
            return;
        }
        LivingEntity prey = this.prey(world);
        switch (this.mode()) {
            case THROWS -> this.throwing(world, prey);
            case HAULS -> this.hauling(world);
            case SMASHES -> this.smashing(world, prey);
            case LIES -> {
                if (this.ticks >= LIES_FOR) {
                    this.playSound(DeepSounds.ANCHORMAN_HEAVE, 1.2F, 1.0F);
                    this.mode(WALKS);
                    this.calm = 30;
                }
            }
            default -> this.walking(world, prey);
        }
        if (this.mode() != LIES && this.age % 130 == this.getId() % 130) {
            this.playSound(DeepSounds.ANCHORMAN_AMBIENT, 0.9F, 0.94F + this.random.nextFloat() * 0.12F);
        }
    }

    private LivingEntity prey(ServerWorld world) {
        PlayerEntity best = null;
        double near = (REACHES + 6.0) * (REACHES + 6.0);
        for (PlayerEntity p : world.getPlayers()) {
            double d = p.squaredDistanceTo(this);
            if (d < near && HookEntity.fair(p)) {
                near = d;
                best = p;
            }
        }
        return best;
    }

    private void walking(ServerWorld world, LivingEntity prey) {
        if (prey != null) {
            double d = this.distanceTo(prey);
            boolean sees = this.canSee(prey);
            if (sees && this.tired == 0 && d < 4.4 && Math.abs(prey.getY() - this.getY()) < 3.2) {
                this.mode(SMASHES);
                this.playSound(DeepSounds.ANCHORMAN_HEAVE, 1.3F, 0.9F);
                return;
            }
            if (sees && this.calm == 0 && d > 4.0 && d < REACHES) {
                this.mode(THROWS);
                this.playSound(DeepSounds.ANCHORMAN_AIM, 1.3F, 1.0F);
                return;
            }
            if (this.to == null || this.age % 30 == 0) {
                // it goes round whoever it has its eyes on, sideways, and a little nearer each time
                Vec3d away = this.getPos().subtract(prey.getPos()).multiply(1.0, 0.0, 1.0).normalize();
                double turn = (this.getId() & 1) == 0 ? 0.7 : -0.7, want = MathHelper.clamp(d - 3.0, 9.0, 16.0);
                this.to = prey.getPos().add(away.rotateY((float)turn).multiply(want));
            }
            this.turn(prey.getPos().subtract(this.getPos()), 6.0F);
        } else if (this.to == null || this.random.nextInt(160) == 0 || this.squaredDistanceTo(this.to.x, this.getY(), this.to.z) < 4.0) {
            this.to = this.random.nextInt(3) == 0 ? this.getPos() : this.wander(16.0, 1.0);
        }
        this.go(this.to, prey == null ? 0.030 : 0.052, prey == null);
    }

    /** It walks as crabs do: with its side first. */
    private void go(Vec3d to, double hard, boolean turns) {
        Vec3d way = new Vec3d(to.x - this.getX(), 0.0, to.z - this.getZ());
        double far = way.length();
        if (far < 0.8) {
            return;
        }
        way = way.multiply(1.0 / far);
        if (turns) {
            this.turn(way.rotateY((float)Math.PI / 2.0F), 4.0F);
        }
        this.addVelocity(way.x * hard, 0.0, way.z * hard);
        if (this.horizontalCollision && this.isOnGround()) {
            this.addVelocity(0.0, 0.34, 0.0);
        }
        if (this.isOnGround() && this.age % 7 == 0) {
            this.playSound(DeepSounds.ANCHORMAN_STEP, 0.6F, 0.9F + this.random.nextFloat() * 0.2F);
        }
    }

    private void turn(Vec3d way, float most) {
        float yaw = (float)(MathHelper.atan2(way.z, way.x) * 180.0 / Math.PI) - 90.0F;
        this.setYaw(this.getYaw() + MathHelper.clamp(MathHelper.wrapDegrees(yaw - this.getYaw()), -most, most));
        this.bodyYaw = this.headYaw = this.getYaw();
    }

    private void throwing(ServerWorld world, LivingEntity prey) {
        if (prey != null) {
            this.turn(prey.getPos().subtract(this.getPos()), 14.0F);
        }
        if (this.ticks < AIMS) {
            return;
        }
        if (this.ticks == AIMS) {
            if (prey == null) {
                this.mode(WALKS);
                return;
            }
            Vec3d from = this.claw(1.0F), at = prey.getPos().add(0.0, prey.getHeight() * 0.55, 0.0), v = prey instanceof ServerPlayerEntity p ? new Vec3d(p.getX() - p.prevX, p.getY() - p.prevY, p.getZ() - p.prevZ) : prey.getVelocity();
            // half of the way it would have to lead them: whoever keeps turning gets away
            at = at.add(v.multiply(from.distanceTo(at) / 1.25 * 0.5));
            this.hook = DeepThings.HOOK.create(world);
            this.hook.fling(this, from, at.subtract(from));
            world.spawnEntity(this.hook);
            this.playSound(DeepSounds.HOOK_THROW, 1.4F, 1.0F);
        } else if (this.hook == null || this.hook.isRemoved()) {
            this.calm = 70 + this.random.nextInt(50);
            this.mode(WALKS);
        }
    }

    /** The hook has somebody. */
    void caught() {
        this.mode(HAULS);
    }

    private void hauling(ServerWorld world) {
        Entity who = this.hook == null || this.hook.isRemoved() ? null : this.hook.caught();
        if (who == null) {
            this.calm = 90 + this.random.nextInt(50);
            this.mode(WALKS);
            return;
        }
        this.turn(who.getPos().subtract(this.getPos()), 10.0F);
        if (this.squaredDistanceTo(who) < 3.9 * 3.9 && this.ticks % 26 == 0) {
            world.sendEntityStatus(this, (byte)61);
            this.playSound(DeepSounds.ANCHORMAN_PINCH, 1.2F, 0.95F + this.random.nextFloat() * 0.1F);
            HookEntity.bites(this, who);
        }
    }

    private void smashing(ServerWorld world, LivingEntity prey) {
        if (prey != null && this.ticks < LIFTS - 5) {
            this.turn(prey.getPos().subtract(this.getPos()), 9.0F);
        }
        if (this.ticks == LIFTS) {
            float yaw = this.getYaw() * 0.017453292F;
            Vec3d at = this.getPos().add(-MathHelper.sin(yaw) * 2.4, 0.4, MathHelper.cos(yaw) * 2.4);
            this.playSound(DeepSounds.ANCHOR_FALL, 1.8F, 1.0F);
            BlockState ground = world.getBlockState(BlockPos.ofFloored(at.x, this.getY() - 0.5, at.z));
            world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, ground.isAir() ? DeepThings.SILVER_SILT.getDefaultState() : ground), at.x, at.y, at.z, 60, 1.3, 0.3, 1.3, 0.15);
            for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, new net.minecraft.util.math.Box(at, at).expand(2.3, 1.9, 2.3), e -> e != this && e.isAlive() && !(e instanceof AnchormanEntity))) {
                if (e.damage(this.getDamageSources().mobAttack(this), CRUSHES)) {
                    Vec3d off = e.getPos().subtract(this.getPos()).multiply(1.0, 0.0, 1.0).normalize();
                    e.takeKnockback(0.9, -off.x, -off.z);
                    if (e instanceof ServerPlayerEntity p) {
                        Memory.take(p, TAKES / 2);
                    }
                }
            }
        } else if (this.ticks > LIFTS + 20) {
            this.tired = 70;
            this.calm = Math.max(this.calm, 40);
            this.mode(WALKS);
        }
    }

    /** The chain has given, or the anchor has been knocked out of its hold: it comes down on the one who carries it. */
    public void struck(Entity by) {
        if (this.mode() == LIES || !this.isAlive()) {
            return;
        }
        if (this.hook != null && !this.hook.isRemoved()) {
            this.hook.comeBack();
        }
        this.hook = null;
        this.mode(LIES);
        this.setVelocity(Vec3d.ZERO);
        ServerWorld world = (ServerWorld)this.getWorld();
        this.playSound(DeepSounds.ANCHOR_FALL, 2.0F, 0.9F);
        this.playSound(DeepSounds.ANCHORMAN_HURT, 1.2F, 0.8F);
        world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, DeepThings.SILVER_SILT.getDefaultState()), this.getX(), this.getY() + 0.3, this.getZ(), 50, 1.4, 0.3, 1.4, 0.1);
        this.timeUntilRegen = 0;
        super.damage(by instanceof PlayerEntity p ? this.getDamageSources().playerAttack(p) : this.getDamageSources().generic(), FALLS_FOR);
        if (by instanceof ServerPlayerEntity p) {
            DeepDeeds.give(p, "own_anchor");
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (this.getWorld().isClient() || ends(source) || this.mode() == LIES) {
            return super.damage(source, amount);
        }
        if (this.mode() == SMASHES && this.ticks < LIFTS && amount >= 1.0F) {
            // both claws are under the anchor
            this.struck(source.getAttacker());
            return true;
        }
        boolean hurt = super.damage(source, amount * SHELL_LEAVES / 100.0F);
        if (hurt) {
            this.playSound(DeepSounds.ANCHORMAN_SHELL, 1.0F, 0.95F + this.random.nextFloat() * 0.1F);
        }
        return hurt;
    }

    /** Its anchor is let go of for good. The first of them an ocean loses is the ferrywoman's, and it waits where it fell. */
    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (this.getWorld() instanceof ServerWorld world && Deep.is(world)) {
            Ocean ocean = Ocean.at(this.getX());
            if (ocean != null) {
                ocean.crabsRest = world.getTime() + com.windykindy49.dreamrift.deep.DeepLife.CRABS_REST;
            }
            if (ocean != null && ocean.anchor == null && ocean.moored == null) {
                Anchorage.leave(world, ocean, this.getBlockPos());
            }
            if (source.getAttacker() instanceof ServerPlayerEntity p) {
                Diver.log(p, "deep_anchors");
                DeepDeeds.give(p, "anchorman");
            }
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (this.hook != null && !this.hook.isRemoved()) {
            this.hook.discard();
        }
        super.remove(reason);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canTarget(LivingEntity target) {
        return true;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return DeepSounds.ANCHORMAN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return DeepSounds.ANCHORMAN_DEATH;
    }

    @Override
    public SoundCategory getSoundCategory() {
        return SoundCategory.HOSTILE;
    }
}
