package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.d;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.registry.ModItems;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtElement;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

/**
 * The checks of the dream book as a guide: that it has a chapter for everything that can be learnt, that every page has its words in
 * both languages, that every thing, creature and way it names is there, and that reading and ribbons are kept.
 */
final class DevSelfTestBook {
    private DevSelfTestBook() {
    }

    private static JsonObject json(String path) {
        try (InputStreamReader in = new InputStreamReader(DevSelfTestBook.class.getResourceAsStream(path), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(in).getAsJsonObject();
        } catch (Exception e) {
            Dreamrift.LOG.error("book", e);
            return new JsonObject();
        }
    }

    private static boolean item(JsonElement e) {
        if (e == null || e.isJsonNull()) {
            return true;
        }
        JsonObject o = e.getAsJsonObject();
        JsonObject in = o.has("ingredient") ? o.getAsJsonObject("ingredient") : o;
        return !in.has("item") || Registries.ITEM.containsId(new Identifier(in.get("item").getAsString()));
    }

    /** That every sound the mod can play has its files and its words, and that every block has a voice. */
    private static void sounds(JsonObject en, JsonObject ru) {
        JsonObject all = json("/assets/dreamrift/sounds.json");
        StringBuilder wrong = new StringBuilder();
        int events = 0, files = 0;
        for (Identifier id : Registries.SOUND_EVENT.getIds()) {
            if (id.getNamespace().equals("dreamrift")) {
                events++;
                if (!all.has(id.getPath())) {
                    wrong.append(" event ").append(id.getPath());
                }
            }
        }
        Set<String> heard = new HashSet<>();
        for (var e : all.entrySet()) {
            JsonObject o = e.getValue().getAsJsonObject();
            if (!Registries.SOUND_EVENT.containsId(new Identifier("dreamrift", e.getKey()))) {
                wrong.append(" nobody plays ").append(e.getKey());
            }
            String words = o.has("subtitle") ? o.get("subtitle").getAsString() : null;
            if (words != null && !words.startsWith("subtitles.block.generic.") && (!en.has(words) || !ru.has(words))) {
                wrong.append(" words ").append(words);
            }
            for (JsonElement f : o.getAsJsonArray("sounds")) {
                String name = f.isJsonObject() ? f.getAsJsonObject().get("name").getAsString() : f.getAsString();
                if (heard.add(name)) {
                    files++;
                    if (DevSelfTestBook.class.getResource("/assets/dreamrift/sounds/" + name.substring(name.indexOf(':') + 1) + ".ogg") == null) {
                        wrong.append(" file ").append(name);
                    }
                }
            }
        }
        if (wrong.length() > 0) {
            Dreamrift.LOG.info("SELFTEST sounds wrong:" + wrong);
        }
        check("every sound of the mod has its files and its words in both languages (" + events + " sounds, " + files + " files)", events == all.size() && wrong.length() == 0);
    }

    static void script(MinecraftServer server) {
        after(5, () -> {
            ServerPlayerEntity p = DevSelfTest.p;
            JsonObject book = json("/assets/dreamrift/book.json"), en = json("/assets/dreamrift/lang/en_us.json"), ru = json("/assets/dreamrift/lang/ru_ru.json");
            sounds(en, ru);
            // the sections of the way itself, and those of chapters beside it
            Set<String> sections = new HashSet<>(), apart = new HashSet<>(), chapters = new HashSet<>(), beside = new HashSet<>(), always = new HashSet<>();
            for (JsonElement e : book.getAsJsonArray("categories")) {
                JsonObject c = e.getAsJsonObject();
                (c.has("apart") ? apart : sections).add(c.get("id").getAsString());
            }
            boolean whole = true, worded = true, real = true;
            int pages = 0, recipes = 0, mobs = 0;
            StringBuilder wrong = new StringBuilder();
            for (JsonElement e : book.getAsJsonArray("chapters")) {
                JsonObject c = e.getAsJsonObject();
                String id = c.get("id").getAsString();
                chapters.add(id);
                if (c.has("always")) {
                    always.add(id);
                }
                JsonArray blocks = c.getAsJsonArray("pages");
                String cat = c.get("cat").getAsString();
                whole &= blocks.size() > 0 && (sections.contains(cat) || apart.contains(cat));
                if (apart.contains(cat)) {
                    beside.add(id);
                }
                real &= Registries.ITEM.containsId(new Identifier(c.get("icon").getAsString()));
                for (String key : new String[]{c.get("title").getAsString(), "book.dreamrift." + id + ".hint"}) {
                    if (!en.has(key) || !ru.has(key)) {
                        worded = false;
                        wrong.append(" no words ").append(key);
                    }
                }
                for (JsonElement b : blocks) {
                    JsonObject o = b.getAsJsonObject();
                    pages++;
                    String key = o.has("k") ? o.get("k").getAsString() : "";
                    if (!key.isEmpty() && (!en.has(key) || !ru.has(key))) {
                        worded = false;
                        wrong.append(" no words ").append(key);
                    }
                    if (o.has("grid")) {
                        recipes++;
                        for (JsonElement part : o.getAsJsonArray("grid")) {
                            real &= item(part);
                        }
                        real &= item(o.get("out"));
                    }
                    if (o.has("station")) {
                        real &= Registries.ITEM.containsId(new Identifier(o.get("station").getAsString()));
                    }
                    if (o.has("items")) {
                        for (JsonElement i : o.getAsJsonArray("items")) {
                            real &= Registries.ITEM.containsId(new Identifier(i.getAsString()));
                        }
                    }
                    if (o.has("e")) {
                        mobs++;
                        boolean is = Registries.ENTITY_TYPE.containsId(new Identifier(o.get("e").getAsString()));
                        real &= is;
                        if (!is) {
                            wrong.append(" no creature ").append(o.get("e").getAsString());
                        }
                    }
                }
            }
            for (JsonElement i : book.getAsJsonArray("chapters")) {
                for (JsonElement item : i.getAsJsonObject().has("items") ? i.getAsJsonObject().getAsJsonArray("items") : new JsonArray()) {
                    real &= Registries.ITEM.containsId(new Identifier(item.getAsString()));
                }
            }
            // every way out of every page leads to a chapter
            Pattern way = Pattern.compile("\\[\\[([a-z_0-9]+)(?:\\|[^\\]]*)?\\]\\]");
            boolean ways = true;
            int links = 0;
            for (JsonObject lang : new JsonObject[]{en, ru}) {
                for (String key : lang.keySet()) {
                    if (key.startsWith("book.dreamrift.") || key.startsWith("sonnik.dreamrift.") || key.startsWith("screen.dreamrift.book")) {
                        Matcher m = way.matcher(lang.get(key).getAsString());
                        while (m.find()) {
                            links++;
                            if (!chapters.contains(m.group(1))) {
                                ways = false;
                                wrong.append(" way to nowhere ").append(m.group(1)).append(" in ").append(key);
                            }
                        }
                    }
                }
            }
            Dreamrift.LOG.info("SELFTEST note: the book has " + sections.size() + " sections and " + apart.size() + " beside the way, " + chapters.size() + " chapters, " + beside.size() + " of them beside it, " + pages + " page blocks, " + recipes + " recipes, " + mobs
                + " creatures, " + links + " ways between chapters;" + (wrong.length() == 0 ? " nothing wrong" : wrong));
            check("the book has a chapter for everything that can be learnt, and five that are open from the first", whole && chapters.containsAll(Sonnik.ENTRIES)
                && always.equals(Set.of("start", "ranks", "layers", "keeper", "hearing")) && chapters.size() == Sonnik.ENTRIES.size() + 5 && sections.size() == 18);
            check("what is learnt in a chapter beside the way stands in a section of its own and nowhere else, and is not open from the first",
                beside.equals(Sonnik.ENTRIES.stream().filter(Sonnik.APART).collect(Collectors.toSet())) && beside.stream().noneMatch(always::contains)
                    && apart.stream().allMatch(cat -> beside.stream().anyMatch(id -> id.startsWith(cat + "_"))));
            check("every chapter has its title, its hint and its pages in both languages", worded && pages >= chapters.size());
            check("every thing and creature the book shows is in the game, and every way between chapters leads to one", real && ways && recipes >= 50 && links >= 100);
            // reading and ribbons
            Dreamer d = d();
            d.known.removeIf(k -> k.startsWith("read."));
            d.memory.remove("bookmarks");
            Sonnik.read(p, "moth");
            Sonnik.read(p, "moth");
            Sonnik.read(p, "No Such/Chapter");
            long read = d.known.stream().filter(k -> k.startsWith("read.")).count();
            for (int i = 0; i < Sonnik.MARKS + 2; i++) {
                Sonnik.mark(p, "page_" + (i + 1));
            }
            int full = d.memory.getList("bookmarks", NbtElement.STRING_TYPE).size();
            Sonnik.mark(p, "page_1");
            int less = d.memory.getList("bookmarks", NbtElement.STRING_TYPE).size();
            check("a chapter opened is new no longer; a reader keeps up to eight ribbons, and a ribbon laid twice is taken out", read == 1 && full == Sonnik.MARKS && less == Sonnik.MARKS - 1);
            d.memory.remove("bookmarks");
            // what nothing used to teach is taught now
            for (String entry : new String[]{"needle", "onirite"}) {
                d.known.remove("entry." + entry);
            }
            p.getInventory().insertStack(new ItemStack(ModItems.UNFINISHED_NEEDLE));
            p.getInventory().insertStack(new ItemStack(ModItems.RAW_ONIRITE));
        });
        after(45, () -> {
            ServerPlayerEntity p = DevSelfTest.p;
            Dreamer d = d();
            check("the needle and onirite open their chapters when taken in hand", Sonnik.knows(d, "needle") && Sonnik.knows(d, "onirite"));
            p.getInventory().remove(s -> s.isOf(ModItems.UNFINISHED_NEEDLE) || s.isOf(ModItems.RAW_ONIRITE), 64, p.playerScreenHandler.getCraftingInput());
        });
    }
}
