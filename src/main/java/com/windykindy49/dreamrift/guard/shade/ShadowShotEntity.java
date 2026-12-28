package com.windykindy49.dreamrift.guard.shade;

import com.windykindy49.dreamrift.guard.Comer;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Through;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.projectile.ProjectileEntity;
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

    public ShadowShotEntity(EntityType<? extends ShadowShotEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    ShadowShotEntity(ServerWorld world, Vec3d from, LivingEntity at, float hurts) {
        this(ShadeGuards.SHADOW_SHOT, world);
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
        // (nobody hears the shadow of an arrow fly)
        this.baseTick();
        Vec3d v = this.getVelocity();
        if (this.getWorld() instanceof ServerWorld w) {
            HitResult hit = Through.strikes(this, this::canHit);
            if (hit != null && hit.getType() != HitResult.Type.MISS || this.age > LIVES) {
                if (hit instanceof EntityHitResult e && e.getEntity() instanceof LivingEntity l && !Foes.hushed(w, this.getPos())) {
                    Through.softly(l, ShadeGuards.byShadow(w), this.hurts);
                }
                w.playSound(null, this.getX(), this.getY(), this.getZ(), ShadeGuards.SHADOW_STRIKES, SoundCategory.NEUTRAL, 0.5F, 1.4F);
                this.discard();
                return;
            }
        }
        this.setPosition(this.getPos().add(v));
        this.turns();
    }

    /** Whoever it was meant for, and any enemy that gets in its way; but it goes past whoever is none, for they sleep, or listen to a story, or are somebody's. */
    @Override
    protected boolean canHit(Entity e) {
        return super.canHit(e) && e instanceof LivingEntity l && (l instanceof Monster ? Foes.monster(l, Comer.Blow.IRON) : l.getId() == this.at);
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
