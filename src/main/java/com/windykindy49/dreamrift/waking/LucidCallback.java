package com.windykindy49.dreamrift.waking;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * A dreamer has made their dream stand still. Whoever makes a dream of their own can listen to this and let it show, for as long as the moment
 * lasts, what it hides: a door that lies loses its number, a monster in the corner is a coat on a chair. What is to be marked for the eyes of the
 * dreamer is put among the signs.
 */
@FunctionalInterface
public interface LucidCallback {
    Event<LucidCallback> EVENT = EventFactory.createArrayBacked(LucidCallback.class, all -> (player, ticks, signs) -> {
        for (LucidCallback one : all) {
            one.begins(player, ticks, signs);
        }
    });

    void begins(ServerPlayerEntity player, int ticks, Lucid.Signs signs);
}
