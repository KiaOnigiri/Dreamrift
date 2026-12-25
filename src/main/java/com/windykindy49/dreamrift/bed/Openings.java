package com.windykindy49.dreamrift.bed;

import com.windykindy49.dreamrift.bed.block.Mats;
import com.windykindy49.dreamrift.bed.night.DollHouse;
import com.windykindy49.dreamrift.bed.night.Field;
import com.windykindy49.dreamrift.bed.room.Opened;
import com.windykindy49.dreamrift.bed.room.Sheet;
import com.windykindy49.dreamrift.core.Dreamer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongPredicate;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;

/**
 * Lays what has come open in a room over what stood there before: some thousands of blocks a tick, while whoever is coming still creeps in under the
 * edge of the bed. So nobody sees it done, and nobody waits for it; and a room laid long ago comes by the same way to what a new one has.
 */
public final class Openings {
    /** How many blocks are set in a tick at the most, and how many are looked at. */
    private static final int SETS = 6000, LOOKS = 90000;
    private static final Map<Integer, BlockState[]> STATES = new HashMap<>();
    private static final Map<Integer, CompletableFuture<?>> DRAWN = new ConcurrentHashMap<>();
    private final ServerWorld world;
    private final int plot;
    private final int places;
    /** What is left: a place, one column of chunks of it, and how far one has come there. What lies over something else stands behind it. */
    private final List<int[]> todo = new ArrayList<>();
    /** Whether the ground of a column of chunks is there. */
    private final LongPredicate there;
    private boolean begun;

    private Openings(ServerWorld world, int plot, int places) {
        this(world, plot, places, c -> world.getChunkManager().getWorldChunk(ChunkPos.getPackedX(c), ChunkPos.getPackedZ(c)) != null);
    }

    Openings(ServerWorld world, int plot, int places, LongPredicate there) {
        this.world = world;
        this.plot = plot;
        this.places = places;
        this.there = there;
    }

    private void begin() {
        this.begun = true;
        for (int place : Opened.ALL) {
            if ((this.places & place) != 0) {
                Sheet s = Opened.sheet(place);
                for (int cz = Rooms.Z0 + s.z0 >> 4; cz <= Rooms.Z0 + s.z1 >> 4; cz++) {
                    for (int cx = this.x(s.x0) >> 4; cx <= this.x(s.x1) >> 4; cx++) {
                        this.todo.add(new int[]{place, cx, cz, 0});
                    }
                }
            }
        }
    }

    /** Whether all that a night in this room has to know of its places has been drawn. */
    static boolean known(MinecraftServer server, int plot) {
        Map.Entry<UUID, Dreamer> host = Rooms.owner(server, plot);
        return drawn((host == null ? 0 : Opened.by(Bed.story(host.getValue()) + 1)) | open(server, plot));
    }

    /** Whether these places, and the ways through a room in which they stand open, are drawn. Whoever asks first has it done aside of the game: it takes longer than a tick has. */
    static boolean drawn(int places) {
        CompletableFuture<?> done = DRAWN.computeIfAbsent(places, p -> CompletableFuture.runAsync(() -> {
            for (int place : Opened.ALL) {
                if ((p & place) != 0) {
                    Opened.sheet(place);
                }
            }
            Field.known(p & Opened.WAYS);
            if ((p & Opened.HOUSE) != 0) {
                DollHouse.known();
            }
        }));
        // (if it went wrong, it is drawn when it is needed, and what is wrong with it is said there)
        return done.isDone();
    }

    private int x(int local) {
        return this.plot * Rooms.PLOT + Rooms.X0 + local;
    }

    /** Which places of this room stand open. In a room of 1.3 a strip of the wood may lie under what it should lie over, by the wardrobe: it counts as shut until it has been laid once more, and what lies over it with it. */
    public static int open(MinecraftServer server, int plot) {
        if (!BedState.of(server).has(plot)) {
            return 0;
        }
        NbtCompound room = BedState.of(server).room(plot);
        return room.getInt("opened") & ~(room.getBoolean("in_order") ? 0 : Opened.WOOD | Opened.BACK);
    }

    /** What there is to do in a room before it is gone into, or null: some place of it has its night now, and is still shut. */
    static Openings of(MinecraftServer server, int plot) {
        Map.Entry<UUID, Dreamer> host = Rooms.owner(server, plot);
        int lacks = host == null ? 0 : Opened.by(Bed.story(host.getValue()) + 1) & ~open(server, plot);
        return lacks == 0 ? null : new Openings(Rooms.world(server), plot, lacks);
    }

    private static BlockState[] states(int place) {
        return STATES.computeIfAbsent(place, p -> {
            List<String> names = Opened.sheet(p).names();
            BlockState[] all = new BlockState[names.size()];
            for (int i = 0; i < all.length; i++) {
                all[i] = Mats.state(names.get(i));
            }
            return all;
        });
    }

    /** Goes on with it. True when all of it is done. */
    boolean tick() {
        if (!this.begun) {
            if (!drawn(this.places)) {
                return false;
            }
            this.begin();
        }
        int sets = 0, looks = 0;
        while (sets < SETS && looks < LOOKS) {
            int[] c = this.next();
            if (c == null) {
                break;
            }
            Sheet s = Opened.sheet(c[0]);
            BlockState[] states = states(c[0]);
            int x0 = Math.max(s.x0, (c[1] << 4) - this.x(0)), x1 = Math.min(s.x1, (c[1] << 4) + 15 - this.x(0)), z0 = Math.max(s.z0, (c[2] << 4) - Rooms.Z0), z1 = Math.min(s.z1, (c[2] << 4) + 15 - Rooms.Z0);
            int w = x1 - x0 + 1, l = z1 - z0 + 1, all = w * l * (s.y1 - s.y0 + 1);
            BlockPos.Mutable p = new BlockPos.Mutable();
            for (; c[3] < all && sets < SETS && looks < LOOKS; c[3]++, looks++) {
                int x = x0 + c[3] % w, z = z0 + c[3] / w % l, y = s.y0 + c[3] / (w * l);
                BlockState want = states[s.get(x, y, z)], is = this.world.getBlockState(p.set(this.x(x), Rooms.Y0 + y, Rooms.Z0 + z));
                if (is == want || !is.isAir() && is.getHardness(this.world, p) >= 0.0F || is.isOf(want.getBlock()) && is.contains(Properties.LIT) && is.with(Properties.LIT, want.get(Properties.LIT)) == want) {
                    // it is so already, or somebody has built there, or it is only the light of the door that has fallen on it
                    continue;
                }
                this.world.setBlockState(p.toImmutable(), want, Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
                sets++;
            }
            if (c[3] >= all) {
                this.todo.remove(c);
                if (this.todo.stream().noneMatch(o -> o[0] == c[0])) {
                    NbtCompound room = BedState.of(this.world.getServer()).room(this.plot);
                    room.putInt("opened", room.getInt("opened") | c[0]);
                    if (c[0] == Opened.WOOD) {
                        room.putBoolean("in_order", true);
                    }
                }
            }
        }
        return this.todo.isEmpty();
    }

    /** What can be gone on with, or null: its ground is there, and nothing is left to do beneath it. So a thing is always laid over what it lies over, whichever ground comes first. */
    private int[] next() {
        Set<Long> waits = new HashSet<>();
        for (int[] c : this.todo) {
            long column = ChunkPos.toLong(c[1], c[2]);
            if (!waits.contains(column)) {
                if (this.there.test(column)) {
                    return c;
                }
                waits.add(column);
            }
        }
        return null;
    }

    /** What of this room should be open by now and is not is laid open at once: nobody goes into a night that lacks a part of it. */
    static void finish(MinecraftServer server, int plot) {
        Map.Entry<UUID, Dreamer> host = Rooms.owner(server, plot);
        if (host != null) {
            now(server, plot, Opened.by(Bed.story(host.getValue()) + 1));
        }
    }

    /** For whoever stages a picture of a later night, and for the tests: all that a night has open is laid at once. */
    public static void now(MinecraftServer server, int plot, int places) {
        int lacks = places & ~open(server, plot);
        if (lacks != 0) {
            Openings o = new Openings(Rooms.world(server), plot, lacks);
            o.begin();
            for (int[] c : o.todo) {
                Rooms.world(server).getChunk(c[1], c[2]);
            }
            while (!o.tick()) {
                // (some thousands at a time)
            }
        }
    }
}
