package com.windykindy49.dreamrift.deep.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.deep.entity.TailorFishEntity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.math.MathHelper;

/**
 * A scissor-fish: a cut of cloth in four lengths that ripple one after another, hemmed all round, with a frayed tail; two buttons for eyes; before it the blades
 * of a pair of scissors that cross at a screw between its eyes, and the bows of them spread to its sides for fins.
 */
public class TailorFishModel extends SinglePartEntityModel<TailorFishEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("deep_tailor_fish"), "main");
    private final ModelPart root, head, mid, back, tail, bladeLeft, bladeRight, bowLeft, bowRight;

    public TailorFishModel(ModelPart part) {
        super(RenderLayer::getEntityCutoutNoCull);
        this.root = part;
        this.head = part.getChild("head");
        this.mid = this.head.getChild("mid");
        this.back = this.mid.getChild("back");
        this.tail = this.back.getChild("tail");
        this.bladeLeft = this.head.getChild("blade_left");
        this.bladeRight = this.head.getChild("blade_right");
        this.bowLeft = this.bladeRight.getChild("bow_left");
        this.bowRight = this.bladeLeft.getChild("bow_right");
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(26, 13).cuboid(-3.0F, -1.0F, -3.0F, 6.0F, 2.0F, 4.0F), ModelTransform.pivot(0.0F, 20.0F, -4.0F));
        head.addChild("eye_left", ModelPartBuilder.create().uv(46, 13).cuboid(1.0F, -2.0F, -2.0F, 2.0F, 1.0F, 2.0F), ModelTransform.NONE);
        head.addChild("eye_right", ModelPartBuilder.create().uv(46, 13).cuboid(-3.0F, -2.0F, -2.0F, 2.0F, 1.0F, 2.0F), ModelTransform.NONE);
        ModelPartData mid = head.addChild("mid", ModelPartBuilder.create().uv(28, 7).cuboid(-5.0F, -0.5F, 0.0F, 10.0F, 1.0F, 5.0F), ModelTransform.pivot(0.0F, 0.0F, 1.0F));
        ModelPartData back = mid.addChild("back", ModelPartBuilder.create().uv(0, 13).cuboid(-4.0F, -0.5F, 0.0F, 8.0F, 1.0F, 5.0F), ModelTransform.pivot(0.0F, 0.0F, 5.0F));
        back.addChild("tail", ModelPartBuilder.create().uv(0, 19).cuboid(-3.0F, 0.0F, 0.0F, 6.0F, 0.0F, 5.0F, Flat.Y), ModelTransform.pivot(0.0F, 0.0F, 5.0F));
        head.addChild("screw", ModelPartBuilder.create().uv(54, 0).cuboid(-1.0F, -1.6F, -1.0F, 2.0F, 3.0F, 2.0F, new Dilation(0.08F)), ModelTransform.pivot(0.0F, 0.0F, -4.0F));
        // the blade that goes to the left before the screw goes to the right behind it
        ModelPartData bladeLeft = head.addChild("blade_left", ModelPartBuilder.create().uv(0, 0).cuboid(-1.0F, -0.9F, -6.0F, 2.0F, 1.0F, 9.0F, new Dilation(0.04F)), ModelTransform.pivot(0.0F, 0.0F, -4.0F));
        bladeLeft.addChild("tip_left", ModelPartBuilder.create().uv(0, 24).cuboid(-0.5F, -0.9F, -10.0F, 1.0F, 1.0F, 4.0F, new Dilation(0.04F)), ModelTransform.NONE);
        bladeLeft.addChild("bow_right", ModelPartBuilder.create().uv(28, 0).cuboid(-6.0F, -0.5F, 0.0F, 7.0F, 1.0F, 6.0F), ModelTransform.pivot(0.0F, -0.3F, 3.0F));
        ModelPartData bladeRight = head.addChild("blade_right", ModelPartBuilder.create().uv(0, 0).mirrored().cuboid(-1.0F, -0.1F, -6.0F, 2.0F, 1.0F, 9.0F), ModelTransform.pivot(0.0F, 0.0F, -4.0F));
        bladeRight.addChild("tip_right", ModelPartBuilder.create().uv(0, 24).mirrored().cuboid(-0.5F, -0.1F, -10.0F, 1.0F, 1.0F, 4.0F), ModelTransform.NONE);
        bladeRight.addChild("bow_left", ModelPartBuilder.create().uv(28, 0).mirrored().cuboid(-1.0F, -0.5F, 0.0F, 7.0F, 1.0F, 6.0F), ModelTransform.pivot(0.0F, 0.3F, 3.0F));
        return TexturedModelData.of(data, 64, 32);
    }

    @Override
    public ModelPart getPart() {
        return this.root;
    }

    @Override
    public void setAngles(TailorFishEntity entity, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
        float fast = MathHelper.clamp((float)entity.getVelocity().length() * 5.0F, 0.0F, 1.0F);
        this.swim(age + entity.getId() * 7, fast, entity.snip() / 8.0F, headPitch);
    }

    /** snip: 1 as the scissors have just shut, 0 when they are open again. */
    public void swim(float age, float fast, float snip, float pitch) {
        float t = age * (0.18F + fast * 0.10F), deep = 0.16F + fast * 0.12F;
        this.head.pitch = pitch * 0.017453292F + MathHelper.sin(t) * 0.07F;
        this.mid.pitch = MathHelper.sin(t - 0.9F) * deep;
        this.back.pitch = MathHelper.sin(t - 1.9F) * deep * 1.25F;
        this.tail.pitch = MathHelper.sin(t - 3.0F) * deep * 1.7F;
        this.head.roll = MathHelper.sin(age * 0.05F) * 0.10F;
        // at rest they stand a little open and close by themselves now and then, as one does with scissors in the hand
        float idle = Math.max(0.0F, MathHelper.sin(age * 0.11F) - 0.72F) * 3.2F;
        float open = 0.40F * (1.0F - Math.max(snip, Math.min(1.0F, idle)));
        this.bladeLeft.yaw = 0.06F + open;
        this.bladeRight.yaw = -0.06F - open;
        this.bowRight.roll = MathHelper.sin(t - 0.5F) * 0.10F;
        this.bowLeft.roll = -this.bowRight.roll;
    }
}
