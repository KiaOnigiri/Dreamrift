package com.windykindy49.dreamrift.guard.strange.client;

import com.windykindy49.dreamrift.guard.strange.ScarecrowEntity;
import com.windykindy49.dreamrift.guard.strange.Strange;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;

/** How the strange ones are seen. */
public final class StrangeClient {
    private StrangeClient() {
    }

    public static void init() {
        ModelLoadingPlugin.register(context -> context.addModels(NowhereDoorRenderer.FRAME, NowhereDoorRenderer.LEAF));
        BlockEntityRendererFactories.register(Strange.NOWHERE_DOOR_ENTITY, NowhereDoorRenderer::new);
        BlockEntityRendererFactories.register(Strange.HUNGRY_RUG_ENTITY, HungryRugRenderer::new);
        BlockRenderLayerMap.INSTANCE.putBlock(Strange.HUNGRY_RUG, RenderLayer.getCutout());
        EntityModelLayerRegistry.registerModelLayer(ScarecrowModel.LAYER, ScarecrowModel::texturedModelData);
        BlockEntityRendererFactories.register(Strange.SCARECROW_ENTITY, ScarecrowRenderer::new);
        ScarecrowEntity.before = ScarecrowRenderer::before;
    }
}
