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

/**
 * One of the Sleepless: a bent figure in a heavy hood, and deep in the hood two eyes that have not been shut for years. Its arms hang to its knees,
 * and tangled threads trail after it from its cuffs and its hem.
 */
public class SleeplessModel extends EntityModel<SleeplessEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("sleepless"), "main");
    private final ModelPart body, skirt, head, tip, tipEnd, rightArm, leftArm, rightFore, leftFore, rightHand, leftHand, rightStrands, leftStrands, rightLeg, leftLeg;
    private final ModelPart[] train = new ModelPart[3];
    private float sunk;

    public SleeplessModel(ModelPart root) {
        this.body = root.getChild("body");
        this.skirt = this.body.getChild("skirt");
        this.head = this.body.getChild("head");
        this.tip = this.head.getChild("tip");
        this.tipEnd = this.tip.getChild("tip_end");
        this.rightArm = this.body.getChild("right_arm");
        this.leftArm = this.body.getChild("left_arm");
        this.rightFore = this.rightArm.getChild("fore");
        this.leftFore = this.leftArm.getChild("fore");
        this.rightHand = this.rightFore.getChild("hand");
        this.leftHand = this.leftFore.getChild("hand");
        this.rightStrands = this.rightArm.getChild("strands");
        this.leftStrands = this.leftArm.getChild("strands");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        for (int i = 0; i < 3; i++) {
            this.train[i] = this.skirt.getChild("train" + i);
        }
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData top = data.getRoot();
        ModelPartData body = top.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -14.0F, -2.5F, 8.0F, 15.0F, 5.0F)
            .uv(53, 15).cuboid(-5.5F, -15.0F, -3.5F, 11.0F, 7.0F, 7.0F), ModelTransform.of(0.0F, 13.0F, 0.5F, 0.24F, 0.0F, 0.0F));
        // the skirt of the robe, and the threads that drag behind it
        ModelPartData skirt = body.addChild("skirt", ModelPartBuilder.create().uv(90, 0).cuboid(-4.5F, -1.5F, -3.0F, 9.0F, 9.0F, 6.0F),
            ModelTransform.of(0.0F, -0.5F, 0.0F, -0.24F, 0.0F, 0.0F));
        skirt.addChild("train0", ModelPartBuilder.create().uv(120, 11).cuboid(-1.5F, 0.0F, -0.01F, 3.0F, 11.0F, 0.0F, Figures.FORE).cuboid(-1.5F, 0.0F, 0.01F, 3.0F, 11.0F, 0.0F, Figures.HIND), ModelTransform.of(-2.6F, 6.0F, 2.8F, 1.1F, 0.0F, 0.12F));
        skirt.addChild("train1", ModelPartBuilder.create().uv(120, 11).cuboid(-1.5F, 0.0F, -0.01F, 3.0F, 11.0F, 0.0F, Figures.FORE).cuboid(-1.5F, 0.0F, 0.01F, 3.0F, 11.0F, 0.0F, Figures.HIND), ModelTransform.of(0.4F, 5.6F, 2.9F, 1.2F, 0.0F, -0.04F));
        skirt.addChild("train2", ModelPartBuilder.create().uv(120, 11).cuboid(-1.5F, 0.0F, -0.01F, 3.0F, 11.0F, 0.0F, Figures.FORE).cuboid(-1.5F, 0.0F, 0.01F, 3.0F, 11.0F, 0.0F, Figures.HIND), ModelTransform.of(3.0F, 6.0F, 2.8F, 1.1F, 0.0F, -0.16F));
        // the face lies deep in the hood: between them a hollow that is painted dark
        ModelPartData head = body.addChild("head", ModelPartBuilder.create().uv(21, 17).cuboid(-3.5F, -7.0F, -3.5F, 7.0F, 7.0F, 5.0F)
            .uv(26, 0).cuboid(-4.5F, -8.0F, -5.0F, 9.0F, 9.0F, 8.0F).uv(60, 0).cuboid(-4.0F, -7.5F, -4.6F, 8.0F, 8.0F, 7.0F, new Dilation(-0.1F))
            .uv(99, 27).cuboid(-3.5F, -9.4F, -3.6F, 7.0F, 2.0F, 6.0F), ModelTransform.of(0.0F, -14.0F, -2.2F, -0.12F, 0.0F, 0.0F));
        ModelPartData tip = head.addChild("tip", ModelPartBuilder.create().uv(0, 20).cuboid(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 5.0F), ModelTransform.of(0.0F, -7.6F, 2.2F, -0.55F, 0.0F, 0.0F));
        tip.addChild("tip_end", ModelPartBuilder.create().uv(52, 0).cuboid(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 5.0F), ModelTransform.of(0.0F, 0.4F, 4.4F, -0.65F, 0.0F, 0.0F));
        ModelPartData rightArm = body.addChild("right_arm", ModelPartBuilder.create().uv(89, 15).cuboid(-2.0F, -1.5F, -2.0F, 4.0F, 9.0F, 4.0F),
            ModelTransform.of(-5.0F, -12.6F, -0.5F, -0.4F, 0.0F, 0.08F));
        ModelPartData fore = rightArm.addChild("fore", ModelPartBuilder.create().uv(120, 0).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F),
            ModelTransform.of(0.0F, 6.4F, 0.0F, -0.35F, 0.0F, 0.0F));
        fore.addChild("hand", ModelPartBuilder.create().uv(83, 0).cuboid(-1.5F, 0.0F, -1.2F, 3.0F, 2.0F, 2.0F).uv(0, 0).cuboid(-1.5F, 1.6F, -1.5F, 1.0F, 4.0F, 1.0F)
            .uv(0, 0).cuboid(0.5F, 1.6F, -1.5F, 1.0F, 4.0F, 1.0F).uv(21, 0).cuboid(-0.5F, 1.6F, 0.0F, 1.0F, 4.0F, 1.0F), ModelTransform.of(0.0F, 8.4F, 0.0F, 0.15F, 0.0F, 0.0F));
        rightArm.addChild("strands", ModelPartBuilder.create().uv(45, 17).cuboid(-2.0F, 0.0F, -0.01F, 4.0F, 9.0F, 0.0F, Figures.FORE).cuboid(-2.0F, 0.0F, 0.01F, 4.0F, 9.0F, 0.0F, Figures.HIND), ModelTransform.pivot(0.0F, 6.8F, 1.6F));
        ModelPartData leftArm = body.addChild("left_arm", ModelPartBuilder.create().uv(89, 15).mirrored().cuboid(-2.0F, -1.5F, -2.0F, 4.0F, 9.0F, 4.0F),
            ModelTransform.of(5.0F, -12.6F, -0.5F, -0.4F, 0.0F, -0.08F));
        ModelPartData leftArmFore = leftArm.addChild("fore", ModelPartBuilder.create().uv(120, 0).mirrored().cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F),
            ModelTransform.of(0.0F, 6.4F, 0.0F, -0.35F, 0.0F, 0.0F));
        leftArmFore.addChild("hand", ModelPartBuilder.create().uv(83, 0).mirrored().cuboid(-1.5F, 0.0F, -1.2F, 3.0F, 2.0F, 2.0F)
            .uv(0, 0).cuboid(-1.5F, 1.6F, -1.5F, 1.0F, 4.0F, 1.0F).uv(0, 0).cuboid(0.5F, 1.6F, -1.5F, 1.0F, 4.0F, 1.0F).uv(21, 0).cuboid(-0.5F, 1.6F, 0.0F, 1.0F, 4.0F, 1.0F),
            ModelTransform.of(0.0F, 8.4F, 0.0F, 0.15F, 0.0F, 0.0F));
        leftArm.addChild("strands", ModelPartBuilder.create().uv(45, 17).mirrored().cuboid(-2.0F, 0.0F, -0.01F, 4.0F, 9.0F, 0.0F, Figures.FORE).cuboid(-2.0F, 0.0F, 0.01F, 4.0F, 9.0F, 0.0F, Figures.HIND), ModelTransform.pivot(0.0F, 6.8F, 1.6F));
        top.addChild("right_leg", ModelPartBuilder.create().uv(105, 15).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F).uv(41, 26).cuboid(-1.5F, 9.0F, -2.8F, 3.0F, 2.0F, 4.0F),
            ModelTransform.pivot(-2.1F, 13.0F, 0.5F));
        top.addChild("left_leg", ModelPartBuilder.create().uv(105, 15).mirrored().cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F)
            .uv(41, 26).cuboid(-1.5F, 9.0F, -2.8F, 3.0F, 2.0F, 4.0F), ModelTransform.pivot(2.1F, 13.0F, 0.5F));
        return TexturedModelData.of(data, 128, 64);
    }

    @Override
    public void setAngles(SleeplessEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        float t = animationProgress;
        float walk = Math.min(1.0F, limbDistance * 2.0F);
        this.sunk = entity.sunk(t - (int)t);
        boolean after = entity.isAttacking();
        // it is always on the edge of sleep: the head sinks by little and little, and then it starts awake
        float phase = (t * 0.018F + entity.getId() * 0.37F) % 1.0F;
        float sink = phase < 0.88F ? phase / 0.88F : 1.0F - (phase - 0.88F) / 0.12F;
        sink = sink * sink * (after ? 0.25F : 1.0F);
        float start = phase >= 0.88F ? MathHelper.sin((phase - 0.88F) / 0.12F * (float)Math.PI) : 0.0F;
        float step = MathHelper.sin(limbAngle * 0.6662F);
        this.body.pitch = 0.24F + sink * 0.08F + walk * 0.08F - start * 0.06F;
        // it walks as one walks who has not slept: each step is a small fall, caught
        this.body.roll = step * 0.07F * walk;
        this.head.yaw = headYaw * 0.017453292F;
        this.head.pitch = headPitch * 0.017453292F - this.body.pitch + 0.10F + sink * 0.42F - start * 0.22F;
        // and it never quite holds its head still
        this.head.roll = MathHelper.sin(t * 0.11F) * 0.10F + MathHelper.sin(t * 1.7F) * 0.015F + sink * 0.1F;
        // the end of the hood hangs down behind, and swings after the head
        this.tip.pitch = -0.55F - this.head.pitch * 0.4F + walk * 0.12F;
        this.tip.roll = -this.head.roll * 0.8F;
        this.tipEnd.pitch = -0.65F - this.head.pitch * 0.3F + MathHelper.sin(t * 0.09F) * 0.05F + walk * 0.25F + start * 0.3F;
        this.tipEnd.yaw = -step * 0.18F * walk + MathHelper.sin(t * 0.07F) * 0.05F;
        float swing = MathHelper.cos(limbAngle * 0.6662F) * 0.9F * limbDistance;
        this.rightLeg.pitch = swing;
        this.leftLeg.pitch = -swing;
        this.rightLeg.roll = 0.03F;
        this.leftLeg.roll = -0.03F;
        this.skirt.pitch = -this.body.pitch + walk * 0.10F;
        this.skirt.roll = -this.body.roll * 0.6F;
        float tremor = MathHelper.sin(t * 2.3F) * 0.02F;
        float reach = after ? -1.45F : -0.34F - sink * 0.10F;
        this.rightArm.pitch = reach - swing * 0.4F + MathHelper.sin(t * 0.09F) * 0.05F + tremor;
        this.leftArm.pitch = reach + swing * 0.4F - MathHelper.sin(t * 0.09F) * 0.05F - tremor;
        this.rightArm.roll = 0.08F + (after ? MathHelper.sin(t * 0.6F) * 0.10F : 0.0F);
        this.leftArm.roll = -0.08F - (after ? MathHelper.sin(t * 0.6F + 1.0F) * 0.10F : 0.0F);
        this.rightArm.yaw = start * 0.2F;
        this.leftArm.yaw = -start * 0.2F;
        this.rightFore.pitch = (after ? -0.25F : -0.30F) - sink * 0.08F - Math.max(0.0F, swing) * 0.3F;
        this.leftFore.pitch = (after ? -0.25F : -0.30F) - sink * 0.08F - Math.max(0.0F, -swing) * 0.3F;
        // the hands feel before them for whoever is asleep
        this.rightHand.pitch = after ? -0.35F + MathHelper.sin(t * 0.5F) * 0.12F : 0.15F + tremor * 2.0F;
        this.leftHand.pitch = after ? -0.35F + MathHelper.sin(t * 0.5F + 1.3F) * 0.12F : 0.15F - tremor * 2.0F;
        if (this.riding) {
            // it sits, with its knees before it and its hands in its lap
            this.rightLeg.pitch = this.leftLeg.pitch = -1.45F;
            this.rightLeg.yaw = 0.30F;
            this.leftLeg.yaw = -0.30F;
            this.skirt.pitch = -this.body.pitch - 0.9F;
            this.rightArm.pitch = this.leftArm.pitch = -0.62F + tremor;
        } else {
            this.rightLeg.yaw = this.leftLeg.yaw = 0.0F;
        }
        float strike = this.handSwingProgress;
        if (strike > 0.0F) {
            float s = MathHelper.sin(strike * (float)Math.PI);
            this.rightArm.pitch -= s * 1.2F;
            this.leftArm.pitch -= s * 0.9F;
            this.body.pitch += s * 0.18F;
            this.head.pitch -= s * 0.18F;
            this.skirt.pitch -= s * 0.18F;
        }
        int hands = entity.hands();
        if (hands > 0) {
            // it pulls: at the nail before its feet, or at the thread over its head, hand over hand, with all its weight on its heels
            float tug = MathHelper.sin(t * 0.32F + entity.getId()), lean = 0.5F + 0.5F * tug;
            boolean up = hands == 1;
            this.body.pitch = up ? -0.10F - lean * 0.16F : 0.62F - lean * 0.34F;
            this.head.pitch = up ? -0.75F + lean * 0.08F : -this.body.pitch + 0.55F;
            this.skirt.pitch = -this.body.pitch;
            this.rightArm.pitch = (up ? -2.55F : -0.95F) + (up ? tug * 0.34F : lean * 0.30F);
            this.leftArm.pitch = (up ? -2.55F : -0.95F) - (up ? tug * 0.34F : -lean * 0.30F);
            this.rightArm.roll = up ? 0.16F : 0.02F;
            this.leftArm.roll = up ? -0.16F : -0.02F;
            this.rightArm.yaw = up ? 0.0F : -0.34F;
            this.leftArm.yaw = up ? 0.0F : 0.34F;
            this.rightFore.pitch = up ? -0.30F - Math.max(0.0F, tug) * 0.5F : -0.12F - lean * 0.25F;
            this.leftFore.pitch = up ? -0.30F - Math.max(0.0F, -tug) * 0.5F : -0.12F - lean * 0.25F;
            this.rightHand.pitch = this.leftHand.pitch = -0.45F;
            this.rightLeg.pitch = -0.28F;
            this.leftLeg.pitch = 0.34F;
        }
        // threads hang from the cuffs whatever the arms do, and those at the hem drag along the ground after it
        this.rightStrands.pitch = -this.rightArm.pitch - this.body.pitch + 0.10F + walk * 0.35F + MathHelper.sin(t * 0.08F) * 0.05F;
        this.leftStrands.pitch = -this.leftArm.pitch - this.body.pitch + 0.10F + walk * 0.35F + MathHelper.sin(t * 0.08F + 1.0F) * 0.05F;
        for (int i = 0; i < 3; i++) {
            float w = t * 0.06F + limbAngle * 0.35F + i * 1.9F;
            this.train[i].pitch = 1.14F + (i == 1 ? 0.10F : 0.0F) + walk * 0.20F + MathHelper.sin(w) * (0.02F + walk * 0.06F);
            this.train[i].roll = (1 - i) * 0.14F + MathHelper.sin(w * 0.8F + 1.0F) * (0.05F + walk * 0.10F);
        }
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
        // (in a wall it is a shade, and only its eyes are what they were: they are drawn by a light of their own)
        float dark = light == 15728640 ? 1.0F : 1.0F - 0.75F * this.sunk;
        red *= dark;
        green *= dark;
        blue *= dark;
        this.body.render(matrices, vertices, light, overlay, red, green, blue, alpha);
        this.rightLeg.render(matrices, vertices, light, overlay, red, green, blue, alpha);
        this.leftLeg.render(matrices, vertices, light, overlay, red, green, blue, alpha);
    }
}
