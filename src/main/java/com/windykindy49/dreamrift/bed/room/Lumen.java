package com.windykindy49.dreamrift.bed.room;

/** How much light the materials of the room give, in one place: the blocks ask here, and so does the camera that looks at the room without the game. */
public final class Lumen {
    public static final int LIT = 11, STAR = 5, STREET = 11, CAMPHOR = 4;

    private Lumen() {
    }

    public static int glow(String kind) {
        return switch (kind) {
            case "bulb", "corridor" -> 15;
            case "moon" -> 14;
            case "window" -> 9;
            case "moon_off", "bulb_off" -> 0;
            case "ember", "flame", "amber" -> 14;
            case "lava" -> 13;
            case "crystal" -> 5;
            default -> 12;
        };
    }

    /** For a block written with its properties. */
    public static int of(String state) {
        if (state.contains("bed_glow[kind=")) {
            int i = state.indexOf("kind=") + 5;
            return glow(state.substring(i, state.indexOf(']', i)));
        }
        if (state.contains("bed_street_lamp")) {
            return STREET;
        }
        if (state.contains("bed_camphor")) {
            return CAMPHOR;
        }
        if (state.contains("star=true")) {
            return STAR;
        }
        return !state.contains("lit=true") ? 0 : state.contains("bed_doll_") ? doll(state) : LIT;
    }

    /** What burns in the doll's house: a lamp under the ceiling, candles, a fire of paper, the window of the house in the nursery. */
    public static int doll(String name) {
        return name.contains("lamp") ? 14 : name.contains("sconce") || name.contains("candles") ? 11 : name.contains("hearth") ? 10 : name.contains("stove") ? 8 : 7;
    }
}
