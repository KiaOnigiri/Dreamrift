package com.windykindy49.dreamrift.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.entity.DrowserEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

public class DrowserModel extends EntityModel<DrowserEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("drowser"), "main");
    private final ModelPart root;
    private final ModelPart puffLeft, puffRight, puffTop, tail, tailTip, light;

    public DrowserModel(ModelPart root) {
        super(RenderLayer::getEntityTranslucent);
        this.root = root.getChild("root");
        this.puffLeft = this.root.getChild("puff_left");
        this.puffRight = this.root.getChild("puff_right");
        this.puffTop = this.root.getChild("puff_top");
        this.tail = this.root.getChild("tail");
        this.tailTip = this.tail.getChild("tail_tip");
        this.light = this.root.getChild("light");
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot().addChild("root", ModelPartBuilder.create().uv(0, 0).cuboid(-5.0F, -4.0F, -5.0F, 10.0F, 8.0F, 10.0F), ModelTransform.pivot(0.0F, 12.0F, 0.0F));
        root.addChild("light", ModelPartBuilder.create().uv(40, 0).cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F), ModelTransform.NONE);
        root.addChild("puff_left", ModelPartBuilder.create().uv(0, 18).cuboid(-3.0F, -2.5F, -3.0F, 6.0F, 5.0F, 6.0F), ModelTransform.pivot(6.0F, 1.0F, 0.5F));
        root.addChild("puff_right", ModelPartBuilder.create().uv(24, 18).cuboid(-3.0F, -2.5F, -3.0F, 6.0F, 5.0F, 6.0F), ModelTransform.pivot(-6.0F, 0.0F, -0.5F));
        root.addChild("puff_top", ModelPartBuilder.create().uv(0, 29).cuboid(-3.0F, -2.0F, -3.0F, 6.0F, 4.0F, 6.0F), ModelTransform.pivot(0.5F, -5.0F, 1.0F));
        ModelPartData tail = root.addChild("tail", ModelPartBuilder.create().uv(0, 40).cuboid(-3.0F, 0.0F, -3.0F, 6.0F, 5.0F, 6.0F), ModelTransform.pivot(0.0F, 4.0F, 0.0F));
        tail.addChild("tail_tip", ModelPartBuilder.create().uv(24, 40).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 4.0F, 4.0F), ModelTransform.pivot(0.0F, 5.0F, 0.0F));
        return TexturedModelData.of(data, 64, 64);
    }

    @Override
    public void setAngles(DrowserEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        float t = animationProgress * 0.08F;
        boolean roused = entity.isAttacking() || entity.hurtTime > 0;
        float going = Math.min(1.0F, limbDistance * 2.5F);
        // it breathes: the whole cloud swells and settles
        float breath = MathHelper.sin(t * 0.9F);
        float swell = 1.0F + breath * 0.04F;
        this.root.xScale = swell;
        this.root.zScale = swell;
        this.root.yScale = 1.0F - breath * 0.03F;
        this.root.pivotY = 12.0F + MathHelper.sin(t * 1.3F) * 1.2F;
        // roused, the puffs stand out from it and shiver
        float out = roused ? 1.6F : 0.0F;
        float shiver = roused ? MathHelper.sin(animationProgress * 1.9F) * 0.35F : 0.0F;
        this.puffLeft.pivotX = 6.0F + MathHelper.sin(t) * 0.8F + out + shiver;
        this.puffLeft.pivotY = 1.0F + MathHelper.cos(t * 1.7F) * 0.8F;
        this.puffRight.pivotX = -6.0F - MathHelper.sin(t + 1.0F) * 0.8F - out + shiver;
        this.puffRight.pivotY = MathHelper.cos(t * 1.4F + 2.0F) * 0.8F;
        this.puffTop.pivotY = -5.0F + MathHelper.sin(t * 1.9F) * 0.6F - out * 0.6F;
        this.puffLeft.roll = MathHelper.sin(t * 0.7F) * 0.12F;
        this.puffRight.roll = -MathHelper.sin(t * 0.7F + 0.6F) * 0.12F;
        this.puffTop.yaw = t * 0.25F;                                             // the little cloud on its head turns slowly round
        // the tail trails behind it when it goes, and curls under it when it hangs still
        this.tail.roll = MathHelper.sin(t * 1.1F) * 0.25F;
        this.tail.pitch = MathHelper.cos(t * 0.9F) * 0.2F + going * 0.7F;
        this.tailTip.roll = MathHelper.sin(t * 1.1F + 0.8F) * 0.35F;
        this.tailTip.pitch = going * 0.5F + MathHelper.sin(t * 1.3F) * 0.15F;
        float pulse = 1.0F + MathHelper.sin(animationProgress * (roused ? 0.6F : 0.2F)) * (roused ? 0.3F : 0.15F);
        this.light.xScale = pulse;
        this.light.yScale = pulse;
        this.light.zScale = pulse;
        this.root.yaw = headYaw * 0.017453292F * 0.3F;
        this.root.pitch = going * 0.18F + headPitch * 0.017453292F * 0.2F;        // it leans the way it goes
        this.root.roll = MathHelper.sin(t * 0.6F) * 0.05F;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
        this.root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
    }
}
