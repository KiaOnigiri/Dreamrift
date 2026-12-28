package com.windykindy49.dreamrift.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** A firefly of dreams, smaller than a bee: a body, a lamp behind it with a glow about the lamp, a pair of wings. Gone dark, it lies on its back with its wings spread. */
public class FireflyModel {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("dream_firefly"), "main");
    public static final Identifier TEXTURE = Dreamrift.id("textures/entity/dream_firefly.png");
    private final RenderLayer skin = RenderLayer.getEntityCutoutNoCull(TEXTURE), light = RenderLayer.getEntityTranslucentEmissive(TEXTURE);
    private final ModelPart root, body, lamp, dead, glow, wingLeft, wingRight;

    public FireflyModel(ModelPart part) {
        this.root = part.getChild("root");
        this.body = this.root.getChild("body");
        this.lamp = this.root.getChild("lamp");
        this.dead = this.root.getChild("dead");
        this.glow = this.root.getChild("glow");
        this.wingLeft = this.body.getChild("wing_left");
        this.wingRight = this.body.getChild("wing_right");
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        // the nought of its height is where it is; up is the lesser number
        ModelPartData root = data.getRoot().addChild("root", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, -4.0F, 0.0F));
        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-1.5F, -1.5F, -3.0F, 3.0F, 3.0F, 3.0F)
            .uv(24, 0).cuboid(-1.5F, -2.5F, -5.0F, 1.0F, 1.0F, 2.0F).uv(24, 0).cuboid(0.5F, -2.5F, -5.0F, 1.0F, 1.0F, 2.0F), ModelTransform.NONE);
        body.addChild("wing_left", ModelPartBuilder.create().uv(20, 6).cuboid(0.0F, -0.02F, -1.0F, 4.0F, 0.0F, 3.0F, Figures.TOP).cuboid(0.0F, 0.02F, -1.0F, 4.0F, 0.0F, 3.0F, Figures.UNDER), ModelTransform.pivot(1.0F, -1.5F, -1.5F));
        body.addChild("wing_right", ModelPartBuilder.create().uv(20, 6).mirrored().cuboid(-4.0F, -0.02F, -1.0F, 4.0F, 0.0F, 3.0F, Figures.TOP).cuboid(-4.0F, 0.02F, -1.0F, 4.0F, 0.0F, 3.0F, Figures.UNDER), ModelTransform.pivot(-1.0F, -1.5F, -1.5F));
        ModelTransform behind = ModelTransform.of(0.0F, 0.5F, 0.0F, -0.3F, 0.0F, 0.0F);
        root.addChild("lamp", ModelPartBuilder.create().uv(12, 0).cuboid(-1.5F, -1.5F, -0.5F, 3.0F, 3.0F, 3.0F), behind);
        root.addChild("dead", ModelPartBuilder.create().uv(20, 10).cuboid(-1.5F, -1.5F, -0.5F, 3.0F, 3.0F, 3.0F), behind);
        root.addChild("glow", ModelPartBuilder.create().uv(0, 6).cuboid(-2.5F, -2.5F, -1.5F, 5.0F, 5.0F, 5.0F), behind);
        return TexturedModelData.of(data, 32, 16);
    }

    /** Draws it where the stack stands, turned so far about (in degrees), its wings and its light at this moment of its time; and with a collar, if it wears one. */
    public void draw(MatrixStack matrices, VertexConsumerProvider consumers, int light, float age, float heading, boolean dark, @org.jetbrains.annotations.Nullable CollarModel collar) {
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - heading));
        matrices.scale(-1.0F, -1.0F, 1.0F);
        this.lamp.visible = this.glow.visible = false;
        this.dead.visible = dark;
        this.body.visible = true;
        this.root.pivotY = dark ? -1.6F : -4.0F;
        this.root.pitch = dark ? 0.0F : -0.12F + MathHelper.sin(age * 0.11F) * 0.10F;
        this.root.roll = dark ? (float)Math.PI : MathHelper.sin(age * 0.07F) * 0.12F;
        float beat = dark ? 0.0F : MathHelper.sin(age * 2.4F) * 0.75F - 0.25F;
        this.wingLeft.roll = beat;
        this.wingRight.roll = -beat;
        this.wingLeft.yaw = -0.25F;
        this.wingRight.yaw = 0.25F;
        // (its own lamp lights it: it is never quite dark while it burns)
        int lit = dark ? light : Math.max(light & 0xFFFF, 0xB0) | light & 0xFFFF0000;
        this.root.render(matrices, consumers.getBuffer(this.skin), lit, OverlayTexture.DEFAULT_UV);
        if (collar != null) {
            matrices.push();
            this.root.rotate(matrices);
            CollarModel.draw(collar.firefly, matrices, consumers);
            matrices.pop();
        }
        if (!dark) {
            this.body.visible = false;
            this.lamp.visible = true;
            VertexConsumer shine = consumers.getBuffer(this.light);
            this.root.render(matrices, shine, 0xF000F0, OverlayTexture.DEFAULT_UV);
            this.lamp.visible = false;
            this.glow.visible = true;
            this.root.render(matrices, shine, 0xF000F0, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 0.22F + 0.10F * MathHelper.sin(age * 0.17F));
        }
        matrices.pop();
    }
}
