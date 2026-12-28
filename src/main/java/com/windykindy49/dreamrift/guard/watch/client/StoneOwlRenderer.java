package com.windykindy49.dreamrift.guard.watch.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.guard.watch.StoneOwlBlock;
import com.windykindy49.dreamrift.guard.watch.StoneOwlBlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.RotationPropertyHelper;

/** The stone owl, in its place and in a pocket. */
public class StoneOwlRenderer implements BlockEntityRenderer<StoneOwlBlockEntity> {
    private static final Identifier STONE = Dreamrift.id("textures/entity/stone_owl.png"), GLASS = Dreamrift.id("textures/entity/stone_owl_eyes.png");
    private static StoneOwlModel carried;
    private final StoneOwlModel model;

    public StoneOwlRenderer(BlockEntityRendererFactory.Context c) {
        this.model = new StoneOwlModel(c.getLayerModelPart(StoneOwlModel.LAYER));
    }

    @Override
    public void render(StoneOwlBlockEntity owl, float delta, MatrixStack matrices, VertexConsumerProvider to, int light, int overlay) {
        BlockState state = owl.getCachedState();
        float low = owl.getWorld() == null ? 0.0F : Math.max(0, StoneOwlBlock.seat(owl.getWorld(), owl.getPos())) / 16.0F;
        this.model.lens(owl.lens()).pose(owl.yaw(delta), owl.pitch(delta), owl.roll(delta), owl.ears(delta), owl.wings(delta), owl.lid());
        matrices.push();
        matrices.translate(0.5F, -low, 0.5F);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - RotationPropertyHelper.toDegrees(state.get(StoneOwlBlock.ROTATION))));
        draw(this.model, matrices, to, light, overlay, owl.glow(delta));
        matrices.pop();
    }

    private static void draw(StoneOwlModel model, MatrixStack matrices, VertexConsumerProvider to, int light, int overlay, float glow) {
        matrices.translate(0.0F, 1.5F, 0.0F);
        matrices.scale(-1.0F, -1.0F, 1.0F);
        model.render(matrices, to.getBuffer(RenderLayer.getEntityCutoutNoCull(STONE)), light, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
        if (glow > 0.02F) {
            model.render(matrices, Alight.upright(to.getBuffer(RenderLayer.getEntityTranslucentEmissive(GLASS)), matrices), LightmapTextureManager.MAX_LIGHT_COORDINATE, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, glow);
        }
    }

    @Override
    public int getRenderDistance() {
        return 96;
    }

    /** One in a hand, in a frame, on a shelf: awake, with its head a little to one side. */
    static void item(ItemStack stack, ModelTransformationMode mode, MatrixStack matrices, VertexConsumerProvider to, int light, int overlay) {
        if (carried == null) {
            carried = new StoneOwlModel(MinecraftClient.getInstance().getEntityModelLoader().getModelPart(StoneOwlModel.LAYER));
        }
        carried.lens(StoneOwlBlockEntity.lens(stack)).pose(mode == ModelTransformationMode.GUI ? 14.0F : 0.0F, 0.0F, mode == ModelTransformationMode.GUI ? 6.0F : 0.0F, StoneOwlBlockEntity.kept(stack) ? 1.0F : 0.45F, 0.0F, 0);
        matrices.push();
        matrices.translate(0.5F, 0.0F, 0.5F);
        draw(carried, matrices, to, light, overlay, 0.6F);
        matrices.pop();
    }

    static void forget() {
        carried = null;
    }
}
