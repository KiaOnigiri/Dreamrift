package com.windykindy49.dreamrift.hotel.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

/** What a guest above the sixtieth number sees with their own eyes and no other: a dial that goes by when the hands of a clock are put back or on, and them with it; and the inside of a suitcase that is shut over them. */
final class LateEyes {
    private static final Identifier DIAL = Dreamrift.id("textures/entity/hotel_ghost_dial.png"), HANDS = Dreamrift.id("textures/entity/hotel_ghost_hands.png"), LINING = Dreamrift.id("textures/gui/hotel_lining.png"),
        VIGNETTE = Dreamrift.id("textures/gui/drowsy_vignette.png");
    /** For how long a dial goes by, in milliseconds. */
    private static final float LASTS = 1150.0F;
    private static long since = Long.MIN_VALUE;
    private static boolean back;

    private LateEyes() {
    }

    static void turns(boolean goesBack) {
        since = Util.getMeasuringTimeMs();
        back = goesBack;
    }

    static void forget() {
        since = Long.MIN_VALUE;
    }

    private static float part(float t, float from, float to) {
        float k = MathHelper.clamp((t - from) / (to - from), 0.0F, 1.0F);
        return k * k * (3.0F - 2.0F * k);
    }

    // ------------------------------------------------------------------------------------------------ the dial

    /** Two rings of thirteen hours one within the other, turned against each other, and hands that run round and slow down. It comes nearer all the while and is gone before it is in the way. */
    static void render(DrawContext context, int w, int h) {
        if (since == Long.MIN_VALUE) {
            return;
        }
        float t = (Util.getMeasuringTimeMs() - since) / LASTS;
        if (t >= 1.0F || t < 0.0F) {
            since = Long.MIN_VALUE;
            return;
        }
        float there = part(t, 0.0F, 0.12F) * (1.0F - part(t, 0.42F, 1.0F)), way = back ? -1.0F : 1.0F;
        // (whoever has asked the game for no distortion has a dial that stands where it is)
        float moves = (float)(0.25 + 0.75 * MinecraftClient.getInstance().options.getDistortionEffectScale().getValue());
        float ran = 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t), size = h * (0.36F + 0.26F * t * moves);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        context.setShaderColor(0.16F, 0.08F, 0.34F, there * 0.75F);
        context.drawTexture(VIGNETTE, 0, 0, 0.0F, 0.0F, w, h, w, h);
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        RenderSystem.disableCull();
        MatrixStack m = context.getMatrices();
        m.push();
        m.translate(w / 2.0F, h / 2.0F, 0.0F);
        picture(context, DIAL, 40.0F * way * ran * moves, -size, -size, size, size, 0.0F, 0.0F, 1.0F, 1.0F, there * 0.62F);
        picture(context, DIAL, -64.0F * way * ran * moves, -size * 0.60F, -size * 0.60F, size * 0.60F, size * 0.60F, 0.0F, 0.0F, 1.0F, 1.0F, there * 0.40F);
        // (the long one goes round thirteen times as fast as the short one)
        picture(context, HANDS, 74.0F * way * ran, -size * 0.0575F, -size * 0.46F, size * 0.0575F, 0.0F, 0.0F, 0.0F, 0.5F, 1.0F, there * 0.80F);
        picture(context, HANDS, 962.0F * way * ran, -size * 0.075F, -size * 0.60F, size * 0.075F, 0.0F, 0.5F, 0.0F, 1.0F, 1.0F, there * 0.80F);
        m.pop();
        RenderSystem.enableCull();
        RenderSystem.defaultBlendFunc();
        context.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static void picture(DrawContext context, Identifier from, float degrees, float x0, float y0, float x1, float y1, float u0, float v0, float u1, float v1, float alpha) {
        MatrixStack m = context.getMatrices();
        m.push();
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(degrees));
        BufferBuilder b = HotelEyes.cut(context, from);
        RenderSystem.setShaderColor(0.86F, 0.72F, 1.0F, alpha);
        HotelEyes.strip(b, m.peek().getPositionMatrix(), x0, y0, x1, y1, u0, v0, u1, v1);
        BufferRenderer.drawWithGlobalProgram(b.end());
        m.pop();
    }

    // ------------------------------------------------------------------------------------------------ the inside of a case

    /** One tile of the lining, and how high the edge of leather is. */
    private static final int TILE = 64, EDGE = 14;

    /** The lid comes down and the other half comes up, quilted both of them; between them a line of light, narrower and narrower; then the lock. k: how far it is shut. */
    static void lining(DrawContext context, int w, int h, float k) {
        // (it falls faster the farther it has come, and jumps back a little when it has met)
        float f = MathHelper.clamp(k * k * (2.2F - 1.2F * k), 0.0F, 1.0F);
        int half = h / 2 + 1, up = Math.round(f * half), down = h - Math.round(f * (h - half));
        MatrixStack m = context.getMatrices();
        Matrix4f at = m.peek().getPositionMatrix();
        if (up <= 0) {
            return;
        }
        BufferBuilder b = HotelEyes.cut(context, LINING);
        for (int x = -(TILE - w / 2 % TILE); x < w; x += TILE) {
            for (int i = 0; up - EDGE - i * TILE > 0; i++) {
                tile(b, at, x, up - EDGE - (i + 1) * TILE, TILE, TILE, 0, 0);
            }
            for (int i = 0; down + EDGE + i * TILE < h; i++) {
                tile(b, at, x, down + EDGE + i * TILE, TILE, TILE, 0, 64);
            }
            tile(b, at, x, up - EDGE, TILE, EDGE, 64, 0);
            tile(b, at, x, down, TILE, EDGE, 64, 16);
        }
        // the lock in the middle, as it looks from within: its plate above, its tongue below; and a hinge far out on either side
        tile(b, at, w / 2 - 18, up - EDGE - 6, 36, 20, 64, 32);
        tile(b, at, w / 2 - 18, down, 36, 20, 64, 52);
        for (int side = -1; side <= 1; side += 2) {
            int x = w / 2 + side * (int)(w * 0.36F) - 7;
            tile(b, at, x, up - EDGE - 2, 14, 16, 102, 32);
            tile(b, at, x, down, 14, 16, 102, 52);
        }
        BufferRenderer.drawWithGlobalProgram(b.end());
        BufferBuilder s = HotelEyes.shades();
        // each half is darker the farther it is from the gap; and both throw their shadow on what is still to be seen
        float deep = 0.30F + 0.42F * f;
        HotelEyes.shade(s, at, 0, up - h, w, up - EDGE, 0.95F, 0.95F, deep * 0.45F, deep * 0.45F);
        HotelEyes.shade(s, at, 0, down + EDGE, w, down + h, deep * 0.45F, deep * 0.45F, 0.95F, 0.95F);
        if (down > up) {
            int fall = Math.min(26, (down - up) / 2 + 1);
            HotelEyes.shade(s, at, 0, up, w, up + fall, 0.62F, 0.62F, 0.0F, 0.0F);
            HotelEyes.shade(s, at, 0, down - fall, w, down, 0.0F, 0.0F, 0.50F, 0.50F);
        }
        BufferRenderer.drawWithGlobalProgram(s.end());
        int a = (int)(f * f * 110.0F);
        context.fill(0, 0, w, h, a << 24 | 0x0A0508);
    }

    private static void tile(BufferBuilder b, Matrix4f at, int x, int y, int wide, int high, int u, int v) {
        HotelEyes.strip(b, at, x, y, x + wide, y + high, u / 128.0F, v / 128.0F, (u + wide) / 128.0F, (v + high) / 128.0F);
    }
}
