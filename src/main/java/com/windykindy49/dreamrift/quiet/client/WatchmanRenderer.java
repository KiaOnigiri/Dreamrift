package com.windykindy49.dreamrift.quiet.client;

import com.windykindy49.dreamrift.quiet.entity.WatchmanEntity;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

/** The Night Watchman, and after him his cart, which goes its own way about every corner. */
final class WatchmanRenderer extends MobEntityRenderer<WatchmanEntity, WatchmanRenderer.Man> {
    private static final Identifier SKIN = QuietRenderers.skin("watchman");
    private static final RenderLayer GLOW = RenderLayer.getEyes(QuietRenderers.skin("watchman_glow"));

    WatchmanRenderer(EntityRendererFactory.Context context) {
        super(context, new Man(context.getPart(QuietRenderers.WATCHMAN)), 0.45F);
        this.addFeature(new FeatureRenderer<>(this) {
            @Override
            public void render(MatrixStack matrices, VertexConsumerProvider consumers, int light, WatchmanEntity e, float limbAngle, float limbDistance, float delta, float t, float headYaw, float headPitch) {
                float c = 0.88F + 0.12F * MathHelper.sin(t * 0.61F) * MathHelper.sin(t * 0.17F);
                this.getContextModel().hips.render(matrices, consumers.getBuffer(GLOW), 15728880, OverlayTexture.DEFAULT_UV, c, c, c, 1.0F);
            }
        });
    }

    @Override
    public Identifier getTexture(WatchmanEntity e) {
        return SKIN;
    }

    @Override
    protected int getBlockLight(WatchmanEntity e, BlockPos pos) {
        return Math.max(11, super.getBlockLight(e, pos));
    }

    @Override
    public void render(WatchmanEntity e, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
        super.render(e, yaw, delta, matrices, consumers, light);
        if (e.cart == null || e.cartBefore == null) {
            return;
        }
        Vec3d here = new Vec3d(MathHelper.lerp(delta, e.lastRenderX, e.getX()), MathHelper.lerp(delta, e.lastRenderY, e.getY()), MathHelper.lerp(delta, e.lastRenderZ, e.getZ())), at = e.cartBefore.lerp(e.cart, delta);
        float turn = MathHelper.lerpAngleDegrees(delta, e.cartYawBefore, e.cartYaw), wheels = MathHelper.lerp(delta, e.wheelsBefore, e.wheels), t = e.age + delta;
        matrices.push();
        matrices.translate(at.x - here.x, at.y - here.y, at.z - here.z);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - turn));
        matrices.scale(-1.0F, -1.0F, 1.0F);
        matrices.translate(0.0F, -1.501F, 0.0F);
        ModelPart cart = this.model.cart(wheels, t);
        int own = WorldRenderer.getLightmapCoordinates(e.getWorld(), BlockPos.ofFloored(at.x, at.y + 1.0, at.z));
        cart.render(matrices, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN)), Math.max(own & 0xFF, 144) | own & 0xFF0000, OverlayTexture.DEFAULT_UV);
        cart.render(matrices, consumers.getBuffer(GLOW), 15728880, OverlayTexture.DEFAULT_UV, 0.9F, 0.9F, 0.9F, 1.0F);
        matrices.pop();
    }

    static final class Man extends EntityModel<WatchmanEntity> {
        private final ModelPart root, hips, cart, body, tails, scarf, head, whiskers, capA, capB, capC, pole, lantern, clapper, ball, box, cat, catTail, clock;
        private final ModelPart[] arm = new ModelPart[2], fore = new ModelPart[2], leg = new ModelPart[2], boot = new ModelPart[2], wheel = new ModelPart[2];
        private float delta;

        Man(ModelPart root) {
            super(RenderLayer::getEntityCutoutNoCull);
            this.root = root;
            this.hips = root.getChild("hips");
            this.cart = root.getChild("cart");
            this.body = this.hips.getChild("body");
            this.tails = this.body.getChild("tails");
            this.scarf = this.body.getChild("scarf_end");
            this.head = this.body.getChild("head");
            this.whiskers = this.head.getChild("whiskers");
            this.capA = this.head.getChild("cap");
            this.capB = this.capA.getChild("cap_b");
            this.capC = this.capB.getChild("cap_c");
            this.clapper = this.body.getChild("clapper");
            this.ball = this.clapper.getChild("ball");
            for (int k = 0; k < 2; k++) {
                String side = k == 0 ? "_l" : "_r";
                this.arm[k] = this.body.getChild("arm" + side);
                this.fore[k] = this.arm[k].getChild("fore" + side);
                this.leg[k] = this.hips.getChild("leg" + side);
                this.boot[k] = this.leg[k].getChild("boot" + side);
                this.wheel[k] = this.cart.getChild("wheel" + side);
            }
            this.pole = this.fore[0].getChild("pole");
            this.lantern = this.pole.getChild("lantern");
            this.box = this.cart.getChild("box");
            this.cat = this.box.getChild("awning").getChild("cat");
            this.catTail = this.cat.getChild("cat_tail");
            this.clock = this.box.getChild("clock");
        }

        @Override
        public void animateModel(WatchmanEntity e, float limbAngle, float limbDistance, float tickDelta) {
            this.delta = tickDelta;
        }

        @Override
        public void setAngles(WatchmanEntity e, float limbAngle, float limbDistance, float t, float headYaw, float headPitch) {
            this.root.traverse().forEach(ModelPart::resetTransform);
            float w = Math.min(1.0F, limbDistance * 1.7F), a = limbAngle * 0.62F, step = MathHelper.sin(a), claps = MathHelper.lerp(this.delta, e.clapBefore, e.clap), air = MathHelper.sin(t * 0.063F);
            // he walks as somebody does who has the whole night for it
            this.hips.pivotY -= Math.abs(MathHelper.cos(a)) * 0.7F * w;
            this.body.pitch += 0.10F * w + air * 0.012F;
            this.body.roll = step * 0.045F * w;
            this.body.yaw = step * 0.05F * w;
            this.tails.pitch = -0.10F * w + Math.abs(step) * 0.10F * w;
            this.scarf.pitch += -0.35F * w + step * 0.10F * w + air * 0.04F;
            this.head.yaw = headYaw * 0.017453292F * 0.8F;
            this.head.pitch = headPitch * 0.017453292F * 0.8F - 0.08F * w + air * 0.02F;
            boolean talks = e.hasCustomer();
            this.whiskers.pitch = talks ? Math.max(0.0F, MathHelper.sin(t * 0.9F) * MathHelper.sin(t * 0.23F)) * 0.22F : 0.0F;
            // his cap comes after him, and the tassel after the cap
            this.capB.pitch += -0.12F * w + step * 0.07F * w + air * 0.04F;
            this.capC.roll += MathHelper.sin(t * 0.09F) * 0.07F + step * 0.16F * w;
            this.capC.pitch += -step * 0.10F * w;
            for (int k = 0; k < 2; k++) {
                float swing = MathHelper.sin(a + (k == 0 ? 0.0F : MathHelper.PI));
                this.leg[k].pitch = swing * 0.62F * w;
                this.boot[k].pitch = Math.max(0.0F, -swing) * 0.30F * w;
            }
            // the left has the pole: it is set down with every other step. The right draws the cart behind him, or strikes the clapper
            float pole = MathHelper.sin(a * 0.5F) * 0.20F * w;
            this.arm[0].pitch += -0.42F + pole;
            this.fore[0].pitch += -0.52F;
            this.pole.pitch = 1.36F - pole * 0.8F;
            this.lantern.pitch = -(this.pole.pitch + this.fore[0].pitch + this.arm[0].pitch + this.body.pitch) + MathHelper.sin(t * 0.12F) * 0.09F + step * 0.16F * w;
            this.lantern.roll = MathHelper.sin(t * 0.083F) * 0.07F;
            this.arm[1].pitch += MathHelper.lerp(claps, 0.62F * Math.max(w, 0.35F), -0.95F);
            this.arm[1].roll += MathHelper.lerp(claps, 0.0F, -0.25F);
            this.fore[1].pitch += MathHelper.lerp(claps, 0.28F, -0.55F);
            float hit = claps * (MathHelper.sin(t * 0.698F) > 0.2F ? 1.0F : 0.0F);
            this.clapper.roll += claps * (0.35F + hit * 0.45F);
            this.clapper.pitch += claps * -0.9F;
            this.clapper.pivotY -= claps * 4.0F;
            this.clapper.pivotZ -= claps * 3.0F;
            this.ball.roll = claps * (hit > 0.5F ? -0.2F : 1.1F);
        }

        ModelPart cart(float wheels, float t) {
            this.wheel[0].pitch = this.wheel[1].pitch = wheels;
            float shake = MathHelper.sin(wheels * 3.0F) * 0.014F;
            this.box.pitch += shake;
            this.box.roll = MathHelper.cos(wheels * 2.3F) * 0.012F;
            // whoever lies up there breathes, and the end of a tail is never quite asleep
            this.cat.yScale = 1.0F + MathHelper.sin(t * 0.07F) * 0.04F;
            this.catTail.yaw = 1.5708F + MathHelper.sin(t * 0.045F) * 0.16F;
            this.clock.roll = MathHelper.sin(t * 0.11F) * 0.05F + shake * 3.0F;
            return this.cart;
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float r, float g, float b, float a) {
            this.hips.render(matrices, vertices, light, overlay, r, g, b, a);
        }
    }
}
