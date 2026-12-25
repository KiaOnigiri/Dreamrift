package com.windykindy49.dreamrift.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.entity.DreamEaterEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

/**
 * The Eater of Dreams: a beast of night that is mostly mouth and belly. It lets a little moon hang before its teeth, and whoever comes to look is eaten. Its hide is worn so thin over the belly
 * that what it has swallowed is seen shining behind its ribs: a house under a moon, a bed under a star. Its horns are a ring broken in two. Asleep it lies flat, with its light out; stunned, its
 * head hangs, its jaw is slack and the moon goes out as well.
 */
public class EaterModel extends EntityModel<DreamEaterEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("dream_eater"), "main");
    private static final String[] SIDES = {"right", "left"};
    private final ModelPart root, body, head, jaw, moon, moonDark, star;
    private final ModelPart[] lids = new ModelPart[2], brows = new ModelPart[2], lure = new ModelPart[4], tongue = new ModelPart[3], tail = new ModelPart[5], plates = new ModelPart[5], shards = new ModelPart[3],
        dreams = new ModelPart[4], spikes = new ModelPart[3];
    private final ModelPart[] arms = new ModelPart[2], forearms = new ModelPart[2], paws = new ModelPart[2], thighs = new ModelPart[2], shins = new ModelPart[2], pads = new ModelPart[2];
    private final ModelPart[][] claws = new ModelPart[2][4], ribs = new ModelPart[2][4];
    private float tickDelta;

    public EaterModel(ModelPart part) {
        this.root = part.getChild("root");
        this.body = this.root.getChild("body");
        this.head = this.root.getChild("head");
        this.jaw = this.root.getChild("jaw");
        ModelPart at = this.head;
        for (int i = 0; i < 4; i++) {
            this.lure[i] = at = at.getChild(new String[]{"lure", "lure_b", "lure_c", "lure_d"}[i]);
            this.dreams[i] = this.body.getChild("dream" + i);
        }
        this.moon = at.getChild("moon");
        this.moonDark = at.getChild("moon_dark");
        this.star = this.moon.getChild("star");
        at = this.jaw;
        for (int i = 0; i < 3; i++) {
            this.tongue[i] = at = at.getChild(new String[]{"tongue", "tongue_b", "tongue_c"}[i]);
            this.shards[i] = this.body.getChild("shard" + i);
            this.spikes[i] = this.jaw.getChild(new String[]{"spike", "spike_right", "spike_left"}[i]);
        }
        at = this.root;
        for (int i = 0; i < 5; i++) {
            this.tail[i] = at = at.getChild(new String[]{"tail", "tail_b", "tail_c", "tail_d", "tail_e"}[i]);
            this.plates[i] = this.body.getChild("plate" + i);
        }
        for (int s = 0; s < 2; s++) {
            this.lids[s] = this.head.getChild("lid_" + SIDES[s]);
            this.brows[s] = this.head.getChild("brow_" + SIDES[s]);
            this.arms[s] = this.root.getChild("arm_" + SIDES[s]);
            this.forearms[s] = this.arms[s].getChild("forearm_" + SIDES[s]);
            this.paws[s] = this.forearms[s].getChild("paw_" + SIDES[s]);
            this.thighs[s] = this.root.getChild("thigh_" + SIDES[s]);
            this.shins[s] = this.thighs[s].getChild("shin_" + SIDES[s]);
            this.pads[s] = this.shins[s].getChild("pad_" + SIDES[s]);
            for (int k = 0; k < 4; k++) {
                this.claws[s][k] = this.paws[s].getChild("claw_" + SIDES[s] + k);
                this.ribs[s][k] = this.body.getChild("rib_" + SIDES[s] + k);
            }
        }
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData top = data.getRoot();
        ModelPartData root = top.addChild("root", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        // the belly, the girth of it with a window worn in either flank, what sags under it, the hump, the rump, and the neck with the gullet in it
        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-18.0F, -13.0F, -15.0F, 36.0F, 28.0F, 40.0F).uv(152, 0).cuboid(-20.0F, -9.0F, -9.0F, 40.0F, 21.0F, 30.0F).uv(0, 68).cuboid(-14.0F, 15.0F, -9.0F, 28.0F, 4.0F, 31.0F).uv(260, 81).cuboid(-15.0F, -22.0F, -18.0F, 30.0F, 11.0F, 24.0F).uv(368, 81).cuboid(-14.0F, -9.0F, 23.0F, 28.0F, 22.0F, 12.0F).uv(292, 45).cuboid(-16.0F, -17.0F, -22.0F, 32.0F, 27.0F, 9.0F), ModelTransform.pivot(0.0F, -22.0F, 2.0F));
        ModelPartData saddle = body.addChild("saddle", ModelPartBuilder.create().uv(380, 42).cuboid(-13.0F, 0.0F, 0.0F, 26.0F, 9.0F, 30.0F), ModelTransform.of(0.0F, -20.6F, 4.0F, -0.24F, 0.0F, 0.0F));
        // what is seen through the windows: the walls and the heart of the light in it
        ModelPartData hollow = body.addChild("hollow", ModelPartBuilder.create().uv(292, 0).cuboid(-9.0F, -8.0F, -7.0F, 18.0F, 19.0F, 26.0F).uv(154, 121).cuboid(-17.4F, -9.6F, -7.6F, 35.0F, 21.0F, 1.0F).uv(404, 140).cuboid(-17.4F, -9.6F, 19.2F, 35.0F, 21.0F, 1.0F).uv(154, 144).cuboid(-17.4F, -10.2F, -6.6F, 35.0F, 1.0F, 26.0F).uv(276, 144).cuboid(-17.4F, 11.2F, -6.6F, 35.0F, 1.0F, 26.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        ModelPartData dream0 = body.addChild("dream0", ModelPartBuilder.create().uv(226, 121).cuboid(-2.5F, -1.0F, -3.5F, 5.0F, 5.0F, 7.0F).uv(260, 70).cuboid(-3.5F, -3.0F, -4.5F, 7.0F, 2.0F, 9.0F).uv(474, 192).cuboid(-3.5F, -4.0F, -3.5F, 7.0F, 1.0F, 7.0F).uv(300, 196).cuboid(-3.5F, -5.0F, -2.5F, 7.0F, 1.0F, 5.0F).uv(242, 202).cuboid(-3.5F, -6.0F, -1.5F, 7.0F, 1.0F, 3.0F).uv(134, 197).cuboid(-1.5F, -7.5F, 1.6F, 2.0F, 3.0F, 2.0F), ModelTransform.pivot(-13.6F, 4.4F, 9.0F));
        ModelPartData dream1 = body.addChild("dream1", ModelPartBuilder.create().uv(288, 202).cuboid(-0.5F, -3.0F, -1.0F, 1.0F, 1.0F, 3.0F).uv(254, 103).cuboid(-0.5F, -2.0F, -2.0F, 1.0F, 1.0F, 2.0F).uv(374, 77).cuboid(-0.5F, -1.0F, -2.6F, 1.0F, 2.0F, 2.0F).uv(254, 106).cuboid(-0.5F, 1.0F, -2.0F, 1.0F, 1.0F, 2.0F).uv(296, 202).cuboid(-0.5F, 2.0F, -1.0F, 1.0F, 1.0F, 3.0F), ModelTransform.pivot(-12.8F, -3.6F, -1.6F));
        ModelPartData dream2 = body.addChild("dream2", ModelPartBuilder.create().uv(226, 133).cuboid(-2.5F, -1.0F, -5.0F, 5.0F, 2.0F, 9.0F).uv(276, 202).cuboid(-2.5F, -3.0F, -5.6F, 5.0F, 3.0F, 1.0F).uv(476, 156).cuboid(-2.5F, -4.0F, 4.0F, 5.0F, 5.0F, 1.0F).uv(262, 202).cuboid(-2.0F, -2.0F, 0.6F, 4.0F, 1.0F, 3.0F).uv(508, 94).cuboid(-2.5F, 1.0F, -5.0F, 1.0F, 2.0F, 1.0F).uv(508, 97).cuboid(1.5F, 1.0F, -5.0F, 1.0F, 2.0F, 1.0F).uv(508, 100).cuboid(-2.5F, 1.0F, 3.0F, 1.0F, 2.0F, 1.0F).uv(250, 121).cuboid(1.5F, 1.0F, 3.0F, 1.0F, 2.0F, 1.0F), ModelTransform.pivot(13.4F, 4.8F, 7.4F));
        ModelPartData dream3 = body.addChild("dream3", ModelPartBuilder.create().uv(324, 196).cuboid(-0.5F, -0.5F, -2.5F, 1.0F, 1.0F, 5.0F).uv(374, 55).cuboid(-0.5F, -2.5F, -0.5F, 1.0F, 5.0F, 1.0F).uv(144, 80).cuboid(-0.5F, -1.5F, -1.5F, 1.0F, 3.0F, 3.0F), ModelTransform.pivot(12.6F, -3.8F, -1.4F));
        // the ribs stand out of the hide, and go on over the windows
        ModelPartData rib_right0 = body.addChild("rib_right0", ModelPartBuilder.create().uv(144, 68).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F), ModelTransform.of(-14.6F, -14.6F, -7.0F, 0.0F, 0.0F, 0.68F));
        ModelPartData rib_left0 = body.addChild("rib_left0", ModelPartBuilder.create().mirrored().uv(144, 68).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F), ModelTransform.of(14.6F, -14.6F, -7.0F, 0.0F, 0.0F, -0.68F));
        ModelPartData rib_right0_b = rib_right0.addChild("rib_right0_b", ModelPartBuilder.create().uv(110, 103).cuboid(-1.0F, -0.6F, -1.0F, 2.0F, 10.0F, 2.0F), ModelTransform.of(0.0F, 9.4F, 0.0F, 0.0F, 0.0F, -0.58F));
        ModelPartData rib_left0_b = rib_left0.addChild("rib_left0_b", ModelPartBuilder.create().mirrored().uv(110, 103).cuboid(-1.0F, -0.6F, -1.0F, 2.0F, 10.0F, 2.0F), ModelTransform.of(0.0F, 9.4F, 0.0F, 0.0F, 0.0F, 0.58F));
        ModelPartData rib_right0_c = rib_right0_b.addChild("rib_right0_c", ModelPartBuilder.create().uv(438, 115).cuboid(-1.0F, -0.4F, -1.0F, 2.0F, 10.0F, 2.0F), ModelTransform.of(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, -0.4F));
        ModelPartData rib_left0_c = rib_left0_b.addChild("rib_left0_c", ModelPartBuilder.create().mirrored().uv(438, 115).cuboid(-1.0F, -0.4F, -1.0F, 2.0F, 10.0F, 2.0F), ModelTransform.of(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.4F));
        ModelPartData rib_right0_d = rib_right0_c.addChild("rib_right0_d", ModelPartBuilder.create().uv(142, 186).cuboid(-1.0F, -0.4F, -1.0F, 2.0F, 8.0F, 2.0F), ModelTransform.of(0.0F, 9.2F, 0.0F, 0.0F, 0.0F, -0.66F));
        ModelPartData rib_left0_d = rib_left0_c.addChild("rib_left0_d", ModelPartBuilder.create().mirrored().uv(142, 186).cuboid(-1.0F, -0.4F, -1.0F, 2.0F, 8.0F, 2.0F), ModelTransform.of(0.0F, 9.2F, 0.0F, 0.0F, 0.0F, 0.66F));
        ModelPartData rib_right1 = body.addChild("rib_right1", ModelPartBuilder.create().uv(438, 127).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F), ModelTransform.of(-14.6F, -14.6F, 1.7F, 0.0F, 0.0F, 0.68F));
        ModelPartData rib_left1 = body.addChild("rib_left1", ModelPartBuilder.create().mirrored().uv(438, 127).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F), ModelTransform.of(14.6F, -14.6F, 1.7F, 0.0F, 0.0F, -0.68F));
        ModelPartData rib_right1_b = rib_right1.addChild("rib_right1_b", ModelPartBuilder.create().uv(496, 168).cuboid(-1.0F, -0.6F, -1.0F, 2.0F, 10.0F, 2.0F), ModelTransform.of(0.0F, 9.4F, 0.0F, 0.0F, 0.0F, -0.58F));
        ModelPartData rib_left1_b = rib_left1.addChild("rib_left1_b", ModelPartBuilder.create().mirrored().uv(496, 168).cuboid(-1.0F, -0.6F, -1.0F, 2.0F, 10.0F, 2.0F), ModelTransform.of(0.0F, 9.4F, 0.0F, 0.0F, 0.0F, 0.58F));
        ModelPartData rib_right1_c = rib_right1_b.addChild("rib_right1_c", ModelPartBuilder.create().uv(504, 168).cuboid(-1.0F, -0.4F, -1.0F, 2.0F, 10.0F, 2.0F), ModelTransform.of(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, -0.4F));
        ModelPartData rib_left1_c = rib_left1_b.addChild("rib_left1_c", ModelPartBuilder.create().mirrored().uv(504, 168).cuboid(-1.0F, -0.4F, -1.0F, 2.0F, 10.0F, 2.0F), ModelTransform.of(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.4F));
        ModelPartData rib_right1_d = rib_right1_c.addChild("rib_right1_d", ModelPartBuilder.create().uv(208, 186).cuboid(-1.0F, -0.4F, -1.0F, 2.0F, 8.0F, 2.0F), ModelTransform.of(0.0F, 9.2F, 0.0F, 0.0F, 0.0F, -0.66F));
        ModelPartData rib_left1_d = rib_left1_c.addChild("rib_left1_d", ModelPartBuilder.create().mirrored().uv(208, 186).cuboid(-1.0F, -0.4F, -1.0F, 2.0F, 8.0F, 2.0F), ModelTransform.of(0.0F, 9.2F, 0.0F, 0.0F, 0.0F, 0.66F));
        ModelPartData rib_right2 = body.addChild("rib_right2", ModelPartBuilder.create().uv(78, 171).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F), ModelTransform.of(-14.6F, -14.6F, 10.4F, 0.0F, 0.0F, 0.68F));
        ModelPartData rib_left2 = body.addChild("rib_left2", ModelPartBuilder.create().mirrored().uv(78, 171).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F), ModelTransform.of(14.6F, -14.6F, 10.4F, 0.0F, 0.0F, -0.68F));
        ModelPartData rib_right2_b = rib_right2.addChild("rib_right2_b", ModelPartBuilder.create().uv(86, 171).cuboid(-1.0F, -0.6F, -1.0F, 2.0F, 10.0F, 2.0F), ModelTransform.of(0.0F, 9.4F, 0.0F, 0.0F, 0.0F, -0.58F));
        ModelPartData rib_left2_b = rib_left2.addChild("rib_left2_b", ModelPartBuilder.create().mirrored().uv(86, 171).cuboid(-1.0F, -0.6F, -1.0F, 2.0F, 10.0F, 2.0F), ModelTransform.of(0.0F, 9.4F, 0.0F, 0.0F, 0.0F, 0.58F));
        ModelPartData rib_right2_c = rib_right2_b.addChild("rib_right2_c", ModelPartBuilder.create().uv(94, 171).cuboid(-1.0F, -0.4F, -1.0F, 2.0F, 10.0F, 2.0F), ModelTransform.of(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, -0.4F));
        ModelPartData rib_left2_c = rib_left2_b.addChild("rib_left2_c", ModelPartBuilder.create().mirrored().uv(94, 171).cuboid(-1.0F, -0.4F, -1.0F, 2.0F, 10.0F, 2.0F), ModelTransform.of(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.4F));
        ModelPartData rib_right2_d = rib_right2_c.addChild("rib_right2_d", ModelPartBuilder.create().uv(216, 186).cuboid(-1.0F, -0.4F, -1.0F, 2.0F, 8.0F, 2.0F), ModelTransform.of(0.0F, 9.2F, 0.0F, 0.0F, 0.0F, -0.66F));
        ModelPartData rib_left2_d = rib_left2_c.addChild("rib_left2_d", ModelPartBuilder.create().mirrored().uv(216, 186).cuboid(-1.0F, -0.4F, -1.0F, 2.0F, 8.0F, 2.0F), ModelTransform.of(0.0F, 9.2F, 0.0F, 0.0F, 0.0F, 0.66F));
        ModelPartData rib_right3 = body.addChild("rib_right3", ModelPartBuilder.create().uv(496, 180).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F), ModelTransform.of(-14.6F, -14.6F, 19.0F, 0.0F, 0.0F, 0.68F));
        ModelPartData rib_left3 = body.addChild("rib_left3", ModelPartBuilder.create().mirrored().uv(496, 180).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F), ModelTransform.of(14.6F, -14.6F, 19.0F, 0.0F, 0.0F, -0.68F));
        ModelPartData rib_right3_b = rib_right3.addChild("rib_right3_b", ModelPartBuilder.create().uv(504, 180).cuboid(-1.0F, -0.6F, -1.0F, 2.0F, 10.0F, 2.0F), ModelTransform.of(0.0F, 9.4F, 0.0F, 0.0F, 0.0F, -0.58F));
        ModelPartData rib_left3_b = rib_left3.addChild("rib_left3_b", ModelPartBuilder.create().mirrored().uv(504, 180).cuboid(-1.0F, -0.6F, -1.0F, 2.0F, 10.0F, 2.0F), ModelTransform.of(0.0F, 9.4F, 0.0F, 0.0F, 0.0F, 0.58F));
        ModelPartData rib_right3_c = rib_right3_b.addChild("rib_right3_c", ModelPartBuilder.create().uv(78, 183).cuboid(-1.0F, -0.4F, -1.0F, 2.0F, 10.0F, 2.0F), ModelTransform.of(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, -0.4F));
        ModelPartData rib_left3_c = rib_left3_b.addChild("rib_left3_c", ModelPartBuilder.create().mirrored().uv(78, 183).cuboid(-1.0F, -0.4F, -1.0F, 2.0F, 10.0F, 2.0F), ModelTransform.of(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.4F));
        ModelPartData rib_right3_d = rib_right3_c.addChild("rib_right3_d", ModelPartBuilder.create().uv(224, 186).cuboid(-1.0F, -0.4F, -1.0F, 2.0F, 8.0F, 2.0F), ModelTransform.of(0.0F, 9.2F, 0.0F, 0.0F, 0.0F, -0.66F));
        ModelPartData rib_left3_d = rib_left3_c.addChild("rib_left3_d", ModelPartBuilder.create().mirrored().uv(224, 186).cuboid(-1.0F, -0.4F, -1.0F, 2.0F, 8.0F, 2.0F), ModelTransform.of(0.0F, 9.2F, 0.0F, 0.0F, 0.0F, 0.66F));
        // plates along its back, each a little keel
        ModelPartData plate0 = body.addChild("plate0", ModelPartBuilder.create().uv(0, 177).cuboid(-5.0F, -3.0F, -3.5F, 10.0F, 4.0F, 9.0F).uv(372, 193).cuboid(-3.0F, -6.0F, -1.5F, 6.0F, 3.0F, 5.0F).uv(124, 197).cuboid(-1.0F, -9.0F, 0.5F, 2.0F, 3.0F, 3.0F), ModelTransform.of(0.0F, -21.5F, -14.0F, -0.3F, 0.0F, 0.0F));
        ModelPartData plate1 = body.addChild("plate1", ModelPartBuilder.create().uv(286, 171).cuboid(-6.0F, -3.0F, -4.0F, 12.0F, 4.0F, 10.0F).uv(306, 185).cuboid(-4.0F, -8.0F, -2.0F, 8.0F, 5.0F, 6.0F).uv(142, 196).cuboid(-1.0F, -11.0F, 0.0F, 2.0F, 3.0F, 4.0F), ModelTransform.of(0.0F, -21.6F, -6.0F, -0.36F, 0.0F, 0.0F));
        ModelPartData plate2 = body.addChild("plate2", ModelPartBuilder.create().uv(330, 171).cuboid(-5.5F, -3.0F, -4.0F, 11.0F, 4.0F, 10.0F).uv(334, 185).cuboid(-3.5F, -8.0F, -2.0F, 7.0F, 5.0F, 6.0F).uv(154, 196).cuboid(-1.0F, -11.0F, 0.0F, 2.0F, 3.0F, 4.0F), ModelTransform.of(0.0F, -20.4F, 3.0F, -0.42F, 0.0F, 0.0F));
        ModelPartData plate3 = body.addChild("plate3", ModelPartBuilder.create().uv(410, 180).cuboid(-4.5F, -3.0F, -3.5F, 9.0F, 4.0F, 9.0F).uv(372, 171).cuboid(-2.5F, -7.0F, -1.5F, 5.0F, 4.0F, 5.0F).uv(178, 197).cuboid(-1.0F, -10.0F, 0.5F, 2.0F, 3.0F, 3.0F), ModelTransform.of(0.0F, -17.0F, 12.4F, -0.5F, 0.0F, 0.0F));
        ModelPartData plate4 = body.addChild("plate4", ModelPartBuilder.create().uv(56, 134).cuboid(-3.5F, -3.0F, -3.0F, 7.0F, 4.0F, 8.0F).uv(36, 196).cuboid(-1.5F, -6.0F, -1.0F, 3.0F, 3.0F, 4.0F).uv(488, 200).cuboid(-1.0F, -9.0F, 1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.of(0.0F, -12.8F, 21.4F, -0.56F, 0.0F, 0.0F));
        ModelPartData shard0 = body.addChild("shard0", ModelPartBuilder.create().uv(492, 90).cuboid(-2.0F, -8.0F, -2.0F, 4.0F, 10.0F, 4.0F).uv(304, 202).cuboid(-1.0F, -10.0F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.of(-9.0F, -21.0F, -9.0F, -0.35F, 0.4F, -0.55F));
        ModelPartData shard0_b = shard0.addChild("shard0_b", ModelPartBuilder.create().uv(360, 185).cuboid(-1.5F, -6.0F, -1.5F, 3.0F, 8.0F, 3.0F).uv(250, 124).cuboid(-0.5F, -8.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(2.4F, -0.5F, 1.5F, 0.35F, 0.4F, 0.6F));
        ModelPartData shard1 = body.addChild("shard1", ModelPartBuilder.create().uv(492, 42).cuboid(-2.5F, -11.0F, -2.5F, 5.0F, 13.0F, 5.0F).uv(18, 199).cuboid(-1.5F, -13.0F, -1.5F, 3.0F, 2.0F, 3.0F), ModelTransform.of(9.0F, -20.4F, 0.0F, -0.4F, 0.7F, 0.6F));
        ModelPartData shard1_b = shard1.addChild("shard1_b", ModelPartBuilder.create().uv(118, 186).cuboid(-1.5F, -6.0F, -1.5F, 3.0F, 8.0F, 3.0F).uv(506, 126).cuboid(-0.5F, -8.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-2.1F, -0.5F, 1.5F, 0.35F, 0.4F, -0.6F));
        ModelPartData shard2 = body.addChild("shard2", ModelPartBuilder.create().uv(130, 186).cuboid(-1.5F, -6.0F, -1.5F, 3.0F, 8.0F, 3.0F).uv(250, 127).cuboid(-0.5F, -8.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-8.4F, -18.4F, 8.0F, -0.62F, 0.3F, -0.45F));
        ModelPartData shard2_b = shard2.addChild("shard2_b", ModelPartBuilder.create().uv(182, 186).cuboid(-1.5F, -6.0F, -1.5F, 3.0F, 8.0F, 3.0F).uv(508, 129).cuboid(-0.5F, -8.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(1.9F, -0.5F, 1.5F, 0.35F, 0.4F, 0.6F));
        // the head: a skull, a broad snout, and on it bone that has grown through
        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(0, 103).cuboid(-14.0F, -15.0F, -13.0F, 28.0F, 15.0F, 16.0F).uv(254, 116).cuboid(-13.0F, -8.0F, -33.0F, 26.0F, 8.0F, 20.0F).uv(448, 178).cuboid(-9.0F, -9.0F, -37.0F, 18.0F, 7.0F, 6.0F), ModelTransform.pivot(0.0F, -27.0F, -17.0F));
        ModelPartData ridge = head.addChild("ridge", ModelPartBuilder.create().uv(56, 149).cuboid(-3.0F, -2.0F, -18.0F, 6.0F, 3.0F, 19.0F).uv(476, 140).cuboid(-1.5F, -3.2F, -15.0F, 3.0F, 2.0F, 14.0F), ModelTransform.of(0.0F, -8.4F, -13.0F, 0.03F, 0.0F, 0.0F));
        ModelPartData brow_right = head.addChild("brow_right", ModelPartBuilder.create().uv(240, 171).cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 3.0F, 11.0F).uv(240, 185).cuboid(-5.0F, -3.0F, -5.0F, 9.0F, 2.0F, 9.0F).uv(346, 129).cuboid(-7.5F, -1.6F, -4.0F, 2.0F, 3.0F, 9.0F), ModelTransform.of(-8.6F, -15.4F, -9.8F, 0.22F, 0.28F, -0.26F));
        ModelPartData brow_left = head.addChild("brow_left", ModelPartBuilder.create().mirrored().uv(240, 171).cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 3.0F, 11.0F).uv(240, 185).cuboid(-4.0F, -3.0F, -5.0F, 9.0F, 2.0F, 9.0F).uv(346, 129).cuboid(5.5F, -1.6F, -4.0F, 2.0F, 3.0F, 9.0F), ModelTransform.of(8.6F, -15.4F, -9.8F, 0.22F, -0.28F, 0.26F));
        ModelPartData cheek_right = head.addChild("cheek_right", ModelPartBuilder.create().uv(368, 115).cuboid(-2.5F, -5.0F, -9.0F, 4.0F, 15.0F, 14.0F), ModelTransform.of(-13.6F, -5.0F, -4.0F, 0.0F, 0.0F, 0.05F));
        ModelPartData cheek_left = head.addChild("cheek_left", ModelPartBuilder.create().mirrored().uv(368, 115).cuboid(-1.5F, -5.0F, -9.0F, 4.0F, 15.0F, 14.0F), ModelTransform.of(13.6F, -5.0F, -4.0F, 0.0F, 0.0F, -0.05F));
        ModelPartData lid_right = head.addChild("lid_right", ModelPartBuilder.create().uv(0, 199).cuboid(-4.0F, -1.5F, -0.6F, 8.0F, 4.0F, 1.0F), ModelTransform.of(-8.0F, -10.2F, -13.0F, 0.0F, 0.1F, 0.0F));
        ModelPartData lid_left = head.addChild("lid_left", ModelPartBuilder.create().mirrored().uv(0, 199).cuboid(-4.0F, -1.5F, -0.6F, 8.0F, 4.0F, 1.0F), ModelTransform.of(8.0F, -10.2F, -13.0F, 0.0F, -0.1F, 0.0F));
        ModelPartData lidb_right = lid_right.addChild("lidb_right", ModelPartBuilder.create().uv(346, 116).cuboid(-6.8F, -3.2F, 1.6F, 1.0F, 4.0F, 9.0F), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, -0.1F, 0.0F));
        ModelPartData lidb_left = lid_left.addChild("lidb_left", ModelPartBuilder.create().mirrored().uv(346, 116).cuboid(5.8F, -3.2F, 1.6F, 1.0F, 4.0F, 9.0F), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.1F, 0.0F));
        // its horns are a ring broken above its head
        ModelPartData horn_right = head.addChild("horn_right", ModelPartBuilder.create().uv(118, 68).cuboid(-3.0F, -9.0F, -3.5F, 6.0F, 11.0F, 7.0F), ModelTransform.of(-11.4F, -12.0F, -2.4F, -0.55F, 0.1F, -1.05F));
        ModelPartData horn_left = head.addChild("horn_left", ModelPartBuilder.create().mirrored().uv(118, 68).cuboid(-3.0F, -9.0F, -3.5F, 6.0F, 11.0F, 7.0F), ModelTransform.of(11.4F, -12.0F, -2.4F, -0.55F, -0.1F, 1.05F));
        ModelPartData horn_right_b = horn_right.addChild("horn_right_b", ModelPartBuilder.create().uv(88, 103).cuboid(-2.5F, -9.0F, -3.0F, 5.0F, 10.0F, 6.0F), ModelTransform.of(0.0F, -8.4F, 0.0F, -0.1F, 0.0F, 0.42F));
        ModelPartData horn_left_b = horn_left.addChild("horn_left_b", ModelPartBuilder.create().mirrored().uv(88, 103).cuboid(-2.5F, -9.0F, -3.0F, 5.0F, 10.0F, 6.0F), ModelTransform.of(0.0F, -8.4F, 0.0F, -0.1F, 0.0F, -0.42F));
        ModelPartData horn_right_c = horn_right_b.addChild("horn_right_c", ModelPartBuilder.create().uv(492, 75).cuboid(-2.0F, -9.0F, -2.5F, 4.0F, 10.0F, 5.0F), ModelTransform.of(0.0F, -8.4F, 0.0F, 0.02F, 0.0F, 0.46F));
        ModelPartData horn_left_c = horn_left_b.addChild("horn_left_c", ModelPartBuilder.create().mirrored().uv(492, 75).cuboid(-2.0F, -9.0F, -2.5F, 4.0F, 10.0F, 5.0F), ModelTransform.of(0.0F, -8.4F, 0.0F, 0.02F, 0.0F, -0.46F));
        ModelPartData horn_right_d = horn_right_c.addChild("horn_right_d", ModelPartBuilder.create().uv(40, 158).cuboid(-1.5F, -8.0F, -1.5F, 3.0F, 9.0F, 3.0F), ModelTransform.of(0.0F, -8.4F, 0.0F, 0.1F, 0.0F, 0.48F));
        ModelPartData horn_left_d = horn_left_c.addChild("horn_left_d", ModelPartBuilder.create().mirrored().uv(40, 158).cuboid(-1.5F, -8.0F, -1.5F, 3.0F, 9.0F, 3.0F), ModelTransform.of(0.0F, -8.4F, 0.0F, 0.1F, 0.0F, -0.48F));
        ModelPartData horn_right_e = horn_right_d.addChild("horn_right_e", ModelPartBuilder.create().uv(232, 186).cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 7.0F, 2.0F).uv(250, 130).cuboid(-0.5F, -8.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(0.0F, -7.4F, 0.0F, 0.1F, 0.0F, 0.42F));
        ModelPartData horn_left_e = horn_left_d.addChild("horn_left_e", ModelPartBuilder.create().mirrored().uv(232, 186).cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 7.0F, 2.0F).uv(250, 130).cuboid(-0.5F, -8.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(0.0F, -7.4F, 0.0F, 0.1F, 0.0F, -0.42F));
        // and before its mouth hangs a little moon, for whoever comes to look
        ModelPartData lure = head.addChild("lure", ModelPartBuilder.create().uv(494, 117).cuboid(-1.5F, -9.0F, -1.5F, 3.0F, 10.0F, 3.0F), ModelTransform.of(0.0F, -14.0F, -9.0F, 0.3F, 0.0F, 0.0F));
        ModelPartData lure_b = lure.addChild("lure_b", ModelPartBuilder.create().uv(86, 183).cuboid(-1.0F, -9.0F, -1.0F, 2.0F, 10.0F, 2.0F), ModelTransform.of(0.0F, -8.4F, 0.0F, 0.46F, 0.0F, 0.0F));
        ModelPartData lure_c = lure_b.addChild("lure_c", ModelPartBuilder.create().uv(94, 183).cuboid(-1.0F, -9.0F, -1.0F, 2.0F, 10.0F, 2.0F), ModelTransform.of(0.0F, -8.6F, 0.0F, 0.56F, 0.0F, 0.0F));
        ModelPartData lure_d = lure_c.addChild("lure_d", ModelPartBuilder.create().uv(374, 45).cuboid(-0.5F, -8.0F, -0.5F, 1.0F, 9.0F, 1.0F), ModelTransform.of(0.0F, -8.6F, 0.0F, 0.62F, 0.0F, 0.0F));
        ModelPartData moon = lure_d.addChild("moon", ModelPartBuilder.create().uv(508, 132).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F).uv(358, 202).cuboid(-1.0F, 2.0F, -1.0F, 4.0F, 1.0F, 2.0F).uv(346, 141).cuboid(-3.0F, 3.0F, -1.0F, 5.0F, 1.0F, 2.0F).uv(30, 203).cuboid(-4.0F, 4.0F, -1.0F, 4.0F, 1.0F, 2.0F).uv(166, 196).cuboid(-5.0F, 5.0F, -1.0F, 4.0F, 5.0F, 2.0F).uv(42, 203).cuboid(-4.0F, 10.0F, -1.0F, 4.0F, 1.0F, 2.0F).uv(56, 146).cuboid(-3.0F, 11.0F, -1.0F, 5.0F, 1.0F, 2.0F).uv(54, 203).cuboid(-1.0F, 12.0F, -1.0F, 4.0F, 1.0F, 2.0F), ModelTransform.of(0.0F, -7.6F, 0.0F, -1.94F, 0.6F, 0.0F));
        ModelPartData moon_dark = lure_d.addChild("moon_dark", ModelPartBuilder.create().uv(508, 135).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F).uv(66, 203).cuboid(-1.0F, 2.0F, -1.0F, 4.0F, 1.0F, 2.0F).uv(70, 146).cuboid(-3.0F, 3.0F, -1.0F, 5.0F, 1.0F, 2.0F).uv(78, 203).cuboid(-4.0F, 4.0F, -1.0F, 4.0F, 1.0F, 2.0F).uv(194, 196).cuboid(-5.0F, 5.0F, -1.0F, 4.0F, 5.0F, 2.0F).uv(90, 203).cuboid(-4.0F, 10.0F, -1.0F, 4.0F, 1.0F, 2.0F).uv(344, 202).cuboid(-3.0F, 11.0F, -1.0F, 5.0F, 1.0F, 2.0F).uv(102, 203).cuboid(-1.0F, 12.0F, -1.0F, 4.0F, 1.0F, 2.0F), ModelTransform.of(0.0F, -7.6F, 0.0F, -1.94F, 0.6F, 0.0F));
        ModelPartData star = moon.addChild("star", ModelPartBuilder.create().uv(374, 61).cuboid(-0.5F, -2.5F, -0.5F, 1.0F, 5.0F, 1.0F).uv(88, 119).cuboid(-2.5F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F).uv(312, 202).cuboid(-1.5F, -1.5F, -0.5F, 3.0F, 3.0F, 1.0F), ModelTransform.pivot(2.4F, 7.5F, 0.0F));
        // teeth, no two alike
        ModelPartData fang_right0 = head.addChild("fang_right0", ModelPartBuilder.create().uv(446, 191).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F).uv(206, 196).cuboid(-1.5F, 5.0F, -1.5F, 3.0F, 4.0F, 3.0F).uv(320, 202).cuboid(-1.0F, 9.0F, -1.0F, 2.0F, 2.0F, 2.0F).uv(360, 141).cuboid(-0.5F, 11.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-9.6F, -1.0F, -32.0F, -0.06F, 0.0F, 0.1F));
        ModelPartData fang_left0 = head.addChild("fang_left0", ModelPartBuilder.create().mirrored().uv(446, 191).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F).uv(206, 196).cuboid(-1.5F, 5.0F, -1.5F, 3.0F, 4.0F, 3.0F).uv(320, 202).cuboid(-1.0F, 9.0F, -1.0F, 2.0F, 2.0F, 2.0F).uv(360, 141).cuboid(-0.5F, 11.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(9.6F, -1.0F, -32.0F, -0.06F, 0.0F, -0.1F));
        ModelPartData fang_right1 = head.addChild("fang_right1", ModelPartBuilder.create().uv(218, 196).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F).uv(372, 201).cuboid(-1.0F, 4.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(364, 141).cuboid(-0.5F, 7.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-4.8F, -2.0F, -35.6F, -0.08F, 0.0F, 0.04F));
        ModelPartData fang_left1 = head.addChild("fang_left1", ModelPartBuilder.create().mirrored().uv(218, 196).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F).uv(372, 201).cuboid(-1.0F, 4.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(364, 141).cuboid(-0.5F, 7.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(4.8F, -2.0F, -35.6F, -0.08F, 0.0F, -0.04F));
        ModelPartData fang_right2 = head.addChild("fang_right2", ModelPartBuilder.create().uv(110, 115).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F).uv(100, 119).cuboid(-0.5F, 4.0F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(-1.5F, -2.0F, -36.0F, -0.08F, 0.0F, 0.02F));
        ModelPartData fang_left2 = head.addChild("fang_left2", ModelPartBuilder.create().mirrored().uv(110, 115).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F).uv(100, 119).cuboid(-0.5F, 4.0F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(1.5F, -2.0F, -36.0F, -0.08F, 0.0F, -0.02F));
        ModelPartData fang_right3 = head.addChild("fang_right3", ModelPartBuilder.create().uv(230, 196).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F).uv(380, 201).cuboid(-1.0F, 4.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(104, 119).cuboid(-0.5F, 7.0F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(-12.0F, -1.0F, -26.4F, 0.0F, 0.0F, 0.1F));
        ModelPartData fang_left3 = head.addChild("fang_left3", ModelPartBuilder.create().mirrored().uv(230, 196).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F).uv(380, 201).cuboid(-1.0F, 4.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(104, 119).cuboid(-0.5F, 7.0F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(12.0F, -1.0F, -26.4F, 0.0F, 0.0F, -0.1F));
        ModelPartData fang_right4 = head.addChild("fang_right4", ModelPartBuilder.create().uv(336, 196).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F).uv(328, 202).cuboid(-1.0F, 3.0F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.of(-12.2F, -1.0F, -21.6F, 0.0F, 0.0F, 0.08F));
        ModelPartData fang_left4 = head.addChild("fang_left4", ModelPartBuilder.create().mirrored().uv(336, 196).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F).uv(328, 202).cuboid(-1.0F, 3.0F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.of(12.2F, -1.0F, -21.6F, 0.0F, 0.0F, -0.08F));
        ModelPartData fang_right5 = head.addChild("fang_right5", ModelPartBuilder.create().uv(438, 193).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F).uv(398, 144).cuboid(-0.5F, 4.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-12.4F, -1.0F, -17.0F, 0.0F, 0.0F, 0.08F));
        ModelPartData fang_left5 = head.addChild("fang_left5", ModelPartBuilder.create().mirrored().uv(438, 193).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F).uv(398, 144).cuboid(-0.5F, 4.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(12.4F, -1.0F, -17.0F, 0.0F, 0.0F, -0.08F));
        // the lower jaw stands out beyond the upper one, and under it hangs the pouch of its throat
        ModelPartData jaw = root.addChild("jaw", ModelPartBuilder.create().uv(380, 0).cuboid(-15.0F, 0.0F, -35.0F, 30.0F, 6.0F, 36.0F).uv(118, 87).cuboid(-15.6F, -2.0F, -33.0F, 3.0F, 3.0F, 31.0F).uv(186, 87).cuboid(12.6F, -2.0F, -33.0F, 3.0F, 3.0F, 31.0F).uv(242, 196).cuboid(-13.0F, -2.0F, -36.0F, 26.0F, 3.0F, 3.0F).uv(182, 171).cuboid(-10.0F, 4.0F, -37.0F, 20.0F, 6.0F, 9.0F).uv(152, 51).cuboid(-13.0F, 5.0F, -27.0F, 26.0F, 8.0F, 28.0F), ModelTransform.pivot(0.0F, -24.0F, -16.0F));
        ModelPartData spike_right = jaw.addChild("spike_right", ModelPartBuilder.create().uv(348, 196).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F).uv(388, 201).cuboid(-1.0F, 3.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.of(-6.0F, 8.6F, -33.0F, 0.35F, 0.0F, 0.1F));
        ModelPartData spike_left = jaw.addChild("spike_left", ModelPartBuilder.create().mirrored().uv(348, 196).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F).uv(388, 201).cuboid(-1.0F, 3.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.of(6.0F, 8.6F, -33.0F, 0.35F, 0.0F, -0.1F));
        ModelPartData spike = jaw.addChild("spike", ModelPartBuilder.create().uv(394, 193).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 4.0F, 4.0F).uv(360, 196).cuboid(-1.5F, 4.0F, -1.5F, 3.0F, 3.0F, 3.0F).uv(84, 146).cuboid(-0.5F, 7.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(0.0F, 8.8F, -33.6F, 0.3F, 0.0F, 0.0F));
        ModelPartData tusk_right = jaw.addChild("tusk_right", ModelPartBuilder.create().uv(102, 186).cuboid(-2.0F, -7.0F, -2.0F, 4.0F, 7.0F, 4.0F).uv(88, 195).cuboid(-1.5F, -12.0F, -1.5F, 3.0F, 5.0F, 3.0F).uv(396, 201).cuboid(-1.0F, -15.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(508, 90).cuboid(-0.5F, -18.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-15.0F, 0.0F, -30.0F, 0.05F, 0.0F, -0.12F));
        ModelPartData tusk_left = jaw.addChild("tusk_left", ModelPartBuilder.create().mirrored().uv(102, 186).cuboid(-2.0F, -7.0F, -2.0F, 4.0F, 7.0F, 4.0F).uv(88, 195).cuboid(-1.5F, -12.0F, -1.5F, 3.0F, 5.0F, 3.0F).uv(396, 201).cuboid(-1.0F, -15.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(508, 90).cuboid(-0.5F, -18.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(15.0F, 0.0F, -30.0F, 0.05F, 0.0F, 0.12F));
        ModelPartData tooth_right0 = jaw.addChild("tooth_right0", ModelPartBuilder.create().uv(100, 197).cuboid(-1.5F, -3.0F, -1.5F, 3.0F, 3.0F, 3.0F).uv(404, 201).cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(508, 138).cuboid(-0.5F, -7.0F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(-7.4F, -1.0F, -34.6F, 0.06F, 0.0F, -0.05F));
        ModelPartData tooth_left0 = jaw.addChild("tooth_left0", ModelPartBuilder.create().mirrored().uv(100, 197).cuboid(-1.5F, -3.0F, -1.5F, 3.0F, 3.0F, 3.0F).uv(404, 201).cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(508, 138).cuboid(-0.5F, -7.0F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(7.4F, -1.0F, -34.6F, 0.06F, 0.0F, 0.05F));
        ModelPartData tooth_right1 = jaw.addChild("tooth_right1", ModelPartBuilder.create().uv(412, 201).cuboid(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(398, 147).cuboid(-0.5F, -5.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-3.0F, -1.0F, -34.8F, 0.06F, 0.0F, 0.0F));
        ModelPartData tooth_left1 = jaw.addChild("tooth_left1", ModelPartBuilder.create().mirrored().uv(412, 201).cuboid(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(398, 147).cuboid(-0.5F, -5.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(3.0F, -1.0F, -34.8F, 0.06F, 0.0F, 0.0F));
        ModelPartData tooth_right2 = jaw.addChild("tooth_right2", ModelPartBuilder.create().uv(112, 197).cuboid(-1.5F, -3.0F, -1.5F, 3.0F, 3.0F, 3.0F).uv(420, 201).cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(398, 156).cuboid(-0.5F, -7.0F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(-14.0F, -1.0F, -24.0F, 0.0F, 0.0F, -0.08F));
        ModelPartData tooth_left2 = jaw.addChild("tooth_left2", ModelPartBuilder.create().mirrored().uv(112, 197).cuboid(-1.5F, -3.0F, -1.5F, 3.0F, 3.0F, 3.0F).uv(420, 201).cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(398, 156).cuboid(-0.5F, -7.0F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(14.0F, -1.0F, -24.0F, 0.0F, 0.0F, 0.08F));
        ModelPartData tooth_right3 = jaw.addChild("tooth_right3", ModelPartBuilder.create().uv(428, 201).cuboid(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(398, 150).cuboid(-0.5F, -5.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-14.0F, -1.0F, -19.0F, 0.0F, 0.0F, -0.06F));
        ModelPartData tooth_left3 = jaw.addChild("tooth_left3", ModelPartBuilder.create().mirrored().uv(428, 201).cuboid(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(398, 150).cuboid(-0.5F, -5.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(14.0F, -1.0F, -19.0F, 0.0F, 0.0F, 0.06F));
        ModelPartData tooth_right4 = jaw.addChild("tooth_right4", ModelPartBuilder.create().uv(134, 202).cuboid(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(488, 156).cuboid(-0.5F, -4.0F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(-14.0F, -1.0F, -14.4F, 0.0F, 0.0F, -0.06F));
        ModelPartData tooth_left4 = jaw.addChild("tooth_left4", ModelPartBuilder.create().mirrored().uv(134, 202).cuboid(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(488, 156).cuboid(-0.5F, -4.0F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(14.0F, -1.0F, -14.4F, 0.0F, 0.0F, 0.06F));
        ModelPartData tongue = jaw.addChild("tongue", ModelPartBuilder.create().uv(448, 162).cuboid(-5.0F, -2.0F, -12.0F, 10.0F, 3.0F, 13.0F), ModelTransform.pivot(0.0F, 0.8F, -8.0F));
        ModelPartData tongue_b = tongue.addChild("tongue_b", ModelPartBuilder.create().uv(372, 180).cuboid(-4.0F, -1.6F, -10.0F, 8.0F, 2.0F, 11.0F), ModelTransform.pivot(0.0F, 0.0F, -11.4F));
        ModelPartData tongue_c = tongue_b.addChild("tongue_c", ModelPartBuilder.create().uv(276, 185).cuboid(-3.0F, -1.2F, -8.0F, 6.0F, 2.0F, 9.0F), ModelTransform.pivot(0.0F, 0.0F, -9.4F));
        // arms with the elbows out, and claws that hold on to the edge of what it eats
        ModelPartData arm_right = root.addChild("arm_right", ModelPartBuilder.create().uv(448, 81).cuboid(-5.0F, -5.0F, -6.0F, 10.0F, 18.0F, 12.0F).uv(40, 171).cuboid(-6.0F, -7.0F, -5.0F, 9.0F, 6.0F, 10.0F), ModelTransform.of(-20.5F, -27.4F, -12.4F, 0.16F, 0.0F, 0.4F));
        ModelPartData arm_left = root.addChild("arm_left", ModelPartBuilder.create().mirrored().uv(448, 81).cuboid(-5.0F, -5.0F, -6.0F, 10.0F, 18.0F, 12.0F).uv(40, 171).cuboid(-3.0F, -7.0F, -5.0F, 9.0F, 6.0F, 10.0F), ModelTransform.of(20.5F, -27.4F, -12.4F, 0.16F, 0.0F, -0.4F));
        ModelPartData forearm_right = arm_right.addChild("forearm_right", ModelPartBuilder.create().uv(404, 115).cuboid(-4.0F, -2.0F, -5.0F, 8.0F, 15.0F, 9.0F).uv(38, 187).cuboid(-3.0F, 0.0F, 3.0F, 4.0F, 4.0F, 5.0F), ModelTransform.of(0.0F, 12.0F, 0.4F, -0.36F, 0.0F, -0.52F));
        ModelPartData forearm_left = arm_left.addChild("forearm_left", ModelPartBuilder.create().mirrored().uv(404, 115).cuboid(-4.0F, -2.0F, -5.0F, 8.0F, 15.0F, 9.0F).uv(38, 187).cuboid(-1.0F, 0.0F, 3.0F, 4.0F, 4.0F, 5.0F), ModelTransform.of(0.0F, 12.0F, 0.4F, -0.36F, 0.0F, 0.52F));
        ModelPartData elbow_right = forearm_right.addChild("elbow_right", ModelPartBuilder.create().uv(50, 196).cuboid(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 4.0F).uv(502, 199).cuboid(-1.0F, -1.0F, 4.0F, 2.0F, 2.0F, 3.0F).uv(254, 109).cuboid(-0.5F, -0.5F, 7.0F, 1.0F, 1.0F, 2.0F), ModelTransform.of(0.0F, 0.4F, 3.0F, 0.8F, -0.1F, 0.0F));
        ModelPartData elbow_left = forearm_left.addChild("elbow_left", ModelPartBuilder.create().mirrored().uv(50, 196).cuboid(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 4.0F).uv(502, 199).cuboid(-1.0F, -1.0F, 4.0F, 2.0F, 2.0F, 3.0F).uv(254, 109).cuboid(-0.5F, -0.5F, 7.0F, 1.0F, 1.0F, 2.0F), ModelTransform.of(0.0F, 0.4F, 3.0F, 0.8F, 0.1F, 0.0F));
        ModelPartData paw_right = forearm_right.addChild("paw_right", ModelPartBuilder.create().uv(398, 162).cuboid(-6.0F, 0.0F, -9.0F, 12.0F, 5.0F, 13.0F), ModelTransform.of(0.0F, 12.0F, -0.6F, 0.2F, 0.0F, 0.12F));
        ModelPartData paw_left = forearm_left.addChild("paw_left", ModelPartBuilder.create().mirrored().uv(398, 162).cuboid(-6.0F, 0.0F, -9.0F, 12.0F, 5.0F, 13.0F), ModelTransform.of(0.0F, 12.0F, -0.6F, 0.2F, 0.0F, -0.12F));
        ModelPartData claw_right0 = paw_right.addChild("claw_right0", ModelPartBuilder.create().uv(56, 187).cuboid(-1.5F, 0.0F, -5.0F, 3.0F, 3.0F, 6.0F).uv(438, 200).cuboid(-1.0F, 1.0F, -8.0F, 2.0F, 2.0F, 3.0F).uv(254, 112).cuboid(-0.5F, 2.0F, -10.0F, 1.0F, 1.0F, 2.0F), ModelTransform.of(-4.6F, 1.4F, -8.0F, 0.14F, 0.322F, 0.0F));
        ModelPartData claw_left0 = paw_left.addChild("claw_left0", ModelPartBuilder.create().mirrored().uv(56, 187).cuboid(-1.5F, 0.0F, -5.0F, 3.0F, 3.0F, 6.0F).uv(438, 200).cuboid(-1.0F, 1.0F, -8.0F, 2.0F, 2.0F, 3.0F).uv(254, 112).cuboid(-0.5F, 2.0F, -10.0F, 1.0F, 1.0F, 2.0F), ModelTransform.of(4.6F, 1.4F, -8.0F, 0.14F, -0.322F, 0.0F));
        ModelPartData claw_right1 = paw_right.addChild("claw_right1", ModelPartBuilder.create().uv(150, 187).cuboid(-1.5F, 0.0F, -5.0F, 3.0F, 3.0F, 6.0F).uv(448, 200).cuboid(-1.0F, 1.0F, -8.0F, 2.0F, 2.0F, 3.0F).uv(506, 117).cuboid(-0.5F, 2.0F, -10.0F, 1.0F, 1.0F, 2.0F), ModelTransform.of(-1.5F, 1.4F, -8.0F, 0.14F, 0.105F, 0.0F));
        ModelPartData claw_left1 = paw_left.addChild("claw_left1", ModelPartBuilder.create().mirrored().uv(150, 187).cuboid(-1.5F, 0.0F, -5.0F, 3.0F, 3.0F, 6.0F).uv(448, 200).cuboid(-1.0F, 1.0F, -8.0F, 2.0F, 2.0F, 3.0F).uv(506, 117).cuboid(-0.5F, 2.0F, -10.0F, 1.0F, 1.0F, 2.0F), ModelTransform.of(1.5F, 1.4F, -8.0F, 0.14F, -0.105F, 0.0F));
        ModelPartData claw_right2 = paw_right.addChild("claw_right2", ModelPartBuilder.create().uv(0, 190).cuboid(-1.5F, 0.0F, -5.0F, 3.0F, 3.0F, 6.0F).uv(458, 200).cuboid(-1.0F, 1.0F, -8.0F, 2.0F, 2.0F, 3.0F).uv(506, 120).cuboid(-0.5F, 2.0F, -10.0F, 1.0F, 1.0F, 2.0F), ModelTransform.of(1.6F, 1.4F, -8.0F, 0.14F, -0.112F, 0.0F));
        ModelPartData claw_left2 = paw_left.addChild("claw_left2", ModelPartBuilder.create().mirrored().uv(0, 190).cuboid(-1.5F, 0.0F, -5.0F, 3.0F, 3.0F, 6.0F).uv(458, 200).cuboid(-1.0F, 1.0F, -8.0F, 2.0F, 2.0F, 3.0F).uv(506, 120).cuboid(-0.5F, 2.0F, -10.0F, 1.0F, 1.0F, 2.0F), ModelTransform.of(-1.6F, 1.4F, -8.0F, 0.14F, 0.112F, 0.0F));
        ModelPartData claw_right3 = paw_right.addChild("claw_right3", ModelPartBuilder.create().uv(18, 190).cuboid(-1.5F, 0.0F, -5.0F, 3.0F, 3.0F, 6.0F).uv(468, 200).cuboid(-1.0F, 1.0F, -8.0F, 2.0F, 2.0F, 3.0F).uv(506, 123).cuboid(-0.5F, 2.0F, -10.0F, 1.0F, 1.0F, 2.0F), ModelTransform.of(4.7F, 1.4F, -8.0F, 0.14F, -0.329F, 0.0F));
        ModelPartData claw_left3 = paw_left.addChild("claw_left3", ModelPartBuilder.create().mirrored().uv(18, 190).cuboid(-1.5F, 0.0F, -5.0F, 3.0F, 3.0F, 6.0F).uv(468, 200).cuboid(-1.0F, 1.0F, -8.0F, 2.0F, 2.0F, 3.0F).uv(506, 123).cuboid(-0.5F, 2.0F, -10.0F, 1.0F, 1.0F, 2.0F), ModelTransform.of(-4.7F, 1.4F, -8.0F, 0.14F, 0.329F, 0.0F));
        ModelPartData thigh_right = root.addChild("thigh_right", ModelPartBuilder.create().uv(448, 111).cuboid(-5.0F, -5.0F, -7.0F, 9.0F, 15.0F, 14.0F), ModelTransform.of(-15.6F, -20.0F, 27.0F, -0.3F, 0.0F, 0.24F));
        ModelPartData thigh_left = root.addChild("thigh_left", ModelPartBuilder.create().mirrored().uv(448, 111).cuboid(-4.0F, -5.0F, -7.0F, 9.0F, 15.0F, 14.0F), ModelTransform.of(15.6F, -20.0F, 27.0F, -0.3F, 0.0F, -0.24F));
        ModelPartData shin_right = thigh_right.addChild("shin_right", ModelPartBuilder.create().uv(260, 51).cuboid(-3.5F, -1.0F, -3.0F, 7.0F, 11.0F, 8.0F), ModelTransform.of(0.0F, 8.4F, 1.4F, 0.62F, 0.0F, -0.18F));
        ModelPartData shin_left = thigh_left.addChild("shin_left", ModelPartBuilder.create().mirrored().uv(260, 51).cuboid(-3.5F, -1.0F, -3.0F, 7.0F, 11.0F, 8.0F), ModelTransform.of(0.0F, 8.4F, 1.4F, 0.62F, 0.0F, 0.18F));
        ModelPartData pad_right = shin_right.addChild("pad_right", ModelPartBuilder.create().uv(106, 170).cuboid(-5.0F, 0.0F, -9.0F, 10.0F, 4.0F, 12.0F), ModelTransform.of(0.0F, 8.2F, 0.0F, -0.32F, 0.0F, -0.06F));
        ModelPartData pad_left = shin_left.addChild("pad_left", ModelPartBuilder.create().mirrored().uv(106, 170).cuboid(-5.0F, 0.0F, -9.0F, 10.0F, 4.0F, 12.0F), ModelTransform.of(0.0F, 8.2F, 0.0F, -0.32F, 0.0F, 0.06F));
        ModelPartData talon_right0 = pad_right.addChild("talon_right0", ModelPartBuilder.create().uv(410, 193).cuboid(-1.0F, 0.0F, -4.0F, 2.0F, 3.0F, 5.0F).uv(254, 87).cuboid(-0.5F, 1.0F, -6.0F, 1.0F, 2.0F, 2.0F), ModelTransform.of(-3.0F, 1.0F, -8.0F, 0.1F, 0.18F, 0.0F));
        ModelPartData talon_left0 = pad_left.addChild("talon_left0", ModelPartBuilder.create().mirrored().uv(410, 193).cuboid(-1.0F, 0.0F, -4.0F, 2.0F, 3.0F, 5.0F).uv(254, 87).cuboid(-0.5F, 1.0F, -6.0F, 1.0F, 2.0F, 2.0F), ModelTransform.of(3.0F, 1.0F, -8.0F, 0.1F, -0.18F, 0.0F));
        ModelPartData talon_right1 = pad_right.addChild("talon_right1", ModelPartBuilder.create().uv(424, 193).cuboid(-1.0F, 0.0F, -4.0F, 2.0F, 3.0F, 5.0F).uv(254, 91).cuboid(-0.5F, 1.0F, -6.0F, 1.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 1.0F, -8.0F, 0.1F, 0.0F, 0.0F));
        ModelPartData talon_left1 = pad_left.addChild("talon_left1", ModelPartBuilder.create().mirrored().uv(424, 193).cuboid(-1.0F, 0.0F, -4.0F, 2.0F, 3.0F, 5.0F).uv(254, 91).cuboid(-0.5F, 1.0F, -6.0F, 1.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 1.0F, -8.0F, 0.1F, 0.0F, 0.0F));
        ModelPartData talon_right2 = pad_right.addChild("talon_right2", ModelPartBuilder.create().uv(74, 195).cuboid(-1.0F, 0.0F, -4.0F, 2.0F, 3.0F, 5.0F).uv(254, 95).cuboid(-0.5F, 1.0F, -6.0F, 1.0F, 2.0F, 2.0F), ModelTransform.of(3.0F, 1.0F, -8.0F, 0.1F, -0.18F, 0.0F));
        ModelPartData talon_left2 = pad_left.addChild("talon_left2", ModelPartBuilder.create().mirrored().uv(74, 195).cuboid(-1.0F, 0.0F, -4.0F, 2.0F, 3.0F, 5.0F).uv(254, 95).cuboid(-0.5F, 1.0F, -6.0F, 1.0F, 2.0F, 2.0F), ModelTransform.of(-3.0F, 1.0F, -8.0F, 0.1F, 0.18F, 0.0F));
        // a tail that ends in what is left of another moon
        ModelPartData tail = root.addChild("tail", ModelPartBuilder.create().uv(88, 121).cuboid(-10.0F, -7.0F, 0.0F, 20.0F, 15.0F, 13.0F), ModelTransform.of(0.0F, -20.0F, 37.0F, -0.05F, 0.0F, 0.0F));
        ModelPartData tail_b = tail.addChild("tail_b", ModelPartBuilder.create().uv(0, 134).cuboid(-7.5F, -5.0F, 0.0F, 15.0F, 11.0F, 13.0F), ModelTransform.of(0.0F, 0.6F, 12.0F, -0.08F, 0.0F, 0.0F));
        ModelPartData tail_c = tail_b.addChild("tail_c", ModelPartBuilder.create().uv(106, 149).cuboid(-5.5F, -4.0F, 0.0F, 11.0F, 8.0F, 13.0F), ModelTransform.of(0.0F, 0.8F, 12.0F, 0.02F, 0.0F, 0.0F));
        ModelPartData tail_d = tail_c.addChild("tail_d", ModelPartBuilder.create().uv(0, 158).cuboid(-4.0F, -3.0F, 0.0F, 7.0F, 6.0F, 13.0F), ModelTransform.of(0.5F, 0.6F, 12.0F, 0.1F, 0.0F, 0.0F));
        ModelPartData tail_e = tail_d.addChild("tail_e", ModelPartBuilder.create().uv(150, 171).cuboid(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 12.0F), ModelTransform.of(-0.5F, 0.4F, 12.0F, 0.14F, 0.0F, 0.0F));
        ModelPartData fin0 = tail.addChild("fin0", ModelPartBuilder.create().uv(492, 60).cuboid(-1.5F, -7.0F, -3.5F, 3.0F, 8.0F, 7.0F).uv(478, 200).cuboid(-1.0F, -9.0F, 0.0F, 2.0F, 2.0F, 3.0F), ModelTransform.of(0.0F, -7.0F, 6.5F, -0.5F, 0.0F, 0.0F));
        ModelPartData fin1 = tail_b.addChild("fin1", ModelPartBuilder.create().uv(494, 104).cuboid(-1.5F, -6.0F, -3.0F, 3.0F, 7.0F, 6.0F).uv(336, 202).cuboid(-1.0F, -8.0F, 0.0F, 2.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, -5.0F, 6.5F, -0.5F, 0.0F, 0.0F));
        ModelPartData fin2 = tail_c.addChild("fin2", ModelPartBuilder.create().uv(494, 156).cuboid(-1.0F, -5.0F, -3.0F, 2.0F, 6.0F, 6.0F).uv(254, 99).cuboid(-0.5F, -7.0F, 0.0F, 1.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, -4.0F, 6.5F, -0.5F, 0.0F, 0.0F));
        ModelPartData fin3 = tail_d.addChild("fin3", ModelPartBuilder.create().uv(494, 130).cuboid(-1.5F, -4.0F, -2.5F, 2.0F, 5.0F, 5.0F).uv(398, 153).cuboid(-1.0F, -6.0F, 0.0F, 1.0F, 2.0F, 1.0F), ModelTransform.of(0.0F, -3.0F, 6.5F, -0.5F, 0.0F, 0.0F));
        ModelPartData blade = tail_e.addChild("blade", ModelPartBuilder.create().uv(194, 186).cuboid(-1.5F, -3.0F, 0.0F, 3.0F, 6.0F, 4.0F).uv(168, 187).cuboid(-1.0F, -7.0F, 2.0F, 2.0F, 5.0F, 4.0F).uv(502, 192).cuboid(-1.0F, -10.0F, 5.0F, 2.0F, 4.0F, 3.0F).uv(374, 67).cuboid(-0.5F, -12.0F, 7.4F, 1.0F, 3.0F, 2.0F).uv(462, 191).cuboid(-1.0F, 2.0F, 2.0F, 2.0F, 5.0F, 4.0F).uv(64, 196).cuboid(-1.0F, 6.0F, 5.0F, 2.0F, 4.0F, 3.0F).uv(374, 72).cuboid(-0.5F, 9.0F, 7.4F, 1.0F, 3.0F, 2.0F), ModelTransform.pivot(0.0F, 0.2F, 11.0F));
        return TexturedModelData.of(data, 512, 512);
    }

    @Override
    public void animateModel(DreamEaterEntity entity, float limbAngle, float limbDistance, float tickDelta) {
        this.tickDelta = tickDelta;
    }

    private static float wave(float x) {
        return MathHelper.sin(x);
    }

    @Override
    public void setAngles(DreamEaterEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        this.root.traverse().forEach(ModelPart::resetTransform);
        float t = animationProgress, open = MathHelper.lerp(this.tickDelta, entity.jawBefore, entity.jawNow);
        boolean asleep = entity.asleep(), stunned = entity.stunned();
        float breath = wave(t * (asleep ? 0.045F : 0.09F));
        // the full belly of it swells as it breathes, and the ribs go out with it
        this.body.xScale = 1.0F + breath * (asleep ? 0.022F : 0.012F);
        this.body.yScale = 1.0F + breath * 0.010F;
        this.body.pivotY += breath * (asleep ? 0.5F : 0.35F);
        for (int s = 0; s < 2; s++) {
            float side = s == 0 ? 1.0F : -1.0F;
            for (int k = 0; k < 4; k++) {
                this.ribs[s][k].roll += side * wave(t * (asleep ? 0.045F : 0.09F) - k * 0.35F) * 0.025F;
            }
            this.lids[s].visible = asleep || stunned;
            // awake it looks out from under its brows, and the wider its mouth, the lower they are drawn
            this.brows[s].pitch += asleep ? -0.06F : open * 0.16F + wave(t * 0.037F) * 0.02F;
            this.brows[s].roll -= side * (asleep ? 0.06F : -open * 0.08F);
        }
        for (int i = 0; i < 5; i++) {
            this.plates[i].pitch += wave(t * (asleep ? 0.045F : 0.09F) - i * 0.7F) * 0.03F + (asleep ? 0.0F : open * 0.06F);
        }
        for (int i = 0; i < 3; i++) {
            this.shards[i].pivotY += wave(t * 0.06F + i * 2.1F) * 0.4F;
        }
        for (int i = 0; i < 4; i++) {
            // what it has swallowed rocks at its window like things in still water, never quite turning away
            this.dreams[i].yaw = wave(t * 0.021F + i * 1.7F) * 0.4F;
            this.dreams[i].pitch = wave(t * 0.033F + i * 2.3F) * 0.12F;
            this.dreams[i].roll = wave(t * 0.027F + i * 0.9F) * 0.08F;
            this.dreams[i].pivotY += wave(t * 0.045F + i * 2.6F) * 0.7F;
        }
        this.moon.visible = !asleep && !stunned;
        this.moonDark.visible = !this.moon.visible;
        if (asleep) {
            this.sleep(t, breath);
        } else if (stunned) {
            this.reel(t);
        } else {
            this.wake(entity, t, breath, open, limbAngle, limbDistance, headYaw);
        }
        // the moon hangs straight down, whatever the head above it does, and turns a little on its thread
        ModelPart hung = this.moon.visible ? this.moon : this.moonDark;
        float lean = this.head.pitch;
        for (ModelPart part : this.lure) {
            lean += part.pitch;
        }
        hung.pitch = -lean + (asleep ? 0.0F : wave(t * 0.071F) * 0.10F);
        hung.roll = -this.head.roll - this.lure[0].roll + wave(t * 0.053F + 1.0F) * 0.10F;
        hung.yaw = asleep ? 0.6F : 0.35F + wave(t * 0.019F) * 0.75F;
        this.star.roll = t * 0.03F;
    }

    /** Awake. Its head swings to whoever it has in its eye, its claws drum on the floor, and with its mouth shut it still works its jaw, as a thing does that is always hungry. */
    private void wake(DreamEaterEntity entity, float t, float breath, float open, float limbAngle, float limbDistance, float headYaw) {
        float going = Math.min(1.0F, limbDistance * 1.6F), phase = limbAngle * 0.55F, step = wave(phase);
        float look = MathHelper.clamp(headYaw, -35.0F, 35.0F) * 0.017453292F * 0.55F;
        // the jaws come forward as they close: it throws its head after what it bites
        float bite = MathHelper.clamp(entity.jawBefore - entity.jawNow, 0.0F, 0.3F);
        float chew = open < 0.16F ? Math.max(0.0F, wave(t * 0.05F)) * (0.5F + 0.5F * wave(t * 0.4F)) * 0.06F : 0.0F;
        this.head.pitch = -open * 0.52F + wave(t * 0.045F) * 0.015F + bite * 0.5F;
        this.jaw.pitch = open * 0.64F + chew;
        this.head.yaw = look + wave(t * 0.029F) * 0.05F;
        this.head.roll = wave(t * 0.021F) * 0.025F + step * 0.035F * going;
        this.jaw.yaw = this.head.yaw;
        this.jaw.roll = this.head.roll;
        for (ModelPart part : new ModelPart[]{this.head, this.jaw}) {
            part.pivotY += breath * 0.45F + Math.abs(MathHelper.cos(phase)) * 0.9F * going - open * 1.5F;
            part.pivotZ -= bite * 14.0F;
        }
        this.body.roll = step * 0.04F * going;
        this.body.yaw = MathHelper.cos(phase) * 0.03F * going;
        this.body.pivotY += Math.abs(MathHelper.cos(phase)) * 0.9F * going;
        this.body.pitch = -open * 0.05F;
        for (int s = 0; s < 2; s++) {
            float side = s == 0 ? 1.0F : -1.0F, own = phase + (s == 0 ? 0.0F : (float)Math.PI);
            // a long pull with the arm, and a short throw of it forward
            float swing = MathHelper.cos(own) * 0.42F * going, lift = Math.max(0.0F, wave(own)) * going;
            this.arms[s].pitch += swing - lift * 0.10F - open * 0.06F;
            this.arms[s].roll += side * (lift * 0.12F + wave(t * 0.031F) * 0.012F);
            this.arms[s].pivotY -= lift * 2.4F - breath * 0.2F;
            this.forearms[s].pitch += -lift * 0.55F + open * 0.05F;
            this.paws[s].pitch += -swing + lift * 1.0F + open * 0.01F;
            this.paws[s].roll -= side * (lift * 0.12F + wave(t * 0.031F) * 0.012F);
            float other = own + (float)Math.PI, haul = MathHelper.cos(other) * 0.38F * going, high = Math.max(0.0F, wave(other)) * going;
            this.thighs[s].pitch += haul - high * 0.20F;
            this.thighs[s].pivotY -= high * 1.8F;
            this.shins[s].pitch += high * 0.45F;
            this.pads[s].pitch += -haul - high * 0.10F;
            for (int k = 0; k < 4; k++) {
                float drum = Math.max(0.0F, wave(t * 0.22F - k * 0.7F - s * 1.9F)) * Math.max(0.0F, wave(t * 0.017F + s * 2.0F) - 0.35F) * (1.0F - going);
                this.claws[s][k].pitch += -drum * 0.55F - lift * 0.25F + open * 0.18F;
            }
        }
        // the lure goes on hanging before the mouth when the head is thrown back, and trails behind every move of it
        for (int i = 0; i < 4; i++) {
            this.lure[i].pitch += open * (i == 0 ? 0.34F : 0.10F) + wave(t * 0.06F - i * 0.8F) * 0.045F;
            this.lure[i].roll += wave(t * 0.043F - i * 0.7F) * 0.05F - look * 0.10F;
        }
        // the tongue lifts off the floor of the mouth as it opens, and its end feels about
        this.tongue[0].pitch = -open * 0.10F;
        this.tongue[1].pitch = -open * (0.14F + wave(t * 0.31F) * 0.07F);
        this.tongue[2].pitch = open * (0.20F + wave(t * 0.31F - 0.9F) * 0.16F);
        this.tongue[2].yaw = open * wave(t * 0.23F) * 0.22F;
        for (int i = 0; i < 5; i++) {
            this.tail[i].yaw += wave(t * 0.055F - i * 0.75F) * (0.09F + i * 0.035F) + wave(phase - i * 0.7F) * 0.13F * going;
            this.tail[i].pitch += wave(t * 0.041F - i * 0.6F) * 0.03F + (i > 2 ? open * 0.06F : 0.0F);
        }
        this.tail[4].roll = wave(t * 0.047F) * 0.25F;
    }

    /** Asleep it lies on its belly with its chin on the ground, its arms laid out before it and its tail about it. It dreams, of all things: now and then its claws and the end of its tail twitch. */
    private void sleep(float t, float breath) {
        float twitch = Math.max(0.0F, wave(t * 0.03F) - 0.8F) * 5.0F;
        this.root.pivotY += 3.0F;
        this.head.pivotY += 8.2F + breath * 0.4F;
        this.jaw.pivotY += 8.2F + breath * 0.2F;
        this.head.pitch = 0.05F - breath * 0.015F;
        this.head.roll = 0.03F;
        this.jaw.pitch = 0.05F + breath * 0.02F;
        this.jaw.roll = 0.03F;
        for (int s = 0; s < 2; s++) {
            float side = s == 0 ? 1.0F : -1.0F;
            this.arms[s].pivotY += 12.6F;
            this.arms[s].pitch = -1.05F;
            this.arms[s].yaw = side * 0.10F;
            this.arms[s].roll = side * 0.16F;
            this.forearms[s].pitch = -0.46F;
            this.forearms[s].roll = 0.0F;
            this.paws[s].pitch = 1.51F;
            this.paws[s].roll = -side * 0.16F;
            this.thighs[s].pivotY += 4.6F;
            this.thighs[s].pitch = -1.20F;
            this.thighs[s].roll = side * 0.45F;
            this.shins[s].pitch = 2.0F;
            this.shins[s].roll = -side * 0.35F;
            this.pads[s].pitch = -0.80F;
            this.pads[s].roll = -side * 0.10F;
            for (int k = 0; k < 4; k++) {
                this.claws[s][k].pitch += (s == 0 ? Math.max(0.0F, wave(t * 0.9F - k * 0.8F)) * -0.30F * twitch : 0.0F) + 0.06F;
            }
        }
        for (ModelPart spike : this.spikes) {
            // (its beard lies back along the ground under its chin)
            spike.pitch = 1.36F;
        }
        float[] down = {-0.40F, -0.16F, 0.30F, 0.22F, 0.02F};
        for (int i = 0; i < 5; i++) {
            this.tail[i].pitch = down[i];
            this.tail[i].yaw = 0.26F + i * 0.15F;
            // the lure lies along its nose with its light out
            if (i < 4) {
                this.lure[i].pitch += new float[]{0.34F, 0.22F, -0.10F, -0.20F}[i];
                this.lure[i].roll += new float[]{0.16F, 0.12F, 0.06F, 0.0F}[i];
            }
        }
        this.tail[4].yaw += wave(t * 0.8F) * 0.12F * twitch;
    }

    /** Stunned: it reels where it stands, its arms give, its head hangs, and its tongue out of its mouth. */
    private void reel(float t) {
        float sway = wave(t * 0.13F), slow = wave(t * 0.09F + 0.8F);
        this.body.roll = sway * 0.05F;
        this.body.pivotY += 2.4F;
        this.head.pitch = 0.24F + slow * 0.05F;
        this.head.roll = sway * 0.12F;
        this.head.yaw = slow * 0.10F;
        this.jaw.pitch = 0.66F + slow * 0.05F;
        this.jaw.roll = sway * 0.09F;
        this.jaw.yaw = slow * 0.08F;
        this.head.pivotY += 4.0F;
        this.jaw.pivotY += 3.0F;
        this.tongue[0].pitch = -0.06F;
        this.tongue[1].pitch = 0.10F;
        this.tongue[2].pitch = 0.62F + slow * 0.08F;
        this.tongue[1].yaw = 0.22F + sway * 0.05F;
        this.tongue[2].yaw = 0.24F;
        for (int s = 0; s < 2; s++) {
            float side = s == 0 ? 1.0F : -1.0F;
            this.lids[s].yScale = 0.62F;
            this.arms[s].roll += side * (0.18F + sway * side * 0.05F);
            this.arms[s].pivotY += 2.4F;
            this.forearms[s].roll -= side * 0.30F;
            this.forearms[s].pitch -= 0.12F;
            this.paws[s].roll += side * 0.12F;
            this.paws[s].pitch += 0.12F;
            this.thighs[s].pivotY += 1.2F;
            this.thighs[s].pitch -= 0.16F;
            this.shins[s].pitch += 0.28F;
            this.pads[s].pitch -= 0.12F;
        }
        for (int i = 0; i < 4; i++) {
            this.lure[i].pitch += new float[]{0.30F, 0.26F, 0.06F, -0.10F}[i];
            this.lure[i].roll += sway * 0.08F;
        }
        for (int i = 0; i < 5; i++) {
            this.tail[i].pitch = new float[]{-0.40F, -0.16F, 0.20F, 0.24F, 0.12F}[i];
            this.tail[i].yaw = wave(t * 0.09F - i * 0.5F) * 0.10F;
        }
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
        this.root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
    }
}
