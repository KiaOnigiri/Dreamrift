package com.windykindy49.dreamrift.hotel;

import static com.windykindy49.dreamrift.DevSelfTest.Y;
import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.ow;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.hotel.HotelTests.checkIn;
import static com.windykindy49.dreamrift.hotel.HotelTests.checkOut;
import static com.windykindy49.dreamrift.hotel.HotelTests.d;
import static com.windykindy49.dreamrift.hotel.HotelTests.guest;
import static com.windykindy49.dreamrift.hotel.HotelTests.hold;
import static com.windykindy49.dreamrift.hotel.HotelTests.hotel;
import static com.windykindy49.dreamrift.hotel.HotelTests.put;
import static com.windykindy49.dreamrift.hotel.HotelTests.record;
import static com.windykindy49.dreamrift.hotel.HotelTests.server;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Fear;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.hotel.block.Late;
import com.windykindy49.dreamrift.hotel.entity.BellhopEntity;
import com.windykindy49.dreamrift.hotel.entity.EchoEntity;
import com.windykindy49.dreamrift.hotel.entity.LuggageCartEntity;
import com.windykindy49.dreamrift.hotel.entity.MatronEntity;
import com.windykindy49.dreamrift.hotel.entity.PorterEntity;
import com.windykindy49.dreamrift.hotel.entity.ServiceDoorEntity;
import com.windykindy49.dreamrift.hotel.room.Echoes;
import com.windykindy49.dreamrift.hotel.room.Fears;
import com.windykindy49.dreamrift.hotel.room.Luggage;
import com.windykindy49.dreamrift.hotel.room.Night;
import com.windykindy49.dreamrift.hotel.room.Scares;
import com.windykindy49.dreamrift.hotel.room.Yesterday;
import com.windykindy49.dreamrift.hotel.room.Yours;
import com.windykindy49.dreamrift.hotel.waking.Livery;
import com.windykindy49.dreamrift.hotel.waking.Lodging;
import com.windykindy49.dreamrift.hotel.waking.PutBack;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** Floors 61 to 99, one thing after another: every room by its rule and against it, the nine fears, one's own echo, what one cannot explain; and in the waking world what is brought home from there. */
final class HotelTest15 {
    private static final BlockPos O = new BlockPos(180, Y, 90);
    private static HotelBot viggo, wilma;
    private static Room room;
    private static int chance, at;
    private static float was;
    private static Vec3d here;
    private static BlockPos spot;
    private static MobEntity mob;
    private static LuggageCartEntity cart, carted;
    private static EchoEntity one;
    private static ItemStack key = ItemStack.EMPTY;

    private HotelTest15() {
    }

    private static int now() {
        return server.getTicks();
    }

    private static BlockState state(BlockPos p) {
        return hotel().getBlockState(p);
    }

    private static <T extends Entity> List<T> all(Class<T> type) {
        return hotel().getEntitiesByClass(type, room.space().expand(3.0), e -> e.isAlive());
    }

    static boolean deed(HotelBot b, String name) {
        var a = server.getAdvancementLoader().get(Dreamrift.id("deeds/hotel/" + name));
        if (a == null) {
            Dreamrift.LOG.error("SELFTEST note: there is no deed " + name);
            return false;
        }
        return b.p.getAdvancementTracker().getProgress(a).isDone();
    }

    private static void enter(String plan, int from, Consumer<FloorPlan.Choice> how, ItemStack... things) {
        DevSelfTest.night();
        HotelBot b = viggo;
        b.p.closeHandledScreen();
        b.p.stopRiding();
        b.p.getInventory().clear();
        b.p.clearStatusEffects();
        b.p.setHealth(20.0F);
        b.p.setSneaking(false);
        b.p.setSprinting(false);
        b.avoid = java.util.Set.of();
        b.speed = HotelBot.WALK;
        b.minds = false;
        Echoes.leave(b.lodger());
        for (ItemStack s : things) {
            b.p.getInventory().insertStack(s);
        }
        room = put(b, plan, from, how);
    }

    private static void enter(String plan, int from, ItemStack... things) {
        enter(plan, from, c -> {
        }, things);
    }

    private static void inside(String what, Runnable then) {
        until(what, 60, () -> viggo.room() == room);
        after(2, then);
    }

    /** Through a room by its rule, from its door to the next. */
    private static void byRule(String plan, int from, String kind, Consumer<FloorPlan.Choice> how) {
        after(2, () -> enter(plan, from, how));
        inside("in " + plan, () -> {
            viggo.minds = true;
            Room r = room;
            // (some rules have one out of the room before one has got to its door)
            viggo.onUntil("through " + plan, 9400, () -> viggo.lodger() == null || viggo.room() != null && viggo.room() != r && viggo.lodger().crossing == null);
        });
        HotelTests.done(() -> viggo, plan + ": who keeps its rule gets through", 9500);
        until("and is in the next room", 160, () -> viggo.lodger().crossing == null && viggo.room() != null && viggo.room() != room);
        if (kind != null) {
            after(2, () -> {
                check(plan + ": it is in the booklet and in the book", record(viggo).met(kind) && Rulebook.lines(record(viggo)).contains(kind) && Sonnik.knows(d(viggo), "hotel_room_" + kind));
                check(plan + ": and there is a deed for it", deed(viggo, "room_" + kind));
            });
        }
    }

    private static void byRule(String plan, int from, String kind) {
        byRule(plan, from, kind, c -> {
        });
    }

    private static void fear(String plan, Fear fear) {
        byRule(plan, 71, null, c -> c.fear = fear.id);
        after(1, () -> check("the rule of " + fear.id + " held there, and holds no longer", room.fear.equals(fear.id) && (Fears.over(room) || fear == Fear.MIRE)));
    }

    private static void at(double x, double y, double z, float yaw) {
        viggo.moveTo(new Vec3d(room.at.getX() + (room.flip ? room.plan.sx - x : x), room.at.getY() + y, room.at.getZ() + z), yaw, 0.0F);
    }

    /** Whether they have been brought back to the door. */
    private static boolean back() {
        return viggo.lodger().crossing == null && viggo.p.squaredDistanceTo(Vec3d.ofBottomCenter(room.entrance())) < 2.0;
    }

    /** Rooms by name, each as often as is said behind a colon, every time put together anew: for whoever has changed one of them (-Ddreamrift.hotel.walk=lights_out:3,own_place). */
    static void walk(String rooms) {
        after(1, () -> {
            viggo = guest("Viggo", true);
            HotelTest13.seasoned(viggo);
        });
        checkIn(() -> viggo, "Viggo");
        for (String s : rooms.split(",")) {
            String[] at = s.split(":");
            for (int i = 0; i < (at.length > 1 ? Integer.parseInt(at[1]) : 1); i++) {
                long k = i * 7919L;
                after(2, () -> {
                    // (it does not dawn on them)
                    viggo.lodger().stay.lose(-6000);
                    enter(at[0], HotelTests.floor(at[0]), c -> c.seed += k);
                    Dreamrift.LOG.info("SELFTEST note: " + room + ", seed " + room.seed);
                });
                inside("in " + at[0], () -> {
                    viggo.minds = true;
                    viggo.went.clear();
                    Room r = room;
                    viggo.onUntil("through " + at[0], 6000, () -> viggo.lodger() == null || viggo.room() != null && viggo.room() != r && viggo.lodger().crossing == null);
                });
                HotelTests.done(() -> viggo, "through " + at[0] + " " + k, 6100);
                after(1, () -> Dreamrift.LOG.info("SELFTEST note: went through " + viggo.went));
            }
        }
        checkOut(() -> viggo);
        after(1, () -> viggo.leaveGame());
    }

    static void script() {
        after(2, () -> {
            viggo = guest("Viggo", true);
            chance = Scares.CHANCE;
            Scares.CHANCE = 0;
            for (String s : new String[]{"bellhop", "cart", "paperer", "liftman", "cat", "matron", "neighbour", "oversleeper"}) {
                record(viggo).meet(s);
            }
        });
        checkIn(() -> viggo, "Viggo");

        // ------------------------------------------------------------------------------------------------ each of the odd rooms by its rule
        byRule("one_lamp", 61, "one_lamp");
        byRule("lights_out", 61, "lights_out");
        byRule("cases", 71, "cases");
        byRule("nested", 71, "nested");
        byRule("watchers", 71, "watchers");
        byRule("two_times", 81, "two_times");
        byRule("cords", 81, "cords");
        byRule("echo_hall", 81, "echo_hall");
        byRule("own_room", 91, "misplaced");
        byRule("selves", 91, "selves");
        after(1, () -> check("nobody has come to harm by keeping the rules", viggo.p.getHealth() > 0.0F));

        // ------------------------------------------------------------------------------------------------ and against it
        after(2, () -> enter("one_lamp", 61));
        inside("in the hall with one light for all its lamps", () -> {
            Night.OneLamp kind = (Night.OneLamp)room.kind;
            check("one of them burns, and only about it is there a floor", kind.burns(0) && !kind.burns(1) && !state(room.spots("lamp").get(0).pos().down(3)).isAir() && state(room.spots("lamp").get(4).pos().down(3)).isAir());
            viggo.use(room.spots("lamp").get(6).pos());
        });
        after(Night.OneLamp.HOLDS + 14, () -> {
            Night.OneLamp kind = (Night.OneLamp)room.kind;
            check("another lit, the first is out and the boards about it are gone", kind.burns(6) && !kind.burns(0) && state(room.spots("lamp").get(0).pos().down(3)).isAir() && !state(room.spots("lamp").get(6).pos().down(3)).isAir());
            was = viggo.lodger().tremble;
            viggo.moveTo(Vec3d.ofBottomCenter(room.entrance()).add(0.0, -5.0, 5.0), 0.0F, 0.0F);
        });
        until("whoever falls is back at the first lamp, which burns again", 80, () -> back() && ((Night.OneLamp)room.kind).burns(0));
        after(1, () -> check("frightened, and none the worse", viggo.lodger().tremble > was + 10.0F && viggo.p.getHealth() == 20.0F));

        after(2, () -> enter("lights_out", 61));
        inside("in the dormitory", () -> {
            MatronEntity she = ((Night.LightsOut)room.kind).matron();
            check("somebody is on watch in it", she != null && she.state() == MatronEntity.WALKS);
            check("its lamps are out", room.trail != null && room.trail.dark() > 6);
            at = room.trail.dark();
            viggo.lodger().hidden = true;
            here = she.getPos();
        });
        until("a lamp comes on where somebody goes by", 60, () -> {
            at(5.5, 1.0, Math.min(9.0, viggo.p.getZ() - room.at.getZ() + 0.2), 0.0F);
            return room.trail.dark() < at;
        });
        until("and brings her", 260, () -> {
            MatronEntity she = ((Night.LightsOut)room.kind).matron();
            viggo.lodger().hidden = she.squaredDistanceTo(viggo.p) > 36.0;
            return she.state() == MatronEntity.FINDS || she.state() == MatronEntity.TUCKS || she.squaredDistanceTo(viggo.p) < 16.0;
        });

        after(2, () -> enter("cases", 71));
        inside("before the suitcases", () -> {
            List<Room.Place> labels = room.spots("label");
            check("one of the four labels has the number of the next door", labels.size() == 4 && labels.stream().filter(p -> hotel().getBlockEntity(p.pos()) instanceof com.windykindy49.dreamrift.hotel.block.Fittings.Numbered n && n.number.equals(room.exit.number)).count() == 1);
            here = room.spots("case").get(0).floor();
            viggo.moveTo(here.add(0.0, 0.0, 0.1), 0.0F, 0.0F);
        });
        after(2, () -> {
            check("in among the coats of a wrong one, and one stands before somebody's room", ((Luggage.Cases)room.kind).times() == 1 && viggo.p.getPos().distanceTo(room.spots("inside").get(0).floor()) < 0.4);
            viggo.moveTo(viggo.p.getPos().add(0.0, 0.0, -0.2), 180.0F, 0.0F);
        });
        after(2, () -> check("back through the coats, and one is in the hall", ((Luggage.Cases)room.kind).times() == 2 && viggo.p.getPos().distanceTo(here) < 0.4));

        after(2, () -> enter("nested", 71));
        inside("in a room with a door for a mouse", () -> {
            Room.Place small = room.spots("small_door").get(0);
            check("it has the number of the next door", state(small.pos()).getBlock() instanceof Late.SmallDoor && hotel().getBlockEntity(small.pos()) instanceof com.windykindy49.dreamrift.hotel.block.Fittings.Numbered n && n.number.equals(room.exit.number));
            viggo.moveTo(small.floor().add(0.0, 0.0, -1.0), 0.0F, 0.0F);
            viggo.use(small.pos());
        });
        after(20, () -> check("and nobody gets through it", viggo.room() == room && viggo.lodger().crossing == null && viggo.p.getZ() < room.at.getZ() + 8.0));

        after(2, () -> enter("watchers", 71));
        inside("between the suitcases", () -> {
            Luggage.Watchers kind = (Luggage.Watchers)room.kind;
            check("seven of them are none", kind.all().size() == 7 && kind.all().stream().allMatch(b -> b.state() == BellhopEntity.LURKS));
            check("and pass for luggage", kind.all().stream().noneMatch(BellhopEntity::peeks));
            BellhopEntity b = kind.all().get(3);
            here = b.getPos();
            viggo.moveTo(b.getPos().add(room.flip ? 5.0 : -5.0, 0.0, 0.0), 0.0F, 0.0F);
            viggo.look(b.getEyePos());
        });
        after(20, () -> {
            check("looked at, luggage stays where it is", ((Luggage.Watchers)room.kind).all().get(3).getPos().distanceTo(here) < 0.1);
            viggo.turn(viggo.p.getYaw() + 180.0F);
        });
        until("with one's back to it, it is no luggage", 60, () -> ((Luggage.Watchers)room.kind).all().stream().anyMatch(b -> b.peeks() && b.getVelocity().horizontalLengthSquared() > 1.0E-4 || b.getPos().distanceTo(here) < 4.9 && b.getPos().distanceTo(here) > 0.4));

        after(2, () -> enter("two_times", 81));
        inside("in a hall that is there twice", () -> {
            Yesterday.TwoTimes kind = (Yesterday.TwoTimes)room.kind;
            check("one comes in today", !kind.before(viggo.p.getPos()));
            check("and there is no way to the door from here on foot", HotelBot.path(hotel(), viggo.p.getPos(), Vec3d.ofBottomCenter(room.exit.pos.north())) == null);
            spot = room.pos(1, 2, 4);
            viggo.moveTo(Vec3d.ofBottomCenter(room.pos(3, 1, 4)), 90.0F, 0.0F);
            here = viggo.p.getPos();
            viggo.heard.remove("hotel_time");
            viggo.use(spot);
            check("set, a clock takes one over into the evening before, on the spot", kind.times() == 1 && kind.before(viggo.p.getPos()) && Math.abs(viggo.p.getX() - here.x - 12.0) < 0.01 && viggo.p.getZ() == here.z);
            check("and one's eyes are told", viggo.word("hotel_time") != null);
        });

        after(2, () -> enter("cords", 81));
        inside("in the hall with the two bells", () -> {
            check("one is followed by oneself here", Echoes.follows(viggo.lodger()));
            Room.Place c = room.spots("cord").get(0);
            viggo.moveTo(HotelBot.beside(hotel(), viggo.p.getPos(), c.pos()), 0.0F, 0.0F);
            viggo.use(c.pos());
        });
        after(30, () -> {
            check("one bell alone opens nothing", !((Yesterday.Cords)room.kind).isOpen());
            viggo.use(room.exit.pos.up());
            check("the door does not give way", !room.exit.open);
        });

        after(2, () -> enter("echo_hall", 81));
        inside("in the hall where one goes to and fro", () -> check("as many as there are ways for", ((Yesterday.EchoHall)room.kind).walkers() >= 5));
        after(6, () -> {
            check("all of them have one's own face", all(EchoEntity.class).size() == ((Yesterday.EchoHall)room.kind).walkers() && all(EchoEntity.class).stream().allMatch(e -> viggo.p.getUuid().equals(e.owner())));
            one = all(EchoEntity.class).get(0);
            hold(viggo, new ItemStack(Items.IRON_SWORD));
            record(viggo).meet("echo");
            // (at a corner every one of them comes by who goes that way)
            viggo.moveTo(Vec3d.ofBottomCenter(room.pos(20, 1, 9)), 0.0F, 0.0F);
            viggo.lodger().brushed = -1000;
            at = viggo.lodger().stay.ticks;
        });
        until("whoever stands is gone through", 340, () -> viggo.lodger().brushed > at + Echoes.STANDS);
        after(1, () -> {
            check("and is none the worse for it", viggo.p.getHealth() == 20.0F);
            viggo.lodger().brushed = -100;
            viggo.lodger().still = 0;
        });
        until("whoever runs into them is struck with their own sword", 200, () -> {
            viggo.moveTo(one.getPos().add(0.3, 0.0, 0.0), viggo.p.getYaw(), 0.0F);
            viggo.lodger().still = 0;
            return viggo.p.getHealth() < 20.0F;
        });
        after(1, () -> check("as hard as it strikes (" + viggo.p.getHealth() + ")", Math.abs(viggo.p.getHealth() - (20.0F - Echoes.weight(new ItemStack(Items.IRON_SWORD)))) < 0.6F));

        after(2, () -> enter("own_sitting", 91));
        inside("in a room made of one's own", () -> {
            check("something in it is not where it belongs, and the door has no number", Yours.odd(room) != null && room.exit.number.isEmpty() && room.home != null);
            viggo.use(room.exit.pos.up());
            check("and does not open", !room.exit.open);
            for (BlockPos p : room.stashes.keySet()) {
                check("another thing is only another thing", !Yours.used(viggo.lodger(), room, p));
                break;
            }
            spot = Yours.odd(room);
            BlockState st = state(spot);
            viggo.use(spot);
            check("the right one is gone, and the door has its number (" + st.getBlock().getTranslationKey() + ")", Yours.odd(room) == null && state(spot) != st && room.exit.number.equals("93"));
        });

        after(2, () -> enter("selves", 91));
        until("in a room in which one is already", 60, () -> viggo.room() == room && ((Yours.Selves)room.kind).all().size() >= 5);
        after(2, () -> {
            Yours.Selves kind = (Yours.Selves)room.kind;
            check("one of them has no shadow", kind.all().stream().filter(EchoEntity::bare).count() == 1 && kind.odd().bare());
            // (as when nobody has been here for a while)
            List.copyOf(kind.all()).forEach(Entity::discard);
        });
        after(3, () -> {
            Yours.Selves kind = (Yours.Selves)room.kind;
            check("they are there again for whoever comes back", kind.all().size() >= 5 && kind.all().stream().noneMatch(Entity::isRemoved) && kind.all().stream().filter(EchoEntity::bare).count() == 1 && kind.odd().bare());
            was = viggo.lodger().tremble;
            EchoEntity wrong = kind.all().stream().filter(e -> !e.bare()).findFirst().orElseThrow();
            viggo.touch(wrong);
            check("the wrong one: all of them look round, and the door stays as it is", viggo.lodger().tremble > was + 8.0F && !kind.open() && room.exit.number.isEmpty());
            viggo.touch(kind.odd());
            check("the right one is gone", kind.open() && kind.odd().going() && room.exit.number.equals("93") && deed(viggo, "not_me"));
        });

        // ------------------------------------------------------------------------------------------------ lamps where one has been
        after(2, () -> enter("late_corridor", 61));
        inside("on the floor after lights out", () -> {
            check("no lamp burns where nobody has been", room.trail != null && room.trail.dark() > 2 && room.lamps.stream().filter(p -> HotelWays3.burns(room, p)).count() <= 3);
            at = room.trail.dark();
            viggo.solve(room);
        });
        until("they come on where one goes by", 600, () -> room.trail.dark() < at - 2);
        after(1, () -> {
            spot = room.lamps.stream().filter(p -> HotelWays3.burns(room, p)).findFirst().orElse(null);
            check("and go on burning behind one", spot != null);
            viggo.stop();
        });
        after(6, () -> {
            long burn = room.lamps.stream().filter(p -> HotelWays3.burns(room, p)).count();
            room.trail.passed(spot.toCenterPos());
            check("the cart takes the light along", room.lamps.stream().filter(p -> HotelWays3.burns(room, p)).count() == burn - 1);
        });

        // ------------------------------------------------------------------------------------------------ out of one's own Book of fears
        after(1, () -> {
            check("who has no fears behind them brings none along", Fears.known(viggo.p).isEmpty());
            for (Fear f : Fear.values()) {
                d(viggo).known.add("fear." + f.id);
            }
            check("who has worked them out brings them all", Fears.known(viggo.p).size() == Fear.values().length);
            enter("packed_bedroom", 71, c -> c.fear = "chase");
            check("the door before such a room has a plate with the sign of the fear", room.lane.room(1).exit.fear.equals("chase") && hotel().getBlockEntity(room.lane.room(1).exit.pos) instanceof com.windykindy49.dreamrift.hotel.block.HotelDoorBlock.Entity e && e.fear == Fear.CHASE.ordinal() + 1);
        });
        fear("packed_bedroom", Fear.CHASE);
        fear("packed_gallery", Fear.DARKNESS);
        fear("packed_bend", Fear.DOORS);
        fear("packed_twin", Fear.FALLING);
        fear("luggage_street", Fear.SILENCE);
        fear("packed_reading", Fear.LATENESS);
        fear("packed_breakfast", Fear.DOUBLE);
        fear("packed_rain", Fear.MIRE);
        fear("left_luggage", Fear.FAMILIAR);
        after(1, () -> check("it is in the book, and there is a deed for it", Sonnik.knows(d(viggo), "hotel_fears") && deed(viggo, "own_fear")));
        for (String plan : new String[]{"corridor", "corridor_bend"}) {
            after(2, () -> enter(plan, 71, c -> c.fear = "silence"));
            inside("where all of the floor is carpet and skirting", () -> check("the bell stands by the door all the same: " + plan,
                BlockPos.stream(room.exit.pos.add(-3, 0, -3), room.exit.pos.add(3, 0, -1)).anyMatch(p -> state(p).isOf(HotelBlocks.BELL))));
        }
        after(2, () -> enter("packed_gallery", 71, c -> c.fear = "chase"));
        inside("something comes after one", () -> at(room.plan.in.x() + 0.5, 1.0, 5.0, 0.0F));
        until("and whoever does not turn round is caught", 500, () -> {
            viggo.turn(0.0F);
            return viggo.lodger().crossing != null || viggo.lodger().tremble > 20.0F && back();
        });
        after(2, () -> enter("packed_reading", 71, c -> c.fear = "double", new ItemStack(Items.IRON_SWORD)));
        inside("somebody stands before the door", () -> at(room.plan.in.x() + 0.5, 1.0, 3.0, 0.0F));
        until("with one's own sword", 60, () -> HotelWays3.shade(viggo, room) != null && HotelWays3.shade(viggo, room).held().isOf(Items.IRON_SWORD));
        after(1, () -> {
            viggo.moveTo(HotelWays3.shade(viggo, room).getPos().add(0.0, 0.0, -3.0), 0.0F, 0.0F);
            viggo.p.swingHand(Hand.MAIN_HAND);
        });
        until("every blow of one's own lands on oneself", 20, () -> viggo.p.getHealth() < 20.0F);

        // ------------------------------------------------------------------------------------------------ oneself, ten seconds ago
        after(2, () -> {
            enter("clock_gallery", 81, new ItemStack(Items.IRON_SWORD));
            viggo.p.getInventory().selectedSlot = 0;
        });
        inside("in a gallery of clocks", () -> {
            Echoes.follow(viggo.lodger());
            here = viggo.p.getPos();
            viggo.go("down the gallery", 400, () -> Vec3d.ofBottomCenter(room.exit.pos.north()));
        });
        until("ten seconds later one comes in by the door", Trace.DELAY + 30, () -> viggo.lodger().echo != null);
        after(1, () -> {
            EchoEntity e = viggo.lodger().echo;
            check("where one was then, with what one had in the hand (" + e.getPos().distanceTo(here) + ")", e.getPos().distanceTo(here) < 1.5 && e.held().isOf(Items.IRON_SWORD) && viggo.p.getUuid().equals(e.owner()));
            viggo.stop();
            viggo.p.setHealth(20.0F);
            viggo.lodger().still = 0;
            viggo.moveTo(e.getPos().add(0.0, 0.0, 0.5), 180.0F, 0.0F);
        });
        until("whoever goes to meet it is struck with it", 20, () -> viggo.p.getHealth() < 20.0F);
        after(1, () -> {
            check("and it is gone", viggo.lodger().echo == null && Echoes.follows(viggo.lodger()));
            viggo.go("a few steps on", 60, () -> viggo.p.getPos().add(0.0, 0.0, 4.0));
        });
        until("till it comes again", Trace.DELAY + 60, () -> viggo.lodger().echo != null);
        after(1, () -> {
            viggo.p.setHealth(20.0F);
            at = now();
        });
        until("whoever stands lets it in", Trace.DELAY + 60, () -> viggo.lodger().echo == null);
        after(1, () -> check("and is all there again", viggo.p.getHealth() == 20.0F && deed(viggo, "echo_returned")));

        // ------------------------------------------------------------------------------------------------ rooms of the night before
        after(2, () -> {
            Trace.Visit v = new Trace.Visit("corridor", RoomPlans.decorFor(3, new java.util.Random(5L), null).id, 3, false, 5L);
            enter("corridor", 81, c -> c.past = v);
        });
        inside("in a room of the night before", () -> {
            check("there was a night, though nobody remembers it", room.past != null && room.past.length() > 4);
            check("what was looked into then stands open", room.past.opened.isEmpty() || room.stashes.values().stream().anyMatch(s -> s.opened));
            int n = room.past.length();
            boolean floor = true;
            for (int i = 0; i < n; i++) {
                floor &= room.past.at(i).y > 0.99 && room.past.at(i).y < 1.1;
            }
            check("they went to the door out, over the carpet and not through the air", floor && room.past.at(n - 1).z > room.plan.sz - 2.6);
        });
        until("somebody goes through it, as they did then", 120, () -> all(EchoEntity.class).stream().anyMatch(e -> e.style() == EchoEntity.PAST));
        // ---- the last floor may be made of what does not hold by itself: the home of whoever sleeps on a beach
        after(1, () -> {
            spot = BlockPos.stream(room.at.add(1, 2, 2), room.at.add(room.plan.sx - 2, room.plan.sy - 2, room.plan.sz - 3)).filter(p -> state(p).isAir() && state(p.down()).isAir()).findFirst().orElseThrow().toImmutable();
            hotel().setBlockState(spot, Blocks.SAND.getDefaultState());
        });
        after(12, () -> {
            check("sand stays where it is in the house", state(spot).isOf(Blocks.SAND));
            hotel().setBlockState(spot, Blocks.AIR.getDefaultState());
        });

        // ------------------------------------------------------------------------------------------------ what one cannot explain
        after(2, () -> enter("packed_gallery", 71));
        inside("in a gallery", () -> {
            at(room.plan.in.x() + 0.5, 1.0, room.plan.sz - 4.0, 0.0F);
            at = (int)room.lamps.stream().filter(p -> HotelWays3.burns(room, p)).count();
            was = viggo.lodger().tremble;
            Scares.now(room, 9);
        });
        until("the lamps go out behind one, one after another", 200, () -> room.lamps.stream().filter(p -> HotelWays3.burns(room, p)).count() < at - 1);
        until("and come on again", 260, () -> room.lamps.stream().filter(p -> HotelWays3.burns(room, p)).count() == at);
        after(2, () -> enter("many_doors", 1));
        inside("by a door that is never opened", () -> {
            RoomDoor d = room.doors.stream().filter(x -> x.role == RoomDoor.Role.SHUT && x.hangs()).findFirst().orElseThrow();
            viggo.moveTo(Vec3d.ofBottomCenter(d.pos.offset(d.facing.getOpposite(), 2)).add(0.0, 0.0, -3.0), 0.0F, 0.0F);
            was = viggo.lodger().tremble;
            Scares.now(room, 10);
        });
        until("somebody calls from behind it", 60, () -> viggo.lodger().tremble > was + 2.0F);
        after(2, () -> enter("corridor", 1));
        inside("in a corridor", () -> {
            viggo.go("on", 400, () -> Vec3d.ofBottomCenter(room.exit.pos.north()));
            Scares.now(room, 11);
            was = viggo.lodger().tremble;
        });
        after(24, () -> viggo.stop());
        until("steps behind one stop one step later", 60, () -> viggo.lodger().tremble > was + 5.0F);

        // ------------------------------------------------------------------------------------------------ what others have left
        after(2, () -> {
            int k = Luggage.FORGOTTEN;
            Luggage.FORGOTTEN = 100;
            for (RoomPlan p : RoomPlans.all().stream().sorted(java.util.Comparator.comparing(q -> q.id.getPath())).toList()) {
                if (p.spot("trolley") != null && p.kind.equals("plain")) {
                    enter(p.id.getPath(), 71);
                    break;
                }
            }
            Luggage.FORGOTTEN = k;
        });
        inside("in a room where somebody has left their cart", () -> {
            // (the next room is laid already, and somebody may have left theirs there as well)
            List<LuggageCartEntity> c = hotel().getEntitiesByClass(LuggageCartEntity.class, room.space(), Entity::isAlive);
            check("it stands there", c.size() == 1);
            c.get(0).interact(viggo.p, Hand.MAIN_HAND);
            check("folded up it goes into a pocket", viggo.count(HotelItems.LUGGAGE_CART) == 1 && hotel().getEntitiesByClass(LuggageCartEntity.class, room.space(), Entity::isAlive).isEmpty());
            check("and is its finder's for good", !HotelTest1.find(viggo, HotelItems.LUGGAGE_CART).isEmpty());
        });
        after(2, () -> {
            RoomPlan with = RoomPlans.all().stream().sorted(java.util.Comparator.comparing(q -> q.id.getPath())).filter(p -> p.from > 60 && java.util.Arrays.stream(p.palette).anyMatch(q -> q.contains("hotel_note"))).findFirst().orElse(null);
            check("there are rooms with a letter in them", with != null);
            enter(with == null ? "late_bedroom" : with.id.getPath(), FloorPlan.first(with == null ? 61 : with.from));
        });
        inside("in a room where somebody has written something", () -> {
            for (BlockPos p : BlockPos.iterate(room.at, room.at.add(room.plan.sx - 1, room.plan.sy - 1, room.plan.sz - 1))) {
                if (state(p).getBlock() instanceof Late.Note) {
                    spot = p.toImmutable();
                }
            }
            viggo.heard.remove("hotel_note");
            viggo.use(spot);
            check("it can be read", viggo.word("hotel_note") != null);
            was = viggo.word("hotel_note").readVarInt();
            viggo.use(spot);
            check("and says the same when it is read again", viggo.word("hotel_note").readVarInt() == was);
        });

        // ------------------------------------------------------------------------------------------------ dressed as one of them
        after(2, () -> {
            enter("lights_out", 61);
            for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                viggo.p.equipStack(s, new ItemStack(s == EquipmentSlot.HEAD ? HotelItems.LIVERY_CAP : s == EquipmentSlot.CHEST ? HotelItems.LIVERY_COAT : s == EquipmentSlot.LEGS ? HotelItems.LIVERY_TROUSERS : HotelItems.LIVERY_SHOES));
            }
        });
        inside("in the coat of the house from head to foot", () -> {
            check("is one of the house", Livery.whole(viggo.p));
            MatronEntity she = ((Night.LightsOut)room.kind).matron();
            viggo.moveTo(she.getPos().add(1.4, 0.0, 0.0), 0.0F, 0.0F);
        });
        after(50, () -> {
            MatronEntity she = ((Night.LightsOut)room.kind).matron();
            check("the Matron has nothing to say to one of her own", she.state() == MatronEntity.WALKS);
            BellhopEntity b = room.spawn(HotelEntities.BELLHOP, viggo.p.getPos().add(2.0, 0.0, 0.0), 0.0F);
            b.come(viggo.lodger(), false);
        });
        until("and the Bellhop bows", 200, () -> deed(viggo, "one_of_us"));
        after(2, () -> {
            for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                viggo.p.equipStack(s, ItemStack.EMPTY);
            }
            Scares.CHANCE = chance;
        });
        checkOut(() -> viggo);

        waking();
        after(1, () -> {
            viggo.leaveGame();
            wilma.leaveGame();
        });
    }

    // ------------------------------------------------------------------------------------------------ in the waking world

    private static void clean() {
        for (int cx = O.getX() - 24 >> 4; cx <= O.getX() + 24 >> 4; cx++) {
            for (int cz = O.getZ() - 24 >> 4; cz <= O.getZ() + 24 >> 4; cz++) {
                ow.getChunk(cx, cz);
            }
        }
        for (BlockPos p : BlockPos.iterate(O.add(-18, -1, -10), O.add(18, 6, 10))) {
            ow.setBlockState(p, p.getY() < O.getY() ? Blocks.STONE.getDefaultState() : Blocks.AIR.getDefaultState(), 2 | 16 | 32);
        }
        for (Entity e : ow.getEntitiesByClass(Entity.class, new Box(O).expand(26.0, 30.0, 18.0), e -> !(e instanceof net.minecraft.entity.player.PlayerEntity))) {
            e.discard();
        }
        for (HotelBot b : new HotelBot[]{viggo, wilma}) {
            b.p.stopRiding();
            b.p.setSneaking(false);
            b.p.setSprinting(false);
            b.p.getInventory().clear();
            b.p.clearStatusEffects();
            b.p.setHealth(20.0F);
            b.p.fallDistance = 0.0F;
        }
        viggo.moveTo(Vec3d.ofBottomCenter(O), 0.0F, 0.0F);
        wilma.moveTo(Vec3d.ofBottomCenter(O.add(0, 0, 6)), 180.0F, 0.0F);
        DevSelfTest.night();
    }

    private static MobEntity stand(EntityType<? extends MobEntity> type, Vec3d at) {
        MobEntity e = type.create(ow);
        e.setAiDisabled(true);
        e.setPersistent();
        e.refreshPositionAndAngles(at.x, at.y, at.z, 180.0F, 0.0F);
        ow.spawnEntity(e);
        return e;
    }

    private static List<ZombieEntity> zombies() {
        return ow.getEntitiesByClass(ZombieEntity.class, new Box(O).expand(26.0, 10.0, 18.0), Entity::isAlive);
    }

    private static List<LuggageCartEntity> carts() {
        return ow.getEntitiesByClass(LuggageCartEntity.class, new Box(O).expand(26.0, 10.0, 18.0), Entity::isAlive);
    }

    private static void waking() {
        // ---- the key to another's number
        after(2, () -> {
            wilma = guest("Wilma", false);
            clean();
            mob = stand(EntityType.ZOMBIE, viggo.p.getPos().add(0.0, 0.0, 2.0));
            mob.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
            mob.setHealth(11.0F);
            key = Lodging.key(new java.util.Random(3L));
            check("there is a number on it", Integer.parseInt(Things.StrangeKey.number(key)) >= 1 && Integer.parseInt(Things.StrangeKey.number(key)) <= 13);
            hold(viggo, key);
            here = mob.getPos();
            key.getItem().postHit(key, mob, viggo.p);
            at = now();
        });
        after(2, () -> {
            check("whoever is struck with it is gone, and a door shuts behind them", zombies().isEmpty() && ow.getEntitiesByClass(ServiceDoorEntity.class, new Box(O).expand(12.0), e -> true).size() == 1);
            check("the key has to rest, and is a little worn", viggo.p.getItemCooldownManager().isCoolingDown(HotelItems.STRANGE_KEY) && viggo.p.getMainHandStack().getDamage() == 1 && deed(viggo, "checked_in"));
        });
        until("they are let out again", Lodging.STAYS + 80, () -> !zombies().isEmpty());
        after(2, () -> {
            ZombieEntity z = zombies().get(0);
            check("after thirteen seconds (" + (now() - at) + ")", now() - at >= Lodging.STAYS && now() - at < Lodging.STAYS + 30);
            check("where they were, as they were, and none too well", zombies().size() == 1 && z.getPos().distanceTo(here) < 0.6 && z.getHealth() == 11.0F && z.getEquippedStack(EquipmentSlot.HEAD).isOf(Items.IRON_HELMET) && z.hasStatusEffect(StatusEffects.WEAKNESS));
            z.discard();
            // a great one is not to be kept for long
            mob = stand(EntityType.WARDEN, viggo.p.getPos().add(0.0, 0.0, 3.0));
            check("a great one is taken in as well", Lodging.lodge(mob, "7"));
            at = now();
        });
        after(5, () -> check("and is not to be seen", mob.isInvisible() && mob.isInvulnerable() && mob.isAlive()));
        until("but not for longer than three seconds", Lodging.GREAT + 30, () -> !mob.isInvisible());
        after(1, () -> {
            check("three, and no less", now() - at >= Lodging.GREAT && !mob.isInvulnerable() && !mob.getCommandTags().contains("dreamrift.lodged"));
            mob.discard();
            // a player
            wilma.p.setHealth(17.0F);
            here = wilma.p.getPos();
            check("a player is checked in", Lodging.lodge(wilma.p, "4"));
            at = now();
        });
        until("into a corridor of the house", 40, () -> Hotel.is(wilma.p.getWorld()) && Lodging.stays(wilma.p));
        after(10, () -> {
            BlockPos right = null, wrong = null;
            int doors = 0;
            for (BlockPos p : BlockPos.iterate(wilma.p.getBlockPos().add(-6, -1, -3), wilma.p.getBlockPos().add(6, 1, 28))) {
                if (state(p).getBlock() instanceof com.windykindy49.dreamrift.hotel.block.HotelDoorBlock && hotel().getBlockEntity(p) instanceof com.windykindy49.dreamrift.hotel.block.HotelDoorBlock.Entity e) {
                    doors++;
                    if (e.number.equals("4")) {
                        right = p.toImmutable();
                    } else {
                        wrong = p.toImmutable();
                    }
                }
            }
            check("of thirteen doors (" + doors + ")", doors == 13 && right != null && wrong != null);
            wilma.use(wrong);
            check("a wrong one only rattles", Lodging.stays(wilma.p));
            spot = right;
        });
        after(4, () -> wilma.use(spot));
        until("the one with the number on the key leads out", 20, () -> wilma.p.getWorld() == ow);
        after(1, () -> {
            check("to where one was, sooner than anybody had meant, and well", now() - at < Lodging.STAYS - 100 && wilma.p.getPos().distanceTo(here) < 0.6 && !wilma.p.hasStatusEffect(StatusEffects.WEAKNESS) && deed(wilma, "found_the_door"));
            Lodging.lodge(wilma.p, "9");
            at = now();
        });
        after(12, () -> {
            // (into the same corridor, which was still being taken down behind the first)
            int doors = 0;
            for (BlockPos p : BlockPos.iterate(wilma.p.getBlockPos().add(-6, -1, -3), wilma.p.getBlockPos().add(6, 1, 28))) {
                doors += state(p).getBlock() instanceof com.windykindy49.dreamrift.hotel.block.HotelDoorBlock && state(p).get(net.minecraft.block.DoorBlock.HALF) == net.minecraft.block.enums.DoubleBlockHalf.LOWER ? 1 : 0;
            }
            check("the next one stands whole (" + doors + "), and there is a floor under them", doors == 13 && !state(wilma.p.getBlockPos().down()).isAir() && Hotel.is(wilma.p.getWorld()));
            float well = wilma.p.getHealth();
            wilma.p.damage(wilma.p.getDamageSources().wither(), 6.0F);
            wilma.p.damage(wilma.p.getDamageSources().onFire(), 6.0F);
            check("nobody comes to harm there", wilma.p.getHealth() == well);
            wilma.p.dropItem(new ItemStack(Items.EMERALD, 3), false);
        });
        until("whoever does not find it is let out in the end", Lodging.STAYS + 60, () -> now() - at > 20 && wilma.p.getWorld() == ow);
        after(1, () -> {
            check("after thirteen seconds, and weak", now() - at >= Lodging.STAYS && wilma.p.hasStatusEffect(StatusEffects.WEAKNESS));
            check("what they let fall there has come out with them", wilma.p.getInventory().count(Items.EMERALD) + ow.getEntitiesByClass(ItemEntity.class, wilma.p.getBoundingBox().expand(3.0), e -> e.getStack().isOf(Items.EMERALD))
                .stream().mapToInt(e -> e.getStack().getCount()).sum() == 3);
            check("nobody can be checked in out of the house itself, nor one of its own", !Lodging.lodge(ow.getEntitiesByClass(PorterEntity.class, new Box(O), e -> true).stream().findFirst().map(e -> (net.minecraft.entity.LivingEntity)e).orElse(EntityType.ARMOR_STAND.create(ow)), "1"));
        });

        // ---- whoever gets out of there by another way, and whoever is led by somebody
        after(2, () -> {
            here = wilma.p.getPos().add(6.0, 0.0, 0.0);
            Lodging.lodge(wilma.p, "2");
        });
        until("in once more", 40, () -> Hotel.is(wilma.p.getWorld()));
        after(3, () -> {
            com.windykindy49.dreamrift.core.SleepManager.move(wilma.p, ow, here.x, here.y, here.z, 0.0F, 0.0F);
            mob = com.windykindy49.dreamrift.registry.ModEntities.RAG_GUARDIAN.create(ow);
            mob.refreshPositionAndAngles(here.x + 3.0, here.y, here.z, 0.0F, 0.0F);
            ow.spawnEntity(mob);
            check("one of the mod's own is taken in too", Lodging.lodge(mob, "5"));
        });
        after(3, () -> {
            check("whoever has been fetched out of there is not looked for any more", !Lodging.stays(wilma.p));
            check("one of the mod's own is only out of sight: nobody else would know it again", !mob.isRemoved() && mob.isInvisible());
        });
        after(Lodging.STAYS + 20, () -> {
            check("and is there again as it was", !mob.isRemoved() && !mob.isInvisible() && !mob.isInvulnerable());
            check("nobody is fetched back after the time is up", wilma.p.getWorld() == ow && wilma.p.getPos().distanceTo(here) < 1.5);
            mob.discard();
        });

        // ---- the watch
        after(2, () -> {
            clean();
            viggo.p.getInventory().setStack(3, new ItemStack(HotelItems.WATCH));
            hold(viggo, new ItemStack(Items.IRON_SWORD));
            mob = stand(EntityType.ZOMBIE, viggo.p.getPos().add(0.0, 0.0, 2.0));
            here = viggo.p.getPos();
        });
        until("whoever carries it has their last five seconds kept", PutBack.BACK + 60, () -> PutBack.kept(viggo.p.getUuid()) >= PutBack.BACK);
        after(1, () -> {
            net.fabricmc.fabric.api.event.player.AttackEntityCallback.EVENT.invoker().interact(viggo.p, ow, Hand.MAIN_HAND, mob, null);
            mob.damage(viggo.p.getDamageSources().playerAttack(viggo.p), 5.0F);
            was = mob.getHealth();
        });
        after(20, () -> {
            viggo.moveTo(here.add(8.0, 0.0, -5.0), 0.0F, 0.0F);
            viggo.p.setHealth(4.0F);
            ItemStack w = viggo.p.getInventory().getStack(3);
            hold(viggo, w);
            viggo.p.getInventory().setStack(3, ItemStack.EMPTY);
            var out = w.getItem().use(ow, viggo.p, Hand.MAIN_HAND);
            check("put back, it puts one back to where one was, with the health one had", out.getResult().isAccepted() && viggo.p.getPos().distanceTo(here) < 0.3 && viggo.p.getHealth() == 20.0F && deed(viggo, "watch_used"));
            check("it has to be wound for a while", Things.PocketWatch.rests(viggo.p.getMainHandStack(), ow) == PutBack.RESTS && !w.getItem().use(ow, viggo.p, Hand.MAIN_HAND).getResult().isAccepted());
        });
        until("where one stood somebody strikes as one struck then", PutBack.BACK + 10, () -> mob.getHealth() < was);
        after(1, () -> {
            check("three quarters as hard (" + (was - mob.getHealth()) + ")", was - mob.getHealth() > 1.0F && was - mob.getHealth() <= Echoes.weight(new ItemStack(Items.IRON_SWORD)) * PutBack.ECHOES + 0.1F);
            mob.discard();
        });

        // ---- a cord, a wire round a corner, a lamp; a heap of plaster; cloth
        after(2, () -> {
            clean();
            for (int i = 0; i < 7; i++) {
                for (int y = 0; y < 5; y++) {
                    ow.setBlockState(O.add(-1, y, i), Blocks.STONE.getDefaultState());
                    ow.setBlockState(O.add(i, y, 6), Blocks.STONE.getDefaultState());
                }
            }
            ow.setBlockState(O.add(0, 1, 1), HotelBlocks.CORD.getDefaultState().with(Late.Cord.FACING, Direction.EAST));
            ow.setBlockState(O.add(4, 2, 5), HotelBlocks.DOOR_LAMP.getDefaultState().with(Late.Cord.FACING, Direction.NORTH));
            List<BlockPos> along = new java.util.ArrayList<>(List.of(O.add(0, 2, 1)));
            for (int z = 1; z < 6; z++) {
                along.add(O.add(0, 3, z));
            }
            for (int x = 1; x < 5; x++) {
                along.add(O.add(x, 3, 5));
            }
            for (BlockPos p : along) {
                ow.setBlockState(p, net.minecraft.block.Block.postProcessState(HotelBlocks.WIRE.getDefaultState().with(Late.Wire.FACING, p.getX() == O.getX() ? Direction.EAST : Direction.NORTH), ow, p));
            }
            Late.Wire.Reach edge = Late.Wire.Reach.EDGE, further = Late.Wire.Reach.FURTHER;
            BlockState foot = ow.getBlockState(along.get(0)), turn = ow.getBlockState(along.get(1)), corner = ow.getBlockState(along.get(5)), past = ow.getBlockState(along.get(6)), end = ow.getBlockState(along.get(9));
            check("the wire goes up from the cord and turns", foot.get(Late.Wire.UP) && foot.get(Late.Wire.DOWN) == edge && turn.get(Late.Wire.DOWN) == edge && turn.get(Late.Wire.LEFT) == edge);
            check("round the corner", corner.get(Late.Wire.RIGHT) == edge && corner.get(Late.Wire.LEFT) == further && past.get(Late.Wire.RIGHT) == edge && past.get(Late.Wire.LEFT) == edge);
            check("and down to the lamp", end.get(Late.Wire.DOWN) == further && end.get(Late.Wire.LEFT) == Late.Wire.Reach.NONE);
            check("which does not burn", !ow.getBlockState(O.add(4, 2, 5)).get(net.minecraft.state.property.Properties.LIT));
            viggo.moveTo(Vec3d.ofBottomCenter(O.add(2, 0, 1)), 90.0F, 0.0F);
            viggo.use(O.add(0, 1, 1));
            check("pulled, the cord lights it at the other end", ow.getBlockState(O.add(4, 2, 5)).get(net.minecraft.state.property.Properties.LIT));
            // a heap
            hold(viggo, new ItemStack(HotelBlocks.RUBBLE, 2));
            for (int i = 0; i < 2; i++) {
                viggo.p.getMainHandStack().useOnBlock(new ItemUsageContext(viggo.p, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(O.add(5, i - 1, 1)).add(0.0, 0.5, 0.0), Direction.UP, O.add(5, i - 1, 1), false)));
            }
            check("plaster on plaster is a heap", ow.getBlockState(O.add(5, 0, 1)).isOf(HotelBlocks.RUBBLE) && ow.getBlockState(O.add(5, 0, 1)).get(Late.Rubble.HEAP) && ow.getBlockState(O.add(5, 1, 1)).isAir() && viggo.p.getMainHandStack().isEmpty());
            ow.setBlockState(O.add(5, 0, 3), HotelBlocks.QUILTED.getDefaultState());
            hold(viggo, new ItemStack(Items.BLUE_DYE));
            viggo.use(O.add(5, 0, 3));
            check("cloth takes a dye", ow.getBlockState(O.add(5, 0, 3)).get(Late.Quilted.COLOR) == net.minecraft.util.DyeColor.BLUE);
        });
        after(40, () -> check("the lamp still burns", ow.getBlockState(O.add(4, 2, 5)).get(net.minecraft.state.property.Properties.LIT)));
        after(50, () -> check("and goes out after three seconds", !ow.getBlockState(O.add(4, 2, 5)).get(net.minecraft.state.property.Properties.LIT)));

        // ---- the cart
        after(2, () -> {
            clean();
            hold(viggo, new ItemStack(HotelItems.LUGGAGE_CART));
            viggo.moveTo(Vec3d.ofBottomCenter(O.add(-8, 0, 0)), -90.0F, 0.0F);
            BlockPos under = O.add(-6, -1, 0);
            viggo.p.getMainHandStack().useOnBlock(new ItemUsageContext(viggo.p, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(under).add(0.0, 0.5, 0.0), Direction.UP, under, false)));
            check("a cart is set down", carts().size() == 1 && viggo.p.getMainHandStack().isEmpty());
            cart = carts().get(0);
            check("it holds as much as two chests (" + cart.size() + ")", cart.size() == 54);
            cart.setStack(0, new ItemStack(Items.DIAMOND, 5));
            cart.setStack(53, new ItemStack(Items.BREAD, 7));
            NbtCompound n = new NbtCompound();
            cart.writeNbt(n);
            LuggageCartEntity copy = HotelEntities.LUGGAGE_CART.create(ow);
            copy.readNbt(n);
            check("what is on it is written down", copy.getStack(0).getCount() == 5 && copy.getStack(53).isOf(Items.BREAD));
            cart.interact(viggo.p, Hand.MAIN_HAND);
            check("it is opened like a chest", viggo.p.currentScreenHandler instanceof net.minecraft.screen.GenericContainerScreenHandler h && h.getRows() == 6);
            viggo.p.closeHandledScreen();
        });
        after(25, () -> {
            check("one sees from without that there is something on it", cart.load() > 0);
            viggo.p.setSneaking(true);
            cart.interact(viggo.p, Hand.MAIN_HAND);
            viggo.p.setSneaking(false);
        });
        after(12, () -> {
            here = cart.getPos();
            viggo.go("along", 100, () -> viggo.p.getPos().add(5.0, 0.0, 0.0));
        });
        HotelTests.done(() -> viggo, "taken by the handle and pushed along", 100);
        after(8, () -> {
            check("it goes before one (" + cart.getPos().subtract(here) + ")", cart.getX() - here.x > 3.0 && cart.squaredDistanceTo(viggo.p) < 9.0);
            viggo.p.setSneaking(true);
            cart.interact(viggo.p, Hand.MAIN_HAND);
            viggo.p.setSneaking(false);
            cart.refreshPositionAndAngles(O.getX() - 5.0, Y, O.getZ() + 0.5, -90.0F, 0.0F);
            mob = stand(EntityType.ZOMBIE, new Vec3d(O.getX() + 1.0, Y, O.getZ() + 0.5));
            ow.setBlockState(O.add(9, 0, 0), Blocks.STONE.getDefaultState());
            ow.setBlockState(O.add(9, 1, 0), Blocks.STONE.getDefaultState());
            mob.setAiDisabled(false);
            was = mob.getHealth();
            viggo.moveTo(cart.getPos().add(-1.2, 0.0, 0.0), -90.0F, 0.0F);
            viggo.p.setSprinting(true);
            cart.pushAwayFrom(viggo.p);
            check("run into it, and off it goes", cart.rolling());
        });
        until("whoever stands in its way gets a ride", 60, () -> cart.hasPassenger(mob));
        until("as far as the next wall", 160, () -> !cart.rolling());
        after(1, () -> {
            check("and is thrown off there", !cart.hasPassengers() && mob.getHealth() < was && mob.hasStatusEffect(StatusEffects.SLOWNESS));
            mob.discard();
            for (int i = 0; i < 12 && !cart.isRemoved(); i++) {
                cart.damage(viggo.p.getDamageSources().playerAttack(viggo.p), 4.0F);
            }
        });
        after(2, () -> {
            // (as after the world has been shut in the middle of a ride)
            LuggageCartEntity still = HotelEntities.LUGGAGE_CART.create(ow);
            still.refreshPositionAndAngles(O.getX() - 8.5, Y, O.getZ() + 3.5, 0.0F, 0.0F);
            ow.spawnEntity(still);
            mob = stand(EntityType.ZOMBIE, still.getPos());
            check("somebody sits on a cart that goes nowhere", mob.startRiding(still, true));
            carted = still;
        });
        until("they get off it", 40, () -> !carted.hasPassengers());
        after(1, () -> {
            mob.discard();
            carted.discard();
            List<ItemEntity> l = ow.getEntitiesByClass(ItemEntity.class, new Box(O).expand(20.0), e -> true);
            check("beaten to pieces it leaves itself and all that was on it", cart.isRemoved() && l.stream().anyMatch(e -> e.getStack().isOf(HotelItems.LUGGAGE_CART)) && l.stream().mapToInt(e -> e.getStack().isOf(Items.DIAMOND) ? e.getStack().getCount() : 0).sum() == 5
                && l.stream().anyMatch(e -> e.getStack().isOf(Items.BREAD)));
        });

        // ---- the staff's own door
        after(2, () -> {
            clean();
            record(viggo).setCard(GuestCards.BLACK);
            HotelTests.home(viggo);
            check("awake no door comes for anybody", !com.windykindy49.dreamrift.hotel.waking.ServiceDoor.call(viggo.p));
            DevSelfTest.night();
            viggo.p.trySleep(HotelTests.head(viggo));
        });
        until("Viggo dreams a dream of his own", 300, () -> com.windykindy49.dreamrift.core.SleepManager.isDreaming(viggo.p) && !Hotel.is(viggo.p.getWorld()));
        after(20, () -> {
            check("a black card calls a door into any dream", com.windykindy49.dreamrift.hotel.waking.ServiceDoor.call(viggo.p));
            List<ServiceDoorEntity> l = viggo.p.getServerWorld().getEntitiesByClass(ServiceDoorEntity.class, viggo.p.getBoundingBox().expand(8.0), e -> true);
            check("it stands before one", l.size() == 1);
            l.get(0).interact(viggo.p, Hand.MAIN_HAND);
        });
        until("touched, it opens when there is something behind it", 300, () -> viggo.p.getServerWorld().getEntitiesByClass(ServiceDoorEntity.class, viggo.p.getBoundingBox().expand(8.0), ServiceDoorEntity::isOpen).size() == 1);
        after(2, () -> {
            ServiceDoorEntity e = viggo.p.getServerWorld().getEntitiesByClass(ServiceDoorEntity.class, viggo.p.getBoundingBox().expand(8.0), x -> true).get(0);
            viggo.moveTo(e.getPos(), viggo.p.getYaw(), 0.0F);
        });
        until("and behind it is the hotel", 200, () -> Hotel.is(viggo.p.getWorld()) && viggo.room() != null && viggo.lodger().crossing == null);
        after(2, () -> check("there is a deed for it", deed(viggo, "service_door")));
        checkOut(() -> viggo);
        after(1, () -> record(viggo).setCard(0));
    }
}
