package com.windykindy49.dreamrift.guard.strange.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.guard.strange.ScarecrowEntity;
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

/** Somebody of straw, as large as people are: a sack for a head, a straw hat, a coat and a pair of trousers, with straw in all of them. It does not move; it has eight ways of standing there. */
public class ScarecrowModel {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("scarecrow"), "main");
    /**
     * How it holds itself, in degrees: how far it bends forward; its head, down and to its shoulder; its right arm and its left one, forward and away from the body; how far its legs are apart. The first of them
     * are for the poles, with its arms along them; the others for the ground.
     */
    private static final float[][] POSES = {
        {0, 10, 0, 0, 90, 0, 90, 4}, {0, 6, 16, 0, 84, 0, 97, -3}, {0, 38, 4, 0, 97, 0, 83, 5}, {0, 14, -12, 0, 90, 0, 58, 2},
        {6, 18, 0, -150, 10, -138, 6, 14}, {0, 6, 18, -94, -4, -78, -6, 0}, {0, 26, 0, 0, 90, 0, 90, 0}, {26, 22, -8, -24, 6, -28, 2, -6}
    };
    private final ModelPart upper, head, right, left, rightLeg, leftLeg;

    public ScarecrowModel(ModelPart root) {
        this.upper = root.getChild("upper");
        this.head = this.upper.getChild("head");
        this.right = this.upper.getChild("right_arm");
        this.left = this.upper.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData upper = root.addChild("upper", ModelPartBuilder.create().uv(16, 16).cuboid(-4.0F, -12.0F, -2.0F, 8.0F, 12.0F, 4.0F).uv(0, 45).cuboid(-5.0F, -1.0F, -3.0F, 10.0F, 5.0F, 6.0F),
            ModelTransform.pivot(0.0F, 12.0F, 0.0F));
        ModelPartData head = upper.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), ModelTransform.pivot(0.0F, -12.0F, 0.0F));
        head.addChild("hat", ModelPartBuilder.create().uv(0, 32).cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 1.0F, 12.0F).uv(32, 0).cuboid(-4.0F, -5.0F, -4.0F, 8.0F, 4.0F, 8.0F),
            ModelTransform.of(0.0F, -7.0F, 0.0F, -0.07F, 0.0F, 0.05F));
        upper.addChild("right_arm", ModelPartBuilder.create().uv(40, 16).cuboid(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F).uv(48, 12).cuboid(-3.0F, 7.0F, -2.0F, 4.0F, 0.0F, 4.0F), ModelTransform.pivot(-5.0F, -10.0F, 0.0F));
        upper.addChild("left_arm", ModelPartBuilder.create().uv(32, 48).cuboid(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F).uv(48, 12).cuboid(-1.0F, 7.0F, -2.0F, 4.0F, 0.0F, 4.0F), ModelTransform.pivot(5.0F, -10.0F, 0.0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(0, 16).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F).uv(48, 12).cuboid(-2.0F, 9.0F, -2.0F, 4.0F, 0.0F, 4.0F), ModelTransform.pivot(-2.0F, 12.0F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(48, 48).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F).uv(48, 12).cuboid(-2.0F, 9.0F, -2.0F, 4.0F, 0.0F, 4.0F), ModelTransform.pivot(2.0F, 12.0F, 0.0F));
        return TexturedModelData.of(data, 64, 64);
    }

    /** turned: how far its head is turned, in degrees. */
    public void pose(int pose, float turned) {
        float[] k = POSES[MathHelper.clamp(pose, 0, ScarecrowEntity.POSES - 1)];
        float d = MathHelper.RADIANS_PER_DEGREE;
        this.upper.pitch = k[0] * d;
        this.head.setAngles(k[1] * d, turned * d, k[2] * d);
        this.right.setAngles(k[3] * d, 0.0F, k[4] * d);
        this.left.setAngles(k[5] * d, 0.0F, -k[6] * d);
        this.rightLeg.setAngles(-k[7] * d, 0.0F, 0.02F);
        this.leftLeg.setAngles(k[7] * d, 0.0F, -0.02F);
    }

    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay) {
        this.upper.render(matrices, vertices, light, overlay);
        this.rightLeg.render(matrices, vertices, light, overlay);
        this.leftLeg.render(matrices, vertices, light, overlay);
    }
}
