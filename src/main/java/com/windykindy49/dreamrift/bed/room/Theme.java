package com.windykindy49.dreamrift.bed.room;

/** What somebody else's nursery is about: each child has one thing of which there is everything in the room. */
public enum Theme {
    PIRATES("pirates", 1.35F, 0.78F, 0.02F), SPACE("space", 0.62F, 0.46F, 1.35F), CASTLE("castle", 1.30F, 0.62F, 0.72F), DINOS("dinos", 1.45F, 0.52F, 0.02F), DACHA("dacha", 1.30F, 0.92F, 0.16F);

    public final String id;
    /** The colour of the light by its bed. */
    public final float r, g, b;

    Theme(String id, float r, float g, float b) {
        this.id = id;
        this.r = r;
        this.g = g;
        this.b = b;
    }

    public static Theme of(int i) {
        return values()[Math.floorMod(i, values().length)];
    }
}
