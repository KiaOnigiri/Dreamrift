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

/** A door out of some corridor, as large as doors are: two posts, what lies on them, and the leaf, which leaves a gap for the light. Its front looks towards lesser z, its hinges are at lesser x. */
public class NowhereDoorModel {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("nowhere_door"), "main");
    /** The opening in the frame, in sixteenths of a block: half its width, its height, and the gap under the leaf. */
    static final int HALF = 7, HIGH = 31, GAP = 1;
    private final ModelPart frame, hinge, leaf;

    public NowhereDoorModel(ModelPart root) {
        this.frame = root.getChild("frame");
        this.hinge = root.getChild("hinge");
        this.leaf = this.hinge.getChild("leaf");
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("frame", ModelPartBuilder.create().uv(32, 0).cuboid(-8.0F, -8.0F, -2.0F, 1.0F, 32.0F, 4.0F).uv(42, 0).cuboid(7.0F, -8.0F, -2.0F, 1.0F, 32.0F, 4.0F)
            .uv(0, 36).cuboid(-7.0F, -8.0F, -2.0F, 14.0F, 1.0F, 4.0F), ModelTransform.NONE);
        root.addChild("hinge", ModelPartBuilder.create(), ModelTransform.pivot(-7.0F, 0.0F, 0.0F)).addChild("leaf", ModelPartBuilder.create().uv(0, 0).cuboid(0.0F, -7.0F, -1.0F, 14.0F, 30.0F, 2.0F), ModelTransform.NONE);
        return TexturedModelData.of(data, 64, 64);
    }

    /** open: how far the leaf has swung, 0 to 1, and to which side, 1 for the front and -1 for the back; shakes: by how many degrees it trembles in its frame. */
    public void pose(float open, int side, float shakes) {
        this.hinge.pivotZ = -side;
        this.leaf.pivotZ = side;
        this.hinge.yaw = (open * 90.0F * side + shakes) * MathHelper.RADIANS_PER_DEGREE;
    }

    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay) {
        this.frame.render(matrices, vertices, light, overlay);
        this.hinge.render(matrices, vertices, light, overlay);
    }
}
