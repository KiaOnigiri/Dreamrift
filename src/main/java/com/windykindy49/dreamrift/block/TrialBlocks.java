package com.windykindy49.dreamrift.block;

import com.windykindy49.dreamrift.core.Trials;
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

/** The things of the dreams that are bottled to be run: the chest that is the end of one, and the board where the runs are told. */
public final class TrialBlocks {
    private TrialBlocks() {
    }

    /**
     * The chest of a trial. It holds nothing of itself: what is laid in it is kept with the trial, so the same things lie in it in the
     * author's dream and in the dream of whoever runs the trial.
     */
    public static class Chest extends HorizontalFacingBlock {
        private static final VoxelShape SHAPE = Block.createCuboidShape(1.0, 0.0, 1.0, 15.0, 14.0, 15.0);

        public Chest(Settings settings) {
            super(settings);
            this.setDefaultState(this.getStateManager().getDefaultState().with(FACING, Direction.NORTH));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext context) {
            return this.getDefaultState().with(FACING, context.getHorizontalPlayerFacing().getOpposite());
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (world.isClient()) {
                return ActionResult.SUCCESS;
            }
            return hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp ? Trials.use(sp, pos, hand) : ActionResult.CONSUME;
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (random.nextInt(3) == 0) {
                world.addParticle(ModParticles.DREAM_DUST, pos.getX() + 0.2 + random.nextDouble() * 0.6, pos.getY() + 0.95, pos.getZ() + 0.2 + random.nextDouble() * 0.6, 0.0, 0.015, 0.0);
            }
        }
    }

    /** The board that stands in the middle of a quiet backwater: whoever reads it is told the dreams that go about in flasks and who ran each quickest. */
    public static class Board extends Block {
        private static final VoxelShape SHAPE = VoxelShapes.union(Block.createCuboidShape(7.0, 0.0, 7.0, 9.0, 16.0, 9.0), Block.createCuboidShape(1.0, 6.0, 6.5, 15.0, 15.0, 9.5));

        public Board(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!world.isClient() && hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp) {
                Trials.board(sp);
            }
            return ActionResult.SUCCESS;
        }
    }
}
