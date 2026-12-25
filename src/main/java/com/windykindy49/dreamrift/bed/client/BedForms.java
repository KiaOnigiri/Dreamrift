package com.windykindy49.dreamrift.bed.client;

import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;

/** Written by tools/bed_mobs.py, which draws the skins as well: the forms of whoever moves in the chapter. Not to be edited by hand. */
final class BedForms {
    private BedForms() {
    }

    static TexturedModelData dust() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-4F, -8F, -4F, 8.0F, 7.0F, 8.0F).uv(32, 0).cuboid(-5.5F, -6.6F, -3F, 11.0F, 4.0F, 6.0F).uv(66, 0).cuboid(-3F, -6.2F, 3F, 6.0F, 4.0F, 3.0F).uv(84, 0).cuboid(-3F, -9.4F, -2.6F, 6.0F, 2.0F, 6.0F).uv(66, 8).cuboid(-3F, -1.3F, -3.2F, 6.0F, 1.0F, 6.0F).uv(0, 15).cuboid(-5F, -9.4F, -5F, 10.0F, 9.0F, 10.0F).uv(40, 15).cuboid(-6F, -10.4F, -6F, 12.0F, 11.0F, 12.0F), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        p_body.addChild("lump_a", ModelPartBuilder.create().uv(108, 0).cuboid(-2.5F, -2F, -2.5F, 5.0F, 4.0F, 5.0F), ModelTransform.of(3.3F, -3F, 2.2F, 0.314159F, 0.593412F, 0.20944F));
        p_body.addChild("lump_b", ModelPartBuilder.create().uv(90, 8).cuboid(-2F, -2F, -2F, 4.0F, 4.0F, 4.0F), ModelTransform.of(-2.8F, -7F, 1.6F, -0.244346F, 0.418879F, 0.418879F));
        p_body.addChild("slant_a", ModelPartBuilder.create().uv(88, 16).cuboid(-10F, -7F, 0F, 20.0F, 14.0F, 0.0F), ModelTransform.of(0F, -6F, 0F, 0.139626F, 0.698132F, 0F));
        p_body.addChild("slant_b", ModelPartBuilder.create().uv(88, 30).cuboid(-10F, -7F, 0F, 20.0F, 14.0F, 0.0F), ModelTransform.of(0F, -6F, 0F, -0.10472F, -0.907571F, 0F));
        p_body.addChild("thread", ModelPartBuilder.create().uv(106, 9).cuboid(-1F, -3F, 0F, 8.0F, 6.0F, 0.0F), ModelTransform.of(4F, -6F, -4.9F, 0F, -0.837758F, 0.244346F));
        p_body.addChild("crumb", ModelPartBuilder.create().uv(32, 10).cuboid(-1F, -0.4F, -1F, 2.0F, 1.0F, 2.0F), ModelTransform.of(1.3F, -10.4F, -1.6F, 0.174533F, 0.453786F, -0.139626F));
        p_body.addChild("ear_l", ModelPartBuilder.create().uv(0, 34).cuboid(-1.5F, -8F, -1F, 3.0F, 9.0F, 2.0F).uv(10, 34).cuboid(-3.5F, -11F, 0F, 7.0F, 12.0F, 0.0F), ModelTransform.of(2.2F, -9F, 0F, -0.174533F, 0F, 0.279253F));
        p_body.addChild("ear_r", ModelPartBuilder.create().uv(0, 34).mirrored().cuboid(-1.5F, -8F, -1F, 3.0F, 9.0F, 2.0F).mirrored(false).uv(10, 34).mirrored().cuboid(-3.5F, -11F, 0F, 7.0F, 12.0F, 0.0F).mirrored(false), ModelTransform.of(-2.2F, -9F, 0F, -0.279253F, 0F, -0.349066F));
        return TexturedModelData.of(data, 128, 64);
    }

    static TexturedModelData sock() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-6F, -11F, -13F, 12.0F, 9.0F, 14.0F).uv(52, 0).cuboid(-5F, -13F, -4F, 10.0F, 3.0F, 7.0F).uv(86, 0).cuboid(-5F, -10F, -16F, 10.0F, 7.0F, 3.0F), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        ModelPartData p_jaw = p_head.addChild("jaw", ModelPartBuilder.create().uv(52, 10).cuboid(-5F, -1F, -13F, 10.0F, 3.0F, 13.0F), ModelTransform.of(0F, -3F, -1F, 0.10472F, 0F, 0F));
        p_jaw.addChild("tongue", ModelPartBuilder.create().uv(98, 10).cuboid(-1F, -0.5F, -7F, 2.0F, 0.0F, 8.0F), ModelTransform.of(0F, 0F, -12F, 0F, 0F, 0F));
        p_head.addChild("eye_l", ModelPartBuilder.create().uv(112, 0).cuboid(-2F, -4F, -1F, 4.0F, 4.0F, 1.0F), ModelTransform.of(4.5F, -11.5F, -8F, -0.418879F, -0.314159F, 0.139626F));
        p_head.addChild("eye_r", ModelPartBuilder.create().uv(112, 5).cuboid(-2F, -4F, -1F, 4.0F, 4.0F, 1.0F), ModelTransform.of(-4.5F, -11.5F, -8F, -0.418879F, 0.314159F, -0.139626F));
        root.addChild("length", ModelPartBuilder.create().uv(0, 23).cuboid(-5.5F, -10.5F, -6F, 11.0F, 10.0F, 12.0F).uv(46, 26).cuboid(-6F, -11F, 3F, 12.0F, 11.0F, 4.0F), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        root.addChild("tail", ModelPartBuilder.create().uv(78, 26).cuboid(-4F, -8F, -5F, 8.0F, 7.0F, 10.0F).uv(46, 41).cuboid(-3F, -6F, 4F, 6.0F, 5.0F, 6.0F), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        ModelPartData p_pair = root.addChild("pair", ModelPartBuilder.create(), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        p_pair.addChild("under", ModelPartBuilder.create().uv(70, 43).cuboid(-3F, -3F, -8F, 6.0F, 3.0F, 9.0F).uv(0, 45).cuboid(-3F, -3F, 1F, 10.0F, 3.0F, 6.0F).uv(98, 18).cuboid(-3.5F, -3.6F, -11F, 7.0F, 4.0F, 3.0F).uv(100, 43).cuboid(-4F, -3.4F, 4F, 4.0F, 3.0F, 4.0F).uv(100, 50).cuboid(6.4F, -3.3F, 1.5F, 4.0F, 3.0F, 5.0F), ModelTransform.of(-2F, 0F, 1F, 0F, 0.418879F, 0F));
        p_pair.addChild("over", ModelPartBuilder.create().uv(70, 43).cuboid(-3F, -3F, -8F, 6.0F, 3.0F, 9.0F).uv(0, 45).cuboid(-3F, -3F, 1F, 10.0F, 3.0F, 6.0F).uv(98, 18).cuboid(-3.5F, -3.6F, -11F, 7.0F, 4.0F, 3.0F).uv(100, 43).cuboid(-4F, -3.4F, 4F, 4.0F, 3.0F, 4.0F).uv(100, 50).cuboid(6.4F, -3.3F, 1.5F, 4.0F, 3.0F, 5.0F), ModelTransform.of(-1F, -3F, -1F, 0.0349066F, -0.802851F, 0.0523599F));
        return TexturedModelData.of(data, 128, 64);
    }

    static TexturedModelData tin() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-4.5F, -13F, -3F, 9.0F, 13.0F, 6.0F).uv(30, 0).cuboid(-5F, -1.5F, -2.5F, 10.0F, 5.0F, 6.0F).uv(62, 0).cuboid(-3F, -14F, -2.5F, 6.0F, 2.0F, 5.0F).uv(62, 7).cuboid(-3.5F, -11.5F, 3F, 7.0F, 8.0F, 3.0F).uv(30, 11).cuboid(4F, -13.7F, -3F, 4.0F, 2.0F, 6.0F).uv(50, 18).cuboid(-8F, -13.7F, -3F, 4.0F, 2.0F, 6.0F), ModelTransform.of(0F, 10F, 0F, 0F, 0F, 0F));
        ModelPartData p_head = p_body.addChild("head", ModelPartBuilder.create().uv(0, 19).cuboid(-3.5F, -7F, -3.5F, 7.0F, 7.0F, 7.0F).uv(84, 0).cuboid(-0.5F, -4F, -4.5F, 1.0F, 2.0F, 1.0F).uv(28, 26).cuboid(-4F, -15F, -4F, 8.0F, 9.0F, 8.0F).uv(60, 26).cuboid(-4.5F, -16F, -4.5F, 9.0F, 1.0F, 9.0F).uv(70, 18).cuboid(-3.5F, -7.2F, -6F, 7.0F, 1.0F, 3.0F), ModelTransform.of(0F, -14F, 0F, 0F, 0F, 0F));
        p_head.addChild("plume", ModelPartBuilder.create().uv(88, 0).cuboid(-1F, -6F, -1F, 2.0F, 7.0F, 2.0F), ModelTransform.of(0F, -15.5F, -3.5F, 0.10472F, 0F, 0F));
        p_body.addChild("arm_l", ModelPartBuilder.create().uv(0, 33).cuboid(-1.5F, -1.5F, -2F, 3.0F, 10.0F, 4.0F).uv(82, 9).cuboid(-1.5F, 8F, -2F, 3.0F, 3.0F, 4.0F, new Dilation(-0.1F)), ModelTransform.of(6F, -11.5F, 0F, 0F, 0F, 0F));
        ModelPartData p_arm_r = p_body.addChild("arm_r", ModelPartBuilder.create().uv(0, 33).mirrored().cuboid(-1.5F, -1.5F, -2F, 3.0F, 10.0F, 4.0F).mirrored(false).uv(82, 9).mirrored().cuboid(-1.5F, 8F, -2F, 3.0F, 3.0F, 4.0F, new Dilation(-0.1F)).mirrored(false), ModelTransform.of(-6F, -11.5F, 0F, 0F, 0F, 0F));
        root.addChild("leg_l", ModelPartBuilder.create().uv(60, 36).cuboid(-2F, 0F, -2F, 4.0F, 11.0F, 4.0F).uv(76, 36).cuboid(-2F, 10F, -3F, 4.0F, 4.0F, 5.0F, new Dilation(0.15F)), ModelTransform.of(2.4F, 10F, 0F, 0F, 0F, 0F));
        root.addChild("leg_r", ModelPartBuilder.create().uv(60, 36).mirrored().cuboid(-2F, 0F, -2F, 4.0F, 11.0F, 4.0F).mirrored(false).uv(76, 36).mirrored().cuboid(-2F, 10F, -3F, 4.0F, 4.0F, 5.0F, new Dilation(0.15F)).mirrored(false), ModelTransform.of(-2.4F, 10F, 0F, 0F, 0F, 0F));
        p_arm_r.addChild("rifle", ModelPartBuilder.create().uv(14, 43).cuboid(-1F, -2F, 1F, 2.0F, 4.0F, 9.0F).uv(36, 51).cuboid(-0.5F, -1.5F, -17F, 1.0F, 2.0F, 18.0F).uv(76, 45).cuboid(-0.5F, -1F, -26F, 1.0F, 1.0F, 9.0F), ModelTransform.of(0F, 9.5F, 0F, 0F, 0F, 0F));
        p_body.addChild("key", ModelPartBuilder.create().uv(50, 11).cuboid(-0.5F, -0.5F, 0F, 1.0F, 1.0F, 5.0F).uv(28, 19).cuboid(-3F, -1.5F, 4.5F, 6.0F, 3.0F, 1.0F), ModelTransform.of(0F, -7F, 6F, 0F, 0F, 0F));
        p_body.addChild("spring", ModelPartBuilder.create().uv(14, 33).cuboid(-2F, -2F, 0F, 4.0F, 4.0F, 1.0F).uv(14, 38).cuboid(-1.4F, -1.5F, 2F, 4.0F, 4.0F, 1.0F).uv(36, 43).cuboid(-2F, -2F, 4F, 4.0F, 4.0F, 1.0F).uv(46, 43).cuboid(-1.4F, -1.5F, 6F, 4.0F, 4.0F, 1.0F), ModelTransform.of(1.5F, -8F, 5.5F, -0.349066F, 0.436332F, 0F));
        return TexturedModelData.of(data, 96, 96);
    }

    static TexturedModelData captain() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-4.5F, -13F, -3F, 9.0F, 13.0F, 6.0F).uv(30, 0).cuboid(-5F, -1.5F, -2.5F, 10.0F, 5.0F, 6.0F).uv(62, 0).cuboid(-3F, -14F, -2.5F, 6.0F, 2.0F, 5.0F).uv(62, 7).cuboid(-3.5F, -11.5F, 3F, 7.0F, 8.0F, 3.0F).uv(30, 11).cuboid(4F, -13.7F, -3F, 4.0F, 2.0F, 6.0F).uv(50, 18).cuboid(-8F, -13.7F, -3F, 4.0F, 2.0F, 6.0F), ModelTransform.of(0F, 10F, 0F, 0F, 0F, 0F));
        ModelPartData p_head = p_body.addChild("head", ModelPartBuilder.create().uv(0, 19).cuboid(-3.5F, -7F, -3.5F, 7.0F, 7.0F, 7.0F).uv(84, 0).cuboid(-0.5F, -4F, -4.5F, 1.0F, 2.0F, 1.0F).uv(28, 26).cuboid(-4F, -11F, -3F, 8.0F, 5.0F, 6.0F), ModelTransform.of(0F, -14F, 0F, 0F, 0F, 0F));
        p_head.addChild("flap_f", ModelPartBuilder.create().uv(56, 26).cuboid(-9F, -8F, -0.5F, 18.0F, 8.0F, 1.0F), ModelTransform.of(0F, -6.6F, -4F, -0.122173F, 0F, 0F));
        p_head.addChild("flap_b", ModelPartBuilder.create().uv(56, 35).cuboid(-9F, -9F, -0.5F, 18.0F, 9.0F, 1.0F), ModelTransform.of(0F, -6.6F, 3.6F, 0.122173F, 0F, 0F));
        p_head.addChild("plume", ModelPartBuilder.create().uv(84, 3).cuboid(-1.5F, -4F, -1.5F, 3.0F, 6.0F, 3.0F), ModelTransform.of(0F, -13.5F, -4.5F, 0F, 0F, 0F));
        ModelPartData p_arm_l = p_body.addChild("arm_l", ModelPartBuilder.create().uv(82, 12).cuboid(-1.5F, -1.5F, -2F, 3.0F, 10.0F, 4.0F).uv(28, 19).cuboid(-1.5F, 8F, -2F, 3.0F, 3.0F, 4.0F, new Dilation(-0.1F)), ModelTransform.of(6F, -11.5F, 0F, 0F, 0F, 0F));
        p_body.addChild("arm_r", ModelPartBuilder.create().uv(82, 12).mirrored().cuboid(-1.5F, -1.5F, -2F, 3.0F, 10.0F, 4.0F).mirrored(false).uv(28, 19).mirrored().cuboid(-1.5F, 8F, -2F, 3.0F, 3.0F, 4.0F, new Dilation(-0.1F)).mirrored(false), ModelTransform.of(-6F, -11.5F, 0F, 0F, 0F, 0F));
        root.addChild("leg_l", ModelPartBuilder.create().uv(0, 33).cuboid(-2F, 0F, -2F, 4.0F, 11.0F, 4.0F).uv(16, 37).cuboid(-2F, 10F, -3F, 4.0F, 4.0F, 5.0F, new Dilation(0.15F)), ModelTransform.of(2.4F, 10F, 0F, 0F, 0F, 0F));
        root.addChild("leg_r", ModelPartBuilder.create().uv(0, 33).cuboid(-2F, 0F, -2F, 4.0F, 5.0F, 4.0F).uv(34, 37).cuboid(-1F, 5F, -1F, 2.0F, 9.0F, 2.0F), ModelTransform.of(-2.4F, 10F, 0F, 0F, 0F, 0F));
        p_arm_l.addChild("sabre", ModelPartBuilder.create().uv(50, 11).cuboid(-1F, -1.5F, -1F, 2.0F, 3.0F, 2.0F).uv(42, 37).cuboid(-0.5F, 1F, -1F, 1.0F, 14.0F, 2.0F), ModelTransform.of(1F, 8.5F, -0.5F, 0.349066F, 0F, 0F));
        return TexturedModelData.of(data, 96, 96);
    }

    static TexturedModelData bear() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-8F, -17F, -6F, 16.0F, 17.0F, 12.0F).uv(56, 0).cuboid(-9F, -8F, -6.5F, 18.0F, 8.0F, 13.0F).uv(118, 0).cuboid(-5.5F, -15F, -7.2F, 11.0F, 13.0F, 2.0F).uv(38, 51).cuboid(-8.6F, -17.6F, -6.6F, 17.0F, 3.0F, 13.0F), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        p_body.addChild("head", ModelPartBuilder.create().uv(56, 21).cuboid(-10F, -15F, -7.5F, 20.0F, 15.0F, 15.0F).uv(126, 15).cuboid(-4.5F, -7F, -11F, 9.0F, 6.0F, 5.0F).uv(144, 0).cuboid(-2F, -7.8F, -12F, 4.0F, 3.0F, 2.0F).uv(126, 26).cuboid(5.5F, -19.5F, -2F, 6.0F, 7.0F, 4.0F).uv(0, 29).cuboid(-11.5F, -19.5F, -2F, 6.0F, 7.0F, 4.0F), ModelTransform.of(0F, -16F, -0.5F, 0F, 0F, 0F));
        p_body.addChild("arm_l", ModelPartBuilder.create().uv(20, 29).cuboid(-1.5F, -2F, -3.5F, 6.0F, 13.0F, 7.0F).uv(126, 37).cuboid(-1F, 10F, -3F, 5.0F, 2.0F, 6.0F), ModelTransform.of(8.5F, -14.5F, -1F, -0.663225F, 0F, -0.244346F));
        p_body.addChild("arm_r", ModelPartBuilder.create().uv(20, 29).mirrored().cuboid(-4.5F, -2F, -3.5F, 6.0F, 13.0F, 7.0F).mirrored(false).uv(126, 37).mirrored().cuboid(-4F, 10F, -3F, 5.0F, 2.0F, 6.0F).mirrored(false), ModelTransform.of(-8.5F, -14.5F, -1F, -0.663225F, 0F, 0.244346F));
        p_body.addChild("leg_l", ModelPartBuilder.create().uv(0, 49).cuboid(-3.5F, -4F, -12F, 7.0F, 8.0F, 12.0F).uv(144, 5).cuboid(-3F, -3.5F, -13F, 6.0F, 7.0F, 2.0F), ModelTransform.of(6F, -4F, -4F, 0F, -0.279253F, 0F));
        p_body.addChild("leg_r", ModelPartBuilder.create().uv(0, 49).mirrored().cuboid(-3.5F, -4F, -12F, 7.0F, 8.0F, 12.0F).mirrored(false).uv(144, 5).mirrored().cuboid(-3F, -3.5F, -13F, 6.0F, 7.0F, 2.0F).mirrored(false), ModelTransform.of(-6F, -4F, -4F, 0F, 0.279253F, 0F));
        ModelPartData p_bow = p_body.addChild("bow", ModelPartBuilder.create().uv(146, 26).cuboid(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 2.0F), ModelTransform.of(0F, -15.5F, -8F, 0F, 0F, 0F));
        p_bow.addChild("wing_l", ModelPartBuilder.create().uv(146, 31).cuboid(0F, -2.5F, -1F, 6.0F, 5.0F, 1.0F), ModelTransform.of(1F, 0F, 0F, 0F, -0.174533F, -0.139626F));
        p_bow.addChild("wing_r", ModelPartBuilder.create().uv(146, 31).mirrored().cuboid(-6F, -2.5F, -1F, 6.0F, 5.0F, 1.0F).mirrored(false), ModelTransform.of(-1F, 0F, 0F, 0F, 0.174533F, 0.139626F));
        return TexturedModelData.of(data, 160, 96);
    }

    static TexturedModelData car() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-12F, -7F, -25F, 24.0F, 3.0F, 48.0F).uv(0, 51).cuboid(-11F, -14F, -24F, 22.0F, 8.0F, 16.0F).uv(76, 51).cuboid(-9F, -12F, -27F, 18.0F, 7.0F, 3.0F).uv(76, 61).cuboid(9F, -14F, -9F, 3.0F, 8.0F, 24.0F).uv(0, 75).cuboid(-12F, -14F, -9F, 3.0F, 8.0F, 24.0F).uv(54, 93).cuboid(-11F, -15F, 14F, 22.0F, 9.0F, 9.0F).uv(0, 107).cuboid(-9F, -9F, 0F, 18.0F, 3.0F, 6.0F).uv(118, 51).cuboid(-9F, -15F, 5F, 18.0F, 7.0F, 2.0F).uv(0, 107).cuboid(-9F, -9F, 9F, 18.0F, 3.0F, 6.0F).uv(116, 93).cuboid(-9F, -13.5F, -9F, 18.0F, 6.0F, 1.0F).uv(144, 0).cuboid(7F, -15.5F, -26F, 4.0F, 4.0F, 3.0F).uv(144, 7).cuboid(-11F, -15.5F, -26F, 4.0F, 4.0F, 3.0F).uv(48, 111).cuboid(-13F, -6F, -29F, 26.0F, 2.0F, 2.0F).uv(48, 111).cuboid(-13F, -6F, 24F, 26.0F, 2.0F, 2.0F), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        p_body.addChild("pane", ModelPartBuilder.create().uv(116, 100).cuboid(-9F, -8F, 0F, 18.0F, 8.0F, 0.0F), ModelTransform.of(0F, -13.5F, -8.5F, -0.314159F, 0F, 0F));
        root.addChild("wheel", ModelPartBuilder.create().uv(144, 14).cuboid(-2F, -5F, -2F, 4.0F, 10.0F, 4.0F).uv(130, 60).cuboid(-2F, -4F, -4F, 4.0F, 8.0F, 8.0F, new Dilation(0.012F)).uv(130, 76).cuboid(-2F, -2F, -5F, 4.0F, 4.0F, 10.0F, new Dilation(0.024F)).uv(144, 28).cuboid(-2.5F, -2F, -1F, 5.0F, 4.0F, 2.0F).uv(54, 75).cuboid(-2.5F, -2F, -2F, 5.0F, 4.0F, 4.0F, new Dilation(0.012F)).uv(54, 83).cuboid(-2.5F, -1F, -2F, 5.0F, 2.0F, 4.0F, new Dilation(0.024F)), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_body.addChild("steer", ModelPartBuilder.create().uv(144, 34).cuboid(-3F, -3F, -0.5F, 6.0F, 6.0F, 1.0F), ModelTransform.of(-4.5F, -11F, -6.5F, -0.558505F, 0F, 0F));
        root.addChild("key", ModelPartBuilder.create().uv(144, 41).cuboid(-1F, -1F, 0F, 2.0F, 2.0F, 6.0F).uv(116, 108).cuboid(-5F, -3F, 5.5F, 10.0F, 6.0F, 1.0F), ModelTransform.of(0F, 12F, 23F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 160, 128);
    }

    static TexturedModelData engine() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-13F, -12F, -34F, 26.0F, 4.0F, 68.0F).uv(0, 72).cuboid(-9F, -30F, -30F, 18.0F, 18.0F, 40.0F).uv(0, 130).cuboid(-11F, -27F, -29.5F, 22.0F, 12.0F, 39.0F).uv(116, 72).cuboid(-8F, -29F, -32F, 16.0F, 16.0F, 2.0F).uv(0, 181).cuboid(-13F, -40F, 10F, 26.0F, 28.0F, 20.0F).uv(0, 229).cuboid(-15F, -43F, 7F, 30.0F, 3.0F, 26.0F).uv(116, 90).cuboid(-12F, -24F, 30F, 24.0F, 12.0F, 4.0F).uv(152, 106).cuboid(-4F, -34F, -10F, 8.0F, 5.0F, 8.0F).uv(176, 72).cuboid(-1F, -34F, 3F, 2.0F, 4.0F, 2.0F).uv(116, 119).cuboid(-14F, -13F, -37F, 28.0F, 6.0F, 3.0F).uv(176, 78).cuboid(7F, -12F, -40F, 4.0F, 4.0F, 3.0F).uv(176, 85).cuboid(-11F, -12F, -40F, 4.0F, 4.0F, 3.0F).uv(172, 92).cuboid(-2.5F, -36F, -33F, 5.0F, 6.0F, 4.0F), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        p_body.addChild("chimney", ModelPartBuilder.create().uv(152, 72).cuboid(-3F, -10F, -3F, 6.0F, 11.0F, 6.0F).uv(116, 106).cuboid(-4.5F, -14F, -4.5F, 9.0F, 4.0F, 9.0F), ModelTransform.of(0F, -30F, -24F, 0F, 0F, 0F));
        root.addChild("wheel", ModelPartBuilder.create().uv(122, 128).cuboid(-1.5F, -8F, -4F, 3.0F, 16.0F, 8.0F).uv(144, 128).cuboid(-1.5F, -6F, -6F, 3.0F, 12.0F, 12.0F, new Dilation(0.012F)).uv(122, 152).cuboid(-1.5F, -4F, -8F, 3.0F, 8.0F, 16.0F, new Dilation(0.024F)), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("small", ModelPartBuilder.create().uv(178, 119).cuboid(-1.5F, -5F, -2F, 3.0F, 10.0F, 4.0F).uv(160, 152).cuboid(-1.5F, -4F, -4F, 3.0F, 8.0F, 8.0F, new Dilation(0.012F)).uv(160, 168).cuboid(-1.5F, -2F, -5F, 3.0F, 4.0F, 10.0F, new Dilation(0.024F)), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("rod", ModelPartBuilder.create().uv(92, 181).cuboid(-0.5F, -1F, -13F, 1.0F, 2.0F, 27.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("key", ModelPartBuilder.create().uv(172, 102).cuboid(0F, -1F, -1F, 5.0F, 2.0F, 2.0F).uv(148, 182).cuboid(4.5F, -3F, -6F, 1.0F, 6.0F, 12.0F), ModelTransform.of(13F, -2F, 4F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 192, 288);
    }

    static TexturedModelData wagon() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-13F, -12F, -30F, 26.0F, 3.0F, 60.0F).uv(0, 63).cuboid(11F, -21F, -30F, 2.0F, 9.0F, 60.0F).uv(0, 63).mirrored().cuboid(-13F, -21F, -30F, 2.0F, 9.0F, 60.0F).mirrored(false).uv(124, 63).cuboid(-11F, -21F, -30F, 22.0F, 9.0F, 2.0F).uv(124, 63).cuboid(-11F, -21F, 28F, 22.0F, 9.0F, 2.0F).uv(0, 132).cuboid(-11F, -13F, -28F, 22.0F, 2.0F, 56.0F).uv(124, 74).cuboid(-10F, -16F, -16F, 20.0F, 3.0F, 9.0F).uv(124, 74).cuboid(-10F, -16F, 8F, 20.0F, 3.0F, 9.0F).uv(172, 0).cuboid(-1.5F, -11F, -34F, 3.0F, 2.0F, 5.0F), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        root.addChild("wheel", ModelPartBuilder.create().uv(172, 7).cuboid(-1.5F, -6F, -3F, 3.0F, 12.0F, 6.0F).uv(124, 86).cuboid(-1.5F, -5F, -5F, 3.0F, 10.0F, 10.0F, new Dilation(0.012F)).uv(150, 86).cuboid(-1.5F, -3F, -6F, 3.0F, 6.0F, 12.0F, new Dilation(0.024F)), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 192, 192);
    }

    static TexturedModelData yoyo() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("disc", ModelPartBuilder.create().uv(0, 0).cuboid(-2F, -4F, 0.5F, 4.0F, 8.0F, 2.0F).uv(12, 0).cuboid(-3F, -3F, 0.5F, 6.0F, 6.0F, 2.0F, new Dilation(0.012F)).uv(28, 0).cuboid(-4F, -2F, 0.5F, 8.0F, 4.0F, 2.0F, new Dilation(0.024F)).uv(0, 0).cuboid(-2F, -4F, -2.5F, 4.0F, 8.0F, 2.0F).uv(12, 0).cuboid(-3F, -3F, -2.5F, 6.0F, 6.0F, 2.0F, new Dilation(0.012F)).uv(28, 0).cuboid(-4F, -2F, -2.5F, 8.0F, 4.0F, 2.0F, new Dilation(0.024F)).uv(28, 6).cuboid(-1F, -1F, -0.5F, 2.0F, 2.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 48, 32);
    }

    static TexturedModelData top() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("top", ModelPartBuilder.create().uv(0, 0).cuboid(-1F, -2F, -1F, 2.0F, 2.0F, 2.0F).uv(8, 0).cuboid(-3F, -4F, -2F, 6.0F, 2.0F, 4.0F).uv(28, 0).cuboid(-2F, -4F, -2F, 4.0F, 2.0F, 4.0F, new Dilation(0.012F)).uv(44, 0).cuboid(-2F, -4F, -3F, 4.0F, 2.0F, 6.0F, new Dilation(0.024F)).uv(0, 6).cuboid(-5F, -6F, -2F, 10.0F, 2.0F, 4.0F).uv(28, 8).cuboid(-4F, -6F, -4F, 8.0F, 2.0F, 8.0F, new Dilation(0.012F)).uv(0, 12).cuboid(-2F, -6F, -5F, 4.0F, 2.0F, 10.0F, new Dilation(0.024F)).uv(28, 18).cuboid(-6F, -9F, -3F, 12.0F, 3.0F, 6.0F).uv(0, 27).cuboid(-5F, -9F, -5F, 10.0F, 3.0F, 10.0F, new Dilation(0.012F)).uv(0, 40).cuboid(-3F, -9F, -6F, 6.0F, 3.0F, 12.0F, new Dilation(0.024F)).uv(40, 27).cuboid(-4F, -10F, -2F, 8.0F, 1.0F, 4.0F).uv(40, 32).cuboid(-3F, -10F, -3F, 6.0F, 1.0F, 6.0F, new Dilation(0.012F)).uv(40, 39).cuboid(-2F, -10F, -4F, 4.0F, 1.0F, 8.0F, new Dilation(0.024F)).uv(36, 48).cuboid(-1F, -15F, -1F, 2.0F, 5.0F, 2.0F), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 64, 64);
    }

    static TexturedModelData bundle() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-5F, -7F, -5F, 10.0F, 7.0F, 10.0F).uv(40, 0).cuboid(-3F, -9F, -3F, 6.0F, 2.0F, 6.0F), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        p_body.addChild("end0", ModelPartBuilder.create().uv(40, 8).cuboid(-1.5F, -5F, -0.5F, 3.0F, 6.0F, 1.0F), ModelTransform.of(-1.4F, -9F, 0F, 0F, -0.523599F, -0.418879F));
        p_body.addChild("end1", ModelPartBuilder.create().uv(40, 8).mirrored().cuboid(-1.5F, -5F, -0.5F, 3.0F, 6.0F, 1.0F).mirrored(false), ModelTransform.of(1.4F, -9F, 0F, 0F, 0.523599F, 0.418879F));
        return TexturedModelData.of(data, 64, 32);
    }

    static TexturedModelData parcel() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-6F, -7F, -4F, 12.0F, 7.0F, 9.0F).uv(0, 16).cuboid(-6F, -7F, -1F, 12.0F, 7.0F, 2.0F, new Dilation(0.2F)).uv(42, 0).cuboid(-1F, -7F, -4F, 2.0F, 7.0F, 9.0F, new Dilation(0.25F)), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        p_body.addChild("bow_l", ModelPartBuilder.create().uv(28, 16).cuboid(0F, -2F, -1.5F, 4.0F, 2.0F, 3.0F), ModelTransform.of(0.5F, -7.2F, 0.5F, 0F, 0F, -0.418879F));
        p_body.addChild("bow_r", ModelPartBuilder.create().uv(28, 16).mirrored().cuboid(-4F, -2F, -1.5F, 4.0F, 2.0F, 3.0F).mirrored(false), ModelTransform.of(-0.5F, -7.2F, 0.5F, 0F, 0F, 0.418879F));
        return TexturedModelData.of(data, 64, 32);
    }

    static TexturedModelData musicbox() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-16F, -2F, -9F, 32.0F, 2.0F, 20.0F).uv(0, 22).cuboid(-15F, -11F, -8F, 30.0F, 9.0F, 18.0F).uv(0, 49).cuboid(-15.5F, -12F, -8.5F, 31.0F, 1.0F, 19.0F), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        p_body.addChild("lid", ModelPartBuilder.create().uv(0, 69).cuboid(-15F, -3F, -18F, 30.0F, 3.0F, 18.0F).uv(0, 90).cuboid(-13F, 0.12F, -16F, 26.0F, 0.0F, 14.0F), ModelTransform.of(0F, -12F, 10F, -1.36136F, 0F, 0F));
        ModelPartData p_dancer = p_body.addChild("dancer", ModelPartBuilder.create().uv(104, 0).cuboid(-3F, -1F, -3F, 6.0F, 1.0F, 6.0F).uv(104, 7).cuboid(-4F, -6F, -2F, 8.0F, 1.0F, 4.0F).uv(104, 12).cuboid(-3F, -6F, -3F, 6.0F, 1.0F, 6.0F, new Dilation(0.012F)).uv(104, 19).cuboid(-2F, -6F, -4F, 4.0F, 1.0F, 8.0F, new Dilation(0.024F)).uv(96, 28).cuboid(-2F, -5.4F, -2F, 4.0F, 1.0F, 4.0F).uv(96, 22).cuboid(-0.5F, -4.5F, -0.5F, 1.0F, 4.0F, 1.0F).uv(112, 28).cuboid(-1F, -9F, -0.5F, 2.0F, 3.0F, 1.0F).uv(118, 28).cuboid(-1F, -11.5F, -1F, 2.0F, 2.0F, 2.0F).uv(112, 32).cuboid(-1F, -12F, -0.6F, 2.0F, 1.0F, 2.0F, new Dilation(0.2F)), ModelTransform.of(0F, -12F, 1F, 0F, 0F, 0F));
        ModelPartData p_arm_l = p_dancer.addChild("arm_l", ModelPartBuilder.create().uv(100, 22).cuboid(-0.5F, -3F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(1F, -8.6F, 0F, 0F, 0F, 0.558505F));
        p_arm_l.addChild("hand_l", ModelPartBuilder.create().uv(120, 32).cuboid(-0.5F, -2.6F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.02F)), ModelTransform.of(0F, -3F, 0F, 0F, 0F, -1.11701F));
        ModelPartData p_arm_r = p_dancer.addChild("arm_r", ModelPartBuilder.create().uv(124, 32).cuboid(-0.5F, -3F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-1F, -8.6F, 0F, 0F, 0F, -0.558505F));
        p_arm_r.addChild("hand_r", ModelPartBuilder.create().uv(96, 33).cuboid(-0.5F, -2.6F, -0.5F, 1.0F, 3.0F, 1.0F, new Dilation(-0.02F)), ModelTransform.of(0F, -3F, 0F, 0F, 0F, 1.11701F));
        p_body.addChild("key", ModelPartBuilder.create().uv(100, 33).cuboid(0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F).uv(100, 35).cuboid(3.5F, -2F, -3F, 1.0F, 4.0F, 6.0F), ModelTransform.of(15F, -6F, 1F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 128, 128);
    }

    static TexturedModelData branch() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_arm = root.addChild("arm", ModelPartBuilder.create().uv(0, 0).cuboid(-7F, -4F, 0F, 14.0F, 60.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_f0 = p_arm.addChild("f0", ModelPartBuilder.create().uv(28, 0).cuboid(-3F, -17F, 0F, 6.0F, 18.0F, 0.0F), ModelTransform.of(-6F, -2F, 0F, 0F, 0F, -0.802851F));
        p_f0.addChild("g0", ModelPartBuilder.create().uv(40, 0).cuboid(-4F, -17F, 0F, 8.0F, 18.0F, 0.0F), ModelTransform.of(0F, -15F, 0F, 0F, 0F, 0.280998F));
        ModelPartData p_f1 = p_arm.addChild("f1", ModelPartBuilder.create().uv(56, 0).cuboid(-3F, -21F, 0F, 6.0F, 22.0F, 0.0F), ModelTransform.of(-3F, -4F, 0F, 0F, 0F, -0.349066F));
        p_f1.addChild("g1", ModelPartBuilder.create().uv(68, 0).cuboid(-4F, -21F, 0F, 8.0F, 22.0F, 0.0F), ModelTransform.of(0F, -19F, 0F, 0F, 0F, 0.122173F));
        ModelPartData p_f2 = p_arm.addChild("f2", ModelPartBuilder.create().uv(84, 0).cuboid(-3F, -23F, 0F, 6.0F, 24.0F, 0.0F), ModelTransform.of(1F, -5F, 0F, 0F, 0F, 0.0349066F));
        p_f2.addChild("g2", ModelPartBuilder.create().uv(96, 0).cuboid(-4F, -23F, 0F, 8.0F, 24.0F, 0.0F), ModelTransform.of(0F, -21F, 0F, 0F, 0F, -0.0122173F));
        ModelPartData p_f3 = p_arm.addChild("f3", ModelPartBuilder.create().uv(112, 0).cuboid(-3F, -20F, 0F, 6.0F, 21.0F, 0.0F), ModelTransform.of(4F, -4F, 0F, 0F, 0F, 0.383972F));
        p_f3.addChild("g3", ModelPartBuilder.create().uv(28, 18).cuboid(-4F, -20F, 0F, 8.0F, 21.0F, 0.0F), ModelTransform.of(0F, -18F, 0F, 0F, 0F, -0.13439F));
        ModelPartData p_f4 = p_arm.addChild("f4", ModelPartBuilder.create().uv(44, 18).cuboid(-3F, -15F, 0F, 6.0F, 16.0F, 0.0F), ModelTransform.of(7F, 2F, 0F, 0F, 0F, 0.977384F));
        p_f4.addChild("g4", ModelPartBuilder.create().uv(112, 21).cuboid(-4F, -15F, 0F, 8.0F, 16.0F, 0.0F), ModelTransform.of(0F, -13F, 0F, 0F, 0F, -0.342085F));
        return TexturedModelData.of(data, 128, 128);
    }

    static TexturedModelData doll() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-3F, -4F, -2F, 6.0F, 5.0F, 4.0F).uv(20, 0).cuboid(-4F, -10F, -2.5F, 8.0F, 7.0F, 5.0F).uv(46, 0).cuboid(-3.5F, -8.4F, -3.4F, 7.0F, 4.0F, 2.0F).uv(64, 0).cuboid(-4.5F, -10.6F, -3F, 9.0F, 2.0F, 6.0F, new Dilation(0.1F)).uv(94, 0).cuboid(-3.5F, -1.2F, -2.5F, 7.0F, 2.0F, 5.0F, new Dilation(0.15F)), ModelTransform.of(0F, 3F, 0F, 0F, 0F, 0F));
        ModelPartData p_bow_back = p_body.addChild("bow_back", ModelPartBuilder.create().uv(118, 0).cuboid(-1.5F, -1.5F, 0F, 3.0F, 3.0F, 2.0F), ModelTransform.of(0F, -0.4F, 2.6F, 0.20944F, 0F, 0F));
        p_bow_back.addChild("loop_l", ModelPartBuilder.create().uv(128, 0).cuboid(0F, -2.5F, -0.8F, 6.0F, 5.0F, 2.0F), ModelTransform.of(0.8F, 0F, 1F, 0F, 0F, 0.314159F));
        p_bow_back.addChild("tail_l", ModelPartBuilder.create().uv(144, 0).cuboid(-1.5F, 0F, 0F, 3.0F, 9.0F, 1.0F), ModelTransform.of(1.4F, 1F, 1F, 0.174533F, 0F, -0.174533F));
        p_bow_back.addChild("loop_r", ModelPartBuilder.create().uv(128, 0).mirrored().cuboid(-6F, -2.5F, -0.8F, 6.0F, 5.0F, 2.0F).mirrored(false), ModelTransform.of(-0.8F, 0F, 1F, 0F, 0F, -0.314159F));
        p_bow_back.addChild("tail_r", ModelPartBuilder.create().uv(144, 0).mirrored().cuboid(-1.5F, 0F, 0F, 3.0F, 9.0F, 1.0F).mirrored(false), ModelTransform.of(-1.4F, 1F, 1F, 0.174533F, 0F, 0.174533F));
        ModelPartData p_neck = p_body.addChild("neck", ModelPartBuilder.create().uv(46, 6).cuboid(-1.5F, -2.6F, -1.5F, 3.0F, 4.0F, 3.0F), ModelTransform.of(0F, -10F, 0F, 0F, 0F, 0F));
        ModelPartData p_head = p_neck.addChild("head", ModelPartBuilder.create().uv(94, 7).cuboid(-4.5F, -10F, -4.2F, 9.0F, 10.0F, 8.0F).uv(58, 8).cuboid(-2.5F, -1.2F, -4F, 5.0F, 2.0F, 5.0F, new Dilation(-0.05F)).uv(152, 0).cuboid(-0.5F, -4.6F, -5F, 1.0F, 2.0F, 1.0F).uv(0, 12).cuboid(-5F, -11.6F, -4F, 10.0F, 4.0F, 9.0F).uv(128, 10).cuboid(-4F, -12.6F, -3F, 8.0F, 2.0F, 7.0F).uv(38, 15).cuboid(-5F, -8.6F, 1.4F, 10.0F, 9.0F, 4.0F).uv(78, 8).cuboid(0.3F, -11.2F, -5.2F, 5.0F, 4.0F, 2.0F).uv(78, 8).mirrored().cuboid(-5.3F, -11.2F, -5.2F, 5.0F, 4.0F, 2.0F).mirrored(false), ModelTransform.of(0F, -1.6F, 0F, 0F, 0F, 0F));
        p_head.addChild("curl0_l", ModelPartBuilder.create().uv(78, 14).cuboid(-1.5F, 0F, -1.5F, 3.0F, 4.0F, 3.0F).uv(66, 15).cuboid(-1F, 3.3F, -1.8F, 3.0F, 4.0F, 3.0F).uv(152, 3).cuboid(-1.3F, 6.6F, -0.6F, 2.0F, 4.0F, 2.0F), ModelTransform.of(4.9F, -7.6F, -2.6F, -0.0698132F, 0F, -0.0872665F));
        p_head.addChild("curl1_l", ModelPartBuilder.create().uv(128, 19).cuboid(-1.5F, 0F, -1.5F, 3.0F, 4.0F, 3.0F).uv(140, 19).cuboid(-1F, 3.795F, -1.8F, 3.0F, 4.0F, 3.0F).uv(152, 19).cuboid(-1.3F, 7.59F, -0.6F, 2.0F, 4.0F, 2.0F), ModelTransform.of(5.3F, -8F, 0.4F, 0.0349066F, 0F, -0.0872665F));
        p_head.addChild("curl2_l", ModelPartBuilder.create().uv(78, 21).cuboid(-1.5F, 0F, -1.5F, 3.0F, 4.0F, 3.0F).uv(66, 22).cuboid(-1F, 3.465F, -1.8F, 3.0F, 4.0F, 3.0F).uv(0, 25).cuboid(-1.3F, 6.93F, -0.6F, 2.0F, 4.0F, 2.0F), ModelTransform.of(4.4F, -7.4F, 3.4F, 0.139626F, 0F, -0.0872665F));
        p_head.addChild("curl0_r", ModelPartBuilder.create().uv(78, 14).mirrored().cuboid(-1.5F, 0F, -1.5F, 3.0F, 4.0F, 3.0F).mirrored(false).uv(66, 15).mirrored().cuboid(-2F, 3.3F, -1.8F, 3.0F, 4.0F, 3.0F).mirrored(false).uv(152, 3).mirrored().cuboid(-0.7F, 6.6F, -0.6F, 2.0F, 4.0F, 2.0F).mirrored(false), ModelTransform.of(-4.9F, -7.6F, -2.6F, -0.0698132F, 0F, 0.0872665F));
        p_head.addChild("curl1_r", ModelPartBuilder.create().uv(128, 19).mirrored().cuboid(-1.5F, 0F, -1.5F, 3.0F, 4.0F, 3.0F).mirrored(false).uv(140, 19).mirrored().cuboid(-2F, 3.795F, -1.8F, 3.0F, 4.0F, 3.0F).mirrored(false).uv(152, 19).mirrored().cuboid(-0.7F, 7.59F, -0.6F, 2.0F, 4.0F, 2.0F).mirrored(false), ModelTransform.of(-5.3F, -8F, 0.4F, 0.0349066F, 0F, 0.0872665F));
        p_head.addChild("curl2_r", ModelPartBuilder.create().uv(78, 21).mirrored().cuboid(-1.5F, 0F, -1.5F, 3.0F, 4.0F, 3.0F).mirrored(false).uv(66, 22).mirrored().cuboid(-2F, 3.465F, -1.8F, 3.0F, 4.0F, 3.0F).mirrored(false).uv(0, 25).mirrored().cuboid(-0.7F, 6.93F, -0.6F, 2.0F, 4.0F, 2.0F).mirrored(false), ModelTransform.of(-4.4F, -7.4F, 3.4F, 0.139626F, 0F, 0.0872665F));
        ModelPartData p_bow = p_head.addChild("bow", ModelPartBuilder.create().uv(8, 25).cuboid(-1.5F, -2F, -1.5F, 3.0F, 3.0F, 3.0F), ModelTransform.of(0F, -12F, 0.5F, -0.10472F, 0F, 0F));
        p_bow.addChild("wing_l", ModelPartBuilder.create().uv(20, 25).cuboid(0F, -2.5F, -1F, 7.0F, 5.0F, 2.0F), ModelTransform.of(1F, -0.8F, 0F, 0F, -0.139626F, -0.418879F));
        p_bow.addChild("wing_r", ModelPartBuilder.create().uv(20, 25).mirrored().cuboid(-7F, -2.5F, -1F, 7.0F, 5.0F, 2.0F).mirrored(false), ModelTransform.of(-1F, -0.8F, 0F, 0F, 0.139626F, 0.418879F));
        ModelPartData p_arm_l = p_body.addChild("arm_l", ModelPartBuilder.create().uv(90, 25).cuboid(-1.4F, -1.6F, -2.5F, 5.0F, 5.0F, 5.0F).uv(110, 25).cuboid(-0.9F, 3F, -2F, 4.0F, 1.0F, 4.0F).uv(126, 26).cuboid(-0.4F, 3.4F, -1.5F, 3.0F, 5.0F, 3.0F, new Dilation(-0.1F)).uv(90, 14).cuboid(0.6F, 5F, -0.5F, 1.0F, 7.0F, 1.0F), ModelTransform.of(4.4F, -8.8F, 0F, 0F, 0F, 0F));
        ModelPartData p_fore_l = p_arm_l.addChild("fore_l", ModelPartBuilder.create().uv(152, 25).cuboid(-1F, -1F, -1F, 2.0F, 2.0F, 2.0F, new Dilation(0.4F)).uv(138, 26).cuboid(-1.5F, 0.4F, -1.5F, 3.0F, 6.0F, 3.0F).uv(38, 28).cuboid(-2F, 4.2F, -2F, 4.0F, 2.0F, 4.0F), ModelTransform.of(1.1F, 8.4F, 0F, 0F, 0F, 0F));
        ModelPartData p_hand_l = p_fore_l.addChild("hand_l", ModelPartBuilder.create().uv(54, 28).cuboid(-1.5F, -0.2F, -1F, 3.0F, 3.0F, 2.0F).uv(64, 29).cuboid(-2.2F, 0.4F, -1.3F, 1.0F, 3.0F, 1.0F), ModelTransform.of(0F, 6.6F, 0F, 0F, 0F, 0F));
        p_hand_l.addChild("finger0_l", ModelPartBuilder.create().uv(78, 28).cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-1F, 2.6F, 0F, 0F, 0F, 0.122173F));
        p_hand_l.addChild("finger1_l", ModelPartBuilder.create().uv(82, 28).cuboid(-0.5F, 0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(0F, 2.6F, 0F, 0F, 0F, 0F));
        p_hand_l.addChild("finger2_l", ModelPartBuilder.create().uv(86, 28).cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(1F, 2.6F, 0F, 0F, 0F, -0.122173F));
        ModelPartData p_arm_r = p_body.addChild("arm_r", ModelPartBuilder.create().uv(90, 25).mirrored().cuboid(-3.6F, -1.6F, -2.5F, 5.0F, 5.0F, 5.0F).mirrored(false).uv(110, 25).mirrored().cuboid(-3.1F, 3F, -2F, 4.0F, 1.0F, 4.0F).mirrored(false).uv(126, 26).mirrored().cuboid(-2.6F, 3.4F, -1.5F, 3.0F, 5.0F, 3.0F, new Dilation(-0.1F)).mirrored(false).uv(90, 14).mirrored().cuboid(-1.6F, 5F, -0.5F, 1.0F, 7.0F, 1.0F).mirrored(false), ModelTransform.of(-4.4F, -8.8F, 0F, 0F, 0F, 0F));
        ModelPartData p_fore_r = p_arm_r.addChild("fore_r", ModelPartBuilder.create().uv(152, 25).mirrored().cuboid(-1F, -1F, -1F, 2.0F, 2.0F, 2.0F, new Dilation(0.4F)).mirrored(false).uv(138, 26).mirrored().cuboid(-1.5F, 0.4F, -1.5F, 3.0F, 6.0F, 3.0F).mirrored(false).uv(38, 28).mirrored().cuboid(-2F, 4.2F, -2F, 4.0F, 2.0F, 4.0F).mirrored(false), ModelTransform.of(-1.1F, 8.4F, 0F, 0F, 0F, 0F));
        ModelPartData p_hand_r = p_fore_r.addChild("hand_r", ModelPartBuilder.create().uv(54, 28).mirrored().cuboid(-1.5F, -0.2F, -1F, 3.0F, 3.0F, 2.0F).mirrored(false).uv(64, 29).mirrored().cuboid(1.2F, 0.4F, -1.3F, 1.0F, 3.0F, 1.0F).mirrored(false), ModelTransform.of(0F, 6.6F, 0F, 0F, 0F, 0F));
        p_hand_r.addChild("finger0_r", ModelPartBuilder.create().uv(78, 28).mirrored().cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F).mirrored(false), ModelTransform.of(-1F, 2.6F, 0F, 0F, 0F, 0.122173F));
        p_hand_r.addChild("finger1_r", ModelPartBuilder.create().uv(82, 28).mirrored().cuboid(-0.5F, 0F, -0.5F, 1.0F, 4.0F, 1.0F).mirrored(false), ModelTransform.of(0F, 2.6F, 0F, 0F, 0F, 0F));
        p_hand_r.addChild("finger2_r", ModelPartBuilder.create().uv(86, 28).mirrored().cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F).mirrored(false), ModelTransform.of(1F, 2.6F, 0F, 0F, 0F, -0.122173F));
        ModelPartData p_lap = root.addChild("lap", ModelPartBuilder.create().uv(0, 32).cuboid(-4.5F, -0.4F, -3.5F, 9.0F, 6.0F, 7.0F).uv(32, 34).cuboid(-5.5F, 4.4F, -4.5F, 11.0F, 6.0F, 9.0F).uv(110, 34).cuboid(-3.5F, 0.2F, 2.6F, 7.0F, 7.0F, 4.0F), ModelTransform.of(0F, 3F, 0F, 0F, 0F, 0F));
        ModelPartData p_hem = p_lap.addChild("hem", ModelPartBuilder.create().uv(72, 45).cuboid(-6.5F, -0.8F, -5.5F, 13.0F, 7.0F, 11.0F).uv(0, 49).cuboid(-7.5F, 4.8F, -6.5F, 15.0F, 5.0F, 13.0F).uv(56, 63).cuboid(-8F, 8.6F, -7F, 16.0F, 2.0F, 14.0F), ModelTransform.of(0F, 9.4F, 0F, 0F, 0F, 0F));
        p_hem.addChild("foot_l", ModelPartBuilder.create().uv(72, 35).cuboid(-1.5F, 0F, -6F, 3.0F, 2.0F, 7.0F).uv(150, 29).cuboid(-1F, -4F, -1F, 2.0F, 5.0F, 2.0F), ModelTransform.of(2.8F, 9.6F, 0.5F, 0F, 0F, 0F));
        p_hem.addChild("foot_r", ModelPartBuilder.create().uv(72, 35).mirrored().cuboid(-1.5F, 0F, -6F, 3.0F, 2.0F, 7.0F).mirrored(false).uv(150, 29).mirrored().cuboid(-1F, -4F, -1F, 2.0F, 5.0F, 2.0F).mirrored(false), ModelTransform.of(-2.8F, 9.6F, 0.5F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 160, 160);
    }

    static TexturedModelData moth() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-5F, -5F, -6F, 10.0F, 9.0F, 11.0F).uv(42, 0).cuboid(-5.5F, -5.6F, -7.4F, 11.0F, 9.0F, 3.0F, new Dilation(0.2F)).uv(70, 0).cuboid(-4F, -6.6F, -4F, 8.0F, 2.0F, 8.0F), ModelTransform.of(0F, 13F, 0F, 0F, 0F, 0F));
        p_body.addChild("collar0", ModelPartBuilder.create().uv(102, 0).cuboid(-7F, 0F, 0F, 14.0F, 0.0F, 9.0F), ModelTransform.of(0F, -5F, -6.6F, 0.802851F, 0F, 0F));
        p_body.addChild("collar1", ModelPartBuilder.create().uv(102, 9).cuboid(-7F, 0F, 0F, 14.0F, 0.0F, 9.0F), ModelTransform.of(0F, 3.4F, -6.6F, -0.698132F, 0F, 0F));
        p_body.addChild("collar_l", ModelPartBuilder.create().uv(70, 10).cuboid(0F, -5.5F, 0F, 0.0F, 11.0F, 9.0F), ModelTransform.of(5.2F, -1F, -6.8F, 0F, 0.698132F, 0F));
        p_body.addChild("collar_r", ModelPartBuilder.create().uv(70, 10).mirrored().cuboid(0F, -5.5F, 0F, 0.0F, 11.0F, 9.0F).mirrored(false), ModelTransform.of(-5.2F, -1F, -6.8F, 0F, -0.698132F, 0F));
        ModelPartData p_head = p_body.addChild("head", ModelPartBuilder.create().uv(42, 12).cuboid(-3.5F, -3.2F, -4F, 7.0F, 6.0F, 5.0F).uv(88, 10).cuboid(1.8F, -2.8F, -4.8F, 3.0F, 4.0F, 4.0F).uv(88, 10).mirrored().cuboid(-4.8F, -2.8F, -4.8F, 3.0F, 4.0F, 4.0F).mirrored(false).uv(88, 18).cuboid(-2.5F, -4.6F, -3.6F, 5.0F, 2.0F, 3.0F), ModelTransform.of(0F, -1.6F, -7F, 0F, 0F, 0F));
        p_head.addChild("tongue", ModelPartBuilder.create().uv(148, 0).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(0F, 2.2F, -3.6F, 0.314159F, 0F, 0F));
        ModelPartData p_horn_l = p_head.addChild("horn_l", ModelPartBuilder.create().uv(104, 18).cuboid(-4.5F, -11F, 0F, 9.0F, 11.0F, 0.0F), ModelTransform.of(1.8F, -3.4F, -3.6F, -0.349066F, -0.593412F, 0.593412F));
        p_horn_l.addChild("plume_l", ModelPartBuilder.create().uv(122, 18).cuboid(-4.5F, -11F, 0F, 9.0F, 11.0F, 0.0F), ModelTransform.of(0F, -11F, 0F, 0.523599F, 0F, 0.244346F));
        p_head.addChild("jaw_l", ModelPartBuilder.create().uv(148, 6).cuboid(-0.5F, -0.5F, -3F, 1.0F, 2.0F, 4.0F), ModelTransform.of(1.6F, 2F, -4.2F, 0F, 0F, 0F));
        ModelPartData p_horn_r = p_head.addChild("horn_r", ModelPartBuilder.create().uv(104, 18).mirrored().cuboid(-4.5F, -11F, 0F, 9.0F, 11.0F, 0.0F).mirrored(false), ModelTransform.of(-1.8F, -3.4F, -3.6F, -0.349066F, 0.593412F, -0.593412F));
        p_horn_r.addChild("plume_r", ModelPartBuilder.create().uv(122, 18).mirrored().cuboid(-4.5F, -11F, 0F, 9.0F, 11.0F, 0.0F).mirrored(false), ModelTransform.of(0F, -11F, 0F, 0.523599F, 0F, -0.244346F));
        p_head.addChild("jaw_r", ModelPartBuilder.create().uv(148, 6).mirrored().cuboid(-0.5F, -0.5F, -3F, 1.0F, 2.0F, 4.0F).mirrored(false), ModelTransform.of(-1.6F, 2F, -4.2F, 0F, 0F, 0F));
        ModelPartData p_tail = p_body.addChild("tail", ModelPartBuilder.create().uv(0, 20).cuboid(-4F, -3.6F, 0F, 8.0F, 8.0F, 6.0F), ModelTransform.of(0F, -0.6F, 4.4F, 0.174533F, 0F, 0F));
        ModelPartData p_tail2 = p_tail.addChild("tail2", ModelPartBuilder.create().uv(28, 23).cuboid(-3.5F, -3.2F, 0F, 7.0F, 7.0F, 6.0F), ModelTransform.of(0F, 0.2F, 5.4F, 0.20944F, 0F, 0F));
        p_tail2.addChild("tail3", ModelPartBuilder.create().uv(140, 18).cuboid(-2.5F, -2.4F, 0F, 5.0F, 5.0F, 5.0F), ModelTransform.of(0F, 0.2F, 5.4F, 0.20944F, 0F, 0F));
        p_body.addChild("wing_l", ModelPartBuilder.create().uv(54, 30).cuboid(0F, 0F, -9F, 28.0F, 0.0F, 20.0F), ModelTransform.of(3.6F, -4.4F, -3F, 0F, 0F, 0F));
        p_body.addChild("hind_l", ModelPartBuilder.create().uv(0, 50).cuboid(0F, 0F, -5F, 20.0F, 0.0F, 19.0F), ModelTransform.of(3.6F, -4F, 2.4F, 0F, 0F, 0F));
        ModelPartData p_leg0_l = p_body.addChild("leg0_l", ModelPartBuilder.create().uv(152, 0).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(3.4F, 3F, -4.5F, -0.453786F, 0F, -0.593412F));
        p_leg0_l.addChild("shin0_l", ModelPartBuilder.create().uv(156, 0).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(0F, 4.6F, 0F, 0F, 0F, 0.872665F));
        ModelPartData p_leg1_l = p_body.addChild("leg1_l", ModelPartBuilder.create().uv(66, 12).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(3.4F, 3F, -1.2F, 0F, 0F, -0.698132F));
        p_leg1_l.addChild("shin1_l", ModelPartBuilder.create().uv(148, 12).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(0F, 4.6F, 0F, 0F, 0F, 0.977384F));
        ModelPartData p_leg2_l = p_body.addChild("leg2_l", ModelPartBuilder.create().uv(152, 12).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(3.4F, 3F, 2.2F, 0.488692F, 0F, -0.593412F));
        p_leg2_l.addChild("shin2_l", ModelPartBuilder.create().uv(156, 12).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(0F, 4.6F, 0F, 0F, 0F, 0.872665F));
        p_body.addChild("wing_r", ModelPartBuilder.create().uv(54, 30).mirrored().cuboid(-28F, 0F, -9F, 28.0F, 0.0F, 20.0F).mirrored(false), ModelTransform.of(-3.6F, -4.4F, -3F, 0F, 0F, 0F));
        p_body.addChild("hind_r", ModelPartBuilder.create().uv(0, 50).mirrored().cuboid(-20F, 0F, -5F, 20.0F, 0.0F, 19.0F).mirrored(false), ModelTransform.of(-3.6F, -4F, 2.4F, 0F, 0F, 0F));
        ModelPartData p_leg0_r = p_body.addChild("leg0_r", ModelPartBuilder.create().uv(152, 0).mirrored().cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F).mirrored(false), ModelTransform.of(-3.4F, 3F, -4.5F, -0.453786F, 0F, 0.593412F));
        p_leg0_r.addChild("shin0_r", ModelPartBuilder.create().uv(156, 0).mirrored().cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F).mirrored(false), ModelTransform.of(0F, 4.6F, 0F, 0F, 0F, -0.872665F));
        ModelPartData p_leg1_r = p_body.addChild("leg1_r", ModelPartBuilder.create().uv(66, 12).mirrored().cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F).mirrored(false), ModelTransform.of(-3.4F, 3F, -1.2F, 0F, 0F, 0.698132F));
        p_leg1_r.addChild("shin1_r", ModelPartBuilder.create().uv(148, 12).mirrored().cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F).mirrored(false), ModelTransform.of(0F, 4.6F, 0F, 0F, 0F, -0.977384F));
        ModelPartData p_leg2_r = p_body.addChild("leg2_r", ModelPartBuilder.create().uv(152, 12).mirrored().cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F).mirrored(false), ModelTransform.of(-3.4F, 3F, 2.2F, 0.488692F, 0F, 0.593412F));
        p_leg2_r.addChild("shin2_r", ModelPartBuilder.create().uv(156, 12).mirrored().cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F).mirrored(false), ModelTransform.of(0F, 4.6F, 0F, 0F, 0F, -0.872665F));
        return TexturedModelData.of(data, 160, 128);
    }

    static TexturedModelData hamster() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-10F, -11F, -12F, 20.0F, 20.0F, 24.0F).uv(88, 0).cuboid(-11.5F, -8F, -1F, 23.0F, 18.0F, 14.0F).uv(88, 32).cuboid(-8F, -13F, -9F, 16.0F, 4.0F, 20.0F).uv(0, 44).cuboid(-8F, 5F, -11F, 16.0F, 6.0F, 22.0F).uv(162, 0).cuboid(-8F, -6F, 11.4F, 16.0F, 14.0F, 4.0F), ModelTransform.of(0F, 10F, 2F, 0F, 0F, 0F));
        p_body.addChild("stub", ModelPartBuilder.create().uv(202, 0).cuboid(-1.5F, -1.5F, -0.5F, 3.0F, 3.0F, 4.0F), ModelTransform.of(0F, 2F, 15F, 0.418879F, 0F, 0F));
        ModelPartData p_head = p_body.addChild("head", ModelPartBuilder.create().uv(162, 18).cuboid(-8F, -7.5F, -10F, 16.0F, 14.0F, 13.0F).uv(160, 45).cuboid(-6F, -9F, -7F, 12.0F, 3.0F, 9.0F).uv(76, 56).cuboid(-4.5F, -1.5F, -13.4F, 9.0F, 7.0F, 5.0F).uv(202, 7).cuboid(-1.5F, -2.6F, -14.2F, 3.0F, 2.0F, 2.0F).uv(202, 45).cuboid(4.8F, -6.2F, -10.6F, 4.0F, 5.0F, 6.0F).uv(136, 56).cuboid(4.4F, -1.4F, -12.4F, 8.0F, 6.0F, 0.0F).uv(202, 45).mirrored().cuboid(-8.8F, -6.2F, -10.6F, 4.0F, 5.0F, 6.0F).mirrored(false).uv(136, 56).mirrored().cuboid(-12.4F, -1.4F, -12.4F, 8.0F, 6.0F, 0.0F).mirrored(false), ModelTransform.of(0F, -3.4F, -11F, 0F, 0F, 0F));
        p_head.addChild("teeth", ModelPartBuilder.create().uv(216, 0).cuboid(-1.5F, 0F, -0.5F, 3.0F, 3.0F, 1.0F), ModelTransform.of(0F, 4.6F, -12.6F, 0F, 0F, 0F));
        p_head.addChild("cheek_l", ModelPartBuilder.create().uv(104, 56).cuboid(-3F, -4F, -4.6F, 7.0F, 8.0F, 9.0F), ModelTransform.of(6.4F, 3F, -5F, 0F, 0F, 0F));
        p_head.addChild("ear_l", ModelPartBuilder.create().uv(212, 7).cuboid(-2.5F, -5F, -0.5F, 5.0F, 6.0F, 1.0F).uv(216, 4).cuboid(-1.5F, -6F, -0.45F, 3.0F, 1.0F, 1.0F), ModelTransform.of(5.4F, -8F, -1.5F, -0.139626F, 0.20944F, 0.418879F));
        p_body.addChild("arm_l", ModelPartBuilder.create().uv(202, 56).cuboid(-2F, -1.5F, -2.5F, 4.0F, 6.0F, 5.0F).uv(152, 57).cuboid(-2F, 4.2F, -4F, 4.0F, 3.0F, 5.0F), ModelTransform.of(6.4F, 7F, -9F, 0F, 0F, 0F));
        p_body.addChild("leg_l", ModelPartBuilder.create().uv(170, 57).cuboid(-3F, -5F, -5F, 6.0F, 11.0F, 10.0F).uv(136, 65).cuboid(-2.5F, 5F, -7.6F, 5.0F, 3.0F, 11.0F), ModelTransform.of(8F, 6F, 7F, 0F, 0F, 0F));
        p_head.addChild("cheek_r", ModelPartBuilder.create().uv(104, 56).mirrored().cuboid(-4F, -4F, -4.6F, 7.0F, 8.0F, 9.0F).mirrored(false), ModelTransform.of(-6.4F, 3F, -5F, 0F, 0F, 0F));
        p_head.addChild("ear_r", ModelPartBuilder.create().uv(212, 7).mirrored().cuboid(-2.5F, -5F, -0.5F, 5.0F, 6.0F, 1.0F).mirrored(false).uv(216, 4).mirrored().cuboid(-1.5F, -6F, -0.45F, 3.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(-5.4F, -8F, -1.5F, -0.139626F, -0.20944F, -0.418879F));
        p_body.addChild("arm_r", ModelPartBuilder.create().uv(202, 56).mirrored().cuboid(-2F, -1.5F, -2.5F, 4.0F, 6.0F, 5.0F).mirrored(false).uv(152, 57).mirrored().cuboid(-2F, 4.2F, -4F, 4.0F, 3.0F, 5.0F).mirrored(false), ModelTransform.of(-6.4F, 7F, -9F, 0F, 0F, 0F));
        p_body.addChild("leg_r", ModelPartBuilder.create().uv(170, 57).mirrored().cuboid(-3F, -5F, -5F, 6.0F, 11.0F, 10.0F).mirrored(false).uv(136, 65).mirrored().cuboid(-2.5F, 5F, -7.6F, 5.0F, 3.0F, 11.0F).mirrored(false), ModelTransform.of(-8F, 6F, 7F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 224, 160);
    }

    static TexturedModelData pin() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("pin", ModelPartBuilder.create().uv(0, 0).cuboid(-0.5F, -0.5F, -7F, 1.0F, 1.0F, 10.0F).uv(22, 0).cuboid(-0.5F, -4.5F, -8F, 1.0F, 5.0F, 1.0F).uv(26, 0).cuboid(-0.5F, -4.5F, -7F, 1.0F, 1.0F, 4.0F).uv(36, 0).cuboid(-0.5F, -3.5F, -4F, 1.0F, 1.0F, 1.0F).uv(36, 2).cuboid(-1.5F, -1.5F, 3F, 3.0F, 3.0F, 3.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 48, 32);
    }

    static TexturedModelData slipper() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("foot", ModelPartBuilder.create().uv(0, 0).cuboid(-2.5F, 11.2F, -5F, 5.0F, 1.0F, 8.0F).uv(26, 0).cuboid(-2.5F, 8.4F, -5F, 5.0F, 3.0F, 5.0F, new Dilation(0.12F)).uv(46, 0).cuboid(-2.5F, 9.4F, 0F, 5.0F, 2.0F, 3.0F, new Dilation(0.1F)).uv(46, 5).cuboid(-2.5F, 8F, -0.6F, 5.0F, 1.0F, 1.0F, new Dilation(0.25F)).uv(46, 7).cuboid(-1.5F, 6.4F, -5.2F, 3.0F, 3.0F, 3.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 64, 32);
    }

    static TexturedModelData kerchief() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_top = root.addChild("top", ModelPartBuilder.create().uv(0, 0).cuboid(-8F, 0F, -8F, 16.0F, 0.0F, 16.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_side_n = p_top.addChild("side_n", ModelPartBuilder.create(), ModelTransform.of(0F, 0F, -8F, 0F, 0F, 0F));
        p_side_n.addChild("flap_n", ModelPartBuilder.create().uv(64, 0).cuboid(-8F, 0F, -10F, 16.0F, 0.0F, 10.0F), ModelTransform.of(0F, 0F, 0F, 0.593412F, 0F, 0F));
        ModelPartData p_side_s = p_top.addChild("side_s", ModelPartBuilder.create(), ModelTransform.of(0F, 0F, 8F, 0F, 3.14159F, 0F));
        p_side_s.addChild("flap_s", ModelPartBuilder.create().uv(64, 0).cuboid(-8F, 0F, -10F, 16.0F, 0.0F, 10.0F), ModelTransform.of(0F, 0F, 0F, 0.593412F, 0F, 0F));
        ModelPartData p_side_w = p_top.addChild("side_w", ModelPartBuilder.create(), ModelTransform.of(-8F, 0F, 0F, 0F, 1.5708F, 0F));
        p_side_w.addChild("flap_w", ModelPartBuilder.create().uv(64, 0).cuboid(-8F, 0F, -10F, 16.0F, 0.0F, 10.0F), ModelTransform.of(0F, 0F, 0F, 0.593412F, 0F, 0F));
        ModelPartData p_side_e = p_top.addChild("side_e", ModelPartBuilder.create(), ModelTransform.of(8F, 0F, 0F, 0F, -1.5708F, 0F));
        p_side_e.addChild("flap_e", ModelPartBuilder.create().uv(64, 0).cuboid(-8F, 0F, -10F, 16.0F, 0.0F, 10.0F), ModelTransform.of(0F, 0F, 0F, 0.593412F, 0F, 0F));
        ModelPartData p_turn_nw = p_top.addChild("turn_nw", ModelPartBuilder.create(), ModelTransform.of(-8F, 0F, -8F, 0F, 0.785398F, 0F));
        p_turn_nw.addChild("corner_nw", ModelPartBuilder.create().uv(64, 10).cuboid(-8F, 0F, -13F, 16.0F, 0.0F, 13.0F), ModelTransform.of(0F, 0F, 0F, 0.907571F, 0F, 0F));
        ModelPartData p_turn_ne = p_top.addChild("turn_ne", ModelPartBuilder.create(), ModelTransform.of(8F, 0F, -8F, 0F, -0.785398F, 0F));
        p_turn_ne.addChild("corner_ne", ModelPartBuilder.create().uv(64, 10).cuboid(-8F, 0F, -13F, 16.0F, 0.0F, 13.0F), ModelTransform.of(0F, 0F, 0F, 0.907571F, 0F, 0F));
        ModelPartData p_turn_sw = p_top.addChild("turn_sw", ModelPartBuilder.create(), ModelTransform.of(-8F, 0F, 8F, 0F, 2.35619F, 0F));
        p_turn_sw.addChild("corner_sw", ModelPartBuilder.create().uv(64, 10).cuboid(-8F, 0F, -13F, 16.0F, 0.0F, 13.0F), ModelTransform.of(0F, 0F, 0F, 0.907571F, 0F, 0F));
        ModelPartData p_turn_se = p_top.addChild("turn_se", ModelPartBuilder.create(), ModelTransform.of(8F, 0F, 8F, 0F, -2.35619F, 0F));
        p_turn_se.addChild("corner_se", ModelPartBuilder.create().uv(64, 10).cuboid(-8F, 0F, -13F, 16.0F, 0.0F, 13.0F), ModelTransform.of(0F, 0F, 0F, 0.907571F, 0F, 0F));
        return TexturedModelData.of(data, 128, 96);
    }

    static TexturedModelData sitter() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_hips = root.addChild("hips", ModelPartBuilder.create(), ModelTransform.of(0F, -80F, 0F, 0F, 0F, 0F));
        p_hips.addChild("trousers", ModelPartBuilder.create().uv(0, 0).cuboid(-19F, -7F, -11F, 38.0F, 20.0F, 22.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_leg_l = p_hips.addChild("leg_l", ModelPartBuilder.create().uv(120, 0).cuboid(-9F, -2F, -9F, 18.0F, 52.0F, 18.0F), ModelTransform.of(10F, 8F, 0F, 0F, 0F, -0.0523599F));
        p_leg_l.addChild("shin_l", ModelPartBuilder.create().uv(192, 0).cuboid(-8F, 0F, -8F, 16.0F, 44.0F, 17.0F).uv(258, 0).cuboid(-9F, 40F, -9F, 18.0F, 8.0F, 19.0F), ModelTransform.of(0F, 48F, 0F, 0.0698132F, 0F, 0.0349066F));
        ModelPartData p_leg_r = p_hips.addChild("leg_r", ModelPartBuilder.create().uv(120, 0).mirrored().cuboid(-9F, -2F, -9F, 18.0F, 52.0F, 18.0F).mirrored(false), ModelTransform.of(-10F, 8F, 0F, 0F, 0F, 0.0523599F));
        p_leg_r.addChild("shin_r", ModelPartBuilder.create().uv(192, 0).mirrored().cuboid(-8F, 0F, -8F, 16.0F, 44.0F, 17.0F).mirrored(false).uv(258, 0).mirrored().cuboid(-9F, 40F, -9F, 18.0F, 8.0F, 19.0F).mirrored(false), ModelTransform.of(0F, 48F, 0F, 0.0698132F, 0F, -0.0349066F));
        ModelPartData p_belt = p_hips.addChild("belt", ModelPartBuilder.create().uv(332, 0).cuboid(-20F, -3F, -12F, 40.0F, 6.0F, 24.0F).uv(460, 0).cuboid(-6F, -5F, -14F, 12.0F, 10.0F, 2.0F), ModelTransform.of(0F, -8F, 0F, 0F, 0F, 0.0698132F));
        p_belt.addChild("strap_end", ModelPartBuilder.create().uv(488, 0).cuboid(-2.5F, 0F, -0.5F, 5.0F, 34.0F, 1.0F), ModelTransform.of(8F, 0F, -13F, -0.174533F, 0F, -0.314159F));
        ModelPartData p_spine = p_hips.addChild("spine", ModelPartBuilder.create().uv(500, 0).cuboid(-1.5F, -76F, -1.5F, 3.0F, 78.0F, 3.0F), ModelTransform.of(0F, -8F, 2F, 0.174533F, 0F, 0F));
        ModelPartData p_rib0 = p_spine.addChild("rib0", ModelPartBuilder.create().uv(476, 12).cuboid(-0.5F, -8F, -0.5F, 1.0F, 8.0F, 1.0F), ModelTransform.of(0F, -66F, 0F, 0F, 0.10472F, 0.0349066F));
        ModelPartData p_rib0_l = p_rib0.addChild("rib0_l", ModelPartBuilder.create().uv(258, 27).cuboid(0F, -1.5F, -1.5F, 19.0F, 3.0F, 3.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0.279253F));
        p_rib0_l.addChild("end0_l", ModelPartBuilder.create().uv(460, 12).cuboid(0F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F), ModelTransform.of(19F, 0F, 0F, 0F, 0F, 0.453786F));
        ModelPartData p_rib0_r = p_rib0.addChild("rib0_r", ModelPartBuilder.create().uv(258, 27).mirrored().cuboid(-19F, -1.5F, -1.5F, 19.0F, 3.0F, 3.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, -0.279253F));
        p_rib0_r.addChild("end0_r", ModelPartBuilder.create().uv(460, 12).mirrored().cuboid(-5F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F).mirrored(false), ModelTransform.of(-19F, 0F, 0F, 0F, 0F, -0.453786F));
        ModelPartData p_rib1 = p_spine.addChild("rib1", ModelPartBuilder.create().uv(480, 12).cuboid(-0.5F, -8F, -0.5F, 1.0F, 8.0F, 1.0F), ModelTransform.of(0F, -52F, 0F, 0F, -0.122173F, -0.0523599F));
        ModelPartData p_rib1_l = p_rib1.addChild("rib1_l", ModelPartBuilder.create().uv(302, 30).cuboid(0F, -1.5F, -1.5F, 17.0F, 3.0F, 3.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0.279253F));
        p_rib1_l.addChild("end1_l", ModelPartBuilder.create().uv(460, 18).cuboid(0F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F), ModelTransform.of(17F, 0F, 0F, 0F, 0F, 0.453786F));
        ModelPartData p_rib1_r = p_rib1.addChild("rib1_r", ModelPartBuilder.create().uv(302, 30).mirrored().cuboid(-17F, -1.5F, -1.5F, 17.0F, 3.0F, 3.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, -0.279253F));
        p_rib1_r.addChild("end1_r", ModelPartBuilder.create().uv(460, 18).mirrored().cuboid(-5F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F).mirrored(false), ModelTransform.of(-17F, 0F, 0F, 0F, 0F, -0.453786F));
        ModelPartData p_rib2 = p_spine.addChild("rib2", ModelPartBuilder.create().uv(484, 12).cuboid(-0.5F, -8F, -0.5F, 1.0F, 8.0F, 1.0F), ModelTransform.of(0F, -39F, 0F, 0F, 0.0872665F, 0.0349066F));
        ModelPartData p_rib2_l = p_rib2.addChild("rib2_l", ModelPartBuilder.create().uv(342, 30).cuboid(0F, -1.5F, -1.5F, 15.0F, 3.0F, 3.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0.279253F));
        p_rib2_l.addChild("end2_l", ModelPartBuilder.create().uv(460, 24).cuboid(0F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F), ModelTransform.of(15F, 0F, 0F, 0F, 0F, 0.453786F));
        ModelPartData p_rib2_r = p_rib2.addChild("rib2_r", ModelPartBuilder.create().uv(342, 30).mirrored().cuboid(-15F, -1.5F, -1.5F, 15.0F, 3.0F, 3.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, -0.279253F));
        p_rib2_r.addChild("end2_r", ModelPartBuilder.create().uv(460, 24).mirrored().cuboid(-5F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F).mirrored(false), ModelTransform.of(-15F, 0F, 0F, 0F, 0F, -0.453786F));
        ModelPartData p_rib3 = p_spine.addChild("rib3", ModelPartBuilder.create().uv(476, 21).cuboid(-0.5F, -8F, -0.5F, 1.0F, 8.0F, 1.0F), ModelTransform.of(0F, -27F, 0F, 0F, -0.0698132F, -0.0349066F));
        ModelPartData p_rib3_l = p_rib3.addChild("rib3_l", ModelPartBuilder.create().uv(378, 30).cuboid(0F, -1.5F, -1.5F, 13.0F, 3.0F, 3.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0.279253F));
        p_rib3_l.addChild("end3_l", ModelPartBuilder.create().uv(410, 30).cuboid(0F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F), ModelTransform.of(13F, 0F, 0F, 0F, 0F, 0.453786F));
        ModelPartData p_rib3_r = p_rib3.addChild("rib3_r", ModelPartBuilder.create().uv(378, 30).mirrored().cuboid(-13F, -1.5F, -1.5F, 13.0F, 3.0F, 3.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, -0.279253F));
        p_rib3_r.addChild("end3_r", ModelPartBuilder.create().uv(410, 30).mirrored().cuboid(-5F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F).mirrored(false), ModelTransform.of(-13F, 0F, 0F, 0F, 0F, -0.453786F));
        p_spine.addChild("hook", ModelPartBuilder.create().uv(480, 21).cuboid(-1F, -16F, -1F, 2.0F, 16.0F, 2.0F).uv(426, 30).cuboid(-1F, -26F, -8F, 2.0F, 2.0F, 9.0F).uv(448, 30).cuboid(-1F, -25F, -1F, 2.0F, 10.0F, 2.0F).uv(456, 30).cuboid(-1F, -25F, -9F, 2.0F, 8.0F, 2.0F).uv(464, 30).cuboid(-1F, -18F, -8F, 2.0F, 2.0F, 5.0F), ModelTransform.of(0F, -72F, 0F, -0.10472F, 0F, 0F));
        ModelPartData p_shirt = p_spine.addChild("shirt", ModelPartBuilder.create().uv(258, 36).cuboid(-17F, -70F, -11F, 34.0F, 72.0F, 20.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_shirt.addChild("tails", ModelPartBuilder.create().uv(0, 42).cuboid(-18F, 0F, -12F, 36.0F, 13.0F, 22.0F), ModelTransform.of(0F, 1F, 0F, 0F, 0F, 0F));
        p_shirt.addChild("collar_l", ModelPartBuilder.create().uv(366, 36).cuboid(0F, -3F, -2F, 13.0F, 11.0F, 2.0F), ModelTransform.of(3F, -71F, -10F, -0.279253F, -0.349066F, 0.418879F));
        p_shirt.addChild("collar_r", ModelPartBuilder.create().uv(366, 36).mirrored().cuboid(-13F, -3F, -2F, 13.0F, 11.0F, 2.0F).mirrored(false), ModelTransform.of(-3F, -71F, -10F, -0.279253F, 0.349066F, -0.418879F));
        p_spine.addChild("jumper", ModelPartBuilder.create().uv(366, 49).cuboid(-20F, -73F, -13F, 40.0F, 58.0F, 25.0F).uv(116, 70).cuboid(-19F, -17F, -12F, 38.0F, 7.0F, 23.0F).uv(0, 77).cuboid(6F, -76F, -11F, 16.0F, 5.0F, 21.0F).uv(0, 77).mirrored().cuboid(-22F, -76F, -11F, 16.0F, 5.0F, 21.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_arm_l = p_spine.addChild("arm_l", ModelPartBuilder.create().uv(74, 100).cuboid(-7F, -4F, -7F, 14.0F, 50.0F, 14.0F), ModelTransform.of(21F, -69F, 0F, 0F, 0F, -0.15708F));
        ModelPartData p_fore_l = p_arm_l.addChild("fore_l", ModelPartBuilder.create().uv(130, 100).cuboid(-6F, 0F, -6F, 12.0F, 46.0F, 12.0F).uv(178, 100).cuboid(-7F, 40F, -7F, 14.0F, 9.0F, 14.0F), ModelTransform.of(0F, 44F, 0F, -0.244346F, 0F, 0.0872665F));
        ModelPartData p_hand_l = p_fore_l.addChild("hand_l", ModelPartBuilder.create().uv(74, 77).cuboid(-5F, 0F, -5F, 10.0F, 4.0F, 10.0F), ModelTransform.of(0F, 46F, 0F, -0.139626F, 0F, 0F));
        ModelPartData p_claw0_l = p_hand_l.addChild("claw0_l", ModelPartBuilder.create().uv(238, 61).cuboid(-1F, 0F, -1F, 2.0F, 15.0F, 2.0F), ModelTransform.of(3.4F, 2F, -3F, -0.20944F, 0F, -0.244346F));
        p_claw0_l.addChild("nail0_l", ModelPartBuilder.create().uv(488, 35).cuboid(-1F, 0F, -1F, 2.0F, 11.0F, 2.0F), ModelTransform.of(0F, 14F, 0F, -0.802851F, 0F, 0F));
        ModelPartData p_claw1_l = p_hand_l.addChild("claw1_l", ModelPartBuilder.create().uv(246, 61).cuboid(-1F, 0F, -1F, 2.0F, 15.0F, 2.0F), ModelTransform.of(-0.4F, 2F, -4F, -0.279253F, 0F, 0F));
        p_claw1_l.addChild("nail1_l", ModelPartBuilder.create().uv(396, 36).cuboid(-1F, 0F, -1F, 2.0F, 11.0F, 2.0F), ModelTransform.of(0F, 14F, 0F, -0.802851F, 0F, 0F));
        ModelPartData p_claw2_l = p_hand_l.addChild("claw2_l", ModelPartBuilder.create().uv(238, 78).cuboid(-1F, 0F, -1F, 2.0F, 15.0F, 2.0F), ModelTransform.of(-4F, 2F, -3F, -0.20944F, 0F, 0.244346F));
        p_claw2_l.addChild("nail2_l", ModelPartBuilder.create().uv(404, 36).cuboid(-1F, 0F, -1F, 2.0F, 11.0F, 2.0F), ModelTransform.of(0F, 14F, 0F, -0.802851F, 0F, 0F));
        ModelPartData p_claw3_l = p_hand_l.addChild("claw3_l", ModelPartBuilder.create().uv(246, 78).cuboid(-1F, 0F, -1F, 2.0F, 15.0F, 2.0F), ModelTransform.of(0.4F, 2F, 3.6F, 0.453786F, 0F, 0F));
        p_claw3_l.addChild("nail3_l", ModelPartBuilder.create().uv(412, 36).cuboid(-1F, 0F, -1F, 2.0F, 11.0F, 2.0F), ModelTransform.of(0F, 14F, 0F, 0.802851F, 0F, 0F));
        ModelPartData p_arm_r = p_spine.addChild("arm_r", ModelPartBuilder.create().uv(74, 100).mirrored().cuboid(-7F, -4F, -7F, 14.0F, 50.0F, 14.0F).mirrored(false), ModelTransform.of(-21F, -69F, 0F, 0F, 0F, 0.15708F));
        ModelPartData p_fore_r = p_arm_r.addChild("fore_r", ModelPartBuilder.create().uv(130, 100).mirrored().cuboid(-6F, 0F, -6F, 12.0F, 46.0F, 12.0F).mirrored(false).uv(178, 100).mirrored().cuboid(-7F, 40F, -7F, 14.0F, 9.0F, 14.0F).mirrored(false), ModelTransform.of(0F, 44F, 0F, -0.244346F, 0F, -0.0872665F));
        ModelPartData p_hand_r = p_fore_r.addChild("hand_r", ModelPartBuilder.create().uv(74, 77).mirrored().cuboid(-5F, 0F, -5F, 10.0F, 4.0F, 10.0F).mirrored(false), ModelTransform.of(0F, 46F, 0F, -0.139626F, 0F, 0F));
        ModelPartData p_claw0_r = p_hand_r.addChild("claw0_r", ModelPartBuilder.create().uv(238, 61).mirrored().cuboid(-1F, 0F, -1F, 2.0F, 15.0F, 2.0F).mirrored(false), ModelTransform.of(-3.4F, 2F, -3F, -0.20944F, 0F, 0.244346F));
        p_claw0_r.addChild("nail0_r", ModelPartBuilder.create().uv(488, 35).mirrored().cuboid(-1F, 0F, -1F, 2.0F, 11.0F, 2.0F).mirrored(false), ModelTransform.of(0F, 14F, 0F, -0.802851F, 0F, 0F));
        ModelPartData p_claw1_r = p_hand_r.addChild("claw1_r", ModelPartBuilder.create().uv(246, 61).mirrored().cuboid(-1F, 0F, -1F, 2.0F, 15.0F, 2.0F).mirrored(false), ModelTransform.of(0.4F, 2F, -4F, -0.279253F, 0F, 0F));
        p_claw1_r.addChild("nail1_r", ModelPartBuilder.create().uv(396, 36).mirrored().cuboid(-1F, 0F, -1F, 2.0F, 11.0F, 2.0F).mirrored(false), ModelTransform.of(0F, 14F, 0F, -0.802851F, 0F, 0F));
        ModelPartData p_claw2_r = p_hand_r.addChild("claw2_r", ModelPartBuilder.create().uv(238, 78).mirrored().cuboid(-1F, 0F, -1F, 2.0F, 15.0F, 2.0F).mirrored(false), ModelTransform.of(4F, 2F, -3F, -0.20944F, 0F, -0.244346F));
        p_claw2_r.addChild("nail2_r", ModelPartBuilder.create().uv(404, 36).mirrored().cuboid(-1F, 0F, -1F, 2.0F, 11.0F, 2.0F).mirrored(false), ModelTransform.of(0F, 14F, 0F, -0.802851F, 0F, 0F));
        ModelPartData p_claw3_r = p_hand_r.addChild("claw3_r", ModelPartBuilder.create().uv(246, 78).mirrored().cuboid(-1F, 0F, -1F, 2.0F, 15.0F, 2.0F).mirrored(false), ModelTransform.of(-0.4F, 2F, 3.6F, 0.453786F, 0F, 0F));
        p_claw3_r.addChild("nail3_r", ModelPartBuilder.create().uv(412, 36).mirrored().cuboid(-1F, 0F, -1F, 2.0F, 11.0F, 2.0F).mirrored(false), ModelTransform.of(0F, 14F, 0F, 0.802851F, 0F, 0F));
        ModelPartData p_robe = p_spine.addChild("robe", ModelPartBuilder.create().uv(178, 128).cuboid(-26F, -76F, 8F, 52.0F, 70.0F, 7.0F).uv(0, 103).cuboid(19F, -76F, -15F, 10.0F, 70.0F, 25.0F).uv(70, 164).cuboid(9F, -81F, -16F, 22.0F, 9.0F, 31.0F).uv(0, 198).cuboid(13F, -78F, -18F, 9.0F, 72.0F, 4.0F).uv(0, 103).mirrored().cuboid(-29F, -76F, -15F, 10.0F, 70.0F, 25.0F).mirrored(false).uv(70, 164).mirrored().cuboid(-31F, -81F, -16F, 22.0F, 9.0F, 31.0F).mirrored(false).uv(0, 198).mirrored().cuboid(-22F, -78F, -18F, 9.0F, 72.0F, 4.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_robe.addChild("skirt", ModelPartBuilder.create().uv(296, 132).cuboid(-28F, 0F, -1F, 56.0F, 74.0F, 9.0F), ModelTransform.of(0F, -8F, 9F, 0.0523599F, 0F, 0F));
        p_robe.addChild("flap_l", ModelPartBuilder.create().uv(426, 132).cuboid(-5F, 0F, -14F, 11.0F, 72.0F, 27.0F), ModelTransform.of(24F, -8F, -2F, 0F, 0F, -0.0698132F));
        p_arm_l.addChild("cape_l", ModelPartBuilder.create().uv(26, 204).cuboid(-9F, -7F, -9F, 18.0F, 40.0F, 18.0F).uv(98, 204).cuboid(-10F, 27F, -10F, 20.0F, 9.0F, 20.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_robe.addChild("flap_r", ModelPartBuilder.create().uv(426, 132).mirrored().cuboid(-5F, 0F, -14F, 11.0F, 72.0F, 27.0F).mirrored(false), ModelTransform.of(-24F, -8F, -2F, 0F, 0F, 0.0698132F));
        p_arm_r.addChild("cape_r", ModelPartBuilder.create().uv(26, 204).mirrored().cuboid(-9F, -7F, -9F, 18.0F, 40.0F, 18.0F).mirrored(false).uv(98, 204).mirrored().cuboid(-10F, 27F, -10F, 20.0F, 9.0F, 20.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_scarf = p_spine.addChild("scarf", ModelPartBuilder.create().uv(178, 215).cuboid(-17F, -10F, -14F, 34.0F, 12.0F, 29.0F), ModelTransform.of(0F, -74F, -1F, 0.10472F, 0F, 0F));
        p_scarf.addChild("wrap2", ModelPartBuilder.create().uv(304, 215).cuboid(-14F, -8F, -12F, 28.0F, 9.0F, 25.0F), ModelTransform.of(0F, -10F, 0F, -0.10472F, 0.314159F, 0.0872665F));
        ModelPartData p_end0_ls = p_scarf.addChild("end0_ls", ModelPartBuilder.create().uv(410, 231).cuboid(-6F, 0F, -1.5F, 12.0F, 24.0F, 3.0F), ModelTransform.of(9F, -2F, -15F, -0.10472F, 0.10472F, -0.10472F));
        ModelPartData p_end1_ls = p_end0_ls.addChild("end1_ls", ModelPartBuilder.create().uv(440, 231).cuboid(-6F, 0F, -1.5F, 12.0F, 24.0F, 3.0F), ModelTransform.of(0F, 24F, 0F, 0.0698132F, 0F, 0.0698132F));
        p_end1_ls.addChild("end2_ls", ModelPartBuilder.create().uv(470, 231).cuboid(-6F, 0F, -1.5F, 12.0F, 16.0F, 3.0F).uv(464, 39).cuboid(-6F, 16F, 0F, 12.0F, 6.0F, 0.0F), ModelTransform.of(0F, 24F, 0F, 0.0698132F, 0F, 0.0523599F));
        ModelPartData p_end0_rs = p_scarf.addChild("end0_rs", ModelPartBuilder.create().uv(98, 233).cuboid(-6F, 0F, -1.5F, 12.0F, 20.0F, 3.0F), ModelTransform.of(-6F, -2F, -15F, -0.10472F, -0.10472F, 0.10472F));
        ModelPartData p_end1_rs = p_end0_rs.addChild("end1_rs", ModelPartBuilder.create().uv(128, 233).cuboid(-6F, 0F, -1.5F, 12.0F, 20.0F, 3.0F), ModelTransform.of(0F, 20F, 0F, 0.0698132F, 0F, -0.0698132F));
        p_end1_rs.addChild("end2_rs", ModelPartBuilder.create().uv(304, 249).cuboid(-6F, 0F, -1.5F, 12.0F, 16.0F, 3.0F).uv(420, 41).cuboid(-6F, 16F, 0F, 12.0F, 6.0F, 0.0F), ModelTransform.of(0F, 20F, 0F, 0.0698132F, 0F, -0.0523599F));
        ModelPartData p_head = p_spine.addChild("head", ModelPartBuilder.create().uv(98, 256).cuboid(-14F, -25F, -13F, 28.0F, 24.0F, 25.0F).uv(204, 256).cuboid(-12.4F, -3F, -12F, 25.0F, 10.0F, 21.0F).uv(178, 205).cuboid(-13F, -8F, -14F, 26.0F, 8.0F, 0.0F).uv(334, 249).cuboid(13.6F, -8F, -13.5F, 0.0F, 8.0F, 15.0F).uv(364, 249).cuboid(-13.6F, -8F, -13.5F, 0.0F, 8.0F, 15.0F), ModelTransform.of(0F, -89F, -4F, -0.0698132F, 0F, 0F));
        p_head.addChild("jaw", ModelPartBuilder.create().uv(394, 258).cuboid(-13F, 0F, -20F, 26.0F, 8.0F, 23.0F).uv(230, 205).cuboid(-12.6F, -7F, -20.4F, 25.0F, 8.0F, 0.0F).uv(26, 262).cuboid(12.8F, -7F, -20F, 0.0F, 8.0F, 15.0F).uv(56, 262).cuboid(-12.8F, -7F, -20F, 0.0F, 8.0F, 15.0F), ModelTransform.of(0F, -3F, 7F, 0.10472F, 0F, 0F));
        p_head.addChild("hat", ModelPartBuilder.create().uv(204, 289).cuboid(-27F, -2F, -27F, 54.0F, 1.0F, 52.0F).uv(0, 305).cuboid(-16F, -20F, -15F, 32.0F, 18.0F, 28.0F).uv(120, 342).cuboid(-16F, -8F, -15F, 32.0F, 5.0F, 28.0F, new Dilation(0.6F)).uv(416, 289).cuboid(-13F, -25F, -12F, 26.0F, 6.0F, 21.0F), ModelTransform.of(0F, -24F, 0F, -0.0872665F, 0F, 0.122173F));
        return TexturedModelData.of(data, 512, 384);
    }

    static TexturedModelData hand() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_palm = root.addChild("palm", ModelPartBuilder.create().uv(0, 0).cuboid(-15F, -7F, -32F, 30.0F, 11.0F, 32.0F).uv(124, 0).cuboid(-13F, 3F, -14F, 26.0F, 4.0F, 14.0F).uv(124, 18).cuboid(-14F, -9F, -31F, 28.0F, 4.0F, 8.0F), ModelTransform.of(0F, 18F, 0F, 0F, 0F, 0F));
        p_palm.addChild("cuff", ModelPartBuilder.create().uv(124, 30).cuboid(-14F, -8F, 0F, 28.0F, 14.0F, 12.0F, new Dilation(0.4F)).uv(0, 43).cuboid(-16F, -10F, 9F, 32.0F, 18.0F, 5.0F), ModelTransform.of(0F, -1F, 0F, 0F, 0F, 0F));
        ModelPartData p_finger0 = p_palm.addChild("finger0", ModelPartBuilder.create().uv(204, 0).cuboid(-3.5F, -4F, -19F, 7.0F, 8.0F, 19.0F), ModelTransform.of(-11.4F, -2F, -31F, 0.174533F, 0.15708F, 0F));
        ModelPartData p_mid0 = p_finger0.addChild("mid0", ModelPartBuilder.create().uv(204, 27).cuboid(-3F, -3.5F, -16F, 6.0F, 7.0F, 16.0F).uv(74, 43).cuboid(-3.3F, -3.8F, -17F, 6.0F, 7.0F, 7.0F, new Dilation(0.25F)), ModelTransform.of(0F, 0F, -18F, 0.453786F, 0F, 0F));
        p_mid0.addChild("claw0", ModelPartBuilder.create().uv(204, 50).cuboid(-1.5F, -1.5F, -9F, 3.0F, 3.0F, 10.0F), ModelTransform.of(0F, -1F, -16F, 0.418879F, 0F, 0F));
        ModelPartData p_finger1 = p_palm.addChild("finger1", ModelPartBuilder.create().uv(100, 56).cuboid(-4F, -4F, -23F, 8.0F, 8.0F, 23.0F), ModelTransform.of(-3.8F, -2F, -33F, 0.174533F, 0.0349066F, 0F));
        ModelPartData p_mid1 = p_finger1.addChild("mid1", ModelPartBuilder.create().uv(162, 63).cuboid(-3.5F, -3.5F, -19F, 7.0F, 7.0F, 19.0F).uv(214, 63).cuboid(-3.8F, -3.8F, -20F, 7.0F, 7.0F, 7.0F, new Dilation(0.25F)), ModelTransform.of(0F, 0F, -22F, 0.453786F, 0F, 0F));
        p_mid1.addChild("claw1", ModelPartBuilder.create().uv(230, 50).cuboid(-1.5F, -1.5F, -9F, 3.0F, 3.0F, 10.0F), ModelTransform.of(0F, -1F, -19F, 0.418879F, 0F, 0F));
        ModelPartData p_finger2 = p_palm.addChild("finger2", ModelPartBuilder.create().uv(0, 66).cuboid(-4F, -4F, -21F, 8.0F, 8.0F, 21.0F), ModelTransform.of(4.2F, -2F, -32F, 0.174533F, -0.0698132F, 0F));
        ModelPartData p_mid2 = p_finger2.addChild("mid2", ModelPartBuilder.create().uv(58, 87).cuboid(-3.5F, -3.5F, -18F, 7.0F, 7.0F, 18.0F).uv(58, 66).cuboid(-3.8F, -3.8F, -19F, 7.0F, 7.0F, 7.0F, new Dilation(0.25F)), ModelTransform.of(0F, 0F, -20F, 0.453786F, 0F, 0F));
        p_mid2.addChild("claw2", ModelPartBuilder.create().uv(214, 77).cuboid(-1.5F, -1.5F, -9F, 3.0F, 3.0F, 10.0F), ModelTransform.of(0F, -1F, -18F, 0.418879F, 0F, 0F));
        ModelPartData p_finger3 = p_palm.addChild("finger3", ModelPartBuilder.create().uv(108, 87).cuboid(-3.5F, -4F, -16F, 7.0F, 8.0F, 16.0F), ModelTransform.of(11.6F, -2F, -30F, 0.174533F, -0.191986F, 0F));
        ModelPartData p_mid3 = p_finger3.addChild("mid3", ModelPartBuilder.create().uv(154, 89).cuboid(-3F, -3.5F, -14F, 6.0F, 7.0F, 14.0F).uv(194, 90).cuboid(-3.3F, -3.8F, -15F, 6.0F, 7.0F, 7.0F, new Dilation(0.25F)), ModelTransform.of(0F, 0F, -15F, 0.453786F, 0F, 0F));
        p_mid3.addChild("claw3", ModelPartBuilder.create().uv(220, 90).cuboid(-1.5F, -1.5F, -9F, 3.0F, 3.0F, 10.0F), ModelTransform.of(0F, -1F, -14F, 0.418879F, 0F, 0F));
        ModelPartData p_thumb = p_palm.addChild("thumb", ModelPartBuilder.create().uv(0, 95).cuboid(-4F, -4F, -16F, 9.0F, 9.0F, 17.0F), ModelTransform.of(14F, 0F, -10F, 0.139626F, -0.907571F, 0F));
        ModelPartData p_thumb2 = p_thumb.addChild("thumb2", ModelPartBuilder.create().uv(194, 104).cuboid(-3.5F, -3.5F, -14F, 7.0F, 8.0F, 14.0F).uv(154, 110).cuboid(-3.8F, -3.8F, -15F, 7.0F, 8.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0.5F, 0F, -15F, 0.244346F, 0.418879F, 0F));
        p_thumb2.addChild("clawt", ModelPartBuilder.create().uv(100, 43).cuboid(-1.5F, -1.5F, -8F, 3.0F, 3.0F, 9.0F), ModelTransform.of(0F, 0F, -14F, 0.349066F, 0F, 0F));
        ModelPartData p_arm = root.addChild("arm", ModelPartBuilder.create().uv(52, 112).cuboid(-10F, -9F, 0F, 20.0F, 18.0F, 16.0F), ModelTransform.of(0F, 16F, 14F, 0F, 0F, 0F));
        p_arm.addChild("tuft0", ModelPartBuilder.create().uv(124, 126).cuboid(-11F, -6F, 0F, 22.0F, 6.0F, 18.0F), ModelTransform.of(0F, -9F, 0F, 0F, 0F, 0F));
        p_arm.addChild("tuft1", ModelPartBuilder.create().uv(124, 126).cuboid(-11F, -6F, 0F, 22.0F, 6.0F, 18.0F), ModelTransform.of(0F, 9F, 0F, 0F, 0F, 3.14159F));
        p_arm.addChild("tuft2", ModelPartBuilder.create().uv(124, 126).cuboid(-11F, -6F, 0F, 22.0F, 6.0F, 18.0F), ModelTransform.of(10F, 0F, 0F, 0F, 0F, 1.5708F));
        p_arm.addChild("tuft3", ModelPartBuilder.create().uv(124, 126).cuboid(-11F, -6F, 0F, 22.0F, 6.0F, 18.0F), ModelTransform.of(-10F, 0F, 0F, 0F, 0F, -1.5708F));
        return TexturedModelData.of(data, 256, 192);
    }

    static TexturedModelData bogey() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-46F, -58F, -40F, 92.0F, 58.0F, 80.0F).uv(344, 0).cuboid(-50F, -120F, -43F, 100.0F, 64.0F, 86.0F), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        ModelPartData p_upper = p_body.addChild("upper", ModelPartBuilder.create().uv(0, 138).cuboid(-42F, -60F, -36F, 84.0F, 62.0F, 72.0F).uv(716, 0).cuboid(-28F, -98F, -24F, 56.0F, 40.0F, 48.0F).uv(716, 88).cuboid(-14F, -118F, -13F, 28.0F, 22.0F, 26.0F), ModelTransform.of(0F, -116F, 0F, 0F, 0F, 0F));
        ModelPartData p_body_t0_0 = p_body.addChild("body_t0_0", ModelPartBuilder.create(), ModelTransform.of(0F, -60F, -50F, 0F, -0F, 0F));
        p_body_t0_0.addChild("body_t0_0t", ModelPartBuilder.create().uv(924, 0).cuboid(-22F, 0F, 0F, 44.0F, 58.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.10472F, 0F, 0F));
        ModelPartData p_body_t0_1 = p_body.addChild("body_t0_1", ModelPartBuilder.create(), ModelTransform.of(29F, -60F, -43.3F, 0F, -0.523599F, 0F));
        p_body_t0_1.addChild("body_t0_1t", ModelPartBuilder.create().uv(924, 58).cuboid(-22F, 0F, 0F, 44.0F, 58.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.10472F, 0F, 0F));
        ModelPartData p_body_t0_2 = p_body.addChild("body_t0_2", ModelPartBuilder.create(), ModelTransform.of(50.23F, -60F, -25F, 0F, -1.0472F, 0F));
        p_body_t0_2.addChild("body_t0_2t", ModelPartBuilder.create().uv(824, 88).cuboid(-22F, 0F, 0F, 44.0F, 58.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.10472F, 0F, 0F));
        ModelPartData p_body_t0_3 = p_body.addChild("body_t0_3", ModelPartBuilder.create(), ModelTransform.of(58F, -60F, -3.062e-15F, 0F, -1.5708F, 0F));
        p_body_t0_3.addChild("body_t0_3t", ModelPartBuilder.create().uv(924, 0).cuboid(-22F, 0F, 0F, 44.0F, 58.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.10472F, 0F, 0F));
        ModelPartData p_body_t0_4 = p_body.addChild("body_t0_4", ModelPartBuilder.create(), ModelTransform.of(50.23F, -60F, 25F, 0F, -2.0944F, 0F));
        p_body_t0_4.addChild("body_t0_4t", ModelPartBuilder.create().uv(924, 58).cuboid(-22F, 0F, 0F, 44.0F, 58.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.10472F, 0F, 0F));
        ModelPartData p_body_t0_5 = p_body.addChild("body_t0_5", ModelPartBuilder.create(), ModelTransform.of(29F, -60F, 43.3F, 0F, -2.61799F, 0F));
        p_body_t0_5.addChild("body_t0_5t", ModelPartBuilder.create().uv(824, 88).cuboid(-22F, 0F, 0F, 44.0F, 58.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.10472F, 0F, 0F));
        ModelPartData p_body_t0_6 = p_body.addChild("body_t0_6", ModelPartBuilder.create(), ModelTransform.of(7.103e-15F, -60F, 50F, 0F, -3.14159F, 0F));
        p_body_t0_6.addChild("body_t0_6t", ModelPartBuilder.create().uv(924, 0).cuboid(-22F, 0F, 0F, 44.0F, 58.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.10472F, 0F, 0F));
        ModelPartData p_body_t0_7 = p_body.addChild("body_t0_7", ModelPartBuilder.create(), ModelTransform.of(-29F, -60F, 43.3F, 0F, -3.66519F, 0F));
        p_body_t0_7.addChild("body_t0_7t", ModelPartBuilder.create().uv(924, 58).cuboid(-22F, 0F, 0F, 44.0F, 58.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.10472F, 0F, 0F));
        ModelPartData p_body_t0_8 = p_body.addChild("body_t0_8", ModelPartBuilder.create(), ModelTransform.of(-50.23F, -60F, 25F, 0F, -4.18879F, 0F));
        p_body_t0_8.addChild("body_t0_8t", ModelPartBuilder.create().uv(824, 88).cuboid(-22F, 0F, 0F, 44.0F, 58.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.10472F, 0F, 0F));
        ModelPartData p_body_t0_9 = p_body.addChild("body_t0_9", ModelPartBuilder.create(), ModelTransform.of(-58F, -60F, 9.185e-15F, 0F, -4.71239F, 0F));
        p_body_t0_9.addChild("body_t0_9t", ModelPartBuilder.create().uv(924, 0).cuboid(-22F, 0F, 0F, 44.0F, 58.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.10472F, 0F, 0F));
        ModelPartData p_body_t0_10 = p_body.addChild("body_t0_10", ModelPartBuilder.create(), ModelTransform.of(-50.23F, -60F, -25F, 0F, -5.23599F, 0F));
        p_body_t0_10.addChild("body_t0_10t", ModelPartBuilder.create().uv(924, 58).cuboid(-22F, 0F, 0F, 44.0F, 58.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.10472F, 0F, 0F));
        ModelPartData p_body_t0_11 = p_body.addChild("body_t0_11", ModelPartBuilder.create(), ModelTransform.of(-29F, -60F, -43.3F, 0F, -5.75959F, 0F));
        p_body_t0_11.addChild("body_t0_11t", ModelPartBuilder.create().uv(824, 88).cuboid(-22F, 0F, 0F, 44.0F, 58.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.10472F, 0F, 0F));
        ModelPartData p_body_t1_0 = p_body.addChild("body_t1_0", ModelPartBuilder.create(), ModelTransform.of(15.53F, -90F, -50.23F, 0F, -0.261799F, 0F));
        p_body_t1_0.addChild("body_t1_0t", ModelPartBuilder.create().uv(912, 116).cuboid(-22F, 0F, 0F, 44.0F, 56.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.20944F, 0F, 0F));
        ModelPartData p_body_t1_1 = p_body.addChild("body_t1_1", ModelPartBuilder.create(), ModelTransform.of(42.43F, -90F, -36.77F, 0F, -0.785398F, 0F));
        p_body_t1_1.addChild("body_t1_1t", ModelPartBuilder.create().uv(716, 136).cuboid(-22F, 0F, 0F, 44.0F, 56.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.20944F, 0F, 0F));
        ModelPartData p_body_t1_2 = p_body.addChild("body_t1_2", ModelPartBuilder.create(), ModelTransform.of(57.96F, -90F, -13.46F, 0F, -1.309F, 0F));
        p_body_t1_2.addChild("body_t1_2t", ModelPartBuilder.create().uv(804, 146).cuboid(-22F, 0F, 0F, 44.0F, 56.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.20944F, 0F, 0F));
        ModelPartData p_body_t1_3 = p_body.addChild("body_t1_3", ModelPartBuilder.create(), ModelTransform.of(57.96F, -90F, 13.46F, 0F, -1.8326F, 0F));
        p_body_t1_3.addChild("body_t1_3t", ModelPartBuilder.create().uv(912, 116).cuboid(-22F, 0F, 0F, 44.0F, 56.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.20944F, 0F, 0F));
        ModelPartData p_body_t1_4 = p_body.addChild("body_t1_4", ModelPartBuilder.create(), ModelTransform.of(42.43F, -90F, 36.77F, 0F, -2.35619F, 0F));
        p_body_t1_4.addChild("body_t1_4t", ModelPartBuilder.create().uv(716, 136).cuboid(-22F, 0F, 0F, 44.0F, 56.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.20944F, 0F, 0F));
        ModelPartData p_body_t1_5 = p_body.addChild("body_t1_5", ModelPartBuilder.create(), ModelTransform.of(15.53F, -90F, 50.23F, 0F, -2.87979F, 0F));
        p_body_t1_5.addChild("body_t1_5t", ModelPartBuilder.create().uv(804, 146).cuboid(-22F, 0F, 0F, 44.0F, 56.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.20944F, 0F, 0F));
        ModelPartData p_body_t1_6 = p_body.addChild("body_t1_6", ModelPartBuilder.create(), ModelTransform.of(-15.53F, -90F, 50.23F, 0F, -3.40339F, 0F));
        p_body_t1_6.addChild("body_t1_6t", ModelPartBuilder.create().uv(912, 116).cuboid(-22F, 0F, 0F, 44.0F, 56.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.20944F, 0F, 0F));
        ModelPartData p_body_t1_7 = p_body.addChild("body_t1_7", ModelPartBuilder.create(), ModelTransform.of(-42.43F, -90F, 36.77F, 0F, -3.92699F, 0F));
        p_body_t1_7.addChild("body_t1_7t", ModelPartBuilder.create().uv(716, 136).cuboid(-22F, 0F, 0F, 44.0F, 56.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.20944F, 0F, 0F));
        ModelPartData p_body_t1_8 = p_body.addChild("body_t1_8", ModelPartBuilder.create(), ModelTransform.of(-57.96F, -90F, 13.46F, 0F, -4.45059F, 0F));
        p_body_t1_8.addChild("body_t1_8t", ModelPartBuilder.create().uv(804, 146).cuboid(-22F, 0F, 0F, 44.0F, 56.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.20944F, 0F, 0F));
        ModelPartData p_body_t1_9 = p_body.addChild("body_t1_9", ModelPartBuilder.create(), ModelTransform.of(-57.96F, -90F, -13.46F, 0F, -4.97419F, 0F));
        p_body_t1_9.addChild("body_t1_9t", ModelPartBuilder.create().uv(912, 116).cuboid(-22F, 0F, 0F, 44.0F, 56.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.20944F, 0F, 0F));
        ModelPartData p_body_t1_10 = p_body.addChild("body_t1_10", ModelPartBuilder.create(), ModelTransform.of(-42.43F, -90F, -36.77F, 0F, -5.49779F, 0F));
        p_body_t1_10.addChild("body_t1_10t", ModelPartBuilder.create().uv(716, 136).cuboid(-22F, 0F, 0F, 44.0F, 56.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.20944F, 0F, 0F));
        ModelPartData p_body_t1_11 = p_body.addChild("body_t1_11", ModelPartBuilder.create(), ModelTransform.of(-15.53F, -90F, -50.23F, 0F, -6.02139F, 0F));
        p_body_t1_11.addChild("body_t1_11t", ModelPartBuilder.create().uv(804, 146).cuboid(-22F, 0F, 0F, 44.0F, 56.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.20944F, 0F, 0F));
        ModelPartData p_body_t2_0 = p_body.addChild("body_t2_0", ModelPartBuilder.create(), ModelTransform.of(0F, -120F, -47F, 0F, -0F, 0F));
        p_body_t2_0.addChild("body_t2_0t", ModelPartBuilder.create().uv(312, 150).cuboid(-21F, 0F, 0F, 42.0F, 54.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.296706F, 0F, 0F));
        ModelPartData p_body_t2_1 = p_body.addChild("body_t2_1", ModelPartBuilder.create(), ModelTransform.of(27F, -120F, -40.7F, 0F, -0.523599F, 0F));
        p_body_t2_1.addChild("body_t2_1t", ModelPartBuilder.create().uv(396, 150).cuboid(-21F, 0F, 0F, 42.0F, 54.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.296706F, 0F, 0F));
        ModelPartData p_body_t2_2 = p_body.addChild("body_t2_2", ModelPartBuilder.create(), ModelTransform.of(46.77F, -120F, -23.5F, 0F, -1.0472F, 0F));
        p_body_t2_2.addChild("body_t2_2t", ModelPartBuilder.create().uv(480, 150).cuboid(-21F, 0F, 0F, 42.0F, 54.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.296706F, 0F, 0F));
        ModelPartData p_body_t2_3 = p_body.addChild("body_t2_3", ModelPartBuilder.create(), ModelTransform.of(54F, -120F, -2.878e-15F, 0F, -1.5708F, 0F));
        p_body_t2_3.addChild("body_t2_3t", ModelPartBuilder.create().uv(312, 150).cuboid(-21F, 0F, 0F, 42.0F, 54.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.296706F, 0F, 0F));
        ModelPartData p_body_t2_4 = p_body.addChild("body_t2_4", ModelPartBuilder.create(), ModelTransform.of(46.77F, -120F, 23.5F, 0F, -2.0944F, 0F));
        p_body_t2_4.addChild("body_t2_4t", ModelPartBuilder.create().uv(396, 150).cuboid(-21F, 0F, 0F, 42.0F, 54.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.296706F, 0F, 0F));
        ModelPartData p_body_t2_5 = p_body.addChild("body_t2_5", ModelPartBuilder.create(), ModelTransform.of(27F, -120F, 40.7F, 0F, -2.61799F, 0F));
        p_body_t2_5.addChild("body_t2_5t", ModelPartBuilder.create().uv(480, 150).cuboid(-21F, 0F, 0F, 42.0F, 54.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.296706F, 0F, 0F));
        ModelPartData p_body_t2_6 = p_body.addChild("body_t2_6", ModelPartBuilder.create(), ModelTransform.of(6.613e-15F, -120F, 47F, 0F, -3.14159F, 0F));
        p_body_t2_6.addChild("body_t2_6t", ModelPartBuilder.create().uv(312, 150).cuboid(-21F, 0F, 0F, 42.0F, 54.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.296706F, 0F, 0F));
        ModelPartData p_body_t2_7 = p_body.addChild("body_t2_7", ModelPartBuilder.create(), ModelTransform.of(-27F, -120F, 40.7F, 0F, -3.66519F, 0F));
        p_body_t2_7.addChild("body_t2_7t", ModelPartBuilder.create().uv(396, 150).cuboid(-21F, 0F, 0F, 42.0F, 54.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.296706F, 0F, 0F));
        ModelPartData p_body_t2_8 = p_body.addChild("body_t2_8", ModelPartBuilder.create(), ModelTransform.of(-46.77F, -120F, 23.5F, 0F, -4.18879F, 0F));
        p_body_t2_8.addChild("body_t2_8t", ModelPartBuilder.create().uv(480, 150).cuboid(-21F, 0F, 0F, 42.0F, 54.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.296706F, 0F, 0F));
        ModelPartData p_body_t2_9 = p_body.addChild("body_t2_9", ModelPartBuilder.create(), ModelTransform.of(-54F, -120F, 8.634e-15F, 0F, -4.71239F, 0F));
        p_body_t2_9.addChild("body_t2_9t", ModelPartBuilder.create().uv(312, 150).cuboid(-21F, 0F, 0F, 42.0F, 54.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.296706F, 0F, 0F));
        ModelPartData p_body_t2_10 = p_body.addChild("body_t2_10", ModelPartBuilder.create(), ModelTransform.of(-46.77F, -120F, -23.5F, 0F, -5.23599F, 0F));
        p_body_t2_10.addChild("body_t2_10t", ModelPartBuilder.create().uv(396, 150).cuboid(-21F, 0F, 0F, 42.0F, 54.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.296706F, 0F, 0F));
        ModelPartData p_body_t2_11 = p_body.addChild("body_t2_11", ModelPartBuilder.create(), ModelTransform.of(-27F, -120F, -40.7F, 0F, -5.75959F, 0F));
        p_body_t2_11.addChild("body_t2_11t", ModelPartBuilder.create().uv(480, 150).cuboid(-21F, 0F, 0F, 42.0F, 54.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.296706F, 0F, 0F));
        ModelPartData p_upper_t0_0 = p_upper.addChild("upper_t0_0", ModelPartBuilder.create(), ModelTransform.of(0F, -34F, -43F, 0F, -0F, 0F));
        p_upper_t0_0.addChild("upper_t0_0t", ModelPartBuilder.create().uv(564, 150).cuboid(-19F, 0F, 0F, 38.0F, 48.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.279253F, 0F, 0F));
        ModelPartData p_upper_t0_1 = p_upper.addChild("upper_t0_1", ModelPartBuilder.create(), ModelTransform.of(25F, -34F, -37.24F, 0F, -0.523599F, 0F));
        p_upper_t0_1.addChild("upper_t0_1t", ModelPartBuilder.create().uv(640, 150).cuboid(-19F, 0F, 0F, 38.0F, 48.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.279253F, 0F, 0F));
        ModelPartData p_upper_t0_2 = p_upper.addChild("upper_t0_2", ModelPartBuilder.create(), ModelTransform.of(43.3F, -34F, -21.5F, 0F, -1.0472F, 0F));
        p_upper_t0_2.addChild("upper_t0_2t", ModelPartBuilder.create().uv(892, 172).cuboid(-19F, 0F, 0F, 38.0F, 48.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.279253F, 0F, 0F));
        ModelPartData p_upper_t0_3 = p_upper.addChild("upper_t0_3", ModelPartBuilder.create(), ModelTransform.of(50F, -34F, -2.633e-15F, 0F, -1.5708F, 0F));
        p_upper_t0_3.addChild("upper_t0_3t", ModelPartBuilder.create().uv(564, 150).cuboid(-19F, 0F, 0F, 38.0F, 48.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.279253F, 0F, 0F));
        ModelPartData p_upper_t0_4 = p_upper.addChild("upper_t0_4", ModelPartBuilder.create(), ModelTransform.of(43.3F, -34F, 21.5F, 0F, -2.0944F, 0F));
        p_upper_t0_4.addChild("upper_t0_4t", ModelPartBuilder.create().uv(640, 150).cuboid(-19F, 0F, 0F, 38.0F, 48.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.279253F, 0F, 0F));
        ModelPartData p_upper_t0_5 = p_upper.addChild("upper_t0_5", ModelPartBuilder.create(), ModelTransform.of(25F, -34F, 37.24F, 0F, -2.61799F, 0F));
        p_upper_t0_5.addChild("upper_t0_5t", ModelPartBuilder.create().uv(892, 172).cuboid(-19F, 0F, 0F, 38.0F, 48.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.279253F, 0F, 0F));
        ModelPartData p_upper_t0_6 = p_upper.addChild("upper_t0_6", ModelPartBuilder.create(), ModelTransform.of(6.123e-15F, -34F, 43F, 0F, -3.14159F, 0F));
        p_upper_t0_6.addChild("upper_t0_6t", ModelPartBuilder.create().uv(564, 150).cuboid(-19F, 0F, 0F, 38.0F, 48.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.279253F, 0F, 0F));
        ModelPartData p_upper_t0_7 = p_upper.addChild("upper_t0_7", ModelPartBuilder.create(), ModelTransform.of(-25F, -34F, 37.24F, 0F, -3.66519F, 0F));
        p_upper_t0_7.addChild("upper_t0_7t", ModelPartBuilder.create().uv(640, 150).cuboid(-19F, 0F, 0F, 38.0F, 48.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.279253F, 0F, 0F));
        ModelPartData p_upper_t0_8 = p_upper.addChild("upper_t0_8", ModelPartBuilder.create(), ModelTransform.of(-43.3F, -34F, 21.5F, 0F, -4.18879F, 0F));
        p_upper_t0_8.addChild("upper_t0_8t", ModelPartBuilder.create().uv(892, 172).cuboid(-19F, 0F, 0F, 38.0F, 48.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.279253F, 0F, 0F));
        ModelPartData p_upper_t0_9 = p_upper.addChild("upper_t0_9", ModelPartBuilder.create(), ModelTransform.of(-50F, -34F, 7.899e-15F, 0F, -4.71239F, 0F));
        p_upper_t0_9.addChild("upper_t0_9t", ModelPartBuilder.create().uv(564, 150).cuboid(-19F, 0F, 0F, 38.0F, 48.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.279253F, 0F, 0F));
        ModelPartData p_upper_t0_10 = p_upper.addChild("upper_t0_10", ModelPartBuilder.create(), ModelTransform.of(-43.3F, -34F, -21.5F, 0F, -5.23599F, 0F));
        p_upper_t0_10.addChild("upper_t0_10t", ModelPartBuilder.create().uv(640, 150).cuboid(-19F, 0F, 0F, 38.0F, 48.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.279253F, 0F, 0F));
        ModelPartData p_upper_t0_11 = p_upper.addChild("upper_t0_11", ModelPartBuilder.create(), ModelTransform.of(-25F, -34F, -37.24F, 0F, -5.75959F, 0F));
        p_upper_t0_11.addChild("upper_t0_11t", ModelPartBuilder.create().uv(892, 172).cuboid(-19F, 0F, 0F, 38.0F, 48.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.279253F, 0F, 0F));
        ModelPartData p_upper_t1_0 = p_upper.addChild("upper_t1_0", ModelPartBuilder.create(), ModelTransform.of(12.11F, -62F, -35.5F, 0F, -0.285599F, 0F));
        p_upper_t1_0.addChild("upper_t1_0t", ModelPartBuilder.create().uv(716, 192).cuboid(-18F, 0F, 0F, 36.0F, 48.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.314159F, 0F, 0F));
        ModelPartData p_upper_t1_1 = p_upper.addChild("upper_t1_1", ModelPartBuilder.create(), ModelTransform.of(32.5F, -62F, -24.23F, 0F, -0.856798F, 0F));
        p_upper_t1_1.addChild("upper_t1_1t", ModelPartBuilder.create().uv(564, 198).cuboid(-18F, 0F, 0F, 36.0F, 48.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.314159F, 0F, 0F));
        ModelPartData p_upper_t1_2 = p_upper.addChild("upper_t1_2", ModelPartBuilder.create(), ModelTransform.of(42.56F, -62F, -5.266F, 0F, -1.428F, 0F));
        p_upper_t1_2.addChild("upper_t1_2t", ModelPartBuilder.create().uv(636, 198).cuboid(-18F, 0F, 0F, 36.0F, 48.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.314159F, 0F, 0F));
        ModelPartData p_upper_t1_3 = p_upper.addChild("upper_t1_3", ModelPartBuilder.create(), ModelTransform.of(39.11F, -62F, 15.37F, 0F, -1.9992F, 0F));
        p_upper_t1_3.addChild("upper_t1_3t", ModelPartBuilder.create().uv(716, 192).cuboid(-18F, 0F, 0F, 36.0F, 48.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.314159F, 0F, 0F));
        ModelPartData p_upper_t1_4 = p_upper.addChild("upper_t1_4", ModelPartBuilder.create(), ModelTransform.of(23.25F, -62F, 31.13F, 0F, -2.57039F, 0F));
        p_upper_t1_4.addChild("upper_t1_4t", ModelPartBuilder.create().uv(564, 198).cuboid(-18F, 0F, 0F, 36.0F, 48.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.314159F, 0F, 0F));
        ModelPartData p_upper_t1_5 = p_upper.addChild("upper_t1_5", ModelPartBuilder.create(), ModelTransform.of(2.436e-14F, -62F, 37F, 0F, -3.14159F, 0F));
        p_upper_t1_5.addChild("upper_t1_5t", ModelPartBuilder.create().uv(636, 198).cuboid(-18F, 0F, 0F, 36.0F, 48.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.314159F, 0F, 0F));
        ModelPartData p_upper_t1_6 = p_upper.addChild("upper_t1_6", ModelPartBuilder.create(), ModelTransform.of(-23.25F, -62F, 31.13F, 0F, -3.71279F, 0F));
        p_upper_t1_6.addChild("upper_t1_6t", ModelPartBuilder.create().uv(716, 192).cuboid(-18F, 0F, 0F, 36.0F, 48.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.314159F, 0F, 0F));
        ModelPartData p_upper_t1_7 = p_upper.addChild("upper_t1_7", ModelPartBuilder.create(), ModelTransform.of(-39.11F, -62F, 15.37F, 0F, -4.28399F, 0F));
        p_upper_t1_7.addChild("upper_t1_7t", ModelPartBuilder.create().uv(564, 198).cuboid(-18F, 0F, 0F, 36.0F, 48.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.314159F, 0F, 0F));
        ModelPartData p_upper_t1_8 = p_upper.addChild("upper_t1_8", ModelPartBuilder.create(), ModelTransform.of(-42.56F, -62F, -5.266F, 0F, -4.85519F, 0F));
        p_upper_t1_8.addChild("upper_t1_8t", ModelPartBuilder.create().uv(636, 198).cuboid(-18F, 0F, 0F, 36.0F, 48.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.314159F, 0F, 0F));
        ModelPartData p_upper_t1_9 = p_upper.addChild("upper_t1_9", ModelPartBuilder.create(), ModelTransform.of(-32.5F, -62F, -24.23F, 0F, -5.42639F, 0F));
        p_upper_t1_9.addChild("upper_t1_9t", ModelPartBuilder.create().uv(716, 192).cuboid(-18F, 0F, 0F, 36.0F, 48.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.314159F, 0F, 0F));
        ModelPartData p_upper_t1_10 = p_upper.addChild("upper_t1_10", ModelPartBuilder.create(), ModelTransform.of(-12.11F, -62F, -35.5F, 0F, -5.99759F, 0F));
        p_upper_t1_10.addChild("upper_t1_10t", ModelPartBuilder.create().uv(564, 198).cuboid(-18F, 0F, 0F, 36.0F, 48.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.314159F, 0F, 0F));
        ModelPartData p_upper_t2_0 = p_upper.addChild("upper_t2_0", ModelPartBuilder.create(), ModelTransform.of(0F, -88F, -26F, 0F, -0F, 0F));
        p_upper_t2_0.addChild("upper_t2_0t", ModelPartBuilder.create().uv(788, 202).cuboid(-15F, 0F, 0F, 30.0F, 46.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.418879F, 0F, 0F));
        ModelPartData p_upper_t2_1 = p_upper.addChild("upper_t2_1", ModelPartBuilder.create(), ModelTransform.of(17.63F, -88F, -21.03F, 0F, -0.628319F, 0F));
        p_upper_t2_1.addChild("upper_t2_1t", ModelPartBuilder.create().uv(312, 204).cuboid(-15F, 0F, 0F, 30.0F, 46.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.418879F, 0F, 0F));
        ModelPartData p_upper_t2_2 = p_upper.addChild("upper_t2_2", ModelPartBuilder.create(), ModelTransform.of(28.53F, -88F, -8.034F, 0F, -1.25664F, 0F));
        p_upper_t2_2.addChild("upper_t2_2t", ModelPartBuilder.create().uv(372, 204).cuboid(-15F, 0F, 0F, 30.0F, 46.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.418879F, 0F, 0F));
        ModelPartData p_upper_t2_3 = p_upper.addChild("upper_t2_3", ModelPartBuilder.create(), ModelTransform.of(28.53F, -88F, 8.034F, 0F, -1.88496F, 0F));
        p_upper_t2_3.addChild("upper_t2_3t", ModelPartBuilder.create().uv(788, 202).cuboid(-15F, 0F, 0F, 30.0F, 46.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.418879F, 0F, 0F));
        ModelPartData p_upper_t2_4 = p_upper.addChild("upper_t2_4", ModelPartBuilder.create(), ModelTransform.of(17.63F, -88F, 21.03F, 0F, -2.51327F, 0F));
        p_upper_t2_4.addChild("upper_t2_4t", ModelPartBuilder.create().uv(312, 204).cuboid(-15F, 0F, 0F, 30.0F, 46.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.418879F, 0F, 0F));
        ModelPartData p_upper_t2_5 = p_upper.addChild("upper_t2_5", ModelPartBuilder.create(), ModelTransform.of(3.674e-15F, -88F, 26F, 0F, -3.14159F, 0F));
        p_upper_t2_5.addChild("upper_t2_5t", ModelPartBuilder.create().uv(372, 204).cuboid(-15F, 0F, 0F, 30.0F, 46.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.418879F, 0F, 0F));
        ModelPartData p_upper_t2_6 = p_upper.addChild("upper_t2_6", ModelPartBuilder.create(), ModelTransform.of(-17.63F, -88F, 21.03F, 0F, -3.76991F, 0F));
        p_upper_t2_6.addChild("upper_t2_6t", ModelPartBuilder.create().uv(788, 202).cuboid(-15F, 0F, 0F, 30.0F, 46.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.418879F, 0F, 0F));
        ModelPartData p_upper_t2_7 = p_upper.addChild("upper_t2_7", ModelPartBuilder.create(), ModelTransform.of(-28.53F, -88F, 8.034F, 0F, -4.39823F, 0F));
        p_upper_t2_7.addChild("upper_t2_7t", ModelPartBuilder.create().uv(312, 204).cuboid(-15F, 0F, 0F, 30.0F, 46.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.418879F, 0F, 0F));
        ModelPartData p_upper_t2_8 = p_upper.addChild("upper_t2_8", ModelPartBuilder.create(), ModelTransform.of(-28.53F, -88F, -8.034F, 0F, -5.02655F, 0F));
        p_upper_t2_8.addChild("upper_t2_8t", ModelPartBuilder.create().uv(372, 204).cuboid(-15F, 0F, 0F, 30.0F, 46.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.418879F, 0F, 0F));
        ModelPartData p_upper_t2_9 = p_upper.addChild("upper_t2_9", ModelPartBuilder.create(), ModelTransform.of(-17.63F, -88F, -21.03F, 0F, -5.65487F, 0F));
        p_upper_t2_9.addChild("upper_t2_9t", ModelPartBuilder.create().uv(788, 202).cuboid(-15F, 0F, 0F, 30.0F, 46.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.418879F, 0F, 0F));
        ModelPartData p_upper_t3_0 = p_upper.addChild("upper_t3_0", ModelPartBuilder.create(), ModelTransform.of(6.506F, -108F, -14.78F, 0F, -0.392699F, 0F));
        p_upper_t3_0.addChild("upper_t3_0t", ModelPartBuilder.create().uv(968, 172).cuboid(-12F, 0F, 0F, 24.0F, 42.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.558505F, 0F, 0F));
        ModelPartData p_upper_t3_1 = p_upper.addChild("upper_t3_1", ModelPartBuilder.create(), ModelTransform.of(15.71F, -108F, -6.123F, 0F, -1.1781F, 0F));
        p_upper_t3_1.addChild("upper_t3_1t", ModelPartBuilder.create().uv(432, 204).cuboid(-12F, 0F, 0F, 24.0F, 42.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.558505F, 0F, 0F));
        ModelPartData p_upper_t3_2 = p_upper.addChild("upper_t3_2", ModelPartBuilder.create(), ModelTransform.of(15.71F, -108F, 6.123F, 0F, -1.9635F, 0F));
        p_upper_t3_2.addChild("upper_t3_2t", ModelPartBuilder.create().uv(480, 204).cuboid(-12F, 0F, 0F, 24.0F, 42.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.558505F, 0F, 0F));
        ModelPartData p_upper_t3_3 = p_upper.addChild("upper_t3_3", ModelPartBuilder.create(), ModelTransform.of(6.506F, -108F, 14.78F, 0F, -2.74889F, 0F));
        p_upper_t3_3.addChild("upper_t3_3t", ModelPartBuilder.create().uv(968, 172).cuboid(-12F, 0F, 0F, 24.0F, 42.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.558505F, 0F, 0F));
        ModelPartData p_upper_t3_4 = p_upper.addChild("upper_t3_4", ModelPartBuilder.create(), ModelTransform.of(-6.506F, -108F, 14.78F, 0F, -3.53429F, 0F));
        p_upper_t3_4.addChild("upper_t3_4t", ModelPartBuilder.create().uv(432, 204).cuboid(-12F, 0F, 0F, 24.0F, 42.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.558505F, 0F, 0F));
        ModelPartData p_upper_t3_5 = p_upper.addChild("upper_t3_5", ModelPartBuilder.create(), ModelTransform.of(-15.71F, -108F, 6.123F, 0F, -4.31969F, 0F));
        p_upper_t3_5.addChild("upper_t3_5t", ModelPartBuilder.create().uv(480, 204).cuboid(-12F, 0F, 0F, 24.0F, 42.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.558505F, 0F, 0F));
        ModelPartData p_upper_t3_6 = p_upper.addChild("upper_t3_6", ModelPartBuilder.create(), ModelTransform.of(-15.71F, -108F, -6.123F, 0F, -5.10509F, 0F));
        p_upper_t3_6.addChild("upper_t3_6t", ModelPartBuilder.create().uv(968, 172).cuboid(-12F, 0F, 0F, 24.0F, 42.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.558505F, 0F, 0F));
        ModelPartData p_upper_t3_7 = p_upper.addChild("upper_t3_7", ModelPartBuilder.create(), ModelTransform.of(-6.506F, -108F, -14.78F, 0F, -5.89049F, 0F));
        p_upper_t3_7.addChild("upper_t3_7t", ModelPartBuilder.create().uv(432, 204).cuboid(-12F, 0F, 0F, 24.0F, 42.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.558505F, 0F, 0F));
        ModelPartData p_upper_t4_0 = p_upper.addChild("upper_t4_0", ModelPartBuilder.create(), ModelTransform.of(0F, -121F, -4F, 0F, -0F, 0F));
        p_upper_t4_0.addChild("upper_t4_0t", ModelPartBuilder.create().uv(848, 202).cuboid(-9F, 0F, 0F, 18.0F, 36.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.907571F, 0F, 0F));
        ModelPartData p_upper_t4_1 = p_upper.addChild("upper_t4_1", ModelPartBuilder.create(), ModelTransform.of(3.464F, -121F, -2F, 0F, -1.0472F, 0F));
        p_upper_t4_1.addChild("upper_t4_1t", ModelPartBuilder.create().uv(528, 204).cuboid(-9F, 0F, 0F, 18.0F, 36.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.907571F, 0F, 0F));
        ModelPartData p_upper_t4_2 = p_upper.addChild("upper_t4_2", ModelPartBuilder.create(), ModelTransform.of(3.464F, -121F, 2F, 0F, -2.0944F, 0F));
        p_upper_t4_2.addChild("upper_t4_2t", ModelPartBuilder.create().uv(968, 214).cuboid(-9F, 0F, 0F, 18.0F, 36.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.907571F, 0F, 0F));
        ModelPartData p_upper_t4_3 = p_upper.addChild("upper_t4_3", ModelPartBuilder.create(), ModelTransform.of(4.899e-16F, -121F, 4F, 0F, -3.14159F, 0F));
        p_upper_t4_3.addChild("upper_t4_3t", ModelPartBuilder.create().uv(848, 202).cuboid(-9F, 0F, 0F, 18.0F, 36.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.907571F, 0F, 0F));
        ModelPartData p_upper_t4_4 = p_upper.addChild("upper_t4_4", ModelPartBuilder.create(), ModelTransform.of(-3.464F, -121F, 2F, 0F, -4.18879F, 0F));
        p_upper_t4_4.addChild("upper_t4_4t", ModelPartBuilder.create().uv(528, 204).cuboid(-9F, 0F, 0F, 18.0F, 36.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.907571F, 0F, 0F));
        ModelPartData p_upper_t4_5 = p_upper.addChild("upper_t4_5", ModelPartBuilder.create(), ModelTransform.of(-3.464F, -121F, -2F, 0F, -5.23599F, 0F));
        p_upper_t4_5.addChild("upper_t4_5t", ModelPartBuilder.create().uv(968, 214).cuboid(-9F, 0F, 0F, 18.0F, 36.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.907571F, 0F, 0F));
        ModelPartData p_foot_l = p_body.addChild("foot_l", ModelPartBuilder.create().uv(432, 246).cuboid(-22F, -13F, -30F, 44.0F, 13.0F, 46.0F), ModelTransform.of(34F, 0F, -44F, 0F, 0F, 0F));
        p_foot_l.addChild("toe0_l", ModelPartBuilder.create().uv(884, 220).cuboid(-3F, -3F, -13F, 6.0F, 6.0F, 14.0F), ModelTransform.of(-15F, -4F, -29F, 0.279253F, 0.10472F, 0F));
        p_foot_l.addChild("toe1_l", ModelPartBuilder.create().uv(924, 220).cuboid(-3F, -3F, -13F, 6.0F, 6.0F, 14.0F), ModelTransform.of(-5F, -4F, -29F, 0.279253F, 0.0349066F, 0F));
        p_foot_l.addChild("toe2_l", ModelPartBuilder.create().uv(708, 240).cuboid(-3F, -3F, -13F, 6.0F, 6.0F, 14.0F), ModelTransform.of(5F, -4F, -29F, 0.279253F, -0.0349066F, 0F));
        p_foot_l.addChild("toe3_l", ModelPartBuilder.create().uv(748, 240).cuboid(-3F, -3F, -13F, 6.0F, 6.0F, 14.0F), ModelTransform.of(15F, -4F, -29F, 0.279253F, -0.10472F, 0F));
        ModelPartData p_foot_r = p_body.addChild("foot_r", ModelPartBuilder.create().uv(432, 246).mirrored().cuboid(-22F, -13F, -30F, 44.0F, 13.0F, 46.0F).mirrored(false), ModelTransform.of(-34F, 0F, -44F, 0F, 0F, 0F));
        p_foot_r.addChild("toe0_r", ModelPartBuilder.create().uv(884, 220).mirrored().cuboid(-3F, -3F, -13F, 6.0F, 6.0F, 14.0F).mirrored(false), ModelTransform.of(15F, -4F, -29F, 0.279253F, -0.10472F, 0F));
        p_foot_r.addChild("toe1_r", ModelPartBuilder.create().uv(924, 220).mirrored().cuboid(-3F, -3F, -13F, 6.0F, 6.0F, 14.0F).mirrored(false), ModelTransform.of(5F, -4F, -29F, 0.279253F, -0.0349066F, 0F));
        p_foot_r.addChild("toe2_r", ModelPartBuilder.create().uv(708, 240).mirrored().cuboid(-3F, -3F, -13F, 6.0F, 6.0F, 14.0F).mirrored(false), ModelTransform.of(-5F, -4F, -29F, 0.279253F, 0.0349066F, 0F));
        p_foot_r.addChild("toe3_r", ModelPartBuilder.create().uv(748, 240).mirrored().cuboid(-3F, -3F, -13F, 6.0F, 6.0F, 14.0F).mirrored(false), ModelTransform.of(-15F, -4F, -29F, 0.279253F, 0.10472F, 0F));
        ModelPartData p_face = p_upper.addChild("face", ModelPartBuilder.create().uv(788, 250).cuboid(-48F, -34F, -12F, 96.0F, 66.0F, 18.0F).uv(98, 287).cuboid(-42F, 6F, -13F, 84.0F, 30.0F, 10.0F).uv(612, 286).cuboid(-43F, 3F, -15F, 86.0F, 24.0F, 0.0F).uv(394, 250).cuboid(43.4F, 3F, -15F, 0.0F, 24.0F, 16.0F).uv(394, 290).cuboid(-43.4F, 3F, -15F, 0.0F, 24.0F, 16.0F), ModelTransform.of(0F, -26F, -43F, 0F, 0F, 0F));
        ModelPartData p_eye_l = p_face.addChild("eye_l", ModelPartBuilder.create().uv(612, 246).cuboid(-16F, -16F, -6F, 32.0F, 32.0F, 8.0F).uv(312, 250).cuboid(-18F, -18F, -3F, 36.0F, 36.0F, 5.0F), ModelTransform.of(25F, -17F, -12F, 0F, 0F, 0F));
        ModelPartData p_lid_l = p_eye_l.addChild("lid_l", ModelPartBuilder.create().uv(0, 272).cuboid(-19F, -8F, -7F, 38.0F, 14.0F, 11.0F), ModelTransform.of(0F, -17F, -3F, 0F, 0F, 0F));
        p_lid_l.addChild("lash_l", ModelPartBuilder.create().uv(692, 260).cuboid(-19F, 6F, -7.2F, 38.0F, 12.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_eye_l.addChild("shut_l_a", ModelPartBuilder.create().uv(98, 272).cuboid(-18F, -17F, -8.6F, 36.0F, 13.0F, 2.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_eye_l.addChild("shut_l_b", ModelPartBuilder.create().uv(174, 272).cuboid(-18F, -4F, -8.6F, 36.0F, 12.0F, 2.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_eye_l.addChild("shut_l_c", ModelPartBuilder.create().uv(692, 272).cuboid(-18F, 8F, -8.6F, 36.0F, 9.0F, 2.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_eye_r = p_face.addChild("eye_r", ModelPartBuilder.create().uv(612, 246).mirrored().cuboid(-16F, -16F, -6F, 32.0F, 32.0F, 8.0F).mirrored(false).uv(312, 250).mirrored().cuboid(-18F, -18F, -3F, 36.0F, 36.0F, 5.0F).mirrored(false), ModelTransform.of(-25F, -17F, -12F, 0F, 0F, 0F));
        ModelPartData p_lid_r = p_eye_r.addChild("lid_r", ModelPartBuilder.create().uv(0, 272).mirrored().cuboid(-19F, -8F, -7F, 38.0F, 14.0F, 11.0F).mirrored(false), ModelTransform.of(0F, -17F, -3F, 0F, 0F, 0F));
        p_lid_r.addChild("lash_r", ModelPartBuilder.create().uv(692, 260).mirrored().cuboid(-19F, 6F, -7.2F, 38.0F, 12.0F, 0.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_eye_r.addChild("shut_r_a", ModelPartBuilder.create().uv(98, 272).mirrored().cuboid(-18F, -17F, -8.6F, 36.0F, 13.0F, 2.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_eye_r.addChild("shut_r_b", ModelPartBuilder.create().uv(174, 272).mirrored().cuboid(-18F, -4F, -8.6F, 36.0F, 12.0F, 2.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_eye_r.addChild("shut_r_c", ModelPartBuilder.create().uv(692, 272).mirrored().cuboid(-18F, 8F, -8.6F, 36.0F, 9.0F, 2.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_jaw = p_face.addChild("jaw", ModelPartBuilder.create().uv(426, 310).cuboid(-41F, 4F, -19F, 82.0F, 16.0F, 24.0F).uv(0, 327).cuboid(-40F, -15F, -18.4F, 80.0F, 21.0F, 0.0F).uv(286, 291).cuboid(40.4F, -15F, -18F, 0.0F, 21.0F, 16.0F).uv(318, 291).cuboid(-40.4F, -15F, -18F, 0.0F, 21.0F, 16.0F), ModelTransform.of(0F, 26F, 2F, 0F, 0F, 0F));
        p_jaw.addChild("beard0", ModelPartBuilder.create().uv(350, 291).cuboid(-11F, 0F, 0F, 22.0F, 36.0F, 0.0F), ModelTransform.of(-32F, 18F, -15F, -0.10472F, 0F, 0.10472F));
        p_jaw.addChild("beard1", ModelPartBuilder.create().uv(638, 310).cuboid(-11F, 0F, 0F, 22.0F, 36.0F, 0.0F), ModelTransform.of(-16F, 18F, -17F, -0.0174533F, 0F, 0.0523599F));
        p_jaw.addChild("beard2", ModelPartBuilder.create().uv(350, 291).cuboid(-11F, 0F, 0F, 22.0F, 36.0F, 0.0F), ModelTransform.of(0F, 18F, -19F, -0.10472F, 0F, 0F));
        p_jaw.addChild("beard3", ModelPartBuilder.create().uv(638, 310).cuboid(-11F, 0F, 0F, 22.0F, 36.0F, 0.0F), ModelTransform.of(16F, 18F, -17F, -0.0174533F, 0F, -0.0523599F));
        p_jaw.addChild("beard4", ModelPartBuilder.create().uv(350, 291).cuboid(-11F, 0F, 0F, 22.0F, 36.0F, 0.0F), ModelTransform.of(32F, 18F, -15F, -0.10472F, 0F, -0.10472F));
        ModelPartData p_arm_l = p_upper.addChild("arm_l", ModelPartBuilder.create().uv(682, 310).cuboid(-13F, -6F, -13F, 26.0F, 84.0F, 26.0F), ModelTransform.of(56F, -44F, -8F, -0.139626F, 0F, -0.244346F));
        ModelPartData p_arm_l_h0 = p_arm_l.addChild("arm_l_h0", ModelPartBuilder.create(), ModelTransform.of(0F, -8F, -13F, 0F, -0F, 0F));
        p_arm_l_h0.addChild("arm_l_f0", ModelPartBuilder.create().uv(160, 327).cuboid(-15F, 0F, 0F, 30.0F, 76.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.15708F, 0F, 0F));
        ModelPartData p_arm_l_h1 = p_arm_l.addChild("arm_l_h1", ModelPartBuilder.create(), ModelTransform.of(13F, -5F, 0F, 0F, -1.5708F, 0F));
        p_arm_l_h1.addChild("arm_l_f1", ModelPartBuilder.create().uv(160, 327).cuboid(-15F, 0F, 0F, 30.0F, 76.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.15708F, 0F, 0F));
        ModelPartData p_arm_l_h2 = p_arm_l.addChild("arm_l_h2", ModelPartBuilder.create(), ModelTransform.of(0F, -2F, 13F, 0F, -3.14159F, 0F));
        p_arm_l_h2.addChild("arm_l_f2", ModelPartBuilder.create().uv(160, 327).cuboid(-15F, 0F, 0F, 30.0F, 76.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.15708F, 0F, 0F));
        ModelPartData p_arm_l_h3 = p_arm_l.addChild("arm_l_h3", ModelPartBuilder.create(), ModelTransform.of(-13F, 1F, 0F, 0F, -4.71239F, 0F));
        p_arm_l_h3.addChild("arm_l_f3", ModelPartBuilder.create().uv(160, 327).cuboid(-15F, 0F, 0F, 30.0F, 76.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.15708F, 0F, 0F));
        ModelPartData p_fore_l = p_arm_l.addChild("fore_l", ModelPartBuilder.create().uv(220, 328).cuboid(-11F, 0F, -11F, 22.0F, 70.0F, 22.0F), ModelTransform.of(0F, 72F, 0F, -0.453786F, 0F, 0.10472F));
        ModelPartData p_fore_l_h0 = p_fore_l.addChild("fore_l_h0", ModelPartBuilder.create(), ModelTransform.of(0F, 4F, -11F, 0F, -0F, 0F));
        p_fore_l_h0.addChild("fore_l_f0", ModelPartBuilder.create().uv(308, 328).cuboid(-13F, 0F, 0F, 26.0F, 58.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.139626F, 0F, 0F));
        ModelPartData p_fore_l_h1 = p_fore_l.addChild("fore_l_h1", ModelPartBuilder.create(), ModelTransform.of(11F, 10F, 0F, 0F, -1.5708F, 0F));
        p_fore_l_h1.addChild("fore_l_f1", ModelPartBuilder.create().uv(308, 328).cuboid(-13F, 0F, 0F, 26.0F, 58.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.139626F, 0F, 0F));
        ModelPartData p_fore_l_h2 = p_fore_l.addChild("fore_l_h2", ModelPartBuilder.create(), ModelTransform.of(0F, 16F, 11F, 0F, -3.14159F, 0F));
        p_fore_l_h2.addChild("fore_l_f2", ModelPartBuilder.create().uv(308, 328).cuboid(-13F, 0F, 0F, 26.0F, 58.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.139626F, 0F, 0F));
        ModelPartData p_fore_l_h3 = p_fore_l.addChild("fore_l_h3", ModelPartBuilder.create(), ModelTransform.of(-11F, 22F, 0F, 0F, -4.71239F, 0F));
        p_fore_l_h3.addChild("fore_l_f3", ModelPartBuilder.create().uv(308, 328).cuboid(-13F, 0F, 0F, 26.0F, 58.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.139626F, 0F, 0F));
        ModelPartData p_arm_r = p_upper.addChild("arm_r", ModelPartBuilder.create().uv(682, 310).mirrored().cuboid(-13F, -6F, -13F, 26.0F, 84.0F, 26.0F).mirrored(false), ModelTransform.of(-56F, -44F, -8F, -0.139626F, 0F, 0.244346F));
        ModelPartData p_arm_r_h0 = p_arm_r.addChild("arm_r_h0", ModelPartBuilder.create(), ModelTransform.of(0F, -8F, -13F, 0F, -0F, 0F));
        p_arm_r_h0.addChild("arm_r_f0", ModelPartBuilder.create().uv(160, 327).cuboid(-15F, 0F, 0F, 30.0F, 76.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.15708F, 0F, 0F));
        ModelPartData p_arm_r_h1 = p_arm_r.addChild("arm_r_h1", ModelPartBuilder.create(), ModelTransform.of(13F, -5F, 0F, 0F, -1.5708F, 0F));
        p_arm_r_h1.addChild("arm_r_f1", ModelPartBuilder.create().uv(160, 327).cuboid(-15F, 0F, 0F, 30.0F, 76.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.15708F, 0F, 0F));
        ModelPartData p_arm_r_h2 = p_arm_r.addChild("arm_r_h2", ModelPartBuilder.create(), ModelTransform.of(0F, -2F, 13F, 0F, -3.14159F, 0F));
        p_arm_r_h2.addChild("arm_r_f2", ModelPartBuilder.create().uv(160, 327).cuboid(-15F, 0F, 0F, 30.0F, 76.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.15708F, 0F, 0F));
        ModelPartData p_arm_r_h3 = p_arm_r.addChild("arm_r_h3", ModelPartBuilder.create(), ModelTransform.of(-13F, 1F, 0F, 0F, -4.71239F, 0F));
        p_arm_r_h3.addChild("arm_r_f3", ModelPartBuilder.create().uv(160, 327).cuboid(-15F, 0F, 0F, 30.0F, 76.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.15708F, 0F, 0F));
        ModelPartData p_fore_r = p_arm_r.addChild("fore_r", ModelPartBuilder.create().uv(220, 328).mirrored().cuboid(-11F, 0F, -11F, 22.0F, 70.0F, 22.0F).mirrored(false), ModelTransform.of(0F, 72F, 0F, -0.453786F, 0F, -0.10472F));
        ModelPartData p_fore_r_h0 = p_fore_r.addChild("fore_r_h0", ModelPartBuilder.create(), ModelTransform.of(0F, 4F, -11F, 0F, -0F, 0F));
        p_fore_r_h0.addChild("fore_r_f0", ModelPartBuilder.create().uv(308, 328).cuboid(-13F, 0F, 0F, 26.0F, 58.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.139626F, 0F, 0F));
        ModelPartData p_fore_r_h1 = p_fore_r.addChild("fore_r_h1", ModelPartBuilder.create(), ModelTransform.of(11F, 10F, 0F, 0F, -1.5708F, 0F));
        p_fore_r_h1.addChild("fore_r_f1", ModelPartBuilder.create().uv(308, 328).cuboid(-13F, 0F, 0F, 26.0F, 58.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.139626F, 0F, 0F));
        ModelPartData p_fore_r_h2 = p_fore_r.addChild("fore_r_h2", ModelPartBuilder.create(), ModelTransform.of(0F, 16F, 11F, 0F, -3.14159F, 0F));
        p_fore_r_h2.addChild("fore_r_f2", ModelPartBuilder.create().uv(308, 328).cuboid(-13F, 0F, 0F, 26.0F, 58.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.139626F, 0F, 0F));
        ModelPartData p_fore_r_h3 = p_fore_r.addChild("fore_r_h3", ModelPartBuilder.create(), ModelTransform.of(-11F, 22F, 0F, 0F, -4.71239F, 0F));
        p_fore_r_h3.addChild("fore_r_f3", ModelPartBuilder.create().uv(308, 328).cuboid(-13F, 0F, 0F, 26.0F, 58.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.139626F, 0F, 0F));
        p_fore_l.addChild("hand_l", ModelPartBuilder.create(), ModelTransform.of(0F, 70F, 0F, 0F, 0F, 0F));
        ModelPartData p_hand_r = p_fore_r.addChild("hand_r", ModelPartBuilder.create().uv(786, 334).cuboid(-15F, -4F, -14F, 30.0F, 20.0F, 28.0F), ModelTransform.of(0F, 68F, 0F, -0.174533F, 0F, 0F));
        ModelPartData p_finger0 = p_hand_r.addChild("finger0", ModelPartBuilder.create().uv(0, 297).cuboid(-4F, 0F, -4F, 8.0F, 20.0F, 8.0F), ModelTransform.of(-10F, 14F, -12F, -0.314159F, 0F, -0.139626F));
        p_finger0.addChild("fclaw0", ModelPartBuilder.create().uv(1000, 116).cuboid(-2F, 0F, -2F, 4.0F, 15.0F, 4.0F), ModelTransform.of(0F, 19F, 0F, -0.418879F, 0F, 0F));
        ModelPartData p_finger1 = p_hand_r.addChild("finger1", ModelPartBuilder.create().uv(32, 297).cuboid(-4F, 0F, -4F, 8.0F, 20.0F, 8.0F), ModelTransform.of(0F, 14F, -13F, -0.383972F, 0F, 0F));
        p_finger1.addChild("fclaw1", ModelPartBuilder.create().uv(1000, 135).cuboid(-2F, 0F, -2F, 4.0F, 15.0F, 4.0F), ModelTransform.of(0F, 19F, 0F, -0.418879F, 0F, 0F));
        ModelPartData p_finger2 = p_hand_r.addChild("finger2", ModelPartBuilder.create().uv(64, 297).cuboid(-4F, 0F, -4F, 8.0F, 20.0F, 8.0F), ModelTransform.of(10F, 14F, -12F, -0.314159F, 0F, 0.139626F));
        p_finger2.addChild("fclaw2", ModelPartBuilder.create().uv(892, 146).cuboid(-2F, 0F, -2F, 4.0F, 15.0F, 4.0F), ModelTransform.of(0F, 19F, 0F, -0.418879F, 0F, 0F));
        ModelPartData p_finger3 = p_hand_r.addChild("finger3", ModelPartBuilder.create().uv(360, 327).cuboid(-4F, 0F, -4F, 8.0F, 20.0F, 8.0F), ModelTransform.of(0F, 14F, 12F, 0.453786F, 0F, 0F));
        p_finger3.addChild("fclaw3", ModelPartBuilder.create().uv(1004, 214).cuboid(-2F, 0F, -2F, 4.0F, 15.0F, 4.0F), ModelTransform.of(0F, 19F, 0F, 0.418879F, 0F, 0F));
        p_upper.addChild("horn_l", ModelPartBuilder.create().uv(902, 334).cuboid(-7F, -66F, -7F, 14.0F, 66.0F, 14.0F).uv(958, 334).cuboid(-6F, -75F, -6F, 12.0F, 9.0F, 12.0F).uv(392, 330).cuboid(-4F, -83F, -4F, 8.0F, 8.0F, 8.0F).uv(1000, 154).cuboid(-2F, -92F, -2F, 4.0F, 9.0F, 4.0F), ModelTransform.of(22F, -100F, -8F, -0.279253F, 0F, 0.523599F));
        p_upper.addChild("horn_r", ModelPartBuilder.create().uv(0, 348).cuboid(-7F, -54F, -7F, 14.0F, 54.0F, 14.0F).uv(56, 348).cuboid(-6F, -63F, -6F, 12.0F, 9.0F, 12.0F).uv(392, 346).cuboid(-4F, -71F, -4F, 8.0F, 8.0F, 8.0F).uv(1004, 233).cuboid(-2F, -80F, -2F, 4.0F, 9.0F, 4.0F), ModelTransform.of(-22F, -100F, -8F, -0.279253F, 0F, -0.523599F));
        p_body.addChild("thing_button", ModelPartBuilder.create().uv(638, 346).cuboid(-9F, -9F, -1F, 18.0F, 18.0F, 1.0F), ModelTransform.of(44F, -92F, -56F, -0.174533F, -0.663225F, 0.244346F));
        p_upper.addChild("thing_comb", ModelPartBuilder.create().uv(104, 348).cuboid(-6F, -24F, -2F, 12.0F, 46.0F, 3.0F), ModelTransform.of(-46F, -16F, -40F, -0.20944F, 0.767945F, -0.488692F));
        p_body.addChild("thing_sock", ModelPartBuilder.create().uv(424, 350).cuboid(-9F, 0F, -4F, 18.0F, 34.0F, 7.0F).uv(474, 350).cuboid(-9F, 26F, -13F, 18.0F, 9.0F, 10.0F), ModelTransform.of(-50F, -58F, -52F, -0.244346F, 0.698132F, 0.174533F));
        p_upper.addChild("thing_key", ModelPartBuilder.create().uv(1006, 334).cuboid(-3F, -14F, -1F, 6.0F, 28.0F, 2.0F).uv(250, 272).cuboid(-8F, 12F, -0.5F, 16.0F, 14.0F, 1.0F), ModelTransform.of(40F, -70F, -36F, -0.279253F, -0.767945F, -0.383972F));
        p_body.addChild("thing_block", ModelPartBuilder.create().uv(530, 350).cuboid(-12F, -12F, -12F, 24.0F, 24.0F, 24.0F), ModelTransform.of(56F, -36F, -44F, 0.20944F, 0.488692F, 0.383972F));
        p_upper.addChild("thing_coin", ModelPartBuilder.create().uv(958, 355).cuboid(-8F, -8F, -1F, 16.0F, 16.0F, 1.0F), ModelTransform.of(-30F, -84F, -30F, -0.349066F, 0.593412F, 0F));
        p_body.addChild("thing_spoon", ModelPartBuilder.create().uv(134, 348).cuboid(-4F, -36F, -2F, 8.0F, 40.0F, 3.0F).uv(360, 362).cuboid(-9F, 2F, -2F, 18.0F, 24.0F, 1.0F), ModelTransform.of(-62F, -100F, 10F, 0F, 1.53589F, -0.349066F));
        p_face.addChild("chalk_moustache", ModelPartBuilder.create().uv(308, 391).cuboid(-34F, -2F, -22.2F, 68.0F, 24.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_face.addChild("chalk_glasses", ModelPartBuilder.create().uv(444, 398).cuboid(-46F, -38F, -21.5F, 92.0F, 42.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_face.addChild("chalk_freckles", ModelPartBuilder.create().uv(786, 414).cuboid(-46F, -8F, -22F, 92.0F, 40.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 1024, 512);
    }

    static TexturedModelData bogle() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-6F, -9F, -5.5F, 12.0F, 16.0F, 11.0F).uv(46, 0).cuboid(-4.5F, -13F, -4F, 9.0F, 5.0F, 8.0F), ModelTransform.of(0F, 15F, 0F, 0F, 0F, 0F));
        ModelPartData p_body_t0_0 = p_body.addChild("body_t0_0", ModelPartBuilder.create(), ModelTransform.of(0F, -2F, -7.6F, 0F, -0F, 0F));
        p_body_t0_0.addChild("body_t0_0t", ModelPartBuilder.create().uv(80, 0).cuboid(-3.5F, 0F, 0F, 7.0F, 11.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.174533F, 0F, 0F));
        ModelPartData p_body_t0_1 = p_body.addChild("body_t0_1", ModelPartBuilder.create(), ModelTransform.of(5.055F, -2F, -6.149F, 0F, -0.628319F, 0F));
        p_body_t0_1.addChild("body_t0_1t", ModelPartBuilder.create().uv(94, 0).cuboid(-3.5F, 0F, 0F, 7.0F, 11.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.174533F, 0F, 0F));
        ModelPartData p_body_t0_2 = p_body.addChild("body_t0_2", ModelPartBuilder.create(), ModelTransform.of(8.179F, -2F, -2.349F, 0F, -1.25664F, 0F));
        p_body_t0_2.addChild("body_t0_2t", ModelPartBuilder.create().uv(108, 0).cuboid(-3.5F, 0F, 0F, 7.0F, 11.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.174533F, 0F, 0F));
        ModelPartData p_body_t0_3 = p_body.addChild("body_t0_3", ModelPartBuilder.create(), ModelTransform.of(8.179F, -2F, 2.349F, 0F, -1.88496F, 0F));
        p_body_t0_3.addChild("body_t0_3t", ModelPartBuilder.create().uv(80, 0).cuboid(-3.5F, 0F, 0F, 7.0F, 11.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.174533F, 0F, 0F));
        ModelPartData p_body_t0_4 = p_body.addChild("body_t0_4", ModelPartBuilder.create(), ModelTransform.of(5.055F, -2F, 6.149F, 0F, -2.51327F, 0F));
        p_body_t0_4.addChild("body_t0_4t", ModelPartBuilder.create().uv(94, 0).cuboid(-3.5F, 0F, 0F, 7.0F, 11.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.174533F, 0F, 0F));
        ModelPartData p_body_t0_5 = p_body.addChild("body_t0_5", ModelPartBuilder.create(), ModelTransform.of(1.053e-15F, -2F, 7.6F, 0F, -3.14159F, 0F));
        p_body_t0_5.addChild("body_t0_5t", ModelPartBuilder.create().uv(108, 0).cuboid(-3.5F, 0F, 0F, 7.0F, 11.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.174533F, 0F, 0F));
        ModelPartData p_body_t0_6 = p_body.addChild("body_t0_6", ModelPartBuilder.create(), ModelTransform.of(-5.055F, -2F, 6.149F, 0F, -3.76991F, 0F));
        p_body_t0_6.addChild("body_t0_6t", ModelPartBuilder.create().uv(80, 0).cuboid(-3.5F, 0F, 0F, 7.0F, 11.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.174533F, 0F, 0F));
        ModelPartData p_body_t0_7 = p_body.addChild("body_t0_7", ModelPartBuilder.create(), ModelTransform.of(-8.179F, -2F, 2.349F, 0F, -4.39823F, 0F));
        p_body_t0_7.addChild("body_t0_7t", ModelPartBuilder.create().uv(94, 0).cuboid(-3.5F, 0F, 0F, 7.0F, 11.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.174533F, 0F, 0F));
        ModelPartData p_body_t0_8 = p_body.addChild("body_t0_8", ModelPartBuilder.create(), ModelTransform.of(-8.179F, -2F, -2.349F, 0F, -5.02655F, 0F));
        p_body_t0_8.addChild("body_t0_8t", ModelPartBuilder.create().uv(108, 0).cuboid(-3.5F, 0F, 0F, 7.0F, 11.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.174533F, 0F, 0F));
        ModelPartData p_body_t0_9 = p_body.addChild("body_t0_9", ModelPartBuilder.create(), ModelTransform.of(-5.055F, -2F, -6.149F, 0F, -5.65487F, 0F));
        p_body_t0_9.addChild("body_t0_9t", ModelPartBuilder.create().uv(80, 0).cuboid(-3.5F, 0F, 0F, 7.0F, 11.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.174533F, 0F, 0F));
        ModelPartData p_body_t1_0 = p_body.addChild("body_t1_0", ModelPartBuilder.create(), ModelTransform.of(2.596F, -8F, -7.038F, 0F, -0.314159F, 0F));
        p_body_t1_0.addChild("body_t1_0t", ModelPartBuilder.create().uv(122, 0).cuboid(-3.5F, 0F, 0F, 7.0F, 10.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.314159F, 0F, 0F));
        ModelPartData p_body_t1_1 = p_body.addChild("body_t1_1", ModelPartBuilder.create(), ModelTransform.of(6.796F, -8F, -4.35F, 0F, -0.942478F, 0F));
        p_body_t1_1.addChild("body_t1_1t", ModelPartBuilder.create().uv(136, 0).cuboid(-3.5F, 0F, 0F, 7.0F, 10.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.314159F, 0F, 0F));
        ModelPartData p_body_t1_2 = p_body.addChild("body_t1_2", ModelPartBuilder.create(), ModelTransform.of(8.4F, -8F, -4.531e-16F, 0F, -1.5708F, 0F));
        p_body_t1_2.addChild("body_t1_2t", ModelPartBuilder.create().uv(150, 0).cuboid(-3.5F, 0F, 0F, 7.0F, 10.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.314159F, 0F, 0F));
        ModelPartData p_body_t1_3 = p_body.addChild("body_t1_3", ModelPartBuilder.create(), ModelTransform.of(6.796F, -8F, 4.35F, 0F, -2.19911F, 0F));
        p_body_t1_3.addChild("body_t1_3t", ModelPartBuilder.create().uv(122, 0).cuboid(-3.5F, 0F, 0F, 7.0F, 10.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.314159F, 0F, 0F));
        ModelPartData p_body_t1_4 = p_body.addChild("body_t1_4", ModelPartBuilder.create(), ModelTransform.of(2.596F, -8F, 7.038F, 0F, -2.82743F, 0F));
        p_body_t1_4.addChild("body_t1_4t", ModelPartBuilder.create().uv(136, 0).cuboid(-3.5F, 0F, 0F, 7.0F, 10.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.314159F, 0F, 0F));
        ModelPartData p_body_t1_5 = p_body.addChild("body_t1_5", ModelPartBuilder.create(), ModelTransform.of(-2.596F, -8F, 7.038F, 0F, -3.45575F, 0F));
        p_body_t1_5.addChild("body_t1_5t", ModelPartBuilder.create().uv(150, 0).cuboid(-3.5F, 0F, 0F, 7.0F, 10.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.314159F, 0F, 0F));
        ModelPartData p_body_t1_6 = p_body.addChild("body_t1_6", ModelPartBuilder.create(), ModelTransform.of(-6.796F, -8F, 4.35F, 0F, -4.08407F, 0F));
        p_body_t1_6.addChild("body_t1_6t", ModelPartBuilder.create().uv(122, 0).cuboid(-3.5F, 0F, 0F, 7.0F, 10.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.314159F, 0F, 0F));
        ModelPartData p_body_t1_7 = p_body.addChild("body_t1_7", ModelPartBuilder.create(), ModelTransform.of(-8.4F, -8F, 1.359e-15F, 0F, -4.71239F, 0F));
        p_body_t1_7.addChild("body_t1_7t", ModelPartBuilder.create().uv(136, 0).cuboid(-3.5F, 0F, 0F, 7.0F, 10.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.314159F, 0F, 0F));
        ModelPartData p_body_t1_8 = p_body.addChild("body_t1_8", ModelPartBuilder.create(), ModelTransform.of(-6.796F, -8F, -4.35F, 0F, -5.34071F, 0F));
        p_body_t1_8.addChild("body_t1_8t", ModelPartBuilder.create().uv(150, 0).cuboid(-3.5F, 0F, 0F, 7.0F, 10.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.314159F, 0F, 0F));
        ModelPartData p_body_t1_9 = p_body.addChild("body_t1_9", ModelPartBuilder.create(), ModelTransform.of(-2.596F, -8F, -7.038F, 0F, -5.96903F, 0F));
        p_body_t1_9.addChild("body_t1_9t", ModelPartBuilder.create().uv(122, 0).cuboid(-3.5F, 0F, 0F, 7.0F, 10.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.314159F, 0F, 0F));
        ModelPartData p_body_t2_0 = p_body.addChild("body_t2_0", ModelPartBuilder.create(), ModelTransform.of(0F, -12F, -4.6F, 0F, -0F, 0F));
        p_body_t2_0.addChild("body_t2_0t", ModelPartBuilder.create().uv(164, 0).cuboid(-3F, 0F, 0F, 6.0F, 9.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.523599F, 0F, 0F));
        ModelPartData p_body_t2_1 = p_body.addChild("body_t2_1", ModelPartBuilder.create(), ModelTransform.of(3.536F, -12F, -3.253F, 0F, -0.785398F, 0F));
        p_body_t2_1.addChild("body_t2_1t", ModelPartBuilder.create().uv(176, 0).cuboid(-3F, 0F, 0F, 6.0F, 9.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.523599F, 0F, 0F));
        ModelPartData p_body_t2_2 = p_body.addChild("body_t2_2", ModelPartBuilder.create(), ModelTransform.of(5F, -12F, -2.817e-16F, 0F, -1.5708F, 0F));
        p_body_t2_2.addChild("body_t2_2t", ModelPartBuilder.create().uv(164, 9).cuboid(-3F, 0F, 0F, 6.0F, 9.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.523599F, 0F, 0F));
        ModelPartData p_body_t2_3 = p_body.addChild("body_t2_3", ModelPartBuilder.create(), ModelTransform.of(3.536F, -12F, 3.253F, 0F, -2.35619F, 0F));
        p_body_t2_3.addChild("body_t2_3t", ModelPartBuilder.create().uv(164, 0).cuboid(-3F, 0F, 0F, 6.0F, 9.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.523599F, 0F, 0F));
        ModelPartData p_body_t2_4 = p_body.addChild("body_t2_4", ModelPartBuilder.create(), ModelTransform.of(6.123e-16F, -12F, 4.6F, 0F, -3.14159F, 0F));
        p_body_t2_4.addChild("body_t2_4t", ModelPartBuilder.create().uv(176, 0).cuboid(-3F, 0F, 0F, 6.0F, 9.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.523599F, 0F, 0F));
        ModelPartData p_body_t2_5 = p_body.addChild("body_t2_5", ModelPartBuilder.create(), ModelTransform.of(-3.536F, -12F, 3.253F, 0F, -3.92699F, 0F));
        p_body_t2_5.addChild("body_t2_5t", ModelPartBuilder.create().uv(164, 9).cuboid(-3F, 0F, 0F, 6.0F, 9.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.523599F, 0F, 0F));
        ModelPartData p_body_t2_6 = p_body.addChild("body_t2_6", ModelPartBuilder.create(), ModelTransform.of(-5F, -12F, 8.45e-16F, 0F, -4.71239F, 0F));
        p_body_t2_6.addChild("body_t2_6t", ModelPartBuilder.create().uv(164, 0).cuboid(-3F, 0F, 0F, 6.0F, 9.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.523599F, 0F, 0F));
        ModelPartData p_body_t2_7 = p_body.addChild("body_t2_7", ModelPartBuilder.create(), ModelTransform.of(-3.536F, -12F, -3.253F, 0F, -5.49779F, 0F));
        p_body_t2_7.addChild("body_t2_7t", ModelPartBuilder.create().uv(176, 0).cuboid(-3F, 0F, 0F, 6.0F, 9.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.523599F, 0F, 0F));
        ModelPartData p_body_t3_0 = p_body.addChild("body_t3_0", ModelPartBuilder.create(), ModelTransform.of(0.7F, -14F, -1.212F, 0F, -0.523599F, 0F));
        p_body_t3_0.addChild("body_t3_0t", ModelPartBuilder.create().uv(176, 9).cuboid(-2.5F, 0F, 0F, 5.0F, 7.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.977384F, 0F, 0F));
        ModelPartData p_body_t3_1 = p_body.addChild("body_t3_1", ModelPartBuilder.create(), ModelTransform.of(1.4F, -14F, -8.573e-17F, 0F, -1.5708F, 0F));
        p_body_t3_1.addChild("body_t3_1t", ModelPartBuilder.create().uv(122, 10).cuboid(-2.5F, 0F, 0F, 5.0F, 7.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.977384F, 0F, 0F));
        ModelPartData p_body_t3_2 = p_body.addChild("body_t3_2", ModelPartBuilder.create(), ModelTransform.of(0.7F, -14F, 1.212F, 0F, -2.61799F, 0F));
        p_body_t3_2.addChild("body_t3_2t", ModelPartBuilder.create().uv(132, 10).cuboid(-2.5F, 0F, 0F, 5.0F, 7.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.977384F, 0F, 0F));
        ModelPartData p_body_t3_3 = p_body.addChild("body_t3_3", ModelPartBuilder.create(), ModelTransform.of(-0.7F, -14F, 1.212F, 0F, -3.66519F, 0F));
        p_body_t3_3.addChild("body_t3_3t", ModelPartBuilder.create().uv(176, 9).cuboid(-2.5F, 0F, 0F, 5.0F, 7.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.977384F, 0F, 0F));
        ModelPartData p_body_t3_4 = p_body.addChild("body_t3_4", ModelPartBuilder.create(), ModelTransform.of(-1.4F, -14F, 2.572e-16F, 0F, -4.71239F, 0F));
        p_body_t3_4.addChild("body_t3_4t", ModelPartBuilder.create().uv(122, 10).cuboid(-2.5F, 0F, 0F, 5.0F, 7.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.977384F, 0F, 0F));
        ModelPartData p_body_t3_5 = p_body.addChild("body_t3_5", ModelPartBuilder.create(), ModelTransform.of(-0.7F, -14F, -1.212F, 0F, -5.75959F, 0F));
        p_body_t3_5.addChild("body_t3_5t", ModelPartBuilder.create().uv(132, 10).cuboid(-2.5F, 0F, 0F, 5.0F, 7.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, -0.977384F, 0F, 0F));
        ModelPartData p_face = p_body.addChild("face", ModelPartBuilder.create().uv(80, 11).cuboid(-7F, -6F, -1F, 14.0F, 12.0F, 3.0F).uv(166, 19).cuboid(-5F, 1.6F, -1.6F, 10.0F, 3.0F, 0.0F), ModelTransform.of(0F, -2F, -8F, 0F, 0F, 0F));
        ModelPartData p_eye_l = p_face.addChild("eye_l", ModelPartBuilder.create().uv(142, 10).cuboid(-3F, -3F, -1F, 6.0F, 6.0F, 2.0F), ModelTransform.of(3.6F, -1.8F, -1.4F, 0F, 0F, 0F));
        p_eye_l.addChild("lid_l", ModelPartBuilder.create().uv(46, 13).cuboid(-3.5F, -2F, -1.2F, 7.0F, 3.0F, 2.0F), ModelTransform.of(0F, -3.2F, -0.6F, 0F, 0F, 0F));
        p_eye_l.addChild("shut_l_a", ModelPartBuilder.create().uv(64, 13).cuboid(-3.5F, -3.2F, -1.7F, 7.0F, 3.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_eye_l.addChild("shut_l_b", ModelPartBuilder.create().uv(176, 16).cuboid(-3.5F, -0.2F, -1.7F, 7.0F, 2.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_eye_l.addChild("shut_l_c", ModelPartBuilder.create().uv(64, 17).cuboid(-3.5F, 1.8F, -1.7F, 7.0F, 2.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_body.addChild("horn_l", ModelPartBuilder.create().uv(114, 11).cuboid(-1F, -7F, -1F, 2.0F, 7.0F, 2.0F).uv(188, 0).cuboid(-0.5F, -9F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(4.2F, -11.6F, -1F, -0.20944F, 0F, 0.523599F));
        p_body.addChild("arm_l", ModelPartBuilder.create().uv(122, 17).cuboid(-2F, -1F, -2F, 4.0F, 11.0F, 4.0F), ModelTransform.of(8F, -2F, -1F, -0.20944F, 0F, -0.383972F));
        p_body.addChild("foot_l", ModelPartBuilder.create().uv(138, 18).cuboid(-3F, 0F, -6F, 6.0F, 2.0F, 8.0F), ModelTransform.of(4F, 7F, -1F, 0F, 0F, 0F));
        ModelPartData p_eye_r = p_face.addChild("eye_r", ModelPartBuilder.create().uv(142, 10).mirrored().cuboid(-3F, -3F, -1F, 6.0F, 6.0F, 2.0F).mirrored(false), ModelTransform.of(-3.6F, -1.8F, -1.4F, 0F, 0F, 0F));
        p_eye_r.addChild("lid_r", ModelPartBuilder.create().uv(46, 13).mirrored().cuboid(-3.5F, -2F, -1.2F, 7.0F, 3.0F, 2.0F).mirrored(false), ModelTransform.of(0F, -3.2F, -0.6F, 0F, 0F, 0F));
        p_eye_r.addChild("shut_r_a", ModelPartBuilder.create().uv(64, 13).mirrored().cuboid(-3.5F, -3.2F, -1.7F, 7.0F, 3.0F, 1.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_eye_r.addChild("shut_r_b", ModelPartBuilder.create().uv(176, 16).mirrored().cuboid(-3.5F, -0.2F, -1.7F, 7.0F, 2.0F, 1.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_eye_r.addChild("shut_r_c", ModelPartBuilder.create().uv(64, 17).mirrored().cuboid(-3.5F, 1.8F, -1.7F, 7.0F, 2.0F, 1.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_body.addChild("horn_r", ModelPartBuilder.create().uv(46, 18).cuboid(-1F, -6F, -1F, 2.0F, 6.0F, 2.0F).uv(188, 3).cuboid(-0.5F, -8F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-4.2F, -11.6F, -1F, -0.20944F, 0F, -0.523599F));
        p_body.addChild("arm_r", ModelPartBuilder.create().uv(122, 17).mirrored().cuboid(-2F, -1F, -2F, 4.0F, 11.0F, 4.0F).mirrored(false), ModelTransform.of(-8F, -2F, -1F, -0.20944F, 0F, 0.383972F));
        p_body.addChild("foot_r", ModelPartBuilder.create().uv(138, 18).mirrored().cuboid(-3F, 0F, -6F, 6.0F, 2.0F, 8.0F).mirrored(false), ModelTransform.of(-4F, 7F, -1F, 0F, 0F, 0F));
        p_face.addChild("jaw", ModelPartBuilder.create().uv(46, 26).cuboid(-5.5F, -0.4F, -1.2F, 11.0F, 3.0F, 3.0F).uv(54, 20).cuboid(-4.5F, -2.4F, -1.5F, 9.0F, 3.0F, 0.0F), ModelTransform.of(0F, 4.6F, -1F, 0F, 0F, 0F));
        p_face.addChild("chalk", ModelPartBuilder.create().uv(74, 26).cuboid(-8F, -0.6F, -2.2F, 16.0F, 6.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 192, 128);
    }
}
