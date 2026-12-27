package com.windykindy49.dreamrift.quiet.client;

import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;

/** Written by tools/quiet_mobs.py, which draws the skins as well: the forms of whoever comes by night. Not to be edited by hand. */
final class QuietForms {
    private QuietForms() {
    }

    static TexturedModelData mosquito() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-2.5F, -3F, -3F, 5.0F, 5.0F, 6.0F), ModelTransform.of(0F, 13F, 0F, 0F, 0F, 0F));
        p_body.addChild("hump", ModelPartBuilder.create().uv(22, 0).cuboid(-2F, -2.2F, -2F, 4.0F, 2.0F, 4.0F), ModelTransform.of(0F, -2.2F, -0.4F, 0.244346F, 0F, 0F));
        ModelPartData p_head = p_body.addChild("head", ModelPartBuilder.create().uv(38, 0).cuboid(-0.5F, -0.5F, -0.8F, 1.0F, 1.0F, 1.0F).uv(42, 0).cuboid(-1F, -1.2F, -3F, 2.0F, 2.0F, 3.0F).uv(52, 0).cuboid(0.3F, -1.8F, -3.3F, 2.0F, 3.0F, 3.0F).uv(52, 0).mirrored().cuboid(-2.3F, -1.8F, -3.3F, 2.0F, 3.0F, 3.0F).mirrored(false), ModelTransform.of(0F, 0.4F, -3F, 0.349066F, 0F, 0F));
        p_head.addChild("sting", ModelPartBuilder.create().uv(22, 6).cuboid(-0.5F, -0.5F, -10F, 1.0F, 1.0F, 10.0F, new Dilation(-0.18F)), ModelTransform.of(0F, 0.9F, -2.8F, 0.523599F, 0F, 0F));
        p_head.addChild("feeler_l", ModelPartBuilder.create().uv(44, 6).cuboid(-1F, 0F, -6F, 3.0F, 0.0F, 6.0F), ModelTransform.of(0.7F, -1.3F, -2.9F, -0.523599F, -0.453786F, 0F));
        p_head.addChild("feeler_r", ModelPartBuilder.create().uv(44, 6).mirrored().cuboid(-2F, 0F, -6F, 3.0F, 0.0F, 6.0F).mirrored(false), ModelTransform.of(-0.7F, -1.3F, -2.9F, -0.523599F, 0.453786F, 0F));
        ModelPartData p_belly_a = p_body.addChild("belly_a", ModelPartBuilder.create().uv(0, 11).cuboid(-1.5F, -1.5F, 0F, 3.0F, 3.0F, 5.0F), ModelTransform.of(0F, 0F, 2.6F, -0.523599F, 0F, 0F));
        ModelPartData p_belly_b = p_belly_a.addChild("belly_b", ModelPartBuilder.create().uv(44, 12).cuboid(-1.5F, -1.5F, 0F, 3.0F, 3.0F, 4.0F, new Dilation(-0.12F)), ModelTransform.of(0F, 0.1F, 4.8F, -0.15708F, 0F, 0F));
        p_belly_b.addChild("belly_c", ModelPartBuilder.create().uv(16, 17).cuboid(-1F, -1F, 0F, 2.0F, 2.0F, 3.0F), ModelTransform.of(0F, 0.1F, 3.7F, -0.15708F, 0F, 0F));
        p_body.addChild("wing_l", ModelPartBuilder.create().uv(26, 19).cuboid(0F, 0F, -2F, 14.0F, 0.0F, 5.0F), ModelTransform.of(1.2F, -3.6F, -0.6F, 0F, 0F, 0F));
        p_body.addChild("wing_r", ModelPartBuilder.create().uv(26, 19).mirrored().cuboid(-14F, 0F, -2F, 14.0F, 0.0F, 5.0F).mirrored(false), ModelTransform.of(-1.2F, -3.6F, -0.6F, 0F, 0F, 0F));
        ModelPartData p_leg0_l = p_body.addChild("leg0_l", ModelPartBuilder.create().uv(26, 17).cuboid(0F, -0.5F, -0.5F, 8.0F, 1.0F, 1.0F, new Dilation(-0.24F)), ModelTransform.of(2F, 1.4F, -1.9F, 0F, 0F, 0F));
        ModelPartData p_shin0_l = p_leg0_l.addChild("shin0_l", ModelPartBuilder.create().uv(0, 22).cuboid(0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F, new Dilation(-0.24F)), ModelTransform.of(7.6F, 0F, 0F, 0F, 0F, 0F));
        p_shin0_l.addChild("foot0_l", ModelPartBuilder.create().uv(0, 19).cuboid(0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F, new Dilation(-0.24F)), ModelTransform.of(8.6F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_leg0_r = p_body.addChild("leg0_r", ModelPartBuilder.create().uv(26, 17).mirrored().cuboid(-8F, -0.5F, -0.5F, 8.0F, 1.0F, 1.0F, new Dilation(-0.24F)).mirrored(false), ModelTransform.of(-2F, 1.4F, -1.9F, 0F, 0F, 0F));
        ModelPartData p_shin0_r = p_leg0_r.addChild("shin0_r", ModelPartBuilder.create().uv(0, 22).mirrored().cuboid(-9F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F, new Dilation(-0.24F)).mirrored(false), ModelTransform.of(-7.6F, 0F, 0F, 0F, 0F, 0F));
        p_shin0_r.addChild("foot0_r", ModelPartBuilder.create().uv(0, 19).mirrored().cuboid(-6F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F, new Dilation(-0.24F)).mirrored(false), ModelTransform.of(-8.6F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_leg1_l = p_body.addChild("leg1_l", ModelPartBuilder.create().uv(26, 17).cuboid(0F, -0.5F, -0.5F, 8.0F, 1.0F, 1.0F, new Dilation(-0.24F)), ModelTransform.of(2F, 1.4F, 0F, 0F, 0F, 0F));
        ModelPartData p_shin1_l = p_leg1_l.addChild("shin1_l", ModelPartBuilder.create().uv(0, 22).cuboid(0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F, new Dilation(-0.24F)), ModelTransform.of(7.6F, 0F, 0F, 0F, 0F, 0F));
        p_shin1_l.addChild("foot1_l", ModelPartBuilder.create().uv(0, 19).cuboid(0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F, new Dilation(-0.24F)), ModelTransform.of(8.6F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_leg1_r = p_body.addChild("leg1_r", ModelPartBuilder.create().uv(26, 17).mirrored().cuboid(-8F, -0.5F, -0.5F, 8.0F, 1.0F, 1.0F, new Dilation(-0.24F)).mirrored(false), ModelTransform.of(-2F, 1.4F, 0F, 0F, 0F, 0F));
        ModelPartData p_shin1_r = p_leg1_r.addChild("shin1_r", ModelPartBuilder.create().uv(0, 22).mirrored().cuboid(-9F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F, new Dilation(-0.24F)).mirrored(false), ModelTransform.of(-7.6F, 0F, 0F, 0F, 0F, 0F));
        p_shin1_r.addChild("foot1_r", ModelPartBuilder.create().uv(0, 19).mirrored().cuboid(-6F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F, new Dilation(-0.24F)).mirrored(false), ModelTransform.of(-8.6F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_leg2_l = p_body.addChild("leg2_l", ModelPartBuilder.create().uv(26, 17).cuboid(0F, -0.5F, -0.5F, 8.0F, 1.0F, 1.0F, new Dilation(-0.24F)), ModelTransform.of(2F, 1.4F, 1.8F, 0F, 0F, 0F));
        ModelPartData p_shin2_l = p_leg2_l.addChild("shin2_l", ModelPartBuilder.create().uv(0, 22).cuboid(0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F, new Dilation(-0.24F)), ModelTransform.of(7.6F, 0F, 0F, 0F, 0F, 0F));
        p_shin2_l.addChild("foot2_l", ModelPartBuilder.create().uv(0, 19).cuboid(0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F, new Dilation(-0.24F)), ModelTransform.of(8.6F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_leg2_r = p_body.addChild("leg2_r", ModelPartBuilder.create().uv(26, 17).mirrored().cuboid(-8F, -0.5F, -0.5F, 8.0F, 1.0F, 1.0F, new Dilation(-0.24F)).mirrored(false), ModelTransform.of(-2F, 1.4F, 1.8F, 0F, 0F, 0F));
        ModelPartData p_shin2_r = p_leg2_r.addChild("shin2_r", ModelPartBuilder.create().uv(0, 22).mirrored().cuboid(-9F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F, new Dilation(-0.24F)).mirrored(false), ModelTransform.of(-7.6F, 0F, 0F, 0F, 0F, 0F));
        p_shin2_r.addChild("foot2_r", ModelPartBuilder.create().uv(0, 19).mirrored().cuboid(-6F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F, new Dilation(-0.24F)).mirrored(false), ModelTransform.of(-8.6F, 0F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 64, 64);
    }

    static TexturedModelData drop() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-4F, -1F, -4F, 8.0F, 1.0F, 8.0F).uv(32, 0).cuboid(-5F, -9F, -6F, 10.0F, 8.0F, 12.0F).uv(76, 0).cuboid(-6F, -9F, -5F, 12.0F, 8.0F, 10.0F), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        ModelPartData p_neck = p_body.addChild("neck", ModelPartBuilder.create().uv(76, 18).cuboid(-4.5F, -1F, -4.5F, 9.0F, 1.0F, 9.0F).uv(0, 9).cuboid(-3F, -2F, -3F, 6.0F, 1.0F, 6.0F), ModelTransform.of(0F, -9F, 0F, 0F, 0F, 0F));
        ModelPartData p_throat = p_neck.addChild("throat", ModelPartBuilder.create().uv(0, 16).cuboid(-1.5F, -1.6F, -1.5F, 3.0F, 2.0F, 3.0F), ModelTransform.of(0F, -2F, 0F, 0F, 0F, 0.0872665F));
        p_throat.addChild("tip", ModelPartBuilder.create().uv(120, 0).cuboid(-0.5F, -2.2F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(0F, -1.6F, 0F, 0F, 0F, 0.279253F));
        p_body.addChild("room", ModelPartBuilder.create().uv(12, 20).cuboid(-3.5F, -3F, -3.5F, 7.0F, 6.0F, 7.0F), ModelTransform.of(0F, -4.8F, 0F, 0F, 0F, 0F));
        p_body.addChild("eye_l", ModelPartBuilder.create().uv(120, 4).cuboid(-1F, -1.5F, 0F, 2.0F, 3.0F, 1.0F), ModelTransform.of(2.5F, -4.6F, -6.04F, 0F, 0F, 0F));
        p_body.addChild("eye_r", ModelPartBuilder.create().uv(120, 4).mirrored().cuboid(-1F, -1.5F, 0F, 2.0F, 3.0F, 1.0F).mirrored(false), ModelTransform.of(-2.5F, -4.6F, -6.04F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 128, 64);
    }

    static TexturedModelData quilt() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_all = root.addChild("all", ModelPartBuilder.create(), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_seg0 = p_all.addChild("seg0", ModelPartBuilder.create().uv(0, 0).cuboid(-9F, -1F, -2.5F, 18.0F, 2.0F, 5.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_seg0.addChild("hem0_l", ModelPartBuilder.create().uv(46, 0).cuboid(0F, -0.5F, -2.5F, 4.0F, 1.0F, 5.0F), ModelTransform.of(8.6F, -0.4F, 0F, 0F, 0F, 0F));
        p_seg0.addChild("hem0_r", ModelPartBuilder.create().uv(46, 0).mirrored().cuboid(-4F, -0.5F, -2.5F, 4.0F, 1.0F, 5.0F).mirrored(false), ModelTransform.of(-8.6F, -0.4F, 0F, 0F, 0F, 0F));
        ModelPartData p_seg1 = p_all.addChild("seg1", ModelPartBuilder.create().uv(0, 7).cuboid(-9F, -1F, -2.5F, 18.0F, 2.0F, 5.0F), ModelTransform.of(0F, 0F, 5F, 0F, 0F, 0F));
        p_seg1.addChild("hem1_l", ModelPartBuilder.create().uv(46, 0).cuboid(0F, -0.5F, -2.5F, 4.0F, 1.0F, 5.0F), ModelTransform.of(8.6F, -0.4F, 0F, 0F, 0F, 0F));
        p_seg1.addChild("hem1_r", ModelPartBuilder.create().uv(46, 0).mirrored().cuboid(-4F, -0.5F, -2.5F, 4.0F, 1.0F, 5.0F).mirrored(false), ModelTransform.of(-8.6F, -0.4F, 0F, 0F, 0F, 0F));
        ModelPartData p_seg2 = p_all.addChild("seg2", ModelPartBuilder.create().uv(0, 14).cuboid(-9F, -1F, -2.5F, 18.0F, 2.0F, 5.0F), ModelTransform.of(0F, 0F, 10F, 0F, 0F, 0F));
        p_seg2.addChild("hem2_l", ModelPartBuilder.create().uv(46, 0).cuboid(0F, -0.5F, -2.5F, 4.0F, 1.0F, 5.0F), ModelTransform.of(8.6F, -0.4F, 0F, 0F, 0F, 0F));
        p_seg2.addChild("hem2_r", ModelPartBuilder.create().uv(46, 0).mirrored().cuboid(-4F, -0.5F, -2.5F, 4.0F, 1.0F, 5.0F).mirrored(false), ModelTransform.of(-8.6F, -0.4F, 0F, 0F, 0F, 0F));
        ModelPartData p_seg3 = p_all.addChild("seg3", ModelPartBuilder.create().uv(0, 21).cuboid(-9F, -1F, -2.5F, 18.0F, 2.0F, 5.0F), ModelTransform.of(0F, 0F, 15F, 0F, 0F, 0F));
        p_seg3.addChild("hem3_l", ModelPartBuilder.create().uv(46, 0).cuboid(0F, -0.5F, -2.5F, 4.0F, 1.0F, 5.0F), ModelTransform.of(8.6F, -0.4F, 0F, 0F, 0F, 0F));
        p_seg3.addChild("hem3_r", ModelPartBuilder.create().uv(46, 0).mirrored().cuboid(-4F, -0.5F, -2.5F, 4.0F, 1.0F, 5.0F).mirrored(false), ModelTransform.of(-8.6F, -0.4F, 0F, 0F, 0F, 0F));
        ModelPartData p_seg4 = p_all.addChild("seg4", ModelPartBuilder.create().uv(0, 28).cuboid(-9F, -1F, -2.5F, 18.0F, 2.0F, 5.0F), ModelTransform.of(0F, 0F, 20F, 0F, 0F, 0F));
        p_seg4.addChild("hem4_l", ModelPartBuilder.create().uv(46, 0).cuboid(0F, -0.5F, -2.5F, 4.0F, 1.0F, 5.0F), ModelTransform.of(8.6F, -0.4F, 0F, 0F, 0F, 0F));
        p_seg4.addChild("hem4_r", ModelPartBuilder.create().uv(46, 0).mirrored().cuboid(-4F, -0.5F, -2.5F, 4.0F, 1.0F, 5.0F).mirrored(false), ModelTransform.of(-8.6F, -0.4F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 64, 64);
    }

    static TexturedModelData creak() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_hips = root.addChild("hips", ModelPartBuilder.create(), ModelTransform.of(0F, 11F, 0F, 0F, 0F, 0F));
        ModelPartData p_body = p_hips.addChild("body", ModelPartBuilder.create().uv(30, 0).cuboid(-4.5F, -9F, 0.9F, 9.0F, 2.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0.10472F, 0F, 0F));
        p_body.addChild("board0", ModelPartBuilder.create().uv(0, 0).cuboid(-1.5F, -11F, 0F, 3.0F, 11.0F, 2.0F), ModelTransform.of(-2.7F, 0F, -0.9F, 0F, 0F, 0.0523599F));
        p_body.addChild("board1", ModelPartBuilder.create().uv(10, 0).cuboid(-1.5F, -12F, 0F, 3.0F, 12.0F, 2.0F), ModelTransform.of(0.1F, 0F, -1.3F, 0F, 0F, -0.0349066F));
        p_body.addChild("board2", ModelPartBuilder.create().uv(20, 0).cuboid(-1.5F, -11F, 0F, 3.0F, 11.0F, 2.0F), ModelTransform.of(3F, 0F, -0.8F, 0F, 0F, 0.0349066F));
        p_body.addChild("head", ModelPartBuilder.create().uv(50, 0).cuboid(-1F, -2F, -0.5F, 2.0F, 3.0F, 1.0F).uv(30, 3).cuboid(-3.5F, -7.5F, -1.2F, 7.0F, 6.0F, 2.0F), ModelTransform.of(0.3F, -11.6F, -0.4F, 0F, 0F, 0.0872665F));
        ModelPartData p_arm_l = p_body.addChild("arm_l", ModelPartBuilder.create().uv(56, 0).cuboid(-1F, -0.5F, -0.5F, 2.0F, 9.0F, 1.0F), ModelTransform.of(4.4F, -10.4F, 0F, 0.0698132F, 0F, -0.122173F));
        p_arm_l.addChild("fore_l", ModelPartBuilder.create().uv(48, 4).cuboid(-1F, 0F, -0.6F, 2.0F, 9.0F, 1.0F).uv(54, 10).cuboid(-1F, 8.6F, -0.1F, 2.0F, 4.0F, 0.0F), ModelTransform.of(0F, 8F, 0F, -0.279253F, 0F, 0.0523599F));
        ModelPartData p_leg_l = p_hips.addChild("leg_l", ModelPartBuilder.create().uv(30, 11).cuboid(-1F, 0F, -1F, 2.0F, 7.0F, 2.0F), ModelTransform.of(2F, -0.5F, 0F, 0F, 0F, -0.0349066F));
        ModelPartData p_shin_l = p_leg_l.addChild("shin_l", ModelPartBuilder.create().uv(58, 10).cuboid(-1F, 0F, -0.6F, 2.0F, 6.0F, 1.0F), ModelTransform.of(0F, 6.6F, 0F, 0.0523599F, 0F, 0.0349066F));
        p_shin_l.addChild("foot_l", ModelPartBuilder.create().uv(0, 14).cuboid(-1.5F, 0F, -5F, 3.0F, 1.0F, 7.0F), ModelTransform.of(0F, 5.9F, 0F, -0.0523599F, -0.139626F, 0F));
        ModelPartData p_arm_r = p_body.addChild("arm_r", ModelPartBuilder.create().uv(56, 0).mirrored().cuboid(-1F, -0.5F, -0.5F, 2.0F, 9.0F, 1.0F).mirrored(false), ModelTransform.of(-4.4F, -10.4F, 0F, 0.0698132F, 0F, 0.122173F));
        p_arm_r.addChild("fore_r", ModelPartBuilder.create().uv(48, 4).mirrored().cuboid(-1F, 0F, -0.6F, 2.0F, 9.0F, 1.0F).mirrored(false).uv(54, 10).mirrored().cuboid(-1F, 8.6F, -0.1F, 2.0F, 4.0F, 0.0F).mirrored(false), ModelTransform.of(0F, 8F, 0F, -0.279253F, 0F, -0.0523599F));
        ModelPartData p_leg_r = p_hips.addChild("leg_r", ModelPartBuilder.create().uv(30, 11).mirrored().cuboid(-1F, 0F, -1F, 2.0F, 7.0F, 2.0F).mirrored(false), ModelTransform.of(-2F, -0.5F, 0F, 0F, 0F, 0.0349066F));
        ModelPartData p_shin_r = p_leg_r.addChild("shin_r", ModelPartBuilder.create().uv(58, 10).mirrored().cuboid(-1F, 0F, -0.6F, 2.0F, 6.0F, 1.0F).mirrored(false), ModelTransform.of(0F, 6.6F, 0F, 0.0523599F, 0F, -0.0349066F));
        p_shin_r.addChild("foot_r", ModelPartBuilder.create().uv(0, 14).mirrored().cuboid(-1.5F, 0F, -5F, 3.0F, 1.0F, 7.0F).mirrored(false), ModelTransform.of(0F, 5.9F, 0F, -0.0523599F, 0.139626F, 0F));
        return TexturedModelData.of(data, 64, 64);
    }

    static TexturedModelData thought() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("heart", ModelPartBuilder.create().uv(0, 0).cuboid(-3.5F, -3.5F, -3.5F, 7.0F, 7.0F, 7.0F), ModelTransform.of(0F, 16F, 0F, 0.314159F, 0.523599F, 0.20944F));
        root.addChild("cage", ModelPartBuilder.create().uv(28, 0).cuboid(-5F, -5F, -5F, 10.0F, 10.0F, 10.0F), ModelTransform.of(0F, 16F, 0F, -0.418879F, 0.244346F, 0.663225F));
        root.addChild("loop0", ModelPartBuilder.create().uv(68, 0).cuboid(-8F, -8F, 0F, 16.0F, 16.0F, 0.0F), ModelTransform.of(0F, 16F, 0F, 0F, 0F, 0F));
        root.addChild("loop1", ModelPartBuilder.create().uv(68, 16).cuboid(-8F, -8F, 0F, 16.0F, 16.0F, 0.0F), ModelTransform.of(0F, 16F, 0F, 0F, 1.5708F, 0F));
        root.addChild("loop2", ModelPartBuilder.create().uv(0, 20).cuboid(-8F, -8F, 0F, 16.0F, 16.0F, 0.0F), ModelTransform.of(0F, 16F, 0F, 1.5708F, 0F, 0F));
        return TexturedModelData.of(data, 128, 64);
    }

    static TexturedModelData alarm() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-5F, -2F, -2F, 10.0F, 4.0F, 4.0F).uv(28, 0).cuboid(-4F, -4F, -2F, 8.0F, 8.0F, 4.0F, new Dilation(0.012F)).uv(0, 8).cuboid(-2F, -5F, -2F, 4.0F, 10.0F, 4.0F, new Dilation(0.024F)), ModelTransform.of(0F, 15.2F, 0F, 0F, 0F, 0F));
        p_body.addChild("dial", ModelPartBuilder.create().uv(16, 12).cuboid(-4F, -4F, 0F, 8.0F, 8.0F, 0.0F), ModelTransform.of(0F, 0F, -2.06F, 0F, 0F, 0F));
        p_body.addChild("hour", ModelPartBuilder.create().uv(52, 0).cuboid(-0.5F, -2.4F, 0F, 1.0F, 3.0F, 0.0F), ModelTransform.of(0F, 0.3F, -2.12F, 0F, 0F, 0F));
        p_body.addChild("minute", ModelPartBuilder.create().uv(54, 0).cuboid(-0.5F, -3.4F, 0F, 1.0F, 4.0F, 0.0F), ModelTransform.of(0F, 0.3F, -2.16F, 0F, 0F, 0F));
        p_body.addChild("bell_l", ModelPartBuilder.create().uv(56, 0).cuboid(-0.5F, -1F, -0.5F, 1.0F, 1.0F, 1.0F).uv(32, 12).cuboid(-2F, -2.6F, -2F, 4.0F, 2.0F, 4.0F).uv(56, 2).cuboid(-1F, -3.5F, -1F, 2.0F, 1.0F, 2.0F), ModelTransform.of(2.9F, -4.3F, 0F, 0F, 0F, 0.471239F));
        root.addChild("leg_l", ModelPartBuilder.create().uv(52, 4).cuboid(-0.5F, 0F, -0.5F, 1.0F, 4.0F, 1.0F).uv(48, 12).cuboid(-1.5F, 3F, -2.5F, 3.0F, 2.0F, 4.0F), ModelTransform.of(2.1F, 19.2F, 0.2F, 0F, 0F, 0F));
        p_body.addChild("bell_r", ModelPartBuilder.create().uv(56, 0).mirrored().cuboid(-0.5F, -1F, -0.5F, 1.0F, 1.0F, 1.0F).mirrored(false).uv(32, 12).mirrored().cuboid(-2F, -2.6F, -2F, 4.0F, 2.0F, 4.0F).mirrored(false).uv(56, 2).mirrored().cuboid(-1F, -3.5F, -1F, 2.0F, 1.0F, 2.0F).mirrored(false), ModelTransform.of(-2.9F, -4.3F, 0F, 0F, 0F, -0.471239F));
        root.addChild("leg_r", ModelPartBuilder.create().uv(52, 4).mirrored().cuboid(-0.5F, 0F, -0.5F, 1.0F, 4.0F, 1.0F).mirrored(false).uv(48, 12).mirrored().cuboid(-1.5F, 3F, -2.5F, 3.0F, 2.0F, 4.0F).mirrored(false), ModelTransform.of(-2.1F, 19.2F, 0.2F, 0F, 0F, 0F));
        p_body.addChild("hammer", ModelPartBuilder.create().uv(56, 5).cuboid(-0.5F, -2.4F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.15F)).uv(16, 8).cuboid(-1F, -3.6F, -0.5F, 2.0F, 1.0F, 1.0F), ModelTransform.of(0F, -4.8F, 0F, 0F, 0F, 0F));
        p_body.addChild("handle", ModelPartBuilder.create().uv(32, 18).cuboid(-3F, -5.4F, 0F, 6.0F, 5.0F, 0.0F), ModelTransform.of(0F, -5.2F, 0F, 0F, 0F, 0F));
        p_body.addChild("key", ModelPartBuilder.create().uv(60, 0).cuboid(-0.5F, -0.5F, 0F, 1.0F, 1.0F, 1.0F).uv(52, 9).cuboid(-2.5F, -1F, 0.9F, 5.0F, 2.0F, 1.0F), ModelTransform.of(0F, 0.6F, 2F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 64, 64);
    }

    static TexturedModelData shadow() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-5F, -3F, -4F, 10.0F, 3.0F, 8.0F), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        ModelPartData p_back = p_body.addChild("back", ModelPartBuilder.create().uv(36, 0).cuboid(-4F, -7F, -2F, 8.0F, 7.0F, 4.0F), ModelTransform.of(0F, -2.6F, 1.6F, 0.593412F, 0F, 0F));
        p_back.addChild("head", ModelPartBuilder.create().uv(0, 11).cuboid(-2.5F, -5F, -2.5F, 5.0F, 5.0F, 5.0F), ModelTransform.of(0F, -6.4F, -0.6F, 0.767945F, 0F, 0F));
        ModelPartData p_arm_l = p_back.addChild("arm_l", ModelPartBuilder.create().uv(20, 11).cuboid(-1F, -1F, -1F, 2.0F, 10.0F, 2.0F), ModelTransform.of(4F, -5.8F, -0.6F, -1.0821F, 0F, -0.174533F));
        p_arm_l.addChild("hand_l", ModelPartBuilder.create().uv(28, 11).cuboid(-2F, 0F, -0.5F, 4.0F, 6.0F, 1.0F), ModelTransform.of(0F, 8.6F, 0F, 0.907571F, 0F, 0F));
        p_body.addChild("knee_l", ModelPartBuilder.create().uv(38, 11).cuboid(-1.5F, -1.5F, -7F, 3.0F, 3.0F, 8.0F), ModelTransform.of(3.6F, -1.6F, -2.6F, -0.349066F, -0.453786F, 0F));
        ModelPartData p_arm_r = p_back.addChild("arm_r", ModelPartBuilder.create().uv(20, 11).mirrored().cuboid(-1F, -1F, -1F, 2.0F, 10.0F, 2.0F).mirrored(false), ModelTransform.of(-4F, -5.8F, -0.6F, -1.0821F, 0F, 0.174533F));
        p_arm_r.addChild("hand_r", ModelPartBuilder.create().uv(28, 11).mirrored().cuboid(-2F, 0F, -0.5F, 4.0F, 6.0F, 1.0F).mirrored(false), ModelTransform.of(0F, 8.6F, 0F, 0.907571F, 0F, 0F));
        p_body.addChild("knee_r", ModelPartBuilder.create().uv(38, 11).mirrored().cuboid(-1.5F, -1.5F, -7F, 3.0F, 3.0F, 8.0F).mirrored(false), ModelTransform.of(-3.6F, -1.6F, -2.6F, -0.349066F, 0.453786F, 0F));
        return TexturedModelData.of(data, 64, 64);
    }

    static TexturedModelData draught() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-3.5F, -4F, -2.5F, 7.0F, 8.0F, 5.0F), ModelTransform.of(0F, 14F, 0F, 0F, 0F, 0F));
        p_head.addChild("brow", ModelPartBuilder.create().uv(24, 0).cuboid(-3F, -1F, 0F, 6.0F, 2.0F, 1.0F), ModelTransform.of(0F, -2.6F, -2.7F, 0F, 0F, 0F));
        p_head.addChild("cheek_l", ModelPartBuilder.create().uv(38, 0).cuboid(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F), ModelTransform.of(2.5F, 1.1F, -2.2F, 0F, 0F, 0F));
        p_head.addChild("lock_l", ModelPartBuilder.create().uv(50, 0).cuboid(0F, -3F, 0F, 6.0F, 7.0F, 0.0F), ModelTransform.of(3.4F, -2.6F, 0.6F, 0F, -0.314159F, 0F));
        p_head.addChild("cheek_r", ModelPartBuilder.create().uv(38, 0).mirrored().cuboid(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F).mirrored(false), ModelTransform.of(-2.5F, 1.1F, -2.2F, 0F, 0F, 0F));
        p_head.addChild("lock_r", ModelPartBuilder.create().uv(50, 0).mirrored().cuboid(-6F, -3F, 0F, 6.0F, 7.0F, 0.0F).mirrored(false), ModelTransform.of(-3.4F, -2.6F, 0.6F, 0F, 0.314159F, 0F));
        p_head.addChild("lips", ModelPartBuilder.create().uv(24, 3).cuboid(-1F, -1F, -1F, 2.0F, 2.0F, 1.0F), ModelTransform.of(0F, 2.2F, -2.8F, 0F, 0F, 0F));
        p_head.addChild("crest", ModelPartBuilder.create().uv(24, 6).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(0F, -4F, 0.4F, -0.418879F, 0F, 0F));
        p_head.addChild("tail0", ModelPartBuilder.create().uv(24, 11).cuboid(0F, -2F, 0F, 0.0F, 4.0F, 16.0F), ModelTransform.of(0F, -2F, 2.2F, 0.139626F, -0.279253F, 0F));
        p_head.addChild("tail1", ModelPartBuilder.create().uv(24, 11).cuboid(0F, -2F, 0F, 0.0F, 4.0F, 16.0F), ModelTransform.of(0F, 0.6F, 2.2F, -0.0698132F, 0.174533F, 0F));
        p_head.addChild("tail2", ModelPartBuilder.create().uv(24, 11).cuboid(0F, -2F, 0F, 0.0F, 4.0F, 16.0F), ModelTransform.of(0F, 2.6F, 2.2F, -0.244346F, -0.0698132F, 0F));
        return TexturedModelData.of(data, 64, 64);
    }

    static TexturedModelData cockerel() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_hips = root.addChild("hips", ModelPartBuilder.create(), ModelTransform.of(0F, -1.7F, 3F, 0F, 0F, 0F));
        ModelPartData p_body = p_hips.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-8F, -8F, -10F, 16.0F, 16.0F, 20.0F).uv(72, 0).cuboid(-7F, -9F, -16F, 14.0F, 15.0F, 7.0F).uv(114, 0).cuboid(-6F, -9F, 9F, 12.0F, 12.0F, 7.0F).uv(152, 0).cuboid(-5F, -6F, -19F, 10.0F, 11.0F, 4.0F).uv(180, 0).cuboid(-7F, -9F, 4F, 14.0F, 13.0F, 12.0F, new Dilation(0.35F)), ModelTransform.of(0F, -6F, -2F, -0.174533F, 0F, 0F));
        ModelPartData p_neck_a = p_body.addChild("neck_a", ModelPartBuilder.create().uv(114, 19).cuboid(-5.5F, -8F, -5.5F, 11.0F, 10.0F, 11.0F).uv(158, 25).cuboid(-7F, -4F, -7F, 14.0F, 12.0F, 14.0F), ModelTransform.of(0F, -8F, -11F, 0.383972F, 0F, 0F));
        ModelPartData p_neck_b = p_neck_a.addChild("neck_b", ModelPartBuilder.create().uv(72, 22).cuboid(-4.5F, -7F, -4.5F, 9.0F, 8.0F, 9.0F).uv(0, 36).cuboid(-6F, -4F, -6F, 12.0F, 10.0F, 12.0F), ModelTransform.of(0F, -7F, 0F, -0.244346F, 0F, 0F));
        ModelPartData p_neck_c = p_neck_b.addChild("neck_c", ModelPartBuilder.create().uv(214, 25).cuboid(-4F, -6F, -4F, 8.0F, 7.0F, 8.0F).uv(48, 39).cuboid(-5F, -3F, -5F, 10.0F, 8.0F, 10.0F), ModelTransform.of(0F, -6F, 0F, -0.20944F, 0F, 0F));
        ModelPartData p_head = p_neck_c.addChild("head", ModelPartBuilder.create().uv(88, 40).cuboid(-3.5F, -6F, -5.5F, 7.0F, 7.0F, 9.0F), ModelTransform.of(0F, -5.5F, 0F, 0.244346F, 0F, 0F));
        p_head.addChild("eye_l", ModelPartBuilder.create().uv(232, 0).cuboid(0F, -1.5F, -1.5F, 0.0F, 3.0F, 3.0F), ModelTransform.of(3.55F, -3.4F, -2.4F, 0F, 0F, 0F));
        p_head.addChild("eye_r", ModelPartBuilder.create().uv(232, 0).mirrored().cuboid(0F, -1.5F, -1.5F, 0.0F, 3.0F, 3.0F).mirrored(false), ModelTransform.of(-3.55F, -3.4F, -2.4F, 0F, 0F, 0F));
        p_head.addChild("beak_up", ModelPartBuilder.create().uv(238, 0).cuboid(-2F, -2F, -5F, 4.0F, 3.0F, 5.0F).uv(232, 8).cuboid(-1F, -1.6F, -8F, 2.0F, 3.0F, 3.0F).uv(242, 8).cuboid(-0.5F, 0.9F, -8.2F, 1.0F, 2.0F, 2.0F), ModelTransform.of(0F, -1.6F, -5.2F, 0F, 0F, 0F));
        p_head.addChild("beak_low", ModelPartBuilder.create().uv(232, 14).cuboid(-1.5F, 0F, -5F, 3.0F, 2.0F, 5.0F), ModelTransform.of(0F, -0.4F, -5F, 0F, 0F, 0F));
        p_head.addChild("sun", ModelPartBuilder.create().uv(158, 15).cuboid(-2F, -2F, -2F, 4.0F, 4.0F, 4.0F), ModelTransform.of(0F, 0.4F, -3.6F, 0F, 0F, 0F));
        ModelPartData p_comb = p_head.addChild("comb", ModelPartBuilder.create().uv(120, 40).cuboid(-1F, -2F, -6F, 2.0F, 3.0F, 11.0F), ModelTransform.of(0F, -5.6F, 0F, 0F, 0F, 0F));
        p_comb.addChild("point0", ModelPartBuilder.create().uv(248, 8).cuboid(-1F, -4F, -1F, 2.0F, 4.0F, 2.0F), ModelTransform.of(0F, -1.6F, -5F, 0.244346F, 0F, 0F));
        p_comb.addChild("point1", ModelPartBuilder.create().uv(248, 14).cuboid(-1F, -6F, -1F, 2.0F, 6.0F, 2.0F, new Dilation(-0.1F)), ModelTransform.of(0F, -1.6F, -3F, 0.10472F, 0F, 0F));
        p_comb.addChild("point2", ModelPartBuilder.create().uv(246, 22).cuboid(-1F, -7F, -1F, 2.0F, 7.0F, 2.0F), ModelTransform.of(0F, -1.6F, -0.8F, -0.0698132F, 0F, 0F));
        p_comb.addChild("point3", ModelPartBuilder.create().uv(246, 31).cuboid(-1F, -6F, -1F, 2.0F, 6.0F, 2.0F, new Dilation(-0.1F)), ModelTransform.of(0F, -1.6F, 1.6F, -0.244346F, 0F, 0F));
        p_comb.addChild("point4", ModelPartBuilder.create().uv(246, 39).cuboid(-1F, -5F, -1F, 2.0F, 5.0F, 2.0F), ModelTransform.of(0F, -1.6F, 3.6F, -0.453786F, 0F, 0F));
        p_comb.addChild("point5", ModelPartBuilder.create().uv(146, 40).cuboid(-1F, -3F, -1F, 2.0F, 3.0F, 2.0F, new Dilation(-0.1F)), ModelTransform.of(0F, -1.6F, 5F, -0.698132F, 0F, 0F));
        p_head.addChild("wattle_l", ModelPartBuilder.create().uv(214, 40).cuboid(-1F, 0F, -1.5F, 2.0F, 7.0F, 3.0F), ModelTransform.of(1.4F, 0.6F, -4.6F, 0F, 0F, -0.0872665F));
        p_head.addChild("lobe_l", ModelPartBuilder.create().uv(174, 15).cuboid(-0.4F, 0F, -1.5F, 1.0F, 4.0F, 2.0F), ModelTransform.of(3.5F, -0.6F, 1.4F, 0F, 0F, 0F));
        ModelPartData p_wing_l = p_body.addChild("wing_l", ModelPartBuilder.create().uv(146, 51).cuboid(0F, -1.5F, -2F, 14.0F, 3.0F, 8.0F).uv(190, 51).cuboid(0F, 0F, 5F, 15.0F, 0.0F, 13.0F), ModelTransform.of(8.2F, -5.5F, -8F, 0F, 0F, 1.46608F));
        p_wing_l.addChild("hand_l", ModelPartBuilder.create().uv(88, 56).cuboid(0F, -1F, -2F, 15.0F, 2.0F, 6.0F).uv(0, 58).cuboid(0F, 0F, 3F, 20.0F, 0.0F, 13.0F), ModelTransform.of(15F, -0.9F, 0.5F, 0F, -1.69297F, 0F));
        ModelPartData p_thigh_l = p_hips.addChild("thigh_l", ModelPartBuilder.create().uv(130, 62).cuboid(-3F, -3F, -4F, 6.0F, 12.0F, 8.0F).uv(158, 62).cuboid(-3.5F, 3F, -4.5F, 7.0F, 8.0F, 9.0F), ModelTransform.of(4.6F, 0F, -0.5F, -0.10472F, 0F, 0F));
        ModelPartData p_shank_l = p_thigh_l.addChild("shank_l", ModelPartBuilder.create().uv(66, 57).cuboid(-1.5F, 0F, -1.5F, 3.0F, 15.0F, 3.0F), ModelTransform.of(0F, 8.5F, 0.5F, 0.10472F, 0F, 0F));
        p_shank_l.addChild("spur_l", ModelPartBuilder.create().uv(224, 40).cuboid(-0.5F, -0.5F, 0F, 1.0F, 1.0F, 5.0F), ModelTransform.of(-0.6F, 9.5F, 1.2F, 0.418879F, 0F, 0F));
        ModelPartData p_foot_l = p_shank_l.addChild("foot_l", ModelPartBuilder.create(), ModelTransform.of(0F, 14.5F, 0F, 0F, 0F, 0F));
        p_foot_l.addChild("toe0_l", ModelPartBuilder.create().uv(78, 64).cuboid(-1F, -1.6F, -9F, 2.0F, 2.0F, 9.0F).uv(236, 40).cuboid(-0.5F, -1.2F, -12F, 1.0F, 2.0F, 3.0F), ModelTransform.of(0F, 2.1F, -0.5F, 0F, 0F, 0F));
        p_foot_l.addChild("toe1_l", ModelPartBuilder.create().uv(78, 64).cuboid(-1F, -1.6F, -9F, 2.0F, 2.0F, 9.0F).uv(236, 40).cuboid(-0.5F, -1.2F, -12F, 1.0F, 2.0F, 3.0F), ModelTransform.of(0F, 2.1F, -0.5F, 0F, 0.471239F, 0F));
        p_foot_l.addChild("toe2_l", ModelPartBuilder.create().uv(78, 64).cuboid(-1F, -1.6F, -9F, 2.0F, 2.0F, 9.0F).uv(236, 40).cuboid(-0.5F, -1.2F, -12F, 1.0F, 2.0F, 3.0F), ModelTransform.of(0F, 2.1F, -0.5F, 0F, -0.471239F, 0F));
        p_foot_l.addChild("heel_l", ModelPartBuilder.create().uv(130, 54).cuboid(-1F, -1.4F, -6F, 2.0F, 2.0F, 6.0F), ModelTransform.of(0F, 2.1F, 0.5F, 0F, 3.14159F, 0F));
        p_head.addChild("wattle_r", ModelPartBuilder.create().uv(214, 40).mirrored().cuboid(-1F, 0F, -1.5F, 2.0F, 7.0F, 3.0F).mirrored(false), ModelTransform.of(-1.4F, 0.6F, -4.6F, 0F, 0F, 0.0872665F));
        p_head.addChild("lobe_r", ModelPartBuilder.create().uv(174, 15).mirrored().cuboid(-0.6F, 0F, -1.5F, 1.0F, 4.0F, 2.0F).mirrored(false), ModelTransform.of(-3.5F, -0.6F, 1.4F, 0F, 0F, 0F));
        ModelPartData p_wing_r = p_body.addChild("wing_r", ModelPartBuilder.create().uv(146, 51).mirrored().cuboid(-14F, -1.5F, -2F, 14.0F, 3.0F, 8.0F).mirrored(false).uv(190, 51).mirrored().cuboid(-15F, 0F, 5F, 15.0F, 0.0F, 13.0F).mirrored(false), ModelTransform.of(-8.2F, -5.5F, -8F, 0F, 0F, -1.46608F));
        p_wing_r.addChild("hand_r", ModelPartBuilder.create().uv(88, 56).mirrored().cuboid(-15F, -1F, -2F, 15.0F, 2.0F, 6.0F).mirrored(false).uv(0, 58).mirrored().cuboid(-20F, 0F, 3F, 20.0F, 0.0F, 13.0F).mirrored(false), ModelTransform.of(-15F, -0.9F, 0.5F, 0F, 1.69297F, 0F));
        ModelPartData p_thigh_r = p_hips.addChild("thigh_r", ModelPartBuilder.create().uv(130, 62).mirrored().cuboid(-3F, -3F, -4F, 6.0F, 12.0F, 8.0F).mirrored(false).uv(158, 62).mirrored().cuboid(-3.5F, 3F, -4.5F, 7.0F, 8.0F, 9.0F).mirrored(false), ModelTransform.of(-4.6F, 0F, -0.5F, -0.10472F, 0F, 0F));
        ModelPartData p_shank_r = p_thigh_r.addChild("shank_r", ModelPartBuilder.create().uv(66, 57).mirrored().cuboid(-1.5F, 0F, -1.5F, 3.0F, 15.0F, 3.0F).mirrored(false), ModelTransform.of(0F, 8.5F, 0.5F, 0.10472F, 0F, 0F));
        p_shank_r.addChild("spur_r", ModelPartBuilder.create().uv(224, 40).mirrored().cuboid(-0.5F, -0.5F, 0F, 1.0F, 1.0F, 5.0F).mirrored(false), ModelTransform.of(0.6F, 9.5F, 1.2F, 0.418879F, 0F, 0F));
        ModelPartData p_foot_r = p_shank_r.addChild("foot_r", ModelPartBuilder.create(), ModelTransform.of(0F, 14.5F, 0F, 0F, 0F, 0F));
        p_foot_r.addChild("toe0_r", ModelPartBuilder.create().uv(78, 64).cuboid(-1F, -1.6F, -9F, 2.0F, 2.0F, 9.0F).uv(236, 40).cuboid(-0.5F, -1.2F, -12F, 1.0F, 2.0F, 3.0F), ModelTransform.of(0F, 2.1F, -0.5F, 0F, 0F, 0F));
        p_foot_r.addChild("toe1_r", ModelPartBuilder.create().uv(78, 64).cuboid(-1F, -1.6F, -9F, 2.0F, 2.0F, 9.0F).uv(236, 40).cuboid(-0.5F, -1.2F, -12F, 1.0F, 2.0F, 3.0F), ModelTransform.of(0F, 2.1F, -0.5F, 0F, -0.471239F, 0F));
        p_foot_r.addChild("toe2_r", ModelPartBuilder.create().uv(78, 64).cuboid(-1F, -1.6F, -9F, 2.0F, 2.0F, 9.0F).uv(236, 40).cuboid(-0.5F, -1.2F, -12F, 1.0F, 2.0F, 3.0F), ModelTransform.of(0F, 2.1F, -0.5F, 0F, 0.471239F, 0F));
        p_foot_r.addChild("heel_r", ModelPartBuilder.create().uv(130, 54).cuboid(-1F, -1.4F, -6F, 2.0F, 2.0F, 6.0F), ModelTransform.of(0F, 2.1F, 0.5F, 0F, 3.14159F, 0F));
        ModelPartData p_tail = p_body.addChild("tail", ModelPartBuilder.create(), ModelTransform.of(0F, -7F, 14F, 0.20944F, 0F, 0F));
        ModelPartData p_sickle0 = p_tail.addChild("sickle0", ModelPartBuilder.create().uv(190, 64).cuboid(-0.5F, -3F, 0F, 1.0F, 6.0F, 15.0F), ModelTransform.of(0F, 0F, 0F, 1.01229F, 0F, 0F));
        ModelPartData p_sickle0b = p_sickle0.addChild("sickle0b", ModelPartBuilder.create().uv(100, 64).cuboid(-0.5F, -3F, 0F, 1.0F, 6.0F, 13.0F), ModelTransform.of(0F, 0F, 14.5F, -0.628319F, 0F, 0F));
        p_sickle0b.addChild("sickle0c", ModelPartBuilder.create().uv(222, 64).cuboid(0F, -3F, 0F, 0.0F, 6.0F, 14.0F), ModelTransform.of(0F, 0F, 12.5F, -0.733038F, 0F, 0F));
        ModelPartData p_sickle1 = p_tail.addChild("sickle1", ModelPartBuilder.create().uv(190, 64).mirrored().cuboid(-0.5F, -3F, 0F, 1.0F, 6.0F, 15.0F).mirrored(false), ModelTransform.of(-0.9F, 0F, 0F, 0.872665F, -0.15708F, -0.139626F));
        ModelPartData p_sickle1b = p_sickle1.addChild("sickle1b", ModelPartBuilder.create().uv(100, 64).mirrored().cuboid(-0.5F, -3F, 0F, 1.0F, 6.0F, 13.0F).mirrored(false), ModelTransform.of(0F, 0F, 14.5F, -0.628319F, 0F, 0F));
        p_sickle1b.addChild("sickle1c", ModelPartBuilder.create().uv(222, 64).mirrored().cuboid(0F, -3F, 0F, 0.0F, 6.0F, 14.0F).mirrored(false), ModelTransform.of(0F, 0F, 12.5F, -0.733038F, 0F, 0F));
        ModelPartData p_sickle2 = p_tail.addChild("sickle2", ModelPartBuilder.create().uv(190, 64).cuboid(-0.5F, -3F, 0F, 1.0F, 6.0F, 15.0F), ModelTransform.of(0.9F, 0F, 0F, 0.872665F, 0.15708F, 0.139626F));
        ModelPartData p_sickle2b = p_sickle2.addChild("sickle2b", ModelPartBuilder.create().uv(100, 64).cuboid(-0.5F, -3F, 0F, 1.0F, 6.0F, 13.0F), ModelTransform.of(0F, 0F, 14.5F, -0.628319F, 0F, 0F));
        p_sickle2b.addChild("sickle2c", ModelPartBuilder.create().uv(222, 64).cuboid(0F, -3F, 0F, 0.0F, 6.0F, 14.0F), ModelTransform.of(0F, 0F, 12.5F, -0.733038F, 0F, 0F));
        ModelPartData p_sickle3 = p_tail.addChild("sickle3", ModelPartBuilder.create().uv(190, 64).mirrored().cuboid(-0.5F, -3F, 0F, 1.0F, 6.0F, 15.0F).mirrored(false), ModelTransform.of(-1.7F, 0F, 0F, 0.663225F, -0.296706F, -0.279253F));
        ModelPartData p_sickle3b = p_sickle3.addChild("sickle3b", ModelPartBuilder.create().uv(100, 64).mirrored().cuboid(-0.5F, -3F, 0F, 1.0F, 6.0F, 13.0F).mirrored(false), ModelTransform.of(0F, 0F, 14.5F, -0.628319F, 0F, 0F));
        p_sickle3b.addChild("sickle3c", ModelPartBuilder.create().uv(222, 64).mirrored().cuboid(0F, -3F, 0F, 0.0F, 6.0F, 14.0F).mirrored(false), ModelTransform.of(0F, 0F, 12.5F, -0.733038F, 0F, 0F));
        ModelPartData p_sickle4 = p_tail.addChild("sickle4", ModelPartBuilder.create().uv(190, 64).cuboid(-0.5F, -3F, 0F, 1.0F, 6.0F, 15.0F), ModelTransform.of(1.7F, 0F, 0F, 0.663225F, 0.296706F, 0.279253F));
        ModelPartData p_sickle4b = p_sickle4.addChild("sickle4b", ModelPartBuilder.create().uv(100, 64).cuboid(-0.5F, -3F, 0F, 1.0F, 6.0F, 13.0F), ModelTransform.of(0F, 0F, 14.5F, -0.628319F, 0F, 0F));
        p_sickle4b.addChild("sickle4c", ModelPartBuilder.create().uv(222, 64).cuboid(0F, -3F, 0F, 0.0F, 6.0F, 14.0F), ModelTransform.of(0F, 0F, 12.5F, -0.733038F, 0F, 0F));
        ModelPartData p_sickle5 = p_tail.addChild("sickle5", ModelPartBuilder.create().uv(190, 64).mirrored().cuboid(-0.5F, -3F, 0F, 1.0F, 6.0F, 15.0F).mirrored(false), ModelTransform.of(-2.4F, 0F, 0F, 0.418879F, -0.418879F, -0.453786F));
        ModelPartData p_sickle5b = p_sickle5.addChild("sickle5b", ModelPartBuilder.create().uv(100, 64).mirrored().cuboid(-0.5F, -3F, 0F, 1.0F, 6.0F, 13.0F).mirrored(false), ModelTransform.of(0F, 0F, 14.5F, -0.628319F, 0F, 0F));
        p_sickle5b.addChild("sickle5c", ModelPartBuilder.create().uv(222, 64).mirrored().cuboid(0F, -3F, 0F, 0.0F, 6.0F, 14.0F).mirrored(false), ModelTransform.of(0F, 0F, 12.5F, -0.733038F, 0F, 0F));
        ModelPartData p_sickle6 = p_tail.addChild("sickle6", ModelPartBuilder.create().uv(190, 64).cuboid(-0.5F, -3F, 0F, 1.0F, 6.0F, 15.0F), ModelTransform.of(2.4F, 0F, 0F, 0.418879F, 0.418879F, 0.453786F));
        ModelPartData p_sickle6b = p_sickle6.addChild("sickle6b", ModelPartBuilder.create().uv(100, 64).cuboid(-0.5F, -3F, 0F, 1.0F, 6.0F, 13.0F), ModelTransform.of(0F, 0F, 14.5F, -0.628319F, 0F, 0F));
        p_sickle6b.addChild("sickle6c", ModelPartBuilder.create().uv(222, 64).cuboid(0F, -3F, 0F, 0.0F, 6.0F, 14.0F), ModelTransform.of(0F, 0F, 12.5F, -0.733038F, 0F, 0F));
        p_tail.addChild("stiff0", ModelPartBuilder.create().uv(0, 71).cuboid(-3F, 0F, 0F, 6.0F, 0.0F, 13.0F), ModelTransform.of(-2.08F, 2.5F, 0F, 0.139626F, -0.226893F, 0F));
        p_tail.addChild("stiff1", ModelPartBuilder.create().uv(0, 71).cuboid(-3F, 0F, 0F, 6.0F, 0.0F, 13.0F), ModelTransform.of(0F, 2.5F, 0F, 0.244346F, 0F, 0F));
        p_tail.addChild("stiff2", ModelPartBuilder.create().uv(0, 71).cuboid(-3F, 0F, 0F, 6.0F, 0.0F, 13.0F), ModelTransform.of(2.08F, 2.5F, 0F, 0.139626F, 0.226893F, 0F));
        p_head.addChild("cloth", ModelPartBuilder.create().uv(38, 75).cuboid(-5.5F, 0F, -9.5F, 11.0F, 14.0F, 16.0F), ModelTransform.of(0F, -7.2F, -1.6F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 256, 160);
    }

    static TexturedModelData watchman() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_hips = root.addChild("hips", ModelPartBuilder.create(), ModelTransform.of(0F, 13F, 0F, 0F, 0F, 0F));
        ModelPartData p_body = p_hips.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-4F, -13F, -2.5F, 8.0F, 14.0F, 5.0F).uv(26, 0).cuboid(-5F, -13.5F, -3.5F, 10.0F, 6.0F, 7.0F).uv(60, 0).cuboid(-3.5F, -14.6F, -3F, 7.0F, 3.0F, 6.0F), ModelTransform.of(0F, 0F, 0F, 0.0698132F, 0F, 0F));
        p_body.addChild("tails", ModelPartBuilder.create().uv(86, 0).cuboid(-4.5F, 0F, -3F, 9.0F, 9.0F, 6.0F), ModelTransform.of(0F, 0.5F, 0F, 0F, 0F, 0F));
        p_body.addChild("scarf_end", ModelPartBuilder.create().uv(116, 0).cuboid(-1F, 0F, -0.5F, 2.0F, 8.0F, 1.0F), ModelTransform.of(2.2F, -12.4F, -3F, 0.0698132F, 0F, -0.0698132F));
        ModelPartData p_head = p_body.addChild("head", ModelPartBuilder.create().uv(26, 13).cuboid(-3.5F, -7F, -3.5F, 7.0F, 7.0F, 7.0F).uv(54, 13).cuboid(-4F, -5F, -2.5F, 8.0F, 5.0F, 7.0F), ModelTransform.of(0F, -14F, -0.6F, 0F, 0F, 0F));
        p_head.addChild("nose", ModelPartBuilder.create().uv(116, 9).cuboid(-1F, -1F, -2F, 2.0F, 3.0F, 2.0F), ModelTransform.of(0F, -3.4F, -3.4F, 0F, 0F, 0F));
        p_head.addChild("whiskers", ModelPartBuilder.create().uv(84, 15).cuboid(-4F, -0.6F, -0.8F, 8.0F, 4.0F, 1.0F), ModelTransform.of(0F, -1.9F, -3.7F, 0F, 0F, 0F));
        ModelPartData p_cap = p_head.addChild("cap", ModelPartBuilder.create().uv(84, 20).cuboid(-4F, -2F, -4F, 8.0F, 3.0F, 8.0F).uv(54, 25).cuboid(-3.5F, -5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.of(0F, -6.4F, 0.2F, -0.139626F, 0F, 0.0523599F));
        ModelPartData p_cap_b = p_cap.addChild("cap_b", ModelPartBuilder.create().uv(0, 19).cuboid(-2.5F, -4F, -2.5F, 5.0F, 4.0F, 5.0F), ModelTransform.of(0.6F, -4.8F, 0.6F, -0.488692F, 0F, 0.418879F));
        ModelPartData p_cap_c = p_cap_b.addChild("cap_c", ModelPartBuilder.create().uv(116, 14).cuboid(-1.5F, -5F, -1.5F, 3.0F, 5.0F, 3.0F), ModelTransform.of(0.3F, -3.6F, 0.4F, -0.767945F, 0F, 0.593412F));
        p_cap_c.addChild("tassel", ModelPartBuilder.create().uv(116, 22).cuboid(-1.5F, -2.6F, -1.5F, 3.0F, 3.0F, 3.0F), ModelTransform.of(0F, -4.8F, 0F, 0F, 0F, 0F));
        ModelPartData p_arm_l = p_body.addChild("arm_l", ModelPartBuilder.create().uv(20, 27).cuboid(-1.4F, -1F, -1.5F, 3.0F, 8.0F, 3.0F), ModelTransform.of(4.6F, -11.4F, 0F, -0.174533F, 0F, -0.10472F));
        ModelPartData p_fore_l = p_arm_l.addChild("fore_l", ModelPartBuilder.create().uv(32, 27).cuboid(-1.4F, 0F, -1.5F, 3.0F, 6.0F, 3.0F, new Dilation(0.1F)).uv(0, 28).cuboid(-1.9F, 4F, -2F, 4.0F, 2.0F, 4.0F).uv(102, 15).cuboid(-0.9F, 5.8F, -1F, 2.0F, 3.0F, 2.0F), ModelTransform.of(0.1F, 6.6F, 0F, -0.418879F, 0F, 0F));
        ModelPartData p_leg_l = p_hips.addChild("leg_l", ModelPartBuilder.create().uv(116, 28).cuboid(-1.5F, 0F, -1.5F, 3.0F, 6.0F, 3.0F), ModelTransform.of(2F, 0.5F, 0F, 0F, 0F, 0F));
        p_leg_l.addChild("boot_l", ModelPartBuilder.create().uv(82, 31).cuboid(-2F, 0F, -2F, 4.0F, 4.0F, 4.0F).uv(0, 34).cuboid(-2F, 3.5F, -4F, 4.0F, 2.0F, 6.0F).uv(44, 35).cuboid(-2F, 4.6F, -4F, 4.0F, 1.0F, 6.0F, new Dilation(0.08F)), ModelTransform.of(0F, 5F, 0F, 0F, 0F, 0F));
        ModelPartData p_arm_r = p_body.addChild("arm_r", ModelPartBuilder.create().uv(20, 27).mirrored().cuboid(-1.6F, -1F, -1.5F, 3.0F, 8.0F, 3.0F).mirrored(false), ModelTransform.of(-4.6F, -11.4F, 0F, -0.174533F, 0F, 0.10472F));
        p_arm_r.addChild("fore_r", ModelPartBuilder.create().uv(32, 27).mirrored().cuboid(-1.6F, 0F, -1.5F, 3.0F, 6.0F, 3.0F, new Dilation(0.1F)).mirrored(false).uv(0, 28).mirrored().cuboid(-2.1F, 4F, -2F, 4.0F, 2.0F, 4.0F).mirrored(false).uv(102, 15).mirrored().cuboid(-1.1F, 5.8F, -1F, 2.0F, 3.0F, 2.0F).mirrored(false), ModelTransform.of(-0.1F, 6.6F, 0F, -0.418879F, 0F, 0F));
        ModelPartData p_leg_r = p_hips.addChild("leg_r", ModelPartBuilder.create().uv(116, 28).mirrored().cuboid(-1.5F, 0F, -1.5F, 3.0F, 6.0F, 3.0F).mirrored(false), ModelTransform.of(-2F, 0.5F, 0F, 0F, 0F, 0F));
        p_leg_r.addChild("boot_r", ModelPartBuilder.create().uv(82, 31).mirrored().cuboid(-2F, 0F, -2F, 4.0F, 4.0F, 4.0F).mirrored(false).uv(0, 34).mirrored().cuboid(-2F, 3.5F, -4F, 4.0F, 2.0F, 6.0F).mirrored(false).uv(44, 35).mirrored().cuboid(-2F, 4.6F, -4F, 4.0F, 1.0F, 6.0F, new Dilation(0.08F)).mirrored(false), ModelTransform.of(0F, 5F, 0F, 0F, 0F, 0F));
        ModelPartData p_pole = p_fore_l.addChild("pole", ModelPartBuilder.create().uv(98, 31).cuboid(-0.5F, -26F, -0.5F, 1.0F, 40.0F, 1.0F).uv(102, 31).cuboid(-0.5F, -27F, -4.5F, 1.0F, 1.0F, 5.0F), ModelTransform.of(0.2F, 7.2F, 0F, 0.593412F, 0F, 0.10472F));
        p_pole.addChild("lantern", ModelPartBuilder.create().uv(122, 0).cuboid(-1F, 0F, 0F, 2.0F, 2.0F, 0.0F).uv(64, 35).cuboid(-2F, 1.6F, -2F, 4.0F, 1.0F, 4.0F).uv(32, 36).cuboid(-1.5F, 2.6F, -1.5F, 3.0F, 5.0F, 3.0F).uv(102, 37).cuboid(-2F, 7.4F, -2F, 4.0F, 1.0F, 4.0F), ModelTransform.of(0F, -26F, -4F, -0.488692F, 0F, 0F));
        ModelPartData p_clapper = p_body.addChild("clapper", ModelPartBuilder.create().uv(118, 37).cuboid(-0.5F, 0F, -1.5F, 1.0F, 6.0F, 3.0F), ModelTransform.of(-4.6F, -1F, -1.2F, 0.10472F, 0F, 0.139626F));
        p_clapper.addChild("ball", ModelPartBuilder.create().uv(122, 2).cuboid(-0.5F, 0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-0.9F, 1.4F, 0F, 0F, 0F, 0F));
        ModelPartData p_cart = root.addChild("cart", ModelPartBuilder.create(), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        ModelPartData p_box = p_cart.addChild("box", ModelPartBuilder.create().uv(44, 42).cuboid(-7F, -9F, -6F, 14.0F, 10.0F, 13.0F).uv(0, 65).cuboid(-8F, -10F, -7F, 16.0F, 1.0F, 15.0F).uv(62, 72).cuboid(-8F, 1F, -7F, 16.0F, 1.0F, 15.0F), ModelTransform.of(0F, -8F, 0F, -0.0523599F, 0F, 0F));
        p_box.addChild("shaft_l", ModelPartBuilder.create().uv(0, 44).cuboid(-0.5F, -0.5F, -17F, 1.0F, 1.0F, 17.0F), ModelTransform.of(5.5F, 0.5F, -6F, 0.15708F, -0.0872665F, 0F));
        p_cart.addChild("wheel_l", ModelPartBuilder.create().uv(102, 42).cuboid(-0.5F, -7F, -3F, 1.0F, 14.0F, 6.0F).uv(0, 81).cuboid(-0.5F, -5F, -5F, 1.0F, 10.0F, 10.0F, new Dilation(0.012F)).uv(22, 81).cuboid(-0.5F, -3F, -7F, 1.0F, 6.0F, 14.0F, new Dilation(0.024F)), ModelTransform.of(8.8F, -7F, 0F, 0F, 0F, 0F));
        p_box.addChild("post_lf", ModelPartBuilder.create().uv(36, 44).cuboid(-0.5F, -13F, -0.5F, 1.0F, 13.0F, 1.0F), ModelTransform.of(7F, -10F, -6.2F, 0F, 0F, 0F));
        p_box.addChild("post_lb", ModelPartBuilder.create().uv(36, 44).cuboid(-0.5F, -13F, -0.5F, 1.0F, 13.0F, 1.0F), ModelTransform.of(7F, -10F, 6.2F, 0F, 0F, 0F));
        p_box.addChild("shaft_r", ModelPartBuilder.create().uv(0, 44).cuboid(-0.5F, -0.5F, -17F, 1.0F, 1.0F, 17.0F), ModelTransform.of(-5.5F, 0.5F, -6F, 0.15708F, 0.0872665F, 0F));
        p_cart.addChild("wheel_r", ModelPartBuilder.create().uv(102, 42).cuboid(-0.5F, -7F, -3F, 1.0F, 14.0F, 6.0F).uv(0, 81).cuboid(-0.5F, -5F, -5F, 1.0F, 10.0F, 10.0F, new Dilation(0.012F)).uv(22, 81).cuboid(-0.5F, -3F, -7F, 1.0F, 6.0F, 14.0F, new Dilation(0.024F)), ModelTransform.of(-8.8F, -7F, 0F, 0F, 0F, 0F));
        p_box.addChild("post_rf", ModelPartBuilder.create().uv(36, 44).cuboid(-0.5F, -13F, -0.5F, 1.0F, 13.0F, 1.0F), ModelTransform.of(-7F, -10F, -6.2F, 0F, 0F, 0F));
        p_box.addChild("post_rb", ModelPartBuilder.create().uv(36, 44).cuboid(-0.5F, -13F, -0.5F, 1.0F, 13.0F, 1.0F), ModelTransform.of(-7F, -10F, 6.2F, 0F, 0F, 0F));
        p_box.addChild("bar", ModelPartBuilder.create().uv(60, 9).cuboid(-5F, 1.8F, -0.5F, 10.0F, 1.0F, 1.0F), ModelTransform.of(0F, 0F, -21.4F, 0F, 0F, 0F));
        ModelPartData p_awning = p_box.addChild("awning", ModelPartBuilder.create().uv(52, 88).cuboid(-8.5F, -2F, -2.5F, 17.0F, 1.0F, 5.0F), ModelTransform.of(0F, -23F, 0F, 0F, 0F, 0F));
        p_awning.addChild("slope_f", ModelPartBuilder.create().uv(52, 94).cuboid(-8.5F, 0F, -7F, 17.0F, 1.0F, 7.0F).uv(0, 62).cuboid(-8.5F, 1F, -7F, 17.0F, 3.0F, 0.0F), ModelTransform.of(0F, -2F, -2.4F, 0.383972F, 0F, 0F));
        p_awning.addChild("slope_b", ModelPartBuilder.create().uv(52, 94).cuboid(-8.5F, 0F, -7F, 17.0F, 1.0F, 7.0F).uv(0, 62).cuboid(-8.5F, 1F, -7F, 17.0F, 3.0F, 0.0F), ModelTransform.of(0F, -2F, 2.4F, 0.383972F, 3.14159F, 0F));
        p_box.addChild("roll0", ModelPartBuilder.create().uv(0, 101).cuboid(-2F, -4F, -5.5F, 4.0F, 4.0F, 11.0F), ModelTransform.of(-4.6F, -10F, 1F, 0F, 0.10472F, 0F));
        p_box.addChild("roll1", ModelPartBuilder.create().uv(30, 102).cuboid(-2F, -4F, -5.5F, 4.0F, 4.0F, 11.0F), ModelTransform.of(0F, -10F, 0.4F, 0F, -0.0698132F, 0F));
        p_box.addChild("roll2", ModelPartBuilder.create().uv(60, 102).cuboid(-2F, -4F, -5.5F, 4.0F, 4.0F, 11.0F), ModelTransform.of(-2.4F, -13F, 0.8F, 0F, 0.0523599F, 0F));
        p_box.addChild("light", ModelPartBuilder.create().uv(20, 38).cuboid(-1.5F, -1F, -1.5F, 3.0F, 1.0F, 3.0F).uv(102, 62).cuboid(-2F, -5F, -2F, 4.0F, 4.0F, 4.0F), ModelTransform.of(4.6F, -10F, -3.4F, 0F, 0F, 0F));
        p_box.addChild("clock", ModelPartBuilder.create().uv(44, 27).cuboid(-2F, 0F, -0.5F, 4.0F, 5.0F, 1.0F), ModelTransform.of(-7.6F, -20.5F, -6.4F, 0F, 0F, 0F));
        p_box.addChild("sack", ModelPartBuilder.create().uv(100, 88).cuboid(-2.5F, -5F, -2.5F, 5.0F, 5.0F, 5.0F).uv(116, 46).cuboid(-1F, -6.4F, -1F, 2.0F, 2.0F, 2.0F), ModelTransform.of(4.4F, -10F, 3.4F, 0F, 0.383972F, 0F));
        ModelPartData p_cat = p_awning.addChild("cat", ModelPartBuilder.create().uv(100, 98).cuboid(-3.5F, -3F, -2.5F, 7.0F, 3.0F, 5.0F), ModelTransform.of(2.6F, -2F, 0.2F, 0F, 0.488692F, 0F));
        p_cat.addChild("cat_head", ModelPartBuilder.create().uv(62, 65).cuboid(-2F, -2F, -2.4F, 4.0F, 3.0F, 3.0F).uv(60, 11).cuboid(-2F, -3F, -1F, 4.0F, 1.0F, 1.0F), ModelTransform.of(-2.6F, -1.4F, -2F, 0F, 0.418879F, 0F));
        p_cat.addChild("cat_tail", ModelPartBuilder.create().uv(90, 106).cuboid(-0.5F, 0F, 0F, 1.0F, 1.0F, 7.0F), ModelTransform.of(3.2F, -1F, -2.2F, 0F, 1.5708F, 0F));
        return TexturedModelData.of(data, 128, 128);
    }

    static TexturedModelData thrower() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_foot = root.addChild("foot", ModelPartBuilder.create().uv(0, 0).cuboid(-4F, -7F, -4F, 8.0F, 2.0F, 8.0F).uv(32, 0).cuboid(-2F, -9F, -2F, 4.0F, 2.0F, 4.0F), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        ModelPartData p_spread0 = p_foot.addChild("spread0", ModelPartBuilder.create(), ModelTransform.of(0F, -6F, 0F, 0F, 0F, 0F));
        p_spread0.addChild("leg0", ModelPartBuilder.create().uv(48, 0).cuboid(-1F, 0F, -1F, 2.0F, 6.0F, 2.0F).uv(56, 0).cuboid(-1.5F, 2F, -1.5F, 3.0F, 2.0F, 3.0F).uv(68, 0).cuboid(-1.5F, 5.4F, -1.5F, 3.0F, 1.0F, 3.0F), ModelTransform.of(0F, 0F, -3.2F, -0.418879F, 0F, 0F));
        ModelPartData p_spread1 = p_foot.addChild("spread1", ModelPartBuilder.create(), ModelTransform.of(0F, -6F, 0F, 0F, 2.0944F, 0F));
        p_spread1.addChild("leg1", ModelPartBuilder.create().uv(48, 0).cuboid(-1F, 0F, -1F, 2.0F, 6.0F, 2.0F).uv(56, 0).cuboid(-1.5F, 2F, -1.5F, 3.0F, 2.0F, 3.0F).uv(68, 0).cuboid(-1.5F, 5.4F, -1.5F, 3.0F, 1.0F, 3.0F), ModelTransform.of(0F, 0F, -3.2F, -0.418879F, 0F, 0F));
        ModelPartData p_spread2 = p_foot.addChild("spread2", ModelPartBuilder.create(), ModelTransform.of(0F, -6F, 0F, 0F, 4.18879F, 0F));
        p_spread2.addChild("leg2", ModelPartBuilder.create().uv(48, 0).cuboid(-1F, 0F, -1F, 2.0F, 6.0F, 2.0F).uv(56, 0).cuboid(-1.5F, 2F, -1.5F, 3.0F, 2.0F, 3.0F).uv(68, 0).cuboid(-1.5F, 5.4F, -1.5F, 3.0F, 1.0F, 3.0F), ModelTransform.of(0F, 0F, -3.2F, -0.418879F, 0F, 0F));
        ModelPartData p_turns = root.addChild("turns", ModelPartBuilder.create().uv(80, 0).cuboid(-1.5F, -4F, -1.5F, 3.0F, 4.0F, 3.0F).uv(56, 5).cuboid(-3.5F, -5F, -2F, 7.0F, 2.0F, 4.0F), ModelTransform.of(0F, 15F, 0F, 0F, 0F, 0F));
        ModelPartData p_yoke = p_turns.addChild("yoke", ModelPartBuilder.create().uv(0, 10).cuboid(-6F, -1.5F, -1F, 12.0F, 2.0F, 2.0F), ModelTransform.of(0F, -4.4F, 0F, 0F, 0F, 0F));
        p_yoke.addChild("arm_l", ModelPartBuilder.create().uv(32, 6).cuboid(-1F, -9F, -1F, 2.0F, 9.0F, 2.0F).uv(78, 7).cuboid(-1.5F, -6.5F, -1.5F, 3.0F, 1.0F, 3.0F).uv(40, 8).cuboid(-1.5F, -12F, -1.5F, 3.0F, 3.0F, 3.0F), ModelTransform.of(5.6F, -0.6F, 0F, 0F, 0F, 0.174533F));
        p_yoke.addChild("arm_r", ModelPartBuilder.create().uv(32, 6).mirrored().cuboid(-1F, -9F, -1F, 2.0F, 9.0F, 2.0F).mirrored(false).uv(78, 7).mirrored().cuboid(-1.5F, -6.5F, -1.5F, 3.0F, 1.0F, 3.0F).mirrored(false).uv(40, 8).mirrored().cuboid(-1.5F, -12F, -1.5F, 3.0F, 3.0F, 3.0F).mirrored(false), ModelTransform.of(-5.6F, -0.6F, 0F, 0F, 0F, -0.174533F));
        ModelPartData p_wheel = p_yoke.addChild("wheel", ModelPartBuilder.create().uv(52, 11).cuboid(-0.5F, -2F, -2F, 1.0F, 4.0F, 4.0F), ModelTransform.of(3F, 0.6F, 1.4F, 0F, 0F, 0F));
        p_wheel.addChild("crank", ModelPartBuilder.create().uv(62, 11).cuboid(-0.5F, -0.5F, 0F, 1.0F, 1.0F, 4.0F), ModelTransform.of(0.8F, 0F, 0F, 0F, 0F, 0F));
        p_yoke.addChild("spoon", ModelPartBuilder.create().uv(90, 7).cuboid(-1F, -8F, -0.5F, 2.0F, 8.0F, 1.0F).uv(72, 11).cuboid(-4F, -9F, -1F, 8.0F, 5.0F, 1.0F), ModelTransform.of(0F, -0.8F, 0.8F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 96, 64);
    }

    static TexturedModelData lullabox() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_legs = root.addChild("legs", ModelPartBuilder.create(), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        ModelPartData p_thigh_l = p_legs.addChild("thigh_l", ModelPartBuilder.create().uv(0, 0).cuboid(-1F, 0F, -1F, 2.0F, 4.0F, 2.0F), ModelTransform.of(2.6F, -7.4F, 0.6F, -0.558505F, 0F, 0F));
        ModelPartData p_shank_l = p_thigh_l.addChild("shank_l", ModelPartBuilder.create().uv(8, 0).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(0F, 3.4F, 0F, 0.977384F, 0F, 0F));
        p_shank_l.addChild("claw_l", ModelPartBuilder.create().uv(12, 0).cuboid(-1.5F, -0.4F, -3F, 3.0F, 1.0F, 4.0F), ModelTransform.of(0F, 4.2F, 0F, -0.418879F, 0F, 0F));
        ModelPartData p_thigh_r = p_legs.addChild("thigh_r", ModelPartBuilder.create().uv(0, 0).mirrored().cuboid(-1F, 0F, -1F, 2.0F, 4.0F, 2.0F).mirrored(false), ModelTransform.of(-2.6F, -7.4F, 0.6F, -0.558505F, 0F, 0F));
        ModelPartData p_shank_r = p_thigh_r.addChild("shank_r", ModelPartBuilder.create().uv(8, 0).mirrored().cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F).mirrored(false), ModelTransform.of(0F, 3.4F, 0F, 0.977384F, 0F, 0F));
        p_shank_r.addChild("claw_r", ModelPartBuilder.create().uv(12, 0).mirrored().cuboid(-1.5F, -0.4F, -3F, 3.0F, 1.0F, 4.0F).mirrored(false), ModelTransform.of(0F, 4.2F, 0F, -0.418879F, 0F, 0F));
        ModelPartData p_case = root.addChild("case", ModelPartBuilder.create().uv(26, 0).cuboid(-6F, -6F, -4.5F, 12.0F, 6.0F, 9.0F).uv(0, 15).cuboid(-6.5F, -6.6F, -5F, 13.0F, 1.0F, 10.0F).uv(46, 15).cuboid(-6.5F, -0.6F, -5F, 13.0F, 1.0F, 10.0F), ModelTransform.of(0F, 17.4F, 0F, 0F, 0F, 0F));
        p_case.addChild("lid", ModelPartBuilder.create().uv(0, 26).cuboid(-6F, -1.4F, -9F, 12.0F, 2.0F, 9.0F), ModelTransform.of(0F, -6.4F, 4.6F, -1.18682F, 0F, 0F));
        p_case.addChild("drum", ModelPartBuilder.create().uv(68, 0).cuboid(-3F, -1F, -1F, 6.0F, 2.0F, 2.0F), ModelTransform.of(-1.5F, -6.2F, 1.2F, 0F, 0F, 0F));
        ModelPartData p_stage = p_case.addChild("stage", ModelPartBuilder.create().uv(84, 0).cuboid(-1.5F, -0.6F, -1.5F, 3.0F, 1.0F, 3.0F), ModelTransform.of(3.2F, -6.4F, 0.8F, 0F, 0F, 0F));
        p_stage.addChild("moon", ModelPartBuilder.create().uv(68, 4).cuboid(-0.5F, -2F, -0.5F, 1.0F, 2.0F, 1.0F).uv(72, 4).cuboid(-2.5F, -7F, -0.5F, 5.0F, 5.0F, 1.0F), ModelTransform.of(0F, -0.6F, 0F, 0F, 0F, 0F));
        p_case.addChild("key", ModelPartBuilder.create().uv(84, 4).cuboid(0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F).uv(12, 5).cuboid(1.4F, -1F, -2.5F, 1.0F, 2.0F, 5.0F), ModelTransform.of(6.4F, -3F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 96, 64);
    }

    static TexturedModelData chill() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_hips = root.addChild("hips", ModelPartBuilder.create().uv(0, 0).cuboid(-2.5F, -2F, -1.5F, 5.0F, 3.0F, 3.0F), ModelTransform.of(0F, 12.2F, 1.6F, 0F, 0F, 0F));
        ModelPartData p_thigh_l = p_hips.addChild("thigh_l", ModelPartBuilder.create().uv(16, 0).cuboid(-1F, 0F, -1F, 2.0F, 6.0F, 2.0F), ModelTransform.of(1.5F, 0.6F, 0F, -0.279253F, 0F, 0.0872665F));
        ModelPartData p_shin_l = p_thigh_l.addChild("shin_l", ModelPartBuilder.create().uv(24, 0).cuboid(-1.5F, -1.2F, -1.6F, 3.0F, 3.0F, 3.0F).uv(36, 0).cuboid(-1F, 0.6F, -1F, 2.0F, 5.0F, 2.0F), ModelTransform.of(0F, 5.8F, 0F, 0.418879F, 0F, -0.122173F));
        p_shin_l.addChild("foot_l", ModelPartBuilder.create().uv(44, 0).cuboid(-1.5F, 0F, -4.4F, 3.0F, 1.0F, 6.0F), ModelTransform.of(0F, 5F, 0.2F, -0.139626F, -0.244346F, 0.0349066F));
        ModelPartData p_thigh_r = p_hips.addChild("thigh_r", ModelPartBuilder.create().uv(16, 0).mirrored().cuboid(-1F, 0F, -1F, 2.0F, 6.0F, 2.0F).mirrored(false), ModelTransform.of(-1.5F, 0.6F, 0F, -0.279253F, 0F, -0.0872665F));
        ModelPartData p_shin_r = p_thigh_r.addChild("shin_r", ModelPartBuilder.create().uv(24, 0).mirrored().cuboid(-1.5F, -1.2F, -1.6F, 3.0F, 3.0F, 3.0F).mirrored(false).uv(36, 0).mirrored().cuboid(-1F, 0.6F, -1F, 2.0F, 5.0F, 2.0F).mirrored(false), ModelTransform.of(0F, 5.8F, 0F, 0.418879F, 0F, 0.122173F));
        p_shin_r.addChild("foot_r", ModelPartBuilder.create().uv(44, 0).mirrored().cuboid(-1.5F, 0F, -4.4F, 3.0F, 1.0F, 6.0F).mirrored(false), ModelTransform.of(0F, 5F, 0.2F, -0.139626F, 0.244346F, -0.0349066F));
        ModelPartData p_torso = p_hips.addChild("torso", ModelPartBuilder.create().uv(0, 6).cuboid(-2.5F, -4F, -1.5F, 5.0F, 4.0F, 3.0F), ModelTransform.of(0F, -1.6F, 0F, 0.383972F, 0F, 0F));
        ModelPartData p_chest = p_torso.addChild("chest", ModelPartBuilder.create().uv(24, 7).cuboid(-3.5F, -6F, -2F, 7.0F, 6.0F, 4.0F), ModelTransform.of(0F, -3.8F, 0F, 0.279253F, 0F, 0F));
        ModelPartData p_shawl = p_chest.addChild("shawl", ModelPartBuilder.create().uv(0, 17).cuboid(-5F, -0.9F, -3F, 10.0F, 2.0F, 7.0F), ModelTransform.of(0F, -6F, 0.2F, 0F, 0F, 0F));
        p_shawl.addChild("back", ModelPartBuilder.create().uv(34, 17).cuboid(-5F, 0F, -0.5F, 10.0F, 13.0F, 1.0F), ModelTransform.of(0F, 0.7F, 3.4F, -0.383972F, 0F, 0F));
        p_shawl.addChild("side_l", ModelPartBuilder.create().uv(0, 26).cuboid(-0.5F, 0F, -3F, 1.0F, 10.0F, 6.0F), ModelTransform.of(4.6F, 0.6F, 0.4F, -0.314159F, 0F, -0.122173F));
        p_shawl.addChild("front_l", ModelPartBuilder.create().uv(46, 7).cuboid(-2F, 0F, -0.5F, 4.0F, 9.0F, 1.0F), ModelTransform.of(3F, 0.8F, -2.7F, -0.453786F, 0.10472F, 0.0872665F));
        p_shawl.addChild("side_r", ModelPartBuilder.create().uv(0, 26).mirrored().cuboid(-0.5F, 0F, -3F, 1.0F, 10.0F, 6.0F).mirrored(false), ModelTransform.of(-4.6F, 0.6F, 0.4F, -0.314159F, 0F, 0.122173F));
        p_shawl.addChild("front_r", ModelPartBuilder.create().uv(46, 7).mirrored().cuboid(-2F, 0F, -0.5F, 4.0F, 9.0F, 1.0F).mirrored(false), ModelTransform.of(-3F, 0.8F, -2.7F, -0.453786F, -0.10472F, -0.0872665F));
        ModelPartData p_neck = p_chest.addChild("neck", ModelPartBuilder.create().uv(56, 7).cuboid(-1F, -3.4F, -1F, 2.0F, 4.0F, 2.0F), ModelTransform.of(0F, -5.8F, -1F, 0.453786F, 0F, 0F));
        ModelPartData p_head = p_neck.addChild("head", ModelPartBuilder.create().uv(14, 31).cuboid(-3.5F, -6F, -4F, 7.0F, 6.0F, 7.0F).uv(42, 31).cuboid(-3F, -0.4F, -3.6F, 6.0F, 1.0F, 5.0F).uv(0, 13).cuboid(-4F, -5.2F, -4.7F, 8.0F, 1.0F, 2.0F), ModelTransform.of(0F, -3F, -0.2F, -0.872665F, 0F, 0F));
        p_head.addChild("jaw", ModelPartBuilder.create().uv(42, 37).cuboid(-2.5F, 0F, -4F, 5.0F, 2.0F, 5.0F), ModelTransform.of(0F, 0.4F, 0.6F, 0.15708F, 0F, 0F));
        p_head.addChild("nose", ModelPartBuilder.create().uv(16, 8).cuboid(-1F, 0F, -2F, 2.0F, 2.0F, 2.0F).uv(20, 12).cuboid(-0.5F, 1.8F, -1.8F, 1.0F, 3.0F, 1.0F, new Dilation(-0.14F)), ModelTransform.of(0F, -3F, -3.8F, -0.244346F, 0F, 0F));
        p_head.addChild("ear_l", ModelPartBuilder.create().uv(56, 13).cuboid(0F, -1.5F, 0F, 1.0F, 4.0F, 3.0F), ModelTransform.of(3.4F, -3.4F, -0.4F, 0F, 0.453786F, 0.10472F));
        p_head.addChild("ear_r", ModelPartBuilder.create().uv(56, 13).mirrored().cuboid(-1F, -1.5F, 0F, 1.0F, 4.0F, 3.0F).mirrored(false), ModelTransform.of(-3.4F, -3.4F, -0.4F, 0F, -0.453786F, -0.10472F));
        p_head.addChild("lock0", ModelPartBuilder.create().uv(56, 20).cuboid(-1F, -4F, -1F, 2.0F, 4.0F, 2.0F).uv(14, 26).cuboid(-0.5F, -8F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(0F, -5.6F, -2.6F, -1.0821F, 0F, 0F));
        p_head.addChild("lock1", ModelPartBuilder.create().uv(56, 20).cuboid(-1F, -4F, -1F, 2.0F, 4.0F, 2.0F).uv(14, 26).cuboid(-0.5F, -8F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(2.3F, -5.6F, -1.4F, -1.15192F, 0.453786F, 0F));
        p_head.addChild("lock2", ModelPartBuilder.create().uv(56, 20).cuboid(-1F, -4F, -1F, 2.0F, 4.0F, 2.0F).uv(14, 26).cuboid(-0.5F, -8F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(-2.3F, -5.6F, -1.4F, -1.15192F, -0.453786F, 0F));
        p_head.addChild("lock3", ModelPartBuilder.create().uv(56, 20).cuboid(-1F, -4F, -1F, 2.0F, 4.0F, 2.0F, new Dilation(-0.18F)).uv(14, 26).cuboid(-0.5F, -7F, -0.5F, 1.0F, 4.0F, 1.0F, new Dilation(-0.12F)), ModelTransform.of(1.4F, -5.6F, 1.2F, -1.36136F, 0.244346F, 0F));
        p_head.addChild("lock4", ModelPartBuilder.create().uv(56, 20).cuboid(-1F, -4F, -1F, 2.0F, 4.0F, 2.0F, new Dilation(-0.18F)).uv(14, 26).cuboid(-0.5F, -7F, -0.5F, 1.0F, 4.0F, 1.0F, new Dilation(-0.12F)), ModelTransform.of(-1.4F, -5.6F, 1.2F, -1.36136F, -0.244346F, 0F));
        p_head.addChild("lock5", ModelPartBuilder.create().uv(56, 20).cuboid(-1F, -4F, -1F, 2.0F, 4.0F, 2.0F, new Dilation(-0.18F)).uv(14, 26).cuboid(-0.5F, -7F, -0.5F, 1.0F, 4.0F, 1.0F, new Dilation(-0.12F)), ModelTransform.of(0F, -5.6F, 2.4F, -1.6057F, 0F, 0F));
        ModelPartData p_arm_l = p_chest.addChild("arm_l", ModelPartBuilder.create().uv(0, 42).cuboid(-1F, 0F, -1F, 2.0F, 7.0F, 2.0F), ModelTransform.of(3.9F, -4.6F, -0.6F, -0.663225F, 0F, -0.174533F));
        ModelPartData p_fore_l = p_arm_l.addChild("fore_l", ModelPartBuilder.create().uv(8, 44).cuboid(-1.5F, -1.2F, -1.4F, 3.0F, 3.0F, 3.0F, new Dilation(-0.2F)).uv(20, 44).cuboid(-1F, 0F, -1F, 2.0F, 7.0F, 2.0F), ModelTransform.of(0F, 6.6F, 0F, -1.67552F, 1.0821F, 0.0698132F));
        p_fore_l.addChild("hand_l", ModelPartBuilder.create().uv(28, 44).cuboid(-1.5F, 0F, -1F, 3.0F, 4.0F, 2.0F), ModelTransform.of(0F, 6.7F, 0F, -0.174533F, 0F, 0F));
        ModelPartData p_arm_r = p_chest.addChild("arm_r", ModelPartBuilder.create().uv(0, 42).mirrored().cuboid(-1F, 0F, -1F, 2.0F, 7.0F, 2.0F).mirrored(false), ModelTransform.of(-3.9F, -4.6F, -0.6F, -0.523599F, 0F, 0.174533F));
        ModelPartData p_fore_r = p_arm_r.addChild("fore_r", ModelPartBuilder.create().uv(8, 44).mirrored().cuboid(-1.5F, -1.2F, -1.4F, 3.0F, 3.0F, 3.0F, new Dilation(-0.2F)).mirrored(false).uv(20, 44).mirrored().cuboid(-1F, 0F, -1F, 2.0F, 7.0F, 2.0F).mirrored(false), ModelTransform.of(0F, 6.6F, 0F, -1.67552F, -1.0821F, -0.244346F));
        p_fore_r.addChild("hand_r", ModelPartBuilder.create().uv(28, 44).mirrored().cuboid(-1.5F, 0F, -1F, 3.0F, 4.0F, 2.0F).mirrored(false), ModelTransform.of(0F, 6.7F, 0F, -0.174533F, 0F, 0F));
        return TexturedModelData.of(data, 64, 64);
    }

    static TexturedModelData moth() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-3F, -3F, -3F, 6.0F, 6.0F, 6.0F), ModelTransform.of(0F, 15F, 0F, 0F, 0F, 0F));
        ModelPartData p_mane = p_body.addChild("mane", ModelPartBuilder.create().uv(24, 0).cuboid(-4F, -4F, -1.5F, 8.0F, 7.0F, 3.0F).uv(46, 0).cuboid(-3.5F, -3.4F, -2.6F, 7.0F, 6.0F, 1.0F), ModelTransform.of(0F, -0.2F, -2.6F, -0.139626F, 0F, 0F));
        ModelPartData p_head = p_body.addChild("head", ModelPartBuilder.create().uv(46, 7).cuboid(-2.5F, -2.5F, -3.6F, 5.0F, 5.0F, 4.0F).uv(24, 10).cuboid(1.2F, -2.2F, -4.2F, 2.0F, 3.0F, 3.0F).uv(24, 10).mirrored().cuboid(-3.2F, -2.2F, -4.2F, 2.0F, 3.0F, 3.0F).mirrored(false).uv(34, 10).cuboid(-1.5F, 0.6F, -4.4F, 3.0F, 2.0F, 2.0F), ModelTransform.of(0F, 0.2F, -4.6F, 0.174533F, 0F, 0F));
        ModelPartData p_tongue = p_head.addChild("tongue", ModelPartBuilder.create().uv(0, 12).cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.12F)), ModelTransform.of(0F, 2.2F, -3.8F, -0.418879F, 0F, 0F));
        p_tongue.addChild("tongue2", ModelPartBuilder.create().uv(4, 12).cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.16F)), ModelTransform.of(0F, 2.8F, 0F, 0.907571F, 0F, 0F));
        p_head.addChild("horn_l", ModelPartBuilder.create().uv(0, 16).cuboid(-1.5F, 0F, -8F, 4.0F, 0.0F, 8.0F), ModelTransform.of(1F, -2.4F, -2.6F, -0.767945F, -0.523599F, 0F));
        p_head.addChild("horn_r", ModelPartBuilder.create().uv(0, 16).mirrored().cuboid(-2.5F, 0F, -8F, 4.0F, 0.0F, 8.0F).mirrored(false), ModelTransform.of(-1F, -2.4F, -2.6F, -0.767945F, 0.523599F, 0F));
        p_body.addChild("napkin", ModelPartBuilder.create().uv(34, 14).cuboid(-3F, 0F, 0F, 6.0F, 6.0F, 0.0F), ModelTransform.of(0F, 1.6F, -5.4F, -0.244346F, 0F, 0F));
        p_mane.addChild("knot", ModelPartBuilder.create().uv(8, 12).cuboid(-4F, -3F, 0F, 8.0F, 3.0F, 0.0F), ModelTransform.of(0F, -3.6F, 0.4F, 0.488692F, 0F, 0F));
        ModelPartData p_belly_a = p_body.addChild("belly_a", ModelPartBuilder.create().uv(24, 20).cuboid(-3.5F, -3F, 0F, 7.0F, 6.0F, 4.0F), ModelTransform.of(0F, 0.2F, 2.6F, -0.244346F, 0F, 0F));
        ModelPartData p_belly_b = p_belly_a.addChild("belly_b", ModelPartBuilder.create().uv(0, 24).cuboid(-3F, -2.5F, 0F, 6.0F, 5.0F, 4.0F), ModelTransform.of(0F, 0.2F, 3.7F, -0.174533F, 0F, 0F));
        p_belly_b.addChild("belly_c", ModelPartBuilder.create().uv(46, 16).cuboid(-2F, -1.5F, 0F, 4.0F, 3.0F, 3.0F), ModelTransform.of(0F, 0.2F, 3.6F, -0.174533F, 0F, 0F));
        p_body.addChild("wing_l", ModelPartBuilder.create().uv(0, 45).cuboid(0F, 0F, -6F, 17.0F, 0.0F, 13.0F), ModelTransform.of(2F, -2.8F, -1.2F, 0F, 0F, 0F));
        p_body.addChild("hind_l", ModelPartBuilder.create().uv(0, 33).cuboid(0F, 0F, -2F, 12.0F, 0.0F, 12.0F), ModelTransform.of(2F, -2.5F, 1.2F, 0F, 0F, 0F));
        p_body.addChild("wing_r", ModelPartBuilder.create().uv(0, 45).mirrored().cuboid(-17F, 0F, -6F, 17.0F, 0.0F, 13.0F).mirrored(false), ModelTransform.of(-2F, -2.8F, -1.2F, 0F, 0F, 0F));
        p_body.addChild("hind_r", ModelPartBuilder.create().uv(0, 33).mirrored().cuboid(-12F, 0F, -2F, 12.0F, 0.0F, 12.0F).mirrored(false), ModelTransform.of(-2F, -2.5F, 1.2F, 0F, 0F, 0F));
        ModelPartData p_leg0_l = p_body.addChild("leg0_l", ModelPartBuilder.create().uv(24, 16).cuboid(0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new Dilation(-0.1F)), ModelTransform.of(2.2F, 2.4F, -2.2F, 0F, 0.418879F, 0.698132F));
        p_leg0_l.addChild("shin0_l", ModelPartBuilder.create().uv(24, 18).cuboid(0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new Dilation(-0.18F)), ModelTransform.of(3.6F, 0F, 0F, 0F, 0F, 1.0821F));
        ModelPartData p_leg0_r = p_body.addChild("leg0_r", ModelPartBuilder.create().uv(24, 16).mirrored().cuboid(-4F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new Dilation(-0.1F)).mirrored(false), ModelTransform.of(-2.2F, 2.4F, -2.2F, 0F, -0.418879F, -0.698132F));
        p_leg0_r.addChild("shin0_r", ModelPartBuilder.create().uv(24, 18).mirrored().cuboid(-4F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new Dilation(-0.18F)).mirrored(false), ModelTransform.of(-3.6F, 0F, 0F, 0F, 0F, -1.0821F));
        ModelPartData p_leg1_l = p_body.addChild("leg1_l", ModelPartBuilder.create().uv(24, 16).cuboid(0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new Dilation(-0.1F)), ModelTransform.of(2.2F, 2.4F, -0.2F, 0F, 0F, 0.698132F));
        p_leg1_l.addChild("shin1_l", ModelPartBuilder.create().uv(24, 18).cuboid(0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new Dilation(-0.18F)), ModelTransform.of(3.6F, 0F, 0F, 0F, 0F, 1.0821F));
        ModelPartData p_leg1_r = p_body.addChild("leg1_r", ModelPartBuilder.create().uv(24, 16).mirrored().cuboid(-4F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new Dilation(-0.1F)).mirrored(false), ModelTransform.of(-2.2F, 2.4F, -0.2F, 0F, 0F, -0.698132F));
        p_leg1_r.addChild("shin1_r", ModelPartBuilder.create().uv(24, 18).mirrored().cuboid(-4F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new Dilation(-0.18F)).mirrored(false), ModelTransform.of(-3.6F, 0F, 0F, 0F, 0F, -1.0821F));
        ModelPartData p_leg2_l = p_body.addChild("leg2_l", ModelPartBuilder.create().uv(24, 16).cuboid(0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new Dilation(-0.1F)), ModelTransform.of(2.2F, 2.4F, 1.8F, 0F, -0.418879F, 0.698132F));
        p_leg2_l.addChild("shin2_l", ModelPartBuilder.create().uv(24, 18).cuboid(0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new Dilation(-0.18F)), ModelTransform.of(3.6F, 0F, 0F, 0F, 0F, 1.0821F));
        ModelPartData p_leg2_r = p_body.addChild("leg2_r", ModelPartBuilder.create().uv(24, 16).mirrored().cuboid(-4F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new Dilation(-0.1F)).mirrored(false), ModelTransform.of(-2.2F, 2.4F, 1.8F, 0F, 0.418879F, -0.698132F));
        p_leg2_r.addChild("shin2_r", ModelPartBuilder.create().uv(24, 18).mirrored().cuboid(-4F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new Dilation(-0.18F)).mirrored(false), ModelTransform.of(-3.6F, 0F, 0F, 0F, 0F, -1.0821F));
        return TexturedModelData.of(data, 64, 64);
    }

    static TexturedModelData snail() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_rear = root.addChild("rear", ModelPartBuilder.create().uv(0, 0).cuboid(-3F, -3F, 0F, 6.0F, 3.0F, 5.0F), ModelTransform.of(0F, 24F, 6F, 0F, 0F, 0F));
        ModelPartData p_tip = p_rear.addChild("tip", ModelPartBuilder.create().uv(22, 0).cuboid(-2F, -2F, 0F, 4.0F, 2.0F, 5.0F), ModelTransform.of(0F, 0F, 4.6F, 0F, 0F, 0F));
        p_tip.addChild("tip2", ModelPartBuilder.create().uv(40, 0).cuboid(-1F, -1F, 0F, 2.0F, 1.0F, 3.0F), ModelTransform.of(0F, 0F, 4.6F, 0F, 0F, 0F));
        root.addChild("mid", ModelPartBuilder.create().uv(50, 0).cuboid(-3.5F, -4F, -2F, 7.0F, 4.0F, 8.0F), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        ModelPartData p_fore = root.addChild("fore", ModelPartBuilder.create().uv(22, 7).cuboid(-3F, -4F, -6F, 6.0F, 4.0F, 6.0F), ModelTransform.of(0F, 24F, -2F, 0F, 0F, 0F));
        ModelPartData p_neck = p_fore.addChild("neck", ModelPartBuilder.create().uv(46, 12).cuboid(-2.5F, -2.5F, -6F, 5.0F, 4.0F, 7.0F), ModelTransform.of(0F, -1.8F, -4.6F, -0.593412F, 0F, 0F));
        ModelPartData p_head = p_neck.addChild("head", ModelPartBuilder.create().uv(70, 12).cuboid(-3F, -3F, -5F, 6.0F, 5.0F, 6.0F), ModelTransform.of(0F, -0.6F, -5.4F, 0.698132F, 0F, 0F));
        p_head.addChild("lip", ModelPartBuilder.create().uv(80, 0).cuboid(-2F, -0.2F, -1.8F, 4.0F, 1.0F, 3.0F), ModelTransform.of(0F, 1.6F, -3.6F, 0.10472F, 0F, 0F));
        ModelPartData p_stalk_l = p_head.addChild("stalk_l", ModelPartBuilder.create().uv(46, 4).cuboid(-0.5F, -6F, -0.5F, 1.0F, 6.0F, 1.0F), ModelTransform.of(1.7F, -2.6F, -2.8F, -0.174533F, 0F, 0.349066F));
        p_stalk_l.addChild("eye_l", ModelPartBuilder.create().uv(80, 4).cuboid(-1.5F, -2.4F, -1.6F, 3.0F, 3.0F, 3.0F), ModelTransform.of(0F, -5.6F, 0F, 0F, 0F, 0F));
        p_head.addChild("feel_l", ModelPartBuilder.create().uv(0, 8).cuboid(-0.5F, -0.5F, -3F, 1.0F, 1.0F, 3.0F, new Dilation(-0.1F)), ModelTransform.of(1.7F, 1F, -4.8F, 0.279253F, -0.314159F, 0F));
        ModelPartData p_stalk_r = p_head.addChild("stalk_r", ModelPartBuilder.create().uv(46, 4).mirrored().cuboid(-0.5F, -6F, -0.5F, 1.0F, 6.0F, 1.0F).mirrored(false), ModelTransform.of(-1.7F, -2.6F, -2.8F, -0.174533F, 0F, -0.349066F));
        p_stalk_r.addChild("eye_r", ModelPartBuilder.create().uv(80, 4).mirrored().cuboid(-1.5F, -2.4F, -1.6F, 3.0F, 3.0F, 3.0F).mirrored(false), ModelTransform.of(0F, -5.6F, 0F, 0F, 0F, 0F));
        p_head.addChild("feel_r", ModelPartBuilder.create().uv(0, 8).mirrored().cuboid(-0.5F, -0.5F, -3F, 1.0F, 1.0F, 3.0F, new Dilation(-0.1F)).mirrored(false), ModelTransform.of(-1.7F, 1F, -4.8F, 0.279253F, 0.314159F, 0F));
        ModelPartData p_shell = root.addChild("shell", ModelPartBuilder.create(), ModelTransform.of(0F, 20.6F, 2.2F, -0.122173F, 0F, 0F));
        ModelPartData p_wheel = p_shell.addChild("wheel", ModelPartBuilder.create().uv(0, 17).cuboid(-4F, -7F, -3F, 8.0F, 14.0F, 6.0F).uv(28, 23).cuboid(-4F, -5.5F, -5.5F, 8.0F, 11.0F, 11.0F, new Dilation(0.01F)).uv(0, 45).cuboid(-4F, -3F, -7F, 8.0F, 6.0F, 14.0F, new Dilation(0.02F)), ModelTransform.of(0F, -7.2F, 0F, 0F, 0F, 0F));
        ModelPartData p_boss_l = p_wheel.addChild("boss_l", ModelPartBuilder.create().uv(66, 23).cuboid(0F, -3F, -3F, 1.0F, 6.0F, 6.0F), ModelTransform.of(4F, 0F, 0F, 0F, 0F, 0F));
        p_boss_l.addChild("shut_l", ModelPartBuilder.create().uv(8, 8).cuboid(0F, -2F, 0F, 0.0F, 4.0F, 4.0F), ModelTransform.of(1.1F, 0F, -2.2F, 0F, 0F, 0F));
        ModelPartData p_boss_r = p_wheel.addChild("boss_r", ModelPartBuilder.create().uv(66, 23).mirrored().cuboid(-1F, -3F, -3F, 1.0F, 6.0F, 6.0F).mirrored(false), ModelTransform.of(-4F, 0F, 0F, 0F, 0F, 0F));
        p_boss_r.addChild("shut_r", ModelPartBuilder.create().uv(8, 8).mirrored().cuboid(0F, -2F, 0F, 0.0F, 4.0F, 4.0F).mirrored(false), ModelTransform.of(-1.1F, 0F, -2.2F, 0F, 0F, 0F));
        p_wheel.addChild("stack", ModelPartBuilder.create().uv(80, 23).cuboid(-1.5F, -4F, -1.5F, 3.0F, 4.0F, 3.0F).uv(28, 17).cuboid(-2F, -4.8F, -2F, 4.0F, 1.0F, 4.0F), ModelTransform.of(0F, -6.4F, 2.4F, 0.15708F, 0F, -0.0872665F));
        p_wheel.addChild("porch", ModelPartBuilder.create().uv(66, 35).cuboid(-5F, -1F, -4F, 10.0F, 1.0F, 5.0F), ModelTransform.of(0F, -1.2F, -6.2F, 0.418879F, 0F, 0F));
        p_wheel.addChild("door", ModelPartBuilder.create().uv(0, 37).cuboid(-3.5F, -1.4F, 0F, 7.0F, 5.0F, 1.0F), ModelTransform.of(0F, 1F, -7.3F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 96, 96);
    }

    static TexturedModelData chick() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-3F, -3F, -2.6F, 6.0F, 5.0F, 6.0F).uv(0, 11).cuboid(-2F, -2.2F, -3.1F, 4.0F, 3.0F, 1.0F), ModelTransform.of(0F, 19.6F, 0.2F, 0F, 0F, 0F));
        p_body.addChild("rump", ModelPartBuilder.create().uv(10, 11).cuboid(-1.5F, -1F, 0F, 3.0F, 2.0F, 2.0F), ModelTransform.of(0F, -1.6F, 3F, 0.558505F, 0F, 0F));
        ModelPartData p_head = p_body.addChild("head", ModelPartBuilder.create().uv(0, 15).cuboid(-2.5F, -5F, -2.8F, 5.0F, 5.0F, 5.0F).uv(0, 25).cuboid(-3F, -2.2F, -2.2F, 6.0F, 2.0F, 3.0F), ModelTransform.of(0F, -2.4F, -1.2F, 0F, 0F, 0F));
        p_head.addChild("beak", ModelPartBuilder.create().uv(24, 0).cuboid(-1F, -0.8F, -1.8F, 2.0F, 1.0F, 2.0F), ModelTransform.of(0F, -1.9F, -2.6F, 0F, 0F, 0F));
        p_head.addChild("low", ModelPartBuilder.create().uv(24, 3).cuboid(-1F, -0.1F, -1.4F, 2.0F, 1.0F, 2.0F, new Dilation(-0.14F)), ModelTransform.of(0F, -1.7F, -2.6F, 0F, 0F, 0F));
        p_head.addChild("cap", ModelPartBuilder.create().uv(0, 30).cuboid(-3F, -2.6F, -3F, 6.0F, 4.0F, 6.0F).uv(0, 40).cuboid(-2F, -3.5F, -2F, 4.0F, 1.0F, 4.0F), ModelTransform.of(0F, -4F, -0.2F, -0.122173F, 0F, 0.122173F));
        p_body.addChild("wing_l", ModelPartBuilder.create().uv(20, 11).cuboid(0F, 0F, -1F, 1.0F, 3.0F, 4.0F), ModelTransform.of(3F, -1.8F, -0.8F, 0F, 0F, -0.0698132F));
        p_body.addChild("leg_l", ModelPartBuilder.create().uv(24, 6).cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.1F)).uv(20, 18).cuboid(-1.5F, 2.6F, -2F, 3.0F, 0.0F, 3.0F), ModelTransform.of(1.4F, 1.8F, 0.4F, 0F, 0F, 0F));
        p_body.addChild("wing_r", ModelPartBuilder.create().uv(20, 11).mirrored().cuboid(-1F, 0F, -1F, 1.0F, 3.0F, 4.0F).mirrored(false), ModelTransform.of(-3F, -1.8F, -0.8F, 0F, 0F, 0.0698132F));
        p_body.addChild("leg_r", ModelPartBuilder.create().uv(24, 6).mirrored().cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.1F)).mirrored(false).uv(20, 18).mirrored().cuboid(-1.5F, 2.6F, -2F, 3.0F, 0.0F, 3.0F).mirrored(false), ModelTransform.of(-1.4F, 1.8F, 0.4F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 32, 64);
    }
}
