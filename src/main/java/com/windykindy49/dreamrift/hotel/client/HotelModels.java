package com.windykindy49.dreamrift.hotel.client;

import java.util.Set;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.entity.BellhopEntity;
import com.windykindy49.dreamrift.hotel.entity.CartEntity;
import com.windykindy49.dreamrift.hotel.entity.DancerEntity;
import com.windykindy49.dreamrift.hotel.entity.HotelCatEntity;
import com.windykindy49.dreamrift.hotel.entity.LiftmanEntity;
import com.windykindy49.dreamrift.hotel.entity.PapererEntity;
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
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

/** How the staff of the hotel is built, and how each of them holds himself. */
public final class HotelModels {
    /** For one of two boxes whose faces would lie in one plane: it stands a hair out of the other. */
    private static final Dilation HAIR = new Dilation(0.04F);
    /** The sides of a sheet, each told by itself. A sheet has no thickness, and two pictures in one place would fight for it: they lie a hair apart. */
    private static final Set<Direction> FRONT = Set.of(Direction.NORTH), HIND = Set.of(Direction.SOUTH), ONE = Set.of(Direction.WEST), OTHER = Set.of(Direction.EAST);

    private static final int LEFT = 0, RIGHT = 1;
    private static final String[] SIDES = {"left", "right"};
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
        private final ModelPart root, torso, head, eyes, knob, watch, watchLid, keys, cord;
        private final ModelPart[] leg = new ModelPart[2], shin = new ModelPart[2], foot = new ModelPart[2], arm = new ModelPart[2], fore = new ModelPart[2], hand = new ModelPart[2], thumb = new ModelPart[2],
            tail = new ModelPart[2], tailB = new ModelPart[2], skirt = new ModelPart[2], key = new ModelPart[3];
        private final ModelPart[][] finger = new ModelPart[2][3], tip = new ModelPart[2][3];

        public Porter(ModelPart root) {
            this.root = root;
            this.torso = root.getChild("torso");
            this.head = this.torso.getChild("head");
            this.eyes = this.head.getChild("eyes");
            this.knob = this.head.getChild("knob");
            this.keys = this.torso.getChild("keys");
            this.cord = this.torso.getChild("cord");
            for (int i = 0; i < 3; i++) {
                this.key[i] = this.keys.getChild("key" + i);
            }
            for (int s = 0; s < 2; s++) {
                this.leg[s] = root.getChild(SIDES[s] + "_leg");
                this.shin[s] = this.leg[s].getChild(SIDES[s] + "_shin");
                this.foot[s] = this.shin[s].getChild(SIDES[s] + "_foot");
                this.arm[s] = this.torso.getChild(SIDES[s] + "_arm");
                this.fore[s] = this.arm[s].getChild(SIDES[s] + "_fore");
                this.hand[s] = this.fore[s].getChild(SIDES[s] + "_hand");
                this.thumb[s] = this.hand[s].getChild(SIDES[s] + "_thumb");
                this.tail[s] = this.torso.getChild(SIDES[s] + "_tail");
                this.tailB[s] = this.tail[s].getChild(SIDES[s] + "_tail_b");
                this.skirt[s] = this.torso.getChild(SIDES[s] + "_skirt");
                for (int i = 0; i < 3; i++) {
                    this.finger[s][i] = this.hand[s].getChild(SIDES[s] + "_finger" + i);
                    this.tip[s][i] = this.finger[s][i].getChild(SIDES[s] + "_tip" + i);
                }
            }
            this.watch = this.hand[LEFT].getChild("watch");
            this.watchLid = this.watch.getChild("watch_lid");
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData top = data.getRoot();
            ModelPartData leftLeg = top.addChild("left_leg", ModelPartBuilder.create().uv(60, 0).cuboid(-2.0F, -0.6F, -2.0F, 4.0F, 8.0F, 4.0F, new Dilation(-0.08F)), ModelTransform.pivot(2.0F, 8.2F, 0.0F));
            ModelPartData leftShin = leftLeg.addChild("left_shin", ModelPartBuilder.create().uv(22, 13).cuboid(-1.5F, -0.2F, -1.5F, 3.0F, 7.0F, 3.0F).uv(20, 45).cuboid(-2.0F, 4.4F, -2.0F, 4.0F, 2.0F, 4.0F, new Dilation(-0.1F)), ModelTransform.pivot(0.0F, 7.4F, 0.0F));
            leftShin.addChild("left_foot", ModelPartBuilder.create().uv(82, 31).cuboid(-2.0F, -0.2F, -4.4F, 4.0F, 2.0F, 6.0F).uv(104, 49).cuboid(-1.5F, 0.3F, -5.2F, 3.0F, 1.0F, 1.0F), ModelTransform.pivot(0.0F, 6.6F, 0.0F));
            ModelPartData rightLeg = top.addChild("right_leg", ModelPartBuilder.create().mirrored().uv(60, 0).cuboid(-2.0F, -0.6F, -2.0F, 4.0F, 8.0F, 4.0F, new Dilation(-0.08F)), ModelTransform.pivot(-2.0F, 8.2F, 0.0F));
            ModelPartData rightShin = rightLeg.addChild("right_shin", ModelPartBuilder.create().mirrored().uv(22, 13).cuboid(-1.5F, -0.2F, -1.5F, 3.0F, 7.0F, 3.0F).uv(20, 45).cuboid(-2.0F, 4.4F, -2.0F, 4.0F, 2.0F, 4.0F, new Dilation(-0.1F)), ModelTransform.pivot(0.0F, 7.4F, 0.0F));
            rightShin.addChild("right_foot", ModelPartBuilder.create().mirrored().uv(82, 31).cuboid(-2.0F, -0.2F, -4.4F, 4.0F, 2.0F, 6.0F).uv(104, 49).cuboid(-1.5F, 0.3F, -5.2F, 3.0F, 1.0F, 1.0F), ModelTransform.pivot(0.0F, 6.6F, 0.0F));
            ModelPartData torso = top.addChild("torso", ModelPartBuilder.create().uv(0, 13).cuboid(-3.5F, -6.0F, -2.0F, 7.0F, 7.0F, 4.0F).uv(32, 0).cuboid(-4.5F, -13.0F, -2.5F, 9.0F, 8.0F, 5.0F).uv(20, 39).cuboid(-5.4F, -13.5F, -1.8F, 11.0F, 2.0F, 4.0F, new Dilation(-0.1F)).uv(50, 39).cuboid(-3.5F, -2.4F, -2.0F, 7.0F, 2.0F, 4.0F, new Dilation(0.25F)).uv(10, 49).cuboid(-1.0F, -2.5F, -3.0F, 2.0F, 2.0F, 1.0F), ModelTransform.pivot(0.0F, 8.4F, 0.0F));
            torso.addChild("left_lapel", ModelPartBuilder.create().uv(10, 24).cuboid(0.0F, 0.0F, -0.8F, 3.0F, 8.0F, 1.0F), ModelTransform.of(0.3F, -13.0F, -2.6F, 0.0F, -0.1F, -0.34F));
            torso.addChild("right_lapel", ModelPartBuilder.create().mirrored().uv(10, 24).cuboid(-3.0F, 0.0F, -0.8F, 3.0F, 8.0F, 1.0F), ModelTransform.of(-0.3F, -13.0F, -2.6F, 0.0F, 0.1F, 0.34F));
            torso.addChild("left_skirt", ModelPartBuilder.create().uv(46, 13).cuboid(-0.6F, 0.0F, -2.2F, 1.0F, 6.0F, 4.0F), ModelTransform.of(3.4F, -0.6F, 0.0F, 0.0F, 0.0F, -0.1F));
            torso.addChild("right_skirt", ModelPartBuilder.create().mirrored().uv(46, 13).cuboid(-0.4F, 0.0F, -2.2F, 1.0F, 6.0F, 4.0F), ModelTransform.of(-3.4F, -0.6F, 0.0F, 0.0F, 0.0F, 0.1F));
            ModelPartData leftTail = torso.addChild("left_tail", ModelPartBuilder.create().uv(0, 24).cuboid(-1.7F, 0.0F, -0.5F, 4.0F, 8.0F, 1.0F), ModelTransform.pivot(1.9F, 0.0F, 1.8F));
            leftTail.addChild("left_tail_b", ModelPartBuilder.create().uv(12, 39).cuboid(-1.5F, 0.0F, -0.4F, 3.0F, 6.0F, 1.0F, new Dilation(0.06F)), ModelTransform.pivot(0.1F, 7.7F, 0.0F));
            ModelPartData rightTail = torso.addChild("right_tail", ModelPartBuilder.create().mirrored().uv(0, 24).cuboid(-2.3F, 0.0F, -0.5F, 4.0F, 8.0F, 1.0F), ModelTransform.pivot(-1.9F, 0.0F, 1.8F));
            rightTail.addChild("right_tail_b", ModelPartBuilder.create().mirrored().uv(12, 39).cuboid(-1.5F, 0.0F, -0.4F, 3.0F, 6.0F, 1.0F, new Dilation(0.06F)), ModelTransform.pivot(-0.1F, 7.7F, 0.0F));
            ModelPartData cord = torso.addChild("cord", ModelPartBuilder.create().uv(90, 39).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(-4.6F, -12.6F, -2.9F, -0.06F, 0.0F, -0.42F));
            cord.addChild("cord_b", ModelPartBuilder.create().uv(98, 39).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(0.0F, 4.7F, 0.0F, 0.0F, 0.0F, -0.75F));
            torso.addChild("medals", ModelPartBuilder.create().uv(112, 49).cuboid(-1.5F, 0.0F, -0.5F, 3.0F, 1.0F, 1.0F).uv(16, 49).cuboid(-1.6F, 1.0F, -0.6F, 1.0F, 2.0F, 1.0F).uv(68, 49).cuboid(-0.5F, 1.0F, -0.6F, 1.0F, 2.0F, 1.0F).uv(72, 49).cuboid(0.6F, 1.0F, -0.6F, 1.0F, 2.0F, 1.0F), ModelTransform.pivot(3.1F, -10.4F, -3.0F));
            ModelPartData keys = torso.addChild("keys", ModelPartBuilder.create().uv(102, 45).cuboid(-1.5F, 0.0F, -0.5F, 3.0F, 3.0F, 1.0F), ModelTransform.of(-3.9F, -0.2F, -1.6F, 0.0F, 0.5F, 0.05F));
            keys.addChild("key0", ModelPartBuilder.create().uv(94, 39).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F).uv(0, 50).cuboid(0.4F, 3.8F, -0.4F, 1.0F, 1.0F, 1.0F, new Dilation(-0.05F)), ModelTransform.of(-0.9F, 2.4F, -0.2F, 0.0F, 0.0F, 0.24F));
            keys.addChild("key1", ModelPartBuilder.create().uv(122, 38).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F).uv(4, 50).cuboid(0.4F, 4.8F, -0.4F, 1.0F, 1.0F, 1.0F, new Dilation(-0.05F)), ModelTransform.of(0.1F, 2.4F, 0.0F, 0.0F, 0.5F, -0.02F));
            keys.addChild("key2", ModelPartBuilder.create().uv(98, 44).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F).uv(36, 50).cuboid(0.4F, 2.8F, -0.4F, 1.0F, 1.0F, 1.0F, new Dilation(-0.05F)), ModelTransform.of(1.0F, 2.4F, 0.2F, 0.0F, 1.0F, -0.28F));
            torso.addChild("neck", ModelPartBuilder.create().uv(0, 40).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 2.0F, 3.0F).uv(46, 32).cuboid(-2.5F, -1.8F, -2.5F, 5.0F, 2.0F, 5.0F), ModelTransform.pivot(0.0F, -13.4F, 0.0F));
            torso.addChild("bow", ModelPartBuilder.create().uv(56, 49).cuboid(-3.0F, -1.0F, -0.6F, 2.0F, 2.0F, 1.0F).uv(62, 49).cuboid(1.0F, -1.0F, -0.6F, 2.0F, 2.0F, 1.0F).uv(120, 49).cuboid(-1.0F, -0.6F, -0.8F, 2.0F, 1.0F, 1.0F), ModelTransform.pivot(0.0F, -13.2F, -3.1F));
            ModelPartData head = torso.addChild("head", ModelPartBuilder.create().uv(88, 22).cuboid(-5.0F, -1.0F, -4.0F, 10.0F, 1.0F, 8.0F).uv(90, 0).cuboid(-4.0F, -1.0F, -5.0F, 8.0F, 1.0F, 10.0F, new Dilation(-0.06F)).uv(102, 31).cuboid(-3.0F, -2.0F, -3.0F, 6.0F, 1.0F, 6.0F, new Dilation(-0.04F)).uv(22, 23).cuboid(-5.0F, -5.0F, -3.0F, 10.0F, 3.0F, 6.0F).uv(0, 0).cuboid(-3.0F, -5.0F, -5.0F, 6.0F, 3.0F, 10.0F, new Dilation(-0.05F)).uv(90, 11).cuboid(-4.0F, -5.0F, -4.0F, 8.0F, 3.0F, 8.0F, new Dilation(-0.1F)).uv(18, 32).cuboid(-4.5F, -7.0F, -2.5F, 9.0F, 2.0F, 5.0F).uv(60, 12).cuboid(-2.5F, -7.0F, -4.5F, 5.0F, 2.0F, 9.0F, new Dilation(-0.05F)).uv(54, 23).cuboid(-3.5F, -7.0F, -3.5F, 7.0F, 2.0F, 7.0F, new Dilation(-0.1F)).uv(36, 45).cuboid(-3.0F, -8.0F, -2.0F, 6.0F, 1.0F, 4.0F).uv(102, 38).cuboid(-2.0F, -8.0F, -3.0F, 4.0F, 1.0F, 6.0F, new Dilation(-0.05F)).uv(56, 45).cuboid(-1.5F, -8.7F, -1.5F, 3.0F, 1.0F, 3.0F), ModelTransform.pivot(0.0F, -15.0F, 0.0F));
            head.addChild("eyes", ModelPartBuilder.create().uv(40, 50).cuboid(-2.4F, -2.0F, -3.4F, 1.0F, 1.0F, 1.0F, new Dilation(-0.1F)).uv(44, 50).cuboid(1.4F, -2.0F, -3.4F, 1.0F, 1.0F, 1.0F, new Dilation(-0.1F)), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            head.addChild("knob", ModelPartBuilder.create().uv(76, 49).cuboid(-0.5F, -1.6F, -0.5F, 1.0F, 2.0F, 1.0F).uv(68, 45).cuboid(-1.5F, -2.6F, -1.5F, 3.0F, 1.0F, 3.0F).uv(10, 46).cuboid(-1.0F, -3.2F, -1.0F, 2.0F, 1.0F, 2.0F), ModelTransform.pivot(0.0F, -8.5F, 0.0F));
            ModelPartData leftArm = torso.addChild("left_arm", ModelPartBuilder.create().uv(76, 0).cuboid(-1.4F, -1.2F, -2.0F, 3.0F, 8.0F, 4.0F), ModelTransform.pivot(5.7F, -11.9F, 0.0F));
            leftArm.addChild("left_epaulette", ModelPartBuilder.create().uv(72, 39).cuboid(-1.9F, -0.8F, -2.5F, 4.0F, 1.0F, 5.0F).uv(0, 33).cuboid(1.5F, 0.0F, -2.5F, 1.0F, 2.0F, 5.0F, new Dilation(-0.03F)), ModelTransform.of(0.0F, -1.4F, 0.0F, 0.0F, 0.0F, 0.12F));
            ModelPartData leftFore = leftArm.addChild("left_fore", ModelPartBuilder.create().uv(34, 13).cuboid(-1.5F, -0.4F, -1.5F, 3.0F, 7.0F, 3.0F, new Dilation(-0.1F)).uv(66, 32).cuboid(-2.0F, 3.4F, -2.0F, 4.0F, 3.0F, 4.0F).uv(80, 45).cuboid(-1.5F, 6.4F, -1.5F, 3.0F, 1.0F, 3.0F, new Dilation(0.1F)), ModelTransform.pivot(0.1F, 6.4F, 0.0F));
            ModelPartData leftHand = leftFore.addChild("left_hand", ModelPartBuilder.create().uv(0, 45).cuboid(-1.5F, 0.0F, -1.0F, 3.0F, 3.0F, 2.0F), ModelTransform.pivot(0.0F, 7.2F, 0.0F));
            ModelPartData leftFinger0 = leftHand.addChild("left_finger0", ModelPartBuilder.create().uv(80, 49).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(-0.02F)), ModelTransform.of(-1.0F, 2.8F, 0.0F, 0.12F, 0.0F, 0.05F));
            leftFinger0.addChild("left_tip0", ModelPartBuilder.create().uv(84, 49).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(-0.06F)), ModelTransform.of(0.0F, 1.9F, 0.0F, 0.18F, 0.0F, 0.0F));
            ModelPartData leftFinger1 = leftHand.addChild("left_finger1", ModelPartBuilder.create().uv(88, 49).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(-0.02F)), ModelTransform.of(0.0F, 2.8F, 0.0F, 0.12F, 0.0F, 0.0F));
            leftFinger1.addChild("left_tip1", ModelPartBuilder.create().uv(92, 49).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(-0.06F)), ModelTransform.of(0.0F, 1.9F, 0.0F, 0.18F, 0.0F, 0.0F));
            ModelPartData leftFinger2 = leftHand.addChild("left_finger2", ModelPartBuilder.create().uv(96, 49).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(-0.02F)), ModelTransform.of(1.0F, 2.8F, 0.0F, 0.12F, 0.0F, -0.05F));
            leftFinger2.addChild("left_tip2", ModelPartBuilder.create().uv(100, 49).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(-0.06F)), ModelTransform.of(0.0F, 1.9F, 0.0F, 0.18F, 0.0F, 0.0F));
            leftHand.addChild("left_thumb", ModelPartBuilder.create().uv(92, 45).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-1.4F, 0.4F, -0.5F, -0.25F, 0.0F, 0.45F));
            ModelPartData rightArm = torso.addChild("right_arm", ModelPartBuilder.create().mirrored().uv(76, 0).cuboid(-1.6F, -1.2F, -2.0F, 3.0F, 8.0F, 4.0F), ModelTransform.pivot(-5.7F, -11.9F, 0.0F));
            rightArm.addChild("right_epaulette", ModelPartBuilder.create().mirrored().uv(72, 39).cuboid(-2.1F, -0.8F, -2.5F, 4.0F, 1.0F, 5.0F).uv(0, 33).cuboid(-2.5F, 0.0F, -2.5F, 1.0F, 2.0F, 5.0F, new Dilation(-0.03F)), ModelTransform.of(0.0F, -1.4F, 0.0F, 0.0F, 0.0F, -0.12F));
            ModelPartData rightFore = rightArm.addChild("right_fore", ModelPartBuilder.create().mirrored().uv(34, 13).cuboid(-1.5F, -0.4F, -1.5F, 3.0F, 7.0F, 3.0F, new Dilation(-0.1F)).uv(66, 32).cuboid(-2.0F, 3.4F, -2.0F, 4.0F, 3.0F, 4.0F).uv(80, 45).cuboid(-1.5F, 6.4F, -1.5F, 3.0F, 1.0F, 3.0F, new Dilation(0.1F)), ModelTransform.pivot(-0.1F, 6.4F, 0.0F));
            ModelPartData rightHand = rightFore.addChild("right_hand", ModelPartBuilder.create().mirrored().uv(0, 45).cuboid(-1.5F, 0.0F, -1.0F, 3.0F, 3.0F, 2.0F), ModelTransform.pivot(0.0F, 7.2F, 0.0F));
            ModelPartData rightFinger0 = rightHand.addChild("right_finger0", ModelPartBuilder.create().mirrored().uv(80, 49).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(-0.02F)), ModelTransform.of(1.0F, 2.8F, 0.0F, 0.12F, 0.0F, -0.05F));
            rightFinger0.addChild("right_tip0", ModelPartBuilder.create().mirrored().uv(84, 49).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(-0.06F)), ModelTransform.of(0.0F, 1.9F, 0.0F, 0.18F, 0.0F, 0.0F));
            ModelPartData rightFinger1 = rightHand.addChild("right_finger1", ModelPartBuilder.create().mirrored().uv(88, 49).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(-0.02F)), ModelTransform.of(-0.0F, 2.8F, 0.0F, 0.12F, 0.0F, -0.0F));
            rightFinger1.addChild("right_tip1", ModelPartBuilder.create().mirrored().uv(92, 49).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(-0.06F)), ModelTransform.of(0.0F, 1.9F, 0.0F, 0.18F, 0.0F, 0.0F));
            ModelPartData rightFinger2 = rightHand.addChild("right_finger2", ModelPartBuilder.create().mirrored().uv(96, 49).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(-0.02F)), ModelTransform.of(-1.0F, 2.8F, 0.0F, 0.12F, 0.0F, 0.05F));
            rightFinger2.addChild("right_tip2", ModelPartBuilder.create().mirrored().uv(100, 49).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(-0.06F)), ModelTransform.of(0.0F, 1.9F, 0.0F, 0.18F, 0.0F, 0.0F));
            rightHand.addChild("right_thumb", ModelPartBuilder.create().mirrored().uv(92, 45).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(1.4F, 0.4F, -0.5F, -0.25F, 0.0F, -0.45F));
            ModelPartData watch = leftHand.addChild("watch", ModelPartBuilder.create().uv(110, 45).cuboid(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 1.0F).uv(48, 50).cuboid(-0.5F, -2.3F, -0.9F, 1.0F, 1.0F, 1.0F, new Dilation(-0.1F)), ModelTransform.pivot(-0.2F, 2.2F, -1.2F));
            watch.addChild("watch_lid", ModelPartBuilder.create().uv(118, 45).cuboid(-1.5F, -3.0F, -0.4F, 3.0F, 3.0F, 1.0F, new Dilation(-0.05F)), ModelTransform.of(0.0F, -1.5F, -1.0F, 0.9F, 0.0F, 0.0F));
            return TexturedModelData.of(data, 128, 64);
        }

        @Override
        public ModelPart getPart() {
            return this.root;
        }

        /** How far the fingers of a hand are bent: 0 for a flat palm, 1 for a fist. */
        private void bend(int s, float by) {
            for (int i = 0; i < 3; i++) {
                this.finger[s][i].pitch = 0.10F + by * 1.25F;
                this.tip[s][i].pitch = 0.12F + by * 1.45F;
            }
        }

        @Override
        public void setAngles(PorterEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
            this.root.traverse().forEach(ModelPart::resetTransform);
            this.watch.visible = true;
            float breath = MathHelper.sin(age * 0.05F);
            // he does not nod like a man: the bell is level, whatever is said to it
            turn(this.head, headPitch * DEG * 0.5F, headYaw * DEG, 0.0F);
            float walk = MathHelper.clamp(limbDistance, 0.0F, 1.0F), step = limbAngle * 0.6662F;
            for (int s = 0; s < 2; s++) {
                float a = MathHelper.cos(step + s * PI);
                this.leg[s].pitch = a * 0.72F * walk;
                this.shin[s].pitch = Math.max(0.0F, -MathHelper.sin(step + s * PI)) * 0.80F * walk;
                this.foot[s].pitch = -this.leg[s].pitch * 0.35F;
                this.tail[s].pitch = 0.07F + breath * 0.02F + walk * 0.22F + Math.max(0.0F, this.leg[s].pitch) * 0.5F;
                this.tailB[s].pitch = 0.05F + MathHelper.sin(age * 0.05F - 0.7F) * 0.03F + walk * (0.16F + MathHelper.sin(step * 2.0F - 0.8F + s) * 0.12F);
                this.skirt[s].pitch = this.leg[s].pitch * 0.5F;
                this.bend(s, 0.28F + MathHelper.sin(age * 0.045F + s * 2.0F) * 0.05F);
            }
            this.torso.yaw = MathHelper.sin(step) * 0.05F * walk;
            // one hand behind the back; in the other the watch, which he looks at now and then
            turn(this.arm[RIGHT], 0.66F, 0.0F, 0.12F);
            turn(this.fore[RIGHT], -0.50F, 0.0F, -1.20F);
            float looks = rise(age % 260.0F - 150.0F, 12.0F, 70.0F, 14.0F);
            turn(this.arm[LEFT], MathHelper.lerp(looks, -0.38F, -0.66F), 0.0F, -0.06F);
            turn(this.fore[LEFT], MathHelper.lerp(looks, -1.18F, -1.60F), 0.0F, MathHelper.lerp(looks, 0.46F, 0.80F));
            this.bend(LEFT, 0.62F);
            this.watchLid.pitch = MathHelper.lerp(looks, -1.45F, 0.75F);
            this.head.pitch += looks * 0.36F;
            this.torso.pivotY += breath * 0.12F;
            // the brass of him is never quite still
            this.knob.pivotY += Math.max(0.0F, MathHelper.sin(age * 0.09F)) * 0.10F;
            this.cord.pitch += breath * 0.03F + walk * 0.10F;
            this.keys.pitch = MathHelper.sin(age * 0.11F) * 0.04F + MathHelper.sin(step * 2.0F) * 0.22F * walk;
            for (int i = 0; i < 3; i++) {
                this.key[i].roll += MathHelper.sin(age * 0.13F + i * 1.5F) * (0.05F + walk * 0.22F);
            }
            // what looks out from under the bell shuts now and then
            float blink = age % 97.0F;
            this.eyes.yScale = blink < 5.0F ? Math.max(0.05F, Math.abs(blink - 2.5F) / 2.5F) : 1.0F;
            this.eyes.pivotY = (1.0F - this.eyes.yScale) * -1.5F;
            this.eyes.pivotX = MathHelper.sin(age * 0.017F) * 0.35F;
            this.eyes.visible = true;
            float t = e == null ? 0.0F : e.moodAge + (age - MathHelper.floor(age));
            switch (e == null ? PorterEntity.CALM : e.mood()) {
                case PorterEntity.BOWS -> {
                    float k = rise(t, 9.0F, 36.0F, 14.0F);
                    this.torso.pitch = k * 0.95F;
                    this.head.pitch = MathHelper.lerp(k, this.head.pitch, 0.25F);
                    to(this.arm[LEFT], k, -0.75F, 0.0F, 0.10F);
                    to(this.fore[LEFT], k, -1.35F, 0.0F, 0.95F);
                    // (his coat tails hang as before, whatever his back does)
                    for (int s = 0; s < 2; s++) {
                        this.tail[s].pitch -= k * 0.86F;
                        this.skirt[s].pitch -= k * 0.80F;
                    }
                    this.keys.pitch -= k * 0.95F;
                    this.cord.pitch -= k * 0.80F;
                    // the bell gives a little ring of itself as he comes up
                    this.knob.pivotY += k * 0.9F;
                }
                case PorterEntity.WARNS -> {
                    float k = rise(t, 6.0F, 56.0F, 10.0F), wag = MathHelper.sin(t * 0.55F);
                    to(this.arm[RIGHT], k, -1.05F, 0.10F, 0.05F);
                    to(this.fore[RIGHT], k, -1.95F, 0.0F, 0.0F);
                    this.fore[RIGHT].roll += k * wag * 0.20F;
                    // one finger is up, the others are bent
                    for (int i = 0; i < 3; i++) {
                        this.finger[RIGHT][i].pitch = MathHelper.lerp(k, this.finger[RIGHT][i].pitch, i == 0 ? 0.0F : 1.45F);
                        this.tip[RIGHT][i].pitch = MathHelper.lerp(k, this.tip[RIGHT][i].pitch, i == 0 ? 0.0F : 1.55F);
                    }
                    this.thumb[RIGHT].roll *= 1.0F - k * 1.4F;
                    this.head.pitch += k * 0.12F;
                    this.torso.pitch = k * 0.10F;
                    this.eyes.yScale = Math.min(this.eyes.yScale, 1.0F - k * 0.45F);
                }
                case PorterEntity.AFFRONTED -> {
                    // he turns his back; his arms are folded, and the bell trembles
                    float k = soft(t / 12.0F);
                    this.root.yaw = k * PI;
                    this.watch.visible = k < 0.5F;
                    this.eyes.visible = k < 0.5F;
                    to(this.arm[RIGHT], k, -0.78F, 0.0F, -0.05F);
                    to(this.fore[RIGHT], k, -0.95F, 0.0F, -1.20F);
                    to(this.arm[LEFT], k, -0.92F, 0.0F, 0.05F);
                    to(this.fore[LEFT], k, -0.75F, 0.0F, 1.20F);
                    float tremble = k * MathHelper.sin(t * 2.1F) * Math.max(0.2F, 1.0F - t / 60.0F);
                    turn(this.head, -0.12F, 0.0F, tremble * 0.025F);
                    this.knob.pivotY += Math.abs(tremble) * 0.5F;
                    // and one foot taps
                    this.foot[LEFT].pitch -= k * Math.max(0.0F, MathHelper.sin(t * 0.6F)) * 0.30F;
                }
                case PorterEntity.HANDS -> {
                    float k = rise(t, 9.0F, 56.0F, 10.0F);
                    to(this.arm[RIGHT], k, -1.05F, -0.10F, 0.05F);
                    to(this.fore[RIGHT], k, -0.45F, 0.0F, -0.10F);
                    this.bend(RIGHT, MathHelper.lerp(k, 0.28F, 0.45F));
                    this.torso.pitch = k * 0.24F;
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
            this.arm[RIGHT].rotate(m);
            this.fore[RIGHT].rotate(m);
            this.hand[RIGHT].rotate(m);
            m.translate(0.0F, 2.6F / 16.0F, -1.8F / 16.0F);
        }
    }

    // ------------------------------------------------------------------------------------------------ the bellhop

    /** Three suitcases one on another, each a little behind the one below in whatever it does; a cap; under the lid of the uppermost a pair of eyes. */
    public static final class Bellhop extends SinglePartEntityModel<BellhopEntity> {
        public static final EntityModelLayer LAYER = layer("hotel_bellhop");
        private final ModelPart root, low, mid, top, eyes, tie, tieB, lid, cap, tag, umbrella, sleeve, sleeveB;
        private final ModelPart[] arm = new ModelPart[2], fore = new ModelPart[2], hand = new ModelPart[2], leg = new ModelPart[2], shin = new ModelPart[2], foot = new ModelPart[2];
        private final ModelPart[][] finger = new ModelPart[2][3];

        public Bellhop(ModelPart root) {
            this.root = root;
            this.low = root.getChild("low");
            this.tag = this.low.getChild("tag");
            this.umbrella = this.low.getChild("umbrella");
            this.mid = this.low.getChild("mid");
            this.sleeve = this.mid.getChild("sleeve");
            this.sleeveB = this.sleeve.getChild("sleeve_b");
            this.top = this.mid.getChild("top");
            this.eyes = this.top.getChild("eyes");
            this.tie = this.top.getChild("tie");
            this.tieB = this.tie.getChild("tie_b");
            this.lid = this.top.getChild("lid");
            this.cap = this.lid.getChild("cap");
            for (int s = 0; s < 2; s++) {
                this.arm[s] = this.mid.getChild(SIDES[s] + "_arm");
                this.fore[s] = this.arm[s].getChild(SIDES[s] + "_fore");
                this.hand[s] = this.fore[s].getChild(SIDES[s] + "_hand");
                this.leg[s] = root.getChild(SIDES[s] + "_leg");
                this.shin[s] = this.leg[s].getChild(SIDES[s] + "_shin");
                this.foot[s] = this.shin[s].getChild(SIDES[s] + "_foot");
                for (int i = 0; i < 3; i++) {
                    this.finger[s][i] = this.hand[s].getChild(SIDES[s] + "_finger" + i);
                }
            }
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData top = data.getRoot();
            ModelPartData low = top.addChild("low", ModelPartBuilder.create().uv(0, 0).cuboid(-6.0F, -7.0F, -4.0F, 12.0F, 7.0F, 8.0F).uv(116, 27).cuboid(-6.15F, -7.15F, -4.15F, 1.5F, 1.5F, 1.5F).uv(116, 27).cuboid(-6.15F, -7.15F, 2.65F, 1.5F, 1.5F, 1.5F).uv(116, 27).cuboid(-6.15F, -1.35F, -4.15F, 1.5F, 1.5F, 1.5F).uv(116, 27).cuboid(-6.15F, -1.35F, 2.65F, 1.5F, 1.5F, 1.5F).uv(116, 27).cuboid(4.65F, -7.15F, -4.15F, 1.5F, 1.5F, 1.5F).uv(116, 27).cuboid(4.65F, -7.15F, 2.65F, 1.5F, 1.5F, 1.5F).uv(116, 27).cuboid(4.65F, -1.35F, -4.15F, 1.5F, 1.5F, 1.5F).uv(116, 27).cuboid(4.65F, -1.35F, 2.65F, 1.5F, 1.5F, 1.5F).uv(40, 0).cuboid(-4.0F, -7.0F, -4.0F, 1.0F, 7.0F, 8.0F, new Dilation(0.18F)).uv(40, 0).cuboid(3.0F, -7.0F, -4.0F, 1.0F, 7.0F, 8.0F, new Dilation(0.18F)), ModelTransform.pivot(0.0F, 16.4F, 0.0F));
            low.addChild("low_locks", ModelPartBuilder.create().uv(92, 28).cuboid(-1.5F, -4.6F, -5.4F, 3.0F, 1.0F, 1.0F).uv(14, 29).cuboid(-1.5F, -5.0F, -4.8F, 1.0F, 1.0F, 1.0F, new Dilation(-0.1F)).uv(18, 29).cuboid(0.5F, -5.0F, -4.8F, 1.0F, 1.0F, 1.0F, new Dilation(-0.1F)).uv(72, 28).cuboid(-2.6F, -7.4F, -4.6F, 1.0F, 2.0F, 1.0F).uv(76, 28).cuboid(1.6F, -7.4F, -4.6F, 1.0F, 2.0F, 1.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            low.addChild("tag", ModelPartBuilder.create().uv(22, 29).cuboid(-0.5F, 0.0F, -0.3F, 1.0F, 1.0F, 1.0F, new Dilation(-0.25F)).uv(40, 28).cuboid(-1.0F, 0.8F, -0.3F, 2.0F, 3.0F, 1.0F, new Dilation(-0.1F)), ModelTransform.of(4.9F, -6.4F, -4.4F, 0.0F, 0.0F, 0.1F));
            low.addChild("umbrella", ModelPartBuilder.create().uv(58, 0).cuboid(-1.0F, -12.0F, -1.0F, 2.0F, 12.0F, 2.0F).uv(80, 28).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F).uv(62, 23).cuboid(-1.5F, -12.6F, -1.5F, 3.0F, 2.0F, 3.0F, new Dilation(-0.3F)).uv(116, 21).cuboid(-0.5F, -17.0F, -0.5F, 1.0F, 5.0F, 1.0F).uv(100, 28).cuboid(-0.5F, -18.0F, -0.5F, 3.0F, 1.0F, 1.0F).uv(84, 28).cuboid(1.5F, -17.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-4.2F, -1.0F, 5.2F, 0.0F, 0.0F, 0.16F));
            ModelPartData mid = low.addChild("mid", ModelPartBuilder.create().uv(66, 0).cuboid(-5.0F, -6.0F, -3.5F, 10.0F, 6.0F, 7.0F).uv(32, 28).cuboid(-5.15F, -6.15F, -3.65F, 1.5F, 1.5F, 1.5F).uv(32, 28).cuboid(-5.15F, -6.15F, 2.15F, 1.5F, 1.5F, 1.5F).uv(32, 28).cuboid(-5.15F, -1.35F, -3.65F, 1.5F, 1.5F, 1.5F).uv(32, 28).cuboid(-5.15F, -1.35F, 2.15F, 1.5F, 1.5F, 1.5F).uv(32, 28).cuboid(3.65F, -6.15F, -3.65F, 1.5F, 1.5F, 1.5F).uv(32, 28).cuboid(3.65F, -6.15F, 2.15F, 1.5F, 1.5F, 1.5F).uv(32, 28).cuboid(3.65F, -1.35F, -3.65F, 1.5F, 1.5F, 1.5F).uv(32, 28).cuboid(3.65F, -1.35F, 2.15F, 1.5F, 1.5F, 1.5F).uv(100, 0).cuboid(-3.0F, -6.0F, -3.5F, 1.0F, 6.0F, 7.0F, new Dilation(0.18F)).uv(100, 0).cuboid(2.0F, -6.0F, -3.5F, 1.0F, 6.0F, 7.0F, new Dilation(0.18F)), ModelTransform.of(0.5F, -7.0F, 0.1F, 0.0F, 0.1F, 0.0F));
            mid.addChild("mid_locks", ModelPartBuilder.create().uv(108, 28).cuboid(-1.0F, -3.8F, -4.7F, 2.0F, 1.0F, 1.0F).uv(8, 29).cuboid(-1.0F, -4.1F, -4.2F, 2.0F, 1.0F, 1.0F, new Dilation(-0.2F)), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            ModelPartData sleeve = mid.addChild("sleeve", ModelPartBuilder.create().uv(120, 8).cuboid(-0.6F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.of(4.6F, -5.8F, 1.4F, 0.0F, 0.0F, -0.35F));
            sleeve.addChild("sleeve_b", ModelPartBuilder.create().uv(74, 23).cuboid(-1.0F, 0.0F, -1.5F, 2.0F, 2.0F, 3.0F), ModelTransform.of(0.4F, 4.8F, 0.0F, 0.0F, 0.0F, 0.25F));
            ModelPartData topPart = mid.addChild("top", ModelPartBuilder.create().uv(66, 13).cuboid(-5.0F, -3.0F, -3.5F, 10.0F, 3.0F, 7.0F).uv(34, 15).cuboid(-4.5F, -3.2F, -3.0F, 9.0F, 1.0F, 6.0F), ModelTransform.of(-0.4F, -6.0F, -0.1F, 0.0F, -0.08F, 0.0F));
            topPart.addChild("low_teeth", ModelPartBuilder.create().uv(26, 29).cuboid(-4.8F, -3.88F, -3.4F, 1.0F, 0.88F, 1.0F).uv(0, 30).cuboid(-4.6F, -4.6F, -3.2F, 0.6F, 0.72F, 0.6F).uv(26, 29).cuboid(-1.1F, -3.88F, -3.4F, 1.0F, 0.88F, 1.0F).uv(0, 30).cuboid(-0.9F, -4.6F, -3.2F, 0.6F, 0.72F, 0.6F).uv(26, 29).cuboid(0.1F, -3.88F, -3.4F, 1.0F, 0.88F, 1.0F).uv(0, 30).cuboid(0.3F, -4.6F, -3.2F, 0.6F, 0.72F, 0.6F).uv(26, 29).cuboid(3.8F, -3.88F, -3.4F, 1.0F, 0.88F, 1.0F).uv(0, 30).cuboid(4.0F, -4.6F, -3.2F, 0.6F, 0.72F, 0.6F).uv(26, 29).cuboid(-4.9F, -3.88F, -1.7F, 1.0F, 0.88F, 1.0F).uv(0, 30).cuboid(-4.7F, -4.6F, -1.5F, 0.6F, 0.72F, 0.6F).uv(26, 29).cuboid(3.9F, -3.88F, -1.7F, 1.0F, 0.88F, 1.0F).uv(0, 30).cuboid(4.1F, -4.6F, -1.5F, 0.6F, 0.72F, 0.6F).uv(26, 29).cuboid(-4.9F, -3.88F, 0.5F, 1.0F, 0.88F, 1.0F).uv(0, 30).cuboid(-4.7F, -4.6F, 0.7F, 0.6F, 0.72F, 0.6F).uv(26, 29).cuboid(3.9F, -3.88F, 0.5F, 1.0F, 0.88F, 1.0F).uv(0, 30).cuboid(4.1F, -4.6F, 0.7F, 0.6F, 0.72F, 0.6F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            topPart.addChild("eyes", ModelPartBuilder.create().uv(54, 28).cuboid(-3.0F, -5.3F, -2.5F, 2.0F, 2.0F, 1.0F).uv(60, 28).cuboid(1.0F, -5.3F, -2.5F, 2.0F, 2.0F, 1.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            ModelPartData tie = topPart.addChild("tie", ModelPartBuilder.create().uv(94, 23).cuboid(-1.0F, 0.0F, -0.7F, 2.0F, 4.0F, 1.0F), ModelTransform.of(1.4F, -3.3F, -3.5F, -0.12F, 0.0F, 0.05F));
            tie.addChild("tie_b", ModelPartBuilder.create().uv(120, 22).cuboid(-1.5F, 0.0F, -0.7F, 3.0F, 4.0F, 1.0F).uv(4, 30).cuboid(-0.5F, 4.0F, -0.7F, 1.0F, 1.0F, 1.0F), ModelTransform.of(0.0F, 3.8F, 0.0F, 0.1F, 0.0F, 0.0F));
            ModelPartData lid = topPart.addChild("lid", ModelPartBuilder.create().uv(0, 15).cuboid(-5.0F, -3.0F, -7.0F, 10.0F, 3.0F, 7.0F).uv(66, 28).cuboid(-1.0F, -1.4F, -7.5F, 2.0F, 2.0F, 1.0F), ModelTransform.pivot(0.0F, -3.1F, 3.5F));
            lid.addChild("high_teeth", ModelPartBuilder.create().uv(92, 30).cuboid(-4.8F, 0.0F, -6.9F, 1.0F, 0.99F, 1.0F).uv(96, 30).cuboid(-4.6F, 0.99F, -6.7F, 0.6F, 0.81F, 0.6F).uv(92, 30).cuboid(-3.6F, 0.0F, -6.9F, 1.0F, 0.99F, 1.0F).uv(96, 30).cuboid(-3.4F, 0.99F, -6.7F, 0.6F, 0.81F, 0.6F).uv(92, 30).cuboid(-0.5F, 0.0F, -6.9F, 1.0F, 0.99F, 1.0F).uv(96, 30).cuboid(-0.3F, 0.99F, -6.7F, 0.6F, 0.81F, 0.6F).uv(92, 30).cuboid(2.6F, 0.0F, -6.9F, 1.0F, 0.99F, 1.0F).uv(96, 30).cuboid(2.8F, 0.99F, -6.7F, 0.6F, 0.81F, 0.6F).uv(92, 30).cuboid(3.8F, 0.0F, -6.9F, 1.0F, 0.99F, 1.0F).uv(96, 30).cuboid(4.0F, 0.99F, -6.7F, 0.6F, 0.81F, 0.6F).uv(92, 30).cuboid(-4.9F, 0.0F, -5.1F, 1.0F, 0.99F, 1.0F).uv(96, 30).cuboid(-4.7F, 0.99F, -4.9F, 0.6F, 0.81F, 0.6F).uv(92, 30).cuboid(3.9F, 0.0F, -5.1F, 1.0F, 0.99F, 1.0F).uv(96, 30).cuboid(4.1F, 0.99F, -4.9F, 0.6F, 0.81F, 0.6F).uv(92, 30).cuboid(-4.9F, 0.0F, -3.1F, 1.0F, 0.99F, 1.0F).uv(96, 30).cuboid(-4.7F, 0.99F, -2.9F, 0.6F, 0.81F, 0.6F).uv(92, 30).cuboid(3.9F, 0.0F, -3.1F, 1.0F, 0.99F, 1.0F).uv(96, 30).cuboid(4.1F, 0.99F, -2.9F, 0.6F, 0.81F, 0.6F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            lid.addChild("cap", ModelPartBuilder.create().uv(100, 13).cuboid(-2.5F, -3.0F, -2.5F, 5.0F, 3.0F, 5.0F).uv(34, 22).cuboid(-2.5F, -1.2F, -2.5F, 5.0F, 1.0F, 5.0F, new Dilation(0.12F)).uv(100, 30).cuboid(-0.5F, -3.8F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(1.0F, -3.0F, -3.4F, 0.0F, 0.2F, 0.12F));
            ModelPartData leftArm = mid.addChild("left_arm", ModelPartBuilder.create().uv(120, 0).cuboid(-0.4F, -0.8F, -1.0F, 2.0F, 6.0F, 2.0F), ModelTransform.pivot(5.0F, -4.6F, -0.4F));
            ModelPartData leftFore = leftArm.addChild("left_fore", ModelPartBuilder.create().uv(120, 15).cuboid(-1.0F, -0.4F, -1.0F, 2.0F, 5.0F, 2.0F, new Dilation(-0.1F)).uv(8, 25).cuboid(-1.5F, 3.2F, -1.5F, 3.0F, 1.0F, 3.0F, new Dilation(-0.1F)), ModelTransform.pivot(0.6F, 4.8F, 0.0F));
            ModelPartData leftHand = leftFore.addChild("left_hand", ModelPartBuilder.create().uv(84, 23).cuboid(-1.5F, -0.2F, -1.0F, 3.0F, 3.0F, 2.0F), ModelTransform.pivot(0.0F, 4.4F, 0.0F));
            leftHand.addChild("left_finger0", ModelPartBuilder.create().uv(124, 27).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.03F)), ModelTransform.of(-1.0F, 2.6F, 0.0F, 0.15F, 0.0F, 0.06F));
            leftHand.addChild("left_finger1", ModelPartBuilder.create().uv(46, 28).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.03F)), ModelTransform.of(0.0F, 2.6F, 0.0F, 0.15F, 0.0F, 0.0F));
            leftHand.addChild("left_finger2", ModelPartBuilder.create().uv(50, 28).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.03F)), ModelTransform.of(1.0F, 2.6F, 0.0F, 0.15F, 0.0F, -0.06F));
            leftHand.addChild("left_thumb", ModelPartBuilder.create().uv(88, 28).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-1.4F, 0.3F, -0.5F, -0.25F, 0.0F, 0.5F));
            ModelPartData rightArm = mid.addChild("right_arm", ModelPartBuilder.create().mirrored().uv(120, 0).cuboid(-1.6F, -0.8F, -1.0F, 2.0F, 6.0F, 2.0F), ModelTransform.pivot(-5.0F, -4.6F, -0.4F));
            ModelPartData rightFore = rightArm.addChild("right_fore", ModelPartBuilder.create().mirrored().uv(120, 15).cuboid(-1.0F, -0.4F, -1.0F, 2.0F, 5.0F, 2.0F, new Dilation(-0.1F)).uv(8, 25).cuboid(-1.5F, 3.2F, -1.5F, 3.0F, 1.0F, 3.0F, new Dilation(-0.1F)), ModelTransform.pivot(-0.6F, 4.8F, 0.0F));
            ModelPartData rightHand = rightFore.addChild("right_hand", ModelPartBuilder.create().mirrored().uv(84, 23).cuboid(-1.5F, -0.2F, -1.0F, 3.0F, 3.0F, 2.0F), ModelTransform.pivot(0.0F, 4.4F, 0.0F));
            rightHand.addChild("right_finger0", ModelPartBuilder.create().mirrored().uv(124, 27).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.03F)), ModelTransform.of(1.0F, 2.6F, 0.0F, 0.15F, 0.0F, -0.06F));
            rightHand.addChild("right_finger1", ModelPartBuilder.create().mirrored().uv(46, 28).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.03F)), ModelTransform.of(-0.0F, 2.6F, 0.0F, 0.15F, 0.0F, -0.0F));
            rightHand.addChild("right_finger2", ModelPartBuilder.create().mirrored().uv(50, 28).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.03F)), ModelTransform.of(-1.0F, 2.6F, 0.0F, 0.15F, 0.0F, 0.06F));
            rightHand.addChild("right_thumb", ModelPartBuilder.create().mirrored().uv(88, 28).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(1.4F, 0.3F, -0.5F, -0.25F, 0.0F, -0.5F));
            ModelPartData leftLeg = top.addChild("left_leg", ModelPartBuilder.create().uv(54, 22).cuboid(-1.0F, -0.4F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.15F)), ModelTransform.pivot(2.8F, 16.2F, 0.0F));
            ModelPartData leftShin = leftLeg.addChild("left_shin", ModelPartBuilder.create().uv(0, 25).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.pivot(0.0F, 3.6F, 0.0F));
            leftShin.addChild("left_foot", ModelPartBuilder.create().uv(100, 21).cuboid(-1.5F, -0.4F, -3.4F, 3.0F, 2.0F, 5.0F).uv(20, 25).cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 1.0F, 3.0F, new Dilation(-0.05F)), ModelTransform.pivot(0.0F, 2.6F, 0.0F));
            ModelPartData rightLeg = top.addChild("right_leg", ModelPartBuilder.create().mirrored().uv(54, 22).cuboid(-1.0F, -0.4F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.15F)), ModelTransform.pivot(-2.8F, 16.2F, 0.0F));
            ModelPartData rightShin = rightLeg.addChild("right_shin", ModelPartBuilder.create().mirrored().uv(0, 25).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.pivot(0.0F, 3.6F, 0.0F));
            rightShin.addChild("right_foot", ModelPartBuilder.create().mirrored().uv(100, 21).cuboid(-1.5F, -0.4F, -3.4F, 3.0F, 2.0F, 5.0F).uv(20, 25).cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 1.0F, 3.0F, new Dilation(-0.05F)), ModelTransform.pivot(0.0F, 2.6F, 0.0F));
            return TexturedModelData.of(data, 128, 64);
        }

        @Override
        public ModelPart getPart() {
            return this.root;
        }

        private void bend(int s, float by) {
            for (int i = 0; i < 3; i++) {
                this.finger[s][i].pitch = 0.10F + by * 1.5F;
            }
        }

        @Override
        public void setAngles(BellhopEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
            this.root.traverse().forEach(ModelPart::resetTransform);
            int state = e == null ? BellhopEntity.IDLE : e.state();
            float t = e == null ? 0.0F : e.stateAge + (age - MathHelper.floor(age));
            float walk = MathHelper.clamp(limbDistance, 0.0F, 1.0F), step = limbAngle * 1.05F;
            this.cap.visible = this.sleeve.visible = true;
            for (int s = 0; s < 2; s++) {
                this.arm[s].visible = this.leg[s].visible = true;
                float a = MathHelper.cos(step + s * PI);
                this.leg[s].pitch = a * 1.05F * walk;
                this.shin[s].pitch = Math.max(0.0F, -MathHelper.sin(step + s * PI)) * 1.15F * walk;
                this.foot[s].pitch = -this.leg[s].pitch * 0.30F;
            }
            // up and down with every step; each case comes a little after the one it stands on
            float bob = Math.abs(MathHelper.sin(step)) * walk;
            this.low.pivotY -= bob * 1.3F;
            this.low.roll = MathHelper.sin(step) * 0.08F * walk + MathHelper.sin(age * 0.06F) * 0.018F;
            this.mid.pivotX += -MathHelper.sin(step - 0.7F) * 0.8F * walk + MathHelper.sin(age * 0.06F - 0.8F) * 0.16F;
            this.mid.pivotY -= Math.max(0.0F, MathHelper.sin(step * 2.0F - 1.2F)) * 0.6F * walk;
            this.mid.yaw += MathHelper.sin(age * 0.05F) * 0.04F;
            this.top.pivotX += -MathHelper.sin(step - 1.4F) * 1.0F * walk + MathHelper.sin(age * 0.06F - 1.6F) * 0.22F;
            this.top.pivotY -= Math.max(0.0F, MathHelper.sin(step * 2.0F - 2.0F)) * 0.9F * walk;
            // the uppermost turns to whom he looks at
            this.top.yaw += MathHelper.clamp(headYaw, -55.0F, 55.0F) * DEG;
            this.top.pitch = MathHelper.clamp(headPitch, -20.0F, 14.0F) * DEG * 0.4F;
            float lids = 0.42F + 0.05F * MathHelper.sin(age * 0.09F), blink = age % 74.0F;
            this.eyes.pivotX = MathHelper.sin(age * 0.05F) * 0.35F;
            // what hangs on him swings: a tie out of his mouth, a sleeve that was packed in haste, the label
            this.tie.pitch += MathHelper.sin(age * 0.10F) * 0.06F + walk * (0.30F + MathHelper.sin(step * 2.0F) * 0.20F) * -1.0F;
            this.tieB.pitch += MathHelper.sin(age * 0.10F - 0.9F) * 0.10F - walk * (0.20F + MathHelper.sin(step * 2.0F - 1.0F) * 0.25F);
            this.sleeve.roll += MathHelper.sin(age * 0.08F + 1.0F) * 0.07F - walk * (0.35F + MathHelper.sin(step * 2.0F - 0.5F) * 0.25F);
            this.sleeveB.roll += MathHelper.sin(age * 0.08F + 0.2F) * 0.12F - walk * 0.30F;
            this.tag.roll += MathHelper.sin(age * 0.14F) * 0.14F + MathHelper.sin(step * 2.0F) * 0.45F * walk;
            this.umbrella.roll += -this.low.roll * 0.6F + MathHelper.sin(step - 1.0F) * 0.06F * walk;
            for (int s = 0; s < 2; s++) {
                turn(this.arm[s], MathHelper.cos(step + PI + s * PI) * 1.0F * walk + MathHelper.sin(age * 0.06F + s) * 0.05F, 0.0F, (s == LEFT ? -1.0F : 1.0F) * (0.14F + 0.02F * MathHelper.sin(age * 0.06F)));
                this.fore[s].pitch = -0.28F - walk * 0.75F;
                // fingers that drum on the leather
                for (int i = 0; i < 3; i++) {
                    this.finger[s][i].pitch = 0.20F + Math.max(0.0F, MathHelper.sin(age * 0.22F + i * 0.9F + s * 2.0F)) * 0.30F + walk * 0.7F;
                }
            }
            this.cap.pivotY -= Math.max(0.0F, MathHelper.sin(step * 2.0F - 2.6F)) * 0.8F * walk;
            switch (state) {
                case BellhopEntity.ASKS -> {
                    // a palm held out, and a foot that taps
                    float k = soft(t / 7.0F), nod = MathHelper.sin(t * 0.32F);
                    to(this.arm[RIGHT], k, -1.28F + nod * 0.05F, -0.12F, 0.0F);
                    to(this.fore[RIGHT], k, -0.12F, 0.0F, 0.0F);
                    to(this.hand[RIGHT], k, -0.45F, 0.0F, 0.0F);
                    for (int i = 0; i < 3; i++) {
                        this.finger[RIGHT][i].pitch = MathHelper.lerp(k, this.finger[RIGHT][i].pitch, 0.05F + Math.max(0.0F, MathHelper.sin(t * 0.32F - 0.5F * i)) * -0.75F);
                    }
                    this.top.pitch += k * 0.10F;
                    lids += k * (0.14F + 0.07F * nod);
                    if (t > 30.0F) {
                        this.foot[LEFT].pitch -= Math.max(0.0F, MathHelper.sin(t * 0.7F)) * 0.42F;
                    }
                    // before he has had enough the locks rattle and the teeth chatter
                    float worn = MathHelper.clamp((t - BellhopEntity.PATIENCE * 0.8F) / (BellhopEntity.PATIENCE * 0.2F), 0.0F, 1.0F);
                    this.mid.roll += MathHelper.sin(t * 1.9F) * 0.05F * worn;
                    this.top.roll += MathHelper.sin(t * 2.3F + 1.0F) * 0.07F * worn;
                    lids = MathHelper.lerp(worn, lids, 0.30F + 0.26F * MathHelper.sin(t * 2.6F));
                }
                case BellhopEntity.CARRIES -> {
                    // both hands under a load that is not seen but well weighed
                    to(this.arm[RIGHT], 0.9F, -0.95F, -0.25F, 0.05F);
                    to(this.arm[LEFT], 0.9F, -0.95F, 0.25F, -0.05F);
                    this.fore[RIGHT].pitch = this.fore[LEFT].pitch = -0.35F;
                    this.low.pitch = -0.05F;
                }
                case BellhopEntity.POINTS -> {
                    float k = soft(t / 6.0F);
                    to(this.arm[RIGHT], k, -1.50F + MathHelper.sin(t * 0.5F) * 0.07F, 0.0F, 0.05F);
                    to(this.fore[RIGHT], k, 0.0F, 0.0F, 0.0F);
                    for (int i = 0; i < 3; i++) {
                        this.finger[RIGHT][i].pitch = MathHelper.lerp(k, this.finger[RIGHT][i].pitch, i == 0 ? 0.0F : 1.5F);
                    }
                    this.low.pivotY -= Math.max(0.0F, MathHelper.sin(t * 0.5F)) * 0.9F;
                    lids += 0.20F;
                }
                case BellhopEntity.WAITS -> this.tray(1.0F, t);
                case BellhopEntity.RUNS, BellhopEntity.SERVES -> {
                    if (e.serving()) {
                        this.tray(1.0F, t + 40.0F);
                        this.top.pitch += rise(t, 5.0F, 14.0F, 6.0F) * 0.14F;
                        break;
                    }
                    // held high over the cap, in both hands, and he laughs with every lock he has
                    float k = soft(t / 5.0F);
                    for (int s = 0; s < 2; s++) {
                        float w = s == LEFT ? 1.0F : -1.0F;
                        to(this.arm[s], k, -2.95F, 0.0F, 0.10F * w);
                        this.fore[s].pitch = MathHelper.lerp(k, -0.3F, 0.10F);
                        this.fore[s].roll = -0.42F * k * w;
                        this.bend(s, 0.5F * k);
                    }
                    lids += state == BellhopEntity.RUNS ? 0.30F + 0.30F * MathHelper.sin(t * 1.1F) : 0.05F;
                }
                case BellhopEntity.BOWS -> {
                    // the cases bow one after another, and the cap is lifted
                    this.low.pitch = rise(t, 7.0F, 30.0F, 8.0F) * 0.26F;
                    this.mid.pitch = rise(t - 2.0F, 7.0F, 28.0F, 8.0F) * 0.30F;
                    this.top.pitch = rise(t - 4.0F, 7.0F, 26.0F, 8.0F) * 0.30F;
                    float k = rise(t - 3.0F, 6.0F, 26.0F, 6.0F);
                    to(this.arm[RIGHT], k, -2.55F, 0.0F, -0.25F);
                    to(this.fore[RIGHT], k, -0.5F, 0.0F, 0.0F);
                    this.bend(RIGHT, 0.7F * k);
                    this.cap.pivotY -= k * 2.8F;
                    this.cap.roll += k * 0.30F;
                    this.tie.pitch -= k * 0.75F;
                    lids *= 1.0F - k * 0.7F;
                }
                case BellhopEntity.LURKS -> {
                    // he passes for luggage: arms, legs and cap are packed away, and he stands on the floor. Only the tie hangs out of the lid, and by that one knows him
                    float up = MathHelper.lerp(age - MathHelper.floor(age), e.stoodBefore, e.stood);
                    this.low.pivotY += 7.6F * (1.0F - up);
                    this.cap.visible = this.sleeve.visible = false;
                    for (int s = 0; s < 2; s++) {
                        this.arm[s].visible = up > 0.5F;
                        this.leg[s].visible = up > 0.05F;
                        this.leg[s].pivotY += 7.6F * (1.0F - up);
                        this.leg[s].yScale = Math.max(0.05F, up);
                    }
                    lids = up * (0.20F + 0.05F * MathHelper.sin(age * 0.13F));
                }
                default -> {
                }
            }
            if (blink < 5.0F && state != BellhopEntity.LURKS) {
                lids *= Math.abs(blink - 2.5F) / 2.5F;
            }
            this.lid.pitch = -Math.max(0.0F, lids);
            // (with the lid down there is no room for eyes)
            this.eyes.visible = lids > 0.10F;
        }

        /** Both palms under a tray, held out level; he shifts from foot to foot while he waits. */
        private void tray(float k, float t) {
            to(this.arm[RIGHT], k, -1.12F, -0.16F, 0.06F);
            to(this.arm[LEFT], k, -1.12F, 0.16F, -0.06F);
            for (int s = 0; s < 2; s++) {
                to(this.fore[s], k, -0.36F, 0.0F, 0.0F);
                to(this.hand[s], k, -0.10F, 0.0F, 0.0F);
                this.bend(s, 0.0F);
            }
            float shift = MathHelper.sin(t * 0.09F);
            this.low.roll += shift * 0.03F;
            this.leg[RIGHT].pitch -= Math.max(0.0F, shift) * 0.16F;
            this.leg[LEFT].pitch -= Math.max(0.0F, -shift) * 0.16F;
            this.shin[RIGHT].pitch += Math.max(0.0F, shift) * 0.24F;
            this.shin[LEFT].pitch += Math.max(0.0F, -shift) * 0.24F;
        }

        /** Between his hands, over the cap or before him. */
        public void load(MatrixStack m, boolean high) {
            this.root.rotate(m);
            this.low.rotate(m);
            this.mid.rotate(m);
            m.translate(0.0F, (high ? -19.6F : -2.0F) / 16.0F, (high ? -0.5F : -9.6F) / 16.0F);
        }
    }

    // ------------------------------------------------------------------------------------------------ the cart

    /** The luggage cart: a deck of brass and red carpet, a cage of hoops over it, a lantern that swings, somebody's trunks; and at its back a coat on a hanger, which nobody is in. */
    public static final class Cart extends SinglePartEntityModel<CartEntity> {
        public static final EntityModelLayer LAYER = layer("hotel_cart");
        private final ModelPart root, body, lantern, flame, coat, hat, scarf, scarfB, load, trunk, lid, tongue, tongueB;
        private final ModelPart[] wheels = new ModelPart[4], sleeve = new ModelPart[2], cuff = new ModelPart[2], flap = new ModelPart[2];

        public Cart(ModelPart root) {
            this.root = root;
            this.body = root.getChild("body");
            this.lantern = this.body.getChild("lantern");
            this.flame = this.lantern.getChild("flame");
            this.coat = this.body.getChild("coat");
            this.hat = this.coat.getChild("hat");
            this.scarf = this.coat.getChild("scarf");
            this.scarfB = this.scarf.getChild("scarf_b");
            this.load = this.body.getChild("load");
            this.trunk = this.body.getChild("trunk");
            this.lid = this.trunk.getChild("trunk_lid");
            this.tongue = this.trunk.getChild("tongue");
            this.tongueB = this.tongue.getChild("tongue_b");
            for (int s = 0; s < 2; s++) {
                this.sleeve[s] = this.coat.getChild(SIDES[s] + "_sleeve");
                this.cuff[s] = this.sleeve[s].getChild(SIDES[s] + "_cuff");
                this.flap[s] = this.coat.getChild(SIDES[s] + "_flap");
            }
            for (int i = 0; i < 4; i++) {
                this.wheels[i] = root.getChild("wheel" + i);
            }
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData top = data.getRoot();
            ModelPartData body = top.addChild("body", ModelPartBuilder.create().uv(50, 25).cuboid(-7.0F, 17.0F, -11.0F, 14.0F, 2.0F, 22.0F).uv(0, 0).cuboid(-8.0F, 18.0F, -12.0F, 16.0F, 1.0F, 24.0F, new Dilation(-0.05F)), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            body.addChild("front_hoop", ModelPartBuilder.create().uv(122, 0).cuboid(-7.0F, -3.0F, -11.0F, 1.0F, 20.0F, 1.0F).uv(122, 0).cuboid(6.0F, -3.0F, -11.0F, 1.0F, 20.0F, 1.0F).uv(122, 104).cuboid(-6.6F, -5.0F, -11.0F, 1.0F, 3.0F, 1.0F, new Dilation(-0.02F)).uv(122, 104).cuboid(5.6F, -5.0F, -11.0F, 1.0F, 3.0F, 1.0F, new Dilation(-0.02F)).uv(104, 107).cuboid(-5.8F, -6.2F, -11.0F, 3.0F, 1.0F, 1.0F, new Dilation(0.04F)).uv(104, 107).cuboid(2.8F, -6.2F, -11.0F, 3.0F, 1.0F, 1.0F, new Dilation(0.04F)).uv(90, 107).cuboid(-3.0F, -7.0F, -11.0F, 6.0F, 1.0F, 1.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            body.addChild("back_hoop", ModelPartBuilder.create().uv(122, 0).cuboid(-7.0F, -3.0F, 10.0F, 1.0F, 20.0F, 1.0F).uv(122, 0).cuboid(6.0F, -3.0F, 10.0F, 1.0F, 20.0F, 1.0F).uv(122, 104).cuboid(-6.6F, -5.0F, 10.0F, 1.0F, 3.0F, 1.0F, new Dilation(-0.02F)).uv(122, 104).cuboid(5.6F, -5.0F, 10.0F, 1.0F, 3.0F, 1.0F, new Dilation(-0.02F)).uv(104, 107).cuboid(-5.8F, -6.2F, 10.0F, 3.0F, 1.0F, 1.0F, new Dilation(0.04F)).uv(104, 107).cuboid(2.8F, -6.2F, 10.0F, 3.0F, 1.0F, 1.0F, new Dilation(0.04F)).uv(90, 107).cuboid(-3.0F, -7.0F, 10.0F, 6.0F, 1.0F, 1.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            body.addChild("ridge", ModelPartBuilder.create().uv(0, 25).cuboid(-0.5F, -7.4F, -12.0F, 1.0F, 1.0F, 24.0F).uv(74, 105).cuboid(-1.0F, -8.0F, -13.0F, 2.0F, 2.0F, 2.0F).uv(74, 105).cuboid(-1.0F, -8.0F, 11.0F, 2.0F, 2.0F, 2.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            body.addChild("rail", ModelPartBuilder.create().uv(50, 49).cuboid(-7.0F, 7.0F, -10.0F, 1.0F, 1.0F, 20.0F, new Dilation(-0.1F)).uv(50, 49).cuboid(6.0F, 7.0F, -10.0F, 1.0F, 1.0F, 20.0F, new Dilation(-0.1F)), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            ModelPartData lantern = body.addChild("lantern", ModelPartBuilder.create().uv(82, 105).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F).uv(32, 101).cuboid(-2.5F, 1.4F, -2.5F, 5.0F, 1.0F, 5.0F).uv(62, 105).cuboid(-1.5F, 0.6F, -1.5F, 3.0F, 1.0F, 3.0F).uv(52, 92).cuboid(-2.0F, 2.4F, -2.0F, 4.0F, 5.0F, 4.0F).uv(102, 101).cuboid(-2.5F, 7.2F, -2.5F, 5.0F, 1.0F, 5.0F), ModelTransform.pivot(0.0F, -6.2F, -12.6F));
            lantern.addChild("flame", ModelPartBuilder.create().uv(0, 105).cuboid(-1.0F, 4.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(118, 107).cuboid(-0.5F, 3.0F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            ModelPartData trunk = body.addChild("trunk", ModelPartBuilder.create().uv(0, 50).cuboid(-5.5F, -6.0F, 0.0F, 11.0F, 6.0F, 9.0F).uv(36, 83).cuboid(-5.0F, -6.2F, 0.5F, 10.0F, 1.0F, 8.0F).uv(92, 64).cuboid(-5.5F, -6.0F, 0.0F, 2.0F, 6.0F, 9.0F, new Dilation(0.12F)).uv(92, 64).cuboid(3.5F, -6.0F, 0.0F, 2.0F, 6.0F, 9.0F, new Dilation(0.12F)), ModelTransform.pivot(0.0F, 17.0F, -10.6F));
            trunk.addChild("low_teeth", ModelPartBuilder.create().uv(32, 107).cuboid(-4.0F, -7.21F, 0.15F, 1.4F, 1.21F, 1.4F).uv(82, 108).cuboid(-3.72F, -8.2F, 0.43F, 0.84F, 0.99F, 0.84F).uv(32, 107).cuboid(-1.6F, -7.21F, 0.15F, 1.4F, 1.21F, 1.4F).uv(82, 108).cuboid(-1.32F, -8.2F, 0.43F, 0.84F, 0.99F, 0.84F).uv(32, 107).cuboid(0.6F, -7.21F, 0.15F, 1.4F, 1.21F, 1.4F).uv(82, 108).cuboid(0.88F, -8.2F, 0.43F, 0.84F, 0.99F, 0.84F).uv(32, 107).cuboid(2.9F, -7.21F, 0.15F, 1.4F, 1.21F, 1.4F).uv(82, 108).cuboid(3.18F, -8.2F, 0.43F, 0.84F, 0.99F, 0.84F).uv(32, 107).cuboid(-5.4F, -7.21F, 2.1F, 1.4F, 1.21F, 1.4F).uv(82, 108).cuboid(-5.12F, -8.2F, 2.38F, 0.84F, 0.99F, 0.84F).uv(32, 107).cuboid(4.0F, -7.21F, 2.1F, 1.4F, 1.21F, 1.4F).uv(82, 108).cuboid(4.28F, -8.2F, 2.38F, 0.84F, 0.99F, 0.84F).uv(32, 107).cuboid(-5.4F, -7.21F, 4.5F, 1.4F, 1.21F, 1.4F).uv(82, 108).cuboid(-5.12F, -8.2F, 4.78F, 0.84F, 0.99F, 0.84F).uv(32, 107).cuboid(4.0F, -7.21F, 4.5F, 1.4F, 1.21F, 1.4F).uv(82, 108).cuboid(4.28F, -8.2F, 4.78F, 0.84F, 0.99F, 0.84F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            ModelPartData trunkLid = trunk.addChild("trunk_lid", ModelPartBuilder.create().uv(0, 65).cuboid(-5.5F, -4.0F, -9.0F, 11.0F, 4.0F, 9.0F).uv(40, 70).cuboid(-5.5F, -4.0F, -9.0F, 2.0F, 4.0F, 9.0F, new Dilation(0.16F)).uv(40, 70).cuboid(3.5F, -4.0F, -9.0F, 2.0F, 4.0F, 9.0F, new Dilation(0.16F)).uv(122, 100).cuboid(-1.0F, -1.6F, -9.6F, 2.0F, 3.0F, 1.0F), ModelTransform.pivot(0.0F, -6.1F, 9.0F));
            trunkLid.addChild("high_teeth", ModelPartBuilder.create().uv(40, 107).cuboid(-5.2F, 0.0F, -8.85F, 1.4F, 1.59F, 1.4F).uv(56, 107).cuboid(-4.92F, 1.59F, -8.57F, 0.84F, 1.31F, 0.84F).uv(40, 107).cuboid(-2.9F, 0.0F, -8.85F, 1.4F, 1.59F, 1.4F).uv(56, 107).cuboid(-2.62F, 1.59F, -8.57F, 0.84F, 1.31F, 0.84F).uv(40, 107).cuboid(-0.5F, 0.0F, -8.85F, 1.4F, 1.59F, 1.4F).uv(56, 107).cuboid(-0.22F, 1.59F, -8.57F, 0.84F, 1.31F, 0.84F).uv(40, 107).cuboid(1.7F, 0.0F, -8.85F, 1.4F, 1.59F, 1.4F).uv(56, 107).cuboid(1.98F, 1.59F, -8.57F, 0.84F, 1.31F, 0.84F).uv(40, 107).cuboid(3.8F, 0.0F, -8.85F, 1.4F, 1.59F, 1.4F).uv(56, 107).cuboid(4.08F, 1.59F, -8.57F, 0.84F, 1.31F, 0.84F).uv(40, 107).cuboid(-5.4F, 0.0F, -6.5F, 1.4F, 1.59F, 1.4F).uv(56, 107).cuboid(-5.12F, 1.59F, -6.22F, 0.84F, 1.31F, 0.84F).uv(40, 107).cuboid(4.0F, 0.0F, -6.5F, 1.4F, 1.59F, 1.4F).uv(56, 107).cuboid(4.28F, 1.59F, -6.22F, 0.84F, 1.31F, 0.84F).uv(40, 107).cuboid(-5.4F, 0.0F, -4.1F, 1.4F, 1.59F, 1.4F).uv(56, 107).cuboid(-5.12F, 1.59F, -3.82F, 0.84F, 1.31F, 0.84F).uv(40, 107).cuboid(4.0F, 0.0F, -4.1F, 1.4F, 1.59F, 1.4F).uv(56, 107).cuboid(4.28F, 1.59F, -3.82F, 0.84F, 1.31F, 0.84F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            ModelPartData tongue = trunk.addChild("tongue", ModelPartBuilder.create().uv(8, 105).cuboid(-1.5F, 0.0F, -0.8F, 3.0F, 4.0F, 1.0F), ModelTransform.of(-1.6F, -6.0F, 0.2F, -0.16F, 0.0F, 0.06F));
            tongue.addChild("tongue_b", ModelPartBuilder.create().uv(16, 105).cuboid(-1.5F, 0.0F, -0.8F, 3.0F, 4.0F, 1.0F), ModelTransform.of(0.0F, 3.8F, 0.0F, 0.12F, 0.0F, 0.0F));
            ModelPartData load = body.addChild("load", ModelPartBuilder.create().uv(92, 49).cuboid(-5.5F, 9.0F, 3.4F, 11.0F, 8.0F, 7.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            load.addChild("case", ModelPartBuilder.create().uv(100, 84).cuboid(-4.5F, -4.0F, -2.5F, 9.0F, 4.0F, 5.0F), ModelTransform.of(0.3F, 9.0F, 6.8F, 0.0F, 0.13F, 0.0F));
            load.addChild("hatbox", ModelPartBuilder.create().uv(72, 89).cuboid(-2.5F, -4.0F, -2.5F, 5.0F, 4.0F, 5.0F).uv(0, 98).cuboid(-3.0F, -4.4F, -3.0F, 6.0F, 1.0F, 6.0F, new Dilation(-0.1F)), ModelTransform.of(-2.2F, 5.0F, 7.0F, 0.0F, -0.25F, 0.0F));
            load.addChild("bag", ModelPartBuilder.create().uv(102, 93).cuboid(-2.0F, -3.0F, -2.5F, 4.0F, 3.0F, 5.0F).uv(24, 105).cuboid(-0.5F, -4.4F, -1.5F, 1.0F, 2.0F, 3.0F), ModelTransform.of(3.2F, 5.0F, 6.6F, 0.0F, 0.5F, 0.0F));
            ModelPartData coat = body.addChild("coat", ModelPartBuilder.create().uv(86, 107).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F).uv(0, 78).cuboid(-4.0F, 1.4F, -2.0F, 8.0F, 7.0F, 4.0F).uv(62, 70).cuboid(-4.5F, 8.2F, -2.5F, 9.0F, 6.0F, 5.0F).uv(68, 98).cuboid(-2.5F, 0.6F, -2.5F, 5.0F, 2.0F, 5.0F), ModelTransform.pivot(0.0F, -6.6F, 0.6F));
            coat.addChild("left_flap", ModelPartBuilder.create().uv(52, 101).cuboid(-4.0F, 0.0F, -2.6F, 4.0F, 5.0F, 1.0F).uv(92, 93).cuboid(-0.6F, 0.0F, -2.0F, 1.0F, 5.0F, 4.0F), ModelTransform.of(4.0F, 13.6F, 0.0F, 0.0F, 0.0F, -0.08F));
            coat.addChild("right_flap", ModelPartBuilder.create().mirrored().uv(52, 101).cuboid(0.0F, 0.0F, -2.6F, 4.0F, 5.0F, 1.0F).uv(92, 93).cuboid(-0.4F, 0.0F, -2.0F, 1.0F, 5.0F, 4.0F), ModelTransform.of(-4.0F, 13.6F, 0.0F, 0.0F, 0.0F, 0.08F));
            coat.addChild("hat", ModelPartBuilder.create().uv(0, 89).cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 1.0F, 8.0F).uv(32, 92).cuboid(-2.5F, -5.0F, -2.5F, 5.0F, 4.0F, 5.0F), ModelTransform.of(0.2F, -0.8F, -0.4F, -0.06F, 0.0F, 0.1F));
            ModelPartData scarf = coat.addChild("scarf", ModelPartBuilder.create().uv(120, 93).cuboid(-1.5F, 0.0F, -0.5F, 3.0F, 6.0F, 1.0F), ModelTransform.of(1.6F, 1.8F, 2.2F, 0.5F, 0.0F, 0.0F));
            scarf.addChild("scarf_b", ModelPartBuilder.create().uv(24, 98).cuboid(-1.5F, 0.0F, -0.5F, 3.0F, 6.0F, 1.0F).uv(122, 108).cuboid(-1.5F, 6.0F, -0.02F, 3.0F, 1.0F, 0.0F, FRONT).uv(122, 108).cuboid(-1.5F, 6.0F, 0.02F, 3.0F, 1.0F, 0.0F, HIND), ModelTransform.of(0.0F, 5.8F, 0.0F, 0.3F, 0.0F, 0.0F));
            ModelPartData leftSleeve = coat.addChild("left_sleeve", ModelPartBuilder.create().uv(114, 74).cuboid(-1.0F, -1.0F, -1.5F, 3.0F, 7.0F, 3.0F), ModelTransform.pivot(4.4F, 2.6F, 0.0F));
            leftSleeve.addChild("left_cuff", ModelPartBuilder.create().uv(24, 78).cuboid(-1.5F, -0.4F, -1.5F, 3.0F, 7.0F, 3.0F, new Dilation(0.1F)).uv(88, 102).cuboid(-1.5F, 5.0F, -1.5F, 3.0F, 2.0F, 3.0F, new Dilation(0.35F)), ModelTransform.pivot(0.5F, 5.6F, 0.0F));
            ModelPartData rightSleeve = coat.addChild("right_sleeve", ModelPartBuilder.create().mirrored().uv(114, 74).cuboid(-2.0F, -1.0F, -1.5F, 3.0F, 7.0F, 3.0F), ModelTransform.pivot(-4.4F, 2.6F, 0.0F));
            rightSleeve.addChild("right_cuff", ModelPartBuilder.create().mirrored().uv(24, 78).cuboid(-1.5F, -0.4F, -1.5F, 3.0F, 7.0F, 3.0F, new Dilation(0.1F)).uv(88, 102).cuboid(-1.5F, 5.0F, -1.5F, 3.0F, 2.0F, 3.0F, new Dilation(0.35F)), ModelTransform.pivot(-0.5F, 5.6F, 0.0F));
            top.addChild("wheel0", ModelPartBuilder.create().uv(90, 79).cuboid(-0.5F, -3.0F, -2.0F, 1.0F, 6.0F, 4.0F).uv(114, 64).cuboid(-0.5F, -2.0F, -3.0F, 1.0F, 4.0F, 6.0F, new Dilation(-0.06F)).uv(48, 107).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new Dilation(-0.1F)), ModelTransform.pivot(-6.0F, 21.0F, -8.0F));
            body.addChild("fork0", ModelPartBuilder.create().uv(112, 107).cuboid(-1.0F, 0.0F, -0.5F, 2.0F, 1.0F, 1.0F, new Dilation(-0.07F)), ModelTransform.pivot(-6.0F, 18.9F, -8.0F));
            top.addChild("wheel1", ModelPartBuilder.create().uv(90, 79).cuboid(-0.5F, -3.0F, -2.0F, 1.0F, 6.0F, 4.0F).uv(114, 64).cuboid(-0.5F, -2.0F, -3.0F, 1.0F, 4.0F, 6.0F, new Dilation(-0.06F)).uv(48, 107).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new Dilation(-0.1F)), ModelTransform.pivot(6.0F, 21.0F, -8.0F));
            body.addChild("fork1", ModelPartBuilder.create().uv(112, 107).cuboid(-1.0F, 0.0F, -0.5F, 2.0F, 1.0F, 1.0F, new Dilation(-0.07F)), ModelTransform.pivot(6.0F, 18.9F, -8.0F));
            top.addChild("wheel2", ModelPartBuilder.create().uv(90, 79).cuboid(-0.5F, -3.0F, -2.0F, 1.0F, 6.0F, 4.0F).uv(114, 64).cuboid(-0.5F, -2.0F, -3.0F, 1.0F, 4.0F, 6.0F, new Dilation(-0.06F)).uv(48, 107).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new Dilation(-0.1F)), ModelTransform.pivot(-6.0F, 21.0F, 8.0F));
            body.addChild("fork2", ModelPartBuilder.create().uv(112, 107).cuboid(-1.0F, 0.0F, -0.5F, 2.0F, 1.0F, 1.0F, new Dilation(-0.07F)), ModelTransform.pivot(-6.0F, 18.9F, 8.0F));
            top.addChild("wheel3", ModelPartBuilder.create().uv(90, 79).cuboid(-0.5F, -3.0F, -2.0F, 1.0F, 6.0F, 4.0F).uv(114, 64).cuboid(-0.5F, -2.0F, -3.0F, 1.0F, 4.0F, 6.0F, new Dilation(-0.06F)).uv(48, 107).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new Dilation(-0.1F)), ModelTransform.pivot(6.0F, 21.0F, 8.0F));
            body.addChild("fork3", ModelPartBuilder.create().uv(112, 107).cuboid(-1.0F, 0.0F, -0.5F, 2.0F, 1.0F, 1.0F, new Dilation(-0.07F)), ModelTransform.pivot(6.0F, 18.9F, 8.0F));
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
            float rattle = Math.min(1.0F, Math.abs(speed)), ahead = Math.max(0.0F, speed), still = MathHelper.sin(age * 0.07F);
            this.body.roll = MathHelper.sin(age * 1.7F) * 0.010F * rattle;
            this.body.pivotY = Math.abs(MathHelper.sin(age * 1.3F)) * -0.30F * rattle;
            this.lantern.pitch = MathHelper.sin(age * 0.42F) * (0.06F + 0.20F * rattle) + speed * 0.28F;
            this.lantern.roll = MathHelper.sin(age * 0.31F + 1.0F) * (0.04F + 0.14F * rattle);
            this.flame.xScale = this.flame.zScale = 1.0F + MathHelper.sin(age * 0.9F) * 0.10F;
            // the trunk breathes while it stands, and snaps while it runs
            float snap = Math.abs(MathHelper.sin(roll * 0.55F));
            this.lid.pitch = -(0.10F + 0.05F * still + ahead * (0.12F + 0.62F * snap));
            this.trunk.pivotY -= ahead * (1.0F - snap) * 0.4F;
            this.tongue.pitch += MathHelper.sin(age * 0.11F) * 0.06F + ahead * (0.45F + MathHelper.sin(age * 0.9F) * 0.25F) - Math.max(0.0F, -speed) * 0.3F;
            this.tongueB.pitch += MathHelper.sin(age * 0.11F - 1.0F) * 0.10F + ahead * MathHelper.sin(age * 0.9F - 1.2F) * 0.40F;
            // nobody is in the coat, but it leans forward, and its sleeves reach for whoever is ahead
            this.coat.pitch = MathHelper.sin(age * 0.23F) * (0.02F + 0.05F * rattle) + still * 0.02F + ahead * 0.30F - Math.max(0.0F, -speed) * 0.14F;
            this.coat.roll = MathHelper.sin(age * 0.17F + 2.0F) * (0.02F + 0.05F * rattle);
            this.hat.pitch += -this.coat.pitch * 0.6F + still * 0.03F;
            this.hat.yaw = MathHelper.sin(age * 0.041F) * 0.30F * (1.0F - rattle);
            this.scarf.pitch += MathHelper.sin(age * 0.21F) * 0.05F + ahead * (0.75F + MathHelper.sin(age * 0.8F) * 0.14F);
            this.scarfB.pitch += MathHelper.sin(age * 0.21F - 0.9F) * 0.08F + ahead * MathHelper.sin(age * 0.8F - 1.1F) * 0.34F;
            for (int s = 0; s < 2; s++) {
                float w = s == LEFT ? 1.0F : -1.0F, grab = MathHelper.sin(age * 0.55F + s * PI);
                this.sleeve[s].pitch = MathHelper.lerp(ahead, MathHelper.sin(age * 0.09F + s * 1.4F) * 0.06F, -1.62F + grab * 0.22F);
                this.sleeve[s].roll = MathHelper.lerp(ahead, -0.10F * w + MathHelper.sin(age * 0.07F + s) * 0.03F, -0.16F * w);
                this.cuff[s].pitch = MathHelper.lerp(ahead, -0.14F, -0.30F - grab * 0.35F);
                this.cuff[s].roll = ahead * 0.22F * w;
                this.flap[s].pitch = -this.coat.pitch * 0.5F + ahead * 0.35F;
            }
            this.load.pivotY = Math.max(0.0F, MathHelper.sin(age * 1.3F - 0.6F)) * -0.35F * rattle;
        }
    }

    // ------------------------------------------------------------------------------------------------ the Liftman

    /** A cap with a peak and two white gloves, and nobody between them. */
    public static final class Liftman extends SinglePartEntityModel<LiftmanEntity> {
        public static final EntityModelLayer LAYER = layer("hotel_liftman");
        private final ModelPart root, cap, jacket, whistle, rightHand, rightFingers, leftHand, leftFingers;
        private final ModelPart[] sleeve = new ModelPart[2], cuff = new ModelPart[2], shoe = new ModelPart[2];
        private final ModelPart[][] finger = new ModelPart[2][4], tip = new ModelPart[2][4];

        public Liftman(ModelPart root) {
            this.root = root;
            this.cap = root.getChild("cap");
            this.jacket = root.getChild("jacket");
            this.whistle = this.jacket.getChild("whistle");
            this.rightHand = root.getChild("right_hand");
            this.rightFingers = this.rightHand.getChild("right_fingers");
            this.leftHand = root.getChild("left_hand");
            this.leftFingers = this.leftHand.getChild("left_fingers");
            for (int s = 0; s < 2; s++) {
                this.sleeve[s] = root.getChild(SIDES[s] + "_sleeve");
                this.cuff[s] = root.getChild(SIDES[s] + "_cuff");
                this.shoe[s] = root.getChild(SIDES[s] + "_shoe");
                for (int i = 0; i < 4; i++) {
                    this.finger[s][i] = (s == LEFT ? this.leftFingers : this.rightFingers).getChild(SIDES[s] + "_finger" + i);
                    this.tip[s][i] = this.finger[s][i].getChild(SIDES[s] + "_tip" + i);
                }
            }
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData top = data.getRoot();
            ModelPartData cap = top.addChild("cap", ModelPartBuilder.create().uv(96, 0).cuboid(-4.0F, -2.0F, -4.0F, 8.0F, 3.0F, 8.0F).uv(56, 0).cuboid(-5.0F, -4.0F, -5.0F, 10.0F, 2.0F, 10.0F, new Dilation(-0.1F)).uv(56, 12).cuboid(-4.0F, -0.4F, -4.0F, 8.0F, 1.0F, 8.0F, new Dilation(0.14F)), ModelTransform.pivot(0.0F, -3.4F, 0.0F));
            cap.addChild("peak", ModelPartBuilder.create().uv(46, 21).cuboid(-3.5F, 0.0F, -3.0F, 7.0F, 1.0F, 3.0F), ModelTransform.of(0.0F, 0.6F, -3.8F, 0.35F, 0.0F, 0.0F));
            cap.addChild("badge", ModelPartBuilder.create().uv(100, 21).cuboid(-1.0F, -3.6F, -5.7F, 2.0F, 2.0F, 1.0F).uv(16, 25).cuboid(-2.0F, -3.1F, -5.35F, 4.0F, 1.0F, 1.0F, new Dilation(-0.2F)), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            ModelPartData jacket = top.addChild("jacket", ModelPartBuilder.create().uv(16, 0).cuboid(-4.5F, 0.0F, -2.5F, 9.0F, 13.0F, 1.0F).uv(36, 0).cuboid(-4.5F, 0.0F, 1.5F, 9.0F, 13.0F, 1.0F).uv(0, 0).cuboid(-4.5F, 0.0F, -1.5F, 1.0F, 13.0F, 3.0F).uv(8, 0).cuboid(3.5F, 0.0F, -1.5F, 1.0F, 13.0F, 3.0F), ModelTransform.pivot(0.0F, 2.2F, 0.0F));
            jacket.addChild("collar", ModelPartBuilder.create().uv(0, 22).cuboid(-2.5F, -1.8F, -2.4F, 5.0F, 2.0F, 1.0F).uv(12, 22).cuboid(-2.5F, -1.8F, 1.4F, 5.0F, 2.0F, 1.0F).uv(88, 12).cuboid(-2.5F, -1.8F, -1.4F, 1.0F, 2.0F, 3.0F, new Dilation(-0.06F)).uv(88, 17).cuboid(1.5F, -1.8F, -1.4F, 1.0F, 2.0F, 3.0F, new Dilation(-0.06F)).uv(0, 16).cuboid(-4.4F, -0.5F, -2.3F, 3.0F, 1.0F, 5.0F, new Dilation(-0.08F)).uv(0, 16).cuboid(1.4F, -0.5F, -2.3F, 3.0F, 1.0F, 5.0F, new Dilation(-0.08F)), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            jacket.addChild("bow", ModelPartBuilder.create().uv(24, 22).cuboid(-3.0F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F).uv(88, 22).cuboid(1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F).uv(26, 25).cuboid(-1.0F, -0.5F, -0.7F, 2.0F, 1.0F, 1.0F), ModelTransform.pivot(0.0F, -0.6F, -3.0F));
            jacket.addChild("buttona0", ModelPartBuilder.create().uv(52, 25).cuboid(0.0F, 0.0F, -0.4F, 1.0F, 1.0F, 1.0F, new Dilation(-0.1F)), ModelTransform.pivot(-2.6F, 2.4F, -2.9F));
            jacket.addChild("buttonb0", ModelPartBuilder.create().uv(52, 25).cuboid(0.0F, 0.0F, -0.4F, 1.0F, 1.0F, 1.0F, new Dilation(-0.1F)), ModelTransform.pivot(1.6F, 2.4F, -2.9F));
            jacket.addChild("buttona1", ModelPartBuilder.create().uv(52, 25).cuboid(0.0F, 0.0F, -0.4F, 1.0F, 1.0F, 1.0F, new Dilation(-0.1F)), ModelTransform.pivot(-2.25F, 5.2F, -2.9F));
            jacket.addChild("buttonb1", ModelPartBuilder.create().uv(52, 25).cuboid(0.0F, 0.0F, -0.4F, 1.0F, 1.0F, 1.0F, new Dilation(-0.1F)), ModelTransform.pivot(1.25F, 5.2F, -2.9F));
            jacket.addChild("buttona2", ModelPartBuilder.create().uv(52, 25).cuboid(0.0F, 0.0F, -0.4F, 1.0F, 1.0F, 1.0F, new Dilation(-0.1F)), ModelTransform.pivot(-1.9F, 8.0F, -2.9F));
            jacket.addChild("buttonb2", ModelPartBuilder.create().uv(52, 25).cuboid(0.0F, 0.0F, -0.4F, 1.0F, 1.0F, 1.0F, new Dilation(-0.1F)), ModelTransform.pivot(0.9F, 8.0F, -2.9F));
            jacket.addChild("buttona3", ModelPartBuilder.create().uv(52, 25).cuboid(0.0F, 0.0F, -0.4F, 1.0F, 1.0F, 1.0F, new Dilation(-0.1F)), ModelTransform.pivot(-1.55F, 10.8F, -2.9F));
            jacket.addChild("buttonb3", ModelPartBuilder.create().uv(52, 25).cuboid(0.0F, 0.0F, -0.4F, 1.0F, 1.0F, 1.0F, new Dilation(-0.1F)), ModelTransform.pivot(0.55F, 10.8F, -2.9F));
            jacket.addChild("left_epaulette", ModelPartBuilder.create().uv(108, 20).cuboid(-2.0F, -0.8F, -2.5F, 4.0F, 1.0F, 5.0F).uv(34, 14).cuboid(1.4F, 0.0F, -2.5F, 1.0F, 2.0F, 5.0F, new Dilation(-0.03F)), ModelTransform.of(4.6F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1F));
            jacket.addChild("right_epaulette", ModelPartBuilder.create().mirrored().uv(108, 20).cuboid(-2.0F, -0.8F, -2.5F, 4.0F, 1.0F, 5.0F).uv(34, 14).cuboid(-2.4F, 0.0F, -2.5F, 1.0F, 2.0F, 5.0F, new Dilation(-0.03F)), ModelTransform.of(-4.6F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1F));
            jacket.addChild("whistle", ModelPartBuilder.create().uv(30, 22).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(-0.2F)).uv(46, 25).cuboid(-1.0F, 1.6F, -0.5F, 2.0F, 1.0F, 1.0F).uv(56, 25).cuboid(-1.0F, 2.4F, -0.5F, 1.0F, 1.0F, 1.0F, new Dilation(-0.05F)), ModelTransform.pivot(-1.6F, 8.8F, -3.2F));
            top.addChild("left_sleeve", ModelPartBuilder.create().uv(96, 11).cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 7.0F, 3.0F), ModelTransform.pivot(6.0F, 3.6F, 0.0F));
            top.addChild("left_cuff", ModelPartBuilder.create().uv(108, 11).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F, new Dilation(-0.08F)).uv(66, 21).cuboid(-1.5F, 4.4F, -1.5F, 3.0F, 1.0F, 3.0F, new Dilation(0.12F)), ModelTransform.pivot(6.0F, 9.4F, 0.0F));
            top.addChild("right_sleeve", ModelPartBuilder.create().mirrored().uv(96, 11).cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 7.0F, 3.0F), ModelTransform.pivot(-6.0F, 3.6F, 0.0F));
            top.addChild("right_cuff", ModelPartBuilder.create().mirrored().uv(108, 11).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F, new Dilation(-0.08F)).uv(66, 21).cuboid(-1.5F, 4.4F, -1.5F, 3.0F, 1.0F, 3.0F, new Dilation(0.12F)), ModelTransform.pivot(-6.0F, 9.4F, 0.0F));
            ModelPartData leftHand = top.addChild("left_hand", ModelPartBuilder.create().uv(46, 14).cuboid(-1.5F, 0.0F, -1.0F, 3.0F, 3.0F, 2.0F).uv(78, 21).cuboid(-1.5F, -1.6F, -1.0F, 3.0F, 2.0F, 2.0F, new Dilation(0.25F)), ModelTransform.pivot(6.5F, 9.0F, -2.0F));
            ModelPartData leftFingers = leftHand.addChild("left_fingers", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 2.8F, 0.0F));
            ModelPartData leftFinger0 = leftFingers.addChild("left_finger0", ModelPartBuilder.create().uv(100, 24).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(-0.05F)), ModelTransform.of(-1.35F, 0.0F, 0.0F, 0.0F, 0.0F, 0.09F));
            leftFinger0.addChild("left_tip0", ModelPartBuilder.create().uv(60, 25).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 1.0F, 1.0F, new Dilation(-0.08F)), ModelTransform.pivot(0.0F, 1.8F, 0.0F));
            ModelPartData leftFinger1 = leftFingers.addChild("left_finger1", ModelPartBuilder.create().uv(104, 24).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(-0.05F)), ModelTransform.of(-0.45F, 0.0F, 0.0F, 0.0F, 0.0F, 0.03F));
            leftFinger1.addChild("left_tip1", ModelPartBuilder.create().uv(0, 25).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(-0.08F)), ModelTransform.pivot(0.0F, 1.8F, 0.0F));
            ModelPartData leftFinger2 = leftFingers.addChild("left_finger2", ModelPartBuilder.create().uv(4, 25).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(-0.05F)), ModelTransform.of(0.45F, 0.0F, 0.0F, 0.0F, 0.0F, -0.03F));
            leftFinger2.addChild("left_tip2", ModelPartBuilder.create().uv(8, 25).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(-0.08F)), ModelTransform.pivot(0.0F, 1.8F, 0.0F));
            ModelPartData leftFinger3 = leftFingers.addChild("left_finger3", ModelPartBuilder.create().uv(12, 25).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(-0.05F)), ModelTransform.of(1.35F, 0.0F, 0.0F, 0.0F, 0.0F, -0.09F));
            leftFinger3.addChild("left_tip3", ModelPartBuilder.create().uv(64, 25).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 1.0F, 1.0F, new Dilation(-0.08F)), ModelTransform.pivot(0.0F, 1.8F, 0.0F));
            leftHand.addChild("left_thumb", ModelPartBuilder.create().uv(96, 21).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-1.5F, 0.4F, -0.3F, -0.2F, 0.0F, 0.55F));
            ModelPartData rightHand = top.addChild("right_hand", ModelPartBuilder.create().mirrored().uv(46, 14).cuboid(-1.5F, 0.0F, -1.0F, 3.0F, 3.0F, 2.0F).uv(78, 21).cuboid(-1.5F, -1.6F, -1.0F, 3.0F, 2.0F, 2.0F, new Dilation(0.25F)), ModelTransform.pivot(-6.5F, 9.0F, -2.0F));
            ModelPartData rightFingers = rightHand.addChild("right_fingers", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 2.8F, 0.0F));
            ModelPartData rightFinger0 = rightFingers.addChild("right_finger0", ModelPartBuilder.create().mirrored().uv(100, 24).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(-0.05F)), ModelTransform.of(1.35F, 0.0F, 0.0F, 0.0F, 0.0F, -0.09F));
            rightFinger0.addChild("right_tip0", ModelPartBuilder.create().mirrored().uv(60, 25).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 1.0F, 1.0F, new Dilation(-0.08F)), ModelTransform.pivot(0.0F, 1.8F, 0.0F));
            ModelPartData rightFinger1 = rightFingers.addChild("right_finger1", ModelPartBuilder.create().mirrored().uv(104, 24).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(-0.05F)), ModelTransform.of(0.45F, 0.0F, 0.0F, 0.0F, 0.0F, -0.03F));
            rightFinger1.addChild("right_tip1", ModelPartBuilder.create().mirrored().uv(0, 25).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(-0.08F)), ModelTransform.pivot(0.0F, 1.8F, 0.0F));
            ModelPartData rightFinger2 = rightFingers.addChild("right_finger2", ModelPartBuilder.create().mirrored().uv(4, 25).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(-0.05F)), ModelTransform.of(-0.45F, 0.0F, 0.0F, 0.0F, 0.0F, 0.03F));
            rightFinger2.addChild("right_tip2", ModelPartBuilder.create().mirrored().uv(8, 25).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(-0.08F)), ModelTransform.pivot(0.0F, 1.8F, 0.0F));
            ModelPartData rightFinger3 = rightFingers.addChild("right_finger3", ModelPartBuilder.create().mirrored().uv(12, 25).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(-0.05F)), ModelTransform.of(-1.35F, 0.0F, 0.0F, 0.0F, 0.0F, 0.09F));
            rightFinger3.addChild("right_tip3", ModelPartBuilder.create().mirrored().uv(64, 25).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 1.0F, 1.0F, new Dilation(-0.08F)), ModelTransform.pivot(0.0F, 1.8F, 0.0F));
            rightHand.addChild("right_thumb", ModelPartBuilder.create().mirrored().uv(96, 21).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(1.5F, 0.4F, -0.3F, -0.2F, 0.0F, -0.55F));
            top.addChild("left_shoe", ModelPartBuilder.create().uv(16, 14).cuboid(-1.5F, 0.0F, -4.0F, 3.0F, 2.0F, 6.0F).uv(34, 21).cuboid(-1.5F, -1.6F, -1.0F, 3.0F, 2.0F, 3.0F, new Dilation(-0.08F)), ModelTransform.pivot(2.4F, 22.2F, 0.0F));
            top.addChild("right_shoe", ModelPartBuilder.create().mirrored().uv(16, 14).cuboid(-1.5F, 0.0F, -4.0F, 3.0F, 2.0F, 6.0F).uv(34, 21).cuboid(-1.5F, -1.6F, -1.0F, 3.0F, 2.0F, 3.0F, new Dilation(-0.08F)), ModelTransform.pivot(-2.4F, 22.2F, 0.0F));
            return TexturedModelData.of(data, 128, 32);
        }

        @Override
        public ModelPart getPart() {
            return this.root;
        }

        @Override
        public void setAngles(LiftmanEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
            this.root.traverse().forEach(ModelPart::resetTransform);
            float k = e == null ? 0.0F : soft(MathHelper.lerp(age - MathHelper.floor(age), e.askedBefore, e.asked)), breath = MathHelper.sin(age * 0.06F);
            turn(this.cap, headPitch * DEG * 0.6F + k * 0.10F, headYaw * DEG, MathHelper.sin(age * 0.021F) * 0.04F);
            this.cap.pivotY += breath * 0.45F;
            // the jacket fills and empties, though there is nothing in it to breathe
            this.jacket.pivotY += MathHelper.sin(age * 0.06F - 0.5F) * 0.25F;
            this.jacket.xScale = 1.0F + breath * 0.012F;
            this.jacket.zScale = 1.0F + breath * 0.03F;
            this.jacket.yaw = headYaw * DEG * 0.18F;
            this.jacket.pitch = k * 0.10F;
            this.whistle.roll = MathHelper.sin(age * 0.09F) * 0.16F;
            // one hand by his side, as on the lever; now and then it goes up and sets the cap straight
            float sets = rise(age % 330.0F - 240.0F, 14.0F, 52.0F, 14.0F) * (1.0F - k);
            this.rightHand.pivotY += breath * 0.45F;
            this.leftHand.pivotY += MathHelper.sin(age * 0.06F + 0.9F) * 0.45F;
            turn(this.rightHand, -0.22F, 0.0F, 0.06F);
            turn(this.leftHand, -0.22F, 0.0F, -0.06F);
            for (int s = 0; s < 2; s++) {
                ModelPart h = s == LEFT ? this.leftHand : this.rightHand;
                h.pivotX *= 1.02F;
                h.pivotY += 6.4F;
                h.pivotZ -= 0.6F;
            }
            this.rightHand.pivotX = MathHelper.lerp(sets, this.rightHand.pivotX, -3.6F);
            this.rightHand.pivotY = MathHelper.lerp(sets, this.rightHand.pivotY, 0.8F);
            this.rightHand.pivotZ = MathHelper.lerp(sets, this.rightHand.pivotZ, -7.6F);
            to(this.rightHand, sets, 0.44F, 0.0F, PI - 0.25F);
            // for a tip the left one is held out, palm up, and the fingers beckon
            this.leftHand.pivotX = MathHelper.lerp(k, this.leftHand.pivotX, 4.0F);
            this.leftHand.pivotY = MathHelper.lerp(k, this.leftHand.pivotY, 8.0F);
            this.leftHand.pivotZ = MathHelper.lerp(k, this.leftHand.pivotZ, -8.6F);
            to(this.leftHand, k, -1.50F, 0.0F, PI);
            for (int i = 0; i < 4; i++) {
                float beckons = k * Math.max(0.0F, MathHelper.sin(age * 0.22F - i * 0.35F)) * 0.75F, idle = 0.06F * MathHelper.sin(age * 0.08F + i * 1.1F);
                this.finger[LEFT][i].pitch = 0.18F + 0.25F * (1.0F - k) + beckons + idle;
                this.tip[LEFT][i].pitch = 0.14F + 0.20F * (1.0F - k) + beckons;
                this.finger[RIGHT][i].pitch = 0.34F + sets * 0.30F - idle;
                this.tip[RIGHT][i].pitch = 0.30F + sets * 0.25F;
            }
            // whatever the hands do, the sleeves come after them
            this.dress(LEFT, this.leftHand);
            this.dress(RIGHT, this.rightHand);
            float tap = age % 210.0F - 120.0F;
            this.shoe[RIGHT].pitch = tap > 0.0F && tap < 40.0F ? -Math.max(0.0F, MathHelper.sin(tap * 0.6F)) * 0.24F : 0.0F;
        }

        /** Lays the two halves of an empty sleeve from the shoulder to the wrist, the elbow outward and down. */
        private void dress(int s, ModelPart hand) {
            float w = s == LEFT ? 1.0F : -1.0F;
            org.joml.Vector3f shoulder = new org.joml.Vector3f(6.0F * w, 3.4F + this.jacket.pivotY - 2.2F, 0.0F);
            // (the wrist of a glove is where the glove begins, whichever way it is held)
            org.joml.Vector3f wrist = new org.joml.Vector3f(0.0F, -1.9F, 0.0F).rotate(new org.joml.Quaternionf().rotationZYX(hand.roll, hand.yaw, hand.pitch)).add(hand.pivotX, hand.pivotY, hand.pivotZ);
            org.joml.Vector3f way = wrist.sub(shoulder, new org.joml.Vector3f());
            float far = MathHelper.clamp(way.length(), 2.0F, 12.4F), up = 6.2F, low = 6.4F;
            way.normalize();
            float along = (far * far + up * up - low * low) / (2.0F * far), aside = MathHelper.sqrt(Math.max(0.0F, up * up - along * along));
            org.joml.Vector3f out = new org.joml.Vector3f(0.75F * w, 0.55F, 0.75F);
            out.sub(way.mul(out.dot(way), new org.joml.Vector3f())).normalize();
            org.joml.Vector3f elbow = way.mul(along, new org.joml.Vector3f()).add(out.mul(aside, new org.joml.Vector3f())).add(shoulder);
            point(this.sleeve[s], shoulder, elbow);
            point(this.cuff[s], elbow, wrist);
        }

        static void point(ModelPart p, org.joml.Vector3f from, org.joml.Vector3f to) {
            org.joml.Vector3f d = to.sub(from, new org.joml.Vector3f()).normalize();
            p.setPivot(from.x, from.y, from.z);
            p.pitch = (float)Math.asin(MathHelper.clamp(d.z, -1.0F, 1.0F));
            p.yaw = 0.0F;
            p.roll = (float)MathHelper.atan2(-d.x, d.y);
        }
    }

    // ------------------------------------------------------------------------------------------------ the Paperer

    /**
     * What tears itself out of the wall: a long back, a head under a folded hat with a mouth cut from side to side, arms that reach across a corridor. He is papered like the
     * wall he comes from; a skin is made for every paper (see HotelRenderers). The wall is where the depth is nothing, and he comes towards the negative.
     */
    public static final class Paperer extends net.minecraft.client.render.entity.model.EntityModel<PapererEntity> {
        public static final EntityModelLayer LAYER = layer("hotel_paperer");
        /** How long the halves of an arm are, in sixteenths. */
        private static final float UPPER = 10.0F, FORE = 12.0F;
        private final ModelPart root, spine, chest, neck, head, jaw, eyes, hole;
        private final ModelPart[] arm = new ModelPart[2], fore = new ModelPart[2], hand = new ModelPart[2], thumb = new ModelPart[2], thumbB = new ModelPart[2], strand = new ModelPart[4], rag = new ModelPart[4], burst = new ModelPart[10], roll = new ModelPart[3];
        private final ModelPart[][] finger = new ModelPart[2][4], mid = new ModelPart[2][4], tip = new ModelPart[2][4], shred = new ModelPart[2][3];
        private final org.joml.Vector3f[][] joints = new org.joml.Vector3f[2][3];
        private org.joml.Vector3f crown = new org.joml.Vector3f(0.0F, 1.2F, 0.0F);

        public Paperer(ModelPart root) {
            super(net.minecraft.client.render.RenderLayer::getEntityCutoutNoCull);
            this.root = root;
            this.spine = root.getChild("spine");
            this.chest = this.spine.getChild("chest");
            this.neck = this.chest.getChild("neck");
            this.head = this.neck.getChild("head");
            this.jaw = this.head.getChild("jaw");
            this.eyes = this.head.getChild("eyes");
            this.hole = root.getChild("hole");
            for (int i = 0; i < 10; i++) {
                this.burst[i] = this.hole.getChild("burst" + i);
            }
            for (int i = 0; i < 4; i++) {
                this.strand[i] = this.head.getChild("strand" + i);
                this.rag[i] = this.chest.getChild("rag" + i);
            }
            for (int i = 0; i < 3; i++) {
                this.roll[i] = this.chest.getChild("roll" + i);
            }
            for (int s = 0; s < 2; s++) {
                this.arm[s] = root.getChild(SIDES[s] + "_arm");
                this.fore[s] = root.getChild(SIDES[s] + "_fore");
                this.hand[s] = root.getChild(SIDES[s] + "_hand");
                this.thumb[s] = this.hand[s].getChild(SIDES[s] + "_thumb");
                this.thumbB[s] = this.thumb[s].getChild(SIDES[s] + "_thumb_b");
                for (int i = 0; i < 4; i++) {
                    this.finger[s][i] = this.hand[s].getChild(SIDES[s] + "_finger" + i);
                    this.mid[s][i] = this.finger[s][i].getChild(SIDES[s] + "_mid" + i);
                    this.tip[s][i] = this.mid[s][i].getChild(SIDES[s] + "_tip" + i);
                }
                this.shred[s][0] = this.arm[s].getChild(SIDES[s] + "_shred0");
                this.shred[s][1] = this.fore[s].getChild(SIDES[s] + "_shred1");
                this.shred[s][2] = this.fore[s].getChild(SIDES[s] + "_shred2");
            }
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData top = data.getRoot();
            ModelPartData spine = top.addChild("spine", ModelPartBuilder.create().uv(80, 31).cuboid(-4.0F, -7.0F, -2.5F, 8.0F, 9.0F, 5.0F).uv(54, 34).cuboid(-3.4F, 1.0F, -2.0F, 7.0F, 8.0F, 4.0F), ModelTransform.pivot(0.0F, 10.0F, 3.0F));
            ModelPartData chest = spine.addChild("chest", ModelPartBuilder.create().uv(80, 16).cuboid(-6.0F, -8.0F, -3.5F, 12.0F, 8.0F, 7.0F).uv(76, 45).cuboid(-7.0F, -10.6F, -3.0F, 14.0F, 4.0F, 6.0F, new Dilation(0.06F)).uv(12, 62).cuboid(-5.0F, -5.0F, -4.2F, 4.0F, 5.0F, 1.0F).uv(116, 53).cuboid(1.0F, -7.0F, -4.2F, 4.0F, 6.0F, 1.0F), ModelTransform.pivot(0.0F, -5.6F, 0.0F));
            ModelPartData neck = chest.addChild("neck", ModelPartBuilder.create().uv(30, 47).cuboid(-1.5F, -4.0F, -1.5F, 3.0F, 5.0F, 3.0F).uv(56, 55).cuboid(-2.5F, -1.6F, -2.4F, 5.0F, 2.0F, 5.0F), ModelTransform.pivot(0.0F, -10.2F, -0.8F));
            ModelPartData head = neck.addChild("head", ModelPartBuilder.create().uv(0, 20).cuboid(-4.0F, -10.0F, -4.0F, 8.0F, 7.0F, 8.0F).uv(76, 55).cuboid(-4.0F, -3.0F, 0.0F, 8.0F, 2.0F, 4.0F).uv(80, 71).cuboid(-4.0F, -10.0F, -5.0F, 8.0F, 2.0F, 1.0F).uv(98, 71).cuboid(-4.0F, -4.8F, -5.0F, 8.0F, 2.0F, 1.0F).uv(72, 62).cuboid(-4.0F, -8.0F, -5.0F, 1.0F, 4.0F, 1.0F, new Dilation(-0.02F)).uv(120, 65).cuboid(3.0F, -8.0F, -5.0F, 1.0F, 4.0F, 1.0F, new Dilation(-0.02F)).uv(120, 60).cuboid(-1.0F, -8.0F, -5.0F, 2.0F, 4.0F, 1.0F, new Dilation(-0.02F)), ModelTransform.pivot(0.0F, -3.4F, -0.4F));
            head.addChild("left_fold", ModelPartBuilder.create().uv(0, 0).cuboid(-1.0F, 0.0F, -5.2F, 1.0F, 9.0F, 10.4F), ModelTransform.of(0.0F, -17.0F, 0.0F, 0.0F, 0.0F, -0.72F));
            head.addChild("right_fold", ModelPartBuilder.create().mirrored().uv(0, 0).cuboid(0.0F, 0.0F, -5.2F, 1.0F, 9.0F, 10.4F), ModelTransform.of(0.0F, -17.0F, 0.0F, 0.0F, 0.0F, 0.72F));
            head.addChild("peak", ModelPartBuilder.create().uv(100, 60).cuboid(-5.0F, -16.6F, -4.92F, 10.0F, 6.0F, 0.0F, FRONT).uv(76, 61).cuboid(-5.0F, -16.6F, 4.88F, 10.0F, 6.0F, 0.0F, FRONT).uv(100, 60).cuboid(-5.0F, -16.6F, -4.88F, 10.0F, 6.0F, 0.0F, HIND).uv(76, 61).cuboid(-5.0F, -16.6F, 4.92F, 10.0F, 6.0F, 0.0F, HIND), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            head.addChild("brim", ModelPartBuilder.create().uv(0, 68).cuboid(-5.8F, -12.0F, -5.7F, 11.6F, 3.0F, 1.0F).uv(26, 68).cuboid(-5.8F, -12.0F, 4.7F, 11.6F, 3.0F, 1.0F).uv(106, 31).cuboid(-5.9F, -11.9F, -4.8F, 1.0F, 3.0F, 9.6F).uv(32, 34).cuboid(4.9F, -11.9F, -4.8F, 1.0F, 3.0F, 9.6F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            head.addChild("left_brow", ModelPartBuilder.create().uv(16, 72).cuboid(-1.9F, -0.9F, -0.5F, 4.0F, 1.0F, 1.0F), ModelTransform.of(2.0F, -8.0F, -5.0F, 0.0F, 0.0F, -0.3F));
            head.addChild("right_brow", ModelPartBuilder.create().mirrored().uv(16, 72).cuboid(-2.1F, -0.9F, -0.5F, 4.0F, 1.0F, 1.0F), ModelTransform.of(-2.0F, -8.0F, -5.0F, 0.0F, 0.0F, 0.3F));
            head.addChild("eyes", ModelPartBuilder.create().uv(26, 72).cuboid(-2.4F, -6.9F, -4.55F, 0.7F, 0.7F, 0.7F).uv(30, 72).cuboid(1.7F, -6.9F, -4.55F, 0.7F, 0.7F, 0.7F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            head.addChild("high_teeth", ModelPartBuilder.create().uv(76, 67).cuboid(-4.0F, -2.8F, -5.0F, 1.2F, 1.32F, 1.2F).uv(116, 71).cuboid(-3.76F, -1.48F, -4.76F, 0.72F, 1.08F, 0.72F).uv(76, 67).cuboid(-2.3F, -2.8F, -5.0F, 1.2F, 1.32F, 1.2F).uv(116, 71).cuboid(-2.06F, -1.48F, -4.76F, 0.72F, 1.08F, 0.72F).uv(76, 67).cuboid(-0.5F, -2.8F, -5.0F, 1.2F, 1.32F, 1.2F).uv(116, 71).cuboid(-0.26F, -1.48F, -4.76F, 0.72F, 1.08F, 0.72F).uv(76, 67).cuboid(1.3F, -2.8F, -5.0F, 1.2F, 1.32F, 1.2F).uv(116, 71).cuboid(1.54F, -1.48F, -4.76F, 0.72F, 1.08F, 0.72F).uv(76, 67).cuboid(2.8F, -2.8F, -5.0F, 1.2F, 1.32F, 1.2F).uv(116, 71).cuboid(3.04F, -1.48F, -4.76F, 0.72F, 1.08F, 0.72F).uv(76, 67).cuboid(-4.0F, -2.8F, -3.2F, 1.2F, 1.32F, 1.2F).uv(116, 71).cuboid(-3.76F, -1.48F, -2.96F, 0.72F, 1.08F, 0.72F).uv(76, 67).cuboid(2.8F, -2.8F, -3.2F, 1.2F, 1.32F, 1.2F).uv(116, 71).cuboid(3.04F, -1.48F, -2.96F, 0.72F, 1.08F, 0.72F).uv(76, 67).cuboid(-4.0F, -2.8F, -1.4F, 1.2F, 1.32F, 1.2F).uv(116, 71).cuboid(-3.76F, -1.48F, -1.16F, 0.72F, 1.08F, 0.72F).uv(76, 67).cuboid(2.8F, -2.8F, -1.4F, 1.2F, 1.32F, 1.2F).uv(116, 71).cuboid(3.04F, -1.48F, -1.16F, 0.72F, 1.08F, 0.72F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            ModelPartData jaw = head.addChild("jaw", ModelPartBuilder.create().uv(0, 47).cuboid(-3.9F, 0.0F, -7.0F, 7.8F, 2.0F, 7.0F).uv(0, 56).cuboid(-3.2F, 2.0F, -6.4F, 6.4F, 1.0F, 5.0F).uv(30, 55).cuboid(-3.5F, -0.2F, -6.4F, 7.0F, 1.0F, 6.0F), ModelTransform.pivot(0.0F, -2.6F, 2.4F));
            jaw.addChild("low_teeth", ModelPartBuilder.create().uv(84, 67).cuboid(-3.2F, -1.1F, -6.9F, 1.2F, 1.1F, 1.2F).uv(34, 72).cuboid(-2.96F, -2.0F, -6.66F, 0.72F, 0.9F, 0.72F).uv(84, 67).cuboid(-1.4F, -1.1F, -6.9F, 1.2F, 1.1F, 1.2F).uv(34, 72).cuboid(-1.16F, -2.0F, -6.66F, 0.72F, 0.9F, 0.72F).uv(84, 67).cuboid(0.4F, -1.1F, -6.9F, 1.2F, 1.1F, 1.2F).uv(34, 72).cuboid(0.64F, -2.0F, -6.66F, 0.72F, 0.9F, 0.72F).uv(84, 67).cuboid(2.1F, -1.1F, -6.9F, 1.2F, 1.1F, 1.2F).uv(34, 72).cuboid(2.34F, -2.0F, -6.66F, 0.72F, 0.9F, 0.72F).uv(84, 67).cuboid(-3.8F, -1.1F, -5.1F, 1.2F, 1.1F, 1.2F).uv(34, 72).cuboid(-3.56F, -2.0F, -4.86F, 0.72F, 0.9F, 0.72F).uv(84, 67).cuboid(2.6F, -1.1F, -5.1F, 1.2F, 1.1F, 1.2F).uv(34, 72).cuboid(2.84F, -2.0F, -4.86F, 0.72F, 0.9F, 0.72F).uv(84, 67).cuboid(-3.8F, -1.1F, -3.3F, 1.2F, 1.1F, 1.2F).uv(34, 72).cuboid(-3.56F, -2.0F, -3.06F, 0.72F, 0.9F, 0.72F).uv(84, 67).cuboid(2.6F, -1.1F, -3.3F, 1.2F, 1.1F, 1.2F).uv(34, 72).cuboid(2.84F, -2.0F, -3.06F, 0.72F, 0.9F, 0.72F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            head.addChild("strand0", ModelPartBuilder.create().uv(0, 72).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(-0.2F)), ModelTransform.pivot(-3.7F, -3.0F, -1.2F));
            head.addChild("strand1", ModelPartBuilder.create().uv(4, 72).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(-0.2F)), ModelTransform.pivot(-1.4F, -3.0F, -3.2F));
            head.addChild("strand2", ModelPartBuilder.create().uv(8, 72).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(-0.2F)), ModelTransform.pivot(1.8F, -3.0F, -3.4F));
            head.addChild("strand3", ModelPartBuilder.create().uv(12, 72).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new Dilation(-0.2F)), ModelTransform.pivot(3.7F, -3.0F, -1.0F));
            chest.addChild("roll0", ModelPartBuilder.create().uv(56, 0).cuboid(-1.5F, -11.0F, -1.5F, 3.0F, 15.0F, 3.0F), ModelTransform.of(-4.2F, -3.0F, 4.6F, -0.1F, 0.0F, -0.2F));
            chest.addChild("roll1", ModelPartBuilder.create().uv(44, 0).cuboid(-1.5F, -13.0F, -1.5F, 3.0F, 17.0F, 3.0F), ModelTransform.of(0.2F, -3.0F, 4.6F, -0.1F, 0.0F, 0.05F));
            chest.addChild("roll2", ModelPartBuilder.create().uv(68, 0).cuboid(-1.5F, -10.0F, -1.5F, 3.0F, 14.0F, 3.0F), ModelTransform.of(4.4F, -3.0F, 4.6F, -0.1F, 0.0F, 0.24F));
            chest.addChild("rag0", ModelPartBuilder.create().uv(60, 18).cuboid(-1.5F, 0.0F, -0.12F, 3.0F, 13.0F, 0.0F, FRONT).uv(60, 18).cuboid(-1.5F, 0.0F, -0.08F, 3.0F, 13.0F, 0.0F, HIND), ModelTransform.pivot(-5.4F, -3.0F, -3.7F));
            chest.addChild("rag1", ModelPartBuilder.create().uv(118, 0).cuboid(-1.5F, 0.0F, -0.12F, 3.0F, 15.0F, 0.0F, FRONT).uv(118, 0).cuboid(-1.5F, 0.0F, -0.08F, 3.0F, 15.0F, 0.0F, HIND), ModelTransform.pivot(-1.6F, -1.0F, -4.4F));
            chest.addChild("rag2", ModelPartBuilder.create().uv(0, 35).cuboid(-1.5F, 0.0F, -0.12F, 3.0F, 12.0F, 0.0F, FRONT).uv(0, 35).cuboid(-1.5F, 0.0F, -0.08F, 3.0F, 12.0F, 0.0F, HIND), ModelTransform.pivot(2.0F, -2.0F, -4.4F));
            chest.addChild("rag3", ModelPartBuilder.create().uv(118, 15).cuboid(-1.5F, 0.0F, -0.12F, 3.0F, 14.0F, 0.0F, FRONT).uv(118, 15).cuboid(-1.5F, 0.0F, -0.08F, 3.0F, 14.0F, 0.0F, HIND), ModelTransform.pivot(5.4F, -4.0F, -3.7F));
            ModelPartData leftArm = top.addChild("left_arm", ModelPartBuilder.create().uv(68, 17).cuboid(-1.5F, -1.6F, -1.5F, 3.0F, 12.0F, 3.0F).uv(54, 46).cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 5.0F, 4.0F), ModelTransform.pivot(7.2F, -4.0F, 0.0F));
            leftArm.addChild("left_shred0", ModelPartBuilder.create().uv(122, 44).cuboid(-1.5F, 0.0F, -0.02F, 3.0F, 8.0F, 0.0F, FRONT).uv(122, 44).cuboid(-1.5F, 0.0F, 0.02F, 3.0F, 8.0F, 0.0F, HIND), ModelTransform.of(0.0F, 1.6F, 1.6F, 0.3F, 0.0F, 0.0F));
            ModelPartData leftFore = top.addChild("left_fore", ModelPartBuilder.create().uv(80, 0).cuboid(-1.5F, -0.6F, -1.5F, 3.0F, 13.0F, 3.0F, new Dilation(-0.12F)).uv(96, 66).cuboid(-1.5F, 9.6F, -1.5F, 3.0F, 2.0F, 3.0F, new Dilation(0.2F)), ModelTransform.pivot(7.2F, 6.0F, 0.0F));
            leftFore.addChild("left_shred1", ModelPartBuilder.create().uv(116, 44).cuboid(-1.5F, 0.0F, -0.02F, 3.0F, 9.0F, 0.0F, FRONT).uv(116, 44).cuboid(-1.5F, 0.0F, 0.02F, 3.0F, 9.0F, 0.0F, HIND), ModelTransform.of(0.0F, 1.0F, 1.5F, 0.34F, 0.0F, 0.1F));
            leftFore.addChild("left_shred2", ModelPartBuilder.create().uv(6, 35).cuboid(-0.02F, 0.0F, -1.5F, 0.0F, 7.0F, 3.0F, ONE).uv(6, 35).cuboid(0.02F, 0.0F, -1.5F, 0.0F, 7.0F, 3.0F, OTHER), ModelTransform.of(1.4F, 4.0F, 0.0F, 0.0F, 0.0F, -0.3F));
            ModelPartData leftHand = top.addChild("left_hand", ModelPartBuilder.create().uv(0, 62).cuboid(-2.0F, -0.4F, -1.0F, 4.0F, 4.0F, 2.0F), ModelTransform.pivot(7.2F, 18.0F, 0.0F));
            ModelPartData leftFinger0 = leftHand.addChild("left_finger0", ModelPartBuilder.create().uv(92, 67).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-1.65F, 3.4F, 0.0F, 0.0F, 0.0F, 0.135F));
            ModelPartData leftMid0 = leftFinger0.addChild("left_mid0", ModelPartBuilder.create().uv(52, 68).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.05F)), ModelTransform.pivot(0.0F, 2.8F, 0.0F));
            leftMid0.addChild("left_tip0", ModelPartBuilder.create().uv(56, 68).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.12F)), ModelTransform.pivot(0.0F, 2.8F, 0.0F));
            ModelPartData leftFinger1 = leftHand.addChild("left_finger1", ModelPartBuilder.create().uv(124, 65).cuboid(-0.5F, 0.0F, -0.44F, 1.0F, 4.0F, 1.0F), ModelTransform.of(-0.55F, 3.4F, 0.0F, 0.0F, 0.0F, 0.045F));
            ModelPartData leftMid1 = leftFinger1.addChild("left_mid1", ModelPartBuilder.create().uv(108, 66).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new Dilation(-0.05F)), ModelTransform.pivot(0.0F, 3.8F, 0.0F));
            leftMid1.addChild("left_tip1", ModelPartBuilder.create().uv(60, 68).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.12F)), ModelTransform.pivot(0.0F, 3.8F, 0.0F));
            ModelPartData leftFinger2 = leftHand.addChild("left_finger2", ModelPartBuilder.create().uv(112, 66).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(0.55F, 3.4F, 0.0F, 0.0F, 0.0F, -0.045F));
            ModelPartData leftMid2 = leftFinger2.addChild("left_mid2", ModelPartBuilder.create().uv(116, 66).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new Dilation(-0.05F)), ModelTransform.pivot(0.0F, 3.8F, 0.0F));
            leftMid2.addChild("left_tip2", ModelPartBuilder.create().uv(64, 68).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.12F)), ModelTransform.pivot(0.0F, 3.8F, 0.0F));
            ModelPartData leftFinger3 = leftHand.addChild("left_finger3", ModelPartBuilder.create().uv(68, 68).cuboid(-0.5F, 0.0F, -0.44F, 1.0F, 3.0F, 1.0F), ModelTransform.of(1.65F, 3.4F, 0.0F, 0.0F, 0.0F, -0.135F));
            ModelPartData leftMid3 = leftFinger3.addChild("left_mid3", ModelPartBuilder.create().uv(120, 70).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.05F)), ModelTransform.pivot(0.0F, 2.8F, 0.0F));
            leftMid3.addChild("left_tip3", ModelPartBuilder.create().uv(124, 70).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.12F)), ModelTransform.pivot(0.0F, 2.8F, 0.0F));
            ModelPartData leftThumb = leftHand.addChild("left_thumb", ModelPartBuilder.create().uv(72, 67).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(-1.8F, 0.6F, -0.4F, -0.2F, 0.0F, 0.7F));
            leftThumb.addChild("left_thumb_b", ModelPartBuilder.create().uv(76, 71).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.08F)), ModelTransform.pivot(0.0F, 3.8F, 0.0F));
            ModelPartData rightArm = top.addChild("right_arm", ModelPartBuilder.create().mirrored().uv(68, 17).cuboid(-1.5F, -1.6F, -1.5F, 3.0F, 12.0F, 3.0F).uv(54, 46).cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 5.0F, 4.0F), ModelTransform.pivot(-7.2F, -4.0F, 0.0F));
            rightArm.addChild("right_shred0", ModelPartBuilder.create().mirrored().uv(122, 44).cuboid(-1.5F, 0.0F, -0.02F, 3.0F, 8.0F, 0.0F, FRONT).uv(122, 44).cuboid(-1.5F, 0.0F, 0.02F, 3.0F, 8.0F, 0.0F, HIND), ModelTransform.of(0.0F, 1.6F, 1.6F, 0.3F, 0.0F, 0.0F));
            ModelPartData rightFore = top.addChild("right_fore", ModelPartBuilder.create().mirrored().uv(80, 0).cuboid(-1.5F, -0.6F, -1.5F, 3.0F, 13.0F, 3.0F, new Dilation(-0.12F)).uv(96, 66).cuboid(-1.5F, 9.6F, -1.5F, 3.0F, 2.0F, 3.0F, new Dilation(0.2F)), ModelTransform.pivot(-7.2F, 6.0F, 0.0F));
            rightFore.addChild("right_shred1", ModelPartBuilder.create().mirrored().uv(116, 44).cuboid(-1.5F, 0.0F, -0.02F, 3.0F, 9.0F, 0.0F, FRONT).uv(116, 44).cuboid(-1.5F, 0.0F, 0.02F, 3.0F, 9.0F, 0.0F, HIND), ModelTransform.of(0.0F, 1.0F, 1.5F, 0.34F, 0.0F, -0.1F));
            rightFore.addChild("right_shred2", ModelPartBuilder.create().mirrored().uv(6, 35).cuboid(0.02F, 0.0F, -1.5F, 0.0F, 7.0F, 3.0F, ONE).uv(6, 35).cuboid(-0.02F, 0.0F, -1.5F, 0.0F, 7.0F, 3.0F, OTHER), ModelTransform.of(-1.4F, 4.0F, 0.0F, 0.0F, 0.0F, 0.3F));
            ModelPartData rightHand = top.addChild("right_hand", ModelPartBuilder.create().mirrored().uv(0, 62).cuboid(-2.0F, -0.4F, -1.0F, 4.0F, 4.0F, 2.0F), ModelTransform.pivot(-7.2F, 18.0F, 0.0F));
            ModelPartData rightFinger0 = rightHand.addChild("right_finger0", ModelPartBuilder.create().mirrored().uv(92, 67).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(1.65F, 3.4F, 0.0F, 0.0F, 0.0F, -0.135F));
            ModelPartData rightMid0 = rightFinger0.addChild("right_mid0", ModelPartBuilder.create().mirrored().uv(52, 68).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.05F)), ModelTransform.pivot(0.0F, 2.8F, 0.0F));
            rightMid0.addChild("right_tip0", ModelPartBuilder.create().mirrored().uv(56, 68).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.12F)), ModelTransform.pivot(0.0F, 2.8F, 0.0F));
            ModelPartData rightFinger1 = rightHand.addChild("right_finger1", ModelPartBuilder.create().mirrored().uv(124, 65).cuboid(-0.5F, 0.0F, -0.44F, 1.0F, 4.0F, 1.0F), ModelTransform.of(0.55F, 3.4F, 0.0F, 0.0F, 0.0F, -0.045F));
            ModelPartData rightMid1 = rightFinger1.addChild("right_mid1", ModelPartBuilder.create().mirrored().uv(108, 66).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new Dilation(-0.05F)), ModelTransform.pivot(0.0F, 3.8F, 0.0F));
            rightMid1.addChild("right_tip1", ModelPartBuilder.create().mirrored().uv(60, 68).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.12F)), ModelTransform.pivot(0.0F, 3.8F, 0.0F));
            ModelPartData rightFinger2 = rightHand.addChild("right_finger2", ModelPartBuilder.create().mirrored().uv(112, 66).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(-0.55F, 3.4F, 0.0F, 0.0F, 0.0F, 0.045F));
            ModelPartData rightMid2 = rightFinger2.addChild("right_mid2", ModelPartBuilder.create().mirrored().uv(116, 66).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new Dilation(-0.05F)), ModelTransform.pivot(0.0F, 3.8F, 0.0F));
            rightMid2.addChild("right_tip2", ModelPartBuilder.create().mirrored().uv(64, 68).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.12F)), ModelTransform.pivot(0.0F, 3.8F, 0.0F));
            ModelPartData rightFinger3 = rightHand.addChild("right_finger3", ModelPartBuilder.create().mirrored().uv(68, 68).cuboid(-0.5F, 0.0F, -0.44F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-1.65F, 3.4F, 0.0F, 0.0F, 0.0F, 0.135F));
            ModelPartData rightMid3 = rightFinger3.addChild("right_mid3", ModelPartBuilder.create().mirrored().uv(120, 70).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.05F)), ModelTransform.pivot(0.0F, 2.8F, 0.0F));
            rightMid3.addChild("right_tip3", ModelPartBuilder.create().mirrored().uv(124, 70).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.12F)), ModelTransform.pivot(0.0F, 2.8F, 0.0F));
            ModelPartData rightThumb = rightHand.addChild("right_thumb", ModelPartBuilder.create().mirrored().uv(72, 67).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(1.8F, 0.6F, -0.4F, -0.2F, 0.0F, -0.7F));
            rightThumb.addChild("right_thumb_b", ModelPartBuilder.create().mirrored().uv(76, 71).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.08F)), ModelTransform.pivot(0.0F, 3.8F, 0.0F));
            ModelPartData hole = top.addChild("hole", ModelPartBuilder.create().uv(32, 20).cuboid(-7.0F, -7.0F, -0.02F, 14.0F, 14.0F, 0.0F, FRONT).uv(24, 0).cuboid(-5.0F, -10.0F, -0.01F, 10.0F, 20.0F, 0.0F, FRONT).uv(32, 20).cuboid(-7.0F, -7.0F, 0.02F, 14.0F, 14.0F, 0.0F, HIND).uv(24, 0).cuboid(-5.0F, -10.0F, 0.03F, 10.0F, 20.0F, 0.0F, HIND), ModelTransform.pivot(0.0F, 6.4F, -0.12F));
            hole.addChild("burst0", ModelPartBuilder.create().uv(22, 62).cuboid(-2.5F, 0.0F, -0.02F, 5.0F, 6.0F, 0.0F, FRONT).uv(22, 62).cuboid(-2.5F, 0.0F, 0.02F, 5.0F, 6.0F, 0.0F, HIND), ModelTransform.of(2.101F, -8.94F, -0.06F, -0.02F, 0.0F, 0.3142F));
            hole.addChild("burst1", ModelPartBuilder.create().uv(32, 62).cuboid(-2.5F, 0.0F, -0.02F, 5.0F, 6.0F, 0.0F, FRONT).uv(32, 62).cuboid(-2.5F, 0.0F, 0.02F, 5.0F, 6.0F, 0.0F, HIND), ModelTransform.of(5.501F, -5.525F, -0.08F, -0.02F, 0.0F, 0.9425F));
            hole.addChild("burst2", ModelPartBuilder.create().uv(42, 62).cuboid(-2.5F, 0.0F, -0.02F, 5.0F, 6.0F, 0.0F, FRONT).uv(42, 62).cuboid(-2.5F, 0.0F, 0.02F, 5.0F, 6.0F, 0.0F, HIND), ModelTransform.of(6.8F, -0.0F, -0.1F, -0.02F, 0.0F, 1.5708F));
            hole.addChild("burst3", ModelPartBuilder.create().uv(52, 62).cuboid(-2.5F, 0.0F, -0.02F, 5.0F, 6.0F, 0.0F, FRONT).uv(52, 62).cuboid(-2.5F, 0.0F, 0.02F, 5.0F, 6.0F, 0.0F, HIND), ModelTransform.of(5.501F, 5.525F, -0.12F, -0.02F, 0.0F, 2.1991F));
            hole.addChild("burst4", ModelPartBuilder.create().uv(62, 62).cuboid(-2.5F, 0.0F, -0.02F, 5.0F, 6.0F, 0.0F, FRONT).uv(62, 62).cuboid(-2.5F, 0.0F, 0.02F, 5.0F, 6.0F, 0.0F, HIND), ModelTransform.of(2.101F, 8.94F, -0.14F, -0.02F, 0.0F, 2.8274F));
            hole.addChild("burst5", ModelPartBuilder.create().uv(22, 62).cuboid(-2.5F, 0.0F, -0.02F, 5.0F, 6.0F, 0.0F, FRONT).uv(22, 62).cuboid(-2.5F, 0.0F, 0.02F, 5.0F, 6.0F, 0.0F, HIND), ModelTransform.of(-2.101F, 8.94F, -0.16F, -0.02F, 0.0F, -2.8274F));
            hole.addChild("burst6", ModelPartBuilder.create().uv(32, 62).cuboid(-2.5F, 0.0F, -0.02F, 5.0F, 6.0F, 0.0F, FRONT).uv(32, 62).cuboid(-2.5F, 0.0F, 0.02F, 5.0F, 6.0F, 0.0F, HIND), ModelTransform.of(-5.501F, 5.525F, -0.18F, -0.02F, 0.0F, -2.1991F));
            hole.addChild("burst7", ModelPartBuilder.create().uv(42, 62).cuboid(-2.5F, 0.0F, -0.02F, 5.0F, 6.0F, 0.0F, FRONT).uv(42, 62).cuboid(-2.5F, 0.0F, 0.02F, 5.0F, 6.0F, 0.0F, HIND), ModelTransform.of(-6.8F, 0.0F, -0.2F, -0.02F, 0.0F, -1.5708F));
            hole.addChild("burst8", ModelPartBuilder.create().uv(52, 62).cuboid(-2.5F, 0.0F, -0.02F, 5.0F, 6.0F, 0.0F, FRONT).uv(52, 62).cuboid(-2.5F, 0.0F, 0.02F, 5.0F, 6.0F, 0.0F, HIND), ModelTransform.of(-5.501F, -5.525F, -0.22F, -0.02F, 0.0F, -0.9425F));
            hole.addChild("burst9", ModelPartBuilder.create().uv(62, 62).cuboid(-2.5F, 0.0F, -0.02F, 5.0F, 6.0F, 0.0F, FRONT).uv(62, 62).cuboid(-2.5F, 0.0F, 0.02F, 5.0F, 6.0F, 0.0F, HIND), ModelTransform.of(-2.101F, -8.94F, -0.24F, -0.02F, 0.0F, -0.3142F));
            return TexturedModelData.of(data, 128, 128);
        }

        /**
         * @param out  how far he is out of the wall, 0 to 1
         * @param grip how far his arms are shut round somebody, 0 to 1
         * @param low  how much lower than he the one stands whom he is after, in blocks
         * @param go   how he leans into his way along the wall, -1 to 1
         * @param sulks whether he has just lost somebody, and has gone in altogether
         */
        public void pose(float t, float held, float out, float grip, float low, float go, boolean holds, boolean sulks) {
            this.root.traverse().forEach(ModelPart::resetTransform);
            float breath = MathHelper.sin(t * 0.06F), k = soft(out), shake = holds ? MathHelper.sin(t * 1.35F) : 0.0F;
            // in the wall he is no higher than two rolls of paper; out of it he straightens, and bends over whoever is there
            this.spine.pivotY += MathHelper.lerp(k, 18.0F, 4.0F);
            // (whoever has lost somebody draws his face in after him)
            this.spine.pivotZ += MathHelper.lerp(k, sulks ? 6.0F : 1.2F, 0.0F);
            this.spine.pitch = k * (0.42F + grip * 0.10F) + breath * 0.02F * k;
            this.spine.roll = go * -0.05F * (1.0F - k) + MathHelper.sin(t * 0.13F) * 0.03F * k;
            this.chest.pitch = k * (0.16F + grip * 0.10F);
            this.chest.yaw = MathHelper.sin(t * 0.09F) * 0.05F * k + shake * 0.02F;
            this.neck.pitch = k * (0.10F + grip * 0.16F);
            this.head.pitch = k * (-0.40F + grip * 0.16F - low * 0.12F) + breath * 0.02F;
            this.head.roll = MathHelper.sin(t * 0.06F) * 0.05F * (1.0F - k) + MathHelper.sin(t * 0.17F) * 0.10F * k + shake * 0.05F;
            this.head.yaw = go * 0.10F * (1.0F - k) + MathHelper.sin(t * 0.045F) * 0.10F * (1.0F - grip);
            this.head.pivotX += MathHelper.sin(t * 0.06F) * 0.7F * (1.0F - k) + go * 1.1F * (1.0F - k);
            // a mouth that hangs, and then does not end
            float gape = 0.05F + 0.04F * breath + k * (0.62F + 0.10F * MathHelper.sin(t * 0.5F)) + grip * (0.22F + 0.10F * shake);
            this.jaw.pitch = gape;
            this.eyes.pivotX = go * 0.45F + MathHelper.sin(t * 0.05F) * 0.35F * (1.0F - k);
            this.eyes.pivotY = k * 0.35F;
            for (int i = 0; i < 4; i++) {
                // threads of paste between the jaws
                this.strand[i].yScale = 0.5F + gape * (i % 3 == 0 ? 1.6F : 3.1F);
                this.strand[i].roll = MathHelper.sin(t * 0.3F + i) * 0.05F;
                this.rag[i].pitch = -this.spine.pitch - this.chest.pitch + MathHelper.sin(t * 0.13F + i * 1.3F) * 0.07F + k * 0.03F;
                this.rag[i].roll = MathHelper.sin(t * 0.10F + i * 0.8F) * 0.06F;
            }
            for (int i = 0; i < 3; i++) {
                this.roll[i].roll += MathHelper.sin(t * 0.09F + i) * 0.02F * k;
            }
            // the paper of the wall opens round him like a letter
            this.hole.visible = k > 0.03F;
            float wide = soft(k * 1.6F);
            this.hole.xScale = 0.25F + 0.75F * wide;
            this.hole.yScale = 0.25F + 0.75F * wide;
            for (int i = 0; i < 10; i++) {
                this.burst[i].pitch = this.burst[i].getDefaultTransform().pitch - wide * (1.95F + 0.25F * MathHelper.sin(i * 2.3F)) + MathHelper.sin(t * 0.2F + i) * 0.05F * wide;
            }
            // the arms: on the wall they feel their way along it; before it they go for whoever is there
            org.joml.Matrix4f body = new org.joml.Matrix4f();
            MatrixStack m = new MatrixStack();
            this.spine.rotate(m);
            this.chest.rotate(m);
            body.set(m.peek().getPositionMatrix());
            this.crown = onWall(body.transformPosition(new org.joml.Vector3f(this.head.pivotX / 16.0F, -17.0F / 16.0F, 0.0F)).mul(16.0F));
            for (int s = 0; s < 2; s++) {
                float w = s == LEFT ? 1.0F : -1.0F;
                org.joml.Vector3f shoulder = body.transformPosition(new org.joml.Vector3f(7.2F * w / 16.0F, -8.4F / 16.0F, -0.6F / 16.0F)).mul(16.0F);
                // in the wall: one hand ahead of the other
                float ahead = 10.4F + w * go * 2.6F, up = 24.0F - (22.0F + MathHelper.sin(t * 0.09F + w) * 1.9F + w * go * 0.8F);
                org.joml.Vector3f wrist = new org.joml.Vector3f(w * ahead, up, sulks ? 3.0F : -0.9F);
                float sway = MathHelper.sin(t * 0.21F + w * 1.3F);
                org.joml.Vector3f reach = new org.joml.Vector3f(w * MathHelper.lerp(grip, 6.6F, 3.4F), 24.0F - 16.0F * (low + MathHelper.lerp(grip, 1.36F + sway * 0.06F, 1.10F + w * 0.06F)) - shake * 0.4F, MathHelper.lerp(grip, -14.5F - sway * 1.1F, -12.4F));
                wrist.lerp(reach, k);
                org.joml.Vector3f way = wrist.sub(shoulder, new org.joml.Vector3f());
                float far = MathHelper.clamp(way.length(), 4.0F, UPPER + FORE - 0.3F);
                way.normalize();
                wrist = way.mul(far, new org.joml.Vector3f()).add(shoulder);
                float along = (far * far + UPPER * UPPER - FORE * FORE) / (2.0F * far), aside = MathHelper.sqrt(Math.max(0.0F, UPPER * UPPER - along * along));
                // (the elbow: down along the wall, outward and up before it)
                org.joml.Vector3f out3 = new org.joml.Vector3f(w * MathHelper.lerp(k, 0.35F, 0.95F), MathHelper.lerp(k, 0.9F, 0.15F), MathHelper.lerp(k, 0.12F, 0.10F));
                out3.sub(way.mul(out3.dot(way), new org.joml.Vector3f())).normalize();
                org.joml.Vector3f elbow = way.mul(along, new org.joml.Vector3f()).add(out3.mul(aside, new org.joml.Vector3f())).add(shoulder);
                point(this.arm[s], shoulder, elbow);
                point(this.fore[s], elbow, wrist);
                this.hand[s].setPivot(wrist.x, wrist.y, wrist.z);
                this.joints[s][0] = onWall(shoulder);
                this.joints[s][1] = onWall(elbow);
                this.joints[s][2] = onWall(wrist);
                // flat on the paper with the fingers up and out; before it, stretched; round somebody, across their chest
                this.hand[s].pitch = MathHelper.lerp(grip, MathHelper.lerp(k, 0.0F, -1.42F), -0.35F);
                this.hand[s].yaw = MathHelper.lerp(grip, k * 0.15F * w, 0.0F);
                this.hand[s].roll = MathHelper.lerp(grip, MathHelper.lerp(k, w * (-2.45F + go * w * 0.25F), w * -0.10F), w * 1.62F);
                for (int i = 0; i < 4; i++) {
                    float walk = Math.max(0.0F, MathHelper.sin(t * 0.34F + i * 1.1F + s * 2.0F)), claw = k * (0.16F + 0.16F * MathHelper.sin(t * 0.55F + i * 0.8F + s)) + grip * 0.55F;
                    // on the wall they walk, one after another, lifted off the paper and set down again
                    this.finger[s][i].pitch = MathHelper.lerp(k, -walk * 0.42F, claw);
                    this.mid[s][i].pitch = MathHelper.lerp(k, walk * 0.75F, claw * 1.2F + 0.12F);
                    this.tip[s][i].pitch = MathHelper.lerp(k, walk * 0.35F, claw * 1.1F + 0.10F);
                    this.finger[s][i].roll *= 1.0F + k * 0.6F - grip * 0.9F;
                }
                this.thumb[s].pitch += -k * 0.25F + grip * 0.35F;
                this.thumbB[s].pitch = k * 0.30F + grip * 0.35F;
                for (int i = 0; i < 3; i++) {
                    this.shred[s][i].pitch += MathHelper.sin(t * 0.17F + i * 1.7F + s) * 0.10F;
                    this.shred[s][i].visible = k > 0.05F;
                }
            }
        }

        private static org.joml.Vector3f onWall(org.joml.Vector3f v) {
            return new org.joml.Vector3f(v.x / 16.0F, 1.5F - v.y / 16.0F, 0.0F);
        }

        /** Where a joint of an arm has come to on the wall, in blocks from the middle of its foot: 0 the shoulder, 1 the elbow, 2 the wrist. */
        org.joml.Vector3f joint(int s, int which) {
            return this.joints[s][which];
        }

        /** Where the head is on the wall. */
        org.joml.Vector3f headAt() {
            return this.crown;
        }

        private static void point(ModelPart p, org.joml.Vector3f from, org.joml.Vector3f to) {
            Liftman.point(p, from, to);
        }

        @Override
        public void setAngles(PapererEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
            this.pose(age, 40.0F, limbDistance, limbAngle, headPitch / 16.0F, headYaw, limbAngle > 0.5F, false);
        }

        @Override
        public void render(MatrixStack m, net.minecraft.client.render.VertexConsumer buf, int light, int overlay, float r, float g, float b, float a) {
            this.root.render(m, buf, light, overlay, r, g, b, a);
        }

        ModelPart root() {
            return this.root;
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
            head.addChild("jaw", ModelPartBuilder.create().uv(36, 18).cuboid(-1.0F, 0.0F, -2.0F, 2.0F, 1.0F, 2.0F, HAIR), ModelTransform.pivot(0.0F, 0.0F, -2.4F));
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
