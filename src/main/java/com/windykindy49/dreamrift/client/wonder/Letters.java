package com.windykindy49.dreamrift.client.wonder;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.windykindy49.dreamrift.Dreamrift;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

/** What the letters of the game's own font are made of, point by point, so that other things can be set out in the shape of a word; and a few shapes that are no letters. */
final class Letters {
    private static Map<Integer, boolean[][]> glyphs;

    private Letters() {
    }

    /** The points of a word, each {x, y}, the middle of the word at nought and up being up. */
    static List<float[]> word(String word) {
        load();
        List<float[]> out = new ArrayList<>();
        int at = 0;
        for (int c : word.codePoints().toArray()) {
            boolean[][] g = glyphs.get(c);
            if (g == null) {
                at += 4;
                continue;
            }
            int wide = 0;
            for (int y = 0; y < g.length; y++) {
                for (int x = 0; x < g[y].length; x++) {
                    if (g[y][x]) {
                        out.add(new float[]{at + x, 8 - y});
                        wide = Math.max(wide, x + 1);
                    }
                }
            }
            at += wide + 1;
        }
        for (float[] p : out) {
            p[0] -= (at - 2) / 2.0F;
            p[1] -= 4.5F;
        }
        return out;
    }

    private static void load() {
        if (glyphs != null) {
            return;
        }
        glyphs = new HashMap<>();
        ResourceManager all = MinecraftClient.getInstance().getResourceManager();
        read(all, new Identifier("font/default.json"), 0);
    }

    /** The font's own list of its pictures; one list may name another. */
    private static void read(ResourceManager all, Identifier list, int deep) {
        try (InputStream in = all.getResourceOrThrow(list).getInputStream()) {
            JsonArray providers = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonArray("providers");
            for (JsonElement e : providers) {
                JsonObject p = e.getAsJsonObject();
                String type = p.get("type").getAsString();
                if (type.equals("reference") && deep < 4) {
                    Identifier id = new Identifier(p.get("id").getAsString());
                    read(all, new Identifier(id.getNamespace(), "font/" + id.getPath() + ".json"), deep + 1);
                } else if (type.equals("bitmap")) {
                    picture(all, p);
                }
            }
        } catch (Exception e) {
            Dreamrift.LOG.warn("the letters of the font {} could not be read; fireflies will form none", list, e);
        }
    }

    private static void picture(ResourceManager all, JsonObject p) throws java.io.IOException {
        Identifier file = new Identifier(p.get("file").getAsString());
        JsonArray rows = p.getAsJsonArray("chars");
        try (InputStream in = all.getResourceOrThrow(new Identifier(file.getNamespace(), "textures/" + file.getPath())).getInputStream(); NativeImage image = NativeImage.read(in)) {
            int tall = image.getHeight() / rows.size(), across = rows.get(0).getAsString().codePointCount(0, rows.get(0).getAsString().length()), wide = image.getWidth() / across;
            if (tall > 12 || wide > 12) {
                return;
            }
            for (int r = 0; r < rows.size(); r++) {
                int[] line = rows.get(r).getAsString().codePoints().toArray();
                for (int c = 0; c < line.length; c++) {
                    if (line[c] == 0 || glyphs.containsKey(line[c])) {
                        continue;
                    }
                    boolean[][] g = new boolean[tall][wide];
                    boolean any = false;
                    // (letters with something over them stand in taller cells: the foot of the line is where it is)
                    for (int y = 0; y < tall; y++) {
                        for (int x = 0; x < wide; x++) {
                            g[y][x] = (image.getColor(c * wide + x, r * tall + y) >>> 24) > 40;
                            any |= g[y][x];
                        }
                    }
                    if (any) {
                        glyphs.put(line[c], g);
                    }
                }
            }
        }
    }

    // ---- shapes

    private static final String[] SHAPES = {
        // a key
        "................|................|...####.........|..##..##........|.##....##.......|.##....#########|.##....#########|.##....##..##.##.|..##..##...#..#.|...####.........|................",
        // a heart
        "................|...###....###...|..#####..#####..|.##############.|.##############.|.##############.|..############..|...##########...|.....######.....|......####......|.......##.......",
        // a house
        ".......##.......|......####......|.....######.....|...##########...|..############..|.##############.|...##########...|...##..##..##...|...##..##..##...|...######..##...|...######..##...",
        // the moon
        ".....#####......|...#####........|..####..........|..###...........|.####...........|.####...........|.####...........|..###...........|..####..........|...#####........|.....#####......",
        // a fish
        "................|......#####.....|#...#########...|##.###########..|###########.###.|############.###|###########.###.|##.###########..|#...#########...|......#####.....|................",
        // a hand
        ".....##.##......|..##.##.##.##...|..##.##.##.##...|..##.##.##.##...|..##.##.##.##...|..###########.##|..#############.|..############..|...##########...|....########....|.....######....."};

    static List<float[]> shape(int which) {
        List<float[]> out = new ArrayList<>();
        String[] rows = SHAPES[Math.floorMod(which, SHAPES.length)].split("\\|");
        for (int y = 0; y < rows.length; y++) {
            for (int x = 0; x < rows[y].length(); x++) {
                if (rows[y].charAt(x) == '#') {
                    out.add(new float[]{x - 7.5F, 5.0F - y});
                }
            }
        }
        return out;
    }

    static int shapes() {
        return SHAPES.length;
    }
}
