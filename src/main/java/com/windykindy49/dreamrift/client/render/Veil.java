package com.windykindy49.dreamrift.client.render;

import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

/**
 * How a thing that is half gone is drawn. Its form is laid down first, unseen, in depth alone; then it is drawn as it is, and of all the boxes it is made of only
 * the outermost are left to be seen through: a figure of smoke, and not a glass case with bones in it.
 */
public abstract class Veil extends RenderLayer {
    private static final Function<Identifier, RenderLayer> FORM = Util.memoize(texture -> RenderLayer.of("dreamrift_form", VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL,
        VertexFormat.DrawMode.QUADS, 1536, false, false, RenderLayer.MultiPhaseParameters.builder().program(ENTITY_CUTOUT_NONULL_PROGRAM).texture(new Texture(texture, false, false))
            .transparency(NO_TRANSPARENCY).cull(DISABLE_CULLING).lightmap(ENABLE_LIGHTMAP).overlay(ENABLE_OVERLAY_COLOR).writeMaskState(DEPTH_MASK).build(false)));
    private static final VertexConsumer NOTHING = new Nothing();

    private Veil(String name, VertexFormat format, VertexFormat.DrawMode mode, int size, boolean crumbling, boolean translucent, Runnable begin, Runnable end) {
        super(name, format, mode, size, crumbling, translucent, begin, end);
    }

    /** Draws the thing twice by what is given: once its form alone, then the thing. skin: the texture its body is drawn with. */
    public static void draw(Identifier skin, VertexConsumerProvider consumers, Consumer<VertexConsumerProvider> thing) {
        RenderLayer body = RenderLayer.getEntityTranslucent(skin);
        thing.accept(layer -> layer == body ? consumers.getBuffer(FORM.apply(skin)) : NOTHING);
        thing.accept(consumers);
    }

    private static final class Nothing implements VertexConsumer {
        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            return this;
        }

        @Override
        public VertexConsumer texture(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer overlay(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer light(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            return this;
        }

        @Override
        public void next() {
        }

        @Override
        public void fixedColor(int red, int green, int blue, int alpha) {
        }

        @Override
        public void unfixColor() {
        }
    }
}
