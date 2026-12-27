package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.deep.Bed;
import com.windykindy49.dreamrift.deep.DeepField;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Sleeper;
import com.windykindy49.dreamrift.deep.block.BottomBlocks;
import com.windykindy49.dreamrift.deep.entity.InsomniaEntity;
import com.windykindy49.dreamrift.deep.entity.LidEntity;
import com.windykindy49.dreamrift.deep.vigil.Frame;
import com.windykindy49.dreamrift.deep.vigil.Lids;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * A lid of the one who sleeps, column by column like the face about it, so that nobody sees where the one ends and the other begins. Under it the eye goes to and fro, as it does when one dreams; when the lid
 * is drawn up there is light behind it, and an eye as large as a pond.
 */
final class LidRenderer extends EntityRenderer<LidEntity> {
    private static final Identifier BALL = DeepClient.picture("entity/deep/sleeper_eye"), IRIS = DeepClient.picture("entity/deep/sleeper_iris");
    private static final int W = Lids.ACROSS, L = Lids.ALONG;
    /** By so much a column is wider than a block. Else the light behind it is seen between two of them, and its sides lie in one plane with those of the lashes that grow out of it. */
    private static final float OVER = 0.006F;
    /** For the left eye and the right: how high the lid stands over its own middle in every column, whether there is any, and of what it is. */
    private static final float[][][] HIGH = new float[2][][];
    private static final BlockState[][][] SKIN = new BlockState[2][][];

    LidRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    private static void reckon(int eye) {
        float[][] high = new float[2 * W + 3][2 * L + 3];
        BlockState[][] skin = new BlockState[2 * W + 3][2 * L + 3];
        int cu = (int)(eye == 0 ? Frame.U : -Frame.U), cv = (int)Frame.V;
        for (int i = -W - 1; i <= W + 1; i++) {
            for (int k = -L - 1; k <= L + 1; k++) {
                int u = cu + i, v = cv + k;
                high[i + W + 1][k + L + 1] = (float)(Sleeper.face(u, v, 0.0) - Frame.TOP);
                skin[i + W + 1][k + L + 1] = Sleeper.lid(u, v) ? Bed.skin(Sleeper.light(u, v, 0.0), Sleeper.rosy(u, v, 0.0), Sleeper.dusky(u, v), u, v) : null;
            }
        }
        HIGH[eye] = high;
        SKIN[eye] = skin;
    }

    /** How high the skin is at a spot between the columns. */
    private static float high(int eye, float du, float dv) {
        float x = MathHelper.clamp(du + W + 1, 0.0F, 2 * W + 1.99F), z = MathHelper.clamp(dv + L + 1, 0.0F, 2 * L + 1.99F);
        int i = (int)x, k = (int)z;
        float[][] h = HIGH[eye];
        return MathHelper.lerp(z - k, MathHelper.lerp(x - i, h[i][k], h[i + 1][k]), MathHelper.lerp(x - i, h[i][k + 1], h[i + 1][k + 1]));
    }

    @Override
    public Identifier getTexture(LidEntity lid) {
        return BALL;
    }

    @Override
    public boolean shouldRender(LidEntity lid, Frustum frustum, double x, double y, double z) {
        return lid.shouldRender(lid.squaredDistanceTo(x, y, z));
    }

    /** Whither the eye looks under the lid: from one spot to another by leaps, as in a dream; and when it is open, at whoever is there. */
    private static float[] gaze(LidEntity lid, float delta, float open, boolean wall) {
        double t = lid.getWorld().getTime() + delta + (lid.other() ? 0.0 : 0.0);
        long n = (long)Math.floor(t / 46.0);
        float s = MathHelper.clamp((float)(t - n * 46.0) / 7.0F, 0.0F, 1.0F);
        s = s * s * (3.0F - 2.0F * s);
        float[] a = spot(n - 1), b = spot(n);
        float u = MathHelper.lerp(s, a[0], b[0]) + 0.25F * MathHelper.sin((float)t * 0.31F), v = MathHelper.lerp(s, a[1], b[1]);
        if (open > 0.12F && MinecraftClient.getInstance().player != null) {
            Vec3d to = MinecraftClient.getInstance().player.getLerpedPos(delta).add(0.0, 1.5, 0.0).subtract(lid.getPos());
            double du = wall ? -to.y : to.x, dv = wall ? -to.z : to.z, dh = wall ? -to.x : to.y;
            float k = MathHelper.clamp((open - 0.12F) / 0.15F, 0.0F, 1.0F), far = (float)Math.max(12.0, Math.abs(dh) + 10.0);
            u = MathHelper.lerp(k, u, MathHelper.clamp((float)du / far * 7.0F, -8.0F, 8.0F));
            v = MathHelper.lerp(k, v, MathHelper.clamp((float)dv / far * 5.0F, -4.0F, 4.5F));
        }
        return new float[]{u, v};
    }

    private static float[] spot(long n) {
        return new float[]{(float)(DeepField.chance(77L, (int)n, 1) - 0.5) * 15.0F, (float)(DeepField.chance(77L, (int)n, 2) - 0.45) * 6.5F};
    }

    /** What the game takes off the light of a face for the way it looks: up, down, east or west, north or south. */
    private static float shade(float x, float y, float z) {
        return x * x * 0.6F + y * y * (y > 0.0F ? 1.0F : 0.5F) + z * z * 0.8F;
    }

    private static final class Pen {
        final VertexConsumer to;
        final Matrix4f m;
        final Matrix3f n;
        final boolean wall;
        Sprite of;
        int light;

        Pen(VertexConsumer to, MatrixStack.Entry at, boolean wall) {
            this.to = to;
            this.m = at.getPositionMatrix();
            this.n = at.getNormalMatrix();
            this.wall = wall;
        }

        /** Of a face that looks this way as the lid is told: how light it is as it stands in the world. */
        float lit(float x, float y, float z) {
            float l = MathHelper.sqrt(x * x + y * y + z * z);
            x /= l;
            y /= l;
            z /= l;
            return this.wall ? shade(-y, -x, -z) : shade(x, y, z);
        }

        void at(float x, float y, float z, float u, float v, float c) {
            this.to.vertex(this.m, x, y, z).color(c, c, c, 1.0F).texture(this.of.getFrameU(u * 16.0), this.of.getFrameV(v * 16.0)).light(this.light).normal(this.n, 0.0F, 1.0F, 0.0F).next();
        }
    }

    @Override
    public void render(LidEntity lid, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider to, int light) {
        int eye = lid.other() ? 1 : 0;
        if (HIGH[eye] == null) {
            reckon(eye);
        }
        boolean wall = lid.frame() == Frame.WALL;
        float open = MathHelper.lerp(delta, lid.prevOpen, lid.open), t = lid.age + delta;
        // it is never quite still while somebody pulls at it
        float o = open <= 0.01F ? 0.0F : open + 0.012F * MathHelper.sin(t * 0.9F) * open;
        float[] look = gaze(lid, delta, open, wall);
        matrices.push();
        if (wall) {
            matrices.multiplyPositionMatrix(new Matrix4f(0.0F, -1.0F, 0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F));
        }
        int[][] lights = this.lights(lid, wall, light);
        Pen pen = new Pen(to.getBuffer(RenderLayer.getSolid()), matrices.peek(), wall);
        this.skin(pen, eye, o, look, lights);
        this.lashes(pen, eye, o, t, lights);
        if (o > 0.004F) {
            this.ball(matrices, to, eye, o, look);
            // (right in it one would see nothing but light)
            float far = (float)this.dispatcher.camera.getPos().distanceTo(lid.getPos());
            this.beams(matrices, to.getBuffer(RenderLayer.getLightning()), eye, o, t, MathHelper.clamp((far - 6.0F) / 34.0F, 0.30F, 1.0F));
        }
        matrices.pop();
        super.render(lid, yaw, delta, matrices, to, light);
    }

    /** The light at a few spots over it: from those that of every column is taken. */
    private int[][] lights(LidEntity lid, boolean wall, int light) {
        int[][] l = new int[5][3];
        for (int i = 0; i < 5; i++) {
            for (int k = 0; k < 3; k++) {
                double du = (i - 2) * 8.0, dv = (k - 1) * 7.0;
                BlockPos p = BlockPos.ofFloored(wall ? lid.getPos().add(-2.0, -du, -dv) : lid.getPos().add(du, 1.6, dv));
                l[i][k] = lid.getWorld().isChunkLoaded(p.getX() >> 4, p.getZ() >> 4) ? WorldRenderer.getLightmapCoordinates(lid.getWorld(), p) : light;
            }
        }
        return l;
    }

    private static int light(int[][] l, float du, float dv) {
        int i = MathHelper.clamp(Math.round(du / 8.0F) + 2, 0, 4), k = MathHelper.clamp(Math.round(dv / 7.0F) + 1, 0, 2);
        return l[i][k];
    }

    /** How high the lid is there: the eye under it lifts it where it is, and where the lid is drawn together it lies in a fold. */
    private static float lies(int eye, float du, float dv, float open, float[] look, float edge) {
        float a = (du - look[0]) / 8.0F, b = (dv - look[1]) / 5.5F, h = high(eye, du, dv) + 1.15F * (float)Math.exp(-a * a - b * b) - 0.35F, rim = (edge - dv) / 1.5F, fold = (edge - dv - 3.4F) / 1.7F;
        return h + (rim > -0.5F ? 0.55F * (float)Math.exp(-rim * rim) : 0.0F) + 1.5F * open * (float)Math.exp(-fold * fold);
    }

    private void skin(Pen pen, int eye, float open, float[] look, int[][] lights) {
        for (int i = -W; i <= W; i++) {
            float edge = (float)Lids.edge(i, open) + 0.45F;
            for (int k = -L; k <= L; k++) {
                BlockState s = SKIN[eye][i + W + 1][k + L + 1];
                float z0 = k - 0.5F, z1 = Math.min(k + 0.5F, edge);
                if (s == null || z1 <= z0) {
                    continue;
                }
                pen.of = MinecraftClient.getInstance().getBlockRenderManager().getModel(s).getParticleSprite();
                pen.light = light(lights, i, k);
                boolean lipped = z1 < k + 0.5F;
                float h = lies(eye, i, k, open, look, edge), x0 = i - 0.5F - OVER, x1 = i + 0.5F + OVER, v1 = z1 - z0, c = pen.lit(0.0F, 1.0F, 0.0F);
                z0 -= OVER;
                z1 += lipped ? 0.0F : OVER;
                pen.at(x0, h, z0, 0.0F, 0.0F, c);
                pen.at(x0, h, z1, 0.0F, v1, c);
                pen.at(x1, h, z1, 1.0F, v1, c);
                pen.at(x1, h, z0, 1.0F, 0.0F, c);
                for (int side = 0; side < 4; side++) {
                    int di = side == 0 ? -1 : side == 1 ? 1 : 0, dk = side == 2 ? -1 : side == 3 ? 1 : 0;
                    boolean lip = side == 3 && lipped, there = !lip && SKIN[eye][i + di + W + 1][k + dk + L + 1] != null;
                    float by = side < 2 ? (float)Lids.edge(i + di, open) + 0.45F : edge, low = lip || side == 3 && k + 0.5F >= edge - 0.001F && open > 0.0F ? h - 1.5F : there && k + dk - 0.5F < by ? lies(eye, i + di, k + dk, open, look, by) : h - 1.5F;
                    if (low >= h - 0.004F) {
                        continue;
                    }
                    // (the less one column stands over the next, the more its side is as light as its top: else the lid is full of cracks, or of bright threads where he lies on his side)
                    float d = Math.min(1.0F, h - low), shade = MathHelper.lerp(MathHelper.clamp((h - low - 0.10F) / 0.90F, 0.0F, 1.0F), c, pen.lit(di, 0.0F, dk));
                    float ax = side == 0 ? x0 : side == 1 ? x1 : side == 2 ? x1 : x0, az = side == 0 ? z0 : side == 1 ? z1 : side == 2 ? z0 : z1, bx = side == 0 ? x0 : side == 1 ? x1 : side == 2 ? x0 : x1, bz = side == 0 ? z1 : side == 1 ? z0 : side == 2 ? z0 : z1;
                    pen.at(ax, h, az, 0.0F, 0.0F, shade);
                    pen.at(ax, low, az, 0.0F, d, shade);
                    pen.at(bx, low, bz, 1.0F, d, shade);
                    pen.at(bx, h, bz, 1.0F, 0.0F, shade);
                }
            }
        }
    }

    /** The lashes of the upper lid go with its edge: shut, they lie over the lower ones; as it opens they stand up. */
    private void lashes(Pen pen, int eye, float open, float t, int[][] lights) {
        for (int i = -6; i <= 6; i++) {
            float du = i * 2.7F + 1.2F, wide = (float)Lids.wide(du);
            if (wide < 2.5F) {
                continue;
            }
            pen.of = MinecraftClient.getInstance().getBlockRenderManager().getModel(DeepThings.HAIR.getDefaultState().with(BottomBlocks.Hair.TONE, 1 + (i & 1))).getParticleSprite();
            float z = (float)Lids.edge(du, open) + 0.35F, x = du, y = high(eye, du, z) + 0.15F, long_ = 8.6F - Math.abs(du) * 0.20F, a = 0.26F + 1.75F * open + 0.02F * MathHelper.sin(t * 0.05F + i), step = long_ / 5.0F;
            pen.light = light(lights, du, z);
            for (int k = 0; k < 5; k++) {
                float nx = x + du * 0.028F * step, ny = y + MathHelper.sin(a) * step, nz = z + MathHelper.cos(a) * step, r0 = 0.52F - 0.075F * k, r1 = r0 - 0.075F;
                bar(pen, x, y, z, r0, nx, ny, nz, r1, a);
                x = nx;
                y = ny;
                z = nz;
                a += 0.16F;
            }
        }
    }

    /** A piece of a lash: four sides, thinner towards its end; a is how steeply it stands. */
    private static void bar(Pen pen, float x0, float y0, float z0, float r0, float x1, float y1, float z1, float r1, float a) {
        float uy = MathHelper.cos(a), uz = -MathHelper.sin(a);
        float[][] c = {{-1.0F, 1.0F}, {1.0F, 1.0F}, {1.0F, -1.0F}, {-1.0F, -1.0F}};
        for (int s = 0; s < 4; s++) {
            float[] p = c[s], q = c[(s + 1) % 4];
            float nx = s == 1 ? 1.0F : s == 3 ? -1.0F : 0.0F, nu = s == 0 ? 1.0F : s == 2 ? -1.0F : 0.0F, l = pen.lit(nx, nu * uy + 0.0001F, nu * uz);
            pen.at(x0 + p[0] * r0, y0 + p[1] * r0 * uy, z0 + p[1] * r0 * uz, 0.0F, 0.0F, l);
            pen.at(x1 + p[0] * r1, y1 + p[1] * r1 * uy, z1 + p[1] * r1 * uz, 0.0F, 1.0F, l);
            pen.at(x1 + q[0] * r1, y1 + q[1] * r1 * uy, z1 + q[1] * r1 * uz, 0.5F, 1.0F, l);
            pen.at(x0 + q[0] * r0, y0 + q[1] * r0 * uy, z0 + q[1] * r0 * uz, 0.5F, 0.0F, l);
        }
    }

    private static void spot(VertexConsumer b, Matrix4f m, Matrix3f n, float x, float y, float z, float u, float v, float du, float dv) {
        // (the ball is lit as a ball: its sides look aside)
        b.vertex(m, x, y, z).color(1.0F, 1.0F, 1.0F, 1.0F).texture(u, v).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, du * 0.035F, 1.0F, dv * 0.06F).next();
    }

    /** What is under the lid: the white of the eye between the two edges, and on it the iris, which goes where it looks. */
    private void ball(MatrixStack matrices, VertexConsumerProvider to, int eye, float open, float[] look) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f n = matrices.peek().getNormalMatrix();
        VertexConsumer b = to.getBuffer(RenderLayer.getEntityCutoutNoCull(BALL));
        int cols = 26, rows = 8;
        float reach = (float)Sleeper.LID_U - 0.2F;
        for (int i = 0; i < cols; i++) {
            float a0 = MathHelper.lerp(i / (float)cols, -reach, reach), a1 = MathHelper.lerp((i + 1) / (float)cols, -reach, reach);
            for (int k = 0; k < rows; k++) {
                corner(b, m, n, eye, a0, k / (float)rows, open);
                corner(b, m, n, eye, a0, (k + 1) / (float)rows, open);
                corner(b, m, n, eye, a1, (k + 1) / (float)rows, open);
                corner(b, m, n, eye, a1, k / (float)rows, open);
            }
        }
        b = to.getBuffer(RenderLayer.getEntityCutoutNoCull(IRIS));
        int cells = 14;
        float r = 8.6F;
        for (int i = 0; i < cells; i++) {
            for (int k = 0; k < cells; k++) {
                float a0 = -r + 2.0F * r * i / cells, a1 = -r + 2.0F * r * (i + 1) / cells, b0 = -r + 2.0F * r * k / cells, b1 = -r + 2.0F * r * (k + 1) / cells;
                // (what the lid is over is not drawn; at the edge it is cut)
                float mid = look[0] + (a0 + a1) * 0.5F, top = (float)Lids.edge(mid, open) - 0.2F, foot = (float)Lids.wide(mid) + 0.2F;
                if (look[1] + b1 <= top || look[1] + b0 >= foot) {
                    continue;
                }
                iris(b, m, n, eye, look, a0, b0, r, open);
                iris(b, m, n, eye, look, a0, b1, r, open);
                iris(b, m, n, eye, look, a1, b1, r, open);
                iris(b, m, n, eye, look, a1, b0, r, open);
            }
        }
    }

    private static void corner(VertexConsumer b, Matrix4f m, Matrix3f n, int eye, float du, float s, float open) {
        float dv = MathHelper.lerp(s, (float)Lids.edge(du, open) - 0.3F, (float)Lids.wide(du) + 0.3F);
        spot(b, m, n, du, high(eye, du, dv) - 1.55F, dv, du / 40.0F + 0.5F, dv / 24.0F + 0.5F, du, dv);
    }

    private static void iris(VertexConsumer b, Matrix4f m, Matrix3f n, int eye, float[] look, float a, float c, float r, float open) {
        float du = look[0] + a, dv = MathHelper.clamp(look[1] + c, (float)Lids.edge(du, open) - 0.2F, Math.max((float)Lids.edge(du, open) - 0.2F, (float)Lids.wide(du) + 0.2F));
        spot(b, m, n, du, high(eye, du, dv) - 1.38F, dv, a / (2.0F * r) + 0.5F, (dv - look[1]) / (2.0F * r) + 0.5F, du, dv);
    }

    /** Light comes out from under it, in sheets, the farther the more it is open. */
    private void beams(MatrixStack matrices, VertexConsumer b, int eye, float open, float t, float near) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        int many = 15;
        for (int i = 0; i < many; i++) {
            float du = MathHelper.lerp(i / (many - 1.0F), -15.5F, 15.5F), top = (float)Lids.edge(du, open), foot = (float)Lids.wide(du), mid = (top + foot) * 0.5F, gap = foot - top;
            if (gap < 0.05F) {
                continue;
            }
            float flick = 0.78F + 0.22F * MathHelper.sin(t * 0.07F + i * 2.3F), long_ = (7.0F + 20.0F * open) * (0.8F + 0.2F * MathHelper.sin(t * 0.045F + i * 1.7F)), y = high(eye, du, mid) - 1.2F, strong = MathHelper.clamp(0.14F + 0.30F * open, 0.0F, 0.32F) * flick * near;
            float ex = du * (1.0F + 0.035F * long_), ez = mid * (1.0F + 0.03F * long_) + 0.10F * long_, w0 = 1.15F, w1 = 2.4F + 0.05F * long_;
            // two sheets crosswise, so that from no side they are nothing but a line
            quad(b, m, du - w0, y, mid, du + w0, y, mid, ex + w1, y + long_, ez, ex - w1, y + long_, ez, strong);
            quad(b, m, du, y, mid - gap * 0.4F, du, y, mid + gap * 0.4F, ex, y + long_, ez + gap * 0.5F + 0.8F, ex, y + long_, ez - gap * 0.5F - 0.8F, strong * 0.8F);
        }
    }

    /** A sheet of light from its foot (0, 1) up to where it goes out (2, 3): strongest along its middle, and at its two sides nothing. */
    private static void quad(VertexConsumer b, Matrix4f m, float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float a) {
        float fx = (x0 + x1) * 0.5F, fy = (y0 + y1) * 0.5F, fz = (z0 + z1) * 0.5F, tx = (x2 + x3) * 0.5F, ty = (y2 + y3) * 0.5F, tz = (z2 + z3) * 0.5F;
        half(b, m, x0, y0, z0, 0.0F, fx, fy, fz, a, tx, ty, tz, x3, y3, z3);
        half(b, m, fx, fy, fz, a, x1, y1, z1, 0.0F, x2, y2, z2, tx, ty, tz);
    }

    private static void half(VertexConsumer b, Matrix4f m, float x0, float y0, float z0, float a0, float x1, float y1, float z1, float a1, float x2, float y2, float z2, float x3, float y3, float z3) {
        // (this layer shows only one side of what is drawn in it)
        for (int back = 0; back < 2; back++) {
            if (back == 0) {
                b.vertex(m, x0, y0, z0).color(1.0F, 0.95F, 0.76F, a0).next();
                b.vertex(m, x1, y1, z1).color(1.0F, 0.95F, 0.76F, a1).next();
                b.vertex(m, x2, y2, z2).color(1.0F, 0.86F, 0.55F, 0.0F).next();
                b.vertex(m, x3, y3, z3).color(1.0F, 0.86F, 0.55F, 0.0F).next();
            } else {
                b.vertex(m, x3, y3, z3).color(1.0F, 0.86F, 0.55F, 0.0F).next();
                b.vertex(m, x2, y2, z2).color(1.0F, 0.86F, 0.55F, 0.0F).next();
                b.vertex(m, x1, y1, z1).color(1.0F, 0.95F, 0.76F, a1).next();
                b.vertex(m, x0, y0, z0).color(1.0F, 0.95F, 0.76F, a0).next();
            }
        }
    }

    /** How far the lid is open that is over the one who looks; for the white that comes before their eyes near the end. */
    static float blinds(float delta) {
        InsomniaEntity she = DeepHud.she();
        return she == null ? 0.0F : MathHelper.clamp((she.open() - 0.80F) / 0.20F, 0.0F, 1.0F);
    }
}
