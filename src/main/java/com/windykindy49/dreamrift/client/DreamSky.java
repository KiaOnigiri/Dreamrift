package com.windykindy49.dreamrift.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.TimeRules;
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
 * The sky of a dream, and everything that lies behind its islands.
 *
 * <p>A dream has no ground and no horizon of its own, so the whole sphere around the dreamer is painted: a dome of colour that is warm at
 * the horizon and deep overhead, clouds of light, stars above and below, the far streams of the plane as ribbons of light, islands that
 * drift past, and under everything a sea of mist with the stars showing through it. All of it has two faces. As a nightmare sets in the
 * same sky loses its colour and takes on red, the streams go dark and run backwards, the islands turn over, and the brightest stars open
 * as eyes.
 *
 * <p>The moon is the clock: where it stands shows how long is left until dawn in the waking world; when dawn is being held it stops at
 * the horizon and a ring grows around it, a bead for each of the Sleepless by the body; and it turns red when a stranger stands over the
 * sleeper.
 */
public final class DreamSky {
    private static final Identifier MOON = Dreamrift.id("textures/environment/dream_moon.png");
    private static final Identifier HALO = Dreamrift.id("textures/environment/moon_halo.png");
    private static final Identifier BEAD = Dreamrift.id("textures/environment/moon_bead.png");
    private static final Identifier[] NEBULA = {Dreamrift.id("textures/environment/nebula_0.png"), Dreamrift.id("textures/environment/nebula_1.png"),
        Dreamrift.id("textures/environment/nebula_2.png")};
    private static final Identifier MIST = Dreamrift.id("textures/environment/mist.png");
    private static final Identifier RIBBON = Dreamrift.id("textures/environment/ribbon.png");
    private static final Identifier GLINT = Dreamrift.id("textures/environment/star_glint.png");
    private static final Identifier EYE = Dreamrift.id("textures/environment/eye.png");
    private static final Identifier WHALE = Dreamrift.id("textures/environment/far_whale.png");
    /** How far the sky has turned to each kind of night of the plane: it comes on and goes slowly. */
    private static float starfall, fullMoon, newMoon, migration;
    private static final Identifier[] ISLAND = {Dreamrift.id("textures/environment/far_island_0.png"), Dreamrift.id("textures/environment/far_island_1.png"),
        Dreamrift.id("textures/environment/far_island_2.png")};

    /** One's own dream, and the common plane all dreams open onto. */
    public static final int PERSONAL = 0, PLANE = 1;
    /** Set to show one of the skies wherever one is; -1 lets the place decide. For looking at them, not for play. */
    public static int preview = -1;

    private static final float R = 100.0F;
    /** How high in the world the mist lies under a dream: falling into it is falling out of the dream. */
    private static final double MIST_Y = DreamWorld.FALL_BELOW + 6.0;

    /**
     * The colours of one face of the sky. The rings run from straight overhead to straight underfoot; the rest tints what is drawn over them.
     */
    private record Face(float[][] rings, float[] cloudA, float[] cloudB, float[] mistA, float[] mistB, float[] ribbon, float[] star, float starlight, float cloudLight,
                        float ribbonLight, float mistLight, float flow, float moonSize) {
    }

    private static float[] rgb(int hex) {
        return new float[]{(hex >> 16 & 255) / 255.0F, (hex >> 8 & 255) / 255.0F, (hex & 255) / 255.0F};
    }

    private static float[][] rings(int... hex) {
        float[][] out = new float[hex.length][];
        for (int i = 0; i < hex.length; i++) {
            out[i] = rgb(hex[i]);
        }
        return out;
    }

    /** The elevations of the rings of the dome, in degrees. */
    private static final float[] RING_AT = {90.0F, 46.0F, 17.0F, 4.0F, -3.0F, -15.0F, -44.0F, -90.0F};

    // a quiet dream of one's own: warm and light
    private static final Face CALM = new Face(rings(0x1B1242, 0x3A2470, 0x7A4688, 0xE3A070, 0xB67A86, 0x5B3C82, 0x2A1C55, 0x140D30),
        rgb(0xFFC27A), rgb(0xC58BFF), rgb(0xB9A2E0), rgb(0xF2C39A), rgb(0xFFBC4A), rgb(0xFFF1D6), 1.0F, 0.36F, 0.8F, 0.5F, 1.0F, 17.0F);
    // the same sky in a nightmare: the colour is gone, and red has come in at the rim
    private static final Face DREAD = new Face(rings(0x070608, 0x131114, 0x2A1A1E, 0x6E2226, 0x45161A, 0x180C0F, 0x0A0607, 0x030203),
        rgb(0x7A1A1E), rgb(0x3C3438), rgb(0x2A1719), rgb(0x5E1216), rgb(0x8A1418), rgb(0xD8B8B8), 0.4F, 0.3F, 0.5F, 0.62F, -0.55F, 17.0F);
    // a dream on the day of a storm: slate, and cold
    private static final Face STORM = new Face(rings(0x0E1226, 0x1D2440, 0x36405E, 0x6A7186, 0x4C536C, 0x2A3050, 0x161A32, 0x0A0C1C),
        rgb(0x8E9CC0), rgb(0x5F6C9A), rgb(0x7C86A8), rgb(0xA8B0C8), rgb(0xBFD0F2), rgb(0xE6ECFF), 0.55F, 0.36F, 0.4F, 0.6F, 1.6F, 17.0F);
    // the common plane: twilight that never ends, deep blue and violet, with gold only where the rifts are
    private static final Face TWILIGHT = new Face(rings(0x060922, 0x10164A, 0x2A2278, 0x6A3A9C, 0x4A2C86, 0x241A5C, 0x100E36, 0x05061A),
        rgb(0x6F7CFF), rgb(0xB06CFF), rgb(0x4A48A8), rgb(0x8A5CD0), rgb(0xFFC050), rgb(0xEAF0FF), 1.15F, 0.42F, 0.9F, 0.55F, 1.0F, 40.0F);

    // the Source: the twilight thins to the green of deep water, and a pale gold stands along the rim like a dawn that does not come
    private static final Face SOURCE = new Face(rings(0x020E0D, 0x06302B, 0x0F5A4C, 0xE6D38C, 0x6DB497, 0x1B5850, 0x0A2A29, 0x030F10),
        rgb(0xFFE9A8), rgb(0x58E0C0), rgb(0x2E8A78), rgb(0xD8C880), rgb(0xFFF0B0), rgb(0xFFFFFF), 1.5F, 0.5F, 1.1F, 0.6F, 1.4F, 52.0F);
    // a dawn that is taken back again: the rim is alight, and the blue of a day comes down from overhead
    private static final Face DAWN = new Face(rings(0x4F74C4, 0x7FA2E2, 0xD8B4CC, 0xFFDFA6, 0xF6BC9C, 0xA58EC4, 0x5E589A, 0x322F66),
        rgb(0xFFE3B8), rgb(0xFFC0D0), rgb(0xE8C8E0), rgb(0xFFE2BC), rgb(0xFFDF9A), rgb(0xFFF6E4), 0.06F, 0.42F, 0.7F, 0.6F, 1.0F, 17.0F);
    /** How much of it there is, a moment ago and now. */
    private static float dawnBefore, dawn;

    /** One of the wonders of a dream: the day dawns, and thinks better of it. */
    public static void dawn(float before, float now) {
        dawnBefore = before;
        dawn = now;
    }

    /** How much of the Source there is in the sky over the one who looks: 0 below it, 1 well inside. */
    private static float source;

    private static VertexBuffer stars;
    private static float moonAngle = -70.0F;
    private static float red;
    private static float storm;
    private static float flash;
    private static float flowAt;
    private static long lastTime;
    private static float lastTicks;

    // what hangs in the sky, laid out once: {azimuth, elevation, size, turn, which}
    private static final float[][] CLOUDS = new float[11][];
    private static final float[][] BRIGHT = new float[72][];
    private static final float[][] ISLES = new float[6][];
    private static final float[][] RIBBONS = {{-9.0F, 3.5F, 2.0F, 0.4F, 2.6F, 1.0F}, {-18.0F, 5.5F, 3.0F, 2.1F, 3.6F, 0.7F}, {-29.0F, 4.5F, 2.0F, 4.0F, 4.8F, 0.5F}};

    static {
        Random random = Random.create(49L);
        for (int i = 0; i < CLOUDS.length; i++) {
            if (i < 7) {
                // a band of them across the sky, on a circle that leans
                float a = i * 360.0F / 7.0F + random.nextFloat() * 20.0F;
                float lean = 38.0F;
                double ar = Math.toRadians(a);
                double x = Math.cos(ar), y = Math.sin(ar) * Math.sin(Math.toRadians(lean)), z = Math.sin(ar) * Math.cos(Math.toRadians(lean));
                CLOUDS[i] = new float[]{(float)Math.toDegrees(Math.atan2(x, z)), (float)Math.toDegrees(Math.asin(y)), 46.0F + random.nextFloat() * 26.0F, random.nextFloat() * 360.0F, i % 3,
                    i % 2};
            } else {
                CLOUDS[i] = new float[]{random.nextFloat() * 360.0F, -50.0F + random.nextFloat() * 120.0F, 34.0F + random.nextFloat() * 30.0F, random.nextFloat() * 360.0F, i % 3, i % 2};
            }
        }
        for (int i = 0; i < BRIGHT.length; i++) {
            float el = (float)Math.toDegrees(Math.asin(random.nextFloat() * 1.7F - 0.8F));
            BRIGHT[i] = new float[]{random.nextFloat() * 360.0F, el, 0.9F + random.nextFloat() * random.nextFloat() * 1.9F, random.nextFloat() * 6.28F, 0.6F + random.nextFloat() * 1.8F};
        }
        for (int i = 0; i < ISLES.length; i++) {
            ISLES[i] = new float[]{i * 60.0F + random.nextFloat() * 35.0F, -5.0F + random.nextFloat() * 15.0F, 6.0F + random.nextFloat() * 8.0F,
                (random.nextBoolean() ? 1.0F : -1.0F) * (0.12F + random.nextFloat() * 0.25F), i % 3, random.nextFloat() * 6.28F};
        }
    }

    private DreamSky() {
    }

    public static void init() {
        DimensionRenderingRegistry.registerDimensionEffects(Dreamrift.id("dreams"), new DimensionEffects(Float.NaN, false, DimensionEffects.SkyType.NORMAL, false, false) {
            @Override
            public Vec3d adjustFogColor(Vec3d color, float sunHeight) {
                // what is far away sinks into the colour the sky has under the horizon
                Face f = face(PERSONAL);
                float[] c = f.rings[5];
                return new Vec3d(c[0] * 0.9, c[1] * 0.9, c[2] * 0.9);
            }

            @Override
            public boolean useThickFog(int camX, int camY) {
                return false;
            }
        });
        DimensionRenderingRegistry.registerSkyRenderer(DreamWorld.DREAMS, context -> render(context, PERSONAL));
        DimensionRenderingRegistry.registerDimensionEffects(Dreamrift.id("plane"), new DimensionEffects(Float.NaN, false, DimensionEffects.SkyType.NORMAL, false, false) {
            @Override
            public Vec3d adjustFogColor(Vec3d color, float sunHeight) {
                float[] c = face(PLANE).rings[5];
                return new Vec3d(c[0] * 0.9, c[1] * 0.9, c[2] * 0.9);
            }

            @Override
            public boolean useThickFog(int camX, int camY) {
                return false;
            }
        });
        DimensionRenderingRegistry.registerSkyRenderer(com.windykindy49.dreamrift.plane.Plane.WORLD, context -> render(context, PLANE));
        DimensionRenderingRegistry.registerCloudRenderer(com.windykindy49.dreamrift.plane.Plane.WORLD, context -> { });
        DimensionRenderingRegistry.registerCloudRenderer(DreamWorld.DREAMS, context -> { });
    }

    /** Where on its arc the moon should be, in degrees from the zenith: -78 rising, 0 overhead, 78 at the horizon where a held night keeps it. */
    public static float arc(int tod, boolean held) {
        if (held) {
            return 78.0F;
        }
        float f;
        if (tod >= TimeRules.NIGHTFALL) {
            f = (tod - TimeRules.NIGHTFALL) / (float)(TimeRules.PREDAWN - TimeRules.NIGHTFALL);
        } else {
            f = tod / (float)TimeRules.NIGHTFALL;
        }
        return MathHelper.lerp(MathHelper.clamp(f, 0.0F, 1.0F), -78.0F, 78.0F);
    }

    private static float[] mix(float[] a, float[] b, float t) {
        return new float[]{a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
    }

    private static Face mix(Face a, Face b, float t) {
        if (t <= 0.001F) {
            return a;
        }
        if (t >= 0.999F) {
            return b;
        }
        float[][] rings = new float[a.rings.length][];
        for (int i = 0; i < rings.length; i++) {
            rings[i] = mix(a.rings[i], b.rings[i], t);
        }
        return new Face(rings, mix(a.cloudA, b.cloudA, t), mix(a.cloudB, b.cloudB, t), mix(a.mistA, b.mistA, t), mix(a.mistB, b.mistB, t), mix(a.ribbon, b.ribbon, t),
            mix(a.star, b.star, t), MathHelper.lerp(t, a.starlight, b.starlight), MathHelper.lerp(t, a.cloudLight, b.cloudLight), MathHelper.lerp(t, a.ribbonLight, b.ribbonLight),
            MathHelper.lerp(t, a.mistLight, b.mistLight), MathHelper.lerp(t, a.flow, b.flow), MathHelper.lerp(t, a.moonSize, b.moonSize));
    }

    /** The face the sky has right now: the quiet one, with as much of the storm and of the nightmare in it as there is. */
    static Face face(int kind) {
        Face base = kind == PLANE ? mix(TWILIGHT, SOURCE, source) : mix(mix(CALM, STORM, storm), DAWN, dawn);
        return mix(base, DREAD, ClientDream.dread);
    }

    private static void buildStars() {
        stars = new VertexBuffer(VertexBuffer.Usage.STATIC);
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        Random random = Random.create(20261122L);
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION);
        for (int i = 0; i < 2600; i++) {
            double x = random.nextFloat() * 2.0F - 1.0F, y = random.nextFloat() * 2.0F - 1.0F, z = random.nextFloat() * 2.0F - 1.0F;
            double size = 0.1F + random.nextFloat() * random.nextFloat() * 0.26F;
            double q = x * x + y * y + z * z;
            if (q >= 1.0 || q <= 0.01) {
                continue;
            }
            double inv = 1.0 / Math.sqrt(q);
            x *= inv;
            y *= inv;
            z *= inv;
            double px = x * 100.0, py = y * 100.0, pz = z * 100.0;
            double yaw = Math.atan2(x, z), sinYaw = Math.sin(yaw), cosYaw = Math.cos(yaw);
            double pitch = Math.atan2(Math.sqrt(x * x + z * z), y), sinPitch = Math.sin(pitch), cosPitch = Math.cos(pitch);
            double roll = random.nextDouble() * Math.PI * 2.0, sinRoll = Math.sin(roll), cosRoll = Math.cos(roll);
            for (int v = 0; v < 4; v++) {
                double a = ((v & 2) - 1) * size, b = ((v + 1 & 2) - 1) * size;
                double c = a * cosRoll - b * sinRoll, d = b * cosRoll + a * sinRoll;
                double e = c * sinPitch, f = -c * cosPitch;
                buf.vertex(px + f * sinYaw - d * cosYaw, py + e, pz + d * sinYaw + f * cosYaw).next();
            }
        }
        stars.bind();
        stars.upload(buf.end());
        VertexBuffer.unbind();
    }

    /** Draws the sky. {@code kind} says whose sky it is; the common plane hangs its own on the same painter. */
    public static void render(WorldRenderContext context, int kind) {
        net.minecraft.client.network.ClientPlayerEntity self = net.minecraft.client.MinecraftClient.getInstance().player;
        boolean over = self != null && self.hasStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.INVERSION);
        if (kind == PLANE) {
            // the sky changes over the last stretch below the Source and the first stretch of it
            Vec3d eye = context.camera().getPos();
            float want = MathHelper.clamp((float)((Math.sqrt(eye.x * eye.x + eye.z * eye.z) - (com.windykindy49.dreamrift.plane.PlaneField.UPPER - 120.0)) / 520.0), 0.0F, 1.0F);
            source += (want - source) * 0.05F;
        }
        if (over) {
            // in a dream within a dream the sky is the other way up as well: the moon is underfoot and the mist overhead
            context.matrixStack().push();
            context.matrixStack().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
        }
        draw(context, kind);
        if (over) {
            context.matrixStack().pop();
        }
    }

    private static void draw(WorldRenderContext context, int kind) {
        if (preview >= 0) {
            kind = preview;
        }
        if (stars == null) {
            buildStars();
        }
        MatrixStack matrices = context.matrixStack();
        float delta = context.tickDelta();
        long now = context.world().getTime();
        float ticks = now + delta;
        float time = ticks * 0.004F;
        int steps = (int)MathHelper.clamp(now - lastTime, 0L, 5L);
        lastTime = now;
        boolean ill = ClientDream.stranger || ClientDream.sleepless > 0 || ClientDream.nightmare;
        for (int i = 0; i < steps; i++) {
            red += ((ClientDream.stranger ? 1.0F : ClientDream.dread * 0.85F) - red) * 0.04F;
            int night = kind == PLANE && preview < 0 ? ClientDream.night : 0;
            storm += ((ClientDream.stormy && kind == PERSONAL || (night & com.windykindy49.dreamrift.plane.Nights.STORM) != 0 ? 1.0F : 0.0F) - storm) * 0.03F;
            starfall += (((night & com.windykindy49.dreamrift.plane.Nights.STARFALL) != 0 ? 1.0F : 0.0F) - starfall) * 0.03F;
            fullMoon += (((night & com.windykindy49.dreamrift.plane.Nights.FULL_MOON) != 0 ? 1.0F : 0.0F) - fullMoon) * 0.03F;
            newMoon += (((night & com.windykindy49.dreamrift.plane.Nights.NEW_MOON) != 0 ? 1.0F : 0.0F) - newMoon) * 0.03F;
            migration += (((night & com.windykindy49.dreamrift.plane.Nights.MIGRATION) != 0 ? 1.0F : 0.0F) - migration) * 0.03F;
            moonAngle += (arc(ClientDream.timeOfDay, ClientDream.held) - moonAngle) * 0.02F;
            flash *= 0.8F;
            // sheet lightning far off, on the day of a storm
            if (storm > 0.5F && ClientDream.dread < 0.3F && (now * 2654435761L >>> 7) % 173L == 0L) {
                flash = 1.0F;
            }
        }
        Face f = face(kind);
        // the streams never stop: they slow, and then they run the other way
        flowAt += f.flow * MathHelper.clamp(ticks - lastTicks, 0.0F, 5.0F) * 0.0016F;
        lastTicks = ticks;
        float dread = ClientDream.dread;

        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        // the sky is seen from inside: there is no wrong side to it
        RenderSystem.disableCull();
        Matrix4f base = matrices.peek().getPositionMatrix(), whole = base;

        dome(base, f);

        // the small stars turn slowly, above and below alike; uneasy sleep makes them dim
        RenderSystem.blendFuncSeparate(770, 1, 1, 0);
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(time * 6.0F));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(35.0F));
        // with no moon the stars are all the light there is
        float starlight = f.starlight * (ill && dread < 0.5F ? 0.6F : 1.0F) * (1.0F + newMoon * 0.45F);
        RenderSystem.setShaderColor(f.star[0] * starlight, f.star[1] * starlight * (1.0F - red * 0.4F), f.star[2] * starlight * (1.0F - red * 0.4F), 1.0F);
        stars.bind();
        stars.draw(matrices.peek().getPositionMatrix(), context.projectionMatrix(), GameRenderer.getPositionProgram());
        VertexBuffer.unbind();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        bright(matrices.peek().getPositionMatrix(), f, ticks, starlight);
        matrices.pop();

        // clouds of light, turning more slowly than the stars behind them
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-time * 2.2F));
        clouds(matrices.peek().getPositionMatrix(), f, ticks);
        matrices.pop();

        if (kind == PLANE || dread < 0.6F) {
            falling(base, f, now, delta, 1.0F - dread, 520L, 13L);
        }
        // a night of falling stars: they come down one after another all over the sky
        if (starfall > 0.05F) {
            for (int n = 0; n < 7; n++) {
                falling(base, f, now + n * 37L, delta, starfall, 46L + n * 9L, 101L + n * 31L);
            }
        }
        // a migration: far off, the whales go by in a line
        if (migration > 0.03F) {
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
            RenderSystem.setShaderTexture(0, WHALE);
            BufferBuilder buf = Tessellator.getInstance().getBuffer();
            buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
            for (int n = 0; n < 7; n++) {
                float az = 40.0F + ticks * 0.012F + n * 13.0F + (n % 2) * 4.0F;
                float el = 16.0F + (n * 7 % 5) * 2.2F + MathHelper.sin(ticks * 0.01F + n * 1.7F) * 0.8F;
                float size = 11.0F - (n * 3 % 4) * 1.6F;
                hang(buf, base, az, el, size, size * 0.5F, MathHelper.sin(ticks * 0.013F + n) * 3.0F, 0.13F, 0.11F, 0.27F, migration * 0.95F, 1.0F, 0.0F);
            }
            BufferRenderer.drawWithGlobalProgram(buf.end());
            RenderSystem.blendFuncSeparate(770, 1, 1, 0);
        }

        // the moon
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-90.0F));
        // over the plane the moon is huge and all but still: it only sways a little
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(kind == PLANE ? -50.0F + MathHelper.sin(time * 0.5F) * 3.0F : moonAngle));
        Matrix4f m = matrices.peek().getPositionMatrix();
        float pulse = 1.0F + MathHelper.sin(time * 6.0F) * 0.03F;
        RenderSystem.setShader(GameRenderer::getPositionTexProgram);
        // a full moon stands larger and its ring is wide; a new moon is only a darker round among the stars
        float moonSize = f.moonSize * (1.0F + fullMoon * 0.3F) * (kind == PERSONAL ? MathHelper.lerp(delta, nearBefore, near) : 1.0F);
        RenderSystem.setShaderColor(1.0F, 1.0F - red * 0.55F, 1.0F - red * 0.7F, (0.55F + fullMoon * 0.3F) * (1.0F - newMoon));
        quad(m, HALO, moonSize * (2.7F + fullMoon * 0.8F) * pulse, R);
        RenderSystem.defaultBlendFunc();
        float moonlight = 1.0F - newMoon * 0.88F;
        RenderSystem.setShaderColor(moonlight, (1.0F - red * 0.45F) * moonlight, (1.0F - red * 0.6F) * moonlight, 1.0F - newMoon * 0.45F);
        quad(m, MOON, moonSize, R);
        RenderSystem.blendFuncSeparate(770, 1, 1, 0);
        if (ClientDream.held && kind == PERSONAL) {
            // the ring of a long night: one bead for each of the Sleepless that have come
            int beads = Math.max(ClientDream.sleepless, 0);
            for (int i = 0; i < TimeRules.SLEEPLESS_MOST; i++) {
                float a = (float)(Math.PI * 2.0 * i / TimeRules.SLEEPLESS_MOST) + time * 0.5F;
                float lit = i < beads ? 1.0F : 0.22F;
                RenderSystem.setShaderColor(1.0F, i < beads ? 0.35F : 0.9F, i < beads ? 0.3F : 0.8F, lit);
                matrices.push();
                matrices.translate(MathHelper.cos(a) * 25.0F, 0.0F, MathHelper.sin(a) * 25.0F);
                quad(matrices.peek().getPositionMatrix(), BEAD, i < beads ? 3.6F : 2.4F, R);
                matrices.pop();
            }
        }
        matrices.pop();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        if (kind == PERSONAL) {
            MoonThread.inDream(base, moonAngle, R, moonSize * 0.8F, ticks % 24000.0F);
            RenderSystem.blendFuncSeparate(770, 1, 1, 0);
        }

        if (dawn > 0.01F && kind == PERSONAL) {
            // where the sun would come up, if this were a morning: over against the moon
            float shine = MathHelper.lerp(delta, dawnBefore, dawn), side = MathHelper.sin(moonAngle * 0.017453292F) > 0.0F ? 90.0F : -90.0F;
            RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
            RenderSystem.setShaderTexture(0, HALO);
            BufferBuilder buf = Tessellator.getInstance().getBuffer();
            buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
            hang(buf, base, side, -6.0F + shine * 7.0F, 62.0F, 44.0F, 0.0F, 1.0F, 0.80F, 0.50F, shine * 0.75F, 0.0F, 1.0F);
            hang(buf, base, side, -8.0F + shine * 7.0F, 24.0F, 24.0F, 0.0F, 1.0F, 0.95F, 0.78F, shine, 0.0F, 1.0F);
            BufferRenderer.drawWithGlobalProgram(buf.end());
        }

        // the streams of the plane, far away: ribbons of light
        ribbons(base, f);

        // the wonders of a dream that are far off and great; the mist is drawn after them and with their depth, so that they stand in it
        Vec3d cam = context.camera().getPos();
        boolean great = kind == PERSONAL && preview < 0 && com.windykindy49.dreamrift.client.wonder.WonderClient.sky(matrices, context.projectionMatrix(), cam, delta);
        if (great) {
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.disableCull();
            base = new Matrix4f(base).scale(com.windykindy49.dreamrift.client.wonder.WonderClient.squeeze());
        }

        // the mist under everything; it stays where it is in the world while the dreamer rises and falls
        RenderSystem.defaultBlendFunc();
        // on the plane itself the mist lies where one falls out of it; hung over a dream for a picture, it lies a way below the eye
        mist(base, f, cam, ticks, kind != PLANE ? MIST_Y : com.windykindy49.dreamrift.plane.Plane.is(context.world()) ? com.windykindy49.dreamrift.plane.PlaneField.FALL_BELOW + 6.0 : cam.y - 46.0);

        // islands that drift past, dark against the glow
        isles(base, f, ticks, dread);

        if (great) {
            // what comes after the sky is nearer than all of that
            RenderSystem.depthMask(true);
            RenderSystem.clear(256, net.minecraft.client.MinecraftClient.IS_SYSTEM_MAC);
            RenderSystem.depthMask(false);
        }

        if (flash > 0.02F) {
            RenderSystem.blendFuncSeparate(770, 1, 1, 0);
            sheet(whole, flash * 0.22F);
        }

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
    }

    /** How much larger the moon of one's own dream hangs than it should, a moment ago and now. */
    private static float nearBefore = 1.0F, near = 1.0F;

    /** One of the wonders of a dream: the moon comes nearer. */
    public static void near(float before, float now) {
        nearBefore = before;
        near = now;
    }

    /** Which way the moon of one's own dream is to be looked for. */
    public static Vec3d moonAt() {
        double a = Math.toRadians(moonAngle);
        return new Vec3d(-Math.sin(a), Math.cos(a), 0.0);
    }

    /** The colour that far things sink into: that of the sky a little over its rim. */
    public static float[] haze() {
        Face f = face(PERSONAL);
        return mix(mix(f.rings[2], f.rings[3], 0.45F), f.rings[4], 0.4F);
    }

    /** The colour of the light along the rim of the sky. */
    public static float[] warm() {
        return mix(face(PERSONAL).rings[3], new float[]{1.0F, 0.92F, 0.8F}, 0.35F);
    }

    /** The two colours of the mist. */
    public static float[][] mistColours() {
        Face f = face(PERSONAL);
        return new float[][]{f.mistA, f.mistB};
    }

    private static float sx(float az, float el) {
        return MathHelper.cos(el * 0.017453292F) * MathHelper.sin(az * 0.017453292F) * R;
    }

    private static float sy(float el) {
        return MathHelper.sin(el * 0.017453292F) * R;
    }

    private static float sz(float az, float el) {
        return MathHelper.cos(el * 0.017453292F) * MathHelper.cos(az * 0.017453292F) * R;
    }

    /** The dome of colour: deep overhead, glowing at the horizon, deep again underfoot. The glow is stronger on the side the moon goes down on. */
    private static void dome(Matrix4f m, Face f) {
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        int seg = 36;
        for (int ring = 0; ring + 1 < RING_AT.length; ring++) {
            for (int s = 0; s < seg; s++) {
                float a0 = s * 360.0F / seg, a1 = (s + 1) * 360.0F / seg;
                vert(buf, m, f, ring, a0);
                vert(buf, m, f, ring + 1, a0);
                vert(buf, m, f, ring + 1, a1);
                vert(buf, m, f, ring, a1);
            }
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }

    private static void vert(BufferBuilder buf, Matrix4f m, Face f, int ring, float az) {
        float[] c = f.rings[ring];
        // the rings near the horizon are not the same all the way round: one side of the sky is the warm one
        float side = ring >= 2 && ring <= 4 ? 0.78F + 0.22F * MathHelper.cos((az - 90.0F) * 0.017453292F) : 1.0F;
        float lift = flash * 0.12F;
        buf.vertex(m, sx(az, RING_AT[ring]), sy(RING_AT[ring]), sz(az, RING_AT[ring])).color(Math.min(1.0F, c[0] * side + lift), Math.min(1.0F, c[1] * side + lift),
            Math.min(1.0F, c[2] * (0.9F + 0.1F * side) + lift), 1.0F).next();
    }

    private static void sheet(Matrix4f m, float light) {
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        for (int s = 0; s < 12; s++) {
            float a0 = s * 30.0F, a1 = a0 + 30.0F;
            buf.vertex(m, sx(a0, 40.0F), sy(40.0F), sz(a0, 40.0F)).color(0.8F, 0.85F, 1.0F, 0.0F).next();
            buf.vertex(m, sx(a0, -6.0F), sy(-6.0F), sz(a0, -6.0F)).color(0.8F, 0.85F, 1.0F, light).next();
            buf.vertex(m, sx(a1, -6.0F), sy(-6.0F), sz(a1, -6.0F)).color(0.8F, 0.85F, 1.0F, light).next();
            buf.vertex(m, sx(a1, 40.0F), sy(40.0F), sz(a1, 40.0F)).color(0.8F, 0.85F, 1.0F, 0.0F).next();
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }

    /**
     * A flat picture hung on the sphere at (az, el), facing the middle. {@code w} and {@code h} are its half sizes, {@code turn} turns it
     * about the line of sight, in degrees.
     */
    private static void hang(BufferBuilder buf, Matrix4f m, float az, float el, float w, float h, float turn, float r, float g, float b, float a, float u0, float u1) {
        float ar = az * 0.017453292F, er = el * 0.017453292F;
        float dx = MathHelper.cos(er) * MathHelper.sin(ar), dy = MathHelper.sin(er), dz = MathHelper.cos(er) * MathHelper.cos(ar);
        // to the right along the horizon, and up along the sphere
        float rx = MathHelper.cos(ar), rz = -MathHelper.sin(ar);
        float ux = -MathHelper.sin(er) * MathHelper.sin(ar), uy = MathHelper.cos(er), uz = -MathHelper.sin(er) * MathHelper.cos(ar);
        float ct = MathHelper.cos(turn * 0.017453292F), st = MathHelper.sin(turn * 0.017453292F);
        float ax = (rx * ct + ux * st) * w, ay = uy * st * w, az2 = (rz * ct + uz * st) * w;
        float bx = (-rx * st + ux * ct) * h, by = uy * ct * h, bz = (-rz * st + uz * ct) * h;
        float cx = dx * R, cy = dy * R, cz = dz * R;
        buf.vertex(m, cx - ax + bx, cy - ay + by, cz - az2 + bz).texture(u0, 0.0F).color(r, g, b, a).next();
        buf.vertex(m, cx - ax - bx, cy - ay - by, cz - az2 - bz).texture(u0, 1.0F).color(r, g, b, a).next();
        buf.vertex(m, cx + ax - bx, cy + ay - by, cz + az2 - bz).texture(u1, 1.0F).color(r, g, b, a).next();
        buf.vertex(m, cx + ax + bx, cy + ay + by, cz + az2 + bz).texture(u1, 0.0F).color(r, g, b, a).next();
    }

    private static void clouds(Matrix4f m, Face f, float ticks) {
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        for (int t = 0; t < NEBULA.length; t++) {
            RenderSystem.setShaderTexture(0, NEBULA[t]);
            BufferBuilder buf = Tessellator.getInstance().getBuffer();
            buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
            for (int i = 0; i < CLOUDS.length; i++) {
                float[] c = CLOUDS[i];
                if ((int)c[4] != t) {
                    continue;
                }
                float[] tint = c[5] == 0.0F ? f.cloudA : f.cloudB;
                float breath = 0.8F + 0.2F * MathHelper.sin(ticks * 0.011F + i * 1.7F);
                hang(buf, m, c[0], c[1], c[2], c[2], c[3] + ticks * 0.004F * (i % 2 == 0 ? 1.0F : -1.0F), tint[0], tint[1], tint[2], f.cloudLight * breath, 0.0F, 1.0F);
            }
            BufferRenderer.drawWithGlobalProgram(buf.end());
        }
    }

    /** The bright stars twinkle. In a nightmare the brightest of them open as eyes, in pairs, and blink. */
    private static void bright(Matrix4f m, Face f, float ticks, float starlight) {
        float eyes = MathHelper.clamp((ClientDream.dread - 0.3F) / 0.5F, 0.0F, 1.0F);
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.setShaderTexture(0, GLINT);
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        for (int i = 0; i < BRIGHT.length; i++) {
            float[] s = BRIGHT[i];
            float twinkle = 0.55F + 0.45F * MathHelper.sin(ticks * 0.05F * s[4] + s[3]);
            float a = twinkle * Math.min(1.0F, starlight) * (i < 26 ? 1.0F - eyes : 1.0F);
            if (a <= 0.01F) {
                continue;
            }
            // warm ones and cold ones
            float warm = i % 3 == 0 ? 1.0F : 0.0F;
            hang(buf, m, s[0], s[1], s[2], s[2], 0.0F, f.star[0], f.star[1] * (1.0F - 0.12F * warm), f.star[2] * (1.0F - 0.35F * warm), a, 0.0F, 1.0F);
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
        if (eyes > 0.01F) {
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderTexture(0, EYE);
            buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
            for (int i = 0; i < 26; i++) {
                float[] s = BRIGHT[i];
                // each pair opens in its own time, and now and then shuts for a moment
                float open = MathHelper.clamp((eyes - i / 60.0F) * 3.0F, 0.0F, 1.0F);
                float phase = (ticks * 0.012F + s[3]) % 4.0F;
                float lid = phase < 0.08F ? 0.1F : 1.0F;
                if (open <= 0.01F) {
                    continue;
                }
                float size = 1.6F + s[2] * 0.7F;
                float gap = size * 1.25F / MathHelper.cos(s[1] * 0.017453292F) * 0.5729578F;
                hang(buf, m, s[0] - gap, s[1], size, size * 0.5F * lid * open, 0.0F, 1.0F, 1.0F, 1.0F, open, 0.0F, 1.0F);
                hang(buf, m, s[0] + gap, s[1], size, size * 0.5F * lid * open, 0.0F, 1.0F, 1.0F, 1.0F, open, 0.0F, 1.0F);
            }
            BufferRenderer.drawWithGlobalProgram(buf.end());
            RenderSystem.blendFuncSeparate(770, 1, 1, 0);
        }
    }

    /** Now and then a star falls. */
    private static void falling(Matrix4f m, Face f, long now, float delta, float light, long period, long salt) {
        long turn = now / period;
        float t = (now % period + delta) / 22.0F;
        if (t >= 1.0F || light <= 0.05F) {
            return;
        }
        Random random = Random.create(turn * 7919L + salt);
        float az = random.nextFloat() * 360.0F, el = 28.0F + random.nextFloat() * 40.0F;
        float heading = random.nextFloat() * 50.0F - 25.0F;
        float run = 26.0F;
        float a = MathHelper.sin(t * 3.1415927F) * light;
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.setShaderTexture(0, GLINT);
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        for (int i = 0; i < 9; i++) {
            float back = t - i * 0.022F;
            if (back < 0.0F) {
                break;
            }
            float k = a * (1.0F - i / 9.0F);
            hang(buf, m, az + back * run * MathHelper.cos(heading * 0.017453292F) / MathHelper.cos(el * 0.017453292F), el - back * run * (0.5F + MathHelper.sin(heading * 0.017453292F) * 0.3F),
                1.6F - i * 0.13F, 1.6F - i * 0.13F, 0.0F, f.star[0], f.star[1], f.star[2] * 0.85F, k, 0.0F, 1.0F);
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }

    /** The far streams: three ribbons that wind below the horizon, the light in them flowing. */
    private static void ribbons(Matrix4f m, Face f) {
        // the light of a stream is its own colour, whatever sky is behind it: first it covers, then it glows
        RenderSystem.defaultBlendFunc();
        ribbons(m, f, 1.0F);
        RenderSystem.blendFuncSeparate(770, 1, 1, 0);
        ribbons(m, f, 0.3F);
    }

    private static void ribbons(Matrix4f m, Face f, float light) {
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.setShaderTexture(0, RIBBON);
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        int seg = 90;
        for (float[] r : RIBBONS) {
            float a = Math.min(1.0F, f.ribbonLight * (0.6F + r[5] * 0.6F)) * light;
            for (int s = 0; s < seg; s++) {
                float a0 = s * 360.0F / seg, a1 = (s + 1) * 360.0F / seg;
                float e0 = r[0] + r[1] * MathHelper.sin(a0 * 0.017453292F * r[2] + r[3]) + 1.5F * MathHelper.sin(a0 * 0.017453292F * 7.0F + r[3] * 3.0F);
                float e1 = r[0] + r[1] * MathHelper.sin(a1 * 0.017453292F * r[2] + r[3]) + 1.5F * MathHelper.sin(a1 * 0.017453292F * 7.0F + r[3] * 3.0F);
                float u0 = a0 / 360.0F * 10.0F - flowAt * (1.0F + r[5]), u1 = a1 / 360.0F * 10.0F - flowAt * (1.0F + r[5]);
                // a stream is wider in one place and narrower in another
                float w0 = r[4] * 0.5F * (1.0F + 0.35F * MathHelper.sin(a0 * 0.017453292F * 3.0F + r[3] * 2.0F));
                float w1 = r[4] * 0.5F * (1.0F + 0.35F * MathHelper.sin(a1 * 0.017453292F * 3.0F + r[3] * 2.0F));
                buf.vertex(m, sx(a0, e0 + w0), sy(e0 + w0), sz(a0, e0 + w0)).texture(u0, 0.0F).color(f.ribbon[0], f.ribbon[1], f.ribbon[2], a).next();
                buf.vertex(m, sx(a0, e0 - w0), sy(e0 - w0), sz(a0, e0 - w0)).texture(u0, 1.0F).color(f.ribbon[0], f.ribbon[1], f.ribbon[2], a).next();
                buf.vertex(m, sx(a1, e1 - w1), sy(e1 - w1), sz(a1, e1 - w1)).texture(u1, 1.0F).color(f.ribbon[0], f.ribbon[1], f.ribbon[2], a).next();
                buf.vertex(m, sx(a1, e1 + w1), sy(e1 + w1), sz(a1, e1 + w1)).texture(u1, 0.0F).color(f.ribbon[0], f.ribbon[1], f.ribbon[2], a).next();
            }
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }

    /** The sea of mist: two sheets that drift across each other, thick underfoot and thinning to nothing towards the horizon. */
    private static void mist(Matrix4f m, Face f, Vec3d cam, float ticks, double level) {
        float y = (float)Math.min(level - cam.y, -3.0);
        float[] radius = {0.0F, 45.0F, 100.0F, 170.0F, 260.0F};
        float[] thick = {1.0F, 1.0F, 0.8F, 0.4F, 0.0F};
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.setShaderTexture(0, MIST);
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        for (int layer = 0; layer < 2; layer++) {
            float[] c = layer == 0 ? f.mistA : f.mistB;
            float tile = layer == 0 ? 110.0F : 47.0F;
            float du = (float)(cam.x % tile / tile) + ticks * (layer == 0 ? 0.00035F : -0.0006F), dv = (float)(cam.z % tile / tile) + ticks * (layer == 0 ? 0.0002F : 0.00045F);
            float a = f.mistLight * (layer == 0 ? 1.0F : 0.55F);
            float h = y - layer * 2.5F;
            int seg = 24;
            for (int ring = 0; ring + 1 < radius.length; ring++) {
                for (int s = 0; s < seg; s++) {
                    float a0 = s * 6.2831855F / seg, a1 = (s + 1) * 6.2831855F / seg;
                    mistAt(buf, m, radius[ring], a0, h, tile, du, dv, c, a * thick[ring]);
                    mistAt(buf, m, radius[ring + 1], a0, h, tile, du, dv, c, a * thick[ring + 1]);
                    mistAt(buf, m, radius[ring + 1], a1, h, tile, du, dv, c, a * thick[ring + 1]);
                    mistAt(buf, m, radius[ring], a1, h, tile, du, dv, c, a * thick[ring]);
                }
            }
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }

    private static void mistAt(BufferBuilder buf, Matrix4f m, float radius, float angle, float y, float tile, float du, float dv, float[] c, float a) {
        float x = MathHelper.cos(angle) * radius, z = MathHelper.sin(angle) * radius;
        buf.vertex(m, x, y, z).texture(x / tile + du, z / tile + dv).color(c[0], c[1], c[2], a).next();
    }

    /** The islands that drift past. A nightmare turns them over. */
    private static void isles(Matrix4f m, Face f, float ticks, float dread) {
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        float shade = 1.0F - dread * 0.55F;
        for (int t = 0; t < ISLAND.length; t++) {
            RenderSystem.setShaderTexture(0, ISLAND[t]);
            BufferBuilder buf = Tessellator.getInstance().getBuffer();
            buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
            for (int i = 0; i < ISLES.length; i++) {
                float[] s = ISLES[i];
                if ((int)s[4] != t) {
                    continue;
                }
                float az = s[0] + ticks * 0.05F * s[3];
                float el = s[1] + MathHelper.sin(ticks * 0.006F + s[5]) * 1.2F;
                float turn = MathHelper.clamp((dread - 0.25F - i * 0.06F) * 2.5F, 0.0F, 1.0F) * 180.0F + MathHelper.sin(ticks * 0.004F + s[5]) * 2.0F;
                hang(buf, m, az, el, s[2], s[2] * 0.75F, turn, shade, shade * (1.0F - dread * 0.3F), shade * (1.0F - dread * 0.3F), 1.0F, s[3] > 0.0F ? 0.0F : 1.0F, s[3] > 0.0F ? 1.0F : 0.0F);
            }
            BufferRenderer.drawWithGlobalProgram(buf.end());
        }
    }

    private static void quad(Matrix4f m, Identifier texture, float size, float height) {
        RenderSystem.setShaderTexture(0, texture);
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
        buf.vertex(m, -size, height, -size).texture(0.0F, 0.0F).next();
        buf.vertex(m, size, height, -size).texture(1.0F, 0.0F).next();
        buf.vertex(m, size, height, size).texture(1.0F, 1.0F).next();
        buf.vertex(m, -size, height, size).texture(0.0F, 1.0F).next();
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }
}
