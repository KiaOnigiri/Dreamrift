package com.windykindy49.dreamrift.waking.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** What is wrong in the sky of a false morning: a great pale moon by day, or a seam, where the one half of it is sewn to the other. */
public final class SkyOddities {
    private static final Identifier MOON = Dreamrift.id("textures/environment/waking_moon.png");

    private SkyOddities() {
    }

    /** Called when the sky is drawn and nothing before it yet. */
    public static void draw(MatrixStack matrices, float delta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (WakingClient.kind == 0 || client.world == null) {
            return;
        }
        WakingClient.Shown moon = WakingClient.odd("moon_day"), seam = WakingClient.odd("sky_seam");
        if (moon == null && seam == null) {
            return;
        }
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        if (moon != null) {
            matrices.push();
            matrices.multiply(RotationAxis.NEGATIVE_Y.rotationDegrees(moon.told.getFloat("yaw") + 180.0F));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(moon.told.getFloat("pitch")));
            Matrix4f m = matrices.peek().getPositionMatrix();
            RenderSystem.setShader(GameRenderer::getPositionTexProgram);
            RenderSystem.setShaderTexture(0, MOON);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 0.82F);
            BufferBuilder b = Tessellator.getInstance().getBuffer();
            b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
            float k = 17.0F;
            b.vertex(m, -k, k, -100.0F).texture(0.0F, 0.0F).next();
            b.vertex(m, -k, -k, -100.0F).texture(0.0F, 1.0F).next();
            b.vertex(m, k, -k, -100.0F).texture(1.0F, 1.0F).next();
            b.vertex(m, k, k, -100.0F).texture(1.0F, 0.0F).next();
            BufferRenderer.drawWithGlobalProgram(b.end());
            matrices.pop();
        }
        if (seam != null) {
            seam(matrices.peek().getPositionMatrix(), seam);
        }
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
    }

    /** From horizon to horizon over the place that was told: a fine dark line, and slanting stitches across it. */
    private static void seam(Matrix4f m, WakingClient.Shown s) {
        Vec3d top = Vec3d.fromPolar(-s.told.getFloat("pitch"), s.told.getFloat("yaw")), side = top.crossProduct(new Vec3d(0.0, 1.0, 0.0)).normalize();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        BufferBuilder b = Tessellator.getInstance().getBuffer();
        b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        Vec3d before = null;
        for (int k = -44; k <= 44; k++) {
            double a = Math.toRadians(k * 2.0), bow = Math.sin(k * 0.21) * 0.35;
            Vec3d p = top.multiply(Math.cos(a)).add(side.multiply(Math.sin(a))).multiply(100.0).add(0.0, bow, 0.0);
            if (p.y < -4.0) {
                before = null;
                continue;
            }
            float shown = (float)MathHelper.clamp(p.y / 14.0, 0.0, 1.0);
            Vec3d along = side.multiply(Math.cos(a)).subtract(top.multiply(Math.sin(a))), across = along.crossProduct(p.normalize()).normalize();
            if (before != null) {
                bar(b, m, before, p, across.multiply(0.13), 0.16F, 0.19F, 0.3F, 0.5F * shown);
                bar(b, m, before.add(across.multiply(0.3)), p.add(across.multiply(0.3)), across.multiply(0.1), 1.0F, 1.0F, 1.0F, 0.24F * shown);
            }
            // a stitch
            Vec3d from = p.add(across.multiply(1.15)).subtract(along.multiply(0.5)), to = p.subtract(across.multiply(1.15)).add(along.multiply(0.5));
            bar(b, m, from, to, along.multiply(0.15), 0.96F, 0.9F, 0.74F, 0.85F * shown);
            before = p;
        }
        BufferRenderer.drawWithGlobalProgram(b.end());
    }

    private static void bar(BufferBuilder b, Matrix4f m, Vec3d p, Vec3d q, Vec3d w, float r, float g, float bl, float a) {
        for (Vec3d v : new Vec3d[]{p.add(w), q.add(w), q.subtract(w), p.subtract(w)}) {
            b.vertex(m, (float)v.x, (float)v.y, (float)v.z).color(r, g, bl, a).next();
        }
    }
}
