package com.windykindy49.dreamrift;

import com.windykindy49.dreamrift.client.seam.Seam;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.util.math.Vec3d;

/** A game joined to a server of its own takes a picture every few ticks of what its player sees while {@link DevAfar} has its way with them. Never shipped. */
final class DevAfarClient {
    private static String scene;
    private static int ticks, number, idled;

    private DevAfarClient() {
    }

    static void init() {
        ClientPlayNetworking.registerGlobalReceiver(DevAfar.SCENE, (client, handler, buf, answer) -> {
            String now = buf.readString();
            client.execute(() -> {
                scene = now;
                ticks = 0;
                Dreamrift.LOG.info("AFAR GALLERY view " + (now.isEmpty() ? "DONE, " + number + " pictures" : now));
                if (now.isEmpty()) {
                    client.scheduleStop();
                }
            });
        });
        // it joins by itself once it has come to its own title screen and drawn it for a while, and tries again if it has been let fall: on a slow machine thirty seconds are soon gone
        String to = System.getProperty("dreamrift.afar.to", "");
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean idle = client.world == null && scene == null && client.getOverlay() == null && !to.isEmpty()
                && (client.currentScreen instanceof net.minecraft.client.gui.screen.TitleScreen || client.currentScreen instanceof net.minecraft.client.gui.screen.DisconnectedScreen);
            idled = idle ? idled + 1 : 0;
            if (idled == 80) {
                Dreamrift.LOG.info("AFAR joins " + to);
                net.minecraft.client.gui.screen.ConnectScreen.connect(new net.minecraft.client.gui.screen.TitleScreen(), client, net.minecraft.client.network.ServerAddress.parse(to),
                    new net.minecraft.client.network.ServerInfo("afar", to, false), false);
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (scene == null || scene.isEmpty() || client.world == null || client.player == null) {
                return;
            }
            ticks++;
            // (what the game knows of whoever plays: told whenever it changes, and in which world)
            String knows = client.world.getRegistryKey().getValue().getPath() + ", level " + client.player.experienceLevel + ", under " + client.player.getStatusEffects().stream().map(e -> e.getEffectType().getTranslationKey().replaceAll(".*\\.", "")).sorted().toList();
            if (!knows.equals(known)) {
                Dreamrift.LOG.info("AFAR KNOWS " + scene + " " + ticks + ": " + known + " -> " + knows);
                known = knows;
            }
            // (in open water One swims on, level and a little upwards, as a diver on the way home does)
            boolean swims = scene.equals("c_swim") && client.player.getGameProfile().getName().equals("One");
            if (scene.startsWith("t_")) {
                // (nobody walks with their eyes closed: the seam lets go of all keys then)
                boolean own = scene.startsWith("t_own_") || scene.startsWith("t_wing_") && !scene.equals("t_wing_things") && !scene.equals("t_wing_lobby");
                if (scene.equals("t_hotel_ask") || scene.equals("t_hotel_sheet")) {
                    desk(client);
                } else if (own && !(scene.contains("_there") && ticks > 45)) {
                    door(client);
                } else if (!com.windykindy49.dreamrift.client.seam.Seam.busy()) {
                    about(client);
                }
            } else {
                client.options.forwardKey.setPressed(swims);
                if (swims) {
                    client.player.setPitch(-8.0F);
                }
            }
            // (what one sees while going through a door is looked at more closely)
            boolean steps = scene.startsWith("t_own_") && (scene.contains("_in") || scene.contains("_out"));
            if (ticks % (steps ? 5 : Integer.getInteger("dreamrift.seam.each", 4)) == 0) {
                number++;
                Vec3d eye = client.gameRenderer.getCamera().getPos();
                String name = String.format(java.util.Locale.ROOT, "%s_%s_%03d", client.player.getGameProfile().getName().toLowerCase(java.util.Locale.ROOT), scene, ticks);
                net.minecraft.util.math.BlockPos at = client.player.getBlockPos();
                Dreamrift.LOG.info(String.format(java.util.Locale.ROOT, "AFAR %s: %s in %s screen %s eye %.2f %.2f %.2f; stands at %.2f %.2f %.2f, chunk %s, on %s; level %d, under %s", name, Seam.state(), client.world.getRegistryKey().getValue().getPath(),
                    client.currentScreen == null ? "-" : client.currentScreen.getClass().getSimpleName(), eye.x, eye.y, eye.z, client.player.getX(), client.player.getY(), client.player.getZ(),
                    client.world.getChunkManager().isChunkLoaded(at.getX() >> 4, at.getZ() >> 4), client.world.getBlockState(at.down()).getBlock(),
                    client.player.experienceLevel, client.player.getStatusEffects().stream().map(e -> e.getEffectType().getTranslationKey().replaceAll(".*\\.", "")).toList()));
                ScreenshotRecorder.saveScreenshot(client.runDirectory, name + ".png", client.getFramebuffer(), text -> { });
            }
        });
    }

    /** At the desk of the hotel: a number is typed in and taken; then a plate, a key for a friend and a larger room are ordered. */
    private static void desk(net.minecraft.client.MinecraftClient client) {
        client.options.forwardKey.setPressed(false);
        client.options.sneakKey.setPressed(false);
        client.options.jumpKey.setPressed(false);
        if (!client.player.getGameProfile().getName().equals("One")) {
            return;
        }
        if (scene.equals("t_hotel_ask")) {
            int k = java.util.List.of(24, 30, 36).indexOf(ticks);
            if (k >= 0 && client.currentScreen != null) {
                client.currentScreen.charTyped("507".charAt(k), 0);
            }
            if (ticks == 80) {
                press(client, 0);
            }
        } else if (ticks == 30 || ticks == 60 || ticks == 90) {
            // (the first of them is the larger room, then come plate and second key)
            press(client, ticks == 90 ? 0 : ticks / 30);
        } else if (ticks == 130 && client.currentScreen != null) {
            client.currentScreen.close();
        }
        if (ticks % 25 == 23) {
            Dreamrift.LOG.info("AFAR OWN " + scene + " " + ticks + ": screen " + (client.currentScreen == null ? "-" : client.currentScreen.getClass().getSimpleName()));
        }
    }

    /** Clicks on one of the buttons of whatever is open, counted from none. */
    private static void press(net.minecraft.client.MinecraftClient client, int which) {
        if (client.currentScreen == null) {
            Dreamrift.LOG.info("AFAR OWN " + scene + ": there is nothing open to press");
            return;
        }
        java.util.List<net.minecraft.client.gui.widget.ClickableWidget> all = new java.util.ArrayList<>();
        client.currentScreen.children().forEach(e -> {
            if (e instanceof net.minecraft.client.gui.widget.ClickableWidget w) {
                all.add(w);
            }
        });
        if (which < all.size()) {
            net.minecraft.client.gui.widget.ClickableWidget w = all.get(which);
            Dreamrift.LOG.info("AFAR OWN " + scene + ": presses '" + w.getMessage().getString() + "', which is " + (w.active ? "to be had" : "not to be had"));
            client.currentScreen.mouseClicked(w.getX() + w.getWidth() / 2.0, w.getY() + w.getHeight() / 2.0, 0);
        }
    }

    private static String world = "";
    private static String known = "";

    /** To a number of one's own one goes as anybody would: the key is turned once in the door one stands before, and then one walks straight on. The door on the river is pushed. */
    private static void door(net.minecraft.client.MinecraftClient client) {
        String name = client.player.getGameProfile().getName().toLowerCase(java.util.Locale.ROOT);
        boolean me = scene.startsWith("t_own_" + name) || scene.equals("t_wing_pushes") && name.equals("one"), out = scene.contains("_out"), pushes = scene.equals("t_wing_pushes");
        // (through the second door one runs)
        client.options.sprintKey.setPressed(me && (scene.endsWith("_in2") || scene.endsWith("_out2")));
        client.options.jumpKey.setPressed(false);
        client.options.sneakKey.setPressed(false);
        boolean ways = scene.contains("_ways");
        client.options.forwardKey.setPressed(me && (scene.contains("_in") || out && ticks > 12 || ways && ticks > 60));
        if (me && ways && ticks == 40) {
            press(client, 1);
        }
        if (me && ticks == 10 && (out || ways || pushes || scene.contains("_turns")) && client.interactionManager != null) {
            Dreamrift.LOG.info("AFAR OWN " + scene + ": " + name + " lays a hand on " + (client.crosshairTarget instanceof net.minecraft.util.hit.BlockHitResult b ? client.world.getBlockState(b.getBlockPos()) : client.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult e ? e.getEntity() : client.crosshairTarget));
            if (client.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult hit) {
                client.interactionManager.interactEntity(client.player, hit.getEntity(), net.minecraft.util.Hand.MAIN_HAND);
            } else if (client.crosshairTarget instanceof net.minecraft.util.hit.BlockHitResult hit && hit.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
                client.interactionManager.interactBlock(client.player, net.minecraft.util.Hand.MAIN_HAND, hit);
            }
            client.player.swingHand(net.minecraft.util.Hand.MAIN_HAND);
        }
        String now = client.world.getRegistryKey().getValue().getPath();
        // (every step over a threshold is written down, and whatever stands before one's eyes meanwhile)
        if (me && (!now.equals(world) || scene.contains("_faces") && ticks < 14) || client.currentScreen != null) {
            Vec3d v = client.player.getVelocity();
            Dreamrift.LOG.info(String.format(java.util.Locale.ROOT, "AFAR OWN %s %d: %s -> %s at %.2f %.2f %.2f yaw %.0f, goes %.3f %.3f %.3f, screen %s, seam %s", scene, ticks, world, now, client.player.getX(), client.player.getY(), client.player.getZ(),
                client.player.getYaw(), v.x, v.y, v.z, client.currentScreen == null ? "-" : client.currentScreen.getClass().getSimpleName(), Seam.state()));
        }
        world = now;
    }

    /** On a tour one walks about: on and on, turning, with a jump now and then; clicks on what is before one, strikes at it, and shuts what opens. */
    private static void about(net.minecraft.client.MinecraftClient client) {
        // (the way into the nest is narrow, and whoever falls from it wakes: there one stands where one was put; and so in one's own dream, which has an edge too)
        boolean one = client.player.getGameProfile().getName().equals("One"), swims = scene.startsWith("t_deep") && scene.contains("_layer");
        // (and whoever crouches on a chair gets up from it)
        boolean sits = scene.startsWith("t_quiet") && scene.endsWith("_sits");
        boolean stands = sits || scene.startsWith("t_nest") || client.world.getRegistryKey().getValue().getPath().equals("dreams");
        int t = ticks + (one ? 0 : 37);
        boolean walks = !stands && t % 50 > 8;
        client.options.forwardKey.setPressed(walks);
        client.options.sprintKey.setPressed(t % 200 > 120);
        client.options.jumpKey.setPressed(!stands && (swims ? t % 90 < 60 : t % 40 < 3));
        // (whoever crouches long in their own dream lets themselves wake)
        client.options.sneakKey.setPressed(!swims && !sits && t % 170 > 150 && !client.world.getRegistryKey().getValue().getPath().equals("dreams"));
        client.player.setYaw(client.player.getYaw() + (walks ? 1.5F : 14.0F) * (one ? 1.0F : -1.0F));
        client.player.setPitch(swims ? -10.0F : 12.0F * net.minecraft.util.math.MathHelper.sin(t * 0.07F));
        if (client.currentScreen != null) {
            if (ticks % 30 == 29 && !(client.currentScreen instanceof net.minecraft.client.gui.screen.DownloadingTerrainScreen)) {
                client.player.closeHandledScreen();
            }
            return;
        }
        // (nor is anything clicked on in one's own dream: a click on its bed wakes too)
        if (client.interactionManager != null && client.crosshairTarget != null && !sits && t % 25 == 0 && !client.world.getRegistryKey().getValue().getPath().equals("dreams")) {
            if (client.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult hit) {
                if (t % 50 == 0) {
                    client.interactionManager.interactEntity(client.player, hit.getEntity(), net.minecraft.util.Hand.MAIN_HAND);
                } else {
                    client.interactionManager.attackEntity(client.player, hit.getEntity());
                }
            } else if (client.crosshairTarget instanceof net.minecraft.util.hit.BlockHitResult hit && hit.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
                client.interactionManager.interactBlock(client.player, net.minecraft.util.Hand.MAIN_HAND, hit);
            }
            client.player.swingHand(net.minecraft.util.Hand.MAIN_HAND);
        }
    }
}
