package com.windykindy49.dreamrift.deep.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.deep.entity.AnglerEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.math.MathHelper;

/**
 * The Angler. Its lower jaw is sunk in the ground up to the gums, so that its teeth stand out of the silt like the stakes of an old fence, and whoever goes in between them to its light is standing in the
 * mouth. The rest of the head leans back over it, open, and holds the light out on a rod that grows from its brow. Its fins are hands, and while it waits they knead the silt.
 */
public class AnglerModel extends SinglePartEntityModel<AnglerEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("deep_angler"), "main");
    /** How far the mouth stands open, in radians. */
    public static final float OPEN = 1.02F;
    private static final String[] SIDES = {"left", "right"}, RODS = {"rod", "rodb", "rodc", "rodd"};
    private final ModelPart root, all, head, line, body, back, stalk, fan, crest;
    private final ModelPart[] rods = new ModelPart[4], sails = new ModelPart[3], lids = new ModelPart[2], underlids = new ModelPart[2], arms = new ModelPart[2], hands = new ModelPart[2], fringes = new ModelPart[2];
    private final ModelPart[][] fingers = new ModelPart[2][5], webs = new ModelPart[2][4], cheeks = new ModelPart[2][3], tassels = new ModelPart[2][4];

    public AnglerModel(ModelPart part) {
        super(RenderLayer::getEntityCutoutNoCull);
        this.root = part;
        this.all = part.getChild("all");
        this.head = this.all.getChild("head");
        ModelPart on = this.head;
        for (int i = 0; i < 4; i++) {
            on = this.rods[i] = on.getChild(RODS[i]);
        }
        this.line = on.getChild("line");
        this.body = this.all.getChild("body");
        this.back = this.body.getChild("back");
        this.stalk = this.back.getChild("stalk");
        this.fan = this.stalk.getChild("fan");
        this.crest = this.back.getChild("crest");
        for (int i = 0; i < 3; i++) {
            this.sails[i] = this.body.getChild("sail_" + i);
        }
        for (int s = 0; s < 2; s++) {
            String side = "_" + SIDES[s];
            this.lids[s] = this.head.getChild("eyelid" + side);
            this.underlids[s] = this.head.getChild("underlid" + side);
            this.fringes[s] = this.head.getChild("fringe" + side);
            this.arms[s] = this.all.getChild("arm" + side);
            this.hands[s] = this.arms[s].getChild("hand" + side);
            for (int i = 0; i < 5; i++) {
                this.fingers[s][i] = this.hands[s].getChild("finger" + i + side);
                if (i < 4) {
                    this.webs[s][i] = this.hands[s].getChild("web" + i + side);
                    this.tassels[s][i] = this.body.getChild("tassel" + i + side);
                }
                if (i < 3) {
                    this.cheeks[s][i] = this.all.getChild("cheek" + i + side);
                }
            }
        }
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData all = root.addChild("all", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        // the lower jaw: only its rim shows over the silt; inside it there is no floor to be made out
        all.addChild("jaw", ModelPartBuilder.create().uv(229, 350).cuboid(-25.0F, 18.0F, -68.0F, 50.0F, 10.0F, 10.0F).uv(0, 81).cuboid(-28.0F, 23.4F, -62.0F, 56.0F, 5.0F, 66.0F).uv(0, 370).cuboid(-22.0F, 15.6F, -69.6F, 44.0F, 5.0F, 8.0F), ModelTransform.NONE);
        all.addChild("rim_left", ModelPartBuilder.create().uv(178, 86).cuboid(-6.0F, 0.0F, -60.0F, 10.0F, 10.0F, 66.0F).uv(0, 215).cuboid(-4.0F, -3.0F, -56.0F, 6.0F, 5.0F, 58.0F), ModelTransform.of(32.0F, 18.0F, -4.0F, 0.0F, 0.11F, 0.0F));
        all.addChild("rim_right", ModelPartBuilder.create().uv(178, 86).mirrored().cuboid(-4.0F, 0.0F, -60.0F, 10.0F, 10.0F, 66.0F).uv(0, 215).mirrored().cuboid(-2.0F, -3.0F, -56.0F, 6.0F, 5.0F, 58.0F), ModelTransform.of(-32.0F, 18.0F, -4.0F, 0.0F, -0.11F, 0.0F));
        all.addChild("stake0", ModelPartBuilder.create().uv(186, 170).cuboid(-1.5F, -4.0F, -1.5F, 3.0F, 6.0F, 3.0F).uv(12, 255).cuboid(-1.0F, -8.0F, -1.0F, 2.0F, 4.0F, 2.0F).uv(58, 58).cuboid(-0.5F, -12.0F, -0.8F, 1.0F, 4.0F, 1.0F).uv(222, 81).cuboid(-0.5F, -15.0F, -1.3F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-24.0F, 16.5F, -63.12F, 0.1F, 0.0F, -0.144F));
        all.addChild("stake1", ModelPartBuilder.create().uv(488, 0).cuboid(-2.0F, -7.0F, -2.0F, 4.0F, 9.0F, 4.0F).uv(154, 175).cuboid(-1.5F, -14.0F, -1.5F, 3.0F, 7.0F, 3.0F).uv(40, 152).cuboid(-1.0F, -20.0F, -1.3F, 2.0F, 6.0F, 2.0F).uv(62, 137).cuboid(-0.5F, -23.0F, -1.3F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-19.0F, 16.5F, -63.72F, 0.15F, 0.0F, -0.114F));
        all.addChild("stake2", ModelPartBuilder.create().uv(289, 141).cuboid(-1.5F, -3.0F, -1.5F, 3.0F, 5.0F, 3.0F).uv(452, 103).cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(488, 0).cuboid(-0.5F, -9.0F, -0.8F, 1.0F, 3.0F, 1.0F).uv(208, 55).cuboid(-0.5F, -11.0F, -1.3F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-13.0F, 16.5F, -64.44F, 0.2F, 0.0F, -0.078F));
        all.addChild("stake3", ModelPartBuilder.create().uv(154, 164).cuboid(-2.0F, -5.0F, -2.0F, 4.0F, 7.0F, 4.0F).uv(25, 234).cuboid(-1.5F, -10.0F, -1.5F, 3.0F, 5.0F, 3.0F).uv(236, 177).cuboid(-1.0F, -14.0F, -1.3F, 2.0F, 4.0F, 2.0F).uv(508, 0).cuboid(-0.5F, -17.0F, -1.3F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-8.0F, 16.5F, -65.04F, 0.1F, 0.0F, -0.048F));
        all.addChild("stake4", ModelPartBuilder.create().uv(264, 143).cuboid(-1.5F, -4.0F, -1.5F, 3.0F, 6.0F, 3.0F).uv(102, 224).cuboid(-1.0F, -8.0F, -1.0F, 2.0F, 4.0F, 2.0F).uv(488, 13).cuboid(-0.5F, -11.0F, -0.8F, 1.0F, 3.0F, 1.0F).uv(61, 109).cuboid(-0.5F, -12.0F, -1.3F, 1.0F, 1.0F, 1.0F), ModelTransform.of(4.5F, 16.5F, -65.46F, 0.15F, 0.0F, 0.027F));
        all.addChild("stake5", ModelPartBuilder.create().uv(476, 37).cuboid(-2.0F, -6.0F, -2.0F, 4.0F, 8.0F, 4.0F).uv(0, 236).cuboid(-1.5F, -12.0F, -1.5F, 3.0F, 6.0F, 3.0F).uv(504, 59).cuboid(-1.0F, -17.0F, -1.3F, 2.0F, 5.0F, 2.0F).uv(0, 190).cuboid(-0.5F, -20.0F, -1.3F, 1.0F, 3.0F, 1.0F), ModelTransform.of(10.0F, 16.5F, -64.8F, 0.2F, 0.0F, 0.06F));
        all.addChild("stake6", ModelPartBuilder.create().uv(0, 245).cuboid(-1.5F, -3.0F, -1.5F, 3.0F, 5.0F, 3.0F).uv(194, 194).cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(212, 55).cuboid(-0.5F, -8.0F, -0.8F, 1.0F, 2.0F, 1.0F).uv(216, 55).cuboid(-0.5F, -10.0F, -1.3F, 1.0F, 2.0F, 1.0F), ModelTransform.of(15.5F, 16.5F, -64.14F, 0.1F, 0.0F, 0.093F));
        all.addChild("stake7", ModelPartBuilder.create().uv(0, 0).cuboid(-2.0F, -8.0F, -2.0F, 4.0F, 10.0F, 4.0F).uv(283, 0).cuboid(-1.5F, -16.0F, -1.5F, 3.0F, 8.0F, 3.0F).uv(214, 103).cuboid(-1.0F, -22.0F, -1.3F, 2.0F, 6.0F, 2.0F).uv(508, 15).cuboid(-0.5F, -25.0F, -1.3F, 1.0F, 3.0F, 1.0F), ModelTransform.of(21.0F, 16.5F, -63.48F, 0.15F, 0.0F, 0.126F));
        all.addChild("post0_left", ModelPartBuilder.create().uv(16, 227).cuboid(-1.5F, -4.0F, -1.5F, 3.0F, 6.0F, 3.0F).uv(78, 231).cuboid(-1.0F, -8.0F, -1.0F, 2.0F, 4.0F, 2.0F).uv(60, 119).cuboid(-0.5F, -11.0F, -0.8F, 1.0F, 3.0F, 1.0F).uv(408, 0).cuboid(-0.5F, -14.0F, -1.3F, 1.0F, 3.0F, 1.0F), ModelTransform.of(26.033F, 16.0F, -58.0F, 0.05F, 0.0F, 0.13F));
        all.addChild("post0_right", ModelPartBuilder.create().uv(208, 137).cuboid(-1.5F, -5.0F, -1.5F, 3.0F, 7.0F, 3.0F).uv(55, 109).cuboid(-1.0F, -10.0F, -1.0F, 2.0F, 5.0F, 2.0F).uv(35, 0).cuboid(-0.5F, -14.0F, -0.8F, 1.0F, 4.0F, 1.0F).uv(408, 0).cuboid(-0.5F, -17.0F, -1.3F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-26.033F, 16.0F, -55.0F, 0.05F, 0.0F, -0.13F));
        all.addChild("post1_left", ModelPartBuilder.create().uv(16, 190).cuboid(-2.0F, -6.0F, -2.0F, 4.0F, 8.0F, 4.0F).uv(468, 70).cuboid(-1.5F, -12.0F, -1.5F, 3.0F, 6.0F, 3.0F).uv(246, 48).cuboid(-1.0F, -17.0F, -1.3F, 2.0F, 5.0F, 2.0F).uv(16, 9).cuboid(-0.5F, -21.0F, -1.3F, 1.0F, 4.0F, 1.0F), ModelTransform.of(26.8065F, 16.0F, -51.0F, 0.05F, 0.0F, 0.13F));
        all.addChild("post1_right", ModelPartBuilder.create().uv(16, 190).cuboid(-2.0F, -6.0F, -2.0F, 4.0F, 8.0F, 4.0F).uv(468, 70).cuboid(-1.5F, -12.0F, -1.5F, 3.0F, 6.0F, 3.0F).uv(246, 48).cuboid(-1.0F, -17.0F, -1.3F, 2.0F, 5.0F, 2.0F).uv(16, 9).cuboid(-0.5F, -21.0F, -1.3F, 1.0F, 4.0F, 1.0F), ModelTransform.of(-26.8065F, 16.0F, -48.0F, 0.05F, 0.0F, -0.13F));
        all.addChild("post2_left", ModelPartBuilder.create().uv(293, 132).cuboid(-1.5F, -4.0F, -1.5F, 3.0F, 6.0F, 3.0F).uv(186, 194).cuboid(-1.0F, -8.0F, -1.0F, 2.0F, 4.0F, 2.0F).uv(252, 60).cuboid(-0.5F, -11.0F, -0.8F, 1.0F, 3.0F, 1.0F).uv(192, 55).cuboid(-0.5F, -13.0F, -1.3F, 1.0F, 2.0F, 1.0F), ModelTransform.of(27.6905F, 16.0F, -43.0F, 0.05F, 0.0F, 0.13F));
        all.addChild("post2_right", ModelPartBuilder.create().uv(492, 68).cuboid(-1.5F, -3.0F, -1.5F, 3.0F, 5.0F, 3.0F).uv(245, 81).cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(216, 27).cuboid(-0.5F, -8.0F, -0.8F, 1.0F, 2.0F, 1.0F).uv(192, 55).cuboid(-0.5F, -10.0F, -1.3F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-27.6905F, 16.0F, -40.0F, 0.05F, 0.0F, -0.13F));
        all.addChild("post3_left", ModelPartBuilder.create().uv(0, 215).cuboid(-2.0F, -5.0F, -2.0F, 4.0F, 7.0F, 4.0F).uv(12, 236).cuboid(-1.5F, -10.0F, -1.5F, 3.0F, 5.0F, 3.0F).uv(472, 94).cuboid(-1.0F, -14.0F, -1.3F, 2.0F, 4.0F, 2.0F).uv(426, 0).cuboid(-0.5F, -17.0F, -1.3F, 1.0F, 3.0F, 1.0F), ModelTransform.of(28.464F, 16.0F, -36.0F, 0.05F, 0.0F, 0.13F));
        all.addChild("post3_right", ModelPartBuilder.create().uv(460, 37).cuboid(-2.0F, -6.0F, -2.0F, 4.0F, 8.0F, 4.0F).uv(28, 225).cuboid(-1.5F, -12.0F, -1.5F, 3.0F, 6.0F, 3.0F).uv(170, 152).cuboid(-1.0F, -17.0F, -1.3F, 2.0F, 5.0F, 2.0F).uv(426, 0).cuboid(-0.5F, -20.0F, -1.3F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-28.464F, 16.0F, -33.0F, 0.05F, 0.0F, -0.13F));
        all.addChild("post4_left", ModelPartBuilder.create().uv(178, 179).cuboid(-1.5F, -3.0F, -1.5F, 3.0F, 5.0F, 3.0F).uv(86, 231).cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(196, 55).cuboid(-0.5F, -8.0F, -0.8F, 1.0F, 2.0F, 1.0F).uv(282, 28).cuboid(-0.5F, -9.0F, -1.3F, 1.0F, 1.0F, 1.0F), ModelTransform.of(29.348F, 16.0F, -28.0F, 0.05F, 0.0F, 0.13F));
        all.addChild("post4_right", ModelPartBuilder.create().uv(178, 179).cuboid(-1.5F, -3.0F, -1.5F, 3.0F, 5.0F, 3.0F).uv(86, 231).cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(196, 55).cuboid(-0.5F, -8.0F, -0.8F, 1.0F, 2.0F, 1.0F).uv(282, 28).cuboid(-0.5F, -9.0F, -1.3F, 1.0F, 1.0F, 1.0F), ModelTransform.of(-29.348F, 16.0F, -25.0F, 0.05F, 0.0F, -0.13F));
        all.addChild("post5_left", ModelPartBuilder.create().uv(476, 49).cuboid(-2.0F, -5.0F, -2.0F, 4.0F, 7.0F, 4.0F).uv(464, 79).cuboid(-1.5F, -10.0F, -1.5F, 3.0F, 5.0F, 3.0F).uv(32, 248).cuboid(-1.0F, -14.0F, -1.3F, 2.0F, 4.0F, 2.0F).uv(0, 53).cuboid(-0.5F, -18.0F, -1.3F, 1.0F, 4.0F, 1.0F), ModelTransform.of(30.232F, 16.0F, -20.0F, 0.05F, 0.0F, 0.13F));
        all.addChild("post5_right", ModelPartBuilder.create().uv(460, 60).cuboid(-2.0F, -4.0F, -2.0F, 4.0F, 6.0F, 4.0F).uv(34, 241).cuboid(-1.5F, -8.0F, -1.5F, 3.0F, 4.0F, 3.0F).uv(32, 248).cuboid(-1.0F, -12.0F, -1.3F, 2.0F, 4.0F, 2.0F).uv(408, 11).cuboid(-0.5F, -15.0F, -1.3F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-30.232F, 16.0F, -17.0F, 0.05F, 0.0F, -0.13F));
        all.addChild("post6_left", ModelPartBuilder.create().uv(0, 253).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 4.0F, 3.0F).uv(200, 143).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 2.0F, 2.0F).uv(200, 55).cuboid(-0.5F, -6.0F, -0.8F, 1.0F, 2.0F, 1.0F).uv(204, 55).cuboid(-0.5F, -8.0F, -1.3F, 1.0F, 2.0F, 1.0F), ModelTransform.of(31.116F, 16.0F, -12.0F, 0.05F, 0.0F, 0.13F));
        all.addChild("post6_right", ModelPartBuilder.create().uv(317, 131).cuboid(-1.5F, -3.0F, -1.5F, 3.0F, 5.0F, 3.0F).uv(46, 245).cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(420, 11).cuboid(-0.5F, -9.0F, -0.8F, 1.0F, 3.0F, 1.0F).uv(204, 55).cuboid(-0.5F, -11.0F, -1.3F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-31.116F, 16.0F, -9.0F, 0.05F, 0.0F, -0.13F));
        all.addChild("inner0", ModelPartBuilder.create().uv(489, 76).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 4.0F, 3.0F).uv(12, 0).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 2.0F, 2.0F).uv(196, 27).cuboid(-0.5F, -6.0F, -0.8F, 1.0F, 2.0F, 1.0F).uv(200, 27).cuboid(-0.5F, -8.0F, -1.3F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-17.0F, 23.0F, -59.0F, -0.25F, 0.0F, 0.0F));
        all.addChild("inner1", ModelPartBuilder.create().uv(224, 170).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 4.0F, 3.0F).uv(12, 14).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 2.0F, 2.0F).uv(51, 16).cuboid(-0.5F, -5.0F, -0.8F, 1.0F, 1.0F, 1.0F).uv(52, 19).cuboid(-0.5F, -6.0F, -1.3F, 1.0F, 1.0F, 1.0F), ModelTransform.of(-9.0F, 23.0F, -61.0F, -0.25F, 0.0F, 0.0F));
        all.addChild("inner2", ModelPartBuilder.create().uv(70, 224).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 4.0F, 3.0F).uv(50, 143).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 2.0F, 2.0F).uv(204, 27).cuboid(-0.5F, -6.0F, -0.8F, 1.0F, 2.0F, 1.0F).uv(254, 9).cuboid(-0.5F, -7.0F, -1.3F, 1.0F, 1.0F, 1.0F), ModelTransform.of(1.0F, 23.0F, -61.5F, -0.25F, 0.0F, 0.0F));
        all.addChild("inner3", ModelPartBuilder.create().uv(314, 139).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 4.0F, 3.0F).uv(58, 143).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 2.0F, 2.0F).uv(258, 9).cuboid(-0.5F, -5.0F, -0.8F, 1.0F, 1.0F, 1.0F).uv(254, 28).cuboid(-0.5F, -6.0F, -1.3F, 1.0F, 1.0F, 1.0F), ModelTransform.of(11.0F, 23.0F, -61.0F, -0.25F, 0.0F, 0.0F));
        all.addChild("inner4", ModelPartBuilder.create().uv(178, 187).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 4.0F, 3.0F).uv(500, 0).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 2.0F, 2.0F).uv(208, 27).cuboid(-0.5F, -6.0F, -0.8F, 1.0F, 2.0F, 1.0F).uv(212, 27).cuboid(-0.5F, -8.0F, -1.3F, 1.0F, 2.0F, 1.0F), ModelTransform.of(18.0F, 23.0F, -58.0F, -0.25F, 0.0F, 0.0F));
        all.addChild("inner5", ModelPartBuilder.create().uv(464, 87).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 4.0F, 3.0F).uv(12, 190).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 2.0F, 2.0F).uv(292, 0).cuboid(-0.5F, -6.0F, -0.8F, 1.0F, 2.0F, 1.0F).uv(258, 28).cuboid(-0.5F, -7.0F, -1.3F, 1.0F, 1.0F, 1.0F), ModelTransform.of(25.0F, 23.0F, -47.0F, 0.0F, 0.0F, -0.3F));
        all.addChild("inner6", ModelPartBuilder.create().uv(12, 248).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 4.0F, 3.0F).uv(234, 116).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 2.0F, 2.0F).uv(61, 81).cuboid(-0.5F, -6.0F, -0.8F, 1.0F, 2.0F, 1.0F).uv(262, 28).cuboid(-0.5F, -7.0F, -1.3F, 1.0F, 1.0F, 1.0F), ModelTransform.of(-25.0F, 23.0F, -44.0F, 0.0F, 0.0F, 0.3F));
        all.addChild("inner7", ModelPartBuilder.create().uv(236, 170).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 4.0F, 3.0F).uv(472, 37).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 2.0F, 2.0F).uv(266, 28).cuboid(-0.5F, -5.0F, -0.8F, 1.0F, 1.0F, 1.0F).uv(270, 28).cuboid(-0.5F, -6.0F, -1.3F, 1.0F, 1.0F, 1.0F), ModelTransform.of(27.0F, 23.0F, -31.0F, 0.0F, 0.0F, -0.324F));
        all.addChild("inner8", ModelPartBuilder.create().uv(82, 224).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 4.0F, 3.0F).uv(488, 37).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 2.0F, 2.0F).uv(274, 28).cuboid(-0.5F, -5.0F, -0.8F, 1.0F, 1.0F, 1.0F).uv(278, 28).cuboid(-0.5F, -6.0F, -1.3F, 1.0F, 1.0F, 1.0F), ModelTransform.of(-27.0F, 23.0F, -30.0F, 0.0F, 0.0F, 0.324F));
        // the head over it, hinged at the back of the mouth; its teeth hang from it
        ModelPartData head = all.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-32.0F, -17.0F, -60.0F, 64.0F, 17.0F, 64.0F).uv(0, 152).cuboid(-26.0F, -29.0F, -47.0F, 52.0F, 13.0F, 50.0F).uv(260, 215).cuboid(-17.0F, -36.0F, -36.0F, 34.0F, 8.0F, 36.0F).uv(107, 362).cuboid(-26.0F, -12.0F, -67.0F, 52.0F, 12.0F, 9.0F).uv(0, 343).cuboid(-20.0F, -20.0F, -62.0F, 40.0F, 9.0F, 18.0F), ModelTransform.pivot(0.0F, 12.0F, 2.0F));
        head.addChild("lip_left", ModelPartBuilder.create().uv(140, 162).cuboid(-6.0F, -9.0F, -61.0F, 10.0F, 10.0F, 64.0F), ModelTransform.of(32.4F, 0.0F, 0.0F, 0.0F, 0.1F, 0.0F));
        head.addChild("lip_right", ModelPartBuilder.create().uv(140, 162).mirrored().cuboid(-4.0F, -9.0F, -61.0F, 10.0F, 10.0F, 64.0F), ModelTransform.of(-32.4F, 0.0F, 0.0F, 0.0F, -0.1F, 0.0F));
        head.addChild("temple_left", ModelPartBuilder.create().uv(236, 302).cuboid(-5.0F, -14.0F, -22.0F, 12.0F, 22.0F, 26.0F), ModelTransform.of(31.0F, -10.0F, -2.0F, 0.0F, 0.06F, 0.1F));
        head.addChild("temple_right", ModelPartBuilder.create().uv(236, 302).mirrored().cuboid(-7.0F, -14.0F, -22.0F, 12.0F, 22.0F, 26.0F), ModelTransform.of(-31.0F, -10.0F, -2.0F, 0.0F, -0.06F, -0.1F));
        head.addChild("hump_left", ModelPartBuilder.create().uv(192, 0).cuboid(-9.0F, -5.0F, -14.0F, 16.0F, 9.0F, 30.0F), ModelTransform.of(19.0F, -30.0F, -20.0F, 0.1F, 0.1F, 0.42F));
        head.addChild("hump_right", ModelPartBuilder.create().uv(192, 0).mirrored().cuboid(-7.0F, -5.0F, -14.0F, 16.0F, 9.0F, 30.0F), ModelTransform.of(-19.0F, -30.0F, -20.0F, 0.1F, -0.1F, -0.42F));
        ModelPartData peakLeft = head.addChild("peak_left", ModelPartBuilder.create().uv(254, 0).cuboid(-4.0F, -9.0F, -5.0F, 9.0F, 11.0F, 11.0F), ModelTransform.of(21.0F, -25.0F, -42.0F, 0.25F, 0.2F, 0.3F));
        ModelPartData peakRight = head.addChild("peak_right", ModelPartBuilder.create().uv(254, 0).mirrored().cuboid(-5.0F, -9.0F, -5.0F, 9.0F, 11.0F, 11.0F), ModelTransform.of(-21.0F, -25.0F, -42.0F, 0.25F, -0.2F, -0.3F));
        ModelPartData peakbLeft = peakLeft.addChild("peakb_left", ModelPartBuilder.create().uv(35, 0).cuboid(-2.5F, -8.0F, -3.0F, 6.0F, 9.0F, 7.0F), ModelTransform.of(0.5F, -7.5F, 0.5F, 0.34F, 0.0F, 0.1F));
        ModelPartData peakbRight = peakRight.addChild("peakb_right", ModelPartBuilder.create().uv(35, 0).mirrored().cuboid(-3.5F, -8.0F, -3.0F, 6.0F, 9.0F, 7.0F), ModelTransform.of(-0.5F, -7.5F, 0.5F, 0.34F, 0.0F, -0.1F));
        peakbLeft.addChild("peakc_left", ModelPartBuilder.create().uv(16, 215).cuboid(-1.5F, -7.0F, -1.5F, 3.0F, 8.0F, 4.0F), ModelTransform.of(0.5F, -7.0F, 0.0F, 0.34F, 0.0F, 0.1F));
        peakbRight.addChild("peakc_right", ModelPartBuilder.create().uv(16, 215).mirrored().cuboid(-1.5F, -7.0F, -1.5F, 3.0F, 8.0F, 4.0F), ModelTransform.of(-0.5F, -7.0F, 0.0F, 0.34F, 0.0F, -0.1F));
        head.addChild("eye_left", ModelPartBuilder.create().uv(192, 13).cuboid(-4.0F, -4.0F, -3.0F, 8.0F, 8.0F, 6.0F), ModelTransform.of(22.5F, -20.5F, -46.5F, 0.0F, -0.28F, 0.0F));
        head.addChild("eye_right", ModelPartBuilder.create().uv(192, 13).mirrored().cuboid(-4.0F, -4.0F, -3.0F, 8.0F, 8.0F, 6.0F), ModelTransform.of(-22.5F, -20.5F, -46.5F, 0.0F, 0.28F, 0.0F));
        head.addChild("eyelid_left", ModelPartBuilder.create().uv(0, 178).cuboid(-5.0F, -5.0F, -4.0F, 10.0F, 4.0F, 8.0F), ModelTransform.of(22.5F, -20.5F, -46.5F, 0.0F, -0.28F, 0.1F));
        head.addChild("eyelid_right", ModelPartBuilder.create().uv(0, 178).mirrored().cuboid(-5.0F, -5.0F, -4.0F, 10.0F, 4.0F, 8.0F), ModelTransform.of(-22.5F, -20.5F, -46.5F, 0.0F, 0.28F, -0.1F));
        head.addChild("underlid_left", ModelPartBuilder.create().uv(0, 53).cuboid(-5.0F, 2.0F, -4.0F, 10.0F, 4.0F, 7.0F), ModelTransform.of(22.5F, -20.5F, -46.5F, 0.0F, -0.28F, 0.0F));
        head.addChild("underlid_right", ModelPartBuilder.create().uv(0, 53).mirrored().cuboid(-5.0F, 2.0F, -4.0F, 10.0F, 4.0F, 7.0F), ModelTransform.of(-22.5F, -20.5F, -46.5F, 0.0F, 0.28F, 0.0F));
        head.addChild("nostril_left", ModelPartBuilder.create().uv(452, 70).cuboid(-2.0F, -4.0F, -2.0F, 4.0F, 5.0F, 4.0F), ModelTransform.of(9.0F, -19.0F, -60.0F, 0.5F, -0.2F, 0.2F));
        head.addChild("nostril_right", ModelPartBuilder.create().uv(452, 70).mirrored().cuboid(-2.0F, -4.0F, -2.0F, 4.0F, 5.0F, 4.0F), ModelTransform.of(-9.0F, -19.0F, -60.0F, 0.5F, 0.2F, -0.2F));
        head.addChild("fang0", ModelPartBuilder.create().uv(0, 190).cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F).uv(46, 215).cuboid(-1.5F, 6.0F, -1.5F, 3.0F, 6.0F, 3.0F).uv(54, 0).cuboid(-1.0F, 12.0F, -1.3F, 2.0F, 5.0F, 2.0F).uv(38, 4).cuboid(-0.5F, 17.0F, -1.3F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-22.0F, -1.0F, -61.86F, -0.12F, 0.0F, 0.088F));
        head.addChild("fang1", ModelPartBuilder.create().uv(305, 132).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 5.0F, 3.0F).uv(247, 39).cuboid(-1.0F, 3.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(0, 0).cuboid(-0.5F, 6.0F, -0.8F, 1.0F, 3.0F, 1.0F).uv(16, 18).cuboid(-0.5F, 9.0F, -1.3F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-16.0F, -1.0F, -62.58F, -0.16F, 0.0F, 0.064F));
        head.addChild("fang2", ModelPartBuilder.create().uv(0, 99).cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 9.0F, 4.0F).uv(43, 106).cuboid(-1.5F, 7.0F, -1.5F, 3.0F, 7.0F, 3.0F).uv(28, 152).cuboid(-1.0F, 14.0F, -1.3F, 2.0F, 6.0F, 2.0F).uv(16, 4).cuboid(-0.5F, 20.0F, -1.3F, 1.0F, 4.0F, 1.0F), ModelTransform.of(-10.5F, -1.0F, -63.24F, -0.2F, 0.0F, 0.042F));
        head.addChild("fang3", ModelPartBuilder.create().uv(492, 59).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 6.0F, 3.0F).uv(214, 13).cuboid(-1.0F, 4.0F, -1.0F, 2.0F, 4.0F, 2.0F).uv(0, 14).cuboid(-0.5F, 8.0F, -0.8F, 1.0F, 3.0F, 1.0F).uv(3, 57).cuboid(-0.5F, 11.0F, -1.3F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-4.5F, -1.0F, -63.96F, -0.12F, 0.0F, 0.018F));
        head.addChild("fang4", ModelPartBuilder.create().uv(460, 49).cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 7.0F, 4.0F).uv(154, 185).cuboid(-1.5F, 5.0F, -1.5F, 3.0F, 5.0F, 3.0F).uv(312, 146).cuboid(-1.0F, 10.0F, -1.3F, 2.0F, 4.0F, 2.0F).uv(0, 99).cuboid(-0.5F, 14.0F, -1.3F, 1.0F, 3.0F, 1.0F), ModelTransform.of(1.0F, -1.0F, -64.38F, -0.16F, 0.0F, -0.004F));
        head.addChild("fang5", ModelPartBuilder.create().uv(40, 225).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 5.0F, 3.0F).uv(237, 81).cuboid(-1.0F, 3.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(36, 53).cuboid(-0.5F, 6.0F, -0.8F, 1.0F, 2.0F, 1.0F).uv(192, 27).cuboid(-0.5F, 8.0F, -1.3F, 1.0F, 2.0F, 1.0F), ModelTransform.of(7.0F, -1.0F, -63.66F, -0.2F, 0.0F, -0.028F));
        head.addChild("fang6", ModelPartBuilder.create().uv(408, 11).cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 9.0F, 4.0F).uv(284, 28).cuboid(-1.5F, 7.0F, -1.5F, 3.0F, 7.0F, 3.0F).uv(43, 99).cuboid(-1.0F, 14.0F, -1.3F, 2.0F, 5.0F, 2.0F).uv(12, 99).cuboid(-0.5F, 19.0F, -1.3F, 1.0F, 3.0F, 1.0F), ModelTransform.of(13.0F, -1.0F, -62.94F, -0.12F, 0.0F, -0.052F));
        head.addChild("fang7", ModelPartBuilder.create().uv(312, 122).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 6.0F, 3.0F).uv(94, 224).cuboid(-1.0F, 4.0F, -1.0F, 2.0F, 4.0F, 2.0F).uv(252, 44).cuboid(-0.5F, 8.0F, -0.8F, 1.0F, 3.0F, 1.0F).uv(60, 0).cuboid(-0.5F, 11.0F, -1.3F, 1.0F, 1.0F, 1.0F), ModelTransform.of(18.5F, -1.0F, -62.28F, -0.16F, 0.0F, -0.074F));
        head.addChild("fang8", ModelPartBuilder.create().uv(264, 122).cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 7.0F, 4.0F).uv(276, 143).cuboid(-1.5F, 5.0F, -1.5F, 3.0F, 5.0F, 3.0F).uv(320, 146).cuboid(-1.0F, 10.0F, -1.3F, 2.0F, 4.0F, 2.0F).uv(62, 115).cuboid(-0.5F, 14.0F, -1.3F, 1.0F, 3.0F, 1.0F), ModelTransform.of(23.5F, -1.0F, -61.68F, -0.2F, 0.0F, -0.094F));
        head.addChild("tusk0_left", ModelPartBuilder.create().uv(32, 186).cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 9.0F, 4.0F).uv(280, 133).cuboid(-1.5F, 7.0F, -1.5F, 3.0F, 7.0F, 3.0F).uv(0, 178).cuboid(-1.0F, 14.0F, -1.3F, 2.0F, 6.0F, 2.0F).uv(222, 116).cuboid(-0.5F, 20.0F, -1.3F, 1.0F, 3.0F, 1.0F), ModelTransform.of(26.2F, -1.0F, -54.0F, 0.0F, 0.0F, -0.1F));
        head.addChild("tusk0_right", ModelPartBuilder.create().uv(154, 152).cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F).uv(166, 178).cuboid(-1.5F, 6.0F, -1.5F, 3.0F, 6.0F, 3.0F).uv(24, 248).cuboid(-1.0F, 12.0F, -1.3F, 2.0F, 5.0F, 2.0F).uv(222, 116).cuboid(-0.5F, 17.0F, -1.3F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-26.2F, -1.0F, -51.0F, 0.0F, 0.0F, 0.1F));
        head.addChild("tusk1_left", ModelPartBuilder.create().uv(302, 140).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 5.0F, 3.0F).uv(500, 87).cuboid(-1.0F, 3.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(508, 19).cuboid(-0.5F, 6.0F, -0.8F, 1.0F, 3.0F, 1.0F).uv(220, 55).cuboid(-0.5F, 9.0F, -1.3F, 1.0F, 2.0F, 1.0F), ModelTransform.of(26.9F, -1.0F, -47.0F, 0.0F, 0.0F, -0.1F));
        head.addChild("tusk1_right", ModelPartBuilder.create().uv(302, 140).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 5.0F, 3.0F).uv(500, 87).cuboid(-1.0F, 3.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(508, 19).cuboid(-0.5F, 6.0F, -0.8F, 1.0F, 3.0F, 1.0F).uv(220, 55).cuboid(-0.5F, 9.0F, -1.3F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-26.9F, -1.0F, -44.0F, 0.0F, 0.0F, 0.1F));
        head.addChild("tusk2_left", ModelPartBuilder.create().uv(280, 122).cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 7.0F, 4.0F).uv(37, 233).cuboid(-1.5F, 5.0F, -1.5F, 3.0F, 5.0F, 3.0F).uv(0, 260).cuboid(-1.0F, 10.0F, -1.3F, 2.0F, 4.0F, 2.0F).uv(460, 37).cuboid(-0.5F, 14.0F, -1.3F, 1.0F, 3.0F, 1.0F), ModelTransform.of(27.7F, -1.0F, -39.0F, 0.0F, 0.0F, -0.1F));
        head.addChild("tusk2_right", ModelPartBuilder.create().uv(492, 37).cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F).uv(452, 79).cuboid(-1.5F, 6.0F, -1.5F, 3.0F, 6.0F, 3.0F).uv(248, 170).cuboid(-1.0F, 12.0F, -1.3F, 2.0F, 5.0F, 2.0F).uv(460, 37).cuboid(-0.5F, 17.0F, -1.3F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-27.7F, -1.0F, -36.0F, 0.0F, 0.0F, 0.1F));
        head.addChild("tusk3_left", ModelPartBuilder.create().uv(480, 70).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 6.0F, 3.0F).uv(488, 90).cuboid(-1.0F, 4.0F, -1.0F, 2.0F, 4.0F, 2.0F).uv(28, 190).cuboid(-0.5F, 8.0F, -0.8F, 1.0F, 3.0F, 1.0F).uv(252, 48).cuboid(-0.5F, 11.0F, -1.3F, 1.0F, 1.0F, 1.0F), ModelTransform.of(28.5F, -1.0F, -31.0F, 0.0F, 0.0F, -0.1F));
        head.addChild("tusk3_right", ModelPartBuilder.create().uv(452, 88).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 5.0F, 3.0F).uv(480, 94).cuboid(-1.0F, 3.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(228, 61).cuboid(-0.5F, 6.0F, -0.8F, 1.0F, 2.0F, 1.0F).uv(252, 48).cuboid(-0.5F, 8.0F, -1.3F, 1.0F, 1.0F, 1.0F), ModelTransform.of(-28.5F, -1.0F, -28.0F, 0.0F, 0.0F, 0.1F));
        head.addChild("tusk4_left", ModelPartBuilder.create().uv(170, 168).cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 6.0F, 4.0F).uv(166, 195).cuboid(-1.5F, 4.0F, -1.5F, 3.0F, 4.0F, 3.0F).uv(40, 248).cuboid(-1.0F, 8.0F, -1.3F, 2.0F, 3.0F, 2.0F).uv(218, 124).cuboid(-0.5F, 11.0F, -1.3F, 1.0F, 3.0F, 1.0F), ModelTransform.of(29.2F, -1.0F, -24.0F, 0.0F, 0.0F, -0.1F));
        head.addChild("tusk4_right", ModelPartBuilder.create().uv(170, 168).cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 6.0F, 4.0F).uv(166, 195).cuboid(-1.5F, 4.0F, -1.5F, 3.0F, 4.0F, 3.0F).uv(40, 248).cuboid(-1.0F, 8.0F, -1.3F, 2.0F, 3.0F, 2.0F).uv(218, 124).cuboid(-0.5F, 11.0F, -1.3F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-29.2F, -1.0F, -21.0F, 0.0F, 0.0F, 0.1F));
        head.addChild("tusk5_left", ModelPartBuilder.create().uv(190, 187).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 4.0F, 3.0F).uv(472, 49).cuboid(-1.0F, 2.0F, -1.0F, 2.0F, 2.0F, 2.0F).uv(232, 61).cuboid(-0.5F, 4.0F, -0.8F, 1.0F, 2.0F, 1.0F).uv(236, 61).cuboid(-0.5F, 6.0F, -1.3F, 1.0F, 2.0F, 1.0F), ModelTransform.of(30.0F, -1.0F, -16.0F, 0.0F, 0.0F, -0.1F));
        head.addChild("tusk5_right", ModelPartBuilder.create().uv(154, 193).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 5.0F, 3.0F).uv(20, 255).cuboid(-1.0F, 3.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(44, 186).cuboid(-0.5F, 6.0F, -0.8F, 1.0F, 3.0F, 1.0F).uv(236, 61).cuboid(-0.5F, 9.0F, -1.3F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-30.0F, -1.0F, -13.0F, 0.0F, 0.0F, 0.1F));
        head.addChild("under0", ModelPartBuilder.create().uv(476, 87).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 4.0F, 3.0F).uv(276, 122).cuboid(-1.0F, 2.0F, -1.0F, 2.0F, 2.0F, 2.0F).uv(0, 144).cuboid(-0.5F, 4.0F, -0.8F, 1.0F, 2.0F, 1.0F).uv(240, 61).cuboid(-0.5F, 6.0F, -1.3F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-15.0F, -1.0F, -56.0F, 0.2F, 0.0F, 0.0F));
        head.addChild("under1", ModelPartBuilder.create().uv(488, 83).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 4.0F, 3.0F).uv(12, 215).cuboid(-1.0F, 2.0F, -1.0F, 2.0F, 2.0F, 2.0F).uv(283, 38).cuboid(-0.5F, 4.0F, -0.8F, 1.0F, 1.0F, 1.0F).uv(287, 38).cuboid(-0.5F, 5.0F, -1.3F, 1.0F, 1.0F, 1.0F), ModelTransform.of(-5.0F, -1.0F, -58.0F, 0.2F, 0.0F, 0.0F));
        head.addChild("under2", ModelPartBuilder.create().uv(46, 238).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 4.0F, 3.0F).uv(488, 49).cuboid(-1.0F, 2.0F, -1.0F, 2.0F, 2.0F, 2.0F).uv(4, 144).cuboid(-0.5F, 4.0F, -0.8F, 1.0F, 2.0F, 1.0F).uv(291, 38).cuboid(-0.5F, 6.0F, -1.3F, 1.0F, 1.0F, 1.0F), ModelTransform.of(5.0F, -1.0F, -58.0F, 0.2F, 0.0F, 0.0F));
        head.addChild("under3", ModelPartBuilder.create().uv(452, 96).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 4.0F, 3.0F).uv(26, 215).cuboid(-1.0F, 2.0F, -1.0F, 2.0F, 2.0F, 2.0F).uv(244, 61).cuboid(-0.5F, 4.0F, -0.8F, 1.0F, 2.0F, 1.0F).uv(408, 4).cuboid(-0.5F, 6.0F, -1.3F, 1.0F, 1.0F, 1.0F), ModelTransform.of(15.0F, -1.0F, -56.0F, 0.2F, 0.0F, 0.0F));
        head.addChild("under4", ModelPartBuilder.create().uv(500, 80).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 4.0F, 3.0F).uv(292, 122).cuboid(-1.0F, 2.0F, -1.0F, 2.0F, 2.0F, 2.0F).uv(8, 144).cuboid(-0.5F, 4.0F, -0.8F, 1.0F, 2.0F, 1.0F).uv(12, 144).cuboid(-0.5F, 6.0F, -1.3F, 1.0F, 1.0F, 1.0F), ModelTransform.of(24.0F, -1.0F, -44.0F, 0.0F, 0.0F, 0.0F));
        head.addChild("under5", ModelPartBuilder.create().uv(224, 177).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 4.0F, 3.0F).uv(472, 60).cuboid(-1.0F, 2.0F, -1.0F, 2.0F, 2.0F, 2.0F).uv(248, 61).cuboid(-0.5F, 4.0F, -0.8F, 1.0F, 2.0F, 1.0F).uv(16, 144).cuboid(-0.5F, 6.0F, -1.3F, 1.0F, 1.0F, 1.0F), ModelTransform.of(-24.0F, -1.0F, -42.0F, 0.0F, 0.0F, 0.0F));
        // skin that hangs in fringes from its lips and its flanks
        head.addChild("fringe_left", ModelPartBuilder.create().uv(224, 106).cuboid(0.0F, 0.0F, -56.0F, 0.0F, 8.0F, 56.0F), ModelTransform.of(36.6F, 0.0F, -2.0F, 0.0F, 0.1F, -0.12F));
        head.addChild("fringe_right", ModelPartBuilder.create().uv(224, 106).mirrored().cuboid(0.0F, 0.0F, -56.0F, 0.0F, 8.0F, 56.0F), ModelTransform.of(-36.6F, 0.0F, -2.0F, 0.0F, -0.1F, 0.12F));
        head.addChild("forelock", ModelPartBuilder.create().uv(408, 30).cuboid(-24.0F, 0.0F, 0.0F, 48.0F, 7.0F, 0.0F), ModelTransform.of(0.0F, 0.0F, -67.3F, 0.0F, 0.0F, 0.0F));
        all.addChild("beard_left", ModelPartBuilder.create().uv(70, 159).cuboid(0.0F, -9.0F, -54.0F, 0.0F, 9.0F, 56.0F), ModelTransform.of(37.0F, 19.0F, -4.0F, 0.0F, 0.11F, 0.16F));
        all.addChild("beard_right", ModelPartBuilder.create().uv(70, 159).mirrored().cuboid(0.0F, -9.0F, -54.0F, 0.0F, 9.0F, 56.0F), ModelTransform.of(-37.0F, 19.0F, -4.0F, 0.0F, -0.11F, -0.16F));
        // the skin of its cheeks, stretched between the jaws as long as it gapes
        all.addChild("cheek0_left", ModelPartBuilder.create().uv(264, 38).cuboid(0.0F, -9.0F, -46.0F, 0.0F, 18.0F, 48.0F), ModelTransform.of(30.5F, 13.0F, 0.0F, -0.17F, 0.09F, 0.0F));
        all.addChild("cheek0_right", ModelPartBuilder.create().uv(264, 38).mirrored().cuboid(0.0F, -9.0F, -46.0F, 0.0F, 18.0F, 48.0F), ModelTransform.of(-30.5F, 13.0F, 0.0F, -0.17F, -0.09F, 0.0F));
        all.addChild("cheek1_left", ModelPartBuilder.create().uv(264, 56).cuboid(0.0F, -9.0F, -46.0F, 0.0F, 18.0F, 48.0F), ModelTransform.of(30.1F, 13.0F, 0.0F, -0.51F, 0.09F, 0.0F));
        all.addChild("cheek1_right", ModelPartBuilder.create().uv(264, 56).mirrored().cuboid(0.0F, -9.0F, -46.0F, 0.0F, 18.0F, 48.0F), ModelTransform.of(-30.1F, 13.0F, 0.0F, -0.51F, -0.09F, 0.0F));
        all.addChild("cheek2_left", ModelPartBuilder.create().uv(164, 188).cuboid(0.0F, -9.0F, -46.0F, 0.0F, 18.0F, 48.0F), ModelTransform.of(29.7F, 13.0F, 0.0F, -0.85F, 0.09F, 0.0F));
        all.addChild("cheek2_right", ModelPartBuilder.create().uv(164, 188).mirrored().cuboid(0.0F, -9.0F, -46.0F, 0.0F, 18.0F, 48.0F), ModelTransform.of(-29.7F, 13.0F, 0.0F, -0.85F, -0.09F, 0.0F));
        // the rod grows out of its brow, over the mouth, and lets the line down before the teeth
        ModelPartData rod = head.addChild("rod", ModelPartBuilder.create().uv(222, 81).cuboid(-2.5F, -27.0F, -2.5F, 5.0F, 30.0F, 5.0F).uv(225, 48).cuboid(-3.5F, -3.0F, -3.5F, 7.0F, 6.0F, 7.0F), ModelTransform.of(0.0F, -36.0F, -20.0F, 1.37F, 0.0F, 0.0F));
        ModelPartData rodb = rod.addChild("rodb", ModelPartBuilder.create().uv(222, 116).cuboid(-2.0F, -26.0F, -2.0F, 4.0F, 27.0F, 4.0F), ModelTransform.of(0.0F, -26.5F, 0.0F, 0.6F, 0.0F, 0.0F));
        ModelPartData rodc = rodb.addChild("rodc", ModelPartBuilder.create().uv(52, 81).cuboid(-1.5F, -24.0F, -1.5F, 3.0F, 25.0F, 3.0F), ModelTransform.of(0.0F, -25.5F, 0.0F, 0.55F, 0.0F, 0.0F));
        ModelPartData rodd = rodc.addChild("rodd", ModelPartBuilder.create().uv(214, 81).cuboid(-1.0F, -19.0F, -1.0F, 2.0F, 20.0F, 2.0F).uv(52, 53).cuboid(-1.5F, -20.0F, -1.5F, 3.0F, 2.0F, 3.0F), ModelTransform.of(0.0F, -23.5F, 0.0F, 0.45F, 0.0F, 0.0F));
        ModelPartData line = rodd.addChild("line", ModelPartBuilder.create().uv(448, 37).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 68.0F, 1.0F), ModelTransform.of(0.0F, -18.6F, 0.0F, -2.0F, 0.0F, 0.0F));
        ModelPartData bulb = line.addChild("bulb", ModelPartBuilder.create().uv(27, 53).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F), ModelTransform.pivot(0.0F, 66.0F, 0.0F));
        bulb.addChild("hair_0", ModelPartBuilder.create().uv(254, 0).cuboid(-2.5F, 0.0F, 0.0F, 5.0F, 9.0F, 0.0F), ModelTransform.of(1.4F, 2.4F, 0.0F, 0.32F, 0.0F, 0.0F));
        bulb.addChild("hair_1", ModelPartBuilder.create().uv(254, 0).cuboid(-2.5F, 0.0F, 0.0F, 5.0F, 9.0F, 0.0F), ModelTransform.of(-1.4F, 2.4F, 0.6F, 0.32F, 2.2F, 0.0F));
        bulb.addChild("hair_2", ModelPartBuilder.create().uv(254, 0).cuboid(-2.5F, 0.0F, 0.0F, 5.0F, 9.0F, 0.0F), ModelTransform.of(0.0F, 2.4F, -1.4F, 0.32F, 4.1F, 0.0F));
        // what is behind it, going back into the dark: a sack of a body, a crooked sail, a tail
        ModelPartData body = all.addChild("body", ModelPartBuilder.create().uv(256, 0).cuboid(-28.0F, -24.0F, -4.0F, 56.0F, 46.0F, 40.0F).uv(224, 170).cuboid(-21.0F, -32.0F, -2.0F, 42.0F, 9.0F, 36.0F).uv(344, 160).cuboid(-24.0F, 20.0F, 0.0F, 48.0F, 5.0F, 34.0F), ModelTransform.of(0.0F, 2.0F, 8.0F, -0.06F, 0.0F, 0.0F));
        body.addChild("flank_left", ModelPartBuilder.create().uv(178, 258).cuboid(-4.0F, -14.0F, -14.0F, 10.0F, 30.0F, 32.0F), ModelTransform.of(28.0F, -2.0F, 16.0F, 0.0F, 0.0F, 0.06F));
        body.addChild("flank_right", ModelPartBuilder.create().uv(178, 258).mirrored().cuboid(-6.0F, -14.0F, -14.0F, 10.0F, 30.0F, 32.0F), ModelTransform.of(-28.0F, -2.0F, 16.0F, 0.0F, 0.0F, -0.06F));
        ModelPartData back = body.addChild("back", ModelPartBuilder.create().uv(330, 86).cuboid(-20.0F, -19.0F, 0.0F, 40.0F, 38.0F, 36.0F).uv(364, 199).cuboid(-14.0F, -25.0F, -2.0F, 28.0F, 8.0F, 32.0F), ModelTransform.of(0.0F, 1.0F, 33.0F, 0.05F, 0.0F, 0.0F));
        ModelPartData stalk = back.addChild("stalk", ModelPartBuilder.create().uv(376, 239).cuboid(-9.0F, -11.0F, 0.0F, 18.0F, 22.0F, 24.0F), ModelTransform.pivot(0.0F, 0.0F, 33.0F));
        stalk.addChild("fan", ModelPartBuilder.create().uv(0, 242).cuboid(0.0F, -28.0F, 0.0F, 0.0F, 56.0F, 36.0F).uv(28, 152).cuboid(-1.0F, -13.0F, 0.0F, 2.0F, 26.0F, 8.0F), ModelTransform.pivot(0.0F, 0.0F, 20.0F));
        body.addChild("sail_0", ModelPartBuilder.create().uv(178, 67).cuboid(0.0F, -27.0F, 0.0F, 0.0F, 30.0F, 14.0F).uv(56, 16).cuboid(-1.0F, -32.0F, -2.0F, 2.0F, 35.0F, 2.0F), ModelTransform.of(0.0F, -31.0F, 2.0F, -0.5F, 0.0F, 0.0F));
        body.addChild("sail_1", ModelPartBuilder.create().uv(0, 138).cuboid(0.0F, -23.0F, 0.0F, 0.0F, 26.0F, 14.0F).uv(452, 37).cuboid(-1.0F, -28.0F, -2.0F, 2.0F, 31.0F, 2.0F), ModelTransform.of(0.0F, -31.0F, 13.0F, -0.62F, 0.0F, 0.0F));
        body.addChild("sail_2", ModelPartBuilder.create().uv(0, 110).cuboid(0.0F, -17.0F, 0.0F, 0.0F, 20.0F, 14.0F).uv(206, 81).cuboid(-1.0F, -22.0F, -2.0F, 2.0F, 25.0F, 2.0F), ModelTransform.of(0.0F, -30.0F, 24.0F, -0.74F, 0.0F, 0.0F));
        back.addChild("crest", ModelPartBuilder.create().uv(0, 55).cuboid(0.0F, -16.0F, 0.0F, 0.0F, 18.0F, 26.0F), ModelTransform.of(0.0F, -23.0F, 6.0F, -0.16F, 0.0F, 0.0F));
        back.addChild("anal", ModelPartBuilder.create().uv(192, 19).cuboid(0.0F, -2.0F, 0.0F, 0.0F, 16.0F, 20.0F), ModelTransform.of(0.0F, 17.0F, 12.0F, 0.16F, 0.0F, 0.0F));
        // its fins are hands: it stands on them, and they knead the silt
        ModelPartData armLeft = all.addChild("arm_left", ModelPartBuilder.create().uv(429, 297).cuboid(-6.0F, -7.0F, -8.0F, 20.0F, 14.0F, 17.0F), ModelTransform.of(31.0F, 9.0F, 26.0F, 0.0F, 0.45F, 0.42F));
        ModelPartData armRight = all.addChild("arm_right", ModelPartBuilder.create().uv(429, 297).mirrored().cuboid(-14.0F, -7.0F, -8.0F, 20.0F, 14.0F, 17.0F), ModelTransform.of(-31.0F, 9.0F, 26.0F, 0.0F, -0.45F, -0.42F));
        ModelPartData handLeft = armLeft.addChild("hand_left", ModelPartBuilder.create().uv(0, 99).cuboid(-3.0F, -4.0F, -8.0F, 13.0F, 8.0F, 17.0F), ModelTransform.of(13.0F, 1.0F, 0.0F, 0.0F, 0.1F, -0.1F));
        ModelPartData handRight = armRight.addChild("hand_right", ModelPartBuilder.create().uv(0, 99).mirrored().cuboid(-10.0F, -4.0F, -8.0F, 13.0F, 8.0F, 17.0F), ModelTransform.of(-13.0F, 1.0F, 0.0F, 0.0F, -0.1F, 0.1F));
        handLeft.addChild("finger0_left", ModelPartBuilder.create().uv(178, 137).cuboid(-2.0F, -1.5F, -1.5F, 12.0F, 3.0F, 3.0F).uv(35, 16).cuboid(10.0F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F), ModelTransform.of(9.0F, 1.4F, -6.0F, 0.0F, 0.85F, 0.1F));
        handRight.addChild("finger0_right", ModelPartBuilder.create().uv(178, 137).mirrored().cuboid(-10.0F, -1.5F, -1.5F, 12.0F, 3.0F, 3.0F).uv(35, 16).mirrored().cuboid(-17.0F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F), ModelTransform.of(-9.0F, 1.4F, -6.0F, 0.0F, -0.85F, -0.1F));
        handLeft.addChild("web0_left", ModelPartBuilder.create().uv(179, 0).cuboid(0.0F, 0.0F, 0.0F, 15.0F, 0.0F, 13.0F), ModelTransform.of(9.0F, 1.7F, -6.0F, 0.0F, 0.8F, 0.1F));
        handRight.addChild("web0_right", ModelPartBuilder.create().uv(179, 0).mirrored().cuboid(-15.0F, 0.0F, 0.0F, 15.0F, 0.0F, 13.0F), ModelTransform.of(-9.0F, 1.7F, -6.0F, 0.0F, -0.8F, -0.1F));
        handLeft.addChild("finger1_left", ModelPartBuilder.create().uv(192, 58).cuboid(-2.0F, -1.5F, -1.5F, 15.0F, 3.0F, 3.0F).uv(178, 143).cuboid(13.0F, -1.0F, -1.0F, 9.0F, 2.0F, 2.0F), ModelTransform.of(9.0F, 1.4F, -3.0F, 0.0F, 0.45F, 0.1F));
        handRight.addChild("finger1_right", ModelPartBuilder.create().uv(192, 58).mirrored().cuboid(-13.0F, -1.5F, -1.5F, 15.0F, 3.0F, 3.0F).uv(178, 143).mirrored().cuboid(-22.0F, -1.0F, -1.0F, 9.0F, 2.0F, 2.0F), ModelTransform.of(-9.0F, 1.4F, -3.0F, 0.0F, -0.45F, -0.1F));
        handLeft.addChild("web1_left", ModelPartBuilder.create().uv(165, 124).cuboid(0.0F, 0.0F, 0.0F, 20.0F, 0.0F, 13.0F), ModelTransform.of(9.0F, 1.9F, -3.0F, 0.0F, 0.4F, 0.1F));
        handRight.addChild("web1_right", ModelPartBuilder.create().uv(165, 124).mirrored().cuboid(-20.0F, 0.0F, 0.0F, 20.0F, 0.0F, 13.0F), ModelTransform.of(-9.0F, 1.9F, -3.0F, 0.0F, -0.4F, -0.1F));
        handLeft.addChild("finger2_left", ModelPartBuilder.create().uv(254, 22).cuboid(-2.0F, -1.5F, -1.5F, 16.0F, 3.0F, 3.0F).uv(26, 143).cuboid(14.0F, -1.0F, -1.0F, 10.0F, 2.0F, 2.0F), ModelTransform.of(9.0F, 1.4F, 0.0F, 0.0F, 0.05F, 0.1F));
        handRight.addChild("finger2_right", ModelPartBuilder.create().uv(254, 22).mirrored().cuboid(-14.0F, -1.5F, -1.5F, 16.0F, 3.0F, 3.0F).uv(26, 143).mirrored().cuboid(-24.0F, -1.0F, -1.0F, 10.0F, 2.0F, 2.0F), ModelTransform.of(-9.0F, 1.4F, 0.0F, 0.0F, -0.05F, -0.1F));
        handLeft.addChild("web2_left", ModelPartBuilder.create().uv(165, 111).cuboid(0.0F, 0.0F, 0.0F, 22.0F, 0.0F, 13.0F), ModelTransform.of(9.0F, 2.1F, 0.0F, 0.0F, 0.0F, 0.1F));
        handRight.addChild("web2_right", ModelPartBuilder.create().uv(165, 111).mirrored().cuboid(-22.0F, 0.0F, 0.0F, 22.0F, 0.0F, 13.0F), ModelTransform.of(-9.0F, 2.1F, 0.0F, 0.0F, 0.0F, -0.1F));
        handLeft.addChild("finger3_left", ModelPartBuilder.create().uv(28, 137).cuboid(-2.0F, -1.5F, -1.5F, 14.0F, 3.0F, 3.0F).uv(10, 244).cuboid(12.0F, -1.0F, -1.0F, 9.0F, 2.0F, 2.0F), ModelTransform.of(9.0F, 1.4F, 3.0F, 0.0F, -0.35F, 0.1F));
        handRight.addChild("finger3_right", ModelPartBuilder.create().uv(28, 137).mirrored().cuboid(-12.0F, -1.5F, -1.5F, 14.0F, 3.0F, 3.0F).uv(10, 244).mirrored().cuboid(-21.0F, -1.0F, -1.0F, 9.0F, 2.0F, 2.0F), ModelTransform.of(-9.0F, 1.4F, 3.0F, 0.0F, 0.35F, -0.1F));
        handLeft.addChild("web3_left", ModelPartBuilder.create().uv(15, 124).cuboid(0.0F, 0.0F, 0.0F, 19.0F, 0.0F, 13.0F), ModelTransform.of(9.0F, 2.3F, 3.0F, 0.0F, -0.4F, 0.1F));
        handRight.addChild("web3_right", ModelPartBuilder.create().uv(15, 124).mirrored().cuboid(-19.0F, 0.0F, 0.0F, 19.0F, 0.0F, 13.0F), ModelTransform.of(-9.0F, 2.3F, 3.0F, 0.0F, 0.4F, -0.1F));
        handLeft.addChild("finger4_left", ModelPartBuilder.create().uv(167, 162).cuboid(-2.0F, -1.5F, -1.5F, 11.0F, 3.0F, 3.0F).uv(0, 112).cuboid(9.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F), ModelTransform.of(9.0F, 1.4F, 6.0F, 0.0F, -0.8F, 0.1F));
        handRight.addChild("finger4_right", ModelPartBuilder.create().uv(167, 162).mirrored().cuboid(-9.0F, -1.5F, -1.5F, 11.0F, 3.0F, 3.0F).uv(0, 112).mirrored().cuboid(-15.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F), ModelTransform.of(-9.0F, 1.4F, 6.0F, 0.0F, 0.8F, -0.1F));
        body.addChild("chamfer_left", ModelPartBuilder.create().uv(33, 295).cuboid(-12.0F, -4.0F, -3.0F, 24.0F, 9.0F, 39.0F), ModelTransform.of(20.4F, -20.5F, 0.0F, 0.0F, 0.0F, 1.02F));
        body.addChild("chamfer_right", ModelPartBuilder.create().uv(33, 295).mirrored().cuboid(-12.0F, -4.0F, -3.0F, 24.0F, 9.0F, 39.0F), ModelTransform.of(-20.4F, -20.5F, 0.0F, 0.0F, 0.0F, -1.02F));
        body.addChild("chamfer1_left", ModelPartBuilder.create().uv(125, 320).cuboid(-9.0F, -4.0F, 0.0F, 18.0F, 8.0F, 34.0F), ModelTransform.of(24.6F, 15.5F, 1.0F, 0.0F, 0.0F, 2.25F));
        body.addChild("chamfer1_right", ModelPartBuilder.create().uv(125, 320).mirrored().cuboid(-9.0F, -4.0F, 0.0F, 18.0F, 8.0F, 34.0F), ModelTransform.of(-24.6F, 15.5F, 1.0F, 0.0F, 0.0F, -2.25F));
        back.addChild("chamferb_left", ModelPartBuilder.create().uv(262, 259).cuboid(-10.0F, -3.5F, 0.0F, 20.0F, 8.0F, 35.0F), ModelTransform.of(14.2F, -16.0F, 0.0F, 0.0F, 0.0F, 0.98F));
        back.addChild("chamferb_right", ModelPartBuilder.create().uv(262, 259).mirrored().cuboid(-10.0F, -3.5F, 0.0F, 20.0F, 8.0F, 35.0F), ModelTransform.of(-14.2F, -16.0F, 0.0F, 0.0F, 0.0F, -0.98F));
        back.addChild("taper_left", ModelPartBuilder.create().uv(0, 0).cuboid(-6.0F, -17.0F, 0.0F, 7.0F, 32.0F, 21.0F), ModelTransform.of(20.0F, 1.0F, 22.0F, 0.0F, -0.42F, 0.0F));
        back.addChild("taper_right", ModelPartBuilder.create().uv(0, 0).mirrored().cuboid(-1.0F, -17.0F, 0.0F, 7.0F, 32.0F, 21.0F), ModelTransform.of(-20.0F, 1.0F, 22.0F, 0.0F, 0.42F, 0.0F));
        back.addChild("tapertop", ModelPartBuilder.create().uv(350, 285).cuboid(-13.0F, 0.0F, 0.0F, 26.0F, 7.0F, 22.0F), ModelTransform.of(0.0F, -22.0F, 24.0F, -0.42F, 0.0F, 0.0F));
        head.addChild("chamferh_left", ModelPartBuilder.create().uv(82, 236).cuboid(-9.0F, -4.0F, -44.0F, 18.0F, 8.0F, 46.0F), ModelTransform.of(25.5F, -21.0F, -1.0F, 0.0F, 0.05F, 0.86F));
        head.addChild("chamferh_right", ModelPartBuilder.create().uv(82, 236).mirrored().cuboid(-9.0F, -4.0F, -44.0F, 18.0F, 8.0F, 46.0F), ModelTransform.of(-25.5F, -21.0F, -1.0F, 0.0F, -0.05F, -0.86F));
        body.addChild("arch", ModelPartBuilder.create().uv(408, 0).cuboid(-14.0F, -37.0F, 4.0F, 28.0F, 6.0F, 24.0F), ModelTransform.NONE);
        back.addChild("archb", ModelPartBuilder.create().uv(312, 314).cuboid(-9.0F, -29.0F, 2.0F, 18.0F, 5.0F, 24.0F), ModelTransform.NONE);
        body.addChild("thorn0_left", ModelPartBuilder.create().uv(492, 49).cuboid(-2.0F, -4.0F, -2.0F, 4.0F, 6.0F, 4.0F).uv(504, 66).cuboid(-1.0F, -8.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.of(29.0F, -21.0F, 6.0F, -0.35F, 0.0F, 0.6F));
        body.addChild("thorn0_right", ModelPartBuilder.create().uv(492, 49).mirrored().cuboid(-2.0F, -4.0F, -2.0F, 4.0F, 6.0F, 4.0F).uv(504, 66).mirrored().cuboid(-1.0F, -8.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.of(-29.0F, -21.0F, 6.0F, -0.35F, 0.0F, -0.6F));
        body.addChild("thorn1_left", ModelPartBuilder.create().uv(264, 133).cuboid(-2.0F, -4.0F, -2.0F, 4.0F, 6.0F, 4.0F).uv(50, 231).cuboid(-1.0F, -8.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.of(30.0F, -20.0F, 20.0F, -0.35F, 0.0F, 0.7F));
        body.addChild("thorn1_right", ModelPartBuilder.create().uv(264, 133).mirrored().cuboid(-2.0F, -4.0F, -2.0F, 4.0F, 6.0F, 4.0F).uv(50, 231).mirrored().cuboid(-1.0F, -8.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.of(-30.0F, -20.0F, 20.0F, -0.35F, 0.0F, -0.7F));
        body.addChild("thorn2_left", ModelPartBuilder.create().uv(30, 215).cuboid(-2.0F, -4.0F, -2.0F, 4.0F, 6.0F, 4.0F).uv(504, 73).cuboid(-1.0F, -8.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.of(28.0F, -21.0F, 33.0F, -0.35F, 0.0F, 0.6F));
        body.addChild("thorn2_right", ModelPartBuilder.create().uv(30, 215).mirrored().cuboid(-2.0F, -4.0F, -2.0F, 4.0F, 6.0F, 4.0F).uv(504, 73).mirrored().cuboid(-1.0F, -8.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.of(-28.0F, -21.0F, 33.0F, -0.35F, 0.0F, -0.6F));
        body.addChild("thorn3_left", ModelPartBuilder.create().uv(296, 122).cuboid(-2.0F, -4.0F, -2.0F, 4.0F, 6.0F, 4.0F).uv(70, 231).cuboid(-1.0F, -8.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.of(33.0F, -4.0F, 1.0F, -0.35F, 0.0F, 1.2F));
        body.addChild("thorn3_right", ModelPartBuilder.create().uv(296, 122).mirrored().cuboid(-2.0F, -4.0F, -2.0F, 4.0F, 6.0F, 4.0F).uv(70, 231).mirrored().cuboid(-1.0F, -8.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.of(-33.0F, -4.0F, 1.0F, -0.35F, 0.0F, -1.2F));
        body.addChild("thorn4_left", ModelPartBuilder.create().uv(0, 226).cuboid(-2.0F, -4.0F, -2.0F, 4.0F, 6.0F, 4.0F).uv(178, 194).cuboid(-1.0F, -8.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.of(34.0F, 2.0F, 12.0F, -0.35F, 0.0F, 1.4F));
        body.addChild("thorn4_right", ModelPartBuilder.create().uv(0, 226).mirrored().cuboid(-2.0F, -4.0F, -2.0F, 4.0F, 6.0F, 4.0F).uv(178, 194).mirrored().cuboid(-1.0F, -8.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.of(-34.0F, 2.0F, 12.0F, -0.35F, 0.0F, -1.4F));
        body.addChild("thorn5_left", ModelPartBuilder.create().uv(476, 60).cuboid(-2.0F, -4.0F, -2.0F, 4.0F, 6.0F, 4.0F).uv(464, 94).cuboid(-1.0F, -8.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.of(34.0F, -3.0F, 24.0F, -0.35F, 0.0F, 1.3F));
        body.addChild("thorn5_right", ModelPartBuilder.create().uv(476, 60).mirrored().cuboid(-2.0F, -4.0F, -2.0F, 4.0F, 6.0F, 4.0F).uv(464, 94).mirrored().cuboid(-1.0F, -8.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.of(-34.0F, -3.0F, 24.0F, -0.35F, 0.0F, -1.3F));
        back.addChild("thornb0_left", ModelPartBuilder.create().uv(166, 187).cuboid(-1.5F, -3.0F, -1.5F, 3.0F, 5.0F, 3.0F).uv(192, 13).cuboid(-0.5F, -6.0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(20.0F, -17.0F, 8.0F, -0.35F, 0.0F, 0.7F));
        back.addChild("thornb0_right", ModelPartBuilder.create().uv(166, 187).mirrored().cuboid(-1.5F, -3.0F, -1.5F, 3.0F, 5.0F, 3.0F).uv(192, 13).mirrored().cuboid(-0.5F, -6.0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(-20.0F, -17.0F, 8.0F, -0.35F, 0.0F, -0.7F));
        back.addChild("thornb1_left", ModelPartBuilder.create().uv(190, 179).cuboid(-1.5F, -3.0F, -1.5F, 3.0F, 5.0F, 3.0F).uv(232, 39).cuboid(-0.5F, -6.0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(20.0F, -16.0F, 22.0F, -0.35F, 0.0F, 0.7F));
        back.addChild("thornb1_right", ModelPartBuilder.create().uv(190, 179).mirrored().cuboid(-1.5F, -3.0F, -1.5F, 3.0F, 5.0F, 3.0F).uv(232, 39).mirrored().cuboid(-0.5F, -6.0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(-20.0F, -16.0F, 22.0F, -0.35F, 0.0F, -0.7F));
        back.addChild("thornb2_left", ModelPartBuilder.create().uv(476, 79).cuboid(-1.5F, -3.0F, -1.5F, 3.0F, 5.0F, 3.0F).uv(292, 22).cuboid(-0.5F, -6.0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(20.0F, 0.0F, 14.0F, -0.35F, 0.0F, 1.4F));
        back.addChild("thornb2_right", ModelPartBuilder.create().uv(476, 79).mirrored().cuboid(-1.5F, -3.0F, -1.5F, 3.0F, 5.0F, 3.0F).uv(292, 22).mirrored().cuboid(-0.5F, -6.0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(-20.0F, 0.0F, 14.0F, -0.35F, 0.0F, -1.4F));
        // warts, and tassels of skin
        head.addChild("wart5_0", ModelPartBuilder.create().uv(488, 13).cuboid(-2.5F, -2.0F, -2.5F, 5.0F, 4.0F, 5.0F), ModelTransform.of(-9.0F, -36.6F, -26.0F, -0.1F, 0.0F, 0.0F));
        head.addChild("wart4_1", ModelPartBuilder.create().uv(0, 14).cuboid(-2.0F, -1.6F, -2.0F, 4.0F, 3.0F, 4.0F), ModelTransform.of(12.0F, -36.4F, -12.0F, 0.0F, 0.4F, 0.12F));
        head.addChild("wart5_2", ModelPartBuilder.create().uv(488, 13).cuboid(-2.5F, -2.0F, -2.5F, 5.0F, 4.0F, 5.0F), ModelTransform.of(24.0F, -29.0F, -30.0F, 0.1F, 0.8F, 0.0F));
        head.addChild("wart4_3", ModelPartBuilder.create().uv(0, 14).cuboid(-2.0F, -1.6F, -2.0F, 4.0F, 3.0F, 4.0F), ModelTransform.of(-27.0F, -17.6F, -52.0F, -0.1F, 1.2F, 0.12F));
        head.addChild("wart5_4", ModelPartBuilder.create().uv(488, 13).cuboid(-2.5F, -2.0F, -2.5F, 5.0F, 4.0F, 5.0F), ModelTransform.of(28.0F, -17.6F, -56.0F, 0.0F, 1.6F, 0.0F));
        head.addChild("wart6_5", ModelPartBuilder.create().uv(408, 0).cuboid(-3.0F, -2.4F, -3.0F, 6.0F, 5.0F, 6.0F), ModelTransform.of(-20.0F, -30.0F, -8.0F, 0.1F, 2.0F, 0.12F));
        head.addChild("wart4_6", ModelPartBuilder.create().uv(0, 14).cuboid(-2.0F, -1.6F, -2.0F, 4.0F, 3.0F, 4.0F), ModelTransform.of(4.0F, -20.4F, -58.0F, -0.1F, 2.4F, 0.0F));
        body.addChild("knob6_0", ModelPartBuilder.create().uv(34, 53).cuboid(-3.0F, -2.4F, -3.0F, 6.0F, 5.0F, 6.0F), ModelTransform.of(-14.0F, -32.6F, 8.0F, 0.1F, 0.0F, 0.0F));
        body.addChild("knob5_1", ModelPartBuilder.create().uv(232, 39).cuboid(-2.5F, -2.0F, -2.5F, 5.0F, 4.0F, 5.0F), ModelTransform.of(17.0F, -32.4F, 22.0F, 0.1F, 0.5F, 0.0F));
        body.addChild("knob5_2", ModelPartBuilder.create().uv(232, 39).cuboid(-2.5F, -2.0F, -2.5F, 5.0F, 4.0F, 5.0F), ModelTransform.of(-24.0F, -24.6F, 26.0F, 0.1F, 1.0F, 0.0F));
        body.addChild("knob6_3", ModelPartBuilder.create().uv(34, 53).cuboid(-3.0F, -2.4F, -3.0F, 6.0F, 5.0F, 6.0F), ModelTransform.of(25.0F, -24.4F, 6.0F, 0.1F, 1.5F, 0.0F));
        body.addChild("tassel0_left", ModelPartBuilder.create().uv(424, 7).cuboid(0.0F, 0.0F, -2.0F, 0.0F, 11.0F, 4.0F), ModelTransform.of(34.4F, 4.0F, 4.0F, 0.1F, 0.2F, -0.2F));
        body.addChild("tassel0_right", ModelPartBuilder.create().uv(424, 7).mirrored().cuboid(0.0F, 0.0F, -2.0F, 0.0F, 11.0F, 4.0F), ModelTransform.of(-34.4F, 4.0F, 4.0F, 0.1F, -0.2F, 0.2F));
        body.addChild("tassel1_left", ModelPartBuilder.create().uv(504, 0).cuboid(0.0F, 0.0F, -2.0F, 0.0F, 11.0F, 4.0F), ModelTransform.of(34.4F, -8.0F, 12.0F, 0.1F, 0.2F, -0.2F));
        body.addChild("tassel1_right", ModelPartBuilder.create().uv(504, 0).mirrored().cuboid(0.0F, 0.0F, -2.0F, 0.0F, 11.0F, 4.0F), ModelTransform.of(-34.4F, -8.0F, 12.0F, 0.1F, -0.2F, 0.2F));
        body.addChild("tassel2_left", ModelPartBuilder.create().uv(504, 26).cuboid(0.0F, 0.0F, -2.0F, 0.0F, 11.0F, 4.0F), ModelTransform.of(34.4F, 8.0F, 18.0F, 0.1F, 0.2F, -0.2F));
        body.addChild("tassel2_right", ModelPartBuilder.create().uv(504, 26).mirrored().cuboid(0.0F, 0.0F, -2.0F, 0.0F, 11.0F, 4.0F), ModelTransform.of(-34.4F, 8.0F, 18.0F, 0.1F, -0.2F, 0.2F));
        body.addChild("tassel3_left", ModelPartBuilder.create().uv(195, 158).cuboid(0.0F, 0.0F, -2.0F, 0.0F, 11.0F, 4.0F), ModelTransform.of(34.4F, -2.0F, 27.0F, 0.1F, 0.2F, -0.2F));
        body.addChild("tassel3_right", ModelPartBuilder.create().uv(195, 158).mirrored().cuboid(0.0F, 0.0F, -2.0F, 0.0F, 11.0F, 4.0F), ModelTransform.of(-34.4F, -2.0F, 27.0F, 0.1F, -0.2F, 0.2F));
        return TexturedModelData.of(data, 512, 384);
    }

    @Override
    public ModelPart getPart() {
        return this.root;
    }

    @Override
    public void setAngles(AnglerEntity one, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
        this.pose(age, one.mode(), one.modeAge + age - one.age, one.deathTime);
    }

    /** One moment of it: how old it is, what it does and for how long, and how long it has been dead. */
    public void pose(float age, int mode, float t, int dead) {
        this.getPart().traverse().forEach(ModelPart::resetTransform);
        float breath = MathHelper.sin(age * 0.05F), slow = MathHelper.sin(age * 0.023F);
        float open = OPEN + 0.035F * breath, down = 0.0F, whip = 0.0F;
        if (mode == AnglerEntity.SHUT) {
            // it shuts in five ticks, faster towards the end, and what is between is between
            float k = MathHelper.clamp(t / 5.0F, 0.0F, 1.0F);
            open = MathHelper.lerp(k * k, OPEN, 0.10F);
            down = MathHelper.clamp((t - 18.0F) / 28.0F, 0.0F, 1.0F);
            open += 0.05F * MathHelper.sin(t * 0.9F) * MathHelper.clamp(1.0F - (t - 5.0F) / 9.0F, 0.0F, 1.0F) * k;
            whip = 0.5F * MathHelper.sin(t * 0.55F) * (float)Math.exp(-t * 0.09F);
        } else if (mode == AnglerEntity.GOES) {
            // found out, it shuts its mouth on nothing, slowly, and goes back into the ground
            float k = MathHelper.clamp(t / 16.0F, 0.0F, 1.0F);
            open = MathHelper.lerp(k * k * (3.0F - 2.0F * k), OPEN, 0.12F);
            down = MathHelper.clamp((t - 10.0F) / 34.0F, 0.0F, 1.0F);
        }
        if (dead > 0) {
            float k = MathHelper.clamp(dead / 18.0F, 0.0F, 1.0F);
            open = MathHelper.lerp(k, open, 0.40F);
            down = k * k * 0.8F;
        }
        down = down * down * (3.0F - 2.0F * down);
        this.all.pivotY += down * 58.0F;
        this.all.pivotZ += down * 10.0F;
        this.head.pitch = -open;
        // the rod keeps its bow over the mouth, whatever the head does; when the mouth has shut it is left whipping
        this.rods[0].pitch += open - OPEN + 0.02F * slow + whip * 0.5F;
        for (int i = 1; i < 4; i++) {
            this.rods[i].pitch += 0.025F * MathHelper.sin(age * 0.05F - i * 0.8F) + whip * (0.2F + 0.15F * i) - (OPEN - open) * 0.10F;
        }
        // and the line hangs down from the end of it; now and then it is jerked, as one does with bait
        float sum = this.head.pitch, jerk = Math.max(0.0F, MathHelper.sin(age * 0.041F) - 0.93F) * MathHelper.sin(age * 1.1F);
        for (ModelPart rod : this.rods) {
            sum += rod.pitch;
        }
        this.rods[3].pitch += jerk * 1.2F;
        this.line.pitch = -sum - jerk * 1.2F + 0.03F * slow;
        this.line.xScale = this.line.zScale = 0.5F;
        float wide = open / OPEN, shut = Math.max(0.0F, 1.0F - MathHelper.abs(MathHelper.sin(age * 0.017F + 1.0F)) * 22.0F);
        for (int s = 0; s < 2; s++) {
            float side = s == 0 ? 1.0F : -1.0F;
            this.lids[s].yScale = 1.0F + 1.4F * shut;
            this.underlids[s].pivotY -= 1.5F * shut;
            this.fringes[s].roll += side * 0.10F * MathHelper.sin(age * 0.06F + s);
            for (int i = 0; i < 3; i++) {
                this.cheeks[s][i].pitch = -open * (0.17F + 0.33F * i);
                this.cheeks[s][i].yScale = 0.12F + 0.95F * wide;
            }
            // it stands on its hands, and they are never quite still
            this.arms[s].yaw += side * 0.06F * MathHelper.sin(age * 0.031F + s * 1.7F);
            this.hands[s].roll += side * 0.05F * MathHelper.sin(age * 0.045F + s * 1.7F);
            for (int i = 0; i < 5; i++) {
                float dig = MathHelper.sin(age * 0.045F - i * 0.7F + s * 2.0F);
                this.fingers[s][i].roll += side * (0.06F + 0.09F * dig);
                this.fingers[s][i].yaw += side * 0.05F * MathHelper.sin(age * 0.028F + i);
                if (i < 4) {
                    this.webs[s][i].roll = this.fingers[s][i].roll;
                    this.webs[s][i].yaw = this.fingers[s][i].yaw - side * 0.05F;
                    this.tassels[s][i].roll += side * 0.14F * MathHelper.sin(age * 0.052F + i * 1.3F);
                    this.tassels[s][i].pitch += 0.10F * MathHelper.sin(age * 0.037F + i * 0.9F + s);
                }
            }
        }
        this.body.pitch += 0.015F * breath;
        this.body.yScale = 1.0F + 0.012F * breath;
        this.back.yaw = 0.06F * slow;
        this.stalk.yaw = 0.12F * MathHelper.sin(age * 0.03F + 0.8F);
        this.fan.yaw = 0.24F * MathHelper.sin(age * 0.03F - 0.1F);
        this.crest.roll = 0.10F * MathHelper.sin(age * 0.04F + 0.5F);
        for (int i = 0; i < 3; i++) {
            this.sails[i].pitch += 0.05F * MathHelper.sin(age * 0.05F - i * 0.7F) - (1.0F - wide) * 0.30F;
            this.sails[i].roll = 0.07F * MathHelper.sin(age * 0.04F - i * 0.9F);
        }
    }
}
