package com.windykindy49.dreamrift.guard.night.client;

import com.windykindy49.dreamrift.Dreamrift;
import java.util.Set;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.math.Direction;

/**
 * The spindle that stands guard: a tripod of brass on three bent legs, a bead of coloured glass for a bearing, and in it a spindle of walnut with a flyer over it, like a crown, that turns to whoever it has in mind.
 * One end of the flyer carries the needle, the other a weight. The thread wound on it is not here: how much there is of it changes, and {@link SpindleRenderer} draws it.
 */
final class SpindleModel {
    static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("sentinel_spindle"), "main");
    /** How high over the ground the eye is that the thread runs through, and how far from the middle, in blocks. */
    static final float EYE_HIGH = 15.5F / 16.0F, EYE_OUT = 5.5F / 16.0F;
    /** From where to where on the spindle thread is wound, in units over the ground. */
    static final float COP_FROM = 13.3F, COP_TO = 20.3F;

    final ModelPart stand, bob, bead, tag, whorl, head, needle;
    final ModelPart[] signs = new ModelPart[4];

    SpindleModel(ModelPart root) {
        this.stand = root.getChild("stand");
        this.bob = root.getChild("bob");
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
        ModelPartData stand = root.addChild("stand", ModelPartBuilder.create(), ModelTransform.NONE);
        stand.addChild("hub", ModelPartBuilder.create().uv(20, 16).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 2.0F, 4.0F).uv(0, 16).cuboid(-2.5F, -0.6F, -2.5F, 5.0F, 1.0F, 5.0F), ModelTransform.pivot(0.0F, 14.0F, 0.0F));
        stand.addChild("collar", ModelPartBuilder.create().uv(48, 21).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 1.0F, 4.0F, new Dilation(0.1F)), ModelTransform.pivot(0.0F, 10.6F, 0.0F));
        stand.addChild("rod", ModelPartBuilder.create().uv(58, 6).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new Dilation(0.15F)), ModelTransform.pivot(0.0F, 15.8F, 0.0F));
        stand.addChild("boss", ModelPartBuilder.create().uv(24, 22).cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 2.0F, 3.0F), ModelTransform.pivot(0.0F, 20.0F, 0.0F));
        ModelPartData leg0 = stand.addChild("leg0", ModelPartBuilder.create(), ModelTransform.of(0.0F, 15.05F, 0.0F, 0.0F, 3.1416F, 0.0F));
        ModelPartData leg1 = stand.addChild("leg1", ModelPartBuilder.create(), ModelTransform.of(0.0F, 15.05F, 0.0F, 0.0F, 1.0472F, 0.0F));
        ModelPartData leg2 = stand.addChild("leg2", ModelPartBuilder.create(), ModelTransform.of(0.0F, 15.05F, 0.0F, 0.0F, -1.0472F, 0.0F));
        ModelPartData thigh0 = leg0.addChild("leg0_thigh", ModelPartBuilder.create().uv(52, 14).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F, new Dilation(-0.1F)), ModelTransform.of(0.0F, 0.0F, -1.5F, -0.9F, 0.0F, 0.0F));
        ModelPartData thigh1 = leg1.addChild("leg1_thigh", ModelPartBuilder.create().uv(52, 14).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F, new Dilation(-0.1F)), ModelTransform.of(0.0F, 0.0F, -1.5F, -0.9F, 0.0F, 0.0F));
        ModelPartData thigh2 = leg2.addChild("leg2_thigh", ModelPartBuilder.create().uv(52, 14).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F, new Dilation(-0.1F)), ModelTransform.of(0.0F, 0.0F, -1.5F, -0.9F, 0.0F, 0.0F));
        ModelPartData shin0 = thigh0.addChild("leg0_shin", ModelPartBuilder.create().uv(28, 27).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new Dilation(0.15F)).uv(58, 0).cuboid(-0.5F, 0.5F, -0.5F, 1.0F, 5.0F, 1.0F, new Dilation(0.2F)), ModelTransform.of(0.0F, 4.8F, 0.0F, 0.75F, 0.0F, 0.0F));
        ModelPartData shin1 = thigh1.addChild("leg1_shin", ModelPartBuilder.create().uv(28, 27).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new Dilation(0.15F)).uv(58, 0).cuboid(-0.5F, 0.5F, -0.5F, 1.0F, 5.0F, 1.0F, new Dilation(0.2F)), ModelTransform.of(0.0F, 4.8F, 0.0F, 0.75F, 0.0F, 0.0F));
        ModelPartData shin2 = thigh2.addChild("leg2_shin", ModelPartBuilder.create().uv(28, 27).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new Dilation(0.15F)).uv(58, 0).cuboid(-0.5F, 0.5F, -0.5F, 1.0F, 5.0F, 1.0F, new Dilation(0.2F)), ModelTransform.of(0.0F, 4.8F, 0.0F, 0.75F, 0.0F, 0.0F));
        shin0.addChild("leg0_foot", ModelPartBuilder.create().uv(18, 27).cuboid(-1.0F, -0.8F, -2.0F, 2.0F, 1.0F, 3.0F), ModelTransform.of(0.0F, 5.8F, 0.0F, 0.15F, 0.0F, 0.0F));
        shin1.addChild("leg1_foot", ModelPartBuilder.create().uv(18, 27).cuboid(-1.0F, -0.8F, -2.0F, 2.0F, 1.0F, 3.0F), ModelTransform.of(0.0F, 5.8F, 0.0F, 0.15F, 0.0F, 0.0F));
        shin2.addChild("leg2_foot", ModelPartBuilder.create().uv(18, 27).cuboid(-1.0F, -0.8F, -2.0F, 2.0F, 1.0F, 3.0F), ModelTransform.of(0.0F, 5.8F, 0.0F, 0.15F, 0.0F, 0.0F));
        leg0.addChild("leg0_stay", ModelPartBuilder.create().uv(0, 27).cuboid(-0.5F, -0.5F, -5.5F, 1.0F, 1.0F, 4.0F, new Dilation(-0.1F)), ModelTransform.pivot(0.0F, 4.95F, 0.0F));
        leg1.addChild("leg1_stay", ModelPartBuilder.create().uv(0, 27).cuboid(-0.5F, -0.5F, -5.5F, 1.0F, 1.0F, 4.0F, new Dilation(-0.1F)), ModelTransform.pivot(0.0F, 4.95F, 0.0F));
        leg2.addChild("leg2_stay", ModelPartBuilder.create().uv(0, 27).cuboid(-0.5F, -0.5F, -5.5F, 1.0F, 1.0F, 4.0F, new Dilation(-0.1F)), ModelTransform.pivot(0.0F, 4.95F, 0.0F));
        root.addChild("bob", ModelPartBuilder.create().uv(36, 27).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F, new Dilation(-0.15F)).uv(58, 11).cuboid(-0.5F, 1.7F, -0.5F, 1.0F, 1.0F, 1.0F, new Dilation(-0.1F)), ModelTransform.pivot(0.0F, 21.0F, 0.0F));
        root.addChild("bead", ModelPartBuilder.create().uv(48, 26).cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 2.0F, 3.0F, new Dilation(0.25F)), ModelTransform.pivot(0.0F, 12.4F, 0.0F));
        ModelPartData tag = root.addChild("tag", ModelPartBuilder.create().uv(62, 0).cuboid(-0.5F, 0.0F, -0.01F, 1.0F, 2.0F, 0.0F, Set.of(Direction.NORTH)).cuboid(-0.5F, 0.0F, 0.01F, 1.0F, 2.0F, 0.0F, Set.of(Direction.SOUTH)), ModelTransform.of(0.0F, 14.6F, -3.0F, 0.0F, 0.0F, 0.0F));
        tag.addChild("sign0", ModelPartBuilder.create().uv(46, 0).cuboid(-2.5F, 1.4F, -0.5F, 5.0F, 6.0F, 1.0F, new Dilation(-0.1F)), ModelTransform.NONE);
        tag.addChild("sign1", ModelPartBuilder.create().uv(46, 7).cuboid(-2.5F, 1.4F, -0.5F, 5.0F, 6.0F, 1.0F, new Dilation(-0.1F)), ModelTransform.NONE);
        tag.addChild("sign2", ModelPartBuilder.create().uv(28, 9).cuboid(-2.5F, 1.4F, -0.5F, 5.0F, 6.0F, 1.0F, new Dilation(-0.1F)), ModelTransform.NONE);
        tag.addChild("sign3", ModelPartBuilder.create().uv(40, 14).cuboid(-2.5F, 1.4F, -0.5F, 5.0F, 6.0F, 1.0F, new Dilation(-0.1F)), ModelTransform.NONE);
        // what turns with the thread
        root.addChild("whorl", ModelPartBuilder.create().uv(4, 9).cuboid(-3.0F, 9.6F, -3.0F, 6.0F, 1.0F, 6.0F).uv(0, 22).cuboid(-4.0F, 9.65F, -2.0F, 8.0F, 1.0F, 4.0F, new Dilation(-0.05F))
            .uv(4, 0).cuboid(-2.0F, 9.7F, -4.0F, 4.0F, 1.0F, 8.0F, new Dilation(-0.1F)).uv(0, 0).cuboid(-0.5F, 1.0F, -0.5F, 1.0F, 9.0F, 1.0F, new Dilation(0.1F)).uv(60, 13).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 1.0F, 1.0F, new Dilation(-0.15F)), ModelTransform.NONE);
        // the flyer
        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(18, 31).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F).uv(28, 0).cuboid(-0.5F, -0.5F, -4.0F, 1.0F, 1.0F, 8.0F), ModelTransform.pivot(0.0F, 2.5F, 0.0F));
        head.addChild("shoulder_right", ModelPartBuilder.create().uv(26, 31).cuboid(-0.5F, -0.5F, -2.6F, 1.0F, 1.0F, 3.0F, new Dilation(-0.05F)), ModelTransform.of(0.0F, 0.0F, -3.8F, 0.85F, 0.0F, 0.0F));
        head.addChild("shoulder_left", ModelPartBuilder.create().uv(26, 31).cuboid(-0.5F, -0.5F, -0.4F, 1.0F, 1.0F, 3.0F, new Dilation(-0.05F)), ModelTransform.of(0.0F, 0.0F, 3.8F, -0.85F, 0.0F, 0.0F));
        head.addChild("arm", ModelPartBuilder.create().uv(40, 9).cuboid(-0.5F, 1.4F, -6.0F, 1.0F, 3.0F, 1.0F).uv(34, 31).cuboid(-1.5F, 4.4F, -6.0F, 3.0F, 3.0F, 1.0F, new Dilation(-0.1F)), ModelTransform.NONE);
        head.addChild("back", ModelPartBuilder.create().uv(0, 10).cuboid(-0.5F, 1.4F, 5.0F, 1.0F, 3.0F, 1.0F).uv(10, 27).cuboid(-1.0F, 4.4F, 4.5F, 2.0F, 3.0F, 2.0F, new Dilation(0.1F)), ModelTransform.NONE);
        head.addChild("needle", ModelPartBuilder.create().uv(36, 21).cuboid(-0.5F, -0.5F, -5.0F, 1.0F, 1.0F, 5.0F, new Dilation(-0.1F)).uv(42, 31).cuboid(-0.5F, -0.5F, -7.8F, 1.0F, 1.0F, 3.0F, new Dilation(-0.25F))
            .uv(50, 31).cuboid(-1.0F, -0.5F, 0.0F, 2.0F, 1.0F, 2.0F, new Dilation(-0.15F)), ModelTransform.of(0.0F, 5.9F, -5.5F, 1.5708F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 64, 64);
    }
}
