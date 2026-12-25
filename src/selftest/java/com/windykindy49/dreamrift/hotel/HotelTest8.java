package com.windykindy49.dreamrift.hotel;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.hotel.HotelTests.checkIn;
import static com.windykindy49.dreamrift.hotel.HotelTests.guest;
import static com.windykindy49.dreamrift.hotel.HotelTests.put;
import static com.windykindy49.dreamrift.hotel.HotelTests.record;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.hotel.block.HotelLamp;
import com.windykindy49.dreamrift.hotel.entity.BellhopEntity;
import com.windykindy49.dreamrift.hotel.room.Quiet;
import com.windykindy49.dreamrift.hotel.room.Scares;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** Supper in the room: ordered at the desk, brought with two knocks; three knocks are somebody else's. And what courtesy brings in. */
final class HotelTest8 {
    private static HotelBot harry;
    private static Room room;
    private static int chance, coin, had;
    private static float shook;
    private static int[] place;

    private HotelTest8() {
    }

    private static int tips() {
        return Found.tips(harry.p.getInventory()) + record(harry).tips();
    }

    private static HotelScreens.Desk desk() {
        return harry.p.currentScreenHandler instanceof HotelScreens.Desk d ? d : null;
    }

    private static int offer(net.minecraft.item.Item item) {
        for (int i = 0; desk() != null && i < desk().offers.size(); i++) {
            if (desk().offers.get(i).stack().isOf(item)) {
                return HotelScreens.SOLD + i;
            }
        }
        return -1;
    }

    /** In a room of this kind, with a supper due there. */
    private static void enter(String plan, boolean other) {
        DevSelfTest.night();
        harry.p.closeHandledScreen();
        harry.p.getInventory().clear();
        room = put(harry, plan);
        RoomService.expect(harry.lodger(), 2, other);
    }

    private static boolean clear(int[] b) {
        for (BlockPos p : BlockPos.iterate(b[0], b[1], b[2], b[3], b[4], b[5])) {
            if (!HotelTests.hotel().getBlockState(p).isAir()) {
                return false;
            }
        }
        return HotelTests.hotel().getEntitiesByClass(net.minecraft.entity.Entity.class, new net.minecraft.util.math.Box(b[0], b[1], b[2], b[3] + 1, b[4] + 1, b[5] + 1), e -> e != harry.p).isEmpty();
    }

    private static long lit() {
        return room.lamps.stream().filter(p -> room.world().getBlockState(p).contains(HotelLamp.LIT) && room.world().getBlockState(p).get(HotelLamp.LIT)).count();
    }

    static void script() {
        after(2, () -> {
            harry = guest("Harry", true);
            chance = Scares.CHANCE;
            Scares.CHANCE = 0;
            coin = Quiet.COIN;
            record(harry).setKnown();
        });
        checkIn(() -> harry, "Harry");

        // ---- courtesy
        after(2, () -> {
            harry.p.getInventory().clear();
            room = harry.room();
            BlockPos bell = HotelTest1.find(room, HotelBlocks.BELL);
            harry.moveTo(HotelBot.beside(HotelTests.hotel(), harry.p.getPos(), bell), 0.0F, 0.0F);
            had = tips();
            harry.use(bell);
            check("one ring opens the desk, and a supper can be ordered there", desk() != null && offer(HotelItems.SUPPER) > 0);
        });
        after(130, () -> {
            check("as long as one is at the desk nothing is handed over it", tips() == had);
            harry.p.closeHandledScreen();
        });
        until("whoever leaves it at one ring is thanked with a coin", 40, () -> tips() == had + 1);
        after(2, () -> {
            check("and not only in words", harry.lodger().thanked);
            harry.use(HotelTest1.find(room, HotelBlocks.BELL));
            harry.p.closeHandledScreen();
        });
        after(160, () -> check("once a night", tips() == had + 1));

        // ---- the order
        after(2, () -> {
            harry.p.getInventory().clear();
            record(harry).addTips(-record(harry).tips());
            harry.use(HotelTest1.find(room, HotelBlocks.BELL));
            desk().onButtonClick(harry.p, offer(HotelItems.SUPPER));
            check("without tips there is no supper", harry.lodger().supper == 0 && !desk().supperComes());
            harry.p.getInventory().insertStack(Found.mark(new ItemStack(HotelItems.TIP, 7), harry.lodger().stay));
            desk().onButtonClick(harry.p, offer(HotelItems.SUPPER));
            check("it costs three", tips() == 7 - HotelScreens.SUPPER_PRICE && harry.lodger().supper >= 2 && harry.lodger().supper <= 4 && harry.count(HotelItems.SUPPER) == 0);
            check("and the rule of it stands in the booklet from then on", record(harry).met("supper"));
            desk().onButtonClick(harry.p, offer(HotelItems.SUPPER));
            check("one at a time", tips() == 7 - HotelScreens.SUPPER_PRICE);
        });
        after(2, () -> {
            check("the desk knows that it is on its way", desk().supperComes());
            harry.p.closeHandledScreen();
        });

        // ---- two knocks
        after(2, () -> {
            enter("bedroom_small", false);
            harry.p.getHungerManager().setFoodLevel(3);
            harry.lodger().tremble = 60.0F;
        });
        until("somebody comes to the door", 400, () -> room.service() != null);
        after(8, () -> {
            check("it is he", !room.service().other && !room.service().over());
            harry.use(room.service().door().pos);
            check("before he has knocked there is nobody behind it", !room.service().door().open && room.service().openFor() < 0);
        });
        until("he knocks", 120, () -> room.service().knocked() > 0);
        after(40, () -> {
            check("twice, and waits with a tray", room.service().knocked() == 2 && room.service().who() != null && room.service().who().state() == BellhopEntity.WAITS && room.service().who().serving());
            place = room.service().place();
            Vec3d before = harry.p.getPos();
            harry.moveTo(Vec3d.ofBottomCenter(room.entrance()), 180.0F, 0.0F);
            harry.use(room.service().door().pos);
            check("opened to, he is there", room.service().door().open && room.service().who().state() == BellhopEntity.SERVES);
        });
        until("he hands the supper over and bows", 100, () -> {
            harry.gather();
            return harry.count(HotelItems.SUPPER) == 1;
        });
        after(1, () -> {
            check("it is the guest's own from now on", Found.stay(HotelTest1.find(harry, HotelItems.SUPPER)) < 0);
            harry.moveTo(Vec3d.ofBottomCenter(room.entrance().add(0, 0, 2)), 0.0F, 0.0F);
        });
        until("and pulls the door to behind him", 160, () -> room.service().over() && !room.service().door().open);
        until("nothing is left of him nor of where he stood", 200, () -> clear(place));
        after(1, () -> {
            check("a supper comes once", harry.lodger().supper == 0);
            HotelTest1.find(harry, HotelItems.SUPPER).finishUsing(harry.p.getWorld(), harry.p);
            check("it feeds, and nothing trembles after it", harry.p.getHungerManager().getFoodLevel() >= 17 && harry.lodger().tremble == 0.0F);
        });

        // ---- nobody opens
        after(2, () -> {
            enter("bedroom_small", false);
            RoomService.WAITS = 60;
        });
        until("he comes again on another evening", 400, () -> room.service() != null && room.service().knocked() > 0);
        after(1, () -> place = room.service().place());
        until("he knocks four times over, and goes", 500, () -> room.service().over());
        after(1, () -> check("four times twice, and he will try a later room", room.service().knocked() == 8 && harry.lodger().supper == 3 && !room.service().door().open));
        until("and leaves nothing behind", 200, () -> clear(place));

        // ---- three knocks, and one is wise
        after(2, () -> enter("bedroom_small", true));
        until("somebody else comes", 400, () -> room.service() != null && room.service().knocked() >= 3);
        after(20, () -> {
            check("three knocks, and nobody is there", room.service().other && room.service().knocked() == 3 && room.service().who() == null);
            shook = harry.lodger().tremble;
            place = room.service().place();
            Room next = room.lane.next(room);
            Folds.to(harry.p, Vec3d.ofBottomCenter(next.entrance()), 0.0F);
        });
        until("whoever goes on without opening", 100, () -> harry.room() != room && room.closed());
        after(2, () -> check("comes to no harm, and the supper is still on its way", harry.lodger().tremble <= shook && harry.lodger().supper == 3 && !harry.lodger().other));
        until("what stood behind the door goes with the room", 300, () -> clear(place));

        // ---- three knocks, and one opens
        after(2, () -> enter("bedroom_small", true));
        until("three knocks again", 400, () -> room.service() != null && room.service().knocked() >= 3);
        after(20, () -> {
            harry.lodger().tremble = 0.0F;
            place = room.service().place();
            had = (int)lit();
            harry.moveTo(Vec3d.ofBottomCenter(room.entrance()), 180.0F, 0.0F);
            harry.use(room.service().door().pos);
            check("the door opens on nobody", room.service().door().open && room.service().who() == null);
            harry.moveTo(new Vec3d(place[0] + 2.5, place[1] + 1.0, place[2] + 2.5), 180.0F, 0.0F);
        });
        after(25, () -> check("one can step out there and is not lost", harry.room() == room && harry.p.getZ() < room.at.getZ()));
        after(1, () -> harry.moveTo(Vec3d.ofBottomCenter(room.entrance().add(0, 0, 2)), 0.0F, 0.0F));
        until("the lamps go out", 80, () -> had > 0 && lit() == 0);
        until("the door falls to", 60, () -> !room.service().door().open);
        until("and in the end there is light again", 400, () -> room.service().over() && lit() == had);
        after(1, () -> {
            check("that was a fright", harry.lodger().tremble >= 25.0F);
            check("and there is no supper tonight", harry.lodger().supper == 0 && harry.count(HotelItems.SUPPER) == 0);
        });
        until("that place is gone too", 200, () -> clear(place));

        // ---- where he comes and where he does not
        after(2, () -> {
            RoomService.WAITS = 170;
            enter("tea_room", true);
        });
        until("into a cosy room nobody but the Bellhop finds the way", 400, () -> room.service() != null && room.service().knocked() >= 2);
        after(20, () -> {
            check("two knocks", room.service().knocked() == 2 && !room.service().other);
            enter("asleep", false);
        });
        after(200, () -> check("where one must not be woken nobody knocks", harry.room() == room && room.service() == null && harry.lodger().supper > 0));
        after(1, () -> {
            harry.p.getInventory().clear();
            Room landing = harry.lodger().stay.anchor(10);
            landing.build(true);
            harry.lodger().room = null;
            harry.stop();
            Folds.to(harry.p, Vec3d.ofBottomCenter(landing.spot("porter").pos().offset(landing.spot("porter").facing(), 5)), 0.0F);
        });
        until("to a landing it is brought without knocking", 300, () -> {
            harry.gather();
            return harry.count(HotelItems.SUPPER) == 1;
        });
        after(2, () -> check("and it is the same supper", harry.lodger().supper == 0));

        // ---- guests who want to be left in peace
        after(2, () -> {
            harry.p.getInventory().clear();
            room = put(harry, "many_doors");
            Quiet.COIN = 100;
        });
        until("a corridor of other people's doors", 60, () -> harry.room() == room);
        after(2, () -> {
            RoomDoor d = room.doors.stream().filter(x -> x.role == RoomDoor.Role.SHUT).findFirst().orElseThrow();
            d.glow = true;
            d.show();
            harry.moveTo(Vec3d.ofBottomCenter(d.pos.offset(d.facing)), 0.0F, 0.0F);
            harry.use(d.pos);
            check("where a light burns somebody puts it out", !d.glow && !d.open);
        });
        until("and pushes a coin out under the door", 60, () -> {
            harry.gather();
            return harry.count(HotelItems.TIP) == 1;
        });
        after(1, () -> {
            RoomDoor d = room.doors.stream().filter(x -> x.role == RoomDoor.Role.SHUT).findFirst().orElseThrow();
            d.glow = true;
            harry.use(d.pos);
        });
        after(20, () -> {
            harry.gather();
            check("but only once", harry.count(HotelItems.TIP) == 1);
            Quiet.COIN = 0;
            harry.lodger().tremble = 0.0F;
            RoomDoor d = room.doors.stream().filter(x -> x.role == RoomDoor.Role.SHUT).skip(1).findFirst().orElseThrow();
            d.glow = true;
            harry.moveTo(Vec3d.ofBottomCenter(d.pos.offset(d.facing)), 0.0F, 0.0F);
            harry.use(d.pos);
            check("others knock back", !d.glow && harry.lodger().tremble > 4.0F);
        });

        // ---- the bill
        after(2, () -> {
            RoomService.expect(harry.lodger(), 5, false);
            harry.p.getInventory().clear();
            record(harry).addTips(-record(harry).tips());
            harry.p.getInventory().insertStack(Found.keep(new ItemStack(HotelItems.SUPPER)));
            harry.p.getInventory().insertStack(Found.mark(new ItemStack(Items.EMERALD), harry.lodger().stay));
            SleepManager.wake(harry.p, SleepManager.Wake.TIMEOUT, 0.0F, null);
        });
        after(3, () -> {
            check("a supper that never came is not paid for", record(harry).tips() == HotelScreens.SUPPER_PRICE);
            check("one that did is one's own, at home too", harry.count(HotelItems.SUPPER) == 1 && harry.count(Items.EMERALD) == 0);
            Scares.CHANCE = chance;
            Quiet.COIN = coin;
        });
        until("the hotel is taken down again", 2000, () -> HotelState.of(HotelTests.server).dirty.isEmpty());
        HotelTest1.gone("and nothing is left of it", 0);
        after(1, () -> harry.leaveGame());
    }
}
