package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.deep.DeepBuild.Canvas;
import com.windykindy49.dreamrift.deep.DeepBuild.Pen;
import com.windykindy49.dreamrift.deep.DeepBuild.Piece;
import com.windykindy49.dreamrift.deep.block.BottomBlocks;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.PillarBlock;
import net.minecraft.block.enums.RailShape;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

/**
 * The sea under the sea. One comes up out of the water downwards: under it is air, and seventy blocks lower a white plain, as far as one can see, over which it snows letters that nobody has read. The
 * plain is a sheet of them, a few blocks thick, that lies on another water; where it is thin a golden light comes through. There is a halt there, and rails from nowhere to nowhere, and on them stands a train.
 */
public final class White {
    public static final int LAYER = 5;
    /** The lowest block of the water over it; the uppermost of the sheet; and that of the water in the holes of the sheet. */
    public static final int SKIN = -296, TOP = -366, WATER = -369;
    /** The rails run along this line; the platform beside them; how far they come out of the white on either side. */
    public static final int RAILS = 30, RAILS_FAR = 206;
    /** The holes in the sheet: where, and how wide. The first is that of the chain. */
    public static final double[][] HOLES = {{0, 0, 8.5}, {-58, -14, 3.6}, {62, -10, 4.4}, {-30, 88, 5.2}, {96, 72, 4.0}, {-112, 40, 4.6}, {20, -96, 5.0}};
    /** Where what one is looking for lies: at the edge of a hole, by the snowman, under the tree, on the sled. In this order they are for the girl, the fisherman, the woman, the lamplighter. */
    public static final int[][] LETTERS = {{58, -17}, {33, -31}, {-41, -25}, {-27, 14}};
    /** Where those stand whom nobody remembers: the girl with the kite, the fisherman, the woman with the case, the lamplighter, the postman; and at the end of the platform oneself. With which way they look. */
    public static final int[][] STAND = {{44, 6, 210}, {-54, -14, 90}, {13, 35, 180}, {-35, 34, 160}, {-15, 34, 135}, {21, 36, 180}};
    public static final int TREE_X = -38, TREE_Z = -24, MAN_X = 35, MAN_Z = -30, SLED_X = -26, SLED_Z = 14, BOX_X = 6, BOX_Z = 37;

    private White() {
    }

    /** Whether there is air at this height, though it lies far under the water. */
    public static boolean airy(double y) {
        return y >= WATER + 1 && y < SKIN;
    }

    /** Whether this is the second sea, under the sheet: there nothing is forgotten. */
    public static boolean golden(double y) {
        return y < WATER + 1;
    }

    /** How near to the rim of a hole a column is: less than nothing in the hole. */
    static double hole(long seed, double dx, double dz) {
        double near = 99.0;
        for (double[] h : HOLES) {
            near = Math.min(near, Math.hypot(dx - h[0], dz - h[1]) - h[2] - (DeepField.noise(seed + 511, dx / 3.0, dz / 3.0) - 0.5) * 1.6);
        }
        // (the fisherman sits right at the rim, and something bears him in every ocean)
        return Math.hypot(dx - STAND[1][0], dz - STAND[1][1]) < 1.5 ? Math.max(near, 0.6) : near;
    }

    /** How high the snow lies here, not in whole blocks. */
    static double high(long seed, int dx, int dz) {
        // long low dunes, one behind another as the wind has laid them, and larger swells under them
        double swell = (DeepField.noise(seed + 501, dx / 31.0, dz / 31.0) - 0.42) * 3.0, dune = Math.pow(DeepField.noise(seed + 502, (dx + dz * 0.55) / 7.5, (dz - dx * 0.2) / 26.0), 2.0) * 2.2;
        double h = swell + dune, level = MathHelper.clamp((Math.abs(dz - RAILS - 3.0) - 9.0) / 9.0, 0.0, 1.0), rim = MathHelper.clamp((hole(seed, dx, dz) - 0.5) / 6.0, 0.0, 1.0);
        for (int[] s : new int[][]{{TREE_X, TREE_Z}, {MAN_X, MAN_Z}, {SLED_X, SLED_Z}, STAND[0], STAND[1]}) {
            level = Math.min(level, MathHelper.clamp((Math.hypot(dx - s[0], dz - s[1]) - 3.5) / 5.0, 0.0, 1.0));
        }
        return Math.max(0.0, h * Math.min(level, rim));
    }

    /** The sheet on this column: {the uppermost whole block, the lowest, how many eighths of snow on it, whether it is thin}; null where there is none. */
    public static int[] sheet(long seed, int dx, int dz) {
        double r = Math.sqrt((double)dx * dx + (double)dz * dz), wide = 204.0 + (DeepField.noise(seed + 505, dx / 34.0, dz / 34.0) - 0.5) * 40.0;
        if (r > wide || hole(seed, dx, dz) < 0.0) {
            return null;
        }
        // cracks run through it, and there are panes where nothing has fallen for a long time
        double crack = Math.abs(DeepField.noise(seed + 503, dx / 19.0, dz / 19.0) - 0.5), pane = DeepField.noise(seed + 504, dx / 13.0, dz / 13.0);
        boolean rails = Math.abs(dz - RAILS - 3) < 9, thin = !rails && (crack < 0.012 || pane > 0.80) || !rails && hole(seed, dx, dz) < 1.3;
        if (thin) {
            return new int[]{TOP, TOP, 0, 1};
        }
        double h = high(seed, dx, dz);
        int whole = (int)Math.floor(h), eighths = (int)Math.floor((h - whole) * 8.0), under = TOP - 2 - (int)Math.round(2.6 * DeepField.noise(seed + 506, dx / 6.0, dz / 6.0));
        return new int[]{TOP + whole, under, eighths, 0};
    }

    static void ground(Canvas c, long seed, int x, int z, int dx, int dz) {
        int[] s = sheet(seed, dx, dz);
        if (s == null) {
            return;
        }
        BlockState drift = DeepThings.DRIFT.getDefaultState(), ice = DeepThings.PAPER_ICE.getDefaultState();
        if (s[3] == 1) {
            c.lay(x, TOP, z, ice);
            return;
        }
        for (int y = s[1]; y <= s[0]; y++) {
            c.lay(x, y, z, drift);
        }
        if (s[2] > 0) {
            c.lay(x, s[0] + 1, z, DeepThings.DRIFT_LAYER.getDefaultState().with(Properties.LAYERS, s[2]));
        }
        // under it hang loose ends of paper, soaked through
        if (DeepField.chance(seed + 507, dx, dz) < 0.05) {
            c.lay(x, s[1] - 1, z, ice);
        }
    }

    static void plan(List<Piece> all, Ocean ocean) {
        long seed = ocean.seed;
        all.add(new Piece("rails", LAYER, -RAILS_FAR, RAILS - 3, RAILS_FAR, RAILS + 2, p -> rails(p, seed)));
        all.add(new Piece("halt", LAYER, -24, RAILS + 3, 24, RAILS + 15, p -> halt(p, seed)));
        all.add(new Piece("third_lamp", LAYER, DARK_X - 1, DARK_Z - 1, DARK_X + 1, DARK_Z + 1, White::third));
        all.add(new Piece("paper_tree", LAYER, TREE_X - 5, TREE_Z - 5, TREE_X + 5, TREE_Z + 5, p -> tree(p, seed)));
        all.add(new Piece("snowman", LAYER, MAN_X - 1, MAN_Z - 1, MAN_X + 1, MAN_Z + 1, White::man));
        all.add(new Piece("sled", LAYER, SLED_X - 2, SLED_Z - 1, SLED_X + 2, SLED_Z + 1, White::sled));
        for (int i = 0; i < LETTERS.length; i++) {
            int[] at = LETTERS[i];
            int who = i, y = i == 3 ? TOP + 2 : TOP + 1;
            all.add(new Piece("letter", LAYER, at[0], at[1], at[0], at[1], p -> {
                if (who == 0) {
                    p.set(at[0], TOP, at[1], DeepThings.DRIFT);
                }
                p.set(at[0], y, at[1], DeepThings.ENVELOPE.getDefaultState().with(BottomBlocks.Envelope.WHO, who).with(Properties.HORIZONTAL_FACING, Direction.fromHorizontal(who)));
            }));
        }
    }

    private static void rails(Pen p, long seed) {
        BlockState rail = Blocks.RAIL.getDefaultState().with(Properties.RAIL_SHAPE, RailShape.EAST_WEST);
        for (int x = -RAILS_FAR; x <= RAILS_FAR; x++) {
            int[] s = sheet(seed, x, RAILS);
            if (s == null) {
                continue;
            }
            // near the halt somebody keeps them clear; farther out the letters have begun to cover them
            double far = Math.max(0.0, Math.abs(x) - 46.0) / 150.0;
            boolean under = DeepField.chance(seed + 521, x, 0) < far;
            p.set(x, TOP + 1, RAILS, under ? DeepThings.DRIFT_LAYER.getDefaultState().with(Properties.LAYERS, 1 + (int)(DeepField.chance(seed + 522, x, 0) * 2.0)) : rail);
            // a pole every so often
            if (Math.floorMod(x, 26) == 11 && Math.abs(x) < 190 && sheet(seed, x, RAILS - 2) != null) {
                BlockState post = Blocks.BIRCH_FENCE.getDefaultState();
                p.set(x, TOP + 1, RAILS - 2, Blocks.STRIPPED_BIRCH_LOG);
                for (int y = 2; y <= 7; y++) {
                    p.set(x, TOP + y, RAILS - 2, y == 7 ? post.with(FenceBlock.NORTH, true).with(FenceBlock.SOUTH, true) : post);
                }
                for (int side = -1; side <= 1; side += 2) {
                    p.set(x, TOP + 7, RAILS - 2 + side, post.with(side < 0 ? FenceBlock.SOUTH : FenceBlock.NORTH, true));
                    p.set(x, TOP + 8, RAILS - 2 + side, Blocks.WHITE_CANDLE);
                }
            }
        }
    }

    private static final int DARK_X = -34, DARK_Z = RAILS + 5;

    /** Where the lamp is that nobody has lit. */
    public static net.minecraft.util.math.BlockPos dark(Ocean ocean) {
        return new net.minecraft.util.math.BlockPos(ocean.x() + DARK_X, TOP + 5, ocean.z() + DARK_Z);
    }

    /** The third lamp, which is dark; the ladder of the one who lit the others leans at it. */
    private static void third(Pen p) {
        p.set(DARK_X, TOP + 1, DARK_Z, Blocks.STRIPPED_SPRUCE_LOG);
        p.set(DARK_X, TOP + 2, DARK_Z, Blocks.STRIPPED_SPRUCE_LOG);
        p.set(DARK_X, TOP + 3, DARK_Z, Blocks.SPRUCE_FENCE);
        p.set(DARK_X, TOP + 4, DARK_Z, Blocks.SPRUCE_FENCE);
        p.set(DARK_X, TOP + 5, DARK_Z, Blocks.TINTED_GLASS);
        for (int h = 1; h <= 2; h++) {
            p.set(DARK_X + 1, TOP + h, DARK_Z, Blocks.LADDER.getDefaultState().with(LadderBlock.FACING, Direction.EAST));
        }
    }

    /** The platform, a house with one room and a clock over its door, two lamps and a box for letters. */
    private static void halt(Pen pen, long seed) {
        Pen p = pen.remembering();
        int z0 = RAILS + 3, z1 = RAILS + 7, y = TOP + 1;
        for (int x = -23; x <= 23; x++) {
            for (int z = z0; z <= z1; z++) {
                boolean end = Math.abs(x) == 23;
                p.set(x, y, z, end ? DeepBuild.stair(Blocks.SPRUCE_STAIRS, x < 0 ? Direction.EAST : Direction.WEST, false) : z == z0 ? Blocks.STRIPPED_SPRUCE_LOG.getDefaultState().with(PillarBlock.AXIS, Direction.Axis.X) : Blocks.SPRUCE_PLANKS.getDefaultState());
                if (!end && z > z0 && DeepField.noise(seed + 531, x / 4.0, z / 2.6) > 0.60 && !(x > -11 && x < 9 && z >= z1 - 1)) {
                    p.set(x, y + 1, z, DeepThings.DRIFT_LAYER.getDefaultState().with(Properties.LAYERS, 1));
                }
            }
        }
        // the house
        int hx0 = -9, hx1 = 1, hz0 = z1 + 1, hz1 = z1 + 7;
        for (int x = hx0; x <= hx1; x++) {
            for (int z = hz0; z <= hz1; z++) {
                boolean cx = x == hx0 || x == hx1, cz = z == hz0 || z == hz1;
                p.set(x, y, z, Blocks.SPRUCE_PLANKS);
                for (int h = 1; h <= 4; h++) {
                    p.set(x, y + h, z, cx && cz ? Blocks.STRIPPED_SPRUCE_LOG.getDefaultState() : cx || cz ? (h == 1 ? Blocks.SPRUCE_PLANKS : Blocks.BIRCH_PLANKS).getDefaultState() : DeepBuild.DRY);
                }
            }
        }
        for (int i = -1; i <= hx1 - hx0 + 1; i++) {
            int x = hx0 + i;
            for (int k = 0; k <= 4; k++) {
                BlockState s = Blocks.DARK_OAK_STAIRS.getDefaultState();
                p.set(x, y + 4 + k, hz0 - 1 + k, DeepBuild.stair(Blocks.DARK_OAK_STAIRS, Direction.SOUTH, false));
                p.set(x, y + 4 + k, hz1 + 1 - k, DeepBuild.stair(Blocks.DARK_OAK_STAIRS, Direction.NORTH, false));
                if (k > 0 && (i == 0 || i == hx1 - hx0)) {
                    for (int z = hz0 - 1 + k + 1; z < hz1 + 1 - k; z++) {
                        p.set(x, y + 4 + k, z, Blocks.BIRCH_PLANKS);
                    }
                }
            }
            p.set(x, y + 9, hz0 + 3, DeepThings.DRIFT_LAYER.getDefaultState().with(Properties.LAYERS, 2));
            p.set(x, y + 8, hz0 + 3, DeepBuild.slab(Blocks.DARK_OAK_SLAB, false));
        }
        for (int x = hx0 + 1; x < hx1; x++) {
            for (int z = hz0 + 1; z < hz1; z++) {
                p.set(x, y + 4, z, DeepBuild.DRY);
            }
        }
        // the door, the window where tickets are sold, and what is behind it
        int dx = hx0 + 7;
        BlockState door = Blocks.SPRUCE_DOOR.getDefaultState().with(net.minecraft.block.DoorBlock.FACING, Direction.SOUTH);
        p.set(dx, y + 1, hz0, door.with(net.minecraft.block.DoorBlock.HALF, net.minecraft.block.enums.DoubleBlockHalf.LOWER));
        p.set(dx, y + 2, hz0, door.with(net.minecraft.block.DoorBlock.HALF, net.minecraft.block.enums.DoubleBlockHalf.UPPER));
        for (int x = hx0 + 2; x <= hx0 + 4; x++) {
            p.set(x, y + 2, hz0, DeepThings.WINDOW);
            p.set(x, y + 3, hz0, DeepThings.WINDOW);
            p.set(x, y + 1, hz0 + 1, DeepBuild.slab(Blocks.SPRUCE_SLAB, true));
        }
        p.set(hx1, y + 2, hz0 + 3, DeepThings.WINDOW);
        p.set(hx0, y + 2, hz0 + 3, DeepThings.WINDOW);
        if (!p.bare) {
            // shutters of plain boards; a counter before the window where tickets are sold; and on all that sticks out lies the snow
            Windows.Trim t = new Windows.Trim(Blocks.SPRUCE_SLAB, Blocks.SPRUCE_STAIRS, Blocks.DARK_OAK_STAIRS, Blocks.STRIPPED_SPRUCE_LOG, Blocks.SPRUCE_TRAPDOOR);
            Windows.Opening tickets = new Windows.Opening(p, hx0 + 2, y + 2, hz0, Direction.NORTH, 3, 2, true), east = new Windows.Opening(p, hx1, y + 2, hz0 + 3, Direction.EAST, 1, 1, true), west = new Windows.Opening(p, hx0, y + 2, hz0 + 3, Direction.WEST, 1, 1, true);
            Windows.curtain(tickets, 2);
            Windows.sills(tickets, t, true);
            Windows.stands(tickets, 0, Blocks.CANDLE.getDefaultState().with(Properties.CANDLES, 2).with(Properties.LIT, true));
            for (Windows.Opening o : java.util.List.of(tickets, east, west)) {
                if (o != tickets) {
                    Windows.sills(o, t, true);
                }
                Windows.shutter(o, t.shutter(), -1, 0);
                Windows.shutter(o, t.shutter(), o == tickets ? 3 : 1, o == west ? 11 : 0);
                Windows.snow(o);
            }
        }
        p.set(hx0 + 1, y + 1, hz1 - 1, Blocks.FURNACE.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.NORTH).with(Properties.LIT, true));
        p.set(hx0 + 2, y + 1, hz1 - 1, Blocks.SPRUCE_LOG.getDefaultState().with(PillarBlock.AXIS, Direction.Axis.X));
        for (int x = hx1 - 3; x < hx1; x++) {
            p.set(x, y + 1, hz1 - 1, DeepBuild.stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, false));
        }
        p.chest(hx0 + 3, y + 1, hz0 + 2, Direction.SOUTH, "deep_halt", seed + 541);
        p.set(hx0 + 5, y + 4, hz0 + 3, Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true));
        p.set(hx0 + 5, y + 5, hz0 + 3, Blocks.CHAIN);
        // a clock over the door, and a bench under the eaves
        p.set(dx, y + 3, hz0, DeepThings.PORTHOLE);
        for (int x = hx1 + 3; x <= hx1 + 4; x++) {
            p.set(x, y + 1, z1, DeepBuild.stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, false));
        }
        p.set(BOX_X, y + 1, BOX_Z, DeepThings.MAILBOX.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.NORTH));
        DeepBuild.lamppost(p, 17, y, z1);
        DeepBuild.lamppost(p, -18, y, z1);
    }

    /** A birch: its bark is written on as it is, and its leaves are envelopes. */
    private static void tree(Pen p, long seed) {
        for (int y = 1; y <= 7; y++) {
            p.set(TREE_X, TOP + y, TREE_Z, Blocks.BIRCH_LOG);
        }
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                for (int y = 4; y <= 10; y++) {
                    double q = Math.sqrt(x * x + z * z + (y - 7.0) * (y - 7.0) * 1.7) + (DeepField.chance(seed + 551 + y, x, z) - 0.5) * 1.5;
                    if (q < 3.9 && !(x == 0 && z == 0 && y <= 7)) {
                        p.set(TREE_X + x, TOP + y, TREE_Z + z, DeepThings.PAPER_LEAVES.getDefaultState().with(net.minecraft.block.LeavesBlock.PERSISTENT, true));
                    }
                }
            }
        }
        p.set(TREE_X + 1, TOP + 4, TREE_Z, Blocks.BIRCH_LOG.getDefaultState().with(PillarBlock.AXIS, Direction.Axis.X));
        p.set(TREE_X, TOP + 5, TREE_Z - 1, Blocks.BIRCH_LOG.getDefaultState().with(PillarBlock.AXIS, Direction.Axis.Z));
    }

    private static void man(Pen p) {
        p.set(MAN_X, TOP + 1, MAN_Z, DeepThings.DRIFT);
        p.set(MAN_X, TOP + 2, MAN_Z, DeepThings.DRIFT);
        p.set(MAN_X, TOP + 3, MAN_Z, Blocks.CARVED_PUMPKIN.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.WEST));
        p.set(MAN_X, TOP + 2, MAN_Z - 1, Blocks.DARK_OAK_FENCE.getDefaultState().with(FenceBlock.SOUTH, true));
        p.set(MAN_X, TOP + 2, MAN_Z + 1, Blocks.DARK_OAK_FENCE.getDefaultState().with(FenceBlock.NORTH, true));
    }

    private static void sled(Pen p) {
        for (int x = -1; x <= 2; x++) {
            for (int z = -1; z <= 1; z++) {
                p.set(SLED_X + x, TOP + 1, SLED_Z + z, z == 0 ? DeepBuild.slab(Blocks.SPRUCE_SLAB, true) : x < 2 ? DeepBuild.slab(Blocks.SPRUCE_SLAB, false) : DeepBuild.stair(Blocks.SPRUCE_STAIRS, Direction.WEST, true));
            }
        }
        p.set(SLED_X, TOP + 2, SLED_Z, Blocks.RED_CARPET);
    }
}
