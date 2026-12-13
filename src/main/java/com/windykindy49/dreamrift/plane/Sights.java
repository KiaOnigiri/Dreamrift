package com.windykindy49.dreamrift.plane;

import com.windykindy49.dreamrift.block.PlaceBlocks;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.world.Build;
import com.windykindy49.dreamrift.world.Build.Sketch;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;

/**
 * What stands on the islands of the plane, drawn. Each is a {@link Sketch} with its nought at the middle of its island, on the island's
 * top: y 0 is the first block above the ground, y -1 the ground itself. Nothing here knows where it will stand; the generator sets it
 * down, and leaves out what would stand in a stream.
 *
 * <p>The plane is built of the stone, wool, wood and glass of dreams, with white stone for its bands and sills, and the green of old
 * copper for its roofs: the colour onirite has.
 */
public final class Sights {
    private Sights() {
    }

    private static final BlockState STONE = ModBlocks.DREAMSTONE.getDefaultState(), GLASS = ModBlocks.MOON_GLASS.getDefaultState(), PLANKS = ModBlocks.SLEEP_PLANKS.getDefaultState(),
        LOG = ModBlocks.SLEEP_LOG.getDefaultState(), WOOL = ModBlocks.CLOUD_WOOL.getDefaultState(), CALCITE = Blocks.CALCITE.getDefaultState(), LODE = ModBlocks.DREAM_LODE.getDefaultState(),
        BRICK = ModBlocks.SHIFTING_BRICK.getDefaultState(), GRASS = ModBlocks.SLEEP_GRASS.getDefaultState(), QUARTZ = Blocks.QUARTZ_BRICKS.getDefaultState(),
        COPPER = Blocks.OXIDIZED_CUT_COPPER.getDefaultState(), ROD = Blocks.END_ROD.getDefaultState();
    private static final Block ROOF_STAIRS = Blocks.OXIDIZED_CUT_COPPER_STAIRS, ROOF_SLAB = Blocks.OXIDIZED_CUT_COPPER_SLAB;

    /**
     * A sight as it is thought of: what it must have, and what it has besides. Each thing besides (a column, a stone, a boat) is
     * its own piece, and is stood on an island only if no ground of the island is shut off by it: wherever one could stand before,
     * one can still walk to.
     */
    public static final class Draft {
        public final Sketch core = new Sketch();
        private final java.util.List<Sketch> extras = new java.util.ArrayList<>();

        /** A new piece that the sight can do without. */
        public Sketch extra() {
            Sketch e = new Sketch();
            this.extras.add(e);
            return e;
        }

        private static Sketch merged(Sketch into, Sketch from, boolean over) {
            from.each((p, state) -> {
                if (over) {
                    into.set(p.getX(), p.getY(), p.getZ(), state);
                } else {
                    into.add(p.getX(), p.getY(), p.getZ(), state);
                }
            });
            return into;
        }

        /** All of it, as it stands where nothing is in its way. */
        public Sketch whole() {
            Sketch all = merged(new Sketch(), this.core, true);
            for (Sketch e : this.extras) {
                merged(all, e, false);
            }
            return all.join();
        }

        /** As much of it as an island has room for. */
        public Sketch on(PlaneField.Island i) {
            Sketch all = merged(new Sketch(), this.core, true);
            int shut = shut(i, all);
            for (Sketch e : this.extras) {
                Sketch with = merged(merged(new Sketch(), all, true), e, false);
                int then = shut(i, with);
                if (then <= shut) {
                    all = with;
                    shut = then;
                }
            }
            return all.join();
        }
    }

    private static boolean stops(BlockState state) {
        return state != null && !state.isOf(ModBlocks.LOST_HEAP) && !state.getCollisionShape(net.minecraft.world.EmptyBlockView.INSTANCE, net.minecraft.util.math.BlockPos.ORIGIN).isEmpty();
    }

    /**
     * How many places on an island where one could stand cannot be walked to from its stream, with this drawn on it. One walks on
     * the flat: over the stream and over the island's own ground, wherever nothing of the drawing stands at foot or head height.
     */
    public static int shut(PlaneField.Island i, Sketch s) {
        int r = i.radius() + 3, side = r * 2 + 1;
        boolean[] open = new boolean[side * side], own = new boolean[side * side], seen = new boolean[side * side];
        for (int dz = -r; dz <= r; dz++) {
            for (int dx = -r; dx <= r; dx++) {
                int x = i.x() + dx, z = i.z() + dz;
                boolean stream = PlaneField.stream(x, z), ground = i.covers(x, z) && !stream;
                BlockState floor = s.get(dx, -1, dz);
                boolean bears = (stream || ground) && (floor == null || stops(floor));
                open[(dz + r) * side + dx + r] = bears && !stops(s.get(dx, 0, dz)) && !stops(s.get(dx, 1, dz));
                own[(dz + r) * side + dx + r] = ground;
            }
        }
        net.minecraft.util.math.BlockPos bank = PlaneField.nearestStream(i.x(), i.z(), r);
        java.util.ArrayDeque<int[]> queue = new java.util.ArrayDeque<>();
        if (bank != null && Math.abs(bank.getX() - i.x()) <= r && Math.abs(bank.getZ() - i.z()) <= r) {
            queue.add(new int[]{bank.getX() - i.x(), bank.getZ() - i.z()});
            seen[(bank.getZ() - i.z() + r) * side + bank.getX() - i.x() + r] = true;
        }
        while (!queue.isEmpty()) {
            int[] at = queue.poll();
            for (int[] step : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                int dx = at[0] + step[0], dz = at[1] + step[1];
                if (Math.abs(dx) > r || Math.abs(dz) > r) {
                    continue;
                }
                int k = (dz + r) * side + dx + r;
                if (!seen[k] && open[k]) {
                    seen[k] = true;
                    queue.add(new int[]{dx, dz});
                }
            }
        }
        int shut = 0;
        for (int k = 0; k < open.length; k++) {
            if (open[k] && own[k] && !seen[k]) {
                shut++;
            }
        }
        return shut;
    }

    private static final java.util.Map<PlaneField.Island, Sketch> DRAWN = new java.util.concurrent.ConcurrentHashMap<>();

    /** What stands on this island, drawn once and kept: a chunk asks for the whole of it each time, and takes its own part. */
    public static Sketch of(PlaneField.Island i) {
        if (DRAWN.size() > 512) {
            DRAWN.clear();
        }
        return DRAWN.computeIfAbsent(i, Sights::draw);
    }

    private static Sketch draw(PlaneField.Island i) {
        return draw(i, true);
    }

    /** The island's sight without the low rises of its ground: what it had before the plane had a lie, to tell the rises by. */
    public static Sketch plain(PlaneField.Island i) {
        return draw(i, false);
    }

    private static Sketch draw(PlaneField.Island i, boolean risen) {
        long seed = i.seed();
        switch (i.kind()) {
            case PlaneField.RUIN:
                return ruin(seed, i.radius()).on(i);
            case PlaneField.BARE:
                // one bare island in three is a mountain; the rest are the fields of standing stones
                Draft bare = Math.floorMod(seed >> 7, 3L) == 0L && i.radius() >= 7 ? peak(seed, i.radius()) : stones(seed, i.radius());
                return (risen ? rises(bare, seed, i.radius(), false) : bare).on(i);
            case PlaneField.SHOP:
                return stall(seed).on(i);
            case PlaneField.LIGHTHOUSE: {
                // the wide tower where it shuts nothing off; else the slim one
                Sketch wide = lighthouse(seed).on(i);
                return PlaneChunkGenerator.roomy(i, 3) && shut(i, wide) <= shut(i, new Sketch()) ? wide : lighthouseSlim(seed).on(i);
            }
            case PlaneField.READING: {
                int[] rows = PlanePlaces.shelfRows(i);
                return reading(seed, rows[0], rows[1], rows[2]).on(i);
            }
            case PlaneField.LAKE:
                return lake(seed).on(i);
            case PlaneField.SHOAL:
                return shoal(seed, i.radius()).on(i);
            case PlaneField.RIDDLE:
                return riddle(seed).on(i);
            default: {
                int which = Random.create(seed).nextInt(9);
                Draft odd = switch (which) {
                    case 0 -> stair(seed);
                    case 1 -> door(seed);
                    case 2 -> well(seed);
                    case 3 -> arch(seed);
                    case 4 -> lamp(seed);
                    case 5 -> floaters(seed);
                    case 6 -> bedroom(seed);
                    case 7 -> bell(seed);
                    default -> parasol(seed);
                };
                return (risen ? rises(odd, seed, i.radius(), true) : odd).on(i);
            }
        }
    }

    private static BlockState lantern(boolean hanging) {
        return Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, hanging);
    }

    private static BlockState leaves() {
        return ModBlocks.SLEEP_LEAVES.getDefaultState().with(LeavesBlock.PERSISTENT, true);
    }

    private static BlockState log(Direction.Axis axis) {
        return LOG.contains(Properties.AXIS) ? LOG.with(Properties.AXIS, axis) : LOG;
    }

    // ------------------------------------------------------------------------------------------------ the lighthouse

    /**
     * The lighthouse: a round tower that narrows as it goes up, banded pale, with a door to the south and the hearth just inside it,
     * a gallery with a rail, the lamp in a cage of glass, and a pointed roof of green copper with a rod of light on it. The hearth is
     * at (0, 0, 1) and the lamp at (0, 9, 0), as the keepers of lighthouses expect.
     */
    public static Draft lighthouse(long seed) {
        Draft draft = new Draft();
        Sketch s = draft.core;
        Random random = Random.create(seed);
        // the lower drum, three courses; then it narrows, and goes on up in bands of pale stone
        s.tube(0, 0, 0, 3, 3, (up, a, dx, dz) -> up == 2 ? CALCITE : STONE);
        for (int dz = -4; dz <= 4; dz++) {
            for (int dx = -4; dx <= 4; dx++) {
                if (Build.rim(dx, dz, 3)) {
                    s.set(dx, 3, dz, Build.stair(Blocks.QUARTZ_STAIRS, Build.inward(dx, dz), false));
                }
            }
        }
        s.tube(0, 3, 0, 2, 5, (up, a, dx, dz) -> up == 1 || up == 3 ? CALCITE : STONE);
        // windows: one a side low down, one a side higher
        for (Direction d : Direction.Type.HORIZONTAL) {
            if (d != Direction.SOUTH) {
                s.set(d.getOffsetX() * 3, 1, d.getOffsetZ() * 3, GLASS);
            }
            s.set(d.getOffsetX() * 2, 5, d.getOffsetZ() * 2, GLASS);
        }
        // the door: an opening two high under a hung step, a lantern on a bracket at either side
        s.clear(0, 0, 3).clear(0, 1, 3);
        s.set(0, 2, 3, Build.stair(Blocks.QUARTZ_STAIRS, Direction.NORTH, true));
        for (int side = -1; side <= 1; side += 2) {
            s.set(side * 2, 2, 3, Build.stair(Blocks.QUARTZ_STAIRS, side < 0 ? Direction.EAST : Direction.WEST, true));
            s.set(side * 2, 1, 3, lantern(true));
            s.set(side * 2, 0, 3, STONE);
        }
        // inside: a floor of sleep wood, the hearth facing the door, a ladder up the north wall to the gallery
        s.disc(0, -1, 0, 2, PLANKS);
        s.set(0, 0, 1, ModBlocks.LIGHTHOUSE_HEARTH.getDefaultState());
        for (int y = 0; y < 9; y++) {
            s.set(0, y, y < 3 ? -2 : -1, Blocks.LADDER.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.SOUTH));
        }
        // the gallery: a round floor that stands out past the tower on brackets, with a rail
        s.disc(0, 8, 0, 3, PLANKS);
        s.clear(0, 8, -1);
        for (int dz = -4; dz <= 4; dz++) {
            for (int dx = -4; dx <= 4; dx++) {
                if (Build.rim(dx, dz, 3)) {
                    s.set(dx, 9, dz, Blocks.BIRCH_FENCE.getDefaultState());
                    s.set(dx, 7, dz, Build.stair(Blocks.QUARTZ_STAIRS, Build.inward(dx, dz).getOpposite(), true));
                }
            }
        }
        // the lamp in its cage: four posts, glass between them
        s.set(0, 9, 0, ModBlocks.LIGHTHOUSE_LAMP.getDefaultState());
        for (int[] c : new int[][]{{-1, -1}, {1, -1}, {-1, 1}, {1, 1}}) {
            s.post(c[0], 9, c[1], 2, log(Direction.Axis.Y));
        }
        for (Direction d : Direction.Type.HORIZONTAL) {
            s.set(d.getOffsetX(), 10, d.getOffsetZ(), Blocks.WHITE_STAINED_GLASS_PANE.getDefaultState());
        }
        // the roof, and the rod on its point
        int point = s.cone(0, 11, 0, 2, ROOF_STAIRS, COPPER.getBlock(), ROOF_SLAB);
        s.set(0, point, 0, COPPER);
        s.set(0, point + 1, 0, ROD);
        // sleep leaves have climbed one side of it
        Direction grown = Direction.fromHorizontal(random.nextInt(3) + 1);
        int high = 3 + random.nextInt(3);
        Sketch ivy = draft.extra();
        for (int y = 0; y < high; y++) {
            int out = y < 3 ? 4 : 3;
            ivy.add(grown.getOffsetX() * out + grown.rotateYClockwise().getOffsetX() * (y % 2), y, grown.getOffsetZ() * out + grown.rotateYClockwise().getOffsetZ() * (y % 2), leaves());
        }
        return draft;
    }

    /**
     * The lighthouse where there is no room for the wide one: a slimmer round tower, five across, solid, with the hearth set in a
     * niche at its foot on the south side. Hearth, lamp, gallery and roof are where they are on the other.
     */
    public static Draft lighthouseSlim(long seed) {
        Draft draft = new Draft();
        Sketch s = draft.core;
        for (int y = 0; y < 8; y++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (int dx = -2; dx <= 2; dx++) {
                    if (!Build.round(dx, dz, 2) || Math.abs(dx) == 2 && Math.abs(dz) == 2) {
                        continue;
                    }
                    boolean face = Build.rim(dx, dz, 2) && (dx == 0 || dz == 0);
                    s.set(dx, y, dz, face && (y == 3 || y == 6) ? GLASS : y == 2 || y == 5 ? CALCITE : STONE);
                }
            }
        }
        // the niche: the hearth a step inside the wall, under a hung step
        s.clear(0, 0, 2).clear(0, 1, 2);
        s.set(0, 0, 1, ModBlocks.LIGHTHOUSE_HEARTH.getDefaultState());
        s.clear(0, 1, 1);
        s.set(0, 2, 2, Build.stair(Blocks.QUARTZ_STAIRS, Direction.NORTH, true));
        s.disc(0, 8, 0, 3, PLANKS);
        for (int dz = -4; dz <= 4; dz++) {
            for (int dx = -4; dx <= 4; dx++) {
                if (Build.rim(dx, dz, 3)) {
                    s.set(dx, 9, dz, Blocks.BIRCH_FENCE.getDefaultState());
                    s.set(dx, 7, dz, Build.stair(Blocks.QUARTZ_STAIRS, Build.inward(dx, dz).getOpposite(), true));
                }
            }
        }
        s.set(0, 9, 0, ModBlocks.LIGHTHOUSE_LAMP.getDefaultState());
        for (int[] c : new int[][]{{-1, -1}, {1, -1}, {-1, 1}, {1, 1}}) {
            s.post(c[0], 9, c[1], 2, log(Direction.Axis.Y));
        }
        for (Direction d : Direction.Type.HORIZONTAL) {
            s.set(d.getOffsetX(), 10, d.getOffsetZ(), Blocks.WHITE_STAINED_GLASS_PANE.getDefaultState());
        }
        int point = s.cone(0, 11, 0, 2, ROOF_STAIRS, COPPER.getBlock(), ROOF_SLAB);
        s.set(0, point, 0, COPPER);
        s.set(0, point + 1, 0, ROD);
        return draft;
    }

    // ------------------------------------------------------------------------------------------------ the Sandman's stall

    /**
     * The Sandman's stall: a round floor of sleep wood, four posts, and over them a tent of white and violet wool that rises to a point
     * with a light on it. The counter runs along the north side with the board of orders at its end; sacks and jars stand behind him.
     */
    public static Draft stall(long seed) {
        Draft draft = new Draft();
        Sketch s = draft.core;
        Random random = Random.create(seed);
        BlockState violet = Blocks.PURPLE_WOOL.getDefaultState();
        for (int[] c : new int[][]{{-3, -3}, {3, -3}, {-3, 3}, {3, 3}}) {
            s.post(c[0], 0, c[1], 3, log(Direction.Axis.Y));
        }
        // the tent: rings of wool that step in and up, striped by eighths; the lowest ring hangs out past the posts as eaves
        int y = 3;
        for (int r = 5; r >= 0; r--, y++) {
            for (int dz = -r - 1; dz <= r + 1; dz++) {
                for (int dx = -r - 1; dx <= r + 1; dx++) {
                    boolean on = r == 5 ? Build.rim(dx, dz, r) || Build.rim(dx, dz, r - 1) : r == 0 ? dx == 0 && dz == 0 : Build.rim(dx, dz, r);
                    if (!on) {
                        continue;
                    }
                    int eighth = (int)Math.floor((Math.atan2(dz, dx) + Math.PI) / (Math.PI / 4.0) + 0.5) & 7;
                    s.set(dx, y, dz, eighth % 2 == 0 ? WOOL : violet);
                }
            }
            if (r == 5) {
                // the eaves are scalloped: every other block of the rim hangs a little lower
                for (int dz = -6; dz <= 6; dz++) {
                    for (int dx = -6; dx <= 6; dx++) {
                        if (Build.rim(dx, dz, 5) && (dx + dz & 1) == 0) {
                            s.set(dx, y - 1, dz, s.get(dx, y, dz));
                        }
                    }
                }
            }
        }
        s.set(0, y, 0, Blocks.GOLD_BLOCK.getDefaultState());
        s.set(0, y + 1, 0, ROD);
        // a lantern hangs from the tent over each post, inside
        for (int[] c : new int[][]{{-2, -2}, {2, -2}, {-2, 2}, {2, 2}}) {
            s.set(c[0], 3, c[1], Blocks.CHAIN.getDefaultState());
            s.set(c[0], 2, c[1], lantern(true));
        }
        // the counter along the north side, the board at its end, his lamp on it
        for (int dx = -2; dx <= 1; dx++) {
            s.set(dx, 0, -3, dx == -2 || dx == 1 ? Build.stair(Blocks.BIRCH_STAIRS, dx < 0 ? Direction.EAST : Direction.WEST, true) : Build.slab(Blocks.BIRCH_SLAB, true));
        }
        s.set(2, 0, -3, ModBlocks.ORDER_BOARD.getDefaultState().with(HorizontalFacingBlock.FACING, Direction.SOUTH));
        s.set(-1, 1, -3, ModBlocks.MOTH_LANTERN.getDefaultState());
        // what he keeps behind him: sacks, a jar or two, a barrel of sand
        draft.extra().set(-2, 0, 2, Blocks.BARREL.getDefaultState().with(Properties.FACING, Direction.UP));
        draft.extra().set(-1, 0, 3, Blocks.DECORATED_POT.getDefaultState());
        draft.extra().set(2, 0, 2, Blocks.WHITE_WOOL.getDefaultState()).set(2, 1, 2, Blocks.DECORATED_POT.getDefaultState());
        draft.extra().set(1, 0, 3, random.nextBoolean() ? Blocks.BARREL.getDefaultState().with(Properties.FACING, Direction.NORTH) : Blocks.SUSPICIOUS_SAND.getDefaultState());
        // the floor
        for (int dz = -4; dz <= 4; dz++) {
            for (int dx = -4; dx <= 4; dx++) {
                if (dx * dx + dz * dz <= 18) {
                    s.set(dx, -1, dz, Math.abs(dx) + Math.abs(dz) == 3 ? log(Direction.Axis.X) : PLANKS);
                }
            }
        }
        return draft;
    }

    // ------------------------------------------------------------------------------------------------ the reading room

    /**
     * The reading room: a round of columns under what is left of a dome of moon glass. The shelves stand free under it in three rows
     * (how far each runs to either side is given: -1 for none), the shelf that whispers in the middle of the middle one.
     */
    public static Draft reading(long seed, int row0, int row1, int row2) {
        Draft draft = new Draft();
        Sketch s = draft.core;
        Random random = Random.create(seed);
        int[] rows = {row0, row1, row2};
        for (int row = -1; row <= 1; row++) {
            int z = row * 3, half = rows[row + 1];
            for (int dx = -half; dx <= half; dx++) {
                boolean whispers = row == 0 && dx == 0;
                s.set(dx, 0, z, whispers ? ModBlocks.WHISPERING_SHELF.getDefaultState() : Blocks.BOOKSHELF.getDefaultState());
                if (random.nextInt(5) != 0 || whispers) {
                    s.set(dx, 1, z, random.nextInt(4) == 0 && !whispers ? Blocks.CHISELED_BOOKSHELF.getDefaultState() : Blocks.BOOKSHELF.getDefaultState());
                    if (Math.abs(dx) == half && half > 0 && row == 0) {
                        s.set(dx, 2, z, GLASS);
                    } else if (random.nextInt(3) == 0) {
                        s.set(dx, 2, z, Blocks.CANDLE.getDefaultState().with(Properties.CANDLES, 1 + random.nextInt(3)).with(Properties.LIT, true));
                    }
                }
            }
        }
        // eight columns in a round, a ring of beam on them
        for (int n = 0; n < 8; n++) {
            double a = n * Math.PI / 4.0 + Math.PI / 8.0;
            int x = (int)Math.round(Math.cos(a) * 4.3), z = (int)Math.round(Math.sin(a) * 4.3);
            draft.extra().set(x, 0, z, Blocks.CHISELED_QUARTZ_BLOCK.getDefaultState()).post(x, 1, z, 3, Build.pillar(Blocks.QUARTZ_PILLAR, Direction.Axis.Y));
        }
        s.ring(0, 4, 0, 4, Build.slab(Blocks.QUARTZ_SLAB, false));
        // the dome: moon glass, with its crown open to the sky and a third of it fallen in
        double gone = random.nextDouble() * Math.PI * 2.0;
        s.dome(0, 4, 0, 4, 0.8, (up, a, dx, dz) -> {
            double off = Math.abs(Math.atan2(Math.sin(a - gone), Math.cos(a - gone)));
            if (up == 0 || up >= 3 && dx * dx + dz * dz <= 1 || off < 1.0 - up * 0.15) {
                return null;
            }
            return (dx + dz + up & 3) == 0 ? Blocks.WHITE_STAINED_GLASS.getDefaultState() : GLASS;
        });
        // a reading stand between the rows, where there is a gap for one
        if (rows[0] >= 0 && rows[1] >= 0) {
            draft.extra().add(3, 0, -1, Blocks.LECTERN.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.WEST));
        }
        return draft;
    }

    // ------------------------------------------------------------------------------------------------ a ruin

    /**
     * What is left of a tower someone once dreamt: a round wall that stands high on one side and is down to the ground on the other,
     * windows in what stands, an arch where the door was, a few steps of a stair that wound up inside. Over the side that fell, pieces
     * of the upper wall hang where they always were: they did not fall with the rest. Only the brick of forgotten dreams and moon
     * glass are in it, so it can be taken down again when a dreamer's own ruin comes to rest here.
     */
    public static Draft ruin(long seed, int radius) {
        Draft draft = new Draft();
        Sketch s = draft.core;
        Random random = Random.create(seed);
        int half = Math.max(2, radius / 2);
        double high = random.nextDouble() * Math.PI * 2.0;
        // the floor: a round of brick with holes in it
        for (int dz = -half; dz <= half; dz++) {
            for (int dx = -half; dx <= half; dx++) {
                if (Build.round(dx, dz, half) && random.nextInt(10) < 7) {
                    s.set(dx, -1, dz, BRICK);
                }
            }
        }
        // the wall: highest toward one side, falling away to nothing toward the other; the door to the south
        Sketch[] walls = new Sketch[8];
        for (int k = 0; k < 8; k++) {
            walls[k] = draft.extra();
        }
        for (int dz = -half - 1; dz <= half + 1; dz++) {
            for (int dx = -half - 1; dx <= half + 1; dx++) {
                if (!Build.rim(dx, dz, half)) {
                    continue;
                }
                double a = Math.atan2(dz, dx);
                double toward = (Math.cos(a - high) + 1.0) / 2.0;
                int height = (int)Math.round(toward * toward * 5.0 + random.nextDouble() * 1.4 - 0.4);
                boolean door = Math.abs(dx) <= 0 && dz > 0;
                if (door) {
                    continue;
                }
                Sketch stretch = walls[(int)Math.floor((a + Math.PI) / (Math.PI / 4.0)) & 7];
                for (int y = 0; y < height; y++) {
                    boolean window = height >= 3 && y == 1 && (dx + dz & 1) == 0 || height >= 5 && y == 3 && (dx + dz & 1) != 0;
                    // a course of pale stone runs round the tower where it still stands that high
                    stretch.set(dx, y, dz, window ? GLASS : y == 2 && height >= 4 ? CALCITE : BRICK);
                }
                // the plane has begun to take the highest of it back: leaves on the broken top
                if (height >= 4 && random.nextInt(3) == 0) {
                    stretch.set(dx, height, dz, leaves());
                    if (random.nextInt(3) == 0 && !Build.rim(dx - (int)Math.signum(dx), dz - (int)Math.signum(dz), half)) {
                        stretch.add(dx + (dx == 0 ? 0 : dx > 0 ? 1 : -1), height - 1, dz + (dz == 0 ? 0 : dz > 0 ? 1 : -1), leaves());
                    }
                }
                // what hangs over the low side: the top courses of the wall that was, in pieces
                if (toward < 0.45 && height <= 1 && random.nextInt(5) < 2) {
                    int from = 5 + random.nextInt(2);
                    s.set(dx, from, dz, BRICK);
                    if (random.nextBoolean()) {
                        s.set(dx, from + 1, dz, random.nextInt(4) == 0 ? GLASS : BRICK);
                    }
                    if (random.nextInt(3) == 0) {
                        s.set(dx, from - 1, dz, BRICK);
                    }
                }
            }
        }
        // the arch of the door: two posts and the stones across them, a pane in the keystone
        Sketch arch = draft.extra();
        for (int y = 0; y < 3; y++) {
            arch.set(-1, y, half, BRICK).set(1, y, half, BRICK);
        }
        arch.set(-1, 3, half, BRICK).set(0, 3, half, BRICK).set(1, 3, half, BRICK).set(0, 4, half, GLASS);
        // the stair: a few steps left of it, climbing along the inside of the high wall
        if (half >= 3) {
            Sketch steps = draft.extra();
            for (int k = 0; k < 4; k++) {
                double a = high - 0.9 + k * (1.0 / (half - 1.0));
                int x = (int)Math.round(Math.cos(a) * (half - 1.0)), z = (int)Math.round(Math.sin(a) * (half - 1.0));
                if (Math.abs(x) + Math.abs(z) <= 1) {
                    continue;
                }
                for (int y = 0; y <= k / 2; y++) {
                    steps.add(x, y, z, BRICK);
                }
            }
        }
        s.set(0, -1, 0, LODE);
        return draft;
    }

    // ------------------------------------------------------------------------------------------------ a bare island

    /** Standing stones: tall, thin, each leaning a little its own way, one or two with a cap of pale stone or a shard of moon glass; and two lodes in the ground. */
    public static Draft stones(long seed, int radius) {
        Draft draft = new Draft();
        Sketch s = draft.core;
        Random random = Random.create(seed);
        for (int n = 0; n < 3; n++) {
            double a = random.nextDouble() * Math.PI * 2.0, d = random.nextDouble() * (radius - 2.0);
            int x = (int)Math.round(Math.cos(a) * d), z = (int)Math.round(Math.sin(a) * d);
            int height = 1 + random.nextInt(4);
            if (n < 2) {
                s.set(x, -1, z, LODE);
                continue;
            }
            menhir(draft.extra(), random, x, z, height + 3);
        }
        // two more, lesser, and where there is room a gate of two with a stone across
        Random more = Random.create(seed ^ 0x51A1L);
        for (int n = 0; n < 2; n++) {
            double a = more.nextDouble() * Math.PI * 2.0, d = 2.0 + more.nextDouble() * (radius - 4.0);
            int x = (int)Math.round(Math.cos(a) * d), z = (int)Math.round(Math.sin(a) * d);
            if (!s.has(x, -1, z) && !s.has(x, 0, z)) {
                menhir(draft.extra(), more, x, z, 2 + more.nextInt(3));
            }
        }
        if (radius >= 7 && more.nextBoolean()) {
            double a = more.nextDouble() * Math.PI * 2.0;
            int x = (int)Math.round(Math.cos(a) * (radius - 3.0)), z = (int)Math.round(Math.sin(a) * (radius - 3.0));
            boolean alongX = Math.abs(Math.sin(a)) > Math.abs(Math.cos(a));
            int ox = alongX ? 2 : 0, oz = alongX ? 0 : 2;
            if (!s.has(x - ox, 0, z - oz) && !s.has(x + ox, 0, z + oz)) {
                Sketch gate = draft.extra();
                gate.post(x - ox, 0, z - oz, 3, STONE).post(x + ox, 0, z + oz, 3, STONE);
                for (int k = -2; k <= 2; k++) {
                    gate.set(x + (alongX ? k : 0), 3, z + (alongX ? 0 : k), Math.abs(k) == 2 ? Build.slab(Blocks.QUARTZ_SLAB, false) : CALCITE);
                }
            }
        }
        return draft;
    }

    private static void menhir(Sketch s, Random random, int x, int z, int height) {
        Direction lean = Direction.fromHorizontal(random.nextInt(4));
        int bend = height >= 4 ? height - 2 : height + 1;
        for (int y = 0; y < height; y++) {
            int ox = y >= bend ? lean.getOffsetX() : 0, oz = y >= bend ? lean.getOffsetZ() : 0;
            s.set(x + ox, y, z + oz, STONE);
            if (y == bend) {
                s.add(x, y, z, STONE);                 // where it leans, the stone below carries it
            }
        }
        int ox = height > bend ? lean.getOffsetX() : 0, oz = height > bend ? lean.getOffsetZ() : 0;
        int cap = random.nextInt(3);
        if (cap == 0) {
            s.set(x + ox, height, z + oz, GLASS);
        } else if (cap == 1) {
            s.set(x + ox, height, z + oz, CALCITE);
        }
    }

    // ------------------------------------------------------------------------------------------------ oddities

    /** A stair of white stone that goes up to a door standing in the air, and stops there. */
    public static Draft stair(long seed) {
        Draft draft = new Draft();
        Sketch s = draft.core;
        for (int n = 0; n < 6; n++) {
            int x = -2 + n;
            s.set(x, n, 0, Build.stair(Blocks.QUARTZ_STAIRS, Direction.EAST, false));
            if (n > 0) {
                // each step rests on a hung one, and every third on a column: it is lighter than it should be
                s.set(x, n - 1, 0, Build.stair(Blocks.QUARTZ_STAIRS, Direction.WEST, true));
            }
            if (n == 2 || n == 4) {
                s.post(x, 0, 0, n - 1, Build.pillar(Blocks.QUARTZ_PILLAR, Direction.Axis.Y));
            }
        }
        // the landing, and the door on it, in a frame with a lamp over
        s.set(4, 5, 0, Build.slab(Blocks.QUARTZ_SLAB, true)).set(5, 5, 0, Build.slab(Blocks.QUARTZ_SLAB, true));
        s.set(5, 6, 0, Blocks.OAK_DOOR.getDefaultState().with(DoorBlock.HALF, DoubleBlockHalf.LOWER).with(DoorBlock.FACING, Direction.WEST));
        s.set(5, 7, 0, Blocks.OAK_DOOR.getDefaultState().with(DoorBlock.HALF, DoubleBlockHalf.UPPER).with(DoorBlock.FACING, Direction.WEST));
        s.set(5, 8, 0, Build.slab(Blocks.QUARTZ_SLAB, false));
        s.set(5, 9, 0, ROD);
        return draft;
    }

    /** A door without walls: in a frame of white stone, a lamp hung by it, a flower in a pot at either side as if someone lived here. */
    public static Draft door(long seed) {
        Draft draft = new Draft();
        Sketch s = draft.core;
        Random random = Random.create(seed);
        s.set(0, -1, 0, QUARTZ);
        s.set(0, 0, 0, Blocks.OAK_DOOR.getDefaultState().with(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        s.set(0, 1, 0, Blocks.OAK_DOOR.getDefaultState().with(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        s.post(-1, 0, 0, 2, Build.pillar(Blocks.QUARTZ_PILLAR, Direction.Axis.Y)).post(1, 0, 0, 2, Build.pillar(Blocks.QUARTZ_PILLAR, Direction.Axis.Y));
        s.set(-1, 2, 0, Build.stair(Blocks.QUARTZ_STAIRS, Direction.EAST, false)).set(1, 2, 0, Build.stair(Blocks.QUARTZ_STAIRS, Direction.WEST, false));
        s.set(0, 2, 0, Blocks.CHISELED_QUARTZ_BLOCK.getDefaultState());
        s.set(0, 3, 0, ROD);
        int side = random.nextBoolean() ? 1 : -1;
        draft.extra().set(side * 2, 0, 0, Blocks.POTTED_ALLIUM.getDefaultState());
        draft.extra().set(-side * 2, 0, 0, random.nextBoolean() ? Blocks.POTTED_AZURE_BLUET.getDefaultState() : Blocks.POTTED_LILY_OF_THE_VALLEY.getDefaultState());
        return draft;
    }

    /** A well the rain rises out of: the well, and round it a low ring of pale stone, broken toward one side, with a lamp on its highest piece. */
    public static Draft well(long seed) {
        Draft draft = new Draft();
        Sketch s = draft.core;
        Random random = Random.create(seed);
        s.set(0, 0, 0, ModBlocks.RAIN_WELL.getDefaultState());
        int gap = random.nextInt(8);
        int n = 0;
        for (int dz = -2; dz <= 2; dz++) {
            for (int dx = -2; dx <= 2; dx++) {
                if (Build.rim(dx, dz, 2) && (Math.abs(dx) == 2 || Math.abs(dz) == 2)) {
                    int k = n++;
                    if (k % 12 == gap || k % 12 == (gap + 1) % 12 || k % 12 == (gap + 6) % 12) {
                        continue;
                    }
                    Sketch piece = draft.extra().set(dx, 0, dz, Blocks.DIORITE_WALL.getDefaultState());
                    if (k % 12 == (gap + 3) % 12) {
                        piece.set(dx, 1, dz, lantern(false));
                    }
                }
            }
        }
        return draft;
    }

    // ------------------------------------------------------------------------------------------------ the mirror lake

    /**
     * A mirror lake: still water set into the island, and standing in it a moon gate, a ring of moon glass tall enough to walk
     * through. Sleep grass and a few stones on its banks, and a short landing of sleep wood with a lamp on a post.
     */
    public static Draft lake(long seed) {
        Draft draft = new Draft();
        Sketch s = draft.core;
        Random random = Random.create(seed);
        for (int dz = -6; dz <= 6; dz++) {
            for (int dx = -6; dx <= 6; dx++) {
                int far = dx * dx + dz * dz;
                if (far <= 13) {
                    s.set(dx, -1, dz, ModBlocks.MIRROR_WATER.getDefaultState());
                } else if (far <= 34 && (PlaneField.hash(seed + 21, dx, dz) & 3) == 0) {
                    s.set(dx, 0, dz, GRASS);
                }
            }
        }
        // the moon gate, across the lake from west to east or from north to south
        boolean alongX = random.nextBoolean();
        Sketch gate = draft.extra();
        for (int a = -3; a <= 3; a++) {
            for (int up = 0; up <= 6; up++) {
                double d = Math.sqrt(a * a + (up - 3) * (up - 3));
                if (d <= 3.5 && d > 2.5) {
                    gate.set(alongX ? a : 0, up, alongX ? 0 : a, (a + up & 3) == 0 ? Blocks.WHITE_STAINED_GLASS.getDefaultState() : GLASS);
                }
            }
        }
        // stones on the bank
        for (int n = 0; n < 3; n++) {
            double a = random.nextDouble() * Math.PI * 2.0;
            int x = (int)Math.round(Math.cos(a) * 5.0), z = (int)Math.round(Math.sin(a) * 5.0);
            Sketch stone = draft.extra().set(x, 0, z, STONE);
            if (random.nextBoolean()) {
                stone.set(x, 1, z, Build.slab(Blocks.QUARTZ_SLAB, false));
            }
        }
        // the landing: three planks out from the bank on the side the gate does not cross, a post, a lamp
        int sx = alongX ? 0 : 1, sz = alongX ? 1 : 0;
        for (int k = 4; k <= 5; k++) {
            s.set(sx * k, -1, sz * k, PLANKS);
        }
        draft.extra().set(sx * 5 + sz, 0, sz * 5 + sx, Blocks.BIRCH_FENCE.getDefaultState()).set(sx * 5 + sz, 1, sz * 5 + sx, lantern(false));
        return draft;
    }

    // ------------------------------------------------------------------------------------------------ the shoal of the lost

    /**
     * A shoal of the lost: a pale beach strewn with what others have let fall. Among the heaps lie bigger things that came the same
     * way out of the waking world: the ribs of a boat, a door half sunk in the sand, a signpost with its lamp still burning.
     */
    public static Draft shoal(long seed, int radius) {
        Draft draft = new Draft();
        Sketch s = draft.core;
        Random random = Random.create(seed);
        // sand lies over the stone in drifts, bare stone showing between them; here and there it has set hard
        double p1 = (seed & 255) / 40.0, p2 = (seed >> 8 & 255) / 40.0, p3 = (seed >> 16 & 255) / 40.0;
        for (int dz = -radius; dz <= radius; dz++) {
            for (int dx = -radius; dx <= radius; dx++) {
                double drift = Math.sin(dx * 0.55 + p1) + Math.sin(dz * 0.47 + p2) + Math.sin((dx + dz) * 0.33 + p3);
                if (drift > -0.5) {
                    s.set(dx, -1, dz, drift > 1.6 ? Blocks.CUT_SANDSTONE.getDefaultState() : Blocks.SMOOTH_SANDSTONE.getDefaultState());
                }
            }
        }
        for (int n = 0; n < 9; n++) {
            double a = random.nextDouble() * Math.PI * 2.0, d = 2.5 + random.nextDouble() * (radius - 4.5);
            int x = (int)Math.round(Math.cos(a) * d), z = (int)Math.round(Math.sin(a) * d);
            int kind = random.nextInt(4);
            s.set(x, 0, z, ModBlocks.LOST_HEAP.getDefaultState().with(PlaceBlocks.LostHeap.KIND, kind));
        }
        Random more = Random.create(seed ^ 0xB0A7L);
        Sketch boat = draft.extra();
        // the boat: a keel, and ribs that curve up from it, on the side of the island away from the middle
        double a = more.nextDouble() * Math.PI * 2.0;
        int bx = (int)Math.round(Math.cos(a) * (radius - 4.5)), bz = (int)Math.round(Math.sin(a) * (radius - 4.5));
        // it lies with its stem toward the middle of the island: so it stands in no one's way round, and shuts nothing off behind it
        boolean alongX = Math.abs(Math.cos(a)) >= Math.abs(Math.sin(a));
        for (int k = -3; k <= 3; k++) {
            int x = bx + (alongX ? k : 0), z = bz + (alongX ? 0 : k);
            if (s.has(x, 0, z)) {
                continue;
            }
            // the keel, turned up at stem and stern
            boat.set(x, 0, z, Math.abs(k) == 3 ? Build.stair(Blocks.SPRUCE_STAIRS, alongX ? (k > 0 ? Direction.EAST : Direction.WEST) : (k > 0 ? Direction.SOUTH : Direction.NORTH), false)
                : Build.slab(Blocks.SPRUCE_SLAB, false));
            if (Math.abs(k) <= 2 && k % 2 == 0) {
                for (int side = -1; side <= 1; side += 2) {
                    int rx = x + (alongX ? 0 : side), rz = z + (alongX ? side : 0);
                    Direction out = alongX ? (side < 0 ? Direction.NORTH : Direction.SOUTH) : (side < 0 ? Direction.WEST : Direction.EAST);
                    boat.add(rx, 0, rz, Build.stair(Blocks.SPRUCE_STAIRS, out, false));
                    boat.add(rx + out.getOffsetX(), 1, rz + out.getOffsetZ(), Build.stair(Blocks.SPRUCE_STAIRS, out.getOpposite(), true));
                    if (k == 0 || more.nextBoolean()) {
                        boat.add(rx + out.getOffsetX(), 2, rz + out.getOffsetZ(), Blocks.SPRUCE_FENCE.getDefaultState());
                    }
                }
            }
        }
        // what is left of the mast
        if (!boat.has(bx, 1, bz) && !s.has(bx, 0, bz)) {
            boat.post(bx, 1, bz, 2 + more.nextInt(2), Blocks.SPRUCE_FENCE.getDefaultState());
        }
        // the signpost
        double b = a + Math.PI * (0.6 + more.nextDouble() * 0.8);
        int px = (int)Math.round(Math.cos(b) * (radius - 3.5)), pz = (int)Math.round(Math.sin(b) * (radius - 3.5));
        if (!s.has(px, 0, pz)) {
            draft.extra().post(px, 0, pz, 3, Blocks.OAK_FENCE.getDefaultState()).set(px, 3, pz, lantern(false));
        }
        // the door, sunk to its lintel, and a bell that fell with it
        double c = a + Math.PI * (1.4 + more.nextDouble() * 0.4);
        int dx = (int)Math.round(Math.cos(c) * (radius - 5.0)), dz = (int)Math.round(Math.sin(c) * (radius - 5.0));
        if (!s.has(dx, 0, dz) && (dx != 0 || dz != 0)) {
            // a trapdoor stood on end in the sand: the top of a door, the rest of it under
            draft.extra().set(dx, 0, dz, Blocks.OAK_TRAPDOOR.getDefaultState().with(Properties.OPEN, true).with(Properties.HORIZONTAL_FACING, Direction.fromHorizontal(more.nextInt(4))));
        }
        return draft;
    }

    // ------------------------------------------------------------------------------------------------ the riddle of the doors

    /**
     * What stands about the doors of a riddle: a round of white steps under the moon dial, a slender column with a light on it in each
     * quarter between the doors, and a lintel over every door, so that each is a gate. The dial and the doors themselves are set by
     * the one who keeps the riddle.
     */
    public static Draft riddle(long seed) {
        Draft draft = new Draft();
        Sketch s = draft.core;
        for (int dz = -1; dz <= 1; dz++) {
            for (int dx = -1; dx <= 1; dx++) {
                s.set(dx, -1, dz, QUARTZ);
            }
        }
        for (int[] at : Riddles.AT) {
            s.set(at[0], -1, at[1], QUARTZ);
            s.set(at[0], 2, at[1], Build.slab(Blocks.QUARTZ_SLAB, false));
            // the paving runs from the dial out to each door
            for (int k = 2; k < Riddles.REACH; k++) {
                s.set(Integer.signum(at[0]) * k, -1, Integer.signum(at[1]) * k, Blocks.CHISELED_QUARTZ_BLOCK.getDefaultState());
            }
        }
        for (int[] c : new int[][]{{-2, -2}, {2, -2}, {-2, 2}, {2, 2}}) {
            s.set(c[0], -1, c[1], QUARTZ);
            draft.extra().post(c[0], 0, c[1], 2, Build.pillar(Blocks.QUARTZ_PILLAR, Direction.Axis.Y)).set(c[0], 2, c[1], GLASS).set(c[0], 3, c[1], ROD);
        }
        // over the dial a ring of moon glass hangs on nothing, a rod of light let down from each quarter of it
        s.ring(0, 5, 0, 2, GLASS);
        for (Direction d : Direction.Type.HORIZONTAL) {
            s.set(d.getOffsetX() * 2, 4, d.getOffsetZ() * 2, ROD.with(Properties.FACING, Direction.DOWN));
        }
        return draft;
    }

    // ------------------------------------------------------------------------------------------------ a tree of the groves

    /**
     * A sleep tree. No two stand alike: one is tall with its leaves in tiers, one has a trunk that steps aside half way up, one is
     * low and broad. Each bears a fruit of light somewhere in its head. The trunk rises from (0, 0, 0).
     */
    public static Draft tree(long seed, int height) {
        Draft draft = new Draft();
        Sketch s = draft.core;
        Random random = Random.create(seed);
        int form = random.nextInt(3);
        int tx = 0, tz = 0;
        Direction lean = Direction.fromHorizontal(random.nextInt(4));
        int tall = form == 0 ? height + 2 : form == 2 ? Math.max(3, height - 1) : height;
        for (int y = 0; y < tall; y++) {
            if (form == 1 && y == tall / 2) {
                // the trunk steps aside: a piece of it lies along the way it goes
                tx += lean.getOffsetX();
                tz += lean.getOffsetZ();
                s.set(tx, y - 1, tz, log(lean.getAxis()));
            }
            s.set(tx, y, tz, log(Direction.Axis.Y));
        }
        int crown = tall - 1;
        if (form == 0) {
            // tiers: three rounds of leaves, each smaller than the one below, with bare trunk between
            head(s, random, tx, crown - 3, tz, 2, 1);
            head(s, random, tx, crown - 1, tz, 2, 1);
            head(s, random, tx, crown + 1, tz, 1, 1);
        } else if (form == 2) {
            head(s, random, tx, crown, tz, 3, 2);
            head(s, random, tx, crown + 1, tz, 2, 1);
        } else {
            head(s, random, tx, crown, tz, 2, 2);
            head(s, random, tx, crown + 2, tz, 1, 1);
        }
        // the fruit: hung under the leaves on one side
        Direction side = Direction.fromHorizontal(random.nextInt(4));
        int fx = tx + side.getOffsetX() * 2, fz = tz + side.getOffsetZ() * 2;
        for (int y = crown + 1; y >= 1; y--) {
            if (s.has(fx, y, fz) && !s.has(fx, y - 1, fz)) {
                s.set(fx, y - 1, fz, Blocks.OCHRE_FROGLIGHT.getDefaultState());
                break;
            }
        }
        return draft;
    }

    // ------------------------------------------------------------------------------------------------ more oddities, a mountain, small things

    /** An arch that leads from nowhere to nowhere: two piers of pale stone, a round head on them, and a bell hung in it. */
    public static Draft arch(long seed) {
        Draft draft = new Draft();
        Sketch s = draft.core;
        Random random = Random.create(seed);
        int tall = 4 + random.nextInt(2);
        for (int x = -2; x <= 2; x += 4) {
            s.post(x, 0, 0, tall, QUARTZ);
            s.set(x, 0, 0, Blocks.CHISELED_QUARTZ_BLOCK);
        }
        s.set(-1, tall, 0, Build.stair(Blocks.QUARTZ_STAIRS, Direction.WEST, true)).set(1, tall, 0, Build.stair(Blocks.QUARTZ_STAIRS, Direction.EAST, true));
        s.set(-2, tall, 0, QUARTZ).set(2, tall, 0, QUARTZ);
        for (int x = -1; x <= 1; x++) {
            s.set(x, tall + 1, 0, x == 0 ? Blocks.CHISELED_QUARTZ_BLOCK.getDefaultState() : QUARTZ);
        }
        s.set(-2, tall + 1, 0, Build.stair(Blocks.QUARTZ_STAIRS, Direction.EAST, false)).set(2, tall + 1, 0, Build.stair(Blocks.QUARTZ_STAIRS, Direction.WEST, false));
        s.set(0, tall, 0, Blocks.BELL.getDefaultState().with(net.minecraft.block.BellBlock.ATTACHMENT, net.minecraft.block.enums.Attachment.CEILING));
        s.set(0, tall + 2, 0, ROD);
        draft.extra().set(-3, 0, 0, leaves()).set(-2, tall + 1, 1, leaves());
        return draft;
    }

    /** A street lamp and a bench under it, as on a street that is not here. */
    public static Draft lamp(long seed) {
        Draft draft = new Draft();
        Sketch s = draft.core;
        Random random = Random.create(seed);
        Direction arm = Direction.fromHorizontal(random.nextInt(4));
        s.set(0, 0, 0, Blocks.POLISHED_BLACKSTONE_WALL);
        for (int y = 1; y <= 3; y++) {
            s.set(0, y, 0, Blocks.DARK_OAK_FENCE);
        }
        s.set(arm.getOffsetX(), 3, arm.getOffsetZ(), Blocks.DARK_OAK_FENCE);
        s.set(arm.getOffsetX(), 2, arm.getOffsetZ(), lantern(true));
        s.set(0, 4, 0, Build.slab(Blocks.DARK_OAK_SLAB, false));
        Direction side = arm.rotateYClockwise();
        Sketch bench = draft.extra();
        for (int k = -1; k <= 1; k++) {
            bench.set(arm.getOffsetX() * 2 + side.getOffsetX() * k, 0, arm.getOffsetZ() * 2 + side.getOffsetZ() * k, Build.stair(Blocks.SPRUCE_STAIRS, arm, false));
        }
        return draft;
    }

    /** Stones that do not lie on anything: they climb round a marked stone in a turning stair, the highest of them of moon glass. */
    public static Draft floaters(long seed) {
        Draft draft = new Draft();
        Sketch s = draft.core;
        Random random = Random.create(seed);
        s.set(0, -1, 0, Blocks.CHISELED_QUARTZ_BLOCK);
        double turn = random.nextDouble() * Math.PI * 2.0;
        int count = 6 + random.nextInt(3);
        for (int n = 0; n < count; n++) {
            double a = turn + n * 0.9, r = 2.2 + n * 0.25;
            int x = (int)Math.round(Math.cos(a) * r), z = (int)Math.round(Math.sin(a) * r), y = 2 + n;
            BlockState stone = n == count - 1 ? GLASS : n % 3 == 1 ? CALCITE : STONE;
            s.set(x, y, z, stone);
            if (random.nextInt(3) == 0) {
                s.set(x, y - 1, z, Blocks.AMETHYST_CLUSTER.getDefaultState().with(Properties.FACING, Direction.DOWN));
            }
            if (n == count - 1) {
                s.set(x, y + 1, z, ROD);
            }
        }
        return draft;
    }

    /** Someone's bedroom, without its walls: a couch of stone, a table by its head with a candle, a rug, and the frame of a door standing by itself. */
    public static Draft bedroom(long seed) {
        Draft draft = new Draft();
        Sketch s = draft.core;
        Random random = Random.create(seed);
        s.set(0, 0, 0, ModBlocks.STONE_BED.getDefaultState().with(net.minecraft.block.HorizontalFacingBlock.FACING, Direction.SOUTH));
        s.set(0, 0, 1, ModBlocks.STONE_BED.getDefaultState().with(net.minecraft.block.HorizontalFacingBlock.FACING, Direction.SOUTH));
        s.set(1, 0, 0, Blocks.SPRUCE_FENCE).set(1, 1, 0, Blocks.SPRUCE_PRESSURE_PLATE);
        s.set(-1, 0, 0, Blocks.PURPLE_CARPET).set(-1, 0, 1, Blocks.WHITE_CARPET);
        Sketch frame = draft.extra();
        int dz = random.nextBoolean() ? 3 : -2;
        frame.post(-1, 0, dz, 3, log(Direction.Axis.Y)).post(1, 0, dz, 3, log(Direction.Axis.Y));
        frame.set(-1, 3, dz, log(Direction.Axis.X)).set(0, 3, dz, log(Direction.Axis.X)).set(1, 3, dz, log(Direction.Axis.X));
        draft.extra().set(2, 0, 1, Blocks.BOOKSHELF).set(2, 1, 1, Blocks.WHITE_CANDLE.getDefaultState().with(net.minecraft.block.CandleBlock.CANDLES, 2).with(net.minecraft.block.CandleBlock.LIT, true));
        return draft;
    }

    /** A bell on a post, in a ring of candles: whoever rang it last is not here. */
    public static Draft bell(long seed) {
        Draft draft = new Draft();
        Sketch s = draft.core;
        Random random = Random.create(seed);
        s.set(0, 0, 0, Blocks.POLISHED_BLACKSTONE_WALL).set(0, 1, 0, Blocks.BELL);
        for (int n = 0; n < 6; n++) {
            double a = n * Math.PI / 3.0 + 0.3;
            int x = (int)Math.round(Math.cos(a) * 2.4), z = (int)Math.round(Math.sin(a) * 2.4);
            s.set(x, 0, z, Blocks.WHITE_CANDLE.getDefaultState().with(net.minecraft.block.CandleBlock.CANDLES, 1 + random.nextInt(3)).with(net.minecraft.block.CandleBlock.LIT, random.nextInt(4) != 0));
        }
        return draft;
    }

    /** A table for two under a great sunshade of striped cloth, where no sun is. */
    public static Draft parasol(long seed) {
        Draft draft = new Draft();
        Sketch s = draft.core;
        s.set(0, 0, 0, Blocks.BIRCH_FENCE).set(0, 1, 0, Blocks.BIRCH_FENCE).set(0, 2, 0, Blocks.BIRCH_FENCE).set(0, 3, 0, Blocks.BIRCH_FENCE);
        for (int dz = -2; dz <= 2; dz++) {
            for (int dx = -2; dx <= 2; dx++) {
                if (Build.round(dx, dz, 2)) {
                    boolean rim = Build.rim(dx, dz, 2);
                    int eighth = (int)Math.floor((Math.atan2(dz, dx) + Math.PI) / (Math.PI / 4.0) + 0.5) & 7;
                    s.set(dx, rim ? 3 : 4, dz, eighth % 2 == 0 ? WOOL : Blocks.PURPLE_WOOL.getDefaultState());
                }
            }
        }
        s.set(0, 5, 0, Blocks.GOLD_BLOCK.getDefaultState());
        Sketch seats = draft.extra();
        seats.set(1, 0, 0, Build.stair(Blocks.BIRCH_STAIRS, Direction.EAST, false));
        draft.extra().set(-1, 0, 0, Build.stair(Blocks.BIRCH_STAIRS, Direction.WEST, false));
        return draft;
    }

    /**
     * A mountain on a bare island: a crag of the island's own stone a third of the island across, set off its middle, pale at the
     * top, with a crystal on its point and ledges one can climb by. Where the whole crag would shut a way, a smaller one stands.
     */
    public static Draft peak(long seed, int radius) {
        Draft draft = new Draft();
        Random random = Random.create(seed);
        double a = random.nextDouble() * Math.PI * 2.0;
        for (int size = 0; size < 2; size++) {
            // the greater crag first; if it does not fit, the lesser alone is kept
            Sketch s = draft.extra();
            double reach = size == 0 ? Math.max(3.0, radius / 2.2) : Math.max(2.0, radius / 4.0), off = radius - reach - 2.2;
            int cx = (int)Math.round(Math.cos(a) * off), cz = (int)Math.round(Math.sin(a) * off), tall = (int)Math.round(reach * (size == 0 ? 2.9 : 1.8));
            for (int dz = -(int)reach - 1; dz <= reach + 1; dz++) {
                for (int dx = -(int)reach - 1; dx <= reach + 1; dx++) {
                    double far = Math.sqrt(dx * dx + dz * dz) / reach;
                    if (far > 1.0) {
                        continue;
                    }
                    // ledges: the height comes down in steps of two, roughened
                    int high = (int)Math.round(Math.pow(1.0 - far, 1.15) * tall + (PlaneField.hash(seed + 3, cx + dx, cz + dz) & 1));
                    high = high > 3 ? high / 2 * 2 + (int)(PlaneField.hash(seed + 5, cx + dx >> 1, cz + dz >> 1) & 1) : high;
                    for (int y = 0; y < high; y++) {
                        boolean cap = y >= tall * 0.62, seam = y == 2 && high > 4 && (PlaneField.hash(seed + 7, cx + dx >> 1, cz + dz >> 1) & 3) != 0;
                        s.set(cx + dx, y, cz + dz, cap || seam ? CALCITE : STONE);
                    }
                    if (high > 0 && dx == 0 && dz == 0) {
                        s.set(cx, high, cz, Blocks.AMETHYST_CLUSTER.getDefaultState());
                    } else if (high >= 2 && high < tall * 0.5 && (PlaneField.hash(seed + 11, cx + dx, cz + dz) & 15) == 0) {
                        s.set(cx + dx, high, cz + dz, GRASS);
                    }
                }
            }
        }
        draft.core.set(0, -1, 0, LODE);
        return draft;
    }

    /**
     * The ground of an island is not all level. Where the plane has its relief, a bare island or one of the oddities has a low rise
     * or two of its own stone off its middle: a block high at the rim, two in the middle of a wide one, rough at the edge, with a
     * tuft of grass or a pale stone on it. Each is a piece the island can do without, and stands only where it shuts no ground off.
     */
    public static Draft rises(Draft draft, long seed, int radius, boolean strict) {
        if (!PlaneField.relief || radius < 5) {
            return draft;
        }
        Random random = Random.create(seed ^ 0x72697365L);
        int count = 1 + random.nextInt(radius >= 9 ? 3 : 2);
        Sketch stands = draft.whole();
        for (int n = 0, tries = 0; n < count && tries < 24; tries++) {
            double a = random.nextDouble() * Math.PI * 2.0, off = radius * (0.35 + random.nextDouble() * 0.4), reach = 1.3 + random.nextDouble() * Math.min(2.0, (radius - 4) / 3.0);
            // (not over the middle of the island: that is where one looks for the island's ground, and where a rift over it hangs)
            if (off < reach + 2.0) {
                continue;
            }
            Sketch rise = new Sketch();
            rise(rise, seed + tries * 17L, (int)Math.round(Math.cos(a) * off), (int)Math.round(Math.sin(a) * off), reach);
            // nothing is buried in it and no lode is hidden under it; among the things of an oddity it lies a step clear of them all,
            // while a standing stone or the foot of a crag may well rise out of one
            boolean[] clear = {true};
            int ring = strict ? 1 : 0;
            rise.each((p, state) -> {
                for (int dz = -ring; dz <= ring && clear[0]; dz++) {
                    for (int dx = -ring; dx <= ring && clear[0]; dx++) {
                        clear[0] = !stands.has(p.getX() + dx, -1, p.getZ() + dz) && (!strict || !stands.has(p.getX() + dx, p.getY(), p.getZ() + dz) && !stands.has(p.getX() + dx, p.getY() + 1, p.getZ() + dz));
                    }
                }
            });
            if (!clear[0]) {
                continue;
            }
            n++;
            Sketch piece = draft.extra();
            rise.each((p, state) -> {
                piece.set(p.getX(), p.getY(), p.getZ(), state);
                stands.add(p.getX(), p.getY(), p.getZ(), state);
            });
        }
        return draft;
    }

    /** One low rise of the ground, drawn about a spot: see {@link #rises}. */
    public static void rise(Sketch s, long seed, int cx, int cz, double reach) {
        for (int dz = -(int)reach - 1; dz <= reach + 1; dz++) {
            for (int dx = -(int)reach - 1; dx <= reach + 1; dx++) {
                long h = PlaneField.hash(seed + 41, cx + dx, cz + dz);
                double far = Math.sqrt(dx * dx + dz * dz) + ((h & 3) - 1.5) * 0.3;
                if (far > reach) {
                    continue;
                }
                int high = reach >= 2.7 && far < reach - 1.7 ? 2 : 1;
                for (int y = 0; y < high; y++) {
                    s.set(cx + dx, y, cz + dz, (h >> 4 & 15) == 0 ? CALCITE : STONE);
                }
                // sleep grass does not stand on pale stone: a tuft only where the rise is the island's own stone
                if ((h >> 8 & 7) == 0 && (h >> 4 & 15) != 0) {
                    s.set(cx + dx, high, cz + dz, GRASS);
                }
            }
        }
    }

    /**
     * A small thing such as lies about on the plane: one of a dozen, a block or two high, standing on one spot. Which one is drawn
     * by lot, and of some kinds no two are alike.
     */
    public static Sketch trinket(Random random) {
        Sketch s = new Sketch();
        switch (random.nextInt(12)) {
            case 0 -> s.set(0, 0, 0, STONE).set(0, 1, 0, lantern(false));
            case 1 -> s.set(0, 0, 0, Blocks.WHITE_CANDLE.getDefaultState().with(net.minecraft.block.CandleBlock.CANDLES, 1 + random.nextInt(4)).with(net.minecraft.block.CandleBlock.LIT, true));
            case 2 -> s.set(0, 0, 0, CALCITE).set(0, 1, 0, (random.nextBoolean() ? Blocks.POTTED_ALLIUM : random.nextBoolean() ? Blocks.POTTED_AZURE_BLUET : Blocks.POTTED_FERN).getDefaultState());
            case 3 -> s.set(0, 0, 0, Blocks.AMETHYST_BLOCK).set(0, 1, 0, (random.nextBoolean() ? Blocks.AMETHYST_CLUSTER : Blocks.LARGE_AMETHYST_BUD).getDefaultState());
            case 4 -> s.set(0, 0, 0, Blocks.BIRCH_FENCE).set(0, 1, 0, ModBlocks.MOTH_LANTERN.getDefaultState());
            case 5 -> s.set(0, 0, 0, Blocks.CHISELED_QUARTZ_BLOCK).set(0, 1, 0, ROD);
            case 6 -> s.set(0, 0, 0, STONE).set(0, 1, 0, random.nextBoolean() ? CALCITE : Build.slab(Blocks.QUARTZ_SLAB, false));
            case 7 -> {
                s.set(0, 0, 0, GLASS);
                if (random.nextInt(3) == 0) {
                    s.set(0, 1, 0, GLASS);
                }
            }
            case 8 -> s.set(0, 0, 0, Blocks.BARREL.getDefaultState().with(Properties.FACING, Direction.UP)).set(0, 1, 0, Blocks.WHITE_CANDLE.getDefaultState().with(net.minecraft.block.CandleBlock.LIT, true));
            case 9 -> s.set(0, 0, 0, log(Direction.Axis.Y)).set(0, 1, 0, leaves());
            case 10 -> s.set(0, 0, 0, Blocks.DECORATED_POT);
            default -> s.set(0, 0, 0, Blocks.QUARTZ_PILLAR.getDefaultState()).set(0, 1, 0, Build.stair(Blocks.QUARTZ_STAIRS, Direction.fromHorizontal(random.nextInt(4)), false));
        }
        return s;
    }

    // ------------------------------------------------------------------------------------------------ the first dream

    private static final BlockState TIMBER = Blocks.STRIPPED_OAK_LOG.getDefaultState();

    private static BlockState timber(Direction.Axis axis) {
        return TIMBER.with(Properties.AXIS, axis);
    }

    /** A stretch of the wall of his room: plaster between timbers, as high as is left of it here. */
    private static void wall(Sketch s, int x, int z, int height, boolean post) {
        for (int y = 0; y < height; y++) {
            s.set(x, y, z, post ? timber(Direction.Axis.Y) : CALCITE);
        }
    }

    /**
     * What stands on the island of the first dream, drawn as one comes to it: the bridge lands at the north, on the rows 0 and 1, and
     * one walks south. The floor of his room is seven by seven about the middle; the bed lies across the middle, its head to the
     * east, a lamp either side of the head; his tree stands at (0, 0, 3) and he sits before it at (0, 0, 2). None of that is moved.
     * Around it is what is left of the room as he remembers it: timbers and plaster, higher at the back, a window of moon glass, a
     * shelf with a candle, a table, a runner from the door; and the tree has grown through the back wall and over all of it.
     */
    public static Sketch firstIsle(long seed) {
        Sketch s = new Sketch();
        Random random = Random.create(seed);
        // the walls: the west one with the window, the east one fallen in the middle, the back one burst by the tree
        int[] west = {1, 2, 3, 3, 3, 2, 3}, east = {2, 3, 1, 0, 0, 2, 3}, back = {3, 2, 1, 0, 0, 0, 1, 2, 3};
        for (int z = -3; z <= 3; z++) {
            wall(s, -4, z, west[z + 3], z == -3 || z == 3);
            wall(s, 4, z, east[z + 3], z == -3 || z == 3);
        }
        s.set(-4, 1, 0, GLASS);
        s.set(4, 1, -2, GLASS);
        for (int x = -4; x <= 4; x++) {
            wall(s, x, 4, back[x + 4] + (Math.abs(x) == 4 ? 2 : 0), Math.abs(x) == 4);
        }
        // the corner by the door that still stands, and the stump of the other
        wall(s, -4, -4, 2, true);
        wall(s, 4, -4, 4, true);
        s.set(-3, 0, -4, CALCITE);
        s.set(3, 0, -4, CALCITE);
        s.set(3, 1, -4, CALCITE);
        // a beam is left of the roof, from the back corner out over the room, and a lamp hangs from it
        for (int x = 1; x <= 3; x++) {
            s.set(x, 5, 4, timber(Direction.Axis.X));
        }
        s.set(4, 5, 4, timber(Direction.Axis.X));
        s.set(4, 5, 3, timber(Direction.Axis.Z));
        s.set(4, 5, 2, timber(Direction.Axis.Z));
        s.set(2, 4, 4, lantern(true));
        // what was in the room: the shelf, a candle burnt low on it, a flower someone still waters; the table and the chair
        s.set(-3, 0, 1, Blocks.BOOKSHELF);
        s.set(-3, 0, 2, Blocks.BOOKSHELF);
        s.set(-3, 1, 2, Blocks.BOOKSHELF);
        s.set(-3, 1, 1, Blocks.WHITE_CANDLE.getDefaultState().with(net.minecraft.block.CandleBlock.CANDLES, 3).with(net.minecraft.block.CandleBlock.LIT, true));
        s.set(-3, 2, 2, Blocks.POTTED_ALLIUM);
        s.set(3, 0, -3, Blocks.OAK_FENCE);
        s.set(3, 1, -3, Blocks.OAK_PRESSURE_PLATE);
        s.set(2, 0, -3, Build.stair(Blocks.OAK_STAIRS, Direction.WEST, false));
        // the runner from where the door was to the bed
        for (int z = -3; z <= -1; z++) {
            s.set(-1, 0, z, z == -3 ? Blocks.WHITE_CARPET.getDefaultState() : Blocks.PURPLE_CARPET.getDefaultState());
            s.set(0, 0, z, z == -3 ? Blocks.WHITE_CARPET.getDefaultState() : Blocks.PURPLE_CARPET.getDefaultState());
        }
        // the tree: old, its roots over the floor and through the wall, three boughs, and its head over the whole room
        int tall = 10;
        for (int y = 0; y < tall; y++) {
            s.set(0, y, 3, log(Direction.Axis.Y));
        }
        s.set(-1, 0, 3, log(Direction.Axis.X));
        s.set(1, 0, 3, log(Direction.Axis.X));
        s.set(0, 0, 4, log(Direction.Axis.Z));
        s.set(0, 0, 5, log(Direction.Axis.Z));
        s.set(-1, 0, 4, log(Direction.Axis.X));
        // the bough over the bed, with a lamp hung from it
        s.set(0, 5, 2, log(Direction.Axis.Z));
        s.set(0, 5, 1, log(Direction.Axis.Z));
        s.set(0, 6, 0, log(Direction.Axis.Z));
        s.set(0, 4, 1, lantern(true));
        // one to the east and one, higher, to the west
        s.set(1, 6, 3, log(Direction.Axis.X));
        s.set(2, 6, 3, log(Direction.Axis.X));
        s.set(3, 7, 3, log(Direction.Axis.X));
        s.set(-1, 7, 3, log(Direction.Axis.X));
        s.set(-2, 7, 3, log(Direction.Axis.X));
        s.set(-3, 8, 4, log(Direction.Axis.X));
        head(s, random, 0, 8, 3, 4, 2);
        head(s, random, 0, 10, 3, 3, 1);
        head(s, random, 0, 11, 3, 2, 1);
        head(s, random, 0, 12, 3, 1, 1);
        head(s, random, 0, 7, 0, 2, 2);
        head(s, random, 3, 8, 3, 2, 1);
        head(s, random, -3, 9, 4, 2, 1);
        // leaves have taken the top of the walls nearest the tree
        s.add(-4, 5, 4, leaves());
        s.add(-3, 2, 4, leaves());
        s.add(4, 3, 3, leaves());
        s.add(-4, 3, 3, leaves());
        // its fruit of light, three of them, hung under the leaves
        int[][] fruit = {{-2, 1}, {3, 5}, {-1, 6}};
        for (int[] f : fruit) {
            for (int y = 13; y >= 3; y--) {
                if (s.has(f[0], y, f[1]) && !s.has(f[0], y - 1, f[1])) {
                    s.set(f[0], y - 1, f[1], Blocks.OCHRE_FROGLIGHT.getDefaultState());
                    break;
                }
            }
        }
        // where the bridge lands: a stone either side of it with a rod of light
        for (int x = -1; x <= 2; x += 3) {
            s.set(x, 0, -6, Blocks.CHISELED_QUARTZ_BLOCK);
            s.set(x, 1, -6, ROD);
        }
        return s.join();
    }

    /**
     * The gate of the last pier, drawn as one stands on the pier looking over the void to the south: the pier is three by three with
     * (0, -1, 0) the middle of its last row. Two posts just off its corners, a beam on them, a roof of green copper over the beam
     * and a lamp under it. The reading stand is at (-1, 0, 0), under the gate; the bridge leaves from the rows 0 and 1.
     */
    public static Sketch lastPier() {
        Sketch s = new Sketch();
        for (int x = -2; x <= 2; x += 4) {
            s.set(x, -1, 0, STONE);
            s.set(x, -2, 0, STONE);
            s.post(x, 0, 0, 3, log(Direction.Axis.Y));
        }
        for (int x = -2; x <= 2; x++) {
            s.set(x, 3, 0, log(Direction.Axis.X));
            s.set(x, 4, 0, Build.slab(ROOF_SLAB, false));
        }
        s.set(-3, 3, 0, Build.stair(ROOF_STAIRS, Direction.EAST, true));
        s.set(3, 3, 0, Build.stair(ROOF_STAIRS, Direction.WEST, true));
        s.set(0, 4, 0, COPPER);
        s.set(0, 5, 0, ROD);
        s.set(1, 2, 0, lantern(true));
        // under the pier: a root of stone and a few tufts of cloud
        s.set(0, -3, -1, STONE);
        s.set(0, -4, -1, STONE);
        s.set(0, -5, -1, Blocks.AMETHYST_CLUSTER.getDefaultState().with(Properties.FACING, Direction.DOWN));
        s.set(-1, -3, -1, WOOL);
        s.set(1, -3, 0, WOOL);
        s.set(0, -3, -2, WOOL);
        s.set(-1, -3, -2, WOOL);
        return s.join();
    }

    private static void head(Sketch s, Random random, int x, int y, int z, int reach, int thick) {
        for (int dy = 0; dy < thick; dy++) {
            int r = dy == thick - 1 && thick > 1 ? reach - 1 : reach;
            for (int dz = -r; dz <= r; dz++) {
                for (int dx = -r; dx <= r; dx++) {
                    if (!Build.round(dx, dz, r) || Build.rim(dx, dz, r) && r > 1 && random.nextInt(4) == 0) {
                        continue;
                    }
                    s.add(x + dx, y + dy, z + dz, leaves().with(LeavesBlock.DISTANCE, Math.max(1, Math.min(6, Math.abs(dx) + Math.abs(dz) + dy))));
                }
            }
        }
    }
}
