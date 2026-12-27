package com.windykindy49.dreamrift.quiet.block;

import com.windykindy49.dreamrift.quiet.QuietThings;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.Blocks;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

/** A plant that has dreamt a whole night through, and has grown to twice its size over it. What it is one sees; it bears twice as much as it would, and only once. */
public class GiantCropBlock extends BlockWithEntity {
    /** How many times as much it bears. */
    public static int BEARS = 2;
    private static final VoxelShape SHAPE = Block.createCuboidShape(-3, 0, -3, 19, 26, 19);

    public GiantCropBlock(Settings settings) {
        super(settings);
    }

    /** What stands there becomes twice as large. */
    public static void grows(ServerWorld world, BlockPos at, BlockState ripe) {
        world.setBlockState(at, QuietThings.GIANT.getDefaultState(), Block.NOTIFY_ALL);
        if (world.getBlockEntity(at) instanceof Was w) {
            w.set(ripe);
        }
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.INVISIBLE;
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Override
    public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
        BlockState under = world.getBlockState(pos.down());
        return under.getBlock() instanceof FarmlandBlock || under.isOf(Blocks.SOUL_SAND) || under.isSideSolidFullSquare(world, pos.down(), Direction.UP);
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState other, WorldAccess world, BlockPos pos, BlockPos at) {
        return direction == Direction.DOWN && !state.canPlaceAt(world, pos) ? Blocks.AIR.getDefaultState() : super.getStateForNeighborUpdate(state, direction, other, world, pos, at);
    }

    @Override
    public List<ItemStack> getDroppedStacks(BlockState state, LootContextParameterSet.Builder builder) {
        List<ItemStack> out = new ArrayList<>();
        if (builder.getOptional(LootContextParameters.BLOCK_ENTITY) instanceof Was w && !w.was.isAir()) {
            for (int n = 0; n < BEARS; n++) {
                out.addAll(w.was.getDroppedStacks(builder));
            }
        }
        return out;
    }

    @Override
    public ItemStack getPickStack(BlockView world, BlockPos pos, BlockState state) {
        return world.getBlockEntity(pos) instanceof Was w ? w.was.getBlock().getPickStack(world, pos, w.was) : ItemStack.EMPTY;
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new Was(pos, state);
    }

    /** What it was before. */
    public static final class Was extends BlockEntity {
        private BlockState was = Blocks.WHEAT.getDefaultState();
        /** On the side of whoever looks: how far it has grown yet. */
        public float grown;

        public Was(BlockPos pos, BlockState state) {
            super(QuietThings.GIANT_WAS, pos, state);
        }

        public BlockState was() {
            return this.was;
        }

        void set(BlockState now) {
            this.was = now;
            this.markDirty();
            if (this.world != null) {
                this.world.updateListeners(this.pos, this.getCachedState(), this.getCachedState(), Block.NOTIFY_LISTENERS);
            }
        }

        @Override
        public void readNbt(NbtCompound nbt) {
            super.readNbt(nbt);
            this.was = NbtHelper.toBlockState(Registries.BLOCK.getReadOnlyWrapper(), nbt.getCompound("was"));
        }

        @Override
        protected void writeNbt(NbtCompound nbt) {
            super.writeNbt(nbt);
            nbt.put("was", NbtHelper.fromBlockState(this.was));
        }

        @Override
        public NbtCompound toInitialChunkDataNbt() {
            return this.createNbt();
        }

        @Override
        public Packet<ClientPlayPacketListener> toUpdatePacket() {
            return BlockEntityUpdateS2CPacket.create(this);
        }
    }
}
