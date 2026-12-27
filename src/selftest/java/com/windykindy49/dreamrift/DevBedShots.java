package com.windykindy49.dreamrift;

import com.windykindy49.dreamrift.bed.Bed;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.Foe;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;

/**
 * Pictures of the chapter «Under the bed»: a real client goes the real way under the bed, and then to wherever a list of views says, line by
 * line (-Ddreamrift.bed.views=file). Never shipped. A line is a command and what it needs: see {@link #run}.
 */
public final class DevBedShots {
    static ServerPlayerEntity viewer;
    /** The name of the picture the client is asked for; it answers by setting this to null. */
    public static volatile String want;
    /** Where the one who looks has been put, or null: no picture before they are there on their own game. */
    public static volatile Vec3d stands;
    /** What the client says of its player, each tick. */
    public static volatile String seen = "";
    /** What the client is asked to do besides: a perspective, a screen, a key held down. */
    public static volatile String[] asked;
    private static final ArrayDeque<String> LINES = new ArrayDeque<>();
    private static int wait = 40, t;
    private static long clock = Long.MIN_VALUE;
    static final List<Entity> MADE = new ArrayList<>();
    /** The time of the night at which everything stands still for the camera, or null. */
    private static String[] frozen;
    private static boolean enters;
    /** What is waited for before the next line, or null. */
    private static java.util.function.BooleanSupplier till;
    /** Whoever is spoken to again and again while a picture is waited for, or null. */
    private static Entity talker;

    private DevBedShots() {
    }

    public static void init() {
        try {
            for (String l : Files.readAllLines(Path.of(System.getProperty("dreamrift.bed.views", "views.txt")))) {
                if (!l.isBlank() && !l.startsWith("#")) {
                    LINES.add(l.trim());
                }
            }
        } catch (java.io.IOException e) {
            Dreamrift.LOG.error("no list of views", e);
        }
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (viewer == null) {
                viewer = handler.player;
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(DevBedShots::tick);
    }

    private static void tick(MinecraftServer server) {
        if (viewer == null) {
            return;
        }
        if (viewer.isRemoved()) {
            viewer = server.getPlayerManager().getPlayer(viewer.getUuid());
            if (viewer == null) {
                return;
            }
        }
        t++;
        if (com.windykindy49.dreamrift.bed.other.DevShots5.holds != null) {
            com.windykindy49.dreamrift.bed.other.DevShots5.holds.run();
        }
        if (frozen != null && t % 5 == 0 && night() != null) {
            night().set(NightRun.Phase.valueOf(frozen[1]), Integer.parseInt(frozen[2]), Float.parseFloat(frozen[3]));
        }
        if (want != null && talker != null && t % 90 == 1) {
            // (a client that is slow has not taken its picture yet when he has done speaking)
            viewer.interact(talker, Hand.MAIN_HAND);
        }
        if (want != null || asked != null) {
            // (how long a client is waited for, in ticks: more where the machine has much else to do)
            if (t > Integer.getInteger("dreamrift.bed.patience", 1200)) {
                Dreamrift.LOG.warn("GALLERY the client did not answer: " + want);
                want = null;
                asked = null;
                t = 0;
            }
            return;
        }
        if (--wait > 0 || System.nanoTime() < clock) {
            return;
        }
        if (till != null) {
            if (!till.getAsBoolean() && t < 6000) {
                return;
            }
            Dreamrift.LOG.info("GALLERY waited " + t + " ticks: " + till.getAsBoolean());
            till = null;
            wait = 20;
            return;
        }
        if (enters && night() == null && t < 3000) {
            // (one is still under the edge of the bed: on a machine that has much else to do that is a while)
            return;
        }
        if (enters) {
            enters = false;
            Dreamrift.LOG.info("GALLERY is in the room: " + (night() != null));
            wait = 20;
            return;
        }
        String line = LINES.poll();
        if (line == null) {
            Dreamrift.LOG.info("GALLERY DONE");
            viewer = null;
            server.stop(false);
            return;
        }
        t = 0;
        try {
            wait = run(server, line.split("\\s+"));
        } catch (RuntimeException e) {
            Dreamrift.LOG.error("GALLERY line failed: " + line, e);
            wait = 1;
        }
    }

    static NightRun night() {
        return Rooms.run(viewer);
    }

    static Vec3d at(String[] w, int i) {
        Vec3d v = new Vec3d(Double.parseDouble(w[i]), Double.parseDouble(w[i + 1]), Double.parseDouble(w[i + 2]));
        return Rooms.is(viewer.getWorld()) ? Rooms.at(Rooms.plotAt(viewer.getX()), Rooms.strip(viewer.getZ()), v.x, v.y, v.z) : v;
    }

    /** Does one line and says how many ticks to wait before the next. */
    private static int run(MinecraftServer server, String[] w) {
        ServerWorld world = viewer.getServerWorld();
        Dreamrift.LOG.info("GALLERY " + String.join(" ", w));
        switch (w[0]) {
            case "sleep" -> {
                // to one's own dream, with a nightmare already solved, so that there is light under the bed
                viewer.changeGameMode(GameMode.SURVIVAL);
                server.getOverworld().getGameRules().get(GameRules.DO_MOB_SPAWNING).set(false, server);
                server.getOverworld().getGameRules().get(GameRules.DO_WEATHER_CYCLE).set(false, server);
                server.getOverworld().setTimeOfDay(15000L + 24000L * (w.length > 1 ? Integer.parseInt(w[1]) : 0));
                viewer.getInventory().clear();
                // a bed of one's own by which to lie down: the dream has the same
                BlockPos foot = viewer.getBlockPos().east(2), head = foot.north();
                for (BlockPos q : new BlockPos[]{foot, head}) {
                    server.getOverworld().setBlockState(q, net.minecraft.block.Blocks.LIGHT_BLUE_BED.getDefaultState().with(net.minecraft.block.BedBlock.FACING, net.minecraft.util.math.Direction.NORTH)
                        .with(net.minecraft.block.BedBlock.PART, q == foot ? net.minecraft.block.enums.BedPart.FOOT : net.minecraft.block.enums.BedPart.HEAD));
                }
                server.getOverworld().setBlockState(head.north(), com.windykindy49.dreamrift.registry.ModBlocks.DREAMER_HEADBOARD.getDefaultState());
                Dreamer d = DreamerState.of(viewer);
                if (d.count("nightmares_solved") == 0) {
                    d.bump("nightmares_solved", 1);
                }
                viewer.setSleepingPosition(head);
                Dreamrift.LOG.info("GALLERY asleep " + SleepManager.fallAsleep(viewer, true) + " nightmare '" + d.nightmare + "'");
                if (!d.nightmare.isEmpty()) {
                    com.windykindy49.dreamrift.core.Nightmares.shutOut(viewer, d);
                }
                return 80;
            }
            case "tobed" -> {
                // to the foot of the bed of the dream, looking at it
                BlockPos o = DreamWorld.origin(SleepManager.plotOf(DreamerState.of(viewer)));
                double back = w.length > 1 ? Double.parseDouble(w[1]) : 3.0;
                Entity light = null;
                for (Entity e : world.iterateEntities()) {
                    if (e.getType() == BedEntities.UNDERLIGHT) {
                        light = e;
                    }
                }
                Dreamrift.LOG.info("GALLERY light under the bed: " + light + " open " + Bed.open(DreamerState.of(viewer)));
                Vec3d m = light == null ? Vec3d.ofBottomCenter(o) : light.getPos();
                float yaw = w.length > 2 ? Float.parseFloat(w[2]) : 90.0F;
                Vec3d out = Vec3d.fromPolar(0.0F, yaw).multiply(-back);
                viewer.teleport(world, m.x + out.x, m.y, m.z + out.z, yaw, w.length > 3 ? Float.parseFloat(w[3]) : 25.0F);
                return 30;
            }
            case "crawl" -> {
                // crawl [ticks] [free]: the next line waits till one is in the room; with "free" it does not
                boolean goes = Rooms.crawl(viewer, SleepManager.plotOf(DreamerState.of(viewer)));
                Dreamrift.LOG.info("GALLERY crawls: " + goes);
                enters = goes && w.length < 3;
                return w.length > 1 ? Integer.parseInt(w[1]) : 160;
            }
            case "wake" -> {
                SleepManager.wake(viewer, SleepManager.Wake.valueOf(w[1]), 0.0F, null);
                return 60;
            }
            case "phase" -> {
                night().set(NightRun.Phase.valueOf(w[1]), Integer.parseInt(w[2]), Float.parseFloat(w[3]));
                return w.length > 4 ? Integer.parseInt(w[4]) : 40;
            }
            // the same, and it stays so
            case "freeze" -> {
                frozen = w.length > 3 ? w : null;
                return w.length > 4 ? Integer.parseInt(w[4]) : 40;
            }
            case "night" -> {
                night().setNight(Integer.parseInt(w[1]));
                return 10;
            }
            // before one goes in: how many nights have been watched through already
            case "story" -> {
                int n = Integer.parseInt(w[1]);
                DreamerState.of(viewer).counters.put("bed_nights", n);
                DreamerState.of(viewer).memory.putInt("bed_story", Math.min(NightRun.TOLD, n));
                DreamerState.of(viewer).memory.remove("bogey");
                return 2;
            }
            // lamps 1 0 1 1: which of the four lights of the seventh night burn
            case "lamps" -> {
                DreamerState.of(viewer).memory.putString("bogey", "with");
                for (int i = 0; i < com.windykindy49.dreamrift.bed.night.Bogeyman.LAMPS; i++) {
                    night().bogeyman.set(i, w[1 + i].equals("1"), null);
                }
                return 30;
            }
            // bogey <stage 0-3> x y z yaw <does 0-5> <drawn 0-7>: he, standing where he is put, and doing one thing as long as he is there
            case "bogey" -> {
                Vec3d p = at(w, 2);
                // (he of the night itself is not to come as well)
                DreamerState.of(viewer).memory.putString("bogey", "with");
                if (night().bogeyman.him() != null) {
                    night().bogeyman.him().discard();
                }
                com.windykindy49.dreamrift.bed.entity.BogeyEntity b = new com.windykindy49.dreamrift.bed.entity.BogeyEntity(BedEntities.BOGEY, world);
                float yaw = Float.parseFloat(w[5]);
                b.refreshPositionAndAngles(p.x, p.y, p.z, yaw, 0.0F);
                b.bodyYaw = b.headYaw = yaw;
                b.at(Integer.parseInt(w[1]));
                b.poses(w.length > 6 ? Integer.parseInt(w[6]) : 0, w.length > 7 ? Integer.parseInt(w[7]) : 0);
                b.setAiDisabled(true);
                world.spawnEntity(b);
                MADE.add(b);
                return 5;
            }
            // sitter <how 0 sits, 1 is up, 2 lies> x y z yaw [what he wears, as bits]
            case "sitter" -> {
                Vec3d p = at(w, 2);
                com.windykindy49.dreamrift.bed.entity.SitterEntity b = new com.windykindy49.dreamrift.bed.entity.SitterEntity(BedEntities.SITTER, world);
                float yaw = Float.parseFloat(w[5]);
                b.refreshPositionAndAngles(p.x, p.y, p.z, yaw, 0.0F);
                b.bodyYaw = b.headYaw = yaw;
                b.wear(w.length > 6 ? Integer.parseInt(w[6]) : com.windykindy49.dreamrift.bed.entity.SitterEntity.ALL);
                b.poses(Integer.parseInt(w[1]));
                b.setAiDisabled(true);
                world.spawnEntity(b);
                MADE.add(b);
                return 5;
            }
            case "choice" -> {
                com.windykindy49.dreamrift.bed.BedNet.choice(viewer, Integer.parseInt(w[1]), w.length > 2 && w[2].equals("plays"));
                return 20;
            }
            case "to" -> {
                Vec3d p = at(w, 1);
                viewer.stopRiding();
                viewer.changeGameMode(GameMode.SPECTATOR);
                viewer.teleport(world, p.x, p.y - viewer.getStandingEyeHeight(), p.z, Float.parseFloat(w[4]), Float.parseFloat(w[5]));
                viewer.setNoGravity(true);
                stands = viewer.getPos();
                return w.length > 6 ? Integer.parseInt(w[6]) : 30;
            }
            case "stand" -> {
                Vec3d p = at(w, 1);
                viewer.changeGameMode(GameMode.CREATIVE);
                viewer.setNoGravity(false);
                viewer.teleport(world, p.x, p.y, p.z, Float.parseFloat(w[4]), Float.parseFloat(w[5]));
                return w.length > 6 ? Integer.parseInt(w[6]) : 30;
            }
            case "mode" -> {
                viewer.changeGameMode(GameMode.byName(w[1]));
                return 5;
            }
            // talks <id>: from now on the nearest of a kind is spoken to while a picture is taken; "talks" alone: no more
            case "talks" -> {
                talker = w.length < 2 ? null : world.getEntitiesByType(net.minecraft.registry.Registries.ENTITY_TYPE.get(com.windykindy49.dreamrift.Dreamrift.id(w[1])), e -> true).stream().min(java.util.Comparator.comparingDouble(e -> e.squaredDistanceTo(viewer))).orElse(null);
                return 2;
            }
            case "touch" -> {
                // the one who looks touches the nearest of a kind, with what they hold, as a player does
                net.minecraft.entity.EntityType<?> kind = net.minecraft.registry.Registries.ENTITY_TYPE.get(com.windykindy49.dreamrift.Dreamrift.id(w[1]));
                net.minecraft.entity.Entity near = world.getEntitiesByType(kind, e -> true).stream().min(java.util.Comparator.comparingDouble(e -> e.squaredDistanceTo(viewer))).orElse(null);
                Dreamrift.LOG.info("GALLERY touches " + near + ": " + (near == null ? null : viewer.interact(near, Hand.MAIN_HAND)));
                return 3;
            }
            // where <what it is about>: where the one who looks is, by the server and by their own game, for the ways one gets about by
            case "where" -> {
                Vec3d l = Rooms.is(world) ? Rooms.local(viewer.getPos()) : viewer.getPos();
                com.windykindy49.dreamrift.bed.entity.BogeyEntity b = com.windykindy49.dreamrift.bed.entity.BogeyEntity.here(world);
                Dreamrift.LOG.info(String.format(java.util.Locale.ROOT, "GALLERY where %s: %.2f %.2f %.2f high %.2f on the ground %s rides %s climbs %s pin %s drawn %s health %.1f; the client: %s", w[1], l.x, l.y, l.z, viewer.getHeight(), viewer.isOnGround(),
                    viewer.getVehicle() == null ? "nothing" : viewer.getVehicle().getType().getUntranslatedName(), viewer.isClimbing(), com.windykindy49.dreamrift.bed.entity.HookEntity.of(viewer) != null, b == null ? "-" : b.drawn(), viewer.getHealth(), seen));
                return 1;
            }
            // a hamster that lets itself be ridden, with something in its cheeks
            case "tame" -> {
                Vec3d p = at(w, 1);
                com.windykindy49.dreamrift.bed.entity.HamsterEntity h = new com.windykindy49.dreamrift.bed.entity.HamsterEntity(BedEntities.HAMSTER, world);
                h.refreshPositionAndAngles(p.x, p.y, p.z, Float.parseFloat(w[4]), 0.0F);
                h.bodyYaw = h.headYaw = h.getYaw();
                h.trust(com.windykindy49.dreamrift.bed.entity.HamsterEntity.SEEDS);
                h.cheeks().setStack(0, stack("bed_button*7"));
                h.cheeks().setStack(1, stack("bed_marble*3"));
                h.cheeks().setStack(4, stack("bed_flashlight"));
                h.setPersistent();
                world.spawnEntity(h);
                MADE.add(h);
                return 5;
            }
            case "shot" -> {
                want = w[1];
                return 2;
            }
            case "client" -> {
                asked = java.util.Arrays.copyOfRange(w, 1, w.length);
                return 2;
            }
            case "book" -> {
                // the dream book, with the whole of the chapter known; with "some": only what one knows after the first night; with "all": every chapter beside the way
                for (String e : com.windykindy49.dreamrift.core.Sonnik.ENTRIES) {
                    if (w.length > 1 && w[1].equals("all") && com.windykindy49.dreamrift.core.Sonnik.APART.test(e) || e.startsWith("bed_") && (w.length < 2 || List.of("bed_light", "bed_room", "bed_night", "bed_shoebox", "bed_carpet", "bed_finds", "bed_dust").contains(e))) {
                        DreamerState.of(viewer).known.add("entry." + e);
                    }
                }
                viewer.setStackInHand(Hand.MAIN_HAND, new ItemStack(com.windykindy49.dreamrift.registry.ModItems.SONNIK));
                viewer.getMainHandStack().use(world, viewer, Hand.MAIN_HAND);
                return 20;
            }
            case "hold" -> {
                viewer.setStackInHand(Hand.MAIN_HAND, stack(w[1]));
                viewer.setStackInHand(Hand.OFF_HAND, w.length > 2 ? stack(w[2]) : ItemStack.EMPTY);
                return 12;
            }
            case "wait" -> {
                return Integer.parseInt(w[1]);
            }
            // the same by the clock on the wall: a server that is behind runs through its ticks, and the client has not seen half of them
            case "seconds" -> {
                clock = System.nanoTime() + Long.parseLong(w[1]) * 1000000000L;
                return 1;
            }
            case "car" -> {
                night().child.car();
                return 1;
            }
            case "spawn" -> {
                // spawn <type> x y z yaw [up]: a creature of the room that stands still; "up" as in the dark
                Vec3d p = at(w, 2);
                EntityType<?> type = Registries.ENTITY_TYPE.get(new Identifier(Dreamrift.ID, w[1]));
                Entity e = type.create(world);
                float yaw = w.length > 5 ? Float.parseFloat(w[5]) : 0.0F;
                e.refreshPositionAndAngles(p.x, p.y, p.z, yaw, 0.0F);
                if (e instanceof MobEntity m) {
                    m.bodyYaw = m.headYaw = yaw;
                    m.setPersistent();
                    if (w.length > 6 && w[6].equals("still")) {
                        m.setAiDisabled(true);
                    }
                }
                world.spawnEntity(e);
                MADE.add(e);
                return 5;
            }
            case "clear" -> {
                MADE.forEach(Entity::discard);
                MADE.clear();
                return 5;
            }
            case "foes" -> {
                night().foes.clear();
                return 5;
            }
            case "cmd" -> {
                server.getCommandManager().executeWithPrefix(viewer.getCommandSource().withLevel(4).withSilent(), String.join(" ", java.util.Arrays.copyOfRange(w, 1, w.length)));
                return 5;
            }
            case "scene" -> {
                return DevBedScenes.run(w[1], w, viewer, MADE);
            }
            // visit <THEME> <DREAD> <seed>: into the room of another child; read <1-3>: into a book; away <what> ...: what is to happen there
            case "visit", "read", "away" -> {
                till = com.windykindy49.dreamrift.bed.other.DevShots5.run(w, viewer);
                return 1;
            }
            case "list" -> {
                int n = 0;
                for (Entity e : world.iterateEntities()) {
                    if (e instanceof Foe f) {
                        Dreamrift.LOG.info("GALLERY foe " + f.getType() + " at " + Rooms.local(f.getPos()) + " thing " + f.thing());
                        n++;
                    }
                }
                Dreamrift.LOG.info("GALLERY foes " + n);
                return 1;
            }
            default -> throw new IllegalArgumentException(w[0]);
        }
    }

    static ItemStack stack(String s) {
        String[] p = s.split("\\*");
        ItemStack st = new ItemStack(Registries.ITEM.get(new Identifier(p[0].contains(":") ? p[0] : Dreamrift.ID + ":" + p[0])), p.length > 1 ? Integer.parseInt(p[1]) : 1);
        if (p[0].equals("bed_flashlight")) {
            st.getOrCreateNbt().putInt("charge", 2400);
            st.getNbt().putBoolean("on", true);
        }
        if (p[0].equals("bed_water_pistol")) {
            st.getOrCreateNbt().putInt("water", 60);
        }
        return st;
    }
}
