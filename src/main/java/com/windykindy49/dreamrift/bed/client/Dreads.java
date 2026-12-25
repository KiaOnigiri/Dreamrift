package com.windykindy49.dreamrift.bed.client;

import com.windykindy49.dreamrift.bed.entity.DreadEntity;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

/** What other children are afraid of, as one sees it: she who stands in the dark under the floor, he who swims, he who is there in the flash only, and she who is soft and says nothing. */
final class Dreads extends EntityRenderer<DreadEntity> {
    private static final Identifier PIKE = Look.skin("pike"), FINS = Look.skin("pike_fins"), COAT = Look.skin("lug_coat"), FACE = Look.skin("lug_face");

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
            float side = MathHelper.sin(swing * 0.55F - t * 5.2F) * (0.1F + t * t * 1.9F), up = 0.0F;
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
    static void hush(MatrixStack m, VertexConsumerProvider to, int light, int state, float since, float age, float swing) {
        if (state == 3 || state == 4) {
            return;
        }
        Kit k = new Kit(m, light);
        float gone = state == 5 ? MathHelper.clamp(1.0F - since / 50.0F, 0.0F, 1.0F) : 1.0F;
        if (gone <= 0.02F) {
            return;
        }
        k.push().size(gone);
        if (state == 1 || state == 2) {
            // she lies: a heap of wool with a cheek on it
            float down = Math.min(1.0F, since / 12.0F), breath = MathHelper.sin(age * 0.05F) * 0.12F;
            k.egg("plush_white", 0.0, 0.5 + breath, -0.3, 2.7, 1.5 + (1.0F - down) * 2.0F + breath, 2.9).egg("plush_white", -1.3, 0.1, 1.0, 1.6, 0.9, 1.5).egg("plush_white", 1.5, 0.2, 0.6, 1.5, 0.9, 1.7);
            for (int s = -1; s <= 1; s += 2) {
                k.push().move(s * 1.7, 0.9, 1.0).turn('y', -s * 32.0F).turn('x', 34.0F).box("plush_white", -0.34, -0.3, 0.0, 0.34, 0.3, 2.8).egg("plush_white", 0.0, -0.1, 3.0, 0.46, 0.34, 0.6).pop();
            }
            k.push().move(0.2, 1.7 + breath, 1.3).turn('z', 72.0F * down).turn('y', 10.0F);
            head(k, age, true);
            k.pop().pop();
            k.draw(to);
            return;
        }
        float step = MathHelper.sin(swing * 0.9F), sway = MathHelper.sin(age * 0.04F) * 2.5F;
        k.turn('z', sway).move(0.0, 0.1 + Math.abs(step) * 0.12, 0.0);
        // a long shirt of felt: it does not touch the floor, and does not rustle
        double[][] fold = {{0.1, 1.55}, {1.1, 1.38}, {2.2, 1.16}, {3.3, 0.96}, {4.3, 0.84}};
        for (int i = 0; i < fold.length; i++) {
            double by = i == 0 ? step * 0.22 : i == 1 ? step * 0.12 : 0.0;
            k.push().move(0.0, 0.0, by).drum("plush_white", 0.0, fold[i][0], 0.0, fold[i][0] + 1.3, fold[i][1]).pop();
        }
        for (int i = 0; i < 7; i++) {
            k.push().turn('y', i * 51.4F).box("plush_white", -0.34, 0.0 - i % 3 * 0.12, 1.1, 0.34, 0.8, 1.52 + step * 0.05).pop();
        }
        k.egg("plush_white", 0.0, 5.5, 0.0, 1.16, 0.8, 0.86);
        // one arm hangs, down to her knees. The finger of the other lies where there might be a mouth
        k.push().move(-1.0, 5.7, 0.0).turn('z', -7.0F).turn('x', step * 7.0F).box("plush_white", -0.30, -3.6, -0.30, 0.30, 0.1, 0.30).egg("plush_white", 0.0, -4.0, 0.0, 0.38, 0.6, 0.34).pop();
        k.push().move(1.0, 5.6, 0.1).turn('z', 14.0F).turn('x', -44.0F).box("plush_white", -0.30, -1.9, -0.30, 0.30, 0.1, 0.30).move(0.0, -1.8, 0.0).turn('z', 46.0F).turn('x', -116.0F).box("plush_white", -0.27, -2.2, -0.27, 0.27, 0.1, 0.27).pop();
        k.push().move(0.0, 6.5, 0.12).turn('z', MathHelper.sin(age * 0.03F) * 6.0F).turn('x', 4.0F);
        head(k, age, false);
        k.egg("plush_white", 0.30, 0.30, 1.16, 0.30, 0.34, 0.24).box("plush_white", -0.02, 0.28, 1.06, 0.16, 0.98, 1.24);
        k.pop().pop();
        // flakes of cotton come off her, and fall as if there were no hurry
        for (int i = 0; i < 9; i++) {
            float t = (age * 0.006F + i / 9.0F) % 1.0F, turn = i * 2.4F + age * 0.012F, r = 1.2F + i % 3 * 0.7F;
            double s = 0.07 + i % 3 * 0.03;
            k.push().move(MathHelper.cos(turn) * r, 7.4 * (1.0F - t), MathHelper.sin(turn) * r).turn('y', turn * 80.0F).turn('x', age + i * 40.0F).box("plush_white", -s, -s * 0.5, -s, s, s * 0.5, s).pop();
        }
        k.draw(to);
    }

    private static void head(Kit k, float age, boolean asleep) {
        k.egg("plush_white", 0.0, 0.9, 0.0, 1.14, 1.16, 1.06).egg("plush_white", 0.0, 1.5, -0.36, 1.04, 0.8, 0.9);
        for (int s = -1; s <= 1; s += 2) {
            // her eyes are sewn: two stitches that look down
            k.push().move(s * 0.46, 1.02, 0.98).turn('z', s * 9.0F).box("paint_gray", -0.24, -0.04, 0.0, 0.24, 0.04, 0.10).box("paint_gray", -0.17, -0.15, 0.0, -0.11, -0.02, 0.09).box("paint_gray", 0.0 - 0.03, -0.18, 0.0, 0.03, -0.02, 0.09).box("paint_gray", 0.11, -0.15, 0.0, 0.17, -0.02, 0.09).pop();
            k.box("plush_pink", s * 0.70 - 0.16, 0.52, 0.84, s * 0.70 + 0.16, 0.74, 0.93);
        }
    }

    @Override
    public Identifier getTexture(DreadEntity e) {
        return PIKE;
    }
}
