package com.windykindy49.dreamrift.guard.night;

import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Through;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** A seed of light. It bends its way a little after the one it was meant for, goes by everybody else as if they were not there, and leaves whoever it hits shining for a moment. */
public class MoonSeedEntity extends ProjectileEntity {
    /** How fast it flies, in blocks a tick, and for how long at the most. */
    private static final double FLIES = 1.1;
    private static final int LIVES = 60;
    private static final TrackedData<Integer> AT = DataTracker.registerData(MoonSeedEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private UUID keeper;
    /** How many more it goes through; and how many times as hard it strikes: what a flower has learnt by standing guard in the quiet hour, its seeds know as well. */
    private int through;
    private float harder = 1.0F;
    private Entity passed;
    private boolean inWall;

    public MoonSeedEntity(EntityType<? extends MoonSeedEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    MoonSeedEntity(ServerWorld world, Vec3d from, Vec3d way, LivingEntity at, BlockPos flower, UUID keeper) {
        this(NightGuards.MOON_SEED, world);
        this.setPosition(from.x, from.y - 0.125, from.z);
        this.setVelocity(way.normalize().multiply(FLIES));
        this.keeper = keeper;
        this.through = com.windykindy49.dreamrift.quiet.Stripes.knows(world, flower) ? 1 : 0;
        this.harder = (float)com.windykindy49.dreamrift.quiet.Stripes.grim(world, flower);
        this.dataTracker.set(AT, at.getId());
        this.turnTo(this.getVelocity());
        this.prevYaw = this.getYaw();
        this.prevPitch = this.getPitch();
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(AT, -1);
    }

    private LivingEntity at() {
        return this.getWorld().getEntityById(this.dataTracker.get(AT)) instanceof LivingEntity e && e.isAlive() ? e : null;
    }

    private void turnTo(Vec3d v) {
        double level = Math.sqrt(v.x * v.x + v.z * v.z);
        this.setYaw((float)Math.toDegrees(Math.atan2(v.x, v.z)));
        this.setPitch((float)Math.toDegrees(Math.atan2(v.y, level)));
    }

    @Override
    public void tick() {
        super.tick();
        LivingEntity at = this.at();
        Vec3d v = this.getVelocity();
        if (at != null) {
            Vec3d to = MoonflowerEntity.middle(at).subtract(this.getPos().add(0.0, 0.125, 0.0));
            if (to.lengthSquared() > 1.0E-4) {
                v = v.multiply(0.72).add(to.normalize().multiply(FLIES * 0.28)).normalize().multiply(FLIES);
                this.setVelocity(v);
            }
        }
        if (!this.getWorld().isClient()) {
            HitResult hit = Through.walls(this.getWorld()) ? this.through() : ProjectileUtil.getCollision(this, this::canHit);
            if (hit != null && hit.getType() != HitResult.Type.MISS) {
                this.onCollision(hit);
                if (this.isRemoved()) {
                    return;
                }
            }
            if (this.age > LIVES) {
                this.burst(this.getPos());
                return;
            }
        } else {
            for (int i = 0; i < 2; i++) {
                double k = i * 0.5;
                this.getWorld().addParticle(NightGuards.MOTE, this.getX() - v.x * k, this.getY() + 0.125 - v.y * k, this.getZ() - v.z * k, 0.0, 0.0, 0.0);
            }
        }
        this.setPosition(this.getPos().add(v));
        this.turnTo(v);
    }

    /** Where walls are nothing to it: only whoever is in its way, and a ripple where it goes into something and where it comes out. */
    private HitResult through() {
        Vec3d from = this.getPos(), to = from.add(this.getVelocity());
        if (this.getWorld() instanceof ServerWorld w) {
            boolean now = Through.within(w, to);
            if (now != this.inWall) {
                Through.ripple(w, to);
                this.inWall = now;
            }
        }
        return ProjectileUtil.getEntityCollision(this.getWorld(), this, from, to, this.getBoundingBox().stretch(this.getVelocity()).expand(1.0), this::canHit);
    }

    /** Whoever it was meant for; and any monster that gets in its way. */
    @Override
    protected boolean canHit(Entity e) {
        return super.canHit(e) && e != this.passed && (e.getId() == this.dataTracker.get(AT) || e instanceof Monster);
    }

    @Override
    protected void onEntityHit(EntityHitResult hit) {
        super.onEntityHit(hit);
        if (hit.getEntity() instanceof LivingEntity e && this.getWorld() instanceof ServerWorld w) {
            Vec3d v = this.getVelocity();
            if (Foes.hushed(w, this.getPos())) {
                // (it was on its way when he came: it is only light now)
                this.burst(hit.getPos());
                return;
            }
            if (e.damage(NightGuards.bySeed(w), MoonflowerEntity.HURTS * this.harder)) {
                e.takeKnockback(0.12, -v.x, -v.z);
                if (MoonflowerEntity.GLOWS > 0) {
                    e.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, MoonflowerEntity.GLOWS, 0, false, false, false));
                }
                if (e instanceof Monster) {
                    MoonflowerEntity.struck(w, this.keeper);
                }
            }
            if (this.through > 0) {
                this.through--;
                LivingEntity next = Foes.first(w, e.getPos().add(0.0, e.getHeight() * 0.5, 0.0), 6.0, x -> x != e && Foes.monster(x));
                if (next != null) {
                    // through this one, and on to the next
                    this.passed = e;
                    this.dataTracker.set(AT, next.getId());
                    this.setVelocity(MoonflowerEntity.middle(next).subtract(this.getPos()).normalize().multiply(FLIES));
                    w.spawnParticles(NightGuards.MOTE, hit.getPos().x, hit.getPos().y, hit.getPos().z, 6, 0.08, 0.08, 0.08, 0.05);
                    return;
                }
            }
            this.burst(hit.getPos());
        }
    }

    @Override
    protected void onBlockHit(BlockHitResult hit) {
        super.onBlockHit(hit);
        this.burst(hit.getPos());
    }

    private void burst(Vec3d at) {
        if (this.getWorld() instanceof ServerWorld w) {
            w.spawnParticles(NightGuards.MOTE, at.x, at.y + 0.1, at.z, 12, 0.08, 0.08, 0.08, 0.06);
            w.playSound(null, at.x, at.y, at.z, NightGuards.SEED_HITS, SoundCategory.BLOCKS, 0.8F, 0.94F + w.random.nextFloat() * 0.12F);
            this.discard();
        }
    }

    @Override
    public boolean shouldRender(double distance) {
        return distance < 4096.0;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.keeper = nbt.containsUuid("Keeper") ? nbt.getUuid("Keeper") : null;
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (this.keeper != null) {
            nbt.putUuid("Keeper", this.keeper);
        }
    }
}
