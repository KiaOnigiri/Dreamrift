package com.windykindy49.dreamrift.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

/**
 * Where each player spends their time. Every ten seconds the chunk a player stands in gets a mark; the most marked places are remembered
 * block by block and become the islands of that player's dream. Nothing here is shown to or changes anything for a player without devices.
 */
public final class Visits {
    public static final int EVERY = 200;
    public static final int ISLANDS = 5;
    public static final int RADIUS = 7;
    private static final int KEEP = 32;
    private static long REFRESH_DAYS = 3L;

    private Visits() {
    }

    public static final class Place {
        public String world = "minecraft:overworld";
        public int x, y, z;
        public float count;
        public long snapDay = -1L;
        public boolean pinned;
        public NbtCompound snapshot;

        public long key() {
            return cell(this.world, this.x >> 4, this.z >> 4);
        }

        public NbtCompound write() {
            NbtCompound n = new NbtCompound();
            n.putString("world", this.world);
            n.putInt("x", this.x);
            n.putInt("y", this.y);
            n.putInt("z", this.z);
            n.putFloat("count", this.count);
            n.putLong("snapDay", this.snapDay);
            n.putBoolean("pinned", this.pinned);
            if (this.snapshot != null) {
                n.put("snapshot", this.snapshot);
            }
            return n;
        }

        public static Place read(NbtCompound n) {
            Place p = new Place();
            p.world = n.getString("world");
            p.x = n.getInt("x");
            p.y = n.getInt("y");
            p.z = n.getInt("z");
            p.count = n.getFloat("count");
            p.snapDay = n.getLong("snapDay");
            p.pinned = n.getBoolean("pinned");
            if (n.contains("snapshot")) {
                p.snapshot = n.getCompound("snapshot");
            }
            return p;
        }
    }

    public static long cell(String world, int cx, int cz) {
        return ((long)world.hashCode() << 40) ^ ((long)(cx & 0xFFFFF) << 20) ^ (long)(cz & 0xFFFFF);
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(Visits::tick);
    }

    private static void tick(MinecraftServer server) {
        if (server.getTicks() % EVERY != 0) {
            return;
        }
        long day = server.getOverworld().getTimeOfDay() / 24000L;
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (player.isSpectator() || !player.isAlive() || DreamWorld.isDreamWorld(player.getWorld()) || com.windykindy49.dreamrift.deep.Deep.is(player.getWorld())) {
                continue;
            }
            mark(player, DreamerState.of(player), day);
        }
    }

    /** One mark for the place the player stands in; public so a test can age a place without waiting. */
    public static void mark(ServerPlayerEntity player, Dreamer d, long day) {
        String world = player.getWorld().getRegistryKey().getValue().toString();
        BlockPos at = player.getBlockPos();
        long key = cell(world, at.getX() >> 4, at.getZ() >> 4);
        // a place that was given to the Eater is not remembered again
        if (com.windykindy49.dreamrift.plane.Nest.given(d, key)) {
            return;
        }
        Place p = d.places.get(key);
        if (p == null) {
            p = new Place();
            p.world = world;
            p.x = at.getX();
            p.y = at.getY();
            p.z = at.getZ();
            d.places.put(key, p);
        }
        p.count += 1.0F;
        // a place that is among the most lived-in is remembered as it looks now, and looked at again every few days
        if (player.isOnGround() && (p.snapshot == null || day - p.snapDay >= REFRESH_DAYS) && top(d, ISLANDS + 1).contains(p)) {
            p.x = at.getX();
            p.y = at.getY();
            p.z = at.getZ();
            p.snapshot = Snapshot.capture((ServerWorld)player.getWorld(), at, RADIUS, 4, 8);
            p.snapDay = day;
        }
        if (d.count("visit_day") != (int)day) {
            // once a day every place fades a little, so a base left behind sinks out of the dream
            d.counters.put("visit_day", (int)day);
            d.places.values().forEach(q -> {
                if (!q.pinned) {
                    q.count *= 0.97F;
                }
            });
        }
        if (d.places.size() > KEEP) {
            List<Place> all = new ArrayList<>(d.places.values());
            all.sort(Comparator.comparingDouble(q -> q.pinned ? Float.MAX_VALUE : q.count));
            for (int i = 0; i < all.size() - KEEP; i++) {
                d.places.remove(all.get(i).key());
            }
        }
    }

    /** The {@code n} most lived-in places, most lived-in first. */
    public static List<Place> top(Dreamer d, int n) {
        List<Place> all = new ArrayList<>(d.places.values());
        all.sort(Comparator.comparingDouble((Place q) -> q.pinned ? Float.MAX_VALUE : q.count).reversed());
        return all.size() > n ? all.subList(0, n) : all;
    }
}
