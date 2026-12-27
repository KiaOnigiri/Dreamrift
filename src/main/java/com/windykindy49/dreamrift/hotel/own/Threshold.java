package com.windykindy49.dreamrift.hotel.own;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Onirite;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.registry.ModTags;

/**
 * The threshold of one's own number is the edge of a dream for whoever comes over it asleep. Only what goes both into a dream and out of it goes over it with
 * them; the rest of what they carry waits outside, slot for slot, and is in their pockets again when they go. What they have picked up inside and cannot take into
 * a dream stays by the door, and is given to them when they next come in awake. So nothing comes into the waking world by this way that would not have come otherwise.
 */
final class Threshold {
    private static final String ASIDE = "own_aside";

    private Threshold() {
    }

    static boolean crosses(PlayerEntity p, ItemStack stack) {
        return stack.isIn(ModTags.CROSSES_LAYERS) || Onirite.carries(p, stack);
    }

    /** Whether the pockets of the dream are laid aside. */
    static boolean aside(Dreamer d) {
        return d.memory.contains(ASIDE);
    }

    static void in(ServerPlayerEntity p, Dreamer d) {
        if (aside(d)) {
            return;
        }
        // (whatever is held over a screen or lies in the little grid is in the pockets first)
        p.closeHandledScreen();
        PlayerInventory inv = p.getInventory();
        NbtList list = new NbtList();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack s = inv.getStack(i);
            if (!s.isEmpty() && !crosses(p, s)) {
                NbtCompound c = s.writeNbt(new NbtCompound());
                c.putInt("At", i);
                list.add(c);
                inv.setStack(i, ItemStack.EMPTY);
            }
        }
        d.memory.put(ASIDE, list);
        DreamerState.of(p.getServer()).markDirty();
        p.currentScreenHandler.sendContentUpdates();
    }

    /** Back into the dream, or out of sleep altogether: the pockets are again what they were, but for what goes along. */
    static void out(ServerPlayerEntity p, Dreamer d, Suite s) {
        if (!aside(d)) {
            return;
        }
        p.closeHandledScreen();
        PlayerInventory inv = p.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (!stack.isEmpty() && !crosses(p, stack)) {
                leave(s, p, stack);
                inv.setStack(i, ItemStack.EMPTY);
            }
        }
        // each thing goes back to where it was; what has got into its place in the meantime makes room for it
        List<ItemStack> moved = new ArrayList<>();
        for (NbtElement e : d.memory.getList(ASIDE, NbtElement.COMPOUND_TYPE)) {
            NbtCompound c = (NbtCompound)e;
            int at = c.getInt("At");
            ItemStack back = ItemStack.fromNbt(c);
            if (back.isEmpty() || at < 0 || at >= inv.size()) {
                continue;
            }
            if (!inv.getStack(at).isEmpty()) {
                moved.add(inv.getStack(at));
            }
            inv.setStack(at, back);
        }
        for (ItemStack stack : moved) {
            if (!inv.insertStack(stack) && !stack.isEmpty()) {
                leave(s, p, stack);
            }
        }
        d.memory.remove(ASIDE);
        DreamerState.of(p.getServer()).markDirty();
        p.currentScreenHandler.sendContentUpdates();
    }

    private static void leave(Suite s, ServerPlayerEntity p, ItemStack stack) {
        if (s == null) {
            // (there is no such number any more: then it lies where they stand)
            p.dropItem(stack.copy(), false);
            return;
        }
        s.left.computeIfAbsent(p.getUuid(), k -> new NbtList()).add(stack.writeNbt(new NbtCompound()));
        OwnState.of(p.getServer()).markDirty();
    }

    /** Whoever comes in awake finds by the door what waits there for them, as much of it as there is room for in their pockets. */
    static void hand(ServerPlayerEntity p, Suite s) {
        NbtList waits = s.left.remove(p.getUuid());
        if (waits == null) {
            return;
        }
        NbtList rest = new NbtList();
        boolean any = false;
        for (NbtElement e : waits) {
            ItemStack stack = ItemStack.fromNbt((NbtCompound)e);
            int n = stack.getCount();
            p.getInventory().insertStack(stack);
            any |= stack.getCount() < n;
            if (!stack.isEmpty()) {
                rest.add(stack.writeNbt(new NbtCompound()));
            }
        }
        if (!rest.isEmpty()) {
            s.left.put(p.getUuid(), rest);
        }
        if (any) {
            p.playSound(HotelSounds.SUITCASE_OPENS, SoundCategory.PLAYERS, 0.7F, 1.0F);
        }
        OwnState.of(p.getServer()).markDirty();
    }
}
