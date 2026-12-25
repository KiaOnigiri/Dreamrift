package com.windykindy49.dreamrift.deep.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.deep.entity.AnchormanEntity;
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
 * The Anchorman: a broad low crab, and over it, held by the stock across its shell, an anchor that stands on its ring with its arms in the air. One claw is large and pinches; from the other, small one,
 * runs the chain. When the anchor comes down on it, it lies across its eyes, and the lid of the shell springs open: there is light in there, all that it has pinched out of people.
 */
public class AnchormanModel extends SinglePartEntityModel<AnchormanEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("deep_anchorman"), "main");
    private final ModelPart root, body, lid, anchor, bigArm, bigHand, bigJaw, smallArm, smallHand, smallJaw;
    /** How long it lies under its anchor, as the numbers of the game have it. */
    private float lying = 160.0F;
    private final ModelPart[] thighs = new ModelPart[6], shins = new ModelPart[6], eyes = new ModelPart[2], chaps = new ModelPart[2];

    public AnchormanModel(ModelPart part) {
        super(RenderLayer::getEntityCutoutNoCull);
        this.root = part;
        this.body = part.getChild("body");
        this.lid = this.body.getChild("lid");
        this.anchor = this.body.getChild("anchor");
        this.bigArm = this.body.getChild("big_arm");
        this.bigHand = this.bigArm.getChild("big_hand");
        this.bigJaw = this.bigHand.getChild("big_jaw");
        this.smallArm = this.body.getChild("small_arm");
        this.smallHand = this.smallArm.getChild("small_hand");
        this.smallJaw = this.smallHand.getChild("small_jaw");
        for (int i = 0; i < 6; i++) {
            this.thighs[i] = this.body.getChild("leg" + i);
            this.shins[i] = this.thighs[i].getChild("leg" + i + "_shin");
        }
        for (int i = 0; i < 2; i++) {
            this.eyes[i] = this.body.getChild("eye_" + (i == 0 ? "left" : "right"));
            this.chaps[i] = this.body.getChild("chap_" + (i == 0 ? "left" : "right"));
        }
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(16, 0).cuboid(-12.0F, -5.0F, -8.0F, 24.0F, 6.0F, 17.0F), ModelTransform.pivot(0.0F, 15.0F, 0.0F));
        body.addChild("belly", ModelPartBuilder.create().uv(0, 42).cuboid(-9.0F, 0.0F, -6.0F, 18.0F, 4.0F, 13.0F), ModelTransform.NONE);
        body.addChild("lip", ModelPartBuilder.create().uv(60, 91).cuboid(-13.0F, -3.0F, -10.0F, 26.0F, 3.0F, 6.0F), ModelTransform.NONE);
        body.addChild("brow", ModelPartBuilder.create().uv(42, 100).cuboid(-7.0F, -5.5F, -11.0F, 14.0F, 3.0F, 5.0F), ModelTransform.NONE);
        body.addChild("face", ModelPartBuilder.create().uv(80, 100).cuboid(-5.0F, -1.0F, -9.0F, 10.0F, 4.0F, 4.0F), ModelTransform.NONE);
        // what lies under the lid, and the lid: a second, higher shell hinged at the back
        body.addChild("hoard", ModelPartBuilder.create().uv(74, 57).cuboid(-8.0F, -7.3F, -5.0F, 16.0F, 3.0F, 11.0F), ModelTransform.NONE);
        ModelPartData lid = body.addChild("lid", ModelPartBuilder.create().uv(16, 23).cuboid(-10.0F, -4.0F, -13.0F, 20.0F, 5.0F, 14.0F).uv(56, 71).cuboid(-7.0F, -6.0F, -11.0F, 14.0F, 3.0F, 10.0F), ModelTransform.pivot(0.0F, -5.0F, 7.0F));
        lid.addChild("barnacle_big", ModelPartBuilder.create().uv(98, 16).cuboid(-9.5F, -6.8F, -12.4F, 4.0F, 3.0F, 4.0F), ModelTransform.NONE);
        lid.addChild("barnacle_mid", ModelPartBuilder.create().uv(108, 100).cuboid(6.2F, -6.7F, -6.0F, 3.0F, 3.0F, 3.0F), ModelTransform.NONE);
        lid.addChild("barnacle_low", ModelPartBuilder.create().uv(28, 103).cuboid(7.5F, -5.2F, -12.0F, 3.0F, 2.0F, 3.0F), ModelTransform.NONE);
        ModelPartData eyeLeft = body.addChild("eye_left", ModelPartBuilder.create().uv(120, 23).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.pivot(4.0F, -5.0F, -9.5F));
        ModelPartData eyeRight = body.addChild("eye_right", ModelPartBuilder.create().uv(120, 23).mirrored().cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.pivot(-4.0F, -5.0F, -9.5F));
        eyeLeft.addChild("ball_left", ModelPartBuilder.create().uv(0, 31).cuboid(-2.0F, -7.0F, -2.0F, 4.0F, 4.0F, 4.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        eyeRight.addChild("ball_right", ModelPartBuilder.create().uv(0, 31).mirrored().cuboid(-2.0F, -7.0F, -2.0F, 4.0F, 4.0F, 4.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        body.addChild("chap_left", ModelPartBuilder.create().uv(76, 84).cuboid(0.0F, -1.0F, -2.0F, 3.0F, 5.0F, 2.0F), ModelTransform.pivot(0.0F, 0.0F, -9.0F));
        body.addChild("chap_right", ModelPartBuilder.create().uv(76, 84).mirrored().cuboid(-3.0F, -1.0F, -2.0F, 3.0F, 5.0F, 2.0F), ModelTransform.pivot(0.0F, 0.0F, -9.0F));
        // six legs, three to a side
        ModelPartData leg0 = body.addChild("leg0", ModelPartBuilder.create().uv(0, 103).cuboid(0.0F, -2.0F, -2.0F, 10.0F, 4.0F, 4.0F), ModelTransform.pivot(9.0F, 0.0F, -3.4F));
        leg0.addChild("leg0_shin", ModelPartBuilder.create().uv(62, 42).cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 13.0F, 3.0F), ModelTransform.pivot(9.0F, 0.0F, 0.0F));
        ModelPartData leg1 = body.addChild("leg1", ModelPartBuilder.create().uv(0, 103).cuboid(0.0F, -2.0F, -2.0F, 10.0F, 4.0F, 4.0F), ModelTransform.pivot(9.0F, 0.0F, 1.5F));
        leg1.addChild("leg1_shin", ModelPartBuilder.create().uv(62, 42).cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 13.0F, 3.0F), ModelTransform.pivot(9.0F, 0.0F, 0.0F));
        ModelPartData leg2 = body.addChild("leg2", ModelPartBuilder.create().uv(0, 103).cuboid(0.0F, -2.0F, -2.0F, 10.0F, 4.0F, 4.0F), ModelTransform.pivot(9.0F, 0.0F, 6.4F));
        leg2.addChild("leg2_shin", ModelPartBuilder.create().uv(62, 42).cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 13.0F, 3.0F), ModelTransform.pivot(9.0F, 0.0F, 0.0F));
        ModelPartData leg3 = body.addChild("leg3", ModelPartBuilder.create().uv(0, 103).mirrored().cuboid(-10.0F, -2.0F, -2.0F, 10.0F, 4.0F, 4.0F), ModelTransform.pivot(-9.0F, 0.0F, -3.4F));
        leg3.addChild("leg3_shin", ModelPartBuilder.create().uv(62, 42).mirrored().cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 13.0F, 3.0F), ModelTransform.pivot(-9.0F, 0.0F, 0.0F));
        ModelPartData leg4 = body.addChild("leg4", ModelPartBuilder.create().uv(0, 103).mirrored().cuboid(-10.0F, -2.0F, -2.0F, 10.0F, 4.0F, 4.0F), ModelTransform.pivot(-9.0F, 0.0F, 1.5F));
        leg4.addChild("leg4_shin", ModelPartBuilder.create().uv(62, 42).mirrored().cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 13.0F, 3.0F), ModelTransform.pivot(-9.0F, 0.0F, 0.0F));
        ModelPartData leg5 = body.addChild("leg5", ModelPartBuilder.create().uv(0, 103).mirrored().cuboid(-10.0F, -2.0F, -2.0F, 10.0F, 4.0F, 4.0F), ModelTransform.pivot(-9.0F, 0.0F, 6.4F));
        leg5.addChild("leg5_shin", ModelPartBuilder.create().uv(62, 42).mirrored().cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 13.0F, 3.0F), ModelTransform.pivot(-9.0F, 0.0F, 0.0F));
        // the large claw on its left, the small one with the chain on its right
        ModelPartData bigArm = body.addChild("big_arm", ModelPartBuilder.create().uv(74, 42).cuboid(-2.5F, -2.5F, -8.0F, 5.0F, 5.0F, 10.0F), ModelTransform.pivot(11.0F, -1.0F, -7.0F));
        ModelPartData bigHand = bigArm.addChild("big_hand", ModelPartBuilder.create().uv(84, 23).cuboid(-4.0F, -5.0F, -9.0F, 8.0F, 9.0F, 10.0F).uv(26, 73).cuboid(-3.0F, 0.0F, -16.0F, 6.0F, 3.0F, 8.0F), ModelTransform.pivot(0.0F, 0.0F, -8.0F));
        ModelPartData bigJaw = bigHand.addChild("big_jaw", ModelPartBuilder.create().uv(0, 59).cuboid(-2.5F, -3.0F, -9.0F, 5.0F, 4.0F, 10.0F), ModelTransform.pivot(0.0F, -2.5F, -8.0F));
        ModelPartData smallArm = body.addChild("small_arm", ModelPartBuilder.create().uv(0, 73).cuboid(-2.0F, -2.0F, -7.0F, 4.0F, 4.0F, 9.0F), ModelTransform.pivot(-11.4F, -0.6F, -7.0F));
        ModelPartData smallHand = smallArm.addChild("small_hand", ModelPartBuilder.create().uv(30, 59).cuboid(-2.5F, -3.0F, -7.0F, 5.0F, 6.0F, 8.0F).uv(56, 59).cuboid(-1.5F, 0.5F, -12.0F, 3.0F, 2.0F, 6.0F), ModelTransform.pivot(0.0F, 0.0F, -7.0F));
        smallHand.addChild("small_jaw", ModelPartBuilder.create().uv(22, 94).cuboid(-1.5F, -1.7F, -6.0F, 3.0F, 2.0F, 7.0F), ModelTransform.pivot(0.0F, -1.0F, -6.0F));
        // the anchor on its back: the ring made fast behind the lid, the stock across, the shank, the arms with their palms up in the air
        ModelPartData anchor = body.addChild("anchor", ModelPartBuilder.create().uv(0, 0).cuboid(-2.0F, -26.0F, -2.0F, 4.0F, 27.0F, 4.0F), ModelTransform.of(0.0F, -7.0F, 8.5F, -0.3F, 0.0F, 0.0F));
        anchor.addChild("stock", ModelPartBuilder.create().uv(24, 116).cuboid(-11.0F, -6.5F, -1.5F, 22.0F, 3.0F, 3.0F), ModelTransform.NONE);
        anchor.addChild("band", ModelPartBuilder.create().uv(0, 86).cuboid(-3.0F, -7.0F, -2.5F, 6.0F, 4.0F, 5.0F), ModelTransform.NONE);
        anchor.addChild("ring", ModelPartBuilder.create().uv(60, 84).cuboid(-3.0F, 0.0F, -1.0F, 6.0F, 5.0F, 2.0F), ModelTransform.NONE);
        anchor.addChild("crown", ModelPartBuilder.create().uv(26, 84).cuboid(-6.0F, -29.0F, -2.5F, 12.0F, 5.0F, 5.0F), ModelTransform.NONE);
        ModelPartData flukeLeft = anchor.addChild("fluke_left", ModelPartBuilder.create().uv(28, 108).cuboid(-1.0F, -2.0F, -2.0F, 10.0F, 4.0F, 4.0F), ModelTransform.of(5.0F, -26.5F, 0.0F, 0.0F, 0.0F, 0.62F));
        ModelPartData flukeRight = anchor.addChild("fluke_right", ModelPartBuilder.create().uv(28, 108).mirrored().cuboid(-9.0F, -2.0F, -2.0F, 10.0F, 4.0F, 4.0F), ModelTransform.of(-5.0F, -26.5F, 0.0F, 0.0F, 0.0F, -0.62F));
        flukeLeft.addChild("palm_left", ModelPartBuilder.create().uv(98, 0).cuboid(0.0F, -2.0F, -4.0F, 4.0F, 8.0F, 8.0F), ModelTransform.of(6.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.35F));
        flukeRight.addChild("palm_right", ModelPartBuilder.create().uv(98, 0).mirrored().cuboid(-4.0F, -2.0F, -4.0F, 4.0F, 8.0F, 8.0F), ModelTransform.of(-6.5F, 0.0F, 0.0F, 0.0F, 0.0F, -0.35F));
        // spurs round the rim of its shell, a keel and knobs on the lid
        body.addChild("spur0_left", ModelPartBuilder.create().uv(86, 84).cuboid(-1.0F, -1.5F, -1.5F, 4.0F, 3.0F, 3.0F).uv(104, 53).cuboid(3.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F).uv(8, 39).cuboid(5.0F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(11.4F, -3.6F, -5.0F, 0.0F, 0.4F, -0.22F));
        body.addChild("spur0_right", ModelPartBuilder.create().uv(86, 84).mirrored().cuboid(-3.0F, -1.5F, -1.5F, 4.0F, 3.0F, 3.0F).uv(104, 53).mirrored().cuboid(-5.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F).uv(8, 39).mirrored().cuboid(-6.0F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(-11.4F, -3.6F, -5.0F, 0.0F, -0.4F, 0.22F));
        body.addChild("spur1_left", ModelPartBuilder.create().uv(42, 94).cuboid(-1.0F, -1.5F, -1.5F, 4.0F, 3.0F, 3.0F).uv(112, 53).cuboid(3.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F).uv(12, 39).cuboid(5.0F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(11.9F, -3.6F, 0.5F, 0.0F, 0.02F, -0.22F));
        body.addChild("spur1_right", ModelPartBuilder.create().uv(42, 94).mirrored().cuboid(-3.0F, -1.5F, -1.5F, 4.0F, 3.0F, 3.0F).uv(112, 53).mirrored().cuboid(-5.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F).uv(12, 39).mirrored().cuboid(-6.0F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(-11.9F, -3.6F, 0.5F, 0.0F, -0.02F, 0.22F));
        body.addChild("spur2_left", ModelPartBuilder.create().uv(0, 95).cuboid(-1.0F, -1.5F, -1.5F, 4.0F, 3.0F, 3.0F).uv(120, 53).cuboid(3.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F).uv(120, 40).cuboid(5.0F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(11.2F, -3.6F, 6.0F, 0.0F, -0.42F, -0.22F));
        body.addChild("spur2_right", ModelPartBuilder.create().uv(0, 95).mirrored().cuboid(-3.0F, -1.5F, -1.5F, 4.0F, 3.0F, 3.0F).uv(120, 53).mirrored().cuboid(-5.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F).uv(120, 40).mirrored().cuboid(-6.0F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(-11.2F, -3.6F, 6.0F, 0.0F, 0.42F, 0.22F));
        lid.addChild("keel", ModelPartBuilder.create().uv(104, 71).cuboid(-1.5F, -7.5F, -10.0F, 3.0F, 2.0F, 8.0F).uv(114, 16).cuboid(-0.5F, -8.4F, -8.0F, 1.0F, 2.0F, 5.0F), ModelTransform.NONE);
        lid.addChild("knob0_left", ModelPartBuilder.create().uv(56, 67).cuboid(-1.0F, -1.4F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.of(5.2F, -6.2F, -7.6F, 0.1F, 0.0F, 0.2F));
        lid.addChild("knob0_right", ModelPartBuilder.create().uv(56, 67).mirrored().cuboid(-1.0F, -1.4F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.of(-5.2F, -6.2F, -7.6F, 0.1F, 0.0F, -0.2F));
        lid.addChild("knob1_left", ModelPartBuilder.create().uv(64, 67).cuboid(-1.0F, -1.4F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.of(4.6F, -6.2F, -3.4F, 0.1F, 0.4F, 0.2F));
        lid.addChild("knob1_right", ModelPartBuilder.create().uv(64, 67).mirrored().cuboid(-1.0F, -1.4F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.of(-4.6F, -6.2F, -3.4F, 0.1F, -0.4F, -0.2F));
        lid.addChild("knob2_left", ModelPartBuilder.create().uv(14, 95).cuboid(-1.0F, -1.4F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.of(8.2F, -4.2F, -9.6F, 0.1F, 0.8F, 0.2F));
        lid.addChild("knob2_right", ModelPartBuilder.create().uv(14, 95).mirrored().cuboid(-1.0F, -1.4F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.of(-8.2F, -4.2F, -9.6F, 0.1F, -0.8F, -0.2F));
        // two feelers between its eyes
        ModelPartData feelerLeft = body.addChild("feeler_left", ModelPartBuilder.create().uv(104, 42).cuboid(-0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 10.0F), ModelTransform.of(1.8F, -5.0F, -10.4F, -0.55F, -0.42F, 0.0F));
        ModelPartData feelerRight = body.addChild("feeler_right", ModelPartBuilder.create().uv(104, 42).mirrored().cuboid(-0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 10.0F), ModelTransform.of(-1.8F, -5.0F, -10.4F, -0.55F, 0.42F, 0.0F));
        feelerLeft.addChild("feelerb_left", ModelPartBuilder.create().uv(104, 81).cuboid(-0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 9.0F), ModelTransform.of(0.0F, 0.0F, -8.6F, 0.75F, -0.3F, 0.0F));
        feelerRight.addChild("feelerb_right", ModelPartBuilder.create().uv(104, 81).mirrored().cuboid(-0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 9.0F), ModelTransform.of(0.0F, 0.0F, -8.6F, 0.75F, 0.3F, 0.0F));
        // teeth of horn in its claws
        bigHand.addChild("horn0", ModelPartBuilder.create().uv(120, 30).cuboid(-1.0F, -2.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.of(0.0F, 0.4F, -10.4F, 0.15F, 0.0F, 0.0F));
        bigHand.addChild("horn1", ModelPartBuilder.create().uv(120, 35).cuboid(-1.0F, -2.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.of(0.0F, 0.4F, -12.8F, 0.15F, 0.0F, 0.0F));
        bigHand.addChild("horn2", ModelPartBuilder.create().uv(14, 99).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.4F, -15.0F, 0.15F, 0.0F, 0.0F));
        bigJaw.addChild("hornb0", ModelPartBuilder.create().uv(120, 100).cuboid(-0.9F, -0.5F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 1.0F, -4.4F, -0.15F, 0.0F, 0.0F));
        bigJaw.addChild("hornb1", ModelPartBuilder.create().uv(120, 104).cuboid(-0.9F, -0.5F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 1.0F, -7.0F, -0.15F, 0.0F, 0.0F));
        smallHand.addChild("hornc0", ModelPartBuilder.create().uv(0, 39).cuboid(-0.5F, -1.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.pivot(0.0F, 0.6F, -8.6F));
        smallHand.addChild("hornc1", ModelPartBuilder.create().uv(4, 39).cuboid(-0.5F, -1.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.pivot(0.0F, 0.6F, -10.6F));
        // chain wound about the shank, and the end of it that hangs loose
        anchor.addChild("coil0", ModelPartBuilder.create().uv(56, 108).cuboid(-3.0F, -1.0F, -3.0F, 6.0F, 2.0F, 6.0F), ModelTransform.of(0.0F, -10.0F, 0.0F, 0.0F, 0.0F, 0.14F));
        anchor.addChild("coil1", ModelPartBuilder.create().uv(80, 108).cuboid(-3.0F, -1.0F, -3.0F, 6.0F, 2.0F, 6.0F), ModelTransform.of(0.0F, -12.6F, 0.0F, 0.05F, 0.2F, -0.1F));
        anchor.addChild("coil2", ModelPartBuilder.create().uv(104, 108).cuboid(-3.0F, -1.0F, -3.0F, 6.0F, 2.0F, 6.0F), ModelTransform.of(0.0F, -15.4F, 0.0F, 0.0F, 0.4F, 0.16F));
        anchor.addChild("coil3", ModelPartBuilder.create().uv(0, 111).cuboid(-3.0F, -1.0F, -3.0F, 6.0F, 2.0F, 6.0F), ModelTransform.of(0.0F, -18.4F, 0.0F, 0.05F, 0.6F, -0.12F));
        ModelPartData link0 = anchor.addChild("link0", ModelPartBuilder.create().uv(122, 6).cuboid(-1.0F, 0.0F, -0.5F, 2.0F, 4.0F, 1.0F), ModelTransform.of(3.3F, -9.6F, 1.5F, 0.0F, 0.4F, -0.2F));
        ModelPartData link1 = link0.addChild("link1", ModelPartBuilder.create().uv(122, 0).cuboid(-0.5F, 0.0F, -1.0F, 1.0F, 4.0F, 2.0F), ModelTransform.of(0.0F, 3.4F, 0.0F, 0.0F, 0.0F, 0.15F));
        link1.addChild("link2", ModelPartBuilder.create().uv(122, 11).cuboid(-1.0F, 0.0F, -0.5F, 2.0F, 4.0F, 1.0F), ModelTransform.of(0.0F, 3.4F, 0.0F, 0.0F, 0.0F, 0.1F));
        return TexturedModelData.of(data, 128, 128);
    }

    @Override
    public ModelPart getPart() {
        return this.root;
    }

    @Override
    public void setAngles(AnchormanEntity crab, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
        float delta = age - crab.age;
        this.lying = AnchormanEntity.LIES_FOR;
        this.pose(age, MathHelper.lerp(delta, crab.prevWalked, crab.walked), crab.mode(), crab.modeAge + delta, MathHelper.lerp(delta, crab.prevPinch, crab.pinch));
    }

    private static float ease(float t) {
        t = MathHelper.clamp(t, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    /** walked: how far it has gone, in blocks; mode and for how long, as the creature has them; pinch: 1 as the claw shuts, 0 open again. */
    public void pose(float age, float walked, int mode, float since, float pinch) {
        float calm = MathHelper.sin(age * 0.08F), lies = 0.0F, lifts = 0.0F, falls = 0.0F, aims = 0.0F, throws_ = 0.0F, hauls = 0.0F;
        if (mode == AnchormanEntity.LIES) {
            // down it comes in a few ticks; and is heaved up again at the end
            float up = ease((since - (this.lying - 16.0F)) / 16.0F);
            lies = MathHelper.clamp(since / 5.0F, 0.0F, 1.0F) * (1.0F - up);
        } else if (mode == AnchormanEntity.SMASHES) {
            lifts = ease(since / (AnchormanEntity.LIFTS - 5)) * (since > AnchormanEntity.LIFTS - 4 ? 0.0F : 1.0F);
            falls = MathHelper.clamp((since - AnchormanEntity.LIFTS + 4) / 4.0F, 0.0F, 1.0F) * (1.0F - ease((since - AnchormanEntity.LIFTS - 8) / 12.0F));
        } else if (mode == AnchormanEntity.THROWS) {
            aims = ease(since / (AnchormanEntity.AIMS - 4)) * (since > AnchormanEntity.AIMS - 2 ? 0.0F : 1.0F);
            throws_ = since > AnchormanEntity.AIMS - 2 ? 1.0F - ease((since - AnchormanEntity.AIMS - 4) / 14.0F) * 0.4F : 0.0F;
        } else if (mode == AnchormanEntity.HAULS) {
            hauls = 1.0F;
        }
        float work = Math.max(lifts, falls);
        this.body.pivotY = 15.0F + calm * 0.35F + lies * 4.5F - lifts * 2.0F + falls * 1.5F;
        this.body.pitch = -lifts * 0.16F + falls * 0.16F - hauls * 0.08F + lies * 0.05F;
        this.body.roll = MathHelper.sin(walked * 3.4F) * 0.035F + hauls * MathHelper.sin(age * 0.24F) * 0.03F;
        // six legs in two sets of three; it goes sideways, so they reach out and draw in
        for (int i = 0; i < 6; i++) {
            boolean left = i < 3;
            int k = i % 3;
            float s = left ? 1.0F : -1.0F, phase = walked * 3.4F + ((k + (left ? 0 : 1)) % 2) * (float)Math.PI + k * 0.35F;
            float reach = MathHelper.sin(phase) * 0.16F, up = Math.max(0.0F, MathHelper.cos(phase)) * 0.22F * MathHelper.clamp(walked * 4.0F, 0.0F, 1.0F);
            ModelPart thigh = this.thighs[i], shin = this.shins[i];
            thigh.yaw = -s * (k - 1) * 0.42F - s * 0.06F;
            thigh.roll = s * (-0.46F - up + lies * 0.62F - work * 0.06F);
            shin.roll = -s * (-0.46F - up * 0.5F - reach + lies * 0.98F) - s * 0.10F;
        }
        // eyes that look about each by itself, and are drawn in when something is about to fall on them
        for (int i = 0; i < 2; i++) {
            float s = i == 0 ? 1.0F : -1.0F;
            this.eyes[i].pitch = MathHelper.sin(age * 0.05F + i * 2.1F) * 0.16F - lies * 0.9F;
            this.eyes[i].roll = s * (0.16F + 0.08F * MathHelper.sin(age * 0.067F + i)) + s * lies * 0.5F;
            this.eyes[i].pivotY = -5.0F + lies * 2.5F;
            this.chaps[i].yaw = s * (0.10F + 0.14F * MathHelper.sin(age * 0.31F + i * 0.6F)) * (1.0F - lies);
            this.chaps[i].roll = -s * 0.12F;
        }
        // the large claw: held before the face; both go under the anchor when it lifts it
        float open = 0.22F + 0.10F * MathHelper.sin(age * 0.07F);
        this.bigArm.yaw = 0.34F + hauls * 0.16F - pinch * 0.42F - work * 0.5F + lies * 0.5F;
        this.bigArm.pitch = 0.10F - lifts * 1.9F + falls * 0.5F - hauls * 0.18F + lies * 0.25F;
        this.bigHand.yaw = -0.62F - pinch * 0.22F + work * 0.5F;
        this.bigHand.pitch = lies * 0.15F + MathHelper.sin(age * 0.06F) * 0.04F;
        this.bigJaw.pitch = -(open + hauls * 0.30F) * (1.0F - pinch) - lies * 0.1F;
        this.smallArm.yaw = -0.30F + aims * 0.75F - throws_ * 0.36F + work * 0.5F - lies * 0.5F;
        this.smallArm.pitch = 0.10F - aims * 1.25F + throws_ * 0.10F - lifts * 1.9F + falls * 0.5F + hauls * (0.05F + 0.16F * MathHelper.sin(age * 0.24F)) + lies * 0.25F;
        this.smallHand.yaw = 0.46F - aims * 0.3F - throws_ * 0.4F - hauls * 0.36F - work * 0.4F;
        this.smallHand.pitch = -aims * 0.5F + hauls * 0.12F * MathHelper.sin(age * 0.24F + 1.0F);
        this.smallJaw.pitch = -0.12F - aims * 0.1F - throws_ * 0.25F;
        this.anchor.pitch = -0.30F + MathHelper.sin(walked * 3.4F + 0.8F) * 0.035F + calm * 0.012F - lifts * 0.72F + falls * 2.05F + lies * 1.92F;
        this.anchor.roll = MathHelper.sin(walked * 3.4F) * 0.05F + lies * 0.14F;
        this.anchor.pivotY = -7.0F - lifts * 3.0F - falls * 5.5F - lies * 4.0F;
        this.anchor.pivotZ = 8.5F - falls * 5.0F - lies * 2.0F;
        // the lid springs open to the side the anchor leaves free
        this.lid.roll = -lies * 0.85F;
        this.lid.pitch = lies * -0.10F;
        this.lid.pivotX = -lies * 5.0F;
        this.lid.pivotY = -5.0F - lies * 1.5F;
    }

    /** Where the shackle hangs on the small claw, for the chain. */
    public void toSmallHand(net.minecraft.client.util.math.MatrixStack matrices) {
        this.body.rotate(matrices);
        this.smallArm.rotate(matrices);
        this.smallHand.rotate(matrices);
    }
}
