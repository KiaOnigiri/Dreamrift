package com.windykindy49.dreamrift.guard.shade.client;

import com.windykindy49.dreamrift.client.model.SleeplessModel;
import com.windykindy49.dreamrift.guard.shade.Shadows;
import com.windykindy49.dreamrift.guard.shade.StorytellerMotion;
import com.windykindy49.dreamrift.guard.shade.ShadeGuards;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EndermanEntityModel;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.IllagerEntityModel;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.math.MathHelper;

/** What whoever looks on needs for the shadow and for the storyteller. */
public final class ShadeGuardsClient {
    /** Those under whom there is no shadow just now. */
    private static final Set<UUID> WITHOUT = new HashSet<>();

    /** Who sits down, and how far down they are, now and a tick ago. */
    private static final Map<Integer, float[]> SITS = new HashMap<>();

    private ShadeGuardsClient() {
    }

    public static boolean without(UUID player) {
        return !WITHOUT.isEmpty() && WITHOUT.contains(player);
    }

    /** Whether somebody sits on the ground and listens just now, for whoever draws them. */
    public static boolean sits(Entity e) {
        float[] s = SITS.isEmpty() ? null : SITS.get(e.getId());
        return s != null && s[0] > 0.4F;
    }

    /** By how much lower that one is drawn, in blocks. Only whoever has knees can sit down. */
    public static double low(Entity e, float delta) {
        float[] s = SITS.isEmpty() ? null : SITS.get(e.getId());
        if (s == null || !(MinecraftClient.getInstance().getEntityRenderDispatcher().getRenderer(e) instanceof LivingEntityRenderer<?, ?> r)) {
            return 0.0;
        }
        EntityModel<?> m = r.getModel();
        if (m instanceof EndermanEntityModel<?> || !(m instanceof BipedEntityModel<?> || m instanceof IllagerEntityModel<?> || m instanceof SleeplessModel)) {
            return 0.0;
        }
        float k = MathHelper.lerp(delta, s[1], s[0]);
        return 0.60 * k * k * (3.0F - 2.0F * k) * (e instanceof LivingEntity l && l.isBaby() ? 0.5 : 1.0);
    }

    private static void tick(MinecraftClient client) {
        if (client.world == null) {
            SITS.clear();
            StorytellerMotion.SIT.clear();
            return;
        }
        long now = client.world.getTime();
        StorytellerMotion.SIT.values().removeIf(t -> Math.abs(now - t) > 2L);
        StorytellerMotion.SIT.keySet().forEach(id -> SITS.computeIfAbsent(id, k -> new float[2]));
        SITS.entrySet().removeIf(s -> {
            float[] f = s.getValue();
            f[1] = f[0];
            f[0] = MathHelper.clamp(f[0] + (StorytellerMotion.SIT.containsKey(s.getKey()) ? 0.14F : -0.2F), 0.0F, 1.0F);
            return f[0] == 0.0F && f[1] == 0.0F;
        });
    }

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(ShadeGuardsClient::tick);
        BlockRenderLayerMap.INSTANCE.putBlock(ShadeGuards.STORYTELLER, RenderLayer.getCutout());
        BlockEntityRendererFactories.register(ShadeGuards.STORYTELLER_ENTITY, StorytellerRenderer::new);
        ModelLoadingPlugin.register(context -> context.addModels(StorytellerRenderer.FLAME));
        EntityModelLayerRegistry.registerModelLayer(ShadowRenderer.LAYER, ShadowRenderer::texturedModelData);
        EntityRendererRegistry.register(ShadeGuards.PINNED_SHADOW, ShadowRenderer::new);
        EntityRendererRegistry.register(ShadeGuards.SHADOW_SHOT, ShadowShotRenderer::new);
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
