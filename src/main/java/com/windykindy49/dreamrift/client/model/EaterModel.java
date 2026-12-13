package com.windykindy49.dreamrift.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.entity.DreamEaterEntity;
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

/**
 * The Eater of Dreams: a broad low body that is mostly mouth, on four short legs, with a thick tail, and on its back the ends of dreams
 * it has not finished sticking out of its hide. Asleep it lies flat with its legs out; stunned, its head hangs and its jaw is slack.
 */
public class EaterModel extends EntityModel<DreamEaterEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("dream_eater"), "main");
    private final ModelPart root, body, head, jaw, tail, tailTip;
    private final ModelPart[] legs = new ModelPart[4], shards = new ModelPart[3];
    private float tickDelta;

    public EaterModel(ModelPart part) {
        this.root = part.getChild("root");
        this.body = this.root.getChild("body");
        this.head = this.root.getChild("head");
        this.jaw = this.root.getChild("jaw");
        this.tail = this.root.getChild("tail");
        this.tailTip = this.tail.getChild("tail_tip");
        for (int i = 0; i < 4; i++) {
            this.legs[i] = this.root.getChild("leg" + i);
        }
        for (int i = 0; i < 3; i++) {
            this.shards[i] = this.body.getChild("shard" + i);
        }
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot().addChild("root", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-11.0F, -9.0F, -12.0F, 22.0F, 18.0F, 26.0F), ModelTransform.pivot(0.0F, -18.0F, 0.0F));
        body.addChild("shard0", ModelPartBuilder.create().uv(96, 0).cuboid(-1.5F, -4.0F, -1.5F, 3.0F, 4.0F, 3.0F), ModelTransform.of(-6.0F, -9.0F, -5.0F, 0.0F, 0.4F, -0.3F));
        body.addChild("shard1", ModelPartBuilder.create().uv(96, 0).cuboid(-2.0F, -5.0F, -2.0F, 4.0F, 5.0F, 4.0F), ModelTransform.of(3.0F, -9.0F, 3.0F, 0.2F, 0.9F, 0.25F));
        body.addChild("shard2", ModelPartBuilder.create().uv(96, 0).cuboid(-1.5F, -3.0F, -1.5F, 3.0F, 3.0F, 3.0F), ModelTransform.of(-2.0F, -9.0F, 9.0F, -0.3F, 0.2F, 0.1F));
        ModelPartBuilder upper = ModelPartBuilder.create().uv(0, 44).cuboid(-10.0F, -8.0F, -16.0F, 20.0F, 10.0F, 16.0F);
        ModelPartBuilder lower = ModelPartBuilder.create().uv(0, 70).cuboid(-9.0F, 0.0F, -15.0F, 18.0F, 4.0F, 15.0F);
        // the upper jaw is wider and longer than the lower by a pixel all round, and its teeth hang from that rim, outside the lower jaw:
        // seven across the front, four down each side that grow shorter toward the hinge. Shut, they lie over the lower lip like a crocodile's
        for (int i = 0; i < 7; i++) {
            upper.uv(100, 44).cuboid(-10.0F + i * 3.0F, 2.0F, -16.0F, 2.0F, 3.0F, 1.0F);
        }
        for (int i = 0; i < 4; i++) {
            float tall = i < 2 ? 3.0F : 2.0F;
            upper.uv(108, 44).cuboid(-10.0F, 2.0F, -13.0F + i * 3.0F, 1.0F, tall, 2.0F);
            upper.uv(108, 44).mirrored().cuboid(9.0F, 2.0F, -13.0F + i * 3.0F, 1.0F, tall, 2.0F).mirrored(false);
        }
        // the lower teeth stand inside that rim, six in front and three a side: with the mouth shut they are behind the upper ones
        for (int i = 0; i < 6; i++) {
            lower.uv(100, 50).cuboid(-8.5F + i * 3.0F, -2.0F, -14.5F, 2.0F, 2.0F, 1.0F);
        }
        for (int i = 0; i < 3; i++) {
            lower.uv(108, 50).cuboid(-8.5F, -2.0F, -11.5F + i * 3.0F, 1.0F, 2.0F, 2.0F);
            lower.uv(108, 50).mirrored().cuboid(7.5F, -2.0F, -11.5F + i * 3.0F, 1.0F, 2.0F, 2.0F).mirrored(false);
        }
        root.addChild("head", upper, ModelTransform.pivot(0.0F, -20.0F, -12.0F));
        root.addChild("jaw", lower, ModelTransform.pivot(0.0F, -18.0F, -12.0F));
        ModelPartData tail = root.addChild("tail", ModelPartBuilder.create().uv(0, 89).cuboid(-6.0F, -5.0F, 0.0F, 12.0F, 10.0F, 10.0F), ModelTransform.pivot(0.0F, -17.0F, 14.0F));
        tail.addChild("tail_tip", ModelPartBuilder.create().uv(44, 89).cuboid(-3.5F, -3.0F, 0.0F, 7.0F, 6.0F, 10.0F), ModelTransform.pivot(0.0F, 1.0F, 10.0F));
        for (int i = 0; i < 4; i++) {
            root.addChild("leg" + i, ModelPartBuilder.create().uv(72, 44).cuboid(-3.0F, 0.0F, -3.0F, 6.0F, 9.0F, 6.0F), ModelTransform.pivot(i % 2 == 0 ? -8.0F : 8.0F, -9.0F, i < 2 ? -7.0F : 9.0F));
        }
        return TexturedModelData.of(data, 128, 128);
    }

    @Override
    public void animateModel(DreamEaterEntity entity, float limbAngle, float limbDistance, float tickDelta) {
        this.tickDelta = tickDelta;
    }

    @Override
    public void setAngles(DreamEaterEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        float t = animationProgress;
        float open = MathHelper.lerp(this.tickDelta, entity.jawBefore, entity.jawNow);
        boolean asleep = entity.asleep(), stunned = entity.stunned();
        float breath = MathHelper.sin(t * (asleep ? 0.045F : 0.09F));
        this.root.pivotY = asleep ? 30.0F : 24.0F;
        this.body.pivotY = -18.0F + breath * (asleep ? 0.6F : 0.35F);
        this.body.roll = 0.0F;
        for (int i = 0; i < 4; i++) {
            if (asleep) {
                // lying on its belly, legs out to the sides
                this.legs[i].pitch = i < 2 ? -0.4F : 0.4F;
                this.legs[i].roll = i % 2 == 0 ? 1.25F : -1.25F;
                this.legs[i].pivotY = -11.0F;
            } else {
                this.legs[i].pitch = MathHelper.cos(limbAngle * 0.7F + (i == 0 || i == 3 ? 0.0F : (float)Math.PI)) * 0.8F * limbDistance;
                this.legs[i].roll = i % 2 == 0 ? 0.1F : -0.1F;
                this.legs[i].pivotY = -9.0F;
            }
        }
        this.head.pivotY = -20.0F + breath * 0.3F;
        this.jaw.pivotY = -18.0F + breath * 0.3F;
        this.head.yaw = 0.0F;
        this.head.roll = 0.0F;
        if (asleep) {
            this.head.pitch = 0.1F;
            this.jaw.pitch = 0.04F + breath * 0.03F;
        } else if (stunned) {
            this.head.pitch = 0.38F;
            this.head.roll = MathHelper.sin(t * 0.3F) * 0.1F;
            this.jaw.pitch = 0.75F + MathHelper.sin(t * 0.21F) * 0.05F;
            this.body.roll = MathHelper.sin(t * 0.3F) * 0.03F;
        } else {
            this.head.pitch = -open * 0.5F;
            this.jaw.pitch = open * 0.95F;
        }
        this.tail.yaw = asleep ? 0.9F : MathHelper.sin(t * 0.07F) * 0.3F;
        this.tail.pitch = asleep ? 0.05F : -0.12F;
        this.tailTip.yaw = asleep ? 0.9F : MathHelper.sin(t * 0.07F - 0.8F) * 0.45F;
        for (int i = 0; i < 3; i++) {
            // what it has not finished stirs in it
            this.shards[i].pivotY = -9.0F + MathHelper.sin(t * 0.06F + i * 2.1F) * 0.5F;
        }
        if (!asleep && !stunned) {
            // awake, the whole weight of it goes from foot to foot, and the head swings to whoever it has in its eye
            float going = Math.min(1.0F, limbDistance * 2.0F);
            float step = MathHelper.sin(limbAngle * 0.7F);
            this.body.roll = step * 0.045F * going;
            this.body.pivotY += Math.abs(MathHelper.cos(limbAngle * 0.7F)) * 0.9F * going;
            this.body.pitch = -open * 0.06F;
            float look = MathHelper.clamp(headYaw, -35.0F, 35.0F) * 0.017453292F * 0.5F;
            this.head.yaw = look;
            this.jaw.yaw = look;
            this.head.roll = step * 0.03F * going;
            this.jaw.roll = this.head.roll;
            // with its mouth shut it still works its jaw a little, as a thing does that is always hungry
            if (open < 0.05F) {
                float chew = Math.max(0.0F, MathHelper.sin(t * 0.05F)) * (0.5F + 0.5F * MathHelper.sin(t * 0.4F));
                this.jaw.pitch += chew * 0.07F;
            }
            this.tail.yaw += step * 0.25F * going;
            this.tailTip.yaw += MathHelper.sin(limbAngle * 0.7F - 0.9F) * 0.3F * going;
            this.tailTip.pitch = MathHelper.sin(t * 0.05F) * 0.08F;
        } else {
            this.body.pitch = 0.0F;
            this.jaw.yaw = 0.0F;
            this.jaw.roll = 0.0F;
            if (asleep) {
                // asleep, the end of its tail twitches now and then: it dreams, of all things
                float twitch = Math.max(0.0F, MathHelper.sin(t * 0.03F) - 0.8F) * 5.0F;
                this.tailTip.yaw += MathHelper.sin(t * 0.8F) * 0.12F * twitch;
                this.legs[1].pitch += MathHelper.sin(t * 0.7F) * 0.06F * twitch;
            }
        }
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
        this.root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
    }
}
