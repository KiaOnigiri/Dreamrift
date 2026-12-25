package com.windykindy49.dreamrift.deep.client.model;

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
import net.minecraft.util.Identifier;

/** The seat of a swing: a board, worn pale in the middle, and the two irons its chains are made fast to. */
public class SwingModel {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("deep_swing"), "main");
    public static final Identifier SKIN = Dreamrift.id("textures/entity/deep/swing.png");
    private final ModelPart root;

    public SwingModel(ModelPart part) {
        this.root = part;
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("board", ModelPartBuilder.create().uv(0, 0).cuboid(-10.0F, 0.0F, -3.5F, 20.0F, 1.0F, 7.0F), ModelTransform.NONE);
        root.addChild("iron_left", ModelPartBuilder.create().uv(54, 0).cuboid(7.5F, -1.0F, -1.0F, 1.6F, 1.0F, 2.0F), ModelTransform.NONE);
        root.addChild("iron_right", ModelPartBuilder.create().uv(54, 0).cuboid(-9.1F, -1.0F, -1.0F, 1.6F, 1.0F, 2.0F), ModelTransform.NONE);
        return TexturedModelData.of(data, 64, 16);
    }

    public void render(MatrixStack matrices, VertexConsumer buf, int light, int overlay) {
        this.root.render(matrices, buf, light, overlay);
    }
}
