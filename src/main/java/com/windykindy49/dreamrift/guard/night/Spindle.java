package com.windykindy49.dreamrift.guard.night;

import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.stat.Stats;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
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

/** A spindle on three legs of brass. Thread is wound on it by hand, a click tells it whom to mind, and a signal of redstone keeps it still. What it does is {@link SpindleEntity}'s business. */
public class Spindle extends BlockWithEntity {
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
    private static final VoxelShape SHAPE = VoxelShapes.union(createCuboidShape(2.0, 0.0, 2.0, 14.0, 9.0, 14.0), createCuboidShape(4.0, 9.0, 4.0, 12.0, 16.0, 12.0));

    public Spindle(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, BlockRotation turn) {
        return state.with(FACING, turn.rotate(state.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, BlockMirror mirror) {
        return state.rotate(mirror.getRotation(state.get(FACING)));
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.ENTITYBLOCK_ANIMATED;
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
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new SpindleEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return checkType(type, NightGuards.SPINDLE_ENTITY, world.isClient() ? SpindleEntity::seen : SpindleEntity::tick);
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (placer instanceof PlayerEntity p && world.getBlockEntity(pos) instanceof SpindleEntity e) {
            e.belongs(p);
        }
    }

    @Override
    public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState now, boolean moved) {
        if (!now.isOf(this) && world instanceof ServerWorld w) {
            Muster.leave(w, pos);
        }
        super.onStateReplaced(state, world, pos, now, moved);
    }

    @Override
    public boolean hasComparatorOutput(BlockState state) {
        return true;
    }

    @Override
    public int getComparatorOutput(BlockState state, World world, BlockPos pos) {
        return world.getBlockEntity(pos) instanceof SpindleEntity e ? e.signal() : 0;
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (hand != Hand.MAIN_HAND || !(world.getBlockEntity(pos) instanceof SpindleEntity e)) {
            return ActionResult.PASS;
        }
        if (!(player instanceof ServerPlayerEntity p)) {
            return ActionResult.CONSUME;
        }
        ServerWorld w = (ServerWorld)world;
        if (e.dreamt()) {
            return ActionResult.CONSUME;
        }
        if (e.owner() == null) {
            e.belongs(p);
        }
        ItemStack held = p.getStackInHand(hand);
        boolean dream = held.isOf(ModItems.DREAM_THREAD), moon = held.isOf(ModItems.MOON_SPOOL), own = Foes.owner(p, e.owner()) || p.getAbilities().creativeMode;
        // a friend may wind thread on it; whom it minds is for its owner to say
        if (!own && (!(dream || moon) || Foes.stranger(p, e.owner()))) {
            w.playSound(null, pos, this.getSoundGroup(state).getHitSound(), SoundCategory.BLOCKS, 0.6F, 0.7F);
            p.sendMessage(Text.translatable("message.dreamrift.sentinel_spindle.not_yours"), true);
            return ActionResult.CONSUME;
        }
        if (dream || moon) {
            int wound = dream ? e.wind(SpindleEntity.DREAM, SpindleEntity.PER_THREAD, 1) : e.wind(SpindleEntity.MOON, SpindleEntity.PER_NOTCH, held.getMaxDamage() - held.getDamage());
            if (wound > 0) {
                p.incrementStat(Stats.USED.getOrCreateStat(held.getItem()));
                if (moon) {
                    held.damage(wound, p, q -> q.sendToolBreakStatus(hand));
                } else if (!p.getAbilities().creativeMode) {
                    held.decrement(1);
                }
                w.playSound(null, pos, NightGuards.SPINDLE_LOADS, SoundCategory.BLOCKS, 0.9F, 0.94F + w.random.nextFloat() * 0.1F);
                com.windykindy49.dreamrift.core.Sonnik.learn(p, "guard_spindle");
            }
            return ActionResult.CONSUME;
        }
        e.turnBead(p.isSneaking() ? -1 : 1);
        w.playSound(null, pos, NightGuards.SPINDLE_SETS, SoundCategory.BLOCKS, 0.8F, 0.92F + 0.09F * e.mode());
        return ActionResult.CONSUME;
    }

    /** One that is only dreamt of leaves nothing. */
    @Override
    public List<ItemStack> getDroppedStacks(BlockState state, LootContextParameterSet.Builder builder) {
        return !(builder.getOptional(LootContextParameters.BLOCK_ENTITY) instanceof SpindleEntity e) ? super.getDroppedStacks(state, builder) : e.dreamt() ? List.of() : e.takenUp(super.getDroppedStacks(state, builder));
    }

    /** One as it is taken away with thread on it: for the tab, and for checks. */
    static ItemStack wound(int kind) {
        ItemStack s = new ItemStack(NightGuards.SPINDLE_ITEM);
        NbtCompound n = new NbtCompound();
        n.putIntArray("Thread", new int[]{kind, SpindleEntity.CAPACITY});
        BlockItem.setBlockEntityNbt(s, NightGuards.SPINDLE_ENTITY, n);
        return s;
    }
}
