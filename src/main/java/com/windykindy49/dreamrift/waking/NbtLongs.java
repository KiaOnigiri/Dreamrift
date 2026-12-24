package com.windykindy49.dreamrift.waking;

/** A small help with lists of places. */
final class NbtLongs {
    private NbtLongs() {
    }

    static boolean has(long[] of, long one) {
        for (long l : of) {
            if (l == one) {
                return true;
            }
        }
        return false;
    }
}
