package com.windykindy49.dreamrift.waking;

import static com.windykindy49.dreamrift.waking.DevWakingShots.d;
import static com.windykindy49.dreamrift.waking.DevWakingShots.home;
import static com.windykindy49.dreamrift.waking.DevWakingShots.place;
import static com.windykindy49.dreamrift.waking.DevWakingShots.player;
import static com.windykindy49.dreamrift.waking.DevWakingShots.server;
import static com.windykindy49.dreamrift.waking.DevWakingShots.settled;
import static com.windykindy49.dreamrift.waking.DevWakingShots.shot;
import static com.windykindy49.dreamrift.waking.DevWakingShots.step;

import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelBot;
import com.windykindy49.dreamrift.hotel.HotelItems;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelOpen;
import com.windykindy49.dreamrift.hotel.HotelScreens;
import com.windykindy49.dreamrift.hotel.HotelState;
import com.windykindy49.dreamrift.hotel.Master;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomDoor;
import com.windykindy49.dreamrift.hotel.own.Own;
import com.windykindy49.dreamrift.hotel.own.OwnOpen;
import com.windykindy49.dreamrift.hotel.own.Suite;
import com.windykindy49.dreamrift.hotel.own.client.OwnGui;
import com.windykindy49.dreamrift.hotel.wing.WingOpen;
import com.windykindy49.dreamrift.hotel.wing.WingThings;
import com.windykindy49.dreamrift.hotel.wing.client.PostcardScreen;
import com.windykindy49.dreamrift.plane.Plane;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** One's own number behind the front door of the house, and what there is beyond the hundredth number, as the game draws them. Groups: own:door+cross+film+light+room+suite+penthouse+desk (and navy, garnet, moss or cream), wing:hotel+screens+things+plane. */
final class DevOwnShots {
    private static Suite suite;
    private static HotelBot eye;
    private static Room room;

    private DevOwnShots() {
    }

    static void own(List<String> what) {
        String colours = what.stream().filter(w -> List.of("navy", "garnet", "moss", "cream").contains(w)).findFirst().orElse("navy");
        server("a number of one's own", 20, p -> {
            HotelOpen.serve(p.getServer());
            // (nobody is to walk into the picture)
            p.getServerWorld().getEntitiesByClass(net.minecraft.entity.mob.MobEntity.class, p.getBoundingBox().expand(120.0), e -> true).forEach(net.minecraft.entity.Entity::discard);
            suite = OwnOpen.give(p, 417);
            OwnOpen.size(suite, 0, "own_" + colours);
        });
        step("it is put up", c -> { }, () -> OwnOpen.fitted(suite), 1200, 5, null);
        for (String w : what) {
            switch (w) {
                case "door" -> door();
                case "cross" -> cross();
                case "film" -> film();
                case "light" -> light();
                case "room" -> room(0, "room");
                case "suite" -> room(1, "suite");
                case "penthouse" -> room(2, "penthouse");
                case "desk" -> desk();
                case "navy", "garnet", "moss", "cream" -> {
                }
                default -> throw new IllegalArgumentException(w);
            }
        }
    }

    static void wing(List<String> what) {
        server("whoever takes pictures", 2, p -> {
            HotelOpen.serve(p.getServer());
            p.getServerWorld().getEntitiesByClass(net.minecraft.entity.mob.MobEntity.class, p.getBoundingBox().expand(120.0), e -> true).forEach(net.minecraft.entity.Entity::discard);
        });
        for (String w : what) {
            switch (w) {
                case "hotel" -> hotel();
                case "screens" -> screens();
                case "things" -> things();
                case "views" -> {
                    daylight();
                    views();
                }
                case "plane" -> plane();
                default -> throw new IllegalArgumentException(w);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ the camera

    /** From here one looks there: in the coordinates of the house. */
    private static void from(double x, double y, double z, double tx, double ty, double tz, int wait, String shot) {
        boolean[] done = new boolean[1];
        step("see " + shot, c -> c.getServer().execute(() -> {
            place(player(c), Vec3d.of(home.o).add(x, y, z), Vec3d.of(home.o).add(tx, ty, tz));
            done[0] = true;
        }), () -> done[0], 200, 6, null);
        drawn(wait, shot);
    }

    /** Waits till what is before the camera has been drawn up, and takes the picture. */
    private static void drawn(int wait, String shot) {
        int[] still = new int[1];
        step("is drawn " + shot, c -> { }, () -> {
            MinecraftClient c = MinecraftClient.getInstance();
            still[0] = c.world != null && c.worldRenderer.isTerrainRenderComplete() ? still[0] + 1 : 0;
            return still[0] > 4;
        }, 400, wait, shot);
    }

    /** The same in a room, from its inner door: x to the right as one comes in and z into the room. */
    private static void in(double x, double y, double z, double tx, double ty, double tz, int wait, String shot) {
        boolean[] done = new boolean[1];
        step("see " + shot, c -> c.getServer().execute(() -> {
            Vec3d o = new Vec3d(suite.door().getX() + 0.5, suite.door().getY(), suite.door().getZ());
            // (one comes in with the west on one's right)
            place(player(c), o.add(-x, y, z), o.add(-tx, ty, tz));
            done[0] = true;
        }), () -> done[0], 200, 6, null);
        drawn(wait, shot);
    }

    private static void hall(double x, double y, double z, double tx, double ty, double tz, int wait, String shot) {
        boolean[] done = new boolean[1];
        step("see " + shot, c -> c.getServer().execute(() -> {
            place(player(c), Vec3d.of(room.at).add(x, y, z), Vec3d.of(room.at).add(tx, ty, tz));
            done[0] = true;
        }), () -> done[0], 200, 6, null);
        drawn(wait, shot);
    }

    private static void screen(String shot, java.util.function.Supplier<Screen> made, int wait) {
        step("screen " + shot, c -> c.setScreen(made.get()), null, 0, wait, shot);
        step("shut", c -> c.setScreen(null), null, 0, 1, null);
    }

    private static void night(boolean rain) {
        server("night", 6, p -> {
            ServerWorld w = p.getServer().getOverworld();
            w.setTimeOfDay(w.getTimeOfDay() / 24000L * 24000L + 14500L);
            w.setWeather(rain ? 0 : 100000, rain ? 100000 : 0, rain, false);
        });
    }

    // ------------------------------------------------------------------------------------------------ the door

    private static void door() {
        night(false);
        server("a plate on the door", 10, p -> {
            p.changeGameMode(net.minecraft.world.GameMode.CREATIVE);
            if (suite.doors.isEmpty()) {
                OwnOpen.hang(p, suite, home.door, Direction.SOUTH, false);
            }
        });
        from(10.6, 1.9, 12.6, 9.5, 1.4, 9.5, 20, "plate_fresh");
        server("it settles", 10, p -> suite.doors.forEach(h -> h.settled = true));
        from(10.6, 1.9, 12.6, 9.5, 1.4, 9.5, 10, "plate_settled");
        from(9.9, 1.75, 10.6, 9.5, 1.6, 9.5, 10, "plate_near");
        server("somebody is in", 20, p -> {
            HotelBot b = OwnOpen.guest("Gleb");
            OwnOpen.lodge(suite, b.p);
        });
        from(10.9, 1.7, 13.4, 9.5, 0.9, 9.5, 20, "lit");
        from(14.5, 3.6, 19.0, 9.0, 1.6, 9.5, 10, "lit_far");
        server("and out again", 10, p -> suite.visits().forEach(v -> {
            ServerPlayerEntity g = p.getServer().getPlayerManager().getPlayer(v.who);
            if (g != null) {
                HotelOpen.of(g).leaveGame();
                g.getServer().getPlayerManager().remove(g);
            }
        }));
        // the key is turned
        from(9.5, 1.62, 12.6, 9.5, 1.3, 9.0, 10, "before");
        server("the key is turned", 1, p -> OwnOpen.turn(p, suite, home.door, Direction.SOUTH));
        step("the door gives", c -> { }, () -> OwnOpen.open(suite), 300, 6, "opens");
        shot("open", 14);
        from(9.5, 1.62, 11.4, 9.5, 1.3, 7.0, 6, "open_near");
        from(8.1, 1.62, 11.3, 9.7, 1.2, 8.4, 6, "open_aslant");
        from(11.6, 2.4, 12.0, 9.3, 0.8, 8.6, 6, "open_from_above");
        from(9.5, 1.62, 10.4, 9.5, 1.3, 7.0, 6, "open_threshold");
        from(13.5, 2.2, 16.5, 9.5, 1.2, 9.0, 6, "open_yard");
        server("it is shut", 20, p -> OwnOpen.shut(suite));
    }

    /** Over the threshold on foot, picture by picture: there is to be no seam in it. */
    private static void cross() {
        night(false);
        server("on foot", 10, p -> {
            if (suite.doors.isEmpty()) {
                OwnOpen.hang(p, suite, home.door, Direction.SOUTH, true);
            }
            p.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
        });
        from(9.5, 1.62, 12.2, 9.5, 1.55, 5.0, 10, null);
        server("on one's feet, the key is turned", 1, p -> {
            p.getAbilities().flying = false;
            p.sendAbilitiesUpdate();
            OwnOpen.turn(p, suite, home.door, Direction.SOUTH);
        });
        step("the door gives", c -> { }, () -> OwnOpen.open(suite), 300, 16, "cross_00");
        step("goes on", c -> c.options.forwardKey.setPressed(true), null, 0, 8, "cross_01");
        for (int i = 2; i < 16; i++) {
            shot(String.format("cross_%02d", i), 1);
        }
        step("stands", c -> c.options.forwardKey.setPressed(false), null, 0, 6, "cross_in");
        step("is in", c -> { }, () -> Own.is(MinecraftClient.getInstance().world), 200, 20, "cross_after");
        back();
        server("shut", 20, p -> OwnOpen.shut(suite));
        in(1.4, 1.7, 3.0, 0.0, 1.2, 0.0, 10, "back_shut");
        server("out", 20, p -> {
            OwnOpen.leave(p, suite);
            p.changeGameMode(net.minecraft.world.GameMode.CREATIVE);
        });
    }

    /** From within, the door is tried: there is the yard one came from. */
    private static void back() {
        in(0.0, 1.62, 3.2, 0.0, 1.3, -2.0, 6, null);
        server("the door is tried", 1, p -> OwnOpen.within(p, suite));
        step("the door gives", c -> { }, () -> OwnOpen.open(suite), 300, 8, "back_open");
        in(0.9, 1.7, 2.0, -0.6, 1.2, -1.0, 6, "back_aslant");
        in(0.0, 1.62, 1.3, 0.3, 1.3, -4.0, 6, "back_near");
    }

    /** Over the threshold and out again, every picture there is: slowly, or there would be too few of them. */
    private static void film() {
        night(false);
        server("on foot", 10, p -> {
            if (suite.doors.isEmpty()) {
                OwnOpen.hang(p, suite, home.door, Direction.SOUTH, true);
            }
            p.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
            p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.SLOWNESS, 100000, 4, true, false, false));
        });
        from(9.5, 1.62, 11.2, 9.5, 1.55, 5.0, 10, null);
        server("on one's feet, the key is turned", 1, p -> {
            p.getAbilities().flying = false;
            p.sendAbilitiesUpdate();
            OwnOpen.turn(p, suite, home.door, Direction.SOUTH);
        });
        step("the door gives", c -> { }, () -> OwnOpen.open(suite), 300, 10, null);
        DevWakingShots.film("in", 70, c -> c.options.forwardKey.setPressed(true));
        step("stands", c -> c.options.forwardKey.setPressed(false), null, 0, 30, null);
        step("is in", c -> { }, () -> Own.is(MinecraftClient.getInstance().world), 200, 20, "in_after");
        in(0.0, 1.62, 2.2, 0.0, 1.55, -5.0, 10, null);
        server("on one's feet, the door is tried", 1, p -> {
            p.getAbilities().flying = false;
            p.sendAbilitiesUpdate();
            OwnOpen.within(p, suite);
        });
        step("the door gives", c -> { }, () -> OwnOpen.open(suite), 300, 10, null);
        DevWakingShots.film("out", 70, c -> c.options.forwardKey.setPressed(true));
        step("stands", c -> c.options.forwardKey.setPressed(false), null, 0, 30, null);
        step("is out", c -> { }, () -> !Own.is(MinecraftClient.getInstance().world), 200, 20, "out_after");
        server("at one's own pace", 4, p -> {
            p.clearStatusEffects();
            p.changeGameMode(net.minecraft.world.GameMode.CREATIVE);
        });
    }

    private static Suite other;

    /** Somebody else's door, to which one has no key: one sees that there is light behind it, and not what. */
    private static void light() {
        night(false);
        server("somebody else's plate", 10, p -> {
            OwnOpen.unhang(p, suite);
            HotelBot b = OwnOpen.guest("Gleb");
            Vec3d at = Vec3d.ofBottomCenter(home.door.south(2));
            b.stand(at, 180.0F);
            other = OwnOpen.give(b.p, 12);
            OwnOpen.hang(b.p, other, home.door, Direction.SOUTH, true);
            eye = b;
        });
        step("his is put up", c -> { }, () -> OwnOpen.fitted(other), 1200, 5, null);
        from(11.8, 1.8, 13.4, 9.5, 1.0, 9.4, 4, null);
        server("he turns his key", 1, p -> OwnOpen.turn(eye.p, other, home.door, Direction.SOUTH));
        step("the door gives", c -> { }, () -> OwnOpen.open(other), 300, 16, "light");
        from(14.0, 3.0, 17.0, 9.0, 1.0, 10.0, 8, "light_far");
        server("he is gone again", 10, p -> {
            OwnOpen.shut(other);
            OwnOpen.unhang(eye.p, other);
            eye.leaveGame();
            p.getServer().getPlayerManager().remove(eye.p);
            eye = null;
        });
    }

    // ------------------------------------------------------------------------------------------------ the rooms

    private static void room(int size, String name) {
        night(false);
        server("made larger", 10, p -> {
            if (suite.doors.isEmpty()) {
                OwnOpen.hang(p, suite, home.door, Direction.SOUTH, true);
            }
            OwnOpen.size(suite, size, null);
        });
        step("it is put up", c -> { }, () -> OwnOpen.fitted(suite), 2400, 5, null);
        server("goes in", 20, p -> {
            p.changeGameMode(net.minecraft.world.GameMode.CREATIVE);
            OwnOpen.enter(p, suite);
            OwnOpen.sky(p, suite, false);
        });
        settled(30);
        switch (size) {
            case 0 -> {
                in(0.0, 1.9, 1.5, 0.0, 1.2, 9.0, 20, name + "_from_door");
                in(3.6, 2.2, 1.6, -3.0, 0.8, 8.0, 10, name + "_right");
                in(-3.6, 2.2, 1.6, 3.0, 0.8, 8.0, 10, name + "_left");
                in(0.0, 1.9, 8.2, 0.0, 1.2, 0.0, 10, name + "_back");
                in(0.0, 1.5, 6.6, 0.0, 1.9, 10.5, 10, name + "_window_stars");
                server("rain", 30, p -> OwnOpen.sky(p, suite, true));
                in(0.0, 1.5, 6.6, 0.0, 1.9, 10.5, 40, name + "_window_rain");
                in(2.4, 1.6, 5.4, 0.0, 2.0, 10.5, 10, name + "_window_rain_aslant");
            }
            case 1 -> {
                in(0.0, 1.9, 1.5, 0.0, 1.6, 17.0, 20, name + "_from_door");
                in(7.0, 3.0, 1.6, -5.0, 0.8, 14.0, 10, name + "_right");
                in(-7.0, 3.0, 1.6, 5.0, 0.8, 14.0, 10, name + "_left");
                in(0.0, 2.2, 16.0, 0.0, 1.4, 0.0, 10, name + "_back");
                in(0.0, 1.7, 12.5, 0.0, 2.8, 18.5, 10, name + "_window");
            }
            default -> {
                in(0.0, 1.9, 1.5, 0.0, 3.6, 33.0, 40, name + "_from_door");
                in(0.0, 9.0, 5.0, 0.0, 3.0, 30.0, 20, name + "_from_gallery");
                in(-9.0, 1.9, 17.0, -16.0, 1.6, 15.0, 10, name + "_fire");
                in(9.0, 1.9, 18.5, 15.0, 1.4, 14.0, 10, name + "_table");
                in(0.0, 1.8, 25.5, 0.0, 4.6, 34.0, 10, name + "_garden");
                in(-11.0, 2.2, 32.0, 6.0, 4.0, 20.0, 10, name + "_from_garden");
                in(0.0, 1.8, 20.0, 0.0, 14.0, 21.0, 20, name + "_sky");
                in(-10.0, 8.6, 22.6, -15.0, 7.8, 14.0, 10, name + "_bedroom");
                in(9.4, 8.6, 8.6, 15.0, 8.4, 2.0, 10, name + "_study");
            }
        }
        server("out", 20, p -> OwnOpen.leave(p, suite));
    }

    private static void desk() {
        screen("ask_empty", () -> OwnGui.asked("", 0), 4);
        screen("ask_free", () -> OwnGui.asked("417", 0), 4);
        screen("ask_taken", () -> OwnGui.asked("12", 1), 4);
        screen("ask_none", () -> OwnGui.asked("1313", 2), 4);
        screen("sheet_room", () -> OwnGui.shown(417, 0), 4);
        screen("sheet_suite", () -> OwnGui.shown(9999, 1), 4);
        screen("sheet_penthouse", () -> OwnGui.shown(13, 2), 4);
        screen("ways", OwnGui::ways, 4);
    }

    // ------------------------------------------------------------------------------------------------ in the hotel

    private static void check() {
        night(false);
        server("the card goes under the pillow", 4, p -> {
            eye = HotelOpen.of(p);
            HotelOpen.record(eye).setKnown();
            HotelOpen.record(eye).reach(1310);
            HotelOpen.record(eye).setCard(5);
            for (String s : new String[]{"bellhop", "cart", "paperer", "matron", "neighbour", "oversleeper", "liftman", "cat"}) {
                HotelOpen.record(eye).meet(s);
            }
            p.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
            p.getAbilities().flying = false;
            p.sendAbilitiesUpdate();
            ItemStack card = new ItemStack(HotelItems.CARD);
            p.setStackInHand(Hand.MAIN_HAND, card);
            // (after the card: else the card would take its place)
            p.getInventory().insertStack(HotelOpen.vial(20));
            p.teleport(p.getServer().getOverworld(), home.foot.getX() + 1.5, home.foot.getY(), home.foot.getZ() + 0.5, 90.0F, 0.0F);
            p.interactionManager.interactBlock(p, p.getServerWorld(), card, Hand.MAIN_HAND, new BlockHitResult(home.head.toCenterPos(), Direction.UP, home.head, false));
            p.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
        });
        server("to bed", 1, p -> p.trySleep(home.head));
        step("asleep in the hotel", c -> { }, () -> Hotel.is(player(MinecraftClient.getInstance()).getWorld()) && eye.room() != null, 900, 60, null);
        server("the master is beaten", 4, p -> {
            HotelOpen.longer(eye);
            Master.beat(p);
            p.changeGameMode(net.minecraft.world.GameMode.CREATIVE);
        });
    }

    private static void into(String plan, int from, String... twists) {
        server("into " + plan, 30, p -> room = HotelOpen.put(eye, plan, from, twists));
        step("it is there", c -> { }, () -> eye.room() == room && room != null, 300, 30, null);
    }

    private static void landing(int number) {
        server("to the landing after " + number, 2, p -> {
            HotelOpen.record(eye).addTips(2);
            HotelScreens.openLift(p, eye.room().number);
            HotelScreens.rideTo(p, number);
        });
        step("it is there", c -> { }, () -> eye.room() != null && eye.room().lane == null && eye.room().number == number && !HotelOpen.carried(eye), 600, 140, null);
        server("the room", 2, p -> room = eye.room());
    }

    private static void hotel() {
        check();
        landing(200);
        server("where things are", 1, p -> { });
        hall(room -> new Vec3d[]{Vec3d.ofBottomCenter(room.entrance()).add(0.0, 1.9, 0.6), room.spot("gift").pos().toCenterPos()}, 30, "landing_200");
        step("the parcel", c -> c.getServer().execute(() -> {
            Vec3d g = room.spot("gift").pos().toCenterPos();
            place(player(c), g.add(1.7, 1.3, 1.9), g.add(0.0, -0.2, 0.0));
        }), null, 0, 6, null);
        drawn(14, "parcel");
        step("opened", c -> c.getServer().execute(() -> player(c).interactionManager.interactBlock(player(c), player(c).getServerWorld(), ItemStack.EMPTY, Hand.MAIN_HAND, new BlockHitResult(room.spot("gift").pos().toCenterPos(), Direction.UP, room.spot("gift").pos(), false))), null, 0, 10, "parcel_open");
        // the lift has more floors than a board
        server("the lift", 4, p -> HotelScreens.openLift(p, 200));
        shot("lift_last", 6);
        step("a board back", c -> scroll(c, -1.0), null, 0, 4, "lift_before");
        step("the first", c -> {
            for (int i = 0; i < 14; i++) {
                scroll(c, -1.0);
            }
        }, null, 0, 4, "lift_first");
        step("shut", c -> c.player.closeHandledScreen(), null, 0, 4, null);
        // the last of the rooms that are not there
        into("twelve_last", 1311);
        hall(room -> new Vec3d[]{Vec3d.ofBottomCenter(room.entrance()).add(0.0, 1.62, 0.0), Vec3d.ofBottomCenter(room.entrance()).add(0.0, 1.5, 12.0)}, 20, "twelve_last_corridor");
        server("on one's feet", 1, p -> {
            p.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
            p.getAbilities().flying = false;
            p.sendAbilitiesUpdate();
        });
        step("stands still", c -> { }, () -> WingOpen.last(room), 700, 20, null);
        server("the door that is not there", 2, p -> p.changeGameMode(net.minecraft.world.GameMode.CREATIVE));
        hall(room -> {
            RoomDoor d = room.doors.stream().filter(x -> x.role == RoomDoor.Role.SIDE).findFirst().orElseThrow();
            Vec3d at = Vec3d.ofBottomCenter(d.pos);
            return new Vec3d[]{at.add(d.facing.getOffsetX() * -1.7, 1.6, 2.2), at.add(0.0, 1.2, 0.0)};
        }, 14, "door_1313");
        server("it is opened", 20, p -> room.doors.stream().filter(x -> x.role == RoomDoor.Role.SIDE).forEach(RoomDoor::open));
        hall(room -> {
            Vec3d at = Vec3d.ofBottomCenter(room.spot("thirteen").pos());
            int f = room.spot("thirteen").facing().getOffsetX();
            return new Vec3d[]{at.add(f * 1.6, 1.9, 0.6), at.add(f * 6.0, 0.8, -1.0)};
        }, 20, "room_1313");
        hall(room -> {
            Vec3d at = room.spot("curio").pos().toCenterPos();
            return new Vec3d[]{at.add(-room.spot("thirteen").facing().getOffsetX() * 1.7, 0.9, 0.5), at.add(0.0, -0.1, 0.0)};
        }, 14, "table_1313");
        hall(room -> {
            Vec3d at = room.spot("cat").floor();
            return new Vec3d[]{at.add(-room.spot("thirteen").facing().getOffsetX() * 2.0, 1.7, 1.4), at.add(0.0, 0.6, 0.0)};
        }, 14, "cat_1313");
        // what is untrue in a room besides its own
        into("bedroom_twin", 205, "waltz", "dark");
        hall(room -> aslant(room), 20, "waltz");
        into("bedroom_small", 205, "liar");
        hall(room -> {
            RoomDoor d = room.doors.stream().filter(x -> x.role == RoomDoor.Role.LIAR).findFirst().orElse(room.exit);
            Vec3d a = d.middle(), b = room.exit.middle(), m = a.add(b).multiply(0.5);
            return new Vec3d[]{new Vec3d(room.space().getCenter().x, room.entrance().getY() + 1.8, room.entrance().getZ() + 1.0), m};
        }, 20, "liar");
        into("bedroom_twin", 205, "feather");
        hall(room -> aslant(room), 40, "feather");
        into("bedroom_twin", 205, "clock");
        server("it has struck nine", 20, p -> WingOpen.strike(room, 9));
        hall(room -> aslant(room), 14, "clock_nine");
        // the guest book
        server("who has been here", 6, p -> {
            HotelState s = HotelState.of(p.getServer());
            String[] names = {"Alex", "Steve", "Marfa_Vasilevna", "Notch", "xX_NightOwl_Xx", "Vera", "Gleb", "Ivan", "Olga", "Frida", "Karl", "Petra"};
            String[] words = {"", "The bed is good. The clock is not.", "Ночевали с мужем. Чай хороший, соседи стучат.", "", "Do not look behind you after number 201. I mean it.", "Кот — единственный, кому здесь можно верить.", "", "Верните мой чемодан", "", "", "Would stay again", ""};
            for (int i = 0; i < names.length; i++) {
                HotelState.Line l = s.line(UUID.nameUUIDFromBytes(names[i].getBytes()));
                l.name = names[i];
                l.best = new int[]{1313, 1040, 412, 388, 301, 246, 120, 96, 77, 60, 31, 9}[i];
                l.night = new int[]{31, 22, 40, 18, 12, 38, 20, 11, 9, 9, 7, 9}[i];
                l.words = words[i];
                l.day = 40 + i * 7;
            }
            HotelNet.openBook(p);
        });
        shot("book_records", 6);
        step("a leaf on", c -> scroll(c, -1.0), null, 0, 4, "book_words");
        step("shut", c -> c.setScreen(null), null, 0, 2, null);
        server("out of the hotel", 40, p -> HotelOpen.wake(eye));
        settled(20);
    }

    private static Vec3d[] aslant(Room r) {
        Vec3d in = Vec3d.ofBottomCenter(r.entrance());
        return new Vec3d[]{in.add(0.6, 1.9, 0.6), new Vec3d(r.space().getCenter().x - 1.0, r.entrance().getY() + 0.9, r.entrance().getZ() + r.plan.sz * 0.62)};
    }

    private static void hall(Function<Room, Vec3d[]> where, int wait, String shot) {
        boolean[] done = new boolean[1];
        step("see " + shot, c -> c.getServer().execute(() -> {
            Vec3d[] v = where.apply(room);
            place(player(c), v[0], v[1]);
            done[0] = true;
        }), () -> done[0], 200, 6, null);
        drawn(wait, shot);
    }

    private static void scroll(MinecraftClient c, double by) {
        if (c.currentScreen != null) {
            c.currentScreen.mouseScrolled(c.getWindow().getScaledWidth() / 2.0, c.getWindow().getScaledHeight() / 2.0, by);
        }
    }

    // ------------------------------------------------------------------------------------------------ papers

    private static void screens() {
        for (int i = 1; i <= 11; i++) {
            final int n = i;
            screen("card_" + String.format("%02d", n), () -> new PostcardScreen(n), 4);
            screen("card_" + String.format("%02d", n) + "_over", () -> PostcardScreen.over(n), 4);
        }
    }

    // ------------------------------------------------------------------------------------------------ at home

    /** Late in the afternoon: at night one would see neither the brass nor the cat. */
    private static void daylight() {
        server("by day", 6, p -> {
            ServerWorld w = p.getServer().getOverworld();
            w.setTimeOfDay(w.getTimeOfDay() / 24000L * 24000L + 24000L + 9000L);
            w.setWeather(100000, 0, false, false);
        });
        server("creative", 4, p -> p.changeGameMode(net.minecraft.world.GameMode.CREATIVE));
    }

    private static void things() {
        daylight();
        // the chain on the door of the bedroom
        server("a chain", 10, p -> {
            BlockPos d = home.door;
            use(p, WingThings.CHAIN, d.up(), Direction.NORTH);
        });
        from(9.9, 1.75, 7.4, 9.5, 1.35, 9.2, 14, "chain");
        from(9.2, 1.62, 8.0, 9.6, 1.45, 9.2, 6, "chain_near");
        server("tried from outside", 1, p -> WingOpen.pull(p.getServerWorld(), home.door));
        shot("chain_taut", 2);
        views();
        // the sign over the way out, the cat on somebody's feet, and by himself
        server("a sign and a cat", 20, p -> {
            BlockState exit = WingThings.EXIT.getDefaultState().with(net.minecraft.state.property.Properties.HORIZONTAL_FACING, Direction.NORTH);
            p.getServerWorld().setBlockState(home.door.add(0, 2, -1), exit);
            WingOpen.cat(p, Vec3d.ofBottomCenter(home.o.add(8, 0, 6)));
        });
        from(9.5, 1.9, 5.6, 9.5, 2.3, 9.0, 14, "exit");
        from(9.6, 1.0, 4.6, 8.5, 0.35, 6.5, 20, "cat_home");
        step("somebody sleeps", c -> DevWakingShots.body(c, new Vec3d(home.head.getX() + 0.5, home.head.getY() + 0.5625, home.head.getZ() + 0.5), 180.0F, true, 7), null, 0, 10, null);
        server("the cat lies down", 20, p -> WingOpen.lie(new Vec3d(home.foot.getX() + 0.5, home.foot.getY() + 0.8125, home.foot.getZ() + 0.5)));
        from(4.3, 1.9, 4.9, 2.5, 0.6, 3.1, 14, "cat_feet");
        from(1.4, 2.1, 5.4, 2.5, 0.6, 3.0, 8, "cat_feet_left");
        // in the hand
        for (Item i : new Item[]{WingThings.CASE, WingThings.TAG, WingThings.CHAIN, WingThings.EXIT_ITEM, WingThings.VIEW, WingThings.POSTCARD, com.windykindy49.dreamrift.hotel.own.OwnThings.KEY, com.windykindy49.dreamrift.hotel.own.OwnThings.SECOND_KEY, com.windykindy49.dreamrift.hotel.own.OwnThings.PLATE, com.windykindy49.dreamrift.hotel.own.OwnThings.WINDOW_ITEM}) {
            server("in the hand", 12, p -> {
                p.setStackInHand(Hand.MAIN_HAND, new ItemStack(i));
                place(p, Vec3d.of(home.o).add(6.0, 1.62, 5.0), Vec3d.of(home.o).add(6.0, 1.3, 1.0));
            });
            shot("hand_" + net.minecraft.registry.Registries.ITEM.getId(i).getPath(), 6);
        }
        server("nothing in the hand", 4, p -> p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY));
        // glass of one's own number in a wall of the house
        server("a window of glass", 20, p -> {
            for (BlockPos q : BlockPos.iterate(home.o.add(13, 0, 14), home.o.add(17, 3, 14))) {
                p.getServerWorld().setBlockState(q, q.getY() > home.o.getY() && q.getY() < home.o.getY() + 3 && q.getX() > home.o.getX() + 13 && q.getX() < home.o.getX() + 17 ? com.windykindy49.dreamrift.hotel.own.OwnThings.WINDOW.getDefaultState() : HotelBlocks.DOOR_MAHOGANY.getDefaultState().isAir() ? Blocks.STONE.getDefaultState() : Blocks.DARK_OAK_PLANKS.getDefaultState());
            }
            for (BlockPos q : BlockPos.iterate(home.o.add(14, 1, 14), home.o.add(16, 2, 14))) {
                p.getServerWorld().setBlockState(q, net.minecraft.block.Block.postProcessState(p.getServerWorld().getBlockState(q), p.getServerWorld(), q));
            }
        });
        from(15.5, 1.7, 17.4, 15.5, 1.6, 14.0, 30, "glass_day");
        night(false);
        from(15.5, 1.7, 17.4, 15.5, 1.6, 14.0, 60, "glass_night");
        // and what one sees in the windows with a view by night
        from(5.6, 1.7, 15.2, 3.0, 1.9, 15.2, 240, "view_outside_night");
        from(8.0, 1.7, 5.4, 8.0, 2.6, 9.0, 240, "view_inside_night");
        server("the cat goes", 4, p -> WingOpen.gone());
    }

    /** Two windows with a view: one over the yard, one in the living room. */
    private static void views() {
        server("windows", 30, p -> {
            ServerWorld w = p.getServerWorld();
            for (BlockPos q : BlockPos.iterate(home.o.add(2, 0, 14), home.o.add(2, 3, 17))) {
                w.setBlockState(q, Blocks.STONE_BRICKS.getDefaultState());
            }
            for (BlockPos q : BlockPos.iterate(home.o.add(3, 0, 13), home.o.add(6, 3, 18))) {
                w.setBlockState(q, Blocks.AIR.getDefaultState());
            }
            List<ItemStack> two = WingOpen.windows();
            hang(p, two.get(0), home.o.add(2, 1, 15), Direction.EAST);
            hang(p, two.get(1), home.o.add(8, 2, 9), Direction.NORTH);
            com.windykindy49.dreamrift.Dreamrift.LOG.info("WAKINGSHOT windows on the walls: " + w.getEntitiesByClass(com.windykindy49.dreamrift.hotel.wing.ViewEntity.class, new net.minecraft.util.math.Box(home.o).expand(40.0), e -> true).size());
        });
        from(5.6, 1.7, 15.2, 3.0, 1.9, 15.2, 80, "view_outside");
        told("outside");
        from(4.4, 1.7, 14.2, 3.0, 1.9, 15.4, 10, "view_outside_aslant");
        from(8.0, 1.7, 5.4, 8.0, 2.6, 9.0, 80, "view_inside");
        told("inside");
        from(9.2, 1.7, 6.2, 8.0, 2.6, 9.0, 10, "view_inside_aslant");
    }

    /** What the eyes know of the two windows. */
    private static void told(String when) {
        step("told " + when, c -> c.world.getEntities().forEach(e -> {
            if (e instanceof com.windykindy49.dreamrift.hotel.wing.ViewEntity v) {
                com.windykindy49.dreamrift.Dreamrift.LOG.info("WAKINGSHOT window " + when + ": " + v.getId() + " at " + v.getDecorationBlockPos() + " shows " + v.shows() + ", shown " + v.shown + ", light " + v.light + ", here "
                    + com.windykindy49.dreamrift.hotel.own.client.Beyond.has(v.shows()) + ", itself " + (c.world.getEntityById(v.getId()) == v));
            }
        }), null, 0, 1, null);
    }

    private static void use(ServerPlayerEntity p, Item what, BlockPos on, Direction side) {
        hang(p, new ItemStack(what), on, side);
    }

    private static void hang(ServerPlayerEntity p, ItemStack s, BlockPos on, Direction side) {
        p.setStackInHand(Hand.MAIN_HAND, s);
        p.teleport(p.getServerWorld(), on.getX() + 0.5 + side.getOffsetX() * 1.5, on.getY() - 1.0, on.getZ() + 0.5 + side.getOffsetZ() * 1.5, side.getOpposite().asRotation(), 0.0F);
        p.interactionManager.interactBlock(p, p.getServerWorld(), s, Hand.MAIN_HAND, new BlockHitResult(on.toCenterPos().add(side.getOffsetX() * 0.5, 0.0, side.getOffsetZ() * 0.5), side, on, false));
        p.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
    }

    // ------------------------------------------------------------------------------------------------ on the plane

    private static void plane() {
        server("known to the hotel", 2, p -> HotelOpen.record(HotelOpen.of(p)).setKnown());
        DevWakingShots.sleep();
        server("out onto the plane", 10, p -> Plane.enter(p, d(p)));
        step("on the plane", c -> { }, () -> Plane.is(player(MinecraftClient.getInstance()).getWorld()), 600, 40, null);
        server("to a river", 40, p -> {
            p.changeGameMode(net.minecraft.world.GameMode.CREATIVE);
            WingOpen.toRiver(p);
        });
        settled(60);
        server("onto it", 20, WingOpen::down);
        step("it rises", c -> c.getServer().execute(() -> WingOpen.rise(player(c))), WingOpen::risen, 300, 12, null);
        door("door_rises", 6.0, 2.4, 6);
        door("door_rises_more", 6.0, 2.4, 14);
        door("door_up", 6.0, 2.4, 30);
        door("door_near", 3.0, 1.8, 10);
        door("door_far", 13.0, 5.0, 10);
        door("door_turn", 4.4, 2.0, 7);
    }

    private static void door(String shot, double far, double up, int wait) {
        boolean[] done = new boolean[1];
        step("see " + shot, c -> c.getServer().execute(() -> {
            ServerPlayerEntity p = player(c);
            Vec3d at = WingOpen.door(p);
            if (at != null) {
                place(p, at.add(far * 0.55, up, far * 0.84), at.add(0.0, 1.5, 0.0));
            }
            done[0] = true;
        }), () -> done[0], 200, wait, shot);
    }

}
