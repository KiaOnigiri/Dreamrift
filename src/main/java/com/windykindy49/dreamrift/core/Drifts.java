package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.world.Build;
import com.windykindy49.dreamrift.world.Build.Sketch;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CandleBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/**
 * The drift of a dream: small things that hang in the air about it, well over the islands or well under them. A lamp under a puff
 * of cloud, a door that leads nowhere, a chair and a table, a pile of books with a candle on it, a rock in crystal, a cloud, a
 * piece of a stair, a window in its frame, a flower in a pot, a string of lanterns, a ring of candles, a shard of moon glass.
 * Which of them a dream has, how many and where is drawn anew for every dream.
 *
 * <p>They are only to be looked at, and for one who flies to come to. None hangs at the height one walks at, where a way might be
 * laid later, and none where anything already is; nothing of the dream counts on them, and no dream to gather hangs by one.
 */
public final class Drifts {
    static final int KINDS = 12, OVER = 10, UNDER = 9;
    /** Where the blocks of the drift last hung lie: kept for whoever wants to look at it, and written anew with every dream. */
    public static final java.util.List<BlockPos> LAST = new java.util.concurrent.CopyOnWriteArrayList<>();
    public static volatile int lastHung;

    private Drifts() {
    }

    private static BlockState lantern(boolean hanging) {
        return Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, hanging);
    }

    private static BlockState candle(Random random) {
        return Blocks.WHITE_CANDLE.getDefaultState().with(CandleBlock.CANDLES, 1 + random.nextInt(3)).with(CandleBlock.LIT, true);
    }

    /** One of them, drawn about its nought: nothing of it reaches more than three blocks to any side, or lower than four under it. */
    public static Sketch draw(int kind, Random random) {
        Sketch s = new Sketch();
        BlockState wool = ModBlocks.CLOUD_WOOL.getDefaultState(), stone = ModBlocks.DREAMSTONE.getDefaultState();
        Direction face = Direction.fromHorizontal(random.nextInt(4));
        switch (kind) {
            case 0 -> {
                // a lamp under a puff of cloud
                s.set(0, 0, 0, wool).set(1, 0, 0, wool).set(0, 0, 1, wool).set(0, -1, 0, Blocks.CHAIN.getDefaultState()).set(0, -2, 0, lantern(true));
            }
            case 1 -> {
                // a door that leads nowhere, on its own step
                s.set(0, 0, 0, stone).set(1, 0, 0, Build.slab(Blocks.QUARTZ_SLAB, true)).set(-1, 0, 0, Build.slab(Blocks.QUARTZ_SLAB, true));
                BlockState door = Blocks.BIRCH_DOOR.getDefaultState().with(DoorBlock.FACING, Direction.SOUTH);
                s.set(0, 1, 0, door.with(DoorBlock.HALF, DoubleBlockHalf.LOWER)).set(0, 2, 0, door.with(DoorBlock.HALF, DoubleBlockHalf.UPPER));
            }
            case 2 -> {
                // a chair and a table
                for (int x = -1; x <= 1; x++) {
                    s.set(x, 0, 0, stone);
                }
                s.set(-1, 1, 0, Build.stair(Blocks.BIRCH_STAIRS, Direction.WEST, false)).set(1, 1, 0, Blocks.BIRCH_FENCE.getDefaultState()).set(1, 2, 0, Blocks.BIRCH_PRESSURE_PLATE.getDefaultState());
            }
            case 3 -> {
                // books, and a candle on them
                int high = 1 + random.nextInt(3);
                s.post(0, 0, 0, high, Blocks.BOOKSHELF.getDefaultState()).set(0, high, 0, candle(random));
            }
            case 4 -> {
                // a rock in crystal
                s.set(0, 0, 0, stone).set(1, 0, 0, stone).set(0, 0, 1, Blocks.AMETHYST_BLOCK.getDefaultState()).set(0, -1, 0, stone);
                s.set(0, 1, 0, Blocks.AMETHYST_CLUSTER.getDefaultState()).set(1, 1, 0, Blocks.MEDIUM_AMETHYST_BUD.getDefaultState());
                s.set(0, -2, 0, Blocks.AMETHYST_CLUSTER.getDefaultState().with(Properties.FACING, Direction.DOWN));
            }
            case 5 -> {
                // a cloud
                for (int n = 0, count = 5 + random.nextInt(5); n < count; n++) {
                    s.set(random.nextInt(4) - 1, random.nextInt(2), random.nextInt(3) - 1, wool);
                }
                s.set(0, 0, 0, wool);
            }
            case 6 -> {
                // a piece of a stair, three steps of it
                for (int k = 0; k < 3; k++) {
                    s.set(0, k, k - 1, Build.stair(Blocks.QUARTZ_STAIRS, Direction.SOUTH, false));
                    if (k > 0) {
                        s.set(0, k - 1, k - 1, Build.stair(Blocks.QUARTZ_STAIRS, Direction.NORTH, true));
                    }
                }
            }
            case 7 -> {
                // a window in its frame, and nothing round it
                for (int y = 0; y <= 2; y++) {
                    for (int x = -1; x <= 1; x++) {
                        s.set(x, y, 0, x == 0 && y == 1 ? Blocks.GLASS_PANE.getDefaultState() : ModBlocks.SLEEP_PLANKS.getDefaultState());
                    }
                }
            }
            case 8 -> {
                // a flower in a pot
                s.set(0, 0, 0, Blocks.CALCITE.getDefaultState()).set(0, 1, 0, (random.nextBoolean() ? Blocks.POTTED_ALLIUM : random.nextBoolean() ? Blocks.POTTED_BLUE_ORCHID : Blocks.POTTED_WHITE_TULIP).getDefaultState());
            }
            case 9 -> {
                // a string of lanterns under a strip of cloud
                for (int x = -1; x <= 1; x++) {
                    int low = 1 + random.nextInt(2);
                    s.set(x, 0, 0, wool);
                    for (int y = 1; y < low; y++) {
                        s.set(x, -y, 0, Blocks.CHAIN.getDefaultState());
                    }
                    s.set(x, -low, 0, lantern(true));
                }
            }
            case 10 -> {
                // a ring of candles about a crystal
                s.set(0, 0, 0, stone).set(0, 1, 0, Blocks.AMETHYST_CLUSTER.getDefaultState());
                for (Direction d : Direction.Type.HORIZONTAL) {
                    s.set(d.getOffsetX(), 0, d.getOffsetZ(), stone).set(d.getOffsetX(), 1, d.getOffsetZ(), candle(random));
                }
            }
            default -> {
                // a shard of moon glass
                int high = 2 + random.nextInt(2);
                s.post(0, 0, 0, high, ModBlocks.MOON_GLASS.getDefaultState());
                if (random.nextBoolean()) {
                    s.set(1, 0, 0, ModBlocks.MOON_GLASS.getDefaultState());
                }
            }
        }
        return s.join().turned(face);
    }

    /**
     * Hangs the drift of a dream about its middle, out to {@code reach} blocks from it: each thing at least {@link #OVER} blocks over
     * the middle or {@link #UNDER} under it, in a place that is all air. What it lays is written down with the rest of the dream, to
     * be cleared with it. Gives back how many it hung.
     */
    static int scatter(DreamWorld.Plan plan, BlockPos o, long seed, int reach) {
        Random random = new Random(seed ^ 0x6472696674L);
        int want = 6 + random.nextInt(5), hung = 0;
        java.util.List<BlockPos> laid = new java.util.ArrayList<>();
        for (int tries = 0; hung < want && tries < want * 8; tries++) {
            double a = random.nextDouble() * Math.PI * 2.0, far = 7.0 + random.nextDouble() * (reach - 7.0);
            int dy = random.nextInt(5) < 3 ? OVER + random.nextInt(9) : -UNDER - random.nextInt(8);
            BlockPos at = o.add((int)Math.round(Math.cos(a) * far), dy, (int)Math.round(Math.sin(a) * far));
            Sketch thing = draw(random.nextInt(KINDS), random);
            boolean free = true;
            for (BlockPos p : BlockPos.iterate(at.add(-4, -5, -4), at.add(4, 5, 4))) {
                if (!plan.world.getBlockState(p).isAir()) {
                    free = false;
                    break;
                }
            }
            if (!free) {
                continue;
            }
            thing.each((p, state) -> {
                plan.set(at.add(p), state);
                laid.add(at.add(p));
            });
            plan.box(at.add(-3, -4, -3), at.add(3, 4, 3));
            hung++;
        }
        LAST.clear();
        LAST.addAll(laid);
        lastHung = hung;
        return hung;
    }
}
