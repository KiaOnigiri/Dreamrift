package com.windykindy49.dreamrift.waking.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.waking.WakingNet;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.screen.narration.NarrationPart;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** The sheet that lay on the table, held up to be read. What stands on it is in the hand that leans the other way. */
public final class NoteScreen extends Screen {
    private static final Identifier SHEET = Dreamrift.id("textures/gui/waking_note.png");
    /** How wide the sheet is, how far from its edge the writing stands, and from one line to the next. */
    private static final int WIDE = 176, EDGE = 18, LINE = 11, LEAST = 118;
    private final List<Text> says;
    private List<String> lines = List.of();
    private int left, top, high, wide;

    public NoteScreen(List<Text> says) {
        super(Text.translatable("note.dreamrift.title"));
        this.says = says;
    }

    static void listen() {
        ClientPlayNetworking.registerGlobalReceiver(WakingNet.NOTE, (client, handler, buf, sender) -> {
            List<Text> lines = buf.readCollection(ArrayList::new, PacketByteBuf::readText);
            client.execute(() -> client.setScreen(new NoteScreen(lines)));
        });
    }

    @Override
    protected void init() {
        // (a long note is written on a wider sheet: it never runs over the edge of the screen)
        this.wide = WIDE;
        this.lay();
        while (this.high > this.height - 12 && this.wide + 30 <= this.width - 12) {
            this.wide += 30;
            this.lay();
        }
        this.left = (this.width - this.wide) / 2;
        this.top = (this.height - this.high) / 2;
    }

    private void lay() {
        List<String> out = new ArrayList<>();
        for (Text line : this.says) {
            if (!out.isEmpty()) {
                out.add("");
            }
            out.addAll(TalkScreen.wrapped(this.textRenderer, line, this.wide - EDGE * 2 - 4));
        }
        this.lines = out;
        int tall = 0;
        for (String l : out) {
            tall += l.isEmpty() ? LINE / 2 : LINE;
        }
        this.high = Math.max(LEAST, tall + EDGE * 2 + 8);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        context.drawNineSlicedTexture(SHEET, this.left, this.top, this.wide, this.high, 20, 20, 64, 64, 0, 0);
        int y = this.top + EDGE + 4;
        for (String l : this.lines) {
            if (l.isEmpty()) {
                y += LINE / 2;
                continue;
            }
            TalkScreen.his(context, this.textRenderer, List.of(l), this.left + EDGE, y, l.length(), 0xFF000000 | TalkScreen.HIS);
            y += LINE;
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        this.close();
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (this.client != null && this.client.options.inventoryKey.matchesKey(key, scan)) {
            this.close();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    protected void addElementNarrations(NarrationMessageBuilder builder) {
        super.addElementNarrations(builder);
        builder.put(NarrationPart.HINT, Text.literal(String.join("\n", this.lines)));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
