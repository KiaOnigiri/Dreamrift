package com.windykindy49.dreamrift.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.client.model.Dilation;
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

/** The cub of a wandering nightmare, no higher than a cat: six short legs, a head too large for it, horns for ears, a crest of three plates, and between its ribs a fire no larger than a lamp's. */
public class NightmarelingModel {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("nightmareling"), "main");
    private final ModelPart body, head, earLeft, earRight, tail, tailTip, collar;
    private final ModelPart[] legs = new ModelPart[6], plates = new ModelPart[3];

    public NightmarelingModel(ModelPart part) {
        this.body = part.getChild("body");
        this.head = this.body.getChild("head");
        this.earLeft = this.head.getChild("ear_left");
        this.earRight = this.head.getChild("ear_right");
        this.tail = this.body.getChild("tail");
        this.tailTip = this.tail.getChild("tail_tip");
        this.collar = this.body.getChild("collar");
        for (int i = 0; i < 6; i++) {
            this.legs[i] = this.body.getChild("leg" + i);
        }
        for (int i = 0; i < 3; i++) {
            this.plates[i] = this.body.getChild("plate" + i);
        }
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        // the nought of its height is the ground under it; up is the lesser number
        ModelPartData body = data.getRoot().addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-2.5F, -2.0F, -4.0F, 5.0F, 4.0F, 8.0F), ModelTransform.pivot(0.0F, -6.0F, 0.0F));
        ModelPartData head = body.addChild("head", ModelPartBuilder.create().uv(26, 0).cuboid(-3.0F, -4.0F, -5.0F, 6.0F, 5.0F, 5.0F).uv(26, 10).cuboid(-2.0F, -1.0F, -8.0F, 4.0F, 2.0F, 3.0F), ModelTransform.pivot(0.0F, -1.0F, -3.0F));
        head.addChild("ear_left", ModelPartBuilder.create().uv(48, 0).cuboid(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F), ModelTransform.pivot(2.0F, -3.0F, -2.5F));
        head.addChild("ear_right", ModelPartBuilder.create().uv(48, 0).mirrored().cuboid(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F), ModelTransform.pivot(-2.0F, -3.0F, -2.5F));
        for (int i = 0; i < 3; i++) {
            body.addChild("plate" + i, ModelPartBuilder.create().uv(50, 10).cuboid(-0.5F, -3.0F, 0.0F, 1.0F, 3.0F, 2.0F), ModelTransform.pivot(0.0F, -1.5F, -2.0F + i * 2.0F));
        }
        for (int i = 0; i < 6; i++) {
            ModelPartBuilder leg = ModelPartBuilder.create().uv(0, 12);
            body.addChild("leg" + i, (i % 2 == 0 ? leg : leg.mirrored()).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.pivot(i % 2 == 0 ? -1.5F : 1.5F, 1.0F, -3.0F + i / 2 * 3.0F));
        }
        ModelPartData tail = body.addChild("tail", ModelPartBuilder.create().uv(8, 12).cuboid(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F), ModelTransform.pivot(0.0F, -1.0F, 3.5F));
        tail.addChild("tail_tip", ModelPartBuilder.create().uv(40, 10).cuboid(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 3.0F, new Dilation(-0.01F)), ModelTransform.pivot(0.0F, 0.0F, 3.5F));
        // (just behind the head)
        body.addChild("collar", ModelPartBuilder.create().uv(26, 16).cuboid(-3.0F, -2.5F, -3.0F, 6.0F, 5.0F, 1.0F), ModelTransform.NONE);
        return TexturedModelData.of(data, 64, 32);
    }

    /** Poses it: at a moment of its time, going so hard (0 to 1). Standing, it hangs in the air and treads it, and casts about with its nose. */
    public void pose(float t, float going) {
        float walk = t * 0.42F, swing = 0.28F + going * 0.45F;
        for (int i = 0; i < 6; i++) {
            // the legs of one side follow one another like a wave, the two sides out of step, as those of the grown ones do
            this.legs[i].pitch = MathHelper.cos(walk + i / 2 * 1.6F + i % 2 * (float)Math.PI) * swing;
            this.legs[i].roll = i % 2 == 0 ? 0.08F : -0.08F;
        }
        this.body.pivotY = -6.0F + MathHelper.sin(walk * 2.0F) * 0.25F * going;
        this.body.roll = MathHelper.sin(walk) * 0.05F * going;
        this.head.yaw = MathHelper.sin(t * 0.04F) * 0.45F * (1.0F - going);
        this.head.pitch = 0.08F + MathHelper.sin(t * 0.09F) * 0.06F;
        this.head.roll = MathHelper.sin(t * 0.04F + 0.7F) * 0.14F * (1.0F - going);
        float twitch = Math.max(0.0F, MathHelper.sin(t * 0.053F) - 0.9F) * 10.0F * MathHelper.sin(t * 1.3F) * 0.25F;
        this.earLeft.pitch = this.earRight.pitch = 0.55F - going * 0.25F;
        this.earLeft.pitch -= twitch;
        this.earLeft.yaw = 0.30F;
        this.earRight.yaw = -0.30F;
        for (int i = 0; i < 3; i++) {
            this.plates[i].pitch = -0.45F - going * 0.15F + MathHelper.sin(t * 0.13F + i * 1.3F) * 0.05F;
        }
        // its tail stands up, and wags
        this.tail.pitch = 0.65F - going * 0.35F;
        this.tail.yaw = MathHelper.sin(t * 0.21F) * 0.30F;
        this.tailTip.pitch = 0.35F;
        this.tailTip.yaw = MathHelper.sin(t * 0.21F - 0.8F) * 0.35F;
    }

    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, boolean collared) {
        this.collar.visible = collared;
        this.body.render(matrices, vertices, light, overlay);
    }
}
