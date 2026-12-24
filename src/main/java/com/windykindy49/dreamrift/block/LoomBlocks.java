package com.windykindy49.dreamrift.block;

import com.windykindy49.dreamrift.core.Loom;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.station.StationBlock;
import com.windykindy49.dreamrift.station.StationKind;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/**
 * What comes off the loom of dreams and is set down in one's own dream against those who come unasked: a snare of threads, a floor that
 * gives way, a loop that leads back to where one came in, and the post a woven guardian stands at. And the loom itself. What each does
 * to whom is in {@link Loom}.
 */
public final class LoomBlocks {
    private LoomBlocks() {
    }

    /** The loom of dreams: a station that stands in its Weaver's own dream and is there again every night. */
    public static class DreamLoom extends StationBlock {
        /** Low in front, where one sits to it, and high behind, where the beam is; by the way it faces, from the north round by the clock. */
        private static final VoxelShape[] SHAPES = {
            VoxelShapes.union(Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 11.0, 16.0), Block.createCuboidShape(0.0, 11.0, 10.0, 16.0, 16.0, 15.0)),
            VoxelShapes.union(Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 11.0, 16.0), Block.createCuboidShape(1.0, 11.0, 0.0, 6.0, 16.0, 16.0)),
            VoxelShapes.union(Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 11.0, 16.0), Block.createCuboidShape(0.0, 11.0, 1.0, 16.0, 16.0, 6.0)),
            VoxelShapes.union(Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 11.0, 16.0), Block.createCuboidShape(10.0, 11.0, 0.0, 15.0, 16.0, 16.0))};

        public DreamLoom(Settings settings) {
            super(settings, StationKind.LOOM, VoxelShapes.fullCube());
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPES[switch (state.get(FACING)) {
                case EAST -> 1;
                case SOUTH -> 2;
                case WEST -> 3;
                default -> 0;
            }];
        }

        @Override
        public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
            if (!world.isClient() && placer instanceof ServerPlayerEntity player) {
                Loom.loomPlaced(player, pos, state);
            }
        }

        @Override
        public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
            if (!state.isOf(newState.getBlock()) && world instanceof ServerWorld sw) {
                Loom.loomGone(sw, pos);
            }
            super.onStateReplaced(state, world, pos, newState, moved);
        }
    }

    /** A snare: threads drawn across the ground, hard to see. Whoever has come unasked and treads in it is held fast for a while, and shown. */
    public static class Snare extends Block {
        public static final BooleanProperty SPRUNG = BooleanProperty.of("sprung");
        private static final VoxelShape SHAPE = Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 1.0, 16.0);

        public Snare(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(SPRUNG, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(SPRUNG);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public boolean canPlaceAt(BlockState state, net.minecraft.world.WorldView world, BlockPos pos) {
            return Block.sideCoversSmallSquare(world, pos.down(), net.minecraft.util.math.Direction.UP);
        }

        @Override
        public void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
            if (world instanceof ServerWorld sw && !state.get(SPRUNG)) {
                Loom.snare(sw, pos, state, entity);
            }
        }
    }

    /** A loop: a ring of thread on the ground. Whoever has come unasked and steps into it stands where they came in again. */
    public static class LoopPlate extends Block {
        private static final VoxelShape SHAPE = Block.createCuboidShape(1.0, 0.0, 1.0, 15.0, 1.0, 15.0);

        public LoopPlate(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public boolean canPlaceAt(BlockState state, net.minecraft.world.WorldView world, BlockPos pos) {
            return Block.sideCoversSmallSquare(world, pos.down(), net.minecraft.util.math.Direction.UP);
        }

        @Override
        public void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
            if (world instanceof ServerWorld sw) {
                Loom.loop(sw, pos, entity);
            }
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (random.nextInt(5) == 0) {
                double a = random.nextDouble() * Math.PI * 2.0;
                world.addParticle(ModParticles.DREAM_DUST, pos.getX() + 0.5 + Math.cos(a) * 0.4, pos.getY() + 0.1, pos.getZ() + 0.5 + Math.sin(a) * 0.4, 0.0, 0.005, 0.0);
            }
        }
    }

    /**
     * A false floor: it looks like stone of dreams and bears its owner and their friends like stone. Under one who has come unasked it is
     * not there, a moment after they have stepped onto it, and comes back a few breaths later.
     */
    public static class FalseFloor extends Block {
        public static final BooleanProperty OPEN = BooleanProperty.of("open");
        public static int GIVES_AFTER = 6, SHUTS_AFTER = 100;

        public FalseFloor(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(OPEN, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(OPEN);
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return state.get(OPEN) ? VoxelShapes.empty() : VoxelShapes.fullCube();
        }

        @Override
        public void onSteppedOn(World world, BlockPos pos, BlockState state, Entity entity) {
            if (world instanceof ServerWorld sw && !state.get(OPEN)) {
                Loom.falseFloor(sw, pos, state, entity);
            }
        }

        @Override
        public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            Loom.floorTick(world, pos, state);
        }
    }

    /** The post of a woven guardian: a stake wound with thread. While it stands in a dream its guardian stands by it, every night. */
    public static class GuardianPost extends Block {
        private static final VoxelShape SHAPE = VoxelShapes.union(Block.createCuboidShape(5.0, 0.0, 5.0, 11.0, 2.0, 11.0), Block.createCuboidShape(6.5, 2.0, 6.5, 9.5, 14.0, 9.5));

        public GuardianPost(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
            if (world instanceof ServerWorld sw && placer instanceof ServerPlayerEntity player) {
                Loom.postPlaced(sw, player, pos);
            }
        }

        @Override
        public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
            if (!state.isOf(newState.getBlock()) && world instanceof ServerWorld sw) {
                Loom.postGone(sw, pos);
            }
            super.onStateReplaced(state, world, pos, newState, moved);
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (random.nextInt(4) == 0) {
                world.addParticle(ModParticles.DREAM_DUST, pos.getX() + 0.5, pos.getY() + 0.95, pos.getZ() + 0.5, 0.0, 0.01, 0.0);
            }
        }
    }
}
