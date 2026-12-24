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
        root.addChild("bone0", ModelPartBuilder.create().uv(470, 48).cuboid(-4.0F, 0.0F, -3.5F, 8.0F, 8.0F, 7.0F).uv(500, 48).cuboid(-1.0F, -8.0F, -1.5F, 2.0F, 9.0F, 4.0F).uv(172, 99).cuboid(-10.0F, 3.0F, -1.5F, 20.0F, 2.0F, 3.0F), ModelTransform.of(0.0F, -13.5F, -36.0F, 0.177F, 0.0F, 0.0F));
        root.addChild("bone1", ModelPartBuilder.create().uv(250, 51).cuboid(-4.0F, 0.0F, -3.5F, 8.0F, 8.0F, 7.0F).uv(310, 53).cuboid(-1.0F, -8.0F, -1.5F, 2.0F, 9.0F, 4.0F).uv(218, 99).cuboid(-10.0F, 3.0F, -1.5F, 20.0F, 2.0F, 3.0F), ModelTransform.of(0.0F, -15.0F, -27.6F, 0.118F, 0.0F, 0.0F));
        root.addChild("bone2", ModelPartBuilder.create().uv(322, 51).cuboid(-4.0F, 0.0F, -3.5F, 8.0F, 8.0F, 7.0F).uv(500, 61).cuboid(-1.0F, -8.0F, -1.5F, 2.0F, 9.0F, 4.0F).uv(324, 99).cuboid(-10.0F, 3.0F, -1.5F, 20.0F, 2.0F, 3.0F), ModelTransform.of(0.0F, -16.0F, -19.2F, 0.071F, 0.0F, 0.0F));
        root.addChild("bone3", ModelPartBuilder.create().uv(0, 53).cuboid(-4.0F, 0.0F, -3.5F, 8.0F, 8.0F, 7.0F).uv(258, 66).cuboid(-1.0F, -8.0F, -1.5F, 2.0F, 9.0F, 4.0F).uv(426, 103).cuboid(-10.0F, 3.0F, -1.5F, 20.0F, 2.0F, 3.0F), ModelTransform.of(0.0F, -16.6F, -10.8F, 0.048F, 0.0F, 0.0F));
        root.addChild("bone4", ModelPartBuilder.create().uv(30, 53).cuboid(-4.0F, 0.0F, -3.5F, 8.0F, 8.0F, 7.0F).uv(338, 66).cuboid(-1.0F, -8.0F, -1.5F, 2.0F, 9.0F, 4.0F).uv(0, 104).cuboid(-10.0F, 3.0F, -1.5F, 20.0F, 2.0F, 3.0F), ModelTransform.of(0.0F, -17.0F, -2.4F, -0.0F, 0.0F, 0.0F));
        root.addChild("bone5", ModelPartBuilder.create().uv(60, 53).cuboid(-4.0F, 0.0F, -3.5F, 8.0F, 8.0F, 7.0F).uv(76, 68).cuboid(-1.0F, -8.0F, -1.5F, 2.0F, 9.0F, 4.0F).uv(46, 104).cuboid(-10.0F, 3.0F, -1.5F, 20.0F, 2.0F, 3.0F), ModelTransform.of(0.0F, -17.0F, 6.0F, -0.048F, 0.0F, 0.0F));
        root.addChild("bone6", ModelPartBuilder.create().uv(90, 53).cuboid(-4.0F, 0.0F, -3.5F, 8.0F, 8.0F, 7.0F).uv(88, 68).cuboid(-1.0F, -8.0F, -1.5F, 2.0F, 9.0F, 4.0F).uv(92, 104).cuboid(-10.0F, 3.0F, -1.5F, 20.0F, 2.0F, 3.0F), ModelTransform.of(0.0F, -16.6F, 14.4F, -0.118F, 0.0F, 0.0F));
        root.addChild("bone7", ModelPartBuilder.create().uv(280, 53).cuboid(-4.0F, 0.0F, -3.5F, 8.0F, 8.0F, 7.0F).uv(100, 68).cuboid(-1.0F, -8.0F, -1.5F, 2.0F, 9.0F, 4.0F).uv(138, 104).cuboid(-10.0F, 3.0F, -1.5F, 20.0F, 2.0F, 3.0F), ModelTransform.of(0.0F, -15.6F, 22.8F, -0.234F, 0.0F, 0.0F));
        root.addChild("bone8", ModelPartBuilder.create().uv(352, 56).cuboid(-4.0F, 0.0F, -3.5F, 8.0F, 8.0F, 7.0F).uv(494, 17).cuboid(-1.0F, -6.0F, -1.5F, 2.0F, 7.0F, 4.0F).uv(184, 104).cuboid(-10.0F, 3.0F, -1.5F, 20.0F, 2.0F, 3.0F), ModelTransform.of(0.0F, -13.6F, 31.2F, -0.364F, 0.0F, 0.0F));
        root.addChild("bone9", ModelPartBuilder.create().uv(404, 56).cuboid(-3.5F, 0.0F, -3.5F, 7.0F, 7.0F, 7.0F).uv(338, 79).cuboid(-1.0F, -6.0F, -1.5F, 2.0F, 7.0F, 4.0F).uv(472, 103).cuboid(-7.5F, 2.5F, -1.5F, 15.0F, 2.0F, 3.0F), ModelTransform.of(0.0F, -10.4F, 39.6F, -0.464F, 0.0F, 0.0F));
        root.addChild("bone10", ModelPartBuilder.create().uv(470, 63).cuboid(-3.5F, 0.0F, -3.5F, 7.0F, 7.0F, 7.0F).uv(236, 80).cuboid(-1.0F, -6.0F, -1.5F, 2.0F, 7.0F, 4.0F).uv(230, 104).cuboid(-7.5F, 2.5F, -1.5F, 15.0F, 2.0F, 3.0F), ModelTransform.of(0.0F, -6.2F, 48.0F, -0.519F, 0.0F, 0.0F));
        root.addChild("bone11", ModelPartBuilder.create().uv(120, 67).cuboid(-3.0F, 0.0F, -3.5F, 6.0F, 6.0F, 7.0F).uv(80, 81).cuboid(-1.0F, -4.0F, -1.5F, 2.0F, 5.0F, 4.0F).uv(266, 104).cuboid(-7.0F, 2.0F, -1.5F, 14.0F, 2.0F, 3.0F), ModelTransform.of(0.0F, -1.4F, 56.4F, -0.537F, 0.0F, 0.0F));
        root.addChild("bone12", ModelPartBuilder.create().uv(146, 67).cuboid(-3.0F, 0.0F, -3.5F, 6.0F, 6.0F, 7.0F).uv(92, 81).cuboid(-1.0F, -4.0F, -1.5F, 2.0F, 5.0F, 4.0F).uv(482, 97).cuboid(-5.0F, 2.0F, -1.5F, 10.0F, 2.0F, 3.0F), ModelTransform.of(0.0F, 3.6F, 64.8F, -0.519F, 0.0F, 0.0F));
        root.addChild("bone13", ModelPartBuilder.create().uv(282, 68).cuboid(-2.5F, 0.0F, -3.5F, 5.0F, 5.0F, 7.0F).uv(270, 81).cuboid(-1.0F, -4.0F, -1.5F, 2.0F, 5.0F, 4.0F).uv(264, 99).cuboid(-4.5F, 1.5F, -1.5F, 9.0F, 2.0F, 3.0F), ModelTransform.of(0.0F, 8.4F, 73.2F, -0.464F, 0.0F, 0.0F));
        root.addChild("bone14", ModelPartBuilder.create().uv(430, 78).cuboid(-2.5F, 0.0F, -3.5F, 5.0F, 5.0F, 7.0F).uv(394, 91).cuboid(-1.0F, -2.0F, -1.5F, 2.0F, 3.0F, 4.0F).uv(370, 99).cuboid(-4.5F, 1.5F, -1.5F, 9.0F, 2.0F, 3.0F), ModelTransform.of(0.0F, 12.6F, 81.6F, -0.385F, 0.0F, 0.0F));
        root.addChild("bone15", ModelPartBuilder.create().uv(192, 80).cuboid(-2.0F, 0.0F, -3.5F, 4.0F, 4.0F, 7.0F).uv(406, 91).cuboid(-1.0F, -2.0F, -1.5F, 2.0F, 3.0F, 4.0F), ModelTransform.of(0.0F, 16.0F, 90.0F, -0.3F, 0.0F, 0.0F));
        root.addChild("bone16", ModelPartBuilder.create().uv(214, 80).cuboid(-2.0F, 0.0F, -3.5F, 4.0F, 4.0F, 7.0F).uv(418, 91).cuboid(-1.0F, -2.0F, -1.5F, 2.0F, 3.0F, 4.0F), ModelTransform.of(0.0F, 18.6F, 98.4F, -0.234F, 0.0F, 0.0F));
        // five pairs of ribs, each of four lengths that bow out and in again; one of them is broken
        ModelPartData leftRib0a = root.addChild("left_rib0a", ModelPartBuilder.create().uv(260, 91).cuboid(-1.0F, -2.0F, -2.0F, 12.0F, 4.0F, 4.0F), ModelTransform.of(3.0F, -10.5F, -36.0F, 0.0F, -0.1F, -0.1F));
        ModelPartData leftRib0b = leftRib0a.addChild("left_rib0b", ModelPartBuilder.create().uv(192, 91).cuboid(-1.0F, -2.0F, -2.0F, 13.0F, 4.0F, 4.0F), ModelTransform.of(10.4F, 0.0F, 0.0F, 0.0F, 0.0F, 0.82F));
        ModelPartData leftRib0c = leftRib0b.addChild("left_rib0c", ModelPartBuilder.create().uv(108, 98).cuboid(-1.0F, -1.5F, -1.5F, 13.0F, 3.0F, 3.0F), ModelTransform.of(11.4F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7F));
        leftRib0c.addChild("left_rib0d", ModelPartBuilder.create().uv(140, 98).cuboid(-1.0F, -1.5F, -1.5F, 13.0F, 3.0F, 3.0F), ModelTransform.of(11.4F, 0.0F, 0.0F, 0.0F, 0.0F, 0.52F));
        ModelPartData rightRib0a = root.addChild("right_rib0a", ModelPartBuilder.create().uv(260, 91).mirrored().cuboid(-11.0F, -2.0F, -2.0F, 12.0F, 4.0F, 4.0F), ModelTransform.of(-3.0F, -10.5F, -36.0F, 0.0F, 0.1F, 0.1F));
        ModelPartData rightRib0b = rightRib0a.addChild("right_rib0b", ModelPartBuilder.create().uv(192, 91).mirrored().cuboid(-12.0F, -2.0F, -2.0F, 13.0F, 4.0F, 4.0F), ModelTransform.of(-10.4F, 0.0F, 0.0F, 0.0F, 0.0F, -0.82F));
        ModelPartData rightRib0c = rightRib0b.addChild("right_rib0c", ModelPartBuilder.create().uv(108, 98).mirrored().cuboid(-12.0F, -1.5F, -1.5F, 13.0F, 3.0F, 3.0F), ModelTransform.of(-11.4F, 0.0F, 0.0F, 0.0F, 0.0F, -0.7F));
        rightRib0c.addChild("right_rib0d", ModelPartBuilder.create().uv(140, 98).mirrored().cuboid(-12.0F, -1.5F, -1.5F, 13.0F, 3.0F, 3.0F), ModelTransform.of(-11.4F, 0.0F, 0.0F, 0.0F, 0.0F, -0.52F));
        ModelPartData leftRib1a = root.addChild("left_rib1a", ModelPartBuilder.create().uv(76, 90).cuboid(-1.0F, -2.0F, -2.0F, 14.0F, 4.0F, 4.0F), ModelTransform.of(3.0F, -13.0F, -19.2F, 0.0F, -0.04F, -0.1F));
        ModelPartData leftRib1b = leftRib1a.addChild("left_rib1b", ModelPartBuilder.create().uv(454, 89).cuboid(-1.0F, -2.0F, -2.0F, 15.0F, 4.0F, 4.0F), ModelTransform.of(12.4F, 0.0F, 0.0F, 0.0F, 0.0F, 0.82F));
        ModelPartData leftRib1c = leftRib1b.addChild("left_rib1c", ModelPartBuilder.create().uv(446, 97).cuboid(-1.0F, -1.5F, -1.5F, 15.0F, 3.0F, 3.0F), ModelTransform.of(13.4F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7F));
        leftRib1c.addChild("left_rib1d", ModelPartBuilder.create().uv(0, 98).cuboid(-1.0F, -1.5F, -1.5F, 15.0F, 3.0F, 3.0F), ModelTransform.of(13.4F, 0.0F, 0.0F, 0.0F, 0.0F, 0.52F));
        ModelPartData rightRib1a = root.addChild("right_rib1a", ModelPartBuilder.create().uv(76, 90).mirrored().cuboid(-13.0F, -2.0F, -2.0F, 14.0F, 4.0F, 4.0F), ModelTransform.of(-3.0F, -13.0F, -19.2F, 0.0F, 0.04F, 0.1F));
        ModelPartData rightRib1b = rightRib1a.addChild("right_rib1b", ModelPartBuilder.create().uv(454, 89).mirrored().cuboid(-14.0F, -2.0F, -2.0F, 15.0F, 4.0F, 4.0F), ModelTransform.of(-12.4F, 0.0F, 0.0F, 0.0F, 0.0F, -0.82F));
        ModelPartData rightRib1c = rightRib1b.addChild("right_rib1c", ModelPartBuilder.create().uv(446, 97).mirrored().cuboid(-14.0F, -1.5F, -1.5F, 15.0F, 3.0F, 3.0F), ModelTransform.of(-13.4F, 0.0F, 0.0F, 0.0F, 0.0F, -0.7F));
        rightRib1c.addChild("right_rib1d", ModelPartBuilder.create().uv(0, 98).mirrored().cuboid(-14.0F, -1.5F, -1.5F, 15.0F, 3.0F, 3.0F), ModelTransform.of(-13.4F, 0.0F, 0.0F, 0.0F, 0.0F, -0.52F));
        ModelPartData leftRib2a = root.addChild("left_rib2a", ModelPartBuilder.create().uv(0, 90).cuboid(-1.0F, -2.0F, -2.0F, 15.0F, 4.0F, 4.0F), ModelTransform.of(3.0F, -14.0F, -2.4F, 0.0F, 0.02F, -0.1F));
        ModelPartData leftRib2b = leftRib2a.addChild("left_rib2b", ModelPartBuilder.create().uv(350, 83).cuboid(-1.0F, -2.0F, -2.0F, 16.0F, 4.0F, 4.0F), ModelTransform.of(13.4F, 0.0F, 0.0F, 0.0F, 0.0F, 0.82F));
        ModelPartData leftRib2c = leftRib2b.addChild("left_rib2c", ModelPartBuilder.create().uv(112, 92).cuboid(-1.0F, -1.5F, -1.5F, 16.0F, 3.0F, 3.0F), ModelTransform.of(14.4F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7F));
        leftRib2c.addChild("left_rib2d", ModelPartBuilder.create().uv(150, 92).cuboid(-1.0F, -1.5F, -1.5F, 16.0F, 3.0F, 3.0F), ModelTransform.of(14.4F, 0.0F, 0.0F, 0.0F, 0.0F, 0.52F));
        ModelPartData rightRib2a = root.addChild("right_rib2a", ModelPartBuilder.create().uv(0, 90).mirrored().cuboid(-14.0F, -2.0F, -2.0F, 15.0F, 4.0F, 4.0F), ModelTransform.of(-3.0F, -14.0F, -2.4F, 0.0F, -0.02F, 0.1F));
        ModelPartData rightRib2b = rightRib2a.addChild("right_rib2b", ModelPartBuilder.create().uv(350, 83).mirrored().cuboid(-15.0F, -2.0F, -2.0F, 16.0F, 4.0F, 4.0F), ModelTransform.of(-13.4F, 0.0F, 0.0F, 0.0F, 0.0F, -0.82F));
        ModelPartData rightRib2c = rightRib2b.addChild("right_rib2c", ModelPartBuilder.create().uv(112, 92).mirrored().cuboid(-15.0F, -1.5F, -1.5F, 16.0F, 3.0F, 3.0F), ModelTransform.of(-14.4F, 0.0F, 0.0F, 0.0F, 0.0F, -0.7F));
        rightRib2c.addChild("right_rib2d", ModelPartBuilder.create().uv(150, 92).mirrored().cuboid(-15.0F, -1.5F, -1.5F, 16.0F, 3.0F, 3.0F), ModelTransform.of(-14.4F, 0.0F, 0.0F, 0.0F, 0.0F, -0.52F));
        ModelPartData leftRib3a = root.addChild("left_rib3a", ModelPartBuilder.create().uv(294, 90).cuboid(-1.0F, -2.0F, -2.0F, 14.0F, 4.0F, 4.0F), ModelTransform.of(3.0F, -13.6F, 14.4F, 0.0F, 0.08F, -0.1F));
        ModelPartData leftRib3b = leftRib3a.addChild("left_rib3b", ModelPartBuilder.create().uv(38, 90).cuboid(-1.0F, -2.0F, -2.0F, 15.0F, 4.0F, 4.0F), ModelTransform.of(12.4F, 0.0F, 0.0F, 0.0F, 0.0F, 0.82F));
        ModelPartData leftRib3c = leftRib3b.addChild("left_rib3c", ModelPartBuilder.create().uv(36, 98).cuboid(-1.0F, -1.5F, -1.5F, 15.0F, 3.0F, 3.0F), ModelTransform.of(13.4F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7F));
        leftRib3c.addChild("left_rib3d", ModelPartBuilder.create().uv(72, 98).cuboid(-1.0F, -1.5F, -1.5F, 15.0F, 3.0F, 3.0F), ModelTransform.of(13.4F, 0.0F, 0.0F, 0.0F, 0.0F, 0.52F));
        ModelPartData rightRib3a = root.addChild("right_rib3a", ModelPartBuilder.create().uv(294, 90).mirrored().cuboid(-13.0F, -2.0F, -2.0F, 14.0F, 4.0F, 4.0F), ModelTransform.of(-3.0F, -13.6F, 14.4F, 0.0F, -0.08F, 0.1F));
        rightRib3a.addChild("right_rib3b", ModelPartBuilder.create().uv(38, 90).mirrored().cuboid(-14.0F, -2.0F, -2.0F, 15.0F, 4.0F, 4.0F), ModelTransform.of(-12.4F, 0.0F, 0.0F, 0.0F, 0.0F, -0.82F));
        ModelPartData leftRib4a = root.addChild("left_rib4a", ModelPartBuilder.create().uv(330, 91).cuboid(-1.0F, -2.0F, -2.0F, 12.0F, 4.0F, 4.0F), ModelTransform.of(3.0F, -10.6F, 31.2F, 0.0F, 0.14F, -0.1F));
        ModelPartData leftRib4b = leftRib4a.addChild("left_rib4b", ModelPartBuilder.create().uv(226, 91).cuboid(-1.0F, -2.0F, -2.0F, 13.0F, 4.0F, 4.0F), ModelTransform.of(10.4F, 0.0F, 0.0F, 0.0F, 0.0F, 0.82F));
        ModelPartData leftRib4c = leftRib4b.addChild("left_rib4c", ModelPartBuilder.create().uv(292, 98).cuboid(-1.0F, -1.5F, -1.5F, 13.0F, 3.0F, 3.0F), ModelTransform.of(11.4F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7F));
        leftRib4c.addChild("left_rib4d", ModelPartBuilder.create().uv(394, 98).cuboid(-1.0F, -1.5F, -1.5F, 13.0F, 3.0F, 3.0F), ModelTransform.of(11.4F, 0.0F, 0.0F, 0.0F, 0.0F, 0.52F));
        ModelPartData rightRib4a = root.addChild("right_rib4a", ModelPartBuilder.create().uv(330, 91).mirrored().cuboid(-11.0F, -2.0F, -2.0F, 12.0F, 4.0F, 4.0F), ModelTransform.of(-3.0F, -10.6F, 31.2F, 0.0F, -0.14F, 0.1F));
        ModelPartData rightRib4b = rightRib4a.addChild("right_rib4b", ModelPartBuilder.create().uv(226, 91).mirrored().cuboid(-12.0F, -2.0F, -2.0F, 13.0F, 4.0F, 4.0F), ModelTransform.of(-10.4F, 0.0F, 0.0F, 0.0F, 0.0F, -0.82F));
        ModelPartData rightRib4c = rightRib4b.addChild("right_rib4c", ModelPartBuilder.create().uv(292, 98).mirrored().cuboid(-12.0F, -1.5F, -1.5F, 13.0F, 3.0F, 3.0F), ModelTransform.of(-11.4F, 0.0F, 0.0F, 0.0F, 0.0F, -0.7F));
        rightRib4c.addChild("right_rib4d", ModelPartBuilder.create().uv(394, 98).mirrored().cuboid(-12.0F, -1.5F, -1.5F, 13.0F, 3.0F, 3.0F), ModelTransform.of(-11.4F, 0.0F, 0.0F, 0.0F, 0.0F, -0.52F));
        // the skull, its snout let down into the silt; the two long bones of the jaw lie before it as they fell open
        ModelPartData skull = root.addChild("skull", ModelPartBuilder.create().uv(192, 0).cuboid(-13.0F, -9.0F, -21.0F, 26.0F, 14.0F, 20.0F).uv(0, 68).cuboid(-15.0F, -6.0F, -19.0F, 30.0F, 5.0F, 8.0F).uv(322, 33).cuboid(-3.0F, -13.0F, -18.0F, 6.0F, 5.0F, 13.0F), ModelTransform.of(0.0F, -8.0F, -40.0F, 0.26F, 0.0F, 0.0F));
        skull.addChild("snout", ModelPartBuilder.create().uv(284, 0).cuboid(-9.0F, -4.0F, -44.0F, 18.0F, 8.0F, 25.0F).uv(454, 28).cuboid(-6.0F, -2.0F, -57.0F, 12.0F, 6.0F, 14.0F), ModelTransform.NONE);
        skull.addChild("left_cheek", ModelPartBuilder.create().uv(284, 33).cuboid(12.0F, 1.0F, -17.0F, 4.0F, 5.0F, 15.0F), ModelTransform.NONE);
        skull.addChild("right_cheek", ModelPartBuilder.create().uv(284, 33).mirrored().cuboid(-16.0F, 1.0F, -17.0F, 4.0F, 5.0F, 15.0F), ModelTransform.NONE);
        root.addChild("left_jaw", ModelPartBuilder.create().uv(0, 0).cuboid(-2.0F, -5.0F, -46.0F, 4.0F, 5.0F, 48.0F).uv(382, 56).cuboid(-3.0F, -9.0F, -2.0F, 5.0F, 9.0F, 6.0F), ModelTransform.of(15.0F, 24.0F, -46.0F, 0.0F, 0.17F, 0.0F));
        root.addChild("right_jaw", ModelPartBuilder.create().uv(0, 0).mirrored().cuboid(-2.0F, -5.0F, -46.0F, 4.0F, 5.0F, 48.0F).uv(382, 56).mirrored().cuboid(-2.0F, -9.0F, -2.0F, 5.0F, 9.0F, 6.0F), ModelTransform.of(-15.0F, 24.0F, -46.0F, 0.0F, -0.17F, 0.0F));
        // the hands: a shoulder blade, an arm, and four long fingers spread on the ground
        root.addChild("left_blade", ModelPartBuilder.create().uv(120, 52).cuboid(0.0F, -1.0F, -7.0F, 14.0F, 2.0F, 13.0F), ModelTransform.of(9.0F, -11.0F, -27.0F, 0.0F, 0.2F, 0.95F));
        ModelPartData leftArm = root.addChild("left_arm", ModelPartBuilder.create().uv(390, 83).cuboid(0.0F, -2.0F, -2.0F, 16.0F, 4.0F, 4.0F), ModelTransform.of(24.0F, 6.0F, -28.0F, 0.0F, 0.25F, 0.95F));
        root.addChild("left_finger0", ModelPartBuilder.create().uv(400, 108).cuboid(0.0F, -1.0F, -1.0F, 20.0F, 2.0F, 2.0F).uv(486, 108).cuboid(18.0F, -0.5F, -0.5F, 10.0F, 1.0F, 1.0F), ModelTransform.of(33.0F, 22.6F, -28.0F, 0.0F, -0.75F, 0.0F));
        root.addChild("left_finger1", ModelPartBuilder.create().uv(356, 104).cuboid(0.0F, -1.0F, -1.0F, 24.0F, 2.0F, 2.0F).uv(66, 109).cuboid(22.0F, -0.5F, -0.5F, 10.0F, 1.0F, 1.0F), ModelTransform.of(33.6F, 22.6F, -25.8F, 0.0F, -0.35F, 0.0F));
        root.addChild("left_finger2", ModelPartBuilder.create().uv(352, 108).cuboid(0.0F, -1.0F, -1.0F, 22.0F, 2.0F, 2.0F).uv(88, 109).cuboid(20.0F, -0.5F, -0.5F, 10.0F, 1.0F, 1.0F), ModelTransform.of(34.2F, 22.6F, -23.6F, 0.0F, 0.05F, 0.0F));
        root.addChild("left_finger3", ModelPartBuilder.create().uv(0, 109).cuboid(0.0F, -1.0F, -1.0F, 16.0F, 2.0F, 2.0F).uv(110, 109).cuboid(14.0F, -0.5F, -0.5F, 10.0F, 1.0F, 1.0F), ModelTransform.of(34.8F, 22.6F, -21.4F, 0.0F, 0.45F, 0.0F));
        root.addChild("right_blade", ModelPartBuilder.create().uv(120, 52).mirrored().cuboid(-14.0F, -1.0F, -7.0F, 14.0F, 2.0F, 13.0F), ModelTransform.of(-9.0F, -11.0F, -27.0F, 0.0F, -0.2F, -0.95F));
        ModelPartData rightArm = root.addChild("right_arm", ModelPartBuilder.create().uv(390, 83).mirrored().cuboid(-16.0F, -2.0F, -2.0F, 16.0F, 4.0F, 4.0F), ModelTransform.of(-24.0F, 6.0F, -28.0F, 0.0F, -0.25F, -0.95F));
        root.addChild("right_finger0", ModelPartBuilder.create().uv(400, 108).mirrored().cuboid(-20.0F, -1.0F, -1.0F, 20.0F, 2.0F, 2.0F).uv(486, 108).mirrored().cuboid(-28.0F, -0.5F, -0.5F, 10.0F, 1.0F, 1.0F), ModelTransform.of(-33.0F, 22.6F, -28.0F, 0.0F, 0.75F, 0.0F));
        root.addChild("right_finger1", ModelPartBuilder.create().uv(356, 104).mirrored().cuboid(-24.0F, -1.0F, -1.0F, 24.0F, 2.0F, 2.0F).uv(66, 109).mirrored().cuboid(-32.0F, -0.5F, -0.5F, 10.0F, 1.0F, 1.0F), ModelTransform.of(-33.6F, 22.6F, -25.8F, 0.0F, 0.35F, 0.0F));
        root.addChild("right_finger2", ModelPartBuilder.create().uv(352, 108).mirrored().cuboid(-22.0F, -1.0F, -1.0F, 22.0F, 2.0F, 2.0F).uv(88, 109).mirrored().cuboid(-30.0F, -0.5F, -0.5F, 10.0F, 1.0F, 1.0F), ModelTransform.of(-34.2F, 22.6F, -23.6F, 0.0F, -0.05F, 0.0F));
        root.addChild("right_finger3", ModelPartBuilder.create().uv(0, 109).mirrored().cuboid(-16.0F, -1.0F, -1.0F, 16.0F, 2.0F, 2.0F).uv(110, 109).mirrored().cuboid(-24.0F, -0.5F, -0.5F, 10.0F, 1.0F, 1.0F), ModelTransform.of(-34.8F, 22.6F, -21.4F, 0.0F, -0.45F, 0.0F));
        // the flukes: a fan of bones to either side
        root.addChild("left_fluke0", ModelPartBuilder.create().uv(300, 104).cuboid(0.0F, -1.0F, -1.0F, 26.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 22.4F, 104.0F, 0.0F, 0.05F, 0.0F));
        root.addChild("left_fluke1", ModelPartBuilder.create().uv(300, 108).cuboid(0.0F, -1.0F, -1.0F, 24.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 22.2F, 104.0F, 0.0F, -0.3F, 0.0F));
        root.addChild("left_fluke2", ModelPartBuilder.create().uv(444, 108).cuboid(0.0F, -1.0F, -1.0F, 19.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 22.0F, 104.0F, 0.0F, -0.62F, 0.0F));
        root.addChild("left_fluke3", ModelPartBuilder.create().uv(36, 109).cuboid(0.0F, -1.0F, -1.0F, 13.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 21.8F, 104.0F, 0.0F, -0.95F, 0.0F));
        root.addChild("right_fluke0", ModelPartBuilder.create().uv(300, 104).mirrored().cuboid(-26.0F, -1.0F, -1.0F, 26.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 22.4F, 104.0F, 0.0F, -0.05F, 0.0F));
        root.addChild("right_fluke1", ModelPartBuilder.create().uv(300, 108).mirrored().cuboid(-24.0F, -1.0F, -1.0F, 24.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 22.2F, 104.0F, 0.0F, 0.3F, 0.0F));
        root.addChild("right_fluke2", ModelPartBuilder.create().uv(444, 108).mirrored().cuboid(-19.0F, -1.0F, -1.0F, 19.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 22.0F, 104.0F, 0.0F, 0.62F, 0.0F));
        root.addChild("right_fluke3", ModelPartBuilder.create().uv(36, 109).mirrored().cuboid(-13.0F, -1.0F, -1.0F, 13.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 21.8F, 104.0F, 0.0F, 0.95F, 0.0F));
        // what has grown on it: moss along the back and the brow, weed hanging from the ribs, a few flowers
        root.addChild("moss", ModelPartBuilder.create().uv(104, 0).cuboid(-5.0F, -1.0F, -24.0F, 10.0F, 2.0F, 34.0F).uv(370, 0).cuboid(-4.0F, -1.0F, 10.0F, 8.0F, 2.0F, 26.0F), ModelTransform.of(0.0F, -17.6F, 0.0F, -0.02F, 0.0F, 0.0F));
        skull.addChild("moss_brow", ModelPartBuilder.create().uv(184, 51).cuboid(-10.0F, -10.0F, -15.0F, 20.0F, 2.0F, 13.0F), ModelTransform.NONE);
        root.addChild("weed0", ModelPartBuilder.create().uv(500, 74).cuboid(-3.0F, 0.0F, 0.0F, 6.0F, 12.0F, 0.0F), ModelTransform.of(21.0F, -9.0F, -19.2F, 0.0F, 0.3F, 0.0F));
        root.addChild("weed1", ModelPartBuilder.create().uv(272, 34).cuboid(-3.0F, 0.0F, 0.0F, 6.0F, 14.0F, 0.0F), ModelTransform.of(-19.0F, -10.0F, -2.4F, 0.0F, -0.4F, 0.0F));
        root.addChild("weed2", ModelPartBuilder.create().uv(282, 80).cuboid(-3.0F, 0.0F, 0.0F, 6.0F, 11.0F, 0.0F), ModelTransform.of(24.0F, -5.0F, 14.4F, 0.0F, 0.2F, 0.0F));
        root.addChild("weed3", ModelPartBuilder.create().uv(294, 80).cuboid(-3.0F, 0.0F, 0.0F, 6.0F, 10.0F, 0.0F), ModelTransform.of(-24.0F, -3.0F, -19.2F, 0.0F, 0.5F, 0.0F));
        root.addChild("weed4", ModelPartBuilder.create().uv(258, 79).cuboid(-3.0F, 0.0F, 0.0F, 6.0F, 12.0F, 0.0F), ModelTransform.of(13.0F, -13.0F, 31.2F, 0.0F, -0.2F, 0.0F));
        root.addChild("weed5", ModelPartBuilder.create().uv(270, 68).cuboid(-3.0F, 0.0F, 0.0F, 6.0F, 13.0F, 0.0F), ModelTransform.of(-14.0F, -13.0F, 14.4F, 0.0F, 0.1F, 0.0F));
        root.addChild("sprig0", ModelPartBuilder.create().uv(432, 56).cuboid(-4.0F, -8.0F, 0.0F, 8.0F, 8.0F, 0.0F).uv(120, 36).cuboid(0.0F, -8.0F, -4.0F, 0.0F, 8.0F, 8.0F), ModelTransform.of(3.0F, -18.8F, -10.0F, 0.0F, 0.6F, 0.0F));
        root.addChild("sprig1", ModelPartBuilder.create().uv(492, 89).cuboid(-4.0F, -8.0F, 0.0F, 8.0F, 8.0F, 0.0F).uv(136, 36).cuboid(0.0F, -8.0F, -4.0F, 0.0F, 8.0F, 8.0F), ModelTransform.of(-3.0F, -18.8F, 6.0F, 0.0F, 1.6F, 0.0F));
        root.addChild("sprig2", ModelPartBuilder.create().uv(430, 90).cuboid(-4.0F, -8.0F, 0.0F, 8.0F, 8.0F, 0.0F).uv(152, 36).cuboid(0.0F, -8.0F, -4.0F, 0.0F, 8.0F, 8.0F), ModelTransform.of(2.0F, -18.4F, 22.0F, 0.0F, 2.6F, 0.0F));
        root.addChild("sprig3", ModelPartBuilder.create().uv(362, 91).cuboid(-4.0F, -8.0F, 0.0F, 8.0F, 8.0F, 0.0F).uv(168, 36).cuboid(0.0F, -8.0F, -4.0F, 0.0F, 8.0F, 8.0F), ModelTransform.of(-6.0F, -17.5F, -49.0F, 0.0F, 3.6F, 0.0F));
        root.addChild("sprig4", ModelPartBuilder.create().uv(378, 91).cuboid(-4.0F, -8.0F, 0.0F, 8.0F, 8.0F, 0.0F).uv(454, 48).cuboid(0.0F, -8.0F, -4.0F, 0.0F, 8.0F, 8.0F), ModelTransform.of(6.0F, -17.0F, -56.0F, 0.0F, 4.6F, 0.0F));
        // and where grass of the deep is planted on a rib: a tuft of it, high and alight
        root.addChild("tuft0", ModelPartBuilder.create().uv(350, 71).cuboid(-5.0F, -1.0F, -5.0F, 10.0F, 2.0F, 10.0F).uv(432, 64).cuboid(-7.0F, -15.0F, 0.0F, 14.0F, 14.0F, 0.0F).uv(438, 0).cuboid(0.0F, -15.0F, -7.0F, 0.0F, 14.0F, 14.0F), ModelTransform.of(0.0F, -15.0F, -36.0F, 0.0F, 0.5F, 0.0F));
        root.addChild("tuft1", ModelPartBuilder.create().uv(390, 71).cuboid(-5.0F, -1.0F, -5.0F, 10.0F, 2.0F, 10.0F).uv(174, 66).cuboid(-7.0F, -15.0F, 0.0F, 14.0F, 14.0F, 0.0F).uv(466, 0).cuboid(0.0F, -15.0F, -7.0F, 0.0F, 14.0F, 14.0F), ModelTransform.of(0.0F, -17.5F, -19.2F, 0.0F, 1.4F, 0.0F));
        root.addChild("tuft2", ModelPartBuilder.create().uv(460, 77).cuboid(-5.0F, -1.0F, -5.0F, 10.0F, 2.0F, 10.0F).uv(202, 66).cuboid(-7.0F, -15.0F, 0.0F, 14.0F, 14.0F, 0.0F).uv(370, 28).cuboid(0.0F, -15.0F, -7.0F, 0.0F, 14.0F, 14.0F), ModelTransform.of(0.0F, -18.5F, -2.4F, 0.0F, 2.3F, 0.0F));
        root.addChild("tuft3", ModelPartBuilder.create().uv(112, 80).cuboid(-5.0F, -1.0F, -5.0F, 10.0F, 2.0F, 10.0F).uv(230, 66).cuboid(-7.0F, -15.0F, 0.0F, 14.0F, 14.0F, 0.0F).uv(398, 28).cuboid(0.0F, -15.0F, -7.0F, 0.0F, 14.0F, 14.0F), ModelTransform.of(0.0F, -18.1F, 14.4F, 0.0F, 3.2F, 0.0F));
        root.addChild("tuft4", ModelPartBuilder.create().uv(152, 80).cuboid(-5.0F, -1.0F, -5.0F, 10.0F, 2.0F, 10.0F).uv(310, 66).cuboid(-7.0F, -15.0F, 0.0F, 14.0F, 14.0F, 0.0F).uv(426, 28).cuboid(0.0F, -15.0F, -7.0F, 0.0F, 14.0F, 14.0F), ModelTransform.of(0.0F, -15.1F, 31.2F, 0.0F, 4.1F, 0.0F));
        // when it sings the garden flowers
        root.addChild("bloom0", ModelPartBuilder.create().uv(306, 80).cuboid(-4.0F, -9.0F, 0.0F, 8.0F, 9.0F, 0.0F).uv(494, 0).cuboid(0.0F, -9.0F, -4.0F, 0.0F, 9.0F, 8.0F), ModelTransform.of(4.0F, -18.8F, -26.0F, 0.0F, 0.3F, 0.0F));
        root.addChild("bloom1", ModelPartBuilder.create().uv(322, 80).cuboid(-4.0F, -9.0F, 0.0F, 8.0F, 9.0F, 0.0F).uv(192, 34).cuboid(0.0F, -9.0F, -4.0F, 0.0F, 9.0F, 8.0F), ModelTransform.of(-4.0F, -19.0F, -12.0F, 0.0F, 1.4F, 0.0F));
        root.addChild("bloom2", ModelPartBuilder.create().uv(0, 81).cuboid(-4.0F, -9.0F, 0.0F, 8.0F, 9.0F, 0.0F).uv(208, 34).cuboid(0.0F, -9.0F, -4.0F, 0.0F, 9.0F, 8.0F), ModelTransform.of(4.0F, -19.0F, 2.0F, 0.0F, 2.5F, 0.0F));
        root.addChild("bloom3", ModelPartBuilder.create().uv(16, 81).cuboid(-4.0F, -9.0F, 0.0F, 8.0F, 9.0F, 0.0F).uv(224, 34).cuboid(0.0F, -9.0F, -4.0F, 0.0F, 9.0F, 8.0F), ModelTransform.of(-3.0F, -18.4F, 17.0F, 0.0F, 3.6F, 0.0F));
        root.addChild("bloom4", ModelPartBuilder.create().uv(32, 81).cuboid(-4.0F, -9.0F, 0.0F, 8.0F, 9.0F, 0.0F).uv(240, 34).cuboid(0.0F, -9.0F, -4.0F, 0.0F, 9.0F, 8.0F), ModelTransform.of(3.0F, -17.0F, 28.0F, 0.0F, 4.7F, 0.0F));
        root.addChild("bloom5", ModelPartBuilder.create().uv(48, 81).cuboid(-4.0F, -9.0F, 0.0F, 8.0F, 9.0F, 0.0F).uv(256, 34).cuboid(0.0F, -9.0F, -4.0F, 0.0F, 9.0F, 8.0F), ModelTransform.of(-9.0F, -17.6F, -52.0F, 0.0F, 5.8F, 0.0F));
        root.addChild("bloom6", ModelPartBuilder.create().uv(64, 81).cuboid(-4.0F, -9.0F, 0.0F, 8.0F, 9.0F, 0.0F).uv(104, 36).cuboid(0.0F, -9.0F, -4.0F, 0.0F, 9.0F, 8.0F), ModelTransform.of(9.0F, -17.0F, -47.0F, 0.0F, 6.9F, 0.0F));
        return TexturedModelData.of(data, 512, 128);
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
