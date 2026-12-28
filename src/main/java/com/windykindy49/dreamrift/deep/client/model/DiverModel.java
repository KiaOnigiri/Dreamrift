package com.windykindy49.dreamrift.deep.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.deep.entity.DiverEntity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.math.MathHelper;

/**
 * An empty diving suit that walks: a round copper helmet with a window before and one on each side, a collar plate with its bolts, canvas with a weight of lead
 * on breast and back, copper cuffs, mitts, boots of lead; a stump of hose behind. Where a face would be there is water with a small flame in it.
 */
public class DiverModel extends SinglePartEntityModel<DiverEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("deep_diver"), "main");
    private float shows;
    private final ModelPart root, body, head, hose, hoseEnd, rightArm, leftArm, rightFore, leftFore, rightLeg, leftLeg, rightShin, leftShin, tag, blank;

    public DiverModel(ModelPart part) {
        super(RenderLayer::getEntityCutoutNoCull);
        this.root = part;
        this.body = part.getChild("body");
        this.head = this.body.getChild("head");
        this.hose = this.head.getChild("hose");
        this.hoseEnd = this.hose.getChild("hose_end");
        this.tag = this.body.getChild("tag");
        this.rightArm = this.body.getChild("right_arm");
        this.leftArm = this.body.getChild("left_arm");
        this.rightFore = this.rightArm.getChild("right_fore");
        this.blank = this.rightFore.getChild("tag_shown");
        this.leftFore = this.leftArm.getChild("left_fore");
        this.rightLeg = part.getChild("right_leg");
        this.leftLeg = part.getChild("left_leg");
        this.rightShin = this.rightLeg.getChild("right_shin");
        this.leftShin = this.leftLeg.getChild("left_shin");
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        // the trunk hangs from the hips up: nought of the body is where the legs begin
        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(40, 0).cuboid(-5.0F, -12.0F, -3.0F, 10.0F, 12.0F, 6.0F), ModelTransform.pivot(0.0F, 11.0F, 0.0F));
        body.addChild("belt", ModelPartBuilder.create().uv(0, 20).cuboid(-5.5F, -2.5F, -3.5F, 11.0F, 3.0F, 7.0F), ModelTransform.NONE);
        body.addChild("collar", ModelPartBuilder.create().uv(72, 0).cuboid(-6.0F, -13.0F, -4.0F, 12.0F, 4.0F, 8.0F, new Dilation(0.04F)), ModelTransform.NONE);
        body.addChild("weight", ModelPartBuilder.create().uv(116, 12).cuboid(-2.0F, -8.0F, -5.0F, 4.0F, 5.0F, 2.0F), ModelTransform.NONE);
        body.addChild("weight_back", ModelPartBuilder.create().uv(0, 30).cuboid(-3.0F, -9.0F, 3.0F, 6.0F, 7.0F, 2.0F), ModelTransform.NONE);
        body.addChild("tag", ModelPartBuilder.create().uv(84, 24).cuboid(-1.5F, 0.0F, -0.5F, 3.0F, 4.0F, 1.0F), ModelTransform.pivot(3.6F, -9.0F, -4.0F));
        ModelPartData head = body.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-5.0F, -10.0F, -5.0F, 10.0F, 10.0F, 10.0F), ModelTransform.pivot(0.0F, -12.5F, 0.0F));
        head.addChild("neck", ModelPartBuilder.create().uv(92, 23).cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.NONE);
        head.addChild("crown", ModelPartBuilder.create().uv(56, 24).cuboid(-3.5F, -11.5F, -3.5F, 7.0F, 2.0F, 7.0F), ModelTransform.NONE);
        head.addChild("window", ModelPartBuilder.create().uv(36, 29).cuboid(-3.5F, -8.5F, -6.5F, 7.0F, 7.0F, 2.0F), ModelTransform.NONE);
        head.addChild("window_left", ModelPartBuilder.create().uv(112, 0).cuboid(4.2F, -8.0F, -3.0F, 2.0F, 6.0F, 6.0F), ModelTransform.NONE);
        head.addChild("window_right", ModelPartBuilder.create().uv(112, 0).mirrored().cuboid(-6.2F, -8.0F, -3.0F, 2.0F, 6.0F, 6.0F), ModelTransform.NONE);
        ModelPartData hose = head.addChild("hose", ModelPartBuilder.create().uv(106, 33).cuboid(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 5.0F, new Dilation(0.04F)), ModelTransform.of(0.0F, -7.0F, 4.6F, 0.5F, 0.0F, 0.0F));
        hose.addChild("hose_end", ModelPartBuilder.create().uv(70, 33).cuboid(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 6.0F), ModelTransform.of(0.0F, 0.0F, 4.5F, -0.9F, 0.0F, 0.0F));
        ModelPartData rightArm = body.addChild("right_arm", ModelPartBuilder.create().uv(40, 18).cuboid(-4.0F, -2.0F, -2.0F, 4.0F, 7.0F, 4.0F, new Dilation(0.04F)), ModelTransform.pivot(-5.0F, -10.0F, 0.0F));
        ModelPartData rightFore = rightArm.addChild("right_fore", ModelPartBuilder.create().uv(16, 30).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F), ModelTransform.pivot(-2.0F, 4.5F, 0.0F));
        rightFore.addChild("right_cuff", ModelPartBuilder.create().uv(86, 33).cuboid(-2.5F, 3.5F, -2.5F, 5.0F, 2.0F, 5.0F), ModelTransform.NONE);
        rightFore.addChild("right_mitt", ModelPartBuilder.create().uv(56, 18).cuboid(-2.0F, 5.0F, -1.5F, 3.0F, 3.0F, 3.0F), ModelTransform.NONE);
        rightFore.addChild("tag_shown", ModelPartBuilder.create().uv(84, 24).cuboid(-1.5F, 0.0F, -0.5F, 3.0F, 4.0F, 1.0F, new Dilation(0.04F)), ModelTransform.pivot(-0.5F, 7.5F, 0.0F));
        ModelPartData leftArm = body.addChild("left_arm", ModelPartBuilder.create().uv(40, 18).mirrored().cuboid(0.0F, -2.0F, -2.0F, 4.0F, 7.0F, 4.0F, new Dilation(0.04F)), ModelTransform.pivot(5.0F, -10.0F, 0.0F));
        ModelPartData leftFore = leftArm.addChild("left_fore", ModelPartBuilder.create().uv(16, 30).mirrored().cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F), ModelTransform.pivot(2.0F, 4.5F, 0.0F));
        leftFore.addChild("left_cuff", ModelPartBuilder.create().uv(86, 33).mirrored().cuboid(-2.5F, 3.5F, -2.5F, 5.0F, 2.0F, 5.0F), ModelTransform.NONE);
        leftFore.addChild("left_mitt", ModelPartBuilder.create().uv(56, 18).mirrored().cuboid(-1.0F, 5.0F, -1.5F, 3.0F, 3.0F, 3.0F), ModelTransform.NONE);
        ModelPartData rightLeg = root.addChild("right_leg", ModelPartBuilder.create().uv(72, 12).cuboid(-2.5F, -1.0F, -2.5F, 5.0F, 7.0F, 5.0F), ModelTransform.pivot(-2.6F, 11.0F, 0.0F));
        ModelPartData rightShin = rightLeg.addChild("right_shin", ModelPartBuilder.create().uv(54, 33).cuboid(-2.0F, -0.5F, -2.0F, 4.0F, 5.0F, 4.0F), ModelTransform.pivot(0.0F, 6.0F, 0.0F));
        rightShin.addChild("right_boot", ModelPartBuilder.create().uv(92, 12).cuboid(-2.5F, 3.0F, -4.5F, 5.0F, 4.0F, 7.0F), ModelTransform.NONE);
        ModelPartData leftLeg = root.addChild("left_leg", ModelPartBuilder.create().uv(72, 12).mirrored().cuboid(-2.5F, -1.0F, -2.5F, 5.0F, 7.0F, 5.0F), ModelTransform.pivot(2.6F, 11.0F, 0.0F));
        ModelPartData leftShin = leftLeg.addChild("left_shin", ModelPartBuilder.create().uv(54, 33).mirrored().cuboid(-2.0F, -0.5F, -2.0F, 4.0F, 5.0F, 4.0F), ModelTransform.pivot(0.0F, 6.0F, 0.0F));
        leftShin.addChild("left_boot", ModelPartBuilder.create().uv(92, 12).mirrored().cuboid(-2.5F, 3.0F, -4.5F, 5.0F, 4.0F, 7.0F), ModelTransform.NONE);
        return TexturedModelData.of(data, 128, 64);
    }

    @Override
    public ModelPart getPart() {
        return this.root;
    }

    /** Where a light it carries would hang: at the end of its left arm. */
    public void toHand(net.minecraft.client.util.math.MatrixStack matrices) {
        this.body.rotate(matrices);
        this.leftArm.rotate(matrices);
        this.leftFore.rotate(matrices);
        matrices.translate(0.03, 0.5, 0.0);
    }

    @Override
    public void animateModel(DiverEntity entity, float limbAngle, float limbDistance, float delta) {
        this.shows = entity.named() ? 0.0F : MathHelper.lerp(delta, entity.prevShown, entity.shown);
    }

    @Override
    public void setAngles(DiverEntity entity, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
        this.tag.visible = entity.named();
        this.walk(limbAngle, limbDistance, age + entity.getId() * 13, headYaw, headPitch, entity.isInSneakingPose(), this.handSwingProgress, entity.preferredHand == net.minecraft.util.Hand.OFF_HAND, entity.named(), !entity.isOnGround());
        this.show(this.shows, age);
    }

    /** Asked who it is, it holds its tag out, and looks down at it itself: there is nothing on it. */
    public void show(float k, float age) {
        this.blank.visible = k > 0.03F;
        if (k <= 0.0F) {
            return;
        }
        this.rightArm.pitch = MathHelper.lerp(k, this.rightArm.pitch, -1.24F);
        this.rightArm.yaw = MathHelper.lerp(k, this.rightArm.yaw, -0.36F);
        this.rightArm.roll = MathHelper.lerp(k, this.rightArm.roll, 0.0F);
        this.rightFore.pitch = MathHelper.lerp(k, this.rightFore.pitch, -0.40F);
        this.head.pitch += k * 0.34F;
        this.head.yaw += k * (0.30F - this.head.yaw * 0.6F);
        // it hangs straight down from the mitt, whichever way that points
        this.blank.pitch = -(this.body.pitch + this.rightArm.pitch + this.rightFore.pitch) + MathHelper.sin(age * 0.09F) * 0.08F;
        this.blank.roll = MathHelper.sin(age * 0.07F + 1.0F) * 0.12F;
    }

    /** It goes as one goes in lead on the floor of the sea: long slow steps, the body leaning into each, the arms borne up by the water. */
    public void walk(float limbAngle, float limbDistance, float age, float headYaw, float headPitch, boolean low, float swing, boolean left, boolean named, boolean floats) {
        float t = limbAngle * 0.42F, far = Math.min(1.0F, limbDistance * 2.4F), sway = MathHelper.sin(age * 0.05F);
        this.body.pivotY = 11.0F;
        this.body.pitch = 0.05F + far * 0.16F + sway * 0.02F;
        this.body.roll = MathHelper.sin(t) * 0.07F * far;
        this.body.yaw = 0.0F;
        this.head.yaw = MathHelper.clamp(headYaw, -70.0F, 70.0F) * 0.017453292F;
        this.head.pitch = headPitch * 0.017453292F - this.body.pitch * 0.6F;
        this.head.roll = -this.body.roll * 0.5F;
        this.rightLeg.pitch = MathHelper.cos(t) * 0.62F * far;
        this.leftLeg.pitch = -MathHelper.cos(t) * 0.62F * far;
        this.rightShin.pitch = Math.max(0.0F, MathHelper.sin(t)) * 0.75F * far;
        this.leftShin.pitch = Math.max(0.0F, -MathHelper.sin(t)) * 0.75F * far;
        this.rightArm.pitch = -0.12F - MathHelper.cos(t) * 0.40F * far + MathHelper.sin(age * 0.045F) * 0.07F;
        this.leftArm.pitch = -0.12F + MathHelper.cos(t) * 0.40F * far + MathHelper.sin(age * 0.045F + 1.3F) * 0.07F;
        this.rightArm.roll = 0.22F + sway * 0.05F;
        this.leftArm.roll = -0.22F - MathHelper.sin(age * 0.05F + 0.8F) * 0.05F;
        this.rightArm.yaw = this.leftArm.yaw = 0.0F;
        this.rightFore.pitch = -0.32F - sway * 0.05F;
        this.leftFore.pitch = -0.32F + sway * 0.05F;
        if (named) {
            // it holds up its light
            this.leftArm.pitch = -0.95F + MathHelper.sin(age * 0.045F) * 0.05F;
            this.leftFore.pitch = -0.55F;
        }
        if (floats) {
            this.rightLeg.pitch = 0.30F + sway * 0.12F;
            this.leftLeg.pitch = 0.14F - sway * 0.12F;
            this.rightShin.pitch = 0.45F;
            this.leftShin.pitch = 0.60F;
            this.body.pitch += 0.20F;
        }
        if (low) {
            this.body.pitch += 0.42F;
            this.body.pivotY = 13.0F;
            this.rightLeg.pitch -= 0.55F;
            this.leftLeg.pitch -= 0.55F;
            this.rightShin.pitch += 0.75F;
            this.leftShin.pitch += 0.75F;
        }
        if (swing > 0.0F) {
            float k = MathHelper.sin(MathHelper.sqrt(swing) * (float)Math.PI);
            ModelPart arm = left ? this.leftArm : this.rightArm;
            arm.pitch -= k * 1.35F;
            (left ? this.leftFore : this.rightFore).pitch -= k * 0.4F;
            this.body.yaw = (left ? 1 : -1) * k * 0.12F;
        }
        this.hose.yaw = MathHelper.sin(age * 0.06F) * 0.25F;
        this.hoseEnd.yaw = MathHelper.sin(age * 0.06F - 0.9F) * 0.40F;
        this.hoseEnd.pitch = -0.9F + MathHelper.sin(age * 0.05F) * 0.18F;
        this.tag.pitch = -this.body.pitch * 0.8F + MathHelper.sin(age * 0.07F) * 0.08F;
        this.tag.roll = MathHelper.sin(age * 0.06F + 1.0F) * 0.10F;
    }
}
