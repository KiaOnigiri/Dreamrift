package com.windykindy49.dreamrift.guard.strange.client;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.util.Identifier;

/** Whatever is drawn into it keeps its outline and loses everything else: it is of one colour, skin and clothes and what is held alike. */
final class Blackened implements VertexConsumerProvider {
    private static final Pattern PICTURE = Pattern.compile("texture\\[Optional\\[([a-z0-9_.-]+:[a-z0-9/._-]+)\\]");
    private static final Map<RenderLayer, RenderLayer> THROUGH = new IdentityHashMap<>();
    private final VertexConsumerProvider to;
    private final int r, g, b, a, light;

    /** {@code light} is how brightly it is lit, or -1 for as brightly as it is there. */
    Blackened(VertexConsumerProvider to, float r, float g, float b, float a, int light) {
        this.to = to;
        this.r = part(r);
        this.g = part(g);
        this.b = part(b);
        this.a = part(a);
        this.light = light;
    }

    private static int part(float x) {
        return Math.max(0, Math.min(255, Math.round(x * 255.0F)));
    }

    /** The layer with the same picture that lets through what is behind it; null for the shimmer of what is enchanted, which has no outline of its own. */
    private static RenderLayer through(RenderLayer layer) {
        if (THROUGH.size() > 300) {
            THROUGH.clear();
        }
        return THROUGH.computeIfAbsent(layer, l -> {
            String s = l.toString();
            Matcher m = PICTURE.matcher(s);
            return s.contains("glint") ? null : m.find() ? RenderLayer.getEntityTranslucent(new Identifier(m.group(1))) : l;
        });
    }

    @Override
    public VertexConsumer getBuffer(RenderLayer layer) {
        RenderLayer l = through(layer);
        return new Ink(l == null ? null : this.to.getBuffer(l));
    }

    private final class Ink implements VertexConsumer {
        private final VertexConsumer to;

        Ink(VertexConsumer to) {
            this.to = to;
        }

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            if (this.to != null) {
                this.to.vertex(x, y, z);
            }
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            if (this.to != null) {
                this.to.color(Blackened.this.r, Blackened.this.g, Blackened.this.b, Blackened.this.a * alpha / 255);
            }
            return this;
        }

        @Override
        public VertexConsumer texture(float u, float v) {
            if (this.to != null) {
                this.to.texture(u, v);
            }
            return this;
        }

        @Override
        public VertexConsumer overlay(int u, int v) {
            if (this.to != null) {
                this.to.overlay(net.minecraft.client.render.OverlayTexture.DEFAULT_UV);
            }
            return this;
        }

        @Override
        public VertexConsumer light(int u, int v) {
            if (this.to != null) {
                int l = Blackened.this.light;
                this.to.light(l < 0 ? u : l & 0xFFFF, l < 0 ? v : l >> 16 & 0xFFFF);
            }
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            if (this.to != null) {
                this.to.normal(0.0F, 1.0F, 0.0F);
            }
            return this;
        }

        @Override
        public void next() {
            if (this.to != null) {
                this.to.next();
            }
        }

        @Override
        public void fixedColor(int red, int green, int blue, int alpha) {
        }

        @Override
        public void unfixColor() {
        }
    }
}
