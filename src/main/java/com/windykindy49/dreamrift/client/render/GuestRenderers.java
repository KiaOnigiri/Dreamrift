package com.windykindy49.dreamrift.client.render;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Figures;
import com.windykindy49.dreamrift.entity.FigureEntity;
import com.windykindy49.dreamrift.entity.UninvitedEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** Those who are in a dream without being its dreamer: the Uninvited, and the figures of people remembered. */
public final class GuestRenderers {
    private GuestRenderers() {
    }

    /** The Uninvited in his three places: stealing through a dream bent low, asleep on the ground at his camp, sitting by his light in his own dream. */
    public static class Uninvited extends LivingEntityRenderer<UninvitedEntity, com.windykindy49.dreamrift.client.model.Figures.Intruder> {
        private static final Identifier TEXTURE = Dreamrift.id("textures/entity/uninvited.png");

        public Uninvited(EntityRendererFactory.Context context) {
            super(context, new com.windykindy49.dreamrift.client.model.Figures.Intruder(context.getPart(com.windykindy49.dreamrift.client.model.Figures.Intruder.LAYER)), 0.45F);
            this.addFeature(new HeldItemFeatureRenderer<>(this, context.getHeldItemRenderer()));
        }

        @Override
        public Identifier getTexture(UninvitedEntity entity) {
            return TEXTURE;
        }

        @Override
        protected boolean hasLabel(UninvitedEntity entity) {
            return false;
        }

        @Override
        protected void setupTransforms(UninvitedEntity entity, MatrixStack matrices, float animationProgress, float bodyYaw, float tickDelta) {
            if (entity.getMode() == UninvitedEntity.BODY) {
                float breath = MathHelper.sin(animationProgress * 0.08F);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - entity.getYaw()));
                // laid along the ground with the middle of him where he is, and turned onto his side
                matrices.translate(0.0F, 0.5F + breath * 0.006F, 1.0F);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90.0F));
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90.0F));
                return;
            }
            super.setupTransforms(entity, matrices, animationProgress, bodyYaw, tickDelta);
            if (entity.getMode() == UninvitedEntity.KEEPER) {
                matrices.translate(0.0F, -0.62F, 0.0F);
            }
        }
    }

    /**
     * A figure out of someone's memory: the player themselves, in their own skin, paler and a little see-through, standing as they
     * were remembered. One fought with has a hand raised; one traded with holds a hand out; a friend out of a shared dream waves.
     */
    public static class Figure extends LivingEntityRenderer<FigureEntity, PlayerEntityModel<FigureEntity>> {
        private final PlayerEntityModel<FigureEntity> wide, slim;

        private static PlayerEntityModel<FigureEntity> model(EntityRendererFactory.Context context, boolean slim) {
            return new PlayerEntityModel<>(context.getPart(slim ? EntityModelLayers.PLAYER_SLIM : EntityModelLayers.PLAYER), slim) {
                private boolean shadow;

                @Override
                public void setAngles(FigureEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
                    this.rightArmPose = BipedEntityModel.ArmPose.EMPTY;
                    this.leftArmPose = BipedEntityModel.ArmPose.EMPTY;
                    this.shadow = entity.getHow().equals(com.windykindy49.dreamrift.entity.DoubleEntity.HOW);
                    if (this.shadow) {
                        // one's double moves as one moves: it stands when it stands and runs when it runs
                        super.setAngles(entity, limbAngle, limbDistance, animationProgress, headYaw, headPitch);
                        this.hat.copyTransform(this.head);
                        this.jacket.copyTransform(this.body);
                        this.rightSleeve.copyTransform(this.rightArm);
                        this.leftSleeve.copyTransform(this.leftArm);
                        this.rightPants.copyTransform(this.rightLeg);
                        this.leftPants.copyTransform(this.leftLeg);
                        return;
                    }
                    super.setAngles(entity, 0.0F, 0.0F, animationProgress, headYaw, headPitch);
                    float slow = MathHelper.sin(animationProgress * 0.05F);
                    switch (entity.getHow()) {
                        case Figures.FOUGHT -> {
                            // as in the moment before the blow
                            this.rightArm.pitch = -2.05F + slow * 0.05F;
                            this.rightArm.yaw = -0.25F;
                            this.leftArm.pitch = -0.5F;
                            this.leftArm.yaw = 0.35F;
                            this.body.yaw = 0.2F;
                            this.rightLeg.pitch = 0.3F;
                            this.leftLeg.pitch = -0.3F;
                        }
                        case Figures.TRADED, Figures.WROTE -> {
                            this.rightArm.pitch = -1.1F + slow * 0.04F;
                            this.rightArm.yaw = -0.1F;
                        }
                        default -> {
                            // a wave that never quite ends
                            this.rightArm.pitch = -2.7F;
                            this.rightArm.roll = -0.35F + MathHelper.sin(animationProgress * 0.12F) * 0.25F;
                        }
                    }
                    this.hat.copyTransform(this.head);
                    this.jacket.copyTransform(this.body);
                    this.rightSleeve.copyTransform(this.rightArm);
                    this.leftSleeve.copyTransform(this.leftArm);
                    this.rightPants.copyTransform(this.rightLeg);
                    this.leftPants.copyTransform(this.leftLeg);
                }

                @Override
                public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
                    if (this.shadow) {
                        // a double is one's own shape with the light gone out of it
                        super.render(matrices, vertices, light, overlay, red * 0.2F, green * 0.17F, blue * 0.3F, alpha * 0.82F);
                        return;
                    }
                    // the colour of a thing remembered: washed with blue, and not all there
                    super.render(matrices, vertices, light, overlay, red * 0.78F, green * 0.86F, blue, alpha * 0.74F);
                }
            };
        }

        public Figure(EntityRendererFactory.Context context) {
            super(context, model(context, false), 0.0F);
            this.wide = this.model;
            this.slim = model(context, true);
            this.addFeature(new ArmorFeatureRenderer<>(this, new BipedEntityModel<>(context.getPart(EntityModelLayers.PLAYER_INNER_ARMOR)),
                new BipedEntityModel<>(context.getPart(EntityModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager()));
            this.addFeature(new HeldItemFeatureRenderer<>(this, context.getHeldItemRenderer()));
        }

        private static PlayerListEntry entry(FigureEntity entity) {
            MinecraftClient client = MinecraftClient.getInstance();
            return entity.getWho() == null || client.getNetworkHandler() == null ? null : client.getNetworkHandler().getPlayerListEntry(entity.getWho());
        }

        @Override
        public void render(FigureEntity entity, float yaw, float tickDelta, MatrixStack matrices, net.minecraft.client.render.VertexConsumerProvider vertexConsumers, int light) {
            PlayerListEntry entry = entry(entity);
            String model = entry != null ? entry.getModel() : entity.getWho() != null ? DefaultSkinHelper.getModel(entity.getWho()) : "default";
            this.model = model.equals("slim") ? this.slim : this.wide;
            // a memory has its own light
            int own = Math.max(light & 0xFFFF, 0xA0) | light & 0xFFFF0000;
            Veil.draw(this.getTexture(entity), vertexConsumers, to -> super.render(entity, yaw, tickDelta, matrices, to, own));
        }

        @Override
        public Identifier getTexture(FigureEntity entity) {
            PlayerListEntry entry = entry(entity);
            return entry != null ? entry.getSkinTexture() : entity.getWho() != null ? DefaultSkinHelper.getTexture(entity.getWho()) : DefaultSkinHelper.getTexture();
        }

        @Override
        protected RenderLayer getRenderLayer(FigureEntity entity, boolean showBody, boolean translucent, boolean showOutline) {
            return showOutline && !showBody ? RenderLayer.getOutline(this.getTexture(entity)) : RenderLayer.getEntityTranslucent(this.getTexture(entity));
        }

        @Override
        protected boolean hasLabel(FigureEntity entity) {
            return entity.hasCustomName() && entity == this.dispatcher.targetedEntity;
        }
    }
}
