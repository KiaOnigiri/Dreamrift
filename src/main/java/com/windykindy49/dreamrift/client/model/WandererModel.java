package com.windykindy49.dreamrift.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.entity.WanderingNightmareEntity;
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

/** A wandering nightmare: a long low beast on six legs, with a jaw that hangs open, plates along its back and a tail like a rope of smoke. */
public class WandererModel extends EntityModel<WanderingNightmareEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("wandering_nightmare"), "main");
    private final ModelPart root, body, head, jaw, tail, tailTip;
    private final ModelPart[] legs = new ModelPart[6], plates = new ModelPart[3];

    public WandererModel(ModelPart part) {
        this.root = part.getChild("root");
        this.body = this.root.getChild("body");
        this.head = this.root.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.tail = this.root.getChild("tail");
        this.tailTip = this.tail.getChild("tail_tip");
        for (int i = 0; i < 6; i++) {
            this.legs[i] = this.root.getChild("leg" + i);
        }
        for (int i = 0; i < 3; i++) {
            this.plates[i] = this.body.getChild("plate" + i);
        }
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot().addChild("root", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-5.0F, -4.0F, -9.0F, 10.0F, 8.0F, 18.0F), ModelTransform.pivot(0.0F, -13.0F, 0.0F));
        for (int i = 0; i < 3; i++) {
            body.addChild("plate" + i, ModelPartBuilder.create().uv(0, 54).cuboid(-0.5F, -4.0F, -2.0F, 1.0F, 4.0F, 4.0F), ModelTransform.pivot(0.0F, -4.0F, -5.5F + i * 5.5F));
        }
        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(0, 26).cuboid(-4.0F, -4.0F, -7.0F, 8.0F, 6.0F, 7.0F), ModelTransform.pivot(0.0F, -13.5F, -9.0F));
        head.addChild("jaw", ModelPartBuilder.create().uv(30, 26).cuboid(-3.5F, 0.0F, -6.0F, 7.0F, 2.0F, 6.0F), ModelTransform.pivot(0.0F, 2.0F, -0.5F));
        ModelPartData tail = root.addChild("tail", ModelPartBuilder.create().uv(12, 40).cuboid(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 10.0F), ModelTransform.pivot(0.0F, -14.0F, 9.0F));
        tail.addChild("tail_tip", ModelPartBuilder.create().uv(38, 40).cuboid(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 8.0F), ModelTransform.pivot(0.0F, 0.0F, 10.0F));
        for (int i = 0; i < 6; i++) {
            float x = i % 2 == 0 ? -4.5F : 4.5F, z = -6.5F + (i / 2) * 6.5F;
            root.addChild("leg" + i, ModelPartBuilder.create().uv(0, 40).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 10.0F, 3.0F), ModelTransform.pivot(x, -10.0F, z));
        }
        return TexturedModelData.of(data, 64, 64);
    }

    @Override
    public void setAngles(WanderingNightmareEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        float t = animationProgress;
        boolean weak = entity.isWeak();
        float going = Math.min(1.0F, limbDistance * 2.0F);
        float bite = MathHelper.sin(this.handSwingProgress * (float)Math.PI);
        for (int i = 0; i < 6; i++) {
            // the legs of one side follow one another like a wave; the two sides are out of step
            float phase = (i / 2) * 1.6F + (i % 2) * (float)Math.PI;
            float lift = MathHelper.cos(limbAngle * 0.9F + phase);
            this.legs[i].pitch = lift * 1.1F * limbDistance;
            // a leg that is coming forward is drawn in a little toward the body, and one that bears weight is set wide
            this.legs[i].roll = (i % 2 == 0 ? 1.0F : -1.0F) * (0.12F + MathHelper.sin(limbAngle * 0.9F + phase) * 0.10F * going + (weak ? 0.2F : 0.0F));
        }
        // the body rides over the legs: it rises and falls, and rolls from side to side as the wave of them passes
        this.body.pivotY = -13.0F + MathHelper.sin(t * 0.11F) * 0.4F + MathHelper.sin(limbAngle * 1.8F) * 0.5F * limbDistance + (weak ? 1.6F : 0.0F);
        this.body.roll = MathHelper.sin(limbAngle * 0.9F) * 0.05F * going + (weak ? MathHelper.sin(t * 1.9F) * 0.015F : 0.0F);
        this.body.yaw = MathHelper.sin(limbAngle * 0.9F + 0.8F) * 0.05F * going;
        this.body.pitch = -bite * 0.12F;
        // standing, it casts about with its head low, as a thing that hunts by smell; going, it carries it out straight
        float cast = (1.0F - going) * MathHelper.sin(t * 0.045F) * 0.3F;
        this.head.yaw = headYaw * 0.017453292F * 0.7F + cast;
        this.head.pitch = headPitch * 0.017453292F * 0.6F + 0.12F + (1.0F - going) * (0.12F + MathHelper.sin(t * 0.09F) * 0.06F) + (weak ? 0.3F : 0.0F);
        this.head.roll = cast * 0.3F;
        this.head.pivotY = -13.5F + (this.body.pivotY + 13.0F);
        this.jaw.pitch = 0.3F + MathHelper.sin(t * 0.07F) * 0.08F + bite * 0.9F + going * 0.12F;
        this.head.pitch -= bite * 0.4F;
        // the tail lashes when it goes and when it bites, and hangs when it is beaten
        float lash = 0.5F + going * 0.3F + bite * 0.5F;
        this.tail.pivotY = -14.0F + (this.body.pivotY + 13.0F);
        this.tail.yaw = MathHelper.sin(t * 0.09F + limbAngle * 0.3F) * lash * (weak ? 0.3F : 1.0F);
        this.tail.pitch = weak ? 0.35F : -0.25F + MathHelper.cos(t * 0.06F) * 0.12F - bite * 0.2F;
        this.tailTip.yaw = MathHelper.sin(t * 0.09F + limbAngle * 0.3F - 0.9F) * (lash + 0.2F) * (weak ? 0.3F : 1.0F);
        this.tailTip.pitch = weak ? 0.3F : -0.2F - bite * 0.3F;
        for (int i = 0; i < 3; i++) {
            // the plates along its back lift like hackles when it strikes
            this.plates[i].roll = MathHelper.sin(t * 0.13F + i * 1.3F) * 0.18F;
            this.plates[i].pitch = -bite * 0.5F - going * 0.12F + (weak ? 0.5F : 0.0F);
        }
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
        this.root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
    }
}
