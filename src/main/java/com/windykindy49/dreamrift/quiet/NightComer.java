package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.guard.Comer;

/** One of those who come by night for whoever sleeps, or for whatever needs a quiet night. */
public interface NightComer extends Comer {
    /** How they get along on foot; null for whoever flies. */
    Stride stride();

    /** How many drops of moonlight are left of them when they are driven off. */
    int light();
}
