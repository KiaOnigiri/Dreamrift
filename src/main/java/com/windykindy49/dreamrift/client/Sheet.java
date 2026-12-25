package com.windykindy49.dreamrift.client;

import com.windykindy49.dreamrift.client.seam.Seam;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.BookScreen;
import net.minecraft.text.MutableText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Text;

/** A sheet of paper with something written on it, read as a written book of the game is: a letter out of a bottle, a board of orders, a shard of memory. */
public final class Sheet implements BookScreen.Contents {
    /** How wide a page of a written book is, and how many lines it has. */
    private static final int WIDE = 114, LINES = 14;
    private static List<Text> waits;
    private final List<StringVisitable> pages = new ArrayList<>();

    private Sheet(List<Text> lines) {
        MinecraftClient client = MinecraftClient.getInstance();
        MutableText page = null;
        int used = 0;
        for (Text line : lines) {
            int takes = Math.max(1, client.textRenderer.wrapLines(line, WIDE).size());
            if (page != null && used + takes > LINES) {
                this.pages.add(page);
                page = null;
                used = 0;
            }
            page = page == null ? Text.empty().append(line) : page.append("\n").append(line);
            used += takes;
        }
        if (page != null) {
            this.pages.add(page);
        }
    }

    public static void init() {
        // (never over the lids, nor over what the player has open: it waits for its turn)
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world == null || client.player == null) {
                waits = null;
            } else if (waits != null && client.currentScreen == null && !Seam.busy()) {
                client.setScreen(new BookScreen(new Sheet(waits)));
                waits = null;
            }
        });
    }

    static void lay(List<Text> lines) {
        waits = lines;
    }

    @Override
    public int getPageCount() {
        return this.pages.size();
    }

    @Override
    public StringVisitable getPageUnchecked(int index) {
        return this.pages.get(index);
    }
}
