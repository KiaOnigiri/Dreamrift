package com.windykindy49.dreamrift.guard.night.client;

import com.windykindy49.dreamrift.guard.night.MoonSeedEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** A seed in flight: a flat picture that is always turned to whoever looks at it, as everything small is that is thrown. */
final class SeedRenderer extends EntityRenderer<MoonSeedEntity> {
    private static final Identifier SKIN = NightGuardsClient.skin("moon_seed");

    SeedRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public Identifier getTexture(MoonSeedEntity seed) {
        return SKIN;
    }

    @Override
    protected int getBlockLight(MoonSeedEntity seed, BlockPos pos) {
        return 15;
    }

    @Override
    public void render(MoonSeedEntity seed, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider to, int light) {
        matrices.push();
        matrices.translate(0.0F, seed.getHeight() * 0.5F, 0.0F);
        matrices.multiply(this.dispatcher.getRotation());
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
        VertexConsumer buf = to.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN));
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f k = matrices.peek().getNormalMatrix();
        corner(buf, m, k, -0.5F, -0.5F, 0.0F, 1.0F, light);
        corner(buf, m, k, 0.5F, -0.5F, 1.0F, 1.0F, light);
        corner(buf, m, k, 0.5F, 0.5F, 1.0F, 0.0F, light);
        corner(buf, m, k, -0.5F, 0.5F, 0.0F, 0.0F, light);
        matrices.pop();
        super.render(seed, yaw, delta, matrices, to, light);
    }

    private static void corner(VertexConsumer buf, Matrix4f m, Matrix3f k, float x, float y, float u, float v, int light) {
        buf.vertex(m, x, y, 0.0F).color(255, 255, 255, 255).texture(u, v).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(k, 0.0F, 1.0F, 0.0F).next();
    }
}
