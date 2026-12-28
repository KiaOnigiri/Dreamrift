package com.windykindy49.dreamrift.client.render;

import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.registry.ModParticles;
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
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** The body of a dreamer: its owner's own figure, in their own skin, lying on its back and breathing. */
public class SleepingBodyRenderer extends EntityRenderer<SleepingBodyEntity> {
    private final PlayerEntityModel<AbstractClientPlayerEntity> wide;
    private final PlayerEntityModel<AbstractClientPlayerEntity> slim;

    public SleepingBodyRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.wide = new PlayerEntityModel<>(context.getPart(EntityModelLayers.PLAYER), false);
        this.slim = new PlayerEntityModel<>(context.getPart(EntityModelLayers.PLAYER_SLIM), true);
        this.shadowRadius = 0.0F;
    }

    private static PlayerListEntry entry(SleepingBodyEntity body) {
        UUID owner = body.getOwner();
        MinecraftClient client = MinecraftClient.getInstance();
        return owner == null || client.getNetworkHandler() == null ? null : client.getNetworkHandler().getPlayerListEntry(owner);
    }

    @Override
    public Identifier getTexture(SleepingBodyEntity body) {
        PlayerListEntry entry = entry(body);
        UUID owner = body.getOwner();
        // (their eyes are closed)
        return com.windykindy49.dreamrift.client.wonder.Skins.asleep(entry != null ? entry.getSkinTexture() : owner == null ? DefaultSkinHelper.getTexture() : DefaultSkinHelper.getTexture(owner));
    }

    @Override
    public void render(SleepingBodyEntity body, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        PlayerListEntry entry = entry(body);
        String kind = entry != null ? entry.getModel() : body.getOwner() != null ? DefaultSkinHelper.getModel(body.getOwner()) : "default";
        PlayerEntityModel<AbstractClientPlayerEntity> model = "slim".equals(kind) ? this.slim : this.wide;
        float age = body.age + tickDelta;
        float breath = MathHelper.sin(age * 0.07F);
        model.setVisible(true);
        model.child = false;
        model.sneaking = false;
        model.head.setAngles(-0.12F, 0.25F, 0.0F);
        model.hat.copyTransform(model.head);
        model.body.setAngles(0.0F, 0.0F, 0.0F);
        model.rightArm.setAngles(0.0F, 0.0F, 0.12F + breath * 0.015F);
        model.leftArm.setAngles(0.0F, 0.0F, -0.12F - breath * 0.015F);
        model.rightLeg.setAngles(0.0F, 0.0F, 0.04F);
        model.leftLeg.setAngles(0.0F, 0.0F, -0.04F);
        model.rightSleeve.copyTransform(model.rightArm);
        model.leftSleeve.copyTransform(model.leftArm);
        model.rightPants.copyTransform(model.rightLeg);
        model.leftPants.copyTransform(model.leftLeg);
        model.jacket.copyTransform(model.body);

        matrices.push();
        if (body.isWalking()) {
            // a sleepwalker: upright, head hanging, arms out in front, a slow shuffle
            float step = MathHelper.sin(age * 0.35F);
            model.head.setAngles(0.45F, MathHelper.sin(age * 0.05F) * 0.2F, 0.0F);
            model.hat.copyTransform(model.head);
            model.rightArm.setAngles(-1.45F + breath * 0.04F, 0.08F, 0.0F);
            model.leftArm.setAngles(-1.45F - breath * 0.04F, -0.08F, 0.0F);
            model.rightLeg.setAngles(step * 0.35F, 0.0F, 0.02F);
            model.leftLeg.setAngles(-step * 0.35F, 0.0F, -0.02F);
            model.rightSleeve.copyTransform(model.rightArm);
            model.leftSleeve.copyTransform(model.leftArm);
            model.rightPants.copyTransform(model.rightLeg);
            model.leftPants.copyTransform(model.leftLeg);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - MathHelper.lerpAngleDegrees(tickDelta, body.prevYaw, body.getYaw())));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.sin(age * 0.175F) * 2.5F));
        } else if (body.sits()) {
            // nodded off on a chair: the chin on the chest, the hands on the knees
            float nods = MathHelper.sin(age * 0.021F);
            model.head.setAngles(0.60F + breath * 0.04F + nods * 0.05F, 0.10F, 0.15F + nods * 0.04F);
            model.rightArm.setAngles(-0.66F + breath * 0.03F, -0.16F, 0.05F);
            model.leftArm.setAngles(-0.62F + breath * 0.03F, 0.16F, -0.05F);
            model.rightLeg.setAngles(-1.4137167F, 0.24F, 0.05F);
            model.leftLeg.setAngles(-1.4137167F, -0.24F, -0.05F);
            model.hat.copyTransform(model.head);
            model.rightSleeve.copyTransform(model.rightArm);
            model.leftSleeve.copyTransform(model.leftArm);
            model.rightPants.copyTransform(model.rightLeg);
            model.leftPants.copyTransform(model.leftLeg);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - body.getYaw()));
            matrices.translate(0.0F, -0.62F, 0.0F);
        } else {
        // lay the figure on its back, head where the pillow is: in a bed the body is at the half with the pillow, and its feet reach over the other; on the ground it lies about the middle of where it is
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - body.getYaw()));
        matrices.translate(0.0F, 0.14F + breath * 0.008F, body.isInBed() ? 1.5F : 0.92F);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
        }
        matrices.scale(-0.9375F, -0.9375F, 0.9375F);
        matrices.translate(0.0F, -1.501F, 0.0F);
        VertexConsumer buf = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(this.getTexture(body)));
        model.render(matrices, buf, light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
        matrices.pop();

        if (body.age % 34 == 0 && !MinecraftClient.getInstance().isPaused() && body.getWorld().random.nextInt(2) == 0) {
            body.getWorld().addParticle(ModParticles.ZZZ, body.getX(), body.getY() + (body.sits() ? 0.95 : 0.5), body.getZ(), 0.01, 0.03, 0.0);
        }
        super.render(body, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    @Override
    protected boolean hasLabel(SleepingBodyEntity body) {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.targetedEntity == body && !body.getOwnerName().isEmpty();
    }

    @Override
    protected void renderLabelIfPresent(SleepingBodyEntity body, Text text, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        super.renderLabelIfPresent(body, Text.translatable("entity.dreamrift.sleeping_body.named", body.getOwnerName()), matrices, vertexConsumers, light);
    }
}
