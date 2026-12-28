package com.windykindy49.dreamrift;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;

/** Says what the thread of the game is at when one tick takes longer than it may (-Ddreamrift.slow=<milliseconds>): what it waits for, and which of our lines has asked for it. Never shipped. */
final class DevSlow {
    private DevSlow() {
    }

    static void init() {
        long most = Long.getLong("dreamrift.slow", 0L);
        if (most <= 0L) {
            return;
        }
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            Thread t = new Thread(() -> looks(server, most), "dreamrift-slow");
            t.setDaemon(true);
            t.start();
        });
    }

    private static void looks(MinecraftServer server, long most) {
        int was = server.getTicks();
        long since = System.nanoTime(), told = 0L;
        while (server.isRunning()) {
            try {
                Thread.sleep(Math.max(20L, most / 8L));
            } catch (InterruptedException e) {
                return;
            }
            long now = System.nanoTime(), took = (now - since) / 1000000L;
            if (server.getTicks() != was) {
                if (told > 0L) {
                    Dreamrift.LOG.info("SLOW tick " + was + " took " + took + " ms");
                }
                was = server.getTicks();
                since = now;
                told = 0L;
            } else if (took > most + told) {
                told = Math.max(took, told * 2L);
                Dreamrift.LOG.info("SLOW tick " + was + ", " + took + " ms already: " + where(server.getThread().getStackTrace()));
            }
        }
    }

    /** The innermost few lines, and after them those that are ours. */
    private static String where(StackTraceElement[] all) {
        StringBuilder b = new StringBuilder();
        int ours = 0;
        for (int i = 0; i < all.length && ours < 10; i++) {
            String c = all[i].getClassName();
            boolean own = c.startsWith("com.windykindy49.");
            if (own || i < 6 || ours == 0 && i < 40 && !c.startsWith("java.")) {
                b.append(b.isEmpty() ? "" : " < ").append(c.substring(c.lastIndexOf('.') + 1)).append('.').append(all[i].getMethodName()).append(own ? ":" + all[i].getLineNumber() : "");
            }
            ours += own ? 1 : 0;
        }
        return b.toString();
    }
}
