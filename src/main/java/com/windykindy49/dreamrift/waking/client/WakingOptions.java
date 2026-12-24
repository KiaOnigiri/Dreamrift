package com.windykindy49.dreamrift.waking.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.windykindy49.dreamrift.Dreamrift;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;

/**
 * What one may switch off for one's own eyes, in config/dreamrift-waking.json: the picture coming apart at the seams, one's lids coming down, and the paling
 * of a dream that stands still. All of them also give way to the game's own slider for distortion: at nought there is only a soft change of one picture for the other.
 */
public final class WakingOptions {
    public static boolean seams = true, pale = true, lids = true;

    private WakingOptions() {
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("dreamrift-waking.json");
    }

    static void load() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try {
            if (Files.exists(file())) {
                try (Reader in = Files.newBufferedReader(file())) {
                    JsonObject json = gson.fromJson(in, JsonObject.class);
                    seams = json == null || !json.has("seams") || json.get("seams").getAsBoolean();
                    pale = json == null || !json.has("pale") || json.get("pale").getAsBoolean();
                    lids = json == null || !json.has("lids") || json.get("lids").getAsBoolean();
                }
                return;
            }
            JsonObject json = new JsonObject();
            json.addProperty("_about", "For your own eyes only. seams: the picture comes apart at the seams when a false morning is seen through (false: it fades). pale: the dream pales while it stands still. lids: when one blinks the lids are seen (false: it grows dark and light). The game's slider Distortion Effects at 0 switches all of them off as well.");
            json.addProperty("seams", true);
            json.addProperty("pale", true);
            json.addProperty("lids", true);
            Files.createDirectories(file().getParent());
            try (Writer out = Files.newBufferedWriter(file())) {
                gson.toJson(json, out);
            }
        } catch (Exception e) {
            Dreamrift.LOG.warn("config/dreamrift-waking.json could not be read or written", e);
        }
    }

    private static boolean calm() {
        return MinecraftClient.getInstance().options.getDistortionEffectScale().getValue() < 0.02;
    }

    static boolean seams() {
        return seams && !calm();
    }

    static boolean lids() {
        return lids && !calm();
    }

    static boolean pale() {
        return pale && !calm();
    }
}
