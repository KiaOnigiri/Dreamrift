package com.windykindy49.dreamrift.guard.strange;

import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Through;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** The shadow of an arrow. It flies straight, and there is nothing of it when it has hit. */
public class ShadowShotEntity extends ProjectileEntity {
    private static final double FLIES = 1.9;
    private static final int LIVES = 30;
    private float hurts;
    private int at = -1;
    private boolean inWall;

    public ShadowShotEntity(EntityType<? extends ShadowShotEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    ShadowShotEntity(ServerWorld world, Vec3d from, LivingEntity at, float hurts) {
        this(StrangeGuards.SHADOW_SHOT, world);
        this.hurts = hurts;
        this.at = at.getId();
        this.setPosition(from);
        // a little before them, if they walk
        Vec3d to = at.getPos().add(0.0, at.getHeight() * 0.6, 0.0), walks = new Vec3d(at.getX() - at.prevX, 0.0, at.getZ() - at.prevZ);
        to = to.add(walks.multiply(Math.min(6.0, to.distanceTo(from) / FLIES)));
        this.setVelocity(to.subtract(from).normalize().multiply(FLIES));
        this.turns();
        this.prevYaw = this.getYaw();
        this.prevPitch = this.getPitch();
    }

    private void turns() {
        Vec3d v = this.getVelocity();
        this.setYaw((float)Math.toDegrees(Math.atan2(v.x, v.z)));
        this.setPitch((float)Math.toDegrees(Math.atan2(v.y, Math.hypot(v.x, v.z))));
    }

    @Override
    protected void initDataTracker() {
    }

    @Override
    public void tick() {
        super.tick();
        Vec3d v = this.getVelocity();
        if (this.getWorld() instanceof ServerWorld w) {
            HitResult hit;
            if (Through.walls(w)) {
                Vec3d to = this.getPos().add(v);
                boolean now = Through.within(w, to);
                if (now != this.inWall) {
                    Through.ripple(w, to);
                    this.inWall = now;
                }
                hit = ProjectileUtil.getEntityCollision(w, this, this.getPos(), to, this.getBoundingBox().stretch(v).expand(1.0), this::canHit);
            } else {
                hit = ProjectileUtil.getCollision(this, this::canHit);
            }
            if (hit != null && hit.getType() != HitResult.Type.MISS || this.age > LIVES) {
                if (hit instanceof EntityHitResult e && e.getEntity() instanceof LivingEntity l && !Foes.hushed(w, this.getPos())) {
                    l.damage(StrangeGuards.byShadow(w), this.hurts);
                }
                w.playSound(null, this.getX(), this.getY(), this.getZ(), StrangeGuards.SHADOW_STRIKES, SoundCategory.NEUTRAL, 0.5F, 1.4F);
                this.discard();
                return;
            }
        }
        this.setPosition(this.getPos().add(v));
        this.turns();
    }

    @Override
    protected boolean canHit(Entity e) {
        return super.canHit(e) && (e.getId() == this.at || e instanceof Monster);
    }

    @Override
    public boolean shouldRender(double distance) {
        return distance < 4096.0;
    }

    @Override
    public boolean shouldSave() {
        return false;
    }
}
