package com.windykindy49.dreamrift.guard.strange.client;

import com.windykindy49.dreamrift.guard.strange.Shadows;
import com.windykindy49.dreamrift.guard.strange.StrangeGuards;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.network.PacketByteBuf;

/** What whoever looks on needs for the two stranger guards. */
public final class StrangeGuardsClient {
    /** Those under whom there is no shadow just now. */
    private static final Set<UUID> WITHOUT = new HashSet<>();

    private StrangeGuardsClient() {
    }

    public static boolean without(UUID player) {
        return !WITHOUT.isEmpty() && WITHOUT.contains(player);
    }

    public static void init() {
        EntityModelLayerRegistry.registerModelLayer(ShadowRenderer.LAYER, ShadowRenderer::texturedModelData);
        EntityRendererRegistry.register(StrangeGuards.PINNED_SHADOW, ShadowRenderer::new);
        EntityRendererRegistry.register(StrangeGuards.SHADOW_SHOT, ShadowShotRenderer::new);
        ClientPlayNetworking.registerGlobalReceiver(Shadows.WITHOUT, (client, handler, buf, sender) -> {
            List<UUID> all = buf.readList(PacketByteBuf::readUuid);
            client.execute(() -> {
                WITHOUT.clear();
                WITHOUT.addAll(all);
            });
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(WITHOUT::clear));
    }
}
