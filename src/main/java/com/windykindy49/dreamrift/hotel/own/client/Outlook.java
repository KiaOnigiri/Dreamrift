package com.windykindy49.dreamrift.hotel.own.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.DimensionEffects;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.profiler.Profiler;
import org.joml.Matrix4f;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.client.DreamSky;
import com.windykindy49.dreamrift.hotel.client.HotelSky;
import com.windykindy49.dreamrift.hotel.own.Own;

/** What there is to be seen outside: out of the windows of a number, and over the ground before its door. */
final class Outlook {
    private static final Identifier MOON = new Identifier("textures/environment/moon_phases.png");
    private static final float[][] STARS = new float[420][];

    static {
        java.util.Random r = new java.util.Random(4242L);
        for (int i = 0; i < STARS.length; i++) {
            double y = r.nextDouble() * 1.1 - 0.1, a = r.nextDouble() * Math.PI * 2.0, q = Math.sqrt(Math.max(0.0, 1.0 - y * y));
            STARS[i] = new float[]{(float)(q * Math.cos(a)), (float)y, (float)(q * Math.sin(a)), 0.14F + r.nextFloat() * 0.12F, r.nextFloat() * 6.28F};
        }
    }

    private Outlook() {
    }

    static void init() {
        DimensionRenderingRegistry.registerDimensionEffects(Dreamrift.id("own_room"), new DimensionEffects(Float.NaN, false, DimensionEffects.SkyType.NORMAL, false, false) {
            @Override
            public Vec3d adjustFogColor(Vec3d color, float sunHeight) {
                return new Vec3d(0.035, 0.036, 0.07);
            }

            @Override
            public boolean useThickFog(int camX, int camY) {
                return false;
            }
        });
        DimensionRenderingRegistry.registerSkyRenderer(Own.WORLD, context -> number(context, OwnClient.sky(), OwnClient.size()));
        DimensionRenderingRegistry.registerCloudRenderer(Own.WORLD, context -> { });
        DimensionRenderingRegistry.registerWeatherRenderer(Own.WORLD, context -> { });
    }

    /** Outside of the windows of a number: rain and the house across the street, or stars; round the largest the sky of the common plane. */
    private static void number(WorldRenderContext context, int sky, int size) {
        if (size >= 2) {
            // (that sky changes the farther out one is on the plane; here one is always in the middle of it)
            DreamSky.render(new Elsewhere(context, context.matrixStack(), new Vec3d(8.0, 96.0, 8.0), context.camera().getYaw()), DreamSky.PLANE);
        } else {
            HotelSky.render(context, sky);
        }
    }

    // ------------------------------------------------------------------------------------------------ as seen through a door

    private static float angle(long time) {
        double d = MathHelper.fractionalPart(time / 24000.0 - 0.25), e = 0.5 - Math.cos(d * Math.PI) / 2.0;
        return (float)(d * 2.0 + e) / 3.0F;
    }

    private static boolean overworld(Scene s) {
        return s.effects.equals(net.minecraft.world.dimension.DimensionTypes.OVERWORLD_ID);
    }

    /** The colour things sink into that are far away. */
    static float[] rim(Scene s) {
        if (s.size >= 0) {
            return new float[]{0.035F, 0.036F, 0.07F};
        }
        float r = (s.fogColor >> 16 & 255) / 255.0F, g = (s.fogColor >> 8 & 255) / 255.0F, b = (s.fogColor & 255) / 255.0F;
        if (overworld(s)) {
            float sun = MathHelper.clamp(MathHelper.cos(angle(s.timeOfDay) * MathHelper.TAU) * 2.0F + 0.5F, 0.0F, 1.0F), wet = 1.0F - s.rain * 0.4F;
            return new float[]{r * (sun * 0.94F + 0.06F) * wet, g * (sun * 0.94F + 0.06F) * wet, b * (sun * 0.91F + 0.09F) * wet};
        }
        if (s.effects.equals(net.minecraft.world.dimension.DimensionTypes.THE_END_ID)) {
            return new float[]{r * 0.15F, g * 0.15F, b * 0.15F};
        }
        return s.effects.equals(net.minecraft.world.dimension.DimensionTypes.THE_NETHER_ID) ? new float[]{r, g, b} : new float[]{r * 0.8F, g * 0.8F, b * 0.8F};
    }

    /** Draws the sky over the piece of a world that is seen through a door. */
    static void sky(WorldRenderContext ctx, Scene s, MatrixStack m, Vec3d eye, float turn, Matrix4f projection) {
        WorldRenderContext there = new Elsewhere(ctx, m, eye, ctx.camera().getYaw() + turn);
        String of = s.effects.getNamespace().equals(Dreamrift.ID) ? s.effects.getPath() : "";
        if (s.size >= 0) {
            number(there, s.sky, s.size);
            return;
        }
        if (of.equals("plane") || of.equals("dreams")) {
            DreamSky.render(there, of.equals("plane") ? DreamSky.PLANE : DreamSky.PERSONAL);
            return;
        }
        if (!overworld(s)) {
            return;                                                          // what is there is all of one colour, and the picture has been washed with it
        }
        float a = angle(s.timeOfDay), sun = MathHelper.clamp(MathHelper.cos(a * MathHelper.TAU) * 2.0F + 0.5F, 0.0F, 1.0F);
        float[] rim = rim(s), top = {(s.skyColor >> 16 & 255) / 255.0F * sun, (s.skyColor >> 8 & 255) / 255.0F * sun, (s.skyColor & 255) / 255.0F * sun};
        Matrix4f p = m.peek().getPositionMatrix();
        RenderSystem.depthMask(false);
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        int n = 16;
        float[] at = {90.0F, 40.0F, 16.0F, 2.0F};
        float[][] c = {top, top, {MathHelper.lerp(0.5F, top[0], rim[0]), MathHelper.lerp(0.5F, top[1], rim[1]), MathHelper.lerp(0.5F, top[2], rim[2])}, rim};
        for (int i = 0; i < 3; i++) {
            for (int k = 0; k < n; k++) {
                ring(buf, p, k * MathHelper.TAU / n, at[i], c[i]);
                ring(buf, p, (k + 1) * MathHelper.TAU / n, at[i], c[i]);
                ring(buf, p, (k + 1) * MathHelper.TAU / n, at[i + 1], c[i + 1]);
                ring(buf, p, k * MathHelper.TAU / n, at[i + 1], c[i + 1]);
            }
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
        float stars = MathHelper.clamp(1.0F - (MathHelper.cos(a * MathHelper.TAU) * 2.0F + 0.25F), 0.0F, 1.0F), dry = 1.0F - s.rain;
        stars = stars * stars * 0.5F * dry;
        m.push();
        m.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotationDegrees(-90.0F));
        m.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_X.rotationDegrees(a * 360.0F));
        p = m.peek().getPositionMatrix();
        RenderSystem.blendFuncSeparate(770, 1, 1, 0);
        if (stars > 0.0F) {
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);
            buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
            for (float[] q : STARS) {
                star(buf, p, q, stars);
            }
            BufferRenderer.drawWithGlobalProgram(buf.end());
        }
        if (dry > 0.0F) {
            RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
            RenderSystem.setShaderTexture(0, MOON);
            int phase = (int)Math.floorMod(s.timeOfDay / 24000L, 8L), u = phase % 4, v = phase / 4;
            float u0 = u / 4.0F, v0 = v / 2.0F, u1 = u0 + 0.25F, v1 = v0 + 0.5F, r = 20.0F;
            buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
            buf.vertex(p, -r, -100.0F, r).texture(u1, v1).color(1.0F, 1.0F, 1.0F, dry).next();
            buf.vertex(p, r, -100.0F, r).texture(u0, v1).color(1.0F, 1.0F, 1.0F, dry).next();
            buf.vertex(p, r, -100.0F, -r).texture(u0, v0).color(1.0F, 1.0F, 1.0F, dry).next();
            buf.vertex(p, -r, -100.0F, -r).texture(u1, v0).color(1.0F, 1.0F, 1.0F, dry).next();
            BufferRenderer.drawWithGlobalProgram(buf.end());
        }
        m.pop();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
    }

    private static void ring(BufferBuilder buf, Matrix4f m, float a, float el, float[] c) {
        float e = el * 0.017453292F, q = MathHelper.cos(e) * 90.0F;
        buf.vertex(m, MathHelper.cos(a) * q, MathHelper.sin(e) * 90.0F, MathHelper.sin(a) * q).color(c[0], c[1], c[2], 1.0F).next();
    }

    private static void star(BufferBuilder buf, Matrix4f m, float[] q, float light) {
        // a little square across the way one looks at it
        float x = q[0], y = q[1], z = q[2], s = q[3] * 0.9F, f = MathHelper.sqrt(x * x + z * z);
        float rx = f < 0.01F ? 1.0F : z / f, rz = f < 0.01F ? 0.0F : -x / f, ux = -y * (f < 0.01F ? 0.0F : x / f), uy = f, uz = -y * (f < 0.01F ? 1.0F : z / f);
        float ck = MathHelper.cos(q[4]) * s, sk = MathHelper.sin(q[4]) * s;
        float[][] c = {{-ck + sk, -sk - ck}, {ck + sk, sk - ck}, {ck - sk, sk + ck}, {-ck - sk, -sk + ck}};
        for (float[] k : c) {
            buf.vertex(m, x * 85.0F + rx * k[0] + ux * k[1], y * 85.0F + uy * k[1], z * 85.0F + rz * k[0] + uz * k[1]).color(1.0F, 1.0F, 1.0F, light).next();
        }
    }

    /** An eye that is somewhere else than the one that looks. */
    private static final class Eye extends Camera {
        void at(Vec3d pos, float yaw, float pitch) {
            this.setRotation(yaw, pitch);
            this.setPos(pos);
        }
    }

    /** What is told to whoever draws a sky, for an eye that is elsewhere. */
    private record Elsewhere(WorldRenderContext of, MatrixStack matrixStack, Camera camera) implements WorldRenderContext {
        Elsewhere(WorldRenderContext of, MatrixStack m, Vec3d at, float yaw) {
            this(of, m, new Eye());
            ((Eye)this.camera).at(at, yaw, of.camera().getPitch());
        }

        @Override
        public WorldRenderer worldRenderer() {
            return this.of.worldRenderer();
        }

        @Override
        public float tickDelta() {
            return this.of.tickDelta();
        }

        @Override
        public long limitTime() {
            return this.of.limitTime();
        }

        @Override
        public boolean blockOutlines() {
            return false;
        }

        @Override
        public GameRenderer gameRenderer() {
            return this.of.gameRenderer();
        }

        @Override
        public LightmapTextureManager lightmapTextureManager() {
            return this.of.lightmapTextureManager();
        }

        @Override
        public Matrix4f projectionMatrix() {
            return this.of.projectionMatrix();
        }

        @Override
        public ClientWorld world() {
            return this.of.world() != null ? this.of.world() : MinecraftClient.getInstance().world;
        }

        @Override
        public Profiler profiler() {
            return this.of.profiler();
        }

        @Override
        public boolean advancedTranslucency() {
            return false;
        }

        @Override
        public VertexConsumerProvider consumers() {
            return this.of.consumers();
        }

        @Override
        public Frustum frustum() {
            return this.of.frustum();
        }
    }
}
