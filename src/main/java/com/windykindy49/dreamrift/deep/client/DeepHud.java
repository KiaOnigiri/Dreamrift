package com.windykindy49.dreamrift.deep.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepConfig;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.White;
import com.windykindy49.dreamrift.deep.block.BottomBlocks;
import com.windykindy49.dreamrift.deep.entity.BellEntity;
import com.windykindy49.dreamrift.deep.entity.InsomniaEntity;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** What the deep draws over the game: how much is remembered, where the bell hangs, the finder of the camera, and the haze. */
public final class DeepHud {
    private static final Identifier SHEET = DeepClient.picture("gui/deep_hud"), HAZE = DeepClient.picture("environment/deep_skin"), VIGNETTE = DeepClient.picture("gui/drowsy_vignette"), LID = DeepClient.picture("gui/deep_eye");
    private static int most, grew, rode, here;
    private static float shown = 100.0F, bright;
    /** The sleepless one, if she is about; which of the bells of the lullaby one stands by, or -1, and for how long. */
    private static InsomniaEntity she;
    private static int sign = -1, by;

    private DeepHud() {
    }

    static void init() {
        HudRenderCallback.EVENT.register(DeepHud::render);
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || !DeepClient.here()) {
                most = grew = here = by = 0;
                she = null;
                sign = -1;
                return;
            }
            if (DeepClient.age % 5 == 0) {
                look(client);
            }
            by = sign < 0 ? 0 : by + 1;
            // there is room for more than there was: the bubble that has come is seen to come (what one has had for long is only told anew when one comes in)
            grew = ++here > 60 && DeepClient.most > most ? 90 : Math.max(0, grew - 1);
            most = DeepClient.most;
            shown += (DeepClient.memory - shown) * 0.12F;
            boolean needed = grew > 0 || sign >= 0 || DeepClient.inWater() || DeepClient.memory < DeepClient.most;
            bright = MathHelper.clamp(bright + (needed ? 0.06F : -0.02F), 0.0F, 1.0F);
            rode = DeepClient.bell() != null ? rode + 1 : 0;
        });
    }

    /** What is near by down there: she, and one of the seven bells. */
    private static void look(MinecraftClient client) {
        she = null;
        int was = sign;
        sign = -1;
        Vec3d eye = client.player.getEyePos();
        if (!White.golden(eye.y)) {
            return;
        }
        for (InsomniaEntity e : client.world.getEntitiesByClass(InsomniaEntity.class, client.player.getBoundingBox().expand(110.0), e -> !e.isRemoved())) {
            she = e;
        }
        double near = 4.2 * 4.2;
        for (BlockPos p : BlockPos.iterate(BlockPos.ofFloored(eye).add(-4, -4, -4), BlockPos.ofFloored(eye).add(4, 4, 4))) {
            BlockState s = client.world.getBlockState(p);
            if (s.isOf(DeepThings.LULLABY_BELL) && p.getSquaredDistance(eye) < near) {
                near = p.getSquaredDistance(eye);
                sign = s.get(BottomBlocks.LullabyBell.SIGN);
            }
        }
        if (sign != was) {
            by = 0;
        }
    }

    /** She who does not let him sleep, or null if she is not about. */
    static InsomniaEntity she() {
        return she == null || she.isRemoved() ? null : she;
    }

    /** An eye at the left of a bar that hangs there, as far open as his is. Near the end it does not hold still. */
    public static void lid(DrawContext context, int x, int y) {
        InsomniaEntity e = she();
        float open = e == null ? 0.0F : e.open();
        int step = MathHelper.clamp(Math.round(open * 8.0F), 0, 8), column = step >= 7 && DeepClient.age / 4 % 2 == 0 ? 24 : 0;
        int dx = open > 0.8F && DeepClient.age % 3 == 0 ? 1 : 0;
        RenderSystem.enableBlend();
        context.drawTexture(LID, x - 27 + dx, y - 5, 0, column, step * 14.0F, 22, 13, 64, 128);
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
        }
        float blinds = DeepClient.here() ? LidRenderer.blinds(delta) : 0.0F;
        if (blinds > 0.0F) {
            // when he is all but awake there is nothing but light
            float beat = 0.86F + 0.14F * MathHelper.sin((DeepClient.age + delta) * 0.35F), a = blinds * blinds * (client.options.getHideLightningFlashes().getValue() ? 0.40F : 0.72F * beat);
            context.fillGradient(0, 0, w, h, (int)(a * 255.0F) << 24 | 0xFFF6DC, (int)(a * 200.0F) << 24 | 0xFFE9BC);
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
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        context.setShaderColor(1.0F, 1.0F, 1.0F, bright);
        float have = shown / 10.0F, share = shown / Math.max(1, DeepClient.most);
        // by a bell with the sign of a layer that bubble moves which was given there: in the row they hang in the order in which one came down
        int stirs = -1;
        if (sign >= 0 && DeepClient.gift(sign)) {
            stirs = 10;
            for (int i = 0; i < sign; i++) {
                stirs += DeepClient.gift(i) ? 1 : 0;
            }
        }
        for (int i = 0; i < all; i++) {
            float in = MathHelper.clamp(have - i, 0.0F, 1.0F);
            int step = in <= 0.02F ? 0 : 1 + Math.min(3, (int)(in * 4.0F));
            int row = i / 10, dy = 0;
            // near the end they tremble; and whichever is being emptied does so always
            if (share < 0.15F || step > 0 && step < 4 && DeepClient.inWater()) {
                dy = (DeepClient.age / 3 + i * 5) % 7 == 0 ? 1 : 0;
            }
            if (i == all - 1 && grew > 0) {
                float t = (90 - grew + MinecraftClient.getInstance().getTickDelta()) / 90.0F;
                if (t < 0.12F) {
                    continue;
                }
                // it comes up from below, a little too far, and settles; and shines while it is new
                dy = Math.round(9.0F * (1.0F - t) * (1.0F - t) * MathHelper.cos((t - 0.12F) * 16.0F));
                float glow = 1.0F + 0.8F * (1.0F - t) * MathHelper.abs(MathHelper.sin(t * 12.0F));
                context.setShaderColor(glow, glow, glow, bright);
            }
            if (i == stirs) {
                float t = by + DeepClient.delta(), glow = 1.25F + 0.35F * MathHelper.sin(t * 0.30F);
                dy = -Math.round(1.5F + 1.5F * MathHelper.sin(t * 0.42F));
                context.setShaderColor(glow, glow * 0.96F, glow * 0.80F, bright);
            }
            piece(context, x - i % 10 * 8, y - row * 9 + dy, step * 9, 0, 9, 9);
            if (i == stirs) {
                context.setShaderColor(1.0F, 1.0F, 1.0F, bright);
            }
        }
        context.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    /** At the side, while one sits in the bell: the chain with its layers, how far the hull bears, where there is a buoy, and where one hangs. */
    private static void gauge(DrawContext context, MinecraftClient client, BellEntity bell, int w, int h, float delta) {
        int x = w - 20, top = h / 2 - 62, long_ = 124, deepest = Deep.END, layers = Deep.END / Deep.LAYER;
        float a = MathHelper.clamp(rode / 20.0F, 0.0F, 1.0F);
        int alpha = (int)(a * 255.0F);
        if (alpha < 8) {
            return;
        }
        int[] tones = {0x37A79C, 0x1D6794, 0x142C5C, 0x7D8E9A, 0x07080C, 0xDCDFDE};
        context.fill(x - 3, top - 2, x + 4, top + long_ + 2, (int)(a * 120.0F) << 24 | 0x0A0F1C);
        for (int i = 0; i < layers; i++) {
            int y0 = top + long_ * i / layers, y1 = top + long_ * (i + 1) / layers;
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
