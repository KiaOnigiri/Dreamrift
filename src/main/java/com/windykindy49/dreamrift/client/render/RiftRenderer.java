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
 * A rift: a crack of light standing in the air, always turned to whoever looks at it. A quiet one burns evenly and warm; the way back is blue, the way deeper green. A ragged
 * one, over a nightmare, is red and its edges jerk. A sealed one has gone grey and is sewn over with threads. A fading one flickers and shrinks.
 */
public class RiftRenderer extends EntityRenderer<RiftEntity> {
    /** Each look has a picture of its own, 28 pixels by 48 and a sixteenth of a block to the pixel, and a colour for the air about it. */
    private enum Look {
        QUIET("rift", 0xFBD35A), BACK("rift_back", 0x96B6F4), DEEPER("rift_deeper", 0x6BDCB6), RAGGED("rift_ragged", 0xE0503E), SEALED("rift_sealed", 0x9A94B8),
        /** What is left of a rift the Eater bit through. */
        BITTEN("rift_bitten", 0x5C3FA5);

        final Identifier picture;
        final float r, g, b;

        Look(String name, int air) {
            this.picture = Dreamrift.id("textures/entity/" + name + ".png");
            this.r = (air >> 16 & 255) / 255.0F;
            this.g = (air >> 8 & 255) / 255.0F;
            this.b = (air & 255) / 255.0F;
        }
    }

    private static final float WIDE = 0.875F, TALL = 1.5F;
    private static final RenderLayer GLOW = RenderLayer.getEntityTranslucentEmissive(Dreamrift.id("textures/entity/rift_glow.png")), THREADS = RenderLayer.getEntityCutoutNoCull(Dreamrift.id("textures/entity/rift_threads.png"));
    private final net.minecraft.client.render.block.BlockRenderManager blocks;

    public RiftRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.blocks = context.getBlockRenderManager();
    }

    private static Look look(RiftEntity entity) {
        int kind = entity.getKind();
        return switch (entity.getLook()) {
            case RiftEntity.BITTEN -> Look.BITTEN;
            case RiftEntity.RAGGED -> Look.RAGGED;
            case RiftEntity.SEALED -> Look.SEALED;
            default -> kind == RiftEntity.DEEPER ? Look.DEEPER : kind == RiftEntity.RETURN || kind == RiftEntity.SHALLOWER || kind == RiftEntity.WAY_OUT ? Look.BACK : Look.QUIET;
        };
    }

    @Override
    public void render(RiftEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        float t = entity.age + tickDelta;
        if (entity.getKind() == RiftEntity.MAW) {
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-entity.getBearing()));
            MawMesh.draw(matrices, vertexConsumers, this.blocks, t, light);
            matrices.pop();
            super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
            return;
        }
        Look look = look(entity);
        float a = 1.0F, w = WIDE * (1.0F + MathHelper.sin(t * 0.09F) * 0.05F), h = TALL;
        if (entity.getLook() == RiftEntity.FADING) {
            float blink = 0.5F + 0.5F * MathHelper.sin(t * 1.3F);
            a = 0.25F + 0.75F * blink;
            w *= 0.55F + 0.3F * blink;
            h *= 0.8F;
        }
        matrices.push();
        matrices.translate(0.0F, 1.3125F, 0.0F);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-this.dispatcher.camera.getYaw()));
        if (entity.getKind() == RiftEntity.DEEPER) {
            // the second rift hangs the other way up, and does not hang quite still
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F + MathHelper.sin(t * 0.05F) * 9.0F));
        }
        float jx = 0.0F, jy = 0.0F;
        if (look == Look.RAGGED || look == Look.BITTEN) {
            // drawn twice, a little apart: its edges will not keep still
            float jerk = look == Look.RAGGED ? 0.09F : 0.05F;
            jx = jerk * MathHelper.sin(t * 2.3F) + jerk * 0.6F * MathHelper.sin(t * 5.1F);
            jy = jerk * MathHelper.cos(t * 3.7F);
            quad(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(look.picture)), w, h, 0.01F, 1.0F, 1.0F, 1.0F, a * 0.6F, -jx * 1.4F, -jy);
        }
        if (look != Look.BITTEN) {
            // (about a bitten one there is no glow: what there was to shine has been eaten)
            quad(matrices, vertexConsumers.getBuffer(GLOW), w, h, 0.02F, look.r, look.g, look.b, a * (0.24F + 0.06F * MathHelper.sin(t * 0.13F)), 0.0F, 0.0F);
        }
        quad(matrices, vertexConsumers.getBuffer(a < 1.0F ? RenderLayer.getEntityTranslucentEmissive(look.picture) : RenderLayer.getEntityCutoutNoCull(look.picture)), w, h, 0.0F, 1.0F, 1.0F, 1.0F, a, jx, jy);
        if (look == Look.SEALED) {
            quad(matrices, vertexConsumers.getBuffer(THREADS), w, h, -0.02F, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F, 0.0F);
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
        return look(entity).picture;
    }
}
