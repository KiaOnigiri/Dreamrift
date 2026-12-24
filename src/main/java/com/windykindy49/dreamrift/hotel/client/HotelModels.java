package com.windykindy49.dreamrift.hotel.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.entity.BellhopEntity;
import com.windykindy49.dreamrift.hotel.entity.CartEntity;
import com.windykindy49.dreamrift.hotel.entity.DancerEntity;
import com.windykindy49.dreamrift.hotel.entity.HotelCatEntity;
import com.windykindy49.dreamrift.hotel.entity.LiftmanEntity;
import com.windykindy49.dreamrift.hotel.entity.PorterEntity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

/** How the staff of the hotel is built, and how each of them holds himself. */
public final class HotelModels {
    private static final float DEG = 0.017453292F, PI = 3.1415927F;

    private HotelModels() {
    }

    private static EntityModelLayer layer(String name) {
        return new EntityModelLayer(Dreamrift.id(name), "main");
    }

    /** Comes on softly and goes off softly. */
    private static float soft(float f) {
        f = MathHelper.clamp(f, 0.0F, 1.0F);
        return f * f * (3.0F - 2.0F * f);
    }

    /** Up within so many ticks, held, and down again within so many before the end. */
    private static float rise(float t, float up, float end, float down) {
        return soft(t / up) * (1.0F - soft((t - end + down) / down));
    }

    private static void turn(ModelPart p, float pitch, float yaw, float roll) {
        p.pitch = pitch;
        p.yaw = yaw;
        p.roll = roll;
    }

    /** Moves a part so much of the way to another posture. */
    private static void to(ModelPart p, float how, float pitch, float yaw, float roll) {
        p.pitch = MathHelper.lerp(how, p.pitch, pitch);
        p.yaw = MathHelper.lerp(how, p.yaw, yaw);
        p.roll = MathHelper.lerp(how, p.roll, roll);
    }

    // ------------------------------------------------------------------------------------------------ the Porter

    /** Mr Five-To: tall and straight, a tailcoat with two rows of buttons, white gloves, and on the collar the bell of a reception desk. */
    public static final class Porter extends SinglePartEntityModel<PorterEntity> {
        public static final EntityModelLayer LAYER = layer("hotel_porter");
        private final ModelPart root, torso, head, knob, rightArm, rightFore, rightFinger, leftArm, leftFore, watch, rightTail, leftTail, rightLeg, leftLeg;

        public Porter(ModelPart root) {
            this.root = root;
            this.torso = root.getChild("torso");
            this.head = this.torso.getChild("head");
            this.knob = this.head.getChild("knob");
            this.rightArm = this.torso.getChild("right_arm");
            this.rightFore = this.rightArm.getChild("right_fore");
            this.rightFinger = this.rightFore.getChild("right_finger");
            this.leftArm = this.torso.getChild("left_arm");
            this.leftFore = this.leftArm.getChild("left_fore");
            this.watch = this.leftFore.getChild("watch");
            this.rightTail = this.torso.getChild("right_tail");
            this.leftTail = this.torso.getChild("left_tail");
            this.rightLeg = root.getChild("right_leg");
            this.leftLeg = root.getChild("left_leg");
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData torso = data.getRoot().addChild("torso", ModelPartBuilder.create().uv(38, 0).cuboid(-3.5F, -6.0F, -2.0F, 7.0F, 7.0F, 4.0F).uv(12, 0).cuboid(-4.0F, -12.0F, -2.5F, 8.0F, 7.0F, 5.0F), ModelTransform.pivot(0.0F, 10.0F, 0.0F));
            torso.addChild("neck", ModelPartBuilder.create().uv(16, 31).cuboid(-2.0F, -13.6F, -2.0F, 4.0F, 2.0F, 4.0F), ModelTransform.NONE);
            torso.addChild("bow", ModelPartBuilder.create().uv(28, 43).cuboid(-2.0F, -12.2F, -3.2F, 4.0F, 2.0F, 1.0F), ModelTransform.NONE);
            ModelPartData head = torso.addChild("head", ModelPartBuilder.create().uv(0, 22).cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 1.0F, 8.0F).uv(52, 38).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 1.0F, 3.0F)
                .uv(32, 22).cuboid(-4.0F, -4.0F, -3.0F, 8.0F, 2.0F, 6.0F).uv(12, 12).cuboid(-3.0F, -4.0F, -4.0F, 6.0F, 2.0F, 8.0F, new Dilation(-0.01F)).uv(0, 38).cuboid(-3.0F, -6.0F, -2.0F, 6.0F, 2.0F, 4.0F).uv(32, 30).cuboid(-2.0F, -6.0F, -3.0F, 4.0F, 2.0F, 6.0F, new Dilation(-0.01F))
                .uv(20, 38).cuboid(-2.0F, -7.0F, -2.0F, 4.0F, 1.0F, 4.0F), ModelTransform.pivot(0.0F, -13.6F, 0.0F));
            head.addChild("knob", ModelPartBuilder.create().uv(60, 4).cuboid(-0.5F, -1.4F, -0.5F, 1.0F, 2.0F, 1.0F).uv(38, 43).cuboid(-1.0F, -2.2F, -1.0F, 2.0F, 1.0F, 2.0F), ModelTransform.pivot(0.0F, -7.0F, 0.0F));
            ModelPartData right = torso.addChild("right_arm", ModelPartBuilder.create().uv(40, 11).cuboid(-2.0F, -1.0F, -1.5F, 3.0F, 7.0F, 3.0F).uv(36, 38).cuboid(-2.5F, -1.6F, -2.0F, 4.0F, 1.0F, 4.0F), ModelTransform.pivot(-5.0F, -10.8F, 0.0F));
            ModelPartData rightFore = right.addChild("right_fore", ModelPartBuilder.create().uv(52, 30).cuboid(-1.5F, -0.5F, -1.5F, 3.0F, 5.0F, 3.0F, new Dilation(-0.08F)).uv(52, 42).cuboid(-1.5F, 3.6F, -1.5F, 3.0F, 1.0F, 3.0F, new Dilation(0.2F)).uv(0, 16).cuboid(-1.5F, 4.6F, -1.5F, 3.0F, 3.0F, 3.0F, new Dilation(0.05F))
                .uv(60, 7).cuboid(0.9F, 4.8F, -2.2F, 1.0F, 2.0F, 1.0F), ModelTransform.pivot(-0.5F, 5.6F, 0.0F));
            rightFore.addChild("right_finger", ModelPartBuilder.create().uv(60, 0).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.pivot(-0.6F, 7.2F, -0.8F));
            ModelPartData left = torso.addChild("left_arm", ModelPartBuilder.create().uv(40, 11).mirrored().cuboid(-1.0F, -1.0F, -1.5F, 3.0F, 7.0F, 3.0F).uv(36, 38).mirrored().cuboid(-1.5F, -1.6F, -2.0F, 4.0F, 1.0F, 4.0F), ModelTransform.pivot(5.0F, -10.8F, 0.0F));
            ModelPartData leftFore = left.addChild("left_fore", ModelPartBuilder.create().uv(52, 30).mirrored().cuboid(-1.5F, -0.5F, -1.5F, 3.0F, 5.0F, 3.0F, new Dilation(-0.08F)).uv(52, 42).mirrored().cuboid(-1.5F, 3.6F, -1.5F, 3.0F, 1.0F, 3.0F, new Dilation(0.2F))
                .uv(0, 16).mirrored().cuboid(-1.5F, 4.6F, -1.5F, 3.0F, 3.0F, 3.0F, new Dilation(0.05F)).uv(60, 7).mirrored().cuboid(-1.9F, 4.8F, -2.2F, 1.0F, 2.0F, 1.0F), ModelTransform.pivot(0.5F, 5.6F, 0.0F));
            leftFore.addChild("watch", ModelPartBuilder.create().uv(20, 43).cuboid(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 1.0F), ModelTransform.pivot(-0.2F, 6.4F, -1.4F));
            torso.addChild("right_tail", ModelPartBuilder.create().uv(52, 11).cuboid(-1.5F, 0.0F, -0.5F, 3.0F, 9.0F, 1.0F, new Dilation(0.1F)), ModelTransform.pivot(-1.9F, 0.4F, 1.8F));
            torso.addChild("left_tail", ModelPartBuilder.create().uv(52, 11).mirrored().cuboid(-1.5F, 0.0F, -0.5F, 3.0F, 9.0F, 1.0F, new Dilation(0.1F)), ModelTransform.pivot(1.9F, 0.4F, 1.8F));
            data.getRoot().addChild("right_leg", ModelPartBuilder.create().uv(0, 0).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 13.0F, 3.0F).uv(0, 31).cuboid(-1.5F, 12.0F, -3.0F, 3.0F, 2.0F, 5.0F, new Dilation(0.05F)), ModelTransform.pivot(-1.9F, 10.0F, 0.0F));
            data.getRoot().addChild("left_leg", ModelPartBuilder.create().uv(0, 0).mirrored().cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 13.0F, 3.0F).uv(0, 31).mirrored().cuboid(-1.5F, 12.0F, -3.0F, 3.0F, 2.0F, 5.0F, new Dilation(0.05F)), ModelTransform.pivot(1.9F, 10.0F, 0.0F));
            return TexturedModelData.of(data, 64, 64);
        }

        @Override
        public ModelPart getPart() {
            return this.root;
        }

        @Override
        public void setAngles(PorterEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
            this.root.traverse().forEach(ModelPart::resetTransform);
            this.rightFinger.visible = false;
            this.watch.visible = true;
            float breath = MathHelper.sin(age * 0.05F);
            // he does not nod like a man: the bell is level, whatever is said to it
            turn(this.head, headPitch * DEG * 0.5F, headYaw * DEG, 0.0F);
            float walk = MathHelper.cos(limbAngle * 0.6662F) * limbDistance;
            this.rightLeg.pitch = walk * 0.9F;
            this.leftLeg.pitch = -walk * 0.9F;
            // one hand behind the back; in the other the watch, which he looks at now and then
            turn(this.rightArm, 0.62F, 0.0F, 0.10F);
            turn(this.rightFore, -0.55F, 0.0F, -1.18F);
            float looks = rise(age % 260.0F - 150.0F, 12.0F, 70.0F, 14.0F);
            turn(this.leftArm, MathHelper.lerp(looks, -0.35F, -0.62F), 0.0F, -0.06F);
            turn(this.leftFore, MathHelper.lerp(looks, -1.20F, -1.55F), 0.0F, MathHelper.lerp(looks, 0.50F, 0.75F));
            this.head.pitch += looks * 0.34F;
            this.torso.pivotY += breath * 0.10F;
            this.rightTail.pitch = this.leftTail.pitch = 0.05F + breath * 0.02F + Math.abs(walk) * 0.35F;
            float t = e == null ? 0.0F : e.moodAge + (age - MathHelper.floor(age));
            switch (e == null ? PorterEntity.CALM : e.mood()) {
                case PorterEntity.BOWS -> {
                    float k = rise(t, 9.0F, 36.0F, 14.0F);
                    this.torso.pitch = k * 0.95F;
                    this.head.pitch = MathHelper.lerp(k, this.head.pitch, 0.25F);
                    to(this.leftArm, k, -0.75F, 0.0F, 0.10F);
                    to(this.leftFore, k, -1.35F, 0.0F, 0.95F);
                    // (his coat tails hang as before, whatever his back does)
                    this.rightTail.pitch -= k * 0.80F;
                    this.leftTail.pitch -= k * 0.80F;
                    // the bell gives a little ring of itself as he comes up
                    this.knob.pivotY += k * 0.7F;
                }
                case PorterEntity.WARNS -> {
                    float k = rise(t, 6.0F, 56.0F, 10.0F);
                    this.rightFinger.visible = k > 0.15F;
                    to(this.rightArm, k, -1.05F, 0.10F, 0.05F);
                    to(this.rightFore, k, -1.95F, 0.0F, 0.0F);
                    this.rightFore.roll += k * MathHelper.sin(t * 0.55F) * 0.16F;
                    this.head.pitch += k * 0.10F;
                    this.torso.pitch = k * 0.08F;
                }
                case PorterEntity.AFFRONTED -> {
                    // he turns his back; his arms are folded, and the bell trembles
                    float k = soft(t / 12.0F);
                    this.root.yaw = k * PI;
                    this.watch.visible = k < 0.5F;
                    to(this.rightArm, k, -0.78F, 0.0F, -0.05F);
                    to(this.rightFore, k, -0.95F, 0.0F, -1.20F);
                    to(this.leftArm, k, -0.92F, 0.0F, 0.05F);
                    to(this.leftFore, k, -0.75F, 0.0F, 1.20F);
                    turn(this.head, -0.12F, 0.0F, k * MathHelper.sin(t * 2.1F) * 0.02F * Math.max(0.2F, 1.0F - t / 60.0F));
                }
                case PorterEntity.HANDS -> {
                    float k = rise(t, 9.0F, 56.0F, 10.0F);
                    to(this.rightArm, k, -1.05F, -0.10F, 0.05F);
                    to(this.rightFore, k, -0.45F, 0.0F, -0.10F);
                    this.torso.pitch = k * 0.22F;
                    this.head.pitch += k * 0.12F;
                }
                default -> {
                }
            }
        }

        /** Goes to where the palm of his right hand is. */
        public void hand(MatrixStack m) {
            this.root.rotate(m);
            this.torso.rotate(m);
            this.rightArm.rotate(m);
            this.rightFore.rotate(m);
            m.translate(0.0F, 7.6F / 16.0F, -1.6F / 16.0F);
        }
    }

    // ------------------------------------------------------------------------------------------------ the bellhop

    /** Three suitcases one on another, each a little behind the one below in whatever it does; a cap; under the lid of the uppermost a pair of eyes. */
    public static final class Bellhop extends SinglePartEntityModel<BellhopEntity> {
        public static final EntityModelLayer LAYER = layer("hotel_bellhop");
        private final ModelPart root, low, mid, top, lid, cap, rightArm, rightFore, leftArm, leftFore, rightLeg, leftLeg;

        public Bellhop(ModelPart root) {
            this.root = root;
            this.low = root.getChild("low");
            this.mid = this.low.getChild("mid");
            this.top = this.mid.getChild("top");
            this.lid = this.top.getChild("lid");
            this.cap = this.lid.getChild("cap");
            this.rightArm = this.mid.getChild("right_arm");
            this.rightFore = this.rightArm.getChild("right_fore");
            this.leftArm = this.mid.getChild("left_arm");
            this.leftFore = this.leftArm.getChild("left_fore");
            this.rightLeg = root.getChild("right_leg");
            this.leftLeg = root.getChild("left_leg");
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData low = data.getRoot().addChild("low", ModelPartBuilder.create().uv(0, 0).cuboid(-6.0F, -6.0F, -4.0F, 12.0F, 6.0F, 8.0F), ModelTransform.pivot(0.0F, 18.0F, 0.0F));
            low.addChild("low_locks", ModelPartBuilder.create().uv(40, 11).cuboid(-4.5F, -4.5F, -4.6F, 2.0F, 2.0F, 1.0F).uv(26, 26).cuboid(2.5F, -4.5F, -4.6F, 2.0F, 2.0F, 1.0F).uv(26, 29).cuboid(-1.5F, -3.8F, -4.9F, 3.0F, 1.0F, 1.0F), ModelTransform.NONE);
            ModelPartData mid = low.addChild("mid", ModelPartBuilder.create().uv(0, 14).cuboid(-5.0F, -5.0F, -3.5F, 10.0F, 5.0F, 7.0F), ModelTransform.pivot(0.4F, -6.0F, 0.2F));
            mid.addChild("mid_locks", ModelPartBuilder.create().uv(0, 33).cuboid(-3.5F, -3.7F, -4.1F, 1.0F, 2.0F, 1.0F).uv(4, 33).cuboid(2.5F, -3.7F, -4.1F, 1.0F, 2.0F, 1.0F).uv(8, 33).cuboid(-1.0F, -3.3F, -4.3F, 2.0F, 1.0F, 1.0F), ModelTransform.NONE);
            ModelPartData top = mid.addChild("top", ModelPartBuilder.create().uv(34, 14).cuboid(-4.5F, -3.0F, -3.0F, 9.0F, 3.0F, 6.0F).uv(0, 26).cuboid(-4.0F, -4.8F, -2.4F, 8.0F, 2.0F, 5.0F), ModelTransform.pivot(-0.5F, -5.0F, -0.1F));
            top.addChild("eyes", ModelPartBuilder.create().uv(52, 31).cuboid(-3.0F, -4.9F, -2.9F, 2.0F, 2.0F, 1.0F).uv(58, 31).cuboid(1.0F, -4.9F, -2.9F, 2.0F, 2.0F, 1.0F), ModelTransform.NONE);
            ModelPartData lid = top.addChild("lid", ModelPartBuilder.create().uv(34, 23).cuboid(-4.5F, -2.0F, -6.0F, 9.0F, 2.0F, 6.0F, new Dilation(0.04F)).uv(14, 33).cuboid(-1.0F, -0.8F, -6.6F, 2.0F, 1.0F, 1.0F), ModelTransform.pivot(0.0F, -3.0F, 3.0F));
            ModelPartData cap = lid.addChild("cap", ModelPartBuilder.create().uv(48, 0).cuboid(-2.0F, -2.6F, -2.0F, 4.0F, 3.0F, 4.0F), ModelTransform.of(0.6F, -2.0F, -3.0F, 0.0F, 0.2F, 0.10F));
            cap.addChild("button", ModelPartBuilder.create().uv(20, 33).cuboid(-0.5F, -3.4F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.NONE);
            ModelPartData right = mid.addChild("right_arm", ModelPartBuilder.create().uv(48, 7).cuboid(-2.0F, -0.6F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.pivot(-4.8F, -4.0F, 0.0F));
            right.addChild("right_fore", ModelPartBuilder.create().uv(56, 7).cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(-0.1F)).uv(40, 8).cuboid(-1.0F, 2.4F, -1.0F, 2.0F, 1.0F, 2.0F, new Dilation(0.2F)).uv(40, 31).cuboid(-1.5F, 3.4F, -1.5F, 3.0F, 3.0F, 3.0F, new Dilation(-0.1F)), ModelTransform.pivot(-1.0F, 4.0F, 0.0F));
            ModelPartData left = mid.addChild("left_arm", ModelPartBuilder.create().uv(48, 7).mirrored().cuboid(0.0F, -0.6F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.pivot(4.8F, -4.0F, 0.0F));
            left.addChild("left_fore", ModelPartBuilder.create().uv(56, 7).mirrored().cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(-0.1F)).uv(40, 8).mirrored().cuboid(-1.0F, 2.4F, -1.0F, 2.0F, 1.0F, 2.0F, new Dilation(0.2F)).uv(40, 31).mirrored().cuboid(-1.5F, 3.4F, -1.5F, 3.0F, 3.0F, 3.0F, new Dilation(-0.1F)), ModelTransform.pivot(1.0F, 4.0F, 0.0F));
            data.getRoot().addChild("right_leg", ModelPartBuilder.create().uv(40, 0).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 6.0F, 2.0F).uv(26, 31).cuboid(-1.5F, 4.0F, -2.8F, 3.0F, 2.0F, 4.0F), ModelTransform.pivot(-2.6F, 18.0F, 0.0F));
            data.getRoot().addChild("left_leg", ModelPartBuilder.create().uv(40, 0).mirrored().cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 6.0F, 2.0F).uv(26, 31).mirrored().cuboid(-1.5F, 4.0F, -2.8F, 3.0F, 2.0F, 4.0F), ModelTransform.pivot(2.6F, 18.0F, 0.0F));
            return TexturedModelData.of(data, 64, 64);
        }

        @Override
        public ModelPart getPart() {
            return this.root;
        }

        @Override
        public void setAngles(BellhopEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
            this.root.traverse().forEach(ModelPart::resetTransform);
            int state = e == null ? BellhopEntity.IDLE : e.state();
            float t = e == null ? 0.0F : e.stateAge + (age - MathHelper.floor(age));
            float walk = MathHelper.clamp(limbDistance, 0.0F, 1.0F), step = limbAngle * 1.05F;
            this.rightLeg.pitch = MathHelper.cos(step) * 1.25F * walk;
            this.leftLeg.pitch = -MathHelper.cos(step) * 1.25F * walk;
            // up and down with every step; each case comes a little after the one it stands on
            float bob = Math.abs(MathHelper.sin(step)) * walk;
            this.low.pivotY -= bob * 1.2F;
            this.low.roll = MathHelper.sin(step) * 0.07F * walk + MathHelper.sin(age * 0.06F) * 0.015F;
            this.mid.pivotX += -MathHelper.sin(step - 0.7F) * 0.7F * walk + MathHelper.sin(age * 0.06F - 0.8F) * 0.12F;
            this.mid.pivotY -= Math.max(0.0F, MathHelper.sin(step * 2.0F - 1.2F)) * 0.55F * walk;
            this.mid.yaw = MathHelper.sin(age * 0.05F) * 0.04F;
            this.top.pivotX += -MathHelper.sin(step - 1.4F) * 0.9F * walk + MathHelper.sin(age * 0.06F - 1.6F) * 0.16F;
            this.top.pivotY -= Math.max(0.0F, MathHelper.sin(step * 2.0F - 2.0F)) * 0.8F * walk;
            // the uppermost turns to whom he looks at
            this.top.yaw = MathHelper.clamp(headYaw, -55.0F, 55.0F) * DEG;
            this.top.pitch = MathHelper.clamp(headPitch, -20.0F, 14.0F) * DEG * 0.4F;
            float lids = 0.30F + 0.03F * MathHelper.sin(age * 0.09F);
            float blink = age % 74.0F;
            if (blink < 5.0F) {
                lids *= Math.abs(blink - 2.5F) / 2.5F;
            }
            float swing = MathHelper.cos(step + PI) * 1.0F * walk;
            turn(this.rightArm, swing, 0.0F, 0.12F);
            turn(this.leftArm, -swing, 0.0F, -0.12F);
            this.rightFore.pitch = this.leftFore.pitch = -0.25F - walk * 0.7F;
            this.cap.pivotY -= Math.max(0.0F, MathHelper.sin(step * 2.0F - 2.6F)) * 0.7F * walk;
            switch (state) {
                case BellhopEntity.ASKS -> {
                    // a palm held out, and a foot that taps
                    float k = soft(t / 7.0F), nod = MathHelper.sin(t * 0.32F);
                    to(this.rightArm, k, -1.28F + nod * 0.05F, -0.12F, 0.0F);
                    to(this.rightFore, k, -0.12F, 0.0F, 0.0F);
                    this.top.pitch += k * 0.10F;
                    lids += k * (0.12F + 0.05F * nod);
                    if (t > 30.0F) {
                        this.leftLeg.pitch -= Math.max(0.0F, MathHelper.sin(t * 0.7F)) * 0.32F;
                    }
                    // before he has had enough the locks rattle
                    float worn = MathHelper.clamp((t - BellhopEntity.PATIENCE * 0.8F) / (BellhopEntity.PATIENCE * 0.2F), 0.0F, 1.0F);
                    this.mid.roll += MathHelper.sin(t * 1.9F) * 0.05F * worn;
                    this.top.roll += MathHelper.sin(t * 2.3F + 1.0F) * 0.07F * worn;
                }
                case BellhopEntity.CARRIES -> {
                    // both hands under a load that is not seen but well weighed
                    to(this.rightArm, 0.9F, -0.95F, -0.25F, 0.05F);
                    to(this.leftArm, 0.9F, -0.95F, 0.25F, -0.05F);
                    this.rightFore.pitch = this.leftFore.pitch = -0.35F;
                    this.low.pitch = -0.05F;
                }
                case BellhopEntity.POINTS -> {
                    float k = soft(t / 6.0F);
                    to(this.rightArm, k, -1.50F + MathHelper.sin(t * 0.5F) * 0.07F, 0.0F, 0.05F);
                    to(this.rightFore, k, 0.0F, 0.0F, 0.0F);
                    this.low.pivotY -= Math.max(0.0F, MathHelper.sin(t * 0.5F)) * 0.9F;
                    lids += 0.16F;
                }
                case BellhopEntity.WAITS -> this.tray(1.0F, t);
                case BellhopEntity.RUNS, BellhopEntity.SERVES -> {
                    if (e.serving()) {
                        this.tray(1.0F, t + 40.0F);
                        this.top.pitch += rise(t, 5.0F, 14.0F, 6.0F) * 0.14F;
                        break;
                    }
                    // held high over the cap, in both hands
                    float k = soft(t / 5.0F);
                    to(this.rightArm, k, -2.95F, 0.0F, -0.10F);
                    to(this.leftArm, k, -2.95F, 0.0F, 0.10F);
                    this.rightFore.pitch = this.leftFore.pitch = MathHelper.lerp(k, -0.3F, 0.10F);
                    this.rightFore.roll = 0.42F * k;
                    this.leftFore.roll = -0.42F * k;
                    lids += state == BellhopEntity.RUNS ? 0.24F : 0.05F;
                }
                case BellhopEntity.BOWS -> {
                    // the cases bow one after another, and the cap is lifted
                    this.low.pitch = rise(t, 7.0F, 30.0F, 8.0F) * 0.26F;
                    this.mid.pitch = rise(t - 2.0F, 7.0F, 28.0F, 8.0F) * 0.30F;
                    this.top.pitch = rise(t - 4.0F, 7.0F, 26.0F, 8.0F) * 0.30F;
                    float k = rise(t - 3.0F, 6.0F, 26.0F, 6.0F);
                    to(this.rightArm, k, -2.55F, 0.0F, -0.25F);
                    to(this.rightFore, k, -0.5F, 0.0F, 0.0F);
                    this.cap.pivotY -= k * 2.6F;
                    this.cap.roll += k * 0.30F;
                    lids *= 1.0F - k * 0.7F;
                }
                default -> {
                }
            }
            this.lid.pitch = -Math.max(0.0F, lids);
        }

        /** Both palms under a tray, held out level; he shifts from foot to foot while he waits. */
        private void tray(float k, float t) {
            to(this.rightArm, k, -1.12F, -0.16F, 0.06F);
            to(this.leftArm, k, -1.12F, 0.16F, -0.06F);
            to(this.rightFore, k, -0.36F, 0.0F, 0.0F);
            to(this.leftFore, k, -0.36F, 0.0F, 0.0F);
            float shift = MathHelper.sin(t * 0.09F);
            this.low.roll += shift * 0.03F;
            this.rightLeg.pitch -= Math.max(0.0F, shift) * 0.12F;
            this.leftLeg.pitch -= Math.max(0.0F, -shift) * 0.12F;
        }

        /** Between his hands, over the cap or before him. */
        public void load(MatrixStack m, boolean high) {
            this.root.rotate(m);
            this.low.rotate(m);
            this.mid.rotate(m);
            m.translate(0.0F, (high ? -17.6F : -2.0F) / 16.0F, (high ? -0.5F : -8.0F) / 16.0F);
        }
    }

    // ------------------------------------------------------------------------------------------------ the cart

    /** The luggage cart: a deck of brass and red carpet, a cage of hoops over it, a lantern that swings, somebody's trunks; and at its back a coat on a hanger, which nobody is in. */
    public static final class Cart extends SinglePartEntityModel<CartEntity> {
        public static final EntityModelLayer LAYER = layer("hotel_cart");
        private final ModelPart root, body, lantern, coat, sleeveRight, sleeveLeft, load;
        private final ModelPart[] wheels = new ModelPart[4];

        public Cart(ModelPart root) {
            this.root = root;
            this.body = root.getChild("body");
            this.lantern = this.body.getChild("lantern");
            this.coat = this.body.getChild("coat");
            this.sleeveRight = this.coat.getChild("right_sleeve");
            this.sleeveLeft = this.coat.getChild("left_sleeve");
            this.load = this.body.getChild("load");
            for (int i = 0; i < 4; i++) {
                this.wheels[i] = root.getChild("wheel" + i);
            }
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData body = data.getRoot().addChild("body", ModelPartBuilder.create().uv(50, 25).cuboid(-7.0F, 17.0F, -11.0F, 14.0F, 2.0F, 22.0F).uv(0, 0).cuboid(-8.0F, 18.0F, -12.0F, 16.0F, 1.0F, 24.0F, new Dilation(-0.05F)), ModelTransform.NONE);
            body.addChild("front_hoop", ModelPartBuilder.create().uv(122, 0).cuboid(-7.0F, -2.0F, -11.0F, 1.0F, 19.0F, 1.0F).uv(122, 20).mirrored().cuboid(6.0F, -2.0F, -11.0F, 1.0F, 19.0F, 1.0F).uv(32, 76).cuboid(-6.4F, -4.0F, -11.0F, 2.0F, 3.0F, 1.0F, new Dilation(-0.05F))
                .uv(122, 79).mirrored().cuboid(4.4F, -4.0F, -11.0F, 2.0F, 3.0F, 1.0F, new Dilation(-0.05F)).uv(76, 80).cuboid(-5.0F, -5.0F, -11.0F, 10.0F, 1.0F, 1.0F), ModelTransform.NONE);
            body.addChild("back_hoop", ModelPartBuilder.create().uv(122, 40).cuboid(-7.0F, -2.0F, 10.0F, 1.0F, 19.0F, 1.0F).uv(92, 49).mirrored().cuboid(6.0F, -2.0F, 10.0F, 1.0F, 19.0F, 1.0F).uv(64, 80).cuboid(-6.4F, -4.0F, 10.0F, 2.0F, 3.0F, 1.0F, new Dilation(-0.05F))
                .uv(70, 80).mirrored().cuboid(4.4F, -4.0F, 10.0F, 2.0F, 3.0F, 1.0F, new Dilation(-0.05F)).uv(76, 82).cuboid(-5.0F, -5.0F, 10.0F, 10.0F, 1.0F, 1.0F), ModelTransform.NONE);
            body.addChild("ridge", ModelPartBuilder.create().uv(0, 25).cuboid(-0.5F, -5.6F, -12.0F, 1.0F, 1.0F, 24.0F).uv(80, 21).cuboid(-1.0F, -6.2F, -13.0F, 2.0F, 2.0F, 2.0F).uv(88, 21).cuboid(-1.0F, -6.2F, 11.0F, 2.0F, 2.0F, 2.0F), ModelTransform.NONE);
            body.addChild("rail", ModelPartBuilder.create().uv(80, 0).cuboid(-7.0F, 8.0F, -10.0F, 1.0F, 1.0F, 20.0F, new Dilation(-0.1F)).uv(50, 49).mirrored().cuboid(6.0F, 8.0F, -10.0F, 1.0F, 1.0F, 20.0F, new Dilation(-0.1F)), ModelTransform.NONE);
            ModelPartData lantern = body.addChild("lantern", ModelPartBuilder.create().uv(118, 49).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F).uv(32, 80).cuboid(-2.0F, 1.6F, -2.0F, 4.0F, 1.0F, 4.0F).uv(20, 76).cuboid(-1.5F, 2.6F, -1.5F, 3.0F, 4.0F, 3.0F).uv(48, 80).cuboid(-2.0F, 6.2F, -2.0F, 4.0F, 1.0F, 4.0F), ModelTransform.pivot(0.0F, -4.8F, -9.0F));
            lantern.addChild("flame", ModelPartBuilder.create().uv(118, 52).cuboid(-0.5F, 3.6F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.NONE);
            ModelPartData load = body.addChild("load", ModelPartBuilder.create().uv(0, 50).cuboid(-5.5F, 8.0F, 2.0F, 11.0F, 9.0F, 7.0F), ModelTransform.NONE);
            load.addChild("case", ModelPartBuilder.create().uv(98, 70).cuboid(-4.5F, -4.0F, -2.5F, 9.0F, 4.0F, 5.0F), ModelTransform.of(0.3F, 8.0F, 5.6F, 0.0F, 0.13F, 0.0F));
            load.addChild("hatbox", ModelPartBuilder.create().uv(0, 76).cuboid(-2.5F, -4.0F, -2.5F, 5.0F, 4.0F, 5.0F).uv(98, 79).cuboid(-3.0F, -4.4F, -3.0F, 6.0F, 1.0F, 6.0F, new Dilation(-0.1F)), ModelTransform.of(-3.6F, 17.0F, -7.4F, 0.0F, -0.25F, 0.0F));
            load.addChild("bag", ModelPartBuilder.create().uv(0, 66).cuboid(-2.0F, -4.0F, -3.0F, 4.0F, 4.0F, 6.0F).uv(120, 60).cuboid(-0.5F, -5.4F, -1.5F, 1.0F, 2.0F, 3.0F), ModelTransform.of(4.0F, 17.0F, -6.4F, 0.0F, 0.18F, 0.0F));
            ModelPartData coat = body.addChild("coat", ModelPartBuilder.create().uv(118, 55).cuboid(-0.5F, -1.4F, -0.5F, 1.0F, 2.0F, 1.0F).uv(20, 66).cuboid(-3.5F, 0.4F, -1.5F, 7.0F, 7.0F, 3.0F).uv(96, 60).cuboid(-4.0F, 7.0F, -2.0F, 8.0F, 6.0F, 4.0F), ModelTransform.pivot(0.0F, -4.0F, 8.4F));
            coat.addChild("right_sleeve", ModelPartBuilder.create().uv(96, 49).cuboid(-1.5F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F, new Dilation(0.05F)), ModelTransform.pivot(-3.6F, 0.8F, 0.0F));
            coat.addChild("left_sleeve", ModelPartBuilder.create().uv(96, 49).mirrored().cuboid(-0.5F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F, new Dilation(0.05F)), ModelTransform.pivot(3.6F, 0.8F, 0.0F));
            data.getRoot().addChild("wheel0", ModelPartBuilder.create().uv(40, 60).cuboid(-0.5F, -3.0F, -2.0F, 1.0F, 6.0F, 4.0F).uv(104, 49).cuboid(-0.5F, -2.0F, -3.0F, 1.0F, 4.0F, 6.0F, new Dilation(-0.01F)).uv(96, 21).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new Dilation(-0.1F)), ModelTransform.pivot(-6.0F, 21.0F, -8.0F));
            data.getRoot().addChild("wheel1", ModelPartBuilder.create().uv(68, 70).mirrored().cuboid(-0.5F, -3.0F, -2.0F, 1.0F, 6.0F, 4.0F).uv(36, 50).mirrored().cuboid(-0.5F, -2.0F, -3.0F, 1.0F, 4.0F, 6.0F, new Dilation(-0.01F)).uv(104, 21).mirrored().cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new Dilation(-0.1F)), ModelTransform.pivot(6.0F, 21.0F, -8.0F));
            data.getRoot().addChild("wheel2", ModelPartBuilder.create().uv(78, 70).cuboid(-0.5F, -3.0F, -2.0F, 1.0F, 6.0F, 4.0F).uv(40, 70).cuboid(-0.5F, -2.0F, -3.0F, 1.0F, 4.0F, 6.0F, new Dilation(-0.01F)).uv(112, 21).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new Dilation(-0.1F)), ModelTransform.pivot(-6.0F, 21.0F, 8.0F));
            data.getRoot().addChild("wheel3", ModelPartBuilder.create().uv(88, 70).mirrored().cuboid(-0.5F, -3.0F, -2.0F, 1.0F, 6.0F, 4.0F).uv(54, 70).mirrored().cuboid(-0.5F, -2.0F, -3.0F, 1.0F, 4.0F, 6.0F, new Dilation(-0.01F)).uv(120, 65).mirrored().cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new Dilation(-0.1F)), ModelTransform.pivot(6.0F, 21.0F, 8.0F));
            return TexturedModelData.of(data, 128, 128);
        }

        @Override
        public ModelPart getPart() {
            return this.root;
        }

        @Override
        public void setAngles(CartEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
            this.root.traverse().forEach(ModelPart::resetTransform);
            float delta = age - MathHelper.floor(age);
            float roll = e == null ? 0.0F : MathHelper.lerp(delta, e.rollBefore, e.roll);
            float speed = e == null ? 0.0F : MathHelper.clamp((e.roll - e.rollBefore) / 1.5F, -1.0F, 1.0F);
            for (ModelPart w : this.wheels) {
                w.pitch = -roll;
            }
            float rattle = Math.min(1.0F, Math.abs(speed));
            this.body.roll = MathHelper.sin(age * 1.7F) * 0.008F * rattle;
            this.body.pivotY = Math.abs(MathHelper.sin(age * 1.3F)) * -0.25F * rattle;
            this.lantern.pitch = MathHelper.sin(age * 0.42F) * (0.06F + 0.20F * rattle) + speed * 0.28F;
            this.lantern.roll = MathHelper.sin(age * 0.31F + 1.0F) * (0.04F + 0.14F * rattle);
            this.coat.pitch = MathHelper.sin(age * 0.23F) * (0.03F + 0.06F * rattle) + speed * 0.14F;
            this.coat.roll = MathHelper.sin(age * 0.17F + 2.0F) * (0.02F + 0.05F * rattle);
            // an empty sleeve waves
            this.sleeveRight.pitch = speed * 0.25F + MathHelper.sin(age * 0.29F) * (0.05F + 0.22F * rattle);
            this.sleeveRight.roll = 0.08F + Math.max(0.0F, MathHelper.sin(age * 0.11F)) * 0.28F * rattle;
            this.sleeveLeft.pitch = speed * 0.25F + MathHelper.sin(age * 0.27F + 1.4F) * (0.05F + 0.18F * rattle);
            this.sleeveLeft.roll = -0.08F;
            this.load.pivotY = Math.max(0.0F, MathHelper.sin(age * 1.3F - 0.6F)) * -0.30F * rattle;
        }
    }

    // ------------------------------------------------------------------------------------------------ the Liftman

    /** A cap with a peak and two white gloves, and nobody between them. */
    public static final class Liftman extends SinglePartEntityModel<LiftmanEntity> {
        public static final EntityModelLayer LAYER = layer("hotel_liftman");
        private final ModelPart root, cap, right, rightFingers, left, leftFingers;

        public Liftman(ModelPart root) {
            this.root = root;
            this.cap = root.getChild("cap");
            this.right = root.getChild("right_hand");
            this.rightFingers = this.right.getChild("right_fingers");
            this.left = root.getChild("left_hand");
            this.leftFingers = this.left.getChild("left_fingers");
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData cap = data.getRoot().addChild("cap", ModelPartBuilder.create().uv(0, 12).cuboid(-4.0F, -2.0F, -4.0F, 8.0F, 3.0F, 8.0F).uv(0, 0).cuboid(-5.0F, -4.0F, -5.0F, 10.0F, 2.0F, 10.0F, new Dilation(-0.1F)), ModelTransform.pivot(0.0F, -3.0F, 0.0F));
            cap.addChild("peak", ModelPartBuilder.create().uv(40, 6).cuboid(-3.5F, 0.0F, -3.0F, 7.0F, 1.0F, 3.0F), ModelTransform.of(0.0F, 0.2F, -3.9F, 0.35F, 0.0F, 0.0F));
            cap.addChild("badge", ModelPartBuilder.create().uv(52, 10).cuboid(-1.0F, -3.4F, -5.6F, 2.0F, 2.0F, 1.0F), ModelTransform.NONE);
            ModelPartData right = data.getRoot().addChild("right_hand", ModelPartBuilder.create().uv(40, 0).cuboid(-2.0F, -1.0F, -1.0F, 4.0F, 4.0F, 2.0F).uv(40, 10).cuboid(-2.0F, -2.6F, -1.0F, 4.0F, 2.0F, 2.0F, new Dilation(0.3F)), ModelTransform.pivot(-6.5F, 9.0F, -2.0F));
            right.addChild("right_fingers", ModelPartBuilder.create().uv(60, 0).cuboid(-2.0F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.03F)).uv(52, 0).cuboid(-1.0F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new Dilation(-0.03F)).uv(56, 0).cuboid(0.0F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new Dilation(-0.03F))
                .uv(60, 4).cuboid(1.0F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.03F)), ModelTransform.pivot(0.0F, 2.8F, 0.0F));
            right.addChild("right_thumb", ModelPartBuilder.create().uv(60, 8).cuboid(0.0F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(0.05F)), ModelTransform.of(1.7F, 0.0F, -0.3F, -0.2F, 0.0F, -0.55F));
            ModelPartData left = data.getRoot().addChild("left_hand", ModelPartBuilder.create().uv(40, 0).mirrored().cuboid(-2.0F, -1.0F, -1.0F, 4.0F, 4.0F, 2.0F).uv(40, 10).mirrored().cuboid(-2.0F, -2.6F, -1.0F, 4.0F, 2.0F, 2.0F, new Dilation(0.3F)), ModelTransform.pivot(6.5F, 9.0F, -2.0F));
            left.addChild("left_fingers", ModelPartBuilder.create().uv(60, 0).mirrored().cuboid(1.0F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.03F)).uv(52, 0).mirrored().cuboid(0.0F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new Dilation(-0.03F)).uv(56, 0).mirrored().cuboid(-1.0F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new Dilation(-0.03F))
                .uv(60, 4).mirrored().cuboid(-2.0F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.03F)), ModelTransform.pivot(0.0F, 2.8F, 0.0F));
            left.addChild("left_thumb", ModelPartBuilder.create().uv(60, 8).mirrored().cuboid(-1.0F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(0.05F)), ModelTransform.of(-1.7F, 0.0F, -0.3F, -0.2F, 0.0F, 0.55F));
            return TexturedModelData.of(data, 64, 32);
        }

        @Override
        public ModelPart getPart() {
            return this.root;
        }

        @Override
        public void setAngles(LiftmanEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
            this.root.traverse().forEach(ModelPart::resetTransform);
            float k = e == null ? 0.0F : soft(MathHelper.lerp(age - MathHelper.floor(age), e.askedBefore, e.asked)), breath = MathHelper.sin(age * 0.06F);
            turn(this.cap, headPitch * DEG * 0.6F, headYaw * DEG, MathHelper.sin(age * 0.021F) * 0.04F);
            this.cap.pivotY += breath * 0.35F;
            // one hand by his side, as on the lever; now and then it goes up and sets the cap straight
            float sets = rise(age % 330.0F - 240.0F, 14.0F, 52.0F, 14.0F) * (1.0F - k);
            this.right.pivotY += breath * 0.45F;
            this.left.pivotY += MathHelper.sin(age * 0.06F + 0.9F) * 0.45F;
            turn(this.right, -0.12F, 0.0F, 0.06F);
            turn(this.left, -0.12F, 0.0F, -0.06F);
            this.right.pivotX = MathHelper.lerp(sets, this.right.pivotX, -3.4F);
            this.right.pivotY = MathHelper.lerp(sets, this.right.pivotY, 0.6F);
            this.right.pivotZ = MathHelper.lerp(sets, this.right.pivotZ, -7.4F);
            to(this.right, sets, 0.44F, 0.0F, PI - 0.25F);
            // for a tip the left one is held out, palm up, and the fingers beckon
            this.left.pivotX = MathHelper.lerp(k, this.left.pivotX, 4.0F);
            this.left.pivotY = MathHelper.lerp(k, this.left.pivotY, 7.5F);
            this.left.pivotZ = MathHelper.lerp(k, this.left.pivotZ, -8.0F);
            to(this.left, k, -1.50F, 0.0F, PI);
            this.leftFingers.pitch = 0.18F + 0.25F * (1.0F - k) + k * Math.max(0.0F, MathHelper.sin(age * 0.22F)) * 0.75F;
            this.rightFingers.pitch = 0.30F + sets * 0.35F;
        }
    }

    // ------------------------------------------------------------------------------------------------ the cat

    /** The cat without a number. */
    public static final class Cat extends SinglePartEntityModel<HotelCatEntity> {
        public static final EntityModelLayer LAYER = layer("hotel_cat");
        private final ModelPart root, chest, hips, head, jaw, earRight, earLeft, tail, tailMid, tailTip;
        private final ModelPart[] fore = new ModelPart[2], hind = new ModelPart[2], paw = new ModelPart[2];

        public Cat(ModelPart root) {
            this.root = root;
            this.chest = root.getChild("chest");
            this.hips = this.chest.getChild("hips");
            this.head = this.chest.getChild("head");
            this.jaw = this.head.getChild("jaw");
            this.earRight = this.head.getChild("right_ear");
            this.earLeft = this.head.getChild("left_ear");
            this.tail = this.hips.getChild("tail");
            this.tailMid = this.tail.getChild("tail_mid");
            this.tailTip = this.tailMid.getChild("tail_tip");
            this.fore[0] = this.chest.getChild("right_fore");
            this.fore[1] = this.chest.getChild("left_fore");
            this.hind[0] = this.hips.getChild("right_hind");
            this.hind[1] = this.hips.getChild("left_hind");
            this.paw[0] = this.hind[0].getChild("right_paw");
            this.paw[1] = this.hind[1].getChild("left_paw");
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData chest = data.getRoot().addChild("chest", ModelPartBuilder.create().uv(22, 0).cuboid(-2.0F, -2.0F, -5.0F, 4.0F, 5.0F, 6.0F, new Dilation(0.1F)), ModelTransform.pivot(0.0F, 16.6F, -0.5F));
            chest.addChild("collar", ModelPartBuilder.create().uv(54, 17).cuboid(-2.0F, -2.6F, -5.4F, 4.0F, 4.0F, 1.0F, new Dilation(0.25F)).uv(36, 11).cuboid(-1.0F, 1.0F, -6.4F, 2.0F, 2.0F, 1.0F, new Dilation(-0.1F)), ModelTransform.NONE);
            ModelPartData hips = chest.addChild("hips", ModelPartBuilder.create().uv(0, 0).cuboid(-2.0F, -2.0F, -1.0F, 4.0F, 5.0F, 7.0F), ModelTransform.pivot(0.0F, 0.0F, 1.0F));
            ModelPartData head = chest.addChild("head", ModelPartBuilder.create().uv(42, 0).cuboid(-2.5F, -3.0F, -3.5F, 5.0F, 4.0F, 5.0F).uv(26, 18).cuboid(-1.5F, -1.0F, -4.5F, 3.0F, 1.0F, 2.0F), ModelTransform.pivot(0.0F, -2.2F, -5.0F));
            head.addChild("jaw", ModelPartBuilder.create().uv(36, 18).cuboid(-1.0F, 0.0F, -2.0F, 2.0F, 1.0F, 2.0F), ModelTransform.pivot(0.0F, 0.0F, -2.4F));
            head.addChild("right_ear", ModelPartBuilder.create().uv(36, 14).cuboid(-1.0F, -2.0F, -0.5F, 2.0F, 2.0F, 1.0F), ModelTransform.pivot(-1.5F, -2.8F, -0.4F));
            head.addChild("left_ear", ModelPartBuilder.create().uv(36, 14).mirrored().cuboid(-1.0F, -2.0F, -0.5F, 2.0F, 2.0F, 1.0F), ModelTransform.pivot(1.5F, -2.8F, -0.4F));
            chest.addChild("right_fore", ModelPartBuilder.create().uv(54, 9).cuboid(-1.0F, -0.6F, -1.0F, 2.0F, 6.0F, 2.0F, new Dilation(-0.05F)).uv(44, 18).cuboid(-1.0F, 4.4F, -1.8F, 2.0F, 1.0F, 1.0F, new Dilation(-0.05F)), ModelTransform.pivot(-1.1F, 2.0F, -3.4F));
            chest.addChild("left_fore", ModelPartBuilder.create().uv(54, 9).mirrored().cuboid(-1.0F, -0.6F, -1.0F, 2.0F, 6.0F, 2.0F, new Dilation(-0.05F)).uv(44, 18).mirrored().cuboid(-1.0F, 4.4F, -1.8F, 2.0F, 1.0F, 1.0F, new Dilation(-0.05F)), ModelTransform.pivot(1.1F, 2.0F, -3.4F));
            ModelPartData rightHind = hips.addChild("right_hind", ModelPartBuilder.create().uv(42, 9).cuboid(-1.0F, -1.4F, -2.0F, 2.0F, 5.0F, 4.0F, new Dilation(-0.1F)), ModelTransform.pivot(-1.5F, 1.2F, 3.6F));
            rightHind.addChild("right_paw", ModelPartBuilder.create().uv(14, 12).cuboid(-1.0F, -0.4F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(-0.15F)).uv(0, 19).cuboid(-1.0F, 2.3F, -1.8F, 2.0F, 1.0F, 1.0F, new Dilation(-0.05F)), ModelTransform.pivot(0.0F, 3.0F, 0.8F));
            ModelPartData leftHind = hips.addChild("left_hind", ModelPartBuilder.create().uv(42, 9).mirrored().cuboid(-1.0F, -1.4F, -2.0F, 2.0F, 5.0F, 4.0F, new Dilation(-0.1F)), ModelTransform.pivot(1.5F, 1.2F, 3.6F));
            leftHind.addChild("left_paw", ModelPartBuilder.create().uv(14, 12).mirrored().cuboid(-1.0F, -0.4F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(-0.15F)).uv(0, 19).mirrored().cuboid(-1.0F, 2.3F, -1.8F, 2.0F, 1.0F, 1.0F, new Dilation(-0.05F)), ModelTransform.pivot(0.0F, 3.0F, 0.8F));
            ModelPartData tail = hips.addChild("tail", ModelPartBuilder.create().uv(22, 11).cuboid(-1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 5.0F, new Dilation(-0.35F)), ModelTransform.pivot(0.0F, -1.2F, 5.6F));
            ModelPartData tailMid = tail.addChild("tail_mid", ModelPartBuilder.create().uv(0, 12).cuboid(-1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 5.0F, new Dilation(-0.38F)), ModelTransform.pivot(0.0F, 0.0F, 4.0F));
            tailMid.addChild("tail_tip", ModelPartBuilder.create().uv(14, 18).cuboid(-1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 4.0F, new Dilation(-0.42F)), ModelTransform.pivot(0.0F, 0.0F, 4.0F));
            return TexturedModelData.of(data, 64, 32);
        }

        @Override
        public ModelPart getPart() {
            return this.root;
        }

        @Override
        public void setAngles(HotelCatEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
            this.root.traverse().forEach(ModelPart::resetTransform);
            int state = e == null ? HotelCatEntity.WALKS : e.state();
            float slow = MathHelper.sin(age * 0.045F);
            turn(this.head, headPitch * DEG, headYaw * DEG, 0.0F);
            // an ear turns by itself now and then
            this.earRight.yaw = Math.max(0.0F, MathHelper.sin(age * 0.07F) - 0.93F) * 6.0F;
            this.earLeft.yaw = -Math.max(0.0F, MathHelper.sin(age * 0.053F + 2.0F) - 0.94F) * 6.0F;
            switch (state) {
                case HotelCatEntity.SITS -> {
                    this.chest.pivotY = 16.2F;
                    this.chest.pivotZ = 0.4F;
                    this.chest.pitch = -0.78F;
                    this.hips.pitch = -0.34F;
                    this.hips.pivotY += 0.5F;
                    this.head.pitch += 0.78F;
                    this.head.pivotY -= 0.6F;
                    for (int i = 0; i < 2; i++) {
                        this.fore[i].pitch = 0.78F;
                        this.fore[i].pivotY = 2.6F;
                        this.fore[i].pivotZ = -3.0F;
                        this.hind[i].pitch = 0.30F;
                        this.hind[i].roll = i == 0 ? 0.10F : -0.10F;
                        this.paw[i].pitch = 0.80F;
                        this.paw[i].pivotY = 2.0F;
                        this.paw[i].pivotZ = -0.4F;
                    }
                    // the tail is laid round the feet, and its tip taps
                    turn(this.tail, 1.02F, 0.85F, 0.0F);
                    turn(this.tailMid, 0.05F, 1.05F, 0.0F);
                    turn(this.tailTip, 0.0F, 0.85F + 0.25F * MathHelper.sin(age * 0.12F), Math.max(0.0F, MathHelper.sin(age * 0.09F)) * 0.3F);
                    this.chest.pivotY += slow * 0.05F;
                }
                case HotelCatEntity.SLEEPS -> {
                    // wound up into a ring
                    float breath = MathHelper.sin(age * 0.035F);
                    this.chest.pivotY = 21.0F + breath * 0.10F;
                    this.chest.pivotX = -0.6F;
                    this.chest.pivotZ = -1.0F;
                    this.chest.yaw = 0.62F;
                    this.hips.yaw = -1.25F;
                    this.hips.yScale = 1.0F + breath * 0.025F;
                    turn(this.head, 0.12F, 0.95F, -0.22F);
                    this.head.pivotY = 0.6F;
                    this.head.pivotX = 0.8F;
                    this.head.pivotZ = -4.0F;
                    // the paws are tucked in under the breast
                    this.fore[0].pitch = this.fore[1].pitch = 1.42F;
                    for (int i = 0; i < 2; i++) {
                        this.fore[i].pivotY = 1.8F;
                        this.fore[i].pivotZ = -4.4F;
                        this.hind[i].pitch = -1.05F;
                        this.hind[i].pivotY = 0.8F;
                        this.paw[i].pitch = 0.9F;
                    }
                    turn(this.tail, -0.30F, -1.25F, 0.0F);
                    turn(this.tailMid, 0.10F, -1.05F, 0.0F);
                    turn(this.tailTip, 0.0F, -0.75F + 0.10F * MathHelper.sin(age * 0.05F), 0.0F);
                    this.tail.pivotY = 1.4F;
                    this.earRight.roll = -0.2F;
                    this.earLeft.roll = 0.2F;
                }
                case HotelCatEntity.HISSES -> {
                    // the back goes up, and the tail is as thick again
                    float k = soft((e == null ? 9.0F : e.stateAge + age - MathHelper.floor(age)) / 5.0F), shiver = MathHelper.sin(age * 2.7F) * 0.02F * k;
                    this.chest.pivotY -= 1.6F * k;
                    this.chest.pitch = 0.42F * k;
                    this.hips.pitch = -0.86F * k;
                    this.hips.pivotY -= 0.4F * k;
                    this.head.pitch = headPitch * DEG - 0.32F * k;
                    this.head.pivotY += 1.0F * k;
                    this.jaw.pitch = 0.75F * k;
                    this.earRight.roll = -0.75F * k;
                    this.earLeft.roll = 0.75F * k;
                    this.earRight.pitch = this.earLeft.pitch = -0.5F * k;
                    for (int i = 0; i < 2; i++) {
                        float s = i == 0 ? 1.0F : -1.0F;
                        this.fore[i].pitch = -0.42F * k - 0.10F * s;
                        this.fore[i].pivotY += 1.0F * k;
                        this.hind[i].pitch = 0.40F * k + 0.10F * s;
                        this.paw[i].pitch = 0.05F * k;
                    }
                    turn(this.tail, 1.55F * k, shiver * 3.0F, 0.0F);
                    turn(this.tailMid, 0.35F * k, 0.0F, 0.0F);
                    turn(this.tailTip, -0.55F * k, 0.0F, 0.0F);
                    // (what hangs on a part grows with it)
                    this.tail.xScale = this.tail.yScale = 1.0F + 0.9F * k;
                    this.root.pivotX = shiver * 6.0F;
                }
                default -> {
                    float step = limbAngle * 0.95F, w = Math.min(1.0F, limbDistance * 1.3F);
                    for (int i = 0; i < 2; i++) {
                        float s = i == 0 ? 0.0F : PI;
                        this.fore[i].pitch = MathHelper.cos(step + s) * 0.75F * w;
                        this.hind[i].pitch = MathHelper.cos(step + s + PI * 0.75F) * 0.65F * w - 0.20F;
                        this.paw[i].pitch = 0.32F + Math.max(0.0F, MathHelper.sin(step + s + PI * 0.75F)) * 0.6F * w;
                        this.paw[i].pivotY = 2.9F;
                    }
                    this.chest.roll = MathHelper.sin(step) * 0.05F * w;
                    this.hips.yaw = MathHelper.sin(step) * 0.10F * w;
                    turn(this.tail, 0.95F, MathHelper.sin(age * 0.06F) * 0.20F, 0.0F);
                    turn(this.tailMid, 0.25F, MathHelper.sin(age * 0.06F - 0.8F) * 0.26F, 0.0F);
                    turn(this.tailTip, -0.70F, MathHelper.sin(age * 0.06F - 1.6F) * 0.35F, 0.0F);
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ the dancers

    /** Two shadows waltzing as one: he in a tailcoat, she in a skirt as wide as she is tall. Below they run out into nothing. */
    public static final class Dancers extends SinglePartEntityModel<DancerEntity> {
        public static final EntityModelLayer LAYER = layer("hotel_dancer");
        private final ModelPart root, he, she, hisHead, herHead, hisRight, hisLeft, herRight, herLeft, skirt, hem, hisTails, hisLegRight, hisLegLeft;

        public Dancers(ModelPart root) {
            super(net.minecraft.client.render.RenderLayer::getEntityTranslucent);
            this.root = root;
            this.he = root.getChild("he");
            this.she = root.getChild("she");
            this.hisHead = this.he.getChild("his_head");
            this.hisRight = this.he.getChild("his_right");
            this.hisLeft = this.he.getChild("his_left");
            this.hisTails = this.he.getChild("his_tails");
            this.hisLegRight = this.he.getChild("his_leg_right");
            this.hisLegLeft = this.he.getChild("his_leg_left");
            this.herHead = this.she.getChild("her_head");
            this.herRight = this.she.getChild("her_right");
            this.herLeft = this.she.getChild("her_left");
            this.skirt = this.she.getChild("skirt");
            this.hem = this.skirt.getChild("hem");
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData he = data.getRoot().addChild("he", ModelPartBuilder.create().uv(20, 27).cuboid(-3.5F, -5.0F, -2.0F, 7.0F, 6.0F, 4.0F).uv(20, 17).cuboid(-4.0F, -11.0F, -2.0F, 8.0F, 6.0F, 4.0F, new Dilation(0.15F)), ModelTransform.pivot(0.0F, 11.0F, 5.0F));
            he.addChild("his_head", ModelPartBuilder.create().uv(104, 15).cuboid(-3.0F, -6.0F, -3.0F, 6.0F, 6.0F, 6.0F).uv(42, 29).cuboid(-3.0F, -6.5F, -2.5F, 6.0F, 3.0F, 6.0F, new Dilation(0.2F)).uv(0, 37).cuboid(-1.5F, -0.5F, -1.5F, 3.0F, 2.0F, 3.0F), ModelTransform.pivot(0.0F, -11.8F, 0.0F));
            he.addChild("his_right", ModelPartBuilder.create().uv(116, 0).cuboid(-2.5F, -1.0F, -1.5F, 3.0F, 11.0F, 3.0F), ModelTransform.pivot(-4.4F, -10.0F, 0.0F));
            he.addChild("his_left", ModelPartBuilder.create().uv(116, 0).mirrored().cuboid(-0.5F, -1.0F, -1.5F, 3.0F, 11.0F, 3.0F), ModelTransform.pivot(4.4F, -10.0F, 0.0F));
            he.addChild("his_tails", ModelPartBuilder.create().uv(44, 17).cuboid(-3.5F, 0.0F, -0.5F, 3.0F, 8.0F, 1.0F).uv(92, 28).mirrored().cuboid(0.5F, 0.0F, -0.5F, 3.0F, 8.0F, 1.0F), ModelTransform.pivot(0.0F, 0.0F, 1.8F));
            he.addChild("his_leg_right", ModelPartBuilder.create().uv(104, 0).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F), ModelTransform.pivot(-1.8F, 0.8F, 0.0F));
            he.addChild("his_leg_left", ModelPartBuilder.create().uv(104, 0).mirrored().cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F), ModelTransform.pivot(1.8F, 0.8F, 0.0F));
            ModelPartData she = data.getRoot().addChild("she", ModelPartBuilder.create().uv(100, 36).cuboid(-2.5F, -4.0F, -1.5F, 5.0F, 4.0F, 3.0F).uv(0, 28).cuboid(-3.0F, -9.0F, -2.0F, 6.0F, 5.0F, 4.0F), ModelTransform.pivot(0.0F, 11.0F, -4.0F));
            she.addChild("her_head", ModelPartBuilder.create().uv(0, 17).cuboid(-2.5F, -6.0F, -3.0F, 5.0F, 6.0F, 5.0F).uv(66, 29).cuboid(-2.5F, -6.4F, -2.4F, 5.0F, 4.0F, 5.0F, new Dilation(0.25F)).uv(116, 36).cuboid(-1.5F, -8.6F, 0.2F, 3.0F, 3.0F, 3.0F).uv(12, 37).cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.pivot(0.0F, -9.8F, 0.0F));
            she.addChild("her_right", ModelPartBuilder.create().uv(92, 16).cuboid(-1.5F, -1.0F, -1.0F, 2.0F, 10.0F, 2.0F), ModelTransform.pivot(-3.4F, -8.0F, 0.0F));
            she.addChild("her_left", ModelPartBuilder.create().uv(92, 16).mirrored().cuboid(-0.5F, -1.0F, -1.0F, 2.0F, 10.0F, 2.0F), ModelTransform.pivot(3.4F, -8.0F, 0.0F));
            ModelPartData skirt = she.addChild("skirt", ModelPartBuilder.create().uv(100, 27).cuboid(-3.5F, -0.6F, -3.0F, 7.0F, 3.0F, 6.0F).uv(54, 16).cuboid(-5.0F, 2.0F, -4.5F, 10.0F, 4.0F, 9.0F), ModelTransform.NONE);
            skirt.addChild("hem", ModelPartBuilder.create().uv(54, 0).cuboid(-6.5F, 0.0F, -6.0F, 13.0F, 4.0F, 12.0F).uv(0, 0).cuboid(-7.0F, 3.6F, -6.5F, 14.0F, 4.0F, 13.0F), ModelTransform.pivot(0.0F, 5.4F, 0.0F));
            return TexturedModelData.of(data, 128, 128);
        }

        @Override
        public ModelPart getPart() {
            return this.root;
        }

        @Override
        public void setAngles(DancerEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
            this.root.traverse().forEach(ModelPart::resetTransform);
            float delta = age - MathHelper.floor(age);
            int state = e == null ? DancerEntity.DANCES : e.state();
            float spin = e == null ? 0.0F : MathHelper.lerp(delta, e.spinBefore, e.spin);
            this.root.yaw = spin * DEG;
            float beat = spin * DEG * 2.4F;
            boolean still = state != DancerEntity.DANCES;
            float go = still ? 0.0F : 1.0F;
            this.he.pivotY += -Math.abs(MathHelper.sin(beat)) * 0.8F * go;
            this.she.pivotY += -Math.abs(MathHelper.sin(beat + 0.3F)) * 0.8F * go;
            this.he.yaw = 0.0F;
            this.she.yaw = PI;
            // his arm about her waist, the other hands clasped at the side
            turn(this.hisRight, -1.02F, -0.55F, 0.0F);
            turn(this.hisLeft, -1.38F, 0.95F, 0.0F);
            turn(this.herLeft, -1.30F, 0.35F, 0.0F);
            turn(this.herRight, -1.45F, -0.95F, 0.0F);
            this.hisHead.yaw = 0.18F;
            this.herHead.yaw = 0.42F;
            this.herHead.pitch = -0.16F;
            this.herHead.roll = 0.10F;
            this.hisTails.pitch = 0.10F + 0.28F * go;
            this.hisLegRight.pitch = MathHelper.sin(beat) * 0.35F * go;
            this.hisLegLeft.pitch = -MathHelper.sin(beat) * 0.35F * go;
            // the skirt swings out behind the turn
            this.skirt.yaw = -0.10F * go;
            this.hem.yaw = MathHelper.sin(age * 0.11F) * 0.05F - 0.16F * go;
            this.hem.roll = MathHelper.sin(beat * 0.5F) * 0.07F * go;
            this.hem.pitch = MathHelper.cos(beat * 0.5F) * 0.05F * go;
            this.hem.xScale = this.hem.zScale = 1.0F + 0.08F * go;
            if (state == DancerEntity.LOOKS) {
                // they have let go of nothing; only the heads have turned, and farther than heads turn
                this.root.yaw = 0.0F;
                this.hisHead.yaw = 0.0F;
                this.herHead.yaw = PI;
                this.herHead.pitch = this.herHead.roll = 0.0F;
                this.hisHead.pitch = 0.10F;
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ small things

    /** The cover of a bed over somebody who sleeps in it. */
    public static final class Cover {
        public static final EntityModelLayer LAYER = layer("hotel_cover");

        private Cover() {
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            data.getRoot().addChild("cover", ModelPartBuilder.create().uv(0, 0).cuboid(-7.6F, -3.0F, 0.0F, 15.0F, 3.0F, 22.0F).uv(0, 25).cuboid(-5.5F, -4.6F, 0.6F, 11.0F, 2.0F, 20.0F).uv(74, 0).cuboid(-4.0F, -5.6F, 1.4F, 8.0F, 2.0F, 7.0F).uv(104, 0).cuboid(-3.5F, -6.0F, 16.0F, 7.0F, 2.0F, 4.0F), ModelTransform.NONE);
            data.getRoot().addChild("sheet", ModelPartBuilder.create().uv(74, 9).cuboid(-7.8F, -3.3F, -1.6F, 15.0F, 3.0F, 2.0F).uv(74, 14).cuboid(-5.7F, -5.0F, -1.4F, 11.0F, 2.0F, 2.0F), ModelTransform.NONE);
            return TexturedModelData.of(data, 128, 64);
        }
    }

    /** The sign for a door: a stiff card on a cord. */
    public static final class Sign {
        public static final EntityModelLayer LAYER = layer("hotel_sign");

        private Sign() {
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            data.getRoot().addChild("card", ModelPartBuilder.create().uv(0, 0).cuboid(-2.5F, 2.0F, -0.5F, 5.0F, 8.0F, 1.0F, new Dilation(-0.05F)), ModelTransform.NONE);
            data.getRoot().addChild("cord", ModelPartBuilder.create().uv(12, 0).cuboid(-1.5F, 0.0F, -0.5F, 3.0F, 3.0F, 1.0F, new Dilation(-0.3F)), ModelTransform.NONE);
            return TexturedModelData.of(data, 32, 16);
        }
    }
}
