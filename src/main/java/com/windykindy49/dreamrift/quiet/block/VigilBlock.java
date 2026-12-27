package com.windykindy49.dreamrift.quiet.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;

/** Where a thing stands on the island that somebody sits by: only the room it takes, and how much light comes from it. The thing is drawn by itself, since it changes. */
public class VigilBlock extends Block {
    public static final IntProperty BRIGHT = IntProperty.of("bright", 0, 3);
    private static final VoxelShape SHAPE = Block.createCuboidShape(5, 0, 5, 11, 10, 11);

    public VigilBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.getDefaultState().with(BRIGHT, 0));
    }

    public static int light(BlockState s) {
        return new int[]{4, 8, 11, 14}[s.get(BRIGHT)];
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(BRIGHT);
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.INVISIBLE;
    }

    /** (One looks at the thing, and not at the room it takes.) */
    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return VoxelShapes.empty();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Override
    public boolean isTransparent(BlockState state, BlockView world, BlockPos pos) {
        return true;
    }

    @Override
    public float getAmbientOcclusionLightLevel(BlockState state, BlockView world, BlockPos pos) {
        return 1.0F;
    }
}
