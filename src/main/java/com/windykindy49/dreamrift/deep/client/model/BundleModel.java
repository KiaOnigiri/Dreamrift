package com.windykindy49.dreamrift.deep.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;

/** A coat with its sleeves tied over whatever is in it; a letter and the neck of a bottle look out. */
public final class BundleModel {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("deep_bundle"), "main");

    private BundleModel() {
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("sack", ModelPartBuilder.create().uv(0, 0).cuboid(-6.0F, -6.0F, -5.0F, 12.0F, 6.0F, 10.0F), ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        root.addChild("top", ModelPartBuilder.create().uv(0, 16).cuboid(-4.0F, -9.0F, -4.0F, 8.0F, 4.0F, 8.0F), ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        root.addChild("knot", ModelPartBuilder.create().uv(44, 0).cuboid(-2.0F, -11.0F, -2.0F, 4.0F, 3.0F, 4.0F), ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        root.addChild("sleeve_left", ModelPartBuilder.create().uv(32, 21).cuboid(0.0F, -1.5F, -1.5F, 7.0F, 3.0F, 3.0F), ModelTransform.of(1.0F, 15.0F, 0.0F, 0.0F, 0.3F, 0.75F));
        root.addChild("sleeve_right", ModelPartBuilder.create().uv(32, 21).mirrored().cuboid(-7.0F, -1.5F, -1.5F, 7.0F, 3.0F, 3.0F), ModelTransform.of(-1.0F, 15.0F, 0.0F, 0.0F, 0.3F, -0.55F));
        root.addChild("paper", ModelPartBuilder.create().uv(44, 7).cuboid(-3.0F, -5.0F, 0.0F, 6.0F, 6.0F, 1.0F), ModelTransform.of(-3.0F, 17.0F, -3.0F, -0.3F, 0.5F, -0.35F));
        root.addChild("neck", ModelPartBuilder.create().uv(44, 14).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 5.0F, 2.0F), ModelTransform.of(3.0F, 16.5F, 2.0F, -0.3F, 0.0F, 0.4F));
        return TexturedModelData.of(data, 64, 32);
    }
}
