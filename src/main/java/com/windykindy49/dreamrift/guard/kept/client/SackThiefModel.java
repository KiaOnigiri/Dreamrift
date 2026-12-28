package com.windykindy49.dreamrift.guard.kept.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.guard.kept.SackThiefEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

/** The one with the sack: a hood with two eyes and a nose in it, short legs, and on its back a sack that is flat when it comes and larger than itself when it goes. */
final class SackThiefModel extends SinglePartEntityModel<SackThiefEntity> {
    static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("sack_thief"), "main");
    private final ModelPart root, body, head, rightArm, leftArm, rightLeg, leftLeg, empty, full;
    private float sunk;

    SackThiefModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.rightArm = this.body.getChild("arm_right");
        this.leftArm = this.body.getChild("arm_left");
        this.rightLeg = root.getChild("leg_right");
        this.leftLeg = root.getChild("leg_left");
        this.empty = this.body.getChild("empty");
        this.full = this.body.getChild("full");
    }

    static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -8.0F, -2.0F, 8.0F, 8.0F, 5.0F).uv(26, 0).cuboid(-5.0F, -2.0F, -3.0F, 10.0F, 3.0F, 7.0F), ModelTransform.pivot(0.0F, 20.0F, 0.0F));
        body.addChild("head", ModelPartBuilder.create().uv(26, 10).cuboid(-4.0F, -8.0F, -5.0F, 8.0F, 8.0F, 8.0F).uv(0, 13).cuboid(-2.0F, -9.0F, 0.0F, 4.0F, 5.0F, 5.0F).uv(18, 13).cuboid(-1.0F, -4.0F, -7.0F, 2.0F, 3.0F, 2.0F), ModelTransform.pivot(0.0F, -8.0F, 0.0F));
        // what it carries its sack with, and what it takes hold of things with
        body.addChild("arm_left", ModelPartBuilder.create().uv(0, 23).cuboid(0.0F, -1.0F, -1.0F, 3.0F, 8.0F, 3.0F), ModelTransform.pivot(4.0F, -7.0F, 0.0F));
        body.addChild("arm_right", ModelPartBuilder.create().uv(0, 23).mirrored().cuboid(-3.0F, -1.0F, -1.0F, 3.0F, 8.0F, 3.0F).mirrored(false), ModelTransform.pivot(-4.0F, -7.0F, 0.0F));
        root.addChild("leg_left", ModelPartBuilder.create().uv(12, 23).cuboid(-1.0F, 0.0F, -1.0F, 3.0F, 4.0F, 3.0F), ModelTransform.pivot(2.0F, 20.0F, 0.0F));
        root.addChild("leg_right", ModelPartBuilder.create().uv(12, 23).mirrored().cuboid(-2.0F, 0.0F, -1.0F, 3.0F, 4.0F, 3.0F).mirrored(false), ModelTransform.pivot(-2.0F, 20.0F, 0.0F));
        // the sack, while there is nothing in it, and when there is
        body.addChild("empty", ModelPartBuilder.create().uv(24, 26).cuboid(-3.0F, 0.0F, 0.0F, 6.0F, 7.0F, 2.0F), ModelTransform.pivot(0.0F, -7.0F, 3.0F));
        body.addChild("full", ModelPartBuilder.create().uv(0, 35).cuboid(-5.0F, 0.0F, 0.0F, 10.0F, 9.0F, 8.0F).uv(40, 26).cuboid(-2.0F, -3.0F, 1.0F, 4.0F, 3.0F, 4.0F), ModelTransform.pivot(0.03F, -8.0F, 3.0F));
        return TexturedModelData.of(data, 64, 64);
    }

    @Override
    public ModelPart getPart() {
        return this.root;
    }

    @Override
    public void setAngles(SackThiefEntity e, float limbAngle, float limbDistance, float t, float headYaw, float headPitch) {
        float delta = t - (int)t, load = MathHelper.lerp(delta, e.wasFull, e.full), walk = Math.min(1.0F, limbDistance * 1.6F);
        this.sunk = e.sunk(delta);
        float step = MathHelper.cos(limbAngle * 1.1F), swing = step * 1.1F * walk;
        // it steals along bent; with the sack on its back it is bent under that
        this.body.pitch = 0.10F + 0.12F * walk + 0.14F * load;
        this.body.roll = MathHelper.sin(limbAngle * 1.1F) * 0.06F * walk;
        this.body.pivotY = 20.0F - Math.abs(MathHelper.sin(limbAngle * 1.1F)) * 0.8F * walk;
        this.head.yaw = headYaw * MathHelper.RADIANS_PER_DEGREE;
        this.head.pitch = headPitch * MathHelper.RADIANS_PER_DEGREE - this.body.pitch * 0.8F;
        // whoever steals looks about
        this.head.yaw += (1.0F - walk) * 0.25F * MathHelper.clamp(MathHelper.sin(t * 0.09F + e.getId()) * 3.0F, -1.0F, 1.0F);
        this.rightLeg.pitch = swing;
        this.leftLeg.pitch = -swing;
        this.leftArm.pitch = MathHelper.lerp(load, swing * 0.8F, 0.35F + swing * 0.4F);
        this.leftArm.roll = -0.08F;
        // the right hand holds the sack by its neck over the shoulder
        this.rightArm.pitch = MathHelper.lerp(load, -swing * 0.8F, -2.95F);
        this.rightArm.roll = MathHelper.lerp(load, 0.08F, 0.22F);
        this.rightArm.yaw = 0.0F;
        this.leftArm.yaw = 0.0F;
        if (e.hands() == 2 && load < 0.5F) {
            // it breaks something off: both hands, up and down, and the head goes with them
            float blow = MathHelper.sin(t * 0.55F + e.getId());
            this.rightArm.pitch = -1.45F - 0.75F * blow;
            this.leftArm.pitch = -1.45F - 0.75F * blow;
            this.rightArm.yaw = -0.30F;
            this.leftArm.yaw = 0.30F;
            this.body.pitch = 0.32F - 0.16F * blow;
            this.head.pitch = -0.10F + 0.12F * blow;
        }
        this.empty.visible = load < 0.5F;
        this.full.visible = !this.empty.visible;
        this.empty.pitch = 0.12F * walk + 0.05F * MathHelper.sin(t * 0.1F);
        this.full.pitch = -0.05F + 0.09F * MathHelper.sin(limbAngle * 2.2F) * walk;
        this.full.roll = 0.06F * step * walk;
        // (it swells as it is filled)
        this.full.xScale = this.full.yScale = this.full.zScale = 0.6F + 0.4F * load;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
        // (in a wall it is a shade, and only what shines of it is what it was: that is drawn by a light of its own)
        float dark = light == 0xF000F0 ? 1.0F : 1.0F - 0.75F * this.sunk;
        super.render(matrices, vertices, light, overlay, red * dark, green * dark, blue * dark, alpha);
    }
}
