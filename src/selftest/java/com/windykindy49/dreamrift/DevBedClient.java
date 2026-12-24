package com.windykindy49.dreamrift;

import com.windykindy49.dreamrift.bed.client.AlbumScreen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.util.Hand;

/** The client's part of {@link DevBedShots}: takes the pictures it is asked for, once all that is to be seen has been laid. Never shipped. */
final class DevBedClient {
    private static int ready;
    private static long drawn;

    private DevBedClient() {
    }

    static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) {
                return;
            }
            String[] ask = DevBedShots.asked;
            if (ask != null) {
                try {
                    does(client, ask);
                } catch (RuntimeException e) {
                    Dreamrift.LOG.error("GALLERY client failed", e);
                }
                DevBedShots.asked = null;
            }
            String want = DevBedShots.want;
            if (want == null) {
                ready = 0;
                return;
            }
            // when there is nothing left to be laid out, and it has been so for a few ticks
            ready = client.worldRenderer.isTerrainRenderComplete() ? ready + 1 : Math.max(0, ready - 1);
            if (ready >= 8 || ++drawn % 900 == 0) {
                ScreenshotRecorder.saveScreenshot(client.runDirectory, want + ".png", client.getFramebuffer(), text -> { });
                Dreamrift.LOG.info("GALLERY shot " + want + " fps " + client.getCurrentFps());
                ready = 0;
                DevBedShots.want = null;
            }
        });
    }

    private static void does(MinecraftClient client, String[] w) {
        switch (w[0]) {
            case "first" -> client.options.setPerspective(Perspective.FIRST_PERSON);
            case "back" -> client.options.setPerspective(Perspective.THIRD_PERSON_BACK);
            case "front" -> client.options.setPerspective(Perspective.THIRD_PERSON_FRONT);
            case "hud" -> client.options.hudHidden = !Boolean.parseBoolean(w[1]);
            case "fov" -> client.options.getFov().setValue(Integer.parseInt(w[1]));
            case "sneak" -> client.options.sneakKey.setPressed(Boolean.parseBoolean(w[1]));
            case "use" -> client.options.useKey.setPressed(Boolean.parseBoolean(w[1]));
            case "forward" -> client.options.forwardKey.setPressed(Boolean.parseBoolean(w[1]));
            case "scale" -> {
                client.options.getGuiScale().setValue(Integer.parseInt(w[1]));
                client.onResolutionChanged();
            }
            case "lang" -> {
                client.options.language = w[1];
                client.getLanguageManager().setLanguage(w[1]);
                client.reloadResources();
            }
            case "album" -> {
                AlbumScreen s = new AlbumScreen(Hand.MAIN_HAND, Integer.parseInt(w[1]));
                client.setScreen(s);
                s.show(w.length > 2 && w[2].equals("somebody") ? DevBedScenes.somebody(5) : DevBedScenes.landscape(), 5, 1);
            }
            case "inventory" -> client.setScreen(new net.minecraft.client.gui.screen.ingame.InventoryScreen(client.player));
            case "close" -> client.setScreen(null);
            case "gamma" -> client.options.getGamma().setValue(Double.parseDouble(w[1]));
            default -> throw new IllegalArgumentException(w[0]);
        }
    }
}
