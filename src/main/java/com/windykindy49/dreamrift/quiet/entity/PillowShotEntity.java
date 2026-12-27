package com.windykindy49.dreamrift.quiet.entity;

import com.windykindy49.dreamrift.quiet.PillowItem;
import com.windykindy49.dreamrift.quiet.QuietThings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

/**
 * A pillow in the air. One that somebody has thrown by hand flies till it hits something, and comes back to them, as things do in dreams. One out of a thrower bursts where it falls, and whoever stands there
 * stands in a cloud of down.
 */
public class PillowShotEntity extends Entity {
    /** Where the down of a burst one reaches, what harm it does there, and how far it throws. */
    public static double BURSTS = 2.7, BLOWS = 4.0, THROWS = 1.0;
    private static final TrackedData<Boolean> HOME = DataTracker.registerData(PillowShotEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> HELD = DataTracker.registerData(PillowShotEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private ServerPlayerEntity by;
    private ItemStack pillow = ItemStack.EMPTY;
    private CockerelEntity in;
    private boolean bursts;
    private int left = 46;
    /** One out of a thrower, on an island: nothing stops it, and it bursts where it has been thrown to. */
    private int flies = -1;

    public PillowShotEntity(EntityType<? extends PillowShotEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(HOME, false);
        this.dataTracker.startTracking(HELD, false);
    }

    /** Somebody throws the pillow they have in their hand. */
    public static void thrown(ServerPlayerEntity by, ItemStack pillow) {
        PillowShotEntity e = new PillowShotEntity(QuietThings.SHOT, by.getWorld());
        e.by = by;
        e.pillow = pillow.copy();
        // (the way they look now: their head as the world has it is a tick behind)
        Vec3d look = Vec3d.fromPolar(by.getPitch(), by.getYaw()), at = by.getEyePos().add(look.multiply(0.5)).add(0.0, -0.18, 0.0);
        e.refreshPositionAndAngles(at.x, at.y, at.z, by.getYaw(), by.getPitch());
        e.setVelocity(look.multiply(1.25).add(0.0, 0.10, 0.0));
        by.getWorld().spawnEntity(e);
    }

    /** One of them out of a thrower: it falls just there. */
    public static PillowShotEntity shot(ServerWorld world, Vec3d from, Vec3d to) {
        PillowShotEntity e = new PillowShotEntity(QuietThings.SHOT, world);
        e.bursts = true;
        Vec3d off = to.subtract(from);
        double flat = Math.sqrt(off.x * off.x + off.z * off.z), t = MathHelper.clamp(flat / 0.95, 7.0, 26.0);
        e.left = (int)t + 30;
        e.flies = com.windykindy49.dreamrift.quiet.QuietWorld.is(world) ? (int)Math.ceil(t) : -1;
        e.refreshPositionAndAngles(from.x, from.y, from.z, (float)(MathHelper.atan2(off.z, off.x) * 57.2957795) - 90.0F, 0.0F);
        // (with so much weight as it has, this is how it has to be thrown to come down there)
        e.setVelocity(off.x / t, off.y / t + 0.5 * WEIGHT * t, off.z / t);
        world.spawnEntity(e);
        return e;
    }

    private static final double WEIGHT = 0.032;
    /** How many times as hard as others it strikes. */
    private float harder = 1.0F;

    public PillowShotEntity harder(double much) {
        this.harder = (float)much;
        return this;
    }

    /** Whether it is on its way back. */
    public boolean home() {
        return this.dataTracker.get(HOME);
    }

    /** Whether it sticks somewhere: then it is to be seen there, and not here. */
    public boolean held() {
        return this.dataTracker.get(HELD);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.getWorld() instanceof ServerWorld world)) {
            return;
        }
        if (this.in != null) {
            if (this.in.isRemoved() || !this.in.stuffed()) {
                this.in = null;
                this.dataTracker.set(HELD, false);
                this.turns();
            } else {
                Vec3d at = this.in.beak();
                this.setPosition(at.x, at.y, at.z);
            }
            return;
        }
        if (this.home()) {
            this.comesHome();
            return;
        }
        if (--this.left <= 0) {
            this.lands(world, null);
            return;
        }
        Vec3d v = this.getVelocity(), from = this.getPos(), to = from.add(v);
        boolean through = this.flies >= 0;
        if (through) {
            com.windykindy49.dreamrift.quiet.Ripple.along(world, this, from, to);
        }
        HitResult hit = world.raycast(new RaycastContext(from, to, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, this));
        if (!through && hit.getType() != HitResult.Type.MISS) {
            to = hit.getPos();
        }
        EntityHitResult who = ProjectileUtil.getEntityCollision(world, this, from, to, this.getBoundingBox().stretch(v).expand(0.8), this::hits, 0.35F);
        if (who != null) {
            // (where it touches them, and not where they stand)
            this.setPosition(who.getEntity().getBoundingBox().expand(0.35).raycast(from, to).orElse(from));
            this.strikes(world, who.getEntity(), v);
            return;
        }
        this.setPosition(to);
        if (through ? --this.flies < 0 : hit.getType() != HitResult.Type.MISS) {
            this.lands(world, null);
            return;
        }
        this.setVelocity(v.multiply(0.985).add(0.0, -WEIGHT, 0.0));
    }

    private boolean hits(Entity e) {
        return e.isAlive() && e.canHit() && !e.isSpectator() && e != this.by && !(e instanceof net.minecraft.entity.player.PlayerEntity) && !(e instanceof WardEntity) && !(e instanceof SeatEntity)
            && !(this.bursts && e instanceof LivingEntity l && com.windykindy49.dreamrift.quiet.Guards.is(l));
    }

    private void strikes(ServerWorld world, Entity whom, Vec3d way) {
        if (this.bursts) {
            this.lands(world, whom);
            return;
        }
        if (whom instanceof CockerelEntity cock && this.by != null && cock.stuff(this.by, this.getPos())) {
            this.in = cock;
            this.dataTracker.set(HELD, true);
            this.setVelocity(Vec3d.ZERO);
            return;
        }
        PillowItem.lands(world, this, this.by, whom, way, 1.0F);
        this.turns();
    }

    private void lands(ServerWorld world, Entity on) {
        if (!this.bursts) {
            world.playSound(null, this.getX(), this.getY(), this.getZ(), QuietThings.PUFF, SoundCategory.PLAYERS, 0.35F, 1.1F);
            this.turns();
            return;
        }
        // it bursts, and all that is in it comes out
        world.playSound(null, this.getX(), this.getY(), this.getZ(), QuietThings.BURSTS, SoundCategory.NEUTRAL, 0.9F, 0.95F + world.random.nextFloat() * 0.1F);
        world.spawnParticles(QuietThings.FEATHER, this.getX(), this.getY() + 0.2, this.getZ(), 26, 0.35, 0.25, 0.35, 0.10);
        for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, this.getBoundingBox().expand(BURSTS), this::hits)) {
            Vec3d off = e.getPos().subtract(this.getPos());
            double near = 1.0 - Math.min(1.0, off.length() / (BURSTS + 0.8));
            if (near > 0.0 && com.windykindy49.dreamrift.guard.Foes.monster(e)) {
                PillowItem.lands(world, this, null, e, off.lengthSquared() < 0.01 ? this.getVelocity() : off, (float)(0.45 + 0.55 * near) * (float)(BLOWS / PillowItem.HARM) * this.harder);
                // (down in its wings: whatever flies comes down with it)
                if (e instanceof MosquitoEntity m) {
                    m.addVelocity(0.0, -0.5, 0.0);
                    com.windykindy49.dreamrift.guard.Mind.of(m).hold(50);
                }
            }
        }
        this.discard();
    }

    private void turns() {
        if (this.bursts || this.by == null) {
            this.discard();
            return;
        }
        this.dataTracker.set(HOME, true);
        this.left = 60;
        this.setVelocity(Vec3d.ZERO);
    }

    private void comesHome() {
        if (this.by.isDisconnected() || this.by.getWorld() != this.getWorld() || !this.by.isAlive()) {
            this.discard();
            return;
        }
        Vec3d off = this.by.getEyePos().add(0.0, -0.55, 0.0).subtract(this.getPos());
        double far = off.length();
        if (far < 1.3 || --this.left <= 0) {
            // caught
            if (this.by.getMainHandStack().isEmpty()) {
                this.by.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, this.pillow);
            } else {
                this.by.getInventory().insertStack(this.pillow);
            }
            this.getWorld().playSound(null, this.by.getX(), this.by.getBodyY(0.6), this.by.getZ(), QuietThings.CATCHES, SoundCategory.PLAYERS, 0.4F, 0.95F + this.random.nextFloat() * 0.1F);
            this.discard();
            return;
        }
        double pace = Math.min(far, 0.55 + 0.05 * (60 - this.left));
        this.setPosition(this.getPos().add(off.multiply(pace / far)).add(0.0, far > 4.0 ? 0.05 : 0.0, 0.0));
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }
}
