package com.windykindy49.dreamrift.core;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.LivingEntity;

/** Slow ways to sleep: music and smoke do nothing at once, they add up. Whoever stays within reach long enough gets a push towards sleep, and then another. */
public final class Lull {
    private static final Map<UUID, long[]> HEARD = new HashMap<>();

    private Lull() {
    }

    /** Adds {@code ticks} of listening or breathing; every {@code needed} of them is one push towards sleep. */
    public static void expose(LivingEntity e, int ticks, int needed) {
        if (Slumber.immune(e) || Slumber.sleeps(e) || e.isSpectator()) {
            return;
        }
        long now = e.getWorld().getTime();
        long[] v = HEARD.computeIfAbsent(e.getUuid(), k -> new long[2]);
        if (now - v[1] > 100L) {
            v[0] = 0L;
        }
        v[0] += ticks;
        v[1] = now;
        if (v[0] >= needed) {
            v[0] = 0L;
            Slumber.drowse(e);
        }
        if (HEARD.size() > 512) {
            for (Iterator<long[]> it = HEARD.values().iterator(); it.hasNext();) {
                if (now - it.next()[1] > 200L) {
                    it.remove();
                }
            }
        }
    }
}
