package com.windykindy49.dreamrift.client.render;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.station.StationBlock;
import com.windykindy49.dreamrift.station.StationBlockEntity;
import com.windykindy49.dreamrift.station.StationKind;
import net.fabricmc.fabric.api.client.model.loading.v1.FabricBakedModelManager;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/**
 * What moves in a station while it works. The block itself stands still, as blocks do; the wheel that goes round and the treadle that drives it, the shuttle
 * of the loom that flies from side to side and the batten that beats after it are models of their own, drawn here in their places.
 */
public final class StationRenderers {
    private static final Identifier WHEEL = Dreamrift.id("block/spinning_wheel_wheel"), WHEEL_TREADLE = Dreamrift.id("block/spinning_wheel_treadle"),
        BATTEN = Dreamrift.id("block/dream_loom_batten"), SHUTTLE = Dreamrift.id("block/dream_loom_shuttle"), LOOM_TREADLE = Dreamrift.id("block/dream_loom_treadle");
    /** The slope the threads of the loom are stretched on. */
    private static final float DOWN = MathHelper.sin(0.3926991F), FORTH = MathHelper.cos(0.3926991F);

    private StationRenderers() {
    }

    public static void register() {
        ModelLoadingPlugin.register(context -> context.addModels(WHEEL, WHEEL_TREADLE, BATTEN, SHUTTLE, LOOM_TREADLE));
    }

    public static class Moving implements BlockEntityRenderer<StationBlockEntity> {
        public Moving(BlockEntityRendererFactory.Context context) {
        }

        @Override
        public void render(StationBlockEntity entity, float tickDelta, MatrixStack matrices, VertexConsumerProvider consumers, int light, int overlay) {
            BlockState state = entity.getCachedState();
            if (entity.getWorld() == null || !(state.getBlock() instanceof StationBlock station) || !state.get(StationBlock.WORKING)
                || station.kind != StationKind.SPINNING_WHEEL && station.kind != StationKind.LOOM) {
                return;
            }
            // (a little apart for every block, so that two side by side do not go in step)
            float t = Math.floorMod(entity.getWorld().getTime(), 72000L) + tickDelta + (entity.getPos().asLong() & 63L) * 7.0F;
            matrices.push();
            matrices.translate(0.5F, 0.0F, 0.5F);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - state.get(StationBlock.FACING).asRotation()));
            matrices.translate(-0.5F, 0.0F, -0.5F);
            if (station.kind == StationKind.SPINNING_WHEEL) {
                // one press of the foot for every turn of the wheel
                float turn = t * 15.0F;
                matrices.push();
                rock(matrices, 1.0F, 6.5F, MathHelper.sin(turn * 0.017453292F) * 7.0F);
                part(state, WHEEL_TREADLE, matrices, consumers, light);
                matrices.pop();
                matrices.push();
                matrices.translate(10.0F / 16.0F, 10.0F / 16.0F, 0.5F);
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-turn));
                matrices.translate(-10.0F / 16.0F, -10.0F / 16.0F, -0.5F);
                part(state, WHEEL, matrices, consumers, light);
                matrices.pop();
            } else {
                // a pass: the shuttle flies across, and when it lies still the batten beats the thread home
                float pass = t / 16.0F, k = pass - MathHelper.floor(pass);
                boolean back = (MathHelper.floor(pass) & 1) == 1;
                float fly = MathHelper.clamp(k / 0.45F, 0.0F, 1.0F);
                fly = fly * fly * (3.0F - 2.0F * fly);
                float beat = k < 0.55F ? 0.0F : MathHelper.sin((k - 0.55F) / 0.45F * 3.1415927F);
                matrices.push();
                matrices.translate((back ? fly - 1.0F : -fly) * 5.6F / 16.0F, 0.0F, 0.0F);
                part(state, SHUTTLE, matrices, consumers, light);
                matrices.pop();
                matrices.push();
                matrices.translate(0.0F, -beat * DOWN * 0.8F / 16.0F, -beat * FORTH * 0.8F / 16.0F);
                part(state, BATTEN, matrices, consumers, light);
                matrices.pop();
                for (int i = 0; i < 2; i++) {
                    // one foot goes down as the other comes up, once in a pass
                    matrices.push();
                    matrices.translate(i * 5.0F / 16.0F, 0.0F, 0.0F);
                    rock(matrices, 2.0F, 9.0F, -4.0F - (i == 0 ? 1.0F : -1.0F) * MathHelper.cos(pass * 3.1415927F) * 4.0F);
                    part(state, LOOM_TREADLE, matrices, consumers, light);
                    matrices.pop();
                }
            }
            matrices.pop();
        }

        /** Tilts what is drawn next about a line across the block, at the height and the depth given in sixteenths: its front goes up with the degrees. */
        private static void rock(MatrixStack matrices, float y, float z, float degrees) {
            matrices.translate(0.0F, y / 16.0F, z / 16.0F);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(degrees));
            matrices.translate(0.0F, -y / 16.0F, -z / 16.0F);
        }

        private static void part(BlockState state, Identifier id, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
            MinecraftClient client = MinecraftClient.getInstance();
            BakedModel model = ((FabricBakedModelManager)client.getBakedModelManager()).getModel(id);
            if (model != null) {
                client.getBlockRenderManager().getModelRenderer().render(matrices.peek(), consumers.getBuffer(RenderLayers.getEntityBlockLayer(state, false)), state, model, 1.0F, 1.0F, 1.0F, light,
                    OverlayTexture.DEFAULT_UV);
            }
        }
    }
}
