package com.windykindy49.dreamrift.bed.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.Rooms;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BackgroundRenderer;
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
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/**
 * What there is outside the window: the evening going out behind the roofs on the other side of the street, the moon with the face it has
 * tonight in the waking world, stars, and a tree, quite near, that moves. The room itself has no sky: before all this stand its painted
 * walls (see {@link Shell}).
 */
final class RoomSky {
    private static final Identifier MOON = new Identifier("textures/environment/moon_phases.png"), STREET = Dreamrift.id("textures/environment/bed_street.png"), TREE = Dreamrift.id("textures/environment/bed_tree.png"),
        HALO = Dreamrift.id("textures/misc/bed_halo.png");
    private static final float[][] DUSK = {{0.20F, 0.20F, 0.42F}, {0.50F, 0.38F, 0.55F}, {0.93F, 0.58F, 0.42F}, {1.0F, 0.78F, 0.50F}}, LATE = {{0.06F, 0.07F, 0.20F}, {0.13F, 0.13F, 0.32F}, {0.30F, 0.20F, 0.40F}, {0.52F, 0.30F, 0.36F}},
        NIGHT = {{0.012F, 0.016F, 0.055F}, {0.022F, 0.032F, 0.095F}, {0.045F, 0.060F, 0.150F}, {0.080F, 0.095F, 0.190F}}, MORNING = {{0.42F, 0.55F, 0.85F}, {0.62F, 0.68F, 0.90F}, {1.0F, 0.80F, 0.72F}, {1.0F, 0.90F, 0.70F}};
    /** How high in the picture of the sky each of its colours is, from the highest down. */
    private static final float[] AT = {620.0F, 260.0F, 90.0F, 10.0F};

    private RoomSky() {
    }

    static void init() {
        DimensionRenderingRegistry.registerDimensionEffects(Dreamrift.id("bed_room"), new DimensionEffects(Float.NaN, false, DimensionEffects.SkyType.NONE, false, false) {
            @Override
            public Vec3d adjustFogColor(Vec3d color, float sunHeight) {
                return air();
            }

            @Override
            public boolean useThickFog(int camX, int camY) {
                return false;
            }
        });
        DimensionRenderingRegistry.registerSkyRenderer(Rooms.WORLD, RoomSky::render);
        DimensionRenderingRegistry.registerCloudRenderer(Rooms.WORLD, context -> { });
        DimensionRenderingRegistry.registerWeatherRenderer(Rooms.WORLD, context -> { });
    }

    /** The colour things sink into that are too far off to be seen well. */
    static Vec3d air() {
        if (Abroad.book()) {
            return Abroad.air();
        }
        float late = Night.evening(0.0F), dark = Night.dark(0.0F), dawn = Night.dawn(0.0F), lamp = Night.lamp(0.0F);
        Vec3d v = new Vec3d(0.54, 0.41, 0.30).lerp(new Vec3d(0.15, 0.10, 0.15), late).lerp(new Vec3d(0.016, 0.020, 0.045), dark);
        return v.lerp(new Vec3d(0.54, 0.43, 0.42), dawn).lerp(new Vec3d(0.42, 0.38, 0.34), lamp);
    }

    private static float mix(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static float[] band(int i, float late, float dark, float dawn) {
        float[] out = new float[3];
        for (int c = 0; c < 3; c++) {
            out[c] = mix(mix(mix(DUSK[i][c], LATE[i][c], late), NIGHT[i][c], dark), MORNING[i][c], dawn);
        }
        return out;
    }

    private static void render(WorldRenderContext ctx) {
        float delta = ctx.tickDelta();
        float late = Night.evening(delta), dark = Night.dark(delta), dawn = Night.dawn(delta), age = ctx.world().getTime() % 240000L + delta;
        Vec3d eye = Rooms.local(ctx.camera().getPos());
        MatrixStack m = ctx.matrixStack();
        BackgroundRenderer.clearFog();
        RenderSystem.depthMask(false);
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        if (Abroad.book()) {
            Abroad.page(m);
            RenderSystem.disableBlend();
            RenderSystem.enableCull();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            return;
        }
        boolean own = Night.own();
        m.push();
        // (all of it is drawn a tenth as large and as far off, which looks the same: a sky six hundred blocks away would lie beyond what the game lets one see)
        m.scale(0.1F, 0.1F, 0.1F);
        m.translate(-eye.x, -eye.y, -eye.z);
        Matrix4f p = m.peek().getPositionMatrix();
        BufferBuilder b = Tessellator.getInstance().getBuffer();
        // the sky itself: a great sheet far behind the street
        float z = -640.0F, x0 = -1500.0F, x1 = 1700.0F;
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        float[] was = band(0, late, dark, dawn);
        color(b, p, x0, 1600.0F, z, was);
        color(b, p, x0, AT[0], z, was);
        color(b, p, x1, AT[0], z, was);
        color(b, p, x1, 1600.0F, z, was);
        for (int i = 1; i < AT.length; i++) {
            float[] now = band(i, late, dark, dawn);
            color(b, p, x0, AT[i - 1], z, was);
            color(b, p, x0, AT[i], z, now);
            color(b, p, x1, AT[i], z, now);
            color(b, p, x1, AT[i - 1], z, was);
            was = now;
        }
        color(b, p, x0, AT[3], z, was);
        color(b, p, x0, -900.0F, z, was);
        color(b, p, x1, -900.0F, z, was);
        color(b, p, x1, AT[3], z, was);
        BufferRenderer.drawWithGlobalProgram(b.end());
        float star = Abroad.storm() ? 0.0F : MathHelper.clamp(late * 1.8F - 0.9F, 0.0F, 1.0F) * (1.0F - dawn);
        if (star > 0.02F) {
            b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
            for (int i = 0; i < 260; i++) {
                int h = (i * 73856093 ^ 0x5bd1e995) * 1103515245 + 12345;
                float a = (h >>> 6 & 1023) / 1023.0F, c = (h >>> 16 & 1023) / 1023.0F, e = (h & 63) / 63.0F;
                float sx = -700.0F + a * 1700.0F, sy = 130.0F + c * 1000.0F, s = 0.7F + e * e * 1.7F;
                float shine = star * (0.45F + 0.55F * e) * (0.8F + 0.2F * MathHelper.sin(age * (0.05F + 0.1F * e) + i));
                int alpha = (int)(255.0F * shine);
                for (int k = 0; k < 4; k++) {
                    b.vertex(p, sx + (k == 0 || k == 3 ? -s : s), sy + (k < 2 ? -s : s), z + 1.0F).color(235, 240, 255, alpha).next();
                }
            }
            BufferRenderer.drawWithGlobalProgram(b.end());
        }
        // the moon hangs where its light comes from, however one moves about the room
        float up = Abroad.storm() ? 0.0F : MathHelper.clamp(late * 2.0F - 0.7F, 0.0F, 1.0F) * (1.0F - dawn);
        if (up > 0.01F) {
            Vec3d way = new Vec3d(0.315, 0.56, -1.0).normalize();
            m.push();
            m.translate(eye.x + way.x * 460.0, eye.y + way.y * 460.0, eye.z + way.z * 460.0);
            m.multiply(ctx.camera().getRotation());
            RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
            RenderSystem.blendFunc(com.mojang.blaze3d.platform.GlStateManager.SrcFactor.SRC_ALPHA, com.mojang.blaze3d.platform.GlStateManager.DstFactor.ONE);
            int face = Night.moon();
            float full = 1.0F - Math.abs(face - 4) / 4.0F;
            sheet(b, m.peek().getPositionMatrix(), HALO, 95.0F, 0.0F, 0.0F, 1.0F, 1.0F, 130, 150, 215, (int)(150.0F * up * (0.25F + 0.75F * (1.0F - full))));
            float u = face % 4 / 4.0F, v = face / 4 % 2 / 2.0F;
            sheet(b, m.peek().getPositionMatrix(), MOON, 44.0F, u, v, u + 0.25F, v + 0.5F, 255, 246, 226, (int)(255.0F * up));
            RenderSystem.defaultBlendFunc();
            m.pop();
        }
        // the houses across the street, darker than the sky behind them
        float day = (1.0F - late) * 0.9F + dawn * 0.9F;
        if (!own) {
            Abroad.view(m, day, age, delta);
            Abroad.wall(m.peek().getPositionMatrix(), air(), delta);
            m.pop();
            RenderSystem.disableBlend();
            RenderSystem.enableCull();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            return;
        }
        int lit = (int)(255.0F * Math.min(1.0F, 0.85F + day));
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        flat(b, p, STREET, -430.0F, -250.0F, -470.0F, 470.0F, 88.0F, lit);
        flat(b, p, STREET, 470.0F, -250.0F, -470.0F, 1370.0F, 88.0F, lit);
        // the lamp down there, which one does not see but for its glow
        // the tree: it stands so near that it could touch the glass
        float sway = MathHelper.sin(age * 0.013F) * 0.6F + MathHelper.sin(age * 0.031F + 2.0F) * 0.4F;
        m.push();
        m.translate(178.0F, 40.0F, -34.0F);
        m.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotationDegrees(sway * (Night.number() >= 3 && dark > 0.5F ? 2.6F : 1.2F)));
        RenderSystem.setShaderTexture(0, TREE);
        b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        Matrix4f t = m.peek().getPositionMatrix();
        int g = (int)(255.0F * (0.75F + 0.25F * day));
        b.vertex(t, -96.0F, 104.0F, 0.0F).texture(0.0F, 0.0F).color(g, g, g, 255).next();
        b.vertex(t, -96.0F, -16.0F, 0.0F).texture(0.0F, 1.0F).color(g, g, g, 255).next();
        b.vertex(t, 0.0F, -16.0F, 0.0F).texture(1.0F, 1.0F).color(g, g, g, 255).next();
        b.vertex(t, 0.0F, 104.0F, 0.0F).texture(1.0F, 0.0F).color(g, g, g, 255).next();
        BufferRenderer.drawWithGlobalProgram(b.end());
        m.pop();
        // and before it all the bare room, with a hole where the window is
        m.pop();
        m.push();
        m.translate(-eye.x, -eye.y, -eye.z);
        Shell.draw(m.peek().getPositionMatrix(), eye, delta);
        m.pop();
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
    }

    private static void color(BufferBuilder b, Matrix4f p, float x, float y, float z, float[] c) {
        b.vertex(p, x, y, z).color(c[0], c[1], c[2], 1.0F).next();
    }

    private static void sheet(BufferBuilder b, Matrix4f p, Identifier what, float s, float u0, float v0, float u1, float v1, int r, int g, int bl, int a) {
        RenderSystem.setShaderTexture(0, what);
        b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        b.vertex(p, -s, -s, 0.0F).texture(u0, v1).color(r, g, bl, a).next();
        b.vertex(p, s, -s, 0.0F).texture(u1, v1).color(r, g, bl, a).next();
        b.vertex(p, s, s, 0.0F).texture(u1, v0).color(r, g, bl, a).next();
        b.vertex(p, -s, s, 0.0F).texture(u0, v0).color(r, g, bl, a).next();
        BufferRenderer.drawWithGlobalProgram(b.end());
    }

    private static void flat(BufferBuilder b, Matrix4f p, Identifier what, float x0, float y0, float z, float x1, float y1, int c) {
        RenderSystem.setShaderTexture(0, what);
        b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        b.vertex(p, x0, y1, z).texture(0.0F, 0.0F).color(c, c, c, 255).next();
        b.vertex(p, x0, y0, z).texture(0.0F, 1.0F).color(c, c, c, 255).next();
        b.vertex(p, x1, y0, z).texture(1.0F, 1.0F).color(c, c, c, 255).next();
        b.vertex(p, x1, y1, z).texture(1.0F, 0.0F).color(c, c, c, 255).next();
        BufferRenderer.drawWithGlobalProgram(b.end());
    }

    static boolean ready() {
        return MinecraftClient.getInstance().world != null;
    }
}
