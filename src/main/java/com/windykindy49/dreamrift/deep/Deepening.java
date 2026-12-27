package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.Dreamrift;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongList;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.network.packet.s2c.play.ChunkDataS2CPacket;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.light.LightingProvider;

/**
 * Oceans that were begun when there was less under them. What a stretch of one lacks is reckoned out aside when that stretch comes up, and put under it, all at once, at the end of a tick, a little in each.
 * It must not be laid block by block while the chunk is only just coming up: there are blocks that look about themselves when they are set down (rails, for one), over the edge into the chunk beside it, and
 * that one cannot come up before this one has: the server would wait for ever.
 */
final class Deepening {
    /** For so long of a tick, in nanoseconds, it may go on with that; and so near to where something is missing nobody comes before it is there. */
    private static final long MOST = 4_000_000L;
    private static final int NEAR = 48;
    private static final Map<Long, Work> WORK = new LinkedHashMap<>();
    /** Stretches whose houses may have been laid when there was nothing yet about their windows. */
    private static final LongLinkedOpenHashSet PLAIN = new LongLinkedOpenHashSet();

    private Deepening() {
    }

    /** What lies under a height in one chunk: its sections, from the lowest up (null where there is nothing), the things in them that remember something, and where something shines. */
    record Under(ChunkSection[] sections, List<BlockEntity> entities, LongList lights) {
    }

    private record Work(Ocean ocean, int from, CompletableFuture<Under> under) {
    }

    static void init() {
        ServerChunkEvents.CHUNK_LOAD.register(Deepening::comesUp);
        ServerTickEvents.END_SERVER_TICK.register(Deepening::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            WORK.clear();
            PLAIN.clear();
        });
    }

    private static void comesUp(ServerWorld world, WorldChunk chunk) {
        Ocean ocean = Deep.is(world) ? Ocean.at(chunk.getPos().getCenterX()) : null;
        int from = ocean == null ? Deep.LOW : DeepChunkGenerator.missing(chunk, ocean);
        if (from > Deep.LOW) {
            begin(world, chunk.getPos(), ocean, from);
        }
        if (ocean != null && !ocean.dressed && !ocean.dressedIn.contains(chunk.getPos().toLong())) {
            PLAIN.add(chunk.getPos().toLong());
        }
    }

    /** Whatever is under this height in that chunk is reckoned out, on another thread. */
    static void begin(ServerWorld world, ChunkPos at, Ocean ocean, int from) {
        Registry<Biome> biomes = world.getRegistryManager().get(RegistryKeys.BIOME);
        WORK.computeIfAbsent(at.toLong(), k -> new Work(ocean, from, CompletableFuture.supplyAsync(() -> reckon(ocean, at, from, biomes), Util.getMainWorkerExecutor())));
    }

    /** How many stretches are not whole yet. */
    static int left() {
        return WORK.size();
    }

    private static Under reckon(Ocean ocean, ChunkPos at, int from, Registry<Biome> biomes) {
        ChunkSection[] sections = new ChunkSection[(from - Deep.LOW + 15) / 16];
        Map<BlockPos, BlockEntity> entities = new HashMap<>();
        DeepChunkGenerator.fill(new DeepBuild.Canvas() {
            private boolean out(int x, int y, int z) {
                return x >> 4 != at.x || z >> 4 != at.z || y < Deep.LOW || y >= from;
            }

            @Override
            public void lay(int x, int y, int z, BlockState state) {
                if (this.out(x, y, z)) {
                    return;
                }
                int i = y - Deep.LOW >> 4;
                if (sections[i] == null) {
                    sections[i] = new ChunkSection(biomes);
                }
                BlockState was = sections[i].setBlockState(x & 15, y - Deep.LOW & 15, z & 15, state, false);
                if (was.hasBlockEntity()) {
                    entities.remove(new BlockPos(x, y, z));
                }
                if (state.hasBlockEntity() && state.getBlock() instanceof BlockEntityProvider provider) {
                    BlockPos pos = new BlockPos(x, y, z);
                    BlockEntity entity = provider.createBlockEntity(pos, state);
                    if (entity != null) {
                        entities.put(pos, entity);
                    }
                }
            }

            @Override
            public BlockEntity entity(int x, int y, int z) {
                return this.out(x, y, z) ? null : entities.get(new BlockPos(x, y, z));
            }

            @Override
            public BlockState look(int x, int y, int z) {
                ChunkSection s = this.out(x, y, z) ? null : sections[y - Deep.LOW >> 4];
                return s == null ? DeepBuild.WATER : s.getBlockState(x & 15, y - Deep.LOW & 15, z & 15);
            }
        }, ocean, at.getStartX(), at.getStartZ());
        LongList lights = new LongArrayList();
        for (int i = 0; i < sections.length; i++) {
            if (sections[i] != null && sections[i].hasAny(s -> s.getLuminance() > 0)) {
                for (int k = 0; k < 4096; k++) {
                    if (sections[i].getBlockState(k & 15, k >> 8, k >> 4 & 15).getLuminance() > 0) {
                        lights.add(BlockPos.asLong(at.getStartX() + (k & 15), Deep.LOW + (i << 4) + (k >> 8), at.getStartZ() + (k >> 4 & 15)));
                    }
                }
            }
        }
        return new Under(sections, new ArrayList<>(entities.values()), lights);
    }

    private static void tick(MinecraftServer server) {
        ServerWorld deep = WORK.isEmpty() && PLAIN.isEmpty() ? null : Deep.world(server);
        if (deep == null) {
            return;
        }
        long begun = System.nanoTime();
        // nobody comes down to a place that is not there yet: for them it is made ready here and now
        for (ServerPlayerEntity p : deep.getPlayers()) {
            ChunkPos at = p.getChunkPos();
            for (int i = 0; i < 9; i++) {
                ChunkPos by = new ChunkPos(at.x + i % 3 - 1, at.z + i / 3 - 1);
                Work w = WORK.get(by.toLong());
                if (w != null && p.getY() < w.from + NEAR) {
                    WORK.remove(by.toLong());
                    put(deep, by, w, true);
                }
            }
        }
        for (Iterator<Map.Entry<Long, Work>> all = WORK.entrySet().iterator(); all.hasNext() && System.nanoTime() - begun < MOST;) {
            Map.Entry<Long, Work> e = all.next();
            if (e.getValue().under.isDone()) {
                all.remove();
                put(deep, new ChunkPos(e.getKey()), e.getValue(), false);
            }
        }
        while (!PLAIN.isEmpty() && System.nanoTime() - begun < MOST) {
            ChunkPos at = new ChunkPos(PLAIN.removeFirstLong());
            WorldChunk chunk = deep.getChunkManager().getWorldChunk(at.x, at.z);
            if (chunk != null) {
                DeepChunkGenerator.dress(deep, chunk);
            }
        }
    }

    private static void put(ServerWorld world, ChunkPos at, Work w, boolean now) {
        // (it may have gone down again meanwhile: the next time it comes up it lacks the same, and it is begun anew)
        WorldChunk chunk = world.getChunkManager().getWorldChunk(at.x, at.z);
        if (chunk == null) {
            return;
        }
        try {
            put(world, chunk, now && !w.under.isDone() ? reckon(w.ocean, at, w.from, world.getRegistryManager().get(RegistryKeys.BIOME)) : w.under.join());
        } catch (CompletionException | IllegalStateException e) {
            Dreamrift.LOG.error("What lies under an older ocean at {} could not be laid", at, e);
        }
    }

    /** Puts under a chunk what it lacks. Where somebody has set down something of their own meanwhile, that stays. */
    static void put(ServerWorld world, WorldChunk chunk, Under under) {
        ChunkSection[] all = chunk.getSectionArray();
        LightingProvider light = world.getChunkManager().getLightingProvider();
        for (int i = 0; i < under.sections.length; i++) {
            ChunkSection mine = under.sections[i], there = all[i];
            if (mine == null || mine.isEmpty()) {
                continue;
            }
            if (there.isEmpty()) {
                all[i] = new ChunkSection(mine.getBlockStateContainer(), there.getBiomeContainer());
            } else {
                for (int k = 0; k < 4096; k++) {
                    int x = k & 15, y = k >> 8, z = k >> 4 & 15;
                    BlockState s = mine.getBlockState(x, y, z);
                    if (s != DeepBuild.WATER && there.getBlockState(x, y, z).isOf(Blocks.AIR)) {
                        there.setBlockState(x, y, z, s);
                    }
                }
            }
            light.setSectionStatus(ChunkSectionPos.from(chunk.getPos(), chunk.sectionIndexToCoord(i)), false);
        }
        for (BlockEntity e : under.entities) {
            if (chunk.getBlockState(e.getPos()) == e.getCachedState() && chunk.getBlockEntity(e.getPos(), WorldChunk.CreationType.CHECK) == null) {
                chunk.addBlockEntity(e);
            }
        }
        // (it was dark there: only what shines has to be told to the light)
        under.lights.forEach(b -> light.checkBlock(BlockPos.fromLong(b)));
        chunk.setNeedsSaving(true);
        List<ServerPlayerEntity> near = world.getChunkManager().threadedAnvilChunkStorage.getPlayersWatchingChunk(chunk.getPos());
        if (!near.isEmpty()) {
            ChunkDataS2CPacket packet = new ChunkDataS2CPacket(chunk, light, null, null);
            near.forEach(p -> p.networkHandler.sendPacket(packet));
        }
    }

    /** For the checks: here and now, whatever this chunk lacks. */
    static void now(ServerWorld world, WorldChunk chunk) {
        Ocean ocean = Ocean.at(chunk.getPos().getCenterX());
        int from = DeepChunkGenerator.missing(chunk, ocean);
        if (from > Deep.LOW) {
            put(world, chunk, reckon(ocean, chunk.getPos(), from, world.getRegistryManager().get(RegistryKeys.BIOME)));
        }
    }
}
