package com.windykindy49.dreamrift.bed.client;

import com.windykindy49.dreamrift.bed.entity.HostEntity;
import com.windykindy49.dreamrift.bed.room.Theme;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** Those who live in other children's rooms. They are put together out of what toys are made of; what they had lost they have on again once they have been helped. */
final class Hosts extends EntityRenderer<HostEntity> {
    Hosts(EntityRendererFactory.Context ctx) {
        super(ctx);
        this.shadowRadius = 1.3F;
    }

    @Override
    public void render(HostEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider to, int light) {
        float age = e.age + delta, body = MathHelper.lerpAngleDegrees(delta, e.prevBodyYaw, e.bodyYaw), head = MathHelper.clamp(MathHelper.wrapDegrees(MathHelper.lerpAngleDegrees(delta, e.prevHeadYaw, e.headYaw) - body), -70.0F, 70.0F);
        float nod = MathHelper.clamp(MathHelper.lerp(delta, e.prevPitch, e.getPitch()), -30.0F, 30.0F), glad = MathHelper.clamp(1.0F - (e.age - e.cheeredAt + delta) / 40.0F, 0.0F, 1.0F);
        boolean helped = e.cheeredAt > 0;
        m.push();
        m.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotationDegrees(-body));
        Kit k = new Kit(m, light);
        draw(k, e.theme(), age, head, nod, glad, helped, e.speech().now() != null);
        k.draw(to);
        m.pop();
        super.render(e, yaw, delta, m, to, light);
        Bubble.draw(e, delta, m, to, this.dispatcher, this.getTextRenderer());
    }

    /** One of them, looking to the south, its feet at nought. */
    static void draw(Kit k, Theme t, float age, float head, float nod, float glad, boolean helped, boolean talks) {
        float hop = Math.abs(MathHelper.sin(age * 0.45F)) * 0.35F * glad, mouth = talks ? Math.max(0.0F, MathHelper.sin(age * 0.9F)) : 0.0F, blink = (int)age % 71 < 3 ? 1.0F : 0.0F;
        k.push().move(0.0, hop, 0.0);
        switch (t) {
            case PIRATES -> parrot(k, age, head, nod, glad, helped, mouth, blink);
            case SPACE -> robot(k, age, head, nod, glad, helped, mouth, blink);
            case CASTLE -> knight(k, age, head, nod, glad, helped, mouth);
            case DINOS -> horned(k, age, head, nod, glad, helped, mouth, blink);
            case DACHA -> cat(k, age, head, nod, glad, helped, mouth, blink);
        }
        k.pop();
    }

    private static void eye(Kit k, double x, double y, double z, double r, float blink, String white, String lid) {
        k.mid(white, x, y, z, r, r, 0.05);
        if (blink > 0.0F) {
            k.mid(lid, x, y, z + 0.05, r + 0.01, r + 0.01, 0.03);
        } else {
            k.mid("paint_black", x, y - r * 0.1, z + 0.05, r * 0.5, r * 0.62, 0.03);
        }
    }

    private static void parrot(Kit k, float age, float head, float nod, float glad, boolean helped, float mouth, float blink) {
        // his perch: a barrel's end and a stick; he shifts from one foot to the other
        k.drum("wood_walnut", 0.0, 0.0, 0.0, 0.35, 0.95).box("wood_honey", -0.12, 0.3, -0.12, 0.12, 1.1, 0.12).box("wood_cherry", -1.0, 1.05, -0.13, 1.0, 1.31, 0.13);
        float sway = MathHelper.sin(age * 0.05F) * 4.0F, flap = (0.5F + 0.5F * MathHelper.sin(age * 0.9F)) * glad;
        k.push().move(0.0, 1.31, 0.0).turn('z', sway).turn('x', -8.0F);
        for (int s = -1; s <= 1; s += 2) {
            k.box("paint_gray", s * 0.24 - 0.09, 0.0, -0.12, s * 0.24 + 0.09, 0.20, 0.22);
        }
        k.box("plush_red", -0.52, 0.16, -0.42, 0.52, 1.18, 0.44).box("plush_red", -0.42, 0.06, -0.34, 0.42, 1.34, 0.36).box("plush_yellow", -0.36, 0.22, 0.40, 0.36, 0.92, 0.50);
        // the tail hangs behind the stick
        k.push().move(0.0, 0.30, -0.34).turn('x', 28.0F).box("plush_red", -0.24, -1.30, -0.12, 0.24, 0.1, 0.06).box("plush_blue", -0.16, -1.62, -0.10, 0.16, -1.1, 0.03).pop();
        for (int s = -1; s <= 1; s += 2) {
            k.push().move(s * 0.52, 1.08, 0.0).turn('z', s * (6.0F + 78.0F * flap)).box("plush_blue", s < 0 ? -0.16 : 0.0, -0.94, -0.36, s < 0 ? 0.0 : 0.16, 0.06, 0.30).box("plush_yellow", s < 0 ? -0.18 : 0.0, -0.40, -0.37, s < 0 ? 0.0 : 0.18, -0.14, 0.31).pop();
        }
        k.push().move(0.0, 1.30, 0.02).turn('y', -head).turn('x', nod);
        k.box("plush_red", -0.44, 0.0, -0.40, 0.44, 0.78, 0.40).box("plush_red", -0.34, -0.06, -0.32, 0.34, 0.90, 0.32);
        k.box("paint_white", -0.46, 0.26, -0.02, 0.46, 0.60, 0.30);
        for (int s = -1; s <= 1; s += 2) {
            k.box("paint_black", s < 0 ? -0.49 : 0.455, 0.36, 0.10, s < 0 ? -0.455 : 0.49, blink > 0.0F ? 0.40 : 0.52, 0.24);
        }
        k.box("paint_yellow", -0.15, 0.30, 0.38, 0.15, 0.58, 0.66).box("paint_yellow", -0.10, 0.14, 0.52, 0.10, 0.44, 0.72).box("paint_orange", -0.12, 0.18 - mouth * 0.12, 0.38, 0.12, 0.30 - mouth * 0.12, 0.56);
        for (int i = 0; i < 3; i++) {
            k.push().move(0.0, 0.84, -0.06 - i * 0.12).turn('x', -24.0F - i * 18.0F - glad * 20.0F).box(i == 1 ? "plush_yellow" : "plush_red", -0.06, 0.0, -0.05, 0.06, 0.44 - i * 0.06, 0.05).pop();
        }
        if (helped) {
            // his ring
            k.mid("metal_brass", 0.50, 0.14, 0.02, 0.03, 0.10, 0.10);
        }
        k.pop();
        k.pop();
    }

    private static void robot(Kit k, float age, float head, float nod, float glad, boolean helped, float mouth, float blink) {
        for (int s = -1; s <= 1; s += 2) {
            k.box("rubber_black", s * 0.42 - 0.30, 0.0, -0.44, s * 0.42 + 0.30, 0.26, 0.52).box("metal_steel", s * 0.42 - 0.12, 0.26, -0.12, s * 0.42 + 0.12, 0.86, 0.12).box("metal_steel", s * 0.42 - 0.18, 0.44, -0.18, s * 0.42 + 0.18, 0.52, 0.18).box("metal_steel", s * 0.42 - 0.18, 0.62, -0.18, s * 0.42 + 0.18, 0.70, 0.18);
        }
        k.box("tin_light_gray", -0.80, 0.86, -0.50, 0.80, 2.18, 0.50).box("tin_blue", -0.84, 1.96, -0.54, 0.84, 2.08, 0.54);
        k.box("paint_black", -0.54, 1.18, 0.49, 0.54, 1.80, 0.53).box("paint_white", -0.46, 1.52, 0.52, 0.46, 1.72, 0.55);
        // a needle that has never stood still
        k.push().move(0.0, 1.52, 0.56).turn('z', MathHelper.sin(age * 0.13F) * 34.0F).box("paint_red", -0.02, 0.0, -0.01, 0.02, 0.18, 0.01).pop();
        String[] lamps = {"paint_red", "paint_yellow", "paint_lime"};
        for (int i = 0; i < 3; i++) {
            boolean on = ((int)(age / 9.0F) + i) % 3 == 0;
            (on ? k.bright() : k.plain()).box(lamps[i], -0.40 + i * 0.30, 1.24, 0.52, -0.22 + i * 0.30, 1.42, 0.57);
        }
        k.plain();
        for (int s = -1; s <= 1; s += 2) {
            k.push().move(s * 0.80, 1.92, 0.0).turn('x', MathHelper.sin(age * 0.06F + s) * 5.0F - 120.0F * glad * (s > 0 ? 1.0F : 0.4F));
            k.box("metal_steel", s < 0 ? -0.30 : 0.0, -0.18, -0.18, s < 0 ? 0.0 : 0.30, 0.18, 0.18).box("tin_light_gray", s * 0.16 - 0.10, -0.96, -0.10, s * 0.16 + 0.10, 0.0, 0.10);
            k.box("rubber_red", s * 0.16 - 0.17, -1.10, -0.17, s * 0.16 + 0.17, -0.94, 0.17).box("rubber_red", s * 0.16 - 0.17, -1.32, -0.17, s * 0.16 - 0.06, -1.10, 0.17).box("rubber_red", s * 0.16 + 0.06, -1.32, -0.17, s * 0.16 + 0.17, -1.10, 0.17).pop();
        }
        k.box("metal_steel", -0.20, 2.18, -0.20, 0.20, 2.36, 0.20);
        k.push().move(0.0, 2.36, 0.0).turn('y', -head).turn('x', nod * 0.6F);
        k.box("tin_white", -0.66, 0.0, -0.50, 0.66, 0.88, 0.50).box("tin_blue", -0.74, 0.24, -0.16, -0.66, 0.60, 0.16).box("tin_blue", 0.66, 0.24, -0.16, 0.74, 0.60, 0.16);
        for (int s = -1; s <= 1; s += 2) {
            k.box("metal_steel", s * 0.30 - 0.20, 0.38, 0.49, s * 0.30 + 0.20, 0.76, 0.55).bright().box("glow_window", s * 0.30 - 0.14, blink > 0.0F ? 0.54 : 0.44, 0.54, s * 0.30 + 0.14, blink > 0.0F ? 0.60 : 0.70, 0.58).plain();
        }
        for (int i = 0; i < 4; i++) {
            double h = 0.05 + 0.10 * mouth * (0.5 + 0.5 * MathHelper.sin(age * 0.8F + i * 1.7F));
            k.box("paint_black", -0.26 + i * 0.14, 0.20 - h, 0.49, -0.16 + i * 0.14, 0.20 + h, 0.53);
        }
        // the lamp on its head is missing till somebody has found it
        k.box("metal_steel", -0.05, 0.88, -0.05, 0.05, 1.12, 0.05);
        if (helped) {
            k.bright().ball((int)(age / 14.0F) % 2 == 0 ? "glow_ember" : "glow_bulb", 0.0, 1.24, 0.0, 0.17).plain();
        }
        k.pop();
    }

    private static void knight(Kit k, float age, float head, float nod, float glad, boolean helped, float mouth) {
        for (int s = -1; s <= 1; s += 2) {
            k.box("metal_steel", s * 0.32 - 0.22, 0.0, -0.28, s * 0.32 + 0.22, 0.22, 0.46).box("tin_light_gray", s * 0.32 - 0.19, 0.22, -0.22, s * 0.32 + 0.19, 1.14, 0.22).box("metal_steel", s * 0.32 - 0.23, 0.62, -0.26, s * 0.32 + 0.23, 0.82, 0.28);
        }
        k.box("cloth_red", -0.56, 0.92, -0.32, 0.56, 1.32, 0.32).box("cloth_yellow", -0.57, 0.92, -0.33, 0.57, 0.99, 0.33);
        k.box("tin_light_gray", -0.60, 1.26, -0.38, 0.60, 2.14, 0.38).box("metal_steel", -0.64, 1.26, -0.42, 0.64, 1.38, 0.42).box("cloth_red", -0.34, 1.40, 0.37, 0.34, 2.06, 0.41).box("metal_brass", -0.08, 1.46, 0.40, 0.08, 2.00, 0.43).box("metal_brass", -0.24, 1.74, 0.40, 0.24, 1.88, 0.43);
        for (int s = -1; s <= 1; s += 2) {
            boolean sword = s > 0;
            k.push().move(s * 0.62, 2.02, 0.0).turn('x', sword ? -14.0F - 118.0F * glad : -8.0F + MathHelper.sin(age * 0.05F) * 2.0F);
            k.box("metal_steel", s < 0 ? -0.36 : 0.0, -0.22, -0.28, s < 0 ? 0.0 : 0.36, 0.20, 0.28).box("tin_light_gray", s * 0.18 - 0.14, -0.92, -0.14, s * 0.18 + 0.14, -0.1, 0.14).box("metal_steel", s * 0.18 - 0.17, -1.08, -0.18, s * 0.18 + 0.17, -0.86, 0.18);
            if (sword) {
                // his sword is of wood, as it should be
                k.push().move(0.18, -1.0, 0.14).turn('x', 82.0F).box("wood_walnut", -0.05, -0.18, -0.05, 0.05, 0.12, 0.05).box("wood_cherry", -0.26, 0.12, -0.06, 0.26, 0.22, 0.06).box("wood_pine", -0.09, 0.22, -0.04, 0.09, 1.62, 0.04).box("wood_pine", -0.05, 1.62, -0.03, 0.05, 1.74, 0.03).pop();
            } else {
                k.box("paint_blue", -0.44, -1.18, -0.42, -0.36, -0.10, 0.42).box("paint_yellow", -0.47, -0.72, -0.42, -0.43, -0.58, 0.42).box("paint_yellow", -0.47, -1.18, -0.07, -0.43, -0.10, 0.07);
            }
            k.pop();
        }
        k.push().move(0.0, 2.14, 0.0).turn('y', -head).turn('x', nod * 0.6F);
        k.box("tin_light_gray", -0.44, 0.0, -0.44, 0.44, 0.90, 0.44).box("metal_steel", -0.48, 0.0, -0.48, 0.48, 0.12, 0.48).box("metal_steel", -0.06, 0.12, 0.42, 0.06, 0.94, 0.50).box("metal_steel", -0.06, 0.88, -0.44, 0.06, 0.96, 0.48);
        k.box("paint_black", -0.36, 0.48, 0.43, 0.36, 0.60, 0.46);
        for (int s = -1; s <= 1; s += 2) {
            // two sparks in the dark of it
            k.bright().box("glow_window", s * 0.20 - 0.05, 0.51, 0.45, s * 0.20 + 0.05, 0.57, 0.47).plain();
            for (int i = 0; i < 3; i++) {
                k.box("paint_black", s * 0.22 - 0.09, 0.16 + i * 0.08, 0.43, s * 0.22 + 0.09, 0.19 + i * 0.08 + mouth * 0.02, 0.45);
            }
        }
        k.box("metal_brass", -0.09, 0.92, -0.14, 0.09, 1.04, 0.04);
        if (helped) {
            for (int i = 0; i < 4; i++) {
                k.push().move(0.0, 1.02 + i * 0.13, -0.05 - i * 0.12).turn('x', -26.0F - i * 24.0F + MathHelper.sin(age * 0.09F) * 3.0F).box(i % 2 == 0 ? "plush_red" : "plush_orange", -0.11 + i * 0.01, 0.0, -0.09, 0.11 - i * 0.01, 0.34, 0.09).pop();
            }
        }
        k.pop();
    }

    private static void horned(Kit k, float age, float head, float nod, float glad, boolean helped, float mouth, float blink) {
        String hide = "plush_lime", dark = "plush_green", belly = "plush_yellow";
        float breath = MathHelper.sin(age * 0.07F) * 0.02F;
        for (int[] l : new int[][]{{-1, -1}, {1, -1}, {-1, 1}, {1, 1}}) {
            k.box(hide, l[0] * 0.56 - 0.24, 0.0, l[1] * 0.72 - 0.44, l[0] * 0.56 + 0.24, 0.90, l[1] * 0.72 + 0.08);
            for (int i = -1; i <= 1; i++) {
                k.box("paint_white", l[0] * 0.56 + i * 0.15 - 0.05, 0.0, l[1] * 0.72 + 0.07, l[0] * 0.56 + i * 0.15 + 0.05, 0.11, l[1] * 0.72 + 0.15);
            }
        }
        k.box(hide, -0.84 - breath, 0.70, -1.24, 0.84 + breath, 1.86 + breath, 0.64).box(hide, -0.66, 0.60, -1.06, 0.66, 2.00 + breath, 0.48).box(belly, -0.62, 0.55, -0.98, 0.62, 0.72, 0.52);
        for (int i = 0; i < 4; i++) {
            k.box(dark, -0.86, 1.32 + i % 2 * 0.2, -1.04 + i * 0.40, 0.86, 1.60 + i % 2 * 0.2, -0.82 + i * 0.40);
        }
        k.push().move(0.0, 1.30, -1.18).turn('y', MathHelper.sin(age * 0.08F) * 12.0F).turn('x', 18.0F).box(hide, -0.34, -0.26, -0.70, 0.34, 0.26, 0.1).box(hide, -0.20, -0.16, -1.22, 0.20, 0.14, -0.6).box(dark, -0.10, -0.10, -1.56, 0.10, 0.06, -1.1).pop();
        k.push().move(0.0, 1.62, 0.56).turn('y', -head * 0.8F).turn('x', nod * 0.7F - glad * 14.0F);
        // the frill, scalloped, with an eye painted on each side of it
        k.push().move(0.0, 0.16, 0.04).turn('x', -16.0F).box(dark, -1.12, -0.50, -0.10, 1.12, 1.06, 0.08).box(dark, -0.86, -0.5, -0.09, 0.86, 1.30, 0.07);
        for (int i = -2; i <= 2; i++) {
            k.box(belly, i * 0.42 - 0.12, 1.02 + (i == 0 ? 0.24 : Math.abs(i) == 1 ? 0.22 : 0.0), -0.12, i * 0.42 + 0.12, 1.26 + (i == 0 ? 0.24 : Math.abs(i) == 1 ? 0.22 : 0.0), 0.10);
        }
        for (int s = -1; s <= 1; s += 2) {
            k.box("plush_orange", s * 0.66 - 0.18, 0.30, 0.07, s * 0.66 + 0.18, 0.78, 0.12);
        }
        k.pop();
        k.box(hide, -0.56, -0.44, 0.06, 0.56, 0.52, 0.98).box(hide, -0.42, -0.42, 0.90, 0.42, 0.26, 1.34).box("paint_yellow", -0.26, -0.34, 1.28, 0.26, 0.10, 1.50).box("paint_yellow", -0.18, -0.46, 1.24, 0.18, -0.30, 1.44);
        k.box("paint_black", -0.30, -0.40, 0.90, 0.30, -0.38 + mouth * 0.05, 1.36);
        k.box(hide, -0.34, -0.60 - mouth * 0.10, 0.20, 0.34, -0.42 - mouth * 0.06, 1.22);
        for (int s = -1; s <= 1; s += 2) {
            k.box("paint_white", s < 0 ? -0.60 : 0.55, 0.06, 0.44, s < 0 ? -0.55 : 0.60, 0.36, 0.74).box(blink > 0.0F ? hide : "paint_black", s < 0 ? -0.62 : 0.59, 0.09, 0.52, s < 0 ? -0.59 : 0.62, 0.32, 0.70);
            k.push().move(s * 0.34, 0.46, 0.40).turn('x', 38.0F).box("paint_white", -0.11, 0.0, -0.11, 0.11, 0.50, 0.11).box("paint_white", -0.07, 0.48, -0.07, 0.07, 0.92, 0.07).pop();
        }
        if (helped) {
            k.push().move(0.0, 0.22, 1.10).turn('x', 24.0F).box("paint_white", -0.10, 0.0, -0.10, 0.10, 0.28, 0.10).box("paint_white", -0.06, 0.26, -0.06, 0.06, 0.52, 0.06).pop();
        }
        k.pop();
    }

    private static void cat(Kit k, float age, float head, float nod, float glad, boolean helped, float mouth, float blink) {
        String fur = "plush_orange", light = "plush_white", stripe = "plush_brown";
        // on her cushion
        k.box("cloth_blue", -1.24, 0.0, -1.0, 1.24, 0.34, 1.0).box("cloth_blue", -1.06, 0.05, -1.14, 1.06, 0.40, 1.14).box("cloth_yellow", -1.26, 0.14, -1.02, 1.26, 0.20, 1.02);
        float breath = MathHelper.sin(age * 0.06F) * 0.03F;
        k.box(fur, -0.70 - breath, 0.38, -0.80, 0.70 + breath, 1.44 + breath, 0.30).box(fur, -0.56, 0.36, -0.90, 0.56, 1.60 + breath, 0.20);
        for (int i = 0; i < 3; i++) {
            k.box(stripe, -0.72 - breath, 0.80, -0.62 + i * 0.30, 0.72 + breath, 1.48 + breath, -0.50 + i * 0.30);
        }
        k.box(light, -0.36, 0.42, 0.26, 0.36, 1.20, 0.42);
        for (int s = -1; s <= 1; s += 2) {
            k.box(fur, s * 0.36 - 0.17, 0.36, 0.10, s * 0.36 + 0.17, 0.98, 0.58).box(light, s * 0.36 - 0.19, 0.34, 0.44, s * 0.36 + 0.19, 0.56, 0.74);
        }
        // the tail lies round her, and the end of it does not lie still
        k.box(fur, 0.62, 0.36, -0.72, 0.90, 0.62, 0.40);
        k.push().move(0.76, 0.48, 0.40).turn('y', MathHelper.sin(age * 0.10F) * 26.0F - 24.0F).box(stripe, -0.12, -0.12, 0.0, 0.12, 0.12, 0.36).box(light, -0.10, -0.10, 0.34, 0.10, 0.10, 0.60).pop();
        k.push().move(0.0, 1.52, 0.12).turn('y', -head).turn('x', nod * 0.7F + MathHelper.sin(age * 0.04F) * 2.0F);
        k.box(fur, -0.62, -0.10, -0.40, 0.62, 0.78, 0.46).box(fur, -0.52, -0.16, -0.34, 0.52, 0.88, 0.40).box(light, -0.34, -0.12, 0.42, 0.34, 0.26, 0.60);
        for (int i = -1; i <= 1; i++) {
            k.box(stripe, i * 0.18 - 0.05, 0.56, 0.44, i * 0.18 + 0.05, 0.86, 0.48);
        }
        for (int s = -1; s <= 1; s += 2) {
            k.push().move(s * 0.42, 0.72, 0.04).turn('z', -s * 8.0F).box(fur, -0.19, 0.0, -0.10, 0.19, 0.28, 0.10).box(fur, -0.11, 0.26, -0.08, 0.11, 0.46, 0.08).box("plush_pink", -0.10, 0.02, 0.09, 0.10, 0.26, 0.12).pop();
            // eyes like slits, and wide when there is something to look at
            double open = blink > 0.0F ? 0.015 : 0.06 + 0.09 * glad;
            k.box("paint_lime", s * 0.29 - 0.15, 0.36 - open, 0.45, s * 0.29 + 0.15, 0.36 + open, 0.49).box("paint_black", s * 0.29 - 0.04, 0.36 - open, 0.48, s * 0.29 + 0.04, 0.36 + open, 0.50);
            for (int i = 0; i < 2; i++) {
                k.push().move(s * 0.30, 0.06 + i * 0.10, 0.58).turn('z', s * (i * 14.0F - 8.0F)).box("paint_white", s < 0 ? -0.56 : 0.0, -0.012, -0.012, s < 0 ? 0.0 : 0.56, 0.012, 0.012).pop();
            }
        }
        k.box("paint_pink", -0.07, 0.17, 0.59, 0.07, 0.27, 0.64).box("paint_black", -0.09, 0.02 - mouth * 0.05, 0.59, 0.09, 0.05 + mouth * 0.05, 0.61);
        k.pop();
        if (helped) {
            // her mouse, of grey felt, between her paws
            k.push().move(0.0, 0.36, 0.92).box("plush_gray", -0.18, 0.0, -0.22, 0.18, 0.28, 0.24).box("plush_gray", -0.11, 0.04, 0.20, 0.11, 0.20, 0.38).box("plush_pink", -0.22, 0.20, 0.04, -0.06, 0.36, 0.10).box("plush_pink", 0.06, 0.20, 0.04, 0.22, 0.36, 0.10).box("knit_pink", -0.02, 0.04, -0.60, 0.02, 0.08, -0.2).pop();
        }
    }

    @Override
    public Identifier getTexture(HostEntity e) {
        return new Identifier("dreamrift", "textures/block/bed_plush_red.png");
    }
}
