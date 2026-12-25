package com.windykindy49.dreamrift.bed;

import com.windykindy49.dreamrift.core.Dreamer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * One comes into the room with nothing but what one had there: the pockets of the dream are laid aside at the bed and the pockets of the
 * room taken up, and on going out it is done the other way about. So nothing of the room gets out but by the shoe box. Both lie in what
 * the mod remembers of the dreamer, so a server that goes down in the middle of a night loses nothing.
 */
public final class Pockets {
    private static final String ASIDE = "bed_aside", OWN = "bed_pockets", CAME = "bed_came_with";

    private Pockets() {
    }

    /** Whether the pockets of the dream are laid aside, which is to say whether one is in the room. */
    public static boolean aside(Dreamer d) {
        return d.memory.contains(ASIDE);
    }

    static void in(ServerPlayerEntity player, Dreamer d) {
        if (aside(d)) {
            return;
        }
        PlayerInventory inv = player.getInventory();
        put(d, ASIDE, inv);
        inv.clear();
        inv.readNbt(d.memory.getCompound(OWN).getList("items", NbtElement.COMPOUND_TYPE));
        inv.selectedSlot = Math.min(8, d.memory.getCompound(OWN).getInt("slot"));
        d.memory.put(CAME, d.memory.getCompound(OWN).copy());
        player.currentScreenHandler.sendContentUpdates();
        player.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket(inv.selectedSlot));
    }

    static void out(ServerPlayerEntity player, Dreamer d) {
        if (!aside(d)) {
            return;
        }
        PlayerInventory inv = player.getInventory();
        ItemStack cursor = player.currentScreenHandler.getCursorStack();
        if (!cursor.isEmpty()) {
            player.currentScreenHandler.setCursorStack(ItemStack.EMPTY);
            inv.insertStack(cursor);
        }
        put(d, OWN, inv);
        inv.clear();
        inv.readNbt(d.memory.getCompound(ASIDE).getList("items", NbtElement.COMPOUND_TYPE));
        inv.selectedSlot = Math.min(8, d.memory.getCompound(ASIDE).getInt("slot"));
        d.memory.remove(ASIDE);
        player.currentScreenHandler.sendContentUpdates();
        player.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket(inv.selectedSlot));
    }

    private static void put(Dreamer d, String key, PlayerInventory inv) {
        NbtCompound n = new NbtCompound();
        n.put("items", inv.writeNbt(new NbtList()));
        n.putInt("slot", inv.selectedSlot);
        d.memory.put(key, n);
    }

    /** Takes out of the pockets everything that was not in them when one came in tonight: what one who falls asleep over it, or falls, leaves lying. */
    static List<ItemStack> foundTonight(ServerPlayerEntity player, Dreamer d) {
        List<ItemStack> had = new ArrayList<>();
        for (NbtElement e : d.memory.getCompound(CAME).getList("items", NbtElement.COMPOUND_TYPE)) {
            ItemStack s = ItemStack.fromNbt((NbtCompound)e);
            if (!s.isEmpty()) {
                had.add(s);
            }
        }
        List<ItemStack> found = new ArrayList<>();
        PlayerInventory inv = player.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack s = inv.getStack(i);
            if (s.isEmpty()) {
                continue;
            }
            int left = s.getCount();
            for (ItemStack h : had) {
                // (a torch that burnt down a little is the same torch)
                if (left > 0 && !h.isEmpty() && (s.isStackable() ? ItemStack.canCombine(h, s) : h.isOf(s.getItem()))) {
                    int same = Math.min(left, h.getCount());
                    h.decrement(same);
                    left -= same;
                }
            }
            if (left > 0) {
                found.add(s.split(left));
            }
        }
        return found;
    }
}
