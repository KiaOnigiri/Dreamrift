package com.windykindy49.dreamrift.quiet.client;

import com.windykindy49.dreamrift.quiet.entity.MagpieEntity;
import com.windykindy49.dreamrift.quiet.entity.MoonMothEntity;
import com.windykindy49.dreamrift.quiet.entity.ThiefEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.ModelWithArms;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** The thieves, the magpie, and who comes out of a cocoon: how they move, and how they are drawn. */
final class MoreFolk {
    private static final float DEG = 0.017453292F;

    private MoreFolk() {
    }

    /** What their forms have in common: every part begins as it is built, and is turned from there. */
    private abstract static class Body<E extends LivingEntity> extends EntityModel<E> {
        final ModelPart root;
        float delta;

        Body(ModelPart root) {
            super(RenderLayer::getEntityCutoutNoCull);
            this.root = root;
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

    // ------------------------------------------------------------------------------------------------ the thieves

    static final class ThiefModel extends Body<ThiefEntity> implements ModelWithArms {
        private final ModelPart body, head, tail, armL, armR, legL, legR;

        ThiefModel(ModelPart root) {
            super(root);
            this.body = root.getChild("body");
            this.head = this.body.getChild("head");
            this.tail = this.head.getChild("tail");
            this.armL = this.body.getChild("arm_l");
            this.armR = this.body.getChild("arm_r");
            this.legL = root.getChild("leg_l");
            this.legR = root.getChild("leg_r");
        }

        @Override
        public void setAngles(ThiefEntity e, float limbAngle, float limbDistance, float t, float headYaw, float headPitch) {
            this.anew();
            float reaches = MathHelper.lerp(this.delta, e.reachesBefore, e.reaches), stoops = MathHelper.lerp(this.delta, e.stoopsBefore, e.stoops), far = Math.min(1.0F, limbDistance * 2.2F);
            boolean runs = e.state() == ThiefEntity.RUNS_OFF;
            // on tiptoe he lifts his feet as high as they go, one after the other, and looks about him; laden he only runs
            float step = MathHelper.sin(limbAngle * (runs ? 1.7F : 1.15F)) * far, other = MathHelper.cos(limbAngle * (runs ? 1.7F : 1.15F)) * far, high = runs ? 34.0F : 52.0F;
            turn(this.legL, -Math.max(0.0F, step) * high + Math.min(0.0F, step) * -24.0F, 0.0F, 0.0F);
            turn(this.legR, Math.min(0.0F, step) * high + Math.max(0.0F, step) * 24.0F, 0.0F, 0.0F);
            this.legL.pivotY -= Math.max(0.0F, step) * 1.2F;
            this.legR.pivotY -= Math.max(0.0F, -step) * 1.2F;
            float bob = Math.abs(other) * (runs ? 0.9F : 0.6F);
            this.body.pivotY += 0.4F - bob + stoops * 0.8F;
            turn(this.body, 12.0F * far * (1.0F - stoops) + 26.0F * stoops + (runs ? 8.0F * far : 0.0F), 0.0F, step * 3.0F);
            float looks = runs ? 0.0F : MathHelper.sin(t * 0.11F + e.getId()) * 26.0F * (1.0F - stoops);
            turn(this.head, MathHelper.clamp(headPitch, -30.0F, 30.0F) * 0.5F - 11.0F * far - 14.0F * stoops, MathHelper.clamp(headYaw, -50.0F, 50.0F) * 0.6F + looks, 0.0F);
            turn(this.tail, 14.0F * far + 6.0F * MathHelper.sin(t * 0.3F) * far, 0.0F, -step * 9.0F);
            // whatever he has in his hands he has before him, in both of them
            float digs = MathHelper.sin(t * 0.55F) * stoops;
            turn(this.armR, -34.0F - 46.0F * reaches + digs * 16.0F, -10.0F * reaches, 4.0F);
            turn(this.armL, -30.0F - 46.0F * reaches + digs * 16.0F, 16.0F * reaches, -4.0F);
        }

        @Override
        public void setArmAngle(Arm arm, MatrixStack matrices) {
            this.root.rotate(matrices);
            this.body.rotate(matrices);
            (arm == Arm.LEFT ? this.armL : this.armR).rotate(matrices);
            // (his arms are short)
            matrices.translate(0.0F, -0.20F, 0.0F);
        }
    }

    static final class ThiefRenderer extends MobEntityRenderer<ThiefEntity, ThiefModel> {
        private static final Identifier SOOT = QuietRenderers.skin("thief_0"), SAND = QuietRenderers.skin("thief_1");

        ThiefRenderer(EntityRendererFactory.Context context) {
            super(context, new ThiefModel(context.getPart(QuietRenderers.THIEF)), 0.28F);
            this.addFeature(new HeldItemFeatureRenderer<>(this, context.getHeldItemRenderer()));
        }

        @Override
        public Identifier getTexture(ThiefEntity e) {
            return e.kind() == 1 ? SAND : SOOT;
        }
    }

    // ------------------------------------------------------------------------------------------------ the magpie

    static final class MagpieModel extends Body<MagpieEntity> {
        private final ModelPart body, head, tail, wingL, wingR, legL, legR;

        MagpieModel(ModelPart root) {
            super(root);
            this.body = root.getChild("body");
            this.head = this.body.getChild("head");
            this.tail = this.body.getChild("tail");
            this.wingL = this.body.getChild("wing_l");
            this.wingR = this.body.getChild("wing_r");
            this.legL = this.body.getChild("leg_l");
            this.legR = this.body.getChild("leg_r");
        }

        @Override
        public void setAngles(MagpieEntity e, float limbAngle, float limbDistance, float t, float headYaw, float headPitch) {
            this.anew();
            float folds = MathHelper.lerp(this.delta, e.foldsBefore, e.folds), flies = 1.0F - folds, beat = MathHelper.lerp(this.delta, e.beatBefore, e.beat), pecks = MathHelper.lerp(this.delta, e.pecksBefore, e.pecks);
            float flap = MathHelper.sin(beat);
            turn(this.body, -14.0F * folds + 52.0F * pecks * folds, 0.0F, MathHelper.lerp(this.delta, e.rollBefore, e.roll) * flies);
            this.body.pivotY += flap * 0.7F * flies;
            turn(this.wingL, 0.0F, 0.0F, (-88.0F + flap * 44.0F) * flies - 3.0F * folds);
            turn(this.wingR, 0.0F, 0.0F, (88.0F - flap * 44.0F) * flies + 3.0F * folds);
            // it cocks its head, now to one side and now to the other; and the tail goes up when the head goes down
            float cocks = MathHelper.sin(t * 0.17F + e.getId()) > 0.0F ? 22.0F : -22.0F;
            turn(this.head, 14.0F * folds + 30.0F * pecks * folds, 0.0F, cocks * folds * (1.0F - pecks));
            turn(this.tail, -10.0F * folds - 26.0F * pecks * folds + flap * 5.0F * flies, 0.0F, 0.0F);
            turn(this.legL, 78.0F * flies + 14.0F * folds, 0.0F, 0.0F);
            turn(this.legR, 78.0F * flies + 14.0F * folds, 0.0F, 0.0F);
        }

        void beak(MatrixStack matrices) {
            this.root.rotate(matrices);
            this.body.rotate(matrices);
            this.head.rotate(matrices);
        }
    }

    static final class MagpieRenderer extends MobEntityRenderer<MagpieEntity, MagpieModel> {
        private static final Identifier SKIN = QuietRenderers.skin("magpie");

        MagpieRenderer(EntityRendererFactory.Context context) {
            super(context, new MagpieModel(context.getPart(QuietRenderers.MAGPIE)), 0.22F);
            // what it has got hold of, in its beak
            this.addFeature(new FeatureRenderer<>(this) {
                @Override
                public void render(MatrixStack matrices, VertexConsumerProvider consumers, int light, MagpieEntity e, float limbAngle, float limbDistance, float tickDelta, float t, float headYaw, float headPitch) {
                    ItemStack has = e.getMainHandStack();
                    if (has.isEmpty()) {
                        return;
                    }
                    matrices.push();
                    this.getContextModel().beak(matrices);
                    matrices.translate(0.0F, -0.02F, -0.30F);
                    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90.0F));
                    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
                    matrices.scale(0.34F, 0.34F, 0.34F);
                    MinecraftClient.getInstance().getItemRenderer().renderItem(has, ModelTransformationMode.FIXED, light, OverlayTexture.DEFAULT_UV, matrices, consumers, e.getWorld(), e.getId());
                    matrices.pop();
                }
            });
        }

        @Override
        public Identifier getTexture(MagpieEntity e) {
            return SKIN;
        }
    }

    // ------------------------------------------------------------------------------------------------ who comes out of a cocoon

    static class MoonMothModel extends Body<MoonMothEntity> {
        private final ModelPart body, head, tail, feelerL, feelerR, foreL, foreR, hindL, hindR;

        MoonMothModel(ModelPart root) {
            super(root);
            this.body = root.getChild("body");
            this.head = this.body.getChild("head");
            this.tail = this.body.getChild("tail");
            this.feelerL = this.head.getChild("feeler_l");
            this.feelerR = this.head.getChild("feeler_r");
            this.foreL = this.body.getChild("fore_l");
            this.foreR = this.body.getChild("fore_r");
            this.hindL = this.body.getChild("hind_l");
            this.hindR = this.body.getChild("hind_r");
        }

        @Override
        public void setAngles(MoonMothEntity e, float limbAngle, float limbDistance, float t, float headYaw, float headPitch) {
            this.anew();
            float folds = MathHelper.lerp(this.delta, e.foldsBefore, e.folds), flies = 1.0F - folds, beat = MathHelper.lerp(this.delta, e.beatBefore, e.beat);
            float up = MathHelper.sin(beat), late = MathHelper.sin(beat - 0.7F), rest = MathHelper.sin(t * 0.045F) * 3.0F;
            // the fore wings go first, and the others come after them; shut, they stand up over its back, and move a little when it breathes
            float fore = (4.0F + 42.0F * up) * flies + (77.0F + rest) * folds, hind = (2.0F + 34.0F * late) * flies + (73.0F + rest) * folds;
            turn(this.foreL, 0.0F, 4.0F * flies, -fore);
            turn(this.foreR, 0.0F, -4.0F * flies, fore);
            turn(this.hindL, -3.0F * flies - late * 7.0F * flies, 0.0F, -hind);
            turn(this.hindR, -3.0F * flies - late * 7.0F * flies, 0.0F, hind);
            this.body.pivotY += (-1.6F * up) * flies + 2.5F * folds;
            turn(this.body, (float)MathHelper.clamp((e.getY() - e.prevY) * -90.0, -32.0, 24.0) * flies, 0.0F, MathHelper.lerp(this.delta, e.rollBefore, e.roll) * flies);
            turn(this.tail, 5.0F * late * flies + 6.0F * folds, 0.0F, 0.0F);
            turn(this.head, MathHelper.clamp(headPitch, -20.0F, 20.0F) * 0.4F, MathHelper.clamp(headYaw, -35.0F, 35.0F) * 0.5F * folds, 0.0F);
            float feels = MathHelper.sin(t * 0.09F) * 5.0F;
            turn(this.feelerL, -8.0F, 0.0F, -20.0F - feels);
            turn(this.feelerR, -8.0F, 0.0F, 20.0F + feels);
        }

        /** Its wings are no larger than leaves when it has only just come out. */
        void grown(float much) {
            for (ModelPart p : new ModelPart[]{this.foreL, this.foreR, this.hindL, this.hindR}) {
                p.xScale = p.zScale = much;
            }
        }
    }

    static final class MoonMothRenderer extends MobEntityRenderer<MoonMothEntity, MoonMothModel> {
        private static final Identifier SKIN = QuietRenderers.skin("moon_moth");

        MoonMothRenderer(EntityRendererFactory.Context context) {
            super(context, new MoonMothModel(context.getPart(QuietRenderers.MOON_MOTH)) {
                @Override
                public void setAngles(MoonMothEntity e, float limbAngle, float limbDistance, float t, float headYaw, float headPitch) {
                    super.setAngles(e, limbAngle, limbDistance, t, headYaw, headPitch);
                    float f = e.age < 160 && e.hatching() ? MathHelper.lerp(this.delta, e.freshBefore, e.fresh) : 1.0F;
                    this.grown(0.25F + 0.75F * f * f * (3.0F - 2.0F * f));
                }
            }, 0.6F);
        }

        @Override
        public Identifier getTexture(MoonMothEntity e) {
            return SKIN;
        }

        /** (It is drawn half as large again as it is told, as whatever is large is.) */
        @Override
        protected void scale(MoonMothEntity e, MatrixStack matrices, float amount) {
            matrices.scale(1.5F, 1.5F, 1.5F);
        }

        /** There is a little of the moon in its wings. */
        @Override
        protected int getBlockLight(MoonMothEntity e, BlockPos pos) {
            return Math.max(6, super.getBlockLight(e, pos));
        }
    }
}
