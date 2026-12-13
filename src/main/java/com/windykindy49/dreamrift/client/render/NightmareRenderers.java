package com.windykindy49.dreamrift.client.render;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.client.model.NightmareModel;
import com.windykindy49.dreamrift.entity.NightmareEntity;
import com.windykindy49.dreamrift.entity.NightmarePropEntity;
import com.windykindy49.dreamrift.entity.SleepyDartEntity;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.ProjectileEntityRenderer;
import net.minecraft.client.render.entity.feature.EyesFeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** How nightmares and the things they are played with are drawn. */
public final class NightmareRenderers {
    private NightmareRenderers() {
    }

    public static class Nightmare extends MobEntityRenderer<NightmareEntity, NightmareModel> {
        private static final Identifier TEXTURE = Dreamrift.id("textures/entity/nightmare.png");
        private static final RenderLayer EYES = RenderLayer.getEyes(Dreamrift.id("textures/entity/nightmare_eyes.png"));
        private final PlayerEntityModel<AbstractClientPlayerEntity> wide, slim;
        private final ItemStack blade = new ItemStack(ModItems.NIGHTMARE_BLADE);

        public Nightmare(EntityRendererFactory.Context context) {
            super(context, new NightmareModel(context.getPart(NightmareModel.LAYER)), 0.0F);
            this.wide = new PlayerEntityModel<>(context.getPart(EntityModelLayers.PLAYER), false);
            this.slim = new PlayerEntityModel<>(context.getPart(EntityModelLayers.PLAYER_SLIM), true);
            this.addFeature(new EyesFeatureRenderer<>(this) {
                @Override
                public RenderLayer getEyesTexture() {
                    return EYES;
                }

                @Override
                public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, NightmareEntity entity, float limbAngle, float limbDistance, float tickDelta,
                                   float animationProgress, float headYaw, float headPitch) {
                    if (entity.getMode() != NightmareEntity.DOUBLE) {
                        super.render(matrices, vertexConsumers, light, entity, limbAngle, limbDistance, tickDelta, animationProgress, headYaw, headPitch);
                    }
                }
            });
        }

        @Override
        public Identifier getTexture(NightmareEntity entity) {
            return TEXTURE;
        }

        @Override
        public void render(NightmareEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
            if (entity.getMode() != NightmareEntity.DOUBLE) {
                super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
                return;
            }
            // the double: the dreamer's own figure in the dreamer's own skin, gone dark, with a blade
            UUID face = entity.getFace();
            MinecraftClient client = MinecraftClient.getInstance();
            PlayerListEntry entry = face == null || client.getNetworkHandler() == null ? null : client.getNetworkHandler().getPlayerListEntry(face);
            Identifier skin = entry != null ? entry.getSkinTexture() : face != null ? DefaultSkinHelper.getTexture(face) : DefaultSkinHelper.getTexture();
            String kind = entry != null ? entry.getModel() : face != null ? DefaultSkinHelper.getModel(face) : "default";
            PlayerEntityModel<AbstractClientPlayerEntity> model = "slim".equals(kind) ? this.slim : this.wide;
            float age = entity.age + tickDelta;
            float walk = MathHelper.lerp(tickDelta, entity.limbAnimator.getSpeed() - 0.0F, entity.limbAnimator.getSpeed());
            float pos = entity.limbAnimator.getPos(tickDelta);
            float swing = MathHelper.cos(pos * 0.6662F) * 1.2F * Math.min(walk, 1.0F);
            boolean lowered = entity.isLowered();
            model.setVisible(true);
            model.child = false;
            model.sneaking = false;
            model.head.setAngles(lowered ? 0.35F : 0.0F, 0.0F, 0.0F);
            model.hat.copyTransform(model.head);
            model.body.setAngles(0.0F, 0.0F, 0.0F);
            float strike = entity.getHandSwingProgress(tickDelta);
            float raise = lowered ? 0.0F : -1.25F + MathHelper.sin(age * 0.09F) * 0.05F;
            model.rightArm.setAngles(raise - MathHelper.sin(strike * (float)Math.PI) * 1.4F, 0.0F, 0.06F);
            model.leftArm.setAngles(-swing * 0.6F, 0.0F, -0.06F);
            model.rightLeg.setAngles(swing, 0.0F, 0.02F);
            model.leftLeg.setAngles(-swing, 0.0F, -0.02F);
            model.rightSleeve.copyTransform(model.rightArm);
            model.leftSleeve.copyTransform(model.leftArm);
            model.rightPants.copyTransform(model.rightLeg);
            model.leftPants.copyTransform(model.leftLeg);
            model.jacket.copyTransform(model.body);
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - MathHelper.lerpAngleDegrees(tickDelta, entity.prevBodyYaw, entity.bodyYaw)));
            matrices.scale(-0.9375F, -0.9375F, 0.9375F);
            matrices.translate(0.0F, -1.501F, 0.0F);
            VertexConsumer buf = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(skin));
            float flicker = 0.24F + MathHelper.sin(age * 0.31F) * 0.03F;
            model.render(matrices, buf, light, OverlayTexture.DEFAULT_UV, flicker, flicker * 0.85F, flicker * 1.15F, 0.92F);
            matrices.push();
            model.rightArm.rotate(matrices);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90.0F));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
            matrices.translate(0.0625F, 0.125F, -0.625F);
            client.getItemRenderer().renderItem(entity, this.blade, ModelTransformationMode.THIRD_PERSON_RIGHT_HAND, false, matrices, vertexConsumers, entity.getWorld(), light,
                OverlayTexture.DEFAULT_UV, entity.getId());
            matrices.pop();
            matrices.pop();
        }

        @Override
        protected void scale(NightmareEntity entity, MatrixStack matrices, float amount) {
            // the heart of a nightmare breathes
            if (entity.getMode() == NightmareEntity.HEART) {
                float s = 1.0F + MathHelper.sin((entity.age + amount) * 0.06F) * 0.025F;
                matrices.scale(s, s, s);
            }
        }

        @Override
        protected int getBlockLight(NightmareEntity entity, BlockPos pos) {
            return Math.max(4, super.getBlockLight(entity, pos));
        }
    }

    /** The last flame and the light of the goal: flat, bright, turned to whoever looks. */
    public static class Prop extends EntityRenderer<NightmarePropEntity> {
        private static final Identifier WISP = Dreamrift.id("textures/entity/wisp.png"), GOAL = Dreamrift.id("textures/entity/goal_light.png"),
            OMEN = Dreamrift.id("textures/entity/omen.png"), WINDOW = Dreamrift.id("textures/entity/dream_window.png"),
            MEMORY = Dreamrift.id("textures/entity/place_memory.png");

        public Prop(EntityRendererFactory.Context context) {
            super(context);
        }

        @Override
        public Identifier getTexture(NightmarePropEntity entity) {
            int kind = entity.getKind();
            return kind == NightmarePropEntity.GOAL ? GOAL : kind == NightmarePropEntity.OMEN ? OMEN : kind == NightmarePropEntity.WINDOW ? WINDOW : kind == NightmarePropEntity.MEMORY ? MEMORY : WISP;
        }

        @Override
        public void render(NightmarePropEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
            float age = entity.age + tickDelta;
            int kind = entity.getKind();
            boolean goal = kind == NightmarePropEntity.GOAL;
            float w = goal ? 0.7F : 0.32F + MathHelper.sin(age * 0.4F) * 0.03F, h = goal ? 2.2F : 0.5F + MathHelper.sin(age * 0.33F) * 0.05F;
            if (kind == NightmarePropEntity.OMEN || kind == NightmarePropEntity.MEMORY) {
                w = 0.4F;
                h = 0.8F;
            } else if (kind == NightmarePropEntity.WINDOW) {
                w = 0.55F;
                h = 1.3F;
            }
            matrices.push();
            matrices.translate(0.0F, goal || kind == NightmarePropEntity.WINDOW ? 0.0F : 0.15F + MathHelper.sin(age * 0.1F) * 0.06F, 0.0F);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - this.dispatcher.camera.getYaw()));
            VertexConsumer buf = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(this.getTexture(entity)));
            Matrix4f m = matrices.peek().getPositionMatrix();
            Matrix3f n = matrices.peek().getNormalMatrix();
            int a = goal ? (int)(200 + MathHelper.sin(age * 0.15F) * 40) : 255;
            buf.vertex(m, -w, 0.0F, 0.0F).color(255, 255, 255, a).texture(0.0F, 1.0F).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, 0.0F, 1.0F, 0.0F).next();
            buf.vertex(m, w, 0.0F, 0.0F).color(255, 255, 255, a).texture(1.0F, 1.0F).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, 0.0F, 1.0F, 0.0F).next();
            buf.vertex(m, w, h, 0.0F).color(255, 255, 255, a).texture(1.0F, 0.0F).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, 0.0F, 1.0F, 0.0F).next();
            buf.vertex(m, -w, h, 0.0F).color(255, 255, 255, a).texture(0.0F, 0.0F).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, 0.0F, 1.0F, 0.0F).next();
            matrices.pop();
            super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
        }
    }

    public static class Dart extends ProjectileEntityRenderer<SleepyDartEntity> {
        private static final Identifier TEXTURE = Dreamrift.id("textures/entity/sleepy_dart.png");

        public Dart(EntityRendererFactory.Context context) {
            super(context);
        }

        @Override
        public Identifier getTexture(SleepyDartEntity entity) {
            return TEXTURE;
        }
    }
}
