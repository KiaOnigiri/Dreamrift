package com.windykindy49.dreamrift.deep;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.ChunkRegion;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.source.BiomeAccess;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.Blender;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.VerticalBlockSample;
import net.minecraft.world.gen.noise.NoiseConfig;

/** Lays the deep, chunk by chunk: the skin of the water, the ground of {@link DeepField}, what grows and lies on it, and the pieces of {@link DeepBuild}. */
public class DeepChunkGenerator extends ChunkGenerator {
    public static final Codec<DeepChunkGenerator> CODEC = RecordCodecBuilder.create(i -> i.group(BiomeSource.CODEC.fieldOf("biome_source").forGetter(g -> g.biomeSource)).apply(i, DeepChunkGenerator::new));

    public DeepChunkGenerator(BiomeSource source) {
        super(source);
    }

    @Override
    protected Codec<? extends ChunkGenerator> getCodec() {
        return CODEC;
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
        return Deep.HEIGHT;
    }

    @Override
    public int getSeaLevel() {
        return 0;
    }

    @Override
    public int getMinimumY() {
        return Deep.LOW;
    }

    @Override
    public int getHeight(int x, int z, Heightmap.Type type, HeightLimitView world, NoiseConfig noise) {
        return Deep.SURFACE;
    }

    @Override
    public VerticalBlockSample getColumnSample(int x, int z, HeightLimitView world, NoiseConfig noise) {
        return new VerticalBlockSample(Deep.LOW, new BlockState[0]);
    }

    @Override
    public void getDebugHudText(List<String> text, NoiseConfig noise, BlockPos pos) {
        text.add("Deep: " + Deep.depth(pos.getY()) + " m");
    }

    /** How far down the first oceans went, and those after them: whatever lies under this height was not there when they were laid. */
    private static final int ONCE = 0, THEN = -270;

    /** A stretch of an ocean that was laid when there were only three layers: the others are laid under it now, and what is over them stays as it was left. */
    static void deepen(ServerWorld world, WorldChunk chunk) {
        Ocean ocean = Deep.is(world) ? Ocean.at(chunk.getPos().getCenterX()) : null;
        if (ocean == null) {
            return;
        }
        int x0 = chunk.getPos().getStartX(), z0 = chunk.getPos().getStartZ();
        boolean bed = missing(chunk, ocean, x0, z0, Sleeper.LAYER), floor = bed && missing(chunk, ocean, x0, z0, Stillness.LAYER);
        int from = floor ? ONCE : THEN;
        if (bed || Side.missing(chunk, ocean)) {
            DeepBuild.Canvas all = over(chunk);
            fill(new DeepBuild.Canvas() {
                @Override
                public void lay(int x, int y, int z, BlockState state) {
                    if (y < from) {
                        all.lay(x, y, z, state);
                    }
                }

                @Override
                public BlockEntity entity(int x, int y, int z) {
                    return y < from ? all.entity(x, y, z) : null;
                }

                @Override
                public BlockState look(int x, int y, int z) {
                    return all.look(x, y, z);
                }
            }, ocean, x0, z0);
            chunk.setNeedsSaving(true);
        }
    }

    /** What has windows. */
    private static final java.util.Set<String> HOUSES = java.util.Set.of("pier", "house", "station", "office", "halt");

    /**
     * An ocean that was laid when there was nothing yet about the windows of its houses: it is put there now, once in every chunk, and only where everything is still as it was laid. What somebody has built,
     * broken or changed there stays as they left it.
     */
    static void dress(ServerWorld world, WorldChunk chunk) {
        Ocean ocean = Deep.is(world) ? Ocean.at(chunk.getPos().getCenterX()) : null;
        if (ocean == null || ocean.dressed || ocean.dressedIn.contains(chunk.getPos().toLong())) {
            return;
        }
        int x0 = chunk.getPos().getStartX(), z0 = chunk.getPos().getStartZ();
        if (ocean.pieces().stream().noneMatch(p -> HOUSES.contains(p.name()) && touches(p, ocean, x0, z0))) {
            return;
        }
        ocean.dressedIn.add(chunk.getPos().toLong());
        Ocean.dirty();
        java.util.Map<BlockPos, BlockState> was = laid(ocean, x0, z0, true), now = laid(ocean, x0, z0, false);
        DeepBuild.Canvas all = over(chunk);
        boolean some = false;
        for (java.util.Map.Entry<BlockPos, BlockState> e : now.entrySet()) {
            BlockState before = was.getOrDefault(e.getKey(), DeepBuild.WATER);
            if (before != e.getValue() && chunk.getBlockState(e.getKey()) == before) {
                all.lay(e.getKey().getX(), e.getKey().getY(), e.getKey().getZ(), e.getValue());
                some = true;
            }
        }
        if (some) {
            // (a coral that is set down in a world looks about for water, and the water of the deep is none to it: it is not to think of that)
            if (chunk.getBlockTickScheduler() instanceof net.minecraft.world.tick.ChunkTickScheduler<net.minecraft.block.Block> ticks) {
                ticks.removeTicksIf(t -> t.type() instanceof net.minecraft.block.DeadCoralFanBlock && now.get(t.pos()) != null);
            }
            chunk.setNeedsSaving(true);
        }
    }

    /** What the pieces of an ocean lay in one chunk, and nothing else: with something about their windows, or as at first. */
    static java.util.Map<BlockPos, BlockState> laid(Ocean ocean, int x0, int z0, boolean bare) {
        java.util.Map<BlockPos, BlockState> all = new java.util.HashMap<>();
        pieces(new DeepBuild.Canvas() {
            @Override
            public void lay(int x, int y, int z, BlockState state) {
                if (x >= x0 && x < x0 + 16 && z >= z0 && z < z0 + 16 && y >= Deep.LOW && y <= Deep.TOP) {
                    all.put(new BlockPos(x, y, z), state);
                }
            }

            @Override
            public BlockEntity entity(int x, int y, int z) {
                return null;
            }

            @Override
            public BlockState look(int x, int y, int z) {
                return all.getOrDefault(new BlockPos(x, y, z), DeepBuild.WATER);
            }
        }, ocean, x0, z0, bare);
        return all;
    }

    private static boolean touches(DeepBuild.Piece piece, Ocean ocean, int x0, int z0) {
        int ox = ocean.x(), oz = ocean.z();
        return piece.x1() + ox >= x0 && piece.x0() + ox < x0 + 16 && piece.z1() + oz >= z0 && piece.z0() + oz < z0 + 16;
    }

    /** Whether a layer that ought to be here has never been laid. */
    private static boolean missing(WorldChunk chunk, Ocean ocean, int x0, int z0, int layer) {
        boolean some = false;
        for (int i = 0; i < 4; i++) {
            int x = x0 + 3 + i % 2 * 9, z = z0 + 3 + i / 2 * 9;
            int[] g = DeepField.stands(ocean.seed, layer, x - ocean.x(), z - ocean.z());
            if (g != null) {
                if (!chunk.getBlockState(new BlockPos(x, Math.min(g[0] - 1, g[1] + 1), z)).isAir()) {
                    return false;
                }
                some = true;
            }
        }
        return some;
    }

    /** A chunk as a sheet to lay things on: what falls beyond it is let fall. */
    private static DeepBuild.Canvas over(Chunk chunk) {
        ChunkPos at = chunk.getPos();
        return new DeepBuild.Canvas() {
            @Override
            public void lay(int x, int y, int z, BlockState state) {
                if (x >> 4 != at.x || z >> 4 != at.z || y < Deep.LOW || y > Deep.TOP) {
                    return;
                }
                BlockPos pos = new BlockPos(x, y, z);
                if (chunk.getBlockState(pos).hasBlockEntity()) {
                    chunk.removeBlockEntity(pos);
                }
                chunk.setBlockState(pos, state, false);
                if (state.hasBlockEntity() && state.getBlock() instanceof BlockEntityProvider provider) {
                    BlockEntity entity = provider.createBlockEntity(pos, state);
                    if (entity != null) {
                        chunk.setBlockEntity(entity);
                    }
                }
            }

            @Override
            public BlockEntity entity(int x, int y, int z) {
                return x >> 4 != at.x || z >> 4 != at.z ? null : chunk.getBlockEntity(new BlockPos(x, y, z));
            }

            @Override
            public BlockState look(int x, int y, int z) {
                return x >> 4 != at.x || z >> 4 != at.z || y < Deep.LOW || y > Deep.TOP ? Blocks.AIR.getDefaultState() : chunk.getBlockState(new BlockPos(x, y, z));
            }
        };
    }

    @Override
    public CompletableFuture<Chunk> populateNoise(Executor executor, Blender blender, NoiseConfig noise, StructureAccessor structures, Chunk chunk) {
        return CompletableFuture.supplyAsync(() -> {
            fill(over(chunk), chunk.getPos().x, chunk.getPos().z);
            return chunk;
        }, executor);
    }

    public static void fill(DeepBuild.Canvas canvas, int cx, int cz) {
        int x0 = cx << 4, z0 = cz << 4;
        BlockState skin = DeepThings.SURFACE.getDefaultState();
        for (int x = x0; x < x0 + 16; x++) {
            for (int z = z0; z < z0 + 16; z++) {
                canvas.lay(x, Deep.SURFACE, z, skin);
            }
        }
        Ocean ocean = Ocean.at(x0 + 8);
        if (ocean == null) {
            return;
        }
        fill(canvas, ocean, x0, z0);
    }

    public static void fill(DeepBuild.Canvas canvas, Ocean ocean, int x0, int z0) {
        int ox = ocean.x(), oz = ocean.z();
        if (Side.near(x0 - ox, z0 - oz)) {
            Side.lay(canvas, ocean, x0, z0);
            pieces(canvas, ocean, x0, z0);
            return;
        }
        if (x0 + 16 - ox < -DeepField.REACH || x0 - ox > DeepField.REACH || z0 + 16 - oz < -DeepField.REACH || z0 - oz > DeepField.REACH) {
            return;
        }
        double[][] islets = DeepField.islets(ocean.seed);
        for (int x = x0; x < x0 + 16; x++) {
            for (int z = z0; z < z0 + 16; z++) {
                for (int layer = 0; layer < DeepField.GROUND.length; layer++) {
                    DeepBuild.ground(canvas, ocean.seed, layer, x, z, x - ox, z - oz);
                }
                White.ground(canvas, ocean.seed, x, z, x - ox, z - oz);
                Bed.column(canvas, ocean, x, z, x - ox, z - oz);
                DeepBuild.islets(canvas, ocean.seed, islets, x, z, x - ox, z - oz);
            }
        }
        Bed.hands(canvas, ocean, x0, z0);
        pieces(canvas, ocean, x0, z0);
    }

    /** For the pictures of the checks: houses as they were laid at first, with nothing about their windows. */
    static boolean bare;

    private static void pieces(DeepBuild.Canvas canvas, Ocean ocean, int x0, int z0) {
        pieces(canvas, ocean, x0, z0, bare);
    }

    private static void pieces(DeepBuild.Canvas canvas, Ocean ocean, int x0, int z0, boolean bare) {
        for (DeepBuild.Piece piece : ocean.pieces()) {
            if (touches(piece, ocean, x0, z0)) {
                piece.how().lay(new DeepBuild.Pen(canvas, ocean.x(), ocean.z(), bare));
            }
        }
    }
}
