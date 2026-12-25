package com.windykindy49.dreamrift.bed.item;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** How a broken toy is made whole: which it is, what goes into it, and what it is then. Each is done on the pincushion; so is what was never whole before, and is made there. */
public record Mending(Item broken, List<ItemStack> parts, ItemStack result, boolean made) {
    public static final List<Mending> ALL = new ArrayList<>();

    /** Whether this is a toy that was broken and is whole again. */
    public static boolean toy(ItemStack whole) {
        return ALL.stream().anyMatch(m -> !m.made && whole.isOf(m.result.getItem()));
    }

    /** How many kinds of toys there are to be mended. */
    public static int toys() {
        return (int)ALL.stream().filter(m -> !m.made).count();
    }

    static void make(Item of, Item result, Object... parts) {
        add(of, result, parts);
        Mending m = ALL.remove(ALL.size() - 1);
        ALL.add(new Mending(m.broken, m.parts, m.result, true));
    }

    static void add(Item broken, Item result, Object... parts) {
        List<ItemStack> all = new ArrayList<>();
        for (int i = 0; i < parts.length; i += 2) {
            all.add(new ItemStack((Item)parts[i], (Integer)parts[i + 1]));
        }
        ALL.add(new Mending(broken, all, Toys.fresh(result), false));
    }

    public static Mending of(ItemStack stack) {
        if (!stack.isEmpty()) {
            for (Mending m : ALL) {
                if (stack.isOf(m.broken)) {
                    return m;
                }
            }
        }
        return null;
    }
}
