package com.windykindy49.dreamrift.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

/** A cloud sheep: a small dark-faced body lost in a heap of cloud, on four short legs that do not quite reach the ground. Shorn, the cloud is gone and it is a thin grey thing. */
public class CloudSheepModel {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("cloud_sheep"), "main");
    private final ModelPart root, head, earLeft, earRight, wool, puffLeft, puffRight, puffTop, tail;
    private final ModelPart[] legs = new ModelPart[4];

    public CloudSheepModel(ModelPart part) {
        this.root = part.getChild("root");
        this.head = this.root.getChild("head");
        this.earLeft = this.head.getChild("ear_left");
        this.earRight = this.head.getChild("ear_right");
        this.wool = this.root.getChild("wool");
        this.puffLeft = this.wool.getChild("puff_left");
        this.puffRight = this.wool.getChild("puff_right");
        this.puffTop = this.wool.getChild("puff_top");
        this.tail = this.root.getChild("tail");
        for (int n = 0; n < 4; n++) {
            this.legs[n] = this.root.getChild("leg" + n);
        }
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        // the nought of its height is the ground under it; up is the lesser number
        ModelPartData root = data.getRoot().addChild("root", ModelPartBuilder.create(), ModelTransform.NONE);
        root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-3.0F, -8.0F, -4.5F, 6.0F, 5.0F, 9.0F), ModelTransform.NONE);
        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(0, 14).cuboid(-2.0F, -3.0F, -4.0F, 4.0F, 4.0F, 4.0F), ModelTransform.pivot(0.0F, -7.0F, -4.0F));
        head.addChild("ear_left", ModelPartBuilder.create().uv(16, 14).cuboid(0.0F, 0.0F, -1.0F, 2.0F, 1.0F, 2.0F), ModelTransform.of(2.0F, -2.0F, -1.5F, 0.0F, 0.0F, 0.5F));
        head.addChild("ear_right", ModelPartBuilder.create().uv(16, 14).mirrored().cuboid(-2.0F, 0.0F, -1.0F, 2.0F, 1.0F, 2.0F), ModelTransform.of(-2.0F, -2.0F, -1.5F, 0.0F, 0.0F, -0.5F));
        ModelPartData wool = root.addChild("wool", ModelPartBuilder.create().uv(0, 32).cuboid(-4.0F, -10.0F, -5.0F, 8.0F, 8.0F, 10.0F), ModelTransform.NONE);
        wool.addChild("puff_left", ModelPartBuilder.create().uv(40, 32).cuboid(0.0F, -3.0F, -3.0F, 3.0F, 6.0F, 6.0F), ModelTransform.pivot(3.0F, -6.0F, 0.5F));
        wool.addChild("puff_right", ModelPartBuilder.create().uv(40, 32).mirrored().cuboid(-3.0F, -3.0F, -3.0F, 3.0F, 6.0F, 6.0F), ModelTransform.pivot(-3.0F, -6.0F, -0.5F));
        wool.addChild("puff_top", ModelPartBuilder.create().uv(38, 46).cuboid(-3.0F, -3.0F, -3.0F, 6.0F, 3.0F, 6.0F), ModelTransform.pivot(0.5F, -10.0F, 0.5F));
        root.addChild("tail", ModelPartBuilder.create().uv(0, 52).cuboid(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 3.0F), ModelTransform.pivot(0.0F, -7.0F, 4.5F));
        int[][] at = {{-2, -3}, {2, -3}, {-2, 3}, {2, 3}};
        for (int n = 0; n < 4; n++) {
            root.addChild("leg" + n, ModelPartBuilder.create().uv(24, 14).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.pivot(at[n][0], -3.0F, at[n][1]));
        }
        return TexturedModelData.of(data, 64, 64);
    }

    /** Poses it: hanging in the air and treading it slowly, the cloud about it breathing. */
    public void pose(float t, boolean shorn) {
        this.wool.visible = !shorn;
        this.tail.visible = !shorn;
        float breath = MathHelper.sin(t * 0.08F);
        this.puffLeft.xScale = 1.0F + breath * 0.12F;
        this.puffRight.xScale = 1.0F - breath * 0.12F;
        this.puffTop.yScale = 1.0F + MathHelper.sin(t * 0.06F + 1.0F) * 0.2F;
        this.puffTop.yaw = MathHelper.sin(t * 0.021F) * 0.3F;
        // it looks about slowly, and now and then puts its head down as if there were grass in the air
        float graze = Math.max(0.0F, MathHelper.sin(t * 0.017F) - 0.55F) / 0.45F;
        this.head.pitch = 0.1F + MathHelper.sin(t * 0.05F) * 0.08F + graze * 0.7F + graze * MathHelper.sin(t * 0.5F) * 0.06F;
        this.head.yaw = MathHelper.sin(t * 0.031F) * 0.25F * (1.0F - graze);
        this.head.roll = MathHelper.sin(t * 0.043F) * 0.06F;
        // an ear flicks; the tail wags in short bursts
        float flick = Math.max(0.0F, MathHelper.sin(t * 0.047F) - 0.85F) / 0.15F;
        this.earLeft.roll = 0.5F + flick * MathHelper.sin(t * 1.6F) * 0.5F;
        this.earRight.roll = -0.5F - Math.max(0.0F, MathHelper.sin(t * 0.039F + 2.0F) - 0.85F) / 0.15F * MathHelper.sin(t * 1.6F) * 0.5F;
        float wag = Math.max(0.0F, MathHelper.sin(t * 0.026F + 1.0F) - 0.5F) * 2.0F;
        this.tail.yaw = MathHelper.sin(t * 0.9F) * 0.5F * wag;
        this.tail.pitch = 0.2F - wag * 0.3F;
        for (int n = 0; n < 4; n++) {
            // it treads the air under it, the legs of a side together like a thing that paces
            this.legs[n].pitch = MathHelper.sin(t * 0.12F + (n % 2) * (float)Math.PI + (n / 2) * 0.5F) * 0.35F;
        }
        this.root.roll = MathHelper.sin(t * 0.06F) * 0.03F;
    }

    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
        this.root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
    }
}
