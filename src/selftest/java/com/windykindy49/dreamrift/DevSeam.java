package com.windykindy49.dreamrift;

import com.windykindy49.dreamrift.client.seam.Seam;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Snapshot;
import com.windykindy49.dreamrift.core.Visits;
import com.windykindy49.dreamrift.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

/** Falling asleep, waking, falling out of a dream and going through a rift, frame after frame, as the one who plays sees it (-Ddreamrift.seam.shots=1). Never shipped. */
final class DevSeam {
    /** What is done, for how many ticks it is looked at, whether pictures are taken, and what has to have come about before the ticks are counted. */
    private record Scene(String name, int lasts, boolean shot, Consumer<ServerPlayerEntity> act, java.util.function.Predicate<ServerPlayerEntity> when) {
        Scene(String name, int lasts, boolean shot, Consumer<ServerPlayerEntity> act) {
            this(name, lasts, shot, act, v -> true);
        }
    }

    private static final BlockPos HOME = DevHome.HOME;
    private static final List<Scene> SCENES = new ArrayList<>();
    private static int inWorld, at = -1, ticks, frames, shotAt = -1, number, late;
    private static boolean over;
    private static volatile boolean done;

    private DevSeam() {
    }

    static void add(String name, int lasts, boolean shot, Consumer<ServerPlayerEntity> act) {
        SCENES.add(new Scene(name, lasts, shot, act));
    }

    static void add(String name, int lasts, Consumer<ServerPlayerEntity> act, java.util.function.Predicate<ServerPlayerEntity> when) {
        SCENES.add(new Scene(name, lasts, false, act, when));
    }

    static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(DevSeam::tick);
        WorldRenderEvents.END.register(c -> frames++);
        if (Boolean.getBoolean("dreamrift.seam.frames")) {
            WorldRenderEvents.START.register(c -> frame(c.tickDelta()));
        }
        if (System.getProperty("dreamrift.seam.bed") != null) {
            DevBedSeam.scenes();
            film();
            return;
        }
        if (System.getProperty("dreamrift.seam.greats") != null) {
            SCENES.add(new Scene("0_home", 60, false, DevHome::home));
            DevGreats.scenes();
            film();
            keep(System.getProperty("dreamrift.seam.only", ""));
            return;
        }
        SCENES.add(new Scene("0_home", 60, false, DevHome::home));
        SCENES.add(new Scene("1_sleep", 230, true, DevHome::sleep));
        SCENES.add(new Scene("1_wait", 40, false, v -> { }));
        SCENES.add(new Scene("2_wake", 150, true, SleepManager::tryWake));
        SCENES.add(new Scene("3_sleep", 230, false, DevHome::sleep));
        SCENES.add(new Scene("4_fall", 130, true, v -> {
            BlockPos o = DreamWorld.origin(DreamerState.of(v).plot);
            v.teleport(v.getServerWorld(), o.getX() + 13.5, 76.0, o.getZ() + 11.5, -35.0F, 24.0F);
        }));
        SCENES.add(new Scene("5_sleep", 230, false, DevHome::sleep));
        SCENES.add(new Scene("6_rift", 160, true, v -> com.windykindy49.dreamrift.plane.Plane.enter(v, DreamerState.of(v))));
        SCENES.add(new Scene("7_struck", 80, true, v -> SleepManager.wake(v, SleepManager.Wake.DAMAGE, 1.0F, v.getDamageSources().generic())));
        // somebody else's body in the bed, and three more beside it on the floor: their eyes are closed, whatever skin they wear
        SCENES.add(new Scene("8_body", 40, true, v -> body(v, true, 0)));
        SCENES.add(new Scene("8_more", 40, true, v -> {
            for (int k = 1; k <= 3; k++) {
                body(v, false, k);
            }
            v.teleport(v.getServerWorld(), HOME.getX() - 1.5, HOME.getY(), HOME.getZ() + 0.9, 0.0F, 62.0F);
        }));
        film();
        // rain about the one who sleeps, with every pitch in it, to hear by what is left of it how far the hearing has sunk: -Ddreamrift.seam.hear=true
        if (Boolean.getBoolean("dreamrift.seam.hear")) {
            ClientTickEvents.END_CLIENT_TICK.register(client -> {
                if (client.player != null && client.world != null && ++drops % 20 == 0) {
                    client.world.playSound(client.player.getX(), client.player.getY() + 1.0, client.player.getZ() + 1.0, com.windykindy49.dreamrift.hotel.HotelSounds.RAIN, net.minecraft.sound.SoundCategory.WEATHER, 0.25F, 1.0F, false);
                }
            });
        }
        // (only some of them: the beginnings of their names, with commas between; the hotel's, which begin with an h, are shown when they are asked for)
        com.windykindy49.dreamrift.hotel.HotelSeams.scenes((name, lasts, shot, act, when) -> SCENES.add(new Scene(name, lasts, shot, act, when)), HOME, DevHome::sleep);
        String only = System.getProperty("dreamrift.seam.only", "");
        SCENES.removeIf(s -> only.isEmpty() ? s.name.startsWith("h") : java.util.Arrays.stream(only.split(",")).noneMatch(s.name::startsWith));
        // (some may be gone through without a picture)
        String quiet = System.getProperty("dreamrift.seam.quiet", "-");
        SCENES.replaceAll(s -> java.util.Arrays.stream(quiet.split(",")).anyMatch(s.name::startsWith) ? new Scene(s.name, s.lasts, false, s.act) : s);
    }

    /** Only those that are asked for are shown; the others, which lead there, are gone through without a picture. */
    private static void keep(String only) {
        if (!only.isEmpty()) {
            SCENES.replaceAll(s -> java.util.Arrays.stream(only.split(",")).anyMatch(s.name::startsWith) ? s : new Scene(s.name, s.lasts, false, s.act, s.when));
        }
    }

    private static void body(ServerPlayerEntity v, boolean inBed, int k) {
        ServerWorld w = v.getServerWorld();
        // (nobody owns it, and it would be gone in a tick: here it stays)
        com.windykindy49.dreamrift.entity.SleepingBodyEntity body = new com.windykindy49.dreamrift.entity.SleepingBodyEntity(com.windykindy49.dreamrift.registry.ModEntities.SLEEPING_BODY, w) {
            @Override
            public void tick() {
            }
        };
        body.setOwner(new java.util.UUID(5L, 71L * k + 3L), "Sleeper" + k);
        body.setInBed(inBed);
        body.refreshPositionAndAngles(inBed ? HOME.getX() + 0.5 : HOME.getX() - 2.4 + k * 0.9, HOME.getY() + (inBed ? 0.5625 : 0.0), inBed ? HOME.getZ() + 0.5 : HOME.getZ() + 2.4, 180.0F, 0.0F);
        w.spawnEntity(body);
        v.changeGameMode(GameMode.CREATIVE);
        v.teleport(w, HOME.getX() + 1.35, HOME.getY() + 0.1, HOME.getZ() + 0.75, 105.0F, 52.0F);
    }

    private static int drops;
    /** The name of the picture that is being drawn, if it is wanted. */
    private static String drawn;

    /** Every picture that is drawn of what is looked at, with the moment it is of in its name, in thousandths of a tick: -Ddreamrift.seam.frames=true. */
    private static void frame(float delta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (drawn != null) {
            // (what stands there now is the picture before this one, whole, with all that lies over the world)
            number++;
            ScreenshotRecorder.saveScreenshot(client.runDirectory, drawn + ".png", client.getFramebuffer(), text -> { });
        }
        drawn = at >= 0 && at < SCENES.size() && SCENES.get(at).shot && done ? String.format(java.util.Locale.ROOT, "f_%s_%07d", SCENES.get(at).name, Math.round((ticks + delta) * 1000.0F)) : null;
    }

    /** Slowly, a picture for every tick, so that they can be put together into a film: -Ddreamrift.seam.film=<ms for a tick>, and the same for the pace of the server. What is not looked at goes by as fast as ever. */
    private static void film() {
        int film = Integer.getInteger("dreamrift.seam.film", 0);
        if (film > 0) {
            ClientTickEvents.START_CLIENT_TICK.register(client -> slow(client, at >= 0 && at < SCENES.size() && SCENES.get(at).shot ? film : 50));
        }
    }

    private static int slowed;

    private static void slow(MinecraftClient client, int ms) {
        if (slowed == ms) {
            return;
        }
        slowed = ms;
        System.setProperty("dreamrift.selftest.pace", String.valueOf(ms));
        try {
            for (java.lang.reflect.Field f : MinecraftClient.class.getDeclaredFields()) {
                if (f.getType() == net.minecraft.client.render.RenderTickCounter.class) {
                    f.setAccessible(true);
                    Object counter = f.get(client);
                    for (java.lang.reflect.Field g : counter.getClass().getDeclaredFields()) {
                        if (g.getType() == float.class && java.lang.reflect.Modifier.isFinal(g.getModifiers())) {
                            g.setAccessible(true);
                            g.setFloat(counter, ms);
                            Dreamrift.LOG.info("SEAM a tick lasts " + g.getFloat(counter) + " ms");
                        }
                    }
                }
            }
        } catch (ReflectiveOperationException e) {
            Dreamrift.LOG.error("SEAM the clock cannot be slowed", e);
        }
    }

    private static void tick(MinecraftClient client) {
        if (over) {
            return;
        }
        if (client.world == null || client.player == null) {
            if (client.currentScreen instanceof net.minecraft.client.gui.screen.BackupPromptScreen ask) {
                for (net.minecraft.client.gui.Element e : ask.children()) {
                    if (e instanceof net.minecraft.client.gui.widget.ButtonWidget button && button.getMessage().getContent() instanceof net.minecraft.text.TranslatableTextContent words && words.getKey().equals("selectWorld.backupJoinSkipButton")) {
                        button.onPress();
                        break;
                    }
                }
            }
            return;
        }
        if (at < 0 && ++inWorld < 40) {
            return;
        }
        if (at < 0 || ticks >= SCENES.get(at).lasts) {
            at++;
            ticks = 0;
            late = 0;
            shotAt = -1;
            if (at >= SCENES.size()) {
                over = true;
                Dreamrift.LOG.info("SEAM GALLERY DONE, " + number + " pictures");
                client.scheduleStop();
                return;
            }
            Scene s = SCENES.get(at);
            Dreamrift.LOG.info("SEAM GALLERY view " + s.name);
            MinecraftServer server = client.getServer();
            done = false;
            server.execute(() -> {
                try {
                    s.act.accept(server.getPlayerManager().getPlayerList().get(0));
                } catch (RuntimeException e) {
                    Dreamrift.LOG.error("SEAM " + s.name + " threw", e);
                }
                done = true;
            });
            return;
        }
        Scene s = SCENES.get(at);
        if (!done || ticks == 0 && ++late < 1200 && !s.when.test(client.getServer().getPlayerManager().getPlayerList().get(0))) {
            return;
        }
        ticks++;
        if (System.getProperty("dreamrift.seam.greats") != null) {
            DevGreats.camera(s.name, ticks);
        }
        if (s.shot) {
            Vec3d eye = client.gameRenderer.getCamera().getPos();
            String name = String.format(java.util.Locale.ROOT, "s_%s_%03d", s.name, ticks);
            Dreamrift.LOG.info(String.format(java.util.Locale.ROOT, "SEAM %s: %s screen %s eye %.2f %.2f %.2f frame %d %s", name, Seam.state() + (com.windykindy49.dreamrift.bed.client.Crawl.hides() ? " under the edge" : "") + " in " + client.world.getRegistryKey().getValue().getPath(),
                client.currentScreen == null ? "-" : client.currentScreen.getClass().getSimpleName(), eye.x, eye.y, eye.z, frames, client.getSoundManager().getDebugString()));
            if (!Boolean.getBoolean("dreamrift.seam.frames") && ticks - shotAt >= Integer.getInteger("dreamrift.seam.each", 4)) {
                shotAt = ticks;
                number++;
                ScreenshotRecorder.saveScreenshot(client.runDirectory, name + ".png", client.getFramebuffer(), text -> { });
            }
        }
    }
}
