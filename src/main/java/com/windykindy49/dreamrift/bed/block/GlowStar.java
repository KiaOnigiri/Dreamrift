package com.windykindy49.dreamrift.bed.block;

import com.windykindy49.dreamrift.bed.BedSounds;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.MapColor;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

/** Stars that one sticks to a ceiling. By day they take light in, and at night they give it back: pale, and for as long as one is awake to look at them. */
public final class GlowStar extends Block {
    public static final DirectionProperty FACING = Properties.FACING;
    public static final Block STAR = BedBlocks.add("bed_glow_star", new GlowStar(FabricBlockSettings.create().mapColor(MapColor.PALE_YELLOW).noCollision().breakInstantly().nonOpaque().sounds(BedSounds.CARD).luminance(s -> 7).pistonBehavior(PistonBehavior.DESTROY)));
    private static final java.util.Map<Direction, VoxelShape> SHAPES = java.util.Map.of(Direction.UP, createCuboidShape(1, 0, 1, 15, 1, 15), Direction.DOWN, createCuboidShape(1, 15, 1, 15, 16, 15), Direction.NORTH, createCuboidShape(1, 1, 15, 15, 15, 16),
        Direction.SOUTH, createCuboidShape(1, 1, 0, 15, 15, 1), Direction.WEST, createCuboidShape(15, 1, 1, 16, 15, 15), Direction.EAST, createCuboidShape(0, 1, 1, 1, 15, 15));

    private GlowStar(Settings settings) {
        super(settings);
        this.setDefaultState(this.getDefaultState().with(FACING, Direction.DOWN));
    }

    static void init() {
        BedBlocks.CUTOUT.add(STAR);
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        BlockState s = this.getDefaultState().with(FACING, ctx.getSide());
        return s.canPlaceAt(ctx.getWorld(), ctx.getBlockPos()) ? s : null;
    }

    @Override
    public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
        BlockPos on = pos.offset(state.get(FACING).getOpposite());
        return world.getBlockState(on).isSideSolidFullSquare(world, on, state.get(FACING));
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState from, WorldAccess world, BlockPos pos, BlockPos fromPos) {
        return direction == state.get(FACING).getOpposite() && !state.canPlaceAt(world, pos) ? Blocks.AIR.getDefaultState() : super.getStateForNeighborUpdate(state, direction, from, world, pos, fromPos);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPES.get(state.get(FACING));
    }

    @Override
    public BlockState rotate(BlockState state, net.minecraft.util.BlockRotation rotation) {
        return state.with(FACING, rotation.rotate(state.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, net.minecraft.util.BlockMirror mirror) {
        return state.rotate(mirror.getRotation(state.get(FACING)));
    }
}
