package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.block.HotelDoorBlock;
import com.windykindy49.dreamrift.hotel.entity.HotelSignEntity;
import com.windykindy49.dreamrift.hotel.entity.PorterEntity;
import com.windykindy49.dreamrift.hotel.entity.SleeperEntity;
import com.windykindy49.dreamrift.hotel.room.Scares;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;

/**
 * The hotel as the game itself draws it (-Ddreamrift.selftest=hotel): r_ its rooms, a_ the lobby and the landings, x_ what is in some of the rooms, c_ its staff one at a time, d_ what is on its doors, s_ its screens, h_ what
 * is seen with one's own eyes there, w_ its things in the waking world. -Ddreamrift.gallery.only=<beginning of a name>,... takes only those, from=<n> goes on
 * from the n-th. The camera and the stage wait for one another. Never shipped.
 */
public final class DevHotelShots {
    /** What the camera is asked to take; it sets this back to null when it has. */
    public static volatile String want;
    public static volatile int patience;
    public static volatile boolean hud, back;
    private static final int Y = 150;
    private static final List<View> VIEWS = new ArrayList<>();
    private static ServerPlayerEntity viewer;
    private static HotelBot eye;
    private static Room room;
    private static int t = -1, at, settle, stage;

    private DevHotelShots() {
    }

    private record View(String name, Runnable set, int settle, boolean hud) {
    }

    public static void init() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (viewer == null) {
                viewer = handler.player;
                eye = HotelBot.of(viewer);
                HotelTests.server = server;
                t = 0;
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(DevHotelShots::tick);
    }

    private static void tick(MinecraftServer server) {
        if (viewer == null || t < 0) {
            return;
        }
        t++;
        ServerWorld ow = server.getOverworld();
        if (stage == 0 && t == 20) {
            Scares.CHANCE = 0;
            ow.getGameRules().get(GameRules.DO_MOB_SPAWNING).set(false, server);
            ow.getGameRules().get(GameRules.DO_DAYLIGHT_CYCLE).set(false, server);
            ow.getGameRules().get(GameRules.RANDOM_TICK_SPEED).set(0, server);
            ow.setWeather(100000, 0, false, false);
            ow.setTimeOfDay(18000L);
            for (BlockPos p : BlockPos.iterate(-14, Y - 1, -14, 14, Y - 1, 14)) {
                ow.setBlockState(p, Blocks.SMOOTH_STONE.getDefaultState(), Block.NOTIFY_LISTENERS);
            }
            views();
            String only = System.getProperty("dreamrift.gallery.only", "");
            if (!only.isEmpty()) {
                VIEWS.removeIf(v -> Arrays.stream(only.split(",")).noneMatch(v.name::startsWith));
            }
            at = Integer.getInteger("dreamrift.gallery.from", 0) - 1;
            Dreamrift.LOG.info("GALLERY of " + VIEWS.size() + " views");
            boolean dreams = VIEWS.stream().anyMatch(v -> "raxshd".indexOf(v.name.charAt(0)) >= 0);
            if (!dreams) {
                stage = 3;
                return;
            }
            // a bed, a headboard, a card under the pillow
            BlockPos foot = new BlockPos(8, Y, 8);
            com.windykindy49.dreamrift.DevSelfTest.ow = ow;
            viewer.changeGameMode(GameMode.SURVIVAL);
            HotelTests.bed(eye, true, foot);
            stage = 1;
            t = 0;
        } else if (stage == 1 && t == 30) {
            viewer.getInventory().selectedSlot = 8;
            HotelTests.hold(eye, new ItemStack(HotelItems.CARD));
            viewer.getInventory().insertStack(HotelTests.vial(20));
            eye.use(HotelTests.head(eye));
        } else if (stage == 1 && t == 40) {
            viewer.trySleep(HotelTests.head(eye));
            stage = 2;
            t = 0;
        } else if (stage == 2 && Hotel.is(viewer.getWorld()) && eye.room() != null && t > 80) {
            viewer.changeGameMode(GameMode.SPECTATOR);
            viewer.setInvulnerable(true);
            room = eye.room();
            stage = 3;
        } else if (stage == 2 && t > 1200) {
            Dreamrift.LOG.error("GALLERY nobody came to the hotel");
            Dreamrift.LOG.info("GALLERY DONE");
            t = -1;
            server.stop(false);
        }
        if (stage != 3 || want != null || --settle > 0) {
            return;
        }
        if (++at >= VIEWS.size()) {
            Dreamrift.LOG.info("GALLERY DONE");
            t = -1;
            server.stop(false);
            return;
        }
        View v = VIEWS.get(at);
        Dreamrift.LOG.info("GALLERY view " + at + " " + v.name);
        try {
            v.set.run();
        } catch (RuntimeException e) {
            Dreamrift.LOG.error("GALLERY " + v.name + " went wrong", e);
        }
        hud = v.hud;
        settle = 2;
        patience = v.settle;
        want = String.format("%s", v.name);
    }

    // ------------------------------------------------------------------------------------------------ the camera

    static void look(ServerWorld w, Vec3d from, Vec3d to) {
        Vec3d d = to.subtract(from);
        float yaw = (float)Math.toDegrees(Math.atan2(-d.x, d.z)), pitch = (float)-Math.toDegrees(Math.atan2(d.y, d.horizontalLength()));
        viewer.teleport(w, from.x, from.y - viewer.getStandingEyeHeight(), from.z, yaw, pitch);
    }

    private static void add(String name, int settle, Runnable set) {
        VIEWS.add(new View(name, set, settle, false));
    }

    private static void seen(String name, int settle, Runnable set) {
        VIEWS.add(new View(name, set, settle, true));
    }

    private static Vec3d in(double x, double y, double z) {
        return Vec3d.of(room.at).add(x, y, z);
    }

    // ------------------------------------------------------------------------------------------------ the views

    private static void views() {
        // the rooms: from the way in, and from the far corner under the ceiling
        for (RoomPlan plan : RoomPlans.all()) {
            String n = plan.id.getPath();
            if (plan.to <= 0 || plan.from > 20) {
                continue;
            }
            add("r_" + n + "_1", 100, () -> {
                viewer.changeGameMode(GameMode.SPECTATOR);
                room = HotelTests.put(eye, n);
                Vec3d from = Vec3d.ofBottomCenter(room.entrance()).add(0.0, 1.62, -0.35);
                look(room.world(), from, new Vec3d(room.space().getCenter().x, room.at.getY() + 1.9, room.at.getZ() + room.plan.sz - 1.0));
            });
            add("r_" + n + "_2", 24, () -> corner(false));
            add("r_" + n + "_3", 24, () -> corner(true));
        }
        anchor("a_lobby", 0, 13.5, 2.7, 1.6, 13.5, 2.6, 30.0);
        anchor("a_lobby_desk", 0, 14.4, 2.75, 16.2, 20.5, 1.9, 21.0);
        anchor("a_lobby_fire", 0, 13.0, 2.8, 14.5, 2.0, 1.4, 9.5);
        anchor("a_lobby_window", 0, 14.0, 2.7, 9.5, 26.0, 2.4, 10.0);
        anchor("a_lobby_above", 0, 2.2, 8.2, 2.2, 17.0, 1.0, 22.0);
        anchor("a_lobby_lift", 0, 8.6, 2.7, 17.5, 5.6, 2.0, 26.0);
        for (int landing : new int[]{10, 20}) {
            anchor("a_landing_" + landing, landing, 8.5, 2.7, 5.2, 8.5, 1.9, 20.0);
            anchor("a_landing_" + landing + "_desk", landing, 7.2, 2.7, 18.6, 14.5, 1.8, 11.5);
            anchor("a_landing_" + landing + "_lift", landing, 10.6, 2.7, 17.2, 1.5, 1.7, 13.0);
        }
        // the model of the room in the doll room, near by; and the corridor over nothing from its middle
        add("x_dollhouse", 100, () -> {
            viewer.changeGameMode(GameMode.SPECTATOR);
            room = HotelTests.put(eye, "dollhouse");
            Vec3d c = room.spot("model").pos().toCenterPos();
            look(room.world(), c.add(1.1, 0.9, -1.3), c.add(0.0, -0.1, 0.0));
        });
        add("x_dollhouse_near", 20, () -> {
            Vec3d c = room.spot("model").pos().toCenterPos();
            look(room.world(), c.add(-0.45, 0.62, 0.75), c.add(0.0, -0.2, 0.0));
        });
        add("x_void", 100, () -> {
            room = HotelTests.put(eye, "void_corridor");
            Vec3d c = Vec3d.ofBottomCenter(room.entrance());
            look(room.world(), c.add(0.0, 1.62, 3.0), c.add(0.0, 1.8, 12.0));
        });
        add("x_void_down", 24, () -> {
            Vec3d c = Vec3d.ofBottomCenter(room.entrance());
            look(room.world(), c.add(0.0, 2.2, 6.0), c.add(0.5, -4.0, 9.0));
        });
        add("x_falling", 100, () -> {
            room = HotelTests.put(eye, "falling");
            Vec3d c = room.space().getCenter();
            look(room.world(), new Vec3d(c.x + 0.4, room.at.getY() + 2.6, room.at.getZ() + 3.2), new Vec3d(c.x, room.at.getY() - 2.0, c.z));
        });
        staff();
        doors();
        screens();
        eyes();
        waking();
    }

    private static void anchor(String name, int landing, double x, double y, double z, double tx, double ty, double tz) {
        add(name, 60, () -> {
            viewer.changeGameMode(GameMode.SPECTATOR);
            room = eye.lodger().stay.anchor(landing);
            look(room.world(), in(x, y, z), in(tx, ty, tz));
        });
    }

    private static void corner(boolean other) {
        double x = room.flip ^ other ? room.plan.sx - 1.7 : 1.7, z = other ? 1.7 : room.plan.sz - 1.7;
        Vec3d c = room.space().getCenter();
        look(room.world(), in(x, room.plan.sy - 1.55, z), new Vec3d(c.x, room.at.getY() + 1.0, c.z));
    }

    /** Sets what is told of an entity to those who see it: NAME=value;... */
    private static void set(Entity e, String states) {
        for (String s : states.isEmpty() ? new String[0] : states.split(";")) {
            String[] kv = s.split("=");
            for (Class<?> c = e.getClass(); c != null; c = c.getSuperclass()) {
                try {
                    Field f = c.getDeclaredField(kv[0]);
                    f.setAccessible(true);
                    @SuppressWarnings("unchecked") TrackedData<Object> data = (TrackedData<Object>)f.get(null);
                    Object now = e.getDataTracker().get(data);
                    e.getDataTracker().set(data, now instanceof Boolean ? (Object)Boolean.valueOf(kv[1]) : (Object)Integer.valueOf(kv[1]));
                    break;
                } catch (NoSuchFieldException none) {
                    // it may be a field of the class it is made from
                } catch (Exception wrong) {
                    Dreamrift.LOG.error("GALLERY could not set " + s + " of " + e, wrong);
                }
            }
        }
    }

    private static void clear(ServerWorld w) {
        for (Entity e : w.getEntitiesByClass(Entity.class, new Box(-40, Y - 30, -40, 40, Y + 60, 40), e -> !(e instanceof PlayerEntity))) {
            e.discard();
        }
    }

    /** One of the staff on the stage of the waking world: round is the angle from the front, up how high over the middle. */
    private static void one(String name, EntityType<?> type, String states, double round, double up, double near) {
        add("c_" + name, 14, () -> {
            ServerWorld w = viewer.getServer().getOverworld();
            viewer.changeGameMode(GameMode.SPECTATOR);
            w.setTimeOfDay(4500L);
            clear(w);
            Entity e = type.create(w);
            e.refreshPositionAndAngles(0.5, Y, 0.5, 180.0F, 0.0F);
            e.setNoGravity(true);
            if (e instanceof MobEntity m) {
                m.setAiDisabled(true);
                m.setPersistent();
                m.bodyYaw = m.prevBodyYaw = 180.0F;
                m.headYaw = m.prevHeadYaw = 180.0F;
            }
            set(e, states);
            w.spawnEntity(e);
            double h = e.getHeight(), size = Math.max(h, e.getWidth() * 1.1), away = (size * 1.05 + 0.7) * near, r = Math.toRadians(round), u = Math.toRadians(up);
            Vec3d mid = new Vec3d(0.5, Y + h * 0.5, 0.5);
            look(w, mid.add(-Math.sin(r) * Math.cos(u) * away, Math.sin(u) * away, -Math.cos(r) * Math.cos(u) * away), mid);
        });
    }

    private static void staff() {
        Object[][] who = {{"porter", HotelEntities.PORTER, "", 1.0}, {"porter_bows", HotelEntities.PORTER, "MOOD=1", 1.0}, {"porter_warns", HotelEntities.PORTER, "MOOD=2", 1.0},
            {"porter_affronted", HotelEntities.PORTER, "MOOD=3", 1.0}, {"porter_hands", HotelEntities.PORTER, "MOOD=4", 1.0}, {"bellhop", HotelEntities.BELLHOP, "STATE=0", 1.15}, {"bellhop_asks", HotelEntities.BELLHOP, "STATE=2", 1.15},
            {"bellhop_points", HotelEntities.BELLHOP, "STATE=4", 1.15}, {"cart", HotelEntities.CART, "", 0.9}, {"liftman", HotelEntities.LIFTMAN, "", 1.0}, {"liftman_asks", HotelEntities.LIFTMAN, "ASKS=true", 1.0},
            {"cat", HotelEntities.CAT, "STATE=2", 1.3}, {"cat_asleep", HotelEntities.CAT, "STATE=1", 1.3}, {"cat_sits", HotelEntities.CAT, "STATE=0", 1.3}, {"cat_hisses", HotelEntities.CAT, "STATE=3", 1.3},
            {"dancer", HotelEntities.DANCER, "LOOK=0", 1.0}, {"dancer_1", HotelEntities.DANCER, "LOOK=1", 1.0}, {"dancer_2", HotelEntities.DANCER, "LOOK=2;STATE=1", 1.0}, {"dancer_3", HotelEntities.DANCER, "LOOK=3;STATE=1", 1.0}};
        for (Object[] c : who) {
            one(c[0] + "_1", (EntityType<?>)c[1], (String)c[2], 32.0, 10.0, (Double)c[3]);
            one(c[0] + "_2", (EntityType<?>)c[1], (String)c[2], 212.0, 14.0, (Double)c[3]);
        }
    }

    private static void doors() {
        add("d_door_1", 60, () -> {
            viewer.changeGameMode(GameMode.SPECTATOR);
            room = HotelTests.put(eye, "corridor");
            Vec3d d = room.exit.pos.toCenterPos();
            look(room.world(), d.add(0.5, 0.8, -2.1), d.add(0.1, 0.55, 0.0));
        });
        add("d_door_feet", 16, () -> {
            if (room.world().getBlockEntity(room.exit.pos) instanceof HotelDoorBlock.Entity e) {
                e.set(e.number, e.kind, true, true);
            }
            Vec3d d = room.exit.pos.toCenterPos();
            look(room.world(), d.add(0.4, 1.1, -2.4), d.add(0.0, -0.4, 0.0));
        });
        add("d_sign_quiet", 40, () -> {
            HotelSignEntity.hang(room.world(), room.exit.pos, Direction.NORTH, false, viewer);
            Vec3d d = room.exit.pos.toCenterPos();
            look(room.world(), d.add(0.3, 0.8, -1.5), d.add(0.1, 0.45, 0.0));
        });
        add("d_door_open", 30, () -> {
            for (Entity e : room.world().getEntitiesByType(HotelEntities.SIGN, e -> true)) {
                e.discard();
            }
            BlockState st = room.world().getBlockState(room.exit.pos);
            if (st.getBlock() instanceof HotelDoorBlock b) {
                b.setOpen(viewer, room.world(), st, room.exit.pos, true);
            }
            Vec3d d = room.exit.pos.toCenterPos();
            look(room.world(), d.add(0.2, 0.9, -2.8), d.add(0.0, 0.4, 0.0));
        });
    }

    private static void screens() {
        seen("s_desk", 40, () -> {
            viewer.changeGameMode(GameMode.ADVENTURE);
            room = eye.lodger().stay.anchor(0);
            Room.Place f = room.spot("front");
            Folds.to(viewer, f == null ? Vec3d.ofBottomCenter(room.entrance()) : f.floor(), 0.0F);
            HotelGuest g = HotelGuest.of(viewer);
            viewer.getInventory().insertStack(new ItemStack(HotelItems.TIP, 23));
            Dreamrift.LOG.info("GALLERY places " + Cloakroom.places(g));
            HotelScreens.openDesk(viewer, 0);
        });
        seen("s_lift", 20, () -> {
            HotelGuest.of(viewer).reach(20);
            HotelScreens.openLift(viewer, 0);
        });
        seen("s_machine", 20, () -> {
            BlockPos p = viewer.getBlockPos().up(2);
            HotelScreens.openMachine(viewer, p);
        });
        seen("s_call", 20, () -> HotelScreens.openCall(viewer));
        seen("s_number", 20, () -> {
            viewer.closeHandledScreen();
            HotelNet.askNumber(viewer, viewer.getBlockPos(), "207");
        });
        seen("s_rules", 20, () -> {
            for (String met : List.of("cart", "bellhop", "paperer", "long", "falling", "party", "void", "stairs")) {
                HotelGuest.of(viewer).meet(met);
            }
            HotelNet.openRules(viewer);
        });
        seen("s_book", 20, () -> {
            HotelState state = HotelState.of(viewer.getServer());
            String[][] all = {{"Alice", "64", "5", "14", "Не бегайте по длинному коридору."}, {"Boris", "20", "3", "6", "The Porter knows more than he dings."}, {"Vera", "13", "2", "3", "Кот не ошибается."}, {"Oleg", "7", "1", "1", ""}};
            for (String[] a : all) {
                HotelState.Line line = state.line(UUID.nameUUIDFromBytes(a[0].getBytes()));
                line.name = a[0];
                line.best = Integer.parseInt(a[1]);
                line.nights = Integer.parseInt(a[3]);
                line.words = a[4];
            }
            HotelNet.openBook(viewer);
        });
        seen("s_buttons", 20, () -> HotelNet.buttons(viewer, "13"));
    }

    private static void eyes() {
        seen("h_tag", 60, () -> {
            viewer.changeGameMode(GameMode.ADVENTURE);
            viewer.closeHandledScreen();
            room = HotelTests.put(eye, "corridor");
            HotelTests.hold(eye, new ItemStack(HotelItems.LIGHTER));
        });
        seen("h_umbrella", 16, () -> HotelTests.hold(eye, new ItemStack(HotelItems.UMBRELLA)));
        seen("h_sign", 16, () -> HotelTests.hold(eye, new ItemStack(HotelItems.SIGN)));
        seen("h_card", 16, () -> HotelTests.hold(eye, new ItemStack(HotelItems.CARD)));
        seen("h_key", 16, () -> HotelTests.hold(eye, new ItemStack(HotelItems.KEY)));
        seen("h_tremble", 40, () -> {
            HotelTests.hold(eye, new ItemStack(HotelItems.LIGHTER));
            eye.lodger().tremble = 90.0F;
        });
        seen("h_curtain", 5, () -> HotelNet.wipe(viewer, HotelNet.CURTAIN, true));
        seen("h_curtain_shut", 16, () -> {
        });
        seen("h_dark", 6, () -> {
            HotelNet.wipe(viewer, HotelNet.CURTAIN, false);
            HotelNet.wipe(viewer, HotelNet.DARK, true);
        });
        seen("h_open", 30, () -> HotelNet.wipe(viewer, HotelNet.DARK, false));
        seen("h_struggle", 12, () -> HotelNet.struggle(viewer, 40));
        seen("h_free", 12, () -> HotelNet.struggle(viewer, -1));
        add("h_sleeper_0", 60, () -> {
            viewer.changeGameMode(GameMode.SPECTATOR);
            room = HotelTests.put(eye, "asleep");
            sleeper(0, 1.9, 1.5);
        });
        add("h_sleeper_1", 20, () -> sleeper(1, 1.6, 1.2));
        add("h_sleeper_2", 20, () -> sleeper(2, 1.7, 1.1));
        add("h_porter", 60, () -> {
            room = eye.lodger().stay.anchor(0);
            for (PorterEntity e : room.world().getEntitiesByType(HotelEntities.PORTER, e -> room.contains(e.getPos()))) {
                Vec3d f = Vec3d.fromPolar(0.0F, e.getYaw());
                look(room.world(), e.getPos().add(f.multiply(2.6)).add(0.7, 1.75, 0.0), e.getPos().add(0.0, 1.45, 0.0));
            }
        });
        add("h_window", 20, () -> {
            for (BlockPos p : BlockPos.iterate(room.at, room.at.add(room.plan.sx, 5, room.plan.sz))) {
                if (room.world().getBlockState(p).isOf(HotelBlocks.RAIN_PANE)) {
                    Vec3d c = p.toCenterPos(), mid = room.space().getCenter();
                    look(room.world(), c.add(mid.subtract(c).multiply(1.0, 0.0, 1.0).normalize().multiply(2.2)).add(0.0, 0.3, 0.0), c.add(0.0, 0.25, 0.0));
                    break;
                }
            }
        });
    }

    private static void sleeper(int stirs, double away, double up) {
        for (SleeperEntity e : room.world().getEntitiesByType(HotelEntities.SLEEPER, e -> room.contains(e.getPos()))) {
            e.setStirs(stirs);
            Vec3d f = Vec3d.fromPolar(0.0F, e.getYaw());
            look(room.world(), e.getPos().add(f.multiply(-0.4)).add(f.rotateY(1.2F).multiply(away)).add(0.0, up, 0.0), e.getPos().add(0.0, 0.4, 0.0));
        }
    }

    // ------------------------------------------------------------------------------------------------ in the waking world

    private static void waking() {
        add("w_corridor", 40, () -> {
            ServerWorld w = viewer.getServer().getOverworld();
            viewer.changeGameMode(GameMode.SPECTATOR);
            w.setTimeOfDay(18000L);
            clear(w);
            corridor(w, 0, Y, -6);
            look(w, new Vec3d(0.5, Y + 1.75, -5.2), new Vec3d(0.4, Y + 1.3, 6.0));
        });
        seen("w_worn", 30, () -> {
            viewer.changeGameMode(GameMode.ADVENTURE);
            viewer.equipStack(EquipmentSlot.CHEST, new ItemStack(HotelItems.ROBE));
            viewer.equipStack(EquipmentSlot.FEET, new ItemStack(HotelItems.SLIPPERS));
            HotelTests.hold(eye, new ItemStack(HotelItems.LIGHTER));
            look(viewer.getServerWorld(), new Vec3d(0.5, Y + 1.62, -1.0), new Vec3d(0.5, Y + 1.3, 6.0));
            back = true;
        });
        seen("w_worn_umbrella", 20, () -> HotelTests.hold(eye, new ItemStack(HotelItems.UMBRELLA)));
        add("w_end", 5, () -> back = false);
    }

    static Block b(String name) {
        return net.minecraft.registry.Registries.BLOCK.get(Dreamrift.id("hotel_" + name));
    }

    /** A piece of the hotel built by hand, as somebody might at home: papers, woods, runner, doors, lamps, furniture. */
    private static void corridor(ServerWorld w, int x0, int y, int z0) {
        for (int z = z0; z <= 7; z++) {
            for (int x = x0 - 2; x <= x0 + 2; x++) {
                boolean wall = Math.abs(x - x0) == 2 || z == 7;
                set(w, x, y - 1, z, b("parquet_dark").getDefaultState());
                set(w, x, y, z, wall ? b("panel_mahogany").getDefaultState() : x == x0 ? b("runner_red").getDefaultState() : Blocks.AIR.getDefaultState());
                set(w, x, y + 1, z, wall ? b("wallpaper_damask_red").getDefaultState() : Blocks.AIR.getDefaultState());
                set(w, x, y + 2, z, wall ? b("wallpaper_damask_red").getDefaultState() : Blocks.AIR.getDefaultState());
                set(w, x, y + 3, z, b("ceiling").getDefaultState());
            }
        }
        for (int z = z0 + 2; z < 7; z += 4) {
            for (Direction d : new Direction[]{Direction.EAST, Direction.WEST}) {
                int x = d == Direction.EAST ? x0 - 2 : x0 + 2;
                BlockState door = b("door_mahogany").getDefaultState().with(net.minecraft.block.DoorBlock.FACING, d);
                set(w, x, y, z, door);
                set(w, x, y + 1, z, upper(door));
                if (w.getBlockEntity(new BlockPos(x, y, z)) instanceof HotelDoorBlock.Entity e) {
                    e.set(Integer.toString(100 + z - z0 + (d == Direction.EAST ? 1 : 2)), 0, z == z0 + 2, false);
                }
                set(w, x0 - (x0 - x) / 2, y + 1, z + 2, b("sconce").getDefaultState().with(net.minecraft.state.property.Properties.HORIZONTAL_FACING, d));
            }
        }
    }

    private static void set(World w, int x, int y, int z, BlockState s) {
        w.setBlockState(new BlockPos(x, y, z), s, Block.NOTIFY_ALL);
    }

    static BlockState upper(BlockState s) {
        return s.with(net.minecraft.block.DoorBlock.HALF, DoubleBlockHalf.UPPER);
    }
}
