package com.windykindy49.dreamrift.bed.room;

/** How much light the materials of the room give, in one place: the blocks ask here, and so does the camera that looks at the room without the game. */
public final class Lumen {
    public static final int LIT = 11, STAR = 5, STREET = 11;

    private Lumen() {
    }

    public static int glow(String kind) {
        return switch (kind) {
            case "bulb", "corridor" -> 15;
            case "moon" -> 14;
            case "window" -> 9;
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
        if (state.contains("star=true")) {
            return STAR;
        }
        return state.contains("lit=true") ? LIT : 0;
    }
}
