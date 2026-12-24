package com.windykindy49.dreamrift.hotel.waking;

import net.minecraft.block.entity.LockableContainerBlockEntity;
import net.minecraft.nbt.NbtCompound;

/** The game's own locks on containers, which want a thing with the right name; a hairpin does without the name. */
public final class Locks {
    private Locks() {
    }

    public static boolean locked(LockableContainerBlockEntity c) {
        return !c.createNbt().getString("Lock").isEmpty();
    }

    public static void unlock(LockableContainerBlockEntity c) {
        NbtCompound n = c.createNbt();
        n.remove("Lock");
        c.readNbt(n);
        c.markDirty();
    }
}
