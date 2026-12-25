package com.windykindy49.dreamrift.bed.client;

import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.block.Fort;
import com.windykindy49.dreamrift.bed.block.Mats;
import com.windykindy49.dreamrift.bed.item.Mending;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Tent;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** What of the chapter's blocks is more than a block: the thing that lies on a table, the music box, the hands of the clock, a blanket over its posts. */
final class Fixtures {
    private Fixtures() {
    }

    // ------------------------------------------------------------------ a thing laid down
    static final class Holder implements BlockEntityRenderer<BedThings.HolderEntity> {
        private final ItemRenderer items;

        Holder(BlockEntityRendererFactory.Context ctx) {
            this.items = ctx.getItemRenderer();
        }

        @Override
        public void render(BedThings.HolderEntity be, float delta, MatrixStack m, VertexConsumerProvider to, int light, int overlay) {
            if (be.stack.isEmpty()) {
                return;
            }
            boolean nest = be.getCachedState().isOf(BedThings.SHOEBOX);
            light = WorldRenderer.getLightmapCoordinates(be.getWorld(), be.getPos().up());
            m.push();
            m.translate(0.5F, nest ? 0.16F : 13.0F / 16.0F, 0.5F);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(be.turn));
            boolean deep = MinecraftClient.getInstance().getItemRenderer().getModel(be.stack, be.getWorld(), null, 0).hasDepth() && be.stack.getItem() instanceof BlockItem;
            if (deep) {
                m.scale(0.55F, 0.55F, 0.55F);
                m.translate(0.0F, 0.5F, 0.0F);
            } else {
                m.translate(0.0F, 0.02F, 0.0F);
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(nest ? -78.0F : -90.0F));
                float s = nest ? 0.82F : 0.72F;
                m.scale(s, s, s);
            }
            this.items.renderItem(be.stack, ModelTransformationMode.NONE, light, overlay, m, to, be.getWorld(), (int)be.getPos().asLong());
            m.pop();
        }
    }

    // ------------------------------------------------------------------ the music box
    static final class Music implements BlockEntityRenderer<BedThings.MusicBoxEntity> {
        private final Look.Form form;

        Music(BlockEntityRendererFactory.Context ctx) {
            this.form = new Look.Form(ctx.getLayerModelPart(Look.layer("musicbox")));
        }

        @Override
        public void render(BedThings.MusicBoxEntity be, float delta, MatrixStack m, VertexConsumerProvider to, int light, int overlay) {
            float key = MathHelper.lerp(delta, be.keyWas, be.key), dance = MathHelper.lerp(delta, be.danceWas, be.dance);
            light = WorldRenderer.getLightmapCoordinates(be.getWorld(), be.getPos().up());
            m.push();
            m.translate(0.5F, 0.0F, 0.5F);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - be.getCachedState().get(Mats.FACING).asRotation()));
            Look.stand(m);
            Look.Form f = this.form.rest();
            f.part("body/key").pitch = key * 0.017453292F;
            ModelPart d = f.part("body/dancer");
            d.yaw = dance * 0.017453292F;
            d.pivotY += be.plays() ? 0.25F * MathHelper.sin(dance * 0.05F) : 0.0F;
            f.draw(m, to, Look.skin("musicbox"), light, OverlayTexture.DEFAULT_UV);
            m.pop();
        }

        @Override
        public boolean rendersOutsideBoundingBox(BedThings.MusicBoxEntity be) {
            return true;
        }
    }

    // ------------------------------------------------------------------ the pincushion
    static final class Mender implements BlockEntityRenderer<BedThings.PincushionEntity> {
        private final ItemRenderer items;
        private final TextRenderer words;

        Mender(BlockEntityRendererFactory.Context ctx) {
            this.items = ctx.getItemRenderer();
            this.words = ctx.getTextRenderer();
        }

        @Override
        public void render(BedThings.PincushionEntity be, float delta, MatrixStack m, VertexConsumerProvider to, int light, int overlay) {
            Mending on = be.on();
            if (on == null) {
                return;
            }
            MinecraftClient client = MinecraftClient.getInstance();
            light = WorldRenderer.getLightmapCoordinates(be.getWorld(), be.getPos().up());
            float t = client.player == null ? 0.0F : client.player.age + delta;
            m.push();
            m.translate(0.5F, 0.62F, 0.5F);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(20.0F));
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-82.0F));
            m.scale(0.95F, 0.95F, 0.95F);
            this.items.renderItem(be.toy, ModelTransformationMode.NONE, light, overlay, m, to, be.getWorld(), 0);
            m.pop();
            if (client.player == null || client.player.squaredDistanceTo(be.getPos().toCenterPos()) > 64.0) {
                return;
            }
            // what it still wants, in a row above it, turned to the one who looks
            int n = on.parts().size();
            for (int i = 0; i < n; i++) {
                ItemStack part = on.parts().get(i);
                int left = part.getCount() - (i < be.given.length ? be.given[i] : 0);
                m.push();
                m.translate(0.5F, 1.45F + 0.03F * MathHelper.sin(t * 0.08F + i), 0.5F);
                m.multiply(client.getEntityRenderDispatcher().getRotation());
                m.translate(-(i - (n - 1) / 2.0F) * 0.62F, 0.0F, 0.0F);
                m.push();
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
                m.scale(0.46F, 0.46F, 0.46F);
                this.items.renderItem(part, ModelTransformationMode.NONE, Look.BRIGHT, overlay, m, to, be.getWorld(), 0);
                m.pop();
                m.translate(0.0F, -0.20F, -0.06F);
                m.scale(-0.022F, -0.022F, 0.022F);
                String s = left <= 0 ? "\u2714" : "\u00d7" + left;
                this.words.draw(s, -this.words.getWidth(s) / 2.0F, 0.0F, left <= 0 ? 0xFF8BE07A : 0xFFFFE9B0, true, m.peek().getPositionMatrix(), to, TextRenderer.TextLayerType.NORMAL, 0, Look.BRIGHT);
                m.pop();
            }
        }
    }

    // ------------------------------------------------------------------ the clock of the town
    /** It is eight when the evening begins, ten when the light goes out, and at seven it is morning. */
    static final class Clock implements BlockEntityRenderer<BedThings.ClockEntity> {
        private static final Identifier BLACK = new Identifier("dreamrift", "textures/block/bed_tin_black.png"), RED = new Identifier("dreamrift", "textures/block/bed_tin_red.png");

        Clock(BlockEntityRendererFactory.Context ctx) {
        }

        /** What time it is in the room, in hours. */
        static float hours(float delta) {
            NightRun.Phase p = Night.phase();
            return p == NightRun.Phase.EVENING ? 8.0F + 2.0F * Night.evening(delta) : 10.0F + 9.0F * Night.darkness(delta);
        }

        @Override
        public void render(BedThings.ClockEntity be, float delta, MatrixStack m, VertexConsumerProvider to, int light, int overlay) {
            light = WorldRenderer.getLightmapCoordinates(be.getWorld(), be.getPos().offset(be.getCachedState().get(Mats.FACING)));
            m.push();
            m.translate(0.5F, 0.5F, 0.5F);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-be.getCachedState().get(Mats.FACING).asRotation()));
            // (the face lies half a block behind the middle of this one)
            m.translate(0.0F, 0.0F, -0.5F);
            VertexConsumer black = to.getBuffer(RenderLayer.getEntitySolid(BLACK));
            for (int i = 0; i < 12; i++) {
                m.push();
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-30.0F * i));
                boolean great = i % 3 == 0;
                Look.box(black, m.peek(), great ? -0.22F : -0.10F, great ? 3.9F : 4.3F, 0.0F, great ? 0.22F : 0.10F, 4.95F, 0.10F, 0.5F, 0xFFFFFFFF, light);
                m.pop();
            }
            float h = hours(delta);
            this.hand(m, black, -30.0F * h, 2.9F, 0.24F, 0.16F, light);
            this.hand(m, to.getBuffer(RenderLayer.getEntitySolid(BLACK)), -360.0F * (h - MathHelper.floor(h)), 4.4F, 0.15F, 0.26F, light);
            // where it will ring
            this.hand(m, to.getBuffer(RenderLayer.getEntitySolid(RED)), -30.0F * 7.0F, 2.2F, 0.10F, 0.08F, light);
            Look.box(to.getBuffer(RenderLayer.getEntitySolid(RED)), m.peek(), -0.35F, -0.35F, 0.0F, 0.35F, 0.35F, 0.36F, 0.5F, 0xFFFFFFFF, light);
            m.pop();
        }

        private void hand(MatrixStack m, VertexConsumer c, float turn, float long_, float half, float z, int light) {
            m.push();
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(turn));
            Look.box(c, m.peek(), -half, -0.8F, z, half, long_, z + 0.08F, 0.5F, 0xFFFFFFFF, light);
            Look.box(c, m.peek(), -half * 0.5F, long_, z + 0.004F, half * 0.5F, long_ + 0.5F, z + 0.076F, 0.5F, 0xFFFFFFFF, light);
            m.pop();
        }

        @Override
        public boolean rendersOutsideBoundingBox(BedThings.ClockEntity be) {
            return true;
        }

        @Override
        public int getRenderDistance() {
            return 200;
        }
    }

    // ------------------------------------------------------------------ the blanket
    /** A blanket is reckoned once as a net of points, and drawn from it: outside its patches, inside its lining. */
    static final class Blanket implements BlockEntityRenderer<Fort.FortEntity> {
        private static final Identifier OUTSIDE = new Identifier("dreamrift", "textures/block/bed_quilt.png"), INSIDE = new Identifier("dreamrift", "textures/block/bed_quilt_under.png"),
            WOOD = new Identifier("dreamrift", "textures/block/bed_wood_pine.png"), MAT = new Identifier("dreamrift", "textures/block/bed_cloth_blue.png"), PILLOW = new Identifier("dreamrift", "textures/block/bed_cloth_white.png");
        private final Map<Fort.FortEntity, Net> nets = new WeakHashMap<>();

        private static final class Net {
            Tent of;
            int wide, deep, lit = -100;
            /** x, y, z, u, v and the way the cloth looks, for every knot; y is less than nothing where there is no cloth. */
            float[][] knots;
            int[] light;
        }

        Blanket(BlockEntityRendererFactory.Context ctx) {
        }

        private static Net net(Fort.FortEntity be) {
            Tent t = be.tent();
            double[] r = t.reach();
            double step = (r[2] - r[0]) * (r[3] - r[1]) > 150.0 ? 0.5 : 0.25;
            Net n = new Net();
            n.of = t;
            n.wide = (int)Math.ceil((r[2] - r[0]) / step) + 1;
            n.deep = (int)Math.ceil((r[3] - r[1]) / step) + 1;
            n.knots = new float[n.wide * n.deep][];
            for (int j = 0; j < n.deep; j++) {
                for (int i = 0; i < n.wide; i++) {
                    double x = r[0] + i * step, z = r[1] + j * step;
                    n.knots[j * n.wide + i] = new float[]{(float)x, (float)t.high(x, z), (float)z, 0, 0, 0, 1, 0};
                }
            }
            // the hem: a knot off the cloth but beside a low one of it goes to where the cloth comes down to the floor, so that it ends in one line
            boolean[] hem = new boolean[n.knots.length];
            for (int j = 0; j < n.deep; j++) {
                for (int i = 0; i < n.wide; i++) {
                    float[] k = n.knots[j * n.wide + i];
                    if (k[1] >= 0.0F || t.before(k[0], k[2])) {
                        continue;
                    }
                    float beside = -1.0F;
                    for (int a = Math.max(0, i - 1); a <= Math.min(n.wide - 1, i + 1); a++) {
                        for (int b = Math.max(0, j - 1); b <= Math.min(n.deep - 1, j + 1); b++) {
                            beside = Math.max(beside, n.knots[b * n.wide + a][1]);
                        }
                    }
                    hem[j * n.wide + i] = beside > 0.0F && beside < 0.95F * (float)(step / 0.25);
                }
            }
            for (int i = 0; i < hem.length; i++) {
                if (hem[i]) {
                    float[] k = n.knots[i];
                    double[] foot = t.foot(k[0], k[2]);
                    k[0] = (float)foot[0];
                    k[1] = 0.01F;
                    k[2] = (float)foot[1];
                }
            }
            // which spot of the cloth each knot is, so that the patches keep their size and their squares where it falls steeply
            for (float[] k : n.knots) {
                if (k[1] >= 0.0F) {
                    double[] spot = t.spot(k[0], k[2], k[1]);
                    k[3] = (float)spot[0];
                    k[4] = (float)spot[1];
                }
            }
            for (int j = 0; j < n.deep; j++) {
                for (int i = 0; i < n.wide; i++) {
                    float[] k = n.knots[j * n.wide + i];
                    float l = high(n, i - 1, j, k[1]), q = high(n, i + 1, j, k[1]), u = high(n, i, j - 1, k[1]), d = high(n, i, j + 1, k[1]);
                    float nx = l - q, nz = u - d, ny = (float)(2.0 * step), len = MathHelper.sqrt(nx * nx + ny * ny + nz * nz);
                    k[5] = nx / len;
                    k[6] = ny / len;
                    k[7] = nz / len;
                }
            }
            n.light = new int[n.knots.length];
            return n;
        }

        private static float high(Net n, int i, int j, float else_) {
            float h = i < 0 || j < 0 || i >= n.wide || j >= n.deep ? -1.0F : n.knots[j * n.wide + i][1];
            return h < 0.0F ? else_ : h;
        }

        @Override
        public void render(Fort.FortEntity be, float delta, MatrixStack m, VertexConsumerProvider to, int light, int overlay) {
            Net n = this.nets.get(be);
            if (n == null || n.of != be.tent()) {
                n = net(be);
                this.nets.put(be, n);
            }
            if (be.age - n.lit >= 10 || be.age < n.lit) {
                n.lit = be.age;
                BlockPos.Mutable p = new BlockPos.Mutable();
                for (int i = 0; i < n.light.length; i++) {
                    float[] k = n.knots[i];
                    n.light[i] = k[1] < 0.0F ? 0 : WorldRenderer.getLightmapCoordinates(be.getWorld(), p.set(be.getPos().getX() + k[0] + k[5] * 0.4, be.getPos().getY() - be.down() + k[1] + 0.25, be.getPos().getZ() + k[2] + k[7] * 0.4));
                }
            }
            float age = be.age + delta, falls = Look.ease(Math.min(1.0F, age / 9.0F)), shake = MathHelper.lerp(delta, be.shakeWas, be.shake);
            m.push();
            m.translate(0.0F, -be.down(), 0.0F);
            this.cloth(m, to.getBuffer(RenderLayer.getEntityCutout(OUTSIDE)), n, age, falls, shake, false);
            this.cloth(m, to.getBuffer(RenderLayer.getEntityCutout(INSIDE)), n, age, falls, shake, true);
            if (be.travels()) {
                int l = WorldRenderer.getLightmapCoordinates(be.getWorld(), be.getPos());
                VertexConsumer wood = to.getBuffer(RenderLayer.getEntitySolid(WOOD));
                for (double[] p : be.posts()) {
                    float x = (float)p[0], z = (float)p[1];
                    Look.box(wood, m.peek(), x - 0.07F, 0.0F, z - 0.07F, x + 0.07F, 2.36F, z + 0.07F, 0.0F, 0xFFFFFFFF, l);
                }
                // a mat to lie on, and a pillow at the end that is away from the way in
                m.push();
                m.translate(0.5F, 0.0F, 0.5F);
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - be.door().asRotation()));
                Look.box(to.getBuffer(RenderLayer.getEntitySolid(MAT)), m.peek(), -0.48F, 0.0F, -0.95F, 0.48F, 0.12F, 0.95F, 0.0F, 0xFFFFFFFF, l);
                Look.box(to.getBuffer(RenderLayer.getEntitySolid(PILLOW)), m.peek(), -0.36F, 0.12F, 0.45F, 0.36F, 0.26F, 0.88F, 0.0F, 0xFFFFFFFF, l);
                Look.box(to.getBuffer(RenderLayer.getEntitySolid(OUTSIDE)), m.peek(), -0.50F, 0.10F, -0.97F, 0.50F, 0.18F, 0.20F, 0.0F, 0xFFFFFFFF, l);
                m.pop();
            }
            m.pop();
        }

        private void cloth(MatrixStack m, VertexConsumer c, Net n, float age, float falls, float shake, boolean under) {
            Matrix4f p = m.peek().getPositionMatrix();
            Matrix3f q = m.peek().getNormalMatrix();
            int[][] order = under ? new int[][]{{0, 0}, {1, 0}, {1, 1}, {0, 1}} : new int[][]{{0, 0}, {0, 1}, {1, 1}, {1, 0}};
            for (int j = 0; j < n.deep - 1; j++) {
                for (int i = 0; i < n.wide - 1; i++) {
                    if (n.knots[j * n.wide + i][1] < 0.0F || n.knots[j * n.wide + i + 1][1] < 0.0F || n.knots[(j + 1) * n.wide + i][1] < 0.0F || n.knots[(j + 1) * n.wide + i + 1][1] < 0.0F) {
                        continue;
                    }
                    for (int[] o : order) {
                        int at = (j + o[1]) * n.wide + i + o[0];
                        float[] k = n.knots[at];
                        float y = k[1];
                        // it is thrown over the posts and settles; it stirs a little, and more when something pulls at it
                        float loose = Math.max(0.0F, 2.6F - y) * 0.4F;
                        float stir = MathHelper.sin(age * 0.05F + k[0] * 1.3F + k[2] * 0.9F) * 0.012F * loose + (shake > 0.01F ? MathHelper.sin(age * 1.7F + k[0] * 2.1F - k[2] * 1.4F) * 0.09F * shake * loose : 0.0F);
                        y = y * falls + (1.0F - falls) * (y + 1.4F) * 1.0F;
                        float side = under ? -1.0F : 1.0F;
                        Look.corner(c, p, q, k[0] + k[5] * stir * 3.0F + k[5] * (under ? -0.02F : 0.02F), y + stir + (under ? -0.02F : 0.02F), k[2] + k[7] * stir * 3.0F + k[7] * (under ? -0.02F : 0.02F), k[3], k[4], under ? 0xFFE8E0D8 : 0xFFFFFFFF, n.light[at],
                            OverlayTexture.DEFAULT_UV, k[5] * side, Math.abs(k[6]) * (under ? 0.35F : 1.0F), k[7] * side);
                    }
                }
            }
        }

        @Override
        public boolean rendersOutsideBoundingBox(Fort.FortEntity be) {
            return true;
        }

        @Override
        public int getRenderDistance() {
            return 128;
        }
    }

    // ------------------------------------------------------------------ the stars of the night light
    static final class Stars implements BlockEntityRenderer<com.windykindy49.dreamrift.bed.block.StarLamp.Stars> {
        private static final Identifier SKIN = Look.skin("stars");
        /** What there is to throw: a moon, a large star, a small one, a spark. Each: where it is in the picture, and its side in texels. */
        private static final int[][] WHAT = {{16, 0, 9}, {0, 0, 9}, {10, 0, 5}, {26, 0, 3}};
        private static final int[] TINTS = {0xFFE9B0, 0xBFD8FF, 0xFFF6DC, 0xFFC9D8, 0xC8F0E4};

        Stars(BlockEntityRendererFactory.Context ctx) {
        }

        @Override
        public void render(com.windykindy49.dreamrift.bed.block.StarLamp.Stars be, float delta, MatrixStack m, VertexConsumerProvider to, int light, int overlay) {
            if (!be.getCachedState().get(net.minecraft.state.property.Properties.LIT)) {
                return;
            }
            VertexConsumer v = to.getBuffer(RenderLayer.getEyes(SKIN));
            BlockPos o = be.getPos();
            float age = be.getWorld().getTime() % 24000L + delta, day = 1.0F - be.getWorld().getAmbientDarkness() / 11.0F;
            for (int i = 0; i < be.at.length; i++) {
                if (be.at[i] == null || be.was[i] == null || be.side[i] == null) {
                    continue;
                }
                net.minecraft.util.math.Vec3d at = be.was[i].lerp(be.at[i], delta);
                int[] w = WHAT[i == 7 ? 0 : i % 4 == 1 ? 1 : i % 3 == 0 ? 3 : 2];
                BlockPos on = BlockPos.ofFloored(at);
                float sky = be.getWorld().getLightLevel(net.minecraft.world.LightType.SKY, on) / 15.0F * day;
                float shine = (0.35F + 0.65F * be.near[i]) * (0.80F + 0.20F * MathHelper.sin(age * 0.05F + i * 2.1F)) * (1.0F - 0.75F * sky);
                int c = TINTS[i % TINTS.length], argb = 0xFF000000 | (int)((c >> 16 & 255) * shine) << 16 | (int)((c >> 8 & 255) * shine) << 8 | (int)((c & 255) * shine);
                m.push();
                m.translate(at.x - o.getX(), at.y - o.getY(), at.z - o.getZ());
                m.multiply(be.side[i].getRotationQuaternion());
                // (the picture lies on whatever it falls on, and turns there by itself)
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(w == WHAT[0] ? 20.0F : age * (i % 2 == 0 ? 0.35F : -0.35F) + i * 40.0F));
                float h = w[2] / 32.0F * (1.15F - 0.25F * be.near[i]), u0 = w[0] / 32.0F, u1 = (w[0] + w[2]) / 32.0F, v0 = w[1] / 16.0F, v1 = (w[1] + w[2]) / 16.0F;
                Matrix4f p = m.peek().getPositionMatrix();
                Matrix3f n = m.peek().getNormalMatrix();
                Look.corner(v, p, n, -h, 0.0F, -h, u0, v0, argb, Look.BRIGHT, OverlayTexture.DEFAULT_UV, 0, 1, 0);
                Look.corner(v, p, n, -h, 0.0F, h, u0, v1, argb, Look.BRIGHT, OverlayTexture.DEFAULT_UV, 0, 1, 0);
                Look.corner(v, p, n, h, 0.0F, h, u1, v1, argb, Look.BRIGHT, OverlayTexture.DEFAULT_UV, 0, 1, 0);
                Look.corner(v, p, n, h, 0.0F, -h, u1, v0, argb, Look.BRIGHT, OverlayTexture.DEFAULT_UV, 0, 1, 0);
                m.pop();
            }
        }

        @Override
        public boolean rendersOutsideBoundingBox(com.windykindy49.dreamrift.bed.block.StarLamp.Stars be) {
            return true;
        }

        @Override
        public int getRenderDistance() {
            return 48;
        }
    }
}
