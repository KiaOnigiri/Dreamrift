package com.windykindy49.dreamrift.hotel;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.ow;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.hotel.HotelTests.checkIn;
import static com.windykindy49.dreamrift.hotel.HotelTests.guest;
import static com.windykindy49.dreamrift.hotel.HotelTests.hold;
import static com.windykindy49.dreamrift.hotel.HotelTests.server;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.block.MoonNailBlock;
import com.windykindy49.dreamrift.core.BorrowedNight;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModItems;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

/** A night in the hotel made longer: a later morning paid for at the desk, bottles of other nights let out, the moon held in the waking world. */
final class HotelTest21 {
    private static HotelBot wilma, yana;
    private static long left;
    private static BlockPos nail;

    private HotelTest21() {
    }

    private static HotelScreens.Desk desk() {
        HotelScreens.openDesk(wilma.p, 0);
        return (HotelScreens.Desk)wilma.p.currentScreenHandler;
    }

    /** The button for a later morning, or -1. */
    private static int button(HotelScreens.Desk d) {
        for (int i = 0; i < d.offers.size(); i++) {
            if (d.offers.get(i).stack().isOf(HotelScreens.LATER_SIGN)) {
                return i;
            }
        }
        return -1;
    }

    private static Stay stay() {
        return wilma.lodger().stay;
    }

    static void script() {
        after(2, () -> {
            wilma = guest("Wilma", true);
            yana = guest("Yana", true);
        });
        checkIn(() -> wilma, "Wilma");
        after(5, () -> {
            HotelGuest g = HotelTests.record(wilma);
            g.addTips(-g.tips() + 14);
            HotelScreens.Desk d = desk();
            int b = button(d);
            check("a later morning is for sale at the desk, for five tips the first time", b >= 0 && d.offers.get(b).price() == HotelScreens.LATER_PRICE);
            left = stay().left();
            d.onButtonClick(wilma.p, HotelScreens.SOLD + b);
            check("paid for, it comes two minutes later", stay().left() - left >= Hotel.LATER - 2 && HotelScreens.purse(wilma.p) == 9);
            d = (HotelScreens.Desk)wilma.p.currentScreenHandler;
            b = button(d);
            check("the next one is dearer", d.offers.get(b).price() == 2 * HotelScreens.LATER_PRICE);
            left = stay().left();
            d.onButtonClick(wilma.p, HotelScreens.SOLD + b);
            check("and one who has not got as much does not get it", stay().left() == left && HotelScreens.purse(wilma.p) == 9);
            g.addTips(40);
            d.onButtonClick(wilma.p, HotelScreens.SOLD + b);
            d = (HotelScreens.Desk)wilma.p.currentScreenHandler;
            d.onButtonClick(wilma.p, HotelScreens.SOLD + button(d));
            d = (HotelScreens.Desk)wilma.p.currentScreenHandler;
            check("three times a night, and no more", stay().laterPrice() == 0 && d.offers.get(button(d)).price() == 0 && HotelScreens.purse(wilma.p) == 49 - 25 && stay().left() - left >= 2 * Hotel.LATER - 2);
            left = stay().left();
            d.onButtonClick(wilma.p, HotelScreens.SOLD + button(d));
            check("the fourth time nothing is taken and nothing given", HotelScreens.purse(wilma.p) == 24 && stay().left() == left);
            wilma.p.closeHandledScreen();
            // ---- somebody else of the company has paid for one since the book was opened
            Hotel.LATER_MOST = 4;
            HotelScreens.Desk old = desk();
            int dear = old.offers.get(button(old)).price();
            stay().later();
            old.onButtonClick(wilma.p, HotelScreens.SOLD + button(old));
            HotelScreens.Desk anew = (HotelScreens.Desk)wilma.p.currentScreenHandler;
            check("nobody pays another price than the one on the button: the book is opened anew", dear == 20 && HotelScreens.purse(wilma.p) == 24 && anew != old && anew.offers.get(button(anew)).price() == 0);
            Hotel.LATER_MOST = 3;
            wilma.p.closeHandledScreen();
            // ---- bottles of other nights
            hold(wilma, new ItemStack(ModItems.NIGHT_VIAL, 5));
            left = stay().left();
            for (int i = 0; i < 5; i++) {
                wilma.p.interactionManager.interactItem(wilma.p, wilma.p.getServerWorld(), wilma.p.getMainHandStack(), Hand.MAIN_HAND);
            }
            Dreamrift.LOG.info("SELFTEST note: the hotel's night: bottles left " + wilma.p.getInventory().count(ModItems.NIGHT_VIAL) + ", empty ones " + wilma.p.getInventory().count(Items.GLASS_BOTTLE) + ", longer by " + (stay().left() - left));
            check("three bottles of night can be let out in one stay, and each is a minute", wilma.p.getInventory().count(ModItems.NIGHT_VIAL) == 2 && wilma.p.getInventory().count(Items.GLASS_BOTTLE) == 3 && stay().left() - left == 3L * BorrowedNight.SCOOP);
        });
        // ---- the moon held in the waking world
        after(5, () -> {
            nail = HotelTests.foot(yana).add(3, 0, 2);
            for (BlockPos q : BlockPos.iterate(nail.add(-1, 0, -1), nail.add(1, 4, 1))) {
                ow.setBlockState(q, Blocks.AIR.getDefaultState());
            }
            ow.setBlockState(nail.down(), Blocks.GRASS_BLOCK.getDefaultState());
            ow.setBlockState(nail, ModBlocks.EATER_NAIL.getDefaultState());
            HotelTests.home(yana);
            ow.setWeather(100000, 0, false, false);
            left = stay().left();
        });
        after(40, () -> {
            check("a night in the hotel goes by as the clock does", left - stay().left() >= 38 && left - stay().left() <= 42);
            BorrowedNight.strike(ow, nail, ow.getBlockState(nail), yana.p);
        });
        after(10, () -> BorrowedNight.strike(ow, nail, ow.getBlockState(nail), yana.p));
        after(10, () -> {
            BorrowedNight.strike(ow, nail, ow.getBlockState(nail), yana.p);
            check("somebody has nailed the moon", BorrowedNight.nailed(server) && ow.getBlockState(nail).get(MoonNailBlock.HOLDS));
        });
        after(2, () -> left = stay().left());
        after(60, () -> {
            check("and in the hotel the night stands as well", stay().left() == left);
            BorrowedNight.broken(ow, nail);
        });
        after(20, () -> {
            check("till the nail is out", stay().left() < left && SleepManager.isAsleep(wilma.p));
            ow.setBlockState(nail, Blocks.AIR.getDefaultState());
            SleepManager.wake(wilma.p, SleepManager.Wake.SELF, 0.0F, null);
        });
        until("what was held is paid back", 1200, () -> {
            if (ow.getTimeOfDay() % 24000L > 21000L || ow.getTimeOfDay() % 24000L < 13000L) {
                com.windykindy49.dreamrift.DevSelfTest.night();
            }
            return BorrowedNight.owed(server) == 0;
        });
        after(2, () -> {
            wilma.leaveGame();
            yana.leaveGame();
        });
    }
}
