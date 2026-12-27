package com.windykindy49.dreamrift.client.render;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.block.Keepsakes;
import com.windykindy49.dreamrift.registry.ModBlockEntities;
import net.fabricmc.fabric.api.client.model.loading.v1.FabricBakedModelManager;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

/** The pendulum in its case: a model of its own, hung by its upper end from behind the dial. */
public final class PendulumRenderer implements BlockEntityRenderer<Keepsakes.Swing> {
    private static final Identifier BOB = Dreamrift.id("block/manager_trophy_pendulum");
    /** Where it hangs from in a case that looks north, in blocks. */
    private static final float Y = 9.0F / 16.0F, Z = 12.0F / 16.0F;

    private PendulumRenderer(BlockEntityRendererFactory.Context context) {
    }

    public static void register() {
        ModelLoadingPlugin.register(context -> context.addModels(BOB));
        BlockEntityRendererFactories.register(ModBlockEntities.PENDULUM, PendulumRenderer::new);
    }

    @Override
    public void render(Keepsakes.Swing entity, float delta, MatrixStack m, VertexConsumerProvider consumers, int light, int overlay) {
        BlockState state = entity.getCachedState();
        if (!state.contains(Keepsakes.Pendulum.FACING)) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        BakedModel model = ((FabricBakedModelManager)client.getBakedModelManager()).getModel(BOB);
        if (model == null) {
            return;
        }
        m.push();
        m.translate(0.5F, 0.0F, 0.5F);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - state.get(Keepsakes.Pendulum.FACING).asRotation()));
        m.translate(0.0F, Y, Z - 0.5F);
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(entity.angle(delta)));
        m.translate(-0.5F, -0.5F, -0.5F);
        client.getBlockRenderManager().getModelRenderer().render(m.peek(), consumers.getBuffer(RenderLayers.getEntityBlockLayer(state, false)), state, model, 1.0F, 1.0F, 1.0F, light, overlay);
        m.pop();
    }
}
