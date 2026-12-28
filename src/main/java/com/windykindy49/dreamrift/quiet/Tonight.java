package com.windykindy49.dreamrift.quiet;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

/**
 * Who has been watched over tonight. Nobody has two such nights in one: however the watch has ended, and whatever has broken it off, there is no beginning it anew before the next evening. It is written down when a watch
 * begins, together with what is paid for it.
 */
final class Tonight extends PersistentState {
    private final Map<UUID, Long> had = new HashMap<>();

    private Tonight() {
    }

    private static Tonight of(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(Tonight::read, Tonight::new, "dreamrift_quiet_hour");
    }

    /** Which night it is: one and the same from one noon to the next; and where the rules of the world let the sun stand still, for as long as a day is elsewhere. */
    static long night(ServerWorld world) {
        long time = world.getGameRules().getBoolean(net.minecraft.world.GameRules.DO_DAYLIGHT_CYCLE) ? world.getTimeOfDay() : world.getTime();
        return Math.floorDiv(time - 6000L, 24000L);
    }

    static boolean had(ServerWorld world, UUID ward) {
        Long night = of(world).had.get(ward);
        return night != null && night == night(world);
    }

    static void has(ServerWorld world, UUID ward) {
        if (world != null) {
            Tonight t = of(world);
            long now = night(world);
            t.had.values().removeIf(n -> n != now);
            t.had.put(ward, now);
            t.markDirty();
        }
    }

    /** For checks: as if it had not been. */
    static void forgets(ServerWorld world) {
        of(world).had.clear();
    }

    private static Tonight read(NbtCompound nbt) {
        Tonight t = new Tonight();
        for (String key : nbt.getKeys()) {
            try {
                t.had.put(UUID.fromString(key), nbt.getLong(key));
            } catch (IllegalArgumentException e) {
                // (nobody of that name)
            }
        }
        return t;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        this.had.forEach((who, night) -> nbt.putLong(who.toString(), night));
        return nbt;
    }
}
