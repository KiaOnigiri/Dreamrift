package com.windykindy49.dreamrift.guard.kept;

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
import net.minecraft.item.ItemStack;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

/** A flower that takes a month to grow and is open for one night. What becomes of it in that night is {@link OneNightFlowerEntity}'s business; here is only what it looks like and where it stands. */
public final class OneNightFlower extends BlockWithEntity {
    /** A sprout, a small one, a large one, one with a bud; open, with little left of it, with half of it, and whole; and withered. */
    public static final IntProperty STAGE = IntProperty.of("stage", 0, 7);
    static final int BUD = 3, POOR = 4, WHOLE = 6, SPENT = 7;
    private static final int[] LIGHT = {0, 0, 0, 2, 8, 11, 14, 0};
    private static final VoxelShape[] SHAPES = {createCuboidShape(5.0, 0.0, 5.0, 11.0, 5.0, 11.0), createCuboidShape(3.0, 0.0, 3.0, 13.0, 8.0, 13.0), createCuboidShape(3.0, 0.0, 3.0, 13.0, 12.0, 13.0), createCuboidShape(3.0, 0.0, 3.0, 13.0, 16.0, 13.0),
        createCuboidShape(1.0, 0.0, 1.0, 15.0, 15.0, 15.0), createCuboidShape(1.0, 0.0, 1.0, 15.0, 15.0, 15.0), createCuboidShape(1.0, 0.0, 1.0, 15.0, 15.0, 15.0), createCuboidShape(3.0, 0.0, 3.0, 13.0, 12.0, 13.0)};

    public OneNightFlower(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(STAGE, 0));
    }

    static int light(BlockState state) {
        return LIGHT[state.get(STAGE)];
    }

    /** Whether it is open just now. */
    static boolean open(BlockState state) {
        return state.getBlock() instanceof OneNightFlower && state.get(STAGE) >= POOR && state.get(STAGE) <= WHOLE;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(STAGE);
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new OneNightFlowerEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return checkType(type, KeptThings.FLOWER_ENTITY, world.isClient() ? OneNightFlowerEntity::seen : OneNightFlowerEntity::tick);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPES[state.get(STAGE)];
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return VoxelShapes.empty();
    }

    @Override
    public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos, NavigationType type) {
        return true;
    }

    @Override
    public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
        return world.getBlockState(pos.down()).isIn(KeptThings.SOIL);
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighbour, WorldAccess world, BlockPos pos, BlockPos from) {
        return direction == Direction.DOWN && !state.canPlaceAt(world, pos) ? Blocks.AIR.getDefaultState() : state;
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (placer instanceof PlayerEntity p && world.getBlockEntity(pos) instanceof OneNightFlowerEntity e) {
            e.planted(p);
        }
    }

    /** Withered, it is picked with the bare hand: what is left in it is had, and its seeds. */
    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (state.get(STAGE) != SPENT || !(world.getBlockEntity(pos) instanceof OneNightFlowerEntity e)) {
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity p) {
            e.picked(p);
        }
        return ActionResult.success(world.isClient());
    }

    @Override
    public void onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) {
        if (player instanceof ServerPlayerEntity p && !p.isCreative() && world.getBlockEntity(pos) instanceof OneNightFlowerEntity e) {
            e.had(p);
        }
        super.onBreak(world, pos, state, player);
    }

    /** One that nobody has planted leaves nothing: it is only dreamt of. */
    @Override
    public List<ItemStack> getDroppedStacks(BlockState state, LootContextParameterSet.Builder builder) {
        return builder.getOptional(LootContextParameters.BLOCK_ENTITY) instanceof OneNightFlowerEntity e ? e.leaves() : super.getDroppedStacks(state, builder);
    }

    @Override
    public ItemStack getPickStack(BlockView world, BlockPos pos, BlockState state) {
        return new ItemStack(KeptThings.SEED);
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        if (open(state)) {
            // its scent, one could think, can be seen
            for (int i = 0; i < 1 + state.get(STAGE) - POOR; i++) {
                world.addParticle(KeptThings.POLLEN, pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.9, pos.getY() + 0.75 + random.nextDouble() * 0.3, pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.9, (random.nextDouble() - 0.5) * 0.02, 0.025 + random.nextDouble() * 0.03, (random.nextDouble() - 0.5) * 0.02);
            }
        }
    }
}
