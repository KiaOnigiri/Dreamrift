package com.windykindy49.dreamrift.quiet.client;

import com.windykindy49.dreamrift.quiet.entity.ChillEntity;
import com.windykindy49.dreamrift.quiet.entity.DawnChickEntity;
import com.windykindy49.dreamrift.quiet.entity.MothEntity;
import com.windykindy49.dreamrift.quiet.entity.SnailEntity;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** Those who come for things, and who comes out of an egg: how they move, and how they are drawn. */
final class ThingFolk {
    private static final float DEG = 0.017453292F;

    private ThingFolk() {
    }

    /** What their forms have in common: every part begins as it is built, and is turned from there. */
    private abstract static class Body<E extends LivingEntity> extends EntityModel<E> {
        final ModelPart root;
        float delta;

        Body(ModelPart root) {
            super(RenderLayer::getEntityCutoutNoCull);
            this.root = root;
        }

        ModelPart at(String way) {
            ModelPart p = this.root;
            for (String n : way.split("/")) {
                p = p.getChild(n);
            }
            return p;
        }

        void anew() {
            this.root.traverse().forEach(ModelPart::resetTransform);
        }

        @Override
        public void animateModel(E e, float limbAngle, float limbDistance, float tickDelta) {
            this.delta = tickDelta;
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float r, float g, float b, float a) {
            this.root.render(matrices, vertices, light, overlay, r, g, b, a);
        }

        static void turn(ModelPart p, float pitch, float yaw, float roll) {
            p.pitch += pitch * DEG;
            p.yaw += yaw * DEG;
            p.roll += roll * DEG;
        }
    }

    // ------------------------------------------------------------------------------------------------ the Chill

    static final class ChillModel extends Body<ChillEntity> {
        private final ModelPart hips, torso, sheet, head, jaw, thighL, thighR, shinL, shinR, armL, armR, foreL, foreR;

        ChillModel(ModelPart root) {
            super(root);
            this.hips = this.at("hips");
            this.torso = this.hips.getChild("torso");
            this.sheet = this.torso.getChild("sheet");
            this.head = this.torso.getChild("head");
            this.jaw = this.head.getChild("jaw");
            this.thighL = this.hips.getChild("thigh_l");
            this.thighR = this.hips.getChild("thigh_r");
            this.shinL = this.thighL.getChild("shin_l");
            this.shinR = this.thighR.getChild("shin_r");
            this.armL = this.torso.getChild("arm_l");
            this.armR = this.torso.getChild("arm_r");
            this.foreL = this.armL.getChild("fore_l");
            this.foreR = this.armR.getChild("fore_r");
        }

        @Override
        public void setAngles(ChillEntity e, float limbAngle, float limbDistance, float t, float headYaw, float headPitch) {
            this.anew();
            float kneels = ease(MathHelper.lerp(this.delta, e.kneelsBefore, e.kneels)), basks = MathHelper.lerp(this.delta, e.basksBefore, e.basks), warm = ease(MathHelper.lerp(this.delta, e.warmBefore, e.warm));
            float cold = 1.0F - warm, shake = ChillEntity.shake(t, e.getId()) * cold * (1.0F - 0.45F * basks), other = ChillEntity.shake(t + 1.3F, e.getId() + 3) * cold;
            float far = Math.min(1.0F, limbDistance * 1.6F), step = MathHelper.sin(limbAngle * 1.1F) * far, lift = MathHelper.cos(limbAngle * 1.1F) * far;
            // he shuffles: his knees never quite come apart, and knock together
            turn(this.thighL, step * 26.0F, 0.0F, other * 2.2F);
            turn(this.thighR, -step * 26.0F, 0.0F, -other * 2.2F);
            turn(this.shinL, Math.max(0.0F, lift) * 24.0F, 0.0F, -other * 1.2F);
            turn(this.shinR, Math.max(0.0F, -lift) * 24.0F, 0.0F, other * 1.2F);
            this.hips.pivotY += MathHelper.abs(step) * 0.35F;
            turn(this.hips, 0.0F, step * 4.0F, shake * 0.6F);
            turn(this.torso, shake * 0.8F + MathHelper.sin(t * 0.21F) * 1.2F, -step * 3.0F, other * 0.6F);
            // on his knees by whatever is warm, with both arms about it, or held out to it
            this.hips.pivotY += 6.0F * kneels;
            this.hips.pivotZ += 2.0F * kneels;
            turn(this.thighL, -66.0F * kneels, 0.0F, 8.0F * kneels);
            turn(this.thighR, -66.0F * kneels, 0.0F, -8.0F * kneels);
            turn(this.shinL, 92.0F * kneels, 0.0F, 0.0F);
            turn(this.shinR, 92.0F * kneels, 0.0F, 0.0F);
            float out = kneels * basks, rub = MathHelper.sin(t * 0.9F) * cold;
            turn(this.armL, -26.0F * kneels - 40.0F * out + rub * 1.6F, 0.0F, -6.0F * kneels - shake);
            turn(this.armR, -26.0F * kneels - 40.0F * out - rub * 1.6F, 0.0F, 6.0F * kneels - shake);
            turn(this.foreL, 50.0F * kneels + 22.0F * out + rub * 5.0F * (1.0F - kneels), -34.0F * kneels - 28.0F * out, 0.0F);
            turn(this.foreR, 50.0F * kneels + 22.0F * out - rub * 5.0F * (1.0F - kneels), 34.0F * kneels + 28.0F * out, 0.0F);
            // teeth: by fits and starts
            float burst = MathHelper.clamp(MathHelper.sin(t * 0.13F + e.getId()) * 2.0F + 0.9F, 0.0F, 1.0F) * cold;
            this.jaw.pivotY += (0.5F + 0.5F * MathHelper.sin(t * 2.6F)) * burst;
            turn(this.head, MathHelper.clamp(headPitch, -30.0F, 40.0F) * 0.6F + shake * 1.4F + 8.0F * kneels, MathHelper.clamp(headYaw, -55.0F, 55.0F) * 0.8F + other * 1.6F, shake * 1.2F);
            // the sheet is stiff: it swings in one piece
            turn(this.sheet, step * 2.0F + MathHelper.sin(t * 0.17F) * 1.2F, 0.0F, 0.0F);
            // and once he has something about his shoulders that is warm he stands up straight
            turn(this.torso, -24.0F * warm - MathHelper.sin(t * 0.12F) * 1.5F * warm, 0.0F, 0.0F);
            turn(this.head, 14.0F * warm, 0.0F, MathHelper.sin(t * 0.12F) * 4.0F * warm);
            turn(this.thighL, 9.0F * warm, 0.0F, 0.0F);
            turn(this.thighR, 9.0F * warm, 0.0F, 0.0F);
            turn(this.shinL, -12.0F * warm, 0.0F, 0.0F);
            turn(this.shinR, -12.0F * warm, 0.0F, 0.0F);
        }
    }

    static float ease(float f) {
        return f * f * (3.0F - 2.0F * f);
    }

    static final class ChillRenderer extends MobEntityRenderer<ChillEntity, ChillModel> {
        private static final Identifier SKIN = QuietRenderers.skin("chill"), RUG = QuietRenderers.skin("chill_rug");

        ChillRenderer(EntityRendererFactory.Context context) {
            super(context, new ChillModel(context.getPart(QuietRenderers.CHILL)), 0.36F);
            // the rug somebody has given him, over the frozen sheet
            this.addFeature(new FeatureRenderer<>(this) {
                @Override
                public void render(MatrixStack matrices, VertexConsumerProvider consumers, int light, ChillEntity e, float limbAngle, float limbDistance, float tickDelta, float t, float headYaw, float headPitch) {
                    if (e.rug() >= 0) {
                        float[] c = DyeColor.byId(e.rug()).getColorComponents();
                        this.getContextModel().render(matrices, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(RUG)), light, OverlayTexture.DEFAULT_UV, c[0], c[1], c[2], 1.0F);
                    }
                }
            });
        }

        @Override
        public Identifier getTexture(ChillEntity e) {
            return SKIN;
        }

        @Override
        protected float getLyingAngle(ChillEntity e) {
            return 0.0F;
        }

        /** Ice has a little light of its own by night. */
        @Override
        protected int getBlockLight(ChillEntity e, BlockPos pos) {
            return Math.max(5, super.getBlockLight(e, pos));
        }
    }

    // ------------------------------------------------------------------------------------------------ the moth

    static final class MothModel extends Body<MothEntity> {
        private final ModelPart body, head, tongue, hornL, hornR, napkin, belly, wingL, wingR, hindL, hindR;
        private final ModelPart[] legs = new ModelPart[6];

        MothModel(ModelPart root) {
            super(root);
            this.body = this.at("body");
            this.head = this.body.getChild("head");
            this.tongue = this.head.getChild("tongue");
            this.hornL = this.head.getChild("horn_l");
            this.hornR = this.head.getChild("horn_r");
            this.napkin = this.body.getChild("napkin");
            this.belly = this.body.getChild("belly");
            this.wingL = this.body.getChild("wing_l");
            this.wingR = this.body.getChild("wing_r");
            this.hindL = this.body.getChild("hind_l");
            this.hindR = this.body.getChild("hind_r");
            for (int i = 0; i < 6; i++) {
                this.legs[i] = this.body.getChild("leg" + i / 2 + (i % 2 == 0 ? "_l" : "_r"));
            }
        }

        @Override
        public void setAngles(MothEntity e, float limbAngle, float limbDistance, float t, float headYaw, float headPitch) {
            this.anew();
            float folds = ease(MathHelper.lerp(this.delta, e.foldsBefore, e.folds)), lies = MathHelper.lerp(this.delta, e.liesBefore, e.lies), fed = MathHelper.lerp(this.delta, e.fedBefore, e.fed), beat = MathHelper.lerp(this.delta, e.beatBefore, e.beat),
                roll = MathHelper.lerp(this.delta, e.rollBefore, e.roll);
            boolean asleep = com.windykindy49.dreamrift.core.Slumber.sleeps(e), dead = e.deathTime > 0;
            float air = Math.max(0.0F, 1.0F - folds - lies);
            // every beat lifts it, and between two it drops
            float up = MathHelper.sin(beat), lag = MathHelper.sin(beat - 0.7F);
            this.body.pivotY += (-1.4F * up - 1.0F) * air + 2.0F * folds + 5.0F * lies;
            turn(this.body, (-14.0F + 5.0F * lag) * air + 9.0F * folds, 0.0F, roll * air + 180.0F * lies + MathHelper.sin(t * 0.9F) * 4.0F * lies);
            float flat = dead ? 0.35F : 1.0F;
            float spread = 14.0F + up * 48.0F, after = 8.0F + lag * 40.0F;
            turn(this.wingL, 8.0F * folds, 6.0F * air - 58.0F * folds + 6.0F * lies, -spread * air * flat + 24.0F * folds - (12.0F + up * 9.0F) * lies);
            turn(this.wingR, 8.0F * folds, -6.0F * air + 58.0F * folds - 6.0F * lies, spread * air * flat - 24.0F * folds + (12.0F + up * 9.0F) * lies);
            turn(this.hindL, 0.0F, -14.0F * air - 52.0F * folds, -after * air * flat + 14.0F * folds - (8.0F + lag * 7.0F) * lies);
            turn(this.hindR, 0.0F, 14.0F * air + 52.0F * folds, after * air * flat - 14.0F * folds + (8.0F + lag * 7.0F) * lies);
            // at table: the head goes down to it again and again, the feelers go over it
            float bite = asleep ? 0.0F : folds * (0.5F + 0.5F * MathHelper.sin(t * 0.7F));
            turn(this.head, 20.0F * folds + 9.0F * bite - 10.0F * air, MathHelper.sin(t * 0.13F) * 7.0F, 0.0F);
            this.tongue.yScale = 0.35F * air + 0.35F * lies + folds * (0.6F + 0.5F * bite);
            turn(this.hornL, MathHelper.sin(t * 0.6F) * 5.0F + 16.0F * folds, MathHelper.sin(t * 0.37F) * 5.0F, 0.0F);
            turn(this.hornR, MathHelper.sin(t * 0.6F + 0.8F) * 5.0F + 16.0F * folds, MathHelper.sin(t * 0.41F) * 5.0F, 0.0F);
            turn(this.napkin, (8.0F + up * 10.0F) * air + 6.0F * folds, 0.0F, MathHelper.sin(t * 0.4F) * 3.0F);
            // what it has eaten one sees
            this.belly.xScale = this.belly.yScale = 1.0F + fed * 0.5F + bite * 0.03F;
            this.belly.zScale = 1.0F + fed * 0.12F;
            turn(this.belly, (-12.0F - fed * 14.0F + lag * 5.0F) * air + 10.0F * folds + MathHelper.sin(t * 0.2F) * 2.0F, 0.0F, 0.0F);
            for (int i = 0; i < 6; i++) {
                float s = i % 2 == 0 ? 1.0F : -1.0F, kick = MathHelper.sin(t * 1.3F + i * 2.1F) * lies, sway = MathHelper.sin(beat * 0.5F + i) * 7.0F * air;
                turn(this.legs[i], kick * 16.0F, 0.0F, -s * (sway + 14.0F * folds + kick * 26.0F - (dead ? 40.0F : 12.0F * lies)));
            }
        }
    }

    static final class MothRenderer extends MobEntityRenderer<MothEntity, MothModel> {
        private static final Identifier SKIN = QuietRenderers.skin("moth");

        MothRenderer(EntityRendererFactory.Context context) {
            super(context, new MothModel(context.getPart(QuietRenderers.MOTH)), 0.42F);
        }

        @Override
        public Identifier getTexture(MothEntity e) {
            return SKIN;
        }

        @Override
        protected int getBlockLight(MothEntity e, BlockPos pos) {
            return Math.max(5, super.getBlockLight(e, pos));
        }
    }

    // ------------------------------------------------------------------------------------------------ the snail

    static final class SnailModel extends Body<SnailEntity> {
        private final ModelPart rear, tip, mid, fore, neck, head, stalkL, stalkR, eyeL, eyeR, shell, house, shutL, shutR;
        float in;

        SnailModel(ModelPart root) {
            super(root);
            this.rear = this.at("rear");
            this.tip = this.rear.getChild("tip");
            this.mid = this.at("mid");
            this.fore = this.at("fore");
            this.neck = this.fore.getChild("neck");
            this.head = this.neck.getChild("head");
            this.stalkL = this.head.getChild("stalk_l");
            this.stalkR = this.head.getChild("stalk_r");
            this.eyeL = this.stalkL.getChild("eye_l");
            this.eyeR = this.stalkR.getChild("eye_r");
            this.shell = this.at("shell");
            this.house = this.shell.getChild("house");
            this.shutL = this.house.getChild("shut_l");
            this.shutR = this.house.getChild("shut_r");
        }

        @Override
        public void setAngles(SnailEntity e, float limbAngle, float limbDistance, float t, float headYaw, float headPitch) {
            this.anew();
            this.in = MathHelper.lerp(this.delta, e.inBefore, e.in);
            float in = ease(this.in), out = 1.0F - in, eats = MathHelper.lerp(this.delta, e.eatsBefore, e.eats) * out, crept = MathHelper.lerp(this.delta, e.creptBefore, e.crept), over = MathHelper.lerp(this.delta, e.overBefore, e.over);
            // a wave runs along its foot, from behind to the front, and the house rocks after it
            float w = MathHelper.sin(crept * 1.7F), w2 = MathHelper.sin(crept * 1.7F - 1.2F), w3 = MathHelper.sin(crept * 1.7F - 2.4F), breath = MathHelper.sin(t * 0.09F);
            this.fore.zScale = 1.0F + w * 0.10F * out;
            this.rear.zScale = 1.0F - w3 * 0.10F;
            this.mid.yScale = 1.0F + w2 * 0.05F;
            this.tip.yaw += MathHelper.sin(t * 0.07F) * 0.10F * out;
            turn(this.neck, w * 3.0F + breath * 2.0F + 24.0F * eats, MathHelper.sin(t * 0.05F) * 9.0F * (1.0F - eats) + MathHelper.clamp(headYaw, -30.0F, 30.0F) * 0.5F, 0.0F);
            float chews = MathHelper.sin(t * 0.52F) * eats;
            turn(this.head, 6.0F * eats + chews * 9.0F, 0.0F, chews * 2.0F);
            // each eye looks where it likes
            turn(this.stalkL, MathHelper.sin(t * 0.083F) * 11.0F - 12.0F * eats, 0.0F, MathHelper.sin(t * 0.061F + 1.0F) * 9.0F);
            turn(this.stalkR, MathHelper.sin(t * 0.071F + 2.0F) * 11.0F - 12.0F * eats, 0.0F, MathHelper.sin(t * 0.067F) * 9.0F);
            turn(this.eyeL, 0.0F, MathHelper.sin(t * 0.037F) * 34.0F, 0.0F);
            turn(this.eyeR, 0.0F, MathHelper.sin(t * 0.043F + 2.0F) * 34.0F, 0.0F);
            this.house.roll += w2 * 0.035F * out;
            this.shell.pitch += w * 0.02F;
            // and in it goes
            this.neck.pivotY -= in;
            this.neck.pivotZ += 7.0F * in;
            this.neck.zScale = 1.0F - 0.3F * in;
            turn(this.neck, 24.0F * in, 0.0F, 0.0F);
            turn(this.head, -24.0F * in, 0.0F, 0.0F);
            this.stalkL.yScale = this.stalkR.yScale = 1.0F - 0.6F * in;
            turn(this.stalkL, 0.0F, 0.0F, -14.0F * in);
            turn(this.stalkR, 0.0F, 0.0F, 14.0F * in);
            this.fore.pivotZ += 4.0F * in;
            // (each length of it a little narrower than the one it goes into: in one plane they would flicker)
            this.fore.xScale = 1.0F - 0.02F * in;
            this.fore.yScale = 1.0F - 0.4F * in;
            this.fore.zScale *= 1.0F - 0.4F * in;
            this.rear.pivotZ -= 4.0F * in;
            this.rear.xScale = 1.0F - 0.04F * in;
            this.rear.yScale = 1.0F - 0.3F * in;
            this.rear.zScale *= 1.0F - 0.5F * in;
            this.mid.yScale *= 1.0F - 0.5F * in;
            this.shell.pivotY += 4.0F * in;
            this.shell.pitch *= out;
            float open = 160.0F * (1.0F - this.in);
            turn(this.shutL, 0.0F, open + MathHelper.sin(t * 0.08F) * 5.0F * out, 0.0F);
            turn(this.shutR, 0.0F, -open - MathHelper.sin(t * 0.08F + 1.0F) * 5.0F * out, 0.0F);
            if (over > 0.05F) {
                // on its back it feels about for the ground
                turn(this.neck, MathHelper.sin(t * 0.5F) * 16.0F * over, MathHelper.sin(t * 0.33F) * 20.0F * over, 0.0F);
                turn(this.tip, MathHelper.sin(t * 0.5F + 1.0F) * 16.0F * over, 0.0F, 0.0F);
            }
        }

        /** Only the windows, for the lamp behind them. */
        void windows(MatrixStack matrices, VertexConsumer vertices, float bright) {
            matrices.push();
            this.shell.rotate(matrices);
            this.shutL.visible = this.shutR.visible = false;
            this.house.render(matrices, vertices, 15728640, OverlayTexture.DEFAULT_UV, bright, bright, bright, 1.0F);
            this.shutL.visible = this.shutR.visible = true;
            matrices.pop();
        }
    }

    static final class SnailRenderer extends MobEntityRenderer<SnailEntity, SnailModel> {
        private static final Identifier SKIN = QuietRenderers.skin("snail");
        private static final RenderLayer GLOW = RenderLayer.getEyes(QuietRenderers.skin("snail_glow"));

        SnailRenderer(EntityRendererFactory.Context context) {
            super(context, new SnailModel(context.getPart(QuietRenderers.SNAIL)), 0.55F);
            this.addFeature(new FeatureRenderer<>(this) {
                @Override
                public void render(MatrixStack matrices, VertexConsumerProvider consumers, int light, SnailEntity e, float limbAngle, float limbDistance, float tickDelta, float t, float headYaw, float headPitch) {
                    float bright = (1.0F - this.getContextModel().in) * (0.86F + 0.10F * MathHelper.sin(t * 0.23F) + 0.04F * MathHelper.sin(t * 1.7F));
                    if (bright > 0.04F && e.deathTime <= 0) {
                        this.getContextModel().windows(matrices, consumers.getBuffer(GLOW), bright);
                    }
                }
            });
        }

        @Override
        public Identifier getTexture(SnailEntity e) {
            return SKIN;
        }

        @Override
        protected float getLyingAngle(SnailEntity e) {
            return 0.0F;
        }

        @Override
        protected void setupTransforms(SnailEntity e, MatrixStack matrices, float t, float bodyYaw, float delta) {
            super.setupTransforms(e, matrices, t, bodyYaw, delta);
            float over = MathHelper.lerp(delta, e.overBefore, e.over);
            if (over > 0.01F) {
                // over on its side, and it rocks there
                matrices.translate(0.0F, 0.42F * over, 0.0F);
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(over * (112.0F + 5.0F * MathHelper.sin(t * 0.35F))));
                matrices.translate(0.0F, -0.42F * over, 0.0F);
            }
            if (e.deathTime > 0) {
                // the house falls in
                float f = MathHelper.clamp((e.deathTime + delta) / 16.0F, 0.0F, 1.0F);
                matrices.scale(1.0F + f * 0.25F, 1.0F - f * 0.85F, 1.0F + f * 0.25F);
            }
        }

        @Override
        protected int getBlockLight(SnailEntity e, BlockPos pos) {
            return Math.max(5, super.getBlockLight(e, pos));
        }
    }

    // ------------------------------------------------------------------------------------------------ the chick

    static final class ChickModel extends Body<DawnChickEntity> {
        private final ModelPart body, head, beak, low, cap, wingL, wingR, legL, legR;

        ChickModel(ModelPart root) {
            super(root);
            this.body = this.at("body");
            this.head = this.body.getChild("head");
            this.beak = this.head.getChild("beak");
            this.low = this.head.getChild("low");
            this.cap = this.head.getChild("cap");
            this.wingL = this.body.getChild("wing_l");
            this.wingR = this.body.getChild("wing_r");
            this.legL = this.body.getChild("leg_l");
            this.legR = this.body.getChild("leg_r");
        }

        @Override
        public void setAngles(DawnChickEntity e, float limbAngle, float limbDistance, float t, float headYaw, float headPitch) {
            this.anew();
            float open = MathHelper.lerp(this.delta, e.openBefore, e.open), wings = MathHelper.lerp(this.delta, e.wingsBefore, e.wings), beats = e.beats(this.delta), far = Math.min(1.0F, limbDistance * 1.4F), step = MathHelper.sin(limbAngle * 1.6F) * far;
            boolean sits = e.isInSittingPose() || e.perch() != null;
            float breath = MathHelper.sin(t * 0.16F);
            this.legL.pitch += step * 0.95F;
            this.legR.pitch -= step * 0.95F;
            this.body.pivotY -= MathHelper.abs(MathHelper.cos(limbAngle * 1.6F)) * far * 0.6F;
            turn(this.body, far * 7.0F, 0.0F, step * 6.0F);
            this.body.yScale = 1.0F + breath * 0.02F;
            turn(this.head, MathHelper.clamp(headPitch, -40.0F, 40.0F) - far * 6.0F - 26.0F * open, MathHelper.clamp(headYaw, -75.0F, 75.0F), -step * 4.0F + MathHelper.sin(t * 0.043F) * 6.0F);
            // half an egg does not sit very firmly
            turn(this.cap, MathHelper.abs(step) * 5.0F + open * 6.0F, 0.0F, MathHelper.sin(t * 0.06F) * 2.0F + step * 7.0F);
            this.cap.pivotY -= open * 0.5F;
            turn(this.beak, -16.0F * open, 0.0F, 0.0F);
            turn(this.low, 36.0F * open, 0.0F, 0.0F);
            float up = wings * (30.0F + 72.0F * beats);
            turn(this.wingL, 0.0F, 0.0F, -up - breath * 2.0F);
            turn(this.wingR, 0.0F, 0.0F, up + breath * 2.0F);
            if (sits) {
                this.body.pivotY += 3.0F;
                this.legL.visible = this.legR.visible = false;
                this.body.xScale = 1.06F;
            } else {
                this.legL.visible = this.legR.visible = true;
            }
        }
    }

    static final class ChickRenderer extends MobEntityRenderer<DawnChickEntity, ChickModel> {
        private static final Identifier SKIN = QuietRenderers.skin("chick");
        private static final RenderLayer GLOW = RenderLayer.getEyes(QuietRenderers.skin("chick_glow"));

        ChickRenderer(EntityRendererFactory.Context context) {
            super(context, new ChickModel(context.getPart(QuietRenderers.CHICK)), 0.2F);
            // the sun in its throat: it swells when it sings
            this.addFeature(new FeatureRenderer<>(this) {
                @Override
                public void render(MatrixStack matrices, VertexConsumerProvider consumers, int light, DawnChickEntity e, float limbAngle, float limbDistance, float tickDelta, float t, float headYaw, float headPitch) {
                    float c = 0.5F + 0.12F * MathHelper.sin(t * 0.11F) + 0.4F * MathHelper.lerp(tickDelta, e.openBefore, e.open);
                    this.getContextModel().render(matrices, consumers.getBuffer(GLOW), 15728640, OverlayTexture.DEFAULT_UV, c, c, c, 1.0F);
                }
            });
        }

        @Override
        public Identifier getTexture(DawnChickEntity e) {
            return SKIN;
        }

        @Override
        protected int getBlockLight(DawnChickEntity e, BlockPos pos) {
            return Math.max(9, super.getBlockLight(e, pos));
        }

        /** On one's own head one does not see it: it would stand before one's eyes. */
        @Override
        public boolean shouldRender(DawnChickEntity e, net.minecraft.client.render.Frustum frustum, double x, double y, double z) {
            return !(e.perch() != null && e.perch() == this.dispatcher.camera.getFocusedEntity() && !this.dispatcher.camera.isThirdPerson()) && super.shouldRender(e, frustum, x, y, z);
        }
    }
}
