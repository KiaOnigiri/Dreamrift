package com.windykindy49.dreamrift.hotel;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import net.minecraft.datafixer.DataFixTypes;
import net.minecraft.datafixer.Schemas;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.InvalidIdentifierException;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * What stands in a room, cell by cell: drawn in the file of the room itself, layer above layer, or taken from a structure that somebody has built in the game and saved
 * there with a structure block. In a structure the spots can be marked where they are, with structure blocks in the mode "data".
 */
final class RoomShape {
    static final int WIDE = 96, LONG = 160;

    /** Somebody or something in the structure that is no block. */
    record Folk(Vec3d at, NbtCompound nbt) {
    }

    final int sx, sy, sz;
    final String[] palette;
    final short[] cells;
    /** What a block keeps besides the way it looks, by its cell: the words on a sign, the table a chest is filled from. */
    final Map<Integer, NbtCompound> kept = new HashMap<>();
    final List<Folk> folk = new ArrayList<>();
    final List<RoomPlan.Spot> spots = new ArrayList<>();

    private RoomShape(int sx, int sy, int sz, String[] palette) {
        if (sx < 1 || sy < 1 || sz < 1 || sx > WIDE || sy > WIDE || sz > LONG) {
            throw new JsonParseException("the room is " + sx + " x " + sy + " x " + sz + "; it can be 1 to " + WIDE + " blocks wide and high and 1 to " + LONG + " long");
        }
        this.sx = sx;
        this.sy = sy;
        this.sz = sz;
        this.palette = palette;
        this.cells = new short[sx * sy * sz];
    }

    private int cell(int x, int y, int z) {
        return x + this.sx * (z + this.sz * y);
    }

    static RoomShape of(JsonObject o, ResourceManager files) {
        if (!o.has("structure")) {
            return layers(o);
        }
        for (String drawn : new String[]{"size", "palette", "layers"}) {
            if (o.has(drawn)) {
                throw new JsonParseException("it has both \"structure\" and \"" + drawn + "\"; a room is either a structure or drawn in layers");
            }
        }
        return structure(JsonHelper.getString(o, "structure"), JsonHelper.getObject(o, "dress", new JsonObject()), files);
    }

    // ------------------------------------------------------------------------------------------------ drawn

    private static RoomShape layers(JsonObject o) {
        JsonArray size = JsonHelper.getArray(o, "size");
        if (size.size() != 3) {
            throw new JsonParseException("\"size\" is three numbers: how wide, how high and how long");
        }
        Map<Character, Integer> index = new HashMap<>();
        List<String> specs = new ArrayList<>();
        specs.add("");
        index.put(' ', 0);
        for (Map.Entry<String, JsonElement> e : JsonHelper.getObject(o, "palette").entrySet()) {
            if (e.getKey().length() != 1) {
                throw new JsonParseException("a key of the palette is a single character, not '" + e.getKey() + "'");
            }
            index.put(e.getKey().charAt(0), specs.size());
            specs.add(e.getValue().getAsString());
        }
        RoomShape s = new RoomShape(size.get(0).getAsInt(), size.get(1).getAsInt(), size.get(2).getAsInt(), specs.toArray(new String[0]));
        JsonArray layers = JsonHelper.getArray(o, "layers");
        if (layers.size() != s.sy) {
            throw new JsonParseException("the room is " + s.sy + " high but has " + layers.size() + " layers");
        }
        for (int y = 0; y < s.sy; y++) {
            JsonArray rows = layers.get(y).getAsJsonArray();
            if (rows.size() != s.sz) {
                throw new JsonParseException("layer " + y + " has " + rows.size() + " rows, not " + s.sz);
            }
            for (int z = 0; z < s.sz; z++) {
                String row = rows.get(z).getAsString();
                if (row.length() != s.sx) {
                    throw new JsonParseException("row " + z + " of layer " + y + " is " + row.length() + " long, not " + s.sx);
                }
                for (int x = 0; x < s.sx; x++) {
                    Integer i = index.get(row.charAt(x));
                    if (i == null) {
                        throw new JsonParseException("'" + row.charAt(x) + "' in row " + z + " of layer " + y + " is not in the palette");
                    }
                    s.cells[s.cell(x, y, z)] = i.shortValue();
                }
            }
        }
        return s;
    }

    // ------------------------------------------------------------------------------------------------ built

    private static RoomShape structure(String name, JsonObject dress, ResourceManager files) {
        Identifier id;
        try {
            id = new Identifier(name);
        } catch (InvalidIdentifierException e) {
            throw new JsonParseException("\"structure\" is the name of a structure, like mypack:cabin, not '" + name + "'");
        }
        Identifier file = new Identifier(id.getNamespace(), "structures/" + id.getPath() + ".nbt");
        Resource r = files.getResource(file).orElseThrow(() -> new JsonParseException("there is no structure " + id + " (data/" + file.getNamespace() + "/" + file.getPath() + ")"));
        NbtCompound n;
        try (InputStream in = r.getInputStream()) {
            n = NbtIo.readCompressed(in);
        } catch (IOException e) {
            throw new JsonParseException("the structure " + id + " cannot be read: " + e.getMessage());
        }
        return structure(id, DataFixTypes.STRUCTURE.update(Schemas.getFixer(), n, NbtHelper.getDataVersion(n, 500)), dress);
    }

    private static RoomShape structure(Identifier id, NbtCompound n, JsonObject dress) {
        NbtList size = n.getList("size", NbtElement.INT_TYPE);
        if (size.size() != 3) {
            throw new JsonParseException("the structure " + id + " has no size");
        }
        NbtList looks = n.contains("palettes", NbtElement.LIST_TYPE) ? n.getList("palettes", NbtElement.LIST_TYPE).getList(0) : n.getList("palette", NbtElement.COMPOUND_TYPE);
        String[] palette = new String[looks.size() + 1];
        palette[0] = "";
        for (int i = 0; i < looks.size(); i++) {
            palette[i + 1] = dress(looks.getCompound(i), dress);
        }
        RoomShape s = new RoomShape(size.getInt(0), size.getInt(1), size.getInt(2), palette);
        for (NbtElement e : n.getList("blocks", NbtElement.COMPOUND_TYPE)) {
            NbtCompound b = (NbtCompound)e;
            NbtList at = b.getList("pos", NbtElement.INT_TYPE);
            int x = at.getInt(0), y = at.getInt(1), z = at.getInt(2), look = b.getInt("state");
            if (x < 0 || y < 0 || z < 0 || x >= s.sx || y >= s.sy || z >= s.sz || look < 0 || look >= looks.size()) {
                continue;
            }
            NbtCompound kept = b.contains("nbt", NbtElement.COMPOUND_TYPE) ? b.getCompound("nbt") : null;
            String block = looks.getCompound(look).getString("Name");
            if (block.equals("minecraft:structure_block")) {
                if (kept != null && kept.getString("mode").equals("DATA") && !kept.getString("metadata").isBlank()) {
                    s.spots.add(mark(kept.getString("metadata").strip(), x, y, z));
                }
                continue;
            }
            if (block.equals("minecraft:structure_void") || block.equals("minecraft:air") || block.equals("minecraft:cave_air")) {
                continue;
            }
            int cell = s.cell(x, y, z);
            s.cells[cell] = (short)(look + 1);
            if (kept != null) {
                s.kept.put(cell, kept);
            }
        }
        for (NbtElement e : n.getList("entities", NbtElement.COMPOUND_TYPE)) {
            NbtCompound f = (NbtCompound)e;
            NbtList at = f.getList("pos", NbtElement.DOUBLE_TYPE);
            if (f.contains("nbt", NbtElement.COMPOUND_TYPE) && at.size() == 3) {
                s.folk.add(new Folk(new Vec3d(at.getDouble(0), at.getDouble(1), at.getDouble(2)), f.getCompound("nbt")));
            }
        }
        return s;
    }

    /** "in", "cat south", "shut east 45": what the place is, which way it looks, and whatever else is to be said of it. */
    private static RoomPlan.Spot mark(String said, int x, int y, int z) {
        String[] w = said.split("\\s+", 3);
        Direction d = w.length > 1 ? Direction.byName(w[1]) : null;
        String rest = d == null ? said.substring(w[0].length()).strip() : w.length > 2 ? w[2] : "";
        return new RoomPlan.Spot(w[0], x, y, z, d == null ? Direction.SOUTH : d, rest);
    }

    /** What a block of the structure is in the hotel: itself, or whatever "dress" puts in its place, turned the way it was. */
    private static String dress(NbtCompound look, JsonObject dress) {
        String name = look.getString("Name");
        StringBuilder turned = new StringBuilder();
        NbtCompound p = look.getCompound("Properties");
        for (String k : new TreeSet<>(p.getKeys())) {
            turned.append(turned.isEmpty() ? "[" : ",").append(k).append('=').append(p.getString(k));
        }
        String how = turned.isEmpty() ? "" : turned.append(']').toString();
        String other = JsonHelper.getString(dress, name, "");
        // (the wall that is put in the place of a log has no axis, and is none the worse for it)
        return other.isEmpty() ? name + how : other.indexOf('[') >= 0 || how.isEmpty() ? other : Decor.LOOSE + other + how;
    }
}
