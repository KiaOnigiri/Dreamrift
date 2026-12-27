package com.windykindy49.dreamrift.hotel.wing;

import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomDoor;

/** Something untrue in a room besides what is untrue in it anyway. One of these is made for every room that has it; it lives as long as the room does. */
public abstract class Twist {
    public Room room;

    /** What it is called in the plans, in the booklet and in the book. */
    public abstract String id();

    /** The room has just been laid, with its doors and whatever is hidden in it. */
    public void built() {
    }

    public void entered(Lodger l, boolean first) {
    }

    /** Every tick while somebody of the company is in it. */
    public void tick() {
    }

    public void left(Lodger l) {
    }

    /** Whether a door of the room gives to this hand. One that says no has seen to it itself what happens instead. */
    public boolean opens(Lodger l, RoomDoor door) {
        return true;
    }

    /** The room is being taken down. */
    public void closed() {
    }

    /** They have gone on from here, and not back: it is behind them. */
    protected boolean past(Lodger l) {
        return l.player() != null && l.room != null && (l.room.lane == null || l.room.lane == this.room.lane && l.room.order > this.room.order);
    }
}
