package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.block.DeepBlocks;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** Photographs out in the world: in the hand and in the pockets, in a frame, in the tray of the table. */
final class PhotoRenderers {
    private static final Identifier PAPER = DeepClient.picture("item/deep_photo_paper");

    private PhotoRenderers() {
    }

    static void init() {
        PhotoLab.init();
        BuiltinItemRendererRegistry.INSTANCE.register(DeepThings.PHOTO, PhotoRenderers::item);
    }

    /** A card with a white rim: sixteen by fourteen, the picture twelve by nine of it. */
    private static void item(ItemStack stack, ModelTransformationMode mode, MatrixStack matrices, VertexConsumerProvider to, int light, int overlay) {
        matrices.push();
        card(matrices, to.getBuffer(RenderLayer.getEntityCutoutNoCull(PAPER)), light);
        // it looks to the south, as flat things do
        matrices.translate(0.5F, 0.0F, 0.5F);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
        matrices.translate(-0.5F, 0.0F, -0.5F);
        float px = 1.0F / 16.0F;
        PhotoLab.lay(matrices, to, stack, light, 2.0F * px, 4.5F * px, 14.0F * px, 13.5F * px, 7.44F * px);
        matrices.pop();
    }

    private static void card(MatrixStack matrices, VertexConsumer v, int light) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f n = matrices.peek().getNormalMatrix();
        float px = 1.0F / 16.0F, x0 = px, x1 = 15 * px, y0 = 2 * px, y1 = 14.5F * px, front = 8.5F * px, back = 7.9F * px;
        // front to +z, back to -z
        side(v, m, n, x0, y1, x0, y0, x1, y0, x1, y1, front, 0.0F, 0.0F, 14.0F / 32.0F, 12.5F / 32.0F, 1.0F, light);
        side(v, m, n, x1, y1, x1, y0, x0, y0, x0, y1, back, 0.0F, 16.0F / 32.0F, 14.0F / 32.0F, 28.5F / 32.0F, -1.0F, light);
    }

    private static void side(VertexConsumer v, Matrix4f m, Matrix3f n, float ax, float ay, float bx, float by, float cx, float cy, float dx, float dy, float z, float u0, float v0, float u1, float v1, float nz, int light) {
        v.vertex(m, ax, ay, z).color(255, 255, 255, 255).texture(u0, v0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, 0.0F, 0.0F, nz).next();
        v.vertex(m, bx, by, z).color(255, 255, 255, 255).texture(u0, v1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, 0.0F, 0.0F, nz).next();
        v.vertex(m, cx, cy, z).color(255, 255, 255, 255).texture(u1, v1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, 0.0F, 0.0F, nz).next();
        v.vertex(m, dx, dy, z).color(255, 255, 255, 255).texture(u1, v0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, 0.0F, 0.0F, nz).next();
    }

    /** What lies in the frame on a wall and in the tray on the table. */
    static final class Held implements BlockEntityRenderer<DeepBlocks.Holder> {
        Held(BlockEntityRendererFactory.Context context) {
        }

        @Override
        public void render(DeepBlocks.Holder holder, float delta, MatrixStack matrices, VertexConsumerProvider to, int light, int overlay) {
            if (holder.photo.isEmpty() || holder.getWorld() == null) {
                return;
            }
            BlockState state = holder.getCachedState();
            Direction faces = state.get(Properties.HORIZONTAL_FACING);
            float px = 1.0F / 16.0F;
            matrices.push();
            matrices.translate(0.5F, 0.0F, 0.5F);
            // the model stands as it does when it looks north
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - faces.asRotation()));
            matrices.translate(-0.5F, 0.0F, -0.5F);
            if (state.isOf(DeepThings.FRAME)) {
                BlockPos front = holder.getPos();
                PhotoLab.lay(matrices, to, holder.photo, WorldRenderer.getLightmapCoordinates(holder.getWorld(), front), 2.0F * px, 3.5F * px, 14.0F * px, 12.5F * px, 15.26F * px);
            } else {
                matrices.translate(5.5F * px, 13.05F * px, 9.0F * px);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90.0F));
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
                PhotoLab.lay(matrices, to, holder.photo, light, -4.0F * px, -3.0F * px, 4.0F * px, 3.0F * px, 0.0F);
            }
            matrices.pop();
        }

        @Override
        public int getRenderDistance() {
            return 48;
        }
    }
}
