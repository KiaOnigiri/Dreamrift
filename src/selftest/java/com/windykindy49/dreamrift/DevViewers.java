package com.windykindy49.dreamrift;

import com.windykindy49.dreamrift.compat.Views;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.util.ScreenshotRecorder;

/**
 * With one of the mods that show recipes beside this one: counts what it has been given of each kind, opens each kind in its screen
 * and takes a picture. Run with -Ddreamrift.selftest=viewers. Never shipped.
 */
public final class DevViewers {
    private static int ticks, step = -1, wait;
    private static String mod;

    private DevViewers() {
    }

    private static int count(Views.Kind kind) {
        return switch (mod) {
            case "emi" -> DevViewersEmi.count(kind);
            case "rei" -> DevViewersRei.count(kind);
            default -> DevViewersJei.count(kind);
        };
    }

    private static void open(Views.Kind kind) {
        switch (mod) {
            case "emi" -> DevViewersEmi.open(kind);
            case "rei" -> DevViewersRei.open(kind);
            default -> DevViewersJei.open(kind);
        }
    }

    public static void init() {
        mod = FabricLoader.getInstance().isModLoaded("emi") ? "emi" : FabricLoader.getInstance().isModLoaded("roughlyenoughitems") ? "rei" : FabricLoader.getInstance().isModLoaded("jei") ? "jei" : null;
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world == null || client.player == null) {
                if (client.currentScreen instanceof net.minecraft.client.gui.screen.BackupPromptScreen) {
                    Dreamrift.LOG.info("VIEWERS the game asks about experimental settings: it was not to");
                }
                return;
            }
            ticks++;
            if (ticks == 1) {
                Dreamrift.LOG.info("VIEWERS in the world, with " + mod + "; pairings of the forge here " + com.windykindy49.dreamrift.forge.Forge.combos().size() + "; on a server of one's own "
                    + client.isIntegratedServerRunning());
            }
            if (ticks == 60) {
                // (by now what a server sends to one who joins has come)
                Dreamrift.LOG.info("VIEWERS numbers set otherwise here: " + com.windykindy49.dreamrift.core.Numbers.changed() + "; the spool's bridge "
                    + com.windykindy49.dreamrift.item.PlaneTools.Spool.LONGEST + "; pairings " + com.windykindy49.dreamrift.forge.Forge.combos().size());
            }
            if (mod == null) {
                if (ticks == 100) {
                    ScreenshotRecorder.saveScreenshot(client.runDirectory, "viewer_none.png", client.getFramebuffer(), text -> { });
                    Dreamrift.LOG.info("GALLERY DONE (no mod that shows recipes is here)");
                }
                return;
            }
            // the mod gathers what to show in its own time after the world is joined
            if (ticks < 400 || wait-- > 0) {
                return;
            }
            try {
                if (step == -1) {
                    int all = 0;
                    StringBuilder said = new StringBuilder();
                    for (Views.Kind kind : Views.Kind.values()) {
                        int n = count(kind);
                        all += n;
                        said.append(' ').append(kind.key()).append('=').append(n);
                    }
                    Dreamrift.LOG.info("VIEWERS " + mod + " has " + all + " views:" + said + "; this mod gives " + Views.all(client.world.getRecipeManager()).size());
                } else if (step < Views.Kind.values().length) {
                    ScreenshotRecorder.saveScreenshot(client.runDirectory, "viewer_" + mod + "_" + step + "_" + Views.Kind.values()[step].key() + ".png", client.getFramebuffer(), text -> { });
                    Dreamrift.LOG.info("VIEWERS picture of " + Views.Kind.values()[step].key() + ", the screen is " + (client.currentScreen == null ? null : client.currentScreen.getClass().getName()));
                }
                step++;
                if (step < Views.Kind.values().length) {
                    client.setScreen(null);
                    open(Views.Kind.values()[step]);
                    wait = 40;
                } else if (step == Views.Kind.values().length) {
                    Dreamrift.LOG.info("GALLERY DONE");
                }
            } catch (Throwable e) {
                Dreamrift.LOG.error("VIEWERS failed at step " + step, e);
                Dreamrift.LOG.info("GALLERY DONE (failed)");
                step = Views.Kind.values().length + 1;
            }
        });
    }
}
