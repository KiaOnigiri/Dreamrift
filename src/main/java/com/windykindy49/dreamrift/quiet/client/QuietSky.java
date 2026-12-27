package com.windykindy49.dreamrift.quiet.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.quiet.QuietWorld;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.gl.VertexBuffer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.DimensionEffects;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import org.joml.Matrix4f;

/**
 * The night over an island. The moon is the clock: it hangs in the south, great and round, with a sleeping face on it, and two hands go round it. As the night goes on the sky changes, and in
 * the east it grows light in the end. Far off other islands hang with other houses on them, and there one window after another goes dark.
 *
 * <p>And the whole of it is what one sees from under shut lids. When whoever is watched over starts in their sleep, a thin light runs along the rim of the sky; when they wake, the lids open.
 */
final class QuietSky {
    private static final Identifier MOON = Dreamrift.id("textures/environment/quiet_moon.png"), AWAKE = Dreamrift.id("textures/environment/quiet_moon_awake.png");
    private static final Identifier HANDS = Dreamrift.id("textures/environment/quiet_hands.png"), RING = Dreamrift.id("textures/environment/quiet_ring.png");
    private static final Identifier FAR = Dreamrift.id("textures/environment/quiet_far.png"), LIT = Dreamrift.id("textures/environment/quiet_far_lit.png"), CLOUD = Dreamrift.id("textures/environment/quiet_cloud.png");
    private static final Identifier HALO = Dreamrift.id("textures/environment/moon_halo.png"), GLINT = Dreamrift.id("textures/environment/star_glint.png"), MIST = Dreamrift.id("textures/environment/mist.png");
    private static final float R = 100.0F, DEG = 0.017453292F;
    /** How high the moon hangs, in degrees; it is the same as {@link com.windykindy49.dreamrift.quiet.QuietNet#SKY}. */
    private static final float HIGH = 35.52F, SIZE = 25.0F;

    /** From straight overhead to straight underfoot, in degrees. */
    private static final float[] RING_AT = {90.0F, 48.0F, 20.0F, 6.0F, -2.0F, -14.0F, -40.0F, -90.0F};
    /** What colours the sky has: at so many minutes after ten, from overhead to underfoot. */
    private static final float[] WHEN = {-70.0F, -34.0F, -4.0F, 60.0F, 180.0F, 320.0F, 415.0F, 462.0F, 492.0F, 530.0F};
    private static final int[][] SKY = {
        {0x2A3A74, 0x4C5E9C, 0x8E80AC, 0xE2A484, 0xC08C8C, 0x5C5C8C, 0x2C325C, 0x161A34},
        {0x182450, 0x2A3A72, 0x565A94, 0x96708E, 0x705F8A, 0x34396A, 0x191F44, 0x0C1026},
        {0x10183E, 0x1C2858, 0x35437A, 0x5A5F92, 0x444B80, 0x232C58, 0x111838, 0x080C1E},
        {0x0A1030, 0x141D48, 0x263260, 0x3C4778, 0x2D3866, 0x182146, 0x0C122C, 0x060918},
        {0x070A22, 0x0E1438, 0x1A2450, 0x2A3562, 0x1F2A54, 0x111838, 0x090D22, 0x050712},
        {0x08081F, 0x100F34, 0x1E1D4C, 0x322F66, 0x262555, 0x141336, 0x0A0920, 0x050512},
        {0x0C1332, 0x18244E, 0x303D70, 0x4C5688, 0x3A447A, 0x1E2850, 0x0F1530, 0x080B1C},
        {0x223464, 0x3E5690, 0x7C7CB0, 0xD49A94, 0xB08296, 0x565A8C, 0x2A3260, 0x161B38},
        {0x46689F, 0x7494C6, 0xBFA6BC, 0xFFC28E, 0xE2A698, 0x8E86AC, 0x4C5486, 0x262C52},
        {0x5F92D8, 0x8AB4EA, 0xC8D8EC, 0xFFEBC8, 0xEAD8CC, 0xAAB8D8, 0x6E82B0, 0x465684}};
    private static final float[] LAMP = {1.0F, 0.90F, 0.70F}, DAY = {1.0F, 0.97F, 0.90F};

    private static VertexBuffer stars;
    private static final float[][] BRIGHT = new float[58][], CLOUDS = new float[7][];
    /** The other islands: which way, how high, how large, which of the four; and how much earlier than on the others it grows dark there. */
    private static final float[][] ISLES = {{58.0F, -4.0F, 11.5F, 0, 0}, {118.0F, -9.0F, 8.0F, 1, 60}, {171.0F, -3.0F, 13.0F, 2, -40}, {228.0F, -11.0F, 7.5F, 3, 90}, {262.0F, 1.0F, 6.0F, 1, 20}, {309.0F, -6.5F, 10.0F, 0, -70},
        {338.0F, -13.0F, 6.5F, 2, 40}};

    static {
        Random r = Random.create(2205L);
        for (int i = 0; i < BRIGHT.length; i++) {
            BRIGHT[i] = new float[]{r.nextFloat() * 360.0F, (float)Math.toDegrees(Math.asin(r.nextFloat() * 1.5F - 0.5F)), 0.8F + r.nextFloat() * r.nextFloat() * 1.7F, r.nextFloat() * 6.28F, 0.6F + r.nextFloat() * 1.8F};
        }
        for (int i = 0; i < CLOUDS.length; i++) {
            CLOUDS[i] = new float[]{i * 360.0F / CLOUDS.length + r.nextFloat() * 30.0F, 12.0F + r.nextFloat() * 34.0F, 30.0F + r.nextFloat() * 22.0F, i % 3, 0.7F + r.nextFloat() * 0.6F};
        }
    }

    private QuietSky() {
    }

    static void init() {
        DimensionRenderingRegistry.registerDimensionEffects(Dreamrift.id("quiet"), new DimensionEffects(Float.NaN, false, DimensionEffects.SkyType.NORMAL, false, false) {
            @Override
            public Vec3d adjustFogColor(Vec3d color, float sunHeight) {
                float[] c = mix(at(5, 0.0F, late(0.0F)), at(3, 0.0F, late(0.0F)), 0.35F);
                float o = open(0.0F);
                return new Vec3d(MathHelper.lerp(o, c[0], LAMP[0]), MathHelper.lerp(o, c[1], LAMP[1]), MathHelper.lerp(o, c[2], LAMP[2]));
            }

            @Override
            public boolean useThickFog(int camX, int camY) {
                return false;
            }
        });
        DimensionRenderingRegistry.registerSkyRenderer(QuietWorld.WORLD, QuietSky::render);
        DimensionRenderingRegistry.registerCloudRenderer(QuietWorld.WORLD, context -> { });
    }

    // ------------------------------------------------------------------------------------------------ what colour, and how much light

    private static float[] rgb(int hex) {
        return new float[]{(hex >> 16 & 255) / 255.0F, (hex >> 8 & 255) / 255.0F, (hex & 255) / 255.0F};
    }

    private static float[] mix(float[] a, float[] b, float t) {
        return new float[]{a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
    }

    /** By what the sky goes: the clock, till the night is over; then it hurries on into the morning. */
    private static float late(float delta) {
        // (he who comes at the end brings the morning along, a piece with every crow)
        float m = MathHelper.lerp(QuietClient.dawn(delta), QuietClient.minutes(delta), 520.0F);
        if (QuietClient.ended == 1) {
            float u = MathHelper.clamp((QuietClient.endedFor + delta) / 100.0F, 0.0F, 1.0F);
            return MathHelper.lerp(u * u * (3.0F - 2.0F * u), Math.max(m, 400.0F), 530.0F);
        }
        return m;
    }

    /** The colour of one ring of the sky, over towards {@code az}: in the east it grows light first. */
    private static float[] at(int ring, float az, float late) {
        float east = 0.5F + 0.5F * MathHelper.cos((az - 90.0F) * DEG);
        // (and in the evening it stays light longest in the west)
        float m = late > 380.0F ? late - (1.0F - east) * 34.0F : late < 0.0F ? late + (east - 0.5F) * 30.0F * Math.min(1.0F, -late / 20.0F) : late;
        int k = 0;
        while (k < WHEN.length - 2 && m > WHEN[k + 1]) {
            k++;
        }
        return mix(rgb(SKY[k][ring]), rgb(SKY[k + 1][ring]), MathHelper.clamp((m - WHEN[k]) / (WHEN[k + 1] - WHEN[k]), 0.0F, 1.0F));
    }

    /** How dark it is: 1 at night, 0 by day. */
    private static float night(float late) {
        return Math.min(MathHelper.clamp((late + 62.0F) / 54.0F, 0.0F, 1.0F), 1.0F - MathHelper.clamp((late - 405.0F) / 66.0F, 0.0F, 1.0F));
    }

    /** How far the lids are open, 0 to 1. */
    private static float open(float delta) {
        if (QuietClient.ended != 2) {
            return 0.0F;
        }
        float u = MathHelper.clamp((QuietClient.endedFor + delta - 4.0F) / 34.0F, 0.0F, 1.0F);
        return u * u * (3.0F - 2.0F * u);
    }

    // ------------------------------------------------------------------------------------------------ the picture

    static void render(WorldRenderContext context) {
        if (stars == null) {
            build();
        }
        MatrixStack matrices = context.matrixStack();
        float delta = context.tickDelta(), ticks = context.world().getTime() + delta, late = late(delta), night = night(late);
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        Matrix4f m = matrices.peek().getPositionMatrix();
        dome(m, late);
        if (night > 0.01F) {
            RenderSystem.blendFuncSeparate(770, 1, 1, 0);
            matrices.push();
            // the stars go round a point in the north, as they do; slowly, a sixth of a round in a night
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-52.0F));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-late * 0.13F));
            RenderSystem.setShaderColor(0.86F * night, 0.90F * night, 1.0F * night, 1.0F);
            stars.bind();
            stars.draw(matrices.peek().getPositionMatrix(), context.projectionMatrix(), GameRenderer.getPositionProgram());
            VertexBuffer.unbind();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            begin(GLINT);
            for (int i = 0; i < BRIGHT.length; i++) {
                float[] s = BRIGHT[i];
                float a = (0.5F + 0.5F * MathHelper.sin(ticks * 0.05F * s[4] + s[3])) * night;
                float warm = i % 4 == 0 ? 1.0F : 0.0F;
                hang(matrices.peek().getPositionMatrix(), s[0], s[1], s[2], s[2], 0.0F, 0.92F, 0.93F - 0.1F * warm, 1.0F - 0.3F * warm, a, 0.0F, 0.0F, 1.0F, 1.0F);
            }
            end();
            matrices.pop();
        }
        float day = MathHelper.clamp((late - 436.0F) / 80.0F, 0.0F, 1.0F);
        if (day > 0.0F) {
            // where the sun comes up
            RenderSystem.blendFuncSeparate(770, 1, 1, 0);
            begin(HALO);
            hang(m, 90.0F, -9.0F + day * 11.0F, 60.0F, 38.0F, 0.0F, 1.0F, 0.70F, 0.40F, day * 0.42F, 0.0F, 0.0F, 1.0F, 1.0F);
            hang(m, 90.0F, -9.0F + day * 11.0F, 15.0F, 15.0F, 0.0F, 1.0F, 0.90F, 0.66F, day * 0.8F, 0.0F, 0.0F, 1.0F, 1.0F);
            end();
        }
        moon(m, late, night, ticks, delta);
        clouds(m, late, night, ticks);
        RenderSystem.defaultBlendFunc();
        isles(m, late, night, ticks);
        mist(m, late, context.camera().getPos(), ticks);
        lids(m, delta);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
    }

    private static void dome(Matrix4f m, float late) {
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        int seg = 36;
        for (int ring = 0; ring + 1 < RING_AT.length; ring++) {
            for (int s = 0; s < seg; s++) {
                float a0 = s * 360.0F / seg, a1 = (s + 1) * 360.0F / seg;
                spot(buf, m, ring, a0, late);
                spot(buf, m, ring + 1, a0, late);
                spot(buf, m, ring + 1, a1, late);
                spot(buf, m, ring, a1, late);
            }
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }

    private static void spot(BufferBuilder buf, Matrix4f m, int ring, float az, float late) {
        float[] c = at(ring, az, late);
        float el = RING_AT[ring];
        // (about the moon the sky is a little lighter)
        float near = Math.max(0.0F, MathHelper.cos(el * DEG) * MathHelper.cos(az * DEG) * MathHelper.cos(HIGH * DEG) + MathHelper.sin(el * DEG) * MathHelper.sin(HIGH * DEG));
        float glow = near * near * near * near * 0.10F * night(late);
        buf.vertex(m, sx(az, el), sy(el), sz(az, el)).color(Math.min(1.0F, c[0] + glow * 0.7F), Math.min(1.0F, c[1] + glow * 0.8F), Math.min(1.0F, c[2] + glow), 1.0F).next();
    }

    private static void moon(Matrix4f m, float late, float night, float ticks, float delta) {
        float struck = (QuietClient.stroke + delta) / 24.0F, bright = struck < 1.0F ? (1.0F - struck) * (1.0F - struck) : 0.0F;
        // it trembles a little on every stroke
        float sway = struck < 1.0F ? MathHelper.sin(struck * 34.0F) * bright * 1.6F : 0.0F, there = 0.25F + 0.75F * night;
        RenderSystem.blendFuncSeparate(770, 1, 1, 0);
        begin(HALO);
        float breath = 1.0F + MathHelper.sin(ticks * 0.02F) * 0.03F;
        hang(m, 0.0F, HIGH, SIZE * 2.3F * breath, SIZE * 2.3F * breath, 0.0F, 0.62F, 0.72F, 1.0F, (0.34F + bright * 0.5F) * there, 0.0F, 0.0F, 1.0F, 1.0F);
        hang(m, 0.0F, HIGH, SIZE * 1.45F, SIZE * 1.45F, 0.0F, 1.0F, 0.94F, 0.82F, (0.22F + bright * 0.5F) * there, 0.0F, 0.0F, 1.0F, 1.0F);
        end();
        if (struck < 1.0F) {
            // each stroke goes out from it in a ring
            begin(RING);
            float wide = SIZE * (1.02F + struck * 1.5F);
            hang(m, 0.0F, HIGH, wide, wide, 0.0F, 0.86F, 0.90F, 1.0F, bright * 0.75F, 0.0F, 0.0F, 1.0F, 1.0F);
            end();
        }
        RenderSystem.defaultBlendFunc();
        boolean awake = QuietClient.ended == 2 && QuietClient.endedFor > 2;
        begin(awake ? AWAKE : MOON);
        float lit = 0.90F + bright * 0.10F;
        hang(m, 0.0F, HIGH, SIZE, SIZE, sway, lit, lit, lit, there, 0.0F, 0.0F, 1.0F, 1.0F);
        end();
        begin(HANDS);
        // (whoever wakes with a start has lost the hour: the hands run on)
        float now = QuietClient.minutes(delta) + (QuietClient.ended == 1 ? late - Math.max(400.0F, QuietClient.minutes(delta)) : QuietClient.ended == 2 ? (QuietClient.endedFor + delta) * 3.0F : 0.0F);
        hang(m, 0.0F, HIGH, SIZE, SIZE, sway + (10.0F + now / 60.0F) * 30.0F, 1.0F, 1.0F, 1.0F, there, 0.0F, 0.0F, 0.5F, 1.0F);
        hang(m, 0.0F, HIGH, SIZE, SIZE, sway + now * 6.0F, 1.0F, 1.0F, 1.0F, there, 0.5F, 0.0F, 1.0F, 1.0F);
        end();
    }

    /** Long thin clouds go by before the moon, lit along their upper edge. */
    private static void clouds(Matrix4f m, float late, float night, float ticks) {
        RenderSystem.defaultBlendFunc();
        begin(CLOUD);
        for (float[] c : CLOUDS) {
            float az = c[0] + ticks * 0.0075F * c[4];
            float[] sky = at(2, az, late), tint = mix(sky, new float[]{0.80F, 0.84F, 1.0F}, 0.20F + 0.35F * (1.0F - night));
            float v = c[3] / 3.0F;
            hang(m, az, c[1], c[2], c[2] * 0.25F, 0.0F, tint[0], tint[1], tint[2], 0.55F, 0.0F, v, 1.0F, v + 1.0F / 3.0F);
        }
        end();
    }

    /** Whether there is light in a window yet over there: three, two, one, none; and in the morning one after another again. */
    private static int windows(float late, float sooner) {
        float m = late + sooner;
        return late > 440.0F ? Math.max(0, 3 - (int)((late - 440.0F + sooner * 0.2F) / 18.0F)) : MathHelper.clamp((int)((m + 60.0F) / 95.0F), 0, 3);
    }

    private static void isles(Matrix4f m, float late, float night, float ticks) {
        for (int pass = 0; pass < 2; pass++) {
            if (pass == 1) {
                RenderSystem.blendFuncSeparate(770, 1, 1, 0);
            }
            begin(pass == 0 ? FAR : LIT);
            for (int i = 0; i < ISLES.length; i++) {
                float[] s = ISLES[i];
                float el = s[1] + MathHelper.sin(ticks * 0.006F + i * 2.1F) * 0.7F, v = s[3] / 4.0F;
                float[] air = at(3, s[0], late);
                if (pass == 0) {
                    // what is far off is of the colour of the air before it
                    float far = MathHelper.clamp(1.15F - s[2] * 0.055F, 0.25F, 0.8F), light = 0.55F + 0.45F * (1.0F - night);
                    float[] c = mix(new float[]{light, light, light}, new float[]{air[0] * 1.6F, air[1] * 1.6F, air[2] * 1.6F}, far);
                    hang(m, s[0], el, s[2], s[2] * 0.75F, 0.0F, Math.min(1.0F, c[0]), Math.min(1.0F, c[1]), Math.min(1.0F, c[2]), 1.0F, 0.0F, v, 1.0F, v + 0.25F);
                } else {
                    int out = windows(late, s[4]);
                    if (out < 3 && night > 0.05F) {
                        float flicker = 0.88F + 0.12F * MathHelper.sin(ticks * 0.13F + i * 1.7F) * MathHelper.sin(ticks * 0.031F + i);
                        hang(m, s[0], el, s[2], s[2] * 0.75F, 0.0F, 1.0F, 0.95F, 0.86F, flicker * night, out / 3.0F, v, (out + 1) / 3.0F, v + 0.25F);
                    }
                }
            }
            end();
        }
        RenderSystem.defaultBlendFunc();
    }

    /** What lies under all of it: a sea of mist, a long way down. */
    private static void mist(Matrix4f m, float late, Vec3d cam, float ticks) {
        float y = (float)Math.min(-6.0 - cam.y, -5.0);
        float[] radius = {0.0F, 45.0F, 100.0F, 170.0F, 260.0F}, thick = {1.0F, 1.0F, 0.85F, 0.45F, 0.0F};
        begin(MIST);
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        for (int layer = 0; layer < 2; layer++) {
            float[] c = mix(at(layer == 0 ? 5 : 3, 180.0F, late), new float[]{0.62F, 0.68F, 0.90F}, layer == 0 ? 0.10F : 0.22F);
            float tile = layer == 0 ? 120.0F : 52.0F, du = (float)(cam.x % tile / tile) + ticks * (layer == 0 ? 0.00022F : -0.00038F), dv = (float)(cam.z % tile / tile) + ticks * (layer == 0 ? 0.00014F : 0.0003F);
            float a = layer == 0 ? 0.62F : 0.34F, h = y - layer * 3.0F;
            for (int ring = 0; ring + 1 < radius.length; ring++) {
                for (int s = 0; s < 24; s++) {
                    float a0 = s * MathHelper.TAU / 24.0F, a1 = (s + 1) * MathHelper.TAU / 24.0F;
                    mistAt(buf, m, radius[ring], a0, h, tile, du, dv, c, a * thick[ring]);
                    mistAt(buf, m, radius[ring + 1], a0, h, tile, du, dv, c, a * thick[ring + 1]);
                    mistAt(buf, m, radius[ring + 1], a1, h, tile, du, dv, c, a * thick[ring + 1]);
                    mistAt(buf, m, radius[ring], a1, h, tile, du, dv, c, a * thick[ring]);
                }
            }
        }
        end();
    }

    private static void mistAt(BufferBuilder buf, Matrix4f m, float radius, float angle, float y, float tile, float du, float dv, float[] c, float a) {
        float x = MathHelper.cos(angle) * radius, z = MathHelper.sin(angle) * radius;
        buf.vertex(m, x, y, z).texture(x / tile + du, z / tile + dv).color(c[0], c[1], c[2], a).next();
    }

    /** The lids. Shut fast in a deep sleep; in a light one they do not quite meet, and at every start a line of light runs between them. And then they open. */
    private static void lids(Matrix4f m, float delta) {
        float open = open(delta), deep = MathHelper.lerp(delta, QuietClient.depthBefore, QuietClient.depth), start = MathHelper.lerp(delta, QuietClient.startBefore, QuietClient.start);
        float light = QuietClient.ended == 1 ? 0.0F : MathHelper.clamp((0.30F - deep) / 0.30F, 0.0F, 1.0F) * 0.62F + start * 0.75F;
        float wide = open > 0.0F ? 1.2F + open * open * 460.0F : 0.35F + MathHelper.clamp((0.30F - deep) / 0.30F, 0.0F, 1.0F) * 1.5F + start * 2.2F;
        light = Math.max(MathHelper.clamp(light, 0.0F, 0.9F), open > 0.0F ? Math.min(1.0F, 0.5F + open * 2.0F) : 0.0F);
        if (light <= 0.01F) {
            return;
        }
        if (open > 0.0F) {
            RenderSystem.defaultBlendFunc();
        } else {
            RenderSystem.blendFuncSeparate(770, 1, 1, 0);
        }
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        float[] c = mix(LAMP, DAY, open);
        float[] at = open > 0.0F ? new float[]{-1.75F, -0.75F, 0.75F, 1.75F} : new float[]{-4.2F, -0.45F, 0.45F, 4.2F}, a = {0.0F, light, light, 0.0F};
        for (int s = 0; s < 48; s++) {
            float a0 = s * 7.5F, a1 = a0 + 7.5F;
            for (int k = 0; k < 3; k++) {
                lid(buf, m, a0, at[k] * width(a0, wide, open), c, a[k]);
                lid(buf, m, a0, at[k + 1] * width(a0, wide, open), c, a[k + 1]);
                lid(buf, m, a1, at[k + 1] * width(a1, wide, open), c, a[k + 1]);
                lid(buf, m, a1, at[k] * width(a1, wide, open), c, a[k]);
            }
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }

    /** An eye is widest in its middle, and that is under the moon; its corners are in the north. */
    private static float width(float az, float wide, float open) {
        float u = 0.5F + 0.5F * MathHelper.cos(az * DEG);
        return wide * MathHelper.lerp(open, 0.10F + 0.90F * u, 0.45F + 0.55F * u);
    }

    private static void lid(BufferBuilder buf, Matrix4f m, float az, float el, float[] c, float a) {
        float e = MathHelper.clamp(el, -90.0F, 90.0F);
        buf.vertex(m, sx(az, e) * 0.98F, sy(e) * 0.98F, sz(az, e) * 0.98F).color(c[0], c[1], c[2], a).next();
    }

    // ------------------------------------------------------------------------------------------------ how it is drawn

    private static void begin(Identifier texture) {
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.setShaderTexture(0, texture);
        Tessellator.getInstance().getBuffer().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
    }

    private static void end() {
        BufferRenderer.drawWithGlobalProgram(Tessellator.getInstance().getBuffer().end());
    }

    private static float sx(float az, float el) {
        return MathHelper.cos(el * DEG) * MathHelper.sin(az * DEG) * R;
    }

    private static float sy(float el) {
        return MathHelper.sin(el * DEG) * R;
    }

    private static float sz(float az, float el) {
        return MathHelper.cos(el * DEG) * MathHelper.cos(az * DEG) * R;
    }

    /** A flat picture hung on the sky, the right way round for whoever looks at it; {@code w} and {@code h} are half its sizes, {@code turn} turns it the way a clock goes, in degrees. */
    private static void hang(Matrix4f m, float az, float el, float w, float h, float turn, float r, float g, float b, float a, float u0, float v0, float u1, float v1) {
        double ar = Math.toRadians(az), er = Math.toRadians(el), t = Math.toRadians(turn);
        double dx = Math.cos(er) * Math.sin(ar), dy = Math.sin(er), dz = Math.cos(er) * Math.cos(ar);
        double rx = -Math.cos(ar), rz = Math.sin(ar), ux = -Math.sin(er) * Math.sin(ar), uy = Math.cos(er), uz = -Math.sin(er) * Math.cos(ar);
        double c = Math.cos(t), s = Math.sin(t);
        // (its own right, and its own top, turned)
        float ax = (float)((rx * c - ux * s) * w), ay = (float)(-uy * s * w), az2 = (float)((rz * c - uz * s) * w);
        float bx = (float)((rx * s + ux * c) * h), by = (float)(uy * c * h), bz = (float)((rz * s + uz * c) * h);
        float cx = (float)(dx * R), cy = (float)(dy * R), cz = (float)(dz * R);
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.vertex(m, cx - ax + bx, cy - ay + by, cz - az2 + bz).texture(u0, v0).color(r, g, b, a).next();
        buf.vertex(m, cx - ax - bx, cy - ay - by, cz - az2 - bz).texture(u0, v1).color(r, g, b, a).next();
        buf.vertex(m, cx + ax - bx, cy + ay - by, cz + az2 - bz).texture(u1, v1).color(r, g, b, a).next();
        buf.vertex(m, cx + ax + bx, cy + ay + by, cz + az2 + bz).texture(u1, v0).color(r, g, b, a).next();
    }

    private static void build() {
        stars = new VertexBuffer(VertexBuffer.Usage.STATIC);
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        Random random = Random.create(5012L);
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION);
        for (int i = 0; i < 2200; i++) {
            double x = random.nextFloat() * 2.0F - 1.0F, y = random.nextFloat() * 2.0F - 1.0F, z = random.nextFloat() * 2.0F - 1.0F, size = 0.10F + random.nextFloat() * random.nextFloat() * 0.24F, q = x * x + y * y + z * z;
            if (q >= 1.0 || q <= 0.01) {
                continue;
            }
            double inv = 100.0 / Math.sqrt(q), yaw = Math.atan2(x, z), pitch = Math.atan2(Math.sqrt(x * x + z * z), y), roll = random.nextDouble() * Math.PI * 2.0;
            for (int v = 0; v < 4; v++) {
                double a = ((v & 2) - 1) * size, b = ((v + 1 & 2) - 1) * size, c = a * Math.cos(roll) - b * Math.sin(roll), d = b * Math.cos(roll) + a * Math.sin(roll);
                double e = c * Math.sin(pitch), f = -c * Math.cos(pitch);
                buf.vertex(x * inv + f * Math.sin(yaw) - d * Math.cos(yaw), y * inv + e, z * inv + d * Math.sin(yaw) + f * Math.cos(yaw)).next();
            }
        }
        stars.bind();
        stars.upload(buf.end());
        VertexBuffer.unbind();
    }
}
