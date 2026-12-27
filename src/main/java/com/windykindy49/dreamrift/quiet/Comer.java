package com.windykindy49.dreamrift.quiet;

/** One of those who come by night for whoever sleeps. */
public interface Comer {
    /** How they get along on foot; null for whoever flies. */
    Stride stride();

    /** How many drops of moonlight are left of them when they are driven off. */
    int light();

    /** Whether they are at the bed, and at what they came for. */
    boolean there();
}
