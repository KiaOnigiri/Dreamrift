package com.windykindy49.dreamrift.guard.night.client;

import com.windykindy49.dreamrift.guard.night.FlowerMotion;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * The head of a moonflower, made up of strips that bend. Told in sixteenths of a block about its own axis: h along it, r away from it. Every petal has at every spot of its length an angle from the axis, one for the
 * bud and another for the open flower, and all that opening is, is going from the one to the other, a petal after a petal, the outer ones first.
 */
final class FlowerShape {
    /** Of the petals of one ring: how many and how turned, how wide, how long and of how many pieces, where they sit, their angles at the foot and at the tip shut and open, how deep their crease is, how the bud is twisted,
     * where they are on the sheet, and when of the opening they begin and how long each takes. */
    private record Ring(int n, float turn, int wide, int tall, int pieces, float r, float h, float footShut, float tipShut, float footOpen, float tipOpen, float creaseShut, float creaseOpen, float twist, int u, int v, float begins, float takes) {
    }

    private static final Ring SEPALS = new Ring(5, 0.0F, 4, 7, 4, 1.4F, 0.0F, 26.0F, -24.0F, 100.0F, 128.0F, 0.9F, 0.5F, 16.0F, 0, 0, 0.0F, 0.35F), OUTER = new Ring(8, 22.5F, 5, 10, 5, 1.2F, 0.6F, 24.0F, -28.0F, 74.0F, 112.0F, 1.2F, 0.8F, 34.0F, 8, 0, 0.06F, 0.40F),
        MIDDLE = new Ring(8, 0.0F, 5, 9, 5, 1.0F, 1.0F, 18.0F, -24.0F, 50.0F, 94.0F, 1.2F, 0.9F, 40.0F, 24, 0, 0.24F, 0.40F), INNER = new Ring(6, 15.0F, 4, 6, 4, 0.8F, 1.3F, 12.0F, -18.0F, 24.0F, 66.0F, 1.0F, 0.8F, 44.0F, 40, 0, 0.46F, 0.40F);
    private static final Ring[] RINGS = {SEPALS, OUTER, MIDDLE, INNER};
    private static final float SHEET = 64.0F, DEGREE = (float)(Math.PI / 180.0);
    /** Which of the outer petals go first when they are cut: here and there, not all from one side. */
    private static final int[] CUT = {2, 6, 4, 0, 3, 7, 1, 5};
    /** Those that stand still, open or shut, look alike all night: they are reckoned once. */
    private static final Map<Integer, float[]> STILL = new HashMap<>();

    private float[] out = new float[4096];
    private int size;

    private FlowerShape() {
    }

    private static float smooth(float x) {
        x = MathHelper.clamp(x, 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    /** The whole head, its axis upright: how far it is open, how far its petals are thrown back, which moon is in its heart and how many petals are gone. Eight numbers for every corner: where it is, where on the sheet, and which way it looks. */
    static float[] head(float open, float flare, int moon, int bare) {
        boolean still = Math.abs(flare) < 0.05F && (open <= 0.0F || open >= 1.0F);
        int key = (open >= 1.0F ? 1 : 0) | (open >= 1.0F ? moon & 7 : 0) << 1 | bare << 4;
        if (still) {
            float[] was = STILL.get(key);
            if (was != null) {
                return was;
            }
        }
        FlowerShape s = new FlowerShape();
        for (Ring ring : RINGS) {
            for (int i = 0; i < ring.n; i++) {
                if (ring == OUTER && gone(i, bare)) {
                    continue;
                }
                float at = ring.begins + (1.0F - ring.begins - ring.takes) * i / Math.max(1, ring.n - 1);
                s.petal(ring, i, smooth((open - at) / ring.takes), flare);
            }
        }
        s.box(1.5F, -1.6F, 0.8F, 0, 14, true);
        float o = smooth((open - 0.55F) / 0.45F);
        if (o > 0.02F) {
            s.heart(o, moon & 7);
        }
        float[] mesh = Arrays.copyOf(s.out, s.size);
        if (still) {
            STILL.put(key, mesh);
        }
        return mesh;
    }

    private static boolean gone(int petal, int bare) {
        for (int i = 0; i < bare && i < CUT.length; i++) {
            if (CUT[i] == petal) {
                return true;
            }
        }
        return false;
    }

    private void petal(Ring p, int i, float t, float flare) {
        float yaw = (p.turn + 360.0F * i / p.n) * DEGREE, r = p.r, h = p.h, piece = p.tall / (float)p.pieces, crease = MathHelper.lerp(t, p.creaseShut, p.creaseOpen);
        float[] was = null;
        for (int j = 0; j <= p.pieces; j++) {
            float s = j / (float)p.pieces, angle;
            if (j > 0) {
                float m = (j - 0.5F) / p.pieces;
                angle = ((p.footShut + (p.tipShut - p.footShut) * m) * (1.0F - t) + (p.footOpen + (p.tipOpen - p.footOpen) * m + flare * (0.4F + m)) * t) * DEGREE;
                r += MathHelper.sin(angle) * piece;
                h += MathHelper.cos(angle) * piece;
            } else {
                angle = (p.footShut * (1.0F - t) + (p.footOpen + flare * 0.4F) * t) * DEGREE;
            }
            // the middle of it lies a little deeper than its edges, and in the bud it goes round the others askew
            float turned = yaw + p.twist * s * (1.0F - t) * DEGREE, ox = MathHelper.cos(turned), oz = MathHelper.sin(turned), half = p.wide / 2.0F, c = crease * 0.5F, away = MathHelper.cos(angle), along = -MathHelper.sin(angle);
            float mx = ox * r, mz = oz * r, sx = -oz * half, sz = ox * half, ax = ox * away * c, ay = along * c, az = oz * away * c;
            float[] now = {mx - sx - ax, h - ay, mz - sz - az, mx + ax, h + ay, mz + az, mx + sx - ax, h - ay, mz + sz - az};
            if (was != null) {
                float v0 = p.v + p.tall * (1.0F - (j - 1) / (float)p.pieces), v1 = p.v + p.tall * (1.0F - s);
                for (int x = 0; x < 2; x++) {
                    float u0 = p.u + half * x, u1 = u0 + half;
                    this.quad(was, x * 3, u0, v0, was, x * 3 + 3, u1, v0, now, x * 3 + 3, u1, v1, now, x * 3, u0, v1);
                }
            }
            was = now;
        }
    }

    /** The moon in the middle of it, as full as the one in the sky, and the threads round it with a grain of light on each. */
    private void heart(float o, int moon) {
        float r = 1.1F + 1.2F * o, top = 1.5F + 0.3F * o;
        this.box(r, 0.8F, top, 12, 18, false);
        float u = moon * 8.0F, v = 32.0F;
        this.quad(new float[]{-r, top, -r, r, top, -r, r, top, r, -r, top, r}, 0, u, v, null, 3, u + 8.0F, v, null, 6, u + 8.0F, v + 8.0F, null, 9, u, v + 8.0F);
        for (int i = 0; i < 12; i++) {
            float y = (30.0F * i + 11.0F) * DEGREE, a = (26.0F + 12.0F * o + i % 3 * 9.0F) * DEGREE, l = (3.0F + i % 2) * o, ox = MathHelper.cos(y), oz = MathHelper.sin(y), sx = -oz * 0.35F, sz = ox * 0.35F;
            float x0 = ox * r * 0.95F, z0 = oz * r * 0.95F, out = MathHelper.sin(a) * l, up = MathHelper.cos(a) * l;
            this.quad(new float[]{x0 - sx, 1.2F, z0 - sz, x0 + sx, 1.2F, z0 + sz, x0 + ox * out + sx, 1.2F + up, z0 + oz * out + sz, x0 + ox * out - sx, 1.2F + up, z0 + oz * out - sz}, 0, 56.0F, 19.0F, null, 3, 57.0F, 19.0F, null, 6, 57.0F, 14.0F,
                null, 9, 56.0F, 14.0F);
        }
    }

    /** An upright box about the axis; its sides lie one after another on the sheet. */
    private void box(float r, float low, float high, int u, int v, boolean ends) {
        float w = r * 2.0F, tall = high - low;
        float[] round = {-r, -r, r, -r, r, r, -r, r};
        for (int k = 0; k < 4; k++) {
            int a = k * 2, b = (k * 2 + 2) % 8;
            this.quad(new float[]{round[a], low, round[a + 1], round[b], low, round[b + 1], round[b], high, round[b + 1], round[a], high, round[a + 1]}, 0, u, v + tall, null, 3, u + w, v + tall, null, 6, u + w, v, null, 9, u, v);
        }
        if (ends) {
            this.quad(new float[]{-r, high, -r, r, high, -r, r, high, r, -r, high, r}, 0, u, v, null, 3, u + w, v, null, 6, u + w, v + w, null, 9, u, v + w);
            this.quad(new float[]{-r, low, -r, r, low, -r, r, low, r, -r, low, r}, 0, u, v + tall - w, null, 3, u + w, v + tall - w, null, 6, u + w, v + tall, null, 9, u, v + tall);
        }
    }

    /** Four corners, each out of an array (the first one's, where none is given) at a place in it. */
    private void quad(float[] a, int ai, float u0, float v0, float[] b, int bi, float u1, float v1, float[] c, int ci, float u2, float v2, float[] d, int di, float u3, float v3) {
        b = b == null ? a : b;
        c = c == null ? a : c;
        d = d == null ? a : d;
        float ex = b[bi] - a[ai], ey = b[bi + 1] - a[ai + 1], ez = b[bi + 2] - a[ai + 2], fx = d[di] - a[ai], fy = d[di + 1] - a[ai + 1], fz = d[di + 2] - a[ai + 2];
        float nx = fy * ez - fz * ey, ny = fz * ex - fx * ez, nz = fx * ey - fy * ex, l = MathHelper.sqrt(nx * nx + ny * ny + nz * nz);
        l = l < 1.0E-6F ? 1.0F : l;
        if (this.size + 32 > this.out.length) {
            this.out = Arrays.copyOf(this.out, this.out.length * 2);
        }
        this.corner(a, ai, u0, v0, nx / l, ny / l, nz / l);
        this.corner(b, bi, u1, v1, nx / l, ny / l, nz / l);
        this.corner(c, ci, u2, v2, nx / l, ny / l, nz / l);
        this.corner(d, di, u3, v3, nx / l, ny / l, nz / l);
    }

    private void corner(float[] p, int i, float u, float v, float nx, float ny, float nz) {
        float[] o = this.out;
        int n = this.size;
        o[n] = p[i];
        o[n + 1] = p[i + 1];
        o[n + 2] = p[i + 2];
        o[n + 3] = u / SHEET;
        o[n + 4] = v / SHEET;
        o[n + 5] = nx;
        o[n + 6] = ny;
        o[n + 7] = nz;
        this.size = n + 8;
    }

    // ---- drawing
    /** The shortest turn that takes what stands upright to look this way. */
    static Matrix3f turn(Vec3d look) {
        double c = MathHelper.clamp(look.y, -1.0, 1.0), ax = look.z, az = -look.x, s = Math.sqrt(ax * ax + az * az);
        if (s < 1.0E-5) {
            return c > 0.0 ? new Matrix3f() : new Matrix3f().rotateX((float)Math.PI);
        }
        return new Matrix3f().rotation((float)Math.atan2(s, c), (float)(ax / s), 0.0F, (float)(az / s));
    }

    /** Draws a head on its stalk. {@code lift} is how much of the light is its own, from 0 to 1. */
    static void draw(float[] mesh, MatrixStack matrices, VertexConsumer buf, Vec3d look, Vec3d seat, int light, float lift, int overlay) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f k = matrices.peek().getNormalMatrix(), turn = turn(look);
        float px = 1.0F / 16.0F, sx = (float)seat.x, sy = (float)seat.y, sz = (float)seat.z;
        org.joml.Vector3f p = new org.joml.Vector3f(), n = new org.joml.Vector3f();
        for (int i = 0; i < mesh.length; i += 8) {
            turn.transform(mesh[i], mesh[i + 1], mesh[i + 2], p);
            turn.transform(mesh[i + 5], mesh[i + 6], mesh[i + 7], n);
            // both sides of a petal are lit; and the more of its own light it has, the less it matters which way it looks
            if (n.y < 0.0F) {
                n.negate();
            }
            n.set(n.x * (1.0F - lift), n.y * (1.0F - lift) + lift, n.z * (1.0F - lift)).normalize();
            buf.vertex(m, (p.x + sx) * px, (p.y + sy) * px, (p.z + sz) * px).color(255, 255, 255, 255).texture(mesh[i + 3], mesh[i + 4]).overlay(overlay).light(light).normal(k, n.x, n.y, n.z).next();
        }
    }

    /** The bent end of the stalk: from the top of what stands still to the foot of the head. */
    static void stalk(MatrixStack matrices, VertexConsumer buf, Vec3d look, Vec3d seat, int light, int overlay) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f k = matrices.peek().getNormalMatrix();
        Vec3d a = new Vec3d(0.0, FlowerMotion.STALK, 0.0), b = a.add(0.0, 4.0, 0.0), c = seat.subtract(look.multiply(3.6));
        int pieces = 6;
        org.joml.Vector3f[] was = null;
        for (int j = 0; j <= pieces; j++) {
            double s = j / (double)pieces;
            Vec3d p = bend(a, b, c, seat, s), way = bend(a, b, c, seat, Math.min(1.0, s + 0.02)).subtract(bend(a, b, c, seat, Math.max(0.0, s - 0.02))).normalize();
            Matrix3f turn = turn(way);
            org.joml.Vector3f[] now = new org.joml.Vector3f[4];
            for (int i = 0; i < 4; i++) {
                now[i] = turn.transform(i == 1 || i == 2 ? 1.0F : -1.0F, 0.0F, i > 1 ? 1.0F : -1.0F, new org.joml.Vector3f()).add((float)p.x, (float)p.y, (float)p.z);
            }
            if (was != null) {
                float v0 = (28.0F - j * 1.33F + 1.33F) / SHEET, v1 = (28.0F - j * 1.33F) / SHEET;
                for (int i = 0; i < 4; i++) {
                    int e = (i + 1) % 4;
                    float u0 = i * 2 / SHEET, u1 = (i * 2 + 2) / SHEET;
                    org.joml.Vector3f n = turn.transform(i == 1 ? 1.0F : i == 3 ? -1.0F : 0.0F, 0.0F, i == 0 ? -1.0F : i == 2 ? 1.0F : 0.0F, new org.joml.Vector3f());
                    put(buf, m, k, was[i], u0, v0, light, overlay, n);
                    put(buf, m, k, was[e], u1, v0, light, overlay, n);
                    put(buf, m, k, now[e], u1, v1, light, overlay, n);
                    put(buf, m, k, now[i], u0, v1, light, overlay, n);
                }
            }
            was = now;
        }
    }

    private static Vec3d bend(Vec3d a, Vec3d b, Vec3d c, Vec3d d, double s) {
        double q = 1.0 - s;
        return a.multiply(q * q * q).add(b.multiply(3.0 * q * q * s)).add(c.multiply(3.0 * q * s * s)).add(d.multiply(s * s * s));
    }

    private static void put(VertexConsumer buf, Matrix4f m, Matrix3f k, org.joml.Vector3f p, float u, float v, int light, int overlay, org.joml.Vector3f n) {
        buf.vertex(m, p.x / 16.0F, p.y / 16.0F, p.z / 16.0F).color(255, 255, 255, 255).texture(u, v).overlay(overlay).light(light).normal(k, n.x, n.y, n.z).next();
    }

    static int overlay() {
        return OverlayTexture.DEFAULT_UV;
    }
}
