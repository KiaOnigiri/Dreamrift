package com.windykindy49.dreamrift.deep.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;

/** What is thrown on a chain. Each lies along z with its point to the south, its middle where the eyelet for the chain is. */
public final class ThrownModels {
    public static final EntityModelLayer HOOK = new EntityModelLayer(Dreamrift.id("deep_hook"), "main"), HARPOON = new EntityModelLayer(Dreamrift.id("deep_harpoon"), "main");

    private ThrownModels() {
    }

    /** The hook of the Anchorman: a stem and four claws that bend back. */
    public static final class Hook {
        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData root = data.getRoot();
            root.addChild("stem", ModelPartBuilder.create().uv(0, 0).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 9.0F), ModelTransform.NONE);
            root.addChild("eyelet", ModelPartBuilder.create().uv(12, 17).cuboid(-1.5F, -0.5F, -3.0F, 3.0F, 1.0F, 3.0F), ModelTransform.NONE);
            root.addChild("knuckle", ModelPartBuilder.create().uv(12, 11).cuboid(-1.5F, -1.5F, 7.0F, 3.0F, 3.0F, 3.0F), ModelTransform.NONE);
            ModelPartData claw0 = root.addChild("limb0", ModelPartBuilder.create().uv(22, 0).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F), ModelTransform.of(0.0F, 1.0F, 8.5F, -0.35F, 0.0F, 0.0F));
            claw0.addChild("limb0_tip", ModelPartBuilder.create().uv(0, 11).cuboid(-0.5F, -0.5F, -4.0F, 1.0F, 2.0F, 5.0F), ModelTransform.of(0.0F, 5.0F, 0.0F, -0.45F, 0.0F, 0.0F));
            ModelPartData claw1 = root.addChild("limb1", ModelPartBuilder.create().uv(22, 0).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F), ModelTransform.of(1.0F, 0.0F, 8.5F, -0.35F, 0.0F, -1.5708F));
            claw1.addChild("limb1_tip", ModelPartBuilder.create().uv(0, 11).cuboid(-0.5F, -0.5F, -4.0F, 1.0F, 2.0F, 5.0F), ModelTransform.of(0.0F, 5.0F, 0.0F, -0.45F, 0.0F, 0.0F));
            ModelPartData claw2 = root.addChild("limb2", ModelPartBuilder.create().uv(22, 0).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F), ModelTransform.of(0.0F, -1.0F, 8.5F, -0.35F, 0.0F, 3.1416F));
            claw2.addChild("limb2_tip", ModelPartBuilder.create().uv(0, 11).cuboid(-0.5F, -0.5F, -4.0F, 1.0F, 2.0F, 5.0F), ModelTransform.of(0.0F, 5.0F, 0.0F, -0.45F, 0.0F, 0.0F));
            ModelPartData claw3 = root.addChild("limb3", ModelPartBuilder.create().uv(22, 0).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F), ModelTransform.of(-1.0F, 0.0F, 8.5F, -0.35F, 0.0F, 1.5708F));
            claw3.addChild("limb3_tip", ModelPartBuilder.create().uv(0, 11).cuboid(-0.5F, -0.5F, -4.0F, 1.0F, 2.0F, 5.0F), ModelTransform.of(0.0F, 5.0F, 0.0F, -0.45F, 0.0F, 0.0F));
            return TexturedModelData.of(data, 32, 32);
        }
    }

    /** A harpoon: a shaft of ash, a long head of steel with two barbs, brass where they meet. */
    public static final class Harpoon {
        public static TexturedModelData texturedModelData() {
            ModelData data = new ModelData();
            ModelPartData root = data.getRoot();
            root.addChild("shaft", ModelPartBuilder.create().uv(0, 0).cuboid(-0.5F, -0.5F, -6.0F, 1.0F, 1.0F, 14.0F), ModelTransform.NONE);
            root.addChild("socket", ModelPartBuilder.create().uv(12, 15).cuboid(-1.0F, -1.0F, 6.0F, 2.0F, 2.0F, 3.0F), ModelTransform.NONE);
            root.addChild("neck", ModelPartBuilder.create().uv(22, 15).cuboid(-0.5F, -0.5F, 9.0F, 1.0F, 1.0F, 4.0F, new Dilation(0.04F)), ModelTransform.NONE);
            root.addChild("head", ModelPartBuilder.create().uv(12, 20).cuboid(-1.5F, -0.5F, 12.0F, 3.0F, 1.0F, 3.0F), ModelTransform.NONE);
            root.addChild("point", ModelPartBuilder.create().uv(24, 20).cuboid(-0.5F, -0.5F, 15.0F, 1.0F, 1.0F, 3.0F), ModelTransform.NONE);
            root.addChild("barb_left", ModelPartBuilder.create().uv(0, 15).cuboid(-0.5F, -0.4F, -4.0F, 1.0F, 1.0F, 5.0F), ModelTransform.of(1.4F, 0.0F, 13.0F, 0.0F, 0.42F, 0.0F));
            root.addChild("barb_right", ModelPartBuilder.create().uv(0, 15).mirrored().cuboid(-0.5F, -0.4F, -4.0F, 1.0F, 1.0F, 5.0F), ModelTransform.of(-1.4F, 0.0F, 13.0F, 0.0F, -0.42F, 0.0F));
            root.addChild("eyelet", ModelPartBuilder.create().uv(0, 21).cuboid(-1.0F, -1.0F, -7.0F, 2.0F, 2.0F, 1.0F), ModelTransform.NONE);
            return TexturedModelData.of(data, 32, 32);
        }
    }
}
