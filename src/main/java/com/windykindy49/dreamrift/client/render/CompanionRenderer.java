package com.windykindy49.dreamrift.client.render;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.client.model.CloudSheepModel;
import com.windykindy49.dreamrift.client.model.FireflyModel;
import com.windykindy49.dreamrift.client.model.NightmarelingModel;
import com.windykindy49.dreamrift.client.model.WhaleCalfModel;
import com.windykindy49.dreamrift.entity.CompanionEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * A companion, or a wild one of its kind: a firefly as a warm light, a calf as a whale small enough to carry, a cloud sheep, a
 * nightmareling as the cub of a wandering nightmare, the size of a cat. By day all of them are the same thing: a spark at a shoulder. One in a collar wears
 * a ring of onirite light.
 */
public class CompanionRenderer extends EntityRenderer<CompanionEntity> {
    private static final Identifier SPARK = Dreamrift.id("textures/entity/companion_spark.png"), CALF = Dreamrift.id("textures/entity/whale_calf.png"),
        SHEEP = Dreamrift.id("textures/entity/cloud_sheep.png"), NIGHTMARELING = Dreamrift.id("textures/entity/nightmareling.png"), COLLAR = Dreamrift.id("textures/entity/companion_collar.png");
    private static final RenderLayer LIGHT = RenderLayer.getEntityTranslucentEmissive(SPARK), EYES = RenderLayer.getEyes(Dreamrift.id("textures/entity/nightmareling_eyes.png")),
        RING = RenderLayer.getEntityTranslucentEmissive(COLLAR);
    private final FireflyModel firefly;
    private final WhaleCalfModel calf;
    private final CloudSheepModel sheep;
    private final NightmarelingModel nightmareling;
    private final com.windykindy49.dreamrift.bed.client.BogeyLook bogey;
    private final com.windykindy49.dreamrift.bed.client.BogeyLook.Pose bogeys = new com.windykindy49.dreamrift.bed.client.BogeyLook.Pose();

    public CompanionRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.firefly = new FireflyModel(context.getPart(FireflyModel.LAYER));
        this.calf = new WhaleCalfModel(context.getPart(WhaleCalfModel.LAYER));
        this.sheep = new CloudSheepModel(context.getPart(CloudSheepModel.LAYER));
        this.nightmareling = new NightmarelingModel(context.getPart(NightmarelingModel.LAYER));
        this.bogey = new com.windykindy49.dreamrift.bed.client.BogeyLook(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public Identifier getTexture(CompanionEntity entity) {
        return switch (entity.getKind()) {
            case CompanionEntity.CALF -> CALF;
            case CompanionEntity.SHEEP -> SHEEP;
            case CompanionEntity.NIGHTMARELING -> NIGHTMARELING;
            default -> FireflyModel.TEXTURE;
        };
    }

    private static void quad(MatrixStack matrices, VertexConsumer buf, float size, float u0, float u1, float r, float g, float b, float a) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f n = matrices.peek().getNormalMatrix();
        buf.vertex(m, -size, -size, 0.0F).color(r, g, b, a).texture(u0, 1.0F).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, 0.0F, 1.0F, 0.0F).next();
        buf.vertex(m, size, -size, 0.0F).color(r, g, b, a).texture(u1, 1.0F).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, 0.0F, 1.0F, 0.0F).next();
        buf.vertex(m, size, size, 0.0F).color(r, g, b, a).texture(u1, 0.0F).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, 0.0F, 1.0F, 0.0F).next();
        buf.vertex(m, -size, size, 0.0F).color(r, g, b, a).texture(u0, 0.0F).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(n, 0.0F, 1.0F, 0.0F).next();
    }

    @Override
    public void render(CompanionEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        float age = entity.age + tickDelta + entity.getId() * 3.7F;
        float heading = entity.prevHeading + MathHelper.wrapDegrees(entity.heading - entity.prevHeading) * tickDelta;
        int kind = entity.getKind();
        matrices.push();
        if (entity.isSpark()) {
            // a light that faces whoever looks, small and steady
            float[] tint = kind == CompanionEntity.CALF ? new float[]{0.65F, 0.85F, 1.0F} : kind == CompanionEntity.SHEEP ? new float[]{0.95F, 0.95F, 1.0F}
                : kind == CompanionEntity.NIGHTMARELING ? new float[]{0.8F, 0.55F, 1.0F} : kind == CompanionEntity.BOGEY ? new float[]{1.0F, 0.78F, 0.38F} : new float[]{1.0F, 0.88F, 0.55F};
            matrices.translate(0.0F, 0.1F, 0.0F);
            matrices.multiply(this.dispatcher.getRotation());
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
            quad(matrices, vertexConsumers.getBuffer(LIGHT), 0.16F, 0.0F, 1.0F, tint[0], tint[1], tint[2], 1.0F);
            matrices.pop();
            super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
            return;
        }
        if (kind == CompanionEntity.FIREFLY) {
            this.firefly.draw(matrices, vertexConsumers, light, age, heading, false);
            matrices.pop();
            if (entity.isCollared()) {
                this.ring(entity, matrices, vertexConsumers, 0.2F, 0.24F, age);
            }
            super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
            return;
        }
        // they are of the stuff of dreams, and are never quite dark
        int lit = Math.max(light & 0xFFFF, 0xC0) | light & 0xFFFF0000;
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - heading));
        if (kind == CompanionEntity.CALF) {
            float turn = MathHelper.clamp(MathHelper.wrapDegrees(entity.heading - entity.prevHeading) * 0.25F, -1.0F, 1.0F);
            matrices.translate(0.0F, 0.35F, 0.0F);
            matrices.scale(-1.0F, -1.0F, 1.0F);
            this.calf.swim(age * 0.11F, turn);
            this.calf.render(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(CALF)), lit, OverlayTexture.DEFAULT_UV);
        } else if (kind == CompanionEntity.SHEEP) {
            matrices.scale(-0.95F, -0.95F, 0.95F);
            this.sheep.pose(age, entity.isShorn());
            this.sheep.render(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(SHEEP)), lit, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
        } else if (kind == CompanionEntity.BOGEY) {
            this.bogey(entity, tickDelta, matrices, vertexConsumers, light, age);
        } else {
            double dx = entity.getX() - entity.prevX, dz = entity.getZ() - entity.prevZ;
            matrices.scale(-1.0F, -1.0F, 1.0F);
            this.nightmareling.pose(age, (float)MathHelper.clamp(Math.hypot(dx, dz) * 9.0, 0.0, 1.0));
            this.nightmareling.render(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(NIGHTMARELING)), light, OverlayTexture.DEFAULT_UV, entity.isCollared());
            this.nightmareling.render(matrices, vertexConsumers.getBuffer(EYES), 0xF000F0, OverlayTexture.DEFAULT_UV, entity.isCollared());
        }
        matrices.pop();
        // (the bogey wears none: nobody has to lead him; and the nightmareling's lies about its neck, on the model itself)
        if (entity.isCollared() && (kind == CompanionEntity.CALF || kind == CompanionEntity.SHEEP)) {
            float[] at = kind == CompanionEntity.CALF ? new float[]{0.3F, 0.42F} : new float[]{0.36F, 0.54F};
            this.ring(entity, matrices, vertexConsumers, at[0], at[1], age);
        }
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    /** No higher than a cat; and once a night, when his dreamer is hard pressed, as large as he ever was. */
    private void bogey(CompanionEntity entity, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, float age) {
        com.windykindy49.dreamrift.bed.client.BogeyLook.Pose p = this.bogeys;
        float grown = MathHelper.lerp(tickDelta, entity.grownWas, entity.grown), g = grown * grown * (3.0F - 2.0F * grown);
        double dx = entity.getX() - entity.prevX, dz = entity.getZ() - entity.prevZ;
        float goes = (float)MathHelper.clamp(Math.hypot(dx, dz) * 9.0, 0.0, 1.0);
        p.age = age;
        p.yaw = p.pitch = 0.0F;
        p.dark = false;
        p.drawn = 1;
        if (g > 0.04F) {
            p.how = com.windykindy49.dreamrift.bed.client.BogeyLook.ROARS;
            p.into = g;
            p.gone = 0.0F;
            p.leans = 1.0F;
            float high = MathHelper.lerp(g, 0.8F, entity.large);
            this.bogey.large(p, high * 16.0F / com.windykindy49.dreamrift.bed.client.BogeyLook.HIGH, matrices, vertexConsumers, light, OverlayTexture.DEFAULT_UV);
        } else {
            p.how = com.windykindy49.dreamrift.bed.client.BogeyLook.STANDS;
            p.into = 0.0F;
            p.gone = age * 0.16F;
            p.leans = 1.0F - goes;
            this.bogey.small(p, 0.52F, true, matrices, vertexConsumers, light, OverlayTexture.DEFAULT_UV);
        }
    }

    /** The collar: a thin ring of onirite light lying level about the creature. */
    private void ring(CompanionEntity entity, MatrixStack matrices, VertexConsumerProvider vertexConsumers, float height, float size, float age) {
        matrices.push();
        matrices.translate(0.0F, height, 0.0F);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(age * 1.5F));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
        VertexConsumer buf = vertexConsumers.getBuffer(RING);
        float a = 0.75F + 0.2F * MathHelper.sin(age * 0.1F);
        quad(matrices, buf, size, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, a);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180.0F));
        quad(matrices, buf, size, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, a);
        matrices.pop();
    }
}
