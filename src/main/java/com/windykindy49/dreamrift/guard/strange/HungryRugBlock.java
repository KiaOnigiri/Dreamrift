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
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Hand;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

/** A rug by the threshold, one like any other. Whoever treads on it is rolled up in it. */
public class HungryRugBlock extends BlockWithEntity {
    /** What it is about. */
    public enum Mood implements StringIdentifiable {
        HUNGRY, HOLDS, FULL;

        @Override
        public String asString() {
            return this.name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    public static final EnumProperty<Mood> MOOD = EnumProperty.of("mood", Mood.class);
    /** Players its master does not know are held as monsters are. */
    public static final BooleanProperty STRANGERS = BooleanProperty.of("strangers");
    private static final VoxelShape FLAT = Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 1.0, 16.0), ROLL = Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 16.0, 16.0);
    /** Whoever is in it stands in a well, and does not jump out of it: its walls are as high as a fence. */
    private static final VoxelShape WELL = VoxelShapes.union(FLAT, Block.createCuboidShape(0.0, 0.0, 0.0, 1.0, 24.0, 16.0), Block.createCuboidShape(15.0, 0.0, 0.0, 16.0, 24.0, 16.0),
        Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 24.0, 1.0), Block.createCuboidShape(0.0, 0.0, 15.0, 16.0, 24.0, 16.0));

    public HungryRugBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH).with(MOOD, Mood.HUNGRY).with(STRANGERS, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, MOOD, STRANGERS);
    }

    // ------------------------------------------------------------------------------------------------ laying it

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        BlockPos pos = ctx.getBlockPos();
        if (ctx.getPlayer() instanceof ServerPlayerEntity p && ctx.getWorld() instanceof ServerWorld here) {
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
        return !world.isAir(pos.down());
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.onPlaced(world, pos, state, placer, stack);
        if (placer instanceof PlayerEntity p && world instanceof ServerWorld here && world.getBlockEntity(pos) instanceof HungryRugEntity r) {
            r.laid(here, p.getUuid());
        }
        if (placer instanceof ServerPlayerEntity p) {
            Sonnik.learn(p, "guard_rug");
            Sonnik.learn(p, "guard_muster");
        }
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighbour, WorldAccess world, BlockPos pos, BlockPos from) {
        return !state.canPlaceAt(world, pos) ? Blocks.AIR.getDefaultState() : super.getStateForNeighborUpdate(state, direction, neighbour, world, pos, from);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState now, boolean moved) {
        if (world instanceof ServerWorld here && !now.isOf(this)) {
            if (world.getBlockEntity(pos) instanceof HungryRugEntity r) {
                r.lies(here);
            }
            if (!Owls.dreamt(here)) {
                Muster.leave(here, pos);
            }
        }
        super.onStateReplaced(state, world, pos, now, moved);
    }

    /** One that is only dreamt is not to be had. One that is taken up by whoever has got the better of the Bogey keeps in mind how full it was, and whom it was told to mind. */
    @SuppressWarnings("deprecation")
    @Override
    public List<ItemStack> getDroppedStacks(BlockState state, LootContextParameterSet.Builder builder) {
        List<ItemStack> as = super.getDroppedStacks(state, builder);
        boolean here = builder.getOptional(LootContextParameters.BLOCK_ENTITY) instanceof HungryRugEntity w && w.wild();
        if (Owls.dreamt(builder.getWorld())) {
            return here ? as : List.of();
        }
        if (builder.getOptional(LootContextParameters.BLOCK_ENTITY) instanceof HungryRugEntity r && Muster.won(builder.getWorld().getServer(), r.owner(), Muster.Won.BOGEY)) {
            for (ItemStack s : as) {
                if (s.isOf(Strange.HUNGRY_RUG_ITEM)) {
                    s.getOrCreateSubNbt(BlockItem.BLOCK_ENTITY_TAG_KEY).putInt("Left", r.left());
                    if (state.get(STRANGERS)) {
                        s.getOrCreateSubNbt(BlockItem.BLOCK_ENTITY_TAG_KEY).putBoolean("Strangers", true);
                    }
                }
            }
        }
        return as;
    }

    /** One that is nobody's holds on to the floor until it has had enough. */
    @SuppressWarnings("deprecation")
    @Override
    public float calcBlockBreakingDelta(BlockState state, PlayerEntity player, BlockView world, BlockPos pos) {
        return world.getBlockEntity(pos) instanceof HungryRugEntity r && !r.tame() ? 0.0F : super.calcBlockBreakingDelta(state, player, world, pos);
    }

    @Override
    public void onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) {
        if (player instanceof ServerPlayerEntity p && world.getBlockEntity(pos) instanceof HungryRugEntity r && r.wild()) {
            RugFind.taken(p, pos);
        }
        super.onBreak(world, pos, state, player);
    }

    // ------------------------------------------------------------------------------------------------ what it is to whoever comes by

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return state.get(MOOD) == Mood.HOLDS ? ROLL : FLAT;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return state.get(MOOD) == Mood.HOLDS ? WELL : FLAT;
    }

    @Override
    public VoxelShape getCameraCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return FLAT;
    }

    /** While it lies there it is a rug and no more; rolled up it is drawn by its own hand. */
    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    /** Nobody who comes along takes it for anything else than a rug; but where somebody stands in it there is no way through. */
    @Override
    public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos, NavigationType type) {
        return type != NavigationType.WATER && state.get(MOOD) != Mood.HOLDS;
    }

    /** A pull at its fringe, and whoever is in it is out. Else its master tells it whom it is to mind. */
    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!(world.getBlockEntity(pos) instanceof HungryRugEntity rug) || !player.getStackInHand(hand).isEmpty()) {
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity p) {
            if (state.get(MOOD) == Mood.HOLDS) {
                rug.pulled(p);
                return ActionResult.CONSUME;
            }
            if (rug.wild()) {
                world.playSound(null, pos, Strange.RUG_STIRS, SoundCategory.BLOCKS, 0.7F, 1.0F);
                return ActionResult.CONSUME;
            }
            if (rug.owner() == null && !Owls.dreamt(p.getServerWorld())) {
                rug.setOwner(p.getUuid());
            }
            if (!Foes.owner(p, rug.owner())) {
                p.sendMessage(Text.translatable("message.dreamrift.hungry_rug.not_yours", Foes.name(p.getServer(), rug.owner())), true);
                return ActionResult.CONSUME;
            }
            boolean strangers = !state.get(STRANGERS);
            if (strangers && !HungryRugEntity.fair(p.getServer())) {
                p.sendMessage(Text.translatable("message.dreamrift.hungry_rug.no_pvp"), true);
                return ActionResult.CONSUME;
            }
            world.setBlockState(pos, state.with(STRANGERS, strangers), Block.NOTIFY_ALL);
            world.playSound(null, pos, Strange.RUG_STIRS, SoundCategory.BLOCKS, 0.7F, strangers ? 0.9F : 1.1F);
            p.sendMessage(Text.translatable("message.dreamrift.hungry_rug." + (strangers ? "strangers" : "monsters")), true);
        }
        return ActionResult.success(world.isClient());
    }

    @Override
    public boolean hasComparatorOutput(BlockState state) {
        return true;
    }

    /** All there is while somebody is in it; while it is full, less and less; and nothing when it is hungry again. */
    @Override
    public int getComparatorOutput(BlockState state, World world, BlockPos pos) {
        return switch (state.get(MOOD)) {
            case HUNGRY -> 0;
            case HOLDS -> 15;
            case FULL -> world.getBlockEntity(pos) instanceof HungryRugEntity r ? r.fills() : 0;
        };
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
        return new HungryRugEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return checkType(type, Strange.HUNGRY_RUG_ENTITY, world.isClient() ? HungryRugEntity::shown : HungryRugEntity::watches);
    }
}
