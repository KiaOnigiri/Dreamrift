package com.windykindy49.dreamrift.hotel.client;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import org.joml.Matrix4f;

/** Words on a screen, always of the size the game writes in, on whole pixels. What is longer than its room goes to and fro in it, as it does on the game's own buttons. */
public final class Words {
    private Words() {
    }

    /** Writes a line into so much room. align: -1 from the left, 0 about the middle, 1 up to the right. */
    public static void line(DrawContext c, TextRenderer font, Text text, int x, int y, int room, int align, int color, boolean shadow) {
        int w = font.getWidth(text), wide = Math.min(w, room), left = align < 0 ? x : align == 0 ? x - wide / 2 : x - wide;
        if (w <= room) {
            c.drawText(font, text, left, y, color, shadow);
            return;
        }
        // (the pace is that of the game's buttons)
        int over = w - room;
        double t = Util.getMeasuringTimeMs() / 1000.0 / Math.max(over * 0.5, 3.0);
        int gone = (int)((Math.sin(Math.PI / 2.0 * Math.cos(Math.PI * 2.0 * t)) / 2.0 + 0.5) * over);
        // (what is cut off is told in pixels of the whole screen, wherever the drawing has been moved to)
        Matrix4f at = c.getMatrices().peek().getPositionMatrix();
        int dx = Math.round(at.m30()), dy = Math.round(at.m31());
        c.enableScissor(left + dx, y - 1 + dy, left + room + dx, y + 10 + dy);
        c.drawText(font, text, left - gone, y, color, shadow);
        c.disableScissor();
    }
}
