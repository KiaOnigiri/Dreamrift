package com.windykindy49.dreamrift.guard.watch;

import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.quiet.QuietGear;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.Waterloggable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationPropertyHelper;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

/** An owl hewn out of dreamstone. It sits down on whatever there is to sit on: a floor, a post, a wall, a slab of a roof. */
public class StoneOwlBlock extends BlockWithEntity implements Waterloggable {
    public static final IntProperty ROTATION = Properties.ROTATION;
    /** Whether it minds players it does not know, besides monsters: then its ears stand up. */
    public static final BooleanProperty STRANGERS = BooleanProperty.of("strangers");
    private static final VoxelShape[] SHAPES = new VoxelShape[17];

    static {
        for (int down = 0; down < SHAPES.length; down++) {
            SHAPES[down] = Block.createCuboidShape(4.0, -down, 4.0, 12.0, 15.0 - down, 12.0);
        }
    }

    public StoneOwlBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(ROTATION, 0).with(STRANGERS, false).with(Properties.WATERLOGGED, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(ROTATION, STRANGERS, Properties.WATERLOGGED);
    }

    /** By how much what it sits on is lower than a whole block, in sixteenths; -1 if there is nothing there to sit on. */
    public static int seat(BlockView world, BlockPos pos) {
        BlockPos under = pos.down();
        VoxelShape s = world.getBlockState(under).getSidesShape(world, under);
        double top = -1.0;
        for (double x : new double[]{0.4, 0.6}) {
            for (double z : new double[]{0.4, 0.6}) {
                top = Math.max(top, s.getEndingCoord(Direction.Axis.Y, x, z));
            }
        }
        return top < 0.45 ? -1 : Math.max(0, (int)Math.round(16.0 - top * 16.0));
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        if (ctx.getPlayer() instanceof ServerPlayerEntity p && ctx.getWorld() instanceof ServerWorld world) {
            boolean allowed = Owls.allowed(p, world, ctx.getBlockPos());
            if (!allowed) {
                p.sendMessage(Text.translatable("message.dreamrift.stone_owl.elsewhere"), true);
            }
            if (!allowed || !Muster.room(p, ctx.getBlockPos())) {
                // (their own game has taken it out of their hand already)
                p.currentScreenHandler.syncState();
                return null;
            }
        }
        return this.getDefaultState().with(ROTATION, RotationPropertyHelper.fromYaw(ctx.getPlayerYaw() + 180.0F)).with(Properties.WATERLOGGED, ctx.getWorld().getFluidState(ctx.getBlockPos()).getFluid() == Fluids.WATER);
    }

    @Override
    public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
        return seat(world, pos) >= 0;
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighbour, WorldAccess world, BlockPos pos, BlockPos from) {
        if (state.get(Properties.WATERLOGGED)) {
            world.scheduleFluidTick(pos, Fluids.WATER, Fluids.WATER.getTickRate(world));
        }
        return direction == Direction.DOWN && !this.canPlaceAt(state, world, pos) ? Blocks.AIR.getDefaultState() : super.getStateForNeighborUpdate(state, direction, neighbour, world, pos, from);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState now, boolean moved) {
        if (world instanceof ServerWorld here && !now.isOf(this)) {
            Muster.leave(here, pos);
        }
        super.onStateReplaced(state, world, pos, now, moved);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.get(Properties.WATERLOGGED) ? Fluids.WATER.getStill(false) : super.getFluidState(state);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPES[Math.max(0, seat(world, pos))];
    }

    /** One can see past it; and it can see out of itself. */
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

    @Override
    public BlockState rotate(BlockState state, BlockRotation rotation) {
        return state.with(ROTATION, rotation.rotate(state.get(ROTATION), 16));
    }

    @Override
    public BlockState mirror(BlockState state, BlockMirror mirror) {
        return state.with(ROTATION, mirror.mirror(state.get(ROTATION), 16));
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new StoneOwlBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return checkType(type, Watch.STONE_OWL_ENTITY, world.isClient() ? StoneOwlBlockEntity::shown : StoneOwlBlockEntity::watches);
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.onPlaced(world, pos, state, placer, stack);
        if (placer instanceof PlayerEntity p && world.getBlockEntity(pos) instanceof StoneOwlBlockEntity owl) {
            owl.setOwner(p.getUuid());
            if (world instanceof ServerWorld here) {
                if (!Owls.dreamt(here)) {
                    Muster.enter(here, pos, p.getUuid(), "block.dreamrift.stone_owl");
                }
                if (owl.minded() && Muster.won(here.getServer(), p.getUuid(), Muster.Won.BOGEY)) {
                    world.setBlockState(pos, state.with(STRANGERS, true), Block.NOTIFY_ALL);
                }
            }
        }
        if (placer instanceof ServerPlayerEntity p) {
            Sonnik.learn(p, "guard_owl");
            Sonnik.learn(p, "guard_muster");
        }
    }

    /** One that is only dreamt is not to be had: there is nothing to pick up where it stood. */
    @SuppressWarnings("deprecation")
    @Override
    public List<ItemStack> getDroppedStacks(BlockState state, LootContextParameterSet.Builder builder) {
        if (Owls.dreamt(builder.getWorld())) {
            return List.of();
        }
        List<ItemStack> as = super.getDroppedStacks(state, builder);
        if (as.isEmpty() || !(builder.getOptional(LootContextParameters.BLOCK_ENTITY) instanceof StoneOwlBlockEntity owl)) {
            return as;
        }
        if (Muster.won(builder.getWorld().getServer(), owl.owner(), Muster.Won.BOGEY)) {
            as.stream().filter(s -> s.isOf(Watch.STONE_OWL_ITEM)).forEach(s -> StoneOwlBlockEntity.keep(s, state.get(STRANGERS), owl.lens()));
        } else if (owl.lens()) {
            as = new java.util.ArrayList<>(as);
            as.add(new ItemStack(QuietGear.LENS));
        }
        return as;
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!(world.getBlockEntity(pos) instanceof StoneOwlBlockEntity owl) || !owl.lens() && player.getStackInHand(hand).isOf(QuietGear.LENS)) {
            // (what is held out to it then is for the thing itself to say)
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity p) {
            if (owl.owner() == null && !Owls.dreamt(world)) {
                owl.setOwner(p.getUuid());
            }
            // it looks at whoever has laid a hand on it
            world.addSyncedBlockEvent(pos, this, StoneOwlBlockEntity.TOUCHED, 0);
            if (!Foes.owner(p, owl.owner())) {
                p.sendMessage(Text.translatable("message.dreamrift.stone_owl.not_yours", Foes.name(p.getServer(), owl.owner())), true);
                return ActionResult.CONSUME;
            }
            boolean strangers = !state.get(STRANGERS);
            world.setBlockState(pos, state.with(STRANGERS, strangers), Block.NOTIFY_ALL);
            world.playSound(null, pos, Watch.OWL_RUFFLES, SoundCategory.BLOCKS, 0.8F, strangers ? 1.08F : 0.92F);
            p.sendMessage(Text.translatable("message.dreamrift.stone_owl." + (strangers ? "strangers" : "monsters")), true);
        }
        return ActionResult.success(world.isClient());
    }

    @Override
    public boolean hasComparatorOutput(BlockState state) {
        return true;
    }

    @Override
    public int getComparatorOutput(BlockState state, World world, BlockPos pos) {
        return world.getBlockEntity(pos) instanceof StoneOwlBlockEntity owl ? Math.min(15, owl.noticed()) : 0;
    }
}
