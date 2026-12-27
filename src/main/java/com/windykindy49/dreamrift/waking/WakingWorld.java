package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.Dreamrift;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.world.ThreadedAnvilChunkStorage;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;

/**
 * The world a false morning happens in. It is made like the upper world to the last figure, and it is empty: whatever stands in it was laid out
 * a moment ago after somebody's home, and nothing of it is ever written down. While nobody dreams here it holds no chunks and does nothing.
 */
public final class WakingWorld {
    public static final RegistryKey<World> WORLD = RegistryKey.of(RegistryKeys.WORLD, Dreamrift.id("waking"));
    /** The time of day as the creatures of this world reckon it: the morning somebody is having. */
    public static volatile long time = 1000L;
    /** How far apart along x two homes are laid that would otherwise lie on the same spot. */
    public static final int APART = 65536;

    private WakingWorld() {
    }

    public static boolean is(World world) {
        return world != null && world.getRegistryKey() == WORLD;
    }

    /** A world that stands for as long as somebody dreams it: this one, or the island of a watch by night. Nothing of either is written down, no gate leads out of them, nothing done there counts, and their weather and time are their own. */
    public static boolean passing(World world) {
        return is(world) || com.windykindy49.dreamrift.quiet.QuietWorld.is(world);
    }

    /** What time of day the creatures of such a world take it to be. */
    public static long hour(World world) {
        return is(world) ? time : com.windykindy49.dreamrift.quiet.QuietWorld.MIDNIGHT;
    }

    public static ServerWorld world(MinecraftServer server) {
        return server.getWorld(WORLD);
    }

    /** Whether nothing at all is left there of an earlier morning, not even a chunk on its way out: only then can another be laid on the same spot. */
    static boolean clear(ServerWorld world, ChunkPos middle, int radius) {
        ThreadedAnvilChunkStorage kept = world.getChunkManager().threadedAnvilChunkStorage;
        LongSet there = new LongOpenHashSet(kept.currentChunkHolders.keySet());
        there.addAll(kept.chunksToUnload.keySet());
        int wide = radius + 12;
        for (long at : there) {
            if (Math.abs(ChunkPos.getPackedX(at) - middle.x) <= wide && Math.abs(ChunkPos.getPackedZ(at) - middle.z) <= wide) {
                return false;
            }
        }
        return true;
    }
}
