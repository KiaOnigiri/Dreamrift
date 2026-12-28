package com.windykindy49.dreamrift.guard.strange;

import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/** What the pictures need to know of the guards that are found, and the game does not tell anybody else. */
public final class StrangeDoor {
    private StrangeDoor() {
    }

    /** A door set up here by somebody, with its lock turned back at once. */
    public static void hang(ServerWorld w, BlockPos pos, Direction facing, UUID by) {
        BlockState s = Strange.NOWHERE_DOOR.getDefaultState().with(NowhereDoorBlock.FACING, facing);
        w.setBlockState(pos, s, 3);
        w.setBlockState(pos.up(), s.with(NowhereDoorBlock.HALF, DoubleBlockHalf.UPPER), 3);
        if (w.getBlockEntity(pos) instanceof NowhereDoorEntity d) {
            d.hung(w, by);
            lock(w, pos, 0);
        }
    }

    /** It is to stay locked for so many ticks yet. */
    public static void lock(ServerWorld w, BlockPos pos, int ticks) {
        if (w.getBlockEntity(pos) instanceof NowhereDoorEntity d) {
            NbtCompound n = d.createNbt();
            n.putLong("Until", ticks <= 0 ? 0L : w.getTime() + ticks);
            d.readNbt(n);
        }
    }

    public static void knocks(ServerWorld w, BlockPos pos) {
        w.addSyncedBlockEvent(pos, Strange.NOWHERE_DOOR, NowhereDoorEntity.KNOCKS, 0);
    }

    public static void opens(ServerWorld w, BlockPos pos, boolean back) {
        w.addSyncedBlockEvent(pos, Strange.NOWHERE_DOOR, NowhereDoorEntity.OPENS, back ? 1 : 0);
    }

    public static void rattles(ServerWorld w, BlockPos pos, int how) {
        w.addSyncedBlockEvent(pos, Strange.NOWHERE_DOOR, NowhereDoorEntity.RATTLES, how);
    }
}
