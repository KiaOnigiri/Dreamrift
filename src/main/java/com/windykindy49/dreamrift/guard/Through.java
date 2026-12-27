package com.windykindy49.dreamrift.guard;

import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

/** Where walls are nothing to those who stand guard: neither to their eyes nor to what they throw. It goes in on the one side and comes out on the other, and there is a ripple on the wall where it does. */
public final class Through {
    private Through() {
    }

    /** Whether it is so in this world. (Nowhere yet: this is the one place to say otherwise.) */
    public static boolean walls(World world) {
        return false;
    }

    /** Whether one of them sees that spot from here: nothing solid is between, or it is of no account. */
    public static boolean clear(ServerWorld world, Vec3d from, Vec3d to, Entity e) {
        return walls(world) || world.raycast(new RaycastContext(from, to, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, e)).getType() == HitResult.Type.MISS;
    }

    /** Whether this spot is within something solid. */
    public static boolean within(World world, Vec3d at) {
        BlockPos pos = BlockPos.ofFloored(at);
        return world.getBlockState(pos).getCollisionShape(world, pos).getBoundingBoxes().stream().anyMatch(b -> b.offset(pos).contains(at));
    }

    /** Something has gone into a wall here, or has come out of it. */
    public static void ripple(ServerWorld world, Vec3d at) {
        world.spawnParticles(ModParticles.EDGE_SHARD, at.x, at.y, at.z, 5, 0.12, 0.12, 0.12, 0.01);
        world.playSound(null, at.x, at.y, at.z, ModSounds.GUARD_HOME, SoundCategory.BLOCKS, 0.25F, 1.7F);
    }

    /** The ripples of something that goes all this way at once. */
    public static void ripples(ServerWorld world, Vec3d from, Vec3d to) {
        if (!walls(world)) {
            return;
        }
        Vec3d way = to.subtract(from);
        int n = Math.min(160, (int)Math.ceil(way.length() / 0.2));
        boolean was = within(world, from);
        for (int i = 1; i <= n; i++) {
            Vec3d at = from.add(way.multiply(i / (double)n));
            boolean now = within(world, at);
            if (now != was) {
                ripple(world, at);
                was = now;
            }
        }
    }
}
