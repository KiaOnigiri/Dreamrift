package com.windykindy49.dreamrift.hotel;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.BlockState;
import net.minecraft.command.argument.BlockArgumentParser;
import net.minecraft.registry.Registries;
import net.minecraft.util.JsonHelper;

/**
 * What a room is dressed in: the paper on its walls, its wood, its carpet, its cloth. The plan of a room names a thing by its part in the room,
 * "{wood}" or "{paper}", and the decor says which it is tonight.
 */
public final class Decor {
    public final String id;
    final int from, to;
    private final Map<String, String> values = new HashMap<>();
    private final Map<String, BlockState> known = new HashMap<>();

    private Decor(String id, int from, int to) {
        this.id = id;
        this.from = from;
        this.to = to;
    }

    static Decor parse(String id, JsonObject o) {
        JsonArray numbers = JsonHelper.getArray(o, "numbers", null);
        Decor d = new Decor(id, numbers == null ? 0 : numbers.get(0).getAsInt(), numbers == null ? 0 : numbers.get(1).getAsInt());
        for (Map.Entry<String, JsonElement> e : JsonHelper.getObject(o, "values").entrySet()) {
            d.values.put(e.getKey(), e.getValue().getAsString());
        }
        return d;
    }

    public String value(String key) {
        return this.values.getOrDefault(key, "");
    }

    /** The words of a plan with everything in braces put in. */
    String dress(String spec) {
        if (spec.indexOf('{') < 0) {
            return spec;
        }
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < spec.length(); i++) {
            char c = spec.charAt(i);
            int end = c == '{' ? spec.indexOf('}', i) : -1;
            if (end < 0) {
                b.append(c);
            } else {
                b.append(this.values.getOrDefault(spec.substring(i + 1, end), "?"));
                i = end;
            }
        }
        return b.toString();
    }

    /** The block a plan means, in this decor; null if there is no such block. */
    public BlockState state(String spec) {
        if (this.known.containsKey(spec)) {
            return this.known.get(spec);
        }
        BlockState st;
        try {
            st = BlockArgumentParser.block(Registries.BLOCK.getReadOnlyWrapper(), this.dress(spec), false).blockState();
        } catch (CommandSyntaxException e) {
            st = null;
        }
        this.known.put(spec, st);
        return st;
    }
}
