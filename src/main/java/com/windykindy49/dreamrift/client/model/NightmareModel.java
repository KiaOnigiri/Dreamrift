package com.windykindy49.dreamrift.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.entity.NightmareEntity;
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

/** The nightmare: nearly three blocks of it, stooped, with a long jaw, a crown of branches, arms that reach the ground and a torn cloak. */
public class NightmareModel extends EntityModel<NightmareEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("nightmare"), "main");
    private final ModelPart head, jaw, body, cloak, rightArm, leftArm, rightLeg, leftLeg;

    public NightmareModel(ModelPart root) {
        this.head = root.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.body = root.getChild("body");
        this.cloak = this.body.getChild("cloak");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -9.0F, -4.5F, 8.0F, 9.0F, 8.0F), ModelTransform.pivot(0.0F, -6.0F, -2.0F));
        head.addChild("jaw", ModelPartBuilder.create().uv(44, 0).cuboid(-3.0F, 0.0F, -6.0F, 6.0F, 3.0F, 6.0F), ModelTransform.pivot(0.0F, -1.0F, 1.5F));
        head.addChild("right_horn", ModelPartBuilder.create().uv(32, 0).cuboid(-0.5F, -9.0F, -0.5F, 1.0F, 9.0F, 1.0F).uv(36, 0).cuboid(-0.5F, -6.0F, -3.5F, 1.0F, 1.0F, 3.0F),
            ModelTransform.of(-3.0F, -8.5F, 0.0F, -0.2F, 0.0F, -0.45F));
        head.addChild("left_horn", ModelPartBuilder.create().uv(32, 0).mirrored().cuboid(-0.5F, -9.0F, -0.5F, 1.0F, 9.0F, 1.0F).uv(36, 0).mirrored().cuboid(-0.5F, -6.0F, -3.5F, 1.0F, 1.0F, 3.0F),
            ModelTransform.of(3.0F, -8.5F, 0.0F, -0.2F, 0.0F, 0.45F));
        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(0, 17).cuboid(-5.0F, 0.0F, -2.5F, 10.0F, 14.0F, 5.0F), ModelTransform.pivot(0.0F, -6.0F, 0.0F));
        body.addChild("cloak", ModelPartBuilder.create().uv(30, 17).cuboid(-6.0F, 0.0F, 0.0F, 12.0F, 24.0F, 1.0F, new Dilation(0.1F)), ModelTransform.of(0.0F, 0.5F, 2.6F, 0.12F, 0.0F, 0.0F));
        root.addChild("right_arm", ModelPartBuilder.create().uv(0, 42).cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 24.0F, 3.0F).uv(48, 42).cuboid(-1.5F, 23.0F, -2.5F, 1.0F, 4.0F, 1.0F)
            .uv(48, 42).cuboid(0.5F, 23.0F, -2.5F, 1.0F, 4.0F, 1.0F).uv(48, 42).cuboid(-0.5F, 23.0F, 0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.pivot(-6.5F, -5.0F, 0.0F));
        root.addChild("left_arm", ModelPartBuilder.create().uv(12, 42).cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 24.0F, 3.0F).uv(48, 42).cuboid(-1.5F, 23.0F, -2.5F, 1.0F, 4.0F, 1.0F)
            .uv(48, 42).cuboid(0.5F, 23.0F, -2.5F, 1.0F, 4.0F, 1.0F).uv(48, 42).cuboid(-0.5F, 23.0F, 0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.pivot(6.5F, -5.0F, 0.0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(24, 42).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 16.0F, 3.0F), ModelTransform.pivot(-2.5F, 8.0F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(36, 42).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 16.0F, 3.0F), ModelTransform.pivot(2.5F, 8.0F, 0.0F));
        return TexturedModelData.of(data, 96, 96);
    }

    @Override
    public void setAngles(NightmareEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        this.pose(entity.isHeld(), entity.getMode(), limbAngle, limbDistance, animationProgress, headYaw, headPitch);
    }

    /** Poses it without a nightmare to ask: whether a look holds it still, what it is about, how it walks. */
    public void pose(boolean held, int mode, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        float t = animationProgress;
        // held by a look it does not move at all, only trembles, and its teeth chatter
        float tremble = held ? MathHelper.sin(t * 2.9F) * 0.02F : 0.0F;
        float breath = held ? 0.0F : MathHelper.sin(t * 0.06F);
        float run = Math.min(1.0F, limbDistance * 2.0F);
        boolean hunting = mode == NightmareEntity.CHASE || mode == NightmareEntity.MIRE;
        this.head.yaw = headYaw * 0.017453292F;
        this.head.pitch = headPitch * 0.017453292F + 0.35F + breath * 0.03F;
        // the head lolls from side to side, and now and then snaps over as a bird's does
        float cock = held ? 0.0F : MathHelper.sin(t * 0.045F) * 0.22F;
        float snap = (t * 0.011F) % 1.0F;
        if (!held && snap > 0.9F) {
            cock += MathHelper.sin((snap - 0.9F) * 10.0F * (float)Math.PI) * 0.35F;
        }
        this.head.roll = cock + tremble;
        this.jaw.pitch = held ? 0.42F + MathHelper.sin(t * 3.7F) * 0.10F : 0.12F + Math.max(0.0F, MathHelper.sin(t * 0.11F)) * 0.28F + (hunting ? run * 0.3F : 0.0F);
        this.body.pitch = 0.28F + breath * 0.02F + (hunting ? run * 0.18F : 0.0F);
        // it sways over its long legs as it comes
        float step = MathHelper.sin(limbAngle * 0.5F) * run;
        this.body.roll = tremble + step * 0.06F;
        this.body.yaw = step * 0.07F;
        // the cloak streams out behind when it moves, and is never still when it does not
        this.cloak.pitch = 0.12F + limbDistance * 0.5F + breath * 0.04F + MathHelper.sin(t * 0.17F) * 0.035F;
        this.cloak.roll = MathHelper.sin(t * 0.09F) * 0.05F - step * 0.08F;
        this.cloak.yaw = MathHelper.sin(t * 0.07F + 1.0F) * 0.06F;
        float swing = MathHelper.cos(limbAngle * 0.5F) * 0.8F * limbDistance;
        this.rightLeg.pitch = swing;
        this.leftLeg.pitch = -swing;
        this.rightLeg.roll = 0.04F;
        this.leftLeg.roll = -0.04F;
        float reach = hunting ? -0.9F * Math.min(1.0F, limbDistance * 3.0F) - 0.15F : mode == NightmareEntity.SILENCE ? -0.05F : -0.2F;
        // the long arms hang and swing a beat behind the legs; the fingers of each hand open and close
        float lag = MathHelper.cos(limbAngle * 0.5F - 0.6F) * 0.8F * limbDistance;
        this.rightArm.pitch = reach - lag * 0.3F + breath * 0.05F;
        this.leftArm.pitch = reach + lag * 0.3F - breath * 0.05F;
        this.rightArm.yaw = hunting ? MathHelper.sin(t * 0.31F) * 0.12F * run : 0.0F;
        this.leftArm.yaw = hunting ? -MathHelper.sin(t * 0.31F + 1.4F) * 0.12F * run : 0.0F;
        this.rightArm.roll = 0.12F + (mode == NightmareEntity.HEART ? 0.25F + breath * 0.08F : 0.0F) + tremble + this.body.roll * 0.5F;
        this.leftArm.roll = -0.12F - (mode == NightmareEntity.HEART ? 0.25F + breath * 0.08F : 0.0F) - tremble + this.body.roll * 0.5F;
        if (mode == NightmareEntity.SILENCE && !held) {
            // one long finger laid where its lips would be
            this.rightArm.pitch = -2.05F + breath * 0.02F;
            this.rightArm.yaw = -0.42F;
            this.rightArm.roll = -0.1F;
        }
        float strike = this.handSwingProgress;
        if (strike > 0.0F) {
            float s = MathHelper.sin(strike * (float)Math.PI);
            // the arms go back first and then come over
            float back = MathHelper.sin(Math.min(1.0F, strike * 3.0F) * (float)Math.PI) * 0.5F;
            this.rightArm.pitch += back - s * 1.9F;
            this.leftArm.pitch += back * 0.7F - s * 1.4F;
            this.body.pitch += s * 0.25F;
            this.jaw.pitch += s * 0.5F;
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
