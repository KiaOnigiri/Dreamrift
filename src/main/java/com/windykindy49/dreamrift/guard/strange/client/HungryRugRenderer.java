package com.windykindy49.dreamrift.guard.strange.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.guard.strange.HungryRugBlock;
import com.windykindy49.dreamrift.guard.strange.HungryRugEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/**
 * The rug when it is not just a rug: rolled up about somebody, as wide and as high as they are, or with a lump in its middle. It is as large as it has to be, but its texels are not: where there is more of it
 * there are more of them, and never larger ones.
 */
public class HungryRugRenderer implements BlockEntityRenderer<HungryRugEntity> {
    private static final Identifier SKIN = Dreamrift.id("textures/entity/hungry_rug.png");
    private static final float P = 1.0F / 16.0F, W = 1.0F / 64.0F, H = 1.0F / 32.0F;
    /** Pieces of the sheet: the side of the roll with its drawing, the same without one, its back, and the rug as it lies there. */
    private static final int SIDE = 0, PLAIN = 16, BACK = 32, TOP = 48;

    public HungryRugRenderer(BlockEntityRendererFactory.Context c) {
    }

    @Override
    public boolean rendersOutsideBoundingBox(HungryRugEntity rug) {
        return true;
    }

    @Override
    public void render(HungryRugEntity rug, float delta, MatrixStack m, VertexConsumerProvider to, int light, int overlay) {
        int high = rug.high(), lump = rug.lump();
        if (high <= 0 && lump <= 0) {
            return;
        }
        m.push();
        m.translate(0.5F, 0.0F, 0.5F);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-rug.getCachedState().get(HungryRugBlock.FACING).asRotation()));
        VertexConsumer buf = to.getBuffer(RenderLayer.getEntityCutout(SKIN));
        if (high > 0) {
            roll(new Sheet(buf, m, light), rug.wide() / 2 + rug.twitches(), high);
        } else {
            lump(new Sheet(buf, m, light), lump, rug.creeps());
        }
        m.pop();
    }

    /** Four walls, one texel thick: outside the rug, inside its back. */
    private static void roll(Sheet s, int half, int high) {
        for (int k = 0; k < 4; k++) {
            s.m.push();
            s.m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90.0F * k));
            // (before whoever looks at this side, x runs to the right and z towards them)
            int border = high >= 8 ? 2 : 1, room = high - 2 * border, band = room >= 8 ? 8 : 0, above = (room - band) / 2;
            int inner = Math.min(half, 8);
            for (int[] part : new int[][]{{-half, -inner, PLAIN}, {-inner, inner, SIDE}, {inner, half, PLAIN}}) {
                int x0 = part[0], x1 = part[1], u = part[2];
                if (x1 <= x0) {
                    continue;
                }
                int from = u == SIDE ? 8 - inner : 0, y = high;
                s.wall(x0, y - border, x1, y, half, u + from, 0, u);
                y -= border;
                s.wall(x0, y - above, x1, y, half, PLAIN + from, 2, PLAIN);
                y -= above;
                s.wall(x0, y - band, x1, y, half, u + from, 4, u);
                y -= band;
                s.wall(x0, border, x1, y, half, PLAIN + from, 4, PLAIN);
                s.wall(x0, 0, x1, border, half, u + from, 16 - border, u);
            }
            s.back(-half + 1, 0, half - 1, high, half - 1);
            s.rim(-half, half, high, half);
            if (k == 0) {
                s.fringe(half, high);
            }
            s.m.pop();
        }
    }

    /** Something round under the rug: the rug lies over it texel by texel, so that what is drawn on it is lifted, and that is all. */
    private static void lump(Sheet s, int high, int creeps) {
        int was = 0;
        for (int y = 0; y < high; y++) {
            float up = (y + 0.35F) / (high + 0.35F);
            int half = Math.max(2, Math.round((high > 2 ? 6.2F : 5.0F) * MathHelper.sqrt(1.0F - up * up)));
            if (y + 1 < high && y > 0 && half == was) {
                // (a wall of two texels and more would be a box again)
                half--;
            }
            step(s, half, y, y + 1, creeps);
            was = half;
        }
    }

    private static void step(Sheet s, int half, int from, int to, int creeps) {
        s.top(-half, -half + creeps, half, half + creeps, 1 + to);
        for (int k = 0; k < 4; k++) {
            s.m.push();
            if (k % 2 == 0) {
                s.m.translate(0.0F, 0.0F, creeps * P);
            }
            float aside = k == 1 ? -creeps * P : k == 3 ? creeps * P : 0.0F;
            s.m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90.0F * k));
            s.m.translate(aside, 0.0F, 0.0F);
            s.wall(-half, 1 + from, half, 1 + to, half, PLAIN, 6, PLAIN);
            s.m.pop();
        }
    }

    /** The sheet of the rug, cut to pieces; every piece is as large in the world as it is on the sheet. */
    private record Sheet(VertexConsumer buf, MatrixStack m, int light) {
        /** A piece of a side, seen from without; where it is wider or higher than what is painted for it, that begins again. */
        void wall(int x0, int y0, int x1, int y1, int z, int u, int v, int page) {
            for (int y = y1, b = v; y > y0; ) {
                int n = Math.min(y - y0, 16 - b);
                for (int x = x0, a = u; x < x1; ) {
                    int w = Math.min(x1 - x, page + 16 - a);
                    this.quad(x, y - n, x + w, y, z, a, b, w, n);
                    x += w;
                    a = page;
                }
                y -= n;
                b = page == PLAIN || page == BACK ? 0 : v;
            }
        }

        private void quad(int x0, int y0, int x1, int y1, int z, int u, int v, int w, int h) {
            this.at(x0 * P, y0 * P, z * P, u * W, (v + h) * H, 0.0F, 0.0F, 1.0F);
            this.at(x1 * P, y0 * P, z * P, (u + w) * W, (v + h) * H, 0.0F, 0.0F, 1.0F);
            this.at(x1 * P, y1 * P, z * P, (u + w) * W, v * H, 0.0F, 0.0F, 1.0F);
            this.at(x0 * P, y1 * P, z * P, u * W, v * H, 0.0F, 0.0F, 1.0F);
        }

        /** The same from within. */
        void back(int x0, int y0, int x1, int y1, int z) {
            for (int y = y1; y > y0; y -= 16) {
                int n = Math.min(16, y - y0);
                for (int x = x0; x < x1; x += 16) {
                    int w = Math.min(16, x1 - x);
                    this.at((x + w) * P, (y - n) * P, z * P, (BACK + w) * W, n * H, 0.0F, 0.0F, -1.0F);
                    this.at(x * P, (y - n) * P, z * P, BACK * W, n * H, 0.0F, 0.0F, -1.0F);
                    this.at(x * P, y * P, z * P, BACK * W, 0.0F, 0.0F, 0.0F, -1.0F);
                    this.at((x + w) * P, y * P, z * P, (BACK + w) * W, 0.0F, 0.0F, 0.0F, -1.0F);
                }
            }
        }

        /** Its upper edge on this side, one texel deep. */
        void rim(int x0, int x1, int y, int z) {
            for (int x = x0; x < x1; x += 16) {
                int w = Math.min(16, x1 - x);
                this.level(x, z - 1, x + w, z, y, 0, 16, w, 1);
            }
        }

        /** Where the rug ends the fringe hangs over the corner. */
        void fringe(int half, int high) {
            for (int y = high; y > 0; y -= 16) {
                int n = Math.min(16, y);
                for (int side = 0; side < 2; side++) {
                    // (seen from before and from behind)
                    int a = side == 0 ? half : half + 1, b = side == 0 ? half + 1 : half;
                    float nz = side == 0 ? 1.0F : -1.0F;
                    this.at(a * P, (y - n) * P, half * P, (side == 0 ? 16 : 17) * W, (16 + n) * H, 0.0F, 0.0F, nz);
                    this.at(b * P, (y - n) * P, half * P, (side == 0 ? 17 : 16) * W, (16 + n) * H, 0.0F, 0.0F, nz);
                    this.at(b * P, y * P, half * P, (side == 0 ? 17 : 16) * W, 16 * H, 0.0F, 0.0F, nz);
                    this.at(a * P, y * P, half * P, (side == 0 ? 16 : 17) * W, 16 * H, 0.0F, 0.0F, nz);
                }
            }
        }

        /** A piece of the rug itself, at such a height, with what is drawn on it there. */
        void top(int x0, int z0, int x1, int z1, int y) {
            this.level(x0, z0, x1, z1, y, TOP + 8 + x0, 8 + z0, x1 - x0, z1 - z0);
        }

        private void level(int x0, int z0, int x1, int z1, int y, int u, int v, int w, int h) {
            this.at(x0 * P, y * P, z1 * P, u * W, (v + h) * H, 0.0F, 1.0F, 0.0F);
            this.at(x1 * P, y * P, z1 * P, (u + w) * W, (v + h) * H, 0.0F, 1.0F, 0.0F);
            this.at(x1 * P, y * P, z0 * P, (u + w) * W, v * H, 0.0F, 1.0F, 0.0F);
            this.at(x0 * P, y * P, z0 * P, u * W, v * H, 0.0F, 1.0F, 0.0F);
        }

        private void at(float x, float y, float z, float u, float v, float nx, float ny, float nz) {
            MatrixStack.Entry p = this.m.peek();
            this.buf.vertex(p.getPositionMatrix(), x, y, z).color(1.0F, 1.0F, 1.0F, 1.0F).texture(u, v).overlay(OverlayTexture.DEFAULT_UV).light(this.light).normal(p.getNormalMatrix(), nx, ny, nz).next();
        }
    }
}
