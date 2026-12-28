package com.windykindy49.dreamrift.bed.client;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.joml.Quaternionf;

/** The wink of a thing that catches the light: a star of a few whole pixels, the larger the more of the light it has. It always turns to the one who looks, and stands upright. */
final class Glints {
    private static final Identifier STAR = Dreamrift.id("textures/misc/bed_glint.png");

    private Glints() {
    }

    /** {@code wink}: how much of the light it has caught, from nothing to one. */
    static void star(MatrixStack m, VertexConsumerProvider to, Quaternionf facing, float x, float y, float z, float wink, int rgb) {
        if (wink <= 0.0F) {
            return;
        }
        int frame = wink < 0.35F ? 0 : wink < 0.75F ? 1 : 2;
        m.push();
        m.translate(x, y, z);
        m.multiply(facing);
        VertexConsumer c = to.getBuffer(RenderLayer.getEyes(STAR));
        MatrixStack.Entry p = m.peek();
        float[][] k = {{-0.5F, -0.5F, 0, 1}, {0.5F, -0.5F, 1, 1}, {0.5F, 0.5F, 1, 0}, {-0.5F, 0.5F, 0, 0}};
        for (float[] v : k) {
            Look.corner(c, p.getPositionMatrix(), p.getNormalMatrix(), v[0], v[1], 0.0F, (frame + v[2]) / 3.0F, v[3], rgb, Look.BRIGHT, OverlayTexture.DEFAULT_UV, 0, 1, 0);
        }
        m.pop();
    }
}
