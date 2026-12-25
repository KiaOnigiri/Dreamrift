package com.windykindy49.dreamrift.hotel.waking;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;

/** Which two of the doors one goes through belong together, and where they hang. Every world has a list of its own: a door does not lead out of it. */
public final class Pairs extends PersistentState {
    /** So far apart the two may hang, in blocks. */
    public static int FAR = 128;
    private final Map<UUID, List<BlockPos>> hung = new HashMap<>();

    public static Pairs of(ServerWorld world) {
        return world.getPersistentStateManager().getOrCreate(Pairs::read, Pairs::new, "dreamrift_hotel_pairs");
    }

    public void hang(UUID pair, BlockPos pos) {
        List<BlockPos> l = this.hung.computeIfAbsent(pair, k -> new ArrayList<>());
        if (!l.contains(pos)) {
            l.add(pos.toImmutable());
            this.markDirty();
        }
    }

    public void take(UUID pair, BlockPos pos) {
        List<BlockPos> l = this.hung.get(pair);
        if (l != null && l.remove(pos)) {
            if (l.isEmpty()) {
                this.hung.remove(pair);
            }
            this.markDirty();
        }
    }

    /** The other door of the pair, if it hangs near enough; null if there is none. */
    public BlockPos other(UUID pair, BlockPos pos) {
        for (BlockPos p : this.hung.getOrDefault(pair, List.of())) {
            if (!p.equals(pos) && p.isWithinDistance(pos, FAR)) {
                return p;
            }
        }
        return null;
    }

    /** Whether the other one hangs in this world at all, however far. */
    public boolean lonely(UUID pair, BlockPos pos) {
        return this.hung.getOrDefault(pair, List.of()).stream().allMatch(p -> p.equals(pos));
    }

    @Override
    public NbtCompound writeNbt(NbtCompound n) {
        NbtList all = new NbtList();
        this.hung.forEach((id, l) -> {
            NbtCompound c = new NbtCompound();
            c.putUuid("Pair", id);
            c.putLongArray("At", l.stream().mapToLong(BlockPos::asLong).toArray());
            all.add(c);
        });
        n.put("Pairs", all);
        return n;
    }

    private static Pairs read(NbtCompound n) {
        Pairs s = new Pairs();
        for (NbtElement e : n.getList("Pairs", NbtElement.COMPOUND_TYPE)) {
            NbtCompound c = (NbtCompound)e;
            List<BlockPos> l = new ArrayList<>();
            for (long p : c.getLongArray("At")) {
                l.add(BlockPos.fromLong(p));
            }
            s.hung.put(c.getUuid("Pair"), l);
        }
        return s;
    }
}
