package com.windykindy49.dreamrift.bed.block;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.MapColor;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

/** The mark out of a book, laid down in one's room: a strip of silk under a pin. Whoever laid it comes in by it the next time, and by no other way; taken up it is a mark again. */
public final class Marks {
    private static final String KEY = "bed_mark";
    public static final Block MARK = BedBlocks.add("bed_mark", new Mark(BedThings.own(MapColor.RED, BedSounds.WOOL).nonOpaque().noCollision()));

    private Marks() {
    }

    static void init() {
        BedBlocks.CUTOUT.add(MARK);
    }

    /** Lays it there; where one has laid one before, that is taken up. */
    public static void lays(ServerPlayerEntity player, BlockPos at) {
        Dreamer d = DreamerState.of(player);
        NbtCompound had = d.memory.getCompound(KEY);
        World world = player.getWorld();
        if (d.memory.contains(KEY)) {
            BlockPos was = BlockPos.fromLong(had.getLong("at"));
            if (world.getBlockState(was).isOf(MARK)) {
                world.setBlockState(was, Blocks.AIR.getDefaultState());
                BedThings.give(player, new ItemStack(BedItems.BOOKMARK));
            }
        }
        world.setBlockState(at, MARK.getDefaultState().with(Mats.FACING, player.getHorizontalFacing()));
        NbtCompound n = new NbtCompound();
        n.putLong("at", at.asLong());
        n.putFloat("yaw", player.getYaw());
        d.memory.put(KEY, n);
        world.playSound(null, at, BedSounds.PAPER, SoundCategory.BLOCKS, 0.8F, 1.2F);
    }

    /** Where this one's mark lies in the room on this plot: x, y, z and the way they looked; null when there is none, or something stands there now. */
    public static double[] of(ServerPlayerEntity player, int plot) {
        NbtCompound n = DreamerState.of(player).memory.getCompound(KEY);
        if (!n.contains("at")) {
            return null;
        }
        BlockPos at = BlockPos.fromLong(n.getLong("at"));
        ServerWorld rooms = Rooms.world(player.getServer());
        if (Rooms.plotAt(at.getX()) != plot || Rooms.strip(at.getZ()) != 0 || !rooms.getBlockState(at).isOf(MARK) || !rooms.getBlockState(at.up()).getCollisionShape(rooms, at.up()).isEmpty()) {
            return null;
        }
        Vec3d l = Rooms.local(Vec3d.ofBottomCenter(at));
        return new double[]{l.x, l.y + 0.05, l.z, n.getFloat("yaw")};
    }

    static final class Mark extends BedThings.Turned {
        private static final VoxelShape SHAPE = Block.createCuboidShape(2.0, 0.0, 2.0, 14.0, 2.0, 14.0);

        Mark(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            return this.getDefaultState().with(Mats.FACING, ctx.getHorizontalPlayerFacing());
        }

        @Override
        public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
            return world.getBlockState(pos.down()).isSideSolidFullSquare(world, pos.down(), Direction.UP);
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState from, WorldAccess world, BlockPos pos, BlockPos fromPos) {
            return direction == Direction.DOWN && !state.canPlaceAt(world, pos) ? Blocks.AIR.getDefaultState() : state;
        }

        @Override
        public ItemStack getPickStack(BlockView world, BlockPos pos, BlockState state) {
            return new ItemStack(BedItems.BOOKMARK);
        }

        @Override
        public void onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) {
            super.onBreak(world, pos, state, player);
            if (player instanceof ServerPlayerEntity p && BlockPos.fromLong(DreamerState.of(p).memory.getCompound(KEY).getLong("at")).equals(pos)) {
                DreamerState.of(p).memory.remove(KEY);
            }
        }
    }
}
