package com.windykindy49.dreamrift.deep.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.math.MathHelper;

/** A kitchen stool, on it a round bowl, and in the bowl the goldfish, which goes round and round and is surprised each time. */
public class GoldfishModel {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("deep_goldfish"), "main");
    public final ModelPart stool, bed, water, bowl, fish;
    private final ModelPart tail, veilLeft, veilRight, armLeft, armRight;

    public GoldfishModel(ModelPart part) {
        this.stool = part.getChild("stool");
        this.bed = part.getChild("bed");
        this.water = part.getChild("water");
        this.bowl = part.getChild("bowl");
        this.fish = part.getChild("fish");
        this.tail = this.fish.getChild("tail");
        this.veilLeft = this.tail.getChild("veil_left");
        this.veilRight = this.tail.getChild("veil_right");
        this.armLeft = this.fish.getChild("arm_left");
        this.armRight = this.fish.getChild("arm_right");
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData stool = root.addChild("stool", ModelPartBuilder.create().uv(0, 18).cuboid(-6.0F, 9.0F, -6.0F, 12.0F, 2.0F, 12.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        stool.addChild("leg0", ModelPartBuilder.create().uv(40, 0).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F), ModelTransform.of(-4.0F, 10.4F, -4.0F, -0.09F, 0.0F, 0.09F));
        stool.addChild("leg1", ModelPartBuilder.create().uv(40, 0).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F), ModelTransform.of(4.0F, 10.4F, -4.0F, -0.09F, 0.0F, -0.09F));
        stool.addChild("leg2", ModelPartBuilder.create().uv(40, 0).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F), ModelTransform.of(-4.0F, 10.4F, 4.0F, 0.09F, 0.0F, 0.09F));
        stool.addChild("leg3", ModelPartBuilder.create().uv(40, 0).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F), ModelTransform.of(4.0F, 10.4F, 4.0F, 0.09F, 0.0F, -0.09F));
        stool.addChild("rung0", ModelPartBuilder.create().uv(40, 16).cuboid(-4.5F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F), ModelTransform.pivot(0.0F, 18.5F, -4.6F));
        stool.addChild("rung1", ModelPartBuilder.create().uv(36, 40).cuboid(-4.5F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F), ModelTransform.pivot(0.0F, 18.5F, 4.6F));
        root.addChild("bed", ModelPartBuilder.create().uv(36, 32).cuboid(-3.5F, 7.0F, -3.5F, 7.0F, 1.0F, 7.0F).uv(54, 6).cuboid(1.0F, 5.6F, 0.6F, 2.0F, 2.0F, 2.0F), ModelTransform.NONE);
        root.addChild("water", ModelPartBuilder.create().uv(0, 32).cuboid(-4.5F, 2.0F, -4.5F, 9.0F, 5.0F, 9.0F), ModelTransform.NONE);
        root.addChild("bowl", ModelPartBuilder.create().uv(0, 0).cuboid(-5.0F, 0.0F, -5.0F, 10.0F, 8.0F, 10.0F).uv(32, 46).cuboid(-4.0F, 7.8F, -4.0F, 8.0F, 1.0F, 8.0F).uv(0, 46).cuboid(-4.0F, -1.6F, -4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.NONE);
        ModelPartData fish = root.addChild("fish", ModelPartBuilder.create().uv(54, 0).cuboid(-1.0F, -1.5F, -2.0F, 2.0F, 3.0F, 3.0F).uv(48, 7).cuboid(-0.5F, -2.5F, -1.2F, 1.0F, 1.0F, 2.0F), ModelTransform.pivot(0.0F, 4.2F, 0.0F));
        fish.addChild("eye_left", ModelPartBuilder.create().uv(60, 10).cuboid(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.pivot(1.0F, -0.6F, -1.2F));
        fish.addChild("eye_right", ModelPartBuilder.create().uv(60, 10).mirrored().cuboid(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F), ModelTransform.pivot(-1.0F, -0.6F, -1.2F));
        ModelPartData tail = fish.addChild("tail", ModelPartBuilder.create().uv(48, 10).cuboid(-0.5F, -1.0F, 0.0F, 1.0F, 2.0F, 1.0F), ModelTransform.pivot(0.0F, 0.0F, 0.9F));
        tail.addChild("veil_left", ModelPartBuilder.create().uv(48, 0).cuboid(0.0F, -2.0F, 0.0F, 0.0F, 4.0F, 3.0F, Flat.X), ModelTransform.of(0.3F, 0.0F, 0.7F, 0.0F, 0.32F, 0.0F));
        tail.addChild("veil_right", ModelPartBuilder.create().uv(48, 0).mirrored().cuboid(0.0F, -2.0F, 0.0F, 0.0F, 4.0F, 3.0F, Flat.X), ModelTransform.of(-0.3F, 0.0F, 0.7F, 0.0F, -0.32F, 0.0F));
        fish.addChild("arm_left", ModelPartBuilder.create().uv(52, 10).cuboid(0.0F, 0.0F, -0.5F, 2.0F, 0.0F, 2.0F, Flat.Y), ModelTransform.of(1.0F, 0.8F, -0.8F, 0.0F, -0.4F, 0.5F));
        fish.addChild("arm_right", ModelPartBuilder.create().uv(52, 10).mirrored().cuboid(-2.0F, 0.0F, -0.5F, 2.0F, 0.0F, 2.0F, Flat.Y), ModelTransform.of(-1.0F, 0.8F, -0.8F, 0.0F, 0.4F, -0.5F));
        return TexturedModelData.of(data, 64, 64);
    }

    /** One moment of it: how old it is, and how far it has turned to whoever stands before it (0 not at all, 1 altogether), with where they are, in radians. */
    public void pose(float age, float turned, float towards, boolean speaks) {
        this.fish.traverse().forEach(ModelPart::resetTransform);
        float round = age * 0.055F, beat = MathHelper.sin(age * (0.34F + 0.2F * turned));
        float r = 1.5F * (1.0F - turned) + 1.0F * turned, a = turned > 0.0F ? MathHelper.lerp(turned, MathHelper.wrapDegrees(round * 57.29578F) * 0.017453292F, towards) : round;
        this.fish.pivotX = -MathHelper.sin(a) * r;
        this.fish.pivotZ = -MathHelper.cos(a) * r;
        this.fish.pivotY += 0.5F * MathHelper.sin(age * 0.07F);
        // going round it looks along the glass; spoken to, it looks straight out through it
        this.fish.yaw = a + (1.0F - turned) * 1.5707964F;
        this.fish.pitch = speaks ? -0.22F + 0.10F * MathHelper.sin(age * 0.6F) : 0.05F * MathHelper.sin(age * 0.05F);
        this.tail.yaw = 0.42F * beat;
        this.veilLeft.yaw += 0.18F * MathHelper.sin(age * 0.34F - 1.0F);
        this.veilRight.yaw += 0.18F * MathHelper.sin(age * 0.34F - 1.0F);
        this.armLeft.roll += 0.4F * MathHelper.sin(age * 0.5F);
        this.armRight.roll -= 0.4F * MathHelper.sin(age * 0.5F);
    }
}
