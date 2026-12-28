package com.windykindy49.dreamrift.quiet.client;

import com.windykindy49.dreamrift.quiet.block.SleepingHeartBlock;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** The heart between its ribs. It hangs there by nothing, and beats: slowly as long as it sleeps, and then hardly any light is on it. */
final class HeartRenderer implements BlockEntityRenderer<SleepingHeartBlock.Beats> {
    private static final Identifier SKIN = QuietRenderers.skin("heart"), GLOW = QuietRenderers.skin("heart_glow");
    private final ModelPart heart;

    HeartRenderer(BlockEntityRendererFactory.Context context) {
        this.heart = context.getLayerModelPart(QuietRenderers.HEART);
    }

    @Override
    public void render(SleepingHeartBlock.Beats b, float delta, MatrixStack matrices, VertexConsumerProvider consumers, int light, int overlay) {
        boolean awake = b.getCachedState().get(SleepingHeartBlock.AWAKE);
        float beat = MathHelper.lerp(delta, b.before, b.beat), k = 0.85F * (1.0F + 0.13F * MathHelper.sin(beat * MathHelper.PI));
        matrices.push();
        // (as large as it may be: at the height of a beat it touches neither the ground nor the ridge above it)
        matrices.translate(0.5F, 0.525F, 0.5F);
        matrices.scale(-k, -k, k);
        matrices.translate(0.0F, -1.0F, 0.0F);
        this.heart.render(matrices, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN)), light, overlay);
        this.heart.render(matrices, consumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(GLOW)), light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, awake ? 0.45F + 0.55F * beat : 0.16F + 0.70F * beat);
        matrices.pop();
    }
}
