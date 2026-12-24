package com.windykindy49.dreamrift.deep;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.windykindy49.dreamrift.Dreamrift;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;

/**
 * config/dreamrift-deep.json. On a server only "chapter" matters: with false there is no way down into the deep. The rest is for the one who plays: what the
 * water takes is shown on their own screen, and whoever that hinders can have it left as it is, one thing at a time.
 */
public final class DeepConfig {
    public static boolean chapter = true;
    /** What may be taken from the screen: names, numbers, colours, faces, oneself; and whether the view turns over as the last of memory goes. */
    public static boolean names = true, numbers = true, colours = true, faces = true, self = true, turning = true;
    /** The bubbles of a dome or a bell on the screen, the haze and the swaying of light in the water. */
    public static boolean sway = true;

    private DeepConfig() {
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("dreamrift-deep.json");
    }

    private static Map<String, Boolean> all() {
        Map<String, Boolean> m = new LinkedHashMap<>();
        m.put("chapter", chapter);
        m.put("forget_names", names);
        m.put("forget_numbers", numbers);
        m.put("forget_colours", colours);
        m.put("forget_faces", faces);
        m.put("forget_oneself", self);
        m.put("turn_over", turning);
        m.put("sway", sway);
        return m;
    }

    public static void load() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try {
            if (Files.exists(file())) {
                try (Reader in = Files.newBufferedReader(file())) {
                    JsonObject o = gson.fromJson(in, JsonObject.class);
                    chapter = get(o, "chapter", chapter);
                    names = get(o, "forget_names", names);
                    numbers = get(o, "forget_numbers", numbers);
                    colours = get(o, "forget_colours", colours);
                    faces = get(o, "forget_faces", faces);
                    self = get(o, "forget_oneself", self);
                    turning = get(o, "turn_over", turning);
                    sway = get(o, "sway", sway);
                }
            }
            Files.createDirectories(file().getParent());
            try (Writer out = Files.newBufferedWriter(file())) {
                gson.toJson(all(), out);
            }
        } catch (Exception e) {
            Dreamrift.LOG.warn("config/dreamrift-deep.json could not be read: the chapter is as it was made", e);
        }
    }

    private static boolean get(JsonObject o, String key, boolean made) {
        return o != null && o.has(key) && o.get(key).isJsonPrimitive() ? o.get(key).getAsBoolean() : made;
    }
}
