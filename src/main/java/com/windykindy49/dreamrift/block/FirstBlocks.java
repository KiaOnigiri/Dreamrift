package com.windykindy49.dreamrift.block;

import com.windykindy49.dreamrift.plane.FirstDream;
import com.windykindy49.dreamrift.registry.ModParticles;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.state.StateManager;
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

/** What belongs to the end of the story of the First Dreamer: the reading stand on the last pier, and the first dream he gives away. */
public final class FirstBlocks {
    /** How many dreams the first dream dreams for its keeper, once a sleep. */
    public static final int DREAMS = 5;

    private FirstBlocks() {
    }

    /** The reading stand on the last pier. A book with all twelve pages laid on it weaves the bridge. */
    public static class Lectern extends HorizontalFacingBlock {
        private static final VoxelShape SHAPE = VoxelShapes.union(Block.createCuboidShape(2.0, 0.0, 2.0, 14.0, 2.0, 14.0), Block.createCuboidShape(6.0, 2.0, 6.0, 10.0, 11.0, 10.0),
            Block.createCuboidShape(1.0, 11.0, 1.0, 15.0, 15.0, 15.0));

        public Lectern(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (player instanceof ServerPlayerEntity sp) {
                FirstDream.read(sp, pos);
            }
            return ActionResult.success(world.isClient());
        }
    }

    /** The first dream: a small light that the First Dreamer lets go of. Set down in one's own dream, it dreams a little for its keeper once a sleep. */
    public static class Keep extends Block {
        private static final VoxelShape SHAPE = VoxelShapes.union(Block.createCuboidShape(4.0, 0.0, 4.0, 12.0, 3.0, 12.0), Block.createCuboidShape(5.0, 5.0, 5.0, 11.0, 13.0, 11.0));

        public Keep(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            return this.getDefaultState();
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (player instanceof ServerPlayerEntity sp) {
                FirstDream.dreamFor(sp);
            }
            return ActionResult.success(world.isClient());
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (random.nextInt(4) == 0) {
                world.addParticle(ModParticles.DREAM_DUST, pos.getX() + 0.3 + random.nextDouble() * 0.4, pos.getY() + 0.5 + random.nextDouble() * 0.4, pos.getZ() + 0.3 + random.nextDouble() * 0.4, 0.0, 0.015, 0.0);
            }
        }
    }
}
