package com.windykindy49.dreamrift.hotel.own;

import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

/**
 * The door of one's own number on its inner side. It is always the door one has come by, seen from behind: oak if that is of oak, iron if that is of iron.
 * It cannot be broken, and it opens by hand.
 */
public class InnerDoor extends DoorBlock implements BlockEntityProvider {
    /** The block event that shakes the leaf in its frame. */
    public static final int SHAKE = 1;

    public InnerDoor(Settings settings) {
        super(settings, BlockSetType.OAK);
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.ENTITYBLOCK_ANIMATED;
    }

    // ---- nothing that goes on about it moves it

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction dir, BlockState other, WorldAccess world, BlockPos pos, BlockPos from) {
        return state;
    }

    @Override
    public void neighborUpdate(BlockState state, World world, BlockPos pos, Block by, BlockPos from, boolean notify) {
    }

    @Override
    public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
        return true;
    }

    @Override
    public void onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) {
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        // (whoever lays a hand on it is answered by Own: what is behind it is another world)
        return ActionResult.success(world.isClient());
    }

    @Override
    public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos, NavigationType type) {
        return false;
    }

    @Override
    public boolean onSyncedBlockEvent(BlockState state, World world, BlockPos pos, int type, int data) {
        BlockEntity e = world.getBlockEntity(pos);
        return e != null && e.onSyncedBlockEvent(type, data);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return state.get(HALF) == DoubleBlockHalf.LOWER ? new Leaf(pos, state) : null;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return world.isClient() && type == OwnThings.INNER_DOOR ? (BlockEntityTicker<T>)(BlockEntityTicker<Leaf>)(w, p, s, e) -> e.swing(s) : null;
    }

    /** What it looks like, and how far it has swung. */
    public static class Leaf extends BlockEntity {
        /** The door of the world outside, shut, as it was when somebody last came by it. */
        private BlockState look = Blocks.DARK_OAK_DOOR.getDefaultState();
        public String number = "";
        /** For the eyes only. */
        public float swung, swungBefore;
        public int shaking;
        private boolean met;

        public Leaf(BlockPos pos, BlockState state) {
            super(OwnThings.INNER_DOOR, pos, state);
        }

        public BlockState look() {
            return this.look;
        }

        void wear(BlockState look, String number) {
            BlockState st = look.getBlock() instanceof DoorBlock && !(look.getBlock() instanceof InnerDoor) ? look : Blocks.DARK_OAK_DOOR.getDefaultState();
            if (st != this.look || !number.equals(this.number)) {
                this.look = st;
                this.number = number;
                this.markDirty();
                if (this.world instanceof ServerWorld w) {
                    w.getChunkManager().markForUpdate(this.pos);
                }
            }
        }

        void swing(BlockState state) {
            float to = state.get(OPEN) ? 1.0F : 0.0F;
            if (!this.met) {
                this.met = true;
                this.swung = to;
            }
            this.swungBefore = this.swung;
            this.swung = Math.abs(to - this.swung) < 0.01F ? to : MathHelper.clamp(this.swung + (to - this.swung) * 0.3F + Math.signum(to - this.swung) * 0.03F, 0.0F, 1.0F);
            if (this.shaking > 0) {
                this.shaking--;
            }
        }

        @Override
        public boolean onSyncedBlockEvent(int type, int data) {
            if (type == SHAKE) {
                this.shaking = 12;
                return true;
            }
            return super.onSyncedBlockEvent(type, data);
        }

        @Override
        protected void writeNbt(NbtCompound n) {
            super.writeNbt(n);
            n.put("Look", NbtHelper.fromBlockState(this.look));
            n.putString("Number", this.number);
        }

        @Override
        public void readNbt(NbtCompound n) {
            super.readNbt(n);
            if (n.contains("Look")) {
                BlockState st = NbtHelper.toBlockState(Registries.BLOCK.getReadOnlyWrapper(), n.getCompound("Look"));
                this.look = st.getBlock() instanceof DoorBlock ? st : Blocks.DARK_OAK_DOOR.getDefaultState();
            }
            this.number = n.getString("Number");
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
