package com.windykindy49.dreamrift.bed;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.windykindy49.dreamrift.bed.block.Mats;
import com.windykindy49.dreamrift.bed.room.Sheet;
import com.windykindy49.dreamrift.bed.room.Room;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.ChunkRegion;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.source.BiomeAccess;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.Blender;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.VerticalBlockSample;
import net.minecraft.world.gen.noise.NoiseConfig;

/**
 * Lays the rooms of the dreamers, a thousand blocks apart, each on the plot its owner has. What a room looks like is drawn in {@link Room},
 * once, off the main thread; a chunk only takes its piece of the drawing, so nobody waits for a room to be built.
 */
public final class RoomChunkGenerator extends ChunkGenerator {
    public static final Codec<RoomChunkGenerator> CODEC = RecordCodecBuilder.create(i -> i.group(BiomeSource.CODEC.fieldOf("biome_source").forGetter(g -> g.biomeSource))
        .apply(i, RoomChunkGenerator::new));
    /** What a room lacks at a spot of its drawing until somebody comes in: it is held here as the blocks of the game. */
    private static volatile BlockState[] states;

    public RoomChunkGenerator(BiomeSource source) {
        super(source);
    }

    /** The blocks the drawing speaks of, by their numbers. */
    public static BlockState[] states() {
        BlockState[] s = states;
        List<String> names = Room.sheet().names();
        if (s == null || s.length < names.size()) {
            s = new BlockState[names.size()];
            for (int i = 0; i < s.length; i++) {
                s[i] = Mats.state(names.get(i));
            }
            states = s;
        }
        return s;
    }

    /** What the room has at a place of its own measure, as it was drawn. */
    public static BlockState drawn(int x, int y, int z) {
        return states()[Room.sheet().get(x, y, z)];
    }

    @Override
    protected Codec<? extends ChunkGenerator> getCodec() {
        return CODEC;
    }

    @Override
    public CompletableFuture<Chunk> populateNoise(Executor executor, Blender blender, NoiseConfig noise, StructureAccessor structures, Chunk chunk) {
        return CompletableFuture.supplyAsync(() -> {
            lay(chunk);
            return chunk;
        }, executor);
    }

    private static void lay(Chunk chunk) {
        ChunkPos at = chunk.getPos();
        int plot = Math.floorDiv(at.getStartX(), Rooms.PLOT);
        int x0 = at.getStartX() - plot * Rooms.PLOT - Rooms.X0, z0 = at.getStartZ() - Rooms.Z0;
        if (plot < 0 || x0 + 15 < -Sheet.PAD || x0 >= Sheet.X - Sheet.PAD || z0 + 15 < -Sheet.PAD || z0 >= Sheet.Z - Sheet.PAD) {
            return;
        }
        BlockState[] what = states();
        Sheet sheet = Room.sheet();
        Heightmap floor = chunk.getHeightmap(Heightmap.Type.OCEAN_FLOOR_WG), top = chunk.getHeightmap(Heightmap.Type.WORLD_SURFACE_WG);
        BlockPos.Mutable p = new BlockPos.Mutable();
        for (int y = -Sheet.BELOW; y < Sheet.Y - Sheet.BELOW; y++) {
            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    int n = sheet.get(x0 + x, y, z0 + z);
                    if (n == 0) {
                        continue;
                    }
                    BlockState state = what[n];
                    p.set(at.getStartX() + x, Rooms.Y0 + y, at.getStartZ() + z);
                    chunk.setBlockState(p, state, false);
                    if (state.hasBlockEntity() && state.getBlock() instanceof BlockEntityProvider provider) {
                        BlockEntity entity = provider.createBlockEntity(p.toImmutable(), state);
                        if (entity != null) {
                            chunk.setBlockEntity(entity);
                        }
                    }
                    floor.trackUpdate(x, p.getY(), z, state);
                    top.trackUpdate(x, p.getY(), z, state);
                }
            }
        }
    }

    @Override
    public void carve(ChunkRegion region, long seed, NoiseConfig noise, BiomeAccess biomes, StructureAccessor structures, Chunk chunk, GenerationStep.Carver step) {
    }

    @Override
    public void buildSurface(ChunkRegion region, StructureAccessor structures, NoiseConfig noise, Chunk chunk) {
    }

    @Override
    public void populateEntities(ChunkRegion region) {
    }

    @Override
    public int getWorldHeight() {
        return 160;
    }

    @Override
    public int getSeaLevel() {
        return 0;
    }

    @Override
    public int getMinimumY() {
        return 0;
    }

    @Override
    public int getHeight(int x, int z, Heightmap.Type heightmap, HeightLimitView world, NoiseConfig noise) {
        return 0;
    }

    @Override
    public VerticalBlockSample getColumnSample(int x, int z, HeightLimitView world, NoiseConfig noise) {
        return new VerticalBlockSample(0, new BlockState[]{Blocks.AIR.getDefaultState()});
    }

    @Override
    public void getDebugHudText(List<String> text, NoiseConfig noise, BlockPos pos) {
    }

}
