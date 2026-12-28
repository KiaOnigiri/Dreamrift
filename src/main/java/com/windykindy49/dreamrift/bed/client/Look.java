package com.windykindy49.dreamrift.bed.client;

import com.windykindy49.dreamrift.Dreamrift;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** What those who draw the chapter have in common: the forms, by name, and a few plain figures. */
final class Look {
    private static final Map<String, EntityModelLayer> LAYERS = new HashMap<>();
    static final int BRIGHT = 0xF000F0;
    /** The one white spot of the pin's picture, for the thread that is drawn with it. */
    static final float PIN_U = 47.5F / 48.0F, PIN_V = 31.5F / 32.0F;

    private Look() {
    }

    static void init() {
        layer("dust", BedForms::dust);
        layer("sock", BedForms::sock);
        layer("tin", BedForms::tin);
        layer("tinling", BedForms::tinling);
        layer("captain", BedForms::captain);
        layer("bear", BedForms::bear);
        layer("car", BedForms::car);
        layer("engine", BedForms::engine);
        layer("wagon", BedForms::wagon);
        layer("yoyo", BedForms::yoyo);
        layer("top", BedForms::top);
        layer("bundle", BedForms::bundle);
        layer("parcel", BedForms::parcel);
        layer("musicbox", BedForms::musicbox);
        layer("branch", BedForms::branch);
        layer("doll", BedForms::doll);
        layer("moth", BedForms::moth);
        layer("hamster", BedForms::hamster);
        layer("pin", BedForms::pin);
        layer("slipper", BedForms::slipper);
        layer("kerchief", BedForms::kerchief);
        layer("sitter", BedForms::sitter);
        layer("hand", BedForms::hand);
        layer("heron", BedForms::heron);
        layer("pike", BedForms::pike);
        layer("lug", BedForms::lug);
        layer("hush", BedForms::hush);
        layer("bogey", BedForms::bogey);
        layer("bogle", BedForms::bogle);
        layer("bogling", BedForms::bogling);
    }

    private static void layer(String name, Supplier<TexturedModelData> form) {
        EntityModelLayer l = new EntityModelLayer(Dreamrift.id("bed_" + name), "main");
        LAYERS.put(name, l);
        EntityModelLayerRegistry.registerModelLayer(l, form::get);
    }

    static EntityModelLayer layer(String name) {
        return LAYERS.get(name);
    }

    static Identifier skin(String name) {
        return Dreamrift.id("textures/entity/underbed/" + name + ".png");
    }

    /** A form of the chapter with its parts by name. Before it is drawn it is laid in the pose it was made in. */
    static final class Form {
        final ModelPart root;
        private final Map<String, ModelPart> parts = new HashMap<>();

        Form(ModelPart root) {
            this.root = root;
        }

        /** A part by the way to it: "body/head". */
        ModelPart part(String way) {
            return this.parts.computeIfAbsent(way, w -> {
                ModelPart p = this.root;
                for (String step : w.split("/")) {
                    p = p.getChild(step);
                }
                return p;
            });
        }

        Form rest() {
            this.root.traverse().forEach(p -> {
                p.resetTransform();
                p.visible = true;
                p.hidden = false;
            });
            return this;
        }

        void draw(MatrixStack m, VertexConsumerProvider to, Identifier skin, int light, int overlay) {
            // (what has no thickness has two sides in one place: only the one that is towards us is drawn, or the two fight for it)
            this.root.render(m, to.getBuffer(RenderLayer.getEntityCutout(skin)), light, overlay);
        }

        void draw(MatrixStack m, VertexConsumer to, int light, int overlay, float r, float g, float b, float a) {
            this.root.render(m, to, light, overlay, r, g, b, a);
        }
    }

    /** From the measure of the game's own creatures (feet at 24, down is up) to that of the world. */
    static void stand(MatrixStack m) {
        m.scale(-1.0F, -1.0F, 1.0F);
        m.translate(0.0F, -1.5F, 0.0F);
    }

    // ------------------------------------------------------------------ plain figures
    static void corner(VertexConsumer to, Matrix4f p, Matrix3f n, float x, float y, float z, float u, float v, int argb, int light, int overlay, float nx, float ny, float nz) {
        to.vertex(p, x, y, z).color(argb >> 16 & 255, argb >> 8 & 255, argb & 255, argb >>> 24).texture(u, v).overlay(overlay).light(light).normal(n, nx, ny, nz).next();
    }

    /** A box from one corner to the other, one texel a sixteenth of a block, its picture counted from the corner of the world it stands in; {@code uv} moves it. */
    static void box(VertexConsumer to, MatrixStack.Entry e, float x0, float y0, float z0, float x1, float y1, float z1, float uv, int argb, int light) {
        box(to, e.getPositionMatrix(), e.getNormalMatrix(), x0, y0, z0, x1, y1, z1, uv, argb, light);
    }

    static void box(VertexConsumer to, Matrix4f p, Matrix3f n, float x0, float y0, float z0, float x1, float y1, float z1, float uv, int argb, int light) {
        int o = OverlayTexture.DEFAULT_UV;
        // up and down
        corner(to, p, n, x0, y1, z0, x0 + uv, z0 + uv, argb, light, o, 0, 1, 0);
        corner(to, p, n, x0, y1, z1, x0 + uv, z1 + uv, argb, light, o, 0, 1, 0);
        corner(to, p, n, x1, y1, z1, x1 + uv, z1 + uv, argb, light, o, 0, 1, 0);
        corner(to, p, n, x1, y1, z0, x1 + uv, z0 + uv, argb, light, o, 0, 1, 0);
        corner(to, p, n, x0, y0, z1, x0 + uv, z1 + uv, argb, light, o, 0, -1, 0);
        corner(to, p, n, x0, y0, z0, x0 + uv, z0 + uv, argb, light, o, 0, -1, 0);
        corner(to, p, n, x1, y0, z0, x1 + uv, z0 + uv, argb, light, o, 0, -1, 0);
        corner(to, p, n, x1, y0, z1, x1 + uv, z1 + uv, argb, light, o, 0, -1, 0);
        // north and south
        corner(to, p, n, x1, y1, z0, x1 + uv, -y1 + uv, argb, light, o, 0, 0, -1);
        corner(to, p, n, x1, y0, z0, x1 + uv, -y0 + uv, argb, light, o, 0, 0, -1);
        corner(to, p, n, x0, y0, z0, x0 + uv, -y0 + uv, argb, light, o, 0, 0, -1);
        corner(to, p, n, x0, y1, z0, x0 + uv, -y1 + uv, argb, light, o, 0, 0, -1);
        corner(to, p, n, x0, y1, z1, x0 + uv, -y1 + uv, argb, light, o, 0, 0, 1);
        corner(to, p, n, x0, y0, z1, x0 + uv, -y0 + uv, argb, light, o, 0, 0, 1);
        corner(to, p, n, x1, y0, z1, x1 + uv, -y0 + uv, argb, light, o, 0, 0, 1);
        corner(to, p, n, x1, y1, z1, x1 + uv, -y1 + uv, argb, light, o, 0, 0, 1);
        // west and east
        corner(to, p, n, x0, y1, z0, z0 + uv, -y1 + uv, argb, light, o, -1, 0, 0);
        corner(to, p, n, x0, y0, z0, z0 + uv, -y0 + uv, argb, light, o, -1, 0, 0);
        corner(to, p, n, x0, y0, z1, z1 + uv, -y0 + uv, argb, light, o, -1, 0, 0);
        corner(to, p, n, x0, y1, z1, z1 + uv, -y1 + uv, argb, light, o, -1, 0, 0);
        corner(to, p, n, x1, y1, z1, z1 + uv, -y1 + uv, argb, light, o, 1, 0, 0);
        corner(to, p, n, x1, y0, z1, z1 + uv, -y0 + uv, argb, light, o, 1, 0, 0);
        corner(to, p, n, x1, y0, z0, z0 + uv, -y0 + uv, argb, light, o, 1, 0, 0);
        corner(to, p, n, x1, y1, z0, z0 + uv, -y1 + uv, argb, light, o, 1, 0, 0);
    }

    static float ease(float t) {
        t = Math.max(0.0F, Math.min(1.0F, t));
        return t * t * (3.0F - 2.0F * t);
    }
}
