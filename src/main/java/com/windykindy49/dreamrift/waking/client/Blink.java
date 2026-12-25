package com.windykindy49.dreamrift.waking.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;

/** One's eyes close and open again, and in between something has become other than it was. The lids come together as lids do, soft at the edge; where all that distorts is switched off, it only grows dark and light. */
public final class Blink {
    /** How long the lids take to come down and to go up, in ticks. */
    private static final float DOWN = 4.0F, UP = 8.0F;
    private static final int STRIPS = 28;
    private static boolean on, staged;
    private static float ticks, before, shut;

    private Blink() {
    }

    static void init() {
        HudRenderCallback.EVENT.register(Blink::draw);
    }

    static void begin(int hold) {
        on = true;
        staged = false;
        ticks = before = 0.0F;
        shut = hold;
    }

    static void drop() {
        on = false;
    }

    static void tick(MinecraftClient client) {
        if (!on || staged) {
            return;
        }
        // they do not open on a world that is not there yet
        boolean there = client.world != null && client.player != null && client.world.getChunkManager().isChunkLoaded(client.player.getChunkPos().x, client.player.getChunkPos().z);
        before = ticks;
        if (ticks < DOWN + shut || there) {
            ticks += 1.0F;
        }
        on = ticks <= DOWN + shut + UP;
    }

    /** For whoever stages pictures. */
    public static void stage(float at) {
        on = staged = at >= 0.0F;
        ticks = before = at;
        shut = 4.0F;
    }

    private static float smooth(float x) {
        x = MathHelper.clamp(x, 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    /** How far the lids are down at this moment: with them one's hearing sinks. */
    public static float closed() {
        return !on || staged ? 0.0F : ticks < DOWN + shut ? smooth(ticks / DOWN) : 1.0F - smooth((ticks - DOWN - shut) / UP);
    }

    private static void draw(DrawContext context, float delta) {
        if (!on) {
            return;
        }
        float t = MathHelper.lerp(delta, before, ticks);
        lids(context, t < DOWN + shut ? smooth(t / DOWN) : 1.0F - smooth((t - DOWN - shut) / UP));
    }

    /** Draws the lids over everything, so far shut: not at all at nought, altogether at one. */
    public static void lids(DrawContext context, float close) {
        context.draw();
        float w = context.getScaledWindowWidth(), h = context.getScaledWindowHeight();
        Matrix4f m = context.getMatrices().peek().getPositionMatrix();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        BufferBuilder b = Tessellator.getInstance().getBuffer();
        b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        if (!WakingOptions.lids()) {
            quad(b, m, 0.0F, 0.0F, w, 0.0F, w, h, 0.0F, h, close, close);
        } else {
            // the world pales into the dark a little before the lids meet
            quad(b, m, 0.0F, 0.0F, w, 0.0F, w, h, 0.0F, h, close * close * 0.35F, close * close * 0.35F);
            float soft = h * 0.07F;
            for (int i = 0; i < STRIPS; i++) {
                float x0 = w * i / STRIPS, x1 = w * (i + 1) / STRIPS;
                float u0 = upper((float)i / STRIPS, close) * h, u1 = upper((i + 1.0F) / STRIPS, close) * h, l0 = lower((float)i / STRIPS, close) * h, l1 = lower((i + 1.0F) / STRIPS, close) * h;
                quad(b, m, x0, 0.0F, x1, 0.0F, x1, u1 - soft, x0, u0 - soft, 1.0F, 1.0F);
                quad(b, m, x0, u0 - soft, x1, u1 - soft, x1, u1 + soft, x0, u0 + soft, 1.0F, 0.0F);
                quad(b, m, x0, l0 - soft, x1, l1 - soft, x1, l1 + soft, x0, l0 + soft, 0.0F, 1.0F);
                quad(b, m, x0, l0 + soft, x1, l1 + soft, x1, h, x0, h, 1.0F, 1.0F);
            }
        }
        BufferRenderer.drawWithGlobalProgram(b.end());
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
    }

    /** How far down the upper lid is at this part of the width, of the height of the window; and how far up the lower. The upper does most of the way. */
    private static float upper(float x, float close) {
        float bow = 1.0F - (2.0F * x - 1.0F) * (2.0F * x - 1.0F);
        return MathHelper.lerp(close, -0.12F - 0.16F * bow, 0.68F + 0.1F * bow);
    }

    private static float lower(float x, float close) {
        float bow = 1.0F - (2.0F * x - 1.0F) * (2.0F * x - 1.0F);
        return MathHelper.lerp(close, 1.1F + 0.12F * bow, 0.62F + 0.05F * bow);
    }

    private static void quad(BufferBuilder b, Matrix4f m, float ax, float ay, float bx, float by, float cx, float cy, float dx, float dy, float above, float below) {
        b.vertex(m, ax, ay, 0.0F).color(0.035F, 0.02F, 0.05F, above).next();
        b.vertex(m, bx, by, 0.0F).color(0.035F, 0.02F, 0.05F, above).next();
        b.vertex(m, cx, cy, 0.0F).color(0.035F, 0.02F, 0.05F, below).next();
        b.vertex(m, dx, dy, 0.0F).color(0.035F, 0.02F, 0.05F, below).next();
    }
}
