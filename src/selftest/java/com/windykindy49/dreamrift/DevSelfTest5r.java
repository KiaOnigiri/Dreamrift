package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.d;

import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.entity.RiftEntity;
import com.windykindy49.dreamrift.plane.FirstDream;
import com.windykindy49.dreamrift.plane.Hidden;
import com.windykindy49.dreamrift.plane.Nest;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.plane.PlanePlaces;
import com.windykindy49.dreamrift.plane.Rapids;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

/**
 * The plane that rises and falls. This sitting is run with the lie of the plane on (the others are run on the flat plane, as old
 * worlds have it), and tries what is new with it: that the heights hold together, that what is laid stands where the heights say,
 * that one still walks from a stream onto every island, and that rifts, threads, the first dream, the nests and the rapids all
 * stand at the height of the place they are in.
 */
public final class DevSelfTest5r {
    private static ServerPlayerEntity p;
    private static ServerWorld plane;
    private static final List<PlaneField.Island> tried = new ArrayList<>();
    private static RiftEntity opened;
    private static com.windykindy49.dreamrift.entity.RaftEntity raft;
    private static BlockPos stepFrom, stepTo, borneFrom;
    private static net.minecraft.entity.ItemEntity borne;
    private static int borneWay;
    private static BlockPos lonely;

    private DevSelfTest5r() {
    }

    private static void force(int x, int z, int rad, boolean on) {
        for (int dz = -rad; dz <= rad; dz++) {
            for (int dx = -rad; dx <= rad; dx++) {
                plane.setChunkForced((x >> 4) + dx, (z >> 4) + dz, on);
                if (on) {
                    plane.getChunk((x >> 4) + dx, (z >> 4) + dz);
                }
            }
        }
    }

    /** Whether one could stand in this block: something to stand on under it, and room for a body. */
    private static boolean standable(BlockPos at) {
        return !plane.getBlockState(at.down()).getCollisionShape(plane, at.down()).isEmpty() && plane.getBlockState(at).getCollisionShape(plane, at).isEmpty()
            && plane.getBlockState(at.up()).getCollisionShape(plane, at.up()).isEmpty();
    }

    /** Every spot that is walked to from a spot, by steps of no more than one block up or down, within a square about the start. */
    private static Set<Long> walk(BlockPos from, int reach) {
        Set<Long> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(from);
        seen.add(BlockPos.asLong(from.getX(), 0, from.getZ()));
        int[][] sides = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!queue.isEmpty()) {
            BlockPos at = queue.poll();
            for (int[] s : sides) {
                int x = at.getX() + s[0], z = at.getZ() + s[1];
                if (Math.abs(x - from.getX()) > reach || Math.abs(z - from.getZ()) > reach || seen.contains(BlockPos.asLong(x, 0, z))) {
                    continue;
                }
                for (int dy = 1; dy >= -1; dy--) {
                    BlockPos next = new BlockPos(x, at.getY() + dy, z);
                    if (standable(next)) {
                        seen.add(BlockPos.asLong(x, 0, z));
                        queue.add(next);
                        break;
                    }
                }
            }
        }
        return seen;
    }

    static void script(MinecraftServer server) {
        after(5, () -> {
            p = DevSelfTest.p;
            plane = Plane.world(server);
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            p.clearStatusEffects();
            check("this sitting is run on a plane that rises and falls", PlaneField.relief);
            // ---- the heights themselves
            int low = Integer.MAX_VALUE, high = Integer.MIN_VALUE, streams = 0, cliffs = 0, worst = 0;
            for (int z = -1500; z <= 1500; z += 3) {
                for (int x = -1500; x <= 1500; x += 37) {
                    if (!PlaneField.stream(x, z)) {
                        continue;
                    }
                    streams++;
                    int here = PlaneField.level(x, z);
                    low = Math.min(low, here);
                    high = Math.max(high, here);
                    for (int[] s : new int[][]{{1, 0}, {0, 1}}) {
                        if (PlaneField.stream(x + s[0], z + s[1])) {
                            int step = Math.abs(PlaneField.level(x + s[0], z + s[1]) - here);
                            worst = Math.max(worst, step);
                            cliffs += step > 2 ? 1 : 0;
                        }
                    }
                }
            }
            Dreamrift.LOG.info("SELFTEST note: relief: " + streams + " spots of stream looked at, from " + low + " to " + high + ", the worst step between neighbours " + worst + ", steps of more than two " + cliffs);
            check("the streams climb and fall by a good many blocks, and nowhere does a stream step more than two blocks between neighbours", streams > 2000 && high - low >= 10 && cliffs == 0);
            int islands = 0, level = 0, shore = 0, far = 0, onto = 0;
            for (PlaneField.Island i : PlaneField.islands(-1500, -1500, 1500, 1500)) {
                islands++;
                int top = PlaneField.level(i);
                boolean flat = true, meets = true, some = false, walked = false;
                for (int dz = -i.radius() - 3; dz <= i.radius() + 3; dz++) {
                    for (int dx = -i.radius() - 3; dx <= i.radius() + 3; dx++) {
                        int x = i.x() + dx, z = i.z() + dz;
                        if (i.covers(x, z)) {
                            // where two islands lie against one another, a column is the one's or the other's
                            flat &= PlaneField.level(x, z) == top || PlaneField.islands(x, z, x, z).stream().anyMatch(o -> !o.equals(i) && o.covers(x, z));
                        } else if (PlaneField.stream(x, z) && Math.sqrt(dx * dx + dz * dz) - i.reach(dx, dz) <= 2.0) {
                            int step = Math.abs(PlaneField.level(x, z) - top);
                            far = Math.max(far, step);
                            // (a backwater lies level too, at a height of its own: a stream that runs between it and an island is drawn to both)
                            meets &= step <= 1 || !PlaneField.alone(i, 16) || PlaneField.backwaterNear(x + 0.5, z + 0.5, 16.0) != null;
                            some = true;
                            walked |= step <= 1;
                        }
                    }
                }
                level += flat ? 1 : 0;
                shore += meets ? 1 : 0;
                onto += !some || walked ? 1 : 0;
            }
            Dreamrift.LOG.info("SELFTEST note: relief: islands " + islands + ", level all over " + level + ", meeting their stream within a block " + shore + ", the furthest a stream lies from its island's height " + far);
            check("every island lies level at a height of its own, and the stream beside an island that stands alone lies within a block of it", islands > 150 && level == islands && shore == islands);
            check("and there is none with a stream beside it from which one cannot walk onto it", onto == islands);
            // ---- the islets off the ways
            int islets = 0, clear = 0, kinds = 0;
            for (com.windykindy49.dreamrift.plane.Islets.Islet i : com.windykindy49.dreamrift.plane.Islets.islets(-1000, -1000, 1000, 1000)) {
                islets++;
                kinds |= 1 << i.kind();
                int here = PlaneField.level(i.x(), i.z());
                boolean off = (i.y() >= here + 8 || i.y() <= here - 14) && i.radius() >= 2 && i.radius() <= 6;
                for (PlaneField.Island land : PlaneField.islands(i.x() - 30, i.z() - 30, i.x() + 30, i.z() + 30)) {
                    double dx = i.x() - land.x(), dz = i.z() - land.z();
                    off &= Math.sqrt(dx * dx + dz * dz) - land.reach(dx, dz) >= i.radius() + 4.0;
                }
                clear += off ? 1 : 0;
            }
            // nothing of an islet hangs in the way: as the islets are laid, chunk by chunk, no block of one lies from three blocks under the plane to four over it
            int[] hangs = new int[2];
            for (int chz = -25; chz <= 25; chz++) {
                for (int chx = -25; chx <= 25; chx++) {
                    com.windykindy49.dreamrift.plane.Islets.fill((bx, by, bz, state) -> {
                        int here = PlaneField.level(bx, bz);
                        hangs[0]++;
                        hangs[1] += by >= here - 3 && by < here + com.windykindy49.dreamrift.plane.Islets.CLEAR ? 1 : 0;
                    }, chx, chz);
                }
            }
            Dreamrift.LOG.info("SELFTEST note: relief: blocks of islets laid within four hundred blocks " + hangs[0] + ", in the way of one who walks the plane " + hangs[1]);
            check("no islet hangs in the way of one who walks: nothing of one lies lower than five blocks over the plane on its own column, or comes up to within three blocks under it", hangs[0] > 20000 && hangs[1] == 0);
            Dreamrift.LOG.info("SELFTEST note: relief: islets within a thousand blocks " + islets + ", two to six blocks in reach, clear of the height one walks at and of every island " + clear + ", kinds seen " + Integer.bitCount(kinds));
            check("islets of every kind hang off the ways in plenty, each well over the plane or well under it, and none over an island", islets > 800 && clear == islets && Integer.bitCount(kinds) == 8);
            // ---- what stands by the wayside
            int ways = 0, right = 0, wkinds = 0;
            for (com.windykindy49.dreamrift.plane.Waysides.Wayside w : com.windykindy49.dreamrift.plane.Waysides.waysides(-1000, -1000, 1000, 1000)) {
                ways++;
                wkinds |= 1 << w.kind();
                int bx = w.x() - w.out().getOffsetX(), bz = w.z() - w.out().getOffsetZ();
                boolean ok = !PlaneField.stream(w.x(), w.z()) && PlaneField.stream(bx, bz) && w.y() == PlaneField.level(bx, bz)
                    && PlaneField.islands(w.x(), w.z(), w.x(), w.z()).stream().noneMatch(i -> i.covers(w.x(), w.z()));
                int[] inStream = {0};
                com.windykindy49.dreamrift.plane.Waysides.drawn(w).each((q, state) -> inStream[0] += q.getY() <= 2 && PlaneField.stream(w.x() + q.getX(), w.z() + q.getZ()) ? 1 : 0);
                right += ok && inStream[0] == 0 ? 1 : 0;
            }
            Dreamrift.LOG.info("SELFTEST note: relief: waysides within a thousand blocks " + ways + ", rightly stood " + right + ", kinds seen " + Integer.bitCount(wkinds));
            check("things stand by the wayside in plenty and of every kind, each on a ledge beside a stream at the stream's height; nothing of one stands in a stream, and what reaches over a stream passes three blocks over it",
                ways > 900 && right == ways && Integer.bitCount(wkinds) == com.windykindy49.dreamrift.plane.Waysides.KINDS);
            // ---- the low rises of the ground on bare islands and on the oddities
            int able = 0, risen = 0, sound = 0, most = 0;
            for (PlaneField.Island i : PlaneField.islands(-1600, -1600, 1600, 1600)) {
                if ((i.kind() != PlaneField.BARE && i.kind() != PlaneField.ODDITY) || i.radius() < 5) {
                    continue;
                }
                able++;
                com.windykindy49.dreamrift.world.Build.Sketch with = com.windykindy49.dreamrift.plane.Sights.of(i), plain = com.windykindy49.dreamrift.plane.Sights.plain(i);
                int[] n = new int[3];
                // every block the rises add is the island's stone, pale stone or a tuft, no more than three blocks up; and nothing the island had is gone
                with.each((p, state) -> {
                    if (!plain.has(p.getX(), p.getY(), p.getZ())) {
                        n[0]++;
                        n[1] += p.getY() >= 0 && p.getY() <= 2 && (state.isOf(ModBlocks.DREAMSTONE) || state.isOf(net.minecraft.block.Blocks.CALCITE) || state.isOf(ModBlocks.SLEEP_GRASS)) ? 0 : 1;
                    }
                });
                plain.each((p, state) -> n[2] += with.has(p.getX(), p.getY(), p.getZ()) ? 0 : 1);
                risen += n[0] > 0 ? 1 : 0;
                most = Math.max(most, n[0]);
                sound += n[1] == 0 && n[2] == 0 && com.windykindy49.dreamrift.plane.Sights.shut(i, with) <= com.windykindy49.dreamrift.plane.Sights.shut(i, plain) ? 1 : 0;
            }
            Dreamrift.LOG.info("SELFTEST note: relief: bare islands and oddities that could bear a rise " + able + ", that have one " + risen + ", sound " + sound + ", the most blocks in the rises of one " + most);
            check("on a plane with a lie the ground of bare islands and oddities has low rises: on a good half of them, of the island's own stone, hiding nothing that stood there and shutting no ground off",
                able > 20 && risen * 2 >= able && sound == able);
            // ---- what lies adrift: streams that close on themselves and join no other
            int adrift = 0, joined = 0, agree = 0;
            BlockPos ring = null;
            for (int z = -700; z <= 700; z += 3) {
                for (int x = -700; x <= 700; x += 3) {
                    if (!PlaneField.stream(x, z)) {
                        continue;
                    }
                    if (PlaneField.adrift(x, z)) {
                        adrift++;
                        // all of a piece that lies adrift is adrift: its neighbours say the same
                        boolean same = true;
                        for (int[] side : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                            same &= !PlaneField.firm(x + side[0], z + side[1]) || PlaneField.adrift(x + side[0], z + side[1]);
                        }
                        agree += same ? 1 : 0;
                        if (ring == null || Math.hypot(x - 600.0, z - 600.0) < Math.hypot(ring.getX() - 600.0, ring.getZ() - 600.0)) {
                            ring = new BlockPos(x, PlaneField.level(x, z), z);
                        }
                    } else {
                        joined++;
                    }
                }
            }
            BlockPos way = ring == null ? null : PlaneField.nearestWay(ring.getX(), ring.getZ(), 512);
            RiftEntity over = null;
            if (ring != null) {
                force(ring.getX(), ring.getZ(), 2, true);
                over = Plane.open(plane, java.util.UUID.randomUUID(), "Adrift", ring.getX(), ring.getZ());
            }
            com.windykindy49.dreamrift.plane.FirstDream.Spot last = com.windykindy49.dreamrift.plane.FirstDream.spot();
            boolean places = last == null || !PlaneField.adrift(PlaneField.nearestStream(last.pier().getX(), last.pier().getZ(), 12).getX(), PlaneField.nearestStream(last.pier().getX(), last.pier().getZ(), 12).getZ());
            for (int k = 0; k < Nest.SITES; k++) {
                Nest.Spot spot = Nest.spot(k);
                places &= spot == null || !PlaneField.adrift(spot.bank().getX() - spot.out().getOffsetX(), spot.bank().getZ() - spot.out().getOffsetZ());
            }
            Dreamrift.LOG.info("SELFTEST note: relief: of the stream within seven hundred blocks, spots that lie adrift " + adrift + " (their neighbours agreeing " + agree + "), spots of the plane itself " + joined
                + "; a ring at " + ring + ", the nearest way from it " + way + ", a rift opened over it hangs at " + (over == null ? null : over.getBlockPos()));
            check("some streams lie adrift, rings that join no other: a piece is adrift as a whole; from one the nearest stream of the plane itself is found; a rift that would open on one opens there instead; and the last pier and the nests stand on streams one can walk to",
                adrift > 0 && agree == adrift && joined > adrift * 5 && way != null && !PlaneField.adrift(way.getX(), way.getZ()) && over != null && !PlaneField.adrift(over.getBlockX(), over.getBlockZ())
                    && PlaneField.stream(over.getBlockX(), over.getBlockZ()) && places);
            if (over != null) {
                over.discard();
            }
            // ---- the ground of an island: no two quite alike
            int plainIsles = 0, paleIsles = 0, crystalIsles = 0, kept = 0, keptAll = 0;
            for (PlaneField.Island i : PlaneField.islands(-1600, -1600, 1600, 1600)) {
                boolean pale = false, crystal = false;
                for (int dz = -i.radius(); dz <= i.radius(); dz++) {
                    for (int dx = -i.radius(); dx <= i.radius(); dx++) {
                        if (i.covers(i.x() + dx, i.z() + dz)) {
                            net.minecraft.block.BlockState floor = com.windykindy49.dreamrift.plane.PlaneChunkGenerator.floor(i, i.x() + dx, i.z() + dz);
                            pale |= floor.isOf(net.minecraft.block.Blocks.CALCITE);
                            crystal |= floor.isOf(net.minecraft.block.Blocks.AMETHYST_BLOCK);
                        }
                    }
                }
                if (i.kind() == PlaneField.GROVE || i.kind() == PlaneField.RUIN || i.kind() == PlaneField.MAZE || i.kind() == PlaneField.RIDDLE || i.kind() == PlaneField.LAKE || i.kind() == PlaneField.SHOAL) {
                    keptAll++;
                    kept += !pale && !crystal ? 1 : 0;
                } else if (crystal) {
                    crystalIsles++;
                } else if (pale) {
                    paleIsles++;
                } else {
                    plainIsles++;
                }
            }
            Dreamrift.LOG.info("SELFTEST note: relief: the ground of islands: plain " + plainIsles + ", marked pale " + paleIsles + ", with crystal " + crystalIsles + "; of " + keptAll + " that keep their own ground " + kept + " do");
            check("on a plane with a lie the ground of one island is not that of the next: some are plain, some marked with pale stone, some have crystal in the ground; a grove, a ruin, a maze, riddles, a lake and a shoal keep their own",
                plainIsles > 5 && paleIsles > 5 && crystalIsles > 0 && keptAll > 20 && kept == keptAll);
            // ---- what is laid stands where the heights say: a few islands of each kind, as the generator lays them
            tried.clear();
            for (int kind = 0; kind <= 10; kind++) {
                PlaneField.Island best = null;
                for (PlaneField.Island i : PlaneField.islands(-2600, -2600, 2600, 2600)) {
                    if (i.kind() == kind && PlanePlaces.stands(i) && PlaneField.level(i) != PlaneField.LEVEL && (best == null || Math.hypot(i.x(), i.z()) < Math.hypot(best.x(), best.z()))) {
                        best = i;
                    }
                }
                if (best != null) {
                    tried.add(best);
                    force(best.x(), best.z(), 2, true);
                }
            }
        });
        after(20, () -> {
            int walked = 0, ground = 0;
            for (PlaneField.Island i : tried) {
                int top = PlaneField.level(i) + 1;
                // the ground of the island is where its height says, under the middle of it or under what stands there
                // (a small one with a ragged edge need not reach to a corner: any of the spots about its middle will do)
                boolean there = false;
                for (int[] o : new int[][]{{3, 3}, {-3, -3}, {3, -3}, {-3, 3}, {2, 0}, {-2, 0}, {0, 2}, {0, -2}}) {
                    there |= !plane.getBlockState(new BlockPos(i.x() + o[0], top - 1, i.z() + o[1])).isAir();
                }
                if (!there) {
                    Dreamrift.LOG.info("SELFTEST note: relief: no ground of the island of kind " + i.kind() + " at its height " + (top - 1));
                }
                ground += there ? 1 : 0;
                BlockPos bank = PlaneField.nearestStream(i.x(), i.z(), 40);
                boolean reached = false;
                if (bank != null) {
                    Set<Long> seen = walk(bank.up(), 40);
                    // the island is walked onto: a good part of its ground is reached, by steps of a block at most
                    int on = 0, all = 0;
                    for (int dz = -i.radius(); dz <= i.radius(); dz++) {
                        for (int dx = -i.radius(); dx <= i.radius(); dx++) {
                            if (i.covers(i.x() + dx, i.z() + dz) && !PlaneField.stream(i.x() + dx, i.z() + dz) && standable(new BlockPos(i.x() + dx, top, i.z() + dz))) {
                                all++;
                                on += seen.contains(BlockPos.asLong(i.x() + dx, 0, i.z() + dz)) ? 1 : 0;
                            }
                        }
                    }
                    // a maze keeps rooms shut that its walls open in their turn: half of it is enough to have walked
                    reached = all > 0 && on >= all * (i.kind() == PlaneField.MAZE ? 5 : 9) / 10;
                    Dreamrift.LOG.info("SELFTEST note: relief: island of kind " + i.kind() + " at " + i.x() + ", " + i.z() + " height " + (top - 1) + ", stream at " + bank.getY() + ", ground walked onto " + on + " of " + all);
                }
                walked += reached ? 1 : 0;
                force(i.x(), i.z(), 2, false);
            }
            check("islands of every kind stand at their own heights, and each is walked onto from its stream by steps of a block at most", tried.size() >= 9 && ground == tried.size() && walked == tried.size());
            PlaneField.Island light = tried.stream().filter(i -> i.kind() == PlaneField.LIGHTHOUSE).findFirst().orElse(null), shop = tried.stream().filter(i -> i.kind() == PlaneField.SHOP).findFirst().orElse(null);
            force(light == null ? 0 : light.x(), light == null ? 0 : light.z(), 1, true);
            force(shop == null ? 0 : shop.x(), shop == null ? 0 : shop.z(), 1, true);
            check("a lighthouse has its hearth and a stall its board at the height of their islands", light != null && shop != null
                && plane.getBlockState(new BlockPos(light.x(), PlaneField.level(light) + 1, light.z() + 1)).isOf(ModBlocks.LIGHTHOUSE_HEARTH)
                && plane.getBlockState(new BlockPos(shop.x() + 2, PlaneField.level(shop) + 1, shop.z() - 3)).isOf(ModBlocks.ORDER_BOARD));
            // ---- a stretch of stream as it is laid: light on every column of it at the height it has, and no hole under a step
            BlockPos start = PlaneField.nearestStream(600, 600, 300);
            force(start.getX(), start.getZ(), 3, true);
            int laid = 0, holes = 0, columns = 0;
            for (int dz = -40; dz <= 40; dz++) {
                for (int dx = -40; dx <= 40; dx++) {
                    int x = start.getX() + dx, z = start.getZ() + dz;
                    if (!PlaneField.stream(x, z)) {
                        continue;
                    }
                    columns++;
                    int here = PlaneField.level(x, z);
                    laid += plane.getBlockState(new BlockPos(x, here, z)).isOf(ModBlocks.DREAM_GLAZE) ? 1 : 0;
                    for (int[] s : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                        if (PlaneField.stream(x + s[0], z + s[1])) {
                            for (int y = here - 1; y > PlaneField.level(x + s[0], z + s[1]); y--) {
                                holes += plane.getBlockState(new BlockPos(x, y, z)).isOf(ModBlocks.DREAM_GLAZE) ? 0 : 1;
                            }
                        }
                    }
                }
            }
            Dreamrift.LOG.info("SELFTEST note: relief: a stretch of stream about " + start + ": columns " + columns + ", lit " + laid + ", holes under steps " + holes);
            check("a stream is laid at the height it has on every column, and where it falls two blocks the light goes down the fall", columns > 200 && laid == columns && holes == 0);
            // an islet as it is laid: its top is where it is said to be
            com.windykindy49.dreamrift.plane.Islets.Islet one = com.windykindy49.dreamrift.plane.Islets.islets(560, 560, 760, 760).stream().filter(i -> i.kind() != com.windykindy49.dreamrift.plane.Islets.CLOUD).findFirst().orElse(null);
            if (one != null) {
                force(one.x(), one.z(), 1, true);
            }
            check("an islet is laid where it is said to hang", one != null && !plane.getBlockState(new BlockPos(one.x(), one.y(), one.z())).isAir() && !plane.getBlockState(new BlockPos(one.x(), one.y() - 1, one.z())).isAir());
            // a wayside as it is laid: its ledge is there with its thing on it, and the stream beside it runs clear
            com.windykindy49.dreamrift.plane.Waysides.Wayside stood = com.windykindy49.dreamrift.plane.Waysides.waysides(560, 560, 960, 960).stream()
                .filter(w -> w.kind() == com.windykindy49.dreamrift.plane.Waysides.LAMP || w.kind() == com.windykindy49.dreamrift.plane.Waysides.STONE).findFirst().orElse(null);
            if (stood != null) {
                force(stood.x(), stood.z(), 1, true);
            }
            BlockPos ledge = stood == null ? null : new BlockPos(stood.x(), stood.y(), stood.z()), beside = stood == null ? null : ledge.offset(stood.out().getOpposite());
            check("a wayside is laid where it is said to stand, and the stream beside it runs clear", stood != null && !plane.getBlockState(ledge).isAir() && !plane.getBlockState(ledge.up()).isAir()
                && plane.getBlockState(beside).isOf(ModBlocks.DREAM_GLAZE) && standable(beside.up()));
            // a gate over a stream: one walks under it upright, on every column of the stream between its posts
            com.windykindy49.dreamrift.plane.Waysides.Wayside gate = com.windykindy49.dreamrift.plane.Waysides.waysides(-1500, -1500, 1500, 1500).stream()
                .filter(w -> w.kind() == com.windykindy49.dreamrift.plane.Waysides.GATE).min(java.util.Comparator.comparingDouble(w -> Math.hypot(w.x() - 660.0, w.z() - 660.0))).orElse(null);
            int under = 0;
            boolean beam = false;
            if (gate != null) {
                force(gate.x(), gate.z(), 2, true);
                for (int k = 1; k <= gate.span(); k++) {
                    BlockPos on = new BlockPos(gate.x() - gate.out().getOffsetX() * k, gate.y(), gate.z() - gate.out().getOffsetZ() * k);
                    under += standable(new BlockPos(on.getX(), PlaneField.level(on.getX(), on.getZ()) + 1, on.getZ())) ? 1 : 0;
                    beam |= !plane.getBlockState(on.up(5)).isAir();
                }
                Dreamrift.LOG.info("SELFTEST note: relief: a gate at " + gate.x() + ", " + gate.z() + " spans " + gate.span() + ", columns under it free to stand on " + under);
            }
            check("a gate stands over a stream on a post at either bank, and one walks under its beam upright", gate != null && beam && under == gate.span());
            // ---- a raft before a step up in a stream: it is sent at the step and has to ride up it
            stepFrom = null;
            force(start.getX(), start.getZ(), 3, true);
            // (a stream may lie level a long way: the step is looked for further and further off until one is found)
            for (int dz = -40; dz <= 700 && stepFrom == null; dz++) {
                for (int dx = -40; dx <= 700 && stepFrom == null; dx++) {
                    int x = start.getX() + dx, z = start.getZ() + dz;
                    for (int[] s : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                        boolean runway = true;
                        for (int k = -3; k <= 2; k++) {
                            int rx = x + s[0] * k, rz = z + s[1] * k;
                            runway &= PlaneField.stream(rx, rz) && PlaneField.stream(rx + s[1], rz + s[0]) && PlaneField.stream(rx - s[1], rz - s[0])
                                && PlaneField.level(rx, rz) == PlaneField.level(x, z) + (k >= 1 ? 1 : 0) && PlaneField.level(rx + s[1], rz + s[0]) == PlaneField.level(rx, rz)
                                && PlaneField.level(rx - s[1], rz - s[0]) == PlaneField.level(rx, rz);
                        }
                        if (runway) {
                            stepFrom = new BlockPos(x - s[0] * 2, PlaneField.level(x, z) + 1, z - s[1] * 2);
                            stepTo = new BlockPos(x + s[0] * 2, PlaneField.level(x, z) + 2, z + s[1] * 2);
                            break;
                        }
                    }
                }
            }
            if (stepFrom != null) {
                force(stepFrom.getX(), stepFrom.getZ(), 2, true);
                raft = com.windykindy49.dreamrift.registry.ModEntities.RAFT.create(plane);
                raft.refreshPositionAndAngles(stepFrom.getX() + 0.5, stepFrom.getY(), stepFrom.getZ() + 0.5, 0.0F, 0.0F);
                plane.spawnEntity(raft);
                raft.setVelocity(Math.signum(stepTo.getX() - stepFrom.getX()) * 0.7, 0.0, Math.signum(stepTo.getZ() - stepFrom.getZ()) * 0.7);
            }
            // ---- a rift over a spot off every stream: it hangs at the height of the plane there, and its thread is walked
            lonely = null;
            for (int n = 0; n < 4000 && lonely == null; n++) {
                int x = 300 + n * 7 % 900, z = -400 + n * 13 % 700;
                BlockPos near = PlaneField.nearestStream(x, z, 60);
                if (!PlaneField.stream(x, z) && near != null && near.getSquaredDistance(x, near.getY(), z) >= 15 * 15 && near.getSquaredDistance(x, near.getY(), z) <= 40 * 40
                    && PlaneField.islands(x - 30, z - 30, x + 30, z + 30).isEmpty() && Math.abs(PlaneField.level(x, z) - PlaneField.LEVEL) >= 2) {
                    lonely = new BlockPos(x, PlaneField.level(x, z), z);
                }
            }
            if (lonely != null) {
                force(lonely.getX(), lonely.getZ(), 4, true);
                opened = Plane.open(plane, java.util.UUID.randomUUID(), "Sleeper", lonely.getX(), lonely.getZ());
            }
        });
        after(10, () -> {
            boolean rode = raft != null && raft.isAlive() && raft.getY() >= stepTo.getY() - 0.2
                && (raft.getX() - (stepFrom.getX() + 0.5)) * Math.signum(stepTo.getX() - stepFrom.getX()) + (raft.getZ() - (stepFrom.getZ() + 0.5)) * Math.signum(stepTo.getZ() - stepFrom.getZ()) >= 2.0;
            Dreamrift.LOG.info("SELFTEST note: relief: a raft sent from " + stepFrom + " at a step up towards " + stepTo + " is at " + (raft == null ? null : raft.getPos()));
            check("a raft sent at a step up in a stream rides up it and on", rode);
            if (raft != null) {
                raft.discard();
            }
            boolean hangs = opened != null && lonely != null && opened.getBlockPos().getY() == lonely.getY() + 1 && opened.getBlockX() == lonely.getX() && opened.getBlockZ() == lonely.getZ();
            List<BlockPos> thread = lonely == null ? null : Plane.thread(lonely.getX(), lonely.getZ());
            boolean laid = thread != null && !thread.isEmpty();
            int worst = 0;
            if (laid) {
                for (int n = 0; n < thread.size(); n++) {
                    BlockPos t = thread.get(n);
                    laid &= t.getY() == PlaneField.level(t.getX(), t.getZ()) && plane.getBlockState(t).isOf(ModBlocks.DREAM_GLAZE);
                    if (n > 0) {
                        worst = Math.max(worst, Math.abs(t.getY() - thread.get(n - 1).getY()));
                    }
                }
            }
            Set<Long> seen = lonely == null ? Set.of() : walk(lonely.up(), 170);
            // (the thread leads to a stream of the plane itself, which need not be the nearest stream of all: one that lies adrift is passed over)
            BlockPos bank = lonely == null ? null : PlaneField.nearestWay(lonely.getX(), lonely.getZ(), 160);
            Dreamrift.LOG.info("SELFTEST note: relief: a rift opened at " + lonely + " hangs at " + (opened == null ? null : opened.getBlockPos()) + ", its thread " + (thread == null ? null : thread.size())
                + " long, the worst step in it " + worst + ", the stream at " + bank);
            check("a rift over a spot off the streams hangs at the height of the plane there, and its thread runs at the height of the plane to a stream and is walked",
                hangs && laid && worst <= 1 && bank != null && seen.contains(BlockPos.asLong(bank.getX(), 0, bank.getZ())));
            if (opened != null) {
                opened.discard();
            }
            if (lonely != null) {
                force(lonely.getX(), lonely.getZ(), 4, false);
            }
            // ---- the first dream, a nest, the rapids: each at the height of its place
            FirstDream.Spot first = FirstDream.spot();
            boolean pier = first != null && first.pier().getY() == PlaneField.level(first.pier().getX(), first.pier().getZ()) && first.island().getY() == first.pier().getY()
                && PlaneField.level(first.island().getX(), first.island().getZ()) == first.pier().getY() && first.pier().getY() > PlaneField.LEVEL + 20;
            if (first != null) {
                force(first.island().getX(), first.island().getZ(), 3, true);
                force(first.pier().getX(), first.pier().getZ(), 1, true);
                java.util.Map<BlockPos, BlockState> planned = new java.util.HashMap<>();
                for (Hidden.Put put : FirstDream.puts()) {
                    planned.put(new BlockPos(put.x(), put.y(), put.z()), put.state());
                }
                boolean stood = true;
                for (java.util.Map.Entry<BlockPos, BlockState> e : planned.entrySet()) {
                    stood &= plane.getBlockState(e.getKey()).isOf(e.getValue().getBlock());
                }
                BlockPos foot = first.pier().offset(first.out(), -FirstDream.PIER);
                pier &= stood && plane.getBlockState(first.stand()).isOf(ModBlocks.FIRST_LECTERN) && Math.abs(PlaneField.level(foot.getX(), foot.getZ()) - first.pier().getY()) <= 1
                    && walk(new BlockPos(foot.getX(), PlaneField.level(foot.getX(), foot.getZ()) + 1, foot.getZ()), 12).contains(BlockPos.asLong(first.pier().getX(), 0, first.pier().getZ()));
                Dreamrift.LOG.info("SELFTEST note: relief: the first dream lies at height " + first.pier().getY() + ", the stream at the foot of its pier at " + PlaneField.level(foot.getX(), foot.getZ()));
                force(first.island().getX(), first.island().getZ(), 3, false);
                force(first.pier().getX(), first.pier().getZ(), 1, false);
            }
            check("the last pier, the island of the first dream and all that stands on them lie at the one height, far up and high, and the pier is walked onto from its stream", pier);
            int nests = 0, right = 0;
            for (int k = 0; k < Nest.SITES; k++) {
                Nest.Spot spot = Nest.spot(k);
                if (spot != null) {
                    nests++;
                    right += spot.middle().getY() == PlaneField.level(spot.middle().getX(), spot.middle().getZ()) && spot.bank().getY() == spot.middle().getY()
                        && Math.abs(PlaneField.level(spot.bank().getX() - spot.out().getOffsetX(), spot.bank().getZ() - spot.out().getOffsetZ()) - spot.middle().getY()) <= 1 ? 1 : 0;
                }
            }
            check("every threshold of a nest lies at the height of the stream it lies against", nests > 0 && right == nests);
            Rapids.Course course = null;
            // (a course may have no stone in it at all: one that has stones is looked for)
            for (int n = 0; n < 80 && course == null; n++) {
                for (Rapids.Course c : Rapids.near(200 + n * 160, -300 + n * 90)) {
                    if (course == null && c.placed.stream().anyMatch(s -> s.what() == Rapids.ROCK)) {
                        course = c;
                    }
                }
            }
            boolean set = course != null && course.chest != null && course.chest.getY() == PlaneField.level(course.chest.getX(), course.chest.getZ()) + 1;
            int rocks = 0;
            if (course != null) {
                for (Rapids.Placed s : course.placed) {
                    if (s.what() == Rapids.ROCK) {
                        rocks++;
                        set &= s.y() >= PlaneField.level(s.x(), s.z()) + 1 && s.y() <= PlaneField.level(s.x(), s.z()) + 2;
                    } else if (s.what() == Rapids.GATE_START || s.what() == Rapids.GATE_FINISH) {
                        set &= s.y() == PlaneField.level(s.x(), s.z()) + 1;
                    }
                }
                Dreamrift.LOG.info("SELFTEST note: relief: a course of rapids " + course.id + " with " + rocks + " stones, its chest at " + course.chest);
            }
            check("the stones, the gates and the chest of a run of rapids stand at the height of the stream where each of them is", set && rocks > 0);
            // ---- and the dreamer goes out onto it
            p.teleport(DevSelfTest.ow, DevSelfTest.home.getX() + 0.5, DevSelfTest.Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            p.removeStatusEffect(ModEffects.WEARINESS);
            DevSelfTest.day();
            SleepManager.fallAsleep(p, false);
        });
        after(1, () -> {
            // ---- a thing that lies on a stream which runs up a step: the stream bears it up the step, and does not press it off the edge
            borneFrom = null;
            for (int dz = -40; dz <= 900 && borneFrom == null; dz++) {
                for (int dx = -40; dx <= 900 && borneFrom == null; dx++) {
                    int x = 560 + dx, z = 560 + dz;
                    if (!PlaneField.stream(x, z)) {
                        continue;
                    }
                    net.minecraft.util.math.Vec3d flow = PlaneField.flow(x + 0.5, z + 0.5);
                    if (flow.lengthSquared() < 1.0e-6) {
                        continue;
                    }
                    // the stream runs nearly straight along one axis here, level for three blocks and then up a block, and it is wide enough that nothing is near an edge
                    boolean alongX = Math.abs(flow.x) > Math.abs(flow.z) * 3.0, alongZ = Math.abs(flow.z) > Math.abs(flow.x) * 3.0;
                    if (!alongX && !alongZ) {
                        continue;
                    }
                    int sx = alongX ? (int)Math.signum(flow.x) : 0, sz = alongZ ? (int)Math.signum(flow.z) : 0, here = PlaneField.level(x, z);
                    boolean fit = true;
                    for (int k = -2; k <= 3 && fit; k++) {
                        for (int w = -1; w <= 1 && fit; w++) {
                            int rx = x + sx * k + sz * w, rz = z + sz * k + sx * w;
                            fit = PlaneField.stream(rx, rz) && PlaneField.level(rx, rz) == here + (k >= 1 ? 1 : 0);
                        }
                    }
                    // (and it stays up there for as far as the thing gets: farther on it may turn, and come down again)
                    net.minecraft.util.math.Vec3d on = new net.minecraft.util.math.Vec3d(x + sx + 0.5, 0.0, z + sz + 0.5);
                    for (int k = 0; k < 40 && fit; k++) {
                        int rx = net.minecraft.util.math.MathHelper.floor(on.x), rz = net.minecraft.util.math.MathHelper.floor(on.z);
                        fit = PlaneField.stream(rx, rz) && PlaneField.level(rx, rz) > here;
                        net.minecraft.util.math.Vec3d f = PlaneField.flow(on.x, on.z);
                        on = f.lengthSquared() < 1.0e-6 ? on : on.add(f.x / Math.hypot(f.x, f.z) * 0.5, 0.0, f.z / Math.hypot(f.x, f.z) * 0.5);
                    }
                    if (fit) {
                        borneFrom = new BlockPos(x - sx, here + 1, z - sz);
                        borneWay = alongX ? sx : sz * 2;
                    }
                }
            }
            if (borneFrom != null) {
                force(borneFrom.getX(), borneFrom.getZ(), 2, true);
                borne = new net.minecraft.entity.ItemEntity(plane, borneFrom.getX() + 0.5, borneFrom.getY() + 0.1, borneFrom.getZ() + 0.5, new net.minecraft.item.ItemStack(com.windykindy49.dreamrift.registry.ModItems.DREAM), 0.0, 0.0, 0.0);
                borne.setNeverDespawn();
                plane.spawnEntity(borne);
            }
        });
        after(29, () -> Plane.enter(p, d()));
        after(70, () -> {
            {
                boolean up = false;
                if (borne != null && borneFrom != null) {
                    int bx = borne.getBlockX(), bz = borne.getBlockZ();
                    double gone = Math.abs(borneWay) == 1 ? (borne.getX() - (borneFrom.getX() + 0.5)) * borneWay : (borne.getZ() - (borneFrom.getZ() + 0.5)) * (borneWay / 2);
                    up = borne.isAlive() && PlaneField.stream(bx, bz) && borne.getY() >= PlaneField.level(bx, bz) + 0.9 && borne.getY() >= borneFrom.getY() + 0.9 && gone >= 2.0;
                    Dreamrift.LOG.info("SELFTEST note: relief: a dream laid on the stream at " + borneFrom + " before a step up is, a hundred ticks on, at " + borne.getPos() + " (alive " + borne.isAlive() + "), " + gone
                        + " along the stream; the stream lies at " + PlaneField.level(bx, bz) + " there");
                    borne.discard();
                    force(borneFrom.getX(), borneFrom.getZ(), 2, false);
                }
                check("a thing that lies on a stream which runs up a step is borne up the step and on: it is not pressed against it until it slides off the edge", up);
            }
            boolean out = SleepManager.isDreaming(p) && Plane.is(p.getWorld());
            RiftEntity own = out ? Plane.riftOf(plane, p.getUuid(), RiftEntity.TO_DREAM) : null;
            int here = PlaneField.level(p.getBlockX(), p.getBlockZ());
            Dreamrift.LOG.info("SELFTEST note: relief: the dreamer stands at " + p.getBlockPos() + " where the plane lies at " + here + ", their rift at " + (own == null ? null : own.getBlockPos()));
            check("one who goes out onto the plane stands on it, at the height it has there, with their own rift hanging beside them at that height",
                out && own != null && Math.abs(p.getY() - (here + 1.0)) <= 1.5 && standable(p.getBlockPos()) && Math.abs(own.getY() - (PlaneField.level(own.getBlockX(), own.getBlockZ()) + 1.0)) <= 12.0);
            // one who falls off it wakes when they have fallen far enough below the plane as it lies there, not below where it lay flat
            int below = PlaneField.fallBelow(p.getBlockX(), p.getBlockZ());
            check("how far one falls before waking is measured from the plane as it lies at that spot", below == here - 44);
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        });
        after(20, () -> check("and wakes as from any dream", !SleepManager.isAsleep(p)));
    }
}
