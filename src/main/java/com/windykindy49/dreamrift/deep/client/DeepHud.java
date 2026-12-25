package com.windykindy49.dreamrift.deep.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepConfig;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Memory;
import com.windykindy49.dreamrift.deep.entity.BellEntity;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** What the deep draws over the game: how much is remembered, where the bell hangs, what is being forgotten just now, the finder of the camera, and the haze. */
public final class DeepHud {
    private static final Identifier SHEET = DeepClient.picture("gui/deep_hud"), HAZE = DeepClient.picture("environment/deep_skin"), VIGNETTE = DeepClient.picture("gui/drowsy_vignette");
    private static int was = -1, word = -1, wordFor, known, rode;
    private static float shown = 100.0F, bright;

    private DeepHud() {
    }

    static void init() {
        HudRenderCallback.EVENT.register(DeepHud::render);
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || !DeepClient.here()) {
                was = -1;
                wordFor = 0;
                known = 0;
                return;
            }
            int bits = DeepClient.pretend >= 0 ? DeepClient.pretend : DeepClient.bits, gone = bits & ~known;
            known = bits;
            if (gone != 0) {
                word = 31 - Integer.numberOfLeadingZeros(gone);
                wordFor = 110;
            }
            if (wordFor > 0) {
                wordFor--;
            }
            shown += (DeepClient.memory - shown) * 0.12F;
            boolean needed = DeepClient.inWater() || DeepClient.memory < DeepClient.most;
            bright = MathHelper.clamp(bright + (needed ? 0.06F : -0.02F), 0.0F, 1.0F);
            rode = DeepClient.bell() != null ? rode + 1 : 0;
        });
    }

    private static boolean looking(MinecraftClient client) {
        return client.options.getPerspective().isFirstPerson() && client.player.isUsingItem() && client.player.getActiveItem().isOf(DeepThings.CAMERA);
    }

    private static void render(DrawContext context, float delta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }
        int w = context.getScaledWindowWidth(), h = context.getScaledWindowHeight();
        boolean hidden = client.options.hudHidden;
        if (looking(client)) {
            finder(context, w, h);
        } else if (!hidden && DeepClient.here() && !client.player.isSpectator()) {
            bubbles(context, client, w, h);
            BellEntity bell = DeepClient.bell();
            if (bell != null) {
                gauge(context, client, bell, w, h, delta);
            }
            word(context, client, w, h, delta);
        }
        if (PhotoLab.flash > 0) {
            float f = MathHelper.clamp((PhotoLab.flash - delta) / 9.0F, 0.0F, 1.0F);
            context.fill(0, 0, w, h, (int)(f * f * 150.0F) << 24 | 0xF4F0E0);
        }
        float turned = DeepClient.turned(delta) / 180.0F;
        if (turned > 0.0F) {
            haze(context, w, h, MathHelper.clamp((turned - 0.45F) / 0.5F, 0.0F, 1.0F), true, delta);
        }
        haze(context, w, h, DeepClient.veiled(delta), DeepClient.veilWater, delta);
        RenderSystem.enableBlend();
    }

    /** A thing of the sheet: sixteen by sixteen squares of it, eight in a row. */
    private static void piece(DrawContext context, int x, int y, int u, int v, int w, int h) {
        context.drawTexture(SHEET, x, y, 0, u, v, w, h, 128, 64);
    }

    /** What is remembered: a row of bubbles, where in other water those of one's breath would be. Ten of them; one more for each layer that has been gone through. */
    private static void bubbles(DrawContext context, MinecraftClient client, int w, int h) {
        if (bright <= 0.02F) {
            return;
        }
        int all = Math.max(10, Math.round(DeepClient.most / 10.0F)), x = w / 2 + 82, y = h - (client.interactionManager != null && client.interactionManager.hasStatusBars() ? 49 : 35);
        if (client.interactionManager != null && client.interactionManager.hasStatusBars() && client.player.getArmor() > 0 && all > 10) {
            y -= 0;
        }
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        context.setShaderColor(1.0F, 1.0F, 1.0F, bright);
        float have = shown / 10.0F, share = shown / Math.max(1, DeepClient.most);
        for (int i = 0; i < all; i++) {
            float in = MathHelper.clamp(have - i, 0.0F, 1.0F);
            int step = in <= 0.02F ? 0 : 1 + Math.min(3, (int)(in * 4.0F));
            int row = i / 10, dy = 0;
            // near the end they tremble; and whichever is being emptied does so always
            if (share < 0.15F || step > 0 && step < 4 && DeepClient.inWater()) {
                dy = (DeepClient.age / 3 + i * 5) % 7 == 0 ? 1 : 0;
            }
            piece(context, x - i % 10 * 8, y - row * 9 + dy, step * 9, 0, 9, 9);
        }
        context.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    /** At the side, while one sits in the bell: the chain with its layers, how far the hull bears, where there is a buoy, and where one hangs. */
    private static void gauge(DrawContext context, MinecraftClient client, BellEntity bell, int w, int h, float delta) {
        int x = w - 20, top = h / 2 - 62, long_ = 124, deepest = Deep.LAYER * Deep.LAYERS;
        float a = MathHelper.clamp(rode / 20.0F, 0.0F, 1.0F);
        int alpha = (int)(a * 255.0F);
        if (alpha < 8) {
            return;
        }
        int[] tones = {0x37A79C, 0x1D6794, 0x142C5C, 0x7D8E9A, 0x07080C};
        context.fill(x - 3, top - 2, x + 4, top + long_ + 2, (int)(a * 120.0F) << 24 | 0x0A0F1C);
        for (int i = 0; i < Deep.LAYERS; i++) {
            int y0 = top + long_ * i / Deep.LAYERS, y1 = top + long_ * (i + 1) / Deep.LAYERS;
            context.fill(x - 1, y0, x + 2, y1, alpha << 24 | tones[i]);
            context.fill(x - 3, y1 - 1, x + 4, y1, alpha << 24 | 0xC6A354);
        }
        int limit = top + long_ * bell.bottom() / deepest;
        if (bell.bottom() < deepest) {
            context.fill(x - 1, limit, x + 2, top + long_, alpha << 24 | 0x16202C);
            context.fill(x - 4, limit - 1, x + 5, limit + 1, alpha << 24 | 0xC0392B);
        }
        RenderSystem.enableBlend();
        context.setShaderColor(1.0F, 1.0F, 1.0F, a);
        for (int y : DeepClient.BUOYS) {
            if (y > 0) {
                piece(context, x + 1, top + long_ * MathHelper.clamp(Deep.SURFACE - y, 0, deepest) / deepest - 3, 54, 0, 7, 7);
            }
        }
        double y = MathHelper.lerp(delta, bell.prevY, bell.getY());
        float at = MathHelper.clamp((float)(Deep.SURFACE - y) / deepest, 0.0F, 1.0F);
        piece(context, x - 13, top + Math.round(long_ * at) - 5, 64, 0, 10, 11);
        context.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        float numbers = Forgetting.numbers();
        if (numbers < 0.95F) {
            String deep = Integer.toString(Math.max(0, Deep.depth(y)));
            deep = Forgetting.blur(deep, 0.0F, numbers, 3);
            context.drawTextWithShadow(client.textRenderer, deep, x - 16 - client.textRenderer.getWidth(deep), top + Math.round(long_ * at) - 3, (int)(a * (1.0F - numbers) * 255.0F) << 24 | 0xF2E6C0);
        }
        // for the first while one is told what does what; not over a board or a pocket that is open
        if (rode < 260 && bell.at(0) == client.player && client.currentScreen == null) {
            float s = MathHelper.clamp(rode / 20.0F, 0.0F, 1.0F) * MathHelper.clamp((260 - rode) / 30.0F, 0.0F, 1.0F);
            int c = (int)(s * 255.0F);
            if (c > 8) {
                Text text = Text.translatable("hud.dreamrift.deep_bell", client.options.forwardKey.getBoundKeyLocalizedText(), client.options.backKey.getBoundKeyLocalizedText(), client.options.jumpKey.getBoundKeyLocalizedText(),
                    client.options.inventoryKey.getBoundKeyLocalizedText());
                java.util.List<net.minecraft.text.OrderedText> lines = client.textRenderer.wrapLines(text, Math.min(220, w - 80));
                int y0 = h - 64 - lines.size() * 10;
                for (net.minecraft.text.OrderedText line : lines) {
                    context.drawTextWithShadow(client.textRenderer, line, (w - client.textRenderer.getWidth(line)) / 2, y0, c << 24 | 0xFFFFFF);
                    y0 += 10;
                }
            }
        }
    }

    /** What has just been forgotten is named, long enough to be read, and then the name goes too. */
    private static void word(DrawContext context, MinecraftClient client, int w, int h, float delta) {
        if (wordFor <= 0 || word < 0) {
            return;
        }
        float t = 1.0F - (wordFor - delta) / 110.0F, a = MathHelper.clamp(t * 8.0F, 0.0F, 1.0F) * MathHelper.clamp((1.0F - t) * 2.2F, 0.0F, 1.0F);
        int alpha = (int)(a * 230.0F);
        if (alpha < 8) {
            return;
        }
        String name = Text.translatable("memory.dreamrift.deep." + word).getString();
        MutableText text = Text.translatable("hud.dreamrift.deep_forgot", Forgetting.blur(name, MathHelper.clamp((t - 0.42F) * 2.2F, 0.0F, 1.0F), 0.0F, 91));
        context.getMatrices().push();
        context.getMatrices().translate(w / 2.0F, h * 0.36F - t * 10.0F, 0.0F);
        context.getMatrices().scale(1.6F, 1.6F, 1.0F);
        context.drawCenteredTextWithShadow(client.textRenderer, text, 0, 0, alpha << 24 | 0xFFFFFF);
        context.getMatrices().pop();
    }

    /** What the camera will take: the middle of what one sees, between four corners. */
    private static void finder(DrawContext context, int w, int h) {
        double shown = PhotoLab.shown;
        int high = (int)Math.round(h * Math.min(1.0, PhotoLab.TALL / shown)), wide = Math.min(w, high * 4 / 3);
        high = wide * 3 / 4;
        int x0 = (w - wide) / 2, y0 = (h - high) / 2, x1 = x0 + wide, y1 = y0 + high, dark = 0xE60B0A0C;
        context.fill(0, 0, w, y0, dark);
        context.fill(0, y1, w, h, dark);
        context.fill(0, y0, x0, y1, dark);
        context.fill(x1, y0, w, y1, dark);
        int c = 0x90F2E6C0, l = 12;
        for (int i = 0; i < 4; i++) {
            int x = i % 2 == 0 ? x0 + 5 : x1 - 6, y = i < 2 ? y0 + 5 : y1 - 6, dx = i % 2 == 0 ? 1 : -1, dy = i < 2 ? 1 : -1;
            context.fill(Math.min(x, x + dx * l), y, Math.max(x, x + dx * l) + 1, y + 1, c);
            context.fill(x, Math.min(y, y + dy * l), x + 1, Math.max(y, y + dy * l) + 1, c);
        }
        context.fill(w / 2 - 3, h / 2, w / 2 + 4, h / 2 + 1, 0x60F2E6C0);
        context.fill(w / 2, h / 2 - 3, w / 2 + 1, h / 2 + 4, 0x60F2E6C0);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        context.setShaderColor(0.0F, 0.0F, 0.0F, 0.5F);
        context.drawTexture(VIGNETTE, x0, y0, 0.0F, 0.0F, wide, high, wide, high);
        context.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    /** The haze: the colour of the water one goes into, with something slow moving in it. */
    public static void haze(DrawContext context, int w, int h, float a, boolean water, float delta) {
        if (a <= 0.003F) {
            return;
        }
        int alpha = (int)(MathHelper.clamp(a * 1.15F, 0.0F, 1.0F) * 255.0F);
        int up = water ? 0x2E8C8A : 0xD8B878, down = water ? 0x0C3A52 : 0x7A5A3C;
        context.fillGradient(0, 0, w, h, alpha << 24 | up, alpha << 24 | down);
        context.draw();
        if (DeepConfig.sway) {
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(com.mojang.blaze3d.platform.GlStateManager.SrcFactor.SRC_ALPHA, com.mojang.blaze3d.platform.GlStateManager.DstFactor.ONE);
            float t = System.currentTimeMillis() % 600000L / 50.0F;
            for (int i = 0; i < 2; i++) {
                context.setShaderColor(water ? 0.55F : 1.0F, water ? 0.95F : 0.86F, water ? 0.90F : 0.60F, a * a * (i == 0 ? 0.20F : 0.13F));
                int size = i == 0 ? 256 : 384;
                float u = t * (i == 0 ? 0.21F : -0.13F), v = -t * (i == 0 ? 0.33F : 0.22F);
                context.drawTexture(HAZE, 0, 0, 0, u, v, w, h, size, size);
            }
            context.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.defaultBlendFunc();
        }
    }
}
