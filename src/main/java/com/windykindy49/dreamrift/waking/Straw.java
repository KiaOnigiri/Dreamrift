package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.guard.strange.ScarecrowBlock;
import com.windykindy49.dreamrift.guard.strange.ScarecrowEntity;
import com.windykindy49.dreamrift.guard.strange.Strange;
import java.util.Random;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

/**
 * Somebody stands in the field in some of the false mornings, at first at its far end, and each time a little nearer to the house. It belongs to no scene and is nothing that is wrong. Whoever goes up to it
 * without once looking away, and lays a hand on it, finds it by their bed when they wake in earnest.
 */
public final class Straw {
    /** After how many false mornings that have been seen through it is there for the first time; and how many go by without it when somebody has taken it along. */
    public static int FIRST = 1, AGAIN = 3;
    /** How far from the house it stands the first time, the second, and so on: at the least, and at the most. */
    static final int[][] NEAR = {{26, 35}, {18, 25}, {12, 17}, {8, 11}, {5, 7}};
    private static final String TIMES = "straw", COMES = "straw_comes";

    private Straw() {
    }

    /** Whether this is the world of false mornings. */
    public static boolean dreamt(World world) {
        return WakingWorld.is(world);
    }

    /** A morning is about to be laid out for this one: how near it stands in it, counted from the far end of the field; -1 if it is not there. */
    static int near(Dreamer d) {
        int n = WakingData.peek(d).getInt(TIMES);
        if (WakingData.peek(d).getBoolean(COMES)) {
            return -1;
        }
        if (n < 0) {
            WakingData.of(d).putInt(TIMES, n + 1);
            return -1;
        }
        return WakingData.stage(d) < FIRST ? -1 : Math.min(n, NEAR.length - 1);
    }

    /** The home lies still: it is put into the field, if this is a morning with a field. Where the world is inside out, or one is somebody else or sits at a table, it has no business. */
    static void stands(Morning m) {
        if (m.straw < 0 || m.kind == 4 || m.kind == 6 || m.kind == 7) {
            return;
        }
        Random dice = new Random(m.owner.getLeastSignificantBits() * 31L + m.straw);
        Vec3d house = m.home.middle();
        BlockPos best = null;
        // (where there is no place so far off, for the house lies on a slope, by the water or in a wood, it stands a little nearer, or else farther away; otherwise it would never be seen there at all)
        for (int k = 0; best == null && k < NEAR.length; k++) {
            best = m.straw + k < NEAR.length ? place(m, dice, m.straw + k) : null;
            best = best == null && k > 0 && m.straw >= k ? place(m, dice, m.straw - k) : best;
        }
        if (best == null) {
            m.straw = -1;
            return;
        }
        Vec3d by = house.subtract(Vec3d.ofBottomCenter(best));
        net.minecraft.block.BlockState s = Strange.SCARECROW.getDefaultState().with(ScarecrowBlock.FACING, Direction.getFacing(by.x, 0.0, by.z));
        NbtCompound n = new NbtCompound();
        n.putString("id", "dreamrift:scarecrow");
        n.putBoolean("Wild", true);
        m.shot.put(best, s, n);
        m.shot.put(best.up(), s.with(ScarecrowBlock.HALF, DoubleBlockHalf.UPPER));
    }

    /** Somewhere so far from the house where it can stand; null if there is no such place. */
    private static BlockPos place(Morning m, Random dice, int near) {
        BlockPos best = null;
        double most = -1.0;
        for (int i = 0; i < 40; i++) {
            BlockPos p = m.home.ground(dice, NEAR[near][0], NEAR[near][1]);
            if (p == null) {
                break;
            }
            if (m.shot.altered(p) || m.shot.altered(p.up()) || !m.home.at(p.up()).isAir() || !m.home.at(p.up(2)).isAir() || !m.home.at(p.down()).isSideSolidFullSquare(m.shot, p.down(), Direction.UP)) {
                continue;
            }
            // (the best place is the one that is seen from a window)
            double seen = 0.0;
            for (java.util.Map.Entry<BlockPos, Direction> w : m.home.windows.entrySet()) {
                Vec3d to = Vec3d.of(p.subtract(w.getKey())).normalize();
                seen = Math.max(seen, to.dotProduct(Vec3d.of(w.getValue().getVector())));
            }
            if (seen > most) {
                best = p;
                most = seen;
            }
        }
        return best;
    }

    /** The dreamer is in a morning in which it stands: the next time it is nearer. */
    public static void met(ServerPlayerEntity p, BlockPos pos) {
        Morning m = Morning.in(p);
        if (m != null && !m.strawMet && m.owner.equals(p.getUuid())) {
            m.strawMet = true;
            NbtCompound n = WakingData.of(DreamerState.of(p));
            n.putInt(TIMES, n.getInt(TIMES) + 1);
        }
    }

    /** They have gone up to it and laid a hand on it. True if it is theirs from now on. */
    public static boolean touched(ServerPlayerEntity p) {
        Morning m = Morning.in(p);
        if (m == null || !m.owner.equals(p.getUuid())) {
            return false;
        }
        WakingData.of(DreamerState.of(p)).putBoolean(COMES, true);
        Sonnik.learn(p, "guard_scarecrow");
        return true;
    }

    /** They are awake in earnest. If it was to come along, it stands by their bed. */
    static void comes(ServerPlayerEntity p, Dreamer d) {
        if (!WakingData.peek(d).getBoolean(COMES)) {
            return;
        }
        NbtCompound n = WakingData.of(d);
        n.remove(COMES);
        n.putInt(TIMES, -AGAIN);
        ServerWorld world = p.getServerWorld();
        BlockPos at = beside(world, p);
        ScarecrowEntity s = at == null ? null : ScarecrowBlock.stand(world, at, Direction.getFacing(p.getX() - at.getX() - 0.5, 0.0, p.getZ() - at.getZ() - 0.5));
        if (s == null) {
            p.getInventory().offerOrDrop(new ItemStack(Strange.SCARECROW_ITEM));
        } else {
            s.waits();
        }
    }

    /** Where in the room there is a place for it: before the eyes of whoever wakes, and not in their way. */
    private static BlockPos beside(ServerWorld world, ServerPlayerEntity p) {
        if (!p.canModifyBlocks()) {
            return null;
        }
        BlockPos best = null;
        double most = -9.0;
        Vec3d look = Vec3d.fromPolar(0.0F, p.getYaw());
        for (BlockPos q : BlockPos.iterate(p.getBlockPos().add(-4, -1, -4), p.getBlockPos().add(4, 1, 4))) {
            Vec3d foot = Vec3d.ofBottomCenter(q), to = foot.subtract(p.getPos()).multiply(1.0, 0.0, 1.0);
            if (to.length() < 1.6 || !world.getBlockState(q).isAir() || !world.getBlockState(q.up()).isAir() || !Strange.SCARECROW.getDefaultState().canPlaceAt(world, q) || !world.canPlayerModifyAt(p, q)
                || world.raycast(new RaycastContext(p.getEyePos(), foot.add(0.0, 1.6, 0.0), RaycastContext.ShapeType.VISUAL, RaycastContext.FluidHandling.NONE, p)).getType() != HitResult.Type.MISS) {
                continue;
            }
            double good = to.normalize().dotProduct(look) - Math.abs(to.length() - 2.6) * 0.35;
            if (good > most) {
                best = q.toImmutable();
                most = good;
            }
        }
        return best;
    }
}
