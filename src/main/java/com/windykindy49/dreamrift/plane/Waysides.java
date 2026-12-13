package com.windykindy49.dreamrift.plane;

import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.world.Build;
import com.windykindy49.dreamrift.world.Build.Sketch;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;

/**
 * What stands by the wayside on the plane: small things on ledges that hang on the side of a stream, at the stream's own height.
 * A lamp on a post, a way stone, a tuft of grass, a post with a lantern hung out over the stream, a bench, a puff of cloud, a gate
 * across the stream, a little pier, a sleep tree on a shelf of its own, or a ledge with one of the small things of the islands on it. Each is drawn from its own number,
 * so no two stretches of a stream are alike.
 *
 * <p>Nothing of one stands in the stream: a ledge is always a column the stream does not run over, and what reaches out over the
 * stream (the arm of a lantern, the beam of a gate) passes three blocks or more over it. So a walker, a raft and whatever hunts on
 * the streams go by as before. They stand only where the plane rises and falls; a plane that was laid flat stays as it was.
 */
public final class Waysides {
    public static final int CELL = 24, THING = 0, LAMP = 1, STONE = 2, TUFT = 3, MOORING = 4, BENCH = 5, CLOUD = 6, GATE = 7, PIER = 8, TREE = 9, KINDS = 10;

    /**
     * One of them: the ledge it stands on (a column beside the stream; y is the height of the stream there), which way leads from
     * the stream out to the ledge, what kind it is, how many columns of stream a gate spans, and its number.
     */
    public record Wayside(int x, int y, int z, Direction out, int kind, int span, long seed) {
    }

    private static final Map<Long, Optional<Wayside>> KNOWN = new ConcurrentHashMap<>();
    private static final Map<Wayside, Sketch> DRAWN = new ConcurrentHashMap<>();
    private static volatile long KNOWN_FOR;

    private static final BlockState ROCK = ModBlocks.DREAMSTONE.getDefaultState(), WOOL = ModBlocks.CLOUD_WOOL.getDefaultState(), PALE = Blocks.CALCITE.getDefaultState(),
        FENCE = Blocks.BIRCH_FENCE.getDefaultState(), PLANKS = ModBlocks.SLEEP_PLANKS.getDefaultState(), GRASS = ModBlocks.SLEEP_GRASS.getDefaultState();

    private Waysides() {
    }

    /** The wayside of a cell of their lattice, or null: a cell has one only if a stream runs through it, and then four times in five. */
    public static Wayside wayside(int cx, int cz) {
        if (!PlaneField.relief) {
            return null;
        }
        if (KNOWN_FOR != PlaneField.salt) {
            KNOWN.clear();
            DRAWN.clear();
            COLUMNS.clear();
            KNOWN_FOR = PlaneField.salt;
        }
        if (KNOWN.size() > 4096) {
            KNOWN.clear();
        }
        return KNOWN.computeIfAbsent(((long)cx << 32) ^ (cz & 0xFFFFFFFFL), k -> Optional.ofNullable(think(cx, cz))).orElse(null);
    }

    private static Wayside think(int cx, int cz) {
        long h = PlaneField.hash(PlaneField.salt + 2311, cx, cz);
        if (Math.floorMod(h, 100L) >= 80L) {
            return null;
        }
        int px = cx * CELL + 3 + (int)(h >>> 8 & 0xFF) * (CELL - 6) / 255, pz = cz * CELL + 3 + (int)(h >>> 16 & 0xFF) * (CELL - 6) / 255;
        if (PlaneField.zone(px, pz) >= 3) {
            return null;
        }
        double[] middle = PlaneField.centre(px + 0.5, pz + 0.5);
        if (middle == null || !PlaneField.stream(MathHelper.floor(middle[0]), MathHelper.floor(middle[1]))) {
            return null;
        }
        // not at a tear, nor where the stream thins before one: the tongue of the stream is left clear for whoever leaps to it or weaves from it
        if (PlaneField.tearNear(middle[0], middle[1], PlaneField.TAPER_WIDE + 8.0) != null) {
            return null;
        }
        // out from the middle line of the stream, to one bank or the other by lot, to the first column the stream does not run over
        double[] across = PlaneField.sampleOf(PlaneField.fieldOf(middle[0], middle[1]), middle[0], middle[1]);
        double side = (h >>> 24 & 1) == 0 ? 1.0 : -1.0, ax = across[1] * side, az = across[2] * side;
        int x = 0, z = 0;
        boolean found = false;
        for (double t = 0.5; t <= 9.0 && !found; t += 0.5) {
            x = MathHelper.floor(middle[0] + ax * t);
            z = MathHelper.floor(middle[1] + az * t);
            found = !PlaneField.stream(x, z);
        }
        if (!found) {
            return null;
        }
        // the ledge hangs on a column of the stream by one of its four sides: of those that it can, the one most nearly straight across
        Direction out = null;
        double best = -2.0;
        for (Direction d : Direction.Type.HORIZONTAL) {
            double straight = d.getOffsetX() * ax + d.getOffsetZ() * az;
            if (PlaneField.stream(x - d.getOffsetX(), z - d.getOffsetZ()) && straight > best) {
                best = straight;
                out = d;
            }
        }
        if (out == null || PlaneField.backwaterNear(x + 0.5, z + 0.5, 5.0) != null || Rapids.near(x, z, 10)) {
            return null;
        }
        if (!PlaneField.FLATS.isEmpty()) {
            List<PlaneField.Flat> flats = new ArrayList<>();
            for (PlaneField.Flats f : PlaneField.FLATS) {
                f.near(x - 40, z - 40, x + 40, z + 40, flats);
            }
            for (PlaneField.Flat f : flats) {
                if (Math.sqrt((x - f.x()) * (x - f.x()) + (z - f.z()) * (z - f.z())) - f.reach() < 10.0) {
                    return null;
                }
            }
        }
        int y = PlaneField.level(x - out.getOffsetX(), z - out.getOffsetZ());
        // what kind: the small things of the islands most often, a gate or a pier least
        int lot = (int)(h >>> 28 & 0x7FFF) % 100;
        int kind = lot < 22 ? THING : lot < 35 ? LAMP : lot < 44 ? STONE : lot < 55 ? TUFT : lot < 65 ? MOORING : lot < 73 ? BENCH : lot < 80 ? CLOUD : lot < 87 ? GATE : lot < 92 ? PIER : TREE;
        int span = 0;
        if (kind == GATE) {
            // a gate wants the far bank: straight back across the stream, no more than seven columns of it
            while (span <= 7 && PlaneField.stream(x - out.getOffsetX() * (span + 1), z - out.getOffsetZ() * (span + 1))) {
                span++;
            }
            if (span < 2 || span > 7) {
                kind = LAMP;
                span = 0;
            }
        }
        if (kind == TREE || kind == GATE || kind == MOORING) {
            // what stands tall does not stand under an islet that hangs low over the plane, where it would grow into it: a lamp stands there instead
            for (Islets.Islet i : Islets.islets(x - 16, z - 16, x + 16, z + 16)) {
                double dx = i.x() - x, dz = i.z() - z;
                if (i.y() > y && i.y() < y + 30 && Math.sqrt(dx * dx + dz * dz) < i.radius() + (kind == GATE ? span + 3 : 5)) {
                    kind = LAMP;
                    span = 0;
                    break;
                }
            }
        }
        Wayside w = new Wayside(x, y, z, out, kind, span, h);
        if (!fits(w)) {
            // what is too wide for the place gives way to a single stone
            w = new Wayside(x, y, z, out, STONE, 0, h);
            if (!fits(w)) {
                return null;
            }
        }
        return w;
    }

    /** Whether all that stands low in it stands clear of every stream and every island: only what passes three blocks up may cross a stream. */
    private static boolean fits(Wayside w) {
        boolean[] fits = {true};
        java.util.Set<Long> columns = new java.util.HashSet<>();
        draw(w).each((p, state) -> {
            if (p.getY() <= 2) {
                columns.add(net.minecraft.util.math.ChunkPos.toLong(w.x() + p.getX(), w.z() + p.getZ()));
            }
        });
        for (long column : columns) {
            int x = net.minecraft.util.math.ChunkPos.getPackedX(column), z = net.minecraft.util.math.ChunkPos.getPackedZ(column);
            if (PlaneField.stream(x, z)) {
                return false;
            }
            for (PlaneField.Island i : PlaneField.islands(x - 2, z - 2, x + 2, z + 2)) {
                for (int dz = -2; dz <= 2 && fits[0]; dz++) {
                    for (int dx = -2; dx <= 2 && fits[0]; dx++) {
                        fits[0] = !i.covers(x + dx, z + dz);
                    }
                }
            }
            if (!fits[0]) {
                return false;
            }
        }
        return true;
    }

    /** Every wayside whose cell reaches into the square from (x0, z0) to (x1, z1). */
    public static List<Wayside> waysides(int x0, int z0, int x1, int z1) {
        List<Wayside> found = new ArrayList<>();
        if (!PlaneField.relief) {
            return found;
        }
        for (int cz = Math.floorDiv(z0, CELL); cz <= Math.floorDiv(z1, CELL); cz++) {
            for (int cx = Math.floorDiv(x0, CELL); cx <= Math.floorDiv(x1, CELL); cx++) {
                Wayside w = wayside(cx, cz);
                if (w != null) {
                    found.add(w);
                }
            }
        }
        return found;
    }

    private static final Map<Wayside, java.util.Set<Long>> COLUMNS = new ConcurrentHashMap<>();

    /**
     * Whether something of a wayside stands on this column low enough to be in the way of one who would walk there: its ledge and
     * what is on it, not a beam or an arm that passes overhead. A thread of light is laid round such a column, and a rift that would
     * open on one opens on the stream beside it.
     */
    public static boolean stands(int x, int z) {
        if (!PlaneField.relief) {
            return false;
        }
        for (Wayside w : waysides(x - 10, z - 10, x + 10, z + 10)) {
            if (Math.abs(w.x() - x) <= 10 && Math.abs(w.z() - z) <= 10) {
                if (COLUMNS.size() > 1024) {
                    COLUMNS.clear();
                }
                java.util.Set<Long> columns = COLUMNS.computeIfAbsent(w, k -> {
                    java.util.Set<Long> set = new java.util.HashSet<>();
                    drawn(w).each((p, state) -> {
                        if (p.getY() <= 2) {
                            set.add(net.minecraft.util.math.ChunkPos.toLong(w.x() + p.getX(), w.z() + p.getZ()));
                        }
                    });
                    return set;
                });
                if (columns.contains(net.minecraft.util.math.ChunkPos.toLong(x, z))) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Lays what of the waysides falls into a chunk. */
    public static void fill(Build.Canvas chunk, int chunkX, int chunkZ) {
        int x0 = chunkX << 4, z0 = chunkZ << 4;
        for (Wayside w : waysides(x0 - 12, z0 - 12, x0 + 27, z0 + 27)) {
            drawn(w).each((p, state) -> {
                int x = w.x() + p.getX(), z = w.z() + p.getZ();
                if (x >> 4 == chunkX && z >> 4 == chunkZ) {
                    chunk.lay(x, w.y() + p.getY(), z, state);
                }
            });
        }
    }

    /** The drawing of one, kept: its nought is the ledge, at the height of the stream. */
    public static Sketch drawn(Wayside w) {
        if (DRAWN.size() > 512) {
            DRAWN.clear();
        }
        return DRAWN.computeIfAbsent(w, Waysides::draw);
    }

    /** A ledge: one block of the plane's stone at the height of the stream, with a root of stone or a wisp of cloud under it. */
    private static void ledge(Sketch s, long seed, int x, int z, BlockState top) {
        long h = PlaneField.hash(seed + 5, x * 31 + 7, z * 17 - 3);
        s.set(x, 0, z, top);
        if ((h & 3) != 0) {
            s.add(x, -1, z, ROCK);
            if ((h & 12) == 0) {
                s.add(x, -2, z, ROCK);
            }
        } else if ((h & 16) != 0) {
            s.add(x, -1, z, WOOL);
        }
    }

    private static BlockState lantern(boolean hanging) {
        return Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, hanging);
    }

    /**
     * Draws one as it stands when the stream lies to the north of it and the way out from the stream leads south, and turns it to
     * the way it does lead.
     */
    private static Sketch draw(Wayside w) {
        Sketch s = new Sketch();
        Random random = Random.create(w.seed() ^ 0x77617973L);
        int side = random.nextBoolean() ? 1 : -1;
        switch (w.kind()) {
            case THING -> {
                // one of the small things of the islands, on a ledge of its own
                ledge(s, w.seed(), 0, 0, ROCK);
                Sights.trinket(random).each((p, state) -> s.set(p.getX(), p.getY() + 1, p.getZ(), state));
            }
            case LAMP -> {
                // a lamp on a post: two rails high, three by a wide stream
                ledge(s, w.seed(), 0, 0, random.nextBoolean() ? ROCK : PALE);
                int high = 2 + random.nextInt(2);
                s.post(0, 1, 0, high, FENCE).set(0, high + 1, 0, random.nextInt(3) == 0 ? ModBlocks.MOTH_LANTERN.getDefaultState() : lantern(false));
            }
            case STONE -> {
                // a way stone: pale, with a carved head, and on some a rod of light
                ledge(s, w.seed(), 0, 0, ROCK);
                s.set(0, 1, 0, PALE).set(0, 2, 0, Blocks.CHISELED_QUARTZ_BLOCK.getDefaultState());
                s.set(0, 3, 0, random.nextInt(3) == 0 ? Blocks.END_ROD.getDefaultState() : Build.slab(Blocks.QUARTZ_SLAB, false));
            }
            case TUFT -> {
                // a bit of turf that the stream has not carried off: grass, and a bush of sleep leaves
                ledge(s, w.seed(), 0, 0, ROCK);
                ledge(s, w.seed(), side, 0, ROCK);
                s.set(0, 1, 0, GRASS).set(side, 1, 0, ModBlocks.SLEEP_LEAVES.getDefaultState().with(LeavesBlock.PERSISTENT, true));
                if (random.nextBoolean()) {
                    ledge(s, w.seed(), 0, 1, ROCK);
                    s.set(0, 1, 1, GRASS);
                }
            }
            case MOORING -> {
                // a post of sleep wood with an arm out over the stream, and a lantern hung from the arm, with three blocks clear under it
                ledge(s, w.seed(), 0, 0, ROCK);
                BlockState log = ModBlocks.SLEEP_LOG.getDefaultState();
                s.post(0, 1, 0, 4, log.contains(Properties.AXIS) ? log.with(Properties.AXIS, Direction.Axis.Y) : log);
                s.set(0, 5, 0, FENCE).set(0, 5, -1, FENCE).set(0, 4, -1, lantern(true));
            }
            case BENCH -> {
                // a bench that looks out over the stream, and a lamp at the end of it
                for (int x = -1; x <= 1; x++) {
                    ledge(s, w.seed(), x, 0, ROCK);
                }
                s.set(0, 1, 0, Build.stair(Blocks.BIRCH_STAIRS, Direction.SOUTH, false)).set(side, 1, 0, Build.stair(Blocks.BIRCH_STAIRS, Direction.SOUTH, false));
                s.set(-side, 1, 0, PALE).set(-side, 2, 0, lantern(false));
            }
            case CLOUD -> {
                // a puff of cloud caught on the side of the stream
                s.set(0, 0, 0, WOOL).set(side, 0, 0, WOOL).set(0, 0, 1, WOOL).set(0, -1, 0, WOOL).set(side, -1, 1, WOOL).set(0, 1, 0, WOOL);
                if (random.nextBoolean()) {
                    s.set(-side, -1, 0, WOOL).set(side, 1, 0, WOOL);
                }
                if (random.nextBoolean()) {
                    s.set(0, -2, 1, WOOL);
                }
            }
            case GATE -> {
                // a gate over the stream: a post on either bank, a beam of pale stone five blocks up, and a lantern hung from the middle of it
                int far = -(w.span() + 1);
                for (int z : new int[]{0, far}) {
                    ledge(s, w.seed(), 0, z, ROCK);
                    s.post(0, 1, z, 3, ROCK).set(0, 4, z, Blocks.CHISELED_QUARTZ_BLOCK.getDefaultState()).set(0, 5, z, PALE);
                }
                for (int z = far + 1; z <= -1; z++) {
                    s.set(0, 5, z, Build.slab(Blocks.QUARTZ_SLAB, false));
                }
                s.set(0, 4, far / 2, lantern(true));
            }
            case PIER -> {
                // a little pier of sleep planks on two piles, with a barrel and a light on it
                BlockState log = ModBlocks.SLEEP_LOG.getDefaultState(), pile = log.contains(Properties.AXIS) ? log.with(Properties.AXIS, Direction.Axis.Y) : log;
                for (int x = 0; x != side * 2; x += side) {
                    for (int z = 0; z <= 1; z++) {
                        s.set(x, 0, z, PLANKS);
                    }
                    s.post(x, -2, 1, 2, pile);
                }
                s.set(side, 1, 1, Blocks.BARREL.getDefaultState().with(Properties.FACING, Direction.UP)).set(side, 2, 1, lantern(false));
                s.set(0, 1, 1, FENCE);
            }
            default -> {
                // a tall sleep tree on a shelf of its own: its head is over the stream, high enough for anything to pass under
                // (no part of the shelf lies more than two columns from the stream: a hidden way keeps three clear of every stream)
                for (int[] at : new int[][]{{0, 0}, {-1, 1}, {0, 1}, {1, 1}}) {
                    ledge(s, w.seed(), at[0], at[1], ROCK);
                }
                Sights.tree(w.seed(), 7).whole().each((p, state) -> s.add(p.getX(), p.getY() + 1, p.getZ() + 1, state));
                s.add(side, 1, 1, GRASS);
                if (random.nextBoolean()) {
                    s.add(-side, 1, 1, GRASS);
                }
            }
        }
        return s.join().turned(w.out());
    }
}
