package com.windykindy49.dreamrift.quiet.block;

import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.quiet.entity.SeatEntity;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** The chair of a watch: with a high back, and a pillow on it. By day one sits on it as on any chair; by night, beside somebody who sleeps, one nods off. */
public class ChairBlock extends HorizontalFacingBlock implements BlockEntityProvider {
    /** Whether the pillow lies on it: on the island it is in one's hands. */
    public static final BooleanProperty PILLOW = BooleanProperty.of("pillow");
    private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Direction.class);

    public ChairBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.getStateManager().getDefaultState().with(FACING, Direction.NORTH).with(PILLOW, true));
    }

    static {
        // (it looks the way whoever sits on it does; its back is behind them)
        SHAPES.put(Direction.NORTH, VoxelShapes.union(Block.createCuboidShape(2, 0, 2, 14, 8, 14), Block.createCuboidShape(2, 8, 12, 14, 16, 14)));
        SHAPES.put(Direction.SOUTH, VoxelShapes.union(Block.createCuboidShape(2, 0, 2, 14, 8, 14), Block.createCuboidShape(2, 8, 2, 14, 16, 4)));
        SHAPES.put(Direction.WEST, VoxelShapes.union(Block.createCuboidShape(2, 0, 2, 14, 8, 14), Block.createCuboidShape(12, 8, 2, 14, 16, 14)));
        SHAPES.put(Direction.EAST, VoxelShapes.union(Block.createCuboidShape(2, 0, 2, 14, 8, 14), Block.createCuboidShape(2, 8, 2, 4, 16, 14)));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, PILLOW);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPES.get(state.get(FACING));
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos, NavigationType type) {
        return false;
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (player.isSneaking()) {
            // (in old hands it folds up, and goes into a pocket)
            return hand == Hand.MAIN_HAND && player.getStackInHand(hand).isEmpty() && world.getBlockEntity(pos) instanceof Kept k && player.getUuid().equals(k.owner) && SeatEntity.free(world, pos)
                ? player instanceof ServerPlayerEntity p ? folds(p, pos) ? ActionResult.SUCCESS : ActionResult.PASS : ActionResult.CONSUME : ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity p) {
            return SeatEntity.sit(p, pos, state.get(FACING).asRotation()) ? ActionResult.SUCCESS : ActionResult.CONSUME;
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.onPlaced(world, pos, state, placer, stack);
        if (!world.isClient() && placer instanceof PlayerEntity && world.getBlockEntity(pos) instanceof Kept k) {
            k.owner = placer.getUuid();
            k.markDirty();
        }
    }

    /** Whoever has stood a hundred watches knows how a chair is folded. */
    private static boolean folds(ServerPlayerEntity p, BlockPos pos) {
        if (com.windykindy49.dreamrift.quiet.QuietWorld.is(p.getWorld()) || !com.windykindy49.dreamrift.quiet.Quiet.veteran(p)) {
            return false;
        }
        p.getWorld().removeBlock(pos, false);
        p.getWorld().playSound(null, pos, QuietThings.SITS, net.minecraft.sound.SoundCategory.BLOCKS, 0.8F, 1.4F);
        p.getInventory().offerOrDrop(new ItemStack(QuietThings.FOLDING));
        return true;
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new Kept(pos, state);
    }

    @Override
    public <T extends BlockEntity> net.minecraft.block.entity.BlockEntityTicker<T> getTicker(World world, BlockState state, net.minecraft.block.entity.BlockEntityType<T> type) {
        return world.isClient() || type != QuietThings.CHAIR_KEPT ? null : (w, p, s, b) -> ((Kept)b).tick((net.minecraft.server.world.ServerWorld)w, p);
    }

    /** Whose chair it is: who has set it there says whom may be watched over from it. */
    public static class Kept extends BlockEntity {
        public UUID owner;
        /** Whether it is one that folds up again by itself as soon as nobody sits on it. */
        public boolean folding;
        private int empty;

        void tick(net.minecraft.server.world.ServerWorld world, BlockPos pos) {
            if (!this.folding || world.getTime() % 5L != 0L || com.windykindy49.dreamrift.quiet.QuietWorld.is(world)) {
                return;
            }
            this.empty = SeatEntity.free(world, pos) ? this.empty + 1 : 0;
            if (this.empty > 3) {
                PlayerEntity by = this.owner == null ? null : world.getPlayerByUuid(this.owner);
                ItemStack it = new ItemStack(QuietThings.FOLDING);
                world.removeBlock(pos, false);
                world.playSound(null, pos, QuietThings.SITS, net.minecraft.sound.SoundCategory.BLOCKS, 0.8F, 1.4F);
                if (by != null && by.squaredDistanceTo(net.minecraft.util.math.Vec3d.ofCenter(pos)) < 400.0) {
                    by.getInventory().offerOrDrop(it);
                } else {
                    Block.dropStack(world, pos, it);
                }
            }
        }

        public Kept(BlockPos pos, BlockState state) {
            super(QuietThings.CHAIR_KEPT, pos, state);
        }

        @Override
        public void readNbt(NbtCompound nbt) {
            super.readNbt(nbt);
            this.owner = nbt.containsUuid("Owner") ? nbt.getUuid("Owner") : null;
            this.folding = nbt.getBoolean("Folding");
        }

        @Override
        protected void writeNbt(NbtCompound nbt) {
            super.writeNbt(nbt);
            if (this.owner != null) {
                nbt.putUuid("Owner", this.owner);
            }
            if (this.folding) {
                nbt.putBoolean("Folding", true);
            }
        }
    }
}
