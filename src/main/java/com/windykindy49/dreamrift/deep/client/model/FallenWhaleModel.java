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
 * The fallen whale: the bones of the sky whale (client/model/SkyWhaleModel), of its length and breadth. Seventeen vertebrae, five pairs of ribs one can walk between, the skull with its snout in the silt,
 * hands and flukes spread on the ground. The bones are told in quarters of a block, as a ghast is; the garden that grows on them is told as plants are, and drawn over them, as a mooshroom has its mushrooms.
 */
public final class FallenWhaleModel {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("deep_fallen_whale"), "main"), GARDEN = new EntityModelLayer(Dreamrift.id("deep_fallen_whale"), "garden");
    /** So many times the bones are enlarged where they are drawn. */
    public static final float LARGE = 4.0F;
    public static final int RIBS = 5, BLOOMS = 7;
    public final ModelPart root, garden;
    private final ModelPart skull, moss;
    private final ModelPart[] tufts = new ModelPart[RIBS], blooms = new ModelPart[BLOOMS], weeds = new ModelPart[6], sprigs = new ModelPart[5], left = new ModelPart[RIBS], right = new ModelPart[RIBS];

    public FallenWhaleModel(ModelPart bones, ModelPart garden) {
        this.root = bones;
        this.garden = garden;
        this.skull = bones.getChild("skull");
        this.moss = bones.getChild("moss");
        for (int i = 0; i < RIBS; i++) {
            this.tufts[i] = garden.getChild("tuft" + i);
            this.sprigs[i] = garden.getChild("sprig" + i);
            this.left[i] = bones.getChild("left_rib" + i + "a");
            this.right[i] = bones.getChild("right_rib" + i + "a");
        }
        for (int i = 0; i < BLOOMS; i++) {
            this.blooms[i] = garden.getChild("bloom" + i);
        }
        for (int i = 0; i < this.weeds.length; i++) {
            this.weeds[i] = garden.getChild("weed" + i);
        }
    }

    // ---- made by tools/deep_whale.py
    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        // the spine: it sinks from the shoulders to the head, runs level over the ribs and goes down into the silt at the tail
        root.addChild("bone0", ModelPartBuilder.create().uv(0, 0).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 4.0F, 3.0F).uv(14, 0).cuboid(-0.5F, -4.0F, -1.0F, 1.0F, 5.0F, 2.0F), ModelTransform.of(0.0F, -6.75F, -18.0F, 0.1745F, 0.0F, 0.0F));
        root.addChild("bone1", ModelPartBuilder.create().uv(0, 0).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 4.0F, 3.0F).uv(14, 0).cuboid(-0.5F, -4.0F, -1.0F, 1.0F, 5.0F, 2.0F).uv(20, 0).cuboid(-5.0F, 1.0F, -1.0F, 10.0F, 1.0F, 2.0F), ModelTransform.of(0.0F, -7.5F, -13.8F, 0.1222F, 0.0F, 0.0F));
        root.addChild("bone2", ModelPartBuilder.create().uv(0, 0).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 4.0F, 3.0F).uv(14, 0).cuboid(-0.5F, -4.0F, -1.0F, 1.0F, 5.0F, 2.0F), ModelTransform.of(0.0F, -8.0F, -9.6F, 0.0698F, 0.0F, 0.0F));
        root.addChild("bone3", ModelPartBuilder.create().uv(0, 0).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 4.0F, 3.0F).uv(14, 0).cuboid(-0.5F, -4.0F, -1.0F, 1.0F, 5.0F, 2.0F).uv(20, 0).cuboid(-5.0F, 1.0F, -1.0F, 10.0F, 1.0F, 2.0F), ModelTransform.of(0.0F, -8.3F, -5.4F, 0.0524F, 0.0F, 0.0F));
        root.addChild("bone4", ModelPartBuilder.create().uv(0, 0).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 4.0F, 3.0F).uv(14, 0).cuboid(-0.5F, -4.0F, -1.0F, 1.0F, 5.0F, 2.0F), ModelTransform.pivot(0.0F, -8.5F, -1.2F));
        root.addChild("bone5", ModelPartBuilder.create().uv(0, 0).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 4.0F, 3.0F).uv(14, 0).cuboid(-0.5F, -4.0F, -1.0F, 1.0F, 5.0F, 2.0F).uv(20, 0).cuboid(-5.0F, 1.0F, -1.0F, 10.0F, 1.0F, 2.0F), ModelTransform.of(0.0F, -8.5F, 3.0F, -0.0524F, 0.0F, 0.0F));
        root.addChild("bone6", ModelPartBuilder.create().uv(0, 0).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 4.0F, 3.0F).uv(14, 0).cuboid(-0.5F, -4.0F, -1.0F, 1.0F, 5.0F, 2.0F), ModelTransform.of(0.0F, -8.3F, 7.2F, -0.1222F, 0.0F, 0.0F));
        root.addChild("bone7", ModelPartBuilder.create().uv(0, 0).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 4.0F, 3.0F).uv(14, 0).cuboid(-0.5F, -4.0F, -1.0F, 1.0F, 5.0F, 2.0F).uv(20, 0).cuboid(-5.0F, 1.0F, -1.0F, 10.0F, 1.0F, 2.0F), ModelTransform.of(0.0F, -7.8F, 11.4F, -0.2269F, 0.0F, 0.0F));
        root.addChild("bone8", ModelPartBuilder.create().uv(0, 0).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 4.0F, 3.0F).uv(44, 0).cuboid(-0.5F, -3.0F, -1.0F, 1.0F, 4.0F, 2.0F), ModelTransform.of(0.0F, -6.8F, 15.6F, -0.3665F, 0.0F, 0.0F));
        root.addChild("bone9", ModelPartBuilder.create().uv(0, 0).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 4.0F, 3.0F).uv(44, 0).cuboid(-0.5F, -3.0F, -1.0F, 1.0F, 4.0F, 2.0F).uv(50, 0).cuboid(-4.0F, 1.0F, -1.0F, 8.0F, 1.0F, 2.0F), ModelTransform.of(0.0F, -5.2F, 19.8F, -0.4712F, 0.0F, 0.0F));
        root.addChild("bone10", ModelPartBuilder.create().uv(0, 0).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 4.0F, 3.0F).uv(44, 0).cuboid(-0.5F, -3.0F, -1.0F, 1.0F, 4.0F, 2.0F).uv(50, 0).cuboid(-4.0F, 1.0F, -1.0F, 8.0F, 1.0F, 2.0F), ModelTransform.of(0.0F, -3.1F, 24.0F, -0.5236F, 0.0F, 0.0F));
        root.addChild("bone11", ModelPartBuilder.create().uv(70, 0).cuboid(-1.5F, 0.0F, -2.0F, 3.0F, 3.0F, 3.0F).uv(82, 0).cuboid(-0.5F, -2.0F, -1.0F, 1.0F, 3.0F, 2.0F).uv(88, 0).cuboid(-3.0F, 1.0F, -1.0F, 6.0F, 1.0F, 2.0F), ModelTransform.of(0.0F, -0.7F, 28.2F, -0.5411F, 0.0F, 0.0F));
        root.addChild("bone12", ModelPartBuilder.create().uv(70, 0).cuboid(-1.5F, 0.0F, -2.0F, 3.0F, 3.0F, 3.0F).uv(82, 0).cuboid(-0.5F, -2.0F, -1.0F, 1.0F, 3.0F, 2.0F).uv(88, 0).cuboid(-3.0F, 1.0F, -1.0F, 6.0F, 1.0F, 2.0F), ModelTransform.of(0.0F, 1.8F, 32.4F, -0.5236F, 0.0F, 0.0F));
        root.addChild("bone13", ModelPartBuilder.create().uv(70, 0).cuboid(-1.5F, 0.0F, -2.0F, 3.0F, 3.0F, 3.0F).uv(82, 0).cuboid(-0.5F, -2.0F, -1.0F, 1.0F, 3.0F, 2.0F).uv(104, 0).cuboid(-2.5F, 1.0F, -1.0F, 5.0F, 1.0F, 2.0F), ModelTransform.of(0.0F, 4.2F, 36.6F, -0.4712F, 0.0F, 0.0F));
        root.addChild("bone14", ModelPartBuilder.create().uv(118, 0).cuboid(-1.0F, 0.0F, -2.0F, 2.0F, 2.0F, 3.0F).uv(20, 3).cuboid(-0.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F).uv(104, 0).cuboid(-2.5F, 1.0F, -1.0F, 5.0F, 1.0F, 2.0F), ModelTransform.of(0.0F, 6.3F, 40.8F, -0.384F, 0.0F, 0.0F));
        root.addChild("bone15", ModelPartBuilder.create().uv(118, 0).cuboid(-1.0F, 0.0F, -2.0F, 2.0F, 2.0F, 3.0F).uv(20, 3).cuboid(-0.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 8.0F, 45.0F, -0.2967F, 0.0F, 0.0F));
        root.addChild("bone16", ModelPartBuilder.create().uv(118, 0).cuboid(-1.0F, 0.0F, -2.0F, 2.0F, 2.0F, 3.0F).uv(20, 3).cuboid(-0.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 9.3F, 49.2F, -0.2269F, 0.0F, 0.0F));
        // five pairs of ribs, each of four lengths that bow out and in again; one of them is broken
        ModelPartData leftRib0a = root.addChild("left_rib0a", ModelPartBuilder.create().uv(26, 3).cuboid(-1.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F), ModelTransform.of(1.5F, -5.25F, -18.0F, 0.0F, -0.1047F, -0.1047F));
        ModelPartData leftRib0b = leftRib0a.addChild("left_rib0b", ModelPartBuilder.create().uv(50, 3).cuboid(-1.0F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F), ModelTransform.of(5.0F, 0.0F, 0.06F, 0.0F, 0.0F, 0.8203F));
        ModelPartData leftRib0c = leftRib0b.addChild("left_rib0c", ModelPartBuilder.create().uv(50, 3).cuboid(-1.0F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F), ModelTransform.of(6.0F, 0.0F, -0.06F, 0.0F, 0.0F, 0.6981F));
        leftRib0c.addChild("left_rib0d", ModelPartBuilder.create().uv(50, 3).cuboid(-1.0F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F), ModelTransform.of(6.0F, 0.0F, 0.06F, 0.0F, 0.0F, 0.5236F));
        ModelPartData rightRib0a = root.addChild("right_rib0a", ModelPartBuilder.create().uv(26, 3).mirrored().cuboid(-5.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F).mirrored(false), ModelTransform.of(-1.5F, -5.25F, -18.0F, 0.0F, 0.1047F, 0.1047F));
        ModelPartData rightRib0b = rightRib0a.addChild("right_rib0b", ModelPartBuilder.create().uv(50, 3).mirrored().cuboid(-6.0F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F).mirrored(false), ModelTransform.of(-5.0F, 0.0F, 0.06F, 0.0F, 0.0F, -0.8203F));
        ModelPartData rightRib0c = rightRib0b.addChild("right_rib0c", ModelPartBuilder.create().uv(50, 3).mirrored().cuboid(-6.0F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F).mirrored(false), ModelTransform.of(-6.0F, 0.0F, -0.06F, 0.0F, 0.0F, -0.6981F));
        rightRib0c.addChild("right_rib0d", ModelPartBuilder.create().uv(50, 3).mirrored().cuboid(-6.0F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F).mirrored(false), ModelTransform.of(-6.0F, 0.0F, 0.06F, 0.0F, 0.0F, -0.5236F));
        ModelPartData leftRib1a = root.addChild("left_rib1a", ModelPartBuilder.create().uv(50, 3).cuboid(-1.0F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F), ModelTransform.of(1.5F, -6.5F, -9.6F, 0.0F, -0.0349F, -0.1047F));
        ModelPartData leftRib1b = leftRib1a.addChild("left_rib1b", ModelPartBuilder.create().uv(88, 3).cuboid(-1.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F), ModelTransform.of(6.0F, 0.0F, 0.06F, 0.0F, 0.0F, 0.8203F));
        ModelPartData leftRib1c = leftRib1b.addChild("left_rib1c", ModelPartBuilder.create().uv(88, 3).cuboid(-1.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F), ModelTransform.of(7.0F, 0.0F, -0.06F, 0.0F, 0.0F, 0.6981F));
        leftRib1c.addChild("left_rib1d", ModelPartBuilder.create().uv(88, 3).cuboid(-1.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F), ModelTransform.of(7.0F, 0.0F, 0.06F, 0.0F, 0.0F, 0.5236F));
        ModelPartData rightRib1a = root.addChild("right_rib1a", ModelPartBuilder.create().uv(50, 3).mirrored().cuboid(-6.0F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F).mirrored(false), ModelTransform.of(-1.5F, -6.5F, -9.6F, 0.0F, 0.0349F, 0.1047F));
        ModelPartData rightRib1b = rightRib1a.addChild("right_rib1b", ModelPartBuilder.create().uv(88, 3).mirrored().cuboid(-7.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F).mirrored(false), ModelTransform.of(-6.0F, 0.0F, 0.06F, 0.0F, 0.0F, -0.8203F));
        ModelPartData rightRib1c = rightRib1b.addChild("right_rib1c", ModelPartBuilder.create().uv(88, 3).mirrored().cuboid(-7.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F).mirrored(false), ModelTransform.of(-7.0F, 0.0F, -0.06F, 0.0F, 0.0F, -0.6981F));
        rightRib1c.addChild("right_rib1d", ModelPartBuilder.create().uv(88, 3).mirrored().cuboid(-7.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F).mirrored(false), ModelTransform.of(-7.0F, 0.0F, 0.06F, 0.0F, 0.0F, -0.5236F));
        ModelPartData leftRib2a = root.addChild("left_rib2a", ModelPartBuilder.create().uv(88, 3).cuboid(-1.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F), ModelTransform.of(1.5F, -7.0F, -1.2F, 0.0F, 0.0175F, -0.1047F));
        ModelPartData leftRib2b = leftRib2a.addChild("left_rib2b", ModelPartBuilder.create().uv(88, 3).cuboid(-1.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F), ModelTransform.of(7.0F, 0.0F, 0.06F, 0.0F, 0.0F, 0.8203F));
        ModelPartData leftRib2c = leftRib2b.addChild("left_rib2c", ModelPartBuilder.create().uv(88, 3).cuboid(-1.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F), ModelTransform.of(7.0F, 0.0F, -0.06F, 0.0F, 0.0F, 0.6981F));
        leftRib2c.addChild("left_rib2d", ModelPartBuilder.create().uv(88, 3).cuboid(-1.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F), ModelTransform.of(7.0F, 0.0F, 0.06F, 0.0F, 0.0F, 0.5236F));
        ModelPartData rightRib2a = root.addChild("right_rib2a", ModelPartBuilder.create().uv(88, 3).mirrored().cuboid(-7.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F).mirrored(false), ModelTransform.of(-1.5F, -7.0F, -1.2F, 0.0F, -0.0175F, 0.1047F));
        ModelPartData rightRib2b = rightRib2a.addChild("right_rib2b", ModelPartBuilder.create().uv(88, 3).mirrored().cuboid(-7.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F).mirrored(false), ModelTransform.of(-7.0F, 0.0F, 0.06F, 0.0F, 0.0F, -0.8203F));
        ModelPartData rightRib2c = rightRib2b.addChild("right_rib2c", ModelPartBuilder.create().uv(88, 3).mirrored().cuboid(-7.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F).mirrored(false), ModelTransform.of(-7.0F, 0.0F, -0.06F, 0.0F, 0.0F, -0.6981F));
        rightRib2c.addChild("right_rib2d", ModelPartBuilder.create().uv(88, 3).mirrored().cuboid(-7.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F).mirrored(false), ModelTransform.of(-7.0F, 0.0F, 0.06F, 0.0F, 0.0F, -0.5236F));
        ModelPartData leftRib3a = root.addChild("left_rib3a", ModelPartBuilder.create().uv(50, 3).cuboid(-1.0F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F), ModelTransform.of(1.5F, -6.8F, 7.2F, 0.0F, 0.0873F, -0.1047F));
        ModelPartData leftRib3b = leftRib3a.addChild("left_rib3b", ModelPartBuilder.create().uv(88, 3).cuboid(-1.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F), ModelTransform.of(6.0F, 0.0F, 0.06F, 0.0F, 0.0F, 0.8203F));
        ModelPartData leftRib3c = leftRib3b.addChild("left_rib3c", ModelPartBuilder.create().uv(88, 3).cuboid(-1.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F), ModelTransform.of(7.0F, 0.0F, -0.06F, 0.0F, 0.0F, 0.6981F));
        leftRib3c.addChild("left_rib3d", ModelPartBuilder.create().uv(88, 3).cuboid(-1.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F), ModelTransform.of(7.0F, 0.0F, 0.06F, 0.0F, 0.0F, 0.5236F));
        ModelPartData rightRib3a = root.addChild("right_rib3a", ModelPartBuilder.create().uv(50, 3).mirrored().cuboid(-6.0F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F).mirrored(false), ModelTransform.of(-1.5F, -6.8F, 7.2F, 0.0F, -0.0873F, 0.1047F));
        rightRib3a.addChild("right_rib3b", ModelPartBuilder.create().uv(88, 3).mirrored().cuboid(-7.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F).mirrored(false), ModelTransform.of(-6.0F, 0.0F, 0.06F, 0.0F, 0.0F, -0.8203F));
        ModelPartData leftRib4a = root.addChild("left_rib4a", ModelPartBuilder.create().uv(26, 3).cuboid(-1.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F), ModelTransform.of(1.5F, -5.3F, 15.6F, 0.0F, 0.1396F, -0.1047F));
        ModelPartData leftRib4b = leftRib4a.addChild("left_rib4b", ModelPartBuilder.create().uv(50, 3).cuboid(-1.0F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F), ModelTransform.of(5.0F, 0.0F, 0.06F, 0.0F, 0.0F, 0.8203F));
        ModelPartData leftRib4c = leftRib4b.addChild("left_rib4c", ModelPartBuilder.create().uv(50, 3).cuboid(-1.0F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F), ModelTransform.of(6.0F, 0.0F, -0.06F, 0.0F, 0.0F, 0.6981F));
        leftRib4c.addChild("left_rib4d", ModelPartBuilder.create().uv(50, 3).cuboid(-1.0F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F), ModelTransform.of(6.0F, 0.0F, 0.06F, 0.0F, 0.0F, 0.5236F));
        ModelPartData rightRib4a = root.addChild("right_rib4a", ModelPartBuilder.create().uv(26, 3).mirrored().cuboid(-5.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F).mirrored(false), ModelTransform.of(-1.5F, -5.3F, 15.6F, 0.0F, -0.1396F, 0.1047F));
        ModelPartData rightRib4b = rightRib4a.addChild("right_rib4b", ModelPartBuilder.create().uv(50, 3).mirrored().cuboid(-6.0F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F).mirrored(false), ModelTransform.of(-5.0F, 0.0F, 0.06F, 0.0F, 0.0F, -0.8203F));
        ModelPartData rightRib4c = rightRib4b.addChild("right_rib4c", ModelPartBuilder.create().uv(50, 3).mirrored().cuboid(-6.0F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F).mirrored(false), ModelTransform.of(-6.0F, 0.0F, -0.06F, 0.0F, 0.0F, -0.6981F));
        rightRib4c.addChild("right_rib4d", ModelPartBuilder.create().uv(50, 3).mirrored().cuboid(-6.0F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F).mirrored(false), ModelTransform.of(-6.0F, 0.0F, 0.06F, 0.0F, 0.0F, -0.5236F));
        root.addChild("broken", ModelPartBuilder.create().uv(88, 3).cuboid(-4.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F), ModelTransform.of(-15.0F, 11.0F, 9.0F, 0.0F, 0.6632F, 0.0698F));
        // the skull, its snout let down into the silt; the two long bones of the jaw lie before it as they fell open
        ModelPartData skull = root.addChild("skull", ModelPartBuilder.create().uv(0, 7).cuboid(-7.0F, -5.0F, -10.0F, 14.0F, 7.0F, 10.0F).uv(48, 7).cuboid(-8.0F, -6.0F, -10.0F, 16.0F, 2.0F, 6.0F).uv(92, 7).cuboid(-2.0F, -8.0F, -9.0F, 4.0F, 2.0F, 7.0F).uv(48, 15).cuboid(-6.0F, -4.0F, 0.0F, 12.0F, 3.0F, 2.0F).uv(76, 16).cuboid(-5.0F, -2.0F, -22.0F, 10.0F, 4.0F, 13.0F).uv(48, 20).cuboid(-1.0F, -3.0F, -22.0F, 2.0F, 1.0F, 12.0F).uv(0, 24).cuboid(-3.0F, -1.0F, -29.0F, 6.0F, 3.0F, 8.0F).uv(80, 59).cuboid(-6.0F, -7.0F, -9.0F, 12.0F, 2.0F, 6.0F), ModelTransform.of(0.0F, -4.0F, -20.0F, 0.2618F, 0.0F, 0.0F));
        skull.addChild("cheek_left", ModelPartBuilder.create().uv(28, 33).cuboid(0.0F, 0.0F, 0.0F, 2.0F, 2.0F, 9.0F), ModelTransform.pivot(6.0F, 1.0F, -10.0F));
        skull.addChild("cheek_right", ModelPartBuilder.create().uv(28, 33).mirrored().cuboid(-2.0F, 0.0F, 0.0F, 2.0F, 2.0F, 9.0F).mirrored(false), ModelTransform.pivot(-6.0F, 1.0F, -10.0F));
        root.addChild("jaw_left", ModelPartBuilder.create().uv(50, 33).cuboid(-1.0F, -2.0F, -23.0F, 2.0F, 2.0F, 24.0F).uv(114, 5).cuboid(-2.0F, -5.0F, -2.0F, 3.0F, 4.0F, 3.0F), ModelTransform.of(7.5F, 12.0F, -23.0F, 0.0F, 0.1745F, 0.0F));
        root.addChild("jaw_right", ModelPartBuilder.create().uv(50, 33).mirrored().cuboid(-1.0F, -2.0F, -23.0F, 2.0F, 2.0F, 24.0F).mirrored(false).uv(114, 5).mirrored().cuboid(-1.0F, -5.0F, -2.0F, 3.0F, 4.0F, 3.0F).mirrored(false), ModelTransform.of(-7.5F, 12.0F, -23.0F, 0.0F, -0.1745F, 0.0F));
        // what is left of the sieve it sang through
        skull.addChild("comb_left", ModelPartBuilder.create().uv(102, 33).cuboid(0.0F, 0.0F, -11.0F, 0.0F, 4.0F, 11.0F, Flat.X), ModelTransform.of(4.5F, 2.0F, -10.0F, 0.0F, 0.0F, -0.1047F));
        skull.addChild("comb_right", ModelPartBuilder.create().uv(102, 33).mirrored().cuboid(0.0F, 0.0F, -11.0F, 0.0F, 4.0F, 11.0F, Flat.X).mirrored(false), ModelTransform.of(-4.5F, 2.0F, -10.0F, 0.0F, 0.0F, 0.1047F));
        skull.addChild("combfore_left", ModelPartBuilder.create().uv(28, 24).cuboid(0.0F, 0.0F, -6.0F, 0.0F, 3.0F, 6.0F, Flat.X), ModelTransform.of(2.6F, 2.0F, -22.0F, 0.0F, 0.0F, -0.1047F));
        skull.addChild("combfore_right", ModelPartBuilder.create().uv(28, 24).mirrored().cuboid(0.0F, 0.0F, -6.0F, 0.0F, 3.0F, 6.0F, Flat.X).mirrored(false), ModelTransform.of(-2.6F, 2.0F, -22.0F, 0.0F, 0.0F, 0.1047F));
        // the hands: a shoulder blade, an arm, and four long fingers spread on the ground; and the flukes, a fan of bones to either side
        root.addChild("blade_left", ModelPartBuilder.create().uv(0, 35).cuboid(0.0F, -1.0F, -3.0F, 7.0F, 1.0F, 6.0F), ModelTransform.of(4.5F, -5.5F, -13.5F, 0.0F, 0.192F, 0.9425F));
        root.addChild("blade_right", ModelPartBuilder.create().uv(0, 35).mirrored().cuboid(-7.0F, -1.0F, -3.0F, 7.0F, 1.0F, 6.0F).mirrored(false), ModelTransform.of(-4.5F, -5.5F, -13.5F, 0.0F, -0.192F, -0.9425F));
        root.addChild("arm_left", ModelPartBuilder.create().uv(0, 42).cuboid(0.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F), ModelTransform.of(12.0F, 3.0F, -14.0F, 0.0F, 0.2443F, 0.9425F));
        root.addChild("arm_right", ModelPartBuilder.create().uv(0, 42).mirrored().cuboid(-8.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F).mirrored(false), ModelTransform.of(-12.0F, 3.0F, -14.0F, 0.0F, -0.2443F, -0.9425F));
        root.addChild("finger0_left", ModelPartBuilder.create().uv(20, 44).cuboid(0.0F, -0.5F, -0.5F, 13.0F, 1.0F, 1.0F), ModelTransform.of(16.5F, 11.25F, -14.0F, 0.0F, -0.7505F, 0.0F));
        root.addChild("finger0_right", ModelPartBuilder.create().uv(20, 44).mirrored().cuboid(-13.0F, -0.5F, -0.5F, 13.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(-16.5F, 11.25F, -14.0F, 0.0F, 0.7505F, 0.0F));
        root.addChild("finger1_left", ModelPartBuilder.create().uv(0, 46).cuboid(0.0F, -0.5F, -0.5F, 15.0F, 1.0F, 1.0F), ModelTransform.of(16.8F, 11.28F, -12.9F, 0.0F, -0.3491F, 0.0F));
        root.addChild("finger1_right", ModelPartBuilder.create().uv(0, 46).mirrored().cuboid(-15.0F, -0.5F, -0.5F, 15.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(-16.8F, 11.28F, -12.9F, 0.0F, 0.3491F, 0.0F));
        root.addChild("finger2_left", ModelPartBuilder.create().uv(0, 48).cuboid(0.0F, -0.5F, -0.5F, 14.0F, 1.0F, 1.0F), ModelTransform.of(17.1F, 11.31F, -11.8F, 0.0F, 0.0524F, 0.0F));
        root.addChild("finger2_right", ModelPartBuilder.create().uv(0, 48).mirrored().cuboid(-14.0F, -0.5F, -0.5F, 14.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(-17.1F, 11.31F, -11.8F, 0.0F, -0.0524F, 0.0F));
        root.addChild("finger3_left", ModelPartBuilder.create().uv(102, 48).cuboid(0.0F, -0.5F, -0.5F, 11.0F, 1.0F, 1.0F), ModelTransform.of(17.4F, 11.34F, -10.7F, 0.0F, 0.4538F, 0.0F));
        root.addChild("finger3_right", ModelPartBuilder.create().uv(102, 48).mirrored().cuboid(-11.0F, -0.5F, -0.5F, 11.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(-17.4F, 11.34F, -10.7F, 0.0F, -0.4538F, 0.0F));
        root.addChild("fluke0_left", ModelPartBuilder.create().uv(0, 50).cuboid(0.0F, -0.5F, -0.5F, 13.0F, 1.0F, 1.0F), ModelTransform.of(0.0F, 11.1F, 52.0F, 0.0F, 0.0524F, 0.0F));
        root.addChild("fluke0_right", ModelPartBuilder.create().uv(0, 50).mirrored().cuboid(-13.0F, -0.5F, -0.5F, 13.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(0.0F, 11.1F, 52.0F, 0.0F, -0.0524F, 0.0F));
        root.addChild("fluke1_left", ModelPartBuilder.create().uv(102, 50).cuboid(0.0F, -0.5F, -0.5F, 12.0F, 1.0F, 1.0F), ModelTransform.of(0.0F, 11.05F, 52.0F, 0.0F, -0.2967F, 0.0F));
        root.addChild("fluke1_right", ModelPartBuilder.create().uv(102, 50).mirrored().cuboid(-12.0F, -0.5F, -0.5F, 12.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(0.0F, 11.05F, 52.0F, 0.0F, 0.2967F, 0.0F));
        root.addChild("fluke2_left", ModelPartBuilder.create().uv(30, 48).cuboid(0.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F), ModelTransform.of(0.0F, 11.0F, 52.0F, 0.0F, -0.6283F, 0.0F));
        root.addChild("fluke2_right", ModelPartBuilder.create().uv(30, 48).mirrored().cuboid(-9.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(0.0F, 11.0F, 52.0F, 0.0F, 0.6283F, 0.0F));
        root.addChild("fluke3_left", ModelPartBuilder.create().uv(114, 12).cuboid(0.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F), ModelTransform.of(0.0F, 10.95F, 52.0F, 0.0F, -0.9425F, 0.0F));
        root.addChild("fluke3_right", ModelPartBuilder.create().uv(114, 12).mirrored().cuboid(-6.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(0.0F, 10.95F, 52.0F, 0.0F, 0.9425F, 0.0F));
        // moss along the back and on the brow
        root.addChild("moss", ModelPartBuilder.create().uv(0, 52).cuboid(-3.0F, -0.5F, -12.0F, 6.0F, 2.0F, 17.0F).uv(46, 59).cuboid(-2.0F, -0.4F, 5.0F, 4.0F, 2.0F, 13.0F), ModelTransform.of(0.0F, -8.8F, 0.0F, -0.0175F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 128, 96);
    }

    /** What grows there. */
    public static TexturedModelData garden() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        // where grass of the deep is planted on a rib: a clump of it, high and alight
        root.addChild("tuft0", ModelPartBuilder.create().uv(0, 0).cuboid(-8.0F, -16.0F, 0.0F, 16.0F, 16.0F, 0.0F, Flat.Z).uv(32, 0).cuboid(0.0F, -16.0F, -8.0F, 0.0F, 16.0F, 16.0F, Flat.X).uv(0, 0).cuboid(1.0F, -16.0F, 5.0F, 16.0F, 16.0F, 0.0F, Flat.Z).uv(32, 0).cuboid(9.0F, -16.0F, -3.0F, 0.0F, 16.0F, 16.0F, Flat.X).uv(0, 0).cuboid(-17.0F, -16.0F, -4.0F, 16.0F, 16.0F, 0.0F, Flat.Z).uv(32, 0).cuboid(-9.0F, -16.0F, -12.0F, 0.0F, 16.0F, 16.0F, Flat.X), ModelTransform.pivot(0.0F, -29.0F, -72.0F));
        root.addChild("tuft1", ModelPartBuilder.create().uv(0, 0).cuboid(-8.0F, -16.0F, 0.0F, 16.0F, 16.0F, 0.0F, Flat.Z).uv(32, 0).cuboid(0.0F, -16.0F, -8.0F, 0.0F, 16.0F, 16.0F, Flat.X).uv(0, 0).cuboid(1.0F, -16.0F, 5.0F, 16.0F, 16.0F, 0.0F, Flat.Z).uv(32, 0).cuboid(9.0F, -16.0F, -3.0F, 0.0F, 16.0F, 16.0F, Flat.X).uv(0, 0).cuboid(-17.0F, -16.0F, -4.0F, 16.0F, 16.0F, 0.0F, Flat.Z).uv(32, 0).cuboid(-9.0F, -16.0F, -12.0F, 0.0F, 16.0F, 16.0F, Flat.X), ModelTransform.pivot(0.0F, -34.0F, -38.4F));
        root.addChild("tuft2", ModelPartBuilder.create().uv(0, 0).cuboid(-8.0F, -16.0F, 0.0F, 16.0F, 16.0F, 0.0F, Flat.Z).uv(32, 0).cuboid(0.0F, -16.0F, -8.0F, 0.0F, 16.0F, 16.0F, Flat.X).uv(0, 0).cuboid(1.0F, -16.0F, 5.0F, 16.0F, 16.0F, 0.0F, Flat.Z).uv(32, 0).cuboid(9.0F, -16.0F, -3.0F, 0.0F, 16.0F, 16.0F, Flat.X).uv(0, 0).cuboid(-17.0F, -16.0F, -4.0F, 16.0F, 16.0F, 0.0F, Flat.Z).uv(32, 0).cuboid(-9.0F, -16.0F, -12.0F, 0.0F, 16.0F, 16.0F, Flat.X), ModelTransform.pivot(0.0F, -36.0F, -4.8F));
        root.addChild("tuft3", ModelPartBuilder.create().uv(0, 0).cuboid(-8.0F, -16.0F, 0.0F, 16.0F, 16.0F, 0.0F, Flat.Z).uv(32, 0).cuboid(0.0F, -16.0F, -8.0F, 0.0F, 16.0F, 16.0F, Flat.X).uv(0, 0).cuboid(1.0F, -16.0F, 5.0F, 16.0F, 16.0F, 0.0F, Flat.Z).uv(32, 0).cuboid(9.0F, -16.0F, -3.0F, 0.0F, 16.0F, 16.0F, Flat.X).uv(0, 0).cuboid(-17.0F, -16.0F, -4.0F, 16.0F, 16.0F, 0.0F, Flat.Z).uv(32, 0).cuboid(-9.0F, -16.0F, -12.0F, 0.0F, 16.0F, 16.0F, Flat.X), ModelTransform.pivot(0.0F, -35.2F, 28.8F));
        root.addChild("tuft4", ModelPartBuilder.create().uv(0, 0).cuboid(-8.0F, -16.0F, 0.0F, 16.0F, 16.0F, 0.0F, Flat.Z).uv(32, 0).cuboid(0.0F, -16.0F, -8.0F, 0.0F, 16.0F, 16.0F, Flat.X).uv(0, 0).cuboid(1.0F, -16.0F, 5.0F, 16.0F, 16.0F, 0.0F, Flat.Z).uv(32, 0).cuboid(9.0F, -16.0F, -3.0F, 0.0F, 16.0F, 16.0F, Flat.X).uv(0, 0).cuboid(-17.0F, -16.0F, -4.0F, 16.0F, 16.0F, 0.0F, Flat.Z).uv(32, 0).cuboid(-9.0F, -16.0F, -12.0F, 0.0F, 16.0F, 16.0F, Flat.X), ModelTransform.pivot(0.0F, -29.2F, 62.4F));
        // and what grows there by itself
        root.addChild("sprig0", ModelPartBuilder.create().uv(0, 16).cuboid(-8.0F, -16.0F, 0.0F, 16.0F, 16.0F, 0.0F, Flat.Z).uv(0, 32).cuboid(0.0F, -16.0F, -8.0F, 0.0F, 16.0F, 16.0F, Flat.X), ModelTransform.pivot(6.0F, -37.0F, -20.0F));
        root.addChild("sprig1", ModelPartBuilder.create().uv(0, 16).cuboid(-8.0F, -16.0F, 0.0F, 16.0F, 16.0F, 0.0F, Flat.Z).uv(0, 32).cuboid(0.0F, -16.0F, -8.0F, 0.0F, 16.0F, 16.0F, Flat.X), ModelTransform.pivot(-6.0F, -37.0F, 12.0F));
        root.addChild("sprig2", ModelPartBuilder.create().uv(0, 16).cuboid(-8.0F, -16.0F, 0.0F, 16.0F, 16.0F, 0.0F, Flat.Z).uv(0, 32).cuboid(0.0F, -16.0F, -8.0F, 0.0F, 16.0F, 16.0F, Flat.X), ModelTransform.pivot(4.0F, -36.0F, 44.0F));
        root.addChild("sprig3", ModelPartBuilder.create().uv(0, 16).cuboid(-8.0F, -16.0F, 0.0F, 16.0F, 16.0F, 0.0F, Flat.Z).uv(0, 32).cuboid(0.0F, -16.0F, -8.0F, 0.0F, 16.0F, 16.0F, Flat.X), ModelTransform.pivot(-12.0F, -40.0F, -98.0F));
        root.addChild("sprig4", ModelPartBuilder.create().uv(0, 16).cuboid(-8.0F, -16.0F, 0.0F, 16.0F, 16.0F, 0.0F, Flat.Z).uv(0, 32).cuboid(0.0F, -16.0F, -8.0F, 0.0F, 16.0F, 16.0F, Flat.X), ModelTransform.pivot(12.0F, -36.0F, -112.0F));
        // when it sings the garden flowers
        root.addChild("bloom0", ModelPartBuilder.create().uv(32, 32).cuboid(-8.0F, -16.0F, 0.0F, 16.0F, 16.0F, 0.0F, Flat.Z).uv(32, 48).cuboid(0.0F, -16.0F, -8.0F, 0.0F, 16.0F, 16.0F, Flat.X), ModelTransform.pivot(8.0F, -36.0F, -52.0F));
        root.addChild("bloom1", ModelPartBuilder.create().uv(32, 32).cuboid(-8.0F, -16.0F, 0.0F, 16.0F, 16.0F, 0.0F, Flat.Z).uv(32, 48).cuboid(0.0F, -16.0F, -8.0F, 0.0F, 16.0F, 16.0F, Flat.X), ModelTransform.pivot(-8.0F, -37.0F, -24.0F));
        root.addChild("bloom2", ModelPartBuilder.create().uv(32, 32).cuboid(-8.0F, -16.0F, 0.0F, 16.0F, 16.0F, 0.0F, Flat.Z).uv(32, 48).cuboid(0.0F, -16.0F, -8.0F, 0.0F, 16.0F, 16.0F, Flat.X), ModelTransform.pivot(8.0F, -37.0F, 4.0F));
        root.addChild("bloom3", ModelPartBuilder.create().uv(32, 32).cuboid(-8.0F, -16.0F, 0.0F, 16.0F, 16.0F, 0.0F, Flat.Z).uv(32, 48).cuboid(0.0F, -16.0F, -8.0F, 0.0F, 16.0F, 16.0F, Flat.X), ModelTransform.pivot(-6.0F, -36.0F, 34.0F));
        root.addChild("bloom4", ModelPartBuilder.create().uv(32, 32).cuboid(-8.0F, -16.0F, 0.0F, 16.0F, 16.0F, 0.0F, Flat.Z).uv(32, 48).cuboid(0.0F, -16.0F, -8.0F, 0.0F, 16.0F, 16.0F, Flat.X), ModelTransform.pivot(6.0F, -33.0F, 56.0F));
        root.addChild("bloom5", ModelPartBuilder.create().uv(32, 32).cuboid(-8.0F, -16.0F, 0.0F, 16.0F, 16.0F, 0.0F, Flat.Z).uv(32, 48).cuboid(0.0F, -16.0F, -8.0F, 0.0F, 16.0F, 16.0F, Flat.X), ModelTransform.pivot(-18.0F, -40.0F, -104.0F));
        root.addChild("bloom6", ModelPartBuilder.create().uv(32, 32).cuboid(-8.0F, -16.0F, 0.0F, 16.0F, 16.0F, 0.0F, Flat.Z).uv(32, 48).cuboid(0.0F, -16.0F, -8.0F, 0.0F, 16.0F, 16.0F, Flat.X), ModelTransform.pivot(18.0F, -38.0F, -94.0F));
        // weed that hangs from the ribs
        root.addChild("weed0", ModelPartBuilder.create().uv(0, 64).cuboid(-4.0F, 0.0F, 0.0F, 8.0F, 24.0F, 0.0F, Flat.Z), ModelTransform.pivot(42.0F, -18.0F, -38.4F));
        root.addChild("weed1", ModelPartBuilder.create().uv(0, 64).cuboid(-4.0F, 0.0F, 0.0F, 8.0F, 24.0F, 0.0F, Flat.Z), ModelTransform.pivot(-38.0F, -20.0F, -4.8F));
        root.addChild("weed2", ModelPartBuilder.create().uv(0, 64).cuboid(-4.0F, 0.0F, 0.0F, 8.0F, 24.0F, 0.0F, Flat.Z), ModelTransform.pivot(48.0F, -10.0F, 28.8F));
        root.addChild("weed3", ModelPartBuilder.create().uv(0, 64).cuboid(-4.0F, 0.0F, 0.0F, 8.0F, 24.0F, 0.0F, Flat.Z), ModelTransform.pivot(-48.0F, -6.0F, -38.4F));
        root.addChild("weed4", ModelPartBuilder.create().uv(0, 64).cuboid(-4.0F, 0.0F, 0.0F, 8.0F, 24.0F, 0.0F, Flat.Z), ModelTransform.pivot(26.0F, -26.0F, 62.4F));
        root.addChild("weed5", ModelPartBuilder.create().uv(0, 64).cuboid(-4.0F, 0.0F, 0.0F, 8.0F, 24.0F, 0.0F, Flat.Z), ModelTransform.pivot(-28.0F, -26.0F, 28.8F));
        return TexturedModelData.of(data, 64, 96);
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
