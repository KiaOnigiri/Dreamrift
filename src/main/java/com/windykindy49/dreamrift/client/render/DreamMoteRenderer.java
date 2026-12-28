package com.windykindy49.dreamrift.client.render;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.entity.DreamMoteEntity;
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

/** A dream in the air: a soft star that faces whoever looks at it, breathing and bobbing. */
public class DreamMoteRenderer extends EntityRenderer<DreamMoteEntity> {
    private static final Identifier TEXTURE = Dreamrift.id("textures/entity/dream_mote.png");
    private static final RenderLayer LAYER = RenderLayer.getEntityTranslucentEmissive(TEXTURE);

    public DreamMoteRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public Identifier getTexture(DreamMoteEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(DreamMoteEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        float age = entity.age + tickDelta + entity.getId() * 7.3F;
        matrices.push();
        matrices.translate(0.0F, 0.3F + MathHelper.sin(age * 0.07F) * 0.12F, 0.0F);
        matrices.multiply(this.dispatcher.getRotation());
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
        VertexConsumer buf = vertexConsumers.getBuffer(LAYER);
        float halo = 0.42F + MathHelper.sin(age * 0.13F) * 0.05F;
        quad(matrices, buf, halo, 0.0F, 0.5F, 0.55F, age * 0.6F);
        quad(matrices, buf, 0.2F + MathHelper.sin(age * 0.21F) * 0.02F, 0.5F, 1.0F, 1.0F, -age * 1.1F);
        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    /** One square of the sheet: the left half is the halo, the right half the bright heart. */
    private static void quad(MatrixStack matrices, VertexConsumer buf, float size, float u0, float u1, float alpha, float spin) {
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(spin));
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f n = matrices.peek().getNormalMatrix();
        int a = (int)(alpha * 255.0F);
        buf.vertex(m, -size, -size, 0.0F).color(255, 255, 255, a).texture(u0, 1.0F).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, 0.0F, 1.0F, 0.0F).next();
        buf.vertex(m, size, -size, 0.0F).color(255, 255, 255, a).texture(u1, 1.0F).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, 0.0F, 1.0F, 0.0F).next();
        buf.vertex(m, size, size, 0.0F).color(255, 255, 255, a).texture(u1, 0.0F).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, 0.0F, 1.0F, 0.0F).next();
        buf.vertex(m, -size, size, 0.0F).color(255, 255, 255, a).texture(u0, 0.0F).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, 0.0F, 1.0F, 0.0F).next();
        matrices.pop();
    }
}
