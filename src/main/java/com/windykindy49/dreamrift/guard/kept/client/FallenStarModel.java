package com.windykindy49.dreamrift.guard.kept.client;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;

/** A star: a lump with six arms that grow thinner and lighter outwards. It loses its points first, and then the arms. */
final class FallenStarModel {
    static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("fallen_star"), "main"), TRAIL = new EntityModelLayer(Dreamrift.id("fallen_star"), "trail");
    /** Which of its arms is there the longest, and which goes next: the one that points up is the last of all. */
    private static final int[] LASTS = {0, 3, 5, 2, 4, 1};
    final ModelPart core;
    private final ModelPart[] arms = new ModelPart[6], tips = new ModelPart[6];

    FallenStarModel(ModelPart root) {
        this.core = root.getChild("core");
        for (int i = 0; i < 6; i++) {
            this.arms[i] = this.core.getChild("arm" + i);
            this.tips[i] = this.arms[i].getChild("tip" + i);
        }
    }

    static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData core = root.addChild("core", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), ModelTransform.NONE);
        // six arms, each of two steps: with every piece that is taken one of the twelve is gone
        ModelPartData arm0 = core.addChild("arm0", ModelPartBuilder.create().uv(32, 0).cuboid(-2.0F, -4.0F, -2.0F, 4.0F, 4.0F, 4.0F), ModelTransform.pivot(0.0F, -4.0F, 0.0F));
        arm0.addChild("tip0", ModelPartBuilder.create().uv(48, 0).cuboid(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.pivot(0.0F, -4.0F, 0.0F));
        ModelPartData arm1 = core.addChild("arm1", ModelPartBuilder.create().uv(32, 0).cuboid(-2.0F, -4.0F, -2.0F, 4.0F, 4.0F, 4.0F), ModelTransform.of(0.0F, 4.0F, 0.0F, 3.1416F, 0.0F, 0.0F));
        arm1.addChild("tip1", ModelPartBuilder.create().uv(48, 0).cuboid(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.pivot(0.0F, -4.0F, 0.0F));
        ModelPartData arm2 = core.addChild("arm2", ModelPartBuilder.create().uv(32, 0).cuboid(-2.0F, -4.0F, -2.0F, 4.0F, 4.0F, 4.0F), ModelTransform.of(0.0F, 0.0F, -4.0F, 1.5708F, 0.0F, 0.0F));
        arm2.addChild("tip2", ModelPartBuilder.create().uv(48, 0).cuboid(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.pivot(0.0F, -4.0F, 0.0F));
        ModelPartData arm3 = core.addChild("arm3", ModelPartBuilder.create().uv(32, 0).cuboid(-2.0F, -4.0F, -2.0F, 4.0F, 4.0F, 4.0F), ModelTransform.of(0.0F, 0.0F, 4.0F, -1.5708F, 0.0F, 0.0F));
        arm3.addChild("tip3", ModelPartBuilder.create().uv(48, 0).cuboid(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.pivot(0.0F, -4.0F, 0.0F));
        ModelPartData arm4 = core.addChild("arm4", ModelPartBuilder.create().uv(32, 0).cuboid(-2.0F, -4.0F, -2.0F, 4.0F, 4.0F, 4.0F), ModelTransform.of(-4.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.5708F));
        arm4.addChild("tip4", ModelPartBuilder.create().uv(48, 0).cuboid(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.pivot(0.0F, -4.0F, 0.0F));
        ModelPartData arm5 = core.addChild("arm5", ModelPartBuilder.create().uv(32, 0).cuboid(-2.0F, -4.0F, -2.0F, 4.0F, 4.0F, 4.0F), ModelTransform.of(4.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.5708F));
        arm5.addChild("tip5", ModelPartBuilder.create().uv(48, 0).cuboid(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F), ModelTransform.pivot(0.0F, -4.0F, 0.0F));
        return TexturedModelData.of(data, 64, 32);
    }

    /** One lump of light out of those it leaves behind as it falls. */
    static TexturedModelData trail() {
        ModelData data = new ModelData();
        data.getRoot().addChild("lump", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), ModelTransform.NONE);
        return TexturedModelData.of(data, 32, 16);
    }

    /** So many of its twelve parts are left. */
    void has(int parts) {
        for (int i = 0; i < 6; i++) {
            this.tips[LASTS[i]].visible = parts > 6 + i;
            this.arms[LASTS[i]].visible = parts > i;
        }
    }
}
