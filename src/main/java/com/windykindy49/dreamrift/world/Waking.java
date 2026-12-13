package com.windykindy49.dreamrift.world;

import com.windykindy49.dreamrift.block.StoneBedBlock;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.world.Build.Sketch;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LanternBlock;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;

/**
 * The small places of the waking world, drawn: the old well, the ring of standing stones, the thin place, the lawn of moths. Each is
 * drawn in the measure of its piece: (0, 0, 0) is the corner of its ground, y 0 the ground itself, y 1 the first air over it.
 */
public final class Waking {
    private Waking() {
    }

    private static BlockState cobble(Random random) {
        return (random.nextInt(3) == 0 ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE).getDefaultState();
    }

    private static BlockState brick(Random random) {
        int k = random.nextInt(6);
        return (k == 0 ? Blocks.CRACKED_STONE_BRICKS : k < 3 ? Blocks.MOSSY_STONE_BRICKS : Blocks.STONE_BRICKS).getDefaultState();
    }

    /**
     * The old well: a round of worn paving, a carved rim about a shaft of water four deep, four posts, and a pointed roof of old
     * boards with a corner fallen in; the chain still hangs from the ridge. The water is at (3, -3..0, 3), as the well expects.
     */
    public static Sketch well(long seed) {
        Sketch s = new Sketch();
        Random random = Random.create(seed);
        for (int z = 0; z <= 6; z++) {
            for (int x = 0; x <= 6; x++) {
                if (Build.round(x - 3, z - 3, 3)) {
                    s.set(x, 0, z, (x + z) % 3 == 0 ? Blocks.MOSS_BLOCK.getDefaultState() : cobble(random));
                }
            }
        }
        for (int y = -3; y <= 0; y++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int dx = -1; dx <= 1; dx++) {
                    s.set(3 + dx, y, 3 + dz, dx == 0 && dz == 0 ? Blocks.WATER.getDefaultState() : Blocks.MOSSY_COBBLESTONE.getDefaultState());
                }
            }
        }
        s.set(3, -4, 3, Blocks.MOSSY_COBBLESTONE);
        // the rim: stone at the corners, and between them steps cut so that one leans over the water
        for (Direction d : Direction.Type.HORIZONTAL) {
            s.set(3 + d.getOffsetX(), 1, 3 + d.getOffsetZ(), Build.stair(random.nextInt(3) == 0 ? Blocks.MOSSY_STONE_BRICK_STAIRS : Blocks.STONE_BRICK_STAIRS, d, false));
        }
        int fallen = random.nextInt(4);
        int[][] posts = {{2, 2}, {4, 2}, {4, 4}, {2, 4}};
        for (int i = 0; i < 4; i++) {
            s.set(posts[i][0], 1, posts[i][1], Blocks.MOSSY_STONE_BRICKS);
            for (int y = 2; y <= (i == fallen ? 2 : 3); y++) {
                s.set(posts[i][0], y, posts[i][1], Blocks.SPRUCE_FENCE);
            }
        }
        // the roof: two rounds of boards rising to a ridge; over the fallen post a quarter of it is gone
        int fx = posts[fallen][0] - 3, fz = posts[fallen][1] - 3;
        for (int ring = 2; ring >= 1; ring--) {
            int y = 6 - ring;
            for (int dz = -ring; dz <= ring; dz++) {
                for (int dx = -ring; dx <= ring; dx++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != ring) {
                        continue;
                    }
                    boolean gone = dx * fx > 0 && dz * fz > 0 || (dx * fx > 0 || dz * fz > 0) && dx * fx >= 0 && dz * fz >= 0 && random.nextInt(3) == 0;
                    if (gone) {
                        continue;
                    }
                    Direction up = Math.abs(dx) == ring && Math.abs(dz) == ring ? null : Math.abs(dx) == ring ? (dx > 0 ? Direction.WEST : Direction.EAST) : dz > 0 ? Direction.NORTH : Direction.SOUTH;
                    s.set(3 + dx, y, 3 + dz, up == null ? Build.slab(Blocks.SPRUCE_SLAB, false) : Build.stair(Blocks.SPRUCE_STAIRS, up, false));
                }
            }
        }
        s.set(3, 6, 3, Build.slab(Blocks.DARK_OAK_SLAB, false));
        s.set(3, 5, 3, Blocks.SPRUCE_PLANKS);
        s.set(3, 4, 3, Blocks.SPRUCE_FENCE);
        s.set(3, 3, 3, Blocks.CHAIN);
        // what has grown about it
        s.set(1, 1, 5, Blocks.FERN);
        s.set(5, 1, 1, Blocks.LILY_OF_THE_VALLEY);
        s.set(1, 1, 2, Blocks.MOSS_CARPET);
        s.set(5, 1, 4, Blocks.MOSS_CARPET);
        s.set(3, 1, 0, Blocks.MOSS_CARPET);
        return s.join();
    }

    private static void stone(Sketch s, Random random, int x, int z, int height) {
        for (int y = 1; y <= height; y++) {
            int k = y == 1 ? 4 : random.nextInt(5);
            s.set(x, y, z, (k == 0 ? Blocks.MOSSY_COBBLESTONE : k == 1 ? Blocks.COBBLESTONE : Blocks.ANDESITE).getDefaultState());
        }
    }

    /**
     * The ring of standing stones: four gates of two stones and a lintel, to the four winds, and between them four stones that stand
     * alone, one of them fallen. In the middle a round of old paving and the couch, at (7, 1, 7) and (7, 1, 8), with a lamp at its head.
     */
    public static Sketch circle(long seed) {
        Sketch s = new Sketch();
        Random random = Random.create(seed);
        for (int z = 0; z <= 14; z++) {
            for (int x = 0; x <= 14; x++) {
                double r = Math.sqrt((x - 7) * (x - 7) + (z - 7) * (z - 7));
                if (r > 7.3) {
                    continue;
                }
                int k = random.nextInt(8);
                boolean spoke = (x == 7 || z == 7) && r > 2.5 && r < 5.5;
                s.set(x, 0, z, r < 2.5 ? brick(random) : spoke && k < 6 ? cobble(random) : (k < 3 ? Blocks.COARSE_DIRT : k < 5 ? Blocks.GRAVEL : k < 6 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK).getDefaultState());
            }
        }
        s.set(7, 0, 7, Blocks.CHISELED_STONE_BRICKS);
        // the gates
        for (Direction d : Direction.Type.HORIZONTAL) {
            Direction side = d.rotateYClockwise();
            int gx = 7 + d.getOffsetX() * 6, gz = 7 + d.getOffsetZ() * 6;
            int high = 3 + random.nextInt(2);
            for (int w = -1; w <= 1; w += 2) {
                stone(s, random, gx + side.getOffsetX() * w, gz + side.getOffsetZ() * w, high);
            }
            boolean whole = random.nextInt(4) != 0;
            for (int w = -2; w <= 2; w++) {
                int x = gx + side.getOffsetX() * w, z = gz + side.getOffsetZ() * w;
                if (Math.abs(w) == 2) {
                    // the lintel reaches a little past its stones, cut away underneath
                    if (whole) {
                        s.set(x, high + 1, z, Build.stair(Blocks.ANDESITE_STAIRS, w > 0 ? side.getOpposite() : side, true));
                    }
                } else if (whole || w != 0) {
                    s.set(x, high + 1, z, w == 0 ? Blocks.CHISELED_STONE_BRICKS.getDefaultState() : Blocks.POLISHED_ANDESITE.getDefaultState());
                }
            }
        }
        // the four that stand alone; one has fallen outward and lies in three pieces
        int down = random.nextInt(4);
        for (int i = 0; i < 4; i++) {
            int sx = i == 0 || i == 3 ? 1 : -1, sz = i < 2 ? 1 : -1;
            int x = 7 + sx * 4, z = 7 + sz * 4;
            if (i == down) {
                s.set(x, 1, z, Blocks.ANDESITE);
                s.set(x + sx, 1, z + sz, Blocks.MOSSY_COBBLESTONE);
                s.set(x + sx * 2, 1, z + sz, Build.slab(Blocks.ANDESITE_SLAB, false));
                s.set(x, 2, z, Blocks.MOSS_CARPET);
                continue;
            }
            int high = 3 + random.nextInt(3);
            stone(s, random, x, z, high);
            s.set(x, high + 1, z, random.nextBoolean() ? Blocks.ANDESITE_WALL.getDefaultState() : Build.slab(Blocks.ANDESITE_SLAB, false));
            // a foot against its outer side
            s.set(x + sx, 1, z, Build.stair(Blocks.ANDESITE_STAIRS, sx > 0 ? Direction.WEST : Direction.EAST, false));
        }
        s.set(7, 1, 7, ModBlocks.STONE_BED.getDefaultState().with(StoneBedBlock.FACING, Direction.SOUTH));
        s.set(7, 1, 8, ModBlocks.STONE_BED.getDefaultState().with(StoneBedBlock.FACING, Direction.SOUTH));
        s.set(7, 1, 5, Blocks.SOUL_LANTERN.getDefaultState().with(LanternBlock.HANGING, false));
        return s.join();
    }

    /**
     * A thin place: a ring of pale stone in the grass with crystal in it, three shards standing at its rim, and over its middle pieces
     * of the same stone that do not lie on anything.
     */
    public static Sketch thin(long seed) {
        Sketch s = new Sketch();
        Random random = Random.create(seed);
        for (int z = 0; z <= 8; z++) {
            for (int x = 0; x <= 8; x++) {
                double r = Math.sqrt((x - 4) * (x - 4) + (z - 4) * (z - 4));
                if (r > 4.3) {
                    continue;
                }
                boolean ring = r >= 2.6 && r <= 3.6;
                s.set(x, 0, z, (ring ? (random.nextInt(4) == 0 ? Blocks.AMETHYST_BLOCK : Blocks.CALCITE) : r < 1.2 ? Blocks.SMOOTH_BASALT : Blocks.GRASS_BLOCK).getDefaultState());
            }
        }
        int tall = random.nextInt(3);
        int[][] shards = {{4, 1}, {7, 4}, {1, 5}};
        for (int i = 0; i < 3; i++) {
            int x = shards[i][0], z = shards[i][1], high = i == tall ? 3 : 1 + random.nextInt(2);
            s.set(x, 0, z, Blocks.AMETHYST_BLOCK);
            for (int y = 1; y <= high; y++) {
                s.set(x, y, z, y == high && high > 1 ? Blocks.AMETHYST_BLOCK.getDefaultState() : Blocks.CALCITE.getDefaultState());
            }
            s.set(x, high + 1, z, Blocks.AMETHYST_CLUSTER);
        }
        // what hangs over the middle
        s.set(4, 5, 4, Blocks.CALCITE);
        s.set(4, 4, 4, Blocks.AMETHYST_CLUSTER.getDefaultState().with(Properties.FACING, Direction.DOWN));
        s.set(4, 6, 4, Blocks.AMETHYST_CLUSTER);
        int a = random.nextInt(4);
        Direction d = Direction.fromHorizontal(a), e = d.rotateYClockwise();
        s.set(4 + d.getOffsetX() * 2, 4, 4 + d.getOffsetZ() * 2, Blocks.CALCITE);
        s.set(4 + d.getOffsetX() * 2, 3, 4 + d.getOffsetZ() * 2, Blocks.MEDIUM_AMETHYST_BUD.getDefaultState().with(Properties.FACING, Direction.DOWN));
        s.set(4 - d.getOffsetX() + e.getOffsetX() * 2, 3, 4 - d.getOffsetZ() + e.getOffsetZ() * 2, Blocks.AMETHYST_BLOCK);
        s.set(4 - d.getOffsetX() + e.getOffsetX() * 2, 4, 4 - d.getOffsetZ() + e.getOffsetZ() * 2, Blocks.SMALL_AMETHYST_BUD);
        return s.join();
    }

    /**
     * The lawn of moths: a round lawn with a ring of white flowers, a pale stone in its middle; about its rim azaleas in flower, a
     * birch long fallen, and stones the moss has taken.
     */
    public static Sketch glade(long seed) {
        Sketch s = new Sketch();
        Random random = Random.create(seed);
        Block[] white = {Blocks.LILY_OF_THE_VALLEY, Blocks.OXEYE_DAISY, Blocks.WHITE_TULIP, Blocks.AZURE_BLUET};
        for (int z = 0; z <= 12; z++) {
            for (int x = 0; x <= 12; x++) {
                double r = Math.sqrt((x - 6) * (x - 6) + (z - 6) * (z - 6));
                if (r > 6.3) {
                    continue;
                }
                s.set(x, 0, z, r < 1.6 ? Blocks.MOSS_BLOCK.getDefaultState() : Blocks.GRASS_BLOCK.getDefaultState());
                if (r >= 4.4 && r <= 5.6) {
                    s.set(x, 1, z, white[random.nextInt(white.length)]);
                } else if (r < 1.6 && (x != 6 || z != 6)) {
                    if (random.nextBoolean()) {
                        s.set(x, 1, z, Blocks.WHITE_TULIP);
                    }
                } else if (r < 4.0 && random.nextInt(9) == 0) {
                    s.set(x, 1, z, Blocks.GRASS);
                }
            }
        }
        s.set(6, 0, 6, Blocks.CALCITE);
        // about the rim, each in its own quarter
        int turn = random.nextInt(4);
        int[][] quarter = {{10, 10}, {2, 10}, {2, 2}, {10, 2}};
        int[] azalea = quarter[turn], birch = quarter[(turn + 1) & 3], rock = quarter[(turn + 2) & 3], bush = quarter[(turn + 3) & 3];
        s.set(azalea[0], 0, azalea[1], Blocks.ROOTED_DIRT);
        s.set(azalea[0], 1, azalea[1], Blocks.FLOWERING_AZALEA);
        s.set(bush[0], 0, bush[1], Blocks.ROOTED_DIRT);
        s.set(bush[0], 1, bush[1], Blocks.AZALEA);
        boolean along = random.nextBoolean();
        for (int k = -1; k <= 1; k++) {
            int x = birch[0] + (along ? k : 0), z = birch[1] + (along ? 0 : k);
            if (Build.round(x - 6, z - 6, 6)) {
                s.set(x, 1, z, Blocks.BIRCH_LOG.getDefaultState().with(Properties.AXIS, along ? Direction.Axis.X : Direction.Axis.Z));
                if (k == 0) {
                    s.set(x, 2, z, Blocks.MOSS_CARPET);
                }
            }
        }
        s.set(rock[0], 1, rock[1], Blocks.MOSSY_COBBLESTONE);
        s.set(rock[0], 2, rock[1], Blocks.MOSS_CARPET);
        s.set(rock[0] + (rock[0] < 6 ? 1 : -1), 1, rock[1], Blocks.MOSS_BLOCK);
        s.set(rock[0], 1, rock[1] + (rock[1] < 6 ? 1 : -1), Blocks.MOSS_CARPET);
        return s.join();
    }

    // ------------------------------------------------------------------------------------------------ what lies about a place

    /**
     * One small thing that lies about a place: where, counted from the corner of the ground about the place, whether it has to stand
     * on earth (a flower does, a stone does not), and what it is from the ground up.
     */
    public record Lies(int x, int z, boolean rooted, BlockState... column) {
    }

    private static BlockState candles(Random random, boolean lit) {
        return Blocks.WHITE_CANDLE.getDefaultState().with(net.minecraft.block.CandleBlock.CANDLES, 1 + random.nextInt(3)).with(net.minecraft.block.CandleBlock.LIT, lit);
    }

    /**
     * The small things about a place, each on a spot of its own in the band of ground round it: the place itself, {@code margin} in
     * from every side, is left alone. Every place has its own: flowers and mossed stones about the lawn of moths, a cauldron and old
     * wall stones about the well, lesser stones and candles about the circle, pale stone and crystal about a thin place, lamp posts,
     * rubble and what was left behind about the abode. How many there are and where they lie is drawn from the place's own number.
     */
    public static java.util.List<Lies> around(String kind, long seed, int wide, int deep, int margin) {
        java.util.List<Lies> out = new java.util.ArrayList<>();
        Random random = Random.create(seed ^ 0x61726F756E64L);
        int count = switch (kind) {
            case "moon_glade" -> 7 + random.nextInt(4);
            case "sleepy_well" -> 5 + random.nextInt(3);
            case "dreamers_circle" -> 6 + random.nextInt(4);
            case "thin_place" -> 5 + random.nextInt(3);
            case "abode" -> 16 + random.nextInt(6);
            default -> 0;
        };
        java.util.Set<Long> taken = new java.util.HashSet<>();
        Block[] white = {Blocks.LILY_OF_THE_VALLEY, Blocks.OXEYE_DAISY, Blocks.WHITE_TULIP, Blocks.AZURE_BLUET};
        for (int n = 0, tries = 0; n < count && tries < count * 12; tries++) {
            int x = random.nextInt(wide), z = random.nextInt(deep), what = random.nextInt(8);
            boolean inside = x >= margin - 1 && x < wide - margin + 1 && z >= margin - 1 && z < deep - margin + 1;
            boolean free = !inside;
            for (int dz = -1; dz <= 1 && free; dz++) {
                for (int dx = -1; dx <= 1 && free; dx++) {
                    free = !taken.contains(net.minecraft.util.math.ChunkPos.toLong(x + dx, z + dz));
                }
            }
            if (!free) {
                continue;
            }
            n++;
            taken.add(net.minecraft.util.math.ChunkPos.toLong(x, z));
            // a second thing beside the first, where the thing is a pair: it takes the next spot towards the place
            int bx = x + (x < wide / 2 ? 1 : -1), bz = z;
            switch (kind) {
                case "moon_glade" -> {
                    switch (what) {
                        case 0, 1, 2 -> out.add(new Lies(x, z, true, white[random.nextInt(white.length)].getDefaultState()));
                        case 3 -> {
                            out.add(new Lies(x, z, false, Blocks.MOSSY_COBBLESTONE.getDefaultState(), Blocks.MOSS_CARPET.getDefaultState()));
                            out.add(new Lies(bx, bz, true, Blocks.MOSS_CARPET.getDefaultState()));
                        }
                        case 4 -> out.add(new Lies(x, z, false, Blocks.BIRCH_LOG.getDefaultState(), Blocks.MOSS_CARPET.getDefaultState()));
                        case 5 -> out.add(new Lies(x, z, true, Blocks.FERN.getDefaultState()));
                        case 6 -> out.add(new Lies(x, z, true, (random.nextBoolean() ? Blocks.AZALEA : Blocks.FLOWERING_AZALEA).getDefaultState()));
                        default -> out.add(new Lies(x, z, false, Blocks.MOSS_BLOCK.getDefaultState()));
                    }
                }
                case "sleepy_well" -> {
                    switch (what) {
                        case 0, 1 -> {
                            out.add(new Lies(x, z, false, cobble(random)));
                            out.add(new Lies(bx, bz, false, Build.slab(Blocks.COBBLESTONE_SLAB, false)));
                        }
                        case 2 -> out.add(new Lies(x, z, false, Blocks.MOSSY_COBBLESTONE_WALL.getDefaultState(), Blocks.LANTERN.getDefaultState()));
                        case 3 -> out.add(new Lies(x, z, false, Blocks.WATER_CAULDRON.getDefaultState().with(net.minecraft.block.LeveledCauldronBlock.LEVEL, 1 + random.nextInt(3))));
                        case 4 -> out.add(new Lies(x, z, false, Blocks.BARREL.getDefaultState().with(Properties.FACING, Direction.UP)));
                        case 5 -> out.add(new Lies(x, z, true, Blocks.FERN.getDefaultState()));
                        case 6 -> out.add(new Lies(x, z, false, Blocks.MOSSY_COBBLESTONE.getDefaultState(), Blocks.MOSS_CARPET.getDefaultState()));
                        default -> out.add(new Lies(x, z, false, Blocks.COBBLESTONE_WALL.getDefaultState()));
                    }
                }
                case "dreamers_circle" -> {
                    switch (what) {
                        case 0, 1 -> out.add(new Lies(x, z, false, cobble(random), random.nextBoolean() ? Blocks.STONE.getDefaultState() : Build.slab(Blocks.STONE_SLAB, false)));
                        case 2 -> {
                            // a stone that fell: it lies along the ground
                            out.add(new Lies(x, z, false, Blocks.STONE.getDefaultState()));
                            out.add(new Lies(bx, bz, false, Blocks.MOSSY_COBBLESTONE.getDefaultState()));
                        }
                        case 3 -> out.add(new Lies(x, z, false, Blocks.STONE.getDefaultState(), candles(random, true)));
                        case 4, 5 -> out.add(new Lies(x, z, true, (random.nextBoolean() ? Blocks.CORNFLOWER : Blocks.ALLIUM).getDefaultState()));
                        case 6 -> out.add(new Lies(x, z, false, Blocks.ANDESITE.getDefaultState()));
                        default -> out.add(new Lies(x, z, false, Blocks.MOSSY_COBBLESTONE.getDefaultState(), Blocks.MOSS_CARPET.getDefaultState()));
                    }
                }
                case "thin_place" -> {
                    switch (what) {
                        case 0, 1 -> out.add(new Lies(x, z, false, Blocks.CALCITE.getDefaultState(), (random.nextBoolean() ? Blocks.SMALL_AMETHYST_BUD : Blocks.MEDIUM_AMETHYST_BUD).getDefaultState()));
                        case 2 -> out.add(new Lies(x, z, false, Blocks.CALCITE.getDefaultState()));
                        case 3 -> out.add(new Lies(x, z, false, Blocks.DIORITE.getDefaultState(), Build.slab(Blocks.DIORITE_SLAB, false)));
                        case 4, 5 -> out.add(new Lies(x, z, true, Blocks.LILY_OF_THE_VALLEY.getDefaultState()));
                        case 6 -> out.add(new Lies(x, z, false, Blocks.SMOOTH_BASALT.getDefaultState(), Blocks.SMALL_AMETHYST_BUD.getDefaultState()));
                        default -> {
                            out.add(new Lies(x, z, false, Blocks.CALCITE.getDefaultState()));
                            out.add(new Lies(bx, bz, false, Blocks.DIORITE.getDefaultState()));
                        }
                    }
                }
                default -> {
                    switch (what) {
                        case 0, 1 -> out.add(new Lies(x, z, false, Blocks.SPRUCE_FENCE.getDefaultState(), Blocks.SPRUCE_FENCE.getDefaultState(), Blocks.LANTERN.getDefaultState()));
                        case 2 -> {
                            out.add(new Lies(x, z, false, brick(random)));
                            out.add(new Lies(bx, bz, false, Build.slab(Blocks.STONE_BRICK_SLAB, false)));
                        }
                        case 3 -> out.add(new Lies(x, z, false, Blocks.CRACKED_STONE_BRICKS.getDefaultState(), candles(random, random.nextBoolean())));
                        case 4 -> out.add(new Lies(x, z, false, Blocks.MOSSY_STONE_BRICK_WALL.getDefaultState()));
                        case 5 -> out.add(new Lies(x, z, false, Blocks.BARREL.getDefaultState().with(Properties.FACING, Direction.UP)));
                        case 6 -> out.add(new Lies(x, z, false, Blocks.HAY_BLOCK.getDefaultState()));
                        default -> out.add(new Lies(x, z, false, Blocks.STONE_BRICKS.getDefaultState(), (random.nextBoolean() ? Blocks.POTTED_FERN : Blocks.POTTED_WHITE_TULIP).getDefaultState()));
                    }
                }
            }
        }
        // a pair may have reached into the place itself or past the edge of its ground: such a one is left out
        out.removeIf(l -> l.x() < 0 || l.z() < 0 || l.x() >= wide || l.z() >= deep || l.x() >= margin && l.x() < wide - margin && l.z() >= margin && l.z() < deep - margin);
        return out;
    }

    // ------------------------------------------------------------------------------------------------ the abode of sleepwalkers

    /** A roof of old boards on two slopes: its ridge runs along x if {@code alongX}, over the rows from {@code a0} to {@code a1}; the eaves are at {@code y}. */
    private static void gable(Sketch s, Random random, int x0, int z0, int x1, int z1, int y, boolean alongX, int hx, int hz, double hr) {
        int span = alongX ? z1 - z0 : x1 - x0, half = span / 2;
        for (int z = z0; z <= z1; z++) {
            for (int x = x0; x <= x1; x++) {
                int across = alongX ? z - z0 : x - x0;
                int rise = Math.min(across, span - across);
                // where it has fallen in, and here and there a board gone
                if ((x - hx) * (x - hx) + (z - hz) * (z - hz) <= hr * hr || random.nextInt(13) == 0) {
                    continue;
                }
                BlockState state;
                if (across == half && span % 2 == 0) {
                    state = Build.slab(Blocks.DARK_OAK_SLAB, false);
                } else {
                    Direction up = alongX ? (across < half ? Direction.SOUTH : Direction.NORTH) : across < half ? Direction.EAST : Direction.WEST;
                    state = Build.stair(random.nextInt(5) == 0 ? Blocks.DARK_OAK_STAIRS : Blocks.SPRUCE_STAIRS, up, false);
                }
                s.add(x, y + rise, z, state);
            }
        }
    }

    /**
     * The abode of sleepwalkers: a cloister left long ago. Cells down the east and the west side under steep roofs, a chapel across
     * the north with a bell over its altar, a gatehouse in the south wall, and in the middle a yard with a walk of arches round it,
     * a dry basin, a dead tree, a few graves. A part of a roof has fallen in. The couches, the doorways, the steps and the altar are
     * where the keepers of the place expect them; the chest behind the altar and the keepers themselves are not drawn here.
     */
    public static Sketch abode(long seed) {
        Sketch s = new Sketch();
        Random random = Random.create(seed);
        int W = 30, D = 24;
        for (int z = 0; z <= D; z++) {
            for (int x = 0; x <= W; x++) {
                boolean yard = x >= 10 && x <= 20 && z >= 9 && z <= 17;
                int k = random.nextInt(9);
                s.set(x, 0, z, yard ? (k < 3 ? Blocks.COARSE_DIRT : k == 3 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK).getDefaultState() : brick(random));
            }
        }
        // outer walls, five high, broken here and there, with slits of windows into the cells
        for (int z = 0; z <= D; z++) {
            for (int x = 0; x <= W; x++) {
                boolean edge = x == 0 || x == W || z == 0 || z == D;
                if (!edge || z == D && x >= 14 && x <= 16) {
                    continue;
                }
                boolean corner = (x == 0 || x == W) && (z == 0 || z == D);
                int h = 5 - (!corner && random.nextInt(9) == 0 ? 1 + random.nextInt(2) : 0);
                boolean slit = (x == 0 || x == W) && (z == 4 || z == 10 || z == 16 || z == 22);
                for (int y = 1; y <= h; y++) {
                    s.set(x, y, z, slit && (y == 2 || y == 3) ? Blocks.IRON_BARS.getDefaultState() : brick(random));
                }
            }
        }
        // where a roof has come down: over one of the wings of cells
        boolean east = random.nextBoolean();
        int hx = east ? 27 : 3, hz = 9 + random.nextInt(8);
        // the roofs: steep ones down both wings, one across the chapel and one across the south range, old boards with holes
        gable(s, random, 0, 0, 6, D, 6, false, hx, hz, 3.2);
        gable(s, random, W - 6, 0, W, D, 6, false, hx, hz, 3.2);
        gable(s, random, 7, 0, W - 7, 8, 6, true, -99, -99, 0.0);
        gable(s, random, 7, D - 6, W - 7, D, 6, true, -99, -99, 0.0);
        // the ends of the wings are walled up to the roof
        for (int end = 0; end <= D; end += D) {
            for (int wing = 0; wing <= W - 6; wing += W - 6) {
                for (int dx = 1; dx <= 5; dx++) {
                    for (int y = 6; y < 6 + Math.min(dx, 6 - dx); y++) {
                        s.set(wing + dx, y, end, dx == 3 && y == 7 ? Blocks.IRON_BARS.getDefaultState() : brick(random));
                    }
                }
            }
        }
        // what came down with the roof lies on the floor under the hole
        for (int n = 0; n < 7; n++) {
            int x = hx - 2 + random.nextInt(5), z = hz - 2 + random.nextInt(5);
            if (x >= 1 && x <= W - 1 && x != 2 && x != W - 2 && x != 3 && x != W - 3) {
                s.add(x, 1, z, (n % 3 == 0 ? Build.slab(Blocks.SPRUCE_SLAB, false) : n % 3 == 1 ? Build.stair(Blocks.SPRUCE_STAIRS, Direction.fromHorizontal(n & 3), false) : Blocks.COBBLESTONE.getDefaultState()));
            }
        }
        // the cloister: pillars round the yard, arches between them, a course of stone over the arches, and a lean-to over the two side walks
        for (int x = 9; x <= 21; x++) {
            for (int z : new int[]{8, 18}) {
                boolean pillar = (x - 9) % 3 == 0;
                if (pillar) {
                    for (int y = 1; y <= 4; y++) {
                        s.set(x, y, z, y == 4 ? Blocks.CHISELED_STONE_BRICKS.getDefaultState() : Blocks.STONE_BRICK_WALL.getDefaultState());
                    }
                } else {
                    s.set(x, 4, z, Build.stair(Blocks.STONE_BRICK_STAIRS, (x - 9) % 3 == 1 ? Direction.WEST : Direction.EAST, true));
                }
                s.set(x, 5, z, brick(random));
            }
        }
        for (int z = 9; z <= 17; z++) {
            for (int x : new int[]{9, 21}) {
                boolean pillar = z == 11 || z == 13 || z == 15;
                if (pillar) {
                    for (int y = 1; y <= 4; y++) {
                        s.set(x, y, z, y == 4 ? Blocks.CHISELED_STONE_BRICKS.getDefaultState() : Blocks.STONE_BRICK_WALL.getDefaultState());
                    }
                } else if (z == 12 || z == 14) {
                    s.set(x, 4, z, Build.slab(Blocks.STONE_BRICK_SLAB, true));
                } else {
                    s.set(x, 4, z, Build.stair(Blocks.STONE_BRICK_STAIRS, z == 9 || z == 16 ? Direction.NORTH : Direction.SOUTH, true));
                }
                s.set(x, 5, z, brick(random));
                for (int w = 1; w <= 2; w++) {
                    if (random.nextInt(10) != 0) {
                        s.set(x == 9 ? x - w : x + w, 5, z, Build.slab(Blocks.SPRUCE_SLAB, true));
                    }
                }
            }
        }
        // the yard: a dry basin, a dead tree, three graves under the east arches, and what grows where no one weeds
        for (int x = 14; x <= 16; x++) {
            for (int z = 12; z <= 14; z++) {
                boolean corner = x != 15 && z != 13;
                s.set(x, 1, z, x == 15 && z == 13 ? Build.AIR : corner ? Blocks.MOSSY_STONE_BRICKS.getDefaultState() : Build.slab(Blocks.MOSSY_STONE_BRICK_SLAB, false));
            }
        }
        s.set(15, 0, 13, Blocks.MOSSY_COBBLESTONE);
        s.set(15, 1, 13, Blocks.MOSS_CARPET);
        for (int y = 1; y <= 5; y++) {
            s.set(11, y, 10, Blocks.STRIPPED_SPRUCE_LOG);
        }
        s.set(12, 4, 10, Blocks.SPRUCE_FENCE).set(13, 4, 10, Blocks.SPRUCE_FENCE).set(11, 3, 11, Blocks.SPRUCE_FENCE).set(11, 3, 12, Blocks.SPRUCE_FENCE)
            .set(10, 5, 10, Blocks.SPRUCE_FENCE).set(11, 6, 10, Blocks.SPRUCE_FENCE).set(11, 5, 9, Blocks.SPRUCE_FENCE);
        for (int z = 11; z <= 15; z += 2) {
            s.set(19, 1, z, z == 13 ? Blocks.MOSSY_STONE_BRICK_WALL.getDefaultState() : Blocks.COBBLESTONE_WALL.getDefaultState());
            s.set(18, 0, z, Blocks.PODZOL);
            s.set(17, 0, z, Blocks.PODZOL);
        }
        s.set(18, 1, 13, Blocks.WITHER_ROSE);
        s.set(12, 1, 16, Blocks.DEAD_BUSH).set(13, 1, 11, Blocks.FERN).set(17, 1, 16, Blocks.FERN).set(10, 1, 14, Blocks.GRASS).set(16, 1, 10, Blocks.GRASS);
        // cells along the east and the west side: a wall towards the cloister with a doorway, a couch, a candle
        for (int side = 0; side < 2; side++) {
            int wallX = side == 0 ? 6 : 24;
            for (int z = 1; z < D; z++) {
                boolean doorway = z == 4 || z == 10 || z == 16 || z == 22;
                for (int y = 1; y <= 5; y++) {
                    if (!(doorway && y <= 2)) {
                        s.set(wallX, y, z, doorway && y == 3 ? Blocks.CHISELED_STONE_BRICKS.getDefaultState() : brick(random));
                    }
                }
            }
            int x0 = side == 0 ? 1 : 25, x1 = side == 0 ? 5 : 29;
            for (int z : new int[]{7, 13, 19}) {
                for (int x = x0; x <= x1; x++) {
                    for (int y = 1; y <= 4; y++) {
                        s.set(x, y, z, brick(random));
                    }
                }
            }
            for (int cell = 0; cell < 4; cell++) {
                int zc = 2 + cell * 6;
                int bx = side == 0 ? 2 : 28;
                s.set(bx, 1, zc, ModBlocks.STONE_BED.getDefaultState().with(StoneBedBlock.FACING, Direction.SOUTH));
                s.set(bx, 1, zc + 1, ModBlocks.STONE_BED.getDefaultState().with(StoneBedBlock.FACING, Direction.SOUTH));
                if (random.nextBoolean()) {
                    s.set(side == 0 ? 4 : 26, 1, zc, Blocks.CANDLE);
                }
                if (random.nextInt(3) == 0) {
                    s.set(side == 0 ? 1 : 29, 4, zc + 3, Blocks.COBWEB);
                }
            }
        }
        // the chapel in the north: steps, an altar, three windows behind it, two lights that have not gone out
        for (int x = 11; x <= 19; x++) {
            s.set(x, 1, 4, Build.stair(Blocks.STONE_BRICK_STAIRS, Direction.NORTH, false));
            for (int z = 1; z <= 3; z++) {
                s.set(x, 1, z, brick(random));
            }
        }
        s.set(15, 2, 2, Blocks.CHISELED_STONE_BRICKS);
        s.set(14, 2, 2, Build.slab(Blocks.STONE_BRICK_SLAB, false));
        s.set(16, 2, 2, Build.slab(Blocks.STONE_BRICK_SLAB, false));
        s.set(15, 3, 2, ModBlocks.NIGHT_LIGHT);
        s.set(12, 2, 1, Blocks.SOUL_LANTERN.getDefaultState().with(LanternBlock.HANGING, false));
        s.set(18, 2, 1, Blocks.SOUL_LANTERN.getDefaultState().with(LanternBlock.HANGING, false));
        s.set(13, 2, 3, Blocks.LECTERN);
        for (int x = 13; x <= 17; x += 2) {
            s.set(x, 3, 0, Blocks.PURPLE_STAINED_GLASS_PANE);
            s.set(x, 4, 0, Blocks.PURPLE_STAINED_GLASS_PANE);
        }
        s.set(15, 5, 0, Blocks.MAGENTA_STAINED_GLASS_PANE);
        // the bell over the altar: two piers through the roof, a cap on them, the bell under the cap
        for (int x = 14; x <= 16; x += 2) {
            for (int y = 6; y <= 9; y++) {
                s.set(x, y, 0, brick(random));
                s.set(x, y, 1, y <= 7 ? brick(random) : Blocks.STONE_BRICK_WALL.getDefaultState());
            }
        }
        s.set(15, 6, 0, brick(random));
        for (int x = 13; x <= 17; x++) {
            s.set(x, 10, 0, x == 13 || x == 17 ? Build.stair(Blocks.STONE_BRICK_STAIRS, x == 13 ? Direction.EAST : Direction.WEST, false) : brick(random));
            s.set(x, 10, 1, x == 13 || x == 17 ? Build.stair(Blocks.STONE_BRICK_STAIRS, x == 13 ? Direction.EAST : Direction.WEST, false) : Build.slab(Blocks.STONE_BRICK_SLAB, false));
        }
        s.set(15, 11, 0, Blocks.STONE_BRICK_WALL);
        s.set(15, 12, 0, Blocks.LIGHTNING_ROD);
        s.set(15, 9, 0, Blocks.BELL.getDefaultState().with(net.minecraft.block.BellBlock.ATTACHMENT, net.minecraft.block.enums.Attachment.CEILING));
        // the gatehouse: the wall stands higher about the gate, an arch over it with a lamp under the keystone
        for (int x = 13; x <= 17; x++) {
            for (int y = (x == 13 || x == 17 ? 1 : 4); y <= 7; y++) {
                boolean arch = y == 4 && (x == 14 || x == 16);
                s.set(x, y, D, arch ? Build.stair(Blocks.STONE_BRICK_STAIRS, x == 14 ? Direction.WEST : Direction.EAST, true) : y == 6 && x == 15 ? Blocks.CHISELED_STONE_BRICKS.getDefaultState() : brick(random));
            }
            if ((x & 1) == 1) {
                s.set(x, 8, D, Blocks.STONE_BRICK_WALL);
            }
        }
        s.set(15, 3, D, Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true));
        s.set(12, 6, D, Build.stair(Blocks.STONE_BRICK_STAIRS, Direction.EAST, false));
        s.set(18, 6, D, Build.stair(Blocks.STONE_BRICK_STAIRS, Direction.WEST, false));
        return s.join();
    }

    // ------------------------------------------------------------------------------------------------ the sleeping shrine

    /**
     * The sleeping shrine: a small round temple, most of it down. Eight columns stood about the couch; the four at the back still
     * carry their ring of stone and a piece of the dome over the head of the couch, the others are stumps. Behind the couch a wall
     * with a niche, and in the niche a light that has not gone out. The couch is at (4, 2, 4) and (4, 2, 5); the chest goes at
     * (4, 1, 2) and is not drawn here.
     */
    public static Sketch shrine(long seed) {
        Sketch s = new Sketch();
        Random random = Random.create(seed);
        Block[] flowers = {Blocks.ALLIUM, Blocks.CORNFLOWER, Blocks.LILY_OF_THE_VALLEY, Blocks.OXEYE_DAISY};
        for (int z = 0; z <= 8; z++) {
            for (int x = 0; x <= 8; x++) {
                int q = (x - 4) * (x - 4) + (z - 4) * (z - 4);
                if (q <= 18) {
                    boolean moss = q > 12 && random.nextInt(3) == 0;
                    s.set(x, 0, z, moss ? Blocks.MOSS_BLOCK.getDefaultState() : brick(random));
                    if (moss && random.nextInt(3) != 0) {
                        s.set(x, 1, z, flowers[random.nextInt(flowers.length)]);
                    }
                }
            }
        }
        // the columns: the back four whole, of the front four one or two half standing
        int[][] columns = {{3, 1}, {5, 1}, {1, 3}, {7, 3}, {1, 5}, {7, 5}, {3, 7}, {5, 7}};
        boolean[] whole = new boolean[8];
        for (int i = 0; i < 8; i++) {
            int x = columns[i][0], z = columns[i][1];
            whole[i] = i >= 4 || random.nextInt(4) == 0;
            int high = whole[i] ? 4 : 1 + random.nextInt(3);
            s.clear(x, 1, z);
            for (int y = 1; y <= high; y++) {
                s.set(x, y, z, y == 4 ? Blocks.CHISELED_STONE_BRICKS.getDefaultState() : y == 1 ? brick(random) : Blocks.STONE_BRICK_WALL.getDefaultState());
            }
            if (!whole[i] && random.nextBoolean()) {
                s.set(x, high + 1, z, Blocks.MOSS_CARPET);
            }
        }
        // the ring of stone they carried: whole over the back, broken off towards the front
        for (int dz = -4; dz <= 4; dz++) {
            for (int dx = -4; dx <= 4; dx++) {
                if (!Build.rim(dx, dz, 3)) {
                    continue;
                }
                if (dz >= 1 || dz == 0 && random.nextBoolean() || dz == -1 && Math.abs(dx) == 3 && whole[dx < 0 ? 2 : 3]) {
                    s.set(4 + dx, 5, 4 + dz, random.nextInt(4) == 0 ? Build.slab(Blocks.STONE_BRICK_SLAB, false) : brick(random));
                }
            }
        }
        // and what is left of the dome, over the head of the couch
        for (int dz = 0; dz <= 3; dz++) {
            for (int dx = -3; dx <= 3; dx++) {
                if (Build.round(dx, dz, 2) && !Build.round(dx, dz, 1) && (dz >= 1 || random.nextInt(3) != 0)) {
                    s.set(4 + dx, 6, 4 + dz, Build.slab(Blocks.STONE_BRICK_SLAB, false));
                } else if (Build.round(dx, dz, 1) && dz >= 1) {
                    s.set(4 + dx, 6, 4 + dz, Build.slab(Blocks.STONE_BRICK_SLAB, true));
                }
            }
        }
        // the dais and the couch
        for (int z = 3; z <= 5; z++) {
            for (int x = 3; x <= 5; x++) {
                s.set(x, 1, z, Build.slab(Blocks.STONE_BRICK_SLAB, false));
            }
        }
        s.set(4, 1, 4, Blocks.CHISELED_STONE_BRICKS);
        s.set(4, 1, 5, Blocks.CHISELED_STONE_BRICKS);
        s.set(4, 2, 4, ModBlocks.STONE_BED.getDefaultState().with(StoneBedBlock.FACING, Direction.SOUTH));
        s.set(4, 2, 5, ModBlocks.STONE_BED.getDefaultState().with(StoneBedBlock.FACING, Direction.SOUTH));
        // the wall behind the head of the couch, the niche in it and the light
        for (int y = 1; y <= 3; y++) {
            s.set(4, y, 7, brick(random));
        }
        s.set(4, 4, 7, Blocks.SOUL_LANTERN.getDefaultState().with(LanternBlock.HANGING, false));
        if (random.nextBoolean()) {
            s.set(4, 4, 6, Blocks.COBWEB);
        }
        s.set(2, 1, 6, Blocks.MOSSY_STONE_BRICKS);
        s.set(6, 1, 6, Build.slab(Blocks.MOSSY_STONE_BRICK_SLAB, false));
        s.clear(4, 1, 2);
        return s.join();
    }

    // ------------------------------------------------------------------------------------------------ the house of the Black Crypt

    /**
     * The house over the stair of the Black Crypt: a black tomb of a house, nine by nine. Four piers at its corners that end in
     * spikes, walls with slits barred with iron, a door to the north under an arch with gold in its frame and a pediment over it,
     * and a steep roof of dark tiles that comes to a point. Drawn with x from -4 to 4 about the middle of the door, z from 0 at the
     * door to 8, y 0 the floor. Inside it is as it was: an empty room, and the stair going down from its far half.
     */
    public static Sketch cryptHouse(long seed) {
        Sketch s = new Sketch();
        Random random = Random.create(seed);
        BlockState brick = Blocks.POLISHED_BLACKSTONE_BRICKS.getDefaultState(), tile = Blocks.DEEPSLATE_TILES.getDefaultState(), pier = Blocks.POLISHED_DEEPSLATE.getDefaultState();
        for (int z = 0; z <= 8; z++) {
            for (int x = -4; x <= 4; x++) {
                boolean wall = Math.abs(x) == 4 || z == 0 || z == 8;
                boolean corner = Math.abs(x) == 4 && (z == 0 || z == 8);
                s.set(x, 0, z, tile);
                for (int y = 1; y <= 4; y++) {
                    s.set(x, y, z, corner ? pier : wall ? (random.nextInt(5) == 0 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.getDefaultState() : brick) : Build.AIR);
                }
                if (wall && !corner && (x + z & 1) == 0) {
                    s.set(x, 3, z, Blocks.CHISELED_POLISHED_BLACKSTONE);
                }
                // the ceiling of the room, and the roof over it in four rounds
                if (!wall) {
                    s.set(x, 5, z, tile);
                }
                int inset = Math.min(Math.min(x + 4, 4 - x), Math.min(z, 8 - z));
                if (corner) {
                    s.set(x, 5, z, pier);
                    s.set(x, 6, z, Blocks.POLISHED_BLACKSTONE_WALL);
                    s.set(x, 7, z, Blocks.POLISHED_BLACKSTONE_WALL);
                } else if (inset <= 3) {
                    Direction up = x + 4 == inset ? Direction.EAST : 4 - x == inset ? Direction.WEST : z == inset ? Direction.SOUTH : Direction.NORTH;
                    s.set(x, 5 + inset, z, Build.stair(Blocks.DEEPSLATE_TILE_STAIRS, up, false));
                    if (inset >= 1) {
                        for (int y = 6; y < 5 + inset; y++) {
                            s.set(x, y, z, tile);
                        }
                    }
                }
            }
        }
        s.set(0, 9, 4, Blocks.CHISELED_DEEPSLATE);
        s.set(0, 10, 4, Blocks.POLISHED_BLACKSTONE_WALL);
        s.set(0, 11, 4, Blocks.POLISHED_BLACKSTONE_WALL);
        s.set(0, 12, 4, Blocks.IRON_BARS);
        // slits in the side walls and the back one, barred
        for (int z = 2; z <= 6; z += 4) {
            for (int x = -4; x <= 4; x += 8) {
                s.set(x, 2, z, Blocks.IRON_BARS);
                s.set(x, 3, z, Blocks.IRON_BARS);
            }
        }
        s.set(0, 3, 8, Blocks.IRON_BARS);
        // the door: three wide and three high under an arch, gold at its feet and over it, and a pediment
        for (int x = -1; x <= 1; x++) {
            for (int y = 1; y <= 3; y++) {
                s.set(x, y, 0, Build.AIR);
            }
        }
        s.set(-1, 3, 0, Build.stair(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, Direction.WEST, true));
        s.set(1, 3, 0, Build.stair(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, Direction.EAST, true));
        s.set(-2, 1, 0, Blocks.GILDED_BLACKSTONE);
        s.set(2, 1, 0, Blocks.GILDED_BLACKSTONE);
        s.set(0, 4, 0, Blocks.GILDED_BLACKSTONE);
        s.set(-2, 3, 0, Blocks.CHISELED_POLISHED_BLACKSTONE);
        s.set(2, 3, 0, Blocks.CHISELED_POLISHED_BLACKSTONE);
        s.set(-1, 5, 0, Build.stair(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, Direction.EAST, false));
        s.set(1, 5, 0, Build.stair(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, Direction.WEST, false));
        s.set(0, 5, 0, Blocks.CHISELED_POLISHED_BLACKSTONE);
        s.set(0, 6, 0, Build.slab(Blocks.POLISHED_BLACKSTONE_BRICK_SLAB, false));
        return s.join();
    }
}
