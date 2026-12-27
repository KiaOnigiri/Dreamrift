package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.deep.net.DeepNet;
import com.windykindy49.dreamrift.deep.vigil.Murmur;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.screen.narration.NarrationPart;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** He listens at the other end of the thread: seven rounds on it, and in each of them something one could say. One says one of them, and that is all for a week. */
public final class TinScreen extends Screen {
    private static final Identifier SHEET = DeepClient.picture("gui/deep_tin");
    private static final int WIDE = 204, HIGH = 74, ROUND = 24, STEP = 28, LEFT = 6, TOP = 22;
    /** Which rounds belong together: the weather, the moon, the night on the plane. */
    private static final int[][] GROUPS = {{0, 3}, {3, 5}, {5, 7}};
    private static final String[] WORDS = {"weather", "moon", "night"};
    private int age;

    public TinScreen() {
        super(Text.translatable("screen.dreamrift.deep_tin"));
    }

    private int x() {
        return (this.width - WIDE) / 2;
    }

    private int y() {
        return (this.height - HIGH) / 2;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void tick() {
        this.age++;
    }

    private int over(double mx, double my) {
        for (int i = 0; i < Murmur.ALL; i++) {
            double dx = mx - (this.x() + LEFT + i * STEP + ROUND / 2.0), dy = my - (this.y() + TOP + ROUND / 2.0);
            if (dx * dx + dy * dy < 12.5 * 12.5) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        int x = this.x(), y = this.y(), hot = this.over(mouseX, mouseY);
        context.drawTexture(SHEET, x, y, 0, 0.0F, 0.0F, WIDE, HIGH, 256, 128);
        context.drawText(this.textRenderer, this.title, x + (WIDE - this.textRenderer.getWidth(this.title)) / 2, y + 7, 0xC8DCE8, false);
        for (int i = 0; i < Murmur.ALL; i++) {
            int cx = x + LEFT + i * STEP, cy = y + TOP + (i == hot ? 0 : (int)Math.round(Math.sin((this.age + delta) * 0.06 + i * 0.9)));
            context.drawTexture(SHEET, cx, cy, 0, 208.0F, i == hot ? 26.0F : 0.0F, ROUND, ROUND, 256, 128);
            context.drawTexture(SHEET, cx + 4, cy + 4, 0, i * 16.0F, 80.0F, 16, 16, 256, 128);
        }
        for (int g = 0; g < GROUPS.length; g++) {
            Text word = hot >= GROUPS[g][0] && hot < GROUPS[g][1] ? Text.translatable("screen.dreamrift.deep_tin." + hot) : Text.translatable("screen.dreamrift.deep_tin." + WORDS[g]);
            int from = x + LEFT + GROUPS[g][0] * STEP, to = x + LEFT + (GROUPS[g][1] - 1) * STEP + ROUND, w = this.textRenderer.getWidth(word);
            boolean lit = hot >= GROUPS[g][0] && hot < GROUPS[g][1];
            context.drawText(this.textRenderer, word, (from + to - w) / 2, y + 54, lit ? 0xFFE7A8 : 0x6E86A4, false);
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int i = this.over(mx, my);
        if (i >= 0) {
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeVarInt(i);
            ClientPlayNetworking.send(DeepNet.SAY, buf);
            this.close();
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (this.client != null && this.client.options.inventoryKey.matchesKey(key, scan)) {
            this.close();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    protected void addScreenNarrations(NarrationMessageBuilder builder) {
        builder.put(NarrationPart.TITLE, this.title);
    }
}
