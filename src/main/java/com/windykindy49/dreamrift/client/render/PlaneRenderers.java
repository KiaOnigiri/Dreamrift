package com.windykindy49.dreamrift.client.render;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.client.model.SkyWhaleModel;
import com.windykindy49.dreamrift.client.model.WandererModel;
import com.windykindy49.dreamrift.entity.DreamFireflyEntity;
import com.windykindy49.dreamrift.entity.LostDreamEntity;
import com.windykindy49.dreamrift.entity.PasserbyEntity;
import com.windykindy49.dreamrift.entity.SkyWhaleEntity;
import com.windykindy49.dreamrift.entity.WanderingNightmareEntity;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.EyesFeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** How those who live on the common plane are drawn. */
public final class PlaneRenderers {
    private PlaneRenderers() {
    }

    private static void quad(MatrixStack matrices, VertexConsumer buf, float size, float u0, float u1, float r, float g, float b, float a) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f n = matrices.peek().getNormalMatrix();
        buf.vertex(m, -size, -size, 0.0F).color(r, g, b, a).texture(u0, 1.0F).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, 0.0F, 1.0F, 0.0F).next();
        buf.vertex(m, size, -size, 0.0F).color(r, g, b, a).texture(u1, 1.0F).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, 0.0F, 1.0F, 0.0F).next();
        buf.vertex(m, size, size, 0.0F).color(r, g, b, a).texture(u1, 0.0F).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, 0.0F, 1.0F, 0.0F).next();
        buf.vertex(m, -size, size, 0.0F).color(r, g, b, a).texture(u0, 0.0F).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, 0.0F, 1.0F, 0.0F).next();
    }

    /** A firefly of dreams: a small warm light with a halo that breathes. Gone dark, it is a husk lying on the stream. */
    public static class Firefly extends EntityRenderer<DreamFireflyEntity> {
        private static final Identifier TEXTURE = Dreamrift.id("textures/entity/dream_firefly.png");
        private static final RenderLayer LIT = RenderLayer.getEntityTranslucentEmissive(TEXTURE), HUSK = RenderLayer.getEntityCutoutNoCull(TEXTURE);

        public Firefly(EntityRendererFactory.Context context) {
            super(context);
        }

        @Override
        public Identifier getTexture(DreamFireflyEntity entity) {
            return TEXTURE;
        }

        @Override
        public void render(DreamFireflyEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
            float age = entity.age + tickDelta + entity.getId() * 5.1F;
            matrices.push();
            if (entity.isDark()) {
                matrices.translate(0.0F, 0.02F, 0.0F);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(entity.getId() * 47.0F));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
                Matrix4f m = matrices.peek().getPositionMatrix();
                Matrix3f n = matrices.peek().getNormalMatrix();
                VertexConsumer buf = vertexConsumers.getBuffer(HUSK);
                float s = 0.16F;
                buf.vertex(m, -s, -s, 0.0F).color(255, 255, 255, 255).texture(0.5F, 1.0F).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, 0.0F, 1.0F, 0.0F).next();
                buf.vertex(m, s, -s, 0.0F).color(255, 255, 255, 255).texture(0.75F, 1.0F).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, 0.0F, 1.0F, 0.0F).next();
                buf.vertex(m, s, s, 0.0F).color(255, 255, 255, 255).texture(0.75F, 0.0F).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, 0.0F, 1.0F, 0.0F).next();
                buf.vertex(m, -s, s, 0.0F).color(255, 255, 255, 255).texture(0.5F, 0.0F).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, 0.0F, 1.0F, 0.0F).next();
            } else {
                matrices.translate(0.0F, 0.25F, 0.0F);
                matrices.multiply(this.dispatcher.getRotation());
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.sin(age * 0.11F) * 14.0F));
                VertexConsumer buf = vertexConsumers.getBuffer(LIT);
                float pulse = 0.5F + 0.5F * MathHelper.sin(age * 0.17F);
                quad(matrices, buf, 0.55F + pulse * 0.15F, 0.0F, 0.25F, 1.0F, 1.0F, 1.0F, 0.55F + pulse * 0.4F);
                // (a hair nearer than its light, so that it is never behind it)
                matrices.translate(0.0F, 0.0F, 0.01F);
                quad(matrices, buf, 0.22F, 0.25F, 0.5F, 1.0F, 1.0F, 1.0F, 1.0F);
            }
            matrices.pop();
            super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
        }
    }

    /** A passer-by: the shape of a person with no face, pale and half there, its head bowed. As it melts it thins away. */
    public static class Passerby extends MobEntityRenderer<PasserbyEntity, com.windykindy49.dreamrift.client.model.Figures.Passer> {
        private static final Identifier TEXTURE = Dreamrift.id("textures/entity/passerby.png");

        public Passerby(EntityRendererFactory.Context context) {
            super(context, new com.windykindy49.dreamrift.client.model.Figures.Passer(context.getPart(EntityModelLayers.PLAYER)) {
                @Override
                public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
                    super.render(matrices, vertices, light, overlay, red, green, blue, alpha * 0.72F * this.there);
                }
            }, 0.0F);
        }

        @Override
        public void render(PasserbyEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
            Veil.draw(TEXTURE, vertexConsumers, to -> super.render(entity, yaw, tickDelta, matrices, to, light));
        }

        @Override
        public Identifier getTexture(PasserbyEntity entity) {
            return TEXTURE;
        }

        @Override
        protected RenderLayer getRenderLayer(PasserbyEntity entity, boolean showBody, boolean translucent, boolean showOutline) {
            return RenderLayer.getEntityTranslucent(TEXTURE);
        }

        @Override
        protected void scale(PasserbyEntity entity, MatrixStack matrices, float amount) {
            // it hangs a finger's breadth over the ground and rides up and down on nothing; melting, it draws up thin
            float gone = entity.getMelt() / (float)PasserbyEntity.MELTS_IN;
            matrices.translate(0.0F, -0.06F + MathHelper.sin((entity.age + amount + entity.getId() * 7.0F) * 0.06F) * 0.04F, 0.0F);
            matrices.scale(1.0F - gone * 0.5F, 1.0F + gone * 0.25F, 1.0F - gone * 0.5F);
        }

        @Override
        protected int getBlockLight(PasserbyEntity entity, BlockPos pos) {
            return 13;
        }
    }

    /** A wandering nightmare. Its eyes burn in the dark. */
    public static class Wanderer extends MobEntityRenderer<WanderingNightmareEntity, net.minecraft.client.render.entity.model.EntityModel<WanderingNightmareEntity>> {
        private static final Identifier TEXTURE = Dreamrift.id("textures/entity/wandering_nightmare.png");
        private static final RenderLayer EYES = RenderLayer.getEyes(Dreamrift.id("textures/entity/wandering_nightmare_eyes.png"));
        /** The great one of an invasion has a body of its own: a face of bare bone, horns like burnt branches, and a fire that has burnt down to white. */
        private static final Identifier GREAT = Dreamrift.id("textures/entity/great_nightmare.png");
        private static final RenderLayer GREAT_EYES = RenderLayer.getEyes(Dreamrift.id("textures/entity/great_nightmare_eyes.png"));

        private final net.minecraft.client.render.entity.model.EntityModel<WanderingNightmareEntity> common, great;

        public Wanderer(EntityRendererFactory.Context context) {
            super(context, new WandererModel(context.getPart(WandererModel.LAYER)), 0.6F);
            this.common = this.model;
            this.great = new com.windykindy49.dreamrift.client.model.GreatNightmareModel(context.getPart(com.windykindy49.dreamrift.client.model.GreatNightmareModel.LAYER));
            this.addFeature(new EyesFeatureRenderer<>(this) {
                private RenderLayer now = EYES;

                @Override
                public void render(MatrixStack matrices, net.minecraft.client.render.VertexConsumerProvider vertexConsumers, int light, WanderingNightmareEntity entity, float limbAngle, float limbDistance,
                    float tickDelta, float animationProgress, float headYaw, float headPitch) {
                    this.now = entity.isGreat() ? GREAT_EYES : EYES;
                    super.render(matrices, vertexConsumers, light, entity, limbAngle, limbDistance, tickDelta, animationProgress, headYaw, headPitch);
                }

                @Override
                public RenderLayer getEyesTexture() {
                    return this.now;
                }
            });
        }

        @Override
        public void render(WanderingNightmareEntity entity, float yaw, float tickDelta, MatrixStack matrices, net.minecraft.client.render.VertexConsumerProvider vertices, int light) {
            this.model = entity.isGreat() ? this.great : this.common;
            this.shadowRadius = entity.isGreat() ? 1.5F : 0.6F;
            super.render(entity, yaw, tickDelta, matrices, vertices, light);
        }

        @Override
        public Identifier getTexture(WanderingNightmareEntity entity) {
            return entity.isGreat() ? GREAT : TEXTURE;
        }

        @Override
        protected void scale(WanderingNightmareEntity entity, MatrixStack matrices, float amount) {
            if (entity.isGreat()) {
                matrices.scale(1.15F, 1.15F, 1.15F);
            } else if (entity.isWeak()) {
                matrices.scale(0.65F, 0.65F, 0.65F);
            }
        }
    }

    /** The Eater of Dreams: what shines in the dark of it is its eyes, the inside of its mouth, and the dreams it has not finished. */
    public static class Eater extends MobEntityRenderer<com.windykindy49.dreamrift.entity.DreamEaterEntity, com.windykindy49.dreamrift.client.model.EaterModel> {
        private static final Identifier TEXTURE = Dreamrift.id("textures/entity/dream_eater.png");
        private static final RenderLayer GLOW = RenderLayer.getEyes(Dreamrift.id("textures/entity/dream_eater_glow.png"));

        public Eater(EntityRendererFactory.Context context) {
            super(context, new com.windykindy49.dreamrift.client.model.EaterModel(context.getPart(com.windykindy49.dreamrift.client.model.EaterModel.LAYER)), 2.2F);
            this.addFeature(new EyesFeatureRenderer<>(this) {
                @Override
                public RenderLayer getEyesTexture() {
                    return GLOW;
                }
            });
        }

        @Override
        public Identifier getTexture(com.windykindy49.dreamrift.entity.DreamEaterEntity entity) {
            return TEXTURE;
        }

        @Override
        protected void scale(com.windykindy49.dreamrift.entity.DreamEaterEntity entity, MatrixStack matrices, float amount) {
            matrices.scale(1.25F, 1.25F, 1.25F);
        }

        @Override
        protected float getLyingAngle(com.windykindy49.dreamrift.entity.DreamEaterEntity entity) {
            // it does not fall over: it comes apart where it stands
            return 0.0F;
        }
    }

    /** A sky whale with its island. Where a nightmare is near, its other face shows: bare ribs through its sides, the garden on its back dead. */
    public static class Whale extends EntityRenderer<SkyWhaleEntity> {
        private static final Identifier TEXTURE = Dreamrift.id("textures/entity/sky_whale.png"), WITHERED = Dreamrift.id("textures/entity/sky_whale_withered.png");
        private final SkyWhaleModel model;
        /** Where on its back the plants of its garden stand. */
        private static final float[][] GARDEN = {{0.0F, 0.6F}, {-1.3F, -0.4F}, {1.4F, -0.2F}, {-0.7F, 1.7F}, {0.9F, 1.5F}, {0.2F, -1.6F}, {-2.0F, 0.9F}, {2.1F, 0.8F}, {-1.5F, -1.8F}, {1.6F, -1.7F},
            {0.4F, 2.6F}, {-0.3F, -0.6F}};
        private final Map<Integer, long[]> haunted = new HashMap<>();

        public Whale(EntityRendererFactory.Context context) {
            super(context);
            this.model = new SkyWhaleModel(context.getPart(SkyWhaleModel.LAYER));
            this.shadowRadius = 0.0F;
        }

        private boolean haunted(SkyWhaleEntity entity) {
            long now = entity.getWorld().getTime();
            long[] known = this.haunted.computeIfAbsent(entity.getId(), k -> new long[]{-100L, 0L});
            if (now - known[0] >= 20L) {
                known[0] = now;
                known[1] = entity.getWorld().getEntitiesByClass(WanderingNightmareEntity.class, entity.getBoundingBox().expand(40.0), e -> e.isAlive()).isEmpty() ? 0L : 1L;
                this.haunted.keySet().removeIf(id -> id != entity.getId() && entity.getWorld().getEntityById(id) == null);
            }
            return known[1] == 1L;
        }

        @Override
        public Identifier getTexture(SkyWhaleEntity entity) {
            return this.haunted(entity) ? WITHERED : TEXTURE;
        }

        @Override
        public void render(SkyWhaleEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
            matrices.push();
            float turn = MathHelper.wrapDegrees(entity.getYaw() - entity.prevSwimYaw);
            float heading = entity.prevSwimYaw + turn * tickDelta;
            matrices.translate(0.0F, SkyWhaleEntity.HEIGHT, 0.0F);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - heading));
            matrices.scale(-2.0F, -2.0F, 2.0F);
            this.model.setAngles(entity, 0.0F, MathHelper.clamp(turn * 0.25F, -1.0F, 1.0F), entity.age + tickDelta, 0.0F, 0.0F);
            VertexConsumer buf = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(this.getTexture(entity)));
            this.model.render(matrices, buf, Math.max(light, 0xA000A0), OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
            matrices.pop();
            // in a migration a garden grows on its back: as much of it as has not been picked
            int garden = entity.garden();
            if (garden > 0) {
                net.minecraft.client.render.block.BlockRenderManager blocks = net.minecraft.client.MinecraftClient.getInstance().getBlockRenderManager();
                matrices.push();
                matrices.translate(0.0F, SkyWhaleEntity.HEIGHT, 0.0F);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-heading));
                for (int n = 0; n < GARDEN.length && n < garden * 2; n++) {
                    matrices.push();
                    matrices.translate(GARDEN[n][0] - 0.5F, 0.0F, GARDEN[n][1] - 0.5F);
                    blocks.renderBlockAsEntity((n % 6 == 5 ? com.windykindy49.dreamrift.registry.ModBlocks.SLEEP_SAPLING : com.windykindy49.dreamrift.registry.ModBlocks.SLEEP_GRASS).getDefaultState(),
                        matrices, vertexConsumers, 0xF000F0, OverlayTexture.DEFAULT_UV);
                    matrices.pop();
                }
                matrices.pop();
            }
            super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
        }
    }

    /**
     * A lost dream: the shape of the creature that is dreaming it, all of light. The creature itself is drawn, by its own renderer, but
     * every surface of it is given the same soft glow instead of its skin.
     */
    public static class LostDream extends EntityRenderer<LostDreamEntity> {
        private static final Identifier GLOW = Dreamrift.id("textures/entity/lost_dream.png");
        // shaded like any creature, so that its shape can be read, but lit to the full and of one pale colour: moonlight against the gold of the streams
        private static final RenderLayer LIGHT = RenderLayer.getEntityTranslucent(GLOW);
        private final Map<String, Entity> shapes = new HashMap<>();
        private final Map<String, Integer> stepped = new HashMap<>();

        public LostDream(EntityRendererFactory.Context context) {
            super(context);
        }

        @Override
        public Identifier getTexture(LostDreamEntity entity) {
            return GLOW;
        }

        /** Passes every vertex on with the colour of the dream instead of its own, and lit from within. */
        private static final class Lit implements VertexConsumer {
            private final VertexConsumer to;
            private final int r, g, b, a;

            Lit(VertexConsumer to, int r, int g, int b, int a) {
                this.to = to;
                this.r = r;
                this.g = g;
                this.b = b;
                this.a = a;
            }

            @Override
            public VertexConsumer vertex(double x, double y, double z) {
                this.to.vertex(x, y, z);
                return this;
            }

            @Override
            public VertexConsumer color(int red, int green, int blue, int alpha) {
                this.to.color(this.r, this.g, this.b, this.a);
                return this;
            }

            @Override
            public VertexConsumer texture(float u, float v) {
                this.to.texture(u, v);
                return this;
            }

            @Override
            public VertexConsumer overlay(int u, int v) {
                this.to.overlay(OverlayTexture.DEFAULT_UV);
                return this;
            }

            @Override
            public VertexConsumer light(int u, int v) {
                this.to.light(0xF000F0);
                return this;
            }

            @Override
            public VertexConsumer normal(float x, float y, float z) {
                this.to.normal(x, y, z);
                return this;
            }

            @Override
            public void next() {
                this.to.next();
            }

            @Override
            public void fixedColor(int red, int green, int blue, int alpha) {
            }

            @Override
            public void unfixColor() {
            }
        }

        @Override
        public void render(LostDreamEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
            String mob = entity.getMob();
            Entity shape = this.shapes.computeIfAbsent(mob, id -> {
                EntityType<?> type = Registries.ENTITY_TYPE.get(new Identifier(id));
                return type.create(entity.getWorld());
            });
            float age = entity.age + tickDelta;
            float pulse = 0.5F + 0.5F * MathHelper.sin(age * 0.11F);
            int alpha = (int)(190.0F + pulse * 50.0F);
            if (shape == null || shape.getWorld() != entity.getWorld()) {
                this.shapes.remove(mob);
                matrices.push();
                matrices.translate(0.0F, 0.6F, 0.0F);
                matrices.multiply(this.dispatcher.getRotation());
                quad(matrices, vertexConsumers.getBuffer(LIGHT), 0.6F, 0.0F, 1.0F, 0.77F, 0.89F, 1.0F, alpha / 255.0F);
                matrices.pop();
                return;
            }
            shape.age = entity.age;
            shape.setPos(entity.getX(), entity.getY(), entity.getZ());
            shape.prevX = entity.prevX;
            shape.prevY = entity.prevY;
            shape.prevZ = entity.prevZ;
            float body = MathHelper.lerpAngleDegrees(tickDelta, entity.prevBodyYaw, entity.bodyYaw);
            if (shape instanceof LivingEntity living) {
                living.bodyYaw = body;
                living.prevBodyYaw = body;
                living.headYaw = MathHelper.lerpAngleDegrees(tickDelta, entity.prevHeadYaw, entity.headYaw);
                living.prevHeadYaw = living.headYaw;
                living.setPitch(entity.getPitch(tickDelta));
                living.prevPitch = living.getPitch();
                if (this.stepped.getOrDefault(mob, -1) != entity.age) {
                    this.stepped.put(mob, entity.age);
                    living.limbAnimator.updateLimbs(entity.limbAnimator.getSpeed(), 1.0F);
                }
            }
            VertexConsumerProvider lit = layer -> layer.getVertexFormat() == VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL
                ? new Lit(vertexConsumers.getBuffer(LIGHT), 196, 226, 255, alpha) : vertexConsumers.getBuffer(layer);
            matrices.push();
            matrices.translate(0.0F, MathHelper.sin(age * 0.07F) * 0.04F + 0.02F, 0.0F);
            try {
                this.dispatcher.getRenderer(shape).render(shape, body, tickDelta, matrices, lit, 0xF000F0);
            } catch (RuntimeException e) {
                // a creature that will not be drawn like this is shown as a plain light
                this.shapes.put(mob, null);
            }
            matrices.pop();
        }
    }
}
