package com.windykindy49.dreamrift.hotel.wing;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.until;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.hotel.FloorPlan;
import com.windykindy49.dreamrift.hotel.Further;
import com.windykindy49.dreamrift.hotel.HotelBot;
import com.windykindy49.dreamrift.hotel.HotelGuest;
import com.windykindy49.dreamrift.hotel.HotelOpen;
import com.windykindy49.dreamrift.hotel.HotelState;
import com.windykindy49.dreamrift.hotel.Master;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomDoor;
import com.windykindy49.dreamrift.hotel.RoomPlan;
import com.windykindy49.dreamrift.hotel.block.HotelLamp;
import com.windykindy49.dreamrift.hotel.room.TwelveRoom;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.block.BlockState;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.util.math.Vec3d;

/** Beyond the hundredth number: how one comes there, what is drawn there, what is untrue in its rooms besides their own, one at a time and two at once, and that there is always a way through. */
public final class WingTest1 {
    static HotelBot hugo;
    private static Room room;
    private static Vec3d in;
    private static float health;
    private static int passed;

    private WingTest1() {
    }

    private static Twist twist(Room r, String id) {
        return r.twists.stream().filter(t -> t.id().equals(id)).findFirst().orElseThrow();
    }

    public static void script() {
        after(2, () -> {
            hugo = HotelOpen.guest("Hugo", true);
            veteran(hugo, 100);
            drawn();
        });

        // ------------------------------------------------------------------------------------------------ the door behind the hundredth number
        HotelOpen.checkIn(() -> hugo, "Hugo");
        HotelOpen.ride(() -> hugo, 100);
        after(4, () -> {
            HotelOpen.longer(hugo);
            Room r = hugo.room();
            check("after the hundredth number the door has none for whoever has not stopped the master of the house", r.exit != null && r.exit.number.isEmpty() && !Further.open(r.stay));
            hugo.use(r.exit.pos);
            check("and does not open", !r.exit.open);
            Master.beat(hugo.p);
            check("when he is stopped, it is 101 (" + r.exit.number + ")", r.exit.number.equals("101") && Further.open(r.stay));
            hugo.went.clear();
            hugo.onUntil("to the landing after number 110", 40000, () -> hugo.lodger() == null || hugo.lodger().room != null && hugo.lodger().room.lane == null && hugo.lodger().room.number == 110);
        });
        HotelOpen.done(() -> hugo, "from number 101 to the landing after number 110 on foot", 40000);
        after(2, () -> {
            Dreamrift.LOG.info("SELFTEST note: went through " + hugo.went);
            HotelGuest g = HotelOpen.record(hugo);
            check("the landing after number 110 is reached", hugo.room() != null && hugo.room().number == 110 && g.landing() == 110 && g.raw().getInt("wing") == 110);
            check("the chapter about the wing is open", Sonnik.knows(HotelOpen.dreamer(hugo), "wing_beyond"));
            HotelState.Line line = HotelState.of(HotelOpen.server()).line(hugo.p.getUuid());
            check("ten numbers are written down for tonight, and 110 for good: " + line.night + ", " + line.best, line.night == 10 && line.best == 110);
            HotelOpen.longer(hugo);
            hugo.went.clear();
            hugo.onUntil("into the corridor behind number 112", 40000, () -> hugo.lodger() == null || hugo.room() != null && hugo.room().number == 112);
        });
        HotelOpen.done(() -> hugo, "on to number 112", 40000);
        after(TwelveRoom.STILL + 60, () -> {
            room = hugo.room();
            check("behind it, too, somebody who stands still finds a door", room.kind instanceof TwelveRoom t && t.open());
            RoomDoor d = room.doors.stream().filter(x -> x.role == RoomDoor.Role.SIDE).findFirst().orElse(null);
            check("and it says 113 (" + (d == null ? "" : d.number) + "), while the way on says 114 (" + room.exit.number + ")", d != null && d.number.equals("113") && room.exit.number.equals("114"));
            check("on the doors nobody opens there are numbers of the same hundred", room.doors.stream().allMatch(x -> x.number.isEmpty() || Integer.parseInt(x.number) > 100));
        });

        // ------------------------------------------------------------------------------------------------ each of them by itself
        after(2, () -> {
            HotelOpen.longer(hugo);
            check("of whatever announces the staff 1440 ticks go by here in the time of 1200, and 1920 far beyond", HotelOpen.steps(150, 1200) == 1440 && HotelOpen.steps(1301, 1200) == 1920 && HotelOpen.steps(50, 1200) == 1200);
            check("whoever goes wrong is taken back farther: " + FloorPlan.back(206, 3) + ", " + FloorPlan.back(58, 3) + ", " + FloorPlan.back(509, 3), FloorPlan.back(206, 3) == 201 && FloorPlan.back(58, 3) == 55 && FloorPlan.back(509, 3) == 503);
            room = HotelOpen.put(hugo, "bedroom_twin", 205, "waltz");
        });
        // a waltz
        until("the music stops", 400, () -> hugo.room() == room && !((Twists.Waltz)twist(room, "waltz")).plays() && room.age > 20);
        after(14, () -> {
            in = hugo.p.getPos();
            health = hugo.p.getHealth();
        });
        until("it plays again, and nothing has come of standing still", 200, () -> ((Twists.Waltz)twist(room, "waltz")).plays());
        after(2, () -> check("whoever stands still in the silence is left alone", hugo.p.getHealth() == health && hugo.p.getPos().distanceTo(in) < 0.3));
        until("it stops once more", 400, () -> !((Twists.Waltz)twist(room, "waltz")).plays());
        after(14, () -> {
            hugo.minds = false;
            hugo.then("walks where one should not", 30, () -> {
                hugo.stride(hugo.p.getPos().add(0.0, 0.0, 0.18));
                return hugo.p.getZ() > room.entrance().getZ() + 2.4;
            });
        });
        until("whoever moves in the silence has them after them", 200, () -> HotelOpen.carried(hugo));
        until("and is back at the door", 200, () -> !HotelOpen.carried(hugo));
        after(3, () -> check("two hearts poorer: " + health + ", " + hugo.p.getHealth(), hugo.p.getHealth() <= health - 3.5F && hugo.p.getPos().distanceTo(Vec3d.ofBottomCenter(room.entrance())) < 1.6 && hugo.room() == room));

        // steps behind one
        after(2, () -> {
            hugo.minds = true;
            hugo.p.setHealth(20.0F);
            room = HotelOpen.put(hugo, "corridor", 205, "steps");
        });
        until("another room", 60, () -> hugo.room() == room);
        after(2, () -> hugo.go("walks on", 200, () -> Vec3d.ofBottomCenter(room.entrance()).add(0.0, 0.0, 8.0)));
        HotelOpen.done(() -> hugo, "some way into it", 240);
        after(2, () -> {
            check("nothing comes of steps behind one (" + hugo.p.getPos() + " in " + hugo.room() + ")", hugo.room() == room && !HotelOpen.carried(hugo) && hugo.p.getZ() > room.entrance().getZ() + 6.0);
            hugo.turn(90.0F);
        });
        after(6, () -> {
            check("nor of a look to the side", !HotelOpen.carried(hugo));
            hugo.turn(180.0F);
        });
        until("whoever looks round is taken back", 40, () -> HotelOpen.carried(hugo));
        until("to the door they came in by", 200, () -> !HotelOpen.carried(hugo));
        after(3, () -> check("and stands there", hugo.p.getPos().distanceTo(Vec3d.ofBottomCenter(room.entrance())) < 1.6 && hugo.p.getHealth() == 20.0F));

        // a clock
        after(2, () -> room = HotelOpen.put(hugo, "bedroom_small", 205, "clock"));
        until("a room with a clock", 60, () -> hugo.room() == room);
        after(4, () -> {
            Twists.Clock c = (Twists.Clock)twist(room, "clock");
            int t = Twists.Clock.time(room), n = 0;
            check("there is time to walk through four times over (" + t + " ticks)", t >= room.plan.sz / HotelBot.WALK * 4);
            long lit = lit(room);
            while (c.struck() < 12 && n++ < 60000) {
                c.tick();
            }
            check("with every stroke lamps go out: " + lit + ", " + lit(room), lit > 0 && lit(room) < lit && !HotelOpen.carried(hugo));
            while (c.struck() < 13 && n++ < 60000) {
                c.tick();
            }
            check("it strikes thirteen after " + n + " ticks", Math.abs(n - t) < 60);
        });
        until("whoever is still there is put out", 200, () -> HotelOpen.carried(hugo) || hugo.room() != room);
        until("some numbers back", 400, () -> !HotelOpen.carried(hugo) && hugo.room() != null && hugo.room() != room);
        after(3, () -> check("before number " + FloorPlan.back(206, 1) + " (" + hugo.lodger().number + ", in " + hugo.room() + ")", hugo.lodger().number < 206 && hugo.lodger().number >= FloorPlan.before(FloorPlan.back(206, 1))));

        // lamps that are afraid
        after(2, () -> room = HotelOpen.put(hugo, "bedroom_twin", 205, "dark"));
        until("a room with timid lamps", 60, () -> hugo.room() == room);
        after(20, () -> {
            check("they burn while one stands (" + lit(room) + ")", lit(room) > 0);
            hugo.go("walks", 60, () -> Vec3d.ofBottomCenter(room.entrance()).add(0.0, 0.0, 2.0));
        });
        until("some steps", 80, () -> hugo.idle());
        after(0, () -> check("and are out as soon as one walks", lit(room) == 0));
        after(20, () -> check("one stands a moment, and they burn again", lit(room) > 0));

        // no weight
        after(2, () -> room = HotelOpen.put(hugo, "bedroom_twin", 205, "feather"));
        until("a room without weight", 60, () -> hugo.room() == room);
        after(14, () -> {
            check("one weighs next to nothing", hugo.p.hasStatusEffect(StatusEffects.SLOW_FALLING) && hugo.p.hasStatusEffect(StatusEffects.JUMP_BOOST));
            twist(room, "feather").left(hugo.lodger());
            check("and out of there as much as ever", !hugo.p.hasStatusEffect(StatusEffects.SLOW_FALLING) && !hugo.p.hasStatusEffect(StatusEffects.JUMP_BOOST));
            room = HotelOpen.put(hugo, "bedroom_twin", 205, "liar");
        });

        // a door too many
        until("a room with one door too many", 60, () -> hugo.room() == room);
        after(40, () -> {
            RoomDoor d = ((Twists.Liar)twist(room, "liar")).door();
            check("there is a door more, and its number does not follow: " + (d == null ? "" : d.number) + " beside " + room.exit.number, d != null && d.hangs() && !d.number.equals(room.exit.number) && d.role == RoomDoor.Role.LIAR);
            if (d != null) {
                hugo.moveTo(Vec3d.ofBottomCenter(d.pos.offset(d.facing.getOpposite())), d.facing.asRotation(), 0.0F);
                hugo.use(d.pos.up());
            }
        });
        until("opened, it leads back", 200, () -> HotelOpen.carried(hugo) || hugo.room() != room);
        until("by more than three", 400, () -> !HotelOpen.carried(hugo) && hugo.room() != null && hugo.room() != room);
        after(3, () -> {
            check("before number 201 (" + hugo.lodger().number + ")", hugo.lodger().number <= 201);
            Set<String> met = new HashSet<>(HotelOpen.record(hugo).allMet());
            check("which is a lesson: it stands in the booklet, and in the book", met.contains("wing_liar") && Sonnik.knows(HotelOpen.dreamer(hugo), "wing_liar"));
        });

        // ------------------------------------------------------------------------------------------------ two at once, and through all the same
        List<String> all = new ArrayList<>(Twists.names());
        for (int i = 0; i < all.size(); i++) {
            for (int j = i; j < all.size(); j++) {
                String a = all.get(i), b = all.get(j);
                if (i != j && !Twists.together(a, b)) {
                    continue;
                }
                String what = i == j ? a : a + " and " + b;
                List<String> plans = plans(a, b);
                after(2, () -> {
                    HotelOpen.longer(hugo);
                    hugo.p.setHealth(20.0F);
                    String plan = plans.get(Math.floorMod(what.hashCode(), plans.size()));
                    room = a.equals(b) ? HotelOpen.put(hugo, plan, 205, a) : HotelOpen.put(hugo, plan, 205, a, b);
                    hugo.onUntil("through " + room, 9000, () -> hugo.lodger() == null || hugo.lodger().number > 206 || hugo.lodger().number < 205);
                });
                HotelOpen.done(() -> hugo, "through a room with " + what, 9000);
                after(1, () -> {
                    boolean ok = hugo.lodger() != null && hugo.lodger().number == 207;
                    passed += ok ? 1 : 0;
                    check("there is a way through " + room + " with " + what + " (" + (hugo.lodger() == null ? "gone" : hugo.lodger().number) + ")", ok);
                });
            }
        }
        after(2, () -> {
            Dreamrift.LOG.info("SELFTEST note: " + passed + " rooms with one or two things untrue in them, and through all of them by their rules");
            Set<String> met = new HashSet<>(HotelOpen.record(hugo).allMet());
            check("whoever has been through all of them has read all six rules", List.of("waltz", "steps", "clock", "dark", "feather", "liar").stream().allMatch(t -> met.contains("wing_" + t)));
            HotelOpen.record(hugo).reach(200);
            HotelOpen.longer(hugo);
        });

        // ------------------------------------------------------------------------------------------------ and a whole floor of it
        after(2, () -> {
            room = HotelOpen.put(hugo, "bedroom_small", 201);
            hugo.went.clear();
            hugo.onUntil("to the landing after number 210", 60000, () -> hugo.lodger() == null || hugo.lodger().room != null && hugo.lodger().room.lane == null && hugo.lodger().room.number == 210);
        });
        HotelOpen.done(() -> hugo, "from number 202 to the landing after number 210 on foot, two at a time", 60000);
        after(2, () -> {
            Dreamrift.LOG.info("SELFTEST note: went through " + hugo.went);
            check("the landing after number 210 is reached", hugo.room() != null && hugo.room().number == 210);
            check("the chapter about two at once is open", Sonnik.knows(HotelOpen.dreamer(hugo), "wing_two"));
            HotelOpen.record(hugo).reach(1310);
        });

        // ------------------------------------------------------------------------------------------------ the lift knows them all
        HotelOpen.ride(() -> hugo, 200);
        after(3, () -> {
            HotelOpen.record(hugo).addTips(2);
            com.windykindy49.dreamrift.hotel.HotelScreens.openLift(hugo.p, 200);
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeVarInt(1310);
            hugo.p.networkHandler.onCustomPayload(new CustomPayloadC2SPacket(WingNet.LIFT, buf));
        });
        until("a landing for which the game has no button is reached by lift", 500, () -> hugo.room() != null && hugo.room().number == 1310 && !HotelOpen.carried(hugo));
        after(3, () -> {
            check("it is one of those of the wing: " + hugo.room().plan.name(), hugo.room().plan.name().equals("landing_beyond"));
            check("and the door behind it says 1311 (" + hugo.room().exit.number + ")", hugo.room().exit.number.equals("1311"));
        });
        HotelOpen.checkOut(() -> hugo);
        until("the whole hotel is taken down", 4000, HotelOpen::clean);
        after(1, () -> hugo.leaveGame());
    }

    /** Somebody who knows the house and all who work in it. */
    static void veteran(HotelBot b, int landing) {
        HotelGuest g = HotelOpen.record(b);
        g.setKnown();
        g.reach(landing);
        g.setCard(Math.min(5, landing / 20));
        for (String s : new String[]{"bellhop", "cart", "paperer", "matron", "neighbour", "oversleeper", "liftman", "cat"}) {
            g.meet(s);
        }
    }

    private static long lit(Room r) {
        return r.lamps.stream().filter(p -> {
            BlockState st = r.world().getBlockState(p);
            return st.getBlock() instanceof HotelLamp && HotelLamp.lit(st, false) != st;
        }).count();
    }

    /** The plain rooms of the first floors that can bear both. */
    private static List<String> plans(String a, String b) {
        List<String> out = new ArrayList<>();
        Collection<RoomPlan> all = HotelOpen.plans();
        for (RoomPlan p : all) {
            if (p.kind.equals("plain") && p.to > 0 && p.from <= 30 && Twists.fits(p, false, "", HotelOpen.hides(p), a) && Twists.fits(p, a.equals("locked"), "", HotelOpen.hides(p), a.equals("locked") && b.equals("locked") ? "dark" : b)) {
                out.add(p.name());
            }
        }
        return out;
    }

    // ------------------------------------------------------------------------------------------------ what is drawn

    private static void drawn() {
        Map<Integer, Integer> floors = new TreeMap<>();
        int plain = 0, odd = 0, wrong = 0, rooms = 0, none = 0, wild = 0;
        Set<String> pairs = new HashSet<>();
        for (int seed = 0; seed < 120; seed++) {
            for (int from : new int[]{101, 111, 151, 191}) {
                List<HotelOpen.Drawn> all = HotelOpen.draw(from, seed * 7919L + from);
                rooms += all.size();
                wrong += all.size() == (from == 111 ? 9 : 10) ? 0 : 1;
                for (HotelOpen.Drawn d : all) {
                    floors.merge((d.plan().from - 1) / 10, 1, Integer::sum);
                    // (one where something has to be looked for has enough to it as it is)
                    boolean p = d.plan().kind.equals("plain") && d.number() % 100 != 12 && !Further.searched(d.plan());
                    plain += p ? 1 : 0;
                    odd += p && !d.twists().isEmpty() ? 1 : 0;
                    wild += d.twists().size() > 1 || d.plan().kind.equals("cozy") && !d.twists().isEmpty() ? 1 : 0;
                }
            }
            for (int from : new int[]{201, 341, 1301}) {
                for (HotelOpen.Drawn d : HotelOpen.draw(from, seed * 104729L + from)) {
                    rooms++;
                    List<String> t = new ArrayList<>(d.twists());
                    boolean p = d.plan().kind.equals("plain") && d.number() % 100 != 12;
                    int n = t.size() + (p && d.key() ? 1 : 0);
                    none += p && n < 2 ? 1 : 0;
                    wild += t.size() > 2 || d.plan().kind.equals("cozy") && !t.isEmpty() || !Twists.bears(d.plan()).containsAll(t) || t.contains("steps") && d.key() ? 1 : 0;
                    if (t.size() == 2) {
                        wild += Twists.together(t.get(0), t.get(1)) ? 0 : 1;
                        pairs.add(t.get(0).compareTo(t.get(1)) < 0 ? t.get(0) + "+" + t.get(1) : t.get(1) + "+" + t.get(0));
                    }
                }
            }
        }
        Dreamrift.LOG.info(String.format(Locale.ROOT, "SELFTEST note: of %d rooms drawn beyond the hundredth number, by floors %s; something untrue in %d of %d plain ones up to 200; fewer than two in %d plain ones after it; pairs %s", rooms, floors, odd, plain, none, pairs));
        check("every ten numbers have their rooms", wrong == 0);
        // (the second floor has most of its rooms from the first; what is its own are the corridor behind number twelve and a few odd ones)
        List<Integer> many = floors.values().stream().sorted().toList();
        check("rooms of every floor there is come there, and none crowds out the others", floors.size() >= 6 && many.get(0) > 40 && many.get(1) * 4 > many.get(many.size() - 1) * 3);
        check("between the hundredth and the two hundredth something is untrue in nearly every second plain room", Math.abs(odd * 100 / Math.max(1, plain) - Further.SINGLE) < 9);
        check("nothing is drawn that a room cannot bear, and no two that do not go together", wild == 0);
        check("after the two hundredth there are two at a time in plain rooms, but for a few that bear no more (" + none + ")", none * 12 < rooms);
        check("behind 112 there is the corridor with the door that is not there, and behind 1312 the last of them", HotelOpen.draw(111, 5L).get(1).plan().name().equals("twelve") && HotelOpen.draw(1311, 5L).get(1).plan().name().equals("twelve_last"));
    }
}
