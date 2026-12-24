package com.windykindy49.dreamrift.block;

import com.windykindy49.dreamrift.item.DreamEssenceItem;
import com.windykindy49.dreamrift.registry.ModBlockEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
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

/** A mobile of dreams over the bed. With the essence of some creature's dream set in it, the next dreams of the one who sleeps below get one more island: out of that creature's dream. */
public class DreamMobileBlock extends BlockWithEntity {
    public static final BooleanProperty FILLED = BooleanProperty.of("filled");
    private static final VoxelShape SHAPE = Block.createCuboidShape(2.0, 3.0, 2.0, 14.0, 16.0, 14.0);

    public DreamMobileBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(FILLED, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FILLED);
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return VoxelShapes.empty();
    }

    @Override
    public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
        return Block.sideCoversSmallSquare(world, pos.up(), Direction.DOWN);
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState, WorldAccess world, BlockPos pos, BlockPos neighborPos) {
        return direction == Direction.UP && !state.canPlaceAt(world, pos) ? net.minecraft.block.Blocks.AIR.getDefaultState() : state;
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new Entity(pos, state);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!(world.getBlockEntity(pos) instanceof Entity be)) {
            return ActionResult.PASS;
        }
        ItemStack held = player.getStackInHand(hand);
        if (held.isOf(ModItems.DREAM_ESSENCE) && DreamEssenceItem.mob(held) != null) {
            if (!world.isClient()) {
                ItemStack old = be.essence;
                be.essence = held.split(1);
                if (!old.isEmpty() && !player.getInventory().insertStack(old)) {
                    player.dropItem(old, false);
                }
                be.markDirty();
                world.setBlockState(pos, state.with(FILLED, true), Block.NOTIFY_ALL);
                world.playSound(null, pos, com.windykindy49.dreamrift.registry.ModSounds.MOBILE_RING, SoundCategory.BLOCKS, 1.0F, 1.0F);
            }
            return ActionResult.success(world.isClient());
        }
        if (held.isEmpty() && !be.essence.isEmpty()) {
            if (!world.isClient()) {
                player.setStackInHand(hand, be.essence);
                be.essence = ItemStack.EMPTY;
                be.markDirty();
                world.setBlockState(pos, state.with(FILLED, false), Block.NOTIFY_ALL);
                world.playSound(null, pos, com.windykindy49.dreamrift.registry.ModSounds.MOBILE_RING, SoundCategory.BLOCKS, 0.7F, 0.8F);
            }
            return ActionResult.success(world.isClient());
        }
        return ActionResult.PASS;
    }

    @Override
    public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.isOf(newState.getBlock())) {
            if (world.getBlockEntity(pos) instanceof Entity be && !be.essence.isEmpty()) {
                Block.dropStack(world, pos, be.essence);
            }
            super.onStateReplaced(state, world, pos, newState, moved);
        }
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        if (state.get(FILLED) && random.nextInt(3) == 0) {
            world.addParticle(ModParticles.DREAM_DUST, pos.getX() + 0.3 + random.nextDouble() * 0.4, pos.getY() + 0.3, pos.getZ() + 0.3 + random.nextDouble() * 0.4, 0.0, -0.01, 0.0);
        }
    }

    /** The kind of creature whose dream hangs over the place someone sleeps at, or null. */
    public static String essenceOver(World world, BlockPos bed) {
        for (BlockPos p : BlockPos.iterate(bed.add(-2, 1, -2), bed.add(2, 4, 2))) {
            if (world.getBlockState(p).getBlock() instanceof DreamMobileBlock && world.getBlockEntity(p) instanceof Entity be && !be.essence.isEmpty()) {
                return DreamEssenceItem.mob(be.essence);
            }
        }
        return null;
    }

    public static class Entity extends BlockEntity {
        public ItemStack essence = ItemStack.EMPTY;

        public Entity(BlockPos pos, BlockState state) {
            super(ModBlockEntities.MOBILE, pos, state);
        }

        @Override
        public void readNbt(NbtCompound nbt) {
            super.readNbt(nbt);
            this.essence = nbt.contains("Essence") ? ItemStack.fromNbt(nbt.getCompound("Essence")) : ItemStack.EMPTY;
        }

        @Override
        protected void writeNbt(NbtCompound nbt) {
            super.writeNbt(nbt);
            if (!this.essence.isEmpty()) {
                nbt.put("Essence", this.essence.writeNbt(new NbtCompound()));
            }
        }
    }
}
