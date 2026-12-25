package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.item.MidnightItems;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

/** For the checks of other chapters: lays the coin of false awakenings under a pillow, and tells what has come of it. Never shipped. */
public final class DevCoinDoor {
    private static int wins;

    private DevCoinDoor() {
    }

    public static void lay(ServerPlayerEntity p, BlockPos head) {
        Dreamer d = DreamerState.of(p);
        wins = d.count(MidnightItems.WINS);
        if (wins < 1) {
            d.bump(MidnightItems.WINS, 1);
        }
        WakingData.coin(d, WakingData.UNDER, head, "minecraft:overworld");
    }

    /** So many false mornings have been seen through. */
    public static void stage(ServerPlayerEntity p, int mornings) {
        WakingData.stage(DreamerState.of(p), mornings);
    }

    /** As if there had never been one. */
    public static void forget(ServerPlayerEntity p) {
        Dreamer d = DreamerState.of(p);
        d.memory.remove(WakingData.KEY);
        d.counters.put(MidnightItems.WINS, wins);
    }

    /** Whether a false morning is made ready for this one. */
    public static boolean ready(ServerPlayerEntity p) {
        Morning m = Morning.of(p.getUuid());
        return m != null && m.state == Morning.READY;
    }

    /** Whether they are in it. */
    public static boolean in(ServerPlayerEntity p) {
        return Morning.in(p) != null;
    }

    /** Their dream stands still from now on, for as long as a lucid moment lasts; so many ticks is that. */
    public static int still(ServerPlayerEntity p) {
        Lucid.begin(p);
        return Lucid.LASTS;
    }

    /** They give it up, and wake for true. */
    public static void leave(ServerPlayerEntity p) {
        Morning.in(p).leave(p);
    }
}
