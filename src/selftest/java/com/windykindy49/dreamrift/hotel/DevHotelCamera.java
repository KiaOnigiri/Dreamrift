package com.windykindy49.dreamrift.hotel;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.ScreenshotRecorder;

/** The one who holds the camera of {@link DevHotelShots}. Never shipped. */
public final class DevHotelCamera {
    private static boolean closed;

    private DevHotelCamera() {
    }

    public static void tick(MinecraftClient client) {
        String want = DevHotelShots.want;
        if (want == null) {
            closed = false;
            return;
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
