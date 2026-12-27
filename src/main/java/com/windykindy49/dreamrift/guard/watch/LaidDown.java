package com.windykindy49.dreamrift.guard.watch;

import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.registry.ModParticles;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;

/**
 * The guards whose candle is out for good. What each of them wore hangs on its stand again; so if another of the same candle turns up afterwards, out of a jar some other mod has put it in, a structure that was
 * saved with it, or a piece of the world as it was before, there is nothing in it, and it is gone at once. And of those that have been beaten it is written down what was knocked out of their things, for as long
 * as the night lasts: with whoever has got the better of the Dream Eater that is made good again by the morning.
 */
final class LaidDown extends PersistentState {
    /** So many are remembered; the oldest are forgotten first. */
    private static final int KEPT = 8192, KEPT_DENTS = 512;
    private final Set<UUID> gone = new LinkedHashSet<>();
    private final Map<UUID, Dents> dents = new LinkedHashMap<>();

    /** Of one stand: where it is, whose it is, and of each thing on it how much of it was gone before the guard was beaten, and how much after. */
    private static final class Dents {
        private final String world;
        private final BlockPos pos;
        private final UUID owner;
        private final Map<EquipmentSlot, int[]> of = new EnumMap<>(EquipmentSlot.class);
        /** Whether it has been dark since; and how often it has been looked for in its place in vain. */
        private boolean dark;
        private int missed;

        private Dents(String world, BlockPos pos, UUID owner) {
            this.world = world;
            this.pos = pos.toImmutable();
            this.owner = owner;
        }
    }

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
            forget(this.gone.iterator(), this.gone.size() - KEPT);
            this.markDirty();
        }
    }

    private static void forget(Iterator<?> oldest, int many) {
        for (; many > 0; many--) {
            oldest.next();
            oldest.remove();
        }
    }

    // ------------------------------------------------------------------------------------------------ what the night has knocked out of them

    /** A guard has been beaten, and is this stand now. {@code lost}: of each thing, how much of it was gone before and is gone after. */
    void beaten(ServerWorld world, BlockPos pos, UUID stand, UUID owner, Map<EquipmentSlot, int[]> lost) {
        if (owner == null || lost.isEmpty()) {
            return;
        }
        Dents now = new Dents(world.getRegistryKey().getValue().toString(), pos, owner), before = this.dents.remove(stand);
        lost.forEach((slot, n) -> {
            int[] was = before == null ? null : before.of.get(slot);
            now.of.put(slot, was != null && was[1] == n[0] ? new int[]{was[0], n[1]} : n.clone());          // (twice in one night: it is all made good)
        });
        this.dents.put(stand, now);
        forget(this.dents.keySet().iterator(), this.dents.size() - KEPT_DENTS);
        this.markDirty();
    }

    /** Asked every second. When it has been dark and is light again, whatever hangs where it hung, untouched, is as good as it was. */
    void morning(MinecraftServer server) {
        if (this.dents.isEmpty()) {
            return;
        }
        boolean dark = server.getOverworld().getTimeOfDay() % 24000L >= 12000L;
        for (Iterator<Map.Entry<UUID, Dents>> i = this.dents.entrySet().iterator(); i.hasNext(); ) {
            Map.Entry<UUID, Dents> e = i.next();
            Dents d = e.getValue();
            if (dark) {
                if (!d.dark) {
                    d.dark = true;
                    this.markDirty();
                }
                continue;
            }
            if (!d.dark) {
                continue;
            }
            ServerWorld world = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(d.world)));
            if (world != null && Muster.won(server, d.owner, Muster.Won.EATER)) {
                Entity stand = world.getEntity(e.getKey());
                HollowGuardEntity up = HollowGuardEntity.risen(e.getKey());
                if (stand instanceof ArmorStandEntity s) {
                    mend(world, s, d, s::getEquippedStack);
                } else if (up != null) {
                    mend(world, up, d, up::has);
                } else if (!world.shouldTickEntity(d.pos) || ++d.missed < 10) {
                    continue;                                                // (it is not here yet: its piece of the world is away, or has just come)
                }
            }
            i.remove();
            this.markDirty();
        }
    }

    private static void mend(ServerWorld world, Entity on, Dents d, Function<EquipmentSlot, ItemStack> has) {
        boolean any = false;
        for (Map.Entry<EquipmentSlot, int[]> e : d.of.entrySet()) {
            ItemStack s = has.apply(e.getKey());
            if (s.isDamageable() && s.getDamage() == e.getValue()[1]) {
                s.setDamage(e.getValue()[0]);
                any = true;
            }
        }
        if (any) {
            world.spawnParticles(ModParticles.DREAM_DUST, on.getX(), on.getBodyY(0.55), on.getZ(), 26, 0.28, 0.55, 0.28, 0.012);
            world.playSound(null, on.getX(), on.getBodyY(0.6), on.getZ(), Watch.GUARD_STIRS, SoundCategory.NEUTRAL, 0.5F, 1.25F);
        }
    }

    // ------------------------------------------------------------------------------------------------ what is written down

    private static LaidDown read(NbtCompound nbt) {
        LaidDown s = new LaidDown();
        for (NbtElement e : nbt.getList("gone", NbtElement.INT_ARRAY_TYPE)) {
            s.gone.add(NbtHelper.toUuid(e));
        }
        for (NbtElement e : nbt.getList("dents", NbtElement.COMPOUND_TYPE)) {
            NbtCompound c = (NbtCompound)e;
            Dents d = new Dents(c.getString("world"), BlockPos.fromLong(c.getLong("pos")), c.getUuid("owner"));
            d.dark = c.getBoolean("dark");
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                int[] of = c.getIntArray(slot.getName());
                if (of.length == 2) {
                    d.of.put(slot, of);
                }
            }
            s.dents.put(c.getUuid("stand"), d);
        }
        return s;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        NbtList all = new NbtList(), dents = new NbtList();
        this.gone.forEach(u -> all.add(NbtHelper.fromUuid(u)));
        this.dents.forEach((stand, d) -> {
            NbtCompound c = new NbtCompound();
            c.putString("world", d.world);
            c.putLong("pos", d.pos.asLong());
            c.putUuid("stand", stand);
            c.putUuid("owner", d.owner);
            c.putBoolean("dark", d.dark);
            d.of.forEach((slot, of) -> c.putIntArray(slot.getName(), of));
            dents.add(c);
        });
        nbt.put("gone", all);
        nbt.put("dents", dents);
        return nbt;
    }
}
