package com.windykindy49.dreamrift.hotel.wing.client;

import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.client.render.RenderLayer;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.wing.Postcards;
import com.windykindy49.dreamrift.hotel.wing.WingNet;
import com.windykindy49.dreamrift.hotel.wing.WingThings;

/** The wing on the side of whoever looks. */
public final class WingClient {
    private WingClient() {
    }

    public static void init() {
        WingRenderers.register();
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), WingThings.GIFT, WingThings.EXIT);
        ModelPredicateProviderRegistry.register(WingThings.POSTCARD, Dreamrift.id("card"), (stack, world, entity, seed) -> Postcards.number(stack) / 16.0F);
        ClientPlayNetworking.registerGlobalReceiver(WingNet.CARD, (client, handler, buf, sender) -> {
            int n = buf.readByte();
            client.execute(() -> client.setScreen(new PostcardScreen(n)));
        });
    }
}
