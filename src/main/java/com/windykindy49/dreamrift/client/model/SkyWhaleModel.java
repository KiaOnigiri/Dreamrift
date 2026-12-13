package com.windykindy49.dreamrift.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.entity.SkyWhaleEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

/**
 * A sky whale, drawn at half size and doubled by its renderer: a long body with a broad head, two fins, a tail with flukes, and on its
 * back a slab of island with a sleep tree and a bush. The top of the slab is where one stands; it is the nought of the model's height.
 */
public class SkyWhaleModel extends EntityModel<SkyWhaleEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("sky_whale"), "main");
    private final ModelPart root, body, head, tail, tail2, flukes, finLeft, finRight, crown, bush;

    public SkyWhaleModel(ModelPart part) {
        super(RenderLayer::getEntityCutoutNoCull);
        this.root = part.getChild("root");
        this.body = this.root.getChild("body");
        this.head = this.body.getChild("head");
        this.tail = this.body.getChild("tail");
        this.tail2 = this.tail.getChild("tail2");
        this.finLeft = this.body.getChild("fin_left");
        this.finRight = this.body.getChild("fin_right");
        this.crown = this.root.getChild("crown");
        this.bush = this.root.getChild("bush");
        this.flukes = this.tail2.getChild("flukes");
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot().addChild("root", ModelPartBuilder.create(), ModelTransform.NONE);
        root.addChild("island", ModelPartBuilder.create().uv(272, 0).cuboid(-28.0F, 0.0F, -28.0F, 56.0F, 4.0F, 56.0F), ModelTransform.NONE);
        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-24.0F, 0.0F, -44.0F, 48.0F, 22.0F, 88.0F), ModelTransform.pivot(0.0F, 3.0F, 0.0F));
        body.addChild("head", ModelPartBuilder.create().uv(272, 60).cuboid(-20.0F, 0.0F, -20.0F, 40.0F, 18.0F, 20.0F), ModelTransform.pivot(0.0F, 2.5F, -44.0F));
        ModelPartData tail = body.addChild("tail", ModelPartBuilder.create().uv(392, 60).cuboid(-14.0F, 0.0F, 0.0F, 28.0F, 14.0F, 24.0F), ModelTransform.pivot(0.0F, 3.0F, 44.0F));
        ModelPartData tail2 = tail.addChild("tail2", ModelPartBuilder.create().uv(404, 98).cuboid(-8.0F, 0.0F, 0.0F, 16.0F, 8.0F, 20.0F), ModelTransform.pivot(0.0F, 3.0F, 24.0F));
        tail2.addChild("flukes", ModelPartBuilder.create().uv(272, 98).cuboid(-26.0F, 0.0F, 0.0F, 52.0F, 3.0F, 14.0F), ModelTransform.pivot(0.0F, 2.5F, 16.0F));
        body.addChild("fin_left", ModelPartBuilder.create().uv(0, 110).cuboid(0.0F, 0.0F, -8.0F, 26.0F, 3.0F, 16.0F), ModelTransform.pivot(23.0F, 15.0F, -22.0F));
        body.addChild("fin_right", ModelPartBuilder.create().uv(0, 110).mirrored().cuboid(-26.0F, 0.0F, -8.0F, 26.0F, 3.0F, 16.0F), ModelTransform.pivot(-23.0F, 15.0F, -22.0F));
        root.addChild("trunk", ModelPartBuilder.create().uv(84, 110).cuboid(-2.0F, -22.0F, -2.0F, 4.0F, 22.0F, 4.0F), ModelTransform.pivot(9.0F, 0.0F, 7.0F));
        root.addChild("crown", ModelPartBuilder.create().uv(100, 110).cuboid(-10.0F, -14.0F, -10.0F, 20.0F, 14.0F, 20.0F), ModelTransform.pivot(9.0F, -20.0F, 7.0F));
        root.addChild("bush", ModelPartBuilder.create().uv(180, 110).cuboid(-6.0F, -8.0F, -6.0F, 12.0F, 8.0F, 12.0F), ModelTransform.pivot(-13.0F, 0.0F, -11.0F));
        return TexturedModelData.of(data, 512, 256);
    }

    @Override
    public void setAngles(SkyWhaleEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        this.swim(animationProgress * 0.045F + entity.getId(), limbDistance);
    }

    /** Whether the slab of island on its back is drawn, with what grows there: a calf has none yet. */
    public void setIsland(boolean shown) {
        for (String part : new String[]{"island", "trunk", "crown", "bush"}) {
            this.root.getChild(part).visible = shown;
        }
    }

    /** Poses it as swimming: at a moment of its own slow time, turning so hard (-1 to 1). */
    public void swim(float t, float limbDistance) {
        // limbDistance carries how hard it is turning: the tail leads the turn and the head looks into it. Its back stays level: one can stand there
        this.tail.pitch = MathHelper.sin(t) * 0.16F;
        this.tail2.pitch = MathHelper.sin(t - 0.7F) * 0.24F;
        this.flukes.pitch = MathHelper.sin(t - 1.5F) * 0.32F;                    // the flukes finish the stroke the tail began
        this.tail.yaw = limbDistance * 0.5F;
        this.tail2.yaw = limbDistance * 0.5F;
        this.flukes.roll = limbDistance * 0.2F;
        this.head.pitch = MathHelper.sin(t * 0.5F) * 0.03F - MathHelper.sin(t) * 0.02F;
        this.head.yaw = -limbDistance * 0.12F;
        // the fins scull: down and a little back, up and a little forward, the two not quite together
        float left = MathHelper.sin(t * 0.8F), right = MathHelper.sin(t * 0.8F + 0.35F);
        this.finLeft.roll = 0.3F + left * 0.22F + limbDistance * 0.15F;
        this.finRight.roll = -0.3F - right * 0.22F + limbDistance * 0.15F;
        this.finLeft.yaw = -0.25F + MathHelper.cos(t * 0.8F) * 0.10F;
        this.finRight.yaw = 0.25F - MathHelper.cos(t * 0.8F + 0.35F) * 0.10F;
        this.finLeft.pitch = left * 0.10F;
        this.finRight.pitch = right * 0.10F;
        this.body.pivotY = 3.0F + MathHelper.sin(t * 0.6F) * 0.5F;
        // what grows on its back leans with the going
        this.crown.roll = MathHelper.sin(t * 0.7F) * 0.03F + limbDistance * 0.05F;
        this.crown.pitch = MathHelper.sin(t * 0.9F + 1.0F) * 0.02F;
        this.bush.roll = MathHelper.sin(t * 0.8F + 2.0F) * 0.04F;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
        this.root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
    }
}
