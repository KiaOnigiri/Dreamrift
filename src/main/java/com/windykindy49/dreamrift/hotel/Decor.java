package com.windykindy49.dreamrift.hotel;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.command.argument.BlockArgumentParser;
import net.minecraft.registry.Registries;
import net.minecraft.state.property.Property;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;

/**
 * What a room is dressed in: the paper on its walls, its wood, its carpet, its cloth. The plan of a room names a thing by its part in the room,
 * "{wood}" or "{paper}", and the decor says which it is tonight.
 */
public final class Decor {
    /** Before a block that has taken the place of another in a structure: it is turned the way that one was, as far as it can be turned at all. */
    static final String LOOSE = "~";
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
            st = spec.startsWith(LOOSE) ? loose(this.dress(spec.substring(1))) : BlockArgumentParser.block(Registries.BLOCK.getReadOnlyWrapper(), this.dress(spec), false).blockState();
        } catch (CommandSyntaxException e) {
            st = null;
        }
        this.known.put(spec, st);
        return st;
    }

    private static BlockState loose(String spec) {
        int from = spec.indexOf('[');
        Identifier id = Identifier.tryParse(spec.substring(0, from));
        BlockState st = id == null ? null : Registries.BLOCK.getOrEmpty(id).map(Block::getDefaultState).orElse(null);
        for (String p : st == null ? new String[0] : spec.substring(from + 1, spec.length() - 1).split(",")) {
            int is = p.indexOf('=');
            Property<?> of = st.getBlock().getStateManager().getProperty(p.substring(0, is));
            st = of == null ? st : with(st, of, p.substring(is + 1));
        }
        return st;
    }

    private static <T extends Comparable<T>> BlockState with(BlockState st, Property<T> of, String value) {
        return of.parse(value).map(v -> st.with(of, v)).orElse(st);
    }
}
