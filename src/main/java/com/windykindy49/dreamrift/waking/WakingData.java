package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

/**
 * What the chapter of false awakenings remembers of a dreamer. It is kept in the dreamer's own record, under one name, and so with the world:
 * where the coin is, how many mornings have been seen through, what has been noticed and learnt, what the double has picked up, the last days at
 * home, and, while a false morning lasts, everything that is really the dreamer's.
 */
public final class WakingData {
    static final String KEY = "waking";
    /** Where the coin is: nowhere yet, on the pillow, with the dreamer (or wherever they have put it), under the pillow. */
    static final int NONE = 0, ON_PILLOW = 1, TAKEN = 2, UNDER = 3;

    private WakingData() {
    }

    /** The record itself: what is changed in it is changed for good. */
    static NbtCompound of(Dreamer d) {
        if (!d.memory.contains(KEY, NbtElement.COMPOUND_TYPE)) {
            d.memory.put(KEY, new NbtCompound());
        }
        return d.memory.getCompound(KEY);
    }

    static NbtCompound of(ServerPlayerEntity player) {
        return of(DreamerState.of(player));
    }

    /** The record to look into: empty if there is none. */
    static NbtCompound peek(Dreamer d) {
        return d == null ? new NbtCompound() : d.memory.getCompound(KEY);
    }

    // ---- the coin

    static int coin(Dreamer d) {
        return peek(d).getInt("coin");
    }

    /** The bed the coin lies on or under, or null; the world of it in {@link #coinWorld}. */
    static BlockPos coinBed(Dreamer d) {
        NbtCompound n = peek(d);
        int at = n.getInt("coin");
        return (at == ON_PILLOW || at == UNDER) && n.contains("coinBed") ? BlockPos.fromLong(n.getLong("coinBed")) : null;
    }

    static String coinWorld(Dreamer d) {
        return peek(d).getString("coinWorld");
    }

    static void coin(Dreamer d, int where, BlockPos bed, String world) {
        NbtCompound n = of(d);
        n.putInt("coin", where);
        if (bed == null) {
            n.remove("coinBed");
            n.remove("coinWorld");
        } else {
            n.putLong("coinBed", bed.asLong());
            n.putString("coinWorld", world);
        }
    }

    /** Which coin is the one that counts: one found anew makes the lost one a plain piece of metal. */
    static int serial(Dreamer d) {
        return peek(d).getInt("serial");
    }

    // ---- how far one has got

    /** How many of the seven mornings have been seen through. */
    public static int stage(Dreamer d) {
        return peek(d).getInt("stage");
    }

    static void stage(Dreamer d, int stage) {
        of(d).putInt("stage", stage);
    }

    /** Whether the dreamer and their double have come to an agreement. */
    public static boolean passed(Dreamer d) {
        return peek(d).getBoolean("passed");
    }

    // ---- lists of words

    static List<String> words(Dreamer d, String list) {
        List<String> out = new ArrayList<>();
        for (NbtElement e : peek(d).getList(list, NbtElement.STRING_TYPE)) {
            out.add(e.asString());
        }
        return out;
    }

    static boolean has(Dreamer d, String list, String word) {
        return peek(d).getList(list, NbtElement.STRING_TYPE).contains(NbtString.of(word));
    }

    /** True if the word is new to the list. */
    static boolean add(Dreamer d, String list, String word) {
        if (has(d, list, word)) {
            return false;
        }
        NbtCompound n = of(d);
        NbtList l = n.getList(list, NbtElement.STRING_TYPE);
        l.add(NbtString.of(word));
        n.put(list, l);
        return true;
    }
}
