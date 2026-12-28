package com.windykindy49.dreamrift.hotel;

import static com.windykindy49.dreamrift.hotel.DevHotelShots.Y;
import static com.windykindy49.dreamrift.hotel.DevHotelShots.add;
import static com.windykindy49.dreamrift.hotel.DevHotelShots.eye;
import static com.windykindy49.dreamrift.hotel.DevHotelShots.look;
import static com.windykindy49.dreamrift.hotel.DevHotelShots.room;
import static com.windykindy49.dreamrift.hotel.DevHotelShots.seen;
import static com.windykindy49.dreamrift.hotel.DevHotelShots.stand;
import static com.windykindy49.dreamrift.hotel.DevHotelShots.viewer;
import static com.windykindy49.dreamrift.hotel.DevHotelShots.when;

import com.windykindy49.dreamrift.core.Fear;
import com.windykindy49.dreamrift.hotel.block.Late;
import com.windykindy49.dreamrift.hotel.entity.EchoEntity;
import com.windykindy49.dreamrift.hotel.entity.LuggageCartEntity;
import com.windykindy49.dreamrift.hotel.entity.ManagerEntity;
import com.windykindy49.dreamrift.hotel.entity.MatronEntity;
import com.windykindy49.dreamrift.hotel.entity.ServiceDoorEntity;
import com.windykindy49.dreamrift.hotel.room.Ballroom;
import com.windykindy49.dreamrift.hotel.room.Echoes;
import com.windykindy49.dreamrift.hotel.room.Fight;
import com.windykindy49.dreamrift.hotel.room.Luggage;
import com.windykindy49.dreamrift.hotel.room.Night;
import com.windykindy49.dreamrift.hotel.room.Yesterday;
import com.windykindy49.dreamrift.hotel.room.Yours;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

/** The showroom above the sixtieth number: what happens in its rooms (yu_), the hall and whoever stands in it (yh_), him by himself (n_m_), what of it comes home (zu_), the pages about it (bu_). Never shipped. */
final class DevHotelUpper {
    private static int n;

    private DevHotelUpper() {
    }

    private static void ghost() {
        viewer.stopRiding();
        viewer.closeHandledScreen();
        viewer.changeGameMode(GameMode.SPECTATOR);
        DevHotelShots.back = false;
    }

    private static void guest() {
        viewer.stopRiding();
        viewer.closeHandledScreen();
        viewer.changeGameMode(GameMode.ADVENTURE);
        viewer.setHealth(20.0F);
        viewer.clearStatusEffects();
        DevHotelShots.back = false;
    }

    private static Vec3d in(double x, double y, double z) {
        return Vec3d.of(room.at).add(room.flip ? room.plan.sx - x : x, y, z);
    }

    private static void put(String plan, int from) {
        room = HotelTests.put(eye, plan, from, c -> {
        });
    }

    private static <T extends Entity> T find(EntityType<T> type) {
        return room.world().getEntitiesByType(type, e -> e.isAlive() && room.space().expand(2.0).contains(e.getPos())).stream().findFirst().orElse(null);
    }

    // ------------------------------------------------------------------------------------------------ him by himself

    static void people() {
        Object[][] acts = {{"clock", 0, 0}, {"bows", 1, 12}, {"stands", 2, 4}, {"steps", 3, 0}, {"raises", 4, 0}, {"stamps", 5, 0}, {"bills", 6, 0}, {"rings", 7, 0}, {"winds", 8, 4}, {"open", 9, 10}, {"rises", 10, 0}, {"counts", 11, 5}, {"falls", 12, 0}, {"stops", 13, 60}};
        for (Object[] a : acts) {
            DevHotelShots.one("n_m_" + a[0], HotelEntities.MANAGER, "ACT=" + a[1] + ";FROM=" + a[2] + ";TURN=1;COUNT=" + ((int)a[1] == 11 ? 9 : -1), 28.0, 5.0, 0.92);
        }
        DevHotelShots.one("n_m_back", HotelEntities.MANAGER, "ACT=2;FROM=4;TURN=1", 205.0, 8.0, 0.92);
        DevHotelShots.one("n_m_side", HotelEntities.MANAGER, "ACT=2;FROM=4;TURN=1;STAGE=2", 100.0, 5.0, 0.92);
        DevHotelShots.one("n_m_glass", HotelEntities.MANAGER, "ACT=2;FROM=4;TURN=1;GLASS=true", 20.0, 5.0, 0.92);
        DevHotelShots.one("n_m_face", HotelEntities.MANAGER, "ACT=9;FROM=14;TURN=1", 8.0, 14.0, 0.55);
    }

    // ------------------------------------------------------------------------------------------------ what happens there

    static void happens() {
        for (int landing : new int[]{70, 80, 90}) {
            view("o_" + landing, landing, 8.5, 2.7, 5.2, 8.5, 1.9, 20.0);
            view("o_" + landing + "_desk", landing, 7.2, 2.7, 18.6, 14.5, 1.8, 11.5);
            view("o_" + landing + "_lift", landing, 10.6, 2.7, 17.2, 1.5, 1.7, 13.0);
        }
        // ---- lamps
        when("yu_one_lamp", 8, false, () -> {
            guest();
            put("one_lamp", 61);
            stand(in(8.5, 10.0, 5.5), 0.0F, 4.0F);
        }, () -> room.age > 40);
        when("yu_one_lamp_next", 26, false, () -> {
            ghost();
            room.kind.used(eye.lodger(), room.spots("lamp").get(1).pos(), null, null, Hand.MAIN_HAND);
            look(room.world(), in(8.0, 15.5, 3.0), in(11.0, 9.0, 13.0));
        }, () -> true);
        when("yu_one_lamp_above", 8, false, () -> look(room.world(), in(3.0, 17.0, 33.0), in(10.0, 9.0, 12.0)), () -> true);
        when("yu_lights_out", 4, false, () -> {
            guest();
            put("lights_out", 61);
            eye.lodger().hidden = true;
            stand(in(5.5, 1.0, 2.0), 0.0F, 4.0F);
        }, () -> room.age > 60);
        when("yu_lights_out_she", 4, false, () -> {
            ghost();
            MatronEntity m = ((Night.LightsOut)room.kind).matron();
            Vec3d f = Vec3d.fromPolar(0.0F, m.getYaw());
            look(room.world(), m.getPos().add(f.multiply(2.5)).add(f.z * 0.6, 1.8, -f.x * 0.6), m.getPos().add(0.0, 1.7, 0.0));
            m.setAiDisabled(true);
        }, () -> true);
        when("yu_maze", 8, false, () -> {
            guest();
            put("lamp_maze", 61);
            stand(in(22.5, 1.0, 18.5), room.flip ? -90.0F : 90.0F, 4.0F);
        }, () -> room.age > 60);
        when("yu_maze_on", 8, false, () -> {
            stand(in(14.5, 1.0, 18.5), room.flip ? -90.0F : 90.0F, 4.0F);
            n = room.age;
        }, () -> room.age > n + 40);

        // ---- luggage
        when("yu_cases", 8, false, () -> {
            guest();
            put("cases", 71);
            stand(in(9.0, 1.0, 3.0), 0.0F, -2.0F);
        }, () -> room.age > 40);
        when("yu_cases_label", 8, false, () -> stand(in(17.4, 1.0, 7.4), 0.0F, 4.0F), () -> true);
        when("yu_cases_coats", 8, false, () -> stand(in(17.5, 1.0, 10.9), 0.0F, 0.0F), () -> true);
        when("yu_cases_behind", 14, false, () -> stand(room.spots("inside").get(2).floor().add(0.0, 0.0, 0.9), 0.0F, 2.0F), () -> true);
        when("yu_cases_out", 8, false, () -> stand(room.spots("inside").get(2).floor().add(0.0, 0.0, 6.0), 180.0F, 2.0F), () -> true);
        when("yu_nested_1", 8, false, () -> {
            guest();
            put("nested", 71);
            stand(in(4.5, 1.0, 2.0), 0.0F, 12.0F);
        }, () -> room.age > 40);
        when("yu_nested_door", 8, false, () -> stand(in(4.5, 1.0, 6.2), 0.0F, 40.0F), () -> true);
        when("yu_nested_2", 10, false, () -> {
            ghost();
            look(room.world(), in(3.4, 5.5, 11.2), in(10.0, 1.6, 20.0));
        }, () -> true);
        when("yu_nested_2_in", 10, false, () -> {
            guest();
            stand(in(6.5, 1.0, 11.6), 0.0F, 6.0F);
        }, () -> true);
        when("yu_nested_3", 12, false, () -> {
            stand(in(9.5, 1.0, 30.5), 0.0F, -8.0F);
        }, () -> true);
        when("yu_nested_3_above", 10, false, () -> {
            ghost();
            look(room.world(), in(3.0, 13.5, 29.5), in(18.0, 2.0, 48.0));
        }, () -> true);
        when("yu_watchers", 8, false, () -> {
            guest();
            put("watchers", 71);
            stand(in(9.5, 1.0, 2.0), 0.0F, 6.0F);
        }, () -> room.age > 40);
        when("yu_watchers_one", 8, false, () -> {
            Entity b = ((Luggage.Watchers)room.kind).all().get(3);
            Vec3d v = b.getPos().add(room.flip ? 2.2 : -2.2, 0.0, -1.2), d = b.getPos().subtract(v);
            stand(v, (float)Math.toDegrees(Math.atan2(-d.x, d.z)), 24.0F);
        }, () -> true);
        // ---- yesterday
        when("yu_echo", 2, false, () -> {
            guest();
            put("echo_alley", 81);
            HotelTests.hold(eye, new ItemStack(Items.IRON_SWORD));
            viewer.getInventory().selectedSlot = 8;
            Echoes.follow(eye.lodger());
            stand(in(10.5, 1.0, 2.5), 0.0F, 0.0F);
            n = 0;
        }, () -> {
            // down the alley, and a look behind one
            n++;
            if (n > 20 && n < 70) {
                Vec3d p = in(10.5, 1.0, 2.5 + (n - 20) * 0.2);
                viewer.networkHandler.requestTeleport(p.x, p.y, p.z, n > 66 ? 180.0F : 0.0F, 4.0F);
            }
            EchoEntity e = eye.lodger().echo;
            return e != null && e.squaredDistanceTo(viewer) < 60.0 && e.getZ() > room.at.getZ() + 5.0;
        });
        when("yu_echo_print", 1, false, () -> {
            Vec3d a = viewer.getPos();
            look(room.world(), a.add(0.0, 1.4, 1.2), a.add(0.0, 0.0, -2.0));
        }, () -> true);
        when("yu_two_times_now", 8, false, () -> {
            guest();
            put("two_times", 81);
            stand(in(5.5, 1.0, 2.0), 0.0F, 2.0F);
        }, () -> room.age > 40);
        when("yu_two_times_then", 4, false, () -> stand(in(17.5, 1.0, 2.0), 0.0F, 2.0F), () -> true);
        // (what goes by before one's eyes is drawn over the view, with all that is written there)
        when("yu_two_times_eyes", 9, true, () -> {
            stand(in(3.0, 1.0, 4.5), 90.0F, 0.0F);
            eye.use(room.pos(1, 2, 4));
        }, () -> true);
        when("yu_two_times_now_2", 8, false, () -> stand(in(5.5, 1.0, 17.0), 0.0F, 2.0F), () -> true);
        when("yu_cords", 8, false, () -> {
            guest();
            put("cords", 81);
            stand(in(12.5, 1.0, 1.6), 0.0F, -4.0F);
        }, () -> room.age > 40);
        when("yu_cords_cord", 8, false, () -> {
            ghost();
            look(room.world(), in(4.2, 2.6, 4.4), in(1.2, 3.6, 8.4));
        }, () -> true);
        when("yu_echo_hall", 4, false, () -> {
            guest();
            put("echo_hall", 81);
            stand(in(12.5, 1.0, 1.6), 0.0F, 6.0F);
        }, () -> room.age > 90);
        when("yu_echo_hall_above", 4, false, () -> {
            ghost();
            look(room.world(), in(12.5, 6.7, 1.3), in(12.5, 0.5, 13.0));
        }, () -> true);
        when("yu_ghost", 2, false, () -> {
            guest();
            Trace.Visit v = new Trace.Visit("sitting_room", RoomPlans.decorFor(3, new java.util.Random(5L), null).id, 3, false, 5L);
            room = HotelTests.put(eye, "sitting_room", 81, c -> c.past = v);
            stand(Vec3d.ofBottomCenter(room.entrance()), 0.0F, 6.0F);
        }, () -> find(HotelEntities.ECHO) != null && find(HotelEntities.ECHO).age > 40);

        // ---- one's own
        when("yu_selves", 8, false, () -> {
            guest();
            put("selves", 91);
            stand(Vec3d.ofBottomCenter(room.entrance().add(0, 0, 1)), 0.0F, 6.0F);
        }, () -> room.age > 40 && room.kind instanceof Yours.Selves s && !s.all().isEmpty());
        when("yu_selves_odd", 8, false, () -> {
            ghost();
            EchoEntity e = ((Yours.Selves)room.kind).odd();
            Vec3d f = Vec3d.fromPolar(0.0F, e.getYaw());
            look(room.world(), e.getPos().add(f.multiply(2.7)).add(f.z * 0.9, 1.9, -f.x * 0.9), e.getPos().add(0.0, 1.0, 0.0));
        }, () -> true);
        when("yu_odd", 8, false, () -> {
            ghost();
            put("own_sitting", 91);
        }, () -> room.age > 40);
        when("yu_odd_thing", 8, false, () -> {
            BlockPos odd = Yours.odd(room);
            Vec3d c = odd == null ? room.space().getCenter() : odd.toCenterPos(), m = room.space().getCenter(), d = new Vec3d(m.x - c.x, 0.0, m.z - c.z).normalize();
            look(room.world(), c.add(d.multiply(2.6)).add(0.0, 0.7, 0.0), c);
        }, () -> true);

        // ---- out of one's own Book of fears
        when("yu_plate", 10, false, () -> {
            ghost();
            room = HotelTests.put(eye, "packed_bedroom", 71, c -> c.fear = "falling");
            Room first = room.lane.room(1);
            Vec3d c = first.exit.middle();
            look(room.world(), c.add(0.9, 0.5, -2.2), c.add(0.2, 0.25, 0.0));
            n = 0;
        }, () -> ++n > 40);
        for (Fear f : Fear.values()) {
            when("yu_plate_" + f.id, 6, false, () -> {
                Room first = room.lane.room(1);
                first.exit.fear = f.id;
                first.exit.show();
                Vec3d c = first.exit.middle();
                look(room.world(), c.add(-0.15, 0.1, -1.35), c.add(-0.32, -0.12, 0.0));
            }, () -> true);
        }
        when("yu_shade", 3, false, () -> {
            guest();
            room = HotelTests.put(eye, "packed_gallery", 71, c -> c.fear = "chase");
            stand(Vec3d.ofBottomCenter(room.entrance().add(0, 0, 7)), 0.0F, 0.0F);
        }, () -> {
            EchoEntity e = HotelWays3.shade(eye, room);
            if (e != null) {
                DevHotelShots.aim = e.getEyePos().add(0.0, -0.4, 0.0);
            }
            return e != null && e.distanceTo(viewer) < 4.5F;
        });

        // ---- what others have left
        when("yu_note", 10, true, () -> {
            guest();
            put("night_bed", 61);
            for (BlockPos p : BlockPos.iterate(room.at, room.at.add(room.plan.sx - 1, room.plan.sy - 1, room.plan.sz - 1))) {
                if (room.world().getBlockState(p).getBlock() instanceof Late.Note) {
                    eye.use(p.toImmutable());
                }
            }
        }, () -> true);
        seen("yu_note_shut", 4, DevHotelShots.Seen::shut);

        fight();

        // ---- the screens, as somebody sees them who has been everywhere
        int[] turned = new int[1];
        when("su_desk", 40, true, () -> {
            turned[0] = 0;
            guest();
            viewer.getInventory().clear();
            room = eye.lodger().stay.anchor(90);
            stand(room.spot("front") == null ? Vec3d.ofBottomCenter(room.entrance()) : room.spot("front").floor(), 0.0F, 0.0F);
            HotelGuest g = HotelGuest.of(viewer);
            g.reach(90);
            g.setCard(GuestCards.BLACK);
            viewer.getInventory().insertStack(new ItemStack(HotelItems.TIP, 23));
        }, () -> {
            // (the book is turned round only for whoever stands on the landing, and the house knows that a moment after they have been set there)
            if (turned[0] > 0) {
                return ++turned[0] > 30;
            }
            if (Stay.lodger(viewer) != null && Stay.lodger(viewer).room == room) {
                turned[0] = 1;
                HotelScreens.openDesk(viewer, 90);
            }
            return false;
        });
        seen("su_lift", 20, () -> {
            HotelGuest.of(viewer).reach(100);
            HotelScreens.openLift(viewer, 90);
        });
        for (int k = 0; k < 12; k++) {
            int page = k;
            seen("su_rules_" + (k < 10 ? "0" : "") + k, 12, () -> {
                if (page == 0) {
                    viewer.closeHandledScreen();
                    for (String l : Rulebook.LINES) {
                        HotelGuest.of(viewer).meet(l);
                    }
                    HotelNet.openRules(viewer);
                } else {
                    DevHotelShots.Seen.key(262);
                }
            });
        }
        for (int k = 0; k < 4; k++) {
            int words = k * 3;
            seen("su_note_" + k, 12, () -> {
                DevHotelShots.Seen.shut();
                HotelNet.note(viewer, words);
            });
        }
        seen("su_end", 6, DevHotelShots.Seen::shut);

        // ---- the pages
        for (String c : List.of("night", "fears", "fears/1", "luggage", "yesterday", "yours", "hall", "echo", "manager", "manager/1", "manager/2", "manager/3", "room_one_lamp", "room_lights_out", "room_cases", "room_nested", "room_watchers", "room_two_times", "room_cords", "room_echo_hall",
            "room_misplaced", "room_selves", "luggage_cart", "strange_key", "watch", "livery", "livery/1", "guest_card", "guest_card/1", "landing", "plan_furniture", "plan_walls")) {
            String[] at = c.split("/");
            seen("bu_" + c.replace('/', '_'), 6, () -> DevHotelShots.Seen.book("hotel_" + at[0], at.length > 1 ? Integer.parseInt(at[1]) : 0));
        }
        seen("bu_zz_end", 5, DevHotelShots.Seen::shut);
    }

    private static void view(String name, int landing, double x, double y, double z, double tx, double ty, double tz) {
        add(name, 60, () -> {
            ghost();
            room = eye.lodger().stay.anchor(landing);
            look(room.world(), in(x, y, z), in(tx, ty, tz));
        });
    }

    // ------------------------------------------------------------------------------------------------ the hundredth number

    private static Fight f() {
        return ((Ballroom)room.kind).fight();
    }

    private static Vec3d mid() {
        return room.spot(f().isTurned() ? "dome" : "hall").floor();
    }

    /** From this many blocks before him, so high, a little to one side: whoever looks is whom he comes for. */
    private static void near(double far, double aside, double up, double at) {
        Vec3d m = f().boss().getPos(), d = viewer.getPos().subtract(m).multiply(1.0, 0.0, 1.0);
        d = d.lengthSquared() < 0.1 ? new Vec3d(0.0, 0.0, -1.0) : d.normalize();
        Vec3d c = m.add(d.multiply(far)).add(-d.z * aside, 0.0, d.x * aside);
        look(room.world(), new Vec3d(c.x, mid().y + up, c.z), new Vec3d(m.x, mid().y + at, m.z));
    }

    private static void act(String name, int act, int from, double far, double aside, double up, double at) {
        when("yh_" + name, 1, true, () -> n = 0, () -> {
            ManagerEntity b = f().boss();
            if (!f().on()) {
                return true;
            }
            if (b.act() != act || b.since() < 2) {
                near(far, aside, up, at);
                n = 0;
                return false;
            }
            // (once he is about it one can step back, and see all of him)
            if (n++ == 0) {
                near(Math.max(far, 7.4), aside * 2.0, up + 0.6, at + 0.3);
            }
            return b.since() >= from;
        });
    }

    private static void change(String name, int what, BooleanSupplier so, double x, double y, double z) {
        when("yh_" + name, 40, true, () -> f().hurry(0.0F, what), () -> {
            near(9.0, 1.0, 3.0, 2.2);
            if (so.getAsBoolean()) {
                look(room.world(), mid().add(x, y, z), mid().add(0.0, 2.0, 0.0));
                return true;
            }
            return false;
        });
    }

    private static void fight() {
        // (a slow machine takes a picture every ten seconds)
        add("yh_begin", 2, () -> Fight.COUNT_EVERY = 150);
        add("yh_cloakroom", 80, () -> {
            ghost();
            room = eye.lodger().stay.anchor(100);
            Room.Place g = room.spot("gate");
            look(room.world(), Vec3d.of(room.at).add(23.5, g.pos().getY() - room.at.getY() + 1.7, 5.0), g.pos().toCenterPos().add(2.0, 1.4, 0.0));
        });
        add("yh_arch", 20, () -> {
            Room.Place g = room.spot("gate");
            look(room.world(), g.pos().toCenterPos().add(1.5, 1.4, -5.0), mid().add(0.0, 4.0, 0.0));
        });
        add("yh_hall", 30, () -> look(room.world(), mid().add(0.0, 1.7, -19.0), mid().add(0.0, 5.0, 4.0)));
        add("yh_hall_above", 20, () -> look(room.world(), mid().add(-9.0, 13.0, -9.0), mid().add(3.0, 0.0, 3.0)));
        add("yh_hall_floor", 20, () -> look(room.world(), mid().add(0.0, 17.0, -1.0), mid()));
        add("yh_hall_dome", 20, () -> look(room.world(), mid().add(2.0, 1.2, -6.0), mid().add(0.0, 16.0, 3.0)));
        add("yh_hall_gallery", 20, () -> look(room.world(), mid().add(17.2, 10.4, 0.0), mid().add(-8.0, 2.0, 3.0)));
        add("yh_hall_dancers", 20, () -> look(room.world(), mid().add(6.0, 1.7, -11.0), mid().add(-2.0, 1.6, 0.0)));
        add("yh_hall_dancers_2", 20, () -> look(room.world(), mid().add(-14.5, 6.0, -6.0), mid().add(4.0, 0.0, 2.0)));
        add("yh_hall_column", 20, () -> look(room.world(), mid().add(9.0, 1.7, 6.0), mid().add(17.0, 5.0, 12.0)));
        add("yh_hall_works", 20, () -> look(room.world(), mid().add(-4.0, 1.7, 14.0), mid().add(0.0, 8.0, 24.0)));
        add("yh_clock", 20, () -> look(room.world(), mid().add(1.6, 1.8, -4.2), mid().add(0.0, 1.9, 0.0)));
        when("yh_bows", 1, true, () -> {
            guest();
            stand(mid().add(0.6, 0.0, -5.0), 0.0F, 0.0F);
            f().asked(viewer);
            ghost();
            near(7.6, 1.4, 2.0, 2.2);
        }, () -> f().boss().act() == ManagerEntity.BOWS && f().boss().since() > 34);
        act("stands", ManagerEntity.STANDS, 6, 4.6, 0.5, 1.7, 2.1);
        act("steps", ManagerEntity.STEPS, 3, 8.0, 1.0, 1.7, 2.0);
        act("raises", ManagerEntity.SWEEPS, 12, 4.4, 0.4, 1.7, 2.2);
        act("sweeps", ManagerEntity.SWEEPS, 17, 4.6, 0.4, 1.7, 2.0);
        act("stamps", ManagerEntity.STAMPS, 15, 5.4, 0.6, 1.7, 2.2);
        act("ring", ManagerEntity.STAMPS, 25, 9.0, 1.0, 4.4, 0.4);
        act("bills", ManagerEntity.BILLS, 22, 9.0, 1.0, 1.7, 2.2);
        act("winds", ManagerEntity.WINDS, 22, 8.6, 1.6, 2.2, 3.0);
        when("yh_back", 5, true, () -> {
        }, () -> f().repeats() || !f().on());
        when("yh_back_echo", 14, true, () -> near(6.5, 1.5, 1.7, 1.8), () -> true);
        when("yh_open", 14, true, () -> {
            f().felled();
            near(6.4, 1.0, 2.0, 1.9);
        }, () -> true);
        when("yh_open_near", 10, true, () -> {
            Vec3d d = Vec3d.fromPolar(0.0F, f().boss().getYaw()), c = f().boss().getPos().add(d.multiply(2.3)).add(d.z * 0.5, 1.7, -d.x * 0.5);
            look(room.world(), c, f().boss().getPos().add(0.0, 1.6, 0.0));
        }, () -> true);
        change("wet", 2, () -> f().isWet(), 6.0, 2.2, -10.0);
        change("dark", 1, () -> f().isDark(), 5.0, 2.0, -9.0);
        change("glass", 3, () -> f().mirrored(), 0.0, 2.6, -13.0);
        change("turned", 0, () -> f().isTurned(), 7.0, 3.0, -10.0);
        when("yh_turned_up", 10, true, () -> look(room.world(), mid().add(3.0, 1.4, -8.0), mid().add(0.0, 15.0, 4.0)), () -> true);
        for (String who : new String[]{"cart", "matron", "bellhop"}) {
            when("yh_" + who, 1, true, () -> n = 0, () -> {
                Entity e = f().staffed();
                if (n == 0) {
                    near(9.0, 1.0, 2.6, 2.0);
                    if (f().boss().act() == ManagerEntity.STANDS && !f().repeats()) {
                        f().send(who);
                        n = 1;
                    }
                } else if (e != null) {
                    // along with whoever comes, a little behind them and to one side
                    Vec3d d = f().boss().getPos().subtract(e.getPos()).multiply(1.0, 0.0, 1.0);
                    d = d.lengthSquared() < 0.5 ? new Vec3d(0.0, 0.0, 1.0) : d.normalize();
                    look(room.world(), e.getPos().add(d.multiply(-3.4)).add(-d.z * 2.6, 2.4, d.x * 2.6), e.getPos().add(d.multiply(1.2)).add(0.0, 1.2, 0.0));
                    return ++n > 12 && DevHotelShots.open;
                }
                return !f().on();
            });
        }
        for (int s = 1; s < 3; s++) {
            int to = s;
            when("yh_stage_" + s, 24, true, () -> n = 0, () -> {
                if (f().stage() < to) {
                    near(4.0, 0.0, 1.7, 2.0);
                    if (f().boss().act() == ManagerEntity.STANDS || f().boss().act() == ManagerEntity.STEPS) {
                        f().felled();
                    }
                    if (f().boss().open()) {
                        Vec3d d = Vec3d.fromPolar(0.0F, f().boss().getYaw());
                        viewer.setPosition(f().boss().getPos().add(d.multiply(2.5)));
                        f().boss().damage(viewer.getDamageSources().playerAttack(viewer), 13.0F);
                    }
                    return false;
                }
                near(5.5, 1.0, 2.4, 2.2);
                return f().boss().act() == ManagerEntity.STANDS || f().boss().act() == ManagerEntity.COUNTS;
            });
        }
        when("yh_last_hour", 4, true, () -> {
        }, () -> {
            look(room.world(), mid().add(-5.0, 9.0, -14.0), mid().add(0.0, 0.0, 1.0));
            return !f().on() || f().count() <= 10;
        });
        when("yh_last_hour_near", 4, true, () -> near(5.0, 0.4, 1.7, 2.3), () -> true);
        when("yh_last_hour_above", 4, true, () -> look(room.world(), mid().add(0.0, 16.5, -1.0), mid()), () -> !f().on() || f().count() <= 8);
        when("yh_stops", 26, false, () -> {
            f().hurry(230.0F, 2);
            n = 0;
        }, () -> {
            if (f().won()) {
                near(4.2, 0.6, 1.7, 1.8);
                return true;
            }
            if (!f().boss().open()) {
                f().felled();
            }
            Vec3d d = Vec3d.fromPolar(0.0F, f().boss().getYaw());
            viewer.setPosition(f().boss().getPos().add(d.multiply(2.5)));
            f().boss().damage(viewer.getDamageSources().playerAttack(viewer), 13.0F);
            return !f().on();
        });
        add("yh_over", 190, () -> look(room.world(), mid().add(-9.0, 4.0, -13.0), mid().add(2.0, 1.5, 0.0)));
        add("yh_over_2", 200, () -> look(room.world(), mid().add(9.0, 1.7, -9.0), mid().add(-2.0, 2.0, 2.0)));
        add("yh_door", 20, () -> look(room.world(), room.exit.middle().add(1.0, 0.8, -5.0), room.exit.middle().add(0.0, 0.8, 0.0)));
        add("yh_corridor", 60, () -> {
            guest();
            viewer.setInvulnerable(false);
            Hotel.checkOut(viewer);
        });
    }

    // ------------------------------------------------------------------------------------------------ what comes home

    static void home() {
        add("zu_cart", 30, () -> {
            ghost();
            ServerWorld w = DevHotelShots.daylight();
            LuggageCartEntity a = LuggageCartEntity.still(w, new Vec3d(-1.4, Y, 1.0), 205.0F), b = LuggageCartEntity.still(w, new Vec3d(1.6, Y, 1.6), 160.0F);
            for (int i = 0; i < 30; i++) {
                b.setStack(i, new ItemStack(Items.BREAD));
            }
            look(w, new Vec3d(0.2, Y + 2.2, -3.4), new Vec3d(0.2, Y + 0.7, 1.4));
        });
        add("zu_cart_rides", 6, () -> {
            ServerWorld w = DevHotelShots.daylight();
            LuggageCartEntity a = LuggageCartEntity.still(w, new Vec3d(-1.0, Y, 1.0), -90.0F);
            for (EntityType<? extends MobEntity> t : List.of(EntityType.VILLAGER, EntityType.PIG)) {
                MobEntity m = t.create(w);
                m.setAiDisabled(true);
                m.refreshPositionAndAngles(-1.0, Y, 1.0, 0.0F, 0.0F);
                w.spawnEntity(m);
                m.startRiding(a, true);
            }
            look(w, new Vec3d(0.4, Y + 1.9, -3.2), new Vec3d(-0.8, Y + 0.9, 1.0));
        });
        seen("zu_livery", 30, () -> {
            ServerWorld w = DevHotelShots.daylight();
            guest();
            w.setTimeOfDay(5000L);
            viewer.equipStack(EquipmentSlot.HEAD, new ItemStack(HotelItems.LIVERY_CAP));
            viewer.equipStack(EquipmentSlot.CHEST, new ItemStack(HotelItems.LIVERY_COAT));
            viewer.equipStack(EquipmentSlot.LEGS, new ItemStack(HotelItems.LIVERY_TROUSERS));
            viewer.equipStack(EquipmentSlot.FEET, new ItemStack(HotelItems.LIVERY_SHOES));
            HotelTests.hold(eye, new ItemStack(HotelItems.WATCH));
            look(w, new Vec3d(0.5, Y + 1.62, -1.0), new Vec3d(0.5, Y + 1.3, 6.0));
            DevHotelShots.back = true;
        });
        for (var item : List.of(HotelItems.WATCH, HotelItems.STRANGE_KEY, HotelItems.CANE)) {
            seen("zu_hand_" + net.minecraft.registry.Registries.ITEM.getId(item).getPath(), 20, () -> {
                DevHotelShots.back = false;
                HotelTests.hold(eye, new ItemStack(item));
            });
        }
        add("zu_service_door", 30, () -> {
            viewer.getInventory().clear();
            ghost();
            ServerWorld w = DevHotelShots.daylight();
            for (int k = 0; k < 2; k++) {
                ServiceDoorEntity d = HotelEntities.SERVICE_DOOR.create(w);
                d.shown(k == 0 ? "" : "13", k == 1, 4000);
                d.refreshPositionAndAngles(k * 2.4 - 1.0, Y, 1.0, 0.0F, 0.0F);
                w.spawnEntity(d);
            }
            look(w, new Vec3d(0.8, Y + 1.8, -3.0), new Vec3d(0.4, Y + 1.1, 1.0));
        });
        add("zu_strange_corridor", 60, () -> {
            guest();
            viewer.setInvulnerable(false);
            com.windykindy49.dreamrift.hotel.waking.Lodging.lodge(viewer, "7");
        });
        add("zu_end", 5, () -> {
            viewer.getInventory().clear();
            ghost();
        });
    }
}
