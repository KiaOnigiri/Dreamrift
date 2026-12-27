package com.windykindy49.dreamrift.guard.strange.client;

import com.windykindy49.dreamrift.guard.strange.ShadowShotEntity;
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

/** The shadow of an arrow: its outline and nothing else, with the same seam round it. */
final class ShadowShotRenderer extends EntityRenderer<ShadowShotEntity> {
    private static final Identifier ARROW = new Identifier("textures/entity/projectiles/arrow.png");

    ShadowShotRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public Identifier getTexture(ShadowShotEntity e) {
        return ARROW;
    }

    @Override
    public void render(ShadowShotEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider consumers, int light) {
        m.push();
        m.translate(0.0, e.getHeight() * 0.5, 0.0);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(MathHelper.lerpAngleDegrees(delta, e.prevYaw, e.getYaw())));
        m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-MathHelper.lerp(delta, e.prevPitch, e.getPitch())));
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(45.0F));
        VertexConsumer to = consumers.getBuffer(RenderLayer.getEntityTranslucent(ARROW));
        for (int i = 0; i < 2; i++) {
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(90.0F));
            // the arrow lies along z: its head before
            leaf(to, m, 0.145F, -0.47F, 0.50F, 118, 78, 235, 150, 0xF000F0);
            leaf(to, m, 0.12F, -0.45F, 0.47F, 8, 6, 14, 245, 0);
        }
        m.pop();
        super.render(e, yaw, delta, m, consumers, light);
    }

    private static void leaf(VertexConsumer to, MatrixStack m, float half, float back, float fore, int r, int g, int b, int a, int light) {
        Matrix4f p = m.peek().getPositionMatrix();
        Matrix3f n = m.peek().getNormalMatrix();
        float y = r > 50 ? -0.002F : 0.0F, u1 = 0.5F, v1 = 5.0F / 32.0F;
        corner(to, p, n, -half, y, back, 0.0F, 0.0F, r, g, b, a, light);
        corner(to, p, n, half, y, back, 0.0F, v1, r, g, b, a, light);
        corner(to, p, n, half, y, fore, u1, v1, r, g, b, a, light);
        corner(to, p, n, -half, y, fore, u1, 0.0F, r, g, b, a, light);
    }

    private static void corner(VertexConsumer to, Matrix4f p, Matrix3f n, float x, float y, float z, float u, float v, int r, int g, int b, int a, int light) {
        to.vertex(p, x, y, z).color(r, g, b, a).texture(u, v).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, 0.0F, 1.0F, 0.0F).next();
    }
}
