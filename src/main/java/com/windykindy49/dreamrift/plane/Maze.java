package com.windykindy49.dreamrift.plane;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.block.MazeBlocks;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.FirstDreamer;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.item.DreamFragmentItem;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * Another's memory: a wide island of the upper reaches with a maze on it, sewn together out of pieces of dreams that were never one's
 * own. A hall of one dream runs into a cellar of another. Some of its walls are seams: at each turn of the maze they come undone in
 * one place and are drawn tight in another, and the way one came by is no longer there. In its middle lies the knot the whole is
 * tied in, and that gives each dreamer once what the memory still holds.
 *
 * <p>The maze is laid on a lattice of nine cells by nine, each two blocks wide with a wall one block thick between. For each of its
 * four turns a different tree is grown over the same cells, so at every turn there is exactly one way between any two places: no
 * one is ever walled in, and there is always a way to the middle. A wall that stands at every turn is built of what the dream it
 * came from was built of; one that stands at some turns and not at others is a seam.
 */
public final class Maze {
    /** Cells along one side; how far apart they are laid; how far the lattice reaches from the middle of the island; how high the walls are. */
    public static final int N = 9, PITCH = 3, HALF = 14, HEIGHT = 4;
    /** How many turns the maze has, how long each lasts, and for how long before the next the seams stir. */
    public static final int PHASES = 4, PERIOD = 900, WARN = 60;
    /** The cells of the room in the middle, from and to. */
    public static final int HEART_FROM = 3, HEART_TO = 5;
    public static final Identifier LOOT = Dreamrift.id("gameplay/maze_heart");
    /** For checks: the turn every maze is held at; below zero they turn by the clock. */
    public static int forced = -1;
    /** For the tests: whether a knot gives a scrap of a rare dream, if not as chance has it. */
    public static Boolean rareScrap;

    /** A seam: the two columns it stands in, and at which turns it is undone (bit n for turn n). */
    public record Seam(int x0, int z0, int x1, int z1, int mask) {
        public boolean open(int phase) {
            return (this.mask >> phase & 1) != 0;
        }
    }

    /** What the dreams the walls are cut from were built of: the floor, the foot of a wall, the wall, what breaks its sameness, its top. */
    private static final Block[][] THEMES = {
        {Blocks.SPRUCE_PLANKS, Blocks.OAK_PLANKS, Blocks.OAK_PLANKS, Blocks.BOOKSHELF, Blocks.OAK_LOG},
        {Blocks.POLISHED_ANDESITE, Blocks.STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.CHISELED_STONE_BRICKS},
        {Blocks.SMOOTH_SANDSTONE, Blocks.CUT_SANDSTONE, Blocks.SANDSTONE, Blocks.CHISELED_SANDSTONE, Blocks.CUT_SANDSTONE},
        {Blocks.POLISHED_BLACKSTONE, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICKS, Blocks.RED_NETHER_BRICKS, Blocks.CHISELED_NETHER_BRICKS},
        {Blocks.DARK_PRISMARINE, Blocks.PRISMARINE_BRICKS, Blocks.PRISMARINE_BRICKS, Blocks.PRISMARINE, Blocks.DARK_PRISMARINE},
        {Blocks.DEEPSLATE_TILES, Blocks.DEEPSLATE_BRICKS, Blocks.DEEPSLATE_BRICKS, Blocks.CRACKED_DEEPSLATE_BRICKS, Blocks.CHISELED_DEEPSLATE},
        {Blocks.SNOW_BLOCK, Blocks.PACKED_ICE, Blocks.PACKED_ICE, Blocks.BLUE_ICE, Blocks.SNOW_BLOCK},
        {Blocks.MOSS_BLOCK, Blocks.MOSSY_COBBLESTONE, Blocks.MOSSY_STONE_BRICKS, Blocks.MOSSY_COBBLESTONE, Blocks.MOSSY_STONE_BRICKS}};

    /** One maze, worked out whole from its island. */
    public static final class Layout {
        public final PlaneField.Island island;
        /** The corner of the lattice with the least x and z. */
        public final int ox, oz;
        /** Which cells of the lattice the maze has. */
        private final boolean[] in = new boolean[N * N];
        /** For the wall between a cell and the next one to the east, or to the south: at which turns it is undone; -1 where it is no wall between two cells of the maze. */
        private final int[] east = new int[N * N], south = new int[N * N];
        /** The ways in: {cell x, cell z, step x, step z}, the step pointing out. */
        public final List<int[]> entrances = new ArrayList<>();
        public final List<Seam> seams = new ArrayList<>();
        /** Everything that stands for good, as the generator lays it. */
        public final List<Hidden.Put> puts = new ArrayList<>();
        /** Where onirite lies in the floor. */
        public final List<BlockPos> ores = new ArrayList<>();
        public int cells;

        private Layout(PlaneField.Island island) {
            this.island = island;
            this.ox = island.x() - HALF;
            this.oz = island.z() - HALF;
        }

        public boolean has(int i, int j) {
            return i >= 0 && j >= 0 && i < N && j < N && this.in[j * N + i];
        }

        public static boolean heart(int i, int j) {
            return i >= HEART_FROM && i <= HEART_TO && j >= HEART_FROM && j <= HEART_TO;
        }

        /** Whether the way from a cell to the next one in a direction is free at a turn. Only between two cells of the maze. */
        public boolean open(int i, int j, int dx, int dz, int phase) {
            int mask = dx == 1 ? this.east[j * N + i] : dx == -1 ? this.east[j * N + i - 1] : dz == 1 ? this.south[j * N + i] : this.south[(j - 1) * N + i];
            return mask >= 0 && (mask >> phase & 1) != 0;
        }

        /** Whether the maze, its walls and its floor, stands on this column. */
        public boolean footprint(int x, int z) {
            int gx = x - this.ox, gz = z - this.oz;
            if (gx < 0 || gz < 0 || gx > N * PITCH || gz > N * PITCH) {
                return false;
            }
            int i1 = gx / PITCH, i0 = gx % PITCH == 0 ? i1 - 1 : i1, j1 = gz / PITCH, j0 = gz % PITCH == 0 ? j1 - 1 : j1;
            return this.has(i0, j0) || this.has(i1, j0) || this.has(i0, j1) || this.has(i1, j1);
        }

        /** The block of the knot with the least x and z; the knot is two blocks by two, and its middle is the middle of the island. */
        public BlockPos heart() {
            return new BlockPos(this.island.x() - 1, PlaneField.level(this.island) + 1, this.island.z() - 1);
        }

        /** The middle of a cell, where one stands in it. */
        public Vec3d middle(int i, int j) {
            return new Vec3d(this.ox + i * PITCH + 2.0, PlaneField.level(this.island) + 1.0, this.oz + j * PITCH + 2.0);
        }

        public int theme(int x, int z) {
            return (int)(PlaneField.hash(this.island.seed() + 31, Math.floorDiv(x - this.ox, 6), Math.floorDiv(z - this.oz, 6)) >>> 8 & 7);
        }
    }

    private static final Map<PlaneField.Island, Optional<Layout>> KNOWN = new ConcurrentHashMap<>();
    private static volatile long KNOWN_FOR;
    /** For each maze, the turn its walkers were last warned of. */
    private static final Map<Long, Long> WARNED = new HashMap<>();
    /** For each walker, the maze they were last told they had come into. */
    private static final Map<UUID, Long> INSIDE = new HashMap<>();

    private Maze() {
    }

    /** The maze of an island, or null: the island is of another kind, or the streams leave it no room. */
    public static Layout of(PlaneField.Island island) {
        if (island == null || island.kind() != PlaneField.MAZE) {
            return null;
        }
        if (KNOWN_FOR != PlaneField.salt) {
            KNOWN.clear();
            KNOWN_FOR = PlaneField.salt;
        }
        return KNOWN.computeIfAbsent(island, k -> Optional.ofNullable(think(island))).orElse(null);
    }

    private static boolean ground(PlaneField.Island island, int x, int z) {
        return island.covers(x, z) && !PlaneField.stream(x, z);
    }

    private static double unit(long h) {
        return (h >>> 11 & 0xFFFFF) / (double)0x100000;
    }

    private static Layout think(PlaneField.Island island) {
        if (!PlaneField.alone(island, 2)) {
            return null;
        }
        Layout m = new Layout(island);
        // a cell can be had if it, and the walls round it, stand on the island's own ground
        boolean[] ok = new boolean[N * N];
        for (int j = 0; j < N; j++) {
            for (int i = 0; i < N; i++) {
                boolean whole = true;
                for (int b = 0; b <= PITCH && whole; b++) {
                    for (int a = 0; a <= PITCH && whole; a++) {
                        whole = ground(island, m.ox + i * PITCH + a, m.oz + j * PITCH + b);
                    }
                }
                ok[j * N + i] = whole;
            }
        }
        for (int j = HEART_FROM; j <= HEART_TO; j++) {
            for (int i = HEART_FROM; i <= HEART_TO; i++) {
                if (!ok[j * N + i]) {
                    return null;
                }
            }
        }
        // the maze is what can be had in one piece with the middle
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{4, 4});
        m.in[4 * N + 4] = true;
        int[][] steps = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!queue.isEmpty()) {
            int[] c = queue.poll();
            m.cells++;
            for (int[] s : steps) {
                int i = c[0] + s[0], j = c[1] + s[1];
                if (i >= 0 && j >= 0 && i < N && j < N && ok[j * N + i] && !m.in[j * N + i]) {
                    m.in[j * N + i] = true;
                    queue.add(new int[]{i, j});
                }
            }
        }
        if (m.cells < 32) {
            return null;
        }
        // where one can stand outside it and has come there from a stream: the ways in open only onto such ground
        int span = N * PITCH + 1, pad = 10, wide = span + pad * 2;
        boolean[] reached = new boolean[wide * wide];
        ArrayDeque<int[]> walk = new ArrayDeque<>();
        for (int gz = 0; gz < wide; gz++) {
            for (int gx = 0; gx < wide; gx++) {
                int x = m.ox - pad + gx, z = m.oz - pad + gz;
                if (PlaneField.stream(x, z) && !m.footprint(x, z)) {
                    reached[gz * wide + gx] = true;
                    walk.add(new int[]{gx, gz});
                }
            }
        }
        while (!walk.isEmpty()) {
            int[] c = walk.poll();
            for (int[] s : steps) {
                int gx = c[0] + s[0], gz = c[1] + s[1];
                if (gx < 0 || gz < 0 || gx >= wide || gz >= wide || reached[gz * wide + gx]) {
                    continue;
                }
                int x = m.ox - pad + gx, z = m.oz - pad + gz;
                if ((island.covers(x, z) || PlaneField.stream(x, z)) && !m.footprint(x, z)) {
                    reached[gz * wide + gx] = true;
                    walk.add(new int[]{gx, gz});
                }
            }
        }
        List<int[]> doors = new ArrayList<>();
        for (int j = 0; j < N; j++) {
            for (int i = 0; i < N; i++) {
                if (!m.in[j * N + i] || Layout.heart(i, j)) {
                    continue;
                }
                for (int[] s : steps) {
                    if (m.has(i + s[0], j + s[1])) {
                        continue;
                    }
                    // the two blocks one steps out onto, past the wall, and the two beyond them
                    boolean free = true;
                    for (int n = 0; n < 2 && free; n++) {
                        for (int out = 3; out <= 4 && free; out++) {
                            int gx = i * PITCH + 1 + (s[0] == 0 ? n : s[0] > 0 ? out : 1 - out), gz = j * PITCH + 1 + (s[1] == 0 ? n : s[1] > 0 ? out : 1 - out);
                            free = reached[(gz + pad) * wide + gx + pad];
                        }
                    }
                    if (free) {
                        doors.add(new int[]{i, j, s[0], s[1]});
                    }
                }
            }
        }
        if (doors.isEmpty()) {
            return null;
        }
        int[] first = doors.get(0);
        long least = Long.MAX_VALUE;
        for (int[] d : doors) {
            long h = PlaneField.hash(island.seed() + 41, d[0] * 4 + d[2] + 1, d[1] * 4 + d[3] + 1) >>> 1;
            if (h < least) {
                least = h;
                first = d;
            }
        }
        m.entrances.add(first);
        int[] second = null;
        int far = 5;
        for (int[] d : doors) {
            int apart = Math.abs(d[0] - first[0]) + Math.abs(d[1] - first[1]);
            if (apart > far) {
                far = apart;
                second = d;
            }
        }
        if (second != null) {
            m.entrances.add(second);
        }
        // a tree over the cells for each turn: the walls of one turn are those of the others with some of them moved
        java.util.Arrays.fill(m.east, -1);
        java.util.Arrays.fill(m.south, -1);
        List<int[]> edges = new ArrayList<>();
        for (int j = 0; j < N; j++) {
            for (int i = 0; i < N; i++) {
                if (m.has(i, j) && m.has(i + 1, j)) {
                    m.east[j * N + i] = Layout.heart(i, j) && Layout.heart(i + 1, j) ? 15 : 0;
                    edges.add(new int[]{i, j, 1, 0});
                }
                if (m.has(i, j) && m.has(i, j + 1)) {
                    m.south[j * N + i] = Layout.heart(i, j) && Layout.heart(i, j + 1) ? 15 : 0;
                    edges.add(new int[]{i, j, 0, 1});
                }
            }
        }
        for (int phase = 0; phase < PHASES; phase++) {
            int[] parent = new int[N * N];
            for (int n = 0; n < parent.length; n++) {
                parent[n] = Layout.heart(n % N, n / N) ? 4 * N + 4 : n;
            }
            double[] weight = new double[edges.size()];
            Integer[] order = new Integer[edges.size()];
            for (int n = 0; n < order.length; n++) {
                int[] e = edges.get(n);
                int id = (e[1] * N + e[0]) * 2 + e[2];
                boolean a = Layout.heart(e[0], e[1]), b = Layout.heart(e[0] + e[2], e[1] + e[3]);
                // the room in the middle has as few doors as will do: one, unless the island is so cut that it needs more
                weight[n] = unit(PlaneField.hash(island.seed() + 43, id, 0)) + 0.5 * unit(PlaneField.hash(island.seed() + 47, id, phase + 1)) + (a != b ? 10.0 : 0.0);
                order[n] = n;
            }
            java.util.Arrays.sort(order, (p, q) -> Double.compare(weight[p], weight[q]));
            for (int n : order) {
                int[] e = edges.get(n);
                boolean a = Layout.heart(e[0], e[1]), b = Layout.heart(e[0] + e[2], e[1] + e[3]);
                if (a && b) {
                    continue;
                }
                int p = find(parent, e[1] * N + e[0]), q = find(parent, (e[1] + e[3]) * N + e[0] + e[2]);
                if (p != q) {
                    parent[p] = q;
                    if (e[2] == 1) {
                        m.east[e[1] * N + e[0]] |= 1 << phase;
                    } else {
                        m.south[e[1] * N + e[0]] |= 1 << phase;
                    }
                }
            }
        }
        build(m);
        return m;
    }

    private static int find(int[] parent, int n) {
        while (parent[n] != n) {
            parent[n] = parent[parent[n]];
            n = parent[n];
        }
        return n;
    }

    private static boolean entrance(Layout m, int i, int j, int dx, int dz) {
        for (int[] e : m.entrances) {
            if (e[0] == i && e[1] == j && e[2] == dx && e[3] == dz) {
                return true;
            }
        }
        return false;
    }

    /** A block of a wall cut from one of the dreams: which dream, how high up the wall, and a number to vary it by. */
    public static BlockState wall(int theme, int y, int height, long h) {
        Block[] t = THEMES[theme & 7];
        return (y == 0 ? t[1] : y == height - 1 ? t[4] : (h >>> 8 + y * 3 & 7) < 2 ? t[3] : t[2]).getDefaultState();
    }

    /** Lays the maze out block by block. */
    private static void build(Layout m) {
        PlaneField.Island island = m.island;
        int level = PlaneField.level(m.island), top = level + 1, span = N * PITCH;
        // onirite in the floor of three cells that are not the middle
        List<int[]> spots = new ArrayList<>();
        for (int j = 0; j < N; j++) {
            for (int i = 0; i < N; i++) {
                if (m.has(i, j) && !Layout.heart(i, j) && !(Math.abs(i - 4) <= 2 && Math.abs(j - 4) <= 2)) {
                    spots.add(new int[]{i, j});
                }
            }
        }
        spots.sort((a, b) -> Long.compare(PlaneField.hash(island.seed() + 53, a[0], a[1]) >>> 1, PlaneField.hash(island.seed() + 53, b[0], b[1]) >>> 1));
        for (int n = 0; n < Math.min(3, spots.size()); n++) {
            int[] c = spots.get(n);
            long h = PlaneField.hash(island.seed() + 59, c[0], c[1]);
            m.ores.add(new BlockPos(m.ox + c[0] * PITCH + 1 + (int)(h & 1), level, m.oz + c[1] * PITCH + 1 + (int)(h >> 1 & 1)));
            // stone under it, however thin the island is here: where the lode is mined there must be no hole to fall through
            BlockPos lode = m.ores.get(m.ores.size() - 1);
            m.puts.add(new Hidden.Put(lode.getX(), level - 1, lode.getZ(), ModBlocks.DREAMSTONE.getDefaultState()));
        }
        for (int gz = 0; gz <= span; gz++) {
            for (int gx = 0; gx <= span; gx++) {
                int x = m.ox + gx, z = m.oz + gz;
                if (!m.footprint(x, z)) {
                    continue;
                }
                Block[] theme = THEMES[m.theme(x, z)];
                boolean onX = gx % PITCH == 0, onZ = gz % PITCH == 0;
                int i = gx / PITCH, j = gz / PITCH;
                boolean room = gx > HEART_FROM * PITCH && gx < (HEART_TO + 1) * PITCH && gz > HEART_FROM * PITCH && gz < (HEART_TO + 1) * PITCH;
                // the floor: of the dream this piece was cut from; in the middle, pale and still, with light under the knot
                BlockState floor = theme[0].getDefaultState();
                if (room) {
                    int fx = Math.min(Math.abs(x - island.x()), Math.abs(x - island.x() + 1)), fz = Math.min(Math.abs(z - island.z()), Math.abs(z - island.z() + 1));
                    floor = Math.max(fx, fz) <= 1 ? ModBlocks.MOON_GLASS.getDefaultState() : Math.max(fx, fz) == 3 ? Blocks.SMOOTH_QUARTZ.getDefaultState() : Blocks.WHITE_WOOL.getDefaultState();
                }
                if (m.ores.contains(new BlockPos(x, level, z))) {
                    floor = ModBlocks.ONIRITE_ORE.getDefaultState();
                }
                m.puts.add(new Hidden.Put(x, level, z, floor));
                if (room) {
                    continue;
                }
                if (!onX && !onZ) {
                    continue;
                }
                if (onX && onZ) {
                    // a post where walls meet: of the stoutest stuff of the dream it stands in, and on one in three a light
                    boolean lit = (PlaneField.hash(island.seed() + 61, gx, gz) >>> 4) % 3 == 0;
                    for (int y = 0; y < HEIGHT; y++) {
                        m.puts.add(new Hidden.Put(x, top + y, z, y == HEIGHT - 1 && lit ? ModBlocks.MOON_GLASS.getDefaultState() : theme[4].getDefaultState()));
                    }
                    continue;
                }
                // a stretch of wall between two cells, or between a cell and the outside
                int ai = onX ? i - 1 : i, aj = onX ? j : j - 1;
                boolean a = m.has(ai, aj), b = m.has(i, j);
                int mask;
                if (a && b) {
                    mask = onX ? m.east[aj * N + ai] : m.south[aj * N + ai];
                } else {
                    boolean door = a ? entrance(m, ai, aj, onX ? 1 : 0, onX ? 0 : 1) : entrance(m, i, j, onX ? -1 : 0, onX ? 0 : -1);
                    mask = door ? 15 : 0;
                }
                if (mask == 15) {
                    continue;
                }
                if (mask != 0) {
                    // a seam: its two columns are found together, from the first of them
                    if ((onX ? gz : gx) % PITCH == 1) {
                        m.seams.add(new Seam(x, z, onX ? x : x + 1, onX ? z + 1 : z, mask));
                    }
                    continue;
                }
                long h = PlaneField.hash(island.seed() + 67, x, z);
                boolean window = !(a && b) && (h >>> 3) % 7 == 0;
                for (int y = 0; y < HEIGHT; y++) {
                    m.puts.add(new Hidden.Put(x, top + y, z, y == 1 && window ? ModBlocks.MOON_GLASS.getDefaultState() : wall(m.theme(x, z), y, HEIGHT, h)));
                }
            }
        }
        // a light on each post of a way in, so that it is seen from the stream
        for (int[] e : m.entrances) {
            for (int n = 0; n < 2; n++) {
                int gx = e[2] != 0 ? (e[0] + (e[2] > 0 ? 1 : 0)) * PITCH : (e[0] + n) * PITCH, gz = e[3] != 0 ? (e[1] + (e[3] > 0 ? 1 : 0)) * PITCH : (e[1] + n) * PITCH;
                m.puts.add(new Hidden.Put(m.ox + gx, top + HEIGHT, m.oz + gz, ModBlocks.MOON_GLASS.getDefaultState()));
            }
        }
        // the knot in the middle: four blocks, each a quarter of it
        BlockPos heart = m.heart();
        Direction[] turn = {Direction.NORTH, Direction.EAST, Direction.WEST, Direction.SOUTH};
        for (int n = 0; n < 4; n++) {
            m.puts.add(new Hidden.Put(heart.getX() + (n & 1), top, heart.getZ() + (n >> 1), ModBlocks.MEMORY_HEART.getDefaultState().with(MazeBlocks.FACING, turn[n])));
        }
    }

    // ------------------------------------------------------------------------------------------------ its life

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(Maze::tick);
        // another's memory cannot be taken apart; the onirite in its floor can be mined
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, be) -> {
            if (!Plane.is(world) || player.isCreative() || state.isOf(ModBlocks.ONIRITE_ORE) || pos.getY() < PlaneField.level(pos.getX(), pos.getZ())) {
                return true;
            }
            Layout m = at(pos.getX(), pos.getZ());
            // where the plane was laid before there were mazes, the island is still what it was and can be broken as before
            if (m == null || !(world instanceof ServerWorld plane) || !laid(plane, m)) {
                return true;
            }
            if (player instanceof ServerPlayerEntity sp) {
                sp.sendMessage(Text.translatable("message.dreamrift.maze.firm").formatted(Formatting.GRAY), true);
            }
            return false;
        });
    }

    /** The maze that stands on a column, or null. */
    public static Layout at(int x, int z) {
        for (PlaneField.Island island : PlaneField.islands(x - 1, z - 1, x + 1, z + 1)) {
            Layout m = of(island);
            if (m != null && m.footprint(x, z)) {
                return m;
            }
        }
        return null;
    }

    /**
     * Where a thing that is to hang over (x, z) can hang instead, if a maze stands there: the nearest place in one of its passages. A
     * rift over a sleeper who lies under a maze opens in a passage, not on top of a wall. Null where no maze stands.
     */
    public static BlockPos passage(ServerWorld plane, int x, int z) {
        Layout m = at(x, z);
        if (m == null) {
            return null;
        }
        BlockPos heart = m.heart();
        plane.getChunk(heart);
        if (!laid(plane, m)) {
            return null;
        }
        BlockPos best = null;
        long least = Long.MAX_VALUE;
        for (int j = 0; j < N; j++) {
            for (int i = 0; i < N; i++) {
                // the knot itself stands in the cell in the very middle
                if (!m.has(i, j) || i == 4 && j == 4) {
                    continue;
                }
                int bx = m.ox + i * PITCH + 1, bz = m.oz + j * PITCH + 1;
                long far = (long)(bx - x) * (bx - x) + (long)(bz - z) * (bz - z);
                if (far < least) {
                    least = far;
                    best = new BlockPos(bx, PlaneField.level(bx, bz) + 1, bz);
                }
            }
        }
        return best;
    }

    /** Which turn a maze is at. Each maze turns to its own count. */
    public static int phase(PlaneField.Island island, long time) {
        return forced >= 0 ? forced : (int)Math.floorMod(time / PERIOD + (island.seed() >>> 8 & 3), (long)PHASES);
    }

    private static long key(PlaneField.Island island) {
        return BlockPos.asLong(island.x(), 0, island.z());
    }

    /** Whether the maze was really laid here: in a part of the plane that was laid before there were mazes, the island is still what it was. */
    public static boolean laid(ServerWorld plane, Layout m) {
        BlockPos heart = m.heart();
        return plane.isChunkLoaded(heart.getX() >> 4, heart.getZ() >> 4) && plane.getBlockState(heart).isOf(ModBlocks.MEMORY_HEART);
    }

    private static void tick(MinecraftServer server) {
        ServerWorld plane = Plane.world(server);
        if (plane == null || server.getTicks() % 10 != 0 || plane.getPlayers().isEmpty()) {
            return;
        }
        long time = plane.getTime();
        Set<Layout> near = new LinkedHashSet<>();
        for (ServerPlayerEntity player : plane.getPlayers()) {
            int x = player.getBlockX(), z = player.getBlockZ();
            Layout inside = null;
            for (PlaneField.Island island : PlaneField.islands(x - 28, z - 28, x + 28, z + 28)) {
                Layout m = of(island);
                if (m != null && laid(plane, m)) {
                    near.add(m);
                    if (m.footprint(x, z) && player.getY() >= PlaneField.level(m.island)) {
                        inside = m;
                    }
                }
            }
            if (inside == null) {
                INSIDE.remove(player.getUuid());
            } else if (SleepManager.isDreaming(player)) {
                Long was = INSIDE.put(player.getUuid(), key(inside.island));
                if (was == null || was != key(inside.island)) {
                    player.sendMessage(Text.translatable("message.dreamrift.maze.enter").formatted(Formatting.LIGHT_PURPLE), true);
                    player.playSound(ModSounds.MAZE_ENTER, SoundCategory.AMBIENT, 0.9F, 1.0F);
                    Sonnik.learn(player, "alien_memory");
                } else if (server.getTicks() % 160 == 0 && player.getRandom().nextInt(3) == 0) {
                    // the memory mutters: voices of those it was, somewhere behind a wall
                    double a = player.getRandom().nextDouble() * Math.PI * 2.0;
                    player.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket(Registries.SOUND_EVENT.getEntry(ModSounds.MAZE_WHISPER), SoundCategory.AMBIENT,
                        player.getX() + Math.cos(a) * 5.0, player.getY() + 1.0, player.getZ() + Math.sin(a) * 5.0, 0.7F, 0.85F + player.getRandom().nextFloat() * 0.3F, player.getRandom().nextLong()));
                }
            }
        }
        for (Layout m : near) {
            int now = phase(m.island, time), soon = phase(m.island, time + WARN);
            if (soon != now && forced < 0) {
                Long warned = WARNED.put(key(m.island), time / PERIOD);
                if (warned == null || warned != time / PERIOD) {
                    stir(plane, m, now, soon);
                }
            }
            settle(plane, m, now);
        }
        if (server.getTicks() % 1200 == 0) {
            WARNED.entrySet().removeIf(e -> e.getValue() < time / PERIOD - 2);
        }
    }

    /** The seams that are about to change let it be seen and heard. */
    private static void stir(ServerWorld plane, Layout m, int now, int soon) {
        for (Seam seam : m.seams) {
            if (seam.open(now) != seam.open(soon)) {
                plane.spawnParticles(ModParticles.DREAM_DUST, (seam.x0() + seam.x1()) * 0.5 + 0.5, PlaneField.level(m.island) + 2.5, (seam.z0() + seam.z1()) * 0.5 + 0.5, 14, 0.5, 1.2, 0.5, 0.01);
            }
        }
        plane.playSound(null, m.island.x(), PlaneField.level(m.island) + 2.0, m.island.z(), ModSounds.MAZE_STIR, SoundCategory.BLOCKS, 2.5F, 1.0F);
    }

    /**
     * Brings the seams of a maze to what they are at a turn: undone where the turn has a way, drawn tight where it has none. A seam
     * someone stands in waits for them to step out. Returns how many seams changed.
     */
    public static int settle(ServerWorld plane, Layout m, int phase) {
        int changed = 0, top = PlaneField.level(m.island) + 1;
        for (Seam seam : m.seams) {
            boolean open = seam.open(phase);
            BlockPos first = new BlockPos(seam.x0(), top, seam.z0());
            if (!plane.isChunkLoaded(seam.x0() >> 4, seam.z0() >> 4) || !plane.isChunkLoaded(seam.x1() >> 4, seam.z1() >> 4)) {
                continue;
            }
            BlockState state = plane.getBlockState(first);
            if (!state.isOf(ModBlocks.MEMORY_SEAM) || state.get(MazeBlocks.OPEN) == open) {
                continue;
            }
            Box box = new Box(seam.x0(), top, seam.z0(), seam.x1() + 1.0, top + HEIGHT, seam.z1() + 1.0);
            if (!open && !plane.getEntitiesByClass(LivingEntity.class, box, e -> e.isAlive() && !e.isSpectator()).isEmpty()) {
                continue;
            }
            for (int y = 0; y < HEIGHT; y++) {
                for (int n = 0; n < 2; n++) {
                    BlockPos pos = new BlockPos(n == 0 ? seam.x0() : seam.x1(), top + y, n == 0 ? seam.z0() : seam.z1());
                    if (plane.getBlockState(pos).isOf(ModBlocks.MEMORY_SEAM)) {
                        plane.setBlockState(pos, ModBlocks.MEMORY_SEAM.getDefaultState().with(MazeBlocks.OPEN, open), 3);
                    }
                }
            }
            plane.spawnParticles(ModParticles.DREAM_DUST, box.getCenter().x, box.getCenter().y, box.getCenter().z, 18, 0.5, 1.4, 0.5, 0.02);
            changed++;
        }
        if (changed > 0) {
            plane.playSound(null, m.island.x(), PlaneField.level(m.island) + 2.0, m.island.z(), ModSounds.MAZE_SHIFT, SoundCategory.BLOCKS, 2.5F, 1.0F);
        }
        return changed;
    }

    /** The knot in the middle is touched: it gives each dreamer once what this memory still holds. */
    public static boolean heart(ServerPlayerEntity player, BlockPos pos) {
        if (!(player.getWorld() instanceof ServerWorld plane) || !SleepManager.isDreaming(player)) {
            return false;
        }
        Layout m = at(pos.getX(), pos.getZ());
        if (m == null) {
            return false;
        }
        Dreamer d = DreamerState.of(player);
        Sonnik.learn(player, "alien_memory");
        if (!d.known.add("maze." + m.island.x() + "_" + m.island.z())) {
            player.sendMessage(Text.translatable("message.dreamrift.maze.again").formatted(Formatting.GRAY), true);
            return false;
        }
        d.bump("mazes_solved", 1);
        Vec3d at = new Vec3d(m.island.x(), PlaneField.level(m.island) + 2.6, m.island.z());
        plane.playSound(null, at.x, at.y, at.z, ModSounds.MAZE_HEART, SoundCategory.BLOCKS, 1.2F, 1.0F);
        plane.spawnParticles(ModParticles.DREAM_DUST, at.x, at.y, at.z, 80, 0.6, 0.6, 0.6, 0.08);
        List<ItemStack> gifts = new ArrayList<>();
        LootTable table = plane.getServer().getLootManager().getLootTable(LOOT);
        gifts.addAll(table.generateLoot(new LootContextParameterSet.Builder(plane).add(LootContextParameters.ORIGIN, at).add(LootContextParameters.THIS_ENTITY, player)
            .luck(player.getLuck()).build(LootContextTypes.GIFT)));
        // a scrap of a rare dream, two times in five: this is where they are kept
        List<EntityType<?>> rare = new ArrayList<>();
        for (RegistryEntry<EntityType<?>> e : Registries.ENTITY_TYPE.iterateEntries(Riddles.RARE)) {
            rare.add(e.value());
        }
        if (!rare.isEmpty() && (rareScrap != null ? rareScrap : player.getRandom().nextInt(5) < 2)) {
            gifts.add(DreamFragmentItem.of(rare.get(player.getRandom().nextInt(rare.size()))));
        }
        for (ItemStack stack : gifts) {
            ItemEntity item = new ItemEntity(plane, at.x, at.y, at.z, stack, (player.getRandom().nextDouble() - 0.5) * 0.12, 0.2, (player.getRandom().nextDouble() - 0.5) * 0.12);
            item.setPickupDelay(10);
            plane.spawnEntity(item);
        }
        player.sendMessage(Text.translatable("message.dreamrift.maze.heart").formatted(Formatting.GOLD), true);
        // and a page of the story of the First Dreamer, of those that lie in such places
        FirstDreamer.find(player, FirstDreamer.MAZES);
        return true;
    }

    public static void forget(UUID player) {
        INSIDE.remove(player);
    }
}
