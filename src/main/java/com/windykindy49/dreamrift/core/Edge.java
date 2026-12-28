package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.Dreamrift;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.network.packet.s2c.play.WorldBorderInitializeS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.border.WorldBorderListener;

/**
 * The edge of the waking world is no edge of sleep. The game hands the one it has been given on to every other world; and there dreams lie a thousand blocks from one another, oceans four
 * thousand, a corridor has no end, and the First Dreamer sits seven thousand blocks out: whoever is beyond it there would be hurt by it, and could lay a hand on nothing.
 */
public final class Edge {
    /** As wide as the game makes a world of which nobody has said anything. */
    private static final double WIDE = 5.9999968E7;

    private Edge() {
    }

    /** Whether this is a world of ours. */
    public static boolean none(World world) {
        return world.getRegistryKey().getValue().getNamespace().equals(Dreamrift.ID);
    }

    public static void init() {
        ServerLifecycleEvents.SERVER_STARTED.register(Edge::begins);
    }

    private static void begins(MinecraftServer server) {
        widen(server);
        // (the game has told the other worlds, and everybody who plays, before this one hears of it)
        server.getOverworld().getWorldBorder().addListener(new WorldBorderListener() {
            @Override
            public void onSizeChange(WorldBorder border, double size) {
                widen(server);
            }

            @Override
            public void onInterpolateSize(WorldBorder border, double from, double to, long time) {
                widen(server);
            }

            @Override
            public void onCenterChanged(WorldBorder border, double x, double z) {
                widen(server);
            }

            @Override
            public void onWarningTimeChanged(WorldBorder border, int time) {
                widen(server);
            }

            @Override
            public void onWarningBlocksChanged(WorldBorder border, int blocks) {
                widen(server);
            }

            @Override
            public void onDamagePerBlockChanged(WorldBorder border, double damage) {
            }

            @Override
            public void onSafeZoneChanged(WorldBorder border, double blocks) {
            }
        });
    }

    private static void widen(MinecraftServer server) {
        for (ServerWorld w : server.getWorlds()) {
            if (none(w)) {
                w.getWorldBorder().setCenter(0.0, 0.0);
                w.getWorldBorder().setSize(WIDE);
                // (the game of whoever is there has to know of it too: it draws the edge, and asks nobody whether one may touch what is beyond it; and it has been told of the other a moment ago)
                w.getPlayers().forEach(p -> p.networkHandler.sendPacket(new WorldBorderInitializeS2CPacket(w.getWorldBorder())));
            }
        }
    }
}
