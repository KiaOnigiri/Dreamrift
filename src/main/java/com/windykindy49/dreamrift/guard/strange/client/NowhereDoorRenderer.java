package com.windykindy49.dreamrift.guard.strange.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.guard.strange.NowhereDoorBlock;
import com.windykindy49.dreamrift.guard.strange.NowhereDoorEntity;
import com.windykindy49.dreamrift.guard.watch.client.Alight;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

/** The door in its frame, the light that comes from under it, and, when it stands open, what is behind it: another door frame, and another behind that. */
public class NowhereDoorRenderer implements BlockEntityRenderer<NowhereDoorEntity> {
    private static final Identifier SKIN = Dreamrift.id("textures/entity/nowhere_door.png"), UNDER = Dreamrift.id("textures/entity/hotel_door_light.png");
    private static final float P = 1.0F / 16.0F;
    /** A corner of the sheet that is plain white. */
    private static final float WHITE_U = 126.0F / 128.0F, WHITE_V = 62.0F / 64.0F;
    private final NowhereDoorModel model;

    public NowhereDoorRenderer(BlockEntityRendererFactory.Context c) {
        this.model = new NowhereDoorModel(c.getLayerModelPart(NowhereDoorModel.LAYER));
    }

    @Override
    public boolean rendersOutsideBoundingBox(NowhereDoorEntity door) {
        return true;
    }

    @Override
    public int getRenderDistance() {
        return 96;
    }

    @Override
    public void render(NowhereDoorEntity door, float delta, MatrixStack m, VertexConsumerProvider to, int light, int overlay) {
        Direction f = door.getCachedState().get(NowhereDoorBlock.FACING);
        float open = door.open(delta), shines = door.light(delta), t = door.getWorld() == null ? 0.0F : door.getWorld().getTime() % 24000L + delta;
        shines *= 0.92F + 0.05F * MathHelper.sin(t * 0.11F) + 0.03F * MathHelper.sin(t * 0.47F);
        m.push();
        m.translate(0.5F, 0.0F, 0.5F);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-f.asRotation()));
        // (from here on z runs away from its front, and x from left to right for whoever stands before it)
        VertexConsumer skin = to.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN));
        if (open > 0.002F) {
            Vec3d eye = MinecraftClient.getInstance().gameRenderer.getCamera().getPos().subtract(door.getPos().getX() + 0.5, door.getPos().getY(), door.getPos().getZ() + 0.5).rotateY(f.asRotation() * MathHelper.RADIANS_PER_DEGREE);
            Vector3f up = m.peek().getNormalMatrix().transform(new Vector3f(0.0F, 1.0F, 0.0F));
            new Behind(new Alight(skin, up.x, up.y, up.z), m.peek(), eye).draw(0.55F + 0.45F * shines);
        }
        m.push();
        m.translate(0.0F, 1.5F, 0.0F);
        m.scale(-1.0F, -1.0F, 1.0F);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
        this.model.pose(open, door.shakes(delta));
        this.model.render(m, to.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN)), light, OverlayTexture.DEFAULT_UV);
        m.pop();
        if (shines > 0.02F) {
            for (int side : new int[]{1, -1}) {
                m.push();
                if (side < 0) {
                    m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
                }
                under(door, side > 0 ? f : f.getOpposite(), shines, door.stands(delta), open, m, to.getBuffer(RenderLayer.getEyes(UNDER)));
                m.pop();
            }
        }
        m.pop();
    }

    /** What comes out from under the leaf: a bright slit, darker where somebody seems to stand behind it, and what it throws on the floor. */
    private static void under(NowhereDoorEntity door, Direction out, float l, float stands, float open, MatrixStack m, VertexConsumer buf) {
        BlockPos before = door.getPos().offset(out);
        boolean falls = door.getWorld() != null && door.getWorld().getBlockState(before.down()).isSideSolidFullSquare(door.getWorld(), before.down(), Direction.UP)
            && door.getWorld().getBlockState(before).getCollisionShape(door.getWorld(), before).isEmpty();
        MatrixStack.Entry p = m.peek();
        float w = NowhereDoorModel.HALF, z = 0.105F, y0 = NowhereDoorModel.SILL, y1 = 2.0F * P;
        float[] cuts = {-w, -3.6F * P, -1.0F * P, 1.0F * P, 3.6F * P, w};
        for (int i = 0; i < 5; i++) {
            // (two feet)
            float c = l * (i % 2 == 1 ? 1.0F - 0.94F * stands : 1.0F - 0.25F * stands), u0 = 0.5F + cuts[i], u1 = 0.5F + cuts[i + 1];
            point(buf, p, cuts[i], y0, z, u0, P, c);
            point(buf, p, cuts[i + 1], y0, z, u1, P, c);
            point(buf, p, cuts[i + 1], y1, z, u1, 0.0F, c);
            point(buf, p, cuts[i], y1, z, u0, 0.0F, c);
        }
        if (falls) {
            float c = l * (1.0F - 0.35F * stands) * (0.8F + 0.5F * open), far = 1.05F + 0.7F * open;
            flat(buf, p, -w, 0.13F, 0.0F, P, c);
            flat(buf, p, -w - 0.30F, far, 0.0F, 0.5F, c);
            flat(buf, p, w + 0.30F, far, 1.0F, 0.5F, c);
            flat(buf, p, w, 0.13F, 1.0F, P, c);
        }
    }

    private static void point(VertexConsumer buf, MatrixStack.Entry p, float x, float y, float z, float u, float v, float l) {
        buf.vertex(p.getPositionMatrix(), x, y, z).color(l, l, l, 1.0F).texture(u, v).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(p.getNormalMatrix(), 0.0F, 0.0F, 1.0F).next();
    }

    private static void flat(VertexConsumer buf, MatrixStack.Entry p, float x, float z, float u, float v, float l) {
        buf.vertex(p.getPositionMatrix(), x, 0.012F, z).color(l, l, l, 1.0F).texture(u, v).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(p.getNormalMatrix(), 0.0F, 1.0F, 0.0F).next();
    }

    /**
     * What is behind it. There is no such place: all of it is drawn flat in the opening of the door, each thing where the look of whoever stands before it meets the opening on its way there. So it can be looked
     * into from the side, and nothing of it is to be seen past the frame. It is made of nothing but upright and level edges, so every piece of it is a rectangle, and none lies over another.
     */
    private static final class Behind {
        private static final int DEEP = 8;
        private static final float STEP = 1.35F;
        private final VertexConsumer buf;
        private final MatrixStack.Entry p;
        private final float ex, ey, ez;

        private Behind(VertexConsumer buf, MatrixStack.Entry p, Vec3d eye) {
            this.buf = buf;
            this.p = p;
            this.ex = (float)eye.x;
            this.ey = (float)eye.y;
            this.ez = (float)eye.z;
        }

        /** How much smaller it looks from here what is so far behind the door. */
        private float near(float deep) {
            float away = Math.max(0.05F, Math.abs(this.ez));
            return away / (away + deep);
        }

        private float x(float x, float deep) {
            return this.ex + (x - this.ex) * this.near(deep);
        }

        private float y(float y, float deep) {
            return this.ey + (y - this.ey) * this.near(deep);
        }

        private void draw(float shines) {
            float w = NowhereDoorModel.HALF, x0 = -w, x1 = w, y0 = NowhereDoorModel.SILL, y1 = NowhereDoorModel.HIGH;
            for (int k = 1; k <= DEEP; k++) {
                float d = k * STEP, was = d - STEP;
                // what of the light at the far end gets as far as this
                float far = shines * (float)Math.pow(0.74, DEEP - k), near = 0.30F * (float)Math.pow(0.55, k - 1);
                float ox0 = clamp(this.x(-0.5F, d), x0, x1), ox1 = clamp(this.x(0.5F, d), x0, x1), oy0 = clamp(this.y(0.0F, d), y0, y1), oy1 = clamp(this.y(2.0F, d), y0, y1);
                // the walls and the ceiling on the way to the next frame, and the floor with a runner on it
                this.rect(x0, y0, ox0, y1, 9, 6, 20, 0.5F * near + 0.10F * far);
                this.rect(ox1, y0, x1, y1, 9, 6, 20, 0.5F * near + 0.10F * far);
                this.rect(ox0, oy1, ox1, y1, 9, 6, 20, 0.4F * near + 0.06F * far);
                this.floor(ox0, ox1, y0, oy0, was, d, near, far);
                // the frame
                float ix0 = clamp(this.x(-w, d), ox0, ox1), ix1 = clamp(this.x(w, d), ox0, ox1), iy0 = clamp(this.y(NowhereDoorModel.SILL, d), oy0, oy1), iy1 = clamp(this.y(NowhereDoorModel.HIGH, d), oy0, oy1);
                float lit = 0.75F * near + 0.55F * far;
                this.rect(ox0, oy0, ix0, oy1, 122, 92, 104, lit);
                this.rect(ix1, oy0, ox1, oy1, 122, 92, 104, lit);
                this.rect(ix0, iy1, ix1, oy1, 104, 78, 92, lit);
                this.rect(ix0, oy0, ix1, iy0, 214, 150, 70, lit);
                x0 = ix0;
                x1 = ix1;
                y0 = iy0;
                y1 = iy1;
                if (x1 - x0 < 1.0E-4F || y1 - y0 < 1.0E-4F) {
                    return;
                }
            }
            // and the last of them is shut, and there is light under it
            float d = DEEP * STEP, slit = clamp(this.y(0.16F, d), y0, y1), glow = clamp(this.y(0.62F, d), y0, y1);
            this.rect(x0, y0, x1, slit, 255, 214, 128, shines);
            this.rect(x0, slit, x1, glow, 96, 58, 44, 0.75F * shines);
            this.rect(x0, glow, x1, y1, 34, 22, 48, 0.5F * shines);
        }

        private void floor(float x0, float x1, float y0, float y1, float from, float till, float near, float far) {
            int n = 5;
            float low = y0;
            for (int i = 0; i < n && low < y1; i++) {
                float a = from + (till - from) * i / n, b = from + (till - from) * (i + 1) / n;
                float top = i == n - 1 ? y1 : clamp(this.y(0.0F, b), low, y1);
                float rx0 = clamp(this.x(-0.27F, (a + b) * 0.5F), x0, x1), rx1 = clamp(this.x(0.27F, (a + b) * 0.5F), x0, x1), l = near + 0.45F * far;
                this.rect(x0, low, rx0, top, 44, 30, 46, l);
                this.rect(rx0, low, rx1, top, i % 2 == 0 ? 92 : 74, i % 2 == 0 ? 46 : 36, i % 2 == 0 ? 112 : 94, l);
                this.rect(rx1, low, x1, top, 44, 30, 46, l);
                low = top;
            }
        }

        private static float clamp(float v, float lo, float hi) {
            return MathHelper.clamp(v, lo, hi);
        }

        private void rect(float x0, float y0, float x1, float y1, int r, int g, int b, float l) {
            if (x1 - x0 < 1.0E-5F || y1 - y0 < 1.0E-5F) {
                return;
            }
            float k = Math.min(1.0F, l) / 255.0F;
            this.at(x0, y0, r * k, g * k, b * k);
            this.at(x1, y0, r * k, g * k, b * k);
            this.at(x1, y1, r * k, g * k, b * k);
            this.at(x0, y1, r * k, g * k, b * k);
        }

        private void at(float x, float y, float r, float g, float b) {
            this.buf.vertex(this.p.getPositionMatrix(), x, y, 0.0F).color(r, g, b, 1.0F).texture(WHITE_U, WHITE_V).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE)
                .normal(0.0F, 1.0F, 0.0F).next();
        }
    }
}
