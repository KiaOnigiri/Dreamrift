package com.windykindy49.dreamrift.waking;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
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
 * A home and all that lies about it, as they were a moment ago: every block, the lie of the land, what stands in the rooms and who lives there.
 * It is taken from the waking world by reading and nothing else; what a dream then does with it, it does to this copy. Out of it the generator
 * of {@link WakingWorld} lays the ground of a false morning, on the very same spot of its own world.
 */
public final class HomeShot implements BlockView {
    /** Keeps the chunks of the waking world by for as long as they are being looked over. */
    static final ChunkTicketType<UUID> LOOKED_AT = ChunkTicketType.create("dreamrift_waking_looked_at", Comparator.comparing(UUID::toString));
    /** Keeps the middle of the copy laid out until its dreamer comes to it, and while they are there. */
    static final ChunkTicketType<UUID> LAID = ChunkTicketType.create("dreamrift_waking_laid", Comparator.comparing(UUID::toString));
    /** Which shot each chunk of the world of false mornings is laid after. Read by the threads that make chunks. */
    private static final Map<Long, HomeShot> GROUND = new ConcurrentHashMap<>();
    /** Animals and people are taken along from so far about the bed, and no more of them than this. */
    static final int FOLK_REACH = 56, FOLK_MOST = 96;

    /** One chunk of the waking world, as it stood. Never changed: a chunk looked at again gives a new one. */
    static final class Piece {
        final PalettedContainer<BlockState>[] blocks;
        final ReadableContainer<RegistryEntry<Biome>>[] airs;
        final Map<BlockPos, NbtCompound> things;

        @SuppressWarnings("unchecked")
        Piece(int sections) {
            this.blocks = new PalettedContainer[sections];
            this.airs = new ReadableContainer[sections];
            this.things = new HashMap<>();
        }
    }

    public final UUID owner;
    public final RegistryKey<World> from;
    /** Where the pillow is. */
    public final BlockPos bed;
    public final int radius;
    /** How far along x the copy lies from what it is a copy of: nought, unless somebody else is dreaming there already. */
    public final int shift;
    private final int bottom, sections;
    private final Map<Long, Piece> pieces;
    private final Map<UUID, NbtCompound> folk;
    /** What the dream has put in place of what was there, by chunk; and what is kept in it. */
    private final Map<Long, Map<BlockPos, BlockState>> laid = new ConcurrentHashMap<>();
    private final Map<BlockPos, NbtCompound> laidThings = new ConcurrentHashMap<>();
    /** Another hand that lays the ground, for the morning in which the world is inside out. */
    volatile Ground ground;
    private final Set<Long> stale = new HashSet<>();
    private final ArrayDeque<ChunkPos> todo = new ArrayDeque<>();
    /** Whose chests the dream may look into. */
    private final Predicate<BlockPos> open;
    private int waited;
    private boolean looking;

    /** Whoever lays the ground of a morning himself: called on the threads that make chunks. */
    interface Ground {
        void lay(HomeShot shot, Chunk chunk, ChunkPos home);
    }

    HomeShot(UUID owner, ServerWorld world, ServerWorld into, BlockPos bed, int radius, int shift, Predicate<BlockPos> open) {
        this(owner, world.getRegistryKey(), bed, radius, shift, into.getBottomSectionCoord(), into.countVerticalSections(), new ConcurrentHashMap<>(), new LinkedHashMap<>(), open);
        List<ChunkPos> order = new ArrayList<>();
        ChunkPos middle = new ChunkPos(bed);
        for (int z = -radius; z <= radius; z++) {
            for (int x = -radius; x <= radius; x++) {
                order.add(new ChunkPos(middle.x + x, middle.z + z));
            }
        }
        order.sort(Comparator.comparingInt(c -> (c.x - middle.x) * (c.x - middle.x) + (c.z - middle.z) * (c.z - middle.z)));
        this.todo.addAll(order);
    }

    private HomeShot(UUID owner, RegistryKey<World> from, BlockPos bed, int radius, int shift, int bottom, int sections, Map<Long, Piece> pieces, Map<UUID, NbtCompound> folk, Predicate<BlockPos> open) {
        this.owner = owner;
        this.from = from;
        this.bed = bed.toImmutable();
        this.radius = radius;
        this.shift = shift;
        this.bottom = bottom;
        this.sections = sections;
        this.pieces = pieces;
        this.folk = folk;
        this.open = open;
    }

    /** The same home for another morning, with none of what the first one did to it. */
    HomeShot again(int shift) {
        return new HomeShot(this.owner, this.from, this.bed, this.radius, shift, this.bottom, this.sections, this.pieces, this.folk, this.open);
    }

    // ------------------------------------------------------------------------------------------------ looking the waking world over

    /** Looks at so many more chunks, and at more than that until so many billionths of a second are gone; true when all of them have been seen, or no more are coming. */
    boolean look(ServerWorld world, int least, long moment) {
        long began = System.nanoTime();
        ChunkPos middle = new ChunkPos(this.bed);
        if (!this.looking) {
            this.looking = true;
            world.getChunkManager().addTicket(LOOKED_AT, middle, this.radius, this.owner);
        }
        int seen = 0;
        for (int n = this.todo.size(); n > 0 && (seen < least || System.nanoTime() - began < moment); n--) {
            ChunkPos at = this.todo.poll();
            WorldChunk chunk = world.getChunkManager().getWorldChunk(at.x, at.z);
            if (chunk == null) {
                this.todo.add(at);
                continue;
            }
            this.pieces.put(at.toLong(), this.taken(chunk));
            seen++;
        }
        // a chunk that will not come is left out: there is nothing there in the dream
        if (this.todo.isEmpty() || ++this.waited > 400) {
            this.todo.clear();
            this.meet(world);
            this.stop(world);
            return true;
        }
        return false;
    }

    void stop(ServerWorld world) {
        if (this.looking) {
            this.looking = false;
            world.getChunkManager().removeTicket(LOOKED_AT, new ChunkPos(this.bed), this.radius, this.owner);
        }
    }

    /**
     * The same blocks in a box of their own. (The game's own way of copying one leaves the copy tied to what it was copied from: when the copy has to
     * grow it is the other that grows. Nothing here may ever reach back into the waking world.)
     */
    public static PalettedContainer<BlockState> own(PalettedContainer<BlockState> of) {
        var data = of.data;
        List<BlockState> states = new ArrayList<>();
        if (data.palette().getClass() != net.minecraft.world.chunk.IdListPalette.class) {
            for (int i = 0; i < data.palette().getSize(); i++) {
                states.add(data.palette().get(i));
            }
        }
        return new PalettedContainer<>(Block.STATE_IDS, PalettedContainer.PaletteProvider.BLOCK_STATE, data.configuration(), data.storage().copy(), states);
    }

    /** Whether the blocks of this chunk are still those that were looked at. Nothing is copied to find out. */
    private boolean stands(Piece had, WorldChunk chunk) {
        for (int i = 0; i < chunk.countVerticalSections(); i++) {
            int to = chunk.getBottomSectionCoord() + i - this.bottom;
            if (to < 0 || to >= this.sections) {
                continue;
            }
            ChunkSection section = chunk.getSection(i);
            if (section.isEmpty() ? had.blocks[to] != null : had.blocks[to] == null || !alike(had.blocks[to], section.getBlockStateContainer())) {
                return false;
            }
        }
        return true;
    }

    private Piece taken(WorldChunk chunk) {
        Piece piece = new Piece(this.sections);
        for (int i = 0; i < chunk.countVerticalSections(); i++) {
            int to = chunk.getBottomSectionCoord() + i - this.bottom;
            if (to < 0 || to >= this.sections) {
                continue;
            }
            ChunkSection section = chunk.getSection(i);
            piece.blocks[to] = section.isEmpty() ? null : own(section.getBlockStateContainer());
            piece.airs[to] = section.getBiomeContainer();
        }
        for (Map.Entry<BlockPos, BlockEntity> e : chunk.getBlockEntities().entrySet()) {
            NbtCompound thing = this.thing(e.getValue());
            if (thing != null) {
                piece.things.put(e.getKey().toImmutable(), thing);
            }
        }
        return piece;
    }

    /** What a block keeps, as far as a dream may know it. */
    private NbtCompound thing(BlockEntity be) {
        if (be.isRemoved()) {
            return null;
        }
        BlockPos at = be.getPos();
        NbtCompound bare = new NbtCompound();
        bare.putInt("x", at.getX());
        bare.putInt("y", at.getY());
        bare.putInt("z", at.getZ());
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
        // one does not dream of what lies in chests one has never looked into, nor of what is in a chest nobody has
        if (n.contains("LootTable") || !this.open.test(at)) {
            n.remove("Items");
        }
        n.remove("LootTable");
        n.remove("LootTableSeed");
        n.remove("Lock");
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

    /** Whom a dream takes along: whoever lives by the house and is no enemy, and the things that hang and stand there. */
    private static boolean lives(Entity e) {
        EntityType<?> type = e.getType();
        return !(e instanceof PlayerEntity) && e.isAlive() && !e.hasVehicle() && type.isSaveable() && type.getSpawnGroup() != SpawnGroup.MONSTER
            && !Registries.ENTITY_TYPE.getId(type).getNamespace().equals("dreamrift")
            && !(e instanceof net.minecraft.entity.ItemEntity) && !(e instanceof net.minecraft.entity.projectile.ProjectileEntity) && !(e instanceof net.minecraft.entity.ExperienceOrbEntity)
            && !(e instanceof net.minecraft.entity.TntEntity) && !(e instanceof net.minecraft.entity.FallingBlockEntity) && !(e instanceof net.minecraft.entity.AreaEffectCloudEntity)
            && !(e instanceof net.minecraft.entity.vehicle.CommandBlockMinecartEntity) && !(e instanceof net.minecraft.entity.boss.WitherEntity) && !(e instanceof net.minecraft.entity.LightningEntity)
            && !(e instanceof net.minecraft.entity.decoration.LeashKnotEntity) && !(e instanceof net.minecraft.entity.EyeOfEnderEntity) && !(e instanceof net.minecraft.entity.decoration.EndCrystalEntity);
    }

    private void bared(Entity e, NbtCompound n) {
        for (String key : new String[]{"UUID", "Brain", "Leash", "SleepingX", "SleepingY", "SleepingZ", "Tags", "LootTable", "LootTableSeed", "DeathLootTable", "HivePos", "PortalCooldown", "Passengers", "AngryAt", "LoveCause"}) {
            n.remove(key);
        }
        if (n.contains("Items") && !this.open.test(e.getBlockPos())) {
            n.remove("Items");
        }
    }

    /** Notes who is about the house now. */
    private void meet(ServerWorld world) {
        List<Entity> near = world.getOtherEntities(null, new Box(this.bed).expand(FOLK_REACH, 40.0, FOLK_REACH), HomeShot::lives);
        near.sort(Comparator.comparingDouble(e -> e.squaredDistanceTo(this.bed.getX(), this.bed.getY(), this.bed.getZ())));
        // one who was seen before and is not where they were any more, though that place can be seen, has gone
        this.folk.values().removeIf(n -> {
            NbtList pos = n.getList("Pos", NbtElement.DOUBLE_TYPE);
            return com.windykindy49.dreamrift.core.Ground.lies(world, BlockPos.ofFloored(pos.getDouble(0), pos.getDouble(1), pos.getDouble(2)));
        });
        for (Entity e : near) {
            if (this.folk.size() >= FOLK_MOST) {
                break;
            }
            NbtCompound n = new NbtCompound();
            try {
                if (e.saveSelfNbt(n)) {
                    this.bared(e, n);
                    this.folk.put(e.getUuid(), n);
                }
            } catch (RuntimeException ex) {
                com.windykindy49.dreamrift.Dreamrift.LOG.debug("a creature that does not come into a dream: {}", e, ex);
            }
        }
    }

    /** Those who live here, as they were last seen. */
    Map<UUID, NbtCompound> folk() {
        return this.folk;
    }

    /** The waking world is about to put a chunk of this home away. If it is not as it was when it was looked at, it is looked at again. */
    void leaves(WorldChunk chunk) {
        long key = chunk.getPos().toLong();
        Piece had = this.pieces.get(key);
        if (had != null) {
            this.again(chunk, had, key);
        }
    }

    private void again(WorldChunk chunk, Piece had, long key) {
        if (!this.stands(had, chunk)) {
            this.pieces.put(key, this.taken(chunk));
            this.stale.add(key);
        }
    }

    /** Just before the dreamer comes: whatever has changed about the house since it was looked over is changed in the copy. */
    int freshen(ServerWorld world, ServerWorld into) {
        if (world != null) {
            for (Map.Entry<Long, Piece> e : new ArrayList<>(this.pieces.entrySet())) {
                WorldChunk chunk = world.getChunkManager().getWorldChunk(ChunkPos.getPackedX(e.getKey()), ChunkPos.getPackedZ(e.getKey()));
                if (chunk != null) {
                    this.again(chunk, e.getValue(), e.getKey());
                }
            }
            this.meet(world);
        }
        int changed = 0;
        for (long key : this.stale) {
            int cx = ChunkPos.getPackedX(key), cz = ChunkPos.getPackedZ(key);
            WorldChunk copy = into.getChunkManager().getWorldChunk(cx + (this.shift >> 4), cz);
            Piece piece = this.pieces.get(key);
            if (copy == null || piece == null || this.ground != null) {
                continue;
            }
            Map<BlockPos, BlockState> over = this.laid.getOrDefault(key, Map.of());
            for (int s = 0; s < this.sections; s++) {
                PalettedContainer<BlockState> want = piece.blocks[s], have = copy.getSection(s).getBlockStateContainer();
                if (want == null && copy.getSection(s).isEmpty() || want != null && alike(want, have)) {
                    continue;
                }
                for (int y = 0; y < 16; y++) {
                    for (int z = 0; z < 16; z++) {
                        for (int x = 0; x < 16; x++) {
                            BlockState w = want == null ? Blocks.AIR.getDefaultState() : want.get(x, y, z), h = have.get(x, y, z);
                            if (w == h || ore(w)) {
                                continue;
                            }
                            BlockPos home = new BlockPos((cx << 4) + x, (this.bottom + s << 4) + y, (cz << 4) + z);
                            if (!over.containsKey(home)) {
                                into.setBlockState(home.add(this.shift, 0, 0), w, Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
                                changed++;
                            }
                        }
                    }
                }
            }
            for (Map.Entry<BlockPos, NbtCompound> t : piece.things.entrySet()) {
                BlockEntity be = over.containsKey(t.getKey()) ? null : into.getBlockEntity(t.getKey().add(this.shift, 0, 0));
                if (be != null && !t.getValue().getString("id").equals("DUMMY")) {
                    be.readNbt(this.shifted(t.getValue()));
                }
            }
        }
        this.stale.clear();
        return changed;
    }

    private static boolean alike(PalettedContainer<BlockState> a, PalettedContainer<BlockState> b) {
        var da = a.data;
        var db = b.data;
        if (da.palette().getSize() != db.palette().getSize() || !Arrays.equals(da.storage().getData(), db.storage().getData())) {
            return false;
        }
        // (a palette that is the list of all the states there are is one and the same everywhere)
        if (da.palette().getClass() == net.minecraft.world.chunk.IdListPalette.class) {
            return db.palette().getClass() == net.minecraft.world.chunk.IdListPalette.class;
        }
        for (int i = 0; i < da.palette().getSize(); i++) {
            if (da.palette().get(i) != db.palette().get(i)) {
                return false;
            }
        }
        return true;
    }

    // ------------------------------------------------------------------------------------------------ what the dream does to it

    /** Puts something else in the place of what is there. Only before the ground is laid. */
    void put(BlockPos at, BlockState state) {
        BlockPos p = at.toImmutable();
        this.laid.computeIfAbsent(ChunkPos.toLong(p), k -> new ConcurrentHashMap<>()).put(p, state);
    }

    /** And with something kept in it. */
    void put(BlockPos at, BlockState state, NbtCompound thing) {
        this.put(at, state);
        if (thing != null) {
            NbtCompound n = thing.copy();
            n.putInt("x", at.getX());
            n.putInt("y", at.getY());
            n.putInt("z", at.getZ());
            this.laidThings.put(at.toImmutable(), n);
        }
    }

    /** As it was: with nothing of what the dream has put there. */
    void bare() {
        this.laid.clear();
        this.laidThings.clear();
        this.ground = null;
    }

    boolean altered(BlockPos at) {
        Map<BlockPos, BlockState> over = this.laid.get(ChunkPos.toLong(at));
        return over != null && over.containsKey(at);
    }

    /** What the block there keeps, or null. */
    NbtCompound thingAt(BlockPos at) {
        NbtCompound own = this.laidThings.get(at);
        if (own != null) {
            return own;
        }
        Piece piece = this.altered(at) ? null : this.pieces.get(ChunkPos.toLong(at));
        NbtCompound n = piece == null ? null : piece.things.get(at);
        return n == null || n.getString("id").equals("DUMMY") ? null : n;
    }

    /** What the block there kept in the waking world, whatever the dream has put there; or null. */
    NbtCompound wasThing(BlockPos at) {
        Piece piece = this.pieces.get(ChunkPos.toLong(at));
        NbtCompound n = piece == null ? null : piece.things.get(at);
        return n == null || n.getString("id").equals("DUMMY") ? null : n;
    }

    /** All that keeps something within so far of the bed. */
    Map<BlockPos, NbtCompound> things(int reach) {
        Map<BlockPos, NbtCompound> out = new LinkedHashMap<>();
        ChunkPos lo = new ChunkPos(this.bed.add(-reach, 0, -reach)), hi = new ChunkPos(this.bed.add(reach, 0, reach));
        for (int z = lo.z; z <= hi.z; z++) {
            for (int x = lo.x; x <= hi.x; x++) {
                Piece piece = this.pieces.get(ChunkPos.toLong(x, z));
                if (piece != null) {
                    piece.things.forEach((p, n) -> {
                        if (p.isWithinDistance(this.bed, reach)) {
                            out.put(p, n);
                        }
                    });
                }
            }
        }
        return out;
    }

    /** What was there in the waking world, whatever the dream has put there. */
    BlockState was(BlockPos at) {
        Piece piece = this.pieces.get(ChunkPos.toLong(at));
        int s = ChunkSectionPos.getSectionCoord(at.getY()) - this.bottom;
        if (piece == null || s < 0 || s >= this.sections || piece.blocks[s] == null) {
            return Blocks.AIR.getDefaultState();
        }
        return piece.blocks[s].get(at.getX() & 15, at.getY() & 15, at.getZ() & 15);
    }

    boolean seen(BlockPos at) {
        return this.pieces.containsKey(ChunkPos.toLong(at));
    }

    /** The top of what is there at this column: the first free block over anything that stops one, leaves left out. */
    int top(int x, int z) {
        Piece piece = this.pieces.get(ChunkPos.toLong(x >> 4, z >> 4));
        if (piece == null) {
            return this.getBottomY();
        }
        for (int s = this.sections - 1; s >= 0; s--) {
            if (piece.blocks[s] == null) {
                continue;
            }
            for (int y = 15; y >= 0; y--) {
                BlockState state = piece.blocks[s].get(x & 15, y, z & 15);
                if (!state.isAir() && (state.blocksMovement() || !state.getFluidState().isEmpty()) && !(state.getBlock() instanceof net.minecraft.block.LeavesBlock)) {
                    return (this.bottom + s << 4) + y + 1;
                }
            }
        }
        return this.getBottomY();
    }

    RegistryEntry<Biome> air(BlockPos at) {
        Piece piece = this.pieces.get(ChunkPos.toLong(at));
        int s = ChunkSectionPos.getSectionCoord(at.getY()) - this.bottom;
        return piece == null || s < 0 || s >= this.sections || piece.airs[s] == null ? null : piece.airs[s].get(at.getX() >> 2 & 3, at.getY() >> 2 & 3, at.getZ() >> 2 & 3);
    }

    @Override
    public BlockEntity getBlockEntity(BlockPos pos) {
        return null;
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        Map<BlockPos, BlockState> over = this.laid.get(ChunkPos.toLong(pos));
        BlockState own = over == null ? null : over.get(pos);
        return own != null ? own : this.was(pos);
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
        return this.getBlockState(pos).getFluidState();
    }

    @Override
    public int getHeight() {
        return this.sections << 4;
    }

    @Override
    public int getBottomY() {
        return this.bottom << 4;
    }

    // ------------------------------------------------------------------------------------------------ laying the ground of the dream

    /** From here on the chunks of the world of false mornings about this home are made after it; the middle of them at once. */
    void lay(ServerWorld into, int ready) {
        ChunkPos middle = new ChunkPos(this.bed);
        for (int z = -this.radius; z <= this.radius; z++) {
            for (int x = -this.radius; x <= this.radius; x++) {
                GROUND.put(ChunkPos.toLong(middle.x + x + (this.shift >> 4), middle.z + z), this);
            }
        }
        into.getChunkManager().addTicket(LAID, new ChunkPos(middle.x + (this.shift >> 4), middle.z), ready, this.owner);
    }

    /** The dream is over: nothing more is made after this home, and what was made is let go of. */
    void lift(ServerWorld into, int ready) {
        GROUND.values().removeIf(s -> s == this);
        ChunkPos middle = new ChunkPos(this.bed);
        into.getChunkManager().removeTicket(LAID, new ChunkPos(middle.x + (this.shift >> 4), middle.z), ready, this.owner);
    }

    static void forget() {
        GROUND.clear();
    }

    static HomeShot of(ChunkPos dreamt) {
        return GROUND.get(dreamt.toLong());
    }

    private NbtCompound shifted(NbtCompound thing) {
        if (this.shift == 0) {
            return thing;
        }
        NbtCompound n = thing.copy();
        n.putInt("x", n.getInt("x") + this.shift);
        return n;
    }

    /** Fills a new chunk. On a thread that makes chunks: it reads and never writes what is kept here. */
    void fill(Chunk chunk) {
        ChunkPos home = new ChunkPos(chunk.getPos().x - (this.shift >> 4), chunk.getPos().z);
        Ground hand = this.ground;
        if (hand != null) {
            hand.lay(this, chunk, home);
        } else {
            this.asItWas(chunk, home);
        }
        Heightmap.populateHeightmaps(chunk, java.util.EnumSet.of(Heightmap.Type.WORLD_SURFACE_WG, Heightmap.Type.OCEAN_FLOOR_WG));
    }

    void asItWas(Chunk chunk, ChunkPos home) {
        Piece piece = this.pieces.get(home.toLong());
        ChunkSection[] into = chunk.getSectionArray();
        if (piece != null) {
            for (int s = 0; s < this.sections && s < into.length; s++) {
                if (piece.airs[s] == null) {
                    continue;
                }
                PalettedContainer<BlockState> was = piece.blocks[s];
                into[s] = new ChunkSection(was != null ? own(was) : new PalettedContainer<>(Block.STATE_IDS, Blocks.AIR.getDefaultState(), PalettedContainer.PaletteProvider.BLOCK_STATE), piece.airs[s]);
                if (was != null && was.hasAny(HomeShot::ore)) {
                    this.bury(into[s], home, s);
                }
            }
            piece.things.forEach((p, n) -> {
                if (!this.altered(p)) {
                    chunk.addPendingBlockEntityNbt(this.shifted(n));
                }
            });
        }
        this.over(chunk, home);
    }

    /** Lays this chunk with something else in the place of whatever is there: with what, is asked once for each kind of block. What is kept in the blocks is left out. */
    void otherwise(Chunk chunk, ChunkPos home, java.util.function.UnaryOperator<BlockState> as) {
        Piece piece = this.pieces.get(home.toLong());
        ChunkSection[] into = chunk.getSectionArray();
        if (piece != null) {
            Map<BlockState, BlockState> known = new java.util.IdentityHashMap<>();
            for (int s = 0; s < this.sections && s < into.length; s++) {
                if (piece.airs[s] == null) {
                    continue;
                }
                PalettedContainer<BlockState> was = piece.blocks[s];
                BlockState first = was == null ? Blocks.AIR.getDefaultState() : known.computeIfAbsent(was.get(0, 0, 0), as);
                PalettedContainer<BlockState> now = new PalettedContainer<>(Block.STATE_IDS, first, PalettedContainer.PaletteProvider.BLOCK_STATE);
                for (int i = 0; i < 4096 && was != null; i++) {
                    BlockState st = known.computeIfAbsent(was.get(i & 15, i >> 8, i >> 4 & 15), as);
                    if (st != first) {
                        now.set(i & 15, i >> 8, i >> 4 & 15, st);
                    }
                }
                into[s] = new ChunkSection(now, piece.airs[s]);
            }
        }
        this.over(chunk, home);
    }

    /** What the block there keeps, as it is to be read where the dream lies; null if it keeps nothing. */
    NbtCompound kept(BlockPos at) {
        NbtCompound n = this.thingAt(at);
        return n == null ? null : this.shifted(n);
    }

    /** The upper half of a thing: what there is to keep the lower one keeps. */
    static boolean keepsNothing(BlockState state, BlockPos at) {
        return state.getBlock() instanceof net.minecraft.block.BlockEntityProvider b && b.createBlockEntity(at, state) == null;
    }

    /** What the dream has changed in this chunk. */
    void over(Chunk chunk, ChunkPos home) {
        ChunkSection[] into = chunk.getSectionArray();
        this.laid.getOrDefault(home.toLong(), Map.of()).forEach((p, state) -> {
            int s = ChunkSectionPos.getSectionCoord(p.getY()) - this.bottom;
            if (s >= 0 && s < into.length) {
                into[s].setBlockState(p.getX() & 15, p.getY() & 15, p.getZ() & 15, state, false);
                if (state.hasBlockEntity()) {
                    NbtCompound thing = this.laidThings.get(p);
                    if (thing == null && keepsNothing(state, p)) {
                        return;
                    }
                    if (thing == null) {
                        thing = new NbtCompound();
                        thing.putInt("x", p.getX());
                        thing.putInt("y", p.getY());
                        thing.putInt("z", p.getZ());
                        thing.putString("id", "DUMMY");
                    }
                    chunk.addPendingBlockEntityNbt(this.shifted(thing));
                }
            }
        });
    }

    private static final Map<Block, Boolean> ORES = new ConcurrentHashMap<>();

    public static boolean ore(BlockState state) {
        return ORES.computeIfAbsent(state.getBlock(), b -> {
            String name = Registries.BLOCK.getId(b).getPath();
            return name.endsWith("_ore") || name.contains("_ore_") || b == Blocks.ANCIENT_DEBRIS;
        });
    }

    /** A dream does not know what lies in the rock: ore that shows nowhere is stone here. */
    private void bury(ChunkSection section, ChunkPos home, int s) {
        BlockPos.Mutable p = new BlockPos.Mutable();
        for (int y = 0; y < 16; y++) {
            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    BlockState state = section.getBlockState(x, y, z);
                    if (!ore(state)) {
                        continue;
                    }
                    int wx = home.getStartX() + x, wy = (this.bottom + s << 4) + y, wz = home.getStartZ() + z;
                    boolean shows = false;
                    for (Direction d : Direction.values()) {
                        p.set(wx + d.getOffsetX(), wy + d.getOffsetY(), wz + d.getOffsetZ());
                        shows |= !this.seen(p) ? false : !this.was(p).isOpaqueFullCube(EmptyBlockView.INSTANCE, BlockPos.ORIGIN);
                    }
                    if (!shows) {
                        String name = Registries.BLOCK.getId(state.getBlock()).getPath();
                        section.setBlockState(x, y, z, (name.contains("nether") || state.isOf(Blocks.ANCIENT_DEBRIS) ? Blocks.NETHERRACK : wy < 0 || name.contains("deepslate") ? Blocks.DEEPSLATE : Blocks.STONE).getDefaultState(), false);
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ and those who live in it

    /** Moves what is written of a creature to where the copy lies. */
    NbtCompound here(NbtCompound creature) {
        NbtCompound n = creature.copy();
        if (this.shift != 0) {
            NbtList pos = n.getList("Pos", NbtElement.DOUBLE_TYPE);
            pos.set(0, NbtDouble.of(pos.getDouble(0) + this.shift));
            if (n.contains("TileX")) {
                n.putInt("TileX", n.getInt("TileX") + this.shift);
            }
        }
        return n;
    }

    BlockPos dreamt(BlockPos home) {
        return home.add(this.shift, 0, 0);
    }

    BlockPos home(BlockPos dreamt) {
        return dreamt.add(-this.shift, 0, 0);
    }
}
