package com.windykindy49.dreamrift.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/**
 * The veil of the Source: where the upper reaches of the plane end, a curtain of pale light stands across everything, from far below the
 * streams to far above them. It is seen from some way off and hangs in folds that move slowly. It is light and nothing else: who may
 * pass it is decided elsewhere.
 */
public final class SourceVeil {
    /** From how far off the veil is seen, how far to either side of the one who looks it is drawn, and how wide one fold of it is. */
    public static final double SEEN = 72.0, SIDE = 64.0, FOLD = 2.0;

    private SourceVeil() {
    }

    public static void init() {
        WorldRenderEvents.LAST.register(context -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.world == null || context.matrixStack() == null || !Plane.is(client.world)) {
                return;
            }
            Vec3d cam = context.camera().getPos();
            double far = Math.sqrt(cam.x * cam.x + cam.z * cam.z), off = Math.abs(far - PlaneField.UPPER);
            if (off > SEEN || far < 1.0) {
                return;
            }
            float near = (float)MathHelper.clamp(1.0 - off / SEEN, 0.0, 1.0);
            float time = (client.world.getTime() + context.tickDelta()) * 0.02F;
            MatrixStack matrices = context.matrixStack();
            matrices.push();
            matrices.translate(-cam.x, -cam.y, -cam.z);
            Matrix4f m = matrices.peek().getPositionMatrix();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(com.mojang.blaze3d.platform.GlStateManager.SrcFactor.SRC_ALPHA, com.mojang.blaze3d.platform.GlStateManager.DstFactor.ONE);
            RenderSystem.disableCull();
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder buffer = tessellator.getBuffer();
            buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
            double r = PlaneField.UPPER + 0.5, angle = Math.atan2(cam.z, cam.x), step = FOLD / r;
            // the folds stand where they stand, whoever looks: they are counted from the east, not from the one who looks
            long first = (long)Math.floor((angle - SIDE / r) / step), last = (long)Math.ceil((angle + SIDE / r) / step);
            // where the plane has a lie to it, the Source lies some forty blocks higher than the middle
            float foot = PlaneField.LEVEL + (PlaneField.relief ? 40.0F : 0.0F), low = foot - (PlaneField.relief ? 62.0F : 42.0F), mid = foot + 6.0F, high = foot + (PlaneField.relief ? 78.0F : 58.0F);
            for (long k = first; k < last; k++) {
                double a0 = k * step, a1 = (k + 1) * step;
                float x0 = (float)(Math.cos(a0) * r), z0 = (float)(Math.sin(a0) * r), x1 = (float)(Math.cos(a1) * r), z1 = (float)(Math.sin(a1) * r);
                float l0 = light(k, time), l1 = light(k + 1, time);
                // it thins out to nothing at either end of what is drawn
                float e0 = (float)MathHelper.clamp(1.0 - Math.abs(a0 - angle) * r / SIDE, 0.0, 1.0), e1 = (float)MathHelper.clamp(1.0 - Math.abs(a1 - angle) * r / SIDE, 0.0, 1.0);
                float s0 = l0 * e0 * (float)Math.sqrt(near) * 0.8F, s1 = l1 * e1 * (float)Math.sqrt(near) * 0.8F;
                // pale gold low down, the green of deep water higher up; nothing at the foot and nothing at the top
                buffer.vertex(m, x0, low, z0).color(1.0F, 0.9F, 0.6F, 0.0F).next();
                buffer.vertex(m, x1, low, z1).color(1.0F, 0.9F, 0.6F, 0.0F).next();
                buffer.vertex(m, x1, mid, z1).color(0.85F, 1.0F, 0.85F, s1).next();
                buffer.vertex(m, x0, mid, z0).color(0.85F, 1.0F, 0.85F, s0).next();
                buffer.vertex(m, x0, mid, z0).color(0.85F, 1.0F, 0.85F, s0).next();
                buffer.vertex(m, x1, mid, z1).color(0.85F, 1.0F, 0.85F, s1).next();
                buffer.vertex(m, x1, high, z1).color(0.35F, 0.95F, 0.8F, 0.0F).next();
                buffer.vertex(m, x0, high, z0).color(0.35F, 0.95F, 0.8F, 0.0F).next();
            }
            tessellator.draw();
            RenderSystem.enableCull();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
            RenderSystem.depthMask(true);
            matrices.pop();
        });
    }

    /** How bright the veil is along one of its folds just now: slow waves of several lengths that pass through one another. */
    private static float light(long fold, float time) {
        float v = 0.5F + 0.22F * MathHelper.sin(fold * 0.37F + time * 1.3F) + 0.18F * MathHelper.sin(fold * 0.11F - time * 0.7F) + 0.1F * MathHelper.sin(fold * 1.9F + time * 2.9F);
        return MathHelper.clamp(v, 0.08F, 1.0F);
    }
}
