package com.windykindy49.dreamrift.plane;

import com.windykindy49.dreamrift.block.PlaneThings;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;

/**
 * What the plane keeps out of sight: threads of light that lead off an island to an islet with a cache, and are neither seen nor
 * walked on until the light of a moon lantern falls on them. They stay shown for ten seconds after the lantern has gone.
 */
public final class Hidden {
    public static final int REACH = 10, SHOWN = 200;

    /** One hidden way: the thread, cell by cell from the island outwards, the islet it ends in, and the cache in the islet's middle. */
    public record Trail(PlaneField.Island island, List<BlockPos> thread, List<BlockPos> islet, BlockPos cache, BlockPos foot) {
    }

    /** One block the generator puts down. */
    public record Put(int x, int y, int z, BlockState state) {
    }

    private static final Map<PlaneField.Island, Optional<Trail>> KNOWN = new ConcurrentHashMap<>();
    private static volatile long KNOWN_FOR;

    private Hidden() {
    }

    /** The light of a moon lantern falls about this player. Returns how many hidden things it showed that were not shown before. */
    public static int light(ServerPlayerEntity holder) {
        ServerWorld world = holder.getServerWorld();
        int shown = 0;
        BlockPos at = holder.getBlockPos();
        for (BlockPos p : BlockPos.iterate(at.add(-REACH, -3, -REACH), at.add(REACH, 2, REACH))) {
            BlockState state = world.getBlockState(p);
            if (state.getBlock() instanceof PlaneThings.Hides) {
                if (!state.get(PlaneThings.REVEALED)) {
                    world.setBlockState(p, state.with(PlaneThings.REVEALED, true), 3);
                    shown++;
                }
                world.scheduleBlockTick(p.toImmutable(), state.getBlock(), SHOWN);
            }
        }
        if (shown > 0) {
            world.playSound(null, at, ModSounds.LANTERN_REVEAL, SoundCategory.PLAYERS, 0.8F, 1.0F);
            Sonnik.learn(holder, "moon_lantern");
        }
        return shown;
    }

    /** The hidden way that leads off an island, or null: one island in three has one. */
    public static Trail trail(PlaneField.Island island) {
        if (KNOWN_FOR != PlaneField.salt) {
            KNOWN.clear();
            KNOWN_FOR = PlaneField.salt;
        }
        return KNOWN.computeIfAbsent(island, k -> Optional.ofNullable(think(island))).orElse(null);
    }

    private static boolean clear(PlaneField.Island own, int x, int z, int margin, boolean ownToo) {
        for (int dz = -margin; dz <= margin; dz++) {
            for (int dx = -margin; dx <= margin; dx++) {
                if (PlaneField.stream(x + dx, z + dz)) {
                    return false;
                }
            }
        }
        for (PlaneField.Island other : PlaneField.islands(x - margin - 1, z - margin - 1, x + margin + 1, z + margin + 1)) {
            if (other.equals(own) && !ownToo) {
                continue;
            }
            for (int dz = -margin; dz <= margin; dz++) {
                for (int dx = -margin; dx <= margin; dx++) {
                    if (other.covers(x + dx, z + dz)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private static Trail think(PlaneField.Island island) {
        long h = PlaneField.hash(island.seed() + 17, island.x(), island.z());
        if (island.kind() == PlaneField.SHOP || island.kind() == PlaneField.MAZE || Math.floorMod(h, 3L) != 0) {
            return null;
        }
        int level = PlaneField.level(island), len = 7 + (int)(h >> 8 & 3);
        for (int turn = 0; turn < 4; turn++) {
            int dir = (int)((h >> 4 & 3) + turn) & 3;
            int dx = dir == 0 ? 1 : dir == 1 ? -1 : 0, dz = dir == 2 ? 1 : dir == 3 ? -1 : 0;
            // out from the middle to the first cell the island does not cover
            int start = 1;
            while (start < island.radius() + 4 && island.covers(island.x() + dx * start, island.z() + dz * start)) {
                start++;
            }
            BlockPos foot = new BlockPos(island.x() + dx * (start - 1), level, island.z() + dz * (start - 1));
            // the island's own ground has to be there to step off from, not a stream that laps over its rim
            if (PlaneField.stream(foot.getX(), foot.getZ()) || PlaneField.stream(foot.getX() - dx, foot.getZ() - dz)) {
                continue;
            }
            List<BlockPos> thread = new ArrayList<>(), islet = new ArrayList<>();
            boolean fits = true;
            for (int a = start; a < start + len && fits; a++) {
                int x = island.x() + dx * a, z = island.z() + dz * a;
                fits = clear(island, x, z, 2, false) && !PlaneField.stream(x, z);
                thread.add(new BlockPos(x, level, z));
            }
            int mx = island.x() + dx * (start + len + 1), mz = island.z() + dz * (start + len + 1);
            fits = fits && clear(island, mx, mz, 3, true);
            if (!fits) {
                continue;
            }
            for (int oz = -1; oz <= 1; oz++) {
                for (int ox = -1; ox <= 1; ox++) {
                    islet.add(new BlockPos(mx + ox, level, mz + oz));
                }
            }
            return new Trail(island, thread, islet, new BlockPos(mx, level, mz), foot);
        }
        return null;
    }

    /** What the hidden ways put into a chunk. */
    public static List<Put> blocks(int chunkX, int chunkZ) {
        List<Put> out = new ArrayList<>();
        int x0 = chunkX << 4, z0 = chunkZ << 4;
        BlockState air = Blocks.AIR.getDefaultState();
        for (PlaneField.Island island : PlaneField.islands(x0 - 20, z0 - 20, x0 + 35, z0 + 35)) {
            Trail t = trail(island);
            if (t == null) {
                continue;
            }
            for (BlockPos p : t.thread()) {
                add(out, chunkX, chunkZ, p, ModBlocks.HIDDEN_GLAZE.getDefaultState());
            }
            for (BlockPos p : t.islet()) {
                add(out, chunkX, chunkZ, p, p.equals(t.cache()) ? ModBlocks.PLANE_CACHE.getDefaultState() : ModBlocks.DREAMSTONE.getDefaultState());
                add(out, chunkX, chunkZ, p.down(), ModBlocks.DREAMSTONE.getDefaultState());
                // under it: a root of stone with a crystal at its tip in the middle, cloud caught under two of its corners
                int ox = p.getX() - t.cache().getX(), oz = p.getZ() - t.cache().getZ();
                if (ox == 0 && oz == 0) {
                    add(out, chunkX, chunkZ, p.down(2), ModBlocks.DREAMSTONE.getDefaultState());
                    add(out, chunkX, chunkZ, p.down(3), Blocks.AMETHYST_CLUSTER.getDefaultState().with(net.minecraft.state.property.Properties.FACING, net.minecraft.util.math.Direction.DOWN));
                } else if (ox * oz != 0 && (ox == oz) == ((island.seed() & 1) == 0)) {
                    add(out, chunkX, chunkZ, p.down(2), ModBlocks.CLOUD_WOOL.getDefaultState());
                }
            }
            // nothing of the island's stands in the way of stepping off it
            int dx = Integer.signum(t.thread().get(0).getX() - t.foot().getX()), dz = Integer.signum(t.thread().get(0).getZ() - t.foot().getZ());
            for (int back = 0; back <= 1; back++) {
                BlockPos way = t.foot().add(-dx * back, 0, -dz * back);
                // (but a door of a riddle is no hindrance, and is not cleared away: one steps off the island through it)
                if (Riddles.stands(island) && Riddles.doorAt(island, way.getX(), way.getZ())) {
                    continue;
                }
                for (int up = 1; up <= 3; up++) {
                    add(out, chunkX, chunkZ, way.up(up), air);
                }
            }
        }
        return out;
    }

    private static void add(List<Put> out, int chunkX, int chunkZ, BlockPos p, BlockState state) {
        if (p.getX() >> 4 == chunkX && p.getZ() >> 4 == chunkZ) {
            out.add(new Put(p.getX(), p.getY(), p.getZ(), state));
        }
    }
}
