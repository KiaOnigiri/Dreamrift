package com.windykindy49.dreamrift.hotel.own;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

/** The board behind the desk with all the numbers that are somebody's own. It is kept with the world; what stands in the rooms is kept with their ground. */
public final class OwnState extends PersistentState {
    private final List<Suite> suites = new ArrayList<>();
    private int nextKey = 1;

    public static OwnState of(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(OwnState::read, OwnState::new, "dreamrift_own_rooms");
    }

    public List<Suite> all() {
        return this.suites;
    }

    /** The number that belongs to this guest, or null. */
    public Suite of(UUID owner) {
        for (Suite s : this.suites) {
            if (s.owner.equals(owner)) {
                return s;
            }
        }
        return null;
    }

    public Suite numbered(int number) {
        for (Suite s : this.suites) {
            if (s.number == number) {
                return s;
            }
        }
        return null;
    }

    public Suite slot(int slot) {
        return slot >= 0 && slot < this.suites.size() ? this.suites.get(slot) : null;
    }

    Suite add(UUID owner, String name) {
        Suite s = new Suite(this.suites.size(), owner, name);
        this.suites.add(s);
        this.markDirty();
        return s;
    }

    /** Cuts a key that fits nothing yet. */
    int cut() {
        this.markDirty();
        return this.nextKey++;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound n) {
        n.putInt("nextKey", this.nextKey);
        NbtList list = new NbtList();
        this.suites.forEach(s -> list.add(s.write()));
        n.put("suites", list);
        return n;
    }

    private static OwnState read(NbtCompound n) {
        OwnState st = new OwnState();
        st.nextKey = Math.max(1, n.getInt("nextKey"));
        for (NbtElement e : n.getList("suites", NbtElement.COMPOUND_TYPE)) {
            // (their places in the list are where they lie in the world)
            st.suites.add(Suite.read((NbtCompound)e));
        }
        return st;
    }
}
