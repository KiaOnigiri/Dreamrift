package com.windykindy49.dreamrift.guard.strange.client;

import com.windykindy49.dreamrift.Dreamrift;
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

/** A door out of some corridor: its frame, two panels to the leaf, a knob on either side, and between the floor and the leaf a gap for the light. Its front looks towards lesser z, its hinges are at lesser x. */
public class NowhereDoorModel {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("nowhere_door"), "main");
    /** The opening in the frame, in blocks from the middle of the floor: half its width, where it begins, and how high it is. */
    static final float HALF = 6.0F / 16.0F, SILL = 0.5F / 16.0F, HIGH = 30.0F / 16.0F;
    private final ModelPart frame, leaf;

    public NowhereDoorModel(ModelPart root) {
        this.frame = root.getChild("frame");
        this.leaf = root.getChild("leaf");
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("frame", ModelPartBuilder.create().uv(0, 0).cuboid(-8.0F, -8.0F, -2.0F, 2.0F, 32.0F, 4.0F).uv(12, 0).mirrored().cuboid(6.0F, -8.0F, -2.0F, 2.0F, 32.0F, 4.0F).uv(66, 19).cuboid(-6.0F, -8.0F, -2.0F, 12.0F, 2.0F, 4.0F)
            .uv(76, 12).cuboid(-8.0F, -8.0F, -3.0F, 16.0F, 1.0F, 6.0F).uv(52, 25).cuboid(-6.0F, 23.5F, -2.2F, 12.0F, 1.0F, 4.0F).uv(100, 0).cuboid(-8.0F, 20.0F, -2.6F, 2.0F, 4.0F, 5.0F).uv(114, 0).mirrored().cuboid(6.0F, 20.0F, -2.6F, 2.0F, 4.0F, 5.0F), ModelTransform.NONE);
        root.addChild("leaf", ModelPartBuilder.create().uv(24, 0).cuboid(0.0F, -6.0F, -1.0F, 12.0F, 28.0F, 2.0F).uv(52, 0).cuboid(1.5F, -4.5F, -1.4F, 9.0F, 13.0F, 3.0F).uv(76, 0).cuboid(1.5F, 11.0F, -1.4F, 9.0F, 9.0F, 3.0F)
            .uv(52, 16).cuboid(9.7F, 9.0F, -2.5F, 2.0F, 2.0F, 5.0F), ModelTransform.pivot(-6.0F, 0.0F, 0.0F));
        return TexturedModelData.of(data, 128, 64);
    }

    /** open: how far the leaf has swung, 0 to 1; shakes: by how many degrees it trembles in its frame. */
    public void pose(float open, float shakes) {
        this.leaf.yaw = (open * 104.0F + shakes) * MathHelper.RADIANS_PER_DEGREE;
    }

    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay) {
        this.frame.render(matrices, vertices, light, overlay);
        this.leaf.render(matrices, vertices, light, overlay);
    }
}
