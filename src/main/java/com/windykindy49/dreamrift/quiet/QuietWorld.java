package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.Dreamrift;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/**
 * The world a watch is kept in. There is nothing in it but islands, each of them cut out of the waking world a moment ago and laid where no other lies; when the
 * watch is over its island is let go of, and nothing of it is ever written down. While nobody watches it holds no chunks and does nothing.
 */
public final class QuietWorld {
    public static final RegistryKey<World> WORLD = RegistryKey.of(RegistryKeys.WORLD, Dreamrift.id("quiet"));
    /** It is always the middle of the night there; what the clock in the sky says is told to those who are there. */
    public static final long MIDNIGHT = 18000L;
    /** The islands lie so far apart, one after another along x, and the one who sleeps always at about this height. */
    static final int APART = 1024, LEVEL = 64;
    private static final int PLACES = 4096;
    private static int next;
    /** After which island each chunk is laid. Read by the threads that make chunks. */
    private static final Map<Long, Island> GROUND = new ConcurrentHashMap<>();

    private QuietWorld() {
    }

    public static boolean is(World world) {
        return world != null && world.getRegistryKey() == WORLD;
    }

    public static ServerWorld world(MinecraftServer server) {
        return server.getWorld(WORLD);
    }

    /** A place for one more island: never one where another has been of late. */
    static int place() {
        next = (next + 1) % PLACES;
        return next;
    }

    /** At which place something lies there. */
    public static int placeAt(double x) {
        return Math.floorDiv(MathHelper.floor(x) + APART / 2, APART);
    }

    static void ground(Island island, Iterable<ChunkPos> where) {
        where.forEach(c -> GROUND.put(c.toLong(), island));
    }

    static void lift(Island island) {
        GROUND.values().removeIf(i -> i == island);
    }

    static Island groundOf(ChunkPos chunk) {
        return GROUND.get(chunk.toLong());
    }

    /** Whether there is, or may be, anything there: water does not run off the rim of an island into nothing. */
    public static boolean holds(BlockPos pos) {
        Island island = GROUND.get(ChunkPos.toLong(pos));
        return island != null && island.holds(pos);
    }

    static void forget() {
        GROUND.clear();
        next = 0;
    }
}
