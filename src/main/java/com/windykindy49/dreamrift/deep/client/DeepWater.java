package com.windykindy49.dreamrift.deep.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepField;
import com.windykindy49.dreamrift.deep.White;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** The skin of the ocean, one sheet as far as one sees, and the shafts of light that come down through it. */
final class DeepWater {
    private static final int CELL = 6, CELLS = 26;

    private DeepWater() {
    }

    /** A skin of the water: how high it lies; what it looks like from below: its body, how much of that one sees, the light that goes over it, how much of that; the same from above; and how far off one sees it from either side. */
    private record Sheet(double y, float[] below, float belowBody, float[] belowLight, float belowShine, float[] above, float aboveBody, float[] aboveLight, float aboveShine, float reachBelow, float reachAbove) {
    }

    /** The uppermost, which the streams of the plane shine on (its colours are reckoned apart); the lowest skin of the first water, dark to look up at and pale to look down on; and that of the second sea, in the holes of the plain. */
    private static final Sheet TOP = new Sheet(Deep.SURFACE, null, 0.0F, null, 0.0F, null, 0.0F, null, 0.0F, 156.0F, 156.0F),
        LOWEST = new Sheet(White.SKIN, new float[]{0.045F, 0.06F, 0.08F}, 0.80F, new float[]{0.62F, 0.70F, 0.76F}, 0.30F, new float[]{0.72F, 0.77F, 0.81F}, 0.42F, new float[]{0.80F, 0.86F, 0.90F}, 0.34F, 156.0F, 40.0F),
        SECOND = new Sheet(White.WATER + 0.9, new float[]{0.92F, 0.66F, 0.32F}, 0.34F, new float[]{1.0F, 0.90F, 0.62F}, 0.42F, new float[]{0.44F, 0.25F, 0.09F}, 0.55F, new float[]{1.0F, 0.80F, 0.46F}, 0.55F, 140.0F, 120.0F);

    static void render(WorldRenderContext context) {
        Vec3d cam = context.camera().getPos();
        BellRenderer.beams(context.matrixStack(), cam);
        double up = Deep.SURFACE - cam.y;
        float ticks = context.world().getTime() % 720000L + context.tickDelta();
        MatrixStack matrices = context.matrixStack();
        Matrix4f m = matrices.peek().getPositionMatrix();
        if (up <= 150.0) {
            begin();
            if (up > 0.02) {
                shafts(m, cam, ticks, (float)up);
            }
            skin(m, cam, ticks, (float)up, TOP);
            end();
            return;
        }
        double low = White.SKIN - cam.y, second = SECOND.y - cam.y;
        boolean inside = DeepSky.within(cam);
        if (!inside && (low < 0.0 ? -low < LOWEST.reachAbove : low < 96.0)) {
            begin();
            skin(m, cam, ticks, (float)low, LOWEST);
            end();
        }
        if (!inside && low > 0.0) {
            begin();
            if (second > 0.02) {
                shafts(m, cam, ticks, (float)second);
            }
            skin(m, cam, ticks, (float)second, SECOND);
            end();
        }
    }

    private static void begin() {
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
    }

    private static void end() {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
    }

    private static float wave(double x, double z, float t) {
        return DeepSky.swaying() ? 0.05F * MathHelper.sin((float)(x * 0.42) + t * 0.05F) + 0.05F * MathHelper.sin((float)(z * 0.37 + x * 0.13) - t * 0.041F) : 0.0F;
    }

    private static void skin(Matrix4f m, Vec3d cam, float ticks, float up, Sheet of) {
        boolean under = up > 0.0F;
        double bx = Math.floor(cam.x / CELL) * CELL, bz = Math.floor(cam.z / CELL) * CELL;
        float reach = CELL * CELLS, sees = Math.min(under ? of.reachBelow : of.reachAbove, under ? Math.max(40.0F, DeepSky.sees() * 0.98F) : reach);
        // first the body of it: from above a dark mirror one looks a little way into, from below a bright ceiling
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.setShaderTexture(0, DeepSky.skin());
        for (int pass = 0; pass < 3; pass++) {
            BufferBuilder buf = Tessellator.getInstance().getBuffer();
            buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
            if (pass == 0) {
                RenderSystem.defaultBlendFunc();
            } else {
                RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
            }
            float scale = pass == 2 ? 1.0F / 13.0F : 1.0F / 8.0F, su = pass == 2 ? -0.0011F : 0.0009F, sv = pass == 2 ? 0.0007F : 0.0012F;
            for (int i = -CELLS; i < CELLS; i++) {
                for (int j = -CELLS; j < CELLS; j++) {
                    double x0 = bx + i * CELL, z0 = bz + j * CELL;
                    double mx = x0 + CELL / 2.0 - cam.x, mz = z0 + CELL / 2.0 - cam.z;
                    if (mx * mx + mz * mz + up * up > (sees + CELL) * (sees + CELL)) {
                        continue;
                    }
                    corner(buf, m, x0, z0, cam, ticks, up, sees, pass, scale, su, sv, of);
                    corner(buf, m, x0, z0 + CELL, cam, ticks, up, sees, pass, scale, su, sv, of);
                    corner(buf, m, x0 + CELL, z0 + CELL, cam, ticks, up, sees, pass, scale, su, sv, of);
                    corner(buf, m, x0 + CELL, z0, cam, ticks, up, sees, pass, scale, su, sv, of);
                }
            }
            BufferRenderer.drawWithGlobalProgram(buf.end());
        }
    }

    private static void corner(BufferBuilder buf, Matrix4f m, double x, double z, Vec3d cam, float ticks, float up, float sees, int pass, float scale, float su, float sv, Sheet of) {
        float px = (float)(x - cam.x), pz = (float)(z - cam.z), py = up + wave(x, z, ticks) - 0.02F;
        float far = MathHelper.sqrt(px * px + py * py + pz * pz), fade = MathHelper.clamp(1.0F - far / sees, 0.0F, 1.0F);
        fade = MathHelper.sqrt(fade);
        if (of == SECOND && up < 0.0F) {
            // (what lies far off under the plain is under it, whether the game has got to drawing the plain there or not)
            float end = Math.max(40.0F, Math.min(104.0F, net.minecraft.client.MinecraftClient.getInstance().options.getClampedViewDistance() * 16.0F - 16.0F));
            fade *= MathHelper.clamp((end - MathHelper.sqrt(px * px + pz * pz)) / 34.0F, 0.0F, 1.0F);
        }
        // how steeply one looks at it here: 1 straight on, 0 along it
        float steep = Math.min(1.0F, Math.abs(py) / Math.max(0.5F, far));
        float r, g, b, a;
        if (of.below != null) {
            boolean under = up > 0.0F;
            float[] c = under ? pass == 0 ? of.below : of.belowLight : pass == 0 ? of.above : of.aboveLight;
            r = c[0];
            g = c[1];
            b = c[2];
            a = pass == 0 ? fade * (under ? of.belowBody : of.aboveBody) * (0.55F + 0.45F * steep) : fade * (under ? of.belowShine : of.aboveShine) * (pass == 1 ? 1.0F : 0.7F) * (0.40F + 0.60F * steep);
        } else if (up > 0.0F) {
            if (pass == 0) {
                float lit = 0.35F + 0.65F * steep;
                r = 0.30F * lit + 0.20F * steep;
                g = 0.80F * lit + 0.14F * steep;
                b = 0.76F * lit + 0.06F * steep;
                a = fade * (0.22F + 0.14F * steep);
            } else {
                r = 0.86F;
                g = 1.0F;
                b = 0.80F;
                // close under it the net of light is wide and faint
                a = fade * (pass == 1 ? 0.36F : 0.26F) * (0.45F + 0.55F * steep) * Math.min(1.0F, 0.45F + up / 40.0F);
            }
        } else if (pass == 0) {
            r = 0.05F;
            g = 0.20F;
            b = 0.25F;
            a = fade * (0.30F + 0.34F * steep);
        } else {
            r = 1.0F;
            g = 0.80F;
            b = 0.52F;
            a = fade * (pass == 1 ? 0.15F : 0.11F) * (1.0F - 0.55F * steep);
        }
        double u = x * scale + ticks * su, v = z * scale + ticks * sv;
        buf.vertex(m, px, py, pz).texture((float)(u - Math.floor(cam.x * scale)), (float)(v - Math.floor(cam.z * scale))).color(r, g, b, a).next();
    }

    /** Where a stream burns right over the water its light comes down in it, a slanting shaft that widens and goes out below. */
    private static void shafts(Matrix4f m, Vec3d cam, float ticks, float up) {
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        int grid = 13, n = 6;
        long x0 = Math.floorDiv((long)Math.floor(cam.x), grid), z0 = Math.floorDiv((long)Math.floor(cam.z), grid);
        for (long i = x0 - n; i <= x0 + n; i++) {
            for (long j = z0 - n; j <= z0 + n; j++) {
                double c = DeepField.chance(5L, (int)i, (int)j);
                if (c > 0.34) {
                    continue;
                }
                double x = i * grid + DeepField.chance(6L, (int)i, (int)j) * grid, z = j * grid + DeepField.chance(7L, (int)i, (int)j) * grid;
                float px = (float)(x - cam.x), pz = (float)(z - cam.z), far = MathHelper.sqrt(px * px + pz * pz);
                float breath = DeepSky.swaying() ? 0.55F + 0.45F * MathHelper.sin(ticks * 0.017F + (float)c * 60.0F) : 0.8F;
                float a = 0.115F * breath * MathHelper.clamp(1.0F - far / (n * grid), 0.0F, 1.0F) * MathHelper.clamp((far - 1.5F) / 5.0F, 0.0F, 1.0F);
                if (a < 0.004F) {
                    continue;
                }
                float wide = 1.1F + (float)c * 6.0F, len = 46.0F + (float)(c * 170.0);
                // it leans all one way, as what falls from one side does
                float lx = len * 0.24F, lz = len * 0.10F;
                float sx = -pz / Math.max(1.0F, far), sz = px / Math.max(1.0F, far);
                for (int k = 0; k < 2; k++) {
                    float w = wide * (k == 0 ? 1.0F : 0.42F), strong = k == 0 ? a : a * 0.9F;
                    buf.vertex(m, px - sx * w * 0.6F, up, pz - sz * w * 0.6F).color(0.86F, 1.0F, 0.80F, 0.0F).next();
                    buf.vertex(m, px, up, pz).color(0.90F, 1.0F, 0.80F, strong).next();
                    buf.vertex(m, px + lx, up - len, pz + lz).color(0.45F, 0.95F, 0.85F, 0.0F).next();
                    buf.vertex(m, px + lx - sx * w * 1.5F, up - len, pz + lz - sz * w * 1.5F).color(0.45F, 0.95F, 0.85F, 0.0F).next();
                    buf.vertex(m, px, up, pz).color(0.90F, 1.0F, 0.80F, strong).next();
                    buf.vertex(m, px + sx * w * 0.6F, up, pz + sz * w * 0.6F).color(0.86F, 1.0F, 0.80F, 0.0F).next();
                    buf.vertex(m, px + lx + sx * w * 1.5F, up - len, pz + lz + sz * w * 1.5F).color(0.45F, 0.95F, 0.85F, 0.0F).next();
                    buf.vertex(m, px + lx, up - len, pz + lz).color(0.45F, 0.95F, 0.85F, 0.0F).next();
                }
            }
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }
}
