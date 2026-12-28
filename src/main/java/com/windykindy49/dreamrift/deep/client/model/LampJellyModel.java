package com.windykindy49.dreamrift.deep.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.deep.entity.LampJellyEntity;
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

/** A lamp jelly: a lampshade in three tiers with a fringe, a brass knob on it, a warm bulb inside, and six ribbons of tentacle under it, each in two lengths. */
public class LampJellyModel extends SinglePartEntityModel<LampJellyEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("deep_lamp_jelly"), "main");
    private final ModelPart root, shade, bulb;
    private final ModelPart[] arms = new ModelPart[6], ends = new ModelPart[6];

    public LampJellyModel(ModelPart part) {
        super(RenderLayer::getEntityTranslucentCull);
        this.root = part;
        this.shade = part.getChild("shade");
        this.bulb = part.getChild("bulb");
        for (int i = 0; i < 6; i++) {
            this.arms[i] = part.getChild("arm" + i);
            this.ends[i] = this.arms[i].getChild("end" + i);
        }
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData shade = root.addChild("shade", ModelPartBuilder.create().uv(40, 44).cuboid(-3.0F, -8.0F, -3.0F, 6.0F, 2.0F, 6.0F), ModelTransform.pivot(0.0F, 10.0F, 0.0F));
        shade.addChild("mid", ModelPartBuilder.create().uv(0, 35).cuboid(-5.0F, -6.0F, -5.0F, 10.0F, 3.0F, 10.0F), ModelTransform.NONE);
        shade.addChild("low", ModelPartBuilder.create().uv(0, 0).cuboid(-7.0F, -3.0F, -7.0F, 14.0F, 4.0F, 14.0F), ModelTransform.NONE);
        shade.addChild("knob", ModelPartBuilder.create().uv(56, 39).cuboid(-1.0F, -10.0F, -1.0F, 2.0F, 2.0F, 2.0F), ModelTransform.NONE);
        shade.addChild("fringe", ModelPartBuilder.create().uv(0, 18).cuboid(-7.0F, 1.0F, -7.0F, 14.0F, 3.0F, 14.0F), ModelTransform.NONE);
        root.addChild("bulb", ModelPartBuilder.create().uv(40, 35).cuboid(-2.0F, -4.0F, -2.0F, 4.0F, 5.0F, 4.0F, new Dilation(0.04F)), ModelTransform.pivot(0.0F, 10.0F, 0.0F));
        ModelPartData arm0 = root.addChild("arm0", ModelPartBuilder.create().uv(56, 21).cuboid(-1.0F, 0.0F, 0.0F, 2.0F, 6.0F, 0.0F, Flat.Z), ModelTransform.of(0.0F, 11.0F, -4.0F, 0.0F, 0.0F, 0.0F));
        arm0.addChild("end0", ModelPartBuilder.create().uv(56, 0).cuboid(-1.0F, 0.0F, 0.0F, 2.0F, 7.0F, 0.0F, Flat.Z), ModelTransform.pivot(0.0F, 6.0F, 0.0F));
        ModelPartData arm1 = root.addChild("arm1", ModelPartBuilder.create().uv(60, 21).cuboid(-1.0F, 0.0F, 0.0F, 2.0F, 6.0F, 0.0F, Flat.Z), ModelTransform.of(3.4F, 11.0F, -2.0F, 0.0F, -1.047F, 0.0F));
        arm1.addChild("end1", ModelPartBuilder.create().uv(60, 0).cuboid(-1.0F, 0.0F, 0.0F, 2.0F, 7.0F, 0.0F, Flat.Z), ModelTransform.pivot(0.0F, 6.0F, 0.0F));
        ModelPartData arm2 = root.addChild("arm2", ModelPartBuilder.create().uv(56, 27).cuboid(-1.0F, 0.0F, 0.0F, 2.0F, 6.0F, 0.0F, Flat.Z), ModelTransform.of(3.4F, 11.0F, 2.0F, 0.0F, -2.094F, 0.0F));
        arm2.addChild("end2", ModelPartBuilder.create().uv(56, 7).cuboid(-1.0F, 0.0F, 0.0F, 2.0F, 7.0F, 0.0F, Flat.Z), ModelTransform.pivot(0.0F, 6.0F, 0.0F));
        ModelPartData arm3 = root.addChild("arm3", ModelPartBuilder.create().uv(60, 27).cuboid(-1.0F, 0.0F, 0.0F, 2.0F, 6.0F, 0.0F, Flat.Z), ModelTransform.of(0.0F, 11.0F, 4.0F, 0.0F, 3.142F, 0.0F));
        arm3.addChild("end3", ModelPartBuilder.create().uv(60, 7).cuboid(-1.0F, 0.0F, 0.0F, 2.0F, 7.0F, 0.0F, Flat.Z), ModelTransform.pivot(0.0F, 6.0F, 0.0F));
        ModelPartData arm4 = root.addChild("arm4", ModelPartBuilder.create().uv(56, 33).cuboid(-1.0F, 0.0F, 0.0F, 2.0F, 6.0F, 0.0F, Flat.Z), ModelTransform.of(-3.4F, 11.0F, 2.0F, 0.0F, 2.094F, 0.0F));
        arm4.addChild("end4", ModelPartBuilder.create().uv(56, 14).cuboid(-1.0F, 0.0F, 0.0F, 2.0F, 7.0F, 0.0F, Flat.Z), ModelTransform.pivot(0.0F, 6.0F, 0.0F));
        ModelPartData arm5 = root.addChild("arm5", ModelPartBuilder.create().uv(60, 33).cuboid(-1.0F, 0.0F, 0.0F, 2.0F, 6.0F, 0.0F, Flat.Z), ModelTransform.of(-3.4F, 11.0F, -2.0F, 0.0F, 1.047F, 0.0F));
        arm5.addChild("end5", ModelPartBuilder.create().uv(60, 14).cuboid(-1.0F, 0.0F, 0.0F, 2.0F, 7.0F, 0.0F, Flat.Z), ModelTransform.pivot(0.0F, 6.0F, 0.0F));
        return TexturedModelData.of(data, 64, 64);
    }

    @Override
    public ModelPart getPart() {
        return this.root;
    }

    @Override
    public void setAngles(LampJellyEntity entity, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
        this.pulse(MathHelper.floorMod(age - entity.getId() % 24, 24.0F) / 24.0F, age);
    }

    /** It goes by strokes: the shade closes at once and opens slowly; the ribbons are pulled after it and swing on when it has stopped. */
    public void pulse(float stroke, float age) {
        float shut = stroke < 0.16F ? stroke / 0.16F : 1.0F - (stroke - 0.16F) / 0.84F;
        shut = shut * shut * (3.0F - 2.0F * shut);
        this.shade.xScale = this.shade.zScale = 1.0F - shut * 0.13F;
        this.shade.yScale = 1.0F + shut * 0.10F;
        this.shade.roll = MathHelper.sin(age * 0.05F) * 0.05F;
        this.bulb.roll = -MathHelper.sin(age * 0.05F) * 0.08F;
        for (int i = 0; i < 6; i++) {
            float w = MathHelper.sin(age * 0.09F + i * 1.7F);
            // out from under the shade as it opens, drawn in as it shuts; the lower length comes after
            this.arms[i].pitch = 0.20F - shut * 0.26F + w * 0.10F;
            this.arms[i].roll = MathHelper.sin(age * 0.07F + i * 2.3F) * 0.08F;
            this.ends[i].pitch = -0.22F + shut * 0.30F + MathHelper.sin(age * 0.09F + i * 1.7F - 0.9F) * 0.16F;
        }
    }
}
