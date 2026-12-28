package com.windykindy49.dreamrift.deep.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;

/** What there is besides her in the last place: a thought, which is a moth with one eye, and a tear. */
public final class SmallModels {
    public static final EntityModelLayer THOUGHT = new EntityModelLayer(Dreamrift.id("deep_thought"), "main"), TEAR = new EntityModelLayer(Dreamrift.id("deep_tear"), "main");

    private SmallModels() {
    }

    public static final class Thought {
        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData root = data.getRoot();
            ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(20, 0).cuboid(-3.5F, -3.5F, -3.0F, 7.0F, 7.0F, 6.0F).uv(0, 0).cuboid(-2.5F, -4.5F, -2.4F, 5.0F, 9.0F, 5.0F).uv(34, 24).cuboid(-4.5F, -2.5F, -2.4F, 9.0F, 5.0F, 5.0F), ModelTransform.pivot(0.0F, 18.0F, 0.0F));
            body.addChild("ball", ModelPartBuilder.create().uv(48, 34).cuboid(-3.0F, -3.0F, -1.0F, 6.0F, 6.0F, 1.0F), ModelTransform.pivot(0.0F, 0.0F, -3.0F));
            body.addChild("iris", ModelPartBuilder.create().uv(46, 9).cuboid(-1.5F, -1.5F, -0.5F, 3.0F, 3.0F, 1.0F), ModelTransform.pivot(0.0F, 0.0F, -4.0F));
            body.addChild("lid", ModelPartBuilder.create().uv(46, 0).cuboid(-3.5F, 0.0F, -1.5F, 7.0F, 7.0F, 2.0F, new Dilation(0.04F)), ModelTransform.pivot(0.0F, -3.5F, -3.1F));
            body.addChild("tail", ModelPartBuilder.create().uv(0, 14).cuboid(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 4.0F).uv(48, 41).cuboid(-1.0F, -1.0F, 4.0F, 2.0F, 2.0F, 2.0F), ModelTransform.of(0.0F, 1.0F, 3.0F, -0.4F, 0.0F, 0.0F));
            body.addChild("feeler_left", ModelPartBuilder.create().uv(38, 34).cuboid(-2.5F, -8.0F, 0.0F, 5.0F, 8.0F, 0.0F, Flat.Z), ModelTransform.of(1.6F, -3.6F, -1.6F, 0.5F, 0.0F, 0.45F));
            body.addChild("feeler_right", ModelPartBuilder.create().uv(38, 34).mirrored().cuboid(-2.5F, -8.0F, 0.0F, 5.0F, 8.0F, 0.0F, Flat.Z), ModelTransform.of(-1.6F, -3.6F, -1.6F, 0.5F, 0.0F, -0.45F));
            ModelPartData wingLeft = body.addChild("wing_left", ModelPartBuilder.create().uv(20, 13).cuboid(0.0F, 0.0F, -5.0F, 9.0F, 0.0F, 11.0F, Flat.Y), ModelTransform.of(3.0F, -2.0F, 0.0F, 0.0F, 0.0F, -0.3F));
            ModelPartData wingRight = body.addChild("wing_right", ModelPartBuilder.create().uv(20, 13).mirrored().cuboid(-9.0F, 0.0F, -5.0F, 9.0F, 0.0F, 11.0F, Flat.Y), ModelTransform.of(-3.0F, -2.0F, 0.0F, 0.0F, 0.0F, 0.3F));
            wingLeft.addChild("tip_left", ModelPartBuilder.create().uv(0, 24).cuboid(0.0F, 0.0F, -5.0F, 6.0F, 0.0F, 11.0F, Flat.Y), ModelTransform.of(9.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1F));
            wingRight.addChild("tip_right", ModelPartBuilder.create().uv(0, 24).mirrored().cuboid(-6.0F, 0.0F, -5.0F, 6.0F, 0.0F, 11.0F, Flat.Y), ModelTransform.of(-9.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1F));
            body.addChild("hind_left", ModelPartBuilder.create().uv(0, 35).cuboid(0.0F, 0.0F, 0.0F, 10.0F, 0.0F, 9.0F, Flat.Y), ModelTransform.of(2.6F, -0.8F, 1.5F, 0.0F, -0.4F, -0.2F));
            body.addChild("hind_right", ModelPartBuilder.create().uv(0, 35).mirrored().cuboid(-10.0F, 0.0F, 0.0F, 10.0F, 0.0F, 9.0F, Flat.Y), ModelTransform.of(-2.6F, -0.8F, 1.5F, 0.0F, 0.4F, 0.2F));
            body.addChild("foot_left", ModelPartBuilder.create().uv(60, 9).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(1.8F, 3.4F, -0.6F, 0.2F, 0.0F, -0.15F));
            body.addChild("foot_right", ModelPartBuilder.create().uv(60, 9).mirrored().cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F), ModelTransform.of(-1.8F, 3.4F, -0.6F, 0.2F, 0.0F, 0.15F));
            return TexturedModelData.of(data, 64, 64);
        }
    }

    public static final class Tear {
        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData root = data.getRoot();
            ModelPartData drop = root.addChild("drop", ModelPartBuilder.create().uv(88, 0).cuboid(-14.0F, -12.0F, -14.0F, 28.0F, 24.0F, 28.0F).uv(0, 0).cuboid(-11.0F, -17.0F, -11.0F, 22.0F, 34.0F, 22.0F).uv(0, 104).cuboid(-17.0F, -9.0F, -11.0F, 34.0F, 18.0F, 22.0F).uv(88, 52).cuboid(-11.0F, -9.0F, -17.0F, 22.0F, 18.0F, 34.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));
            drop.addChild("top", ModelPartBuilder.create().uv(200, 0).cuboid(-6.0F, -23.0F, -6.0F, 12.0F, 7.0F, 12.0F).uv(200, 19).cuboid(-3.0F, -28.0F, -3.0F, 6.0F, 6.0F, 6.0F), ModelTransform.NONE);
            return TexturedModelData.of(data, 256, 256);
        }
    }
}
