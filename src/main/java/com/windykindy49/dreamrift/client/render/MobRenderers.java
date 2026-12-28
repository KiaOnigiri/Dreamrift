package com.windykindy49.dreamrift.client.render;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.client.model.DreamMothModel;
import com.windykindy49.dreamrift.client.model.DrowserModel;
import com.windykindy49.dreamrift.client.model.SleeplessModel;
import com.windykindy49.dreamrift.entity.DreamMothEntity;
import com.windykindy49.dreamrift.entity.DrowserEntity;
import com.windykindy49.dreamrift.entity.SleeplessEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.EyesFeatureRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

/** The renderers of the creatures that have a model of their own. */
public final class MobRenderers {
    private MobRenderers() {
    }

    public static class Moth extends MobEntityRenderer<DreamMothEntity, DreamMothModel> {
        private static final Identifier TEXTURE = Dreamrift.id("textures/entity/dream_moth.png");

        public Moth(EntityRendererFactory.Context context) {
            super(context, new DreamMothModel(context.getPart(DreamMothModel.LAYER)), 0.12F);
        }

        @Override
        public Identifier getTexture(DreamMothEntity entity) {
            return TEXTURE;
        }

        @Override
        protected int getBlockLight(DreamMothEntity entity, BlockPos pos) {
            return 15;
        }
    }

    public static class Drowser extends MobEntityRenderer<DrowserEntity, DrowserModel> {
        private static final Identifier TEXTURE = Dreamrift.id("textures/entity/drowser.png");
        private static final RenderLayer GLOW = RenderLayer.getEyes(Dreamrift.id("textures/entity/drowser_glow.png"));
        private static final RenderLayer ROUSED = RenderLayer.getEyes(Dreamrift.id("textures/entity/drowser_glow_roused.png"));

        public Drowser(EntityRendererFactory.Context context) {
            super(context, new DrowserModel(context.getPart(DrowserModel.LAYER)), 0.3F);
            // asleep by its sleeper, two closed lids with the light behind them; roused, two wide eyes
            this.addFeature(new net.minecraft.client.render.entity.feature.FeatureRenderer<DrowserEntity, DrowserModel>(this) {
                @Override
                public void render(MatrixStack matrices, net.minecraft.client.render.VertexConsumerProvider vertexConsumers, int light, DrowserEntity entity, float limbAngle, float limbDistance,
                                   float tickDelta, float animationProgress, float headYaw, float headPitch) {
                    net.minecraft.client.render.VertexConsumer buf = vertexConsumers.getBuffer(entity.hurtTime > 0 || entity.isAttacking() ? ROUSED : GLOW);
                    this.getContextModel().render(matrices, buf, 15728640, net.minecraft.client.render.OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
                }
            });
        }

        @Override
        public Identifier getTexture(DrowserEntity entity) {
            return TEXTURE;
        }

        @Override
        protected void scale(DrowserEntity entity, MatrixStack matrices, float amount) {
            // by a sleeper it is a round little cloud; roused, it draws itself up
            float tall = entity.hurtTime > 0 || entity.isAttacking() ? 1.35F : 1.0F;
            matrices.scale(1.0F, tall, 1.0F);
        }

        @Override
        protected int getBlockLight(DrowserEntity entity, BlockPos pos) {
            return Math.max(8, super.getBlockLight(entity, pos));
        }
    }

    public static class Sleepless extends MobEntityRenderer<SleeplessEntity, SleeplessModel> {
        private static final Identifier TEXTURE = Dreamrift.id("textures/entity/sleepless.png"), TOY = Dreamrift.id("textures/entity/sleepless_toy.png");
        private static final RenderLayer EYES = RenderLayer.getEyes(Dreamrift.id("textures/entity/sleepless_eyes.png")), TOY_EYES = RenderLayer.getEyes(Dreamrift.id("textures/entity/sleepless_toy_eyes.png"));
        private final SleeplessModel own, toy;

        public Sleepless(EntityRendererFactory.Context context) {
            super(context, new SleeplessModel(context.getPart(SleeplessModel.LAYER)), 0.4F);
            this.own = this.model;
            this.toy = new SleeplessModel(context.getPart(SleeplessModel.TOY));
            this.addFeature(new EyesFeatureRenderer<>(this) {
                @Override
                public RenderLayer getEyesTexture() {
                    return this.getContextModel() == Sleepless.this.toy ? TOY_EYES : EYES;
                }
            });
        }

        /** By a drawing pin as large as an arm it is no larger than a toy; and half the way there it is drawn as one, in pixels of the common size. */
        @Override
        public void render(SleeplessEntity entity, float yaw, float delta, MatrixStack matrices, net.minecraft.client.render.VertexConsumerProvider vertices, int light) {
            this.model = entity.drawn(delta) < (1.0F + SleeplessEntity.TOY) / 2.0F ? this.toy : this.own;
            super.render(entity, yaw, delta, matrices, vertices, light);
        }

        @Override
        protected void scale(SleeplessEntity entity, MatrixStack matrices, float delta) {
            float k = entity.drawn(delta), s = this.model == this.toy ? k / SleeplessEntity.TOY : k;
            matrices.scale(s, s, s);
            this.shadowRadius = 0.4F * k;
        }

        @Override
        public Identifier getTexture(SleeplessEntity entity) {
            return this.model == this.toy ? TOY : TEXTURE;
        }
    }

    /** A keeper of the abode in its habit and a nightcap, with a candle. How it stands and walks is in {@link com.windykindy49.dreamrift.client.model.Figures.Sleepwalker}. */
    public static class Sleepwalker extends net.minecraft.client.render.entity.BipedEntityRenderer<com.windykindy49.dreamrift.entity.SleepwalkerEntity,
        com.windykindy49.dreamrift.client.model.Figures.Sleepwalker> {
        private static final Identifier TEXTURE = Dreamrift.id("textures/entity/sleepwalker.png"), AWAKE = Dreamrift.id("textures/entity/sleepwalker_awake.png");
        private static final RenderLayer CANDLE = RenderLayer.getEyes(Dreamrift.id("textures/entity/sleepwalker_glow.png")), EYES = RenderLayer.getEyes(Dreamrift.id("textures/entity/sleepwalker_awake_glow.png"));

        public Sleepwalker(EntityRendererFactory.Context context) {
            super(context, new com.windykindy49.dreamrift.client.model.Figures.Sleepwalker(context.getPart(com.windykindy49.dreamrift.client.model.Figures.Sleepwalker.LAYER)), 0.5F);
            // asleep, the flame of its candle shines; woken, the candle is out and its eyes shine instead
            this.addFeature(new net.minecraft.client.render.entity.feature.FeatureRenderer<com.windykindy49.dreamrift.entity.SleepwalkerEntity, com.windykindy49.dreamrift.client.model.Figures.Sleepwalker>(this) {
                @Override
                public void render(MatrixStack matrices, net.minecraft.client.render.VertexConsumerProvider vertexConsumers, int light, com.windykindy49.dreamrift.entity.SleepwalkerEntity entity, float limbAngle,
                                   float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {
                    this.getContextModel().render(matrices, vertexConsumers.getBuffer(entity.isAwake() ? EYES : CANDLE), 15728640, net.minecraft.client.render.OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
                }
            });
        }

        @Override
        public Identifier getTexture(com.windykindy49.dreamrift.entity.SleepwalkerEntity entity) {
            return entity.isAwake() ? AWAKE : TEXTURE;
        }
    }
}
