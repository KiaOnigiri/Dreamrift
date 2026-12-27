package com.windykindy49.dreamrift.guard.strange;

import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/** What the pictures and the sittings need to know of a hungry rug. */
public final class StrangeRug {
    private StrangeRug() {
    }

    /** A rug laid here by somebody, and hungry at once. */
    public static void lay(ServerWorld w, BlockPos pos, Direction facing, UUID by) {
        w.setBlockState(pos, Strange.HUNGRY_RUG.getDefaultState().with(HungryRugBlock.FACING, facing), 3);
        if (w.getBlockEntity(pos) instanceof HungryRugEntity r) {
            r.laid(w, by);
            full(w, pos, 0);
        }
    }

    /** It has just had somebody. */
    public static void sated(ServerWorld w, BlockPos pos, int ticks) {
        w.setBlockState(pos, w.getBlockState(pos).with(HungryRugBlock.MOOD, HungryRugBlock.Mood.FULL), 3);
        full(w, pos, ticks);
        if (w.getBlockEntity(pos) instanceof HungryRugEntity r) {
            r.tell();
        }
    }

    /** It is to be full for so many ticks yet, or to let go of whoever is in it after so many. */
    public static void full(ServerWorld w, BlockPos pos, int ticks) {
        if (w.getBlockEntity(pos) instanceof HungryRugEntity r) {
            NbtCompound n = r.createNbt();
            n.putLong("Until", ticks <= 0 ? 0L : w.getTime() + ticks);
            r.readNbt(n);
        }
    }
}
