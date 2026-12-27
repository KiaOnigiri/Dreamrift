package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Visits;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

/**
 * The ocean of one dreamer: a stretch of the deep of their own, laid by a number and by what they remember of the places they live in. It is made the first
 * time they come down, and stays as they leave it. The world is laid by worker threads, so what those read of an ocean never changes once it is there.
 */
public final class Ocean {
    private static final Map<Integer, Ocean> ALL = new ConcurrentHashMap<>();
    private static State state;
    public final int index;
    public final UUID owner;
    public final String name;
    public final long seed;
    /** Places of the owner's as they were when the ocean was laid, block by block (see core/Snapshot): up to three of them stand in the Street, between its houses. */
    public final List<NbtCompound> places;
    /** Domes set down here, by anybody. */
    public final List<Domes.Dome> domes = new ArrayList<>();
    /** The divers without a name who have been given one: for each of the four, whose helper it is and what it is called. */
    public final NbtCompound[] named = new NbtCompound[4];
    /** How many tufts have been planted on the fallen whale, one bit for each of its ribs, and whether it has sung. */
    public int tufts;
    public boolean sang;
    /** Where the anchor lies that a crab of the Forest carried off, once it has been let go of; and where the ferrywoman's dream is tied up again. Null as long as neither has happened. */
    public net.minecraft.util.math.BlockPos anchor, moored;
    /** Which of the real things that lie in the Silence have been taken, a bit for each. */
    public int things;
    /** What is known of the white plain: to whom of those whom nobody remembers their letter has been given, a bit for each; and whether their train has gone. */
    public int post;
    public boolean gone;
    /** Whether the one who sleeps at the bottom of it sleeps soundly now. */
    public volatile boolean calm;
    /** Where the owner's own bed stood when their quilt was sewn, and the quilt: see Quilt. */
    public volatile net.minecraft.util.math.BlockPos home;
    volatile byte[] quilt;
    /** Whether there was something about the windows of its houses from the beginning; and if not, in which chunks it has been put there since. */
    boolean dressed;
    final it.unimi.dsi.fastutil.longs.LongSet dressedIn = new it.unimi.dsi.fastutil.longs.LongOpenHashSet();
    /** Till when no crab comes. */
    public transient long crabsRest;
    private volatile List<DeepBuild.Piece> pieces;

    private Ocean(int index, UUID owner, String name, long seed, List<NbtCompound> places) {
        this.index = index;
        this.owner = owner;
        this.name = name;
        this.seed = seed;
        this.places = places;
    }

    public int x() {
        return this.index * Deep.PLOT + 8;
    }

    public int z() {
        return 8;
    }

    /** Whether every rib of the fallen whale has its tuft: then it sings. */
    public boolean sings() {
        int all = (1 << com.windykindy49.dreamrift.deep.entity.FallenWhaleEntity.RIBS) - 1;
        return (this.tufts & all) == all;
    }

    /** One tuft less on the whale, whichever comes first to the scissors. False if it was bare. */
    public boolean nibble(net.minecraft.util.math.random.Random random) {
        int ribs = com.windykindy49.dreamrift.deep.entity.FallenWhaleEntity.RIBS, at = random.nextInt(ribs);
        for (int i = 0; i < ribs; i++) {
            int bit = 1 << (at + i) % ribs;
            if ((this.tufts & bit) != 0) {
                this.tufts &= ~bit;
                dirty();
                return true;
            }
        }
        return false;
    }

    /** What is built in this ocean, piece by piece. */
    public List<DeepBuild.Piece> pieces() {
        List<DeepBuild.Piece> p = this.pieces;
        if (p == null) {
            synchronized (this) {
                p = this.pieces;
                if (p == null) {
                    p = DeepBuild.plan(this);
                    this.pieces = p;
                }
            }
        }
        return p;
    }

    public static Ocean byIndex(int index) {
        return ALL.get(index);
    }

    public static Ocean at(double x) {
        return ALL.get((int)Math.floor((x - 8 + Deep.PLOT / 2.0) / Deep.PLOT));
    }

    public static Ocean ofOwner(UUID owner) {
        for (Ocean o : ALL.values()) {
            if (o.owner.equals(owner)) {
                return o;
            }
        }
        return null;
    }

    /** This player's own ocean, laid now if they have none. */
    public static Ocean of(ServerPlayerEntity player) {
        Ocean there = ofOwner(player.getUuid());
        if (there != null) {
            if (there.home == null) {
                // (an ocean of the time when nobody lay at the bottom yet)
                there.home = home(player);
                dirty();
            }
            return there;
        }
        int index = 0;
        while (ALL.containsKey(index)) {
            index++;
        }
        List<NbtCompound> places = new ArrayList<>();
        for (Visits.Place p : Visits.top(DreamerState.of(player), Visits.ISLANDS + 1)) {
            if (p.snapshot != null && p.world.equals("minecraft:overworld")) {
                places.add(p.snapshot.copy());
            }
        }
        long seed = player.getServer().getOverworld().getSeed() * 31L + player.getUuid().getMostSignificantBits() ^ player.getUuid().getLeastSignificantBits();
        Ocean ocean = new Ocean(index, player.getUuid(), player.getGameProfile().getName(), seed, places);
        ocean.home = home(player);
        ocean.dressed = true;
        ALL.put(index, ocean);
        dirty();
        return ocean;
    }

    private static net.minecraft.util.math.BlockPos home(ServerPlayerEntity player) {
        return player.getSpawnPointPosition() != null && player.getSpawnPointDimension() == World.OVERWORLD ? player.getSpawnPointPosition() : player.getServer().getOverworld().getSpawnPos();
    }

    public static void dirty() {
        if (state != null) {
            state.markDirty();
        }
    }

    static void init() {
        // the oceans are known before the first chunk of the deep is laid or read
        ServerWorldEvents.LOAD.register((server, world) -> {
            if (world.getRegistryKey() == World.OVERWORLD) {
                ALL.clear();
                Quilt.begin(server);
                state = world.getPersistentStateManager().getOrCreate(State::read, State::new, "dreamrift_deep");
            }
        });
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents.CHUNK_LOAD.register((world, chunk) -> {
            DeepChunkGenerator.deepen(world, chunk);
            DeepChunkGenerator.dress(world, chunk);
        });
    }

    private NbtCompound write() {
        NbtCompound n = new NbtCompound();
        n.putInt("index", this.index);
        n.putUuid("owner", this.owner);
        n.putString("name", this.name);
        n.putLong("seed", this.seed);
        NbtList p = new NbtList();
        p.addAll(this.places);
        n.put("places", p);
        NbtList ds = new NbtList();
        for (Domes.Dome dome : this.domes) {
            ds.add(dome.write());
        }
        n.put("domes", ds);
        for (int i = 0; i < this.named.length; i++) {
            if (this.named[i] != null) {
                n.put("named" + i, this.named[i]);
            }
        }
        n.putInt("tufts", this.tufts);
        n.putBoolean("sang", this.sang);
        n.putInt("things", this.things);
        n.putInt("post", this.post);
        n.putBoolean("gone", this.gone);
        n.putBoolean("calm", this.calm);
        n.putBoolean("dressed", this.dressed);
        n.putLongArray("dressed_in", this.dressedIn.toLongArray());
        if (this.home != null) {
            n.putLong("home", this.home.asLong());
        }
        if (this.quilt != null) {
            n.putByteArray("quilt", this.quilt);
        }
        if (this.anchor != null) {
            n.putLong("anchor", this.anchor.asLong());
        }
        if (this.moored != null) {
            n.putLong("moored", this.moored.asLong());
        }
        return n;
    }

    private static Ocean read(NbtCompound n) {
        List<NbtCompound> places = new ArrayList<>();
        for (NbtElement e : n.getList("places", NbtElement.COMPOUND_TYPE)) {
            places.add((NbtCompound)e);
        }
        Ocean o = new Ocean(n.getInt("index"), n.getUuid("owner"), n.getString("name"), n.getLong("seed"), places);
        for (NbtElement e : n.getList("domes", NbtElement.COMPOUND_TYPE)) {
            o.domes.add(Domes.Dome.read((NbtCompound)e));
        }
        for (int i = 0; i < o.named.length; i++) {
            o.named[i] = n.contains("named" + i) ? n.getCompound("named" + i) : null;
        }
        o.tufts = n.getInt("tufts");
        o.sang = n.getBoolean("sang");
        o.things = n.getInt("things");
        o.post = n.getInt("post");
        o.gone = n.getBoolean("gone");
        o.calm = n.getBoolean("calm");
        o.dressed = n.getBoolean("dressed");
        for (long at : n.getLongArray("dressed_in")) {
            o.dressedIn.add(at);
        }
        o.home = n.contains("home") ? net.minecraft.util.math.BlockPos.fromLong(n.getLong("home")) : null;
        // (sewn of another size once: then it is sewn anew)
        o.quilt = n.getByteArray("quilt").length == Quilt.size() ? n.getByteArray("quilt") : null;
        o.anchor = n.contains("anchor") ? net.minecraft.util.math.BlockPos.fromLong(n.getLong("anchor")) : null;
        o.moored = n.contains("moored") ? net.minecraft.util.math.BlockPos.fromLong(n.getLong("moored")) : null;
        return o;
    }

    private static final class State extends PersistentState {
        static State read(NbtCompound n) {
            for (NbtElement e : n.getList("oceans", NbtElement.COMPOUND_TYPE)) {
                try {
                    Ocean o = Ocean.read((NbtCompound)e);
                    ALL.put(o.index, o);
                } catch (RuntimeException broken) {
                    Dreamrift.LOG.error("An ocean of deep sleep could not be read", broken);
                }
            }
            return new State();
        }

        @Override
        public NbtCompound writeNbt(NbtCompound n) {
            NbtList all = new NbtList();
            for (Ocean o : ALL.values()) {
                all.add(o.write());
            }
            n.put("oceans", all);
            return n;
        }
    }

    /** For the checks: whoever had an ocean comes to a new one the next time, as if for the first; the old one lies where it lay, and is nobody's. */
    public static void forget(UUID owner) {
        Ocean had = ofOwner(owner);
        if (had != null) {
            Ocean nobodys = new Ocean(had.index, new UUID(0L, had.index), had.name, had.seed, had.places);
            nobodys.dressed = had.dressed;
            nobodys.dressedIn.addAll(had.dressedIn);
            ALL.put(had.index, nobodys);
            dirty();
        }
    }

    /** For the checks: an ocean without a player behind it. */
    public static Ocean bare(int index, long seed, List<NbtCompound> places) {
        return new Ocean(index, new UUID(0L, index), "bare", seed, places);
    }
}
