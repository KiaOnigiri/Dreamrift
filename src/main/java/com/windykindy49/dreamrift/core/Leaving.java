package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.Dreamrift;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.BiConsumer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Somebody leaves the game. The event that tells of a lost connection comes on the thread of the connection, while the server goes on ticking, or is closing the world already: whoever wakes a sleeper there
 * waits for the server with every block they look at. Here it is told on the server's own thread, before the game has put the player away; and to those who are there yet when the server stops.
 */
public final class Leaving {
    private static final List<BiConsumer<ServerPlayerEntity, MinecraftServer>> ALL = new ArrayList<>();
    private static final Set<ServerPlayNetworkHandler> TOLD = Collections.newSetFromMap(new WeakHashMap<>());

    private Leaving() {
    }

    /** This is to be done whenever somebody leaves. */
    public static void tell(BiConsumer<ServerPlayerEntity, MinecraftServer> what) {
        if (ALL.isEmpty()) {
            stopping(server -> new ArrayList<>(server.getPlayerManager().getPlayerList()).forEach(p -> left(p.networkHandler)));
        }
        ALL.add(what);
    }

    /** This is to be done when a server goes down that has been up. (One that finds its port taken goes down as well, and has no worlds and nobody in them.) */
    public static void stopping(java.util.function.Consumer<MinecraftServer> what) {
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            if (server.getPlayerManager() != null && server.getOverworld() != null) {
                what.accept(server);
            }
        });
    }

    /** From the game: this connection is at its end. Once for each. */
    public static void left(ServerPlayNetworkHandler handler) {
        MinecraftServer server = handler == null || handler.player == null ? null : handler.player.getServer();
        if (server == null || !TOLD.add(handler)) {
            return;
        }
        for (BiConsumer<ServerPlayerEntity, MinecraftServer> what : ALL) {
            try {
                what.accept(handler.player, server);
            } catch (RuntimeException e) {
                // (whatever went wrong with one of these, the others are told, and the game goes on to put the player away)
                Dreamrift.LOG.error("Something was left undone as {} left the game", handler.player.getEntityName(), e);
            }
        }
    }
}
