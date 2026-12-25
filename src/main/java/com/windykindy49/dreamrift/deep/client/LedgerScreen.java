package com.windykindy49.dreamrift.deep.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** The book of the office in the Forest of Anchors: the number of a chain, whose dream is on it, and what is dreamt there. One line has been torn out; it is there again, in another hand, once that dream is back. */
final class LedgerScreen extends Screen {
    private static final Identifier SHEET = DeepClient.picture("gui/deep_ledger");
    static final int WIDE = 292, HIGH = 180, PAGE = 128, ROW = 20, TOP = 28, ROWS = 7;
    /** The numbers of the chains, as they stand in the book. */
    static final int[] NUMBERS = {12, 48, 73, 102, 131, 160, 188, 1, 207, 214, 236, 251, 263, 299};
    static final int TORN = 7, OWN = 8;
    private final String owner;
    private final boolean moored;

    LedgerScreen(String owner, boolean moored) {
        super(Text.translatable("screen.dreamrift.deep_ledger"));
        this.owner = owner;
        this.moored = moored;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        int x = (this.width - WIDE) / 2, y = (this.height - HIGH) / 2;
        context.drawTexture(SHEET, x, y, 0, 0.0F, 0.0F, WIDE, HIGH, 512, 256);
        for (int side = 0; side < 2; side++) {
            int px = x + (side == 0 ? 13 : 151);
            context.drawText(this.textRenderer, Text.translatable("screen.dreamrift.deep_ledger.head." + side), px + 27, y + 14, 0x6E4A34, false);
            for (int row = 0; row < ROWS; row++) {
                int i = side * ROWS + row, py = y + TOP + row * ROW;
                boolean torn = i == TORN && !this.moored;
                if (torn) {
                    context.drawTexture(SHEET, px - 1, py - 2, 0, 292.0F, 0.0F, PAGE + 2, ROW, 512, 256);
                }
                int ink = i == TORN ? 0x2C4C86 : i == OWN ? 0x7A2A1E : 0x3E2E22, faint = i == TORN ? 0x5C78A8 : 0x86705A;
                String number = Integer.toString(NUMBERS[i]);
                context.drawText(this.textRenderer, number, px + 20 - this.textRenderer.getWidth(number), py + 1, faint, false);
                if (torn) {
                    continue;
                }
                Text who = i == OWN ? Text.literal(this.owner) : Text.translatable("ledger.dreamrift.deep.who." + i);
                context.drawText(this.textRenderer, this.textRenderer.trimToWidth(who.getString(), PAGE - 28), px + 27, py - 1, ink, false);
                context.drawText(this.textRenderer, this.textRenderer.trimToWidth(Text.translatable("ledger.dreamrift.deep.what." + i).getString(), PAGE - 28), px + 27, py + 8, faint, false);
            }
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        this.close();
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (this.client != null && this.client.options.inventoryKey.matchesKey(key, scan)) {
            this.close();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
