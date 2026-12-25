package com.windykindy49.dreamrift.deep.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.mixin.deep.client.HeadsInvoker;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.AnimalModel;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;

/**
 * Faces that have been forgotten. Whoever has a head has a front to it: that part of the skin they are drawn with is copied and smoothed over, row by row, until
 * there is nothing on it but the colour of the skin. The skin itself is left as it is.
 */
public final class Faceless {
    private static final Map<String, Identifier> MADE = new HashMap<>();
    private static int numbers;

    private Faceless() {
    }

    /** The skin to draw this one with just now. */
    public static Identifier skin(Identifier skin, EntityModel<?> model, LivingEntity who) {
        if (who == MinecraftClient.getInstance().player && Forgetting.self() > 0.5F) {
            return PhotoLab.STRANGER;                                        // in one's own reflection there is somebody else
        }
        float gone = Forgetting.faces();
        if (gone <= 0.2F) {
            if (gone <= 0.0F && !MADE.isEmpty()) {
                clear();
            }
            return skin;
        }
        boolean half = gone < 0.6F;
        String key = skin + "|" + model.getClass().getName() + (half ? "|half" : "");
        Identifier made = MADE.get(key);
        if (made == null) {
            try {
                made = make(skin, model, half);
            } catch (RuntimeException e) {
                Dreamrift.LOG.debug("A face could not be smoothed: {}", key, e);
                made = skin;
            }
            MADE.put(key, made);
        }
        return made;
    }

    static void clear() {
        MADE.values().forEach(id -> {
            if (id.getPath().startsWith("deep_faceless/")) {
                MinecraftClient.getInstance().getTextureManager().destroyTexture(id);
            }
        });
        MADE.clear();
    }

    private static List<ModelPart> heads(EntityModel<?> model) {
        List<ModelPart> out = new ArrayList<>();
        if (model instanceof BipedEntityModel<?> b) {
            out.add(b.head);
            out.add(b.hat);
        } else if (model instanceof AnimalModel<?> a) {
            ((HeadsInvoker)a).dreamrift$heads().forEach(out::add);
        } else if (model instanceof SinglePartEntityModel<?> s) {
            find(s.getPart(), 0, out);
        }
        return out;
    }

    private static void find(ModelPart part, int deep, List<ModelPart> out) {
        if (part.hasChild("head")) {
            out.add(part.getChild("head"));
        } else if (deep < 3) {
            for (String through : new String[]{"root", "body", "neck", "bone", "main"}) {
                if (part.hasChild(through)) {
                    find(part.getChild(through), deep + 1, out);
                }
            }
        }
    }

    private static Identifier make(Identifier skin, EntityModel<?> model, boolean half) {
        List<float[]> fronts = new ArrayList<>();
        for (ModelPart head : heads(model)) {
            Fronts found = new Fronts(fronts);
            float p = head.pitch, y = head.yaw, r = head.roll;
            boolean seen = head.visible;
            head.pitch = head.yaw = head.roll = 0.0F;
            head.visible = true;
            head.render(new MatrixStack(), found, 0, 0);
            head.pitch = p;
            head.yaw = y;
            head.roll = r;
            head.visible = seen;
        }
        if (fronts.isEmpty()) {
            return skin;
        }
        GlStateManager._bindTexture(MinecraftClient.getInstance().getTextureManager().getTexture(skin).getGlId());
        int w = GlStateManager._getTexLevelParameter(3553, 0, 4096), h = GlStateManager._getTexLevelParameter(3553, 0, 4097);
        if (w <= 0 || h <= 0 || w > 2048 || h > 2048) {
            return skin;
        }
        NativeImage image = new NativeImage(w, h, false);
        image.loadFromTextureImage(0, false);
        for (float[] f : fronts) {
            smooth(image, Math.round(f[0] * w), Math.round(f[1] * h), Math.round(f[2] * w), Math.round(f[3] * h), half);
        }
        Identifier id = Dreamrift.id("deep_faceless/" + numbers++);
        MinecraftClient.getInstance().getTextureManager().registerTexture(id, new NativeImageBackedTexture(image));
        return id;
    }

    /** Rubs a face out: each row takes the colour that is neither the darkest nor the lightest of it, and rows run into those next to them. */
    private static void smooth(NativeImage image, int x0, int y0, int x1, int y1, boolean half) {
        x0 = Math.max(0, x0);
        y0 = Math.max(0, y0);
        x1 = Math.min(image.getWidth(), x1);
        y1 = Math.min(image.getHeight(), y1);
        int w = x1 - x0, h = y1 - y0;
        if (w < 2 || h < 2) {
            return;
        }
        int[] rows = new int[h];
        for (int y = 0; y < h; y++) {
            int[] row = new int[w];
            int n = 0;
            for (int x = 0; x < w; x++) {
                int c = image.getColor(x0 + x, y0 + y);
                if ((c >>> 24) > 100) {
                    row[n++] = c;
                }
            }
            rows[y] = n == 0 ? 0 : middle(row, n);
        }
        for (int y = 0; y < h; y++) {
            int[] near = new int[5];
            int n = 0;
            for (int d = -2; d <= 2; d++) {
                if (y + d >= 0 && y + d < h && rows[y + d] != 0) {
                    near[n++] = rows[y + d];
                }
            }
            if (n == 0) {
                continue;
            }
            int c = middle(near, n);
            for (int x = 0; x < w; x++) {
                int was = image.getColor(x0 + x, y0 + y);
                if ((was >>> 24) <= 100) {
                    continue;
                }
                // rounder towards the sides
                float side = Math.abs((x + 0.5F) / w * 2.0F - 1.0F), v = 1.03F - 0.10F * side * side, k = half ? 0.55F : 1.0F;
                int out = was & 0xFF000000;
                for (int s = 0; s < 24; s += 8) {
                    float to = (c >> s & 255) * v;
                    out |= Math.min(255, Math.max(0, Math.round((was >> s & 255) * (1.0F - k) + to * k))) << s;
                }
                image.setColor(x0 + x, y0 + y, out);
            }
        }
    }

    private static int middle(int[] colours, int n) {
        Integer[] all = new Integer[n];
        for (int i = 0; i < n; i++) {
            all[i] = colours[i];
        }
        Arrays.sort(all, (a, b) -> Integer.compare(bright(a), bright(b)));
        return all[n / 2];
    }

    private static int bright(int c) {
        return (c & 255) * 3 + (c >> 8 & 255) * 6 + (c >> 16 & 255);
    }

    /** Listens to a head being drawn and writes down where on the skin the sides lie that look forward. */
    private static final class Fronts implements VertexConsumer {
        private final List<float[]> out;
        private float[] now;
        private int n;

        Fronts(List<float[]> out) {
            this.out = out;
        }

        @Override
        public void vertex(float x, float y, float z, float red, float green, float blue, float alpha, float u, float v, int overlay, int light, float nx, float ny, float nz) {
            if (this.n++ % 4 == 0) {
                this.now = nz < -0.8F ? new float[]{u, v, u, v} : null;
                if (this.now != null) {
                    this.out.add(this.now);
                }
            } else if (this.now != null) {
                this.now[0] = Math.min(this.now[0], u);
                this.now[1] = Math.min(this.now[1], v);
                this.now[2] = Math.max(this.now[2], u);
                this.now[3] = Math.max(this.now[3], v);
            }
        }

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
