package com.windykindy49.dreamrift.guard.watch;

import com.windykindy49.dreamrift.guard.Through;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;

/** An arrow of the hollow guard. It was never in anybody's quiver, so nobody can pick it up; and it goes past everyone it is not meant for, and through every wall where walls are nothing. */
public final class GuardArrow extends ArrowEntity {
    private HollowGuardEntity guard;

    public GuardArrow(EntityType<? extends GuardArrow> type, World world) {
        super(type, world);
        this.pickupType = PickupPermission.DISALLOWED;
    }

    GuardArrow(World world, HollowGuardEntity guard) {
        this(Watch.GUARD_ARROW, world);
        this.setPosition(guard.getX(), guard.getEyeY() - 0.1, guard.getZ());
        this.setOwner(guard);
        this.guard = guard;
    }

    @Override
    protected boolean canHit(Entity e) {
        // (whoever looks on does not know whom it is meant for: to them it flies on till it is gone, and does not bounce off somebody it only passes)
        return super.canHit(e) && (!(e instanceof LivingEntity l) || this.guard != null && this.guard.wants(l));
    }

    @Override
    public void tick() {
        if (Through.walls(this.getWorld())) {
            this.passes();
            return;
        }
        super.tick();
        if (this.inGround && this.age > 200) {
            this.discard();
        }
    }

    /** (An arrow of the game sticks in the first wall it comes to; so this one is led by hand there.) */
    private void passes() {
        this.baseTick();
        Vec3d v = this.getVelocity();
        if (!this.getWorld().isClient()) {
            if (this.age <= 1) {
                // (a string of a bow is heard, and iron on whoever is hit)
                this.emitGameEvent(GameEvent.PROJECTILE_SHOOT, this.getOwner());
            }
            if (Through.strikes(this, this::canHit) instanceof EntityHitResult hit) {
                this.onCollision(hit);
            }
            if (this.isRemoved() || this.age > 60) {
                this.discard();
                return;
            }
            v = this.getVelocity();
        }
        this.setPosition(this.getPos().add(v));
        this.setYaw((float)(MathHelper.atan2(v.x, v.z) * 57.2957795));
        this.setPitch((float)(MathHelper.atan2(v.y, v.horizontalLength()) * 57.2957795));
        if (this.age <= 1) {
            this.prevYaw = this.getYaw();
            this.prevPitch = this.getPitch();
        }
        this.setVelocity(v.multiply(0.99).add(0.0, -0.05, 0.0));
    }
}
