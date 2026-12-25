package com.windykindy49.dreamrift.bed.room;

/**
 * The strip of light that falls into the room through the door that stands ajar. It runs from the door in the east to the skirting board in
 * the west, wider the farther it goes; as the door closes it narrows to a thread and is gone. All of it is reckoned in the room's own
 * measure, from the floor.
 */
public final class Strip {
    /** Where the light comes in: the jamb of the door on its northern side, and how wide the gap is when the evening begins. */
    public static final double DOOR_X = 200.0, DOOR_Z = 177.0, WIDEST = 15.0;
    /** How far the light goes to the north for each block it goes to the west, along its northern and its southern edge when the gap is widest. */
    private static final double NORTH = 0.355, SOUTH = 0.235;
    /** How high up the light still reaches against what stands in it. */
    public static final double HIGH = 60.0;
    /** The steps the light narrows in: the blocks of the floor are told so many times in an evening. */
    public static final int STEPS = 30;

    private Strip() {
    }

    /** The northern edge of the light at this distance from the west, for a door that is {@code open} from 0 to 1. */
    public static double north(double x, double open) {
        return DOOR_Z - (DOOR_X - x) * NORTH;
    }

    public static double south(double x, double open) {
        double wide = WIDEST * open, slope = NORTH + (SOUTH - NORTH) * open;
        return DOOR_Z + wide - (DOOR_X - x) * slope;
    }

    /** Whether this spot of the floor lies in the light. */
    public static boolean in(double x, double z, double open) {
        return open > 0.0 && x >= 0.0 && x <= DOOR_X && z >= north(x, open) && z <= south(x, open);
    }

    /** How open the door is after so much of the evening, 0 to 1: it closes slowly at first and hardly moves, then without stopping. */
    public static double open(double evening) {
        double t = Math.max(0.0, Math.min(1.0, evening));
        return t >= 1.0 ? 0.0 : 1.0 - Math.pow(t, 1.35);
    }
}
