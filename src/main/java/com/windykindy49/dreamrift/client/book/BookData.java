package com.windykindy49.dreamrift.client.book;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.windykindy49.dreamrift.Dreamrift;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;

/**
 * What the dream book has in it: its sections, the chapters of each, and the pages of every chapter. It is read out of the mod's
 * own assets (book.json) each time the book is opened; the words themselves are in the language files.
 */
public final class BookData {
    /** A section. One that is apart belongs to a chapter beside the way: nothing is said of it till its reader has met with something of it. */
    public record Category(String id, ItemStack icon, boolean apart) {
    }

    /** One thing in a recipe: whichever of these will do, and how many. */
    public record Part(List<ItemStack> any, int count) {
    }

    /**
     * A block of a chapter. "text" is words only; the others stand at the top of a page of their own with words under them: "craft"
     * (a crafting grid: {@code grid} of nine or four parts, {@code out}), "station" (a recipe of one of the mod's stations: parts in a
     * row, the station, the time), "item" (things shown large), "mob" (a creature), "draw" (a picture as wide as the page and so {@code high}).
     * One that {@code waits} for a chapter is not there till that chapter is open.
     */
    public record Block(String type, String key, List<Part> grid, int wide, ItemStack out, String station, int ticks, List<ItemStack> items, Identifier entity, float scale, int variant,
                        boolean shapeless, Identifier picture, int high, String waits) {
    }

    /** A chapter. Some of its words may wait for others to be open: {@code grows} are those chapters. */
    public record Chapter(String id, String category, ItemStack icon, String titleKey, String hintKey, boolean always, List<Block> blocks, List<String> grows) {
    }

    public final List<Category> categories = new ArrayList<>();
    public final Map<String, Chapter> chapters = new LinkedHashMap<>();
    public final Map<Item, String> byItem = new HashMap<>();

    private static ItemStack stack(String id) {
        Identifier at = new Identifier(id);
        return Registries.ITEM.containsId(at) ? new ItemStack(Registries.ITEM.get(at)) : new ItemStack(Items.BARRIER);
    }

    private static Part part(JsonElement e) {
        if (e == null || e.isJsonNull()) {
            return new Part(List.of(), 0);
        }
        JsonObject o = e.getAsJsonObject();
        int count = JsonHelper.getInt(o, "count", 1);
        JsonObject in = o.has("ingredient") ? o.getAsJsonObject("ingredient") : o;
        List<ItemStack> any = new ArrayList<>();
        if (in.has("item")) {
            any.add(stack(in.get("item").getAsString()));
        } else if (in.has("tag")) {
            TagKey<Item> tag = TagKey.of(RegistryKeys.ITEM, new Identifier(in.get("tag").getAsString()));
            Registries.ITEM.getEntryList(tag).ifPresent(list -> list.forEach(entry -> any.add(new ItemStack(entry.value()))));
            if (any.isEmpty()) {
                any.add(new ItemStack(Items.BARRIER));
            }
        }
        for (ItemStack s : any) {
            s.setCount(count);
        }
        return new Part(any, count);
    }

    private static Block block(JsonObject o) {
        String type = JsonHelper.getString(o, "t", "text");
        String key = JsonHelper.getString(o, "k", "");
        List<Part> grid = new ArrayList<>();
        for (JsonElement e : JsonHelper.getArray(o, "grid", new JsonArray())) {
            grid.add(part(e));
        }
        ItemStack out = ItemStack.EMPTY;
        if (o.has("out")) {
            out = stack(o.getAsJsonObject("out").get("item").getAsString());
            out.setCount(JsonHelper.getInt(o.getAsJsonObject("out"), "count", 1));
        }
        List<ItemStack> items = new ArrayList<>();
        for (JsonElement e : JsonHelper.getArray(o, "items", new JsonArray())) {
            items.add(stack(e.getAsString()));
        }
        return new Block(type, key, grid, JsonHelper.getInt(o, "wide", 3), out, JsonHelper.getString(o, "station", ""), JsonHelper.getInt(o, "ticks", 0), items,
            o.has("e") ? new Identifier(o.get("e").getAsString()) : null, JsonHelper.getFloat(o, "s", 30.0F), JsonHelper.getInt(o, "v", -1), JsonHelper.getBoolean(o, "shapeless", false),
            o.has("img") ? new Identifier(o.get("img").getAsString()) : null, JsonHelper.getInt(o, "h", 64), JsonHelper.getString(o, "if", ""));
    }

    public static BookData load() {
        BookData data = new BookData();
        try {
            Resource res = MinecraftClient.getInstance().getResourceManager().getResource(Dreamrift.id("book.json")).orElse(null);
            if (res == null) {
                return data;
            }
            try (Reader reader = res.getReader()) {
                JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
                for (JsonElement e : root.getAsJsonArray("categories")) {
                    JsonObject o = e.getAsJsonObject();
                    data.categories.add(new Category(o.get("id").getAsString(), stack(o.get("icon").getAsString()), JsonHelper.getBoolean(o, "apart", false)));
                }
                for (JsonElement e : root.getAsJsonArray("chapters")) {
                    JsonObject o = e.getAsJsonObject();
                    List<Block> blocks = new ArrayList<>();
                    for (JsonElement b : o.getAsJsonArray("pages")) {
                        blocks.add(block(b.getAsJsonObject()));
                    }
                    String id = o.get("id").getAsString();
                    List<String> grows = new ArrayList<>();
                    for (JsonElement g : JsonHelper.getArray(o, "grows", new JsonArray())) {
                        grows.add(g.getAsString());
                    }
                    data.chapters.put(id, new Chapter(id, o.get("cat").getAsString(), stack(o.get("icon").getAsString()), o.get("title").getAsString(), "book.dreamrift." + id + ".hint",
                        JsonHelper.getBoolean(o, "always", false), blocks, grows));
                    for (JsonElement i : JsonHelper.getArray(o, "items", new JsonArray())) {
                        Identifier item = new Identifier(i.getAsString());
                        if (Registries.ITEM.containsId(item)) {
                            data.byItem.putIfAbsent(Registries.ITEM.get(item), id);
                        }
                    }
                }
            }
        } catch (Exception e) {
            Dreamrift.LOG.error("Dreamrift: the dream book could not be read", e);
        }
        return data;
    }

    /** Takes out of the book the sections that are apart and that this reader has met with nothing of: they are not even counted. */
    public void quiet(java.util.Set<String> known) {
        this.categories.removeIf(c -> c.apart() && this.chapters.values().stream().noneMatch(k -> k.category().equals(c.id()) && known.contains(k.id())));
        this.chapters.values().removeIf(k -> this.categories.stream().noneMatch(c -> c.id().equals(k.category())));
        this.byItem.values().removeIf(k -> !this.chapters.containsKey(k));
    }

    public List<Chapter> in(String category) {
        List<Chapter> out = new ArrayList<>();
        for (Chapter c : this.chapters.values()) {
            if (c.category.equals(category)) {
                out.add(c);
            }
        }
        return out;
    }
}
