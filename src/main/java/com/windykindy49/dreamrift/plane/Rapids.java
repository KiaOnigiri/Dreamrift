package com.windykindy49.dreamrift.plane;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.block.PlaneThings;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.entity.RaftEntity;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * The rapids of the plane: stretches of a stream with stones standing in it, a gate at the head and a gate at the foot, run on a raft
 * against the clock. Where they lie comes from the same number as the streams do, so the generator and the game agree without anything
 * being stored. At the foot stands a chest that pays the one who ran well, once a night; when several run together, it pays the first.
 */
public final class Rapids {
    public static final int REGION = 256, SHORTEST = 180, LONGEST = 420, FEWEST_STONES = 4;
    /** How far along its course the clock starts, and how far from its end it stops. */
    private static final int HEAD = 4, FOOT = 5;
    public static final int BRONZE = 1, SILVER = 2, GOLD = 3;
    /** Blocks a tick, on average, that earn silver and gold. */
    public static double SILVER_PACE = 0.3, GOLD_PACE = 0.42;
    public static final byte ROCK = 0, GATE_START = 1, GATE_FINISH = 2, BASE = 3, CHEST = 4, TUFT = 5, LAMP = 6, POST = 7;

    /** One thing the generator puts down for a course. */
    public record Placed(int x, int y, int z, byte what) {
        public BlockState state() {
            return switch (this.what) {
                case GATE_START -> ModBlocks.RAPIDS_GATE.getDefaultState();
                case GATE_FINISH -> ModBlocks.RAPIDS_GATE.getDefaultState().with(PlaneThings.RapidsGate.FINISH, true);
                case CHEST -> ModBlocks.RAPIDS_CHEST.getDefaultState();
                case TUFT -> ModBlocks.CLOUD_WOOL.getDefaultState();
                case LAMP -> net.minecraft.block.Blocks.LANTERN.getDefaultState();
                case POST -> ModBlocks.SLEEP_LOG.getDefaultState();
                default -> ModBlocks.DREAMSTONE.getDefaultState();
            };
        }
    }

    /** A run of rapids: the middle line of its stream block by block from head to foot, and what stands along it. */
    public static final class Course {
        public final String id;
        public final double[] xs, zs;
        public final List<Placed> placed = new ArrayList<>();
        private final Map<Long, List<Placed>> byChunk = new HashMap<>();
        public BlockPos chest;

        Course(String id, double[] xs, double[] zs) {
            this.id = id;
            this.xs = xs;
            this.zs = zs;
        }

        public int length() {
            return this.xs.length;
        }

        public Vec3d at(int i) {
            i = MathHelper.clamp(i, 0, this.xs.length - 1);
            return new Vec3d(this.xs[i], PlaneField.level(MathHelper.floor(this.xs[i]), MathHelper.floor(this.zs[i])) + 1, this.zs[i]);
        }

        public int startIndex() {
            return HEAD;
        }

        public int finishIndex() {
            return this.xs.length - 1 - FOOT;
        }

        void put(int x, int y, int z, byte what) {
            // a course is thought out as if the plane lay flat; each thing of it is then set at the height the plane has where it stands
            Placed p = new Placed(x, y - PlaneField.LEVEL + PlaneField.level(x, z), z, what);
            this.placed.add(p);
            this.byChunk.computeIfAbsent(ChunkPos.toLong(x >> 4, z >> 4), k -> new ArrayList<>()).add(p);
        }
    }

    private static final class Run {
        Course course;
        int at;
        long started, seen;
        long race;
    }

    /** (what is known is read by everybody at once, and nobody waits for it while another region is thought out) */
    private static final Map<Long, Optional<Course>> KNOWN = new java.util.concurrent.ConcurrentHashMap<>();
    private static final Map<Long, Optional<Course>> RAW = new HashMap<>();
    /** Courses that come this near one another are in one another's way. */
    private static final double MEET = 8.0;
    private static volatile long KNOWN_FOR;
    private static final Map<UUID, Run> RUNS = new HashMap<>();
    /** Races whose chest has been won already. */
    private static final Set<Long> WON = new HashSet<>();
    private static long races;

    private Rapids() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(Rapids::tick);
    }

    // ------------------------------------------------------------------------------------------------ where they lie

    /** The course of a region of the plane, or null if it has none. */
    public static Course course(int rx, int rz) {
        long key = ((long)rx << 32) ^ (rz & 0xFFFFFFFFL);
        Optional<Course> known = KNOWN_FOR == PlaneField.salt ? KNOWN.get(key) : null;
        if (known != null) {
            return known.orElse(null);
        }
        synchronized (RAW) {
            if (KNOWN_FOR != PlaneField.salt) {
                KNOWN.clear();
                RAW.clear();
                KNOWN_FOR = PlaneField.salt;
            }
            known = KNOWN.get(key);
            if (known == null) {
                known = Optional.ofNullable(stands(rx, rz) ? raw(rx, rz) : null);
                KNOWN.put(key, known);
            }
            return known.orElse(null);
        }
    }

    /** The course a region would have if it had the plane to itself. */
    private static Course raw(int rx, int rz) {
        return RAW.computeIfAbsent(((long)rx << 32) ^ (rz & 0xFFFFFFFFL), k -> Optional.ofNullable(think(rx, rz))).orElse(null);
    }

    /** Which of two regions keeps its course where the two would run into one another. */
    private static boolean before(int ax, int az, int bx, int bz) {
        long a = PlaneField.hash(PlaneField.salt + 223, ax, az), b = PlaneField.hash(PlaneField.salt + 223, bx, bz);
        return a != b ? a < b : ax != bx ? ax < bx : az < bz;
    }

    /**
     * Two regions may think of the same stretch of one stream, or of two streams that cross: two courses in one water, the stones of
     * one in the way of the other, and one chest for both. Of such a pair only one stands: a course gives way to one that comes
     * before it and stands itself.
     */
    private static boolean stands(int rx, int rz) {
        Course mine = raw(rx, rz);
        if (mine == null) {
            return false;
        }
        for (int dz = -3; dz <= 3; dz++) {
            for (int dx = -3; dx <= 3; dx++) {
                if ((dx != 0 || dz != 0) && before(rx + dx, rz + dz, rx, rz)) {
                    Course other = raw(rx + dx, rz + dz);
                    if (other != null && meet(mine, other) && course(rx + dx, rz + dz) != null) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /** Whether two courses come within a few blocks of one another anywhere. */
    private static boolean meet(Course a, Course b) {
        double[] ba = bounds(a), bb = bounds(b);
        if (ba[0] > bb[2] + MEET || bb[0] > ba[2] + MEET || ba[1] > bb[3] + MEET || bb[1] > ba[3] + MEET) {
            return false;
        }
        Set<Long> cells = new HashSet<>();
        int cell = (int)MEET;
        for (int i = 0; i < a.xs.length; i++) {
            cells.add(ChunkPos.toLong(MathHelper.floor(a.xs[i] / cell), MathHelper.floor(a.zs[i] / cell)));
        }
        for (int i = 0; i < b.xs.length; i++) {
            int x = MathHelper.floor(b.xs[i] / cell), z = MathHelper.floor(b.zs[i] / cell);
            for (int dz = -1; dz <= 1; dz++) {
                for (int dx = -1; dx <= 1; dx++) {
                    if (cells.contains(ChunkPos.toLong(x + dx, z + dz))) {
                        return true;
                    }
                }
            }
        }
        return a.chest != null && a.chest.equals(b.chest);
    }

    private static double[] bounds(Course c) {
        double[] out = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
        for (int i = 0; i < c.xs.length; i++) {
            out[0] = Math.min(out[0], c.xs[i]);
            out[1] = Math.min(out[1], c.zs[i]);
            out[2] = Math.max(out[2], c.xs[i]);
            out[3] = Math.max(out[3], c.zs[i]);
        }
        return out;
    }

    public static Course byId(String id) {
        int cut = id.indexOf('_');
        try {
            return cut < 0 ? null : course(Integer.parseInt(id.substring(0, cut)), Integer.parseInt(id.substring(cut + 1)));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Every course that may reach into the square of regions around a spot. */
    public static List<Course> near(double x, double z) {
        List<Course> out = new ArrayList<>();
        int rx = MathHelper.floor(x / REGION), rz = MathHelper.floor(z / REGION);
        for (int dz = -2; dz <= 2; dz++) {
            for (int dx = -2; dx <= 2; dx++) {
                Course c = course(rx + dx, rz + dz);
                if (c != null) {
                    out.add(c);
                }
            }
        }
        return out;
    }

    /** Those of them that are known by now. For whoever asks in every tick: a region that nobody has thought out yet takes a second or more, and is thought out beside the game. */
    private static List<Course> known(double x, double z) {
        List<Course> out = new ArrayList<>();
        int rx = MathHelper.floor(x / REGION), rz = MathHelper.floor(z / REGION);
        for (int dz = -2; dz <= 2 && KNOWN_FOR == PlaneField.salt; dz++) {
            for (int dx = -2; dx <= 2; dx++) {
                KNOWN.getOrDefault(((long)(rx + dx) << 32) ^ (rz + dz & 0xFFFFFFFFL), Optional.empty()).ifPresent(out::add);
            }
        }
        return out;
    }

    /** What the courses put into a chunk. */
    public static List<Placed> blocks(int chunkX, int chunkZ) {
        List<Placed> out = new ArrayList<>();
        long key = ChunkPos.toLong(chunkX, chunkZ);
        for (Course c : near(chunkX * 16 + 8, chunkZ * 16 + 8)) {
            List<Placed> here = c.byChunk.get(key);
            if (here != null) {
                out.addAll(here);
            }
        }
        return out;
    }

    /** Whether anything of a run of rapids (a stone, a gate, its chest) stands within this many columns of a spot. */
    public static boolean near(int x, int z, int reach) {
        for (int cz = z - reach >> 4; cz <= z + reach >> 4; cz++) {
            for (int cx = x - reach >> 4; cx <= x + reach >> 4; cx++) {
                for (Placed p : blocks(cx, cz)) {
                    if (Math.abs(p.x() - x) <= reach && Math.abs(p.z() - z) <= reach) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /** How many cells of stream lie from the middle line out along (ax, az), not counting the middle one; stops at eight. */
    private static int bank(double x, double z, double ax, double az) {
        int n = 0;
        while (n < 8 && PlaneField.stream(MathHelper.floor(x + ax * (n + 1)), MathHelper.floor(z + az * (n + 1)))) {
            n++;
        }
        return n;
    }

    private static Course think(int rx, int rz) {
        // two places in the region are tried for the head of a course
        for (int attempt = 0; attempt < 2; attempt++) {
            Course c = think(rx, rz, PlaneField.hash(PlaneField.salt + 211 + attempt * 17, rx, rz));
            if (c != null) {
                return c;
            }
        }
        return null;
    }

    /** Whether a raft's width of clear stream leads from one point of a line to another, past the stones: looked for among the cells near that stretch of the line. */
    private static boolean passes(List<double[]> line, int from, int to, Set<Long> stones, Map<Long, Boolean> streams) {
        from = Math.max(0, from);
        to = Math.min(line.size() - 1, to);
        Set<Long> near = new HashSet<>();
        for (int i = from; i <= to; i++) {
            int x = MathHelper.floor(line.get(i)[0]), z = MathHelper.floor(line.get(i)[1]);
            for (int dz = -7; dz <= 7; dz++) {
                for (int dx = -7; dx <= 7; dx++) {
                    near.add(BlockPos.asLong(x + dx, 0, z + dz));
                }
            }
        }
        java.util.function.LongPredicate open = cell -> {
            if (!near.contains(cell)) {
                return false;
            }
            int x = BlockPos.unpackLongX(cell), z = BlockPos.unpackLongZ(cell);
            for (int dz = 0; dz <= 1; dz++) {
                for (int dx = 0; dx <= 1; dx++) {
                    int sx = x + dx, sz = z + dz;
                    if (stones.contains(BlockPos.asLong(sx, PlaneField.LEVEL + 1, sz)) || !streams.computeIfAbsent(BlockPos.asLong(sx, 0, sz), k -> PlaneField.stream(sx, sz))) {
                        return false;
                    }
                }
            }
            return true;
        };
        java.util.ArrayDeque<Long> queue = new java.util.ArrayDeque<>();
        Set<Long> seen = new HashSet<>();
        int fx = MathHelper.floor(line.get(from)[0]), fz = MathHelper.floor(line.get(from)[1]);
        for (int dz = -1; dz <= 0; dz++) {
            for (int dx = -1; dx <= 0; dx++) {
                long cell = BlockPos.asLong(fx + dx, 0, fz + dz);
                if (open.test(cell) && seen.add(cell)) {
                    queue.add(cell);
                }
            }
        }
        double tx = line.get(to)[0], tz = line.get(to)[1];
        while (!queue.isEmpty()) {
            long cell = queue.poll();
            int x = BlockPos.unpackLongX(cell), z = BlockPos.unpackLongZ(cell);
            if (Math.abs(x - tx) <= 2.0 && Math.abs(z - tz) <= 2.0) {
                return true;
            }
            for (int d = 0; d < 4; d++) {
                long next = BlockPos.asLong(x + (d == 0 ? 1 : d == 1 ? -1 : 0), 0, z + (d == 2 ? 1 : d == 3 ? -1 : 0));
                if (!seen.contains(next) && open.test(next)) {
                    seen.add(next);
                    queue.add(next);
                }
            }
        }
        return false;
    }

    private static Course think(int rx, int rz, long h) {
        int cx = rx * REGION + 40 + (int)((h >> 8 & 0xFF) * (REGION - 80) / 255), cz = rz * REGION + 40 + (int)((h >> 16 & 0xFF) * (REGION - 80) / 255);
        // the middle of the plane is where sleepers come out; no stones there
        if ((double)cx * cx + (double)cz * cz < 360.0 * 360.0) {
            return null;
        }
        BlockPos from = PlaneField.nearestStream(cx, cz, 70);
        // (no course on a stream that lies adrift: no one could come to its head)
        if (from == null || PlaneField.adrift(from.getX(), from.getZ())) {
            return null;
        }
        // a course keeps to one stream. Where another crosses it, it runs straight on through the crossing
        int which = PlaneField.fieldOf(from.getX() + 0.5, from.getZ() + 0.5);
        double[] p = PlaneField.centreOf(which, from.getX() + 0.5, from.getZ() + 0.5);
        if (p == null) {
            return null;
        }
        // each point: {x, z, the way the stream runs there (x, z), whether the banks there are the stream's own}
        List<double[]> line = new ArrayList<>();
        double px = 0.0, pz = 0.0;
        for (int step = 0; step < LONGEST + 60; step++) {
            double[] dir = PlaneField.downstream(which, p[0], p[1]);
            // where the stream turns back on itself, the course ends
            if (step > 0 && dir[0] * px + dir[1] * pz < 0.6) {
                break;
            }
            // and it keeps clear of the middle of the plane all the way
            if (p[0] * p[0] + p[1] * p[1] < 300.0 * 300.0 || !PlaneField.stream(MathHelper.floor(p[0]), MathHelper.floor(p[1]))) {
                break;
            }
            // where the stream widens into a quiet backwater there is no current to ride: a course ends short of it
            if (PlaneField.backwaterNear(p[0], p[1], 8.0) != null) {
                break;
            }
            // nor does a course run up to where the stream is torn: it ends a way short of the brink, and one that would begin at a brink begins further down
            boolean torn = PlaneField.tearNear(p[0], p[1], 22.0) != null;
            if (torn && !line.isEmpty()) {
                break;
            }
            if (!torn) {
                boolean own = bank(p[0], p[1], -dir[1], dir[0]) + bank(p[0], p[1], dir[1], -dir[0]) + 1 <= PlaneField.width(p[0], p[1]) + 3.5;
                line.add(new double[]{p[0], p[1], dir[0], dir[1], own ? 1.0 : 0.0, own && gateable(p[0], p[1], -dir[1], dir[0]) ? 1.0 : 0.0});
            }
            px = dir[0];
            pz = dir[1];
            double[] q = PlaneField.centreOf(which, p[0] + dir[0], p[1] + dir[1]);
            if (q == null) {
                break;
            }
            p = q;
        }
        // the gates want the stream's own banks to stand on: the line is cut back at both ends until they have them
        int cut = Math.min(8, line.size());
        line.subList(line.size() - cut, line.size()).clear();
        // (and banks that are not an island's with something built on it: a post or the chest would stand in its walls)
        while (line.size() > HEAD && line.get(HEAD)[5] == 0.0) {
            line.remove(0);
        }
        while (line.size() > FOOT && line.get(line.size() - 1 - FOOT)[5] == 0.0) {
            line.remove(line.size() - 1);
        }
        if (line.size() > LONGEST) {
            line.subList(LONGEST, line.size()).clear();
            while (line.size() > FOOT && line.get(line.size() - 1 - FOOT)[5] == 0.0) {
                line.remove(line.size() - 1);
            }
        }
        int n = line.size();
        if (n < SHORTEST) {
            return null;
        }
        double[] xs = new double[n], zs = new double[n];
        for (int i = 0; i < n; i++) {
            xs[i] = line.get(i)[0];
            zs[i] = line.get(i)[1];
        }
        Course course = new Course(rx + "_" + rz, xs, zs);
        int level = PlaneField.LEVEL;
        // the stones: now against one bank, now against the other, now in midstream. Each cluster is kept only if a raft can still get by
        int side = (h >> 24 & 1) == 0 ? 1 : -1;
        Set<Long> stones = new HashSet<>();
        Map<Long, Boolean> streams = new HashMap<>();
        for (int i = 20, k = 0; i < n - 16; i += 12 + (int)(PlaneField.hash(h, i, k) & 7), k++) {
            boolean clean = true;
            for (int j = i - 2; j <= i + 2; j++) {
                clean &= line.get(j)[4] != 0.0;
            }
            if (!clean) {
                continue;
            }
            double x = xs[i], z = zs[i], ax = -line.get(i)[3] * side, az = line.get(i)[2] * side;
            int near = bank(x, z, ax, az), far = bank(x, z, -ax, -az), cells = near + far + 1;
            if (cells < 5) {
                continue;
            }
            Set<Long> cluster = new HashSet<>();
            if (cells >= 8 && k % 3 == 2) {
                // a stone in midstream, water on both hands
                for (int t = 0; t <= 1; t++) {
                    cluster.add(BlockPos.asLong(MathHelper.floor(x + ax * t), level + 1, MathHelper.floor(z + az * t)));
                }
            } else {
                int count = Math.min(3, cells - 3);
                for (int t = 0; t < count; t++) {
                    int bx = MathHelper.floor(x + ax * (near - t)), bz = MathHelper.floor(z + az * (near - t));
                    cluster.add(BlockPos.asLong(bx, level + 1, bz));
                    if (t == 0 && (PlaneField.hash(h + 3, bx, bz) & 1) == 0) {
                        cluster.add(BlockPos.asLong(bx, level + 2, bz));
                    }
                }
                side = -side;
            }
            stones.addAll(cluster);
            if (!passes(line, i - 10, i + 10, stones, streams)) {
                stones.removeAll(cluster);
            }
        }
        // a stretch of stream where hardly a stone found room is no run of rapids
        if (stones.size() < FEWEST_STONES) {
            return null;
        }
        for (long stone : stones) {
            course.put(BlockPos.unpackLongX(stone), BlockPos.unpackLongY(stone), BlockPos.unpackLongZ(stone), ROCK);
        }
        // the gates: a post on either bank at the head and at the foot
        for (int g = 0; g < 2; g++) {
            int i = g == 0 ? course.startIndex() : course.finishIndex();
            double x = xs[i], z = zs[i], ax = -line.get(i)[3], az = line.get(i)[2];
            for (int s = -1; s <= 1; s += 2) {
                int out = bank(x, z, ax * s, az * s) + 1;
                int bx = MathHelper.floor(x + ax * s * out), bz = MathHelper.floor(z + az * s * out);
                course.put(bx, level, bz, BASE);
                course.put(bx, level + 1, bz, g == 0 ? GATE_START : GATE_FINISH);
                // each gate stands on a stone of its own that hangs by the bank, a tuft of cloud under it
                if (!onIsland(bx, bz)) {
                    course.put(bx, level - 1, bz, BASE);
                    course.put(bx, level - 2, bz, TUFT);
                }
                // and behind it, a step further from the water, a post with a lamp, so the gate is found in the dark
                int lx = MathHelper.floor(x + ax * s * (out + 1)), lz = MathHelper.floor(z + az * s * (out + 1));
                if ((lx != bx || lz != bz) && !(g == 1 && s == 1) && !PlaneField.stream(lx, lz) && !onIsland(lx, lz)) {
                    course.put(lx, level, lz, BASE);
                    course.put(lx, level + 1, lz, POST);
                    course.put(lx, level + 2, lz, POST);
                    course.put(lx, level + 3, lz, LAMP);
                    course.put(lx, level - 1, lz, TUFT);
                }
                if (g == 1 && s == 1) {
                    // and by the foot gate, the chest on its own bit of bank
                    int cx2 = MathHelper.floor(x + ax * (out + 1)), cz2 = MathHelper.floor(z + az * (out + 1));
                    if (cx2 == bx && cz2 == bz) {
                        cx2 = MathHelper.floor(x + ax * (out + 2));
                        cz2 = MathHelper.floor(z + az * (out + 2));
                    }
                    course.put(cx2, level, cz2, BASE);
                    course.put(cx2, level + 1, cz2, CHEST);
                    if (!onIsland(cx2, cz2)) {
                        course.put(cx2, level - 1, cz2, TUFT);
                    }
                    course.chest = new BlockPos(cx2, PlaneField.level(cx2, cz2) + 1, cz2);
                }
            }
        }
        return course;
    }

    /**
     * Whether gates may stand at this point of a stream: a post on either bank, a lamp post behind it and the chest by the foot. They
     * may stand on a bare island and on a bank of nothing; not on an island that has something built on it, nor in a maze.
     */
    private static boolean gateable(double x, double z, double ax, double az) {
        for (int s = -1; s <= 1; s += 2) {
            int out = bank(x, z, ax * s, az * s) + 1;
            for (int more = 0; more <= 2; more++) {
                int bx = MathHelper.floor(x + ax * s * (out + more)), bz = MathHelper.floor(z + az * s * (out + more));
                for (PlaneField.Island island : PlaneField.islands(bx - 2, bz - 2, bx + 2, bz + 2)) {
                    if (island.kind() != PlaneField.BARE && island.covers(bx, bz)) {
                        return false;
                    }
                    if (island.kind() == PlaneField.MAZE) {
                        Maze.Layout m = Maze.of(island);
                        if (m != null && m.footprint(bx, bz)) {
                            return false;
                        }
                    }
                }
            }
        }
        return true;
    }

    /** Whether an island has ground here; nothing of a course but its gates and its chest is put on one. */
    private static boolean onIsland(int x, int z) {
        for (PlaneField.Island island : PlaneField.islands(x - 2, z - 2, x + 2, z + 2)) {
            if (island.covers(x, z)) {
                return true;
            }
        }
        return false;
    }

    /** The course whose chest stands here, or null. */
    public static Course ofChest(BlockPos pos) {
        for (Course c : near(pos.getX(), pos.getZ())) {
            if (pos.equals(c.chest)) {
                return c;
            }
        }
        return null;
    }

    /** The course a gate post belongs to, or null. */
    private static Course ofGate(BlockPos pos) {
        Course best = null;
        double bestD = 20.0 * 20.0;
        for (Course c : near(pos.getX(), pos.getZ())) {
            for (int i : new int[]{c.startIndex(), c.finishIndex()}) {
                double d = c.at(i).squaredDistanceTo(pos.getX() + 0.5, c.at(i).y, pos.getZ() + 0.5);
                if (d < bestD) {
                    bestD = d;
                    best = c;
                }
            }
        }
        return best;
    }

    // ------------------------------------------------------------------------------------------------ the run

    public static String clock(long ticks) {
        long tenths = ticks / 2;
        return String.format("%d:%02d.%d", tenths / 600, tenths / 10 % 60, tenths % 10);
    }

    public static int best(Dreamer d, Course course) {
        return d.count("rapids.best." + course.id);
    }

    /** The medal a time earns on a course. */
    public static int medal(Course course, long ticks) {
        double pace = (course.finishIndex() - course.startIndex()) / (double)Math.max(1L, ticks);
        return pace >= GOLD_PACE ? GOLD : pace >= SILVER_PACE ? SILVER : BRONZE;
    }

    /** The time, in ticks, that earns the given medal on a course. */
    public static int par(Course course, int medal) {
        return (int)Math.floor((course.finishIndex() - course.startIndex()) / (medal == GOLD ? GOLD_PACE : SILVER_PACE));
    }

    /** A gate post is read: how long the course is, what earns the medals, and one's own best. */
    public static void read(ServerPlayerEntity player, BlockPos pos) {
        Course c = ofGate(pos);
        if (c == null) {
            return;
        }
        Dreamer d = DreamerState.of(player);
        int best = best(d, c);
        List<Text> post = new java.util.ArrayList<>(List.of(Text.translatable("sheet.dreamrift.rapids.title"), Text.empty(), Text.translatable("sheet.dreamrift.rapids.length", c.finishIndex() - c.startIndex()),
            Text.translatable("sheet.dreamrift.rapids.gold", clock(par(c, GOLD))), Text.translatable("sheet.dreamrift.rapids.silver", clock(par(c, SILVER)))));
        if (best > 0) {
            post.add(Text.empty());
            post.add(Text.translatable("sheet.dreamrift.rapids.best", clock(best)));
        }
        com.windykindy49.dreamrift.net.Net.sheet(player, post);
        Sonnik.learn(player, "rapids");
    }

    /** Called every tick for whoever rides a raft. */
    public static void riding(ServerPlayerEntity rider, RaftEntity raft) {
        if (!Plane.is(rider.getWorld())) {
            return;
        }
        long now = rider.getServerWorld().getTime();
        Run run = RUNS.get(rider.getUuid());
        if (run == null) {
            for (Course c : known(raft.getX(), raft.getZ())) {
                int s = c.startIndex();
                for (int i = s; i <= s + 6; i++) {
                    if (c.at(i).squaredDistanceTo(raft.getX(), c.at(i).y, raft.getZ()) < 36.0) {
                        begin(rider, c, i, now);
                        return;
                    }
                }
            }
            return;
        }
        Course c = run.course;
        int found = -1;
        double bestD = 100.0;
        for (int i = Math.max(0, run.at - 4); i <= Math.min(c.length() - 1, run.at + 30); i++) {
            double d = c.at(i).squaredDistanceTo(raft.getX(), c.at(i).y, raft.getZ());
            if (d < bestD) {
                bestD = d;
                found = i;
            }
        }
        if (found >= 0) {
            run.seen = now;
            run.at = Math.max(run.at, found);
            if (run.at >= c.finishIndex()) {
                finish(rider, run, now);
            } else if ((now - run.started) % 10 == 0) {
                rider.sendMessage(Text.translatable("message.dreamrift.rapids.clock", clock(now - run.started)), true);
            }
        }
    }

    /**
     * A stretch of the plane that was laid before there were rapids has none of their things standing. Where the chest of a course is
     * missing, what belongs to the course is put up in whatever of it is awake: the posts and the chest always, a stone only into air.
     */
    private static void mend(ServerWorld world, Course c) {
        if (c.chest == null || !Ground.lies(world, c.chest) || world.getBlockState(c.chest).isOf(ModBlocks.RAPIDS_CHEST)) {
            return;
        }
        for (Placed p : c.placed) {
            BlockPos pos = new BlockPos(p.x(), p.y(), p.z());
            if (Ground.lies(world, pos) && (p.what() != ROCK || world.getBlockState(pos).isAir())) {
                world.setBlockState(pos, p.state(), 3);
            }
        }
    }

    private static void begin(ServerPlayerEntity rider, Course c, int at, long now) {
        mend(rider.getServerWorld(), c);
        Run run = new Run();
        run.course = c;
        run.at = at;
        run.started = now;
        run.seen = now;
        run.race = ++races;
        // whoever set off on the same course a moment ago is run against
        for (Run other : RUNS.values()) {
            if (other.course == c && now - other.started <= 200 && !WON.contains(other.race)) {
                run.race = other.race;
            }
        }
        RUNS.put(rider.getUuid(), run);
        rider.getServerWorld().playSound(null, rider.getBlockPos(), ModSounds.RAPIDS_START, SoundCategory.PLAYERS, 1.0F, 1.0F);
        Sonnik.learn(rider, "rapids");
    }

    private static void finish(ServerPlayerEntity rider, Run run, long now) {
        RUNS.remove(rider.getUuid());
        Course c = run.course;
        mend(rider.getServerWorld(), c);
        boolean first = WON.add(run.race);
        if (RUNS.isEmpty()) {
            WON.clear();
        }
        int ticks = (int)Math.max(1L, now - run.started);
        Dreamer d = DreamerState.of(rider);
        int medal = medal(c, ticks), before = best(d, c);
        boolean record = before == 0 || ticks < before;
        if (record) {
            d.counters.put("rapids.best." + c.id, ticks);
        }
        if (d.count("rapids_best") == 0 || ticks < d.count("rapids_best")) {
            d.counters.put("rapids_best", ticks);
        }
        d.bump("rapids_runs", 1);
        rider.sendMessage(Text.translatable("message.dreamrift.rapids.done." + medal, clock(ticks)), true);
        ServerWorld world = rider.getServerWorld();
        world.playSound(null, rider.getBlockPos(), ModSounds.RAPIDS_FINISH, SoundCategory.PLAYERS, 1.0F, 1.0F);
        world.spawnParticles(ModParticles.DREAM_DUST, rider.getX(), rider.getY() + 1.0, rider.getZ(), 30, 0.8, 0.6, 0.8, 0.05);
        // the chest: once a night for each course, and of those who ran together only for the first
        int night = SandmanShop.night(rider.getServer());
        if (first && !(d.counters.containsKey("rapids.night." + c.id) && d.count("rapids.night." + c.id) == night)) {
            NbtCompound due = d.memory.getCompound("rapids_due");
            due.putInt(c.id, Math.max(due.getInt(c.id), medal));
            d.memory.put("rapids_due", due);
        }
    }

    /** The chest at the foot of a course is opened. Returns what it gave. */
    public static List<ItemStack> open(ServerPlayerEntity player, BlockPos pos) {
        Course c = ofChest(pos);
        Dreamer d = DreamerState.of(player);
        NbtCompound due = d.memory.getCompound("rapids_due");
        int medal = c == null ? 0 : due.getInt(c.id);
        if (medal <= 0) {
            player.sendMessage(Text.translatable("message.dreamrift.rapids.chest_empty"), true);
            return List.of();
        }
        due.remove(c.id);
        d.memory.put("rapids_due", due);
        d.counters.put("rapids.night." + c.id, SandmanShop.night(player.getServer()));
        ServerWorld world = player.getServerWorld();
        LootTable table = world.getServer().getLootManager().getLootTable(Dreamrift.id("gameplay/rapids_" + (medal == GOLD ? "gold" : medal == SILVER ? "silver" : "bronze")));
        List<ItemStack> loot = table.generateLoot(new LootContextParameterSet.Builder(world).add(LootContextParameters.ORIGIN, Vec3d.ofCenter(pos)).add(LootContextParameters.THIS_ENTITY, player)
            .luck(player.getLuck()).build(LootContextTypes.GIFT));
        for (ItemStack stack : loot) {
            ItemEntity item = new ItemEntity(world, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, stack.copy());
            item.setPickupDelay(5);
            world.spawnEntity(item);
        }
        world.playSound(null, pos, ModSounds.CACHE_OPEN, SoundCategory.BLOCKS, 1.0F, 1.1F);
        world.spawnParticles(ModParticles.DREAM_DUST, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 20, 0.3, 0.3, 0.3, 0.03);
        d.bump("rapids_chests", 1);
        return loot;
    }

    private static void tick(MinecraftServer server) {
        if (server.getTicks() % 20 != 0 || RUNS.isEmpty()) {
            return;
        }
        ServerWorld plane = Plane.world(server);
        long now = plane == null ? 0L : plane.getTime();
        for (Iterator<Map.Entry<UUID, Run>> it = RUNS.entrySet().iterator(); it.hasNext();) {
            Map.Entry<UUID, Run> e = it.next();
            ServerPlayerEntity rider = server.getPlayerManager().getPlayer(e.getKey());
            // off the raft, off the course or gone: the run is over
            if (rider == null || plane == null || now - e.getValue().seen > 100) {
                it.remove();
            }
        }
    }

    /** For checks: whether this one is on a run, and how far along. */
    public static int progress(UUID rider) {
        Run run = RUNS.get(rider);
        return run == null ? -1 : run.at;
    }

    /** For checks: forgets every run and race. */
    public static void reset() {
        RUNS.clear();
        WON.clear();
    }
}
