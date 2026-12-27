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
    /** It is told in quarters of a block: so many times it is enlarged where it is drawn. */
    public static final float LARGE = 4.0F;
    /** How far the mouth stands open, in radians. */
    public static final float OPEN = 1.02F;
    private static final String[] SIDES = {"_left", "_right"}, RODS = {"rod", "rodb", "rodc", "rodd"};
    /** From the root of each piece of the rod to that of the next, and how long the line is. */
    private static final float[] REACH = {7.0F, 6.0F, 6.0F, 4.0F};
    private static final float LINE = 12.0F;
    private final ModelPart root, all, head, line, body, back, stalk, fan, sail, crest;
    private final ModelPart[] rods = new ModelPart[4], lids = new ModelPart[2], fringes = new ModelPart[2], cheeks = new ModelPart[2], arms = new ModelPart[2], hands = new ModelPart[2], webs = new ModelPart[2];
    private final ModelPart[][] fingers = new ModelPart[2][4];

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
        this.sail = this.body.getChild("sail");
        this.crest = this.back.getChild("crest");
        for (int s = 0; s < 2; s++) {
            this.lids[s] = this.head.getChild("brow" + SIDES[s]).getChild("eyelid" + SIDES[s]);
            this.fringes[s] = this.head.getChild("fringe" + SIDES[s]);
            this.cheeks[s] = this.all.getChild("cheek" + SIDES[s]);
            this.arms[s] = this.all.getChild("arm" + SIDES[s]);
            this.hands[s] = this.arms[s].getChild("hand" + SIDES[s]);
            this.webs[s] = this.hands[s].getChild("web" + SIDES[s]);
            for (int i = 0; i < 4; i++) {
                this.fingers[s][i] = this.hands[s].getChild("finger" + i + SIDES[s]);
            }
        }
    }

    // ---- made by tools/deep_angler.py
    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData all = root.addChild("all", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        // the lower jaw: only its rim shows over the silt, and inside it is no floor to be made out
        all.addChild("jaw", ModelPartBuilder.create().uv(0, 0).cuboid(-8.0F, -2.0F, -18.0F, 16.0F, 3.0F, 3.0F).uv(38, 0).cuboid(6.0F, -2.0F, -15.0F, 2.0F, 3.0F, 16.0F).uv(38, 0).mirrored().cuboid(-8.0F, -2.0F, -15.0F, 2.0F, 3.0F, 16.0F).mirrored(false).uv(0, 19).cuboid(-6.0F, -0.25F, -15.0F, 12.0F, 0.0F, 16.0F, Flat.Y), ModelTransform.NONE);
        // its teeth stand out of the silt like the stakes of an old fence
        all.addChild("stake0", ModelPartBuilder.create().uv(74, 0).cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(-6.5F, -2.0F, -16.5F, 0.1396F, 0.0F, -0.1571F));
        all.addChild("stake1", ModelPartBuilder.create().uv(78, 0).cuboid(-0.5F, -5.0F, -0.5F, 1.0F, 6.0F, 1.0F), ModelTransform.of(-3.5F, -2.0F, -16.5F, 0.1396F, 0.0F, 0.1222F));
        all.addChild("stake2", ModelPartBuilder.create().uv(82, 0).cuboid(-0.5F, -2.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(0.5F, -2.0F, -16.5F, 0.1396F, 0.0F, -0.0873F));
        all.addChild("stake3", ModelPartBuilder.create().uv(86, 0).cuboid(-0.5F, -5.0F, -0.5F, 1.0F, 6.0F, 1.0F), ModelTransform.of(3.5F, -2.0F, -16.5F, 0.1396F, 0.0F, 0.1396F));
        all.addChild("stake4", ModelPartBuilder.create().uv(90, 0).cuboid(-0.5F, -4.0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(6.5F, -2.0F, -16.5F, 0.1396F, 0.0F, 0.1047F));
        all.addChild("post0_left", ModelPartBuilder.create().uv(94, 0).cuboid(-0.5F, -4.0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(7.0F, -2.0F, -12.0F, 0.0F, 0.0F, 0.1396F));
        all.addChild("post0_right", ModelPartBuilder.create().uv(94, 0).mirrored().cuboid(-0.5F, -4.0F, -0.5F, 1.0F, 5.0F, 1.0F).mirrored(false), ModelTransform.of(-7.0F, -2.0F, -12.0F, 0.0F, 0.0F, -0.1396F));
        all.addChild("post1_left", ModelPartBuilder.create().uv(98, 0).cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(7.0F, -2.0F, -8.0F, 0.0F, 0.0F, 0.1396F));
        all.addChild("post1_right", ModelPartBuilder.create().uv(98, 0).mirrored().cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 4.0F, 1.0F).mirrored(false), ModelTransform.of(-7.0F, -2.0F, -8.0F, 0.0F, 0.0F, -0.1396F));
        all.addChild("post2_left", ModelPartBuilder.create().uv(102, 0).cuboid(-0.5F, -2.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(7.0F, -2.0F, -4.0F, 0.0F, 0.0F, 0.1396F));
        all.addChild("post2_right", ModelPartBuilder.create().uv(102, 0).mirrored().cuboid(-0.5F, -2.0F, -0.5F, 1.0F, 3.0F, 1.0F).mirrored(false), ModelTransform.of(-7.0F, -2.0F, -4.0F, 0.0F, 0.0F, -0.1396F));
        // the head over it, hinged at the back of the mouth; its teeth hang from it
        ModelPartData head = all.addChild("head", ModelPartBuilder.create().uv(56, 19).cuboid(-8.0F, -5.0F, -15.0F, 16.0F, 5.0F, 16.0F).uv(0, 35).cuboid(-6.0F, -8.0F, -11.0F, 12.0F, 3.0F, 12.0F), ModelTransform.pivot(0.0F, -3.0F, 0.0F));
        head.addChild("fang0", ModelPartBuilder.create().uv(106, 0).cuboid(-0.5F, -1.0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(-6.5F, 0.0F, -14.4F, -0.1396F, 0.0F, 0.0698F));
        head.addChild("fang1", ModelPartBuilder.create().uv(110, 0).cuboid(-0.5F, -1.0F, -0.5F, 1.0F, 7.0F, 1.0F), ModelTransform.of(-2.5F, 0.0F, -14.4F, -0.1396F, 0.0F, -0.0524F));
        head.addChild("fang2", ModelPartBuilder.create().uv(114, 0).cuboid(-0.5F, -1.0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(1.5F, 0.0F, -14.4F, -0.1396F, 0.0F, 0.0524F));
        head.addChild("fang3", ModelPartBuilder.create().uv(118, 0).cuboid(-0.5F, -1.0F, -0.5F, 1.0F, 6.0F, 1.0F), ModelTransform.of(5.5F, 0.0F, -14.4F, -0.1396F, 0.0F, -0.0698F));
        head.addChild("tusk0_left", ModelPartBuilder.create().uv(122, 0).cuboid(-0.5F, -1.0F, -0.5F, 1.0F, 5.0F, 1.0F), ModelTransform.of(6.5F, 0.0F, -11.0F, 0.0F, 0.0F, -0.1396F));
        head.addChild("tusk0_right", ModelPartBuilder.create().uv(122, 0).mirrored().cuboid(-0.5F, -1.0F, -0.5F, 1.0F, 5.0F, 1.0F).mirrored(false), ModelTransform.of(-6.5F, 0.0F, -11.0F, 0.0F, 0.0F, 0.1396F));
        head.addChild("tusk1_left", ModelPartBuilder.create().uv(82, 4).cuboid(-0.5F, -1.0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(6.5F, 0.0F, -7.0F, 0.0F, 0.0F, -0.1396F));
        head.addChild("tusk1_right", ModelPartBuilder.create().uv(82, 4).mirrored().cuboid(-0.5F, -1.0F, -0.5F, 1.0F, 4.0F, 1.0F).mirrored(false), ModelTransform.of(-6.5F, 0.0F, -7.0F, 0.0F, 0.0F, 0.1396F));
        head.addChild("tusk2_left", ModelPartBuilder.create().uv(102, 4).cuboid(-0.5F, -1.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(6.5F, 0.0F, -3.0F, 0.0F, 0.0F, -0.1396F));
        head.addChild("tusk2_right", ModelPartBuilder.create().uv(102, 4).mirrored().cuboid(-0.5F, -1.0F, -0.5F, 1.0F, 3.0F, 1.0F).mirrored(false), ModelTransform.of(-6.5F, 0.0F, -3.0F, 0.0F, 0.0F, 0.1396F));
        // a brow on each side: in it an eye, and on it a horn
        ModelPartData browLeft = head.addChild("brow_left", ModelPartBuilder.create().uv(0, 6).cuboid(-2.0F, -4.0F, -2.0F, 4.0F, 4.0F, 5.0F), ModelTransform.pivot(5.0F, -5.0F, -11.0F));
        ModelPartData browRight = head.addChild("brow_right", ModelPartBuilder.create().uv(0, 6).mirrored().cuboid(-2.0F, -4.0F, -2.0F, 4.0F, 4.0F, 5.0F).mirrored(false), ModelTransform.pivot(-5.0F, -5.0F, -11.0F));
        browLeft.addChild("eyelid_left", ModelPartBuilder.create().uv(18, 6).cuboid(-2.0F, 0.0F, -0.5F, 4.0F, 1.0F, 1.0F), ModelTransform.pivot(0.0F, -3.0F, -2.0F));
        browRight.addChild("eyelid_right", ModelPartBuilder.create().uv(18, 6).mirrored().cuboid(-2.0F, 0.0F, -0.5F, 4.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.pivot(0.0F, -3.0F, -2.0F));
        browLeft.addChild("horn_left", ModelPartBuilder.create().uv(28, 6).cuboid(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F).uv(74, 5).cuboid(0.0F, -5.0F, 0.0F, 1.0F, 2.0F, 1.0F), ModelTransform.of(0.5F, -4.0F, 0.5F, -0.3142F, 0.0F, 0.2443F));
        browRight.addChild("horn_right", ModelPartBuilder.create().uv(28, 6).mirrored().cuboid(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F).mirrored(false).uv(74, 5).mirrored().cuboid(-1.0F, -5.0F, 0.0F, 1.0F, 2.0F, 1.0F).mirrored(false), ModelTransform.of(-0.5F, -4.0F, 0.5F, -0.3142F, 0.0F, -0.2443F));
        // skin that hangs in a fringe from its lips, and the skin of its cheeks, stretched between the jaws as long as it gapes
        head.addChild("fringe_left", ModelPartBuilder.create().uv(48, 40).cuboid(0.0F, 0.0F, -14.0F, 0.0F, 2.0F, 14.0F, Flat.X), ModelTransform.of(8.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1396F));
        head.addChild("fringe_right", ModelPartBuilder.create().uv(48, 40).mirrored().cuboid(0.0F, 0.0F, -14.0F, 0.0F, 2.0F, 14.0F, Flat.X).mirrored(false), ModelTransform.of(-8.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1396F));
        all.addChild("cheek_left", ModelPartBuilder.create().uv(76, 40).cuboid(0.0F, -7.0F, -13.0F, 0.0F, 14.0F, 13.0F, Flat.X), ModelTransform.pivot(7.0F, -3.0F, 0.0F));
        all.addChild("cheek_right", ModelPartBuilder.create().uv(76, 40).mirrored().cuboid(0.0F, -7.0F, -13.0F, 0.0F, 14.0F, 13.0F, Flat.X).mirrored(false), ModelTransform.pivot(-7.0F, -3.0F, 0.0F));
        // the rod grows out of its brow, over the mouth, and lets the line down before the teeth
        ModelPartData rod = head.addChild("rod", ModelPartBuilder.create().uv(90, 6).cuboid(-1.0F, -7.0F, -1.0F, 2.0F, 8.0F, 2.0F), ModelTransform.of(0.0F, -8.0F, -4.0F, 1.3701F, 0.0F, 0.0F));
        ModelPartData rodb = rod.addChild("rodb", ModelPartBuilder.create().uv(98, 5).cuboid(-0.5F, -6.0F, -0.5F, 1.0F, 6.0F, 1.0F), ModelTransform.of(0.0F, -7.0F, 0.0F, 0.6004F, 0.0F, 0.0F));
        ModelPartData rodc = rodb.addChild("rodc", ModelPartBuilder.create().uv(106, 6).cuboid(-0.5F, -6.0F, -0.5F, 1.0F, 6.0F, 1.0F), ModelTransform.of(0.0F, -6.0F, 0.0F, 0.5498F, 0.0F, 0.0F));
        ModelPartData rodd = rodc.addChild("rodd", ModelPartBuilder.create().uv(114, 6).cuboid(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(0.0F, -6.0F, 0.0F, 0.4503F, 0.0F, 0.0F));
        rodd.addChild("line", ModelPartBuilder.create().uv(122, 6).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 12.0F, 1.0F), ModelTransform.of(0.0F, -4.0F, 0.0F, -2.0001F, 0.0F, 0.0F));
        // what is behind it, going back into the dark: a sack of a body, a crooked sail, a tail
        ModelPartData body = all.addChild("body", ModelPartBuilder.create().uv(0, 50).cuboid(-7.0F, -6.0F, 0.0F, 14.0F, 11.0F, 10.0F).uv(48, 67).cuboid(-5.0F, -8.0F, 1.0F, 10.0F, 2.0F, 8.0F), ModelTransform.of(0.0F, -5.0F, 1.0F, -0.0524F, 0.0F, 0.0F));
        ModelPartData back = body.addChild("back", ModelPartBuilder.create().uv(84, 67).cuboid(-5.0F, -5.0F, 0.0F, 10.0F, 9.0F, 9.0F), ModelTransform.of(0.0F, 0.0F, 9.0F, 0.0524F, 0.0F, 0.0F));
        ModelPartData stalk = back.addChild("stalk", ModelPartBuilder.create().uv(102, 40).cuboid(-2.0F, -3.0F, 0.0F, 4.0F, 5.0F, 6.0F), ModelTransform.pivot(0.0F, 0.0F, 8.0F));
        stalk.addChild("fan", ModelPartBuilder.create().uv(0, 71).cuboid(0.0F, -7.0F, 0.0F, 0.0F, 14.0F, 9.0F, Flat.X), ModelTransform.pivot(0.0F, -0.5F, 5.0F));
        body.addChild("sail", ModelPartBuilder.create().uv(18, 71).cuboid(0.0F, -8.0F, 0.0F, 0.0F, 9.0F, 10.0F, Flat.X), ModelTransform.of(0.0F, -8.0F, 1.0F, -0.3491F, 0.0F, 0.0F));
        back.addChild("crest", ModelPartBuilder.create().uv(102, 51).cuboid(0.0F, -4.0F, 0.0F, 0.0F, 5.0F, 7.0F, Flat.X), ModelTransform.of(0.0F, -5.0F, 2.0F, -0.1571F, 0.0F, 0.0F));
        // its fins are hands: it stands on them, and they knead the silt
        ModelPartData armLeft = all.addChild("arm_left", ModelPartBuilder.create().uv(18, 11).cuboid(-1.0F, -2.0F, -2.0F, 5.0F, 4.0F, 4.0F), ModelTransform.of(7.0F, -4.0F, 7.0F, 0.0F, 0.4538F, 0.4189F));
        ModelPartData armRight = all.addChild("arm_right", ModelPartBuilder.create().uv(18, 11).mirrored().cuboid(-4.0F, -2.0F, -2.0F, 5.0F, 4.0F, 4.0F).mirrored(false), ModelTransform.of(-7.0F, -4.0F, 7.0F, 0.0F, -0.4538F, -0.4189F));
        ModelPartData handLeft = armLeft.addChild("hand_left", ModelPartBuilder.create().uv(48, 56).cuboid(-1.0F, -1.0F, -2.0F, 4.0F, 2.0F, 5.0F), ModelTransform.of(4.0F, 0.0F, 0.0F, 0.0F, 0.1047F, -0.1047F));
        ModelPartData handRight = armRight.addChild("hand_right", ModelPartBuilder.create().uv(48, 56).mirrored().cuboid(-3.0F, -1.0F, -2.0F, 4.0F, 2.0F, 5.0F).mirrored(false), ModelTransform.of(-4.0F, 0.0F, 0.0F, 0.0F, -0.1047F, 0.1047F));
        handLeft.addChild("finger0_left", ModelPartBuilder.create().uv(18, 8).cuboid(0.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F), ModelTransform.of(2.5F, 0.4F, -1.5F, 0.0F, 0.8029F, 0.1047F));
        handRight.addChild("finger0_right", ModelPartBuilder.create().uv(18, 8).mirrored().cuboid(-4.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(-2.5F, 0.4F, -1.5F, 0.0F, -0.8029F, -0.1047F));
        handLeft.addChild("finger1_left", ModelPartBuilder.create().uv(74, 9).cuboid(0.0F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F), ModelTransform.of(2.5F, 0.4F, -0.2F, 0.0F, 0.3142F, 0.1047F));
        handRight.addChild("finger1_right", ModelPartBuilder.create().uv(74, 9).mirrored().cuboid(-5.0F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(-2.5F, 0.4F, -0.2F, 0.0F, -0.3142F, -0.1047F));
        handLeft.addChild("finger2_left", ModelPartBuilder.create().uv(74, 9).cuboid(0.0F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F), ModelTransform.of(2.5F, 0.4F, 1.2F, 0.0F, -0.1571F, 0.1047F));
        handRight.addChild("finger2_right", ModelPartBuilder.create().uv(74, 9).mirrored().cuboid(-5.0F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(-2.5F, 0.4F, 1.2F, 0.0F, 0.1571F, -0.1047F));
        handLeft.addChild("finger3_left", ModelPartBuilder.create().uv(18, 8).cuboid(0.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F), ModelTransform.of(2.5F, 0.4F, 2.5F, 0.0F, -0.6632F, 0.1047F));
        handRight.addChild("finger3_right", ModelPartBuilder.create().uv(18, 8).mirrored().cuboid(-4.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(-2.5F, 0.4F, 2.5F, 0.0F, 0.6632F, -0.1047F));
        handLeft.addChild("web_left", ModelPartBuilder.create().uv(38, 77).cuboid(0.0F, 0.0F, -4.0F, 4.0F, 0.0F, 8.0F, Flat.Y), ModelTransform.of(2.5F, 0.5F, 0.5F, 0.0F, 0.0F, 0.1047F));
        handRight.addChild("web_right", ModelPartBuilder.create().uv(38, 77).mirrored().cuboid(-4.0F, 0.0F, -4.0F, 4.0F, 0.0F, 8.0F, Flat.Y).mirrored(false), ModelTransform.of(-2.5F, 0.5F, 0.5F, 0.0F, 0.0F, -0.1047F));
        return TexturedModelData.of(data, 128, 96);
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
        this.all.pivotY += down * 14.5F;
        this.all.pivotZ += down * 2.5F;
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
        if (mode == AnglerEntity.WAITS && dead <= 0) {
            // however the rod sways, the line is let out just so far that its light hangs where it hangs (AnglerEntity.bait)
            float turned = this.head.pitch, y = 21.0F - 8.0F * MathHelper.cos(turned) + 4.0F * MathHelper.sin(turned);
            for (int i = 0; i < 4; i++) {
                turned += this.rods[i].pitch;
                y -= REACH[i] * MathHelper.cos(turned);
            }
            this.line.yScale = MathHelper.clamp((22.25F - 4.0F * (1.35F + 0.12F * MathHelper.sin(age * 0.05F)) - y) / LINE, 0.6F, 1.5F);
        }
        float wide = open / OPEN, shut = Math.max(0.0F, 1.0F - MathHelper.abs(MathHelper.sin(age * 0.017F + 1.0F)) * 22.0F);
        for (int s = 0; s < 2; s++) {
            float side = s == 0 ? 1.0F : -1.0F;
            this.lids[s].yScale = 1.0F + 1.4F * shut;
            this.fringes[s].roll += side * 0.10F * MathHelper.sin(age * 0.06F + s);
            // the skin between the jaws lies halfway between them
            this.cheeks[s].pitch = -open * 0.5F;
            this.cheeks[s].yScale = 0.12F + 0.95F * wide;
            // it stands on its hands, and they are never quite still
            this.arms[s].yaw += side * 0.06F * MathHelper.sin(age * 0.031F + s * 1.7F);
            this.hands[s].roll += side * 0.05F * MathHelper.sin(age * 0.045F + s * 1.7F);
            for (int i = 0; i < 4; i++) {
                this.fingers[s][i].roll += side * (0.06F + 0.12F * MathHelper.sin(age * 0.045F - i * 0.8F + s * 2.0F));
                this.fingers[s][i].yaw += side * 0.05F * MathHelper.sin(age * 0.028F + i);
            }
            this.webs[s].roll += side * (0.06F + 0.08F * MathHelper.sin(age * 0.045F - 1.2F + s * 2.0F));
        }
        this.body.pitch += 0.015F * breath;
        this.body.yScale = 1.0F + 0.012F * breath;
        this.back.yaw = 0.06F * slow;
        this.stalk.yaw = 0.12F * MathHelper.sin(age * 0.03F + 0.8F);
        this.fan.yaw = 0.24F * MathHelper.sin(age * 0.03F - 0.1F);
        this.sail.pitch += 0.05F * MathHelper.sin(age * 0.05F) - (1.0F - wide) * 0.30F;
        this.sail.roll = 0.07F * MathHelper.sin(age * 0.04F);
        this.crest.roll = 0.10F * MathHelper.sin(age * 0.04F + 0.5F);
    }
}
