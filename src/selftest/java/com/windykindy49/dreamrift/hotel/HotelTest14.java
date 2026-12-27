package com.windykindy49.dreamrift.hotel;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.hotel.HotelTests.checkOut;
import static com.windykindy49.dreamrift.hotel.HotelTests.d;
import static com.windykindy49.dreamrift.hotel.HotelTests.record;
import static com.windykindy49.dreamrift.hotel.HotelTests.server;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.hotel.entity.ManagerEntity;
import com.windykindy49.dreamrift.hotel.room.Ballroom;

/** The floor of yesterday and the one made of oneself, on foot, to the hall behind the ninety-ninth number. */
final class HotelTest14 {
    private static HotelBot ulla;

    private HotelTest14() {
    }

    static void script() {
        HotelTest9.climb(() -> ulla, b -> {
            ulla = b;
            HotelTest13.seasoned(b);
        }, "Ulla", 80);
        HotelTest9.floor(() -> ulla, 81, "hotel_yesterday");
        after(1, () -> {
            check("the echo has been met on the floor of yesterday", record(ulla).met("echo") && Sonnik.knows(d(ulla), "hotel_echo"));
            long again = ulla.went.stream().filter(s -> s.contains("yesterday")).count();
            Dreamrift.LOG.info("SELFTEST note: rooms of the night before: " + again);
            check("on a landing nobody is followed", ulla.lodger().echoes == 0 && ulla.lodger().echo == null);
        });
        HotelTest9.floor(() -> ulla, 91, "hotel_yours");
        after(1, () -> {
            Room r = ulla.room();
            check("behind the ninety-ninth number is the hall", r.number == 100 && r.kind instanceof Ballroom);
            Ballroom hall = (Ballroom)r.kind;
            check("in the middle of it stands a clock, and nothing has begun", hall.fight() != null && !hall.fight().on() && hall.fight().boss().act() == ManagerEntity.CLOCK);
            check("the way on from there has no number for one who has not stopped him", r.exit != null && r.exit.number.isEmpty());
        });
        checkOut(() -> ulla);
        until("the whole hotel is taken down", 6000, () -> HotelState.of(server).dirty.isEmpty());
        HotelTest1.gone("nothing is left of it", 0);
        after(1, () -> ulla.leaveGame());
    }
}
