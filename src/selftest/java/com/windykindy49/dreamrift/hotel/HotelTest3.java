package com.windykindy49.dreamrift.hotel;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.hotel.HotelTests.checkIn;
import static com.windykindy49.dreamrift.hotel.HotelTests.guest;
import static com.windykindy49.dreamrift.hotel.HotelTests.put;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.room.Scares;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Every room of the first two floors, one after another, each gone through on foot by its rule. -Ddreamrift.selftest.rooms=a,b looks at some of them only. */
final class HotelTest3 {
    private static HotelBot vera;
    private static int chance;
    private static Room now;
    private static int began;

    private HotelTest3() {
    }

    static void script() {
        String only = System.getProperty("dreamrift.selftest.rooms", "");
        Set<String> some = only.isEmpty() ? Set.of() : Set.of(only.split(","));
        after(2, () -> {
            vera = guest("Vera", true);
            chance = Scares.CHANCE;
            Scares.CHANCE = 0;
        });
        checkIn(() -> vera, "Vera");
        List<String> all = new ArrayList<>();
        for (RoomPlan plan : RoomPlans.all()) {
            if (plan.to > 0 && plan.from <= 20 && (some.isEmpty() || some.contains(plan.id.getPath()))) {
                all.add(plan.id.getPath());
            }
        }
        for (String name : all) {
            after(3, () -> {
                DevSelfTest.night();
                vera.p.setHealth(20.0F);
                now = put(vera, name);
                began = HotelTests.server.getTicks();
            });
            until(name + ": one stands in it", 40, () -> vera.room() == now);
            after(1, () -> {
                Room r = now;
                List<String> bad = new ArrayList<>();
                for (RoomDoor d : r.doors) {
                    if (d.hangs() && !(r.world().getBlockState(d.pos).getBlock() instanceof com.windykindy49.dreamrift.hotel.block.HotelDoorBlock)) {
                        bad.add("the door " + d.number + " does not hang at " + d.pos.subtract(r.at));
                    }
                }
                for (Stash s : r.stashes.values()) {
                    // (what stands behind the wall of the twelfth is come to through a door that is not there yet: see the first sitting)
                    boolean behind = r.plan.kind.equals("twelve") && s.pos.getX() > r.spot("thirteen").pos().getX();
                    if (!behind && HotelBot.beside(r.world(), vera.p.getPos(), s.pos) == null && !r.plan.kind.equals("falling")) {
                        bad.add("nobody can come to " + r.world().getBlockState(s.pos).getBlock().getTranslationKey() + " at " + s.pos.subtract(r.at));
                        StringBuilder why = new StringBuilder("from " + vera.p.getPos().subtract(r.at.toCenterPos()) + ":");
                        for (net.minecraft.util.math.BlockPos c : net.minecraft.util.math.BlockPos.iterate(s.pos.add(-1, 0, -1), s.pos.add(1, 0, 1))) {
                            double y = HotelBot.stand(r.world(), c);
                            why.append(" ").append(c.subtract(r.at).toShortString()).append("=").append(r.world().getBlockState(c).getBlock().getTranslationKey().replace("block.dreamrift.hotel_", "")).append("/").append(y)
                                .append(Double.isNaN(y) ? "" : HotelBot.path(r.world(), vera.p.getPos(), new net.minecraft.util.math.Vec3d(c.getX() + 0.5, y, c.getZ() + 0.5)) == null ? " no way" : " ok");
                        }
                        bad.add(why.toString());
                    }
                }
                bad.addAll(HotelTests.apart(r));
                bad.forEach(t -> Dreamrift.LOG.error("SELFTEST note: " + name + ": " + t));
                check(name + ": the doors hang, and everything with a drawer can be come to", bad.isEmpty());
                vera.solve(r);
                // whatever there is to be frightened of on the way, one goes on until one is out
                vera.onUntil("out of " + name, 5000, () -> vera.room() != null && vera.room() != now);
            });
            HotelTests.done(() -> vera, name + ": can be gone through by its rule", 5200);
            after(1, () -> {
                Room r = vera.room();
                check(name + ": and the door leads to the next number", r != null && r.lane == now.lane && r.order == now.order + 1 && r.number == 3);
                Dreamrift.LOG.info("SELFTEST note: " + name + " took " + (HotelTests.server.getTicks() - began) + " ticks, tremble " + Math.round(vera.lodger().tremble));
            });
        }
        HotelTests.checkOut(() -> vera);
        after(1, () -> {
            Scares.CHANCE = chance;
            vera.leaveGame();
        });
        until("the house is taken down", 2000, () -> HotelState.of(HotelTests.server).dirty.isEmpty());
        HotelTest1.gone("and nothing is left of it", 0);
    }
}
