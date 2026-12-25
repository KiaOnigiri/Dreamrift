package com.windykindy49.dreamrift.deep.wakeful;

import com.windykindy49.dreamrift.deep.Deep;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;

/** The memory of things: where it all begins. */
public final class Wakeful {
    private Wakeful() {
    }

    public static void init() {
        Things.init();
        Blows.init();
        Shots.init();
        Works.init();
        Named.init();
        PearlPanel.init();
        ServerTickEvents.END_SERVER_TICK.register(Wakeful::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            Blows.leave();
            Shots.leave();
            Guard.leave();
            Works.leave();
            Ways.leave();
            Whispers.leave();
            Named.leave();
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            if (Things.peek(server, handler.player.getUuid()) != null) {
                Things.of(handler.player).save();
            }
            Ways.gone(handler.player);
        });
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.ENTITY_LOAD.register((e, world) -> {
            if (e.age == 0 && e instanceof net.minecraft.entity.projectile.FireworkRocketEntity rocket && ((com.windykindy49.dreamrift.mixin.deep.RocketAccessor)rocket).dreamrift$carries() instanceof net.minecraft.server.network.ServerPlayerEntity p && p.isFallFlying()) {
                Ways.rocket(p);
            }
        });
    }

    private static void tick(MinecraftServer server) {
        Ways.tick(server);
        Works.tick(server);
        Shots.tick(server);
        Whispers.tick(server);
        Named.tick(server);
        if (server.getTicks() % 20 == 0) {
            ServerWorld deep = Deep.world(server);
            if (deep != null && !deep.getPlayers().isEmpty()) {
                Waits.tick(deep);
            }
        }
    }
}
