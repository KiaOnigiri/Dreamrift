package com.windykindy49.dreamrift.bed.client;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** How the Bogey looks, large and small: under the bed, and by the side of whoever took him along. */
public final class BogeyLook {
    private static final Identifier SKIN = Look.skin("bogey"), GLOW = Look.skin("bogey_glow"), TEETH = Look.skin("bogey_teeth"), LITTLE = Look.skin("bogle"), LITTLE_GLOW = Look.skin("bogle_glow");
    /** How high the large form is, in its own texels, and the small one with its horns. */
    public static final float HIGH = 234.0F, LOW = 26.0F;
    private static final String FACE = "body/upper/face";
    private static final int[] BODY_HAIR = {12, 12, 12}, UPPER_HAIR = {12, 11, 10, 8, 6};
    private final Look.Form large, small, glove;

    /** What he is doing, for whoever draws him large. {@code how}: see {@link com.windykindy49.dreamrift.bed.entity.BogeyEntity}, or {@link #ROARS}. */
    public static final class Pose {
        public float age, into, gone, yaw, pitch, leans;
        public int how, drawn;
        /** So high that nothing is to be seen of him but his eyes and his teeth. */
        public boolean dark;
    }

    public static final int STANDS = 0, CLAPS = 1, SHRINKS = 2, SHAKES = 3, LAUGHS = 4, SULKS = 5, ROARS = 6;

    public BogeyLook(EntityRendererFactory.Context ctx) {
        this.large = new Look.Form(ctx.getPart(Look.layer("bogey")));
        this.small = new Look.Form(ctx.getPart(Look.layer("bogle")));
        this.glove = new Look.Form(ctx.getPart(Look.layer("hand")));
    }

    private static float mix(float t, float a, float b) {
        return a + (b - a) * t;
    }

    private static float sin(float a) {
        return MathHelper.sin(a);
    }

    /** His eyelids come down in three steps; at the last there is nothing left to be seen of the eye. {@code laughs}: they are shut from below, by his cheeks, and an arch is left of each. */
    private static void shuts(Look.Form f, String face, float lids, boolean laughs) {
        for (String side : new String[]{"l", "r"}) {
            String eye = face + "/eye_" + side + "/shut_" + side + "_";
            f.part(eye + "a").visible = !laughs && lids > 0.22F;
            f.part(eye + "b").visible = laughs || lids > 0.52F;
            f.part(eye + "c").visible = laughs || lids > 0.84F;
        }
    }

    // ------------------------------------------------------------------ large
    /** Draws him large, {@code size} sixteenths of a block to a texel, standing at nought. */
    public void large(Pose p, float size, MatrixStack m, VertexConsumerProvider to, int light, int overlay) {
        m.push();
        m.scale(size, size, size);
        Look.stand(m);
        Look.Form f = this.large.rest();
        ModelPart body = f.part("body"), upper = f.part("body/upper"), face = f.part(FACE), jaw = f.part(FACE + "/jaw");
        ModelPart al = f.part("body/upper/arm_l"), ar = f.part("body/upper/arm_r"), fl = f.part("body/upper/arm_l/fore_l"), fr = f.part("body/upper/arm_r/fore_r"), hr = f.part("body/upper/arm_r/fore_r/hand_r");
        ModelPart ll = f.part(FACE + "/eye_l/lid_l"), lr = f.part(FACE + "/eye_r/lid_r"), pl = f.part("body/foot_l"), pr = f.part("body/foot_r");
        float a = p.age, breath = sin(a * (p.dark ? 0.045F : 0.07F));
        // ---- he goes a step at a time: one foot is in the air, and all of him leans over the other
        float step = p.gone - MathHelper.floor(p.gone), lift = sin(step * 3.1415927F) * (1.0F - p.leans);
        boolean left = (MathHelper.floor(p.gone) & 1) == 0;
        ModelPart up = left ? pl : pr, on = left ? pr : pl;
        up.pivotY -= 15.0F * lift;
        up.pitch -= 0.32F * lift;
        up.pivotZ += mix(step, 20.0F, -20.0F) * (1.0F - p.leans);
        on.pivotZ += mix(step, -20.0F, 20.0F) * (1.0F - p.leans);
        body.roll = (left ? -1.0F : 1.0F) * 0.055F * lift;
        body.pivotY += 1.6F * lift;
        float swings = mix(step, 1.0F, -1.0F) * (left ? 1.0F : -1.0F) * (1.0F - p.leans);
        // ---- he breathes: slowly, and with all of him
        body.xScale = 1.0F + 0.012F * breath;
        body.zScale = 1.0F + 0.020F * breath;
        upper.pitch = 0.05F + 0.025F * breath + (p.dark ? 0.34F * p.leans : 0.0F);
        upper.roll = 0.03F * sin(a * 0.031F) - body.roll * 0.6F;
        // ---- he looks at whoever is there, and has to look down for it
        upper.yaw = Creatures.rad(p.yaw) * 0.42F;
        upper.pitch += Creatures.rad(Math.max(0.0F, p.pitch)) * 0.26F;
        face.yaw = Creatures.rad(p.yaw) * 0.10F;
        face.pitch = Creatures.rad(p.pitch) * 0.10F;
        face.roll = 0.05F * sin(a * 0.023F) + (sin(a * 0.017F) > 0.95F ? 0.10F * sin(a * 0.4F) : 0.0F);
        jaw.pitch += 0.09F + 0.05F * breath;
        al.pitch += 0.22F * swings + 0.04F * sin(a * 0.05F);
        ar.pitch += -0.22F * swings + 0.04F * sin(a * 0.05F + 1.3F);
        al.roll -= 0.03F * breath;
        ar.roll += 0.03F * breath;
        fl.pitch += 0.06F * sin(a * 0.043F);
        fr.pitch += 0.06F * sin(a * 0.047F + 0.8F);
        float shut = 0.18F + 0.14F * sin(a * 0.06F), wild = 0.0F, lids = blink(a), kneads = 0.10F, merry = 0.0F;
        switch (p.how) {
            case CLAPS -> {
                // up they go, slowly; they wait there; and then they come together
                float up_ = Look.ease(p.into / 26.0F), hits = Look.ease((p.into - 38.0F) / 5.0F), shakes = up_ * (1.0F - hits) * 0.05F * sin(a * 1.9F);
                al.pitch = mix(up_, al.pitch, -2.25F + shakes);
                ar.pitch = mix(up_, ar.pitch, -2.25F - shakes);
                // (an arm that is held up goes the other way about: what turns it out below turns it in up there)
                al.roll = mix(up_, al.roll, mix(hits, 0.62F, -0.50F));
                ar.roll = mix(up_, ar.roll, mix(hits, -0.62F, 0.50F));
                fl.pitch = mix(up_, fl.pitch, -0.35F);
                fr.pitch = mix(up_, fr.pitch, -0.35F);
                upper.pitch += -0.16F * up_ + 0.34F * hits;
                jaw.pitch += 0.34F * up_;
                kneads = 0.0F;
                shut = mix(up_, shut, 0.02F);
            }
            case SHRINKS -> {
                // a light in his eyes: he has both hands before them
                float k = Look.ease(p.into / 7.0F), trembles = k * 0.03F * sin(a * 2.1F);
                // (elbows out and down, the forearms folded back over them: so his hands come to lie on his eyes)
                al.pitch = mix(k, al.pitch, -0.70F + trembles);
                ar.pitch = mix(k, ar.pitch, -0.70F - trembles);
                al.roll = mix(k, al.roll, -0.37F);
                ar.roll = mix(k, ar.roll, 0.37F);
                fl.pitch = mix(k, fl.pitch, -2.23F);
                fr.pitch = mix(k, fr.pitch, -2.23F);
                fl.roll = mix(k, fl.roll, -0.69F);
                fr.roll = mix(k, fr.roll, 0.69F);
                upper.pitch = mix(k, upper.pitch, -0.20F) + trembles;
                body.yScale = 1.0F - 0.05F * k;
                jaw.pitch += 0.10F * k;
                lids = Math.max(lids, k);
            }
            case SHAKES -> {
                // as a dog does when it comes out of the water
                float k = Look.ease(p.into / 8.0F) * (1.0F - Look.ease((p.into - 28.0F) / 6.0F));
                body.yaw += 0.17F * k * sin(a * 1.15F);
                upper.yaw += 0.34F * k * sin(a * 1.15F - 0.7F);
                upper.roll += 0.06F * k * sin(a * 0.9F);
                al.roll -= 0.75F * k;
                ar.roll += 0.75F * k;
                wild = 0.55F * k;
                lids = Math.max(lids, 0.8F * k);
            }
            case LAUGHS -> {
                // he does not want to, and cannot help it: it comes from the belly, and goes up
                float k = Look.ease(p.into / 6.0F), ha = Math.abs(sin(a * 0.62F));
                body.yScale = 1.0F + 0.035F * k * (ha - 0.5F);
                upper.pitch += k * (-0.20F + 0.10F * ha);
                face.pitch -= 0.08F * k;
                jaw.pitch += k * (0.22F + 0.26F * ha);
                // (he holds his belly with both hands)
                al.pitch = mix(k, al.pitch, 0.06F * ha);
                ar.pitch = mix(k, ar.pitch, 0.06F * ha);
                al.roll = mix(k, al.roll, -0.41F - 0.05F * ha);
                ar.roll = mix(k, ar.roll, 0.41F + 0.05F * ha);
                fl.pitch = mix(k, fl.pitch, -2.41F);
                fr.pitch = mix(k, fr.pitch, -2.41F);
                fl.roll = mix(k, fl.roll, -1.29F);
                fr.roll = mix(k, fr.roll, 1.29F);
                lids = 0.0F;
                merry = k;
                wild = 0.12F * k * ha;
            }
            case ROARS -> {
                float k = Look.ease(p.into);
                al.pitch = mix(k, al.pitch, -2.45F + 0.05F * sin(a * 1.3F));
                ar.pitch = mix(k, ar.pitch, -2.45F - 0.05F * sin(a * 1.3F));
                al.roll = mix(k, al.roll, 0.62F);
                ar.roll = mix(k, ar.roll, -0.62F);
                fl.pitch = mix(k, fl.pitch, -0.62F);
                fr.pitch = mix(k, fr.pitch, -0.62F);
                upper.pitch += 0.12F * k;
                jaw.pitch += k * (0.44F + 0.08F * sin(a * 1.7F));
                wild = 0.30F * k;
                shut = mix(k, shut, 0.30F);
            }
            default -> {
            }
        }
        ll.pivotY += 4.0F * lids - 5.0F * merry;
        lr.pivotY += 4.0F * lids - 5.0F * merry;
        shuts(f, FACE, lids, merry > 0.5F);
        f.part(FACE + "/eye_l/lid_l/lash_l").visible = f.part(FACE + "/eye_r/lid_r/lash_r").visible = merry <= 0.5F;
        // when he is no friend of anybody's his brows are down; when somebody has drawn on him it does not look like much
        ll.roll = (p.drawn == 0 ? -0.10F : 0.06F) + 0.14F * merry;
        lr.roll = -ll.roll;
        for (int j = 0; j < 4; j++) {
            f.part("body/upper/arm_r/fore_r/hand_r/finger" + j).pitch += (j < 3 ? -1.0F : 1.0F) * (shut + kneads * sin(a * 0.09F + j * 1.3F));
        }
        this.hair(f, "body/body_t", BODY_HAIR, a, wild, lift, breath);
        this.hair(f, "body/upper/upper_t", UPPER_HAIR, a, wild, lift, breath);
        for (int i = 0; i < 5; i++) {
            f.part(FACE + "/jaw/beard" + i).pitch += 0.05F * sin(a * 0.08F + i) - 0.7F * jaw.pitch * 0.4F - wild * 0.5F;
        }
        for (String s : new String[]{"l", "r"}) {
            for (int i = 0; i < 4; i++) {
                f.part("body/upper/arm_" + s + "/arm_" + s + "_h" + i + "/arm_" + s + "_f" + i).pitch -= 0.04F * sin(a * 0.07F + i * 1.6F) + wild * 0.8F;
                f.part("body/upper/arm_" + s + "/fore_" + s + "/fore_" + s + "_h" + i + "/fore_" + s + "_f" + i).pitch -= 0.04F * sin(a * 0.08F + i * 1.6F + 1.0F) + wild * 0.8F;
            }
        }
        f.part(FACE + "/chalk_moustache").visible = (p.drawn & 1) != 0;
        f.part(FACE + "/chalk_glasses").visible = (p.drawn & 2) != 0;
        f.part(FACE + "/chalk_freckles").visible = (p.drawn & 4) != 0;
        float dim = p.dark ? 0.34F : 1.0F;
        f.draw(m, to.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN)), light, overlay, dim, dim, Math.min(1.0F, dim * 1.06F), 1.0F);
        // ---- the glove on his left hand
        m.push();
        for (ModelPart q : new ModelPart[]{body, upper, al, fl, f.part("body/upper/arm_l/fore_l/hand_l")}) {
            q.rotate(m);
        }
        m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
        m.translate(0.0F, -18.0F / 16.0F, 0.0F);
        Look.Form g = this.glove.rest();
        g.part("arm").visible = false;
        Creatures4.Fist.fingers(g, "", a, Math.max(0.0F, shut * 0.8F), 1.0F, kneads);
        g.draw(m, to.getBuffer(RenderLayer.getEntityCutoutNoCull(Creatures4.Fist.SKIN)), light, overlay, Math.min(1.0F, dim * 1.4F), Math.min(1.0F, dim * 1.4F), Math.min(1.0F, dim * 1.4F), 1.0F);
        m.pop();
        // ---- his eyes; and in the dark his teeth
        f.draw(m, to.getBuffer(RenderLayer.getEyes(GLOW)), Look.BRIGHT, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
        if (p.dark) {
            // (a hair's breadth before those that are there already: the two would fight for the same place)
            float t = 0.62F + 0.08F * breath;
            m.translate(0.0F, 0.0F, -0.3F / 16.0F);
            f.draw(m, to.getBuffer(RenderLayer.getEyes(TEETH)), Look.BRIGHT, OverlayTexture.DEFAULT_UV, t, t, t, 1.0F);
        }
        m.pop();
    }

    /** Each lock of his hair goes by itself, those lower down later than those above them. */
    private void hair(Look.Form f, String under, int[] rounds, float a, float wild, float lift, float breath) {
        String tier = under.substring(under.lastIndexOf('/') + 1);
        for (int k = 0; k < rounds.length; k++) {
            for (int i = 0; i < rounds[k]; i++) {
                f.part(under + k + "_" + i + "/" + tier + k + "_" + i + "t").pitch -= 0.035F * sin(a * 0.075F + i * 1.7F - k * 0.8F) + 0.02F * breath + 0.05F * lift + wild * (0.7F + 0.5F * sin(a * 1.15F + i * 1.1F));
            }
        }
    }

    /** 0 with his eyes open, 1 with them shut. */
    private static float blink(float a) {
        float t = a % 97.0F;
        return t < 7.0F ? sin(t / 7.0F * 3.1415927F) : 0.0F;
    }

    // ------------------------------------------------------------------ small
    /** Draws him small, standing at nought. {@code whole}: with everything that belongs to him, or only what is left of him in the end. */
    public void small(Pose p, float size, boolean whole, MatrixStack m, VertexConsumerProvider to, int light, int overlay) {
        m.push();
        m.scale(size, size, size);
        Look.stand(m);
        Look.Form f = this.small.rest();
        ModelPart body = f.part("body"), face = f.part("body/face"), jaw = f.part("body/face/jaw"), ll = f.part("body/face/eye_l/lid_l"), lr = f.part("body/face/eye_r/lid_r");
        ModelPart al = f.part("body/arm_l"), ar = f.part("body/arm_r"), pl = f.part("body/foot_l"), pr = f.part("body/foot_r"), hl = f.part("body/horn_l"), hr = f.part("body/horn_r");
        float a = p.age, breath = sin(a * 0.11F), runs = 1.0F - p.leans, step = sin(p.gone * 3.1415927F);
        for (ModelPart q : new ModelPart[]{hl, hr, al, ar, pl, pr}) {
            q.visible = whole;
        }
        f.part("body/face/chalk").visible = p.drawn != 0;
        pl.pitch = 0.75F * step * runs;
        pr.pitch = -0.75F * step * runs;
        body.pivotY -= 2.2F * Math.abs(step) * runs;
        body.roll = 0.10F * step * runs;
        body.pitch = 0.12F * runs;
        al.pitch += -0.9F * step * runs + 0.06F * breath;
        ar.pitch += 0.9F * step * runs - 0.06F * breath;
        al.roll -= 0.10F * breath;
        ar.roll += 0.10F * breath;
        body.yScale = 1.0F + 0.018F * breath;
        body.xScale = body.zScale = 1.0F - 0.012F * breath;
        face.yaw = Creatures.rad(MathHelper.clamp(p.yaw, -35.0F, 35.0F)) * 0.35F;
        body.yaw = Creatures.rad(MathHelper.clamp(p.yaw, -50.0F, 50.0F)) * 0.5F;
        face.pitch = -Creatures.rad(MathHelper.clamp(-p.pitch, -20.0F, 40.0F)) * 0.25F;
        float lids = blink(a * 1.3F), sad = 0.0F;
        jaw.pitch += 0.05F + 0.03F * breath;
        if (!whole) {
            body.pivotY += 1.6F;
            // he trembles a little: it is dark where he comes from
            body.pivotX = 0.12F * sin(a * 1.7F) * Math.max(0.0F, sin(a * 0.05F));
            jaw.pivotY -= 0.4F;
            lids = Math.max(lids, 0.12F);
        } else if (p.how == SULKS) {
            float k = Look.ease(p.into / 8.0F);
            body.pivotY += 1.4F * k;
            body.pitch += 0.16F * k;
            al.pitch = mix(k, al.pitch, -0.9F);
            ar.pitch = mix(k, ar.pitch, -0.9F);
            al.roll = mix(k, al.roll, 0.5F);
            ar.roll = mix(k, ar.roll, -0.5F);
            jaw.pivotY += 0.6F * k;
            sad = k;
            lids = Math.max(lids, 0.35F * k);
            // now and then his shoulders go up and down
            body.pivotY -= 0.5F * k * Math.max(0.0F, sin(a * 0.45F)) * (sin(a * 0.05F) > 0.2F ? 1.0F : 0.0F);
        } else if (p.how == LAUGHS) {
            float ha = Math.abs(sin(a * 0.75F));
            body.pitch -= 0.16F;
            body.yScale = 0.95F + 0.10F * ha;
            jaw.pivotY += 1.0F + 1.2F * ha;
            al.roll = 0.35F;
            ar.roll = -0.35F;
            al.pitch = ar.pitch = -0.75F - 0.12F * ha;
            lids = 0.0F;
        }
        ll.pivotY += 0.8F * lids - (p.how == LAUGHS && whole ? 0.9F : 0.0F);
        lr.pivotY += 0.8F * lids - (p.how == LAUGHS && whole ? 0.9F : 0.0F);
        shuts(f, "body/face", lids, p.how == LAUGHS && whole);
        ll.roll = p.how == LAUGHS ? 0.0F : -0.20F * sad + 0.05F;
        lr.roll = p.how == LAUGHS ? 0.0F : 0.20F * sad - 0.05F;
        hl.roll += 0.05F * sin(a * 0.13F);
        hr.roll -= 0.05F * sin(a * 0.13F + 1.0F);
        int[] rounds = {10, 10, 8, 6};
        for (int k = 0; k < rounds.length; k++) {
            for (int i = 0; i < rounds[k]; i++) {
                f.part("body/body_t" + k + "_" + i + "/body_t" + k + "_" + i + "t").pitch -= 0.06F * sin(a * 0.12F + i * 1.7F - k * 0.9F) + 0.18F * Math.abs(step) * runs;
            }
        }
        f.draw(m, to, LITTLE, light, overlay);
        VertexConsumer eyes = to.getBuffer(RenderLayer.getEyes(LITTLE_GLOW));
        f.draw(m, eyes, Look.BRIGHT, OverlayTexture.DEFAULT_UV, 0.85F, 0.85F, 0.85F, 1.0F);
        m.pop();
    }
}
