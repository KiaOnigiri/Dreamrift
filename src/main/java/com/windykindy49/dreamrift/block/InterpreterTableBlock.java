package com.windykindy49.dreamrift.block;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Interpreter;
import com.windykindy49.dreamrift.item.DreamFragmentItem;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/**
 * The interpreter's table. It works while a Sonnik lies on it: three scraps of the dream of one kind of creature fold into a page
 * or into a map to the nearest place of dreams, and a scrap of a nightmare gives away the rule of that nightmare.
 */
public class InterpreterTableBlock extends HorizontalFacingBlock {
    public static final BooleanProperty BOOK = BooleanProperty.of("book");
    private static final VoxelShape SHAPE = VoxelShapes.union(Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 2.0, 16.0), Block.createCuboidShape(4.0, 2.0, 4.0, 12.0, 12.0, 12.0),
        Block.createCuboidShape(0.0, 12.0, 0.0, 16.0, 15.0, 16.0));

    public InterpreterTableBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, net.minecraft.util.math.Direction.NORTH).with(BOOK, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, BOOK);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        ItemStack held = player.getStackInHand(hand);
        boolean book = state.get(BOOK);
        if (!book && held.isOf(ModItems.SONNIK)) {
            if (!world.isClient()) {
                world.setBlockState(pos, state.with(BOOK, true), Block.NOTIFY_ALL);
                if (!player.getAbilities().creativeMode) {
                    held.decrement(1);
                }
                world.playSound(null, pos, net.minecraft.sound.SoundEvents.ITEM_BOOK_PUT, SoundCategory.BLOCKS, 1.0F, 1.0F);
            }
            return ActionResult.success(world.isClient());
        }
        if (book && held.isEmpty() && player.isSneaking()) {
            if (!world.isClient()) {
                world.setBlockState(pos, state.with(BOOK, false), Block.NOTIFY_ALL);
                player.setStackInHand(hand, new ItemStack(ModItems.SONNIK));
                world.playSound(null, pos, net.minecraft.sound.SoundEvents.ITEM_BOOK_PAGE_TURN, SoundCategory.BLOCKS, 1.0F, 1.0F);
            }
            return ActionResult.success(world.isClient());
        }
        // three shards of what one kind of creature remembers fold into a map to the place
        if (com.windykindy49.dreamrift.core.Remembered.is(held)) {
            if (world.isClient()) {
                return ActionResult.SUCCESS;
            }
            ServerPlayerEntity folder = (ServerPlayerEntity)player;
            if (!book) {
                folder.sendMessage(Text.translatable("message.dreamrift.table.no_book"), true);
                return ActionResult.FAIL;
            }
            ItemStack map = com.windykindy49.dreamrift.core.Remembered.fold(folder, held);
            if (map == null) {
                return ActionResult.FAIL;
            }
            Block.dropStack(world, pos.up(), map);
            world.playSound(null, pos, net.minecraft.sound.SoundEvents.ITEM_BOOK_PAGE_TURN, SoundCategory.BLOCKS, 1.0F, 0.8F);
            return ActionResult.SUCCESS;
        }
        boolean scrap = held.isOf(ModItems.DREAM_FRAGMENT), fear = held.isOf(ModItems.NIGHTMARE_SCRAP);
        if (!scrap && !fear) {
            return ActionResult.PASS;
        }
        if (world.isClient()) {
            return ActionResult.SUCCESS;
        }
        ServerPlayerEntity sp = (ServerPlayerEntity)player;
        if (!book) {
            sp.sendMessage(Text.translatable("message.dreamrift.table.no_book"), true);
            return ActionResult.FAIL;
        }
        Dreamer d = DreamerState.of(sp);
        if (fear) {
            java.util.List<Text> hint = Interpreter.hint(sp, d);
            if (!player.getAbilities().creativeMode) {
                held.decrement(1);
            }
            if (hint == null) {
                sp.sendMessage(Text.translatable("message.dreamrift.hint.none"), true);
            } else {
                com.windykindy49.dreamrift.net.Net.sheet(sp, hint);
            }
        } else {
            int need = Interpreter.need(d);
            if (held.getCount() < need || DreamFragmentItem.mob(held) == null) {
                sp.sendMessage(Text.translatable("message.dreamrift.table.need", need), true);
                return ActionResult.FAIL;
            }
            ItemStack out = Interpreter.fold((ServerWorld)world, pos, sp, d, held);
            if (!player.getAbilities().creativeMode) {
                held.decrement(need);
            }
            Block.dropStack(world, pos.up(), out);
        }
        world.playSound(null, pos, ModSounds.PAGE_TURN, SoundCategory.BLOCKS, 1.0F, 0.8F);
        ((ServerWorld)world).spawnParticles(com.windykindy49.dreamrift.registry.ModParticles.DREAM_DUST, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 16, 0.3, 0.2, 0.3, 0.02);
        return ActionResult.SUCCESS;
    }

    @Override
    public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.isOf(newState.getBlock()) && state.get(BOOK)) {
            Block.dropStack(world, pos, new ItemStack(ModItems.SONNIK));
        }
        super.onStateReplaced(state, world, pos, newState, moved);
    }
}
