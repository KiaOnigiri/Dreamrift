package com.windykindy49.dreamrift.hotel;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.hotel.HotelTests.checkIn;
import static com.windykindy49.dreamrift.hotel.HotelTests.d;
import static com.windykindy49.dreamrift.hotel.HotelTests.guest;
import static com.windykindy49.dreamrift.hotel.HotelTests.record;
import static com.windykindy49.dreamrift.hotel.HotelTests.server;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.registry.ModEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** From the lobby through the first twenty numbers on foot, each room by its rule; what a landing makes safe; the end of a night. */
final class HotelTest2 {
    private static HotelBot boris;

    private HotelTest2() {
    }

    static void script() {
        after(2, () -> {
            boris = guest("Boris", true);
        });
        checkIn(() -> boris, "Boris");
        after(4, () -> {
            boris.door(boris.room(), boris.room().exit);
            boris.onUntil("to the first number", 1600, () -> boris.lodger().number == 1);
        });
        HotelTests.done(() -> boris, "behind the door with the number 1 hangs a curtain, and behind the curtain is the first room", 1800);
        after(1, () -> {
            Room r = boris.room();
            check("the tag says 1", "1".equals(boris.tag()) && r.number == 1 && r.lane != null);
            check("the next room stands or is being put up already", r.lane.room(r.order + 1) != null && r.exit.number.equals("2"));
            boris.p.getInventory().insertStack(Found.mark(new ItemStack(Items.EMERALD, 2), boris.lodger().stay));
            check("what is found is marked as found on the way", Found.leg(HotelTest1.find(boris, Items.EMERALD)) == 1);
            boris.onUntil("to the first landing", 12000, () -> boris.lodger().room != null && boris.lodger().room.lane == null && boris.lodger().room.number == 10);
        });
        HotelTests.done(() -> boris, "the first floor is walked from the first door to the landing", 12000);
        after(1, () -> {
            Dreamrift.LOG.info("SELFTEST note: went through " + boris.went);
            check("the landing is reached", boris.room() != null && boris.room().number == 10 && boris.room().lane == null && record(boris).landing() == 10 && "*".equals(boris.tag()));
            check("past a landing a find is safe", Found.leg(HotelTest1.find(boris, Items.EMERALD)) == 0);
            check("the guest book has it", HotelState.of(server).line(boris.p.getUuid()).best == 10);
            check("the door on says 11", "11".equals(boris.room().exit.number));
            check("the book of dreams has a page about landings", Sonnik.knows(d(boris), "hotel_landing") && Sonnik.knows(d(boris), "hotel_numbers"));
            boris.went.clear();
            DevSelfTest.night();
        });
        until("the rooms that have been left are taken down", 600, () -> boris.lodger().stay.standing().stream().noneMatch(r -> r.lane != null && r.number <= 10 && r.order > 0));
        after(2, () -> {
            boris.onUntil("to the second landing", 12000, () -> boris.lodger().room != null && boris.lodger().room.lane == null && boris.lodger().room.number == 20);
        });
        HotelTests.done(() -> boris, "the second floor is walked to the landing after the twentieth", 12000);
        after(1, () -> {
            Dreamrift.LOG.info("SELFTEST note: went through " + boris.went);
            check("nobody has been behind a thirteenth door that is not there", boris.went.stream().noneMatch(s -> s.contains("#13")) && boris.went.stream().anyMatch(s -> s.contains("twelve#12")));
            check("the second landing is reached", boris.room() != null && boris.room().number == 20 && record(boris).landing() == 20);
            check("for the twentieth there is the bronze guest card, and two rows in the cloakroom", record(boris).card() == 1 && boris.count(HotelItems.GUEST_CARD) == 1 && Cloakroom.places(record(boris)) == 18 && Cloakroom.parcels(record(boris)) == 2);
            boris.p.getInventory().insertStack(Found.mark(new ItemStack(Items.LAPIS_LAZULI, 9), boris.lodger().stay));
            SleepManager.wake(boris.p, SleepManager.Wake.TIMEOUT, 0.0F, null);
        });
        after(3, () -> {
            check("dawn sends everybody home with what was carried past a landing, and not with the rest", !SleepManager.isAsleep(boris.p) && boris.count(Items.EMERALD) == 2 && boris.count(Items.LAPIS_LAZULI) == 0
                && boris.count(HotelItems.GUEST_CARD) == 1);
            boris.p.removeStatusEffect(ModEffects.WEARINESS);
        });
        until("the whole hotel is taken down", 2000, () -> HotelState.of(server).dirty.isEmpty());
        after(1, () -> {
            check("nothing is left of it", HotelTest1.nothingAt(0));
            boris.leaveGame();
        });
    }
}
