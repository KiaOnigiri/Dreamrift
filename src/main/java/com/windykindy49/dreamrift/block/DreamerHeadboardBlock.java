package com.windykindy49.dreamrift.block;

import com.windykindy49.dreamrift.registry.ModParticles;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** The dreamer's headboard. A carved board by day; at night light runs along the carving. Whoever sleeps in a bed beside it goes into their dream. */
public class DreamerHeadboardBlock extends HorizontalFacingBlock {
    public static final BooleanProperty LIT = Properties.LIT;
    private static final VoxelShape NORTH = Block.createCuboidShape(0, 0, 12, 16, 16, 16);
    private static final VoxelShape SOUTH = Block.createCuboidShape(0, 0, 0, 16, 16, 4);
    private static final VoxelShape WEST = Block.createCuboidShape(12, 0, 0, 16, 16, 16);
    private static final VoxelShape EAST = Block.createCuboidShape(0, 0, 0, 4, 16, 16);

    public DreamerHeadboardBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH).with(LIT, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite()).with(LIT, ctx.getWorld().isNight());
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return switch (state.get(FACING)) {
            case SOUTH -> SOUTH;
            case WEST -> WEST;
            case EAST -> EAST;
            default -> NORTH;
        };
    }

    @Override
    public void onBlockAdded(BlockState state, World world, BlockPos pos, BlockState oldState, boolean notify) {
        world.scheduleBlockTick(pos, this, 100);
    }

    @Override
    public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        boolean night = world.isNight();
        if (state.get(LIT) != night) {
            world.setBlockState(pos, state.with(LIT, night), Block.NOTIFY_ALL);
        }
        world.scheduleBlockTick(pos, this, 100);
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        if (state.get(LIT) && random.nextInt(3) == 0) {
            world.addParticle(ModParticles.DREAM_DUST, pos.getX() + random.nextDouble(), pos.getY() + 0.3 + random.nextDouble() * 0.9, pos.getZ() + random.nextDouble(), 0.0, 0.015, 0.0);
        }
    }

    /** Moon water poured on the headboard washes the dark stains off it. */
    @Override
    public net.minecraft.util.ActionResult onUse(BlockState state, net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.entity.player.PlayerEntity player,
                                                net.minecraft.util.Hand hand, net.minecraft.util.hit.BlockHitResult hit) {
        net.minecraft.item.ItemStack held = player.getStackInHand(hand);
        if (!held.isOf(com.windykindy49.dreamrift.registry.ModItems.MOON_WATER)) {
            // the note with the gifts of the morning lies here until one of them is taken
            if (player instanceof net.minecraft.server.network.ServerPlayerEntity sp && hand == net.minecraft.util.Hand.MAIN_HAND && held.isEmpty()) {
                com.windykindy49.dreamrift.core.Dreamer d = com.windykindy49.dreamrift.core.DreamerState.peek(sp.getServer(), sp.getUuid());
                if (d != null && !d.gifts.isEmpty()) {
                    com.windykindy49.dreamrift.core.Gifts.offer(sp, d);
                    return net.minecraft.util.ActionResult.CONSUME;
                }
            }
            return net.minecraft.util.ActionResult.PASS;
        }
        if (world instanceof net.minecraft.server.world.ServerWorld sw) {
            if (!com.windykindy49.dreamrift.core.Seepage.wash(sw, pos)) {
                return net.minecraft.util.ActionResult.PASS;
            }
            if (!player.getAbilities().creativeMode) {
                held.decrement(1);
                net.minecraft.item.ItemStack bottle = new net.minecraft.item.ItemStack(net.minecraft.item.Items.GLASS_BOTTLE);
                if (!player.getInventory().insertStack(bottle)) {
                    player.dropItem(bottle, false);
                }
            }
            sw.playSound(null, pos, net.minecraft.sound.SoundEvents.ITEM_BOTTLE_EMPTY, net.minecraft.sound.SoundCategory.BLOCKS, 1.0F, 1.2F);
            sw.spawnParticles(com.windykindy49.dreamrift.registry.ModParticles.DREAM_DUST, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 20, 0.4, 0.4, 0.4, 0.02);
        }
        return net.minecraft.util.ActionResult.success(world.isClient());
    }

    @Override
    public void onStateReplaced(BlockState state, net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, BlockState newState, boolean moved) {
        if (!state.isOf(newState.getBlock()) && world instanceof net.minecraft.server.world.ServerWorld sw) {
            com.windykindy49.dreamrift.core.Seepage.forget(sw, pos);
        }
        super.onStateReplaced(state, world, pos, newState, moved);
    }
}
