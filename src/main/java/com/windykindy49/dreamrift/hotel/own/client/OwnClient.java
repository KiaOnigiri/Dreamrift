package com.windykindy49.dreamrift.hotel.own.client;

import java.lang.reflect.Method;

import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.BlockPos;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.own.OwnNet;
import com.windykindy49.dreamrift.hotel.own.OwnThings;

/** A number of one's own on the side of the one who looks. */
public final class OwnClient {
    /** What hangs outside of the windows of the number one is in, and how large it is. */
    private static int sky = HotelNet.STARS, size;
    private static Method iris;
    private static Object irisApi;
    private static boolean irisAsked;

    private OwnClient() {
    }

    public static void init() {
        OwnRenderers.register();
        Outlook.init();
        Beyond.init();
        OwnGui.init();
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), OwnThings.DOOR);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getTranslucent(), OwnThings.WINDOW);
        ClientPlayNetworking.registerGlobalReceiver(OwnNet.SKY, (client, handler, buf, sender) -> {
            int what = buf.readByte(), large = buf.readByte();
            client.execute(() -> {
                if (what >= 0) {
                    sky = what;
                    size = large;
                }
            });
        });
        ClientTickEvents.END_CLIENT_TICK.register(Beyond::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(Beyond::forget));
    }

    static int sky() {
        return sky;
    }

    static int size() {
        return size;
    }

    /** The light at a place of what is drawn just now, if that is behind a door; -1 if it is where one is. */
    public static int lightBeyond(BlockPos pos) {
        return Scene.SEEN == null ? -1 : Scene.lightHere(pos);
    }

    /** Whether shaders of the player's own draw the world: then nothing can be drawn beside it, and there is only light in the doorway. */
    static boolean foreign() {
        if (!irisAsked) {
            irisAsked = true;
            if (FabricLoader.getInstance().isModLoaded("iris")) {
                try {
                    Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                    irisApi = api.getMethod("getInstance").invoke(null);
                    iris = api.getMethod("isShaderPackInUse");
                } catch (ReflectiveOperationException e) {
                    Dreamrift.LOG.warn("Iris is there, but cannot be asked whether shaders are on");
                }
            }
        }
        try {
            return iris != null && (Boolean)iris.invoke(irisApi);
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }
}
