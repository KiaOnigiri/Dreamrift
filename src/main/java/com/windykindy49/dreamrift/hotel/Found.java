package com.windykindy49.dreamrift.hotel;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;

/**
 * What is found in the hotel and what becomes of it. A found thing bears a mark: in which stay it was found and since which landing. Taken past
 * a landing it is safe until dawn; checked out, it goes home with its finder and the mark comes off.
 */
public final class Found {
    /** What never leaves the hotel: tips, the keys of rooms. */
    public static final TagKey<Item> STAYS = TagKey.of(RegistryKeys.ITEM, com.windykindy49.dreamrift.Dreamrift.id("hotel_stays"));
    static final String KEY = "HotelFound";

    private Found() {
    }

    /** Marks a stack as found in this stay, since the last landing. */
    public static ItemStack mark(ItemStack stack, Stay stay) {
        if (!stack.isEmpty()) {
            write(stack, stay.id, 1);
        }
        return stack;
    }

    private static void write(ItemStack stack, int stay, int leg) {
        NbtCompound n = new NbtCompound();
        n.putInt("Stay", stay);
        n.putInt("Leg", leg);
        stack.setSubNbt(KEY, n);
    }

    public static boolean is(ItemStack stack) {
        return stack.hasNbt() && stack.getNbt().contains(KEY);
    }

    public static int stay(ItemStack stack) {
        return is(stack) ? stack.getNbt().getCompound(KEY).getInt("Stay") : 0;
    }

    /** 0 for what has been carried past a landing, 1 for what has not. */
    public static int leg(ItemStack stack) {
        return is(stack) ? stack.getNbt().getCompound(KEY).getInt("Leg") : 0;
    }

    /** The mark of a thing that is its owner's for good: it may go home from the hotel, and nothing takes it away. */
    public static ItemStack own(ItemStack stack) {
        if (is(stack)) {
            write(stack, -1, 0);
        }
        return stack;
    }

    /** Gives a thing that was not found but handed over the same mark. */
    public static ItemStack keep(ItemStack stack) {
        write(stack, -1, 0);
        return stack;
    }

    public static ItemStack clean(ItemStack stack) {
        if (is(stack)) {
            stack.getNbt().remove(KEY);
            if (stack.getNbt().isEmpty()) {
                stack.setNbt(null);
            }
        }
        return stack;
    }

    /** A landing has been reached: whatever was found on the way to it is safe till dawn. */
    static void landed(PlayerInventory inv) {
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (is(stack) && leg(stack) > 0) {
                write(stack, stay(stack), 0);
            }
        }
        // what was kept apart by the mark alone lies together again
        for (int i = 0; i < inv.main.size(); i++) {
            ItemStack a = inv.main.get(i);
            for (int j = i + 1; j < inv.main.size() && !a.isEmpty() && a.getCount() < a.getMaxCount(); j++) {
                ItemStack b = inv.main.get(j);
                if (is(a) && ItemStack.canCombine(a, b)) {
                    int move = Math.min(b.getCount(), a.getMaxCount() - a.getCount());
                    a.increment(move);
                    b.decrement(move);
                }
            }
        }
    }

    /** How a stay ends for one guest. */
    public enum Outcome {
        /** Checked out at a landing or in the lobby: everything goes home, and the deposit comes back. */
        CHECKED_OUT,
        /** Dawn came, or the sand ran out, or the guest left the game: what was carried past a landing goes home, and the deposit comes back. */
        DAWN,
        /** Died, was struck or woken: this night's finds and the deposit are gone. */
        EVICTED
    }

    /** What a night has come to: the things that go home, the tips that wait at the desk, and how many things were kept and lost. */
    record Bill(List<ItemStack> home, int tips, int kept, int lost) {
    }

    /** Takes out of the inventory everything that was found; what goes home by this outcome is returned with its marks off. */
    static Bill settle(PlayerInventory inv, int stay, Outcome outcome) {
        List<ItemStack> home = new ArrayList<>();
        int tips = 0, kept = 0, lost = 0;
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (stack.isOf(HotelItems.TIP)) {
                if (outcome == Outcome.CHECKED_OUT || outcome == Outcome.DAWN && leg(stack) == 0) {
                    tips += stack.getCount();
                }
                inv.setStack(i, ItemStack.EMPTY);
                continue;
            }
            if (stack.isIn(STAYS)) {
                inv.setStack(i, ItemStack.EMPTY);
                continue;
            }
            if (!is(stack)) {
                continue;
            }
            inv.setStack(i, ItemStack.EMPTY);
            if (stay(stack) < 0 || outcome == Outcome.CHECKED_OUT || outcome == Outcome.DAWN && leg(stack) == 0) {
                kept += stack.getCount();
                home.add(clean(stack));
            } else {
                lost += stack.getCount();
            }
        }
        return new Bill(home, tips, kept, lost);
    }

    /** Takes out of the pockets what is its owner's for good, with the marks off. */
    static List<ItemStack> brought(PlayerInventory inv) {
        List<ItemStack> home = new ArrayList<>();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (is(stack) && stay(stack) < 0 && !stack.isIn(STAYS)) {
                inv.setStack(i, ItemStack.EMPTY);
                home.add(clean(stack));
            }
        }
        return home;
    }

    /** Counts the tips somebody has in hand. */
    public static int tips(Inventory inv) {
        int n = 0;
        for (int i = 0; i < inv.size(); i++) {
            if (inv.getStack(i).isOf(HotelItems.TIP)) {
                n += inv.getStack(i).getCount();
            }
        }
        return n;
    }

    /** Takes so many tips; false, and nothing taken, if there are too few. */
    public static boolean pay(Inventory inv, int count) {
        if (tips(inv) < count) {
            return false;
        }
        int left = count;
        for (int i = 0; i < inv.size() && left > 0; i++) {
            ItemStack stack = inv.getStack(i);
            if (stack.isOf(HotelItems.TIP)) {
                int take = Math.min(left, stack.getCount());
                stack.decrement(take);
                left -= take;
                if (stack.isEmpty()) {
                    inv.setStack(i, ItemStack.EMPTY);
                }
            }
        }
        return true;
    }
}
