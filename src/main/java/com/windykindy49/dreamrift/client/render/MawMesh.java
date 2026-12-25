package com.windykindy49.dreamrift.client.render;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.block.NestBlocks;
import com.windykindy49.dreamrift.registry.ModBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * The maw over the threshold of a nest: not a picture but a gullet. It opens in the jaw that is built round it and goes back into the thickness of it, ring behind ring, narrower and darker, with
 * teeth in each; and at the end of it there is no end, only stars, and one light. It swallows: a slow wave runs down it.
 */
final class MawMesh {
    private static final Identifier THROAT = Dreamrift.id("textures/entity/rift_throat.png"), NIGHT = Dreamrift.id("textures/entity/rift_night.png");
    /** Its rings: how far back each lies, and how wide it is there. */
    private static final float[] BACK = {0.62F, 0.95F, 1.35F, 1.78F, 2.15F, 2.42F}, WIDE = {1.0F, 0.90F, 0.72F, 0.52F, 0.36F, 0.27F};
    private static final float HALF_W = 3.25F, HALF_H = 2.85F, MIDDLE = 2.3F;
    private static final int SIDES = 24;

    private MawMesh() {
    }

    private static float ring(int k, float t) {
        // the wave of a swallow
        return WIDE[k] * (1.0F + 0.055F * MathHelper.sin(t * 0.075F - k * 0.9F));
    }

    /** The stack stands at the foot of the maw, its z running into the jaw. */
    static void draw(MatrixStack matrices, VertexConsumerProvider consumers, BlockRenderManager blocks, float t, int light) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f n = matrices.peek().getNormalMatrix();
        VertexConsumer throat = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(THROAT));
        for (int k = 0; k + 1 < BACK.length; k++) {
            float a = ring(k, t), b = ring(k + 1, t), v0 = k / (BACK.length - 1.0F), v1 = (k + 1) / (BACK.length - 1.0F);
            for (int s = 0; s < SIDES; s++) {
                double p = s * Math.PI * 2.0 / SIDES, q = (s + 1) * Math.PI * 2.0 / SIDES;
                point(throat, m, n, p, a, BACK[k], s / 8.0F, v0);
                point(throat, m, n, q, a, BACK[k], (s + 1) / 8.0F, v0);
                point(throat, m, n, q, b, BACK[k + 1], (s + 1) / 8.0F, v1);
                point(throat, m, n, p, b, BACK[k + 1], s / 8.0F, v1);
            }
        }
        // where it ends; and what is seen past its lips in the corners of the jaw is the same night
        VertexConsumer night = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(NIGHT));
        plate(night, m, n, HALF_W * 0.42F, HALF_H * 0.42F, MIDDLE, 2.44F, 0.0F, 0.0F, 1.0F, 1.0F);
        // (in two pieces, the upper one narrower: the head that is built behind it is round)
        plate(night, m, n, 3.6F, 1.9F, 1.7F, 2.47F, 0.0F, 0.12F, 0.45F, 0.36F);
        plate(night, m, n, 2.4F, 0.9F, 4.5F, 2.47F, 0.075F, 0.0F, 0.375F, 0.12F);
        teeth(matrices, consumers, blocks, t, light, 0, 15, 0.86F, 1.0F);
        teeth(matrices, consumers, blocks, t, light, 2, 11, 0.55F, 0.72F);
        teeth(matrices, consumers, blocks, t, light, 3, 9, 0.36F, 0.40F);
    }

    private static void point(VertexConsumer to, Matrix4f m, Matrix3f n, double ang, float wide, float back, float u, float v) {
        float x = (float)Math.cos(ang) * HALF_W * wide, y = MIDDLE + (float)Math.sin(ang) * HALF_H * wide;
        to.vertex(m, x, y, back).color(1.0F, 1.0F, 1.0F, 1.0F).texture(u, v).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, 0.0F, 1.0F, 0.0F).next();
    }

    private static void plate(VertexConsumer to, Matrix4f m, Matrix3f n, float w, float h, float y, float z, float u0, float v0, float u1, float v1) {
        float[][] c = {{-w, -h, u0, v1}, {w, -h, u1, v1}, {w, h, u1, v0}, {-w, h, u0, v0}};
        for (float[] p : c) {
            to.vertex(m, p[0], y + p[1], z).color(1.0F, 1.0F, 1.0F, 1.0F).texture(p[2], p[3]).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, 0.0F, 1.0F, 0.0F).next();
        }
    }

    /** A ring of teeth, each of two lengths, that point to the middle and a little out of it. */
    private static void teeth(MatrixStack matrices, VertexConsumerProvider consumers, BlockRenderManager blocks, float t, int light, int ring, int many, float size, float bright) {
        BlockState low = ModBlocks.NEST_FANG.getDefaultState().with(NestBlocks.Pointed.FACING, Direction.UP).with(NestBlocks.Fang.THICK, NestBlocks.Thick.MIDDLE);
        BlockState tip = low.with(NestBlocks.Fang.THICK, NestBlocks.Thick.TIP);
        int sky = light >> 20 & 15, lamp = Math.max(light >> 4 & 15, 6), lit = Math.round(sky * bright) << 20 | Math.round(lamp * bright) << 4;
        float wide = ring(ring, t);
        for (int k = 0; k < many; k++) {
            double ang = (k + (ring % 2 == 0 ? 0.5 : 0.0)) * Math.PI * 2.0 / many;
            float x = (float)Math.cos(ang) * HALF_W * wide, y = MIDDLE + (float)Math.sin(ang) * HALF_H * wide, big = size * (0.82F + 0.30F * MathHelper.abs(MathHelper.sin(k * 2.4F + ring)));
            if (y < -0.35F) {
                continue;
            }
            matrices.push();
            matrices.translate(x, y, BACK[ring]);
            // (turned so that up is towards the middle, and leaning to whoever comes)
            float to = (float)(Math.atan2(MIDDLE - y, -x) * 180.0 / Math.PI) - 90.0F;
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(to));
            matrices.multiply(RotationAxis.NEGATIVE_X.rotationDegrees(14.0F));
            matrices.scale(big, big, big);
            matrices.translate(-0.5F, -0.35F, -0.5F);
            blocks.renderBlockAsEntity(low, matrices, consumers, lit, OverlayTexture.DEFAULT_UV);
            matrices.translate(0.0F, 1.0F, 0.0F);
            blocks.renderBlockAsEntity(tip, matrices, consumers, lit, OverlayTexture.DEFAULT_UV);
            matrices.pop();
        }
    }
}
