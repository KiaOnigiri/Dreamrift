package com.windykindy49.dreamrift.bed.client;

import com.windykindy49.dreamrift.bed.draw.FriendEntity;
import com.windykindy49.dreamrift.bed.draw.Leaf;
import com.windykindy49.dreamrift.bed.draw.PictureEntity;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** What players have drawn, as pictures the game can put on things: on a wall, in a hand, on the friend who was cut out along the outline. */
final class Papers {
    /** A leaf made ready: whole, cut out, and for the cut one where its edge runs. */
    static final class Sheet {
        final Identifier page, figure;
        /** The dots at the edge of the figure and which side of each is open: x, y, side (0 left, 1 right, 2 above, 3 below). */
        final int[][] rim;
        /** How far down the figure reaches, how far up, and where its middle is, in dots. */
        final int low, high;
        final float middle;

        private Sheet(Identifier page, Identifier figure, int[][] rim, int low, int high, float middle) {
            this.page = page;
            this.figure = figure;
            this.rim = rim;
            this.low = low;
            this.high = high;
            this.middle = middle;
        }
    }

    private static final int KEPT = 96;
    private static int made;
    private static final Map<ByteBuffer, Sheet> SHEETS = new LinkedHashMap<>(16, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<ByteBuffer, Sheet> eldest) {
            if (this.size() <= KEPT) {
                return false;
            }
            MinecraftClient.getInstance().getTextureManager().destroyTexture(eldest.getValue().page);
            MinecraftClient.getInstance().getTextureManager().destroyTexture(eldest.getValue().figure);
            return true;
        }
    };

    private Papers() {
    }

    static Sheet of(ItemStack stack) {
        return of(Leaf.of(stack));
    }

    static Sheet of(byte[] leaf) {
        ByteBuffer key = ByteBuffer.wrap(leaf);
        Sheet had = SHEETS.get(key);
        if (had != null) {
            return had;
        }
        boolean[] in = Leaf.cut(leaf);
        int n = Leaf.SIDE;
        NativeImage page = new NativeImage(n, n, false), figure = new NativeImage(n, n, false);
        List<int[]> rim = new ArrayList<>();
        int low = 0, high = n - 1, left = n, right = 0;
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                int c = Leaf.colour(leaf, x, y), abgr = 0xFF000000 | (c & 255) << 16 | c & 0xFF00 | c >> 16 & 255;
                boolean on = in[y * n + x];
                page.setColor(x, y, abgr);
                figure.setColor(x, y, on ? abgr : 0);
                if (!on) {
                    continue;
                }
                low = Math.max(low, y);
                high = Math.min(high, y);
                left = Math.min(left, x);
                right = Math.max(right, x);
                for (int k = 0; k < 4; k++) {
                    int nx = x + (k == 0 ? -1 : k == 1 ? 1 : 0), ny = y + (k == 2 ? -1 : k == 3 ? 1 : 0);
                    if (nx < 0 || ny < 0 || nx >= n || ny >= n || !in[ny * n + nx]) {
                        rim.add(new int[]{x, y, k});
                    }
                }
            }
        }
        made++;
        var textures = MinecraftClient.getInstance().getTextureManager();
        Sheet s = new Sheet(textures.registerDynamicTexture("bed_leaf_" + made, new NativeImageBackedTexture(page)), textures.registerDynamicTexture("bed_figure_" + made, new NativeImageBackedTexture(figure)),
            rim.toArray(new int[0][]), low, high, left > right ? n / 2.0F : (left + right + 1) / 2.0F);
        SHEETS.put(ByteBuffer.wrap(leaf.clone()), s);
        return s;
    }

    /** A leaf lying flat in the picture's own plane, from nought to one, seen from both sides; its back is blank. */
    static void leaf(MatrixStack m, VertexConsumerProvider to, Sheet s, int light, int overlay) {
        MatrixStack.Entry p = m.peek();
        VertexConsumer c = to.getBuffer(RenderLayer.getEntityCutout(s.page));
        float[][] k = {{0, 0, 0, 1}, {1, 0, 1, 1}, {1, 1, 1, 0}, {0, 1, 0, 0}};
        for (float[] v : k) {
            Look.corner(c, p.getPositionMatrix(), p.getNormalMatrix(), v[0], v[1], 0.0F, v[2], v[3], 0xFFFFFFFF, light, overlay, 0, 0, 1);
        }
        VertexConsumer back = to.getBuffer(RenderLayer.getEntityCutout(new Identifier("dreamrift", "textures/block/bed_sheet_white.png")));
        for (int i = 3; i >= 0; i--) {
            Look.corner(back, p.getPositionMatrix(), p.getNormalMatrix(), k[i][0], k[i][1], -0.002F, k[i][2], k[i][3], 0xFFFFFFFF, light, overlay, 0, 0, -1);
        }
    }

    // ------------------------------------------------------------------ on a wall
    static final class Picture extends EntityRenderer<PictureEntity> {
        private static final Identifier TAPE = new Identifier("dreamrift", "textures/misc/bed_tape_strip.png");

        Picture(EntityRendererFactory.Context ctx) {
            super(ctx);
        }

        @Override
        public void render(PictureEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider to, int light) {
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-e.side().asRotation()));
            m.push();
            m.translate(-1.0F, -1.0F, 0.0F);
            m.scale(2.0F, 2.0F, 1.0F);
            leaf(m, to, of(e.stack()), light, OverlayTexture.DEFAULT_UV);
            m.pop();
            // a strip of tape over each corner, none of them quite as the others
            VertexConsumer c = to.getBuffer(RenderLayer.getEntityTranslucent(TAPE));
            for (int i = 0; i < 4; i++) {
                m.push();
                m.translate((i & 1) == 0 ? -0.93F : 0.93F, (i & 2) == 0 ? 0.93F : -0.93F, 0.008F);
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(((i & 1) == (i >> 1 & 1) ? 45.0F : -45.0F) + (i * 37 + e.getId() * 13) % 14 - 7));
                MatrixStack.Entry p = m.peek();
                float[][] k = {{-0.25F, -0.09375F, 0, 1}, {0.25F, -0.09375F, 1, 1}, {0.25F, 0.09375F, 1, 0}, {-0.25F, 0.09375F, 0, 0}};
                for (float[] v : k) {
                    Look.corner(c, p.getPositionMatrix(), p.getNormalMatrix(), v[0], v[1], 0.0F, v[2], v[3], 0xFFFFFFFF, light, OverlayTexture.DEFAULT_UV, 0, 0, 1);
                }
                m.pop();
            }
            m.pop();
            super.render(e, yaw, delta, m, to, light);
        }

        @Override
        public Identifier getTexture(PictureEntity e) {
            return TAPE;
        }
    }

    // ------------------------------------------------------------------ on their feet
    /** Whoever was drawn, as thick as card and exactly as they were drawn, before and behind. They sway as they walk, as paper does. */
    static final class Friend extends EntityRenderer<FriendEntity> {
        /** How thick they are, half of it, and how large a dot is. */
        private static final float THICK = 0.034F, DOT = 1.0F / 16.0F;

        Friend(EntityRendererFactory.Context ctx) {
            super(ctx);
            this.shadowRadius = 0.4F;
        }

        @Override
        public void render(FriendEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider to, int light) {
            Sheet s = of(e.leaf());
            float up = Look.ease(MathHelper.lerp(delta, e.upWas, e.up)), age = e.age + delta;
            float walk = Math.min(1.0F, e.limbAnimator.getSpeed(delta) * 1.4F), step = e.limbAnimator.getPos(delta) * 0.75F;
            boolean shines = e.temper() == FriendEntity.Temper.SHINES;
            int lit = shines ? Look.BRIGHT : light;
            int overlay = OverlayTexture.packUv(OverlayTexture.getU(0.0F), OverlayTexture.getV(e.hurtTime > 0 || e.deathTime > 0));
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-MathHelper.lerpAngleDegrees(delta, e.prevBodyYaw, e.bodyYaw)));
            // from the leaf on the floor to their feet
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees((1.0F - up) * -88.0F));
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.sin(step) * 9.0F * walk + MathHelper.sin(age * 0.05F) * 1.5F));
            m.translate(0.0F, Math.abs(MathHelper.sin(step)) * 0.12F * walk, 0.0F);
            if (e.deathTime > 0) {
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(Math.min(1.0F, (e.deathTime + delta) / 14.0F) * 88.0F));
            }
            VertexConsumer c = to.getBuffer(RenderLayer.getEntityCutout(s.figure));
            // cut across into bands, each a little behind the one below: they bend like a sheet held at one end
            int bands = 8, n = Leaf.SIDE;
            float[] bend = new float[bands + 1];
            for (int i = 0; i <= bands; i++) {
                float t = i / (float)bands;
                bend[i] = (MathHelper.sin(age * 0.11F - t * 1.8F) * 0.05F + MathHelper.sin(step * 2.0F - t * 2.4F) * 0.10F * walk + (e.hurtTime > 0 ? MathHelper.sin(age * 1.9F - t * 4.0F) * 0.12F : 0.0F)) * t * t;
            }
            MatrixStack.Entry p = m.peek();
            float x0 = -s.middle * DOT, foot = (s.low + 1) * DOT;
            for (int i = 0; i < bands; i++) {
                float y0 = i / (float)bands * n * DOT, y1 = (i + 1) / (float)bands * n * DOT, v0 = 1.0F - i / (float)bands, v1 = 1.0F - (i + 1) / (float)bands;
                float lowY = y0 - (n * DOT - foot), highY = y1 - (n * DOT - foot);
                corner(c, p, x0, lowY, THICK + bend[i], 0, v0, lit, overlay, 1);
                corner(c, p, x0 + n * DOT, lowY, THICK + bend[i], 1, v0, lit, overlay, 1);
                corner(c, p, x0 + n * DOT, highY, THICK + bend[i + 1], 1, v1, lit, overlay, 1);
                corner(c, p, x0, highY, THICK + bend[i + 1], 0, v1, lit, overlay, 1);
                corner(c, p, x0 + n * DOT, lowY, -THICK + bend[i], 1, v0, lit, overlay, -1);
                corner(c, p, x0, lowY, -THICK + bend[i], 0, v0, lit, overlay, -1);
                corner(c, p, x0, highY, -THICK + bend[i + 1], 0, v1, lit, overlay, -1);
                corner(c, p, x0 + n * DOT, highY, -THICK + bend[i + 1], 1, v1, lit, overlay, -1);
            }
            for (int[] r : s.rim) {
                float ax = x0 + r[0] * DOT, bx = ax + DOT, ay = foot - (r[1] + 1) * DOT, by = ay + DOT;
                float u = (r[0] + 0.5F) / n, v = (r[1] + 0.5F) / n;
                float za = at(bend, (ay + n * DOT - foot) / (n * DOT)), zb = at(bend, (by + n * DOT - foot) / (n * DOT));
                switch (r[2]) {
                    case 0 -> edge(c, p, ax, ay, za - THICK, ax, ay, za + THICK, ax, by, zb + THICK, ax, by, zb - THICK, u, v, -1, 0, lit, overlay);
                    case 1 -> edge(c, p, bx, ay, za + THICK, bx, ay, za - THICK, bx, by, zb - THICK, bx, by, zb + THICK, u, v, 1, 0, lit, overlay);
                    case 2 -> edge(c, p, ax, by, zb + THICK, bx, by, zb + THICK, bx, by, zb - THICK, ax, by, zb - THICK, u, v, 0, 1, lit, overlay);
                    default -> edge(c, p, ax, ay, za - THICK, bx, ay, za - THICK, bx, ay, za + THICK, ax, ay, za + THICK, u, v, 0, -1, lit, overlay);
                }
            }
            m.pop();
            if (shines) {
                // the wax they are drawn with catches their own light, now here and now there
                for (int i = 0; i < 3; i++) {
                    float turn = age * 0.017F + i * 0.37F + e.getId() * 0.13F;
                    int spot = MathHelper.floor(turn) * 3 + i;
                    Glints.star(m, to, this.dispatcher.getRotation(), (spot * 0.618F % 1.0F - 0.5F) * 1.1F, (0.35F + spot * 0.383F % 1.0F * 1.2F) * up, 0.0F, MathHelper.sin(MathHelper.fractionalPart(turn) * 3.1415927F) * 1.7F - 0.7F, 0xFFFFDC8C);
                }
            }
            super.render(e, yaw, delta, m, to, light);
        }

        private static float at(float[] bend, float t) {
            float k = MathHelper.clamp(t, 0.0F, 1.0F) * (bend.length - 1);
            int i = Math.min(bend.length - 2, (int)k);
            return MathHelper.lerp(k - i, bend[i], bend[i + 1]);
        }

        private static void corner(VertexConsumer c, MatrixStack.Entry p, float x, float y, float z, float u, float v, int light, int overlay, int side) {
            Look.corner(c, p.getPositionMatrix(), p.getNormalMatrix(), x, y, z, u, v, 0xFFFFFFFF, light, overlay, 0, 0, side);
        }

        private static void edge(VertexConsumer c, MatrixStack.Entry p, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz, float u, float v, float nx, float ny,
            int light, int overlay) {
            int shade = 0xFFD8D0C4;
            Look.corner(c, p.getPositionMatrix(), p.getNormalMatrix(), ax, ay, az, u, v, shade, light, overlay, nx, ny, 0);
            Look.corner(c, p.getPositionMatrix(), p.getNormalMatrix(), bx, by, bz, u, v, shade, light, overlay, nx, ny, 0);
            Look.corner(c, p.getPositionMatrix(), p.getNormalMatrix(), cx, cy, cz, u, v, shade, light, overlay, nx, ny, 0);
            Look.corner(c, p.getPositionMatrix(), p.getNormalMatrix(), dx, dy, dz, u, v, shade, light, overlay, nx, ny, 0);
        }

        @Override
        public Identifier getTexture(FriendEntity e) {
            return of(e.leaf()).figure;
        }
    }

    // ------------------------------------------------------------------ in a hand and in a slot
    /** A leaf torn out of the album shows what is on it, wherever it lies. */
    static void item(ItemStack stack, ModelTransformationMode mode, MatrixStack m, VertexConsumerProvider to, int light, int overlay) {
        m.push();
        m.translate(1.0F / 16.0F, 1.0F / 16.0F, 0.5F);
        m.scale(14.0F / 16.0F, 14.0F / 16.0F, 1.0F);
        leaf(m, to, of(stack), light, overlay);
        m.pop();
    }
}
