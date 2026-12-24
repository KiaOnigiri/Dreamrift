package com.windykindy49.dreamrift.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.entity.NightTerrorEntity;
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
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.MathHelper;

/**
 * The Night Terror, and its shadow, which has the same shape: a skull crowned with burning candles over broad mantled shoulders and a cage of ribs
 * with a coal in it, no legs but a tapering spine and a long torn shroud, two long arms with claws and two thin small ones held in prayer before the coal. It does
 * not stand on anything.
 */
public class TerrorModel<T extends MobEntity> extends EntityModel<T> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("night_terror"), "main");
    private final ModelPart head, jaw, body, spine, spineEnd, shroud, rightArm, leftArm, rightFore, leftFore, rightHand, leftHand, rightSmall, leftSmall, rightSmallFore, leftSmallFore, rightSmallHand, leftSmallHand;
    /** The four tongues of the shroud, and the two bands that hang in front. */
    private final ModelPart[] tails = new ModelPart[6];
    private final ModelPart[] candles = new ModelPart[5], flames = new ModelPart[5];
    /** How the small arms are held in prayer: pitch, yaw and roll of the upper arm, of the lower one and of the hand. */
    private static final float[] RIGHT_PRAYS = {-0.587F, -0.000F, 0.437F, -0.857F, 0.161F, -2.895F, 0.120F, 0.192F, -0.709F},
        LEFT_PRAYS = {-0.587F, -0.000F, -0.437F, -0.857F, -0.161F, 2.895F, 0.120F, -0.192F, 0.709F};
    /** How solid it is drawn: the veiled Terror and the shadow are half there. */
    public float fade = 1.0F;

    public TerrorModel(ModelPart root) {
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.jaw = this.head.getChild("jaw");
        for (int i = 0; i < 5; i++) {
            this.candles[i] = this.head.getChild("candle" + i);
            this.flames[i] = this.candles[i].getChild("flame");
        }
        this.spine = this.body.getChild("spine");
        this.spineEnd = this.spine.getChild("spine_end");
        this.shroud = this.body.getChild("shroud");
        for (int i = 0; i < 6; i++) {
            this.tails[i] = (i < 4 ? this.shroud : this.body).getChild("tail" + i);
        }
        this.rightArm = this.body.getChild("right_arm");
        this.leftArm = this.body.getChild("left_arm");
        this.rightFore = this.rightArm.getChild("fore");
        this.leftFore = this.leftArm.getChild("fore");
        this.rightHand = this.rightFore.getChild("hand");
        this.leftHand = this.leftFore.getChild("hand");
        this.rightSmall = this.body.getChild("right_small");
        this.leftSmall = this.body.getChild("left_small");
        this.rightSmallFore = this.rightSmall.getChild("small_fore");
        this.leftSmallFore = this.leftSmall.getChild("small_fore");
        this.rightSmallHand = this.rightSmallFore.getChild("small_hand");
        this.leftSmallHand = this.leftSmallFore.getChild("small_hand");
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData top = data.getRoot();
        ModelPartData body = top.addChild("body", ModelPartBuilder.create().uv(2, 17).cuboid(-9.0F, -1.5F, -4.0F, 18.0F, 5.0F, 8.0F)
            .uv(79, 22).cuboid(-7.5F, 3.0F, -3.5F, 15.0F, 4.0F, 7.0F).uv(32, 0).cuboid(-5.0F, 5.0F, -3.0F, 10.0F, 10.0F, 6.0F)
            .uv(100, 33).cuboid(-2.0F, 7.0F, -1.5F, 4.0F, 5.0F, 3.0F), ModelTransform.of(0.0F, -14.0F, 0.0F, 0.12F, 0.0F, 0.0F));
        // a skull with a circlet, and five candles of unlike height set in it
        ModelPartData head = body.addChild("head", ModelPartBuilder.create().uv(84, 33).cuboid(-2.0F, -1.0F, -1.5F, 4.0F, 5.0F, 4.0F)
            .uv(94, 7).cuboid(-3.5F, -9.0F, -4.5F, 7.0F, 7.0F, 8.0F).uv(60, 30).cuboid(-2.5F, -2.0F, -4.5F, 5.0F, 2.0F, 6.0F)
            .uv(0, 30).cuboid(-4.0F, -9.6F, -5.0F, 8.0F, 2.0F, 9.0F), ModelTransform.pivot(0.0F, -3.2F, -1.4F));
        head.addChild("jaw", ModelPartBuilder.create().uv(56, 39).cuboid(-2.5F, 0.0F, -4.1F, 5.0F, 2.0F, 5.0F), ModelTransform.of(0.0F, 0.0F, -0.4F, 0.12F, 0.0F, 0.0F));
        ModelPartData candle0 = head.addChild("candle0", ModelPartBuilder.create().uv(102, 0).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 5.0F, 2.0F),
            ModelTransform.of(-3.4F, -9.0F, -0.48F, -0.017F, 0.0F, -0.224F));
        candle0.addChild("flame", ModelPartBuilder.create().uv(114, 0).cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.pivot(0.0F, -4.0F, 0.0F));
        ModelPartData candle1 = head.addChild("candle1", ModelPartBuilder.create().uv(114, 33).cuboid(-1.0F, -5.0F, -1.0F, 2.0F, 6.0F, 2.0F),
            ModelTransform.of(-2.2F, -9.0F, -2.86F, -0.076F, 0.0F, -0.112F));
        candle1.addChild("flame", ModelPartBuilder.create().uv(114, 0).cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.pivot(0.0F, -5.0F, 0.0F));
        ModelPartData candle2 = head.addChild("candle2", ModelPartBuilder.create().uv(46, 16).cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 7.0F, 2.0F),
            ModelTransform.of(0.0F, -9.0F, -3.8F, -0.1F, 0.0F, 0.0F));
        candle2.addChild("flame", ModelPartBuilder.create().uv(114, 0).cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.pivot(0.0F, -6.0F, 0.0F));
        ModelPartData candle3 = head.addChild("candle3", ModelPartBuilder.create().uv(114, 33).cuboid(-1.0F, -5.0F, -1.0F, 2.0F, 6.0F, 2.0F),
            ModelTransform.of(2.2F, -9.0F, -2.86F, -0.076F, 0.0F, 0.112F));
        candle3.addChild("flame", ModelPartBuilder.create().uv(114, 0).cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.pivot(0.0F, -5.0F, 0.0F));
        ModelPartData candle4 = head.addChild("candle4", ModelPartBuilder.create().uv(102, 0).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 5.0F, 2.0F),
            ModelTransform.of(3.4F, -9.0F, -0.48F, -0.017F, 0.0F, 0.224F));
        candle4.addChild("flame", ModelPartBuilder.create().uv(114, 0).cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.pivot(0.0F, -4.0F, 0.0F));
        // where legs would be the backbone goes on and tapers
        ModelPartData spine = body.addChild("spine", ModelPartBuilder.create().uv(36, 30).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F), ModelTransform.pivot(0.0F, 14.4F, 0.4F));
        spine.addChild("spine_end", ModelPartBuilder.create().uv(52, 28).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F), ModelTransform.of(0.0F, 7.5F, 0.0F, 0.1F, 0.0F, 0.0F));
        // the shroud: one cloth as wide as the shoulders, torn into four tongues below
        ModelPartData shroud = body.addChild("shroud", ModelPartBuilder.create().uv(64, 0).cuboid(-9.0F, 0.0F, 0.0F, 18.0F, 14.0F, 1.0F),
            ModelTransform.of(0.0F, 0.5F, 4.2F, 0.05F, 0.0F, 0.0F));
        shroud.addChild("tail0", ModelPartBuilder.create().uv(10, 0).cuboid(-2.5F, 0.0F, -0.5F, 5.0F, 16.0F, 1.0F), ModelTransform.of(-6.5F, 13.6F, 0.5F, 0.05F, 0.0F, 0.0F));
        shroud.addChild("tail1", ModelPartBuilder.create().uv(22, 0).cuboid(-2.0F, 0.0F, -0.5F, 4.0F, 16.0F, 1.0F), ModelTransform.of(-2.0F, 13.6F, 0.5F, 0.05F, 0.0F, 0.0F));
        shroud.addChild("tail2", ModelPartBuilder.create().uv(22, 0).mirrored().cuboid(-2.0F, 0.0F, -0.5F, 4.0F, 16.0F, 1.0F), ModelTransform.of(2.0F, 13.6F, 0.5F, 0.05F, 0.0F, 0.0F));
        shroud.addChild("tail3", ModelPartBuilder.create().uv(10, 0).mirrored().cuboid(-2.5F, 0.0F, -0.5F, 5.0F, 16.0F, 1.0F), ModelTransform.of(6.5F, 13.6F, 0.5F, 0.05F, 0.0F, 0.0F));
        body.addChild("tail4", ModelPartBuilder.create().uv(0, 0).cuboid(-2.0F, 0.0F, -0.5F, 4.0F, 17.0F, 1.0F), ModelTransform.of(-6.7F, 5.5F, -3.6F, -0.06F, 0.0F, 0.02F));
        body.addChild("tail5", ModelPartBuilder.create().uv(0, 0).mirrored().cuboid(-2.0F, 0.0F, -0.5F, 4.0F, 17.0F, 1.0F), ModelTransform.of(6.7F, 5.5F, -3.6F, -0.06F, 0.0F, -0.02F));
        ModelPartData rightArm = body.addChild("right_arm", ModelPartBuilder.create().uv(59, 15).cuboid(-2.5F, -2.0F, -2.5F, 5.0F, 10.0F, 5.0F)
            .uv(27, 30).cuboid(-1.0F, 6.0F, -1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.of(-8.5F, 2.6F, 0.0F, -0.35F, 0.0F, 0.18F));
        ModelPartData fore = rightArm.addChild("fore", ModelPartBuilder.create().uv(79, 15).cuboid(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F)
            .uv(118, 0).cuboid(-1.5F, 1.5F, -1.0F, 3.0F, 11.0F, 2.0F), ModelTransform.of(0.0F, 12.6F, 0.0F, -0.5F, 0.0F, 0.0F));
        fore.addChild("hand", ModelPartBuilder.create().uv(116, 22).cuboid(-2.0F, 0.0F, -1.2F, 4.0F, 3.0F, 2.0F).uv(110, 0).cuboid(-2.0F, 2.6F, -1.5F, 1.0F, 6.0F, 1.0F)
            .uv(110, 0).cuboid(-0.5F, 2.6F, -1.5F, 1.0F, 6.0F, 1.0F).uv(110, 0).cuboid(1.0F, 2.6F, -1.5F, 1.0F, 6.0F, 1.0F).uv(32, 0).cuboid(0.5F, 1.6F, 0.4F, 1.0F, 4.0F, 1.0F),
            ModelTransform.of(0.0F, 12.0F, 0.0F, 0.1F, 0.0F, 0.0F));
        ModelPartData leftArm = body.addChild("left_arm", ModelPartBuilder.create().uv(59, 15).mirrored().cuboid(-2.5F, -2.0F, -2.5F, 5.0F, 10.0F, 5.0F)
            .uv(27, 30).cuboid(-1.0F, 6.0F, -1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.of(8.5F, 2.6F, 0.0F, -0.35F, 0.0F, -0.18F));
        ModelPartData leftArmFore = leftArm.addChild("fore", ModelPartBuilder.create().uv(79, 15).mirrored().cuboid(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F)
            .uv(118, 0).cuboid(-1.5F, 1.5F, -1.0F, 3.0F, 11.0F, 2.0F), ModelTransform.of(0.0F, 12.6F, 0.0F, -0.5F, 0.0F, 0.0F));
        leftArmFore.addChild("hand", ModelPartBuilder.create().uv(116, 22).mirrored().cuboid(-2.0F, 0.0F, -1.2F, 4.0F, 3.0F, 2.0F)
            .uv(110, 0).cuboid(-2.0F, 2.6F, -1.5F, 1.0F, 6.0F, 1.0F).uv(110, 0).cuboid(-0.5F, 2.6F, -1.5F, 1.0F, 6.0F, 1.0F)
            .uv(110, 0).cuboid(1.0F, 2.6F, -1.5F, 1.0F, 6.0F, 1.0F).uv(32, 0).cuboid(-1.5F, 1.6F, 0.4F, 1.0F, 4.0F, 1.0F), ModelTransform.of(0.0F, 12.0F, 0.0F, 0.1F, 0.0F, 0.0F));
        for (int side = -1; side <= 1; side += 2) {
            float[] p = side < 0 ? RIGHT_PRAYS : LEFT_PRAYS;
            ModelPartData small = body.addChild(side < 0 ? "right_small" : "left_small", ModelPartBuilder.create().uv(0, 30).mirrored(side > 0).cuboid(-0.5F, -0.5F, -0.5F, 1.0F, 7.0F, 1.0F),
                ModelTransform.of(side * 2.4F, 7.4F, -3.1F, p[0], p[1], p[2]));
            ModelPartData smallFore = small.addChild("small_fore", ModelPartBuilder.create().uv(48, 38).mirrored(side > 0).cuboid(-0.5F, -0.5F, -0.5F, 1.0F, 7.0F, 1.0F)
                .uv(79, 15).cuboid(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new Dilation(-0.65F)), ModelTransform.of(0.0F, 6.0F, 0.0F, p[3], p[4], p[5]));
            smallFore.addChild("small_hand", ModelPartBuilder.create().uv(58, 0).mirrored(side > 0).cuboid(-0.5F, 0.0F, -1.0F, 1.0F, 4.0F, 2.0F), ModelTransform.of(0.0F, 6.0F, 0.0F, p[6], p[7], p[8]));
        }
        return TexturedModelData.of(data, 128, 128);
    }

    @Override
    public void setAngles(T entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        float t = animationProgress;
        int state = entity instanceof NightTerrorEntity terror ? terror.getState() : NightTerrorEntity.CHASE;
        float breath = MathHelper.sin(t * 0.07F);
        float going = Math.min(1.0F, limbDistance * 2.0F);
        // it hangs in the air and turns a little on itself, like a thing on a thread
        this.body.roll = MathHelper.sin(t * 0.037F) * 0.035F;
        this.body.yaw = MathHelper.sin(t * 0.029F) * 0.06F;
        float lean = 0.12F + breath * 0.02F + going * 0.10F;
        float pitch = headPitch * 0.017453292F + 0.1F, yaw = headYaw * 0.017453292F, roll = MathHelper.sin(t * 0.04F) * 0.12F;
        float jaw = 0.1F + Math.max(0.0F, MathHelper.sin(t * 0.09F)) * 0.3F;
        float rp, lp, rr, lr, ry = 0.0F, ly = 0.0F, rf, lf, hand = 0.10F;
        switch (state) {
            case NightTerrorEntity.DIM -> {
                // both arms thrown up and out: the light is being called to it
                rp = -0.3F;
                lp = -0.3F;
                rr = 2.3F + breath * 0.1F;
                lr = -2.3F - breath * 0.1F;
                rf = -0.2F;
                lf = -0.2F;
                hand = 0.35F;
                pitch = -0.6F;
                jaw = 0.7F;
            }
            case NightTerrorEntity.LULL -> {
                // one long arm held out at whoever is to sleep, the other across its face
                rp = -1.5F + breath * 0.03F;
                lp = -1.75F;
                rr = 0.0F;
                lr = 0.25F;
                ly = 0.45F;
                rf = -0.05F;
                lf = -1.35F;
                hand = -0.15F;
                roll = 0.3F;
            }
            case NightTerrorEntity.STUNNED -> {
                rp = -0.30F;
                lp = -0.30F;
                rr = 0.10F;
                lr = -0.10F;
                rf = -0.15F;
                lf = -0.15F;
                pitch = 0.95F;
                yaw = 0.0F;
                lean = 0.55F;
                jaw = 0.9F;
            }
            case NightTerrorEntity.FEED -> {
                rp = 0.3F;
                lp = 0.3F;
                rr = 0.9F + breath * 0.08F;
                lr = -0.9F - breath * 0.08F;
                rf = -0.6F;
                lf = -0.6F;
                pitch = 0.7F;
            }
            case NightTerrorEntity.RISE -> {
                // risen with its arms crossed on its breast, as the dead are laid
                rp = -0.75F;
                lp = -0.92F;
                rr = 0.40F;
                lr = -0.40F;
                ry = -1.12F;
                ly = 1.12F;
                rf = -2.04F;
                lf = -1.98F;
                pitch = 0.6F;
            }
            default -> {
                float reach = Math.min(1.0F, limbDistance * 2.5F);
                rp = -0.40F - reach * 0.7F + breath * 0.06F;
                lp = -0.40F - reach * 0.7F - breath * 0.06F;
                rr = 0.16F;
                lr = -0.16F;
                rf = -0.55F;
                lf = -0.55F;
            }
        }
        float strike = this.handSwingProgress;
        if (strike > 0.0F) {
            float s = MathHelper.sin(strike * (float)Math.PI);
            rp -= s * 1.6F;
            lp -= s * 1.1F;
            rf = -0.2F;
            hand -= s * 0.4F;
            lean += s * 0.15F;
        }
        this.body.pitch = lean;
        this.head.pitch = pitch - lean;
        this.head.yaw = yaw;
        this.head.roll = roll;
        this.jaw.pitch = jaw;
        for (int i = 0; i < 5; i++) {
            // the candles sway in their sockets; what burns on them shrinks when it is stunned and leaps when it calls the light
            float a = (i - 2) * 0.70F;
            this.candles[i].pitch = -0.10F * MathHelper.cos(a) + MathHelper.sin(t * 0.07F + i) * 0.02F;
            this.candles[i].roll = a * 0.16F + MathHelper.sin(t * 0.06F + i * 1.7F) * 0.02F;
            float fire = state == NightTerrorEntity.STUNNED ? 0.45F : state == NightTerrorEntity.DIM ? 1.7F : 1.0F;
            this.flames[i].yScale = fire * (1.0F + MathHelper.sin(t * 0.55F + i * 2.3F) * 0.16F + MathHelper.sin(t * 1.3F + i * 4.1F) * 0.08F);
            this.flames[i].xScale = Math.min(1.25F, 0.6F + fire * 0.4F);
            this.flames[i].zScale = this.flames[i].xScale;
            // a flame stands upright whatever the head does, and streams back when it flies
            this.flames[i].pitch = -(this.candles[i].pitch + this.head.pitch + lean) - going * 0.5F;
            this.flames[i].roll = -(this.candles[i].roll + this.head.roll);
        }
        // the shroud is one cloth: it hangs from the shoulders and its tongues follow it
        float drag = going * 0.40F;
        this.shroud.pitch = 0.04F - lean * 0.5F + MathHelper.sin(t * 0.09F) * 0.03F + drag * 0.7F;
        for (int i = 0; i < 4; i++) {
            this.tails[i].pitch = -lean * 0.4F + drag * 0.8F + MathHelper.sin(t * 0.09F - 0.9F + i * 0.5F) * 0.09F;
            this.tails[i].roll = MathHelper.sin(t * 0.06F + i * 0.9F) * 0.02F;
        }
        for (int i = 4; i < 6; i++) {
            float side = i == 4 ? 1.0F : -1.0F;
            this.tails[i].pitch = -lean - 0.02F + going * 0.22F + MathHelper.sin(t * 0.08F + i) * 0.06F;
            this.tails[i].roll = side * 0.03F + MathHelper.sin(t * 0.06F + i * 2.1F) * 0.04F - this.body.roll;
        }
        this.spine.pitch = -lean * 0.6F + going * 0.25F + MathHelper.sin(t * 0.08F) * 0.05F;
        this.spineEnd.pitch = 0.10F + going * 0.30F + MathHelper.sin(t * 0.08F - 0.9F) * 0.12F;
        this.spineEnd.roll = MathHelper.sin(t * 0.055F) * 0.12F;
        // the long arms are never quite still: they drift, and the forearms work slowly as if feeling for something
        this.rightArm.pitch = rp + MathHelper.sin(t * 0.05F) * 0.04F;
        this.leftArm.pitch = lp + MathHelper.sin(t * 0.05F + 2.0F) * 0.04F;
        this.rightArm.roll = rr;
        this.leftArm.roll = lr;
        this.rightArm.yaw = ry;
        this.leftArm.yaw = ly;
        this.rightFore.pitch = rf + MathHelper.sin(t * 0.083F) * 0.08F;
        this.leftFore.pitch = lf + MathHelper.sin(t * 0.083F + 1.1F) * 0.08F;
        this.rightFore.roll = MathHelper.sin(t * 0.06F) * 0.06F;
        this.leftFore.roll = -MathHelper.sin(t * 0.06F + 0.7F) * 0.06F;
        this.rightHand.pitch = hand + MathHelper.sin(t * 0.11F) * 0.08F;
        this.leftHand.pitch = hand + MathHelper.sin(t * 0.11F + 1.7F) * 0.08F;
        // the small arms are held before its ribs in prayer, and now and then they shake with it
        if (state == NightTerrorEntity.STUNNED) {
            // stunned, they hang
            float hang = -0.42F - lean * 0.5F;
            small(this.rightSmall, this.rightSmallFore, this.rightSmallHand, hang, 0.0F, 0.10F, -0.2F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
            small(this.leftSmall, this.leftSmallFore, this.leftSmallHand, hang, 0.0F, -0.10F, -0.2F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
        } else if (state == NightTerrorEntity.FEED || state == NightTerrorEntity.DIM) {
            // feeding, or calling the light to it, they open and reach too
            small(this.rightSmall, this.rightSmallFore, this.rightSmallHand, -1.1F + breath * 0.1F, 0.35F, 0.0F, -0.45F, 0.0F, 0.0F, -0.2F, 0.0F, 0.0F);
            small(this.leftSmall, this.leftSmallFore, this.leftSmallHand, -1.1F - breath * 0.1F, -0.35F, 0.0F, -0.45F, 0.0F, 0.0F, -0.2F, 0.0F, 0.0F);
        } else {
            float shake = breath * 0.02F + Math.max(0.0F, MathHelper.sin(t * 0.021F)) * MathHelper.sin(t * 0.9F) * 0.02F;
            float[] r = RIGHT_PRAYS, l = LEFT_PRAYS;
            small(this.rightSmall, this.rightSmallFore, this.rightSmallHand, r[0] + shake, r[1], r[2], r[3], r[4], r[5], r[6], r[7], r[8]);
            small(this.leftSmall, this.leftSmallFore, this.leftSmallHand, l[0] + shake, l[1], l[2], l[3], l[4], l[5], l[6], l[7], l[8]);
        }
    }

    private static void small(ModelPart upper, ModelPart fore, ModelPart hand, float up, float uy, float ur, float fp, float fy, float fr, float hp, float hy, float hr) {
        upper.setAngles(up, uy, ur);
        fore.setAngles(fp, fy, fr);
        hand.setAngles(hp, hy, hr);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
        this.body.render(matrices, vertices, light, overlay, red, green, blue, alpha * this.fade);
    }
}
