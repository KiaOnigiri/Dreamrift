package com.windykindy49.dreamrift.bed;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

/** What is remembered of every room between one coming and the next: how its night stands, what lies in it, what is to be put back. */
public final class BedState extends PersistentState {
    private final Map<Integer, NbtCompound> rooms = new HashMap<>();

    public static BedState of(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(BedState::read, BedState::new, "dreamrift_bed_rooms");
    }

    /** The record of the room on this plot. Whoever takes it means to write in it. */
    public NbtCompound room(int plot) {
        this.markDirty();
        return this.rooms.computeIfAbsent(plot, p -> new NbtCompound());
    }

    public boolean has(int plot) {
        return this.rooms.containsKey(plot);
    }

    private static BedState read(NbtCompound nbt) {
        BedState s = new BedState();
        for (NbtElement e : nbt.getList("rooms", NbtElement.COMPOUND_TYPE)) {
            NbtCompound r = (NbtCompound)e;
            s.rooms.put(r.getInt("plot"), r.getCompound("room"));
        }
        return s;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        NbtList all = new NbtList();
        this.rooms.forEach((plot, room) -> {
            NbtCompound r = new NbtCompound();
            r.putInt("plot", plot);
            r.put("room", room);
            all.add(r);
        });
        nbt.put("rooms", all);
        return nbt;
    }
}
