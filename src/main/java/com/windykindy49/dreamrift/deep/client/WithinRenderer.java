package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.client.wonder.Skins;
import com.windykindy49.dreamrift.deep.entity.WithinEntity;
import com.windykindy49.dreamrift.deep.vigil.Frame;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * The inside of his eye. Before one is the iris, as large as a gate, and through the pupil comes the light that the lid lets in; about one and behind one, in the dark, small and bright as in a drop of water,
 * lies everybody who sleeps just now, each in their bed, and oneself among them.
 */
final class WithinRenderer extends EntityRenderer<WithinEntity> {
    private static final Identifier WALL = DeepClient.picture("entity/deep/within_wall"), IRIS = DeepClient.picture("entity/deep/within_iris"), GLASS = DeepClient.picture("entity/deep/within_glass");
    /** From the middle of the pupil outwards, as angles: where the pupil ends, and where the iris. */
    private static final float PUPIL = 0.36F, RIM = 0.76F;
    /** How many there are to see at the least: if fewer sleep, the rest are people one does not know. */
    private static final int LEAST = 11, MOST = 20;
    private static final Block[] BEDS = {Blocks.RED_BED, Blocks.LIGHT_BLUE_BED, Blocks.GREEN_BED, Blocks.YELLOW_BED, Blocks.PURPLE_BED, Blocks.WHITE_BED, Blocks.ORANGE_BED, Blocks.CYAN_BED};

    record Asleep(UUID who, String name) {
    }

    /** Who sleeps on the server just now, as it was told last. */
    static List<Asleep> asleep = List.of();
    private final PlayerEntityModel<AbstractClientPlayerEntity> wide, slim;

    WithinRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.wide = new PlayerEntityModel<>(context.getPart(EntityModelLayers.PLAYER), false);
        this.slim = new PlayerEntityModel<>(context.getPart(EntityModelLayers.PLAYER_SLIM), true);
    }

    @Override
    public Identifier getTexture(WithinEntity eye) {
        return WALL;
    }

    @Override
    public boolean shouldRender(WithinEntity eye, Frustum frustum, double x, double y, double z) {
        return eye.shouldRender(eye.squaredDistanceTo(x, y, z));
    }

    /** A spot of the ball: how far from the middle of the pupil, and how far round it. The pupil looks to the west. */
    private static Vector3f on(float off, float round, float r) {
        float s = MathHelper.sin(off);
        return new Vector3f(-MathHelper.cos(off) * r, s * MathHelper.cos(round) * r, s * MathHelper.sin(round) * r);
    }

    private static void spot(VertexConsumer b, Matrix4f m, Matrix3f n, Vector3f p, float u, float v, int light, float r, float g, float bl, float a) {
        float l = p.length();
        b.vertex(m, p.x, p.y, p.z).color(r, g, bl, a).texture(u, v).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, -p.x / l * 0.4F, 0.9F, -p.z / l * 0.4F).next();
    }

    @Override
    public void render(WithinEntity eye, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider to, int light) {
        float open = MathHelper.lerp(delta, eye.prevOpen, eye.open), t = eye.age + delta, r = (float)Frame.EYE_R + 0.55F;
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f n = matrices.peek().getNormalMatrix();
        VertexConsumer b = to.getBuffer(RenderLayer.getEntityCutoutNoCull(WALL));
        int rings = 16, parts = 28;
        for (int i = 0; i < rings; i++) {
            float o0 = MathHelper.lerp(i / (float)rings, RIM, 3.1416F), o1 = MathHelper.lerp((i + 1) / (float)rings, RIM, 3.1416F);
            // the nearer to the pupil, the more light falls on it
            int l = (int)(5.0F + (4.0F + 6.0F * open) * MathHelper.clamp(1.4F - o0 * 0.55F, 0.0F, 1.0F)) << 4 | 3 << 20;
            for (int k = 0; k < parts; k++) {
                float a0 = k * 6.28318F / parts, a1 = (k + 1) * 6.28318F / parts, u0 = k * 3.0F / parts, u1 = (k + 1) * 3.0F / parts, v0 = (o0 - RIM) / 2.4F, v1 = (o1 - RIM) / 2.4F;
                spot(b, m, n, on(o0, a0, r), u0, v0, l, 1.0F, 1.0F, 1.0F, 1.0F);
                spot(b, m, n, on(o1, a0, r), u0, v1, l, 1.0F, 1.0F, 1.0F, 1.0F);
                spot(b, m, n, on(o1, a1, r), u1, v1, l, 1.0F, 1.0F, 1.0F, 1.0F);
                spot(b, m, n, on(o0, a1, r), u1, v0, l, 1.0F, 1.0F, 1.0F, 1.0F);
            }
        }
        // the iris draws together a little when there is more light
        float pupil = PUPIL * (1.12F - 0.20F * open + 0.02F * MathHelper.sin(t * 0.05F));
        b = to.getBuffer(RenderLayer.getEntityCutoutNoCull(IRIS));
        int il = (int)(8.0F + 7.0F * open) << 4 | 6 << 20, steps = 4;
        for (int i = 0; i < steps; i++) {
            float q0 = i / (float)steps, q1 = (i + 1) / (float)steps, o0 = MathHelper.lerp(q0, pupil, RIM + 0.01F), o1 = MathHelper.lerp(q1, pupil, RIM + 0.01F);
            for (int k = 0; k < parts; k++) {
                float a0 = k * 6.28318F / parts, a1 = (k + 1) * 6.28318F / parts, w0 = 0.21F + 0.29F * q0, w1 = 0.21F + 0.29F * q1, in = r - 0.7F * MathHelper.sin(q0 * 3.1416F), out = r - 0.7F * MathHelper.sin(q1 * 3.1416F);
                spot(b, m, n, on(o0, a0, in), 0.5F + w0 * MathHelper.sin(a0), 0.5F - w0 * MathHelper.cos(a0), il, 1.0F, 1.0F, 1.0F, 1.0F);
                spot(b, m, n, on(o1, a0, out), 0.5F + w1 * MathHelper.sin(a0), 0.5F - w1 * MathHelper.cos(a0), il, 1.0F, 1.0F, 1.0F, 1.0F);
                spot(b, m, n, on(o1, a1, out), 0.5F + w1 * MathHelper.sin(a1), 0.5F - w1 * MathHelper.cos(a1), il, 1.0F, 1.0F, 1.0F, 1.0F);
                spot(b, m, n, on(o0, a1, in), 0.5F + w0 * MathHelper.sin(a1), 0.5F - w0 * MathHelper.cos(a1), il, 1.0F, 1.0F, 1.0F, 1.0F);
            }
        }
        this.gate(m, n, to, pupil, r, open, t);
        this.sleepers(eye, matrices, to, r, t);
        super.render(eye, yaw, delta, matrices, to, light);
    }

    /** What one sees through the pupil: light, the lid that comes down over it, red with the light behind it, and its lashes; and what falls in through the gap. */
    private void gate(Matrix4f m, Matrix3f n, VertexConsumerProvider to, float pupil, float r, float open, float t) {
        // (one layer after another: whichever is asked for next puts an end to the one before)
        float x = -r * MathHelper.cos(pupil) - 0.9F, wide = r * MathHelper.sin(pupil) + 1.2F, edge = wide * (2.0F * open - 1.0F) + 0.15F * MathHelper.sin(t * 0.8F) * open;
        int cols = 18, glow = (int)(7.0F + 7.0F * open) << 4 | 4 << 20;
        VertexConsumer skin = to.getBuffer(RenderLayer.getEntityCutoutNoCull(WALL));
        for (int i = 0; i < cols; i++) {
            // the lid from within: the same skin as all about, with the same veins in it, and the light behind it
            float z0 = MathHelper.lerp(i / (float)cols, -wide, wide), z1 = MathHelper.lerp((i + 1) / (float)cols, -wide, wide), e0 = Math.max(-wide, edge - (z0 / wide) * (z0 / wide) * 2.2F), e1 = Math.max(-wide, edge - (z1 / wide) * (z1 / wide) * 2.2F);
            float[][] c = {{e0, z0}, {wide, z0}, {wide, z1}, {e1, z1}};
            for (float[] q : c) {
                skin.vertex(m, x + 0.12F, q[0], q[1]).color(1.0F, 0.70F, 0.58F, 1.0F).texture(0.5F + q[1] / 34.0F, 0.42F - (q[0] - edge) / 44.0F).overlay(OverlayTexture.DEFAULT_UV).light(glow).normal(n, 0.4F, 0.9F, 0.0F).next();
            }
        }
        VertexConsumer flat = to.getBuffer(RenderLayer.getDebugQuads());
        for (int i = 0; i < cols; i++) {
            float z0 = MathHelper.lerp(i / (float)cols, -wide, wide), z1 = MathHelper.lerp((i + 1) / (float)cols, -wide, wide), bend0 = (z0 / wide) * (z0 / wide) * 2.2F, bend1 = (z1 / wide) * (z1 / wide) * 2.2F;
            float e0 = Math.max(-wide, edge - bend0), e1 = Math.max(-wide, edge - bend1);
            // the light, whiter in the middle
            float c = 1.0F - 0.25F * Math.abs((z0 + z1) * 0.5F / wide);
            quad(flat, m, x, -wide, z0, x, e0, z0, x, e1, z1, x, -wide, z1, 1.0F, 0.97F * c, 0.80F * c, 1.0F);
            // the edge of the lid over it, red where the light comes through
            quad(flat, m, x + 0.16F, e0, z0, x + 0.16F, Math.min(wide, e0 + 1.1F), z0, x + 0.16F, Math.min(wide, e1 + 1.1F), z1, x + 0.16F, e1, z1, 0.80F, 0.36F, 0.20F, 1.0F);
            if (i % 2 == 1) {
                float lash = 2.6F + 0.4F * MathHelper.sin(i * 1.7F), z = (z0 + z1) * 0.5F;
                quad(flat, m, x + 0.08F, e0 + 0.2F, z - 0.34F, x + 0.08F, e0 - lash, z - 0.10F + z * 0.06F, x + 0.08F, e0 - lash, z + 0.10F + z * 0.06F, x + 0.08F, e0 + 0.2F, z + 0.34F, 0.16F, 0.07F, 0.05F, 1.0F);
            }
        }
        VertexConsumer shine = to.getBuffer(RenderLayer.getLightning());
        for (int i = 0; i < 9; i++) {
            float z = MathHelper.lerp(i / 8.0F, -wide * 0.8F, wide * 0.8F), top = edge, low = -wide * 0.9F, a = 0.16F * open * (0.75F + 0.25F * MathHelper.sin(t * 0.06F + i * 2.1F));
            if (top - low < 0.4F) {
                continue;
            }
            float far = 26.0F + 14.0F * open;
            fan(shine, m, x + 0.3F, low, z - 0.7F, x + 0.3F, top, z - 0.7F, x + far, top * 1.9F, z * 2.1F - 1.6F, x + far, low * 1.9F, z * 2.1F - 1.6F, a);
        }
    }

    private static void quad(VertexConsumer b, Matrix4f m, float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float r, float g, float bl, float a) {
        b.vertex(m, x0, y0, z0).color(r, g, bl, a).next();
        b.vertex(m, x1, y1, z1).color(r, g, bl, a).next();
        b.vertex(m, x2, y2, z2).color(r, g, bl, a).next();
        b.vertex(m, x3, y3, z3).color(r, g, bl, a).next();
    }

    private static void fan(VertexConsumer b, Matrix4f m, float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float a) {
        float[][] p = {{x0, y0, z0, a}, {x1, y1, z1, a}, {x2, y2, z2, 0.0F}, {x3, y3, z3, 0.0F}};
        for (int back = 0; back < 2; back++) {
            for (int i = 0; i < 4; i++) {
                float[] c = p[back == 0 ? i : 3 - i];
                b.vertex(m, c[0], c[1], c[2]).color(1.0F, 0.90F, 0.64F, c[3]).next();
            }
        }
    }

    /** Everybody who sleeps, on the wall of the eye, each in a round of glass. */
    private void sleepers(WithinEntity eye, MatrixStack matrices, VertexConsumerProvider to, float r, float t) {
        List<Asleep> all = new ArrayList<>(asleep);
        for (int i = all.size(); i < LEAST; i++) {
            all.add(new Asleep(new UUID(i * 7919L + 13L, eye.getId() * 31L + i * 104729L), ""));
        }
        int many = Math.min(MOST, all.size());
        for (int i = 0; i < many; i++) {
            // spread evenly over what is behind one and beside one, from the back of the eye outwards
            float off = 3.02F - 1.86F * MathHelper.sqrt((i + 0.3F) / many), round = i * 2.39996F + 0.5F;
            Vector3f at = on(off, round, r - 1.1F), in = new Vector3f(at).negate().normalize(), up = new Vector3f(0.0F, 1.0F, 0.0F);
            up.sub(new Vector3f(in).mul(in.y));
            if (up.lengthSquared() < 0.02F) {
                up.set(1.0F, 0.0F, 0.0F);
            }
            up.normalize();
            Vector3f side = new Vector3f(up).cross(in);
            matrices.push();
            matrices.translate(at.x, at.y, at.z);
            matrices.multiplyPositionMatrix(new Matrix4f(side.x, side.y, side.z, 0.0F, up.x, up.y, up.z, 0.0F, in.x, in.y, in.z, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F));
            float breath = MathHelper.sin(t * 0.05F + i * 1.9F), size = 1.75F + 0.03F * breath + (i % 3) * 0.14F;
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(4.0F * MathHelper.sin(t * 0.013F + i * 2.7F)));
            matrices.scale(size, size, size);
            Matrix4f m = matrices.peek().getPositionMatrix();
            Matrix3f n = matrices.peek().getNormalMatrix();
            disc(to.getBuffer(RenderLayer.getEntityCutoutNoCull(GLASS)), m, n, -0.10F, 1.55F, 0.0F, 0.5F, 0xF000F0, 1.0F);
            this.bed(all.get(i), i, matrices, to, breath);
            disc(to.getBuffer(RenderLayer.getEntityTranslucent(GLASS)), m, n, 0.62F, 1.55F, 0.5F, 1.0F, 0xF000F0, 1.0F);
            matrices.pop();
        }
    }

    private static void disc(VertexConsumer b, Matrix4f m, Matrix3f n, float z, float half, float u0, float u1, int light, float a) {
        float[][] c = {{-half, half, u0, 0.0F}, {-half, -half, u0, 1.0F}, {half, -half, u1, 1.0F}, {half, half, u1, 0.0F}};
        for (float[] p : c) {
            b.vertex(m, p[0], p[1], z).color(1.0F, 1.0F, 1.0F, a).texture(p[2], p[3]).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, 0.0F, 1.0F, 0.0F).next();
        }
    }

    /** A bed as one sees it from over it, its pillow uppermost; a head on the pillow with its eyes shut, and the cover drawn up to the chin. */
    private void bed(Asleep one, int i, MatrixStack matrices, VertexConsumerProvider to, float breath) {
        MinecraftClient client = MinecraftClient.getInstance();
        matrices.push();
        // (flat as a picture is: what stands up of it stands up only a little)
        matrices.scale(1.0F, 1.0F, 0.42F);
        // the bed lies along z, its head to the south, its cover upwards: turned so that its cover is towards the one who looks and its head is up
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
        matrices.push();
        matrices.translate(-0.5F, 0.0F, 0.0F);
        client.getBlockRenderManager().renderBlockAsEntity(BEDS[Math.floorMod(i * 5 + one.who.hashCode(), BEDS.length)].getDefaultState(), matrices, to, 0xF000F0, OverlayTexture.DEFAULT_UV);
        matrices.pop();
        PlayerListEntry entry = client.getNetworkHandler() == null ? null : client.getNetworkHandler().getPlayerListEntry(one.who);
        Identifier skin = Skins.asleep(entry != null ? entry.getSkinTexture() : DefaultSkinHelper.getTexture(one.who));
        String kind = entry != null ? entry.getModel() : DefaultSkinHelper.getModel(one.who);
        PlayerEntityModel<AbstractClientPlayerEntity> model = "slim".equals(kind) ? this.slim : this.wide;
        // the figure on its back: its head to where the pillow is, its face up
        matrices.translate(0.0F, 0.70F, 0.44F);
        matrices.multiplyPositionMatrix(new Matrix4f(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.0F, 0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F));
        for (ModelPart part : new ModelPart[]{model.head, model.hat, model.body, model.jacket}) {
            part.resetTransform();
            part.visible = true;
        }
        model.head.roll = model.hat.roll = 0.10F * MathHelper.sin(i * 1.3F);
        VertexConsumer b = to.getBuffer(RenderLayer.getEntityTranslucent(skin));
        model.head.render(matrices, b, 0xF000F0, OverlayTexture.DEFAULT_UV);
        model.hat.render(matrices, b, 0xF000F0, OverlayTexture.DEFAULT_UV);
        // the shoulders, as far as the cover leaves them; the cover goes up and down with the breath
        matrices.push();
        matrices.scale(1.0F, 0.30F, 1.0F);
        model.body.render(matrices, b, 0xF000F0, OverlayTexture.DEFAULT_UV);
        matrices.pop();
        matrices.pop();
    }
}
