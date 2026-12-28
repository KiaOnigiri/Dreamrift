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

/** A cloud sheep: a small dark-faced body lost in a heap of cloud, with a tuft of it over the brow, on four short legs. Shorn, the cloud is gone and it is a thin grey thing. */
public class CloudSheepModel {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("cloud_sheep"), "main");
    private final ModelPart root, head, fringe, earLeft, earRight, wool, puffLeft, puffRight, puffTop, puffNape, puffRump, puffChest, tail;
    private final ModelPart[] legs = new ModelPart[4];

    public CloudSheepModel(ModelPart part) {
        this.root = part.getChild("root");
        this.head = this.root.getChild("head");
        this.fringe = this.head.getChild("fringe");
        this.earLeft = this.head.getChild("ear_left");
        this.earRight = this.head.getChild("ear_right");
        this.wool = this.root.getChild("wool");
        this.puffLeft = this.wool.getChild("puff_left");
        this.puffRight = this.wool.getChild("puff_right");
        this.puffTop = this.wool.getChild("puff_top");
        this.puffNape = this.wool.getChild("puff_nape");
        this.puffRump = this.wool.getChild("puff_rump");
        this.puffChest = this.wool.getChild("puff_chest");
        this.tail = this.root.getChild("tail");
        for (int n = 0; n < 4; n++) {
            this.legs[n] = this.root.getChild("leg" + n);
        }
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        // the nought of its height is the ground under it; up is the lesser number
        ModelPartData root = data.getRoot().addChild("root", ModelPartBuilder.create(), ModelTransform.NONE);
        root.addChild("body", ModelPartBuilder.create().uv(0, 19).cuboid(-3.0F, -8.0F, -4.5F, 6.0F, 5.0F, 9.0F), ModelTransform.NONE);
        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(30, 26).cuboid(-3.0F, -3.0F, -4.5F, 6.0F, 5.0F, 5.0F).uv(52, 32).cuboid(-2.0F, -0.5F, -5.5F, 4.0F, 2.0F, 2.0F), ModelTransform.pivot(0.0F, -8.0F, -4.5F));
        head.addChild("fringe", ModelPartBuilder.create().uv(0, 42).cuboid(-3.5F, -2.0F, -4.0F, 7.0F, 3.0F, 5.0F).uv(46, 44).cuboid(-2.4F, -3.0F, -3.4F, 4.0F, 2.0F, 4.0F), ModelTransform.pivot(0.0F, -3.8F, -1.0F));
        head.addChild("ear_left", ModelPartBuilder.create().uv(0, 50).cuboid(-0.5F, -1.0F, -0.5F, 4.0F, 2.0F, 1.0F), ModelTransform.of(3.0F, -1.6F, -1.8F, 0.0F, 0.0F, 0.5F));
        head.addChild("ear_right", ModelPartBuilder.create().uv(0, 50).mirrored().cuboid(-3.5F, -1.0F, -0.5F, 4.0F, 2.0F, 1.0F), ModelTransform.of(-3.0F, -1.6F, -1.8F, 0.0F, 0.0F, -0.5F));
        // the cloud: one thick lump, and on every side of it a lesser one, no two alike
        ModelPartData wool = root.addChild("wool", ModelPartBuilder.create().uv(0, 0).cuboid(-5.0F, -11.5F, -5.5F, 10.0F, 8.0F, 11.0F), ModelTransform.NONE);
        wool.addChild("puff_left", ModelPartBuilder.create().uv(42, 13).cuboid(-1.0F, -3.0F, -3.5F, 3.0F, 6.0F, 7.0F), ModelTransform.pivot(5.0F, -6.7F, 0.8F));
        wool.addChild("puff_right", ModelPartBuilder.create().uv(42, 0).cuboid(-2.0F, -2.5F, -4.0F, 3.0F, 5.0F, 8.0F), ModelTransform.pivot(-5.0F, -7.3F, -0.6F));
        wool.addChild("puff_top", ModelPartBuilder.create().uv(0, 33).cuboid(-3.5F, -2.0F, -3.0F, 7.0F, 3.0F, 6.0F), ModelTransform.pivot(0.7F, -11.5F, 1.6F));
        wool.addChild("puff_nape", ModelPartBuilder.create().uv(46, 36).cuboid(-2.5F, -1.5F, -2.0F, 5.0F, 4.0F, 4.0F), ModelTransform.pivot(-0.8F, -11.5F, -3.4F));
        wool.addChild("puff_rump", ModelPartBuilder.create().uv(26, 36).cuboid(-3.5F, -3.0F, -1.0F, 7.0F, 6.0F, 3.0F), ModelTransform.pivot(-0.3F, -7.4F, 5.5F));
        wool.addChild("puff_chest", ModelPartBuilder.create().uv(24, 45).cuboid(-3.5F, -2.0F, -1.5F, 7.0F, 4.0F, 3.0F), ModelTransform.pivot(0.2F, -5.2F, -5.6F));
        root.addChild("tail", ModelPartBuilder.create().uv(30, 19).cuboid(-1.5F, -1.5F, -0.5F, 3.0F, 3.0F, 3.0F), ModelTransform.pivot(0.4F, -8.4F, 7.0F));
        root.addChild("leg0", ModelPartBuilder.create().uv(52, 26).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F), ModelTransform.pivot(-2.3F, -4.0F, -3.3F));
        root.addChild("leg1", ModelPartBuilder.create().uv(52, 26).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F), ModelTransform.pivot(2.3F, -4.0F, -3.3F));
        root.addChild("leg2", ModelPartBuilder.create().uv(52, 26).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F), ModelTransform.pivot(-2.3F, -4.0F, 3.3F));
        root.addChild("leg3", ModelPartBuilder.create().uv(52, 26).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F), ModelTransform.pivot(2.3F, -4.0F, 3.3F));
        return TexturedModelData.of(data, 64, 64);
    }

    /** Poses it: hanging in the air and treading it slowly, the cloud about it breathing. */
    public void pose(float t, boolean shorn) {
        this.wool.visible = !shorn;
        this.tail.visible = !shorn;
        this.fringe.visible = !shorn;
        float breath = MathHelper.sin(t * 0.08F);
        this.puffLeft.pivotX = 5.0F + breath * 0.35F;
        this.puffRight.pivotX = -5.0F + breath * 0.35F;
        this.puffTop.pivotY = -11.5F + MathHelper.sin(t * 0.06F + 1.0F) * 0.4F;
        this.puffNape.pivotY = -11.5F + MathHelper.sin(t * 0.06F - 0.3F) * 0.35F;
        this.puffRump.pivotZ = 5.5F + MathHelper.sin(t * 0.08F + 1.6F) * 0.35F;
        this.puffChest.pivotZ = -5.6F - MathHelper.sin(t * 0.08F + 0.8F) * 0.25F;
        this.puffTop.yaw = MathHelper.sin(t * 0.021F) * 0.18F;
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

    /** Puts the stack where its body stands: there its collar goes. */
    public void toNeck(MatrixStack matrices) {
        this.root.rotate(matrices);
    }
}
