package com.windykindy49.dreamrift.bed.night;

import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.item.Toys;
import com.windykindy49.dreamrift.bed.room.Room;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LightType;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

/**
 * Shadows. Whoever stands in the light of a lamp throws one, away from it: over the floor, and up a wall when one is near. The more afraid
 * the child is, the lower every lamp seems to hang, and the longer all shadows grow. What is seen of them and what the shadow of the
 * branches can take hold of is reckoned by the same rule, and it is told here for both sides of the game.
 */
public final class Shade {
    /** How bright a lamp has to shine on a place, of fifteen, for what stands there to throw a shadow. */
    public static final int LEAST = 5;
    /** How much of its height a lamp seems to lose when the child is at its most afraid. */
    public static final double SINKS = 0.8;

    private Shade() {
    }

    /** The middle of the lamp in whose light a place lies, or null: found by going from there to where it is brighter, step by step. */
    public static Vec3d lamp(World world, Vec3d at) {
        BlockPos.Mutable p = new BlockPos.Mutable(at.x, at.y, at.z), next = new BlockPos.Mutable();
        int l = world.getLightLevel(LightType.BLOCK, p);
        if (l < LEAST) {
            return null;
        }
        for (int step = 0; step < 15; step++) {
            Direction way = null;
            for (int i = 0; i < 6; i++) {
                Direction d = Direction.byId((i + step) % 6);
                int k = world.getLightLevel(LightType.BLOCK, next.set(p, d));
                if (k > l) {
                    l = k;
                    way = d;
                }
            }
            if (way == null) {
                break;
            }
            p.move(way);
        }
        return new Vec3d(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5);
    }

    /** How high a lamp seems to hang over the feet of one who stands in its light. {@code fear}: 0 to 1. */
    public static double hangs(double over, double fear) {
        return over <= 1.0 ? over : over - (over - 1.0) * SINKS * fear;
    }

    /** The sides the four walls look to: those in the north, the east, the south and the west. */
    public static final Direction[] LOOKS = {Direction.SOUTH, Direction.WEST, Direction.NORTH, Direction.EAST};

    /**
     * Where the shadow of this one's head falls on a wall of the room, in the room's own measure: x, y, z and which of {@link #LOOKS}; or
     * null when it falls on none that is no farther off than {@code most}.
     */
    public static double[] onWall(PlayerEntity who, double fear, double most) {
        World world = who.getWorld();
        Vec3d eye = who.getEyePos(), from = lamp(world, eye);
        double[] found = from == null ? null : thrown(who, eye, new Vec3d(from.x, who.getY() + hangs(from.y - who.getY(), fear), from.z), most);
        if (found != null) {
            return found;
        }
        for (PlayerEntity other : world.getPlayers()) {
            // the torch of a friend who lights one from the back
            if (other != who && Toys.Torch.shines(other) && Toys.Torch.falls(other, eye)) {
                found = thrown(who, eye, other.getEyePos(), most);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static double[] thrown(PlayerEntity who, Vec3d eye, Vec3d from, double most) {
        Vec3d p = Rooms.local(eye), way = eye.subtract(from);
        double flat = Math.hypot(way.x, way.z);
        if (flat < 0.7) {
            return null;
        }
        double[] far = {way.z < 0.0 ? p.z / -way.z : 1.0E9, way.x > 0.0 ? (Room.W - p.x) / way.x : 1.0E9, way.z > 0.0 ? (Room.L - p.z) / way.z : 1.0E9, way.x < 0.0 ? p.x / -way.x : 1.0E9};
        int side = 0;
        for (int i = 1; i < 4; i++) {
            side = far[i] < far[side] ? i : side;
        }
        double t = Math.max(0.0, far[side]);
        if (t * flat > most) {
            return null;
        }
        Vec3d hit = p.add(way.multiply(t));
        if (hit.y < 0.4 || hit.y > 90.0) {
            // it lies on the floor before it comes to the wall
            return null;
        }
        // something may stand between, and it lies on that. (the skirting board stands out a little)
        double clear = t - 1.4 / flat;
        if (clear > 0.0 && who.getWorld().raycast(new RaycastContext(eye, eye.add(way.multiply(clear)), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, who)).getType() != HitResult.Type.MISS) {
            return null;
        }
        return new double[]{side == 1 ? Room.W : side == 3 ? 0.0 : hit.x, Math.max(1.5, hit.y), side == 0 ? 0.0 : side == 2 ? Room.L : hit.z, side};
    }
}
