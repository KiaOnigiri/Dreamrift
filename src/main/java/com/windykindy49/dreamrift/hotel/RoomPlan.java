package com.windykindy49.dreamrift.hotel;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/**
 * A room of the hotel as data: what stands where, the spots in it that mean something, on which numbers it may come up. A room is entered at its
 * near wall (z = 0) and left through its far wall; whatever lies between them is the room's own affair. A datapack adds rooms by adding files.
 */
public final class RoomPlan {
    /** A place in the plan that means something to whoever runs the room: where a door hangs, where somebody stands, where a thing is hidden. */
    public record Spot(String id, int x, int y, int z, Direction facing, String arg) {
    }

    public final Identifier id;
    /** What runs the room (see RoomKinds), and what it is like to be in: uneasy, scary, cozy; or a room apart: lobby, landing, passage. */
    public final String kind, mood;
    public final int from, to, weight;
    public final int sx, sy, sz;
    final String[] palette;
    final short[] cells;
    public final List<Spot> spots = new ArrayList<>();
    /** The way the luggage cart takes through the room, if it comes here at all. */
    public final List<BlockPos> track = new ArrayList<>();
    /** Whether it may be laid mirrored. */
    public final boolean mirror;
    /** What is heard through its door before it is opened: a sound event, or "" for silence. */
    public final String behind;
    /** Decor it asks for by name instead of the usual one of its floor, "" for none. */
    public final String decor;
    public final JsonObject args;
    public final Spot in, out;

    private RoomPlan(Identifier id, JsonObject o) {
        this.id = id;
        this.kind = JsonHelper.getString(o, "kind", "plain");
        this.mood = JsonHelper.getString(o, "mood", "uneasy");
        JsonArray numbers = JsonHelper.getArray(o, "numbers", null);
        this.from = numbers == null ? 0 : numbers.get(0).getAsInt();
        this.to = numbers == null ? 0 : numbers.get(1).getAsInt();
        this.weight = JsonHelper.getInt(o, "weight", 10);
        this.mirror = JsonHelper.getBoolean(o, "mirror", true);
        this.behind = JsonHelper.getString(o, "behind", "");
        this.decor = JsonHelper.getString(o, "decor", "");
        this.args = JsonHelper.getObject(o, "args", new JsonObject());
        JsonArray size = JsonHelper.getArray(o, "size");
        this.sx = size.get(0).getAsInt();
        this.sy = size.get(1).getAsInt();
        this.sz = size.get(2).getAsInt();
        if (this.sx < 1 || this.sy < 1 || this.sz < 1 || this.sx > 96 || this.sy > 96 || this.sz > 160) {
            throw new JsonParseException("a room of the hotel is 1 to 96 blocks wide and high and at most 160 long");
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
        this.palette = specs.toArray(new String[0]);
        this.cells = new short[this.sx * this.sy * this.sz];
        JsonArray layers = JsonHelper.getArray(o, "layers");
        if (layers.size() != this.sy) {
            throw new JsonParseException("the room is " + this.sy + " high but has " + layers.size() + " layers");
        }
        for (int y = 0; y < this.sy; y++) {
            JsonArray rows = layers.get(y).getAsJsonArray();
            if (rows.size() != this.sz) {
                throw new JsonParseException("layer " + y + " has " + rows.size() + " rows, not " + this.sz);
            }
            for (int z = 0; z < this.sz; z++) {
                String row = rows.get(z).getAsString();
                if (row.length() != this.sx) {
                    throw new JsonParseException("row " + z + " of layer " + y + " is " + row.length() + " long, not " + this.sx);
                }
                for (int x = 0; x < this.sx; x++) {
                    Integer i = index.get(row.charAt(x));
                    if (i == null) {
                        throw new JsonParseException("'" + row.charAt(x) + "' in layer " + y + " is not in the palette");
                    }
                    this.cells[x + this.sx * (z + this.sz * y)] = i.shortValue();
                }
            }
        }
        for (JsonElement e : JsonHelper.getArray(o, "spots", new JsonArray())) {
            JsonArray s = e.getAsJsonArray();
            Direction d = s.size() > 4 ? Direction.byName(s.get(4).getAsString()) : null;
            this.spots.add(new Spot(s.get(0).getAsString(), s.get(1).getAsInt(), s.get(2).getAsInt(), s.get(3).getAsInt(), d == null ? Direction.SOUTH : d,
                s.size() > 5 ? s.get(5).getAsString() : ""));
        }
        for (JsonElement e : JsonHelper.getArray(o, "track", new JsonArray())) {
            JsonArray s = e.getAsJsonArray();
            this.track.add(new BlockPos(s.get(0).getAsInt(), s.get(1).getAsInt(), s.get(2).getAsInt()));
        }
        this.in = this.spot("in");
        this.out = this.spot("out");
    }

    public Spot spot(String id) {
        for (Spot s : this.spots) {
            if (s.id.equals(id)) {
                return s;
            }
        }
        return null;
    }

    static RoomPlan parse(Identifier id, JsonObject o) {
        return new RoomPlan(id, o);
    }

    /** Whether the room may come up behind the door with this number, as far as its own say goes. */
    public boolean suits(int number) {
        int n = number > 100 ? (number - 1) % 100 + 1 : number;
        return this.to > 0 && n >= this.from && n <= this.to;
    }

    /** What it sounds of: its plan says so with "air", or it is what the room is like to be in. */
    public String air() {
        String said = JsonHelper.getString(this.args, "air", "");
        if (!said.isEmpty()) {
            return said;
        }
        return switch (this.kind) {
            case "lobby", "landing" -> this.kind;
            case "passage" -> "corridor";
            default -> switch (this.mood) {
                case "cozy" -> "cosy";
                case "scary" -> "dread";
                default -> "room";
            };
        };
    }

    /** How much higher its exit is than its entrance. */
    public int climb() {
        return this.in == null || this.out == null ? 0 : this.out.y - this.in.y;
    }

    @Override
    public String toString() {
        return this.id.toString();
    }
}
