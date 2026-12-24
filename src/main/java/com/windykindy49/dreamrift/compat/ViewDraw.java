package com.windykindy49.dreamrift.compat;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.deep.Ferry;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** The words under a view, drawn the same in each of the mods that show recipes: wrapped to its width, three lines at the most. */
public final class ViewDraw {
    private static final Identifier BENCH = Dreamrift.id("textures/gui/deep_ferry.png");

    private ViewDraw() {
    }

    /** A part of the diving bell is no thing one could hold: its picture off the Ferrywoman's bench stands where a thing made would, with its left top at (x, y). */
    public static void part(DrawContext context, Views.View view, int x, int y) {
        for (int i = 0; view.kind() == Views.Kind.DEEP_BELL && i < Ferry.PARTS.length; i++) {
            if (view.id().getPath().endsWith("deep_bell_" + Ferry.PARTS[i].id())) {
                context.drawTexture(BENCH, x, y, 0, 284.0F + i * 16, 64.0F, 16, 16, 512, 256);
            }
        }
    }

    /** Draws the words of a view with its left top at (x, y) of whatever the mod is drawing into. */
    public static void notes(DrawContext context, Views.View view, int x, int y, int colour) {
        TextRenderer font = MinecraftClient.getInstance().textRenderer;
        int line = 0;
        for (Text note : view.notes()) {
            List<OrderedText> wrapped = font.wrapLines(note, Views.WIDTH - 2);
            for (OrderedText part : wrapped) {
                if (line >= Views.NOTE_LINES) {
                    return;
                }
                context.drawText(font, part, x + 1, y + Views.NOTES_Y + line * Views.NOTE_LINE, colour, false);
                line++;
            }
        }
    }

    /** The whole of the words, for a tooltip, where three lines were not enough for them. */
    public static boolean cut(Views.View view) {
        TextRenderer font = MinecraftClient.getInstance().textRenderer;
        int lines = 0;
        for (Text note : view.notes()) {
            lines += font.wrapLines(note, Views.WIDTH - 2).size();
        }
        return lines > Views.NOTE_LINES;
    }
}
