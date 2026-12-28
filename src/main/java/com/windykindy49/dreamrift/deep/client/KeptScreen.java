package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.net.DeepNet;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** One has died in a dream, and one thing is in one's hand yet: which? It cannot be put off, as little as waking can. */
public final class KeptScreen extends Screen {
    private static final Identifier SHEET = DeepClient.picture("gui/deep_kept");
    private static final int WIDE = 188, HIGH = 86, STEP = 20, ROW = 8;
    /** What is still to be asked, and how long till then: not before one has come to. */
    private static List<ItemStack> waits = List.of();
    private static int in;
    private final List<ItemStack> among;
    private boolean said;

    private KeptScreen(List<ItemStack> among) {
        super(Text.translatable("screen.dreamrift.deep_kept"));
        this.among = among;
    }

    static void ask(List<ItemStack> among) {
        waits = among;
        in = 70;
    }

    static void tick(MinecraftClient client) {
        if (client.world == null) {
            waits = List.of();
        } else if (!waits.isEmpty() && client.player != null && client.player.isAlive() && (in = Math.max(0, in - 1)) == 0 && client.currentScreen == null && client.getOverlay() == null && !client.player.isSleeping()) {
            client.setScreen(new KeptScreen(waits));
            waits = List.of();
        }
    }

    private int x() {
        return (this.width - WIDE) / 2;
    }

    private int y() {
        return (this.height - HIGH) / 2;
    }

    private int slotX(int i) {
        int row = i / ROW, there = Math.min(ROW, this.among.size() - row * ROW);
        return this.x() + (WIDE - there * STEP) / 2 + i % ROW * STEP;
    }

    private int slotY(int i) {
        int rows = (this.among.size() + ROW - 1) / ROW;
        return this.y() + 22 + (rows == 1 ? 10 : 0) + i / ROW * STEP;
    }

    private int over(double mx, double my) {
        for (int i = 0; i < Math.min(this.among.size(), ROW * 2); i++) {
            if (mx >= this.slotX(i) && mx < this.slotX(i) + STEP && my >= this.slotY(i) && my < this.slotY(i) + STEP) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    /** Whoever dies meanwhile, or is shown something else, has not said it yet: they are asked again as soon as nothing is in the way. */
    @Override
    public void removed() {
        if (!this.said) {
            waits = this.among;
            in = 40;
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        int x = this.x(), y = this.y(), hot = this.over(mouseX, mouseY);
        context.drawTexture(SHEET, x, y, 0, 0.0F, 0.0F, WIDE, HIGH, 256, 128);
        context.drawText(this.textRenderer, this.title, x + (WIDE - this.textRenderer.getWidth(this.title)) / 2, y + 8, 0x3A4454, false);
        boolean found = false;
        for (int i = 0; i < Math.min(this.among.size(), ROW * 2); i++) {
            ItemStack s = this.among.get(i);
            found |= s.isIn(DeepThings.FOUND);
            context.drawTexture(SHEET, this.slotX(i), this.slotY(i), 0, 192.0F, i == hot ? 24.0F : 0.0F, STEP, STEP, 256, 128);
            context.drawItem(s, this.slotX(i) + 2, this.slotY(i) + 2);
            context.drawItemInSlot(this.textRenderer, s, this.slotX(i) + 2, this.slotY(i) + 2);
        }
        Text rest = Text.translatable(found ? "screen.dreamrift.deep_kept.rest" : "screen.dreamrift.deep_kept.gone");
        context.drawText(this.textRenderer, rest, x + (WIDE - this.textRenderer.getWidth(rest)) / 2, y + HIGH - 15, 0x6A7688, false);
        super.render(context, mouseX, mouseY, delta);
        if (hot >= 0) {
            context.drawItemTooltip(this.textRenderer, this.among.get(hot), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int i = this.over(mx, my);
        if (i >= 0) {
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeVarInt(i);
            ClientPlayNetworking.send(DeepNet.KEEP, buf);
            this.said = true;
            this.close();
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    /** For the pictures. */
    public static Screen shown(List<ItemStack> among) {
        KeptScreen s = new KeptScreen(among);
        s.said = true;
        return s;
    }
}
