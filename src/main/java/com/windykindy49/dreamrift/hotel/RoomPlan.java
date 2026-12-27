package com.windykindy49.dreamrift.hotel;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.windykindy49.dreamrift.Dreamrift;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/**
 * A room of the hotel as data: what stands where, the spots in it that mean something, on which numbers it may come up. A room is entered at its
 * near wall (z = 0) and left through its far wall; whatever lies between them is the room's own affair. A data pack adds rooms by adding files (see README).
 */
public final class RoomPlan {
    /** A place in the plan that means something to whoever runs the room: where a door hangs, where somebody stands, where a thing is hidden. */
    public record Spot(String id, int x, int y, int z, Direction facing, String arg) {
    }

    /** Everything the file of a room may say; and whatever begins with a "_", which nobody reads. */
    static final List<String> FIELDS = List.of("kind", "mood", "numbers", "weight", "mirror", "behind", "decor", "args", "spots", "track", "size", "palette", "layers", "structure", "dress");

    public final Identifier id;
    /** What runs the room (see RoomKinds), and what it is like to be in: uneasy, scary, cozy; or a room apart: lobby, landing, passage. */
    public final String kind, mood;
    public final int from, to, weight;
    public final int sx, sy, sz;
    final String[] palette;
    final short[] cells;
    /** What its blocks keep besides the way they look, by cell, and who and what is in it that is no block; only a room that is a structure has any. */
    final Map<Integer, NbtCompound> kept;
    final List<RoomShape.Folk> folk;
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

    private RoomPlan(Identifier id, JsonObject o, ResourceManager files) {
        this.id = id;
        this.kind = JsonHelper.getString(o, "kind", "plain");
        this.mood = JsonHelper.getString(o, "mood", "uneasy");
        JsonArray numbers = JsonHelper.getArray(o, "numbers", null);
        if (numbers != null && numbers.size() != 2) {
            throw new JsonParseException("\"numbers\" is the first and the last number the room may come up behind, like [1, 20]");
        }
        this.from = numbers == null ? 0 : numbers.get(0).getAsInt();
        this.to = numbers == null ? 0 : numbers.get(1).getAsInt();
        this.weight = JsonHelper.getInt(o, "weight", 10);
        this.mirror = JsonHelper.getBoolean(o, "mirror", true);
        this.behind = JsonHelper.getString(o, "behind", "");
        this.decor = JsonHelper.getString(o, "decor", "");
        this.args = JsonHelper.getObject(o, "args", new JsonObject());
        RoomShape shape = RoomShape.of(o, files);
        this.sx = shape.sx;
        this.sy = shape.sy;
        this.sz = shape.sz;
        this.palette = shape.palette;
        this.cells = shape.cells;
        this.kept = shape.kept;
        this.folk = shape.folk;
        this.spots.addAll(shape.spots);
        for (JsonElement e : JsonHelper.getArray(o, "spots", new JsonArray())) {
            JsonArray s = e.getAsJsonArray();
            if (s.size() < 4) {
                throw new JsonParseException("a spot is [name, x, y, z] and, if need be, a facing and something more, not " + s);
            }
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

    static RoomPlan parse(Identifier id, JsonObject o, ResourceManager files) {
        for (String field : o.keySet()) {
            if (!FIELDS.contains(field) && !field.startsWith("_")) {
                throw new JsonParseException("there is no field \"" + field + "\"; there are " + String.join(", ", FIELDS));
            }
        }
        return new RoomPlan(id, o, files);
    }

    /** What the room is called where rooms are asked for by name: those of the mod by their own, those of a data pack with the name of the pack before it. */
    public String name() {
        return name(this.id);
    }

    static String name(Identifier id) {
        return id.getNamespace().equals(Dreamrift.ID) ? id.getPath() : id.toString();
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
