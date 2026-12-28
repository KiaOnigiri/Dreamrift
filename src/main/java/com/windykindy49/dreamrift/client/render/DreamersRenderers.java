package com.windykindy49.dreamrift.client.render;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.PlayerDreams;
import com.windykindy49.dreamrift.entity.EchoEntity;
import com.windykindy49.dreamrift.entity.MemoryShardEntity;
import com.windykindy49.dreamrift.entity.RagGuardianEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** How the things of players' dreams are drawn: the shards of memory, the echoes of the waking, the rag guardian. */
public final class DreamersRenderers {
    private DreamersRenderers() {
    }

    private static void quad(MatrixStack matrices, VertexConsumer buf, float w, float h0, float h1, float u0, float u1, float r, float g, float b, float a) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f n = matrices.peek().getNormalMatrix();
        buf.vertex(m, -w, h0, 0.0F).color(r, g, b, a).texture(u0, 1.0F).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, 0.0F, 1.0F, 0.0F).next();
        buf.vertex(m, w, h0, 0.0F).color(r, g, b, a).texture(u1, 1.0F).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, 0.0F, 1.0F, 0.0F).next();
        buf.vertex(m, w, h1, 0.0F).color(r, g, b, a).texture(u1, 0.0F).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, 0.0F, 1.0F, 0.0F).next();
        buf.vertex(m, -w, h1, 0.0F).color(r, g, b, a).texture(u0, 0.0F).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, 0.0F, 1.0F, 0.0F).next();
    }

    /** A shard of memory: a splinter of light that turns slowly, in the colour of what it remembers, with a glow about it. */
    public static class Shard extends EntityRenderer<MemoryShardEntity> {
        private static final Identifier TEXTURE = Dreamrift.id("textures/entity/memory_shard.png");
        private static final RenderLayer LAYER = RenderLayer.getEntityTranslucentEmissive(TEXTURE);

        public Shard(EntityRendererFactory.Context context) {
            super(context);
        }

        @Override
        public Identifier getTexture(MemoryShardEntity entity) {
            return TEXTURE;
        }

        @Override
        public void render(MemoryShardEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
            float age = entity.age + tickDelta + entity.getId() * 3.7F;
            float r = 1.0F, g = 0.86F, b = 0.5F;
            switch (entity.getKind()) {
                case PlayerDreams.DEATH -> {
                    g = 0.45F;
                    b = 0.4F;
                }
                case PlayerDreams.CHEST -> {
                    r = 0.5F;
                    g = 0.95F;
                    b = 0.85F;
                }
                case PlayerDreams.KILLS -> {
                    r = 0.8F;
                    g = 0.62F;
                    b = 1.0F;
                }
                case com.windykindy49.dreamrift.core.Uninvited.KIND -> {
                    // his bundle: the colour of a dream that is nobody's any more
                    r = 0.62F;
                    g = 0.6F;
                    b = 0.78F;
                }
                default -> {
                }
            }
            VertexConsumer buf = vertexConsumers.getBuffer(LAYER);
            matrices.push();
            matrices.translate(0.0F, 0.4F + MathHelper.sin(age * 0.06F) * 0.1F, 0.0F);
            // the glow faces whoever looks; the splinter itself turns, and is drawn as two crossed planes so that it has a body from every side
            matrices.push();
            matrices.multiply(this.dispatcher.getRotation());
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
            quad(matrices, buf, 0.62F, -0.62F, 0.62F, 0.5F, 1.0F, r, g, b, 0.4F + 0.15F * MathHelper.sin(age * 0.11F));
            matrices.pop();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(age * 2.2F));
            for (int i = 0; i < 2; i++) {
                quad(matrices, buf, 0.26F, -0.45F, 0.45F, 0.0F, 0.5F, r, g, b, 1.0F);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90.0F));
            }
            matrices.pop();
            super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
        }
    }

    /** An echo: a pale standing shape with no features, as tall as whoever casts it, that wavers like something seen through water. */
    public static class Echo extends EntityRenderer<EchoEntity> {
        private static final Identifier TEXTURE = Dreamrift.id("textures/entity/echo.png");
        private static final RenderLayer LAYER = RenderLayer.getEntityTranslucentEmissive(TEXTURE);

        public Echo(EntityRendererFactory.Context context) {
            super(context);
        }

        @Override
        public Identifier getTexture(EchoEntity entity) {
            return TEXTURE;
        }

        @Override
        public void render(EchoEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
            float age = entity.age + tickDelta + entity.getId() * 9.1F;
            float tall = Math.max(0.5F, entity.getTall());
            float sway = MathHelper.sin(age * 0.08F) * 0.04F;
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-this.dispatcher.camera.getYaw()));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(sway * 40.0F));
            float a = 0.46F + 0.12F * MathHelper.sin(age * 0.05F);
            quad(matrices, vertexConsumers.getBuffer(LAYER), tall * (0.34F + sway), 0.0F, tall * 1.08F, 0.0F, 1.0F, 0.82F, 0.88F, 1.0F, a);
            matrices.pop();
        }
    }

    /**
     * The rag guardian: a small doll sewn of patches, with buttons for eyes, a mop of yarn in two bunches and a bell at its neck. When it has someone
     * to follow, its head jerks, its arms go up and the bell will not be still.
     */
    public static class Doll extends EntityModel<RagGuardianEntity> {
        public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("rag_guardian"), "main");
        private final ModelPart root, head, bunchLeft, bunchRight, bell, skirt, armLeft, armRight, legLeft, legRight;

        public Doll(ModelPart part) {
            this.root = part.getChild("root");
            this.head = this.root.getChild("head");
            this.bunchLeft = this.head.getChild("bunch_left");
            this.bunchRight = this.head.getChild("bunch_right");
            this.bell = this.root.getChild("bell");
            this.skirt = this.root.getChild("skirt");
            this.armLeft = this.root.getChild("arm_left");
            this.armRight = this.root.getChild("arm_right");
            this.legLeft = this.root.getChild("leg_left");
            this.legRight = this.root.getChild("leg_right");
        }

        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData root = data.getRoot().addChild("root", ModelPartBuilder.create().uv(20, 18).cuboid(-2.5F, 0.0F, -1.5F, 5.0F, 5.0F, 3.0F), ModelTransform.pivot(0.0F, 15.0F, 0.0F));
            ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-3.5F, -7.0F, -3.0F, 7.0F, 7.0F, 6.0F).uv(50, 10).cuboid(-3.0F, -5.0F, -3.6F, 2.0F, 2.0F, 1.0F).uv(20, 13).cuboid(1.0F, -5.0F, -3.6F, 2.0F, 2.0F, 1.0F), ModelTransform.pivot(0.0F, 0.4F, 0.0F));
            head.addChild("mop", ModelPartBuilder.create().uv(26, 0).cuboid(-4.0F, -8.0F, -3.5F, 8.0F, 3.0F, 7.0F).uv(0, 13).cuboid(-3.7F, -5.6F, 0.6F, 7.0F, 5.0F, 3.0F), ModelTransform.NONE);
            head.addChild("bunch_left", ModelPartBuilder.create().uv(56, 8).cuboid(-0.5F, -1.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.of(3.8F, -5.2F, 0.4F, 0.0F, 0.0F, -0.35F));
            head.addChild("bunch_right", ModelPartBuilder.create().uv(56, 8).mirrored().cuboid(-1.5F, -1.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.of(-3.8F, -5.2F, 0.4F, 0.0F, 0.0F, 0.35F));
            root.addChild("bell", ModelPartBuilder.create().uv(36, 18).cuboid(-1.5F, -0.4F, -1.0F, 3.0F, 3.0F, 2.0F), ModelTransform.pivot(0.0F, 0.7F, -1.8F));
            root.addChild("skirt", ModelPartBuilder.create().uv(26, 10).cuboid(-3.5F, 0.0F, -2.5F, 7.0F, 3.0F, 5.0F), ModelTransform.pivot(0.0F, 3.4F, 0.0F));
            root.addChild("arm_left", ModelPartBuilder.create().uv(56, 0).cuboid(-0.5F, -0.5F, -1.0F, 2.0F, 6.0F, 2.0F), ModelTransform.pivot(2.8F, 0.8F, 0.0F));
            root.addChild("arm_right", ModelPartBuilder.create().uv(56, 0).mirrored().cuboid(-1.5F, -0.5F, -1.0F, 2.0F, 6.0F, 2.0F), ModelTransform.pivot(-2.8F, 0.8F, 0.0F));
            root.addChild("leg_left", ModelPartBuilder.create().uv(50, 15).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.pivot(1.4F, 5.0F, 0.0F));
            root.addChild("leg_right", ModelPartBuilder.create().uv(50, 15).mirrored().cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.pivot(-1.4F, 5.0F, 0.0F));
            return TexturedModelData.of(data, 64, 32);
        }

        @Override
        public void setAngles(RagGuardianEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
            boolean alarmed = entity.isAlarmed();
            float t = animationProgress;
            float going = Math.min(1.0F, limbDistance * 2.0F);
            // it walks as a doll is walked: rocked from foot to foot, the legs thrown out stiff
            float rock = MathHelper.sin(limbAngle * 1.3F) * going;
            this.root.roll = rock * 0.16F + (alarmed ? MathHelper.sin(t * 1.3F) * 0.05F : 0.0F);
            this.root.pivotY = 15.0F - Math.abs(rock) * 0.6F - (alarmed ? Math.abs(MathHelper.sin(t * 0.45F)) * 1.2F : 0.0F);   // alarmed, it hops
            this.legLeft.pitch = MathHelper.cos(limbAngle * 1.3F) * 1.2F * limbDistance;
            this.legRight.pitch = -this.legLeft.pitch;
            this.legLeft.roll = -this.root.roll;
            this.legRight.roll = -this.root.roll;
            float flail = alarmed ? MathHelper.sin(t * 0.9F) * 0.5F : 0.0F;
            // a rag arm has no bone in it: it swings late, and further than it should
            float loose = MathHelper.cos(limbAngle * 1.3F + 3.14F - 0.7F) * 1.1F * limbDistance + MathHelper.sin(t * 0.07F) * 0.06F;
            this.armLeft.pitch = alarmed ? -2.4F + flail : loose;
            this.armRight.pitch = alarmed ? -2.4F - flail : -loose;
            this.armLeft.roll = -0.2F - Math.abs(rock) * 0.25F - (alarmed ? 0.3F : 0.0F);
            this.armRight.roll = 0.2F + Math.abs(rock) * 0.25F + (alarmed ? 0.3F : 0.0F);
            this.head.yaw = headYaw * 0.017453292F;
            this.head.pitch = headPitch * 0.017453292F + Math.abs(rock) * 0.06F;
            // the head is heavy for the neck: it lags behind the body's rocking and overshoots
            this.head.roll = (alarmed ? MathHelper.sin(t * 1.3F) * 0.25F : MathHelper.sin(t * 0.05F) * 0.06F) - MathHelper.sin(limbAngle * 1.3F - 0.8F) * 0.2F * going;
            // the bunches of yarn and the bell swing after the head and the body, later still
            float swing = (alarmed ? MathHelper.sin(t * 1.3F - 1.0F) * 0.45F : MathHelper.sin(t * 0.05F - 0.6F) * 0.05F) + MathHelper.sin(limbAngle * 1.3F - 1.5F) * 0.35F * going;
            this.bunchLeft.roll = -0.35F + swing;
            this.bunchRight.roll = 0.35F + swing;
            this.bunchLeft.pitch = MathHelper.cos(limbAngle * 1.3F - 1.5F) * 0.25F * going;
            this.bunchRight.pitch = -this.bunchLeft.pitch;
            this.bell.roll = (alarmed ? MathHelper.sin(t * 2.1F) * 0.6F : 0.0F) + MathHelper.sin(limbAngle * 1.3F - 1.0F) * 0.4F * going;
            this.skirt.roll = -this.root.roll * 0.5F;
            this.skirt.pitch = MathHelper.sin(limbAngle * 1.3F - 0.6F) * 0.08F * going;
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
            this.root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
        }
    }

    /** A woven guardian. What it is made of and how it moves is in {@link com.windykindy49.dreamrift.client.model.Figures.Woven}. */
    public static class Woven extends MobEntityRenderer<com.windykindy49.dreamrift.entity.WovenGuardianEntity, com.windykindy49.dreamrift.client.model.Figures.Woven> {
        private static final Identifier TEXTURE = Dreamrift.id("textures/entity/woven_guardian.png");
        private static final net.minecraft.client.render.RenderLayer EYES = net.minecraft.client.render.RenderLayer.getEyes(Dreamrift.id("textures/entity/woven_guardian_eyes.png"));

        public Woven(EntityRendererFactory.Context context) {
            super(context, new com.windykindy49.dreamrift.client.model.Figures.Woven(context.getPart(com.windykindy49.dreamrift.client.model.Figures.Woven.LAYER)), 0.4F);
            this.addFeature(new net.minecraft.client.render.entity.feature.EyesFeatureRenderer<>(this) {
                @Override
                public net.minecraft.client.render.RenderLayer getEyesTexture() {
                    return EYES;
                }
            });
        }

        @Override
        public Identifier getTexture(com.windykindy49.dreamrift.entity.WovenGuardianEntity entity) {
            return TEXTURE;
        }

        @Override
        protected void scale(com.windykindy49.dreamrift.entity.WovenGuardianEntity entity, MatrixStack matrices, float amount) {
            matrices.scale(1.08F, 1.12F, 1.08F);
        }
    }

    public static class Guardian extends MobEntityRenderer<RagGuardianEntity, Doll> {
        private static final Identifier TEXTURE = Dreamrift.id("textures/entity/rag_guardian.png");

        public Guardian(EntityRendererFactory.Context context) {
            super(context, new Doll(context.getPart(Doll.LAYER)), 0.25F);
        }

        @Override
        public Identifier getTexture(RagGuardianEntity entity) {
            return TEXTURE;
        }
    }
}
