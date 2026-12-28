package com.windykindy49.dreamrift.quiet.client;

import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.util.math.Direction;
import java.util.Set;

/** Written by tools/quiet_mobs.py, which draws the skins as well: the forms of whoever comes by night. Not to be edited by hand. */
final class QuietForms {
    /** (what is flat is laid twice, once for each of its faces, a hair apart) */
    private static final Set<Direction> TOP = Set.of(Direction.DOWN), UNDER = Set.of(Direction.UP), FORE = Set.of(Direction.NORTH), HIND = Set.of(Direction.SOUTH), ONE = Set.of(Direction.WEST), OTHER = Set.of(Direction.EAST);

    private QuietForms() {
    }

    static TexturedModelData mosquito() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-1.5F, -2F, -2F, 3.0F, 4.0F, 4.0F), ModelTransform.of(0F, 15F, 0F, 0F, 0F, 0F));
        ModelPartData p_head = p_body.addChild("head", ModelPartBuilder.create().uv(14, 0).cuboid(-1.5F, -1.5F, -3F, 3.0F, 3.0F, 3.0F, new Dilation(-0.03F)), ModelTransform.of(0F, 0F, -2F, 0.20944F, 0F, 0F));
        p_head.addChild("sting", ModelPartBuilder.create().uv(26, 0).cuboid(-0.5F, -0.5F, -5F, 1.0F, 1.0F, 5.0F), ModelTransform.of(0F, 1F, -3F, 0.523599F, 0F, 0F));
        p_body.addChild("belly", ModelPartBuilder.create().uv(38, 0).cuboid(-1F, -1F, 0F, 2.0F, 2.0F, 7.0F), ModelTransform.of(0F, 0F, 2F, -0.488692F, 0F, 0F));
        p_body.addChild("wing_l", ModelPartBuilder.create().uv(0, 8).cuboid(0F, -0.01F, -1F, 9.0F, 0.0F, 4.0F, TOP).cuboid(0F, 0.01F, -1F, 9.0F, 0.0F, 4.0F, UNDER), ModelTransform.of(1F, -2F, -1F, 0F, 0F, 0F));
        p_body.addChild("wing_r", ModelPartBuilder.create().uv(0, 8).mirrored().cuboid(-9F, -0.01F, -1F, 9.0F, 0.0F, 4.0F, TOP).cuboid(-9F, 0.01F, -1F, 9.0F, 0.0F, 4.0F, UNDER).mirrored(false), ModelTransform.of(-1F, -2F, -1F, 0F, 0F, 0F));
        ModelPartData p_leg0_l = p_body.addChild("leg0_l", ModelPartBuilder.create().uv(14, 6).cuboid(0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F), ModelTransform.of(1F, 1F, -1.5F, 0F, 0F, 0F));
        p_leg0_l.addChild("shin0_l", ModelPartBuilder.create().uv(26, 9).cuboid(0F, -0.5F, -0.5F, 7.0F, 1.0F, 1.0F, new Dilation(-0.03F)), ModelTransform.of(4F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_leg0_r = p_body.addChild("leg0_r", ModelPartBuilder.create().uv(14, 6).mirrored().cuboid(-4F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(-1F, 1F, -1.5F, 0F, 0F, 0F));
        p_leg0_r.addChild("shin0_r", ModelPartBuilder.create().uv(26, 9).mirrored().cuboid(-7F, -0.5F, -0.5F, 7.0F, 1.0F, 1.0F, new Dilation(-0.03F)).mirrored(false), ModelTransform.of(-4F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_leg1_l = p_body.addChild("leg1_l", ModelPartBuilder.create().uv(14, 6).cuboid(0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F), ModelTransform.of(1F, 1F, 0F, 0F, 0F, 0F));
        p_leg1_l.addChild("shin1_l", ModelPartBuilder.create().uv(26, 9).cuboid(0F, -0.5F, -0.5F, 7.0F, 1.0F, 1.0F, new Dilation(-0.03F)), ModelTransform.of(4F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_leg1_r = p_body.addChild("leg1_r", ModelPartBuilder.create().uv(14, 6).mirrored().cuboid(-4F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(-1F, 1F, 0F, 0F, 0F, 0F));
        p_leg1_r.addChild("shin1_r", ModelPartBuilder.create().uv(26, 9).mirrored().cuboid(-7F, -0.5F, -0.5F, 7.0F, 1.0F, 1.0F, new Dilation(-0.03F)).mirrored(false), ModelTransform.of(-4F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_leg2_l = p_body.addChild("leg2_l", ModelPartBuilder.create().uv(14, 6).cuboid(0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F), ModelTransform.of(1F, 1F, 1.5F, 0F, 0F, 0F));
        p_leg2_l.addChild("shin2_l", ModelPartBuilder.create().uv(26, 9).cuboid(0F, -0.5F, -0.5F, 7.0F, 1.0F, 1.0F, new Dilation(-0.03F)), ModelTransform.of(4F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_leg2_r = p_body.addChild("leg2_r", ModelPartBuilder.create().uv(14, 6).mirrored().cuboid(-4F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(-1F, 1F, 1.5F, 0F, 0F, 0F));
        p_leg2_r.addChild("shin2_r", ModelPartBuilder.create().uv(26, 9).mirrored().cuboid(-7F, -0.5F, -0.5F, 7.0F, 1.0F, 1.0F, new Dilation(-0.03F)).mirrored(false), ModelTransform.of(-4F, 0F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 64, 32);
    }

    static TexturedModelData drop() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-5F, -10F, -5F, 10.0F, 10.0F, 10.0F), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        ModelPartData p_neck = p_body.addChild("neck", ModelPartBuilder.create().uv(40, 0).cuboid(-3F, -2F, -3F, 6.0F, 2.0F, 6.0F), ModelTransform.of(0F, -10F, 0F, 0F, 0F, 0F));
        p_neck.addChild("tip", ModelPartBuilder.create().uv(40, 8).cuboid(-1F, -3F, -1F, 2.0F, 3.0F, 2.0F), ModelTransform.of(0F, -2F, 0F, 0F, 0F, 0.139626F));
        ModelPartData p_core = p_body.addChild("core", ModelPartBuilder.create().uv(40, 13).cuboid(-3F, -3F, -3F, 6.0F, 6.0F, 6.0F), ModelTransform.of(0F, -5F, 0F, 0F, 0F, 0F));
        p_core.addChild("eye_l", ModelPartBuilder.create().uv(48, 8).cuboid(-1F, -1F, -0.5F, 2.0F, 2.0F, 1.0F, new Dilation(-0.03F)), ModelTransform.of(2F, -1F, -3F, 0F, 0F, 0F));
        p_core.addChild("eye_r", ModelPartBuilder.create().uv(48, 8).mirrored().cuboid(-1F, -1F, -0.5F, 2.0F, 2.0F, 1.0F, new Dilation(-0.03F)).mirrored(false), ModelTransform.of(-2F, -1F, -3F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 64, 64);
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
        ModelPartData p_body = p_hips.addChild("body", ModelPartBuilder.create().uv(30, 0).cuboid(-4F, -9F, 1F, 8.0F, 2.0F, 1.0F), ModelTransform.of(0F, 0F, 0F, 0.10472F, 0F, 0F));
        p_body.addChild("board0", ModelPartBuilder.create().uv(0, 0).cuboid(-1.5F, -11F, 0F, 3.0F, 11.0F, 2.0F), ModelTransform.of(-3F, 0F, -1F, 0F, 0F, 0.0349066F));
        p_body.addChild("board1", ModelPartBuilder.create().uv(10, 0).cuboid(-1.5F, -12F, 0F, 3.0F, 12.0F, 2.0F), ModelTransform.of(0F, 0F, -1.5F, 0F, 0F, -0.0174533F));
        p_body.addChild("board2", ModelPartBuilder.create().uv(20, 0).cuboid(-1.5F, -11F, 0F, 3.0F, 11.0F, 2.0F), ModelTransform.of(3F, 0F, -1F, 0F, 0F, 0.0174533F));
        p_body.addChild("head", ModelPartBuilder.create().uv(48, 0).cuboid(-1F, -2F, -0.5F, 2.0F, 3.0F, 1.0F, new Dilation(-0.03F)).uv(30, 3).cuboid(-3F, -8F, -1F, 6.0F, 7.0F, 2.0F), ModelTransform.of(0F, -12F, 0F, 0F, 0F, 0.0872665F));
        ModelPartData p_arm_l = p_body.addChild("arm_l", ModelPartBuilder.create().uv(54, 0).cuboid(-1F, -1F, -0.5F, 2.0F, 9.0F, 1.0F), ModelTransform.of(5F, -10F, 0F, 0.0698132F, 0F, -0.10472F));
        p_arm_l.addChild("fore_l", ModelPartBuilder.create().uv(46, 4).cuboid(-1F, 0F, -1F, 2.0F, 11.0F, 1.0F), ModelTransform.of(0F, 8F, 0F, -0.279253F, 0F, 0.0523599F));
        ModelPartData p_leg_l = p_hips.addChild("leg_l", ModelPartBuilder.create().uv(52, 10).cuboid(-1F, 0F, -1F, 2.0F, 7.0F, 2.0F), ModelTransform.of(2F, 0F, 0F, 0F, 0F, -0.0349066F));
        ModelPartData p_shin_l = p_leg_l.addChild("shin_l", ModelPartBuilder.create().uv(30, 12).cuboid(-1F, 0F, -0.5F, 2.0F, 5.0F, 1.0F), ModelTransform.of(0F, 7F, 0F, 0F, 0F, 0.0349066F));
        p_shin_l.addChild("foot_l", ModelPartBuilder.create().uv(0, 14).cuboid(-1.5F, 0F, -4F, 3.0F, 1.0F, 6.0F), ModelTransform.of(0F, 5F, 0F, 0F, -0.139626F, 0F));
        ModelPartData p_arm_r = p_body.addChild("arm_r", ModelPartBuilder.create().uv(54, 0).mirrored().cuboid(-1F, -1F, -0.5F, 2.0F, 9.0F, 1.0F).mirrored(false), ModelTransform.of(-5F, -10F, 0F, 0.0698132F, 0F, 0.10472F));
        p_arm_r.addChild("fore_r", ModelPartBuilder.create().uv(46, 4).mirrored().cuboid(-1F, 0F, -1F, 2.0F, 11.0F, 1.0F).mirrored(false), ModelTransform.of(0F, 8F, 0F, -0.279253F, 0F, -0.0523599F));
        ModelPartData p_leg_r = p_hips.addChild("leg_r", ModelPartBuilder.create().uv(52, 10).mirrored().cuboid(-1F, 0F, -1F, 2.0F, 7.0F, 2.0F).mirrored(false), ModelTransform.of(-2F, 0F, 0F, 0F, 0F, 0.0349066F));
        ModelPartData p_shin_r = p_leg_r.addChild("shin_r", ModelPartBuilder.create().uv(30, 12).mirrored().cuboid(-1F, 0F, -0.5F, 2.0F, 5.0F, 1.0F).mirrored(false), ModelTransform.of(0F, 7F, 0F, 0F, 0F, -0.0349066F));
        p_shin_r.addChild("foot_r", ModelPartBuilder.create().uv(0, 14).mirrored().cuboid(-1.5F, 0F, -4F, 3.0F, 1.0F, 6.0F).mirrored(false), ModelTransform.of(0F, 5F, 0F, 0F, 0.139626F, 0F));
        return TexturedModelData.of(data, 64, 64);
    }

    static TexturedModelData thought() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("heart", ModelPartBuilder.create().uv(0, 0).cuboid(-3F, -3F, -3F, 6.0F, 6.0F, 6.0F), ModelTransform.of(0F, 16F, 0F, 0F, 0F, 0F));
        root.addChild("shell", ModelPartBuilder.create().uv(24, 0).cuboid(-4F, -4F, -4F, 8.0F, 8.0F, 8.0F), ModelTransform.of(0F, 16F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 64, 32);
    }

    static TexturedModelData alarm() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-4F, -4F, -2F, 8.0F, 8.0F, 4.0F).uv(24, 0).cuboid(-4F, -4F, -2F, 8.0F, 8.0F, 4.0F, new Dilation(0.4F)), ModelTransform.of(0F, 15F, 0F, 0F, 0F, 0F));
        p_body.addChild("hour", ModelPartBuilder.create().uv(48, 0).cuboid(-0.5F, -2F, -0.01F, 1.0F, 2.0F, 0.0F, FORE).cuboid(-0.5F, -2F, 0.01F, 1.0F, 2.0F, 0.0F, HIND), ModelTransform.of(0F, 0F, -2.5F, 0F, 0F, 0F));
        p_body.addChild("minute", ModelPartBuilder.create().uv(50, 0).cuboid(-0.5F, -3F, -0.01F, 1.0F, 3.0F, 0.0F, FORE).cuboid(-0.5F, -3F, 0.01F, 1.0F, 3.0F, 0.0F, HIND), ModelTransform.of(0F, 0F, -2.55F, 0F, 0F, 0F));
        p_body.addChild("bell_l", ModelPartBuilder.create().uv(48, 3).cuboid(-2F, -3F, -2F, 4.0F, 2.0F, 4.0F), ModelTransform.of(2.5F, -4F, 0F, 0F, 0F, 0.349066F));
        root.addChild("leg_l", ModelPartBuilder.create().uv(48, 9).cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F).uv(0, 12).cuboid(-1.5F, 3F, -2.5F, 3.0F, 2.0F, 4.0F), ModelTransform.of(2F, 19F, 0F, 0F, 0F, 0F));
        p_body.addChild("bell_r", ModelPartBuilder.create().uv(48, 3).mirrored().cuboid(-2F, -3F, -2F, 4.0F, 2.0F, 4.0F).mirrored(false), ModelTransform.of(-2.5F, -4F, 0F, 0F, 0F, -0.349066F));
        root.addChild("leg_r", ModelPartBuilder.create().uv(48, 9).mirrored().cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F).mirrored(false).uv(0, 12).mirrored().cuboid(-1.5F, 3F, -2.5F, 3.0F, 2.0F, 4.0F).mirrored(false), ModelTransform.of(-2F, 19F, 0F, 0F, 0F, 0F));
        p_body.addChild("hammer", ModelPartBuilder.create().uv(52, 9).cuboid(-0.5F, -4F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(0F, -4F, 0F, 0F, 0F, 0F));
        p_body.addChild("key", ModelPartBuilder.create().uv(14, 12).cuboid(-1.5F, -1F, 0F, 3.0F, 2.0F, 2.0F), ModelTransform.of(0F, 0F, 2F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 64, 32);
    }

    static TexturedModelData shadow() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-5F, -3F, -4F, 10.0F, 3.0F, 8.0F), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        ModelPartData p_back = p_body.addChild("back", ModelPartBuilder.create().uv(36, 0).cuboid(-4F, -7F, -2F, 8.0F, 7.0F, 4.0F), ModelTransform.of(0F, -3F, 2F, 0.593412F, 0F, 0F));
        p_back.addChild("head", ModelPartBuilder.create().uv(0, 11).cuboid(-3F, -6F, -3F, 6.0F, 6.0F, 6.0F), ModelTransform.of(0F, -6F, -1F, 0.767945F, 0F, 0F));
        ModelPartData p_arm_l = p_back.addChild("arm_l", ModelPartBuilder.create().uv(24, 11).cuboid(-1F, -1F, -1F, 2.0F, 10.0F, 2.0F), ModelTransform.of(4F, -6F, -1F, -1.0821F, 0F, -0.174533F));
        p_arm_l.addChild("hand_l", ModelPartBuilder.create().uv(32, 11).cuboid(-2F, 0F, -0.5F, 4.0F, 6.0F, 1.0F), ModelTransform.of(0F, 9F, 0F, 0.907571F, 0F, 0F));
        p_body.addChild("knee_l", ModelPartBuilder.create().uv(42, 11).cuboid(-1.5F, -1.5F, -7F, 3.0F, 3.0F, 8.0F), ModelTransform.of(4F, -2F, -3F, -0.349066F, -0.453786F, 0F));
        ModelPartData p_arm_r = p_back.addChild("arm_r", ModelPartBuilder.create().uv(24, 11).mirrored().cuboid(-1F, -1F, -1F, 2.0F, 10.0F, 2.0F).mirrored(false), ModelTransform.of(-4F, -6F, -1F, -1.0821F, 0F, 0.174533F));
        p_arm_r.addChild("hand_r", ModelPartBuilder.create().uv(32, 11).mirrored().cuboid(-2F, 0F, -0.5F, 4.0F, 6.0F, 1.0F).mirrored(false), ModelTransform.of(0F, 9F, 0F, 0.907571F, 0F, 0F));
        p_body.addChild("knee_r", ModelPartBuilder.create().uv(42, 11).mirrored().cuboid(-1.5F, -1.5F, -7F, 3.0F, 3.0F, 8.0F).mirrored(false), ModelTransform.of(-4F, -2F, -3F, -0.349066F, 0.453786F, 0F));
        return TexturedModelData.of(data, 64, 64);
    }

    static TexturedModelData draught() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_head = root.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-4F, -4F, -3F, 8.0F, 8.0F, 6.0F), ModelTransform.of(0F, 14F, 0F, 0F, 0F, 0F));
        p_head.addChild("cheek_l", ModelPartBuilder.create().uv(28, 0).cuboid(-1.5F, -1.5F, -1F, 3.0F, 3.0F, 2.0F, new Dilation(-0.03F)), ModelTransform.of(2.5F, 1.5F, -3F, 0F, 0F, 0F));
        p_head.addChild("lock_l", ModelPartBuilder.create().uv(38, 0).cuboid(0F, -3F, -0.01F, 6.0F, 6.0F, 0.0F, FORE).cuboid(0F, -3F, 0.01F, 6.0F, 6.0F, 0.0F, HIND), ModelTransform.of(4F, -1F, 0F, 0F, -0.314159F, 0F));
        p_head.addChild("cheek_r", ModelPartBuilder.create().uv(28, 0).mirrored().cuboid(-1.5F, -1.5F, -1F, 3.0F, 3.0F, 2.0F, new Dilation(-0.03F)).mirrored(false), ModelTransform.of(-2.5F, 1.5F, -3F, 0F, 0F, 0F));
        p_head.addChild("lock_r", ModelPartBuilder.create().uv(38, 0).mirrored().cuboid(-6F, -3F, -0.01F, 6.0F, 6.0F, 0.0F, FORE).cuboid(-6F, -3F, 0.01F, 6.0F, 6.0F, 0.0F, HIND).mirrored(false), ModelTransform.of(-4F, -1F, 0F, 0F, 0.314159F, 0F));
        p_head.addChild("lips", ModelPartBuilder.create().uv(50, 0).cuboid(-1F, -1F, -1F, 2.0F, 2.0F, 1.0F), ModelTransform.of(0F, 2F, -3F, 0F, 0F, 0F));
        p_head.addChild("tail0", ModelPartBuilder.create().uv(28, 6).cuboid(-0.01F, -2F, 0F, 0.0F, 4.0F, 14.0F, ONE).cuboid(0.01F, -2F, 0F, 0.0F, 4.0F, 14.0F, OTHER), ModelTransform.of(0F, -2F, 3F, 0.139626F, -0.279253F, 0F));
        p_head.addChild("tail1", ModelPartBuilder.create().uv(28, 6).cuboid(-0.01F, -2F, 0F, 0.0F, 4.0F, 14.0F, ONE).cuboid(0.01F, -2F, 0F, 0.0F, 4.0F, 14.0F, OTHER), ModelTransform.of(0F, 0F, 3F, -0.0698132F, 0.174533F, 0F));
        p_head.addChild("tail2", ModelPartBuilder.create().uv(28, 6).cuboid(-0.01F, -2F, 0F, 0.0F, 4.0F, 14.0F, ONE).cuboid(0.01F, -2F, 0F, 0.0F, 4.0F, 14.0F, OTHER), ModelTransform.of(0F, 3F, 3F, -0.244346F, -0.0698132F, 0F));
        return TexturedModelData.of(data, 64, 64);
    }

    static TexturedModelData cockerel() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_hips = root.addChild("hips", ModelPartBuilder.create(), ModelTransform.of(0F, 13F, 1F, 0F, 0F, 0F));
        ModelPartData p_body = p_hips.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-4F, -4F, -6F, 8.0F, 8.0F, 12.0F), ModelTransform.of(0F, -4F, 0F, -0.20944F, 0F, 0F));
        ModelPartData p_neck_a = p_body.addChild("neck_a", ModelPartBuilder.create().uv(40, 0).cuboid(-3.5F, -6F, -3.5F, 7.0F, 8.0F, 7.0F), ModelTransform.of(0F, -3F, -4F, 0.244346F, 0F, 0F));
        ModelPartData p_neck_b = p_neck_a.addChild("neck_b", ModelPartBuilder.create().uv(68, 0).cuboid(-2.5F, -6F, -2.5F, 5.0F, 6.0F, 5.0F), ModelTransform.of(0F, -5F, 0F, -0.10472F, 0F, 0F));
        ModelPartData p_head = p_neck_b.addChild("head", ModelPartBuilder.create().uv(88, 0).cuboid(-2F, -5F, -3F, 4.0F, 5.0F, 5.0F), ModelTransform.of(0F, -5F, 0F, 0.0698132F, 0F, 0F));
        p_head.addChild("beak_up", ModelPartBuilder.create().uv(106, 0).cuboid(-2F, -2F, -3F, 4.0F, 2.0F, 3.0F, new Dilation(-0.03F)), ModelTransform.of(0F, -1F, -3F, 0F, 0F, 0F));
        p_head.addChild("beak_low", ModelPartBuilder.create().uv(106, 5).cuboid(-2F, 0F, -3F, 4.0F, 1.0F, 3.0F, new Dilation(-0.03F)), ModelTransform.of(0F, -1F, -3F, 0F, 0F, 0F));
        p_head.addChild("sun", ModelPartBuilder.create().uv(120, 0).cuboid(-1F, -1F, -1F, 2.0F, 2.0F, 2.0F), ModelTransform.of(0F, -1F, -4F, 0F, 0F, 0F));
        p_head.addChild("comb", ModelPartBuilder.create().uv(106, 9).cuboid(-1F, -1F, -3F, 2.0F, 2.0F, 6.0F, new Dilation(-0.03F)).uv(120, 4).cuboid(-1F, -2F, -3F, 2.0F, 1.0F, 1.0F).uv(88, 10).cuboid(-1F, -4F, -1F, 2.0F, 3.0F, 2.0F).uv(120, 6).cuboid(-1F, -3F, 2F, 2.0F, 2.0F, 1.0F), ModelTransform.of(0F, -5F, -1F, 0F, 0F, 0F));
        p_head.addChild("wattle", ModelPartBuilder.create().uv(122, 9).cuboid(-1F, 0F, -1F, 2.0F, 3.0F, 1.0F), ModelTransform.of(0F, 0F, -3F, 0F, 0F, 0F));
        ModelPartData p_wing_l = p_body.addChild("wing_l", ModelPartBuilder.create().uv(40, 15).cuboid(0F, -1F, -2F, 7.0F, 1.0F, 9.0F), ModelTransform.of(4F, -3F, -3F, 0F, 0F, 1.46608F));
        p_wing_l.addChild("hand_l", ModelPartBuilder.create().uv(72, 15).cuboid(0F, -1F, -2F, 9.0F, 1.0F, 7.0F, new Dilation(-0.04F)), ModelTransform.of(7F, 0F, 0F, 0F, -1.69297F, 0F));
        ModelPartData p_thigh_l = p_hips.addChild("thigh_l", ModelPartBuilder.create().uv(104, 17).cuboid(-1.5F, -1F, -2F, 3.0F, 5.0F, 4.0F, new Dilation(-0.03F)), ModelTransform.of(2.5F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_shank_l = p_thigh_l.addChild("shank_l", ModelPartBuilder.create().uv(118, 17).cuboid(-1F, 0F, -1F, 2.0F, 7.0F, 2.0F), ModelTransform.of(0F, 4F, 0F, 0F, 0F, 0F));
        p_shank_l.addChild("foot_l", ModelPartBuilder.create().uv(0, 20).cuboid(-2F, -1F, -4F, 4.0F, 1.0F, 6.0F), ModelTransform.of(0F, 7F, 0F, 0F, 0F, 0F));
        ModelPartData p_wing_r = p_body.addChild("wing_r", ModelPartBuilder.create().uv(40, 15).mirrored().cuboid(-7F, -1F, -2F, 7.0F, 1.0F, 9.0F).mirrored(false), ModelTransform.of(-4F, -3F, -3F, 0F, 0F, -1.46608F));
        p_wing_r.addChild("hand_r", ModelPartBuilder.create().uv(72, 15).mirrored().cuboid(-9F, -1F, -2F, 9.0F, 1.0F, 7.0F, new Dilation(-0.04F)).mirrored(false), ModelTransform.of(-7F, 0F, 0F, 0F, 1.69297F, 0F));
        ModelPartData p_thigh_r = p_hips.addChild("thigh_r", ModelPartBuilder.create().uv(104, 17).mirrored().cuboid(-1.5F, -1F, -2F, 3.0F, 5.0F, 4.0F, new Dilation(-0.03F)).mirrored(false), ModelTransform.of(-2.5F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_shank_r = p_thigh_r.addChild("shank_r", ModelPartBuilder.create().uv(118, 17).mirrored().cuboid(-1F, 0F, -1F, 2.0F, 7.0F, 2.0F).mirrored(false), ModelTransform.of(0F, 4F, 0F, 0F, 0F, 0F));
        p_shank_r.addChild("foot_r", ModelPartBuilder.create().uv(0, 20).mirrored().cuboid(-2F, -1F, -4F, 4.0F, 1.0F, 6.0F).mirrored(false), ModelTransform.of(0F, 7F, 0F, 0F, 0F, 0F));
        ModelPartData p_tail = p_body.addChild("tail", ModelPartBuilder.create().uv(20, 20).cuboid(-2F, -1F, -2F, 4.0F, 5.0F, 4.0F), ModelTransform.of(0F, -3F, 6F, 0.20944F, 0F, 0F));
        ModelPartData p_sickle0 = p_tail.addChild("sickle0", ModelPartBuilder.create().uv(72, 23).cuboid(-1F, -1F, 0F, 2.0F, 3.0F, 10.0F), ModelTransform.of(0F, 0F, 1F, 1.36136F, 0F, 0F));
        ModelPartData p_sickle0b = p_sickle0.addChild("sickle0b", ModelPartBuilder.create().uv(36, 25).cuboid(-1F, -1F, 0F, 2.0F, 3.0F, 7.0F, new Dilation(-0.03F)), ModelTransform.of(0F, 0F, 9F, -0.872665F, 0F, 0F));
        p_sickle0b.addChild("sickle0c", ModelPartBuilder.create().uv(54, 25).cuboid(-1F, -1F, 0F, 2.0F, 2.0F, 5.0F, new Dilation(-0.06F)), ModelTransform.of(0F, 0F, 6F, -0.907571F, 0F, 0F));
        ModelPartData p_sickle1 = p_tail.addChild("sickle1", ModelPartBuilder.create().uv(72, 23).cuboid(-1F, -1F, 0F, 2.0F, 3.0F, 10.0F), ModelTransform.of(-1.5F, 0F, 1F, 0.942478F, -0.366519F, 0F));
        ModelPartData p_sickle1b = p_sickle1.addChild("sickle1b", ModelPartBuilder.create().uv(36, 25).cuboid(-1F, -1F, 0F, 2.0F, 3.0F, 7.0F, new Dilation(-0.03F)), ModelTransform.of(0F, 0F, 9F, -0.872665F, 0F, 0F));
        p_sickle1b.addChild("sickle1c", ModelPartBuilder.create().uv(54, 25).cuboid(-1F, -1F, 0F, 2.0F, 2.0F, 5.0F, new Dilation(-0.06F)), ModelTransform.of(0F, 0F, 6F, -0.907571F, 0F, 0F));
        ModelPartData p_sickle2 = p_tail.addChild("sickle2", ModelPartBuilder.create().uv(72, 23).cuboid(-1F, -1F, 0F, 2.0F, 3.0F, 10.0F), ModelTransform.of(1.5F, 0F, 1F, 0.942478F, 0.366519F, 0F));
        ModelPartData p_sickle2b = p_sickle2.addChild("sickle2b", ModelPartBuilder.create().uv(36, 25).cuboid(-1F, -1F, 0F, 2.0F, 3.0F, 7.0F, new Dilation(-0.03F)), ModelTransform.of(0F, 0F, 9F, -0.872665F, 0F, 0F));
        p_sickle2b.addChild("sickle2c", ModelPartBuilder.create().uv(54, 25).cuboid(-1F, -1F, 0F, 2.0F, 2.0F, 5.0F, new Dilation(-0.06F)), ModelTransform.of(0F, 0F, 6F, -0.907571F, 0F, 0F));
        p_head.addChild("cloth", ModelPartBuilder.create().uv(96, 26).cuboid(-3F, 0F, -5.5F, 6.0F, 8.0F, 9.0F), ModelTransform.of(0F, -8F, -1F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 128, 64);
    }

    static TexturedModelData watchman() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_hips = root.addChild("hips", ModelPartBuilder.create(), ModelTransform.of(0F, 12F, 0F, 0F, 0F, 0F));
        ModelPartData p_body = p_hips.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-4F, -12F, -3F, 8.0F, 12.0F, 6.0F).uv(28, 0).cuboid(-4F, -12F, -3F, 8.0F, 12.0F, 6.0F, new Dilation(0.5F)).uv(56, 0).cuboid(-4F, -13F, -3F, 8.0F, 3.0F, 6.0F, new Dilation(0.75F)), ModelTransform.of(0F, 0F, 0F, 0.0523599F, 0F, 0F));
        p_body.addChild("tails", ModelPartBuilder.create().uv(84, 0).cuboid(-4F, 0F, -3F, 8.0F, 8.0F, 6.0F, new Dilation(0.4F)), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_body.addChild("scarf_end", ModelPartBuilder.create().uv(112, 0).cuboid(-1F, 0F, -0.5F, 2.0F, 7.0F, 1.0F), ModelTransform.of(2F, -11F, -4F, 0F, 0F, 0F));
        ModelPartData p_head = p_body.addChild("head", ModelPartBuilder.create().uv(56, 14).cuboid(-4F, -10F, -4F, 8.0F, 10.0F, 8.0F), ModelTransform.of(0F, -12F, 0F, 0F, 0F, 0F));
        p_head.addChild("nose", ModelPartBuilder.create().uv(118, 0).cuboid(-1F, -1F, -6F, 2.0F, 4.0F, 2.0F), ModelTransform.of(0F, -2F, 0F, 0F, 0F, 0F));
        p_head.addChild("whiskers", ModelPartBuilder.create().uv(56, 9).cuboid(-4F, 0F, -1F, 8.0F, 3.0F, 1.0F), ModelTransform.of(0F, -2F, -4F, 0F, 0F, 0F));
        ModelPartData p_cap = p_head.addChild("cap", ModelPartBuilder.create().uv(88, 14).cuboid(-4F, -2F, -4F, 8.0F, 2.0F, 8.0F, new Dilation(0.6F)).uv(0, 18).cuboid(-3.5F, -5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.of(0F, -8F, 0F, 0F, 0F, 0F));
        ModelPartData p_cap_b = p_cap.addChild("cap_b", ModelPartBuilder.create().uv(28, 18).cuboid(-2F, -4F, -2F, 5.0F, 5.0F, 5.0F), ModelTransform.of(0F, -5F, 0F, -0.244346F, 0F, 0.244346F));
        ModelPartData p_cap_c = p_cap_b.addChild("cap_c", ModelPartBuilder.create().uv(88, 24).cuboid(-1F, -4F, -1F, 3.0F, 5.0F, 3.0F), ModelTransform.of(0F, -3F, 1F, -0.593412F, 0F, 0.523599F));
        p_cap_c.addChild("tassel", ModelPartBuilder.create().uv(118, 6).cuboid(-1F, -2F, -1F, 2.0F, 2.0F, 2.0F), ModelTransform.of(0.5F, -4F, 0.5F, 0F, 0F, 0F));
        ModelPartData p_arm_l = p_body.addChild("arm_l", ModelPartBuilder.create().uv(100, 24).cuboid(-2F, -2F, -2F, 4.0F, 12.0F, 4.0F), ModelTransform.of(6F, -10F, 0F, 0F, 0F, 0F));
        p_hips.addChild("leg_l", ModelPartBuilder.create().uv(0, 28).cuboid(-2F, 0F, -2F, 4.0F, 12.0F, 4.0F), ModelTransform.of(2F, 0F, 0F, 0F, 0F, 0F));
        p_body.addChild("arm_r", ModelPartBuilder.create().uv(100, 24).mirrored().cuboid(-2F, -2F, -2F, 4.0F, 12.0F, 4.0F).mirrored(false), ModelTransform.of(-6F, -10F, 0F, 0F, 0F, 0F));
        p_hips.addChild("leg_r", ModelPartBuilder.create().uv(0, 28).mirrored().cuboid(-2F, 0F, -2F, 4.0F, 12.0F, 4.0F).mirrored(false), ModelTransform.of(-2F, 0F, 0F, 0F, 0F, 0F));
        ModelPartData p_pole = p_arm_l.addChild("pole", ModelPartBuilder.create().uv(120, 10).cuboid(-0.5F, -26F, -0.5F, 1.0F, 40.0F, 1.0F).uv(16, 28).cuboid(-0.5F, -26F, -5.5F, 1.0F, 1.0F, 5.0F), ModelTransform.of(0F, 9F, 0F, 0.785398F, 0F, 0F));
        p_pole.addChild("lantern", ModelPartBuilder.create().uv(28, 28).cuboid(-2F, 2F, -2F, 4.0F, 5.0F, 4.0F).uv(74, 9).cuboid(-1F, 0F, -1F, 2.0F, 2.0F, 2.0F), ModelTransform.of(0F, -25F, -5F, 0F, 0F, 0F));
        ModelPartData p_clapper = p_body.addChild("clapper", ModelPartBuilder.create().uv(48, 18).cuboid(-0.5F, 0F, -1.5F, 1.0F, 6.0F, 3.0F), ModelTransform.of(-5F, -1F, -1F, 0F, 0F, 0.10472F));
        p_clapper.addChild("ball", ModelPartBuilder.create().uv(112, 8).cuboid(-0.5F, 0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-1F, 1F, 0F, 0F, 0F, 0F));
        ModelPartData p_cart = root.addChild("cart", ModelPartBuilder.create(), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        ModelPartData p_box = p_cart.addChild("box", ModelPartBuilder.create().uv(44, 32).cuboid(-7F, -10F, -6F, 14.0F, 10.0F, 12.0F).uv(0, 54).cuboid(-8F, -11F, -7F, 16.0F, 1.0F, 14.0F).uv(60, 54).cuboid(-8F, 0F, -7F, 16.0F, 1.0F, 14.0F), ModelTransform.of(0F, -8F, 0F, -0.0523599F, 0F, 0F));
        p_box.addChild("shaft_l", ModelPartBuilder.create().uv(0, 69).cuboid(-0.5F, -0.5F, -16F, 1.0F, 1.0F, 16.0F), ModelTransform.of(6F, 0.5F, -7F, 0.15708F, 0F, 0F));
        p_cart.addChild("wheel_l", ModelPartBuilder.create().uv(34, 69).cuboid(-1F, -7F, -3F, 2.0F, 14.0F, 6.0F).uv(50, 69).cuboid(-1F, -5F, -5F, 2.0F, 10.0F, 10.0F).uv(74, 69).cuboid(-1F, -3F, -7F, 2.0F, 6.0F, 14.0F), ModelTransform.of(9F, -7F, 0F, 0F, 0F, 0F));
        p_box.addChild("post_lf", ModelPartBuilder.create().uv(124, 10).cuboid(-0.5F, -12F, -0.5F, 1.0F, 12.0F, 1.0F), ModelTransform.of(7F, -11F, -6F, 0F, 0F, 0F));
        p_box.addChild("post_lb", ModelPartBuilder.create().uv(124, 10).cuboid(-0.5F, -12F, -0.5F, 1.0F, 12.0F, 1.0F), ModelTransform.of(7F, -11F, 6F, 0F, 0F, 0F));
        p_box.addChild("shaft_r", ModelPartBuilder.create().uv(0, 69).cuboid(-0.5F, -0.5F, -16F, 1.0F, 1.0F, 16.0F), ModelTransform.of(-6F, 0.5F, -7F, 0.15708F, 0F, 0F));
        p_cart.addChild("wheel_r", ModelPartBuilder.create().uv(34, 69).cuboid(-1F, -7F, -3F, 2.0F, 14.0F, 6.0F).uv(50, 69).cuboid(-1F, -5F, -5F, 2.0F, 10.0F, 10.0F).uv(74, 69).cuboid(-1F, -3F, -7F, 2.0F, 6.0F, 14.0F), ModelTransform.of(-9F, -7F, 0F, 0F, 0F, 0F));
        p_box.addChild("post_rf", ModelPartBuilder.create().uv(124, 10).cuboid(-0.5F, -12F, -0.5F, 1.0F, 12.0F, 1.0F), ModelTransform.of(-7F, -11F, -6F, 0F, 0F, 0F));
        p_box.addChild("post_rb", ModelPartBuilder.create().uv(124, 10).cuboid(-0.5F, -12F, -0.5F, 1.0F, 12.0F, 1.0F), ModelTransform.of(-7F, -11F, 6F, 0F, 0F, 0F));
        ModelPartData p_awning = p_box.addChild("awning", ModelPartBuilder.create().uv(0, 89).cuboid(-9F, -1F, -8F, 18.0F, 1.0F, 16.0F).uv(68, 89).cuboid(-9F, -2F, -4F, 18.0F, 1.0F, 8.0F), ModelTransform.of(0F, -23F, 0F, 0F, 0F, 0F));
        p_awning.addChild("hem0", ModelPartBuilder.create().uv(0, 44).cuboid(-9F, 0F, -0.01F, 18.0F, 3.0F, 0.0F, FORE).cuboid(-9F, 0F, 0.01F, 18.0F, 3.0F, 0.0F, HIND), ModelTransform.of(0F, 0F, -8F, 0F, 0F, 0F));
        p_awning.addChild("hem1", ModelPartBuilder.create().uv(0, 44).cuboid(-9F, 0F, -0.01F, 18.0F, 3.0F, 0.0F, FORE).cuboid(-9F, 0F, 0.01F, 18.0F, 3.0F, 0.0F, HIND), ModelTransform.of(0F, 0F, 8F, 0F, 0F, 0F));
        p_box.addChild("roll0", ModelPartBuilder.create().uv(68, 98).cuboid(-2F, -4F, -5F, 4.0F, 4.0F, 10.0F), ModelTransform.of(-5F, -11F, 0F, 0F, 0F, 0F));
        p_box.addChild("roll1", ModelPartBuilder.create().uv(96, 98).cuboid(-2F, -4F, -5F, 4.0F, 4.0F, 10.0F), ModelTransform.of(-1F, -11F, 0F, 0F, 0F, 0F));
        p_box.addChild("roll2", ModelPartBuilder.create().uv(0, 106).cuboid(-2F, -4F, -5F, 4.0F, 4.0F, 10.0F), ModelTransform.of(-3F, -15F, 0F, 0F, 0F, 0F));
        p_box.addChild("light", ModelPartBuilder.create().uv(96, 40).cuboid(-2F, -5F, -2F, 4.0F, 5.0F, 4.0F), ModelTransform.of(4F, -11F, -3F, 0F, 0F, 0F));
        p_box.addChild("sack", ModelPartBuilder.create().uv(106, 69).cuboid(-2.5F, -5F, -2.5F, 5.0F, 5.0F, 5.0F).uv(48, 27).cuboid(-1F, -7F, -1F, 2.0F, 2.0F, 2.0F), ModelTransform.of(4F, -11F, 3F, 0F, 0F, 0F));
        ModelPartData p_cat = p_awning.addChild("cat", ModelPartBuilder.create().uv(28, 106).cuboid(-4F, -4F, -3F, 8.0F, 4.0F, 6.0F), ModelTransform.of(2F, -2F, 0F, 0F, 0.488692F, 0F));
        p_cat.addChild("cat_head", ModelPartBuilder.create().uv(106, 79).cuboid(-2.5F, -2F, -4F, 5.0F, 4.0F, 4.0F, new Dilation(0.04F)).uv(112, 11).cuboid(-2.5F, -3F, -1F, 1.0F, 1.0F, 2.0F).uv(112, 11).cuboid(1.5F, -3F, -1F, 1.0F, 1.0F, 2.0F), ModelTransform.of(-3F, -2F, -2F, 0F, 0.418879F, 0F));
        p_cat.addChild("cat_tail", ModelPartBuilder.create().uv(56, 112).cuboid(-0.5F, 0F, -0.5F, 1.0F, 1.0F, 8.0F), ModelTransform.of(3F, -1F, -3F, 0F, 1.5708F, 0F));
        return TexturedModelData.of(data, 128, 128);
    }

    static TexturedModelData nightcap() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_cap = root.addChild("cap", ModelPartBuilder.create().uv(0, 0).cuboid(-4F, -2F, -4F, 8.0F, 2.0F, 8.0F, new Dilation(0.75F)).uv(32, 0).cuboid(-3.5F, -5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.of(0F, -6F, 0F, 0F, 0F, 0F));
        ModelPartData p_cap_b = p_cap.addChild("cap_b", ModelPartBuilder.create().uv(0, 10).cuboid(-2F, -4F, -2F, 5.0F, 5.0F, 5.0F), ModelTransform.of(0F, -5F, 0F, -0.244346F, 0F, 0.244346F));
        ModelPartData p_cap_c = p_cap_b.addChild("cap_c", ModelPartBuilder.create().uv(20, 10).cuboid(-1F, -4F, -1F, 3.0F, 5.0F, 3.0F), ModelTransform.of(0F, -3F, 1F, -0.593412F, 0F, 0.523599F));
        p_cap_c.addChild("tassel", ModelPartBuilder.create().uv(32, 10).cuboid(-1F, -2F, -1F, 2.0F, 2.0F, 2.0F), ModelTransform.of(0.5F, -4F, 0.5F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 64, 32);
    }

    static TexturedModelData sleep_mask() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("mask", ModelPartBuilder.create().uv(0, 0).cuboid(-4F, -6F, -4F, 8.0F, 3.0F, 8.0F, new Dilation(0.75F)), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 64, 32);
    }

    static TexturedModelData thrower() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("foot", ModelPartBuilder.create().uv(0, 0).cuboid(-5F, -2F, -5F, 10.0F, 2.0F, 10.0F).uv(40, 0).cuboid(-2F, -7F, -2F, 4.0F, 5.0F, 4.0F), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        ModelPartData p_turns = root.addChild("turns", ModelPartBuilder.create().uv(40, 9).cuboid(-3F, -3F, -3F, 6.0F, 3.0F, 6.0F), ModelTransform.of(0F, 17F, 0F, 0F, 0F, 0F));
        ModelPartData p_yoke = p_turns.addChild("yoke", ModelPartBuilder.create().uv(0, 12).cuboid(-7F, -2F, -1F, 14.0F, 2.0F, 2.0F), ModelTransform.of(0F, -3F, 0F, 0F, 0F, 0F));
        p_yoke.addChild("arm_l", ModelPartBuilder.create().uv(32, 12).cuboid(-1F, -8F, -1F, 2.0F, 8.0F, 2.0F).uv(0, 16).cuboid(-1.5F, -11F, -1.5F, 3.0F, 3.0F, 3.0F), ModelTransform.of(6F, -2F, 0F, 0F, 0F, 0F));
        p_yoke.addChild("arm_r", ModelPartBuilder.create().uv(32, 12).mirrored().cuboid(-1F, -8F, -1F, 2.0F, 8.0F, 2.0F).mirrored(false).uv(0, 16).mirrored().cuboid(-1.5F, -11F, -1.5F, 3.0F, 3.0F, 3.0F).mirrored(false), ModelTransform.of(-6F, -2F, 0F, 0F, 0F, 0F));
        p_yoke.addChild("wheel", ModelPartBuilder.create().uv(12, 16).cuboid(-0.5F, -2F, -2F, 1.0F, 4.0F, 4.0F, new Dilation(-0.04F)).uv(56, 0).cuboid(0.5F, -2F, -0.5F, 2.0F, 1.0F, 1.0F), ModelTransform.of(4F, 0F, 2F, 0F, 0F, 0F));
        p_yoke.addChild("spoon", ModelPartBuilder.create().uv(22, 16).cuboid(-1F, -7F, -0.5F, 2.0F, 7.0F, 1.0F).uv(40, 18).cuboid(-4F, -10F, -1F, 8.0F, 5.0F, 1.0F), ModelTransform.of(0F, -1F, 1F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 64, 64);
    }

    static TexturedModelData lullabox() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_legs = root.addChild("legs", ModelPartBuilder.create(), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        ModelPartData p_thigh_l = p_legs.addChild("thigh_l", ModelPartBuilder.create().uv(0, 0).cuboid(-1F, 0F, -1F, 2.0F, 3.0F, 2.0F), ModelTransform.of(3F, -7F, 1F, -0.523599F, 0F, 0F));
        ModelPartData p_shank_l = p_thigh_l.addChild("shank_l", ModelPartBuilder.create().uv(8, 0).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(0F, 3F, 0F, 0.907571F, 0F, 0F));
        p_shank_l.addChild("claw_l", ModelPartBuilder.create().uv(12, 0).cuboid(-1.5F, 0F, -3F, 3.0F, 1.0F, 4.0F), ModelTransform.of(0F, 4F, 0F, -0.383972F, 0F, 0F));
        ModelPartData p_thigh_r = p_legs.addChild("thigh_r", ModelPartBuilder.create().uv(0, 0).mirrored().cuboid(-1F, 0F, -1F, 2.0F, 3.0F, 2.0F).mirrored(false), ModelTransform.of(-3F, -7F, 1F, -0.523599F, 0F, 0F));
        ModelPartData p_shank_r = p_thigh_r.addChild("shank_r", ModelPartBuilder.create().uv(8, 0).mirrored().cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F).mirrored(false), ModelTransform.of(0F, 3F, 0F, 0.907571F, 0F, 0F));
        p_shank_r.addChild("claw_r", ModelPartBuilder.create().uv(12, 0).mirrored().cuboid(-1.5F, 0F, -3F, 3.0F, 1.0F, 4.0F).mirrored(false), ModelTransform.of(0F, 4F, 0F, -0.383972F, 0F, 0F));
        ModelPartData p_case = root.addChild("case", ModelPartBuilder.create().uv(12, 5).cuboid(-6F, -6F, -5F, 12.0F, 6.0F, 10.0F), ModelTransform.of(0F, 17F, 0F, 0F, 0F, 0F));
        p_case.addChild("lid", ModelPartBuilder.create().uv(0, 21).cuboid(-6F, -2F, -10F, 12.0F, 2.0F, 10.0F), ModelTransform.of(0F, -6F, 5F, -1.18682F, 0F, 0F));
        p_case.addChild("drum", ModelPartBuilder.create().uv(26, 0).cuboid(-3F, -1F, -1F, 6.0F, 2.0F, 2.0F), ModelTransform.of(-2F, -6F, 1F, 0F, 0F, 0F));
        ModelPartData p_stage = p_case.addChild("stage", ModelPartBuilder.create().uv(42, 0).cuboid(-1.5F, -1F, -1.5F, 3.0F, 1.0F, 3.0F), ModelTransform.of(4F, -6F, 1F, 0F, 0F, 0F));
        p_stage.addChild("moon", ModelPartBuilder.create().uv(54, 0).cuboid(-0.5F, -1F, -0.5F, 1.0F, 1.0F, 1.0F).uv(0, 6).cuboid(-2.5F, -6F, -0.5F, 5.0F, 5.0F, 1.0F), ModelTransform.of(0F, -1F, 0F, 0F, 0F, 0F));
        p_case.addChild("key", ModelPartBuilder.create().uv(58, 0).cuboid(0F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F).uv(0, 12).cuboid(1F, -1F, -2F, 1.0F, 2.0F, 4.0F), ModelTransform.of(6F, -3F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 64, 64);
    }

    static TexturedModelData chill() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_hips = root.addChild("hips", ModelPartBuilder.create(), ModelTransform.of(0F, 12F, 1F, 0F, 0F, 0F));
        ModelPartData p_thigh_l = p_hips.addChild("thigh_l", ModelPartBuilder.create().uv(0, 0).cuboid(-1.5F, 0F, -1.5F, 3.0F, 6.0F, 3.0F), ModelTransform.of(2F, 0F, 0F, -0.279253F, 0F, 0.0523599F));
        p_thigh_l.addChild("shin_l", ModelPartBuilder.create().uv(12, 0).cuboid(-1.5F, 0F, -1.5F, 3.0F, 6.0F, 3.0F), ModelTransform.of(0F, 6F, 0F, 0.314159F, 0F, -0.0698132F));
        ModelPartData p_thigh_r = p_hips.addChild("thigh_r", ModelPartBuilder.create().uv(0, 0).mirrored().cuboid(-1.5F, 0F, -1.5F, 3.0F, 6.0F, 3.0F).mirrored(false), ModelTransform.of(-2F, 0F, 0F, -0.279253F, 0F, -0.0523599F));
        p_thigh_r.addChild("shin_r", ModelPartBuilder.create().uv(12, 0).mirrored().cuboid(-1.5F, 0F, -1.5F, 3.0F, 6.0F, 3.0F).mirrored(false), ModelTransform.of(0F, 6F, 0F, 0.314159F, 0F, 0.0698132F));
        ModelPartData p_torso = p_hips.addChild("torso", ModelPartBuilder.create().uv(24, 0).cuboid(-3F, -12F, -2F, 6.0F, 12.0F, 4.0F), ModelTransform.of(0F, 1F, 0F, 0.488692F, 0F, 0F));
        p_torso.addChild("sheet", ModelPartBuilder.create().uv(0, 16).cuboid(-4F, -1F, -3F, 8.0F, 14.0F, 6.0F, new Dilation(0.25F)), ModelTransform.of(0F, -12F, 0F, 0F, 0F, 0F));
        ModelPartData p_head = p_torso.addChild("head", ModelPartBuilder.create().uv(28, 16).cuboid(-4F, -7F, -5F, 8.0F, 7.0F, 8.0F).uv(28, 31).cuboid(-4F, -7F, -5F, 8.0F, 7.0F, 8.0F, new Dilation(0.5F)), ModelTransform.of(0F, -12F, -1F, -0.314159F, 0F, 0F));
        p_head.addChild("jaw", ModelPartBuilder.create().uv(0, 36).cuboid(-3F, 0F, -4F, 6.0F, 2.0F, 6.0F, new Dilation(-0.03F)), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_head.addChild("nose", ModelPartBuilder.create().uv(44, 0).cuboid(-1F, 0F, -2F, 2.0F, 2.0F, 2.0F).uv(52, 0).cuboid(-0.5F, 2F, -2F, 1.0F, 2.0F, 1.0F), ModelTransform.of(0F, -3F, -5F, 0F, 0F, 0F));
        ModelPartData p_arm_l = p_torso.addChild("arm_l", ModelPartBuilder.create().uv(52, 3).cuboid(-1.5F, -1F, -1.5F, 3.0F, 7.0F, 3.0F), ModelTransform.of(4.5F, -10F, 0F, -0.872665F, 0F, -0.139626F));
        p_arm_l.addChild("fore_l", ModelPartBuilder.create().uv(0, 44).cuboid(-1.5F, 0F, -1.5F, 3.0F, 8.0F, 3.0F), ModelTransform.of(0F, 6F, 0F, -1.5708F, 1.0821F, 0.10472F));
        ModelPartData p_arm_r = p_torso.addChild("arm_r", ModelPartBuilder.create().uv(52, 3).mirrored().cuboid(-1.5F, -1F, -1.5F, 3.0F, 7.0F, 3.0F).mirrored(false), ModelTransform.of(-4.5F, -10F, 0F, -0.698132F, 0F, 0.139626F));
        p_arm_r.addChild("fore_r", ModelPartBuilder.create().uv(0, 44).mirrored().cuboid(-1.5F, 0F, -1.5F, 3.0F, 8.0F, 3.0F).mirrored(false), ModelTransform.of(0F, 6F, 0F, -1.5708F, -1.0821F, -0.10472F));
        return TexturedModelData.of(data, 64, 64);
    }

    static TexturedModelData moth() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-3F, -3F, -3F, 6.0F, 6.0F, 5.0F).uv(22, 0).cuboid(-3F, -3F, -3F, 6.0F, 6.0F, 3.0F, new Dilation(0.5F)), ModelTransform.of(0F, 15F, 0F, 0F, 0F, 0F));
        ModelPartData p_head = p_body.addChild("head", ModelPartBuilder.create().uv(40, 0).cuboid(-2.5F, -2F, -4F, 5.0F, 5.0F, 4.0F), ModelTransform.of(0F, 0F, -3F, 0.174533F, 0F, 0F));
        p_head.addChild("tongue", ModelPartBuilder.create().uv(58, 0).cuboid(-0.5F, 0F, -1F, 1.0F, 3.0F, 1.0F), ModelTransform.of(0F, 3F, -3F, 0F, 0F, 0F));
        p_head.addChild("horn_l", ModelPartBuilder.create().uv(22, 9).cuboid(-1F, -0.01F, -5F, 3.0F, 0.0F, 5.0F, TOP).cuboid(-1F, 0.01F, -5F, 3.0F, 0.0F, 5.0F, UNDER), ModelTransform.of(1F, -2F, -3F, -0.698132F, -0.523599F, 0F));
        p_head.addChild("horn_r", ModelPartBuilder.create().uv(22, 9).mirrored().cuboid(-2F, -0.01F, -5F, 3.0F, 0.0F, 5.0F, TOP).cuboid(-2F, 0.01F, -5F, 3.0F, 0.0F, 5.0F, UNDER).mirrored(false), ModelTransform.of(-1F, -2F, -3F, -0.698132F, 0.523599F, 0F));
        p_body.addChild("napkin", ModelPartBuilder.create().uv(38, 9).cuboid(-2.5F, 0F, -0.01F, 5.0F, 5.0F, 0.0F, FORE).cuboid(-2.5F, 0F, 0.01F, 5.0F, 5.0F, 0.0F, HIND), ModelTransform.of(0F, 2F, -4F, -0.244346F, 0F, 0F));
        p_body.addChild("belly", ModelPartBuilder.create().uv(0, 14).cuboid(-2.5F, -2.5F, 0F, 5.0F, 5.0F, 8.0F), ModelTransform.of(0F, 0F, 2F, -0.349066F, 0F, 0F));
        p_body.addChild("wing_l", ModelPartBuilder.create().uv(0, 27).cuboid(0F, -0.01F, -3F, 14.0F, 0.0F, 9.0F, TOP).cuboid(0F, 0.01F, -3F, 14.0F, 0.0F, 9.0F, UNDER), ModelTransform.of(2F, -3F, -2F, 0F, 0F, 0F));
        p_body.addChild("hind_l", ModelPartBuilder.create().uv(26, 14).cuboid(0F, -0.01F, -1F, 9.0F, 0.0F, 9.0F, TOP).cuboid(0F, 0.01F, -1F, 9.0F, 0.0F, 9.0F, UNDER), ModelTransform.of(2F, -2.5F, 1F, 0F, 0F, 0F));
        p_body.addChild("wing_r", ModelPartBuilder.create().uv(0, 27).mirrored().cuboid(-14F, -0.01F, -3F, 14.0F, 0.0F, 9.0F, TOP).cuboid(-14F, 0.01F, -3F, 14.0F, 0.0F, 9.0F, UNDER).mirrored(false), ModelTransform.of(-2F, -3F, -2F, 0F, 0F, 0F));
        p_body.addChild("hind_r", ModelPartBuilder.create().uv(26, 14).mirrored().cuboid(-9F, -0.01F, -1F, 9.0F, 0.0F, 9.0F, TOP).cuboid(-9F, 0.01F, -1F, 9.0F, 0.0F, 9.0F, UNDER).mirrored(false), ModelTransform.of(-2F, -2.5F, 1F, 0F, 0F, 0F));
        p_body.addChild("leg0_l", ModelPartBuilder.create().uv(58, 4).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(2F, 3F, -2.5F, -0.244346F, 0F, -0.418879F));
        p_body.addChild("leg0_r", ModelPartBuilder.create().uv(58, 4).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(-2F, 3F, -2.5F, -0.244346F, 0F, 0.418879F));
        p_body.addChild("leg1_l", ModelPartBuilder.create().uv(58, 4).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(2F, 3F, -0.5F, 0F, 0F, -0.418879F));
        p_body.addChild("leg1_r", ModelPartBuilder.create().uv(58, 4).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(-2F, 3F, -0.5F, 0F, 0F, 0.418879F));
        p_body.addChild("leg2_l", ModelPartBuilder.create().uv(58, 4).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(2F, 3F, 1.5F, 0.244346F, 0F, -0.418879F));
        p_body.addChild("leg2_r", ModelPartBuilder.create().uv(58, 4).cuboid(-0.5F, 0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(-2F, 3F, 1.5F, 0.244346F, 0F, 0.418879F));
        return TexturedModelData.of(data, 64, 64);
    }

    static TexturedModelData snail() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_rear = root.addChild("rear", ModelPartBuilder.create().uv(0, 0).cuboid(-3F, -3F, 0F, 6.0F, 3.0F, 5.0F), ModelTransform.of(0F, 24F, 5F, 0F, 0F, 0F));
        p_rear.addChild("tip", ModelPartBuilder.create().uv(22, 0).cuboid(-2F, -2F, 0F, 4.0F, 2.0F, 4.0F), ModelTransform.of(0F, 0F, 5F, 0F, 0F, 0F));
        root.addChild("mid", ModelPartBuilder.create().uv(38, 0).cuboid(-3F, -4F, -2F, 6.0F, 4.0F, 7.0F), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        ModelPartData p_fore = root.addChild("fore", ModelPartBuilder.create().uv(0, 8).cuboid(-3F, -4F, -5F, 6.0F, 4.0F, 5.0F), ModelTransform.of(0F, 24F, -2F, 0F, 0F, 0F));
        ModelPartData p_neck = p_fore.addChild("neck", ModelPartBuilder.create().uv(22, 11).cuboid(-2F, -2F, -5F, 4.0F, 4.0F, 6.0F), ModelTransform.of(0F, -2F, -4F, -0.523599F, 0F, 0F));
        ModelPartData p_head = p_neck.addChild("head", ModelPartBuilder.create().uv(42, 11).cuboid(-2.5F, -3F, -4F, 5.0F, 5.0F, 5.0F), ModelTransform.of(0F, 0F, -5F, 0.523599F, 0F, 0F));
        ModelPartData p_stalk_l = p_head.addChild("stalk_l", ModelPartBuilder.create().uv(0, 17).cuboid(-0.5F, -5F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(1.5F, -3F, -2F, -0.174533F, 0F, 0.314159F));
        p_stalk_l.addChild("eye_l", ModelPartBuilder.create().uv(22, 6).cuboid(-1F, -1F, -1F, 2.0F, 2.0F, 2.0F), ModelTransform.of(0F, -5F, 0F, 0F, 0F, 0F));
        ModelPartData p_stalk_r = p_head.addChild("stalk_r", ModelPartBuilder.create().uv(0, 17).mirrored().cuboid(-0.5F, -5F, -0.5F, 1.0F, 5.0F, 1.0F).mirrored(false), ModelTransform.of(-1.5F, -3F, -2F, -0.174533F, 0F, -0.314159F));
        p_stalk_r.addChild("eye_r", ModelPartBuilder.create().uv(22, 6).mirrored().cuboid(-1F, -1F, -1F, 2.0F, 2.0F, 2.0F).mirrored(false), ModelTransform.of(0F, -5F, 0F, 0F, 0F, 0F));
        ModelPartData p_shell = root.addChild("shell", ModelPartBuilder.create(), ModelTransform.of(0F, 20F, 2F, -0.0872665F, 0F, 0F));
        ModelPartData p_house = p_shell.addChild("house", ModelPartBuilder.create().uv(4, 21).cuboid(-4F, -7F, -4F, 8.0F, 7.0F, 9.0F).uv(0, 37).cuboid(-5F, -9F, -5F, 10.0F, 2.0F, 11.0F).uv(0, 50).cuboid(-3F, -11F, -5F, 6.0F, 2.0F, 11.0F).uv(38, 21).cuboid(-1F, -12F, -5F, 2.0F, 1.0F, 11.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_house.addChild("stack", ModelPartBuilder.create().uv(42, 33).cuboid(-1F, -4F, -1F, 2.0F, 5.0F, 2.0F, new Dilation(-0.03F)), ModelTransform.of(2F, -11F, 3F, 0F, 0F, 0F));
        p_house.addChild("shut_l", ModelPartBuilder.create().uv(50, 33).cuboid(-0.01F, -1F, 0F, 0.0F, 3.0F, 3.0F, ONE).cuboid(0.01F, -1F, 0F, 0.0F, 3.0F, 3.0F, OTHER), ModelTransform.of(4.1F, -4F, -1F, 0F, 0F, 0F));
        p_house.addChild("shut_r", ModelPartBuilder.create().uv(50, 33).mirrored().cuboid(0.01F, -1F, 0F, 0.0F, 3.0F, 3.0F, ONE).cuboid(-0.01F, -1F, 0F, 0.0F, 3.0F, 3.0F, OTHER).mirrored(false), ModelTransform.of(-4.1F, -4F, -1F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 64, 64);
    }

    static TexturedModelData chick() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-2.5F, -2F, -2F, 5.0F, 4.0F, 5.0F), ModelTransform.of(0F, 19F, 0F, 0F, 0F, 0F));
        ModelPartData p_head = p_body.addChild("head", ModelPartBuilder.create().uv(20, 0).cuboid(-2F, -5F, -2F, 4.0F, 5.0F, 4.0F), ModelTransform.of(0F, -1F, -2F, 0F, 0F, 0F));
        p_head.addChild("beak", ModelPartBuilder.create().uv(36, 0).cuboid(-1F, 0F, -2F, 2.0F, 1.0F, 2.0F), ModelTransform.of(0F, -3F, -2F, 0F, 0F, 0F));
        p_head.addChild("low", ModelPartBuilder.create().uv(44, 0).cuboid(-1F, 0F, -1F, 2.0F, 1.0F, 1.0F), ModelTransform.of(0F, -2F, -2F, 0F, 0F, 0F));
        p_head.addChild("cap", ModelPartBuilder.create().uv(44, 2).cuboid(-2.5F, -3F, -2.5F, 5.0F, 4.0F, 5.0F), ModelTransform.of(0F, -4F, 0F, -0.10472F, 0F, 0.10472F));
        p_body.addChild("wing_l", ModelPartBuilder.create().uv(36, 3).cuboid(0F, 0F, -1F, 1.0F, 3.0F, 3.0F), ModelTransform.of(2.5F, -2F, 0F, 0F, 0F, 0F));
        p_body.addChild("leg_l", ModelPartBuilder.create().uv(0, 9).cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F).uv(4, 9).cuboid(-1.5F, 2.99F, -2F, 3.0F, 0.0F, 3.0F, TOP).cuboid(-1.5F, 3.01F, -2F, 3.0F, 0.0F, 3.0F, UNDER), ModelTransform.of(1.5F, 2F, 1F, 0F, 0F, 0F));
        p_body.addChild("wing_r", ModelPartBuilder.create().uv(36, 3).mirrored().cuboid(-1F, 0F, -1F, 1.0F, 3.0F, 3.0F).mirrored(false), ModelTransform.of(-2.5F, -2F, 0F, 0F, 0F, 0F));
        p_body.addChild("leg_r", ModelPartBuilder.create().uv(0, 9).mirrored().cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F).mirrored(false).uv(4, 9).mirrored().cuboid(-1.5F, 2.99F, -2F, 3.0F, 0.0F, 3.0F, TOP).cuboid(-1.5F, 3.01F, -2F, 3.0F, 0.0F, 3.0F, UNDER).mirrored(false), ModelTransform.of(-1.5F, 2F, 1F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 64, 32);
    }

    static TexturedModelData plush() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_hips = root.addChild("hips", ModelPartBuilder.create(), ModelTransform.of(0F, 14F, 0F, 0F, 0F, 0F));
        ModelPartData p_body = p_hips.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-8.5F, -13F, -5.5F, 17.0F, 13.0F, 11.0F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        p_body.addChild("head", ModelPartBuilder.create().uv(56, 0).cuboid(-5.5F, -10F, -5F, 11.0F, 10.0F, 9.0F).uv(96, 0).cuboid(-1.5F, -5F, -8F, 3.0F, 5.0F, 3.0F), ModelTransform.of(0F, -13F, -1F, 0F, 0F, 0F));
        p_body.addChild("arm_l", ModelPartBuilder.create().uv(96, 8).cuboid(-2.5F, -2F, -3F, 5.0F, 18.0F, 6.0F), ModelTransform.of(11F, -11F, 0F, 0F, 0F, 0F));
        p_hips.addChild("leg_l", ModelPartBuilder.create().uv(56, 19).cuboid(-3.5F, 0F, -3.5F, 7.0F, 10.0F, 7.0F), ModelTransform.of(4.5F, 0F, 0F, 0F, 0F, 0F));
        p_body.addChild("arm_r", ModelPartBuilder.create().uv(0, 24).cuboid(-2.5F, -2F, -3F, 5.0F, 18.0F, 6.0F), ModelTransform.of(-11F, -11F, 0F, 0F, 0F, 0F));
        p_hips.addChild("leg_r", ModelPartBuilder.create().uv(22, 24).cuboid(-3.5F, 0F, -3.5F, 7.0F, 10.0F, 7.0F), ModelTransform.of(-4.5F, 0F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 128, 128);
    }

    static TexturedModelData heart() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_heart = root.addChild("heart", ModelPartBuilder.create().uv(0, 0).cuboid(-1F, -2F, -2F, 2.0F, 5.0F, 4.0F), ModelTransform.of(0F, 16F, 0F, 0F, 0F, 0F));
        ModelPartData p_large = p_heart.addChild("large", ModelPartBuilder.create().uv(12, 0).cuboid(-2.5F, -3.2F, -3F, 5.0F, 7.0F, 6.0F), ModelTransform.of(-1.9F, -0.2F, 0F, 0F, 0.174533F, -0.20944F));
        ModelPartData p_small = p_heart.addChild("small", ModelPartBuilder.create().uv(34, 0).cuboid(-2F, -2.6F, -2.5F, 4.0F, 5.0F, 5.0F), ModelTransform.of(2.3F, -0.7F, 0.3F, 0F, -0.244346F, 0.296706F));
        p_large.addChild("tip", ModelPartBuilder.create().uv(52, 0).cuboid(-1.5F, 0F, -1.5F, 3.0F, 2.0F, 3.0F), ModelTransform.of(0.7F, 3.5F, 0F, 0F, 0F, -0.139626F));
        p_large.addChild("ear_l", ModelPartBuilder.create().uv(52, 5).cuboid(-1.8F, -1.2F, -1.5F, 3.0F, 2.0F, 3.0F), ModelTransform.of(-0.4F, -3F, -0.6F, 0F, 0F, -0.15708F));
        p_small.addChild("ear_s", ModelPartBuilder.create().uv(0, 9).cuboid(-1F, -1.3F, -1.5F, 2.0F, 2.0F, 3.0F), ModelTransform.of(0.6F, -2.4F, -0.6F, 0F, 0F, 0.20944F));
        ModelPartData p_arch_0 = p_heart.addChild("arch_0", ModelPartBuilder.create().uv(34, 10).cuboid(-1F, -2F, -0.5F, 2.0F, 2.0F, 1.0F).uv(40, 10).cuboid(-0.5F, -1.98F, -1F, 1.0F, 2.0F, 2.0F), ModelTransform.of(-0.3F, -2.6F, 0.2F, 0.10472F, 0F, 0.139626F));
        ModelPartData p_arch_1 = p_arch_0.addChild("arch_1", ModelPartBuilder.create().uv(46, 10).cuboid(-1F, -2F, -0.5F, 2.0F, 2.0F, 1.0F, new Dilation(-0.05F)).uv(52, 10).cuboid(-0.5F, -1.98F, -1F, 1.0F, 2.0F, 2.0F, new Dilation(-0.05F)), ModelTransform.of(0F, -1.55F, 0F, 0F, 0F, 0.733038F));
        p_arch_1.addChild("arch_2", ModelPartBuilder.create().uv(58, 10).cuboid(-1F, -3F, -0.5F, 2.0F, 3.0F, 1.0F, new Dilation(-0.1F)).uv(10, 13).cuboid(-0.5F, -2.98F, -1F, 1.0F, 3.0F, 2.0F, new Dilation(-0.1F)), ModelTransform.of(0F, -1.55F, 0F, 0F, 0F, 0.802851F));
        ModelPartData p_bough_0 = p_heart.addChild("bough_0", ModelPartBuilder.create().uv(16, 13).cuboid(-1F, -2F, -0.5F, 2.0F, 2.0F, 1.0F).uv(22, 13).cuboid(-0.5F, -1.98F, -1F, 1.0F, 2.0F, 2.0F), ModelTransform.of(1.3F, -2.2F, 0.9F, -0.279253F, 0F, 0.279253F));
        p_bough_0.addChild("bough_1", ModelPartBuilder.create().uv(28, 13).cuboid(-1F, -2F, -0.5F, 2.0F, 2.0F, 1.0F, new Dilation(-0.05F)).uv(34, 13).cuboid(-0.5F, -1.98F, -1F, 1.0F, 2.0F, 2.0F, new Dilation(-0.05F)), ModelTransform.of(0F, -1.55F, 0F, -0.314159F, 0F, 0.593412F));
        return TexturedModelData.of(data, 64, 32);
    }

    static TexturedModelData thief() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-3F, 0F, -2F, 6.0F, 8.0F, 4.0F), ModelTransform.of(0F, 13F, 0F, 0F, 0F, 0F));
        ModelPartData p_head = p_body.addChild("head", ModelPartBuilder.create().uv(20, 0).cuboid(-3F, -7F, -3F, 6.0F, 7.0F, 6.0F, new Dilation(-0.03F)).uv(0, 13).cuboid(-3F, -7F, -3F, 6.0F, 7.0F, 6.0F, new Dilation(0.5F)).uv(44, 0).cuboid(-1F, -3F, -5F, 2.0F, 3.0F, 2.0F), ModelTransform.of(0F, 0F, -0.5F, 0F, 0F, 0F));
        p_head.addChild("tail", ModelPartBuilder.create().uv(52, 0).cuboid(-1.5F, 0F, 0F, 3.0F, 5.0F, 2.0F), ModelTransform.of(0F, -6F, 3F, 0F, 0F, 0F));
        p_body.addChild("arm_l", ModelPartBuilder.create().uv(44, 5).cuboid(-1F, -1F, -1F, 2.0F, 7.0F, 2.0F), ModelTransform.of(4F, 1F, 0F, 0F, 0F, 0F));
        root.addChild("leg_l", ModelPartBuilder.create().uv(52, 7).cuboid(-1F, 0F, -1F, 2.0F, 3.0F, 2.0F), ModelTransform.of(1.5F, 21F, 0F, 0F, 0F, 0F));
        p_body.addChild("arm_r", ModelPartBuilder.create().uv(52, 12).cuboid(-1F, -1F, -1F, 2.0F, 7.0F, 2.0F), ModelTransform.of(-4F, 1F, 0F, 0F, 0F, 0F));
        root.addChild("leg_r", ModelPartBuilder.create().uv(24, 13).cuboid(-1F, 0F, -1F, 2.0F, 3.0F, 2.0F), ModelTransform.of(-1.5F, 21F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 64, 32);
    }

    static TexturedModelData magpie() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-2F, -2F, -4F, 4.0F, 4.0F, 6.0F).uv(20, 0).cuboid(-1.5F, -1.8F, 2F, 3.0F, 3.0F, 2.0F, new Dilation(0.06F)), ModelTransform.of(0F, 19F, 0F, 0F, 0F, 0F));
        p_body.addChild("head", ModelPartBuilder.create().uv(30, 0).cuboid(-1.5F, -3F, -2F, 3.0F, 3.0F, 3.0F).uv(42, 0).cuboid(-0.5F, -2F, -4F, 1.0F, 1.0F, 2.0F), ModelTransform.of(0F, -1F, -4F, 0F, 0F, 0F));
        p_body.addChild("tail", ModelPartBuilder.create().uv(42, 3).cuboid(-1.5F, 0F, 0F, 3.0F, 1.0F, 6.0F).uv(20, 6).cuboid(-0.5F, 0.1F, 4F, 1.0F, 1.0F, 5.0F), ModelTransform.of(0F, -1F, 3F, -0.139626F, 0F, 0F));
        p_body.addChild("wing_l", ModelPartBuilder.create().uv(0, 10).cuboid(0F, 0F, -1F, 1.0F, 4.0F, 6.0F), ModelTransform.of(2F, -2F, -2F, 0F, 0F, 0F));
        p_body.addChild("leg_l", ModelPartBuilder.create().uv(60, 0).cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(1F, 2F, 0F, 0F, 0F, 0F));
        p_body.addChild("wing_r", ModelPartBuilder.create().uv(32, 10).cuboid(-1F, 0F, -1F, 1.0F, 4.0F, 6.0F), ModelTransform.of(-2F, -2F, -2F, 0F, 0F, 0F));
        p_body.addChild("leg_r", ModelPartBuilder.create().uv(60, 4).cuboid(-0.5F, 0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-1F, 2F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 64, 32);
    }

    static TexturedModelData moon_moth() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-2.5F, -2.5F, -3F, 5.0F, 5.0F, 6.0F).uv(22, 0).cuboid(-3F, -3F, -3.4F, 6.0F, 6.0F, 3.0F), ModelTransform.of(0F, 19F, 0F, 0F, 0F, 0F));
        ModelPartData p_head = p_body.addChild("head", ModelPartBuilder.create().uv(40, 0).cuboid(-2F, -2F, -3F, 4.0F, 3.0F, 3.0F), ModelTransform.of(0F, -0.5F, -3F, 0F, 0F, 0F));
        p_body.addChild("tail", ModelPartBuilder.create().uv(54, 0).cuboid(-2F, -2F, 0F, 4.0F, 4.0F, 5.0F).uv(72, 0).cuboid(-1.5F, -1.6F, 5F, 3.0F, 3.0F, 3.0F), ModelTransform.of(0F, -0.5F, 3F, 0F, 0F, 0F));
        p_head.addChild("feeler_l", ModelPartBuilder.create().uv(84, 0).cuboid(0F, -0.01F, -4F, 5.0F, 0.0F, 4.0F, TOP).cuboid(0F, 0.01F, -4F, 5.0F, 0.0F, 4.0F, UNDER), ModelTransform.of(1F, -2F, -2F, 0F, 0F, 0F));
        p_body.addChild("fore_l", ModelPartBuilder.create().uv(22, 9).cuboid(0F, -0.01F, -5F, 18.0F, 0.0F, 12.0F, TOP).cuboid(0F, 0.01F, -5F, 18.0F, 0.0F, 12.0F, UNDER), ModelTransform.of(2F, -2F, -1F, 0F, 0F, 0F));
        p_body.addChild("hind_l", ModelPartBuilder.create().uv(0, 21).cuboid(0F, -0.01F, -2F, 12.0F, 0.0F, 20.0F, TOP).cuboid(0F, 0.01F, -2F, 12.0F, 0.0F, 20.0F, UNDER), ModelTransform.of(2F, -1.8F, 2F, 0F, 0F, 0F));
        p_head.addChild("feeler_r", ModelPartBuilder.create().uv(102, 0).cuboid(-5F, -0.01F, -4F, 5.0F, 0.0F, 4.0F, TOP).cuboid(-5F, 0.01F, -4F, 5.0F, 0.0F, 4.0F, UNDER), ModelTransform.of(-1F, -2F, -2F, 0F, 0F, 0F));
        p_body.addChild("fore_r", ModelPartBuilder.create().uv(64, 21).cuboid(-18F, -0.01F, -5F, 18.0F, 0.0F, 12.0F, TOP).cuboid(-18F, 0.01F, -5F, 18.0F, 0.0F, 12.0F, UNDER), ModelTransform.of(-2F, -2F, -1F, 0F, 0F, 0F));
        p_body.addChild("hind_r", ModelPartBuilder.create().uv(64, 33).cuboid(-12F, -0.01F, -2F, 12.0F, 0.0F, 20.0F, TOP).cuboid(-12F, 0.01F, -2F, 12.0F, 0.0F, 20.0F, UNDER), ModelTransform.of(-2F, -1.8F, 2F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 128, 64);
    }

    static TexturedModelData sack() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData p_sack = root.addChild("sack", ModelPartBuilder.create().uv(0, 0).cuboid(-7F, -9F, -6F, 14.0F, 9.0F, 12.0F).uv(52, 0).cuboid(-5.5F, -12F, -4.5F, 11.0F, 3.0F, 9.0F), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        p_sack.addChild("rim_front", ModelPartBuilder.create().uv(52, 12).cuboid(-6F, -4F, -0.5F, 12.0F, 4.0F, 1.0F), ModelTransform.of(0F, -11.5F, -4.5F, 0.523599F, 0F, 0F));
        p_sack.addChild("rim_back", ModelPartBuilder.create().uv(52, 17).cuboid(-6F, -4F, -0.5F, 12.0F, 4.0F, 1.0F), ModelTransform.of(0F, -11.5F, 4.5F, -0.453786F, 0F, 0F));
        p_sack.addChild("rim_left", ModelPartBuilder.create().uv(0, 21).cuboid(-0.5F, -4F, -5F, 1.0F, 4.0F, 10.0F), ModelTransform.of(5.5F, -11.5F, 0F, 0F, 0F, 0.488692F));
        p_sack.addChild("rim_right", ModelPartBuilder.create().uv(22, 21).cuboid(-0.5F, -4F, -5F, 1.0F, 4.0F, 10.0F), ModelTransform.of(-5.5F, -11.5F, 0F, 0F, 0F, -0.558505F));
        ModelPartData p_sand = p_sack.addChild("sand", ModelPartBuilder.create().uv(44, 22).cuboid(-6F, 0F, -5F, 12.0F, 2.0F, 10.0F, new Dilation(-0.06F)), ModelTransform.of(0F, -14F, 0F, 0F, 0F, 0F));
        p_sand.addChild("mound", ModelPartBuilder.create().uv(44, 34).cuboid(-3.5F, -1.4F, -3.5F, 7.0F, 2.0F, 7.0F), ModelTransform.of(0.4F, 0F, -0.2F, 0F, 0.785398F, 0F));
        p_sand.addChild("peak", ModelPartBuilder.create().uv(72, 34).cuboid(-2.5F, -1.6F, -2.5F, 5.0F, 2.0F, 5.0F), ModelTransform.of(-0.3F, -1.4F, 0.3F, 0F, 0.314159F, 0F));
        return TexturedModelData.of(data, 96, 64);
    }

    static TexturedModelData flag() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("flag", ModelPartBuilder.create().uv(0, 0).cuboid(-1F, -9F, -1F, 1.0F, 9.0F, 1.0F).uv(4, 0).cuboid(0F, -9F, -1F, 7.0F, 5.0F, 1.0F), ModelTransform.of(0F, 24F, 0F, 0F, 0F, 0F));
        return TexturedModelData.of(data, 32, 16);
    }
}
