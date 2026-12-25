package com.windykindy49.dreamrift.hotel.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelNet;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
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
 * What hangs outside of the windows of the hotel. Mostly it rains there, and across the street stands a house without end, which is the same hotel: its windows
 * light up and go out, and in one of them somebody stands who raises an arm when you do. Elsewhere there are stars on all sides, or rain that has changed its mind,
 * or a moon that is in whichever window one looks out of.
 */
public final class HotelSky {
    private static final Identifier FACADE = picture("hotel_facade"), WINDOWS = picture("hotel_windows"), FAR_DOOR = picture("hotel_far_door"), HALO = picture("moon_halo"), MOON = picture("dream_moon"), WHALE = picture("far_whale"),
        GLINT = picture("star_glint"), RAIN = new Identifier("textures/environment/rain.png");
    private static final Identifier[] CLOUD = {picture("nebula_0"), picture("nebula_1"), picture("nebula_2")};
    /** How many blocks a window with the wall about it takes up over there, and how far off the house stands. */
    private static final float CELL = 6.0F, OVER = 44.0F;
    /** The four sides one can look out to: which way they lie, and which way runs along them. */
    private static final int[][] SIDES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    private static final int STARS = 700;
    private static final float[][] STAR = new float[STARS][];

    private static int kind = HotelNet.RAIN, next = HotelNet.RAIN;
    private static float dim, dimBefore;
    private static int whale = -1;
    /** By side: the window where somebody stands. */
    private static final int[] SOMEBODY = new int[4];
    private static int somebodyUp;
    private static float moonAt;
    private static boolean moonSet;

    static {
        java.util.Random r = new java.util.Random(1313L);
        for (int i = 0; i < STARS; i++) {
            double y = r.nextDouble() * 2.0 - 1.0, a = r.nextDouble() * Math.PI * 2.0, q = Math.sqrt(1.0 - y * y);
            float size = 0.12F + r.nextFloat() * r.nextFloat() * 0.42F;
            int hue = r.nextInt(5);
            STAR[i] = new float[]{(float)(q * Math.cos(a)), (float)y, (float)(q * Math.sin(a)), size, r.nextFloat() * 6.28F, hue == 0 ? 1.0F : 0.88F, hue == 0 ? 0.86F : 0.92F, hue == 0 ? 0.7F : 1.0F, r.nextFloat() * 0.6F + 0.4F};
        }
    }

    private HotelSky() {
    }

    private static Identifier picture(String name) {
        return Dreamrift.id("textures/environment/" + name + ".png");
    }

    static void init() {
        DimensionRenderingRegistry.registerDimensionEffects(Dreamrift.id("hotel"), new DimensionEffects(Float.NaN, false, DimensionEffects.SkyType.NORMAL, false, false) {
            @Override
            public Vec3d adjustFogColor(Vec3d color, float sunHeight) {
                return kind == HotelNet.MOON ? new Vec3d(0.05, 0.06, 0.13) : new Vec3d(0.035, 0.036, 0.07);
            }

            @Override
            public boolean useThickFog(int camX, int camY) {
                return false;
            }
        });
        DimensionRenderingRegistry.registerSkyRenderer(Hotel.WORLD, HotelSky::render);
        DimensionRenderingRegistry.registerCloudRenderer(Hotel.WORLD, context -> { });
        DimensionRenderingRegistry.registerWeatherRenderer(Hotel.WORLD, context -> { });
    }

    /** What hangs outside of the room one has come into. */
    static void tell(int what) {
        if ((what & 16) != 0) {
            whale = 0;
        }
        next = what & 15;
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        if (p != null) {
            // straight across from where one stands, or a window farther
            java.util.Random r = new java.util.Random(p.getBlockPos().asLong() * 31L + 7L);
            for (int i = 0; i < 4; i++) {
                double along = SIDES[i][0] != 0 ? p.getZ() : p.getX();
                SOMEBODY[i] = MathHelper.floor(along / CELL) + r.nextInt(3);
            }
            somebodyUp = MathHelper.floor((p.getEyeY() + 1.0) / CELL);
        }
    }

    static int kind() {
        return kind;
    }

    static void tick(MinecraftClient client) {
        dimBefore = dim;
        if (next != kind) {
            dim = Math.max(0.0F, dim - 0.2F);
            if (dim <= 0.0F || HotelEyes.blind()) {
                kind = next;
                moonSet = false;
            }
        } else {
            dim = Math.min(1.0F, dim + 0.08F);
        }
        if (whale >= 0 && ++whale > 1500) {
            whale = -1;
        }
        if (client.player != null) {
            // the moon does not move while it is looked at; but whichever window one goes to next, it is there already
            float yaw = client.player.getYaw();
            if (!moonSet || Math.abs(MathHelper.wrapDegrees(yaw - moonAt)) > 100.0F) {
                moonAt = Math.round(yaw / 90.0F) * 90.0F;
                moonSet = true;
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ the drawing

    /** The same, with this outside of the windows: for a number of somebody's own, and for whoever looks into one from elsewhere. */
    public static void render(WorldRenderContext context, int what) {
        int was = kind;
        float d = dim, b = dimBefore;
        kind = what;
        dim = dimBefore = 1.0F;
        try {
            render(context);
        } finally {
            kind = was;
            dim = d;
            dimBefore = b;
        }
    }

    private static void render(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }
        float delta = context.tickDelta();
        float t = Math.floorMod(context.world().getTime(), 240000L) + delta;
        float light = MathHelper.lerp(delta, dimBefore, dim);
        Matrix4f m = context.matrixStack().peek().getPositionMatrix();
        Vec3d eye = context.camera().getPos();
        Vec3d look = Vec3d.fromPolar(context.camera().getPitch(), context.camera().getYaw());
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        switch (kind) {
            case HotelNet.STARS -> {
                dome(m, 0x05061A, 0x0C0E30, 0x1A1642, 0x0C0E30, 0x05061A, light);
                stars(m, t, light, true);
            }
            case HotelNet.MOON -> {
                dome(m, 0x060A22, 0x101A44, 0x2A3A6E, 0x0E1838, 0x060A1E, light);
                stars(m, t, light * 0.6F, false);
                moon(m, t, light);
            }
            case HotelNet.NOTHING -> dome(m, 0x030308, 0x05050C, 0x08080F, 0x05050C, 0x030308, light);
            default -> {
                boolean up = kind == HotelNet.RISING;
                dome(m, 0x080A16, 0x10142A, up ? 0x2A3050 : 0x1C2238, 0x0C1022, 0x060812, light);
                for (int side = 0; side < 4; side++) {
                    if (look.x * SIDES[side][0] + look.z * SIDES[side][1] > -0.55) {
                        front(m, eye, side, light);
                        panes(client, m, eye, side, t, light);
                    }
                }
                if (whale >= 0) {
                    whale(m, whale + delta, light);
                }
                for (int side = 0; side < 4; side++) {
                    if (look.x * SIDES[side][0] + look.z * SIDES[side][1] > -0.55) {
                        rain(m, eye, side, t, up, light);
                    }
                }
            }
        }
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableCull();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
    }

    /** A dome of five colours, from overhead to underfoot. */
    private static void dome(Matrix4f m, int top, int high, int rim, int low, int foot, float light) {
        int[] c = {top, high, rim, low, foot};
        float[] at = {90.0F, 38.0F, 2.0F, -22.0F, -90.0F};
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        int n = 20;
        for (int i = 0; i < 4; i++) {
            for (int k = 0; k < n; k++) {
                float a = k * MathHelper.TAU / n, b = (k + 1) * MathHelper.TAU / n;
                ring(buf, m, a, at[i], c[i], light);
                ring(buf, m, b, at[i], c[i], light);
                ring(buf, m, b, at[i + 1], c[i + 1], light);
                ring(buf, m, a, at[i + 1], c[i + 1], light);
            }
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }

    private static void ring(BufferBuilder buf, Matrix4f m, float a, float el, int c, float light) {
        float e = el * 0.017453292F, q = MathHelper.cos(e) * 120.0F;
        buf.vertex(m, MathHelper.cos(a) * q, MathHelper.sin(e) * 120.0F, MathHelper.sin(a) * q).color((c >> 16 & 255) / 255.0F * light, (c >> 8 & 255) / 255.0F * light, (c & 255) / 255.0F * light, 1.0F).next();
    }

    /** A point of the front over there: so far along, so far up, as seen by the eye. */
    private static void point(BufferBuilder buf, Matrix4f m, int side, float off, float along, float up, float u, float v, float r, float g, float b, float a) {
        int[] s = SIDES[side];
        buf.vertex(m, s[0] != 0 ? s[0] * off : along, up, s[0] != 0 ? along : s[1] * off).texture(u, v).color(r, g, b, a).next();
    }

    /** How clearly a point of it is seen through the rain. */
    private static float clear(float along, float up) {
        return MathHelper.clamp(1.12F - MathHelper.sqrt(along * along + up * up * 1.5F) / 88.0F, 0.0F, 1.0F);
    }

    private static void front(Matrix4f m, Vec3d eye, int side, float light) {
        double along = SIDES[side][0] != 0 ? eye.z : eye.x;
        float tile = CELL * 2.0F;
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.setShaderTexture(0, FACADE);
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        float a0 = (float)(MathHelper.floor((along - 84.0) / tile) * (double)tile - along), y0 = (float)(MathHelper.floor((eye.y - 72.0) / tile) * (double)tile - eye.y);
        // a mirror image would give the game away: every side reads from its left to its right
        boolean back = side == 0 || side == 3;
        for (float a = a0; a < 84.0F; a += tile) {
            for (float y = y0; y < 72.0F; y += tile) {
                float c0 = clear(a, y), c1 = clear(a + tile, y), c2 = clear(a + tile, y + tile), c3 = clear(a, y + tile);
                if (c0 + c1 + c2 + c3 <= 0.0F) {
                    continue;
                }
                float u0 = back ? 1.0F : 0.0F, u1 = 1.0F - u0, l = 0.92F * light;
                point(buf, m, side, OVER, a, y, u0, 1.0F, l, l, l, c0);
                point(buf, m, side, OVER, a + tile, y, u1, 1.0F, l, l, l, c1);
                point(buf, m, side, OVER, a + tile, y + tile, u1, 0.0F, l, l, l, c2);
                point(buf, m, side, OVER, a, y + tile, u0, 0.0F, l, l, l, c3);
            }
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }

    private static int hash(int a, int b, int c) {
        int h = a * 374761393 + b * 668265263 + c * 1440662683;
        h = (h ^ h >>> 13) * 1274126177;
        return (h ^ h >>> 16) & 0xFFFF;
    }

    /** How brightly a window burns: they are lit for a while and go out, each by its own clock. */
    private static float burns(int i, int j, int side, float t) {
        int own = hash(i, j, side + 11);
        float at = t / 1100.0F + own / 65535.0F;
        int turn = MathHelper.floor(at);
        float into = (at - turn) * 1100.0F;
        float now = hash(i, j * 7 + side, turn) < 10500 ? 1.0F : 0.0F, then = hash(i, j * 7 + side, turn + 1) < 10500 ? 1.0F : 0.0F;
        return MathHelper.lerp(MathHelper.clamp((into - 1080.0F) / 20.0F, 0.0F, 1.0F), now, then);
    }

    private static void panes(MinecraftClient client, Matrix4f m, Vec3d eye, int side, float t, float light) {
        double along = SIDES[side][0] != 0 ? eye.z : eye.x;
        boolean back = side == 0 || side == 3;
        int i0 = MathHelper.floor((along - 66.0) / CELL), i1 = MathHelper.floor((along + 66.0) / CELL), j0 = MathHelper.floor((eye.y - 54.0) / CELL), j1 = MathHelper.floor((eye.y + 54.0) / CELL);
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        for (int pass = 0; pass < 2; pass++) {
            // first the panes, then the haze of light the rain makes round each
            RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
            RenderSystem.setShaderTexture(0, pass == 0 ? WINDOWS : HALO);
            if (pass == 1) {
                RenderSystem.blendFuncSeparate(770, 1, 1, 0);
            }
            buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
            for (int i = i0; i <= i1; i++) {
                for (int j = j0; j <= j1; j++) {
                    boolean somebody = i == SOMEBODY[side] && j == somebodyUp;
                    float on = somebody ? 1.0F : burns(i, j, side, t);
                    if (on <= 0.0F) {
                        continue;
                    }
                    float a = (float)(i * (double)CELL - along), y = (float)(j * (double)CELL - eye.y);
                    float c = clear(a + CELL / 2.0F, y + CELL / 2.0F) * on;
                    if (c <= 0.02F) {
                        continue;
                    }
                    int k = hash(i, j, side + 77) % 9;
                    k = k == 4 || k == 5 || k == 8 ? 0 : k;
                    float wide = 1.0F;
                    if (somebody) {
                        // they do what one does oneself, a moment later than a mirror would
                        k = client.player.handSwinging || client.player.isUsingItem() ? 5 : 4;
                    } else if (k == 7) {
                        wide = 0.85F + 0.15F * MathHelper.sin(t * 0.31F + i) * MathHelper.sin(t * 0.17F + j);
                    }
                    float l = light * wide;
                    if (pass == 0) {
                        float u0 = k % 4 / 4.0F, u1 = u0 + 0.25F, v0 = k / 4 / 2.0F, v1 = v0 + 0.5F;
                        if (back) {
                            float q = u0;
                            u0 = u1;
                            u1 = q;
                        }
                        float near = OVER - 0.05F;
                        point(buf, m, side, near, a, y, u0, v1, l, l, l, c);
                        point(buf, m, side, near, a + CELL, y, u1, v1, l, l, l, c);
                        point(buf, m, side, near, a + CELL, y + CELL, u1, v0, l, l, l, c);
                        point(buf, m, side, near, a, y + CELL, u0, v0, l, l, l, c);
                    } else {
                        float g = c * 0.30F * l, mid = CELL / 2.0F, r = CELL * 0.95F;
                        float ca = a + mid, cy = y + mid + 0.1F;
                        point(buf, m, side, OVER - 0.3F, ca - r, cy - r, 0.0F, 1.0F, 1.0F, 0.62F, 0.26F, g);
                        point(buf, m, side, OVER - 0.3F, ca + r, cy - r, 1.0F, 1.0F, 1.0F, 0.62F, 0.26F, g);
                        point(buf, m, side, OVER - 0.3F, ca + r, cy + r, 1.0F, 0.0F, 1.0F, 0.62F, 0.26F, g);
                        point(buf, m, side, OVER - 0.3F, ca - r, cy + r, 0.0F, 0.0F, 1.0F, 0.62F, 0.26F, g);
                    }
                }
            }
            BufferRenderer.drawWithGlobalProgram(buf.end());
        }
        RenderSystem.defaultBlendFunc();
    }

    private static void rain(Matrix4f m, Vec3d eye, int side, float t, boolean up, float light) {
        double along = SIDES[side][0] != 0 ? eye.z : eye.x;
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.setShaderTexture(0, RAIN);
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        for (int n = 0; n < 3; n++) {
            float off = 24.0F - n * 8.0F, reach = off * 1.7F, wide = 5.0F + n * 0.7F, tall = wide * 4.0F;
            // the nearer it falls the faster it goes by; rain that rises takes its time
            float run = up ? t * (0.010F + n * 0.004F) : -t * (0.045F + n * 0.017F);
            float a0 = (float)(MathHelper.floor((along - reach) / wide) * (double)wide - along);
            float[] c = up ? new float[]{0.72F, 0.84F, 1.0F, 0.62F} : new float[]{0.58F, 0.68F, 0.92F, 0.50F};
            for (float a = a0; a < reach; a += wide) {
                float s = hash(MathHelper.floor((a + along) / wide + 0.5), n, side) / 65535.0F;
                float v0 = (float)((eye.y - reach) / tall % 1.0) + run + s, v1 = v0 + 2.0F * reach / tall;
                float f0 = MathHelper.clamp(1.2F - Math.abs(a) / reach, 0.0F, 1.0F) * c[3] * light, f1 = MathHelper.clamp(1.2F - Math.abs(a + wide) / reach, 0.0F, 1.0F) * c[3] * light;
                point(buf, m, side, off, a, -reach, s, -v0, c[0], c[1], c[2], f0 * 0.5F);
                point(buf, m, side, off, a + wide, -reach, s + 1.0F, -v0, c[0], c[1], c[2], f1 * 0.5F);
                point(buf, m, side, off, a + wide, reach, s + 1.0F, -v1, c[0], c[1], c[2], f1);
                point(buf, m, side, off, a, reach, s, -v1, c[0], c[1], c[2], f0);
            }
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }

    /** Hangs a picture in the sky by compass and height, in degrees. */
    private static void hang(BufferBuilder buf, Matrix4f m, float az, float el, float wide, float high, float turn, float r, float g, float b, float a, float u0, float v0, float u1, float v1) {
        float A = az * 0.017453292F, E = el * 0.017453292F, k = turn * 0.017453292F;
        float dx = -MathHelper.sin(A) * MathHelper.cos(E), dy = MathHelper.sin(E), dz = MathHelper.cos(A) * MathHelper.cos(E);
        float rx = -MathHelper.cos(A), rz = -MathHelper.sin(A);
        float ux = MathHelper.sin(A) * MathHelper.sin(E), uy = MathHelper.cos(E), uz = -MathHelper.cos(A) * MathHelper.sin(E);
        float ck = MathHelper.cos(k), sk = MathHelper.sin(k);
        float[][] q = {{-1.0F, -1.0F, u0, v1}, {1.0F, -1.0F, u1, v1}, {1.0F, 1.0F, u1, v0}, {-1.0F, 1.0F, u0, v0}};
        for (float[] c : q) {
            float x = c[0] * wide * ck - c[1] * high * sk, y = c[0] * wide * sk + c[1] * high * ck;
            buf.vertex(m, dx * 100.0F + rx * x + ux * y, dy * 100.0F + uy * y, dz * 100.0F + rz * x + uz * y).texture(c[2], c[3]).color(r, g, b, a).next();
        }
    }

    private static void begin(Identifier picture, boolean glows) {
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.setShaderTexture(0, picture);
        if (glows) {
            RenderSystem.blendFuncSeparate(770, 1, 1, 0);
        } else {
            RenderSystem.defaultBlendFunc();
        }
        Tessellator.getInstance().getBuffer().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
    }

    private static void end() {
        BufferRenderer.drawWithGlobalProgram(Tessellator.getInstance().getBuffer().end());
        RenderSystem.defaultBlendFunc();
    }

    private static void stars(Matrix4f m, float t, float light, boolean all) {
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        if (all) {
            // clouds of light, on every side and underfoot as well
            for (int n = 0; n < 3; n++) {
                begin(CLOUD[n], true);
                for (int k = 0; k < 3; k++) {
                    float a = 0.20F * light;
                    hang(buf, m, n * 47.0F + k * 121.0F + t * 0.004F, -38.0F + k * 37.0F + n * 9.0F, 52.0F, 52.0F, n * 80.0F + k * 50.0F, n == 1 ? 0.45F : 0.75F, 0.5F, n == 1 ? 1.0F : 0.85F, a, 0.0F, 0.0F, 1.0F, 1.0F);
                }
                end();
            }
        }
        begin(GLINT, true);
        for (float[] s : STAR) {
            if (!all && s[1] < 0.03F) {
                continue;
            }
            float az = (float)Math.toDegrees(MathHelper.atan2(-s[0], s[2])), el = (float)Math.toDegrees(Math.asin(s[1]));
            float a = light * s[8] * (0.72F + 0.28F * MathHelper.sin(t * 0.05F + s[4] * 7.0F));
            hang(buf, m, az, el, s[3] * 2.6F, s[3] * 2.6F, 0.0F, s[5], s[6], s[7], a, 0.0F, 0.0F, 1.0F, 1.0F);
        }
        end();
        if (!all) {
            return;
        }
        // doors of the house, a long way off, each ajar
        begin(FAR_DOOR, false);
        for (int i = 0; i < 9; i++) {
            float az = i * 40.0F + 13.0F * (i % 3) + t * 0.006F * (i % 2 == 0 ? 1 : -1), el = -30.0F + hash(i, 3, 5) / 65535.0F * 62.0F + MathHelper.sin(t * 0.011F + i * 1.7F) * 1.2F, size = 1.2F + hash(i, 9, 1) / 65535.0F * 2.2F;
            hang(buf, m, az, el, size * 0.667F, size, MathHelper.sin(t * 0.008F + i) * 5.0F, light, light, light, light, 0.0F, 0.0F, 1.0F, 1.0F);
        }
        end();
        begin(HALO, true);
        for (int i = 0; i < 9; i++) {
            float az = i * 40.0F + 13.0F * (i % 3) + t * 0.006F * (i % 2 == 0 ? 1 : -1), el = -30.0F + hash(i, 3, 5) / 65535.0F * 62.0F + MathHelper.sin(t * 0.011F + i * 1.7F) * 1.2F, size = 1.2F + hash(i, 9, 1) / 65535.0F * 2.2F;
            hang(buf, m, az, el, size * 2.4F, size * 2.4F, 0.0F, 1.0F, 0.66F, 0.3F, 0.34F * light, 0.0F, 0.0F, 1.0F, 1.0F);
        }
        end();
        // now and then one of the stars falls
        float f = t % 260.0F;
        if (f < 22.0F) {
            int n = MathHelper.floor(t / 260.0F);
            float az = hash(n, 1, 2) / 65535.0F * 360.0F, el = 10.0F + hash(n, 2, 2) / 65535.0F * 45.0F;
            begin(GLINT, true);
            for (int k = 0; k < 7; k++) {
                float q = f - k * 0.7F;
                if (q > 0.0F) {
                    hang(buf, m, az + q * 1.1F, el - q * 0.8F, 1.6F - k * 0.2F, 1.6F - k * 0.2F, 0.0F, 1.0F, 0.95F, 0.85F, light * (1.0F - k / 7.0F) * MathHelper.clamp((22.0F - f) / 8.0F, 0.0F, 1.0F), 0.0F, 0.0F, 1.0F, 1.0F);
                }
            }
            end();
        }
    }

    private static void moon(Matrix4f m, float t, float light) {
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        float breath = 1.0F + 0.012F * MathHelper.sin(t * 0.02F), el = 17.0F;
        begin(HALO, true);
        hang(buf, m, moonAt, el, 92.0F * breath, 92.0F * breath, 0.0F, 0.72F, 0.80F, 1.0F, 0.75F * light, 0.0F, 0.0F, 1.0F, 1.0F);
        end();
        begin(MOON, false);
        hang(buf, m, moonAt, el, 46.0F, 46.0F, 0.0F, light, light, light, 1.0F, 0.0F, 0.0F, 1.0F, 1.0F);
        end();
        for (int n = 0; n < 3; n++) {
            // thin cloud goes across its face
            begin(CLOUD[n], false);
            float drift = (t * (0.010F + n * 0.004F) + n * 63.0F) % 190.0F - 95.0F;
            hang(buf, m, moonAt + drift, 4.0F + n * 9.0F, 58.0F, 17.0F, 0.0F, 0.16F * light, 0.20F * light, 0.36F * light, 0.55F * MathHelper.clamp(1.3F - Math.abs(drift) / 74.0F, 0.0F, 1.0F), 0.0F, 0.0F, 1.0F, 1.0F);
            end();
        }
        // and it lies broken on still water below
        begin(HALO, true);
        for (int k = 0; k < 9; k++) {
            float wide = 30.0F - k * 1.6F + 3.0F * MathHelper.sin(t * 0.05F + k * 1.3F);
            hang(buf, m, moonAt + MathHelper.sin(t * 0.03F + k * 2.1F) * 1.4F, -9.0F - k * 4.5F, wide, 1.5F, 0.0F, 0.70F, 0.78F, 1.0F, (0.55F - k * 0.05F) * light, 0.0F, 0.0F, 1.0F, 1.0F);
        }
        end();
    }

    /** Something very large goes by between the houses, and its shadow puts the windows out for as long as it passes. */
    private static void whale(Matrix4f m, float at, float light) {
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        float k = at / 1500.0F, az = -70.0F + k * 400.0F, el = 7.0F + 5.0F * MathHelper.sin(k * 6.0F);
        float shown = MathHelper.clamp(Math.min(k, 1.0F - k) * 12.0F, 0.0F, 1.0F);
        begin(WHALE, false);
        hang(buf, m, az, el, 60.0F, 30.0F, MathHelper.sin(at * 0.013F) * 4.0F, 0.085F * light, 0.095F * light, 0.17F * light, 0.94F * shown, 1.0F, 0.0F, 0.0F, 1.0F);
        end();
    }
}
