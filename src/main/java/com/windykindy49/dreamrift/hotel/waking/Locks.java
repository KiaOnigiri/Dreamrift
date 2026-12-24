package com.windykindy49.dreamrift.hotel.waking;

import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.LockableContainerBlockEntity;
import net.minecraft.block.enums.ChestType;
import net.minecraft.nbt.NbtCompound;

/** The game's own locks on containers, which want a thing with the right name; a hairpin does without the name. A chest of two halves has two of them. */
public final class Locks {
    private Locks() {
    }

    private static boolean shut(LockableContainerBlockEntity c) {
        return !c.createNbt().getString("Lock").isEmpty();
    }

    /** The other half of a chest of two, or null. */
    private static LockableContainerBlockEntity half(LockableContainerBlockEntity c) {
        BlockState st = c.getCachedState();
        return st.getBlock() instanceof ChestBlock && st.get(ChestBlock.CHEST_TYPE) != ChestType.SINGLE && c.getWorld() != null
            && c.getWorld().getBlockEntity(c.getPos().offset(ChestBlock.getFacing(st))) instanceof LockableContainerBlockEntity o ? o : null;
    }

    public static boolean locked(LockableContainerBlockEntity c) {
        LockableContainerBlockEntity o = half(c);
        return shut(c) || o != null && shut(o);
    }

    public static void unlock(LockableContainerBlockEntity c) {
        open(c);
        LockableContainerBlockEntity o = half(c);
        if (o != null) {
            open(o);
        }
    }

    private static void open(LockableContainerBlockEntity c) {
        NbtCompound n = c.createNbt();
        n.remove("Lock");
        c.readNbt(n);
        c.markDirty();
    }
}
