package com.windykindy49.dreamrift.hotel.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.entity.ManagerEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.math.MathHelper;

/** Those one meets above the sixtieth number: how they are built, and how they move. */
public final class LateModels {
    /** For one of two boxes whose faces would lie in one plane: it stands a hair out of the other. */
    private static final Dilation HAIR = new Dilation(0.04F), LESS = new Dilation(-0.04F);

    private static final float DEG = 0.017453292F, PI = 3.1415927F;
    private static final String[] SIDES = {"left", "right"};

    private LateModels() {
    }

    private static EntityModelLayer layer(String name) {
        return new EntityModelLayer(Dreamrift.id(name), "main");
    }

    static float soft(float f) {
        f = MathHelper.clamp(f, 0.0F, 1.0F);
        return f * f * (3.0F - 2.0F * f);
    }

    /** From nought to one between two moments. */
    static float in(float t, float from, float to) {
        return soft((t - from) / (to - from));
    }

    /** Up between the first two moments, down between the last two. */
    static float over(float t, float a, float b, float c, float d) {
        return in(t, a, b) * (1.0F - in(t, c, d));
    }

    private static void turn(ModelPart p, float pitch, float yaw, float roll) {
        p.pitch = pitch * DEG;
        p.yaw = yaw * DEG;
        p.roll = roll * DEG;
    }

    /** Moves a part so much of the way to another posture, given in degrees. */
    private static void to(ModelPart p, float how, float pitch, float yaw, float roll) {
        p.pitch = MathHelper.lerp(how, p.pitch, pitch * DEG);
        p.yaw = MathHelper.lerp(how, p.yaw, yaw * DEG);
        p.roll = MathHelper.lerp(how, p.roll, roll * DEG);
    }

    // ------------------------------------------------------------------------------------------------ Mr Thirteen

    /**
     * A grandfather clock of nearly six blocks in a tailcoat: the dial is his face, its hands his moustache, the holes it is wound by his eyes, and in the little window for the date stands how late it is.
     * Behind the glass door in his chest goes the pendulum. As long as nobody has rung for him he stands on his plinth like any clock, legs, arms and tails put away.
     */
    public static final class Manager extends SinglePartEntityModel<ManagerEntity> {
        public static final EntityModelLayer LAYER = layer("hotel_manager");
        private static final int LEFT = 0, RIGHT = 1;
        private final ModelPart root, body, door, pendulum, tie, key, hood, hour, minute, cane, watch, bell, sheaf;
        private final ModelPart[] leg = new ModelPart[2], shin = new ModelPart[2], foot = new ModelPart[2], arm = new ModelPart[2], fore = new ModelPart[2], hand = new ModelPart[2], thumb = new ModelPart[2], tail = new ModelPart[2], tip = new ModelPart[2],
            weight = new ModelPart[2], lid = new ModelPart[2], lapel = new ModelPart[2];
        private final ModelPart[][] finger = new ModelPart[2][4];
        private final List<ModelPart> moved = new ArrayList<>();
        private float delta;

        /** How he held himself last, so that he goes over from one thing he does into the next. */
        private static final class Held {
            float[] last, from;
            int act = -1;
            float seen, drawn = -1000.0F;
        }

        private final Map<ManagerEntity, Held> held = new WeakHashMap<>();

        public Manager(ModelPart part) {
            this.root = part.getChild("root");
            this.body = this.root.getChild("body");
            this.door = this.body.getChild("door");
            this.pendulum = this.body.getChild("pendulum");
            this.tie = this.body.getChild("tie");
            this.key = this.body.getChild("key");
            this.hood = this.body.getChild("hood");
            this.hour = this.hood.getChild("hour");
            this.minute = this.hood.getChild("minute");
            for (int s = 0; s < 2; s++) {
                this.leg[s] = this.root.getChild(SIDES[s] + "_leg");
                this.shin[s] = this.leg[s].getChild(SIDES[s] + "_shin");
                this.foot[s] = this.shin[s].getChild(SIDES[s] + "_foot");
                this.arm[s] = this.body.getChild(SIDES[s] + "_arm");
                this.fore[s] = this.arm[s].getChild(SIDES[s] + "_fore");
                this.hand[s] = this.fore[s].getChild(SIDES[s] + "_hand");
                this.thumb[s] = this.hand[s].getChild(SIDES[s] + "_thumb");
                this.tail[s] = this.body.getChild(SIDES[s] + "_tail");
                this.tip[s] = this.tail[s].getChild(SIDES[s] + "_tip");
                this.weight[s] = this.body.getChild(SIDES[s] + "_weight");
                this.lid[s] = this.hood.getChild(SIDES[s] + "_lid");
                this.lapel[s] = this.body.getChild(SIDES[s] + "_lapel");
                for (int i = 0; i < 4; i++) {
                    this.finger[s][i] = this.hand[s].getChild(SIDES[s] + "_finger" + i);
                }
            }
            this.cane = this.hand[RIGHT].getChild("cane");
            this.watch = this.hand[LEFT].getChild("watch");
            this.bell = this.hand[LEFT].getChild("bell");
            this.sheaf = this.hand[LEFT].getChild("sheaf");
            this.root.traverse().forEach(this.moved::add);
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData top = data.getRoot();
            ModelPartData root = top.addChild("root", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 24.0F, 0.0F));
            ModelPartData leftLeg = root.addChild("left_leg", ModelPartBuilder.create().uv(206, 29).cuboid(-2.5F, -1.0F, -2.5F, 5.0F, 13.0F, 5.0F), ModelTransform.pivot(5.0F, -24.0F, 0.0F));
            ModelPartData leftShin = leftLeg.addChild("left_shin", ModelPartBuilder.create().uv(240, 70).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 4.0F), ModelTransform.pivot(0.0F, 11.5F, 0.0F));
            leftShin.addChild("left_foot", ModelPartBuilder.create().uv(86, 57).cuboid(-3.0F, 0.0F, -6.0F, 6.0F, 3.0F, 9.0F).uv(0, 103).cuboid(-2.5F, -2.0F, -2.5F, 5.0F, 2.0F, 5.0F), ModelTransform.pivot(0.0F, 9.5F, 0.0F));
            ModelPartData rightLeg = root.addChild("right_leg", ModelPartBuilder.create().mirrored().uv(206, 29).cuboid(-2.5F, -1.0F, -2.5F, 5.0F, 13.0F, 5.0F), ModelTransform.pivot(-5.0F, -24.0F, 0.0F));
            ModelPartData rightShin = rightLeg.addChild("right_shin", ModelPartBuilder.create().mirrored().uv(240, 70).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 4.0F), ModelTransform.pivot(0.0F, 11.5F, 0.0F));
            rightShin.addChild("right_foot", ModelPartBuilder.create().mirrored().uv(86, 57).cuboid(-3.0F, 0.0F, -6.0F, 6.0F, 3.0F, 9.0F).uv(0, 103).cuboid(-2.5F, -2.0F, -2.5F, 5.0F, 2.0F, 5.0F), ModelTransform.pivot(0.0F, 9.5F, 0.0F));
            // the case: a plinth, two stiles, a back, a rail above and one below; between them there is nothing, and in it hangs the pendulum
            ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(32, 36).cuboid(-14.0F, -2.0F, -9.5F, 28.0F, 2.0F, 19.0F).uv(0, 57).cuboid(-13.0F, -5.0F, -8.5F, 26.0F, 3.0F, 17.0F)
                .uv(190, 0).cuboid(-10.0F, -31.0F, 3.5F, 20.0F, 26.0F, 3.0F).uv(54, 89).cuboid(-6.0F, -31.0F, -6.5F, 12.0F, 2.0F, 10.0F).uv(98, 89).cuboid(-6.0F, -7.0F, -6.5F, 12.0F, 2.0F, 10.0F), ModelTransform.pivot(0.0F, -24.0F, 0.0F));
            body.addChild("left_stile", ModelPartBuilder.create().uv(32, 0).cuboid(6.0F, -31.0F, -6.5F, 4.0F, 26.0F, 10.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            body.addChild("right_stile", ModelPartBuilder.create().mirrored().uv(32, 0).cuboid(-10.0F, -31.0F, -6.5F, 4.0F, 26.0F, 10.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            body.addChild("door", ModelPartBuilder.create().uv(138, 29).cuboid(-12.0F, 0.0F, -1.0F, 12.0F, 22.0F, 1.0F).uv(82, 77).cuboid(-11.5F, 10.0F, -2.0F, 1.0F, 3.0F, 1.0F), ModelTransform.pivot(6.0F, -29.0F, -6.5F));
            body.addChild("pendulum", ModelPartBuilder.create().uv(250, 0).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 13.0F, 1.0F).uv(142, 99).cuboid(-3.5F, 12.0F, -1.0F, 7.0F, 7.0F, 2.0F).uv(160, 104).cuboid(-4.5F, 13.0F, -0.5F, 9.0F, 5.0F, 1.0F).uv(244, 84).cuboid(-2.5F, 11.0F, -0.5F, 5.0F, 9.0F, 1.0F, HAIR), ModelTransform.pivot(0.0F, -28.5F, -2.5F));
            body.addChild("left_weight", ModelPartBuilder.create().uv(250, 14).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F).uv(156, 52).cuboid(-1.0F, 8.0F, -1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.pivot(4.2F, -29.0F, 1.6F));
            body.addChild("right_weight", ModelPartBuilder.create().mirrored().uv(250, 14).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F).uv(156, 52).cuboid(-1.0F, 8.0F, -1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.pivot(-4.2F, -26.0F, 1.6F));
            // the tailcoat
            body.addChild("coat", ModelPartBuilder.create().uv(138, 0).cuboid(-12.0F, -31.0F, 6.5F, 24.0F, 27.0F, 2.0F, HAIR).uv(214, 47).cuboid(-1.0F, -8.0F, 8.2F, 2.0F, 2.0F, 1.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            body.addChild("left_flank", ModelPartBuilder.create().uv(0, 0).cuboid(10.0F, -31.0F, -7.0F, 2.0F, 27.0F, 14.0F).uv(226, 29).cuboid(8.0F, -17.0F, -7.6F, 4.0F, 12.0F, 1.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            body.addChild("right_flank", ModelPartBuilder.create().mirrored().uv(0, 0).cuboid(-12.0F, -31.0F, -7.0F, 2.0F, 27.0F, 14.0F).uv(226, 29).cuboid(-12.0F, -17.0F, -7.6F, 4.0F, 12.0F, 1.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            body.addChild("left_lapel", ModelPartBuilder.create().uv(18, 41).cuboid(-6.0F, 0.0F, -1.0F, 6.0F, 15.0F, 1.0F).uv(116, 64).cuboid(-7.0F, 3.0F, -1.4F, 4.0F, 5.0F, 1.0F), ModelTransform.of(12.4F, -31.4F, -6.9F, 0.0F, 0.12F, -0.05F));
            body.addChild("right_lapel", ModelPartBuilder.create().mirrored().uv(18, 41).cuboid(0.0F, 0.0F, -1.0F, 6.0F, 15.0F, 1.0F).uv(116, 64).cuboid(3.0F, 3.0F, -1.4F, 4.0F, 5.0F, 1.0F), ModelTransform.of(-12.4F, -31.4F, -6.9F, 0.0F, -0.12F, 0.05F));
            body.addChild("left_shoulder", ModelPartBuilder.create().uv(172, 70).cuboid(-3.0F, -2.0F, -6.5F, 8.0F, 5.0F, 13.0F), ModelTransform.of(11.6F, -30.6F, 0.4F, 0.0F, 0.0F, 0.16F));
            body.addChild("right_shoulder", ModelPartBuilder.create().mirrored().uv(172, 70).cuboid(-5.0F, -2.0F, -6.5F, 8.0F, 5.0F, 13.0F), ModelTransform.of(-11.6F, -30.6F, 0.4F, 0.0F, 0.0F, -0.16F));
            body.addChild("collar", ModelPartBuilder.create().uv(0, 77).cuboid(-7.0F, -34.0F, -7.0F, 14.0F, 4.0F, 13.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            body.addChild("tie", ModelPartBuilder.create().uv(214, 84).cuboid(-1.0F, -1.0F, -1.5F, 2.0F, 2.0F, 2.0F).uv(232, 45).cuboid(1.0F, -2.0F, -1.0F, 5.0F, 4.0F, 1.0F).uv(244, 45).cuboid(-6.0F, -2.0F, -1.0F, 5.0F, 4.0F, 1.0F), ModelTransform.pivot(0.0F, -31.2F, -7.4F));
            body.addChild("flower", ModelPartBuilder.create().uv(222, 84).cuboid(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 1.0F), ModelTransform.of(8.9F, -27.6F, -8.3F, 0.0F, 0.12F, 0.4F));
            ModelPartData leftTail = body.addChild("left_tail", ModelPartBuilder.create().uv(214, 70).cuboid(-5.0F, 0.0F, -1.0F, 11.0F, 12.0F, 2.0F), ModelTransform.of(5.6F, -4.6F, 7.6F, 0.1F, 0.0F, -0.04F));
            leftTail.addChild("left_tip", ModelPartBuilder.create().uv(0, 94).cuboid(-4.5F, 0.0F, -1.0F, 9.0F, 7.0F, 2.0F).uv(244, 100).cuboid(-4.0F, 7.0F, -0.5F, 5.0F, 4.0F, 1.0F), ModelTransform.pivot(0.0F, 12.0F, 0.0F));
            ModelPartData rightTail = body.addChild("right_tail", ModelPartBuilder.create().mirrored().uv(214, 70).cuboid(-6.0F, 0.0F, -1.0F, 11.0F, 12.0F, 2.0F), ModelTransform.of(-5.6F, -4.6F, 7.6F, 0.1F, 0.0F, 0.04F));
            rightTail.addChild("right_tip", ModelPartBuilder.create().mirrored().uv(0, 94).cuboid(-4.5F, 0.0F, -1.0F, 9.0F, 7.0F, 2.0F).uv(244, 100).cuboid(-1.0F, 7.0F, -0.5F, 5.0F, 4.0F, 1.0F), ModelTransform.pivot(0.0F, 12.0F, 0.0F));
            // what he is wound up by sticks out of his back, and goes round
            body.addChild("key", ModelPartBuilder.create().uv(158, 89).cuboid(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 5.0F).uv(126, 46).cuboid(1.0F, -2.5F, 4.0F, 5.0F, 5.0F, 1.0F).uv(42, 94).cuboid(-6.0F, -2.5F, 4.0F, 5.0F, 5.0F, 1.0F), ModelTransform.pivot(0.0F, -20.0F, 8.0F));
            // arms, down to below his knees
            ModelPartData leftArm = body.addChild("left_arm", ModelPartBuilder.create().uv(236, 24).cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 16.0F, 5.0F), ModelTransform.pivot(15.0F, -28.6F, 0.4F));
            ModelPartData leftFore = leftArm.addChild("left_fore", ModelPartBuilder.create().uv(126, 52).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F).uv(100, 101).cuboid(-2.5F, 11.0F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(0.0F, 14.0F, 0.0F));
            ModelPartData leftHand = leftFore.addChild("left_hand", ModelPartBuilder.create().uv(142, 89).cuboid(-1.5F, 0.0F, -2.5F, 3.0F, 5.0F, 5.0F), ModelTransform.pivot(0.0F, 13.8F, 0.0F));
            leftHand.addChild("left_thumb", ModelPartBuilder.create().uv(36, 103).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 1.0F), ModelTransform.of(-0.4F, 1.0F, -2.4F, -0.5F, 0.0F, 0.0F));
            leftHand.addChild("left_finger0", ModelPartBuilder.create().uv(156, 61).cuboid(-1.0F, 0.0F, -0.5F, 2.0F, 5.0F, 1.0F), ModelTransform.of(0.1F, 4.6F, -1.95F, 0.0F, 0.0F, 0.1F));
            leftHand.addChild("left_finger1", ModelPartBuilder.create().uv(226, 42).cuboid(-1.0F, 0.0F, -0.5F, 2.0F, 6.0F, 1.0F), ModelTransform.of(0.1F, 4.6F, -0.65F, 0.0F, 0.0F, 0.1F));
            leftHand.addChild("left_finger2", ModelPartBuilder.create().uv(116, 57).cuboid(-1.0F, 0.0F, -0.5F, 2.0F, 6.0F, 1.0F), ModelTransform.of(0.1F, 4.6F, 0.65F, 0.0F, 0.0F, 0.1F));
            leftHand.addChild("left_finger3", ModelPartBuilder.create().uv(76, 77).cuboid(-1.0F, 0.0F, -0.5F, 2.0F, 5.0F, 1.0F), ModelTransform.of(0.1F, 4.6F, 1.95F, 0.0F, 0.0F, 0.1F));
            leftHand.addChild("watch", ModelPartBuilder.create().uv(42, 101).cuboid(-3.5F, 0.0F, -1.0F, 7.0F, 7.0F, 2.0F).uv(220, 47).cuboid(-1.0F, -2.0F, -0.5F, 2.0F, 2.0F, 1.0F), ModelTransform.pivot(-2.4F, 4.0F, 0.0F));
            leftHand.addChild("bell", ModelPartBuilder.create().uv(134, 35).cuboid(-0.5F, -1.0F, -0.5F, 1.0F, 5.0F, 1.0F).uv(20, 103).cuboid(-2.0F, 4.0F, -2.0F, 4.0F, 3.0F, 4.0F).uv(76, 101).cuboid(-3.0F, 7.0F, -3.0F, 6.0F, 2.0F, 6.0F).uv(232, 42).cuboid(-0.5F, 8.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.pivot(-1.8F, 4.0F, 0.0F));
            leftHand.addChild("sheaf", ModelPartBuilder.create().uv(142, 52).cuboid(-0.5F, 0.0F, -3.0F, 1.0F, 9.0F, 6.0F), ModelTransform.pivot(-1.8F, 3.0F, 0.0F));
            ModelPartData rightArm = body.addChild("right_arm", ModelPartBuilder.create().mirrored().uv(236, 24).cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 16.0F, 5.0F), ModelTransform.pivot(-15.0F, -28.6F, 0.4F));
            ModelPartData rightFore = rightArm.addChild("right_fore", ModelPartBuilder.create().mirrored().uv(126, 52).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F).uv(100, 101).cuboid(-2.5F, 11.0F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(0.0F, 14.0F, 0.0F));
            ModelPartData rightHand = rightFore.addChild("right_hand", ModelPartBuilder.create().mirrored().uv(142, 89).cuboid(-1.5F, 0.0F, -2.5F, 3.0F, 5.0F, 5.0F), ModelTransform.pivot(0.0F, 13.8F, 0.0F));
            rightHand.addChild("right_thumb", ModelPartBuilder.create().mirrored().uv(36, 103).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 1.0F), ModelTransform.of(0.4F, 1.0F, -2.4F, -0.5F, 0.0F, 0.0F));
            rightHand.addChild("right_finger0", ModelPartBuilder.create().mirrored().uv(156, 61).cuboid(-1.0F, 0.0F, -0.5F, 2.0F, 5.0F, 1.0F), ModelTransform.of(-0.1F, 4.6F, -1.95F, 0.0F, 0.0F, -0.1F));
            rightHand.addChild("right_finger1", ModelPartBuilder.create().mirrored().uv(226, 42).cuboid(-1.0F, 0.0F, -0.5F, 2.0F, 6.0F, 1.0F), ModelTransform.of(-0.1F, 4.6F, -0.65F, 0.0F, 0.0F, -0.1F));
            rightHand.addChild("right_finger2", ModelPartBuilder.create().mirrored().uv(116, 57).cuboid(-1.0F, 0.0F, -0.5F, 2.0F, 6.0F, 1.0F), ModelTransform.of(-0.1F, 4.6F, 0.65F, 0.0F, 0.0F, -0.1F));
            rightHand.addChild("right_finger3", ModelPartBuilder.create().mirrored().uv(76, 77).cuboid(-1.0F, 0.0F, -0.5F, 2.0F, 5.0F, 1.0F), ModelTransform.of(-0.1F, 4.6F, 1.95F, 0.0F, 0.0F, -0.1F));
            // his cane is the longest hand of a very large clock
            rightHand.addChild("cane", ModelPartBuilder.create().uv(244, 94).cuboid(-1.5F, -5.0F, -1.5F, 3.0F, 3.0F, 3.0F).uv(236, 0).cuboid(-0.5F, -2.0F, -1.0F, 1.0F, 22.0F, 2.0F).uv(0, 41).cuboid(-0.5F, 20.0F, -4.0F, 1.0F, 8.0F, 8.0F).uv(126, 35).cuboid(-0.5F, 28.0F, -1.5F, 1.0F, 8.0F, 3.0F).uv(134, 41).cuboid(-0.5F, 36.0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.pivot(1.8F, 4.4F, 0.0F));
            // the hood is his head: a dial between two columns, over it a broken gable like a pair of horns
            ModelPartData hood = body.addChild("hood", ModelPartBuilder.create().uv(86, 70).cuboid(-13.0F, -2.0F, -9.0F, 26.0F, 2.0F, 17.0F).uv(60, 0).cuboid(-12.0F, -22.0F, -7.5F, 24.0F, 20.0F, 15.0F).uv(164, 50).cuboid(-14.0F, -24.0F, -9.5F, 28.0F, 2.0F, 18.0F)
                .uv(172, 88).cuboid(-11.0F, -26.0F, -7.0F, 22.0F, 2.0F, 14.0F), ModelTransform.pivot(0.0F, -33.0F, 0.0F));
            hood.addChild("dial", ModelPartBuilder.create().uv(164, 29).cuboid(-10.0F, -10.0F, -1.0F, 20.0F, 20.0F, 1.0F), ModelTransform.pivot(0.0F, -12.0F, -7.4F));
            hood.addChild("left_column", ModelPartBuilder.create().uv(242, 0).cuboid(10.8F, -22.0F, -9.2F, 2.0F, 20.0F, 2.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            hood.addChild("right_column", ModelPartBuilder.create().mirrored().uv(242, 0).cuboid(-12.8F, -22.0F, -9.2F, 2.0F, 20.0F, 2.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            hood.addChild("left_horn", ModelPartBuilder.create().uv(120, 101).cuboid(8.0F, -27.0F, -9.0F, 5.0F, 3.0F, 5.0F).uv(22, 94).cuboid(5.0F, -30.0F, -9.0F, 5.0F, 4.0F, 5.0F, HAIR).uv(54, 77).cuboid(2.6F, -34.0F, -9.4F, 5.0F, 5.0F, 6.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            hood.addChild("right_horn", ModelPartBuilder.create().mirrored().uv(120, 101).cuboid(-13.0F, -27.0F, -9.0F, 5.0F, 3.0F, 5.0F).uv(22, 94).cuboid(-10.0F, -30.0F, -9.0F, 5.0F, 4.0F, 5.0F, HAIR).uv(54, 77).cuboid(-7.6F, -34.0F, -9.4F, 5.0F, 5.0F, 6.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            hood.addChild("urn", ModelPartBuilder.create().uv(180, 104).cuboid(-1.5F, -28.0F, -8.0F, 3.0F, 2.0F, 3.0F).uv(60, 101).cuboid(-2.0F, -33.0F, -8.5F, 4.0F, 5.0F, 4.0F).uv(122, 57).cuboid(-0.5F, -37.0F, -7.0F, 1.0F, 4.0F, 1.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            hood.addChild("left_ball", ModelPartBuilder.create().uv(160, 96).cuboid(-1.5F, -4.0F, -1.5F, 3.0F, 3.0F, 3.0F).uv(82, 81).cuboid(-0.5F, -7.0F, -0.5F, 1.0F, 3.0F, 1.0F).uv(206, 47).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 1.0F, 2.0F), ModelTransform.pivot(12.0F, -24.0F, 5.6F));
            hood.addChild("right_ball", ModelPartBuilder.create().mirrored().uv(160, 96).cuboid(-1.5F, -4.0F, -1.5F, 3.0F, 3.0F, 3.0F).uv(82, 81).cuboid(-0.5F, -7.0F, -0.5F, 1.0F, 3.0F, 1.0F).uv(206, 47).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 1.0F, 2.0F), ModelTransform.pivot(-12.0F, -24.0F, 5.6F));
            hood.addChild("left_lid", ModelPartBuilder.create().uv(192, 104).cuboid(-2.0F, 0.0F, -0.5F, 4.0F, 4.0F, 1.0F), ModelTransform.pivot(4.0F, -18.0F, -8.6F));
            hood.addChild("right_lid", ModelPartBuilder.create().mirrored().uv(192, 104).cuboid(-2.0F, 0.0F, -0.5F, 4.0F, 4.0F, 1.0F), ModelTransform.pivot(-4.0F, -18.0F, -8.6F));
            hood.addChild("hour", ModelPartBuilder.create().uv(202, 104).cuboid(-1.0F, -4.0F, -0.5F, 2.0F, 4.0F, 1.0F).uv(230, 84).cuboid(-1.5F, -7.0F, -0.5F, 3.0F, 3.0F, 1.0F).uv(148, 67).cuboid(-0.5F, -9.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.pivot(0.0F, -11.6F, -8.9F));
            hood.addChild("minute", ModelPartBuilder.create().uv(76, 83).cuboid(-1.0F, -5.0F, -0.5F, 2.0F, 5.0F, 1.0F).uv(208, 104).cuboid(-1.5F, -8.0F, -0.5F, 3.0F, 3.0F, 1.0F).uv(152, 67).cuboid(-0.5F, -10.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.pivot(0.0F, -11.6F, -9.5F));
            hood.addChild("pin", ModelPartBuilder.create().uv(142, 67).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 1.0F), ModelTransform.pivot(0.0F, -11.6F, -9.8F));
            return TexturedModelData.of(data, 256, 128);
        }

        @Override
        public ModelPart getPart() {
            return this.root;
        }

        /** The part his face is on: what is written in its little window is written there. */
        public ModelPart hood() {
            return this.hood;
        }

        public ModelPart body() {
            return this.body;
        }

        /** Whether he holds the long hand now, and where it is: it shines before it strikes. */
        public ModelPart[] caneChain() {
            return new ModelPart[]{this.root, this.body, this.arm[RIGHT], this.fore[RIGHT], this.hand[RIGHT], this.cane};
        }

        @Override
        public void animateModel(ManagerEntity e, float limbAngle, float limbDistance, float tickDelta) {
            this.delta = tickDelta;
        }

        // ------------------------------------------------------------------------------------------------ how he moves

        @Override
        public void setAngles(ManagerEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
            this.root.traverse().forEach(p -> {
                p.resetTransform();
                p.visible = true;
            });
            int act = e.seen();
            float t = Math.max(0.0F, e.actAge + this.delta), beat = MathHelper.lerp(this.delta, e.swingBefore, e.swing);
            this.watch.visible = act == ManagerEntity.WINDS;
            this.bell.visible = act == ManagerEntity.RINGS;
            this.sheaf.visible = act == ManagerEntity.BILLS;
            this.stands(e, beat);
            switch (act) {
                case ManagerEntity.CLOCK -> this.clock(1.0F);
                case ManagerEntity.BOWS -> this.bows(t);
                case ManagerEntity.STEPS -> this.steps(t, e.foot);
                case ManagerEntity.SWEEPS -> this.sweeps(t);
                case ManagerEntity.STAMPS -> this.stamps(t);
                case ManagerEntity.BILLS -> this.bills(t);
                case ManagerEntity.RINGS -> this.rings(t);
                case ManagerEntity.WINDS -> this.winds(t);
                case ManagerEntity.OPEN -> this.opens(t, beat);
                case ManagerEntity.RISES -> this.rises(t);
                case ManagerEntity.COUNTS -> this.counts(t, beat);
                case ManagerEntity.STOPS -> this.stops(t);
                case ManagerEntity.FALLS -> this.falls(t);
                default -> {
                }
            }
            this.guards(MathHelper.lerp(this.delta, e.guardBefore, e.guard));
            // a knock runs through all of him
            float k = e.knockAge + this.delta;
            if (k < 9.0F && act != ManagerEntity.OPEN) {
                float by = MathHelper.sin(k * 1.9F) * (1.0F - k / 9.0F) * (0.5F + 0.5F * e.knocks());
                this.body.roll += by * 0.035F;
                this.hood.roll -= by * 0.06F;
                this.door.yaw -= Math.abs(by) * 0.06F * e.knocks();
                this.pendulum.roll += by * 0.1F;
            }
            this.face(e, act, t, beat);
            this.goOver(e, act, t);
        }

        /** From how he held himself last into how he holds himself now. */
        private void goOver(ManagerEntity e, int act, float t) {
            Held h = this.held.computeIfAbsent(e, x -> new Held());
            int n = this.moved.size() * 6;
            float now = e.age + this.delta;
            // (whom nobody has looked at for a while has gone over in the meantime)
            boolean anew = h.last == null || now - h.drawn > 10.0F || now < h.drawn;
            h.drawn = now;
            if (anew) {
                h.last = h.last == null ? new float[n] : h.last;
                h.from = null;
                h.act = act;
            } else if (h.act != act) {
                h.act = act;
                h.from = h.last.clone();
                h.seen = now;
            }
            float how = h.from == null ? 1.0F : soft((now - h.seen) / (act == ManagerEntity.OPEN ? 2.5F : 4.0F));
            int i = 0;
            for (ModelPart p : this.moved) {
                if (how < 1.0F && p != this.hour && p != this.minute && p != this.pendulum) {
                    p.pivotX = MathHelper.lerp(how, h.from[i], p.pivotX);
                    p.pivotY = MathHelper.lerp(how, h.from[i + 1], p.pivotY);
                    p.pivotZ = MathHelper.lerp(how, h.from[i + 2], p.pivotZ);
                    p.pitch = MathHelper.lerp(how, h.from[i + 3], p.pitch);
                    p.yaw = MathHelper.lerp(how, h.from[i + 4], p.yaw);
                    p.roll = MathHelper.lerp(how, h.from[i + 5], p.roll);
                }
                h.last[i] = p.pivotX;
                h.last[i + 1] = p.pivotY;
                h.last[i + 2] = p.pivotZ;
                h.last[i + 3] = p.pitch;
                h.last[i + 4] = p.yaw;
                h.last[i + 5] = p.roll;
                i += 6;
            }
        }

        private void grip(int s, float how) {
            for (int i = 0; i < 4; i++) {
                this.finger[s][i].roll = (s == LEFT ? 1.0F : -1.0F) * MathHelper.lerp(how, 0.12F + i * 0.05F, 1.75F - i * 0.06F);
            }
            this.thumb[s].roll = (s == LEFT ? 1.0F : -1.0F) * how * 0.9F;
        }

        private void spread(int s, float how) {
            for (int i = 0; i < 4; i++) {
                this.finger[s][i].pitch = (1.5F - i) * -0.22F * how;
                this.finger[s][i].roll *= 1.0F - how;
            }
        }

        /** The cane stands upright, however the hand is held that rests on it. */
        private void upright() {
            this.cane.pitch = -(this.body.pitch + this.arm[RIGHT].pitch + this.fore[RIGHT].pitch + this.hand[RIGHT].pitch);
        }

        /** Upright, one hand on his cane, the other at his back, and going a little from side to side, as a clock does. */
        private void stands(ManagerEntity e, float beat) {
            float swing = MathHelper.cos(beat * PI / 10.0F), nod = Math.max(0.0F, MathHelper.sin(beat * PI / 5.0F));
            this.pendulum.roll = swing * 8.0F * DEG;
            this.body.roll = swing * 0.9F * DEG;
            this.body.pivotY += 0.35F * nod;
            this.hood.roll = -swing * 2.4F * DEG;
            this.hood.pitch = 3.0F * DEG;
            for (int s = 0; s < 2; s++) {
                float side = s == LEFT ? 1.0F : -1.0F;
                this.leg[s].roll = -side * 2.0F * DEG;
                this.tail[s].pitch = (7.0F + 2.0F * MathHelper.sin(beat * PI / 10.0F + s)) * DEG;
                this.tail[s].roll = -side * (3.0F + swing * side * 2.0F) * DEG;
                this.tip[s].pitch = (4.0F + 3.0F * MathHelper.sin(beat * PI / 10.0F - 0.8F + s)) * DEG;
                this.grip(s, 0.35F);
            }
            turn(this.arm[RIGHT], -34.0F, 6.0F, 9.0F);
            turn(this.fore[RIGHT], -58.0F, 0.0F, 0.0F);
            this.grip(RIGHT, 1.0F);
            this.hand[RIGHT].pitch = 24.0F * DEG;
            this.upright();
            turn(this.arm[LEFT], 30.0F, 0.0F, -13.0F);
            turn(this.fore[LEFT], -34.0F, 0.0F, 62.0F);
            this.key.roll = beat * 0.02F;
        }

        /** How far he is put away: on his plinth, legs, arms and tails gone. */
        private void clock(float how) {
            this.body.pivotY += 24.0F * how;
            this.body.roll *= 1.0F - how;
            this.hood.roll *= 1.0F - how;
            this.hood.pitch *= 1.0F - how;
            for (int s = 0; s < 2; s++) {
                this.leg[s].visible = how < 0.97F;
                this.leg[s].pivotY += 24.0F * how;
                this.leg[s].yScale = Math.max(0.05F, 1.0F - how);
                this.arm[s].visible = how < 0.6F;
                this.tail[s].visible = how < 0.8F;
                to(this.tail[s], how, 175.0F, 0.0F, 0.0F);
            }
            this.cane.visible = how < 0.05F;
            this.key.visible = how < 0.5F;
        }

        private void bows(float t) {
            float up = in(t, 10.0F, 25.0F), bow = over(t, 34.0F, 41.0F, 48.0F, 55.0F), arms = in(t, 5.0F, 15.0F);
            this.clock(1.0F - up);
            this.body.pivotY -= 2.0F * over(t, 18.0F, 25.0F, 25.0F, 31.0F);
            // first the arms come out from behind him
            for (int s = 0; s < 2; s++) {
                float side = s == LEFT ? 1.0F : -1.0F;
                this.arm[s].visible = t > 5.0F;
                this.arm[s].xScale = this.arm[s].yScale = this.arm[s].zScale = 0.3F + 0.7F * arms;
                turn(this.arm[s], MathHelper.lerp(arms, 60.0F, 0.0F), 0.0F, -side * MathHelper.lerp(in(t, 12.0F, 24.0F), 72.0F, 10.0F) * arms);
                turn(this.fore[s], -10.0F - 30.0F * over(t, 8.0F, 14.0F, 18.0F, 26.0F), 0.0F, 0.0F);
                this.hand[s].pitch = 0.0F;
                this.grip(s, 0.2F);
                this.spread(s, over(t, 8.0F, 14.0F, 18.0F, 24.0F));
            }
            // he puts his tie straight
            float tie = over(t, 25.0F, 29.0F, 31.0F, 34.0F);
            to(this.arm[LEFT], tie, -50.0F, 46.0F, 0.0F);
            to(this.fore[LEFT], tie, -112.0F, 0.0F, 24.0F);
            this.tie.roll = tie * MathHelper.sin(t * 2.2F) * 0.14F;
            // and bows
            this.body.pitch = bow * 40.0F * DEG;
            this.body.pivotZ -= bow * 3.0F;
            this.hood.pitch += bow * 22.0F * DEG;
            for (int s = 0; s < 2; s++) {
                this.tail[s].pitch -= bow * 20.0F * DEG;
                this.leg[s].pitch = -bow * 4.0F * DEG;
            }
            to(this.arm[RIGHT], bow, -34.0F, -24.0F, -10.0F);
            to(this.fore[RIGHT], bow, -40.0F, 0.0F, -72.0F);
            to(this.arm[LEFT], bow, 34.0F, 0.0F, -30.0F);
            // his cane comes to his hand last of all, and he turns it round once
            float cane = in(t, 55.0F, 63.0F);
            this.cane.visible = t > 55.0F;
            to(this.arm[RIGHT], cane, -34.0F, 6.0F, 9.0F);
            to(this.fore[RIGHT], cane, -58.0F, 0.0F, 0.0F);
            to(this.hand[RIGHT], cane, 24.0F, 0.0F, 0.0F);
            this.grip(RIGHT, cane);
            this.upright();
            this.cane.pitch += (1.0F - cane) * 2.0F * PI;
            to(this.arm[LEFT], cane, 30.0F, 0.0F, -13.0F);
            to(this.fore[LEFT], cane, -34.0F, 0.0F, 62.0F);
        }

        /** One long stiff step, on the beat; which foot goes first changes. */
        private void steps(float t, boolean left) {
            int s = left ? LEFT : RIGHT, o = 1 - s;
            float up = over(t, 0.0F, 3.0F, 4.0F, 6.5F), gone = in(t, 6.0F, 10.0F);
            this.leg[s].pitch = -46.0F * up * DEG - 10.0F * over(t, 3.0F, 6.0F, 6.5F, 10.0F) * DEG;
            this.shin[s].pitch = 34.0F * over(t, 0.0F, 2.5F, 3.0F, 5.5F) * DEG;
            this.leg[o].pitch = 26.0F * over(t, 1.0F, 6.0F, 6.5F, 10.0F) * DEG;
            this.shin[o].pitch = 16.0F * over(t, 2.0F, 6.0F, 7.0F, 10.0F) * DEG;
            this.body.pitch = 7.0F * up * DEG;
            this.body.roll += (left ? 1.0F : -1.0F) * 4.0F * up * DEG;
            this.hood.pitch -= 6.0F * up * DEG;
            this.arm[RIGHT].pitch -= 26.0F * up * DEG;
            this.upright();
            this.cane.pitch -= 24.0F * up * DEG;
            for (int i = 0; i < 2; i++) {
                this.tail[i].pitch += (26.0F * up + 8.0F * (1.0F - gone)) * DEG;
                this.tip[i].pitch += 20.0F * over(t, 2.0F, 5.0F, 6.0F, 10.0F) * DEG;
            }
        }

        /** The long hand goes back over his right shoulder, stays there long enough to be seen, and comes round him level. */
        private void sweeps(float t) {
            float back = over(t, 0.0F, 9.0F, 13.5F, 15.5F), out = in(t, 13.0F, 15.5F) * (1.0F - in(t, 22.0F, 30.0F)), round = in(t, 14.0F, 18.5F), home = in(t, 22.0F, 30.0F);
            float held = over(t, 0.0F, 9.0F, 21.0F, 30.0F);
            this.body.yaw = (38.0F * back - 46.0F * round * (1.0F - home) + 20.0F * out * (1.0F - round)) * DEG;
            this.body.pitch = (-6.0F * back + 9.0F * out) * DEG;
            this.hood.yaw = -this.body.yaw * 0.75F;
            to(this.arm[RIGHT], back, -128.0F, 46.0F, 34.0F);
            to(this.fore[RIGHT], back, -44.0F, 0.0F, 0.0F);
            to(this.arm[RIGHT], out, -84.0F, MathHelper.lerp(round, 74.0F, -58.0F), 0.0F);
            to(this.fore[RIGHT], out, -8.0F, 0.0F, 0.0F);
            to(this.hand[RIGHT], held, 0.0F, 0.0F, 0.0F);
            this.upright();
            this.cane.pitch = MathHelper.lerp(held, this.cane.pitch, 6.0F * DEG);
            to(this.arm[LEFT], held, 24.0F - 40.0F * round, 0.0F, -52.0F);
            to(this.fore[LEFT], held, -30.0F, 0.0F, 0.0F);
            this.spread(LEFT, held);
            this.leg[LEFT].pitch = (-20.0F * back - 14.0F * out) * DEG;
            this.leg[RIGHT].pitch = (12.0F * back + 20.0F * out) * DEG;
            this.shin[LEFT].pitch = 18.0F * held * DEG;
            for (int i = 0; i < 2; i++) {
                this.tail[i].yaw = (-20.0F * back + 34.0F * out * round) * DEG;
                this.tail[i].pitch += 16.0F * out * DEG;
            }
        }

        /** Down on his knees, up with all his length, and down on the floor with both feet and the cane. */
        private void stamps(float t) {
            float down = over(t, 0.0F, 8.0F, 9.0F, 12.0F), air = over(t, 10.0F, 13.0F, 17.0F, 19.0F), hit = over(t, 18.4F, 19.4F, 22.0F, 32.0F);
            float bend = Math.max(down, hit);
            this.body.pivotY += 7.5F * bend;
            this.body.pitch = (10.0F * down - 8.0F * air + 14.0F * hit) * DEG;
            this.hood.pitch += (-12.0F * air + 14.0F * hit - 5.0F * down) * DEG;
            for (int s = 0; s < 2; s++) {
                float side = s == LEFT ? 1.0F : -1.0F;
                this.leg[s].pivotY += 7.5F * bend;
                this.leg[s].pitch = (-46.0F * bend - 58.0F * air) * DEG;
                this.shin[s].pitch = (88.0F * bend + 96.0F * air) * DEG;
                this.foot[s].pitch = (-42.0F * bend + 20.0F * air) * DEG;
                this.leg[s].roll = -side * (3.0F + 9.0F * bend) * DEG;
                this.tail[s].pitch += (-6.0F * down + 62.0F * air + 20.0F * hit) * DEG;
                this.tip[s].pitch += (40.0F * air - 14.0F * hit) * DEG;
            }
            to(this.arm[RIGHT], air, -158.0F, 0.0F, -12.0F);
            to(this.fore[RIGHT], air, -16.0F, 0.0F, 0.0F);
            to(this.arm[LEFT], Math.max(air, 0.4F * hit), -150.0F, 0.0F, 16.0F);
            to(this.fore[LEFT], Math.max(air, hit), -14.0F, 0.0F, 0.0F);
            to(this.arm[RIGHT], hit, -80.0F, 0.0F, 10.0F);
            to(this.fore[RIGHT], hit, -14.0F, 0.0F, 0.0F);
            this.spread(LEFT, air);
            this.upright();
        }

        /** A sheaf of bills out of the breast of his coat, and off his wrist they go: three times. */
        private void bills(float t) {
            float out = over(t, 0.0F, 6.0F, 9.0F, 13.0F), held = over(t, 8.0F, 13.0F, 28.0F, 36.0F);
            to(this.arm[LEFT], out, -40.0F, 40.0F, 0.0F);
            to(this.fore[LEFT], out, -98.0F, 0.0F, 20.0F);
            float flick = 0.0F;
            for (float at : new float[]{14.0F, 20.0F, 26.0F}) {
                flick = Math.max(flick, over(t, at - 2.5F, at, at + 0.5F, at + 3.5F));
            }
            to(this.arm[LEFT], held, -78.0F - 18.0F * flick, 14.0F - 30.0F * flick, -10.0F);
            to(this.fore[LEFT], held, -62.0F + 52.0F * flick, 0.0F, 30.0F * (1.0F - flick));
            this.grip(LEFT, 1.0F - 0.7F * flick);
            this.sheaf.visible = t > 6.0F && t < 28.0F;
            this.body.yaw = (10.0F * held - 16.0F * flick) * DEG;
            this.hood.yaw = -this.body.yaw;
            this.body.pitch = 5.0F * flick * DEG;
        }

        private void rings(float t) {
            float up = over(t, 0.0F, 6.0F, 24.0F, 30.0F), shake = 0.0F;
            for (float at : new float[]{8.0F, 15.0F, 22.0F}) {
                float d = t - at;
                shake += d > -2.0F && d < 5.0F ? MathHelper.sin(d * 1.7F) * (1.0F - Math.abs(d) / 6.0F) : 0.0F;
            }
            to(this.arm[LEFT], up, -146.0F, 0.0F, 30.0F);
            to(this.fore[LEFT], up, -24.0F, 0.0F, 22.0F);
            this.hand[LEFT].pitch = (-24.0F * up + 40.0F * shake) * DEG;
            this.hand[LEFT].roll = 26.0F * shake * DEG;
            this.grip(LEFT, up);
            this.hood.pitch -= 12.0F * up * DEG;
            this.hood.yaw = -10.0F * up * DEG;
        }

        /** The watch before his face; the more he turns back on it, the lower he bends over it. */
        private void winds(float t) {
            float up = in(t, 0.0F, 7.0F), turn_ = in(t, 6.0F, 28.0F);
            to(this.arm[LEFT], up, -62.0F, 40.0F, 0.0F);
            to(this.fore[LEFT], up, -80.0F, 0.0F, 0.0F);
            this.hand[LEFT].roll = 0.5F * up;
            this.grip(LEFT, 0.7F * up);
            to(this.arm[RIGHT], up, -58.0F, -34.0F, 0.0F);
            to(this.fore[RIGHT], up, -70.0F, 0.0F, -30.0F);
            this.hand[RIGHT].yaw = MathHelper.sin(t * 1.3F) * 0.5F * up;
            this.cane.visible = false;
            this.watch.yaw = 0.0F;
            this.body.pitch = (4.0F + 8.0F * turn_) * up * DEG;
            this.hood.pitch = (8.0F + 14.0F * turn_) * up * DEG;
            this.hood.roll += MathHelper.sin(t * 2.6F) * 0.02F * turn_;
            this.key.roll -= t * t * 0.012F;
            for (int s = 0; s < 2; s++) {
                // everything on him that can hang begins to rise
                this.tail[s].pitch += 50.0F * turn_ * DEG;
                this.tip[s].pitch += 24.0F * turn_ * DEG;
            }
        }

        /** The door flies open, he goes down on one knee, and what is in him goes on swinging for everybody to see. */
        private void opens(float t, float beat) {
            float jolt = over(t, 0.0F, 1.5F, 2.0F, 8.0F), down = in(t, 4.0F, 12.0F), tired = MathHelper.sin(t * 0.21F);
            this.door.yaw = -(118.0F * in(t, 0.0F, 3.0F) + 16.0F * MathHelper.sin(t * 0.9F) * (float)Math.exp(-t * 0.16F)) * DEG;
            this.pendulum.roll = MathHelper.cos(beat * PI / 10.0F * 2.0F) * 9.5F * DEG;
            this.body.pivotY += 10.0F * down;
            this.body.pitch = (-16.0F * jolt + (9.0F + 1.5F * tired) * down) * DEG;
            this.body.roll = 3.0F * down * DEG;
            this.hood.pitch = (-14.0F * jolt + (24.0F + 4.0F * tired) * down) * DEG;
            this.hood.roll = (6.0F + 3.0F * tired) * down * DEG;
            // the left foot forward, the right knee on the floor
            this.leg[LEFT].pivotY += 10.0F * down;
            this.leg[RIGHT].pivotY += 10.0F * down;
            to(this.leg[LEFT], down, -84.0F, 0.0F, -4.0F);
            to(this.shin[LEFT], down, 84.0F, 0.0F, 0.0F);
            to(this.leg[RIGHT], down, 14.0F, 0.0F, 4.0F);
            to(this.shin[RIGHT], down, 78.0F, 0.0F, 0.0F);
            to(this.foot[RIGHT], down, 40.0F, 0.0F, 0.0F);
            to(this.arm[LEFT], Math.max(jolt, down), -18.0F, 0.0F, -24.0F - 40.0F * jolt);
            to(this.fore[LEFT], down, -26.0F + 6.0F * tired, 0.0F, 0.0F);
            this.spread(LEFT, 0.6F);
            to(this.arm[RIGHT], down, -76.0F, 10.0F, 14.0F);
            to(this.fore[RIGHT], down, -20.0F, 0.0F, 0.0F);
            this.upright();
            for (int s = 0; s < 2; s++) {
                this.tail[s].pitch += (30.0F * jolt - 4.0F * down) * DEG;
                this.weight[s].roll = MathHelper.sin(t * 0.7F + s) * 0.08F * (float)Math.exp(-t * 0.05F);
            }
        }

        private void rises(float t) {
            float down = 1.0F - in(t, 5.0F, 16.0F), shut = in(t, 1.0F, 7.0F);
            this.door.yaw = -118.0F * (1.0F - shut) * DEG;
            this.body.pivotY += 10.0F * down;
            this.body.pitch = 9.0F * down * DEG;
            this.hood.pitch += 18.0F * down * DEG;
            for (int s = 0; s < 2; s++) {
                this.leg[s].pivotY += 10.0F * down;
            }
            to(this.leg[LEFT], down, -84.0F, 0.0F, -4.0F);
            to(this.shin[LEFT], down, 84.0F, 0.0F, 0.0F);
            to(this.leg[RIGHT], down, 14.0F, 0.0F, 4.0F);
            to(this.shin[RIGHT], down, 78.0F, 0.0F, 0.0F);
            to(this.foot[RIGHT], down, 40.0F, 0.0F, 0.0F);
            to(this.arm[RIGHT], down, -76.0F, 10.0F, 14.0F);
            to(this.fore[RIGHT], down, -20.0F, 0.0F, 0.0F);
            // he slams it with his own hand
            float hand = over(t, 0.0F, 3.0F, 8.0F, 14.0F);
            to(this.arm[LEFT], hand, -40.0F, 40.0F, 0.0F);
            to(this.fore[LEFT], hand, -84.0F, 0.0F, 20.0F);
            this.upright();
        }

        /** With his left hand flat on the door: he has learnt what comes of letting go of it. */
        private void guards(float how) {
            if (how > 0.01F) {
                to(this.arm[LEFT], how, -24.0F, 34.0F, 0.0F);
                to(this.fore[LEFT], how, -78.0F, 0.0F, 34.0F);
                to(this.hand[LEFT], how, 14.0F, 0.0F, 0.0F);
                this.spread(LEFT, how);
                this.thumb[LEFT].roll *= 1.0F - how;
                this.hood.pitch += 5.0F * how * DEG;
            }
        }

        /** The last hour: in the middle of the floor, both arms out, and he beats time. */
        private void counts(float t, float beat) {
            float up = in(t, 0.0F, 10.0F), b = MathHelper.sin(beat * PI / 5.0F), c = MathHelper.cos(beat * PI / 10.0F);
            to(this.arm[RIGHT], up, -118.0F + 14.0F * b, 0.0F, -26.0F);
            to(this.fore[RIGHT], up, -28.0F - 14.0F * b, 0.0F, 0.0F);
            to(this.hand[RIGHT], up, -10.0F, 0.0F, 0.0F);
            this.cane.pitch = MathHelper.lerp(up, this.cane.pitch, (-20.0F - 16.0F * b) * DEG);
            to(this.arm[LEFT], up, -58.0F - 12.0F * c, 0.0F, -52.0F);
            to(this.fore[LEFT], up, -34.0F + 10.0F * c, 0.0F, 0.0F);
            this.spread(LEFT, up);
            this.body.pitch = -5.0F * up * DEG;
            this.hood.pitch = -4.0F * up * DEG;
            for (int s = 0; s < 2; s++) {
                float side = s == LEFT ? 1.0F : -1.0F;
                this.leg[s].roll = -side * 7.0F * up * DEG;
                this.tail[s].roll -= side * 12.0F * up * DEG;
                this.tail[s].pitch += (18.0F + 6.0F * b) * up * DEG;
            }
        }

        /** The spring has run down. He lets everything hang, sets his tie straight a last time, and is put away. */
        private void stops(float t) {
            float limp = over(t, 0.0F, 18.0F, 40.0F, 56.0F), away = in(t, 66.0F, 96.0F), shiver = over(t, 0.0F, 1.0F, 6.0F, 22.0F) * MathHelper.sin(t * 2.4F);
            this.pendulum.roll = MathHelper.cos(t * PI / 10.0F) * 8.0F * (1.0F - in(t, 0.0F, 34.0F)) * DEG;
            this.door.yaw = -118.0F * (1.0F - in(t, 44.0F, 54.0F)) * DEG;
            this.body.roll = 0.03F * shiver;
            this.hood.roll = (0.05F * shiver + 10.0F * limp * DEG);
            this.hood.pitch = (3.0F + 26.0F * limp) * DEG * (1.0F - away);
            this.body.pitch = 12.0F * limp * DEG;
            for (int s = 0; s < 2; s++) {
                float side = s == LEFT ? 1.0F : -1.0F;
                float h = Math.max(limp, in(t, 50.0F, 60.0F));
                to(this.arm[s], h, -4.0F, 0.0F, -side * 4.0F);
                to(this.fore[s], h, -8.0F, 0.0F, 0.0F);
                this.hand[s].pitch *= 1.0F - h;
            }
            float tie = over(t, 54.0F, 58.0F, 62.0F, 67.0F);
            to(this.arm[LEFT], tie, -50.0F, 46.0F, 0.0F);
            to(this.fore[LEFT], tie, -112.0F, 0.0F, 24.0F);
            this.tie.roll = tie * MathHelper.sin(t * 2.2F) * 0.14F;
            this.cane.visible = t < 14.0F;
            this.cane.pitch += in(t, 2.0F, 14.0F) * 1.6F;
            this.grip(RIGHT, 1.0F - in(t, 0.0F, 6.0F));
            this.clock(away);
            this.cane.visible &= t < 14.0F;
            this.key.roll = 0.0F;
        }

        private void falls(float t) {
            float air = 1.0F - in(t, 21.0F, 26.0F), hit = over(t, 23.0F, 26.0F, 29.0F, 40.0F), w = MathHelper.sin(t * 0.8F);
            for (int s = 0; s < 2; s++) {
                float side = s == LEFT ? 1.0F : -1.0F;
                to(this.arm[s], air, -130.0F + 30.0F * w * side, 0.0F, side * 46.0F);
                to(this.fore[s], air, -26.0F, 0.0F, 0.0F);
                this.leg[s].pitch = (-26.0F * w * side * air - 40.0F * hit) * DEG;
                this.shin[s].pitch = (30.0F * air + 80.0F * hit) * DEG;
                this.foot[s].pitch = -40.0F * hit * DEG;
                this.leg[s].pivotY += 6.5F * hit;
                this.tail[s].pitch += 116.0F * air * DEG;
                this.tip[s].pitch += 26.0F * air * DEG;
            }
            this.body.pivotY += 6.5F * hit;
            this.body.pitch = (-8.0F * air + 12.0F * hit) * DEG;
            this.body.roll += 9.0F * w * air * DEG;
            this.hood.roll -= 12.0F * w * air * DEG;
            this.upright();
            this.cane.pitch *= 1.0F - air;
        }

        // ------------------------------------------------------------------------------------------------ his face

        /** The hands are a moustache as long as time goes on as it should. In the last hour they show what is left; put back, they run. */
        private void face(ManagerEntity e, int act, float t, float beat) {
            float pace = MathHelper.lerp(this.delta, e.paceBefore, e.pace), hands = MathHelper.lerp(this.delta, e.handsBefore, e.hands);
            float run = MathHelper.clamp((Math.abs(pace) - 0.05F) / 0.06F, 0.0F, 1.0F);
            float twitch = Math.max(0.0F, MathHelper.sin(beat * PI / 5.0F)) * 7.0F;
            float m = 104.0F + twitch, h = -104.0F - twitch;
            switch (act) {
                case ManagerEntity.SWEEPS, ManagerEntity.STAMPS -> {
                    // when he is cross it stands up
                    float up = over(t, 0.0F, 7.0F, 20.0F, 28.0F);
                    m -= 38.0F * up;
                    h += 38.0F * up;
                }
                case ManagerEntity.OPEN -> {
                    float droop = in(t, 0.0F, 10.0F) * (44.0F + 5.0F * MathHelper.sin(t * 0.3F));
                    m += droop;
                    h -= droop;
                }
                case ManagerEntity.CLOCK -> {
                    // (among clocks it is what a clock shows: ten to something)
                    m = -62.0F;
                    h = 48.0F;
                }
                case ManagerEntity.BOWS -> {
                    float k = in(t, 2.0F, 12.0F);
                    m = MathHelper.lerp(k, -62.0F, m - 360.0F);
                    h = MathHelper.lerp(k, 48.0F, h + 360.0F);
                }
                case ManagerEntity.STOPS -> {
                    float k = in(t, 4.0F, 30.0F);
                    m = MathHelper.lerp(k, m, 360.0F);
                    h = MathHelper.lerp(k, h, 0.0F);
                }
                default -> {
                }
            }
            if (e.count() >= 0 && act != ManagerEntity.OPEN && act != ManagerEntity.STOPS) {
                h = e.count() / 13.0F * 360.0F;
                m = 0.0F;
            }
            this.minute.roll = MathHelper.lerp(run, m * DEG, hands * 2.0F * PI);
            this.hour.roll = MathHelper.lerp(run, h * DEG, hands * 2.0F * PI / 3.0F);
            // the lids over the two holes he is wound by
            float shut = act == ManagerEntity.CLOCK ? 1.0F : act == ManagerEntity.BOWS ? 1.0F - in(t, 0.0F, 5.0F) : act == ManagerEntity.OPEN ? 0.55F * in(t, 3.0F, 10.0F) : act == ManagerEntity.STOPS ? in(t, 10.0F, 34.0F) : 0.18F;
            float blink = (e.age + this.delta) % 73.0F, slant = act == ManagerEntity.SWEEPS || act == ManagerEntity.STAMPS || act == ManagerEntity.WINDS || e.stage() == 2 ? 0.24F : 0.05F;
            if (act != ManagerEntity.CLOCK && blink < 4.0F) {
                shut = Math.max(shut, 1.0F - Math.abs(blink - 2.0F) / 2.0F);
            }
            for (int s = 0; s < 2; s++) {
                this.lid[s].yScale = Math.max(0.05F, shut);
                this.lid[s].roll = (s == LEFT ? 1.0F : -1.0F) * -slant * (act == ManagerEntity.OPEN ? -1.0F : 1.0F);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ the great hand

    /** The hand of the dial in the floor, more than sixteen blocks of it: a hub, a shaft that is drawn over and over, a ring, a blade. It lies along z and points to where z is greater. */
    public static final class Hand extends net.minecraft.client.model.Model {
        public static final EntityModelLayer LAYER = layer("hotel_clock_hand");
        /** How long one length of the shaft is, how many there are, and where the ring begins. */
        private static final float LONG = 32.0F;
        private static final int MANY = 5;
        private final ModelPart hub, shaft, head;

        public Hand(ModelPart part) {
            super(net.minecraft.client.render.RenderLayer::getEntityCutoutNoCull);
            this.hub = part.getChild("hub");
            this.shaft = part.getChild("shaft");
            this.head = part.getChild("head");
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData root = data.getRoot();
            root.addChild("hub", ModelPartBuilder.create().uv(76, 26).cuboid(-12.0F, -1.5F, -7.0F, 24.0F, 3.0F, 14.0F).uv(84, 43).cuboid(-7.0F, -1.5F, -12.0F, 14.0F, 3.0F, 5.0F).uv(122, 43).cuboid(-7.0F, -1.5F, 7.0F, 14.0F, 3.0F, 5.0F).uv(44, 43).cuboid(-5.0F, -3.0F, -5.0F, 10.0F, 2.0F, 10.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            root.addChild("shaft", ModelPartBuilder.create().uv(0, 0).cuboid(-3.0F, -1.0F, 0.0F, 6.0F, 2.0F, 32.0F, LESS), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            root.addChild("head", ModelPartBuilder.create().uv(76, 0).cuboid(-12.0F, -1.0F, 0.0F, 24.0F, 2.0F, 24.0F).uv(172, 24).cuboid(-3.0F, -1.0F, 24.0F, 6.0F, 2.0F, 20.0F).uv(172, 0).cuboid(-7.0F, -1.0F, 40.0F, 14.0F, 2.0F, 22.0F, HAIR).uv(0, 34).cuboid(-4.0F, -1.0F, 62.0F, 8.0F, 2.0F, 14.0F)
                .uv(224, 24).cuboid(-1.5F, -1.0F, 76.0F, 3.0F, 2.0F, 12.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            return TexturedModelData.of(data, 256, 128);
        }

        @Override
        public void render(net.minecraft.client.util.math.MatrixStack m, net.minecraft.client.render.VertexConsumer to, int light, int overlay, float r, float g, float b, float a) {
            this.hub.render(m, to, light, overlay, r, g, b, a);
            m.push();
            m.translate(0.0F, 0.0F, 8.0F / 16.0F);
            for (int i = 0; i < MANY; i++) {
                this.shaft.render(m, to, light, overlay, r, g, b, a);
                m.translate(0.0F, 0.0F, LONG / 16.0F);
            }
            this.head.render(m, to, light, overlay, r, g, b, a);
            m.pop();
        }
    }

    // ------------------------------------------------------------------------------------------------ the luggage cart

    /** A cart of brass with a carpet on it, and over it a cage of four bars that meet in a ball; what it carries is seen on it. */
    public static final class Trolley extends net.minecraft.client.model.Model {
        public static final EntityModelLayer LAYER = layer("hotel_luggage_cart");
        private final ModelPart root;
        private final ModelPart[] wheel = new ModelPart[4], load = new ModelPart[4];

        public Trolley(ModelPart part) {
            super(net.minecraft.client.render.RenderLayer::getEntityCutoutNoCull);
            this.root = part.getChild("root");
            for (int i = 0; i < 4; i++) {
                this.wheel[i] = this.root.getChild("wheel" + i);
                this.load[i] = this.root.getChild("load" + i);
            }
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData root = data.getRoot().addChild("root", ModelPartBuilder.create().uv(0, 0).cuboid(-8.0F, -7.0F, -12.0F, 16.0F, 2.0F, 24.0F).uv(0, 26).cuboid(-7.0F, -8.0F, -11.0F, 14.0F, 1.0F, 22.0F), ModelTransform.pivot(0.0F, 24.0F, 0.0F));
            root.addChild("left_bars", ModelPartBuilder.create().uv(80, 0).cuboid(6.5F, -30.0F, -11.5F, 1.0F, 23.0F, 1.0F).uv(84, 0).cuboid(6.5F, -30.0F, 10.5F, 1.0F, 23.0F, 1.0F).uv(80, 24).cuboid(6.5F, -19.0F, -10.5F, 1.0F, 1.0F, 21.0F), ModelTransform.NONE);
            root.addChild("right_bars", ModelPartBuilder.create().mirrored().uv(80, 0).cuboid(-7.5F, -30.0F, -11.5F, 1.0F, 23.0F, 1.0F).uv(84, 0).cuboid(-7.5F, -30.0F, 10.5F, 1.0F, 23.0F, 1.0F).uv(80, 24).cuboid(-7.5F, -19.0F, -10.5F, 1.0F, 1.0F, 21.0F), ModelTransform.NONE);
            root.addChild("left_arches", ModelPartBuilder.create().uv(72, 31).cuboid(5.0F, -32.0F, -10.5F, 2.0F, 2.0F, 2.0F).uv(72, 35).cuboid(5.0F, -32.0F, 8.5F, 2.0F, 2.0F, 2.0F).uv(0, 60).cuboid(3.0F, -34.0F, -8.5F, 2.0F, 2.0F, 3.0F).uv(10, 60).cuboid(3.0F, -34.0F, 5.5F, 2.0F, 2.0F, 3.0F)
                .uv(116, 16).cuboid(1.0F, -35.0F, -5.5F, 2.0F, 1.0F, 4.0F).uv(44, 59).cuboid(1.0F, -35.0F, 1.5F, 2.0F, 1.0F, 4.0F), ModelTransform.NONE);
            root.addChild("right_arches", ModelPartBuilder.create().mirrored().uv(72, 31).cuboid(-7.0F, -32.0F, -10.5F, 2.0F, 2.0F, 2.0F).uv(72, 35).cuboid(-7.0F, -32.0F, 8.5F, 2.0F, 2.0F, 2.0F).uv(0, 60).cuboid(-5.0F, -34.0F, -8.5F, 2.0F, 2.0F, 3.0F).uv(10, 60).cuboid(-5.0F, -34.0F, 5.5F, 2.0F, 2.0F, 3.0F)
                .uv(116, 16).cuboid(-3.0F, -35.0F, -5.5F, 2.0F, 1.0F, 4.0F).uv(44, 59).cuboid(-3.0F, -35.0F, 1.5F, 2.0F, 1.0F, 4.0F), ModelTransform.NONE);
            root.addChild("ball", ModelPartBuilder.create().uv(56, 59).cuboid(-1.5F, -36.0F, -1.5F, 3.0F, 2.0F, 3.0F).uv(72, 26).cuboid(-1.0F, -39.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.NONE);
            root.addChild("hook", ModelPartBuilder.create().uv(0, 65).cuboid(-6.5F, -30.0F, 10.5F, 13.0F, 1.0F, 1.0F).uv(44, 65).cuboid(-6.5F, -19.0F, 10.5F, 13.0F, 1.0F, 1.0F), ModelTransform.NONE);
            root.addChild("wheel0", ModelPartBuilder.create().uv(110, 46).cuboid(-1.0F, -2.5F, -2.5F, 2.0F, 5.0F, 5.0F).uv(20, 60).cuboid(-1.5F, -1.0F, -1.0F, 3.0F, 2.0F, 2.0F), ModelTransform.pivot(6.0F, -2.5F, -9.0F));
            root.addChild("wheel1", ModelPartBuilder.create().uv(54, 49).cuboid(-1.0F, -2.5F, -2.5F, 2.0F, 5.0F, 5.0F).uv(68, 61).cuboid(-1.5F, -1.0F, -1.0F, 3.0F, 2.0F, 2.0F), ModelTransform.pivot(-6.0F, -2.5F, -9.0F));
            root.addChild("wheel2", ModelPartBuilder.create().uv(110, 56).cuboid(-1.0F, -2.5F, -2.5F, 2.0F, 5.0F, 5.0F).uv(78, 61).cuboid(-1.5F, -1.0F, -1.0F, 3.0F, 2.0F, 2.0F), ModelTransform.pivot(6.0F, -2.5F, 9.0F));
            root.addChild("wheel3", ModelPartBuilder.create().uv(30, 59).cuboid(-1.0F, -2.5F, -2.5F, 2.0F, 5.0F, 5.0F).uv(88, 61).cuboid(-1.5F, -1.0F, -1.0F, 3.0F, 2.0F, 2.0F), ModelTransform.pivot(-6.0F, -2.5F, 9.0F));
            root.addChild("load0", ModelPartBuilder.create().uv(88, 0).cuboid(-6.0F, -9.0F, -3.5F, 12.0F, 9.0F, 7.0F).uv(116, 21).cuboid(-1.5F, -10.0F, -0.5F, 3.0F, 1.0F, 1.0F), ModelTransform.of(0.0F, -8.0F, -6.0F, 0.0F, 0.06F, 0.0F));
            root.addChild("load1", ModelPartBuilder.create().uv(72, 46).cuboid(-5.5F, -7.0F, -4.0F, 11.0F, 7.0F, 8.0F).uv(72, 39).cuboid(-1.5F, -8.0F, -0.5F, 3.0F, 1.0F, 1.0F), ModelTransform.of(0.3F, -8.0F, 4.4F, 0.0F, -0.08F, 0.0F));
            root.addChild("load2", ModelPartBuilder.create().uv(0, 49).cuboid(-4.5F, -5.0F, -3.0F, 9.0F, 5.0F, 6.0F).uv(72, 41).cuboid(-1.0F, -5.8F, -0.5F, 2.0F, 1.0F, 1.0F), ModelTransform.of(-0.6F, -15.0F, 4.2F, 0.0F, 0.22F, 0.0F));
            root.addChild("load3", ModelPartBuilder.create().uv(30, 49).cuboid(-3.0F, -4.0F, -3.0F, 6.0F, 4.0F, 6.0F).uv(88, 16).cuboid(-3.5F, -5.0F, -3.5F, 7.0F, 1.0F, 7.0F), ModelTransform.of(1.0F, -17.0F, -6.0F, 0.0F, 0.4F, 0.0F));
            return TexturedModelData.of(data, 128, 128);
        }

        void holds(int n, float roll, float shake) {
            for (int i = 0; i < 4; i++) {
                this.wheel[i].pitch = roll * 6.4F;
                this.load[i].visible = n > i;
                this.load[i].roll = MathHelper.sin(shake * 2.1F + i) * 0.03F * Math.min(1.0F, shake);
            }
        }

        @Override
        public void render(net.minecraft.client.util.math.MatrixStack m, net.minecraft.client.render.VertexConsumer to, int light, int overlay, float r, float g, float b, float a) {
            this.root.render(m, to, light, overlay, r, g, b, a);
        }
    }
}
