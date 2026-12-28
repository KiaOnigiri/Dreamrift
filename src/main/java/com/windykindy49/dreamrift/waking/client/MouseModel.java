package com.windykindy49.dreamrift.waking.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.waking.WakingMouseEntity;
import java.util.Set;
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
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

/** A house mouse: round behind, pointed before, with ears too large for it and a tail as long as the rest. Built twice the size and drawn at half of it, or there would be no face on it. */
public final class MouseModel extends EntityModel<WakingMouseEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("waking_mouse"), "main");
    private final ModelPart body, head, earRight, earLeft, whiskers, tail, tailMid, tailEnd;
    private final ModelPart foreRight, foreLeft, hindRight, hindLeft;

    public MouseModel(ModelPart root) {
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.earRight = this.head.getChild("ear_right");
        this.earLeft = this.head.getChild("ear_left");
        this.whiskers = this.head.getChild("whiskers");
        this.tail = this.body.getChild("tail");
        this.tailMid = this.tail.getChild("tail_mid");
        this.tailEnd = this.tailMid.getChild("tail_end");
        this.foreRight = this.body.getChild("fore_right");
        this.foreLeft = this.body.getChild("fore_left");
        this.hindRight = this.body.getChild("hind_right");
        this.hindLeft = this.body.getChild("hind_left");
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-3.5F, -4.0F, -1.0F, 7.0F, 7.0F, 7.0F).uv(28, 0).cuboid(-3.0F, -2.8F, -5.0F, 6.0F, 5.0F, 4.0F), ModelTransform.pivot(0.0F, 21.6F, 0.0F));
        ModelPartData head = body.addChild("head", ModelPartBuilder.create().uv(0, 14).cuboid(-2.5F, -2.5F, -4.0F, 5.0F, 5.0F, 4.0F).uv(18, 14).cuboid(-1.5F, -0.4F, -7.0F, 3.0F, 3.0F, 3.0F), ModelTransform.pivot(0.0F, -1.2F, -4.4F));
        head.addChild("ear_right", ModelPartBuilder.create().uv(48, 0).cuboid(-4.0F, -4.0F, 0.0F, 5.0F, 5.0F, 1.0F), ModelTransform.of(-1.6F, -1.8F, -1.6F, 0.0F, 0.35F, -0.12F));
        head.addChild("ear_left", ModelPartBuilder.create().uv(48, 0).mirrored().cuboid(-1.0F, -4.0F, 0.0F, 5.0F, 5.0F, 1.0F), ModelTransform.of(1.6F, -1.8F, -1.6F, 0.0F, -0.35F, 0.12F));
        head.addChild("whiskers", ModelPartBuilder.create().uv(30, 14).cuboid(-5.5F, -2.0F, -0.01F, 11.0F, 4.0F, 0.0F, Set.of(Direction.NORTH)).cuboid(-5.5F, -2.0F, 0.01F, 11.0F, 4.0F, 0.0F, Set.of(Direction.SOUTH)), ModelTransform.pivot(0.0F, 0.9F, -6.0F));
        body.addChild("fore_right", ModelPartBuilder.create().uv(48, 6).cuboid(-1.0F, 0.0F, -1.5F, 2.0F, 3.0F, 2.0F), ModelTransform.pivot(-1.9F, 1.8F, -3.4F));
        body.addChild("fore_left", ModelPartBuilder.create().uv(48, 6).mirrored().cuboid(-1.0F, 0.0F, -1.5F, 2.0F, 3.0F, 2.0F), ModelTransform.pivot(1.9F, 1.8F, -3.4F));
        body.addChild("hind_right", ModelPartBuilder.create().uv(30, 18).cuboid(-1.0F, 0.0F, -3.0F, 2.0F, 2.0F, 4.0F), ModelTransform.pivot(-2.6F, 2.8F, 4.4F));
        body.addChild("hind_left", ModelPartBuilder.create().uv(30, 18).mirrored().cuboid(-1.0F, 0.0F, -3.0F, 2.0F, 2.0F, 4.0F), ModelTransform.pivot(2.6F, 2.8F, 4.4F));
        ModelPartData tail = body.addChild("tail", ModelPartBuilder.create().uv(0, 23).cuboid(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 6.0F), ModelTransform.of(0.0F, 1.4F, 5.6F, -0.12F, 0.0F, 0.0F));
        ModelPartData mid = tail.addChild("tail_mid", ModelPartBuilder.create().uv(14, 23).cuboid(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 6.0F), ModelTransform.pivot(0.0F, 0.0F, 5.8F));
        mid.addChild("tail_end", ModelPartBuilder.create().uv(42, 18).cuboid(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 6.0F), ModelTransform.pivot(0.0F, 0.0F, 5.8F));
        return TexturedModelData.of(data, 64, 32);
    }

    @Override
    public void setAngles(WakingMouseEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        float t = animationProgress, run = Math.min(1.0F, limbDistance * 1.4F), step = limbAngle * 1.9F;
        boolean sits = entity.isSneaking();
        this.body.xScale = this.body.yScale = this.body.zScale = 0.5F;
        this.body.pivotY = 21.6F + MathHelper.abs(MathHelper.sin(step)) * -0.5F * run - (sits ? 0.9F : 0.0F);
        // it sits up when it is still and wants to see
        this.body.pitch = sits ? -0.85F : MathHelper.sin(step * 2.0F) * 0.05F * run;
        this.head.yaw = headYaw * 0.0175F * 0.8F;
        this.head.pitch = headPitch * 0.0175F * 0.8F + (sits ? 0.8F : 0.0F) + MathHelper.sin(t * 0.9F) * 0.012F;
        // the nose is never quite at rest, nor are the ears
        this.whiskers.pitch = MathHelper.sin(t * 1.7F) * 0.10F;
        float ear = Math.max(0.0F, MathHelper.sin(t * 0.13F) - 0.9F) * 4.0F;
        this.earRight.yaw = 0.35F + ear;
        this.earLeft.yaw = -0.35F - Math.max(0.0F, MathHelper.sin(t * 0.13F + 1.1F) - 0.9F) * 4.0F;
        this.foreRight.pitch = MathHelper.cos(step) * 0.9F * run + (sits ? -0.5F : 0.0F);
        this.foreLeft.pitch = MathHelper.cos(step + 2.4F) * 0.9F * run + (sits ? -0.5F : 0.0F);
        this.hindRight.pitch = MathHelper.cos(step + 3.4F) * 0.8F * run + (sits ? 0.85F : 0.0F);
        this.hindLeft.pitch = MathHelper.cos(step + 0.9F) * 0.8F * run + (sits ? 0.85F : 0.0F);
        this.tail.pitch = -0.12F + (sits ? 0.95F : 0.0F) + run * 0.12F;
        this.tail.yaw = MathHelper.sin(t * 0.11F) * 0.22F * (1.0F - run) + MathHelper.sin(step * 0.5F) * 0.25F * run;
        this.tailMid.yaw = MathHelper.sin(t * 0.11F - 0.9F) * 0.28F * (1.0F - run) + MathHelper.sin(step * 0.5F - 0.8F) * 0.3F * run;
        this.tailEnd.yaw = MathHelper.sin(t * 0.11F - 1.8F) * 0.34F * (1.0F - run) + MathHelper.sin(step * 0.5F - 1.6F) * 0.35F * run;
        this.tailMid.pitch = this.tailEnd.pitch = 0.05F;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
        this.body.render(matrices, vertices, light, overlay, red, green, blue, alpha);
    }

    /** To where it has its teeth. */
    void mouth(MatrixStack matrices) {
        this.body.rotate(matrices);
        this.head.rotate(matrices);
        matrices.translate(0.0F, 2.2F / 16.0F, -6.2F / 16.0F);
    }

    /** One of its fore feet by itself, to be held before the eyes of whoever is it. */
    static ModelPart paw(ModelPart root, boolean right) {
        return root.getChild("body").getChild(right ? "fore_right" : "fore_left");
    }
}
