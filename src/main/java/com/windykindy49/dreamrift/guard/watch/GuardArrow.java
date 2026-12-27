package com.windykindy49.dreamrift.guard.watch;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.world.World;

/** An arrow of the hollow guard. It was never in anybody's quiver, so nobody can pick it up; and it goes past everyone it is not meant for. */
final class GuardArrow extends ArrowEntity {
    private final HollowGuardEntity guard;

    GuardArrow(World world, HollowGuardEntity guard) {
        super(world, guard);
        this.guard = guard;
        this.pickupType = PickupPermission.DISALLOWED;
    }

    @Override
    protected boolean canHit(Entity e) {
        return super.canHit(e) && (!(e instanceof LivingEntity l) || this.guard.wants(l));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.inGround && this.age > 200) {
            this.discard();
        }
    }
}
