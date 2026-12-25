package com.windykindy49.dreamrift.deep.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.math.MathHelper;

/**
 * The fallen whale: the bones of the sky whale (client/model/SkyWhaleModel), of its length and breadth and drawn at half size like it. Seventeen vertebrae, five
 * pairs of ribs one can walk between, the skull with its snout in the silt, hands and flukes spread on the ground; and a garden on it all.
 */
public final class FallenWhaleModel {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("deep_fallen_whale"), "main");
    public static final int RIBS = 5, BLOOMS = 7;
    public final ModelPart root;
    private final ModelPart skull, moss;
    private final ModelPart[] tufts = new ModelPart[RIBS], blooms = new ModelPart[BLOOMS], weeds = new ModelPart[6], sprigs = new ModelPart[5], left = new ModelPart[RIBS], right = new ModelPart[RIBS];

    public FallenWhaleModel(ModelPart part) {
        this.root = part;
        this.skull = part.getChild("skull");
        this.moss = part.getChild("moss");
        for (int i = 0; i < RIBS; i++) {
            this.tufts[i] = part.getChild("tuft" + i);
            this.sprigs[i] = part.getChild("sprig" + i);
            this.left[i] = part.getChild("left_rib" + i + "a");
            this.right[i] = part.getChild("right_rib" + i + "a");
        }
        for (int i = 0; i < BLOOMS; i++) {
            this.blooms[i] = part.getChild("bloom" + i);
        }
        for (int i = 0; i < this.weeds.length; i++) {
            this.weeds[i] = part.getChild("weed" + i);
        }
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        // the spine: it sinks from the shoulders to the head, runs level over the ribs and goes down into the silt at the tail
        root.addChild("bone0", ModelPartBuilder.create().uv(524, 46).cuboid(-8.0F, 0.0F, -7.0F, 16.0F, 16.0F, 14.0F).uv(174, 128).cuboid(-2.0F, -16.0F, -3.0F, 4.0F, 18.0F, 8.0F).uv(400, 154).cuboid(-20.0F, 6.0F, -3.0F, 40.0F, 4.0F, 6.0F), ModelTransform.of(0.0F, -27.0F, -72.0F, 0.177F, 0.0F, 0.0F));
        root.addChild("bone1", ModelPartBuilder.create().uv(280, 133).cuboid(-8.0F, 0.0F, -7.0F, 16.0F, 16.0F, 14.0F).uv(554, 0).cuboid(-2.0F, -16.0F, -3.0F, 4.0F, 18.0F, 8.0F).uv(158, 240).cuboid(-20.0F, 6.0F, -3.0F, 40.0F, 4.0F, 6.0F), ModelTransform.of(0.0F, -30.0F, -55.2F, 0.118F, 0.0F, 0.0F));
        root.addChild("bone2", ModelPartBuilder.create().uv(630, 19).cuboid(-8.0F, 0.0F, -7.0F, 16.0F, 16.0F, 14.0F).uv(576, 126).cuboid(-2.0F, -16.0F, -3.0F, 4.0F, 18.0F, 8.0F).uv(484, 126).cuboid(-20.0F, 6.0F, -3.0F, 40.0F, 4.0F, 6.0F), ModelTransform.of(0.0F, -32.0F, -38.4F, 0.071F, 0.0F, 0.0F));
        root.addChild("bone3", ModelPartBuilder.create().uv(42, 226).cuboid(-8.0F, 0.0F, -7.0F, 16.0F, 16.0F, 14.0F).uv(904, 12).cuboid(-2.0F, -16.0F, -3.0F, 4.0F, 18.0F, 8.0F).uv(548, 104).cuboid(-20.0F, 6.0F, -3.0F, 40.0F, 4.0F, 6.0F), ModelTransform.of(0.0F, -33.2F, -21.6F, 0.048F, 0.0F, 0.0F));
        root.addChild("bone4", ModelPartBuilder.create().uv(136, 194).cuboid(-8.0F, 0.0F, -7.0F, 16.0F, 16.0F, 14.0F).uv(632, 110).cuboid(-2.0F, -16.0F, -3.0F, 4.0F, 18.0F, 8.0F).uv(586, 92).cuboid(-20.0F, 6.0F, -3.0F, 40.0F, 4.0F, 6.0F), ModelTransform.of(0.0F, -34.0F, -4.8F, -0.0F, 0.0F, 0.0F));
        root.addChild("bone5", ModelPartBuilder.create().uv(464, 80).cuboid(-8.0F, 0.0F, -7.0F, 16.0F, 16.0F, 14.0F).uv(352, 209).cuboid(-2.0F, -16.0F, -3.0F, 4.0F, 18.0F, 8.0F).uv(350, 175).cuboid(-20.0F, 6.0F, -3.0F, 40.0F, 4.0F, 6.0F), ModelTransform.of(0.0F, -34.0F, 12.0F, -0.048F, 0.0F, 0.0F));
        root.addChild("bone6", ModelPartBuilder.create().uv(340, 129).cuboid(-8.0F, 0.0F, -7.0F, 16.0F, 16.0F, 14.0F).uv(436, 180).cuboid(-2.0F, -16.0F, -3.0F, 4.0F, 18.0F, 8.0F).uv(646, 74).cuboid(-20.0F, 6.0F, -3.0F, 40.0F, 4.0F, 6.0F), ModelTransform.of(0.0F, -33.2F, 28.8F, -0.118F, 0.0F, 0.0F));
        root.addChild("bone7", ModelPartBuilder.create().uv(584, 46).cuboid(-8.0F, 0.0F, -7.0F, 16.0F, 16.0F, 14.0F).uv(816, 50).cuboid(-2.0F, -16.0F, -3.0F, 4.0F, 18.0F, 8.0F).uv(268, 207).cuboid(-20.0F, 6.0F, -3.0F, 40.0F, 4.0F, 6.0F), ModelTransform.of(0.0F, -31.2F, 45.6F, -0.234F, 0.0F, 0.0F));
        root.addChild("bone8", ModelPartBuilder.create().uv(716, 0).cuboid(-8.0F, 0.0F, -7.0F, 16.0F, 16.0F, 14.0F).uv(326, 230).cuboid(-2.0F, -12.0F, -3.0F, 4.0F, 14.0F, 8.0F).uv(478, 136).cuboid(-20.0F, 6.0F, -3.0F, 40.0F, 4.0F, 6.0F), ModelTransform.of(0.0F, -27.2F, 62.4F, -0.364F, 0.0F, 0.0F));
        root.addChild("bone9", ModelPartBuilder.create().uv(690, 30).cuboid(-7.0F, 0.0F, -7.0F, 14.0F, 14.0F, 14.0F).uv(788, 70).cuboid(-2.0F, -12.0F, -3.0F, 4.0F, 14.0F, 8.0F).uv(250, 238).cuboid(-15.0F, 5.0F, -3.0F, 30.0F, 4.0F, 6.0F), ModelTransform.of(0.0F, -20.8F, 79.2F, -0.464F, 0.0F, 0.0F));
        root.addChild("bone10", ModelPartBuilder.create().uv(530, 76).cuboid(-7.0F, 0.0F, -7.0F, 14.0F, 14.0F, 14.0F).uv(884, 30).cuboid(-2.0F, -12.0F, -3.0F, 4.0F, 14.0F, 8.0F).uv(358, 197).cuboid(-15.0F, 5.0F, -3.0F, 30.0F, 4.0F, 6.0F), ModelTransform.of(0.0F, -12.4F, 96.0F, -0.519F, 0.0F, 0.0F));
        root.addChild("bone11", ModelPartBuilder.create().uv(122, 128).cuboid(-6.0F, 0.0F, -7.0F, 12.0F, 12.0F, 14.0F).uv(996, 0).cuboid(-2.0F, -8.0F, -3.0F, 4.0F, 10.0F, 8.0F).uv(816, 40).cuboid(-14.0F, 4.0F, -3.0F, 28.0F, 4.0F, 6.0F), ModelTransform.of(0.0F, -2.8F, 112.8F, -0.537F, 0.0F, 0.0F));
        root.addChild("bone12", ModelPartBuilder.create().uv(776, 0).cuboid(-6.0F, 0.0F, -7.0F, 12.0F, 12.0F, 14.0F).uv(688, 110).cuboid(-2.0F, -8.0F, -3.0F, 4.0F, 10.0F, 8.0F).uv(478, 40).cuboid(-10.0F, 4.0F, -3.0F, 20.0F, 4.0F, 6.0F), ModelTransform.of(0.0F, 7.2F, 129.6F, -0.519F, 0.0F, 0.0F));
        root.addChild("bone13", ModelPartBuilder.create().uv(0, 106).cuboid(-5.0F, 0.0F, -7.0F, 10.0F, 10.0F, 14.0F).uv(920, 30).cuboid(-2.0F, -8.0F, -3.0F, 4.0F, 10.0F, 8.0F).uv(560, 154).cuboid(-9.0F, 3.0F, -3.0F, 18.0F, 4.0F, 6.0F), ModelTransform.of(0.0F, 16.8F, 146.4F, -0.464F, 0.0F, 0.0F));
        root.addChild("bone14", ModelPartBuilder.create().uv(0, 130).cuboid(-5.0F, 0.0F, -7.0F, 10.0F, 10.0F, 14.0F).uv(124, 194).cuboid(-2.0F, -4.0F, -3.0F, 4.0F, 6.0F, 8.0F).uv(492, 180).cuboid(-9.0F, 3.0F, -3.0F, 18.0F, 4.0F, 6.0F), ModelTransform.of(0.0F, 25.2F, 163.2F, -0.385F, 0.0F, 0.0F));
        root.addChild("bone15", ModelPartBuilder.create().uv(320, 177).cuboid(-4.0F, 0.0F, -7.0F, 8.0F, 8.0F, 14.0F).uv(570, 46).cuboid(-2.0F, -4.0F, -3.0F, 4.0F, 6.0F, 8.0F), ModelTransform.of(0.0F, 32.0F, 180.0F, -0.3F, 0.0F, 0.0F));
        root.addChild("bone16", ModelPartBuilder.create().uv(238, 208).cuboid(-4.0F, 0.0F, -7.0F, 8.0F, 8.0F, 14.0F).uv(676, 19).cuboid(-2.0F, -4.0F, -3.0F, 4.0F, 6.0F, 8.0F), ModelTransform.of(0.0F, 37.2F, 196.8F, -0.234F, 0.0F, 0.0F));
        // five pairs of ribs, each of four lengths that bow out and in again; one of them is broken
        ModelPartData leftRib0a = root.addChild("left_rib0a", ModelPartBuilder.create().uv(828, 0).cuboid(-2.0F, -4.0F, -4.0F, 24.0F, 8.0F, 8.0F), ModelTransform.of(6.0F, -21.0F, -72.0F, 0.0F, -0.1F, -0.1F));
        ModelPartData leftRib0b = leftRib0a.addChild("left_rib0b", ModelPartBuilder.create().uv(586, 76).cuboid(-2.0F, -4.0F, -4.0F, 26.0F, 8.0F, 8.0F), ModelTransform.of(20.8F, 0.0F, 0.0F, 0.0F, 0.0F, 0.82F));
        ModelPartData leftRib0c = leftRib0b.addChild("left_rib0c", ModelPartBuilder.create().uv(416, 56).cuboid(-2.0F, -3.0F, -3.0F, 26.0F, 6.0F, 6.0F), ModelTransform.of(22.8F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7F));
        leftRib0c.addChild("left_rib0d", ModelPartBuilder.create().uv(282, 217).cuboid(-2.0F, -3.0F, -3.0F, 26.0F, 6.0F, 6.0F), ModelTransform.of(22.8F, 0.0F, 0.0F, 0.0F, 0.0F, 0.52F));
        ModelPartData rightRib0a = root.addChild("right_rib0a", ModelPartBuilder.create().uv(828, 0).mirrored().cuboid(-22.0F, -4.0F, -4.0F, 24.0F, 8.0F, 8.0F), ModelTransform.of(-6.0F, -21.0F, -72.0F, 0.0F, 0.1F, 0.1F));
        ModelPartData rightRib0b = rightRib0a.addChild("right_rib0b", ModelPartBuilder.create().uv(586, 76).mirrored().cuboid(-24.0F, -4.0F, -4.0F, 26.0F, 8.0F, 8.0F), ModelTransform.of(-20.8F, 0.0F, 0.0F, 0.0F, 0.0F, -0.82F));
        ModelPartData rightRib0c = rightRib0b.addChild("right_rib0c", ModelPartBuilder.create().uv(416, 56).mirrored().cuboid(-24.0F, -3.0F, -3.0F, 26.0F, 6.0F, 6.0F), ModelTransform.of(-22.8F, 0.0F, 0.0F, 0.0F, 0.0F, -0.7F));
        rightRib0c.addChild("right_rib0d", ModelPartBuilder.create().uv(282, 217).mirrored().cuboid(-24.0F, -3.0F, -3.0F, 26.0F, 6.0F, 6.0F), ModelTransform.of(-22.8F, 0.0F, 0.0F, 0.0F, 0.0F, -0.52F));
        ModelPartData leftRib1a = root.addChild("left_rib1a", ModelPartBuilder.create().uv(158, 224).cuboid(-2.0F, -4.0F, -4.0F, 28.0F, 8.0F, 8.0F), ModelTransform.of(6.0F, -26.0F, -38.4F, 0.0F, -0.04F, -0.1F));
        ModelPartData leftRib1b = leftRib1a.addChild("left_rib1b", ModelPartBuilder.create().uv(332, 159).cuboid(-2.0F, -4.0F, -4.0F, 30.0F, 8.0F, 8.0F), ModelTransform.of(24.8F, 0.0F, 0.0F, 0.0F, 0.0F, 0.82F));
        ModelPartData leftRib1c = leftRib1b.addChild("left_rib1c", ModelPartBuilder.create().uv(556, 114).cuboid(-2.0F, -3.0F, -3.0F, 30.0F, 6.0F, 6.0F), ModelTransform.of(26.8F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7F));
        leftRib1c.addChild("left_rib1d", ModelPartBuilder.create().uv(810, 28).cuboid(-2.0F, -3.0F, -3.0F, 30.0F, 6.0F, 6.0F), ModelTransform.of(26.8F, 0.0F, 0.0F, 0.0F, 0.0F, 0.52F));
        ModelPartData rightRib1a = root.addChild("right_rib1a", ModelPartBuilder.create().uv(158, 224).mirrored().cuboid(-26.0F, -4.0F, -4.0F, 28.0F, 8.0F, 8.0F), ModelTransform.of(-6.0F, -26.0F, -38.4F, 0.0F, 0.04F, 0.1F));
        ModelPartData rightRib1b = rightRib1a.addChild("right_rib1b", ModelPartBuilder.create().uv(332, 159).mirrored().cuboid(-28.0F, -4.0F, -4.0F, 30.0F, 8.0F, 8.0F), ModelTransform.of(-24.8F, 0.0F, 0.0F, 0.0F, 0.0F, -0.82F));
        ModelPartData rightRib1c = rightRib1b.addChild("right_rib1c", ModelPartBuilder.create().uv(556, 114).mirrored().cuboid(-28.0F, -3.0F, -3.0F, 30.0F, 6.0F, 6.0F), ModelTransform.of(-26.8F, 0.0F, 0.0F, 0.0F, 0.0F, -0.7F));
        rightRib1c.addChild("right_rib1d", ModelPartBuilder.create().uv(810, 28).mirrored().cuboid(-28.0F, -3.0F, -3.0F, 30.0F, 6.0F, 6.0F), ModelTransform.of(-26.8F, 0.0F, 0.0F, 0.0F, 0.0F, -0.52F));
        ModelPartData leftRib2a = root.addChild("left_rib2a", ModelPartBuilder.create().uv(400, 138).cuboid(-2.0F, -4.0F, -4.0F, 30.0F, 8.0F, 8.0F), ModelTransform.of(6.0F, -28.0F, -4.8F, 0.0F, 0.02F, -0.1F));
        ModelPartData leftRib2b = leftRib2a.addChild("left_rib2b", ModelPartBuilder.create().uv(122, 106).cuboid(-2.0F, -4.0F, -4.0F, 32.0F, 8.0F, 8.0F), ModelTransform.of(26.8F, 0.0F, 0.0F, 0.0F, 0.0F, 0.82F));
        ModelPartData leftRib2c = leftRib2b.addChild("left_rib2c", ModelPartBuilder.create().uv(828, 16).cuboid(-2.0F, -3.0F, -3.0F, 32.0F, 6.0F, 6.0F), ModelTransform.of(28.8F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7F));
        leftRib2c.addChild("left_rib2d", ModelPartBuilder.create().uv(746, 46).cuboid(-2.0F, -3.0F, -3.0F, 32.0F, 6.0F, 6.0F), ModelTransform.of(28.8F, 0.0F, 0.0F, 0.0F, 0.0F, 0.52F));
        ModelPartData rightRib2a = root.addChild("right_rib2a", ModelPartBuilder.create().uv(400, 138).mirrored().cuboid(-28.0F, -4.0F, -4.0F, 30.0F, 8.0F, 8.0F), ModelTransform.of(-6.0F, -28.0F, -4.8F, 0.0F, -0.02F, 0.1F));
        ModelPartData rightRib2b = rightRib2a.addChild("right_rib2b", ModelPartBuilder.create().uv(122, 106).mirrored().cuboid(-30.0F, -4.0F, -4.0F, 32.0F, 8.0F, 8.0F), ModelTransform.of(-26.8F, 0.0F, 0.0F, 0.0F, 0.0F, -0.82F));
        ModelPartData rightRib2c = rightRib2b.addChild("right_rib2c", ModelPartBuilder.create().uv(828, 16).mirrored().cuboid(-30.0F, -3.0F, -3.0F, 32.0F, 6.0F, 6.0F), ModelTransform.of(-28.8F, 0.0F, 0.0F, 0.0F, 0.0F, -0.7F));
        rightRib2c.addChild("right_rib2d", ModelPartBuilder.create().uv(746, 46).mirrored().cuboid(-30.0F, -3.0F, -3.0F, 32.0F, 6.0F, 6.0F), ModelTransform.of(-28.8F, 0.0F, 0.0F, 0.0F, 0.0F, -0.52F));
        ModelPartData leftRib3a = root.addChild("left_rib3a", ModelPartBuilder.create().uv(484, 110).cuboid(-2.0F, -4.0F, -4.0F, 28.0F, 8.0F, 8.0F), ModelTransform.of(6.0F, -27.2F, 28.8F, 0.0F, 0.08F, -0.1F));
        ModelPartData leftRib3b = leftRib3a.addChild("left_rib3b", ModelPartBuilder.create().uv(252, 191).cuboid(-2.0F, -4.0F, -4.0F, 30.0F, 8.0F, 8.0F), ModelTransform.of(24.8F, 0.0F, 0.0F, 0.0F, 0.0F, 0.82F));
        ModelPartData leftRib3c = leftRib3b.addChild("left_rib3c", ModelPartBuilder.create().uv(892, 0).cuboid(-2.0F, -3.0F, -3.0F, 30.0F, 6.0F, 6.0F), ModelTransform.of(26.8F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7F));
        leftRib3c.addChild("left_rib3d", ModelPartBuilder.create().uv(364, 185).cuboid(-2.0F, -3.0F, -3.0F, 30.0F, 6.0F, 6.0F), ModelTransform.of(26.8F, 0.0F, 0.0F, 0.0F, 0.0F, 0.52F));
        ModelPartData rightRib3a = root.addChild("right_rib3a", ModelPartBuilder.create().uv(484, 110).mirrored().cuboid(-26.0F, -4.0F, -4.0F, 28.0F, 8.0F, 8.0F), ModelTransform.of(-6.0F, -27.2F, 28.8F, 0.0F, -0.08F, 0.1F));
        rightRib3a.addChild("right_rib3b", ModelPartBuilder.create().uv(252, 191).mirrored().cuboid(-28.0F, -4.0F, -4.0F, 30.0F, 8.0F, 8.0F), ModelTransform.of(-24.8F, 0.0F, 0.0F, 0.0F, 0.0F, -0.82F));
        ModelPartData leftRib4a = root.addChild("left_rib4a", ModelPartBuilder.create().uv(746, 30).cuboid(-2.0F, -4.0F, -4.0F, 24.0F, 8.0F, 8.0F), ModelTransform.of(6.0F, -21.2F, 62.4F, 0.0F, 0.14F, -0.1F));
        ModelPartData leftRib4b = leftRib4a.addChild("left_rib4b", ModelPartBuilder.create().uv(644, 58).cuboid(-2.0F, -4.0F, -4.0F, 26.0F, 8.0F, 8.0F), ModelTransform.of(20.8F, 0.0F, 0.0F, 0.0F, 0.0F, 0.82F));
        ModelPartData leftRib4c = leftRib4b.addChild("left_rib4c", ModelPartBuilder.create().uv(672, 84).cuboid(-2.0F, -3.0F, -3.0F, 26.0F, 6.0F, 6.0F), ModelTransform.of(22.8F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7F));
        leftRib4c.addChild("left_rib4d", ModelPartBuilder.create().uv(732, 66).cuboid(-2.0F, -3.0F, -3.0F, 26.0F, 6.0F, 6.0F), ModelTransform.of(22.8F, 0.0F, 0.0F, 0.0F, 0.0F, 0.52F));
        ModelPartData rightRib4a = root.addChild("right_rib4a", ModelPartBuilder.create().uv(746, 30).mirrored().cuboid(-22.0F, -4.0F, -4.0F, 24.0F, 8.0F, 8.0F), ModelTransform.of(-6.0F, -21.2F, 62.4F, 0.0F, -0.14F, 0.1F));
        ModelPartData rightRib4b = rightRib4a.addChild("right_rib4b", ModelPartBuilder.create().uv(644, 58).mirrored().cuboid(-24.0F, -4.0F, -4.0F, 26.0F, 8.0F, 8.0F), ModelTransform.of(-20.8F, 0.0F, 0.0F, 0.0F, 0.0F, -0.82F));
        ModelPartData rightRib4c = rightRib4b.addChild("right_rib4c", ModelPartBuilder.create().uv(672, 84).mirrored().cuboid(-24.0F, -3.0F, -3.0F, 26.0F, 6.0F, 6.0F), ModelTransform.of(-22.8F, 0.0F, 0.0F, 0.0F, 0.0F, -0.7F));
        rightRib4c.addChild("right_rib4d", ModelPartBuilder.create().uv(732, 66).mirrored().cuboid(-24.0F, -3.0F, -3.0F, 26.0F, 6.0F, 6.0F), ModelTransform.of(-22.8F, 0.0F, 0.0F, 0.0F, 0.0F, -0.52F));
        // the skull, its snout let down into the silt; the two long bones of the jaw lie before it as they fell open
        ModelPartData skull = root.addChild("skull", ModelPartBuilder.create().uv(220, 0).cuboid(-26.0F, -18.0F, -42.0F, 52.0F, 28.0F, 40.0F).uv(240, 73).cuboid(-30.0F, -18.0F, -40.0F, 60.0F, 8.0F, 24.0F).uv(146, 158).cuboid(-6.0F, -26.0F, -36.0F, 12.0F, 10.0F, 26.0F), ModelTransform.of(0.0F, -16.0F, -80.0F, 0.26F, 0.0F, 0.0F));
        skull.addChild("snout", ModelPartBuilder.create().uv(0, 106).cuboid(-18.0F, -8.0F, -88.0F, 36.0F, 16.0F, 50.0F).uv(478, 0).cuboid(-12.0F, -4.0F, -114.0F, 24.0F, 12.0F, 28.0F), ModelTransform.NONE);
        skull.addChild("left_cheek", ModelPartBuilder.create().uv(0, 0).cuboid(24.0F, 6.0F, -40.0F, 8.0F, 8.0F, 36.0F), ModelTransform.NONE);
        skull.addChild("right_cheek", ModelPartBuilder.create().uv(0, 0).mirrored().cuboid(-32.0F, 6.0F, -40.0F, 8.0F, 8.0F, 36.0F), ModelTransform.NONE);
        root.addChild("left_jaw", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -10.0F, -92.0F, 8.0F, 10.0F, 96.0F).uv(52, 0).cuboid(-6.0F, -18.0F, -4.0F, 10.0F, 18.0F, 12.0F), ModelTransform.of(30.0F, 48.0F, -92.0F, 0.0F, 0.17F, 0.0F));
        root.addChild("right_jaw", ModelPartBuilder.create().uv(0, 0).mirrored().cuboid(-4.0F, -10.0F, -92.0F, 8.0F, 10.0F, 96.0F).uv(52, 0).mirrored().cuboid(-4.0F, -18.0F, -4.0F, 10.0F, 18.0F, 12.0F), ModelTransform.of(-30.0F, 48.0F, -92.0F, 0.0F, -0.17F, 0.0F));
        // the hands: a shoulder blade, an arm, and four long fingers spread on the ground
        root.addChild("left_blade", ModelPartBuilder.create().uv(172, 128).cuboid(0.0F, -2.0F, -14.0F, 28.0F, 4.0F, 26.0F), ModelTransform.of(18.0F, -22.0F, -54.0F, 0.0F, 0.2F, 0.95F));
        ModelPartData leftArm = root.addChild("left_arm", ModelPartBuilder.create().uv(364, 0).cuboid(0.0F, -4.0F, -4.0F, 32.0F, 8.0F, 8.0F), ModelTransform.of(48.0F, 12.0F, -56.0F, 0.0F, 0.25F, 0.95F));
        root.addChild("left_finger0", ModelPartBuilder.create().uv(634, 102).cuboid(0.0F, -2.0F, -2.0F, 40.0F, 4.0F, 4.0F).uv(52, 30).cuboid(36.0F, -1.0F, -1.0F, 20.0F, 2.0F, 2.0F), ModelTransform.of(66.0F, 45.2F, -56.0F, 0.0F, -0.75F, 0.0F));
        root.addChild("left_finger1", ModelPartBuilder.create().uv(408, 164).cuboid(0.0F, -2.0F, -2.0F, 48.0F, 4.0F, 4.0F).uv(0, 88).cuboid(44.0F, -1.0F, -1.0F, 20.0F, 2.0F, 2.0F), ModelTransform.of(67.2F, 45.2F, -51.6F, 0.0F, -0.35F, 0.0F));
        root.addChild("left_finger2", ModelPartBuilder.create().uv(476, 146).cuboid(0.0F, -2.0F, -2.0F, 44.0F, 4.0F, 4.0F).uv(0, 92).cuboid(40.0F, -1.0F, -1.0F, 20.0F, 2.0F, 2.0F), ModelTransform.of(68.4F, 45.2F, -47.2F, 0.0F, 0.05F, 0.0F));
        root.addChild("left_finger3", ModelPartBuilder.create().uv(246, 248).cuboid(0.0F, -2.0F, -2.0F, 32.0F, 4.0F, 4.0F).uv(288, 68).cuboid(28.0F, -1.0F, -1.0F, 20.0F, 2.0F, 2.0F), ModelTransform.of(69.6F, 45.2F, -42.8F, 0.0F, 0.45F, 0.0F));
        root.addChild("right_blade", ModelPartBuilder.create().uv(172, 128).mirrored().cuboid(-28.0F, -2.0F, -14.0F, 28.0F, 4.0F, 26.0F), ModelTransform.of(-18.0F, -22.0F, -54.0F, 0.0F, -0.2F, -0.95F));
        ModelPartData rightArm = root.addChild("right_arm", ModelPartBuilder.create().uv(364, 0).mirrored().cuboid(-32.0F, -4.0F, -4.0F, 32.0F, 8.0F, 8.0F), ModelTransform.of(-48.0F, 12.0F, -56.0F, 0.0F, -0.25F, -0.95F));
        root.addChild("right_finger0", ModelPartBuilder.create().uv(634, 102).mirrored().cuboid(-40.0F, -2.0F, -2.0F, 40.0F, 4.0F, 4.0F).uv(52, 30).mirrored().cuboid(-56.0F, -1.0F, -1.0F, 20.0F, 2.0F, 2.0F), ModelTransform.of(-66.0F, 45.2F, -56.0F, 0.0F, 0.75F, 0.0F));
        root.addChild("right_finger1", ModelPartBuilder.create().uv(408, 164).mirrored().cuboid(-48.0F, -2.0F, -2.0F, 48.0F, 4.0F, 4.0F).uv(0, 88).mirrored().cuboid(-64.0F, -1.0F, -1.0F, 20.0F, 2.0F, 2.0F), ModelTransform.of(-67.2F, 45.2F, -51.6F, 0.0F, 0.35F, 0.0F));
        root.addChild("right_finger2", ModelPartBuilder.create().uv(476, 146).mirrored().cuboid(-44.0F, -2.0F, -2.0F, 44.0F, 4.0F, 4.0F).uv(0, 92).mirrored().cuboid(-60.0F, -1.0F, -1.0F, 20.0F, 2.0F, 2.0F), ModelTransform.of(-68.4F, 45.2F, -47.2F, 0.0F, -0.05F, 0.0F));
        root.addChild("right_finger3", ModelPartBuilder.create().uv(246, 248).mirrored().cuboid(-32.0F, -2.0F, -2.0F, 32.0F, 4.0F, 4.0F).uv(288, 68).mirrored().cuboid(-48.0F, -1.0F, -1.0F, 20.0F, 2.0F, 2.0F), ModelTransform.of(-69.6F, 45.2F, -42.8F, 0.0F, -0.45F, 0.0F));
        // the flukes: a fan of bones to either side
        root.addChild("left_fluke0", ModelPartBuilder.create().uv(704, 58).cuboid(0.0F, -2.0F, -2.0F, 52.0F, 4.0F, 4.0F), ModelTransform.of(0.0F, 44.8F, 208.0F, 0.0F, 0.05F, 0.0F));
        root.addChild("left_fluke1", ModelPartBuilder.create().uv(230, 230).cuboid(0.0F, -2.0F, -2.0F, 48.0F, 4.0F, 4.0F), ModelTransform.of(0.0F, 44.4F, 208.0F, 0.0F, -0.3F, 0.0F));
        root.addChild("left_fluke2", ModelPartBuilder.create().uv(436, 172).cuboid(0.0F, -2.0F, -2.0F, 38.0F, 4.0F, 4.0F), ModelTransform.of(0.0F, 44.0F, 208.0F, 0.0F, -0.62F, 0.0F));
        root.addChild("left_fluke3", ModelPartBuilder.create().uv(630, 49).cuboid(0.0F, -2.0F, -2.0F, 26.0F, 4.0F, 4.0F), ModelTransform.of(0.0F, 43.6F, 208.0F, 0.0F, -0.95F, 0.0F));
        root.addChild("right_fluke0", ModelPartBuilder.create().uv(704, 58).mirrored().cuboid(-52.0F, -2.0F, -2.0F, 52.0F, 4.0F, 4.0F), ModelTransform.of(0.0F, 44.8F, 208.0F, 0.0F, -0.05F, 0.0F));
        root.addChild("right_fluke1", ModelPartBuilder.create().uv(230, 230).mirrored().cuboid(-48.0F, -2.0F, -2.0F, 48.0F, 4.0F, 4.0F), ModelTransform.of(0.0F, 44.4F, 208.0F, 0.0F, 0.3F, 0.0F));
        root.addChild("right_fluke2", ModelPartBuilder.create().uv(436, 172).mirrored().cuboid(-38.0F, -2.0F, -2.0F, 38.0F, 4.0F, 4.0F), ModelTransform.of(0.0F, 44.0F, 208.0F, 0.0F, 0.62F, 0.0F));
        root.addChild("right_fluke3", ModelPartBuilder.create().uv(630, 49).mirrored().cuboid(-26.0F, -2.0F, -2.0F, 26.0F, 4.0F, 4.0F), ModelTransform.of(0.0F, 43.6F, 208.0F, 0.0F, 0.95F, 0.0F));
        // what has grown on it: moss along the back and the brow, weed hanging from the ribs, a few flowers
        root.addChild("moss", ModelPartBuilder.create().uv(112, 0).cuboid(-10.0F, -2.0F, -48.0F, 20.0F, 4.0F, 68.0F).uv(156, 72).cuboid(-8.0F, -2.0F, 20.0F, 16.0F, 4.0F, 52.0F), ModelTransform.of(0.0F, -35.2F, 0.0F, -0.02F, 0.0F, 0.0F));
        // what is left of the sieve it sang through, and the arches and seams of the skull
        skull.addChild("skull_brow_left", ModelPartBuilder.create().uv(552, 10).cuboid(-5.0F, -3.0F, -15.0F, 9.0F, 6.0F, 30.0F), ModelTransform.of(26.0F, -13.0F, -28.0F, 0.06F, 0.06F, 0.24F));
        skull.addChild("skull_brow_right", ModelPartBuilder.create().uv(552, 10).mirrored().cuboid(-4.0F, -3.0F, -15.0F, 9.0F, 6.0F, 30.0F), ModelTransform.of(-26.0F, -13.0F, -28.0F, 0.06F, -0.06F, -0.24F));
        skull.addChild("skull_nape", ModelPartBuilder.create().uv(600, 0).cuboid(-25.0F, -5.0F, -4.0F, 50.0F, 11.0F, 8.0F).uv(492, 154).cuboid(-14.0F, -8.0F, -3.0F, 28.0F, 4.0F, 6.0F), ModelTransform.of(0.0F, -15.0F, -4.0F, -0.1F, 0.0F, 0.0F));
        skull.addChild("snout_ridge", ModelPartBuilder.create().uv(352, 16).cuboid(-3.0F, -12.0F, -90.0F, 6.0F, 5.0F, 52.0F), ModelTransform.NONE);
        skull.addChild("snout_side_left", ModelPartBuilder.create().uv(416, 0).cuboid(-2.0F, -3.0F, -46.0F, 6.0F, 6.0F, 50.0F), ModelTransform.of(17.4F, 3.0F, -40.0F, 0.0F, 0.1F, 0.0F));
        skull.addChild("snout_side_right", ModelPartBuilder.create().uv(416, 0).mirrored().cuboid(-4.0F, -3.0F, -46.0F, 6.0F, 6.0F, 50.0F), ModelTransform.of(-17.4F, 3.0F, -40.0F, 0.0F, -0.1F, 0.0F));
        skull.addChild("comb_left", ModelPartBuilder.create().uv(0, 0).cuboid(0.0F, 0.0F, -44.0F, 0.0F, 16.0F, 44.0F), ModelTransform.of(16.4F, 7.0F, -42.0F, 0.0F, 0.06F, -0.1F));
        skull.addChild("comb_right", ModelPartBuilder.create().uv(0, 0).mirrored().cuboid(0.0F, 0.0F, -44.0F, 0.0F, 16.0F, 44.0F), ModelTransform.of(-16.4F, 7.0F, -42.0F, 0.0F, -0.06F, 0.1F));
        skull.addChild("combfore_left", ModelPartBuilder.create().uv(112, 31).cuboid(0.0F, 0.0F, -25.0F, 0.0F, 12.0F, 25.0F), ModelTransform.of(11.6F, 7.0F, -88.0F, 0.0F, 0.06F, -0.1F));
        skull.addChild("combfore_right", ModelPartBuilder.create().uv(112, 31).mirrored().cuboid(0.0F, 0.0F, -25.0F, 0.0F, 12.0F, 25.0F), ModelTransform.of(-11.6F, 7.0F, -88.0F, 0.0F, -0.06F, 0.1F));
        skull.addChild("shell0", ModelPartBuilder.create().uv(138, 172).cuboid(-3.0F, -3.6F, -3.0F, 6.0F, 5.0F, 6.0F), ModelTransform.of(27.0F, 6.0F, -9.0F, -0.2F, 0.0F, 0.25F));
        skull.addChild("shell1", ModelPartBuilder.create().uv(112, 72).cuboid(-2.5F, -3.0F, -2.5F, 5.0F, 5.0F, 5.0F), ModelTransform.of(25.0F, -1.0F, -6.0F, 0.0F, 0.5F, 0.25F));
        skull.addChild("shell2", ModelPartBuilder.create().uv(222, 182).cuboid(-3.0F, -3.6F, -3.0F, 6.0F, 5.0F, 6.0F), ModelTransform.of(-28.0F, -13.0F, -12.0F, 0.2F, 1.0F, -0.25F));
        skull.addChild("shell3", ModelPartBuilder.create().uv(112, 82).cuboid(-2.5F, -3.0F, -2.5F, 5.0F, 5.0F, 5.0F), ModelTransform.of(-26.0F, -19.0F, -18.0F, -0.2F, 1.5F, -0.25F));
        skull.addChild("shell4", ModelPartBuilder.create().uv(444, 0).cuboid(-2.5F, -3.0F, -2.5F, 5.0F, 5.0F, 5.0F), ModelTransform.of(14.0F, -9.0F, -60.0F, 0.0F, 2.0F, 0.25F));
        skull.addChild("shell5", ModelPartBuilder.create().uv(762, 0).cuboid(-3.0F, -3.6F, -3.0F, 6.0F, 5.0F, 6.0F), ModelTransform.of(-16.0F, -9.5F, -52.0F, 0.2F, 2.5F, -0.25F));
        skull.addChild("shell6", ModelPartBuilder.create().uv(272, 105).cuboid(-2.5F, -3.0F, -2.5F, 5.0F, 5.0F, 5.0F), ModelTransform.of(-9.0F, -6.0F, -100.0F, -0.2F, 3.0F, -0.25F));
        skull.addChild("moss_brow", ModelPartBuilder.create().uv(0, 172).cuboid(-20.0F, -20.0F, -30.0F, 40.0F, 4.0F, 26.0F), ModelTransform.NONE);
        root.addChild("weed0", ModelPartBuilder.create().uv(240, 72).cuboid(-6.0F, 0.0F, 0.0F, 12.0F, 24.0F, 0.0F), ModelTransform.of(42.0F, -18.0F, -38.4F, 0.0F, 0.3F, 0.0F));
        root.addChild("weed1", ModelPartBuilder.create().uv(478, 0).cuboid(-6.0F, 0.0F, 0.0F, 12.0F, 28.0F, 0.0F), ModelTransform.of(-38.0F, -20.0F, -4.8F, 0.0F, -0.4F, 0.0F));
        root.addChild("weed2", ModelPartBuilder.create().uv(840, 50).cuboid(-6.0F, 0.0F, 0.0F, 12.0F, 22.0F, 0.0F), ModelTransform.of(48.0F, -10.0F, 28.8F, 0.0F, 0.2F, 0.0F));
        root.addChild("weed3", ModelPartBuilder.create().uv(600, 19).cuboid(-6.0F, 0.0F, 0.0F, 12.0F, 20.0F, 0.0F), ModelTransform.of(-48.0F, -6.0F, -38.4F, 0.0F, 0.5F, 0.0F));
        root.addChild("weed4", ModelPartBuilder.create().uv(384, 73).cuboid(-6.0F, 0.0F, 0.0F, 12.0F, 24.0F, 0.0F), ModelTransform.of(26.0F, -26.0F, 62.4F, 0.0F, -0.2F, 0.0F));
        root.addChild("weed5", ModelPartBuilder.create().uv(0, 172).cuboid(-6.0F, 0.0F, 0.0F, 12.0F, 26.0F, 0.0F), ModelTransform.of(-28.0F, -26.0F, 28.8F, 0.0F, 0.1F, 0.0F));
        root.addChild("sprig0", ModelPartBuilder.create().uv(0, 0).cuboid(-8.0F, -16.0F, 0.0F, 16.0F, 16.0F, 0.0F).uv(416, 18).cuboid(0.0F, -16.0F, -8.0F, 0.0F, 16.0F, 16.0F), ModelTransform.of(6.0F, -37.6F, -20.0F, 0.0F, 0.6F, 0.0F));
        root.addChild("sprig1", ModelPartBuilder.create().uv(220, 0).cuboid(-8.0F, -16.0F, 0.0F, 16.0F, 16.0F, 0.0F).uv(240, 89).cuboid(0.0F, -16.0F, -8.0F, 0.0F, 16.0F, 16.0F), ModelTransform.of(-6.0F, -37.6F, 12.0F, 0.0F, 1.6F, 0.0F));
        root.addChild("sprig2", ModelPartBuilder.create().uv(520, 164).cuboid(-8.0F, -16.0F, 0.0F, 16.0F, 16.0F, 0.0F).uv(106, 156).cuboid(0.0F, -16.0F, -8.0F, 0.0F, 16.0F, 16.0F), ModelTransform.of(4.0F, -36.8F, 44.0F, 0.0F, 2.6F, 0.0F));
        root.addChild("sprig3", ModelPartBuilder.create().uv(722, 96).cuboid(-8.0F, -16.0F, 0.0F, 16.0F, 16.0F, 0.0F).uv(254, 112).cuboid(0.0F, -16.0F, -8.0F, 0.0F, 16.0F, 16.0F), ModelTransform.of(-12.0F, -35.0F, -98.0F, 0.0F, 3.6F, 0.0F));
        root.addChild("sprig4", ModelPartBuilder.create().uv(408, 207).cuboid(-8.0F, -16.0F, 0.0F, 16.0F, 16.0F, 0.0F).uv(0, 214).cuboid(0.0F, -16.0F, -8.0F, 0.0F, 16.0F, 16.0F), ModelTransform.of(12.0F, -34.0F, -112.0F, 0.0F, 4.6F, 0.0F));
        // and where grass of the deep is planted on a rib: a tuft of it, high and alight
        root.addChild("tuft0", ModelPartBuilder.create().uv(112, 72).cuboid(-10.0F, -2.0F, -10.0F, 20.0F, 4.0F, 20.0F).uv(112, 0).cuboid(-14.0F, -30.0F, 0.0F, 28.0F, 28.0F, 0.0F).uv(0, 32).cuboid(0.0F, -30.0F, -14.0F, 0.0F, 28.0F, 28.0F), ModelTransform.of(0.0F, -30.0F, -72.0F, 0.0F, 0.5F, 0.0F));
        root.addChild("tuft1", ModelPartBuilder.create().uv(464, 56).cuboid(-10.0F, -2.0F, -10.0F, 20.0F, 4.0F, 20.0F).uv(276, 163).cuboid(-14.0F, -30.0F, 0.0F, 28.0F, 28.0F, 0.0F).uv(112, 0).cuboid(0.0F, -30.0F, -14.0F, 0.0F, 28.0F, 28.0F), ModelTransform.of(0.0F, -35.0F, -38.4F, 0.0F, 1.4F, 0.0F));
        root.addChild("tuft2", ModelPartBuilder.create().uv(56, 202).cuboid(-10.0F, -2.0F, -10.0F, 20.0F, 4.0F, 20.0F).uv(428, 110).cuboid(-14.0F, -30.0F, 0.0F, 28.0F, 28.0F, 0.0F).uv(0, 174).cuboid(0.0F, -30.0F, -14.0F, 0.0F, 28.0F, 28.0F), ModelTransform.of(0.0F, -37.0F, -4.8F, 0.0F, 2.3F, 0.0F));
        root.addChild("tuft3", ModelPartBuilder.create().uv(196, 158).cuboid(-10.0F, -2.0F, -10.0F, 20.0F, 4.0F, 20.0F).uv(102, 226).cuboid(-14.0F, -30.0F, 0.0F, 28.0F, 28.0F, 0.0F).uv(292, 77).cuboid(0.0F, -30.0F, -14.0F, 0.0F, 28.0F, 28.0F), ModelTransform.of(0.0F, -36.2F, 28.8F, 0.0F, 3.2F, 0.0F));
        root.addChild("tuft4", ModelPartBuilder.create().uv(348, 105).cuboid(-10.0F, -2.0F, -10.0F, 20.0F, 4.0F, 20.0F).uv(196, 194).cuboid(-14.0F, -30.0F, 0.0F, 28.0F, 28.0F, 0.0F).uv(408, 45).cuboid(0.0F, -30.0F, -14.0F, 0.0F, 28.0F, 28.0F), ModelTransform.of(0.0F, -30.2F, 62.4F, 0.0F, 4.1F, 0.0F));
        // when it sings the garden flowers
        root.addChild("bloom0", ModelPartBuilder.create().uv(600, 126).cuboid(-8.0F, -18.0F, 0.0F, 16.0F, 18.0F, 0.0F).uv(0, 0).cuboid(0.0F, -18.0F, -8.0F, 0.0F, 18.0F, 16.0F), ModelTransform.of(8.0F, -37.6F, -52.0F, 0.0F, 0.3F, 0.0F));
        root.addChild("bloom1", ModelPartBuilder.create().uv(738, 78).cuboid(-8.0F, -18.0F, 0.0F, 16.0F, 18.0F, 0.0F).uv(56, 44).cuboid(0.0F, -18.0F, -8.0F, 0.0F, 18.0F, 16.0F), ModelTransform.of(-8.0F, -38.0F, -24.0F, 0.0F, 1.4F, 0.0F));
        root.addChild("bloom2", ModelPartBuilder.create().uv(928, 12).cuboid(-8.0F, -18.0F, 0.0F, 16.0F, 18.0F, 0.0F).uv(220, 0).cuboid(0.0F, -18.0F, -8.0F, 0.0F, 18.0F, 16.0F), ModelTransform.of(8.0F, -38.0F, 4.0F, 0.0F, 2.5F, 0.0F));
        root.addChild("bloom3", ModelPartBuilder.create().uv(964, 0).cuboid(-8.0F, -18.0F, 0.0F, 16.0F, 18.0F, 0.0F).uv(56, 62).cuboid(0.0F, -18.0F, -8.0F, 0.0F, 18.0F, 16.0F), ModelTransform.of(-6.0F, -36.8F, 34.0F, 0.0F, 3.6F, 0.0F));
        root.addChild("bloom4", ModelPartBuilder.create().uv(376, 207).cuboid(-8.0F, -18.0F, 0.0F, 16.0F, 18.0F, 0.0F).uv(172, 56).cuboid(0.0F, -18.0F, -8.0F, 0.0F, 18.0F, 16.0F), ModelTransform.of(6.0F, -34.0F, 56.0F, 0.0F, 4.7F, 0.0F));
        root.addChild("bloom5", ModelPartBuilder.create().uv(656, 110).cuboid(-8.0F, -18.0F, 0.0F, 16.0F, 18.0F, 0.0F).uv(364, 0).cuboid(0.0F, -18.0F, -8.0F, 0.0F, 18.0F, 16.0F), ModelTransform.of(-18.0F, -35.2F, -104.0F, 0.0F, 5.8F, 0.0F));
        root.addChild("bloom6", ModelPartBuilder.create().uv(460, 180).cuboid(-8.0F, -18.0F, 0.0F, 16.0F, 18.0F, 0.0F).uv(416, 0).cuboid(0.0F, -18.0F, -8.0F, 0.0F, 18.0F, 16.0F), ModelTransform.of(18.0F, -34.0F, -94.0F, 0.0F, 6.9F, 0.0F));
        return TexturedModelData.of(data, 1024, 256);
    }

    /** song: 0 while it is silent, 1 while it sings; it comes on slowly. */
    public void pose(float age, int planted, float song) {
        for (int i = 0; i < RIBS; i++) {
            this.tufts[i].visible = (planted >> i & 1) != 0;
            this.tufts[i].roll = MathHelper.sin(age * 0.035F + i * 1.3F) * 0.06F;
            this.sprigs[i].roll = MathHelper.sin(age * 0.04F + i * 2.1F) * 0.07F;
            // it breathes: hardly at all while it is silent, and widely as it sings
            float breath = MathHelper.sin(age * 0.03F - i * 0.45F) * (0.006F + song * 0.030F);
            this.left[i].roll = -0.10F - breath;
            this.right[i].roll = 0.10F + breath;
        }
        for (int i = 0; i < BLOOMS; i++) {
            this.blooms[i].visible = song > 0.02F + i * 0.10F;
            float grown = MathHelper.clamp((song - i * 0.10F) * 3.0F, 0.0F, 1.0F);
            this.blooms[i].xScale = this.blooms[i].yScale = this.blooms[i].zScale = grown;
            this.blooms[i].roll = MathHelper.sin(age * 0.045F + i * 1.7F) * 0.08F;
        }
        for (int i = 0; i < this.weeds.length; i++) {
            this.weeds[i].pitch = MathHelper.sin(age * 0.03F + i * 1.9F) * 0.12F;
            this.weeds[i].roll = MathHelper.sin(age * 0.023F + i * 0.7F) * 0.08F;
        }
        this.skull.pitch = 0.26F - song * 0.05F - MathHelper.sin(age * 0.03F) * song * 0.012F;
        this.moss.pitch = -0.02F;
    }
}
