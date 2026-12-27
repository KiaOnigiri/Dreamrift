package com.windykindy49.dreamrift.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.entity.DreamMothEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

/** A moth of dreams: a furred body in a pale ruff, feathered feelers, a ringed tail, and two pairs of wings with an eye on the fore ones and a moon on the hind ones. */
public class DreamMothModel extends EntityModel<DreamMothEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("dream_moth"), "main");
    private final ModelPart body, abdomen, abdomenEnd, legs, head, feelerRight, feelerLeft;
    private final ModelPart upperRight, upperLeft, lowerRight, lowerLeft;

    public DreamMothModel(ModelPart root) {
        this.body = root.getChild("body");
        this.abdomen = this.body.getChild("abdomen");
        this.abdomenEnd = this.abdomen.getChild("abdomen_end");
        this.legs = this.body.getChild("legs");
        this.head = this.body.getChild("head");
        this.feelerRight = this.head.getChild("feeler_right");
        this.feelerLeft = this.head.getChild("feeler_left");
        this.upperRight = this.body.getChild("upper_right");
        this.upperLeft = this.body.getChild("upper_left");
        this.lowerRight = this.body.getChild("lower_right");
        this.lowerLeft = this.body.getChild("lower_left");
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        // everything is built twice the size and drawn at half of it: a moth is small, and its wings want room for their pattern
        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(100, 0).cuboid(-2.5F, -2.5F, -3.0F, 5.0F, 5.0F, 5.0F).uv(100, 10).cuboid(-3.0F, -3.0F, -4.4F, 6.0F, 6.0F, 2.0F), ModelTransform.pivot(0.0F, 21.0F, 0.0F));
        ModelPartData abdomen = body.addChild("abdomen", ModelPartBuilder.create().uv(0, 12).cuboid(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 4.0F), ModelTransform.pivot(0.0F, 0.2F, 1.4F));
        abdomen.addChild("abdomen_end", ModelPartBuilder.create().uv(32, 12).cuboid(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 4.0F).uv(120, 0).cuboid(-1.0F, -1.0F, 3.6F, 2.0F, 2.0F, 2.0F), ModelTransform.pivot(0.0F, 0.1F, 3.6F));
        body.addChild("legs", ModelPartBuilder.create().uv(16, 12).cuboid(-1.5F, 0.0F, -2.5F, 3.0F, 3.0F, 5.0F), ModelTransform.pivot(0.0F, 2.2F, 0.0F));
        ModelPartData head = body.addChild("head", ModelPartBuilder.create().uv(46, 12).cuboid(-2.0F, -1.5F, -2.0F, 4.0F, 3.0F, 3.0F), ModelTransform.pivot(0.0F, 0.6F, -4.8F));
        head.addChild("eye_right", ModelPartBuilder.create().uv(120, 4).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.pivot(-1.6F, -0.4F, -1.4F));
        head.addChild("eye_left", ModelPartBuilder.create().uv(120, 4).mirrored().cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.pivot(1.6F, -0.4F, -1.4F));
        head.addChild("feeler_right", ModelPartBuilder.create().uv(60, 12).cuboid(-7.0F, -5.0F, -0.02F, 7.0F, 5.0F, 0.0F, Figures.FORE).cuboid(-7.0F, -5.0F, 0.02F, 7.0F, 5.0F, 0.0F, Figures.HIND), ModelTransform.of(-0.6F, -1.2F, -1.2F, 0.45F, 0.3F, 0.0F));
        head.addChild("feeler_left", ModelPartBuilder.create().uv(60, 12).mirrored().cuboid(0.0F, -5.0F, -0.02F, 7.0F, 5.0F, 0.0F, Figures.FORE).cuboid(0.0F, -5.0F, 0.02F, 7.0F, 5.0F, 0.0F, Figures.HIND), ModelTransform.of(0.6F, -1.2F, -1.2F, 0.45F, -0.3F, 0.0F));
        body.addChild("upper_right", ModelPartBuilder.create().uv(0, 0).cuboid(-15.0F, -0.02F, -8.0F, 15.0F, 0.0F, 12.0F, Figures.TOP).cuboid(-15.0F, 0.02F, -8.0F, 15.0F, 0.0F, 12.0F, Figures.UNDER), ModelTransform.pivot(-1.6F, -2.2F, -1.0F));
        body.addChild("upper_left", ModelPartBuilder.create().uv(0, 0).mirrored().cuboid(0.0F, -0.02F, -8.0F, 15.0F, 0.0F, 12.0F, Figures.TOP).cuboid(0.0F, 0.02F, -8.0F, 15.0F, 0.0F, 12.0F, Figures.UNDER), ModelTransform.pivot(1.6F, -2.2F, -1.0F));
        body.addChild("lower_right", ModelPartBuilder.create().uv(54, 0).cuboid(-11.0F, -0.02F, -1.0F, 11.0F, 0.0F, 12.0F, Figures.TOP).cuboid(-11.0F, 0.02F, -1.0F, 11.0F, 0.0F, 12.0F, Figures.UNDER), ModelTransform.pivot(-1.4F, -1.9F, 0.6F));
        body.addChild("lower_left", ModelPartBuilder.create().uv(54, 0).mirrored().cuboid(0.0F, -0.02F, -1.0F, 11.0F, 0.0F, 12.0F, Figures.TOP).cuboid(0.0F, 0.02F, -1.0F, 11.0F, 0.0F, 12.0F, Figures.UNDER), ModelTransform.pivot(1.4F, -1.9F, 0.6F));
        return TexturedModelData.of(data, 128, 32);
    }

    @Override
    public void setAngles(DreamMothEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        float t = animationProgress;
        this.body.xScale = this.body.yScale = this.body.zScale = 0.5F;
        // the beat is not even: now and then it glides for a moment on open wings
        float glide = Math.max(0.0F, MathHelper.sin(t * 0.07F + entity.getId() * 1.3F) - 0.82F) / 0.18F;
        float beat = t * 1.5F;
        float flap = MathHelper.sin(beat) * (1.0F - glide * 0.85F);
        float after = MathHelper.sin(beat - 0.7F) * (1.0F - glide * 0.85F);     // the hind wings follow the fore wings
        float up = 0.22F + flap * 0.95F;
        float hind = 0.18F + after * 0.8F;
        this.upperRight.roll = up;
        this.upperLeft.roll = -up;
        this.lowerRight.roll = hind;
        this.lowerLeft.roll = -hind;
        // on the downstroke the fore wings sweep forward a little, on the upstroke back
        float sweep = MathHelper.cos(beat) * 0.18F;
        this.upperRight.yaw = sweep;
        this.upperLeft.yaw = -sweep;
        this.lowerRight.yaw = -0.12F + sweep * 0.5F;
        this.lowerLeft.yaw = 0.12F - sweep * 0.5F;
        this.body.pitch = -0.3F + MathHelper.sin(t * 0.3F) * 0.08F + glide * 0.2F;
        this.body.roll = MathHelper.sin(t * 0.21F) * 0.12F;
        this.body.pivotY = 21.0F + flap * 0.7F;
        this.abdomen.pitch = -0.12F - flap * 0.14F;                              // the tail hangs, and bobs against the wings; its end comes after
        this.abdomenEnd.pitch = -0.14F - after * 0.18F;
        this.legs.pitch = 0.18F + after * 0.12F;
        this.head.pitch = 0.2F;
        float twitch = MathHelper.sin(t * 0.9F) * 0.08F + (MathHelper.sin(t * 0.13F) > 0.9F ? MathHelper.sin(t * 3.0F) * 0.25F : 0.0F);
        this.feelerRight.pitch = 0.45F + twitch;
        this.feelerLeft.pitch = 0.45F - twitch * 0.7F;
        this.feelerRight.roll = -0.2F + flap * 0.05F;
        this.feelerLeft.roll = 0.2F - flap * 0.05F;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
        this.body.render(matrices, vertices, light, overlay, red, green, blue, alpha);
    }
}
