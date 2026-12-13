package com.windykindy49.dreamrift.plane;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.entity.DoubleEntity;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * One's double. While a dreamer walks the plane the way they go is remembered. The next time they come out onto the plane, a shadow in
 * their own shape stands where they set out then. Touched, it runs the same way; the dreamer who is at the end of that way before it
 * has the dreams it carries.
 */
public final class Doubles {
    /** A spot of the way is remembered every so many ticks, if one has gone at least so far from the last, and no more than so many of them. */
    public static final int EVERY = 20, MOST = 400;
    public static final double STEP = 3.0;
    /** A step longer than this is not walking: the way before it is forgotten, and a new one begins. */
    public static final double BREAK = 14.0;
    /** A way worth running: so long at the least, and ending so far from where it began. */
    public static final double LEAST_WAY = 60.0, LEAST_ACROSS = 40.0;
    /** How fast the double runs, in blocks a tick: a little faster than a walk, slower than a run. */
    public static final double PACE = 0.235;
    /** It shows itself when the dreamer is this near the beginning of the way, and the end is reached this near its last spot. */
    public static final double SHOWS = 32.0, REACHED = 4.0;
    /** What it carries: half of what the dreamer gathered in the sleep of that walk, but no fewer and no more than this. */
    public static final int DREAMS_MIN = 4, DREAMS_MAX = 16;
    /** Having come to the end first, it stands there this long before it goes. */
    public static final int LINGERS = 60;
    private static final Map<UUID, DoubleEntity> OUT = new HashMap<>();

    private Doubles() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(Doubles::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> OUT.clear());
    }

    private static long pack(Vec3d at) {
        return BlockPos.asLong(MathHelper.floor(at.x), MathHelper.floor(at.y), MathHelper.floor(at.z));
    }

    private static Vec3d spot(long packed) {
        return new Vec3d(BlockPos.unpackLongX(packed) + 0.5, BlockPos.unpackLongY(packed), BlockPos.unpackLongZ(packed) + 0.5);
    }

    /** The spots of a remembered way, in the order they were walked. */
    public static List<Vec3d> way(NbtCompound walk) {
        List<Vec3d> out = new ArrayList<>();
        for (long l : walk.getLongArray("way")) {
            out.add(spot(l));
        }
        return out;
    }

    public static double length(List<Vec3d> way) {
        double sum = 0.0;
        for (int i = 1; i < way.size(); i++) {
            sum += way.get(i).distanceTo(way.get(i - 1));
        }
        return sum;
    }

    /** Whether a way is one a double would run. */
    public static boolean worth(List<Vec3d> way) {
        return way.size() >= 2 && length(way) >= LEAST_WAY && way.get(0).distanceTo(way.get(way.size() - 1)) >= LEAST_ACROSS;
    }

    /** One more spot of the way the dreamer is walking tonight, if they have gone far enough from the last. */
    public static void remember(ServerPlayerEntity player, Dreamer d) {
        // nor is the way through a nest a way a double could run: it is not there the next night
        if (!player.isOnGround() || player.hasVehicle() || player.isSpectator() || NestRun.inside(player)) {
            return;
        }
        NbtCompound today = d.memory.getCompound("walk_today");
        long[] way = today.getLongArray("way");
        Vec3d here = new Vec3d(player.getX(), player.getY(), player.getZ());
        if (way.length > 0) {
            double far = spot(way[way.length - 1]).distanceTo(spot(pack(here)));
            if (far > BREAK) {
                // carried, or thrown, or through a hidden way: what a double could not follow on foot
                way = new long[0];
            } else if (far < STEP || way.length >= MOST) {
                return;
            }
        }
        long[] grown = java.util.Arrays.copyOf(way, way.length + 1);
        grown[way.length] = pack(here);
        today.putLongArray("way", grown);
        d.memory.put("walk_today", today);
    }

    /** The dreamer lies down: tonight's way begins from nothing. */
    public static void onSleep(ServerPlayerEntity player, Dreamer d) {
        d.memory.remove("walk_today");
    }

    /** The dreamer wakes: the way walked tonight, if it was one worth running, is what the double will run next time. */
    public static void onWake(ServerPlayerEntity player, Dreamer d, int gathered) {
        DoubleEntity out = OUT.remove(player.getUuid());
        NbtCompound was = d.memory.getCompound("walk_before");
        if (out != null) {
            if (out.isRunning()) {
                // a race that was left is a race that was lost
                was.putBoolean("run", true);
            }
            out.discard();
        }
        NbtCompound today = d.memory.getCompound("walk_today");
        d.memory.remove("walk_today");
        if (worth(way(today))) {
            NbtCompound kept = new NbtCompound();
            kept.putLongArray("way", today.getLongArray("way"));
            kept.putInt("dreams", MathHelper.clamp(gathered / 2, DREAMS_MIN, DREAMS_MAX));
            d.memory.put("walk_before", kept);
        } else if (was.getBoolean("run")) {
            d.memory.remove("walk_before");
        } else if (!was.isEmpty()) {
            d.memory.put("walk_before", was);
        }
    }

    /** The double of this dreamer, if it is out on the plane now. */
    public static DoubleEntity of(UUID dreamer) {
        DoubleEntity out = OUT.get(dreamer);
        return out == null || out.isRemoved() ? null : out;
    }

    /** Whether this dreamer has a way that a double has not run yet. */
    public static boolean waiting(Dreamer d) {
        NbtCompound was = d.memory.getCompound("walk_before");
        return !was.getBoolean("run") && worth(way(was));
    }

    private static void tick(MinecraftServer server) {
        ServerWorld plane = Plane.world(server);
        if (plane == null) {
            return;
        }
        boolean second = server.getTicks() % EVERY == 9;
        for (ServerPlayerEntity player : plane.getPlayers()) {
            if (!SleepManager.isAsleep(player) || player.isSpectator()) {
                continue;
            }
            Dreamer d = DreamerState.of(player);
            if (second) {
                remember(player, d);
            }
            DoubleEntity out = of(player.getUuid());
            if (out == null) {
                if (second && waiting(d)) {
                    List<Vec3d> way = way(d.memory.getCompound("walk_before"));
                    Vec3d from = way.get(0);
                    if (player.squaredDistanceTo(from) <= SHOWS * SHOWS && plane.isChunkLoaded(MathHelper.floor(from.x) >> 4, MathHelper.floor(from.z) >> 4)) {
                        show(plane, player, way);
                    }
                }
                continue;
            }
            if (!out.isRunning()) {
                continue;
            }
            Vec3d end = out.end();
            if (!out.arrived() && player.squaredDistanceTo(end) <= REACHED * REACHED) {
                won(plane, player, d, out);
            } else if (out.arrived() && out.stood() >= LINGERS) {
                lost(plane, player, d, out);
            } else if (server.getTicks() % 10 == 0) {
                // the end of the way shows from far off, to the one whose way it is
                plane.spawnParticles(player, ModParticles.DREAM_DUST, true, end.x, end.y + 3.0, end.z, 12, 0.15, 2.5, 0.15, 0.0);
            }
        }
        // a double whose dreamer has gone off the plane does not wait: a race that was left is a race that was lost
        for (java.util.Iterator<Map.Entry<UUID, DoubleEntity>> it = OUT.entrySet().iterator(); it.hasNext();) {
            Map.Entry<UUID, DoubleEntity> e = it.next();
            ServerPlayerEntity owner = server.getPlayerManager().getPlayer(e.getKey());
            if (e.getValue().isRemoved()) {
                it.remove();
            } else if (owner == null || owner.getWorld() != plane || !SleepManager.isAsleep(owner)) {
                if (owner != null && e.getValue().isRunning()) {
                    Dreamer d = DreamerState.of(owner);
                    NbtCompound was = d.memory.getCompound("walk_before");
                    was.putBoolean("run", true);
                    d.memory.put("walk_before", was);
                }
                e.getValue().discard();
                it.remove();
            }
        }
    }

    /** The double stands at the beginning of the way. */
    public static DoubleEntity show(ServerWorld plane, ServerPlayerEntity player, List<Vec3d> way) {
        DoubleEntity out = ModEntities.DOUBLE.create(plane);
        Vec3d from = way.get(0);
        out.refreshPositionAndAngles(from.x, from.y, from.z, 0.0F, 0.0F);
        out.setup(player.getUuid(), player.getGameProfile().getName(), DoubleEntity.HOW, player.getGameProfile().getName(), true, "");
        out.way(way);
        plane.spawnEntity(out);
        OUT.put(player.getUuid(), out);
        player.sendMessage(Text.translatable("message.dreamrift.double.waits").formatted(Formatting.LIGHT_PURPLE), false);
        Sonnik.learn(player, "double");
        return out;
    }

    /** Someone lays a hand on a double: its own dreamer sets it running. */
    public static void touch(ServerPlayerEntity player, DoubleEntity out) {
        if (!player.getUuid().equals(out.getWho())) {
            player.sendMessage(Text.translatable("message.dreamrift.double.other", out.getWhoName()).formatted(Formatting.GRAY), true);
            return;
        }
        if (out.isRunning()) {
            return;
        }
        out.run();
        player.sendMessage(Text.translatable("message.dreamrift.double.runs").formatted(Formatting.LIGHT_PURPLE), false);
        player.getWorld().playSound(null, out.getBlockPos(), ModSounds.DOUBLE_RUNS, SoundCategory.NEUTRAL, 0.9F, 1.0F);
    }

    private static void done(ServerWorld plane, Dreamer d, DoubleEntity out) {
        NbtCompound was = d.memory.getCompound("walk_before");
        was.putBoolean("run", true);
        d.memory.put("walk_before", was);
        plane.spawnParticles(ModParticles.NIGHTMARE_DUST, out.getX(), out.getY() + 0.9, out.getZ(), 40, 0.3, 0.8, 0.3, 0.03);
        OUT.remove(out.getWho());
        out.discard();
    }

    private static void won(ServerWorld plane, ServerPlayerEntity player, Dreamer d, DoubleEntity out) {
        int dreams = MathHelper.clamp(d.memory.getCompound("walk_before").getInt("dreams"), DREAMS_MIN, DREAMS_MAX);
        ItemStack stack = new ItemStack(ModItems.DREAM, dreams);
        if (!player.getInventory().insertStack(stack)) {
            ItemEntity dropped = player.dropItem(stack, false);
            if (dropped != null) {
                dropped.setPickupDelay(0);
            }
        }
        d.bump("doubles_beaten", 1);
        player.sendMessage(Text.translatable("message.dreamrift.double.won", dreams).formatted(Formatting.GOLD), false);
        plane.playSound(null, player.getBlockPos(), ModSounds.DOUBLE_WON, SoundCategory.PLAYERS, 0.9F, 1.0F);
        done(plane, d, out);
    }

    private static void lost(ServerWorld plane, ServerPlayerEntity player, Dreamer d, DoubleEntity out) {
        player.sendMessage(Text.translatable("message.dreamrift.double.lost").formatted(Formatting.GRAY), false);
        plane.playSound(null, out.getBlockPos(), ModSounds.DOUBLE_LOST, SoundCategory.NEUTRAL, 0.9F, 1.0F);
        done(plane, d, out);
    }

    public static void reset() {
        OUT.values().forEach(e -> e.discard());
        OUT.clear();
    }
}
