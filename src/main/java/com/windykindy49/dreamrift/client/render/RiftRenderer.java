package com.windykindy49.dreamrift.client.render;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.entity.RiftEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * A rift: a crack of light standing in the air, always turned to whoever looks at it, with a glow behind it. A quiet one burns evenly
 * and warm. A ragged one, over a nightmare, is red and its edges jerk. A sealed one is drawn over with threads. A fading one flickers
 * and shrinks.
 */
public class RiftRenderer extends EntityRenderer<RiftEntity> {
    private static final Identifier CRACK = Dreamrift.id("textures/entity/rift.png");
    private static final Identifier GLOW = Dreamrift.id("textures/entity/rift_glow.png");
    private static final Identifier THREADS = Dreamrift.id("textures/entity/rift_threads.png");
    /** What is left of a rift the Eater bit through; and, drawn large, the maw of its nest. */
    private static final Identifier BITTEN = Dreamrift.id("textures/entity/rift_bitten.png");
    private static final Identifier MAW = Dreamrift.id("textures/entity/rift_maw.png");

    public RiftRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public void render(RiftEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        float t = entity.age + tickDelta;
        int look = entity.getLook();
        boolean back = entity.getKind() == RiftEntity.RETURN || entity.getKind() == RiftEntity.SHALLOWER || entity.getKind() == RiftEntity.WAY_OUT;
        boolean maw = entity.getKind() == RiftEntity.MAW;
        boolean deeper = entity.getKind() == RiftEntity.DEEPER;
        float r = 1.0F, g = 0.86F, b = 0.6F, a = 1.0F, wide = 1.0F, tall = 1.0F, jerk = 0.0F;
        if (back) {
            r = 0.72F;
            g = 0.8F;
            b = 1.0F;
        }
        if (deeper) {
            // the colour of deep water, with the light coming up through it
            r = 0.5F;
            g = 1.0F;
            b = 0.82F;
        }
        if (look == RiftEntity.BITTEN) {
            // a dull red that does not burn so much as smoulder
            r = 0.8F;
            g = 0.12F;
            b = 0.18F;
            a = maw ? 1.0F : 0.85F;
            jerk = maw ? 0.03F : 0.05F;
            if (maw) {
                wide = 2.3F;
                tall = 1.45F;
            }
        }
        if (look == RiftEntity.RAGGED) {
            g = 0.3F;
            b = 0.28F;
            jerk = 0.09F;
        } else if (look == RiftEntity.SEALED) {
            r = 0.75F;
            g = 0.72F;
            b = 0.85F;
            a = 0.8F;
        } else if (look == RiftEntity.FADING) {
            float blink = 0.5F + 0.5F * MathHelper.sin(t * 1.3F);
            a = 0.25F + 0.75F * blink;
            wide = 0.55F + 0.3F * blink;
            tall = 0.8F;
        }
        float breath = 1.0F + MathHelper.sin(t * 0.09F) * 0.05F;
        matrices.push();
        matrices.translate(0.0F, 1.3F, 0.0F);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-this.dispatcher.camera.getYaw()));
        if (deeper) {
            // the second rift hangs the other way up, and does not hang quite still
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F + MathHelper.sin(t * 0.05F) * 9.0F));
        }
        float w = 0.62F * wide * breath, h = 1.3F * tall;
        if (look == RiftEntity.BITTEN) {
            // no glow behind it: what there was to shine has been eaten. The crack is drawn twice, a little apart, and it shudders
            float bx = jerk * MathHelper.sin(t * 1.9F) + jerk * 0.5F * MathHelper.sin(t * 4.3F), by = jerk * MathHelper.cos(t * 2.9F);
            if (maw) {
                // not a crack but a mouth held open: its own picture, in its own colours, and it breathes
                matrices.translate(0.0F, 0.55F, 0.0F);
                float gape = 1.0F + MathHelper.sin(t * 0.07F) * 0.06F;
                quad(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(GLOW)), w * 1.5F, h * 1.2F, 0.03F, 0.25F, 0.0F, 0.03F, 0.9F, 0.0F, 0.0F);
                quad(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(MAW)), w * 1.2F * gape, h, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, bx, by);
                matrices.pop();
                super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
                return;
            }
            quad(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(BITTEN)), w * 1.25F, h, 0.0F, r, g, b, a, bx, by);
            quad(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(BITTEN)), w * 1.25F, h, -0.01F, 0.35F, 0.02F, 0.1F, a * 0.7F, -bx * 1.6F, -by);
            matrices.pop();
            super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
            return;
        }
        // the glow behind, then the crack itself; a ragged rift is drawn twice a little apart, so its edges will not keep still
        quad(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(GLOW)), w * 2.6F, h * 1.25F, 0.02F, r, g, b, a * (0.55F + 0.15F * MathHelper.sin(t * 0.13F)), 0.0F, 0.0F);
        float jx = jerk * MathHelper.sin(t * 2.3F) + jerk * 0.6F * MathHelper.sin(t * 5.1F), jy = jerk * MathHelper.cos(t * 3.7F);
        quad(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(CRACK)), w, h, 0.0F, r, g, b, a, jx, jy);
        if (jerk > 0.0F) {
            quad(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(CRACK)), w, h, -0.01F, 1.0F, 0.1F, 0.1F, a * 0.6F, -jx * 1.4F, -jy);
        }
        if (look == RiftEntity.SEALED) {
            quad(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(THREADS)), w * 1.15F, h * 1.02F, -0.02F, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F, 0.0F);
        }
        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    private static void quad(MatrixStack matrices, VertexConsumer buf, float w, float h, float z, float r, float g, float b, float a, float dx, float dy) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f n = matrices.peek().getNormalMatrix();
        buf.vertex(m, -w + dx, -h + dy, z).color(r, g, b, a).texture(0.0F, 1.0F).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, 0.0F, 1.0F, 0.0F).next();
        buf.vertex(m, w + dx, -h + dy, z).color(r, g, b, a).texture(1.0F, 1.0F).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, 0.0F, 1.0F, 0.0F).next();
        buf.vertex(m, w - dx, h - dy, z).color(r, g, b, a).texture(1.0F, 0.0F).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, 0.0F, 1.0F, 0.0F).next();
        buf.vertex(m, -w - dx, h - dy, z).color(r, g, b, a).texture(0.0F, 0.0F).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, 0.0F, 1.0F, 0.0F).next();
    }

    @Override
    public Identifier getTexture(RiftEntity entity) {
        return CRACK;
    }
}
