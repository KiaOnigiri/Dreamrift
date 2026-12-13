package com.windykindy49.dreamrift.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.entity.SleeplessEntity;
import net.minecraft.client.model.Dilation;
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

public class SleeplessModel extends EntityModel<SleeplessEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("sleepless"), "main");
    private final ModelPart head, body, rightArm, leftArm, rightLeg, leftLeg;

    public SleeplessModel(ModelPart root) {
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
            .uv(32, 0).cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new Dilation(0.5F)), ModelTransform.pivot(0.0F, -3.0F, 0.0F));
        root.addChild("body", ModelPartBuilder.create().uv(0, 16).cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 13.0F, 4.0F), ModelTransform.pivot(0.0F, -3.0F, 0.0F));
        root.addChild("right_arm", ModelPartBuilder.create().uv(24, 16).cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 15.0F, 3.0F), ModelTransform.pivot(-5.5F, -2.0F, 0.0F));
        root.addChild("left_arm", ModelPartBuilder.create().uv(36, 16).cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 15.0F, 3.0F), ModelTransform.pivot(5.5F, -2.0F, 0.0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(0, 33).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F), ModelTransform.pivot(-2.0F, 10.0F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(12, 33).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F), ModelTransform.pivot(2.0F, 10.0F, 0.0F));
        return TexturedModelData.of(data, 64, 64);
    }

    @Override
    public void setAngles(SleeplessEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        float t = animationProgress;
        float walk = Math.min(1.0F, limbDistance * 2.0F);
        // it is always on the edge of sleep: the head sinks by little and little, and then it starts awake
        float phase = (t * 0.018F + entity.getId() * 0.37F) % 1.0F;
        float sink = phase < 0.88F ? phase / 0.88F : 1.0F - (phase - 0.88F) / 0.12F;
        sink = sink * sink * (entity.isAttacking() ? 0.25F : 1.0F);
        float start = phase >= 0.88F ? MathHelper.sin((phase - 0.88F) / 0.12F * (float)Math.PI) : 0.0F;
        this.head.yaw = headYaw * 0.017453292F;
        this.head.pitch = headPitch * 0.017453292F + 0.12F + sink * 0.38F - start * 0.22F;
        // and it never quite holds its head still
        this.head.roll = MathHelper.sin(t * 0.11F) * 0.12F + MathHelper.sin(t * 1.7F) * 0.015F + sink * 0.1F;
        this.body.pitch = 0.1F + sink * 0.08F + walk * 0.1F;
        // it walks as one walks who has not slept: each step is a small fall, caught
        float step = MathHelper.sin(limbAngle * 0.6662F);
        this.body.roll = step * 0.07F * walk;
        float swing = MathHelper.cos(limbAngle * 0.6662F) * 0.9F * limbDistance;
        this.rightLeg.pitch = swing;
        this.leftLeg.pitch = -swing;
        this.rightLeg.roll = 0.03F;
        this.leftLeg.roll = -0.03F;
        float tremor = MathHelper.sin(t * 2.3F) * 0.02F;
        float reach = entity.isAttacking() ? -1.35F : -0.25F - sink * 0.12F;
        this.rightArm.pitch = reach - swing * 0.4F + MathHelper.sin(t * 0.09F) * 0.05F + tremor;
        this.leftArm.pitch = reach + swing * 0.4F - MathHelper.sin(t * 0.09F) * 0.05F - tremor;
        this.rightArm.roll = 0.08F + this.body.roll * 0.5F + (entity.isAttacking() ? MathHelper.sin(t * 0.6F) * 0.10F : 0.0F);
        this.leftArm.roll = -0.08F + this.body.roll * 0.5F - (entity.isAttacking() ? MathHelper.sin(t * 0.6F + 1.0F) * 0.10F : 0.0F);
        this.rightArm.yaw = start * 0.2F;
        this.leftArm.yaw = -start * 0.2F;
        float strike = this.handSwingProgress;
        if (strike > 0.0F) {
            this.rightArm.pitch -= MathHelper.sin(strike * (float)Math.PI) * 1.4F;
            this.leftArm.pitch -= MathHelper.sin(strike * (float)Math.PI) * 1.1F;
            this.body.pitch += MathHelper.sin(strike * (float)Math.PI) * 0.18F;
        }
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
        this.head.render(matrices, vertices, light, overlay, red, green, blue, alpha);
        this.body.render(matrices, vertices, light, overlay, red, green, blue, alpha);
        this.rightArm.render(matrices, vertices, light, overlay, red, green, blue, alpha);
        this.leftArm.render(matrices, vertices, light, overlay, red, green, blue, alpha);
        this.rightLeg.render(matrices, vertices, light, overlay, red, green, blue, alpha);
        this.leftLeg.render(matrices, vertices, light, overlay, red, green, blue, alpha);
    }
}
