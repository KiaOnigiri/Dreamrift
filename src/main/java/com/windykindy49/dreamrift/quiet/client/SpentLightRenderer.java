package com.windykindy49.dreamrift.quiet.client;

import com.windykindy49.dreamrift.quiet.block.SpentLightBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;

/** A light that has been blown out: the same thing, and dark. A torch has a black head, a pumpkin is only a pumpkin, and of a lantern there is left what there is of a lantern by night. */
final class SpentLightRenderer implements BlockEntityRenderer<SpentLightBlock.Was> {
    private final BlockRenderManager blocks;

    SpentLightRenderer(BlockEntityRendererFactory.Context context) {
        this.blocks = context.getRenderManager();
    }

    @Override
    public void render(SpentLightBlock.Was w, float delta, MatrixStack matrices, VertexConsumerProvider consumers, int light, int overlay) {
        if (w.was == null) {
            return;
        }
        BlockState as = SpentLightBlock.of(w.was);
        float left = 1.0F;
        if (as.get(SpentLightBlock.LOOKS) == SpentLightBlock.Looks.AS_IT_WAS) {
            as = w.was;
            left = 0.42F;
        }
        if (w.was.isOf(Blocks.JACK_O_LANTERN)) {
            as = Blocks.CARVED_PUMPKIN.getDefaultState().with(HorizontalFacingBlock.FACING, w.was.get(HorizontalFacingBlock.FACING));
            left = 1.0F;
        }
        VertexConsumer v = consumers.getBuffer(RenderLayers.getEntityBlockLayer(as, false));
        this.blocks.getModelRenderer().render(matrices.peek(), left < 1.0F ? new Dim(v, left) : v, as, this.blocks.getModel(as), 1.0F, 1.0F, 1.0F, light, overlay);
    }

    /** Everything that is drawn through it is so much darker. */
    private static final class Dim implements VertexConsumer {
        private final VertexConsumer to;
        private final float left;

        Dim(VertexConsumer to, float left) {
            this.to = to;
            this.left = left;
        }

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            this.to.vertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer color(int r, int g, int b, int a) {
            this.to.color((int)(r * this.left), (int)(g * this.left), (int)(b * this.left * 1.12F), a);
            return this;
        }

        @Override
        public VertexConsumer texture(float u, float v) {
            this.to.texture(u, v);
            return this;
        }

        @Override
        public VertexConsumer overlay(int u, int v) {
            this.to.overlay(u, v);
            return this;
        }

        @Override
        public VertexConsumer light(int u, int v) {
            this.to.light(u, v);
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            this.to.normal(x, y, z);
            return this;
        }

        @Override
        public void next() {
            this.to.next();
        }

        @Override
        public void fixedColor(int r, int g, int b, int a) {
            this.to.fixedColor(r, g, b, a);
        }

        @Override
        public void unfixColor() {
            this.to.unfixColor();
        }
    }
}
