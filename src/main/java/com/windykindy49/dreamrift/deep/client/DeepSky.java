package com.windykindy49.dreamrift.deep.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepConfig;
import com.windykindy49.dreamrift.deep.DeepField;
import com.windykindy49.dreamrift.deep.White;
import com.windykindy49.dreamrift.deep.vigil.Frame;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.DimensionEffects;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/**
 * What lies about one in the deep where there is nothing: the colour of the water, which is a warm green under the surface, blue lower down and ink at the
 * bottom; the light that falls into it from above; the skin of the ocean; and over it the underside of the plane, whose streams burn across the dark.
 */
public final class DeepSky {
    private static final Identifier SKIN = Dreamrift.id("textures/environment/deep_skin.png"), STREAM = Dreamrift.id("textures/environment/deep_stream.png"), WHALE = Dreamrift.id("textures/environment/far_whale.png"),
        MOTE = Dreamrift.id("textures/environment/star_glint.png");
    /** At these depths the water has these colours: seen level, looking up, looking down; and this much light falls there on everything. */
    private static final float[] AT = {0.0F, 45.0F, 110.0F, 160.0F, 230.0F, 300.0F, 380.0F, 440.0F, 482.0F, 545.0F, 588.0F, 624.0F, 754.0F, 776.0F, 1000.0F};
    private static final int[] LEVEL = {0x2F9C94, 0x23878C, 0x196A86, 0x145480, 0x0E3A6A, 0x0A2650, 0x071633, 0x050D22, 0x334350, 0x44545F, 0x26313B, 0x000000, 0x000000, 0x39444D, 0x39444D};
    private static final int[] UP = {0xBDF4DC, 0x74D6CC, 0x3FA6B8, 0x2F83AE, 0x1F5C94, 0x153F74, 0x0E264E, 0x091630, 0x22323F, 0x5E707C, 0x404E58, 0x000000, 0x000000, 0x0B1015, 0x0B1015};
    private static final int[] DOWN = {0x1C757A, 0x166673, 0x104E6C, 0x0C3E66, 0x092C50, 0x061C3C, 0x041024, 0x0C1824, 0x50616C, 0x2E3A44, 0x0C1116, 0x000000, 0x000000, 0xA6B0B8, 0xA6B0B8};
    private static final int[] LIGHT = {0xA2CAC2, 0x80B0B2, 0x5A8EA2, 0x487698, 0x365A82, 0x2C4A72, 0x263E66, 0x2C4060, 0x6E7E8A, 0x7A8A94, 0x64707C, 0x7C868E, 0x7C868E, 0xA4ACB2, 0xA4ACB2};
    /** The air over the water: the same three, and the light there. */
    private static final int[] OVER = {0x24505E, 0x0A0E28, 0x0C2C36, 0x5C7090};
    /** The air over the white plain; the second sea under it; the inside of his eye: level, up, down, and the light. */
    private static final int[] PLAIN = {0xC6CBD1, 0x3E4852, 0xE6E4DE, 0xE4E6EA}, GOLD = {0xB0803C, 0xF0CE8A, 0x74481C, 0xF0D0A2}, EYE = {0x3A1D0C, 0x4A2810, 0x1C0D07, 0xC79A66};
    /** How far the eye has come into each of the three: it takes a moment, as when one opens one's eyes under water. */
    private static final float[] IN = new float[3], WAS = new float[3];
    private static final float R = 100.0F;
    /** How far one sees in the Silence, in blocks. */
    static final float DARK_AT = 7.5F;

    /** The streams over the water: which way each runs, how far from overhead, how wide, how it bends, how fast. */
    private static final float[][] STREAMS = {{24.0F, 18.0F, 9.0F, 0.3F, 1.0F}, {52.0F, -54.0F, 6.5F, 1.9F, 0.8F}, {-12.0F, 74.0F, 7.0F, 3.4F, 0.7F}, {96.0F, -22.0F, 4.5F, 5.0F, 1.2F}, {140.0F, 118.0F, 8.0F, 0.9F, 0.6F}, {8.0F, -132.0F, 9.0F, 2.6F, 0.6F}};

    private DeepSky() {
    }

    // ---- reckoning
    private static float[] rgb(int hex) {
        return new float[]{(hex >> 16 & 255) / 255.0F, (hex >> 8 & 255) / 255.0F, (hex & 255) / 255.0F};
    }

    static float[] mix(float[] a, float[] b, float t) {
        return new float[]{MathHelper.lerp(t, a[0], b[0]), MathHelper.lerp(t, a[1], b[1]), MathHelper.lerp(t, a[2], b[2])};
    }

    private static float[] at(int[] table, float depth) {
        int i = 0;
        while (i < AT.length - 2 && depth > AT[i + 1]) {
            i++;
        }
        return mix(rgb(table[i]), rgb(table[i + 1]), MathHelper.clamp((depth - AT[i]) / (AT[i + 1] - AT[i]), 0.0F, 1.0F));
    }

    /** Whether the eye is over the water. */
    private static boolean over() {
        return MinecraftClient.getInstance().gameRenderer.getCamera().getPos().y >= Deep.SURFACE - 0.02;
    }

    /** Told once a tick where the eye is. */
    static void tick(MinecraftClient client, boolean here) {
        Vec3d eye = client.gameRenderer.getCamera().getPos();
        boolean within = here && within(eye);
        for (int i = 0; i < 3; i++) {
            boolean is = here && (i == 2 ? within : !within && (i == 0 ? White.airy(eye.y) : White.golden(eye.y)));
            WAS[i] = IN[i];
            IN[i] = MathHelper.clamp(IN[i] + (is ? 0.17F : -0.17F), 0.0F, 1.0F);
        }
    }

    /** Whether a spot is inside of his eye. */
    static boolean within(Vec3d at) {
        double dx = at.x - DeepClient.oceanX - Frame.EYE_X, dy = at.y - Frame.EYE_Y, dz = at.z - 8 - Frame.EYE_Z;
        return DeepClient.here() && dx * dx + dy * dy + dz * dz < 34.0 * 34.0;
    }

    private static float in(int i) {
        return MathHelper.lerp(DeepClient.delta(), WAS[i], IN[i]);
    }

    /** How far one is in the air over the white plain, 0 to 1. */
    static float plain() {
        return in(0);
    }

    static float gold() {
        return in(1);
    }

    /** What lies about one where one looks, whether that is water or air. */
    private static float[] about(float depth, float up) {
        float[] c = water(depth, up);
        for (int i = 0; i < 3; i++) {
            float t = in(i);
            if (t > 0.0F) {
                int[] p = i == 0 ? PLAIN : i == 1 ? GOLD : EYE;
                // (over the plain the dark of the water hangs, and one sees it only when one looks right up)
                c = mix(c, up >= 0.0F ? mix(rgb(p[0]), rgb(p[1]), (float)Math.pow(up, i == 0 ? 1.9 : 1.2)) : mix(rgb(p[0]), rgb(p[2]), (float)Math.pow(-up, 0.8)), t);
            }
        }
        return c;
    }

    /** The colour of the water where one looks, at this depth; up is 1 for straight up, -1 for straight down. */
    public static float[] water(float depth, float up) {
        float[] level = at(LEVEL, depth);
        return up >= 0.0F ? mix(level, at(UP, depth), (float)Math.pow(up, 1.6)) : mix(level, at(DOWN, depth), (float)Math.pow(-up, 0.9));
    }

    /** What everything far off sinks into: the colour that lies behind the middle of the screen. */
    public static float[] fog() {
        float up = -MathHelper.sin(MinecraftClient.getInstance().gameRenderer.getCamera().getPitch() * 0.017453292F);
        float[] c = over() ? mix(rgb(OVER[0]), rgb(up > 0.0F ? OVER[1] : OVER[2]), Math.min(1.0F, Math.abs(up) * 1.3F)) : about(Math.max(0.0F, DeepClient.depth), up * 0.8F);
        float veil = DeepClient.turned(DeepClient.delta()) / 180.0F;
        return veil > 0.0F ? mix(c, rgb(0x0A1830), veil) : c;
    }

    /** How far one sees. */
    public static float sees() {
        float d = DeepClient.depth;
        float far = over() ? 190.0F : d < 150.0F ? MathHelper.lerp(MathHelper.clamp(d / 150.0F, 0.0F, 1.0F), 128.0F, 112.0F) : d < 440.0F ? MathHelper.lerp(MathHelper.clamp((d - 150.0F) / 290.0F, 0.0F, 1.0F), 112.0F, 84.0F)
            : MathHelper.lerp(MathHelper.clamp((d - 440.0F) / 60.0F, 0.0F, 1.0F), 84.0F, 104.0F);
        if (DeepClient.gift(0)) {
            far *= 2.0F;
        }
        // in the Silence light gives out a few steps away from whatever it comes of, and no gift helps against that
        float hush = hush();
        if (hush > 0.0F) {
            far = MathHelper.lerp((float)Math.sqrt(hush), far, DeepClient.inWater() ? DARK_AT : DARK_AT * 3.0F);
        }
        // over the white plain as far as the snow lets one, in the second sea as far as a face goes; in the eye there is a wall soon enough
        float keen = DeepClient.gift(0) ? 1.35F : 1.0F;
        far = MathHelper.lerp(plain(), far, 112.0F * keen);
        far = MathHelper.lerp(gold(), far, 142.0F * keen);
        far = MathHelper.lerp(in(2), far, 96.0F);
        float turned = DeepClient.turned(DeepClient.delta()) / 180.0F;
        return MathHelper.lerp(turned, far, 9.0F);
    }

    /** How far into the Silence the eye is: 0 above it, 1 where there is nothing left but it. */
    public static float hush() {
        // (and near the lowest skin of the water it thins again: there is something white under one)
        return over() ? 0.0F : MathHelper.clamp((DeepClient.depth - 588.0F) / 34.0F, 0.0F, 1.0F) * (1.0F - 0.75F * MathHelper.clamp((DeepClient.depth - 756.0F) / 18.0F, 0.0F, 1.0F)) * (1.0F - plain()) * (1.0F - gold()) * (1.0F - in(2));
    }

    /** The light that is everywhere at this depth without coming from anything. */
    public static float[] light() {
        float[] c = over() ? rgb(OVER[3]) : at(LIGHT, Math.max(0.0F, DeepClient.depth));
        for (int i = 0; i < 3; i++) {
            c = in(i) > 0.0F ? mix(c, rgb((i == 0 ? PLAIN : i == 1 ? GOLD : EYE)[3]), in(i)) : c;
        }
        return DeepClient.gift(0) ? mix(c, new float[]{0.62F, 0.74F, 0.84F}, 0.22F) : c;
    }

    // ---- the start
    public static void init() {
        DimensionRenderingRegistry.registerDimensionEffects(Dreamrift.id("deep"), new DimensionEffects(Float.NaN, false, DimensionEffects.SkyType.NORMAL, false, false) {
            @Override
            public Vec3d adjustFogColor(Vec3d color, float sunHeight) {
                return color;
            }

            @Override
            public boolean useThickFog(int camX, int camY) {
                return false;
            }
        });
        DimensionRenderingRegistry.registerSkyRenderer(Deep.WORLD, DeepSky::render);
        DimensionRenderingRegistry.registerCloudRenderer(Deep.WORLD, context -> { });
        DimensionRenderingRegistry.registerWeatherRenderer(Deep.WORLD, context -> { });
        WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> {
            if (Deep.is(context.world())) {
                DeepWater.render(context);
            }
            Glows.render(context);
            Sparks.render(context);
            Sounded.render(context);
        });
        WorldRenderEvents.AFTER_ENTITIES.register(Sparks::solid);
    }

    // ---- the sphere about one
    private static void render(WorldRenderContext context) {
        Matrix4f m = context.matrixStack().peek().getPositionMatrix();
        float ticks = context.world().getTime() % 720000L + context.tickDelta();
        boolean over = over();
        float depth = Math.max(0.0F, DeepClient.depth);
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        dome(m, over, depth, ticks);
        if (over) {
            RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
            sparks(m, ticks);
            streams(m, ticks, 58.0F, 1.0F);
            // and in the water under them the same once more, broken by the waves
            streams(m, ticks, -58.0F, 0.42F);
        } else {
            whales(m, depth, ticks);
        }
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
    }

    private static final float[] RINGS = {90.0F, 72.0F, 56.0F, 42.0F, 30.0F, 19.0F, 9.0F, 0.0F, -9.0F, -19.0F, -31.0F, -46.0F, -64.0F, -90.0F};

    private static void dome(Matrix4f m, boolean over, float depth, float ticks) {
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        float[][] c = new float[RINGS.length][];
        for (int i = 0; i < RINGS.length; i++) {
            float up = MathHelper.sin(RINGS[i] * 0.017453292F);
            if (over) {
                c[i] = up >= 0.0F ? mix(rgb(OVER[0]), rgb(OVER[1]), (float)Math.pow(up, 0.55)) : mix(rgb(OVER[0]), rgb(OVER[2]), (float)Math.pow(-up, 0.6));
            } else {
                c[i] = about(depth, up);
                // overhead the light of the streams stands in the water as a round of brightness
                float near = MathHelper.clamp(1.0F - depth / 170.0F, 0.0F, 1.0F);
                if (up > 0.0F && near > 0.0F) {
                    c[i] = mix(c[i], new float[]{0.96F, 0.98F, 0.80F}, (float)Math.pow(up, 7.0) * near * near * 0.75F);
                }
            }
        }
        float turned = DeepClient.turned(DeepClient.delta()) / 180.0F;
        for (int i = 0; i < c.length; i++) {
            c[i] = turned > 0.0F ? mix(c[i], rgb(0x0A1830), turned) : c[i];
        }
        int seg = 24;
        for (int r = 0; r + 1 < RINGS.length; r++) {
            for (int s = 0; s < seg; s++) {
                float a0 = s * 360.0F / seg, a1 = (s + 1) * 360.0F / seg;
                put(buf, m, a0, RINGS[r], c[r]);
                put(buf, m, a0, RINGS[r + 1], c[r + 1]);
                put(buf, m, a1, RINGS[r + 1], c[r + 1]);
                put(buf, m, a1, RINGS[r], c[r]);
            }
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }

    private static void put(BufferBuilder buf, Matrix4f m, float az, float el, float[] c) {
        float ce = MathHelper.cos(el * 0.017453292F);
        buf.vertex(m, ce * MathHelper.sin(az * 0.017453292F) * R, MathHelper.sin(el * 0.017453292F) * R, ce * MathHelper.cos(az * 0.017453292F) * R).color(c[0], c[1], c[2], 1.0F).next();
    }

    /** The streams of the plane seen from under it: bands of slow fire that wander across the dark from one rim to the other. */
    private static void streams(Matrix4f m, float ticks, float high, float bright) {
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.setShaderTexture(0, STREAM);
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        boolean below = high < 0.0F;
        for (float[] s : STREAMS) {
            float dx = MathHelper.sin(s[0] * 0.017453292F), dz = MathHelper.cos(s[0] * 0.017453292F);
            int n = 44;
            float step = 13.0F, px = 0.0F, pz = 0.0F, pa = 0.0F;
            for (int i = 0; i <= n; i++) {
                float t = (i - n / 2.0F) * step;
                float bend = s[1] + MathHelper.sin(t * 0.011F + s[3]) * 34.0F + MathHelper.sin(t * 0.031F + s[3] * 2.0F) * 9.0F + (below ? MathHelper.sin(t * 0.35F + ticks * 0.06F) * 1.6F : 0.0F);
                float x = dx * t - dz * bend, z = dz * t + dx * bend;
                float far = MathHelper.sqrt(x * x + z * z);
                float a = MathHelper.clamp(1.0F - (far - 70.0F) / 200.0F, 0.0F, 1.0F) * bright * (0.86F + 0.14F * MathHelper.sin(ticks * 0.02F + s[3] + i * 0.4F));
                if (i > 0) {
                    float u0 = (i - 1) * 0.42F - ticks * 0.0045F * s[4], u1 = i * 0.42F - ticks * 0.0045F * s[4], w = s[2];
                    band(buf, m, px, pz, x, z, high, dx, dz, w * 2.9F, u0, u1, 0.5F, 1.0F, 1.0F, 0.34F, 0.07F, pa * 0.52F, a * 0.52F);
                    band(buf, m, px, pz, x, z, high, dx, dz, w, u0, u1, 0.0F, 0.5F, 1.0F, 0.66F, 0.28F, pa, a);
                }
                px = x;
                pz = z;
                pa = a;
            }
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }

    private static void band(BufferBuilder buf, Matrix4f m, float x0, float z0, float x1, float z1, float y, float dx, float dz, float w, float u0, float u1, float v0, float v1, float r, float g, float b, float a0, float a1) {
        buf.vertex(m, x0 - dz * w, y, z0 + dx * w).texture(u0, v0).color(r, g, b, a0).next();
        buf.vertex(m, x0 + dz * w, y, z0 - dx * w).texture(u0, v1).color(r, g, b, a0).next();
        buf.vertex(m, x1 + dz * w, y, z1 - dx * w).texture(u1, v1).color(r, g, b, a1).next();
        buf.vertex(m, x1 - dz * w, y, z1 + dx * w).texture(u1, v0).color(r, g, b, a1).next();
    }

    /** What falls from the streams: sparks that go out long before they reach the water. */
    private static void sparks(Matrix4f m, float ticks) {
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.setShaderTexture(0, MOTE);
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        for (int i = 0; i < 46; i++) {
            float life = 240.0F + i * 37 % 160, t = (ticks + i * 91) % life / life;
            int turn = (int)((ticks + i * 91) / life);
            float az = DeepField.hash(41L + i, turn, 3) % 36000L / 100.0F, el = 18.0F + (DeepField.hash(43L + i, turn, 5) & 0xFFFFL) / 65535.0F * 50.0F - t * 14.0F;
            float a = MathHelper.sin(t * 3.1416F) * 0.85F, s = 0.7F + (i % 5) * 0.16F;
            float ar = az * 0.017453292F, er = el * 0.017453292F, ce = MathHelper.cos(er), se = MathHelper.sin(er), sa = MathHelper.sin(ar), ca = MathHelper.cos(ar);
            float cx = ce * sa * R, cy = se * R, cz = ce * ca * R, rx = ca * s, rz = -sa * s, ux = -se * sa * s, uy = ce * s, uz = -se * ca * s;
            buf.vertex(m, cx - rx + ux, cy + uy, cz - rz + uz).texture(0.0F, 0.0F).color(1.0F, 0.74F, 0.40F, a).next();
            buf.vertex(m, cx - rx - ux, cy - uy, cz - rz - uz).texture(0.0F, 1.0F).color(1.0F, 0.74F, 0.40F, a).next();
            buf.vertex(m, cx + rx - ux, cy - uy, cz + rz - uz).texture(1.0F, 1.0F).color(1.0F, 0.74F, 0.40F, a).next();
            buf.vertex(m, cx + rx + ux, cy + uy, cz + rz + uz).texture(1.0F, 0.0F).color(1.0F, 0.74F, 0.40F, a).next();
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }

    /** Far off, at the very edge of what the water lets one see, somebody huge goes by. */
    private static void whales(Matrix4f m, float depth, float ticks) {
        float seen = MathHelper.clamp((depth - 25.0F) / 60.0F, 0.0F, 1.0F) * (depth > 740.0F ? 0.0F : 1.0F);
        if (seen <= 0.0F) {
            return;
        }
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.setShaderTexture(0, WHALE);
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        for (int i = 0; i < 3; i++) {
            float life = 2600.0F + i * 900.0F, t = (ticks + i * 1430.0F) % life / life;
            int turn = (int)((ticks + i * 1430.0F) / life);
            boolean back = (DeepField.hash(7L + i, turn, 1) & 1L) == 0L;
            float az = (DeepField.hash(9L + i, turn, 2) & 0xFFFFL) / 65535.0F * 360.0F + (back ? -1.0F : 1.0F) * (t - 0.5F) * 84.0F;
            float el = -12.0F + (DeepField.hash(11L + i, turn, 4) & 0xFFFFL) / 65535.0F * 34.0F + MathHelper.sin(ticks * 0.006F + i) * 1.6F;
            float size = 27.0F - i * 6.0F, up = MathHelper.sin(el * 0.017453292F);
            float[] behind = water(depth, up), dark = mix(behind, at(DOWN, depth), 0.55F);
            float a = MathHelper.sin(t * 3.1416F) * seen * 0.62F, turnBy = MathHelper.sin(ticks * 0.009F + i * 2.0F) * 4.0F;
            hang(buf, m, az, el, size, size * 0.5F, turnBy, dark[0], dark[1], dark[2], a, back ? 1.0F : 0.0F, back ? 0.0F : 1.0F);
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }

    private static void hang(BufferBuilder buf, Matrix4f m, float az, float el, float w, float h, float turn, float r, float g, float b, float a, float u0, float u1) {
        float ar = az * 0.017453292F, er = el * 0.017453292F, tr = turn * 0.017453292F;
        float ce = MathHelper.cos(er), se = MathHelper.sin(er), sa = MathHelper.sin(ar), ca = MathHelper.cos(ar), ct = MathHelper.cos(tr), st = MathHelper.sin(tr);
        float rx = ca * ct - se * sa * st, ry = ce * st, rz = -sa * ct - se * ca * st, ux = -ca * st - se * sa * ct, uy = ce * ct, uz = sa * st - se * ca * ct;
        float cx = ce * sa * R, cy = se * R, cz = ce * ca * R;
        buf.vertex(m, cx - rx * w + ux * h, cy - ry * w + uy * h, cz - rz * w + uz * h).texture(u0, 0.0F).color(r, g, b, a).next();
        buf.vertex(m, cx - rx * w - ux * h, cy - ry * w - uy * h, cz - rz * w - uz * h).texture(u0, 1.0F).color(r, g, b, a).next();
        buf.vertex(m, cx + rx * w - ux * h, cy + ry * w - uy * h, cz + rz * w - uz * h).texture(u1, 1.0F).color(r, g, b, a).next();
        buf.vertex(m, cx + rx * w + ux * h, cy + ry * w + uy * h, cz + rz * w + uz * h).texture(u1, 0.0F).color(r, g, b, a).next();
    }

    static boolean swaying() {
        return DeepConfig.sway;
    }

    static Identifier skin() {
        return SKIN;
    }
}
