package com.windykindy49.dreamrift.hotel;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.hotel.HotelTests.checkOut;
import static com.windykindy49.dreamrift.hotel.HotelTests.d;
import static com.windykindy49.dreamrift.hotel.HotelTests.record;
import static com.windykindy49.dreamrift.hotel.HotelTests.server;

import com.windykindy49.dreamrift.core.Fear;
import com.windykindy49.dreamrift.core.Sonnik;

/** From the landing after the sixtieth number up on foot: the floor after lights out, and the left luggage. The guest has worked out every fear there is, so that a rule of theirs may hold behind any door. */
final class HotelTest13 {
    private static HotelBot tove;

    private HotelTest13() {
    }

    /** Has them know everybody they would have met by now, and all the fears there are. */
    static void seasoned(HotelBot b) {
        for (String s : new String[]{"matron", "neighbour", "oversleeper"}) {
            record(b).meet(s);
        }
        for (Fear f : Fear.values()) {
            d(b).known.add("fear." + f.id);
        }
    }

    static void script() {
        HotelTest9.climb(() -> tove, b -> {
            tove = b;
            seasoned(b);
        }, "Tove", 60);
        HotelTest9.floor(() -> tove, 61, "hotel_night");
        after(1, () -> check("on the floor after lights out nobody but the staff has shown themselves", record(tove).met("matron")));
        HotelTest9.floor(() -> tove, 71, "hotel_luggage");
        after(1, () -> {
            check("for the eightieth there is the black card", record(tove).card() == GuestCards.BLACK && tove.count(HotelItems.GUEST_CARD) == 1);
            check("and the chapter about the card is open", Sonnik.knows(d(tove), "hotel_guest_card"));
            Room r = tove.room();
            check("behind the eightieth the door leads on", r.exit != null && FloorPlan.exists(81));
        });
        checkOut(() -> tove);
        until("the whole hotel is taken down", 3000, () -> HotelState.of(server).dirty.isEmpty());
        HotelTest1.gone("nothing is left of it", 0);
        after(1, () -> tove.leaveGame());
    }
}
