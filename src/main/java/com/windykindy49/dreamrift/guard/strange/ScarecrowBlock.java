package com.windykindy49.dreamrift.guard.strange;

import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.guard.watch.Owls;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.Blocks;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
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

/** Two poles, one across the other, and somebody of straw on them. The poles are all that is always there. */
public class ScarecrowBlock extends BlockWithEntity {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    public static final EnumProperty<DoubleBlockHalf> HALF = Properties.DOUBLE_BLOCK_HALF;
    /** It minds players its master does not know as well. */
    public static final BooleanProperty STRANGERS = BooleanProperty.of("strangers");
    private static final VoxelShape POLE = Block.createCuboidShape(6.0, 0.0, 6.0, 10.0, 16.0, 10.0), TOP = Block.createCuboidShape(6.0, 0.0, 6.0, 10.0, 14.0, 10.0),
        ACROSS = VoxelShapes.union(TOP, Block.createCuboidShape(0.0, 8.0, 7.0, 16.0, 10.0, 9.0)), ALONG = VoxelShapes.union(TOP, Block.createCuboidShape(7.0, 8.0, 0.0, 9.0, 10.0, 16.0));

    public ScarecrowBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH).with(HALF, DoubleBlockHalf.LOWER).with(STRANGERS, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF, STRANGERS);
    }

    private static BlockPos lower(BlockState state, BlockPos pos) {
        return state.get(HALF) == DoubleBlockHalf.LOWER ? pos : pos.down();
    }

    public static ScarecrowEntity entity(BlockView world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        return state.getBlock() instanceof ScarecrowBlock && world.getBlockEntity(lower(state, pos)) instanceof ScarecrowEntity s ? s : null;
    }

    /** Sets up both halves of one, with nobody asked. */
    public static ScarecrowEntity stand(ServerWorld world, BlockPos pos, Direction facing) {
        BlockState s = Strange.SCARECROW.getDefaultState().with(FACING, facing);
        world.setBlockState(pos, s, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        world.setBlockState(pos.up(), s.with(HALF, DoubleBlockHalf.UPPER), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        return entity(world, pos);
    }

    // ------------------------------------------------------------------------------------------------ setting it up

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        BlockPos pos = ctx.getBlockPos();
        World world = ctx.getWorld();
        if (pos.getY() >= world.getTopY() - 1 || !world.getBlockState(pos.up()).canReplace(ctx)) {
            return null;
        }
        if (ctx.getPlayer() instanceof ServerPlayerEntity p && world instanceof ServerWorld here) {
            boolean allowed = Owls.allowed(p, here, pos);
            if (!allowed) {
                p.sendMessage(Text.translatable("message.dreamrift.guard.elsewhere"), true);
            }
            if (!allowed || !Muster.room(p, pos)) {
                p.currentScreenHandler.syncState();
                return null;
            }
        }
        NbtCompound kept = ctx.getStack().getSubNbt(BlockItem.BLOCK_ENTITY_TAG_KEY);
        return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite()).with(STRANGERS, kept != null && kept.getBoolean("Strangers"));
    }

    @Override
    public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
        BlockPos under = pos.down();
        BlockState below = world.getBlockState(under);
        return state.get(HALF) == DoubleBlockHalf.LOWER ? Block.sideCoversSmallSquare(world, under, Direction.UP) || below.isOf(Blocks.FARMLAND) : below.isOf(this);
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.onPlaced(world, pos, state, placer, stack);
        world.setBlockState(pos.up(), state.with(HALF, DoubleBlockHalf.UPPER), Block.NOTIFY_ALL);
        if (placer instanceof PlayerEntity p && world instanceof ServerWorld here && world.getBlockEntity(pos) instanceof ScarecrowEntity s) {
            s.put(here, p.getUuid());
        }
        if (placer instanceof ServerPlayerEntity p) {
            Sonnik.learn(p, "guard_scarecrow");
            Sonnik.learn(p, "guard_muster");
        }
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighbour, WorldAccess world, BlockPos pos, BlockPos from) {
        boolean low = state.get(HALF) == DoubleBlockHalf.LOWER;
        if (direction == (low ? Direction.UP : Direction.DOWN)) {
            return neighbour.isOf(this) && neighbour.get(HALF) != state.get(HALF) ? state.with(STRANGERS, neighbour.get(STRANGERS)) : Blocks.AIR.getDefaultState();
        }
        return low && direction == Direction.DOWN && !this.canPlaceAt(state, world, pos) ? Blocks.AIR.getDefaultState() : super.getStateForNeighborUpdate(state, direction, neighbour, world, pos, from);
    }

    /** (as doors have it: whoever breaks the upper half in creative mode takes nothing home) */
    @Override
    public void onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) {
        if (!world.isClient() && player.isCreative() && state.get(HALF) == DoubleBlockHalf.UPPER) {
            BlockPos under = pos.down();
            BlockState below = world.getBlockState(under);
            if (below.isOf(this) && below.get(HALF) == DoubleBlockHalf.LOWER) {
                world.setBlockState(under, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL | Block.SKIP_DROPS);
                world.syncWorldEvent(player, 2001, under, Block.getRawIdFromState(below));
            }
        }
        super.onBreak(world, pos, state, player);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState now, boolean moved) {
        if (world instanceof ServerWorld here && !now.isOf(this) && state.get(HALF) == DoubleBlockHalf.LOWER) {
            if (world.getBlockEntity(pos) instanceof ScarecrowEntity s) {
                s.falls(here);
            }
            if (!Owls.dreamt(here)) {
                Muster.leave(here, pos);
            }
        }
        super.onStateReplaced(state, world, pos, now, moved);
    }

    /** One that is only dreamt is not to be had. One that is taken up by whoever has got the better of the Bogey keeps in mind whom it was told to mind. */
    @SuppressWarnings("deprecation")
    @Override
    public List<ItemStack> getDroppedStacks(BlockState state, LootContextParameterSet.Builder builder) {
        if (Owls.dreamt(builder.getWorld())) {
            return List.of();
        }
        List<ItemStack> as = super.getDroppedStacks(state, builder);
        if (state.get(STRANGERS) && builder.getOptional(LootContextParameters.BLOCK_ENTITY) instanceof ScarecrowEntity s && Muster.won(builder.getWorld().getServer(), s.owner(), Muster.Won.BOGEY)) {
            for (ItemStack one : as) {
                if (one.isOf(Strange.SCARECROW_ITEM)) {
                    one.getOrCreateSubNbt(BlockItem.BLOCK_ENTITY_TAG_KEY).putBoolean("Strangers", true);
                }
            }
        }
        return as;
    }

    // ------------------------------------------------------------------------------------------------ what it is to whoever stands before it

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return state.get(HALF) == DoubleBlockHalf.LOWER ? POLE : state.get(FACING).getAxis() == Direction.Axis.Z ? ACROSS : ALONG;
    }

    /** The poles are thin, and nobody is kept from looking past them. */
    @Override
    public VoxelShape getCameraCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return VoxelShapes.empty();
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos, NavigationType type) {
        return false;
    }

    /** Somebody lays a hand on one that is nobody's, whatever they have in it. */
    public static ActionResult touch(World world, BlockPos pos, PlayerEntity player) {
        ScarecrowEntity s = entity(world, pos);
        if (player instanceof ServerPlayerEntity p && s != null && s.wild()) {
            s.touched(p);
        }
        return ActionResult.success(world.isClient());
    }

    /** Its master tells it whom it is to mind. */
    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        ScarecrowEntity s = entity(world, pos);
        if (s != null && s.wild()) {
            return touch(world, pos, player);
        }
        if (s == null || !player.getStackInHand(hand).isEmpty()) {
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity p) {
            if (s.owner() == null && !Owls.dreamt(p.getServerWorld())) {
                s.setOwner(p.getUuid());
            }
            if (!Foes.owner(p, s.owner())) {
                p.sendMessage(Text.translatable("message.dreamrift.scarecrow.not_yours", Foes.name(p.getServer(), s.owner())), true);
                return ActionResult.CONSUME;
            }
            boolean strangers = !state.get(STRANGERS);
            if (strangers && !StrangeBlockEntity.fair(p.getServer())) {
                p.sendMessage(Text.translatable("message.dreamrift.scarecrow.no_pvp"), true);
                return ActionResult.CONSUME;
            }
            world.setBlockState(pos, state.with(STRANGERS, strangers), Block.NOTIFY_ALL);
            world.playSound(null, pos, Strange.STRAW_RUSTLES, SoundCategory.BLOCKS, 0.7F, strangers ? 0.85F : 1.1F);
            p.sendMessage(Text.translatable("message.dreamrift.scarecrow." + (strangers ? "strangers" : "monsters")), true);
        }
        return ActionResult.success(world.isClient());
    }

    @Override
    public boolean hasComparatorOutput(BlockState state) {
        return true;
    }

    /** Whether anybody hangs on it now. */
    @Override
    public int getComparatorOutput(BlockState state, World world, BlockPos pos) {
        ScarecrowEntity s = entity(world, pos);
        return s == null || s.out() ? 0 : 15;
    }

    @Override
    public BlockState rotate(BlockState state, BlockRotation rotation) {
        return state.with(FACING, rotation.rotate(state.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, BlockMirror mirror) {
        return state.rotate(mirror.getRotation(state.get(FACING)));
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return state.get(HALF) == DoubleBlockHalf.LOWER ? new ScarecrowEntity(pos, state) : null;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return checkType(type, Strange.SCARECROW_ENTITY, world.isClient() ? ScarecrowEntity::shown : ScarecrowEntity::watches);
    }
}
