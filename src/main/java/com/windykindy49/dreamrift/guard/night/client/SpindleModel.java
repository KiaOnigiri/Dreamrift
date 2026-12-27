package com.windykindy49.dreamrift.guard.night.client;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;

/**
 * The spindle that stands guard: a stool of copper, a bead of coloured glass for a bearing, and in it a spindle of wood with a flyer of gold over it that turns to whoever it has in mind. One end of the flyer carries
 * the needle, the other a weight. Every box of it is so many whole units wide, high and deep. The thread wound on it is not here: how much there is of it changes, and {@link SpindleRenderer} draws it.
 */
final class SpindleModel {
    static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("sentinel_spindle"), "main");
    /** How high over the ground the eye is that the thread runs through, and how far from the middle, in blocks. */
    static final float EYE_HIGH = 15.5F / 16.0F, EYE_OUT = 5.5F / 16.0F;
    /** From what height on thread is wound on the spindle, and over how many units. */
    static final int COP_FROM = 12, COP_TALL = 7;

    final ModelPart stand, bead, tag, whorl, head, needle;
    final ModelPart[] signs = new ModelPart[4];

    SpindleModel(ModelPart root) {
        this.stand = root.getChild("stand");
        this.bead = root.getChild("bead");
        this.tag = root.getChild("tag");
        for (int i = 0; i < 4; i++) {
            this.signs[i] = this.tag.getChild("sign" + i);
        }
        this.whorl = root.getChild("whorl");
        this.head = root.getChild("head");
        this.needle = this.head.getChild("needle");
    }

    static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("stand", ModelPartBuilder.create().uv(0, 0).cuboid(-5.0F, 18.0F, -5.0F, 2.0F, 6.0F, 2.0F).cuboid(3.0F, 18.0F, -5.0F, 2.0F, 6.0F, 2.0F).cuboid(-5.0F, 18.0F, 3.0F, 2.0F, 6.0F, 2.0F).cuboid(3.0F, 18.0F, 3.0F, 2.0F, 6.0F, 2.0F)
            .uv(0, 8).cuboid(-5.0F, 16.0F, -5.0F, 10.0F, 2.0F, 10.0F), ModelTransform.NONE);
        root.addChild("bead", ModelPartBuilder.create().uv(8, 0).cuboid(-2.0F, 13.0F, -2.0F, 4.0F, 3.0F, 4.0F), ModelTransform.NONE);
        // what turns with the thread
        root.addChild("whorl", ModelPartBuilder.create().uv(0, 20).cuboid(-4.0F, 12.0F, -4.0F, 8.0F, 1.0F, 8.0F).uv(56, 0).cuboid(-1.0F, 3.0F, -1.0F, 2.0F, 9.0F, 2.0F), ModelTransform.NONE);
        // the flyer: a bar over the spindle, an arm at each end of it; at the one a plate with an eye for the thread, at the other a weight
        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(36, 8).cuboid(-1.0F, 2.0F, -6.0F, 2.0F, 1.0F, 12.0F).uv(32, 0).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F).uv(40, 0).cuboid(-1.0F, 3.0F, -6.0F, 2.0F, 4.0F, 1.0F)
            .cuboid(-1.0F, 3.0F, 5.0F, 2.0F, 4.0F, 1.0F).uv(46, 0).cuboid(-2.0F, 7.0F, -6.0F, 4.0F, 3.0F, 1.0F).uv(32, 21).cuboid(-2.0F, 7.0F, 4.0F, 4.0F, 3.0F, 2.0F), ModelTransform.NONE);
        head.addChild("needle", ModelPartBuilder.create().uv(0, 29).cuboid(-0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 8.0F).uv(44, 21).cuboid(-1.5F, -0.5F, -1.0F, 3.0F, 1.0F, 3.0F), ModelTransform.of(0.0F, 8.5F, -5.5F, 1.5708F, 0.0F, 0.0F));
        ModelPartData tag = root.addChild("tag", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 17.0F, -5.5F));
        for (int i = 0; i < 4; i++) {
            tag.addChild("sign" + i, ModelPartBuilder.create().uv(i * 14, 40).cuboid(-3.0F, 0.0F, -0.5F, 6.0F, 6.0F, 1.0F), ModelTransform.NONE);
        }
        return TexturedModelData.of(data, 64, 64);
    }
}
