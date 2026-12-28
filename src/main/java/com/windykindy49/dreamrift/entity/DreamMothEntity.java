package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.guard.kept.FlowerItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.AmbientEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

/** A moth of dreams. Comes out at night to flowers and lights, is shy of anyone running, and is gone by morning. Its pollen is dreams in the waking world. */
public class DreamMothEntity extends AmbientEntity {
    private BlockPos target;
    private BlockPos lure;
    /** Whether what draws it is a seed; and whether somebody else has told it of what draws it. */
    private boolean seed, called;
    private int lureCheck;
    private int leaving;

    public DreamMothEntity(EntityType<? extends DreamMothEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 4.0);
    }

    /** Something draws it that it has not found by itself, till it is told otherwise (null). To that it finds its way through walls and roofs, as everybody does who comes for the like; at a lit window it stays outside. */
    public void lured(BlockPos to) {
        this.lure = to;
        this.seed = false;
        this.lureCheck = to == null ? 0 : 200;
        this.called = to != null;
        if (this.called) {
            // (and it is through a wall only when all of it is)
            this.noClip = this.getWorld().raycast(new RaycastContext(this.getPos().add(0.0, 0.1, 0.0), Vec3d.ofCenter(to), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, this)).getType() != HitResult.Type.MISS
                || this.noClip && !this.getWorld().isSpaceEmpty(this);
        }
    }

    public static boolean isLure(World world, BlockPos pos) {
        BlockState st = world.getBlockState(pos);
        return st.isIn(BlockTags.FLOWERS) || st.getLuminance() >= 10;
    }

    @Override
    public void tick() {
        super.tick();
        this.setVelocity(this.getVelocity().multiply(1.0, 0.6, 1.0));
        if (this.getWorld().isClient() && this.random.nextInt(4) == 0) {
            this.getWorld().addParticle(ModParticles.DREAM_DUST, this.getX(), this.getY() + 0.15, this.getZ(), 0.0, -0.01, 0.0);
        }
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        World world = this.getWorld();
        if (this.noClip && !this.called && world.isSpaceEmpty(this)) {
            this.noClip = false;
        }
        if (world.isDay() && !this.isPersistent()) {
            // morning: up and away
            this.leaving++;
            this.setVelocity(this.getVelocity().add(0.0, 0.08, 0.0));
            if (this.leaving > 80) {
                this.discard();
            }
            return;
        }
        PlayerEntity scare = world.getClosestPlayer(this.getX(), this.getY(), this.getZ(), 6.0, p -> p instanceof PlayerEntity pl && pl.isSprinting() && !pl.isSpectator());
        if (scare != null) {
            Vec3d away = this.getPos().subtract(scare.getPos()).normalize().multiply(8.0);
            this.target = BlockPos.ofFloored(this.getX() + away.x, this.getY() + 2.0 + this.random.nextInt(3), this.getZ() + away.z);
        } else {
            if (this.lureCheck-- <= 0) {
                this.lureCheck = 60;
                this.lure = null;
                this.called = false;
                BlockPos here = this.getBlockPos();
                // (under a full moon there may be something better than a flower: a tuft of grass with a seed in it)
                boolean moonlit = FlowerItems.moonlit(world);
                this.seed = false;
                for (BlockPos p : BlockPos.iterateOutwards(here, 7, 4, 7)) {
                    if (moonlit && FlowerItems.hides((ServerWorld)world, p, world.getBlockState(p))) {
                        this.lure = p.toImmutable();
                        this.seed = true;
                        break;
                    }
                    if (this.lure == null && isLure(world, p)) {
                        this.lure = p.toImmutable();
                        if (!moonlit) {
                            break;
                        }
                    }
                }
            }
            if (this.seed && this.lure != null && this.age % 12 == 0 && this.lure.isWithinDistance(this.getPos(), 5.0)) {
                ((ServerWorld)world).spawnParticles(ModParticles.DREAM_DUST, this.lure.getX() + 0.5, this.lure.getY() + 0.4, this.lure.getZ() + 0.5, 1, 0.2, 0.2, 0.2, 0.0);
            }
            if (this.target == null || this.random.nextInt(40) == 0 || this.target.isWithinDistance(this.getPos(), 1.5) || !world.isAir(this.target)) {
                BlockPos around = this.lure != null ? this.lure.up() : this.getBlockPos();
                int spread = this.lure != null ? 3 : 6;
                this.target = around.add(this.random.nextInt(spread * 2 + 1) - spread, this.random.nextInt(3), this.random.nextInt(spread * 2 + 1) - spread);
                int ground = world.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, this.target.getX(), this.target.getZ());
                if (this.target.getY() > ground + 6) {
                    this.target = new BlockPos(this.target.getX(), ground + 2 + this.random.nextInt(3), this.target.getZ());
                }
            }
        }
        double dx = this.target.getX() + 0.5 - this.getX();
        double dy = this.target.getY() + 0.1 - this.getY();
        double dz = this.target.getZ() + 0.5 - this.getZ();
        double speed = scare != null ? 0.55 : 0.32;
        Vec3d v = this.getVelocity();
        Vec3d want = v.add((Math.signum(dx) * speed - v.x) * 0.1, (Math.signum(dy) * 0.6 - v.y) * 0.1, (Math.signum(dz) * speed - v.z) * 0.1);
        this.setVelocity(want);
        float yaw = (float)(MathHelper.atan2(want.z, want.x) * 180.0F / (float)Math.PI) - 90.0F;
        this.forwardSpeed = 0.5F;
        this.setYaw(this.getYaw() + MathHelper.wrapDegrees(yaw - this.getYaw()));
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void fall(double heightDifference, boolean onGround, BlockState state, BlockPos landedPosition) {
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushAway(net.minecraft.entity.Entity entity) {
    }

    @Override
    protected void tickCramming() {
    }

    @Override
    public boolean canAvoidTraps() {
        return true;
    }

    @Override
    protected float getSoundVolume() {
        return 0.25F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.random.nextInt(3) == 0 ? ModSounds.MOTH_FLUTTER : null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.MOTH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.MOTH_DEATH;
    }
}
