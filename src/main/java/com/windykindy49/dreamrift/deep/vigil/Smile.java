package com.windykindy49.dreamrift.deep.vigil;

import com.windykindy49.dreamrift.deep.Bed;
import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.Ocean;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.world.ServerWorld;

/** When he sleeps soundly again the corners of his mouth go up, so slowly that one would have to stand there to see it. */
public final class Smile {
    /** The part of the face the mouth moves: how far to either side, from where to where along it; and how many columns are laid anew in a tick. */
    private static final int WIDE = 28, FROM = 33, TO = 57, A_TICK = 20;
    private static final Map<Integer, Integer> GOES = new HashMap<>();

    private Smile() {
    }

    static void init() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> GOES.clear());
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            ServerWorld deep = GOES.isEmpty() ? null : Deep.world(server);
            if (deep != null) {
                GOES.entrySet().removeIf(e -> {
                    Ocean ocean = Ocean.byIndex(e.getKey());
                    if (ocean == null) {
                        return true;
                    }
                    int wide = WIDE * 2 + 1, all = wide * (TO - FROM + 1), n = e.getValue();
                    for (int i = 0; i < A_TICK && n < all; i++, n++) {
                        // from the middle outwards, to both sides at once
                        int k = n / (TO - FROM + 1), u = (k + 1) / 2 * (k % 2 == 0 ? 1 : -1);
                        if (!Bed.anew(deep, ocean, u, FROM + n % (TO - FROM + 1))) {
                            break;
                        }
                    }
                    e.setValue(n);
                    return n >= all;
                });
            }
        });
    }

    /** It begins, one way or the other: how he sleeps is written in the ocean already. */
    static void begins(Ocean ocean, boolean up) {
        GOES.put(ocean.index, 0);
    }

    /** Whether it is still at it, for the checks. */
    public static boolean goes(Ocean ocean) {
        return GOES.containsKey(ocean.index);
    }
}
