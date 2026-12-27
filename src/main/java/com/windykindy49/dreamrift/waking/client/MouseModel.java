package com.windykindy49.dreamrift.waking.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.waking.WakingMouseEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

/** A house mouse, of four boxes and a few small ones: ears too large for it, and a tail as long as the rest. Its texels are as large as everybody's. */
public final class MouseModel extends EntityModel<WakingMouseEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("waking_mouse"), "main");
    private final ModelPart body, head, earRight, earLeft, nose, tail;
    private final ModelPart foreRight, foreLeft, hindRight, hindLeft;

    public MouseModel(ModelPart root) {
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.earRight = this.head.getChild("ear_right");
        this.earLeft = this.head.getChild("ear_left");
        this.nose = this.head.getChild("nose");
        this.tail = this.body.getChild("tail");
        this.foreRight = this.body.getChild("fore_right");
        this.foreLeft = this.body.getChild("fore_left");
        this.hindRight = this.body.getChild("hind_right");
        this.hindLeft = this.body.getChild("hind_left");
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData body = data.getRoot().addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 5.0F), ModelTransform.pivot(0.0F, 21.0F, 0.0F));
        ModelPartData head = body.addChild("head", ModelPartBuilder.create().uv(0, 9).cuboid(-1.5F, -1.5F, -3.0F, 3.0F, 3.0F, 3.0F), ModelTransform.pivot(0.0F, 0.0F, -2.0F));
        head.addChild("nose", ModelPartBuilder.create().uv(18, 0).cuboid(-0.5F, 0.0F, -1.0F, 1.0F, 1.0F, 1.0F), ModelTransform.pivot(0.0F, 0.0F, -3.0F));
        head.addChild("ear_right", ModelPartBuilder.create().uv(22, 0).cuboid(-1.0F, -2.0F, 0.0F, 2.0F, 2.0F, 1.0F), ModelTransform.pivot(-1.5F, -0.5F, -1.0F));
        head.addChild("ear_left", ModelPartBuilder.create().uv(22, 0).cuboid(-1.0F, -2.0F, 0.0F, 2.0F, 2.0F, 1.0F), ModelTransform.pivot(1.5F, -0.5F, -1.0F));
        ModelPartBuilder foot = ModelPartBuilder.create().uv(18, 3).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 1.0F, 1.0F);
        body.addChild("fore_right", foot, ModelTransform.pivot(-1.5F, 2.0F, -1.5F));
        body.addChild("fore_left", foot, ModelTransform.pivot(1.5F, 2.0F, -1.5F));
        body.addChild("hind_right", foot, ModelTransform.pivot(-1.5F, 2.0F, 2.5F));
        body.addChild("hind_left", foot, ModelTransform.pivot(1.5F, 2.0F, 2.5F));
        body.addChild("tail", ModelPartBuilder.create().uv(12, 9).cuboid(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 6.0F), ModelTransform.pivot(0.0F, 1.0F, 3.0F));
        return TexturedModelData.of(data, 32, 32);
    }

    @Override
    public void setAngles(WakingMouseEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        float t = animationProgress, run = Math.min(1.0F, limbDistance * 1.4F), step = limbAngle * 1.9F;
        boolean sits = entity.isSneaking();
        this.body.pivotY = 21.0F - MathHelper.abs(MathHelper.sin(step)) * 0.4F * run - (sits ? 0.5F : 0.0F);
        // it sits up when it is still and wants to see
        this.body.pitch = sits ? -0.85F : MathHelper.sin(step * 2.0F) * 0.05F * run;
        this.head.yaw = headYaw * 0.0175F * 0.8F;
        this.head.pitch = headPitch * 0.0175F * 0.8F + (sits ? 0.8F : 0.0F);
        // the nose is never quite at rest, nor are the ears
        this.nose.pivotY = MathHelper.sin(t * 1.7F) * 0.12F;
        this.earRight.roll = -0.12F - Math.max(0.0F, MathHelper.sin(t * 0.13F) - 0.9F) * 4.0F;
        this.earLeft.roll = 0.12F + Math.max(0.0F, MathHelper.sin(t * 0.13F + 1.1F) - 0.9F) * 4.0F;
        this.foreRight.pitch = MathHelper.cos(step) * 0.9F * run + (sits ? -0.5F : 0.0F);
        this.foreLeft.pitch = MathHelper.cos(step + 2.4F) * 0.9F * run + (sits ? -0.5F : 0.0F);
        this.hindRight.pitch = MathHelper.cos(step + 3.4F) * 0.8F * run + (sits ? 0.85F : 0.0F);
        this.hindLeft.pitch = MathHelper.cos(step + 0.9F) * 0.8F * run + (sits ? 0.85F : 0.0F);
        this.tail.pitch = -0.12F + (sits ? 0.95F : 0.0F) + run * 0.12F;
        this.tail.yaw = MathHelper.sin(t * 0.11F) * 0.32F * (1.0F - run) + MathHelper.sin(step * 0.5F) * 0.35F * run;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
        this.body.render(matrices, vertices, light, overlay, red, green, blue, alpha);
    }

    /** To where it has its teeth. */
    void mouth(MatrixStack matrices) {
        this.body.rotate(matrices);
        this.head.rotate(matrices);
        matrices.translate(0.0F, 1.0F / 16.0F, -3.4F / 16.0F);
    }

    /** One of its fore feet by itself, to be held before the eyes of whoever is it. */
    static ModelPart paw(ModelPart root, boolean right) {
        return root.getChild("body").getChild(right ? "fore_right" : "fore_left");
    }
}
