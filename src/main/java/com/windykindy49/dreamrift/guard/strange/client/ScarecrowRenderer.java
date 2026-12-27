package com.windykindy49.dreamrift.guard.strange.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.guard.strange.ScarecrowEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

/** Whoever hangs on the poles, or stands somewhere about them, and the straw on the ground where they have been at work. The poles themselves are a block and nothing more. */
public class ScarecrowRenderer implements BlockEntityRenderer<ScarecrowEntity> {
    private static final Identifier SKIN = Dreamrift.id("textures/entity/scarecrow.png");
    private static final float P = 1.0F / 16.0F;
    private final ScarecrowModel model;

    public ScarecrowRenderer(BlockEntityRendererFactory.Context c) {
        this.model = new ScarecrowModel(c.getLayerModelPart(ScarecrowModel.LAYER));
    }

    /** Whether whoever plays has somebody who stands there before their eyes: before those of their camera, wherever that is. */
    public static boolean before(Vec3d foot) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Camera eye = mc.gameRenderer.getCamera();
        return mc.world != null && mc.getCameraEntity() != null && eye.isReady()
            && ScarecrowEntity.before(mc.world, eye.getPos(), Vec3d.fromPolar(eye.getPitch(), eye.getYaw()), foot, 2.2, mc.getCameraEntity());
    }

    @Override
    public boolean rendersOutsideBoundingBox(ScarecrowEntity s) {
        return true;
    }

    @Override
    public int getRenderDistance() {
        return 128;
    }

    @Override
    public void render(ScarecrowEntity s, float delta, MatrixStack m, VertexConsumerProvider to, int light, int overlay) {
        ScarecrowEntity.Look k = s.shows();
        VertexConsumer buf = to.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN));
        Vec3d at = k.at().subtract(Vec3d.of(s.getPos()));
        m.push();
        m.translate(at.x, at.y, at.z);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - k.yaw()));
        // (on its poles it hangs before them, three texels above the ground)
        m.translate(0.0F, k.out() ? 0.0F : 3.0F * P, k.out() ? 0.0F : -4.0F * P);
        m.translate(0.0F, 1.5F, 0.0F);
        m.scale(-1.0F, -1.0F, 1.0F);
        this.model.pose(k.pose(), k.head());
        this.model.render(m, buf, WorldRenderer.getLightmapCoordinates(s.getWorld(), BlockPos.ofFloored(k.at().add(0.0, 1.2, 0.0))), OverlayTexture.DEFAULT_UV);
        m.pop();
        if (s.straw() != null) {
            Vec3d by = s.straw().subtract(Vec3d.of(s.getPos()));
            m.push();
            m.translate(by.x, by.y + 0.01, by.z);
            strewn(buf, m.peek(), WorldRenderer.getLightmapCoordinates(s.getWorld(), BlockPos.ofFloored(s.straw().add(0.0, 0.3, 0.0))));
            m.pop();
        }
    }

    /** A handful of it, flat on the ground. */
    private static void strewn(VertexConsumer buf, MatrixStack.Entry p, int light) {
        float r = 8.0F * P, u0 = 48.0F / 64.0F, u1 = 1.0F, v0 = 32.0F / 64.0F, v1 = 48.0F / 64.0F;
        float[][] corners = {{-r, r, u0, v1}, {r, r, u1, v1}, {r, -r, u1, v0}, {-r, -r, u0, v0}};
        for (float[] c : corners) {
            buf.vertex(p.getPositionMatrix(), c[0], 0.0F, c[1]).color(255, 255, 255, 255).texture(c[2], c[3]).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(p.getNormalMatrix(), 0.0F, 1.0F, 0.0F).next();
        }
    }
}
