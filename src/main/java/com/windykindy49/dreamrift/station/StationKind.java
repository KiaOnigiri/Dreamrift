package com.windykindy49.dreamrift.station;

/** The working stations that share one kind of screen: things go in on the left, time passes while the station's own condition holds, and the result comes out on the right. */
public enum StationKind {
    /** Spins dream thread and puts woven things together. Works while someone sleeps within eight blocks. */
    SPINNING_WHEEL("spinning_wheel"),
    /** Thickens the dreams of a vial into the essence of a dream. Works at night, one essence a night. */
    DREAM_STILL("dream_still"),
    /** The dreamer's workbench: makes the things for the plane out of the plane's own blocks. Works only in a dream or on the plane. */
    WORKBENCH("workbench"),
    /** The loom of dreams: weaves islands, snares, false floors, loops and the posts of guardians out of the plane's own blocks and dreams. Works only in a dream of one's own. */
    LOOM("loom");

    public final String id;

    StationKind(String id) {
        this.id = id;
    }

    public static StationKind byId(String id) {
        for (StationKind k : values()) {
            if (k.id.equals(id)) {
                return k;
            }
        }
        return SPINNING_WHEEL;
    }
}
