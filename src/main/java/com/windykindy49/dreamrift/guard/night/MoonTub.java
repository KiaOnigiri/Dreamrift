package com.windykindy49.dreamrift.guard.night;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.stat.Stats;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

/** A tub of staves with earth in it, for a moonflower where there is no earth: on a wall, on a roof, on a floor of stone. */
public class MoonTub extends Block {
    static final VoxelShape SHAPE = VoxelShapes.union(createCuboidShape(2.0, 0.0, 2.0, 14.0, 4.0, 14.0), createCuboidShape(1.0, 4.0, 1.0, 15.0, 8.0, 15.0));

    public MoonTub(Settings settings) {
        super(settings);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Override
    public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos, NavigationType type) {
        return false;
    }

    @Override
    public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
        return sideCoversSmallSquare(world, pos.down(), Direction.UP);
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighbour, WorldAccess world, BlockPos pos, BlockPos from) {
        return direction == Direction.DOWN && !state.canPlaceAt(world, pos) ? Blocks.AIR.getDefaultState() : state;
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        ItemStack held = player.getStackInHand(hand);
        if (!(held.getItem() instanceof NightItems.Planted planted) || !Moonflower.room(world, pos, planted.age())) {
            return ActionResult.PASS;
        }
        if (Grounds.refused(world, pos, player) || Grounds.full(player, pos)) {
            return ActionResult.FAIL;
        }
        if (!world.isClient()) {
            Moonflower.set(world, pos, planted.age(), true);
            BlockItem.writeNbtToBlockEntity(world, player, pos, held);
            if (world.getBlockEntity(pos) instanceof MoonflowerEntity e) {
                e.rooted(player);
            }
            world.playSound(null, pos, NightGuards.MOONFLOWER.getDefaultState().getSoundGroup().getPlaceSound(), SoundCategory.BLOCKS, 0.9F, 0.9F);
            player.incrementStat(Stats.USED.getOrCreateStat(held.getItem()));
            if (!player.getAbilities().creativeMode) {
                held.decrement(1);
            }
        }
        return ActionResult.success(world.isClient());
    }
}
