package com.windykindy49.dreamrift.hotel;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.hotel.HotelTests.checkOut;
import static com.windykindy49.dreamrift.hotel.HotelTests.d;
import static com.windykindy49.dreamrift.hotel.HotelTests.record;
import static com.windykindy49.dreamrift.hotel.HotelTests.server;

import com.windykindy49.dreamrift.core.Sonnik;

/** The floor upside down and the winter garden, on foot. */
final class HotelTest10 {
    private static HotelBot rita;

    private HotelTest10() {
    }

    static void script() {
        HotelTest9.climb(() -> rita, b -> rita = b, "Rita", 40);
        HotelTest9.floor(() -> rita, 41, "hotel_upside");
        after(1, () -> {
            check("the Neighbour has been met on the floor upside down", record(rita).met("neighbour") && Sonnik.knows(d(rita), "hotel_neighbour"));
            check("from the fiftieth on three things go to the bed", Cloakroom.parcels(record(rita)) == 3);
        });
        HotelTest9.floor(() -> rita, 51, "hotel_garden");
        after(1, () -> {
            check("for the sixtieth there is the golden card", record(rita).card() == GuestCards.GOLD && rita.count(HotelItems.GUEST_CARD) == 1 && Cloakroom.places(record(rita)) == 36);
            Room r = rita.room();
            check("behind the sixtieth the door does not open yet", r.exit == null || !r.exit.open && !FloorPlan.exists(61));
        });
        checkOut(() -> rita);
        until("the whole hotel is taken down", 3000, () -> HotelState.of(server).dirty.isEmpty());
        HotelTest1.gone("nothing is left of it", 0);
        after(1, () -> rita.leaveGame());
    }
}
