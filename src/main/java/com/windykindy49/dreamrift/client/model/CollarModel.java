package com.windykindy49.dreamrift.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * The collar of a companion: a thread of onirite light twisted out of two, with beads of gold on it, cut to the neck of each kind. It is told in pixels of its own, finer than those
 * of whoever wears it, as a thread is; {@link Cut} says where on the wearer it goes and how large it is there.
 */
public class CollarModel {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("companion_collar"), "main");
    private static final Identifier TEXTURE = Dreamrift.id("textures/entity/companion_collar.png");

    /** x, y, z: the middle of the collar on the part that wears it, in the sixteenths of its model; size: how many of those one pixel of the collar is. */
    public enum Cut {
        /** Round the whole of the cloud. */
        SHEEP("sheep", 0.0F, -7.5F, -4.6F, 0.395F),
        SHORN("shorn", 0.0F, -5.5F, -3.6F, 0.395F),
        /** A calf is a whale at an eighth of its size. */
        CALF("calf", 0.0F, 20.5F, -37.0F, 3.125F),
        /** It lies on the shoulders, about the neck. */
        CUB("cub", 0.0F, -9.6F, -1.0F, 0.68F);

        private final String part;
        private final float x, y, z, size;

        Cut(String part, float x, float y, float z, float size) {
            this.part = part;
            this.x = x;
            this.y = y;
            this.z = z;
            this.size = size;
        }
    }

    private final ModelPart[] cuts = new ModelPart[Cut.values().length];

    public CollarModel(ModelPart part) {
        for (Cut c : Cut.values()) {
            this.cuts[c.ordinal()] = part.getChild(c.part);
        }
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        // the thread, and three beads: one on either side and one on top; on the cub, which is seen from before, under the chin
        root.addChild("sheep", ModelPartBuilder.create().uv(0, 0).cuboid(-14.0F, -11.0F, -1.0F, 28.0F, 22.0F, 2.0F).uv(50, 28).cuboid(12.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F).uv(50, 28).cuboid(-15.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F)
            .uv(50, 28).cuboid(-1.5F, -12.5F, -1.5F, 3.0F, 3.0F, 3.0F), ModelTransform.NONE);
        root.addChild("shorn", ModelPartBuilder.create().uv(66, 0).cuboid(-9.0F, -7.5F, -1.0F, 18.0F, 15.0F, 2.0F).uv(50, 28).cuboid(7.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F).uv(50, 28).cuboid(-10.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F)
            .uv(50, 28).cuboid(-1.5F, -9.0F, -1.5F, 3.0F, 3.0F, 3.0F), ModelTransform.NONE);
        root.addChild("calf", ModelPartBuilder.create().uv(66, 18).cuboid(-11.0F, -5.0F, -1.0F, 22.0F, 10.0F, 2.0F).uv(50, 28).cuboid(9.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F).uv(50, 28).cuboid(-12.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F)
            .uv(50, 28).cuboid(-1.5F, -6.5F, -1.5F, 3.0F, 3.0F, 3.0F), ModelTransform.NONE);
        root.addChild("cub", ModelPartBuilder.create().uv(0, 28).cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F).uv(50, 28).cuboid(-1.5F, -0.5F, -7.9F, 3.0F, 3.0F, 3.0F).uv(50, 28).cuboid(4.7F, -0.9F, -4.0F, 3.0F, 3.0F, 3.0F)
            .uv(50, 28).cuboid(-7.7F, -0.9F, -4.0F, 3.0F, 3.0F, 3.0F), ModelTransform.NONE);
        return TexturedModelData.of(data, 128, 64);
    }

    /** How much of its light it gives: it breathes. */
    private static float light(float age) {
        return 0.90F + 0.10F * MathHelper.sin(age * 0.1F);
    }

    /** Draws the collar of that cut on the part where the stack stands. It shines by itself. */
    public void draw(Cut cut, MatrixStack matrices, VertexConsumerProvider consumers, float age) {
        float k = light(age);
        matrices.push();
        matrices.translate(cut.x / 16.0F, cut.y / 16.0F, cut.z / 16.0F);
        matrices.scale(cut.size, cut.size, cut.size);
        this.cuts[cut.ordinal()].render(matrices, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE)), 0xF000F0, OverlayTexture.DEFAULT_UV, k, k, k, 1.0F);
        matrices.pop();
    }

    /** That of a firefly, who is a picture: a thread under its head with one bead, on a card as large as its own (half of its side is {@code half}). */
    public static void card(MatrixStack matrices, VertexConsumerProvider consumers, float half, float age) {
        VertexConsumer buf = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE));
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f n = matrices.peek().getNormalMatrix();
        float k = light(age);
        for (float[] c : new float[][]{{-half, -half, 0.75F, 1.0F}, {half, -half, 1.0F, 1.0F}, {half, half, 1.0F, 0.5F}, {-half, half, 0.75F, 0.5F}}) {
            buf.vertex(m, c[0], c[1], 0.0F).color(k, k, k, 1.0F).texture(c[2], c[3]).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, 0.0F, 1.0F, 0.0F).next();
        }
    }
}
