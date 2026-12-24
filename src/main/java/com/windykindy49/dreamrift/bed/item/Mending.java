package com.windykindy49.dreamrift.bed.item;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** How a broken toy is made whole: which it is, what goes into it, and what it is then. Each is done on the pincushion. */
public record Mending(Item broken, List<ItemStack> parts, ItemStack result) {
    public static final List<Mending> ALL = new ArrayList<>();

    static void add(Item broken, Item result, Object... parts) {
        List<ItemStack> all = new ArrayList<>();
        for (int i = 0; i < parts.length; i += 2) {
            all.add(new ItemStack((Item)parts[i], (Integer)parts[i + 1]));
        }
        ALL.add(new Mending(broken, all, new ItemStack(result)));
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
