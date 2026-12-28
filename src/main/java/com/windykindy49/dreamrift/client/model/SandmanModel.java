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

/**
 * The Sandman: a small stooped man in a long coat, under a wide hat whose point has long since bent over, with a sack of sand on his back
 * and one hand always at the strap of it.
 */
public class SandmanModel extends EntityModel<SandmanEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("sandman"), "main");
    private final ModelPart head, beard, beardTip, point, pointMid, pointTip, body, sack, skirtRight, skirtLeft, rightArm, rightFore, leftArm, leftFore, rightLeg, leftLeg;

    public SandmanModel(ModelPart root) {
        this.head = root.getChild("head");
        this.beard = this.head.getChild("beard");
        this.beardTip = this.beard.getChild("beard_tip");
        this.point = this.head.getChild("point");
        this.pointMid = this.point.getChild("point_mid");
        this.pointTip = this.pointMid.getChild("point_tip");
        this.body = root.getChild("body");
        this.sack = this.body.getChild("sack");
        this.skirtRight = this.body.getChild("skirt_right");
        this.skirtLeft = this.body.getChild("skirt_left");
        this.rightArm = root.getChild("right_arm");
        this.rightFore = this.rightArm.getChild("fore");
        this.leftArm = root.getChild("left_arm");
        this.leftFore = this.leftArm.getChild("fore");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        // the head with its nose; the brim and the crown of the hat, and the point of it in three links, each bent a little further than the last
        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(28, 0).cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F).uv(16, 27).cuboid(-1.0F, -4.0F, -6.0F, 2.0F, 3.0F, 2.0F)
            .uv(60, 0).cuboid(-7.0F, -9.0F, -7.0F, 14.0F, 1.0F, 14.0F).uv(28, 16).cuboid(-3.5F, -11.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(0.0F, 2.0F, -1.0F));
        head.addChild("point", ModelPartBuilder.create().uv(96, 28).cuboid(-2.5F, -3.0F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.of(0.0F, -11.0F, 0.4F, -0.22F, 0.0F, 0.10F))
            .addChild("point_mid", ModelPartBuilder.create().uv(116, 34).cuboid(-1.5F, -3.0F, -1.5F, 3.0F, 3.0F, 3.0F), ModelTransform.of(0.0F, -2.5F, 0.4F, -0.5F, 0.0F, 0.12F))
            .addChild("point_tip", ModelPartBuilder.create().uv(76, 30).cuboid(-1.0F, -2.0F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, -2.5F, 0.2F, -0.6F, 0.0F, 0.0F));
        head.addChild("beard", ModelPartBuilder.create().uv(34, 35).cuboid(-3.5F, 0.0F, -1.3F, 7.0F, 4.0F, 3.0F), ModelTransform.pivot(0.0F, -2.0F, -4.2F))
            .addChild("beard_tip", ModelPartBuilder.create().uv(116, 28).cuboid(-2.0F, 0.0F, -1.1F, 4.0F, 4.0F, 2.0F), ModelTransform.pivot(0.0F, 3.4F, 0.2F));
        // the coat, its collar, the two straps of the sack over the shoulders, the pouch he throws from
        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, 0.0F, -3.0F, 8.0F, 11.0F, 6.0F).uv(26, 26).cuboid(-4.5F, -0.7F, -3.5F, 9.0F, 2.0F, 7.0F)
            .uv(58, 30).cuboid(-3.6F, -1.1F, -3.7F, 2.0F, 1.0F, 7.0F).uv(118, 10).cuboid(-3.55F, -0.9F, -3.9F, 2.0F, 8.0F, 1.0F)
            .uv(58, 30).cuboid(1.6F, -1.1F, -3.7F, 2.0F, 1.0F, 7.0F).uv(118, 10).cuboid(1.55F, -0.9F, -3.9F, 2.0F, 8.0F, 1.0F)
            .uv(118, 19).cuboid(0.6F, 8.6F, -4.8F, 3.0F, 4.0F, 2.0F), ModelTransform.of(0.0F, 2.0F, 0.0F, 0.18F, 0.0F, 0.0F));
        body.addChild("skirt_right", ModelPartBuilder.create().uv(60, 15).cuboid(-5.0F, 0.0F, -3.5F, 5.0F, 8.0F, 7.0F), ModelTransform.of(0.0F, 10.0F, 0.0F, -0.18F, 0.0F, 0.04F));
        body.addChild("skirt_left", ModelPartBuilder.create().uv(60, 15).mirrored().cuboid(0.0F, 0.0F, -3.5F, 5.0F, 8.0F, 7.0F), ModelTransform.of(0.0F, 10.0F, 0.0F, -0.18F, 0.0F, -0.04F));
        // the sack: heavy at the bottom, gathered at the neck, its mouth standing open above the cord
        body.addChild("sack", ModelPartBuilder.create().uv(0, 17).cuboid(-3.5F, 0.0F, -0.4F, 7.0F, 5.0F, 5.0F).uv(84, 15).cuboid(-5.0F, 4.0F, -0.8F, 10.0F, 6.0F, 7.0F)
            .uv(76, 37).cuboid(-2.0F, -1.8F, 0.6F, 4.0F, 2.0F, 3.0F).uv(96, 36).cuboid(-3.0F, -3.6F, 0.1F, 6.0F, 2.0F, 4.0F), ModelTransform.of(0.0F, 1.0F, 3.0F, 0.06F, 0.0F, 0.0F));
        root.addChild("right_arm", ModelPartBuilder.create().uv(84, 28).cuboid(-1.5F, -1.2F, -1.5F, 3.0F, 6.0F, 3.0F), ModelTransform.pivot(-5.5F, 3.2F, 0.0F))
            .addChild("fore", fore(false), ModelTransform.pivot(0.0F, 4.0F, 0.0F));
        root.addChild("left_arm", ModelPartBuilder.create().uv(84, 28).mirrored().cuboid(-1.5F, -1.2F, -1.5F, 3.0F, 6.0F, 3.0F), ModelTransform.pivot(5.5F, 3.2F, 0.0F))
            .addChild("fore", fore(true), ModelTransform.pivot(0.0F, 4.0F, 0.0F));
        root.addChild("right_leg", leg(false), ModelTransform.pivot(-2.0F, 15.0F, 1.5F));
        root.addChild("left_leg", leg(true), ModelTransform.pivot(2.0F, 15.0F, 1.5F));
        return TexturedModelData.of(data, 128, 64);
    }

    /** From the elbow down: a wide sleeve and a hand. */
    private static ModelPartBuilder fore(boolean left) {
        return ModelPartBuilder.create().mirrored(left).uv(0, 27).cuboid(-2.0F, -0.2F, -2.0F, 4.0F, 5.0F, 4.0F).uv(0, 36).cuboid(-1.5F, 4.3F, -1.5F, 3.0F, 3.0F, 3.0F);
    }

    /** A thin leg in a slipper with a turned-up toe. */
    private static ModelPartBuilder leg(boolean left) {
        return ModelPartBuilder.create().mirrored(left).uv(116, 0).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F).uv(16, 35).cuboid(-2.0F, 6.0F, -3.0F, 4.0F, 3.0F, 5.0F)
            .uv(54, 38).cuboid(-1.0F, 5.4F, -4.6F, 2.0F, 2.0F, 2.0F);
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
        // one hand is at the strap of the sack
        this.rightArm.pitch = 0.22F + breath * 0.02F + Math.abs(step) * 0.05F;
        this.rightArm.yaw = 0.0F;
        this.rightArm.roll = 0.10F;
        this.rightFore.pitch = -2.15F - breath * 0.02F;
        this.rightFore.yaw = -0.50F;
        this.rightFore.roll = 0.0F;
        this.leftArm.yaw = 0.0F;
        this.leftArm.pitch = -swing * 0.9F;
        this.leftArm.roll = -0.08F - breath * 0.02F;
        this.leftFore.pitch = -0.22F - Math.max(0.0F, swing) * 0.5F;
        this.leftFore.yaw = 0.0F;
        // now and then, standing, he strokes his beard
        float stroke = 0.0F, idle = (t * 0.004F + entity.getId() * 0.23F) % 1.0F;
        if (limbDistance < 0.05F && idle < 0.14F && this.handSwingProgress <= 0.0F) {
            stroke = Math.min(1.0F, MathHelper.sin(idle / 0.14F * (float)Math.PI) * 2.0F);
            this.leftArm.pitch = -0.62F * stroke;
            this.leftFore.pitch = MathHelper.lerp(stroke, this.leftFore.pitch, -1.32F + MathHelper.sin(t * 0.35F) * 0.14F);
            this.leftFore.yaw = 0.9F * stroke;
            this.head.pitch += 0.08F * stroke;
        }
        float cast = this.handSwingProgress;
        if (cast > 0.0F) {
            // the free hand goes into the pouch and comes out and up: a handful of sand thrown wide
            float s = MathHelper.sin(MathHelper.sqrt(cast) * (float)Math.PI);
            this.leftArm.pitch = -0.2F - s * 1.5F;
            this.leftArm.yaw = 0.3F - cast * 0.9F;
            this.leftArm.roll = -0.1F - s * 0.3F;
            this.leftFore.pitch = -1.3F + s * 1.0F;
            this.leftFore.yaw = 0.7F * (1.0F - s);
            this.body.yaw = (cast - 0.5F) * -0.3F;
        } else {
            this.body.yaw = 0.0F;
        }
        this.sack.pitch = 0.06F + Math.abs(swing) * 0.12F + breath * 0.012F;
        this.sack.roll = swing * 0.08F - this.body.roll * 0.5F;
        // the skirts of the coat hang plumb, and each goes a little after the leg under it
        this.skirtRight.pitch = -this.body.pitch + this.rightLeg.pitch * 0.55F;
        this.skirtLeft.pitch = -this.body.pitch + this.leftLeg.pitch * 0.55F;
        this.skirtRight.roll = 0.04F - this.body.roll;
        this.skirtLeft.roll = -0.04F - this.body.roll;
        // the beard keeps to his chest when he looks up or down, and lifts a little under his hand
        this.beard.pitch = -this.head.pitch * 0.55F + 0.04F - stroke * 0.10F;
        this.beard.yaw = -this.head.yaw * 0.12F;
        this.beardTip.pitch = 0.10F + breath * 0.03F + Math.abs(step) * 0.06F - stroke * (0.25F + MathHelper.sin(t * 0.35F) * 0.12F);
        this.beardTip.roll = -this.head.roll * 1.5F;
        // the bent point of the hat nods after the head, each link of it later than the one before
        float nod = MathHelper.sin(t * 0.08F - 0.8F) * 0.04F, late = MathHelper.sin(t * 0.08F - 1.7F) * 0.07F;
        this.point.pitch = -0.22F + nod - Math.abs(step) * 0.08F;
        this.point.roll = 0.10F - step * 0.08F;
        this.pointMid.pitch = -0.50F + nod - Math.abs(step) * 0.12F;
        this.pointMid.roll = 0.12F - step * 0.12F;
        this.pointTip.pitch = -0.60F + late - Math.abs(step) * 0.2F;
        this.pointTip.roll = -step * 0.2F;
        this.sack.visible = !entity.without;
        if (entity.naps()) {
            // for once it is he who sleeps: his legs before him, his beard on his chest, his hands in his lap
            float deep = MathHelper.sin(t * 0.055F);
            this.rightLeg.pitch = -1.46F;
            this.leftLeg.pitch = -1.46F;
            this.body.pitch = (entity.without ? 0.42F : 0.06F) + deep * 0.015F;
            this.body.roll = 0.0F;
            this.head.pitch = (entity.without ? 0.78F : 0.62F) + deep * 0.04F;
            this.head.yaw = 0.0F;
            this.head.roll = 0.10F;
            this.rightArm.pitch = this.leftArm.pitch = -0.42F;
            this.rightArm.roll = 0.05F;
            this.leftArm.roll = -0.05F;
            this.rightFore.pitch = this.leftFore.pitch = -0.72F;
            this.rightFore.yaw = -0.42F;
            this.leftFore.yaw = 0.42F;
            this.skirtRight.pitch = this.skirtLeft.pitch = -1.30F;
            this.beard.pitch = -0.30F;
            this.beardTip.pitch = 0.08F + deep * 0.05F;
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
