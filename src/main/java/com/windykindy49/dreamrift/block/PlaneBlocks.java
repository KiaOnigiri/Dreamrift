package com.windykindy49.dreamrift.block;

import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.property.IntProperty;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModParticles;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Fertilizable;
import net.minecraft.block.GlassBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.PlantBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.TransparentBlock;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

/** The blocks of the common plane. */
public final class PlaneBlocks {
    private PlaneBlocks() {
    }

    /** Whether it is night where this block is, for the things of the plane that wake at night: in a dream and on the plane it always is. */
    private static boolean night(World world) {
        return !world.getDimension().natural() || !world.getDimension().hasSkyLight() || world.isNight() || world.getTimeOfDay() % 24000L >= 12600L && world.getTimeOfDay() % 24000L <= 23400L;
    }

    /** Dense light one can walk on. On the plane it is the surface of the streams, and carries along whatever stands on it; one who crouches keeps their place. */
    public static class Glaze extends TransparentBlock {
        /** Which way the light in it runs: 0 it stands still, 1 to 8 a way of the compass from the east by the south, 9 it falls. Seen, not felt: what a stream does with one who stands on it is asked of the plane. */
        public static final IntProperty RUNS = IntProperty.of("runs", 0, 9);
        /** Which piece of the picture of it lies here: the picture is four blocks wide and four long, so that no two blocks side by side are the same. */
        public static final IntProperty PART = IntProperty.of("part", 0, 15);
        public static final int FALLS = 9;

        public Glaze(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(RUNS, 0).with(PART, 0));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(RUNS, PART);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            return aligned(this.getDefaultState(), ctx.getBlockPos().getX(), ctx.getBlockPos().getZ());
        }

        /** The same state with the piece of the picture that belongs to this spot; any other block as it is. */
        public static BlockState aligned(BlockState state, int x, int z) {
            return state.contains(PART) ? state.with(PART, x & 3 | (z & 3) << 2) : state;
        }

        /** Glaze that lies still. */
        public static BlockState still(BlockPos pos) {
            return aligned(ModBlocks.DREAM_GLAZE.getDefaultState(), pos.getX(), pos.getZ());
        }

        /** Glaze whose light falls. */
        public static BlockState falling(int x, int z) {
            return aligned(ModBlocks.DREAM_GLAZE.getDefaultState().with(RUNS, FALLS), x, z);
        }

        /** Glaze whose light runs that way; which way is told to an eighth of a circle. */
        public static BlockState towards(int x, int z, double dx, double dz) {
            int runs = dx * dx + dz * dz < 1.0E-8 ? 0 : Math.floorMod(Math.round((float)(Math.atan2(dz, dx) / (Math.PI / 4.0))), 8) + 1;
            return aligned(ModBlocks.DREAM_GLAZE.getDefaultState().with(RUNS, runs), x, z);
        }

        /** The streams of a chunk that was laid before their light ran are told which way it runs. It asks nothing but the chunk itself, for it is called while the chunk is being loaded. */
        public static void wake(net.minecraft.world.chunk.WorldChunk chunk) {
            net.minecraft.world.Heightmap top = chunk.getHeightmap(net.minecraft.world.Heightmap.Type.WORLD_SURFACE);
            BlockPos.Mutable at = new BlockPos.Mutable();
            for (int dz = 0; dz < 16; dz++) {
                for (int dx = 0; dx < 16; dx++) {
                    int x = chunk.getPos().getStartX() + dx, z = chunk.getPos().getStartZ() + dz;
                    BlockState state = chunk.getBlockState(at.set(x, top.get(dx, dz) - 1, z));
                    if (state.isAir()) {
                        continue;
                    }
                    if (!(state.getBlock() instanceof Glaze)) {
                        // something stands on the stream, or hangs over it
                        if (!PlaneField.stream(x, z)) {
                            continue;
                        }
                        state = chunk.getBlockState(at.set(x, PlaneField.level(x, z), z));
                    }
                    if (state.getBlock() instanceof Glaze && state.get(RUNS) == 0 && state.get(PART) == 0 && PlaneField.stream(x, z)) {
                        BlockState now = running(x, z);
                        if (now != state) {
                            chunk.setBlockState(at, now, false);
                        }
                    }
                }
            }
        }

        /** Glaze of a stream of the plane: its light runs the way the stream bears one. */
        public static BlockState running(int x, int z) {
            Vec3d flow = PlaneField.flow(x + 0.5, z + 0.5);
            return towards(x, z, flow.x, flow.z);
        }

        @Override
        public void onSteppedOn(World world, BlockPos pos, BlockState state, Entity entity) {
            // whoever wears cloud boots is not carried; a raft, which hardly drags, is carried by a lighter hand
            // nor a wandering nightmare: it goes where it means to go, and a stream that carried it would sooner or later carry it over an edge
            // nor a passer-by, which is on its way to a rift and would otherwise tread the same spot against a stream that runs the other way
            if (Plane.is(world) && !com.windykindy49.dreamrift.item.PlaneTools.CloudBoots.worn(entity) && !(entity instanceof com.windykindy49.dreamrift.entity.WanderingNightmareEntity)
                && !(entity instanceof com.windykindy49.dreamrift.entity.PasserbyEntity)) {
                Vec3d flow = PlaneField.flow(entity.getX(), entity.getZ());
                // one who has the second star of the Wanderer and walks against the stream is not held back by it
                if (entity instanceof net.minecraft.entity.player.PlayerEntity walker && entity.getVelocity().x * flow.x + entity.getVelocity().z * flow.z < -1.0E-4
                    && com.windykindy49.dreamrift.core.Stars.has(walker, "wanderer", 2)) {
                    flow = Vec3d.ZERO;
                }
                if (flow.lengthSquared() > 0.0) {
                    // (a horse out of its owner's waking life is not carried at all: it goes where it is ridden, up the stream as easily as down)
                    double share = entity instanceof com.windykindy49.dreamrift.entity.RaftEntity ? com.windykindy49.dreamrift.entity.RaftEntity.CARRIED
                        : com.windykindy49.dreamrift.core.DreamLife.steed(entity) ? 0.0 : 1.0;
                    entity.addVelocity(flow.x * share, 0.0, flow.z * share);
                    // where the plane rises and falls a stream may run up a step. A walker and a raft take a step in their stride; a thing that
                    // lies on the stream, a dream, a fallen star, anything let fall, cannot, and would be pressed against the step until it
                    // slid along it and over the edge. So the stream bears it up: at the foot of a step it is set on the step
                    if (PlaneField.relief && !(entity instanceof net.minecraft.entity.player.PlayerEntity) && !(entity instanceof com.windykindy49.dreamrift.entity.RaftEntity)) {
                        double length = Math.sqrt(flow.lengthSquared()), ux = flow.x / length, uz = flow.z / length;
                        int cx = net.minecraft.util.math.MathHelper.floor(entity.getX()), cz = net.minecraft.util.math.MathHelper.floor(entity.getZ());
                        int nx = net.minecraft.util.math.MathHelper.floor(entity.getX() + ux * 0.55), nz = net.minecraft.util.math.MathHelper.floor(entity.getZ() + uz * 0.55);
                        if ((nx != cx || nz != cz) && PlaneField.stream(nx, nz)) {
                            int rise = PlaneField.level(nx, nz) - PlaneField.level(cx, cz);
                            if (rise >= 1 && rise <= 2 && world.getBlockState(new BlockPos(nx, PlaneField.level(nx, nz) + 1, nz)).getCollisionShape(world, new BlockPos(nx, PlaneField.level(nx, nz) + 1, nz)).isEmpty()) {
                                entity.setPosition(nx + 0.5, PlaneField.level(nx, nz) + 1.02, nz + 0.5);
                            }
                        }
                    }
                }
            }
            super.onSteppedOn(world, pos, state, entity);
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (Plane.is(world) && random.nextInt(24) == 0) {
                Vec3d flow = PlaneField.flow(pos.getX() + 0.5, pos.getZ() + 0.5);
                world.addParticle(ModParticles.DREAM_DUST, pos.getX() + random.nextDouble(), pos.getY() + 1.05, pos.getZ() + random.nextDouble(), flow.x * 2.0, 0.0, flow.z * 2.0);
            }
            // at the brink of a tear, and along the edge a stream thins by before one, its light spills over and falls
            if (PlaneField.torn && Plane.is(world) && random.nextInt(3) == 0 && world.getBlockState(pos.up()).isAir() && PlaneField.tearNear(pos.getX() + 0.5, pos.getZ() + 0.5, PlaneField.TAPER_WIDE + 3.0) != null) {
                for (net.minecraft.util.math.Direction side : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
                    if (PlaneField.tornAway(pos.getX() + side.getOffsetX(), pos.getZ() + side.getOffsetZ()) && PlaneField.stream(pos.getX(), pos.getZ())) {
                        double along = random.nextDouble() - 0.5;
                        world.addParticle(ModParticles.DREAM_DUST, pos.getX() + 0.5 + side.getOffsetX() * 0.55 + side.getOffsetZ() * along, pos.getY() + 0.9 - random.nextDouble() * 0.8,
                            pos.getZ() + 0.5 + side.getOffsetZ() * 0.55 + side.getOffsetX() * along, side.getOffsetX() * 0.01, -0.05, side.getOffsetZ() * 0.01);
                    }
                }
            }
        }
    }

    /** Moon glass, from the ruins of the plane. In the waking world it glows by night and is dark by day. */
    public static class MoonGlass extends GlassBlock {
        public static final BooleanProperty LIT = Properties.LIT;

        public MoonGlass(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(LIT, true));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(LIT);
        }

        @Override
        public void onBlockAdded(BlockState state, World world, BlockPos pos, BlockState oldState, boolean notify) {
            world.scheduleBlockTick(pos, this, 20 + world.random.nextInt(40));
        }

        @Override
        public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            boolean lit = night(world);
            if (state.get(LIT) != lit) {
                world.setBlockState(pos, state.with(LIT, lit), Block.NOTIFY_LISTENERS);
            }
            world.scheduleBlockTick(pos, this, 100 + random.nextInt(40));
        }
    }

    /** Shifting brick, from the ruins of the plane. In the waking world it is solid by night and can be walked through by day: a secret door ready made. */
    public static class ShiftingBrick extends Block {
        public static final BooleanProperty SOLID = BooleanProperty.of("solid");

        public ShiftingBrick(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(SOLID, true));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(SOLID);
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return state.get(SOLID) ? VoxelShapes.fullCube() : VoxelShapes.empty();
        }

        @Override
        public void onBlockAdded(BlockState state, World world, BlockPos pos, BlockState oldState, boolean notify) {
            world.scheduleBlockTick(pos, this, 20 + world.random.nextInt(40));
        }

        @Override
        public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            boolean solid = night(world);
            if (state.get(SOLID) != solid) {
                world.setBlockState(pos, state.with(SOLID, solid), Block.NOTIFY_ALL);
            }
            world.scheduleBlockTick(pos, this, 100 + random.nextInt(40));
        }
    }

    /** One of the oddities of the plane: a low well the rain rises out of. It does nothing; one remembers the way by it. */
    public static class RainWell extends Block {
        private static final VoxelShape SHAPE = Block.createCuboidShape(2.0, 0.0, 2.0, 14.0, 6.0, 14.0);

        public RainWell(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            for (int i = 0; i < 3; i++) {
                world.addParticle(ModParticles.RISING_RAIN, pos.getX() + 0.2 + random.nextDouble() * 0.6, pos.getY() + 0.4 + random.nextDouble() * 5.0, pos.getZ() + 0.2 + random.nextDouble() * 0.6, 0.0, 0.2, 0.0);
            }
        }
    }

    /** Puts a sleep tree into a world that is already there. */
    public static void growTree(ServerWorld world, BlockPos base, int height, long seed) {
        for (int h = 0; h < height; h++) {
            world.setBlockState(base.up(h), ModBlocks.SLEEP_LOG.getDefaultState(), Block.NOTIFY_ALL);
        }
        BlockPos crown = base.up(height - 1);
        for (int dy = -1; dy <= 2; dy++) {
            int reach = dy == 2 ? 1 : 2;
            for (int dz = -reach; dz <= reach; dz++) {
                for (int dx = -reach; dx <= reach; dx++) {
                    if (dx == 0 && dz == 0 && dy <= 0 || Math.abs(dx) == reach && Math.abs(dz) == reach && (PlaneField.hash(seed, dx + dy, dz) & 1) == 0) {
                        continue;
                    }
                    BlockPos at = crown.add(dx, dy, dz);
                    if (world.getBlockState(at).isAir()) {
                        world.setBlockState(at, ModBlocks.SLEEP_LEAVES.getDefaultState().with(LeavesBlock.DISTANCE, Math.max(1, Math.min(6, Math.abs(dx) + Math.abs(dz) + Math.max(0, dy)))),
                            Block.NOTIFY_ALL);
                    }
                }
            }
        }
    }

    /** The sapling of the sleep tree. It grows on the stone of dreams as well as in earth. */
    public static class Sapling extends PlantBlock implements Fertilizable {
        private static final VoxelShape SHAPE = Block.createCuboidShape(2.0, 0.0, 2.0, 14.0, 12.0, 14.0);

        public Sapling(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        protected boolean canPlantOnTop(BlockState floor, BlockView world, BlockPos pos) {
            return floor.isOf(ModBlocks.DREAMSTONE) || floor.isOf(ModBlocks.GARDEN_BED) || super.canPlantOnTop(floor, world, pos);
        }

        @Override
        public void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            if (random.nextInt(9) == 0 && this.canGrow(world, random, pos, state)) {
                this.grow(world, random, pos, state);
            }
        }

        public static boolean room(WorldView world, BlockPos pos) {
            for (int h = 1; h <= 7; h++) {
                if (!world.getBlockState(pos.up(h)).isAir()) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public boolean isFertilizable(WorldView world, BlockPos pos, BlockState state, boolean isClient) {
            return true;
        }

        @Override
        public boolean canGrow(World world, Random random, BlockPos pos, BlockState state) {
            return room(world, pos);
        }

        @Override
        public void grow(ServerWorld world, Random random, BlockPos pos, BlockState state) {
            if (random.nextInt(3) == 0 && room(world, pos)) {
                growTree(world, pos, 4 + random.nextInt(3), random.nextLong());
            }
        }
    }
}
