package com.windykindy49.dreamrift.client.render;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.entity.FirstDreamerEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** The First Dreamer: an old man in a pale robe, sitting on the ground with his legs out before him and his hands on his knees. He turns his head to whoever comes near. */
public class FirstDreamerRenderer extends EntityRenderer<FirstDreamerEntity> {
    private static final Identifier TEXTURE = Dreamrift.id("textures/entity/first_dreamer.png");
    private final com.windykindy49.dreamrift.client.model.Figures.Elder model;

    public FirstDreamerRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.model = new com.windykindy49.dreamrift.client.model.Figures.Elder(context.getPart(com.windykindy49.dreamrift.client.model.Figures.Elder.LAYER));
        this.shadowRadius = 0.35F;
    }

    @Override
    public Identifier getTexture(FirstDreamerEntity dreamer) {
        return TEXTURE;
    }

    @Override
    public void render(FirstDreamerEntity dreamer, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        com.windykindy49.dreamrift.client.model.Figures.Elder model = this.model;
        float age = dreamer.age + tickDelta;
        float breath = MathHelper.sin(age * 0.05F);
        // he looks at whoever is nearest, as far as an old neck turns; with no one by, at the ground before him
        float turn = 0.0F, nod = 0.42F;
        PlayerEntity near = dreamer.getWorld().getClosestPlayer(dreamer, 9.0);
        if (near != null) {
            double dx = near.getX() - dreamer.getX(), dz = near.getZ() - dreamer.getZ();
            float to = (float)(MathHelper.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
            turn = MathHelper.clamp(MathHelper.wrapDegrees(to - dreamer.getYaw()), -65.0F, 65.0F) * 0.017453292F;
            double up = near.getEyeY() - (dreamer.getY() + 1.0);
            nod = MathHelper.clamp((float)-Math.atan2(up, Math.sqrt(dx * dx + dz * dz)), -0.6F, 0.5F);
        }
        model.setVisible(true);
        model.child = false;
        model.sneaking = false;
        // with no one by he dozes: the head sinks by little and little, and comes up again
        float doze = near == null ? Math.max(0.0F, MathHelper.sin(age * 0.021F)) : 0.0F;
        model.head.setAngles(nod + doze * doze * 0.22F, turn, near == null ? MathHelper.sin(age * 0.017F) * 0.05F : 0.0F);
        model.body.setAngles(0.0F, 0.0F, 0.0F);
        // the beard lies on his chest whatever way he looks, and stirs as he breathes
        model.beard.setAngles(-model.head.pitch * 0.85F + 0.06F + breath * 0.02F, 0.0F, -model.head.roll);
        // the hands on the knees, the legs out in front; a thumb moves now and then, as if counting
        float count = Math.max(0.0F, MathHelper.sin(age * 0.09F) - 0.7F);
        model.rightArm.setAngles(-1.05F - breath * 0.02F - count * 0.15F, 0.12F, 0.0F);
        model.leftArm.setAngles(-1.05F - breath * 0.02F, -0.12F, 0.0F);
        model.rightLeg.setAngles(-1.5F, 0.16F, 0.0F);
        model.leftLeg.setAngles(-1.5F, -0.16F, 0.0F);
        model.layers();
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - dreamer.getYaw()));
        // sunk to where the hips rest on the ground, leaning back a little against the trunk
        matrices.translate(0.0F, -0.58F + breath * 0.006F, 0.12F);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-7.0F));
        matrices.scale(-0.9375F, -0.9375F, 0.9375F);
        matrices.translate(0.0F, -1.501F, 0.0F);
        VertexConsumer buf = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE));
        model.render(matrices, buf, light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
        matrices.pop();
        super.render(dreamer, yaw, tickDelta, matrices, vertexConsumers, light);
    }
}
