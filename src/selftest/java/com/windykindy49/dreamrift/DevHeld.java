package com.windykindy49.dreamrift;

import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.GameRules;
import net.minecraft.world.Heightmap;

/** What it costs a server that so many fall asleep, or creep under the bed, in one and the same tick: how long till the middle of each dream is there, and the whole of it, and how much memory is in use meanwhile. -Ddreamrift.held=1 [-Ddreamrift.heldgc=1] */
final class DevHeld {
    private static long t0, base, peak;
    private static double took;
    private static int looks;
    private static final boolean GC = "1".equals(System.getProperty("dreamrift.heldgc"));

    private static long live() {
        System.gc();
        return Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
    }

    private static boolean up(ServerWorld w, ChunkPos m, int r, boolean ticks) {
        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                if (w.getChunkManager().getWorldChunk(m.x + x, m.z + z) == null || ticks && !w.getChunkManager().isTickingFutureReady(ChunkPos.toLong(m.x + x, m.z + z))) {
                    return false;
                }
            }
        }
        return true;
    }

    private static double ms(long from) {
        return (System.nanoTime() - from) / 1e6;
    }

    private static String told(double[] all) {
        double[] s = all.clone();
        Arrays.sort(s);
        return String.format(Locale.ROOT, "%.1f to %.1f s", s[0] / 1000.0, s[s.length - 1] / 1000.0);
    }

    private static void phase(MinecraftServer server, int from, int n, boolean rooms) {
        List<ServerPlayerEntity> who = new ArrayList<>();
        double[] middle = new double[n], whole = new double[n];
        int[] plots = new int[n];
        Method ready;
        try {
            ready = Rooms.class.getDeclaredMethod("ready", ServerWorld.class, int.class);
            ready.setAccessible(true);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
        DevSelfTest.after(20, () -> {
            for (int i = 0; i < n && !rooms; i++) {
                ServerPlayerEntity q = DevSelfTest.fake(server, "Sleeper" + (from + i));
                q.teleport(DevSelfTest.ow, 0.5 + 3 * i, DevSelfTest.Y, 4.5, 0.0F, 0.0F);
                who.add(q);
            }
        });
        DevSelfTest.after(120, () -> {
            base = live();
            peak = 0L;
            looks = 0;
            t0 = System.nanoTime();
            for (int i = 0; i < n; i++) {
                if (rooms) {
                    plots[i] = 60 + from + i;
                    Rooms.keep(server, plots[i], 100);
                } else {
                    SleepManager.fallAsleep(who.get(i), false);
                    plots[i] = SleepManager.plotOf(DreamerState.of(who.get(i)));
                }
            }
            took = ms(t0);
        });
        DevSelfTest.until("held", 2600, () -> {
            ServerWorld w = rooms ? Rooms.world(server) : DreamWorld.world(server);
            if (GC && looks++ % 5 == 0) {
                peak = Math.max(peak, live());
            }
            boolean all = true;
            for (int i = 0; i < n; i++) {
                ChunkPos m = new ChunkPos(rooms ? Rooms.pos(plots[i], com.windykindy49.dreamrift.bed.room.Room.W / 2, 0, com.windykindy49.dreamrift.bed.room.Room.L / 2) : DreamWorld.origin(plots[i]));
                boolean there;
                try {
                    there = rooms ? (boolean)ready.invoke(null, w, plots[i]) : up(w, m, 2, true);
                } catch (ReflectiveOperationException e) {
                    throw new RuntimeException(e);
                }
                if (middle[i] == 0.0 && there) {
                    middle[i] = ms(t0);
                }
                if (whole[i] == 0.0 && up(w, m, rooms ? 11 : 9, false)) {
                    whole[i] = ms(t0);
                }
                all &= middle[i] > 0.0 && whole[i] > 0.0;
            }
            return all;
        });
        DevSelfTest.after(1, () -> {
            Dreamrift.LOG.info(String.format(Locale.ROOT, "SELFTEST note: HELD %d %s: begun in %.2f s, the middle there after %s, the whole after %s; memory %.0f MB before%s, %.0f after", n, rooms ? "rooms" : "dreams", took / 1000.0, told(middle), told(whole),
                base / 1048576.0, GC ? String.format(Locale.ROOT, ", %.0f at the most", peak / 1048576.0) : "", live() / 1048576.0));
            for (ServerPlayerEntity q : who) {
                SleepManager.wake(q, SleepManager.Wake.WOKEN, 0.0F, null);
                q.networkHandler.onDisconnected(net.minecraft.text.Text.literal("done"));
            }
        });
        DevSelfTest.after(240, () -> {
        });
    }

    static void script(MinecraftServer server) {
        DevSelfTest.ow = server.getOverworld();
        DevSelfTest.ow.getGameRules().get(GameRules.DO_MOB_SPAWNING).set(false, server);
        com.windykindy49.dreamrift.core.Nightmares.quiet = true;
        com.windykindy49.dreamrift.plane.Fair.forced = 0;
        for (int cz = -1; cz <= 1; cz++) {
            for (int cx = -1; cx <= 2; cx++) {
                DevSelfTest.ow.getChunk(cx, cz);
            }
        }
        DevSelfTest.Y = DevSelfTest.ow.getTopY(Heightmap.Type.WORLD_SURFACE, 0, 0);
        String what = System.getProperty("dreamrift.heldwhat", "d1 d10 r1 r10");
        int from = 0;
        for (String one : what.split("[ _]")) {
            int n = Integer.parseInt(one.substring(1));
            phase(server, from, n, one.charAt(0) == 'r');
            from += n;
        }
        DevSelfTest.after(5, DevSelfTest::finish);
    }
}
