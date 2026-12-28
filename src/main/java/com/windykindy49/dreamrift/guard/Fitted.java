package com.windykindy49.dreamrift.guard;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * A guard that can be bettered by something one gives it: an owl by a lens, a moonflower by what it lives on. The block entity (or the creature) of such a guard says itself what it takes, and does with it what it does;
 * and it says beforehand, once, of what items it knows ({@link #knows}), so that nobody sells what nobody has any use for.
 */
public interface Fitted {
    /** Somebody puts this to it. True if it takes it: then one of them is gone. */
    boolean fits(ItemStack what, ServerPlayerEntity by);

    Set<Item> KNOWN = new HashSet<>();

    static void knows(Item what) {
        KNOWN.add(what);
    }

    static boolean known(Item what) {
        return KNOWN.contains(what);
    }
}
