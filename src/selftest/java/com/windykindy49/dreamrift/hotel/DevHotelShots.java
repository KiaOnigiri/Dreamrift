package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.block.HotelDoorBlock;
import com.windykindy49.dreamrift.hotel.entity.BellhopEntity;
import com.windykindy49.dreamrift.hotel.entity.DancerEntity;
import com.windykindy49.dreamrift.hotel.entity.HotelSignEntity;
import com.windykindy49.dreamrift.hotel.entity.PapererEntity;
import com.windykindy49.dreamrift.hotel.entity.PorterEntity;
import com.windykindy49.dreamrift.hotel.entity.SleeperEntity;
import com.windykindy49.dreamrift.hotel.room.PartyRoom;
import com.windykindy49.dreamrift.hotel.room.Scares;
import com.windykindy49.dreamrift.hotel.room.Staff;
import com.windykindy49.dreamrift.hotel.room.TwelveRoom;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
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
 * is seen with one's own eyes there, v_ what happens, w_ its things in the waking world, f_ its things in frames. -Ddreamrift.gallery.only=<beginning of a name>,... takes only
 * those, from=<n> goes on from the n-th; only=l_ shows the lone door in a dream of one's own, and nothing else can be shown beside it. The camera and the stage wait for one another. Never shipped.
 */
public final class DevHotelShots {
    /** What the camera is asked to take; it sets this back to null when it has. */
    public static volatile String want;
    /** The view that is being set or taken. */
    public static volatile String now = "-";
    public static volatile int patience;
    public static volatile boolean hud, back;
    /** The one who looks is where they have been put, and nothing is before their eyes any more. */
    public static volatile boolean open;
    /** What whoever lies or sits is to look at; nobody can be told so by a teleport without getting up. */
    public static volatile Vec3d aim;
    static final int Y = 150;
    private static final List<View> VIEWS = new ArrayList<>();
    static ServerPlayerEntity viewer;
    static HotelBot eye;
    static Room room;
    private static int t = -1, at, settle, stage;
    private static boolean lone;

    private DevHotelShots() {
    }

    private record View(String name, Runnable set, int settle, boolean hud, java.util.function.BooleanSupplier ready) {
    }

    private static View waits;
    private static int waited, since;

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
            lone = !VIEWS.isEmpty() && VIEWS.stream().allMatch(v -> v.name.startsWith("l_"));
            if (!lone) {
                VIEWS.removeIf(v -> v.name.startsWith("l_"));
            }
            boolean dreams = VIEWS.stream().anyMatch(v -> "raxshdvlmuoyn".indexOf(v.name.charAt(0)) >= 0);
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
            if (lone) {
                com.windykindy49.dreamrift.core.DreamerState.of(viewer).rank = com.windykindy49.dreamrift.core.Dreamer.RANK_WALKER;
                return;
            }
            HotelTests.hold(eye, new ItemStack(HotelItems.CARD));
            viewer.getInventory().insertStack(HotelTests.vial(20));
            eye.use(HotelTests.head(eye));
        } else if (stage == 1 && t == 40) {
            viewer.trySleep(HotelTests.head(eye));
            stage = 2;
            t = 0;
        } else if (stage == 2 && lone && Hotel.entry(viewer.getUuid()) != null && t > 80) {
            viewer.changeGameMode(GameMode.SPECTATOR);
            viewer.setInvulnerable(true);
            stage = 3;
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
        if (waits != null) {
            // something has to happen first
            if (!waits.ready.getAsBoolean() && ++waited < 900) {
                return;
            }
            if (waited >= 900) {
                Dreamrift.LOG.error("GALLERY " + waits.name + ": it did not happen");
            }
            take(waits);
            waits = null;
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
        now = v.name;
        Lodger guest = Stay.lodger(viewer);
        if (guest != null && guest.stay.left() < 6000L) {
            // (over a showroom it does not dawn)
            guest.stay.lose(-6000);
        }
        aim = null;
        try {
            v.set.run();
        } catch (RuntimeException e) {
            Dreamrift.LOG.error("GALLERY " + v.name + " went wrong", e);
        }
        if (v.ready != null) {
            waits = v;
            waited = 0;
            settle = 2;
            return;
        }
        take(v);
    }

    private static void take(View v) {
        // (with the pocket and the chat over everything, to see that nothing is written there)
        hud = v.hud || Boolean.getBoolean("dreamrift.gallery.hud");
        settle = 2;
        patience = v.settle;
        Dreamrift.LOG.info("GALLERY taken from {} {} of {}", viewer.getPos(), viewer.getYaw(), viewer.interactionManager.getGameMode());
        want = v.name;
    }

    // ------------------------------------------------------------------------------------------------ the camera

    static void look(ServerWorld w, Vec3d from, Vec3d to) {
        Vec3d d = to.subtract(from);
        float yaw = (float)Math.toDegrees(Math.atan2(-d.x, d.z)), pitch = (float)-Math.toDegrees(Math.atan2(d.y, d.horizontalLength()));
        viewer.teleport(w, from.x, from.y - viewer.getStandingEyeHeight(), from.z, yaw, pitch);
        Lodger l = Stay.lodger(viewer);
        if (l != null) {
            l.put = 0;
        }
    }

    static void add(String name, int settle, Runnable set) {
        VIEWS.add(new View(name, set, settle, false, null));
    }

    /** One that is taken when something has come about. */
    static void when(String name, int settle, boolean hud, Runnable set, java.util.function.BooleanSupplier ready) {
        VIEWS.add(new View(name, set, settle, hud, ready));
    }

    static void seen(String name, int settle, Runnable set) {
        VIEWS.add(new View(name, set, settle, true, null));
    }

    /** Says whether anything stands in a room that its plan knows nothing of. */
    static int strangers(Room r) {
        int n = 0;
        StringBuilder some = new StringBuilder();
        for (int i = 0; i < r.plan.cells.length; i++) {
            if (r.plan.cells[i] != 0) {
                continue;
            }
            BlockPos p = r.pos(i % r.plan.sx, i / (r.plan.sx * r.plan.sz), i / r.plan.sx % r.plan.sz);
            BlockState st = r.world().getBlockState(p);
            // (one of the fears sets a bell by the door)
            if (!st.isAir() && !st.isOf(HotelBlocks.BELL) && r.doorAt(p) == null && ++n <= 4) {
                some.append(' ').append(st.getBlock().getTranslationKey()).append(p.toShortString());
            }
        }
        // (a downpour hangs its own drops, a tree its own doors, and a copy of somebody's bedroom is in no plan)
        if (n > 0 && !Set.of("downpour", "door_tree", "own").contains(r.plan.kind)) {
            Dreamrift.LOG.error("GALLERY " + r + " at " + r.at.toShortString() + " in lane " + r.lane.index + ": " + n + " strange blocks:" + some);
        }
        return n;
    }

    /** Puts the one who looks on their feet somewhere, with the eyes on something. */
    static void stand(Vec3d at, float yaw, float pitch) {
        Folds.to(viewer, at, yaw);
        viewer.networkHandler.requestTeleport(at.x, at.y, at.z, yaw, pitch);
    }

    private static Vec3d in(double x, double y, double z) {
        return Vec3d.of(room.at).add(x, y, z);
    }

    // ------------------------------------------------------------------------------------------------ the views

    private static void views() {
        DevWatchShots.views();
        DevStrangeShots.views();
        // the rooms: from the way in, and from the far corner under the ceiling
        for (RoomPlan plan : RoomPlans.all()) {
            String n = plan.id.getPath();
            if (plan.to <= 0) {
                continue;
            }
            String kind = plan.from > 20 ? "u_" : "r_";
            add(kind + n + "_1", 120, () -> {
                viewer.changeGameMode(GameMode.SPECTATOR);
                // (on its own floor, and dressed as it is there)
                room = HotelTests.put(eye, n, HotelTests.floor(n), c -> {
                });
                Vec3d from = Vec3d.ofBottomCenter(room.entrance()).add(0.0, 1.62, -0.35);
                look(room.world(), from, new Vec3d(room.space().getCenter().x, room.at.getY() + 1.9, room.at.getZ() + room.plan.sz - 1.0));
            });
            add(kind + n + "_2", 14, () -> {
                strangers(room);
                corner(false);
            });
            add(kind + n + "_3", 14, () -> corner(true));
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
        for (int landing : new int[]{30, 40, 50, 60}) {
            anchor("o_" + landing, landing, 8.5, 2.7, 5.2, 8.5, 1.9, 20.0);
            anchor("o_" + landing + "_desk", landing, 7.2, 2.7, 18.6, 14.5, 1.8, 11.5);
            anchor("o_" + landing + "_lift", landing, 10.6, 2.7, 17.2, 1.5, 1.7, 13.0);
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
        add("x_void_back", 24, () -> {
            Vec3d c = Vec3d.ofBottomCenter(room.entrance());
            look(room.world(), c.add(2.0, 1.2, 18.0), c.add(0.0, 1.6, 0.0));
        });
        add("x_void_up", 24, () -> {
            Vec3d c = Vec3d.ofBottomCenter(room.entrance());
            look(room.world(), c.add(-1.5, -1.0, 6.0), c.add(1.0, 6.0, 24.0));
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
        for (int[] v : new int[][]{{0, 6, 2}, {38, 4, 1}, {-60, 9, 3}, {180, 5, 2}}) {
            add("l_door_" + v[0], v[0] == 0 ? 100 : 30, () -> {
                BlockPos d = Hotel.entry(viewer.getUuid());
                ServerWorld w = viewer.getServerWorld();
                double a = Math.toRadians(w.getBlockState(d).get(net.minecraft.block.DoorBlock.FACING).getOpposite().asRotation() + v[0]);
                look(w, Vec3d.ofBottomCenter(d).add(-Math.sin(a) * v[1], 0.6 + v[2] * 0.6, Math.cos(a) * v[1]), Vec3d.ofBottomCenter(d).add(0.0, 1.1, 0.0));
            });
        }
        doors();
        screens();
        eyes();
        words();
        events();
        DevHotelHigh.happens();
        DevHotelUpper.happens();
        // (whoever leaves the hotel for the waking world is a guest no more: these come last)
        staff();
        DevHotelHigh.people();
        DevHotelUpper.people();
        DevHotelHigh.home();
        DevHotelUpper.home();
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

    private static void field(Entity e, String name, Object value) {
        try {
            Field f = e.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(e, value);
        } catch (ReflectiveOperationException wrong) {
            Dreamrift.LOG.error("GALLERY could not set " + name + " of " + e, wrong);
        }
    }

    private static void clear(ServerWorld w) {
        for (Entity e : w.getEntitiesByClass(Entity.class, new Box(-40, Y - 30, -40, 40, Y + 60, 40), e -> !(e instanceof PlayerEntity))) {
            e.discard();
        }
    }

    /** One of the staff on the stage of the waking world: round is the angle from the front, up how high over the middle. */
    static void one(String name, EntityType<?> type, String states, double round, double up, double near) {
        add(name.contains("_") && name.charAt(1) == '_' ? name : "c_" + name, 14, () -> {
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
            if (e instanceof BellhopEntity) {
                field(e, "guest", viewer.getUuid());
            }
            if (e instanceof DancerEntity d) {
                d.dance(e.getPos(), 0.0, 0.0, 0.0, 0.0, d.look());
            }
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
        add("c_0", 80, () -> look(viewer.getServer().getOverworld(), new Vec3d(0.5, Y + 2.0, -5.0), new Vec3d(0.5, Y + 1.0, 0.0)));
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
        seen("s_machine", 60, () -> {
            viewer.closeHandledScreen();
            Room there = eye.lodger().stay.anchor(10);
            there.build(true);
            BlockPos p = HotelTest1.find(there, HotelBlocks.VENDING);
            Folds.to(viewer, Vec3d.ofBottomCenter(p.offset(there.world().getBlockState(p).get(com.windykindy49.dreamrift.hotel.block.Furniture.FACING))), 90.0F);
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

    /** What is said: in the chat and over the hotbar; and the tab of deeds. */
    private static void words() {
        seen("m_porter", 30, () -> {
            viewer.changeGameMode(GameMode.ADVENTURE);
            viewer.closeHandledScreen();
            room = eye.lodger().stay.anchor(0);
            Room.Place f = room.spot("front");
            Folds.to(viewer, f == null ? Vec3d.ofBottomCenter(room.entrance()) : f.floor(), 180.0F);
            for (String line : List.of("expected", "welcome", "twice", "shut", "lift", "polite", "supper", "supper.coming")) {
                com.windykindy49.dreamrift.hotel.room.Anchors.Desk.say(viewer, line);
            }
        });
        seen("m_more", 30, () -> {
            clear();
            net.minecraft.text.Text who = net.minecraft.text.Text.translatable("hotel.dreamrift.phone.voice", viewer.getDisplayName());
            viewer.sendMessage(net.minecraft.text.Text.translatable("chat.type.text", who, "кто-нибудь здесь есть?"), false);
            for (String side : List.of("left", "right", "ahead", "behind")) {
                viewer.sendMessage(net.minecraft.text.Text.translatable("chat.type.text", who, net.minecraft.text.Text.translatable("hotel.dreamrift.phone.key." + side, HotelBlocks.NIGHTSTAND.getName())), false);
            }
            viewer.sendMessage(net.minecraft.text.Text.translatable("message.dreamrift.hotel.phone_line", "207", viewer.getDisplayName(), "кто-нибудь здесь есть?"), false);
            for (String how : List.of("", " gentle", " on")) {
                viewer.getServer().getCommandManager().executeWithPrefix(viewer.getCommandSource().withLevel(2), "dreamrift hotel" + how);
            }
        });
        Object[][] bar = {{"wake_here"}, {"pillow_taken"}, {"locked"}, {"no_headboard"}, {"radio.storm", 12}, {"poor"}, {"card_served"}, {"lift_still"}};
        for (Object[] b : bar) {
            seen("m_bar_" + ((String)b[0]).replace('.', '_'), 12, () -> {
                clear();
                viewer.sendMessage(net.minecraft.text.Text.translatable("message.dreamrift.hotel." + b[0], Arrays.copyOfRange(b, 1, b.length)), true);
            });
        }
        seen("m_toast", 30, () -> {
            clear();
            Hotel.grant(viewer, "room_void");
            Hotel.grant(viewer, "thirteenth");
        });
        seen("m_deeds", 30, () -> {
            for (String d : List.of("carded", "number_1", "landing_10", "checked_out", "number_12", "number_14", "landing_20", "card_1", "tipped", "room_long", "room_stairs", "room_behind")) {
                Hotel.grant(viewer, d);
            }
            deeds();
        });
        seen("m_end", 10, Seen::shut);
    }

    private static void clear() {
        Seen.clear();
    }

    private static void deeds() {
        Seen.deeds();
    }

    /** What only a game with a window has: apart, for the server of the tests reads this class too. */
    static final class Seen {
        static void onClient(Runnable what) {
            net.minecraft.client.MinecraftClient.getInstance().execute(what);
        }

        static void clear() {
            onClient(() -> net.minecraft.client.MinecraftClient.getInstance().inGameHud.getChatHud().clear(false));
        }

        static void shut() {
            onClient(() -> net.minecraft.client.MinecraftClient.getInstance().setScreen(null));
        }

        /** Presses a key of the screen that is open. */
        static void key(int key) {
            onClient(() -> {
                if (net.minecraft.client.MinecraftClient.getInstance().currentScreen != null) {
                    net.minecraft.client.MinecraftClient.getInstance().currentScreen.keyPressed(key, 0, 0);
                }
            });
        }

        /** The book, with everything in it told, open at a chapter. */
        static void book(String chapter, int spread) {
            onClient(() -> {
                net.minecraft.client.MinecraftClient c = net.minecraft.client.MinecraftClient.getInstance();
                if (!(c.currentScreen instanceof com.windykindy49.dreamrift.client.book.BookScreen)) {
                    c.setScreen(new com.windykindy49.dreamrift.client.book.BookScreen(4, 40, 900, new ArrayList<>(com.windykindy49.dreamrift.client.book.BookData.load().chapters.keySet()), new java.util.HashMap<>(),
                        new ArrayList<>(), new ArrayList<>()));
                }
                ((com.windykindy49.dreamrift.client.book.BookScreen)c.currentScreen).show(chapter, spread);
            });
        }

        /** The screen of deeds, open at the tab of the hotel. */
        static void deeds() {
            onClient(() -> {
                net.minecraft.client.MinecraftClient c = net.minecraft.client.MinecraftClient.getInstance();
                net.minecraft.client.network.ClientAdvancementManager all = c.getNetworkHandler().getAdvancementHandler();
                c.setScreen(new net.minecraft.client.gui.screen.advancement.AdvancementsScreen(all));
                all.selectTab(all.getManager().get(Dreamrift.id("deeds/hotel/root")), true);
            });
        }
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
        // (one of the game's own things beside them, for the measure)
        seen("h_measure", 16, () -> HotelTests.hold(eye, new ItemStack(net.minecraft.item.Items.PAPER)));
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
        when("h_sleeper_face", 20, false, () -> {
            viewer.changeGameMode(GameMode.SPECTATOR);
            room = HotelTests.put(eye, "asleep");
        }, () -> {
            for (SleeperEntity e : room.world().getEntitiesByType(HotelEntities.SLEEPER, e -> room.contains(e.getPos()))) {
                // from over the blanket, towards the pillow
                Vec3d f = Vec3d.fromPolar(0.0F, e.getYaw());
                look(room.world(), e.getPos().add(f.multiply(-0.45)).add(0.30, 1.45, 0.0), e.getPos().add(f.multiply(0.62)).add(0.0, 0.25, 0.0));
                return true;
            }
            return false;
        });
        add("h_sleeper_side", 20, () -> sleeper(0, 1.5, 1.1));
        add("h_sleeper_wakes", 20, () -> {
            for (SleeperEntity e : room.world().getEntitiesByType(HotelEntities.SLEEPER, e -> room.contains(e.getPos()))) {
                Hotel.onLucidMoment(viewer, 100);
                e.setStirs(2);
                Vec3d f = Vec3d.fromPolar(0.0F, e.getYaw());
                look(room.world(), e.getPos().add(f.multiply(-1.5)).add(f.rotateY(1.3F).multiply(1.0)).add(0.0, 1.1, 0.0), e.getPos().add(f.multiply(0.55)).add(0.0, 0.3, 0.0));
            }
        });
        for (int k = 0; k < 2; k++) {
            final String n = k == 0 ? "rain_corridor" : "bathroom";
            add("h_window_" + k, 90, () -> {
                viewer.changeGameMode(GameMode.SPECTATOR);
                room = HotelTests.put(eye, n);
                double x = 0.0, y = 0.0, z = 0.0;
                int m = 0;
                BlockPos first = null;
                for (BlockPos p : BlockPos.iterate(room.at, room.at.add(room.plan.sx, 5, room.plan.sz))) {
                    if (room.world().getBlockState(p).isOf(HotelBlocks.RAIN_PANE) && (first == null || Math.abs(p.getZ() - first.getZ()) < 4 && p.getX() == first.getX())) {
                        first = first == null ? p.toImmutable() : first;
                        x += p.getX() + 0.5;
                        y += p.getY() + 0.5;
                        z += p.getZ() + 0.5;
                        m++;
                    }
                }
                Vec3d c = new Vec3d(x / m, y / m, z / m), mid = room.space().getCenter();
                look(room.world(), c.add(Math.signum(mid.x - c.x) * 3.4, 0.1, 1.2), c);
            });
        }
    }

    private static <T extends Entity> T find(EntityType<T> type) {
        return room.world().getEntitiesByType(type, e -> e.isAlive() && room.space().expand(2.0).contains(e.getPos())).stream().findFirst().orElse(null);
    }

    /** What happens in the hotel, at the moment it happens. */
    private static void events() {
        when("v_bellhop_asks", 12, true, () -> {
            viewer.changeGameMode(GameMode.ADVENTURE);
            viewer.closeHandledScreen();
            viewer.getInventory().clear();
            room = HotelTests.put(eye, "corridor");
            Vec3d at = Vec3d.ofBottomCenter(room.entrance().add(0, 0, 7));
            Folds.to(viewer, at, 180.0F);
            Staff.send(room, "bellhop", false);
        }, () -> find(HotelEntities.BELLHOP) != null && find(HotelEntities.BELLHOP).state() == BellhopEntity.ASKS);
        when("v_cart", 0, false, () -> {
            viewer.changeGameMode(GameMode.SPECTATOR);
            room = HotelTests.put(eye, "corridor");
            Vec3d e = Vec3d.ofBottomCenter(room.entrance());
            look(room.world(), e.add(1.1, 1.5, 11.0), e.add(0.0, 0.9, 2.0));
            Staff.send(room, "cart", false);
        }, () -> find(HotelEntities.CART) != null && find(HotelEntities.CART).getZ() > room.entrance().getZ() + 5.0);
        when("v_lamps", 2, false, () -> {
            room = HotelTests.put(eye, "corridor");
            Vec3d e = Vec3d.ofBottomCenter(room.entrance());
            look(room.world(), e.add(0.0, 1.6, 0.0), e.add(0.0, 1.6, 12.0));
        }, () -> {
            if (room.age == 60) {
                Staff.send(room, "cart", false);
            }
            return room.age > 64 && room.lamps.stream().filter(b -> !room.world().getBlockState(b).get(com.windykindy49.dreamrift.hotel.block.HotelLamp.LIT)).count() >= 2;
        });
        when("v_supper_opens", 9, false, () -> {
            viewer.changeGameMode(GameMode.ADVENTURE);
            viewer.closeHandledScreen();
            viewer.getInventory().clear();
            room = HotelTests.put(eye, "bedroom_small");
            RoomService.expect(eye.lodger(), 2, false);
            stand(Vec3d.ofBottomCenter(room.entrance().add(0, 0, 1)), 180.0F, 6.0F);
        }, () -> {
            RoomService s = room.service();
            if (s != null && s.knocked() == 2 && s.openFor() < 0 && s.since() > 70) {
                eye.use(s.door().pos);
            }
            return s != null && s.openFor() >= 4;
        });
        when("v_supper_bows", 2, false, () -> {
        }, () -> room.service() != null && room.service().openFor() >= 34);
        when("v_supper_side", 6, false, () -> {
            viewer.changeGameMode(GameMode.ADVENTURE);
            room = HotelTests.put(eye, "bedroom_twin");
            RoomService.expect(eye.lodger(), 2, false);
            stand(Vec3d.ofBottomCenter(room.entrance().add(1, 0, 2)), 160.0F, 8.0F);
        }, () -> {
            RoomService s = room.service();
            if (s != null && s.knocked() == 2 && s.openFor() < 0 && s.since() > 70) {
                eye.use(s.door().pos);
            }
            return s != null && s.openFor() >= 5;
        });
        when("v_three_knocks", 6, false, () -> {
            viewer.changeGameMode(GameMode.ADVENTURE);
            room = HotelTests.put(eye, "corridor");
            RoomService.expect(eye.lodger(), 2, true);
            stand(Vec3d.ofBottomCenter(room.entrance().add(0, 0, 3)), 180.0F, 4.0F);
        }, () -> {
            RoomService s = room.service();
            if (s != null && s.knocked() == 3 && s.openFor() < 0 && s.since() > 110) {
                eye.use(s.door().pos);
            }
            return s != null && s.openFor() >= 20;
        });
        for (int k = 0; k < 3; k++) {
            final int turn = k;
            when("v_paperer_" + k, 6, false, () -> {
                if (turn == 0) {
                    viewer.changeGameMode(GameMode.SPECTATOR);
                    room = HotelTests.put(eye, "lesson_paperer");
                    Staff.paperer(room, false);
                }
                since = room.age;
            }, () -> {
                PapererEntity e = find(HotelEntities.PAPERER);
                if (e == null) {
                    return false;
                }
                Direction f = e.face();
                double off = turn == 1 ? 1.4 : 2.8, aside = turn == 2 ? 2.2 : 0.3;
                Vec3d v = e.getPos().add(f.getOffsetX() * off + f.getOffsetZ() * aside, turn == 1 ? 1.7 : 1.4, f.getOffsetZ() * off + f.getOffsetX() * aside);
                look(room.world(), v, e.getPos().add(0.0, turn == 1 ? 1.5 : 1.0, 0.0));
                return room.age > since + (turn == 0 ? 90 : 25);
            });
        }
        when("v_paperer_grabs", 10, true, () -> {
            viewer.changeGameMode(GameMode.ADVENTURE);
            PapererEntity e = find(HotelEntities.PAPERER);
            if (e != null) {
                Direction f = e.face();
                Vec3d v = e.getPos().add(f.getOffsetX() * 0.95, 0.0, f.getOffsetZ() * 0.95);
                viewer.teleport(room.world(), v.x, room.at.getY() + 1.0, v.z, f.asRotation(), 5.0F);
            }
        }, () -> eye.lodger().heldBy != null);
        when("v_paperer_holds", 8, false, () -> back = true, () -> true);
        when("v_paperer_after", 3, false, () -> back = false, () -> true);
        when("v_paperer_lets_go", 3, true, () -> {
            PapererEntity e = find(HotelEntities.PAPERER);
            if (e != null) {
                e.discard();
            }
        }, () -> eye.lodger().heldBy == null);
        when("v_party", 6, false, () -> {
            back = false;
            viewer.changeGameMode(GameMode.SPECTATOR);
            room = HotelTests.put(eye, "party");
            Vec3d c = room.space().getCenter();
            look(room.world(), new Vec3d(c.x + 2.0, room.at.getY() + 3.0, room.at.getZ() + 4.0), new Vec3d(c.x, room.at.getY() + 1.6, c.z));
        }, () -> room.age > 120 && room.kind instanceof PartyRoom p && p.plays());
        when("v_party_looks", 6, false, () -> {
            for (DancerEntity d : room.world().getEntitiesByType(HotelEntities.DANCER, e -> room.contains(e.getPos()))) {
                d.looksAt(viewer);
            }
        }, () -> true);
        when("v_wardrobe", 30, true, () -> {
            viewer.changeGameMode(GameMode.ADVENTURE);
            room = HotelTests.put(eye, "wardrobe_corridor");
            for (BlockPos p : room.stashes.keySet()) {
                BlockState st = room.world().getBlockState(p);
                if (st.getBlock() instanceof com.windykindy49.dreamrift.hotel.block.Furniture.Wardrobe) {
                    Direction f = st.get(com.windykindy49.dreamrift.hotel.block.Furniture.FACING);
                    viewer.teleport(room.world(), p.getX() + 0.5 + f.getOffsetX(), p.getY(), p.getZ() + 0.5 + f.getOffsetZ(), f.asRotation(), 0.0F);
                    com.windykindy49.dreamrift.hotel.block.Furniture.Wardrobe.hide(viewer, room.world(), p);
                    break;
                }
            }
        }, () -> eye.lodger().hidden);
        when("v_thirteenth", 30, false, () -> {
            viewer.stopRiding();
            viewer.changeGameMode(GameMode.ADVENTURE);
            room = HotelTests.put(eye, "twelve");
            Room.Place d = room.spot("thirteen");
            Vec3d v = d.floor().add(d.facing().getOffsetX() * -2.0, 0.0, 1.6);
            viewer.teleport(room.world(), v.x, v.y, v.z, d.facing().asRotation() + 35.0F * (d.facing() == Direction.EAST ? 1 : -1), 5.0F);
        }, () -> room.kind instanceof TwelveRoom k && k.open());
        add("v_thirteenth_seen", 30, () -> {
            viewer.changeGameMode(GameMode.SPECTATOR);
            Room.Place d = room.spot("thirteen");
            Vec3d c = d.floor().add(0.0, 1.1, 0.0);
            Dreamrift.LOG.info("GALLERY note: the thirteenth door at " + d.pos().toShortString() + " facing " + d.facing() + ": " + room.world().getBlockState(d.pos()) + ", hangs " + room.doorAt(d.pos()));
            look(room.world(), c.add(d.facing().getOffsetX() * -3.3, 0.6, 2.2), c);
        });
        add("v_thirteenth_inside", 40, () -> {
            viewer.changeGameMode(GameMode.SPECTATOR);
            Room.Place d = room.spot("thirteen"), c = room.spots("curio").get(1);
            look(room.world(), d.floor().add(d.facing().getOffsetX() * 1.6, 1.7, 0.0), c.pos().toCenterPos().add(0.0, -0.2, 0.0));
        });
        add("v_curio", 20, () -> {
            Room.Place d = room.spot("thirteen"), c = room.spots("curio").get(0);
            look(room.world(), c.pos().toCenterPos().add(d.facing().getOffsetX() * -1.5, 0.5, 0.8), c.pos().toCenterPos().add(0.0, -0.3, 0.0));
        });
    }

    private static void sleeper(int stirs, double away, double up) {
        // (held still, for the room not to lull it again)
        Hotel.onLucidMoment(viewer, 100);
        for (SleeperEntity e : room.world().getEntitiesByType(HotelEntities.SLEEPER, e -> room.contains(e.getPos()))) {
            e.setStirs(stirs);
            Vec3d f = Vec3d.fromPolar(0.0F, e.getYaw());
            look(room.world(), e.getPos().add(f.multiply(-0.4)).add(f.rotateY(1.2F).multiply(away)).add(0.0, up, 0.0), e.getPos().add(0.0, 0.4, 0.0));
        }
    }

    // ------------------------------------------------------------------------------------------------ in the waking world

    private static void waking() {
        add("w_built", 40, () -> {
            ServerWorld w = viewer.getServer().getOverworld();
            viewer.changeGameMode(GameMode.SPECTATOR);
            w.setTimeOfDay(18000L);
            clear(w);
            corridor(w, 0, Y, -6);
            look(w, new Vec3d(0.5, Y + 1.75, -5.2), new Vec3d(0.4, Y + 1.3, 6.0));
        });
        add("w_corridor", 40, () -> {
            // (built in the same moment as it was first shown: the light of it has to be told once more)
            for (int cx = -1; cx <= 0; cx++) {
                for (int cz = -1; cz <= 0; cz++) {
                    viewer.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.LightUpdateS2CPacket(new net.minecraft.util.math.ChunkPos(cx, cz), viewer.getServerWorld().getChunkManager().getLightingProvider(), null, null));
                }
            }
        });
        add("w_doors", 16, () -> look(viewer.getServer().getOverworld(), new Vec3d(1.2, Y + 1.7, -1.6), new Vec3d(-1.6, Y + 1.0, 0.9)));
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
        List<net.minecraft.item.Item> all = new ArrayList<>();
        for (net.minecraft.item.Item item : net.minecraft.registry.Registries.ITEM) {
            net.minecraft.util.Identifier id = net.minecraft.registry.Registries.ITEM.getId(item);
            if (id.getNamespace().equals("dreamrift") && id.getPath().startsWith("hotel_") && !(id.getPath().matches("hotel_(wallpaper|runner)_.*") && !id.getPath().endsWith("_red"))) {
                all.add(item);
            }
        }
        for (int from = 0, n = 0; from < all.size(); from += 28, n++) {
            List<net.minecraft.item.Item> some = all.subList(from, Math.min(all.size(), from + 28));
            add("f_" + n, 30, () -> {
                ServerWorld w = viewer.getServer().getOverworld();
                viewer.changeGameMode(GameMode.SPECTATOR);
                w.setTimeOfDay(5000L);
                clear(w);
                for (int i = 0; i < 28; i++) {
                    BlockPos p = new BlockPos(3 - i % 7, Y + 3 - i / 7, -17);
                    set(w, p.getX(), p.getY(), p.getZ(), Blocks.LIGHT_GRAY_CONCRETE.getDefaultState());
                    if (i < some.size()) {
                        net.minecraft.entity.decoration.ItemFrameEntity frame = new net.minecraft.entity.decoration.ItemFrameEntity(w, p.north(), Direction.NORTH);
                        ItemStack stack = new ItemStack(some.get(i));
                        if (some.get(i) == HotelItems.GUEST_CARD) {
                            stack = Things.GuestCard.of(1);
                        }
                        frame.setHeldItemStack(stack, false);
                        w.spawnEntity(frame);
                    }
                }
                look(w, new Vec3d(0.5, Y + 2.0, -21.9), new Vec3d(0.5, Y + 2.0, -17.0));
            });
        }
        // every piece of furniture from its four sides, by daylight
        for (String n : new String[]{"nightstand", "nightstand!open", "dresser", "dresser!open", "wardrobe", "wardrobe!open", "table", "tea_set", "suitcase_small", "suitcase_small!open", "suitcase_medium", "suitcase_medium!open",
            "suitcase_large", "suitcase_large!open", "armchair", "armchair!plaid", "banquette", "bed", "bath", "piano", "basin", "umbrella_stand", "plant", "coat_rack", "counter_mahogany", "bell", "guest_book", "booklets", "vending", "radio",
            "phone", "hearth", "table_lamp", "chandelier", "dollhouse", "mantel", "portiere", "curtain"}) {
            turned(n);
        }
        for (int side = 0; side < 3; side++) {
            int k = side;
            add("t_wall_" + side, 30, () -> {
                ServerWorld w = daylight();
                String[] hung = {"sconce", "door_lamp", "mirror", "picture", "plate", "key_rack", "radiator", "clock"};
                for (int i = 0; i < 16; i++) {
                    for (int y = 0; y < 3; y++) {
                        set(w, i, Y + y, 1, Blocks.LIGHT_GRAY_CONCRETE.getDefaultState());
                    }
                }
                for (int i = 0; i < hung.length; i++) {
                    set(w, i * 2, Y + 1, 0, b(hung[i]).getDefaultState());
                }
                look(w, k == 0 ? new Vec3d(8.0, Y + 1.6, -5.4) : new Vec3d(k == 1 ? -1.5 : 17.0, Y + 2.6, -2.6), new Vec3d(k == 0 ? 8.0 : k == 1 ? 5.0 : 11.0, Y + 1.5, 0.6));
            });
        }
        // what is kept of the last ones, on a wall among things of the game
        add("t_trophies", 30, () -> {
            ServerWorld w = daylight();
            Block[] hung = {com.windykindy49.dreamrift.registry.ModBlocks.MANAGER_TROPHY, Blocks.WITHER_SKELETON_WALL_SKULL, com.windykindy49.dreamrift.registry.ModBlocks.BOGEY_TROPHY, Blocks.LANTERN, com.windykindy49.dreamrift.registry.ModBlocks.DOUBLE_TROPHY, Blocks.CHEST};
            for (int i = 0; i < hung.length; i++) {
                BlockState st = hung[i].getDefaultState();
                set(w, i, Y, 1, Blocks.OAK_PLANKS.getDefaultState());
                set(w, i, Y + 1, 1, Blocks.OAK_PLANKS.getDefaultState());
                set(w, i, Y, 0, st.contains(net.minecraft.state.property.Properties.HORIZONTAL_FACING) ? st.with(net.minecraft.state.property.Properties.HORIZONTAL_FACING, Direction.NORTH) : st);
            }
            look(w, new Vec3d(3.6, Y + 1.0, -3.0), new Vec3d(2.6, Y + 0.5, 0.6));
        });
    }

    static ServerWorld daylight() {
        ServerWorld w = viewer.getServer().getOverworld();
        viewer.changeGameMode(GameMode.SPECTATOR);
        w.setTimeOfDay(5000L);
        clear(w);
        for (BlockPos p : BlockPos.iterate(-6, Y, -8, 18, Y + 4, 8)) {
            w.setBlockState(p, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        }
        return w;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void turned(String name) {
        add("t_" + name.replace('!', '_'), 30, () -> {
            ServerWorld w = daylight();
            String id = name.split("!")[0];
            boolean wide = id.equals("bed") || id.equals("bath") || id.equals("piano");
            int step = wide ? 4 : 2, n = 0;
            for (Direction d : new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST}) {
                BlockState st = b(id).getDefaultState();
                for (net.minecraft.state.property.Property q : st.getProperties()) {
                    if (q.getName().equals("facing")) {
                        st = (BlockState)st.with(q, d);
                    } else if (name.endsWith("!" + q.getName())) {
                        st = (BlockState)st.with(q, true);
                    }
                }
                BlockPos p = new BlockPos(n++ * step, id.equals("chandelier") ? Y + 1 : Y, 0);
                set(w, p.getX(), p.getY(), p.getZ(), st);
                if (w.getBlockState(p).isOf(st.getBlock())) {
                    st.getBlock().onPlaced(w, p, st, viewer, ItemStack.EMPTY);
                }
            }
            double mid = step * 1.5 + 0.5;
            look(w, wide ? new Vec3d(mid, Y + 4.4, -5.6) : new Vec3d(mid, Y + 2.7, -3.1), new Vec3d(mid, Y + 0.5, 0.5));
        });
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
                BlockState door = b("door_mahogany").getDefaultState().with(net.minecraft.block.DoorBlock.FACING, d.getOpposite());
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
