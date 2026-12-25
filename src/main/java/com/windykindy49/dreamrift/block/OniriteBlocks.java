package com.windykindy49.dreamrift.block;

import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Onirite;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.registry.ModBlockEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** The things made of ripe onirite that are set down: the twin chest and the globe with a dream in it. */
public final class OniriteBlocks {
    private OniriteBlocks() {
    }

    /**
     * A twin chest. It is set down in the waking world, and its twin stands in its owner's own dream: nine places that are the same nine
     * places in both. Anyone can open or break the waking one. The twin in the dream opens to its owner, and to a guest only where the
     * rules of the server allow it and the rift is not sealed.
     */
    public static class TwinChest extends BlockWithEntity {
        public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
        private static final VoxelShape SHAPE = Block.createCuboidShape(1.0, 0.0, 1.0, 15.0, 12.0, 15.0);

        public TwinChest(Settings settings) {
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
        public BlockState rotate(BlockState state, BlockRotation rotation) {
            return state.with(FACING, rotation.rotate(state.get(FACING)));
        }

        @Override
        public BlockState mirror(BlockState state, BlockMirror mirror) {
            return state.rotate(mirror.getRotation(state.get(FACING)));
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public BlockRenderType getRenderType(BlockState state) {
            return BlockRenderType.MODEL;
        }

        @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new TwinEntity(pos, state);
        }

        @Override
        public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
            if (!world.isClient() && placer instanceof ServerPlayerEntity player && world.getBlockEntity(pos) instanceof TwinEntity be) {
                be.owner = player.getUuid();
                be.markDirty();
                Onirite.twinPlaced(player, pos);
            }
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!world.isClient() && player instanceof ServerPlayerEntity sp && world.getBlockEntity(pos) instanceof TwinEntity be && be.owner != null) {
                Onirite.openTwin(sp, be.owner, pos);
            }
            return ActionResult.success(world.isClient());
        }

        /** The twin in a dream is not to be broken: it is not really there. */
        @Override
        public float calcBlockBreakingDelta(BlockState state, PlayerEntity player, BlockView world, BlockPos pos) {
            return player.getWorld() != null && DreamWorld.isDreamWorld(player.getWorld()) ? 0.0F : super.calcBlockBreakingDelta(state, player, world, pos);
        }

        @Override
        public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
            if (!state.isOf(newState.getBlock())) {
                if (world instanceof ServerWorld sw && !DreamWorld.isDreamWorld(world) && !Plane.is(world) && world.getBlockEntity(pos) instanceof TwinEntity be && be.owner != null) {
                    Onirite.twinBroken(sw, be.owner, pos);
                }
                super.onStateReplaced(state, world, pos, newState, moved);
            }
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (random.nextInt(6) == 0) {
                world.addParticle(ModParticles.DREAM_DUST, pos.getX() + 0.2 + random.nextDouble() * 0.6, pos.getY() + 0.8, pos.getZ() + 0.2 + random.nextDouble() * 0.6, 0.0, 0.012, 0.0);
            }
        }
    }

    public static class TwinEntity extends BlockEntity {
        public UUID owner;

        public TwinEntity(BlockPos pos, BlockState state) {
            super(ModBlockEntities.TWIN_CHEST, pos, state);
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
    }

    /** A globe with a dream in it: a piece of one's own dream, five blocks each way, kept under glass and shown small in the waking world. */
    public static class DreamGlobe extends BlockWithEntity {
        private static final VoxelShape SHAPE = Block.createCuboidShape(2.0, 0.0, 2.0, 14.0, 14.0, 14.0);

        public DreamGlobe(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public BlockRenderType getRenderType(BlockState state) {
            return BlockRenderType.MODEL;
        }

        @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new GlobeEntity(pos, state);
        }

        private static ItemStack stackOf(BlockEntity be) {
            ItemStack stack = new ItemStack(ModItems.DREAM_GLOBE);
            if (be instanceof GlobeEntity globe && globe.scene != null) {
                stack.getOrCreateSubNbt("BlockEntityTag").put("Scene", globe.scene.copy());
            }
            return stack;
        }

        @Override
        public List<ItemStack> getDroppedStacks(BlockState state, LootContextParameterSet.Builder builder) {
            return List.of(stackOf(builder.getOptional(LootContextParameters.BLOCK_ENTITY)));
        }

        @Override
        public ItemStack getPickStack(BlockView world, BlockPos pos, BlockState state) {
            return stackOf(world.getBlockEntity(pos));
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (random.nextInt(5) == 0 && world.getBlockEntity(pos) instanceof GlobeEntity globe && globe.scene != null) {
                world.addParticle(ModParticles.DREAM_DUST, pos.getX() + 0.3 + random.nextDouble() * 0.4, pos.getY() + 0.3 + random.nextDouble() * 0.5, pos.getZ() + 0.3 + random.nextDouble() * 0.4,
                    0.0, 0.004, 0.0);
            }
        }
    }

    public static class GlobeEntity extends BlockEntity {
        /** What is kept in the globe: a palette of block states and 125 places in it; null while the globe is empty. */
        public NbtCompound scene;
        /** The same, unpacked for drawing; made by the client when it is first needed. */
        public BlockState[] shown;

        public GlobeEntity(BlockPos pos, BlockState state) {
            super(ModBlockEntities.DREAM_GLOBE, pos, state);
        }

        @Override
        public void readNbt(NbtCompound nbt) {
            super.readNbt(nbt);
            this.scene = nbt.contains("Scene") ? nbt.getCompound("Scene") : null;
            this.shown = null;
        }

        @Override
        protected void writeNbt(NbtCompound nbt) {
            super.writeNbt(nbt);
            if (this.scene != null) {
                nbt.put("Scene", this.scene.copy());
            }
        }

        @Override
        public Packet<ClientPlayPacketListener> toUpdatePacket() {
            return BlockEntityUpdateS2CPacket.create(this);
        }

        @Override
        public NbtCompound toInitialChunkDataNbt() {
            return this.createNbt();
        }
    }
}
