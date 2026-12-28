package com.windykindy49.dreamrift.plane;

import com.windykindy49.dreamrift.block.PlaneBlocks.Glaze;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.windykindy49.dreamrift.registry.ModBlocks;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.Random;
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
 * Lays the common plane: nothing but void, the streams of dense light that run through it, and the islands that lie against them.
 * Where everything is comes from {@link PlaneField}; this only puts the blocks down.
 */
public class PlaneChunkGenerator extends ChunkGenerator {
    public static final Codec<PlaneChunkGenerator> CODEC = RecordCodecBuilder.create(i -> i.group(BiomeSource.CODEC.fieldOf("biome_source").forGetter(g -> g.biomeSource))
        .apply(i, PlaneChunkGenerator::new));

    public PlaneChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> getCodec() {
        return CODEC;
    }

    @Override
    public void carve(ChunkRegion chunkRegion, long seed, NoiseConfig noiseConfig, BiomeAccess biomeAccess, StructureAccessor structureAccessor, Chunk chunk, GenerationStep.Carver carverStep) {
    }

    @Override
    public void buildSurface(ChunkRegion region, StructureAccessor structures, NoiseConfig noiseConfig, Chunk chunk) {
    }

    @Override
    public void populateEntities(ChunkRegion region) {
    }

    @Override
    public int getWorldHeight() {
        return 256;
    }

    @Override
    public int getSeaLevel() {
        return 0;
    }

    @Override
    public int getMinimumY() {
        return 0;
    }

    /** Where the plane is laid: a chunk as it is made, or a sheet to look at. Only what falls to it is kept. */
    public interface Canvas extends com.windykindy49.dreamrift.world.Build.Canvas {
        /** Whether a spot is this canvas's to fill and nothing is there yet. */
        boolean free(int x, int y, int z);
    }

    /** A chunk as a canvas. Everything the generator puts down goes through here, so a chunk and its neighbour always agree. */
    private static Canvas over(Chunk chunk) {
        ChunkPos at = chunk.getPos();
        return new Canvas() {
            @Override
            public void lay(int x, int y, int z, BlockState given) {
                if (x >> 4 != at.x || z >> 4 != at.z || y < chunk.getBottomY() || y >= chunk.getTopY()) {
                    return;
                }
                BlockState state = Glaze.aligned(given, x, z);
                BlockPos pos = new BlockPos(x, y, z);
                chunk.setBlockState(pos, state, false);
                if (state.hasBlockEntity() && state.getBlock() instanceof net.minecraft.block.BlockEntityProvider provider) {
                    net.minecraft.block.entity.BlockEntity entity = provider.createBlockEntity(pos, state);
                    if (entity != null) {
                        chunk.setBlockEntity(entity);
                    }
                }
                chunk.getHeightmap(Heightmap.Type.OCEAN_FLOOR_WG).trackUpdate(x & 15, y, z & 15, state);
                chunk.getHeightmap(Heightmap.Type.WORLD_SURFACE_WG).trackUpdate(x & 15, y, z & 15, state);
            }

            @Override
            public boolean free(int x, int y, int z) {
                return x >> 4 == at.x && z >> 4 == at.z && chunk.getBlockState(new BlockPos(x, y, z)).isAir();
            }
        };
    }

    @Override
    public CompletableFuture<Chunk> populateNoise(Executor executor, Blender blender, NoiseConfig noiseConfig, StructureAccessor structureAccessor, Chunk chunk) {
        fill(over(chunk), chunk.getPos().x, chunk.getPos().z);
        return CompletableFuture.completedFuture(chunk);
    }

    /** Lays one chunk's worth of the plane onto a canvas. It reads nothing but the plane's own number, so it can be asked for any chunk at any time. */
    public static void fill(Canvas chunk, int chunkX, int chunkZ) {
        ChunkPos at = new ChunkPos(chunkX, chunkZ);
        int x0 = at.getStartX(), z0 = at.getStartZ();
        List<PlaneField.Island> islands = PlaneField.islands(x0, z0, x0 + 15, z0 + 15);
        BlockState stone = ModBlocks.DREAMSTONE.getDefaultState(), wool = ModBlocks.CLOUD_WOOL.getDefaultState();
        for (int z = z0; z < z0 + 16; z++) {
            for (int x = x0; x < x0 + 16; x++) {
                boolean stream = PlaneField.stream(x, z);
                boolean land = false;
                for (PlaneField.Island i : islands) {
                    int depth = i.covers(x, z) ? i.depth(x, z) : 0;
                    if (depth > 0) {
                        // every island lies level, at its own height
                        int level = PlaneField.level(i);
                        land = true;
                        boolean bears = false;
                        for (int d = stream ? 1 : 0; d < depth; d++) {
                            boolean lowest = d == depth - 1;
                            // onirite grows on the underside of far islands, a crystal or two near the middle
                            boolean ore = lowest && i.onirite() && depth >= 4 && (PlaneField.hash(i.seed() + 5, x, z) & 31) == 0 && Math.abs(x - i.x()) + Math.abs(z - i.z()) <= i.radius() / 2 + 1;
                            bears |= ore;
                            // a seam of pale stone runs through every island two blocks down, and shows at its sides
                            boolean seam = d == 2 && depth >= 4 && (PlaneField.hash(i.seed() + 31, x >> 1, z >> 1) & 7) != 0;
                            lay(chunk, x, level - d, z, ore ? ModBlocks.ONIRITE_ORE.getDefaultState() : seam ? Blocks.CALCITE.getDefaultState() : d == 0 ? floor(i, x, z) : stone);
                        }
                        // under it the island is not smooth: here and there the stone hangs down in a spire, with a crystal at its tip
                        int hangs = bears ? 0 : hangs(i, x, z);
                        for (int d = depth; d < depth + hangs; d++) {
                            lay(chunk, x, level - d, z, stone);
                        }
                        if (hangs >= 3 && (PlaneField.hash(i.seed() + 79, x, z) & 1) == 0) {
                            lay(chunk, x, level - depth - hangs, z, Blocks.AMETHYST_CLUSTER.getDefaultState().with(net.minecraft.block.AmethystClusterBlock.FACING, net.minecraft.util.math.Direction.DOWN));
                        }
                    }
                }
                if (stream) {
                    int level = PlaneField.level(x, z);
                    lay(chunk, x, level, z, Glaze.running(x, z));
                    if (PlaneField.relief) {
                        // where the stream steps down to a neighbour by more than a block, it falls: the light goes down the step as a curtain, and no gap shows under it
                        int low = Math.min(Math.min(streamLevel(x + 1, z, level), streamLevel(x - 1, z, level)), Math.min(streamLevel(x, z + 1, level), streamLevel(x, z - 1, level)));
                        for (int y = level - 1; y > low; y--) {
                            lay(chunk, x, y, z, Glaze.falling(x, z));
                        }
                    }
                    // where the stream is torn, its end is frayed: threads of its light hang from the brink
                    int threads = PlaneField.torn ? threads(x, z) : 0;
                    for (int d = 1; d <= threads; d++) {
                        lay(chunk, x, level - d, z, Glaze.falling(x, z));
                    }
                } else if (!land) {
                    // a fringe of cloud under the rim of an island, to fall into
                    for (PlaneField.Island i : islands) {
                        double dx = x - i.x(), dz = z - i.z(), far = Math.sqrt(dx * dx + dz * dz), rim = i.reach(dx, dz);
                        int level = PlaneField.level(i);
                        if (far > rim && far <= rim + 1.7 && (PlaneField.hash(i.seed() + 9, x, z) & 3) != 0) {
                            lay(chunk, x, level - 1, z, wool);
                            // and here and there a wisp of it trails lower
                            long wisp = PlaneField.hash(i.seed() + 13, x, z);
                            if ((wisp & 7) == 0) {
                                lay(chunk, x, level - 2, z, wool);
                                if ((wisp & 8) != 0) {
                                    lay(chunk, x, level - 3, z, wool);
                                }
                            }
                            break;
                        }
                    }
                }
            }
        }
        for (PlaneField.Island i : islands) {
            furnish(chunk, i);
            // small things lie about on most islands; on a grove they are seen to with its trees, and a maze, a riddle and a ruin are left as they are
            if (i.kind() != PlaneField.GROVE && i.kind() != PlaneField.MAZE && i.kind() != PlaneField.RIDDLE && i.kind() != PlaneField.RUIN) {
                java.util.Set<Long> taken = new java.util.HashSet<>();
                Sights.of(i).each((p, state) -> {
                    if (p.getY() >= -1 && p.getY() <= 2 && !state.isAir()) {
                        taken.add(BlockPos.asLong(i.x() + p.getX(), 0, i.z() + p.getZ()));
                    }
                });
                trinkets(chunk, i, taken);
            }
        }
        // the quiet backwaters: a ring of moon-glass posts stands in the still water, clear of where the stream runs through
        for (PlaneField.Backwater pool : PlaneField.backwaters(x0 - 12, z0 - 12, x0 + 27, z0 + 27)) {
            long h = PlaneField.hash(PlaneField.salt + 613, pool.x(), pool.z());
            double turn = (h >>> 8 & 255) / 255.0 * Math.PI / 5.0;
            int level = PlaneField.level(pool);
            for (int n = 0; n < 10; n++) {
                double a = turn + n * Math.PI / 5.0;
                int x = pool.x() + (int)Math.round(Math.cos(a) * (pool.radius() - 1.5)), z = pool.z() + (int)Math.round(Math.sin(a) * (pool.radius() - 1.5));
                if (!pool.covers(x + 0.5, z + 0.5) || PlaneField.channel(x, z, 1.5) || !PlaneField.islands(x - 1, z - 1, x + 1, z + 1).stream().allMatch(i -> !i.covers(x, z))) {
                    continue;
                }
                // each post: a foot of pale stone, moon glass on it, and on every other one a rod of light; so the ring is seen from far off
                lay(chunk, x, level + 1, z, n % 2 == 0 ? Blocks.CHISELED_QUARTZ_BLOCK.getDefaultState() : ModBlocks.DREAMSTONE.getDefaultState());
                lay(chunk, x, level + 2, z, ModBlocks.MOON_GLASS.getDefaultState());
                if (n % 2 == 0) {
                    lay(chunk, x, level + 3, z, Blocks.END_ROD.getDefaultState());
                }
            }
            // and in the middle of the still water, the board where the runs of bottled dreams are told
            lay(chunk, pool.x(), level + 1, pool.z(), ModBlocks.TRIAL_BOARD.getDefaultState());
        }
        // the islets that hang off the ways, over the plane and under it
        Islets.fill(chunk, chunkX, chunkZ);
        // what stands by the wayside, on ledges at the side of the streams
        Waysides.fill(chunk, chunkX, chunkZ);
        // the rapids: stones in the stream, the gates and the chest at the foot
        for (Rapids.Placed p : Rapids.blocks(at.x, at.z)) {
            lay(chunk, p.x(), p.y(), p.z(), p.state());
        }
        // the first dream, far up where the streams begin, and the last pier across from it
        for (Hidden.Put p : FirstDream.blocks(at.x, at.z)) {
            lay(chunk, p.x(), p.y(), p.z(), p.state());
        }
        // the threshold of a nest of the Eater, in the upper reaches
        for (Hidden.Put p : Nest.blocks(at.x, at.z)) {
            lay(chunk, p.x(), p.y(), p.z(), p.state());
        }
        // and what only a moon lantern shows
        for (Hidden.Put p : Hidden.blocks(at.x, at.z)) {
            lay(chunk, p.x(), p.y(), p.z(), p.state());
        }
    }

    /**
     * What the ground of an island is at a column. Where the plane has its relief no two islands have quite the same ground: one is
     * plain dreamstone, one is flecked with pale stone, one has a pale ring worn into it, one has paths of pale stone from its middle
     * to its rim, one is pale all down one side, and one has crystal in its ground. A grove, a ruin, a maze, an island of riddles,
     * a mirror lake and a shoal keep their own ground.
     */
    public static BlockState floor(PlaneField.Island i, int x, int z) {
        BlockState stone = ModBlocks.DREAMSTONE.getDefaultState(), pale = Blocks.CALCITE.getDefaultState();
        if (!PlaneField.relief || i.kind() == PlaneField.GROVE || i.kind() == PlaneField.RUIN || i.kind() == PlaneField.MAZE || i.kind() == PlaneField.RIDDLE
            || i.kind() == PlaneField.LAKE || i.kind() == PlaneField.SHOAL) {
            return stone;
        }
        long seed = i.seed() ^ 0x666C6F6F72L, h = PlaneField.hash(seed, x, z);
        int style = (int)Math.floorMod(PlaneField.hash(seed, 3, 7), 100L);
        double dx = x - i.x(), dz = z - i.z(), far = Math.sqrt(dx * dx + dz * dz), reach = far < 0.5 ? i.radius() : i.reach(dx, dz), part = far / Math.max(1.0, reach);
        if (style < 38) {
            return stone;
        } else if (style < 53) {
            // flecked
            return (h & 15) == 0 ? pale : stone;
        } else if (style < 66) {
            // a ring worn pale, broken here and there
            return part > 0.5 && far - reach * 0.5 < 1.2 && (h & 7) != 0 ? pale : stone;
        } else if (style < 79) {
            // paths from the middle to the rim: two or three of them
            int paths = 2 + (int)(seed >>> 8 & 1);
            double turn = (seed >>> 12 & 255) / 255.0 * Math.PI * 2.0, a = Math.atan2(dz, dx);
            for (int n = 0; n < paths; n++) {
                double off = Math.abs(net.minecraft.util.math.MathHelper.wrapDegrees(Math.toDegrees(a - turn - n * Math.PI * 2.0 / paths)));
                if (far >= 1.5 && Math.sin(Math.toRadians(Math.min(off, 90.0))) * far < 0.75 && off < 90.0 && (h & 7) != 0) {
                    return pale;
                }
            }
            return stone;
        } else if (style < 90) {
            // pale all down one side
            double turn = (seed >>> 12 & 255) / 255.0 * Math.PI * 2.0, across = dx * Math.cos(turn) + dz * Math.sin(turn);
            return across > reach * 0.15 + ((h & 3) - 1.5) ? pale : stone;
        }
        // crystal in the ground, and a fleck of pale stone
        return (h & 31) == 0 ? Blocks.AMETHYST_BLOCK.getDefaultState() : (h >> 5 & 31) == 0 ? pale : stone;
    }

    /** How far the stone hangs down under an island at a spot, past its smooth underside: a spire now and then, and a shoulder to each side of one. */
    private static int hangs(PlaneField.Island i, int x, int z) {
        int depth = i.covers(x, z) ? i.depth(x, z) : 0;
        if (depth < 3) {
            return 0;
        }
        long h = PlaneField.hash(i.seed() + 77, x, z);
        if ((h & 15) == 0) {
            return 2 + (int)(h >>> 4 & 3) + depth / 3;
        }
        int most = 0;
        for (int[] n : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            long hn = PlaneField.hash(i.seed() + 77, x + n[0], z + n[1]);
            if ((hn & 15) == 0 && i.covers(x + n[0], z + n[1])) {
                int dn = i.depth(x + n[0], z + n[1]);
                if (dn >= 3) {
                    most = Math.max(most, (2 + (int)(hn >>> 4 & 3) + dn / 3) / 2 + dn - depth);
                }
            }
        }
        return Math.max(0, most);
    }

    /** Whether the island has ground of its own (not the stream) at this column: things stand only there. */
    private static boolean ground(PlaneField.Island i, int x, int z) {
        return i.covers(x, z) && !PlaneField.stream(x, z);
    }

    /** Whether an island has ground of its own all through a round about its middle: room for something wide to stand. */
    public static boolean roomy(PlaneField.Island i, int r) {
        for (int dz = -r; dz <= r; dz++) {
            for (int dx = -r; dx <= r; dx++) {
                if (com.windykindy49.dreamrift.world.Build.round(dx, dz, r) && !ground(i, i.x() + dx, i.z() + dz)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Sets a drawing down on an island with its nought at a spot of the island's top. What is drawn at the level of the ground takes the
     * place of the ground only where the island has ground of its own. A column of the drawing that stands on the ground (has anything in
     * its lowest three courses) is left out whole where there is no ground for it: nothing is ever stood in a stream. What only passes
     * overhead, an eave or a dome, is kept.
     */
    private static void set(Canvas chunk, PlaneField.Island i, com.windykindy49.dreamrift.world.Build.Sketch sketch, int ox, int oz, boolean onlyFree) {
        int top = PlaneField.level(i) + 1;
        java.util.Set<Long> stands = new java.util.HashSet<>();
        sketch.each((p, state) -> {
            if (p.getY() >= 0 && p.getY() <= 2) {
                stands.add(ChunkPos.toLong(p.getX(), p.getZ()));
            }
        });
        sketch.each((p, state) -> {
            int x = ox + p.getX(), z = oz + p.getZ();
            boolean ground = ground(i, x, z);
            if (!ground && (p.getY() < 0 || stands.contains(ChunkPos.toLong(p.getX(), p.getZ())))) {
                return;
            }
            if (onlyFree && p.getY() >= 0 && !chunk.free(x, top + p.getY(), z)) {
                return;
            }
            lay(chunk, x, top + p.getY(), z, state);
        });
    }

    /** What stands on an island. It is worked out for the whole island every time, from the island's own number, and only what falls into this chunk is put down. */
    private static void furnish(Canvas chunk, PlaneField.Island i) {
        Random random = Random.create(i.seed());
        int top = PlaneField.level(i) + 1;
        int r = i.radius();
        switch (i.kind()) {
            case PlaneField.GROVE -> {
                int trees = 2 + random.nextInt(3);
                java.util.List<int[]> stands = new java.util.ArrayList<>();
                for (int t = 0; t < trees; t++) {
                    double a = random.nextDouble() * Math.PI * 2.0, d = random.nextDouble() * (r - 3.0);
                    int x = i.x() + (int)Math.round(Math.cos(a) * d), z = i.z() + (int)Math.round(Math.sin(a) * d);
                    int height = 4 + random.nextInt(3);
                    long leafSeed = random.nextLong();
                    if (ground(i, x, z)) {
                        tree(chunk, x, top, z, height, leafSeed);
                        stands.add(new int[]{x, z});
                    }
                }
                groveThings(chunk, i, stands);
                java.util.Set<Long> taken = new java.util.HashSet<>();
                for (int[] stand : stands) {
                    // a trunk is one block; a thing that lies about may reach a block to any side of its middle
                    int reach = stand.length > 2 ? 1 : 0;
                    for (int dz = -reach; dz <= reach; dz++) {
                        for (int dx = -reach; dx <= reach; dx++) {
                            taken.add(BlockPos.asLong(stand[0] + dx, 0, stand[1] + dz));
                        }
                    }
                }
                trinkets(chunk, i, taken);
                groveRises(chunk, i, taken);
                for (int n = 0; n < r * r / 3; n++) {
                    int x = i.x() + random.nextInt(r * 2 + 1) - r, z = i.z() + random.nextInt(r * 2 + 1) - r;
                    boolean lode = random.nextInt(40) == 0;
                    if (ground(i, x, z) && free(chunk, x, top, z)) {
                        if (lode) {
                            lay(chunk, x, top - 1, z, ModBlocks.DREAM_LODE.getDefaultState());
                        } else {
                            lay(chunk, x, top, z, ModBlocks.SLEEP_GRASS.getDefaultState());
                        }
                    }
                }
            }
            case PlaneField.RUIN -> set(chunk, i, Sights.of(i), i.x(), i.z(), false);
            case PlaneField.BARE -> set(chunk, i, Sights.of(i), i.x(), i.z(), false);
            case PlaneField.SHOP -> {
                // the Sandman's stall. Where a stream leaves no room for its counter, only the floor of it is laid
                for (int dz = -4; dz <= 4; dz++) {
                    for (int dx = -4; dx <= 4; dx++) {
                        int x = i.x() + dx, z = i.z() + dz;
                        if (dx * dx + dz * dz <= 18 && ground(i, x, z)) {
                            lay(chunk, x, top - 1, z, ModBlocks.SLEEP_PLANKS.getDefaultState());
                        }
                    }
                }
                if (stallStands(i)) {
                    set(chunk, i, Sights.of(i), i.x(), i.z(), false);
                }
            }
            case PlaneField.LIGHTHOUSE -> {
                // where the stream leaves it no room it is not built
                if (PlanePlaces.stands(i)) {
                    set(chunk, i, Sights.of(i), i.x(), i.z(), false);
                }
            }
            case PlaneField.READING -> {
                // a floor of sleep wood always; the shelves, the columns and the dome where there is room to stand them
                for (int dz = -5; dz <= 5; dz++) {
                    for (int dx = -5; dx <= 5; dx++) {
                        int x = i.x() + dx, z = i.z() + dz;
                        if (dx * dx + dz * dz <= 22 && ground(i, x, z)) {
                            lay(chunk, x, top - 1, z, ModBlocks.SLEEP_PLANKS.getDefaultState());
                        }
                    }
                }
                if (PlanePlaces.stands(i)) {
                    set(chunk, i, Sights.of(i), i.x(), i.z(), false);
                }
            }
            case PlaneField.LAKE -> set(chunk, i, Sights.of(i), i.x(), i.z(), false);
            case PlaneField.SHOAL -> set(chunk, i, Sights.of(i), i.x(), i.z(), false);
            case PlaneField.RIDDLE -> {
                // a riddle of the oddities: four doors without walls about a moon dial. Where there is no room for it, one door is all that stands
                if (!Riddles.stands(i)) {
                    if (ground(i, i.x(), i.z())) {
                        set(chunk, i, Sights.door(i.seed()).on(i), i.x(), i.z(), false);
                    }
                    break;
                }
                set(chunk, i, Sights.of(i), i.x(), i.z(), false);
                lay(chunk, i.x(), top, i.z(), ModBlocks.MOON_DIAL.getDefaultState());
                for (int place = 0; place < Riddles.DOORS; place++) {
                    int x = i.x() + Riddles.AT[place][0], z = i.z() + Riddles.AT[place][1];
                    BlockState door = ModBlocks.RIDDLE_DOOR.getDefaultState().with(com.windykindy49.dreamrift.block.RiddleBlocks.PHASE, Riddles.phaseAt(i, place))
                        .with(com.windykindy49.dreamrift.block.RiddleBlocks.AXIS, Riddles.AT[place][0] == 0 ? net.minecraft.util.math.Direction.Axis.X : net.minecraft.util.math.Direction.Axis.Z);
                    lay(chunk, x, top, z, door);
                    lay(chunk, x, top + 1, z, door.with(com.windykindy49.dreamrift.block.RiddleBlocks.HALF, net.minecraft.block.enums.DoubleBlockHalf.UPPER));
                }
            }
            case PlaneField.MAZE -> {
                // another's memory: a maze sewn out of pieces of other dreams. Where the streams leave it no room, a few stretches of wall are all that is left of it
                Maze.Layout maze = Maze.of(i);
                if (maze == null) {
                    for (int n = 0; n < 5; n++) {
                        double a = n * Math.PI * 0.4 + random.nextDouble() * 0.5, d = 3.0 + random.nextDouble() * 5.0;
                        int x = i.x() + (int)Math.round(Math.cos(a) * d), z = i.z() + (int)Math.round(Math.sin(a) * d);
                        int theme = random.nextInt(8), height = 1 + random.nextInt(3);
                        boolean along = random.nextBoolean();
                        long h = random.nextLong();
                        if (!ground(i, x, z) || !ground(i, along ? x + 1 : x, along ? z : z + 1)) {
                            continue;
                        }
                        for (int y = 0; y < height; y++) {
                            lay(chunk, x, top + y, z, Maze.wall(theme, y, 4, h));
                            lay(chunk, along ? x + 1 : x, top + y, along ? z : z + 1, Maze.wall(theme, y, 4, h >>> 7));
                        }
                    }
                    break;
                }
                for (Hidden.Put p : maze.puts) {
                    lay(chunk, p.x(), p.y(), p.z(), p.state());
                }
                for (Maze.Seam seam : maze.seams) {
                    BlockState state = ModBlocks.MEMORY_SEAM.getDefaultState().with(com.windykindy49.dreamrift.block.MazeBlocks.OPEN, seam.open(0));
                    for (int y = 0; y < Maze.HEIGHT; y++) {
                        lay(chunk, seam.x0(), top + y, seam.z0(), state);
                        lay(chunk, seam.x1(), top + y, seam.z1(), state);
                    }
                }
            }
            default -> {
                // an oddity: it does nothing, but one remembers the way by it
                if (ground(i, i.x(), i.z())) {
                    set(chunk, i, Sights.of(i), i.x(), i.z(), false);
                }
            }
        }
    }

    /**
     * Whether the Sandman's stall has ground enough: under its keeper, its counter and its board, and under two of its posts at the least.
     * Where a stream runs under the other corner the tent hangs out over it, and whatever would have stood in the water is left out.
     */
    public static boolean stallStands(PlaneField.Island i) {
        for (int[] c : new int[][]{{0, 0}, {0, -3}, {2, -3}}) {
            if (!ground(i, i.x() + c[0], i.z() + c[1])) {
                return false;
            }
        }
        int posts = 0;
        for (int[] c : new int[][]{{-3, -3}, {3, -3}, {-3, 3}, {3, 3}}) {
            posts += ground(i, i.x() + c[0], i.z() + c[1]) ? 1 : 0;
        }
        return posts >= 2;
    }

    private static void lay(Canvas canvas, int x, int y, int z, BlockState state) {
        canvas.lay(x, y, z, state);
    }

    private static boolean free(Canvas canvas, int x, int y, int z) {
        return canvas.free(x, y, z);
    }

    /**
     * What lies about under the trees of a grove: a fallen trunk, a pair of old stones, a stump someone left a lamp on. Each lies
     * with free ground all round it, two blocks from anything that stands, so it is walked round and never shuts a way; and none
     * lies on the middle of the island.
     */
    private static void groveThings(Canvas chunk, PlaneField.Island i, java.util.List<int[]> stands) {
        Random random = Random.create(i.seed() ^ 0x67726F7665L);
        int top = PlaneField.level(i) + 1, r = i.radius();
        int things = random.nextInt(3);
        for (int n = 0, tries = 0; n < things && tries < 24; tries++) {
            int x = i.x() + random.nextInt(r * 2 + 1) - r, z = i.z() + random.nextInt(r * 2 + 1) - r, what = random.nextInt(3);
            boolean along = random.nextBoolean(), turn = random.nextBoolean();
            boolean fits = Math.max(Math.abs(x - i.x()), Math.abs(z - i.z())) >= 3;
            for (int dz = -2; dz <= 2 && fits; dz++) {
                for (int dx = -2; dx <= 2 && fits; dx++) {
                    fits = ground(i, x + dx, z + dz);
                }
            }
            for (int[] stand : stands) {
                fits &= Math.max(Math.abs(x - stand[0]), Math.abs(z - stand[1])) >= (stand.length > 2 ? 5 : 3);
            }
            if (!fits) {
                continue;
            }
            stands.add(new int[]{x, z, 1});
            n++;
            if (what == 0) {
                // a fallen trunk, three long, with a tuft of its last leaves at one end
                BlockState log = ModBlocks.SLEEP_LOG.getDefaultState();
                log = log.contains(net.minecraft.state.property.Properties.AXIS) ? log.with(net.minecraft.state.property.Properties.AXIS, along ? net.minecraft.util.math.Direction.Axis.X : net.minecraft.util.math.Direction.Axis.Z) : log;
                for (int k = -1; k <= 1; k++) {
                    lay(chunk, along ? x + k : x, top, along ? z : z + k, log);
                }
                lay(chunk, along ? x + (turn ? 1 : -1) : x, top + 1, along ? z : z + (turn ? 1 : -1),
                    ModBlocks.SLEEP_LEAVES.getDefaultState().with(net.minecraft.block.LeavesBlock.PERSISTENT, true));
            } else if (what == 1) {
                // old stones: one standing, capped pale, and one lying against it
                lay(chunk, x, top, z, ModBlocks.DREAMSTONE.getDefaultState());
                lay(chunk, x, top + 1, z, Blocks.CALCITE.getDefaultState());
                lay(chunk, along ? x + (turn ? 1 : -1) : x, top, along ? z : z + (turn ? 1 : -1), ModBlocks.DREAMSTONE.getDefaultState());
                lay(chunk, along ? x : x + (turn ? 1 : -1), top, along ? z + (turn ? 1 : -1) : z, Blocks.CALCITE.getDefaultState());
            } else {
                // a stump, and a lamp left on it
                lay(chunk, x, top, z, ModBlocks.SLEEP_LOG.getDefaultState());
                lay(chunk, x, top + 1, z, ModBlocks.MOTH_LANTERN.getDefaultState());
            }
        }
    }

    /**
     * The low rises of a grove, where the plane has its relief: as {@link Sights#rises}, a block or two of the island's stone under the
     * trees. One lies only where all of it and a step round it is the island's own ground, clear of the trunks and of what lies about.
     */
    private static void groveRises(Canvas chunk, PlaneField.Island i, java.util.Set<Long> taken) {
        int r = i.radius(), top = PlaneField.level(i) + 1;
        if (!PlaneField.relief || r < 5) {
            return;
        }
        Random random = Random.create(i.seed() ^ 0x72697365L);
        int count = 1 + random.nextInt(r >= 9 ? 3 : 2);
        for (int n = 0, tries = 0; n < count && tries < 24; tries++) {
            double a = random.nextDouble() * Math.PI * 2.0, off = r * (0.2 + random.nextDouble() * 0.5), reach = 1.3 + random.nextDouble() * Math.min(2.0, (r - 4) / 3.0);
            final int cx = i.x() + (int)Math.round(Math.cos(a) * off), cz = i.z() + (int)Math.round(Math.sin(a) * off);
            // (not over the middle of the island: that is where one looks for the island's ground, and where a rift over it hangs)
            if (off < reach + 2.0) {
                continue;
            }
            com.windykindy49.dreamrift.world.Build.Sketch rise = new com.windykindy49.dreamrift.world.Build.Sketch();
            Sights.rise(rise, i.seed() + tries * 17L, 0, 0, reach);
            // it lies where nearly all of it is the island's own free ground; what little would fall on a trunk, in the stream or past the rim is left out
            int[] cells = new int[2];
            rise.each((p, state) -> {
                if (p.getY() == 0) {
                    cells[0]++;
                    cells[1] += ground(i, cx + p.getX(), cz + p.getZ()) && !taken.contains(BlockPos.asLong(cx + p.getX(), 0, cz + p.getZ())) ? 1 : 0;
                }
            });
            if (cells[1] * 5 < cells[0] * 4) {
                continue;
            }
            // and only where it shuts nothing off. A rise can be stepped onto, but under the low heads of the trees there is not always
            // room to; so it is reckoned as if it could not be, and lies only where every spot of the grove can still be walked to round it
            java.util.Set<Long> with = new java.util.HashSet<>(taken);
            rise.each((p, state) -> with.add(BlockPos.asLong(cx + p.getX(), 0, cz + p.getZ())));
            if (shutOff(i, with) > shutOff(i, taken)) {
                continue;
            }
            n++;
            java.util.Set<Long> under = new java.util.HashSet<>();
            rise.each((p, state) -> {
                int x = cx + p.getX(), z = cz + p.getZ();
                if (!ground(i, x, z) || taken.contains(BlockPos.asLong(x, 0, z))) {
                    return;
                }
                under.add(BlockPos.asLong(x, 0, z));
                // a tuft grows on it only where nothing hangs there already
                if (!state.isOf(ModBlocks.SLEEP_GRASS) || chunk.free(x, top + p.getY(), z)) {
                    lay(chunk, x, top + p.getY(), z, state);
                }
            });
            taken.addAll(under);
        }
    }

    /**
     * How many columns of an island's own ground, not counting those that are taken, cannot be walked to on the flat from its stream
     * without crossing a taken one. With nothing taken this is nought, unless the island lies against no stream at all.
     */
    private static int shutOff(PlaneField.Island i, java.util.Set<Long> taken) {
        int r = i.radius() + 2, side = r * 2 + 1;
        boolean[] free = new boolean[side * side], seen = new boolean[side * side];
        java.util.ArrayDeque<Integer> queue = new java.util.ArrayDeque<>();
        for (int dz = -r; dz <= r; dz++) {
            for (int dx = -r; dx <= r; dx++) {
                int x = i.x() + dx, z = i.z() + dz, k = (dz + r) * side + dx + r;
                boolean stream = PlaneField.stream(x, z);
                free[k] = stream || i.covers(x, z) && !taken.contains(BlockPos.asLong(x, 0, z));
                // one comes onto the island from the stream
                if (stream) {
                    seen[k] = true;
                    queue.add(k);
                }
            }
        }
        while (!queue.isEmpty()) {
            int at = queue.poll(), ax = at % side, az = at / side;
            for (int way = 0; way < 4; way++) {
                int nx = ax + (way == 0 ? 1 : way == 1 ? -1 : 0), nz = az + (way == 2 ? 1 : way == 3 ? -1 : 0);
                if (nx < 0 || nz < 0 || nx >= side || nz >= side) {
                    continue;
                }
                int k = nz * side + nx;
                if (free[k] && !seen[k]) {
                    seen[k] = true;
                    queue.add(k);
                }
            }
        }
        int shut = 0;
        for (int k = 0; k < free.length; k++) {
            shut += free[k] && !seen[k] ? 1 : 0;
        }
        return shut;
    }

    /**
     * How far the light of a stream hangs down under this column of it: nothing, unless the stream is torn away beside it, at the
     * brink of a tear or along the edge it thins by before one; then a thread of one to three blocks, or none.
     */
    public static int threads(int x, int z) {
        if (PlaneField.tearNear(x + 0.5, z + 0.5, PlaneField.TAPER_WIDE + 3.0) == null
            || !PlaneField.tornAway(x + 1, z) && !PlaneField.tornAway(x - 1, z) && !PlaneField.tornAway(x, z + 1) && !PlaneField.tornAway(x, z - 1)) {
            return 0;
        }
        long h = PlaneField.hash(PlaneField.salt + 421, x, z) >>> 9 & 7;
        return h < 3 ? 0 : h < 6 ? 1 : h < 7 ? 2 : 3;
    }

    /** How high the stream lies over a column beside one that is this high; a column with no stream over it does not count, and is given back as the same height. */
    private static int streamLevel(int x, int z, int beside) {
        return PlaneField.stream(x, z) ? PlaneField.level(x, z) : beside;
    }

    /**
     * The small things of an island: a lamp on a stone, a few candles, a pot, a crystal, a shard of moon glass. Each stands on one
     * spot with free ground all round it and two blocks clear of whatever else stands on the island, so it is walked round and shuts
     * nothing; none stands at the middle. How many there are goes by the size of the island, and which they are by lot.
     */
    private static void trinkets(Canvas chunk, PlaneField.Island i, java.util.Set<Long> taken) {
        Random random = Random.create(i.seed() ^ 0x7472696E6BL);
        int top = PlaneField.level(i) + 1, r = i.radius(), count = Math.min(4, random.nextInt(2 + r * r / 50));
        for (int n = 0, tries = 0; n < count && tries < 40; tries++) {
            int x = i.x() + random.nextInt(r * 2 + 1) - r, z = i.z() + random.nextInt(r * 2 + 1) - r;
            com.windykindy49.dreamrift.world.Build.Sketch thing = Sights.trinket(random);
            boolean fits = Math.max(Math.abs(x - i.x()), Math.abs(z - i.z())) >= 3;
            for (int dz = -2; dz <= 2 && fits; dz++) {
                for (int dx = -2; dx <= 2 && fits; dx++) {
                    fits = !taken.contains(BlockPos.asLong(x + dx, 0, z + dz)) && (Math.max(Math.abs(dx), Math.abs(dz)) > 1 || ground(i, x + dx, z + dz));
                }
            }
            if (!fits) {
                continue;
            }
            taken.add(BlockPos.asLong(x, 0, z));
            n++;
            final int tx = x, tz = z;
            thing.each((p, state) -> lay(chunk, tx, top + p.getY(), tz, state));
        }
    }

    /** A sleep tree, as {@link Sights#tree} draws it: its trunk always, its leaves only where nothing stands yet. */
    public static void tree(Canvas chunk, int x, int y, int z, int height, long seed) {
        Sights.tree(seed, height).whole().each((p, state) -> {
            if (state.isOf(ModBlocks.SLEEP_LEAVES) || state.isOf(Blocks.OCHRE_FROGLIGHT)) {
                if (chunk.free(x + p.getX(), y + p.getY(), z + p.getZ())) {
                    lay(chunk, x + p.getX(), y + p.getY(), z + p.getZ(), state);
                }
            } else {
                lay(chunk, x + p.getX(), y + p.getY(), z + p.getZ(), state);
            }
        });
    }

    @Override
    public int getHeight(int x, int z, Heightmap.Type heightmap, HeightLimitView world, NoiseConfig noiseConfig) {
        if (PlaneField.stream(x, z)) {
            return PlaneField.level(x, z) + 1;
        }
        for (PlaneField.Island i : PlaneField.islands(x, z, x, z)) {
            if (i.covers(x, z)) {
                return PlaneField.level(i) + 1;
            }
        }
        return world.getBottomY();
    }

    @Override
    public VerticalBlockSample getColumnSample(int x, int z, HeightLimitView world, NoiseConfig noiseConfig) {
        BlockState[] states = new BlockState[world.getHeight()];
        java.util.Arrays.fill(states, Blocks.AIR.getDefaultState());
        int at = PlaneField.level(x, z) - world.getBottomY();
        if (at >= 0 && at < states.length) {
            if (PlaneField.stream(x, z)) {
                states[at] = Glaze.running(x, z);
            } else {
                for (PlaneField.Island i : PlaneField.islands(x, z, x, z)) {
                    int depth = i.covers(x, z) ? i.depth(x, z) : 0;
                    for (int d = 0; d < depth && at - d >= 0; d++) {
                        states[at - d] = ModBlocks.DREAMSTONE.getDefaultState();
                    }
                }
            }
        }
        return new VerticalBlockSample(world.getBottomY(), states);
    }

    @Override
    public void getDebugHudText(List<String> text, NoiseConfig noiseConfig, BlockPos pos) {
        text.add("Dreamrift plane: stream " + PlaneField.stream(pos.getX(), pos.getZ()) + ", zone " + PlaneField.zone(pos.getX(), pos.getZ()));
    }
}
