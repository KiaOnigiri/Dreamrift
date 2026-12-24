package com.windykindy49.dreamrift.block;

import com.windykindy49.dreamrift.plane.Maze;
import com.windykindy49.dreamrift.registry.ModParticles;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** What another's memory is held together by: the seams that come undone and are drawn tight again, and the knot in its middle. */
public final class MazeBlocks {
    public static final BooleanProperty OPEN = Properties.OPEN;
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;

    private MazeBlocks() {
    }

    /** A seam of the maze. Drawn tight it is a wall of woven thread; undone, loose threads hang where it was and one walks through them. */
    public static class Seam extends Block {
        public Seam(Settings settings) {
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
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return state.get(OPEN) ? VoxelShapes.empty() : VoxelShapes.fullCube();
        }

        @Override
        public VoxelShape getCameraCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return state.get(OPEN) ? VoxelShapes.empty() : VoxelShapes.fullCube();
        }

        @Override
        public VoxelShape getCullingShape(BlockState state, BlockView world, BlockPos pos) {
            return state.get(OPEN) ? VoxelShapes.empty() : VoxelShapes.fullCube();
        }

        @Override
        public boolean isTransparent(BlockState state, BlockView world, BlockPos pos) {
            return state.get(OPEN);
        }

        @Override
        public float getAmbientOcclusionLightLevel(BlockState state, BlockView world, BlockPos pos) {
            return state.get(OPEN) ? 1.0F : 0.2F;
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (state.get(OPEN) && random.nextInt(9) == 0) {
                world.addParticle(ModParticles.DREAM_DUST, pos.getX() + random.nextDouble(), pos.getY() + random.nextDouble(), pos.getZ() + random.nextDouble(), 0.0, -0.01, 0.0);
            }
        }
    }

    /** A quarter of the knot the maze is tied in. Four of them stand together; FACING is which quarter this one is. */
    public static class Heart extends Block {
        /** A quarter of the slab, and a quarter of the ball on it with its middle at the corner where the four meet. */
        private static final java.util.Map<Direction, VoxelShape> SHAPES = java.util.Map.of(
            Direction.NORTH, quarter(5, 5), Direction.EAST, quarter(0, 5), Direction.SOUTH, quarter(0, 0), Direction.WEST, quarter(5, 0));

        private static VoxelShape quarter(int x, int z) {
            return VoxelShapes.union(createCuboidShape(0.0, 0.0, 0.0, 16.0, 4.0, 16.0), createCuboidShape(x, 4.0, z, x + 11.0, 24.0, z + 11.0));
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPES.get(state.get(FACING));
        }

        public Heart(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (player instanceof ServerPlayerEntity sp) {
                Maze.heart(sp, pos);
            }
            return ActionResult.success(world.isClient());
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (random.nextInt(3) == 0) {
                world.addParticle(ModParticles.DREAM_DUST, pos.getX() + random.nextDouble(), pos.getY() + 1.0 + random.nextDouble() * 0.6, pos.getZ() + random.nextDouble(), 0.0, 0.02, 0.0);
            }
        }
    }
}
