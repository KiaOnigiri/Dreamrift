package com.windykindy49.dreamrift.waking;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;

/** Ways on foot about a home, found on the copy of it before anybody is there: for those who walk in a dream by no will of their own. */
final class Way {
    private Way() {
    }

    /** At what height one's feet are in this spot: on the floor, on a rug, on a step. */
    static double feet(Home h, BlockPos p) {
        if (h.flat(p)) {
            return p.getY() + h.at(p).getCollisionShape(h.shot, p).getMax(Direction.Axis.Y);
        }
        BlockPos under = p.down();
        VoxelShape s = h.at(under).getCollisionShape(h.shot, under);
        return s.isEmpty() ? p.getY() : under.getY() + s.getMax(Direction.Axis.Y);
    }

    static Vec3d stand(Home h, BlockPos p) {
        return new Vec3d(p.getX() + 0.5, feet(h, p), p.getZ() + 0.5);
    }

    /** In which spot one is whose feet are here: on a rug it is the one the rug lies in. Null if in none, as in the middle of a leap. */
    static BlockPos spot(Home h, Vec3d at) {
        BlockPos in = BlockPos.ofFloored(at.x, at.y + 0.3, at.z);
        for (BlockPos p : new BlockPos[]{in, in.up(), in.down()}) {
            if ((h.stands(p) || leaf(h.at(p))) && Math.abs(feet(h, p) - at.y) < 0.6) {
                return p;
            }
        }
        return null;
    }

    /** Whether this is the lower half of a door, or a gate: something one goes through once it is open. */
    static boolean leaf(BlockState st) {
        return st.getBlock() instanceof DoorBlock && st.get(DoorBlock.HALF) == DoubleBlockHalf.LOWER || st.getBlock() instanceof FenceGateBlock;
    }

    /** Whether this is a piece of furniture: one does not walk over chests, beds and tables, not even in a dream. */
    private static boolean thing(Home h, BlockPos at) {
        BlockState st = h.at(at);
        if (st.getBlock() instanceof TrapdoorBlock) {
            // (a hatch that is shut is a table top with the floor one step under it; where there is none under it, it is the floor itself)
            return !st.get(TrapdoorBlock.OPEN) && st.get(TrapdoorBlock.HALF) == BlockHalf.TOP && h.clear(at.down()) && !h.clear(at.down(2));
        }
        return st.hasBlockEntity() || st.getBlock() instanceof net.minecraft.block.BedBlock || st.getBlock() instanceof net.minecraft.block.CraftingTableBlock || st.getBlock() instanceof net.minecraft.block.FenceBlock
            || st.getBlock() instanceof net.minecraft.block.AnvilBlock || st.getBlock() instanceof net.minecraft.block.AbstractCauldronBlock || st.getBlock() instanceof net.minecraft.block.ComposterBlock
            || st.getBlock() instanceof WakingTableBlock || st.getBlock() instanceof WakingTableBlock.Chair || st.getBlock() instanceof WakingBlankBlock.Bed || st.getBlock() instanceof net.minecraft.block.GrindstoneBlock || st.getBlock() instanceof net.minecraft.block.StonecutterBlock || st.getBlock() instanceof net.minecraft.block.CakeBlock;
    }

    /** Whether one stands here as one does: on the floor and not on the furniture. */
    static boolean floor(Home h, BlockPos p) {
        return h.stands(p) && (!thing(h, p.down()) || sunk(h, p));
    }

    /** Whether there is a rug here over a barrel or a chest that is let into the floor: one walks over it like over the rest. (Over a fence it is a table top.) */
    private static boolean sunk(Home h, BlockPos p) {
        for (Direction d : Direction.Type.HORIZONTAL) {
            if (h.flat(p) && h.stands(p.offset(d)) && !thing(h, p.offset(d).down())) {
                return true;
            }
        }
        return false;
    }

    static boolean open(Home h, BlockPos p, boolean doors) {
        return floor(h, p) || doors && leaf(h.at(p)) && !h.at(p.down()).getCollisionShape(h.shot, p.down()).isEmpty();
    }

    /** The spots one can step to from here: beside, and a step higher or lower; across a corner only where both sides of it are free. */
    private static List<BlockPos> beside(Home h, BlockPos p, boolean doors) {
        List<BlockPos> out = new ArrayList<>(8);
        double own = feet(h, p);
        boolean[] level = new boolean[4];
        Direction[] round = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
        for (int i = 0; i < 4; i++) {
            for (int dy = 1; dy >= -2; dy--) {
                BlockPos q = p.offset(round[i]).up(dy);
                if (!open(h, q, doors)) {
                    continue;
                }
                double rise = feet(h, q) - own;
                // up by no more than a leap, and only with room over one's head for it; down by no more than two
                if (rise > 1.2 || rise < -2.2 || rise > 0.6 && !h.free(p.up(2))) {
                    continue;
                }
                out.add(q);
                level[i] = Math.abs(rise) < 0.3 && !leaf(h.at(q));
                break;
            }
        }
        if (!leaf(h.at(p))) {
            for (int i = 0; i < 4; i++) {
                if (level[i] && level[(i + 1) % 4]) {
                    BlockPos q = p.offset(round[i]).offset(round[(i + 1) % 4]);
                    for (int dy = 1; dy >= -1; dy--) {
                        if (floor(h, q.up(dy)) && Math.abs(feet(h, q.up(dy)) - own) < 0.3) {
                            out.add(q.up(dy));
                            break;
                        }
                    }
                }
            }
        }
        return out;
    }

    /** The shortest way from here to the first spot that will do, both among it; empty if there is none. */
    static List<BlockPos> find(Home h, BlockPos from, Predicate<BlockPos> goal, Predicate<BlockPos> may, boolean doors, int most) {
        Map<BlockPos, BlockPos> came = new HashMap<>();
        ArrayDeque<BlockPos> next = new ArrayDeque<>();
        BlockPos start = from.toImmutable();
        came.put(start, start);
        next.add(start);
        while (!next.isEmpty() && came.size() < most) {
            BlockPos p = next.poll();
            if (goal.test(p)) {
                List<BlockPos> way = new ArrayList<>();
                for (BlockPos q = p; ; q = came.get(q)) {
                    way.add(q);
                    if (q.equals(start)) {
                        break;
                    }
                }
                Collections.reverse(way);
                return way;
            }
            for (BlockPos q : beside(h, p, doors)) {
                BlockPos i = q.toImmutable();
                if (!came.containsKey(i) && may.test(i)) {
                    came.put(i, p);
                    next.add(i);
                }
            }
        }
        return List.of();
    }

    static List<BlockPos> find(Home h, BlockPos from, BlockPos to, boolean doors, int most) {
        BlockPos goal = to.toImmutable();
        return find(h, from, goal::equals, q -> true, doors, most);
    }

    /** Every spot that can be gone to from here, no farther than so many steps, with the steps it takes. */
    static Map<BlockPos, Integer> reach(Home h, BlockPos from, Predicate<BlockPos> may, boolean doors, int steps) {
        Map<BlockPos, Integer> far = new java.util.LinkedHashMap<>();
        ArrayDeque<BlockPos> next = new ArrayDeque<>();
        far.put(from.toImmutable(), 0);
        next.add(from.toImmutable());
        while (!next.isEmpty()) {
            BlockPos p = next.poll();
            int n = far.get(p) + 1;
            if (n > steps) {
                break;
            }
            for (BlockPos q : beside(h, p, doors)) {
                BlockPos i = q.toImmutable();
                if (!far.containsKey(i) && may.test(i)) {
                    far.put(i, n);
                    next.add(i);
                }
            }
        }
        return far;
    }

    /** The spot by the bed where one stands who has got up out of it: on the floor, and not on the headboard. Null if there is none so far about it. */
    static BlockPos bedside(Home h, int about) {
        return near(h, Vec3d.ofBottomCenter(h.bed), about, p -> feet(h, p) < h.bed.getY() + 0.6);
    }

    /** The spot nearest to this place that one can stand in, looked for so far about it; null if there is none. */
    static BlockPos near(Home h, Vec3d at, int about) {
        return near(h, at, about, p -> true);
    }

    private static BlockPos near(Home h, Vec3d at, int about, Predicate<BlockPos> will) {
        BlockPos mid = BlockPos.ofFloored(at.x, at.y + 0.2, at.z), best = null;
        double least = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.iterate(mid.add(-about, -2, -about), mid.add(about, 2, about))) {
            if (h.stands(p)) {
                // (on the furniture only if there is nowhere else)
                double far = stand(h, p).squaredDistanceTo(at) + (floor(h, p) && will.test(p) ? 0.0 : 20.0);
                if (far < least) {
                    least = far;
                    best = p.toImmutable();
                }
            }
        }
        return best;
    }

    /** Where one is at each tick who goes this way at so many blocks a tick: corners rounded, a hop up at a step, a drop down from one. */
    static List<Vec3d> walk(Home h, List<BlockPos> way, double pace) {
        return way.isEmpty() ? new ArrayList<>() : walk(h, stand(h, way.get(0)), way, pace);
    }

    /** The same for one who is somewhere in the first spot of it, and not in the middle of it. */
    static List<Vec3d> walk(Home h, Vec3d from, List<BlockPos> way, double pace) {
        List<Vec3d> raw = new ArrayList<>();
        Vec3d at = from;
        raw.add(at);
        double left = 0.0;
        for (int i = 1; i < way.size(); i++) {
            Vec3d to = stand(h, way.get(i));
            double dx = to.x - at.x, dz = to.z - at.z, far = Math.sqrt(dx * dx + dz * dz), rise = to.y - at.y;
            for (double gone = pace - left; gone <= far + 1.0E-9; gone += pace) {
                double t = gone / far;
                // up at the edge of the step, down after it
                double lift = rise > 0.0 ? MathHelper.clamp((t - 0.15) / 0.4, 0.0, 1.0) : MathHelper.clamp((t - 0.45) / 0.4, 0.0, 1.0);
                raw.add(new Vec3d(at.x + dx * t, at.y + rise * lift, at.z + dz * t));
                left = far - gone;
            }
            if (far < pace - left) {
                left += far;
            }
            at = to;
        }
        raw.add(at);
        int wide = Math.max(1, (int)Math.round(0.45 / pace));
        List<Vec3d> out = new ArrayList<>(raw.size());
        for (int i = 0; i < raw.size(); i++) {
            int r = Math.min(wide, Math.min(i, raw.size() - 1 - i));
            double x = 0.0, z = 0.0;
            for (int k = i - r; k <= i + r; k++) {
                x += raw.get(k).x;
                z += raw.get(k).z;
            }
            out.add(new Vec3d(x / (2 * r + 1), raw.get(i).y, z / (2 * r + 1)));
        }
        return out;
    }

    static float yaw(Vec3d from, Vec3d to) {
        return (float)(MathHelper.atan2(to.z - from.z, to.x - from.x) * 180.0 / Math.PI) - 90.0F;
    }

    static float pitch(Vec3d eye, Vec3d to) {
        double dx = to.x - eye.x, dz = to.z - eye.z;
        return (float)(-MathHelper.atan2(to.y - eye.y, Math.sqrt(dx * dx + dz * dz)) * 180.0 / Math.PI);
    }

    static float turn(float from, float to, float most) {
        return from + MathHelper.clamp(MathHelper.wrapDegrees(to - from), -most, most);
    }
}
