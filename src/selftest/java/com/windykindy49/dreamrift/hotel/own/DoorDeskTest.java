package com.windykindy49.dreamrift.hotel.own;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;

import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.guard.strange.DoorDesk;
import com.windykindy49.dreamrift.guard.strange.Strange;
import com.windykindy49.dreamrift.hotel.HotelBot;
import com.windykindy49.dreamrift.hotel.HotelItems;
import com.windykindy49.dreamrift.hotel.HotelOpen;
import com.windykindy49.dreamrift.hotel.HotelScreens;
import com.windykindy49.dreamrift.hotel.Master;
import com.windykindy49.dreamrift.hotel.room.Anchors;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;

/** How one comes by a door to nowhere: three nights at the desk of the hotel. */
public final class DoorDeskTest {
    private static HotelBot rita;

    private DoorDeskTest() {
    }

    /** She speaks to the Porter; whatever lay on the desk before that is taken away. */
    private static void speaks() {
        rita.p.closeHandledScreen();
        ((Anchors.Desk)rita.room().kind).speak(rita.p, HotelOpen.porter(rita.room()));
    }

    /** On which button of the desk two doors lie, or -1. */
    private static int sold() {
        if (rita.p.currentScreenHandler instanceof HotelScreens.Desk d) {
            List<HotelScreens.Offer> all = d.offers;
            for (int i = 0; i < all.size(); i++) {
                if (all.get(i).stack().isOf(Strange.NOWHERE_DOOR_ITEM) && all.get(i).stack().getCount() == 2 && all.get(i).price() == DoorDesk.PRICE) {
                    return HotelScreens.SOLD + i;
                }
            }
        }
        return -1;
    }

    private static int doors() {
        return rita.p.getInventory().count(Strange.NOWHERE_DOOR_ITEM);
    }

    public static void script(MinecraftServer server) {
        after(2, () -> {
            HotelOpen.serve(server);
            rita = HotelOpen.guest("Rita", true);
            HotelOpen.record(rita).setKnown();
        });
        HotelOpen.checkIn(() -> rita, "Rita");
        after(2, () -> {
            Master.beat(rita.p);
            speaks();
            check("the first night: it is only now that she has a number", rita.porterSaid("own.offer") && OwnTest1.says(rita, 218, true) == OwnDesk.YOURS);
            speaks();
            check("and of a door nobody says a word", !rita.porterSaid("own.door") && doors() == 0 && rita.p.currentScreenHandler instanceof HotelScreens.Desk && sold() < 0);
        });
        HotelOpen.checkOut(() -> rita);
        HotelOpen.checkIn(() -> rita, "Rita, the second night,");
        after(2, () -> {
            speaks();
            speaks();
            check("the second night: nor then, however often she asks", !rita.porterSaid("own.door") && doors() == 0 && sold() < 0);
        });
        HotelOpen.checkOut(() -> rita);
        HotelOpen.checkIn(() -> rita, "Rita, the third night,");
        after(2, () -> {
            speaks();
            check("the third night the Porter puts two doors on the desk, and the book of the house stays shut", rita.porterSaid("own.door") && doors() == 2 && !(rita.p.currentScreenHandler instanceof HotelScreens.Desk)
                && Sonnik.knows(HotelOpen.dreamer(rita), "guard_door"));
            speaks();
            int at = sold();
            check("he does it once, and from then on he sells them", doors() == 2 && at > 0);
            rita.p.getInventory().insertStack(new ItemStack(HotelItems.TIP, 30));
            rita.p.currentScreenHandler.onButtonClick(rita.p, at);
            check("two more of them for tips", doors() == 4 && rita.p.getInventory().count(HotelItems.TIP) == 30 - DoorDesk.PRICE);
            rita.p.currentScreenHandler.onButtonClick(rita.p, at);
            check("and none to whoever has too few", doors() == 4 && rita.p.getInventory().count(HotelItems.TIP) == 30 - DoorDesk.PRICE);
        });
        HotelOpen.checkOut(() -> rita);
        after(2, () -> {
            ItemStack home = OwnTest1.in(rita, Strange.NOWHERE_DOOR_ITEM);
            check("they go home with her, and are doors like any other", home.getCount() == 4 && !home.hasNbt());
            rita.leaveGame();
        });
    }
}
