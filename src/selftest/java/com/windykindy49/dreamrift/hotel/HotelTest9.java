package com.windykindy49.dreamrift.hotel;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.hotel.HotelTests.checkIn;
import static com.windykindy49.dreamrift.hotel.HotelTests.checkOut;
import static com.windykindy49.dreamrift.hotel.HotelTests.d;
import static com.windykindy49.dreamrift.hotel.HotelTests.guest;
import static com.windykindy49.dreamrift.hotel.HotelTests.record;
import static com.windykindy49.dreamrift.hotel.HotelTests.server;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Sonnik;
import java.util.function.Supplier;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** From the landing after the twentieth number up on foot, each room by its rule and by whoever looks in: the linen floor and the flooded one here, the two above them in the tenth sitting. */
final class HotelTest9 {
    private static HotelBot petra;

    private HotelTest9() {
    }

    static void script() {
        climb(() -> petra, b -> petra = b, "Petra", 20);
        floor(() -> petra, 21, "hotel_linen");
        after(1, () -> {
            check("the Matron has been met on the linen floor, and is in the book and in the rules", record(petra).met("matron") && Sonnik.knows(d(petra), "hotel_matron") && Rulebook.lines(record(petra)).contains("matron"));
            petra.p.getInventory().insertStack(Found.mark(new ItemStack(Items.EMERALD, 2), petra.lodger().stay));
        });
        floor(() -> petra, 31, "hotel_flood");
        after(1, () -> {
            check("an Oversleeper has been met on the flooded floor", record(petra).met("oversleeper") && Sonnik.knows(d(petra), "hotel_oversleeper"));
            check("for the fortieth there is the silver card in place of the bronze one, and nine more places", record(petra).card() == GuestCards.SILVER && petra.count(HotelItems.GUEST_CARD) == 1 && Cloakroom.places(record(petra)) == 27);
            check("past the landing a find is safe", Found.leg(HotelTest1.find(petra, Items.EMERALD)) == 0);
        });
        checkOut(() -> petra);
        until("the whole hotel is taken down", 3000, () -> HotelState.of(server).dirty.isEmpty());
        HotelTest1.gone("nothing is left of it", 0);
        after(1, () -> petra.leaveGame());
    }

    // ------------------------------------------------------------------------------------------------ what this and the next have in common

    /** A guest who has been as far as this landing, and goes there from the lobby by lift. */
    static void climb(Supplier<HotelBot> who, java.util.function.Consumer<HotelBot> is, String name, int landing) {
        after(2, () -> {
            HotelBot b = guest(name, true);
            is.accept(b);
            record(b).reach(landing);
            record(b).setCard(landing / 20);
            for (String s : new String[]{"bellhop", "cart", "paperer", "liftman", "cat"}) {
                record(b).meet(s);
            }
        });
        checkIn(who, name);
        after(3, () -> {
            HotelBot b = who.get();
            record(b).addTips(3);
            check("the lift has a button for every landing one has been to", record(b).landing() == landing);
            HotelScreens.openLift(b.p, 0);
            b.p.currentScreenHandler.onButtonClick(b.p, landing / 10);
        });
        until("the lift stands at the landing after number " + landing, 400, () -> who.get().room() != null && who.get().room().number == landing && who.get().lodger().crossing == null);
        after(4, () -> check("and has taken a tip for it", HotelScreens.purse(who.get().p) == 2));
    }

    /** Up the ten numbers from this one to the next landing. */
    static void floor(Supplier<HotelBot> who, int from, String chapter) {
        int to = from + 9;
        after(2, () -> {
            HotelBot b = who.get();
            DevSelfTest.night();
            b.went.clear();
            b.p.setHealth(20.0F);
            b.lodger().stay.lose(-6000);
            b.onUntil("to the landing after number " + to, 40000, () -> b.lodger() == null || b.lodger().room != null && b.lodger().room.lane == null && b.lodger().room.number == to);
        });
        HotelTests.done(who, "from number " + from + " to the landing after number " + to + " on foot", 40000);
        after(1, () -> {
            HotelBot b = who.get();
            Dreamrift.LOG.info("SELFTEST note: went through " + b.went);
            check("the landing after number " + to + " is reached", b.room() != null && b.room().number == to && record(b).landing() == to);
            check("the chapter about the floor is open", Sonnik.knows(d(b), chapter));
            b.stop();
        });
    }
}
