package com.windykindy49.dreamrift.hotel.wing;

import com.windykindy49.dreamrift.hotel.Room;

/** What the sittings of the hotel have to know of the wing: a bot that goes through its rooms by their rules minds what is untrue in them besides. */
public final class WingOpen {
    private WingOpen() {
    }

    /** Whether one has to stand still in this room for now. */
    public static boolean still(Room r) {
        for (Twist t : r.twists) {
            if (t instanceof Twists.Waltz w && !w.plays()) {
                return true;
            }
        }
        return false;
    }
}
