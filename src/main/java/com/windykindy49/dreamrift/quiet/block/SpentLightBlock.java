package com.windykindy49.dreamrift.quiet.block;

import com.windykindy49.dreamrift.quiet.Firm;
import com.windykindy49.dreamrift.quiet.QuietThings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.TorchBlock;
import net.minecraft.block.WallTorchBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import java.util.Locale;

/** A light that has been blown out: whatever it was, it stands there as it did, and is dark. A touch lights it again. It is only of the islands: in the waking world nothing of the kind is ever left. */
public class SpentLightBlock extends Block implements BlockEntityProvider {
    /** What is to be seen of it: whatever it was, or a torch with a black head, on the floor or on a wall. */
    public enum Looks implements StringIdentifiable {
        AS_IT_WAS, TORCH, WALL;

        @Override
        public String asString() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }

    public static final EnumProperty<Looks> LOOKS = EnumProperty.of("looks", Looks.class);
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;

    public SpentLightBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.getDefaultState().with(LOOKS, Looks.AS_IT_WAS).with(FACING, Direction.NORTH));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(LOOKS, FACING);
    }

    /** What there is to be seen of something that burnt. */
    public static BlockState of(BlockState was) {
        BlockState s = QuietThings.SPENT.getDefaultState();
        if (was.getBlock() instanceof WallTorchBlock) {
            return s.with(LOOKS, Looks.WALL).with(FACING, was.get(WallTorchBlock.FACING));
        }
        return was.getBlock() instanceof TorchBlock ? s.with(LOOKS, Looks.TORCH) : s;
    }

    /** Whether this is something that can be blown out, and burns. */
    public static boolean burns(BlockState s) {
        return s.isIn(QuietThings.FLAMES) && (!s.contains(Properties.LIT) || s.get(Properties.LIT));
    }

    /** It goes out. */
    public static boolean out(ServerWorld world, BlockPos at) {
        BlockState s = world.getBlockState(at);
        if (!burns(s)) {
            return false;
        }
        if (s.contains(Properties.LIT)) {
            world.setBlockState(at, s.with(Properties.LIT, false), Block.NOTIFY_ALL);
        } else {
            Firm.own(() -> world.setBlockState(at, of(s), Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS));
            if (world.getBlockEntity(at) instanceof Was w) {
                w.was = s;
                w.markDirty();
                world.getChunkManager().markForUpdate(at);
            }
        }
        world.spawnParticles(ParticleTypes.SMOKE, at.getX() + 0.5, at.getY() + 0.7, at.getZ() + 0.5, 7, 0.06, 0.08, 0.06, 0.012);
        return true;
    }

    /** And it is lit again. */
    public static boolean lights(ServerWorld world, BlockPos at) {
        BlockState s = world.getBlockState(at);
        if (s.isIn(QuietThings.FLAMES) && s.contains(Properties.LIT) && !s.get(Properties.LIT) && (!s.contains(Properties.WATERLOGGED) || !s.get(Properties.WATERLOGGED))) {
            world.setBlockState(at, s.with(Properties.LIT, true), Block.NOTIFY_ALL);
        } else if (world.getBlockEntity(at) instanceof Was w && w.was != null) {
            Firm.own(() -> world.setBlockState(at, w.was, Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS));
        } else {
            return false;
        }
        world.playSound(null, at, SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 0.5F, 1.2F);
        world.spawnParticles(ParticleTypes.SMALL_FLAME, at.getX() + 0.5, at.getY() + 0.6, at.getZ() + 0.5, 4, 0.08, 0.08, 0.08, 0.01);
        return true;
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (world instanceof ServerWorld w && !lights(w, pos)) {
            return ActionResult.PASS;
        }
        return ActionResult.success(world.isClient());
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return world.getBlockEntity(pos) instanceof Was w && w.was != null ? w.was.getOutlineShape(world, pos, context) : VoxelShapes.fullCube();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return world.getBlockEntity(pos) instanceof Was w && w.was != null ? w.was.getCollisionShape(world, pos, context) : VoxelShapes.empty();
    }

    @Override
    public ItemStack getPickStack(BlockView world, BlockPos pos, BlockState state) {
        return world.getBlockEntity(pos) instanceof Was w && w.was != null ? new ItemStack(w.was.getBlock()) : ItemStack.EMPTY;
    }

    /** Now and then a last thread of smoke goes up from it. */
    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        if (random.nextInt(5) == 0) {
            world.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.68, pos.getZ() + 0.5, 0.0, 0.012, 0.0);
        }
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new Was(pos, state);
    }

    /** What it was when it burnt. */
    public static class Was extends BlockEntity {
        public BlockState was;

        public Was(BlockPos pos, BlockState state) {
            super(QuietThings.SPENT_WAS, pos, state);
        }

        @Override
        public void readNbt(NbtCompound nbt) {
            super.readNbt(nbt);
            this.was = nbt.contains("Was") ? NbtHelper.toBlockState(Registries.BLOCK.getReadOnlyWrapper(), nbt.getCompound("Was")) : null;
            if (this.was != null && this.was.isOf(Blocks.AIR)) {
                this.was = null;
            }
        }

        @Override
        protected void writeNbt(NbtCompound nbt) {
            super.writeNbt(nbt);
            if (this.was != null) {
                nbt.put("Was", NbtHelper.fromBlockState(this.was));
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
    }
}
