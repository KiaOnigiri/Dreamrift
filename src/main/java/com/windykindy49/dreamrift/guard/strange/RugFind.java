package com.windykindy49.dreamrift.guard.strange;

import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Room;
import com.windykindy49.dreamrift.core.Sonnik;
import net.minecraft.block.Block;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/** Where a hungry rug is to be had: under the bed, beyond the far fringe of the carpet, where nobody has any business. It lies there as if somebody had cut it off, and takes whoever comes to look at it. */
public final class RugFind {
    /** From which night in the room on it lies there; and how many nights after one has been carried off there is another. */
    public static int NIGHT = 2, AGAIN = 3;
    private static final String GONE = "rug_gone";

    private RugFind() {
    }

    /** An evening begins: it lies there, if it is time for it and it does not lie there yet. */
    public static void lies(NightRun run) {
        int gone = run.record().getInt(GONE);
        if (run.night() < NIGHT || gone > 0 && run.count() - gone < AGAIN) {
            return;
        }
        BlockPos at = null;
        for (int k = 0; k < 24; k++) {
            // (a little to the one side or the other, if something stands there)
            BlockPos p = run.pos(Room.CARPET_X1 + 5, 0, (Room.CARPET_Z0 + Room.CARPET_Z1) / 2 + (k % 2 == 0 ? k / 2 : -k / 2 - 1));
            if (run.world().getBlockState(p).isOf(Strange.HUNGRY_RUG)) {
                return;
            }
            if (at == null && run.world().isAir(p) && run.world().isAir(p.up()) && run.world().getBlockState(p.down()).isSolidBlock(run.world(), p.down())) {
                at = p;
            }
        }
        if (at != null) {
            run.world().setBlockState(at, Strange.HUNGRY_RUG.getDefaultState().with(HungryRugBlock.FACING, Direction.WEST), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            if (run.world().getBlockEntity(at) instanceof HungryRugEntity r) {
                r.setWild();
            }
        }
    }

    /** Somebody has let it have its fill, rolled it up and got away with it. */
    static void taken(ServerPlayerEntity by, BlockPos pos) {
        NightRun run = Rooms.run(by.getWorld(), pos);
        if (run != null) {
            run.record().putInt(GONE, Math.max(1, run.count()));
        }
        Sonnik.learn(by, "guard_rug");
    }
}
