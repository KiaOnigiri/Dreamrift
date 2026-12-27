package com.windykindy49.dreamrift.bed.room;

/** What a child is afraid of. One is not told; its drawings on the wall tell. */
public enum Dread {
    HEIGHT("height"), WATER("water"), STORM("storm"), SILENCE("silence");

    public final String id;

    Dread(String id) {
        this.id = id;
    }

    public static Dread of(int i) {
        return values()[Math.floorMod(i, values().length)];
    }
}
