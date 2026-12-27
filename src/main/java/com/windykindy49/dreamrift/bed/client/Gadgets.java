package com.windykindy49.dreamrift.bed.client;

import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.entity.FloatEntity;
import com.windykindy49.dreamrift.bed.entity.GadgetEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.room.Theme;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** What one lays hands on in other children's rooms, as it looks: in each of the five otherwise. */
final class Gadgets extends EntityRenderer<GadgetEntity> {
    private final net.minecraft.client.render.item.ItemRenderer items;

    Gadgets(EntityRendererFactory.Context ctx) {
        super(ctx);
        this.items = ctx.getItemRenderer();
    }

    @Override
    public void render(GadgetEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider to, int light) {
        float age = e.age + delta, struck = age - e.struckAt, since = age - e.since;
        m.push();
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-MathHelper.lerpAngleDegrees(delta, e.prevYaw, e.getYaw())));
        Kit k = new Kit(m, light);
        switch (e.kind()) {
            case LOUD -> loud(k, e.theme(), struck, e.state() == 1, age);
            case SOUNDER -> sounder(k, e.theme(), e.state(), age, struck);
            case CASKET -> casket(k, e.theme(), e.state(), since, age);
            case PLUG -> plug(k, e.state(), since, age);
            case TAP -> tap(k, e.state(), age, e.getY() - Rooms.Y0);
            case PILLOW -> pillow(k, e.theme());
            case LOST -> {
                m.push();
                m.translate(0.0, 0.05, 0.0);
                m.scale(2.4F, 2.4F, 2.4F);
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(72.0F));
                this.items.renderItem(new ItemStack(BedItems.ERRANDS[e.theme().ordinal()]), ModelTransformationMode.GROUND, light, OverlayTexture.DEFAULT_UV, m, to, e.getWorld(), e.getId());
                m.pop();
            }
        }
        k.draw(to);
        m.pop();
        super.render(e, yaw, delta, m, to, light);
    }

    /** How something swings that has been struck so long ago. */
    private static float swing(float struck, float quick, float dies) {
        return struck < 0.0F || struck > dies * 4.0F ? 0.0F : MathHelper.sin(struck * quick) * (float)Math.exp(-struck / dies);
    }

    // ------------------------------------------------------------------ what is loud
    private static void loud(Kit k, Theme t, float struck, boolean last, float age) {
        // (the one he has just heard still hums, and does not count)
        float hum = last ? MathHelper.sin(age * 1.9F) * 0.6F : 0.0F;
        switch (t) {
            case PIRATES -> {
                k.box("wood_walnut", -2.1, 0.0, -0.9, 2.1, 0.5, 0.9);
                for (int s = -1; s <= 1; s += 2) {
                    k.box("wood_cherry", s * 1.8 - 0.25, 0.5, -0.25, s * 1.8 + 0.25, 6.4, 0.25).box("metal_brass", s * 1.8 - 0.3, 6.3, -0.3, s * 1.8 + 0.3, 6.6, 0.3);
                }
                k.box("wood_cherry", -2.2, 5.7, -0.22, 2.2, 6.2, 0.22);
                k.push().move(0.0, 5.6, 0.0).turn('z', swing(struck, 0.42F, 26.0F) * 30.0F + hum);
                k.box("metal_brass", -0.2, -0.4, -0.2, 0.2, 0.2, 0.2).drum("metal_brass", 0.0, -1.0, 0.0, -0.4, 0.62).drum("metal_brass", 0.0, -2.1, 0.0, -0.9, 0.98).drum("metal_brass", 0.0, -2.7, 0.0, -2.0, 1.22).drum("metal_brass", 0.0, -2.95, 0.0, -2.65, 1.46);
                k.push().turn('z', swing(struck - 4.0F, 0.42F, 26.0F) * 16.0F).box("metal_steel", -0.08, -3.1, -0.08, 0.08, -1.0, 0.08).ball("metal_steel", 0.0, -3.2, 0.0, 0.3).box("knit_white", -0.06, -4.5, -0.06, 0.06, -3.3, 0.06).box("knit_red", -0.14, -4.9, -0.14, 0.14, -4.4, 0.14).pop();
                k.pop();
            }
            case SPACE -> {
                String[] bars = {"tin_red", "tin_orange", "tin_yellow", "tin_lime", "tin_cyan", "tin_blue", "tin_purple"};
                for (int s = -1; s <= 1; s += 2) {
                    k.push().move(0.0, 2.2, s * 0.8).turn('y', s * 5.0F).box("wood_honey", -3.0, -0.3, -0.14, 3.0, 0.1, 0.14).pop();
                    for (int q = -1; q <= 1; q += 2) {
                        k.box("metal_steel", q * 2.6 - 0.14, 0.0, s * 0.8 - 0.14, q * 2.6 + 0.14, 2.0, s * 0.8 + 0.14);
                    }
                }
                for (int i = 0; i < 7; i++) {
                    double half = 1.7 - i * 0.14, x = -2.55 + i * 0.85, jump = struck >= i * 1.4F && struck < i * 1.4F + 5.0F ? Math.sin((struck - i * 1.4F) / 5.0F * Math.PI) * 0.24 : 0.0;
                    k.box(bars[i], x - 0.34, 2.32 + jump + hum * 0.02, -half, x + 0.34, 2.56 + jump + hum * 0.02, half).box("metal_steel", x - 0.08, 2.54 + jump, -half + 0.3, x + 0.08, 2.62 + jump, -half + 0.46).box("metal_steel", x - 0.08, 2.54 + jump, half - 0.46, x + 0.08, 2.62 + jump, half - 0.3);
                }
                // its beater runs over all of them
                float run = MathHelper.clamp(struck / 10.0F, 0.0F, 1.0F), up = struck < 12.0F ? 0.2F : 0.0F;
                k.push().move(struck < 40.0F ? -2.55 + run * 5.1 : 3.3, 2.9 + up + (struck < 12.0F ? Math.abs(MathHelper.sin(struck * 2.2F)) * 0.3 : 0.0), 0.5).turn('x', 18.0F).ball("rubber_red", 0.0, 0.0, 0.0, 0.32).box("wood_pine", -0.07, -0.07, 0.2, 0.07, 0.07, 3.0).pop();
            }
            case CASTLE -> {
                for (int s = -1; s <= 1; s += 2) {
                    k.box("paint_red", s * 2.9 - 0.28, 0.0, -0.28, s * 2.9 + 0.28, 7.6, 0.28).box("metal_brass", s * 2.9 - 0.36, 7.5, -0.36, s * 2.9 + 0.36, 7.9, 0.36).box("paint_red", s * 2.9 - 0.3, 0.0, -1.3, s * 2.9 + 0.3, 0.4, 1.3).box("metal_brass", s * 2.9 - 0.34, 0.38, -1.34, s * 2.9 + 0.34, 0.54, 1.34);
                }
                k.box("paint_red", -3.3, 6.9, -0.22, 3.3, 7.4, 0.22).box("metal_brass", -3.5, 6.96, -0.16, -3.2, 7.34, 0.16).box("metal_brass", 3.2, 6.96, -0.16, 3.5, 7.34, 0.16);
                k.push().move(0.0, 6.9, 0.0).turn('x', swing(struck, 0.5F, 24.0F) * 20.0F + hum);
                for (int s = -1; s <= 1; s += 2) {
                    k.box("knit_white", s * 1.3 - 0.05, -1.6, -0.05, s * 1.3 + 0.05, 0.0, 0.05);
                }
                double cy = -3.6;
                k.box("metal_brass", -2.5, cy - 1.0, -0.14, 2.5, cy + 1.0, 0.14).box("metal_brass", -1.0, cy - 2.5, -0.138, 1.0, cy + 2.5, 0.138).box("metal_brass", -1.9, cy - 1.9, -0.139, 1.9, cy + 1.9, 0.139);
                k.box("metal_copper", -1.0, cy - 0.6, -0.2, 1.0, cy + 0.6, 0.2).box("metal_copper", -0.6, cy - 1.0, -0.198, 0.6, cy + 1.0, 0.198).ball("metal_brass", 0.0, cy, 0.16, 0.42);
                k.pop();
                float hit = struck < 8.0F ? MathHelper.sin(struck / 8.0F * 3.14F) : 0.0F;
                k.push().move(3.3, 2.0, 1.0).turn('y', 30.0F - hit * 80.0F).turn('z', 26.0F).box("wood_walnut", -0.12, -0.5, -0.12, 0.12, 2.6, 0.12).ball("knit_white", 0.0, 2.8, 0.0, 0.5).pop();
            }
            case DINOS -> {
                float thud = swing(struck, 1.4F, 5.0F);
                for (int i = 0; i < 3; i++) {
                    k.push().turn('y', i * 120.0F + 30.0F).move(0.0, 0.0, 1.5).turn('x', 14.0F).box("wood_walnut", -0.2, 0.0, -0.2, 0.2, 1.5, 0.2).pop();
                }
                k.drum("wood_cherry", 0.0, 1.1, 0.0, 3.7, 2.05).drum("knit_white", 0.0, 1.1, 0.0, 1.3, 2.14).drum("knit_white", 0.0, 3.5, 0.0, 3.72, 2.14).drum("paint_white", 0.0, 3.7 + thud * 0.08, 0.0, 3.86 + thud * 0.10, 2.0);
                for (int i = 0; i < 8; i++) {
                    k.push().turn('y', i * 45.0F).move(0.0, 2.4, 2.02).turn('z', i % 2 == 0 ? 28.0F : -28.0F).box("knit_white", -0.05, -1.1, 0.0, 0.05, 1.1, 0.08).pop();
                }
                k.box("paint_orange", -0.7, 3.84, -0.2, 0.7, 3.9, 0.2).box("paint_orange", -0.2, 3.84, -0.7, 0.2, 3.9, 0.7);
                for (int s = -1; s <= 1; s += 2) {
                    float beat = struck < 16.0F ? Math.abs(MathHelper.sin(struck * 0.8F + (s > 0 ? 1.57F : 0.0F))) : 0.0F;
                    k.push().move(s * 0.7, 3.95 + beat * 0.8, 0.5).turn('y', s * 24.0F).turn('x', -10.0F - beat * 24.0F).ball("paint_white", 0.0, 0.0, 0.0, 0.32).box("wood_pine", -0.08, -0.08, 0.1, 0.08, 0.08, 2.6).pop();
                }
            }
            case DACHA -> {
                // two lids of saucepans on a line between two stools
                float clap = struck < 10.0F ? MathHelper.sin(Math.min(1.0F, struck / 5.0F) * 3.14F) : 0.0F, ring = swing(struck, 1.1F, 14.0F);
                for (int s = -1; s <= 1; s += 2) {
                    k.box("wood_pine", s * 2.6 - 0.2, 0.0, -0.9, s * 2.6 + 0.2, 5.8, -0.6).box("wood_pine", s * 2.6 - 0.2, 0.0, 0.6, s * 2.6 + 0.2, 5.8, 0.9).box("wood_honey", s * 2.6 - 0.24, 5.6, -1.0, s * 2.6 + 0.24, 5.9, 1.0).box("wood_honey", s * 2.6 - 0.16, 1.6, -0.7, s * 2.6 + 0.16, 1.9, 0.7);
                }
                k.box("knit_white", -2.6, 5.6, -0.05, 2.6, 5.7, 0.05);
                for (int s = -1; s <= 1; s += 2) {
                    k.push().move(s * (1.1 - clap * 0.95), 5.6, 0.0).turn('z', s * (8.0F - clap * 8.0F) + ring * 9.0F * s + hum);
                    String of = s < 0 ? "metal_steel" : "tin_light_blue";
                    k.box(of, -0.10, -3.9, -0.9, 0.10, -0.5, 0.9).box(of, -0.098, -3.1, -1.7, 0.098, -1.3, 1.7).box(of, -0.099, -3.6, -1.4, 0.099, -0.8, 1.4).box(of, s * 0.10 - 0.08, -2.9, -0.7, s * 0.10 + 0.08, -1.5, 0.7).box("rubber_black", s * 0.34 - 0.18, -2.6, -0.24, s * 0.34 + 0.18, -1.8, 0.24).box("knit_white", -0.04, -0.6, -0.04, 0.04, 0.0, 0.04);
                    k.pop();
                }
            }
        }
    }

    // ------------------------------------------------------------------ what sings when it is wound
    private static void sounder(Kit k, Theme t, int state, float age, float struck) {
        boolean on = state == 1;
        float go = on ? age : 0.0F, squash = state == 2 ? 0.86F : 1.0F;
        k.push().size(1.0F, squash, 1.0F);
        switch (t) {
            case PIRATES -> {
                // a squeeze-box that breathes
                double wide = 0.7 + (on ? 0.45 * MathHelper.sin(go * 0.24F) + 0.35 : 0.0);
                for (int s = -1; s <= 1; s += 2) {
                    k.box("paint_red", s * (wide + 0.35) - 0.35, 0.0, -1.0, s * (wide + 0.35) + 0.35, 2.4, 1.0).box("metal_brass", s * (wide + 0.35) - 0.37, 2.0, -1.02, s * (wide + 0.35) + 0.37, 2.16, 1.02);
                    for (int i = 0; i < 4; i++) {
                        k.box("paint_white", s * (wide + 0.72) - 0.05, 0.4 + i * 0.4, -0.5 + i % 2 * 0.5, s * (wide + 0.72) + 0.05, 0.6 + i * 0.4, -0.2 + i % 2 * 0.5);
                    }
                }
                for (int i = 0; i < 6; i++) {
                    double x = -wide + (i + 0.5) * wide / 3.0;
                    k.box(i % 2 == 0 ? "cloth_black" : "cloth_white", x - wide / 6.0, 0.14 + i % 2 * 0.06, -0.86 + i % 2 * 0.06, x + wide / 6.0, 2.26 - i % 2 * 0.06, 0.86 - i % 2 * 0.06);
                }
            }
            case SPACE -> {
                k.box("rubber_black", -1.0, 0.0, -0.9, -0.5, 0.5, 0.9).box("rubber_black", 0.5, 0.0, -0.9, 1.0, 0.5, 0.9).box("tin_cyan", -0.8, 0.3, -0.8, 0.8, 1.7, 0.8).box("paint_black", -0.6, 0.6, 0.78, 0.6, 1.4, 0.84);
                for (int i = 0; i < 5; i++) {
                    double h = on ? 0.08 + 0.26 * Math.abs(MathHelper.sin(go * 0.5F + i * 1.3F)) : 0.04;
                    (on ? k.bright() : k.plain()).box("paint_lime", -0.46 + i * 0.2, 0.66, 0.82, -0.34 + i * 0.2, 0.66 + h * 2.0, 0.88);
                }
                k.plain().push().move(0.0, 1.7, 0.0).turn('y', go * 9.0F).box("tin_white", -0.6, 0.0, -0.5, 0.6, 0.9, 0.5);
                (on && (int)(go / 5.0F) % 2 == 0 ? k.bright() : k.plain()).ball("glow_window", -0.28, 0.5, 0.52, 0.16).ball("glow_window", 0.28, 0.5, 0.52, 0.16);
                k.plain().box("metal_steel", -0.04, 0.9, -0.04, 0.04, 1.5, 0.04);
                (on ? k.bright() : k.plain()).ball("glow_ember", 0.0, 1.6, 0.0, 0.16).plain().pop();
            }
            case CASTLE -> {
                // a round box; on its lid somebody turns on one toe
                k.drum("paint_pink", 0.0, 0.0, 0.0, 1.5, 1.4).drum("metal_brass", 0.0, 1.4, 0.0, 1.62, 1.5).drum("metal_brass", 0.0, 0.0, 0.0, 0.2, 1.52).pose();
                k.push().move(0.0, 1.62, 0.0).turn('y', go * 7.0F);
                k.box("paint_pink", -0.05, 0.0, -0.05, 0.05, 0.7, 0.05).drum("cloth_white", 0.0, 0.66, 0.0, 0.78, 0.62).drum("cloth_pink", 0.0, 0.76, 0.0, 0.86, 0.46).box("cloth_magenta", -0.13, 0.84, -0.10, 0.13, 1.24, 0.10).box("paint_pink", -0.05, 1.22, -0.05, 0.05, 1.32, 0.05).box("paint_pink", -0.13, 1.30, -0.13, 0.13, 1.56, 0.13).box("plush_brown", -0.14, 1.44, -0.15, 0.14, 1.60, 0.08).ball("plush_brown", 0.0, 1.68, -0.05, 0.10);
                for (int s = -1; s <= 1; s += 2) {
                    k.push().move(s * 0.12, 1.18, 0.0).turn('z', s * -38.0F).box("paint_pink", -0.04, 0.0, -0.04, 0.04, 0.56, 0.04).pop();
                }
                k.pop();
            }
            case DINOS -> {
                // a head that opens its mouth, and what comes out of it is quite a good roar
                float open = on ? 12.0F + 20.0F * Math.max(0.0F, MathHelper.sin(go * 0.16F)) : 3.0F;
                k.box("wood_walnut", -1.3, 0.0, -1.1, 1.3, 0.4, 1.1).box("rubber_green", -0.8, 0.4, -0.9, 0.8, 1.4, 0.1).box("rubber_lime", -0.7, 0.4, 0.0, 0.7, 0.62, 1.3);
                for (int i = 0; i < 4; i++) {
                    k.box("paint_white", -0.6 + i * 0.34, 0.6, 1.08, -0.44 + i * 0.34, 0.8, 1.24);
                }
                k.push().move(0.0, 1.0, -0.4).turn('x', -open).box("rubber_green", -0.8, -0.1, -0.2, 0.8, 0.9, 0.9).box("rubber_green", -0.7, -0.1, 0.8, 0.7, 0.5, 1.8);
                for (int i = 0; i < 4; i++) {
                    k.box("paint_white", -0.6 + i * 0.34, -0.3, 1.56, -0.44 + i * 0.34, -0.08, 1.74);
                }
                for (int s = -1; s <= 1; s += 2) {
                    k.box("paint_yellow", s < 0 ? -0.86 : 0.78, 0.5, 0.3, s < 0 ? -0.78 : 0.86, 0.8, 0.6).box("paint_black", s < 0 ? -0.89 : 0.85, 0.52, 0.42, s < 0 ? -0.85 : 0.89, 0.78, 0.50).box("paint_black", s * 0.3 - 0.07, 0.42, 1.78, s * 0.3 + 0.07, 0.50, 1.83);
                }
                k.pop();
            }
            case DACHA -> {
                // the clock from the wall, stood on a box: a cat's face, whose eyes go with the pendulum
                float beat = on ? MathHelper.sin(go * 0.314F) : 0.0F;
                k.box("wood_pine", -1.1, 0.0, -0.7, 1.1, 0.5, 0.7).box("wood_walnut", -0.9, 0.5, -0.4, 0.9, 2.9, 0.4);
                k.push().move(0.0, 3.0, 0.0).turn('z', 45.0F).box("wood_walnut", -0.62, -0.62, -0.38, 0.62, 0.62, 0.38).pop();
                for (int s = -1; s <= 1; s += 2) {
                    // two boards for a roof, that meet at the top
                    k.push().move(0.0, 4.08, 0.0).turn('z', s * -45.0F).box("wood_cherry", s < 0 ? -1.62 : -0.10, -0.18, -0.58 + s * 0.004, s < 0 ? 0.10 : 1.62, 0.0, 0.58 + s * 0.004).pop();
                }
                k.box("paint_white", -0.6, 1.5, 0.39, 0.6, 2.7, 0.44).box("paint_black", -0.03, 2.08, 0.43, 0.03, 2.58, 0.47);
                k.push().move(0.0, 2.1, 0.46).turn('z', -go * 0.3F).box("paint_black", -0.03, 0.0, -0.01, 0.03, 0.34, 0.01).pop();
                k.push().move(0.0, 1.5, 0.30).turn('z', beat * 20.0F).box("metal_brass", -0.03, -0.8, -0.02, 0.03, 0.0, 0.02).mid("metal_brass", 0.0, -0.84, 0.0, 0.18, 0.18, 0.05).pop();
                // the little door over the dial, and who is behind it
                boolean out = on && go % 80.0F < 24.0F;
                k.box("paint_black", -0.24, 2.96, 0.44, 0.24, 3.42, 0.48);
                if (out) {
                    k.box("plush_blue", -0.12, 3.02, 0.44, 0.12, 3.30, 0.86).box("paint_orange", -0.05, 3.12, 0.84, 0.05, 3.2, 1.0);
                }
            }
        }
        k.pop();
        if (on) {
            notes(k, age, 3.2);
        }
    }

    /** Notes go up from what sings. */
    private static void notes(Kit k, float age, double from) {
        for (int i = 0; i < 3; i++) {
            float t = (age * 0.022F + i / 3.0F) % 1.0F, turn = i * 2.1F + age * 0.01F;
            int a = (int)(255.0F * MathHelper.sin(t * 3.14F));
            k.push().move(MathHelper.sin(turn) * 1.1, from + t * 2.6, MathHelper.cos(turn) * 1.1).turn('y', turn * 57.3F + age * 2.0F).tint(Math.max(8, a) << 24 | 0xFFF2C8).bright();
            k.front("=notes", -0.35, -0.35, 0.0, 0.7, 0.7, i * 0.25F, 0.0F, i * 0.25F + 0.25F, 1.0F);
            k.tint(0xFFFFFFFF).plain().pop();
        }
    }

    // ------------------------------------------------------------------ the box she likes best
    private static void casket(Kit k, Theme t, int state, float since, float age) {
        String wood = switch (t) {
            case PIRATES -> "wood_cherry";
            case SPACE -> "tin_white";
            case CASTLE -> "paint_pink";
            case DINOS -> "wood_honey";
            case DACHA -> "wood_walnut";
        }, trim = t == Theme.SPACE ? "tin_blue" : "metal_brass", in = t == Theme.CASTLE ? "cloth_magenta" : "cloth_red";
        float shut = state == 3 ? MathHelper.clamp(since / 6.0F, 0.0F, 1.0F) : 0.0F;
        k.box(wood, -3.3, 0.0, -2.2, 3.3, 0.4, 2.2).box(wood, -3.3, 0.4, -2.2, 3.3, 3.0, -1.8).box(wood, -3.3, 0.4, 1.8, 3.3, 3.0, 2.2).box(wood, -3.3, 0.4, -1.8, -2.9, 3.0, 1.8).box(wood, 2.9, 0.4, -1.8, 3.3, 3.0, 1.8);
        k.box(in, -2.9, 0.4, -1.8, 2.9, 0.6, 1.8).box(in, -2.9, 0.6, -1.8, 2.9, 2.9, -1.7).box(in, -2.9, 0.6, 1.7, 2.9, 2.9, 1.8).box(in, -2.9, 0.6, -1.7, -2.8, 2.9, 1.7).box(in, 2.8, 0.6, -1.7, 2.9, 2.9, 1.7);
        for (int s = -1; s <= 1; s += 2) {
            for (int q = -1; q <= 1; q += 2) {
                k.box(trim, s * 3.1 - 0.26, 0.0, q * 2.0 - 0.26, s * 3.1 + 0.26, 0.7, q * 2.0 + 0.26).box(trim, s * 3.1 - 0.24, 2.4, q * 2.0 - 0.24, s * 3.1 + 0.24, 3.02, q * 2.0 + 0.24);
            }
        }
        k.box(trim, -0.5, 1.7, 2.18, 0.5, 2.6, 2.3).box("paint_black", -0.1, 1.9, 2.28, 0.1, 2.3, 2.33);
        // the drum and the comb of it
        k.push().move(-1.2, 0.95, -0.9).turn('x', state == 1 || state == 2 ? age * 6.0F : 0.0F).box("metal_brass", -1.2, -0.3, -0.3, 1.2, 0.3, 0.3).box("metal_brass", -1.0, -0.36, -0.06, 1.0, 0.36, 0.06).pop();
        k.box("metal_steel", -2.4, 0.7, -0.4, 0.0, 0.8, 0.2);
        // the crank at its side
        k.push().move(3.3, 1.6, 0.0).turn('x', state == 1 ? age * 5.0F : 30.0F).box("metal_steel", 0.0, -0.1, -0.1, 0.5, 0.1, 0.1).box("metal_steel", 0.4, -0.1, -0.1, 0.55, 1.0, 0.1).box("paint_red", 0.5, 0.8, -0.16, 1.0, 1.12, 0.16).pop();
        if (state == 2) {
            // somebody has curled up in it
            k.egg("plush_white", 0.4, 1.7 + MathHelper.sin(age * 0.07F) * 0.08, 0.1, 2.3, 1.2, 1.5);
        }
        float lid = MathHelper.lerp(shut * shut, -112.0F, 0.0F);
        k.push().move(0.0, 3.0, -2.2).turn('x', lid);
        k.box(wood, -3.4, 0.0, 0.0, 3.4, 0.5, 4.5).box(trim, -3.45, 0.1, 4.3, 3.45, 0.4, 4.56).box(in, -2.9, -0.06, 0.4, 2.9, 0.02, 4.0);
        k.pop();
        if (state == 1) {
            notes(k, age, 3.4);
        }
        if (state == 3 && since < 60.0F) {
            // it hops once, and is still
            k.box("plush_white", -0.3, 2.92, 2.1, 0.3, 3.1, 2.5);
        }
    }

    // ------------------------------------------------------------------ water: the plugs and the tap
    private static void plug(Kit k, int state, float since, float age) {
        k.drum("metal_steel", 0.0, 0.0, 0.0, 0.16, 1.7).drum("paint_black", 0.0, 0.05, 0.0, 0.19, 1.2);
        float tug = state == 1 && since < 8.0F ? MathHelper.sin(since * 1.6F) * (1.0F - since / 8.0F) : 0.0F;
        if (state == 2) {
            // out: the water goes round over it, and the plug lies by its chain
            k.push().move(1.9, 0.0, 1.0).turn('y', 40.0F).turn('z', 78.0F).drum("rubber_black", 0.0, -0.4, 0.0, 0.4, 1.1).pop();
            k.push().move(0.0, 0.22, 0.0).turn('y', -age * 14.0F).tint(0x90B8E4F4).face("=swirl", new float[]{-2.4F, 0, -2.4F, -2.4F, 0, 2.4F, 2.4F, 0, 2.4F, 2.4F, 0, -2.4F}, 0, 0, 1, 1).tint(0xFFFFFFFF).pop();
        } else {
            k.push().move(tug * 0.1, 0.1 + Math.abs(tug) * 0.2, 0.0).drum("rubber_black", 0.0, 0.0, 0.0, 0.42, 1.12).box("metal_steel", -0.22, 0.42, -0.06, 0.22, 0.86, 0.06).pop();
        }
        // the chain: up out of the plug and over to its ring in the floor
        for (int i = 0; i < 9; i++) {
            double t = i / 8.0, x = 0.0 + t * 2.7, y = 0.9 + Math.sin(t * Math.PI) * 1.1 * (1.0 - t * 0.4) - t * 0.75 + tug * Math.sin(t * 6.0) * 0.15;
            k.push().move(x, Math.max(0.08, y), t * 0.7).turn('x', i % 2 * 90.0F).turn('z', 20.0F - i * 12.0F).box("metal_steel", -0.21, -0.12, -0.045, 0.21, -0.06, 0.045).box("metal_steel", -0.21, 0.06, -0.045, 0.21, 0.12, 0.045).box("metal_steel", -0.21, -0.1, -0.044, -0.15, 0.1, 0.044).box("metal_steel", 0.15, -0.1, -0.044, 0.21, 0.1, 0.044).pop();
        }
    }

    private static void tap(Kit k, int state, float age, double high) {
        // a pipe up out of the floor along the wall, and a tap as old as the house
        k.box("metal_copper", -0.4, -high, -0.4, 0.4, 0.9, 0.3).box("metal_copper", -0.6, -high + 3.0, -0.5, 0.6, -high + 3.7, 0.5).box("metal_copper", -0.6, -4.0, -0.5, 0.6, -3.3, 0.5);
        k.box("metal_brass", -0.55, 0.0, -0.3, 0.55, 1.2, 1.4).box("metal_brass", -0.4, 0.25, 1.3, 0.4, 0.95, 2.7).box("metal_brass", -0.42, -0.6, 2.1, 0.42, 0.6, 2.9).box("metal_brass", -0.5, -0.75, 2.0, 0.5, -0.5, 3.0);
        k.push().move(0.0, 1.2, 0.6).turn('y', state == 1 ? age * 0.4F : 20.0F).box("metal_brass", -0.14, 0.0, -0.14, 0.14, 0.5, 0.14).box("paint_red", -1.1, 0.4, -0.16, 1.1, 0.66, 0.16).box("paint_red", -0.16, 0.4, -1.1, 0.16, 0.66, 1.1).ball("metal_brass", 0.0, 0.7, 0.0, 0.22).pop();
        double water = Math.max(0.0, Abroad.deep());
        if (state == 1) {
            double low = -high + water;
            float run = -(age * 0.16F) % 1.0F;
            k.tint(0xC0CFEAF6);
            for (int i = 0; i < 2; i++) {
                k.push().move(0.0, 0.0, 2.5).turn('y', 45.0F + i * 90.0F).face("=stream", new float[]{-0.34F, -0.7F, 0, -0.44F, (float)low, 0, 0.44F, (float)low, 0, 0.34F, -0.7F, 0}, 0.0F, run, 1.0F, run + (float)(-0.7 - low) / 4.0F).pop();
            }
            k.tint(0xFFFFFFFF);
        } else {
            // it drips: slowly, and one waits for the next
            float t = age % 54.0F;
            double y = t < 30.0F ? -0.8 - t * 0.004 : -0.9 - Math.pow((t - 30.0F) * 0.13, 2.0);
            if (y > -high + water) {
                double r = t < 30.0F ? 0.05 + t * 0.003 : 0.13;
                k.tint(0xD0D8F0FA).box("pane", -r, y - r * 1.4, 2.5 - r, r, y + r, 2.5 + r).tint(0xFFFFFFFF);
            }
        }
    }

    // ------------------------------------------------------------------ a pillow
    static void pillow(Kit k, Theme t) {
        String on = switch (t) {
            case PIRATES -> "cloth_blue";
            case SPACE -> "cloth_purple";
            case CASTLE -> "cloth_pink";
            case DINOS -> "cloth_lime";
            case DACHA -> "cloth_white";
        }, hem = t == Theme.DACHA ? "cloth_red" : "cloth_white";
        k.box(on, -1.2, 0.05, -0.85, 1.2, 0.62, 0.85).box(on, -1.0, 0.0, -0.7, 1.0, 0.78, 0.7).box(on, -1.32, 0.18, -0.95, 1.32, 0.44, 0.95);
        k.box(hem, -0.9, 0.06, -0.86, -0.7, 0.63, 0.86).box(hem, 0.7, 0.06, -0.86, 0.9, 0.63, 0.86).box(hem, -0.9, 0.01, -0.71, -0.7, 0.79, 0.71).box(hem, 0.7, 0.01, -0.71, 0.9, 0.79, 0.71);
    }

    @Override
    public boolean shouldRender(GadgetEntity e, net.minecraft.client.render.Frustum frustum, double x, double y, double z) {
        return e.shouldRender(x, y, z) && frustum.isVisible(e.getVisibilityBoundingBox());
    }

    @Override
    public Identifier getTexture(GadgetEntity e) {
        return new Identifier("dreamrift", "textures/block/bed_metal_brass.png");
    }

    // ------------------------------------------------------------------ what floats
    static final class Floats extends EntityRenderer<FloatEntity> {
        Floats(EntityRendererFactory.Context ctx) {
            super(ctx);
            this.shadowRadius = 1.8F;
        }

        @Override
        public void render(FloatEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider to, int light) {
            float age = e.age + delta, rock = MathHelper.lerp(delta, e.rockWas, e.rock);
            m.push();
            m.translate(0.0, 0.10, 0.0);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-MathHelper.lerpAngleDegrees(delta, e.prevYaw, e.getYaw())));
            if (e.isTouchingWater()) {
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(rock + MathHelper.sin(age * 0.06F) * 2.0F));
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(MathHelper.cos(age * 0.047F) * 1.6F));
            }
            Kit k = new Kit(m, light);
            draw(k, e.theme(), age);
            k.draw(to);
            m.pop();
            super.render(e, yaw, delta, m, to, light);
        }

        static void draw(Kit k, Theme t, float age) {
            switch (t) {
                case PIRATES -> {
                    k.box("wood_honey", -1.3, 0.0, -2.2, 1.3, 0.3, 2.0).box("wood_cherry", -1.7, 0.2, -2.4, -1.3, 1.2, 1.8).box("wood_cherry", 1.3, 0.2, -2.4, 1.7, 1.2, 1.8).box("wood_cherry", -1.5, 0.2, -2.7, 1.5, 1.5, -2.3);
                    for (int s = -1; s <= 1; s += 2) {
                        k.push().move(s * 1.5, 0.2, 1.7).turn('y', -s * 40.0F).box("wood_cherry", -0.2, 0.0, 0.0, 0.2, 1.2, 2.2).pop();
                    }
                    k.box("wood_walnut", -0.2, 0.0, 2.9, 0.2, 1.7, 3.3).box("wood_pine", -1.3, 0.8, -1.0, 1.3, 0.95, -0.5).box("wood_walnut", -0.12, 0.3, 1.2, 0.12, 5.4, 1.44);
                    k.push().move(0.0, 5.2, 1.3).turn('y', MathHelper.sin(age * 0.03F) * 6.0F + 14.0F).box("cloth_white", 0.12, -3.4, -0.05, 2.1, -0.4, 0.05).box("cloth_red", 0.12, -2.3, -0.06, 2.1, -1.7, 0.06).box("cloth_red", 0.12, -0.2, -0.04, 1.1, 0.3, 0.04).pop();
                }
                case SPACE -> {
                    k.drum("tin_light_gray", 0.0, 0.1, 0.0, 0.5, 1.6).drum("tin_light_gray", 0.0, 0.4, 0.0, 0.9, 2.4).drum("tin_white", 0.0, 0.9, 0.0, 1.05, 2.1);
                    for (int i = 0; i < 8; i++) {
                        k.push().turn('y', i * 45.0F).move(0.0, 0.62, 2.28);
                        (((int)(age / 6.0F) + i) % 4 == 0 ? k.bright() : k.plain()).ball(i % 2 == 0 ? "glow_ember" : "glow_window", 0.0, 0.0, 0.0, 0.17).plain().pop();
                    }
                    k.box("tin_blue", -0.7, 1.0, -1.4, 0.7, 1.8, -1.1).box("metal_steel", -0.05, 1.0, 1.4, 0.05, 1.9, 1.5).ball("rubber_red", 0.0, 2.0, 1.45, 0.17);
                }
                case CASTLE -> {
                    k.egg("plush_white", 0.0, 0.5, -0.2, 1.8, 0.9, 2.3).box("plush_white", -1.3, 0.1, -1.8, 1.3, 0.72, 1.4);
                    for (int s = -1; s <= 1; s += 2) {
                        k.push().move(s * 1.4, 0.7, -0.2).turn('z', -s * 12.0F).box("plush_white", -0.2, -0.3, -1.6, 0.2, 0.9, 1.2).box("plush_light_gray", -0.21, 0.5, -2.0, 0.21, 0.8, -0.4).pop();
                    }
                    k.push().move(0.0, 0.8, 1.7).turn('x', 16.0F).box("plush_white", -0.32, 0.0, -0.3, 0.32, 1.5, 0.3).move(0.0, 1.4, 0.0).turn('x', -30.0F).box("plush_white", -0.28, 0.0, -0.28, 0.28, 1.3, 0.28).move(0.0, 1.2, 0.0).turn('x', 14.0F).box("plush_white", -0.42, 0.0, -0.4, 0.42, 0.74, 0.6).box("paint_orange", -0.22, 0.1, 0.56, 0.22, 0.38, 1.2).box("paint_black", -0.45, 0.38, 0.24, 0.45, 0.54, 0.40).box("metal_brass", -0.3, 0.72, -0.24, 0.3, 0.98, 0.28).pop();
                }
                case DINOS -> {
                    k.egg("rubber_cyan", 0.0, 0.5, -0.1, 1.9, 0.9, 2.3).box("rubber_cyan", -1.3, 0.05, -1.7, 1.3, 0.70, 1.5);
                    k.push().move(0.0, 0.5, -2.1).turn('x', 20.0F).box("rubber_cyan", -0.4, -0.3, -1.3, 0.4, 0.3, 0.2).box("rubber_cyan", -0.2, -0.2, -2.2, 0.2, 0.14, -1.2).pop();
                    k.push().move(0.0, 0.7, 1.7).turn('x', 12.0F).box("rubber_cyan", -0.4, 0.0, -0.36, 0.4, 2.6, 0.36).box("rubber_blue", -0.42, 0.5, -0.38, 0.42, 0.8, 0.38).box("rubber_blue", -0.42, 1.4, -0.38, 0.42, 1.7, 0.38).move(0.0, 2.5, 0.0).turn('x', -12.0F).box("rubber_cyan", -0.5, 0.0, -0.4, 0.5, 0.8, 1.0).box("rubber_light_blue", -0.4, 0.05, 0.9, 0.4, 0.5, 1.3).box("paint_black", -0.53, 0.46, 0.2, 0.53, 0.64, 0.38).pop();
                    // the valve by which it is blown up
                    k.box("rubber_white", 0.7, 1.3, -1.2, 1.0, 1.5, -0.9);
                }
                case DACHA -> {
                    k.drum("metal_steel", 0.0, 0.0, 0.0, 0.2, 1.9);
                    for (int i = 0; i < 8; i++) {
                        k.push().turn('y', i * 45.0F).move(0.0, 0.1, 1.86).turn('x', 12.0F).box("metal_steel", -0.86, 0.0, -0.08, 0.86, 1.3, 0.08).box("metal_steel", -0.9, 1.2, -0.12, 0.9, 1.4, 0.14).pop();
                    }
                    for (int s = -1; s <= 1; s += 2) {
                        k.box("metal_brass", s * 2.3 - 0.1, 0.8, -0.5, s * 2.3 + 0.1, 1.0, 0.5).box("metal_brass", s * 2.3 - 0.1, 0.8, -0.5, s * 2.3 + 0.1, 1.3, -0.35).box("metal_brass", s * 2.3 - 0.1, 0.8, 0.35, s * 2.3 + 0.1, 1.3, 0.5);
                    }
                    // a wooden spoon to row with
                    k.push().move(1.3, 1.2, 0.2).turn('z', -58.0F).turn('x', 30.0F).box("wood_pine", -0.08, -1.6, -0.08, 0.08, 1.2, 0.08).box("wood_pine", -0.3, -2.4, -0.1, 0.3, -1.6, 0.1).pop();
                }
            }
        }

        @Override
        public Identifier getTexture(FloatEntity e) {
            return new Identifier("dreamrift", "textures/block/bed_wood_honey.png");
        }
    }
}
