package com.windykindy49.dreamrift.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Onirite seen through stone: to one who has the last star of the Interpreter, each crystal near shows as a faint lit shape, whatever lies between. */
public final class OreGlint {
    private OreGlint() {
    }

    public static void init() {
        WorldRenderEvents.LAST.register(context -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (ClientDream.ores.isEmpty() || client.world == null || client.world.getTime() > ClientDream.oresUntil || context.matrixStack() == null) {
                return;
            }
            Vec3d cam = context.camera().getPos();
            MatrixStack matrices = context.matrixStack();
            matrices.push();
            matrices.translate(-cam.x, -cam.y, -cam.z);
            Matrix4f m = matrices.peek().getPositionMatrix();
            float pulse = 0.55F + 0.25F * MathHelper.sin((client.world.getTime() + context.tickDelta()) * 0.12F);
            RenderSystem.disableDepthTest();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableCull();
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder buffer = tessellator.getBuffer();
            // a soft body of light
            buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
            for (BlockPos pos : ClientDream.ores) {
                float x0 = pos.getX() + 0.2F, y0 = pos.getY() + 0.2F, z0 = pos.getZ() + 0.2F, x1 = pos.getX() + 0.8F, y1 = pos.getY() + 0.8F, z1 = pos.getZ() + 0.8F;
                float a = 0.3F * pulse;
                float[][] faces = {{x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0}, {x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1}, {x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0},
                    {x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0}, {x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1}, {x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1}};
                for (float[] f : faces) {
                    for (int v = 0; v < 4; v++) {
                        buffer.vertex(m, f[v * 3], f[v * 3 + 1], f[v * 3 + 2]).color(0.45F, 0.95F, 0.9F, a).next();
                    }
                }
            }
            tessellator.draw();
            // and its edges, brighter
            buffer.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
            for (BlockPos pos : ClientDream.ores) {
                float x0 = pos.getX() + 0.12F, y0 = pos.getY() + 0.12F, z0 = pos.getZ() + 0.12F, x1 = pos.getX() + 0.88F, y1 = pos.getY() + 0.88F, z1 = pos.getZ() + 0.88F;
                float[][] corners = {{x0, y0, z0}, {x1, y0, z0}, {x1, y0, z1}, {x0, y0, z1}, {x0, y1, z0}, {x1, y1, z0}, {x1, y1, z1}, {x0, y1, z1}};
                int[][] edges = {{0, 1}, {1, 2}, {2, 3}, {3, 0}, {4, 5}, {5, 6}, {6, 7}, {7, 4}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
                for (int[] e : edges) {
                    buffer.vertex(m, corners[e[0]][0], corners[e[0]][1], corners[e[0]][2]).color(0.6F, 1.0F, 0.95F, pulse).next();
                    buffer.vertex(m, corners[e[1]][0], corners[e[1]][1], corners[e[1]][2]).color(0.6F, 1.0F, 0.95F, pulse).next();
                }
            }
            tessellator.draw();
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            RenderSystem.enableDepthTest();
            matrices.pop();
        });
    }
}
