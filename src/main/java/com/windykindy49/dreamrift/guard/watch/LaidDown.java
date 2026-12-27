package com.windykindy49.dreamrift.guard.watch;

import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

/**
 * The guards whose candle is out for good. What each of them wore hangs on its stand again; so if another of the same candle turns up afterwards, out of a jar some other mod has put it in, a structure that was
 * saved with it, or a piece of the world as it was before, there is nothing in it, and it is gone at once.
 */
final class LaidDown extends PersistentState {
    /** So many are remembered; the oldest are forgotten first. */
    private static final int KEPT = 8192;
    private final Set<UUID> gone = new LinkedHashSet<>();

    private LaidDown() {
    }

    static LaidDown of(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(LaidDown::read, LaidDown::new, "dreamrift_candles");
    }

    boolean has(UUID candle) {
        return this.gone.contains(candle);
    }

    void add(UUID candle) {
        if (this.gone.add(candle)) {
            for (Iterator<UUID> old = this.gone.iterator(); this.gone.size() > KEPT; ) {
                old.next();
                old.remove();
            }
            this.markDirty();
        }
    }

    private static LaidDown read(NbtCompound nbt) {
        LaidDown s = new LaidDown();
        for (NbtElement e : nbt.getList("gone", NbtElement.INT_ARRAY_TYPE)) {
            s.gone.add(NbtHelper.toUuid(e));
        }
        return s;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        NbtList all = new NbtList();
        this.gone.forEach(u -> all.add(NbtHelper.fromUuid(u)));
        nbt.put("gone", all);
        return nbt;
    }
}
