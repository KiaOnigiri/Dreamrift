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

/**
 * A drowser: a small heaped cloud with a sleeping face. The middle of it is thick; round the lesser puffs lies a thin mist, and under them hangs a
 * clear drop of cloud with the light in it, that melts away downwards.
 */
public class DrowserModel extends EntityModel<DrowserEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("drowser"), "main");
    private final ModelPart root;
    private final ModelPart puffLeft, puffRight, puffTop, puffBrow, puffEar, puffBack, puffHeel, tail, tailMid, tailTip, light;

    public DrowserModel(ModelPart root) {
        super(RenderLayer::getEntityTranslucent);
        this.root = root.getChild("root");
        this.puffLeft = this.root.getChild("puff_left");
        this.puffRight = this.root.getChild("puff_right");
        this.puffTop = this.root.getChild("puff_top");
        this.puffBrow = this.root.getChild("puff_brow");
        this.puffEar = this.root.getChild("puff_ear");
        this.puffBack = this.root.getChild("puff_back");
        this.puffHeel = this.root.getChild("puff_heel");
        this.tail = this.root.getChild("tail");
        this.light = this.tail.getChild("light");
        this.tailMid = this.tail.getChild("tail_mid");
        this.tailTip = this.tailMid.getChild("tail_tip");
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot().addChild("root", ModelPartBuilder.create().uv(0, 0).cuboid(-6.0F, -4.0F, -5.0F, 12.0F, 8.0F, 9.0F), ModelTransform.pivot(0.0F, 12.0F, 0.0F));
        // the puffs heaped about the face, no two of a size; three of them hide its corners. The last box of a puff is the mist round it
        root.addChild("puff_top", ModelPartBuilder.create().uv(100, 14).cuboid(-4.0F, -3.0F, -3.0F, 7.0F, 5.0F, 6.0F).uv(70, 0).cuboid(-5.0F, -4.0F, -4.0F, 9.0F, 6.0F, 8.0F), ModelTransform.pivot(-0.5F, -5.0F, 0.5F));
        root.addChild("puff_brow", ModelPartBuilder.create().uv(22, 17).cuboid(-2.5F, -2.5F, -2.5F, 5.0F, 4.0F, 5.0F), ModelTransform.pivot(4.0F, -4.0F, -3.0F));
        root.addChild("puff_ear", ModelPartBuilder.create().uv(0, 28).cuboid(-2.0F, -1.5F, -2.0F, 4.0F, 4.0F, 5.0F), ModelTransform.pivot(-4.7F, -4.0F, -2.2F));
        root.addChild("puff_left", ModelPartBuilder.create().uv(0, 17).cuboid(-2.0F, -2.5F, -3.0F, 5.0F, 5.0F, 6.0F).uv(42, 0).cuboid(-2.0F, -3.5F, -4.0F, 6.0F, 7.0F, 8.0F), ModelTransform.pivot(6.0F, 1.0F, 0.3F));
        root.addChild("puff_right", ModelPartBuilder.create().uv(22, 26).cuboid(-3.0F, -1.5F, -2.5F, 6.0F, 4.0F, 5.0F).uv(42, 15).cuboid(-4.0F, -2.5F, -1.5F, 8.0F, 6.0F, 5.0F), ModelTransform.pivot(-6.4F, 3.4F, -3.0F));
        root.addChild("puff_back", ModelPartBuilder.create().uv(104, 0).cuboid(-4.5F, -3.5F, -2.0F, 8.0F, 7.0F, 4.0F).uv(70, 14).cuboid(-5.5F, -4.3F, -2.0F, 10.0F, 9.0F, 5.0F), ModelTransform.pivot(0.0F, 0.0F, 4.5F));
        root.addChild("puff_heel", ModelPartBuilder.create().uv(64, 28).cuboid(-2.0F, -1.5F, -2.0F, 4.0F, 4.0F, 5.0F), ModelTransform.pivot(-5.2F, 0.6F, 3.0F));
        ModelPartData tail = root.addChild("tail", ModelPartBuilder.create().uv(100, 25).cuboid(-4.0F, -1.0F, -3.0F, 8.0F, 4.0F, 6.0F), ModelTransform.pivot(0.0F, 4.0F, 0.0F));
        tail.addChild("light", ModelPartBuilder.create().uv(82, 28).cuboid(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F), ModelTransform.pivot(0.0F, 1.2F, 0.0F));
        ModelPartData tailMid = tail.addChild("tail_mid", ModelPartBuilder.create().uv(44, 26).cuboid(-2.5F, -1.0F, -2.5F, 5.0F, 4.0F, 5.0F), ModelTransform.pivot(0.0F, 3.0F, 0.0F));
        tailMid.addChild("tail_tip", ModelPartBuilder.create().uv(82, 34).cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 3.0F, 3.0F), ModelTransform.pivot(0.0F, 3.0F, 0.0F));
        return TexturedModelData.of(data, 128, 64);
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
        float out = roused ? 0.9F : 0.0F;
        float shiver = roused ? MathHelper.sin(animationProgress * 1.9F) * 0.35F : 0.0F;
        this.puffLeft.pivotX = 6.0F + MathHelper.sin(t) * 0.7F + out + shiver;
        this.puffLeft.pivotY = 1.0F + MathHelper.cos(t * 1.7F) * 0.7F;
        this.puffRight.pivotX = -6.4F - MathHelper.sin(t + 1.0F) * 0.6F - out + shiver;
        this.puffRight.pivotY = 3.4F + MathHelper.cos(t * 1.4F + 2.0F) * 0.6F;
        this.puffTop.pivotY = -5.0F + MathHelper.sin(t * 1.9F) * 0.6F - out * 0.6F;
        this.puffBrow.pivotY = -4.0F + MathHelper.sin(t * 1.9F - 1.1F) * 0.4F - out * 0.4F;
        this.puffEar.pivotY = -4.0F + MathHelper.sin(t * 1.9F - 2.0F) * 0.4F - out * 0.5F;
        this.puffBack.pivotZ = 4.5F + MathHelper.sin(t * 1.2F + 0.5F) * 0.5F + out * 0.7F;
        this.puffHeel.pivotX = -5.2F - MathHelper.sin(t * 1.2F + 1.7F) * 0.5F - out * 0.6F;
        this.puffLeft.roll = MathHelper.sin(t * 0.7F) * 0.10F;
        this.puffRight.roll = -MathHelper.sin(t * 0.7F + 0.6F) * 0.08F;
        this.puffTop.yaw = MathHelper.sin(t * 0.33F) * 0.16F;                       // the heap on its head turns a little to and fro
        this.puffTop.roll = MathHelper.sin(t * 0.5F + 1.0F) * 0.05F;
        // the drop under it trails behind when it goes, and sways when it hangs still; each lower piece follows the one above
        this.tail.roll = MathHelper.sin(t * 1.1F) * 0.12F;
        this.tail.pitch = MathHelper.cos(t * 0.9F) * 0.10F + going * 0.45F;
        this.tailMid.roll = MathHelper.sin(t * 1.1F - 0.8F) * 0.22F;
        this.tailMid.pitch = going * 0.45F + MathHelper.sin(t * 0.9F + 0.7F) * 0.14F;
        this.tailTip.roll = MathHelper.sin(t * 1.1F - 1.6F) * 0.32F;
        this.tailTip.pitch = going * 0.4F + MathHelper.sin(t * 1.3F) * 0.18F;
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
