package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.guard.Dreamt;
import com.windykindy49.dreamrift.waking.HomeShot;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.SculkShriekerBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.AbstractDecorationEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.LeashKnotEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.EmptyBlockView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.PalettedContainer;
import net.minecraft.world.chunk.ReadableContainer;
import net.minecraft.world.chunk.WorldChunk;

/**
 * The land about somebody who sleeps, as the one who watches over them dreams it. It is taken from the waking world by reading and nothing else, and then cut: round, thin
 * towards its rim, hanging down in the middle like a root, with everything that was built there standing on it. Under a mountain it is a hollow stone with the room inside; at the
 * bottom of the sea it is a drop. Reading is done a little at a time by the server; the cutting is nobody's time but a helper's.
 */
public final class Island {
    /** How far it reaches about the one who sleeps, in blocks. */
    public static int REACH = 28;
    /** The box it is cut from: so many blocks to each side, so many down and up. */
    static final int WIDE = 30, N = WIDE * 2 + 1, DOWN = 56, UP = 96, HIGH = DOWN + UP;
    static final int CELLS = N * N * HIGH;
    /** So many chunks about its middle are kept there while it is watched on: far enough that whoever is on it goes about. */
    static final int KEPT = 4;
    /** So many billionths of a second a tick may go into looking the waking world over. */
    private static final long MOMENT = 1500000L;
    static final ChunkTicketType<UUID> LOOKED_AT = ChunkTicketType.create("dreamrift_quiet_looked_at", Comparator.comparing(UUID::toString));
    static final ChunkTicketType<UUID> LAID = ChunkTicketType.create("dreamrift_quiet_laid", Comparator.comparing(UUID::toString));

    /** One chunk of the waking world, as it stood. */
    private static final class Read {
        final ChunkPos at;
        final int bottom;
        final PalettedContainer<BlockState>[] blocks;
        final ReadableContainer<RegistryEntry<Biome>>[] airs;
        final Map<BlockPos, NbtCompound> things = new HashMap<>();
        /** The three uppermost blocks of every column, down from the sky. */
        final BlockState[] crust = new BlockState[768];
        /** Which columns, four by four, are on land the one who watches has no business on. */
        final boolean[] barred = new boolean[16];

        @SuppressWarnings("unchecked")
        Read(WorldChunk chunk, int low, int high) {
            this.at = chunk.getPos();
            this.bottom = low;
            this.blocks = new PalettedContainer[high - low + 1];
            this.airs = new ReadableContainer[high - low + 1];
        }
    }

    final UUID id = UUID.randomUUID();
    final RegistryKey<World> from;
    /** Where the one who sleeps lies: there, and here. */
    final BlockPos home, here;
    final int place;
    private final int dx, dy, dz;
    private final ArrayDeque<ChunkPos> todo = new ArrayDeque<>();
    private final Map<Long, Read> read = new HashMap<>();
    private final Predicate<BlockPos> barred, open;
    private final Map<BlockPos, BlockState> put = new HashMap<>();
    private final List<NbtCompound> hung = new ArrayList<>();
    private int waited;
    private boolean looking, laid;
    /** Whether it lies deep in the rock: then it is a hollow stone, and there is no sky in it. */
    volatile boolean under;

    // ---- what comes of it, and is never changed again
    private char[] cell;
    private List<BlockState> kinds;
    private Map<BlockPos, NbtCompound> things;
    /** What each spot is to somebody on foot, to begin with. */
    byte[] ground;
    private int least = HIGH, most;

    /**
     * @param barred whether a spot of the waking world is on land that the one who watches may not touch: the island ends there
     * @param open   whether they may look into what is kept there
     */
    Island(ServerWorld from, BlockPos home, int place, Predicate<BlockPos> barred, Predicate<BlockPos> open) {
        this.from = from.getRegistryKey();
        this.home = home.toImmutable();
        this.place = place;
        this.dx = place * QuietWorld.APART - (home.getX() & ~15);
        this.dy = QuietWorld.LEVEL - (home.getY() & ~15);
        this.dz = -(home.getZ() & ~15);
        this.here = home.add(this.dx, this.dy, this.dz);
        this.barred = barred;
        this.open = open;
        ChunkPos middle = new ChunkPos(home);
        List<ChunkPos> order = new ArrayList<>();
        for (int z = home.getZ() - WIDE >> 4; z <= home.getZ() + WIDE >> 4; z++) {
            for (int x = home.getX() - WIDE >> 4; x <= home.getX() + WIDE >> 4; x++) {
                order.add(new ChunkPos(x, z));
            }
        }
        order.sort(Comparator.comparingInt(c -> (c.x - middle.x) * (c.x - middle.x) + (c.z - middle.z) * (c.z - middle.z)));
        this.todo.addAll(order);
    }

    // ------------------------------------------------------------------------------------------------ there and here

    /** Where something of the waking world is on the island. */
    BlockPos dreamt(BlockPos home) {
        return home.add(this.dx, this.dy, this.dz);
    }

    /** And where something of the island is in the waking world. */
    BlockPos waking(BlockPos here) {
        return here.add(-this.dx, -this.dy, -this.dz);
    }

    Vec3d dreamt(Vec3d home) {
        return home.add(this.dx, this.dy, this.dz);
    }

    /** The number of a spot of the island among all of the box, or -1 if it is outside of it. */
    int index(int x, int y, int z) {
        int i = x - this.here.getX() + WIDE, j = y - this.here.getY() + DOWN, k = z - this.here.getZ() + WIDE;
        return i < 0 || j < 0 || k < 0 || i >= N || j >= HIGH || k >= N ? -1 : (j * N + k) * N + i;
    }

    int index(BlockPos p) {
        return this.index(p.getX(), p.getY(), p.getZ());
    }

    BlockPos at(int index) {
        return new BlockPos(index % N - WIDE + this.here.getX(), index / (N * N) - DOWN + this.here.getY(), index / N % N - WIDE + this.here.getZ());
    }

    /** Whether this spot is within the shape of it: there water stays. */
    boolean holds(BlockPos p) {
        int k = this.index(p);
        if (k < 0 || this.shape == null) {
            return false;
        }
        int j = k / (N * N), c = k % (N * N);
        return this.shape[c] && j >= this.low[c];
    }

    // ------------------------------------------------------------------------------------------------ looking the waking world over

    /** Before it is cut: something else stands at this spot of the waking world here. */
    void put(BlockPos home, BlockState state) {
        this.put.put(home.toImmutable(), state);
    }

    /** Looks at some more of it; true when all has been seen that is to be seen. */
    boolean look(ServerWorld world) {
        long began = System.nanoTime();
        ChunkPos middle = new ChunkPos(this.home);
        if (!this.looking) {
            this.looking = true;
            world.getChunkManager().addTicket(LOOKED_AT, middle, 3, this.id);
        }
        int seen = 0;
        for (int n = this.todo.size(); n > 0 && (seen < 1 || System.nanoTime() - began < MOMENT); n--) {
            ChunkPos at = this.todo.poll();
            WorldChunk chunk = world.getChunkManager().getWorldChunk(at.x, at.z);
            if (chunk == null) {
                this.todo.add(at);
                continue;
            }
            this.read.put(at.toLong(), this.take(chunk));
            seen++;
        }
        // a chunk that will not come is left out: there is nothing there in the dream
        if (this.todo.isEmpty() || ++this.waited > 300) {
            this.todo.clear();
            for (Entity e : world.getOtherEntities(null, new Box(this.home).expand(REACH, 24.0, REACH), e -> (e instanceof AbstractDecorationEntity && !(e instanceof LeashKnotEntity) || e instanceof ArmorStandEntity || e instanceof Dreamt && !e.hasPassengers()) && e.isAlive()
                && !this.barred.test(e.getBlockPos()))) {
                NbtCompound n = new NbtCompound();
                if (e.saveSelfNbt(n)) {
                    this.hung.add(n);
                }
            }
            this.stop(world);
            return true;
        }
        return false;
    }

    void stop(ServerWorld world) {
        if (this.looking && world != null) {
            this.looking = false;
            world.getChunkManager().removeTicket(LOOKED_AT, new ChunkPos(this.home), 3, this.id);
        }
    }

    private Read take(WorldChunk chunk) {
        int low = Math.max(chunk.getBottomSectionCoord(), this.home.getY() - DOWN >> 4), high = Math.min(chunk.getTopSectionCoord() - 1, this.home.getY() + UP - 1 >> 4);
        Read r = new Read(chunk, low, Math.max(low, high));
        for (int s = low; s <= high; s++) {
            ChunkSection section = chunk.getSection(s - chunk.getBottomSectionCoord());
            r.blocks[s - low] = section.isEmpty() ? null : HomeShot.own(section.getBlockStateContainer());
            r.airs[s - low] = section.getBiomeContainer();
        }
        Heightmap tops = chunk.getHeightmap(Heightmap.Type.WORLD_SURFACE);
        BlockPos.Mutable p = new BlockPos.Mutable();
        for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) {
                int y = tops.get(x, z);
                for (int n = 0; n < 3; n++) {
                    r.crust[(z * 16 + x) * 3 + n] = chunk.getBlockState(p.set(chunk.getPos().getStartX() + x, y - 1 - n, chunk.getPos().getStartZ() + z));
                }
            }
        }
        for (int q = 0; q < 16; q++) {
            r.barred[q] = this.barred.test(p.set(chunk.getPos().getStartX() + (q & 3) * 4 + 2, this.home.getY(), chunk.getPos().getStartZ() + (q >> 2) * 4 + 2).toImmutable());
        }
        for (Map.Entry<BlockPos, BlockEntity> e : chunk.getBlockEntities().entrySet()) {
            NbtCompound thing = this.index(this.dreamt(e.getKey())) < 0 ? null : this.thing(e.getValue());
            if (thing != null) {
                r.things.put(e.getKey().toImmutable(), thing);
            }
        }
        return r;
    }

    /** What a block keeps, as far as a dream may know it. */
    private NbtCompound thing(BlockEntity be) {
        if (be.isRemoved()) {
            return null;
        }
        if (be instanceof Dreamt guard) {
            // whoever stands guard by the house stands here with all it has: it is a picture of that, and nothing of it leads anywhere
            NbtCompound has = be.createNbtWithIdentifyingData();
            guard.dreamt(has);
            return has;
        }
        NbtCompound bare = new NbtCompound();
        bare.putString("id", "DUMMY");
        // what the blocks of other mods keep may be the way to something they share all over the world: such a block stands here empty
        var id = Registries.BLOCK_ENTITY_TYPE.getId(be.getType());
        if (id == null || !id.getNamespace().equals("minecraft")) {
            return bare;
        }
        NbtCompound n;
        try {
            n = be.createNbtWithIdentifyingData();
        } catch (RuntimeException e) {
            return bare;
        }
        if (n.contains("LootTable") || !this.open.test(be.getPos())) {
            for (String key : new String[]{"Items", "Book", "RecordItem", "item"}) {
                n.remove(key);
            }
        }
        for (String key : new String[]{"LootTable", "LootTableSeed", "Lock"}) {
            n.remove(key);
        }
        switch (id.getPath()) {
            case "command_block" -> {
                n.putString("Command", "");
                n.putBoolean("auto", false);
                n.putBoolean("powered", false);
            }
            case "mob_spawner" -> {
                n.putShort("Delay", Short.MAX_VALUE);
                n.putShort("RequiredPlayerRange", (short)0);
            }
            default -> {
            }
        }
        return n;
    }

    // ------------------------------------------------------------------------------------------------ cutting it

    private boolean[] shape;
    private int[] low;

    /** What the land itself is made of, and not what somebody has put there. */
    static boolean natural(BlockState s) {
        return s.isIn(BlockTags.OVERWORLD_CARVER_REPLACEABLES) && s.getFluidState().isEmpty() || s.isIn(BlockTags.BASE_STONE_NETHER) || s.isIn(BlockTags.ICE) || s.isOf(Blocks.BEDROCK) || s.isOf(Blocks.CLAY) || s.isOf(Blocks.END_STONE)
            || s.isOf(Blocks.SMOOTH_BASALT) || s.isOf(Blocks.AMETHYST_BLOCK) || s.isOf(Blocks.DRIPSTONE_BLOCK) || s.isOf(Blocks.MAGMA_BLOCK) || s.isOf(Blocks.OBSIDIAN) || HomeShot.ore(s);
    }

    private static double grain(long seed, int x, int z) {
        long h = seed ^ x * 0x9E3779B97F4A7C15L ^ z * 0xC2B2AE3D27D4EB4FL;
        h = (h ^ h >>> 30) * 0xBF58476D1CE4E5B9L;
        h = (h ^ h >>> 27) * 0x94D049BB133111EBL;
        return ((h ^ h >>> 31) >>> 11) * 0x1.0p-53 * 2.0 - 1.0;
    }

    /** Soft hills between -1 and 1, the same for the same place. */
    static double hills(long seed, double x, double z) {
        int ix = MathHelper.floor(x), iz = MathHelper.floor(z);
        double u = x - ix, v = z - iz;
        u = u * u * (3.0 - 2.0 * u);
        v = v * v * (3.0 - 2.0 * v);
        return MathHelper.lerp(v, MathHelper.lerp(u, grain(seed, ix, iz), grain(seed, ix + 1, iz)), MathHelper.lerp(u, grain(seed, ix, iz + 1), grain(seed, ix + 1, iz + 1)));
    }

    /** All of it, once everything has been seen. On a helper's time. */
    void cut() {
        long seed = this.home.asLong() * 31L + 7L;
        this.kinds = new ArrayList<>();
        Map<BlockState, Character> known = new IdentityHashMap<>();
        BlockState air = Blocks.AIR.getDefaultState();
        this.kinds.add(air);
        known.put(air, (char)0);
        char[] raw = new char[CELLS];
        // ---- as it was
        for (Read r : this.read.values()) {
            for (int s = 0; s < r.blocks.length; s++) {
                PalettedContainer<BlockState> was = r.blocks[s];
                if (was == null) {
                    continue;
                }
                for (int y = 0; y < 16; y++) {
                    int j = (r.bottom + s << 4) + y - this.home.getY() + DOWN;
                    if (j < 0 || j >= HIGH) {
                        continue;
                    }
                    for (int z = 0; z < 16; z++) {
                        int k = r.at.getStartZ() + z - this.home.getZ() + WIDE;
                        if (k < 0 || k >= N) {
                            continue;
                        }
                        for (int x = 0; x < 16; x++) {
                            int i = r.at.getStartX() + x - this.home.getX() + WIDE;
                            if (i >= 0 && i < N) {
                                raw[(j * N + k) * N + i] = this.kind(known, was.get(x, y, z));
                            }
                        }
                    }
                }
            }
        }
        for (Map.Entry<BlockPos, BlockState> e : this.put.entrySet()) {
            int at = this.index(this.dreamt(e.getKey()));
            if (at >= 0) {
                raw[at] = this.kind(known, e.getValue());
            }
        }
        char stone = this.kind(known, Blocks.STONE.getDefaultState()), slate = this.kind(known, Blocks.DEEPSLATE.getDefaultState()), nether = this.kind(known, Blocks.NETHERRACK.getDefaultState());
        for (Read r : this.read.values()) {
            for (BlockState s : r.crust) {
                this.kind(known, s);
            }
        }
        int many = this.kinds.size();
        boolean[] rock = new boolean[many], wet = new boolean[many], see = new boolean[many], ores = new boolean[many];
        for (int n = 0; n < many; n++) {
            BlockState s = this.kinds.get(n);
            rock[n] = natural(s);
            wet[n] = !s.getFluidState().isEmpty();
            see[n] = !s.isOpaqueFullCube(EmptyBlockView.INSTANCE, BlockPos.ORIGIN);
            ores[n] = HomeShot.ore(s);
        }
        // ---- how it lies: over the bed there is rock, or there is not
        int middle = WIDE * N + WIDE, roof = -1, top = -1;
        for (int j = DOWN + 2; j < HIGH; j++) {
            if (rock[raw[j * N * N + middle]]) {
                roof = roof < 0 ? j - DOWN : roof;
                top = j - DOWN;
            }
        }
        boolean under = this.under = top >= 26;
        this.shape = new boolean[N * N];
        this.low = new int[N * N];
        int[] cut = new int[N * N], bed = new int[N * N];
        double[] rim = new double[N * N];
        double reach = Math.min(REACH, WIDE - 1) - 1.5;
        for (int k = 0; k < N; k++) {
            for (int i = 0; i < N; i++) {
                int c = k * N + i;
                double x = i - WIDE, z = k - WIDE, r = Math.sqrt(x * x + z * z);
                double edge = r + 3.0 * hills(seed, x * 0.11 + 5.3, z * 0.11 - 2.7) + 1.3 * hills(seed + 1L, x * 0.33, z * 0.33);
                rim[c] = MathHelper.clamp(edge / reach, 0.0, 1.0);
                this.shape[c] = edge <= reach && !this.barredAt(i, k);
                double u = rim[c], rough = 1.6 * hills(seed + 2L, x * 0.21, z * 0.21);
                cut[c] = DOWN + (int)Math.round(under ? 3.0 + (Math.min(roof, 22) + 6.0) * Math.sqrt(Math.max(0.0, 1.0 - u * u)) + rough : 40.0 - 22.0 * u * u * u + 2.0 * rough);
                bed[c] = -1;
                for (int j = DOWN; j >= 0; j--) {
                    if (rock[raw[j * N * N + c]]) {
                        bed[c] = j;
                        break;
                    }
                }
            }
        }
        // the underside follows the lie of the land, but softly: one side of a cliff is not to hang apart from the other
        double[] lie = new double[N * N];
        for (int k = 0; k < N; k++) {
            for (int i = 0; i < N; i++) {
                int least = Integer.MAX_VALUE;
                for (int b = Math.max(0, k - 2); b <= Math.min(N - 1, k + 2); b++) {
                    for (int a = Math.max(0, i - 2); a <= Math.min(N - 1, i + 2); a++) {
                        int l = bed[b * N + a];
                        least = l >= 0 && l < least ? l : least;
                    }
                }
                lie[k * N + i] = least == Integer.MAX_VALUE ? -1.0 : least;
            }
        }
        for (int k = 0; k < N; k++) {
            for (int i = 0; i < N; i++) {
                int c = k * N + i, n = 0;
                double sum = 0.0;
                for (int b = Math.max(0, k - 2); b <= Math.min(N - 1, k + 2); b++) {
                    for (int a = Math.max(0, i - 2); a <= Math.min(N - 1, i + 2); a++) {
                        double l = lie[b * N + a];
                        if (l >= 0.0) {
                            sum += l;
                            n++;
                        }
                    }
                }
                double x = i - WIDE, z = k - WIDE, u = rim[c];
                double deep = 3.0 + 12.0 * Math.pow(Math.max(0.0, 1.0 - u * u), 0.9) + 2.2 * hills(seed + 3L, x * 0.17, z * 0.17) + 4.5 * Math.max(0.0, hills(seed + 4L, x * 0.41, z * 0.41) - 0.25);
                // (where there is no land at all, a house stands on nothing, and so it does here; of a sea without a bottom only the top is there)
                this.low[c] = n == 0 ? DOWN - 14 : Math.max(0, (int)Math.round(sum / n - deep));
            }
        }
        // ---- what stays of it
        this.cell = new char[CELLS];
        for (int k = 0; k < N; k++) {
            for (int i = 0; i < N; i++) {
                int c = k * N + i;
                if (!this.shape[c]) {
                    continue;
                }
                boolean land = bed[c] >= 0 || lie[c] >= 0.0, over = false;
                for (int j = cut[c] + 1; j < HIGH && !over; j++) {
                    int s = raw[j * N * N + c];
                    over = rock[s] || wet[s];
                }
                int highest = over ? cut[c] : HIGH - 1, crust = -1;
                for (int j = 0; j <= highest; j++) {
                    int at = j * N * N + c, s = raw[at];
                    if (s == 0 || j < this.low[c] && (land || rock[s] || wet[s])) {
                        continue;
                    }
                    if (ores[s] && !this.shows(raw, see, i, j, k)) {
                        // a dream does not know what lies in the rock
                        String name = Registries.BLOCK.getId(this.kinds.get(s).getBlock()).getPath();
                        s = name.contains("nether") || this.kinds.get(s).isOf(Blocks.ANCIENT_DEBRIS) ? nether : name.contains("deepslate") ? slate : stone;
                    }
                    this.cell[at] = (char)s;
                    crust = j;
                }
                // the head of a mountain is cut off, and what grew on top of it lies on what is left
                if (over && crust == highest && rock[this.cell[crust * N * N + c]]) {
                    Read r = this.read.get(ChunkPos.toLong(this.home.getX() - WIDE + i >> 4, this.home.getZ() - WIDE + k >> 4));
                    int q = r == null ? -1 : ((this.home.getZ() - WIDE + k & 15) * 16 + (this.home.getX() - WIDE + i & 15)) * 3;
                    int from = q < 0 ? 3 : 0;
                    while (from < 3 && !natural(r.crust[q + from])) {
                        from++;
                    }
                    for (int n = 0; from + n < 3 && crust - n > DOWN + 2; n++) {
                        int at = (crust - n) * N * N + c;
                        if (rock[this.cell[at]] && natural(r.crust[q + from + n])) {
                            this.cell[at] = this.kind(known, r.crust[q + from + n]);
                        }
                    }
                }
            }
        }
        // ---- what would come down, or call for somebody, if it were touched
        Map<Integer, Character> firm = new HashMap<>();
        for (int at = 0; at < CELLS; at++) {
            int s = this.cell[at];
            if (s == 0) {
                continue;
            }
            int j = at / (N * N);
            this.least = Math.min(this.least, j);
            this.most = Math.max(this.most, j);
            BlockState state = this.kinds.get(s);
            if (state.getBlock() instanceof FallingBlock && rock[s] && (j == 0 || this.cell[at - N * N] == 0)) {
                this.cell[at] = firm.computeIfAbsent(s, q -> this.kind(known, firm(state)));
            } else if (state.getBlock() instanceof SculkShriekerBlock && state.get(SculkShriekerBlock.CAN_SUMMON)) {
                this.cell[at] = this.kind(known, state.with(SculkShriekerBlock.CAN_SUMMON, false));
            }
        }
        // ---- what is kept in it
        this.things = new HashMap<>();
        for (Read r : this.read.values()) {
            for (Map.Entry<BlockPos, NbtCompound> e : r.things.entrySet()) {
                BlockPos p = this.dreamt(e.getKey());
                int at = this.index(p);
                if (at >= 0 && this.cell[at] != 0 && !this.put.containsKey(e.getKey()) && this.kinds.get(this.cell[at]).hasBlockEntity()) {
                    NbtCompound n = e.getValue().copy();
                    n.putInt("x", p.getX());
                    n.putInt("y", p.getY());
                    n.putInt("z", p.getZ());
                    this.things.put(p, n);
                }
            }
        }
        // ---- and how one gets about on it
        this.ground = new byte[CELLS];
        byte[] is = new byte[this.kinds.size()];
        for (int n = 0; n < is.length; n++) {
            is[n] = Field.of(this.kinds.get(n));
        }
        for (int at = 0; at < CELLS; at++) {
            this.ground[at] = is[this.cell[at]];
        }
    }

    private char kind(Map<BlockState, Character> known, BlockState state) {
        Character c = known.get(state);
        if (c == null) {
            c = (char)this.kinds.size();
            this.kinds.add(state);
            known.put(state, c);
        }
        return c;
    }

    private boolean barredAt(int i, int k) {
        int x = this.home.getX() - WIDE + i, z = this.home.getZ() - WIDE + k;
        Read r = this.read.get(ChunkPos.toLong(x >> 4, z >> 4));
        return r == null || r.barred[((z & 15) >> 2) * 4 + ((x & 15) >> 2)];
    }

    /** Whether an ore was to be seen where it was. */
    private boolean shows(char[] raw, boolean[] see, int i, int j, int k) {
        for (Direction d : Direction.values()) {
            int a = i + d.getOffsetX(), b = j + d.getOffsetY(), c = k + d.getOffsetZ();
            if (a >= 0 && b >= 0 && c >= 0 && a < N && b < HIGH && c < N && see[raw[(b * N + c) * N + a]]) {
                return true;
            }
        }
        return false;
    }

    private static BlockState firm(BlockState falls) {
        return (falls.isOf(Blocks.SAND) ? Blocks.SANDSTONE : falls.isOf(Blocks.RED_SAND) ? Blocks.RED_SANDSTONE : Blocks.STONE).getDefaultState();
    }

    // ------------------------------------------------------------------------------------------------ laying it

    /** What stands at this spot of the island when it is laid; air outside of it. */
    BlockState state(BlockPos p) {
        int at = this.index(p);
        return at < 0 ? Blocks.AIR.getDefaultState() : this.kinds.get(this.cell[at]);
    }

    /** From here on the chunks at its place are made after it. */
    void lay(ServerWorld into) {
        List<ChunkPos> all = new ArrayList<>();
        for (int z = this.here.getZ() - WIDE >> 4; z <= this.here.getZ() + WIDE >> 4; z++) {
            for (int x = this.here.getX() - WIDE >> 4; x <= this.here.getX() + WIDE >> 4; x++) {
                all.add(new ChunkPos(x, z));
            }
        }
        QuietWorld.ground(this, all);
        this.laid = true;
        into.getChunkManager().addTicket(LAID, new ChunkPos(this.here), KEPT, this.id);
    }

    /** Whether it is there, and whoever is set down on it goes about. */
    boolean lies(ServerWorld into) {
        for (int z = this.here.getZ() - WIDE >> 4; z <= this.here.getZ() + WIDE >> 4; z++) {
            for (int x = this.here.getX() - WIDE >> 4; x <= this.here.getX() + WIDE >> 4; x++) {
                if (!into.shouldTickEntity(new BlockPos((x << 4) + 8, 64, (z << 4) + 8))) {
                    return false;
                }
            }
        }
        return true;
    }

    /** What hung and stood in the rooms; and whoever stands guard there on feet of their own. */
    void furnish(ServerWorld into) {
        for (NbtCompound was : this.hung) {
            NbtCompound n = was.copy();
            NbtList pos = n.getList("Pos", NbtElement.DOUBLE_TYPE);
            Vec3d to = this.dreamt(new Vec3d(pos.getDouble(0), pos.getDouble(1), pos.getDouble(2)));
            if (this.index(BlockPos.ofFloored(to)) < 0 || !this.shape[this.index(BlockPos.ofFloored(to)) % (N * N)]) {
                continue;
            }
            pos.set(0, NbtDouble.of(to.x));
            pos.set(1, NbtDouble.of(to.y));
            pos.set(2, NbtDouble.of(to.z));
            if (n.contains("TileX")) {
                n.putInt("TileX", n.getInt("TileX") + this.dx);
                n.putInt("TileY", n.getInt("TileY") + this.dy);
                n.putInt("TileZ", n.getInt("TileZ") + this.dz);
            }
            n.remove("UUID");
            net.minecraft.entity.EntityType.getEntityFromNbt(n, into).ifPresent(e -> {
                if (e instanceof Dreamt d) {
                    d.dreamt(new Vec3d(this.dx, this.dy, this.dz));
                } else {
                    e.setInvulnerable(true);
                }
                Firm.own(() -> into.spawnEntity(e));
            });
        }
    }

    /** The watch is over: nothing more is made after it, and what was made is let go of. */
    void lift(ServerWorld into) {
        QuietWorld.lift(this);
        if (this.laid && into != null) {
            this.laid = false;
            into.getChunkManager().removeTicket(LAID, new ChunkPos(this.here), KEPT, this.id);
        }
    }

    /** Fills a new chunk. On a thread that makes chunks: it reads and never writes what is kept here. */
    void fill(Chunk chunk) {
        ChunkPos c = chunk.getPos();
        Read r = this.read.get(ChunkPos.toLong(c.x - (this.dx >> 4), c.z - (this.dz >> 4)));
        if (r == null) {
            return;
        }
        ChunkSection[] into = chunk.getSectionArray();
        for (int s = 0; s < into.length; s++) {
            int bottom = chunk.getBottomSectionCoord() + s << 4, was = (bottom - this.dy >> 4) - r.bottom;
            if (bottom + 15 < this.here.getY() - DOWN + this.least || bottom > this.here.getY() - DOWN + this.most) {
                continue;
            }
            PalettedContainer<BlockState> now = new PalettedContainer<>(Block.STATE_IDS, Blocks.AIR.getDefaultState(), PalettedContainer.PaletteProvider.BLOCK_STATE);
            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    for (int x = 0; x < 16; x++) {
                        int at = this.index(c.getStartX() + x, bottom + y, c.getStartZ() + z);
                        if (at >= 0 && this.cell[at] != 0) {
                            now.set(x, y, z, this.kinds.get(this.cell[at]));
                        }
                    }
                }
            }
            into[s] = new ChunkSection(now, was >= 0 && was < r.airs.length && r.airs[was] != null ? r.airs[was] : into[s].getBiomeContainer());
        }
        this.things.forEach((p, n) -> {
            if (p.getX() >> 4 == c.x && p.getZ() >> 4 == c.z) {
                chunk.addPendingBlockEntityNbt(n);
            }
        });
        Heightmap.populateHeightmaps(chunk, EnumSet.of(Heightmap.Type.WORLD_SURFACE_WG, Heightmap.Type.OCEAN_FLOOR_WG));
    }
}
