package com.windykindy49.dreamrift.hotel.own;

import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.GlassBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.StainedGlassBlock;
import net.minecraft.block.TintedGlassBlock;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;

import com.windykindy49.dreamrift.hotel.block.Fittings;
import com.windykindy49.dreamrift.hotel.block.Upper;

/**
 * What is behind the wallpaper of one's own number: bare plaster that nothing goes through. Wherever somebody puts glass before it there is a window, and
 * the thirteenth hour behind it.
 */
public class Shell extends Block {
    public static final BooleanProperty CLEAR = BooleanProperty.of("clear");

    public Shell(Settings settings) {
        super(settings);
        this.setDefaultState(this.getDefaultState().with(CLEAR, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(CLEAR);
    }

    /** Whether one sees through this: glass of any kind, whole or in panes, and whatever other mods call glass. */
    public static boolean glass(BlockState st) {
        Block b = st.getBlock();
        return !(b instanceof TintedGlassBlock) && (b instanceof GlassBlock || b instanceof StainedGlassBlock || b instanceof PaneBlock || b instanceof Fittings.RainPane || b instanceof Upper.Pane || st.isIn(BlockTags.IMPERMEABLE));
    }

    /** The shell as it is among these neighbours. */
    static BlockState among(BlockView world, BlockPos pos, BlockState state) {
        for (Direction d : Direction.values()) {
            if (glass(world.getBlockState(pos.offset(d)))) {
                return state.with(CLEAR, true);
            }
        }
        return state.with(CLEAR, false);
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction dir, BlockState other, WorldAccess world, BlockPos pos, BlockPos from) {
        return other.isOf(this) ? state : among(world, pos, state);
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return state.get(CLEAR) ? BlockRenderType.INVISIBLE : BlockRenderType.MODEL;
    }

    @Override
    public boolean isSideInvisible(BlockState state, BlockState other, Direction dir) {
        return other.isOf(this) && other.get(CLEAR) == state.get(CLEAR) || super.isSideInvisible(state, other, dir);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return state.get(CLEAR) ? VoxelShapes.empty() : VoxelShapes.fullCube();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return VoxelShapes.fullCube();
    }

    @Override
    public float getAmbientOcclusionLightLevel(BlockState state, BlockView world, BlockPos pos) {
        return state.get(CLEAR) ? 1.0F : 0.2F;
    }

    @Override
    public boolean isTransparent(BlockState state, BlockView world, BlockPos pos) {
        return state.get(CLEAR);
    }
}
