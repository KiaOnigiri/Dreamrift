package com.windykindy49.dreamrift.guard.strange;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;

/**
 * Which door to nowhere leads to which. A door that is set down looks for one of the same master's that has none yet, and from then on they are a pair, wherever they stand; if one of them is taken away the other
 * waits for the next. Of each pair one stands on the roll of the guards, the one that was there first, for it takes two of them to do the work of one.
 */
final class NowhereDoors extends PersistentState {
    /** One of them: where it stands, whose it is, where the other one stands (its key; null if there is none), and whether it is the one on the roll. */
    static final class Leaf {
        final String world;
        final BlockPos pos;
        final UUID owner;
        private String other;
        private boolean counts;

        private Leaf(String world, BlockPos pos, UUID owner) {
            this.world = world;
            this.pos = pos.toImmutable();
            this.owner = owner;
        }

        ServerWorld in(MinecraftServer server) {
            return server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(this.world)));
        }

        boolean counts() {
            return this.counts;
        }
    }

    private final Map<String, Leaf> all = new LinkedHashMap<>();

    private NowhereDoors() {
    }

    static NowhereDoors of(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(NowhereDoors::read, NowhereDoors::new, "dreamrift_nowhere");
    }

    private static String key(String world, BlockPos pos) {
        return world + "/" + pos.asLong();
    }

    private static String key(ServerWorld world, BlockPos pos) {
        return key(world.getRegistryKey().getValue().toString(), pos);
    }

    Leaf at(ServerWorld world, BlockPos pos) {
        return this.all.get(key(world, pos));
    }

    /** The other one of this pair, or null if there is none. */
    Leaf other(ServerWorld world, BlockPos pos) {
        Leaf l = this.at(world, pos);
        return l == null || l.other == null ? null : this.all.get(l.other);
    }

    /** All in this world that stand so near a spot. */
    List<Leaf> about(ServerWorld world, BlockPos pos, double reach) {
        String in = world.getRegistryKey().getValue().toString();
        return this.all.values().stream().filter(l -> l.world.equals(in) && l.pos.isWithinDistance(pos, reach)).toList();
    }

    /** The one of this master's that has no other yet: the one that has waited longest. */
    Leaf lone(UUID owner) {
        for (Leaf l : this.all.values()) {
            if (l.other == null && l.owner.equals(owner)) {
                return l;
            }
        }
        return null;
    }

    /** One is set down here. Returns the one it belongs with from now on, or null if it has to wait for one. */
    Leaf hang(ServerWorld world, BlockPos pos, UUID owner) {
        Leaf was = this.at(world, pos);
        if (was != null) {
            this.take(world, pos);
        }
        Leaf with = this.lone(owner), l = new Leaf(world.getRegistryKey().getValue().toString(), pos, owner);
        String k = key(world, pos);
        this.all.put(k, l);
        if (with == null) {
            l.counts = true;
        } else {
            l.other = key(with.world, with.pos);
            with.other = k;
        }
        this.markDirty();
        return with;
    }

    /** The one that stood here is gone. Returns the one it leaves behind, or null. */
    Leaf take(ServerWorld world, BlockPos pos) {
        Leaf l = this.all.remove(key(world, pos)), left = l == null || l.other == null ? null : this.all.get(l.other);
        if (left != null) {
            left.other = null;
            left.counts = true;
        }
        if (l != null) {
            this.markDirty();
        }
        return left;
    }

    /** Strikes off one that has gone without a word. */
    void drop(Leaf l) {
        Leaf left = l.other == null ? null : this.all.get(l.other);
        if (left != null) {
            left.other = null;
            left.counts = true;
        }
        this.all.remove(key(l.world, l.pos));
        this.markDirty();
    }

    private static NowhereDoors read(NbtCompound nbt) {
        NowhereDoors d = new NowhereDoors();
        for (NbtElement e : nbt.getList("doors", NbtElement.COMPOUND_TYPE)) {
            NbtCompound c = (NbtCompound)e;
            Leaf l = new Leaf(c.getString("world"), BlockPos.fromLong(c.getLong("pos")), c.getUuid("owner"));
            l.other = c.contains("other") ? c.getString("other") : null;
            l.counts = c.getBoolean("counts");
            d.all.put(key(l.world, l.pos), l);
        }
        return d;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        NbtList list = new NbtList();
        for (Leaf l : this.all.values()) {
            NbtCompound c = new NbtCompound();
            c.putString("world", l.world);
            c.putLong("pos", l.pos.asLong());
            c.putUuid("owner", l.owner);
            if (l.other != null) {
                c.putString("other", l.other);
            }
            c.putBoolean("counts", l.counts);
            list.add(c);
        }
        nbt.put("doors", list);
        return nbt;
    }
}
