package com.windykindy49.dreamrift.deep.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.deep.vigil.Rig;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Insomnia: a moth as large as a house, and all her texels are as large as she is: she is told here at a quarter of her size. Twenty large eyes are open on her wings, each of which counts for five of the hundred
 * she has and looks at whoever is there; her belly shines like a lamp somebody has left on; about her neck hangs a watch, and it is ten to four. Her own two eyes are never quite open and never quite shut. She is
 * not cruel, she is tired.
 */
public class InsomniaModel {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("deep_insomnia"), "main");
    /** So many times as large as she is told here she is drawn. */
    public static final float LARGE = 4.0F;
    private static final String[] SIDES = {"_left", "_right"}, WINGS = {"fore", "hind"};
    private static final int[] STRIPS = {5, 4};
    private final ModelPart root, thorax, neck, head, watch, brush;
    private final ModelPart[] orbs = new ModelPart[2], irises = new ModelPart[2], over = new ModelPart[2], under = new ModelPart[2], belly = new ModelPart[5], links = new ModelPart[2];
    private final ModelPart[][] feelers = new ModelPart[2][2], train = new ModelPart[2][3];
    private final ModelPart[][][] wings = new ModelPart[2][2][], legs = new ModelPart[2][3][3];
    private final ModelPart[] look = new ModelPart[2 * Rig.SEEN], lids = new ModelPart[2 * Rig.SEEN];

    /** All that is about her at one moment, for whoever draws her. */
    public static final class Moment {
        /** What she does and for how long, what she did before; the time of the world; which wing gazes; how far each eye is shut, 0 to 1; how far she has shut her own two. */
        public int state, was, wing;
        public float t, clock, own, dims;
        public final float[] shut = new float[Rig.EYES_ALL];
        /** Whither she looks, told from the middle of her in sixteenths of a block; and how wide her eyes are open for it, 0 to 1. */
        public final Vector3f at = new Vector3f(0.0F, 20.0F, -120.0F);
        public float stares, flinches;
    }

    public InsomniaModel(ModelPart part) {
        this.root = part;
        this.thorax = part.getChild("thorax");
        this.neck = this.thorax.getChild("neck");
        this.head = this.neck.getChild("head");
        this.links[0] = this.neck.getChild("link0");
        this.links[1] = this.links[0].getChild("link1");
        this.watch = this.links[1].getChild("watch");
        ModelPart on = this.thorax;
        for (int i = 0; i < this.belly.length; i++) {
            on = this.belly[i] = on.getChild("belly" + i);
        }
        this.brush = on.getChild("brush");
        for (int s = 0; s < 2; s++) {
            this.orbs[s] = this.head.getChild("orb" + SIDES[s]);
            this.irises[s] = this.orbs[s].getChild("iris" + SIDES[s]);
            this.over[s] = this.orbs[s].getChild("over" + SIDES[s]);
            this.under[s] = this.orbs[s].getChild("under" + SIDES[s]);
            this.feelers[s][0] = this.head.getChild("feeler" + SIDES[s]);
            this.feelers[s][1] = this.feelers[s][0].getChild("feelerb" + SIDES[s]);
            for (int i = 0; i < 3; i++) {
                this.legs[s][i][0] = this.thorax.getChild("thigh" + i + SIDES[s]);
                this.legs[s][i][1] = this.legs[s][i][0].getChild("shin" + i + SIDES[s]);
                this.legs[s][i][2] = this.legs[s][i][1].getChild("foot" + i + SIDES[s]);
            }
            for (int w = 0; w < 2; w++) {
                this.wings[s][w] = new ModelPart[STRIPS[w]];
                on = this.thorax;
                for (int k = 0; k < STRIPS[w]; k++) {
                    on = this.wings[s][w][k] = on.getChild(WINGS[w] + k + SIDES[s]);
                }
            }
            this.train[s][0] = this.wings[s][1][1].getChild("train0" + SIDES[s]);
            this.train[s][1] = this.train[s][0].getChild("train1" + SIDES[s]);
            this.train[s][2] = this.train[s][1].getChild("train2" + SIDES[s]);
            for (int i = 0; i < Rig.SEEN; i++) {
                float[] e = Rig.eye(i * Rig.EACH);
                ModelPart strip = this.wings[s][(int)e[0]][(int)e[1]];
                this.look[s * Rig.SEEN + i] = strip.getChild("look" + i + SIDES[s]);
                this.lids[s * Rig.SEEN + i] = strip.getChild("lid" + i + SIDES[s]);
            }
        }
    }

    public ModelPart root() {
        return this.root;
    }

    // ---- made by tools/deep_moth.py
    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        // the breast; from it hang the legs, and the wings go out from it
        ModelPartData thorax = root.addChild("thorax", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -4.0F, -4.0F, 8.0F, 7.0F, 9.0F), ModelTransform.NONE);
        // a collar like the one of a dressing-gown
        ModelPartData neck = thorax.addChild("neck", ModelPartBuilder.create().uv(34, 0).cuboid(-7.0F, -7.0F, -3.0F, 14.0F, 13.0F, 3.0F).uv(68, 0).cuboid(-6.0F, -6.0F, 0.0F, 12.0F, 11.0F, 3.0F), ModelTransform.pivot(0.0F, 0.0F, -4.0F));
        // the head: a pale face, like that of an owl who has not slept
        ModelPartData head = neck.addChild("head", ModelPartBuilder.create().uv(68, 14).cuboid(-5.0F, -4.0F, -6.0F, 10.0F, 8.0F, 6.0F).uv(98, 0).cuboid(-1.0F, -1.0F, -8.0F, 2.0F, 4.0F, 2.0F), ModelTransform.pivot(0.0F, 0.0F, -3.0F));
        // her own two eyes, which are never quite open and never quite shut
        ModelPartData orbLeft = head.addChild("orb_left", ModelPartBuilder.create().uv(106, 0).cuboid(-2.0F, -2.0F, -1.0F, 4.0F, 4.0F, 1.0F), ModelTransform.pivot(3.0F, 0.0F, -6.0F));
        ModelPartData orbRight = head.addChild("orb_right", ModelPartBuilder.create().uv(106, 0).mirrored().cuboid(-2.0F, -2.0F, -1.0F, 4.0F, 4.0F, 1.0F).mirrored(false), ModelTransform.pivot(-3.0F, 0.0F, -6.0F));
        orbLeft.addChild("iris_left", ModelPartBuilder.create().uv(116, 0).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 1.0F), ModelTransform.pivot(0.0F, 0.0F, -0.25F));
        orbRight.addChild("iris_right", ModelPartBuilder.create().uv(116, 0).mirrored().cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 1.0F).mirrored(false), ModelTransform.pivot(0.0F, 0.0F, -0.25F));
        orbLeft.addChild("over_left", ModelPartBuilder.create().uv(116, 3).cuboid(-2.0F, 0.0F, -1.0F, 4.0F, 2.0F, 1.0F, new Dilation(0.08F)), ModelTransform.pivot(0.0F, -2.0F, -0.5F));
        orbRight.addChild("over_right", ModelPartBuilder.create().uv(116, 3).mirrored().cuboid(-2.0F, 0.0F, -1.0F, 4.0F, 2.0F, 1.0F, new Dilation(0.08F)).mirrored(false), ModelTransform.pivot(0.0F, -2.0F, -0.5F));
        orbLeft.addChild("under_left", ModelPartBuilder.create().uv(106, 5).cuboid(-2.0F, -1.0F, -1.0F, 4.0F, 1.0F, 1.0F, new Dilation(0.08F)), ModelTransform.pivot(0.0F, 2.0F, -0.5F));
        orbRight.addChild("under_right", ModelPartBuilder.create().uv(106, 5).mirrored().cuboid(-2.0F, -1.0F, -1.0F, 4.0F, 1.0F, 1.0F, new Dilation(0.08F)).mirrored(false), ModelTransform.pivot(0.0F, 2.0F, -0.5F));
        // two tufts over them, and the feelers, each like a feather
        head.addChild("horn_left", ModelPartBuilder.create().uv(98, 6).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 5.0F, 1.0F), ModelTransform.of(4.0F, -4.0F, -3.0F, 0.1745F, 0.0F, 0.5934F));
        head.addChild("horn_right", ModelPartBuilder.create().uv(98, 6).mirrored().cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 5.0F, 1.0F).mirrored(false), ModelTransform.of(-4.0F, -4.0F, -3.0F, 0.1745F, 0.0F, -0.5934F));
        ModelPartData feelerLeft = head.addChild("feeler_left", ModelPartBuilder.create().uv(116, 6).cuboid(-2.5F, -7.0F, 0.0F, 5.0F, 7.0F, 0.0F, Flat.Z), ModelTransform.of(2.0F, -4.0F, -5.0F, 0.5934F, -0.2094F, 0.4538F));
        ModelPartData feelerRight = head.addChild("feeler_right", ModelPartBuilder.create().uv(116, 6).mirrored().cuboid(-2.5F, -7.0F, 0.0F, 5.0F, 7.0F, 0.0F, Flat.Z).mirrored(false), ModelTransform.of(-2.0F, -4.0F, -5.0F, 0.5934F, 0.2094F, -0.4538F));
        feelerLeft.addChild("feelerb_left", ModelPartBuilder.create().uv(104, 7).cuboid(-2.5F, -7.0F, 0.0F, 5.0F, 7.0F, 0.0F, Flat.Z), ModelTransform.of(0.0F, -7.0F, 0.0F, 0.384F, 0.0F, 0.1396F));
        feelerRight.addChild("feelerb_right", ModelPartBuilder.create().uv(104, 7).mirrored().cuboid(-2.5F, -7.0F, 0.0F, 5.0F, 7.0F, 0.0F, Flat.Z).mirrored(false), ModelTransform.of(0.0F, -7.0F, 0.0F, 0.384F, 0.0F, -0.1396F));
        // a watch on a chain about her neck: it stands at ten to four
        ModelPartData link0 = neck.addChild("link0", ModelPartBuilder.create().uv(122, 0).cuboid(-0.5F, 0.0F, 0.0F, 1.0F, 3.0F, 0.0F, Flat.Z), ModelTransform.of(0.0F, 5.0F, -3.0F, 0.4887F, 0.0F, 0.0F));
        ModelPartData link1 = link0.addChild("link1", ModelPartBuilder.create().uv(124, 0).cuboid(-0.5F, 0.0F, 0.0F, 1.0F, 2.0F, 0.0F, Flat.Z), ModelTransform.of(0.0F, 3.0F, 0.0F, -0.3491F, 0.0F, 0.0F));
        link1.addChild("watch", ModelPartBuilder.create().uv(114, 13).cuboid(-3.0F, 0.0F, -1.0F, 6.0F, 7.0F, 1.0F), ModelTransform.of(0.0F, 2.0F, 0.0F, -0.1396F, 0.0F, 0.0F));
        // her belly, which shines like a lamp somebody has left on: fur, light, fur, light
        ModelPartData belly0 = thorax.addChild("belly0", ModelPartBuilder.create().uv(0, 16).cuboid(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 4.0F), ModelTransform.of(0.0F, 0.0F, 5.0F, -0.0349F, 0.0F, 0.0F));
        ModelPartData belly1 = belly0.addChild("belly1", ModelPartBuilder.create().uv(24, 16).cuboid(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 4.0F), ModelTransform.of(0.0F, 0.0F, 4.0F, -0.0349F, 0.0F, 0.0F));
        ModelPartData belly2 = belly1.addChild("belly2", ModelPartBuilder.create().uv(48, 16).cuboid(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 4.0F), ModelTransform.of(0.0F, 0.0F, 4.0F, -0.0349F, 0.0F, 0.0F));
        ModelPartData belly3 = belly2.addChild("belly3", ModelPartBuilder.create().uv(100, 21).cuboid(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 4.0F), ModelTransform.of(0.0F, 0.0F, 4.0F, -0.0349F, 0.0F, 0.0F));
        ModelPartData belly4 = belly3.addChild("belly4", ModelPartBuilder.create().uv(48, 26).cuboid(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 4.0F), ModelTransform.of(0.0F, 0.0F, 4.0F, -0.0349F, 0.0F, 0.0F));
        belly4.addChild("brush", ModelPartBuilder.create().uv(0, 28).cuboid(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 4.0F), ModelTransform.pivot(0.0F, 0.0F, 4.0F));
        // six legs: with these she holds on to a lid
        ModelPartData thigh0Left = thorax.addChild("thigh0_left", ModelPartBuilder.create().uv(100, 14).cuboid(0.0F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F), ModelTransform.of(3.0F, 2.0F, -3.0F, 0.0F, 0.5934F, -0.3491F));
        ModelPartData thigh0Right = thorax.addChild("thigh0_right", ModelPartBuilder.create().uv(100, 14).mirrored().cuboid(-5.0F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(-3.0F, 2.0F, -3.0F, 0.0F, -0.5934F, 0.3491F));
        ModelPartData shin0Left = thigh0Left.addChild("shin0_left", ModelPartBuilder.create().uv(100, 16).cuboid(0.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F), ModelTransform.of(4.5F, 0.0F, 0.0F, 0.0F, 0.0F, 1.2915F));
        ModelPartData shin0Right = thigh0Right.addChild("shin0_right", ModelPartBuilder.create().uv(100, 16).mirrored().cuboid(-6.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(-4.5F, 0.0F, 0.0F, 0.0F, 0.0F, -1.2915F));
        shin0Left.addChild("foot0_left", ModelPartBuilder.create().uv(100, 18).cuboid(-0.5F, -0.5F, -1.0F, 2.0F, 1.0F, 2.0F), ModelTransform.of(6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.3491F));
        shin0Right.addChild("foot0_right", ModelPartBuilder.create().uv(100, 18).mirrored().cuboid(-1.5F, -0.5F, -1.0F, 2.0F, 1.0F, 2.0F).mirrored(false), ModelTransform.of(-6.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.3491F));
        ModelPartData thigh1Left = thorax.addChild("thigh1_left", ModelPartBuilder.create().uv(100, 14).cuboid(0.0F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F), ModelTransform.of(4.0F, 2.0F, 0.0F, 0.0F, 0.0349F, -0.3491F));
        ModelPartData thigh1Right = thorax.addChild("thigh1_right", ModelPartBuilder.create().uv(100, 14).mirrored().cuboid(-5.0F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(-4.0F, 2.0F, 0.0F, 0.0F, -0.0349F, 0.3491F));
        ModelPartData shin1Left = thigh1Left.addChild("shin1_left", ModelPartBuilder.create().uv(100, 16).cuboid(0.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F), ModelTransform.of(4.5F, 0.0F, 0.0F, 0.0F, 0.0F, 1.2915F));
        ModelPartData shin1Right = thigh1Right.addChild("shin1_right", ModelPartBuilder.create().uv(100, 16).mirrored().cuboid(-6.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(-4.5F, 0.0F, 0.0F, 0.0F, 0.0F, -1.2915F));
        shin1Left.addChild("foot1_left", ModelPartBuilder.create().uv(100, 18).cuboid(-0.5F, -0.5F, -1.0F, 2.0F, 1.0F, 2.0F), ModelTransform.of(6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.3491F));
        shin1Right.addChild("foot1_right", ModelPartBuilder.create().uv(100, 18).mirrored().cuboid(-1.5F, -0.5F, -1.0F, 2.0F, 1.0F, 2.0F).mirrored(false), ModelTransform.of(-6.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.3491F));
        ModelPartData thigh2Left = thorax.addChild("thigh2_left", ModelPartBuilder.create().uv(100, 14).cuboid(0.0F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F), ModelTransform.of(3.0F, 2.0F, 3.0F, 0.0F, -0.5934F, -0.3491F));
        ModelPartData thigh2Right = thorax.addChild("thigh2_right", ModelPartBuilder.create().uv(100, 14).mirrored().cuboid(-5.0F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(-3.0F, 2.0F, 3.0F, 0.0F, 0.5934F, 0.3491F));
        ModelPartData shin2Left = thigh2Left.addChild("shin2_left", ModelPartBuilder.create().uv(100, 16).cuboid(0.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F), ModelTransform.of(4.5F, 0.0F, 0.0F, 0.0F, 0.0F, 1.2915F));
        ModelPartData shin2Right = thigh2Right.addChild("shin2_right", ModelPartBuilder.create().uv(100, 16).mirrored().cuboid(-6.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(-4.5F, 0.0F, 0.0F, 0.0F, 0.0F, -1.2915F));
        shin2Left.addChild("foot2_left", ModelPartBuilder.create().uv(100, 18).cuboid(-0.5F, -0.5F, -1.0F, 2.0F, 1.0F, 2.0F), ModelTransform.of(6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.3491F));
        shin2Right.addChild("foot2_right", ModelPartBuilder.create().uv(100, 18).mirrored().cuboid(-1.5F, -0.5F, -1.0F, 2.0F, 1.0F, 2.0F).mirrored(false), ModelTransform.of(-6.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.3491F));
        // the wings, in strips that bend one after another; on each a rib along its fore edge, and the eyes
        ModelPartData fore0Left = thorax.addChild("fore0_left", ModelPartBuilder.create().uv(64, 31).cuboid(0.0F, 0.0F, -7.0F, 10.0F, 0.0F, 22.0F, Flat.Y), ModelTransform.pivot(4.0F, -3.0F, -2.0F));
        ModelPartData fore0Right = thorax.addChild("fore0_right", ModelPartBuilder.create().uv(64, 31).mirrored().cuboid(-10.0F, 0.0F, -7.0F, 10.0F, 0.0F, 22.0F, Flat.Y).mirrored(false), ModelTransform.pivot(-4.0F, -3.0F, -2.0F));
        fore0Left.addChild("forerib0_left", ModelPartBuilder.create().uv(16, 28).cuboid(0.0F, -0.5F, -0.5F, 10.0F, 1.0F, 1.0F), ModelTransform.of(0.0F, 0.0F, -2.5F, 0.0F, 0.3805F, 0.0F));
        fore0Right.addChild("forerib0_right", ModelPartBuilder.create().uv(16, 28).mirrored().cuboid(-10.0F, -0.5F, -0.5F, 10.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(0.0F, 0.0F, -2.5F, 0.0F, -0.3805F, 0.0F));
        ModelPartData fore1Left = fore0Left.addChild("fore1_left", ModelPartBuilder.create().uv(0, 53).cuboid(0.0F, 0.0F, -10.0F, 10.0F, 0.0F, 27.0F, Flat.Y), ModelTransform.pivot(10.0F, 0.0F, 0.0F));
        ModelPartData fore1Right = fore0Right.addChild("fore1_right", ModelPartBuilder.create().uv(0, 53).mirrored().cuboid(-10.0F, 0.0F, -10.0F, 10.0F, 0.0F, 27.0F, Flat.Y).mirrored(false), ModelTransform.pivot(-10.0F, 0.0F, 0.0F));
        fore1Left.addChild("forerib1_left", ModelPartBuilder.create().uv(64, 28).cuboid(0.0F, -0.5F, -0.5F, 10.0F, 1.0F, 1.0F), ModelTransform.of(0.0F, 0.0F, -6.5F, 0.0F, 0.2915F, 0.0F));
        fore1Right.addChild("forerib1_right", ModelPartBuilder.create().uv(64, 28).mirrored().cuboid(-10.0F, -0.5F, -0.5F, 10.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(0.0F, 0.0F, -6.5F, 0.0F, -0.2915F, 0.0F));
        ModelPartData fore2Left = fore1Left.addChild("fore2_left", ModelPartBuilder.create().uv(0, 80).cuboid(0.0F, 0.0F, -12.0F, 10.0F, 0.0F, 29.0F, Flat.Y), ModelTransform.pivot(10.0F, 0.0F, 0.0F));
        ModelPartData fore2Right = fore1Right.addChild("fore2_right", ModelPartBuilder.create().uv(0, 80).mirrored().cuboid(-10.0F, 0.0F, -12.0F, 10.0F, 0.0F, 29.0F, Flat.Y).mirrored(false), ModelTransform.pivot(-10.0F, 0.0F, 0.0F));
        fore2Left.addChild("forerib2_left", ModelPartBuilder.create().uv(16, 30).cuboid(0.0F, -0.5F, -0.5F, 10.0F, 1.0F, 1.0F), ModelTransform.of(0.0F, 0.0F, -9.5F, 0.0F, 0.1974F, 0.0F));
        fore2Right.addChild("forerib2_right", ModelPartBuilder.create().uv(16, 30).mirrored().cuboid(-10.0F, -0.5F, -0.5F, 10.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(0.0F, 0.0F, -9.5F, 0.0F, -0.1974F, 0.0F));
        ModelPartData fore3Left = fore2Left.addChild("fore3_left", ModelPartBuilder.create().uv(0, 109).cuboid(0.0F, 0.0F, -12.0F, 9.0F, 0.0F, 28.0F, Flat.Y), ModelTransform.pivot(10.0F, 0.0F, 0.0F));
        ModelPartData fore3Right = fore2Right.addChild("fore3_right", ModelPartBuilder.create().uv(0, 109).mirrored().cuboid(-9.0F, 0.0F, -12.0F, 9.0F, 0.0F, 28.0F, Flat.Y).mirrored(false), ModelTransform.pivot(-10.0F, 0.0F, 0.0F));
        fore3Left.addChild("forerib3_left", ModelPartBuilder.create().uv(16, 32).cuboid(0.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F), ModelTransform.pivot(0.0F, 0.0F, -11.5F));
        fore3Right.addChild("forerib3_right", ModelPartBuilder.create().uv(16, 32).mirrored().cuboid(-9.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.pivot(0.0F, 0.0F, -11.5F));
        ModelPartData fore4Left = fore3Left.addChild("fore4_left", ModelPartBuilder.create().uv(0, 137).cuboid(0.0F, 0.0F, -12.0F, 8.0F, 0.0F, 21.0F, Flat.Y), ModelTransform.pivot(9.0F, 0.0F, 0.0F));
        ModelPartData fore4Right = fore3Right.addChild("fore4_right", ModelPartBuilder.create().uv(0, 137).mirrored().cuboid(-8.0F, 0.0F, -12.0F, 8.0F, 0.0F, 21.0F, Flat.Y).mirrored(false), ModelTransform.pivot(-9.0F, 0.0F, 0.0F));
        fore4Left.addChild("forerib4_left", ModelPartBuilder.create().uv(16, 34).cuboid(0.0F, -0.5F, -0.5F, 8.0F, 1.0F, 1.0F), ModelTransform.of(0.0F, 0.0F, -11.5F, 0.0F, -0.5586F, 0.0F));
        fore4Right.addChild("forerib4_right", ModelPartBuilder.create().uv(16, 34).mirrored().cuboid(-8.0F, -0.5F, -0.5F, 8.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(0.0F, 0.0F, -11.5F, 0.0F, 0.5586F, 0.0F));
        ModelPartData hind0Left = thorax.addChild("hind0_left", ModelPartBuilder.create().uv(0, 158).cuboid(0.0F, 0.0F, -1.0F, 9.0F, 0.0F, 28.0F, Flat.Y), ModelTransform.pivot(4.0F, -2.0F, 1.0F));
        ModelPartData hind0Right = thorax.addChild("hind0_right", ModelPartBuilder.create().uv(0, 158).mirrored().cuboid(-9.0F, 0.0F, -1.0F, 9.0F, 0.0F, 28.0F, Flat.Y).mirrored(false), ModelTransform.pivot(-4.0F, -2.0F, 1.0F));
        hind0Left.addChild("hindrib0_left", ModelPartBuilder.create().uv(34, 34).cuboid(0.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F), ModelTransform.of(0.0F, 0.0F, -0.5F, 0.0F, -0.2187F, 0.0F));
        hind0Right.addChild("hindrib0_right", ModelPartBuilder.create().uv(34, 34).mirrored().cuboid(-9.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(0.0F, 0.0F, -0.5F, 0.0F, 0.2187F, 0.0F));
        ModelPartData hind1Left = hind0Left.addChild("hind1_left", ModelPartBuilder.create().uv(0, 186).cuboid(0.0F, 0.0F, 1.0F, 9.0F, 0.0F, 29.0F, Flat.Y), ModelTransform.pivot(9.0F, 0.0F, 0.0F));
        ModelPartData hind1Right = hind0Right.addChild("hind1_right", ModelPartBuilder.create().uv(0, 186).mirrored().cuboid(-9.0F, 0.0F, 1.0F, 9.0F, 0.0F, 29.0F, Flat.Y).mirrored(false), ModelTransform.pivot(-9.0F, 0.0F, 0.0F));
        hind1Left.addChild("hindrib1_left", ModelPartBuilder.create().uv(0, 36).cuboid(0.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F), ModelTransform.of(0.0F, 0.0F, 1.5F, 0.0F, -0.2187F, 0.0F));
        hind1Right.addChild("hindrib1_right", ModelPartBuilder.create().uv(0, 36).mirrored().cuboid(-9.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(0.0F, 0.0F, 1.5F, 0.0F, 0.2187F, 0.0F));
        ModelPartData hind2Left = hind1Left.addChild("hind2_left", ModelPartBuilder.create().uv(0, 215).cuboid(0.0F, 0.0F, 3.0F, 7.0F, 0.0F, 27.0F, Flat.Y), ModelTransform.pivot(9.0F, 0.0F, 0.0F));
        ModelPartData hind2Right = hind1Right.addChild("hind2_right", ModelPartBuilder.create().uv(0, 215).mirrored().cuboid(-7.0F, 0.0F, 3.0F, 7.0F, 0.0F, 27.0F, Flat.Y).mirrored(false), ModelTransform.pivot(-9.0F, 0.0F, 0.0F));
        hind2Left.addChild("hindrib2_left", ModelPartBuilder.create().uv(20, 36).cuboid(0.0F, -0.5F, -0.5F, 7.0F, 1.0F, 1.0F), ModelTransform.of(0.0F, 0.0F, 3.5F, 0.0F, -0.5191F, 0.0F));
        hind2Right.addChild("hindrib2_right", ModelPartBuilder.create().uv(20, 36).mirrored().cuboid(-7.0F, -0.5F, -0.5F, 7.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(0.0F, 0.0F, 3.5F, 0.0F, 0.5191F, 0.0F));
        ModelPartData hind3Left = hind2Left.addChild("hind3_left", ModelPartBuilder.create().uv(74, 53).cuboid(0.0F, 0.0F, 7.0F, 7.0F, 0.0F, 19.0F, Flat.Y), ModelTransform.pivot(7.0F, 0.0F, 0.0F));
        ModelPartData hind3Right = hind2Right.addChild("hind3_right", ModelPartBuilder.create().uv(74, 53).mirrored().cuboid(-7.0F, 0.0F, 7.0F, 7.0F, 0.0F, 19.0F, Flat.Y).mirrored(false), ModelTransform.pivot(-7.0F, 0.0F, 0.0F));
        hind3Left.addChild("hindrib3_left", ModelPartBuilder.create().uv(36, 36).cuboid(0.0F, -0.5F, -0.5F, 7.0F, 1.0F, 1.0F), ModelTransform.of(0.0F, 0.0F, 7.5F, 0.0F, -0.852F, 0.0F));
        hind3Right.addChild("hindrib3_right", ModelPartBuilder.create().uv(36, 36).mirrored().cuboid(-7.0F, -0.5F, -0.5F, 7.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.of(0.0F, 0.0F, 7.5F, 0.0F, 0.852F, 0.0F));
        ModelPartData train0Left = hind1Left.addChild("train0_left", ModelPartBuilder.create().uv(0, 38).cuboid(-2.0F, 0.0F, 0.0F, 4.0F, 0.0F, 9.0F, Flat.Y), ModelTransform.of(4.0F, 0.0F, 27.0F, 0.0F, -0.1047F, 0.0F));
        ModelPartData train0Right = hind1Right.addChild("train0_right", ModelPartBuilder.create().uv(0, 38).mirrored().cuboid(-2.0F, 0.0F, 0.0F, 4.0F, 0.0F, 9.0F, Flat.Y).mirrored(false), ModelTransform.of(-4.0F, 0.0F, 27.0F, 0.0F, 0.1047F, 0.0F));
        ModelPartData train1Left = train0Left.addChild("train1_left", ModelPartBuilder.create().uv(26, 38).cuboid(-1.0F, 0.0F, 0.0F, 2.0F, 0.0F, 9.0F, Flat.Y), ModelTransform.of(0.0F, 0.0F, 9.0F, 0.0F, -0.0698F, 0.0F));
        ModelPartData train1Right = train0Right.addChild("train1_right", ModelPartBuilder.create().uv(26, 38).mirrored().cuboid(-1.0F, 0.0F, 0.0F, 2.0F, 0.0F, 9.0F, Flat.Y).mirrored(false), ModelTransform.of(0.0F, 0.0F, 9.0F, 0.0F, 0.0698F, 0.0F));
        train1Left.addChild("train2_left", ModelPartBuilder.create().uv(74, 72).cuboid(-3.0F, 0.0F, 0.0F, 6.0F, 0.0F, 7.0F, Flat.Y), ModelTransform.of(0.0F, 0.0F, 9.0F, 0.0F, 0.0524F, 0.0F));
        train1Right.addChild("train2_right", ModelPartBuilder.create().uv(74, 72).mirrored().cuboid(-3.0F, 0.0F, 0.0F, 6.0F, 0.0F, 7.0F, Flat.Y).mirrored(false), ModelTransform.of(0.0F, 0.0F, 9.0F, 0.0F, -0.0524F, 0.0F));
        fore2Left.addChild("look0_left", ModelPartBuilder.create().uv(48, 38).cuboid(-2.0F, -0.5F, -2.0F, 4.0F, 1.0F, 4.0F), ModelTransform.pivot(5.0F, 0.0F, 4.0F));
        fore2Right.addChild("look0_right", ModelPartBuilder.create().uv(48, 38).mirrored().cuboid(-2.0F, -0.5F, -2.0F, 4.0F, 1.0F, 4.0F).mirrored(false), ModelTransform.pivot(-5.0F, 0.0F, 4.0F));
        fore2Left.addChild("lid0_left", ModelPartBuilder.create().uv(78, 79).cuboid(-4.0F, -0.5F, 0.0F, 8.0F, 1.0F, 8.0F, new Dilation(0.15F)), ModelTransform.pivot(5.0F, 0.0F, 0.0F));
        fore2Right.addChild("lid0_right", ModelPartBuilder.create().uv(78, 79).mirrored().cuboid(-4.0F, -0.5F, 0.0F, 8.0F, 1.0F, 8.0F, new Dilation(0.15F)).mirrored(false), ModelTransform.pivot(-5.0F, 0.0F, 0.0F));
        fore1Left.addChild("look1_left", ModelPartBuilder.create().uv(120, 21).cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 1.0F, 2.0F), ModelTransform.pivot(5.0F, 0.0F, 3.0F));
        fore1Right.addChild("look1_right", ModelPartBuilder.create().uv(120, 21).mirrored().cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 1.0F, 2.0F).mirrored(false), ModelTransform.pivot(-5.0F, 0.0F, 3.0F));
        fore1Left.addChild("lid1_left", ModelPartBuilder.create().uv(100, 72).cuboid(-3.0F, -0.5F, 0.0F, 6.0F, 1.0F, 6.0F, new Dilation(0.15F)), ModelTransform.pivot(5.0F, 0.0F, 0.0F));
        fore1Right.addChild("lid1_right", ModelPartBuilder.create().uv(100, 72).mirrored().cuboid(-3.0F, -0.5F, 0.0F, 6.0F, 1.0F, 6.0F, new Dilation(0.15F)).mirrored(false), ModelTransform.pivot(-5.0F, 0.0F, 0.0F));
        fore3Left.addChild("look2_left", ModelPartBuilder.create().uv(120, 21).cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 1.0F, 2.0F), ModelTransform.pivot(5.0F, 0.0F, -3.0F));
        fore3Right.addChild("look2_right", ModelPartBuilder.create().uv(120, 21).mirrored().cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 1.0F, 2.0F).mirrored(false), ModelTransform.pivot(-5.0F, 0.0F, -3.0F));
        fore3Left.addChild("lid2_left", ModelPartBuilder.create().uv(100, 72).cuboid(-3.0F, -0.5F, 0.0F, 6.0F, 1.0F, 6.0F, new Dilation(0.15F)), ModelTransform.pivot(5.0F, 0.0F, -6.0F));
        fore3Right.addChild("lid2_right", ModelPartBuilder.create().uv(100, 72).mirrored().cuboid(-3.0F, -0.5F, 0.0F, 6.0F, 1.0F, 6.0F, new Dilation(0.15F)).mirrored(false), ModelTransform.pivot(-5.0F, 0.0F, -6.0F));
        fore1Left.addChild("look3_left", ModelPartBuilder.create().uv(120, 21).cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 1.0F, 2.0F), ModelTransform.pivot(6.0F, 0.0F, 11.0F));
        fore1Right.addChild("look3_right", ModelPartBuilder.create().uv(120, 21).mirrored().cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 1.0F, 2.0F).mirrored(false), ModelTransform.pivot(-6.0F, 0.0F, 11.0F));
        fore1Left.addChild("lid3_left", ModelPartBuilder.create().uv(100, 72).cuboid(-3.0F, -0.5F, 0.0F, 6.0F, 1.0F, 6.0F, new Dilation(0.15F)), ModelTransform.pivot(6.0F, 0.0F, 8.0F));
        fore1Right.addChild("lid3_right", ModelPartBuilder.create().uv(100, 72).mirrored().cuboid(-3.0F, -0.5F, 0.0F, 6.0F, 1.0F, 6.0F, new Dilation(0.15F)).mirrored(false), ModelTransform.pivot(-6.0F, 0.0F, 8.0F));
        fore4Left.addChild("look4_left", ModelPartBuilder.create().uv(98, 12).cuboid(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.pivot(4.0F, 0.0F, -5.0F));
        fore4Right.addChild("look4_right", ModelPartBuilder.create().uv(98, 12).mirrored().cuboid(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.pivot(-4.0F, 0.0F, -5.0F));
        fore4Left.addChild("lid4_left", ModelPartBuilder.create().uv(48, 43).cuboid(-2.0F, -0.5F, 0.0F, 4.0F, 1.0F, 4.0F, new Dilation(0.15F)), ModelTransform.pivot(4.0F, 0.0F, -7.0F));
        fore4Right.addChild("lid4_right", ModelPartBuilder.create().uv(48, 43).mirrored().cuboid(-2.0F, -0.5F, 0.0F, 4.0F, 1.0F, 4.0F, new Dilation(0.15F)).mirrored(false), ModelTransform.pivot(-4.0F, 0.0F, -7.0F));
        fore3Left.addChild("look5_left", ModelPartBuilder.create().uv(98, 12).cuboid(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.pivot(4.0F, 0.0F, 8.0F));
        fore3Right.addChild("look5_right", ModelPartBuilder.create().uv(98, 12).mirrored().cuboid(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.pivot(-4.0F, 0.0F, 8.0F));
        fore3Left.addChild("lid5_left", ModelPartBuilder.create().uv(48, 43).cuboid(-2.0F, -0.5F, 0.0F, 4.0F, 1.0F, 4.0F, new Dilation(0.15F)), ModelTransform.pivot(4.0F, 0.0F, 6.0F));
        fore3Right.addChild("lid5_right", ModelPartBuilder.create().uv(48, 43).mirrored().cuboid(-2.0F, -0.5F, 0.0F, 4.0F, 1.0F, 4.0F, new Dilation(0.15F)).mirrored(false), ModelTransform.pivot(-4.0F, 0.0F, 6.0F));
        hind1Left.addChild("look6_left", ModelPartBuilder.create().uv(48, 38).cuboid(-2.0F, -0.5F, -2.0F, 4.0F, 1.0F, 4.0F), ModelTransform.pivot(5.0F, 0.0F, 17.0F));
        hind1Right.addChild("look6_right", ModelPartBuilder.create().uv(48, 38).mirrored().cuboid(-2.0F, -0.5F, -2.0F, 4.0F, 1.0F, 4.0F).mirrored(false), ModelTransform.pivot(-5.0F, 0.0F, 17.0F));
        hind1Left.addChild("lid6_left", ModelPartBuilder.create().uv(78, 79).cuboid(-4.0F, -0.5F, 0.0F, 8.0F, 1.0F, 8.0F, new Dilation(0.15F)), ModelTransform.pivot(5.0F, 0.0F, 13.0F));
        hind1Right.addChild("lid6_right", ModelPartBuilder.create().uv(78, 79).mirrored().cuboid(-4.0F, -0.5F, 0.0F, 8.0F, 1.0F, 8.0F, new Dilation(0.15F)).mirrored(false), ModelTransform.pivot(-5.0F, 0.0F, 13.0F));
        hind0Left.addChild("look7_left", ModelPartBuilder.create().uv(120, 21).cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 1.0F, 2.0F), ModelTransform.pivot(5.0F, 0.0F, 15.0F));
        hind0Right.addChild("look7_right", ModelPartBuilder.create().uv(120, 21).mirrored().cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 1.0F, 2.0F).mirrored(false), ModelTransform.pivot(-5.0F, 0.0F, 15.0F));
        hind0Left.addChild("lid7_left", ModelPartBuilder.create().uv(100, 72).cuboid(-3.0F, -0.5F, 0.0F, 6.0F, 1.0F, 6.0F, new Dilation(0.15F)), ModelTransform.pivot(5.0F, 0.0F, 12.0F));
        hind0Right.addChild("lid7_right", ModelPartBuilder.create().uv(100, 72).mirrored().cuboid(-3.0F, -0.5F, 0.0F, 6.0F, 1.0F, 6.0F, new Dilation(0.15F)).mirrored(false), ModelTransform.pivot(-5.0F, 0.0F, 12.0F));
        hind2Left.addChild("look8_left", ModelPartBuilder.create().uv(120, 21).cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 1.0F, 2.0F), ModelTransform.pivot(4.0F, 0.0F, 19.0F));
        hind2Right.addChild("look8_right", ModelPartBuilder.create().uv(120, 21).mirrored().cuboid(-1.0F, -0.5F, -1.0F, 2.0F, 1.0F, 2.0F).mirrored(false), ModelTransform.pivot(-4.0F, 0.0F, 19.0F));
        hind2Left.addChild("lid8_left", ModelPartBuilder.create().uv(100, 72).cuboid(-3.0F, -0.5F, 0.0F, 6.0F, 1.0F, 6.0F, new Dilation(0.15F)), ModelTransform.pivot(4.0F, 0.0F, 16.0F));
        hind2Right.addChild("lid8_right", ModelPartBuilder.create().uv(100, 72).mirrored().cuboid(-3.0F, -0.5F, 0.0F, 6.0F, 1.0F, 6.0F, new Dilation(0.15F)).mirrored(false), ModelTransform.pivot(-4.0F, 0.0F, 16.0F));
        hind1Left.addChild("look9_left", ModelPartBuilder.create().uv(98, 12).cuboid(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.pivot(4.0F, 0.0F, 26.0F));
        hind1Right.addChild("look9_right", ModelPartBuilder.create().uv(98, 12).mirrored().cuboid(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F).mirrored(false), ModelTransform.pivot(-4.0F, 0.0F, 26.0F));
        hind1Left.addChild("lid9_left", ModelPartBuilder.create().uv(48, 43).cuboid(-2.0F, -0.5F, 0.0F, 4.0F, 1.0F, 4.0F, new Dilation(0.15F)), ModelTransform.pivot(4.0F, 0.0F, 24.0F));
        hind1Right.addChild("lid9_right", ModelPartBuilder.create().uv(48, 43).mirrored().cuboid(-2.0F, -0.5F, 0.0F, 4.0F, 1.0F, 4.0F, new Dilation(0.15F)).mirrored(false), ModelTransform.pivot(-4.0F, 0.0F, 24.0F));
        return TexturedModelData.of(data, 128, 256);
    }

    // ---- how she moves
    public void pose(Moment now) {
        this.root.traverse().forEach(ModelPart::resetTransform);
        Rig.Pose p = Rig.pose(now.state, now.t, now.was, now.clock, now.wing);
        for (int s = 0; s < 2; s++) {
            float sg = s == 0 ? 1.0F : -1.0F;
            for (int w = 0; w < 2; w++) {
                ModelPart[] on = this.wings[s][w];
                on[0].roll = -sg * p.lift[s][w];
                on[0].yaw = -sg * p.back[s][w];
                on[0].pitch = p.turn[s][w];
                for (int k = 1; k < on.length; k++) {
                    on[k].roll = -sg * p.bend[s][w][k - 1];
                }
            }
            // the ribbons stream after her
            float stream = Rig.flies(now.state) ? 1.0F : 0.25F;
            for (int k = 0; k < 3; k++) {
                this.train[s][k].pitch = -0.10F * p.lift[s][1] * stream + (0.05F + 0.13F * stream) * MathHelper.sin(now.clock * (0.06F + 0.10F * stream) - 0.8F * k + s);
                this.train[s][k].yaw += sg * 0.07F * MathHelper.sin(now.clock * 0.05F - 0.7F * k + 1.0F);
            }
        }
        this.body(now, p);
        this.eyes(now, p);
    }

    private void body(Moment now, Rig.Pose p) {
        float c = now.clock, slow = MathHelper.sin(c * 0.045F), up = (p.lift[0][0] + p.lift[1][0]) * 0.5F, flies = Rig.flies(now.state) ? 1.0F : 0.0F;
        // the body rides against the wings: they go down, and it goes up
        this.thorax.pivotY += flies * 0.8F * (up - 0.16F);
        this.thorax.pitch = flies * (0.10F - 0.05F * up) - (now.state == Rig.HOLDS ? 0.10F * up : 0.0F);
        float limp = now.state == Rig.DREAMS ? 1.0F : now.state == Rig.FOLDS ? MathHelper.clamp(now.t / 60.0F, 0.0F, 1.0F) : 0.0F;
        // she looks at whom she looks at, as far as her neck goes
        float yaw = (float)MathHelper.atan2(-now.at.x, -now.at.z), pitch = (float)MathHelper.atan2(now.at.y, MathHelper.sqrt(now.at.x * now.at.x + now.at.z * now.at.z));
        yaw = MathHelper.clamp(yaw, -0.95F, 0.95F) * (1.0F - limp);
        pitch = MathHelper.clamp(pitch, -0.55F, 0.85F) * (1.0F - limp) + 0.42F * limp;
        this.neck.yaw = yaw * 0.35F;
        this.neck.pitch = pitch * 0.35F + 0.02F * slow;
        this.head.yaw = yaw * 0.65F + 0.05F * now.flinches * MathHelper.sin(c * 2.4F);
        this.head.pitch = pitch * 0.65F - 0.18F * now.flinches;
        this.head.roll = 0.05F * MathHelper.sin(c * 0.031F) * (1.0F - limp);
        for (int s = 0; s < 2; s++) {
            float sg = s == 0 ? 1.0F : -1.0F, sway = MathHelper.sin(c * 0.075F + s * 0.9F);
            for (int k = 0; k < 2; k++) {
                this.feelers[s][k].roll += sg * (0.05F * MathHelper.sin(c * 0.075F + s * 0.9F - k * 0.8F) + 0.10F * limp);
                this.feelers[s][k].pitch += 0.05F * MathHelper.sin(c * 0.06F - k * 0.9F + s) + 0.12F * flies - 0.16F * now.stares + 0.22F * limp;
            }
            float open = now.own;
            // her own lids: half down as she is; wide when she is startled; and down when nothing keeps them up any more
            this.over[s].yScale = MathHelper.clamp(0.72F + 0.62F * open - 0.50F * now.stares, 0.12F, 1.42F);
            this.under[s].yScale = MathHelper.clamp(0.50F + 0.42F * open - 0.30F * now.stares, 0.12F, 0.96F);
            this.irises[s].pivotX += MathHelper.clamp(-now.at.x * 0.012F, -0.9F, 0.9F) + 0.06F * sway;
            this.irises[s].pivotY += MathHelper.clamp(now.at.y * 0.008F, -0.4F, 0.6F);
            this.irises[s].xScale = this.irises[s].yScale = 1.0F - 0.30F * now.stares;
            for (int i = 0; i < 3; i++) {
                // they hold on; in the air they are drawn up under her and trail a little
                float held = 1.0F - flies;
                this.legs[s][i][0].roll += sg * (0.20F * flies + 0.03F * slow * held);
                this.legs[s][i][0].yaw += -sg * (0.34F * flies) + sg * 0.04F * MathHelper.sin(c * 0.13F + i) * flies;
                this.legs[s][i][1].roll += sg * (0.62F * flies - 0.05F * up * held);
                this.legs[s][i][2].roll += sg * (0.50F * flies);
            }
        }
        for (int i = 0; i < this.belly.length; i++) {
            this.belly[i].pitch += 0.018F * MathHelper.sin(c * 0.045F - i * 0.35F) + flies * (0.055F * MathHelper.sin(c * 0.36F - 1.2F - i * 0.4F) + 0.035F) + 0.05F * limp;
            this.belly[i].yaw = 0.022F * MathHelper.sin(c * 0.037F - i * 0.5F);
        }
        this.brush.pitch += 0.08F * MathHelper.sin(c * 0.10F);
        this.brush.yaw += 0.06F * MathHelper.sin(c * 0.08F);
        for (int i = 0; i < 2; i++) {
            this.links[i].pitch += flies * (0.16F + 0.07F * MathHelper.sin(c * 0.36F - i * 0.5F)) * (i == 0 ? 1.0F : 0.3F) + 0.02F * MathHelper.sin(c * 0.08F - i);
            this.links[i].roll = 0.05F * MathHelper.sin(c * 0.10F - i * 0.6F);
        }
        this.watch.yaw = 0.22F * MathHelper.sin(c * 0.10F);
    }

    /** Every eye on her wings looks at whom she looks at, each from where it is. With each of the five it counts for that has been shut its lid comes down by a fifth. */
    private void eyes(Moment now, Rig.Pose p) {
        Matrix4f[][][] back = new Matrix4f[2][2][5];
        for (int i = 0; i < this.look.length; i++) {
            float shut = 0.0F;
            for (int k = 0; k < Rig.EACH; k++) {
                shut += now.shut[i * Rig.EACH + k] / Rig.EACH;
            }
            ModelPart iris = this.look[i], lid = this.lids[i];
            lid.visible = shut > 0.02F;
            lid.zScale = Math.max(0.04F, shut);
            iris.visible = shut < 0.97F;
            if (!iris.visible) {
                continue;
            }
            float[] e = Rig.eye(i * Rig.EACH);
            int s = Rig.side(i * Rig.EACH), w = (int)e[0], k = (int)e[1];
            if (back[s][w][k] == null) {
                back[s][w][k] = Rig.strip(p, s, w, k, new Matrix4f()).invert();
            }
            Vector3f to = back[s][w][k].transformPosition(new Vector3f(now.at)).sub(s == 0 ? e[2] : -e[2], 0.0F, e[3]);
            // (it goes as far as the white about it, a texel; in a small one half of that)
            float far = Math.max(1.0F, to.length()), room = e[4] > 8.0F ? 1.0F : 0.5F;
            iris.pivotX += to.x / far * room;
            iris.pivotZ += to.z / far * room;
            float narrow = 1.0F - 0.24F * now.stares;
            iris.xScale = iris.zScale = narrow;
        }
    }
}
