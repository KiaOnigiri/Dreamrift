package com.windykindy49.dreamrift.quiet.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.client.model.SleeplessModel;
import com.windykindy49.dreamrift.entity.SleeplessEntity;
import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.quiet.entity.DropEntity;
import com.windykindy49.dreamrift.quiet.entity.LightEntity;
import com.windykindy49.dreamrift.quiet.entity.MosquitoEntity;
import com.windykindy49.dreamrift.quiet.entity.WatcherEntity;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.entity.EmptyEntityRenderer;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.EyesFeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** How those are drawn who come by night, and what is left of them. */
final class QuietRenderers {
    static final EntityModelLayer MOSQUITO = layer("quiet_mosquito"), DROP = layer("quiet_drop"), QUILT = layer("quiet_quilt");

    private QuietRenderers() {
    }

    private static EntityModelLayer layer(String name) {
        return new EntityModelLayer(Dreamrift.id(name), "main");
    }

    static Identifier skin(String name) {
        return Dreamrift.id("textures/entity/quiet/" + name + ".png");
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static void init() {
        EntityModelLayerRegistry.registerModelLayer(MOSQUITO, QuietForms::mosquito);
        EntityModelLayerRegistry.registerModelLayer(DROP, QuietForms::drop);
        EntityModelLayerRegistry.registerModelLayer(QUILT, QuietForms::quilt);
        EntityRendererRegistry.register(QuietThings.SEAT, EmptyEntityRenderer::new);
        EntityRendererRegistry.register(QuietThings.WARD, WardRenderer::new);
        EntityRendererRegistry.register(QuietThings.LIGHT, Light::new);
        EntityRendererRegistry.register(QuietThings.MOSQUITO, Mosquito::new);
        EntityRendererRegistry.register(QuietThings.DROP, Drop::new);
        EntityRendererRegistry.register(QuietThings.SLEEPLESS, context -> (EntityRenderer)new Watcher(context));
        WardRenderer.lids();
    }

    private static final class Mosquito extends MobEntityRenderer<MosquitoEntity, QuietModels.Mosquito> {
        private static final Identifier SKIN = skin("mosquito");
        private static final RenderLayer GLOW = RenderLayer.getEyes(skin("mosquito_glow"));

        Mosquito(EntityRendererFactory.Context context) {
            super(context, new QuietModels.Mosquito(context.getPart(MOSQUITO)), 0.22F);
            // what it has drunk shines through its belly: nothing at first, and in the end like a lamp
            this.addFeature(new FeatureRenderer<>(this) {
                @Override
                public void render(MatrixStack matrices, VertexConsumerProvider consumers, int light, MosquitoEntity e, float limbAngle, float limbDistance, float tickDelta, float t, float headYaw, float headPitch) {
                    float full = this.getContextModel().full;
                    if (full > 0.02F && e.deathTime <= 0) {
                        this.getContextModel().belly(matrices, consumers.getBuffer(GLOW), 15728640, OverlayTexture.DEFAULT_UV, Math.min(1.0F, full * 1.2F) * (0.86F + 0.14F * MathHelper.sin(t * 0.3F)));
                    }
                }
            });
        }

        @Override
        public Identifier getTexture(MosquitoEntity e) {
            return SKIN;
        }

        @Override
        protected void scale(MosquitoEntity e, MatrixStack matrices, float delta) {
            float k = 0.74F * (1.0F - MathHelper.clamp(e.deathTime / 20.0F, 0.0F, 1.0F) * 0.35F);
            matrices.scale(k, k, k);
        }

        @Override
        protected int getBlockLight(MosquitoEntity e, BlockPos pos) {
            return Math.max(5, super.getBlockLight(e, pos));
        }
    }

    private static final class Drop extends MobEntityRenderer<DropEntity, QuietModels.Drop> {
        private static final Identifier SKIN = skin("drop");

        Drop(EntityRendererFactory.Context context) {
            super(context, new QuietModels.Drop(context.getPart(DROP)), 0.36F);
        }

        @Override
        public Identifier getTexture(DropEntity e) {
            return SKIN;
        }

        @Override
        protected float getLyingAngle(DropEntity e) {
            return 0.0F;
        }

        @Override
        protected int getBlockLight(DropEntity e, BlockPos pos) {
            return Math.max(9, super.getBlockLight(e, pos));
        }
    }

    private static final class Watcher extends MobEntityRenderer<SleeplessEntity, SleeplessModel> {
        private static final Identifier SKIN = Dreamrift.id("textures/entity/sleepless.png"), STAIN = skin("stain");
        private static final RenderLayer EYES = RenderLayer.getEyes(Dreamrift.id("textures/entity/sleepless_eyes.png"));

        Watcher(EntityRendererFactory.Context context) {
            super(context, new QuietModels.Watcher(context.getPart(SleeplessModel.LAYER)), 0.4F);
            this.addFeature(new EyesFeatureRenderer<>(this) {
                @Override
                public RenderLayer getEyesTexture() {
                    return EYES;
                }
            });
        }

        @Override
        public Identifier getTexture(SleeplessEntity e) {
            return SKIN;
        }

        @Override
        public void render(SleeplessEntity entity, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
            super.render(entity, yaw, delta, matrices, consumers, light);
            if (entity instanceof WatcherEntity e) {
                float sunk = MathHelper.lerp(delta, e.sunkBefore, e.sunk);
                if (sunk > 0.02F) {
                    stain(e, sunk, delta, matrices, consumers);
                }
            }
        }

        /** Where one of them is in a wall, the wall goes dark on both sides, in its shape. */
        private static void stain(WatcherEntity e, float sunk, float delta, MatrixStack matrices, VertexConsumerProvider consumers) {
            double x = MathHelper.lerp(delta, e.lastRenderX, e.getX()), y = MathHelper.lerp(delta, e.lastRenderY, e.getY()), z = MathHelper.lerp(delta, e.lastRenderZ, e.getZ());
            BlockPos in = BlockPos.ofFloored(x, y + 0.6, z);
            Direction way = Direction.fromRotation(e.getYaw());
            for (Direction d : new Direction[]{way, way.getOpposite()}) {
                BlockPos wall = in;
                for (int k = 0; k < 2 && !full(e, wall); k++) {
                    wall = wall.offset(d.getOpposite());
                }
                for (int k = 0; k < 2 && full(e, wall.offset(d)); k++) {
                    wall = wall.offset(d);
                }
                BlockPos out = wall.offset(d);
                if (!full(e, wall) || full(e, out)) {
                    continue;
                }
                double fx = wall.getX() + 0.5 + d.getOffsetX() * 0.508, fz = wall.getZ() + 0.5 + d.getOffsetZ() * 0.508;
                // (the nearer it is to this side, the darker)
                double off = Math.abs((d.getAxis() == Direction.Axis.X ? x - fx : z - fz));
                float a = sunk * (float)MathHelper.clamp(1.25 - off * 0.7, 0.25, 1.0) * 0.94F;
                double along = d.getAxis() == Direction.Axis.X ? z : x;
                matrices.push();
                matrices.translate(d.getAxis() == Direction.Axis.X ? fx - x : along - x, 0.0, d.getAxis() == Direction.Axis.X ? along - z : fz - z);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-d.asRotation()));
                float t = e.age + delta, w = 0.62F + MathHelper.sin(t * 0.19F) * 0.02F, h = 2.04F + MathHelper.sin(t * 0.13F) * 0.03F;
                Matrix4f m = matrices.peek().getPositionMatrix();
                Matrix3f n = matrices.peek().getNormalMatrix();
                VertexConsumer v = consumers.getBuffer(RenderLayer.getEntityTranslucent(STAIN));
                int light = WorldRenderer.getLightmapCoordinates(e.getWorld(), out);
                corner(v, m, n, -w, h, 0.0F, 1.0F, 0.0F, a, light);
                corner(v, m, n, -w, 0.0F, 0.0F, 1.0F, 1.0F, a, light);
                corner(v, m, n, w, 0.0F, 0.0F, 0.0F, 1.0F, a, light);
                corner(v, m, n, w, h, 0.0F, 0.0F, 0.0F, a, light);
                matrices.pop();
            }
        }

        private static boolean full(WatcherEntity e, BlockPos at) {
            BlockState s = e.getWorld().getBlockState(at);
            return !s.isAir() && !s.getCollisionShape(e.getWorld(), at).isEmpty();
        }

        private static void corner(VertexConsumer v, Matrix4f m, Matrix3f n, float x, float y, float z, float u, float w, float a, int light) {
            v.vertex(m, x, y, z).color(1.0F, 1.0F, 1.0F, a).texture(u, w).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, 0.0F, 0.0F, 1.0F).next();
        }
    }

    /** A drop of moonlight: it hangs a little over the ground, and shines. */
    private static final class Light extends EntityRenderer<LightEntity> {
        private static final Identifier SKIN = skin("light");
        private static final RenderLayer DROP = RenderLayer.getEntityCutoutNoCull(SKIN), GLOW = RenderLayer.getEyes(skin("light_glow"));

        Light(EntityRendererFactory.Context context) {
            super(context);
            this.shadowRadius = 0.0F;
        }

        @Override
        public Identifier getTexture(LightEntity e) {
            return SKIN;
        }

        @Override
        protected int getBlockLight(LightEntity e, BlockPos pos) {
            return 15;
        }

        @Override
        public void render(LightEntity e, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
            float t = e.age + delta + e.getId() * 7;
            matrices.push();
            matrices.translate(0.0F, 0.20F + MathHelper.sin(t * 0.09F) * 0.04F, 0.0F);
            matrices.multiply(this.dispatcher.getRotation());
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
            sheet(matrices, consumers.getBuffer(DROP), 0.17F, 1.0F);
            float glow = 0.62F + 0.16F * MathHelper.sin(t * 0.13F);
            sheet(matrices, consumers.getBuffer(GLOW), 0.42F, glow);
            matrices.pop();
            super.render(e, yaw, delta, matrices, consumers, light);
        }

        private static void sheet(MatrixStack matrices, VertexConsumer v, float w, float c) {
            Matrix4f m = matrices.peek().getPositionMatrix();
            Matrix3f n = matrices.peek().getNormalMatrix();
            float[][] at = {{-w, -w, 0.0F, 1.0F}, {w, -w, 1.0F, 1.0F}, {w, w, 1.0F, 0.0F}, {-w, w, 0.0F, 0.0F}};
            for (float[] p : at) {
                v.vertex(m, p[0], p[1], 0.0F).color(c, c, c, 1.0F).texture(p[2], p[3]).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(n, 0.0F, 1.0F, 0.0F).next();
            }
        }
    }
}
