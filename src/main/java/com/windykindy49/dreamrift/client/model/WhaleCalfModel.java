package com.windykindy49.dreamrift.client.model;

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

/** The calf of a sky whale, no longer than a dolphin: all head and belly, with a pale grooved jaw, two short fins and a tail that has yet to grow. */
public class WhaleCalfModel {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("whale_calf"), "main");
    private final ModelPart body, head, jaw, tail, tailEnd, flukeLeft, flukeRight, finLeft, finRight;

    public WhaleCalfModel(ModelPart part) {
        this.body = part.getChild("body");
        this.head = this.body.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.tail = this.body.getChild("tail");
        this.tailEnd = this.tail.getChild("tail_end");
        this.flukeLeft = this.tailEnd.getChild("fluke_left");
        this.flukeRight = this.tailEnd.getChild("fluke_right");
        this.finLeft = this.body.getChild("fin_left");
        this.finRight = this.body.getChild("fin_right");
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        // the nought of its height is the middle of its body; up is the lesser number
        ModelPartData body = data.getRoot().addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -3.0F, -4.0F, 8.0F, 5.0F, 8.0F), ModelTransform.NONE);
        ModelPartData head = body.addChild("head", ModelPartBuilder.create().uv(32, 0).cuboid(-4.0F, -3.0F, -4.0F, 8.0F, 3.0F, 4.0F), ModelTransform.pivot(0.0F, 0.0F, -4.0F));
        head.addChild("jaw", ModelPartBuilder.create().uv(32, 7).cuboid(-4.0F, 0.0F, -5.0F, 8.0F, 2.0F, 5.0F), ModelTransform.NONE);
        ModelPartData tail = body.addChild("tail", ModelPartBuilder.create().uv(0, 13).cuboid(-3.0F, -2.0F, 0.0F, 6.0F, 3.0F, 4.0F), ModelTransform.pivot(0.0F, 0.0F, 4.0F));
        ModelPartData tailEnd = tail.addChild("tail_end", ModelPartBuilder.create().uv(20, 14).cuboid(-2.0F, -1.0F, 0.0F, 4.0F, 2.0F, 3.0F), ModelTransform.pivot(0.0F, 0.0F, 4.0F));
        tailEnd.addChild("fluke_left", ModelPartBuilder.create().uv(34, 14).cuboid(0.0F, -0.5F, 0.0F, 5.0F, 1.0F, 3.0F), ModelTransform.pivot(0.0F, 0.0F, 2.0F));
        tailEnd.addChild("fluke_right", ModelPartBuilder.create().uv(34, 14).mirrored().cuboid(-5.0F, -0.5F, 0.0F, 5.0F, 1.0F, 3.0F), ModelTransform.pivot(0.0F, 0.0F, 2.0F));
        body.addChild("fin_left", ModelPartBuilder.create().uv(20, 19).cuboid(0.0F, -0.5F, -1.5F, 4.0F, 1.0F, 3.0F), ModelTransform.pivot(4.0F, 1.0F, -1.5F));
        body.addChild("fin_right", ModelPartBuilder.create().uv(20, 19).mirrored().cuboid(-4.0F, -0.5F, -1.5F, 4.0F, 1.0F, 3.0F), ModelTransform.pivot(-4.0F, 1.0F, -1.5F));
        return TexturedModelData.of(data, 64, 32);
    }

    /** Poses it as swimming: at a moment of its own time, turning so hard (-1 to 1). It is in more of a hurry than its mother. */
    public void swim(float t, float turn) {
        this.body.pitch = MathHelper.sin(t + 0.8F) * 0.05F;
        this.body.roll = turn * 0.25F;
        this.head.pitch = -MathHelper.sin(t) * 0.05F;
        this.head.yaw = -turn * 0.15F;
        this.jaw.pitch = Math.max(0.0F, MathHelper.sin(t * 0.31F)) * 0.10F;
        this.tail.pitch = MathHelper.sin(t) * 0.16F;
        this.tailEnd.pitch = MathHelper.sin(t - 0.7F) * 0.26F;
        this.tail.yaw = turn * 0.40F;
        this.tailEnd.yaw = turn * 0.40F;
        this.flukeLeft.pitch = this.flukeRight.pitch = MathHelper.sin(t - 1.4F) * 0.30F;
        this.flukeLeft.yaw = -0.35F;
        this.flukeRight.yaw = 0.35F;
        this.finLeft.roll = 0.30F + MathHelper.sin(t * 0.8F) * 0.30F;
        this.finRight.roll = -0.30F - MathHelper.sin(t * 0.8F + 0.35F) * 0.30F;
        this.finLeft.yaw = -0.45F;
        this.finRight.yaw = 0.45F;
    }

    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay) {
        this.body.render(matrices, vertices, light, overlay);
    }

    /** To the part a collar lies on. */
    public void toNeck(MatrixStack matrices) {
        this.body.rotate(matrices);
    }
}
