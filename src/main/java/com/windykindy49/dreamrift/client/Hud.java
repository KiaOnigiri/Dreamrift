package com.windykindy49.dreamrift.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.registry.ModEffects;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** What the mod draws over the game: the heavy eyelids of drowsiness, the dark one falls asleep through, the flash of waking. */
public final class Hud {
    private static final Identifier VIGNETTE = Dreamrift.id("textures/gui/drowsy_vignette.png");
    private static float drowsy;

    private static final net.minecraft.util.Identifier BLOTS = com.windykindy49.dreamrift.Dreamrift.id("textures/misc/nightmare_blots.png");

    private static final Identifier INK_ATLAS = Dreamrift.id("textures/misc/nightmare_ink.png");
    /** The blots of a nightmare: where on the screen (as parts of its width and height), how large against its height, how much dread before it starts, its turn and how fast it turns. */
    private static final float[][] INK = {
        {0.02F, 0.06F, 0.62F, 0.02F, 20.0F, 0.02F}, {0.98F, 0.1F, 0.7F, 0.1F, 140.0F, -0.015F}, {0.0F, 0.95F, 0.74F, 0.18F, 260.0F, 0.012F}, {1.0F, 0.92F, 0.66F, 0.06F, 80.0F, -0.02F},
        {0.5F, -0.04F, 0.5F, 0.3F, 200.0F, 0.01F}, {0.45F, 1.05F, 0.56F, 0.38F, 320.0F, -0.012F}, {-0.03F, 0.5F, 0.5F, 0.46F, 45.0F, 0.016F}, {1.03F, 0.52F, 0.52F, 0.5F, 170.0F, -0.01F}};

    private Hud() {
    }

    public static void init() {
        HudRenderCallback.EVENT.register(Hud::render);
    }

    private static void render(DrawContext context, float delta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden && ClientDream.fade <= 0) {
            return;
        }
        int w = context.getScaledWindowWidth(), h = context.getScaledWindowHeight();
        boolean sleepy = client.player.hasStatusEffect(ModEffects.DROWSINESS) || client.player.hasStatusEffect(ModEffects.SLEEP);
        drowsy += ((sleepy ? 1.0F : 0.0F) - drowsy) * 0.05F;
        if (drowsy > 0.01F) {
            // the eyelids: a soft dark frame that breathes
            float breath = 0.75F + 0.25F * MathHelper.sin((client.player.age + delta) * 0.08F);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            context.setShaderColor(1.0F, 1.0F, 1.0F, drowsy * breath);
            context.drawTexture(VIGNETTE, 0, 0, 0.0F, 0.0F, w, h, w, h);
            context.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
        if (ClientDream.gloomShown > 0.02F) {
            // the crypt: with every room the light one carries in is worth less
            float g = ClientDream.gloomShown;
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            context.fill(0, 0, w, h, (int)(Math.min(0.3F, g * 0.09F) * 255.0F) << 24);
            context.draw();
            // filling a rectangle leaves blending switched off behind it
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            context.setShaderColor(0.0F, 0.0F, 0.0F, Math.min(0.5F, g * 0.15F));
            context.drawTexture(VIGNETTE, 0, 0, 0.0F, 0.0F, w, h, w, h);
            context.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
        if (ClientDream.dread > 0.01F) {
            // the nightmare comes in blots from the edges, like ink in water: each grows in its own time, and none of them is ever quite still
            float d = ClientDream.dread;
            float t = client.player.age + delta;
            float pulse = 0.85F + 0.15F * MathHelper.sin(t * 0.05F);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            for (int i = 0; i < INK.length; i++) {
                float[] k = INK[i];
                float grown = MathHelper.clamp((d - k[3]) / 0.45F, 0.0F, 1.0F);
                if (grown <= 0.0F) {
                    continue;
                }
                // fast at first, then slower and slower, the way a drop spreads
                float spread = 1.0F - (1.0F - grown) * (1.0F - grown);
                float size = h * k[2] * (0.25F + 0.75F * spread) * (1.0F + 0.05F * MathHelper.sin(t * 0.021F + i * 2.1F));
                context.getMatrices().push();
                context.getMatrices().translate(w * k[0] + MathHelper.sin(t * 0.013F + i) * 3.0F, h * k[1] + MathHelper.cos(t * 0.011F + i * 1.3F) * 3.0F, 0.0F);
                context.getMatrices().multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotationDegrees(k[4] + t * k[5]));
                context.getMatrices().scale(size / 64.0F, size / 64.0F, 1.0F);
                context.setShaderColor(1.0F, 1.0F, 1.0F, Math.min(1.0F, grown * 1.6F) * 0.92F);
                context.drawTexture(INK_ATLAS, -32, -32, 64, 64, (i % 2) * 64.0F, (i / 2 % 2) * 64.0F, 64, 64, 128, 128);
                context.getMatrices().pop();
            }
            context.setShaderColor(1.0F, 1.0F, 1.0F, d * 0.35F * pulse);
            context.drawTexture(BLOTS, 0, 0, 0.0F, 0.0F, w, h, w, h);
            context.setShaderColor(0.75F, 0.05F, 0.08F, d * 0.55F * pulse);
            context.drawTexture(VIGNETTE, 0, 0, 0.0F, 0.0F, w, h, w, h);
            context.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
        if (ClientDream.windowFresh > 0 && ClientDream.windowGrid != null && !client.options.hudHidden) {
            // the window of the dream: the room where the body lies, seen from above, and who stands in it
            int cell = 5, size = 17 * cell, x0 = w - size - 12, y0 = 28;
            float a = MathHelper.clamp(ClientDream.windowFresh / 8.0F, 0.0F, 1.0F);
            int alpha = (int)(a * 255.0F) << 24;
            context.fill(x0 - 3, y0 - 3, x0 + size + 3, y0 + size + 3, alpha | 0x2A2040);
            context.fill(x0 - 2, y0 - 2, x0 + size + 2, y0 + size + 2, alpha | 0xC9A227);
            context.fill(x0 - 1, y0 - 1, x0 + size + 1, y0 + size + 1, alpha | 0x0D0A14);
            for (int gz = 0; gz < 17; gz++) {
                for (int gx = 0; gx < 17; gx++) {
                    int c = ClientDream.windowGrid[gz * 17 + gx];
                    if (ClientDream.windowNight) {
                        c = (c >> 16 & 255) * 5 / 10 << 16 | (c >> 8 & 255) * 5 / 10 << 8 | Math.min(255, (c & 255) * 7 / 10 + 12);
                    }
                    context.fill(x0 + gx * cell, y0 + gz * cell, x0 + gx * cell + cell, y0 + gz * cell + cell, alpha | c);
                }
            }
            boolean blink = client.player.age % 10 < 6;
            for (int[] dot : ClientDream.windowDots) {
                if (Math.abs(dot[0]) > 8 || Math.abs(dot[1]) > 8) {
                    continue;
                }
                int dx = x0 + (dot[0] + 8) * cell, dy = y0 + (dot[1] + 8) * cell;
                int col = dot[2] == 0 ? 0xD6453F : dot[2] == 1 ? 0x9DB7E8 : 0xF2E6C0;
                if (dot[2] != 2 && !blink) {
                    continue;
                }
                context.fill(dx, dy, dx + cell, dy + cell, alpha | 0x000000);
                context.fill(dx + 1, dy + 1, dx + cell - 1, dy + cell - 1, alpha | col);
            }
            // the body itself, in the middle
            context.fill(x0 + 8 * cell + 1, y0 + 8 * cell + 1, x0 + 9 * cell - 1, y0 + 9 * cell - 1, alpha | 0xFFD966);
            Text title = Text.translatable("hud.dreamrift.window");
            context.drawTextWithShadow(client.textRenderer, title, x0 + size - client.textRenderer.getWidth(title), y0 - 14, alpha | 0xF2E6C0);
        }
        if (ClientDream.gazing) {
            // a look into the waking world out of a dream: a pale veil over everything, thicker towards the edges, that breathes
            float t = client.player.age + delta;
            int veil = (int)(34.0F + 10.0F * MathHelper.sin(t * 0.05F));
            context.fill(0, 0, w, h, veil << 24 | 0xC9D4F4);
            int band = Math.max(30, h / 4);
            context.fillGradient(0, 0, w, band, 0x9AC9D4F4, 0x00C9D4F4);
            context.fillGradient(0, h - band, w, h, 0x00C9D4F4, 0x9AC9D4F4);
            for (int i = 0; i < band; i += 3) {
                int side = (int)(0x80 * (1.0F - i / (float)band) * (1.0F - i / (float)band));
                context.fill(i, 0, i + 3, h, side << 24 | 0xC9D4F4);
                context.fill(w - i - 3, 0, w - i, h, side << 24 | 0xC9D4F4);
            }
        }
        if (ClientDream.watchedShown > 0.02F) {
            // someone looks out of one's eyes: the edge of one's sight flickers
            float t = client.player.age + delta;
            float flick = 0.55F + 0.45F * MathHelper.sin(t * 1.7F) * MathHelper.sin(t * 0.61F + 1.0F);
            int a = (int)(ClientDream.watchedShown * flick * 110.0F);
            if (a > 3) {
                int band = Math.max(18, w / 14);
                context.fillGradient(0, 0, w, band, a << 24 | 0xB9A2E8, 0x00B9A2E8);
                context.fillGradient(0, h - band, w, h, 0x00B9A2E8, a << 24 | 0xB9A2E8);
                for (int i = 0; i < band; i += 2) {
                    int side = (int)(a * (1.0F - i / (float)band));
                    context.fill(i, 0, i + 2, h, side << 24 | 0xB9A2E8);
                    context.fill(w - i - 2, 0, w - i, h, side << 24 | 0xB9A2E8);
                }
            }
            if (!ClientDream.watchedBy.isEmpty() && !client.options.hudHidden) {
                Text who = Text.translatable("hud.dreamrift.watched_by", ClientDream.watchedBy);
                context.drawCenteredTextWithShadow(client.textRenderer, who, w / 2, 14, (int)(ClientDream.watchedShown * 255.0F) << 24 | 0xFF8A7A);
            }
        }
        if (ClientDream.fold > 0) {
            // through a rift: the sight folds from both sides to a crack of light, and opens again on the other side
            float t = 1.0F - (ClientDream.fold - delta) / ClientDream.FOLD;
            float shut = t < 0.22F ? t / 0.22F : 1.0F - (t - 0.22F) / 0.78F;
            shut = MathHelper.clamp(shut, 0.0F, 1.0F);
            shut = shut * shut * (3.0F - 2.0F * shut);
            int half = (int)(w / 2.0F * shut);
            if (half > 0) {
                context.fill(0, 0, half, h, 0xFF0B0820);
                context.fill(w - half, 0, w, h, 0xFF0B0820);
                int glow = (int)(shut * 150.0F);
                context.fillGradient(half, 0, Math.min(w / 2, half + 10), h, glow << 24 | 0xFFE9B0, glow << 24 | 0xC9B8F4);
                context.fillGradient(Math.max(w / 2, w - half - 10), 0, w - half, h, glow << 24 | 0xC9B8F4, glow << 24 | 0xFFE9B0);
            }
        }
        if (ClientDream.fade > 0) {
            float f = (ClientDream.fade - delta) / ClientDream.fadeMax;
            f = MathHelper.clamp(f, 0.0F, 1.0F);
            int color;
            if (ClientDream.fadeIn) {
                color = 0x0B0820;
            } else if (ClientDream.lastWake.own) {
                color = 0xFFF1C9;
            } else {
                color = 0x7A0F14;
            }
            int alpha = (int)(f * f * 255.0F);
            context.fill(0, 0, w, h, alpha << 24 | color);
        }
        if (ClientDream.dreaming && ClientDream.hint > 0 && !client.options.hudHidden) {
            float a = MathHelper.clamp(ClientDream.hint / 30.0F, 0.0F, 1.0F) * MathHelper.clamp((160 - ClientDream.hint) / 30.0F, 0.0F, 1.0F);
            int alpha = (int)(a * 255.0F);
            if (alpha > 8) {
                Text text = Text.translatable("hud.dreamrift.wake_hint", ClientDream.wakeKey.getBoundKeyLocalizedText());
                context.drawCenteredTextWithShadow(client.textRenderer, text, w / 2, h - 84, alpha << 24 | 0xF2E6C0);
            }
        }
    }
}
