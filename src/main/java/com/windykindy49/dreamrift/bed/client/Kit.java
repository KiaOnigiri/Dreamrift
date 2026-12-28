package com.windykindy49.dreamrift.bed.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Puts together things that are made of what the rooms are made of: boxes of wood, tin, plush, each with the grain its matter has everywhere else, as large. They are kept by what they are made of,
 * and drawn when all of them are told, so that nothing is asked for twice.
 */
final class Kit {
    private static final Map<String, RenderLayer> LAYERS = new HashMap<>();

    private record Box(Matrix4f p, Matrix3f n, float x0, float y0, float z0, float x1, float y1, float z1, int argb, int light) {
    }

    private record Face(Matrix4f p, Matrix3f n, float[] at, float[] uv, int argb, int light) {
    }

    private final Map<String, List<Box>> boxes = new LinkedHashMap<>();
    private final Map<String, List<Face>> faces = new LinkedHashMap<>();
    private final MatrixStack m;
    private Matrix4f p;
    private Matrix3f n;
    private int argb = 0xFFFFFFFF, light;
    private final int plain;

    Kit(MatrixStack m, int light) {
        this.m = m;
        this.light = light;
        this.plain = light;
        this.pose();
    }

    /** What is told from now on is told in the pose that stands now. */
    Kit pose() {
        this.p = new Matrix4f(this.m.peek().getPositionMatrix());
        this.n = new Matrix3f(this.m.peek().getNormalMatrix());
        return this;
    }

    Kit push() {
        this.m.push();
        return this;
    }

    Kit pop() {
        this.m.pop();
        return this.pose();
    }

    Kit move(double x, double y, double z) {
        this.m.translate(x, y, z);
        return this.pose();
    }

    /** Turned about an axis (x, y or z), in degrees. */
    Kit turn(char axis, float by) {
        this.m.multiply((axis == 'x' ? net.minecraft.util.math.RotationAxis.POSITIVE_X : axis == 'y' ? net.minecraft.util.math.RotationAxis.POSITIVE_Y : net.minecraft.util.math.RotationAxis.POSITIVE_Z).rotationDegrees(by));
        return this.pose();
    }

    Kit size(float k) {
        this.m.scale(k, k, k);
        return this.pose();
    }

    Kit size(float x, float y, float z) {
        this.m.scale(x, y, z);
        return this.pose();
    }

    Kit tint(int argb) {
        this.argb = argb;
        return this;
    }

    /** What is told from now on shines of itself; or no more. */
    Kit bright() {
        this.light = Look.BRIGHT;
        return this;
    }

    Kit plain() {
        this.light = this.plain;
        return this;
    }

    /** A box of some matter: its name is that of its picture among the blocks, without the first word. */
    Kit box(String of, double x0, double y0, double z0, double x1, double y1, double z1) {
        this.boxes.computeIfAbsent(of, k -> new ArrayList<>()).add(new Box(this.p, this.n, (float)x0, (float)y0, (float)z0, (float)x1, (float)y1, (float)z1, this.argb, this.light));
        return this;
    }

    /** The same by its middle and its half sizes. */
    Kit mid(String of, double x, double y, double z, double a, double b, double c) {
        return this.box(of, x - a, y - b, z - c, x + a, y + b, z + c);
    }

    /** Something roundish: three boxes through one another. */
    Kit ball(String of, double x, double y, double z, double r) {
        return this.egg(of, x, y, z, r, r, r);
    }

    Kit egg(String of, double x, double y, double z, double a, double b, double c) {
        return this.mid(of, x, y, z, a, b * 0.62, c * 0.62).mid(of, x, y, z, a * 0.62, b, c * 0.62).mid(of, x, y, z, a * 0.62, b * 0.62, c).mid(of, x, y, z, a * 0.84, b * 0.84, c * 0.84);
    }

    /** Something round that stands: an eight-sided drum of two boxes. */
    Kit drum(String of, double x, double y0, double z, double y1, double r) {
        return this.box(of, x - r, y0, z - r * 0.5, x + r, y1, z + r * 0.5).box(of, x - r * 0.5, y0 + 0.002, z - r, x + r * 0.5, y1 - 0.002, z + r).box(of, x - r * 0.8, y0 + 0.001, z - r * 0.8, x + r * 0.8, y1 - 0.001, z + r * 0.8);
    }

    /** A flat piece of a picture of the chapter's own: four corners (x y z each), and which part of the picture (u0 v0 u1 v1, of one). It is seen from both sides. */
    Kit face(String picture, float[] at, float u0, float v0, float u1, float v1) {
        this.faces.computeIfAbsent(picture, k -> new ArrayList<>()).add(new Face(this.p, this.n, at, new float[]{u0, v0, u1, v1}, this.argb, this.light));
        return this;
    }

    /** One that stands upright and looks to the south: from its lower left corner, as wide and high as told. */
    Kit front(String picture, double x, double y, double z, double w, double h, float u0, float v0, float u1, float v1) {
        float a = (float)x, b = (float)y, c = (float)z, d = (float)(x + w), e = (float)(y + h);
        return this.face(picture, new float[]{a, e, c, a, b, c, d, b, c, d, e, c}, u0, v0, u1, v1);
    }

    private static RenderLayer matter(String of) {
        return LAYERS.computeIfAbsent(of, k -> k.startsWith("pane") ? RenderLayer.getEntityTranslucent(new Identifier("dreamrift", "textures/block/bed_pane.png"))
            : RenderLayer.getEntitySolid(new Identifier("dreamrift", "textures/block/bed_" + k + ".png")));
    }

    private static RenderLayer picture(String of) {
        return LAYERS.computeIfAbsent("*" + of, k -> of.startsWith("~") ? RenderLayer.getEyes(new Identifier("dreamrift", "textures/entity/underbed/" + of.substring(1) + ".png"))
            : of.startsWith("=") ? RenderLayer.getEntityTranslucent(new Identifier("dreamrift", "textures/entity/underbed/" + of.substring(1) + ".png")) : RenderLayer.getEntityCutoutNoCull(new Identifier("dreamrift", "textures/entity/underbed/" + of + ".png")));
    }

    void draw(VertexConsumerProvider to) {
        for (Map.Entry<String, List<Box>> e : this.boxes.entrySet()) {
            VertexConsumer c = to.getBuffer(matter(e.getKey()));
            for (Box b : e.getValue()) {
                Look.box(c, b.p, b.n, b.x0, b.y0, b.z0, b.x1, b.y1, b.z1, 0.0F, b.argb, b.light);
            }
        }
        for (Map.Entry<String, List<Face>> e : this.faces.entrySet()) {
            VertexConsumer c = to.getBuffer(picture(e.getKey()));
            for (Face f : e.getValue()) {
                float[] a = f.at;
                float ux = a[3] - a[0], uy = a[4] - a[1], uz = a[5] - a[2], vx = a[9] - a[0], vy = a[10] - a[1], vz = a[11] - a[2];
                float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx, l = Math.max(1.0E-6F, (float)Math.sqrt(nx * nx + ny * ny + nz * nz));
                float[][] uv = {{f.uv[0], f.uv[1]}, {f.uv[0], f.uv[3]}, {f.uv[2], f.uv[3]}, {f.uv[2], f.uv[1]}};
                for (int i = 0; i < 4; i++) {
                    Look.corner(c, f.p, f.n, a[i * 3], a[i * 3 + 1], a[i * 3 + 2], uv[i][0], uv[i][1], f.argb, f.light, OverlayTexture.DEFAULT_UV, nx / l, ny / l, nz / l);
                }
            }
        }
    }
}
