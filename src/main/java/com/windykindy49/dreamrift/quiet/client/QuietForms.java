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
        ModelPartData p_neck = p_body.addChild("neck", ModelPartBuilder.create().uv(0, 9).cuboid(-4F, -2F, -4F, 8.0F, 2.0F, 8.0F), ModelTransform.of(0F, -9F, 0F, 0F, 0F, 0F));
        ModelPartData p_throat = p_neck.addChild("throat", ModelPartBuilder.create().uv(76, 18).cuboid(-2.5F, -2F, -2.5F, 5.0F, 2.0F, 5.0F), ModelTransform.of(0F, -2F, 0F, 0F, 0F, 0F));
        p_throat.addChild("tip", ModelPartBuilder.create().uv(120, 0).cuboid(-1F, -3F, -1F, 2.0F, 3.0F, 2.0F), ModelTransform.of(0F, -2F, 0F, 0F, 0F, 0.122173F));
        p_body.addChild("room", ModelPartBuilder.create().uv(96, 18).cuboid(-3.5F, -3F, -3.5F, 7.0F, 6.0F, 7.0F), ModelTransform.of(0F, -4.8F, 0F, 0F, 0F, 0F));
        p_body.addChild("eye_l", ModelPartBuilder.create().uv(120, 5).cuboid(-1F, -1.5F, 0F, 2.0F, 3.0F, 1.0F), ModelTransform.of(2.5F, -4.6F, -6.04F, 0F, 0F, 0F));
        p_body.addChild("eye_r", ModelPartBuilder.create().uv(120, 5).mirrored().cuboid(-1F, -1.5F, 0F, 2.0F, 3.0F, 1.0F).mirrored(false), ModelTransform.of(-2.5F, -4.6F, -6.04F, 0F, 0F, 0F));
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
}
