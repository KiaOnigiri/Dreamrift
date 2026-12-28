package com.windykindy49.dreamrift.quiet.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.quiet.block.VaneBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** The part of the weathervane that turns; and when he crows he stretches a little. */
final class VaneRenderer implements BlockEntityRenderer<VaneBlock.Turns> {
    static final Identifier TURNS = Dreamrift.id("block/cockerel_vane_turns");
    private final BlockRenderManager blocks;

    VaneRenderer(BlockEntityRendererFactory.Context context) {
        this.blocks = context.getRenderManager();
    }

    @Override
    public void render(VaneBlock.Turns e, float delta, MatrixStack matrices, VertexConsumerProvider consumers, int light, int overlay) {
        BakedModel model = MinecraftClient.getInstance().getBakedModelManager().getModel(TURNS);
        if (model == null || e.getWorld() == null) {
            return;
        }
        boolean crows = e.getCachedState().get(VaneBlock.CROWS);
        float t = e.getWorld().getTime() % 24000L + delta;
        matrices.push();
        matrices.translate(0.5F, 0.0F, 0.5F);
        // (its arrow is made to point north)
        matrices.multiply(RotationAxis.NEGATIVE_Y.rotationDegrees(MathHelper.lerp(delta, e.before, e.is) + 180.0F));
        if (crows) {
            matrices.translate(0.0F, 0.625F, 0.0F);
            matrices.scale(1.0F, 1.0F + 0.05F * MathHelper.abs(MathHelper.sin(t * 0.7F)), 1.0F);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(MathHelper.sin(t * 2.1F) * 2.2F));
            matrices.translate(0.0F, -0.625F, 0.0F);
        }
        matrices.translate(-0.5F, 0.0F, -0.5F);
        this.blocks.getModelRenderer().render(matrices.peek(), consumers.getBuffer(RenderLayer.getCutout()), e.getCachedState(), model, 1.0F, 1.0F, 1.0F, light, overlay);
        matrices.pop();
    }

    @Override
    public int getRenderDistance() {
        return 128;
    }
}
