package com.windykindy49.dreamrift.client.render;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.entity.SwingEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** A plank on two ropes. The ropes go up and grow fainter till there is nothing left of them, which is where they are fastened. */
public class SwingRenderer extends EntityRenderer<SwingEntity> {
    private static final Identifier TEXTURE = Dreamrift.id("textures/entity/wonder_swing.png");
    private static final float P = 1.0F / 16.0F;

    public SwingRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public Identifier getTexture(SwingEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(SwingEntity entity, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider buffers, int light) {
        Vec3d at = entity.seat(delta), was = entity.getLerpedPos(delta);
        matrices.push();
        matrices.translate(at.x - was.x, at.y - was.y, at.z - was.z);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-entity.turn()));
        // (it swings along +z, and leans back as it goes out)
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(-entity.lean(delta)));
        VertexConsumer buf = buffers.getBuffer(RenderLayer.getEntityTranslucentCull(TEXTURE));
        // the plank, twenty points wide, eight deep and two thick; two battens under it
        box(matrices, buf, -10, -2, -4, 10, 0, 4, 0, 0, light, 1.0F, 1.0F);
        box(matrices, buf, -9, -3, -3, -7, -2, 3, 0, 10, light, 1.0F, 1.0F);
        box(matrices, buf, 7, -3, -3, 9, -2, 3, 0, 10, light, 1.0F, 1.0F);
        for (int side = -1; side <= 1; side += 2) {
            float x = side * 8.0F;
            // the knot under the plank, the knot over it, and the rope
            box(matrices, buf, x - 1, -4.5F, -1, x + 1, -3, 1, 16, 10, light, 1.0F, 1.0F);
            box(matrices, buf, x - 1, 0, -1, x + 1, 1.5F, 1, 16, 10, light, 1.0F, 1.0F);
            int pieces = 14;
            for (int k = 0; k < pieces; k++) {
                float a0 = fades(k / (float)pieces), a1 = fades((k + 1) / (float)pieces);
                box(matrices, buf, x - 0.5F, k * 16, -0.5F, x + 0.5F, (k + 1) * 16, 0.5F, 56, 0, light, a0, a1);
            }
        }
        matrices.pop();
        super.render(entity, yaw, delta, matrices, buffers, light);
    }

    private static float fades(float up) {
        return up < 0.55F ? 1.0F : Math.max(0.0F, 1.0F - (up - 0.55F) / 0.45F);
    }

    /** A box in points of the picture, laid out on it as the game lays out its own: {@code u}, {@code v} is the corner of its unfolded sides. Its upper end may be fainter than its lower. */
    private static void box(MatrixStack m, VertexConsumer buf, float x0, float y0, float z0, float x1, float y1, float z1, float u, float v, int light, float low, float high) {
        float w = Math.max(1.0F, x1 - x0), h = Math.min(16.0F, Math.max(1.0F, y1 - y0)), d = Math.max(1.0F, z1 - z0);
        face(m, buf, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, u + d, v, u + d + w, v + d, 0, 1, 0, light, high, high);
        face(m, buf, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, u + d + w, v, u + d + w + w, v + d, 0, -1, 0, light, low, low);
        face(m, buf, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, u + d, v + d + h, u + d + w, v + d, 0, 0, 1, light, low, high);
        face(m, buf, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, u + d + w + d, v + d + h, u + d + w + d + w, v + d, 0, 0, -1, light, low, high);
        face(m, buf, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, u + d + w, v + d + h, u + d + w + d, v + d, 1, 0, 0, light, low, high);
        face(m, buf, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, u, v + d + h, u + d, v + d, -1, 0, 0, light, low, high);
    }

    private static void face(MatrixStack m, VertexConsumer buf, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz, float u0, float v0,
                             float u1, float v1, int nx, int ny, int nz, int light, float low, float high) {
        Matrix4f f = m.peek().getPositionMatrix();
        Matrix3f n = m.peek().getNormalMatrix();
        buf.vertex(f, ax * P, ay * P, az * P).color(1.0F, 1.0F, 1.0F, low).texture(u0 / 64.0F, v0 / 32.0F).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, nx, ny, nz).next();
        buf.vertex(f, bx * P, by * P, bz * P).color(1.0F, 1.0F, 1.0F, low).texture(u1 / 64.0F, v0 / 32.0F).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, nx, ny, nz).next();
        buf.vertex(f, cx * P, cy * P, cz * P).color(1.0F, 1.0F, 1.0F, high).texture(u1 / 64.0F, v1 / 32.0F).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, nx, ny, nz).next();
        buf.vertex(f, dx * P, dy * P, dz * P).color(1.0F, 1.0F, 1.0F, high).texture(u0 / 64.0F, v1 / 32.0F).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, nx, ny, nz).next();
    }
}
