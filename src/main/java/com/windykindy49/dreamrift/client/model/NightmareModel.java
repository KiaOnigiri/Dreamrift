package com.windykindy49.dreamrift.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.entity.NightmareEntity;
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
 * The nightmare: nearly three blocks of it, stooped over long hoofed legs, with the skull of a stag, a fire in the cage of its ribs, arms that reach
 * the ground and a torn cloak.
 */
public class NightmareModel extends EntityModel<NightmareEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("nightmare"), "main");
    private final ModelPart pelvis, waist, chest, neck, head, jaw, rightArm, leftArm, rightFore, leftFore, rightHand, leftHand;
    private final ModelPart rightLeg, leftLeg, rightShin, leftShin, rightHoof, leftHoof;
    /** The cloak: three strips that hang from its shoulders, each with a torn end that follows a little later. */
    private final ModelPart[] cloak = new ModelPart[3], ends = new ModelPart[3];

    public NightmareModel(ModelPart root) {
        this.pelvis = root.getChild("pelvis");
        this.waist = this.pelvis.getChild("waist");
        this.chest = this.waist.getChild("chest");
        this.neck = this.chest.getChild("neck");
        this.head = this.neck.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.rightArm = this.chest.getChild("right_arm");
        this.leftArm = this.chest.getChild("left_arm");
        this.rightFore = this.rightArm.getChild("fore");
        this.leftFore = this.leftArm.getChild("fore");
        this.rightHand = this.rightFore.getChild("hand");
        this.leftHand = this.leftFore.getChild("hand");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.rightShin = this.rightLeg.getChild("shin");
        this.leftShin = this.leftLeg.getChild("shin");
        this.rightHoof = this.rightShin.getChild("hoof");
        this.leftHoof = this.leftShin.getChild("hoof");
        String[] strips = {"cloak_right", "cloak_mid", "cloak_left"};
        for (int i = 0; i < 3; i++) {
            this.cloak[i] = this.chest.getChild(strips[i]);
            this.ends[i] = this.cloak[i].getChild("end");
        }
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData top = data.getRoot();
        ModelPartData pelvis = top.addChild("pelvis", ModelPartBuilder.create().uv(48, 24).cuboid(-2.5F, -2.0F, -1.5F, 5.0F, 4.0F, 4.0F), ModelTransform.pivot(0.0F, 8.0F, 0.0F));
        // between hips and ribs there is only the backbone
        ModelPartData waist = pelvis.addChild("waist", ModelPartBuilder.create().uv(40, 15).cuboid(-1.5F, -7.0F, -1.5F, 3.0F, 8.0F, 3.0F),
            ModelTransform.of(0.0F, -1.5F, 0.5F, 0.22F, 0.0F, 0.0F));
        // a cage of ribs with a fire in it, under a mantle of shag
        ModelPartData chest = waist.addChild("chest", ModelPartBuilder.create().uv(20, 0).cuboid(-5.0F, -8.0F, -3.0F, 10.0F, 9.0F, 6.0F)
            .uv(16, 15).cuboid(-4.0F, -7.0F, -2.0F, 8.0F, 7.0F, 4.0F).uv(57, 13).cuboid(-5.5F, -9.5F, -3.5F, 11.0F, 4.0F, 7.0F), ModelTransform.of(0.0F, -5.5F, 0.0F, 0.24F, 0.0F, 0.0F));
        ModelPartData neck = chest.addChild("neck", ModelPartBuilder.create().uv(0, 17).cuboid(-1.5F, -5.0F, -1.5F, 3.0F, 6.0F, 3.0F),
            ModelTransform.of(0.0F, -8.4F, -1.5F, 0.55F, 0.0F, 0.0F));
        // the skull of a stag
        ModelPartData head = neck.addChild("head", ModelPartBuilder.create().uv(64, 0).cuboid(-4.0F, -5.5F, -5.0F, 8.0F, 6.0F, 7.0F)
            .uv(110, 0).cuboid(-2.0F, -3.0F, -9.0F, 4.0F, 4.0F, 5.0F).uv(113, 20).cuboid(-1.5F, -2.5F, -12.0F, 3.0F, 3.0F, 4.0F), ModelTransform.of(0.0F, -4.4F, 0.0F, -0.75F, 0.0F, 0.0F));
        head.addChild("jaw", ModelPartBuilder.create().uv(94, 0).cuboid(-1.5F, 0.0F, -9.0F, 3.0F, 2.0F, 10.0F), ModelTransform.of(0.0F, 0.6F, -2.0F, 0.15F, 0.0F, 0.0F));
        ModelPartData rightAntler = head.addChild("right_antler", ModelPartBuilder.create().uv(120, 9).cuboid(-0.5F, -7.0F, -0.5F, 1.0F, 8.0F, 1.0F),
            ModelTransform.of(-2.8F, -4.8F, -1.0F, -0.3F, 0.0F, -0.8F));
        rightAntler.addChild("tine_low", ModelPartBuilder.create().uv(46, 0).cuboid(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(0.0F, -2.5F, 0.0F, 1.05F, 0.0F, 0.25F));
        rightAntler.addChild("tine_out", ModelPartBuilder.create().uv(87, 0).cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(0.0F, -5.0F, 0.0F, -0.35F, 0.0F, -0.75F));
        ModelPartData beamTop = rightAntler.addChild("beam_top", ModelPartBuilder.create().uv(124, 9).cuboid(-0.5F, -7.0F, -0.5F, 1.0F, 7.0F, 1.0F),
            ModelTransform.of(0.0F, -6.6F, 0.0F, -0.2F, 0.0F, 0.85F));
        beamTop.addChild("tine_top", ModelPartBuilder.create().uv(87, 0).cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(0.0F, -3.0F, 0.0F, 0.7F, 0.0F, -0.55F));
        ModelPartData leftAntler = head.addChild("left_antler", ModelPartBuilder.create().uv(120, 9).mirrored().cuboid(-0.5F, -7.0F, -0.5F, 1.0F, 8.0F, 1.0F),
            ModelTransform.of(2.8F, -4.8F, -1.0F, -0.3F, 0.0F, 0.8F));
        leftAntler.addChild("tine_low", ModelPartBuilder.create().uv(46, 0).mirrored().cuboid(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F),
            ModelTransform.of(0.0F, -2.5F, 0.0F, 1.05F, 0.0F, -0.25F));
        leftAntler.addChild("tine_out", ModelPartBuilder.create().uv(87, 0).mirrored().cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F),
            ModelTransform.of(0.0F, -5.0F, 0.0F, -0.35F, 0.0F, 0.75F));
        ModelPartData leftAntlerBeamTop = leftAntler.addChild("beam_top", ModelPartBuilder.create().uv(124, 9).mirrored().cuboid(-0.5F, -7.0F, -0.5F, 1.0F, 7.0F, 1.0F),
            ModelTransform.of(0.0F, -6.6F, 0.0F, -0.2F, 0.0F, -0.85F));
        leftAntlerBeamTop.addChild("tine_top", ModelPartBuilder.create().uv(87, 0).mirrored().cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F),
            ModelTransform.of(0.0F, -3.0F, 0.0F, 0.7F, 0.0F, 0.55F));
        ModelPartData rightArm = chest.addChild("right_arm", ModelPartBuilder.create().uv(52, 0).cuboid(-1.5F, -1.5F, -1.5F, 3.0F, 12.0F, 3.0F),
            ModelTransform.of(-6.0F, -7.0F, 0.0F, -0.45F, 0.0F, 0.1F));
        ModelPartData fore = rightArm.addChild("fore", ModelPartBuilder.create().uv(12, 0).cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 14.0F, 2.0F),
            ModelTransform.of(0.0F, 9.8F, 0.0F, -0.25F, 0.0F, 0.0F));
        fore.addChild("hand", ModelPartBuilder.create().uv(62, 24).cuboid(-1.5F, 0.0F, -1.2F, 3.0F, 2.0F, 2.0F).uv(20, 0).cuboid(-1.5F, 1.5F, -1.5F, 1.0F, 4.0F, 1.0F)
            .uv(20, 0).cuboid(0.5F, 1.5F, -1.5F, 1.0F, 4.0F, 1.0F).uv(64, 0).cuboid(-0.5F, 1.5F, 0.3F, 1.0F, 3.0F, 1.0F), ModelTransform.pivot(0.0F, 12.8F, 0.0F));
        ModelPartData leftArm = chest.addChild("left_arm", ModelPartBuilder.create().uv(52, 0).mirrored().cuboid(-1.5F, -1.5F, -1.5F, 3.0F, 12.0F, 3.0F),
            ModelTransform.of(6.0F, -7.0F, 0.0F, -0.45F, 0.0F, -0.1F));
        ModelPartData leftArmFore = leftArm.addChild("fore", ModelPartBuilder.create().uv(12, 0).mirrored().cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 14.0F, 2.0F),
            ModelTransform.of(0.0F, 9.8F, 0.0F, -0.25F, 0.0F, 0.0F));
        leftArmFore.addChild("hand", ModelPartBuilder.create().uv(62, 24).mirrored().cuboid(-1.5F, 0.0F, -1.2F, 3.0F, 2.0F, 2.0F)
            .uv(20, 0).cuboid(-1.5F, 1.5F, -1.5F, 1.0F, 4.0F, 1.0F).uv(20, 0).cuboid(0.5F, 1.5F, -1.5F, 1.0F, 4.0F, 1.0F).uv(64, 0).cuboid(-0.5F, 1.5F, 0.3F, 1.0F, 3.0F, 1.0F),
            ModelTransform.pivot(0.0F, 12.8F, 0.0F));
        ModelPartData cloakMid = chest.addChild("cloak_mid", ModelPartBuilder.create().uv(93, 12).cuboid(-2.5F, 0.0F, 0.0F, 5.0F, 11.0F, 1.0F),
            ModelTransform.of(0.0F, -8.8F, 3.6F, 0.05F, 0.0F, 0.0F));
        cloakMid.addChild("end", ModelPartBuilder.create().uv(0, 0).cuboid(-2.5F, 0.0F, -0.5F, 5.0F, 16.0F, 1.0F), ModelTransform.of(0.0F, 10.6F, 0.5F, -0.4F, 0.0F, 0.0F));
        ModelPartData cloakRight = chest.addChild("cloak_right", ModelPartBuilder.create().uv(93, 12).cuboid(-2.5F, 0.0F, 0.0F, 5.0F, 11.0F, 1.0F),
            ModelTransform.of(-4.3F, -8.8F, 3.3F, 0.05F, 0.0F, 0.05F));
        cloakRight.addChild("end", ModelPartBuilder.create().uv(0, 0).cuboid(-2.5F, 0.0F, -0.5F, 5.0F, 16.0F, 1.0F), ModelTransform.of(0.0F, 10.6F, 0.5F, -0.4F, 0.0F, 0.0F));
        ModelPartData cloakLeft = chest.addChild("cloak_left", ModelPartBuilder.create().uv(93, 12).cuboid(-2.5F, 0.0F, 0.0F, 5.0F, 11.0F, 1.0F),
            ModelTransform.of(4.3F, -8.8F, 3.3F, 0.05F, 0.0F, -0.05F));
        cloakLeft.addChild("end", ModelPartBuilder.create().uv(0, 0).cuboid(-2.5F, 0.0F, -0.5F, 5.0F, 16.0F, 1.0F), ModelTransform.of(0.0F, 10.6F, 0.5F, -0.4F, 0.0F, 0.0F));
        ModelPartData rightLeg = top.addChild("right_leg", ModelPartBuilder.create().uv(105, 12).cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F),
            ModelTransform.of(-2.3F, 9.1F, 0.0F, -0.38F, 0.0F, 0.0F));
        ModelPartData shin = rightLeg.addChild("shin", ModelPartBuilder.create().uv(94, 0).cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 8.0F, 2.0F),
            ModelTransform.of(0.0F, 7.2F, 0.0F, 0.72F, 0.0F, 0.0F));
        shin.addChild("hoof", ModelPartBuilder.create().uv(52, 15).cuboid(-1.5F, 0.0F, -2.0F, 3.0F, 2.0F, 3.0F), ModelTransform.of(0.0F, 6.6F, 0.0F, -0.34F, 0.0F, 0.0F));
        ModelPartData leftLeg = top.addChild("left_leg", ModelPartBuilder.create().uv(105, 12).mirrored().cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F),
            ModelTransform.of(2.3F, 9.1F, 0.0F, -0.38F, 0.0F, 0.0F));
        ModelPartData leftLegShin = leftLeg.addChild("shin", ModelPartBuilder.create().uv(94, 0).mirrored().cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 8.0F, 2.0F),
            ModelTransform.of(0.0F, 7.2F, 0.0F, 0.72F, 0.0F, 0.0F));
        leftLegShin.addChild("hoof", ModelPartBuilder.create().uv(52, 15).mirrored().cuboid(-1.5F, 0.0F, -2.0F, 3.0F, 2.0F, 3.0F), ModelTransform.of(0.0F, 6.6F, 0.0F, -0.34F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 128, 64);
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
        float rush = hunting ? run : 0.0F;
        // it sways over its long legs as it comes
        float step = MathHelper.sin(limbAngle * 0.5F) * run;
        this.pelvis.roll = step * 0.05F;
        this.pelvis.yaw = step * 0.06F;
        this.pelvis.pitch = rush * 0.10F;
        this.waist.pitch = 0.22F + breath * 0.02F + rush * 0.06F;
        this.waist.roll = tremble + step * 0.03F;
        this.chest.pitch = 0.24F + breath * 0.03F + rush * 0.05F;
        this.chest.yaw = -step * 0.08F;
        float stoop = this.pelvis.pitch + this.waist.pitch + this.chest.pitch;
        // the neck comes forward out of the shoulders, and the head is held level on the end of it
        this.neck.pitch = 0.62F - rush * 0.12F;
        this.neck.yaw = headYaw * 0.017453292F * 0.3F;
        this.head.yaw = headYaw * 0.017453292F * 0.7F;
        this.head.pitch = headPitch * 0.017453292F - stoop - this.neck.pitch + 0.20F + breath * 0.03F;
        // the head lolls from side to side, and now and then snaps over as a bird's does
        float cock = held ? 0.0F : MathHelper.sin(t * 0.045F) * 0.18F;
        float snap = (t * 0.011F) % 1.0F;
        if (!held && snap > 0.9F) {
            cock += MathHelper.sin((snap - 0.9F) * 10.0F * (float)Math.PI) * 0.35F;
        }
        this.head.roll = cock + tremble;
        this.jaw.pitch = held ? 0.38F + MathHelper.sin(t * 3.7F) * 0.10F : 0.12F + Math.max(0.0F, MathHelper.sin(t * 0.11F)) * 0.25F + rush * 0.3F;
        // the cloak lies along its bent back and hangs straight from there; it streams out behind when it moves, and is never still when it does not
        for (int i = 0; i < 3; i++) {
            float side = i - 1, w = t * 0.09F + i * 1.7F;
            this.cloak[i].pitch = 0.05F + limbDistance * 0.18F + (held ? 0.0F : MathHelper.sin(w * 1.6F) * 0.02F);
            this.cloak[i].roll = -side * 0.05F - side * run * 0.05F + (held ? 0.0F : MathHelper.sin(w) * 0.03F) - step * 0.05F;
            this.ends[i].pitch = 0.06F - stoop + limbDistance * 0.55F + breath * 0.03F + (held ? 0.0F : MathHelper.sin(w * 1.6F - 0.9F) * 0.07F);
            this.ends[i].roll = held ? 0.0F : MathHelper.sin(w - 0.9F) * 0.05F;
        }
        // a hoofed leg: the knee comes forward and up, the shank folds under it, the hoof is set down flat
        float stride = limbAngle * 0.5F;
        this.leg(this.rightLeg, this.rightShin, this.rightHoof, stride, limbDistance, 0.05F);
        this.leg(this.leftLeg, this.leftShin, this.leftHoof, stride + (float)Math.PI, limbDistance, -0.05F);
        // the long arms hang and swing a beat behind the legs
        float lag = MathHelper.cos(limbAngle * 0.5F - 0.6F) * 0.35F * limbDistance;
        float reach = rush * -0.75F - (mode == NightmareEntity.SILENCE ? 0.0F : 0.08F);
        float open = mode == NightmareEntity.HEART ? 0.30F + breath * 0.08F : 0.0F;
        this.rightArm.pitch = -stoop * 0.75F + reach - lag + breath * 0.04F;
        this.leftArm.pitch = -stoop * 0.75F + reach + lag - breath * 0.04F;
        this.rightArm.yaw = MathHelper.sin(t * 0.31F) * 0.12F * rush;
        this.leftArm.yaw = -MathHelper.sin(t * 0.31F + 1.4F) * 0.12F * rush;
        this.rightArm.roll = 0.14F + open + tremble;
        this.leftArm.roll = -0.14F - open - tremble;
        this.rightFore.pitch = -0.30F - open * 0.8F - rush * 0.25F - breath * 0.03F;
        this.leftFore.pitch = -0.30F - open * 0.8F - rush * 0.25F + breath * 0.03F;
        this.rightFore.roll = -open * 0.7F;
        this.leftFore.roll = open * 0.7F;
        // the fingers of each hand open and close
        float grip = held ? 0.0F : MathHelper.sin(t * 0.08F) * 0.10F;
        this.rightHand.pitch = 0.10F + grip - rush * 0.25F;
        this.leftHand.pitch = 0.10F - grip - rush * 0.25F;
        if (mode == NightmareEntity.SILENCE && !held) {
            // one long finger laid where its lips would be
            this.rightArm.pitch = -1.13F + breath * 0.02F;
            this.rightArm.yaw = -0.36F;
            this.rightArm.roll = 0.22F;
            this.rightFore.pitch = -1.22F;
            this.rightFore.roll = 0.39F;
            this.rightHand.pitch = -0.67F;
        }
        float strike = this.handSwingProgress;
        if (strike > 0.0F) {
            float s = MathHelper.sin(strike * (float)Math.PI);
            // the arms go back first and then come over
            float back = MathHelper.sin(Math.min(1.0F, strike * 3.0F) * (float)Math.PI) * 0.5F;
            this.rightArm.pitch += back - s * 1.9F;
            this.leftArm.pitch += back * 0.7F - s * 1.4F;
            this.rightFore.pitch += s * 0.25F - back * 0.5F;
            this.leftFore.pitch += s * 0.25F - back * 0.4F;
            this.waist.pitch += s * 0.12F;
            this.chest.pitch += s * 0.12F;
            this.jaw.pitch += s * 0.5F;
        }
    }

    private void leg(ModelPart leg, ModelPart shin, ModelPart hoof, float phase, float distance, float wide) {
        float swing = MathHelper.cos(phase) * 0.62F * distance, lift = Math.max(0.0F, MathHelper.sin(phase)) * distance;
        leg.pitch = -0.38F + swing - lift * 0.45F;
        leg.roll = wide;
        shin.pitch = 0.72F + lift * 0.95F;
        hoof.pitch = -0.34F - swing * 0.7F + lift * 0.2F;
        hoof.roll = -wide;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
        this.pelvis.render(matrices, vertices, light, overlay, red, green, blue, alpha);
        this.rightLeg.render(matrices, vertices, light, overlay, red, green, blue, alpha);
        this.leftLeg.render(matrices, vertices, light, overlay, red, green, blue, alpha);
    }

    /** Puts the stack on its shoulders: there its collar lies, if it is a small one and has somebody. */
    public void toNeck(MatrixStack matrices) {
        this.pelvis.rotate(matrices);
        this.waist.rotate(matrices);
        this.chest.rotate(matrices);
    }
}
