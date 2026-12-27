package com.windykindy49.dreamrift.client.render;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.client.model.SandmanModel;
import com.windykindy49.dreamrift.client.model.TerrorModel;
import com.windykindy49.dreamrift.entity.CryptGuardEntity;
import com.windykindy49.dreamrift.entity.NightTerrorEntity;
import com.windykindy49.dreamrift.entity.SandmanEntity;
import com.windykindy49.dreamrift.entity.TerrorShadowEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.EyesFeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** How the Sandman, the guard of the crypt and the Night Terror with its shadow are drawn. */
public final class CryptRenderers {
    private CryptRenderers() {
    }

    private abstract static class Floating<T extends MobEntity> extends MobEntityRenderer<T, TerrorModel<T>> {
        private static final RenderLayer EYES = RenderLayer.getEyes(Dreamrift.id("textures/entity/night_terror_eyes.png"));

        Floating(EntityRendererFactory.Context context, float shadow) {
            super(context, new TerrorModel<>(context.getPart(TerrorModel.LAYER)), shadow);
            this.addFeature(new EyesFeatureRenderer<>(this) {
                @Override
                public RenderLayer getEyesTexture() {
                    return EYES;
                }
            });
        }

        @Override
        protected void scale(T entity, MatrixStack matrices, float amount) {
            // it does not stand: it hangs, and rises and sinks a little as it breathes
            matrices.translate(0.0F, -0.15F + MathHelper.sin((entity.age + amount) * 0.07F) * 0.12F, 0.0F);
            matrices.scale(1.15F, 1.15F, 1.15F);
        }

        @Override
        protected RenderLayer getRenderLayer(T entity, boolean showBody, boolean translucent, boolean showOutline) {
            return RenderLayer.getEntityTranslucent(this.getTexture(entity));
        }
    }

    public static class Terror extends Floating<NightTerrorEntity> {
        private static final Identifier TEXTURE = Dreamrift.id("textures/entity/night_terror.png");

        public Terror(EntityRendererFactory.Context context) {
            super(context, 0.9F);
        }

        @Override
        public void render(NightTerrorEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
            // veiled by the dark it is half gone; where it can be wounded it is all there
            this.model.fade = entity.isVeiled() ? 0.55F + MathHelper.sin((entity.age + tickDelta) * 0.2F) * 0.08F : 1.0F;
            if (entity.isVeiled()) {
                Veil.draw(TEXTURE, vertexConsumers, to -> super.render(entity, yaw, tickDelta, matrices, to, light));
            } else {
                super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
            }
        }

        @Override
        public Identifier getTexture(NightTerrorEntity entity) {
            return TEXTURE;
        }
    }

    public static class Shadow extends Floating<TerrorShadowEntity> {
        private static final Identifier TEXTURE = Dreamrift.id("textures/entity/terror_shadow.png");

        public Shadow(EntityRendererFactory.Context context) {
            super(context, 0.0F);
        }

        @Override
        public void render(TerrorShadowEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
            this.model.fade = 0.8F;
            Veil.draw(TEXTURE, vertexConsumers, to -> super.render(entity, yaw, tickDelta, matrices, to, light));
        }

        @Override
        public Identifier getTexture(TerrorShadowEntity entity) {
            return TEXTURE;
        }
    }

    public static class Sandman extends MobEntityRenderer<SandmanEntity, SandmanModel> {
        private static final Identifier TEXTURE = Dreamrift.id("textures/entity/sandman.png"), LOST = Dreamrift.id("textures/entity/lost_trader.png");

        public Sandman(EntityRendererFactory.Context context) {
            super(context, new SandmanModel(context.getPart(SandmanModel.LAYER)), 0.4F);
        }

        @Override
        public Identifier getTexture(SandmanEntity entity) {
            return entity.tradesLost() ? LOST : TEXTURE;
        }

        /** (Asleep he sits on the ground.) */
        @Override
        protected void setupTransforms(SandmanEntity entity, MatrixStack matrices, float animationProgress, float bodyYaw, float tickDelta) {
            super.setupTransforms(entity, matrices, animationProgress, bodyYaw, tickDelta);
            if (entity.naps()) {
                matrices.translate(0.0F, -0.42F, 0.0F);
            }
        }
    }

    /** The guard: a tall figure in black plate, sword in hand. How it stands, kneels and sleeps is in {@link com.windykindy49.dreamrift.client.model.Figures.Guard}. */
    public static class Guard extends BipedEntityRenderer<CryptGuardEntity, com.windykindy49.dreamrift.client.model.Figures.Guard> {
        private static final Identifier TEXTURE = Dreamrift.id("textures/entity/crypt_guard.png");
        private static final RenderLayer EYES = RenderLayer.getEyes(Dreamrift.id("textures/entity/crypt_guard_eyes.png"));

        public Guard(EntityRendererFactory.Context context) {
            super(context, new com.windykindy49.dreamrift.client.model.Figures.Guard(context.getPart(com.windykindy49.dreamrift.client.model.Figures.Guard.LAYER)), 0.6F);
            this.addFeature(new EyesFeatureRenderer<>(this) {
                @Override
                public RenderLayer getEyesTexture() {
                    return EYES;
                }

                @Override
                public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CryptGuardEntity entity, float limbAngle, float limbDistance, float tickDelta,
                                   float animationProgress, float headYaw, float headPitch) {
                    // asleep, or beaten down, the light behind the slit goes out
                    if (!entity.isKneeling() && !entity.hasStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.SLEEP)) {
                        super.render(matrices, vertexConsumers, light, entity, limbAngle, limbDistance, tickDelta, animationProgress, headYaw, headPitch);
                    }
                }
            });
        }

        @Override
        protected void scale(CryptGuardEntity entity, MatrixStack matrices, float amount) {
            matrices.scale(1.12F, 1.12F, 1.12F);
            if (entity.isKneeling()) {
                matrices.translate(0.0F, 0.215F, 0.0F);
            }
        }

        @Override
        public Identifier getTexture(CryptGuardEntity entity) {
            return TEXTURE;
        }
    }
}
