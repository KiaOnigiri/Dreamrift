package com.windykindy49.dreamrift.bed.client;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import org.joml.Quaternionf;

/** Small lights that are only seen: the wink of a thing nobody has found, a glow round a lamp. They always turn to the one who looks. */
final class Glints {
    private static final Identifier STAR = Dreamrift.id("textures/misc/bed_glint.png"), HALO = Dreamrift.id("textures/misc/bed_halo.png");

    private Glints() {
    }

    static void star(MatrixStack m, VertexConsumerProvider to, Quaternionf facing, float x, float y, float z, float size, int argb, float turn) {
        flat(m, to, facing, STAR, x, y, z, size, argb, turn);
    }

    static void halo(MatrixStack m, VertexConsumerProvider to, Quaternionf facing, float x, float y, float z, float size, int argb) {
        flat(m, to, facing, HALO, x, y, z, size, argb, 0.0F);
    }

    private static void flat(MatrixStack m, VertexConsumerProvider to, Quaternionf facing, Identifier what, float x, float y, float z, float size, int argb, float turn) {
        m.push();
        m.translate(x, y, z);
        m.multiply(facing);
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(turn));
        VertexConsumer c = to.getBuffer(RenderLayer.getEyes(what));
        MatrixStack.Entry p = m.peek();
        // (what shines is added to what is behind it, so how strong it is goes into its colour)
        int a = argb >>> 24;
        int rgb = 0xFF000000 | (argb >> 16 & 255) * a / 255 << 16 | (argb >> 8 & 255) * a / 255 << 8 | (argb & 255) * a / 255;
        float[][] k = {{-1, -1, 0, 1}, {1, -1, 1, 1}, {1, 1, 1, 0}, {-1, 1, 0, 0}};
        for (float[] v : k) {
            Look.corner(c, p.getPositionMatrix(), p.getNormalMatrix(), v[0] * size, v[1] * size, 0.0F, v[2], v[3], rgb, Look.BRIGHT, OverlayTexture.DEFAULT_UV, 0, 1, 0);
        }
        m.pop();
    }
}
