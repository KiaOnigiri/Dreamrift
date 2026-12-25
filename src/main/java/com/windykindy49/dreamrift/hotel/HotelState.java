package com.windykindy49.dreamrift.hotel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtIntArray;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

/** What the hotel remembers with the world: the boxes that still have something standing in them, the number of the next stay, and the guest book. */
public final class HotelState extends PersistentState {
    /** One guest's lines in the guest book. */
    public static final class Line {
        public String name = "";
        /** The highest number ever reached, the most numbers gone through in a single night, and how many nights were spent. */
        public int best, night, nights;
        /** What the guest wrote in the book, "" for nothing; and on what day. */
        public String words = "";
        public long day;
    }

    final List<int[]> dirty = new ArrayList<>();
    public final Map<UUID, Line> book = new HashMap<>();
    private int nextStay = 1;

    public static HotelState of(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(HotelState::read, HotelState::new, "dreamrift_hotel");
    }

    int nextStay() {
        this.markDirty();
        return this.nextStay++;
    }

    /** Something is about to stand in this box: if the server goes down before it is taken away, it is known where to clear. */
    void standing(int[] box) {
        this.dirty.add(box);
        this.markDirty();
    }

    void cleared(int[] box) {
        this.dirty.removeIf(b -> b[0] >= box[0] && b[1] >= box[1] && b[2] >= box[2] && b[3] <= box[3] && b[4] <= box[4] && b[5] <= box[5]);
        this.markDirty();
    }

    /** Whether anything known to stand touches this box. */
    boolean touches(int[] box) {
        for (int[] o : this.dirty) {
            if (o[0] <= box[3] && o[3] >= box[0] && o[1] <= box[4] && o[4] >= box[1] && o[2] <= box[5] && o[5] >= box[2]) {
                return true;
            }
        }
        return false;
    }

    public Line line(UUID who) {
        this.markDirty();
        return this.book.computeIfAbsent(who, k -> new Line());
    }

    @Override
    public NbtCompound writeNbt(NbtCompound n) {
        n.putInt("nextStay", this.nextStay);
        NbtList boxes = new NbtList();
        for (int[] b : this.dirty) {
            boxes.add(new NbtIntArray(b));
        }
        n.put("dirty", boxes);
        NbtList lines = new NbtList();
        this.book.forEach((id, l) -> {
            NbtCompound c = new NbtCompound();
            c.putUuid("id", id);
            c.putString("name", l.name);
            c.putInt("best", l.best);
            c.putInt("night", l.night);
            c.putInt("nights", l.nights);
            c.putString("words", l.words);
            c.putLong("day", l.day);
            lines.add(c);
        });
        n.put("book", lines);
        return n;
    }

    private static HotelState read(NbtCompound n) {
        HotelState s = new HotelState();
        s.nextStay = Math.max(1, n.getInt("nextStay"));
        NbtList boxes = n.getList("dirty", NbtElement.INT_ARRAY_TYPE);
        for (int i = 0; i < boxes.size(); i++) {
            int[] b = boxes.getIntArray(i);
            if (b.length == 6) {
                s.dirty.add(Arrays.copyOf(b, 6));
            }
        }
        for (NbtElement e : n.getList("book", NbtElement.COMPOUND_TYPE)) {
            NbtCompound c = (NbtCompound)e;
            Line l = new Line();
            l.name = c.getString("name");
            l.best = c.getInt("best");
            l.night = c.getInt("night");
            l.nights = c.getInt("nights");
            l.words = c.getString("words");
            l.day = c.getLong("day");
            s.book.put(c.getUuid("id"), l);
        }
        return s;
    }
}
