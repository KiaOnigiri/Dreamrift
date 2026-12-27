package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.client.sound.DreamAir;
import com.windykindy49.dreamrift.client.seam.Seam;
import com.windykindy49.dreamrift.client.sound.DreamScore;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.ScreenshotRecorder;

/** The one who holds the camera of {@link DevHotelShots}. Never shipped. */
public final class DevHotelCamera {
    private static boolean closed, listening;
    private static int stuck, ticks;
    /** How many pictures the game has drawn by itself, and how many it had when the last of what is wanted fell into place: a slow machine lives through ten ticks between two of them. */
    private static int drawn = -1, since;
    private static String air = "";

    private DevHotelCamera() {
    }

    /** What is heard is written down (with a sound system that has somewhere to play, if only into nothing: ALSOFT_DRIVERS=null, VOL=1.0). */
    private static void listen(MinecraftClient client) {
        if (!listening) {
            listening = true;
            client.getSoundManager().registerListener((sound, set) -> Dreamrift.LOG.info("HEARD {} {}", DevHotelShots.now, sound.getId()));
        }
        if (++ticks % 10 == 0) {
            String now = DreamAir.ground() + " " + DreamAir.near() + ", " + (DreamScore.playing() == null ? "rest" : DreamScore.playing().getId().getPath());
            if (!now.equals(air)) {
                air = now;
                Dreamrift.LOG.info("AIR {} {}", DevHotelShots.now, now);
            }
        }
    }

    private static java.lang.reflect.Field cloth;

    /** Whether a curtain, a sheet or the dark is over the eyes. */
    private static boolean clothed() {
        try {
            if (cloth == null) {
                cloth = Class.forName("com.windykindy49.dreamrift.hotel.client.HotelEyes").getDeclaredField("cloth");
                cloth.setAccessible(true);
            }
            return cloth.getInt(null) >= 0;
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }

    public static void tick(MinecraftClient client) {
        if (drawn < 0) {
            drawn = 0;
            net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.LAST.register(c -> drawn++);
        }
        listen(client);
        net.minecraft.server.network.ServerPlayerEntity set = DevHotelShots.viewer;
        DevHotelShots.open = set != null && client.world.getRegistryKey() == set.getWorld().getRegistryKey() && client.player.squaredDistanceTo(set.getX(), set.getY(), set.getZ()) < 4.0
            && client.worldRenderer.isTerrainRenderComplete() && !Seam.busy() && !clothed();
        String want = DevHotelShots.want;
        if (want == null) {
            closed = false;
            stuck = 0;
            since = -1;
            return;
        }
        // not before the one who looks is where the stage has put them, and all of it is there and drawn, however slow the machine is
        net.minecraft.server.network.ServerPlayerEntity put = DevHotelShots.viewer;
        if (put != null && (client.world.getRegistryKey() != put.getWorld().getRegistryKey() || client.player.squaredDistanceTo(put.getX(), put.getY(), put.getZ()) > 4.0) && ++stuck < 300) {
            return;
        }
        int cx = client.player.getBlockX() >> 4, cz = client.player.getBlockZ() >> 4;
        if ((!client.world.getChunkManager().isChunkLoaded(cx, cz) || !client.world.getChunkManager().isChunkLoaded(cx, cz + 1) || !client.worldRenderer.isTerrainRenderComplete()) && ++stuck < 500) {
            return;
        }
        net.minecraft.util.math.Vec3d aim = DevHotelShots.aim;
        if (aim != null) {
            net.minecraft.util.math.Vec3d d = aim.subtract(client.player.getEyePos());
            client.player.setYaw((float)Math.toDegrees(Math.atan2(-d.x, d.z)));
            client.player.setPitch((float)-Math.toDegrees(Math.atan2(d.y, d.horizontalLength())));
        }
        // (what is left of the way here has gone from before the eyes, unless that is what is wanted)
        if (!want.startsWith("h_") && !want.equals("y_matron_finds") && (Seam.busy() || clothed()) && ++stuck < 600) {
            return;
        }
        client.options.hudHidden = !DevHotelShots.hud;
        client.options.setPerspective(DevHotelShots.back ? Perspective.THIRD_PERSON_FRONT : Perspective.FIRST_PERSON);
        if (!DevHotelShots.hud && client.currentScreen != null && !closed) {
            client.setScreen(null);
            closed = true;
        }
        if (since < 0) {
            since = drawn;
        }
        if (DevHotelShots.patience-- <= 0 && drawn - since >= 3) {
            ScreenshotRecorder.saveScreenshot(client.runDirectory, want + ".png", client.getFramebuffer(), text -> { });
            DevHotelShots.want = null;
            if (client.currentScreen != null && client.currentScreen.shouldPause()) {
                client.setScreen(null);                                          // (a game that stands still will not say what comes next)
            }
        }
    }
}
