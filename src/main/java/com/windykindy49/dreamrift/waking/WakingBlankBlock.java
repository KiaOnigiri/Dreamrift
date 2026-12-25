package com.windykindy49.dreamrift.waking;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.enums.BedPart;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;

/**
 * What a home is where nobody looks at it: bare canvas. One can stand on it, and that is all. Where the eye has only just come the threads are drawn on it, and a moment
 * later there is what it was all along. It is as light as the air about it, so that nobody sees where the one ends and the other begins.
 */
class WakingBlankBlock extends Block {
    /** Whether the threads are drawn already. */
    static final BooleanProperty DRAWN = BooleanProperty.of("drawn");

    WakingBlankBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.getDefaultState().with(DRAWN, false));
    }

    /** Nothing takes it away, and nothing grows, spawns or burns on it. */
    static AbstractBlock.Settings settings() {
        return AbstractBlock.Settings.create().strength(-1.0F, 3600000.0F).dropsNothing().allowsSpawning((state, world, pos, type) -> false).emissiveLighting((state, world, pos) -> true)
            .pistonBehavior(PistonBehavior.BLOCK).sounds(WakingThings.CANVAS);
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(DRAWN);
    }

    /** One's own bed as long as nobody has looked at it to the end: it is seen that it stands there, and nothing more. */
    static final class Bed extends HorizontalFacingBlock {
        static final EnumProperty<BedPart> PART = Properties.BED_PART;
        private static final VoxelShape TOP = createCuboidShape(0, 3, 0, 16, 9, 16);
        private static final VoxelShape[] SHAPES = new VoxelShape[4];

        static {
            VoxelShape nw = createCuboidShape(0, 0, 0, 3, 3, 3), ne = createCuboidShape(13, 0, 0, 16, 3, 3), sw = createCuboidShape(0, 0, 13, 3, 3, 16), se = createCuboidShape(13, 0, 13, 16, 3, 16);
            SHAPES[Direction.NORTH.getHorizontal()] = VoxelShapes.union(TOP, nw, ne);
            SHAPES[Direction.SOUTH.getHorizontal()] = VoxelShapes.union(TOP, sw, se);
            SHAPES[Direction.WEST.getHorizontal()] = VoxelShapes.union(TOP, nw, sw);
            SHAPES[Direction.EAST.getHorizontal()] = VoxelShapes.union(TOP, ne, se);
        }

        Bed(Settings settings) {
            super(settings);
            this.setDefaultState(this.getDefaultState().with(FACING, Direction.NORTH).with(PART, BedPart.FOOT));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, PART);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            // the legs are at the outer end of each half
            Direction out = state.get(PART) == BedPart.HEAD ? state.get(FACING) : state.get(FACING).getOpposite();
            return SHAPES[out.getHorizontal()];
        }

        @Override
        public BlockRenderType getRenderType(BlockState state) {
            return BlockRenderType.MODEL;
        }
    }
}
