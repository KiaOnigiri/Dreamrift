package com.windykindy49.dreamrift;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.text.Text;

/** Everything the mod says in the chat and over the hotbar, shown in the real chat and over the real hotbar and measured there. Never shipped. */
final class DevWords {
    /** What a small window leaves for a line over the hotbar: 854 pixels at the size the game takes by itself. */
    private static final int WIDE = 420;
    private static final int LINES = 11;
    private static final List<String> SAID = new ArrayList<>();
    private static int at = -40, sheet;

    private DevWords() {
    }

    private static List<String> read(MinecraftClient client, String language) {
        List<String> out = new ArrayList<>();
        try (InputStreamReader in = new InputStreamReader(DevWords.class.getResourceAsStream("/assets/dreamrift/lang/" + language + ".json"), StandardCharsets.UTF_8)) {
            JsonObject all = JsonParser.parseReader(in).getAsJsonObject();
            for (String key : all.keySet()) {
                if (key.startsWith("message.") || key.startsWith("place.") || key.startsWith("omen.") || key.startsWith("diary.")) {
                    String words = String.format(all.get(key).getAsString().replaceAll("%(\\d+\\$)?d", "%$1s"), "Steve", "3", "7", "12", "4");
                    int width = client.textRenderer.getWidth(words);
                    if (width > WIDE) {
                        Dreamrift.LOG.info("WORDS {} {} {} {}", language, width, key, words);
                    }
                    out.add(words);
                }
            }
        } catch (Exception e) {
            Dreamrift.LOG.error("WORDS cannot be read", e);
        }
        return out;
    }

    static void tick(MinecraftClient client) {
        if (++at < 0) {
            return;
        }
        if (at == 0) {
            read(client, "en_us");
            SAID.addAll(read(client, client.options.language.startsWith("ru") ? "ru_ru" : "en_us"));
            Dreamrift.LOG.info("WORDS all measured, {} lines", SAID.size());
        }
        client.options.hudHidden = false;
        if (client.currentScreen != null) {
            client.setScreen(null);
        }
        int phase = at % 12;
        int from = sheet * LINES;
        if (from >= SAID.size()) {
            client.scheduleStop();
            return;
        }
        if (phase == 0) {
            client.inGameHud.getChatHud().clear(false);
            String longest = "";
            for (int i = from; i < Math.min(SAID.size(), from + LINES); i++) {
                client.inGameHud.getChatHud().addMessage(Text.literal(SAID.get(i)));
                int width = client.textRenderer.getWidth(SAID.get(i));
                if (width <= WIDE && width > client.textRenderer.getWidth(longest)) {
                    longest = SAID.get(i);
                }
            }
            client.inGameHud.setOverlayMessage(Text.literal(longest), false);
        } else if (phase == 8) {
            ScreenshotRecorder.saveScreenshot(client.runDirectory, String.format("shot_%03d_%05d.png", sheet, sheet), client.getFramebuffer(), text -> { });
        } else if (phase == 11) {
            sheet++;
        }
    }
}
