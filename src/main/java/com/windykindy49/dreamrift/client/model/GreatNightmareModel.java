package com.windykindy49.dreamrift.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.entity.WanderingNightmareEntity;
import java.util.ArrayList;
import java.util.List;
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
 * The Great Nightmare, that leads an invasion: a wandering nightmare grown old. It still goes on six legs with its head low, but nothing is left of its face but the skull, its horns have branched
 * like burnt wood, and the fire in the cage of its ribs, which in the others is red, has burnt down to violet and white.
 */
public class GreatNightmareModel extends EntityModel<WanderingNightmareEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("great_nightmare"), "main");
    private static final String[] SIDES = {"right", "left"};
    /** How each pair of legs stands: the thigh, and the shin against it. */
    private static final float[] THIGH = {0.45F, 0.35F, -0.50F}, SHIN = {-0.75F, -0.60F, 1.00F}, WIDE = {0.08F, 0.25F, 0.06F};
    private final ModelPart root, body, fire, neck, neckB, head, jaw, loin, haunch, coal;
    private final ModelPart[] ears = new ModelPart[2], blades = new ModelPart[2], tongue = new ModelPart[2], tail = new ModelPart[4];
    private final ModelPart[] legs = new ModelPart[6], shins = new ModelPart[6], paws = new ModelPart[6];
    private final ModelPart[][] ribs = new ModelPart[2][5];
    /** Quills and how far along its back each stands: a shiver runs down them from the nape to the rump. */
    private final List<ModelPart> quills = new ArrayList<>();
    private final List<Float> along = new ArrayList<>();

    public GreatNightmareModel(ModelPart part) {
        this.root = part.getChild("root");
        this.body = this.root.getChild("body");
        this.fire = this.body.getChild("fire");
        this.neck = this.body.getChild("neck");
        this.neckB = this.neck.getChild("neck_b");
        this.head = this.neckB.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.tongue[0] = this.jaw.getChild("tongue");
        this.tongue[1] = this.tongue[0].getChild("tongue_b");
        this.loin = this.body.getChild("loin");
        this.haunch = this.loin.getChild("haunch");
        ModelPart at = this.haunch;
        for (int i = 0; i < 4; i++) {
            this.tail[i] = at = at.getChild(new String[]{"tail", "tail_b", "tail_c", "tail_d"}[i]);
        }
        this.coal = at.getChild("coal");
        for (int s = 0; s < 2; s++) {
            this.ears[s] = this.head.getChild("ear_" + SIDES[s]);
            this.blades[s] = this.body.getChild("blade_" + SIDES[s]);
            for (int k = 0; k < 5; k++) {
                this.ribs[s][k] = this.body.getChild("rib_" + SIDES[s] + k);
            }
            for (int pair = 0; pair < 3; pair++) {
                int i = pair * 2 + s;
                this.legs[i] = this.root.getChild("leg_" + SIDES[s] + pair);
                this.shins[i] = this.legs[i].getChild("shin_" + SIDES[s] + pair);
                this.paws[i] = this.shins[i].getChild("paw_" + SIDES[s] + pair);
            }
        }
        for (int k = 0; k < 3; k++) {
            this.row(k < 2 ? this.neck : this.neckB, "nape", k, k == 2 ? 0.0F : 2.0F - k);
        }
        for (int k = 0; k < 4; k++) {
            this.row(this.body, "quill", k, 3.0F + k);
        }
        for (int k = 0; k < 2; k++) {
            this.row(this.haunch, "rump", k, 8.0F + k);
        }
    }

    private void row(ModelPart of, String name, int k, float far) {
        for (String n : new String[]{name + k, name + "_right" + k, name + "_left" + k}) {
            this.quills.add(of.getChild(n));
            this.along.add(far);
        }
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData top = data.getRoot();
        ModelPartData root = top.addChild("root", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        // the chest: hide over the spine, a breast, a wall behind, and the breastbone; between them nothing but ribs
        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(56, 0).cuboid(-8.0F, -11.0F, -11.0F, 16.0F, 6.0F, 23.0F).uv(180, 49).cuboid(-7.0F, -9.0F, -14.0F, 14.0F, 17.0F, 4.0F).uv(0, 71).cuboid(-6.0F, -8.0F, 10.0F, 12.0F, 14.0F, 4.0F).uv(194, 0).cuboid(-2.5F, 8.0F, -12.0F, 5.0F, 3.0F, 22.0F), ModelTransform.pivot(0.0F, -27.0F, -6.0F));
        // what burns in there: the flames, and the heart of them
        ModelPartData fire = body.addChild("fire", ModelPartBuilder.create().uv(0, 0).cuboid(-5.0F, -5.0F, -9.0F, 10.0F, 12.0F, 18.0F).uv(56, 29).cuboid(-3.5F, -3.5F, -7.5F, 7.0F, 9.0F, 15.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        // the ribs, five to a side
        ModelPartData rib_right0 = body.addChild("rib_right0", ModelPartBuilder.create().uv(246, 40).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.of(-7.4F, -6.2F, -8.6F, 0.05F, 0.0F, 0.42F));
        ModelPartData rib_left0 = body.addChild("rib_left0", ModelPartBuilder.create().mirrored().uv(246, 40).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.of(7.4F, -6.2F, -8.6F, 0.05F, 0.0F, -0.42F));
        ModelPartData rib_right0_b = rib_right0.addChild("rib_right0_b", ModelPartBuilder.create().uv(108, 102).cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.of(0.0F, 6.6F, 0.0F, 0.0F, 0.0F, -0.48F));
        ModelPartData rib_left0_b = rib_left0.addChild("rib_left0_b", ModelPartBuilder.create().mirrored().uv(108, 102).cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.of(0.0F, 6.6F, 0.0F, 0.0F, 0.0F, 0.48F));
        ModelPartData rib_right0_c = rib_right0_b.addChild("rib_right0_c", ModelPartBuilder.create().uv(92, 99).cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 7.5F, 2.0F), ModelTransform.of(0.0F, 6.2F, 0.0F, 0.0F, 0.0F, -0.82F));
        ModelPartData rib_left0_c = rib_left0_b.addChild("rib_left0_c", ModelPartBuilder.create().mirrored().uv(92, 99).cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 7.5F, 2.0F), ModelTransform.of(0.0F, 6.2F, 0.0F, 0.0F, 0.0F, 0.82F));
        ModelPartData rib_right1 = body.addChild("rib_right1", ModelPartBuilder.create().uv(226, 110).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.of(-7.4F, -6.2F, -4.4F, 0.05F, 0.0F, 0.42F));
        ModelPartData rib_left1 = body.addChild("rib_left1", ModelPartBuilder.create().mirrored().uv(226, 110).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.of(7.4F, -6.2F, -4.4F, 0.05F, 0.0F, -0.42F));
        ModelPartData rib_right1_b = rib_right1.addChild("rib_right1_b", ModelPartBuilder.create().uv(234, 110).cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.of(0.0F, 6.6F, 0.0F, 0.0F, 0.0F, -0.48F));
        ModelPartData rib_left1_b = rib_left1.addChild("rib_left1_b", ModelPartBuilder.create().mirrored().uv(234, 110).cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.of(0.0F, 6.6F, 0.0F, 0.0F, 0.0F, 0.48F));
        ModelPartData rib_right1_c = rib_right1_b.addChild("rib_right1_c", ModelPartBuilder.create().uv(70, 101).cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 7.5F, 2.0F), ModelTransform.of(0.0F, 6.2F, 0.0F, 0.0F, 0.0F, -0.82F));
        ModelPartData rib_left1_c = rib_left1_b.addChild("rib_left1_c", ModelPartBuilder.create().mirrored().uv(70, 101).cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 7.5F, 2.0F), ModelTransform.of(0.0F, 6.2F, 0.0F, 0.0F, 0.0F, 0.82F));
        ModelPartData rib_right2 = body.addChild("rib_right2", ModelPartBuilder.create().uv(60, 111).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.of(-7.4F, -6.2F, -0.2F, 0.05F, 0.0F, 0.42F));
        ModelPartData rib_left2 = body.addChild("rib_left2", ModelPartBuilder.create().mirrored().uv(60, 111).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.of(7.4F, -6.2F, -0.2F, 0.05F, 0.0F, -0.42F));
        ModelPartData rib_right2_b = rib_right2.addChild("rib_right2_b", ModelPartBuilder.create().uv(68, 111).cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.of(0.0F, 6.6F, 0.0F, 0.0F, 0.0F, -0.48F));
        ModelPartData rib_left2_b = rib_left2.addChild("rib_left2_b", ModelPartBuilder.create().mirrored().uv(68, 111).cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.of(0.0F, 6.6F, 0.0F, 0.0F, 0.0F, 0.48F));
        ModelPartData rib_right2_c = rib_right2_b.addChild("rib_right2_c", ModelPartBuilder.create().uv(78, 101).cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 7.5F, 2.0F), ModelTransform.of(0.0F, 6.2F, 0.0F, 0.0F, 0.0F, -0.82F));
        ModelPartData rib_left2_c = rib_left2_b.addChild("rib_left2_c", ModelPartBuilder.create().mirrored().uv(78, 101).cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 7.5F, 2.0F), ModelTransform.of(0.0F, 6.2F, 0.0F, 0.0F, 0.0F, 0.82F));
        ModelPartData rib_right3 = body.addChild("rib_right3", ModelPartBuilder.create().uv(76, 111).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.of(-7.4F, -6.2F, 4.0F, 0.05F, 0.0F, 0.42F));
        ModelPartData rib_left3 = body.addChild("rib_left3", ModelPartBuilder.create().mirrored().uv(76, 111).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.of(7.4F, -6.2F, 4.0F, 0.05F, 0.0F, -0.42F));
        ModelPartData rib_right3_b = rib_right3.addChild("rib_right3_b", ModelPartBuilder.create().uv(108, 111).cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.of(0.0F, 6.6F, 0.0F, 0.0F, 0.0F, -0.48F));
        ModelPartData rib_left3_b = rib_left3.addChild("rib_left3_b", ModelPartBuilder.create().mirrored().uv(108, 111).cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.of(0.0F, 6.6F, 0.0F, 0.0F, 0.0F, 0.48F));
        ModelPartData rib_right3_c = rib_right3_b.addChild("rib_right3_c", ModelPartBuilder.create().uv(116, 101).cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 7.5F, 2.0F), ModelTransform.of(0.0F, 6.2F, 0.0F, 0.0F, 0.0F, -0.82F));
        ModelPartData rib_left3_c = rib_left3_b.addChild("rib_left3_c", ModelPartBuilder.create().mirrored().uv(116, 101).cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 7.5F, 2.0F), ModelTransform.of(0.0F, 6.2F, 0.0F, 0.0F, 0.0F, 0.82F));
        ModelPartData rib_right4 = body.addChild("rib_right4", ModelPartBuilder.create().uv(116, 111).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.of(-7.4F, -6.2F, 8.2F, 0.05F, 0.0F, 0.42F));
        ModelPartData rib_left4 = body.addChild("rib_left4", ModelPartBuilder.create().mirrored().uv(116, 111).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.of(7.4F, -6.2F, 8.2F, 0.05F, 0.0F, -0.42F));
        ModelPartData rib_right4_b = rib_right4.addChild("rib_right4_b", ModelPartBuilder.create().uv(124, 111).cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.of(0.0F, 6.6F, 0.0F, 0.0F, 0.0F, -0.48F));
        ModelPartData rib_left4_b = rib_left4.addChild("rib_left4_b", ModelPartBuilder.create().mirrored().uv(124, 111).cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 7.0F, 2.0F), ModelTransform.of(0.0F, 6.6F, 0.0F, 0.0F, 0.0F, 0.48F));
        ModelPartData rib_right4_c = rib_right4_b.addChild("rib_right4_c", ModelPartBuilder.create().uv(124, 101).cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 7.5F, 2.0F), ModelTransform.of(0.0F, 6.2F, 0.0F, 0.0F, 0.0F, -0.82F));
        ModelPartData rib_left4_c = rib_left4_b.addChild("rib_left4_c", ModelPartBuilder.create().mirrored().uv(124, 101).cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 7.5F, 2.0F), ModelTransform.of(0.0F, 6.2F, 0.0F, 0.0F, 0.0F, 0.82F));
        ModelPartData hump = body.addChild("hump", ModelPartBuilder.create().uv(0, 30).cuboid(-6.5F, -4.0F, -6.0F, 13.0F, 8.0F, 13.0F).uv(0, 89).cuboid(-4.5F, -6.0F, -4.0F, 9.0F, 3.0F, 9.0F), ModelTransform.of(0.0F, -11.6F, -3.4F, -0.1F, 0.0F, 0.0F));
        // shoulder blades, that stand out of the hide
        ModelPartData blade_right = body.addChild("blade_right", ModelPartBuilder.create().uv(100, 29).cuboid(-3.0F, -6.0F, -5.0F, 5.0F, 14.0F, 10.0F).uv(100, 87).cuboid(-3.6F, -8.0F, -3.0F, 2.0F, 9.0F, 6.0F), ModelTransform.of(-7.8F, -6.0F, -5.6F, 0.18F, 0.0F, 0.16F));
        ModelPartData blade_left = body.addChild("blade_left", ModelPartBuilder.create().mirrored().uv(100, 29).cuboid(-2.0F, -6.0F, -5.0F, 5.0F, 14.0F, 10.0F).uv(100, 87).cuboid(1.6F, -8.0F, -3.0F, 2.0F, 9.0F, 6.0F), ModelTransform.of(7.8F, -6.0F, -5.6F, 0.18F, 0.0F, -0.16F));
        // a waist one could put one's arms about, the knots of the spine along it, and haunches lower than the shoulders
        ModelPartData loin = body.addChild("loin", ModelPartBuilder.create().uv(0, 51).cuboid(-4.5F, -5.0F, 0.0F, 9.0F, 8.0F, 12.0F), ModelTransform.pivot(0.0F, -3.4F, 12.0F));
        ModelPartData knot0 = loin.addChild("knot0", ModelPartBuilder.create().uv(148, 120).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 3.0F, 3.0F).uv(250, 111).cuboid(-0.5F, -4.0F, -0.5F, 1.0F, 3.0F, 2.0F), ModelTransform.of(0.0F, -5.0F, 2.0F, -0.35F, 0.0F, 0.0F));
        ModelPartData knot1 = loin.addChild("knot1", ModelPartBuilder.create().uv(160, 120).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 3.0F, 3.0F).uv(84, 126).cuboid(-0.5F, -4.0F, -0.5F, 1.0F, 3.0F, 2.0F), ModelTransform.of(0.0F, -5.0F, 6.0F, -0.35F, 0.0F, 0.0F));
        ModelPartData knot2 = loin.addChild("knot2", ModelPartBuilder.create().uv(172, 120).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 3.0F, 3.0F).uv(90, 126).cuboid(-0.5F, -4.0F, -0.5F, 1.0F, 3.0F, 2.0F), ModelTransform.of(0.0F, -5.0F, 10.0F, -0.35F, 0.0F, 0.0F));
        ModelPartData haunch = loin.addChild("haunch", ModelPartBuilder.create().uv(194, 25).cuboid(-7.5F, -6.0F, 0.0F, 15.0F, 13.0F, 11.0F).uv(0, 101).cuboid(-5.5F, -8.0F, 1.0F, 11.0F, 3.0F, 8.0F), ModelTransform.pivot(0.0F, 0.6F, 11.0F));
        // quills: one row along the middle, and shorter ones to either side, that lift when it strikes
        ModelPartData quill0 = body.addChild("quill0", ModelPartBuilder.create().uv(202, 70).cuboid(-1.0F, -11.0F, -2.0F, 2.0F, 13.0F, 4.0F).uv(250, 68).cuboid(-0.5F, -15.0F, -1.0F, 1.0F, 4.0F, 2.0F), ModelTransform.of(0.0F, -15.0F, -8.5F, -0.45F, 0.0F, 0.0F));
        ModelPartData quill1 = body.addChild("quill1", ModelPartBuilder.create().uv(180, 27).cuboid(-1.0F, -13.0F, -2.0F, 2.0F, 15.0F, 4.0F).uv(250, 74).cuboid(-0.5F, -17.0F, -1.0F, 1.0F, 4.0F, 2.0F), ModelTransform.of(0.0F, -16.6F, -4.0F, -0.6F, 0.0F, 0.0F));
        ModelPartData quill2 = body.addChild("quill2", ModelPartBuilder.create().uv(168, 52).cuboid(-1.0F, -12.0F, -2.0F, 2.0F, 14.0F, 4.0F).uv(250, 80).cuboid(-0.5F, -16.0F, -1.0F, 1.0F, 4.0F, 2.0F), ModelTransform.of(0.0F, -16.4F, 1.0F, -0.74F, 0.0F, 0.0F));
        ModelPartData quill3 = body.addChild("quill3", ModelPartBuilder.create().uv(146, 71).cuboid(-1.0F, -10.0F, -2.0F, 2.0F, 12.0F, 4.0F).uv(86, 101).cuboid(-0.5F, -14.0F, -1.0F, 1.0F, 4.0F, 2.0F), ModelTransform.of(0.0F, -13.0F, 6.0F, -0.86F, 0.0F, 0.0F));
        ModelPartData quill_right0 = body.addChild("quill_right0", ModelPartBuilder.create().uv(158, 86).cuboid(-1.0F, -9.0F, -1.5F, 2.0F, 11.0F, 3.0F).uv(52, 38).cuboid(-0.5F, -12.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-4.6F, -13.6F, -7.0F, -0.5F, 0.0F, -0.34F));
        ModelPartData quill_left0 = body.addChild("quill_left0", ModelPartBuilder.create().mirrored().uv(158, 86).cuboid(-1.0F, -9.0F, -1.5F, 2.0F, 11.0F, 3.0F).uv(52, 38).cuboid(-0.5F, -12.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(4.6F, -13.6F, -7.0F, -0.5F, 0.0F, 0.34F));
        ModelPartData quill_right1 = body.addChild("quill_right1", ModelPartBuilder.create().uv(246, 25).cuboid(-1.0F, -10.0F, -1.5F, 2.0F, 12.0F, 3.0F).uv(52, 42).cuboid(-0.5F, -13.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-5.2F, -14.0F, -2.0F, -0.66F, 0.0F, -0.42F));
        ModelPartData quill_left1 = body.addChild("quill_left1", ModelPartBuilder.create().mirrored().uv(246, 25).cuboid(-1.0F, -10.0F, -1.5F, 2.0F, 12.0F, 3.0F).uv(52, 42).cuboid(-0.5F, -13.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(5.2F, -14.0F, -2.0F, -0.66F, 0.0F, 0.42F));
        ModelPartData quill_right2 = body.addChild("quill_right2", ModelPartBuilder.create().uv(116, 87).cuboid(-1.0F, -9.0F, -1.5F, 2.0F, 11.0F, 3.0F).uv(130, 45).cuboid(-0.5F, -12.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-5.0F, -12.8F, 3.4F, -0.8F, 0.0F, -0.44F));
        ModelPartData quill_left2 = body.addChild("quill_left2", ModelPartBuilder.create().mirrored().uv(116, 87).cuboid(-1.0F, -9.0F, -1.5F, 2.0F, 11.0F, 3.0F).uv(130, 45).cuboid(-0.5F, -12.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(5.0F, -12.8F, 3.4F, -0.8F, 0.0F, 0.44F));
        ModelPartData quill_right3 = body.addChild("quill_right3", ModelPartBuilder.create().uv(190, 100).cuboid(-1.0F, -7.0F, -1.5F, 2.0F, 9.0F, 3.0F).uv(52, 46).cuboid(-0.5F, -10.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-4.6F, -10.4F, 8.0F, -0.92F, 0.0F, -0.4F));
        ModelPartData quill_left3 = body.addChild("quill_left3", ModelPartBuilder.create().mirrored().uv(190, 100).cuboid(-1.0F, -7.0F, -1.5F, 2.0F, 9.0F, 3.0F).uv(52, 46).cuboid(-0.5F, -10.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(4.6F, -10.4F, 8.0F, -0.92F, 0.0F, 0.4F));
        ModelPartData rump0 = haunch.addChild("rump0", ModelPartBuilder.create().uv(148, 87).cuboid(-1.0F, -8.0F, -1.5F, 2.0F, 10.0F, 3.0F).uv(252, 49).cuboid(-0.5F, -11.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(0.0F, -7.0F, 2.5F, -0.62F, 0.0F, 0.0F));
        ModelPartData rump_right0 = haunch.addChild("rump_right0", ModelPartBuilder.create().uv(244, 100).cuboid(-1.0F, -6.0F, -1.5F, 2.0F, 8.0F, 3.0F).uv(188, 46).cuboid(-0.5F, -8.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-4.4F, -5.6F, 3.1F, -0.62F, 0.0F, -0.42F));
        ModelPartData rump_left0 = haunch.addChild("rump_left0", ModelPartBuilder.create().mirrored().uv(244, 100).cuboid(-1.0F, -6.0F, -1.5F, 2.0F, 8.0F, 3.0F).uv(188, 46).cuboid(-0.5F, -8.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(4.4F, -5.6F, 3.1F, -0.62F, 0.0F, 0.42F));
        ModelPartData rump1 = haunch.addChild("rump1", ModelPartBuilder.create().uv(200, 100).cuboid(-1.0F, -7.0F, -1.5F, 2.0F, 9.0F, 3.0F).uv(252, 53).cuboid(-0.5F, -10.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(0.0F, -7.0F, 7.0F, -0.76F, 0.0F, 0.0F));
        ModelPartData rump_right1 = haunch.addChild("rump_right1", ModelPartBuilder.create().uv(60, 101).cuboid(-1.0F, -5.0F, -1.5F, 2.0F, 7.0F, 3.0F).uv(130, 49).cuboid(-0.5F, -7.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-4.4F, -5.6F, 7.6F, -0.76F, 0.0F, -0.42F));
        ModelPartData rump_left1 = haunch.addChild("rump_left1", ModelPartBuilder.create().mirrored().uv(60, 101).cuboid(-1.0F, -5.0F, -1.5F, 2.0F, 7.0F, 3.0F).uv(130, 49).cuboid(-0.5F, -7.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(4.4F, -5.6F, 7.6F, -0.76F, 0.0F, 0.42F));
        // a long neck, carried low
        ModelPartData neck = body.addChild("neck", ModelPartBuilder.create().uv(134, 28).cuboid(-5.0F, -6.0F, -10.0F, 10.0F, 11.0F, 13.0F), ModelTransform.of(0.0F, -4.0F, -11.0F, 0.25F, 0.0F, 0.0F));
        ModelPartData neck_b = neck.addChild("neck_b", ModelPartBuilder.create().uv(216, 49).cuboid(-4.0F, -4.6F, -8.0F, 8.0F, 9.0F, 10.0F), ModelTransform.of(0.0F, -0.6F, -9.0F, 0.06F, 0.0F, 0.0F));
        ModelPartData nape0 = neck.addChild("nape0", ModelPartBuilder.create().uv(158, 71).cuboid(-1.0F, -10.0F, -1.5F, 2.0F, 12.0F, 3.0F).uv(252, 57).cuboid(-0.5F, -13.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(0.0F, -5.6F, -1.5F, -0.52F, 0.0F, 0.0F));
        ModelPartData nape_right0 = neck.addChild("nape_right0", ModelPartBuilder.create().uv(248, 0).cuboid(-1.0F, -8.0F, -1.0F, 2.0F, 10.0F, 2.0F).uv(52, 50).cuboid(-0.5F, -10.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-3.2F, -4.8F, -0.7F, -0.52F, 0.0F, -0.46F));
        ModelPartData nape_left0 = neck.addChild("nape_left0", ModelPartBuilder.create().mirrored().uv(248, 0).cuboid(-1.0F, -8.0F, -1.0F, 2.0F, 10.0F, 2.0F).uv(52, 50).cuboid(-0.5F, -10.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(3.2F, -4.8F, -0.7F, -0.52F, 0.0F, 0.46F));
        ModelPartData nape1 = neck.addChild("nape1", ModelPartBuilder.create().uv(126, 87).cuboid(-1.0F, -9.0F, -1.5F, 2.0F, 11.0F, 3.0F).uv(252, 61).cuboid(-0.5F, -12.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(0.0F, -5.6F, -6.5F, -0.44F, 0.0F, 0.0F));
        ModelPartData nape_right1 = neck.addChild("nape_right1", ModelPartBuilder.create().uv(122, 53).cuboid(-1.0F, -7.0F, -1.0F, 2.0F, 9.0F, 2.0F).uv(252, 65).cuboid(-0.5F, -9.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-3.2F, -4.8F, -5.7F, -0.44F, 0.0F, -0.46F));
        ModelPartData nape_left1 = neck.addChild("nape_left1", ModelPartBuilder.create().mirrored().uv(122, 53).cuboid(-1.0F, -7.0F, -1.0F, 2.0F, 9.0F, 2.0F).uv(252, 65).cuboid(-0.5F, -9.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(3.2F, -4.8F, -5.7F, -0.44F, 0.0F, 0.46F));
        ModelPartData nape2 = neck_b.addChild("nape2", ModelPartBuilder.create().uv(202, 87).cuboid(-1.0F, -8.0F, -1.5F, 2.0F, 10.0F, 3.0F).uv(198, 88).cuboid(-0.5F, -11.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(0.0F, -4.4F, -3.4F, -0.38F, 0.0F, 0.0F));
        ModelPartData nape_right2 = neck_b.addChild("nape_right2", ModelPartBuilder.create().uv(210, 101).cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 8.0F, 2.0F).uv(132, 109).cuboid(-0.5F, -8.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(-2.6F, -3.6F, -2.6F, -0.38F, 0.0F, -0.46F));
        ModelPartData nape_left2 = neck_b.addChild("nape_left2", ModelPartBuilder.create().mirrored().uv(210, 101).cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 8.0F, 2.0F).uv(132, 109).cuboid(-0.5F, -8.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(2.6F, -3.6F, -2.6F, -0.38F, 0.0F, 0.46F));
        // the head: a bare skull, long as a horse's, and in its sockets two sparks
        ModelPartData head = neck_b.addChild("head", ModelPartBuilder.create().uv(42, 53).cuboid(-6.0F, -6.0F, -7.0F, 12.0F, 9.0F, 9.0F).uv(84, 53).cuboid(-3.0F, -2.6F, -19.0F, 6.0F, 5.0F, 13.0F).uv(0, 112).cuboid(-4.5F, 0.2F, -10.0F, 9.0F, 2.6F, 5.0F).uv(164, 100).cuboid(-1.5F, -3.6F, -17.0F, 3.0F, 2.0F, 10.0F), ModelTransform.pivot(0.0F, -0.6F, -7.4F));
        ModelPartData ridge_right = head.addChild("ridge_right", ModelPartBuilder.create().uv(50, 120).cuboid(-3.2F, -1.4F, -2.4F, 6.0F, 2.0F, 5.0F).uv(72, 120).cuboid(-4.2F, -0.6F, -1.4F, 2.0F, 3.0F, 4.0F), ModelTransform.of(-3.2F, -5.2F, -6.2F, 0.1F, 0.16F, -0.24F));
        ModelPartData ridge_left = head.addChild("ridge_left", ModelPartBuilder.create().mirrored().uv(50, 120).cuboid(-2.8F, -1.4F, -2.4F, 6.0F, 2.0F, 5.0F).uv(72, 120).cuboid(2.2F, -0.6F, -1.4F, 2.0F, 3.0F, 4.0F), ModelTransform.of(3.2F, -5.2F, -6.2F, 0.1F, -0.16F, 0.24F));
        ModelPartData cheek_right = head.addChild("cheek_right", ModelPartBuilder.create().uv(38, 101).cuboid(-1.0F, -1.2F, -6.0F, 2.0F, 2.0F, 9.0F).uv(138, 120).cuboid(-1.0F, 0.0F, 1.0F, 2.0F, 4.0F, 3.0F), ModelTransform.of(-6.0F, 1.2F, -1.8F, 0.06F, -0.2F, 0.0F));
        ModelPartData cheek_left = head.addChild("cheek_left", ModelPartBuilder.create().mirrored().uv(38, 101).cuboid(-1.0F, -1.2F, -6.0F, 2.0F, 2.0F, 9.0F).uv(138, 120).cuboid(-1.0F, 0.0F, 1.0F, 2.0F, 4.0F, 3.0F), ModelTransform.of(6.0F, 1.2F, -1.8F, 0.06F, 0.2F, 0.0F));
        ModelPartData fang_right = head.addChild("fang_right", ModelPartBuilder.create().uv(122, 64).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F).uv(198, 92).cuboid(-0.5F, 4.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-2.7F, 1.8F, -17.6F, -0.08F, 0.0F, 0.1F));
        ModelPartData fang_left = head.addChild("fang_left", ModelPartBuilder.create().mirrored().uv(122, 64).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F).uv(198, 92).cuboid(-0.5F, 4.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(2.7F, 1.8F, -17.6F, -0.08F, 0.0F, -0.1F));
        ModelPartData fore_right = head.addChild("fore_right", ModelPartBuilder.create().uv(148, 126).cuboid(-0.8F, 0.0F, -0.8F, 1.6F, 2.0F, 1.6F).uv(42, 51).cuboid(-0.5F, 2.0F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(-0.9F, 1.9F, -18.4F, -0.1F, 0.0F, 0.04F));
        ModelPartData fore_left = head.addChild("fore_left", ModelPartBuilder.create().mirrored().uv(148, 126).cuboid(-0.8F, 0.0F, -0.8F, 1.6F, 2.0F, 1.6F).uv(42, 51).cuboid(-0.5F, 2.0F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(0.9F, 1.9F, -18.4F, -0.1F, 0.0F, -0.04F));
        ModelPartData molar_right0 = head.addChild("molar_right0", ModelPartBuilder.create().uv(156, 126).cuboid(-0.8F, 0.0F, -0.8F, 1.6F, 2.0F, 1.6F).uv(46, 51).cuboid(-0.5F, 2.0F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(-2.9F, 2.0F, -14.6F, 0.0F, 0.0F, 0.06F));
        ModelPartData molar_left0 = head.addChild("molar_left0", ModelPartBuilder.create().mirrored().uv(156, 126).cuboid(-0.8F, 0.0F, -0.8F, 1.6F, 2.0F, 1.6F).uv(46, 51).cuboid(-0.5F, 2.0F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(2.9F, 2.0F, -14.6F, 0.0F, 0.0F, -0.06F));
        ModelPartData molar_right1 = head.addChild("molar_right1", ModelPartBuilder.create().uv(206, 120).cuboid(-0.8F, 0.0F, -0.8F, 1.6F, 3.0F, 1.6F).uv(86, 107).cuboid(-0.5F, 3.0F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(-2.9F, 2.0F, -12.4F, 0.0F, 0.0F, 0.06F));
        ModelPartData molar_left1 = head.addChild("molar_left1", ModelPartBuilder.create().mirrored().uv(206, 120).cuboid(-0.8F, 0.0F, -0.8F, 1.6F, 3.0F, 1.6F).uv(86, 107).cuboid(-0.5F, 3.0F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(2.9F, 2.0F, -12.4F, 0.0F, 0.0F, -0.06F));
        ModelPartData molar_right2 = head.addChild("molar_right2", ModelPartBuilder.create().uv(164, 126).cuboid(-0.8F, 0.0F, -0.8F, 1.6F, 2.0F, 1.6F).uv(98, 118).cuboid(-0.5F, 2.0F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(-2.9F, 2.0F, -10.2F, 0.0F, 0.0F, 0.06F));
        ModelPartData molar_left2 = head.addChild("molar_left2", ModelPartBuilder.create().mirrored().uv(164, 126).cuboid(-0.8F, 0.0F, -0.8F, 1.6F, 2.0F, 1.6F).uv(98, 118).cuboid(-0.5F, 2.0F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(2.9F, 2.0F, -10.2F, 0.0F, 0.0F, -0.06F));
        ModelPartData molar_right3 = head.addChild("molar_right3", ModelPartBuilder.create().uv(172, 126).cuboid(-0.8F, 0.0F, -0.8F, 1.6F, 2.0F, 1.6F).uv(102, 118).cuboid(-0.5F, 2.0F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(-2.9F, 2.0F, -8.0F, 0.0F, 0.0F, 0.06F));
        ModelPartData molar_left3 = head.addChild("molar_left3", ModelPartBuilder.create().mirrored().uv(172, 126).cuboid(-0.8F, 0.0F, -0.8F, 1.6F, 2.0F, 1.6F).uv(102, 118).cuboid(-0.5F, 2.0F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(2.9F, 2.0F, -8.0F, 0.0F, 0.0F, -0.06F));
        ModelPartData ear_right = head.addChild("ear_right", ModelPartBuilder.create().uv(28, 112).cuboid(-1.5F, -1.0F, 0.0F, 3.0F, 2.0F, 6.0F).uv(184, 120).cuboid(-1.0F, -0.5F, 5.0F, 2.0F, 1.0F, 4.0F), ModelTransform.of(-4.6F, -3.4F, 1.0F, 0.45F, -0.5F, -0.2F));
        ModelPartData ear_left = head.addChild("ear_left", ModelPartBuilder.create().mirrored().uv(28, 112).cuboid(-1.5F, -1.0F, 0.0F, 3.0F, 2.0F, 6.0F).uv(184, 120).cuboid(-1.0F, -0.5F, 5.0F, 2.0F, 1.0F, 4.0F), ModelTransform.of(4.6F, -3.4F, 1.0F, 0.45F, 0.5F, 0.2F));
        // its jaw: two bars that meet in the chin, and nothing between them
        ModelPartData jaw = head.addChild("jaw", ModelPartBuilder.create().uv(98, 120).cuboid(-3.5F, 0.0F, -16.4F, 7.0F, 3.0F, 4.0F).uv(216, 68).cuboid(-4.0F, 0.0F, -13.0F, 2.0F, 3.0F, 15.0F).uv(168, 70).cuboid(2.0F, 0.0F, -13.0F, 2.0F, 3.0F, 15.0F).uv(14, 120).cuboid(-4.4F, -3.0F, -0.6F, 2.0F, 4.0F, 3.6F).uv(26, 120).cuboid(2.4F, -3.0F, -0.6F, 2.0F, 4.0F, 3.6F), ModelTransform.of(0.0F, 3.2F, -1.6F, 0.3F, 0.0F, 0.0F));
        ModelPartData tusk_right = jaw.addChild("tusk_right", ModelPartBuilder.create().uv(100, 102).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F).uv(198, 96).cuboid(-0.5F, -7.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(-2.6F, 0.0F, -15.4F, 0.1F, 0.0F, -0.1F));
        ModelPartData tusk_left = jaw.addChild("tusk_left", ModelPartBuilder.create().mirrored().uv(100, 102).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F).uv(198, 96).cuboid(-0.5F, -7.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(2.6F, 0.0F, -15.4F, 0.1F, 0.0F, 0.1F));
        ModelPartData low_right0 = jaw.addChild("low_right0", ModelPartBuilder.create().uv(50, 127).cuboid(-0.8F, -2.0F, -0.8F, 1.6F, 2.0F, 1.6F).uv(222, 123).cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(-3.0F, 0.1F, -12.0F, 0.0F, 0.0F, -0.05F));
        ModelPartData low_left0 = jaw.addChild("low_left0", ModelPartBuilder.create().mirrored().uv(50, 127).cuboid(-0.8F, -2.0F, -0.8F, 1.6F, 2.0F, 1.6F).uv(222, 123).cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(3.0F, 0.1F, -12.0F, 0.0F, 0.0F, 0.05F));
        ModelPartData low_right1 = jaw.addChild("low_right1", ModelPartBuilder.create().uv(214, 120).cuboid(-0.8F, -3.0F, -0.8F, 1.6F, 3.0F, 1.6F).uv(66, 127).cuboid(-0.5F, -4.0F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(-3.0F, 0.1F, -9.6F, 0.0F, 0.0F, -0.05F));
        ModelPartData low_left1 = jaw.addChild("low_left1", ModelPartBuilder.create().mirrored().uv(214, 120).cuboid(-0.8F, -3.0F, -0.8F, 1.6F, 3.0F, 1.6F).uv(66, 127).cuboid(-0.5F, -4.0F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(3.0F, 0.1F, -9.6F, 0.0F, 0.0F, 0.05F));
        ModelPartData low_right2 = jaw.addChild("low_right2", ModelPartBuilder.create().uv(58, 127).cuboid(-0.8F, -2.0F, -0.8F, 1.6F, 2.0F, 1.6F).uv(70, 127).cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(-3.0F, 0.1F, -7.2F, 0.0F, 0.0F, -0.05F));
        ModelPartData low_left2 = jaw.addChild("low_left2", ModelPartBuilder.create().mirrored().uv(58, 127).cuboid(-0.8F, -2.0F, -0.8F, 1.6F, 2.0F, 1.6F).uv(70, 127).cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.of(3.0F, 0.1F, -7.2F, 0.0F, 0.0F, 0.05F));
        ModelPartData tongue = jaw.addChild("tongue", ModelPartBuilder.create().uv(86, 109).cuboid(-1.5F, 0.0F, -7.0F, 3.0F, 1.0F, 8.0F), ModelTransform.pivot(0.0F, 0.8F, -2.0F));
        ModelPartData tongue_b = tongue.addChild("tongue_b", ModelPartBuilder.create().uv(120, 120).cuboid(-1.5F, 0.0F, -6.0F, 3.0F, 1.0F, 6.0F).uv(180, 46).cuboid(-1.0F, 0.0F, -8.0F, 2.0F, 1.0F, 2.0F), ModelTransform.pivot(0.0F, 0.0F, -6.6F));
        // antlers like burnt branches, their ends still glowing
        ModelPartData antler_right = head.addChild("antler_right", ModelPartBuilder.create().uv(136, 87).cuboid(-1.5F, -9.0F, -1.5F, 3.0F, 10.0F, 3.0F), ModelTransform.of(-3.6F, -5.0F, -0.4F, -0.62F, 0.0F, -0.78F));
        ModelPartData antler_left = head.addChild("antler_left", ModelPartBuilder.create().mirrored().uv(136, 87).cuboid(-1.5F, -9.0F, -1.5F, 3.0F, 10.0F, 3.0F), ModelTransform.of(3.6F, -5.0F, -0.4F, -0.62F, 0.0F, 0.78F));
        ModelPartData antler_right_b = antler_right.addChild("antler_right_b", ModelPartBuilder.create().uv(248, 12).cuboid(-1.5F, -9.0F, -1.25F, 2.5F, 10.0F, 2.5F), ModelTransform.of(0.0F, -8.6F, 0.0F, 0.3F, 0.0F, 0.44F));
        ModelPartData antler_left_b = antler_left.addChild("antler_left_b", ModelPartBuilder.create().mirrored().uv(248, 12).cuboid(-1.0F, -9.0F, -1.25F, 2.5F, 10.0F, 2.5F), ModelTransform.of(0.0F, -8.6F, 0.0F, 0.3F, 0.0F, -0.44F));
        ModelPartData antler_right_c = antler_right_b.addChild("antler_right_c", ModelPartBuilder.create().uv(92, 88).cuboid(-1.0F, -8.0F, -1.0F, 2.0F, 9.0F, 2.0F), ModelTransform.of(0.0F, -8.6F, 0.0F, 0.34F, 0.0F, 0.42F));
        ModelPartData antler_left_c = antler_left_b.addChild("antler_left_c", ModelPartBuilder.create().mirrored().uv(92, 88).cuboid(-1.0F, -8.0F, -1.0F, 2.0F, 9.0F, 2.0F), ModelTransform.of(0.0F, -8.6F, 0.0F, 0.34F, 0.0F, -0.42F));
        ModelPartData antler_right_d = antler_right_c.addChild("antler_right_d", ModelPartBuilder.create().uv(130, 29).cuboid(-0.5F, -6.0F, -0.5F, 1.0F, 7.0F, 1.0F), ModelTransform.of(0.0F, -7.6F, 0.0F, 0.2F, 0.0F, 0.34F));
        ModelPartData antler_left_d = antler_left_c.addChild("antler_left_d", ModelPartBuilder.create().mirrored().uv(130, 29).cuboid(-0.5F, -6.0F, -0.5F, 1.0F, 7.0F, 1.0F), ModelTransform.of(0.0F, -7.6F, 0.0F, 0.2F, 0.0F, -0.34F));
        ModelPartData tine_right0 = antler_right.addChild("tine_right0", ModelPartBuilder.create().uv(210, 111).cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 7.0F, 2.0F).uv(132, 101).cuboid(-0.5F, -9.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(0.0F, -5.6F, -0.6F, 0.98F, 0.0F, -0.1F));
        ModelPartData tine_left0 = antler_left.addChild("tine_left0", ModelPartBuilder.create().mirrored().uv(210, 111).cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 7.0F, 2.0F).uv(132, 101).cuboid(-0.5F, -9.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(0.0F, -5.6F, -0.6F, 0.98F, 0.0F, 0.1F));
        ModelPartData tine_right1 = antler_right_b.addChild("tine_right1", ModelPartBuilder.create().uv(218, 111).cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 7.0F, 2.0F).uv(132, 105).cuboid(-0.5F, -9.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(0.0F, -5.6F, 0.0F, 0.55F, 0.0F, -0.72F));
        ModelPartData tine_left1 = antler_left_b.addChild("tine_left1", ModelPartBuilder.create().mirrored().uv(218, 111).cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 7.0F, 2.0F).uv(132, 105).cuboid(-0.5F, -9.0F, -0.5F, 1.0F, 3.0F, 1.0F), ModelTransform.of(0.0F, -5.6F, 0.0F, 0.55F, 0.0F, 0.72F));
        ModelPartData tine_right2 = antler_right_b.addChild("tine_right2", ModelPartBuilder.create().uv(52, 30).cuboid(-0.5F, -6.0F, -0.5F, 1.0F, 7.0F, 1.0F), ModelTransform.of(0.0F, -8.0F, 0.4F, -0.74F, 0.0F, -0.3F));
        ModelPartData tine_left2 = antler_left_b.addChild("tine_left2", ModelPartBuilder.create().mirrored().uv(52, 30).cuboid(-0.5F, -6.0F, -0.5F, 1.0F, 7.0F, 1.0F), ModelTransform.of(0.0F, -8.0F, 0.4F, -0.74F, 0.0F, 0.3F));
        ModelPartData tine_right3 = antler_right_c.addChild("tine_right3", ModelPartBuilder.create().uv(130, 37).cuboid(-0.5F, -6.0F, -0.5F, 1.0F, 7.0F, 1.0F), ModelTransform.of(0.0F, -5.0F, 0.0F, 0.7F, 0.0F, -0.5F));
        ModelPartData tine_left3 = antler_left_c.addChild("tine_left3", ModelPartBuilder.create().mirrored().uv(130, 37).cuboid(-0.5F, -6.0F, -0.5F, 1.0F, 7.0F, 1.0F), ModelTransform.of(0.0F, -5.0F, 0.0F, 0.7F, 0.0F, 0.5F));
        // three pairs of legs, each a thigh, a shin and a paw with claws
        ModelPartData leg_right0 = root.addChild("leg_right0", ModelPartBuilder.create().uv(166, 0).cuboid(-3.0F, -6.0F, -4.0F, 6.0F, 19.0F, 8.0F).uv(132, 71).cuboid(-3.4F, -4.0F, -3.0F, 1.0F, 10.0F, 6.0F), ModelTransform.of(-8.4F, -26.6F, -12.0F, 0.45F, 0.0F, 0.08F));
        ModelPartData leg_left0 = root.addChild("leg_left0", ModelPartBuilder.create().mirrored().uv(166, 0).cuboid(-3.0F, -6.0F, -4.0F, 6.0F, 19.0F, 8.0F).uv(132, 71).cuboid(2.4F, -4.0F, -3.0F, 1.0F, 10.0F, 6.0F), ModelTransform.of(8.4F, -26.6F, -12.0F, 0.45F, 0.0F, -0.08F));
        ModelPartData shin_right0 = leg_right0.addChild("shin_right0", ModelPartBuilder.create().uv(50, 71).cuboid(-2.0F, -1.0F, -2.0F, 4.0F, 14.0F, 4.0F).uv(38, 120).cuboid(-1.5F, -1.0F, 1.6F, 3.0F, 5.0F, 3.0F), ModelTransform.of(0.0F, 12.7F, 0.0F, -0.75F, 0.0F, 0.0F));
        ModelPartData shin_left0 = leg_left0.addChild("shin_left0", ModelPartBuilder.create().mirrored().uv(50, 71).cuboid(-2.0F, -1.0F, -2.0F, 4.0F, 14.0F, 4.0F).uv(38, 120).cuboid(-1.5F, -1.0F, 1.6F, 3.0F, 5.0F, 3.0F), ModelTransform.of(0.0F, 12.7F, 0.0F, -0.75F, 0.0F, 0.0F));
        ModelPartData leg_right1 = root.addChild("leg_right1", ModelPartBuilder.create().uv(130, 52).cuboid(-2.5F, -4.0F, -3.0F, 5.0F, 13.0F, 6.0F), ModelTransform.of(-7.6F, -21.4F, 4.0F, 0.35F, 0.0F, 0.25F));
        ModelPartData leg_left1 = root.addChild("leg_left1", ModelPartBuilder.create().mirrored().uv(130, 52).cuboid(-2.5F, -4.0F, -3.0F, 5.0F, 13.0F, 6.0F), ModelTransform.of(7.6F, -21.4F, 4.0F, 0.35F, 0.0F, -0.25F));
        ModelPartData shin_right1 = leg_right1.addChild("shin_right1", ModelPartBuilder.create().uv(244, 86).cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 11.0F, 3.0F), ModelTransform.of(0.0F, 9.4F, 0.0F, -0.6F, 0.0F, 0.0F));
        ModelPartData shin_left1 = leg_left1.addChild("shin_left1", ModelPartBuilder.create().mirrored().uv(244, 86).cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 11.0F, 3.0F), ModelTransform.of(0.0F, 9.4F, 0.0F, -0.6F, 0.0F, 0.0F));
        ModelPartData leg_right2 = root.addChild("leg_right2", ModelPartBuilder.create().uv(134, 0).cuboid(-3.0F, -6.0F, -5.0F, 6.0F, 18.0F, 10.0F).uv(32, 71).cuboid(-3.4F, -4.0F, -4.0F, 1.0F, 10.0F, 8.0F), ModelTransform.of(-7.4F, -26.0F, 22.0F, -0.5F, 0.0F, 0.06F));
        ModelPartData leg_left2 = root.addChild("leg_left2", ModelPartBuilder.create().mirrored().uv(134, 0).cuboid(-3.0F, -6.0F, -5.0F, 6.0F, 18.0F, 10.0F).uv(32, 71).cuboid(2.4F, -4.0F, -4.0F, 1.0F, 10.0F, 8.0F), ModelTransform.of(7.4F, -26.0F, 22.0F, -0.5F, 0.0F, -0.06F));
        ModelPartData shin_right2 = leg_right2.addChild("shin_right2", ModelPartBuilder.create().uv(152, 52).cuboid(-2.0F, -1.0F, -2.0F, 4.0F, 15.0F, 4.0F), ModelTransform.of(0.0F, 11.7F, 0.0F, 1.0F, 0.0F, 0.0F));
        ModelPartData shin_left2 = leg_left2.addChild("shin_left2", ModelPartBuilder.create().mirrored().uv(152, 52).cuboid(-2.0F, -1.0F, -2.0F, 4.0F, 15.0F, 4.0F), ModelTransform.of(0.0F, 11.7F, 0.0F, 1.0F, 0.0F, 0.0F));
        ModelPartData paw_right0 = shin_right0.addChild("paw_right0", ModelPartBuilder.create().uv(168, 88).cuboid(-3.5F, 0.0F, -4.5F, 7.0F, 4.0F, 8.0F), ModelTransform.of(0.0F, 12.5F, 0.0F, 0.3F, 0.0F, 0.0F));
        ModelPartData paw_left0 = shin_left0.addChild("paw_left0", ModelPartBuilder.create().mirrored().uv(168, 88).cuboid(-3.5F, 0.0F, -4.5F, 7.0F, 4.0F, 8.0F), ModelTransform.of(0.0F, 12.5F, 0.0F, 0.3F, 0.0F, 0.0F));
        ModelPartData claw_right00 = paw_right0.addChild("claw_right00", ModelPartBuilder.create().uv(46, 112).cuboid(-1.0F, 0.0F, -4.0F, 2.0F, 3.0F, 5.0F).uv(240, 120).cuboid(-0.5F, 1.0F, -6.6F, 1.0F, 2.0F, 3.0F), ModelTransform.of(-2.5F, 1.0F, -4.0F, 0.06F, 0.06F, 0.0F));
        ModelPartData claw_left00 = paw_left0.addChild("claw_left00", ModelPartBuilder.create().mirrored().uv(46, 112).cuboid(-1.0F, 0.0F, -4.0F, 2.0F, 3.0F, 5.0F).uv(240, 120).cuboid(-0.5F, 1.0F, -6.6F, 1.0F, 2.0F, 3.0F), ModelTransform.of(2.5F, 1.0F, -4.0F, 0.06F, -0.06F, 0.0F));
        ModelPartData claw_right01 = paw_right0.addChild("claw_right01", ModelPartBuilder.create().uv(132, 112).cuboid(-1.0F, 0.0F, -4.0F, 2.0F, 3.0F, 5.0F).uv(248, 120).cuboid(-0.5F, 1.0F, -6.6F, 1.0F, 2.0F, 3.0F), ModelTransform.of(0.0F, 1.0F, -4.0F, 0.06F, 0.0F, 0.0F));
        ModelPartData claw_left01 = paw_left0.addChild("claw_left01", ModelPartBuilder.create().mirrored().uv(132, 112).cuboid(-1.0F, 0.0F, -4.0F, 2.0F, 3.0F, 5.0F).uv(248, 120).cuboid(-0.5F, 1.0F, -6.6F, 1.0F, 2.0F, 3.0F), ModelTransform.of(0.0F, 1.0F, -4.0F, 0.06F, 0.0F, 0.0F));
        ModelPartData claw_right02 = paw_right0.addChild("claw_right02", ModelPartBuilder.create().uv(146, 112).cuboid(-1.0F, 0.0F, -4.0F, 2.0F, 3.0F, 5.0F).uv(184, 125).cuboid(-0.5F, 1.0F, -6.6F, 1.0F, 2.0F, 3.0F), ModelTransform.of(2.5F, 1.0F, -4.0F, 0.06F, -0.06F, 0.0F));
        ModelPartData claw_left02 = paw_left0.addChild("claw_left02", ModelPartBuilder.create().mirrored().uv(146, 112).cuboid(-1.0F, 0.0F, -4.0F, 2.0F, 3.0F, 5.0F).uv(184, 125).cuboid(-0.5F, 1.0F, -6.6F, 1.0F, 2.0F, 3.0F), ModelTransform.of(-2.5F, 1.0F, -4.0F, 0.06F, 0.06F, 0.0F));
        ModelPartData paw_right1 = shin_right1.addChild("paw_right1", ModelPartBuilder.create().uv(136, 100).cuboid(-3.0F, 0.0F, -4.5F, 6.0F, 4.0F, 8.0F), ModelTransform.of(0.0F, 9.6F, 0.0F, 0.25F, 0.0F, 0.0F));
        ModelPartData paw_left1 = shin_left1.addChild("paw_left1", ModelPartBuilder.create().mirrored().uv(136, 100).cuboid(-3.0F, 0.0F, -4.5F, 6.0F, 4.0F, 8.0F), ModelTransform.of(0.0F, 9.6F, 0.0F, 0.25F, 0.0F, 0.0F));
        ModelPartData claw_right10 = paw_right1.addChild("claw_right10", ModelPartBuilder.create().uv(160, 112).cuboid(-1.0F, 0.0F, -4.0F, 2.0F, 3.0F, 5.0F).uv(192, 125).cuboid(-0.5F, 1.0F, -6.6F, 1.0F, 2.0F, 3.0F), ModelTransform.of(-2.0F, 1.0F, -4.0F, 0.06F, 0.06F, 0.0F));
        ModelPartData claw_left10 = paw_left1.addChild("claw_left10", ModelPartBuilder.create().mirrored().uv(160, 112).cuboid(-1.0F, 0.0F, -4.0F, 2.0F, 3.0F, 5.0F).uv(192, 125).cuboid(-0.5F, 1.0F, -6.6F, 1.0F, 2.0F, 3.0F), ModelTransform.of(2.0F, 1.0F, -4.0F, 0.06F, -0.06F, 0.0F));
        ModelPartData claw_right11 = paw_right1.addChild("claw_right11", ModelPartBuilder.create().uv(174, 112).cuboid(-1.0F, 0.0F, -4.0F, 2.0F, 3.0F, 5.0F).uv(200, 125).cuboid(-0.5F, 1.0F, -6.6F, 1.0F, 2.0F, 3.0F), ModelTransform.of(0.0F, 1.0F, -4.0F, 0.06F, 0.0F, 0.0F));
        ModelPartData claw_left11 = paw_left1.addChild("claw_left11", ModelPartBuilder.create().mirrored().uv(174, 112).cuboid(-1.0F, 0.0F, -4.0F, 2.0F, 3.0F, 5.0F).uv(200, 125).cuboid(-0.5F, 1.0F, -6.6F, 1.0F, 2.0F, 3.0F), ModelTransform.of(0.0F, 1.0F, -4.0F, 0.06F, 0.0F, 0.0F));
        ModelPartData claw_right12 = paw_right1.addChild("claw_right12", ModelPartBuilder.create().uv(188, 112).cuboid(-1.0F, 0.0F, -4.0F, 2.0F, 3.0F, 5.0F).uv(208, 125).cuboid(-0.5F, 1.0F, -6.6F, 1.0F, 2.0F, 3.0F), ModelTransform.of(2.0F, 1.0F, -4.0F, 0.06F, -0.06F, 0.0F));
        ModelPartData claw_left12 = paw_left1.addChild("claw_left12", ModelPartBuilder.create().mirrored().uv(188, 112).cuboid(-1.0F, 0.0F, -4.0F, 2.0F, 3.0F, 5.0F).uv(208, 125).cuboid(-0.5F, 1.0F, -6.6F, 1.0F, 2.0F, 3.0F), ModelTransform.of(-2.0F, 1.0F, -4.0F, 0.06F, 0.06F, 0.0F));
        ModelPartData paw_right2 = shin_right2.addChild("paw_right2", ModelPartBuilder.create().uv(36, 89).cuboid(-3.5F, 0.0F, -4.5F, 7.0F, 4.0F, 8.0F), ModelTransform.of(0.0F, 13.6F, 0.0F, -0.5F, 0.0F, 0.0F));
        ModelPartData paw_left2 = shin_left2.addChild("paw_left2", ModelPartBuilder.create().mirrored().uv(36, 89).cuboid(-3.5F, 0.0F, -4.5F, 7.0F, 4.0F, 8.0F), ModelTransform.of(0.0F, 13.6F, 0.0F, -0.5F, 0.0F, 0.0F));
        ModelPartData claw_right20 = paw_right2.addChild("claw_right20", ModelPartBuilder.create().uv(84, 118).cuboid(-1.0F, 0.0F, -4.0F, 2.0F, 3.0F, 5.0F).uv(216, 125).cuboid(-0.5F, 1.0F, -6.6F, 1.0F, 2.0F, 3.0F), ModelTransform.of(-2.5F, 1.0F, -4.0F, 0.06F, 0.06F, 0.0F));
        ModelPartData claw_left20 = paw_left2.addChild("claw_left20", ModelPartBuilder.create().mirrored().uv(84, 118).cuboid(-1.0F, 0.0F, -4.0F, 2.0F, 3.0F, 5.0F).uv(216, 125).cuboid(-0.5F, 1.0F, -6.6F, 1.0F, 2.0F, 3.0F), ModelTransform.of(2.5F, 1.0F, -4.0F, 0.06F, -0.06F, 0.0F));
        ModelPartData claw_right21 = paw_right2.addChild("claw_right21", ModelPartBuilder.create().uv(226, 119).cuboid(-1.0F, 0.0F, -4.0F, 2.0F, 3.0F, 5.0F).uv(240, 125).cuboid(-0.5F, 1.0F, -6.6F, 1.0F, 2.0F, 3.0F), ModelTransform.of(0.0F, 1.0F, -4.0F, 0.06F, 0.0F, 0.0F));
        ModelPartData claw_left21 = paw_left2.addChild("claw_left21", ModelPartBuilder.create().mirrored().uv(226, 119).cuboid(-1.0F, 0.0F, -4.0F, 2.0F, 3.0F, 5.0F).uv(240, 125).cuboid(-0.5F, 1.0F, -6.6F, 1.0F, 2.0F, 3.0F), ModelTransform.of(0.0F, 1.0F, -4.0F, 0.06F, 0.0F, 0.0F));
        ModelPartData claw_right22 = paw_right2.addChild("claw_right22", ModelPartBuilder.create().uv(0, 120).cuboid(-1.0F, 0.0F, -4.0F, 2.0F, 3.0F, 5.0F).uv(248, 125).cuboid(-0.5F, 1.0F, -6.6F, 1.0F, 2.0F, 3.0F), ModelTransform.of(2.5F, 1.0F, -4.0F, 0.06F, -0.06F, 0.0F));
        ModelPartData claw_left22 = paw_left2.addChild("claw_left22", ModelPartBuilder.create().mirrored().uv(0, 120).cuboid(-1.0F, 0.0F, -4.0F, 2.0F, 3.0F, 5.0F).uv(248, 125).cuboid(-0.5F, 1.0F, -6.6F, 1.0F, 2.0F, 3.0F), ModelTransform.of(-2.5F, 1.0F, -4.0F, 0.06F, 0.06F, 0.0F));
        // a tail like a whip, with a coal at its end
        ModelPartData tail = haunch.addChild("tail", ModelPartBuilder.create().uv(66, 71).cuboid(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 11.0F), ModelTransform.of(0.0F, -2.6F, 10.0F, -0.25F, 0.0F, 0.0F));
        ModelPartData tail_b = tail.addChild("tail_b", ModelPartBuilder.create().uv(100, 71).cuboid(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 11.0F), ModelTransform.of(0.0F, 0.0F, 10.4F, -0.1F, 0.0F, 0.0F));
        ModelPartData tail_c = tail_b.addChild("tail_c", ModelPartBuilder.create().uv(214, 86).cuboid(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 11.0F), ModelTransform.pivot(0.0F, 0.0F, 10.4F));
        ModelPartData tail_d = tail_c.addChild("tail_d", ModelPartBuilder.create().uv(66, 88).cuboid(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 10.0F), ModelTransform.pivot(0.0F, 0.0F, 10.4F));
        ModelPartData coal = tail_d.addChild("coal", ModelPartBuilder.create().uv(226, 101).cuboid(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 5.0F).uv(196, 120).cuboid(-1.0F, -1.0F, 4.6F, 2.0F, 2.0F, 3.0F), ModelTransform.pivot(0.0F, 0.0F, 9.0F));
        ModelPartData barb0 = tail.addChild("barb0", ModelPartBuilder.create().uv(218, 101).cuboid(-0.5F, -6.0F, -1.5F, 1.0F, 7.0F, 3.0F).uv(250, 116).cuboid(-0.5F, -8.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(0.0F, -3.0F, 5.0F, -0.8F, 0.0F, 0.0F));
        ModelPartData barb1 = tail_b.addChild("barb1", ModelPartBuilder.create().uv(242, 111).cuboid(-0.5F, -5.0F, -1.5F, 1.0F, 6.0F, 3.0F).uv(222, 120).cuboid(-0.5F, -7.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(0.0F, -2.5F, 5.0F, -0.8F, 0.0F, 0.0F));
        ModelPartData barb2 = tail_c.addChild("barb2", ModelPartBuilder.create().uv(202, 112).cuboid(-0.5F, -4.0F, -1.5F, 1.0F, 5.0F, 3.0F).uv(180, 126).cuboid(-0.5F, -6.0F, -0.5F, 1.0F, 2.0F, 1.0F), ModelTransform.of(0.0F, -2.0F, 5.0F, -0.8F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 256, 256);
    }

    private static float wave(float x) {
        return MathHelper.sin(x);
    }

    @Override
    public void setAngles(WanderingNightmareEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        this.root.traverse().forEach(ModelPart::resetTransform);
        float t = animationProgress;
        float going = Math.min(1.0F, limbDistance * 2.0F);
        float bite = wave(this.handSwingProgress * (float)Math.PI);
        float breath = wave(t * 0.075F);
        // it is large, and its steps are long: the wave of its legs goes slower than that of the lesser ones
        float pace = limbAngle * 0.55F;
        float ride = breath * 0.7F + wave(pace * 2.0F) * 1.0F * limbDistance;
        for (int i = 0; i < 6; i++) {
            int pair = i / 2;
            float phase = pace + pair * 1.6F + (i % 2) * (float)Math.PI;
            float swing = MathHelper.cos(phase) * 0.72F * limbDistance;
            float lift = Math.max(0.0F, wave(phase)) * limbDistance;
            float side = i % 2 == 0 ? 1.0F : -1.0F;
            float fold = ride * 0.026F;
            float knee = pair == 2 ? 1.0F : -1.0F;
            // standing, it paws the ground now and then with one of its forelegs
            float paw = i < 2 ? (1.0F - going) * Math.max(0.0F, wave(t * 0.021F + i * 2.4F) - 0.86F) * 7.0F * Math.max(0.0F, wave(t * 0.35F)) : 0.0F;
            this.legs[i].pitch = THIGH[pair] + swing - knee * fold - lift * 0.25F - paw * 0.30F;
            this.shins[i].pitch = SHIN[pair] + knee * (lift * 0.9F + fold * 2.0F) - paw * 0.25F;
            this.paws[i].pitch = -(THIGH[pair] + SHIN[pair]) - swing * 0.8F + lift * 0.5F + paw * 0.75F;
            this.legs[i].roll = side * (WIDE[pair] - lift * 0.08F);
            this.paws[i].roll = -this.legs[i].roll;
        }
        this.root.pivotY += 0.8F * going;
        this.body.pivotY += ride;
        this.body.roll = wave(pace) * 0.045F * going;
        this.body.yaw = wave(pace + 0.8F) * 0.045F * going;
        this.body.pitch = -bite * 0.10F;
        for (int s = 0; s < 2; s++) {
            float side = s == 0 ? 1.0F : -1.0F;
            // the blade over a foreleg goes up as the leg takes its weight
            this.blades[s].pivotY += -MathHelper.cos(pace + s * (float)Math.PI) * 1.2F * going;
            for (int k = 0; k < 5; k++) {
                this.ribs[s][k].roll += side * wave(t * 0.075F - k * 0.35F) * 0.03F;
            }
        }
        // the fire breathes, and is never quite still
        float flicker = wave(t * 0.9F) * 0.015F + wave(t * 0.53F + 1.0F) * 0.02F;
        this.fire.xScale = this.fire.zScale = 1.0F + breath * 0.02F + flicker + bite * 0.06F;
        this.fire.yScale = 1.0F + breath * 0.03F - flicker + bite * 0.06F;
        this.loin.yaw = -wave(pace + 0.2F) * 0.08F * going;
        this.loin.pitch = wave(pace * 2.0F + 0.6F) * 0.04F * going + bite * 0.08F;
        this.haunch.yaw = -wave(pace - 0.4F) * 0.06F * going;
        this.haunch.pitch = -this.loin.pitch * 0.6F;
        // standing, it casts about with its head low, as a thing that hunts by smell; going, it carries it out straight
        float cast = (1.0F - going) * wave(t * 0.034F) * 0.3F;
        float yaw = headYaw * 0.017453292F, pitch = headPitch * 0.017453292F;
        float low = (1.0F - going) * (0.16F + wave(t * 0.06F) * 0.05F);
        this.neck.yaw = yaw * 0.25F + cast * 0.4F;
        this.neck.pitch = 0.22F + pitch * 0.2F + low - bite * 0.22F;
        this.neckB.yaw = yaw * 0.2F + cast * 0.35F;
        this.neckB.pitch = 0.04F - low * 0.25F;
        this.head.yaw = yaw * 0.35F + cast * 0.4F;
        this.head.pitch = 0.06F + pitch * 0.4F - low * 0.45F - bite * 0.40F;
        this.head.roll = cast * 0.35F;
        this.jaw.pitch = 0.22F + wave(t * 0.055F) * 0.06F + bite * 0.80F + going * 0.10F;
        this.tongue[0].pitch = 0.10F + wave(t * 0.19F) * 0.05F - bite * 0.25F;
        this.tongue[1].pitch = 0.30F + wave(t * 0.19F - 0.9F) * 0.12F;
        this.tongue[1].yaw = wave(t * 0.11F) * 0.15F;
        float twitch = Math.max(0.0F, wave(t * 0.053F) - 0.9F) * 10.0F * wave(t * 1.3F) * 0.2F;
        this.ears[0].pitch += -going * 0.20F - bite * 0.3F + twitch;
        this.ears[1].pitch += -going * 0.20F - bite * 0.3F - twitch * 0.5F;
        float lash = 0.22F + going * 0.18F + bite * 0.35F, drift = t * 0.06F + pace * 0.4F;
        for (int i = 0; i < 4; i++) {
            this.tail[i].yaw = wave(drift - i * 0.7F) * lash * (1.0F + i * 0.12F);
            this.tail[i].pitch += (i == 0 ? 0.0F : 0.14F) + MathHelper.cos(t * 0.045F - i * 0.8F) * 0.08F + bite * 0.2F;
        }
        this.coal.roll = t * 0.02F;
        for (int i = 0; i < this.quills.size(); i++) {
            // the quills lie down as it goes, and lift like hackles when it strikes; and a shiver runs down them
            this.quills.get(i).pitch += bite * 0.45F - going * 0.12F + wave(t * 0.10F - this.along.get(i) * 0.6F) * 0.035F;
        }
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
        this.root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
    }
}
