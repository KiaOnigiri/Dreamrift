package com.windykindy49.dreamrift.deep.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.deep.vigil.Rig;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Insomnia: a moth as large as a house. A hundred eyes are open on her wings, and each of them looks at whoever is there; her belly shines like a lamp somebody has left on; about her neck hangs a watch, and
 * it is ten to four. Her own two eyes are never quite open and never quite shut. She is not cruel, she is tired.
 */
public class InsomniaModel {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("deep_insomnia"), "main");
    private static final String[] SIDES = {"_left", "_right"}, WINGS = {"fore", "hind"};
    private static final int[] STRIPS = {5, 4}, TUFTS = {13, 14, 13};
    private final ModelPart root, thorax, neck, head, coil, watch;
    private final ModelPart[] orbs = new ModelPart[2], irises = new ModelPart[2], over = new ModelPart[2], under = new ModelPart[2], belly = new ModelPart[7], links = new ModelPart[4], brush = new ModelPart[6];
    private final ModelPart[][] feelers = new ModelPart[2][3], tufts = new ModelPart[3][], train = new ModelPart[2][3];
    private final ModelPart[][][] wings = new ModelPart[2][2][], legs = new ModelPart[2][3][3];
    private final ModelPart[] look = new ModelPart[Rig.EYES_ALL], lids = new ModelPart[Rig.EYES_ALL];

    /** All that is about her at one moment, for whoever draws her. */
    public static final class Moment {
        /** What she does and for how long, what she did before; the time of the world; which wing gazes; how far each eye is shut, 0 to 1; how far she has shut her own two. */
        public int state, was, wing;
        public float t, clock, own, dims;
        public final float[] shut = new float[Rig.EYES_ALL];
        /** Whither she looks, told from the middle of her as her model is; and how wide her eyes are open for it, 0 to 1. */
        public final Vector3f at = new Vector3f(0.0F, 20.0F, -120.0F);
        public float stares, flinches;
    }

    public InsomniaModel(ModelPart part) {
        this.root = part;
        this.thorax = part.getChild("thorax");
        this.neck = this.thorax.getChild("neck");
        this.head = this.neck.getChild("head");
        this.coil = this.head.getChild("coil");
        ModelPart on = this.neck;
        for (int i = 0; i < 4; i++) {
            on = this.links[i] = on.getChild("link" + i);
        }
        this.watch = on.getChild("watch");
        on = this.thorax;
        for (int i = 0; i < this.belly.length; i++) {
            on = this.belly[i] = on.getChild("belly" + i);
        }
        for (int i = 0; i < 6; i++) {
            this.brush[i] = on.getChild("brush_" + i);
        }
        for (int r = 0; r < 3; r++) {
            this.tufts[r] = new ModelPart[TUFTS[r]];
            for (int i = 0; i < TUFTS[r]; i++) {
                this.tufts[r][i] = this.neck.getChild("tuft" + r + "_" + i);
            }
        }
        for (int s = 0; s < 2; s++) {
            this.orbs[s] = this.head.getChild("orb" + SIDES[s]);
            this.irises[s] = this.orbs[s].getChild("iris" + SIDES[s]);
            this.over[s] = this.orbs[s].getChild("over" + SIDES[s]);
            this.under[s] = this.orbs[s].getChild("under" + SIDES[s]);
            this.feelers[s][0] = this.head.getChild("feeler" + SIDES[s]);
            this.feelers[s][1] = this.feelers[s][0].getChild("feelerb" + SIDES[s]);
            this.feelers[s][2] = this.feelers[s][1].getChild("feelerc" + SIDES[s]);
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
        }
        for (int i = 0; i < Rig.EYES_ALL; i++) {
            float[] e = Rig.eye(i);
            int w = Rig.wing(i), n = i % Rig.SIDE - (w == 0 ? 0 : Rig.FORE_HAS);
            String kind = e[4] > 12.0F ? "x" : e[4] > 8.0F ? "l" : e[4] > 5.0F ? "m" : "s", side = SIDES[Rig.side(i)] + "_" + n;
            ModelPart strip = this.wings[Rig.side(i)][w][(int)e[1]];
            this.look[i] = strip.getChild(WINGS[w] + "iris" + kind + side);
            this.lids[i] = strip.getChild(WINGS[w] + "lid" + kind + side);
        }
    }

    public ModelPart root() {
        return this.root;
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        // the breast, in a coat of fur; from it hang the legs, and the wings go out from it
        ModelPartData thorax = root.addChild("thorax", ModelPartBuilder.create().uv(0, 90).cuboid(-16.0F, -15.0F, -18.0F, 32.0F, 28.0F, 37.0F).uv(415, 0).cuboid(-19.0F, -11.0F, -15.0F, 38.0F, 20.0F, 31.0F).uv(108, 162).cuboid(-12.0F, -18.0F, -14.0F, 24.0F, 4.0F, 29.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        thorax.addChild("ruff0", ModelPartBuilder.create().uv(597, 67).cuboid(-12.5F, 0.0F, 0.0F, 25.0F, 3.0F, 17.0F), ModelTransform.of(0.0F, -17.0F, -12.0F, -0.3F, 0.0F, 0.0F));
        thorax.addChild("ruff1", ModelPartBuilder.create().uv(402, 120).cuboid(-14.0F, 0.0F, 0.0F, 28.0F, 3.0F, 17.0F), ModelTransform.of(0.0F, -17.6F, -1.0F, -0.24F, 0.0F, 0.0F));
        thorax.addChild("ruff2", ModelPartBuilder.create().uv(0, 276).cuboid(-12.5F, 0.0F, 0.0F, 25.0F, 3.0F, 17.0F, new Dilation(0.08F)), ModelTransform.of(0.0F, -16.6F, 9.0F, -0.18F, 0.0F, 0.0F));
        thorax.addChild("bib0", ModelPartBuilder.create().uv(697, 36).cuboid(-12.0F, -3.0F, 0.0F, 24.0F, 3.0F, 16.0F), ModelTransform.of(0.0F, 12.6F, -14.0F, 0.34F, 0.0F, 0.0F));
        thorax.addChild("bib1", ModelPartBuilder.create().uv(797, 0).cuboid(-13.5F, -3.0F, 0.0F, 27.0F, 3.0F, 16.0F), ModelTransform.of(0.0F, 13.4F, -3.0F, 0.28F, 0.0F, 0.0F));
        thorax.addChild("bib2", ModelPartBuilder.create().uv(140, 233).cuboid(-12.0F, -3.0F, 0.0F, 24.0F, 3.0F, 16.0F), ModelTransform.of(0.0F, 12.6F, 7.0F, 0.22F, 0.0F, 0.0F));
        // plates of fur over the roots of the wings
        thorax.addChild("tegula_left", ModelPartBuilder.create().uv(81, 195).cuboid(-3.0F, -4.0F, -12.0F, 16.0F, 5.0F, 27.0F).uv(473, 121).cuboid(0.0F, -6.0F, -8.0F, 11.0F, 3.0F, 19.0F), ModelTransform.of(11.0F, -13.0F, -5.0F, 0.05F, 0.12F, 0.42F));
        thorax.addChild("tegula_right", ModelPartBuilder.create().uv(81, 195).mirrored().cuboid(-13.0F, -4.0F, -12.0F, 16.0F, 5.0F, 27.0F).uv(473, 121).mirrored().cuboid(-11.0F, -6.0F, -8.0F, 11.0F, 3.0F, 19.0F), ModelTransform.of(-11.0F, -13.0F, -5.0F, 0.05F, -0.12F, -0.42F));
        // a collar like the one of a dressing-gown: three rows of tufts, one behind another
        ModelPartData neck = thorax.addChild("neck", ModelPartBuilder.create().uv(0, 203).cuboid(-13.0F, -13.0F, -12.0F, 26.0F, 25.0F, 14.0F), ModelTransform.pivot(0.0F, -1.0F, -16.0F));
        neck.addChild("tuft0_0", ModelPartBuilder.create().uv(108, 172).cuboid(-5.0F, -15.0F, -1.5F, 10.0F, 15.0F, 3.0F).uv(0, 165).cuboid(-3.0F, -18.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(0.0F, -7.05F, -9.5F, 0.62F, 0.0F, 0.0F));
        neck.addChild("tuft0_1", ModelPartBuilder.create().uv(108, 172).cuboid(-5.0F, -15.0F, -1.5F, 10.0F, 15.0F, 3.0F).uv(0, 165).cuboid(-3.0F, -18.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(3.4854F, -6.2425F, -9.5F, 0.549F, -0.2593F, 0.4833F));
        neck.addChild("tuft0_2", ModelPartBuilder.create().uv(108, 172).cuboid(-5.0F, -15.0F, -1.5F, 10.0F, 15.0F, 3.0F).uv(0, 165).cuboid(-3.0F, -18.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(6.1724F, -4.0049F, -9.5F, 0.3522F, -0.4592F, 0.9666F));
        neck.addChild("tuft0_3", ModelPartBuilder.create().uv(108, 172).cuboid(-5.0F, -15.0F, -1.5F, 10.0F, 15.0F, 3.0F).uv(0, 165).cuboid(-3.0F, -18.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(7.4453F, -0.8498F, -9.5F, 0.0747F, -0.5539F, 1.45F));
        neck.addChild("tuft0_4", ModelPartBuilder.create().uv(108, 172).cuboid(-5.0F, -15.0F, -1.5F, 10.0F, 15.0F, 3.0F).uv(0, 165).cuboid(-3.0F, -18.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(7.0126F, 2.5F, -9.5F, -0.2199F, -0.5217F, 1.9333F));
        neck.addChild("tuft0_5", ModelPartBuilder.create().uv(108, 172).cuboid(-5.0F, -15.0F, -1.5F, 10.0F, 15.0F, 3.0F).uv(0, 165).cuboid(-3.0F, -18.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(4.9734F, 5.277F, -9.5F, -0.4641F, -0.37F, 2.4166F));
        neck.addChild("tuft0_6", ModelPartBuilder.create().uv(108, 172).cuboid(-5.0F, -15.0F, -1.5F, 10.0F, 15.0F, 3.0F).uv(0, 165).cuboid(-3.0F, -18.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(1.7949F, 6.8451F, -9.5F, -0.602F, -0.1335F, 2.8999F));
        neck.addChild("tuft0_7", ModelPartBuilder.create().uv(108, 172).cuboid(-5.0F, -15.0F, -1.5F, 10.0F, 15.0F, 3.0F).uv(0, 165).cuboid(-3.0F, -18.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(-1.7949F, 6.8451F, -9.5F, -0.602F, 0.1335F, 3.3833F));
        neck.addChild("tuft0_8", ModelPartBuilder.create().uv(108, 172).cuboid(-5.0F, -15.0F, -1.5F, 10.0F, 15.0F, 3.0F).uv(0, 165).cuboid(-3.0F, -18.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(-4.9734F, 5.277F, -9.5F, -0.4641F, 0.37F, 3.8666F));
        neck.addChild("tuft0_9", ModelPartBuilder.create().uv(108, 172).cuboid(-5.0F, -15.0F, -1.5F, 10.0F, 15.0F, 3.0F).uv(0, 165).cuboid(-3.0F, -18.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(-7.0126F, 2.5F, -9.5F, -0.2199F, 0.5217F, 4.3499F));
        neck.addChild("tuft0_10", ModelPartBuilder.create().uv(108, 172).cuboid(-5.0F, -15.0F, -1.5F, 10.0F, 15.0F, 3.0F).uv(0, 165).cuboid(-3.0F, -18.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(-7.4453F, -0.8498F, -9.5F, 0.0747F, 0.5539F, 4.8332F));
        neck.addChild("tuft0_11", ModelPartBuilder.create().uv(108, 172).cuboid(-5.0F, -15.0F, -1.5F, 10.0F, 15.0F, 3.0F).uv(0, 165).cuboid(-3.0F, -18.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(-6.1724F, -4.0049F, -9.5F, 0.3522F, 0.4592F, 5.3165F));
        neck.addChild("tuft0_12", ModelPartBuilder.create().uv(108, 172).cuboid(-5.0F, -15.0F, -1.5F, 10.0F, 15.0F, 3.0F).uv(0, 165).cuboid(-3.0F, -18.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(-3.4854F, -6.2425F, -9.5F, 0.549F, 0.2593F, 5.7999F));
        neck.addChild("tuft1_0", ModelPartBuilder.create().uv(415, 0).cuboid(-5.0F, -17.0F, -1.5F, 10.0F, 17.0F, 3.0F).uv(657, 0).cuboid(-3.0F, -20.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(2.0027F, -8.2479F, -5.0F, 0.4095F, -0.0841F, 0.2244F));
        neck.addChild("tuft1_1", ModelPartBuilder.create().uv(415, 0).cuboid(-5.0F, -17.0F, -1.5F, 10.0F, 17.0F, 3.0F).uv(657, 0).cuboid(-3.0F, -20.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(5.6114F, -6.6143F, -5.0F, 0.3284F, -0.2357F, 0.6732F));
        neck.addChild("tuft1_2", ModelPartBuilder.create().uv(415, 0).cuboid(-5.0F, -17.0F, -1.5F, 10.0F, 17.0F, 3.0F).uv(657, 0).cuboid(-3.0F, -20.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(8.1087F, -3.6707F, -5.0F, 0.1822F, -0.3406F, 1.122F));
        neck.addChild("tuft1_3", ModelPartBuilder.create().uv(415, 0).cuboid(-5.0F, -17.0F, -1.5F, 10.0F, 17.0F, 3.0F).uv(657, 0).cuboid(-3.0F, -20.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(9.0F, 0.0F, -5.0F, 0.0F, -0.378F, 1.5708F));
        neck.addChild("tuft1_4", ModelPartBuilder.create().uv(415, 0).cuboid(-5.0F, -17.0F, -1.5F, 10.0F, 17.0F, 3.0F).uv(657, 0).cuboid(-3.0F, -20.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(8.1087F, 3.6707F, -5.0F, -0.1822F, -0.3406F, 2.0196F));
        neck.addChild("tuft1_5", ModelPartBuilder.create().uv(415, 0).cuboid(-5.0F, -17.0F, -1.5F, 10.0F, 17.0F, 3.0F).uv(657, 0).cuboid(-3.0F, -20.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(5.6114F, 6.6143F, -5.0F, -0.3284F, -0.2357F, 2.4684F));
        neck.addChild("tuft1_6", ModelPartBuilder.create().uv(415, 0).cuboid(-5.0F, -17.0F, -1.5F, 10.0F, 17.0F, 3.0F).uv(657, 0).cuboid(-3.0F, -20.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(2.0027F, 8.2479F, -5.0F, -0.4095F, -0.0841F, 2.9172F));
        neck.addChild("tuft1_7", ModelPartBuilder.create().uv(415, 0).cuboid(-5.0F, -17.0F, -1.5F, 10.0F, 17.0F, 3.0F).uv(657, 0).cuboid(-3.0F, -20.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(-2.0027F, 8.2479F, -5.0F, -0.4095F, 0.0841F, 3.366F));
        neck.addChild("tuft1_8", ModelPartBuilder.create().uv(415, 0).cuboid(-5.0F, -17.0F, -1.5F, 10.0F, 17.0F, 3.0F).uv(657, 0).cuboid(-3.0F, -20.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(-5.6114F, 6.6143F, -5.0F, -0.3284F, 0.2357F, 3.8148F));
        neck.addChild("tuft1_9", ModelPartBuilder.create().uv(415, 0).cuboid(-5.0F, -17.0F, -1.5F, 10.0F, 17.0F, 3.0F).uv(657, 0).cuboid(-3.0F, -20.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(-8.1087F, 3.6707F, -5.0F, -0.1822F, 0.3406F, 4.2636F));
        neck.addChild("tuft1_10", ModelPartBuilder.create().uv(415, 0).cuboid(-5.0F, -17.0F, -1.5F, 10.0F, 17.0F, 3.0F).uv(657, 0).cuboid(-3.0F, -20.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(-9.0F, 0.0F, -5.0F, 0.0F, 0.378F, 4.7124F));
        neck.addChild("tuft1_11", ModelPartBuilder.create().uv(415, 0).cuboid(-5.0F, -17.0F, -1.5F, 10.0F, 17.0F, 3.0F).uv(657, 0).cuboid(-3.0F, -20.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(-8.1087F, -3.6707F, -5.0F, 0.1822F, 0.3406F, 5.1612F));
        neck.addChild("tuft1_12", ModelPartBuilder.create().uv(415, 0).cuboid(-5.0F, -17.0F, -1.5F, 10.0F, 17.0F, 3.0F).uv(657, 0).cuboid(-3.0F, -20.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(-5.6114F, -6.6143F, -5.0F, 0.3284F, 0.2357F, 5.61F));
        neck.addChild("tuft1_13", ModelPartBuilder.create().uv(415, 0).cuboid(-5.0F, -17.0F, -1.5F, 10.0F, 17.0F, 3.0F).uv(657, 0).cuboid(-3.0F, -20.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(-2.0027F, -8.2479F, -5.0F, 0.4095F, 0.0841F, 6.0588F));
        neck.addChild("tuft2_0", ModelPartBuilder.create().uv(415, 51).cuboid(-5.0F, -17.0F, -1.5F, 10.0F, 17.0F, 3.0F).uv(197, 162).cuboid(-3.0F, -20.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(0.0F, -8.93F, 0.0F, 0.2F, 0.0F, 0.0F));
        neck.addChild("tuft2_1", ModelPartBuilder.create().uv(415, 51).cuboid(-5.0F, -17.0F, -1.5F, 10.0F, 17.0F, 3.0F).uv(197, 162).cuboid(-3.0F, -20.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(4.4149F, -7.9071F, 0.0F, 0.1771F, -0.0837F, 0.4833F));
        neck.addChild("tuft2_2", ModelPartBuilder.create().uv(415, 51).cuboid(-5.0F, -17.0F, -1.5F, 10.0F, 17.0F, 3.0F).uv(197, 162).cuboid(-3.0F, -20.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(7.8183F, -5.0728F, 0.0F, 0.1136F, -0.1481F, 0.9666F));
        neck.addChild("tuft2_3", ModelPartBuilder.create().uv(415, 51).cuboid(-5.0F, -17.0F, -1.5F, 10.0F, 17.0F, 3.0F).uv(197, 162).cuboid(-3.0F, -20.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(9.4307F, -1.0764F, 0.0F, 0.0241F, -0.1787F, 1.45F));
        neck.addChild("tuft2_4", ModelPartBuilder.create().uv(415, 51).cuboid(-5.0F, -17.0F, -1.5F, 10.0F, 17.0F, 3.0F).uv(197, 162).cuboid(-3.0F, -20.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(8.8827F, 3.1666F, 0.0F, -0.0709F, -0.1683F, 1.9333F));
        neck.addChild("tuft2_5", ModelPartBuilder.create().uv(415, 51).cuboid(-5.0F, -17.0F, -1.5F, 10.0F, 17.0F, 3.0F).uv(197, 162).cuboid(-3.0F, -20.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(6.2997F, 6.6842F, 0.0F, -0.1497F, -0.1194F, 2.4166F));
        neck.addChild("tuft2_6", ModelPartBuilder.create().uv(415, 51).cuboid(-5.0F, -17.0F, -1.5F, 10.0F, 17.0F, 3.0F).uv(197, 162).cuboid(-3.0F, -20.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(2.2735F, 8.6705F, 0.0F, -0.1942F, -0.0431F, 2.8999F));
        neck.addChild("tuft2_7", ModelPartBuilder.create().uv(415, 51).cuboid(-5.0F, -17.0F, -1.5F, 10.0F, 17.0F, 3.0F).uv(197, 162).cuboid(-3.0F, -20.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(-2.2735F, 8.6705F, 0.0F, -0.1942F, 0.0431F, 3.3833F));
        neck.addChild("tuft2_8", ModelPartBuilder.create().uv(415, 51).cuboid(-5.0F, -17.0F, -1.5F, 10.0F, 17.0F, 3.0F).uv(197, 162).cuboid(-3.0F, -20.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(-6.2997F, 6.6842F, 0.0F, -0.1497F, 0.1194F, 3.8666F));
        neck.addChild("tuft2_9", ModelPartBuilder.create().uv(415, 51).cuboid(-5.0F, -17.0F, -1.5F, 10.0F, 17.0F, 3.0F).uv(197, 162).cuboid(-3.0F, -20.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(-8.8827F, 3.1666F, 0.0F, -0.0709F, 0.1683F, 4.3499F));
        neck.addChild("tuft2_10", ModelPartBuilder.create().uv(415, 51).cuboid(-5.0F, -17.0F, -1.5F, 10.0F, 17.0F, 3.0F).uv(197, 162).cuboid(-3.0F, -20.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(-9.4307F, -1.0764F, 0.0F, 0.0241F, 0.1787F, 4.8332F));
        neck.addChild("tuft2_11", ModelPartBuilder.create().uv(415, 51).cuboid(-5.0F, -17.0F, -1.5F, 10.0F, 17.0F, 3.0F).uv(197, 162).cuboid(-3.0F, -20.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(-7.8183F, -5.0728F, 0.0F, 0.1136F, 0.1481F, 5.3165F));
        neck.addChild("tuft2_12", ModelPartBuilder.create().uv(415, 51).cuboid(-5.0F, -17.0F, -1.5F, 10.0F, 17.0F, 3.0F).uv(197, 162).cuboid(-3.0F, -20.0F, -1.0F, 6.0F, 4.0F, 2.0F), ModelTransform.of(-4.4149F, -7.9071F, 0.0F, 0.1771F, 0.0837F, 5.7999F));
        // the head: a pale round face, like that of an owl who has not slept
        ModelPartData head = neck.addChild("head", ModelPartBuilder.create().uv(0, 155).cuboid(-18.0F, -16.0F, -15.0F, 36.0F, 30.0F, 18.0F).uv(138, 127).cuboid(-20.0F, -11.0F, -13.0F, 40.0F, 22.0F, 13.0F).uv(0, 36).cuboid(-13.0F, -19.0F, -13.0F, 26.0F, 35.0F, 13.0F), ModelTransform.pivot(0.0F, -1.0F, -13.0F));
        head.addChild("disc_left", ModelPartBuilder.create().uv(72, 264).cuboid(-12.0F, -9.0F, -2.0F, 24.0F, 18.0F, 4.0F, new Dilation(0.16F)).uv(0, 296).cuboid(-9.0F, -12.0F, -2.2F, 18.0F, 24.0F, 4.0F, new Dilation(0.16F)).uv(797, 19).cuboid(-13.0F, -6.0F, -1.6F, 26.0F, 12.0F, 4.0F, new Dilation(0.16F)).uv(0, 0).cuboid(-6.0F, -13.0F, -1.8F, 12.0F, 26.0F, 4.0F, new Dilation(0.16F)), ModelTransform.of(11.0F, -2.0F, -16.2F, 0.0F, -0.16F, 0.0F));
        head.addChild("disc_right", ModelPartBuilder.create().uv(72, 264).mirrored().cuboid(-12.0F, -9.0F, -2.0F, 24.0F, 18.0F, 4.0F, new Dilation(0.08F)).uv(0, 296).mirrored().cuboid(-9.0F, -12.0F, -2.2F, 18.0F, 24.0F, 4.0F, new Dilation(0.08F)).uv(797, 19).mirrored().cuboid(-13.0F, -6.0F, -1.6F, 26.0F, 12.0F, 4.0F, new Dilation(0.08F)).uv(0, 0).mirrored().cuboid(-6.0F, -13.0F, -1.8F, 12.0F, 26.0F, 4.0F, new Dilation(0.08F)), ModelTransform.of(-11.0F, -2.0F, -16.2F, 0.0F, 0.16F, 0.0F));
        head.addChild("chin", ModelPartBuilder.create().uv(803, 35).cuboid(-7.0F, 0.0F, -3.0F, 14.0F, 6.0F, 7.0F).uv(388, 192).cuboid(-5.0F, 5.0F, -2.4F, 10.0F, 4.0F, 6.0F), ModelTransform.of(0.0F, 9.6F, -13.4F, 0.12F, 0.0F, 0.0F));
        head.addChild("nose", ModelPartBuilder.create().uv(101, 112).cuboid(-2.0F, -8.0F, -3.0F, 4.0F, 9.0F, 4.0F).uv(65, 32).cuboid(-3.0F, 0.0F, -4.0F, 6.0F, 9.0F, 5.0F, new Dilation(0.08F)).uv(0, 155).cuboid(-2.0F, 8.0F, -4.0F, 4.0F, 6.0F, 4.0F), ModelTransform.of(0.0F, -1.5F, -17.4F, -0.06F, 0.0F, 0.0F));
        ModelPartData coil = head.addChild("coil", ModelPartBuilder.create().uv(116, 24).cuboid(-1.0F, 0.0F, -2.0F, 2.0F, 7.0F, 2.0F).uv(73, 79).cuboid(-1.0F, 5.0F, -7.0F, 2.0F, 2.0F, 5.0F).uv(78, 46).cuboid(-1.0F, 0.0F, -7.0F, 2.0F, 5.0F, 2.0F).uv(116, 33).cuboid(-1.0F, 0.0F, -5.0F, 2.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 13.4F, -17.0F, 0.2F, 0.0F, 0.0F));
        // her own two eyes, which are never quite open and never quite shut, and what is under them
        ModelPartData orbLeft = head.addChild("orb_left", ModelPartBuilder.create().uv(681, 73).cuboid(-8.5F, -6.0F, -2.0F, 17.0F, 12.0F, 4.0F).uv(44, 296).cuboid(-6.0F, -8.5F, -2.0F, 12.0F, 17.0F, 4.0F).uv(565, 112).cuboid(-7.5F, -7.5F, -2.2F, 15.0F, 15.0F, 4.0F), ModelTransform.of(11.2F, -2.0F, -17.6F, 0.0F, -0.16F, 0.0F));
        orbLeft.addChild("iris_left", ModelPartBuilder.create().uv(117, 155).cuboid(-4.5F, -4.5F, -1.0F, 9.0F, 9.0F, 1.0F), ModelTransform.pivot(0.0F, 0.0F, -1.7F));
        orbLeft.addChild("over_left", ModelPartBuilder.create().uv(483, 83).cuboid(-8.5F, 2.0F, -1.6F, 17.0F, 6.0F, 4.0F, new Dilation(0.08F)).uv(519, 51).cuboid(-6.0F, 0.0F, -1.5F, 12.0F, 3.0F, 4.0F, new Dilation(0.08F)).uv(0, 123).cuboid(-7.5F, 8.0F, -1.7F, 15.0F, 1.0F, 3.0F, new Dilation(0.08F)), ModelTransform.pivot(0.0F, -9.2F, -1.5F));
        orbLeft.addChild("under_left", ModelPartBuilder.create().uv(424, 178).cuboid(-8.5F, -6.0F, -1.6F, 17.0F, 5.0F, 4.0F, new Dilation(0.08F)).uv(307, 117).cuboid(-6.0F, -1.0F, -1.5F, 12.0F, 1.0F, 4.0F, new Dilation(0.08F)), ModelTransform.pivot(0.0F, 9.2F, -1.3F));
        ModelPartData orbRight = head.addChild("orb_right", ModelPartBuilder.create().uv(681, 73).mirrored().cuboid(-8.5F, -6.0F, -2.0F, 17.0F, 12.0F, 4.0F).uv(44, 296).mirrored().cuboid(-6.0F, -8.5F, -2.0F, 12.0F, 17.0F, 4.0F).uv(565, 112).mirrored().cuboid(-7.5F, -7.5F, -2.2F, 15.0F, 15.0F, 4.0F), ModelTransform.of(-11.2F, -2.0F, -17.6F, 0.0F, 0.16F, 0.0F));
        orbRight.addChild("iris_right", ModelPartBuilder.create().uv(117, 155).mirrored().cuboid(-4.5F, -4.5F, -1.0F, 9.0F, 9.0F, 1.0F), ModelTransform.pivot(0.0F, 0.0F, -1.7F));
        orbRight.addChild("over_right", ModelPartBuilder.create().uv(483, 83).mirrored().cuboid(-8.5F, 2.0F, -1.6F, 17.0F, 6.0F, 4.0F, new Dilation(0.08F)).uv(519, 51).mirrored().cuboid(-6.0F, 0.0F, -1.5F, 12.0F, 3.0F, 4.0F, new Dilation(0.08F)).uv(0, 123).mirrored().cuboid(-7.5F, 8.0F, -1.7F, 15.0F, 1.0F, 3.0F, new Dilation(0.08F)), ModelTransform.pivot(0.0F, -9.2F, -1.5F));
        orbRight.addChild("under_right", ModelPartBuilder.create().uv(424, 178).mirrored().cuboid(-8.5F, -6.0F, -1.6F, 17.0F, 5.0F, 4.0F, new Dilation(0.08F)).uv(307, 117).mirrored().cuboid(-6.0F, -1.0F, -1.5F, 12.0F, 1.0F, 4.0F, new Dilation(0.08F)), ModelTransform.pivot(0.0F, 9.2F, -1.3F));
        head.addChild("bag_left", ModelPartBuilder.create().uv(605, 32).cuboid(-7.0F, 0.0F, -1.0F, 14.0F, 2.0F, 2.0F).uv(522, 27).cuboid(-5.0F, 2.0F, -1.0F, 10.0F, 2.0F, 2.0F), ModelTransform.of(11.0F, 6.8F, -18.7F, 0.1F, -0.16F, 0.0F));
        head.addChild("bag_right", ModelPartBuilder.create().uv(605, 32).mirrored().cuboid(-7.0F, 0.0F, -1.0F, 14.0F, 2.0F, 2.0F).uv(522, 27).mirrored().cuboid(-5.0F, 2.0F, -1.0F, 10.0F, 2.0F, 2.0F), ModelTransform.of(-11.0F, 6.8F, -18.7F, 0.1F, 0.16F, 0.0F));
        // two horns of feathers over them, and the feelers, each like a comb
        head.addChild("horn0_left", ModelPartBuilder.create().uv(101, 88).cuboid(-4.0F, -19.0F, -1.5F, 8.0F, 21.0F, 3.0F).uv(22, 96).cuboid(-2.5F, -23.0F, -1.0F, 5.0F, 5.0F, 2.0F), ModelTransform.of(12.0F, -15.0F, -11.0F, 0.18F, 0.0F, 0.52F));
        head.addChild("horn0_right", ModelPartBuilder.create().uv(101, 88).mirrored().cuboid(-4.0F, -19.0F, -1.5F, 8.0F, 21.0F, 3.0F).uv(22, 96).mirrored().cuboid(-2.5F, -23.0F, -1.0F, 5.0F, 5.0F, 2.0F), ModelTransform.of(-12.0F, -15.0F, -11.0F, 0.18F, 0.0F, -0.52F));
        head.addChild("horn1_left", ModelPartBuilder.create().uv(637, 0).cuboid(-3.5F, -16.0F, -1.5F, 7.0F, 18.0F, 3.0F).uv(0, 36).cuboid(-2.0F, -20.0F, -1.0F, 4.0F, 5.0F, 2.0F), ModelTransform.of(16.0F, -11.0F, -9.0F, 0.18F, 0.0F, 0.86F));
        head.addChild("horn1_right", ModelPartBuilder.create().uv(637, 0).mirrored().cuboid(-3.5F, -16.0F, -1.5F, 7.0F, 18.0F, 3.0F).uv(0, 36).mirrored().cuboid(-2.0F, -20.0F, -1.0F, 4.0F, 5.0F, 2.0F), ModelTransform.of(-16.0F, -11.0F, -9.0F, 0.18F, 0.0F, -0.86F));
        ModelPartData feelerLeft = head.addChild("feeler_left", ModelPartBuilder.create().uv(185, 162).cuboid(-1.5F, -20.0F, -1.5F, 3.0F, 21.0F, 3.0F).uv(0, 105).cuboid(-10.0F, -20.0F, 0.0F, 20.0F, 18.0F, 0.0F, Flat.Z), ModelTransform.of(8.5F, -16.0F, -12.0F, 0.62F, -0.2F, 0.44F));
        ModelPartData feelerRight = head.addChild("feeler_right", ModelPartBuilder.create().uv(185, 162).mirrored().cuboid(-1.5F, -20.0F, -1.5F, 3.0F, 21.0F, 3.0F).uv(0, 105).mirrored().cuboid(-10.0F, -20.0F, 0.0F, 20.0F, 18.0F, 0.0F, Flat.Z), ModelTransform.of(-8.5F, -16.0F, -12.0F, 0.62F, 0.2F, -0.44F));
        ModelPartData feelerbLeft = feelerLeft.addChild("feelerb_left", ModelPartBuilder.create().uv(116, 0).cuboid(-1.0F, -21.0F, -1.0F, 2.0F, 22.0F, 2.0F).uv(0, 84).cuboid(-11.0F, -21.0F, 0.0F, 22.0F, 21.0F, 0.0F, Flat.Z), ModelTransform.of(0.0F, -19.5F, 0.0F, 0.26F, 0.0F, 0.1F));
        ModelPartData feelerbRight = feelerRight.addChild("feelerb_right", ModelPartBuilder.create().uv(116, 0).mirrored().cuboid(-1.0F, -21.0F, -1.0F, 2.0F, 22.0F, 2.0F).uv(0, 84).mirrored().cuboid(-11.0F, -21.0F, 0.0F, 22.0F, 21.0F, 0.0F, Flat.Z), ModelTransform.of(0.0F, -19.5F, 0.0F, 0.26F, 0.0F, -0.1F));
        ModelPartData feelercLeft = feelerbLeft.addChild("feelerc_left", ModelPartBuilder.create().uv(32, 0).cuboid(-0.5F, -18.0F, -0.5F, 1.0F, 19.0F, 1.0F).uv(20, 105).cuboid(-8.0F, -18.0F, 0.0F, 16.0F, 18.0F, 0.0F, Flat.Z), ModelTransform.of(0.0F, -20.5F, 0.0F, 0.3F, 0.0F, 0.12F));
        ModelPartData feelercRight = feelerbRight.addChild("feelerc_right", ModelPartBuilder.create().uv(32, 0).mirrored().cuboid(-0.5F, -18.0F, -0.5F, 1.0F, 19.0F, 1.0F).uv(20, 105).mirrored().cuboid(-8.0F, -18.0F, 0.0F, 16.0F, 18.0F, 0.0F, Flat.Z), ModelTransform.of(0.0F, -20.5F, 0.0F, 0.3F, 0.0F, -0.12F));
        // a watch on a chain about her neck: it stands at ten to four
        ModelPartData link0 = neck.addChild("link0", ModelPartBuilder.create().uv(30, 30).cuboid(-1.5F, 0.0F, 0.0F, 3.0F, 5.0F, 0.0F, Flat.Z), ModelTransform.of(0.0F, 11.0F, -11.0F, 0.55F, 0.0F, 0.0F));
        ModelPartData link1 = link0.addChild("link1", ModelPartBuilder.create().uv(32, 17).cuboid(0.0F, 0.0F, -1.5F, 0.0F, 5.0F, 3.0F, Flat.X), ModelTransform.of(0.0F, 4.0F, 0.0F, -0.12F, 0.0F, 0.0F));
        ModelPartData link2 = link1.addChild("link2", ModelPartBuilder.create().uv(33, 30).cuboid(-1.5F, 0.0F, 0.0F, 3.0F, 5.0F, 0.0F, Flat.Z), ModelTransform.of(0.0F, 4.0F, 0.0F, -0.12F, 0.0F, 0.0F));
        ModelPartData link3 = link2.addChild("link3", ModelPartBuilder.create().uv(32, 22).cuboid(0.0F, 0.0F, -1.5F, 0.0F, 5.0F, 3.0F, Flat.X), ModelTransform.of(0.0F, 4.0F, 0.0F, -0.12F, 0.0F, 0.0F));
        ModelPartData watch = link3.addChild("watch", ModelPartBuilder.create().uv(647, 87).cuboid(-6.0F, 1.0F, -2.0F, 12.0F, 14.0F, 4.0F).uv(603, 112).cuboid(-7.0F, 3.0F, -1.6F, 14.0F, 10.0F, 3.0F).uv(0, 43).cuboid(-2.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 4.0F, 0.0F, -0.2F, 0.0F, 0.0F));
        // her belly, which shines like a lamp somebody has left on: a band of fur, a band of light, a band of fur
        ModelPartData belly0 = thorax.addChild("belly0", ModelPartBuilder.create().uv(527, 60).cuboid(-15.5F, -14.5F, 0.0F, 31.0F, 29.0F, 4.0F).uv(741, 0).cuboid(-12.5F, -16.1F, 0.6F, 25.0F, 32.0F, 3.0F).uv(665, 0).cuboid(-14.0F, -13.0F, 3.0F, 28.0F, 26.0F, 10.0F), ModelTransform.of(0.0F, 0.0F, 16.0F, -0.03F, 0.0F, 0.0F));
        ModelPartData belly1 = belly0.addChild("belly1", ModelPartBuilder.create().uv(214, 162).cuboid(-16.5F, -15.5F, 0.0F, 33.0F, 31.0F, 4.0F).uv(80, 227).cuboid(-13.5F, -17.1F, 0.6F, 27.0F, 34.0F, 3.0F).uv(244, 122).cuboid(-15.0F, -14.0F, 3.0F, 30.0F, 28.0F, 10.0F), ModelTransform.of(0.0F, 0.2F, 12.0F, -0.03F, 0.0F, 0.0F));
        ModelPartData belly2 = belly1.addChild("belly2", ModelPartBuilder.create().uv(324, 127).cuboid(-16.0F, -15.0F, 0.0F, 32.0F, 30.0F, 4.0F).uv(167, 197).cuboid(-13.0F, -16.6F, 0.6F, 26.0F, 33.0F, 3.0F).uv(415, 83).cuboid(-14.5F, -13.5F, 3.0F, 29.0F, 27.0F, 10.0F, new Dilation(0.08F)), ModelTransform.of(0.0F, 0.2F, 12.0F, -0.03F, 0.0F, 0.0F));
        ModelPartData belly3 = belly2.addChild("belly3", ModelPartBuilder.create().uv(631, 36).cuboid(-14.5F, -13.5F, 0.0F, 29.0F, 27.0F, 4.0F).uv(225, 197).cuboid(-11.5F, -15.1F, 0.6F, 23.0F, 30.0F, 3.0F).uv(0, 242).cuboid(-13.0F, -12.0F, 3.0F, 26.0F, 24.0F, 10.0F), ModelTransform.of(0.0F, 0.2F, 12.0F, -0.03F, 0.0F, 0.0F));
        ModelPartData belly4 = belly3.addChild("belly4", ModelPartBuilder.create().uv(522, 0).cuboid(-12.5F, -11.5F, 0.0F, 25.0F, 23.0F, 4.0F).uv(350, 165).cuboid(-9.5F, -13.1F, 0.6F, 19.0F, 26.0F, 3.0F).uv(288, 161).cuboid(-11.0F, -10.0F, 3.0F, 22.0F, 20.0F, 9.0F), ModelTransform.of(0.0F, 0.2F, 12.0F, -0.03F, 0.0F, 0.0F));
        ModelPartData belly5 = belly4.addChild("belly5", ModelPartBuilder.create().uv(601, 87).cuboid(-9.5F, -9.0F, 0.0F, 19.0F, 18.0F, 4.0F).uv(277, 209).cuboid(-6.5F, -10.6F, 0.6F, 13.0F, 21.0F, 3.0F).uv(514, 116).cuboid(-8.0F, -7.5F, 3.0F, 16.0F, 15.0F, 9.0F), ModelTransform.of(0.0F, 0.2F, 11.0F, -0.03F, 0.0F, 0.0F));
        ModelPartData belly6 = belly5.addChild("belly6", ModelPartBuilder.create().uv(857, 19).cuboid(-6.5F, -6.0F, 0.0F, 13.0F, 12.0F, 4.0F).uv(499, 51).cuboid(-3.5F, -7.6F, 0.6F, 7.0F, 15.0F, 3.0F).uv(237, 230).cuboid(-5.0F, -4.5F, 3.0F, 10.0F, 9.0F, 8.0F), ModelTransform.of(0.0F, 0.2F, 11.0F, -0.03F, 0.0F, 0.0F));
        belly6.addChild("brush_0", ModelPartBuilder.create().uv(208, 230).cuboid(-3.0F, -1.0F, 0.0F, 6.0F, 2.0F, 17.0F), ModelTransform.of(0.0F, -3.2F, 5.0F, 0.24F, 0.0F, 0.0F));
        belly6.addChild("brush_1", ModelPartBuilder.create().uv(90, 155).cuboid(-3.0F, -1.0F, 0.0F, 6.0F, 2.0F, 15.0F), ModelTransform.of(3.2F, -1.6F, 5.0F, 0.1836F, 0.1546F, 0.0F));
        belly6.addChild("brush_2", ModelPartBuilder.create().uv(331, 195).cuboid(-3.0F, -1.0F, 0.0F, 6.0F, 2.0F, 14.0F), ModelTransform.of(3.2F, 2.4F, 5.0F, -0.0776F, 0.2271F, 0.0F));
        belly6.addChild("brush_3", ModelPartBuilder.create().uv(90, 155).cuboid(-3.0F, -1.0F, 0.0F, 6.0F, 2.0F, 15.0F), ModelTransform.of(-3.2F, -1.6F, 5.0F, 0.1836F, -0.1546F, 0.0F));
        belly6.addChild("brush_4", ModelPartBuilder.create().uv(331, 195).cuboid(-3.0F, -1.0F, 0.0F, 6.0F, 2.0F, 14.0F), ModelTransform.of(-3.2F, 2.4F, 5.0F, -0.0776F, -0.2271F, 0.0F));
        belly6.addChild("brush_5", ModelPartBuilder.create().uv(76, 286).cuboid(-3.0F, -1.0F, 0.0F, 6.0F, 2.0F, 13.0F), ModelTransform.of(0.0F, 3.2F, 5.0F, -0.24F, 0.0004F, 0.0F));
        // six thin legs with hooks: with these she holds on to a lid
        ModelPartData thigh0Left = thorax.addChild("thigh0_left", ModelPartBuilder.create().uv(761, 55).cuboid(0.0F, -2.5F, -2.5F, 20.0F, 5.0F, 5.0F), ModelTransform.of(10.0F, 10.0F, -13.0F, 0.0F, 0.62F, -0.36F));
        ModelPartData thigh0Right = thorax.addChild("thigh0_right", ModelPartBuilder.create().uv(761, 55).mirrored().cuboid(-20.0F, -2.5F, -2.5F, 20.0F, 5.0F, 5.0F), ModelTransform.of(-10.0F, 10.0F, -13.0F, 0.0F, -0.62F, 0.36F));
        ModelPartData shin0Left = thigh0Left.addChild("shin0_left", ModelPartBuilder.create().uv(22, 84).cuboid(0.0F, -1.5F, -1.5F, 20.0F, 3.0F, 3.0F).uv(0, 30).cuboid(3.0F, -3.0F, 0.0F, 15.0F, 6.0F, 0.0F, Flat.Z), ModelTransform.of(18.6F, 0.0F, 0.0F, 0.0F, 0.0F, 1.32F));
        ModelPartData shin0Right = thigh0Right.addChild("shin0_right", ModelPartBuilder.create().uv(22, 84).mirrored().cuboid(-20.0F, -1.5F, -1.5F, 20.0F, 3.0F, 3.0F).uv(0, 30).mirrored().cuboid(-18.0F, -3.0F, 0.0F, 15.0F, 6.0F, 0.0F, Flat.Z), ModelTransform.of(-18.6F, 0.0F, 0.0F, 0.0F, 0.0F, -1.32F));
        ModelPartData foot0Left = shin0Left.addChild("foot0_left", ModelPartBuilder.create().uv(68, 86).cuboid(0.0F, -1.0F, -1.0F, 9.0F, 2.0F, 2.0F).uv(54, 32).cuboid(8.0F, -1.0F, -3.0F, 5.0F, 2.0F, 2.0F).uv(113, 112).cuboid(8.0F, -1.0F, 1.0F, 5.0F, 2.0F, 2.0F), ModelTransform.of(19.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.35F));
        ModelPartData foot0Right = shin0Right.addChild("foot0_right", ModelPartBuilder.create().uv(68, 86).mirrored().cuboid(-9.0F, -1.0F, -1.0F, 9.0F, 2.0F, 2.0F).uv(54, 32).mirrored().cuboid(-13.0F, -1.0F, -3.0F, 5.0F, 2.0F, 2.0F).uv(113, 112).mirrored().cuboid(-13.0F, -1.0F, 1.0F, 5.0F, 2.0F, 2.0F), ModelTransform.of(-19.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.35F));
        ModelPartData thigh1Left = thorax.addChild("thigh1_left", ModelPartBuilder.create().uv(101, 286).cuboid(0.0F, -2.5F, -2.5F, 20.0F, 5.0F, 5.0F), ModelTransform.of(13.0F, 11.0F, -1.0F, 0.0F, 0.05F, -0.36F));
        ModelPartData thigh1Right = thorax.addChild("thigh1_right", ModelPartBuilder.create().uv(101, 286).mirrored().cuboid(-20.0F, -2.5F, -2.5F, 20.0F, 5.0F, 5.0F), ModelTransform.of(-13.0F, 11.0F, -1.0F, 0.0F, -0.05F, 0.36F));
        ModelPartData shin1Left = thigh1Left.addChild("shin1_left", ModelPartBuilder.create().uv(44, 317).cuboid(0.0F, -1.5F, -1.5F, 20.0F, 3.0F, 3.0F).uv(15, 30).cuboid(3.0F, -3.0F, 0.0F, 15.0F, 6.0F, 0.0F, Flat.Z), ModelTransform.of(18.6F, 0.0F, 0.0F, 0.0F, 0.0F, 1.32F));
        ModelPartData shin1Right = thigh1Right.addChild("shin1_right", ModelPartBuilder.create().uv(44, 317).mirrored().cuboid(-20.0F, -1.5F, -1.5F, 20.0F, 3.0F, 3.0F).uv(15, 30).mirrored().cuboid(-18.0F, -3.0F, 0.0F, 15.0F, 6.0F, 0.0F, Flat.Z), ModelTransform.of(-18.6F, 0.0F, 0.0F, 0.0F, 0.0F, -1.32F));
        ModelPartData foot1Left = shin1Left.addChild("foot1_left", ModelPartBuilder.create().uv(231, 127).cuboid(0.0F, -1.0F, -1.0F, 9.0F, 2.0F, 2.0F).uv(90, 155).cuboid(8.0F, -1.0F, -3.0F, 5.0F, 2.0F, 2.0F).uv(90, 159).cuboid(8.0F, -1.0F, 1.0F, 5.0F, 2.0F, 2.0F), ModelTransform.of(19.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.35F));
        ModelPartData foot1Right = shin1Right.addChild("foot1_right", ModelPartBuilder.create().uv(231, 127).mirrored().cuboid(-9.0F, -1.0F, -1.0F, 9.0F, 2.0F, 2.0F).uv(90, 155).mirrored().cuboid(-13.0F, -1.0F, -3.0F, 5.0F, 2.0F, 2.0F).uv(90, 159).mirrored().cuboid(-13.0F, -1.0F, 1.0F, 5.0F, 2.0F, 2.0F), ModelTransform.of(-19.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.35F));
        ModelPartData thigh2Left = thorax.addChild("thigh2_left", ModelPartBuilder.create().uv(512, 143).cuboid(0.0F, -2.5F, -2.5F, 20.0F, 5.0F, 5.0F), ModelTransform.of(11.0F, 11.0F, 10.0F, 0.0F, -0.6F, -0.36F));
        ModelPartData thigh2Right = thorax.addChild("thigh2_right", ModelPartBuilder.create().uv(512, 143).mirrored().cuboid(-20.0F, -2.5F, -2.5F, 20.0F, 5.0F, 5.0F), ModelTransform.of(-11.0F, 11.0F, 10.0F, 0.0F, 0.6F, 0.36F));
        ModelPartData shin2Left = thigh2Left.addChild("shin2_left", ModelPartBuilder.create().uv(273, 237).cuboid(0.0F, -1.5F, -1.5F, 20.0F, 3.0F, 3.0F).uv(22, 90).cuboid(3.0F, -3.0F, 0.0F, 15.0F, 6.0F, 0.0F, Flat.Z), ModelTransform.of(18.6F, 0.0F, 0.0F, 0.0F, 0.0F, 1.32F));
        ModelPartData shin2Right = thigh2Right.addChild("shin2_right", ModelPartBuilder.create().uv(273, 237).mirrored().cuboid(-20.0F, -1.5F, -1.5F, 20.0F, 3.0F, 3.0F).uv(22, 90).mirrored().cuboid(-18.0F, -3.0F, 0.0F, 15.0F, 6.0F, 0.0F, Flat.Z), ModelTransform.of(-18.6F, 0.0F, 0.0F, 0.0F, 0.0F, -1.32F));
        ModelPartData foot2Left = shin2Left.addChild("foot2_left", ModelPartBuilder.create().uv(393, 105).cuboid(0.0F, -1.0F, -1.0F, 9.0F, 2.0F, 2.0F).uv(90, 163).cuboid(8.0F, -1.0F, -3.0F, 5.0F, 2.0F, 2.0F).uv(0, 203).cuboid(8.0F, -1.0F, 1.0F, 5.0F, 2.0F, 2.0F), ModelTransform.of(19.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.35F));
        ModelPartData foot2Right = shin2Right.addChild("foot2_right", ModelPartBuilder.create().uv(393, 105).mirrored().cuboid(-9.0F, -1.0F, -1.0F, 9.0F, 2.0F, 2.0F).uv(90, 163).mirrored().cuboid(-13.0F, -1.0F, -3.0F, 5.0F, 2.0F, 2.0F).uv(0, 203).mirrored().cuboid(-13.0F, -1.0F, 1.0F, 5.0F, 2.0F, 2.0F), ModelTransform.of(-19.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.35F));
        // the wings, in strips that bend one after another; on each a rib along its fore edge, and the eyes
        ModelPartData fore0Left = thorax.addChild("fore0_left", ModelPartBuilder.create().uv(242, 0).cuboid(0.0F, 0.0F, -32.0F, 40.0F, 0.0F, 99.0F, Flat.Y), ModelTransform.pivot(14.0F, -10.0F, -7.0F));
        ModelPartData fore0Right = thorax.addChild("fore0_right", ModelPartBuilder.create().uv(242, 0).mirrored().cuboid(-40.0F, 0.0F, -32.0F, 40.0F, 0.0F, 99.0F, Flat.Y), ModelTransform.pivot(-14.0F, -10.0F, -7.0F));
        fore0Left.addChild("forerib00_left", ModelPartBuilder.create().uv(394, 165).cuboid(-3.0F, -3.5F, 0.0F, 25.0F, 7.0F, 6.0F, new Dilation(0.08F)), ModelTransform.of(0.0F, 0.0F, -13.6F, 0.0F, 0.3884F, 0.0F));
        fore0Right.addChild("forerib00_right", ModelPartBuilder.create().uv(394, 165).mirrored().cuboid(-22.0F, -3.5F, 0.0F, 25.0F, 7.0F, 6.0F, new Dilation(0.08F)), ModelTransform.of(0.0F, 0.0F, -13.6F, 0.0F, -0.3884F, 0.0F));
        fore0Left.addChild("forerib01_left", ModelPartBuilder.create().uv(867, 0).cuboid(0.0F, -3.5F, 0.0F, 22.0F, 7.0F, 6.0F), ModelTransform.of(20.0F, 0.0F, -21.7839F, 0.0F, 0.3544F, 0.0F));
        fore0Right.addChild("forerib01_right", ModelPartBuilder.create().uv(867, 0).mirrored().cuboid(-22.0F, -3.5F, 0.0F, 22.0F, 7.0F, 6.0F), ModelTransform.of(-20.0F, 0.0F, -21.7839F, 0.0F, -0.3544F, 0.0F));
        fore0Left.addChild("forevein00_left", ModelPartBuilder.create().uv(184, 263).cuboid(0.0F, -1.0F, -1.0F, 41.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 1.62F, 0.0F, 0.0736F, 0.0F));
        fore0Right.addChild("forevein00_right", ModelPartBuilder.create().uv(184, 263).mirrored().cuboid(-41.0F, -1.0F, -1.0F, 41.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 1.62F, 0.0F, -0.0736F, 0.0F));
        fore0Left.addChild("forevein01_left", ModelPartBuilder.create().uv(265, 233).cuboid(0.0F, -1.0F, -1.0F, 43.0F, 2.0F, 2.0F, new Dilation(0.08F)), ModelTransform.of(0.0F, 0.0F, 13.66F, 0.0F, -0.3385F, 0.0F));
        fore0Right.addChild("forevein01_right", ModelPartBuilder.create().uv(265, 233).mirrored().cuboid(-43.0F, -1.0F, -1.0F, 43.0F, 2.0F, 2.0F, new Dilation(0.08F)), ModelTransform.of(0.0F, 0.0F, 13.66F, 0.0F, 0.3385F, 0.0F));
        fore0Left.addChild("forevein02_left", ModelPartBuilder.create().uv(128, 280).cuboid(0.0F, -1.0F, -1.0F, 49.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 23.12F, 0.0F, -0.6148F, 0.0F));
        fore0Right.addChild("forevein02_right", ModelPartBuilder.create().uv(128, 280).mirrored().cuboid(-49.0F, -1.0F, -1.0F, 49.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 23.12F, 0.0F, 0.6148F, 0.0F));
        fore0Left.addChild("foreballm_left_6", ModelPartBuilder.create().uv(725, 55).cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F, new Dilation(0.08F)), ModelTransform.pivot(21.0F, 0.0F, 32.0F));
        fore0Left.addChild("foreirism_left_6", ModelPartBuilder.create().uv(415, 20).cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(21.0F, 0.0F, 32.0F));
        fore0Left.addChild("forelidm_left_6", ModelPartBuilder.create().uv(683, 55).cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(21.0F, 0.0F, 25.0F));
        fore0Right.addChild("foreballm_right_6", ModelPartBuilder.create().uv(725, 55).mirrored().cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F, new Dilation(0.08F)), ModelTransform.pivot(-21.0F, 0.0F, 32.0F));
        fore0Right.addChild("foreirism_right_6", ModelPartBuilder.create().uv(415, 20).mirrored().cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(-21.0F, 0.0F, 32.0F));
        fore0Right.addChild("forelidm_right_6", ModelPartBuilder.create().uv(683, 55).mirrored().cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(-21.0F, 0.0F, 25.0F));
        fore0Left.addChild("foreballm_left_12", ModelPartBuilder.create().uv(725, 55).cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F), ModelTransform.pivot(25.0F, 0.0F, 8.0F));
        fore0Left.addChild("foreirism_left_12", ModelPartBuilder.create().uv(415, 20).cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(25.0F, 0.0F, 8.0F));
        fore0Left.addChild("forelidm_left_12", ModelPartBuilder.create().uv(683, 55).cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(25.0F, 0.0F, 1.0F));
        fore0Right.addChild("foreballm_right_12", ModelPartBuilder.create().uv(725, 55).mirrored().cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F), ModelTransform.pivot(-25.0F, 0.0F, 8.0F));
        fore0Right.addChild("foreirism_right_12", ModelPartBuilder.create().uv(415, 20).mirrored().cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(-25.0F, 0.0F, 8.0F));
        fore0Right.addChild("forelidm_right_12", ModelPartBuilder.create().uv(683, 55).mirrored().cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(-25.0F, 0.0F, 1.0F));
        fore0Left.addChild("foreballs_left_23", ModelPartBuilder.create().uv(639, 105).cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(27.0F, 0.0F, -12.0F));
        fore0Left.addChild("foreiriss_left_23", ModelPartBuilder.create().uv(415, 71).cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(27.0F, 0.0F, -12.0F));
        fore0Left.addChild("forelids_left_23", ModelPartBuilder.create().uv(66, 203).cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(27.0F, 0.0F, -17.0F));
        fore0Right.addChild("foreballs_right_23", ModelPartBuilder.create().uv(639, 105).mirrored().cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(-27.0F, 0.0F, -12.0F));
        fore0Right.addChild("foreiriss_right_23", ModelPartBuilder.create().uv(415, 71).mirrored().cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(-27.0F, 0.0F, -12.0F));
        fore0Right.addChild("forelids_right_23", ModelPartBuilder.create().uv(66, 203).mirrored().cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(-27.0F, 0.0F, -17.0F));
        fore0Left.addChild("foreballs_left_26", ModelPartBuilder.create().uv(639, 105).cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F, new Dilation(0.08F)), ModelTransform.pivot(29.0F, 0.0F, 49.0F));
        fore0Left.addChild("foreiriss_left_26", ModelPartBuilder.create().uv(415, 71).cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(29.0F, 0.0F, 49.0F));
        fore0Left.addChild("forelids_left_26", ModelPartBuilder.create().uv(66, 203).cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(29.0F, 0.0F, 44.0F));
        fore0Right.addChild("foreballs_right_26", ModelPartBuilder.create().uv(639, 105).mirrored().cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F, new Dilation(0.08F)), ModelTransform.pivot(-29.0F, 0.0F, 49.0F));
        fore0Right.addChild("foreiriss_right_26", ModelPartBuilder.create().uv(415, 71).mirrored().cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(-29.0F, 0.0F, 49.0F));
        fore0Right.addChild("forelids_right_26", ModelPartBuilder.create().uv(66, 203).mirrored().cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(-29.0F, 0.0F, 44.0F));
        fore0Left.addChild("foreballs_left_31", ModelPartBuilder.create().uv(639, 105).cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F, new Dilation(0.16F)), ModelTransform.pivot(33.0F, 0.0F, 21.0F));
        fore0Left.addChild("foreiriss_left_31", ModelPartBuilder.create().uv(415, 71).cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(33.0F, 0.0F, 21.0F));
        fore0Left.addChild("forelids_left_31", ModelPartBuilder.create().uv(66, 203).cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(33.0F, 0.0F, 16.0F));
        fore0Right.addChild("foreballs_right_31", ModelPartBuilder.create().uv(639, 105).mirrored().cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F, new Dilation(0.16F)), ModelTransform.pivot(-33.0F, 0.0F, 21.0F));
        fore0Right.addChild("foreiriss_right_31", ModelPartBuilder.create().uv(415, 71).mirrored().cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(-33.0F, 0.0F, 21.0F));
        fore0Right.addChild("forelids_right_31", ModelPartBuilder.create().uv(66, 203).mirrored().cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(-33.0F, 0.0F, 16.0F));
        ModelPartData fore1Left = fore0Left.addChild("fore1_left", ModelPartBuilder.create().uv(151, 0).cuboid(0.0F, 0.0F, -44.0F, 40.0F, 0.0F, 120.0F, Flat.Y), ModelTransform.pivot(40.0F, 0.0F, 0.0F));
        ModelPartData fore1Right = fore0Right.addChild("fore1_right", ModelPartBuilder.create().uv(151, 0).mirrored().cuboid(-40.0F, 0.0F, -44.0F, 40.0F, 0.0F, 120.0F, Flat.Y), ModelTransform.pivot(-40.0F, 0.0F, 0.0F));
        fore1Left.addChild("forerib10_left", ModelPartBuilder.create().uv(170, 252).cuboid(0.0F, -3.0F, 0.0F, 22.0F, 6.0F, 5.0F, new Dilation(0.08F)), ModelTransform.of(0.0F, 0.0F, -29.1842F, 0.0F, 0.3216F, 0.0F));
        fore1Right.addChild("forerib10_right", ModelPartBuilder.create().uv(170, 252).mirrored().cuboid(-22.0F, -3.0F, 0.0F, 22.0F, 6.0F, 5.0F, new Dilation(0.08F)), ModelTransform.of(0.0F, 0.0F, -29.1842F, 0.0F, -0.3216F, 0.0F));
        fore1Left.addChild("forerib11_left", ModelPartBuilder.create().uv(128, 269).cuboid(0.0F, -3.0F, 0.0F, 21.0F, 6.0F, 5.0F), ModelTransform.of(20.0F, 0.0F, -35.8483F, 0.0F, 0.2596F, 0.0F));
        fore1Right.addChild("forerib11_right", ModelPartBuilder.create().uv(128, 269).mirrored().cuboid(-21.0F, -3.0F, 0.0F, 21.0F, 6.0F, 5.0F), ModelTransform.of(-20.0F, 0.0F, -35.8483F, 0.0F, -0.2596F, 0.0F));
        fore1Left.addChild("forevein10_left", ModelPartBuilder.create().uv(220, 249).cuboid(0.0F, -1.0F, -1.0F, 42.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 2.3048F, 0.0F, 0.2265F, 0.0F));
        fore1Right.addChild("forevein10_right", ModelPartBuilder.create().uv(220, 249).mirrored().cuboid(-42.0F, -1.0F, -1.0F, 42.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 2.3048F, 0.0F, -0.2265F, 0.0F));
        fore1Left.addChild("forevein11_left", ModelPartBuilder.create().uv(76, 301).cuboid(0.0F, -1.0F, -1.0F, 41.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 27.7428F, 0.0F, -0.0309F, 0.0F));
        fore1Right.addChild("forevein11_right", ModelPartBuilder.create().uv(76, 301).mirrored().cuboid(-41.0F, -1.0F, -1.0F, 41.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 27.7428F, 0.0F, 0.0309F, 0.0F));
        fore1Left.addChild("forevein12_left", ModelPartBuilder.create().uv(679, 89).cuboid(0.0F, -1.0F, -1.0F, 42.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 47.7299F, 0.0F, -0.2546F, 0.0F));
        fore1Right.addChild("forevein12_right", ModelPartBuilder.create().uv(679, 89).mirrored().cuboid(-42.0F, -1.0F, -1.0F, 42.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 47.7299F, 0.0F, 0.2546F, 0.0F));
        fore1Left.addChild("foreballl_left_1", ModelPartBuilder.create().uv(550, 93).cuboid(-8.5F, -1.0F, -8.5F, 17.0F, 2.0F, 17.0F), ModelTransform.pivot(11.5F, 0.0F, 12.5F));
        fore1Left.addChild("foreirisl_left_1", ModelPartBuilder.create().uv(357, 194).cuboid(-5.0F, -1.5F, -5.0F, 10.0F, 3.0F, 10.0F), ModelTransform.pivot(11.5F, 0.0F, 12.5F));
        fore1Left.addChild("forelidl_left_1", ModelPartBuilder.create().uv(493, 93).cuboid(-9.5F, -2.0F, 0.0F, 19.0F, 4.0F, 19.0F), ModelTransform.pivot(11.5F, 0.0F, 3.0F));
        fore1Right.addChild("foreballl_right_1", ModelPartBuilder.create().uv(550, 93).mirrored().cuboid(-8.5F, -1.0F, -8.5F, 17.0F, 2.0F, 17.0F), ModelTransform.pivot(-11.5F, 0.0F, 12.5F));
        fore1Right.addChild("foreirisl_right_1", ModelPartBuilder.create().uv(357, 194).mirrored().cuboid(-5.0F, -1.5F, -5.0F, 10.0F, 3.0F, 10.0F), ModelTransform.pivot(-11.5F, 0.0F, 12.5F));
        fore1Right.addChild("forelidl_right_1", ModelPartBuilder.create().uv(493, 93).mirrored().cuboid(-9.5F, -2.0F, 0.0F, 19.0F, 4.0F, 19.0F), ModelTransform.pivot(-11.5F, 0.0F, 3.0F));
        fore1Left.addChild("foreballl_left_4", ModelPartBuilder.create().uv(550, 93).cuboid(-8.5F, -1.0F, -8.5F, 17.0F, 2.0F, 17.0F, new Dilation(0.08F)), ModelTransform.pivot(30.5F, 0.0F, -10.5F));
        fore1Left.addChild("foreirisl_left_4", ModelPartBuilder.create().uv(357, 194).cuboid(-5.0F, -1.5F, -5.0F, 10.0F, 3.0F, 10.0F), ModelTransform.pivot(30.5F, 0.0F, -10.5F));
        fore1Left.addChild("forelidl_left_4", ModelPartBuilder.create().uv(493, 93).cuboid(-9.5F, -2.0F, 0.0F, 19.0F, 4.0F, 19.0F), ModelTransform.pivot(30.5F, 0.0F, -20.0F));
        fore1Right.addChild("foreballl_right_4", ModelPartBuilder.create().uv(550, 93).mirrored().cuboid(-8.5F, -1.0F, -8.5F, 17.0F, 2.0F, 17.0F, new Dilation(0.08F)), ModelTransform.pivot(-30.5F, 0.0F, -10.5F));
        fore1Right.addChild("foreirisl_right_4", ModelPartBuilder.create().uv(357, 194).mirrored().cuboid(-5.0F, -1.5F, -5.0F, 10.0F, 3.0F, 10.0F), ModelTransform.pivot(-30.5F, 0.0F, -10.5F));
        fore1Right.addChild("forelidl_right_4", ModelPartBuilder.create().uv(493, 93).mirrored().cuboid(-9.5F, -2.0F, 0.0F, 19.0F, 4.0F, 19.0F), ModelTransform.pivot(-30.5F, 0.0F, -20.0F));
        fore1Left.addChild("foreballl_left_5", ModelPartBuilder.create().uv(550, 93).cuboid(-8.5F, -1.0F, -8.5F, 17.0F, 2.0F, 17.0F, new Dilation(0.08F)), ModelTransform.pivot(28.5F, 0.0F, 34.5F));
        fore1Left.addChild("foreirisl_left_5", ModelPartBuilder.create().uv(357, 194).cuboid(-5.0F, -1.5F, -5.0F, 10.0F, 3.0F, 10.0F), ModelTransform.pivot(28.5F, 0.0F, 34.5F));
        fore1Left.addChild("forelidl_left_5", ModelPartBuilder.create().uv(493, 93).cuboid(-9.5F, -2.0F, 0.0F, 19.0F, 4.0F, 19.0F), ModelTransform.pivot(28.5F, 0.0F, 25.0F));
        fore1Right.addChild("foreballl_right_5", ModelPartBuilder.create().uv(550, 93).mirrored().cuboid(-8.5F, -1.0F, -8.5F, 17.0F, 2.0F, 17.0F, new Dilation(0.08F)), ModelTransform.pivot(-28.5F, 0.0F, 34.5F));
        fore1Right.addChild("foreirisl_right_5", ModelPartBuilder.create().uv(357, 194).mirrored().cuboid(-5.0F, -1.5F, -5.0F, 10.0F, 3.0F, 10.0F), ModelTransform.pivot(-28.5F, 0.0F, 34.5F));
        fore1Right.addChild("forelidl_right_5", ModelPartBuilder.create().uv(493, 93).mirrored().cuboid(-9.5F, -2.0F, 0.0F, 19.0F, 4.0F, 19.0F), ModelTransform.pivot(-28.5F, 0.0F, 25.0F));
        fore1Left.addChild("foreballm_left_10", ModelPartBuilder.create().uv(725, 55).cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F, new Dilation(0.08F)), ModelTransform.pivot(8.0F, 0.0F, 50.0F));
        fore1Left.addChild("foreirism_left_10", ModelPartBuilder.create().uv(415, 20).cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(8.0F, 0.0F, 50.0F));
        fore1Left.addChild("forelidm_left_10", ModelPartBuilder.create().uv(683, 55).cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(8.0F, 0.0F, 43.0F));
        fore1Right.addChild("foreballm_right_10", ModelPartBuilder.create().uv(725, 55).mirrored().cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F, new Dilation(0.08F)), ModelTransform.pivot(-8.0F, 0.0F, 50.0F));
        fore1Right.addChild("foreirism_right_10", ModelPartBuilder.create().uv(415, 20).mirrored().cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(-8.0F, 0.0F, 50.0F));
        fore1Right.addChild("forelidm_right_10", ModelPartBuilder.create().uv(683, 55).mirrored().cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(-8.0F, 0.0F, 43.0F));
        fore1Left.addChild("foreballs_left_17", ModelPartBuilder.create().uv(639, 105).cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(6.0F, 0.0F, -11.0F));
        fore1Left.addChild("foreiriss_left_17", ModelPartBuilder.create().uv(415, 71).cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(6.0F, 0.0F, -11.0F));
        fore1Left.addChild("forelids_left_17", ModelPartBuilder.create().uv(66, 203).cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(6.0F, 0.0F, -16.0F));
        fore1Right.addChild("foreballs_right_17", ModelPartBuilder.create().uv(639, 105).mirrored().cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(-6.0F, 0.0F, -11.0F));
        fore1Right.addChild("foreiriss_right_17", ModelPartBuilder.create().uv(415, 71).mirrored().cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(-6.0F, 0.0F, -11.0F));
        fore1Right.addChild("forelids_right_17", ModelPartBuilder.create().uv(66, 203).mirrored().cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(-6.0F, 0.0F, -16.0F));
        fore1Left.addChild("foreballs_left_20", ModelPartBuilder.create().uv(639, 105).cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(26.0F, 0.0F, 62.0F));
        fore1Left.addChild("foreiriss_left_20", ModelPartBuilder.create().uv(415, 71).cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(26.0F, 0.0F, 62.0F));
        fore1Left.addChild("forelids_left_20", ModelPartBuilder.create().uv(66, 203).cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(26.0F, 0.0F, 57.0F));
        fore1Right.addChild("foreballs_right_20", ModelPartBuilder.create().uv(639, 105).mirrored().cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(-26.0F, 0.0F, 62.0F));
        fore1Right.addChild("foreiriss_right_20", ModelPartBuilder.create().uv(415, 71).mirrored().cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(-26.0F, 0.0F, 62.0F));
        fore1Right.addChild("forelids_right_20", ModelPartBuilder.create().uv(66, 203).mirrored().cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(-26.0F, 0.0F, 57.0F));
        fore1Left.addChild("foreballs_left_25", ModelPartBuilder.create().uv(639, 105).cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(33.0F, 0.0F, 13.0F));
        fore1Left.addChild("foreiriss_left_25", ModelPartBuilder.create().uv(415, 71).cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(33.0F, 0.0F, 13.0F));
        fore1Left.addChild("forelids_left_25", ModelPartBuilder.create().uv(66, 203).cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(33.0F, 0.0F, 8.0F));
        fore1Right.addChild("foreballs_right_25", ModelPartBuilder.create().uv(639, 105).mirrored().cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(-33.0F, 0.0F, 13.0F));
        fore1Right.addChild("foreiriss_right_25", ModelPartBuilder.create().uv(415, 71).mirrored().cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(-33.0F, 0.0F, 13.0F));
        fore1Right.addChild("forelids_right_25", ModelPartBuilder.create().uv(66, 203).mirrored().cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(-33.0F, 0.0F, 8.0F));
        fore1Left.addChild("foreballs_left_27", ModelPartBuilder.create().uv(639, 105).cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F, new Dilation(0.08F)), ModelTransform.pivot(5.0F, 0.0F, 32.0F));
        fore1Left.addChild("foreiriss_left_27", ModelPartBuilder.create().uv(415, 71).cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(5.0F, 0.0F, 32.0F));
        fore1Left.addChild("forelids_left_27", ModelPartBuilder.create().uv(66, 203).cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(5.0F, 0.0F, 27.0F));
        fore1Right.addChild("foreballs_right_27", ModelPartBuilder.create().uv(639, 105).mirrored().cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F, new Dilation(0.08F)), ModelTransform.pivot(-5.0F, 0.0F, 32.0F));
        fore1Right.addChild("foreiriss_right_27", ModelPartBuilder.create().uv(415, 71).mirrored().cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(-5.0F, 0.0F, 32.0F));
        fore1Right.addChild("forelids_right_27", ModelPartBuilder.create().uv(66, 203).mirrored().cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(-5.0F, 0.0F, 27.0F));
        fore1Left.addChild("foreballs_left_30", ModelPartBuilder.create().uv(639, 105).cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(16.0F, 0.0F, -24.0F));
        fore1Left.addChild("foreiriss_left_30", ModelPartBuilder.create().uv(415, 71).cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(16.0F, 0.0F, -24.0F));
        fore1Left.addChild("forelids_left_30", ModelPartBuilder.create().uv(66, 203).cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(16.0F, 0.0F, -29.0F));
        fore1Right.addChild("foreballs_right_30", ModelPartBuilder.create().uv(639, 105).mirrored().cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(-16.0F, 0.0F, -24.0F));
        fore1Right.addChild("foreiriss_right_30", ModelPartBuilder.create().uv(415, 71).mirrored().cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(-16.0F, 0.0F, -24.0F));
        fore1Right.addChild("forelids_right_30", ModelPartBuilder.create().uv(66, 203).mirrored().cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(-16.0F, 0.0F, -29.0F));
        ModelPartData fore2Left = fore1Left.addChild("fore2_left", ModelPartBuilder.create().uv(0, 0).cuboid(0.0F, 0.0F, -50.0F, 38.0F, 0.0F, 127.0F, Flat.Y), ModelTransform.pivot(40.0F, 0.0F, 0.0F));
        ModelPartData fore2Right = fore1Right.addChild("fore2_right", ModelPartBuilder.create().uv(0, 0).mirrored().cuboid(-38.0F, 0.0F, -50.0F, 38.0F, 0.0F, 127.0F, Flat.Y), ModelTransform.pivot(-40.0F, 0.0F, 0.0F));
        fore2Left.addChild("forerib20_left", ModelPartBuilder.create().uv(887, 13).cuboid(0.0F, -2.5F, 0.0F, 20.0F, 5.0F, 4.0F, new Dilation(0.08F)), ModelTransform.of(0.0F, 0.0F, -41.1595F, 0.0F, 0.2198F, 0.0F));
        fore2Right.addChild("forerib20_right", ModelPartBuilder.create().uv(887, 13).mirrored().cuboid(-20.0F, -2.5F, 0.0F, 20.0F, 5.0F, 4.0F, new Dilation(0.08F)), ModelTransform.of(0.0F, 0.0F, -41.1595F, 0.0F, -0.2198F, 0.0F));
        fore2Left.addChild("forerib21_left", ModelPartBuilder.create().uv(0, 324).cuboid(0.0F, -2.5F, 0.0F, 20.0F, 5.0F, 4.0F), ModelTransform.of(19.0F, 0.0F, -45.4038F, 0.0F, 0.0802F, 0.0F));
        fore2Right.addChild("forerib21_right", ModelPartBuilder.create().uv(0, 324).mirrored().cuboid(-20.0F, -2.5F, 0.0F, 20.0F, 5.0F, 4.0F), ModelTransform.of(-19.0F, 0.0F, -45.4038F, 0.0F, -0.0802F, 0.0F));
        fore2Left.addChild("forevein20_left", ModelPartBuilder.create().uv(838, 35).cuboid(0.0F, -1.0F, -1.0F, 40.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, -2.4263F, 0.0F, 0.2544F, 0.0F));
        fore2Right.addChild("forevein20_right", ModelPartBuilder.create().uv(838, 35).mirrored().cuboid(-40.0F, -1.0F, -1.0F, 40.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, -2.4263F, 0.0F, -0.2544F, 0.0F));
        fore2Left.addChild("forevein21_left", ModelPartBuilder.create().uv(564, 131).cuboid(0.0F, -1.0F, -1.0F, 39.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 28.9775F, 0.0F, 0.1307F, 0.0F));
        fore2Right.addChild("forevein21_right", ModelPartBuilder.create().uv(564, 131).mirrored().cuboid(-39.0F, -1.0F, -1.0F, 39.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 28.9775F, 0.0F, -0.1307F, 0.0F));
        fore2Left.addChild("forevein22_left", ModelPartBuilder.create().uv(490, 157).cuboid(0.0F, -1.0F, -1.0F, 39.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 53.6519F, 0.0F, 0.0048F, 0.0F));
        fore2Right.addChild("forevein22_right", ModelPartBuilder.create().uv(490, 157).mirrored().cuboid(-39.0F, -1.0F, -1.0F, 39.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 53.6519F, 0.0F, -0.0048F, 0.0F));
        fore2Left.addChild("foreballx_left_0", ModelPartBuilder.create().uv(315, 99).cuboid(-13.0F, -1.0F, -13.0F, 26.0F, 2.0F, 26.0F), ModelTransform.pivot(19.0F, 0.0F, 8.0F));
        fore2Left.addChild("foreirisx_left_0", ModelPartBuilder.create().uv(128, 252).cuboid(-7.0F, -1.5F, -7.0F, 14.0F, 3.0F, 14.0F), ModelTransform.pivot(19.0F, 0.0F, 8.0F));
        fore2Left.addChild("forelidx_left_0", ModelPartBuilder.create().uv(553, 0).cuboid(-14.0F, -2.0F, 0.0F, 28.0F, 4.0F, 28.0F), ModelTransform.pivot(19.0F, 0.0F, -6.0F));
        fore2Right.addChild("foreballx_right_0", ModelPartBuilder.create().uv(315, 99).mirrored().cuboid(-13.0F, -1.0F, -13.0F, 26.0F, 2.0F, 26.0F), ModelTransform.pivot(-19.0F, 0.0F, 8.0F));
        fore2Right.addChild("foreirisx_right_0", ModelPartBuilder.create().uv(128, 252).mirrored().cuboid(-7.0F, -1.5F, -7.0F, 14.0F, 3.0F, 14.0F), ModelTransform.pivot(-19.0F, 0.0F, 8.0F));
        fore2Right.addChild("forelidx_right_0", ModelPartBuilder.create().uv(553, 0).mirrored().cuboid(-14.0F, -2.0F, 0.0F, 28.0F, 4.0F, 28.0F), ModelTransform.pivot(-19.0F, 0.0F, -6.0F));
        fore2Left.addChild("foreballm_left_8", ModelPartBuilder.create().uv(725, 55).cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F), ModelTransform.pivot(23.0F, 0.0F, 38.0F));
        fore2Left.addChild("foreirism_left_8", ModelPartBuilder.create().uv(415, 20).cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(23.0F, 0.0F, 38.0F));
        fore2Left.addChild("forelidm_left_8", ModelPartBuilder.create().uv(683, 55).cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(23.0F, 0.0F, 31.0F));
        fore2Right.addChild("foreballm_right_8", ModelPartBuilder.create().uv(725, 55).mirrored().cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F), ModelTransform.pivot(-23.0F, 0.0F, 38.0F));
        fore2Right.addChild("foreirism_right_8", ModelPartBuilder.create().uv(415, 20).mirrored().cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(-23.0F, 0.0F, 38.0F));
        fore2Right.addChild("forelidm_right_8", ModelPartBuilder.create().uv(683, 55).mirrored().cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(-23.0F, 0.0F, 31.0F));
        fore2Left.addChild("foreballm_left_11", ModelPartBuilder.create().uv(725, 55).cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F, new Dilation(0.08F)), ModelTransform.pivot(7.0F, 0.0F, 57.0F));
        fore2Left.addChild("foreirism_left_11", ModelPartBuilder.create().uv(415, 20).cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(7.0F, 0.0F, 57.0F));
        fore2Left.addChild("forelidm_left_11", ModelPartBuilder.create().uv(683, 55).cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(7.0F, 0.0F, 50.0F));
        fore2Right.addChild("foreballm_right_11", ModelPartBuilder.create().uv(725, 55).mirrored().cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F, new Dilation(0.08F)), ModelTransform.pivot(-7.0F, 0.0F, 57.0F));
        fore2Right.addChild("foreirism_right_11", ModelPartBuilder.create().uv(415, 20).mirrored().cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(-7.0F, 0.0F, 57.0F));
        fore2Right.addChild("forelidm_right_11", ModelPartBuilder.create().uv(683, 55).mirrored().cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(-7.0F, 0.0F, 50.0F));
        fore2Left.addChild("foreballm_left_14", ModelPartBuilder.create().uv(725, 55).cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F), ModelTransform.pivot(27.0F, 0.0F, -21.0F));
        fore2Left.addChild("foreirism_left_14", ModelPartBuilder.create().uv(415, 20).cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(27.0F, 0.0F, -21.0F));
        fore2Left.addChild("forelidm_left_14", ModelPartBuilder.create().uv(683, 55).cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(27.0F, 0.0F, -28.0F));
        fore2Right.addChild("foreballm_right_14", ModelPartBuilder.create().uv(725, 55).mirrored().cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F), ModelTransform.pivot(-27.0F, 0.0F, -21.0F));
        fore2Right.addChild("foreirism_right_14", ModelPartBuilder.create().uv(415, 20).mirrored().cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(-27.0F, 0.0F, -21.0F));
        fore2Right.addChild("forelidm_right_14", ModelPartBuilder.create().uv(683, 55).mirrored().cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(-27.0F, 0.0F, -28.0F));
        fore2Left.addChild("foreballm_left_15", ModelPartBuilder.create().uv(725, 55).cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F, new Dilation(0.08F)), ModelTransform.pivot(27.0F, 0.0F, 60.0F));
        fore2Left.addChild("foreirism_left_15", ModelPartBuilder.create().uv(415, 20).cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(27.0F, 0.0F, 60.0F));
        fore2Left.addChild("forelidm_left_15", ModelPartBuilder.create().uv(683, 55).cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(27.0F, 0.0F, 53.0F));
        fore2Right.addChild("foreballm_right_15", ModelPartBuilder.create().uv(725, 55).mirrored().cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F, new Dilation(0.08F)), ModelTransform.pivot(-27.0F, 0.0F, 60.0F));
        fore2Right.addChild("foreirism_right_15", ModelPartBuilder.create().uv(415, 20).mirrored().cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(-27.0F, 0.0F, 60.0F));
        fore2Right.addChild("forelidm_right_15", ModelPartBuilder.create().uv(683, 55).mirrored().cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(-27.0F, 0.0F, 53.0F));
        fore2Left.addChild("foreballs_left_19", ModelPartBuilder.create().uv(639, 105).cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(6.0F, 0.0F, -27.0F));
        fore2Left.addChild("foreiriss_left_19", ModelPartBuilder.create().uv(415, 71).cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(6.0F, 0.0F, -27.0F));
        fore2Left.addChild("forelids_left_19", ModelPartBuilder.create().uv(66, 203).cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(6.0F, 0.0F, -32.0F));
        fore2Right.addChild("foreballs_right_19", ModelPartBuilder.create().uv(639, 105).mirrored().cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(-6.0F, 0.0F, -27.0F));
        fore2Right.addChild("foreiriss_right_19", ModelPartBuilder.create().uv(415, 71).mirrored().cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(-6.0F, 0.0F, -27.0F));
        fore2Right.addChild("forelids_right_19", ModelPartBuilder.create().uv(66, 203).mirrored().cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(-6.0F, 0.0F, -32.0F));
        fore2Left.addChild("foreballs_left_29", ModelPartBuilder.create().uv(639, 105).cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F, new Dilation(0.08F)), ModelTransform.pivot(7.0F, 0.0F, 29.0F));
        fore2Left.addChild("foreiriss_left_29", ModelPartBuilder.create().uv(415, 71).cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(7.0F, 0.0F, 29.0F));
        fore2Left.addChild("forelids_left_29", ModelPartBuilder.create().uv(66, 203).cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(7.0F, 0.0F, 24.0F));
        fore2Right.addChild("foreballs_right_29", ModelPartBuilder.create().uv(639, 105).mirrored().cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F, new Dilation(0.08F)), ModelTransform.pivot(-7.0F, 0.0F, 29.0F));
        fore2Right.addChild("foreiriss_right_29", ModelPartBuilder.create().uv(415, 71).mirrored().cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(-7.0F, 0.0F, 29.0F));
        fore2Right.addChild("forelids_right_29", ModelPartBuilder.create().uv(66, 203).mirrored().cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(-7.0F, 0.0F, 24.0F));
        ModelPartData fore3Left = fore2Left.addChild("fore3_left", ModelPartBuilder.create().uv(77, 0).cuboid(0.0F, 0.0F, -50.0F, 36.0F, 0.0F, 122.0F, Flat.Y), ModelTransform.pivot(38.0F, 0.0F, 0.0F));
        ModelPartData fore3Right = fore2Right.addChild("fore3_right", ModelPartBuilder.create().uv(77, 0).mirrored().cuboid(-36.0F, 0.0F, -50.0F, 36.0F, 0.0F, 122.0F, Flat.Y), ModelTransform.pivot(-38.0F, 0.0F, 0.0F));
        fore3Left.addChild("forerib30_left", ModelPartBuilder.create().uv(181, 267).cuboid(0.0F, -2.0F, 0.0F, 19.0F, 4.0F, 3.0F, new Dilation(0.08F)), ModelTransform.of(0.0F, 0.0F, -46.9316F, 0.0F, 0.0293F, 0.0F));
        fore3Right.addChild("forerib30_right", ModelPartBuilder.create().uv(181, 267).mirrored().cuboid(-19.0F, -2.0F, 0.0F, 19.0F, 4.0F, 3.0F, new Dilation(0.08F)), ModelTransform.of(0.0F, 0.0F, -46.9316F, 0.0F, -0.0293F, 0.0F));
        fore3Left.addChild("forerib31_left", ModelPartBuilder.create().uv(679, 93).cuboid(0.0F, -2.0F, 0.0F, 19.0F, 4.0F, 3.0F), ModelTransform.of(18.0F, 0.0F, -47.4598F, 0.0F, -0.0051F, 0.0F));
        fore3Right.addChild("forerib31_right", ModelPartBuilder.create().uv(679, 93).mirrored().cuboid(-19.0F, -2.0F, 0.0F, 19.0F, 4.0F, 3.0F), ModelTransform.of(-18.0F, 0.0F, -47.4598F, 0.0F, 0.0051F, 0.0F));
        fore3Left.addChild("foreballl_left_2", ModelPartBuilder.create().uv(550, 93).cuboid(-8.5F, -1.0F, -8.5F, 17.0F, 2.0F, 17.0F), ModelTransform.pivot(24.5F, 0.0F, -0.5F));
        fore3Left.addChild("foreirisl_left_2", ModelPartBuilder.create().uv(357, 194).cuboid(-5.0F, -1.5F, -5.0F, 10.0F, 3.0F, 10.0F), ModelTransform.pivot(24.5F, 0.0F, -0.5F));
        fore3Left.addChild("forelidl_left_2", ModelPartBuilder.create().uv(493, 93).cuboid(-9.5F, -2.0F, 0.0F, 19.0F, 4.0F, 19.0F), ModelTransform.pivot(24.5F, 0.0F, -10.0F));
        fore3Right.addChild("foreballl_right_2", ModelPartBuilder.create().uv(550, 93).mirrored().cuboid(-8.5F, -1.0F, -8.5F, 17.0F, 2.0F, 17.0F), ModelTransform.pivot(-24.5F, 0.0F, -0.5F));
        fore3Right.addChild("foreirisl_right_2", ModelPartBuilder.create().uv(357, 194).mirrored().cuboid(-5.0F, -1.5F, -5.0F, 10.0F, 3.0F, 10.0F), ModelTransform.pivot(-24.5F, 0.0F, -0.5F));
        fore3Right.addChild("forelidl_right_2", ModelPartBuilder.create().uv(493, 93).mirrored().cuboid(-9.5F, -2.0F, 0.0F, 19.0F, 4.0F, 19.0F), ModelTransform.pivot(-24.5F, 0.0F, -10.0F));
        fore3Left.addChild("foreballm_left_7", ModelPartBuilder.create().uv(725, 55).cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F), ModelTransform.pivot(8.0F, 0.0F, 33.0F));
        fore3Left.addChild("foreirism_left_7", ModelPartBuilder.create().uv(415, 20).cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(8.0F, 0.0F, 33.0F));
        fore3Left.addChild("forelidm_left_7", ModelPartBuilder.create().uv(683, 55).cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(8.0F, 0.0F, 26.0F));
        fore3Right.addChild("foreballm_right_7", ModelPartBuilder.create().uv(725, 55).mirrored().cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F), ModelTransform.pivot(-8.0F, 0.0F, 33.0F));
        fore3Right.addChild("foreirism_right_7", ModelPartBuilder.create().uv(415, 20).mirrored().cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(-8.0F, 0.0F, 33.0F));
        fore3Right.addChild("forelidm_right_7", ModelPartBuilder.create().uv(683, 55).mirrored().cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(-8.0F, 0.0F, 26.0F));
        fore3Left.addChild("foreballm_left_13", ModelPartBuilder.create().uv(725, 55).cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F), ModelTransform.pivot(29.0F, 0.0F, 28.0F));
        fore3Left.addChild("foreirism_left_13", ModelPartBuilder.create().uv(415, 20).cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(29.0F, 0.0F, 28.0F));
        fore3Left.addChild("forelidm_left_13", ModelPartBuilder.create().uv(683, 55).cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(29.0F, 0.0F, 21.0F));
        fore3Right.addChild("foreballm_right_13", ModelPartBuilder.create().uv(725, 55).mirrored().cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F), ModelTransform.pivot(-29.0F, 0.0F, 28.0F));
        fore3Right.addChild("foreirism_right_13", ModelPartBuilder.create().uv(415, 20).mirrored().cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(-29.0F, 0.0F, 28.0F));
        fore3Right.addChild("forelidm_right_13", ModelPartBuilder.create().uv(683, 55).mirrored().cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(-29.0F, 0.0F, 21.0F));
        fore3Left.addChild("foreballs_left_16", ModelPartBuilder.create().uv(639, 105).cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(31.0F, 0.0F, -25.0F));
        fore3Left.addChild("foreiriss_left_16", ModelPartBuilder.create().uv(415, 71).cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(31.0F, 0.0F, -25.0F));
        fore3Left.addChild("forelids_left_16", ModelPartBuilder.create().uv(66, 203).cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(31.0F, 0.0F, -30.0F));
        fore3Right.addChild("foreballs_right_16", ModelPartBuilder.create().uv(639, 105).mirrored().cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(-31.0F, 0.0F, -25.0F));
        fore3Right.addChild("foreiriss_right_16", ModelPartBuilder.create().uv(415, 71).mirrored().cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(-31.0F, 0.0F, -25.0F));
        fore3Right.addChild("forelids_right_16", ModelPartBuilder.create().uv(66, 203).mirrored().cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(-31.0F, 0.0F, -30.0F));
        fore3Left.addChild("foreballs_left_18", ModelPartBuilder.create().uv(639, 105).cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(10.0F, 0.0F, -30.0F));
        fore3Left.addChild("foreiriss_left_18", ModelPartBuilder.create().uv(415, 71).cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(10.0F, 0.0F, -30.0F));
        fore3Left.addChild("forelids_left_18", ModelPartBuilder.create().uv(66, 203).cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(10.0F, 0.0F, -35.0F));
        fore3Right.addChild("foreballs_right_18", ModelPartBuilder.create().uv(639, 105).mirrored().cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(-10.0F, 0.0F, -30.0F));
        fore3Right.addChild("foreiriss_right_18", ModelPartBuilder.create().uv(415, 71).mirrored().cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(-10.0F, 0.0F, -30.0F));
        fore3Right.addChild("forelids_right_18", ModelPartBuilder.create().uv(66, 203).mirrored().cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(-10.0F, 0.0F, -35.0F));
        fore3Left.addChild("foreballs_left_21", ModelPartBuilder.create().uv(639, 105).cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(11.0F, 0.0F, 53.0F));
        fore3Left.addChild("foreiriss_left_21", ModelPartBuilder.create().uv(415, 71).cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(11.0F, 0.0F, 53.0F));
        fore3Left.addChild("forelids_left_21", ModelPartBuilder.create().uv(66, 203).cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(11.0F, 0.0F, 48.0F));
        fore3Right.addChild("foreballs_right_21", ModelPartBuilder.create().uv(639, 105).mirrored().cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(-11.0F, 0.0F, 53.0F));
        fore3Right.addChild("foreiriss_right_21", ModelPartBuilder.create().uv(415, 71).mirrored().cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(-11.0F, 0.0F, 53.0F));
        fore3Right.addChild("forelids_right_21", ModelPartBuilder.create().uv(66, 203).mirrored().cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(-11.0F, 0.0F, 48.0F));
        fore3Left.addChild("foreballs_left_22", ModelPartBuilder.create().uv(639, 105).cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(7.0F, 0.0F, 13.0F));
        fore3Left.addChild("foreiriss_left_22", ModelPartBuilder.create().uv(415, 71).cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(7.0F, 0.0F, 13.0F));
        fore3Left.addChild("forelids_left_22", ModelPartBuilder.create().uv(66, 203).cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(7.0F, 0.0F, 8.0F));
        fore3Right.addChild("foreballs_right_22", ModelPartBuilder.create().uv(639, 105).mirrored().cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(-7.0F, 0.0F, 13.0F));
        fore3Right.addChild("foreiriss_right_22", ModelPartBuilder.create().uv(415, 71).mirrored().cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(-7.0F, 0.0F, 13.0F));
        fore3Right.addChild("forelids_right_22", ModelPartBuilder.create().uv(66, 203).mirrored().cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(-7.0F, 0.0F, 8.0F));
        fore3Left.addChild("foreballs_left_24", ModelPartBuilder.create().uv(639, 105).cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(5.0F, 0.0F, -9.0F));
        fore3Left.addChild("foreiriss_left_24", ModelPartBuilder.create().uv(415, 71).cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(5.0F, 0.0F, -9.0F));
        fore3Left.addChild("forelids_left_24", ModelPartBuilder.create().uv(66, 203).cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(5.0F, 0.0F, -14.0F));
        fore3Right.addChild("foreballs_right_24", ModelPartBuilder.create().uv(639, 105).mirrored().cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(-5.0F, 0.0F, -9.0F));
        fore3Right.addChild("foreiriss_right_24", ModelPartBuilder.create().uv(415, 71).mirrored().cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(-5.0F, 0.0F, -9.0F));
        fore3Right.addChild("forelids_right_24", ModelPartBuilder.create().uv(66, 203).mirrored().cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(-5.0F, 0.0F, -14.0F));
        ModelPartData fore4Left = fore3Left.addChild("fore4_left", ModelPartBuilder.create().uv(284, 0).cuboid(0.0F, 0.0F, -50.0F, 34.0F, 0.0F, 97.0F, Flat.Y), ModelTransform.pivot(36.0F, 0.0F, 0.0F));
        ModelPartData fore4Right = fore3Right.addChild("fore4_right", ModelPartBuilder.create().uv(284, 0).mirrored().cuboid(-34.0F, 0.0F, -50.0F, 34.0F, 0.0F, 97.0F, Flat.Y), ModelTransform.pivot(-36.0F, 0.0F, 0.0F));
        fore4Left.addChild("forerib40_left", ModelPartBuilder.create().uv(891, 22).cuboid(0.0F, -1.5F, 0.0F, 18.0F, 3.0F, 2.0F, new Dilation(0.08F)), ModelTransform.of(0.0F, 0.0F, -47.3672F, 0.0F, -0.2661F, 0.0F));
        fore4Right.addChild("forerib40_right", ModelPartBuilder.create().uv(891, 22).mirrored().cuboid(-18.0F, -1.5F, 0.0F, 18.0F, 3.0F, 2.0F, new Dilation(0.08F)), ModelTransform.of(0.0F, 0.0F, -47.3672F, 0.0F, 0.2661F, 0.0F));
        fore4Left.addChild("forerib41_left", ModelPartBuilder.create().uv(199, 122).cuboid(0.0F, -1.5F, 0.0F, 24.0F, 3.0F, 2.0F), ModelTransform.of(17.0F, 0.0F, -42.7328F, 0.0F, -0.7592F, 0.0F));
        fore4Right.addChild("forerib41_right", ModelPartBuilder.create().uv(199, 122).mirrored().cuboid(-24.0F, -1.5F, 0.0F, 24.0F, 3.0F, 2.0F), ModelTransform.of(-17.0F, 0.0F, -42.7328F, 0.0F, 0.7592F, 0.0F));
        fore4Left.addChild("foreballl_left_3", ModelPartBuilder.create().uv(550, 93).cuboid(-8.5F, -1.0F, -8.5F, 17.0F, 2.0F, 17.0F), ModelTransform.pivot(16.5F, 0.0F, -13.5F));
        fore4Left.addChild("foreirisl_left_3", ModelPartBuilder.create().uv(357, 194).cuboid(-5.0F, -1.5F, -5.0F, 10.0F, 3.0F, 10.0F), ModelTransform.pivot(16.5F, 0.0F, -13.5F));
        fore4Left.addChild("forelidl_left_3", ModelPartBuilder.create().uv(493, 93).cuboid(-9.5F, -2.0F, 0.0F, 19.0F, 4.0F, 19.0F), ModelTransform.pivot(16.5F, 0.0F, -23.0F));
        fore4Right.addChild("foreballl_right_3", ModelPartBuilder.create().uv(550, 93).mirrored().cuboid(-8.5F, -1.0F, -8.5F, 17.0F, 2.0F, 17.0F), ModelTransform.pivot(-16.5F, 0.0F, -13.5F));
        fore4Right.addChild("foreirisl_right_3", ModelPartBuilder.create().uv(357, 194).mirrored().cuboid(-5.0F, -1.5F, -5.0F, 10.0F, 3.0F, 10.0F), ModelTransform.pivot(-16.5F, 0.0F, -13.5F));
        fore4Right.addChild("forelidl_right_3", ModelPartBuilder.create().uv(493, 93).mirrored().cuboid(-9.5F, -2.0F, 0.0F, 19.0F, 4.0F, 19.0F), ModelTransform.pivot(-16.5F, 0.0F, -23.0F));
        fore4Left.addChild("foreballm_left_9", ModelPartBuilder.create().uv(725, 55).cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F), ModelTransform.pivot(9.0F, 0.0F, 16.0F));
        fore4Left.addChild("foreirism_left_9", ModelPartBuilder.create().uv(415, 20).cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(9.0F, 0.0F, 16.0F));
        fore4Left.addChild("forelidm_left_9", ModelPartBuilder.create().uv(683, 55).cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(9.0F, 0.0F, 9.0F));
        fore4Right.addChild("foreballm_right_9", ModelPartBuilder.create().uv(725, 55).mirrored().cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F), ModelTransform.pivot(-9.0F, 0.0F, 16.0F));
        fore4Right.addChild("foreirism_right_9", ModelPartBuilder.create().uv(415, 20).mirrored().cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(-9.0F, 0.0F, 16.0F));
        fore4Right.addChild("forelidm_right_9", ModelPartBuilder.create().uv(683, 55).mirrored().cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(-9.0F, 0.0F, 9.0F));
        fore4Left.addChild("foreballs_left_28", ModelPartBuilder.create().uv(639, 105).cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(7.0F, 0.0F, -36.0F));
        fore4Left.addChild("foreiriss_left_28", ModelPartBuilder.create().uv(415, 71).cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(7.0F, 0.0F, -36.0F));
        fore4Left.addChild("forelids_left_28", ModelPartBuilder.create().uv(66, 203).cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(7.0F, 0.0F, -41.0F));
        fore4Right.addChild("foreballs_right_28", ModelPartBuilder.create().uv(639, 105).mirrored().cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(-7.0F, 0.0F, -36.0F));
        fore4Right.addChild("foreiriss_right_28", ModelPartBuilder.create().uv(415, 71).mirrored().cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(-7.0F, 0.0F, -36.0F));
        fore4Right.addChild("forelids_right_28", ModelPartBuilder.create().uv(66, 203).mirrored().cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(-7.0F, 0.0F, -41.0F));
        ModelPartData hind0Left = thorax.addChild("hind0_left", ModelPartBuilder.create().uv(113, 0).cuboid(0.0F, 0.0F, -7.0F, 36.0F, 0.0F, 122.0F, Flat.Y), ModelTransform.pivot(13.0F, -7.0F, 5.0F));
        ModelPartData hind0Right = thorax.addChild("hind0_right", ModelPartBuilder.create().uv(113, 0).mirrored().cuboid(-36.0F, 0.0F, -7.0F, 36.0F, 0.0F, 122.0F, Flat.Y), ModelTransform.pivot(-13.0F, -7.0F, 5.0F));
        hind0Left.addChild("hindrib00_left", ModelPartBuilder.create().uv(923, 0).cuboid(-3.0F, -2.5F, 0.0F, 22.0F, 5.0F, 4.0F, new Dilation(0.08F)), ModelTransform.of(0.0F, 0.0F, -4.6F, 0.0F, -0.1879F, 0.0F));
        hind0Right.addChild("hindrib00_right", ModelPartBuilder.create().uv(923, 0).mirrored().cuboid(-19.0F, -2.5F, 0.0F, 22.0F, 5.0F, 4.0F, new Dilation(0.08F)), ModelTransform.of(0.0F, 0.0F, -4.6F, 0.0F, 0.1879F, 0.0F));
        hind0Left.addChild("hindrib01_left", ModelPartBuilder.create().uv(723, 73).cuboid(0.0F, -2.5F, 0.0F, 19.0F, 5.0F, 4.0F), ModelTransform.of(18.0F, 0.0F, -1.1782F, 0.0F, -0.2F, 0.0F));
        hind0Right.addChild("hindrib01_right", ModelPartBuilder.create().uv(723, 73).mirrored().cuboid(-19.0F, -2.5F, 0.0F, 19.0F, 5.0F, 4.0F), ModelTransform.of(-18.0F, 0.0F, -1.1782F, 0.0F, 0.2F, 0.0F));
        hind0Left.addChild("hindvein00_left", ModelPartBuilder.create().uv(739, 69).cuboid(0.0F, -1.0F, -1.0F, 41.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 17.08F, 0.0F, -0.4704F, 0.0F));
        hind0Right.addChild("hindvein00_right", ModelPartBuilder.create().uv(739, 69).mirrored().cuboid(-41.0F, -1.0F, -1.0F, 41.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 17.08F, 0.0F, 0.4704F, 0.0F));
        hind0Left.addChild("hindvein01_left", ModelPartBuilder.create().uv(450, 165).cuboid(0.0F, -1.0F, -1.0F, 51.0F, 2.0F, 2.0F, new Dilation(0.16F)), ModelTransform.of(0.0F, 0.0F, 34.44F, 0.0F, -0.7772F, 0.0F));
        hind0Right.addChild("hindvein01_right", ModelPartBuilder.create().uv(450, 165).mirrored().cuboid(-51.0F, -1.0F, -1.0F, 51.0F, 2.0F, 2.0F, new Dilation(0.16F)), ModelTransform.of(0.0F, 0.0F, 34.44F, 0.0F, 0.7772F, 0.0F));
        hind0Left.addChild("hindvein02_left", ModelPartBuilder.create().uv(453, 161).cuboid(0.0F, -1.0F, -1.0F, 62.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 48.08F, 0.0F, -0.9447F, 0.0F));
        hind0Right.addChild("hindvein02_right", ModelPartBuilder.create().uv(453, 161).mirrored().cuboid(-62.0F, -1.0F, -1.0F, 62.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 48.08F, 0.0F, 0.9447F, 0.0F));
        hind0Left.addChild("hindballl_left_3", ModelPartBuilder.create().uv(277, 190).cuboid(-8.5F, -1.0F, -8.5F, 17.0F, 2.0F, 17.0F, new Dilation(0.24F)), ModelTransform.pivot(23.5F, 0.0F, 44.5F));
        hind0Left.addChild("hindirisl_left_3", ModelPartBuilder.create().uv(309, 211).cuboid(-5.0F, -1.5F, -5.0F, 10.0F, 3.0F, 10.0F), ModelTransform.pivot(23.5F, 0.0F, 44.5F));
        hind0Left.addChild("hindlidl_left_3", ModelPartBuilder.create().uv(377, 142).cuboid(-9.5F, -2.0F, 0.0F, 19.0F, 4.0F, 19.0F), ModelTransform.pivot(23.5F, 0.0F, 35.0F));
        hind0Right.addChild("hindballl_right_3", ModelPartBuilder.create().uv(277, 190).mirrored().cuboid(-8.5F, -1.0F, -8.5F, 17.0F, 2.0F, 17.0F, new Dilation(0.24F)), ModelTransform.pivot(-23.5F, 0.0F, 44.5F));
        hind0Right.addChild("hindirisl_right_3", ModelPartBuilder.create().uv(309, 211).mirrored().cuboid(-5.0F, -1.5F, -5.0F, 10.0F, 3.0F, 10.0F), ModelTransform.pivot(-23.5F, 0.0F, 44.5F));
        hind0Right.addChild("hindlidl_right_3", ModelPartBuilder.create().uv(377, 142).mirrored().cuboid(-9.5F, -2.0F, 0.0F, 19.0F, 4.0F, 19.0F), ModelTransform.pivot(-23.5F, 0.0F, 35.0F));
        hind0Left.addChild("hindballm_left_5", ModelPartBuilder.create().uv(476, 143).cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F, new Dilation(0.08F)), ModelTransform.pivot(23.0F, 0.0F, 72.0F));
        hind0Left.addChild("hindirism_left_5", ModelPartBuilder.create().uv(499, 69).cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(23.0F, 0.0F, 72.0F));
        hind0Left.addChild("hindlidm_left_5", ModelPartBuilder.create().uv(434, 143).cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(23.0F, 0.0F, 65.0F));
        hind0Right.addChild("hindballm_right_5", ModelPartBuilder.create().uv(476, 143).mirrored().cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F, new Dilation(0.08F)), ModelTransform.pivot(-23.0F, 0.0F, 72.0F));
        hind0Right.addChild("hindirism_right_5", ModelPartBuilder.create().uv(499, 69).mirrored().cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(-23.0F, 0.0F, 72.0F));
        hind0Right.addChild("hindlidm_right_5", ModelPartBuilder.create().uv(434, 143).mirrored().cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(-23.0F, 0.0F, 65.0F));
        hind0Left.addChild("hindballs_left_11", ModelPartBuilder.create().uv(339, 211).cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(26.0F, 0.0F, 21.0F));
        hind0Left.addChild("hindiriss_left_11", ModelPartBuilder.create().uv(393, 97).cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(26.0F, 0.0F, 21.0F));
        hind0Left.addChild("hindlids_left_11", ModelPartBuilder.create().uv(394, 178).cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(26.0F, 0.0F, 16.0F));
        hind0Right.addChild("hindballs_right_11", ModelPartBuilder.create().uv(339, 211).mirrored().cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(-26.0F, 0.0F, 21.0F));
        hind0Right.addChild("hindiriss_right_11", ModelPartBuilder.create().uv(393, 97).mirrored().cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(-26.0F, 0.0F, 21.0F));
        hind0Right.addChild("hindlids_right_11", ModelPartBuilder.create().uv(394, 178).mirrored().cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(-26.0F, 0.0F, 16.0F));
        ModelPartData hind1Left = hind0Left.addChild("hind1_left", ModelPartBuilder.create().uv(38, 0).cuboid(0.0F, 0.0F, 0.0F, 34.0F, 0.0F, 127.0F, Flat.Y), ModelTransform.pivot(36.0F, 0.0F, 0.0F));
        ModelPartData hind1Right = hind0Right.addChild("hind1_right", ModelPartBuilder.create().uv(38, 0).mirrored().cuboid(-34.0F, 0.0F, 0.0F, 34.0F, 0.0F, 127.0F, Flat.Y), ModelTransform.pivot(-36.0F, 0.0F, 0.0F));
        hind1Left.addChild("hindrib10_left", ModelPartBuilder.create().uv(309, 224).cuboid(0.0F, -2.0F, 0.0F, 18.0F, 4.0F, 3.0F, new Dilation(0.08F)), ModelTransform.of(0.0F, 0.0F, 2.4704F, 0.0F, -0.2394F, 0.0F));
        hind1Right.addChild("hindrib10_right", ModelPartBuilder.create().uv(309, 224).mirrored().cuboid(-18.0F, -2.0F, 0.0F, 18.0F, 4.0F, 3.0F, new Dilation(0.08F)), ModelTransform.of(0.0F, 0.0F, 2.4704F, 0.0F, 0.2394F, 0.0F));
        hind1Left.addChild("hindrib11_left", ModelPartBuilder.create().uv(564, 135).cuboid(0.0F, -2.0F, 0.0F, 18.0F, 4.0F, 3.0F), ModelTransform.of(17.0F, 0.0F, 6.6201F, 0.0F, -0.2875F, 0.0F));
        hind1Right.addChild("hindrib11_right", ModelPartBuilder.create().uv(564, 135).mirrored().cuboid(-18.0F, -2.0F, 0.0F, 18.0F, 4.0F, 3.0F), ModelTransform.of(-17.0F, 0.0F, 6.6201F, 0.0F, 0.2875F, 0.0F));
        hind1Left.addChild("hindvein10_left", ModelPartBuilder.create().uv(76, 305).cuboid(0.0F, -1.0F, -1.0F, 35.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 39.6948F, 0.0F, -0.1538F, 0.0F));
        hind1Right.addChild("hindvein10_right", ModelPartBuilder.create().uv(76, 305).mirrored().cuboid(-35.0F, -1.0F, -1.0F, 35.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 39.6948F, 0.0F, 0.1538F, 0.0F));
        hind1Left.addChild("hindvein11_left", ModelPartBuilder.create().uv(219, 253).cuboid(0.0F, -1.0F, -1.0F, 36.0F, 2.0F, 2.0F, new Dilation(0.08F)), ModelTransform.of(0.0F, 0.0F, 69.8561F, 0.0F, -0.2863F, 0.0F));
        hind1Right.addChild("hindvein11_right", ModelPartBuilder.create().uv(219, 253).mirrored().cuboid(-36.0F, -1.0F, -1.0F, 36.0F, 2.0F, 2.0F, new Dilation(0.08F)), ModelTransform.of(0.0F, 0.0F, 69.8561F, 0.0F, 0.2863F, 0.0F));
        hind1Left.addChild("hindvein12_left", ModelPartBuilder.create().uv(456, 169).cuboid(0.0F, -1.0F, -1.0F, 38.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 93.5543F, 0.0F, -0.4072F, 0.0F));
        hind1Right.addChild("hindvein12_right", ModelPartBuilder.create().uv(456, 169).mirrored().cuboid(-38.0F, -1.0F, -1.0F, 38.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 93.5543F, 0.0F, 0.4072F, 0.0F));
        hind1Left.addChild("hindballx_left_0", ModelPartBuilder.create().uv(527, 32).cuboid(-13.0F, -1.0F, -13.0F, 26.0F, 2.0F, 26.0F, new Dilation(0.16F)), ModelTransform.pivot(17.0F, 0.0F, 62.0F));
        hind1Left.addChild("hindirisx_left_0", ModelPartBuilder.create().uv(761, 35).cuboid(-7.0F, -1.5F, -7.0F, 14.0F, 3.0F, 14.0F), ModelTransform.pivot(17.0F, 0.0F, 62.0F));
        hind1Left.addChild("hindlidx_left_0", ModelPartBuilder.create().uv(415, 51).cuboid(-14.0F, -2.0F, 0.0F, 28.0F, 4.0F, 28.0F), ModelTransform.pivot(17.0F, 0.0F, 48.0F));
        hind1Right.addChild("hindballx_right_0", ModelPartBuilder.create().uv(527, 32).mirrored().cuboid(-13.0F, -1.0F, -13.0F, 26.0F, 2.0F, 26.0F, new Dilation(0.16F)), ModelTransform.pivot(-17.0F, 0.0F, 62.0F));
        hind1Right.addChild("hindirisx_right_0", ModelPartBuilder.create().uv(761, 35).mirrored().cuboid(-7.0F, -1.5F, -7.0F, 14.0F, 3.0F, 14.0F), ModelTransform.pivot(-17.0F, 0.0F, 62.0F));
        hind1Right.addChild("hindlidx_right_0", ModelPartBuilder.create().uv(415, 51).mirrored().cuboid(-14.0F, -2.0F, 0.0F, 28.0F, 4.0F, 28.0F), ModelTransform.pivot(-17.0F, 0.0F, 48.0F));
        hind1Left.addChild("hindballm_left_4", ModelPartBuilder.create().uv(476, 143).cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F), ModelTransform.pivot(26.0F, 0.0F, 91.0F));
        hind1Left.addChild("hindirism_left_4", ModelPartBuilder.create().uv(499, 69).cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(26.0F, 0.0F, 91.0F));
        hind1Left.addChild("hindlidm_left_4", ModelPartBuilder.create().uv(434, 143).cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(26.0F, 0.0F, 84.0F));
        hind1Right.addChild("hindballm_right_4", ModelPartBuilder.create().uv(476, 143).mirrored().cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F), ModelTransform.pivot(-26.0F, 0.0F, 91.0F));
        hind1Right.addChild("hindirism_right_4", ModelPartBuilder.create().uv(499, 69).mirrored().cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(-26.0F, 0.0F, 91.0F));
        hind1Right.addChild("hindlidm_right_4", ModelPartBuilder.create().uv(434, 143).mirrored().cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(-26.0F, 0.0F, 84.0F));
        hind1Left.addChild("hindballm_left_7", ModelPartBuilder.create().uv(476, 143).cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F, new Dilation(0.08F)), ModelTransform.pivot(8.0F, 0.0F, 105.0F));
        hind1Left.addChild("hindirism_left_7", ModelPartBuilder.create().uv(499, 69).cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(8.0F, 0.0F, 105.0F));
        hind1Left.addChild("hindlidm_left_7", ModelPartBuilder.create().uv(434, 143).cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(8.0F, 0.0F, 98.0F));
        hind1Right.addChild("hindballm_right_7", ModelPartBuilder.create().uv(476, 143).mirrored().cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F, new Dilation(0.08F)), ModelTransform.pivot(-8.0F, 0.0F, 105.0F));
        hind1Right.addChild("hindirism_right_7", ModelPartBuilder.create().uv(499, 69).mirrored().cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(-8.0F, 0.0F, 105.0F));
        hind1Right.addChild("hindlidm_right_7", ModelPartBuilder.create().uv(434, 143).mirrored().cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(-8.0F, 0.0F, 98.0F));
        hind1Left.addChild("hindballm_left_8", ModelPartBuilder.create().uv(476, 143).cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F), ModelTransform.pivot(7.0F, 0.0F, 86.0F));
        hind1Left.addChild("hindirism_left_8", ModelPartBuilder.create().uv(499, 69).cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(7.0F, 0.0F, 86.0F));
        hind1Left.addChild("hindlidm_left_8", ModelPartBuilder.create().uv(434, 143).cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(7.0F, 0.0F, 79.0F));
        hind1Right.addChild("hindballm_right_8", ModelPartBuilder.create().uv(476, 143).mirrored().cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F), ModelTransform.pivot(-7.0F, 0.0F, 86.0F));
        hind1Right.addChild("hindirism_right_8", ModelPartBuilder.create().uv(499, 69).mirrored().cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(-7.0F, 0.0F, 86.0F));
        hind1Right.addChild("hindlidm_right_8", ModelPartBuilder.create().uv(434, 143).mirrored().cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(-7.0F, 0.0F, 79.0F));
        hind1Left.addChild("hindballm_left_9", ModelPartBuilder.create().uv(476, 143).cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F), ModelTransform.pivot(11.0F, 0.0F, 32.0F));
        hind1Left.addChild("hindirism_left_9", ModelPartBuilder.create().uv(499, 69).cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(11.0F, 0.0F, 32.0F));
        hind1Left.addChild("hindlidm_left_9", ModelPartBuilder.create().uv(434, 143).cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(11.0F, 0.0F, 25.0F));
        hind1Right.addChild("hindballm_right_9", ModelPartBuilder.create().uv(476, 143).mirrored().cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F), ModelTransform.pivot(-11.0F, 0.0F, 32.0F));
        hind1Right.addChild("hindirism_right_9", ModelPartBuilder.create().uv(499, 69).mirrored().cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(-11.0F, 0.0F, 32.0F));
        hind1Right.addChild("hindlidm_right_9", ModelPartBuilder.create().uv(434, 143).mirrored().cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(-11.0F, 0.0F, 25.0F));
        hind1Left.addChild("hindballs_left_14", ModelPartBuilder.create().uv(339, 211).cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(29.0F, 0.0F, 21.0F));
        hind1Left.addChild("hindiriss_left_14", ModelPartBuilder.create().uv(393, 97).cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(29.0F, 0.0F, 21.0F));
        hind1Left.addChild("hindlids_left_14", ModelPartBuilder.create().uv(394, 178).cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(29.0F, 0.0F, 16.0F));
        hind1Right.addChild("hindballs_right_14", ModelPartBuilder.create().uv(339, 211).mirrored().cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(-29.0F, 0.0F, 21.0F));
        hind1Right.addChild("hindiriss_right_14", ModelPartBuilder.create().uv(393, 97).mirrored().cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(-29.0F, 0.0F, 21.0F));
        hind1Right.addChild("hindlids_right_14", ModelPartBuilder.create().uv(394, 178).mirrored().cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(-29.0F, 0.0F, 16.0F));
        hind1Left.addChild("hindballs_left_17", ModelPartBuilder.create().uv(339, 211).cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F, new Dilation(0.08F)), ModelTransform.pivot(26.0F, 0.0F, 110.0F));
        hind1Left.addChild("hindiriss_left_17", ModelPartBuilder.create().uv(393, 97).cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(26.0F, 0.0F, 110.0F));
        hind1Left.addChild("hindlids_left_17", ModelPartBuilder.create().uv(394, 178).cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(26.0F, 0.0F, 105.0F));
        hind1Right.addChild("hindballs_right_17", ModelPartBuilder.create().uv(339, 211).mirrored().cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F, new Dilation(0.08F)), ModelTransform.pivot(-26.0F, 0.0F, 110.0F));
        hind1Right.addChild("hindiriss_right_17", ModelPartBuilder.create().uv(393, 97).mirrored().cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(-26.0F, 0.0F, 110.0F));
        hind1Right.addChild("hindlids_right_17", ModelPartBuilder.create().uv(394, 178).mirrored().cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(-26.0F, 0.0F, 105.0F));
        ModelPartData train0Left = hind1Left.addChild("train0_left", ModelPartBuilder.create().uv(0, 0).cuboid(-9.0F, 0.0F, -8.0F, 18.0F, 0.0F, 36.0F, Flat.Y), ModelTransform.of(18.0F, 0.15F, 114.7378F, 0.0F, -0.1F, 0.0F));
        ModelPartData train0Right = hind1Right.addChild("train0_right", ModelPartBuilder.create().uv(0, 0).mirrored().cuboid(-9.0F, 0.0F, -8.0F, 18.0F, 0.0F, 36.0F, Flat.Y), ModelTransform.of(-18.0F, 0.15F, 114.7378F, 0.0F, 0.1F, 0.0F));
        ModelPartData train1Left = train0Left.addChild("train1_left", ModelPartBuilder.create().uv(44, 0).cuboid(-7.0F, 0.0F, 0.0F, 14.0F, 0.0F, 30.0F, Flat.Y), ModelTransform.of(0.0F, 0.0F, 28.0F, 0.0F, -0.06F, 0.0F));
        ModelPartData train1Right = train0Right.addChild("train1_right", ModelPartBuilder.create().uv(44, 0).mirrored().cuboid(-7.0F, 0.0F, 0.0F, 14.0F, 0.0F, 30.0F, Flat.Y), ModelTransform.of(0.0F, 0.0F, 28.0F, 0.0F, 0.06F, 0.0F));
        ModelPartData train2Left = train1Left.addChild("train2_left", ModelPartBuilder.create().uv(22, 0).cuboid(-10.0F, 0.0F, 0.0F, 20.0F, 0.0F, 32.0F, Flat.Y), ModelTransform.of(0.0F, 0.0F, 30.0F, 0.0F, 0.04F, 0.0F));
        ModelPartData train2Right = train1Right.addChild("train2_right", ModelPartBuilder.create().uv(22, 0).mirrored().cuboid(-10.0F, 0.0F, 0.0F, 20.0F, 0.0F, 32.0F, Flat.Y), ModelTransform.of(0.0F, 0.0F, 30.0F, 0.0F, -0.04F, 0.0F));
        ModelPartData hind2Left = hind1Left.addChild("hind2_left", ModelPartBuilder.create().uv(194, 0).cuboid(0.0F, 0.0F, 9.0F, 30.0F, 0.0F, 117.0F, Flat.Y), ModelTransform.pivot(34.0F, 0.0F, 0.0F));
        ModelPartData hind2Right = hind1Right.addChild("hind2_right", ModelPartBuilder.create().uv(194, 0).mirrored().cuboid(-30.0F, 0.0F, 9.0F, 30.0F, 0.0F, 117.0F, Flat.Y), ModelTransform.pivot(-34.0F, 0.0F, 0.0F));
        hind2Left.addChild("hindrib20_left", ModelPartBuilder.create().uv(845, 39).cuboid(0.0F, -1.5F, 0.0F, 17.0F, 3.0F, 2.0F, new Dilation(0.08F)), ModelTransform.of(0.0F, 0.0F, 11.6474F, 0.0F, -0.3828F, 0.0F));
        hind2Right.addChild("hindrib20_right", ModelPartBuilder.create().uv(845, 39).mirrored().cuboid(-17.0F, -1.5F, 0.0F, 17.0F, 3.0F, 2.0F, new Dilation(0.08F)), ModelTransform.of(0.0F, 0.0F, 11.6474F, 0.0F, 0.3828F, 0.0F));
        hind2Left.addChild("hindrib21_left", ModelPartBuilder.create().uv(817, 48).cuboid(0.0F, -1.5F, 0.0F, 18.0F, 3.0F, 2.0F), ModelTransform.of(15.0F, 0.0F, 17.6869F, 0.0F, -0.5601F, 0.0F));
        hind2Right.addChild("hindrib21_right", ModelPartBuilder.create().uv(817, 48).mirrored().cuboid(-18.0F, -1.5F, 0.0F, 18.0F, 3.0F, 2.0F), ModelTransform.of(-15.0F, 0.0F, 17.6869F, 0.0F, 0.5601F, 0.0F));
        hind2Left.addChild("hindvein20_left", ModelPartBuilder.create().uv(923, 9).cuboid(0.0F, -1.0F, -1.0F, 31.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 49.3272F, 0.0F, -0.0775F, 0.0F));
        hind2Right.addChild("hindvein20_right", ModelPartBuilder.create().uv(923, 9).mirrored().cuboid(-31.0F, -1.0F, -1.0F, 31.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 49.3272F, 0.0F, 0.0775F, 0.0F));
        hind2Left.addChild("hindvein21_left", ModelPartBuilder.create().uv(456, 173).cuboid(0.0F, -1.0F, -1.0F, 31.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 79.8635F, 0.0F, 0.0879F, 0.0F));
        hind2Right.addChild("hindvein21_right", ModelPartBuilder.create().uv(456, 173).mirrored().cuboid(-31.0F, -1.0F, -1.0F, 31.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 79.8635F, 0.0F, -0.0879F, 0.0F));
        hind2Left.addChild("hindvein22_left", ModelPartBuilder.create().uv(0, 333).cuboid(0.0F, -1.0F, -1.0F, 31.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 103.8563F, 0.0F, 0.1932F, 0.0F));
        hind2Right.addChild("hindvein22_right", ModelPartBuilder.create().uv(0, 333).mirrored().cuboid(-31.0F, -1.0F, -1.0F, 31.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 0.0F, 103.8563F, 0.0F, -0.1932F, 0.0F));
        hind2Left.addChild("hindballl_left_1", ModelPartBuilder.create().uv(277, 190).cuboid(-8.5F, -1.0F, -8.5F, 17.0F, 2.0F, 17.0F), ModelTransform.pivot(17.5F, 0.0F, 64.5F));
        hind2Left.addChild("hindirisl_left_1", ModelPartBuilder.create().uv(309, 211).cuboid(-5.0F, -1.5F, -5.0F, 10.0F, 3.0F, 10.0F), ModelTransform.pivot(17.5F, 0.0F, 64.5F));
        hind2Left.addChild("hindlidl_left_1", ModelPartBuilder.create().uv(377, 142).cuboid(-9.5F, -2.0F, 0.0F, 19.0F, 4.0F, 19.0F), ModelTransform.pivot(17.5F, 0.0F, 55.0F));
        hind2Right.addChild("hindballl_right_1", ModelPartBuilder.create().uv(277, 190).mirrored().cuboid(-8.5F, -1.0F, -8.5F, 17.0F, 2.0F, 17.0F), ModelTransform.pivot(-17.5F, 0.0F, 64.5F));
        hind2Right.addChild("hindirisl_right_1", ModelPartBuilder.create().uv(309, 211).mirrored().cuboid(-5.0F, -1.5F, -5.0F, 10.0F, 3.0F, 10.0F), ModelTransform.pivot(-17.5F, 0.0F, 64.5F));
        hind2Right.addChild("hindlidl_right_1", ModelPartBuilder.create().uv(377, 142).mirrored().cuboid(-9.5F, -2.0F, 0.0F, 19.0F, 4.0F, 19.0F), ModelTransform.pivot(-17.5F, 0.0F, 55.0F));
        hind2Left.addChild("hindballm_left_6", ModelPartBuilder.create().uv(476, 143).cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F), ModelTransform.pivot(17.0F, 0.0F, 90.0F));
        hind2Left.addChild("hindirism_left_6", ModelPartBuilder.create().uv(499, 69).cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(17.0F, 0.0F, 90.0F));
        hind2Left.addChild("hindlidm_left_6", ModelPartBuilder.create().uv(434, 143).cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(17.0F, 0.0F, 83.0F));
        hind2Right.addChild("hindballm_right_6", ModelPartBuilder.create().uv(476, 143).mirrored().cuboid(-6.0F, -1.0F, -6.0F, 12.0F, 2.0F, 12.0F), ModelTransform.pivot(-17.0F, 0.0F, 90.0F));
        hind2Right.addChild("hindirism_right_6", ModelPartBuilder.create().uv(499, 69).mirrored().cuboid(-3.5F, -1.5F, -3.5F, 7.0F, 3.0F, 7.0F), ModelTransform.pivot(-17.0F, 0.0F, 90.0F));
        hind2Right.addChild("hindlidm_right_6", ModelPartBuilder.create().uv(434, 143).mirrored().cuboid(-7.0F, -2.0F, 0.0F, 14.0F, 4.0F, 14.0F), ModelTransform.pivot(-17.0F, 0.0F, 83.0F));
        hind2Left.addChild("hindballs_left_10", ModelPartBuilder.create().uv(339, 211).cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(5.0F, 0.0F, 41.0F));
        hind2Left.addChild("hindiriss_left_10", ModelPartBuilder.create().uv(393, 97).cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(5.0F, 0.0F, 41.0F));
        hind2Left.addChild("hindlids_left_10", ModelPartBuilder.create().uv(394, 178).cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(5.0F, 0.0F, 36.0F));
        hind2Right.addChild("hindballs_right_10", ModelPartBuilder.create().uv(339, 211).mirrored().cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(-5.0F, 0.0F, 41.0F));
        hind2Right.addChild("hindiriss_right_10", ModelPartBuilder.create().uv(393, 97).mirrored().cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(-5.0F, 0.0F, 41.0F));
        hind2Right.addChild("hindlids_right_10", ModelPartBuilder.create().uv(394, 178).mirrored().cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(-5.0F, 0.0F, 36.0F));
        hind2Left.addChild("hindballs_left_13", ModelPartBuilder.create().uv(339, 211).cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(7.0F, 0.0F, 109.0F));
        hind2Left.addChild("hindiriss_left_13", ModelPartBuilder.create().uv(393, 97).cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(7.0F, 0.0F, 109.0F));
        hind2Left.addChild("hindlids_left_13", ModelPartBuilder.create().uv(394, 178).cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(7.0F, 0.0F, 104.0F));
        hind2Right.addChild("hindballs_right_13", ModelPartBuilder.create().uv(339, 211).mirrored().cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(-7.0F, 0.0F, 109.0F));
        hind2Right.addChild("hindiriss_right_13", ModelPartBuilder.create().uv(393, 97).mirrored().cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(-7.0F, 0.0F, 109.0F));
        hind2Right.addChild("hindlids_right_13", ModelPartBuilder.create().uv(394, 178).mirrored().cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(-7.0F, 0.0F, 104.0F));
        hind2Left.addChild("hindballs_left_15", ModelPartBuilder.create().uv(339, 211).cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(21.0F, 0.0F, 32.0F));
        hind2Left.addChild("hindiriss_left_15", ModelPartBuilder.create().uv(393, 97).cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(21.0F, 0.0F, 32.0F));
        hind2Left.addChild("hindlids_left_15", ModelPartBuilder.create().uv(394, 178).cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(21.0F, 0.0F, 27.0F));
        hind2Right.addChild("hindballs_right_15", ModelPartBuilder.create().uv(339, 211).mirrored().cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(-21.0F, 0.0F, 32.0F));
        hind2Right.addChild("hindiriss_right_15", ModelPartBuilder.create().uv(393, 97).mirrored().cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(-21.0F, 0.0F, 32.0F));
        hind2Right.addChild("hindlids_right_15", ModelPartBuilder.create().uv(394, 178).mirrored().cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(-21.0F, 0.0F, 27.0F));
        ModelPartData hind3Left = hind2Left.addChild("hind3_left", ModelPartBuilder.create().uv(0, 0).cuboid(0.0F, 0.0F, 24.0F, 28.0F, 0.0F, 88.0F, Flat.Y), ModelTransform.pivot(30.0F, 0.0F, 0.0F));
        ModelPartData hind3Right = hind2Right.addChild("hind3_right", ModelPartBuilder.create().uv(0, 0).mirrored().cuboid(-28.0F, 0.0F, 24.0F, 28.0F, 0.0F, 88.0F, Flat.Y), ModelTransform.pivot(-30.0F, 0.0F, 0.0F));
        hind3Left.addChild("hindrib30_left", ModelPartBuilder.create().uv(777, 52).cuboid(0.0F, -1.0F, 0.0F, 19.0F, 2.0F, 1.0F, new Dilation(0.08F)), ModelTransform.of(0.0F, 0.0F, 27.094F, 0.0F, -0.7345F, 0.0F));
        hind3Right.addChild("hindrib30_right", ModelPartBuilder.create().uv(777, 52).mirrored().cuboid(-19.0F, -1.0F, 0.0F, 19.0F, 2.0F, 1.0F, new Dilation(0.08F)), ModelTransform.of(0.0F, 0.0F, 27.094F, 0.0F, 0.7345F, 0.0F));
        hind3Left.addChild("hindrib31_left", ModelPartBuilder.create().uv(101, 296).cuboid(0.0F, -1.0F, 0.0F, 30.0F, 2.0F, 1.0F), ModelTransform.of(14.0F, 0.0F, 39.7361F, 0.0F, -1.0714F, 0.0F));
        hind3Right.addChild("hindrib31_right", ModelPartBuilder.create().uv(101, 296).mirrored().cuboid(-30.0F, -1.0F, 0.0F, 30.0F, 2.0F, 1.0F), ModelTransform.of(-14.0F, 0.0F, 39.7361F, 0.0F, 1.0714F, 0.0F));
        hind3Left.addChild("hindballl_left_2", ModelPartBuilder.create().uv(277, 190).cuboid(-8.5F, -1.0F, -8.5F, 17.0F, 2.0F, 17.0F), ModelTransform.pivot(16.5F, 0.0F, 71.5F));
        hind3Left.addChild("hindirisl_left_2", ModelPartBuilder.create().uv(309, 211).cuboid(-5.0F, -1.5F, -5.0F, 10.0F, 3.0F, 10.0F), ModelTransform.pivot(16.5F, 0.0F, 71.5F));
        hind3Left.addChild("hindlidl_left_2", ModelPartBuilder.create().uv(377, 142).cuboid(-9.5F, -2.0F, 0.0F, 19.0F, 4.0F, 19.0F), ModelTransform.pivot(16.5F, 0.0F, 62.0F));
        hind3Right.addChild("hindballl_right_2", ModelPartBuilder.create().uv(277, 190).mirrored().cuboid(-8.5F, -1.0F, -8.5F, 17.0F, 2.0F, 17.0F), ModelTransform.pivot(-16.5F, 0.0F, 71.5F));
        hind3Right.addChild("hindirisl_right_2", ModelPartBuilder.create().uv(309, 211).mirrored().cuboid(-5.0F, -1.5F, -5.0F, 10.0F, 3.0F, 10.0F), ModelTransform.pivot(-16.5F, 0.0F, 71.5F));
        hind3Right.addChild("hindlidl_right_2", ModelPartBuilder.create().uv(377, 142).mirrored().cuboid(-9.5F, -2.0F, 0.0F, 19.0F, 4.0F, 19.0F), ModelTransform.pivot(-16.5F, 0.0F, 62.0F));
        hind3Left.addChild("hindballs_left_12", ModelPartBuilder.create().uv(339, 211).cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(6.0F, 0.0F, 48.0F));
        hind3Left.addChild("hindiriss_left_12", ModelPartBuilder.create().uv(393, 97).cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(6.0F, 0.0F, 48.0F));
        hind3Left.addChild("hindlids_left_12", ModelPartBuilder.create().uv(394, 178).cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(6.0F, 0.0F, 43.0F));
        hind3Right.addChild("hindballs_right_12", ModelPartBuilder.create().uv(339, 211).mirrored().cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(-6.0F, 0.0F, 48.0F));
        hind3Right.addChild("hindiriss_right_12", ModelPartBuilder.create().uv(393, 97).mirrored().cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(-6.0F, 0.0F, 48.0F));
        hind3Right.addChild("hindlids_right_12", ModelPartBuilder.create().uv(394, 178).mirrored().cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(-6.0F, 0.0F, 43.0F));
        hind3Left.addChild("hindballs_left_16", ModelPartBuilder.create().uv(339, 211).cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(5.0F, 0.0F, 91.0F));
        hind3Left.addChild("hindiriss_left_16", ModelPartBuilder.create().uv(393, 97).cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(5.0F, 0.0F, 91.0F));
        hind3Left.addChild("hindlids_left_16", ModelPartBuilder.create().uv(394, 178).cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(5.0F, 0.0F, 86.0F));
        hind3Right.addChild("hindballs_right_16", ModelPartBuilder.create().uv(339, 211).mirrored().cuboid(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.pivot(-5.0F, 0.0F, 91.0F));
        hind3Right.addChild("hindiriss_right_16", ModelPartBuilder.create().uv(393, 97).mirrored().cuboid(-2.5F, -1.5F, -2.5F, 5.0F, 3.0F, 5.0F), ModelTransform.pivot(-5.0F, 0.0F, 91.0F));
        hind3Right.addChild("hindlids_right_16", ModelPartBuilder.create().uv(394, 178).mirrored().cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 10.0F), ModelTransform.pivot(-5.0F, 0.0F, 86.0F));
        return TexturedModelData.of(data, 1024, 512);
    }

    /** She as she is at that moment. */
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
        this.thorax.pivotY += flies * 3.2F * (up - 0.16F);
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
        this.coil.pitch += 0.10F * MathHelper.sin(c * 0.09F);
        for (int r = 0; r < 3; r++) {
            for (int i = 0; i < this.tufts[r].length; i++) {
                float w = MathHelper.sin(c * 0.11F + i * 1.7F + r) * (0.03F + 0.04F * flies) + (now.flinches + now.stares * 0.35F) * 0.16F;
                float a = this.tufts[r][i].roll;
                this.tufts[r][i].pitch -= w * MathHelper.cos(a);
                this.tufts[r][i].yaw += w * MathHelper.sin(a);
            }
        }
        for (int s = 0; s < 2; s++) {
            float sg = s == 0 ? 1.0F : -1.0F, sway = MathHelper.sin(c * 0.075F + s * 0.9F);
            for (int k = 0; k < 3; k++) {
                this.feelers[s][k].roll += sg * (0.05F * MathHelper.sin(c * 0.075F + s * 0.9F - k * 0.8F) + 0.10F * limp);
                this.feelers[s][k].pitch += 0.05F * MathHelper.sin(c * 0.06F - k * 0.9F + s) + 0.12F * flies - 0.16F * now.stares + 0.22F * limp;
            }
            float open = now.own;
            // her own lids: half down as she is; wide when she is startled; and down when nothing keeps them up any more
            this.over[s].yScale = MathHelper.clamp(0.72F + 0.62F * open - 0.50F * now.stares, 0.12F, 1.42F);
            this.under[s].yScale = MathHelper.clamp(0.50F + 0.42F * open - 0.30F * now.stares, 0.12F, 0.96F);
            this.irises[s].pivotX += MathHelper.clamp(-now.at.x * 0.03F, -2.0F, 2.0F) * 0.8F + 0.2F * sway;
            this.irises[s].pivotY += MathHelper.clamp(now.at.y * 0.03F, -1.2F, 2.0F);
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
        for (int i = 0; i < 6; i++) {
            float w = 0.06F * MathHelper.sin(c * 0.10F + i);
            this.brush[i].pitch += w;
            this.brush[i].yaw += w;
        }
        for (int i = 0; i < 4; i++) {
            this.links[i].pitch += flies * (0.16F + 0.07F * MathHelper.sin(c * 0.36F - i * 0.5F)) * (i == 0 ? 1.0F : 0.3F) + 0.02F * MathHelper.sin(c * 0.08F - i);
            this.links[i].roll = 0.05F * MathHelper.sin(c * 0.10F - i * 0.6F);
        }
        this.watch.yaw = 0.22F * MathHelper.sin(c * 0.10F);
    }

    /** Every eye on her wings looks at whom she looks at, each from where it is; one that has been shut stays shut. */
    private void eyes(Moment now, Rig.Pose p) {
        Matrix4f[][][] back = new Matrix4f[2][2][5];
        for (int i = 0; i < Rig.EYES_ALL; i++) {
            float shut = now.shut[i];
            ModelPart iris = this.look[i], lid = this.lids[i];
            lid.visible = shut > 0.02F;
            lid.zScale = Math.max(0.04F, shut);
            iris.visible = shut < 0.97F;
            if (!iris.visible) {
                continue;
            }
            float[] e = Rig.eye(i);
            int s = Rig.side(i), w = (int)e[0], k = (int)e[1];
            if (back[s][w][k] == null) {
                back[s][w][k] = Rig.strip(p, s, w, k, new Matrix4f()).invert();
            }
            Vector3f to = back[s][w][k].transformPosition(new Vector3f(now.at)).sub(s == 0 ? e[2] : -e[2], 0.0F, e[3]);
            float far = Math.max(1.0F, to.length()), room = e[4] * 0.42F;
            iris.pivotX += to.x / far * room;
            iris.pivotZ += to.z / far * room;
            float narrow = 1.0F - 0.24F * now.stares;
            iris.xScale = iris.zScale = narrow;
        }
    }
}
