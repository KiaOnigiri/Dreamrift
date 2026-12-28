package com.windykindy49.dreamrift.quiet;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.quiet.DevQuiet.in;
import static com.windykindy49.dreamrift.quiet.DevQuiet.note;
import static com.windykindy49.dreamrift.quiet.DevQuiet.ow;
import static com.windykindy49.dreamrift.quiet.DevQuiet.sit;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.quiet.block.ChairBlock;
import com.windykindy49.dreamrift.quiet.entity.SeatEntity;
import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.List;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.village.VillagerProfession;

/** q10: whoever has slept till morning asks for five minutes more: what one has by then nobody takes away, and what comes on top only counts when nobody has woken. And the book in which all of it is written down. */
final class DevQuietMore {
    private static BlockPos b, chair, other;
    private static ServerPlayerEntity one, two;
    private static VillagerEntity man;
    private static Duty duty;
    private static int hour, lull, dusk, asks, quieter, written;

    private DevQuietMore() {
    }

    private static void seated(ServerPlayerEntity p) {
        Duty.Watcher w = duty.watcher(p.getUuid());
        SeatEntity s = SeatEntity.at(duty.world, duty.island.dreamt(w.chair), w.yaw);
        s.spent = true;
        p.startRiding(s, true);
    }

    private static void night(MinecraftServer server) {
        after(2, () -> {
            DevSelfTest.night();
            sit(one, chair);
            sit(two, other);
        });
        until("both nod off", 3000, () -> in(one) && in(two));
        after(2, () -> {
            duty = Duty.of(one.getUuid());
            one.stopRiding();
            two.stopRiding();
            duty.ticks = duty.start(duty.hours) - 40;
            // (as if they had been there all the time)
            duty.watchers.forEach(w -> w.stood = duty.ticks);
        });
        after(3, () -> duty.dawns());
        after(6, () -> {
            check("the night is won, and it goes on all the same", duty.won && duty.phase == Duty.RUNS && duty.more == 0);
            check("what it has brought them they have at once", duty.watchers.stream().allMatch(w -> w.settled));
        });
    }

    static void script(MinecraftServer server) {
        after(1, () -> {
            hour = Duty.HOUR;
            lull = Duty.LULL;
            dusk = Duty.EVENING;
            asks = Duty.ASKS;
            quieter = Duty.QUIETER;
            Duty.HOUR = 220;
            Duty.LULL = 60;
            Duty.EVENING = 80;
            Duty.ASKS = 160;
            Duty.QUIETER = 60;
            Duty.FIVE = 1;
            DevSelfTest.night();
            b = new BlockPos(2300, 150, 1080);
            DevHouses.hold(ow, b, true);
            DevHouses.land(ow, b, 33);
            DevHouses.room(ow, b, true);
            chair = DevHouses.bed(ow, b.add(-1, 0, -2));
            other = b.add(-3, 0, -2);
            one = DevQuiet.guest(server, "Later", b);
            two = DevQuiet.guest(server, "Latest", b.add(1, 0, 1));
            ow.setBlockState(chair, QuietThings.CHAIR.getDefaultState().with(ChairBlock.FACING, Direction.WEST));
            ((ChairBlock.Kept)ow.getBlockEntity(chair)).owner = one.getUuid();
            ow.setBlockState(other, QuietThings.CHAIR.getDefaultState().with(ChairBlock.FACING, Direction.EAST));
            ((ChairBlock.Kept)ow.getBlockEntity(other)).owner = one.getUuid();
            Quiet.data(DreamerState.of(one)).putInt(Quiet.CRADLES, 1);
            man = DevHouses.sleeper(ow, b.add(-1, 0, -2), false, VillagerProfession.FARMER);
            written = Logbook.of(server).nights().size();
        });
        // ---- nobody says yes
        night(server);
        until("nobody sits down, and it is morning", 260, () -> duty.phase == Duty.ENDS);
        after(1, () -> check("well", duty.well && duty.won && duty.more == 0));
        until("they are on their chairs", 400, () -> !in(one) && !in(two));
        after(4, () -> {
            check("it counts for both", DreamerState.of(one).count(Quiet.WATCHES) == 1 && DreamerState.of(two).count(Quiet.WATCHES) == 1);
            check("whoever has slept is rested", Restless.well(man));
            List<Logbook.Night> all = Logbook.of(server).nights();
            Logbook.Night last = all.get(all.size() - 1);
            note("written down: " + last);
            check("it is written down", all.size() == written + 1 && last.won() && last.hours() == 8 && last.more() == 0 && last.kind() == WardEntity.VILLAGER && last.who().containsAll(List.of("Later", "Latest")));
            one.stopRiding();
            two.stopRiding();
            one.getInventory().clear();
            two.getInventory().clear();
        });
        // ---- twice more
        night(server);
        after(4, () -> seated(one));
        after(3, () -> {
            check("one of them sits down: that is a yes", duty.more == 1 && duty.phase == Duty.RUNS);
            check("the clock has gone back to five to six: " + duty.minutes(), Math.abs(duty.minutes() - (60.0F * duty.hours - 5.0F)) < 0.01F && duty.pace() == 0.0F);
            check("in the quiet before it guards can be set", duty.time() == Firm.GUARDS);
            check("their ears are the sharper: " + duty.sharper(), duty.sharper() > 1.3F);
            one.stopRiding();
        });
        until("they come", 200, () -> !duty.foes.isEmpty());
        after(1, () -> check("nothing gives way any more, and the hand goes on", duty.time() == Firm.NOTHING && duty.pace() > 0.0F));
        until("and it is six again", 400, () -> {
            duty.ward.soothed(3.0F);
            return duty.asksNow();
        });
        after(1, () -> {
            check("that was one, and nobody has woken", duty.more == 1 && duty.phase == Duty.RUNS && duty.foes.isEmpty());
            seated(one);
        });
        until("one of them goes on", 60, () -> duty.more == 2);
        after(2, () -> {
            duty.rises(two);
            duty.rises(two);
        });
        until("the other has had enough", 40, () -> !in(two));
        after(3, () -> check("and has what has come on top, for nobody had come yet: " + two.getInventory().count(QuietGear.HOUR), two.getInventory().count(QuietGear.HOUR) >= 2));
        after(1, () -> {
            two.stopRiding();
            sit(two, other);
        });
        until("they look in once more", 260, () -> in(two));
        after(2, () -> check("whoever only looks in has no share in it", duty.more == 2 && duty.stayed().contains(one) && !duty.stayed().contains(two)));
        until("till they come again", 200, () -> !duty.foes.isEmpty());
        after(2, () -> duty.ward.beset(1000.0F));
        after(3, () -> check("now they have woken: it is over, and the night is won all the same", duty.phase == Duty.ENDS && !duty.well && duty.won));
        until("one wakes on one's chair", 400, () -> !in(one));
        after(4, () -> {
            check("the night counts", DreamerState.of(one).count(Quiet.WATCHES) == 2);
            check("and once, however often one has sat down to it", DreamerState.of(two).count(Quiet.WATCHES) == 2);
            check("what had come on top is gone: " + one.getInventory().count(QuietGear.HOUR) + " hours", one.getInventory().count(ModItems.DREAM_THREAD) == 0 && one.getInventory().count(QuietGear.HOUR) == 0);
            List<Logbook.Night> all = Logbook.of(server).nights();
            Logbook.Night last = all.get(all.size() - 1);
            check("and how often they had them is written down: " + last.more(), last.won() && last.more() == 1);
            check("a grown man asks, a child does not", new int[]{Hours.count(Hours.Night.CRADLE)}[0] == 5);
            for (int n = 1; n < 14; n++) {
                List<Hours.Band> bands = Hours.more(n, ow.random);
                check("five minutes, for the " + n + ". time: " + bands.size() + " kinds", bands.size() >= 2 && bands.stream().allMatch(q -> q.times() > 0 && (q.every() == 0 || q.first() + (q.times() - 1) * q.every() <= 1200 + 140)));
            }
            one.stopRiding();
            two.stopRiding();
            Duty.HOUR = hour;
            Duty.LULL = lull;
            Duty.EVENING = dusk;
            Duty.ASKS = asks;
            Duty.QUIETER = quieter;
            Duty.FIVE = 0;
        });
    }
}
