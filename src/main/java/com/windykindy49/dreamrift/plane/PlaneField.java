package com.windykindy49.dreamrift.plane;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * The lie of the common plane, worked out from nothing but a number: where its streams run and which way, how wide they are, where the
 * islands lie beside them and of what kind. There is no ground on the plane. The streams are bands of dense light that wind through the
 * void and join one another; an island always lies against a stream, with its top level with it, so every island can be reached on foot.
 *
 * <p>The world's generator lays the plane by this, the game reads the current of a stream from it, and so does the client, which is
 * told the number when it joins: all three agree without anything being stored.
 */
public final class PlaneField {
    /** The height of the top of every stream and of the top of every island. One stands one block above it. */
    public static final int LEVEL = 96;
    /** Below this one has fallen off the plane. */
    public static final int FALL_BELOW = LEVEL - 44;
    /** How far apart the lattice of islands is laid. */
    public static final int CELL = 88;
    private static final double WIGGLE = 58.0, MIN_SLOPE = 0.0042;
    /** How far from the middle of the plane each stretch of it ends: the lower reaches, the middle, the upper, and beyond them the source. */
    public static final int LOWER = 1000, MIDDLE = 3000, UPPER = 6000;
    /** How deep in the Source its islands are at their richest. */
    public static final int SOURCE_RICH = 3000;
    /** What everything here is worked out from. The server takes it from the seed of the world; the client is sent it. */
    public static long salt;

    public static final int GROVE = 0, RUIN = 1, BARE = 2, ODDITY = 3, SHOP = 4, LIGHTHOUSE = 5, READING = 6, LAKE = 7, SHOAL = 8, RIDDLE = 9, MAZE = 10;
    /** Under a full moon the streams carry twice as fast. The server sets this from the moon; the client is told. */
    public static boolean fast;
    /** How far apart the lattice of quiet backwaters is laid. */
    public static final int POOL = 384;

    /** A quiet backwater: a round widening of a stream where the current stands still. */
    public record Backwater(int x, int z, int radius) {
        public boolean covers(double px, double pz) {
            double dx = px - (this.x + 0.5), dz = pz - (this.z + 0.5);
            return dx * dx + dz * dz <= (this.radius + 0.3) * (this.radius + 0.3);
        }
    }

    private static final java.util.Map<Long, java.util.Optional<Backwater>> POOLS = new java.util.concurrent.ConcurrentHashMap<>();
    private static volatile long POOLS_FOR;

    /** The backwater of a cell of its lattice, or null: one cell in three has one, in the lower and middle reaches only. */
    public static Backwater backwater(int cx, int cz) {
        if (POOLS_FOR != salt) {
            POOLS.clear();
            POOLS_FOR = salt;
        }
        return POOLS.computeIfAbsent(((long)cx << 32) ^ (cz & 0xFFFFFFFFL), k -> java.util.Optional.ofNullable(pool(cx, cz))).orElse(null);
    }

    private static Backwater pool(int cx, int cz) {
        long h = hash(salt + 303, cx, cz);
        if (Math.floorMod(h, 3L) != 0L) {
            return null;
        }
        // a few places in the cell are tried for a stream to widen; the lattice keeps a margin, so that a pool never reaches into the next cell
        for (int n = 0; n < 4; n++) {
            long g = hash(h, n, 17);
            double px = cx * POOL + 40 + (g & 0xFF) / 255.0 * (POOL - 80), pz = cz * POOL + 40 + (g >> 8 & 0xFF) / 255.0 * (POOL - 80);
            if (px * px + pz * pz < 150.0 * 150.0 || zone(px, pz) > 1) {
                continue;
            }
            double[] c = centre(px, pz);
            if (c != null && ((double)MathHelper.floor(c[0]) * MathHelper.floor(c[0]) + (double)MathHelper.floor(c[1]) * MathHelper.floor(c[1]) < 150.0 * 150.0
                || zone(MathHelper.floor(c[0]), MathHelper.floor(c[1])) > 1)) {
                continue;
            }
            if (c != null && c[0] > cx * POOL + 16 && c[0] < (cx + 1) * POOL - 16 && c[1] > cz * POOL + 16 && c[1] < (cz + 1) * POOL - 16) {
                return new Backwater(MathHelper.floor(c[0]), MathHelper.floor(c[1]), 8 + (int)(h >> 8 & 3));
            }
        }
        return null;
    }

    // ------------------------------------------------------------------------------------------------ what lies adrift

    /** A piece of the plane that lies adrift is no bigger than this: so many columns of it, and so far across. Anything larger is of the plane itself. */
    public static final int ADRIFT_MOST = 4000, ADRIFT_WIDE = 128;
    private static final java.util.Map<Long, Boolean> ADRIFT = new java.util.concurrent.ConcurrentHashMap<>();
    private static volatile long ADRIFT_FOR;

    /** Whether one can stand on this column as the plane is laid: a stream runs over it or an island covers it. */
    public static boolean firm(int x, int z) {
        if (stream(x, z)) {
            return true;
        }
        for (Island i : islands(x - 1, z - 1, x + 1, z + 1)) {
            if (i.covers(x, z)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Whether the stream or island at this column lies adrift. Not every stream of the plane joins the rest: here and there one
     * closes on itself, a ring of light that touches no other, with whatever islands lie against it. Such a piece is adrift:
     * nothing leads onto it and nothing leads off. It is there to be seen, and to be come to by a bridge of the spool or on a whale;
     * but no rift opens on one and nothing that a walker is sent to stands on one.
     *
     * <p>A piece is adrift if all of it that can be walked, by stream and island, is small: no more than {@link #ADRIFT_MOST}
     * columns and no more than {@link #ADRIFT_WIDE} blocks across. A column where one cannot stand is not adrift.
     */
    public static boolean adrift(int x, int z) {
        if (ADRIFT_FOR != salt) {
            ADRIFT.clear();
            ADRIFT_FOR = salt;
        }
        long start = BlockPos.asLong(x, 0, z);
        Boolean known = ADRIFT.get(start);
        if (known != null) {
            return known;
        }
        if (!firm(x, z)) {
            return false;
        }
        java.util.Set<Long> seen = new java.util.HashSet<>();
        java.util.ArrayDeque<Long> queue = new java.util.ArrayDeque<>();
        seen.add(start);
        queue.add(start);
        int minX = x, maxX = x, minZ = z, maxZ = z;
        boolean whole = true;
        while (!queue.isEmpty()) {
            long at = queue.poll();
            int ax = BlockPos.unpackLongX(at), az = BlockPos.unpackLongZ(at);
            Boolean part = ADRIFT.get(at);
            if (part != null && !part) {
                // it joins what is already known to be of the plane itself
                whole = false;
                break;
            }
            minX = Math.min(minX, ax);
            maxX = Math.max(maxX, ax);
            minZ = Math.min(minZ, az);
            maxZ = Math.max(maxZ, az);
            if (seen.size() > ADRIFT_MOST || maxX - minX > ADRIFT_WIDE || maxZ - minZ > ADRIFT_WIDE) {
                whole = false;
                break;
            }
            for (int side = 0; side < 4; side++) {
                int nx = ax + (side == 0 ? 1 : side == 1 ? -1 : 0), nz = az + (side == 2 ? 1 : side == 3 ? -1 : 0);
                long next = BlockPos.asLong(nx, 0, nz);
                if (!seen.contains(next) && (firm(nx, nz) || leap(nx, nz))) {
                    seen.add(next);
                    queue.add(next);
                }
            }
        }
        if (ADRIFT.size() > 600000) {
            ADRIFT.clear();
        }
        for (long column : seen) {
            ADRIFT.put(column, whole);
        }
        return whole;
    }

    /**
     * The nearest block of a stream that is not adrift to (x, z), within this reach; null if there is none. Where the nearest stream
     * of all is of the plane itself, that is the one.
     */
    public static BlockPos nearestWay(int x, int z, int reach) {
        BlockPos near = nearestStream(x, z, reach);
        if (near == null || !adrift(near.getX(), near.getZ())) {
            return near;
        }
        for (int r = 2; r <= reach; r += 2) {
            int steps = Math.max(8, (int)(r * Math.PI));
            for (int n = 0; n < steps; n++) {
                double a = n * Math.PI * 2.0 / steps;
                int sx = x + (int)Math.round(Math.cos(a) * r), sz = z + (int)Math.round(Math.sin(a) * r);
                if (stream(sx, sz) && !adrift(sx, sz)) {
                    return new BlockPos(sx, level(sx, sz), sz);
                }
            }
        }
        return null;
    }

    /** The backwater that covers a spot, or null. */
    public static Backwater backwaterAt(double x, double z) {
        Backwater b = backwater(Math.floorDiv(MathHelper.floor(x), POOL), Math.floorDiv(MathHelper.floor(z), POOL));
        return b != null && b.covers(x, z) ? b : null;
    }

    /** Whether the stream itself runs here or within this margin of here: its channel, not the still water a backwater spreads to either side of it. */
    public static boolean channel(int x, int z, double margin) {
        return Math.abs(offCentre(x + 0.5, z + 0.5)) <= width(x + 0.5, z + 0.5) * 0.5 + margin;
    }

    /** Whether the island stands clear of every other: none comes within this margin of touching it. */
    public static boolean alone(Island island, int margin) {
        int reach = island.radius() + 16 + margin;
        for (Island other : islands(island.x() - reach, island.z() - reach, island.x() + reach, island.z() + reach)) {
            if (other.x() == island.x() && other.z() == island.z()) {
                continue;
            }
            double dx = other.x() - island.x(), dz = other.z() - island.z(), near = island.radius() + other.radius() + margin;
            if (dx * dx + dz * dz < near * near) {
                return false;
            }
        }
        return true;
    }

    /** The backwater whose water lies within this margin of a spot, or null. */
    public static Backwater backwaterNear(double x, double z, double margin) {
        int reach = 12 + (int)Math.ceil(margin);
        for (Backwater b : backwaters(MathHelper.floor(x) - reach, MathHelper.floor(z) - reach, MathHelper.floor(x) + reach, MathHelper.floor(z) + reach)) {
            double dx = x - (b.x() + 0.5), dz = z - (b.z() + 0.5), far = b.radius() + margin;
            if (dx * dx + dz * dz <= far * far) {
                return b;
            }
        }
        return null;
    }

    /** Every backwater whose cell reaches into the square from (x0, z0) to (x1, z1). */
    public static List<Backwater> backwaters(int x0, int z0, int x1, int z1) {
        List<Backwater> out = new ArrayList<>();
        for (int cz = Math.floorDiv(z0, POOL); cz <= Math.floorDiv(z1, POOL); cz++) {
            for (int cx = Math.floorDiv(x0, POOL); cx <= Math.floorDiv(x1, POOL); cx++) {
                Backwater b = backwater(cx, cz);
                if (b != null) {
                    out.add(b);
                }
            }
        }
        return out;
    }

    // ------------------------------------------------------------------------------------------------ the lie of the plane

    /**
     * Whether the plane of this world has a lie to it: streams that climb and fall, islands at their own heights. A world made before
     * there was such a thing stays as flat as it was laid, so that what is already there meets what is laid next without a cliff.
     */
    public static volatile boolean relief;

    private static final java.util.Map<Island, Integer> HEIGHTS = new java.util.concurrent.ConcurrentHashMap<>();
    private static volatile long HEIGHTS_FOR;

    /** A place that lies level: its middle, how far it reaches (a spot further than this from the middle is outside), and its height. */
    public record Flat(double x, double z, double reach, int level) {
    }

    /** Places that lie level besides islands and backwaters: those who make them say so here. Each gives its own for a square of the plane. */
    public interface Flats {
        void near(int x0, int z0, int x1, int z1, List<Flat> into);
    }

    public static final List<Flats> FLATS = new java.util.concurrent.CopyOnWriteArrayList<>();

    /**
     * How high the plane would lie at a spot if nothing stood there: it rises slowly the further up the streams one goes, and on that
     * rise lie hills and hollows a few hundred blocks across, cut into terraces: a stream runs level for a while and then falls.
     */
    public static double lie(double x, double z) {
        double far = Math.min(Math.sqrt(x * x + z * z), 7200.0);
        double raw = far / 150.0 + 13.0 * noise(salt + 101, x / 200.0, z / 200.0) + 4.0 * noise(salt + 103, x / 80.0 + 17.3, z / 80.0 - 4.1);
        // the plane lies in terraces four blocks apart: long reaches that are nearly level, and between them short falls
        double t = raw / 4.0, whole = Math.floor(t), part = MathHelper.clamp((t - whole - 0.3) / 0.4, 0.0, 1.0);
        return LEVEL + 4.0 * (whole + part * part * (3.0 - 2.0 * part));
    }

    /** How high an island lies: as high as the stream it leans on, at the spot where it leans. */
    public static int level(Island island) {
        if (!relief) {
            return LEVEL;
        }
        if (HEIGHTS_FOR != salt) {
            HEIGHTS.clear();
            HEIGHTS_FOR = salt;
        }
        return HEIGHTS.computeIfAbsent(island, i -> {
            int[] bank = streamNear(i.x(), i.z(), i.radius() + 24);
            return bank == null ? (int)Math.round(lie(i.x() + 0.5, i.z() + 0.5)) : (int)Math.round(lie(bank[0] + 0.5, bank[1] + 0.5));
        });
    }

    /** Below this one has fallen off the plane here. */
    public static int fallBelow(int x, int z) {
        return relief ? level(x, z) - 44 : FALL_BELOW;
    }

    /** How high a backwater lies: it is level all over. */
    public static int level(Backwater pool) {
        return relief ? (int)Math.round(lie(pool.x() + 0.5, pool.z() + 0.5)) : LEVEL;
    }

    /**
     * How high the plane lies over a column: the top of a stream there, or of the ground of an island. Every island lies level, and
     * so does the stream for a few blocks about it, so one walks from the one onto the other; a backwater lies level too. Between
     * such places the height is that of {@link #lie}.
     */
    public static int level(int x, int z) {
        return level(x, z, true);
    }

    /**
     * The same, with or without what is laid level on the plane besides its islands and backwaters (a nest's threshold, the last pier).
     * Those are sited by what the streams are, tears and all; so a tear, which must know how high its stream lies, asks without
     * them, and they keep far enough from every tear that it makes no difference there.
     */
    private static int level(int x, int z, boolean flats) {
        if (!relief) {
            return LEVEL;
        }
        double here = lie(x + 0.5, z + 0.5);
        // every level place within reach pulls the height towards its own, the more the nearer; where none is near, the lie of the plane has it
        double sum = 0.0, weights = 0.0, free = 1.0, shore = Double.MAX_VALUE;
        Island by = null;
        for (Island i : islands(x - 30, z - 30, x + 30, z + 30)) {
            double dx = x - i.x(), dz = z - i.z(), out = Math.sqrt(dx * dx + dz * dz) - (dx == 0 && dz == 0 ? i.radius() : i.reach(dx, dz));
            if (out <= 0.0) {
                return level(i);
            }
            if (out <= 5.0) {
                // (between two islands of different heights the middle of them has it, whatever it is)
                by = by == null && shore == Double.MAX_VALUE ? i : null;
                shore = out;
            }
            double blend = MathHelper.clamp((out - 4.0) / 10.0, 0.0, 1.0), w = (1.0 - blend) * (1.0 - blend);
            sum += w * level(i);
            weights += w;
            free *= blend;
        }
        for (Backwater b : backwaters(x - 30, z - 30, x + 30, z + 30)) {
            double dx = x - b.x(), dz = z - b.z(), out = Math.sqrt(dx * dx + dz * dz) - b.radius();
            double blend = MathHelper.clamp((out - 4.0) / 10.0, 0.0, 1.0), w = (1.0 - blend) * (1.0 - blend);
            sum += w * level(b);
            weights += w;
            free *= blend;
        }
        if (flats && !FLATS.isEmpty()) {
            List<Flat> more = new ArrayList<>();
            for (Flats f : FLATS) {
                f.near(x - 30, z - 30, x + 30, z + 30, more);
            }
            for (Flat f : more) {
                double out = Math.sqrt((x + 0.5 - f.x()) * (x + 0.5 - f.x()) + (z + 0.5 - f.z()) * (z + 0.5 - f.z())) - f.reach();
                double blend = MathHelper.clamp((out - 4.0) / 10.0, 0.0, 1.0), w = (1.0 - blend) * (1.0 - blend);
                sum += w * f.level();
                weights += w;
                free *= blend;
            }
        }
        int high = (int)Math.round((sum + free * here) / (weights + free));
        // an island that a backwater of quite another height lies against: the stream still comes up to its edge by single steps, so that one can walk onto it
        int most = shore <= 2.0 ? 1 : shore <= 3.5 ? 2 : 3;
        return by == null ? high : MathHelper.clamp(high, level(by) - most, level(by) + most);
    }

    /** One island: its middle, how far it reaches, what is on it, how far up the streams it lies (0 to 3), and whether onirite grows under it. */
    public record Island(int x, int z, int radius, int kind, int zone, boolean onirite, long seed) {
        /** How far the island reaches in the direction of (dx, dz): its rim is not a circle. */
        public double reach(double dx, double dz) {
            double a = Math.atan2(dz, dx);
            return this.radius * (0.86 + 0.14 * Math.sin(a * 3.0 + (this.seed & 63)) + 0.07 * Math.sin(a * 5.0 + (this.seed >> 6 & 63)));
        }

        public boolean covers(int px, int pz) {
            double dx = px - this.x, dz = pz - this.z;
            return dx * dx + dz * dz <= this.reach(dx, dz) * this.reach(dx, dz);
        }

        /** How many blocks of stone the island has under the given spot, counting its top. */
        public int depth(int px, int pz) {
            double dx = px - this.x, dz = pz - this.z;
            double q = Math.sqrt(dx * dx + dz * dz) / this.reach(dx, dz);
            return q > 1.0 ? 0 : 1 + (int)Math.round((1.0 - q * q) * this.radius * 0.75 + rough(this.seed, px, pz) * 1.5);
        }
    }

    private PlaneField() {
    }

    private static long mix(long h) {
        h ^= h >>> 33;
        h *= 0xff51afd7ed558ccdL;
        h ^= h >>> 33;
        h *= 0xc4ceb9fe1a85ec53L;
        h ^= h >>> 33;
        return h;
    }

    public static long hash(long seed, int x, int z) {
        return mix(seed ^ mix(x * 0x9E3779B97F4A7C15L + z * 0xC2B2AE3D27D4EB4FL));
    }

    private static double rough(long seed, int x, int z) {
        return (hash(seed, x, z) & 0xFFFF) / 65535.0;
    }

    private static double corner(long seed, int ix, int iz, double dx, double dz) {
        double a = (hash(seed, ix, iz) & 0xFFFF) / 65536.0 * Math.PI * 2.0;
        return Math.cos(a) * dx + Math.sin(a) * dz;
    }

    /** Smooth noise between about -1 and 1. */
    public static double noise(long seed, double x, double z) {
        int ix = MathHelper.floor(x), iz = MathHelper.floor(z);
        double fx = x - ix, fz = z - iz;
        double u = fx * fx * fx * (fx * (fx * 6.0 - 15.0) + 10.0), v = fz * fz * fz * (fz * (fz * 6.0 - 15.0) + 10.0);
        double a = corner(seed, ix, iz, fx, fz), b = corner(seed, ix + 1, iz, fx - 1.0, fz);
        double c = corner(seed, ix, iz + 1, fx, fz - 1.0), d = corner(seed, ix + 1, iz + 1, fx - 1.0, fz - 1.0);
        return (a + (b - a) * u + ((c + (d - c) * u) - (a + (b - a) * u)) * v) * 1.41;
    }

    /**
     * The fields whose zero lines the streams follow. There are two of them, laid over each other: the zero line of one field is a
     * scatter of closed rings, and rings alone would be so many separate roads; the rings of two fields cross one another all over, and
     * the crossings make one web of them.
     */
    private static double field(int which, double x, double z) {
        return which == 0 ? noise(salt, x / 170.0, z / 170.0) + 0.3 * noise(salt + 7, x / WIGGLE, z / WIGGLE)
            : noise(salt + 29, x / 235.0 + 31.7, z / 235.0 - 12.3) + 0.26 * noise(salt + 37, x / (WIGGLE * 1.2), z / (WIGGLE * 1.2));
    }

    /**
     * Whether the upper reaches of this world are what a long way up the streams should be: the streams narrow, and here and there
     * torn. Settled once for a world, like its relief: a world that knew the mod before there were tears keeps its streams whole.
     */
    public static boolean torn;

    /** How wide a stream is here: three blocks to nine; where the upper reaches are narrow, to five and a half there, and to four and a half in the Source. */
    public static double width(double x, double z) {
        return 3.0 + 6.0 * MathHelper.clamp(0.5 + 0.9 * noise(salt + 13, x / 340.0, z / 340.0), 0.0, 1.0) * (torn ? narrow(x, z) : 1.0);
    }

    /** How much of its breadth a stream keeps as far out as this: all of it up to the upper reaches, less than half there, a quarter in the Source. */
    public static double narrow(double x, double z) {
        double far = Math.sqrt(x * x + z * z);
        if (far <= MIDDLE - 200.0) {
            return 1.0;
        }
        if (far < MIDDLE + 400.0) {
            return MathHelper.lerp((far - (MIDDLE - 200.0)) / 600.0, 1.0, 0.42);
        }
        if (far <= UPPER - 200.0) {
            return 0.42;
        }
        return far < UPPER + 400.0 ? MathHelper.lerp((far - (UPPER - 200.0)) / 600.0, 0.42, 0.25) : 0.25;
    }

    // ------------------------------------------------------------------------------------------------ the tears of the upper reaches

    /**
     * A tear: a stretch of a stream that is not there. It lies square across the stream at a spot of its middle line, so many blocks
     * to either hand along it. A stream does not end at a tear as if cut: it thins as it comes to one, from its full breadth to a
     * tongue a block or two wide over the last few blocks, and from that tongue to the one across from it is the gap. A narrow tear
     * is three blocks of nothing, to be leapt; a wide one is eleven to thirteen, more than anyone leaps, and wants a bridge of the spool.
     */
    public record Tear(double x, double z, double ax, double az, double half, boolean wide) {
        /** Whether this spot lies in the gap itself. */
        public boolean covers(double px, double pz) {
            double dx = px - this.x, dz = pz - this.z;
            return Math.abs(dz * this.ax - dx * this.az) <= ACROSS && Math.abs(dx * this.ax + dz * this.az) <= this.half;
        }

        /** Over how many blocks before either brink the stream thins to its tongue. */
        public double taper() {
            return this.wide ? TAPER_WIDE : TAPER_NARROW;
        }

        /** {how far along the stream from the middle of the tear, how far across it} a spot lies. */
        public double[] place(double px, double pz) {
            double dx = px - this.x, dz = pz - this.z;
            return new double[]{dx * this.ax + dz * this.az, dz * this.ax - dx * this.az};
        }

        /** The spot that lies so far along and so far across. */
        public double[] spot(double along, double across) {
            return new double[]{this.x + this.ax * along - this.az * across, this.z + this.az * along + this.ax * across};
        }

        /** How many blocks of nothing it is, along the stream. */
        public int gap() {
            return (int)Math.round(this.half * 2.0);
        }
    }

    /** The plane is thought of in cells this wide for its tears: a cell has one or none. A tear takes out what of the stream lies within so many blocks of its middle line. */
    public static final int TEAR_CELL = 48;
    public static final double ACROSS = 5.5;
    /** Over how many blocks a stream thins before a narrow tear and before a wide one, and half the breadth of the tongue it thins to. */
    public static final double TAPER_NARROW = 7.0, TAPER_WIDE = 9.0, TONGUE = 0.8;
    private static final java.util.Map<Long, java.util.Optional<Tear>> TEARS = new java.util.concurrent.ConcurrentHashMap<>();
    private static volatile long TEARS_FOR;

    /** The tear of a cell of the plane, or null. */
    public static Tear tearOf(int cx, int cz) {
        if (!torn) {
            return null;
        }
        if (TEARS_FOR != salt) {
            TEARS.clear();
            RAW_TEARS.clear();
            TEARS_FOR = salt;
        }
        long key = ((long)cx << 32) ^ (cz & 0xFFFFFFFFL);
        java.util.Optional<Tear> known = TEARS.get(key);
        if (known == null) {
            Tear mine = rawTear(cx, cz);
            // two cells may tear the same reach of a stream: of two tears that lie close, the one of the earlier cell stands
            for (int dz = -3; dz <= 3 && mine != null; dz++) {
                for (int dx = -3; dx <= 3 && mine != null; dx++) {
                    if ((dz < 0 || dz == 0 && dx < 0)) {
                        Tear other = rawTear(cx + dx, cz + dz);
                        if (other != null && (other.x() - mine.x()) * (other.x() - mine.x()) + (other.z() - mine.z()) * (other.z() - mine.z()) < TEARS_APART * TEARS_APART) {
                            mine = null;
                        }
                    }
                }
            }
            known = java.util.Optional.ofNullable(mine);
            TEARS.put(key, known);
        }
        return known.orElse(null);
    }

    /** What is laid level on the plane besides islands and backwaters keeps this far from a tear (from its middle, less its half length): its levelling does not reach the tear. */
    public static final double FLAT_FROM_TEAR = 56.0;
    /** No two tears lie nearer each other than this. */
    public static final double TEARS_APART = 48.0;
    private static final java.util.Map<Long, java.util.Optional<Tear>> RAW_TEARS = new java.util.concurrent.ConcurrentHashMap<>();

    private static Tear rawTear(int cx, int cz) {
        long key = ((long)cx << 32) ^ (cz & 0xFFFFFFFFL);
        java.util.Optional<Tear> known = RAW_TEARS.get(key);
        if (known == null) {
            known = java.util.Optional.ofNullable(tear(cx, cz));
            RAW_TEARS.put(key, known);
        }
        return known.orElse(null);
    }

    private static Tear tear(int cx, int cz) {
        long h = hash(salt + 409, cx, cz);
        // seven cells of eight have one, if a stream runs there that can be torn
        if ((h >>> 20 & 7) >= 7) {
            return null;
        }
        int px = cx * TEAR_CELL + (int)((h >>> 8 & 63) * TEAR_CELL / 64), pz = cz * TEAR_CELL + (int)((h >>> 14 & 63) * TEAR_CELL / 64);
        if (Math.sqrt((double)px * px + (double)pz * pz) < MIDDLE + 150.0) {
            return null;
        }
        int[] near = streamNear(px, pz, 36);
        double[] c = near == null ? null : centre(near[0] + 0.5, near[1] + 0.5);
        if (c == null || Math.sqrt(c[0] * c[0] + c[1] * c[1]) < MIDDLE + 150.0 || backwaterNear(c[0], c[1], 18.0) != null) {
            return null;
        }
        // not where two streams run together or cross: a tear there would be a hole in a meeting of ways, not a break in one
        int which = fieldOf(c[0], c[1]);
        if (Math.abs(sampleOf(1 - which, c[0], c[1])[0]) < 16.0) {
            return null;
        }
        // and not by an island: every island keeps the shore it lies against
        int x = MathHelper.floor(c[0]), z = MathHelper.floor(c[1]);
        for (Island i : islands(x - 44, z - 44, x + 44, z + 44)) {
            double dx = c[0] - i.x(), dz = c[1] - i.z();
            if (Math.sqrt(dx * dx + dz * dz) < i.radius() + 16.0) {
                return null;
            }
        }
        double[] dir = downstream(which, c[0], c[1]);
        // half of them would be wide; but a wide one wants a longer straight reach than a narrow one, and where it has none the tear is narrow
        if ((h >>> 27 & 7) < 4) {
            double half = 5.5 + (h >>> 30 & 3) * 0.3;
            if (tearFits(which, c, dir, half, TAPER_WIDE)) {
                return new Tear(c[0], c[1], dir[0], dir[1], half, true);
            }
        }
        return tearFits(which, c, dir, 1.5, TAPER_NARROW) ? new Tear(c[0], c[1], dir[0], dir[1], 1.5, false) : null;
    }

    /** Whether a tear of this half length can lie at this spot of a stream's middle line. */
    private static boolean tearFits(int which, double[] c, double[] dir, double half, double taper) {
        // a tear is a break in a stretch that runs straight: followed along its middle line to a few blocks past either brink, the
        // stream does not turn. (At the head of a bend a tear would take the bend out and leave two ends that do not face each other.)
        int past = (int)Math.ceil(half + taper) + 3;
        double[][] ends = new double[2][];
        for (int way = 0; way < 2; way++) {
            double[] p = c;
            double sign = way == 0 ? 1.0 : -1.0;
            for (int step = 0; step < past; step++) {
                double[] d = downstream(which, p[0], p[1]);
                // (as far as a few blocks past the brink it runs straight; further back, where it only thins, it may bend a little)
                if (d[0] * dir[0] + d[1] * dir[1] < (step < Math.ceil(half) + 6 ? 0.95 : 0.8)) {
                    return false;
                }
                p = centreOf(which, p[0] + d[0] * sign, p[1] + d[1] * sign);
                if (p == null) {
                    return false;
                }
            }
            ends[way] = p;
            if (Math.abs((p[0] - c[0]) * dir[0] + (p[1] - c[1]) * dir[1]) < past * 0.85) {
                return false;
            }
        }
        // nothing else lies beside that stretch: no other reach of a stream, that the tear would take a bite out of
        for (double along = -half - taper - 4.0; along <= half + taper + 4.0; along += 1.5) {
            for (double across = 5.0; across <= 13.0; across += 1.0) {
                for (int side = -1; side <= 1; side += 2) {
                    if (streamBase(MathHelper.floor(c[0] + dir[0] * along - dir[1] * across * side), MathHelper.floor(c[1] + dir[1] * along + dir[0] * across * side))) {
                        return false;
                    }
                }
            }
        }
        // the stream is as high on the one side of it as on the other: what is leapt or bridged is a gap, not a step as well
        if (relief) {
            // (where it thins, further back, it may step up or down as a stream does anywhere)
            int at = level(MathHelper.floor(c[0] + dir[0] * (half + 2.0)), MathHelper.floor(c[1] + dir[1] * (half + 2.0)), false);
            for (double along = -half - 4.0; along <= half + 4.0; along += 1.0) {
                for (double across = -3.0; across <= 3.0; across += 1.5) {
                    if (level(MathHelper.floor(c[0] + dir[0] * along - dir[1] * across), MathHelper.floor(c[1] + dir[1] * along + dir[0] * across), false) != at) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /** The tear that takes this spot of the plane out of its stream, or null. */
    public static Tear tearAt(double x, double z) {
        if (!torn || x * x + z * z < (MIDDLE + 100.0) * (MIDDLE + 100.0)) {
            return null;
        }
        int cx = MathHelper.floor(x / TEAR_CELL), cz = MathHelper.floor(z / TEAR_CELL);
        for (int dz = -1; dz <= 1; dz++) {
            for (int dx = -1; dx <= 1; dx++) {
                Tear t = tearOf(cx + dx, cz + dz);
                if (t != null && t.covers(x, z)) {
                    return t;
                }
            }
        }
        return null;
    }

    /** The nearest tear to a spot that lies within this many blocks of it (of its middle, less its own half length), or null. */
    public static Tear tearNear(double x, double z, double reach) {
        if (!torn) {
            return null;
        }
        Tear best = null;
        double bestFar = Double.MAX_VALUE;
        int span = (int)Math.ceil((reach + 8.0) / TEAR_CELL);
        int cx = MathHelper.floor(x / TEAR_CELL), cz = MathHelper.floor(z / TEAR_CELL);
        for (int dz = -span; dz <= span; dz++) {
            for (int dx = -span; dx <= span; dx++) {
                Tear t = tearOf(cx + dx, cz + dz);
                if (t != null) {
                    double far = Math.sqrt((t.x() - x) * (t.x() - x) + (t.z() - z) * (t.z() - z)) - t.half();
                    if (far <= reach && far < bestFar) {
                        bestFar = far;
                        best = t;
                    }
                }
            }
        }
        return best;
    }

    /** Every tear of a stretch of the plane. */
    public static List<Tear> tears(int x0, int z0, int x1, int z1) {
        List<Tear> out = new ArrayList<>();
        if (torn) {
            for (int cz = Math.floorDiv(z0, TEAR_CELL); cz <= Math.floorDiv(z1, TEAR_CELL); cz++) {
                for (int cx = Math.floorDiv(x0, TEAR_CELL); cx <= Math.floorDiv(x1, TEAR_CELL); cx++) {
                    Tear t = tearOf(cx, cz);
                    if (t != null && t.x() >= x0 && t.x() <= x1 + 1 && t.z() >= z0 && t.z() <= z1 + 1) {
                        out.add(t);
                    }
                }
            }
        }
        return out;
    }

    /** {how far from the middle line of the nearer stream, in blocks; the way across it, as a unit vector (x, z)} at a spot. */
    private static double[] sample(double x, double z) {
        double[] a = sampleOf(0, x, z), b = sampleOf(1, x, z);
        return Math.abs(a[0]) <= Math.abs(b[0]) ? a : b;
    }

    /** The same for the streams of one of the two fields alone: 0 or 1. */
    public static double[] sampleOf(int which, double x, double z) {
        double f = field(which, x, z);
        double gx = (field(which, x + 1.0, z) - field(which, x - 1.0, z)) * 0.5, gz = (field(which, x, z + 1.0) - field(which, x, z - 1.0)) * 0.5;
        double slope = Math.sqrt(gx * gx + gz * gz);
        return new double[]{f / Math.max(slope, MIN_SLOPE), slope < 1.0e-9 ? 1.0 : gx / slope, slope < 1.0e-9 ? 0.0 : gz / slope};
    }

    /** Which of the two fields the nearest stream to a spot belongs to. */
    public static int fieldOf(double x, double z) {
        return Math.abs(sampleOf(0, x, z)[0]) <= Math.abs(sampleOf(1, x, z)[0]) ? 0 : 1;
    }

    /** The spot on the middle line of the nearest stream of one field, as {x, z}; null if none runs within a few blocks. */
    public static double[] centreOf(int which, double x, double z) {
        for (int step = 0; step < 4; step++) {
            double[] s = sampleOf(which, x, z);
            if (Math.abs(s[0]) > 12.0) {
                return null;
            }
            x -= s[1] * s[0];
            z -= s[2] * s[0];
        }
        return Math.abs(sampleOf(which, x, z)[0]) <= 1.0 ? new double[]{x, z} : null;
    }

    /** The way a stream of one field runs at a spot, as a unit vector {x, z}: along itself, towards the middle of the plane. */
    public static double[] downstream(int which, double x, double z) {
        double[] s = sampleOf(which, x, z);
        double tx = -s[2], tz = s[1];
        double sign = -(tx * x + tz * z) >= 0.0 ? 1.0 : -1.0;
        return new double[]{tx * sign, tz * sign};
    }

    /** The spot on the middle line of the nearest stream to (x, z), as {x, z}; null if no stream runs within a few blocks. */
    public static double[] centre(double x, double z) {
        for (int step = 0; step < 4; step++) {
            double[] s = sample(x, z);
            if (Math.abs(s[0]) > 12.0) {
                return null;
            }
            x -= s[1] * s[0];
            z -= s[2] * s[0];
        }
        return Math.abs(sample(x, z)[0]) <= 1.0 ? new double[]{x, z} : null;
    }

    /** How far the spot is from the middle line of the nearest stream, in blocks, roughly; negative on the other bank. */
    public static double offCentre(double x, double z) {
        return sample(x, z)[0];
    }

    /** Whether a stream runs over this column, as the streams are laid before anything is torn out of them: what the plane is built round. */
    public static boolean streamBase(int x, int z) {
        return Math.abs(offCentre(x + 0.5, z + 0.5)) <= width(x + 0.5, z + 0.5) * 0.5 || backwaterAt(x + 0.5, z + 0.5) != null;
    }

    /** Whether a stream runs over this column: light to walk on. Where a stream is torn there is none, and before a tear there is less of it. */
    public static boolean stream(int x, int z) {
        return streamBase(x, z) && (!torn || whole(x + 0.5, z + 0.5));
    }

    /**
     * Whether a spot of a stream is there still where the upper reaches are torn: it is not in a tear, and not in what a stream
     * loses of its breadth as it comes to one. Before a tear the stream thins evenly, from all of its breadth to a tongue.
     */
    private static boolean whole(double x, double z) {
        if (x * x + z * z < (MIDDLE + 100.0) * (MIDDLE + 100.0)) {
            return true;
        }
        Tear t = tearNear(x, z, TAPER_WIDE + 2.0);
        if (t == null) {
            return true;
        }
        double[] at = t.place(x, z);
        if (Math.abs(at[1]) > ACROSS) {
            return true;
        }
        double k = (Math.abs(at[0]) - t.half()) / t.taper();
        if (k <= 0.0) {
            return false;
        }
        return k >= 1.0 || Math.abs(offCentre(x, z)) <= TONGUE + Math.max(0.0, width(x, z) * 0.5 - TONGUE) * k;
    }

    /** Whether this column is of a stream as the streams are laid, and is not there: it lies in a tear, or in what the stream has lost of its breadth before one. */
    public static boolean tornAway(int x, int z) {
        return torn && streamBase(x, z) && !whole(x + 0.5, z + 0.5);
    }

    /** Whether this column is a gap in a stream narrow enough to be leapt: for reckoning what joins what, it is no break. */
    public static boolean leap(int x, int z) {
        if (!torn) {
            return false;
        }
        Tear t = tearAt(x + 0.5, z + 0.5);
        return t != null && !t.wide() && streamBase(x, z);
    }

    /**
     * Which way the stream carries what stands on it here: along itself, and of the two ways along, the one that leads back towards the
     * middle of the plane, where the sleepers are. Its length is the speed, in blocks a tick. Zero where there is no stream.
     */
    public static Vec3d flow(double x, double z) {
        double[] s = sample(x, z);
        // in a backwater the current stands still
        if (Math.abs(s[0]) > width(x, z) * 0.5 + 0.5 || backwaterAt(x, z) != null) {
            return Vec3d.ZERO;
        }
        double tx = -s[2], tz = s[1];
        // towards the middle; at the middle itself, round it
        double home = -(tx * x + tz * z);
        double far = Math.sqrt(x * x + z * z);
        double sign = far < 48.0 ? 1.0 : home >= 0.0 ? 1.0 : -1.0;
        // where the stream runs square to the way home it slackens, and there it turns
        double keen = far < 48.0 ? 1.0 : MathHelper.clamp(Math.abs(home) / far * 4.0, 0.25, 1.0);
        double speed = (0.035 + 0.03 * MathHelper.clamp(9.0 / width(x, z) - 1.0, 0.0, 1.0)) * keen * (fast ? 2.0 : 1.0);
        return new Vec3d(tx * sign * speed, 0.0, tz * sign * speed);
    }

    /** Whether what lies on a stream here is borne so many blocks down it without coming to a tear. */
    public static boolean bears(double x, double z, double along) {
        for (double gone = 0.0; torn && gone < along; gone += 1.0) {
            Vec3d way = flow(x, z);
            double speed = way.length();
            if (speed < 1.0E-4) {
                return true;
            }
            x += way.x / speed;
            z += way.z / speed;
            if (!stream((int)Math.floor(x), (int)Math.floor(z))) {
                return false;
            }
        }
        return true;
    }

    /** How far up the streams a spot lies: 0 the lower reaches, 1 the middle, 2 the upper, 3 the source. */
    public static int zone(double x, double z) {
        double far = Math.sqrt(x * x + z * z);
        return far < LOWER ? 0 : far < MIDDLE ? 1 : far < UPPER ? 2 : 3;
    }

    /**
     * The island of a cell of the lattice, or null if the cell has none. An island is thought of somewhere in its cell and then drawn to
     * the nearest stream, until its rim lies a block into the stream's bank.
     */
    public static Island island(int cx, int cz) {
        if (KNOWN_FOR != salt) {
            KNOWN.clear();
            THOUGHT.clear();
            KNOWN_FOR = salt;
        }
        return KNOWN.computeIfAbsent(((long)cx << 32) ^ (cz & 0xFFFFFFFFL), k -> java.util.Optional.ofNullable(settle(cx, cz))).orElse(null);
    }

    /** What has been worked out about the cells of the lattice so far, and for which number: what each has thought of, and what has come of it. */
    private static final java.util.Map<Long, java.util.Optional<Island>> KNOWN = new java.util.concurrent.ConcurrentHashMap<>(), THOUGHT = new java.util.concurrent.ConcurrentHashMap<>();
    private static volatile long KNOWN_FOR;
    /** So much air there is at least between two islands; and so far, in cells, one may have been drawn away from where it was thought of, by the stream. */
    private static final int APART = 3, DRAWN = 3;

    /** Two cells may have thought of the same stretch of the bank. No island lies over another: the one with more on it stays, and the other one never was. */
    private static Island settle(int cx, int cz) {
        Island mine = thought(cx, cz);
        for (int dz = -DRAWN; mine != null && dz <= DRAWN; dz++) {
            for (int dx = -DRAWN; dx <= DRAWN; dx++) {
                Island other = dx == 0 && dz == 0 ? null : thought(cx + dx, cz + dz);
                if (other != null && yields(mine, other)) {
                    return null;
                }
            }
        }
        return mine;
    }

    private static Island thought(int cx, int cz) {
        return THOUGHT.computeIfAbsent(((long)cx << 32) ^ (cz & 0xFFFFFFFFL), k -> java.util.Optional.ofNullable(think(cx, cz))).orElse(null);
    }

    /** What there is to see on an island of each kind, one against another. */
    private static final int[] WORTH = {3, 5, 0, 1, 8, 7, 6, 4, 2, 5, 9};

    private static boolean yields(Island mine, Island other) {
        double dx = other.x - mine.x, dz = other.z - mine.z, far = Math.sqrt(dx * dx + dz * dz);
        // (a rim is not a circle: it may stand out by a fourteenth of the reach)
        if (far >= (mine.radius + other.radius) * 1.07 + APART) {
            return false;
        }
        int less = Integer.compare(WORTH[mine.kind] * 2 + (mine.onirite ? 1 : 0), WORTH[other.kind] * 2 + (other.onirite ? 1 : 0));
        return less != 0 ? less < 0 : Long.compareUnsigned(mine.seed, other.seed) < 0;
    }

    private static Island think(int cx, int cz) {
        long h = hash(salt + 101, cx, cz);
        double ox = cx * CELL + 12 + (h & 0xFF) / 255.0 * (CELL - 24), oz = cz * CELL + 12 + (h >> 8 & 0xFF) / 255.0 * (CELL - 24);
        int zone = zone(ox, oz);
        // islands are few; further up the streams there are a few more
        if ((h >> 16 & 0xFF) > 70 + zone * 14) {
            return null;
        }
        int pick = (int)(h >> 24 & 0xFF);
        int kind = pick < 100 ? GROVE : pick < 160 ? RUIN : pick < 215 ? BARE : ODDITY;
        // some of the bare ones have something built on them: further up a lighthouse or a reading room, anywhere now and then a mirror lake
        if (kind == BARE && pick < 197) {
            kind = pick >= 190 ? LAKE : zone == 0 ? BARE : pick < 175 ? LIGHTHOUSE : READING;
        }
        // in the lower and middle reaches one island in five is a stall of the Sandman, and in the lower ones another one in five a shoal of lost things
        if (zone <= 1 && (h >> 44 & 0xFF) % 5 == 0) {
            kind = SHOP;
        } else if (zone == 0 && (h >> 44 & 0xFF) % 5 == 1) {
            kind = SHOAL;
        }
        // one oddity in four is a riddle
        if (kind == ODDITY && (h >> 52 & 3) == 0) {
            kind = RIDDLE;
        }
        // in the upper reaches and beyond, one ruin in four is no ruin but a maze of memories that are not one's own: a wide island
        if (kind == RUIN && zone >= 2 && (h >> 54 & 3) == 0) {
            kind = MAZE;
        }
        int radius = kind == MAZE ? 16 : kind == SHOP || kind == LAKE ? 8 : kind == RIDDLE ? 7 : kind == SHOAL ? 9 : kind == LIGHTHOUSE ? 8 : kind == READING ? 7 : kind == ODDITY ? 4 + (int)(h >> 32 & 1) : 6 + (int)(h >> 32 & 7);
        double x = ox, z = oz;
        for (int step = 0; step < 60; step++) {
            double[] s = sample(x, z);
            double off = s[0];
            double side = off < 0.0 ? -1.0 : 1.0;
            double want = (width(x, z) * 0.5 + radius - 1.5) * side;
            if (Math.abs(off - want) < 0.6) {
                // onirite lies under one island in four of the upper reaches; in the Source under one in two, and deep in it under three in four
                double deep = Math.sqrt(x * x + z * z) - UPPER;
                long lot = h >> 40 & 3;
                boolean onirite = zone >= 2 && (deep >= SOURCE_RICH ? lot != 3 : deep > 0.0 ? lot <= 1 : lot == 0) && kind != ODDITY && kind != RIDDLE && kind != MAZE;
                Island island = new Island(MathHelper.floor(x), MathHelper.floor(z), radius, kind, zone, onirite, h);
                // its rim has to lie against the stream for certain: an island no one can walk to is no island
                double dx = -s[1] * side, dz = -s[2] * side, rim = island.reach(dx, dz);
                boolean joined = false;
                for (double out = rim - 1.5; out <= rim + 1.0 && !joined; out += 0.5) {
                    int rx = MathHelper.floor(island.x + 0.5 + dx * out), rz = MathHelper.floor(island.z + 0.5 + dz * out);
                    joined = streamBase(rx, rz) && (island.covers(rx, rz) || island.covers(rx - (int)Math.signum(dx), rz) || island.covers(rx, rz - (int)Math.signum(dz)));
                }
                // (nor does one lie over a quiet backwater: there are few of those)
                return joined && backwaterNear(island.x + 0.5, island.z + 0.5, radius * 1.07 + 1.0) == null ? island : null;
            }
            // a step across the stream: towards it if too far, away if too close
            double move = MathHelper.clamp(off - want, -3.0, 3.0);
            x -= s[1] * move;
            z -= s[2] * move;
        }
        return null;
    }

    /** Every island that reaches into the square from (x0, z0) to (x1, z1). */
    public static List<Island> islands(int x0, int z0, int x1, int z1) {
        List<Island> out = new ArrayList<>();
        int reach = CELL + 16;
        for (int cz = Math.floorDiv(z0 - reach, CELL); cz <= Math.floorDiv(z1 + reach, CELL); cz++) {
            for (int cx = Math.floorDiv(x0 - reach, CELL); cx <= Math.floorDiv(x1 + reach, CELL); cx++) {
                Island i = island(cx, cz);
                if (i != null && i.x + i.radius + 2 >= x0 && i.x - i.radius - 2 <= x1 && i.z + i.radius + 2 >= z0 && i.z - i.radius - 2 <= z1) {
                    out.add(i);
                }
            }
        }
        return out;
    }

    /** The nearest spot of a stream to (x, z), looked for out to {@code reach} blocks; null if there is none so near. */
    public static BlockPos nearestStream(int x, int z, int reach) {
        int[] at = streamNear(x, z, reach);
        if (at != null && torn && !stream(at[0], at[1])) {
            // the stream is torn just there: the nearest of it that is whole, a little way along
            int[] whole = null;
            for (int r = 1; r <= 10 && whole == null; r++) {
                for (int dz = -r; dz <= r && whole == null; dz++) {
                    for (int dx = -r; dx <= r && whole == null; dx++) {
                        if (Math.max(Math.abs(dx), Math.abs(dz)) == r && stream(at[0] + dx, at[1] + dz)) {
                            whole = new int[]{at[0] + dx, at[1] + dz};
                        }
                    }
                }
            }
            at = whole;
        }
        return at == null ? null : new BlockPos(at[0], level(at[0], at[1]), at[1]);
    }

    /** The same search, for where and not how high: the height of an island is worked out from this, and must not ask for heights itself. */
    private static int[] streamNear(int x, int z, int reach) {
        if (streamBase(x, z)) {
            return new int[]{x, z};
        }
        // walk across towards the middle line: a few steps find the stream if there is one
        double px = x + 0.5, pz = z + 0.5;
        for (int step = 0; step < reach; step++) {
            double[] s = sample(px, pz);
            if (Math.abs(s[0]) <= width(px, pz) * 0.5 - 0.4) {
                int bx = MathHelper.floor(px), bz = MathHelper.floor(pz);
                if (streamBase(bx, bz)) {
                    return (bx - x) * (bx - x) + (bz - z) * (bz - z) <= reach * reach ? new int[]{bx, bz} : null;
                }
                // the point is on the stream but the middle of its block is not quite: on a narrow stream that happens. A little further in, then
            }
            double move = MathHelper.clamp(s[0], -2.0, 2.0);
            if (Math.abs(move) < 0.5) {
                move = s[0] < 0.0 ? -0.5 : 0.5;
            }
            px -= s[1] * move;
            pz -= s[2] * move;
        }
        // the walk follows the slope of the field, and here and there the slope leads into a hollow between two streams and stays there.
        // Then the streams are simply looked for, round by round outward
        int most = Math.min(reach, 192);
        for (int r = 2; r <= most; r += 2) {
            for (int k = -r; k < r; k += 2) {
                int[][] ring = {{k, -r}, {r, k}, {-k, r}, {-r, -k}};
                for (int[] c : ring) {
                    if (streamBase(x + c[0], z + c[1]) && c[0] * c[0] + c[1] * c[1] <= reach * reach) {
                        return new int[]{x + c[0], z + c[1]};
                    }
                }
            }
        }
        return null;
    }
}
