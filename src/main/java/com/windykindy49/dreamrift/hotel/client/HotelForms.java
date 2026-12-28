package com.windykindy49.dreamrift.hotel.client;

import java.util.Set;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.util.math.Direction;

/** Written by tools/hotel_forms.py, which draws the skins as well: the forms of whoever serves in the hotel, or walks there. Not to be edited by hand. */
final class HotelForms {
    private static final Set<Direction> FORE = Set.of(Direction.NORTH);
    private static final Set<Direction> HIND = Set.of(Direction.SOUTH);

    private HotelForms() {
    }

    static TexturedModelData matron() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_root = root.addChild("root", ModelPartBuilder.create(), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        ModelPartData p_skirt = p_root.addChild("skirt", ModelPartBuilder.create().uv(0, 0).cuboid(-5F, -1F, -4F, 10.0F, 6.0F, 8.0F).uv(36, 0).cuboid(-6F, 4F, -5F, 12.0F, 16.0F, 10.0F), ModelTransform.of(0F, -20F, 0F, 0F, 0F, 0F));
        p_skirt.addChild("train", ModelPartBuilder.create().uv(80, 0).cuboid(-6F, 0F, 0F, 12.0F, 17.0F, 1.0F), ModelTransform.of(0F, 3F, 4F, 0.174533F, 0F, 0F));
        p_skirt.addChild("apron", ModelPartBuilder.create().uv(106, 0).cuboid(-4F, 0F, -1F, 8.0F, 13.0F, 1.0F), ModelTransform.of(0F, 1F, -4F, -0.10472F, 0F, 0F));
        p_skirt.addChild("keys", ModelPartBuilder.create().uv(0, 14).cuboid(-3F, 0F, -0.02F, 6.0F, 9.0F, 0.0F, FORE).cuboid(-3F, 0F, 0.02F, 6.0F, 9.0F, 0.0F, HIND), ModelTransform.of(7F, 3F, -1F, 0F, 1.5708F, 0F));
        ModelPartData p_torso = p_root.addChild("torso", ModelPartBuilder.create().uv(80, 18).cuboid(-4F, -13F, -3F, 8.0F, 13.0F, 6.0F).uv(0, 26).cuboid(-6F, -14F, -4F, 12.0F, 11.0F, 8.0F), ModelTransform.of(0F, -20F, 0F, 0.191986F, 0F, 0F));
        ModelPartData p_neck = p_torso.addChild("neck", ModelPartBuilder.create().uv(12, 14).cuboid(-2F, -4F, -2F, 4.0F, 5.0F, 4.0F), ModelTransform.of(0F, -13F, -1F, 0.418879F, 0F, 0F));
        ModelPartData p_head = p_neck.addChild("head", ModelPartBuilder.create().uv(40, 26).cuboid(-5F, -12F, -4F, 10.0F, 12.0F, 8.0F).uv(76, 37).cuboid(-6F, 0F, -5F, 12.0F, 3.0F, 10.0F), ModelTransform.of(0F, -4F, 0F, -0.610865F, 0F, 0F));
        p_head.addChild("gasp", ModelPartBuilder.create().uv(108, 14).cuboid(-2F, -6F, -5F, 4.0F, 4.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_head.addChild("left_corner", ModelPartBuilder.create().uv(108, 19).cuboid(-1F, -6F, -2F, 3.0F, 7.0F, 4.0F), ModelTransform.of(4F, -11F, 0F, 0F, 0F, 2.05949F));
        ModelPartData p_left_arm = p_torso.addChild("left_arm", ModelPartBuilder.create().uv(0, 45).cuboid(-2F, -1F, -3F, 5.0F, 13.0F, 5.0F), ModelTransform.of(6F, -12F, 0F, -0.296706F, 0F, -0.15708F));
        ModelPartData p_left_fore = p_left_arm.addChild("left_fore", ModelPartBuilder.create().uv(20, 45).cuboid(-1F, 0F, -2F, 3.0F, 12.0F, 3.0F), ModelTransform.of(0F, 11F, 0F, -0.628319F, 0F, 0.0523599F));
        ModelPartData p_left_hand = p_left_fore.addChild("left_hand", ModelPartBuilder.create().uv(108, 30).cuboid(-2F, 0F, -2F, 4.0F, 4.0F, 3.0F), ModelTransform.of(0F, 12F, 0F, 0.296706F, 0F, 0F));
        p_left_hand.addChild("left_finger0", ModelPartBuilder.create().uv(124, 0).cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-1.5F, 4F, -0.5F, 0.122173F, 0F, 0F));
        p_left_hand.addChild("left_finger1", ModelPartBuilder.create().uv(124, 0).cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(0F, 4F, -0.5F, 0.122173F, 0F, 0F));
        p_left_hand.addChild("left_finger2", ModelPartBuilder.create().uv(124, 0).cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(1.5F, 4F, -0.5F, 0.122173F, 0F, 0F));
        p_head.addChild("right_corner", ModelPartBuilder.create().uv(108, 19).mirrored().cuboid(-2F, -6F, -2F, 3.0F, 7.0F, 4.0F).mirrored(false), ModelTransform.of(-4F, -11F, 0F, 0F, 0F, -2.05949F));
        ModelPartData p_right_arm = p_torso.addChild("right_arm", ModelPartBuilder.create().uv(0, 45).mirrored().cuboid(-3F, -1F, -3F, 5.0F, 13.0F, 5.0F).mirrored(false), ModelTransform.of(-6F, -12F, 0F, -0.296706F, 0F, 0.15708F));
        ModelPartData p_right_fore = p_right_arm.addChild("right_fore", ModelPartBuilder.create().uv(20, 45).mirrored().cuboid(-1F, 0F, -2F, 3.0F, 12.0F, 3.0F).mirrored(false), ModelTransform.of(0F, 11F, 0F, -0.628319F, 0F, -0.0523599F));
        ModelPartData p_right_hand = p_right_fore.addChild("right_hand", ModelPartBuilder.create().uv(108, 30).mirrored().cuboid(-2F, 0F, -2F, 4.0F, 4.0F, 3.0F).mirrored(false), ModelTransform.of(0F, 12F, 0F, 0.296706F, 0F, 0F));
        p_right_hand.addChild("right_finger0", ModelPartBuilder.create().uv(124, 0).cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(1.5F, 4F, -0.5F, 0.122173F, 0F, 0F));
        p_right_hand.addChild("right_finger1", ModelPartBuilder.create().uv(124, 0).cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-0F, 4F, -0.5F, 0.122173F, 0F, 0F));
        p_right_hand.addChild("right_finger2", ModelPartBuilder.create().uv(124, 0).cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-1.5F, 4F, -0.5F, 0.122173F, 0F, 0F));
        p_left_fore.addChild("stack", ModelPartBuilder.create().uv(32, 46).cuboid(-4F, -4F, -6F, 8.0F, 4.0F, 6.0F), ModelTransform.of(0F, 7F, -2F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 128, 64);
    }

    static TexturedModelData oversleeper() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_root = root.addChild("root", ModelPartBuilder.create(), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        ModelPartData p_left_leg = p_root.addChild("left_leg", ModelPartBuilder.create().uv(0, 0).cuboid(-2F, 0F, -2F, 4.0F, 7.0F, 4.0F), ModelTransform.of(3F, -12F, 0F, 0F, 0F, 0F));
        p_left_leg.addChild("left_shin", ModelPartBuilder.create().uv(16, 0).cuboid(-2F, 3F, -4F, 4.0F, 2.0F, 6.0F).uv(36, 0).cuboid(-1F, 0F, -1F, 2.0F, 3.0F, 2.0F), ModelTransform.of(0F, 7F, 0F, 0F, 0F, 0F));
        ModelPartData p_right_leg = p_root.addChild("right_leg", ModelPartBuilder.create().uv(0, 0).mirrored().cuboid(-2F, 0F, -2F, 4.0F, 7.0F, 4.0F).mirrored(false), ModelTransform.of(-3F, -12F, 0F, 0F, 0F, 0F));
        p_right_leg.addChild("right_shin", ModelPartBuilder.create().uv(16, 0).mirrored().cuboid(-2F, 3F, -4F, 4.0F, 2.0F, 6.0F).mirrored(false).uv(36, 0).mirrored().cuboid(-1F, 0F, -1F, 2.0F, 3.0F, 2.0F).mirrored(false), ModelTransform.of(0F, 7F, 0F, 0F, 0F, 0F));
        ModelPartData p_body = p_root.addChild("body", ModelPartBuilder.create().uv(44, 0).cuboid(-5F, -13F, -3F, 10.0F, 19.0F, 6.0F), ModelTransform.of(0F, -12F, 0F, 0.139626F, 0F, 0F));
        ModelPartData p_neck = p_body.addChild("neck", ModelPartBuilder.create(), ModelTransform.of(0F, -13F, -1F, 0.191986F, 0F, 0F));
        ModelPartData p_head = p_neck.addChild("head", ModelPartBuilder.create().uv(76, 0).cuboid(-4F, -9F, -4F, 8.0F, 9.0F, 8.0F).uv(108, 0).cuboid(-1F, -5F, -6F, 2.0F, 3.0F, 2.0F), ModelTransform.of(0F, 0F, 0F, 0.122173F, 0F, 0F));
        ModelPartData p_jaw = p_head.addChild("jaw", ModelPartBuilder.create(), ModelTransform.of(0F, -1F, -3F, 0.15708F, 0F, 0F));
        p_jaw.addChild("beard", ModelPartBuilder.create().uv(16, 8).cuboid(-4F, -1F, -2F, 8.0F, 9.0F, 3.0F), ModelTransform.of(0F, 0F, 0F, -0.0523599F, 0F, 0F));
        ModelPartData p_cap = p_head.addChild("cap", ModelPartBuilder.create().uv(76, 17).cuboid(-5F, -2F, -5F, 10.0F, 3.0F, 10.0F).uv(0, 20).cuboid(-4F, -5F, -4F, 8.0F, 3.0F, 8.0F), ModelTransform.of(0F, -8F, 0F, -0.122173F, 0F, 0.0523599F));
        ModelPartData p_cap_b = p_cap.addChild("cap_b", ModelPartBuilder.create().uv(108, 5).cuboid(-2F, -5F, -2F, 5.0F, 6.0F, 5.0F), ModelTransform.of(0F, -5F, 1F, -0.541052F, 0F, 0.418879F));
        ModelPartData p_cap_c = p_cap_b.addChild("cap_c", ModelPartBuilder.create().uv(116, 16).cuboid(-1F, -6F, -1F, 3.0F, 7.0F, 3.0F), ModelTransform.of(0F, -4F, 0F, -0.541052F, 0F, 0.698132F));
        p_cap_c.addChild("tassel", ModelPartBuilder.create().uv(0, 11).cuboid(-2F, -3F, -2F, 4.0F, 4.0F, 4.0F), ModelTransform.of(0F, -6F, 0F, 0F, 0F, 0F));
        ModelPartData p_left_arm = p_body.addChild("left_arm", ModelPartBuilder.create().uv(32, 25).cuboid(-1F, -1F, -2F, 4.0F, 8.0F, 4.0F), ModelTransform.of(6F, -12F, 0F, -0.191986F, 0F, -0.10472F));
        ModelPartData p_left_fore = p_left_arm.addChild("left_fore", ModelPartBuilder.create().uv(48, 25).cuboid(-2F, 0F, -2F, 4.0F, 7.0F, 4.0F), ModelTransform.of(1F, 7F, 0F, -0.296706F, 0F, 0F));
        p_left_fore.addChild("left_hand", ModelPartBuilder.create().uv(64, 30).cuboid(-2F, 0F, -2F, 4.0F, 4.0F, 3.0F), ModelTransform.of(0F, 7F, 0F, 0.10472F, 0F, 0F));
        ModelPartData p_right_arm = p_body.addChild("right_arm", ModelPartBuilder.create().uv(32, 25).mirrored().cuboid(-3F, -1F, -2F, 4.0F, 8.0F, 4.0F).mirrored(false), ModelTransform.of(-6F, -12F, 0F, -0.191986F, 0F, 0.10472F));
        ModelPartData p_right_fore = p_right_arm.addChild("right_fore", ModelPartBuilder.create().uv(48, 25).mirrored().cuboid(-2F, 0F, -2F, 4.0F, 7.0F, 4.0F).mirrored(false), ModelTransform.of(-1F, 7F, 0F, -0.296706F, 0F, 0F));
        p_right_fore.addChild("right_hand", ModelPartBuilder.create().uv(64, 30).mirrored().cuboid(-2F, 0F, -2F, 4.0F, 4.0F, 3.0F).mirrored(false), ModelTransform.of(0F, 7F, 0F, 0.10472F, 0F, 0F));
        ModelPartData p_chair = p_body.addChild("chair", ModelPartBuilder.create().uv(78, 30).cuboid(-7F, -18F, 0F, 14.0F, 19.0F, 4.0F).uv(0, 31).cuboid(-5F, 1F, 1.98F, 10.0F, 4.0F, 0.0F, FORE).cuboid(-5F, 1F, 2.02F, 10.0F, 4.0F, 0.0F, HIND), ModelTransform.of(0F, 1F, 3F, -0.0872665F, 0F, 0F));
        p_chair.addChild("left_wing", ModelPartBuilder.create().uv(0, 35).cuboid(-1F, -6F, -5F, 2.0F, 14.0F, 6.0F), ModelTransform.of(7F, -9F, 0F, 0F, -0.139626F, 0F));
        p_chair.addChild("right_wing", ModelPartBuilder.create().uv(0, 35).mirrored().cuboid(-1F, -6F, -5F, 2.0F, 14.0F, 6.0F).mirrored(false), ModelTransform.of(-7F, -9F, 0F, 0F, 0.139626F, 0F));
        return TexturedModelData.of(data, 128, 64);
    }

    static TexturedModelData paperer() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_spine = root.addChild("spine", ModelPartBuilder.create().uv(0, 0).cuboid(-3F, -7F, -2F, 6.0F, 17.0F, 4.0F), ModelTransform.of(0F, 10F, 3F, 0F, 0F, 0F));
        ModelPartData p_chest = p_spine.addChild("chest", ModelPartBuilder.create().uv(20, 0).cuboid(-6F, -10F, -3F, 12.0F, 10.0F, 6.0F), ModelTransform.of(0F, -6F, 0F, 0F, 0F, 0F));
        ModelPartData p_neck = p_chest.addChild("neck", ModelPartBuilder.create().uv(56, 0).cuboid(-2F, -4F, -2F, 4.0F, 5.0F, 4.0F), ModelTransform.of(0F, -10F, -1F, 0F, 0F, 0F));
        ModelPartData p_head = p_neck.addChild("head", ModelPartBuilder.create().uv(72, 0).cuboid(-4F, -9F, -4F, 8.0F, 8.0F, 8.0F).uv(20, 16).cuboid(-5F, -12F, -5F, 10.0F, 3.0F, 10.0F).uv(104, 0).cuboid(-4F, -15F, -2F, 8.0F, 3.0F, 4.0F).uv(104, 7).cuboid(-2F, -17F, -1F, 4.0F, 2.0F, 2.0F), ModelTransform.of(0F, -3F, 0F, 0F, 0F, 0F));
        p_head.addChild("eyes", ModelPartBuilder.create().uv(116, 7).cuboid(-3F, -6F, -4.07F, 6.0F, 1.0F, 0.0F, FORE).cuboid(-3F, -6F, -4.03F, 6.0F, 1.0F, 0.0F, HIND), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_head.addChild("jaw", ModelPartBuilder.create().uv(60, 16).cuboid(-4F, 0F, -7F, 8.0F, 3.0F, 7.0F).uv(104, 11).cuboid(-4F, -2F, -7F, 8.0F, 2.0F, 1.0F), ModelTransform.of(0F, -1F, 3F, 0F, 0F, 0F));
        p_chest.addChild("roll0", ModelPartBuilder.create().uv(104, 14).cuboid(-1.5F, -11F, -1.5F, 3.0F, 15.0F, 3.0F), ModelTransform.of(-4F, -3F, 5F, -0.10472F, 0F, -0.191986F));
        p_chest.addChild("roll1", ModelPartBuilder.create().uv(116, 14).cuboid(-1.5F, -13F, -1.5F, 3.0F, 17.0F, 3.0F), ModelTransform.of(0F, -4F, 5F, -0.10472F, 0F, 0.0523599F));
        p_chest.addChild("roll2", ModelPartBuilder.create().uv(90, 16).cuboid(-1.5F, -10F, -1.5F, 3.0F, 14.0F, 3.0F), ModelTransform.of(4F, -3F, 5F, -0.10472F, 0F, 0.244346F));
        p_chest.addChild("rag0", ModelPartBuilder.create().uv(0, 21).cuboid(-2F, 0F, -0.12F, 4.0F, 14.0F, 0.0F, FORE).cuboid(-2F, 0F, -0.08F, 4.0F, 14.0F, 0.0F, HIND), ModelTransform.of(-4F, -4F, -3F, 0F, 0F, 0F));
        p_chest.addChild("rag1", ModelPartBuilder.create().uv(8, 21).cuboid(-2F, 0F, -0.12F, 4.0F, 14.0F, 0.0F, FORE).cuboid(-2F, 0F, -0.08F, 4.0F, 14.0F, 0.0F, HIND), ModelTransform.of(4F, -4F, -3F, 0F, 0F, 0F));
        root.addChild("left_arm", ModelPartBuilder.create().uv(60, 26).cuboid(-1.5F, -2F, -1.5F, 3.0F, 12.0F, 3.0F), ModelTransform.of(7F, -4F, 0F, 0F, 0F, 0F));
        root.addChild("left_fore", ModelPartBuilder.create().uv(72, 26).cuboid(-1F, 0F, -1F, 2.0F, 12.0F, 2.0F), ModelTransform.of(7F, 6F, 0F, 0F, 0F, 0F));
        ModelPartData p_left_hand = root.addChild("left_hand", ModelPartBuilder.create().uv(56, 9).cuboid(-2F, 0F, -1F, 4.0F, 4.0F, 2.0F), ModelTransform.of(7F, 18F, 0F, 0F, 0F, 0F));
        p_left_hand.addChild("left_finger0", ModelPartBuilder.create().uv(122, 8).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(-1.5F, 4F, 0F, 0F, 0F, 0.122173F));
        p_left_hand.addChild("left_finger1", ModelPartBuilder.create().uv(122, 8).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(0F, 4F, 0F, 0F, 0F, 0F));
        p_left_hand.addChild("left_finger2", ModelPartBuilder.create().uv(122, 8).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(1.5F, 4F, 0F, 0F, 0F, -0.122173F));
        p_left_hand.addChild("left_thumb", ModelPartBuilder.create().uv(68, 9).cuboid(-0.5F, 0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(-2F, 1F, 0F, -0.191986F, 0F, 0.698132F));
        root.addChild("right_arm", ModelPartBuilder.create().uv(60, 26).mirrored().cuboid(-1.5F, -2F, -1.5F, 3.0F, 12.0F, 3.0F).mirrored(false), ModelTransform.of(-7F, -4F, 0F, 0F, 0F, 0F));
        root.addChild("right_fore", ModelPartBuilder.create().uv(72, 26).mirrored().cuboid(-1F, 0F, -1F, 2.0F, 12.0F, 2.0F).mirrored(false), ModelTransform.of(-7F, 6F, 0F, 0F, 0F, 0F));
        ModelPartData p_right_hand = root.addChild("right_hand", ModelPartBuilder.create().uv(56, 9).mirrored().cuboid(-2F, 0F, -1F, 4.0F, 4.0F, 2.0F).mirrored(false), ModelTransform.of(-7F, 18F, 0F, 0F, 0F, 0F));
        p_right_hand.addChild("right_finger0", ModelPartBuilder.create().uv(122, 8).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(1.5F, 4F, 0F, 0F, 0F, -0.122173F));
        p_right_hand.addChild("right_finger1", ModelPartBuilder.create().uv(122, 8).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(-0F, 4F, 0F, 0F, 0F, 0F));
        p_right_hand.addChild("right_finger2", ModelPartBuilder.create().uv(122, 8).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(-1.5F, 4F, 0F, 0F, 0F, 0.122173F));
        p_right_hand.addChild("right_thumb", ModelPartBuilder.create().uv(68, 9).mirrored().cuboid(-0.5F, 0F, -0.5F, 1.0F, 4.0F, 1.0F).mirrored(false), ModelTransform.of(2F, 1F, 0F, -0.191986F, 0F, -0.698132F));
        ModelPartData p_hole = root.addChild("hole", ModelPartBuilder.create().uv(16, 29).cuboid(-8F, -11F, -0.02F, 16.0F, 22.0F, 0.0F, FORE).cuboid(-8F, -11F, 0.02F, 16.0F, 22.0F, 0.0F, HIND), ModelTransform.of(0F, 0F, 0.6F, 0F, 0F, 0F));
        p_hole.addChild("burst0", ModelPartBuilder.create().uv(80, 33).cuboid(-4F, 0F, -0.02F, 8.0F, 6.0F, 0.0F, FORE).cuboid(-4F, 0F, 0.02F, 8.0F, 6.0F, 0.0F, HIND), ModelTransform.of(0F, -10F, -0.2F, 0F, 0F, 0F));
        p_hole.addChild("burst1", ModelPartBuilder.create().uv(80, 33).cuboid(-4F, 0F, -0.02F, 8.0F, 6.0F, 0.0F, FORE).cuboid(-4F, 0F, 0.02F, 8.0F, 6.0F, 0.0F, HIND), ModelTransform.of(0F, 10F, -0.2F, 0F, 0F, 3.14159F));
        p_hole.addChild("burst2", ModelPartBuilder.create().uv(80, 33).cuboid(-4F, 0F, -0.02F, 8.0F, 6.0F, 0.0F, FORE).cuboid(-4F, 0F, 0.02F, 8.0F, 6.0F, 0.0F, HIND), ModelTransform.of(7F, 0F, -0.2F, 0F, 0F, 1.5708F));
        p_hole.addChild("burst3", ModelPartBuilder.create().uv(80, 33).cuboid(-4F, 0F, -0.02F, 8.0F, 6.0F, 0.0F, FORE).cuboid(-4F, 0F, 0.02F, 8.0F, 6.0F, 0.0F, HIND), ModelTransform.of(-7F, 0F, -0.2F, 0F, 0F, -1.5708F));
        return TexturedModelData.of(data, 128, 64);
    }

    static TexturedModelData neighbour() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_upper = root.addChild("upper", ModelPartBuilder.create().uv(0, 0).cuboid(-3F, -3F, -11F, 6.0F, 6.0F, 14.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_fore = p_upper.addChild("fore", ModelPartBuilder.create().uv(0, 20).cuboid(-3F, -3F, -9F, 6.0F, 6.0F, 8.0F).uv(40, 0).cuboid(-3F, -3F, -12F, 6.0F, 6.0F, 3.0F), ModelTransform.of(0F, 0F, -10F, 0F, 0F, 0F));
        ModelPartData p_hand = p_fore.addChild("hand", ModelPartBuilder.create().uv(40, 9).cuboid(-2F, -1F, -4F, 4.0F, 3.0F, 5.0F), ModelTransform.of(0F, 0F, -12F, 0F, 0F, 0F));
        p_hand.addChild("finger0", ModelPartBuilder.create().uv(40, 17).cuboid(-0.5F, -1F, -4F, 1.0F, 2.0F, 4.0F), ModelTransform.of(-1.5F, 0F, -4F, 0.10472F, 0F, 0F));
        p_hand.addChild("finger1", ModelPartBuilder.create().uv(40, 17).cuboid(-0.5F, -1F, -4F, 1.0F, 2.0F, 4.0F), ModelTransform.of(0F, 0F, -4F, 0.10472F, 0F, 0F));
        p_hand.addChild("finger2", ModelPartBuilder.create().uv(40, 17).cuboid(-0.5F, -1F, -4F, 1.0F, 2.0F, 4.0F), ModelTransform.of(1.5F, 0F, -4F, 0.10472F, 0F, 0F));
        p_hand.addChild("thumb", ModelPartBuilder.create().uv(50, 17).cuboid(-1F, -1F, -4F, 2.0F, 2.0F, 4.0F), ModelTransform.of(2F, 0F, -1F, 0.10472F, -0.750492F, 0F));
        return TexturedModelData.of(data, 64, 64);
    }

    static TexturedModelData giant() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-8F, -16F, -8F, 16.0F, 14.0F, 15.0F).uv(62, 0).cuboid(-5F, -2F, -7F, 10.0F, 2.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_head.addChild("nose", ModelPartBuilder.create().uv(84, 0).cuboid(-2F, 0F, -4F, 4.0F, 6.0F, 4.0F), ModelTransform.of(0F, -10F, -8F, 0F, 0F, 0F));
        p_head.addChild("left_brow", ModelPartBuilder.create().uv(100, 0).cuboid(-3F, -1F, -2F, 6.0F, 2.0F, 3.0F), ModelTransform.of(4F, -12F, -8F, 0F, 0F, 0.10472F));
        p_head.addChild("left_eye", ModelPartBuilder.create().uv(118, 0).cuboid(-2F, -1F, -1F, 4.0F, 3.0F, 1.0F), ModelTransform.of(4F, -9F, -8F, 0F, 0F, 0F));
        p_head.addChild("left_lid", ModelPartBuilder.create().uv(62, 3).cuboid(-3F, 0F, -1F, 6.0F, 4.0F, 1.0F), ModelTransform.of(4F, -11F, -9F, 0F, 0F, 0F));
        p_head.addChild("left_ear", ModelPartBuilder.create().uv(118, 4).cuboid(0F, -2F, -2F, 2.0F, 5.0F, 3.0F), ModelTransform.of(8F, -8F, 0F, 0F, 0.244346F, 0F));
        ModelPartData p_left_moustache = p_head.addChild("left_moustache", ModelPartBuilder.create().uv(100, 5).cuboid(-1F, -1F, -3F, 6.0F, 3.0F, 3.0F), ModelTransform.of(1F, -4F, -8F, 0F, -0.10472F, 0.15708F));
        p_left_moustache.addChild("left_moustache_b", ModelPartBuilder.create().uv(62, 8).cuboid(0F, -1F, -1F, 4.0F, 2.0F, 2.0F), ModelTransform.of(5F, 0F, -1F, 0F, -0.20944F, 0.418879F));
        p_head.addChild("right_brow", ModelPartBuilder.create().uv(100, 0).mirrored().cuboid(-3F, -1F, -2F, 6.0F, 2.0F, 3.0F).mirrored(false), ModelTransform.of(-4F, -12F, -8F, 0F, 0F, -0.10472F));
        p_head.addChild("right_eye", ModelPartBuilder.create().uv(118, 0).mirrored().cuboid(-2F, -1F, -1F, 4.0F, 3.0F, 1.0F).mirrored(false), ModelTransform.of(-4F, -9F, -8F, 0F, 0F, 0F));
        p_head.addChild("right_lid", ModelPartBuilder.create().uv(62, 3).mirrored().cuboid(-3F, 0F, -1F, 6.0F, 4.0F, 1.0F).mirrored(false), ModelTransform.of(-4F, -11F, -9F, 0F, 0F, 0F));
        p_head.addChild("right_ear", ModelPartBuilder.create().uv(118, 4).mirrored().cuboid(-2F, -2F, -2F, 2.0F, 5.0F, 3.0F).mirrored(false), ModelTransform.of(-8F, -8F, 0F, 0F, -0.244346F, 0F));
        ModelPartData p_right_moustache = p_head.addChild("right_moustache", ModelPartBuilder.create().uv(100, 5).mirrored().cuboid(-5F, -1F, -3F, 6.0F, 3.0F, 3.0F).mirrored(false), ModelTransform.of(-1F, -4F, -8F, 0F, 0.10472F, -0.15708F));
        p_right_moustache.addChild("right_moustache_b", ModelPartBuilder.create().uv(62, 8).mirrored().cuboid(-4F, -1F, -1F, 4.0F, 2.0F, 2.0F).mirrored(false), ModelTransform.of(-5F, 0F, -1F, 0F, 0.20944F, -0.418879F));
        ModelPartData p_jaw = p_head.addChild("jaw", ModelPartBuilder.create().uv(62, 12).cuboid(-6F, 0F, -7F, 12.0F, 3.0F, 11.0F).uv(62, 26).cuboid(-5F, -2F, -6F, 10.0F, 2.0F, 1.0F), ModelTransform.of(0F, -2F, 0F, 0.0523599F, 0F, 0F));
        ModelPartData p_beard = p_jaw.addChild("beard", ModelPartBuilder.create().uv(84, 26).cuboid(-7F, -1F, -2F, 14.0F, 13.0F, 4.0F), ModelTransform.of(0F, 2F, -6F, 0.10472F, 0F, 0F));
        ModelPartData p_beard_b = p_beard.addChild("beard_b", ModelPartBuilder.create().uv(0, 29).cuboid(-5F, 0F, -1F, 10.0F, 12.0F, 3.0F), ModelTransform.of(0F, 11F, 0F, 0.10472F, 0F, 0F));
        p_beard_b.addChild("beard_c", ModelPartBuilder.create().uv(108, 12).cuboid(-3F, 0F, -1F, 6.0F, 9.0F, 2.0F), ModelTransform.of(0F, 10F, 0F, 0.0872665F, 0F, 0.10472F));
        ModelPartData p_cap = p_head.addChild("cap", ModelPartBuilder.create().uv(26, 43).cuboid(-9F, -3F, -9F, 18.0F, 4.0F, 17.0F).uv(0, 64).cuboid(-8F, -8F, -8F, 16.0F, 5.0F, 15.0F), ModelTransform.of(0F, -15F, 0F, -0.0872665F, 0F, 0.0523599F));
        ModelPartData p_cap_b = p_cap.addChild("cap_b", ModelPartBuilder.create().uv(62, 64).cuboid(-6F, -8F, -6F, 12.0F, 10.0F, 12.0F), ModelTransform.of(0F, -8F, 1F, 0.191986F, 0F, 0.628319F));
        ModelPartData p_cap_c = p_cap_b.addChild("cap_c", ModelPartBuilder.create().uv(96, 43).cuboid(-4F, -10F, -4F, 8.0F, 11.0F, 8.0F), ModelTransform.of(0F, -8F, 0F, 0.226893F, 0F, 0.663225F));
        ModelPartData p_cap_d = p_cap_c.addChild("cap_d", ModelPartBuilder.create().uv(26, 29).cuboid(-2F, -8F, -2F, 4.0F, 9.0F, 4.0F), ModelTransform.of(0F, -9F, 0F, 0.15708F, 0F, 0.523599F));
        p_cap_d.addChild("pompon", ModelPartBuilder.create().uv(42, 29).cuboid(-3F, -6F, -3F, 6.0F, 6.0F, 6.0F), ModelTransform.of(0F, -8F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 128, 128);
    }

    static TexturedModelData giant_arm() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_upper = root.addChild("upper", ModelPartBuilder.create().uv(0, 0).cuboid(-5F, -5F, -17F, 10.0F, 10.0F, 22.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_fore = p_upper.addChild("fore", ModelPartBuilder.create().uv(64, 0).cuboid(-4F, -4F, -15F, 8.0F, 8.0F, 16.0F).uv(64, 24).cuboid(-5F, -5F, -18F, 10.0F, 10.0F, 4.0F), ModelTransform.of(0F, 0F, -16F, 0F, 0F, 0F));
        ModelPartData p_hand = p_fore.addChild("hand", ModelPartBuilder.create().uv(92, 24).cuboid(-3F, -2F, -2F, 6.0F, 4.0F, 6.0F).uv(0, 32).cuboid(-5F, -2F, -10F, 10.0F, 4.0F, 9.0F), ModelTransform.of(0F, 0F, -20F, 0F, 0F, 0F));
        ModelPartData p_finger0 = p_hand.addChild("finger0", ModelPartBuilder.create().uv(38, 32).cuboid(-1.5F, -2F, -6F, 3.0F, 3.0F, 6.0F), ModelTransform.of(-3.5F, 0F, -10F, 0.10472F, 0F, 0F));
        p_finger0.addChild("tip0", ModelPartBuilder.create().uv(112, 0).cuboid(-1.5F, -2F, -5F, 3.0F, 3.0F, 5.0F), ModelTransform.of(0F, 0F, -6F, 0.15708F, 0F, 0F));
        ModelPartData p_finger1 = p_hand.addChild("finger1", ModelPartBuilder.create().uv(38, 32).cuboid(-1.5F, -2F, -6F, 3.0F, 3.0F, 6.0F), ModelTransform.of(0F, 0F, -10F, 0.10472F, 0F, 0F));
        p_finger1.addChild("tip1", ModelPartBuilder.create().uv(112, 0).cuboid(-1.5F, -2F, -5F, 3.0F, 3.0F, 5.0F), ModelTransform.of(0F, 0F, -6F, 0.15708F, 0F, 0F));
        ModelPartData p_finger2 = p_hand.addChild("finger2", ModelPartBuilder.create().uv(38, 32).cuboid(-1.5F, -2F, -6F, 3.0F, 3.0F, 6.0F), ModelTransform.of(3.5F, 0F, -10F, 0.10472F, 0F, 0F));
        p_finger2.addChild("tip2", ModelPartBuilder.create().uv(112, 0).cuboid(-1.5F, -2F, -5F, 3.0F, 3.0F, 5.0F), ModelTransform.of(0F, 0F, -6F, 0.15708F, 0F, 0F));
        p_hand.addChild("thumb", ModelPartBuilder.create().uv(92, 34).cuboid(-1F, -2F, -8F, 3.0F, 3.0F, 9.0F), ModelTransform.of(5F, 0F, -4F, 0.10472F, -0.750492F, 0F));
        return TexturedModelData.of(data, 128, 64);
    }

    static TexturedModelData manager() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_root = root.addChild("root", ModelPartBuilder.create(), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        ModelPartData p_left_leg = p_root.addChild("left_leg", ModelPartBuilder.create().uv(0, 0).cuboid(-3F, 0F, -3F, 6.0F, 12.0F, 6.0F), ModelTransform.of(5F, -24F, 0F, 0F, 0F, 0F));
        ModelPartData p_left_shin = p_left_leg.addChild("left_shin", ModelPartBuilder.create().uv(24, 0).cuboid(-3F, 0F, -3F, 6.0F, 9.0F, 6.0F), ModelTransform.of(0F, 12F, 0F, 0F, 0F, 0F));
        p_left_shin.addChild("left_foot", ModelPartBuilder.create().uv(48, 0).cuboid(-3F, 0F, -7F, 6.0F, 3.0F, 10.0F), ModelTransform.of(0F, 9F, 0F, 0F, 0F, 0F));
        ModelPartData p_right_leg = p_root.addChild("right_leg", ModelPartBuilder.create().uv(0, 0).mirrored().cuboid(-3F, 0F, -3F, 6.0F, 12.0F, 6.0F).mirrored(false), ModelTransform.of(-5F, -24F, 0F, 0F, 0F, 0F));
        ModelPartData p_right_shin = p_right_leg.addChild("right_shin", ModelPartBuilder.create().uv(24, 0).mirrored().cuboid(-3F, 0F, -3F, 6.0F, 9.0F, 6.0F).mirrored(false), ModelTransform.of(0F, 12F, 0F, 0F, 0F, 0F));
        p_right_shin.addChild("right_foot", ModelPartBuilder.create().uv(48, 0).mirrored().cuboid(-3F, 0F, -7F, 6.0F, 3.0F, 10.0F).mirrored(false), ModelTransform.of(0F, 9F, 0F, 0F, 0F, 0F));
        ModelPartData p_body = p_root.addChild("body", ModelPartBuilder.create().uv(80, 0).cuboid(-14F, -4F, -9F, 28.0F, 4.0F, 18.0F).uv(172, 0).cuboid(-6F, -31F, 4F, 12.0F, 27.0F, 4.0F).uv(24, 15).cuboid(-7F, -34F, -7F, 14.0F, 4.0F, 13.0F), ModelTransform.of(0F, -24F, 0F, 0F, 0F, 0F));
        p_body.addChild("left_side", ModelPartBuilder.create().uv(204, 0).cuboid(6F, -31F, -7F, 6.0F, 27.0F, 15.0F).uv(0, 18).cuboid(6F, -31F, -8F, 5.0F, 14.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_body.addChild("right_side", ModelPartBuilder.create().uv(204, 0).mirrored().cuboid(-12F, -31F, -7F, 6.0F, 27.0F, 15.0F).mirrored(false).uv(0, 18).mirrored().cuboid(-11F, -31F, -8F, 5.0F, 14.0F, 1.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_body.addChild("door", ModelPartBuilder.create().uv(78, 22).cuboid(-12F, 0F, -1F, 12.0F, 26.0F, 1.0F), ModelTransform.of(6F, -30F, -7F, 0F, 0F, 0F));
        p_body.addChild("pendulum", ModelPartBuilder.create().uv(246, 0).cuboid(-1F, 0F, 0F, 2.0F, 13.0F, 1.0F).uv(104, 22).cuboid(-4F, 13F, -1F, 8.0F, 8.0F, 3.0F), ModelTransform.of(0F, -29F, -2F, 0F, 0F, 0F));
        p_body.addChild("tie", ModelPartBuilder.create().uv(126, 22).cuboid(-5F, -2F, 0F, 10.0F, 4.0F, 1.0F).uv(246, 14).cuboid(-1F, -1F, -1F, 2.0F, 2.0F, 1.0F), ModelTransform.of(0F, -32F, -8F, 0F, 0F, 0F));
        ModelPartData p_left_tail = p_body.addChild("left_tail", ModelPartBuilder.create().uv(148, 22).cuboid(-6F, 0F, 0F, 11.0F, 12.0F, 1.0F), ModelTransform.of(6F, -5F, 7F, 0.10472F, 0F, -0.0349066F));
        p_left_tail.addChild("left_tip", ModelPartBuilder.create().uv(126, 27).cuboid(-6F, 0F, 0F, 8.0F, 9.0F, 1.0F), ModelTransform.of(0F, 12F, 0F, 0F, 0F, 0F));
        ModelPartData p_right_tail = p_body.addChild("right_tail", ModelPartBuilder.create().uv(148, 22).mirrored().cuboid(-5F, 0F, 0F, 11.0F, 12.0F, 1.0F).mirrored(false), ModelTransform.of(-6F, -5F, 7F, 0.10472F, 0F, 0.0349066F));
        p_right_tail.addChild("right_tip", ModelPartBuilder.create().uv(126, 27).mirrored().cuboid(-2F, 0F, 0F, 8.0F, 9.0F, 1.0F).mirrored(false), ModelTransform.of(0F, 12F, 0F, 0F, 0F, 0F));
        p_body.addChild("key", ModelPartBuilder.create().uv(12, 18).cuboid(-1F, -1F, 0F, 2.0F, 2.0F, 4.0F).uv(172, 31).cuboid(-6F, -3F, 4F, 12.0F, 6.0F, 1.0F), ModelTransform.of(0F, -20F, 8F, 0F, 0F, 0F));
        ModelPartData p_left_arm = p_body.addChild("left_arm", ModelPartBuilder.create().uv(12, 32).cuboid(-3F, -2F, -3F, 6.0F, 16.0F, 6.0F), ModelTransform.of(15F, -29F, 0F, 0F, 0F, 0F));
        ModelPartData p_left_fore = p_left_arm.addChild("left_fore", ModelPartBuilder.create().uv(36, 32).cuboid(-2F, 0F, -2F, 4.0F, 11.0F, 4.0F).uv(52, 32).cuboid(-3F, 11F, -3F, 6.0F, 3.0F, 6.0F), ModelTransform.of(0F, 14F, 0F, 0F, 0F, 0F));
        ModelPartData p_left_hand = p_left_fore.addChild("left_hand", ModelPartBuilder.create().uv(104, 33).cuboid(-2F, 0F, -3F, 4.0F, 5.0F, 6.0F), ModelTransform.of(0F, 14F, 0F, 0F, 0F, 0F));
        p_left_hand.addChild("left_thumb", ModelPartBuilder.create().uv(246, 17).cuboid(-1F, 0F, -2F, 2.0F, 4.0F, 2.0F), ModelTransform.of(0F, 1F, -3F, -0.488692F, 0F, 0F));
        p_left_hand.addChild("left_finger0", ModelPartBuilder.create().uv(246, 23).cuboid(-1F, 0F, -1F, 2.0F, 5.0F, 2.0F), ModelTransform.of(0F, 5F, -2F, 0F, 0F, 0.10472F));
        p_left_hand.addChild("left_finger1", ModelPartBuilder.create().uv(246, 23).cuboid(-1F, 0F, -1F, 2.0F, 5.0F, 2.0F), ModelTransform.of(0F, 5F, 0F, 0F, 0F, 0.10472F));
        p_left_hand.addChild("left_finger2", ModelPartBuilder.create().uv(246, 23).cuboid(-1F, 0F, -1F, 2.0F, 5.0F, 2.0F), ModelTransform.of(0F, 5F, 2F, 0F, 0F, 0.10472F));
        ModelPartData p_right_arm = p_body.addChild("right_arm", ModelPartBuilder.create().uv(12, 32).mirrored().cuboid(-3F, -2F, -3F, 6.0F, 16.0F, 6.0F).mirrored(false), ModelTransform.of(-15F, -29F, 0F, 0F, 0F, 0F));
        ModelPartData p_right_fore = p_right_arm.addChild("right_fore", ModelPartBuilder.create().uv(36, 32).mirrored().cuboid(-2F, 0F, -2F, 4.0F, 11.0F, 4.0F).mirrored(false).uv(52, 32).mirrored().cuboid(-3F, 11F, -3F, 6.0F, 3.0F, 6.0F).mirrored(false), ModelTransform.of(0F, 14F, 0F, 0F, 0F, 0F));
        ModelPartData p_right_hand = p_right_fore.addChild("right_hand", ModelPartBuilder.create().uv(104, 33).mirrored().cuboid(-2F, 0F, -3F, 4.0F, 5.0F, 6.0F).mirrored(false), ModelTransform.of(0F, 14F, 0F, 0F, 0F, 0F));
        p_right_hand.addChild("right_thumb", ModelPartBuilder.create().uv(246, 17).mirrored().cuboid(-1F, 0F, -2F, 2.0F, 4.0F, 2.0F).mirrored(false), ModelTransform.of(0F, 1F, -3F, -0.488692F, 0F, 0F));
        p_right_hand.addChild("right_finger0", ModelPartBuilder.create().uv(246, 23).mirrored().cuboid(-1F, 0F, -1F, 2.0F, 5.0F, 2.0F).mirrored(false), ModelTransform.of(0F, 5F, -2F, 0F, 0F, -0.10472F));
        p_right_hand.addChild("right_finger1", ModelPartBuilder.create().uv(246, 23).mirrored().cuboid(-1F, 0F, -1F, 2.0F, 5.0F, 2.0F).mirrored(false), ModelTransform.of(0F, 5F, 0F, 0F, 0F, -0.10472F));
        p_right_hand.addChild("right_finger2", ModelPartBuilder.create().uv(246, 23).mirrored().cuboid(-1F, 0F, -1F, 2.0F, 5.0F, 2.0F).mirrored(false), ModelTransform.of(0F, 5F, 2F, 0F, 0F, -0.10472F));
        p_left_hand.addChild("watch", ModelPartBuilder.create().uv(144, 35).cuboid(-3F, 1F, -1F, 6.0F, 6.0F, 2.0F).uv(48, 13).cuboid(-1F, 0F, 0F, 2.0F, 1.0F, 1.0F), ModelTransform.of(-3F, 4F, 0F, 0F, 0F, 0F));
        p_left_hand.addChild("bell", ModelPartBuilder.create().uv(12, 24).cuboid(-1F, 0F, -1F, 2.0F, 4.0F, 2.0F).uv(160, 38).cuboid(-3F, 4F, -3F, 6.0F, 5.0F, 6.0F), ModelTransform.of(-2F, 4F, 0F, 0F, 0F, 0F));
        p_left_hand.addChild("sheaf", ModelPartBuilder.create().uv(124, 37).cuboid(-1F, 0F, -3F, 1.0F, 9.0F, 6.0F), ModelTransform.of(-2F, 3F, 0F, 0F, 0F, 0F));
        ModelPartData p_cane = p_right_hand.addChild("cane", ModelPartBuilder.create().uv(184, 38).cuboid(-2F, -5F, -2F, 4.0F, 4.0F, 4.0F).uv(246, 30).cuboid(-1F, -1F, -1F, 2.0F, 40.0F, 2.0F), ModelTransform.of(2F, 4F, 0F, 0F, 0F, 0F));
        p_cane.addChild("blade", ModelPartBuilder.create().uv(52, 41).cuboid(-2F, -4F, -4F, 4.0F, 8.0F, 8.0F), ModelTransform.of(0F, 26F, 0F, 0.785398F, 0F, 0F));
        ModelPartData p_hood = p_body.addChild("hood", ModelPartBuilder.create().uv(138, 49).cuboid(-12F, -22F, -8F, 24.0F, 22.0F, 15.0F).uv(0, 57).cuboid(-14F, -25F, -10F, 28.0F, 3.0F, 18.0F).uv(92, 52).cuboid(-10F, -22F, -9F, 20.0F, 20.0F, 1.0F).uv(216, 42).cuboid(-2F, -32F, -8F, 4.0F, 7.0F, 4.0F).uv(0, 33).cuboid(-1F, -35F, -7F, 2.0F, 3.0F, 2.0F), ModelTransform.of(0F, -33F, 0F, 0F, 0F, 0F));
        p_hood.addChild("left_horn", ModelPartBuilder.create().uv(216, 53).cuboid(8F, -28F, -9F, 5.0F, 3.0F, 6.0F).uv(216, 62).cuboid(3F, -31F, -9F, 6.0F, 6.0F, 6.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_hood.addChild("left_lid", ModelPartBuilder.create().uv(0, 38).cuboid(-2F, 0F, -1F, 4.0F, 4.0F, 1.0F), ModelTransform.of(4F, -18F, -9F, 0F, 0F, 0F));
        p_hood.addChild("right_horn", ModelPartBuilder.create().uv(216, 53).mirrored().cuboid(-13F, -28F, -9F, 5.0F, 3.0F, 6.0F).mirrored(false).uv(216, 62).mirrored().cuboid(-9F, -31F, -9F, 6.0F, 6.0F, 6.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_hood.addChild("right_lid", ModelPartBuilder.create().uv(0, 38).mirrored().cuboid(-2F, 0F, -1F, 4.0F, 4.0F, 1.0F).mirrored(false), ModelTransform.of(-4F, -18F, -9F, 0F, 0F, 0F));
        p_hood.addChild("hour", ModelPartBuilder.create().uv(232, 42).cuboid(-2F, -6F, -1F, 4.0F, 7.0F, 1.0F).uv(198, 31).cuboid(-1F, -9F, -1F, 2.0F, 3.0F, 1.0F), ModelTransform.of(0F, -12F, -10F, 0F, 0F, 0F));
        p_hood.addChild("minute", ModelPartBuilder.create().uv(0, 43).cuboid(-2F, -6F, -1F, 4.0F, 7.0F, 1.0F).uv(138, 37).cuboid(-1F, -10F, -1F, 2.0F, 4.0F, 1.0F), ModelTransform.of(0F, -12F, -11F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 256, 128);
    }

    static TexturedModelData clock_hand() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("hub", ModelPartBuilder.create().uv(0, 0).cuboid(-8F, -2F, -8F, 16.0F, 3.0F, 16.0F).uv(64, 0).cuboid(-4F, -4F, -4F, 8.0F, 2.0F, 8.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("shaft", ModelPartBuilder.create().uv(0, 19).cuboid(-3F, -1F, 0F, 6.0F, 2.0F, 32.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(0, 53).cuboid(-3F, -1F, 0F, 6.0F, 2.0F, 44.0F).uv(0, 99).cuboid(-6F, -2F, 44F, 12.0F, 3.0F, 18.0F).uv(76, 10).cuboid(-4F, -1F, 62F, 8.0F, 2.0F, 14.0F).uv(76, 26).cuboid(-2F, -1F, 76F, 4.0F, 2.0F, 12.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_head.addChild("ring", ModelPartBuilder.create().uv(0, 120).cuboid(-9F, -2F, -9F, 18.0F, 3.0F, 18.0F), ModelTransform.of(0F, 0F, 13F, 0F, 0.785398F, 0F));
        return TexturedModelData.of(data, 128, 160);
    }

    static TexturedModelData luggage_cart() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_root = root.addChild("root", ModelPartBuilder.create().uv(0, 0).cuboid(-8F, -8F, -12F, 16.0F, 3.0F, 24.0F), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        p_root.addChild("left_bars", ModelPartBuilder.create().uv(80, 0).cuboid(6F, -30F, -12F, 2.0F, 22.0F, 2.0F).uv(80, 0).cuboid(6F, -30F, 10F, 2.0F, 22.0F, 2.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_root.addChild("right_bars", ModelPartBuilder.create().uv(80, 0).mirrored().cuboid(-8F, -30F, -12F, 2.0F, 22.0F, 2.0F).mirrored(false).uv(80, 0).mirrored().cuboid(-8F, -30F, 10F, 2.0F, 22.0F, 2.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_root.addChild("arches", ModelPartBuilder.create().uv(88, 0).cuboid(-8F, -32F, -12F, 16.0F, 2.0F, 2.0F).uv(88, 0).cuboid(-8F, -32F, 10F, 16.0F, 2.0F, 2.0F).uv(80, 24).cuboid(-1F, -32F, -10F, 2.0F, 2.0F, 20.0F).uv(88, 4).cuboid(-2F, -35F, -2F, 4.0F, 3.0F, 4.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_root.addChild("wheel0", ModelPartBuilder.create().uv(104, 4).cuboid(-1F, -3F, -3F, 2.0F, 6.0F, 6.0F), ModelTransform.of(6F, -3F, -9F, 0F, 0F, 0F));
        p_root.addChild("wheel1", ModelPartBuilder.create().uv(104, 4).cuboid(-1F, -3F, -3F, 2.0F, 6.0F, 6.0F), ModelTransform.of(-6F, -3F, -9F, 0F, 0F, 0F));
        p_root.addChild("wheel2", ModelPartBuilder.create().uv(104, 4).cuboid(-1F, -3F, -3F, 2.0F, 6.0F, 6.0F), ModelTransform.of(6F, -3F, 9F, 0F, 0F, 0F));
        p_root.addChild("wheel3", ModelPartBuilder.create().uv(104, 4).cuboid(-1F, -3F, -3F, 2.0F, 6.0F, 6.0F), ModelTransform.of(-6F, -3F, 9F, 0F, 0F, 0F));
        p_root.addChild("load0", ModelPartBuilder.create().uv(0, 27).cuboid(-6F, -9F, -4F, 12.0F, 9.0F, 7.0F).uv(88, 11).cuboid(-2F, -10F, -1F, 4.0F, 1.0F, 2.0F), ModelTransform.of(0F, -8F, -6F, 0F, 0F, 0F));
        p_root.addChild("load1", ModelPartBuilder.create().uv(38, 27).cuboid(-6F, -7F, -4F, 12.0F, 7.0F, 8.0F).uv(88, 14).cuboid(-2F, -8F, -1F, 4.0F, 1.0F, 2.0F), ModelTransform.of(0F, -8F, 5F, 0F, 0F, 0F));
        p_root.addChild("load2", ModelPartBuilder.create().uv(38, 42).cuboid(-4F, -5F, -3F, 8.0F, 5.0F, 6.0F), ModelTransform.of(-1F, -15F, 5F, 0F, 0.20944F, 0F));
        p_root.addChild("load3", ModelPartBuilder.create().uv(0, 43).cuboid(-3F, -5F, -3F, 6.0F, 5.0F, 6.0F), ModelTransform.of(1F, -17F, -6F, 0F, 0.349066F, 0F));
        return TexturedModelData.of(data, 128, 128);
    }

    static TexturedModelData cart() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-8F, 17F, -12F, 16.0F, 2.0F, 24.0F).uv(80, 0).cuboid(6F, -5F, -12F, 2.0F, 22.0F, 2.0F).uv(80, 0).cuboid(6F, -5F, 10F, 2.0F, 22.0F, 2.0F).uv(80, 0).mirrored().cuboid(-8F, -5F, -12F, 2.0F, 22.0F, 2.0F).mirrored(false).uv(80, 0).mirrored().cuboid(-8F, -5F, 10F, 2.0F, 22.0F, 2.0F).mirrored(false).uv(88, 0).cuboid(-8F, -7F, -12F, 16.0F, 2.0F, 2.0F).uv(88, 0).cuboid(-8F, -7F, 10F, 16.0F, 2.0F, 2.0F).uv(80, 24).cuboid(-1F, -7F, -10F, 2.0F, 2.0F, 20.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_body.addChild("lantern", ModelPartBuilder.create().uv(88, 4).cuboid(-2F, 0F, -2F, 4.0F, 2.0F, 4.0F).uv(104, 4).cuboid(-3F, 2F, -3F, 6.0F, 7.0F, 6.0F), ModelTransform.of(0F, -5F, -13F, 0F, 0F, 0F));
        ModelPartData p_trunk = p_body.addChild("trunk", ModelPartBuilder.create().uv(0, 26).cuboid(-6F, -6F, 0F, 12.0F, 6.0F, 9.0F).uv(42, 26).cuboid(-5F, -8F, 1F, 10.0F, 2.0F, 8.0F), ModelTransform.of(0F, 17F, -11F, 0F, 0F, 0F));
        p_trunk.addChild("trunk_lid", ModelPartBuilder.create().uv(0, 41).cuboid(-6F, -4F, -9F, 12.0F, 4.0F, 9.0F).uv(42, 46).cuboid(-6F, 0F, -9F, 12.0F, 2.0F, 9.0F), ModelTransform.of(0F, -6F, 9F, 0F, 0F, 0F));
        ModelPartData p_tongue = p_trunk.addChild("tongue", ModelPartBuilder.create().uv(88, 10).cuboid(-2F, 0F, -1F, 4.0F, 4.0F, 1.0F), ModelTransform.of(-1F, -6F, 0F, -0.15708F, 0F, 0.0523599F));
        p_tongue.addChild("tongue_b", ModelPartBuilder.create().uv(88, 15).cuboid(-2F, 0F, -1F, 4.0F, 4.0F, 1.0F), ModelTransform.of(0F, 4F, 0F, 0.122173F, 0F, 0F));
        ModelPartData p_load = p_body.addChild("load", ModelPartBuilder.create().uv(84, 46).cuboid(-6F, 9F, 3F, 12.0F, 8.0F, 7.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_load.addChild("case", ModelPartBuilder.create().uv(42, 36).cuboid(-5F, -4F, -3F, 10.0F, 4.0F, 6.0F), ModelTransform.of(0F, 9F, 6F, 0F, 0.139626F, 0F));
        p_load.addChild("hatbox", ModelPartBuilder.create().uv(0, 54).cuboid(-3F, -5F, -3F, 6.0F, 5.0F, 6.0F), ModelTransform.of(-1F, 5F, 6F, 0F, -0.244346F, 0F));
        ModelPartData p_coat = p_body.addChild("coat", ModelPartBuilder.create().uv(24, 57).cuboid(-4F, 1F, -2F, 8.0F, 13.0F, 4.0F).uv(48, 57).cuboid(-3F, 0F, -3F, 6.0F, 2.0F, 6.0F), ModelTransform.of(0F, -5F, 1F, 0F, 0F, 0F));
        p_coat.addChild("left_flap", ModelPartBuilder.create().uv(72, 61).cuboid(-2F, 0F, -2F, 4.0F, 5.0F, 4.0F), ModelTransform.of(2F, 14F, 0F, 0F, 0F, 0F));
        ModelPartData p_left_sleeve = p_coat.addChild("left_sleeve", ModelPartBuilder.create().uv(88, 61).cuboid(-2F, -1F, -2F, 4.0F, 7.0F, 4.0F), ModelTransform.of(6F, 2F, 0F, 0F, 0F, 0F));
        p_left_sleeve.addChild("left_cuff", ModelPartBuilder.create().uv(104, 61).cuboid(-2F, 0F, -2F, 4.0F, 6.0F, 4.0F), ModelTransform.of(0F, 6F, 0F, 0F, 0F, 0F));
        p_coat.addChild("right_flap", ModelPartBuilder.create().uv(72, 61).mirrored().cuboid(-2F, 0F, -2F, 4.0F, 5.0F, 4.0F).mirrored(false), ModelTransform.of(-2F, 14F, 0F, 0F, 0F, 0F));
        ModelPartData p_right_sleeve = p_coat.addChild("right_sleeve", ModelPartBuilder.create().uv(88, 61).mirrored().cuboid(-2F, -1F, -2F, 4.0F, 7.0F, 4.0F).mirrored(false), ModelTransform.of(-6F, 2F, 0F, 0F, 0F, 0F));
        p_right_sleeve.addChild("right_cuff", ModelPartBuilder.create().uv(104, 61).mirrored().cuboid(-2F, 0F, -2F, 4.0F, 6.0F, 4.0F).mirrored(false), ModelTransform.of(0F, 6F, 0F, 0F, 0F, 0F));
        p_coat.addChild("hat", ModelPartBuilder.create().uv(48, 70).cuboid(-4F, -1F, -4F, 8.0F, 1.0F, 8.0F).uv(0, 65).cuboid(-3F, -5F, -3F, 6.0F, 4.0F, 6.0F), ModelTransform.of(0F, 0F, 0F, -0.0523599F, 0F, 0.10472F));
        ModelPartData p_scarf = p_coat.addChild("scarf", ModelPartBuilder.create().uv(98, 17).cuboid(-1F, 0F, 0F, 3.0F, 6.0F, 1.0F), ModelTransform.of(2F, 2F, 2F, 0.488692F, 0F, 0F));
        p_scarf.addChild("scarf_b", ModelPartBuilder.create().uv(106, 17).cuboid(-1F, 0F, 0F, 3.0F, 6.0F, 1.0F), ModelTransform.of(0F, 6F, 0F, 0.296706F, 0F, 0F));
        root.addChild("wheel0", ModelPartBuilder.create().uv(104, 71).cuboid(-1F, -3F, -3F, 2.0F, 6.0F, 6.0F), ModelTransform.of(-6F, 21F, -8F, 0F, 0F, 0F));
        root.addChild("wheel1", ModelPartBuilder.create().uv(104, 71).cuboid(-1F, -3F, -3F, 2.0F, 6.0F, 6.0F), ModelTransform.of(6F, 21F, -8F, 0F, 0F, 0F));
        root.addChild("wheel2", ModelPartBuilder.create().uv(104, 71).cuboid(-1F, -3F, -3F, 2.0F, 6.0F, 6.0F), ModelTransform.of(-6F, 21F, 8F, 0F, 0F, 0F));
        root.addChild("wheel3", ModelPartBuilder.create().uv(104, 71).cuboid(-1F, -3F, -3F, 2.0F, 6.0F, 6.0F), ModelTransform.of(6F, 21F, 8F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 128, 128);
    }

    static TexturedModelData porter() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_left_leg = root.addChild("left_leg", ModelPartBuilder.create().uv(0, 0).cuboid(-2F, 0F, -2F, 4.0F, 8.0F, 4.0F), ModelTransform.of(2F, 8F, 0F, 0F, 0F, 0F));
        ModelPartData p_left_shin = p_left_leg.addChild("left_shin", ModelPartBuilder.create().uv(16, 0).cuboid(-2F, 0F, -2F, 4.0F, 6.0F, 4.0F), ModelTransform.of(0F, 8F, 0F, 0F, 0F, 0F));
        p_left_shin.addChild("left_foot", ModelPartBuilder.create().uv(32, 0).cuboid(-2F, 0F, -4F, 4.0F, 2.0F, 6.0F), ModelTransform.of(0F, 6F, 0F, 0F, 0F, 0F));
        ModelPartData p_right_leg = root.addChild("right_leg", ModelPartBuilder.create().uv(0, 0).mirrored().cuboid(-2F, 0F, -2F, 4.0F, 8.0F, 4.0F).mirrored(false), ModelTransform.of(-2F, 8F, 0F, 0F, 0F, 0F));
        ModelPartData p_right_shin = p_right_leg.addChild("right_shin", ModelPartBuilder.create().uv(16, 0).mirrored().cuboid(-2F, 0F, -2F, 4.0F, 6.0F, 4.0F).mirrored(false), ModelTransform.of(0F, 8F, 0F, 0F, 0F, 0F));
        p_right_shin.addChild("right_foot", ModelPartBuilder.create().uv(32, 0).mirrored().cuboid(-2F, 0F, -4F, 4.0F, 2.0F, 6.0F).mirrored(false), ModelTransform.of(0F, 6F, 0F, 0F, 0F, 0F));
        ModelPartData p_torso = root.addChild("torso", ModelPartBuilder.create().uv(52, 0).cuboid(-4F, -13F, -2F, 8.0F, 13.0F, 4.0F).uv(76, 0).cuboid(-3F, -15F, -3F, 6.0F, 2.0F, 6.0F).uv(100, 0).cuboid(-2F, -13F, -3F, 4.0F, 2.0F, 1.0F), ModelTransform.of(0F, 8F, 0F, 0F, 0F, 0F));
        p_torso.addChild("left_tail", ModelPartBuilder.create().uv(110, 0).cuboid(-2F, 0F, 0F, 4.0F, 13.0F, 1.0F), ModelTransform.of(2F, -1F, 2F, 0F, 0F, 0F));
        p_torso.addChild("right_tail", ModelPartBuilder.create().uv(110, 0).mirrored().cuboid(-2F, 0F, 0F, 4.0F, 13.0F, 1.0F).mirrored(false), ModelTransform.of(-2F, -1F, 2F, 0F, 0F, 0F));
        p_torso.addChild("keys", ModelPartBuilder.create().uv(100, 3).cuboid(-2F, 0F, -1.02F, 5.0F, 7.0F, 0.0F, FORE).cuboid(-2F, 0F, -0.98F, 5.0F, 7.0F, 0.0F, HIND), ModelTransform.of(-4F, -1F, -2F, 0F, 1.0821F, 0F));
        ModelPartData p_head = p_torso.addChild("head", ModelPartBuilder.create().uv(0, 12).cuboid(-5F, -1F, -5F, 10.0F, 1.0F, 10.0F).uv(76, 10).cuboid(-4F, -3F, -4F, 8.0F, 2.0F, 8.0F).uv(40, 20).cuboid(-5F, -6F, -5F, 10.0F, 3.0F, 10.0F).uv(80, 20).cuboid(-4F, -8F, -4F, 8.0F, 2.0F, 8.0F), ModelTransform.of(0F, -15F, 0F, 0F, 0F, 0F));
        p_head.addChild("eyes", ModelPartBuilder.create().uv(32, 8).cuboid(-3F, -3F, -4.07F, 6.0F, 2.0F, 0.0F, FORE).cuboid(-3F, -3F, -4.03F, 6.0F, 2.0F, 0.0F, HIND), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_head.addChild("knob", ModelPartBuilder.create().uv(120, 0).cuboid(-1F, -2F, -1F, 2.0F, 2.0F, 2.0F), ModelTransform.of(0F, -8F, 0F, 0F, 0F, 0F));
        ModelPartData p_left_arm = p_torso.addChild("left_arm", ModelPartBuilder.create().uv(112, 14).cuboid(-2F, -1F, -2F, 4.0F, 7.0F, 4.0F).uv(0, 23).cuboid(-2F, -2F, -3F, 5.0F, 2.0F, 6.0F), ModelTransform.of(6F, -12F, 0F, 0F, 0F, 0F));
        ModelPartData p_left_fore = p_left_arm.addChild("left_fore", ModelPartBuilder.create().uv(22, 23).cuboid(-2F, 0F, -2F, 4.0F, 6.0F, 4.0F), ModelTransform.of(0F, 6F, 0F, 0F, 0F, 0F));
        ModelPartData p_left_hand = p_left_fore.addChild("left_hand", ModelPartBuilder.create().uv(112, 25).cuboid(-2F, 0F, -2F, 4.0F, 3.0F, 4.0F), ModelTransform.of(0F, 6F, 0F, 0F, 0F, 0F));
        ModelPartData p_right_arm = p_torso.addChild("right_arm", ModelPartBuilder.create().uv(112, 14).mirrored().cuboid(-2F, -1F, -2F, 4.0F, 7.0F, 4.0F).mirrored(false).uv(0, 23).mirrored().cuboid(-3F, -2F, -3F, 5.0F, 2.0F, 6.0F).mirrored(false), ModelTransform.of(-6F, -12F, 0F, 0F, 0F, 0F));
        ModelPartData p_right_fore = p_right_arm.addChild("right_fore", ModelPartBuilder.create().uv(22, 23).mirrored().cuboid(-2F, 0F, -2F, 4.0F, 6.0F, 4.0F).mirrored(false), ModelTransform.of(0F, 6F, 0F, 0F, 0F, 0F));
        ModelPartData p_right_hand = p_right_fore.addChild("right_hand", ModelPartBuilder.create().uv(112, 25).mirrored().cuboid(-2F, 0F, -2F, 4.0F, 3.0F, 4.0F).mirrored(false), ModelTransform.of(0F, 6F, 0F, 0F, 0F, 0F));
        p_right_hand.addChild("finger", ModelPartBuilder.create().uv(120, 4).cuboid(-1F, 0F, -1F, 2.0F, 3.0F, 2.0F), ModelTransform.of(1F, 3F, 0F, 0F, 0F, 0F));
        ModelPartData p_watch = p_left_hand.addChild("watch", ModelPartBuilder.create().uv(40, 10).cuboid(-2F, -2F, -1F, 4.0F, 4.0F, 1.0F), ModelTransform.of(0F, 2F, -2F, 0F, 0F, 0F));
        p_watch.addChild("watch_lid", ModelPartBuilder.create().uv(120, 9).cuboid(-2F, -4F, -0.02F, 4.0F, 4.0F, 0.0F, FORE).cuboid(-2F, -4F, 0.02F, 4.0F, 4.0F, 0.0F, HIND), ModelTransform.of(0F, -2F, -1F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 128, 64);
    }

    static TexturedModelData bellhop() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_low = root.addChild("low", ModelPartBuilder.create().uv(0, 0).cuboid(-6F, -7F, -4F, 12.0F, 7.0F, 8.0F), ModelTransform.of(0F, 16F, 0F, 0F, 0F, 0F));
        p_low.addChild("tag", ModelPartBuilder.create().uv(40, 0).cuboid(-1F, 0F, -1F, 2.0F, 4.0F, 1.0F), ModelTransform.of(5F, -5F, -4F, 0F, 0F, 0.10472F));
        p_low.addChild("umbrella", ModelPartBuilder.create().uv(46, 0).cuboid(-1F, -12F, -1F, 2.0F, 12.0F, 2.0F).uv(54, 0).cuboid(-1F, -17F, 0F, 3.0F, 5.0F, 1.0F), ModelTransform.of(-4F, -1F, 5F, 0F, 0F, 0.15708F));
        ModelPartData p_mid = p_low.addChild("mid", ModelPartBuilder.create().uv(62, 0).cuboid(-5F, -6F, -3F, 10.0F, 6.0F, 6.0F), ModelTransform.of(0F, -7F, 0F, 0F, 0.10472F, 0F));
        ModelPartData p_sleeve = p_mid.addChild("sleeve", ModelPartBuilder.create().uv(94, 0).cuboid(-1F, 0F, -1F, 2.0F, 5.0F, 2.0F), ModelTransform.of(5F, -5F, 2F, 0F, 0F, -0.349066F));
        p_sleeve.addChild("sleeve_b", ModelPartBuilder.create().uv(102, 0).cuboid(-1F, 0F, -1F, 2.0F, 2.0F, 2.0F), ModelTransform.of(0F, 5F, 0F, 0F, 0F, 0.244346F));
        ModelPartData p_top = p_mid.addChild("top", ModelPartBuilder.create().uv(94, 7).cuboid(-5F, -3F, -3F, 10.0F, 3.0F, 6.0F), ModelTransform.of(0F, -6F, 0F, 0F, -0.0872665F, 0F));
        p_top.addChild("eyes", ModelPartBuilder.create().uv(110, 0).cuboid(-3F, -5F, -2.02F, 6.0F, 2.0F, 0.0F, FORE).cuboid(-3F, -5F, -1.98F, 6.0F, 2.0F, 0.0F, HIND), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_tie = p_top.addChild("tie", ModelPartBuilder.create().uv(122, 0).cuboid(-1F, 0F, -1F, 2.0F, 4.0F, 1.0F), ModelTransform.of(2F, -3F, -3F, -0.122173F, 0F, 0.0523599F));
        p_tie.addChild("tie_b", ModelPartBuilder.create().uv(110, 2).cuboid(-1F, 0F, -1F, 2.0F, 3.0F, 1.0F), ModelTransform.of(0F, 4F, 0F, 0.10472F, 0F, 0F));
        ModelPartData p_lid = p_top.addChild("lid", ModelPartBuilder.create().uv(54, 12).cuboid(-5F, -3F, -6F, 10.0F, 3.0F, 6.0F).uv(102, 6).cuboid(-5F, 0F, -6.02F, 10.0F, 1.0F, 0.0F, FORE).cuboid(-5F, 0F, -5.98F, 10.0F, 1.0F, 0.0F, HIND), ModelTransform.of(0F, -3F, 3F, 0F, 0F, 0F));
        p_lid.addChild("cap", ModelPartBuilder.create().uv(0, 15).cuboid(-3F, -3F, -3F, 6.0F, 3.0F, 6.0F), ModelTransform.of(1F, -3F, -3F, 0F, 0.191986F, 0.122173F));
        ModelPartData p_left_arm = p_mid.addChild("left_arm", ModelPartBuilder.create().uv(40, 14).cuboid(-1F, -1F, -2F, 3.0F, 6.0F, 3.0F), ModelTransform.of(6F, -5F, 0F, 0F, 0F, 0F));
        ModelPartData p_left_fore = p_left_arm.addChild("left_fore", ModelPartBuilder.create().uv(24, 15).cuboid(-1F, 0F, -2F, 3.0F, 5.0F, 3.0F), ModelTransform.of(0F, 5F, 0F, 0F, 0F, 0F));
        ModelPartData p_left_hand = p_left_fore.addChild("left_hand", ModelPartBuilder.create().uv(86, 16).cuboid(-1F, 0F, -2F, 3.0F, 3.0F, 3.0F), ModelTransform.of(0F, 5F, 0F, 0F, 0F, 0F));
        p_left_hand.addChild("left_finger0", ModelPartBuilder.create().uv(116, 2).cuboid(-0.5F, 0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-0.5F, 3F, -0.5F, 0F, 0F, 0F));
        p_left_hand.addChild("left_finger1", ModelPartBuilder.create().uv(116, 2).cuboid(-0.5F, 0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(0.5F, 3F, -0.5F, 0F, 0F, 0F));
        p_left_hand.addChild("left_finger2", ModelPartBuilder.create().uv(116, 2).cuboid(-0.5F, 0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(1.5F, 3F, -0.5F, 0F, 0F, 0F));
        ModelPartData p_left_leg = root.addChild("left_leg", ModelPartBuilder.create().uv(98, 16).cuboid(-2F, 0F, -2F, 4.0F, 3.0F, 4.0F), ModelTransform.of(3F, 16F, 0F, 0F, 0F, 0F));
        ModelPartData p_left_shin = p_left_leg.addChild("left_shin", ModelPartBuilder.create().uv(52, 21).cuboid(-2F, 0F, -2F, 4.0F, 3.0F, 4.0F), ModelTransform.of(0F, 3F, 0F, 0F, 0F, 0F));
        p_left_shin.addChild("left_foot", ModelPartBuilder.create().uv(68, 22).cuboid(-2F, 0F, -4F, 4.0F, 2.0F, 6.0F), ModelTransform.of(0F, 3F, 0F, 0F, 0F, 0F));
        ModelPartData p_right_arm = p_mid.addChild("right_arm", ModelPartBuilder.create().uv(40, 14).mirrored().cuboid(-2F, -1F, -2F, 3.0F, 6.0F, 3.0F).mirrored(false), ModelTransform.of(-6F, -5F, 0F, 0F, 0F, 0F));
        ModelPartData p_right_fore = p_right_arm.addChild("right_fore", ModelPartBuilder.create().uv(24, 15).mirrored().cuboid(-2F, 0F, -2F, 3.0F, 5.0F, 3.0F).mirrored(false), ModelTransform.of(0F, 5F, 0F, 0F, 0F, 0F));
        ModelPartData p_right_hand = p_right_fore.addChild("right_hand", ModelPartBuilder.create().uv(86, 16).mirrored().cuboid(-2F, 0F, -2F, 3.0F, 3.0F, 3.0F).mirrored(false), ModelTransform.of(0F, 5F, 0F, 0F, 0F, 0F));
        p_right_hand.addChild("right_finger0", ModelPartBuilder.create().uv(116, 2).mirrored().cuboid(-0.5F, 0F, -0.5F, 1.0F, 2.0F, 1.0F).mirrored(false), ModelTransform.of(0.5F, 3F, -0.5F, 0F, 0F, 0F));
        p_right_hand.addChild("right_finger1", ModelPartBuilder.create().uv(116, 2).mirrored().cuboid(-0.5F, 0F, -0.5F, 1.0F, 2.0F, 1.0F).mirrored(false), ModelTransform.of(-0.5F, 3F, -0.5F, 0F, 0F, 0F));
        p_right_hand.addChild("right_finger2", ModelPartBuilder.create().uv(116, 2).mirrored().cuboid(-0.5F, 0F, -0.5F, 1.0F, 2.0F, 1.0F).mirrored(false), ModelTransform.of(-1.5F, 3F, -0.5F, 0F, 0F, 0F));
        ModelPartData p_right_leg = root.addChild("right_leg", ModelPartBuilder.create().uv(98, 16).mirrored().cuboid(-2F, 0F, -2F, 4.0F, 3.0F, 4.0F).mirrored(false), ModelTransform.of(-3F, 16F, 0F, 0F, 0F, 0F));
        ModelPartData p_right_shin = p_right_leg.addChild("right_shin", ModelPartBuilder.create().uv(52, 21).mirrored().cuboid(-2F, 0F, -2F, 4.0F, 3.0F, 4.0F).mirrored(false), ModelTransform.of(0F, 3F, 0F, 0F, 0F, 0F));
        p_right_shin.addChild("right_foot", ModelPartBuilder.create().uv(68, 22).mirrored().cuboid(-2F, 0F, -4F, 4.0F, 2.0F, 6.0F).mirrored(false), ModelTransform.of(0F, 3F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 128, 64);
    }

    static TexturedModelData liftman() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_cap = root.addChild("cap", ModelPartBuilder.create().uv(0, 0).cuboid(-4F, -2F, -4F, 8.0F, 3.0F, 8.0F).uv(32, 0).cuboid(-5F, -4F, -5F, 10.0F, 2.0F, 10.0F), ModelTransform.of(0F, -3.4F, 0F, 0F, 0F, 0F));
        p_cap.addChild("peak", ModelPartBuilder.create().uv(72, 0).cuboid(-4F, -1F, -3F, 8.0F, 1.0F, 3.0F), ModelTransform.of(0F, 1F, -4F, 0.349066F, 0F, 0F));
        ModelPartData p_jacket = root.addChild("jacket", ModelPartBuilder.create().uv(94, 0).cuboid(-4F, 0F, -2F, 8.0F, 13.0F, 4.0F).uv(0, 11).cuboid(-3F, -2F, -3F, 6.0F, 2.0F, 6.0F), ModelTransform.of(0F, 2.2F, 0F, 0F, 0F, 0F));
        p_jacket.addChild("left_epaulette", ModelPartBuilder.create().uv(72, 4).cuboid(3F, -1F, -3F, 5.0F, 2.0F, 6.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_jacket.addChild("right_epaulette", ModelPartBuilder.create().uv(72, 4).mirrored().cuboid(-8F, -1F, -3F, 5.0F, 2.0F, 6.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_jacket.addChild("whistle", ModelPartBuilder.create().uv(118, 0).cuboid(-1F, 0F, -1F, 2.0F, 3.0F, 1.0F), ModelTransform.of(-2F, 8F, -2F, 0F, 0F, 0F));
        root.addChild("left_sleeve", ModelPartBuilder.create().uv(24, 12).cuboid(-2F, -1F, -2F, 4.0F, 7.0F, 4.0F), ModelTransform.of(6F, 3.6F, 0F, 0F, 0F, 0F));
        root.addChild("left_cuff", ModelPartBuilder.create().uv(40, 12).cuboid(-2F, 0F, -2F, 4.0F, 6.0F, 4.0F), ModelTransform.of(6F, 9.4F, 0F, 0F, 0F, 0F));
        ModelPartData p_left_hand = root.addChild("left_hand", ModelPartBuilder.create().uv(56, 12).cuboid(-2F, -1F, -1F, 4.0F, 4.0F, 3.0F), ModelTransform.of(6.5F, 9F, -2F, 0F, 0F, 0F));
        p_left_hand.addChild("left_finger0", ModelPartBuilder.create().uv(124, 0).cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-1.5F, 3F, 0.5F, 0F, 0F, 0F));
        p_left_hand.addChild("left_finger1", ModelPartBuilder.create().uv(124, 0).cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(0F, 3F, 0.5F, 0F, 0F, 0F));
        p_left_hand.addChild("left_finger2", ModelPartBuilder.create().uv(124, 0).cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(1.5F, 3F, 0.5F, 0F, 0F, 0F));
        p_left_hand.addChild("left_thumb", ModelPartBuilder.create().uv(118, 4).cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-2F, 0F, 0F, -0.191986F, 0F, 0.558505F));
        root.addChild("left_shoe", ModelPartBuilder.create().uv(70, 12).cuboid(-2F, -1F, -4F, 4.0F, 3.0F, 7.0F), ModelTransform.of(3F, 22F, 0F, 0F, 0F, 0F));
        root.addChild("right_sleeve", ModelPartBuilder.create().uv(24, 12).mirrored().cuboid(-2F, -1F, -2F, 4.0F, 7.0F, 4.0F).mirrored(false), ModelTransform.of(-6F, 3.6F, 0F, 0F, 0F, 0F));
        root.addChild("right_cuff", ModelPartBuilder.create().uv(40, 12).mirrored().cuboid(-2F, 0F, -2F, 4.0F, 6.0F, 4.0F).mirrored(false), ModelTransform.of(-6F, 9.4F, 0F, 0F, 0F, 0F));
        ModelPartData p_right_hand = root.addChild("right_hand", ModelPartBuilder.create().uv(56, 12).mirrored().cuboid(-2F, -1F, -1F, 4.0F, 4.0F, 3.0F).mirrored(false), ModelTransform.of(-6.5F, 9F, -2F, 0F, 0F, 0F));
        p_right_hand.addChild("right_finger0", ModelPartBuilder.create().uv(124, 0).mirrored().cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F).mirrored(false), ModelTransform.of(1.5F, 3F, 0.5F, 0F, 0F, 0F));
        p_right_hand.addChild("right_finger1", ModelPartBuilder.create().uv(124, 0).mirrored().cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F).mirrored(false), ModelTransform.of(-0F, 3F, 0.5F, 0F, 0F, 0F));
        p_right_hand.addChild("right_finger2", ModelPartBuilder.create().uv(124, 0).mirrored().cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F).mirrored(false), ModelTransform.of(-1.5F, 3F, 0.5F, 0F, 0F, 0F));
        p_right_hand.addChild("right_thumb", ModelPartBuilder.create().uv(118, 4).mirrored().cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F).mirrored(false), ModelTransform.of(2F, 0F, 0F, -0.191986F, 0F, -0.558505F));
        root.addChild("right_shoe", ModelPartBuilder.create().uv(70, 12).mirrored().cuboid(-2F, -1F, -4F, 4.0F, 3.0F, 7.0F).mirrored(false), ModelTransform.of(-3F, 22F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 128, 64);
    }

    static TexturedModelData cat() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_chest = root.addChild("chest", ModelPartBuilder.create().uv(0, 0).cuboid(-2F, -2F, -5F, 4.0F, 5.0F, 6.0F, new Dilation(0.1F)), ModelTransform.of(0F, 16.6F, -0.5F, 0F, 0F, 0F));
        p_chest.addChild("collar", ModelPartBuilder.create().uv(20, 0).cuboid(-2F, -3F, -5F, 4.0F, 4.0F, 1.0F, new Dilation(0.3F)).uv(30, 0).cuboid(-1F, 1F, -6F, 2.0F, 2.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_hips = p_chest.addChild("hips", ModelPartBuilder.create().uv(36, 0).cuboid(-2F, -2F, -1F, 4.0F, 5.0F, 7.0F), ModelTransform.of(0F, 0F, 1F, 0F, 0F, 0F));
        ModelPartData p_head = p_chest.addChild("head", ModelPartBuilder.create().uv(0, 11).cuboid(-2.5F, -3F, -3.5F, 5.0F, 4.0F, 5.0F).uv(20, 5).cuboid(-1.5F, -1F, -4.5F, 3.0F, 1.0F, 1.0F), ModelTransform.of(0F, -2.2F, -5F, 0F, 0F, 0F));
        p_head.addChild("jaw", ModelPartBuilder.create().uv(28, 5).cuboid(-1F, 0F, -2F, 2.0F, 1.0F, 2.0F), ModelTransform.of(0F, 0F, -2.4F, 0F, 0F, 0F));
        p_head.addChild("right_ear", ModelPartBuilder.create().uv(58, 0).cuboid(-1F, -2F, -0.5F, 2.0F, 2.0F, 1.0F), ModelTransform.of(-1.5F, -2.8F, -0.4F, 0F, 0F, 0F));
        p_chest.addChild("right_fore", ModelPartBuilder.create().uv(20, 7).cuboid(-1F, -0.6F, -1F, 2.0F, 6.0F, 2.0F), ModelTransform.of(-1.1F, 2F, -3.4F, 0F, 0F, 0F));
        ModelPartData p_right_hind = p_hips.addChild("right_hind", ModelPartBuilder.create().uv(28, 12).cuboid(-1F, -1.4F, -2F, 2.0F, 5.0F, 4.0F), ModelTransform.of(-1.1F, 1.2F, 3.6F, 0F, 0F, 0F));
        p_right_hind.addChild("right_paw", ModelPartBuilder.create().uv(40, 12).cuboid(-1F, -0.7F, -1F, 2.0F, 4.0F, 2.0F), ModelTransform.of(0F, 3F, 0.8F, 0F, 0F, 0F));
        p_head.addChild("left_ear", ModelPartBuilder.create().uv(58, 0).mirrored().cuboid(-1F, -2F, -0.5F, 2.0F, 2.0F, 1.0F).mirrored(false), ModelTransform.of(1.5F, -2.8F, -0.4F, 0F, 0F, 0F));
        p_chest.addChild("left_fore", ModelPartBuilder.create().uv(20, 7).mirrored().cuboid(-1F, -0.6F, -1F, 2.0F, 6.0F, 2.0F).mirrored(false), ModelTransform.of(1.1F, 2F, -3.4F, 0F, 0F, 0F));
        ModelPartData p_left_hind = p_hips.addChild("left_hind", ModelPartBuilder.create().uv(28, 12).mirrored().cuboid(-1F, -1.4F, -2F, 2.0F, 5.0F, 4.0F).mirrored(false), ModelTransform.of(1.1F, 1.2F, 3.6F, 0F, 0F, 0F));
        p_left_hind.addChild("left_paw", ModelPartBuilder.create().uv(40, 12).mirrored().cuboid(-1F, -0.7F, -1F, 2.0F, 4.0F, 2.0F).mirrored(false), ModelTransform.of(0F, 3F, 0.8F, 0F, 0F, 0F));
        ModelPartData p_tail = p_hips.addChild("tail", ModelPartBuilder.create().uv(48, 12).cuboid(-0.5F, -0.5F, 0F, 1.0F, 1.0F, 5.0F), ModelTransform.of(0F, -1.2F, 5.6F, 0F, 0F, 0F));
        ModelPartData p_tail_mid = p_tail.addChild("tail_mid", ModelPartBuilder.create().uv(40, 18).cuboid(-0.5F, -0.5F, 0F, 1.0F, 1.0F, 5.0F), ModelTransform.of(0F, 0F, 4F, 0F, 0F, 0F));
        p_tail_mid.addChild("tail_tip", ModelPartBuilder.create().uv(52, 18).cuboid(-0.5F, -0.5F, 0F, 1.0F, 1.0F, 4.0F), ModelTransform.of(0F, 0F, 4F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 64, 64);
    }

    static TexturedModelData dancer() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_he = root.addChild("he", ModelPartBuilder.create().uv(0, 0).cuboid(-4F, -12F, -2F, 8.0F, 12.0F, 4.0F), ModelTransform.of(0F, 12F, 6F, 0F, 0F, 0F));
        p_he.addChild("his_head", ModelPartBuilder.create().uv(24, 0).cuboid(-4F, -8F, -4F, 8.0F, 8.0F, 8.0F), ModelTransform.of(0F, -12F, 0F, 0F, 0F, 0F));
        p_he.addChild("his_right", ModelPartBuilder.create().uv(56, 0).cuboid(-3F, -2F, -2F, 3.0F, 12.0F, 4.0F), ModelTransform.of(-4F, -10F, 0F, 0F, 0F, 0F));
        p_he.addChild("his_left", ModelPartBuilder.create().uv(56, 0).mirrored().cuboid(0F, -2F, -2F, 3.0F, 12.0F, 4.0F).mirrored(false), ModelTransform.of(4F, -10F, 0F, 0F, 0F, 0F));
        p_he.addChild("his_tails", ModelPartBuilder.create().uv(70, 0).cuboid(-4F, 0F, 0F, 8.0F, 9.0F, 1.0F), ModelTransform.of(0F, -1F, 2F, 0F, 0F, 0F));
        p_he.addChild("his_leg_right", ModelPartBuilder.create().uv(88, 0).cuboid(-2F, 0F, -2F, 4.0F, 11.0F, 4.0F), ModelTransform.of(-2F, 0F, 0F, 0F, 0F, 0F));
        p_he.addChild("his_leg_left", ModelPartBuilder.create().uv(88, 0).mirrored().cuboid(-2F, 0F, -2F, 4.0F, 11.0F, 4.0F).mirrored(false), ModelTransform.of(2F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_she = root.addChild("she", ModelPartBuilder.create().uv(104, 0).cuboid(-3F, -10F, -2F, 6.0F, 10.0F, 4.0F), ModelTransform.of(0F, 12F, -5F, 0F, 0F, 0F));
        p_she.addChild("her_head", ModelPartBuilder.create().uv(70, 15).cuboid(-4F, -8F, -4F, 8.0F, 8.0F, 8.0F).uv(104, 14).cuboid(-2F, -10F, 1F, 4.0F, 3.0F, 4.0F), ModelTransform.of(0F, -10F, 0F, 0F, 0F, 0F));
        p_she.addChild("her_right", ModelPartBuilder.create().uv(0, 16).cuboid(-3F, -1F, -1F, 3.0F, 10.0F, 3.0F), ModelTransform.of(-3F, -9F, 0F, 0F, 0F, 0F));
        p_she.addChild("her_left", ModelPartBuilder.create().uv(0, 16).mirrored().cuboid(0F, -1F, -1F, 3.0F, 10.0F, 3.0F).mirrored(false), ModelTransform.of(3F, -9F, 0F, 0F, 0F, 0F));
        ModelPartData p_skirt = p_she.addChild("skirt", ModelPartBuilder.create().uv(12, 16).cuboid(-5F, 0F, -4F, 10.0F, 4.0F, 8.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_skirt.addChild("hem", ModelPartBuilder.create().uv(12, 28).cuboid(-7F, 0F, -6F, 14.0F, 8.0F, 12.0F), ModelTransform.of(0F, 4F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 128, 64);
    }

    static TexturedModelData robe() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("head", ModelPartBuilder.create(), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("hat", ModelPartBuilder.create(), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-4F, 0F, -2F, 8.0F, 12.0F, 4.0F, new Dilation(0.42F)).uv(24, 0).cuboid(-4F, -1F, -2F, 8.0F, 3.0F, 4.0F, new Dilation(0.72F)).uv(24, 7).cuboid(-4F, 9F, -2F, 8.0F, 2.0F, 4.0F, new Dilation(0.66F)), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("right_arm", ModelPartBuilder.create().uv(48, 6).cuboid(-3F, -2F, -2F, 4.0F, 11.0F, 4.0F, new Dilation(0.46F)).uv(24, 13).cuboid(-3F, 7F, -2F, 4.0F, 2.0F, 4.0F, new Dilation(0.72F)), ModelTransform.of(-5F, 2F, 0F, 0F, 0F, 0F));
        root.addChild("left_arm", ModelPartBuilder.create().uv(48, 6).mirrored().cuboid(-1F, -2F, -2F, 4.0F, 11.0F, 4.0F, new Dilation(0.46F)).mirrored(false).uv(24, 13).mirrored().cuboid(-1F, 7F, -2F, 4.0F, 2.0F, 4.0F, new Dilation(0.72F)).mirrored(false), ModelTransform.of(5F, 2F, 0F, 0F, 0F, 0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(0, 16).cuboid(-2F, -1F, -2F, 4.0F, 9.0F, 4.0F, new Dilation(0.52F)), ModelTransform.of(-1.9F, 12F, 0F, 0F, 0F, 0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(0, 16).mirrored().cuboid(-2F, -1F, -2F, 4.0F, 9.0F, 4.0F, new Dilation(0.5F)).mirrored(false), ModelTransform.of(1.9F, 12F, 0F, 0F, 0F, 0F));
        p_body.addChild("tie", ModelPartBuilder.create().uv(48, 0).cuboid(-1F, 0F, -1F, 3.0F, 2.0F, 1.0F).uv(56, 0).cuboid(0F, 2F, -1F, 2.0F, 5.0F, 1.0F), ModelTransform.of(0F, 9F, -2.4F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 64, 64);
    }

    static TexturedModelData slippers() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("head", ModelPartBuilder.create(), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("hat", ModelPartBuilder.create(), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("body", ModelPartBuilder.create(), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("right_arm", ModelPartBuilder.create(), ModelTransform.of(-5F, 2F, 0F, 0F, 0F, 0F));
        root.addChild("left_arm", ModelPartBuilder.create(), ModelTransform.of(5F, 2F, 0F, 0F, 0F, 0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(0, 0).cuboid(-2F, 11F, -3.4F, 4.0F, 1.0F, 6.0F, new Dilation(0.22F)).uv(0, 7).cuboid(-2F, 9F, -3.4F, 4.0F, 2.0F, 4.0F, new Dilation(0.3F)), ModelTransform.of(-1.9F, 12F, 0F, 0F, 0F, 0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(0, 0).mirrored().cuboid(-2F, 11F, -3.4F, 4.0F, 1.0F, 6.0F, new Dilation(0.2F)).mirrored(false).uv(0, 7).mirrored().cuboid(-2F, 9F, -3.4F, 4.0F, 2.0F, 4.0F, new Dilation(0.28F)).mirrored(false), ModelTransform.of(1.9F, 12F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 32, 32);
    }

    static TexturedModelData livery_cap() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-4F, -9F, -4F, 8.0F, 3.0F, 8.0F, new Dilation(0.62F)).uv(0, 11).cuboid(-5F, -11F, -5F, 10.0F, 2.0F, 10.0F, new Dilation(0.3F)), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("hat", ModelPartBuilder.create(), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("body", ModelPartBuilder.create(), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("right_arm", ModelPartBuilder.create(), ModelTransform.of(-5F, 2F, 0F, 0F, 0F, 0F));
        root.addChild("left_arm", ModelPartBuilder.create(), ModelTransform.of(5F, 2F, 0F, 0F, 0F, 0F));
        root.addChild("right_leg", ModelPartBuilder.create(), ModelTransform.of(-1.9F, 12F, 0F, 0F, 0F, 0F));
        root.addChild("left_leg", ModelPartBuilder.create(), ModelTransform.of(1.9F, 12F, 0F, 0F, 0F, 0F));
        p_head.addChild("peak", ModelPartBuilder.create().uv(32, 0).cuboid(-4F, 0F, -3F, 8.0F, 1.0F, 3.0F), ModelTransform.of(0F, -6.7F, -4.4F, 0.349066F, 0F, 0F));
        return TexturedModelData.of(data, 64, 32);
    }

    static TexturedModelData livery_coat() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("head", ModelPartBuilder.create(), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("hat", ModelPartBuilder.create(), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-4F, 0F, -2F, 8.0F, 12.0F, 4.0F, new Dilation(0.44F)).uv(24, 0).cuboid(-3F, -1F, -2F, 6.0F, 2.0F, 4.0F, new Dilation(0.6F)).uv(24, 6).cuboid(-4F, 10F, -2F, 8.0F, 2.0F, 4.0F, new Dilation(0.66F)), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("right_arm", ModelPartBuilder.create().uv(48, 10).cuboid(-3F, -2F, -2F, 4.0F, 11.0F, 4.0F, new Dilation(0.48F)).uv(24, 12).cuboid(-3F, 6F, -2F, 4.0F, 2.0F, 4.0F, new Dilation(0.74F)).uv(0, 16).cuboid(-4F, -3F, -3F, 5.0F, 2.0F, 6.0F), ModelTransform.of(-5F, 2F, 0F, 0F, 0F, 0F));
        root.addChild("left_arm", ModelPartBuilder.create().uv(48, 10).mirrored().cuboid(-1F, -2F, -2F, 4.0F, 11.0F, 4.0F, new Dilation(0.48F)).mirrored(false).uv(24, 12).mirrored().cuboid(-1F, 6F, -2F, 4.0F, 2.0F, 4.0F, new Dilation(0.74F)).mirrored(false).uv(0, 16).mirrored().cuboid(-1F, -3F, -3F, 5.0F, 2.0F, 6.0F).mirrored(false), ModelTransform.of(5F, 2F, 0F, 0F, 0F, 0F));
        root.addChild("right_leg", ModelPartBuilder.create(), ModelTransform.of(-1.9F, 12F, 0F, 0F, 0F, 0F));
        root.addChild("left_leg", ModelPartBuilder.create(), ModelTransform.of(1.9F, 12F, 0F, 0F, 0F, 0F));
        p_body.addChild("right_tail", ModelPartBuilder.create().uv(48, 0).cuboid(-2F, 0F, -0.5F, 4.0F, 9.0F, 1.0F), ModelTransform.of(-2F, 12F, 2.2F, 0F, 0F, 0F));
        p_body.addChild("left_tail", ModelPartBuilder.create().uv(48, 0).mirrored().cuboid(-2F, 0F, -0.5F, 4.0F, 9.0F, 1.0F).mirrored(false), ModelTransform.of(2F, 12F, 2.2F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 64, 64);
    }

    static TexturedModelData livery_trousers() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("head", ModelPartBuilder.create(), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("hat", ModelPartBuilder.create(), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-4F, 8F, -2F, 8.0F, 4.0F, 4.0F, new Dilation(0.3F)), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("right_arm", ModelPartBuilder.create(), ModelTransform.of(-5F, 2F, 0F, 0F, 0F, 0F));
        root.addChild("left_arm", ModelPartBuilder.create(), ModelTransform.of(5F, 2F, 0F, 0F, 0F, 0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(0, 8).cuboid(-2F, 0F, -2F, 4.0F, 11.0F, 4.0F, new Dilation(0.28F)), ModelTransform.of(-1.9F, 12F, 0F, 0F, 0F, 0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(0, 8).mirrored().cuboid(-2F, 0F, -2F, 4.0F, 11.0F, 4.0F, new Dilation(0.26F)).mirrored(false), ModelTransform.of(1.9F, 12F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 32, 32);
    }

    static TexturedModelData livery_shoes() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("head", ModelPartBuilder.create(), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("hat", ModelPartBuilder.create(), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("body", ModelPartBuilder.create(), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("right_arm", ModelPartBuilder.create(), ModelTransform.of(-5F, 2F, 0F, 0F, 0F, 0F));
        root.addChild("left_arm", ModelPartBuilder.create(), ModelTransform.of(5F, 2F, 0F, 0F, 0F, 0F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(0, 0).cuboid(-2F, 10F, -3F, 4.0F, 2.0F, 6.0F, new Dilation(0.34F)).uv(0, 8).cuboid(-2F, 8F, -2F, 4.0F, 3.0F, 4.0F, new Dilation(0.52F)), ModelTransform.of(-1.9F, 12F, 0F, 0F, 0F, 0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(0, 0).mirrored().cuboid(-2F, 10F, -3F, 4.0F, 2.0F, 6.0F, new Dilation(0.32F)).mirrored(false).uv(0, 8).mirrored().cuboid(-2F, 8F, -2F, 4.0F, 3.0F, 4.0F, new Dilation(0.5F)).mirrored(false), ModelTransform.of(1.9F, 12F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 32, 32);
    }

    static TexturedModelData cover() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("cover", ModelPartBuilder.create().uv(0, 0).cuboid(-7.5F, -3F, 0F, 15.0F, 3.0F, 22.0F).uv(0, 25).cuboid(-5F, -5F, 1F, 10.0F, 2.0F, 19.0F).uv(74, 0).cuboid(-3F, -6F, 15F, 6.0F, 1.0F, 4.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("sheet", ModelPartBuilder.create().uv(94, 0).cuboid(-7.5F, -4F, -2F, 15.0F, 4.0F, 2.0F).uv(74, 6).cuboid(-5F, -5F, -1F, 10.0F, 1.0F, 2.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 128, 64);
    }

    static TexturedModelData sign() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("card", ModelPartBuilder.create().uv(0, 0).cuboid(-2.5F, 2F, -0.5F, 5.0F, 8.0F, 1.0F, new Dilation(-0.05F)), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("cord", ModelPartBuilder.create().uv(12, 0).cuboid(-1.5F, 0F, -0.02F, 3.0F, 2.0F, 0.0F, FORE).cuboid(-1.5F, 0F, 0.02F, 3.0F, 2.0F, 0.0F, HIND), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 32, 16);
    }
}
