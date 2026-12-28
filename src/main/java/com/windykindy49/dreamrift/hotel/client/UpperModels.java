package com.windykindy49.dreamrift.hotel.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.entity.MatronEntity;
import com.windykindy49.dreamrift.hotel.entity.OversleeperEntity;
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

/** Those one meets above the twentieth number: how they are built, and how each of them moves. */
public final class UpperModels {
    /** For one of two boxes whose faces would lie in one plane: it stands a hair out of the other. */
    private static final Dilation HAIR = new Dilation(0.04F), BROAD = new Dilation(0.12F);

    private static final float DEG = 0.017453292F, PI = 3.1415927F;
    private static final String[] SIDES = {"left", "right"};

    private UpperModels() {
    }

    private static EntityModelLayer layer(String name) {
        return new EntityModelLayer(Dreamrift.id(name), "main");
    }

    static float soft(float f) {
        f = MathHelper.clamp(f, 0.0F, 1.0F);
        return f * f * (3.0F - 2.0F * f);
    }

    /** Up within so many ticks, held, and down again within so many before the end. */
    static float rise(float t, float up, float end, float down) {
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

    // ------------------------------------------------------------------------------------------------ the Matron

    /** Nearly three blocks of wet linen on nothing in particular: a pillowcase tied at the neck, a bent back, arms to the floor, the keys. She has no feet; the sheets about her come after her. */
    public static final class Matron extends SinglePartEntityModel<MatronEntity> {
        public static final EntityModelLayer LAYER = layer("hotel_matron");
        private final ModelPart root, skirt, apron, keys, torso, cape, neck, head, jaw, stack;
        private final ModelPart[] key = new ModelPart[4], front = new ModelPart[2], back = new ModelPart[2], sideA = new ModelPart[2], sideB = new ModelPart[2], flap = new ModelPart[2], corner = new ModelPart[2], lop = new ModelPart[2], brow = new ModelPart[2],
            arm = new ModelPart[2], sleeve = new ModelPart[2], fore = new ModelPart[2], hand = new ModelPart[2], thumb = new ModelPart[2];
        private final ModelPart[][] finger = new ModelPart[2][4], tip = new ModelPart[2][4];

        public Matron(ModelPart part) {
            this.root = part.getChild("root");
            this.skirt = this.root.getChild("skirt");
            this.apron = this.skirt.getChild("apron");
            this.keys = this.skirt.getChild("keys");
            this.torso = this.root.getChild("torso");
            this.cape = this.torso.getChild("cape");
            this.neck = this.torso.getChild("neck");
            this.head = this.neck.getChild("head");
            ModelPart mask = this.head.getChild("mask");
            this.jaw = mask.getChild("jaw");
            for (int i = 0; i < 4; i++) {
                this.key[i] = this.keys.getChild("key" + i);
            }
            for (int s = 0; s < 2; s++) {
                this.front[s] = this.skirt.getChild(SIDES[s] + "_front");
                this.back[s] = this.skirt.getChild(SIDES[s] + "_back");
                this.sideA[s] = this.skirt.getChild(SIDES[s] + "_side_a");
                this.sideB[s] = this.skirt.getChild(SIDES[s] + "_side_b");
                this.flap[s] = this.torso.getChild(SIDES[s] + "_flap");
                this.corner[s] = this.head.getChild(SIDES[s] + "_corner");
                this.lop[s] = this.corner[s].getChild(SIDES[s] + "_lop");
                this.brow[s] = mask.getChild(SIDES[s] + "_brow");
                this.arm[s] = this.torso.getChild(SIDES[s] + "_arm");
                this.sleeve[s] = this.arm[s].getChild(SIDES[s] + "_sleeve");
                this.fore[s] = this.arm[s].getChild(SIDES[s] + "_fore");
                this.hand[s] = this.fore[s].getChild(SIDES[s] + "_hand");
                this.thumb[s] = this.hand[s].getChild(SIDES[s] + "_thumb");
                for (int i = 0; i < 4; i++) {
                    this.finger[s][i] = this.hand[s].getChild(SIDES[s] + "_finger" + i);
                    this.tip[s][i] = this.finger[s][i].getChild(SIDES[s] + "_tip" + i);
                }
            }
            this.stack = this.fore[0].getChild("stack");
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData top = data.getRoot();
            ModelPartData root = top.addChild("root", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 24.0F, 0.0F));
            ModelPartData skirt = root.addChild("skirt", ModelPartBuilder.create().uv(40, 52).cuboid(-4.0F, -2.0F, -3.5F, 8.0F, 6.0F, 7.0F).uv(48, 20).cuboid(-5.0F, 3.0F, -4.5F, 10.0F, 8.0F, 9.0F).uv(48, 0).cuboid(-6.0F, 10.0F, -5.5F, 12.0F, 9.0F, 11.0F), ModelTransform.pivot(0.0F, -20.0F, 0.0F));
            skirt.addChild("left_front", ModelPartBuilder.create().uv(46, 37).cuboid(-3.2F, 0.0F, -1.0F, 6.0F, 14.0F, 1.0F), ModelTransform.of(3.3F, 5.0F, -5.0F, -0.1F, 0.0F, -0.04F));
            skirt.addChild("left_back", ModelPartBuilder.create().uv(86, 36).cuboid(-3.4F, 0.0F, 0.0F, 7.0F, 15.0F, 1.0F), ModelTransform.of(3.3F, 4.0F, 5.0F, 0.12F, 0.0F, -0.04F));
            skirt.addChild("left_side_a", ModelPartBuilder.create().uv(94, 0).cuboid(0.0F, 0.0F, -3.0F, 1.0F, 14.0F, 6.0F), ModelTransform.of(5.4F, 5.0F, -2.6F, 0.0F, 0.0F, -0.12F));
            skirt.addChild("left_side_b", ModelPartBuilder.create().uv(34, 0).cuboid(0.0F, 0.0F, -3.0F, 1.0F, 15.0F, 6.0F), ModelTransform.of(5.4F, 4.0F, 3.0F, 0.05F, 0.0F, -0.14F));
            skirt.addChild("right_front", ModelPartBuilder.create().mirrored().uv(46, 37).cuboid(-2.8F, 0.0F, -1.0F, 6.0F, 14.0F, 1.0F), ModelTransform.of(-3.3F, 5.0F, -5.0F, -0.1F, 0.0F, 0.04F));
            skirt.addChild("right_back", ModelPartBuilder.create().mirrored().uv(86, 36).cuboid(-3.6F, 0.0F, 0.0F, 7.0F, 15.0F, 1.0F), ModelTransform.of(-3.3F, 4.0F, 5.0F, 0.12F, 0.0F, 0.04F));
            skirt.addChild("right_side_a", ModelPartBuilder.create().mirrored().uv(94, 0).cuboid(-1.0F, 0.0F, -3.0F, 1.0F, 14.0F, 6.0F), ModelTransform.of(-5.4F, 5.0F, -2.6F, 0.0F, 0.0F, 0.12F));
            skirt.addChild("right_side_b", ModelPartBuilder.create().mirrored().uv(34, 0).cuboid(-1.0F, 0.0F, -3.0F, 1.0F, 15.0F, 6.0F), ModelTransform.of(-5.4F, 4.0F, 3.0F, 0.05F, 0.0F, 0.14F));
            skirt.addChild("apron", ModelPartBuilder.create().uv(26, 21).cuboid(-4.0F, 0.0F, -1.0F, 8.0F, 15.0F, 1.0F).uv(110, 79).cuboid(-2.5F, 6.0F, -1.6F, 5.0F, 4.0F, 1.0F), ModelTransform.of(0.0F, 0.4F, -5.3F, -0.09F, 0.0F, 0.0F));
            skirt.addChild("belt", ModelPartBuilder.create().uv(84, 64).cuboid(-4.5F, -0.4F, -4.0F, 9.0F, 2.0F, 8.0F).uv(0, 37).cuboid(-5.6F, 1.2F, -5.4F, 11.2F, 4.0F, 11.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            ModelPartData keys = skirt.addChild("keys", ModelPartBuilder.create().uv(98, 86).cuboid(-2.5F, 0.0F, -0.5F, 5.0F, 1.0F, 1.0F).uv(40, 88).cuboid(-2.5F, 4.0F, -0.5F, 5.0F, 1.0F, 1.0F).uv(122, 83).cuboid(-2.5F, 1.0F, -0.5F, 1.0F, 3.0F, 1.0F).uv(110, 84).cuboid(1.5F, 1.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(5.3F, 1.6F, -2.4F, 0.0F, 0.5F, -0.16F));
            keys.addChild("key0", ModelPartBuilder.create().uv(66, 86).cuboid(-1.5F, 0.0F, -0.5F, 3.0F, 2.0F, 1.0F).uv(122, 73).cuboid(-0.5F, 2.0F, -0.5F, 1.0F, 4.0F, 1.0F).uv(122, 87).cuboid(0.5F, 3.6F, -0.4F, 2.0F, 1.0F, 0.8F).uv(98, 88).cuboid(0.5F, 5.1F, -0.4F, 1.4F, 0.9F, 0.8F), ModelTransform.of(-1.6F, 4.4F, -0.15F, 0.0F, 0.0F, 0.34F));
            keys.addChild("key1", ModelPartBuilder.create().uv(74, 86).cuboid(-1.5F, 0.0F, -0.5F, 3.0F, 2.0F, 1.0F).uv(118, 73).cuboid(-0.5F, 2.0F, -0.5F, 1.0F, 5.0F, 1.0F).uv(104, 88).cuboid(0.5F, 4.6F, -0.4F, 2.0F, 1.0F, 0.8F).uv(110, 88).cuboid(0.5F, 6.1F, -0.4F, 1.4F, 0.9F, 0.8F), ModelTransform.of(-0.4F, 4.4F, -0.05F, 0.0F, 0.4F, 0.06F));
            keys.addChild("key2", ModelPartBuilder.create().uv(82, 86).cuboid(-1.5F, 0.0F, -0.5F, 3.0F, 2.0F, 1.0F).uv(114, 84).cuboid(-0.5F, 2.0F, -0.5F, 1.0F, 3.0F, 1.0F).uv(116, 88).cuboid(0.5F, 2.6F, -0.4F, 2.0F, 1.0F, 0.8F).uv(0, 89).cuboid(0.5F, 4.1F, -0.4F, 1.4F, 0.9F, 0.8F), ModelTransform.of(0.8F, 4.4F, 0.05F, 0.0F, 0.8F, -0.2F));
            keys.addChild("key3", ModelPartBuilder.create().uv(90, 86).cuboid(-1.5F, 0.0F, -0.5F, 3.0F, 2.0F, 1.0F).uv(122, 78).cuboid(-0.5F, 2.0F, -0.5F, 1.0F, 4.0F, 1.0F).uv(6, 89).cuboid(0.5F, 3.6F, -0.4F, 2.0F, 1.0F, 0.8F).uv(12, 89).cuboid(0.5F, 5.1F, -0.4F, 1.4F, 0.9F, 0.8F), ModelTransform.of(1.8F, 4.4F, 0.15F, 0.0F, 1.2F, -0.44F));
            ModelPartData torso = root.addChild("torso", ModelPartBuilder.create().uv(86, 20).cuboid(-4.5F, -9.0F, -3.0F, 9.0F, 10.0F, 6.0F).uv(70, 52).cuboid(-5.5F, -13.0F, -3.5F, 11.0F, 5.0F, 7.0F).uv(0, 65).cuboid(-4.0F, -14.6F, -0.4F, 8.0F, 5.0F, 5.0F), ModelTransform.of(0.0F, -20.0F, 0.0F, 0.2F, 0.0F, 0.0F));
            torso.addChild("left_flap", ModelPartBuilder.create().uv(70, 64).cuboid(0.0F, 0.0F, -1.0F, 6.0F, 11.0F, 1.0F), ModelTransform.of(0.4F, -13.2F, -3.6F, -0.05F, 0.0F, -0.1F));
            torso.addChild("right_flap", ModelPartBuilder.create().mirrored().uv(70, 64).cuboid(-6.0F, 0.0F, -1.0F, 6.0F, 11.0F, 1.0F), ModelTransform.of(-0.4F, -13.2F, -3.6F, -0.05F, 0.0F, 0.1F));
            torso.addChild("cape", ModelPartBuilder.create().uv(0, 21).cuboid(-6.0F, 0.0F, -0.5F, 12.0F, 15.0F, 1.0F), ModelTransform.of(0.0F, -13.6F, 3.7F, 0.12F, 0.0F, 0.0F));
            ModelPartData neck = torso.addChild("neck", ModelPartBuilder.create().uv(58, 65).cuboid(-1.5F, -5.0F, -1.5F, 3.0F, 6.0F, 3.0F), ModelTransform.of(0.0F, -12.6F, -1.4F, 0.42F, 0.0F, 0.0F));
            ModelPartData head = neck.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-4.5F, -13.0F, -3.5F, 9.0F, 13.0F, 8.0F).uv(40, 74).cuboid(-3.5F, -14.0F, -2.5F, 7.0F, 1.0F, 6.0F).uv(26, 65).cuboid(-4.0F, -1.2F, -4.1F, 8.0F, 1.0F, 8.0F, new Dilation(0.7F)).uv(0, 52).cuboid(-5.0F, -0.4F, -4.9F, 10.0F, 3.0F, 10.0F), ModelTransform.of(0.0F, -4.2F, -0.4F, -0.62F, 0.0F, 0.0F));
            ModelPartData mask = head.addChild("mask", ModelPartBuilder.create().uv(66, 81).cuboid(-4.5F, -13.0F, -4.5F, 9.0F, 4.0F, 1.0F).uv(24, 83).cuboid(-1.5F, -9.0F, -4.5F, 3.0F, 3.0F, 1.0F).uv(0, 87).cuboid(-4.5F, -6.0F, -4.5F, 9.0F, 1.0F, 1.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            mask.addChild("left_edge", ModelPartBuilder.create().uv(118, 84).cuboid(3.5F, -9.0F, -4.5F, 1.0F, 3.0F, 1.0F).uv(32, 83).cuboid(1.5F, -5.0F, -4.5F, 3.0F, 3.0F, 1.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            mask.addChild("right_edge", ModelPartBuilder.create().mirrored().uv(118, 84).cuboid(-4.5F, -9.0F, -4.5F, 1.0F, 3.0F, 1.0F).uv(32, 83).cuboid(-4.5F, -5.0F, -4.5F, 3.0F, 3.0F, 1.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            mask.addChild("jaw", ModelPartBuilder.create().uv(20, 87).cuboid(-4.4F, 0.0F, -4.4F, 8.8F, 1.0F, 1.0F), ModelTransform.pivot(0.0F, -2.0F, 0.0F));
            mask.addChild("left_brow", ModelPartBuilder.create().uv(52, 88).cuboid(-1.9F, -0.6F, -0.6F, 3.6F, 1.0F, 1.0F), ModelTransform.of(2.6F, -9.4F, -4.6F, 0.1F, 0.0F, 0.24F));
            mask.addChild("right_brow", ModelPartBuilder.create().mirrored().uv(52, 88).cuboid(-1.7F, -0.6F, -0.6F, 3.6F, 1.0F, 1.0F), ModelTransform.of(-2.6F, -9.4F, -4.6F, 0.1F, 0.0F, -0.24F));
            ModelPartData leftCorner = head.addChild("left_corner", ModelPartBuilder.create().uv(26, 74).cuboid(-1.5F, -3.8F, -2.0F, 3.0F, 5.0F, 4.0F), ModelTransform.of(3.2F, -12.2F, 0.4F, 0.0F, 0.0F, 1.42F));
            leftCorner.addChild("left_lop", ModelPartBuilder.create().uv(118, 64).cuboid(-1.0F, -5.0F, -1.5F, 2.0F, 6.0F, 3.0F), ModelTransform.of(-0.2F, -3.0F, 0.0F, 0.0F, 0.0F, 1.2F));
            ModelPartData rightCorner = head.addChild("right_corner", ModelPartBuilder.create().mirrored().uv(26, 74).cuboid(-1.5F, -3.8F, -2.0F, 3.0F, 5.0F, 4.0F), ModelTransform.of(-3.2F, -12.2F, 0.4F, 0.0F, 0.0F, -1.42F));
            rightCorner.addChild("right_lop", ModelPartBuilder.create().mirrored().uv(118, 64).cuboid(-1.0F, -5.0F, -1.5F, 2.0F, 6.0F, 3.0F), ModelTransform.of(0.2F, -3.0F, 0.0F, 0.0F, 0.0F, -1.2F));
            ModelPartData leftArm = torso.addChild("left_arm", ModelPartBuilder.create().uv(102, 36).cuboid(-1.5F, -1.0F, -2.0F, 4.0F, 12.0F, 4.0F), ModelTransform.of(5.8F, -11.4F, -0.4F, -0.3F, 0.0F, -0.16F));
            leftArm.addChild("left_sleeve", ModelPartBuilder.create().uv(106, 52).cuboid(-2.5F, 0.0F, -2.5F, 5.0F, 7.0F, 5.0F), ModelTransform.of(0.6F, 9.0F, 0.0F, 0.25F, 0.0F, 0.0F));
            ModelPartData leftFore = leftArm.addChild("left_fore", ModelPartBuilder.create().uv(118, 0).cuboid(-1.0F, -0.6F, -1.0F, 2.0F, 13.0F, 2.0F), ModelTransform.of(0.6F, 10.4F, 0.0F, -0.62F, 0.0F, 0.05F));
            ModelPartData leftHand = leftFore.addChild("left_hand", ModelPartBuilder.create().uv(86, 81).cuboid(-2.0F, 0.0F, -1.0F, 4.0F, 3.0F, 2.0F), ModelTransform.of(0.0F, 12.0F, 0.0F, 0.3F, 0.0F, 0.0F));
            leftHand.addChild("left_thumb", ModelPartBuilder.create().uv(98, 81).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(-1.8F, 0.5F, -0.6F, -0.35F, 0.0F, 0.55F));
            ModelPartData leftFinger0 = leftHand.addChild("left_finger0", ModelPartBuilder.create().uv(102, 81).cuboid(-0.45F, 0.0F, -0.45F, 0.9F, 3.2F, 0.9F), ModelTransform.of(-1.45F, 2.8F, 0.0F, 0.12F, 0.0F, 0.075F));
            leftFinger0.addChild("left_tip0", ModelPartBuilder.create().uv(106, 81).cuboid(-0.4F, 0.0F, -0.4F, 0.8F, 3.4F, 0.8F), ModelTransform.of(0.0F, 2.9F, 0.0F, 0.22F, 0.0F, 0.0F));
            ModelPartData leftFinger1 = leftHand.addChild("left_finger1", ModelPartBuilder.create().uv(0, 82).cuboid(-0.45F, 0.0F, -0.45F, 0.9F, 4.0F, 0.9F), ModelTransform.of(-0.45F, 2.8F, 0.0F, 0.12F, 0.0F, 0.025F));
            leftFinger1.addChild("left_tip1", ModelPartBuilder.create().uv(4, 82).cuboid(-0.4F, 0.0F, -0.4F, 0.8F, 4.0F, 0.8F), ModelTransform.of(0.0F, 3.7F, 0.0F, 0.22F, 0.0F, 0.0F));
            ModelPartData leftFinger2 = leftHand.addChild("left_finger2", ModelPartBuilder.create().uv(8, 82).cuboid(-0.45F, 0.0F, -0.45F, 0.9F, 4.0F, 0.9F), ModelTransform.of(0.55F, 2.8F, 0.0F, 0.12F, 0.0F, -0.025F));
            leftFinger2.addChild("left_tip2", ModelPartBuilder.create().uv(12, 82).cuboid(-0.4F, 0.0F, -0.4F, 0.8F, 4.0F, 0.8F), ModelTransform.of(0.0F, 3.7F, 0.0F, 0.22F, 0.0F, 0.0F));
            ModelPartData leftFinger3 = leftHand.addChild("left_finger3", ModelPartBuilder.create().uv(16, 82).cuboid(-0.45F, 0.0F, -0.45F, 0.9F, 3.2F, 0.9F), ModelTransform.of(1.55F, 2.8F, 0.0F, 0.12F, 0.0F, -0.075F));
            leftFinger3.addChild("left_tip3", ModelPartBuilder.create().uv(20, 82).cuboid(-0.4F, 0.0F, -0.4F, 0.8F, 3.4F, 0.8F), ModelTransform.of(0.0F, 2.9F, 0.0F, 0.22F, 0.0F, 0.0F));
            ModelPartData rightArm = torso.addChild("right_arm", ModelPartBuilder.create().mirrored().uv(102, 36).cuboid(-2.5F, -1.0F, -2.0F, 4.0F, 12.0F, 4.0F), ModelTransform.of(-5.8F, -11.4F, -0.4F, -0.3F, 0.0F, 0.16F));
            rightArm.addChild("right_sleeve", ModelPartBuilder.create().mirrored().uv(106, 52).cuboid(-2.5F, 0.0F, -2.5F, 5.0F, 7.0F, 5.0F), ModelTransform.of(-0.6F, 9.0F, 0.0F, 0.25F, 0.0F, 0.0F));
            ModelPartData rightFore = rightArm.addChild("right_fore", ModelPartBuilder.create().mirrored().uv(118, 0).cuboid(-1.0F, -0.6F, -1.0F, 2.0F, 13.0F, 2.0F), ModelTransform.of(-0.6F, 10.4F, 0.0F, -0.62F, 0.0F, -0.05F));
            ModelPartData rightHand = rightFore.addChild("right_hand", ModelPartBuilder.create().mirrored().uv(86, 81).cuboid(-2.0F, 0.0F, -1.0F, 4.0F, 3.0F, 2.0F), ModelTransform.of(0.0F, 12.0F, 0.0F, 0.3F, 0.0F, 0.0F));
            rightHand.addChild("right_thumb", ModelPartBuilder.create().mirrored().uv(98, 81).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(1.8F, 0.5F, -0.6F, -0.35F, 0.0F, -0.55F));
            ModelPartData rightFinger0 = rightHand.addChild("right_finger0", ModelPartBuilder.create().mirrored().uv(102, 81).cuboid(-0.45F, 0.0F, -0.45F, 0.9F, 3.2F, 0.9F), ModelTransform.of(1.45F, 2.8F, 0.0F, 0.12F, 0.0F, -0.075F));
            rightFinger0.addChild("right_tip0", ModelPartBuilder.create().mirrored().uv(106, 81).cuboid(-0.4F, 0.0F, -0.4F, 0.8F, 3.4F, 0.8F), ModelTransform.of(0.0F, 2.9F, 0.0F, 0.22F, 0.0F, 0.0F));
            ModelPartData rightFinger1 = rightHand.addChild("right_finger1", ModelPartBuilder.create().mirrored().uv(0, 82).cuboid(-0.45F, 0.0F, -0.45F, 0.9F, 4.0F, 0.9F), ModelTransform.of(0.45F, 2.8F, 0.0F, 0.12F, 0.0F, -0.025F));
            rightFinger1.addChild("right_tip1", ModelPartBuilder.create().mirrored().uv(4, 82).cuboid(-0.4F, 0.0F, -0.4F, 0.8F, 4.0F, 0.8F), ModelTransform.of(0.0F, 3.7F, 0.0F, 0.22F, 0.0F, 0.0F));
            ModelPartData rightFinger2 = rightHand.addChild("right_finger2", ModelPartBuilder.create().mirrored().uv(8, 82).cuboid(-0.45F, 0.0F, -0.45F, 0.9F, 4.0F, 0.9F), ModelTransform.of(-0.55F, 2.8F, 0.0F, 0.12F, 0.0F, 0.025F));
            rightFinger2.addChild("right_tip2", ModelPartBuilder.create().mirrored().uv(12, 82).cuboid(-0.4F, 0.0F, -0.4F, 0.8F, 4.0F, 0.8F), ModelTransform.of(0.0F, 3.7F, 0.0F, 0.22F, 0.0F, 0.0F));
            ModelPartData rightFinger3 = rightHand.addChild("right_finger3", ModelPartBuilder.create().mirrored().uv(16, 82).cuboid(-0.45F, 0.0F, -0.45F, 0.9F, 3.2F, 0.9F), ModelTransform.of(-1.55F, 2.8F, 0.0F, 0.12F, 0.0F, 0.075F));
            rightFinger3.addChild("right_tip3", ModelPartBuilder.create().mirrored().uv(20, 82).cuboid(-0.4F, 0.0F, -0.4F, 0.8F, 3.4F, 0.8F), ModelTransform.of(0.0F, 2.9F, 0.0F, 0.22F, 0.0F, 0.0F));
            leftFore.addChild("stack", ModelPartBuilder.create().uv(84, 74).cuboid(-3.5F, -1.5F, -5.0F, 7.0F, 1.0F, 6.0F).uv(0, 75).cuboid(-3.4F, -2.5F, -4.9F, 6.8F, 1.0F, 5.8F).uv(40, 81).cuboid(-3.5F, -3.5F, -5.0F, 7.0F, 1.0F, 6.0F), ModelTransform.of(0.2F, 7.5F, -1.2F, 0.55F, 0.0F, 0.0F));
            return TexturedModelData.of(data, 128, 128);
        }

        @Override
        public ModelPart getPart() {
            return this.root;
        }

        @Override
        public void setAngles(MatronEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
            this.root.traverse().forEach(ModelPart::resetTransform);
            int state = e == null ? MatronEntity.WALKS : e.state();
            float t = e == null ? 0.0F : e.stateAge + (age - MathHelper.floor(age));
            float go = MathHelper.clamp(limbDistance * 1.6F, 0.0F, 1.0F), breath = MathHelper.sin(age * 0.045F);
            // she glides; what she wears comes after, each sheet a little later than the one before it
            this.root.pivotY += MathHelper.sin(age * 0.09F) * 0.25F;
            this.skirt.pitch = go * 0.16F;
            this.skirt.roll = MathHelper.sin(age * 0.05F) * 0.02F;
            for (int s = 0; s < 2; s++) {
                float w = s == 0 ? 1.0F : -1.0F, p = age * 0.11F + s * 1.9F;
                this.front[s].pitch += MathHelper.sin(p) * 0.04F + go * (0.10F + MathHelper.sin(limbAngle * 0.7F + s * PI) * 0.10F);
                this.back[s].pitch += MathHelper.sin(p + 1.3F) * 0.04F + go * (0.42F + MathHelper.sin(limbAngle * 0.7F + 1.0F + s) * 0.09F);
                this.sideA[s].roll += w * -(MathHelper.sin(p + 0.7F) * 0.03F + go * 0.05F);
                this.sideB[s].roll += w * -(MathHelper.sin(p + 2.0F) * 0.04F + go * 0.09F);
                this.sideB[s].pitch += go * 0.20F;
                this.flap[s].pitch += MathHelper.sin(p + 0.4F) * 0.03F - go * 0.05F;
                this.corner[s].roll += w * (MathHelper.sin(age * 0.07F + s * 2.0F) * 0.05F + 0.02F);
                this.lop[s].roll += w * MathHelper.sin(age * 0.07F + s * 2.0F - 0.8F) * 0.12F;
                this.corner[s].pitch += go * 0.12F;
                this.arm[s].pitch += breath * 0.03F + go * 0.10F;
                this.sleeve[s].pitch += MathHelper.sin(p + 0.9F) * 0.05F + go * 0.25F;
                this.fore[s].pitch += MathHelper.sin(age * 0.05F + s) * 0.04F;
                for (int i = 0; i < 4; i++) {
                    // fingers that are never quite still
                    float f = MathHelper.sin(age * 0.13F + i * 0.8F + s * 2.2F);
                    this.finger[s][i].pitch += f * 0.09F;
                    this.tip[s][i].pitch += f * 0.12F;
                }
            }
            this.apron.pitch += go * 0.14F + MathHelper.sin(age * 0.10F + 0.5F) * 0.02F;
            this.cape.pitch += go * 0.20F + MathHelper.sin(age * 0.08F) * 0.03F;
            this.torso.pitch += breath * 0.02F;
            this.keys.pitch += MathHelper.sin(age * 0.21F) * (0.06F + go * 0.16F);
            this.keys.roll += MathHelper.sin(age * 0.17F + 1.0F) * (0.05F + go * 0.12F);
            for (int i = 0; i < 4; i++) {
                this.key[i].roll += MathHelper.sin(age * 0.26F + i * 1.4F) * (0.08F + go * 0.20F);
                this.key[i].pitch += MathHelper.sin(age * 0.22F + i * 0.9F) * (0.08F + go * 0.16F);
            }
            // the cloth is drawn in and let go: a mouth that opens and shuts under it
            float gasp = 0.5F + 0.5F * MathHelper.sin(age * 0.045F + 0.6F);
            this.jaw.pivotY += gasp * 0.5F;
            this.head.zScale = 0.97F + gasp * 0.05F;
            this.head.xScale = 1.02F - gasp * 0.03F;
            // the pillowcase turns to whoever breathes
            this.head.yaw += headYaw * DEG * 0.7F;
            this.head.roll += MathHelper.sin(age * 0.031F) * 0.10F;
            this.head.pitch += headPitch * DEG * 0.4F;
            this.stack.visible = state == MatronEntity.WALKS || state == MatronEntity.GOES;
            if (this.stack.visible) {
                // over the left arm there is always something folded
                to(this.arm[0], 1.0F, -0.55F, 0.10F, -0.10F);
                to(this.fore[0], 1.0F, -1.05F, 0.0F, 0.22F);
            }
            switch (state) {
                case MatronEntity.BENDS -> {
                    // over the bed, till the pillowcase is a hand's breadth from another face, wherever that lies
                    float k = soft(t / 14.0F), far = 1.75F, high = 0.89F;
                    net.minecraft.entity.Entity who = e.whom();
                    if (who != null) {
                        net.minecraft.util.math.Vec3d d = who.getEyePos().subtract(e.getPos());
                        far = (float)(-d.x * MathHelper.sin(e.bodyYaw * DEG) + d.z * MathHelper.cos(e.bodyYaw * DEG));
                        high = (float)d.y;
                    }
                    // (her back is 0.79 of a block long and begins 1.25 over the floor; from its end to the middle of the face it is 0.7 on, as the head is held)
                    float lean = (float)Math.acos(MathHelper.clamp((high + 0.36F - 1.25F) / 0.79F, -0.45F, 0.85F)), on = MathHelper.clamp(far - 1.10F - 0.79F * MathHelper.sin(lean), -0.8F, 0.5F);
                    this.root.pivotZ -= on * 16.0F * k;
                    this.torso.pitch = MathHelper.lerp(k, this.torso.pitch, lean);
                    this.neck.pitch = MathHelper.lerp(k, this.neck.pitch, (1.05F - lean) * 0.6F);
                    this.head.pitch = MathHelper.lerp(k, this.head.pitch, (1.05F - lean) * 0.4F);
                    this.head.roll += k * MathHelper.sin(t * 0.10F) * 0.22F;
                    this.cape.pitch -= k * 0.40F;
                    for (int s = 0; s < 2; s++) {
                        float w = s == 0 ? 1.0F : -1.0F, pat = MathHelper.sin(t * 0.22F + s * PI) * 0.10F * k;
                        // her elbows stand up behind her back, like those of a mantis, and her hands feel for the pillow on either side
                        to(this.arm[s], k, 3.85F - lean, 0.0F, 0.34F * w);
                        to(this.fore[s], k, -3.55F + pat, 0.0F, -0.20F * w);
                        this.flap[s].pitch -= k * 0.70F;
                    }
                }
                case MatronEntity.LISTENS -> {
                    float k = soft(t / 5.0F);
                    this.torso.pitch += k * 0.70F;
                    this.head.pitch -= k * 0.25F;
                    // it is turned on its side, as a bird does
                    this.head.roll += k * (0.62F + MathHelper.sin(t * 0.9F) * 0.02F);
                    this.head.yaw += k * 0.25F;
                    for (int s = 0; s < 2; s++) {
                        float w = s == 0 ? 1.0F : -1.0F;
                        to(this.arm[s], k, -0.60F, 0.0F, -0.42F * w);
                        to(this.fore[s], k, -0.90F, 0.0F, 0.10F * w);
                        this.fingers(s, k * -0.25F);
                    }
                }
                case MatronEntity.FINDS -> {
                    // up to her full height, arms and sheets spread wide
                    float k = soft(t / 7.0F), shake = MathHelper.sin(t * 1.7F) * 0.03F;
                    this.torso.pitch = MathHelper.lerp(k, this.torso.pitch, -0.12F);
                    this.neck.pitch = MathHelper.lerp(k, this.neck.pitch, 0.10F);
                    this.head.pitch = MathHelper.lerp(k, this.head.pitch, 0.16F);
                    this.head.roll += shake;
                    this.root.pivotY -= k * 1.6F;
                    for (int s = 0; s < 2; s++) {
                        float w = s == 0 ? 1.0F : -1.0F;
                        to(this.arm[s], k, -1.10F + shake, 0.0F, -1.15F * w);
                        to(this.fore[s], k, -0.55F, 0.0F, 0.35F * w);
                        to(this.sleeve[s], k, 0.65F, 0.0F, 0.0F);
                        this.fingers(s, k * -0.45F);
                        this.back[s].pitch += k * 0.18F;
                        this.sideA[s].roll -= w * k * 0.20F;
                        this.sideB[s].roll -= w * k * 0.26F;
                        // even the corners of the pillowcase stand up
                        this.corner[s].roll -= w * k * 0.75F;
                        this.lop[s].roll -= w * k * 0.80F;
                        this.brow[s].roll -= w * k * 0.55F;
                        this.brow[s].pivotY += k * 0.4F;
                    }
                    this.jaw.pivotY += k * 0.9F;
                }
                case MatronEntity.TUCKS -> {
                    // round and round
                    float k = soft(t / 5.0F), round = t * 0.55F;
                    this.torso.pitch += k * 0.42F;
                    this.torso.yaw += MathHelper.sin(round) * 0.26F * k;
                    for (int s = 0; s < 2; s++) {
                        float w = s == 0 ? 1.0F : -1.0F;
                        to(this.arm[s], k, -1.22F + MathHelper.sin(round + s * PI) * 0.34F, 0.0F, -0.42F * w + MathHelper.cos(round + s * PI) * 0.20F);
                        to(this.fore[s], k, -0.62F, 0.0F, 0.50F * w);
                        this.fingers(s, k * 0.45F);
                    }
                }
                case MatronEntity.SCOLDS -> {
                    float k = rise(t, 6.0F, 46.0F, 8.0F), wag = MathHelper.sin(t * 0.55F) * 0.22F;
                    this.jaw.pivotY += k * (0.4F + 0.5F * MathHelper.abs(MathHelper.sin(t * 0.8F)));
                    this.brow[0].roll -= k * 0.50F;
                    this.brow[1].roll += k * 0.50F;
                    this.torso.pitch += k * 0.20F;
                    this.head.pitch -= k * 0.05F;
                    this.head.yaw += k * wag * 0.6F;
                    to(this.arm[1], k, -1.35F, 0.0F, 0.12F);
                    to(this.fore[1], k, -1.10F, 0.0F, wag);
                    // one finger is up, the others are bent
                    for (int i = 0; i < 4; i++) {
                        this.finger[1][i].pitch += k * (i == 2 ? 0.0F : 1.25F);
                        this.tip[1][i].pitch += k * (i == 2 ? 0.0F : 1.30F);
                    }
                }
                default -> {
                }
            }
        }

        /** Closes or spreads a hand. */
        private void fingers(int s, float by) {
            for (int i = 0; i < 4; i++) {
                this.finger[s][i].pitch += by;
                this.tip[s][i].pitch += by * 1.2F;
                this.finger[s][i].roll *= by < 0.0F ? 1.0F - by * 5.0F : 1.0F;
            }
            this.thumb[s].roll *= by < 0.0F ? 1.0F - by * 2.0F : 1.0F;
        }
    }

    // ------------------------------------------------------------------------------------------------ one who has overslept

    /** A guest in a night shirt, with a beard that has gone on growing, and on his back the back of the armchair he has grown into. */
    public static final class Oversleeper extends SinglePartEntityModel<OversleeperEntity> {
        public static final EntityModelLayer LAYER = layer("hotel_oversleeper");
        final ModelPart root, body, neck, head, jaw, beard, beardB, beardC, cap, capB, capC, capD, tassel, chair, hemFront, hemBack;
        private final ModelPart[] leg = new ModelPart[2], shin = new ModelPart[2], foot = new ModelPart[2], arm = new ModelPart[2], fore = new ModelPart[2], hand = new ModelPart[2], lid = new ModelPart[2], spring = new ModelPart[3];
        private final ModelPart[][] finger = new ModelPart[2][3], tip = new ModelPart[2][3];

        public Oversleeper(ModelPart part) {
            this.root = part.getChild("root");
            this.body = this.root.getChild("body");
            this.hemFront = this.body.getChild("hem_front");
            this.hemBack = this.body.getChild("hem_back");
            this.neck = this.body.getChild("neck");
            this.head = this.neck.getChild("head");
            this.jaw = this.head.getChild("jaw");
            this.beard = this.jaw.getChild("beard");
            this.beardB = this.beard.getChild("beard_b");
            this.beardC = this.beardB.getChild("beard_c");
            this.cap = this.head.getChild("cap");
            this.capB = this.cap.getChild("cap_b");
            this.capC = this.capB.getChild("cap_c");
            this.capD = this.capC.getChild("cap_d");
            this.tassel = this.capD.getChild("tassel");
            this.chair = this.body.getChild("chair");
            for (int i = 0; i < 3; i++) {
                this.spring[i] = this.chair.getChild("spring" + i);
            }
            for (int s = 0; s < 2; s++) {
                this.leg[s] = this.root.getChild(SIDES[s] + "_leg");
                this.shin[s] = this.leg[s].getChild(SIDES[s] + "_shin");
                this.foot[s] = this.shin[s].getChild(SIDES[s] + "_foot");
                this.arm[s] = this.body.getChild(SIDES[s] + "_arm");
                this.fore[s] = this.arm[s].getChild(SIDES[s] + "_fore");
                this.hand[s] = this.fore[s].getChild(SIDES[s] + "_hand");
                this.lid[s] = this.head.getChild(SIDES[s] + "_lid");
                for (int i = 0; i < 3; i++) {
                    this.finger[s][i] = this.hand[s].getChild(SIDES[s] + "_finger" + i);
                    this.tip[s][i] = this.finger[s][i].getChild(SIDES[s] + "_tip" + i);
                }
            }
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData top = data.getRoot();
            ModelPartData root = top.addChild("root", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 24.0F, 0.0F));
            ModelPartData leftLeg = root.addChild("left_leg", ModelPartBuilder.create().uv(0, 33).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F), ModelTransform.pivot(2.5F, -12.0F, 0.0F));
            ModelPartData leftShin = leftLeg.addChild("left_shin", ModelPartBuilder.create().uv(112, 47).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F), ModelTransform.pivot(0.0F, 6.6F, 0.0F));
            leftShin.addChild("left_foot", ModelPartBuilder.create().uv(78, 47).cuboid(-1.9F, -0.6F, -4.0F, 4.0F, 2.0F, 6.0F).uv(22, 64).cuboid(-1.4F, 0.2F, -4.6F, 3.0F, 1.0F, 1.0F), ModelTransform.pivot(0.0F, 4.2F, 0.0F));
            ModelPartData rightLeg = root.addChild("right_leg", ModelPartBuilder.create().mirrored().uv(0, 33).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F), ModelTransform.pivot(-2.5F, -12.0F, 0.0F));
            ModelPartData rightShin = rightLeg.addChild("right_shin", ModelPartBuilder.create().mirrored().uv(112, 47).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F), ModelTransform.pivot(0.0F, 6.6F, 0.0F));
            rightShin.addChild("right_foot", ModelPartBuilder.create().mirrored().uv(78, 47).cuboid(-2.1F, -0.6F, -4.0F, 4.0F, 2.0F, 6.0F).uv(22, 64).cuboid(-1.6F, 0.2F, -4.6F, 3.0F, 1.0F, 1.0F), ModelTransform.pivot(0.0F, 4.2F, 0.0F));
            ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(52, 14).cuboid(-5.0F, -4.0F, -3.0F, 10.0F, 7.0F, 6.0F).uv(52, 0).cuboid(-5.5F, -9.5F, -3.6F, 11.0F, 7.0F, 7.0F).uv(0, 21).cuboid(-5.0F, -14.0F, -3.0F, 10.0F, 6.0F, 6.0F).uv(72, 38).cuboid(-1.0F, -13.0F, -3.7F, 2.0F, 9.0F, 1.0F), ModelTransform.of(0.0F, -12.0F, 0.0F, 0.14F, 0.0F, 0.0F));
            body.addChild("hem_front", ModelPartBuilder.create().uv(36, 55).cuboid(-5.0F, 0.0F, -0.5F, 10.0F, 5.0F, 1.0F), ModelTransform.of(0.0F, 2.4F, -2.8F, -0.1F, 0.0F, 0.0F));
            body.addChild("hem_back", ModelPartBuilder.create().uv(36, 48).cuboid(-5.0F, 0.0F, -0.5F, 10.0F, 6.0F, 1.0F), ModelTransform.of(0.0F, 2.4F, 2.8F, 0.1F, 0.0F, 0.0F));
            body.addChild("left_hem", ModelPartBuilder.create().uv(16, 33).cuboid(-0.5F, 0.0F, -3.0F, 1.0F, 5.0F, 6.0F), ModelTransform.of(4.9F, 2.4F, 0.0F, 0.0F, 0.0F, -0.1F));
            body.addChild("right_hem", ModelPartBuilder.create().mirrored().uv(16, 33).cuboid(-0.5F, 0.0F, -3.0F, 1.0F, 5.0F, 6.0F), ModelTransform.of(-4.9F, 2.4F, 0.0F, 0.0F, 0.0F, 0.1F));
            ModelPartData neck = body.addChild("neck", ModelPartBuilder.create().uv(0, 53).cuboid(-1.5F, -3.0F, -1.5F, 3.0F, 4.0F, 3.0F), ModelTransform.of(0.0F, -13.4F, -0.8F, 0.2F, 0.0F, 0.0F));
            ModelPartData head = neck.addChild("head", ModelPartBuilder.create().uv(88, 0).cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 6.0F, 8.0F).uv(0, 44).cuboid(-3.5F, -3.0F, -3.4F, 7.0F, 2.0F, 7.0F).uv(112, 55).cuboid(-1.0F, -5.0F, -5.6F, 2.0F, 3.0F, 2.0F, HAIR).uv(28, 56).cuboid(-4.6F, -5.4F, -0.6F, 1.0F, 3.0F, 2.0F).uv(20, 59).cuboid(3.6F, -5.4F, -0.6F, 1.0F, 3.0F, 2.0F), ModelTransform.of(0.0F, -2.2F, -0.2F, 0.12F, 0.0F, 0.0F));
            head.addChild("left_lid", ModelPartBuilder.create().uv(110, 60).cuboid(-1.5F, -0.5F, -0.6F, 3.0F, 2.0F, 1.0F).uv(12, 64).cuboid(-1.6F, -1.6F, -0.9F, 3.2F, 1.0F, 1.0F), ModelTransform.pivot(2.0F, -5.6F, -4.0F));
            head.addChild("right_lid", ModelPartBuilder.create().mirrored().uv(110, 60).cuboid(-1.5F, -0.5F, -0.6F, 3.0F, 2.0F, 1.0F).uv(12, 64).cuboid(-1.6F, -1.6F, -0.9F, 3.2F, 1.0F, 1.0F), ModelTransform.pivot(-2.0F, -5.6F, -4.0F));
            ModelPartData jaw = head.addChild("jaw", ModelPartBuilder.create().uv(58, 55).cuboid(-3.0F, 0.0F, -3.6F, 6.0F, 2.0F, 4.0F), ModelTransform.of(0.0F, -2.4F, -0.4F, 0.16F, 0.0F, 0.0F));
            ModelPartData beard = jaw.addChild("beard", ModelPartBuilder.create().uv(78, 38).cuboid(-3.5F, 0.0F, -1.0F, 7.0F, 7.0F, 2.0F).uv(98, 60).cuboid(-2.6F, -1.6F, -1.2F, 5.0F, 2.0F, 1.0F), ModelTransform.of(0.0F, 0.9F, -3.2F, -0.06F, 0.0F, 0.0F));
            ModelPartData beardB = beard.addChild("beard_b", ModelPartBuilder.create().uv(98, 47).cuboid(-2.5F, 0.0F, -0.8F, 5.0F, 6.0F, 1.6F), ModelTransform.of(0.0F, 6.4F, 0.0F, 0.05F, 0.0F, 0.0F));
            beardB.addChild("beard_c", ModelPartBuilder.create().uv(20, 53).cuboid(-1.5F, 0.0F, -0.5F, 3.0F, 5.0F, 1.0F), ModelTransform.of(0.0F, 5.6F, 0.0F, 0.05F, 0.0F, 0.0F));
            ModelPartData cap = head.addChild("cap", ModelPartBuilder.create().uv(32, 27).cuboid(-4.5F, -1.8F, -4.5F, 9.0F, 2.0F, 9.0F, new Dilation(0.1F)).uv(68, 27).cuboid(-4.0F, -4.6F, -4.0F, 8.0F, 3.0F, 8.0F), ModelTransform.of(0.0F, -7.4F, 0.0F, -0.12F, 0.0F, 0.06F));
            ModelPartData capB = cap.addChild("cap_b", ModelPartBuilder.create().uv(100, 26).cuboid(-3.0F, -4.4F, -3.0F, 6.0F, 5.0F, 6.0F), ModelTransform.of(0.0F, -4.0F, 0.8F, -0.55F, 0.0F, 0.42F));
            ModelPartData capC = capB.addChild("cap_c", ModelPartBuilder.create().uv(100, 37).cuboid(-2.0F, -5.0F, -2.0F, 4.0F, 6.0F, 4.0F), ModelTransform.of(0.0F, -3.9F, 0.0F, -0.55F, 0.0F, 0.62F));
            ModelPartData capD = capC.addChild("cap_d", ModelPartBuilder.create().uv(28, 48).cuboid(-1.0F, -5.0F, -1.0F, 2.0F, 6.0F, 2.0F), ModelTransform.of(0.0F, -4.4F, 0.0F, -0.35F, 0.0F, 0.5F));
            capD.addChild("tassel", ModelPartBuilder.create().uv(78, 55).cuboid(-1.5F, -3.0F, -1.5F, 3.0F, 3.0F, 3.0F).uv(0, 60).cuboid(-1.0F, -4.6F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.pivot(0.0F, -4.6F, 0.0F));
            ModelPartData leftArm = body.addChild("left_arm", ModelPartBuilder.create().uv(84, 14).cuboid(-1.6F, -1.0F, -2.0F, 4.0F, 9.0F, 4.0F), ModelTransform.of(5.4F, -12.6F, 0.0F, -0.2F, 0.0F, -0.1F));
            ModelPartData leftFore = leftArm.addChild("left_fore", ModelPartBuilder.create().uv(116, 37).cuboid(-1.5F, -0.4F, -1.5F, 3.0F, 7.0F, 3.0F).uv(58, 48).cuboid(-2.0F, 4.4F, -2.0F, 4.0F, 3.0F, 4.0F, new Dilation(0.15F)), ModelTransform.of(0.4F, 7.4F, 0.0F, -0.3F, 0.0F, 0.0F));
            ModelPartData leftHand = leftFore.addChild("left_hand", ModelPartBuilder.create().uv(102, 55).cuboid(-1.5F, 0.0F, -1.0F, 3.0F, 3.0F, 2.0F), ModelTransform.of(0.0F, 7.0F, 0.0F, 0.1F, 0.0F, 0.0F));
            ModelPartData leftFinger0 = leftHand.addChild("left_finger0", ModelPartBuilder.create().uv(122, 63).cuboid(-0.45F, 0.0F, -0.45F, 0.9F, 1.6F, 0.9F), ModelTransform.of(-1.05F, 2.8F, 0.0F, 0.12F, 0.0F, 0.08F));
            leftFinger0.addChild("left_tip0", ModelPartBuilder.create().uv(8, 60).cuboid(-0.4F, 0.0F, -0.4F, 0.8F, 2.2F, 0.8F), ModelTransform.of(0.0F, 1.3F, 0.0F, 0.22F, 0.0F, 0.0F));
            ModelPartData leftFinger1 = leftHand.addChild("left_finger1", ModelPartBuilder.create().uv(12, 60).cuboid(-0.45F, 0.0F, -0.45F, 0.9F, 2.4F, 0.9F), ModelTransform.of(-0.05F, 2.8F, 0.0F, 0.12F, 0.0F, 0.0F));
            leftFinger1.addChild("left_tip1", ModelPartBuilder.create().uv(16, 60).cuboid(-0.4F, 0.0F, -0.4F, 0.8F, 2.8F, 0.8F), ModelTransform.of(0.0F, 2.1F, 0.0F, 0.22F, 0.0F, 0.0F));
            ModelPartData leftFinger2 = leftHand.addChild("left_finger2", ModelPartBuilder.create().uv(8, 64).cuboid(-0.45F, 0.0F, -0.45F, 0.9F, 1.6F, 0.9F), ModelTransform.of(0.95F, 2.8F, 0.0F, 0.12F, 0.0F, -0.08F));
            leftFinger2.addChild("left_tip2", ModelPartBuilder.create().uv(90, 60).cuboid(-0.4F, 0.0F, -0.4F, 0.8F, 2.2F, 0.8F), ModelTransform.of(0.0F, 1.3F, 0.0F, 0.22F, 0.0F, 0.0F));
            leftHand.addChild("left_thumb", ModelPartBuilder.create().uv(94, 60).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-1.4F, 0.4F, -0.6F, -0.3F, 0.0F, 0.5F));
            ModelPartData rightArm = body.addChild("right_arm", ModelPartBuilder.create().mirrored().uv(84, 14).cuboid(-2.4F, -1.0F, -2.0F, 4.0F, 9.0F, 4.0F), ModelTransform.of(-5.4F, -12.6F, 0.0F, -0.2F, 0.0F, 0.1F));
            ModelPartData rightFore = rightArm.addChild("right_fore", ModelPartBuilder.create().mirrored().uv(116, 37).cuboid(-1.5F, -0.4F, -1.5F, 3.0F, 7.0F, 3.0F).uv(58, 48).cuboid(-2.0F, 4.4F, -2.0F, 4.0F, 3.0F, 4.0F, new Dilation(0.15F)), ModelTransform.of(-0.4F, 7.4F, 0.0F, -0.3F, 0.0F, 0.0F));
            ModelPartData rightHand = rightFore.addChild("right_hand", ModelPartBuilder.create().mirrored().uv(102, 55).cuboid(-1.5F, 0.0F, -1.0F, 3.0F, 3.0F, 2.0F), ModelTransform.of(0.0F, 7.0F, 0.0F, 0.1F, 0.0F, 0.0F));
            ModelPartData rightFinger0 = rightHand.addChild("right_finger0", ModelPartBuilder.create().mirrored().uv(122, 63).cuboid(-0.45F, 0.0F, -0.45F, 0.9F, 1.6F, 0.9F), ModelTransform.of(1.05F, 2.8F, 0.0F, 0.12F, 0.0F, -0.08F));
            rightFinger0.addChild("right_tip0", ModelPartBuilder.create().mirrored().uv(8, 60).cuboid(-0.4F, 0.0F, -0.4F, 0.8F, 2.2F, 0.8F), ModelTransform.of(0.0F, 1.3F, 0.0F, 0.22F, 0.0F, 0.0F));
            ModelPartData rightFinger1 = rightHand.addChild("right_finger1", ModelPartBuilder.create().mirrored().uv(12, 60).cuboid(-0.45F, 0.0F, -0.45F, 0.9F, 2.4F, 0.9F), ModelTransform.of(0.05F, 2.8F, 0.0F, 0.12F, 0.0F, -0.0F));
            rightFinger1.addChild("right_tip1", ModelPartBuilder.create().mirrored().uv(16, 60).cuboid(-0.4F, 0.0F, -0.4F, 0.8F, 2.8F, 0.8F), ModelTransform.of(0.0F, 2.1F, 0.0F, 0.22F, 0.0F, 0.0F));
            ModelPartData rightFinger2 = rightHand.addChild("right_finger2", ModelPartBuilder.create().mirrored().uv(8, 64).cuboid(-0.45F, 0.0F, -0.45F, 0.9F, 1.6F, 0.9F), ModelTransform.of(-0.95F, 2.8F, 0.0F, 0.12F, 0.0F, 0.08F));
            rightFinger2.addChild("right_tip2", ModelPartBuilder.create().mirrored().uv(90, 60).cuboid(-0.4F, 0.0F, -0.4F, 0.8F, 2.2F, 0.8F), ModelTransform.of(0.0F, 1.3F, 0.0F, 0.22F, 0.0F, 0.0F));
            rightHand.addChild("right_thumb", ModelPartBuilder.create().mirrored().uv(94, 60).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(1.4F, 0.4F, -0.6F, -0.3F, 0.0F, -0.5F));
            ModelPartData chair = body.addChild("chair", ModelPartBuilder.create().uv(0, 0).cuboid(-6.5F, -16.0F, 0.0F, 13.0F, 17.0F, 4.0F).uv(30, 38).cuboid(-7.5F, -18.6F, -1.4F, 15.0F, 4.0F, 6.0F), ModelTransform.of(0.0F, 0.6F, 3.0F, -0.08F, 0.0F, 0.0F));
            chair.addChild("left_wing", ModelPartBuilder.create().uv(34, 0).cuboid(-1.0F, -6.0F, -6.0F, 2.0F, 9.0F, 7.0F).uv(100, 14).cuboid(-1.4F, 1.6F, -7.4F, 3.0F, 3.0F, 9.0F), ModelTransform.of(6.4F, -9.0F, 1.6F, 0.0F, -0.16F, 0.0F));
            chair.addChild("right_wing", ModelPartBuilder.create().mirrored().uv(34, 0).cuboid(-1.0F, -6.0F, -6.0F, 2.0F, 9.0F, 7.0F).uv(100, 14).cuboid(-1.6F, 1.6F, -7.4F, 3.0F, 3.0F, 9.0F), ModelTransform.of(-6.4F, -9.0F, 1.6F, 0.0F, 0.16F, 0.0F));
            chair.addChild("left_stump", ModelPartBuilder.create().uv(12, 53).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F).uv(118, 60).cuboid(-0.8F, 4.6F, -0.8F, 1.6F, 1.0F, 1.6F), ModelTransform.of(4.6F, 0.6F, 2.4F, 0.1F, 0.0F, -0.1F));
            chair.addChild("right_stump", ModelPartBuilder.create().mirrored().uv(12, 53).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F).uv(118, 60).cuboid(-0.8F, 4.6F, -0.8F, 1.6F, 1.0F, 1.6F), ModelTransform.of(-4.6F, 0.6F, 2.4F, 0.1F, 0.0F, 0.1F));
            chair.addChild("spring0", ModelPartBuilder.create().uv(26, 61).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 1.0F, 2.0F).uv(34, 61).cuboid(-0.6F, 1.0F, -0.6F, 1.2F, 1.0F, 1.2F).uv(42, 61).cuboid(-1.0F, 2.0F, -1.0F, 2.0F, 1.0F, 2.0F).uv(50, 61).cuboid(-0.6F, 3.0F, -0.6F, 1.2F, 1.0F, 1.2F), ModelTransform.of(-3.2F, 0.6F, 1.4F, 0.3F, 0.0F, 0.35F));
            chair.addChild("spring1", ModelPartBuilder.create().uv(58, 61).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 1.0F, 2.0F).uv(66, 61).cuboid(-0.6F, 1.0F, -0.6F, 1.2F, 1.0F, 1.2F).uv(74, 61).cuboid(-1.0F, 2.0F, -1.0F, 2.0F, 1.0F, 2.0F).uv(82, 61).cuboid(-0.6F, 3.0F, -0.6F, 1.2F, 1.0F, 1.2F), ModelTransform.of(0.4F, 0.8F, 1.1F, 0.1F, 0.0F, -0.12F));
            chair.addChild("spring2", ModelPartBuilder.create().uv(98, 63).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 1.0F, 2.0F).uv(106, 63).cuboid(-0.6F, 1.0F, -0.6F, 1.2F, 1.0F, 1.2F).uv(114, 63).cuboid(-1.0F, 2.0F, -1.0F, 2.0F, 1.0F, 2.0F).uv(0, 64).cuboid(-0.6F, 3.0F, -0.6F, 1.2F, 1.0F, 1.2F), ModelTransform.of(2.6F, 0.4F, 0.8F, -0.1F, 0.0F, -0.5F));
            chair.addChild("stuffing", ModelPartBuilder.create().uv(90, 55).cuboid(-1.5F, -1.5F, -0.6F, 4.0F, 3.0F, 2.0F).uv(120, 55).cuboid(-0.6F, 0.6F, -0.4F, 2.0F, 3.0F, 2.0F), ModelTransform.of(3.4F, -11.0F, 4.0F, 0.2F, 0.0F, 0.3F));
            return TexturedModelData.of(data, 128, 128);
        }

        @Override
        public ModelPart getPart() {
            return this.root;
        }

        @Override
        public void setAngles(OversleeperEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
            int state = e == null ? OversleeperEntity.WALKS : e.state(), place = e == null ? OversleeperEntity.GROUND : e.place();
            float t = e == null ? 0.0F : e.stateAge + (age - MathHelper.floor(age));
            this.pose(state, place, t, limbAngle, limbDistance, age, e == null ? 0.0F : (e.getId() % 7) * 1.7F);
        }

        /** The posture for a state. */
        void pose(int state, int place, float t, float limbAngle, float limbDistance, float age, float own) {
            this.stand(state, place, t, limbAngle, limbDistance, age, own);
            if (place == OversleeperEntity.CHAIR || place == OversleeperEntity.GROUND) {
                // whatever the head does, a beard as long as that points to the floor
                float hung = MathHelper.wrapDegrees((this.root.pitch + this.body.pitch + this.neck.pitch + this.head.pitch + this.jaw.pitch) / DEG) * DEG;
                this.beard.pitch = MathHelper.clamp(-hung - 0.10F + this.beard.pitch * 0.4F, -1.3F, 0.5F);
            }
        }

        private void stand(int state, int place, float t, float limbAngle, float limbDistance, float age, float own) {
            this.root.traverse().forEach(ModelPart::resetTransform);
            float breath = MathHelper.sin(age * 0.055F + own), walk = MathHelper.clamp(limbDistance * 1.5F, 0.0F, 1.0F);
            boolean abed = place == OversleeperEntity.BED || place == OversleeperEntity.AFLOAT, down = state <= OversleeperEntity.STIRS || abed;
            this.chair.visible = !(down && place != OversleeperEntity.GROUND);
            // the breath of one who sleeps: in slowly, out through the mouth, and the cap goes up and down with it
            float in = 0.5F + 0.5F * breath;
            this.jaw.pitch += 0.10F + (1.0F - in) * 0.16F;
            this.beard.pitch += -0.02F + in * 0.05F;
            this.beardB.pitch += MathHelper.sin(age * 0.055F + own - 0.6F) * 0.04F;
            this.beardC.pitch += MathHelper.sin(age * 0.055F + own - 1.2F) * 0.06F;
            this.capB.pitch += MathHelper.sin(age * 0.055F + own - 0.5F) * 0.05F;
            this.capC.pitch += MathHelper.sin(age * 0.055F + own - 1.0F) * 0.07F;
            this.capD.pitch += MathHelper.sin(age * 0.055F + own - 1.5F) * 0.09F;
            for (int i = 0; i < 3; i++) {
                this.spring[i].yScale = 1.0F + MathHelper.sin(age * 0.35F + i * 2.0F) * (0.05F + walk * 0.12F);
            }
            for (int s = 0; s < 2; s++) {
                for (int i = 0; i < 3; i++) {
                    this.finger[s][i].pitch += 0.12F + MathHelper.sin(age * 0.05F + i + s * 2.0F) * 0.05F;
                }
            }
            if (down) {
                if (place == OversleeperEntity.CHAIR || place == OversleeperEntity.GROUND) {
                    this.sits(place, breath);
                } else {
                    this.lies(breath, place == OversleeperEntity.AFLOAT);
                }
                if (state == OversleeperEntity.STIRS) {
                    // he turns his head, smacks his lips, and does not wake yet
                    float k = MathHelper.sin(t * 0.22F);
                    this.head.yaw += k * 0.45F;
                    this.head.roll += k * 0.12F;
                    this.jaw.pitch += Math.max(0.0F, MathHelper.sin(t * 0.8F)) * 0.14F;
                    this.arm[0].pitch += k * 0.10F;
                } else if (state > OversleeperEntity.STIRS) {
                    // he has woken under his blanket, and works his way out of it
                    float k = soft(t / 6.0F);
                    this.jaw.pitch += k * 0.40F;
                    this.head.roll += MathHelper.sin(t * 0.8F) * 0.22F * k;
                    for (int s = 0; s < 2; s++) {
                        this.arm[s].pitch += (0.5F + MathHelper.sin(t * 0.9F + s * PI) * 0.6F) * k * (s == 0 ? -1.0F : 1.0F);
                        this.leg[s].pitch += MathHelper.sin(t * 0.9F + s * PI) * 0.35F * k;
                    }
                }
                return;
            }
            // on his feet: he walks with his eyes shut, both arms before him, and his head goes from one shoulder to the other
            float step = limbAngle * 0.62F;
            this.body.pitch += 0.06F + MathHelper.sin(step * 2.0F) * 0.03F * walk;
            this.body.roll = MathHelper.sin(step) * 0.09F * walk + MathHelper.sin(age * 0.04F) * 0.03F;
            this.root.pivotY += Math.abs(MathHelper.sin(step)) * -0.5F * walk;
            this.head.roll += MathHelper.sin(step - 0.6F) * 0.16F * walk + MathHelper.sin(age * 0.045F) * 0.10F;
            this.head.pitch += 0.10F + MathHelper.sin(age * 0.06F) * 0.05F;
            for (int s = 0; s < 2; s++) {
                float w = s == 0 ? 1.0F : -1.0F, a = MathHelper.cos(step + s * PI) * walk;
                this.leg[s].pitch = a * 0.62F;
                this.shin[s].pitch = Math.max(0.0F, -MathHelper.sin(step + s * PI)) * 0.75F * walk + 0.04F;
                this.foot[s].pitch = -this.leg[s].pitch * 0.45F;
                turn(this.arm[s], -1.28F + MathHelper.sin(age * 0.07F + s * 1.3F) * 0.08F + a * 0.10F, -0.10F * w, 0.0F);
                turn(this.fore[s], -0.12F, 0.0F, 0.0F);
                turn(this.hand[s], 0.62F + MathHelper.sin(age * 0.11F + s) * 0.16F, 0.0F, 0.0F);
            }
            this.hemFront.pitch += -0.06F - Math.abs(MathHelper.cos(step)) * 0.24F * walk;
            this.hemBack.pitch += 0.06F + Math.abs(MathHelper.cos(step)) * 0.24F * walk;
            switch (state) {
                case OversleeperEntity.RISES -> {
                    float k = 1.0F - soft((t - 6.0F) / 20.0F);
                    this.root.pivotY += k * 6.0F;
                    this.body.pitch += k * 0.70F;
                    this.head.pitch += k * 0.40F;
                    for (int s = 0; s < 2; s++) {
                        this.leg[s].pitch -= k * 1.10F;
                        this.shin[s].pitch += k * 1.50F;
                        this.arm[s].pitch += k * 0.95F;
                    }
                    this.jaw.pitch += rise(t, 6.0F, 26.0F, 8.0F) * 0.52F;
                }
                case OversleeperEntity.TOUCHES -> {
                    float k = rise(t, 8.0F, 20.0F, 7.0F);
                    this.body.pitch += k * 0.24F;
                    this.jaw.pitch += k * 0.40F;
                    for (int s = 0; s < 2; s++) {
                        float w = s == 0 ? 1.0F : -1.0F;
                        this.arm[s].pitch += k * 0.10F;
                        this.arm[s].yaw += k * 0.30F * w;
                        this.fore[s].yaw += k * 0.40F * w;
                        this.hand[s].pitch -= k * 0.45F;
                    }
                }
                case OversleeperEntity.NODS -> {
                    // a yawn, and down he goes where he stands
                    float yawn = rise(t, 6.0F, 22.0F, 8.0F), k = soft((t - 14.0F) / 18.0F);
                    this.jaw.pitch += yawn * 0.70F;
                    this.head.pitch += -yawn * 0.36F + k * 0.45F;
                    this.root.pivotY += k * 7.0F;
                    this.body.pitch += k * 0.30F;
                    for (int s = 0; s < 2; s++) {
                        this.leg[s].pitch = MathHelper.lerp(k, this.leg[s].pitch, -1.45F);
                        this.shin[s].pitch = MathHelper.lerp(k, this.shin[s].pitch, 0.25F);
                        to(this.arm[s], k, -0.30F, 0.0F, 0.0F);
                        to(this.hand[s], k, 0.2F, 0.0F, 0.0F);
                    }
                }
                default -> {
                }
            }
        }

        /** In his armchair, or on the ground where sleep has overtaken him. */
        private void sits(int place, float breath) {
            boolean chair = place == OversleeperEntity.CHAIR;
            this.root.pivotY += chair ? 5.4F : 10.0F;
            this.body.pitch = -0.10F + breath * 0.015F;
            this.neck.pitch += 0.20F;
            this.head.pitch += 0.36F + breath * 0.03F;
            this.head.roll = 0.20F;
            this.beard.pitch -= 0.46F;
            this.hemFront.pitch = -1.30F;
            for (int s = 0; s < 2; s++) {
                float w = s == 0 ? 1.0F : -1.0F;
                turn(this.leg[s], -1.42F, -0.12F * w, 0.0F);
                turn(this.shin[s], chair ? 1.36F : 0.15F, 0.0F, 0.0F);
                turn(this.arm[s], -0.52F, 0.0F, -0.30F * w);
                turn(this.fore[s], -0.62F, 0.0F, 0.34F * w);
                turn(this.hand[s], 0.55F, 0.0F, 0.0F);
            }
        }

        /** In a bed. Afloat it hangs over him, and he out of it with his head down: whoever draws him turns him over. */
        private void lies(float breath, boolean afloat) {
            this.root.pivotY = 24.0F;
            this.body.pitch = breath * 0.012F;
            this.neck.pitch = 0.0F;
            this.head.pitch = 0.05F + breath * 0.02F;
            this.head.yaw = 0.26F;
            this.beard.pitch -= 0.10F;
            for (int s = 0; s < 2; s++) {
                float w = s == 0 ? 1.0F : -1.0F;
                turn(this.leg[s], 0.0F, 0.0F, -0.04F * w);
                if (afloat && s == 1) {
                    // one arm has slipped out of the blanket and hangs
                    turn(this.arm[s], 1.45F + breath * 0.03F, 0.0F, 0.30F);
                    turn(this.fore[s], 0.15F + breath * 0.04F, 0.0F, 0.0F);
                } else {
                    turn(this.arm[s], -0.46F - breath * 0.02F, 0.0F, 0.34F * -w);
                    turn(this.fore[s], -0.40F, 0.0F, 0.55F * w);
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ the Neighbour's arm

    /** All there is to be seen of the Neighbour: an arm in a striped sleeve, as long as a wall is thick, and a hand. It is built pointing north, out of the wall. */
    public static final class Arm {
        public static final EntityModelLayer LAYER = layer("hotel_neighbour");
        public final ModelPart upper, fore, hand, thumb, thumbB;
        private final ModelPart[] finger = new ModelPart[4], tip = new ModelPart[4];

        public Arm(ModelPart part) {
            this.upper = part.getChild("upper");
            this.fore = this.upper.getChild("fore");
            this.hand = this.fore.getChild("hand");
            this.thumb = this.hand.getChild("thumb");
            this.thumbB = this.thumb.getChild("thumb_b");
            for (int i = 0; i < 4; i++) {
                this.finger[i] = this.hand.getChild("finger" + i);
                this.tip[i] = this.finger[i].getChild("tip" + i);
            }
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData top = data.getRoot();
            ModelPartData upper = top.addChild("upper", ModelPartBuilder.create().uv(0, 0).cuboid(-3.0F, -3.0F, -11.0F, 6.0F, 6.0F, 14.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            ModelPartData fore = upper.addChild("fore", ModelPartBuilder.create().uv(0, 20).cuboid(-2.5F, -2.5F, -12.0F, 5.0F, 5.0F, 13.0F).uv(40, 9).cuboid(-3.0F, -3.0F, -12.4F, 6.0F, 6.0F, 3.0F, new Dilation(0.2F)), ModelTransform.pivot(0.0F, 0.0F, -10.2F));
            ModelPartData hand = fore.addChild("hand", ModelPartBuilder.create().uv(40, 0).cuboid(-2.5F, -1.5F, -5.0F, 5.0F, 3.0F, 6.0F), ModelTransform.pivot(0.0F, 0.0F, -12.0F));
            ModelPartData finger0 = hand.addChild("finger0", ModelPartBuilder.create().uv(40, 18).cuboid(-0.6F, -0.8F, -3.0F, 1.2F, 1.6F, 4.0F), ModelTransform.of(-1.9F, -0.2F, -4.6F, 0.1F, 0.12F, 0.0F));
            finger0.addChild("tip0", ModelPartBuilder.create().uv(52, 18).cuboid(-0.55F, -0.75F, -3.0F, 1.1F, 1.5F, 3.2F), ModelTransform.of(0.0F, 0.0F, -2.8F, 0.25F, 0.0F, 0.0F));
            ModelPartData finger1 = hand.addChild("finger1", ModelPartBuilder.create().uv(36, 24).cuboid(-0.6F, -0.8F, -3.6F, 1.2F, 1.6F, 4.0F), ModelTransform.of(-0.63F, -0.2F, -4.6F, 0.1F, 0.04F, 0.0F));
            finger1.addChild("tip1", ModelPartBuilder.create().uv(48, 24).cuboid(-0.55F, -0.75F, -3.0F, 1.1F, 1.5F, 3.2F), ModelTransform.of(0.0F, 0.0F, -3.4F, 0.25F, 0.0F, 0.0F));
            ModelPartData finger2 = hand.addChild("finger2", ModelPartBuilder.create().uv(36, 30).cuboid(-0.6F, -0.8F, -3.6F, 1.2F, 1.6F, 4.0F), ModelTransform.of(0.64F, -0.2F, -4.6F, 0.1F, -0.04F, 0.0F));
            finger2.addChild("tip2", ModelPartBuilder.create().uv(48, 30).cuboid(-0.55F, -0.75F, -3.0F, 1.1F, 1.5F, 3.2F), ModelTransform.of(0.0F, 0.0F, -3.4F, 0.25F, 0.0F, 0.0F));
            ModelPartData finger3 = hand.addChild("finger3", ModelPartBuilder.create().uv(36, 36).cuboid(-0.6F, -0.8F, -3.0F, 1.2F, 1.6F, 4.0F), ModelTransform.of(1.91F, -0.2F, -4.6F, 0.1F, -0.12F, 0.0F));
            finger3.addChild("tip3", ModelPartBuilder.create().uv(48, 36).cuboid(-0.55F, -0.75F, -3.0F, 1.1F, 1.5F, 3.2F), ModelTransform.of(0.0F, 0.0F, -2.8F, 0.25F, 0.0F, 0.0F));
            ModelPartData thumb = hand.addChild("thumb", ModelPartBuilder.create().uv(0, 38).cuboid(-0.6F, -0.8F, -3.4F, 1.4F, 1.7F, 4.0F), ModelTransform.of(2.2F, 0.2F, -1.6F, 0.1F, -0.75F, 0.0F));
            thumb.addChild("thumb_b", ModelPartBuilder.create().uv(12, 38).cuboid(-0.55F, -0.7F, -2.6F, 1.2F, 1.5F, 3.0F), ModelTransform.of(0.1F, 0.0F, -3.2F, 0.0F, 0.35F, 0.0F));
            return TexturedModelData.of(data, 64, 64);
        }

        /** open: 0 a fist, 1 a palm held out flat; feel: how the fingers feel about. */
        void pose(float open, float feel, float age) {
            this.upper.traverse().forEach(ModelPart::resetTransform);
            for (int i = 0; i < 4; i++) {
                float f = MathHelper.sin(age * 0.4F + i * 0.9F) * feel;
                this.finger[i].pitch += (1.0F - open) * 1.45F + f * 0.30F;
                this.tip[i].pitch += (1.0F - open) * 1.55F + f * 0.35F;
            }
            this.thumb.yaw += (1.0F - open) * 0.55F;
            this.thumbB.yaw += (1.0F - open) * 0.70F;
        }
    }

    // ------------------------------------------------------------------------------------------------ the giant

    /** The head of somebody who sleeps in a bed as high as a house. A texel of it is no larger than one of the blocks about it: the crown is four blocks from the chin, and the beard goes on from there. */
    public static final class GiantHead {
        public static final EntityModelLayer LAYER = layer("hotel_giant");
        final ModelPart head;
        private final ModelPart nose, jaw, beard, beardB, beardC, cap, capB, capC, capD, pompon;
        private final ModelPart[] lid = new ModelPart[2], eye = new ModelPart[2], brow = new ModelPart[2], cheek = new ModelPart[2], moustache = new ModelPart[2], moustacheB = new ModelPart[2], moustacheC = new ModelPart[2];

        public GiantHead(ModelPart part) {
            this.head = part.getChild("head");
            this.nose = this.head.getChild("nose");
            this.jaw = this.head.getChild("jaw");
            this.beard = this.jaw.getChild("beard");
            this.beardB = this.beard.getChild("beard_b");
            this.beardC = this.beardB.getChild("beard_c");
            this.cap = this.head.getChild("cap");
            this.capB = this.cap.getChild("cap_b");
            this.capC = this.capB.getChild("cap_c");
            this.capD = this.capC.getChild("cap_d");
            this.pompon = this.capD.getChild("pompon");
            for (int s = 0; s < 2; s++) {
                this.lid[s] = this.head.getChild(SIDES[s] + "_lid");
                this.eye[s] = this.head.getChild(SIDES[s] + "_eye");
                this.brow[s] = this.head.getChild(SIDES[s] + "_brow");
                this.cheek[s] = this.head.getChild(SIDES[s] + "_cheek");
                this.moustache[s] = this.head.getChild(SIDES[s] + "_moustache");
                this.moustacheB[s] = this.moustache[s].getChild(SIDES[s] + "_moustache_b");
                this.moustacheC[s] = this.moustacheB[s].getChild(SIDES[s] + "_moustache_c");
            }
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData top = data.getRoot();
            ModelPartData head = top.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-30.0F, -64.0F, -30.0F, 60.0F, 46.0F, 60.0F).uv(240, 0).cuboid(-32.0F, -60.0F, -27.0F, 64.0F, 39.0F, 54.0F).uv(272, 257).cuboid(-27.0F, -22.0F, -28.0F, 54.0F, 14.0F, 50.0F), ModelTransform.NONE);
            head.addChild("left_brow", ModelPartBuilder.create().uv(132, 400).cuboid(-12.0F, -4.0F, -6.0F, 25.0F, 8.0F, 8.0F).uv(208, 348).cuboid(5.0F, -7.0F, -7.0F, 11.0F, 6.0F, 7.0F), ModelTransform.of(15.0F, -45.0F, -30.0F, 0.0F, 0.0F, 0.10F));
            head.addChild("right_brow", ModelPartBuilder.create().mirrored().uv(132, 400).cuboid(-13.0F, -4.0F, -6.0F, 25.0F, 8.0F, 8.0F).uv(208, 348).cuboid(-16.0F, -7.0F, -7.0F, 11.0F, 6.0F, 7.0F), ModelTransform.of(-15.0F, -45.0F, -30.0F, 0.0F, 0.0F, -0.10F));
            head.addChild("left_eye", ModelPartBuilder.create().uv(144, 160).cuboid(-9.0F, -6.0F, -2.0F, 18.0F, 12.0F, 4.0F), ModelTransform.pivot(15.0F, -36.0F, -29.0F));
            head.addChild("right_eye", ModelPartBuilder.create().mirrored().uv(144, 160).cuboid(-9.0F, -6.0F, -2.0F, 18.0F, 12.0F, 4.0F), ModelTransform.pivot(-15.0F, -36.0F, -29.0F));
            head.addChild("left_lid", ModelPartBuilder.create().uv(76, 400).cuboid(-11.0F, 0.0F, -5.0F, 22.0F, 12.0F, 6.0F), ModelTransform.pivot(15.0F, -42.0F, -28.0F));
            head.addChild("right_lid", ModelPartBuilder.create().mirrored().uv(76, 400).cuboid(-11.0F, 0.0F, -5.0F, 22.0F, 12.0F, 6.0F), ModelTransform.pivot(-15.0F, -42.0F, -28.0F));
            head.addChild("left_bag", ModelPartBuilder.create().uv(280, 415).cuboid(-10.0F, 0.0F, -4.0F, 20.0F, 6.0F, 5.0F), ModelTransform.pivot(15.0F, -30.5F, -28.6F));
            head.addChild("right_bag", ModelPartBuilder.create().mirrored().uv(280, 415).cuboid(-10.0F, 0.0F, -4.0F, 20.0F, 6.0F, 5.0F), ModelTransform.pivot(-15.0F, -30.5F, -28.6F));
            ModelPartData nose = head.addChild("nose", ModelPartBuilder.create().uv(190, 148).cuboid(-6.0F, -8.0F, -8.0F, 12.0F, 20.0F, 10.0F).uv(0, 400).cuboid(-10.0F, 7.0F, -16.0F, 20.0F, 15.0F, 18.0F), ModelTransform.pivot(0.0F, -36.0F, -30.0F));
            nose.addChild("left_wing", ModelPartBuilder.create().uv(476, 73).cuboid(-1.0F, -5.0F, -8.0F, 6.0F, 10.0F, 10.0F), ModelTransform.pivot(9.0F, 16.0F, 0.0F));
            nose.addChild("right_wing", ModelPartBuilder.create().mirrored().uv(476, 73).cuboid(-5.0F, -5.0F, -8.0F, 6.0F, 10.0F, 10.0F), ModelTransform.pivot(-9.0F, 16.0F, 0.0F));
            head.addChild("left_cheek", ModelPartBuilder.create().uv(424, 155).cuboid(-8.0F, -7.0F, -6.0F, 18.0F, 14.0F, 9.0F, BROAD), ModelTransform.pivot(20.0F, -20.0F, -27.0F));
            head.addChild("right_cheek", ModelPartBuilder.create().mirrored().uv(424, 155).cuboid(-10.0F, -7.0F, -6.0F, 18.0F, 14.0F, 9.0F, BROAD), ModelTransform.pivot(-20.0F, -20.0F, -27.0F));
            head.addChild("left_ear", ModelPartBuilder.create().uv(356, 379).cuboid(-1.0F, -11.0F, -6.0F, 7.0F, 21.0F, 13.0F).uv(478, 155).cuboid(0.0F, 8.0F, -5.0F, 5.0F, 8.0F, 8.0F), ModelTransform.of(31.0F, -32.0F, 2.0F, 0.0F, 0.25F, 0.0F));
            head.addChild("right_ear", ModelPartBuilder.create().mirrored().uv(356, 379).cuboid(-6.0F, -11.0F, -6.0F, 7.0F, 21.0F, 13.0F).uv(478, 155).cuboid(-5.0F, 8.0F, -5.0F, 5.0F, 8.0F, 8.0F), ModelTransform.of(-31.0F, -32.0F, 2.0F, 0.0F, -0.25F, 0.0F));
            ModelPartData leftMoustache = head.addChild("left_moustache", ModelPartBuilder.create().uv(400, 235).cuboid(-3.0F, -5.0F, -6.0F, 21.0F, 11.0F, 10.0F), ModelTransform.of(2.0F, -13.0F, -31.0F, 0.0F, -0.10F, 0.16F));
            ModelPartData leftMoustacheB = leftMoustache.addChild("left_moustache_b", ModelPartBuilder.create().uv(462, 235).cuboid(-2.0F, -4.0F, -5.0F, 17.0F, 9.0F, 8.0F), ModelTransform.of(17.0F, 1.0F, 0.0F, 0.0F, -0.22F, 0.42F));
            leftMoustacheB.addChild("left_moustache_c", ModelPartBuilder.create().uv(208, 361).cuboid(-1.0F, -3.0F, -4.0F, 13.0F, 6.0F, 6.0F), ModelTransform.of(14.0F, 1.0F, 0.0F, 0.0F, -0.20F, -0.55F));
            ModelPartData rightMoustache = head.addChild("right_moustache", ModelPartBuilder.create().mirrored().uv(400, 235).cuboid(-18.0F, -5.0F, -6.0F, 21.0F, 11.0F, 10.0F), ModelTransform.of(-2.0F, -13.0F, -31.0F, 0.0F, 0.10F, -0.16F));
            ModelPartData rightMoustacheB = rightMoustache.addChild("right_moustache_b", ModelPartBuilder.create().mirrored().uv(462, 235).cuboid(-15.0F, -4.0F, -5.0F, 17.0F, 9.0F, 8.0F), ModelTransform.of(-17.0F, 1.0F, 0.0F, 0.0F, 0.22F, -0.42F));
            rightMoustacheB.addChild("right_moustache_c", ModelPartBuilder.create().mirrored().uv(208, 361).cuboid(-12.0F, -3.0F, -4.0F, 13.0F, 6.0F, 6.0F), ModelTransform.of(-14.0F, 1.0F, 0.0F, 0.0F, 0.20F, 0.55F));
            head.addChild("upper_teeth", ModelPartBuilder.create().uv(396, 379).cuboid(-19.0F, -1.0F, 0.0F, 8.0F, 6.0F, 6.0F).uv(480, 252).cuboid(-10.0F, -1.0F, -1.0F, 9.0F, 9.0F, 6.0F).uv(480, 282).cuboid(1.0F, -1.0F, -1.0F, 9.0F, 8.0F, 6.0F).uv(396, 391).cuboid(11.0F, -1.0F, 0.0F, 8.0F, 6.0F, 6.0F), ModelTransform.pivot(0.0F, -8.0F, -26.0F));
            ModelPartData jaw = head.addChild("jaw", ModelPartBuilder.create().uv(248, 321).cuboid(-24.0F, 0.0F, -26.0F, 48.0F, 14.0F, 44.0F).uv(356, 413).cuboid(-15.0F, -2.0F, -29.0F, 30.0F, 6.0F, 6.0F), ModelTransform.of(0.0F, -9.0F, -2.0F, 0.06F, 0.0F, 0.0F));
            jaw.addChild("lower_teeth", ModelPartBuilder.create().uv(480, 296).cuboid(-19.0F, -7.0F, 0.0F, 8.0F, 8.0F, 6.0F).uv(252, 415).cuboid(-5.0F, -5.0F, -1.0F, 8.0F, 6.0F, 6.0F).uv(480, 267).cuboid(11.0F, -8.0F, 0.0F, 8.0F, 9.0F, 6.0F), ModelTransform.pivot(0.0F, 0.0F, -22.0F));
            ModelPartData beard = jaw.addChild("beard", ModelPartBuilder.create().uv(0, 106).cuboid(-28.0F, -3.0F, -8.0F, 56.0F, 50.0F, 16.0F).uv(190, 106).cuboid(-26.0F, 0.0F, -11.0F, 17.0F, 36.0F, 6.0F).uv(144, 106).cuboid(-8.0F, 3.0F, -13.0F, 15.0F, 46.0F, 8.0F).uv(208, 379).cuboid(9.0F, 1.0F, -11.0F, 16.0F, 31.0F, 6.0F), ModelTransform.of(0.0F, 9.0F, -22.0F, 0.10F, 0.0F, 0.0F));
            ModelPartData beardB = beard.addChild("beard_b", ModelPartBuilder.create().uv(400, 179).cuboid(-21.0F, -2.0F, -6.0F, 42.0F, 44.0F, 12.0F).uv(476, 0).cuboid(-15.0F, 0.0F, -9.0F, 13.0F, 36.0F, 5.0F).uv(476, 41).cuboid(3.0F, 0.0F, -8.0F, 12.0F, 28.0F, 4.0F), ModelTransform.of(0.0F, 46.0F, 0.0F, 0.10F, 0.0F, 0.0F));
            beardB.addChild("beard_c", ModelPartBuilder.create().uv(432, 373).cuboid(-12.0F, -2.0F, -4.0F, 24.0F, 38.0F, 8.0F), ModelTransform.of(0.0F, 40.0F, 0.0F, 0.08F, 0.0F, 0.10F));
            ModelPartData cap = head.addChild("cap", ModelPartBuilder.create().uv(0, 179).cuboid(-34.0F, -14.0F, -34.0F, 68.0F, 17.0F, 68.0F).uv(0, 264).cuboid(-31.0F, -34.0F, -31.0F, 62.0F, 22.0F, 62.0F), ModelTransform.of(0.0F, -60.0F, 1.0F, -0.08F, 0.0F, 0.05F));
            ModelPartData capB = cap.addChild("cap_b", ModelPartBuilder.create().uv(240, 93).cuboid(-23.0F, -34.0F, -23.0F, 46.0F, 40.0F, 46.0F), ModelTransform.of(0.0F, -31.0F, 4.0F, 0.20F, 0.0F, 0.62F));
            ModelPartData capC = capB.addChild("cap_c", ModelPartBuilder.create().uv(272, 179).cuboid(-16.0F, -40.0F, -16.0F, 32.0F, 46.0F, 32.0F), ModelTransform.of(0.0F, -31.0F, 0.0F, 0.22F, 0.0F, 0.66F));
            ModelPartData capD = capC.addChild("cap_d", ModelPartBuilder.create().uv(424, 93).cuboid(-9.0F, -38.0F, -9.0F, 18.0F, 44.0F, 18.0F), ModelTransform.of(0.0F, -36.0F, 0.0F, 0.16F, 0.0F, 0.52F));
            capD.addChild("pompon", ModelPartBuilder.create().uv(0, 348).cuboid(-13.0F, -25.0F, -13.0F, 26.0F, 26.0F, 26.0F).uv(432, 321).cuboid(-9.0F, -29.0F, -9.0F, 18.0F, 34.0F, 18.0F, BROAD).uv(252, 379).cuboid(-17.0F, -21.0F, -9.0F, 34.0F, 18.0F, 18.0F).uv(104, 348).cuboid(-9.0F, -21.0F, -17.0F, 18.0F, 18.0F, 34.0F), ModelTransform.pivot(0.0F, -38.0F, 0.0F));
            return TexturedModelData.of(data, 512, 512);
        }

        /** t: how long he has been breathing. stirs, awake: how far he has got with either. */
        void pose(float t, float stirs, float awake) {
            this.head.traverse().forEach(ModelPart::resetTransform);
            float in = 0.5F + 0.5F * MathHelper.sin(t * 0.033F), out = 1.0F - in, shiver = MathHelper.sin(t * 0.6F);
            // in through the nose, out through the moustache
            this.jaw.pitch += 0.04F + out * 0.12F + awake * (0.34F + 0.05F * shiver) + stirs * 0.06F * MathHelper.sin(t * 0.22F);
            this.nose.xScale = 1.0F + in * 0.04F;
            this.beard.pitch += -0.06F - out * 0.05F - awake * 0.22F;
            this.beardB.pitch += MathHelper.sin(t * 0.033F - 0.6F) * 0.03F;
            this.beardC.pitch += MathHelper.sin(t * 0.033F - 1.2F) * 0.05F;
            this.beardC.roll += MathHelper.sin(t * 0.021F) * 0.04F;
            this.capB.roll += MathHelper.sin(t * 0.033F - 0.5F) * 0.03F;
            this.capC.roll += MathHelper.sin(t * 0.033F - 1.0F) * 0.04F;
            this.capD.roll += MathHelper.sin(t * 0.033F - 1.5F) * 0.06F;
            this.pompon.roll += MathHelper.sin(t * 0.033F - 2.0F) * 0.08F;
            for (int s = 0; s < 2; s++) {
                float w = s == 0 ? 1.0F : -1.0F, blown = out * out;
                this.lid[s].pitch -= awake * 1.25F + stirs * 0.10F * Math.max(0.0F, MathHelper.sin(t * 0.7F + s));
                this.lid[s].pivotZ -= awake * 2.0F;
                // whom he looks for is down beside the bed
                this.eye[s].pivotX -= awake * (2.0F + 1.2F * MathHelper.sin(t * 0.23F));
                this.brow[s].pivotY += -awake * 4.0F + stirs * 2.0F;
                this.brow[s].roll += w * (stirs * 0.12F - awake * 0.16F);
                this.cheek[s].zScale = 1.0F + out * 0.10F;
                this.moustache[s].yaw -= w * blown * 0.05F;
                this.moustacheB[s].yaw -= w * blown * (0.12F + 0.05F * MathHelper.sin(t * 0.9F + s));
                this.moustacheC[s].yaw -= w * blown * (0.20F + 0.12F * MathHelper.sin(t * 0.9F + s + 0.8F));
            }
        }
    }

    /** His arm, from the elbow of the sleeve to the nails. Built like the Neighbour's, pointing north. */
    public static final class GiantArm {
        public static final EntityModelLayer LAYER = layer("hotel_giant_arm");
        final ModelPart upper, fore, hand;
        private final ModelPart thumb, thumbB;
        private final ModelPart[] finger = new ModelPart[4], middle = new ModelPart[4], tip = new ModelPart[4];

        public GiantArm(ModelPart part) {
            this.upper = part.getChild("upper");
            this.fore = this.upper.getChild("fore");
            this.hand = this.fore.getChild("hand");
            this.thumb = this.hand.getChild("thumb");
            this.thumbB = this.thumb.getChild("thumb_b");
            for (int i = 0; i < 4; i++) {
                this.finger[i] = this.hand.getChild("finger" + i);
                this.middle[i] = this.finger[i].getChild("middle" + i);
                this.tip[i] = this.middle[i].getChild("tip" + i);
            }
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData top = data.getRoot();
            ModelPartData upper = top.addChild("upper", ModelPartBuilder.create().uv(0, 0).cuboid(-20.0F, -20.0F, -70.0F, 40.0F, 40.0F, 90.0F), ModelTransform.NONE);
            ModelPartData fore = upper.addChild("fore", ModelPartBuilder.create().uv(260, 0).cuboid(-18.0F, -18.0F, -60.0F, 36.0F, 36.0F, 66.0F).uv(260, 102).cuboid(-21.0F, -21.0F, -72.0F, 42.0F, 42.0F, 15.0F).uv(374, 102).cuboid(-13.0F, -11.0F, -84.0F, 26.0F, 22.0F, 26.0F), ModelTransform.pivot(0.0F, 0.0F, -65.0F));
            ModelPartData hand = fore.addChild("hand", ModelPartBuilder.create().uv(0, 130).cuboid(-19.0F, -9.0F, -36.0F, 38.0F, 18.0F, 38.0F).uv(348, 186).cuboid(-18.4F, -10.6F, -38.0F, 37.0F, 5.0F, 8.0F).uv(220, 159).cuboid(12.0F, -5.0F, -22.0F, 13.0F, 14.0F, 20.0F, BROAD), ModelTransform.pivot(0.0F, 0.0F, -82.0F));
            ModelPartData finger0 = hand.addChild("finger0", ModelPartBuilder.create().uv(286, 159).cuboid(-4.5F, -5.5F, -20.0F, 9.0F, 11.0F, 22.0F), ModelTransform.of(-14.4F, -1.0F, -34.0F, 0.10F, 0.14F, 0.0F));
            ModelPartData middle0 = finger0.addChild("middle0", ModelPartBuilder.create().uv(464, 0).cuboid(-4.0F, -5.0F, -13.0F, 8.0F, 10.0F, 15.0F), ModelTransform.of(0.0F, 0.0F, -19.0F, 0.16F, 0.0F, 0.0F));
            middle0.addChild("tip0", ModelPartBuilder.create().uv(464, 71).cuboid(-3.6F, -4.5F, -11.0F, 7.0F, 9.0F, 13.0F).uv(478, 127).cuboid(-2.6F, -5.4F, -12.0F, 5.0F, 2.0F, 8.0F), ModelTransform.of(0.0F, 0.0F, -12.4F, 0.16F, 0.0F, 0.0F));
            ModelPartData finger1 = hand.addChild("finger1", ModelPartBuilder.create().uv(152, 130).cuboid(-4.5F, -5.5F, -23.0F, 9.0F, 11.0F, 25.0F), ModelTransform.of(-4.9F, -1.4F, -35.0F, 0.10F, 0.04F, 0.0F));
            ModelPartData middle1 = finger1.addChild("middle1", ModelPartBuilder.create().uv(0, 186).cuboid(-4.0F, -5.0F, -16.0F, 8.0F, 10.0F, 18.0F), ModelTransform.of(0.0F, 0.0F, -22.0F, 0.16F, 0.0F, 0.0F));
            middle1.addChild("tip1", ModelPartBuilder.create().uv(464, 25).cuboid(-3.6F, -4.5F, -12.0F, 7.0F, 9.0F, 14.0F).uv(478, 105).cuboid(-2.6F, -5.4F, -13.0F, 5.0F, 2.0F, 9.0F), ModelTransform.of(0.0F, 0.0F, -15.4F, 0.16F, 0.0F, 0.0F));
            ModelPartData finger2 = hand.addChild("finger2", ModelPartBuilder.create().uv(374, 150).cuboid(-4.5F, -5.5F, -23.0F, 9.0F, 11.0F, 25.0F), ModelTransform.of(4.7F, -1.4F, -35.0F, 0.10F, -0.04F, 0.0F));
            ModelPartData middle2 = finger2.addChild("middle2", ModelPartBuilder.create().uv(52, 186).cuboid(-4.0F, -5.0F, -15.0F, 8.0F, 10.0F, 17.0F), ModelTransform.of(0.0F, 0.0F, -22.0F, 0.16F, 0.0F, 0.0F));
            middle2.addChild("tip2", ModelPartBuilder.create().uv(464, 48).cuboid(-3.6F, -4.5F, -12.0F, 7.0F, 9.0F, 14.0F).uv(478, 116).cuboid(-2.6F, -5.4F, -13.0F, 5.0F, 2.0F, 9.0F), ModelTransform.of(0.0F, 0.0F, -14.4F, 0.16F, 0.0F, 0.0F));
            ModelPartData finger3 = hand.addChild("finger3", ModelPartBuilder.create().uv(152, 166).cuboid(-4.0F, -5.0F, -18.0F, 8.0F, 10.0F, 20.0F), ModelTransform.of(14.0F, -1.0F, -34.0F, 0.10F, -0.16F, 0.0F));
            ModelPartData middle3 = finger3.addChild("middle3", ModelPartBuilder.create().uv(220, 130).cuboid(-3.5F, -4.5F, -11.0F, 7.0F, 9.0F, 13.0F), ModelTransform.of(0.0F, 0.0F, -17.0F, 0.16F, 0.0F, 0.0F));
            middle3.addChild("tip3", ModelPartBuilder.create().uv(102, 186).cuboid(-3.1F, -4.0F, -10.0F, 6.0F, 8.0F, 12.0F).uv(478, 137).cuboid(-2.1F, -4.9F, -11.0F, 4.0F, 2.0F, 7.0F), ModelTransform.of(0.0F, 0.0F, -10.4F, 0.16F, 0.0F, 0.0F));
            ModelPartData thumb = hand.addChild("thumb", ModelPartBuilder.create().uv(442, 150).cuboid(-5.0F, -6.0F, -20.0F, 11.0F, 12.0F, 23.0F), ModelTransform.of(20.0F, 2.0F, -14.0F, 0.10F, -0.75F, 0.0F));
            thumb.addChild("thumb_b", ModelPartBuilder.create().uv(442, 185).cuboid(-4.6F, -5.5F, -16.0F, 10.0F, 11.0F, 18.0F).uv(478, 93).cuboid(-3.0F, -6.4F, -17.0F, 7.0F, 2.0F, 10.0F), ModelTransform.of(0.0F, 0.0F, -19.0F, 0.0F, 0.35F, 0.0F));
            return TexturedModelData.of(data, 512, 256);
        }

        /** open: 0 a fist, 1 a palm held out flat; feel: how the fingers feel about. */
        void pose(float open, float feel, float age) {
            this.upper.traverse().forEach(ModelPart::resetTransform);
            for (int i = 0; i < 4; i++) {
                float f = MathHelper.sin(age * 0.4F + i * 0.9F) * feel, shut = 1.0F - open;
                this.finger[i].pitch += shut * 1.20F + f * 0.26F;
                this.middle[i].pitch += shut * 1.15F + f * 0.26F;
                this.tip[i].pitch += shut * 0.75F + f * 0.20F;
            }
            this.thumb.yaw += (1.0F - open) * 0.55F;
            this.thumbB.yaw += (1.0F - open) * 0.60F;
        }
    }
}
