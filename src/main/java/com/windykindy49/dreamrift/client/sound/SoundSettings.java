package com.windykindy49.dreamrift.client.sound;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.windykindy49.dreamrift.Dreamrift;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** What a listener may turn off, in config/dreamrift-sound.json: read once, when the game starts. How loud things are is the game's own sliders: air and far things go by "Ambient", music by "Music". */
public final class SoundSettings {
    /** Whether dreams, the crypt and the plane answer to sounds: echo, and the dullness of the plane. */
    public static boolean echo = true;
    /** Whether the mod plays its own music in its own places. Off: the music of the game goes on there. */
    public static boolean music = true;
    /** Whether something is heard far off now and then. */
    public static boolean far = true;
    /** Whether the heart is heard when a nightmare is near. */
    public static boolean heart = true;

    private SoundSettings() {
    }

    public static void read() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("dreamrift-sound.json");
        JsonObject o = new JsonObject();
        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path)) {
                o = JsonParser.parseReader(reader).getAsJsonObject();
            } catch (Exception e) {
                Dreamrift.LOG.warn("config/dreamrift-sound.json could not be read; everything in it stays on", e);
                return;
            }
        }
        echo = flag(o, "echo", echo);
        music = flag(o, "music", music);
        far = flag(o, "far_things", far);
        heart = flag(o, "heart", heart);
        JsonObject out = new JsonObject();
        out.addProperty("echo", echo);
        out.addProperty("music", music);
        out.addProperty("far_things", far);
        out.addProperty("heart", heart);
        if (!out.equals(o)) {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            try (Writer writer = Files.newBufferedWriter(path)) {
                gson.toJson(out, writer);
            } catch (Exception e) {
                Dreamrift.LOG.warn("config/dreamrift-sound.json could not be written", e);
            }
        }
    }

    private static boolean flag(JsonObject o, String key, boolean or) {
        try {
            return o.has(key) ? o.get(key).getAsBoolean() : or;
        } catch (RuntimeException e) {
            return or;
        }
    }
}
