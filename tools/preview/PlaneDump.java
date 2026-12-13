import java.lang.reflect.*;
import java.util.*;
import net.minecraft.block.BlockState;

/**
 * Writes down a piece of the plane as its generator lays it, for tools/preview/blocks.py, without a world. Not part of the mod.
 *   args: outFile seed kind nth [margin]     the nth island of that kind (0 grove ... 10 maze) found going out from the middle
 *   args: outFile seed at x z radius         whatever lies about a spot
 */
public class PlaneDump {
    static Field F(Class<?> c, String n) throws Exception { Field f = c.getDeclaredField(n); f.setAccessible(true); return f; }

    public static void main(String[] a) throws Exception {
        net.minecraft.SharedConstants.createGameVersion();
        net.minecraft.Bootstrap.initialize();
        Class<?> simple = Class.forName("net.minecraft.registry.SimpleRegistry");
        for (Object r : net.minecraft.registry.Registries.REGISTRIES) {
            if (simple.isInstance(r)) {
                F(simple, "frozen").setBoolean(r, false);
                if (r == net.minecraft.registry.Registries.BLOCK || r == net.minecraft.registry.Registries.ITEM || r == net.minecraft.registry.Registries.ENTITY_TYPE
                    || r == net.minecraft.registry.Registries.BLOCK_ENTITY_TYPE || r == net.minecraft.registry.Registries.FLUID || r == net.minecraft.registry.Registries.GAME_EVENT) {
                    F(simple, "intrusiveValueToEntry").set(r, new IdentityHashMap<>());
                }
            }
        }
        try {
            Class.forName("com.windykindy49.dreamrift.registry.ModBlocks");
        } catch (Throwable t) {
            Throwable c = t;
            while (c.getCause() != null) c = c.getCause();
            c.printStackTrace();
        }
        com.windykindy49.dreamrift.plane.PlaneField.salt = Long.parseLong(a[1]);
        com.windykindy49.dreamrift.plane.PlaneField.relief = System.getenv("RELIEF") != null;
        com.windykindy49.dreamrift.plane.PlaneField.torn = System.getenv("TORN") != null;
        int cx, cz, reach;
        String name;
        Map<Long, BlockState> pre = null;
        if (a[2].equals("drift")) {
            // the twelve things of a dream's drift, in two rows
            pre = new LinkedHashMap<>();
            final Map<Long, BlockState> into = pre;
            java.util.Random random = new java.util.Random(Long.parseLong(a[1]));
            for (int k = 0; k < 12; k++) {
                final int ox = (k % 6) * 9, oz = (k / 6) * 10;
                com.windykindy49.dreamrift.core.Drifts.draw(k, random).each((p, state) -> into.put(net.minecraft.util.math.BlockPos.asLong(ox + p.getX(), p.getY(), oz + p.getZ()), state));
            }
            cx = 0; cz = 0; reach = 0;
            name = "drift";
        } else if (a[2].equals("trial")) {
            // one of the dreams out of the Sandman's sack, as it is laid: the round one comes to, and its islands in their arc (without the paths)
            pre = new LinkedHashMap<>();
            final Map<Long, BlockState> into = pre;
            int index = Integer.parseInt(a[3]);
            java.lang.reflect.Method isle = com.windykindy49.dreamrift.core.Trials.class.getDeclaredMethod("isle", int.class, java.util.Random.class, boolean.class, int.class);
            isle.setAccessible(true);
            java.util.Random random = new java.util.Random(0x53414E44L * (index + 1));
            int count = 2 + index % 2;
            net.minecraft.util.math.BlockPos o = new net.minecraft.util.math.BlockPos(0, 0, 0);
            for (int dz = -4; dz <= 4; dz++) {
                for (int dx = -4; dx <= 4; dx++) {
                    double far = Math.sqrt(dx * dx + dz * dz);
                    if (far <= 4.3) {
                        into.put(net.minecraft.util.math.BlockPos.asLong(dx, -1, dz), far > 3.0 ? com.windykindy49.dreamrift.registry.ModBlocks.CLOUD_WOOL.getDefaultState() : com.windykindy49.dreamrift.registry.ModBlocks.DREAMSTONE.getDefaultState());
                    }
                }
            }
            for (int k = 0; k < count; k++) {
                net.minecraft.nbt.NbtCompound snap = (net.minecraft.nbt.NbtCompound)isle.invoke(null, (index + k * 3) % 4, random, k == count - 1, k);
                final net.minecraft.util.math.BlockPos at = com.windykindy49.dreamrift.core.Trials.isleAt(o, k);
                com.windykindy49.dreamrift.core.Snapshot.each(snap, (dx, dy, dz, state) -> into.put(net.minecraft.util.math.BlockPos.asLong(at.getX() + dx, dy, at.getZ() + dz), state));
            }
            cx = 0; cz = 0; reach = 0;
            name = "trial " + index;
        } else if (a[2].equals("around")) {
            // a waking place with what lies about it, on level grass
            pre = new LinkedHashMap<>();
            final Map<Long, BlockState> into = pre;
            String kind = a[3];
            long seed = Long.parseLong(a[1]);
            int margin = kind.equals("abode") ? 6 : 5;
            com.windykindy49.dreamrift.world.Build.Sketch place = switch (kind) {
                case "moon_glade" -> com.windykindy49.dreamrift.world.Waking.glade(seed);
                case "sleepy_well" -> com.windykindy49.dreamrift.world.Waking.well(seed);
                case "dreamers_circle" -> com.windykindy49.dreamrift.world.Waking.circle(seed);
                case "thin_place" -> com.windykindy49.dreamrift.world.Waking.thin(seed);
                default -> com.windykindy49.dreamrift.world.Waking.abode(seed);
            };
            int[] size = switch (kind) {
                case "moon_glade" -> new int[]{13, 13};
                case "sleepy_well" -> new int[]{7, 7};
                case "dreamers_circle" -> new int[]{15, 15};
                case "thin_place" -> new int[]{9, 9};
                default -> new int[]{31, 25};
            };
            int wide = size[0] + margin * 2, deep = size[1] + margin * 2;
            for (int z = 0; z < deep; z++) for (int x = 0; x < wide; x++) into.put(net.minecraft.util.math.BlockPos.asLong(x, 0, z), net.minecraft.block.Blocks.GRASS_BLOCK.getDefaultState());
            place.each((p, state) -> { if (p.getY() >= 0) into.put(net.minecraft.util.math.BlockPos.asLong(margin + p.getX(), p.getY(), margin + p.getZ()), state); });
            for (com.windykindy49.dreamrift.world.Waking.Lies l : com.windykindy49.dreamrift.world.Waking.around(kind, seed, wide, deep, margin)) {
                for (int k = 0; k < l.column().length; k++) into.put(net.minecraft.util.math.BlockPos.asLong(l.x(), 1 + k, l.z()), l.column()[k]);
            }
            cx = 0; cz = 0; reach = 0;
            name = "around " + kind;
        } else if (a[2].equals("first") || a[2].equals("pier")) {
            com.windykindy49.dreamrift.plane.FirstDream.Spot spot = com.windykindy49.dreamrift.plane.FirstDream.spot();
            net.minecraft.util.math.BlockPos p = a[2].equals("first") ? spot.island() : spot.pier();
            cx = p.getX(); cz = p.getZ(); reach = a.length > 3 ? Integer.parseInt(a[3]) : 26;
            name = a[2] + " at " + p + " island " + spot.island() + " pier " + spot.pier();
            System.err.println(name);
        } else if (a[2].equals("nest")) {
            com.windykindy49.dreamrift.plane.Nest.Spot spot = null;
            for (int k = 0; k < 8 && spot == null; k++) spot = com.windykindy49.dreamrift.plane.Nest.spot(k);
            cx = spot.middle().getX(); cz = spot.middle().getZ(); reach = a.length > 3 ? Integer.parseInt(a[3]) : 14;
            name = "nest at " + spot;
            System.err.println(name);
        } else if (a[2].equals("rapids")) {
            com.windykindy49.dreamrift.plane.Rapids.Course course = null;
            for (int r = 0; r < 4000 && course == null; r += 150) {
                for (int q = 0; q < 8 && course == null; q++) {
                    List<com.windykindy49.dreamrift.plane.Rapids.Course> near = com.windykindy49.dreamrift.plane.Rapids.near(Math.cos(q) * r, Math.sin(q) * r);
                    if (!near.isEmpty()) course = near.get(0);
                }
            }
            boolean foot = a.length > 3 && a[3].equals("foot");
            int k = foot ? course.xs.length - 1 : 0;
            cx = (int) course.xs[k]; cz = (int) course.zs[k]; reach = 12;
            name = "rapids " + course.id + (foot ? " foot" : " head") + " chest " + course.chest;
            if (foot && course.chest != null) { cx = course.chest.getX(); cz = course.chest.getZ(); }
            System.err.println(name);
        } else if (a[2].equals("backwater")) {
            List<com.windykindy49.dreamrift.plane.PlaneField.Backwater> pools = com.windykindy49.dreamrift.plane.PlaneField.backwaters(-3000, -3000, 3000, 3000);
            com.windykindy49.dreamrift.plane.PlaneField.Backwater pool = pools.get(Math.min(pools.size() - 1, a.length > 3 ? Integer.parseInt(a[3]) : 0));
            cx = pool.x(); cz = pool.z(); reach = pool.radius() + 4;
            name = "backwater " + pool + " of " + pools.size();
            System.err.println(name);
        } else if (a[2].equals("isletat")) {
            // the first islet that is not a cloud in the square a[3] a[4] .. a[5] a[6], and what is laid at its middle and under it
            com.windykindy49.dreamrift.plane.Islets.Islet one = com.windykindy49.dreamrift.plane.Islets.islets(Integer.parseInt(a[3]), Integer.parseInt(a[4]), Integer.parseInt(a[5]), Integer.parseInt(a[6])).stream()
                .filter(i -> i.kind() != com.windykindy49.dreamrift.plane.Islets.CLOUD).findFirst().orElse(null);
            System.err.println("islet " + one + " plane there " + (one == null ? 0 : com.windykindy49.dreamrift.plane.PlaneField.level(one.x(), one.z())));
            if (one != null) {
                com.windykindy49.dreamrift.plane.Islets.fill((x, y, z, state) -> {
                    if (x == one.x() && z == one.z()) System.err.println("  column y " + y + " " + state);
                }, one.x() >> 4, one.z() >> 4);
            }
            return;
        } else if (a[2].equals("run")) {
            // the run of rapids of a region, and whether its chest finds it again
            com.windykindy49.dreamrift.plane.Rapids.Course c = com.windykindy49.dreamrift.plane.Rapids.course(Integer.parseInt(a[3]), Integer.parseInt(a[4]));
            System.err.println("course " + (c == null ? null : c.id + " chest " + c.chest + " length " + c.length()));
            if (c != null && c.chest != null) {
                com.windykindy49.dreamrift.plane.Rapids.Course back = com.windykindy49.dreamrift.plane.Rapids.ofChest(c.chest);
                System.err.println("of its chest: " + (back == null ? null : back.id) + "; near its chest: " + com.windykindy49.dreamrift.plane.Rapids.near(c.chest.getX(), c.chest.getZ()).stream().map(k -> k.id + "@" + k.chest).toList());
            }
            return;
        } else if (a[2].equals("runs")) {
            // how many regions think of a run, and how many of those stand once runs that meet have given way
            int r = Integer.parseInt(a[3]), raw = 0, stand = 0, chests = 0;
            java.lang.reflect.Method think = com.windykindy49.dreamrift.plane.Rapids.class.getDeclaredMethod("raw", int.class, int.class);
            think.setAccessible(true);
            java.util.Set<net.minecraft.util.math.BlockPos> seen = new java.util.HashSet<>();
            for (int rz = -r; rz <= r; rz++) {
                for (int rx = -r; rx <= r; rx++) {
                    com.windykindy49.dreamrift.plane.Rapids.Course c = com.windykindy49.dreamrift.plane.Rapids.course(rx, rz);
                    raw += think.invoke(null, rx, rz) != null ? 1 : 0;
                    if (c != null) {
                        stand++;
                        chests += seen.add(c.chest) ? 0 : 1;
                    }
                }
            }
            System.err.println("runs thought of " + raw + ", standing " + stand + ", chests shared among those standing " + chests + ", regions " + (2 * r + 1) * (2 * r + 1));
            return;
        } else if (a[2].equals("maze")) {
            // the maze of the island at a spot: whether what the plane lays there is what the maze plans
            // (maze all r: every maze within r of the middle)
            boolean every = a[3].equals("all");
            int mx = every ? 0 : Integer.parseInt(a[3]), mz = every ? 0 : Integer.parseInt(a[4]), mr = every ? Integer.parseInt(a[4]) : 4;
            for (com.windykindy49.dreamrift.plane.PlaneField.Island i : com.windykindy49.dreamrift.plane.PlaneField.islands(mx - mr, mz - mr, mx + mr, mz + mr)) {
                com.windykindy49.dreamrift.plane.Maze.Layout m = com.windykindy49.dreamrift.plane.Maze.of(i);
                if (m == null) continue;
                Map<Long, BlockState> laid = new java.util.HashMap<>();
                Map<Long, String> order = new java.util.HashMap<>();
                for (int chz = (i.z() - 40) >> 4; chz <= (i.z() + 40) >> 4; chz++) {
                    for (int chx = (i.x() - 40) >> 4; chx <= (i.x() + 40) >> 4; chx++) {
                        final int ax = chx, az = chz;
                        com.windykindy49.dreamrift.plane.PlaneChunkGenerator.fill(new com.windykindy49.dreamrift.plane.PlaneChunkGenerator.Canvas() {
                            public void lay(int x, int y, int z, BlockState state) {
                                if (x >> 4 == ax && z >> 4 == az) {
                                    long k = net.minecraft.util.math.BlockPos.asLong(x, y, z);
                                    order.merge(k, state.getBlock().toString(), (o, n) -> o + " then " + n);
                                    laid.put(k, state);
                                }
                            }
                            public boolean free(int x, int y, int z) {
                                return x >> 4 == ax && z >> 4 == az && !laid.containsKey(net.minecraft.util.math.BlockPos.asLong(x, y, z));
                            }
                        }, chx, chz);
                    }
                }
                int amiss = 0;
                for (com.windykindy49.dreamrift.plane.Hidden.Put put : m.puts) {
                    BlockState there = laid.get(net.minecraft.util.math.BlockPos.asLong(put.x(), put.y(), put.z()));
                    if (there == null || !there.isOf(put.state().getBlock())) {
                        if (amiss++ < 12) System.err.println("amiss at " + put.x() + "," + put.y() + "," + put.z() + ": wants " + put.state().getBlock() + ", laid " + order.get(net.minecraft.util.math.BlockPos.asLong(put.x(), put.y(), put.z())));
                    }
                }
                for (net.minecraft.util.math.BlockPos at : m.ores) {
                    if (!every || !String.valueOf(order.get(at.asLong())).endsWith("onirite_ore}")) System.err.println("ore at " + at.toShortString() + ": " + order.get(at.asLong()));
                }
                System.err.println("maze at " + i.x() + "," + i.z() + " level " + com.windykindy49.dreamrift.plane.PlaneField.level(i) + ": " + m.puts.size() + " puts, " + amiss + " amiss, heart " + m.heart().toShortString() + " " + order.get(m.heart().asLong()));
            }
            return;
        } else if (a[2].equals("tears")) {
            // the tears of a square of the upper reaches: how many, how wide, how often along a stream, and whether each is what a tear should be
            final int ox = Integer.parseInt(a[3]), oz = Integer.parseInt(a[4]), r = Integer.parseInt(a[5]);
            int narrow = 0, wide = 0, bad = 0, shown = 0;
            long cells = 0, torn = 0;
            double widthSum = 0.0, widthMax = 0.0;
            for (int z = oz - r; z <= oz + r; z++) {
                for (int x = ox - r; x <= ox + r; x++) {
                    if (com.windykindy49.dreamrift.plane.PlaneField.streamBase(x, z)) {
                        cells++;
                        double w = com.windykindy49.dreamrift.plane.PlaneField.width(x + 0.5, z + 0.5);
                        widthSum += w;
                        widthMax = Math.max(widthMax, w);
                        torn += com.windykindy49.dreamrift.plane.PlaneField.stream(x, z) ? 0 : 1;
                    }
                }
            }
            for (com.windykindy49.dreamrift.plane.PlaneField.Tear t : com.windykindy49.dreamrift.plane.PlaneField.tears(ox - r, oz - r, ox + r, oz + r)) {
                if (t.wide()) wide++; else narrow++;
                // the least leap over it: from the stream on the one side to the stream on the other, edge to edge; and the heights of the two brinks
                StringBuilder what = new StringBuilder();
                boolean ok = true;
                java.util.List<int[]> sideA = new java.util.ArrayList<>(), sideB = new java.util.ArrayList<>();
                int tx = (int)Math.floor(t.x()), tz = (int)Math.floor(t.z());
                java.util.Set<Integer> levels = new java.util.TreeSet<>();
                for (int dz = -14; dz <= 14; dz++) for (int dx = -14; dx <= 14; dx++) {
                    double[] pl = t.place(tx + dx + 0.5, tz + dz + 0.5);
                    if (Math.abs(pl[1]) > 6.0 || Math.abs(pl[0]) > t.half() + 4.0 || !com.windykindy49.dreamrift.plane.PlaneField.stream(tx + dx, tz + dz)) continue;
                    (pl[0] < 0 ? sideA : sideB).add(new int[]{tx + dx, tz + dz});
                    levels.add(com.windykindy49.dreamrift.plane.PlaneField.level(tx + dx, tz + dz));
                }
                double least = 99.0;
                for (int[] p : sideA) for (int[] q : sideB) least = Math.min(least, Math.hypot(p[0] - q[0], p[1] - q[1]) - 1.0);
                // and that the tear takes the stream out from bank to bank: no way round it by what is left
                boolean round = false;
                {
                    java.util.ArrayDeque<int[]> q = new java.util.ArrayDeque<>(sideA.isEmpty() ? java.util.List.of() : java.util.List.of(sideA.get(0)));
                    java.util.Set<Long> seen = new java.util.HashSet<>();
                    java.util.Set<Long> goal = new java.util.HashSet<>();
                    for (int[] p : sideB) goal.add(net.minecraft.util.math.ChunkPos.toLong(p[0], p[1]));
                    while (!q.isEmpty() && !round) {
                        int[] cur = q.poll();
                        for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}}) {
                            int nx = cur[0] + d[0], nz = cur[1] + d[1];
                            if (Math.abs(nx - tx) > 40 || Math.abs(nz - tz) > 40 || !seen.add(net.minecraft.util.math.ChunkPos.toLong(nx, nz)) || !com.windykindy49.dreamrift.plane.PlaneField.firm(nx, nz)) continue;
                            if (goal.contains(net.minecraft.util.math.ChunkPos.toLong(nx, nz))) round = true;
                            q.add(new int[]{nx, nz});
                        }
                    }
                }
                what.append(String.format(" sides %d/%d, least leap %.1f, levels %s%s", sideA.size(), sideB.size(), least, levels, round ? ", A WAY ROUND within 40" : ""));
                ok &= !sideA.isEmpty() && !sideB.isEmpty() && levels.size() == 1 && (t.wide() ? least >= 10.0 && least <= 13.6 : least >= 2.0 && least <= 3.8);
                // nothing of an island in it, and no island's shore within a few blocks
                for (com.windykindy49.dreamrift.plane.PlaneField.Island i : com.windykindy49.dreamrift.plane.PlaneField.islands((int)t.x() - 12, (int)t.z() - 12, (int)t.x() + 12, (int)t.z() + 12)) {
                    for (int dz = -11; dz <= 11; dz++) for (int dx = -11; dx <= 11; dx++) {
                        if (i.covers((int)Math.floor(t.x()) + dx, (int)Math.floor(t.z()) + dz) && t.covers(Math.floor(t.x()) + dx + 0.5, Math.floor(t.z()) + dz + 0.5)) { ok = false; what.append(" ISLAND IN IT"); dx = 99; dz = 99; }
                    }
                }
                double far = Math.hypot(t.x(), t.z());
                ok &= far >= com.windykindy49.dreamrift.plane.PlaneField.MIDDLE + 150.0;
                ok &= com.windykindy49.dreamrift.plane.PlaneField.backwaterNear(t.x(), t.z(), 12.0) == null;
                if (!ok) bad++;
                if (!ok || shown++ < 8) System.err.println((ok ? "tear " : "BAD tear ") + (t.wide() ? "wide " : "narrow ") + String.format("at %.0f, %.0f (far %.0f) half %.1f", t.x(), t.z(), far, t.half()) + what);
            }
            System.err.println("square about " + ox + "," + oz + " r " + r + ": stream columns " + cells + " (mean width " + String.format("%.2f", cells == 0 ? 0.0 : widthSum / cells) + ", widest " + String.format("%.2f", widthMax)
                + "), torn out " + torn + "; tears narrow " + narrow + ", wide " + wide + ", wrong " + bad
                + "; about one tear every " + (narrow + wide == 0 ? "-" : String.format("%.0f", cells / Math.max(1.0, widthSum / cells) / (narrow + wide))) + " blocks of stream");
            return;
        } else if (a[2].equals("cut")) {
            // what of a square of the plane the wide tears cut off from the rest of it, for one who has no spool: the ground is walked (a narrow tear is
            // leapt), once with the wide tears as they are and once as if they could be walked over, and what is one piece only in the second walk is counted
            final int ox = Integer.parseInt(a[3]), oz = Integer.parseInt(a[4]), r = Integer.parseInt(a[5]), n = 2 * r + 1;
            byte[] kind = new byte[n * n];
            for (int z = 0; z < n; z++) {
                for (int x = 0; x < n; x++) {
                    int wx = ox - r + x, wz = oz - r + z;
                    boolean firm = com.windykindy49.dreamrift.plane.PlaneField.firm(wx, wz);
                    kind[z * n + x] = (byte)(firm || com.windykindy49.dreamrift.plane.PlaneField.leap(wx, wz) ? 1 : com.windykindy49.dreamrift.plane.PlaneField.tornAway(wx, wz) ? 2 : 0);
                }
            }
            int[][] comp = new int[2][n * n];
            java.util.List<int[]> info0 = new java.util.ArrayList<>(), info1 = new java.util.ArrayList<>();
            for (int pass = 0; pass < 2; pass++) {
                int next = 0;
                int[] stack = new int[n * n];
                for (int start = 0; start < n * n; start++) {
                    if (comp[pass][start] != 0 || kind[start] == 0 || pass == 0 && kind[start] == 2) continue;
                    next++;
                    int size = 0, border = 0, top = 0;
                    stack[top++] = start;
                    comp[pass][start] = next;
                    while (top > 0) {
                        int cur = stack[--top], qx = cur % n, qz = cur / n;
                        if (kind[cur] == 1) size++;
                        if (qx == 0 || qz == 0 || qx == n - 1 || qz == n - 1) border = 1;
                        for (int d = 0; d < 4; d++) {
                            int nx = qx + (d == 0 ? 1 : d == 1 ? -1 : 0), nz = qz + (d == 2 ? 1 : d == 3 ? -1 : 0);
                            if (nx < 0 || nz < 0 || nx >= n || nz >= n) continue;
                            int at = nz * n + nx;
                            if (comp[pass][at] == 0 && kind[at] != 0 && (pass == 1 || kind[at] == 1)) {
                                comp[pass][at] = next;
                                stack[top++] = at;
                            }
                        }
                    }
                    (pass == 0 ? info0 : info1).add(new int[]{size, border});
                }
            }
            // a piece of the first walk that does not reach the border of the square, and lies in a piece of the second walk that is bigger: cut off by wide tears alone
            long firmAll = 0, cutCells = 0;
            int cutPieces = 0, biggest = 0;
            java.util.Set<Integer> cutIds = new java.util.HashSet<>();
            int[] whole1 = new int[info0.size() + 1];
            for (int i = 0; i < n * n; i++) {
                if (kind[i] == 1) {
                    firmAll++;
                    whole1[comp[0][i]] = comp[1][i];
                }
            }
            for (int id = 1; id <= info0.size(); id++) {
                int[] mine = info0.get(id - 1), outer = info1.get(whole1[id] - 1);
                if (mine[1] == 0 && outer[0] > mine[0]) {
                    cutPieces++;
                    cutCells += mine[0];
                    biggest = Math.max(biggest, mine[0]);
                    cutIds.add(id);
                }
            }
            int islands = 0, cutIslands = 0;
            for (com.windykindy49.dreamrift.plane.PlaneField.Island i : com.windykindy49.dreamrift.plane.PlaneField.islands(ox - r + 20, oz - r + 20, ox + r - 20, oz + r - 20)) {
                int x = i.x() - (ox - r), z = i.z() - (oz - r);
                if (x < 0 || z < 0 || x >= n || z >= n || kind[z * n + x] != 1) continue;
                islands++;
                cutIslands += cutIds.contains(comp[0][z * n + x]) ? 1 : 0;
            }
            int wideTears = 0, narrowTears = 0;
            for (com.windykindy49.dreamrift.plane.PlaneField.Tear t : com.windykindy49.dreamrift.plane.PlaneField.tears(ox - r, oz - r, ox + r, oz + r)) {
                if (t.wide()) wideTears++; else narrowTears++;
            }
            System.err.println("square about " + ox + "," + oz + " r " + r + ": ground to walk " + firmAll + " columns, tears narrow " + narrowTears + " wide " + wideTears
                + "; cut off from the rest by wide tears alone: " + cutPieces + " pieces, " + cutCells + " columns (" + String.format("%.2f", 100.0 * cutCells / Math.max(1, firmAll)) + "%), the biggest "
                + biggest + " columns; islands " + islands + ", of them on such a piece " + cutIslands);
            return;
        } else if (a[2].equals("widths")) {
            // how wide the streams are at each distance from the middle: the least, the mean and the most, on a ring
            for (int far : new int[]{500, 1500, 2500, 2800, 3000, 3200, 3400, 4500, 5800, 6000, 6400, 7500}) {
                double least = 99.0, most = 0.0, sum = 0.0;
                int n = 0;
                for (int k = 0; k < 4000; k++) {
                    double ang = k * Math.PI * 2.0 / 4000;
                    double w = com.windykindy49.dreamrift.plane.PlaneField.width(Math.cos(ang) * far, Math.sin(ang) * far);
                    least = Math.min(least, w); most = Math.max(most, w); sum += w; n++;
                }
                System.err.println(String.format("at %d: width %.2f .. %.2f, mean %.2f", far, least, most, sum / n));
            }
            return;
        } else if (a[2].equals("touch")) {
            // how many islands touch a stream at all, and how many touch the one the plane reckons them to lie against
            int r = Integer.parseInt(a[3]), all = 0, none = 0, notOwn = 0;
            final int tox = a.length > 4 ? Integer.parseInt(a[4]) : 0, toz = a.length > 5 ? Integer.parseInt(a[5]) : 0;
            for (com.windykindy49.dreamrift.plane.PlaneField.Island i : com.windykindy49.dreamrift.plane.PlaneField.islands(tox - r, toz - r, tox + r, toz + r)) {
                all++;
                net.minecraft.util.math.BlockPos own = com.windykindy49.dreamrift.plane.PlaneField.nearestStream(i.x(), i.z(), 60);
                boolean any = false, mine = false;
                int R = i.radius() + 2;
                for (int dz = -R; dz <= R; dz++) {
                    for (int dx = -R; dx <= R; dx++) {
                        int x = i.x() + dx, z = i.z() + dz;
                        if (!i.covers(x, z)) continue;
                        if (com.windykindy49.dreamrift.plane.PlaneField.stream(x, z)) { any = true; continue; }
                        for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
                            if (com.windykindy49.dreamrift.plane.PlaneField.stream(x + d.getOffsetX(), z + d.getOffsetZ())) any = true;
                        }
                    }
                }
                if (own != null) {
                    // the stream it is reckoned to lie against is touched if a walk of stream cells leads from that cell to the island's shore within a few blocks
                    java.util.ArrayDeque<long[]> q = new java.util.ArrayDeque<>();
                    java.util.Set<Long> seen = new java.util.HashSet<>();
                    q.add(new long[]{own.getX(), own.getZ()});
                    seen.add(net.minecraft.util.math.ChunkPos.toLong(own.getX(), own.getZ()));
                    while (!q.isEmpty() && !mine) {
                        long[] c = q.poll();
                        for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
                            int x = (int)c[0] + d.getOffsetX(), z = (int)c[1] + d.getOffsetZ();
                            if (Math.abs(x - i.x()) > i.radius() + 14 || Math.abs(z - i.z()) > i.radius() + 14 || !seen.add(net.minecraft.util.math.ChunkPos.toLong(x, z))) continue;
                            if (com.windykindy49.dreamrift.plane.PlaneField.stream(x, z)) q.add(new long[]{x, z});
                            else if (i.covers(x, z)) mine = true;
                        }
                    }
                }
                if (!any) { none++; System.err.println("touches no stream: kind " + i.kind() + " at " + i.x() + ", " + i.z() + " r " + i.radius()); }
                else if (!mine) { notOwn++; if (notOwn <= 6) System.err.println("touches a stream but not the nearest way in from its own: kind " + i.kind() + " at " + i.x() + ", " + i.z() + " r " + i.radius() + " own " + own); }
            }
            System.err.println("islands " + all + ", touching no stream " + none + ", not walked to from their own stream " + notOwn);
            return;
        } else if (a[2].equals("onirite")) {
            // the share of islands with onirite under them in the first band of the Source, all the way round, and in the square the self-test looks at
            int[] n = new int[4];
            for (int bz = -9000; bz < 9000; bz += 1000) {
                for (int bx = -9000; bx < 9000; bx += 1000) {
                    for (com.windykindy49.dreamrift.plane.PlaneField.Island i : com.windykindy49.dreamrift.plane.PlaneField.islands(bx, bz, bx + 999, bz + 999)) {
                        if (i.x() < bx || i.x() > bx + 999 || i.z() < bz || i.z() > bz + 999) continue;
                        double far = Math.hypot(i.x(), i.z());
                        boolean in = far > com.windykindy49.dreamrift.plane.PlaneField.UPPER + 100 && far < com.windykindy49.dreamrift.plane.PlaneField.UPPER + com.windykindy49.dreamrift.plane.PlaneField.SOURCE_RICH - 100
                            && i.kind() != com.windykindy49.dreamrift.plane.PlaneField.ODDITY && i.kind() != com.windykindy49.dreamrift.plane.PlaneField.RIDDLE && i.kind() != com.windykindy49.dreamrift.plane.PlaneField.MAZE;
                        if (!in) continue;
                        n[0]++;
                        n[1] += i.onirite() ? 1 : 0;
                        if (Math.abs(i.x() - 7500) <= 1300 && Math.abs(i.z()) <= 1300) { n[2]++; n[3] += i.onirite() ? 1 : 0; }
                    }
                }
            }
            System.err.println("onirite in the first band of the Source: all round " + n[1] + " of " + n[0] + ", in the square about 7500,0 " + n[3] + " of " + n[2]);
            return;
        } else if (a[2].equals("adrift")) {
            // how much of the stream within a[3] of the middle lies adrift, and how long it takes to tell
            int r = Integer.parseInt(a[3]), adrift = 0, joined = 0;
            final int aox = a.length > 4 ? Integer.parseInt(a[4]) : 0, aoz = a.length > 5 ? Integer.parseInt(a[5]) : 0;
            long t0 = System.currentTimeMillis();
            StringBuilder where = new StringBuilder();
            for (int z = aoz - r; z <= aoz + r; z += 3) {
                for (int x = aox - r; x <= aox + r; x += 3) {
                    if (!com.windykindy49.dreamrift.plane.PlaneField.stream(x, z)) continue;
                    if (com.windykindy49.dreamrift.plane.PlaneField.adrift(x, z)) {
                        adrift++;
                        if (where.length() < 200 && adrift % 12 == 1) where.append(' ').append(x).append(',').append(z);
                    } else {
                        joined++;
                    }
                }
            }
            long t1 = System.currentTimeMillis();
            net.minecraft.util.math.BlockPos way = com.windykindy49.dreamrift.plane.PlaneField.nearestWay(-251, -220, 512);
            System.err.println("stream spots adrift " + adrift + ", of the plane itself " + joined + ", told in " + (t1 - t0) + " ms; from -251,-220 the nearest way " + way + ";" + where);
            return;
        } else if (a[2].equals("isletscan")) {
            // whether anything of an islet hangs in the way of one who walks a stream: counted over the chunks within a[3] of the middle
            int r = Integer.parseInt(a[3]);
            int[] n = new int[4];
            StringBuilder where = new StringBuilder();
            for (int chz = -r >> 4; chz <= r >> 4; chz++) {
                for (int chx = -r >> 4; chx <= r >> 4; chx++) {
                    com.windykindy49.dreamrift.plane.Islets.fill((x, y, z, state) -> {
                        n[0]++;
                        if (com.windykindy49.dreamrift.plane.PlaneField.stream(x, z)) {
                            int level = com.windykindy49.dreamrift.plane.PlaneField.level(x, z);
                            n[1]++;
                            if (y >= level && y <= level + 3) {
                                n[2]++;
                                if (where.length() < 300) where.append(' ').append(x).append(',').append(y).append(',').append(z).append('@').append(level);
                            }
                        }
                    }, chx, chz);
                }
            }
            System.err.println("islet blocks " + n[0] + ", over or under a stream " + n[1] + ", in the stream or in the way of a walker on it " + n[2] + where);
            return;
        } else if (a[2].equals("ways")) {
            // how many waysides of each kind lie within a[3] of the middle, and whether anything of one stands low over a stream
            int r = Integer.parseInt(a[3]);
            int[] by = new int[com.windykindy49.dreamrift.plane.Waysides.KINDS], low = {0};
            for (com.windykindy49.dreamrift.plane.Waysides.Wayside w : com.windykindy49.dreamrift.plane.Waysides.waysides(-r, -r, r, r)) {
                by[w.kind()]++;
                com.windykindy49.dreamrift.plane.Waysides.drawn(w).each((p, state) -> low[0] += p.getY() <= 2 && com.windykindy49.dreamrift.plane.PlaneField.stream(w.x() + p.getX(), w.z() + p.getZ()) ? 1 : 0);
            }
            int cells = 0;
            for (int z = -r; z <= r; z++) for (int x = -r; x <= r; x++) cells += com.windykindy49.dreamrift.plane.PlaneField.stream(x, z) ? 1 : 0;
            System.err.println("waysides by kind " + java.util.Arrays.toString(by) + ", stream cells " + cells + ", blocks low over a stream " + low[0]);
            return;
        } else if (a[2].equals("way")) {
            int kind = Integer.parseInt(a[3]), nth = a.length > 4 ? Integer.parseInt(a[4]) : 0, seen = 0;
            com.windykindy49.dreamrift.plane.Waysides.Wayside found = null;
            for (com.windykindy49.dreamrift.plane.Waysides.Wayside w : com.windykindy49.dreamrift.plane.Waysides.waysides(-1500, -1500, 1500, 1500)) {
                if (w.kind() == kind && seen++ == nth) { found = w; break; }
            }
            cx = found.x(); cz = found.z(); reach = a.length > 5 ? Integer.parseInt(a[5]) : 9;
            name = "wayside " + found;
            System.err.println(name);
        } else if (a[2].equals("at")) {
            cx = Integer.parseInt(a[3]); cz = Integer.parseInt(a[4]); reach = Integer.parseInt(a[5]);
            name = "plane at " + cx + " " + cz;
        } else {
            int kind = Integer.parseInt(a[2]), nth = Integer.parseInt(a[3]), margin = a.length > 4 ? Integer.parseInt(a[4]) : 6;
            com.windykindy49.dreamrift.plane.PlaneField.Island found = null;
            int seen = 0;
            List<com.windykindy49.dreamrift.plane.PlaneField.Island> all = new ArrayList<>(com.windykindy49.dreamrift.plane.PlaneField.islands(-5000, -5000, 5000, 5000));
            all.sort(Comparator.comparingDouble(i -> (double) i.x() * i.x() + (double) i.z() * i.z()));
            int[] count = new int[16];
            for (com.windykindy49.dreamrift.plane.PlaneField.Island i : all) {
                count[i.kind()]++;
                if (i.kind() == kind && found == null && seen++ == nth) {
                    found = i;
                }
            }
            System.err.println("islands by kind " + Arrays.toString(count));
            if (System.getProperty("stats") != null) {
                int[][] room = new int[16][8];
                for (com.windykindy49.dreamrift.plane.PlaneField.Island i : all) {
                    if (com.windykindy49.dreamrift.plane.PlanePlaces.stands(i)) {
                        room[i.kind()][0]++;
                        for (int r = 3; r <= 6; r++) {
                            if (com.windykindy49.dreamrift.plane.PlaneChunkGenerator.roomy(i, r)) room[i.kind()][r - 2]++;
                        }
                    }
                }
                for (int k = 0; k < 11; k++) System.err.println("kind " + k + ": stands " + room[k][0] + ", roomy 3.." + "6 " + room[k][1] + " " + room[k][2] + " " + room[k][3] + " " + room[k][4]);
            }
            if (found == null) {
                System.err.println("no such island");
                return;
            }
            cx = found.x(); cz = found.z(); reach = found.radius() + margin;
            name = "island kind " + kind + " at " + cx + " " + cz + " r " + found.radius() + " zone " + found.zone() + " stands " + com.windykindy49.dreamrift.plane.PlanePlaces.stands(found);
            System.err.println(name);
        }
        Map<Long, BlockState> got = new LinkedHashMap<>();
        final int fx = cx, fz = cz, fr = reach;
        if (pre != null) {
            got.putAll(pre);
        }
        for (int chz = (cz - reach) >> 4; pre == null && chz <= (cz + reach) >> 4; chz++) {
            for (int chx = (cx - reach) >> 4; chx <= (cx + reach) >> 4; chx++) {
                final int ax = chx, az = chz;
                com.windykindy49.dreamrift.plane.PlaneChunkGenerator.fill(new com.windykindy49.dreamrift.plane.PlaneChunkGenerator.Canvas() {
                    public void lay(int x, int y, int z, BlockState state) {
                        if (x >> 4 == ax && z >> 4 == az && Math.abs(x - fx) <= fr && Math.abs(z - fz) <= fr) {
                            got.put(net.minecraft.util.math.BlockPos.asLong(x - fx, y, z - fz), state);
                        }
                    }
                    public boolean free(int x, int y, int z) {
                        return x >> 4 == ax && z >> 4 == az && !got.containsKey(net.minecraft.util.math.BlockPos.asLong(x - fx, y, z - fz));
                    }
                }, chx, chz);
            }
        }
        StringBuilder out = new StringBuilder("{\"name\":\"" + name + "\",\"blocks\":[");
        boolean first = true;
        for (Map.Entry<Long, BlockState> e : got.entrySet()) {
            BlockState s = e.getValue();
            if (s.isAir()) continue;
            net.minecraft.util.math.BlockPos p = net.minecraft.util.math.BlockPos.fromLong(e.getKey());
            if (!first) out.append(',');
            first = false;
            String id = net.minecraft.registry.Registries.BLOCK.getId(s.getBlock()).toString();
            StringBuilder props = new StringBuilder();
            for (Map.Entry<net.minecraft.state.property.Property<?>, Comparable<?>> pe : s.getEntries().entrySet()) {
                if (props.length() > 0) props.append(',');
                props.append(pe.getKey().getName()).append('=').append(pe.getValue() instanceof net.minecraft.util.StringIdentifiable si ? si.asString() : pe.getValue().toString());
            }
            out.append('[').append(p.getX()).append(',').append(p.getY()).append(',').append(p.getZ()).append(",\"").append(id).append(props.length() > 0 ? "[" + props + "]" : "").append("\"]");
        }
        out.append("]}");
        java.nio.file.Files.writeString(java.nio.file.Path.of(a[0]), out);
    }
}
