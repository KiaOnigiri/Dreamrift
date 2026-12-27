package com.windykindy49.dreamrift.quiet;

import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/**
 * On an island what stands guard sees through walls, and what it throws flies through them: they are nothing to those who come, so they are nothing to those who keep them off. Only where something goes into a wall, and where
 * it comes out of it, a ring runs over it for a moment, as on still water.
 */
public final class Ripple {
    private Ripple() {
    }

    /** A ring there. */
    public static void at(ServerWorld world, BlockHitResult hit, float strong) {
        Vec3d p = hit.getPos();
        world.spawnParticles(QuietThings.RIPPLE, p.x, p.y, p.z, 0, hit.getSide().getId(), strong, 0.0, 1.0);
    }

    /** Whatever goes this way goes through whatever there is on it: a ring where it goes in, and one where it comes out. True if there was anything. */
    public static boolean along(ServerWorld world, Entity what, Vec3d from, Vec3d to) {
        BlockHitResult in = first(world, what, from, to);
        if (in.getType() == HitResult.Type.MISS) {
            return false;
        }
        at(world, in, 1.0F);
        BlockHitResult out = first(world, what, to, from);
        if (out.getType() != HitResult.Type.MISS) {
            at(world, out, 1.0F);
        }
        return true;
    }

    private static BlockHitResult first(ServerWorld world, Entity what, Vec3d from, Vec3d to) {
        return world.raycast(new RaycastContext(from, to, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, what));
    }
}
