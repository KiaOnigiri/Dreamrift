package com.windykindy49.dreamrift.bed.client;

import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.entity.HandEntity;
import com.windykindy49.dreamrift.bed.entity.SitterEntity;
import com.windykindy49.dreamrift.bed.entity.SitterEntity.Wear;
import com.windykindy49.dreamrift.bed.room.Room;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

/** The one on the chair, and the hand under the bed. */
final class Creatures4 {
    private Creatures4() {
    }

    private static float mix(float t, float a, float b) {
        return a + (b - a) * t;
    }

    // ------------------------------------------------------------------ the one on the chair
    static final class Sitter extends Creatures.Body<SitterEntity> {
        private static final Identifier SKIN = Look.skin("sitter"), GLOW = Look.skin("sitter_glow");
        /** How large a texel of him is, in sixteenths of a block, when nobody is afraid: he is told as coarsely as the Bogey is. */
        private static final float SIZE = 3.88F;

        Sitter(EntityRendererFactory.Context ctx) {
            super(ctx, "sitter", 1.6F);
        }

        @Override
        void draw(SitterEntity e, float delta, MatrixStack m, VertexConsumerProvider to, int light, int overlay) {
            float t = MathHelper.lerp(delta, e.standsWas, e.stands), age = e.age + delta + e.getId() * 17;
            // up from the chair: first the head is lifted, then he stands, then he is there
            float rises = Look.ease(t), wakes = Look.ease(Math.min(1.0F, t * 2.6F)), s = SIZE * (e.how() == 1 ? e.size() : 1.0F);
            boolean lies = e.how() == 2, sat = !lies && e.getY() - Math.floor(e.getY() / 1.0) >= 0.0 && Rooms.local(e.getPos()).y > 4.0;
            boolean legs = e.has(Wear.TROUSERS);
            m.scale(s, s, s);
            Look.stand(m);
            Look.Form f = this.form.rest();
            for (Wear w : Wear.values()) {
                boolean has = e.has(w);
                switch (w) {
                    case HAT -> f.part("hips/spine/head").visible = has;
                    case SCARF -> f.part("hips/spine/scarf").visible = has;
                    case ROBE -> {
                        f.part("hips/spine/robe").visible = has;
                        f.part("hips/spine/arm_l/cape_l").visible = has;
                        f.part("hips/spine/arm_r/cape_r").visible = has;
                    }
                    case JUMPER -> {
                        f.part("hips/spine/jumper").visible = has;
                        f.part("hips/spine/arm_l").visible = f.part("hips/spine/arm_r").visible = has || e.has(Wear.ROBE);
                        f.part("hips/spine/arm_l").hidden = f.part("hips/spine/arm_r").hidden = !has;
                        f.part("hips/spine/arm_l/fore_l").visible = f.part("hips/spine/arm_r/fore_r").visible = has;
                    }
                    case SHIRT -> f.part("hips/spine/shirt").visible = has;
                    case BELT -> f.part("hips/belt").visible = has;
                    case TROUSERS -> f.part("hips/trousers").visible = f.part("hips/leg_l").visible = f.part("hips/leg_r").visible = has;
                }
            }
            ModelPart hips = f.part("hips"), spine = f.part("hips/spine"), head = f.part("hips/spine/head"), jaw = f.part("hips/spine/head/jaw"), hat = f.part("hips/spine/head/hat"), scarf = f.part("hips/spine/scarf");
            ModelPart al = f.part("hips/spine/arm_l"), ar = f.part("hips/spine/arm_r"), fl = f.part("hips/spine/arm_l/fore_l"), fr = f.part("hips/spine/arm_r/fore_r"), hl = f.part("hips/spine/arm_l/fore_l/hand_l"), hr = f.part("hips/spine/arm_r/fore_r/hand_r");
            ModelPart ll = f.part("hips/leg_l"), lr = f.part("hips/leg_r"), sl = f.part("hips/leg_l/shin_l"), sr = f.part("hips/leg_r/shin_r"), skirt = f.part("hips/spine/robe/skirt");
            Vec3d v = e.getVelocity();
            float pace = (float)Math.min(1.0, v.horizontalLength() / SitterEntity.PACE), pos = age * 0.165F, step = MathHelper.sin(pos) * pace, breath = MathHelper.sin(age * 0.055F);
            boolean holds = e.held() != 0;
            // ---- on his feet
            if (legs) {
                ll.pitch = -0.52F * step;
                lr.pitch = 0.52F * step;
                sl.pitch += 0.55F * Math.max(0.0F, MathHelper.cos(pos)) * pace;
                sr.pitch += 0.55F * Math.max(0.0F, -MathHelper.cos(pos)) * pace;
                hips.pivotY += 0.4F * Math.abs(step) + 0.18F * breath;
            } else {
                // he has no legs to go on: he goes on his hands
                hips.pivotY += 15.5F;
                spine.pitch += 0.75F + 0.10F * MathHelper.sin(pos);
            }
            float stoops = 0.20F + 0.06F * breath + (e.getTarget() != null || holds ? 0.12F : 0.0F);
            Vec3d here = Rooms.local(e.getPos());
            float leans = here.z > 205.0 && here.x < 62.0 && pace < 0.1F ? 1.0F : 0.0F;
            spine.pitch += stoops + 0.35F * leans;
            spine.roll = 0.05F * MathHelper.sin(pos + 0.6F) * pace + 0.03F * MathHelper.sin(age * 0.037F);
            head.pitch -= 0.18F + 0.06F * breath;
            head.yaw = Creatures.Body.head(e, delta) * 0.017453292F * 0.6F + 0.10F * MathHelper.sin(age * 0.031F);
            // the head sits on a wire, and now and then it turns a little further than it should
            head.roll = 0.10F * MathHelper.sin(age * 0.043F) + (MathHelper.sin(age * 0.019F) > 0.96F ? 0.5F * MathHelper.sin(age * 0.9F) : 0.0F);
            jaw.pitch += 0.12F + 0.10F * breath + (holds ? 0.55F : 0.0F);
            hat.pitch += 0.04F * MathHelper.sin(age * 0.09F);
            float swing = MathHelper.sin(pos) * pace;
            al.pitch = 0.30F * swing - 0.10F + 0.05F * MathHelper.sin(age * 0.05F);
            ar.pitch = -0.30F * swing - 0.10F + 0.05F * MathHelper.sin(age * 0.05F + 1.7F);
            fl.pitch -= 0.16F + 0.10F * MathHelper.sin(age * 0.047F);
            fr.pitch -= 0.16F + 0.10F * MathHelper.sin(age * 0.051F + 1.0F);
            if (!legs) {
                al.pitch = -1.5F + 0.55F * MathHelper.sin(pos);
                ar.pitch = -1.5F - 0.55F * MathHelper.sin(pos);
            }
            if (leans > 0.0F) {
                al.pitch = ar.pitch = -1.05F + 0.08F * breath;
            }
            if (holds) {
                al.pitch = ar.pitch = -1.55F;
                al.yaw = 0.22F;
                ar.yaw = -0.22F;
                fl.pitch = fr.pitch = -0.35F;
            }
            for (int j = 0; j < 4; j++) {
                // his fingers are never quite still: one hears them
                float shuts = (holds ? 0.55F : 0.12F + 0.14F * MathHelper.sin(age * 0.11F + j * 1.4F)) * (j < 3 ? -1.0F : 1.0F);
                f.part("hips/spine/arm_l/fore_l/hand_l/claw" + j + "_l").pitch += shuts;
                f.part("hips/spine/arm_r/fore_r/hand_r/claw" + j + "_r").pitch += shuts;
            }
            // cloth comes after him
            skirt.pitch += 0.10F * pace + 0.03F * MathHelper.sin(age * 0.06F);
            f.part("hips/spine/robe/flap_l").pitch = 0.16F * swing + 0.05F * pace;
            f.part("hips/spine/robe/flap_r").pitch = -0.16F * swing + 0.05F * pace;
            for (int k = 0; k < 3; k++) {
                float sways = 0.06F * MathHelper.sin(age * 0.07F + k * 0.8F) + 0.10F * pace;
                String l = "hips/spine/scarf/end0_ls" + (k > 0 ? "/end1_ls" : "") + (k > 1 ? "/end2_ls" : ""), r = "hips/spine/scarf/end0_rs" + (k > 0 ? "/end1_rs" : "") + (k > 1 ? "/end2_rs" : "");
                f.part(l).pitch -= sways + 0.10F * (1.0F - rises) * 0.0F;
                f.part(r).pitch -= sways * 0.8F;
                f.part(l).roll += 0.05F * MathHelper.sin(age * 0.05F + k);
                f.part(r).roll += 0.05F * MathHelper.sin(age * 0.045F + k + 2.0F);
            }
            // ---- as a heap: on the chair, where one takes it for somebody who sits there; or on the floor, where it fell
            if (rises < 1.0F) {
                float down = 1.0F - rises;
                if (lies) {
                    hips.pivotY += 22.0F * down;
                    spine.pitch = mix(down, spine.pitch, 1.50F);
                    spine.pivotY += 1.5F * down;
                    spine.zScale = mix(down, 1.0F, 0.42F);
                    ll.pitch = mix(down, ll.pitch, 1.52F);
                    lr.pitch = mix(down, lr.pitch, 1.50F);
                    ll.yaw = 0.3F * down;
                    lr.yaw = -0.35F * down;
                    sl.pitch = mix(down, sl.pitch, 0.04F);
                    sr.pitch = mix(down, sr.pitch, 0.06F);
                    ll.zScale = lr.zScale = mix(down, 1.0F, 0.45F);
                    al.pitch = mix(down, al.pitch, -0.4F);
                    ar.pitch = mix(down, ar.pitch, 0.3F);
                    al.roll = mix(down, al.roll, -1.5F);
                    ar.roll = mix(down, ar.roll, 1.2F);
                    head.pivotY += 3.5F * down;
                    head.pitch = mix(down, head.pitch, -1.45F);
                } else {
                    // the seat is where his hips are; what hangs over the edge of it are his knees
                    hips.pivotY += 18.5F * down;
                    ll.pitch = mix(down, ll.pitch, -1.50F);
                    lr.pitch = mix(down, lr.pitch, -1.46F);
                    sl.pitch = mix(down, sl.pitch, 1.52F);
                    sr.pitch = mix(down, sr.pitch, 1.44F);
                    ll.zScale = lr.zScale = mix(down, 1.0F, 0.66F);
                    sl.zScale = sr.zScale = mix(down, 1.0F, 0.6F);
                    spine.pitch = mix(down, spine.pitch, -0.10F);
                    spine.zScale = mix(down, 1.0F, 0.62F);
                    spine.yScale = mix(down, 1.0F, 0.90F);
                    skirt.pitch = mix(down, skirt.pitch, 0.10F);
                    f.part("hips/spine/robe/flap_l").pitch = mix(down, f.part("hips/spine/robe/flap_l").pitch, -0.5F);
                    f.part("hips/spine/robe/flap_r").pitch = mix(down, f.part("hips/spine/robe/flap_r").pitch, -0.45F);
                    al.pitch = mix(down, al.pitch, -0.12F);
                    ar.pitch = mix(down, ar.pitch, 0.04F);
                    al.roll = mix(down, al.roll, -0.10F);
                    ar.roll = mix(down, ar.roll, 0.16F);
                    fl.pitch = mix(down, fl.pitch, -0.10F);
                    fr.pitch = mix(down, fr.pitch, -0.05F);
                    head.pivotY += 4.25F * down;
                    head.pitch = mix(down, head.pitch, 0.30F);
                    head.yaw *= rises;
                }
            }
            // by light there is nothing under the hat, and nothing in the cuffs
            boolean empty = wakes < 0.30F;
            head.hidden = empty;
            jaw.visible = !empty;
            hl.visible = hr.visible = !empty;
            f.draw(m, to, SKIN, light, overlay);
            if (!empty && e.has(Wear.HAT) && !e.funny()) {
                boolean blinks = age % 130.0F < 4.0F;
                float g = blinks ? 0.0F : wakes;
                f.draw(m, to.getBuffer(RenderLayer.getEyes(GLOW)), Look.BRIGHT, OverlayTexture.DEFAULT_UV, g, g, g, 1.0F);
            }
        }

        @Override
        protected int getBlockLight(SitterEntity e, net.minecraft.util.math.BlockPos pos) {
            // (as he sits he is lit as the seat of the chair is, and not as what is behind its back)
            return super.getBlockLight(e, pos);
        }

        @Override
        public Identifier getTexture(SitterEntity e) {
            return SKIN;
        }
    }

    // ------------------------------------------------------------------ the hand
    static final class Fist extends Creatures.Body<HandEntity> {
        static final Identifier SKIN = Look.skin("hand");

        Fist(EntityRendererFactory.Context ctx) {
            super(ctx, "hand", 0.9F);
        }

        @Override
        void draw(HandEntity e, float delta, MatrixStack m, VertexConsumerProvider to, int light, int overlay) {
            float up = Look.ease(MathHelper.lerp(delta, e.upWas, e.up)), age = e.age + delta, shut = Look.ease(MathHelper.lerp(delta, e.shutsWas, e.shuts));
            boolean glove = e.how() == 0 && up < 0.5F;
            Vec3d at = Rooms.local(e.getLerpedPos(delta));
            // how much of its arm there is between here and the dark: it comes from well under the bed
            double back = Math.max(0.0, e.bodyYaw < -45.0F && e.bodyYaw > -135.0F ? at.x - (Room.BED_X1 - 9.0) : Room.BED_Z0 + 9.0 - at.z);
            Look.stand(m);
            Look.Form f = this.form.rest();
            ModelPart palm = f.part("palm"), arm = f.part("arm");
            arm.visible = false;
            fingers(f, "", age, shut, glove ? 0.0F : 1.0F, e.how() == 1 ? 1.0F : 0.25F);
            float s = 0.98F * e.size();
            m.push();
            m.translate(0.0F, 1.5F, 0.0F);
            m.scale(s, s, s);
            m.translate(0.0F, -1.5F, 0.0F);
            if (glove) {
                // it lies there empty, as flat as a glove is
                palm.yScale = 0.42F;
                palm.pivotY += 3.0F;
                palm.yaw = 0.22F;
            } else {
                palm.pivotY -= 1.5F + 1.2F * MathHelper.sin(age * 0.31F) * (1.0F - shut);
                palm.pitch = 0.10F - 0.05F * MathHelper.sin(age * 0.16F);
                palm.yaw = 0.06F * MathHelper.sin(age * 0.13F);
            }
            f.draw(m, to, SKIN, light, overlay);
            if (!glove) {
                palm.visible = false;
                arm.visible = true;
                int n = (int)Math.min(18, Math.ceil(back / s * 1.28));
                for (int i = 0; i < n; i++) {
                    // it is thicker the farther in one sees it, and goes up and down a little, like something that breathes
                    // (the ends of its hair hang over the piece before it)
                    arm.pivotZ = 12.0F + i * 12.5F;
                    arm.pivotX = 1.4F * MathHelper.sin(age * 0.09F - i * 0.7F);
                    arm.pivotY = 15.0F + 0.8F * MathHelper.sin(age * 0.12F - i * 0.9F);
                    arm.xScale = arm.yScale = 0.88F + i * 0.045F;
                    f.draw(m, to, SKIN, light, overlay);
                }
            }
            m.pop();
        }

        /** How the fingers of a hand are held: {@code shut}, how far they are closed; {@code live}, whether there is anybody in it; {@code walks}, how much they go about. */
        static void fingers(Look.Form f, String under, float age, float shut, float live, float walks) {
            for (int j = 0; j < 4; j++) {
                ModelPart near = f.part(under + "palm/finger" + j), far = f.part(under + "palm/finger" + j + "/mid" + j), claw = f.part(under + "palm/finger" + j + "/mid" + j + "/claw" + j);
                float taps = MathHelper.sin(age * 0.62F + j * 1.5F);
                near.pitch += live * (-0.34F + walks * 0.24F * taps) * (1.0F - shut) + 0.95F * shut;
                far.pitch += live * (0.42F - walks * 0.16F * taps) * (1.0F - shut) + 1.05F * shut;
                claw.visible = live > 0.0F;
                if (live <= 0.0F) {
                    near.pitch = 0.03F;
                    far.pitch = 0.04F * j;
                }
            }
            ModelPart thumb = f.part(under + "palm/thumb"), top = f.part(under + "palm/thumb/thumb2");
            thumb.pitch += live * 0.10F * MathHelper.sin(age * 0.4F) * (1.0F - shut);
            thumb.yaw += 0.55F * shut;
            top.yaw += 0.75F * shut;
            f.part(under + "palm/thumb/thumb2/clawt").visible = live > 0.0F;
        }

        @Override
        public Identifier getTexture(HandEntity e) {
            return SKIN;
        }
    }
}
