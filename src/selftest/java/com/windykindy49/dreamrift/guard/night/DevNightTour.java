package com.windykindy49.dreamrift.guard.night;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

/** The moonflower and the spindle, grown and wound, as somebody's own: for the tours. Never shipped. */
public final class DevNightTour {
    private DevNightTour() {
    }

    public static void set(ServerPlayerEntity p, BlockPos flower, BlockPos spindle) {
        ServerWorld w = p.getServerWorld();
        Moonflower.set(w, flower, Moonflower.GROWN, false);
        w.setBlockState(flower.up(), w.getBlockState(flower.up()).with(Moonflower.OPEN, Moonflower.WIDE));
        if (w.getBlockEntity(flower) instanceof MoonflowerEntity f) {
            f.belongs(p);
        }
        w.setBlockState(spindle, NightGuards.SPINDLE.getDefaultState());
        if (w.getBlockEntity(spindle) instanceof SpindleEntity s) {
            s.belongs(p);
            s.wind(0, SpindleEntity.CAPACITY, 1);
        }
    }
}
