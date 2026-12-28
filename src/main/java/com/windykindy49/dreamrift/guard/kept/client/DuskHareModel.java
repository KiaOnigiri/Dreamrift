package com.windykindy49.dreamrift.guard.kept.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.guard.kept.DuskHareEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

/** A hare: it goes in bounds, its hind legs before its fore legs, and its ears are after everything there is to be heard. */
final class DuskHareModel extends SinglePartEntityModel<DuskHareEntity> {
    static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("dusk_hare"), "main");
    private final ModelPart root, body, head, rightEar, leftEar, rightFore, leftFore, rightHind, leftHind;
    private float sunk;

    DuskHareModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.rightEar = this.head.getChild("ear_right");
        this.leftEar = this.head.getChild("ear_left");
        this.rightFore = root.getChild("fore_right");
        this.leftFore = root.getChild("fore_left");
        this.rightHind = root.getChild("hind_right");
        this.leftHind = root.getChild("hind_left");
    }

    static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-3.0F, -3.0F, -5.0F, 6.0F, 6.0F, 10.0F).uv(32, 0).cuboid(-1.0F, -4.0F, 5.0F, 2.0F, 3.0F, 2.0F), ModelTransform.pivot(0.0F, 17.0F, 1.0F));
        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(40, 0).cuboid(-2.5F, -4.0F, -5.0F, 5.0F, 5.0F, 6.0F), ModelTransform.pivot(0.0F, 14.0F, -4.0F));
        head.addChild("ear_left", ModelPartBuilder.create().uv(32, 5).cuboid(-1.0F, -8.0F, 0.0F, 2.0F, 8.0F, 1.0F), ModelTransform.of(1.5F, -4.0F, 0.0F, -0.2443F, 0.0F, 0.1571F));
        head.addChild("ear_right", ModelPartBuilder.create().uv(32, 5).mirrored().cuboid(-1.0F, -8.0F, 0.0F, 2.0F, 8.0F, 1.0F).mirrored(false), ModelTransform.of(-1.5F, -4.0F, 0.0F, -0.2443F, 0.0F, -0.1571F));
        root.addChild("fore_left", ModelPartBuilder.create().uv(38, 11).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F), ModelTransform.pivot(1.97F, 18.0F, -2.97F));
        root.addChild("fore_right", ModelPartBuilder.create().uv(38, 11).mirrored().cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F).mirrored(false), ModelTransform.pivot(-1.97F, 18.0F, -2.97F));
        root.addChild("hind_left", ModelPartBuilder.create().uv(46, 11).cuboid(-1.0F, -1.0F, -2.0F, 2.0F, 6.0F, 5.0F).uv(0, 16).cuboid(-1.0F, 5.0F, -4.0F, 2.0F, 2.0F, 6.0F), ModelTransform.pivot(3.0F, 17.0F, 2.97F));
        root.addChild("hind_right", ModelPartBuilder.create().uv(46, 11).mirrored().cuboid(-1.0F, -1.0F, -2.0F, 2.0F, 6.0F, 5.0F).mirrored(false).uv(0, 16).mirrored().cuboid(-1.0F, 5.0F, -4.0F, 2.0F, 2.0F, 6.0F).mirrored(false), ModelTransform.pivot(-3.0F, 17.0F, 2.97F));
        return TexturedModelData.of(data, 64, 32);
    }

    @Override
    public ModelPart getPart() {
        return this.root;
    }

    @Override
    public void setAngles(DuskHareEntity e, float limbAngle, float limbDistance, float t, float headYaw, float headPitch) {
        this.sunk = e.sunk(t - (int)t);
        float walk = Math.min(1.0F, limbDistance * 1.8F), a = limbAngle * 0.9F, up = Math.max(0.0F, MathHelper.sin(a)) * walk, stretch = MathHelper.cos(a) * walk;
        // a bound: off with the hind legs, stretched out in the air, down on the fore legs
        float lift = up * 5.0F;
        this.body.pivotY = 17.0F - lift;
        this.body.pitch = -0.20F * stretch;
        this.head.pivotY = 14.0F - lift - 1.4F * stretch;
        this.head.yaw = headYaw * MathHelper.RADIANS_PER_DEGREE;
        this.head.pitch = headPitch * MathHelper.RADIANS_PER_DEGREE * 0.7F + 0.10F * stretch;
        this.rightFore.pivotY = this.leftFore.pivotY = 18.0F - lift - 0.8F * stretch;
        this.rightFore.pitch = -1.1F * stretch - 0.35F * up;
        this.leftFore.pitch = -0.9F * stretch - 0.35F * up;
        this.rightHind.pivotY = this.leftHind.pivotY = 17.0F - lift + 0.6F * stretch;
        this.rightHind.pitch = 0.95F * stretch + 0.45F * up;
        this.leftHind.pitch = 0.85F * stretch + 0.45F * up;
        // the ears lie back as it runs; standing, now one of them turns, now the other
        float twitch = MathHelper.sin(t * 0.17F + e.getId());
        this.rightEar.pitch = -0.24F - 0.75F * walk;
        this.leftEar.pitch = -0.24F - 0.75F * walk;
        this.rightEar.roll = -0.16F - (1.0F - walk) * 0.35F * Math.max(0.0F, twitch * 6.0F - 5.0F);
        this.leftEar.roll = 0.16F + (1.0F - walk) * 0.35F * Math.max(0.0F, -twitch * 6.0F - 5.0F);
        if (e.hands() == 2) {
            // it nibbles, standing up on its hind legs
            float bite = MathHelper.sin(t * 1.3F);
            this.body.pitch = -0.42F;
            this.head.pivotY = 11.2F;
            this.head.pitch = 0.18F + 0.10F * bite;
            this.rightFore.pivotY = this.leftFore.pivotY = 14.5F;
            this.rightFore.pitch = -1.0F + 0.12F * bite;
            this.leftFore.pitch = -1.0F - 0.12F * bite;
        }
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
        // (in a wall it is a shade, and only its eyes are what they were: those are drawn by a light of their own)
        float dark = light == 0xF000F0 ? 1.0F : 1.0F - 0.75F * this.sunk;
        super.render(matrices, vertices, light, overlay, red * dark, green * dark, blue * dark, alpha);
    }
}
