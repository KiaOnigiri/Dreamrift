package com.windykindy49.dreamrift.waking.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * To look at one's hands: crouch with nothing in them and look down, and they come up, palms open. Awake there are five fingers on each. In a dream there
 * are six, or they are somebody else's hands. In a morning in which one's hand is on the wrong side, so are the thumbs.
 */
public final class Hands {
    private static int raised, before, looked;
    /** What is wrong with them this night: six fingers, or not one's own. */
    private static int wrong;
    private static float stagedShown;
    private static Integer staged;

    private Hands() {
    }

    static void tick(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        double dx = p.getX() - p.prevX, dz = p.getZ() - p.prevZ;
        boolean looks = p.isSneaking() && p.isOnGround() && p.getMainHandStack().isEmpty() && p.getOffHandStack().isEmpty() && p.getPitch() > 48.0F && dx * dx + dz * dz < 0.0016
            && client.options.getPerspective().isFirstPerson() && client.currentScreen == null && !p.isUsingItem() && p.handSwingTicks <= 0;
        before = raised;
        if (looks && raised == 0) {
            wrong = p.getRandom().nextInt(3) == 0 ? 2 : 1;
        }
        raised = MathHelper.clamp(raised + (looks ? 1 : -2), 0, 9);
        looked = looks && raised >= 9 ? looked + 1 : 0;
        if (looked == 16) {
            WakingClient.checked("hands");
            WakingClient.saw("hand_left");
        }
    }

    /** For whoever stages pictures: the hands are held up so, with this wrong with them (0 nothing). */
    public static void stage(float shown, int what) {
        stagedShown = shown;
        staged = shown <= 0.0F ? null : what;
    }

    /** How far they are raised: 0 when one is not looking at them. */
    public static float shown(float delta) {
        if (staged != null) {
            return stagedShown;
        }
        float f = MathHelper.lerp(delta, before, raised) / 9.0F;
        return f * f * (3.0F - 2.0F * f);
    }

    /** Draws both of them before the eyes instead of the one. */
    public static void draw(MatrixStack matrices, VertexConsumerProvider consumers, ClientPlayerEntity player, int light, float shown, float delta) {
        int what = staged != null ? staged : WakingClient.dreamt() ? wrong : 0;
        Identifier skin = what == 2 ? other(player) : player.getSkinTexture();
        VertexConsumer v = consumers.getBuffer(RenderLayer.getEntityTranslucentCull(skin));
        boolean swapped = WakingClient.has("hand_left");
        float breath = MathHelper.sin((player.age + delta) * 0.06F) * 0.012F;
        for (int side = -1; side <= 1; side += 2) {
            matrices.push();
            // up from below, a little turned to one another, palms to the eyes
            matrices.translate(side * 0.36F, -0.36F - (1.0F - shown) * 0.9F + breath * (side > 0 ? 1.0F : 0.8F), -0.96F);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-34.0F));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * -9.0F));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * -5.0F));
            hand(matrices, v, light, side, swapped ? -side : side, what == 1 ? 5 : 4);
            matrices.pop();
        }
    }

    /** The skin of nobody in particular, and not the one the player wears. */
    private static Identifier other(AbstractClientPlayerEntity player) {
        Identifier a = DefaultSkinHelper.getTexture();
        return a.equals(player.getSkinTexture()) ? DefaultSkinHelper.getTexture(new java.util.UUID(1L, 6L)) : a;
    }

    private static final float DOT = 0.062F;

    /** One hand with the wrist down and the palm to the eyes: the arm, the palm, the thumb on its inner side, and so many fingers. One dot of the skin is one dot of the hand. */
    private static void hand(MatrixStack matrices, VertexConsumer v, int light, int side, int thumb, int fingers) {
        boolean right = side > 0;
        // where the sleeve of the skin is: the right arm at 40,16, the left at 32,48; the four long sides of it, and its end
        int u = right ? 40 : 32, w = right ? 16 : 48;
        float wide = fingers;
        // the arm, running down out of sight
        box(matrices, v, light, -wide / 2.0F, -9.0F, -1.5F, wide, 9.0F, 3.0F, u, w, 20, 8);
        // the palm
        box(matrices, v, light, -wide / 2.0F, 0.0F, -1.5F, wide, 3.5F, 3.0F, u, w, 28, 3);
        // the fingers, no two of one length
        float[] tall = fingers == 5 ? new float[]{2.6F, 3.3F, 3.7F, 3.4F, 2.7F} : new float[]{2.7F, 3.5F, 3.7F, 3.0F};
        for (int i = 0; i < fingers; i++) {
            int k = side > 0 ? i : fingers - 1 - i;
            matrices.push();
            matrices.translate((-wide / 2.0F + i + 0.5F) * DOT, 3.5F * DOT, -0.35F * DOT);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((i - (fingers - 1) / 2.0F) * -3.2F));
            // a little bent, as fingers at rest are
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(13.0F));
            box(matrices, v, light, -0.44F, 0.0F, -0.6F, 0.88F, tall[k], 1.2F, u, w, 28 + i % 3, 3);
            matrices.pop();
        }
        // the thumb: on the inner side of an open palm it points away from the other hand
        matrices.push();
        matrices.translate(thumb * (wide / 2.0F - 0.1F) * DOT, 0.7F * DOT, 0.3F * DOT);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(thumb * -38.0F));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(8.0F));
        box(matrices, v, light, -0.55F, 0.0F, -0.65F, 1.1F, 2.9F, 1.3F, u, w, 29, 2);
        matrices.pop();
    }

    /** A box whose sides wear the skin of the arm at this height of it, dot for dot. */
    private static void box(MatrixStack matrices, VertexConsumer v, int light, float x, float y, float z, float wx, float wy, float wz, int u, int w, int row, int rows) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f n = matrices.peek().getNormalMatrix();
        float x0 = x * DOT, y0 = y * DOT, z0 = z * DOT, x1 = (x + wx) * DOT, y1 = (y + wy) * DOT, z1 = (z + wz) * DOT;
        // (the skin has the shoulder at the top and the hand at the foot of it: here it is held the other way up)
        float v0 = (w + row - 16 + rows) / 64.0F, v1 = (w + row - 16) / 64.0F;
        float f0 = (u + 4.05F) / 64.0F, f1 = (u + 4.05F + Math.min(3.9F, wx)) / 64.0F, s0 = (u + 0.05F) / 64.0F, s1 = (u + 0.05F + Math.min(3.9F, wz)) / 64.0F;
        float b0 = (u + 12.05F) / 64.0F, b1 = (u + 12.05F + Math.min(3.9F, wx)) / 64.0F, e0 = (u + 8.05F) / 64.0F, e1 = (u + 8.05F + Math.min(3.9F, wx)) / 64.0F;
        // to the eyes, from the eyes, the two sides, the end
        quad(v, m, n, light, 0, 0, 1, x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1, f0, v0, f1, v1);
        quad(v, m, n, light, 0, 0, -1, x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0, b0, v0, b1, v1);
        quad(v, m, n, light, 1, 0, 0, x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0, s0, v0, s1, v1);
        quad(v, m, n, light, -1, 0, 0, x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1, s0, v0, s1, v1);
        quad(v, m, n, light, 0, 1, 0, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, e0, (w + 0.05F) / 64.0F, e1, (w + 0.05F + Math.min(3.9F, wz)) / 64.0F);
    }

    private static void quad(VertexConsumer v, Matrix4f m, Matrix3f n, int light, float nx, float ny, float nz, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz,
        float u0, float v0, float u1, float v1) {
        // what is turned from the light of the eyes is a little darker, so that the fingers stand apart
        float s = nz > 0 ? 1.0F : ny > 0 ? 0.94F : 0.72F;
        v.vertex(m, ax, ay, az).color(s, s, s, 1.0F).texture(u0, v0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, 0.0F, 1.0F, 0.0F).next();
        v.vertex(m, bx, by, bz).color(s, s, s, 1.0F).texture(u0, v1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, 0.0F, 1.0F, 0.0F).next();
        v.vertex(m, cx, cy, cz).color(s, s, s, 1.0F).texture(u1, v1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, 0.0F, 1.0F, 0.0F).next();
        v.vertex(m, dx, dy, dz).color(s, s, s, 1.0F).texture(u1, v0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, 0.0F, 1.0F, 0.0F).next();
    }
}
