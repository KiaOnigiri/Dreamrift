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
    /** What is done, for how many ticks it is looked at, and whether pictures are taken. */
    private record Scene(String name, int lasts, boolean shot, Consumer<ServerPlayerEntity> act) {
    }

    private static final BlockPos HOME = new BlockPos(200, 120, 200);
    private static final List<Scene> SCENES = new ArrayList<>();
    private static int inWorld, at = -1, ticks, frames, shotAt = -1, number;
    private static boolean over;
    private static volatile boolean done;

    private DevSeam() {
    }

    static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(DevSeam::tick);
        WorldRenderEvents.END.register(c -> frames++);
        SCENES.add(new Scene("0_home", 60, false, DevSeam::home));
        SCENES.add(new Scene("1_sleep", 230, true, DevSeam::sleep));
        SCENES.add(new Scene("1_wait", 40, false, v -> { }));
        SCENES.add(new Scene("2_wake", 150, true, SleepManager::tryWake));
        SCENES.add(new Scene("3_sleep", 230, false, DevSeam::sleep));
        SCENES.add(new Scene("4_fall", 130, true, v -> {
            BlockPos o = DreamWorld.origin(DreamerState.of(v).plot);
            v.teleport(v.getServerWorld(), o.getX() + 13.5, 76.0, o.getZ() + 11.5, -35.0F, 24.0F);
        }));
        SCENES.add(new Scene("5_sleep", 230, false, DevSeam::sleep));
        SCENES.add(new Scene("6_rift", 160, true, v -> com.windykindy49.dreamrift.plane.Plane.enter(v, DreamerState.of(v))));
        SCENES.add(new Scene("7_struck", 80, true, v -> SleepManager.wake(v, SleepManager.Wake.DAMAGE, 1.0F, v.getDamageSources().generic())));
        // slowly, a picture for every tick, so that they can be put together into a film: -Ddreamrift.seam.film=<ms for a tick>, and the same for the pace of the server
        int film = Integer.getInteger("dreamrift.seam.film", 0);
        if (film > 0) {
            ClientTickEvents.START_CLIENT_TICK.register(client -> slow(client, film));
        }
        // (only some of them: the beginnings of their names, with commas between)
        String only = System.getProperty("dreamrift.seam.only", "");
        SCENES.removeIf(s -> !only.isEmpty() && java.util.Arrays.stream(only.split(",")).noneMatch(s.name::startsWith));
    }

    private static boolean slowed;

    private static void slow(MinecraftClient client, int ms) {
        if (slowed) {
            return;
        }
        slowed = true;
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

    private static void home(ServerPlayerEntity v) {
        ServerWorld over = v.getServer().getOverworld();
        over.setTimeOfDay(14500L);
        over.getGameRules().get(net.minecraft.world.GameRules.DO_DAYLIGHT_CYCLE).set(false, v.getServer());
        over.getGameRules().get(net.minecraft.world.GameRules.DO_MOB_SPAWNING).set(false, v.getServer());
        DevWonders.home(over, HOME);
        over.setBlockState(HOME.north(), ModBlocks.DREAMER_HEADBOARD.getDefaultState().with(net.minecraft.state.property.Properties.HORIZONTAL_FACING, Direction.SOUTH));
        // something to be seen through the door from the pillow
        for (int y = 0; y < 5; y++) {
            over.setBlockState(HOME.add(2, y, 9), Blocks.OAK_LOG.getDefaultState());
        }
        for (BlockPos q : BlockPos.iterate(HOME.add(0, 3, 7), HOME.add(4, 6, 11))) {
            if (over.getBlockState(q).isAir()) {
                over.setBlockState(q, Blocks.OAK_LEAVES.getDefaultState().with(net.minecraft.state.property.Properties.PERSISTENT, true));
            }
        }
        for (int k = -3; k <= 3; k++) {
            over.setBlockState(HOME.add(k, 0, 6 + (k & 1)), (k % 2 == 0 ? Blocks.POPPY : Blocks.OXEYE_DAISY).getDefaultState());
        }
        v.changeGameMode(GameMode.SURVIVAL);
        v.teleport(over, HOME.getX() + 1.5, HOME.getY(), HOME.getZ() + 0.5, 0.0F, 0.0F);
        Dreamer d = DreamerState.of(v);
        d.awakened = true;
        Visits.Place place = new Visits.Place();
        place.x = HOME.getX();
        place.y = HOME.getY();
        place.z = HOME.getZ() + 9;
        place.count = 50.0F;
        place.snapshot = Snapshot.capture(over, HOME.south(9), Visits.RADIUS, 4, 8);
        d.places.put(place.key(), place);
    }

    private static void sleep(ServerPlayerEntity v) {
        v.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
        v.setHealth(20.0F);
        v.trySleep(HOME).ifLeft(why -> Dreamrift.LOG.info("SEAM does not lie down: " + why));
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
        if (!done) {
            return;
        }
        ticks++;
        Scene s = SCENES.get(at);
        if (s.shot) {
            Vec3d eye = client.gameRenderer.getCamera().getPos();
            String name = String.format(java.util.Locale.ROOT, "s_%s_%03d", s.name, ticks);
            Dreamrift.LOG.info(String.format(java.util.Locale.ROOT, "SEAM %s: %s screen %s eye %.2f %.2f %.2f frame %d", name, Seam.state(), client.currentScreen == null ? "-" : client.currentScreen.getClass().getSimpleName(), eye.x, eye.y, eye.z, frames));
            if (ticks - shotAt >= Integer.getInteger("dreamrift.seam.each", 4)) {
                shotAt = ticks;
                number++;
                ScreenshotRecorder.saveScreenshot(client.runDirectory, name + ".png", client.getFramebuffer(), text -> { });
            }
        }
    }
}
