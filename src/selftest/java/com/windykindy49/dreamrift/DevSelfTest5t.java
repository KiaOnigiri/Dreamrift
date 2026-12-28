package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.d;

import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.entity.BottleEntity;
import com.windykindy49.dreamrift.entity.PasserbyEntity;
import com.windykindy49.dreamrift.entity.WanderingNightmareEntity;
import com.windykindy49.dreamrift.item.PlaneTools;
import com.windykindy49.dreamrift.plane.Bottles;
import com.windykindy49.dreamrift.plane.FirstDream;
import com.windykindy49.dreamrift.plane.Nest;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneChunkGenerator;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.plane.PlaneLife;
import com.windykindy49.dreamrift.plane.Rapids;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

/**
 * The upper reaches as a new world has them: narrow, and here and there torn. This sitting is run with the lie of the plane on and
 * its tears on (the others are run as old worlds have the plane), and tries that the streams narrow where they should, that a tear
 * is what it is said to be and lies only where it may, that the world is laid as the field says, that a bridge of the spool
 * crosses a wide one, and that those who keep to the streams deal with a tear each in its own way.
 */
public final class DevSelfTest5t {
    private static ServerPlayerEntity p;
    private static ServerWorld plane;
    private static boolean ok;
    private static PlaneField.Tear narrow, wide;
    private static PasserbyEntity walker, strider;
    private static WanderingNightmareEntity leaper, balked, loner;
    /** Where the bridge over the wide tear was woven from and which way, and the second one if it took two. */
    private static BlockPos bridgeFrom, bridgeFrom2;
    private static Direction bridgeWay, bridgeWay2;
    private static BottleEntity bottle;
    private static double bottleY;

    private DevSelfTest5t() {
    }

    private static void force(double x, double z, int rad, boolean on) {
        int cx = MathHelper.floor(x) >> 4, cz = MathHelper.floor(z) >> 4;
        for (int dz = -rad; dz <= rad; dz++) {
            for (int dx = -rad; dx <= rad; dx++) {
                plane.setChunkForced(cx + dx, cz + dz, on);
                if (on) {
                    plane.getChunk(cx + dx, cz + dz);
                }
            }
        }
    }

    private static void stand(ServerPlayerEntity who, BlockPos on, float yaw) {
        who.teleport(plane, on.getX() + 0.5, on.getY() + 1.0, on.getZ() + 0.5, yaw, 0.0F);
        who.setOnGround(true);
    }

    /** The block of stream nearest the spot so far along a tear and so far across it; null if no stream lies within two blocks of that spot. */
    private static BlockPos on(PlaneField.Tear t, double along, double across) {
        double[] s = t.spot(along, across);
        BlockPos best = null;
        double least = 2.5 * 2.5;
        for (int dz = -2; dz <= 2; dz++) {
            for (int dx = -2; dx <= 2; dx++) {
                int x = MathHelper.floor(s[0]) + dx, z = MathHelper.floor(s[1]) + dz;
                double far = (x + 0.5 - s[0]) * (x + 0.5 - s[0]) + (z + 0.5 - s[1]) * (z + 0.5 - s[1]);
                // (and on the same side of the tear as was asked for)
                if (far < least && PlaneField.stream(x, z) && t.place(x + 0.5, z + 0.5)[0] * along > 0.0) {
                    least = far;
                    best = new BlockPos(x, PlaneField.level(x, z), z);
                }
            }
        }
        return best;
    }

    /** How far along a tear a thing is: less than nought before it, as the stream runs, and more than nought past it. */
    private static double along(PlaneField.Tear t, net.minecraft.entity.Entity e) {
        return t.place(e.getX(), e.getZ())[0];
    }

    private static boolean standable(BlockPos at) {
        return !plane.getBlockState(at.down()).getCollisionShape(plane, at.down()).isEmpty() && plane.getBlockState(at).getCollisionShape(plane, at).isEmpty()
            && plane.getBlockState(at.up()).getCollisionShape(plane, at.up()).isEmpty();
    }

    /** Whether one walks, by steps of no more than a block up or down, from a block one stands in to where the stream goes on past a tear. */
    private static boolean walksOver(BlockPos from, PlaneField.Tear t) {
        Set<Long> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(from);
        seen.add(from.asLong());
        double side = Math.signum(t.place(from.getX() + 0.5, from.getZ() + 0.5)[0]);
        while (!queue.isEmpty()) {
            BlockPos at = queue.poll();
            double[] where = t.place(at.getX() + 0.5, at.getZ() + 0.5);
            if (where[0] * side < -(t.half() + 1.0) && Math.abs(where[1]) < 6.0 && PlaneField.stream(at.getX(), at.getZ())) {
                return true;
            }
            for (Direction dir : Direction.Type.HORIZONTAL) {
                for (int dy = 1; dy >= -1; dy--) {
                    BlockPos next = at.offset(dir).up(dy);
                    if (Math.abs(next.getX() - from.getX()) <= 40 && Math.abs(next.getZ() - from.getZ()) <= 40 && !seen.contains(next.asLong()) && standable(next)) {
                        seen.add(next.asLong());
                        queue.add(next);
                        break;
                    }
                }
            }
        }
        return false;
    }

    /** Whether the plane, as the field has it, leads round a tear within forty blocks of it: by a loop of its stream, or over an island. */
    private static boolean roundabout(PlaneField.Tear t) {
        BlockPos from = on(t, -(t.half() + 1.5), 0.0);
        if (from == null) {
            return true;
        }
        Set<Long> seen = new HashSet<>();
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{from.getX(), from.getZ()});
        seen.add(BlockPos.asLong(from.getX(), 0, from.getZ()));
        while (!queue.isEmpty()) {
            int[] at = queue.poll();
            if (t.place(at[0] + 0.5, at[1] + 0.5)[0] > t.half() + 1.0 && Math.abs(t.place(at[0] + 0.5, at[1] + 0.5)[1]) < 6.0) {
                return true;
            }
            for (int[] s : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                int x = at[0] + s[0], z = at[1] + s[1];
                if (Math.abs(x - from.getX()) <= 44 && Math.abs(z - from.getZ()) <= 44 && PlaneField.firm(x, z) && seen.add(BlockPos.asLong(x, 0, z))) {
                    queue.add(new int[]{x, z});
                }
            }
        }
        return false;
    }

    /** The least leap over a tear as the field has it: from the stream on the one side to the stream on the other, edge to edge. */
    private static double leastLeap(PlaneField.Tear t) {
        List<int[]> a = new ArrayList<>(), b = new ArrayList<>();
        int tx = MathHelper.floor(t.x()), tz = MathHelper.floor(t.z());
        for (int dz = -14; dz <= 14; dz++) {
            for (int dx = -14; dx <= 14; dx++) {
                double[] where = t.place(tx + dx + 0.5, tz + dz + 0.5);
                if (Math.abs(where[1]) <= 6.0 && Math.abs(where[0]) <= t.half() + 4.0 && PlaneField.stream(tx + dx, tz + dz)) {
                    (where[0] < 0.0 ? a : b).add(new int[]{tx + dx, tz + dz});
                }
            }
        }
        double least = 99.0;
        for (int[] one : a) {
            for (int[] other : b) {
                least = Math.min(least, Math.hypot(one[0] - other[0], one[1] - other[1]) - 1.0);
            }
        }
        return least;
    }

    static void script(MinecraftServer server) {
        after(5, () -> {
            p = DevSelfTest.p;
            plane = Plane.world(server);
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            p.clearStatusEffects();
            ok = PlaneField.torn && PlaneField.relief;
            check("this sitting is run on a plane as a new world has it: it rises and falls, and its upper reaches are narrow and torn", ok);
            if (!ok) {
                return;
            }
            // ---- a world that knew the mod before there were tears keeps its streams whole
            boolean oldWhole = false, newTorn = false;
            try {
                java.lang.reflect.Method read = DreamerState.class.getDeclaredMethod("read", NbtCompound.class);
                read.setAccessible(true);
                oldWhole = !((DreamerState)read.invoke(null, new NbtCompound())).torn();
                NbtCompound saved = new NbtCompound();
                saved.putBoolean("torn", true);
                newTorn = ((DreamerState)read.invoke(null, saved)).torn() && new DreamerState().torn();
            } catch (ReflectiveOperationException e) {
                Dreamrift.LOG.error("SELFTEST threw", e);
            }
            check("what a world saved before there were tears has no word of them, and keeps its streams whole; a new world has them, and keeps that", oldWhole && newTorn);

            // ---- how wide the streams are
            double[][] rings = new double[4][3];
            int[] far = {1500, 4500, 5700, 6800};
            for (int k = 0; k < far.length; k++) {
                rings[k][0] = 99.0;
                for (int n = 0; n < 6000; n++) {
                    double a = n * Math.PI * 2.0 / 6000, w = PlaneField.width(Math.cos(a) * far[k], Math.sin(a) * far[k]);
                    rings[k][0] = Math.min(rings[k][0], w);
                    rings[k][1] = Math.max(rings[k][1], w);
                    rings[k][2] += w / 6000.0;
                }
            }
            Dreamrift.LOG.info(String.format("SELFTEST note: tears: widths at 1500: %.2f..%.2f mean %.2f; at 4500: %.2f..%.2f mean %.2f; at 5700: %.2f..%.2f; at 6800: %.2f..%.2f mean %.2f",
                rings[0][0], rings[0][1], rings[0][2], rings[1][0], rings[1][1], rings[1][2], rings[2][0], rings[2][1], rings[3][0], rings[3][1], rings[3][2]));
            check("near the middle a stream is three blocks to nine wide; in the upper reaches three to five and a half; in the Source no more than four and a half",
                rings[0][0] >= 3.0 && rings[0][1] > 8.5 && rings[1][0] >= 3.0 && rings[1][1] <= 5.53 && rings[1][1] > 5.0 && rings[2][1] <= 5.53 && rings[3][0] >= 3.0 && rings[3][1] <= 4.51
                    && rings[1][2] < rings[0][2] - 1.0 && rings[3][2] < rings[1][2]);
            PlaneField.torn = false;
            double whole = PlaneField.width(4500.5, 0.5);
            for (int n = 0; n < 6000; n++) {
                whole = Math.max(whole, PlaneField.width(Math.cos(n * Math.PI / 3000) * 4500, Math.sin(n * Math.PI / 3000) * 4500));
            }
            PlaneField.torn = true;
            check("(on a plane whose upper reaches are whole the same streams are as wide there as anywhere)", whole > 8.5);

            // ---- the tears: none below the upper reaches
            int low = 0;
            for (int z = -2900; z <= 2900; z += 7) {
                for (int x = -2900; x <= 2900; x += 7) {
                    low += x * x + z * z < 3100 * 3100 && PlaneField.tearAt(x + 0.5, z + 0.5) != null ? 1 : 0;
                }
            }
            check("nothing is torn in the lower or the middle reaches", low == 0 && PlaneField.tears(-2900, -2900, 2900, 2900).stream().allMatch(t -> Math.hypot(t.x(), t.z()) >= PlaneField.MIDDLE + 150.0));

            // ---- and what a tear is, over a good stretch of the upper reaches and one of the Source
            List<PlaneField.Tear> all = new ArrayList<>(PlaneField.tears(3400, -900, 5200, 900));
            int upper = all.size();
            all.addAll(PlaneField.tears(6300, -500, 7300, 500));
            int narrows = 0, wides = 0, leaps = 0, levels = 0, clear = 0, apart = 0, straight = 0;
            double leastWide = 99.0, mostWide = 0.0;
            for (PlaneField.Tear t : all) {
                narrows += t.wide() ? 0 : 1;
                wides += t.wide() ? 1 : 0;
                double leap = leastLeap(t);
                boolean fits = t.wide() ? leap >= 10.0 && leap <= 13.6 : leap >= 2.0 && leap <= 3.8;
                if (t.wide()) {
                    leastWide = Math.min(leastWide, leap);
                    mostWide = Math.max(mostWide, leap);
                }
                if (!fits) {
                    Dreamrift.LOG.info("SELFTEST note: tears: a tear that does not fit: " + t + " least leap " + leap);
                }
                leaps += fits ? 1 : 0;
                // as high on the one side as on the other, and for a few blocks either way
                Set<Integer> heights = new HashSet<>();
                boolean alone = true, runs = true;
                int tx = MathHelper.floor(t.x()), tz = MathHelper.floor(t.z());
                for (int dz = -14; dz <= 14; dz++) {
                    for (int dx = -14; dx <= 14; dx++) {
                        double[] where = t.place(tx + dx + 0.5, tz + dz + 0.5);
                        if (Math.abs(where[0]) <= t.half() + 3.0 && Math.abs(where[1]) <= 3.0 && PlaneField.stream(tx + dx, tz + dz)) {
                            heights.add(PlaneField.level(tx + dx, tz + dz));
                        }
                    }
                }
                levels += heights.size() == 1 ? 1 : 0;
                // no island by it, no backwater, and where it lies the stream runs straight on: there is stream to stand on at either brink, on its middle line
                for (PlaneField.Island i : PlaneField.islands(tx - 30, tz - 30, tx + 30, tz + 30)) {
                    alone &= Math.hypot(t.x() - i.x(), t.z() - i.z()) >= i.radius() + 12.0;
                }
                alone &= PlaneField.backwaterNear(t.x(), t.z(), 12.0) == null;
                clear += alone ? 1 : 0;
                runs = on(t, -(t.half() + 1.5), 0.0) != null && on(t, t.half() + 1.5, 0.0) != null && on(t, -(t.half() + 5.0), 0.0) != null && on(t, t.half() + 5.0, 0.0) != null;
                straight += runs ? 1 : 0;
                boolean lone = true;
                for (PlaneField.Tear other : all) {
                    lone &= other == t || Math.hypot(other.x() - t.x(), other.z() - t.z()) >= PlaneField.TEARS_APART;
                }
                apart += lone ? 1 : 0;
            }
            Dreamrift.LOG.info("SELFTEST note: tears: " + upper + " in a stretch of the upper reaches, " + (all.size() - upper) + " in one of the Source; narrow " + narrows + ", wide " + wides
                + String.format(", the wide ones %.1f to %.1f blocks of nothing at the least; fitting %d, level %d, clear %d, straight %d, apart %d", leastWide, mostWide, leaps, levels, clear, straight, apart));
            check("the upper reaches and the Source are torn in plenty, more narrowly than widely: from tongue to tongue a narrow tear is three blocks of nothing, a wide one more than anyone leaps and less than a spool spans",
                upper >= 40 && all.size() - upper >= 15 && wides >= 5 && narrows > wides * 2 && leaps == all.size());
            // a stream does not end at a tear as if cut: it thins to a tongue. Across the stream, a block back from the brink, there is a block or two of
            // light; a taper's length further back there is all of the stream; and in between it never grows narrower going away from the brink
            int tongues = 0, fours = 0, thinned = 0, evenly = 0, sides = 0;
            for (PlaneField.Tear t : all) {
                for (int side = -1; side <= 1; side += 2) {
                    sides++;
                    int[] breadth = new int[(int)t.taper() + 4];
                    for (int back = 0; back < breadth.length; back++) {
                        Set<Long> row = new HashSet<>();
                        for (double across = -6.0; across <= 6.0; across += 0.25) {
                            double[] at = t.spot(side * (t.half() + 0.5 + back), across);
                            int x = MathHelper.floor(at[0]), z = MathHelper.floor(at[1]);
                            if (PlaneField.stream(x, z)) {
                                row.add(BlockPos.asLong(x, 0, z));
                            }
                        }
                        breadth[back] = row.size();
                    }
                    int full = breadth[breadth.length - 1];
                    // (a row counted square across a stream that runs aslant takes in a block more or less, so row is not held against row: no row
                    // further back is narrower than the brink by more than a block, and the further half is broader than the nearer)
                    boolean grows = true;
                    int near = 0, further = 0, mid = breadth.length / 2;
                    for (int back = 0; back < breadth.length; back++) {
                        // (one row by itself may be cut short by the corners of blocks where a stream of three goes aslant: it counts for as much as the lesser of those on either hand, but it is never empty)
                        int beside = Math.min(breadth[Math.max(back - 1, 0)], breadth[Math.min(back + 1, breadth.length - 1)]);
                        grows &= breadth[back] >= 1 && Math.max(breadth[back], beside) >= Math.min(breadth[0], breadth[1]) - 1;
                        if (back < mid) {
                            near += breadth[back];
                        } else if (back >= breadth.length - mid) {
                            further += breadth[back];
                        }
                    }
                    grows &= further > near || full <= 3;
                    tongues += breadth[0] >= 1 && breadth[0] <= 3 ? 1 : 0;
                    fours += breadth[0] == 4 ? 1 : 0;
                    thinned += full >= 3 && breadth[0] < full || full <= 3 ? 1 : 0;
                    evenly += grows ? 1 : 0;
                    if (breadth[0] < 1 || breadth[0] > 3 || !grows) {
                        Dreamrift.LOG.info("SELFTEST note: tears: a brink that is not a tongue: " + t + " side " + side + " breadths from the brink back " + java.util.Arrays.toString(breadth));
                    }
                }
            }
            Dreamrift.LOG.info("SELFTEST note: tears: brinks " + sides + ", a tongue of one to three blocks at " + tongues + ", thinner at the brink than a taper back at " + thinned + ", never narrowing away from the brink at " + evenly);
            // (across a stream that goes aslant a row may take in a fourth block, once in a hundred)
            check("a stream does not end at a tear as if cut: it thins as it comes to one, to a tongue a block or two wide at the brink", tongues + fours == sides && fours <= 1 + sides / 100 && thinned == sides && evenly == sides);
            check("the stream is as high on the one side of a tear as on the other, runs straight on past it, and no tear lies by an island, by a backwater or by another tear",
                levels == all.size() && clear == all.size() && straight == all.size() && apart == all.size());

            // ---- what is sent for or stood on a stream keeps clear of them
            boolean nests = true;
            for (int k = 0; k < Nest.SITES; k++) {
                Nest.Spot spot = Nest.spot(k);
                nests &= spot == null || PlaneField.tearNear(spot.middle().getX() + 0.5, spot.middle().getZ() + 0.5, 36.0) == null;
            }
            FirstDream.Spot first = FirstDream.spot();
            boolean pier = first == null || PlaneField.tearNear(first.pier().getX() + 0.5, first.pier().getZ() + 0.5, 36.0) == null;
            int courses = 0, torn = 0;
            for (int n = 0; n < 40; n++) {
                for (Rapids.Course c : Rapids.near(3600 + n % 8 * 200, -700 + n / 8 * 300)) {
                    courses++;
                    boolean by = false;
                    for (Rapids.Placed s : c.placed) {
                        by |= PlaneField.tearNear(s.x() + 0.5, s.z() + 0.5, 10.0) != null;
                    }
                    torn += by ? 1 : 0;
                }
            }
            Dreamrift.LOG.info("SELFTEST note: tears: nests clear " + nests + ", the last pier clear " + pier + ", runs of rapids looked at " + courses + ", with something of theirs by a tear " + torn);
            check("no nest and not the last pier lies by a tear, and no run of rapids has a stone, a gate or its chest by one", nests && pier && courses > 0 && torn == 0);

            // ---- a narrow tear does not set what lies past it adrift; a rift is opened on whole stream
            int joined = 0, asked = 0, onto = 0;
            for (PlaneField.Tear t : all) {
                if (t.wide() || asked >= 12) {
                    continue;
                }
                BlockPos a = on(t, -(t.half() + 2.0), 0.0), b = on(t, t.half() + 2.0, 0.0);
                if (a != null && b != null) {
                    asked++;
                    joined += PlaneField.adrift(a.getX(), a.getZ()) == PlaneField.adrift(b.getX(), b.getZ()) ? 1 : 0;
                    BlockPos way = PlaneField.nearestStream(MathHelper.floor(t.x()), MathHelper.floor(t.z()), 16);
                    onto += way != null && PlaneField.stream(way.getX(), way.getZ()) ? 1 : 0;
                }
            }
            check("what lies on the two sides of a narrow tear is one piece of the plane, and the stream nearest the middle of a tear is whole stream beside it", asked >= 8 && joined == asked && onto == asked);

            // ---- the two this sitting goes to: a narrow one and a wide one
            for (PlaneField.Tear t : all) {
                if (Math.hypot(t.x(), t.z()) > 5400.0 || roundabout(t)) {
                    continue;
                }
                if (!t.wide() && narrow == null) {
                    narrow = t;
                }
                if (t.wide() && wide == null) {
                    wide = t;
                }
            }
            ok = narrow != null && wide != null;
            if (!ok) {
                check("there is a narrow tear and a wide one to go to", false);
                return;
            }
            Dreamrift.LOG.info("SELFTEST note: tears: goes to the narrow one " + narrow + " and the wide one " + wide);
            p.teleport(DevSelfTest.ow, DevSelfTest.home.getX() + 0.5, DevSelfTest.Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            p.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            SleepManager.fallAsleep(p, false);
        });
        after(30, () -> {
            if (ok) {
                Plane.enter(p, d());
            }
        });
        after(70, () -> {
            if (!ok) {
                return;
            }
            ok = SleepManager.isDreaming(p) && Plane.is(p.getWorld());
            check("the dreamer is out on the plane", ok);
            if (!ok) {
                return;
            }
            force(narrow.x(), narrow.z(), 3, true);
            force(wide.x(), wide.z(), 3, true);
            // ---- the world is laid as the field says: no light where the stream is torn, nothing in the gap, and threads of light under the brink
            int wrong = 0, gapBlocks = 0, columns = 0, hung = 0, threadsWrong = 0;
            for (PlaneField.Tear t : new PlaneField.Tear[]{narrow, wide}) {
                int tx = MathHelper.floor(t.x()), tz = MathHelper.floor(t.z());
                for (int dz = -22; dz <= 22; dz++) {
                    for (int dx = -22; dx <= 22; dx++) {
                        int x = tx + dx, z = tz + dz;
                        double[] where = t.place(x + 0.5, z + 0.5);
                        if (Math.abs(where[0]) > t.half() + t.taper() + 2.0 || Math.abs(where[1]) > 6.0 || !PlaneField.streamBase(x, z)) {
                            continue;
                        }
                        columns++;
                        int level = PlaneField.level(x, z);
                        boolean light = plane.getBlockState(new BlockPos(x, level, z)).isOf(ModBlocks.DREAM_GLAZE);
                        wrong += light == PlaneField.stream(x, z) ? 0 : 1;
                        if (!PlaneField.stream(x, z)) {
                            for (int y = level - 3; y <= level + 3; y++) {
                                gapBlocks += plane.getBlockState(new BlockPos(x, y, z)).isAir() ? 0 : 1;
                            }
                        } else {
                            int threads = PlaneChunkGenerator.threads(x, z);
                            hung += threads;
                            for (int down = 1; down <= 4; down++) {
                                threadsWrong += plane.getBlockState(new BlockPos(x, level - down, z)).isOf(ModBlocks.DREAM_GLAZE) == (down <= threads) ? 0 : 1;
                            }
                        }
                    }
                }
            }
            Dreamrift.LOG.info("SELFTEST note: tears: columns of the two tears and their brinks " + columns + ", laid otherwise than the field says " + wrong + ", blocks in the gaps " + gapBlocks
                + ", blocks of thread hanging " + hung + ", threads laid otherwise " + threadsWrong);
            check("where a stream is torn or thinned away the world has no light and nothing else in its place; the tongues are there, and threads of light hang from their edges", columns > 150 && wrong == 0 && gapBlocks == 0
                && hung > 0 && threadsWrong == 0);

            // ---- the spool over the wide one
            BlockPos brink = on(wide, -(wide.half() + 1.0), 0.0);
            // the way a bridge is woven: the quarter of the compass nearest the way the stream runs
            Direction over = Math.abs(wide.ax()) >= Math.abs(wide.az()) ? (wide.ax() > 0.0 ? Direction.EAST : Direction.WEST) : (wide.az() > 0.0 ? Direction.SOUTH : Direction.NORTH);
            // (from the last block of stream that way)
            while (PlaneField.stream(brink.getX() + over.getOffsetX(), brink.getZ() + over.getOffsetZ())) {
                brink = brink.offset(over);
            }
            boolean before = walksOver(brink.up(), wide);
            stand(p, brink, over.asRotation());
            bridgeFrom = brink;
            bridgeWay = over;
            int first = PlaneTools.Spool.weave(p), second = 0;
            boolean crossed = walksOver(brink.up(), wide);
            if (!crossed) {
                // the stream runs aslant: the bridge passes the far brink by, and a second is woven from it at a corner, towards the stream
                Direction turn = over.getAxis() == Direction.Axis.X ? (wide.az() > 0.0 ? Direction.SOUTH : Direction.NORTH) : (wide.ax() > 0.0 ? Direction.EAST : Direction.WEST);
                for (int k = 1; k <= first && second == 0; k++) {
                    BlockPos from = brink.offset(over, k);
                    for (int n = 1; n <= PlaneTools.Spool.LONGEST; n++) {
                        BlockPos at = from.offset(turn, n);
                        if (PlaneField.stream(at.getX(), at.getZ()) && wide.place(at.getX() + 0.5, at.getZ() + 0.5)[0] > wide.half()) {
                            stand(p, from, turn.asRotation());
                            bridgeFrom2 = from;
                            bridgeWay2 = turn;
                            second = PlaneTools.Spool.weave(p);
                            break;
                        }
                    }
                }
                crossed = walksOver(brink.up(), wide);
            }
            Dreamrift.LOG.info("SELFTEST note: tears: the wide tear runs " + String.format("(%.2f, %.2f)", wide.ax(), wide.az()) + ", bridged " + over + " from " + brink + " with " + first
                + " blocks" + (second > 0 ? " and a second bridge of " + second : "") + "; walked over before " + before + ", after " + crossed);
            check("a wide tear cannot be walked over; a bridge of the spool woven from its brink, or two set at a corner where the stream runs aslant, carries one over it", !before && first > 0 && crossed);
            check("one bridge is enough where the stream runs within a little of north, south, east or west", second == 0 || Math.max(Math.abs(wide.ax()), Math.abs(wide.az())) < 0.998);

            // ---- those who keep to the streams. A passer-by before the narrow tear, another before the wide one; the dreamer behind the first
            BlockPos behind = on(narrow, -(narrow.half() + 11.0), 0.0), start = on(narrow, -(narrow.half() + 4.0), 0.0);
            stand(p, behind == null ? start : behind, 0.0F);
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 2000, 4, false, false, false));
            walker = ModEntities.PASSERBY.create(plane);
            walker.refreshPositionAndAngles(start.getX() + 0.5, start.getY() + 1.0, start.getZ() + 0.5, 0.0F, 0.0F);
            plane.spawnEntity(walker);
            // and a bottle on the stream beside it
            ItemStack letter = new ItemStack(ModItems.LETTER_BOTTLE);
            letter.getOrCreateNbt().putString(Bottles.TEXT, "Over the tear");
            bottle = Bottles.cast(p, letter, on(narrow, -(narrow.half() + 3.0), 0.0));
            bottleY = bottle == null ? 0.0 : bottle.getY();
        });
        after(160, () -> {
            if (!ok) {
                return;
            }
            Dreamrift.LOG.info("SELFTEST note: tears: the passer-by at the narrow tear: along " + along(narrow, walker) + " y " + walker.getY() + " level " + PlaneField.level(walker.getBlockX(), walker.getBlockZ())
                + " removed " + walker.isRemoved() + " crossing " + walker.crossing() + " no gravity " + walker.hasNoGravity() + "; the bottle " + (bottle == null ? null : along(narrow, bottle) + " y " + bottle.getY() + " removed " + bottle.isRemoved()));
            check("a passer-by that comes to a narrow tear on its way down the stream walks on over it and is on the stream again past it", !walker.isRemoved() && along(narrow, walker) > narrow.half()
                && !walker.crossing() && !walker.hasNoGravity() && walker.getY() >= PlaneField.level(walker.getBlockX(), walker.getBlockZ()) + 0.9);
            check("a bottle that drifts down the stream drifts on over a tear and lies on the stream again past it", bottle != null && !bottle.isRemoved() && along(narrow, bottle) > narrow.half() + 1.0
                // (within a step of it: where the stream has just stepped up or down under it, it is still riding the step)
                && Math.abs(bottle.getY() - (PlaneField.level(bottle.getBlockX(), bottle.getBlockZ()) + 1.0)) < 2.01);
            walker.discard();
            if (bottle != null) {
                bottle.discard();
            }
            // the wide one
            BlockPos behind = on(wide, -(wide.half() + 11.0), 0.0), start = on(wide, -(wide.half() + 4.0), 0.0);
            // (the bridges are taken up first: it is the tear that is tried, not the bridge)
            int tx = MathHelper.floor(wide.x()), tz = MathHelper.floor(wide.z());
            for (BlockPos at : BlockPos.iterate(tx - 30, PlaneField.level(tx, tz) - 2, tz - 30, tx + 30, PlaneField.level(tx, tz) + 2, tz + 30)) {
                if (plane.getBlockState(at).isOf(ModBlocks.MOON_BRIDGE)) {
                    plane.setBlockState(at, net.minecraft.block.Blocks.AIR.getDefaultState(), 3);
                }
            }
            stand(p, behind == null ? start : behind, 0.0F);
            strider = ModEntities.PASSERBY.create(plane);
            strider.refreshPositionAndAngles(start.getX() + 0.5, start.getY() + 1.0, start.getZ() + 0.5, 0.0F, 0.0F);
            plane.spawnEntity(strider);
        });
        after(60, () -> {
            if (ok) {
                Dreamrift.LOG.info("SELFTEST note: tears: the passer-by at the wide tear after sixty ticks: along " + along(wide, strider) + " crossing " + strider.crossing() + " removed " + strider.isRemoved());
            }
        });
        after(260, () -> {
            if (!ok) {
                return;
            }
            Dreamrift.LOG.info("SELFTEST note: tears: the passer-by at the wide tear: along " + along(wide, strider) + " y " + strider.getY() + " removed " + strider.isRemoved() + " crossing " + strider.crossing());
            check("and one that comes to a wide tear walks over that as well, as if the stream were there still", !strider.isRemoved() && along(wide, strider) > wide.half() && !strider.crossing()
                && !strider.hasNoGravity() && strider.getY() >= PlaneField.level(strider.getBlockX(), strider.getBlockZ()) + 0.9);
            strider.discard();
            // ---- a wandering nightmare hunts the dreamer over the narrow tear
            BlockPos prey = on(narrow, narrow.half() + 7.0, 0.0), lair = on(narrow, -(narrow.half() + 4.0), 0.0);
            stand(p, prey, 0.0F);
            p.setHealth(p.getMaxHealth());
            leaper = PlaneLife.wanderer(plane, lair.up(), false);
            leaper.setTarget(p);
        });
        for (int part = 0; part < 3; part++) {
            after(40, () -> {
                if (ok && !leaper.isRemoved() && leaper.getTarget() == null && along(narrow, leaper) < 0.0) {
                    leaper.setTarget(p);
                }
            });
        }
        after(20, () -> {
            if (!ok) {
                return;
            }
            Dreamrift.LOG.info("SELFTEST note: tears: the nightmare at the narrow tear: along " + along(narrow, leaper) + " y " + leaper.getY() + " removed " + leaper.isRemoved() + " target " + leaper.getTarget()
                + " crossing " + leaper.crossing() + ", the dreamer along " + along(narrow, p) + " hp " + p.getHealth());
            check("a wandering nightmare leaps a narrow tear after the one it hunts, and comes down on the stream", !leaper.isRemoved() && along(narrow, leaper) > narrow.half() - 0.5 && !leaper.hasNoGravity()
                && leaper.getY() >= PlaneField.level(leaper.getBlockX(), leaper.getBlockZ()) + 0.9);
            leaper.discard();
            // ---- and is stopped by the wide one
            BlockPos prey = on(wide, wide.half() + 5.0, 0.0), lair = on(wide, -(wide.half() + 4.0), 0.0);
            stand(p, prey, 0.0F);
            p.setHealth(p.getMaxHealth());
            balked = PlaneLife.wanderer(plane, lair.up(), false);
            balked.setTarget(p);
        });
        for (int part = 0; part < 4; part++) {
            after(40, () -> {
                if (ok && !balked.isRemoved() && balked.getTarget() == null) {
                    balked.setTarget(p);
                }
            });
        }
        after(20, () -> {
            if (!ok) {
                return;
            }
            Dreamrift.LOG.info("SELFTEST note: tears: the nightmare at the wide tear: along " + along(wide, balked) + " y " + balked.getY() + " removed " + balked.isRemoved() + " crossing " + balked.crossing()
                + ", the dreamer along " + along(wide, p) + " hp " + p.getHealth());
            check("a wide tear stops it: it stays on its own side, on the stream, and the one it hunts is not come at", !balked.isRemoved() && along(wide, balked) < -(wide.half() - 1.5) && !balked.crossing()
                && balked.getY() >= PlaneField.level(balked.getBlockX(), balked.getBlockZ()) + 0.9 && p.getHealth() == p.getMaxHealth());
            // ---- a bridge woven over the tear is a way for it as for anyone
            stand(p, bridgeFrom, bridgeWay.asRotation());
            int again = PlaneTools.Spool.weave(p);
            if (bridgeFrom2 != null) {
                stand(p, bridgeFrom2, bridgeWay2.asRotation());
                again += PlaneTools.Spool.weave(p);
            }
            Dreamrift.LOG.info("SELFTEST note: tears: the tear is bridged again with " + again + " blocks");
            stand(p, on(wide, wide.half() + 5.0, 0.0), 0.0F);
            balked.setTarget(p);
        });
        for (int part = 0; part < 12; part++) {
            after(40, () -> {
                if (ok && !balked.isRemoved() && balked.getTarget() == null && along(wide, balked) < 0.0) {
                    balked.setTarget(p);
                }
            });
        }
        after(20, () -> {
            if (!ok) {
                return;
            }
            Dreamrift.LOG.info("SELFTEST note: tears: the nightmare at the bridged tear: along " + along(wide, balked) + " y " + balked.getY() + " removed " + balked.isRemoved() + ", the dreamer along " + along(wide, p));
            check("over a bridge woven across the tear it comes as anyone would, and does not fall", !balked.isRemoved() && along(wide, balked) > wide.half() - 1.0
                && balked.getY() >= PlaneField.level(balked.getBlockX(), balked.getBlockZ()) + 0.9);
            balked.discard();
            int tx = MathHelper.floor(wide.x()), tz = MathHelper.floor(wide.z());
            for (BlockPos at : BlockPos.iterate(tx - 30, PlaneField.level(tx, tz) - 2, tz - 30, tx + 30, PlaneField.level(tx, tz) + 2, tz + 30)) {
                if (plane.getBlockState(at).isOf(ModBlocks.MOON_BRIDGE)) {
                    plane.setBlockState(at, net.minecraft.block.Blocks.AIR.getDefaultState(), 3);
                }
            }
            // ---- with no one to hunt, one that comes to the brink of a wide tear turns and goes the other way along its stream
            // (the dreamer hangs overhead, where it is not seen: it is not to be alone on the plane, or it would be gone)
            p.setInvulnerable(true);
            p.teleport(plane, wide.x(), PlaneField.level(tx, tz) + 30.0, wide.z(), 0.0F, 0.0F);
            p.getAbilities().flying = true;
            p.setNoGravity(true);
            loner = PlaneLife.wanderer(plane, on(wide, -(wide.half() + 2.0), 0.0).up(), false);
        });
        after(200, () -> {
            if (!ok) {
                return;
            }
            Dreamrift.LOG.info("SELFTEST note: tears: the nightmare left to itself by the wide tear: along " + along(wide, loner) + " removed " + loner.isRemoved() + " target " + loner.getTarget());
            check("left to itself at the brink of a wide tear it turns and goes back along its stream", !loner.isRemoved() && loner.getTarget() == null && along(wide, loner) < -(wide.half() + 6.0)
                && loner.getY() >= PlaneField.level(loner.getBlockX(), loner.getBlockZ()) + 0.9);
            loner.discard();
            p.setInvulnerable(false);
            p.setNoGravity(false);
            p.getAbilities().flying = false;
            p.clearStatusEffects();
            // tidying up
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        });
        after(20, () -> {
            if (narrow != null && wide != null) {
                force(narrow.x(), narrow.z(), 3, false);
                force(wide.x(), wide.z(), 3, false);
            }
            DreamerState.of(server).bottles = new NbtCompound();
            Bottles.reset();
            p.clearStatusEffects();
            p.setHealth(20.0F);
            p.teleport(DevSelfTest.ow, DevSelfTest.home.getX() + 0.5, DevSelfTest.Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            DevSelfTest.day();
        });
    }
}
