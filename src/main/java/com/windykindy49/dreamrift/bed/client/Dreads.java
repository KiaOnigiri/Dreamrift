package com.windykindy49.dreamrift.bed.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.bed.entity.DreadEntity;
import com.windykindy49.dreamrift.bed.room.Dread;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** What other children are afraid of, as one sees it: she who stands in the dark under the floor, he who swims, he who is there in the flash only, and she who is soft and says nothing. */
final class Dreads extends EntityRenderer<DreadEntity> {
    private static final Identifier PIKE = Look.skin("pike"), FINS = Look.skin("pike_fins"), COAT = Look.skin("lug_coat"), FACE = Look.skin("lug_face"), HUSH = Look.skin("hush");

    Dreads(EntityRendererFactory.Context ctx) {
        super(ctx);
    }

    @Override
    public boolean shouldRender(DreadEntity e, Frustum frustum, double x, double y, double z) {
        return true;
    }

    @Override
    public void render(DreadEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider to, int light) {
        float age = e.age + delta, since = Math.max(0.0F, age - e.since), turned = MathHelper.lerpAngleDegrees(delta, e.prevYaw, e.getYaw());
        m.push();
        switch (e.kind()) {
            case HEIGHT -> heron(m, to, light, e.state(), since, age, turned, e.headWas.lerp(e.head, delta), MathHelper.lerp(delta, e.goneWas, e.gone));
            case WATER -> {
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-turned));
                pike(m, to, light, e.state(), since, age, MathHelper.lerp(delta, e.swingWas, e.swing));
            }
            case STORM -> {
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-turned));
                // he is there for as long as the flash lasts, and a little longer before one's eyes
                float seen = e.state() == 0 || e.state() == 9 ? 0.0F : Abroad.flash(delta);
                if (seen > 0.02F) {
                    lug(m, to, seen, age, e.near(), Math.max(0.0F, 1.0F - (age - e.recoiled) / 30.0F));
                }
            }
            case SILENCE -> {
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-turned));
                hush(m, to, light, e.state(), since, age, MathHelper.lerp(delta, e.swingWas, e.swing));
            }
        }
        m.pop();
        super.render(e, yaw, delta, m, to, light);
    }

    // ------------------------------------------------------------------ she who stands under the floor
    static void heron(MatrixStack m, VertexConsumerProvider to, int light, int state, float since, float age, float yaw, Vec3d head, float gone) {
        Kit k = new Kit(m, light);
        double rad = Math.toRadians(-yaw), fx = Math.sin(rad), fz = Math.cos(rad);
        k.push().turn('y', -yaw);
        float bob = MathHelper.sin(age * 0.05F) * 0.3F, sit = state == 5 ? Math.min(1.0F, since / 40.0F) * 5.0F : 0.0F;
        k.move(0.0, bob - sit, 0.0);
        // legs that have no end: they go down till there is nothing to be seen of them
        for (int s = -1; s <= 1; s += 2) {
            float step = MathHelper.sin(gone * 0.5F + (s > 0 ? 3.14F : 0.0F)) * 18.0F * (state == 0 ? 1.0F : 0.2F);
            k.push().move(s * 1.1, -1.6, 0.3).turn('x', step).box("plush_gray", -0.6, -2.4, -0.6, 0.6, 0.4, 0.6).box("paint_gray", -0.26, -12.0, -0.26, 0.26, -2.2, 0.26);
            k.move(0.0, -12.0, 0.0).ball("paint_gray", 0.0, 0.0, 0.0, 0.52).turn('x', -step * 0.8F - 6.0F).box("paint_gray", -0.22, -46.0, -0.22, 0.22, 0.0, 0.22).pop();
        }
        k.egg("plush_gray", 0.0, 0.6, -0.4, 2.6, 2.3, 4.0).box("plush_light_gray", -1.6, -1.2, -1.8, 1.6, -0.4, 2.4);
        for (int s = -1; s <= 1; s += 2) {
            k.push().move(s * 2.1, 1.4, 0.2).turn('z', -s * 9.0F).turn('x', 9.0F).box("plush_gray", -0.34, -2.2, -3.6, 0.34, 1.0, 2.2).box("plush_black", -0.38, -2.4, -5.6, 0.38, -0.4, -1.6).box("plush_black", -0.36, -1.8, -6.6, 0.36, -0.8, -5.2).pop();
        }
        k.push().move(0.0, 0.4, -4.0).turn('x', 26.0F).box("plush_gray", -1.0, -0.4, -2.6, 1.0, 0.3, 0.4).box("plush_black", -0.7, -0.3, -4.0, 0.7, 0.2, -2.2).pop();
        k.pop();
        // the neck, from between her shoulders to wherever her head is: first back, then up and over
        Vec3d s0 = new Vec3d(fx * 2.6, 1.8 + bob - sit, fz * 2.6), h = head;
        double far = h.subtract(s0).length();
        Vec3d out = new Vec3d(h.x - s0.x, 0.0, h.z - s0.z);
        out = out.lengthSquared() < 0.01 ? new Vec3d(fx, 0.0, fz) : out.normalize();
        Vec3d c1 = s0.add(-out.x * 1.0, far * 0.55, -out.z * 1.0), c2 = h.add(-out.x * (state == 3 ? 5.0 : 4.0), state == 3 ? 7.0 : 1.6, -out.z * (state == 3 ? 5.0 : 4.0));
        Vec3d was = s0;
        int n = 18;
        for (int i = 1; i <= n; i++) {
            double t = i / (double)n, u = 1.0 - t;
            Vec3d p = s0.multiply(u * u * u).add(c1.multiply(3.0 * u * u * t)).add(c2.multiply(3.0 * u * t * t)).add(h.multiply(t * t * t));
            joint(k, was, p, 0.98 - 0.42 * t, i % 5 == 3 ? "plush_gray" : "plush_light_gray");
            was = p;
        }
        // the head looks where it goes; when she takes something, straight down
        float way = (float)Math.toDegrees(Math.atan2(out.x, out.z)), nod = state == 3 ? 78.0F : state == 5 ? 60.0F : 14.0F + MathHelper.sin(age * 0.06F) * 8.0F, tip = state == 2 ? MathHelper.sin(age * 0.09F) * 34.0F : 0.0F;
        k.push().move(h.x, h.y, h.z).turn('y', way + tip).turn('x', nod);
        k.egg("plush_light_gray", 0.0, 0.0, 0.3, 0.92, 0.84, 1.4);
        k.box("plush_black", -0.94, 0.16, -1.0, 0.94, 0.44, 1.2);
        for (int i = 0; i < 3; i++) {
            k.push().move((i - 1) * 0.3, 0.5, -0.8).turn('x', -22.0F - i % 2 * 10.0F).turn('y', (i - 1) * 9.0F).box("plush_black", -0.09, -0.06, -3.4 + i % 2 * 0.8, 0.09, 0.08, 0.2).pop();
        }
        float gape = state == 3 && since < 9.0F ? 14.0F : state == 2 ? 2.0F + 2.0F * Math.max(0.0F, MathHelper.sin(age * 0.21F)) : 0.0F;
        k.push().move(0.0, 0.06, 1.3).turn('x', -gape).box("paint_yellow", -0.40, -0.02, 0.0, 0.40, 0.36, 1.6).box("paint_yellow", -0.28, 0.0, 1.5, 0.28, 0.28, 3.6).box("paint_yellow", -0.16, 0.0, 3.4, 0.16, 0.18, 5.4).pop();
        k.push().move(0.0, -0.04, 1.3).turn('x', gape).box("paint_yellow", -0.36, -0.28, 0.0, 0.36, 0.0, 1.6).box("paint_yellow", -0.24, -0.22, 1.5, 0.24, 0.0, 3.6).box("paint_yellow", -0.13, -0.14, 3.4, 0.13, 0.0, 5.2).pop();
        if (state == 3 && since > 9.0F || state == 4 && since < 26.0F) {
            // what she has taken
            k.push().move(0.0, 0.0, 6.2).turn('z', 16.0F).box("wood_honey", -2.0, -0.4, -1.4, 2.0, 0.4, 2.4).pop();
        }
        boolean shut = state == 5 && since > 30.0F;
        for (int s = -1; s <= 1; s += 2) {
            double x = s * 0.90;
            if (shut) {
                k.box("plush_gray", x - 0.10, 0.06, 0.36, x + 0.10, 0.60, 0.98).box("paint_black", x + s * 0.09 - 0.02, 0.22, 0.34, x + s * 0.09 + 0.02, 0.29, 1.0);
            } else {
                k.bright().box("glow_moon", x - 0.10, 0.04, 0.34, x + 0.10, 0.66, 0.98).plain().box("paint_black", x + s * 0.09 - 0.03, 0.18, 0.56, x + s * 0.09 + 0.03, 0.52, 0.80);
            }
        }
        k.pop();
        k.draw(to);
    }

    /** A piece of something that bends, from one point to another. */
    private static void joint(Kit k, Vec3d a, Vec3d b, double r, String of) {
        Vec3d d = b.subtract(a);
        double l = d.length();
        if (l < 1.0E-4) {
            return;
        }
        k.push().move(a.x, a.y, a.z).turn('y', (float)Math.toDegrees(Math.atan2(d.x, d.z))).turn('x', (float)-Math.toDegrees(Math.asin(MathHelper.clamp(d.y / l, -1.0, 1.0))));
        k.box(of, -r, -r * 0.7, -0.1, r, r * 0.7, l + 0.1).box(of, -r * 0.7, -r, -0.098, r * 0.7, r, l + 0.098).pop();
    }

    // ------------------------------------------------------------------ he who lives where water goes out
    private static final int SLICES = 22;
    private static final float LONG = 24.0F;

    /** How high and how wide he is at so much of his length, from the tip of the snout to the root of the tail. */
    private static float[] girth(float t) {
        float body = t < 0.26F ? (float)Math.pow(t / 0.26F, 0.62) : t < 0.60F ? 1.0F : 1.0F - 0.74F * (float)Math.pow((t - 0.60F) / 0.40F, 1.3);
        float flat = t < 0.24F ? 0.62F + 0.38F * t / 0.24F : 1.0F;
        return new float[]{(0.34F + 2.1F * body) * flat, 0.30F + 1.42F * body};
    }

    /** How far to the side he is just there, as he swims. */
    private static float bent(float t, float swing) {
        return MathHelper.sin(swing * 0.55F - t * 5.2F) * (0.1F + t * t * 1.9F);
    }

    /** Seen from above he is a shadow as long as the carpet: through the water one would hardly make him out, so it is laid on the water once that has been drawn. */
    static void shadow(WorldRenderContext ctx) {
        if (Abroad.dread() != Dread.WATER) {
            return;
        }
        Vec3d eye = ctx.camera().getPos();
        float delta = ctx.tickDelta();
        for (Entity of : ctx.world().getEntities()) {
            if (!(of instanceof DreadEntity e) || e.kind() != Dread.WATER) {
                continue;
            }
            float since = Math.max(0.0F, e.age + delta - e.since), there = e.state() == 4 ? MathHelper.clamp(1.0F - since / 60.0F, 0.0F, 1.0F) : 1.0F, dark = (e.state() == 1 ? 0.60F : 0.76F) * there;
            if (dark < 0.02F) {
                continue;
            }
            float yaw = MathHelper.lerpAngleDegrees(delta, e.prevYaw, e.getYaw()) * 0.017453292F, sin = MathHelper.sin(yaw), cos = MathHelper.cos(yaw), swing = MathHelper.lerp(delta, e.swingWas, e.swing);
            Vec3d at = e.getLerpedPos(delta);
            BufferBuilder b = Tessellator.getInstance().getBuffer();
            Matrix4f p = ctx.matrixStack().peek().getPositionMatrix();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);
            b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
            float[] was = null;
            for (int i = 0; i <= SLICES + 2; i++) {
                // (the last two are his tail fin)
                float t = i / (float)SLICES, wide = i > SLICES ? 0.5F + (i - SLICES) * 0.3F : girth(t)[1] * 1.1F, z = LONG * 0.42F - t * LONG, x = bent(t, swing);
                double wx = at.x + x * cos - z * sin, wz = at.z + x * sin + z * cos;
                float y = surface(ctx.world(), wx, at.y, wz);
                float[] now = Float.isNaN(y) ? null : new float[]{(float)(wx - eye.x), (float)(y - eye.y) + 0.03F, (float)(wz - eye.z), wide, i == 0 || i == SLICES + 2 ? 0.0F : dark};
                if (now != null && was != null && now[1] < 0.0F) {
                    // three strips side by side: dark along the middle, and nothing at the edges
                    float[] across = {-1.7F, -0.62F, 0.62F, 1.7F};
                    for (int k = 0; k < 3; k++) {
                        float a0 = k == 0 ? 0.0F : 1.0F, a1 = k == 2 ? 0.0F : 1.0F, l = across[k], r = across[k + 1];
                        b.vertex(p, was[0] + l * was[3] * cos, was[1], was[2] + l * was[3] * sin).color(0.004F, 0.016F, 0.035F, was[4] * a0).next();
                        b.vertex(p, was[0] + r * was[3] * cos, was[1], was[2] + r * was[3] * sin).color(0.004F, 0.016F, 0.035F, was[4] * a1).next();
                        b.vertex(p, now[0] + r * now[3] * cos, now[1], now[2] + r * now[3] * sin).color(0.004F, 0.016F, 0.035F, now[4] * a1).next();
                        b.vertex(p, now[0] + l * now[3] * cos, now[1], now[2] + l * now[3] * sin).color(0.004F, 0.016F, 0.035F, now[4] * a0).next();
                    }
                }
                was = now;
            }
            Tessellator.getInstance().draw();
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
        }
    }

    /** How high the water stands over a spot, or nothing where there is none. */
    private static float surface(ClientWorld world, double x, double y, double z) {
        BlockPos at = BlockPos.ofFloored(x, y + 0.5, z);
        float top = Float.NaN;
        for (int i = 0; i < 5; i++) {
            FluidState f = world.getFluidState(at);
            if (!f.isEmpty()) {
                top = at.getY() + f.getHeight(world, at);
            } else if (i > 0) {
                break;
            }
            at = at.up();
        }
        return top;
    }

    static void pike(MatrixStack m, VertexConsumerProvider to, int light, int state, float since, float age, float swing) {
        float gape = state == 3 && since < 16.0F ? MathHelper.sin(Math.min(1.0F, since / 8.0F) * 3.14F) : state == 2 ? 0.30F : 0.06F + 0.04F * MathHelper.sin(age * 0.1F), gone = state == 4 ? MathHelper.clamp(1.0F - since / 60.0F, 0.0F, 1.0F) : 1.0F;
        if (gone <= 0.01F) {
            return;
        }
        m.push();
        m.scale(gone, gone, gone);
        // his middle is where he is; he looks to the south
        m.translate(0.0, 1.0, LONG * 0.42);
        MatrixStack.Entry e = m.peek();
        VertexConsumer c = to.getBuffer(RenderLayer.getEntityCutoutNoCull(PIKE));
        float[][][] ring = new float[SLICES + 1][][];
        for (int i = 0; i <= SLICES; i++) {
            float t = i / (float)SLICES, z = -t * LONG;
            float[] g = girth(t);
            float side = bent(t, swing), up = 0.0F;
            // back, shoulder, side, flank, belly: the same on both sides
            ring[i] = new float[][]{{side, g[0] * 0.52F + up, z}, {g[1] * 0.66F, g[0] * 0.38F, 0}, {g[1], 0.0F, 0}, {g[1] * 0.74F, -g[0] * 0.36F, 0}, {side, -g[0] * 0.50F, z}};
        }
        // (the first fifth of him is mouth: the upper half of it stays, the lower opens)
        float[] v = {0.0F, 0.22F, 0.50F, 0.78F, 1.0F};
        for (int i = 0; i < SLICES; i++) {
            float u0 = i / (float)SLICES, u1 = (i + 1) / (float)SLICES;
            boolean snout = i < 5;
            for (int s = -1; s <= 1; s += 2) {
                for (int r = 0; r < (snout ? 2 : 4); r++) {
                    skin(c, e, ring[i], ring[i + 1], r, s, u0, u1, v, light, 0.0F, 0.0F);
                }
                if (snout) {
                    float d0 = gape * (5 - i) * 0.42F, d1 = gape * (4 - i) * 0.42F;
                    for (int r = 2; r < 4; r++) {
                        skin(c, e, ring[i], ring[i + 1], r, s, u0, u1, v, light, -d0, -d1);
                    }
                }
            }
        }
        // the roof of the mouth and the floor of it: black
        VertexConsumer dark = to.getBuffer(RenderLayer.getEntityCutoutNoCull(FINS));
        for (int i = 0; i < 5; i++) {
            float[][] a = ring[i], b = ring[i + 1];
            float d0 = gape * (5 - i) * 0.42F, d1 = gape * (4 - i) * 0.42F;
            for (int k = 0; k < 2; k++) {
                float ya = k == 0 ? 0.0F : -d0, yb = k == 0 ? 0.0F : -d1;
                quad(dark, e, new float[]{a[0][0] - a[2][0], ya, a[0][2], a[0][0] + a[2][0], ya, a[0][2], b[0][0] + b[2][0], yb, b[0][2], b[0][0] - b[2][0], yb, b[0][2]}, 0.02F, 0.80F, 0.10F, 0.98F, light, 0xFFFFFFFF, 0, 1, 0);
            }
            for (int s = -1; s <= 1; s += 2) {
                // teeth: long ones below, short ones above
                float xa = a[0][0] + s * a[2][0] * 0.96F, xb = b[0][0] + s * b[2][0] * 0.96F;
                quad(dark, e, new float[]{xa, 0.05F, a[0][2], xa, -0.50F, a[0][2], xb, -0.50F, b[0][2], xb, 0.05F, b[0][2]}, 0.5F + i * 0.05F, 0.76F, 0.55F + i * 0.05F, 0.86F, light, 0xFFFFFFFF, s, 0, 0);
                quad(dark, e, new float[]{xa, 0.62F - d0, a[0][2], xa, -0.05F - d0, a[0][2], xb, -0.05F - d1, b[0][2], xb, 0.62F - d1, b[0][2]}, 0.75F + i * 0.05F, 0.76F, 0.80F + i * 0.05F, 0.86F, light, 0xFFFFFFFF, s, 0, 0);
            }
        }
        // fins: on the back near the tail, under it, two by the gills, and the tail itself
        float[][] b = ring[17], tail = ring[SLICES];
        quad(dark, e, new float[]{ring[15][0][0], 3.0F, ring[15][0][2] - 0.6F, ring[15][0][0], 0.6F, ring[15][0][2], ring[19][0][0], 0.4F, ring[19][0][2], ring[19][0][0], 2.4F, ring[19][0][2] - 1.0F}, 0.0F, 0.0F, 0.25F, 0.36F, light, 0xFFFFFFFF, 1, 0, 0);
        quad(dark, e, new float[]{b[0][0], -0.5F, b[0][2] + 1.0F, b[0][0], -2.4F, b[0][2] - 0.4F, ring[20][0][0], -1.9F, ring[20][0][2] - 0.6F, ring[20][0][0], -0.3F, ring[20][0][2]}, 0.25F, 0.36F, 0.0F, 0.0F, light, 0xFFFFFFFF, 1, 0, 0);
        float flap = MathHelper.sin(age * 0.18F) * 0.5F;
        for (int s = -1; s <= 1; s += 2) {
            quad(dark, e, new float[]{ring[7][0][0] + s * 1.2F, -0.7F, ring[7][0][2], ring[7][0][0] + s * 3.2F, -1.6F + flap, ring[7][0][2] - 1.2F, ring[7][0][0] + s * 2.9F, -1.8F + flap, ring[7][0][2] - 2.8F, ring[7][0][0] + s * 1.2F, -0.9F, ring[7][0][2] - 1.4F}, 0.27F, 0.0F, 0.48F, 0.34F, light, 0xFFFFFFFF, 0, 1, 0);
        }
        float wag = MathHelper.sin(swing * 0.55F - 6.3F) * 2.6F;
        quad(dark, e, new float[]{tail[0][0], 0.6F, tail[0][2] + 0.3F, tail[0][0], -0.6F, tail[0][2] + 0.3F, tail[0][0] + wag, -2.8F, tail[0][2] - 3.6F, tail[0][0] + wag, 2.8F, tail[0][2] - 3.6F}, 0.0F, 0.40F, 0.42F, 0.74F, light, 0xFFFFFFFF, 1, 0, 0);
        // the eyes: gold, and flat as a plate
        for (int s = -1; s <= 1; s += 2) {
            float x = ring[4][0][0] + s * (ring[4][2][0] * 0.80F + 0.02F), z = ring[4][0][2] - 0.2F;
            quad(dark, e, new float[]{x - s * 0.18F, 0.98F, z + 0.44F, x + s * 0.06F, 0.18F, z + 0.44F, x + s * 0.06F, 0.18F, z - 0.44F, x - s * 0.18F, 0.98F, z - 0.44F}, 0.52F, 0.0F, 0.72F, 0.32F, Math.max(light, 0x00B000B0), 0xFFFFFFFF, s, 0, 0);
        }
        m.pop();
    }

    private static void skin(VertexConsumer c, MatrixStack.Entry e, float[][] a, float[][] b, int r, int s, float u0, float u1, float[] v, int light, float da, float db) {
        float ca = a[0][0], cb = b[0][0], za = a[0][2], zb = b[0][2];
        float xa0 = r == 0 ? ca : ca + s * a[r][0], xa1 = r == 3 ? ca : ca + s * a[r + 1][0], xb0 = r == 0 ? cb : cb + s * b[r][0], xb1 = r == 3 ? cb : cb + s * b[r + 1][0];
        quad(c, e, new float[]{xa0, a[r][1] + da, za, xa1, a[r + 1][1] + da, za, xb1, b[r + 1][1] + db, zb, xb0, b[r][1] + db, zb}, u0, v[r], u1, v[r + 1], light, 0xFFFFFFFF, s * (r == 0 ? 0.3F : r == 3 ? 0.4F : 0.95F), r == 0 ? 0.95F : r == 1 ? 0.4F : r == 2 ? -0.3F : -0.9F, 0.0F);
    }

    /** Four corners in order: upper left, lower left, lower right, upper right of its part of the picture (the first two lie at u0). */
    private static void quad(VertexConsumer c, MatrixStack.Entry e, float[] p, float u0, float v0, float u1, float v1, int light, int argb, float nx, float ny, float nz) {
        float[][] uv = {{u0, v0}, {u0, v1}, {u1, v1}, {u1, v0}};
        for (int i = 0; i < 4; i++) {
            Look.corner(c, e.getPositionMatrix(), e.getNormalMatrix(), p[i * 3], p[i * 3 + 1], p[i * 3 + 2], uv[i][0], uv[i][1], argb, light, OverlayTexture.DEFAULT_UV, nx, ny, nz);
        }
    }

    // ------------------------------------------------------------------ he who comes with the thunder
    static void lug(MatrixStack m, VertexConsumerProvider to, float seen, float age, int near, float recoil) {
        int a = (int)(255.0F * MathHelper.clamp(seen * 1.4F, 0.0F, 1.0F)), argb = a << 24 | 0xFFFFFF;
        float lean = Math.min(1.0F, near / 8.0F) * 16.0F - recoil * 14.0F;
        m.push();
        m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(lean * 0.4F));
        VertexConsumer c = to.getBuffer(RenderLayer.getEntityTranslucent(COAT));
        MatrixStack.Entry e = m.peek();
        int l = Look.BRIGHT;
        // the coat: four sides that widen downwards; the picture has the front of it, the side and the back one beside the other
        float[][] at = {{0.8F, 5.4F, 3.6F}, {8.0F, 4.7F, 3.2F}, {14.0F, 4.6F, 3.0F}, {18.2F, 4.9F, 2.7F}, {19.6F, 3.2F, 2.3F}};
        for (int i = 0; i + 1 < at.length; i++) {
            float y0 = at[i][0], y1 = at[i + 1][0], w0 = at[i][1], w1 = at[i + 1][1], d0 = at[i][2], d1 = at[i + 1][2], v1 = 1.0F - y0 / 20.0F, v0 = 1.0F - y1 / 20.0F;
            quad(c, e, new float[]{-w1, y1, d1, -w0, y0, d0, w0, y0, d0, w1, y1, d1}, 0.0F, v0, 0.375F, v1, l, argb, 0, 0, 1);
            quad(c, e, new float[]{w1, y1, -d1, w0, y0, -d0, -w0, y0, -d0, -w1, y1, -d1}, 0.625F, v0, 1.0F, v1, l, shade(argb, 0.62F), 0, 0, -1);
            quad(c, e, new float[]{w1, y1, d1, w0, y0, d0, w0, y0, -d0, w1, y1, -d1}, 0.375F, v0, 0.625F, v1, l, shade(argb, 0.78F), 1, 0, 0);
            quad(c, e, new float[]{-w1, y1, -d1, -w0, y0, -d0, -w0, y0, d0, -w1, y1, d1}, 0.375F, v0, 0.625F, v1, l, shade(argb, 0.78F), -1, 0, 0);
        }
        quad(c, e, new float[]{-3.2F, 19.6F, -2.3F, -3.2F, 19.6F, 2.3F, 3.2F, 19.6F, 2.3F, 3.2F, 19.6F, -2.3F}, 0.4F, 0.0F, 0.6F, 0.1F, l, argb, 0, 1, 0);
        // the arms: too long, and what he does with them one does not see till the next flash
        for (int s = -1; s <= 1; s += 2) {
            m.push();
            m.translate(s * 4.7, 17.8, 0.0);
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(s * (9.0F + near * 0.6F)));
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-10.0F - near * 7.0F - (s > 0 ? 8.0F : 0.0F)));
            MatrixStack.Entry p = m.peek();
            sleeve(c, p, 1.7F, 0.0F, 2.0F, -11.5F, argb, l);
            m.translate(0.0, -11.5, 0.0);
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-16.0F));
            VertexConsumer h = to.getBuffer(RenderLayer.getEntityTranslucent(FACE));
            hand(h, m.peek(), s, argb, l);
            c = to.getBuffer(RenderLayer.getEntityTranslucent(COAT));
            m.pop();
        }
        // the hood, and what is in it
        m.push();
        m.translate(0.0, 19.0, 0.6);
        m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(12.0F + lean));
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.sin(near * 2.3F) * 10.0F));
        MatrixStack.Entry p = m.peek();
        float hw = 3.1F, hh = 6.6F, hd = 2.9F;
        quad(c, p, new float[]{hw, hh, -hd, hw * 1.1F, 0, -hd, -hw * 1.1F, 0, -hd, -hw, hh, -hd}, 0.66F, 0.02F, 0.96F, 0.30F, l, shade(argb, 0.6F), 0, 0, -1);
        for (int s = -1; s <= 1; s += 2) {
            quad(c, p, new float[]{s * hw, hh, -hd, s * hw * 1.1F, 0, -hd, s * hw * 1.1F, 0, hd, s * hw * 0.92F, hh * 0.92F, hd * 1.2F}, 0.40F, 0.02F, 0.60F, 0.30F, l, shade(argb, 0.8F), s, 0, 0);
        }
        quad(c, p, new float[]{-hw, hh, -hd, -hw * 0.92F, hh * 0.92F, hd * 1.2F, hw * 0.92F, hh * 0.92F, hd * 1.2F, hw, hh, -hd}, 0.40F, 0.02F, 0.60F, 0.16F, l, argb, 0, 1, 0);
        VertexConsumer f = to.getBuffer(RenderLayer.getEntityTranslucent(FACE));
        quad(f, p, new float[]{-hw * 0.95F, hh * 0.93F, hd * 0.9F, -hw * 1.05F, 0.1F, hd * 0.9F, hw * 1.05F, 0.1F, hd * 0.9F, hw * 0.95F, hh * 0.93F, hd * 0.9F}, 0.0F, 0.0F, 0.5F, 1.0F, l, argb, 0, 0, 1);
        m.pop();
        m.pop();
        // his boots stand on the floor whatever the rest of him does
        Kit k = new Kit(m, Look.BRIGHT);
        if (a > 200) {
            for (int s = -1; s <= 1; s += 2) {
                k.box("rubber_black", s * 2.2 - 1.3, 0.0, -1.6, s * 2.2 + 1.3, 1.5, 3.6).box("rubber_black", s * 2.2 - 1.1, 1.4, -1.5, s * 2.2 + 1.1, 2.6, 1.3).box("rubber_gray", s * 2.2 - 1.34, 0.0, -1.64, s * 2.2 + 1.34, 0.3, 3.7);
            }
        }
        k.draw(to);
    }

    private static int shade(int argb, float k) {
        int c = (int)(255.0F * k);
        return argb & 0xFF000000 | c << 16 | c << 8 | c;
    }

    private static void sleeve(VertexConsumer c, MatrixStack.Entry p, float r0, float y0, float r1, float y1, int argb, int l) {
        for (int i = 0; i < 4; i++) {
            float[][] q = {{-1, 1}, {1, 1}, {1, -1}, {-1, -1}};
            float[] a = q[i], b = q[(i + 1) % 4];
            quad(c, p, new float[]{a[0] * r0, y0, a[1] * r0, a[0] * r1, y1, a[1] * r1, b[0] * r1, y1, b[1] * r1, b[0] * r0, y0, b[1] * r0}, 0.40F, 0.2F, 0.60F, 0.8F, l, shade(argb, i == 0 ? 1.0F : i == 2 ? 0.6F : 0.8F), 0, 0, 1);
        }
    }

    private static void hand(VertexConsumer c, MatrixStack.Entry p, int s, int argb, int l) {
        // a palm and four fingers, as flat pictures from two sides
        quad(c, p, new float[]{-2.1F * s, 0.4F, 0.6F, -2.1F * s, -5.2F, 0.6F, 2.1F * s, -5.2F, 0.6F, 2.1F * s, 0.4F, 0.6F}, 0.5F, 0.0F, 1.0F, 1.0F, l, argb, 0, 0, 1);
        quad(c, p, new float[]{-2.1F * s, 0.4F, -0.4F, -2.1F * s, -5.2F, -0.4F, 2.1F * s, -5.2F, -0.4F, 2.1F * s, 0.4F, -0.4F}, 0.5F, 0.0F, 1.0F, 1.0F, l, shade(argb, 0.7F), 0, 0, -1);
    }

    // ------------------------------------------------------------------ she near whom nothing is to be heard
    /** Her sheet: what she has on, seen all round; the shawl; her head; a sleeve; a hand. */
    private static final float SW = 304.0F, SH = 152.0F;
    private static final float[] ROBE = {0, 0, 176, 96}, SHAWL = {176, 0, 304, 96}, HEAD = {0, 96, 120, 144}, SLEEVE = {120, 96, 160, 152}, HAND = {160, 96, 192, 128};

    static void hush(MatrixStack m, VertexConsumerProvider to, int light, int state, float since, float age, float swing) {
        if (state == 3 || state == 4) {
            return;
        }
        float gone = state == 5 ? MathHelper.clamp(1.0F - since / 50.0F, 0.0F, 1.0F) : 1.0F;
        if (gone <= 0.02F) {
            return;
        }
        VertexConsumer c = to.getBuffer(RenderLayer.getEntityCutoutNoCull(HUSH));
        m.push();
        m.scale(gone, gone, gone);
        if (state == 1 || state == 2) {
            lies(m, c, light, Math.min(1.0F, since / 14.0F), age);
        } else {
            goes(m, c, light, age, swing);
        }
        // flakes of cotton come off her, and fall as if there were no hurry
        float high = state == 1 || state == 2 ? 3.4F : 7.6F;
        for (int i = 0; i < 9; i++) {
            float t = (age * 0.006F + i / 9.0F) % 1.0F, turn = i * 2.4F + age * 0.012F, r = 1.5F + i % 3 * 0.7F, h = 0.10F + i % 3 * 0.035F;
            m.push();
            m.translate(MathHelper.cos(turn) * r, high * (1.0F - t), MathHelper.sin(turn) * r);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(turn * 80.0F));
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(MathHelper.sin(age * 0.05F + i * 1.7F) * 50.0F));
            quad(c, m.peek(), new float[]{-h, h, 0, -h, -h, 0, h, -h, 0, h, h, 0}, (196 + i % 3 * 12) / SW, 98 / SH, (206 + i % 3 * 12) / SW, 108 / SH, light, 0xFFFFFFFF, 0, 1, 0);
            m.pop();
        }
        m.pop();
    }

    /** She stands, or goes without a step to be seen: a long shirt of felt, a shawl of cotton wool over her head, and a finger where there might be a mouth. */
    private static void goes(MatrixStack m, VertexConsumer c, int light, float age, float swing) {
        float breath = MathHelper.sin(age * 0.045F), drift = MathHelper.sin(swing * 0.5F) * 0.12F;
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.sin(age * 0.031F) * 1.8F));
        m.translate(0.0, 0.12 + breath * 0.05, 0.0);
        float[][] robe = {{5.95F, 0.34F, 0.34F, 0, 0}, {5.62F, 0.78F, 0.56F, 0, 0}, {5.05F, 1.02F + breath * 0.02F, 0.74F + breath * 0.03F, 0, 0}, {4.1F, 0.94F, 0.76F, 0, 0}, {3.1F, 1.04F, 0.88F, 0, drift * 0.2F}, {2.1F, 1.26F, 1.10F, 0, drift * 0.5F}, {1.1F, 1.54F, 1.36F, 0, drift * 0.8F},
            {0.35F, 1.80F, 1.62F, 0, drift}, {0.0F, 1.92F, 1.74F, 0, drift * 1.1F}};
        loft(c, m.peek(), robe, 18, -3.14159F, 3.14159F, ROBE, light, age, 0.075F, 7, 1.0F);
        // one arm hangs, and what is left over of the sleeve hangs from it
        m.push();
        m.translate(-0.86, 5.3, 0.02);
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-10.0F + breath * 1.2F));
        m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-4.0F + drift * 30.0F));
        sleeve(c, m, light, 2.9F, 0.30F, 0.52F, age, 1.0F);
        m.translate(0.0, -2.9, 0.06);
        palm(c, m, light, false, 1.0F);
        m.pop();
        // the other is raised: its elbow is before her, and the finger where a mouth would be
        float[] arm = {0.84F, 5.2F, 0.10F}, bow = {0.98F, 4.36F, 1.34F}, lips = {0.05F, 6.93F + breath * 0.02F, 1.30F};
        m.push();
        along(m, arm, bow);
        sleeve(c, m, light, 1.5F, 0.30F, 0.34F, age, 1.0F);
        m.pop();
        m.push();
        along(m, bow, lips);
        sleeve(c, m, light, 1.66F, 0.32F, 0.44F, age, -1.0F);
        m.translate(0.0, -1.72, 0.0);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(200.0F));
        palm(c, m, light, true, -1.0F);
        m.pop();
        m.push();
        m.translate(0.0, 6.0, 0.06);
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.sin(age * 0.027F) * 5.0F));
        m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(5.0F + breath));
        head(c, m, light, age, 1.0F);
        m.pop();
        // the shawl lies over her head, and hangs down behind her
        float back = drift * 0.6F;
        float[][] shawl = {{8.62F, 0.30F, 0.28F, 0, -0.10F}, {8.42F, 0.88F, 0.80F, 0, -0.10F}, {7.9F, 1.26F, 1.16F, 0, -0.08F}, {7.1F, 1.38F, 1.30F, 0, -0.10F}, {6.3F, 1.28F, 1.16F, 0, -0.16F}, {5.7F, 1.30F, 1.02F, 0, -0.10F}, {5.1F, 1.44F, 1.10F, 0, -0.08F + back * 0.2F},
            {4.2F, 1.40F, 1.18F, 0, -0.14F + back * 0.5F}, {3.2F, 1.46F, 1.34F, 0, -0.20F + back}};
        loft(c, m.peek(), shawl, 16, 0.82F, 5.463F, SHAWL, light, age, 0.05F, 5, 1.0F);
    }

    /** She lies on something, and has laid her cheek on it. */
    private static void lies(MatrixStack m, VertexConsumer c, int light, float down, float age) {
        float breath = MathHelper.sin(age * 0.05F) * 0.06F, up = 1.0F + (1.0F - down) * 1.6F;
        float[][] heap = {{2.5F * up + breath, 0.4F, 0.4F, 0, -0.5F}, {2.3F * up + breath, 1.3F, 1.2F, 0, -0.5F}, {1.8F * up + breath, 2.0F, 1.9F, 0, -0.4F}, {1.1F * up, 2.5F, 2.4F, 0, -0.3F}, {0.4F, 2.9F, 2.8F, 0, -0.2F}, {-0.2F, 3.2F, 3.1F, 0, -0.1F}, {-0.8F, 3.4F, 3.3F, 0, 0}};
        loft(c, m.peek(), heap, 18, -3.14159F, 3.14159F, ROBE, light, age, 0.06F, 7, 1.0F);
        for (int s = -1; s <= 1; s += 2) {
            m.push();
            along(m, new float[]{s * 1.5F, 1.5F * up, 0.5F}, new float[]{s * 0.55F, 0.35F, 2.9F});
            sleeve(c, m, light, 2.6F, 0.36F, 0.50F, age, 1.0F);
            m.translate(0.0, -2.62, 0.0);
            palm(c, m, light, false, 1.0F);
            m.pop();
        }
        m.push();
        m.translate(0.55 * down, 1.5 * up + breath + 0.35, 0.9);
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-66.0F * down));
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-8.0F));
        head(c, m, light, age, 1.0F);
        float[][] shawl = {{2.62F, 0.30F, 0.28F, 0, -0.10F}, {2.42F, 0.88F, 0.80F, 0, -0.10F}, {1.9F, 1.26F, 1.16F, 0, -0.08F}, {1.1F, 1.38F, 1.30F, 0, -0.10F}, {0.3F, 1.30F, 1.22F, 0, -0.18F}, {-0.4F, 1.5F, 1.3F, 0, -0.3F}};
        loft(c, m.peek(), shawl, 16, 0.82F, 5.463F, new float[]{SHAWL[0], 0, SHAWL[2], 58}, light, age, 0.05F, 5, 1.0F);
        m.pop();
    }

    /** Her head, its chin at nought: as smooth as an egg, with eyes that are shut. */
    private static void head(VertexConsumer c, MatrixStack m, int light, float age, float k) {
        int n = 9;
        float[][] r = new float[n + 1][];
        for (int i = 0; i <= n; i++) {
            float t = 1.0F - i * 2.0F / n, w = (float)Math.pow(Math.max(0.0, 1.0 - t * t), 0.42);
            // (narrower where the chin is, fuller at the cheeks)
            float in = t < -0.1F ? 1.0F + (t + 0.1F) * 0.34F : 1.0F;
            r[i] = new float[]{(1.24F + t * 1.26F) * k, 1.10F * w * in * k + 0.02F, 1.06F * w * in * k + 0.02F, 0, 0.02F};
        }
        loft(c, m.peek(), r, 18, -3.14159F, 3.14159F, HEAD, light, age, 0.0F, 0, 1.0F);
    }

    /** From here to there: what is drawn downwards from nought lies along it. */
    private static void along(MatrixStack m, float[] from, float[] to) {
        m.translate(from[0], from[1], from[2]);
        m.multiply(new org.joml.Quaternionf().rotationTo(0.0F, -1.0F, 0.0F, to[0] - from[0], to[1] - from[1], to[2] - from[2]));
    }

    private static void sleeve(VertexConsumer c, MatrixStack m, int light, float long_, float r0, float r1, float age, float lift) {
        float[][] r = {{0.22F, r0 * 0.6F, r0 * 0.6F, 0, 0}, {0.0F, r0, r0, 0, 0}, {-long_ * 0.5F, (r0 + r1) * 0.48F, (r0 + r1) * 0.48F, 0, 0}, {-long_, r1, r1 * 0.9F, 0, 0}, {-long_ + 0.12F, r1 * 0.6F, r1 * 0.55F, 0, 0}};
        loft(c, m.peek(), r, 10, -3.14159F, 3.14159F, SLEEVE, light, age, 0.03F, 4, lift);
    }

    /** A mitten of felt; with one finger up, or without. */
    private static void palm(VertexConsumer c, MatrixStack m, int light, boolean finger, float lift) {
        float[][] r = {{0.24F, 0.17F, 0.13F, 0, 0}, {0.0F, 0.25F, 0.16F, 0, 0}, {-0.34F, 0.28F, 0.17F, 0, 0}, {-0.58F, 0.20F, 0.13F, 0, 0}, {-0.66F, 0.04F, 0.03F, 0, 0}};
        loft(c, m.peek(), r, 8, -3.14159F, 3.14159F, HAND, light, 0.0F, 0.0F, 0, lift);
        m.push();
        m.translate(0.24, -0.12, 0.0);
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(34.0F));
        loft(c, m.peek(), new float[][]{{0.1F, 0.10F, 0.10F, 0, 0}, {-0.26F, 0.10F, 0.10F, 0, 0}, {-0.34F, 0.03F, 0.03F, 0, 0}}, 6, -3.14159F, 3.14159F, HAND, light, 0.0F, 0.0F, 0, lift);
        m.pop();
        if (finger) {
            m.push();
            m.translate(-0.10, -0.5, 0.0);
            loft(c, m.peek(), new float[][]{{0.1F, 0.11F, 0.11F, 0, 0}, {-0.50F, 0.095F, 0.095F, 0, 0}, {-0.62F, 0.03F, 0.03F, 0, 0}}, 6, -3.14159F, 3.14159F, HAND, light, 0.0F, 0.0F, 0, lift);
            m.pop();
        }
    }

    /**
     * A skin over rings: each ring is its height, its half width and half depth, and where its middle is (x, z). It goes round from one angle to another (nought is before her), and has its part of
     * the sheet. {@code wave}: how far the last ring moves in and out, in so many folds; those above it less and less. {@code lift}: 1 where its top is above, -1 where it stands on its head.
     */
    private static void loft(VertexConsumer c, MatrixStack.Entry e, float[][] r, int n, float a0, float a1, float[] of, int light, float age, float wave, int folds, float lift) {
        int k = r.length;
        float[][][] p = new float[k][n + 1][6];
        float whole = Math.abs(r[0][0] - r[k - 1][0]) < 0.01F ? 1.0F : r[0][0] - r[k - 1][0];
        for (int i = 0; i < k; i++) {
            float[] up = r[Math.max(0, i - 1)], low = r[Math.min(k - 1, i + 1)];
            float dy = up[0] - low[0], slope = Math.abs(dy) < 0.001F ? (i == 0 ? 8.0F : -8.0F) : ((low[1] + low[2]) - (up[1] + up[2])) * 0.5F / dy, much = wave * i / (k - 1.0F);
            for (int j = 0; j <= n; j++) {
                float a = a0 + (a1 - a0) * j / n, sin = MathHelper.sin(a), cos = MathHelper.cos(a), w = 1.0F + (folds == 0 ? 0.0F : much * MathHelper.sin(a * folds + age * 0.04F + i * 0.6F));
                float nx = sin * r[i][2], nz = cos * r[i][1], l = Math.max(1.0E-4F, MathHelper.sqrt(nx * nx + nz * nz)), ny = slope;
                // (felt takes light softly: what looks down is not dark for all that)
                ny = 0.42F * lift + MathHelper.clamp(ny, -3.0F, 3.0F) * 0.36F;
                float all = MathHelper.sqrt(1.0F + ny * ny);
                p[i][j] = new float[]{r[i][3] + sin * r[i][1] * w, r[i][0], r[i][4] + cos * r[i][2] * w, nx / l / all, ny / all, nz / l / all};
            }
        }
        for (int i = 0; i + 1 < k; i++) {
            float v0 = (of[1] + 0.5F + (r[0][0] - r[i][0]) / whole * (of[3] - of[1] - 1.0F)) / SH, v1 = (of[1] + 0.5F + (r[0][0] - r[i + 1][0]) / whole * (of[3] - of[1] - 1.0F)) / SH;
            for (int j = 0; j < n; j++) {
                float u0 = (of[0] + 0.5F + (of[2] - of[0] - 1.0F) * j / n) / SW, u1 = (of[0] + 0.5F + (of[2] - of[0] - 1.0F) * (j + 1) / n) / SW;
                float[][] q = {p[i][j], p[i + 1][j], p[i + 1][j + 1], p[i][j + 1]};
                float[][] uv = {{u0, v0}, {u0, v1}, {u1, v1}, {u1, v0}};
                for (int h = 0; h < 4; h++) {
                    Look.corner(c, e.getPositionMatrix(), e.getNormalMatrix(), q[h][0], q[h][1], q[h][2], uv[h][0], uv[h][1], 0xFFFFFFFF, light, OverlayTexture.DEFAULT_UV, q[h][3], q[h][4], q[h][5]);
                }
            }
        }
    }

    @Override
    public Identifier getTexture(DreadEntity e) {
        return PIKE;
    }
}
