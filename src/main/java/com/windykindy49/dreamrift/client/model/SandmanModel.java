package com.windykindy49.dreamrift.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.entity.SandmanEntity;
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

/** The Sandman: a small stooped man in a long coat, under a hat with a wide brim and a bent point, with a sack of sand on his back. */
public class SandmanModel extends EntityModel<SandmanEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("sandman"), "main");
    private final ModelPart head, point, body, sack, rightArm, leftArm, rightLeg, leftLeg;

    public SandmanModel(ModelPart root) {
        this.head = root.getChild("head");
        this.point = this.head.getChild("point");
        this.body = root.getChild("body");
        this.sack = this.body.getChild("sack");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F).uv(0, 16).cuboid(-7.0F, -9.0F, -7.0F, 14.0F, 1.0F, 14.0F)
            .uv(32, 0).cuboid(-3.0F, -13.0F, -3.0F, 6.0F, 4.0F, 6.0F).uv(16, 31).cuboid(-3.0F, 0.0F, -4.6F, 6.0F, 4.0F, 1.0F), ModelTransform.pivot(0.0F, 2.0F, -1.0F));
        head.addChild("point", ModelPartBuilder.create().uv(0, 31).cuboid(-2.0F, -3.0F, -2.0F, 4.0F, 3.0F, 4.0F), ModelTransform.of(0.0F, -12.5F, 0.5F, -0.5F, 0.0F, 0.15F));
        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(38, 31).cuboid(-4.0F, 0.0F, -2.5F, 8.0F, 13.0F, 5.0F), ModelTransform.of(0.0F, 2.0F, 0.0F, 0.18F, 0.0F, 0.0F));
        body.addChild("sack", ModelPartBuilder.create().uv(0, 40).cuboid(-4.5F, 0.0F, 0.0F, 9.0F, 10.0F, 6.0F), ModelTransform.of(0.0F, 0.5F, 2.4F, 0.22F, 0.0F, 0.0F));
        root.addChild("right_arm", ModelPartBuilder.create().uv(30, 49).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 11.0F, 3.0F), ModelTransform.pivot(-5.5F, 3.0F, 0.0F));
        root.addChild("left_arm", ModelPartBuilder.create().uv(30, 49).mirrored().cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 11.0F, 3.0F), ModelTransform.pivot(5.5F, 3.0F, 0.0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(42, 49).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F), ModelTransform.pivot(-2.0F, 15.0F, 1.5F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(42, 49).mirrored().cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F), ModelTransform.pivot(2.0F, 15.0F, 1.5F));
        return TexturedModelData.of(data, 64, 64);
    }

    @Override
    public void setAngles(SandmanEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        float t = animationProgress;
        float swing = MathHelper.cos(limbAngle * 0.9F) * limbDistance;
        float step = MathHelper.sin(limbAngle * 0.9F) * Math.min(1.0F, limbDistance * 2.0F);
        float breath = MathHelper.sin(t * 0.08F);
        this.head.yaw = headYaw * 0.017453292F;
        this.head.pitch = headPitch * 0.017453292F + 0.12F + Math.abs(step) * 0.04F;
        this.head.roll = step * 0.04F;
        // an old man's short steps, and the weight of the sack tips him a little at each
        this.rightLeg.pitch = swing * 1.1F;
        this.leftLeg.pitch = -swing * 1.1F;
        this.body.pitch = 0.18F + Math.abs(step) * 0.05F + breath * 0.01F;
        this.body.roll = step * 0.05F;
        // one hand holds the neck of the sack over the shoulder
        this.rightArm.pitch = -2.5F + breath * 0.03F;
        this.rightArm.roll = -0.35F;
        this.leftArm.yaw = 0.0F;
        this.leftArm.pitch = -swing * 0.9F;
        this.leftArm.roll = -0.06F - breath * 0.03F;
        // now and then, standing, he strokes his beard
        float idle = (t * 0.004F + entity.getId() * 0.23F) % 1.0F;
        if (limbDistance < 0.05F && idle < 0.14F && this.handSwingProgress <= 0.0F) {
            float in = MathHelper.sin(idle / 0.14F * (float)Math.PI);
            in = Math.min(1.0F, in * 2.0F);
            this.leftArm.pitch = -1.75F * in + MathHelper.sin(t * 0.35F) * 0.12F * in;
            this.leftArm.yaw = 0.55F * in;
            this.leftArm.roll = -0.06F + 0.25F * in;
            this.head.pitch += 0.08F * in;
        }
        float cast = this.handSwingProgress;
        if (cast > 0.0F) {
            // the free hand goes into the pouch and comes out and up: a handful of sand thrown wide
            float s = MathHelper.sin(MathHelper.sqrt(cast) * (float)Math.PI);
            this.leftArm.pitch = -0.3F - s * 1.9F;
            this.leftArm.yaw = 0.4F - cast * 1.1F;
            this.leftArm.roll = -0.2F - s * 0.3F;
            this.body.yaw = (cast - 0.5F) * -0.3F;
        } else {
            this.body.yaw = 0.0F;
        }
        this.sack.pitch = 0.22F + Math.abs(swing) * 0.2F + breath * 0.02F;
        this.sack.roll = swing * 0.1F - this.body.roll * 0.5F;
        // the bent point of the hat nods after the head
        this.point.pitch = -0.5F + MathHelper.sin(t * 0.08F - 0.8F) * 0.05F - Math.abs(step) * 0.18F;
        this.point.roll = 0.15F - step * 0.2F;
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
