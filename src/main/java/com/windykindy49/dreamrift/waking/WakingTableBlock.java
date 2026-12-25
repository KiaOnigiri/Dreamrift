package com.windykindy49.dreamrift.waking;

import java.util.Locale;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** The kitchen table: of the wood one's own floor is of, with two cups on it that are still warm, one before each of the two who are to sit there. */
class WakingTableBlock extends Block {
    /** The woods there are. */
    enum Wood implements StringIdentifiable {
        OAK, SPRUCE, BIRCH, JUNGLE, ACACIA, DARK_OAK, MANGROVE, CHERRY, BAMBOO, CRIMSON, WARPED;

        @Override
        public String asString() {
            return this.name().toLowerCase(Locale.ROOT);
        }

        static Wood of(String name) {
            for (Wood w : values()) {
                if (w.asString().equals(name)) {
                    return w;
                }
            }
            return OAK;
        }
    }

    static final EnumProperty<Wood> WOOD = EnumProperty.of("wood", Wood.class);
    /** Along which line the two of them sit. */
    static final EnumProperty<Direction.Axis> AXIS = Properties.HORIZONTAL_AXIS;
    private static final VoxelShape SHAPE = VoxelShapes.union(createCuboidShape(0, 11, 0, 16, 13, 16), createCuboidShape(1, 0, 1, 3, 11, 3), createCuboidShape(13, 0, 1, 15, 11, 3), createCuboidShape(1, 0, 13, 3, 11, 15), createCuboidShape(13, 0, 13, 15, 11, 15));

    WakingTableBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.getDefaultState().with(WOOD, Wood.OAK).with(AXIS, Direction.Axis.X));
    }

    static AbstractBlock.Settings settings() {
        return AbstractBlock.Settings.create().strength(-1.0F, 3600000.0F).dropsNothing().nonOpaque().sounds(BlockSoundGroup.WOOD);
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(WOOD, AXIS);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    /** Where the cup of the one who sits on this side stands: from the corner of the block. */
    static double[] cup(Direction.Axis axis, boolean far) {
        double along = far ? 11.5 / 16.0 : 4.5 / 16.0, across = far ? 6.5 / 16.0 : 9.5 / 16.0;
        return axis == Direction.Axis.X ? new double[]{along, across} : new double[]{1.0 - across, along};
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        for (boolean far : new boolean[]{false, true}) {
            if (random.nextInt(3) == 0) {
                double[] c = cup(state.get(AXIS), far);
                world.addParticle(WakingThings.STEAM_PARTICLE, pos.getX() + c[0] + (random.nextDouble() - 0.5) * 0.08, pos.getY() + 1.02, pos.getZ() + c[1] + (random.nextDouble() - 0.5) * 0.08, 0.0, 0.012, 0.0);
            }
        }
    }

    /** One of the two chairs that stand at it. */
    static final class Chair extends HorizontalFacingBlock {
        private static final VoxelShape SEAT = VoxelShapes.union(createCuboidShape(2, 7, 2, 14, 9, 14), createCuboidShape(2, 0, 2, 4, 7, 4), createCuboidShape(12, 0, 2, 14, 7, 4), createCuboidShape(2, 0, 12, 4, 7, 14), createCuboidShape(12, 0, 12, 14, 7, 14));
        private static final VoxelShape[] SHAPES = new VoxelShape[4];

        static {
            SHAPES[Direction.NORTH.getHorizontal()] = VoxelShapes.union(SEAT, createCuboidShape(2, 9, 12, 14, 20, 14));
            SHAPES[Direction.SOUTH.getHorizontal()] = VoxelShapes.union(SEAT, createCuboidShape(2, 9, 2, 14, 20, 4));
            SHAPES[Direction.WEST.getHorizontal()] = VoxelShapes.union(SEAT, createCuboidShape(12, 9, 2, 14, 20, 14));
            SHAPES[Direction.EAST.getHorizontal()] = VoxelShapes.union(SEAT, createCuboidShape(2, 9, 2, 4, 20, 14));
        }

        Chair(Settings settings) {
            super(settings);
            this.setDefaultState(this.getDefaultState().with(WOOD, Wood.OAK).with(FACING, Direction.NORTH));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(WOOD, FACING);
        }

        /** It faces as the one who sits on it does. */
        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPES[state.get(FACING).getHorizontal()];
        }
    }
}
