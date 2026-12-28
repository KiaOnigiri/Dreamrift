package com.windykindy49.dreamrift.client.wonder;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.Dreamrift;
import java.util.function.Consumer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Light, mist and other things without a body: pictures that face the eye, and faces of plain colour that fade out at their edges. */
final class Light {
    /** A star, a round shine, a puff of steam: each of a few whole pixels, and clear in steps; and mist, which is as far as the sky. */
    static final Identifier GLINT = Dreamrift.id("textures/misc/wonder_star.png"), HALO = Dreamrift.id("textures/misc/wonder_shine.png"), PUFF = Dreamrift.id("textures/misc/wonder_puff.png"), MIST = Dreamrift.id("textures/environment/mist.png");

    private Light() {
    }

    /** Pictures that glow: what is drawn is added to what is behind it. */
    static void glow(Identifier picture, Consumer<BufferBuilder> what) {
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(770, 1, 1, 0);
        pictures(picture, what);
    }

    /** Pictures that cover what is behind them. */
    static void cover(Identifier picture, Consumer<BufferBuilder> what) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        pictures(picture, what);
    }

    private static void pictures(Identifier picture, Consumer<BufferBuilder> what) {
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.setShaderTexture(0, picture);
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        what.accept(buf);
        end(buf);
    }

    /** Faces of plain colour; {@code adds} for those of light. */
    static void plain(boolean adds, Consumer<BufferBuilder> what) {
        RenderSystem.enableBlend();
        if (adds) {
            RenderSystem.blendFuncSeparate(770, 1, 1, 0);
        } else {
            RenderSystem.defaultBlendFunc();
        }
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        what.accept(buf);
        end(buf);
    }

    private static void end(BufferBuilder buf) {
        BufferBuilder.BuiltBuffer built = buf.endNullable();
        if (built != null) {
            BufferRenderer.drawWithGlobalProgram(built);
        }
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    /** A picture at a place, turned to the eye, which is the nought of the matrix; {@code half} is half its side. */
    static void facing(BufferBuilder buf, Matrix4f m, Vec3d at, double half, float r, float g, float b, float a) {
        facing(buf, m, at, half, half, 0.0F, r, g, b, a);
    }

    static void facing(BufferBuilder buf, Matrix4f m, Vec3d at, double wide, double tall, float turn, float r, float g, float b, float a) {
        double l = Math.max(at.length(), 1.0E-4), dx = at.x / l, dy = at.y / l, dz = at.z / l, h = Math.sqrt(dx * dx + dz * dz);
        double rx = h < 1.0E-4 ? 1.0 : -dz / h, rz = h < 1.0E-4 ? 0.0 : dx / h;
        // up is square to both the way to it and the right
        double ux = -(dy * rz), uy = dx * rz - dz * rx, uz = dy * rx;
        double ul = Math.sqrt(ux * ux + uy * uy + uz * uz);
        ux /= ul;
        uy /= ul;
        uz /= ul;
        if (uy < 0.0) {
            ux = -ux;
            uy = -uy;
            uz = -uz;
        }
        double c = Math.cos(turn), s = Math.sin(turn);
        double ax = (rx * c + ux * s) * wide, ay = uy * s * wide, az = (rz * c + uz * s) * wide, bx = (-rx * s + ux * c) * tall, by = uy * c * tall, bz = (-rz * s + uz * c) * tall;
        buf.vertex(m, (float)(at.x - ax + bx), (float)(at.y - ay + by), (float)(at.z - az + bz)).texture(0.0F, 0.0F).color(r, g, b, a).next();
        buf.vertex(m, (float)(at.x - ax - bx), (float)(at.y - ay - by), (float)(at.z - az - bz)).texture(0.0F, 1.0F).color(r, g, b, a).next();
        buf.vertex(m, (float)(at.x + ax - bx), (float)(at.y + ay - by), (float)(at.z + az - bz)).texture(1.0F, 1.0F).color(r, g, b, a).next();
        buf.vertex(m, (float)(at.x + ax + bx), (float)(at.y + ay + by), (float)(at.z + az + bz)).texture(1.0F, 0.0F).color(r, g, b, a).next();
    }

    static void corner(BufferBuilder buf, Matrix4f m, double x, double y, double z, float r, float g, float b, float a) {
        buf.vertex(m, (float)x, (float)y, (float)z).color(r, g, b, Math.max(0.0F, Math.min(1.0F, a))).next();
    }

    /** A flat ring that is brightest along the middle of its width and fades to both sides: what something large leaves about itself where it breaks through the mist. */
    static void ring(BufferBuilder buf, Matrix4f m, double x, double y, double z, double cos, double sin, double a0, double b0, double wide, float r, float g, float b, float a) {
        int seg = 48;
        double[] at = {-wide, -wide * 0.4, 0.0, wide * 0.7, wide * 1.9};
        float[] thick = {0.0F, 0.55F * a, a, 0.38F * a, 0.0F};
        for (int i = 0; i < seg; i++) {
            double t0 = Math.PI * 2.0 * i / seg, t1 = Math.PI * 2.0 * (i + 1) / seg;
            for (int k = 0; k + 1 < at.length; k++) {
                corner(buf, m, x, y, z, cos, sin, t0, Math.max(0.0, a0 + at[k]), Math.max(0.0, b0 + at[k]), r, g, b, thick[k]);
                corner(buf, m, x, y, z, cos, sin, t0, Math.max(0.0, a0 + at[k + 1]), Math.max(0.0, b0 + at[k + 1]), r, g, b, thick[k + 1]);
                corner(buf, m, x, y, z, cos, sin, t1, Math.max(0.0, a0 + at[k + 1]), Math.max(0.0, b0 + at[k + 1]), r, g, b, thick[k + 1]);
                corner(buf, m, x, y, z, cos, sin, t1, Math.max(0.0, a0 + at[k]), Math.max(0.0, b0 + at[k]), r, g, b, thick[k]);
            }
        }
    }

    private static void corner(BufferBuilder buf, Matrix4f m, double x, double y, double z, double cos, double sin, double t, double a, double b0, float r, float g, float b, float thick) {
        double lx = Math.cos(t) * a, lz = Math.sin(t) * b0;
        corner(buf, m, x + lx * cos - lz * sin, y, z + lx * sin + lz * cos, r, g, b, thick);
    }

}
