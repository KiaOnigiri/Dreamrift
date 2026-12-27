package com.windykindy49.dreamrift.deep;

import static com.windykindy49.dreamrift.DevDeepDoor.after;
import static com.windykindy49.dreamrift.DevDeepDoor.check;
import static com.windykindy49.dreamrift.DevDeepDoor.note;

import com.windykindy49.dreamrift.DevDeepDoor;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.deep.entity.InsomniaEntity;
import com.windykindy49.dreamrift.deep.vigil.Frame;
import com.windykindy49.dreamrift.deep.vigil.Vigil;
import com.windykindy49.dreamrift.plane.Nest;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

/** How much the chapter costs a server: the laying of its ground, and a tick of its world with one company in each of the layers. Numbers for the report; it fails only if they are out of all proportion. */
public final class DevDeep5 {
    private static long from, world, whole, wholeFrom;
    private static int ticks;
    private static boolean on;

    private DevDeep5() {
    }

    private static long heap;
    private static int held;

    /** What is really in use of the memory just now. */
    private static long heap() {
        for (int i = 0; i < 3; i++) {
            System.gc();
        }
        return Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
    }

    /** How the ground of the loaded chunks is kept: how many of the slices of a chunk have anything in them at all, and how many kilobytes that comes to. */
    private static String weigh(ServerWorld deep) {
        long slices = 0L, full = 0L, bytes = 0L;
        int n = 0;
        for (long at : deep.getForcedChunks().toLongArray()) {
            net.minecraft.world.chunk.WorldChunk c = deep.getChunkManager().getWorldChunk(net.minecraft.util.math.ChunkPos.getPackedX(at), net.minecraft.util.math.ChunkPos.getPackedZ(at));
            if (c == null) {
                continue;
            }
            n++;
            for (net.minecraft.world.chunk.ChunkSection s : c.getSectionArray()) {
                slices++;
                full += s.isEmpty() ? 0 : 1;
                bytes += s.getBlockStateContainer().getPacketSize() + s.getBiomeContainer().getPacketSize();
            }
        }
        return String.format(java.util.Locale.ROOT, "%d chunks of %d slices, %.1f of them not empty, %.0f KB of blocks a chunk", n, slices / Math.max(1, n), full / (double)Math.max(1, n), bytes / 1024.0 / Math.max(1, n));
    }

    private static final String FIGHT = "the Sleeper, in the fight";

    private static long[] lay(Ocean o, int x0, int z0, int x1, int z1) {
        long[] all = new long[(x1 - x0) * (z1 - z0)];
        int n = 0;
        for (int cx = x0; cx < x1; cx++) {
            for (int cz = z0; cz < z1; cz++) {
                BlockState[] sheet = new BlockState[16 * 16 * Deep.HEIGHT];
                int bx = o.x() - 8 + cx * 16, bz = o.z() - 8 + cz * 16;
                DeepBuild.Canvas c = new DeepBuild.Canvas() {
                    @Override
                    public void lay(int x, int y, int z, BlockState s) {
                        if (x >= bx && x < bx + 16 && z >= bz && z < bz + 16 && y >= Deep.LOW && y <= Deep.TOP) {
                            sheet[((y - Deep.LOW) * 16 + z - bz) * 16 + x - bx] = s;
                        }
                    }

                    @Override
                    public BlockEntity entity(int x, int y, int z) {
                        return null;
                    }

                    @Override
                    public BlockState look(int x, int y, int z) {
                        BlockState s = x >= bx && x < bx + 16 && z >= bz && z < bz + 16 && y >= Deep.LOW && y <= Deep.TOP ? sheet[((y - Deep.LOW) * 16 + z - bz) * 16 + x - bx] : null;
                        return s == null ? Blocks.AIR.getDefaultState() : s;
                    }
                };
                long t = System.nanoTime();
                DeepChunkGenerator.fill(c, o, bx, bz);
                all[n++] = System.nanoTime() - t;
            }
        }
        Arrays.sort(all);
        return all;
    }

    public static void script(MinecraftServer server) {
        ServerPlayerEntity[] who = new ServerPlayerEntity[1];
        ServerTickEvents.START_WORLD_TICK.register(w -> {
            if (on && Deep.is(w)) {
                from = System.nanoTime();
            }
        });
        ServerTickEvents.END_WORLD_TICK.register(w -> {
            if (on && Deep.is(w)) {
                world += System.nanoTime() - from;
            }
        });
        ServerTickEvents.START_SERVER_TICK.register(s -> wholeFrom = System.nanoTime());
        ServerTickEvents.END_SERVER_TICK.register(s -> {
            if (on) {
                whole += System.nanoTime() - wholeFrom;
                ticks++;
            }
        });
        after(5, () -> {
            who[0] = DevDeepDoor.player();
            Ocean bare = Ocean.bare(700, 20241224L, List.of());
            lay(bare, -4, -4, 4, 4);                                          // so that the machine has run warm
            long[] a = lay(bare, -14, -14, 14, 14);
            note(String.format(java.util.Locale.ROOT, "a chunk of the deep is laid in %.1f ms by the middle one, %.1f by one in ten, %.1f at the worst; %d of them", a[a.length / 2] / 1e6, a[a.length * 9 / 10] / 1e6, a[a.length - 1] / 1e6, a.length));
            check("a chunk is laid in less than a tick", () -> a[a.length / 2] < 50_000_000L);
            if (DreamerState.of(who[0]).count(Nest.WINS) == 0) {
                DreamerState.of(who[0]).bump(Nest.WINS, 1);
            }
            who[0].clearStatusEffects();
            SleepManager.fallAsleep(who[0], false);
            Deep.arrive(who[0]);
            DevDeep3.p = who[0];
            DevDeep3.deep = Deep.world(server);
            DevDeep3.ocean = Ocean.at(who[0].getX());
        });
        Object[][] places = {{"the pier", 30.5, Deep.SURFACE + 2.0, 0.5}, {"the meadows", 50.5, 368.0, 40.5}, {"the Street", 40.5, 200.0, 9.5}, {"the Graveyard", -30.5, 60.0, 44.5},
            {"the Forest of Anchors", 34.5, Anchorage.Y + 12.0, 30.5}, {"the Silence", -60.5, Stillness.FLOOR + 1.0, 50.5}, {"the white plain", 6.5, White.TOP + 3.0, 16.5},
            {"the Sleeper, with her on his lid", Sleeper.X + Frame.U + 3.0, Sleeper.BED + Frame.TOP + 11.0, Sleeper.Z + Frame.V + 10.0}, {FIGHT, Sleeper.X + Frame.U + 3.0, Sleeper.BED + Frame.TOP + 11.0, Sleeper.Z + Frame.V + 10.0}};
        for (Object[] place : places) {
            after(20, () -> {
                // awake about one as it would be about a player: ten chunks each way with entities ticking in nine
                ServerWorld deep = DevDeep3.deep;
                int cx = DevDeep3.ocean.x() + (int)(double)place[1] >> 4, cz = DevDeep3.ocean.z() + (int)(double)place[3] >> 4;
                for (long c : deep.getForcedChunks().toLongArray()) {
                    deep.setChunkForced(net.minecraft.util.math.ChunkPos.getPackedX(c), net.minecraft.util.math.ChunkPos.getPackedZ(c), false);
                }
                for (int x = -8; x <= 8; x++) {
                    for (int z = -8; z <= 8; z++) {
                        deep.setChunkForced(cx + x, cz + z, true);
                    }
                }
                DevDeep3.put(who[0], (double)place[1], (double)place[2], (double)place[3]);
                who[0].setNoGravity(true);
                Diver.of(who[0]).memory = Diver.of(who[0]).most();
            });
            after(700, () -> {
                world = 0L;
                whole = 0L;
                ticks = 0;
                on = true;
                Diver.of(who[0]).memory = Diver.of(who[0]).most();
            });
            if (place[0].equals(FIGHT)) {
                // a light in one's hand, which looks for a hundred eyes in every tick; and she does whatever she does
                after(1, () -> {
                    who[0].setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new net.minecraft.item.ItemStack(net.minecraft.item.Items.LANTERN));
                    DevDeep3.deep.getEntitiesByClass(InsomniaEntity.class, who[0].getBoundingBox().expand(90.0), e -> true).stream().findFirst().ifPresent(e -> Vigil.struck(DevDeep3.deep, e, who[0], 1.0F));
                });
                for (int i = 0; i < 40; i++) {
                    after(10, () -> {
                        Vigil v = Vigil.of(DevDeep3.ocean);
                        if (v != null) {
                            v.open(20.0F);
                            DevDeep9.eyes(who[0], v.she().middle());
                        }
                        Diver.of(who[0]).memory = Diver.of(who[0]).most();
                        who[0].setHealth(who[0].getMaxHealth());
                    });
                }
                after(1, () -> {
                    Vigil v = Vigil.of(DevDeep3.ocean);
                    note("the fight goes on: " + (v == null ? "no" : "state " + v.state() + ", " + v.awake() + " of her eyes are open"));
                    who[0].getInventory().clear();
                });
            }
            after(place[0].equals(FIGHT) ? 1 : 400, () -> {
                on = false;
                int living = 0;
                for (var e : DevDeep3.deep.iterateEntities()) {
                    living++;
                }
                note(String.format(java.util.Locale.ROOT, "%s: the world of the deep takes %.2f ms a tick, the whole server %.2f; %d chunks awake, %d creatures and things", place[0], world / 1e6 / ticks, whole / 1e6 / ticks, DevDeep3.deep.getForcedChunks().size(), living));
                double ms = world / 1e6 / ticks;
                check("a tick at " + place[0] + " costs a server little", () -> ms < 12.0);
            });
        }
        after(5, () -> {
            held = DevDeep3.deep.getChunkManager().getLoadedChunkCount();
            heap = heap();
            note("pieces of the ground, as they are kept: " + weigh(DevDeep3.deep));
            who[0].setNoGravity(false);
            SleepManager.wake(who[0], SleepManager.Wake.WOKEN, 0.0F, null);
            for (long c : DevDeep3.deep.getForcedChunks().toLongArray()) {
                DevDeep3.deep.setChunkForced(net.minecraft.util.math.ChunkPos.getPackedX(c), net.minecraft.util.math.ChunkPos.getPackedZ(c), false);
            }
        });
        // (what was awake is put away and saved first: that is the price of leaving, not of an empty world)
        after(700, () -> {
            int left = DevDeep3.deep.getChunkManager().getLoadedChunkCount();
            note("with nobody in it " + left + " chunks of the deep are loaded");
            note(String.format(java.util.Locale.ROOT, "a loaded chunk of the deep takes %.0f KB of memory with all that goes with it (%d of them gave back %.0f MB)", (heap - heap()) / 1024.0 / Math.max(1, held - left), held - left, (heap - heap()) / 1048576.0));
            world = 0L;
            whole = 0L;
            ticks = 0;
            on = true;
        });
        after(400, () -> {
            on = false;
            note(String.format(java.util.Locale.ROOT, "with nobody in it the world of the deep takes %.3f ms a tick, the whole server %.2f", world / 1e6 / ticks, whole / 1e6 / ticks));
            check("with nobody in it the deep holds no chunks and costs next to nothing", () -> world / 1e6 / ticks < 0.1 && DevDeep3.deep.getChunkManager().getLoadedChunkCount() == 0);
        });
    }
}
