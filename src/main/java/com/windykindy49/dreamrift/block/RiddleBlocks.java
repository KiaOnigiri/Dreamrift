package com.windykindy49.dreamrift.block;

import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.Riddles;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** What a riddle of the oddities is made of: doors that stand without walls, each under a moon, and the dial they stand about. */
public final class RiddleBlocks {
    public static final IntProperty PHASE = IntProperty.of("phase", 0, 3);
    public static final EnumProperty<Direction.Axis> AXIS = Properties.HORIZONTAL_AXIS;
    public static final EnumProperty<DoubleBlockHalf> HALF = Properties.DOUBLE_BLOCK_HALF;

    private RiddleBlocks() {
    }

    /** A door without walls: two posts and a lintel, and over the lintel a moon. One walks through it; AXIS is the way its frame runs. */
    public static class Door extends Block {
        private static final VoxelShape LOW_X = VoxelShapes.union(Block.createCuboidShape(0.0, 0.0, 6.0, 2.0, 16.0, 10.0), Block.createCuboidShape(14.0, 0.0, 6.0, 16.0, 16.0, 10.0));
        private static final VoxelShape LOW_Z = VoxelShapes.union(Block.createCuboidShape(6.0, 0.0, 0.0, 10.0, 16.0, 2.0), Block.createCuboidShape(6.0, 0.0, 14.0, 10.0, 16.0, 16.0));
        private static final VoxelShape HIGH_X = VoxelShapes.union(LOW_X, Block.createCuboidShape(0.0, 12.0, 6.0, 16.0, 16.0, 10.0));
        private static final VoxelShape HIGH_Z = VoxelShapes.union(LOW_Z, Block.createCuboidShape(6.0, 12.0, 0.0, 10.0, 16.0, 16.0));

        public Door(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(PHASE, 0).with(AXIS, Direction.Axis.X).with(HALF, DoubleBlockHalf.LOWER));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(PHASE, AXIS, HALF);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            boolean x = state.get(AXIS) == Direction.Axis.X;
            return state.get(HALF) == DoubleBlockHalf.LOWER ? (x ? LOW_X : LOW_Z) : (x ? HIGH_X : HIGH_Z);
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return VoxelShapes.empty();
        }

        @Override
        public void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
            if (!world.isClient() && state.get(HALF) == DoubleBlockHalf.LOWER && entity instanceof ServerPlayerEntity player && Plane.is(world)) {
                Riddles.in(player, pos, state.get(PHASE));
            }
        }
    }

    /** The moon dial in the middle of a riddle. Touched, it tells how far one has come. */
    public static class Dial extends Block {
        private static final VoxelShape SHAPE = VoxelShapes.union(Block.createCuboidShape(3.0, 0.0, 3.0, 13.0, 10.0, 13.0), Block.createCuboidShape(1.0, 10.0, 1.0, 15.0, 13.0, 15.0));

        public Dial(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!world.isClient() && hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp && Plane.is(world)) {
                Riddles.dial(sp, pos);
            }
            return ActionResult.success(world.isClient());
        }
    }
}
