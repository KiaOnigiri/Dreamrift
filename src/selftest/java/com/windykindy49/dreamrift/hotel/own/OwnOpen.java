package com.windykindy49.dreamrift.hotel.own;

import net.minecraft.server.network.ServerPlayerEntity;

/** What the sittings of the wing have to know of a number of one's own. */
public final class OwnOpen {
    private OwnOpen() {
    }

    /** What the Porter says to a number: 0 there is none, 1 it is free, 2 it is taken, 3 it is yours. */
    public static int says(ServerPlayerEntity p, int number) {
        int how = OwnDesk.says(p, number);
        return how == OwnDesk.NONE ? 0 : how == OwnDesk.FREE ? 1 : how == OwnDesk.TAKEN ? 2 : 3;
    }
}
