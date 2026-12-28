package com.windykindy49.dreamrift.deep.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;

/** Those whom nobody remembers, as they stood when somebody still did: a girl with a kite, a fisherman by a hole in the ice, a woman with a suitcase, one who lit the lamps of a street, and a postman. */
public final class StatueModels {
    public static final EntityModelLayer GIRL = layer("girl"), FISHER = layer("fisher"), WOMAN = layer("woman"), LAMPLIGHTER = layer("lamplighter"), POSTMAN = layer("postman"), KITE = layer("kite");

    private StatueModels() {
    }

    private static EntityModelLayer layer(String who) {
        return new EntityModelLayer(Dreamrift.id("deep_statue_" + who), "main");
    }

    public static final class Girl {
        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData root = data.getRoot();
            ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(32, 0).cuboid(-3.5F, -9.0F, -2.0F, 7.0F, 8.0F, 4.0F).uv(36, 24).cuboid(-4.5F, -2.5F, -2.5F, 9.0F, 3.0F, 5.0F).uv(0, 29).cuboid(-5.5F, 0.0F, -3.5F, 11.0F, 3.0F, 7.0F), ModelTransform.pivot(0.0F, 15.0F, 0.0F));
            body.addChild("scarf", ModelPartBuilder.create().uv(36, 32).cuboid(-3.0F, -10.6F, -3.0F, 6.0F, 2.0F, 6.0F), ModelTransform.NONE);
            body.addChild("scarf_end", ModelPartBuilder.create().uv(16, 39).cuboid(-1.0F, 0.0F, 0.0F, 2.0F, 7.0F, 1.0F), ModelTransform.of(2.2F, -9.6F, 2.6F, 0.55F, 0.0F, -0.25F));
            ModelPartData head = body.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), ModelTransform.pivot(0.0F, -10.0F, 0.0F));
            head.addChild("hat", ModelPartBuilder.create().uv(0, 16).cuboid(-4.5F, -9.0F, -4.5F, 9.0F, 4.0F, 9.0F).uv(38, 40).cuboid(-1.5F, -11.5F, -1.5F, 3.0F, 3.0F, 3.0F), ModelTransform.NONE);
            head.addChild("plait_left", ModelPartBuilder.create().uv(54, 0).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F).uv(50, 40).cuboid(-1.5F, 6.0F, -1.5F, 3.0F, 2.0F, 3.0F), ModelTransform.of(4.4F, -3.0F, 0.5F, 0.1F, 0.0F, -0.16F));
            head.addChild("plait_right", ModelPartBuilder.create().uv(54, 0).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F).uv(50, 40).cuboid(-1.5F, 6.0F, -1.5F, 3.0F, 2.0F, 3.0F), ModelTransform.of(-4.4F, -3.0F, 0.5F, 0.1F, 0.0F, 0.16F));
            ModelPartData rightArm = body.addChild("right_arm", ModelPartBuilder.create().uv(36, 12).cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F).uv(50, 45).cuboid(-1.5F, 7.0F, -1.5F, 3.0F, 2.0F, 3.0F, new Dilation(0.04F)), ModelTransform.of(-4.6F, -8.0F, 0.0F, -2.76F, 0.0F, -0.34F));
            body.addChild("left_arm", ModelPartBuilder.create().uv(36, 12).cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F).uv(50, 45).cuboid(-1.5F, 7.0F, -1.5F, 3.0F, 2.0F, 3.0F, new Dilation(0.04F)), ModelTransform.of(4.6F, -8.0F, 0.0F, 0.1F, 0.0F, -0.22F));
            ModelPartData spool = rightArm.addChild("spool", ModelPartBuilder.create().uv(22, 40).cuboid(-2.0F, -1.0F, -2.0F, 4.0F, 3.0F, 4.0F), ModelTransform.pivot(0.0F, 9.4F, 0.0F));
            root.addChild("right_leg", ModelPartBuilder.create().uv(48, 12).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F).uv(0, 39).cuboid(-1.5F, 5.0F, -2.8F, 3.0F, 3.0F, 5.0F, new Dilation(0.04F)), ModelTransform.pivot(-2.2F, 16.0F, 0.0F));
            root.addChild("left_leg", ModelPartBuilder.create().uv(48, 12).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F).uv(0, 39).cuboid(-1.5F, 5.0F, -2.8F, 3.0F, 3.0F, 5.0F, new Dilation(0.04F)), ModelTransform.pivot(2.2F, 16.0F, 0.0F));
            return TexturedModelData.of(data, 64, 64);
        }
    }

    public static final class Fisher {
        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData root = data.getRoot();
            root.addChild("box", ModelPartBuilder.create().uv(86, 0).cuboid(-5.0F, -8.0F, -4.0F, 10.0F, 8.0F, 8.0F).uv(0, 40).cuboid(-5.5F, -9.0F, -4.5F, 11.0F, 2.0F, 9.0F), ModelTransform.pivot(0.0F, 24.0F, 2.0F));
            ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(54, 0).cuboid(-5.0F, -12.0F, -3.0F, 10.0F, 12.0F, 6.0F).uv(84, 32).cuboid(-5.5F, -4.0F, -3.5F, 11.0F, 5.0F, 7.0F, new Dilation(0.04F)), ModelTransform.of(0.0F, 15.5F, 2.0F, 0.16F, 0.0F, 0.0F));
            body.addChild("collar", ModelPartBuilder.create().uv(92, 44).cuboid(-4.5F, -13.4F, -3.6F, 9.0F, 3.0F, 7.0F, new Dilation(0.04F)), ModelTransform.NONE);
            ModelPartData head = body.addChild("head", ModelPartBuilder.create().uv(86, 16).cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), ModelTransform.pivot(0.0F, -12.4F, -0.6F));
            head.addChild("beard", ModelPartBuilder.create().uv(32, 55).cuboid(-4.0F, -3.0F, -5.4F, 8.0F, 4.0F, 3.0F, new Dilation(0.04F)).uv(70, 61).cuboid(-3.0F, 1.0F, -5.0F, 6.0F, 2.0F, 2.0F), ModelTransform.NONE);
            head.addChild("nose", ModelPartBuilder.create().uv(118, 16).cuboid(-1.0F, -4.0F, -5.4F, 2.0F, 2.0F, 2.0F, new Dilation(0.08F)), ModelTransform.NONE);
            head.addChild("cap", ModelPartBuilder.create().uv(0, 27).cuboid(-4.5F, -9.5F, -4.5F, 9.0F, 4.0F, 9.0F, new Dilation(0.04F)).uv(0, 59).cuboid(-4.5F, -9.0F, -5.5F, 9.0F, 3.0F, 2.0F), ModelTransform.NONE);
            head.addChild("flap_left", ModelPartBuilder.create().uv(40, 45).cuboid(-1.0F, 0.0F, -2.5F, 2.0F, 5.0F, 5.0F), ModelTransform.of(4.6F, -5.6F, 0.4F, 0.0F, 0.0F, -0.18F));
            head.addChild("flap_right", ModelPartBuilder.create().uv(40, 45).mirrored().cuboid(-1.0F, 0.0F, -2.5F, 2.0F, 5.0F, 5.0F), ModelTransform.of(-4.6F, -5.6F, 0.4F, 0.0F, 0.0F, 0.18F));
            ModelPartData rightArm = body.addChild("right_arm", ModelPartBuilder.create().uv(36, 27).cuboid(-2.0F, -1.5F, -2.0F, 4.0F, 8.0F, 4.0F), ModelTransform.of(-6.0F, -10.0F, 0.0F, -0.75F, -0.1F, 0.12F));
            ModelPartData rightFore = rightArm.addChild("right_fore", ModelPartBuilder.create().uv(54, 45).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F).uv(108, 54).cuboid(-2.0F, 6.0F, -2.0F, 4.0F, 3.0F, 4.0F), ModelTransform.of(0.0F, 6.0F, 0.0F, -0.55F, 0.0F, -0.25F));
            ModelPartData leftArm = body.addChild("left_arm", ModelPartBuilder.create().uv(36, 27).cuboid(-2.0F, -1.5F, -2.0F, 4.0F, 8.0F, 4.0F), ModelTransform.of(6.0F, -10.0F, 0.0F, -0.5F, 0.0F, -0.1F));
            ModelPartData leftFore = leftArm.addChild("left_fore", ModelPartBuilder.create().uv(54, 45).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F).uv(108, 54).cuboid(-2.0F, 6.0F, -2.0F, 4.0F, 3.0F, 4.0F), ModelTransform.of(0.0F, 6.0F, 0.0F, -0.75F, 0.0F, 0.55F));
            rightFore.addChild("rod", ModelPartBuilder.create().uv(0, 0).cuboid(-0.5F, -0.5F, -24.0F, 1.0F, 1.0F, 26.0F).uv(0, 51).cuboid(-1.0F, -1.0F, -2.0F, 2.0F, 2.0F, 6.0F), ModelTransform.of(0.0F, 8.0F, 0.0F, 0.92F, 0.0F, 0.0F));
            root.addChild("thigh_left", ModelPartBuilder.create().uv(54, 18).cuboid(-2.5F, -2.5F, -10.0F, 5.0F, 5.0F, 10.0F), ModelTransform.of(2.9F, 17.5F, 1.0F, 0.1F, -0.12F, 0.0F));
            root.addChild("thigh_right", ModelPartBuilder.create().uv(54, 18).mirrored().cuboid(-2.5F, -2.5F, -10.0F, 5.0F, 5.0F, 10.0F), ModelTransform.of(-2.9F, 17.5F, 1.0F, 0.1F, 0.12F, 0.0F));
            root.addChild("shin_left", ModelPartBuilder.create().uv(76, 44).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F, new Dilation(0.04F)).uv(54, 55).cuboid(-2.0F, 4.0F, -4.5F, 4.0F, 3.0F, 4.0F), ModelTransform.pivot(4.0F, 17.0F, -7.5F));
            root.addChild("shin_right", ModelPartBuilder.create().uv(76, 44).mirrored().cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F, new Dilation(0.04F)).uv(54, 55).mirrored().cuboid(-2.0F, 4.0F, -4.5F, 4.0F, 3.0F, 4.0F), ModelTransform.pivot(-4.0F, 17.0F, -7.5F));
            ModelPartData bucket = root.addChild("bucket", ModelPartBuilder.create().uv(16, 51).cuboid(-3.5F, -7.0F, -3.5F, 7.0F, 7.0F, 1.0F).uv(92, 54).cuboid(-3.5F, -7.0F, 2.5F, 7.0F, 7.0F, 1.0F).uv(52, 33).cuboid(-3.5F, -7.0F, -2.5F, 1.0F, 7.0F, 5.0F).uv(64, 33).cuboid(2.5F, -7.0F, -2.5F, 1.0F, 7.0F, 5.0F).uv(70, 55).cuboid(-2.5F, -1.0F, -2.5F, 5.0F, 1.0F, 5.0F), ModelTransform.of(-12.0F, 24.0F, 0.0F, 0.0F, 0.4F, 0.0F));
            bucket.addChild("bail", ModelPartBuilder.create().uv(40, 39).cuboid(-3.0F, -5.0F, 0.0F, 6.0F, 5.0F, 0.0F, Flat.Z), ModelTransform.of(0.0F, -6.6F, 0.0F, 1.25F, 0.0F, 0.0F));
            return TexturedModelData.of(data, 128, 128);
        }
    }

    public static final class Woman {
        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData root = data.getRoot();
            ModelPartData coat = root.addChild("coat", ModelPartBuilder.create().uv(64, 0).cuboid(-4.0F, -14.0F, -2.5F, 8.0F, 11.0F, 5.0F).uv(0, 21).cuboid(-4.5F, -4.0F, -3.0F, 9.0F, 8.0F, 6.0F).uv(30, 30).cuboid(-5.0F, 3.0F, -3.5F, 10.0F, 5.0F, 7.0F), ModelTransform.pivot(0.0F, 13.0F, 0.0F));
            coat.addChild("fur", ModelPartBuilder.create().uv(0, 35).cuboid(-3.5F, -15.2F, -3.0F, 7.0F, 2.0F, 6.0F), ModelTransform.NONE);
            ModelPartData head = coat.addChild("head", ModelPartBuilder.create().uv(32, 0).cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), ModelTransform.pivot(0.0F, -14.6F, 0.0F));
            head.addChild("hair", ModelPartBuilder.create().uv(90, 15).cuboid(-4.4F, -7.0F, -2.4F, 9.0F, 7.0F, 7.0F, new Dilation(0.04F)), ModelTransform.NONE);
            head.addChild("hat", ModelPartBuilder.create().uv(84, 29).cuboid(-4.0F, -11.4F, -4.0F, 8.0F, 5.0F, 8.0F), ModelTransform.of(0.0F, 0.0F, 0.0F, -0.08F, 0.0F, 0.06F));
            head.addChild("brim", ModelPartBuilder.create().uv(32, 16).cuboid(-6.5F, -7.2F, -6.5F, 13.0F, 1.0F, 13.0F), ModelTransform.of(0.0F, 0.0F, 0.0F, -0.08F, 0.0F, 0.06F));
            ModelPartData rightArm = coat.addChild("right_arm", ModelPartBuilder.create().uv(90, 0).cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 12.0F, 3.0F).uv(102, 10).cuboid(-1.5F, 11.0F, -1.5F, 3.0F, 2.0F, 3.0F), ModelTransform.of(-5.2F, -12.6F, 0.0F, 0.02F, 0.0F, 0.06F));
            rightArm.addChild("case", ModelPartBuilder.create().uv(0, 0).cuboid(-1.5F, 2.0F, -6.0F, 4.0F, 9.0F, 12.0F).uv(116, 29).cuboid(-0.5F, 0.0F, -2.0F, 1.0F, 2.0F, 4.0F), ModelTransform.pivot(-0.6F, 12.0F, 0.0F));
            ModelPartData leftArm = coat.addChild("left_arm", ModelPartBuilder.create().uv(102, 0).cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 7.0F, 3.0F), ModelTransform.of(5.2F, -12.6F, 0.0F, -0.55F, 0.12F, -0.12F));
            leftArm.addChild("left_fore", ModelPartBuilder.create().uv(114, 0).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F).uv(64, 35).cuboid(-1.5F, 5.0F, -1.5F, 3.0F, 2.0F, 3.0F, new Dilation(0.04F)).uv(64, 30).cuboid(-2.0F, 3.6F, -2.0F, 4.0F, 1.0F, 4.0F), ModelTransform.of(0.0F, 5.4F, 0.0F, -1.55F, 0.0F, 0.75F));
            root.addChild("shoe_left", ModelPartBuilder.create().uv(114, 9).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F).uv(116, 35).cuboid(-1.5F, 1.0F, -3.5F, 3.0F, 2.0F, 3.0F), ModelTransform.pivot(2.0F, 21.0F, 0.0F));
            root.addChild("shoe_right", ModelPartBuilder.create().uv(114, 9).mirrored().cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F).uv(116, 35).mirrored().cuboid(-1.5F, 1.0F, -3.5F, 3.0F, 2.0F, 3.0F), ModelTransform.pivot(-2.0F, 21.0F, 0.0F));
            return TexturedModelData.of(data, 128, 64);
        }
    }

    public static final class Lamplighter {
        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData root = data.getRoot();
            ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(4, 0).cuboid(-4.0F, -12.0F, -2.5F, 8.0F, 13.0F, 5.0F).uv(90, 12).cuboid(-4.5F, 0.0F, -3.0F, 9.0F, 5.0F, 6.0F), ModelTransform.pivot(0.0F, 12.0F, 0.0F));
            body.addChild("apron", ModelPartBuilder.create().uv(74, 0).cuboid(-3.5F, -8.0F, -3.4F, 7.0F, 12.0F, 1.0F), ModelTransform.NONE);
            body.addChild("scarf", ModelPartBuilder.create().uv(4, 18).cuboid(-3.5F, -13.0F, -3.0F, 7.0F, 2.0F, 6.0F), ModelTransform.NONE);
            ModelPartData head = body.addChild("head", ModelPartBuilder.create().uv(30, 0).cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), ModelTransform.pivot(0.0F, -12.4F, 0.0F));
            head.addChild("cap", ModelPartBuilder.create().uv(90, 0).cuboid(-4.5F, -9.0F, -4.5F, 9.0F, 3.0F, 9.0F).uv(4, 26).cuboid(-4.0F, -6.6F, -7.0F, 8.0F, 1.0F, 3.0F), ModelTransform.NONE);
            head.addChild("whiskers", ModelPartBuilder.create().uv(86, 23).cuboid(-4.3F, -4.0F, -3.0F, 9.0F, 4.0F, 4.0F, new Dilation(0.04F)), ModelTransform.NONE);
            ModelPartData rightArm = body.addChild("right_arm", ModelPartBuilder.create().uv(62, 15).cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 7.0F, 3.0F, new Dilation(0.08F)), ModelTransform.of(-5.4F, -10.6F, 0.0F, -0.75F, 0.0F, 0.1F));
            ModelPartData rightFore = rightArm.addChild("right_fore", ModelPartBuilder.create().uv(30, 16).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F, new Dilation(0.04F)).uv(112, 23).cuboid(-1.5F, 6.0F, -1.5F, 3.0F, 2.0F, 3.0F), ModelTransform.of(0.0F, 5.6F, 0.0F, -1.05F, 0.0F, 0.0F));
            root.addChild("pole", ModelPartBuilder.create().uv(0, 0).cuboid(-0.5F, -33.0F, -0.5F, 1.0F, 45.0F, 1.0F).uv(120, 12).cuboid(-1.0F, -37.0F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.04F)).uv(120, 18).cuboid(0.5F, -34.0F, -0.5F, 3.0F, 1.0F, 1.0F).uv(58, 16).cuboid(2.5F, -33.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-5.6F, 12.0F, -9.6F, 0.05F, 0.0F, -0.04F));
            ModelPartData leftArm = body.addChild("left_arm", ModelPartBuilder.create().uv(62, 0).cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 12.0F, 3.0F, new Dilation(0.08F)).uv(74, 24).cuboid(-1.5F, 11.0F, -1.5F, 3.0F, 2.0F, 3.0F), ModelTransform.of(5.4F, -10.6F, 0.0F, 0.04F, 0.0F, -0.08F));
            leftArm.addChild("lantern", ModelPartBuilder.create().uv(42, 16).cuboid(-2.0F, 2.0F, -2.0F, 4.0F, 5.0F, 4.0F).uv(42, 25).cuboid(-2.5F, 7.0F, -2.5F, 5.0F, 1.0F, 5.0F).uv(26, 26).cuboid(-1.5F, 1.0F, -1.5F, 3.0F, 1.0F, 3.0F).uv(86, 13).cuboid(-0.5F, 3.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(0.2F, 12.4F, 0.0F, -0.04F, 0.0F, 0.08F));
            root.addChild("leg_left", ModelPartBuilder.create().uv(74, 13).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F).uv(62, 25).cuboid(-1.5F, 6.0F, -3.5F, 3.0F, 2.0F, 3.0F), ModelTransform.pivot(2.0F, 16.0F, 0.0F));
            root.addChild("leg_right", ModelPartBuilder.create().uv(74, 13).mirrored().cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F).uv(62, 25).mirrored().cuboid(-1.5F, 6.0F, -3.5F, 3.0F, 2.0F, 3.0F), ModelTransform.pivot(-2.0F, 16.0F, 0.0F));
            return TexturedModelData.of(data, 128, 64);
        }
    }

    public static final class Postman {
        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData root = data.getRoot();
            ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(18, 0).cuboid(-4.5F, -12.0F, -2.5F, 9.0F, 12.0F, 5.0F).uv(46, 16).cuboid(-5.0F, -1.0F, -3.0F, 10.0F, 6.0F, 6.0F), ModelTransform.pivot(0.0F, 12.0F, 0.0F));
            ModelPartData head = body.addChild("head", ModelPartBuilder.create().uv(46, 0).cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), ModelTransform.pivot(0.0F, -12.0F, 0.0F));
            head.addChild("cap", ModelPartBuilder.create().uv(90, 0).cuboid(-4.5F, -10.0F, -4.5F, 9.0F, 4.0F, 9.0F).uv(78, 15).cuboid(-5.0F, -10.6F, -5.0F, 10.0F, 2.0F, 10.0F).uv(90, 36).cuboid(-4.0F, -6.6F, -7.0F, 8.0F, 1.0F, 3.0F), ModelTransform.NONE);
            head.addChild("moustache", ModelPartBuilder.create().uv(90, 13).cuboid(-3.0F, -3.0F, -5.0F, 6.0F, 1.0F, 1.0F), ModelTransform.NONE);
            body.addChild("strap", ModelPartBuilder.create().uv(0, 0).cuboid(-1.0F, -8.6F, -3.2F, 2.0F, 17.0F, 7.0F), ModelTransform.of(0.0F, -4.0F, 0.0F, 0.0F, 0.0F, -0.62F));
            ModelPartData bag = body.addChild("bag", ModelPartBuilder.create().uv(18, 17).cuboid(-5.0F, 0.0F, -4.0F, 10.0F, 8.0F, 4.0F).uv(90, 27).cuboid(-5.5F, -0.6F, -4.6F, 11.0F, 4.0F, 5.0F), ModelTransform.of(6.0F, 1.0F, 0.5F, 0.0F, -1.35F, 0.0F));
            bag.addChild("letters", ModelPartBuilder.create().uv(16, 29).cuboid(-4.0F, -2.4F, -3.0F, 8.0F, 3.0F, 2.0F), ModelTransform.NONE);
            body.addChild("right_arm", ModelPartBuilder.create().uv(78, 0).cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 12.0F, 3.0F).uv(16, 34).cuboid(-1.5F, 11.0F, -1.5F, 3.0F, 2.0F, 3.0F), ModelTransform.of(-6.0F, -10.4F, 0.0F, 0.0F, 0.0F, 0.08F));
            ModelPartData leftArm = body.addChild("left_arm", ModelPartBuilder.create().uv(78, 27).cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 7.0F, 3.0F), ModelTransform.of(6.0F, -10.4F, 0.0F, -0.25F, 0.0F, -0.35F));
            leftArm.addChild("left_fore", ModelPartBuilder.create().uv(46, 28).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F, new Dilation(0.04F)).uv(28, 34).cuboid(-1.5F, 5.0F, -1.5F, 3.0F, 2.0F, 3.0F), ModelTransform.of(0.0F, 5.6F, 0.0F, -0.55F, 0.0F, 0.55F));
            root.addChild("leg_left", ModelPartBuilder.create().uv(0, 24).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F).uv(58, 28).cuboid(-2.0F, 5.0F, -3.5F, 4.0F, 3.0F, 3.0F, new Dilation(0.04F)), ModelTransform.pivot(2.4F, 16.0F, 0.0F));
            root.addChild("leg_right", ModelPartBuilder.create().uv(0, 24).mirrored().cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F).uv(58, 28).mirrored().cuboid(-2.0F, 5.0F, -3.5F, 4.0F, 3.0F, 3.0F, new Dilation(0.04F)), ModelTransform.pivot(-2.4F, 16.0F, 0.0F));
            return TexturedModelData.of(data, 128, 64);
        }
    }

    /** The kite over the girl: the line, a square of cloth on two sticks, and a tail with bows. */
    public static final class Kite {
        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData root = data.getRoot();
            root.addChild("line", ModelPartBuilder.create().uv(0, 0).cuboid(0.0F, -40.0F, 0.0F, 0.0F, 40.0F, 1.0F, Flat.X), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            ModelPartData kite = root.addChild("kite", ModelPartBuilder.create().uv(6, 0).cuboid(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 0.0F, Flat.Z).uv(6, 14).cuboid(-7.5F, -0.5F, -0.5F, 15.0F, 1.0F, 1.0F).uv(2, 0).cuboid(-0.5F, -7.5F, -0.5F, 1.0F, 15.0F, 1.0F), ModelTransform.of(0.0F, -40.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
            ModelPartData tail = root.addChild("tail", ModelPartBuilder.create().uv(34, 0).cuboid(-2.0F, 0.0F, 0.0F, 4.0F, 11.0F, 0.0F, Flat.Z), ModelTransform.pivot(0.0F, -30.0F, 0.0F));
            ModelPartData tailB = tail.addChild("tail_b", ModelPartBuilder.create().uv(42, 0).cuboid(-2.0F, 0.0F, 0.0F, 4.0F, 11.0F, 0.0F, Flat.Z), ModelTransform.pivot(0.0F, 11.0F, 0.0F));
            return TexturedModelData.of(data, 64, 64);
        }
    }
}
