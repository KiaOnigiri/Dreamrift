package com.windykindy49.dreamrift.guard.watch.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.guard.watch.Watch;
import com.windykindy49.dreamrift.guard.watch.WatchCandleItem;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;

/** How the stone owl and the hollow guard are seen. */
public final class WatchClient {
    private WatchClient() {
    }

    public static void init() {
        EntityModelLayerRegistry.registerModelLayer(StoneOwlModel.LAYER, StoneOwlModel::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(HollowGuardRenderer.CANDLE, HollowGuardRenderer::candle);
        EntityModelLayerRegistry.registerModelLayer(HollowGuardRenderer.SHELL, HollowGuardRenderer::shell);
        BlockEntityRendererFactories.register(Watch.STONE_OWL_ENTITY, StoneOwlRenderer::new);
        EntityRendererRegistry.register(Watch.HOLLOW_GUARD, HollowGuardRenderer::new);
        EntityRendererRegistry.register(Watch.GUARD_ARROW, net.minecraft.client.render.entity.ArrowEntityRenderer::new);
        BuiltinItemRendererRegistry.INSTANCE.register(Watch.STONE_OWL_ITEM, StoneOwlRenderer::item);
        ModelPredicateProviderRegistry.register(Watch.WATCH_CANDLE, Dreamrift.id("burnt"), (stack, world, who, seed) -> WatchCandleItem.burnt(stack));
        ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public Identifier getFabricId() {
                return Dreamrift.id("helmet_light");
            }

            @Override
            public void reload(ResourceManager manager) {
                HelmetLight.clear();
                StoneOwlRenderer.forget();
            }
        });
    }
}
