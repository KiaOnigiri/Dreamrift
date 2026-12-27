package com.windykindy49.dreamrift.bed.room;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The places of the room that are shut at first and open when their night has come. Each is a piece of the room drawn anew, and is laid over
 * what was there before: so it makes no difference how the room was drawn when it was first laid.
 */
public final class Opened {
    /** The doll's house (the fourth night); the wardrobe and the wood of coats in it, beyond the wall of the room (the fifth); the chair, bare, for what was on it gets up from it now (the sixth); what is under the bed (the seventh); the back of the wardrobe, once all seven are
     * over; and the three books on the shelf that somebody has left open (after the third, the fifth and the seventh). Each is one bit. */
    public static final int HOUSE = 1, WARDROBE = 2, WOOD = 4, CHAIR = 8, BELOW = 16, BACK = 32, BOOK1 = 64, BOOK2 = 128, BOOK3 = 256;
    public static final int[] ALL = {HOUSE, WARDROBE, WOOD, CHAIR, BELOW, BACK, BOOK1, BOOK2, BOOK3};
    /** Those that change how one gets about on the floor: whoever reckons ways asks for no others. */
    public static final int WAYS = HOUSE | WARDROBE | WOOD | CHAIR | BELOW;
    private static final Map<Integer, Sheet> MADE = new ConcurrentHashMap<>();

    private Opened() {
    }

    /** What is open in this night, whichever it is. */
    public static int by(int night) {
        return (night >= 4 ? HOUSE : 0) | (night >= 5 ? WARDROBE | WOOD : 0) | (night >= 6 ? CHAIR | BOOK2 : 0) | (night >= 7 ? BELOW : 0) | (night >= 4 ? BOOK1 : 0) | (night >= 8 ? BACK | BOOK3 : 0);
    }

    /** One of the places as it is once it has come open. */
    public static Sheet sheet(int place) {
        Sheet had = MADE.get(place);
        if (had != null) {
            return had;
        }
        // (what it lies over and has not drawn itself: the wood before its back, and each of the open books before the one above it. That is drawn first)
        Sheet[] before = place == BACK ? new Sheet[]{sheet(WOOD)} : place == BOOK2 ? new Sheet[]{sheet(BOOK1)} : place == BOOK3 ? new Sheet[]{sheet(BOOK1), sheet(BOOK2)} : new Sheet[0];
        return MADE.computeIfAbsent(place, p -> {
            Sheet s;
            switch (p) {
                case HOUSE -> {
                    s = new Sheet(House.X0 - 6, 0, 0, Room.W - 1, 48, 45).over(Room.sheet());
                    new House(s).open();
                }
                case WARDROBE -> {
                    s = new Sheet(146, 0, 60, 203, 100, 113).over(Room.sheet());
                    new Wardrobe(s).open();
                }
                case WOOD -> {
                    s = new Sheet(Wardrobe.X0, 4, Wardrobe.Z0 - 2, Wardrobe.X1 + 3, Wardrobe.TOP + 2, Wardrobe.Z1 + 2);
                    new Wardrobe(s).wood();
                }
                case CHAIR -> {
                    s = new Sheet(94, 0, 30, 126, 52, 60).over(Room.sheet());
                    new Below(s).chair();
                }
                case BELOW -> {
                    s = new Sheet(Room.BED_X0, 0, Room.BED_Z0, Room.BED_X1, Room.BED_UNDER - 1, Room.BED_Z1).over(Room.sheet());
                    new Below(s).open();
                }
                case BACK -> {
                    s = new Sheet(250, Wardrobe.FLOOR, 44, Wardrobe.X1 + 2, 36, 107).over(before[0]);
                    new Wardrobe(s).back();
                }
                case BOOK1, BOOK2, BOOK3 -> {
                    int which = p == BOOK1 ? 0 : p == BOOK2 ? 1 : 2;
                    int[] at = Shelves.BOOKS[which];
                    s = new Sheet(1, at[0] - 19, at[1] - 1, 15, at[0] + 15, at[2] + 1).over(Room.sheet());
                    for (Sheet b : before) {
                        s.over(b);
                    }
                    new Shelves(s).open(which);
                }
                default -> throw new IllegalArgumentException("there is no such place: " + p);
            }
            return s;
        });
    }

    /** What stands on a spot of a room in which these places are open, as it is written. */
    public static String at(int open, int x, int y, int z) {
        for (int i = ALL.length - 1; i >= 0; i--) {
            if ((open & ALL[i]) != 0) {
                Sheet s = sheet(ALL[i]);
                if (s.inside(x, y, z)) {
                    return s.name(x, y, z);
                }
            }
        }
        return Room.sheet().name(x, y, z);
    }
}
