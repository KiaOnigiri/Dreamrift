package com.windykindy49.dreamrift.hotel;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.ScreenshotRecorder;

/** The one who holds the camera of {@link DevHotelShots}. Never shipped. */
public final class DevHotelCamera {
    private static boolean closed;
    private static int stuck;

    private DevHotelCamera() {
    }

    public static void tick(MinecraftClient client) {
        String want = DevHotelShots.want;
        if (want == null) {
            closed = false;
            stuck = 0;
            return;
        }
        // not before the one who looks is where the stage has put them, and all of it is there and drawn, however slow the machine is
        net.minecraft.server.network.ServerPlayerEntity put = DevHotelShots.viewer;
        if (put != null && client.player.squaredDistanceTo(put.getX(), put.getY(), put.getZ()) > 4.0 && ++stuck < 300) {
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
        client.options.hudHidden = !DevHotelShots.hud;
        client.options.setPerspective(DevHotelShots.back ? Perspective.THIRD_PERSON_FRONT : Perspective.FIRST_PERSON);
        if (!DevHotelShots.hud && client.currentScreen != null && !closed) {
            client.setScreen(null);
            closed = true;
        }
        if (DevHotelShots.patience-- <= 0) {
            ScreenshotRecorder.saveScreenshot(client.runDirectory, want + ".png", client.getFramebuffer(), text -> { });
            DevHotelShots.want = null;
        }
    }
}
