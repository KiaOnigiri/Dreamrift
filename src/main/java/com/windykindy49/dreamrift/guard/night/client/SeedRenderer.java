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
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** A seed in flight: a grain with a tuft of light behind it, as a dandelion's has, spinning about its way. */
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
        float t = seed.age + delta;
        matrices.push();
        matrices.translate(0.0, seed.getHeight() * 0.5, 0.0);
        FlowerRenderer.shine(matrices, to, Vec3d.ZERO, 0.42F + 0.05F * MathHelper.sin(t * 0.9F), 0.62F, 0.70F, 0.84F, 1.0F, this.dispatcher.getRotation());
        // (all of it is light: whichever way a leaf of it is turned just now, it is lit from above)
        Matrix3f k = new Matrix3f(matrices.peek().getNormalMatrix());
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(MathHelper.lerpAngleDegrees(delta, seed.prevYaw, seed.getYaw())));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-MathHelper.lerp(delta, seed.prevPitch, seed.getPitch())));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(t * 24.0F));
        // the way it flies is on z now: the grain before, the tuft behind; three leaves of a picture that cross
        VertexConsumer buf = to.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN));
        for (int i = 0; i < 3; i++) {
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(i * 60.0F));
            Matrix4f m = matrices.peek().getPositionMatrix();
            float half = 3.5F / 16.0F, back = -9.0F / 16.0F, fore = 3.0F / 16.0F;
            corner(buf, m, k, -half, back, 0.0F, 0.0F);
            corner(buf, m, k, half, back, 0.0F, 7.0F / 16.0F);
            corner(buf, m, k, half, fore, 12.0F / 16.0F, 7.0F / 16.0F);
            corner(buf, m, k, -half, fore, 12.0F / 16.0F, 0.0F);
            matrices.pop();
        }
        matrices.pop();
        super.render(seed, yaw, delta, matrices, to, light);
    }

    private static void corner(VertexConsumer buf, Matrix4f m, Matrix3f k, float x, float z, float u, float v) {
        buf.vertex(m, x, 0.0F, z).color(255, 255, 255, 255).texture(u, v).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(k, 0.0F, 1.0F, 0.0F).next();
    }
}
