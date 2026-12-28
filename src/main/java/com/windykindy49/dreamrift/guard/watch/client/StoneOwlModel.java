package com.windykindy49.dreamrift.guard.watch.client;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

/**
 * The stone owl: a plinth, two feet that hold on to it, a breast narrower below than above, wings laid close, and on top of it a head that is wider than all the rest and mostly eyes. The head turns by itself;
 * the ears can lie down, the wings lift a little when it hoots, and before each eye are three lids, of which one is seen at a time. Before its left eye it may have a lens in a ring of brass.
 */
public class StoneOwlModel {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("stone_owl"), "main");
    private final ModelPart root, head, leftWing, rightWing, leftEar, rightEar, leftBrow, rightBrow, lens;
    private final ModelPart[] leftLids = new ModelPart[3], rightLids = new ModelPart[3];

    public StoneOwlModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.leftWing = root.getChild("left_wing");
        this.rightWing = root.getChild("right_wing");
        this.leftEar = this.head.getChild("left_ear");
        this.rightEar = this.head.getChild("right_ear");
        this.leftBrow = this.head.getChild("left_brow");
        this.rightBrow = this.head.getChild("right_brow");
        this.lens = this.head.getChild("lens");
        this.lens.visible = false;
        for (int i = 0; i < 3; i++) {
            this.leftLids[i] = this.head.getChild("left_lid" + (i + 1));
            this.rightLids[i] = this.head.getChild("right_lid" + (i + 1));
        }
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("plinth", ModelPartBuilder.create().uv(14, 22).cuboid(-4.0F, 23.0F, -4.0F, 8.0F, 1.0F, 8.0F).uv(0, 31).cuboid(-3.5F, 22.0F, -3.5F, 7.0F, 1.0F, 7.0F), ModelTransform.NONE);
        root.addChild("left_foot", ModelPartBuilder.create().uv(30, 39).mirrored().cuboid(-1.5F, 21.0F, -4.2F, 3.0F, 1.0F, 4.0F), ModelTransform.pivot(1.9F, 0.0F, 0.0F));
        root.addChild("right_foot", ModelPartBuilder.create().uv(30, 39).cuboid(-1.5F, 21.0F, -4.2F, 3.0F, 1.0F, 4.0F), ModelTransform.pivot(-1.9F, 0.0F, 0.0F));
        root.addChild("body", ModelPartBuilder.create().uv(14, 12).cuboid(-3.0F, 18.0F, -2.5F, 6.0F, 4.0F, 6.0F).uv(34, 0).cuboid(-4.0F, 14.0F, -3.0F, 8.0F, 5.0F, 7.0F)
            .uv(10, 39).cuboid(-2.5F, 13.0F, -2.0F, 5.0F, 2.0F, 5.0F), ModelTransform.NONE);
        root.addChild("tail", ModelPartBuilder.create().uv(0, 39).cuboid(-2.0F, 0.0F, 0.0F, 4.0F, 7.0F, 1.0F), ModelTransform.of(0.0F, 17.0F, 2.9F, 0.24F, 0.0F, 0.0F));
        root.addChild("left_wing", ModelPartBuilder.create().uv(0, 12).mirrored().cuboid(-0.5F, -0.5F, -2.5F, 1.0F, 6.0F, 6.0F).uv(46, 20).mirrored().cuboid(-0.6F, 5.0F, 0.0F, 1.0F, 3.0F, 5.0F), ModelTransform.of(4.2F, 14.5F, 0.0F, 0.12F, 0.0F, 0.06F));
        root.addChild("right_wing", ModelPartBuilder.create().uv(0, 12).cuboid(-0.5F, -0.5F, -2.5F, 1.0F, 6.0F, 6.0F).uv(46, 20).cuboid(-0.4F, 5.0F, 0.0F, 1.0F, 3.0F, 5.0F), ModelTransform.of(-4.2F, 14.5F, 0.0F, 0.12F, 0.0F, -0.06F));
        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-5.0F, -5.0F, -3.5F, 10.0F, 5.0F, 7.0F).uv(28, 31).cuboid(-4.0F, -6.0F, -3.0F, 8.0F, 2.0F, 6.0F)
            .uv(38, 12).cuboid(-3.5F, -1.0F, -3.0F, 7.0F, 2.0F, 6.0F), ModelTransform.pivot(0.0F, 13.0F, 0.5F));
        head.addChild("left_disc", ModelPartBuilder.create().uv(0, 24).mirrored().cuboid(0.0F, -5.0F, -4.5F, 5.0F, 5.0F, 1.0F), ModelTransform.NONE);
        head.addChild("right_disc", ModelPartBuilder.create().uv(0, 24).cuboid(-5.0F, -5.0F, -4.5F, 5.0F, 5.0F, 1.0F), ModelTransform.NONE);
        head.addChild("beak", ModelPartBuilder.create().uv(56, 28).cuboid(-1.0F, -0.4F, -1.8F, 2.0F, 2.0F, 2.0F).uv(58, 24).cuboid(-0.5F, 0.8F, -1.9F, 1.0F, 2.0F, 1.0F), ModelTransform.of(0.0F, -2.6F, -4.1F, 0.22F, 0.0F, 0.0F));
        head.addChild("left_brow", ModelPartBuilder.create().uv(44, 39).mirrored().cuboid(-0.3F, -1.0F, -1.0F, 6.0F, 1.0F, 2.0F), ModelTransform.of(0.0F, -3.9F, -4.2F, 0.0F, 0.0F, -0.30F));
        head.addChild("right_brow", ModelPartBuilder.create().uv(44, 39).cuboid(-5.7F, -1.0F, -1.0F, 6.0F, 1.0F, 2.0F), ModelTransform.of(0.0F, -3.9F, -4.22F, 0.0F, 0.0F, 0.30F));
        head.addChild("left_ear", ModelPartBuilder.create().uv(58, 20).mirrored().cuboid(-1.0F, -3.0F, -0.5F, 2.0F, 3.0F, 1.0F).uv(56, 36).mirrored().cuboid(0.0F, -4.0F, -0.4F, 1.0F, 1.0F, 1.0F), ModelTransform.of(3.8F, -5.2F, -2.4F, -0.10F, 0.0F, 0.20F));
        head.addChild("right_ear", ModelPartBuilder.create().uv(58, 20).cuboid(-1.0F, -3.0F, -0.5F, 2.0F, 3.0F, 1.0F).uv(56, 36).cuboid(-1.0F, -4.0F, -0.4F, 1.0F, 1.0F, 1.0F), ModelTransform.of(-3.8F, -5.2F, -2.4F, -0.10F, 0.0F, -0.20F));
        head.addChild("left_lid1", ModelPartBuilder.create().uv(38, 20).mirrored().cuboid(1.0F, -4.0F, -4.75F, 3.0F, 1.0F, 1.0F), ModelTransform.NONE);
        head.addChild("right_lid1", ModelPartBuilder.create().uv(38, 20).cuboid(-4.0F, -4.0F, -4.75F, 3.0F, 1.0F, 1.0F), ModelTransform.NONE);
        head.addChild("left_lid2", ModelPartBuilder.create().uv(46, 28).mirrored().cuboid(1.0F, -4.0F, -4.75F, 3.0F, 2.0F, 1.0F), ModelTransform.NONE);
        head.addChild("right_lid2", ModelPartBuilder.create().uv(46, 28).cuboid(-4.0F, -4.0F, -4.75F, 3.0F, 2.0F, 1.0F), ModelTransform.NONE);
        head.addChild("left_lid3", ModelPartBuilder.create().uv(56, 32).mirrored().cuboid(1.0F, -4.0F, -4.75F, 3.0F, 3.0F, 1.0F), ModelTransform.NONE);
        head.addChild("right_lid3", ModelPartBuilder.create().uv(56, 32).cuboid(-4.0F, -4.0F, -4.75F, 3.0F, 3.0F, 1.0F), ModelTransform.NONE);
        head.addChild("lens", ModelPartBuilder.create().uv(0, 48).cuboid(0.0F, -5.0F, -5.6F, 5.0F, 5.0F, 1.0F), ModelTransform.NONE);
        return TexturedModelData.of(data, 64, 64);
    }

    /** yaw, pitch and roll in degrees; ears and wings from 0 (laid down) to 1 (raised); lid from 0 (none) to 3 (shut). */
    public void pose(float yaw, float pitch, float roll, float ears, float wings, int lid) {
        this.head.yaw = yaw * MathHelper.RADIANS_PER_DEGREE;
        this.head.pitch = pitch * MathHelper.RADIANS_PER_DEGREE;
        this.head.roll = roll * MathHelper.RADIANS_PER_DEGREE;
        this.leftEar.roll = 1.15F - 0.95F * ears;
        this.rightEar.roll = -1.15F + 0.95F * ears;
        this.leftEar.pitch = this.rightEar.pitch = -0.75F + 0.65F * ears;
        this.leftBrow.roll = -0.14F - 0.20F * ears;                                 // it frowns when it listens
        this.rightBrow.roll = 0.14F + 0.20F * ears;
        this.leftWing.roll = 0.06F - 0.42F * wings;
        this.rightWing.roll = -0.06F + 0.42F * wings;
        for (int i = 0; i < 3; i++) {
            this.leftLids[i].visible = this.rightLids[i].visible = lid == i + 1;
        }
    }

    /** Whether it has its lens on. */
    public StoneOwlModel lens(boolean on) {
        this.lens.visible = on;
        return this;
    }

    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float r, float g, float b, float a) {
        this.root.render(matrices, vertices, light, overlay, r, g, b, a);
    }
}
