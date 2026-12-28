package com.windykindy49.dreamrift.quiet.guards;

import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.guard.Dreamt;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.guard.night.Grounds;
import com.windykindy49.dreamrift.quiet.QuietWorld;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

/** What the guards made after the Night Watchman's plans have in common: each has been set by somebody, is on the roll of theirs, dozes where there is nobody to guard, and stands quite still before the great ones. */
public abstract class GuardBlock extends BlockWithEntity {
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
    private final VoxelShape shape;

    protected GuardBlock(Settings settings, VoxelShape shape) {
        super(settings);
        this.shape = shape;
        this.setDefaultState(this.getDefaultState().with(FACING, Direction.NORTH));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext context) {
        return Grounds.refused(context.getWorld(), context.getBlockPos(), context.getPlayer()) || Grounds.full(context.getPlayer(), context.getBlockPos()) ? null
            : this.getDefaultState().with(FACING, context.getHorizontalPlayerFacing().getOpposite());
    }

    /** Where nothing is anybody's for good. */
    static boolean dreamt(World world) {
        return QuietWorld.is(world) || DreamWorld.isDreamWorld(world);
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.onPlaced(world, pos, state, placer, stack);
        if (world instanceof ServerWorld w && world.getBlockEntity(pos) instanceof Post p) {
            p.owner = placer instanceof PlayerEntity ? placer.getUuid() : null;
            p.enters(w);
            p.markDirty();
        }
    }

    @Override
    public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState now, boolean moved) {
        if (!state.isOf(now.getBlock())) {
            if (world instanceof ServerWorld w) {
                if (world.getBlockEntity(pos) instanceof Post p) {
                    p.leaves(w);
                }
                Muster.leave(w, pos);
            }
        }
        super.onStateReplaced(state, world, pos, now, moved);
    }

    /** One that is only dreamt of leaves nothing. */
    @SuppressWarnings("deprecation")
    @Override
    public List<ItemStack> getDroppedStacks(BlockState state, LootContextParameterSet.Builder builder) {
        return builder.getOptional(LootContextParameters.BLOCK_ENTITY) instanceof Post p && Grounds.dreamt(builder.getWorld(), p.owner) ? List.of() : super.getDroppedStacks(state, builder);
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, net.minecraft.block.ShapeContext context) {
        return this.shape;
    }

    @Override
    public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
        return Grounds.bears(world, pos.down());
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighbor, WorldAccess world, BlockPos pos, BlockPos from) {
        return direction == Direction.DOWN && !state.canPlaceAt(world, pos) ? net.minecraft.block.Blocks.AIR.getDefaultState() : super.getStateForNeighborUpdate(state, direction, neighbor, world, pos, from);
    }

    @Override
    public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos, NavigationType type) {
        return false;
    }

    /** What each of them knows: whose it is, and whether it has anything to do just now. */
    public abstract static class Post extends BlockEntity implements Dreamt {
        protected UUID owner;

        protected Post(BlockEntityType<?> type, BlockPos pos, BlockState state) {
            super(type, pos, state);
        }

        /** The name it has on the roll. */
        private String name() {
            return this.getCachedState().getBlock().getTranslationKey();
        }

        void enters(ServerWorld world) {
            if (this.owner != null) {
                Muster.enter(world, this.pos, this.owner, this.name());
            }
        }

        /** It is taken away. */
        protected void leaves(ServerWorld world) {
        }

        /** Whether it is on duty: there is somebody to guard, and none of the great ones is about. */
        protected boolean minds(ServerWorld world) {
            Vec3d at = Vec3d.ofCenter(this.pos);
            return !Foes.hushed(world, at) && !Grounds.nightmare(world, this.pos) && Muster.attended(world, at, this.owner);
        }

        @Override
        public void readNbt(NbtCompound nbt) {
            super.readNbt(nbt);
            this.owner = nbt.containsUuid("Owner") ? nbt.getUuid("Owner") : null;
        }

        @Override
        protected void writeNbt(NbtCompound nbt) {
            super.writeNbt(nbt);
            if (this.owner != null) {
                nbt.putUuid("Owner", this.owner);
            }
        }

        @Override
        public NbtCompound toInitialChunkDataNbt() {
            return this.createNbt();
        }

        @Override
        public Packet<ClientPlayPacketListener> toUpdatePacket() {
            return BlockEntityUpdateS2CPacket.create(this);
        }

        protected void tells() {
            this.markDirty();
            if (this.world != null) {
                this.world.updateListeners(this.pos, this.getCachedState(), this.getCachedState(), Block.NOTIFY_LISTENERS);
            }
        }
    }
}
