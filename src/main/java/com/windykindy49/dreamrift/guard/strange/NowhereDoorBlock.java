package com.windykindy49.dreamrift.guard.strange;

import com.windykindy49.dreamrift.core.Sonnik;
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
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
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

/** A door in its frame, and no wall about it. What is behind it is another one like it, wherever that may stand. */
public class NowhereDoorBlock extends BlockWithEntity {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    public static final EnumProperty<DoubleBlockHalf> HALF = Properties.DOUBLE_BLOCK_HALF;
    /** There is light under it: it leads somewhere, and it is not locked. */
    public static final BooleanProperty LIT = Properties.LIT;
    private static final VoxelShape ACROSS = Block.createCuboidShape(0.0, 0.0, 6.0, 16.0, 16.0, 10.0), ALONG = Block.createCuboidShape(6.0, 0.0, 0.0, 10.0, 16.0, 16.0);

    public NowhereDoorBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH).with(HALF, DoubleBlockHalf.LOWER).with(LIT, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF, LIT);
    }

    static BlockPos lower(BlockState state, BlockPos pos) {
        return state.get(HALF) == DoubleBlockHalf.LOWER ? pos : pos.down();
    }

    static NowhereDoorEntity entity(BlockView world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        return state.getBlock() instanceof NowhereDoorBlock && world.getBlockEntity(lower(state, pos)) instanceof NowhereDoorEntity d ? d : null;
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
            // (the second of a pair does its work together with the first, and is not counted)
            if (!allowed || (NowhereDoorEntity.alone(here) || NowhereDoors.of(here.getServer()).lone(p.getUuid()) == null) && !Muster.room(p, pos)) {
                p.currentScreenHandler.syncState();
                return null;
            }
        }
        return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
    }

    @Override
    public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
        BlockPos under = pos.down();
        BlockState below = world.getBlockState(under);
        return state.get(HALF) == DoubleBlockHalf.LOWER ? below.isSideSolidFullSquare(world, under, Direction.UP) : below.isOf(this);
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.onPlaced(world, pos, state, placer, stack);
        world.setBlockState(pos.up(), state.with(HALF, DoubleBlockHalf.UPPER), Block.NOTIFY_ALL);
        if (placer instanceof PlayerEntity p && world instanceof ServerWorld here && world.getBlockEntity(pos) instanceof NowhereDoorEntity d) {
            d.hung(here, p.getUuid());
        }
        if (placer instanceof ServerPlayerEntity p) {
            Sonnik.learn(p, "guard_door");
            Sonnik.learn(p, "guard_muster");
        }
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighbour, WorldAccess world, BlockPos pos, BlockPos from) {
        boolean low = state.get(HALF) == DoubleBlockHalf.LOWER;
        if (direction == (low ? Direction.UP : Direction.DOWN)) {
            return neighbour.isOf(this) && neighbour.get(HALF) != state.get(HALF) ? state : Blocks.AIR.getDefaultState();
        }
        return low && direction == Direction.DOWN && !this.canPlaceAt(state, world, pos) ? Blocks.AIR.getDefaultState() : super.getStateForNeighborUpdate(state, direction, neighbour, world, pos, from);
    }

    /** (as doors have it: whoever breaks the upper half in creative mode, or without the tool for it, takes nothing home) */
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
        if (world instanceof ServerWorld here && !now.isOf(this) && state.get(HALF) == DoubleBlockHalf.LOWER && !Owls.dreamt(here)) {
            NowhereDoorEntity.gone(here, pos);
        }
        super.onStateReplaced(state, world, pos, now, moved);
    }

    /** One that is only dreamt is not to be had. And one that is taken up by whoever has got the better of the Bogey keeps in mind how long it was to stay locked. */
    @SuppressWarnings("deprecation")
    @Override
    public List<ItemStack> getDroppedStacks(BlockState state, LootContextParameterSet.Builder builder) {
        if (Owls.dreamt(builder.getWorld())) {
            return List.of();
        }
        List<ItemStack> as = super.getDroppedStacks(state, builder);
        if (builder.getOptional(LootContextParameters.BLOCK_ENTITY) instanceof NowhereDoorEntity d && Muster.won(builder.getWorld().getServer(), d.owner(), Muster.Won.BOGEY)) {
            for (ItemStack s : as) {
                if (s.isOf(Strange.NOWHERE_DOOR_ITEM)) {
                    s.getOrCreateSubNbt(BlockItem.BLOCK_ENTITY_TAG_KEY).putInt("Left", d.left());
                }
            }
        }
        return as;
    }

    // ------------------------------------------------------------------------------------------------ what it is to whoever stands before it

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return state.get(FACING).getAxis() == Direction.Axis.Z ? ACROSS : ALONG;
    }

    /** It can see out of itself. */
    @Override
    public VoxelShape getCameraCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return VoxelShapes.empty();
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos, NavigationType type) {
        return false;
    }

    /** It lets no people through. It opens a hand's breadth, and shuts before one's nose. */
    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        NowhereDoorEntity d = entity(world, pos);
        if (d != null && world instanceof ServerWorld here) {
            d.tried(here, player.getPos());
        }
        return ActionResult.success(world.isClient());
    }

    /** A beast that is led to it, or pushed against it, goes in as well. */
    @Override
    public void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
        NowhereDoorEntity d = world instanceof ServerWorld ? entity(world, pos) : null;
        if (d != null) {
            d.touched((ServerWorld)world, entity);
        }
    }

    @Override
    public boolean hasComparatorOutput(BlockState state) {
        return true;
    }

    /** All or nothing: whether it would let somebody in now. */
    @Override
    public int getComparatorOutput(BlockState state, World world, BlockPos pos) {
        BlockState low = world.getBlockState(lower(state, pos));
        return low.isOf(this) && low.get(LIT) ? 15 : 0;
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
        return state.get(HALF) == DoubleBlockHalf.LOWER ? new NowhereDoorEntity(pos, state) : null;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return checkType(type, Strange.NOWHERE_DOOR_ENTITY, world.isClient() ? NowhereDoorEntity::shown : NowhereDoorEntity::watches);
    }
}
