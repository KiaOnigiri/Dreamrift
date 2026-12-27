package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.deep.block.DeepBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CandleBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.Direction;

/**
 * What there is about the windows of the houses down there: a hood over them and a sill under them, shutters, a box in which weed or coral grows, a candle, a curtain. Every house has its own way with its
 * windows, and every window its own luck: here a shutter stands ajar, there one has slipped off its hinge.
 */
final class Windows {
    /** Shutters and thin boards; a surround of stone; a box with something growing in it; boards under the window; a small roof over it. */
    static final int SHUTTERS = 0, STONE = 1, BOX = 2, BOARDS = 3, CANOPY = 4, WAYS = 5;
    private static final Block[] CORALS = {Blocks.BRAIN_CORAL_FAN, Blocks.TUBE_CORAL_FAN, Blocks.HORN_CORAL_FAN, Blocks.FIRE_CORAL_FAN, Blocks.BUBBLE_CORAL_FAN};
    private static final Block[] POTS = {Blocks.POTTED_FERN, Blocks.POTTED_BLUE_ORCHID, Blocks.POTTED_AZALEA_BUSH, Blocks.POTTED_WHITE_TULIP};

    private Windows() {
    }

    /** Of what the hoods and the sills of a house are, of what its small roofs, of what the surround of its windows, and of what wood its shutters. */
    record Trim(Block slab, Block stair, Block roof, Block frame, Block shutter) {
    }

    /** An opening in a wall: its first and lowest block, which way is out, how wide and how high it is, and whether the ground is right under its sill. It goes on from there to the east, or to the south. */
    static final class Opening {
        private final DeepBuild.Pen p;
        private final int x, y, z, wide, high;
        private final Direction out, on;
        private final boolean low;

        Opening(DeepBuild.Pen p, int x, int y, int z, Direction out, int wide, int high, boolean low) {
            this.p = p;
            this.low = low;
            this.x = x;
            this.y = y;
            this.z = z;
            this.out = out;
            this.on = out.getAxis() == Direction.Axis.Z ? Direction.EAST : Direction.SOUTH;
            this.wide = wide;
            this.high = high;
        }

        private BlockState look(int i, int up, int before) {
            return this.p.known(this.x + this.on.getOffsetX() * i + this.out.getOffsetX() * before, this.y + up, this.z + this.on.getOffsetZ() * i + this.out.getOffsetZ() * before);
        }

        private void put(int i, int up, int before, BlockState s) {
            this.p.set(this.x + this.on.getOffsetX() * i + this.out.getOffsetX() * before, this.y + up, this.z + this.on.getOffsetZ() * i + this.out.getOffsetZ() * before, s);
        }

        /** Before the wall, and only where there is nothing yet. */
        private boolean hang(int i, int up, BlockState s) {
            if (!this.look(i, up, 1).isAir() || this.low && up < -1) {
                return false;
            }
            this.put(i, up, 1, s);
            return true;
        }

        private boolean lit(int i, int up) {
            return this.look(i, up, 0).isOf(DeepThings.WINDOW);
        }

        private boolean pane(int i, int up) {
            return this.lit(i, up) || this.look(i, up, 0).isOf(Blocks.GRAY_STAINED_GLASS);
        }
    }

    /** Half of a curtain on either side, where a lamp burns behind it. */
    static void curtain(Opening w, int cloth) {
        for (int end = 0; end < 2; end++) {
            int i = end == 0 ? 0 : w.wide - 1;
            if (end == 1 && w.wide == 1) {
                return;
            }
            for (int up = 0; up < w.high; up++) {
                if (w.lit(i, up)) {
                    w.put(i, up, 0, DeepThings.WINDOW.getDefaultState().with(DeepBlocks.Window.CLOTH, cloth).with(DeepBlocks.Window.SIDE, end == 0 ? w.on.getOpposite() : w.on)
                        .with(DeepBlocks.Window.HALF, up == w.high - 1 ? BlockHalf.TOP : BlockHalf.BOTTOM));
                }
            }
        }
    }

    /** A board that lies: right under a window, or right over it. */
    private static BlockState board(Block wood, Direction out, boolean top) {
        return wood.getDefaultState().with(TrapdoorBlock.FACING, out).with(TrapdoorBlock.HALF, top ? BlockHalf.TOP : BlockHalf.BOTTOM);
    }

    /** A board that stands, with its back to the side it leans at. */
    private static BlockState leaf(Block wood, Direction faces, boolean upper) {
        return wood.getDefaultState().with(TrapdoorBlock.FACING, faces).with(TrapdoorBlock.OPEN, true).with(TrapdoorBlock.HALF, upper ? BlockHalf.TOP : BlockHalf.BOTTOM);
    }

    /** One shutter, beside the window (at one end of it: -1, or how wide it is). Most are thrown open; some are ajar, some have slipped or have lost their lower half. */
    static void shutter(Opening w, Block wood, int i, long luck) {
        int how = (int)Math.floorMod(luck, 12L);
        Direction ajar = i < 0 ? w.on.getOpposite() : w.on;
        if (how == 11) {
            return;
        }
        // (it is one board, however high: if there is something in its way anywhere, it is not there)
        int from = how == 9 && w.look(i, -1, 1).isAir() ? -1 : 0;
        for (int up = from; up < w.high + from; up++) {
            if (!w.look(i, up, 1).isAir() || w.look(i, up, 0).isAir() || w.pane(i, up)) {
                return;
            }
        }
        for (int up = from + (how == 10 && w.high > 1 ? 1 : 0); up < w.high + from; up++) {
            w.hang(i, up, leaf(wood, how == 7 || how == 8 && up == from ? ajar : w.out, up > from));
        }
    }

    /** Something on the sill, before this pane: a candle, a pot, a coral. */
    private static void thing(Opening w, int i, long luck) {
        BlockState under = w.look(i, -1, 1);
        if (under.isAir() || !w.look(i, 0, 1).isAir()) {
            return;
        }
        switch ((int)Math.floorMod(luck, 7L)) {
            case 0, 1, 2 -> w.hang(i, 0, Blocks.CANDLE.getDefaultState().with(CandleBlock.CANDLES, 1 + (int)Math.floorMod(luck >> 5, 3L)).with(CandleBlock.LIT, true));
            case 3, 4 -> w.hang(i, 0, POTS[(int)Math.floorMod(luck >> 5, (long)POTS.length)].getDefaultState());
            default -> w.hang(i, 0, coral(luck >> 5));
        }
    }

    private static BlockState coral(long luck) {
        return CORALS[(int)Math.floorMod(luck, (long)CORALS.length)].getDefaultState().with(Properties.WATERLOGGED, false);
    }

    private static BlockState weed() {
        return DeepThings.GRASS.getDefaultState().with(DeepBlocks.Grass.AGE, 3);
    }

    /** All that is about one window, in the way of the house. */
    static void dress(Opening w, Trim t, int way, long luck) {
        // where no lamp burns, somebody may have shut the shutters
        if (way != STONE && (luck & 1) == 0) {
            for (int i = 0; i < w.wide; i++) {
                if (w.look(i, 0, 0).isOf(Blocks.GRAY_STAINED_GLASS)) {
                    for (int up = 0; up < w.high; up++) {
                        w.hang(i, up, leaf(t.shutter, w.out, up > 0));
                    }
                }
            }
        }
        switch (way) {
            case STONE -> {
                // stone about it, let into the wall; a cornice over it, a ledge under it
                for (int i = -1; i <= w.wide; i++) {
                    for (int up = 0; up <= w.high; up++) {
                        BlockState s = w.look(i, up, 0);
                        if ((i < 0 || i == w.wide || up == w.high) && !w.pane(i, up) && !s.isAir() && !s.hasBlockEntity() && !(s.getBlock() instanceof net.minecraft.block.DoorBlock)) {
                            w.put(i, up, 0, t.frame.getDefaultState());
                        }
                    }
                }
                ledges(w, t);
            }
            case BOX -> {
                for (int i = 0; i < w.wide; i++) {
                    w.hang(i, w.high, board(t.shutter, w.out, false));
                    if (w.hang(i, -1, DeepBuild.slab(t.slab, true))) {
                        long l = luck >> 9 + i * 3;
                        w.hang(i, 0, (l & 3) == 0 ? POTS[(int)(l >> 2 & 3)].getDefaultState() : (l & 3) == 1 ? weed() : coral(l >> 2 & 0xFFFF));
                        // here and there a ribbon has grown over the edge
                        if ((l >> 4 & 3) == 0) {
                            w.hang(i, -2, DeepThings.RIBBON.getDefaultState());
                        }
                    }
                }
                shutter(w, t.shutter, -1, luck >> 20);
                shutter(w, t.shutter, w.wide, luck >> 27);
            }
            case BOARDS -> {
                for (int i = 0; i < w.wide; i++) {
                    w.hang(i, w.high, DeepBuild.slab(t.slab, false));
                    w.hang(i, -1, leaf(t.shutter, w.out, true));
                }
                shutter(w, t.shutter, -1, luck >> 20);
                shutter(w, t.shutter, w.wide, luck >> 27);
            }
            case CANOPY -> {
                for (int i = 0; i < w.wide; i++) {
                    w.hang(i, w.high, DeepBuild.stair(t.roof, w.out.getOpposite(), false));
                    w.hang(i, -1, board(t.shutter, w.out, true));
                }
                thing(w, (int)Math.floorMod(luck >> 13, (long)w.wide), luck >> 31);
                if (w.wide > 3) {
                    thing(w, (int)Math.floorMod(luck >> 17, (long)w.wide), luck >> 37);
                }
            }
            default -> {
                for (int i = 0; i < w.wide; i++) {
                    w.hang(i, w.high, board(t.shutter, w.out, false));
                    w.hang(i, -1, board(t.shutter, w.out, true));
                }
                shutter(w, t.shutter, -1, luck >> 20);
                shutter(w, t.shutter, w.wide, luck >> 27);
            }
        }
        if (way != BOX && way != CANOPY && way != BOARDS && (luck >> 3 & 3) == 0) {
            thing(w, (int)Math.floorMod(luck >> 13, (long)w.wide), luck >> 31);
        }
    }

    /** A cornice over a window and a ledge under it, of stone. */
    static void ledges(Opening w, Trim t) {
        for (int i = 0; i < w.wide; i++) {
            w.hang(i, w.high, DeepBuild.stair(t.stair, w.out.getOpposite(), true));
            w.hang(i, -1, DeepBuild.slab(t.slab, true));
        }
    }

    /** A board over a window, where there is room for one, and under it a shelf or another board. */
    static void sills(Opening w, Trim t, boolean shelf) {
        for (int i = 0; i < w.wide; i++) {
            w.hang(i, w.high, board(t.shutter, w.out, false));
            w.hang(i, -1, shelf ? DeepBuild.slab(t.slab, true) : board(t.shutter, w.out, true));
        }
    }

    /** This stands on the sill. */
    static void stands(Opening w, int i, BlockState what) {
        w.hang(i, 0, what);
    }

    /** A ribbon has grown over the edge of the sill. */
    static void trails(Opening w, int i) {
        w.hang(i, -2, DeepThings.RIBBON.getDefaultState());
    }

    /** The windows at the back of a house: a board over them and one under them, and seldom anything else. */
    static void plain(Opening w, Trim t, long luck) {
        for (int i = 0; i < w.wide; i++) {
            w.hang(i, w.high, board(t.shutter, w.out, false));
            w.hang(i, -1, board(t.shutter, w.out, true));
        }
        if ((luck & 7) == 0) {
            thing(w, 0, luck >> 5);
        }
    }

    /** A small window high in a gable: four stones about it, let into the wall. */
    static void ring(Opening w, Block frame) {
        for (int[] at : new int[][]{{-1, 0}, {1, 0}, {0, -1}, {0, 1}}) {
            BlockState s = w.look(at[0], at[1], 0);
            if (!s.isAir() && !w.pane(at[0], at[1])) {
                w.put(at[0], at[1], 0, frame.getDefaultState());
            }
        }
    }

    /** Snow of letters on whatever sticks out from the wall about a window. */
    static void snow(Opening w) {
        for (int i = -1; i <= w.wide; i++) {
            for (int up : new int[]{0, w.high + 1}) {
                BlockState under = w.look(i, up - 1, 1);
                if (w.look(i, up, 1).isAir() && (under.getBlock() instanceof net.minecraft.block.SlabBlock || under.getBlock() instanceof TrapdoorBlock && !under.get(TrapdoorBlock.OPEN))) {
                    w.put(i, up, 1, DeepThings.DRIFT_LAYER.getDefaultState().with(Properties.LAYERS, 1));
                }
            }
        }
    }
}
