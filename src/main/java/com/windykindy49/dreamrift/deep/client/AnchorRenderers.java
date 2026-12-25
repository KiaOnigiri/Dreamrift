package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.block.AnchorBlocks;
import com.windykindy49.dreamrift.deep.client.model.AnchormanModel;
import com.windykindy49.dreamrift.deep.client.model.ThrownModels;
import com.windykindy49.dreamrift.deep.entity.AnchormanEntity;
import com.windykindy49.dreamrift.deep.entity.HookEntity;
import com.windykindy49.dreamrift.deep.entity.LooseDreamEntity;
import com.windykindy49.dreamrift.deep.entity.Thrown;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** Those who live in the Forest of Anchors, and what is thrown on a chain, as they are seen. */
final class AnchorRenderers {
    /** Two views of a thin chain side by side, three texels wide each; it goes on for ever downwards. */
    static final Identifier CHAIN = skin("tether");

    private AnchorRenderers() {
    }

    static Identifier skin(String name) {
        return DeepClient.picture("entity/deep/" + name);
    }

    // ---- a chain between two spots
    /** Draws a chain from one spot to another, told from where the matrices stand; {@code sag} is how far it hangs through in the middle, in blocks. */
    static void chain(MatrixStack matrices, VertexConsumerProvider to, Vec3d a, Vec3d b, double sag, double size, int lightA, int lightB) {
        VertexConsumer buf = to.getBuffer(RenderLayer.getEntityCutoutNoCull(CHAIN));
        Vec3d way = b.subtract(a);
        double far = way.length();
        if (far < 0.02) {
            return;
        }
        int n = sag > 0.01 ? MathHelper.clamp((int)(far / 1.5), 2, 18) : 1;
        Vec3d was = a;
        float v = 0.0F;
        for (int i = 1; i <= n; i++) {
            double t = i / (double)n;
            Vec3d now = a.add(way.multiply(t)).add(0.0, -Math.sin(Math.PI * t) * sag, 0.0), d = now.subtract(was);
            float long_ = (float)(d.length() / size), v1 = v + long_;
            Vec3d side = Math.abs(d.y) > 0.98 * d.length() ? new Vec3d(1.0, 0.0, 0.0) : new Vec3d(-d.z, 0.0, d.x).normalize(), up = side.crossProduct(d).normalize();
            double half = size * 1.5 / 16.0;
            int l0 = blend(lightA, lightB, (i - 1) / (float)n), l1 = blend(lightA, lightB, i / (float)n);
            // two strips that cross, turned half between flat and upright, so that both are seen from anywhere
            Vec3d one = side.add(up).multiply(half * 0.7071), two = side.subtract(up).multiply(half * 0.7071);
            strip(matrices, buf, was, now, one, 0.0F, 3.0F / 16.0F, v, v1, l0, l1);
            strip(matrices, buf, was, now, two, 3.0F / 16.0F, 6.0F / 16.0F, v, v1, l0, l1);
            was = now;
            v = v1;
        }
    }

    private static int blend(int a, int b, float t) {
        int block = (int)MathHelper.lerp(t, a & 0xFFFF, b & 0xFFFF), sky = (int)MathHelper.lerp(t, a >> 16 & 0xFFFF, b >> 16 & 0xFFFF);
        return block & 0xFFF0 | (sky & 0xFFF0) << 16;
    }

    private static void strip(MatrixStack matrices, VertexConsumer buf, Vec3d a, Vec3d b, Vec3d half, float u0, float u1, float v0, float v1, int l0, int l1) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f k = matrices.peek().getNormalMatrix();
        put(buf, m, k, a.subtract(half), u0, v0, l0);
        put(buf, m, k, a.add(half), u1, v0, l0);
        put(buf, m, k, b.add(half), u1, v1, l1);
        put(buf, m, k, b.subtract(half), u0, v1, l1);
    }

    private static void put(VertexConsumer buf, Matrix4f m, Matrix3f k, Vec3d p, float u, float v, int light) {
        buf.vertex(m, (float)p.x, (float)p.y, (float)p.z).color(255, 255, 255, 255).texture(u, v).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(k, 0.0F, 1.0F, 0.0F).next();
    }

    private static int light(Entity by, Vec3d at) {
        return WorldRenderer.getLightmapCoordinates(by.getWorld(), BlockPos.ofFloored(at));
    }

    // ---- the Anchorman
    static final class Crab extends MobEntityRenderer<AnchormanEntity, AnchormanModel> {
        private static final Identifier SKIN = skin("anchorman");
        private static final RenderLayer GLOW = RenderLayer.getEyes(skin("anchorman_glow"));

        Crab(EntityRendererFactory.Context context) {
            super(context, new AnchormanModel(context.getPart(AnchormanModel.LAYER)), 1.2F);
            this.addFeature(new FeatureRenderer<>(this) {
                @Override
                public void render(MatrixStack matrices, VertexConsumerProvider to, int light, AnchormanEntity crab, float a, float b, float c, float d, float e, float f) {
                    this.getContextModel().render(matrices, to.getBuffer(GLOW), 0xF000F0, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
                }
            });
        }

        @Override
        public Identifier getTexture(AnchormanEntity crab) {
            return SKIN;
        }

        @Override
        protected float getLyingAngle(AnchormanEntity crab) {
            return 0.0F;                                                     // it does not tip over when it dies: it sinks down where it stands
        }
    }

    // ---- what is thrown on a chain
    static final class OnChain extends EntityRenderer<Thrown> {
        private final ModelPart model;
        private final Identifier skin;
        private final float size;

        OnChain(EntityRendererFactory.Context context, net.minecraft.client.render.entity.model.EntityModelLayer layer, String skin, float size) {
            super(context);
            this.model = context.getPart(layer);
            this.skin = skin(skin);
            this.size = size;
        }

        @Override
        public Identifier getTexture(Thrown thing) {
            return this.skin;
        }

        @Override
        public boolean shouldRender(Thrown thing, net.minecraft.client.render.Frustum frustum, double x, double y, double z) {
            return thing.shouldRender(thing.squaredDistanceTo(x, y, z));     // the chain is seen where the hook is not
        }

        @Override
        public void render(Thrown thing, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider to, int light) {
            Entity owner = thing.owner();
            Vec3d here = thing.getLerpedPos(delta), mid = new Vec3d(0.0, thing.getHeight() / 2.0, 0.0);
            if (owner != null) {
                Vec3d root = thing.root(owner, delta).subtract(here);
                boolean slack = thing.state() == Thrown.FLIES || thing.state() == Thrown.BACK;
                int far = light(thing, thing.root(owner, delta));
                chain(matrices, to, root, mid, slack ? root.distanceTo(mid) * 0.05 : 0.0, 1.0, far, light);
                Entity who = thing.caught();
                if (thing instanceof HookEntity hook && who != null && thing.state() == Thrown.HOLDS) {
                    // from the weak link on to whoever hangs on it
                    chain(matrices, to, mid, who.getLerpedPos(delta).subtract(here).add(0.0, who.getHeight() * 0.62, 0.0), 0.0, 1.0, light, light);
                    this.link(hook, matrices, to, light, delta);
                    return;
                }
            }
            matrices.push();
            matrices.translate(mid.x, mid.y, mid.z);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(MathHelper.lerpAngleDegrees(delta, thing.prevYaw, thing.getYaw())));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-MathHelper.lerp(delta, thing.prevPitch, thing.getPitch())));
            if (thing.state() == Thrown.FLIES && thing instanceof HookEntity) {
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((thing.age + delta) * 14.0F));
            }
            matrices.scale(this.size, this.size, this.size);
            this.model.render(matrices, to.getBuffer(RenderLayer.getEntityCutoutNoCull(this.skin)), light, OverlayTexture.DEFAULT_UV);
            matrices.pop();
            super.render(thing, yaw, delta, matrices, to, light);
        }

        /** The one link one can break: larger than the others, and with each blow it is bent a little more and shows more light. */
        private void link(HookEntity hook, MatrixStack matrices, VertexConsumerProvider to, int light, float delta) {
            matrices.push();
            matrices.translate(0.0, hook.getHeight() / 2.0, 0.0);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(MathHelper.lerpAngleDegrees(delta, hook.prevYaw, hook.getYaw())));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F - hook.getPitch()));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(45.0F + hook.hits() * 9.0F));
            float beat = 1.0F + 0.05F * MathHelper.sin((hook.age + delta) * 0.4F);
            matrices.scale(0.72F * beat, 0.72F * beat, 0.72F * beat);
            VertexConsumer buf = to.getBuffer(RenderLayer.getEntityCutoutNoCull(CHAIN));
            Matrix4f m = matrices.peek().getPositionMatrix();
            Matrix3f k = matrices.peek().getNormalMatrix();
            float u0 = 8.0F / 16.0F, u1 = 1.0F, v0 = hook.hits() * 5.0F / 16.0F, v1 = v0 + 5.0F / 16.0F;
            int l = Math.max(light & 0xFFFF, 0x80 + hook.hits() * 0x30) | light & 0xFFFF0000;
            for (int side = 0; side < 2; side++) {
                Vec3d w = side == 0 ? new Vec3d(0.31, 0.0, 0.0) : new Vec3d(0.0, 0.0, 0.31), h = new Vec3d(0.0, 0.5, 0.0);
                put(buf, m, k, w.negate().add(h), u0, v0, l);
                put(buf, m, k, w.negate().subtract(h), u1, v0, l);
                put(buf, m, k, w.subtract(h), u1, v1, l);
                put(buf, m, k, w.add(h), u0, v1, l);
            }
            matrices.pop();
        }
    }

    // ---- the ferrywoman's dream, while it is loose
    static final class Loose extends EntityRenderer<LooseDreamEntity> {
        Loose(EntityRendererFactory.Context context) {
            super(context);
        }

        @Override
        public Identifier getTexture(LooseDreamEntity dream) {
            return CHAIN;
        }

        @Override
        public void render(LooseDreamEntity dream, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider to, int light) {
            float t = dream.age + delta, sx = MathHelper.lerp(delta, dream.prevSwayX, dream.swayX), sz = MathHelper.lerp(delta, dream.prevSwayZ, dream.swayZ);
            Vec3d was = Vec3d.ZERO;
            for (int i = 1; i <= LooseDreamEntity.LINKS; i++) {
                double k = i / (double)LooseDreamEntity.LINKS, w = Math.sin(t * 0.05 + i * 0.7) * 0.07 * Math.sin(k * Math.PI);
                Vec3d now = new Vec3d(sx * k * k * 2.2 + w, i, sz * k * k * 2.2 + Math.cos(t * 0.043 + i * 0.6) * 0.07 * Math.sin(k * Math.PI));
                chain(matrices, to, was, now, 0.0, 1.0, light, light);
                was = now;
            }
            matrices.push();
            matrices.translate(was.x, was.y, was.z);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotation(MathHelper.clamp(-sx * 0.6F, -0.4F, 0.4F)));
            matrices.multiply(RotationAxis.POSITIVE_X.rotation(MathHelper.clamp(sz * 0.6F, -0.4F, 0.4F)));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(t * 0.6F));
            matrices.translate(-0.5F, 0.0F, -0.5F);
            MinecraftClient.getInstance().getBlockRenderManager().renderBlockAsEntity(DeepThings.DREAM.getDefaultState().with(AnchorBlocks.Dream.KIND, AnchorBlocks.Dream.HERS), matrices, to, 0xF000E0, OverlayTexture.DEFAULT_UV);
            matrices.pop();
            if (!MinecraftClient.getInstance().isPaused() && dream.getWorld().random.nextInt(24) == 0) {
                double a = t * 0.31;
                dream.getWorld().addParticle(DeepThings.MOTH, dream.getX() + was.x + Math.cos(a) * 1.4, dream.getY() + was.y + 1.0, dream.getZ() + was.z + Math.sin(a) * 1.4, Math.cos(a) * 1.4, 0.0, Math.sin(a) * 1.4);
            }
            super.render(dream, yaw, delta, matrices, to, light);
        }
    }

    static OnChain hook(EntityRendererFactory.Context context) {
        return new OnChain(context, ThrownModels.HOOK, "hook", 1.35F);
    }

    static OnChain harpoon(EntityRendererFactory.Context context) {
        return new OnChain(context, ThrownModels.HARPOON, "harpoon", 1.0F);
    }
}
