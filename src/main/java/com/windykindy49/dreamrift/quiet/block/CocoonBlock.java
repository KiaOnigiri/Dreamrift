package com.windykindy49.dreamrift.quiet.block;

import com.windykindy49.dreamrift.quiet.QuietMore;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

/** A cocoon: somebody has spun themselves in with whatever thread they were given. It hangs from whatever is over it, or stands where it has been set down, and by itself nothing ever comes out of it. */
public class CocoonBlock extends Block {
    public static final BooleanProperty HANGING = Properties.HANGING;
    private static final VoxelShape HANGS = createCuboidShape(3.5, 1.0, 3.5, 12.5, 16.0, 12.5), STANDS = createCuboidShape(3.5, 0.0, 3.5, 12.5, 13.0, 12.5);

    public CocoonBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.getDefaultState().with(HANGING, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(HANGING);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return state.get(HANGING) ? HANGS : STANDS;
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext context) {
        BlockState hangs = this.getDefaultState().with(HANGING, true), stands = this.getDefaultState();
        boolean up = hangs.canPlaceAt(context.getWorld(), context.getBlockPos()), down = stands.canPlaceAt(context.getWorld(), context.getBlockPos());
        return up && (!down || context.getSide() != Direction.UP) ? hangs : down ? stands : null;
    }

    @Override
    public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
        Direction d = state.get(HANGING) ? Direction.UP : Direction.DOWN;
        return Block.sideCoversSmallSquare(world, pos.offset(d), d.getOpposite()) || state.get(HANGING) && world.getBlockState(pos.up()).isIn(net.minecraft.registry.tag.BlockTags.LEAVES);
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighbor, WorldAccess world, BlockPos pos, BlockPos from) {
        return direction == (state.get(HANGING) ? Direction.UP : Direction.DOWN) && !state.canPlaceAt(world, pos) ? Blocks.AIR.getDefaultState() : super.getStateForNeighborUpdate(state, direction, neighbor, world, pos, from);
    }

    /** Now and then whoever is in there turns over. */
    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        if (world.isNight() && random.nextInt(24) == 0) {
            world.playSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, QuietMore.COCOON_STIRS, SoundCategory.BLOCKS, 0.4F, 0.95F + random.nextFloat() * 0.1F, false);
        }
    }

    @Override
    public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos, NavigationType type) {
        return false;
    }
}
