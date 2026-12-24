package com.windykindy49.dreamrift.waking;

import net.minecraft.server.network.ServerPlayerEntity;

/** The first of them: a plain morning. The house is one's own, and three small things about it are not as they should be. Seen all three, one wakes. */
public final class PlainMorning extends Scene {
    /** How many small things are wrong. */
    static int THREE = 3;
    private int done;

    @Override
    void bake(Morning m) {
        for (String id : Morning.forcedOdd) {
            Odd odd = Oddities.ALL.get(id).make(m, m.home, m.random);
            if (odd != null) {
                m.odd.add(odd);
            }
        }
        if (m.odd.isEmpty()) {
            m.odd.addAll(Oddities.choose(m, m.home, m.seenBefore, m.stage, THREE));
        }
    }

    @Override
    void begin(Morning m, ServerPlayerEntity p) {
        // one it was about may have gone away in the night: then something else is wrong instead
        for (int i = 0; i < m.odd.size(); i++) {
            Odd o = m.odd.get(i);
            if (!o.home.isEmpty() && o.whom.isEmpty()) {
                Odd other = Oddities.other(m);
                if (other == null) {
                    m.odd.remove(i--);
                } else {
                    m.odd.set(i, other);
                }
            }
        }
    }

    @Override
    void tick(Morning m, ServerPlayerEntity p) {
        boolean all = !m.odd.isEmpty();
        for (Odd o : m.odd) {
            all &= o.seen;
        }
        // the last thread is let sound out before the cloth gives
        if (all && ++this.done > 34) {
            m.seenThrough(p);
        }
    }
}
