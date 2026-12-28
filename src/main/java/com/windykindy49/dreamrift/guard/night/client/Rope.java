package com.windykindy49.dreamrift.guard.night.client;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** Thread, as it is seen when it is stretched: two strands that go round each other, sagging when it is slack and trembling when it has been jerked. A texel of it is a sixteenth of a block long, like everything else. */
final class Rope {
    /** How thick it is, in blocks. */
    static final double THICK = 0.055;
    private static final float SHEET = 64.0F;

    private Rope() {
    }

    /** From one spot to another, told from where the matrices stand. {@code sag} is how far it hangs through in the middle, {@code shakes} how far it swings to and fro, both in blocks. */
    static void draw(MatrixStack matrices, VertexConsumer buf, Vec3d a, Vec3d b, double sag, double shakes, float time, int kind, double thick, int lightA, int lightB) {
        Vec3d way = b.subtract(a);
        double far = way.length();
        if (far < 0.02) {
            return;
        }
        Vec3d along = way.multiply(1.0 / far), side = Math.abs(along.y) > 0.98 ? new Vec3d(1.0, 0.0, 0.0) : new Vec3d(-along.z, 0.0, along.x).normalize(), up = side.crossProduct(along).normalize();
        // as many pieces as it takes to bend; each begins where on the sheet the last one ended
        double step = shakes > 0.004 || sag > 0.01 ? 0.25 : 0.5;
        int n = MathHelper.clamp((int)Math.ceil(far / step), 1, 96);
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f k = matrices.peek().getNormalMatrix();
        Vec3d was = a;
        Vec3d one = side.add(up).multiply(thick * 0.5 * 0.7071), two = side.subtract(up).multiply(thick * 0.5 * 0.7071);
        for (int i = 1; i <= n; i++) {
            double t = i / (double)n;
            Vec3d now = a.add(way.multiply(t));
            if (i < n) {
                double hump = Math.sin(Math.PI * t), wave = shakes * hump;
                now = now.add(0.0, -hump * sag, 0.0)
                    .add(up.multiply(wave * Math.sin(time * 3.1 + t * far * 1.9))).add(side.multiply(wave * 0.6 * Math.cos(time * 2.7 - t * far * 1.6)));
            }
            float u0 = (float)(((i - 1) * far / n * 16.0) % 16.0), u1 = u0 + (float)(far / n * 16.0);
            if (u1 > 16.0F) {
                float back = Math.min(u0, u1 - 16.0F);
                u0 -= back;
                u1 = Math.min(16.0F, u1 - back);
            }
            float v = 16.0F + kind * 4.0F;
            int l0 = blend(lightA, lightB, (i - 1) / (float)n), l1 = blend(lightA, lightB, i / (float)n);
            strip(buf, m, k, was, now, one, u0, u1, v, l0, l1);
            strip(buf, m, k, was, now, two, u0, u1, v, l0, l1);
            was = now;
        }
    }

    /** How far from the middle of a loop its edge is on this side: {@code wide} is half of it across the way it is turned, {@code deep} half of it along that. */
    static double edge(double wide, double deep, double yaw, Vec3d side) {
        double across = side.x * Math.cos(yaw) + side.z * Math.sin(yaw), along = -side.x * Math.sin(yaw) + side.z * Math.cos(yaw), l = Math.hypot(across, along);
        return l < 1.0E-4 ? wide : l * wide * deep / Math.hypot(across * deep, along * wide);
    }

    /** A loop about somebody: round them at this height, so wide and so deep, turned as they are; {@code tilt} is how much higher it lies on one side than on the other. */
    static void loop(MatrixStack matrices, VertexConsumer buf, Vec3d mid, double wide, double deep, double yaw, double tilt, double turn, int kind, double thick, int light) {
        int n = wide > 0.6 || deep > 0.6 ? 20 : 14;
        double c = Math.cos(yaw), s = Math.sin(yaw);
        Vec3d was = null;
        for (int i = 0; i <= n; i++) {
            double a = turn + Math.PI * 2.0 * i / n, across = Math.cos(a) * wide, along = Math.sin(a) * deep;
            Vec3d now = mid.add(across * c - along * s, Math.sin(a - turn) * tilt, across * s + along * c);
            if (was != null) {
                draw(matrices, buf, was, now, 0.0, 0.0, 0.0F, kind, thick, light, light);
            }
            was = now;
        }
    }

    static int blend(int a, int b, float t) {
        int block = (int)MathHelper.lerp(t, a & 0xFFFF, b & 0xFFFF), sky = (int)MathHelper.lerp(t, a >> 16 & 0xFFFF, b >> 16 & 0xFFFF);
        return block & 0xFFF0 | (sky & 0xFFF0) << 16;
    }

    private static void strip(VertexConsumer buf, Matrix4f m, Matrix3f k, Vec3d a, Vec3d b, Vec3d half, float u0, float u1, float v, int l0, int l1) {
        put(buf, m, k, a.subtract(half), u0, v, l0);
        put(buf, m, k, a.add(half), u0, v + 2.0F, l0);
        put(buf, m, k, b.add(half), u1, v + 2.0F, l1);
        put(buf, m, k, b.subtract(half), u1, v, l1);
    }

    private static void put(VertexConsumer buf, Matrix4f m, Matrix3f k, Vec3d p, float u, float v, int light) {
        buf.vertex(m, (float)p.x, (float)p.y, (float)p.z).color(255, 255, 255, 255).texture(u / SHEET, v / SHEET).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(k, 0.0F, 1.0F, 0.0F).next();
    }
}
