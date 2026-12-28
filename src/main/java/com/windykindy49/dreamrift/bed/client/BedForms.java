package com.windykindy49.dreamrift.bed.client;

import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.util.math.Direction;

import java.util.Set;

/** Written by tools/bed_mobs.py, which draws the skins as well: the forms of whoever moves in the chapter. Not to be edited by hand. */
final class BedForms {
    /** The two sides of what has no thickness: where nothing is culled each is laid down by itself, a hair apart, since both in one plane would flicker. */
    private static final Set<Direction> FORE = Set.of(Direction.NORTH);
    private static final Set<Direction> HIND = Set.of(Direction.SOUTH);

    private BedForms() {
    }

    static TexturedModelData dust() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-4F, -7.8F, -4F, 8.0F, 7.0F, 5.0F), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        p_body.addChild("ball", ModelPartBuilder.create().uv(26, 0).cuboid(-3.5F, -7.3F, -3.5F, 7.0F, 6.0F, 7.0F), ModelTransform.of(0F, 0F, 1.3F, 0F, 0.785398F, 0F));
        p_body.addChild("belly", ModelPartBuilder.create().uv(54, 0).cuboid(-5F, -5.9F, -2.8F, 10.0F, 4.0F, 6.0F), ModelTransform.of(0F, 0F, 0.9F, 0F, 0.349066F, 0F));
        p_body.addChild("crown", ModelPartBuilder.create().uv(86, 0).cuboid(-2.5F, -9F, -2.5F, 5.0F, 2.0F, 5.0F), ModelTransform.of(-0.4F, 0F, 0.3F, 0F, 0.575959F, 0F));
        p_body.addChild("foot", ModelPartBuilder.create().uv(86, 7).cuboid(-3F, -1.5F, -3F, 6.0F, 1.0F, 6.0F), ModelTransform.of(0F, 0F, 0.6F, 0F, 0.785398F, 0F));
        p_body.addChild("lump_a", ModelPartBuilder.create().uv(54, 10).cuboid(-2.5F, -2F, -2.5F, 5.0F, 4.0F, 5.0F), ModelTransform.of(3.5F, -2.9F, 2F, 0.314159F, 0.593412F, 0.20944F));
        p_body.addChild("lump_b", ModelPartBuilder.create().uv(110, 0).cuboid(-2F, -2F, -2F, 4.0F, 4.0F, 4.0F), ModelTransform.of(-3F, -6.6F, 1.8F, -0.244346F, 0.418879F, 0.418879F));
        ModelPartData p_tuft_0 = p_body.addChild("tuft_0", ModelPartBuilder.create().uv(110, 8).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(0.4822F, -7.598F, 1.902F, -0.426033F, 0F, -0.304418F));
        p_tuft_0.addChild("tuft_0x", ModelPartBuilder.create().uv(0, 12).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, 0F, 1.5708F, 0F));
        ModelPartData p_tuft_1 = p_body.addChild("tuft_1", ModelPartBuilder.create().uv(0, 12).mirrored().cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F).mirrored(false), ModelTransform.of(0.5724F, -7.404F, -0.9968F, -0.0484895F, 0F, -0.38956F));
        p_tuft_1.addChild("tuft_1x", ModelPartBuilder.create().uv(14, 13).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, 0F, 1.5708F, 0F));
        ModelPartData p_tuft_2 = p_body.addChild("tuft_2", ModelPartBuilder.create().uv(14, 13).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(-1.815F, -7.211F, 1.714F, -0.325105F, 0F, -0.492652F));
        p_tuft_2.addChild("tuft_2x", ModelPartBuilder.create().uv(110, 8).mirrored().cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 1.5708F, 0F));
        ModelPartData p_tuft_3 = p_body.addChild("tuft_3", ModelPartBuilder.create().uv(110, 8).mirrored().cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F).mirrored(false), ModelTransform.of(2.257F, -7.017F, 1.318F, -0.265853F, 0F, 0.502082F));
        p_tuft_3.addChild("tuft_3x", ModelPartBuilder.create().uv(0, 12).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, 0F, 1.5708F, 0F));
        ModelPartData p_tuft_5 = p_body.addChild("tuft_5", ModelPartBuilder.create().uv(14, 13).mirrored().cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F).mirrored(false), ModelTransform.of(-0.4578F, -6.63F, 3.57F, -1.17494F, 0F, 0.763724F));
        p_tuft_5.addChild("tuft_5x", ModelPartBuilder.create().uv(110, 8).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, 0F, 1.5708F, 0F));
        ModelPartData p_tuft_7 = p_body.addChild("tuft_7", ModelPartBuilder.create().uv(0, 12).mirrored().cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F).mirrored(false), ModelTransform.of(-3.068F, -6.242F, 0.4439F, -0.160805F, 0F, -1.48616F));
        p_tuft_7.addChild("tuft_7x", ModelPartBuilder.create().uv(14, 13).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, 0F, 1.5708F, 0F));
        ModelPartData p_tuft_8 = p_body.addChild("tuft_8", ModelPartBuilder.create().uv(14, 13).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(2.185F, -6.049F, 3.171F, -1.32277F, 0F, 0.831119F));
        p_tuft_8.addChild("tuft_8x", ModelPartBuilder.create().uv(110, 8).mirrored().cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 1.5708F, 0F));
        ModelPartData p_tuft_10 = p_body.addChild("tuft_10", ModelPartBuilder.create().uv(0, 12).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(-2.281F, -5.662F, 3.37F, -1.07103F, 0F, -1.86099F));
        p_tuft_10.addChild("tuft_10x", ModelPartBuilder.create().uv(14, 13).mirrored().cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 1.5708F, 0F));
        ModelPartData p_tuft_11 = p_body.addChild("tuft_11", ModelPartBuilder.create().uv(14, 13).mirrored().cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F).mirrored(false), ModelTransform.of(3.472F, -5.468F, 0.3474F, -0.118367F, 0F, 0.857218F));
        p_tuft_11.addChild("tuft_11x", ModelPartBuilder.create().uv(110, 8).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, 0F, 1.5708F, 0F));
        ModelPartData p_tuft_13 = p_body.addChild("tuft_13", ModelPartBuilder.create().uv(0, 12).mirrored().cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F).mirrored(false), ModelTransform.of(0.6585F, -5.08F, 4.438F, -0.966197F, 0F, 0.631217F));
        p_tuft_13.addChild("tuft_13x", ModelPartBuilder.create().uv(14, 13).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, 0F, 1.5708F, 0F));
        ModelPartData p_tuft_15 = p_body.addChild("tuft_15", ModelPartBuilder.create().uv(110, 8).mirrored().cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F).mirrored(false), ModelTransform.of(-3.542F, -4.693F, 1.738F, -0.331749F, 0F, -1.56252F));
        p_tuft_15.addChild("tuft_15x", ModelPartBuilder.create().uv(0, 12).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, 0F, 1.5708F, 0F));
        ModelPartData p_tuft_16 = p_body.addChild("tuft_16", ModelPartBuilder.create().uv(0, 12).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(3.293F, -4.5F, 2.465F, -0.455745F, 0F, 1.42252F));
        p_tuft_16.addChild("tuft_16x", ModelPartBuilder.create().uv(14, 13).mirrored().cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 1.5708F, 0F));
        ModelPartData p_tuft_18 = p_body.addChild("tuft_18", ModelPartBuilder.create().uv(110, 8).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(-1.381F, -4.112F, 4.312F, -1.22672F, 0F, -0.197145F));
        p_tuft_18.addChild("tuft_18x", ModelPartBuilder.create().uv(0, 12).mirrored().cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 1.5708F, 0F));
        ModelPartData p_tuft_19 = p_body.addChild("tuft_19", ModelPartBuilder.create().uv(0, 12).mirrored().cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F).mirrored(false), ModelTransform.of(3.318F, -3.918F, -0.973F, -0.0362107F, 0F, 1.93778F));
        p_tuft_19.addChild("tuft_19x", ModelPartBuilder.create().uv(14, 13).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, 0F, 1.5708F, 0F));
        ModelPartData p_tuft_20 = p_body.addChild("tuft_20", ModelPartBuilder.create().uv(14, 13).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(-3.492F, -3.725F, -0.42F, -0.0710916F, 0F, -2.34604F));
        p_tuft_20.addChild("tuft_20x", ModelPartBuilder.create().uv(110, 8).mirrored().cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 1.5708F, 0F));
        ModelPartData p_tuft_21 = p_body.addChild("tuft_21", ModelPartBuilder.create().uv(110, 8).mirrored().cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F).mirrored(false), ModelTransform.of(1.836F, -3.531F, 3.976F, -0.784648F, 0F, 2.03562F));
        p_tuft_21.addChild("tuft_21x", ModelPartBuilder.create().uv(0, 12).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, 0F, 1.5708F, 0F));
        ModelPartData p_tuft_23 = p_body.addChild("tuft_23", ModelPartBuilder.create().uv(14, 13).mirrored().cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F).mirrored(false), ModelTransform.of(-2.84F, -3.144F, 2.843F, -0.943814F, 0F, -2.69181F));
        p_tuft_23.addChild("tuft_23x", ModelPartBuilder.create().uv(110, 8).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, 0F, 1.5708F, 0F));
        ModelPartData p_tuft_24 = p_body.addChild("tuft_24", ModelPartBuilder.create().uv(110, 8).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(3.389F, -2.95F, 1.132F, -0.492433F, 0F, 1.41635F));
        p_tuft_24.addChild("tuft_24x", ModelPartBuilder.create().uv(0, 12).mirrored().cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 1.5708F, 0F));
        ModelPartData p_tuft_26 = p_body.addChild("tuft_26", ModelPartBuilder.create().uv(14, 13).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(-0.1054F, -2.563F, 4.084F, -0.877993F, 0F, 2.68955F));
        p_tuft_26.addChild("tuft_26x", ModelPartBuilder.create().uv(110, 8).mirrored().cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 1.5708F, 0F));
        ModelPartData p_tuft_27 = p_body.addChild("tuft_27", ModelPartBuilder.create().uv(110, 8).mirrored().cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F).mirrored(false), ModelTransform.of(2.158F, -2.369F, -1.625F, -0.176403F, 0F, 1.96342F));
        p_tuft_27.addChild("tuft_27x", ModelPartBuilder.create().uv(0, 12).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, 0F, 1.5708F, 0F));
        ModelPartData p_tuft_28 = p_body.addChild("tuft_28", ModelPartBuilder.create().uv(0, 12).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(-2.936F, -2.176F, 0.8695F, -0.424328F, 0F, -1.6903F));
        p_tuft_28.addChild("tuft_28x", ModelPartBuilder.create().uv(14, 13).mirrored().cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 1.5708F, 0F));
        ModelPartData p_tuft_29 = p_body.addChild("tuft_29", ModelPartBuilder.create().uv(14, 13).mirrored().cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F).mirrored(false), ModelTransform.of(2.143F, -1.982F, 2.553F, -1.13742F, 0F, 2.56708F));
        p_tuft_29.addChild("tuft_29x", ModelPartBuilder.create().uv(110, 8).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, 0F, 1.5708F, 0F));
        ModelPartData p_veil = p_body.addChild("veil", ModelPartBuilder.create(), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_veil_0 = p_veil.addChild("veil_0", ModelPartBuilder.create().uv(110, 8).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(-2.4F, -5F, -3.8F, 0.52801F, 0F, -0.851966F));
        p_veil_0.addChild("veil_0x", ModelPartBuilder.create().uv(0, 12).mirrored().cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 1.5708F, 0F));
        ModelPartData p_veil_1 = p_veil.addChild("veil_1", ModelPartBuilder.create().uv(0, 12).mirrored().cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F).mirrored(false), ModelTransform.of(0.2F, -5.4F, -3.8F, 0.550026F, 0F, 0.14889F));
        p_veil_1.addChild("veil_1x", ModelPartBuilder.create().uv(14, 13).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, 0F, 1.5708F, 0F));
        ModelPartData p_veil_2 = p_veil.addChild("veil_2", ModelPartBuilder.create().uv(14, 13).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(2.6F, -4.7F, -3.8F, 0.542034F, 0F, 1.0637F));
        p_veil_2.addChild("veil_2x", ModelPartBuilder.create().uv(110, 8).mirrored().cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 1.5708F, 0F));
        ModelPartData p_veil_3 = p_veil.addChild("veil_3", ModelPartBuilder.create().uv(110, 8).mirrored().cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F).mirrored(false), ModelTransform.of(-2.8F, -2.8F, -3.8F, 0.546252F, 0F, -1.76819F));
        p_veil_3.addChild("veil_3x", ModelPartBuilder.create().uv(0, 12).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, 0F, 1.5708F, 0F));
        ModelPartData p_veil_4 = p_veil.addChild("veil_4", ModelPartBuilder.create().uv(0, 12).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(0.4F, -3.6F, -3.8F, 0.627737F, 0F, -2.78282F));
        p_veil_4.addChild("veil_4x", ModelPartBuilder.create().uv(14, 13).mirrored().cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 1.5708F, 0F));
        ModelPartData p_veil_5 = p_veil.addChild("veil_5", ModelPartBuilder.create().uv(14, 13).mirrored().cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F).mirrored(false), ModelTransform.of(2.4F, -2.6F, -3.8F, 0.592019F, 0F, 2.27942F));
        p_veil_5.addChild("veil_5x", ModelPartBuilder.create().uv(110, 8).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, 0F, 1.5708F, 0F));
        ModelPartData p_veil_6 = p_veil.addChild("veil_6", ModelPartBuilder.create().uv(110, 8).cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(-0.9F, -2F, -3.8F, 0.546252F, 0F, -2.9442F));
        p_veil_6.addChild("veil_6x", ModelPartBuilder.create().uv(0, 12).mirrored().cuboid(-3.5F, -4F, 0F, 7.0F, 5.0F, 0.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 1.5708F, 0F));
        p_body.addChild("slant_a", ModelPartBuilder.create().uv(74, 14).cuboid(-9F, -6F, 0F, 18.0F, 12.0F, 0.0F), ModelTransform.of(0F, -6F, 0F, 0.139626F, 0.698132F, 0F));
        p_body.addChild("thread", ModelPartBuilder.create().uv(28, 13).cuboid(-1F, -3F, 0F, 8.0F, 6.0F, 0.0F), ModelTransform.of(3.4F, -5.4F, -4.4F, 0F, -0.837758F, 0.244346F));
        p_body.addChild("crumb", ModelPartBuilder.create().uv(74, 10).cuboid(-1F, -0.4F, -1F, 2.0F, 1.0F, 2.0F), ModelTransform.of(1.3F, -9.4F, -1F, 0.174533F, 0.453786F, -0.139626F));
        p_body.addChild("ear_l", ModelPartBuilder.create().uv(44, 13).cuboid(-1.5F, -8F, -1F, 3.0F, 9.0F, 2.0F).uv(110, 13).cuboid(-3.5F, -11F, 0F, 7.0F, 12.0F, 0.0F), ModelTransform.of(2.2F, -9F, 0F, -0.174533F, 0F, 0.279253F));
        p_body.addChild("ear_r", ModelPartBuilder.create().uv(44, 13).mirrored().cuboid(-1.5F, -8F, -1F, 3.0F, 9.0F, 2.0F).mirrored(false).uv(110, 13).mirrored().cuboid(-3.5F, -11F, 0F, 7.0F, 12.0F, 0.0F).mirrored(false), ModelTransform.of(-2.2F, -9F, 0F, -0.279253F, 0F, -0.349066F));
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

    static TexturedModelData tinling() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-1.5F, -3F, -1F, 3.0F, 3.0F, 2.0F).uv(10, 0).cuboid(-1F, -3F, 1F, 2.0F, 2.0F, 1.0F), ModelTransform.of(0F, 21F, 0F, 0F, 0F, 0F));
        ModelPartData p_head = p_body.addChild("head", ModelPartBuilder.create().uv(16, 0).cuboid(-1.5F, -3F, -1.5F, 3.0F, 3.0F, 3.0F).uv(28, 0).cuboid(-1.5F, -6F, -1.5F, 3.0F, 3.0F, 3.0F, new Dilation(0.25F)), ModelTransform.of(0F, -3F, 0F, 0F, 0F, 0F));
        p_head.addChild("plume", ModelPartBuilder.create().uv(40, 0).cuboid(-0.5F, -2F, 0F, 1.0F, 2.0F, 1.0F), ModelTransform.of(0F, -6F, -1.5F, 0F, 0F, 0F));
        p_body.addChild("arm_l", ModelPartBuilder.create().uv(44, 0).cuboid(-0.5F, -0.5F, -1F, 1.0F, 4.0F, 2.0F), ModelTransform.of(2F, -2.5F, 0F, 0F, 0F, 0F));
        root.addChild("leg_l", ModelPartBuilder.create().uv(50, 0).cuboid(-0.5F, 0F, -1F, 1.0F, 3.0F, 2.0F), ModelTransform.of(1F, 21F, 0F, 0F, 0F, 0F));
        ModelPartData p_arm_r = p_body.addChild("arm_r", ModelPartBuilder.create().uv(44, 0).mirrored().cuboid(-0.5F, -0.5F, -1F, 1.0F, 4.0F, 2.0F).mirrored(false), ModelTransform.of(-2F, -2.5F, 0F, 0F, 0F, 0F));
        root.addChild("leg_r", ModelPartBuilder.create().uv(50, 0).mirrored().cuboid(-0.5F, 0F, -1F, 1.0F, 3.0F, 2.0F).mirrored(false), ModelTransform.of(-1F, 21F, 0F, 0F, 0F, 0F));
        p_arm_r.addChild("rifle", ModelPartBuilder.create().uv(56, 0).cuboid(-0.5F, -0.5F, 0F, 1.0F, 1.0F, 3.0F).uv(0, 5).cuboid(-0.5F, -0.5F, -6F, 1.0F, 1.0F, 6.0F), ModelTransform.of(0F, 3F, 0F, 0F, 0F, 0F));
        p_body.addChild("key", ModelPartBuilder.create().uv(56, 4).cuboid(-1.5F, -0.5F, 0F, 3.0F, 1.0F, 1.0F), ModelTransform.of(0F, -2F, 2F, 0F, 0F, 0F));
        p_body.addChild("spring", ModelPartBuilder.create(), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 64, 32);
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

    static TexturedModelData pin() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("pin", ModelPartBuilder.create().uv(0, 0).cuboid(-0.5F, -0.5F, -4F, 1.0F, 1.0F, 6.0F).uv(14, 0).cuboid(-0.5F, -3.5F, -5F, 1.0F, 4.0F, 1.0F).uv(18, 0).cuboid(-0.5F, -3.5F, -4F, 1.0F, 1.0F, 2.0F).uv(24, 0).cuboid(-1F, -1F, 2F, 2.0F, 2.0F, 2.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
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

    static TexturedModelData moth() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-5F, -5F, -6F, 10.0F, 9.0F, 11.0F).uv(42, 0).cuboid(-6F, -6F, -8F, 12.0F, 11.0F, 4.0F), ModelTransform.of(0F, 13F, 0F, 0F, 0F, 0F));
        p_body.addChild("mane_t", ModelPartBuilder.create().uv(74, 0).cuboid(-6F, 0F, 0F, 12.0F, 0.0F, 9.0F), ModelTransform.of(0F, -5.5F, -8F, 0.314159F, 0F, 0F));
        p_body.addChild("mane_b", ModelPartBuilder.create().uv(74, 9).cuboid(-6F, 0F, 0F, 12.0F, 0.0F, 8.0F), ModelTransform.of(0F, 4.5F, -8F, -0.349066F, 0F, 0F));
        p_body.addChild("mane_l", ModelPartBuilder.create().uv(42, 15).cuboid(0F, -6F, 0F, 0.0F, 11.0F, 9.0F), ModelTransform.of(5.5F, -0.5F, -8F, 0F, 0.314159F, 0F));
        p_body.addChild("mane_r", ModelPartBuilder.create().uv(42, 15).mirrored().cuboid(0F, -6F, 0F, 0.0F, 11.0F, 9.0F).mirrored(false), ModelTransform.of(-5.5F, -0.5F, -8F, 0F, -0.314159F, 0F));
        ModelPartData p_head = p_body.addChild("head", ModelPartBuilder.create().uv(60, 17).cuboid(-3F, -3F, -4F, 6.0F, 6.0F, 5.0F).uv(116, 0).cuboid(2F, -2F, -5F, 2.0F, 4.0F, 4.0F).uv(116, 8).cuboid(-4F, -2F, -5F, 2.0F, 4.0F, 4.0F), ModelTransform.of(0F, -1.5F, -8F, 0F, 0F, 0F));
        p_head.addChild("tongue", ModelPartBuilder.create().uv(114, 16).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(0F, 2F, -3.5F, 0.314159F, 0F, 0F));
        ModelPartData p_horn_l = p_head.addChild("horn_l", ModelPartBuilder.create().uv(82, 17).cuboid(-3.5F, -9F, 0F, 7.0F, 9.0F, 0.0F), ModelTransform.of(1.5F, -3F, -3.5F, -0.349066F, -0.593412F, 0.593412F));
        p_horn_l.addChild("plume_l", ModelPartBuilder.create().uv(96, 17).cuboid(-3.5F, -7F, 0F, 7.0F, 7.0F, 0.0F), ModelTransform.of(0F, -9F, 0F, 0.523599F, 0F, 0.244346F));
        p_head.addChild("jaw_l", ModelPartBuilder.create().uv(118, 16).cuboid(-0.5F, 0F, -2F, 1.0F, 2.0F, 3.0F), ModelTransform.of(1.5F, 2F, -4F, 0F, 0F, 0F));
        ModelPartData p_horn_r = p_head.addChild("horn_r", ModelPartBuilder.create().uv(82, 17).mirrored().cuboid(-3.5F, -9F, 0F, 7.0F, 9.0F, 0.0F).mirrored(false), ModelTransform.of(-1.5F, -3F, -3.5F, -0.349066F, 0.593412F, -0.593412F));
        p_horn_r.addChild("plume_r", ModelPartBuilder.create().uv(96, 17).mirrored().cuboid(-3.5F, -7F, 0F, 7.0F, 7.0F, 0.0F).mirrored(false), ModelTransform.of(0F, -9F, 0F, 0.523599F, 0F, -0.244346F));
        p_head.addChild("jaw_r", ModelPartBuilder.create().uv(118, 16).mirrored().cuboid(-0.5F, 0F, -2F, 1.0F, 2.0F, 3.0F).mirrored(false), ModelTransform.of(-1.5F, 2F, -4F, 0F, 0F, 0F));
        ModelPartData p_tail = p_body.addChild("tail", ModelPartBuilder.create().uv(0, 20).cuboid(-4F, -4F, 0F, 8.0F, 8.0F, 6.0F), ModelTransform.of(0F, -0.5F, 4.5F, 0.174533F, 0F, 0F));
        ModelPartData p_tail2 = p_tail.addChild("tail2", ModelPartBuilder.create().uv(96, 24).cuboid(-3F, -3F, 0F, 6.0F, 6.0F, 6.0F), ModelTransform.of(0F, 0F, 5.5F, 0.20944F, 0F, 0F));
        p_tail2.addChild("tail3", ModelPartBuilder.create().uv(60, 28).cuboid(-2F, -2F, 0F, 4.0F, 4.0F, 5.0F), ModelTransform.of(0F, 0F, 5.5F, 0.20944F, 0F, 0F));
        p_body.addChild("wing_l", ModelPartBuilder.create().uv(0, 37).cuboid(0F, 0F, -9F, 26.0F, 0.0F, 18.0F), ModelTransform.of(4F, -4.5F, -3F, 0F, 0F, 0F));
        p_body.addChild("hind_l", ModelPartBuilder.create().uv(0, 55).cuboid(0F, 0F, -5F, 18.0F, 0.0F, 17.0F), ModelTransform.of(4F, -4F, 2.5F, 0F, 0F, 0F));
        ModelPartData p_leg0_l = p_body.addChild("leg0_l", ModelPartBuilder.create().uv(110, 17).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(3.5F, 3F, -4.5F, -0.453786F, 0F, -0.593412F));
        p_leg0_l.addChild("shin0_l", ModelPartBuilder.create().uv(110, 17).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(0F, 4.5F, 0.04F, 0F, 0F, 0.872665F));
        ModelPartData p_leg1_l = p_body.addChild("leg1_l", ModelPartBuilder.create().uv(110, 17).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(3.5F, 3F, -1F, 0F, 0F, -0.698132F));
        p_leg1_l.addChild("shin1_l", ModelPartBuilder.create().uv(110, 17).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(0F, 4.5F, 0.04F, 0F, 0F, 0.977384F));
        ModelPartData p_leg2_l = p_body.addChild("leg2_l", ModelPartBuilder.create().uv(110, 17).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(3.5F, 3F, 2.5F, 0.488692F, 0F, -0.593412F));
        p_leg2_l.addChild("shin2_l", ModelPartBuilder.create().uv(110, 17).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(0F, 4.5F, 0.04F, 0F, 0F, 0.872665F));
        p_body.addChild("wing_r", ModelPartBuilder.create().uv(0, 37).mirrored().cuboid(-26F, 0F, -9F, 26.0F, 0.0F, 18.0F).mirrored(false), ModelTransform.of(-4F, -4.5F, -3F, 0F, 0F, 0F));
        p_body.addChild("hind_r", ModelPartBuilder.create().uv(0, 55).mirrored().cuboid(-18F, 0F, -5F, 18.0F, 0.0F, 17.0F).mirrored(false), ModelTransform.of(-4F, -4F, 2.5F, 0F, 0F, 0F));
        ModelPartData p_leg0_r = p_body.addChild("leg0_r", ModelPartBuilder.create().uv(110, 17).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(-3.5F, 3F, -4.5F, -0.453786F, 0F, 0.593412F));
        p_leg0_r.addChild("shin0_r", ModelPartBuilder.create().uv(110, 17).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(0F, 4.5F, 0.04F, 0F, 0F, -0.872665F));
        ModelPartData p_leg1_r = p_body.addChild("leg1_r", ModelPartBuilder.create().uv(110, 17).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(-3.5F, 3F, -1F, 0F, 0F, 0.698132F));
        p_leg1_r.addChild("shin1_r", ModelPartBuilder.create().uv(110, 17).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(0F, 4.5F, 0.04F, 0F, 0F, -0.977384F));
        ModelPartData p_leg2_r = p_body.addChild("leg2_r", ModelPartBuilder.create().uv(110, 17).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(-3.5F, 3F, 2.5F, 0.488692F, 0F, 0.593412F));
        p_leg2_r.addChild("shin2_r", ModelPartBuilder.create().uv(110, 17).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(0F, 4.5F, 0.04F, 0F, 0F, -0.872665F));
        return TexturedModelData.of(data, 128, 128);
    }

    static TexturedModelData hamster() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-10F, -11F, -12F, 20.0F, 21.0F, 25.0F).uv(0, 46).cuboid(-8F, -13F, -10F, 16.0F, 2.0F, 21.0F).uv(0, 69).cuboid(-11F, -8F, 0F, 22.0F, 17.0F, 12.0F), ModelTransform.of(0F, 10F, 2F, 0F, 0F, 0F));
        p_body.addChild("stub", ModelPartBuilder.create().uv(90, 0).cuboid(-1.5F, -1.5F, -0.5F, 3.0F, 3.0F, 3.0F), ModelTransform.of(0F, 1F, 13F, 0.418879F, 0F, 0F));
        ModelPartData p_head = p_body.addChild("head", ModelPartBuilder.create().uv(74, 46).cuboid(-8F, -7F, -9F, 16.0F, 13.0F, 11.0F).uv(68, 70).cuboid(-6F, -8F, -7F, 12.0F, 1.0F, 8.0F).uv(102, 0).cuboid(-4F, 0F, -12F, 8.0F, 6.0F, 3.0F).uv(90, 6).cuboid(-1F, -0.5F, -12.5F, 2.0F, 2.0F, 1.0F), ModelTransform.of(0F, -4F, -11F, 0F, 0F, 0F));
        p_head.addChild("teeth", ModelPartBuilder.create().uv(96, 6).cuboid(-1F, 0F, -0.5F, 2.0F, 3.0F, 1.0F), ModelTransform.of(0F, 5F, -11.6F, 0F, 0F, 0F));
        p_head.addChild("cheek_l", ModelPartBuilder.create().uv(102, 9).cuboid(-3F, -3F, -3.5F, 6.0F, 7.0F, 7.0F), ModelTransform.of(6.5F, 3F, -5F, 0F, 0F, 0F));
        p_head.addChild("hairs_l", ModelPartBuilder.create().uv(90, 23).cuboid(0F, -2F, 0F, 7.0F, 5.0F, 0.0F), ModelTransform.of(4F, 2F, -11F, 0F, 0.418879F, 0F));
        p_head.addChild("ear_l", ModelPartBuilder.create().uv(90, 10).cuboid(-2.5F, -5F, -0.5F, 5.0F, 6.0F, 1.0F), ModelTransform.of(5.5F, -7F, -2F, -0.139626F, 0.20944F, 0.349066F));
        p_body.addChild("arm_l", ModelPartBuilder.create().uv(104, 23).cuboid(-2F, -2F, -2.5F, 4.0F, 9.0F, 5.0F), ModelTransform.of(6.5F, 7F, -9F, 0F, 0F, 0F));
        p_body.addChild("leg_l", ModelPartBuilder.create().uv(68, 79).cuboid(-3F, -5F, -5F, 6.0F, 11.0F, 9.0F).uv(98, 79).cuboid(-2.5F, 5F, -7F, 5.0F, 3.0F, 9.0F), ModelTransform.of(8.5F, 6F, 7F, 0F, 0F, 0F));
        p_head.addChild("cheek_r", ModelPartBuilder.create().uv(102, 9).mirrored().cuboid(-3F, -3F, -3.5F, 6.0F, 7.0F, 7.0F).mirrored(false), ModelTransform.of(-6.5F, 3F, -5F, 0F, 0F, 0F));
        p_head.addChild("hairs_r", ModelPartBuilder.create().uv(90, 23).mirrored().cuboid(-7F, -2F, 0F, 7.0F, 5.0F, 0.0F).mirrored(false), ModelTransform.of(-4F, 2F, -11F, 0F, -0.418879F, 0F));
        p_head.addChild("ear_r", ModelPartBuilder.create().uv(90, 10).mirrored().cuboid(-2.5F, -5F, -0.5F, 5.0F, 6.0F, 1.0F).mirrored(false), ModelTransform.of(-5.5F, -7F, -2F, -0.139626F, -0.20944F, -0.349066F));
        p_body.addChild("arm_r", ModelPartBuilder.create().uv(104, 23).mirrored().cuboid(-2F, -2F, -2.5F, 4.0F, 9.0F, 5.0F).mirrored(false), ModelTransform.of(-6.5F, 7F, -9F, 0F, 0F, 0F));
        p_body.addChild("leg_r", ModelPartBuilder.create().uv(68, 79).mirrored().cuboid(-3F, -5F, -5F, 6.0F, 11.0F, 9.0F).mirrored(false).uv(98, 79).mirrored().cuboid(-2.5F, 5F, -7F, 5.0F, 3.0F, 9.0F).mirrored(false), ModelTransform.of(-8.5F, 6F, 7F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 128, 128);
    }

    static TexturedModelData sitter() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_hips = root.addChild("hips", ModelPartBuilder.create(), ModelTransform.of(0F, -2F, 0F, 0F, 0F, 0F));
        p_hips.addChild("trousers", ModelPartBuilder.create().uv(0, 0).cuboid(-5F, -2F, -3F, 10.0F, 5.0F, 6.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_leg_l = p_hips.addChild("leg_l", ModelPartBuilder.create().uv(32, 0).cuboid(-2.5F, 0F, -2.5F, 5.0F, 13.0F, 5.0F), ModelTransform.of(2.5F, 2F, 0F, 0F, 0F, -0.0523599F));
        p_leg_l.addChild("shin_l", ModelPartBuilder.create().uv(52, 0).cuboid(-2F, 0F, -2F, 4.0F, 11.0F, 4.0F).uv(68, 0).cuboid(-2.5F, 10F, -2.5F, 5.0F, 2.0F, 5.0F), ModelTransform.of(0F, 12F, 0F, 0.0698132F, 0F, 0.0349066F));
        ModelPartData p_leg_r = p_hips.addChild("leg_r", ModelPartBuilder.create().uv(32, 0).mirrored().cuboid(-2.5F, 0F, -2.5F, 5.0F, 13.0F, 5.0F).mirrored(false), ModelTransform.of(-2.5F, 2F, 0F, 0F, 0F, 0.0523599F));
        p_leg_r.addChild("shin_r", ModelPartBuilder.create().uv(52, 0).mirrored().cuboid(-2F, 0F, -2F, 4.0F, 11.0F, 4.0F).mirrored(false).uv(68, 0).mirrored().cuboid(-2.5F, 10F, -2.5F, 5.0F, 2.0F, 5.0F).mirrored(false), ModelTransform.of(0F, 12F, 0F, 0.0698132F, 0F, -0.0349066F));
        ModelPartData p_belt = p_hips.addChild("belt", ModelPartBuilder.create().uv(88, 0).cuboid(-5F, -1F, -3F, 10.0F, 2.0F, 6.0F, new Dilation(0.25F)).uv(120, 0).cuboid(-1.5F, -1.5F, -4F, 3.0F, 3.0F, 1.0F), ModelTransform.of(0F, -2F, 0F, 0F, 0F, 0.0698132F));
        p_belt.addChild("strap_end", ModelPartBuilder.create().uv(120, 4).cuboid(-0.5F, 0F, -0.5F, 1.0F, 8.0F, 1.0F), ModelTransform.of(2.5F, 0F, -3.5F, -0.174533F, 0F, -0.314159F));
        ModelPartData p_spine = p_hips.addChild("spine", ModelPartBuilder.create().uv(124, 4).cuboid(-0.5F, -19F, -0.5F, 1.0F, 20.0F, 1.0F), ModelTransform.of(0F, -2F, 0.5F, 0.174533F, 0F, 0F));
        ModelPartData p_rib0 = p_spine.addChild("rib0", ModelPartBuilder.create(), ModelTransform.of(0F, -16F, 0F, 0F, 0.10472F, 0F));
        p_rib0.addChild("rib0_l", ModelPartBuilder.create().uv(68, 7).cuboid(0F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0.314159F));
        p_rib0.addChild("rib0_r", ModelPartBuilder.create().uv(68, 7).mirrored().cuboid(-5F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, -0.314159F));
        ModelPartData p_rib1 = p_spine.addChild("rib1", ModelPartBuilder.create(), ModelTransform.of(0F, -13F, 0F, 0F, -0.122173F, 0F));
        p_rib1.addChild("rib1_l", ModelPartBuilder.create().uv(80, 8).cuboid(0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0.314159F));
        p_rib1.addChild("rib1_r", ModelPartBuilder.create().uv(80, 8).mirrored().cuboid(-4F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, -0.314159F));
        ModelPartData p_rib2 = p_spine.addChild("rib2", ModelPartBuilder.create(), ModelTransform.of(0F, -10F, 0F, 0F, 0.0872665F, 0F));
        p_rib2.addChild("rib2_l", ModelPartBuilder.create().uv(90, 8).cuboid(0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0.314159F));
        p_rib2.addChild("rib2_r", ModelPartBuilder.create().uv(90, 8).mirrored().cuboid(-4F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, -0.314159F));
        ModelPartData p_rib3 = p_spine.addChild("rib3", ModelPartBuilder.create(), ModelTransform.of(0F, -7F, 0F, 0F, -0.0698132F, 0F));
        p_rib3.addChild("rib3_l", ModelPartBuilder.create().uv(100, 8).cuboid(0F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0.314159F));
        p_rib3.addChild("rib3_r", ModelPartBuilder.create().uv(100, 8).mirrored().cuboid(-3F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, -0.314159F));
        p_spine.addChild("hook", ModelPartBuilder.create().uv(108, 8).cuboid(-0.5F, -5F, -0.5F, 1.0F, 5.0F, 1.0F).uv(112, 8).cuboid(-0.5F, -6F, -2.5F, 1.0F, 1.0F, 3.0F).uv(68, 9).cuboid(-0.5F, -5F, -2.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(0F, -18F, 0F, -0.10472F, 0F, 0F));
        ModelPartData p_shirt = p_spine.addChild("shirt", ModelPartBuilder.create().uv(72, 10).cuboid(-4F, -17F, -3F, 8.0F, 18.0F, 5.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_shirt.addChild("tails", ModelPartBuilder.create().uv(0, 11).cuboid(-4.5F, 0F, -3F, 9.0F, 3.0F, 5.0F), ModelTransform.of(0F, 1F, 0F, 0F, 0F, 0F));
        p_spine.addChild("jumper", ModelPartBuilder.create().uv(28, 18).cuboid(-5F, -18F, -3.5F, 10.0F, 16.0F, 6.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_arm_l = p_spine.addChild("arm_l", ModelPartBuilder.create().uv(98, 14).cuboid(-2F, -1F, -2F, 4.0F, 13.0F, 4.0F), ModelTransform.of(6F, -17F, 0F, 0F, 0F, -0.15708F));
        ModelPartData p_fore_l = p_arm_l.addChild("fore_l", ModelPartBuilder.create().uv(60, 15).cuboid(-1.5F, 0F, -1.5F, 3.0F, 11.0F, 3.0F).uv(0, 19).cuboid(-2F, 10F, -2F, 4.0F, 2.0F, 4.0F), ModelTransform.of(0F, 11F, 0F, -0.244346F, 0F, 0.0872665F));
        ModelPartData p_hand_l = p_fore_l.addChild("hand_l", ModelPartBuilder.create().uv(16, 19).cuboid(-1.5F, 0F, -1.5F, 3.0F, 2.0F, 3.0F), ModelTransform.of(0F, 12F, 0F, -0.139626F, 0F, 0F));
        ModelPartData p_claw0_l = p_hand_l.addChild("claw0_l", ModelPartBuilder.create().uv(28, 11).cuboid(-0.5F, 0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(1.4F, 1.6F, -0.7F, -0.279253F, 0F, -0.261799F));
        p_claw0_l.addChild("bent0_l", ModelPartBuilder.create().uv(98, 10).cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(0F, 3.5F, 0F, 0.663225F, 0F, 0F));
        ModelPartData p_claw1_l = p_hand_l.addChild("claw1_l", ModelPartBuilder.create().uv(28, 11).cuboid(-0.5F, 0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(0F, 1.6F, -1.2F, -0.418879F, 0F, 0F));
        p_claw1_l.addChild("bent1_l", ModelPartBuilder.create().uv(98, 10).cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(0F, 3.5F, 0F, 0.663225F, 0F, 0F));
        ModelPartData p_claw2_l = p_hand_l.addChild("claw2_l", ModelPartBuilder.create().uv(28, 11).cuboid(-0.5F, 0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(-1.4F, 1.6F, -0.7F, -0.279253F, 0F, 0.261799F));
        p_claw2_l.addChild("bent2_l", ModelPartBuilder.create().uv(98, 10).cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(0F, 3.5F, 0F, 0.663225F, 0F, 0F));
        ModelPartData p_claw3_l = p_hand_l.addChild("claw3_l", ModelPartBuilder.create().uv(28, 11).cuboid(-0.5F, 0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(0.3F, 1.6F, 1.2F, 0.488692F, 0F, 0F));
        p_claw3_l.addChild("bent3_l", ModelPartBuilder.create().uv(98, 10).cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(0F, 3.5F, 0F, -0.767945F, 0F, 0F));
        ModelPartData p_arm_r = p_spine.addChild("arm_r", ModelPartBuilder.create().uv(98, 14).mirrored().cuboid(-2F, -1F, -2F, 4.0F, 13.0F, 4.0F).mirrored(false), ModelTransform.of(-6F, -17F, 0F, 0F, 0F, 0.15708F));
        ModelPartData p_fore_r = p_arm_r.addChild("fore_r", ModelPartBuilder.create().uv(60, 15).mirrored().cuboid(-1.5F, 0F, -1.5F, 3.0F, 11.0F, 3.0F).mirrored(false).uv(0, 19).mirrored().cuboid(-2F, 10F, -2F, 4.0F, 2.0F, 4.0F).mirrored(false), ModelTransform.of(0F, 11F, 0F, -0.244346F, 0F, -0.0872665F));
        ModelPartData p_hand_r = p_fore_r.addChild("hand_r", ModelPartBuilder.create().uv(16, 19).mirrored().cuboid(-1.5F, 0F, -1.5F, 3.0F, 2.0F, 3.0F).mirrored(false), ModelTransform.of(0F, 12F, 0F, -0.139626F, 0F, 0F));
        ModelPartData p_claw0_r = p_hand_r.addChild("claw0_r", ModelPartBuilder.create().uv(28, 11).cuboid(-0.5F, 0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(-1.4F, 1.6F, -0.7F, -0.279253F, 0F, 0.261799F));
        p_claw0_r.addChild("bent0_r", ModelPartBuilder.create().uv(98, 10).cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(0F, 3.5F, 0F, 0.663225F, 0F, 0F));
        ModelPartData p_claw1_r = p_hand_r.addChild("claw1_r", ModelPartBuilder.create().uv(28, 11).cuboid(-0.5F, 0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(0F, 1.6F, -1.2F, -0.418879F, 0F, 0F));
        p_claw1_r.addChild("bent1_r", ModelPartBuilder.create().uv(98, 10).cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(0F, 3.5F, 0F, 0.663225F, 0F, 0F));
        ModelPartData p_claw2_r = p_hand_r.addChild("claw2_r", ModelPartBuilder.create().uv(28, 11).cuboid(-0.5F, 0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(1.4F, 1.6F, -0.7F, -0.279253F, 0F, -0.261799F));
        p_claw2_r.addChild("bent2_r", ModelPartBuilder.create().uv(98, 10).cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(0F, 3.5F, 0F, 0.663225F, 0F, 0F));
        ModelPartData p_claw3_r = p_hand_r.addChild("claw3_r", ModelPartBuilder.create().uv(28, 11).cuboid(-0.5F, 0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(-0.3F, 1.6F, 1.2F, 0.488692F, 0F, 0F));
        p_claw3_r.addChild("bent3_r", ModelPartBuilder.create().uv(98, 10).cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(0F, 3.5F, 0F, -0.767945F, 0F, 0F));
        ModelPartData p_robe = p_spine.addChild("robe", ModelPartBuilder.create().uv(60, 33).cuboid(-7F, -19F, 2F, 14.0F, 18.0F, 2.0F).uv(0, 25).cuboid(-5F, -22F, 1.5F, 10.0F, 3.0F, 2.0F).uv(0, 30).cuboid(5F, -19F, -4F, 2.0F, 18.0F, 6.0F).uv(16, 40).cuboid(2F, -20F, -4.2F, 6.0F, 2.0F, 8.0F).uv(114, 12).cuboid(3F, -19F, -4.5F, 2.0F, 18.0F, 1.0F).uv(0, 30).mirrored().cuboid(-7F, -19F, -4F, 2.0F, 18.0F, 6.0F).mirrored(false).uv(16, 40).mirrored().cuboid(-8F, -20F, -4.2F, 6.0F, 2.0F, 8.0F).mirrored(false).uv(114, 12).mirrored().cuboid(-5F, -19F, -4.5F, 2.0F, 18.0F, 1.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_robe.addChild("skirt", ModelPartBuilder.create().uv(92, 33).cuboid(-7F, 0F, -0.5F, 14.0F, 18.0F, 2.0F), ModelTransform.of(0F, -2F, 2.5F, 0.0523599F, 0F, 0F));
        p_robe.addChild("flap_l", ModelPartBuilder.create().uv(44, 40).cuboid(-1F, 0F, -3.5F, 2.0F, 18.0F, 6.0F), ModelTransform.of(6F, -2F, -0.5F, 0F, 0F, -0.0698132F));
        p_arm_l.addChild("cape_l", ModelPartBuilder.create().uv(16, 50).cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 9.0F, 5.0F).uv(60, 53).cuboid(-2.5F, 7F, -2.5F, 5.0F, 2.0F, 5.0F, new Dilation(0.25F)), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_robe.addChild("flap_r", ModelPartBuilder.create().uv(44, 40).mirrored().cuboid(-1F, 0F, -3.5F, 2.0F, 18.0F, 6.0F).mirrored(false), ModelTransform.of(-6F, -2F, -0.5F, 0F, 0F, 0.0698132F));
        p_arm_r.addChild("cape_r", ModelPartBuilder.create().uv(16, 50).mirrored().cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 9.0F, 5.0F).mirrored(false).uv(60, 53).mirrored().cuboid(-2.5F, 7F, -2.5F, 5.0F, 2.0F, 5.0F, new Dilation(0.25F)).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_scarf = p_spine.addChild("scarf", ModelPartBuilder.create().uv(80, 53).cuboid(-4F, -3F, -4F, 8.0F, 3.0F, 8.0F), ModelTransform.of(0F, -18F, 0F, 0.10472F, 0F, 0F));
        p_scarf.addChild("wrap2", ModelPartBuilder.create().uv(0, 64).cuboid(-3.5F, -2F, -3.5F, 7.0F, 2.0F, 7.0F), ModelTransform.of(0F, -3F, 0F, -0.10472F, 0.244346F, 0.0698132F));
        ModelPartData p_end0_ls = p_scarf.addChild("end0_ls", ModelPartBuilder.create().uv(120, 25).cuboid(-1.5F, 0F, -1F, 3.0F, 6.0F, 1.0F), ModelTransform.of(2.5F, -1F, -4F, -0.10472F, 0F, -0.10472F));
        ModelPartData p_end1_ls = p_end0_ls.addChild("end1_ls", ModelPartBuilder.create().uv(16, 30).cuboid(-1.5F, 0F, -1F, 3.0F, 6.0F, 1.0F), ModelTransform.of(0F, 6F, 0F, 0.0698132F, 0F, 0.0698132F));
        p_end1_ls.addChild("end2_ls", ModelPartBuilder.create().uv(36, 50).cuboid(-1.5F, 0F, -1F, 3.0F, 5.0F, 1.0F), ModelTransform.of(0F, 6F, 0F, 0.0698132F, 0F, 0.0523599F));
        ModelPartData p_end0_rs = p_scarf.addChild("end0_rs", ModelPartBuilder.create().uv(112, 53).cuboid(-1.5F, 0F, -1F, 3.0F, 5.0F, 1.0F), ModelTransform.of(-1.5F, -1F, -4F, -0.10472F, 0F, 0.10472F));
        ModelPartData p_end1_rs = p_end0_rs.addChild("end1_rs", ModelPartBuilder.create().uv(120, 53).cuboid(-1.5F, 0F, -1F, 3.0F, 5.0F, 1.0F), ModelTransform.of(0F, 5F, 0F, 0.0698132F, 0F, -0.0698132F));
        p_end1_rs.addChild("end2_rs", ModelPartBuilder.create().uv(0, 54).cuboid(-1.5F, 0F, -1F, 3.0F, 5.0F, 1.0F), ModelTransform.of(0F, 5F, 0F, 0.0698132F, 0F, -0.0523599F));
        ModelPartData p_head = p_spine.addChild("head", ModelPartBuilder.create().uv(28, 64).cuboid(-4.5F, -8F, -4F, 9.0F, 8.0F, 7.0F).uv(60, 60).cuboid(-4.5F, -3F, -4.3F, 9.0F, 3.0F, 0.0F), ModelTransform.of(0F, -22F, -1F, -0.0698132F, 0F, 0F));
        p_head.addChild("jaw", ModelPartBuilder.create().uv(60, 64).cuboid(-4.5F, 0F, -6.5F, 9.0F, 2.0F, 7.0F).uv(98, 31).cuboid(-4.5F, -2F, -6.5F, 9.0F, 2.0F, 0.0F), ModelTransform.of(0F, 0F, 2F, 0.10472F, 0F, 0F));
        p_head.addChild("hat", ModelPartBuilder.create().uv(60, 73).cuboid(-7F, -1F, -7F, 14.0F, 1.0F, 13.0F).uv(0, 79).cuboid(-4F, -6F, -4F, 8.0F, 5.0F, 7.0F, new Dilation(0.3F)).uv(92, 64).cuboid(-3F, -7F, -3F, 6.0F, 1.0F, 5.0F, new Dilation(0.3F)), ModelTransform.of(0F, -7F, 0F, -0.0872665F, 0F, 0.122173F));
        return TexturedModelData.of(data, 128, 128);
    }

    static TexturedModelData hand() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_palm = root.addChild("palm", ModelPartBuilder.create().uv(0, 0).cuboid(-15F, -7F, -32F, 30.0F, 11.0F, 32.0F).uv(124, 0).cuboid(-13F, 3F, -14F, 26.0F, 4.0F, 14.0F).uv(124, 18).cuboid(-14F, -9F, -31F, 28.0F, 4.0F, 8.0F), ModelTransform.of(0F, 18F, 0F, 0F, 0F, 0F));
        ModelPartData p_cuff = p_palm.addChild("cuff", ModelPartBuilder.create().uv(124, 30).cuboid(-14F, -8F, 0F, 28.0F, 14.0F, 12.0F, new Dilation(0.4F)).uv(0, 43).cuboid(-16F, -10F, 9F, 32.0F, 18.0F, 5.0F), ModelTransform.of(0F, -1F, 0F, 0F, 0F, 0F));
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
        p_arm.addChild("hair_t", ModelPartBuilder.create().uv(124, 124).cuboid(-10F, 0F, -15F, 20.0F, 0.0F, 15.0F), ModelTransform.of(0F, -9F, 16F, -0.226893F, 0F, 0F));
        p_arm.addChild("hair_b", ModelPartBuilder.create().uv(124, 124).cuboid(-10F, 0F, -15F, 20.0F, 0.0F, 15.0F), ModelTransform.of(0F, 9F, 16F, -0.226893F, 0F, 3.14159F));
        p_arm.addChild("hair_l", ModelPartBuilder.create().uv(0, 121).cuboid(0F, -9F, -15F, 0.0F, 18.0F, 15.0F), ModelTransform.of(10F, 0F, 16F, 0F, -0.226893F, 0F));
        p_arm.addChild("hair_r", ModelPartBuilder.create().uv(0, 121).cuboid(0F, -9F, -15F, 0.0F, 18.0F, 15.0F), ModelTransform.of(-10F, 0F, 16F, 0F, -0.226893F, 3.14159F));
        p_cuff.addChild("fringe_t", ModelPartBuilder.create().uv(124, 139).cuboid(-15.5F, 0F, -12F, 31.0F, 0.0F, 12.0F), ModelTransform.of(0F, -9.5F, 14F, -0.20944F, 0F, 0F));
        p_cuff.addChild("fringe_b", ModelPartBuilder.create().uv(124, 139).cuboid(-15.5F, 0F, -12F, 31.0F, 0.0F, 12.0F), ModelTransform.of(0F, 7.5F, 14F, -0.20944F, 0F, 3.14159F));
        p_cuff.addChild("fringe_l", ModelPartBuilder.create().uv(210, 126).cuboid(0F, -8.5F, -12F, 0.0F, 17.0F, 12.0F), ModelTransform.of(15.5F, -1F, 14F, 0F, -0.20944F, 0F));
        p_cuff.addChild("fringe_r", ModelPartBuilder.create().uv(210, 126).cuboid(0F, -8.5F, -12F, 0.0F, 17.0F, 12.0F), ModelTransform.of(-15.5F, -1F, 14F, 0F, -0.20944F, 3.14159F));
        return TexturedModelData.of(data, 256, 192);
    }

    static TexturedModelData heron() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-9F, -10F, -12F, 18.0F, 16.0F, 28.0F).uv(92, 0).cuboid(-7F, -8F, -16F, 14.0F, 13.0F, 4.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_body.addChild("bib", ModelPartBuilder.create().uv(92, 17).cuboid(-6F, 0F, 0F, 12.0F, 11.0F, 0.0F), ModelTransform.of(0F, 2F, -16F, -0.122173F, 0F, 0F));
        p_body.addChild("bib_l", ModelPartBuilder.create().uv(116, 17).cuboid(-3F, 0F, 0F, 6.0F, 10.0F, 0.0F), ModelTransform.of(7F, 0F, -14F, -0.139626F, -1.22173F, 0F));
        p_body.addChild("bib_r", ModelPartBuilder.create().uv(116, 17).mirrored().cuboid(-3F, 0F, 0F, 6.0F, 10.0F, 0.0F).mirrored(false), ModelTransform.of(-7F, 0F, -14F, -0.139626F, 1.22173F, 0F));
        p_body.addChild("rump", ModelPartBuilder.create().uv(0, 44).cuboid(-5F, 0F, -2F, 10.0F, 2.0F, 14.0F), ModelTransform.of(0F, -3F, 16F, -0.314159F, 0F, 0F));
        p_body.addChild("wing_l", ModelPartBuilder.create().uv(48, 44).cuboid(0F, 0F, 0F, 2.0F, 12.0F, 24.0F).uv(0, 60).cuboid(0.5F, 4F, 20F, 1.0F, 7.0F, 15.0F), ModelTransform.of(9F, -9F, -8F, -0.122173F, 0F, -0.0872665F));
        p_body.addChild("leg_l", ModelPartBuilder.create().uv(100, 28).cuboid(-2.5F, -2F, -2.5F, 5.0F, 12.0F, 5.0F).uv(120, 27).cuboid(-1F, 10F, -1F, 2.0F, 38.0F, 2.0F).uv(100, 45).cuboid(-2F, 46F, -2F, 4.0F, 4.0F, 4.0F), ModelTransform.of(4.5F, 6F, -1F, 0F, 0F, 0F));
        p_body.addChild("wing_r", ModelPartBuilder.create().uv(48, 44).mirrored().cuboid(-2F, 0F, 0F, 2.0F, 12.0F, 24.0F).mirrored(false).uv(0, 60).mirrored().cuboid(-1.5F, 4F, 20F, 1.0F, 7.0F, 15.0F).mirrored(false), ModelTransform.of(-9F, -9F, -8F, -0.122173F, 0F, 0.0872665F));
        p_body.addChild("leg_r", ModelPartBuilder.create().uv(100, 28).mirrored().cuboid(-2.5F, -2F, -2.5F, 5.0F, 12.0F, 5.0F).mirrored(false).uv(120, 27).mirrored().cuboid(-1F, 10F, -1F, 2.0F, 38.0F, 2.0F).mirrored(false).uv(100, 45).mirrored().cuboid(-2F, 46F, -2F, 4.0F, 4.0F, 4.0F).mirrored(false), ModelTransform.of(-4.5F, 6F, -1F, 0F, 0F, 0F));
        root.addChild("cane", ModelPartBuilder.create().uv(100, 53).cuboid(-1F, 0F, -1F, 2.0F, 46.0F, 2.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("neck0", ModelPartBuilder.create().uv(32, 80).cuboid(-4F, -4F, -16F, 8.0F, 8.0F, 16.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("neck1", ModelPartBuilder.create().uv(80, 101).cuboid(-4F, -4F, -16F, 8.0F, 8.0F, 16.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("neck2", ModelPartBuilder.create().uv(0, 104).cuboid(-3.5F, -3.5F, -16F, 7.0F, 7.0F, 16.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("neck3", ModelPartBuilder.create().uv(46, 125).cuboid(-3.5F, -3.5F, -16F, 7.0F, 7.0F, 16.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("neck4", ModelPartBuilder.create().uv(0, 127).cuboid(-3F, -3F, -16F, 6.0F, 6.0F, 16.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("neck5", ModelPartBuilder.create().uv(44, 148).cuboid(-3F, -3F, -16F, 6.0F, 6.0F, 16.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("neck6", ModelPartBuilder.create().uv(0, 149).cuboid(-3F, -3F, -16F, 6.0F, 6.0F, 16.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("neck7", ModelPartBuilder.create().uv(44, 170).cuboid(-2.5F, -2.5F, -16F, 5.0F, 5.0F, 16.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("neck8", ModelPartBuilder.create().uv(86, 170).cuboid(-2.5F, -2.5F, -16F, 5.0F, 5.0F, 16.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("neck9", ModelPartBuilder.create().uv(0, 171).cuboid(-2.5F, -2.5F, -16F, 5.0F, 5.0F, 16.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(88, 148).cuboid(-4F, -4F, -7F, 8.0F, 7.0F, 12.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_head.addChild("crest", ModelPartBuilder.create().uv(108, 67).cuboid(-1.5F, 0F, 0F, 3.0F, 1.0F, 6.0F).uv(32, 60).cuboid(-0.5F, 0F, 6F, 1.0F, 1.0F, 6.0F), ModelTransform.of(0F, -4F, 4F, -0.244346F, 0F, 0F));
        p_head.addChild("crest2", ModelPartBuilder.create().uv(108, 74).cuboid(-0.5F, 0F, 0F, 1.0F, 1.0F, 9.0F), ModelTransform.of(0F, -3F, 4.5F, -0.558505F, 0F, 0F));
        p_head.addChild("lids", ModelPartBuilder.create().uv(0, 82).cuboid(-4F, -3F, -4F, 8.0F, 3.0F, 3.0F, new Dilation(0.12F)), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_head.addChild("beak_u", ModelPartBuilder.create().uv(0, 88).cuboid(-2F, -2F, -7F, 4.0F, 2.0F, 7.0F).uv(46, 104).cuboid(-1F, -1F, -18F, 2.0F, 1.0F, 11.0F), ModelTransform.of(0F, 0F, -7F, 0F, 0F, 0F));
        p_head.addChild("beak_d", ModelPartBuilder.create().uv(46, 116).cuboid(-2F, 0F, -7F, 4.0F, 1.0F, 7.0F).uv(92, 125).cuboid(-1F, 0F, -17F, 2.0F, 1.0F, 10.0F), ModelTransform.of(0F, 0F, -7F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 128, 192);
    }

    static TexturedModelData lug() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_coat = root.addChild("coat", ModelPartBuilder.create().uv(0, 0).cuboid(-10F, 7F, -7F, 20.0F, 14.0F, 14.0F).uv(68, 0).cuboid(-9F, -13F, -6F, 18.0F, 21.0F, 12.0F).uv(0, 28).cuboid(-10F, -14F, -7F, 20.0F, 5.0F, 14.0F).uv(68, 33).cuboid(2F, -9F, -7F, 5.0F, 9.0F, 1.0F).uv(68, 33).mirrored().cuboid(-7F, -9F, -7F, 5.0F, 9.0F, 1.0F).mirrored(false).uv(80, 33).cuboid(4F, 12F, -8F, 5.0F, 2.0F, 1.0F).uv(80, 33).mirrored().cuboid(-9F, 12F, -8F, 5.0F, 2.0F, 1.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_coat.addChild("hem_f", ModelPartBuilder.create().uv(80, 36).cuboid(-10F, 0F, -0.02F, 20.0F, 9.0F, 0.0F, FORE).cuboid(-10F, 0F, 0.02F, 20.0F, 9.0F, 0.0F, HIND), ModelTransform.of(0F, 15F, -7F, -0.122173F, 0F, 0F));
        p_coat.addChild("hem_l", ModelPartBuilder.create().uv(68, 45).cuboid(-7F, 0F, -0.02F, 14.0F, 9.0F, 0.0F, FORE).cuboid(-7F, 0F, 0.02F, 14.0F, 9.0F, 0.0F, HIND), ModelTransform.of(10F, 15F, 0F, -0.122173F, -1.5708F, 0F));
        p_coat.addChild("hem_b", ModelPartBuilder.create().uv(80, 36).cuboid(-10F, 0F, -0.02F, 20.0F, 9.0F, 0.0F, FORE).cuboid(-10F, 0F, 0.02F, 20.0F, 9.0F, 0.0F, HIND), ModelTransform.of(0F, 15F, 7F, -0.122173F, 3.14159F, 0F));
        p_coat.addChild("hem_r", ModelPartBuilder.create().uv(68, 45).cuboid(-7F, 0F, -0.02F, 14.0F, 9.0F, 0.0F, FORE).cuboid(-7F, 0F, 0.02F, 14.0F, 9.0F, 0.0F, HIND), ModelTransform.of(-10F, 15F, 0F, -0.122173F, 1.5708F, 0F));
        p_coat.addChild("hem_fl", ModelPartBuilder.create().uv(96, 45).cuboid(-4.5F, 0F, -0.02F, 9.0F, 9.0F, 0.0F, FORE).cuboid(-4.5F, 0F, 0.02F, 9.0F, 9.0F, 0.0F, HIND), ModelTransform.of(9F, 15F, -6F, -0.174533F, -0.785398F, 0F));
        p_coat.addChild("hem_fr", ModelPartBuilder.create().uv(96, 45).cuboid(-4.5F, 0F, -0.02F, 9.0F, 9.0F, 0.0F, FORE).cuboid(-4.5F, 0F, 0.02F, 9.0F, 9.0F, 0.0F, HIND), ModelTransform.of(-9F, 15F, -6F, -0.174533F, 0.785398F, 0F));
        p_coat.addChild("hem_bl", ModelPartBuilder.create().uv(96, 45).cuboid(-4.5F, 0F, -0.02F, 9.0F, 9.0F, 0.0F, FORE).cuboid(-4.5F, 0F, 0.02F, 9.0F, 9.0F, 0.0F, HIND), ModelTransform.of(9F, 15F, 6F, -0.174533F, -2.35619F, 0F));
        p_coat.addChild("hem_br", ModelPartBuilder.create().uv(96, 45).cuboid(-4.5F, 0F, -0.02F, 9.0F, 9.0F, 0.0F, FORE).cuboid(-4.5F, 0F, 0.02F, 9.0F, 9.0F, 0.0F, HIND), ModelTransform.of(-9F, 15F, 6F, -0.174533F, 2.35619F, 0F));
        root.addChild("boot_l", ModelPartBuilder.create().uv(0, 47).cuboid(-2.5F, -5F, -9F, 5.0F, 5.0F, 12.0F), ModelTransform.of(4.5F, 24F, 0F, 0F, 0F, 0F));
        ModelPartData p_arm_l = p_coat.addChild("arm_l", ModelPartBuilder.create().uv(34, 47).cuboid(-3.5F, -1F, -3.5F, 7.0F, 21.0F, 7.0F).uv(62, 54).cuboid(-4F, 18F, -4F, 8.0F, 5.0F, 8.0F), ModelTransform.of(10.5F, -12F, 0F, 0F, 0F, 0F));
        ModelPartData p_hand_l = p_arm_l.addChild("hand_l", ModelPartBuilder.create().uv(94, 54).cuboid(-3.5F, 0F, -2F, 7.0F, 6.0F, 4.0F), ModelTransform.of(0F, 22F, 0F, -0.279253F, 0F, 0F));
        ModelPartData p_f0_l = p_hand_l.addChild("f0_l", ModelPartBuilder.create().uv(120, 33).cuboid(-0.5F, 0F, -1F, 1.0F, 5.0F, 2.0F), ModelTransform.of(-3F, 5F, -0.5F, -0.174533F, 0F, 0.15708F));
        p_f0_l.addChild("f0_lb", ModelPartBuilder.create().uv(120, 40).cuboid(-0.5F, 0F, -1F, 1.0F, 4.0F, 2.0F), ModelTransform.of(0F, 4.6F, 0F, -0.453786F, 0F, 0F));
        ModelPartData p_f1_l = p_hand_l.addChild("f1_l", ModelPartBuilder.create().uv(114, 45).cuboid(-0.5F, 0F, -1F, 1.0F, 6.0F, 2.0F), ModelTransform.of(-1F, 5F, -0.5F, -0.244346F, 0F, 0.0523599F));
        p_f1_l.addChild("f1_lb", ModelPartBuilder.create().uv(120, 40).cuboid(-0.5F, 0F, -1F, 1.0F, 4.0F, 2.0F), ModelTransform.of(0F, 5.6F, 0F, -0.453786F, 0F, 0F));
        ModelPartData p_f2_l = p_hand_l.addChild("f2_l", ModelPartBuilder.create().uv(114, 45).cuboid(-0.5F, 0F, -1F, 1.0F, 6.0F, 2.0F), ModelTransform.of(1F, 5F, -0.5F, -0.244346F, 0F, -0.0523599F));
        p_f2_l.addChild("f2_lb", ModelPartBuilder.create().uv(120, 40).cuboid(-0.5F, 0F, -1F, 1.0F, 4.0F, 2.0F), ModelTransform.of(0F, 5.6F, 0F, -0.453786F, 0F, 0F));
        ModelPartData p_f3_l = p_hand_l.addChild("f3_l", ModelPartBuilder.create().uv(120, 33).cuboid(-0.5F, 0F, -1F, 1.0F, 5.0F, 2.0F), ModelTransform.of(3F, 5F, -0.5F, -0.174533F, 0F, -0.15708F));
        p_f3_l.addChild("f3_lb", ModelPartBuilder.create().uv(120, 40).cuboid(-0.5F, 0F, -1F, 1.0F, 4.0F, 2.0F), ModelTransform.of(0F, 4.6F, 0F, -0.453786F, 0F, 0F));
        ModelPartData p_f4_l = p_hand_l.addChild("f4_l", ModelPartBuilder.create().uv(120, 46).cuboid(-0.5F, 0F, -1F, 1.0F, 4.0F, 2.0F), ModelTransform.of(-4F, 2F, -0.5F, -0.10472F, 0F, 0.663225F));
        p_f4_l.addChild("f4_lb", ModelPartBuilder.create().uv(120, 40).cuboid(-0.5F, 0F, -1F, 1.0F, 4.0F, 2.0F), ModelTransform.of(0F, 3.6F, 0F, -0.453786F, 0F, 0F));
        root.addChild("boot_r", ModelPartBuilder.create().uv(0, 47).mirrored().cuboid(-2.5F, -5F, -9F, 5.0F, 5.0F, 12.0F).mirrored(false), ModelTransform.of(-4.5F, 24F, 0F, 0F, 0F, 0F));
        ModelPartData p_arm_r = p_coat.addChild("arm_r", ModelPartBuilder.create().uv(34, 47).mirrored().cuboid(-3.5F, -1F, -3.5F, 7.0F, 21.0F, 7.0F).mirrored(false).uv(62, 54).mirrored().cuboid(-4F, 18F, -4F, 8.0F, 5.0F, 8.0F).mirrored(false), ModelTransform.of(-10.5F, -12F, 0F, 0F, 0F, 0F));
        ModelPartData p_hand_r = p_arm_r.addChild("hand_r", ModelPartBuilder.create().uv(94, 54).mirrored().cuboid(-3.5F, 0F, -2F, 7.0F, 6.0F, 4.0F).mirrored(false), ModelTransform.of(0F, 22F, 0F, -0.279253F, 0F, 0F));
        ModelPartData p_f0_r = p_hand_r.addChild("f0_r", ModelPartBuilder.create().uv(120, 33).cuboid(-0.5F, 0F, -1F, 1.0F, 5.0F, 2.0F), ModelTransform.of(3F, 5F, -0.5F, -0.174533F, 0F, -0.15708F));
        p_f0_r.addChild("f0_rb", ModelPartBuilder.create().uv(120, 40).cuboid(-0.5F, 0F, -1F, 1.0F, 4.0F, 2.0F), ModelTransform.of(0F, 4.6F, 0F, -0.453786F, 0F, 0F));
        ModelPartData p_f1_r = p_hand_r.addChild("f1_r", ModelPartBuilder.create().uv(114, 45).cuboid(-0.5F, 0F, -1F, 1.0F, 6.0F, 2.0F), ModelTransform.of(1F, 5F, -0.5F, -0.244346F, 0F, -0.0523599F));
        p_f1_r.addChild("f1_rb", ModelPartBuilder.create().uv(120, 40).cuboid(-0.5F, 0F, -1F, 1.0F, 4.0F, 2.0F), ModelTransform.of(0F, 5.6F, 0F, -0.453786F, 0F, 0F));
        ModelPartData p_f2_r = p_hand_r.addChild("f2_r", ModelPartBuilder.create().uv(114, 45).cuboid(-0.5F, 0F, -1F, 1.0F, 6.0F, 2.0F), ModelTransform.of(-1F, 5F, -0.5F, -0.244346F, 0F, 0.0523599F));
        p_f2_r.addChild("f2_rb", ModelPartBuilder.create().uv(120, 40).cuboid(-0.5F, 0F, -1F, 1.0F, 4.0F, 2.0F), ModelTransform.of(0F, 5.6F, 0F, -0.453786F, 0F, 0F));
        ModelPartData p_f3_r = p_hand_r.addChild("f3_r", ModelPartBuilder.create().uv(120, 33).cuboid(-0.5F, 0F, -1F, 1.0F, 5.0F, 2.0F), ModelTransform.of(-3F, 5F, -0.5F, -0.174533F, 0F, 0.15708F));
        p_f3_r.addChild("f3_rb", ModelPartBuilder.create().uv(120, 40).cuboid(-0.5F, 0F, -1F, 1.0F, 4.0F, 2.0F), ModelTransform.of(0F, 4.6F, 0F, -0.453786F, 0F, 0F));
        ModelPartData p_f4_r = p_hand_r.addChild("f4_r", ModelPartBuilder.create().uv(120, 46).cuboid(-0.5F, 0F, -1F, 1.0F, 4.0F, 2.0F), ModelTransform.of(4F, 2F, -0.5F, -0.10472F, 0F, -0.663225F));
        p_f4_r.addChild("f4_rb", ModelPartBuilder.create().uv(120, 40).cuboid(-0.5F, 0F, -1F, 1.0F, 4.0F, 2.0F), ModelTransform.of(0F, 3.6F, 0F, -0.453786F, 0F, 0F));
        p_coat.addChild("hood", ModelPartBuilder.create().uv(62, 67).cuboid(-8F, -15F, -4F, 16.0F, 16.0F, 12.0F).uv(0, 75).cuboid(-9F, -17F, -8F, 18.0F, 3.0F, 9.0F).uv(0, 87).cuboid(7F, -14F, -8F, 2.0F, 15.0F, 8.0F).uv(0, 87).mirrored().cuboid(-9F, -14F, -8F, 2.0F, 15.0F, 8.0F).mirrored(false).uv(20, 87).cuboid(-7F, 1F, -7F, 14.0F, 2.0F, 5.0F).uv(20, 94).cuboid(-5F, -18F, 0F, 10.0F, 4.0F, 9.0F).uv(0, 64).cuboid(-3F, -16F, 8F, 6.0F, 7.0F, 4.0F), ModelTransform.of(0F, -13F, -1F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 128, 128);
    }

    static TexturedModelData hush() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_stands = root.addChild("stands", ModelPartBuilder.create(), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_robe = p_stands.addChild("robe", ModelPartBuilder.create().uv(0, 0).cuboid(-4F, 0F, -3F, 8.0F, 9.0F, 6.0F).uv(28, 0).cuboid(-5F, 8F, -4F, 10.0F, 5.0F, 8.0F).uv(64, 4).cuboid(-6F, 12F, -5F, 12.0F, 5.0F, 10.0F).uv(0, 15).cuboid(-7F, 16F, -6F, 14.0F, 6.0F, 12.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_robe.addChild("lace0_f", ModelPartBuilder.create().uv(64, 0).cuboid(-5F, 0F, 0F, 10.0F, 4.0F, 0.0F), ModelTransform.of(0F, 11.4F, -4F, -0.226893F, 0F, 0F));
        p_robe.addChild("lace0_l", ModelPartBuilder.create().uv(84, 0).cuboid(-4F, 0F, 0F, 8.0F, 4.0F, 0.0F), ModelTransform.of(5F, 11.4F, 0F, -0.226893F, -1.5708F, 0F));
        p_robe.addChild("lace0_b", ModelPartBuilder.create().uv(64, 0).cuboid(-5F, 0F, 0F, 10.0F, 4.0F, 0.0F), ModelTransform.of(0F, 11.4F, 4F, -0.226893F, 3.14159F, 0F));
        p_robe.addChild("lace0_r", ModelPartBuilder.create().uv(84, 0).cuboid(-4F, 0F, 0F, 8.0F, 4.0F, 0.0F), ModelTransform.of(-5F, 11.4F, 0F, -0.226893F, 1.5708F, 0F));
        p_robe.addChild("lace1_f", ModelPartBuilder.create().uv(100, 0).cuboid(-6F, 0F, 0F, 12.0F, 4.0F, 0.0F), ModelTransform.of(0F, 15.4F, -5F, -0.226893F, 0F, 0F));
        p_robe.addChild("lace1_l", ModelPartBuilder.create().uv(108, 4).cuboid(-5F, 0F, 0F, 10.0F, 4.0F, 0.0F), ModelTransform.of(6F, 15.4F, 0F, -0.226893F, -1.5708F, 0F));
        p_robe.addChild("lace1_b", ModelPartBuilder.create().uv(100, 0).cuboid(-6F, 0F, 0F, 12.0F, 4.0F, 0.0F), ModelTransform.of(0F, 15.4F, 5F, -0.226893F, 3.14159F, 0F));
        p_robe.addChild("lace1_r", ModelPartBuilder.create().uv(108, 4).cuboid(-5F, 0F, 0F, 10.0F, 4.0F, 0.0F), ModelTransform.of(-6F, 15.4F, 0F, -0.226893F, 1.5708F, 0F));
        p_robe.addChild("lace2_f", ModelPartBuilder.create().uv(52, 19).cuboid(-7F, 0F, 0F, 14.0F, 4.0F, 0.0F), ModelTransform.of(0F, 20.4F, -6F, -0.226893F, 0F, 0F));
        p_robe.addChild("lace2_l", ModelPartBuilder.create().uv(80, 19).cuboid(-6F, 0F, 0F, 12.0F, 4.0F, 0.0F), ModelTransform.of(7F, 20.4F, 0F, -0.226893F, -1.5708F, 0F));
        p_robe.addChild("lace2_b", ModelPartBuilder.create().uv(52, 19).cuboid(-7F, 0F, 0F, 14.0F, 4.0F, 0.0F), ModelTransform.of(0F, 20.4F, 6F, -0.226893F, 3.14159F, 0F));
        p_robe.addChild("lace2_r", ModelPartBuilder.create().uv(80, 19).cuboid(-6F, 0F, 0F, 12.0F, 4.0F, 0.0F), ModelTransform.of(-7F, 20.4F, 0F, -0.226893F, 1.5708F, 0F));
        p_stands.addChild("collar", ModelPartBuilder.create().uv(52, 23).cuboid(-5F, -1F, -3.5F, 10.0F, 3.0F, 7.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_stands.addChild("arm_r", ModelPartBuilder.create().uv(108, 8).cuboid(-2F, 0F, -1.5F, 3.0F, 10.0F, 3.0F).uv(104, 21).cuboid(-3F, 9F, -2.5F, 5.0F, 2.0F, 5.0F).uv(120, 8).cuboid(-1.5F, 11F, -1F, 2.0F, 3.0F, 2.0F), ModelTransform.of(-5F, 2F, 0F, 0F, 0F, 0.244346F));
        p_stands.addChild("arm_l", ModelPartBuilder.create().uv(86, 23).cuboid(-1.5F, 0F, -1.5F, 3.0F, 7.0F, 3.0F), ModelTransform.of(4F, 3F, -1F, -1.01229F, 0F, 0F));
        p_stands.addChild("fore_l", ModelPartBuilder.create().uv(98, 28).cuboid(-1.5F, -1F, -1.5F, 3.0F, 7.0F, 3.0F).uv(104, 21).cuboid(-2.5F, 5F, -2.5F, 5.0F, 2.0F, 5.0F).uv(52, 13).cuboid(-1F, 7F, -1F, 2.0F, 3.0F, 2.0F).uv(124, 0).cuboid(-0.5F, 10F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(4F, 8F, -7F, 0F, 0F, 2.75762F));
        ModelPartData p_lies = root.addChild("lies", ModelPartBuilder.create().uv(0, 33).cuboid(-10F, 17F, -9F, 20.0F, 6.0F, 18.0F).uv(76, 38).cuboid(-7F, 10F, -6F, 14.0F, 8.0F, 12.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_lies.addChild("edge0_f", ModelPartBuilder.create().uv(0, 57).cuboid(-10F, 0F, 0F, 20.0F, 4.0F, 0.0F), ModelTransform.of(0F, 21.6F, -9F, -0.349066F, 0F, 0F));
        p_lies.addChild("edge0_l", ModelPartBuilder.create().uv(40, 57).cuboid(-9F, 0F, 0F, 18.0F, 4.0F, 0.0F), ModelTransform.of(10F, 21.6F, 0F, -0.349066F, -1.5708F, 0F));
        p_lies.addChild("edge0_b", ModelPartBuilder.create().uv(0, 57).cuboid(-10F, 0F, 0F, 20.0F, 4.0F, 0.0F), ModelTransform.of(0F, 21.6F, 9F, -0.349066F, 3.14159F, 0F));
        p_lies.addChild("edge0_r", ModelPartBuilder.create().uv(40, 57).cuboid(-9F, 0F, 0F, 18.0F, 4.0F, 0.0F), ModelTransform.of(-10F, 21.6F, 0F, -0.349066F, 1.5708F, 0F));
        p_lies.addChild("edge1_f", ModelPartBuilder.create().uv(76, 58).cuboid(-7F, 0F, 0F, 14.0F, 4.0F, 0.0F), ModelTransform.of(0F, 16.4F, -6F, -0.418879F, 0F, 0F));
        p_lies.addChild("edge1_l", ModelPartBuilder.create().uv(104, 58).cuboid(-6F, 0F, 0F, 12.0F, 4.0F, 0.0F), ModelTransform.of(7F, 16.4F, 0F, -0.418879F, -1.5708F, 0F));
        p_lies.addChild("edge1_b", ModelPartBuilder.create().uv(76, 58).cuboid(-7F, 0F, 0F, 14.0F, 4.0F, 0.0F), ModelTransform.of(0F, 16.4F, 6F, -0.418879F, 3.14159F, 0F));
        p_lies.addChild("edge1_r", ModelPartBuilder.create().uv(104, 58).cuboid(-6F, 0F, 0F, 12.0F, 4.0F, 0.0F), ModelTransform.of(-7F, 16.4F, 0F, -0.418879F, 1.5708F, 0F));
        p_lies.addChild("reach_l", ModelPartBuilder.create().uv(0, 61).cuboid(-1.5F, 0F, -1.5F, 3.0F, 9.0F, 3.0F).uv(104, 21).cuboid(-2.5F, 8F, -2.5F, 5.0F, 2.0F, 5.0F).uv(120, 13).cuboid(-1F, 10F, -1F, 2.0F, 4.0F, 2.0F), ModelTransform.of(5.5F, 17F, -4F, -1.18682F, 0.244346F, 0F));
        p_lies.addChild("reach_r", ModelPartBuilder.create().uv(0, 61).mirrored().cuboid(-1.5F, 0F, -1.5F, 3.0F, 9.0F, 3.0F).mirrored(false).uv(104, 21).cuboid(-2.5F, 8F, -2.5F, 5.0F, 2.0F, 5.0F).uv(120, 13).mirrored().cuboid(-1F, 10F, -1F, 2.0F, 4.0F, 2.0F).mirrored(false), ModelTransform.of(-5.5F, 17F, -4F, -1.18682F, -0.244346F, 0F));
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(12, 61).cuboid(-4F, -10F, -4F, 8.0F, 10.0F, 8.0F).uv(44, 62).cuboid(-5F, -11F, -5F, 10.0F, 12.0F, 10.0F).uv(84, 62).cuboid(-4F, -12F, -4F, 8.0F, 1.0F, 8.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_head.addChild("back", ModelPartBuilder.create().uv(84, 71).cuboid(-4.5F, 0F, 0F, 9.0F, 15.0F, 2.0F), ModelTransform.of(0F, -1F, 3.2F, 0.0872665F, 0F, 0F));
        p_head.addChild("strand_l", ModelPartBuilder.create().uv(116, 62).cuboid(-3F, 0F, 0F, 6.0F, 16.0F, 0.0F), ModelTransform.of(4.6F, -2F, -3.6F, -0.0523599F, -1.0821F, 0F));
        p_head.addChild("side_l", ModelPartBuilder.create().uv(106, 78).cuboid(-4F, 0F, 0F, 8.0F, 14.0F, 0.0F), ModelTransform.of(5.2F, -2F, 0.4F, 0.0872665F, -1.5708F, 0F));
        p_head.addChild("strand_r", ModelPartBuilder.create().uv(116, 62).mirrored().cuboid(-3F, 0F, 0F, 6.0F, 16.0F, 0.0F).mirrored(false), ModelTransform.of(-4.6F, -2F, -3.6F, -0.0523599F, 1.0821F, 0F));
        p_head.addChild("side_r", ModelPartBuilder.create().uv(106, 78).mirrored().cuboid(-4F, 0F, 0F, 8.0F, 14.0F, 0.0F).mirrored(false), ModelTransform.of(-5.2F, -2F, 0.4F, 0.0872665F, 1.5708F, 0F));
        return TexturedModelData.of(data, 128, 128);
    }

    static TexturedModelData pike() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-6F, -5F, -12F, 12.0F, 5.0F, 13.0F).uv(50, 0).cuboid(-4F, -6F, -9F, 8.0F, 1.0F, 10.0F).uv(86, 0).cuboid(-4F, -4F, -23F, 8.0F, 4.0F, 11.0F).uv(50, 15).cuboid(-4F, 0F, -23F, 8.0F, 3.0F, 11.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_head.addChild("jaw", ModelPartBuilder.create().uv(0, 18).cuboid(-5F, 0F, -12F, 10.0F, 4.0F, 13.0F).uv(88, 15).cuboid(-3F, 0F, -23F, 6.0F, 3.0F, 11.0F).uv(46, 29).cuboid(-3F, -3F, -23F, 6.0F, 3.0F, 11.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_seg0 = root.addChild("seg0", ModelPartBuilder.create().uv(0, 43).cuboid(-7F, -5F, 0F, 14.0F, 10.0F, 16.0F).uv(60, 43).cuboid(-5F, -6F, 0F, 10.0F, 12.0F, 16.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("seg1", ModelPartBuilder.create().uv(0, 69).cuboid(-6.97F, -4.97F, 0F, 14.0F, 10.0F, 16.0F).uv(60, 71).cuboid(-4.97F, -5.97F, 0F, 10.0F, 12.0F, 16.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_seg2 = root.addChild("seg2", ModelPartBuilder.create().uv(0, 95).cuboid(-6F, -5F, 0F, 12.0F, 9.0F, 16.0F).uv(56, 99).cuboid(-4F, -6F, 0F, 8.0F, 11.0F, 16.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("seg3", ModelPartBuilder.create().uv(0, 120).cuboid(-4.97F, -3.97F, 0F, 10.0F, 8.0F, 15.0F).uv(50, 126).cuboid(-2.97F, -4.97F, 0F, 6.0F, 10.0F, 15.0F).uv(104, 99).cuboid(0F, -14F, 2F, 0.0F, 10.0F, 12.0F).uv(92, 148).cuboid(0F, 4F, 3F, 0.0F, 8.0F, 10.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        root.addChild("seg4", ModelPartBuilder.create().uv(0, 143).cuboid(-3F, -3F, 0F, 6.0F, 6.0F, 14.0F).uv(92, 126).cuboid(-1F, -4F, 0F, 2.0F, 8.0F, 14.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_seg0.addChild("fin_l", ModelPartBuilder.create().uv(80, 29).cuboid(0F, 0F, 0F, 9.0F, 0.0F, 8.0F), ModelTransform.of(6.5F, 3F, 4F, 0F, 0F, 0.418879F));
        p_seg2.addChild("pelvic_l", ModelPartBuilder.create().uv(0, 35).cuboid(0F, 0F, 0F, 7.0F, 0.0F, 7.0F), ModelTransform.of(4.5F, 4F, 3F, 0F, 0F, 0.698132F));
        p_head.addChild("gill_l", ModelPartBuilder.create().uv(114, 29).cuboid(0F, 0F, 0F, 1.0F, 8.0F, 5.0F), ModelTransform.of(6F, -4F, -3F, 0F, 0.20944F, 0F));
        p_seg0.addChild("fin_r", ModelPartBuilder.create().uv(80, 29).mirrored().cuboid(-9F, 0F, 0F, 9.0F, 0.0F, 8.0F).mirrored(false), ModelTransform.of(-6.5F, 3F, 4F, 0F, 0F, -0.418879F));
        p_seg2.addChild("pelvic_r", ModelPartBuilder.create().uv(0, 35).mirrored().cuboid(-7F, 0F, 0F, 7.0F, 0.0F, 7.0F).mirrored(false), ModelTransform.of(-4.5F, 4F, 3F, 0F, 0F, -0.698132F));
        p_head.addChild("gill_r", ModelPartBuilder.create().uv(114, 29).mirrored().cuboid(-1F, 0F, 0F, 1.0F, 8.0F, 5.0F).mirrored(false), ModelTransform.of(-6F, -4F, -3F, 0F, -0.20944F, 0F));
        root.addChild("tail", ModelPartBuilder.create().uv(40, 151).cuboid(0F, -11F, -1F, 0.0F, 22.0F, 15.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 128, 192);
    }

    static TexturedModelData bogey() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-10F, -15F, -8F, 20.0F, 14.0F, 16.0F), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        ModelPartData p_tier0 = p_body.addChild("tier0", ModelPartBuilder.create().uv(72, 0).cuboid(-12F, -17F, -10F, 24.0F, 17.0F, 20.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_tier1 = p_body.addChild("tier1", ModelPartBuilder.create().uv(160, 0).cuboid(-13F, -32F, -11F, 26.0F, 18.0F, 22.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_upper = p_body.addChild("upper", ModelPartBuilder.create(), ModelTransform.of(0F, -29F, 0F, 0F, 0F, 0F));
        ModelPartData p_tier2 = p_upper.addChild("tier2", ModelPartBuilder.create().uv(0, 37).cuboid(-11F, -16F, -9F, 22.0F, 19.0F, 18.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_tier3 = p_upper.addChild("tier3", ModelPartBuilder.create().uv(80, 37).cuboid(-8F, -25F, -7F, 16.0F, 13.0F, 14.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_tuft = p_upper.addChild("tuft", ModelPartBuilder.create().uv(140, 40).cuboid(-5F, -30F, -5F, 10.0F, 8.0F, 10.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_tier0.addChild("hem_f", ModelPartBuilder.create().uv(180, 40).cuboid(-12F, 0F, 0F, 24.0F, 11.0F, 0.0F), ModelTransform.of(0F, -12F, -10F, -0.139626F, 0F, 0F));
        p_tier0.addChild("hem_l", ModelPartBuilder.create().uv(180, 51).cuboid(-10F, 0F, 0F, 20.0F, 11.0F, 0.0F), ModelTransform.of(12F, -12F, 0F, -0.139626F, -1.5708F, 0F));
        p_tier0.addChild("hem_b", ModelPartBuilder.create().uv(180, 40).cuboid(-12F, 0F, 0F, 24.0F, 11.0F, 0.0F), ModelTransform.of(0F, -12F, 10F, -0.139626F, 3.14159F, 0F));
        p_tier0.addChild("hem_r", ModelPartBuilder.create().uv(180, 51).cuboid(-10F, 0F, 0F, 20.0F, 11.0F, 0.0F), ModelTransform.of(-12F, -12F, 0F, -0.139626F, 1.5708F, 0F));
        p_tier0.addChild("hem_fl", ModelPartBuilder.create().uv(228, 40).cuboid(-4.5F, 0F, 0F, 9.0F, 11.0F, 0.0F), ModelTransform.of(11F, -12F, -9F, -0.191986F, -0.785398F, 0F));
        p_tier0.addChild("hem_fr", ModelPartBuilder.create().uv(228, 40).cuboid(-4.5F, 0F, 0F, 9.0F, 11.0F, 0.0F), ModelTransform.of(-11F, -12F, -9F, -0.191986F, 0.785398F, 0F));
        p_tier0.addChild("hem_bl", ModelPartBuilder.create().uv(228, 40).cuboid(-4.5F, 0F, 0F, 9.0F, 11.0F, 0.0F), ModelTransform.of(11F, -12F, 9F, -0.191986F, -2.35619F, 0F));
        p_tier0.addChild("hem_br", ModelPartBuilder.create().uv(228, 40).cuboid(-4.5F, 0F, 0F, 9.0F, 11.0F, 0.0F), ModelTransform.of(-11F, -12F, 9F, -0.191986F, 2.35619F, 0F));
        p_tier1.addChild("coat_f", ModelPartBuilder.create().uv(140, 62).cuboid(-13F, 0F, 0F, 26.0F, 12.0F, 0.0F), ModelTransform.of(0F, -21F, -11F, -0.174533F, 0F, 0F));
        p_tier1.addChild("coat_l", ModelPartBuilder.create().uv(192, 62).cuboid(-11F, 0F, 0F, 22.0F, 12.0F, 0.0F), ModelTransform.of(13F, -21F, 0F, -0.174533F, -1.5708F, 0F));
        p_tier1.addChild("coat_b", ModelPartBuilder.create().uv(140, 62).cuboid(-13F, 0F, 0F, 26.0F, 12.0F, 0.0F), ModelTransform.of(0F, -21F, 11F, -0.174533F, 3.14159F, 0F));
        p_tier1.addChild("coat_r", ModelPartBuilder.create().uv(192, 62).cuboid(-11F, 0F, 0F, 22.0F, 12.0F, 0.0F), ModelTransform.of(-13F, -21F, 0F, -0.174533F, 1.5708F, 0F));
        p_tier1.addChild("coat_fl", ModelPartBuilder.create().uv(236, 51).cuboid(-4.5F, 0F, 0F, 9.0F, 12.0F, 0.0F), ModelTransform.of(12F, -21F, -10F, -0.226893F, -0.785398F, 0F));
        p_tier1.addChild("coat_fr", ModelPartBuilder.create().uv(236, 51).cuboid(-4.5F, 0F, 0F, 9.0F, 12.0F, 0.0F), ModelTransform.of(-12F, -21F, -10F, -0.226893F, 0.785398F, 0F));
        p_tier1.addChild("coat_bl", ModelPartBuilder.create().uv(236, 51).cuboid(-4.5F, 0F, 0F, 9.0F, 12.0F, 0.0F), ModelTransform.of(12F, -21F, 10F, -0.226893F, -2.35619F, 0F));
        p_tier1.addChild("coat_br", ModelPartBuilder.create().uv(236, 51).cuboid(-4.5F, 0F, 0F, 9.0F, 12.0F, 0.0F), ModelTransform.of(-12F, -21F, 10F, -0.226893F, 2.35619F, 0F));
        p_tier1.addChild("cape_f", ModelPartBuilder.create().uv(80, 64).cuboid(-13F, 0F, 0F, 26.0F, 13.0F, 0.0F), ModelTransform.of(0F, -32F, -11F, -0.226893F, 0F, 0F));
        p_tier1.addChild("cape_l", ModelPartBuilder.create().uv(0, 74).cuboid(-11F, 0F, 0F, 22.0F, 13.0F, 0.0F), ModelTransform.of(13F, -32F, 0F, -0.226893F, -1.5708F, 0F));
        p_tier1.addChild("cape_b", ModelPartBuilder.create().uv(80, 64).cuboid(-13F, 0F, 0F, 26.0F, 13.0F, 0.0F), ModelTransform.of(0F, -32F, 11F, -0.226893F, 3.14159F, 0F));
        p_tier1.addChild("cape_r", ModelPartBuilder.create().uv(0, 74).cuboid(-11F, 0F, 0F, 22.0F, 13.0F, 0.0F), ModelTransform.of(-13F, -32F, 0F, -0.226893F, 1.5708F, 0F));
        p_tier1.addChild("cape_fl", ModelPartBuilder.create().uv(236, 63).cuboid(-4.5F, 0F, 0F, 9.0F, 13.0F, 0.0F), ModelTransform.of(12F, -32F, -10F, -0.279253F, -0.785398F, 0F));
        p_tier1.addChild("cape_fr", ModelPartBuilder.create().uv(236, 63).cuboid(-4.5F, 0F, 0F, 9.0F, 13.0F, 0.0F), ModelTransform.of(-12F, -32F, -10F, -0.279253F, 0.785398F, 0F));
        p_tier1.addChild("cape_bl", ModelPartBuilder.create().uv(236, 63).cuboid(-4.5F, 0F, 0F, 9.0F, 13.0F, 0.0F), ModelTransform.of(12F, -32F, 10F, -0.279253F, -2.35619F, 0F));
        p_tier1.addChild("cape_br", ModelPartBuilder.create().uv(236, 63).cuboid(-4.5F, 0F, 0F, 9.0F, 13.0F, 0.0F), ModelTransform.of(-12F, -32F, 10F, -0.279253F, 2.35619F, 0F));
        p_tier2.addChild("mane_l", ModelPartBuilder.create().uv(44, 74).cuboid(-9F, 0F, 0F, 18.0F, 13.0F, 0.0F), ModelTransform.of(11F, -14F, 0F, -0.314159F, -1.5708F, 0F));
        p_tier2.addChild("mane_b", ModelPartBuilder.create().uv(132, 74).cuboid(-11F, 0F, 0F, 22.0F, 13.0F, 0.0F), ModelTransform.of(0F, -14F, 9F, -0.314159F, 3.14159F, 0F));
        p_tier2.addChild("mane_r", ModelPartBuilder.create().uv(44, 74).cuboid(-9F, 0F, 0F, 18.0F, 13.0F, 0.0F), ModelTransform.of(-11F, -14F, 0F, -0.314159F, 1.5708F, 0F));
        p_tier2.addChild("mane_fl", ModelPartBuilder.create().uv(176, 74).cuboid(-4F, 0F, 0F, 8.0F, 13.0F, 0.0F), ModelTransform.of(10F, -14F, -8F, -0.366519F, -0.785398F, 0F));
        p_tier2.addChild("mane_fr", ModelPartBuilder.create().uv(176, 74).cuboid(-4F, 0F, 0F, 8.0F, 13.0F, 0.0F), ModelTransform.of(-10F, -14F, -8F, -0.366519F, 0.785398F, 0F));
        p_tier2.addChild("mane_bl", ModelPartBuilder.create().uv(176, 74).cuboid(-4F, 0F, 0F, 8.0F, 13.0F, 0.0F), ModelTransform.of(10F, -14F, 8F, -0.366519F, -2.35619F, 0F));
        p_tier2.addChild("mane_br", ModelPartBuilder.create().uv(176, 74).cuboid(-4F, 0F, 0F, 8.0F, 13.0F, 0.0F), ModelTransform.of(-10F, -14F, 8F, -0.366519F, 2.35619F, 0F));
        p_tier3.addChild("crown_f", ModelPartBuilder.create().uv(192, 74).cuboid(-8F, 0F, 0F, 16.0F, 12.0F, 0.0F), ModelTransform.of(0F, -24F, -7F, -0.383972F, 0F, 0F));
        p_tier3.addChild("crown_l", ModelPartBuilder.create().uv(224, 76).cuboid(-7F, 0F, 0F, 14.0F, 12.0F, 0.0F), ModelTransform.of(8F, -24F, 0F, -0.383972F, -1.5708F, 0F));
        p_tier3.addChild("crown_b", ModelPartBuilder.create().uv(192, 74).cuboid(-8F, 0F, 0F, 16.0F, 12.0F, 0.0F), ModelTransform.of(0F, -24F, 7F, -0.383972F, 3.14159F, 0F));
        p_tier3.addChild("crown_r", ModelPartBuilder.create().uv(224, 76).cuboid(-7F, 0F, 0F, 14.0F, 12.0F, 0.0F), ModelTransform.of(-8F, -24F, 0F, -0.383972F, 1.5708F, 0F));
        p_tier3.addChild("crown_fl", ModelPartBuilder.create().uv(80, 77).cuboid(-3.5F, 0F, 0F, 7.0F, 12.0F, 0.0F), ModelTransform.of(7F, -24F, -6F, -0.436332F, -0.785398F, 0F));
        p_tier3.addChild("crown_fr", ModelPartBuilder.create().uv(80, 77).cuboid(-3.5F, 0F, 0F, 7.0F, 12.0F, 0.0F), ModelTransform.of(-7F, -24F, -6F, -0.436332F, 0.785398F, 0F));
        p_tier3.addChild("crown_bl", ModelPartBuilder.create().uv(80, 77).cuboid(-3.5F, 0F, 0F, 7.0F, 12.0F, 0.0F), ModelTransform.of(7F, -24F, 6F, -0.436332F, -2.35619F, 0F));
        p_tier3.addChild("crown_br", ModelPartBuilder.create().uv(80, 77).cuboid(-3.5F, 0F, 0F, 7.0F, 12.0F, 0.0F), ModelTransform.of(-7F, -24F, 6F, -0.436332F, 2.35619F, 0F));
        p_tuft.addChild("comb_f", ModelPartBuilder.create().uv(94, 77).cuboid(-5F, 0F, 0F, 10.0F, 9.0F, 0.0F), ModelTransform.of(0F, -30F, -5F, -0.453786F, 0F, 0F));
        p_tuft.addChild("comb_l", ModelPartBuilder.create().uv(94, 86).cuboid(-5F, 0F, 0F, 10.0F, 9.0F, 0.0F), ModelTransform.of(5F, -30F, 0F, -0.453786F, -1.5708F, 0F));
        p_tuft.addChild("comb_b", ModelPartBuilder.create().uv(94, 77).cuboid(-5F, 0F, 0F, 10.0F, 9.0F, 0.0F), ModelTransform.of(0F, -30F, 5F, -0.453786F, 3.14159F, 0F));
        p_tuft.addChild("comb_r", ModelPartBuilder.create().uv(94, 86).cuboid(-5F, 0F, 0F, 10.0F, 9.0F, 0.0F), ModelTransform.of(-5F, -30F, 0F, -0.453786F, 1.5708F, 0F));
        p_tuft.addChild("comb_fl", ModelPartBuilder.create().uv(246, 40).cuboid(-2.5F, 0F, 0F, 5.0F, 9.0F, 0.0F), ModelTransform.of(4F, -30F, -4F, -0.506145F, -0.785398F, 0F));
        p_tuft.addChild("comb_fr", ModelPartBuilder.create().uv(246, 40).cuboid(-2.5F, 0F, 0F, 5.0F, 9.0F, 0.0F), ModelTransform.of(-4F, -30F, -4F, -0.506145F, 0.785398F, 0F));
        p_tuft.addChild("comb_bl", ModelPartBuilder.create().uv(246, 40).cuboid(-2.5F, 0F, 0F, 5.0F, 9.0F, 0.0F), ModelTransform.of(4F, -30F, 4F, -0.506145F, -2.35619F, 0F));
        p_tuft.addChild("comb_br", ModelPartBuilder.create().uv(246, 40).cuboid(-2.5F, 0F, 0F, 5.0F, 9.0F, 0.0F), ModelTransform.of(-4F, -30F, 4F, -0.506145F, 2.35619F, 0F));
        p_tuft.addChild("crest0", ModelPartBuilder.create().uv(0, 30).cuboid(-4F, -5F, 0F, 8.0F, 5.0F, 0.0F), ModelTransform.of(0F, -29F, -3F, 0.244346F, 0F, 0F));
        p_tuft.addChild("crest1", ModelPartBuilder.create().uv(0, 30).cuboid(-4F, -5F, 0F, 8.0F, 5.0F, 0.0F), ModelTransform.of(0F, -29F, 3F, 0.244346F, 3.14159F, 0F));
        p_tuft.addChild("crest2", ModelPartBuilder.create().uv(0, 30).cuboid(-4F, -5F, 0F, 8.0F, 5.0F, 0.0F), ModelTransform.of(3F, -29F, 0F, 0.349066F, -1.5708F, 0F));
        p_tuft.addChild("crest3", ModelPartBuilder.create().uv(0, 30).cuboid(-4F, -5F, 0F, 8.0F, 5.0F, 0.0F), ModelTransform.of(-3F, -29F, 0F, 0.349066F, 1.5708F, 0F));
        p_body.addChild("foot_l", ModelPartBuilder.create().uv(0, 87).cuboid(-5F, -3F, -8F, 10.0F, 3.0F, 13.0F).uv(16, 30).cuboid(-4F, -2F, -10F, 2.0F, 2.0F, 3.0F).uv(16, 30).cuboid(-1F, -2F, -10F, 2.0F, 2.0F, 3.0F).uv(16, 30).cuboid(2F, -2F, -10F, 2.0F, 2.0F, 3.0F), ModelTransform.of(8F, 0F, -9F, 0F, 0F, 0F));
        p_body.addChild("foot_r", ModelPartBuilder.create().uv(0, 87).mirrored().cuboid(-5F, -3F, -8F, 10.0F, 3.0F, 13.0F).mirrored(false).uv(16, 30).cuboid(-4F, -2F, -10F, 2.0F, 2.0F, 3.0F).uv(16, 30).cuboid(-1F, -2F, -10F, 2.0F, 2.0F, 3.0F).uv(16, 30).cuboid(2F, -2F, -10F, 2.0F, 2.0F, 3.0F), ModelTransform.of(-8F, 0F, -9F, 0F, 0F, 0F));
        ModelPartData p_face = p_upper.addChild("face", ModelPartBuilder.create().uv(114, 87).cuboid(-11F, -9F, -3F, 22.0F, 18.0F, 5.0F).uv(204, 88).cuboid(-10F, 8F, -2F, 20.0F, 5.0F, 3.0F).uv(46, 89).cuboid(-10F, 1F, -4F, 20.0F, 6.0F, 1.0F), ModelTransform.of(0F, -6F, -10F, 0F, 0F, 0F));
        ModelPartData p_eye_l = p_face.addChild("eye_l", ModelPartBuilder.create().uv(114, 77).cuboid(-4F, -4F, -1F, 8.0F, 8.0F, 1.0F), ModelTransform.of(6F, -4F, -3F, 0F, 0F, 0F));
        ModelPartData p_lid_l = p_eye_l.addChild("lid_l", ModelPartBuilder.create().uv(26, 30).cuboid(-5F, -3F, -3F, 10.0F, 4.0F, 3.0F), ModelTransform.of(0F, -4F, 0F, 0F, 0F, 0F));
        p_lid_l.addChild("brow_l", ModelPartBuilder.create().uv(52, 30).cuboid(-5F, -3F, 0F, 10.0F, 4.0F, 0.0F), ModelTransform.of(0F, -2F, -3F, 0.418879F, 0F, 0F));
        p_eye_l.addChild("shut_l_a", ModelPartBuilder.create().uv(140, 58).cuboid(-4F, -4F, -2F, 8.0F, 3.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_eye_l.addChild("shut_l_b", ModelPartBuilder.create().uv(158, 58).cuboid(-4F, -1F, -2F, 8.0F, 3.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_eye_l.addChild("shut_l_c", ModelPartBuilder.create().uv(52, 34).cuboid(-4F, 2F, -2F, 8.0F, 2.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_face.addChild("cheek_l", ModelPartBuilder.create().uv(192, 86).cuboid(-3F, 0F, 0F, 6.0F, 17.0F, 0.0F), ModelTransform.of(11F, -7F, -2F, -0.174533F, -1.18682F, 0F));
        ModelPartData p_eye_r = p_face.addChild("eye_r", ModelPartBuilder.create().uv(114, 77).mirrored().cuboid(-4F, -4F, -1F, 8.0F, 8.0F, 1.0F).mirrored(false), ModelTransform.of(-6F, -4F, -3F, 0F, 0F, 0F));
        ModelPartData p_lid_r = p_eye_r.addChild("lid_r", ModelPartBuilder.create().uv(26, 30).mirrored().cuboid(-5F, -3F, -3F, 10.0F, 4.0F, 3.0F).mirrored(false), ModelTransform.of(0F, -4F, 0F, 0F, 0F, 0F));
        p_lid_r.addChild("brow_r", ModelPartBuilder.create().uv(52, 30).mirrored().cuboid(-5F, -3F, 0F, 10.0F, 4.0F, 0.0F).mirrored(false), ModelTransform.of(0F, -2F, -3F, 0.418879F, 0F, 0F));
        p_eye_r.addChild("shut_r_a", ModelPartBuilder.create().uv(140, 58).mirrored().cuboid(-4F, -4F, -2F, 8.0F, 3.0F, 1.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_eye_r.addChild("shut_r_b", ModelPartBuilder.create().uv(158, 58).mirrored().cuboid(-4F, -1F, -2F, 8.0F, 3.0F, 1.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_eye_r.addChild("shut_r_c", ModelPartBuilder.create().uv(52, 34).mirrored().cuboid(-4F, 2F, -2F, 8.0F, 2.0F, 1.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_face.addChild("cheek_r", ModelPartBuilder.create().uv(192, 86).mirrored().cuboid(-3F, 0F, 0F, 6.0F, 17.0F, 0.0F).mirrored(false), ModelTransform.of(-11F, -7F, -2F, -0.174533F, 1.18682F, 0F));
        ModelPartData p_jaw = p_face.addChild("jaw", ModelPartBuilder.create().uv(46, 96).cuboid(-11F, 0F, -5F, 22.0F, 4.0F, 7.0F).uv(204, 96).cuboid(-10F, -5F, -5F, 20.0F, 5.0F, 1.0F), ModelTransform.of(0F, 9F, 0F, 0F, 0F, 0F));
        p_jaw.addChild("beard", ModelPartBuilder.create().uv(204, 102).cuboid(-10F, 0F, 0F, 20.0F, 9.0F, 0.0F), ModelTransform.of(0F, 2F, -5F, -0.15708F, 0F, 0F));
        ModelPartData p_arm_l = p_upper.addChild("arm_l", ModelPartBuilder.create().uv(0, 103).cuboid(-4F, -3F, -4F, 8.0F, 22.0F, 8.0F), ModelTransform.of(14F, -11F, -2F, -0.139626F, 0F, -0.244346F));
        ModelPartData p_fore_l = p_arm_l.addChild("fore_l", ModelPartBuilder.create().uv(168, 87).cuboid(-3F, -3F, -3F, 6.0F, 21.0F, 6.0F), ModelTransform.of(0F, 17F, 0F, -0.453786F, 0F, 0.10472F));
        p_arm_l.addChild("cloak0_l", ModelPartBuilder.create().uv(220, 51).cuboid(-4F, 0F, 0F, 8.0F, 11.0F, 0.0F), ModelTransform.of(0F, 1F, -4F, -0.191986F, 0F, 0F));
        p_arm_l.addChild("cloak1_l", ModelPartBuilder.create().uv(220, 51).cuboid(-4F, 0F, 0F, 8.0F, 11.0F, 0.0F), ModelTransform.of(4F, 1F, 0F, -0.191986F, -1.5708F, 0F));
        p_arm_l.addChild("cloak2_l", ModelPartBuilder.create().uv(220, 51).cuboid(-4F, 0F, 0F, 8.0F, 11.0F, 0.0F), ModelTransform.of(0F, 1F, 4F, -0.191986F, 3.14159F, 0F));
        p_arm_l.addChild("cloak3_l", ModelPartBuilder.create().uv(220, 51).cuboid(-4F, 0F, 0F, 8.0F, 11.0F, 0.0F), ModelTransform.of(-4F, 1F, 0F, -0.191986F, 1.5708F, 0F));
        p_arm_l.addChild("ruff0_l", ModelPartBuilder.create().uv(32, 107).cuboid(-4F, 0F, 0F, 8.0F, 9.0F, 0.0F), ModelTransform.of(0F, 11F, -4F, -0.15708F, 0F, 0F));
        p_arm_l.addChild("ruff1_l", ModelPartBuilder.create().uv(32, 107).cuboid(-4F, 0F, 0F, 8.0F, 9.0F, 0.0F), ModelTransform.of(4F, 11F, 0F, -0.15708F, -1.5708F, 0F));
        p_arm_l.addChild("ruff2_l", ModelPartBuilder.create().uv(32, 107).cuboid(-4F, 0F, 0F, 8.0F, 9.0F, 0.0F), ModelTransform.of(0F, 11F, 4F, -0.15708F, 3.14159F, 0F));
        p_arm_l.addChild("ruff3_l", ModelPartBuilder.create().uv(32, 107).cuboid(-4F, 0F, 0F, 8.0F, 9.0F, 0.0F), ModelTransform.of(-4F, 11F, 0F, -0.15708F, 1.5708F, 0F));
        p_fore_l.addChild("fluff0_l", ModelPartBuilder.create().uv(244, 102).cuboid(-3F, 0F, 0F, 6.0F, 9.0F, 0.0F), ModelTransform.of(0F, 6F, -3F, -0.15708F, 0F, 0F));
        p_fore_l.addChild("fluff1_l", ModelPartBuilder.create().uv(244, 102).cuboid(-3F, 0F, 0F, 6.0F, 9.0F, 0.0F), ModelTransform.of(3F, 6F, 0F, -0.15708F, -1.5708F, 0F));
        p_fore_l.addChild("fluff2_l", ModelPartBuilder.create().uv(244, 102).cuboid(-3F, 0F, 0F, 6.0F, 9.0F, 0.0F), ModelTransform.of(0F, 6F, 3F, -0.15708F, 3.14159F, 0F));
        p_fore_l.addChild("fluff3_l", ModelPartBuilder.create().uv(244, 102).cuboid(-3F, 0F, 0F, 6.0F, 9.0F, 0.0F), ModelTransform.of(-3F, 6F, 0F, -0.15708F, 1.5708F, 0F));
        ModelPartData p_hand_l = p_fore_l.addChild("hand_l", ModelPartBuilder.create().uv(80, 107).cuboid(-4F, 0F, -4F, 8.0F, 6.0F, 8.0F).uv(112, 110).cuboid(-5F, -3F, -5F, 10.0F, 3.0F, 10.0F), ModelTransform.of(0F, 17F, 0F, -0.174533F, 0F, 0F));
        ModelPartData p_arm_r = p_upper.addChild("arm_r", ModelPartBuilder.create().uv(0, 103).mirrored().cuboid(-4F, -3F, -4F, 8.0F, 22.0F, 8.0F).mirrored(false), ModelTransform.of(-14F, -11F, -2F, -0.139626F, 0F, 0.244346F));
        ModelPartData p_fore_r = p_arm_r.addChild("fore_r", ModelPartBuilder.create().uv(168, 87).mirrored().cuboid(-3F, -3F, -3F, 6.0F, 21.0F, 6.0F).mirrored(false), ModelTransform.of(0F, 17F, 0F, -0.453786F, 0F, -0.10472F));
        p_arm_r.addChild("cloak0_r", ModelPartBuilder.create().uv(220, 51).cuboid(-4F, 0F, 0F, 8.0F, 11.0F, 0.0F), ModelTransform.of(0F, 1F, -4F, -0.191986F, 0F, 0F));
        p_arm_r.addChild("cloak1_r", ModelPartBuilder.create().uv(220, 51).cuboid(-4F, 0F, 0F, 8.0F, 11.0F, 0.0F), ModelTransform.of(4F, 1F, 0F, -0.191986F, -1.5708F, 0F));
        p_arm_r.addChild("cloak2_r", ModelPartBuilder.create().uv(220, 51).cuboid(-4F, 0F, 0F, 8.0F, 11.0F, 0.0F), ModelTransform.of(0F, 1F, 4F, -0.191986F, 3.14159F, 0F));
        p_arm_r.addChild("cloak3_r", ModelPartBuilder.create().uv(220, 51).cuboid(-4F, 0F, 0F, 8.0F, 11.0F, 0.0F), ModelTransform.of(-4F, 1F, 0F, -0.191986F, 1.5708F, 0F));
        p_arm_r.addChild("ruff0_r", ModelPartBuilder.create().uv(32, 107).cuboid(-4F, 0F, 0F, 8.0F, 9.0F, 0.0F), ModelTransform.of(0F, 11F, -4F, -0.15708F, 0F, 0F));
        p_arm_r.addChild("ruff1_r", ModelPartBuilder.create().uv(32, 107).cuboid(-4F, 0F, 0F, 8.0F, 9.0F, 0.0F), ModelTransform.of(4F, 11F, 0F, -0.15708F, -1.5708F, 0F));
        p_arm_r.addChild("ruff2_r", ModelPartBuilder.create().uv(32, 107).cuboid(-4F, 0F, 0F, 8.0F, 9.0F, 0.0F), ModelTransform.of(0F, 11F, 4F, -0.15708F, 3.14159F, 0F));
        p_arm_r.addChild("ruff3_r", ModelPartBuilder.create().uv(32, 107).cuboid(-4F, 0F, 0F, 8.0F, 9.0F, 0.0F), ModelTransform.of(-4F, 11F, 0F, -0.15708F, 1.5708F, 0F));
        p_fore_r.addChild("fluff0_r", ModelPartBuilder.create().uv(244, 102).cuboid(-3F, 0F, 0F, 6.0F, 9.0F, 0.0F), ModelTransform.of(0F, 6F, -3F, -0.15708F, 0F, 0F));
        p_fore_r.addChild("fluff1_r", ModelPartBuilder.create().uv(244, 102).cuboid(-3F, 0F, 0F, 6.0F, 9.0F, 0.0F), ModelTransform.of(3F, 6F, 0F, -0.15708F, -1.5708F, 0F));
        p_fore_r.addChild("fluff2_r", ModelPartBuilder.create().uv(244, 102).cuboid(-3F, 0F, 0F, 6.0F, 9.0F, 0.0F), ModelTransform.of(0F, 6F, 3F, -0.15708F, 3.14159F, 0F));
        p_fore_r.addChild("fluff3_r", ModelPartBuilder.create().uv(244, 102).cuboid(-3F, 0F, 0F, 6.0F, 9.0F, 0.0F), ModelTransform.of(-3F, 6F, 0F, -0.15708F, 1.5708F, 0F));
        ModelPartData p_hand_r = p_fore_r.addChild("hand_r", ModelPartBuilder.create().uv(48, 107).cuboid(-4F, -1F, -4F, 8.0F, 5.0F, 8.0F), ModelTransform.of(0F, 17F, 0F, -0.174533F, 0F, 0F));
        p_hand_r.addChild("finger0", ModelPartBuilder.create().uv(132, 64).cuboid(-1F, 0F, -1F, 2.0F, 5.0F, 2.0F).uv(250, 88).cuboid(-1F, 5F, -1F, 2.0F, 3.0F, 1.0F), ModelTransform.of(-3F, 3F, -3F, -0.314159F, 0F, -0.139626F));
        p_hand_l.addChild("mitten0", ModelPartBuilder.create().uv(104, 95).cuboid(-1F, 0F, -1F, 2.0F, 6.0F, 2.0F), ModelTransform.of(-3F, 5F, -3F, -0.314159F, 0F, -0.139626F));
        p_hand_r.addChild("finger1", ModelPartBuilder.create().uv(132, 64).cuboid(-1F, 0F, -1F, 2.0F, 5.0F, 2.0F).uv(250, 88).cuboid(-1F, 5F, -1F, 2.0F, 3.0F, 1.0F), ModelTransform.of(0F, 3F, -3F, -0.383972F, 0F, 0F));
        p_hand_l.addChild("mitten1", ModelPartBuilder.create().uv(104, 95).cuboid(-1F, 0F, -1F, 2.0F, 6.0F, 2.0F), ModelTransform.of(0F, 5F, -3F, -0.383972F, 0F, 0F));
        p_hand_r.addChild("finger2", ModelPartBuilder.create().uv(132, 64).cuboid(-1F, 0F, -1F, 2.0F, 5.0F, 2.0F).uv(250, 88).cuboid(-1F, 5F, -1F, 2.0F, 3.0F, 1.0F), ModelTransform.of(3F, 3F, -3F, -0.314159F, 0F, 0.139626F));
        p_hand_l.addChild("mitten2", ModelPartBuilder.create().uv(104, 95).cuboid(-1F, 0F, -1F, 2.0F, 6.0F, 2.0F), ModelTransform.of(3F, 5F, -3F, -0.314159F, 0F, 0.139626F));
        p_hand_r.addChild("finger3", ModelPartBuilder.create().uv(132, 64).cuboid(-1F, 0F, -1F, 2.0F, 5.0F, 2.0F).uv(250, 88).cuboid(-1F, 5F, -1F, 2.0F, 3.0F, 1.0F), ModelTransform.of(0F, 3F, 3F, 0.453786F, 0F, 0F));
        p_hand_l.addChild("mitten3", ModelPartBuilder.create().uv(104, 95).cuboid(-1F, 0F, -1F, 2.0F, 6.0F, 2.0F), ModelTransform.of(0F, 5F, 3F, 0.453786F, 0F, 0F));
        p_upper.addChild("horn_l", ModelPartBuilder.create().uv(152, 110).cuboid(-2F, -21F, -2F, 4.0F, 21.0F, 4.0F).uv(246, 96).cuboid(-1F, -25F, -1F, 2.0F, 4.0F, 2.0F), ModelTransform.of(6F, -23F, -2F, -0.244346F, 0F, 0.488692F));
        p_upper.addChild("horn_r", ModelPartBuilder.create().uv(192, 111).cuboid(-2F, -18F, -2F, 4.0F, 18.0F, 4.0F).uv(192, 103).cuboid(-1F, -22F, -1F, 2.0F, 4.0F, 2.0F), ModelTransform.of(-6F, -23F, -2F, -0.244346F, 0F, -0.488692F));
        p_tier1.addChild("thing_button", ModelPartBuilder.create().uv(208, 111).cuboid(-3.5F, -3.5F, -1F, 7.0F, 7.0F, 1.0F), ModelTransform.of(10F, -18F, -14F, -0.139626F, 0F, 0.20944F));
        p_tier2.addChild("thing_comb", ModelPartBuilder.create().uv(224, 111).cuboid(-2F, -6F, -1F, 4.0F, 11.0F, 1.0F), ModelTransform.of(-14F, -7F, -11F, -0.174533F, 0.558505F, -0.349066F));
        p_tier0.addChild("thing_sock", ModelPartBuilder.create().uv(234, 111).cuboid(-2F, 0F, -2F, 4.0F, 8.0F, 2.0F).uv(168, 114).cuboid(-2F, 6F, -5F, 4.0F, 2.0F, 3.0F), ModelTransform.of(-9F, -12F, -12F, -0.10472F, 0.139626F, 0.139626F));
        p_tier0.addChild("thing_block", ModelPartBuilder.create().uv(32, 120).cuboid(-3.5F, -3.5F, -3.5F, 7.0F, 7.0F, 7.0F), ModelTransform.of(13F, -9F, -13F, 0.174533F, 0.488692F, 0.349066F));
        p_tier3.addChild("thing_coin", ModelPartBuilder.create().uv(168, 119).cuboid(-3F, -3F, -1F, 6.0F, 6.0F, 1.0F), ModelTransform.of(-3F, -20F, -9.2F, -0.349066F, 0F, -0.139626F));
        p_face.addChild("chalk_moustache", ModelPartBuilder.create().uv(60, 121).cuboid(-10F, -1F, -5.6F, 20.0F, 5.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_face.addChild("chalk_glasses", ModelPartBuilder.create().uv(100, 123).cuboid(-12F, -10F, -6.6F, 24.0F, 11.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_face.addChild("chalk_freckles", ModelPartBuilder.create().uv(208, 123).cuboid(-11F, -1F, -5.6F, 22.0F, 7.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 256, 160);
    }

    static TexturedModelData bogle() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create(), ModelTransform.of(0F, 15F, 0F, 0F, 0F, 0F));
        ModelPartData p_tier0 = p_body.addChild("tier0", ModelPartBuilder.create().uv(0, 0).cuboid(-6F, -3F, -5F, 12.0F, 11.0F, 10.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_tier1 = p_body.addChild("tier1", ModelPartBuilder.create().uv(44, 0).cuboid(-5F, -10F, -4F, 10.0F, 10.0F, 8.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_tuft = p_body.addChild("tuft", ModelPartBuilder.create().uv(80, 0).cuboid(-3F, -13F, -3F, 6.0F, 5.0F, 6.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_tier0.addChild("hem_f", ModelPartBuilder.create().uv(104, 0).cuboid(-6F, 0F, 0F, 12.0F, 10.0F, 0.0F), ModelTransform.of(0F, -2F, -5F, -0.15708F, 0F, 0F));
        p_tier0.addChild("hem_l", ModelPartBuilder.create().uv(104, 10).cuboid(-5F, 0F, 0F, 10.0F, 10.0F, 0.0F), ModelTransform.of(6F, -2F, 0F, -0.15708F, -1.5708F, 0F));
        p_tier0.addChild("hem_b", ModelPartBuilder.create().uv(104, 0).cuboid(-6F, 0F, 0F, 12.0F, 10.0F, 0.0F), ModelTransform.of(0F, -2F, 5F, -0.15708F, 3.14159F, 0F));
        p_tier0.addChild("hem_r", ModelPartBuilder.create().uv(104, 10).cuboid(-5F, 0F, 0F, 10.0F, 10.0F, 0.0F), ModelTransform.of(-6F, -2F, 0F, -0.15708F, 1.5708F, 0F));
        p_tier0.addChild("hem_fl", ModelPartBuilder.create().uv(80, 11).cuboid(-3F, 0F, 0F, 6.0F, 10.0F, 0.0F), ModelTransform.of(5F, -2F, -4F, -0.20944F, -0.785398F, 0F));
        p_tier0.addChild("hem_fr", ModelPartBuilder.create().uv(80, 11).cuboid(-3F, 0F, 0F, 6.0F, 10.0F, 0.0F), ModelTransform.of(-5F, -2F, -4F, -0.20944F, 0.785398F, 0F));
        p_tier0.addChild("hem_bl", ModelPartBuilder.create().uv(80, 11).cuboid(-3F, 0F, 0F, 6.0F, 10.0F, 0.0F), ModelTransform.of(5F, -2F, 4F, -0.20944F, -2.35619F, 0F));
        p_tier0.addChild("hem_br", ModelPartBuilder.create().uv(80, 11).cuboid(-3F, 0F, 0F, 6.0F, 10.0F, 0.0F), ModelTransform.of(-5F, -2F, 4F, -0.20944F, 2.35619F, 0F));
        p_tier1.addChild("cape_f", ModelPartBuilder.create().uv(44, 18).cuboid(-5F, 0F, 0F, 10.0F, 10.0F, 0.0F), ModelTransform.of(0F, -9F, -4F, -0.296706F, 0F, 0F));
        p_tier1.addChild("cape_l", ModelPartBuilder.create().uv(64, 18).cuboid(-4F, 0F, 0F, 8.0F, 10.0F, 0.0F), ModelTransform.of(5F, -9F, 0F, -0.296706F, -1.5708F, 0F));
        p_tier1.addChild("cape_b", ModelPartBuilder.create().uv(44, 18).cuboid(-5F, 0F, 0F, 10.0F, 10.0F, 0.0F), ModelTransform.of(0F, -9F, 4F, -0.296706F, 3.14159F, 0F));
        p_tier1.addChild("cape_r", ModelPartBuilder.create().uv(64, 18).cuboid(-4F, 0F, 0F, 8.0F, 10.0F, 0.0F), ModelTransform.of(-5F, -9F, 0F, -0.296706F, 1.5708F, 0F));
        p_tier1.addChild("cape_fl", ModelPartBuilder.create().uv(92, 11).cuboid(-3F, 0F, 0F, 6.0F, 10.0F, 0.0F), ModelTransform.of(4F, -9F, -3F, -0.349066F, -0.785398F, 0F));
        p_tier1.addChild("cape_fr", ModelPartBuilder.create().uv(92, 11).cuboid(-3F, 0F, 0F, 6.0F, 10.0F, 0.0F), ModelTransform.of(-4F, -9F, -3F, -0.349066F, 0.785398F, 0F));
        p_tier1.addChild("cape_bl", ModelPartBuilder.create().uv(92, 11).cuboid(-3F, 0F, 0F, 6.0F, 10.0F, 0.0F), ModelTransform.of(4F, -9F, 3F, -0.349066F, -2.35619F, 0F));
        p_tier1.addChild("cape_br", ModelPartBuilder.create().uv(92, 11).cuboid(-3F, 0F, 0F, 6.0F, 10.0F, 0.0F), ModelTransform.of(-4F, -9F, 3F, -0.349066F, 2.35619F, 0F));
        p_tuft.addChild("comb_f", ModelPartBuilder.create().uv(104, 20).cuboid(-3F, 0F, 0F, 6.0F, 7.0F, 0.0F), ModelTransform.of(0F, -13F, -3F, -0.523599F, 0F, 0F));
        p_tuft.addChild("comb_l", ModelPartBuilder.create().uv(116, 20).cuboid(-3F, 0F, 0F, 6.0F, 7.0F, 0.0F), ModelTransform.of(3F, -13F, 0F, -0.523599F, -1.5708F, 0F));
        p_tuft.addChild("comb_b", ModelPartBuilder.create().uv(104, 20).cuboid(-3F, 0F, 0F, 6.0F, 7.0F, 0.0F), ModelTransform.of(0F, -13F, 3F, -0.523599F, 3.14159F, 0F));
        p_tuft.addChild("comb_r", ModelPartBuilder.create().uv(116, 20).cuboid(-3F, 0F, 0F, 6.0F, 7.0F, 0.0F), ModelTransform.of(-3F, -13F, 0F, -0.523599F, 1.5708F, 0F));
        p_tuft.addChild("comb_fl", ModelPartBuilder.create().uv(0, 21).cuboid(-2F, 0F, 0F, 4.0F, 7.0F, 0.0F), ModelTransform.of(2F, -13F, -2F, -0.575959F, -0.785398F, 0F));
        p_tuft.addChild("comb_fr", ModelPartBuilder.create().uv(0, 21).cuboid(-2F, 0F, 0F, 4.0F, 7.0F, 0.0F), ModelTransform.of(-2F, -13F, -2F, -0.575959F, 0.785398F, 0F));
        p_tuft.addChild("comb_bl", ModelPartBuilder.create().uv(0, 21).cuboid(-2F, 0F, 0F, 4.0F, 7.0F, 0.0F), ModelTransform.of(2F, -13F, 2F, -0.575959F, -2.35619F, 0F));
        p_tuft.addChild("comb_br", ModelPartBuilder.create().uv(0, 21).cuboid(-2F, 0F, 0F, 4.0F, 7.0F, 0.0F), ModelTransform.of(-2F, -13F, 2F, -0.575959F, 2.35619F, 0F));
        p_tuft.addChild("crest0", ModelPartBuilder.create().uv(8, 21).cuboid(-3F, -3F, 0F, 6.0F, 3.0F, 0.0F), ModelTransform.of(0F, -12.5F, -2F, 0.244346F, 0F, 0F));
        p_tuft.addChild("crest1", ModelPartBuilder.create().uv(8, 21).cuboid(-3F, -3F, 0F, 6.0F, 3.0F, 0.0F), ModelTransform.of(0F, -12.5F, 2F, 0.244346F, 3.14159F, 0F));
        p_tuft.addChild("crest2", ModelPartBuilder.create().uv(8, 21).cuboid(-3F, -3F, 0F, 6.0F, 3.0F, 0.0F), ModelTransform.of(2F, -12.5F, 0F, 0.349066F, -1.5708F, 0F));
        p_tuft.addChild("crest3", ModelPartBuilder.create().uv(8, 21).cuboid(-3F, -3F, 0F, 6.0F, 3.0F, 0.0F), ModelTransform.of(-2F, -12.5F, 0F, 0.349066F, 1.5708F, 0F));
        ModelPartData p_face = p_body.addChild("face", ModelPartBuilder.create().uv(20, 21).cuboid(-5F, -5F, -1F, 10.0F, 10.0F, 2.0F).uv(66, 28).cuboid(-4F, 2F, -2F, 8.0F, 2.0F, 1.0F), ModelTransform.of(0F, -2F, -6F, 0F, 0F, 0F));
        ModelPartData p_eye_l = p_face.addChild("eye_l", ModelPartBuilder.create().uv(80, 21).cuboid(-2F, -2F, -1F, 4.0F, 4.0F, 1.0F), ModelTransform.of(3F, -2F, -1F, 0F, 0F, 0F));
        ModelPartData p_lid_l = p_eye_l.addChild("lid_l", ModelPartBuilder.create().uv(90, 21).cuboid(-2F, -1F, -2F, 4.0F, 1.0F, 2.0F), ModelTransform.of(0F, -2F, 0F, 0F, 0F, 0F));
        p_lid_l.addChild("brow_l", ModelPartBuilder.create().uv(8, 24).cuboid(-3F, -3F, 0F, 5.0F, 3.0F, 0.0F), ModelTransform.of(0F, 0F, -2F, 0.418879F, 0F, 0F));
        p_eye_l.addChild("shut_l_a", ModelPartBuilder.create().uv(90, 24).cuboid(-2F, -2F, -2F, 4.0F, 2.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_eye_l.addChild("shut_l_b", ModelPartBuilder.create().uv(80, 26).cuboid(-2F, 0F, -2F, 4.0F, 1.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_eye_l.addChild("shut_l_c", ModelPartBuilder.create().uv(8, 27).cuboid(-2F, 1F, -2F, 4.0F, 1.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_face.addChild("cheek_l", ModelPartBuilder.create().uv(90, 27).cuboid(-2F, 0F, 0F, 4.0F, 10.0F, 0.0F), ModelTransform.of(5.4F, -4F, 0.4F, -0.20944F, -1.25664F, 0F));
        p_body.addChild("horn_l", ModelPartBuilder.create().uv(98, 27).cuboid(-1F, -8F, -1F, 2.0F, 8.0F, 2.0F).uv(124, 10).cuboid(-0.5F, -10F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(4F, -9F, -1F, -0.20944F, 0F, 0.488692F));
        ModelPartData p_arm_l = p_body.addChild("arm_l", ModelPartBuilder.create().uv(106, 27).cuboid(-2F, -1F, -2F, 3.0F, 11.0F, 3.0F), ModelTransform.of(6F, -5F, -1F, -0.20944F, 0F, -0.383972F));
        p_arm_l.addChild("cloak0_l", ModelPartBuilder.create().uv(118, 27).cuboid(-2F, 0F, 0F, 4.0F, 9.0F, 0.0F), ModelTransform.of(-0.5F, 0F, -2F, -0.226893F, 0F, 0F));
        p_arm_l.addChild("cloak1_l", ModelPartBuilder.create().uv(118, 27).cuboid(-2F, 0F, 0F, 4.0F, 9.0F, 0.0F), ModelTransform.of(1F, 0F, -0.5F, -0.226893F, -1.5708F, 0F));
        p_arm_l.addChild("cloak2_l", ModelPartBuilder.create().uv(118, 27).cuboid(-2F, 0F, 0F, 4.0F, 9.0F, 0.0F), ModelTransform.of(-0.5F, 0F, 1F, -0.226893F, 3.14159F, 0F));
        p_arm_l.addChild("cloak3_l", ModelPartBuilder.create().uv(118, 27).cuboid(-2F, 0F, 0F, 4.0F, 9.0F, 0.0F), ModelTransform.of(-2F, 0F, -0.5F, -0.226893F, 1.5708F, 0F));
        p_body.addChild("foot_l", ModelPartBuilder.create().uv(44, 28).cuboid(-2F, 0F, -6F, 4.0F, 2.0F, 7.0F), ModelTransform.of(4F, 7F, -2F, 0F, 0F, 0F));
        ModelPartData p_eye_r = p_face.addChild("eye_r", ModelPartBuilder.create().uv(80, 21).mirrored().cuboid(-2F, -2F, -1F, 4.0F, 4.0F, 1.0F).mirrored(false), ModelTransform.of(-3F, -2F, -1F, 0F, 0F, 0F));
        ModelPartData p_lid_r = p_eye_r.addChild("lid_r", ModelPartBuilder.create().uv(90, 21).mirrored().cuboid(-2F, -1F, -2F, 4.0F, 1.0F, 2.0F).mirrored(false), ModelTransform.of(0F, -2F, 0F, 0F, 0F, 0F));
        p_lid_r.addChild("brow_r", ModelPartBuilder.create().uv(8, 24).mirrored().cuboid(-3F, -3F, 0F, 5.0F, 3.0F, 0.0F).mirrored(false), ModelTransform.of(0F, 0F, -2F, 0.418879F, 0F, 0F));
        p_eye_r.addChild("shut_r_a", ModelPartBuilder.create().uv(90, 24).mirrored().cuboid(-2F, -2F, -2F, 4.0F, 2.0F, 1.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_eye_r.addChild("shut_r_b", ModelPartBuilder.create().uv(80, 26).mirrored().cuboid(-2F, 0F, -2F, 4.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_eye_r.addChild("shut_r_c", ModelPartBuilder.create().uv(8, 27).mirrored().cuboid(-2F, 1F, -2F, 4.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_face.addChild("cheek_r", ModelPartBuilder.create().uv(90, 27).mirrored().cuboid(-2F, 0F, 0F, 4.0F, 10.0F, 0.0F).mirrored(false), ModelTransform.of(-5.4F, -4F, 0.4F, -0.20944F, 1.25664F, 0F));
        p_body.addChild("horn_r", ModelPartBuilder.create().uv(0, 28).cuboid(-1F, -7F, -1F, 2.0F, 7.0F, 2.0F).uv(124, 13).cuboid(-0.5F, -9F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-4F, -9F, -1F, -0.20944F, 0F, -0.488692F));
        ModelPartData p_arm_r = p_body.addChild("arm_r", ModelPartBuilder.create().uv(106, 27).mirrored().cuboid(-2F, -1F, -2F, 3.0F, 11.0F, 3.0F).mirrored(false), ModelTransform.of(-6F, -5F, -1F, -0.20944F, 0F, 0.383972F));
        p_arm_r.addChild("cloak0_r", ModelPartBuilder.create().uv(118, 27).cuboid(-2F, 0F, 0F, 4.0F, 9.0F, 0.0F), ModelTransform.of(-0.5F, 0F, -2F, -0.226893F, 0F, 0F));
        p_arm_r.addChild("cloak1_r", ModelPartBuilder.create().uv(118, 27).cuboid(-2F, 0F, 0F, 4.0F, 9.0F, 0.0F), ModelTransform.of(1F, 0F, -0.5F, -0.226893F, -1.5708F, 0F));
        p_arm_r.addChild("cloak2_r", ModelPartBuilder.create().uv(118, 27).cuboid(-2F, 0F, 0F, 4.0F, 9.0F, 0.0F), ModelTransform.of(-0.5F, 0F, 1F, -0.226893F, 3.14159F, 0F));
        p_arm_r.addChild("cloak3_r", ModelPartBuilder.create().uv(118, 27).cuboid(-2F, 0F, 0F, 4.0F, 9.0F, 0.0F), ModelTransform.of(-2F, 0F, -0.5F, -0.226893F, 1.5708F, 0F));
        p_body.addChild("foot_r", ModelPartBuilder.create().uv(44, 28).mirrored().cuboid(-2F, 0F, -6F, 4.0F, 2.0F, 7.0F).mirrored(false), ModelTransform.of(-4F, 7F, -2F, 0F, 0F, 0F));
        ModelPartData p_jaw = p_face.addChild("jaw", ModelPartBuilder.create().uv(8, 33).cuboid(-5F, 0F, -2F, 10.0F, 2.0F, 3.0F).uv(66, 31).cuboid(-4F, -2F, -2.4F, 8.0F, 2.0F, 0.0F), ModelTransform.of(0F, 4F, 0F, 0F, 0F, 0F));
        p_jaw.addChild("beard", ModelPartBuilder.create().uv(66, 33).cuboid(-4F, 0F, 0F, 8.0F, 4.0F, 0.0F), ModelTransform.of(0F, 1F, -2F, -0.15708F, 0F, 0F));
        p_face.addChild("chalk", ModelPartBuilder.create().uv(34, 37).cuboid(-5F, 0F, -2.6F, 10.0F, 3.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 128, 64);
    }

    static TexturedModelData bogling() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create(), ModelTransform.of(0F, 20F, 0F, 0F, 0F, 0F));
        ModelPartData p_tier0 = p_body.addChild("tier0", ModelPartBuilder.create().uv(0, 0).cuboid(-4F, -2F, -3F, 8.0F, 5.0F, 6.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_tier1 = p_body.addChild("tier1", ModelPartBuilder.create().uv(28, 0).cuboid(-3F, -6F, -3F, 6.0F, 5.0F, 6.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_tuft = p_body.addChild("tuft", ModelPartBuilder.create().uv(0, 11).cuboid(-2F, -8F, -2F, 4.0F, 3.0F, 4.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_tier0.addChild("hem_f", ModelPartBuilder.create().uv(16, 11).cuboid(-4F, 0F, 0F, 8.0F, 5.0F, 0.0F), ModelTransform.of(0F, -2F, -3F, -0.174533F, 0F, 0F));
        p_tier0.addChild("hem_l", ModelPartBuilder.create().uv(52, 0).cuboid(-3F, 0F, 0F, 6.0F, 5.0F, 0.0F), ModelTransform.of(4F, -2F, 0F, -0.174533F, -1.5708F, 0F));
        p_tier0.addChild("hem_b", ModelPartBuilder.create().uv(16, 11).cuboid(-4F, 0F, 0F, 8.0F, 5.0F, 0.0F), ModelTransform.of(0F, -2F, 3F, -0.174533F, 3.14159F, 0F));
        p_tier0.addChild("hem_r", ModelPartBuilder.create().uv(52, 0).cuboid(-3F, 0F, 0F, 6.0F, 5.0F, 0.0F), ModelTransform.of(-4F, -2F, 0F, -0.174533F, 1.5708F, 0F));
        p_tier0.addChild("hem_fl", ModelPartBuilder.create().uv(52, 5).cuboid(-1.5F, 0F, 0F, 3.0F, 5.0F, 0.0F), ModelTransform.of(3F, -2F, -2F, -0.226893F, -0.785398F, 0F));
        p_tier0.addChild("hem_fr", ModelPartBuilder.create().uv(52, 5).cuboid(-1.5F, 0F, 0F, 3.0F, 5.0F, 0.0F), ModelTransform.of(-3F, -2F, -2F, -0.226893F, 0.785398F, 0F));
        p_tier0.addChild("hem_bl", ModelPartBuilder.create().uv(52, 5).cuboid(-1.5F, 0F, 0F, 3.0F, 5.0F, 0.0F), ModelTransform.of(3F, -2F, 2F, -0.226893F, -2.35619F, 0F));
        p_tier0.addChild("hem_br", ModelPartBuilder.create().uv(52, 5).cuboid(-1.5F, 0F, 0F, 3.0F, 5.0F, 0.0F), ModelTransform.of(-3F, -2F, 2F, -0.226893F, 2.35619F, 0F));
        p_tier1.addChild("cape_l", ModelPartBuilder.create().uv(52, 10).cuboid(-3F, 0F, 0F, 6.0F, 6.0F, 0.0F), ModelTransform.of(3F, -6F, 0F, -0.314159F, -1.5708F, 0F));
        p_tier1.addChild("cape_b", ModelPartBuilder.create().uv(32, 11).cuboid(-3F, 0F, 0F, 6.0F, 6.0F, 0.0F), ModelTransform.of(0F, -6F, 3F, -0.314159F, 3.14159F, 0F));
        p_tier1.addChild("cape_r", ModelPartBuilder.create().uv(52, 10).cuboid(-3F, 0F, 0F, 6.0F, 6.0F, 0.0F), ModelTransform.of(-3F, -6F, 0F, -0.314159F, 1.5708F, 0F));
        p_tier1.addChild("cape_bl", ModelPartBuilder.create().uv(44, 11).cuboid(-1.5F, 0F, 0F, 3.0F, 6.0F, 0.0F), ModelTransform.of(2F, -6F, 2F, -0.366519F, -2.35619F, 0F));
        p_tier1.addChild("cape_br", ModelPartBuilder.create().uv(44, 11).cuboid(-1.5F, 0F, 0F, 3.0F, 6.0F, 0.0F), ModelTransform.of(-2F, -6F, 2F, -0.366519F, 2.35619F, 0F));
        p_tuft.addChild("comb_f", ModelPartBuilder.create().uv(16, 16).cuboid(-2F, 0F, 0F, 4.0F, 4.0F, 0.0F), ModelTransform.of(0F, -8F, -2F, -0.523599F, 0F, 0F));
        p_tuft.addChild("comb_l", ModelPartBuilder.create().uv(24, 16).cuboid(-2F, 0F, 0F, 4.0F, 4.0F, 0.0F), ModelTransform.of(2F, -8F, 0F, -0.523599F, -1.5708F, 0F));
        p_tuft.addChild("comb_b", ModelPartBuilder.create().uv(16, 16).cuboid(-2F, 0F, 0F, 4.0F, 4.0F, 0.0F), ModelTransform.of(0F, -8F, 2F, -0.523599F, 3.14159F, 0F));
        p_tuft.addChild("comb_r", ModelPartBuilder.create().uv(24, 16).cuboid(-2F, 0F, 0F, 4.0F, 4.0F, 0.0F), ModelTransform.of(-2F, -8F, 0F, -0.523599F, 1.5708F, 0F));
        p_tuft.addChild("comb_fl", ModelPartBuilder.create().uv(58, 5).cuboid(-1F, 0F, 0F, 2.0F, 4.0F, 0.0F), ModelTransform.of(1F, -8F, -1F, -0.575959F, -0.785398F, 0F));
        p_tuft.addChild("comb_fr", ModelPartBuilder.create().uv(58, 5).cuboid(-1F, 0F, 0F, 2.0F, 4.0F, 0.0F), ModelTransform.of(-1F, -8F, -1F, -0.575959F, 0.785398F, 0F));
        p_tuft.addChild("comb_bl", ModelPartBuilder.create().uv(58, 5).cuboid(-1F, 0F, 0F, 2.0F, 4.0F, 0.0F), ModelTransform.of(1F, -8F, 1F, -0.575959F, -2.35619F, 0F));
        p_tuft.addChild("comb_br", ModelPartBuilder.create().uv(58, 5).cuboid(-1F, 0F, 0F, 2.0F, 4.0F, 0.0F), ModelTransform.of(-1F, -8F, 1F, -0.575959F, 2.35619F, 0F));
        ModelPartData p_face = p_body.addChild("face", ModelPartBuilder.create().uv(50, 16).cuboid(-3F, -3F, -1F, 6.0F, 5.0F, 1.0F), ModelTransform.of(0F, -2F, -3F, 0F, 0F, 0F));
        ModelPartData p_eye_l = p_face.addChild("eye_l", ModelPartBuilder.create(), ModelTransform.of(2F, -1F, -1F, 0F, 0F, 0F));
        p_eye_l.addChild("shut_l_a", ModelPartBuilder.create().uv(58, 9).cuboid(-1F, -1F, -0.2F, 2.0F, 1.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_eye_l.addChild("shut_l_b", ModelPartBuilder.create().uv(32, 17).cuboid(-1F, 0F, -0.2F, 2.0F, 1.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_body.addChild("horn_l", ModelPartBuilder.create().uv(36, 17).cuboid(-0.5F, -4F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(2.5F, -6F, 0F, -0.20944F, 0F, 0.453786F));
        p_body.addChild("arm_l", ModelPartBuilder.create().uv(40, 17).cuboid(-1F, 0F, -1F, 2.0F, 5.0F, 2.0F), ModelTransform.of(4F, -2F, 0F, -0.20944F, 0F, -0.349066F));
        p_body.addChild("foot_l", ModelPartBuilder.create().uv(0, 18).cuboid(-1F, 0F, -3F, 2.0F, 1.0F, 3.0F), ModelTransform.of(2F, 3F, -1F, 0F, 0F, 0F));
        ModelPartData p_eye_r = p_face.addChild("eye_r", ModelPartBuilder.create(), ModelTransform.of(-2F, -1F, -1F, 0F, 0F, 0F));
        p_eye_r.addChild("shut_r_a", ModelPartBuilder.create().uv(58, 9).mirrored().cuboid(-1F, -1F, -0.2F, 2.0F, 1.0F, 0.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_eye_r.addChild("shut_r_b", ModelPartBuilder.create().uv(32, 17).mirrored().cuboid(-1F, 0F, -0.2F, 2.0F, 1.0F, 0.0F).mirrored(false), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_body.addChild("horn_r", ModelPartBuilder.create().uv(10, 18).cuboid(-0.5F, -3F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-2.5F, -6F, 0F, -0.20944F, 0F, -0.453786F));
        p_body.addChild("arm_r", ModelPartBuilder.create().uv(40, 17).mirrored().cuboid(-1F, 0F, -1F, 2.0F, 5.0F, 2.0F).mirrored(false), ModelTransform.of(-4F, -2F, 0F, -0.20944F, 0F, 0.349066F));
        p_body.addChild("foot_r", ModelPartBuilder.create().uv(0, 18).mirrored().cuboid(-1F, 0F, -3F, 2.0F, 1.0F, 3.0F).mirrored(false), ModelTransform.of(-2F, 3F, -1F, 0F, 0F, 0F));
        p_face.addChild("jaw", ModelPartBuilder.create().uv(14, 20).cuboid(-3F, 0F, -1F, 6.0F, 1.0F, 1.0F), ModelTransform.of(0F, 2F, 0F, 0F, 0F, 0F));
        p_face.addChild("chalk", ModelPartBuilder.create().uv(0, 22).cuboid(-3F, 0F, -1.2F, 6.0F, 1.0F, 0.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 64, 32);
    }
}
