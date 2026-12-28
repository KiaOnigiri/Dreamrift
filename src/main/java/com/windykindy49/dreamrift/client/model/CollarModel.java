package com.windykindy49.dreamrift.client.model;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** The collar of a companion: a band of onirite light with a bead of gold on either side, cut to the neck of each kind. */
public class CollarModel {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("companion_collar"), "main");
    private static final Identifier TEXTURE = Dreamrift.id("textures/entity/companion_collar.png");
    public final ModelPart firefly, calf, sheep, shorn, nightmareling;

    public CollarModel(ModelPart part) {
        this.firefly = part.getChild("firefly");
        this.calf = part.getChild("calf");
        this.sheep = part.getChild("sheep");
        this.shorn = part.getChild("shorn");
        this.nightmareling = part.getChild("nightmareling");
    }

    public static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        // each where it lies on the part that wears it; that of a sheep in its cloud goes round the cloud
        root.addChild("firefly", ModelPartBuilder.create().uv(0, 0).cuboid(-2.0F, -2.0F, -1.0F, 4.0F, 4.0F, 1.0F), ModelTransform.NONE);
        root.addChild("nightmareling", ModelPartBuilder.create().uv(10, 0).cuboid(-3.0F, -2.5F, -3.0F, 6.0F, 5.0F, 1.0F), ModelTransform.NONE);
        root.addChild("shorn", ModelPartBuilder.create().uv(24, 0).cuboid(-3.5F, -8.5F, -4.0F, 7.0F, 6.0F, 1.0F), ModelTransform.NONE);
        root.addChild("calf", ModelPartBuilder.create().uv(40, 0).cuboid(-4.5F, -3.5F, -4.0F, 9.0F, 6.0F, 1.0F), ModelTransform.NONE);
        root.addChild("sheep", ModelPartBuilder.create().uv(0, 7).cuboid(-5.5F, -12.0F, -5.0F, 11.0F, 9.0F, 1.0F), ModelTransform.NONE);
        return TexturedModelData.of(data, 64, 32);
    }

    /** Draws one of them where the stack stands. It shines by itself. */
    public static void draw(ModelPart collar, MatrixStack matrices, VertexConsumerProvider consumers) {
        collar.render(matrices, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE)), 0xF000F0, OverlayTexture.DEFAULT_UV);
    }
}
