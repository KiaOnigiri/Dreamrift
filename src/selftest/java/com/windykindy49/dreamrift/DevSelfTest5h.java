package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.countItem;
import static com.windykindy49.dreamrift.DevSelfTest.d;

import com.windykindy49.dreamrift.block.MazeBlocks;
import com.windykindy49.dreamrift.block.PlaneThings;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.FirstDreamer;
import com.windykindy49.dreamrift.core.Rules;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.entity.FirstDreamerEntity;
import com.windykindy49.dreamrift.item.DreamFragmentItem;
import com.windykindy49.dreamrift.item.StoryPageItem;
import com.windykindy49.dreamrift.plane.FirstDream;
import com.windykindy49.dreamrift.plane.Hidden;
import com.windykindy49.dreamrift.plane.Maze;
import com.windykindy49.dreamrift.plane.Nights;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.plane.PlanePlaces;
import com.windykindy49.dreamrift.plane.Riddles;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

/**
 * The checks of another's memory (how its mazes lie, that at every turn there is a way to the middle and no one is walled in, that
 * its seams wait for whoever stands in them, what its knot gives), of the pages of the story about the plane, and of the last pier
 * and the island across from it.
 */
final class DevSelfTest5h {
    private static ServerPlayerEntity p, q;
    private static ServerWorld ow, plane, dreams;
    private static int Y, level, rankWas;
    private static Maze.Layout maze;
    private static Maze.Seam waiting;
    private static int waitOpen, waitShut;
    private static FirstDream.Spot spot;
    private static FirstDreamerEntity old;

    private DevSelfTest5h() {
    }

    private static void force(ServerWorld world, double x, double z, int r, boolean on) {
        int cx = MathHelper.floor(x) >> 4, cz = MathHelper.floor(z) >> 4;
        for (int dz = -r; dz <= r; dz++) {
            for (int dx = -r; dx <= r; dx++) {
                world.setChunkForced(cx + dx, cz + dz, on);
                if (on) {
                    world.getChunk(cx + dx, cz + dz);
                }
            }
        }
    }

    private static void stand(ServerPlayerEntity who, double x, double z) {
        who.teleport(plane, x, com.windykindy49.dreamrift.plane.PlaneField.level(net.minecraft.util.math.MathHelper.floor(x), net.minecraft.util.math.MathHelper.floor(z)) + 1.0, z, 0.0F, 0.0F);
        who.setOnGround(true);
    }

    /** Whether one can stand on this column of the plane, at the height everything there is walked at. */
    private static boolean standable(int x, int z) {
        BlockPos floor = new BlockPos(x, com.windykindy49.dreamrift.plane.PlaneField.level(x, z), z);
        return !plane.getBlockState(floor).getCollisionShape(plane, floor).isEmpty() && plane.getBlockState(floor.up()).getCollisionShape(plane, floor.up()).isEmpty()
            && plane.getBlockState(floor.up(2)).getCollisionShape(plane, floor.up(2)).isEmpty();
    }

    /** How many steps it is on foot from the nearest stream to each column about a spot; -1 where one cannot come. Index (z - z0) * side + (x - x0). */
    private static int[] walk(int x0, int z0, int side) {
        int[] far = new int[side * side];
        java.util.Arrays.fill(far, -1);
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        for (int gz = 0; gz < side; gz++) {
            for (int gx = 0; gx < side; gx++) {
                if (PlaneField.stream(x0 + gx, z0 + gz) && standable(x0 + gx, z0 + gz)) {
                    far[gz * side + gx] = 0;
                    queue.add(new int[]{gx, gz});
                }
            }
        }
        while (!queue.isEmpty()) {
            int[] c = queue.poll();
            for (int[] s : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                int gx = c[0] + s[0], gz = c[1] + s[1];
                if (gx >= 0 && gz >= 0 && gx < side && gz < side && far[gz * side + gx] < 0 && standable(x0 + gx, z0 + gz)) {
                    far[gz * side + gx] = far[c[1] * side + c[0]] + 1;
                    queue.add(new int[]{gx, gz});
                }
            }
        }
        return far;
    }

    /** By the plan of a maze alone: how many cells one can come to from the middle at a turn, and how many ways are free between cells that are not both of the middle. */
    private static int[] reach(Maze.Layout m, int phase) {
        boolean[] seen = new boolean[Maze.N * Maze.N];
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{4, 4});
        seen[4 * Maze.N + 4] = true;
        int cells = 0, ways = 0;
        while (!queue.isEmpty()) {
            int[] c = queue.poll();
            cells++;
            for (int[] s : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                int i = c[0] + s[0], j = c[1] + s[1];
                if (!m.has(i, j) || !m.open(c[0], c[1], s[0], s[1], phase)) {
                    continue;
                }
                if (!(Maze.Layout.heart(c[0], c[1]) && Maze.Layout.heart(i, j))) {
                    ways++;
                }
                if (!seen[j * Maze.N + i]) {
                    seen[j * Maze.N + i] = true;
                    queue.add(new int[]{i, j});
                }
            }
        }
        return new int[]{cells, ways / 2};
    }

    /** By the plan alone: the cells one passes from the first way in to the middle at a turn, written out. */
    private static String way(Maze.Layout m, int phase) {
        int[] from = m.entrances.get(0);
        int[] prev = new int[Maze.N * Maze.N];
        java.util.Arrays.fill(prev, -2);
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{from[0], from[1]});
        prev[from[1] * Maze.N + from[0]] = -1;
        while (!queue.isEmpty()) {
            int[] c = queue.poll();
            if (Maze.Layout.heart(c[0], c[1])) {
                StringBuilder out = new StringBuilder();
                for (int at = c[1] * Maze.N + c[0]; at >= 0; at = prev[at]) {
                    out.append(at).append(' ');
                }
                return out.toString();
            }
            for (int[] s : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                int i = c[0] + s[0], j = c[1] + s[1];
                if (m.has(i, j) && m.open(c[0], c[1], s[0], s[1], phase) && prev[j * Maze.N + i] == -2) {
                    prev[j * Maze.N + i] = c[1] * Maze.N + c[0];
                    queue.add(new int[]{i, j});
                }
            }
        }
        return "";
    }

    private static void read(int page) {
        ItemStack was = p.getMainHandStack().copy();
        p.setStackInHand(Hand.MAIN_HAND, StoryPageItem.of(page));
        ModItems.STORY_PAGE.use(p.getWorld(), p, Hand.MAIN_HAND);
        p.setStackInHand(Hand.MAIN_HAND, was);
    }

    private static int pagesHeld(int page) {
        int n = 0;
        for (int i = 0; i < p.getInventory().size(); i++) {
            ItemStack stack = p.getInventory().getStack(i);
            n += stack.isOf(ModItems.STORY_PAGE) && StoryPageItem.page(stack) == page ? 1 : 0;
        }
        return n;
    }

    static void script(MinecraftServer server) {
        final NbtList[] put = new NbtList[1];
        after(5, () -> {
            p = DevSelfTest.p;
            ow = DevSelfTest.ow;
            Y = DevSelfTest.Y;
            level = PlaneField.LEVEL;
            plane = Plane.world(server);
            dreams = DreamWorld.world(server);
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            p.removeStatusEffect(ModEffects.WEARINESS);
            p.clearStatusEffects();
            DevSelfTest.day();
            Rules.set(Rules.Mode.WAR);
            Nights.forced = 0;
            d().badDream = false;
            d().nightmare = "";
            d().memory = new NbtCompound();
            d().counters.keySet().removeIf(k -> List.of("mazes_solved", "ruins_walked", "first_spoken", "first_visits", "rooms_read").contains(k));
            d().known.removeIf(k -> k.startsWith("story") || k.startsWith("ruin_seen.") || k.startsWith("maze.") || k.startsWith("read.") || k.equals("first_dream_given"));
            for (String e : List.of("alien_memory", "last_pier", "first_island", "story")) {
                d().known.remove("entry." + e);
            }
            put[0] = p.getInventory().writeNbt(new NbtList());
            p.getInventory().clear();
            q = DevSelfTest.fake(server, "Unread");
            // the pier and the island lie in the Source, and its veil lets no one through but a Weaver: both are Weavers here, so that it is the story that is being tried and not the veil
            rankWas = d().rank;
            d().rank = Dreamer.RANK_WEAVER;
            DreamerState.of(q).rank = Dreamer.RANK_WEAVER;
            DreamerState.of(q).awakened = true;
            DreamerState.of(q).memory = new NbtCompound();
            DreamerState.of(q).known.removeIf(k -> k.startsWith("story"));
            q.teleport(ow, DevSelfTest.home.getX() + 2.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);

            // ---- what is written down
            List<String> pages = new ArrayList<>();
            for (int n = 1; n <= StoryPageItem.PAGES; n++) {
                pages.add("page_" + n);
            }
            check("the book has pages for another's memory, for each page of the old story, for the last pier and for the island", Sonnik.ENTRIES.containsAll(pages)
                && Sonnik.ENTRIES.containsAll(List.of("alien_memory", "last_pier", "first_island", "story")) && Sonnik.STORY.containsAll(pages));
            check("the seams and the knot of a maze and the stand of the pier cannot be dug out; the first dream can be taken up again", ModBlocks.MEMORY_SEAM.getHardness() < 0.0F
                && ModBlocks.MEMORY_HEART.getHardness() < 0.0F && ModBlocks.FIRST_LECTERN.getHardness() < 0.0F && ModBlocks.FIRST_DREAM.getHardness() > 0.0F);
            check("what the knot of a maze holds is written down", server.getLootManager().getLootTable(Maze.LOOT) != LootTable.EMPTY);
            // a loose page of the dream book never holds a page of the story
            Dreamer dq = DreamerState.of(q);
            Set<String> before = new HashSet<>(dq.known);
            for (String e : Sonnik.ENTRIES) {
                if (!Sonnik.STORY.contains(e)) {
                    dq.known.add("entry." + e);
                }
            }
            String loose = Sonnik.learnRandom(q);
            dq.known.clear();
            dq.known.addAll(before);
            check("a loose page of the dream book never holds the story: with all else known, there is nothing more for it to teach", loose == null);

            // ---- how the mazes lie
            int low = 0;
            for (PlaneField.Island i : PlaneField.islands(-2000, -2000, 2000, 2000)) {
                low += i.kind() == PlaneField.MAZE ? 1 : 0;
            }
            List<Maze.Layout> standing = new ArrayList<>();
            int mazes = 0, ruins = 0;
            for (int[] at : new int[][]{{3900, 0}, {-3900, 0}, {0, 3900}, {0, -3900}, {4400, 4400}}) {
                for (PlaneField.Island i : PlaneField.islands(at[0] - 800, at[1] - 800, at[0] + 800, at[1] + 800)) {
                    ruins += i.kind() == PlaneField.RUIN ? 1 : 0;
                    if (i.kind() == PlaneField.MAZE) {
                        mazes++;
                        Maze.Layout m = Maze.of(i);
                        if (m != null) {
                            standing.add(m);
                        }
                    }
                }
            }
            Dreamrift.LOG.info("SELFTEST note: in the upper reaches looked at, mazes " + mazes + ", of them with room for the maze " + standing.size() + ", ruins " + ruins);
            check("another's memory lies only in the upper reaches and beyond, and most such islands have room for their maze", low == 0 && mazes >= 6 && standing.size() * 2 >= mazes);
            if (standing.isEmpty()) {
                return;
            }
            boolean reachAll = true, trees = true, doors = true, shifting = true, ore = true, same = true;
            int seams = 0, cells = 0, changing = 0;
            for (Maze.Layout m : standing) {
                same &= Maze.of(m.island) == m;
                doors &= !m.entrances.isEmpty() && m.entrances.size() <= 2;
                ore &= m.ores.size() == 3;
                seams += m.seams.size();
                cells += m.cells;
                for (int phase = 0; phase < Maze.PHASES; phase++) {
                    int[] r = reach(m, phase);
                    reachAll &= r[0] == m.cells;
                    // a tree: one way fewer than there are places, the middle counted as one place
                    trees &= r[1] == m.cells - 9;
                }
                for (Maze.Seam s : m.seams) {
                    shifting &= s.mask() != 0 && s.mask() != 15;
                }
                Set<String> ways = new HashSet<>();
                for (int phase = 0; phase < Maze.PHASES; phase++) {
                    String w = way(m, phase);
                    reachAll &= !w.isEmpty();
                    ways.add(w);
                }
                changing += ways.size() > 1 ? 1 : 0;
            }
            Dreamrift.LOG.info("SELFTEST note: mazes " + standing.size() + ", cells on average " + cells / standing.size() + ", seams on average " + seams / standing.size()
                + ", mazes whose way to the middle changes with the turn " + changing);
            check("at every turn of every maze every cell can be come to from the middle, and there is just one way between any two places", reachAll && trees);
            check("every maze has a way in, three lodes of onirite, and seams that are open at some turns and shut at others", doors && ore && shifting && seams / standing.size() >= 12 && same);
            check("in most mazes the way from the door to the middle is not the same at every turn", changing * 3 >= standing.size() * 2);
            standing.sort(java.util.Comparator.comparingDouble(m -> Math.hypot(m.island.x(), m.island.z())));
            maze = standing.get(0);

            // ---- the pages: which lie where
            Dreamer d = d();
            check("the first page of the ruins is the first, of the reading rooms the fifth, of the mazes the ninth", FirstDreamer.next(d, FirstDreamer.RUINS) == 1
                && FirstDreamer.next(d, FirstDreamer.ROOMS) == 5 && FirstDreamer.next(d, FirstDreamer.MAZES) == 9);
            PlaneField.Island[] fakeRuins = new PlaneField.Island[5];
            int[] got = new int[6];
            int scrapsBefore = DevSelfTest.countItem(ModItems.DREAM_FRAGMENT);
            for (int n = 0; n < 5; n++) {
                fakeRuins[n] = new PlaneField.Island(900000 + n * 100, 900000, 8, PlaneField.RUIN, 1, false, n);
                // (in the second and the fifth a scrap of a dream lies; in the others none)
                FirstDreamer.scrapLies = n == 1 || n == 4;
                got[n] = FirstDreamer.ruin(p, fakeRuins[n]);
            }
            FirstDreamer.scrapLies = true;
            got[5] = FirstDreamer.ruin(p, fakeRuins[0]);
            FirstDreamer.scrapLies = null;
            int scrapsFound = DevSelfTest.countItem(ModItems.DREAM_FRAGMENT) - scrapsBefore;
            check("where a scrap of a dream lies in a ruin, whoever walks in for the first time has it, and a ruin gives it once; it lies in three ruins of ten",
                scrapsFound == 2 && d.count("ruin_scraps") >= 2 && FirstDreamer.SCRAP_IN_TEN == 3);
            for (int i = p.getInventory().size() - 1, taken = 0; i >= 0 && taken < scrapsFound; i--) {
                if (p.getInventory().getStack(i).isOf(ModItems.DREAM_FRAGMENT)) {
                    taken += p.getInventory().getStack(i).getCount();
                    p.getInventory().setStack(i, ItemStack.EMPTY);
                }
            }
            check("a page lies in the first ruin one walks into and in every third after it, and a ruin gives nothing twice", got[0] == 1 && got[1] == 0 && got[2] == 0 && got[3] == 2 && got[4] == 0
                && got[5] == 0 && pagesHeld(1) == 1 && pagesHeld(2) == 1 && d.count("ruins_walked") == 5);
            // a reading room: the shelf gives the next of its four
            String learnt = PlanePlaces.read(p, new BlockPos(900000, com.windykindy49.dreamrift.plane.PlaneField.level(900000, 800000) + 1, 800000));
            check("a reading room gives a page of the story besides what it teaches", learnt != null && pagesHeld(5) == 1);
            // read what was found; a page that was handed over and lost is found again
            read(1);
            boolean first = FirstDreamer.has(d, 1) && Sonnik.knows(d, "page_1") && !Sonnik.knows(d, "page_2") && Sonnik.knows(d, "story");
            p.getInventory().clear();
            int third = FirstDreamer.find(p, FirstDreamer.RUINS), fourth = FirstDreamer.find(p, FirstDreamer.RUINS), again = FirstDreamer.find(p, FirstDreamer.RUINS);
            check("a page read is in the book; the ruins go on to the pages not yet handed over, and when all were handed over and one was lost, it is found again",
                first && third == 3 && fourth == 4 && again == 2);
            for (int n = 2; n <= 4; n++) {
                read(n);
            }
            check("with its four read, a kind of place has no more pages to give", FirstDreamer.next(d, FirstDreamer.RUINS) == 0 && FirstDreamer.find(p, FirstDreamer.RUINS) == 0);
            p.getInventory().clear();

            // ---- where the first dream lies
            spot = FirstDream.spot();
            check("the first dream has its place in the world, far up, and it is the same place every time it is asked for", spot != null && spot == FirstDream.spot()
                && Math.hypot(spot.island().getX(), spot.island().getZ()) >= FirstDream.FAR - 60 && PlaneField.zone(spot.island().getX(), spot.island().getZ()) == 3);
            if (spot == null) {
                return;
            }
            boolean pierDry = true, clear = true;
            Direction side = spot.out().rotateYClockwise();
            for (int back = 0; back < FirstDream.PIER; back++) {
                for (int across = -1; across <= 1; across++) {
                    BlockPos at = spot.pier().offset(spot.out(), -back).offset(side, across);
                    pierDry &= !PlaneField.stream(at.getX(), at.getZ());
                }
            }
            BlockPos foot = spot.pier().offset(spot.out(), -FirstDream.PIER);
            for (int dz = -FirstDream.RADIUS - 6; dz <= FirstDream.RADIUS + 6; dz++) {
                for (int dx = -FirstDream.RADIUS - 6; dx <= FirstDream.RADIUS + 6; dx++) {
                    clear &= !PlaneField.stream(spot.island().getX() + dx, spot.island().getZ() + dz);
                }
            }
            check("the last pier stands on the bank of a stream, and no stream comes near the island across from it, nor any other island",
                pierDry && PlaneField.stream(foot.getX(), foot.getZ()) && clear
                    && PlaneField.islands(spot.island().getX() - 30, spot.island().getZ() - 30, spot.island().getX() + 30, spot.island().getZ() + 30).isEmpty());
            Dreamrift.LOG.info("SELFTEST note: the first dream lies at " + spot.island().getX() + ", " + spot.island().getZ() + ", the pier at " + spot.pier().getX() + ", " + spot.pier().getZ()
                + ", the way over is " + spot.out() + "; the nearest maze looked at is at " + maze.island.x() + ", " + maze.island.z() + " with " + maze.cells + " cells and " + maze.seams.size() + " seams");
            p.teleport(ow, DevSelfTest.home.getX() + 0.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            SleepManager.fallAsleep(p, false);
        });
        after(10, () -> {
            if (maze == null || spot == null) {
                return;
            }
            // ---- the first dream, kept: it dreams only in its keeper's own dream, once a sleep
            int had = countItem(ModItems.DREAM);
            int one = FirstDream.dreamFor(p), two = FirstDream.dreamFor(p);
            check("set down in one's own dream, the first dream dreams five dreams for its keeper, once a sleep", one == 5 && two == 0 && countItem(ModItems.DREAM) == had + 5);
            BlockPos o = DreamWorld.origin(d().plot);
            p.teleport(dreams, o.getX() + 0.5 + DreamWorld.EDGE - 3.0, o.getY() + 2.0, o.getZ() + 0.5, 0.0F, 0.0F);
            p.getInventory().insertStack(new ItemStack(ModItems.DREAM, Plane.BREACH_DREAMS));
            Plane.breach(p);
        });
        after(130, () -> {
            if (maze == null || spot == null) {
                return;
            }
            check("the dreamer is out on the plane", SleepManager.isDreaming(p) && Plane.is(p.getWorld()));
            check("out on the plane the first dream does not dream", FirstDream.dreamFor(p) == 0);
            force(plane, maze.island.x(), maze.island.z(), 3, true);
            stand(p, maze.island.x() + 0.5, maze.island.z() + 2.5);
        });
        after(10, () -> {
            if (maze == null || spot == null) {
                return;
            }
            // ---- the maze as it stands
            int top = com.windykindy49.dreamrift.plane.PlaneField.level(maze.island) + 1, knot = 0, seamBlocks = 0, ores = 0;
            Set<Direction> quarters = new HashSet<>();
            BlockPos heart = maze.heart();
            for (int n = 0; n < 4; n++) {
                BlockState state = plane.getBlockState(heart.add(n & 1, 0, n >> 1));
                if (state.isOf(ModBlocks.MEMORY_HEART)) {
                    knot++;
                    quarters.add(state.get(MazeBlocks.FACING));
                }
            }
            for (Maze.Seam s : maze.seams) {
                for (int y = 0; y < Maze.HEIGHT; y++) {
                    seamBlocks += plane.getBlockState(new BlockPos(s.x0(), top + y, s.z0())).isOf(ModBlocks.MEMORY_SEAM) ? 1 : 0;
                    seamBlocks += plane.getBlockState(new BlockPos(s.x1(), top + y, s.z1())).isOf(ModBlocks.MEMORY_SEAM) ? 1 : 0;
                }
            }
            for (BlockPos at : maze.ores) {
                ores += plane.getBlockState(at).isOf(ModBlocks.ONIRITE_ORE) ? 1 : 0;
            }
            boolean walls = true;
            for (Hidden.Put put1 : maze.puts) {
                walls &= plane.getBlockState(new BlockPos(put1.x(), put1.y(), put1.z())).isOf(put1.state().getBlock());
            }
            if (!(knot == 4 && quarters.size() == 4 && seamBlocks == maze.seams.size() * 2 * Maze.HEIGHT && ores == 3 && walls && Maze.laid(plane, maze))) {
                StringBuilder amiss = new StringBuilder();
                int shown = 0;
                for (Hidden.Put put1 : maze.puts) {
                    BlockState there = plane.getBlockState(new BlockPos(put1.x(), put1.y(), put1.z()));
                    if (!there.isOf(put1.state().getBlock()) && shown++ < 8) {
                        amiss.append(' ').append(put1.x()).append(',').append(put1.y()).append(',').append(put1.z()).append(" wants ").append(put1.state().getBlock()).append(" has ").append(there.getBlock()).append(';');
                    }
                }
                for (BlockPos at : maze.ores) {
                    if (!plane.getBlockState(at).isOf(ModBlocks.ONIRITE_ORE)) {
                        amiss.append(" ore at ").append(at.toShortString()).append(" is ").append(plane.getBlockState(at).getBlock()).append(';');
                    }
                }
                Dreamrift.LOG.info("SELFTEST note: the maze at " + maze.island.x() + ", " + maze.island.z() + " (level " + (top - 1) + "): knot " + knot + ", quarters " + quarters.size() + ", seam blocks " + seamBlocks + " of "
                    + maze.seams.size() * 2 * Maze.HEIGHT + ", ores " + ores + " of " + maze.ores.size() + ", walls " + walls + " (" + shown + " amiss), laid " + Maze.laid(plane, maze) + ";" + amiss);
            }
            check("the maze stands as it is planned: the knot of four quarters in its middle, every seam, every wall, onirite in the floor", knot == 4 && quarters.size() == 4
                && seamBlocks == maze.seams.size() * 2 * Maze.HEIGHT && ores == 3 && walls && Maze.laid(plane, maze));
            // ---- on foot, at every turn: from the stream to the middle, and to every cell
            int pad = 14, side = Maze.N * Maze.PITCH + 1 + pad * 2, x0 = maze.ox - pad, z0 = maze.oz - pad;
            boolean toHeart = true, toAll = true;
            StringBuilder lengths = new StringBuilder();
            Set<Integer> differ = new HashSet<>();
            for (int phase = 0; phase < Maze.PHASES; phase++) {
                Maze.forced = phase;
                Maze.settle(plane, maze, phase);
                int[] far = walk(x0, z0, side);
                int toMiddle = far[(maze.island.z() - z0) * side + maze.island.x() + 1 - x0];
                toHeart &= toMiddle > 0;
                lengths.append(toMiddle).append(' ');
                differ.add(toMiddle);
                for (int j = 0; j < Maze.N; j++) {
                    for (int i = 0; i < Maze.N; i++) {
                        // the knot itself stands in the cell in the very middle
                        if (maze.has(i, j) && !(i == 4 && j == 4)) {
                            toAll &= far[(maze.oz + j * Maze.PITCH + 1 - z0) * side + maze.ox + i * Maze.PITCH + 1 - x0] >= 0;
                        }
                    }
                }
            }
            int[] last = walk(x0, z0, side);
            int pockets = 0;
            for (int gz = 0; gz < side; gz++) {
                for (int gx = 0; gx < side; gx++) {
                    pockets += last[gz * side + gx] < 0 && maze.island.covers(x0 + gx, z0 + gz) && standable(x0 + gx, z0 + gz) ? 1 : 0;
                }
            }
            Dreamrift.LOG.info("SELFTEST note: steps from the stream to the knot at each turn: " + lengths + "; places on the island one could stand on and cannot come to: " + pockets);
            check("on foot, at every turn of the maze, one can walk from the stream to the knot in its middle", toHeart);
            check("on foot, at every turn, every cell of the maze can be walked to: no one is ever walled in", toAll);
            // ---- a rift over a sleeper who lies under the maze hangs in a passage, not on a wall
            BlockPos post = new BlockPos(maze.ox, com.windykindy49.dreamrift.plane.PlaneField.level(maze.ox, maze.oz) + 1, maze.oz);
            for (int j = 0; j <= Maze.N && !maze.footprint(post.getX(), post.getZ()); j++) {
                for (int i = 0; i <= Maze.N && !maze.footprint(post.getX(), post.getZ()); i++) {
                    post = new BlockPos(maze.ox + i * Maze.PITCH, com.windykindy49.dreamrift.plane.PlaneField.level(maze.ox + i * Maze.PITCH, maze.oz + j * Maze.PITCH) + 1, maze.oz + j * Maze.PITCH);
                }
            }
            BlockPos passage = Maze.passage(plane, post.getX(), post.getZ());
            com.windykindy49.dreamrift.entity.RiftEntity rift = Plane.open(plane, java.util.UUID.randomUUID(), "under the maze", post.getX(), post.getZ());
            check("over a wall of the maze a rift hangs in the nearest passage instead, where one can stand", !plane.getBlockState(post).isAir() && passage != null
                && standable(passage.getX(), passage.getZ()) && rift != null && rift.getBlockPos().equals(passage) && Maze.passage(plane, maze.island.x() + 40, maze.island.z()) == null);
            if (rift != null) {
                rift.discard();
            }
            // ---- it cannot be taken apart; the onirite can be mined
            BlockPos wall = null;
            for (Hidden.Put put1 : maze.puts) {
                if (put1.y() == top + 1 && !put1.state().isOf(ModBlocks.MOON_GLASS) && !put1.state().isOf(ModBlocks.MEMORY_HEART)) {
                    wall = new BlockPos(put1.x(), put1.y(), put1.z());
                    break;
                }
            }
            p.getInventory().insertStack(new ItemStack(ModItems.DREAMSTONE_PICKAXE));
            boolean broke = wall != null && p.interactionManager.tryBreakBlock(wall);
            boolean floorBroke = p.interactionManager.tryBreakBlock(new BlockPos(maze.island.x() + 3, com.windykindy49.dreamrift.plane.PlaneField.level(maze.island.x() + 3, maze.island.z() + 3), maze.island.z() + 3));
            BlockPos lode = maze.ores.get(0);
            boolean mined = p.interactionManager.tryBreakBlock(lode);
            check("the walls and the floor of another's memory cannot be broken; the onirite in its floor can be mined", wall != null && !broke && !plane.getBlockState(wall).isAir() && !floorBroke
                && mined && plane.getBlockState(lode).isAir());
            // ---- a seam waits for whoever stands in it
            for (Maze.Seam s : maze.seams) {
                for (int a = 0; a < Maze.PHASES && waiting == null; a++) {
                    for (int b = 0; b < Maze.PHASES && waiting == null; b++) {
                        if (s.open(a) && !s.open(b)) {
                            waiting = s;
                            waitOpen = a;
                            waitShut = b;
                        }
                    }
                }
            }
            Maze.forced = waitOpen;
            Maze.settle(plane, maze, waitOpen);
            q.teleport(plane, waiting.x0() + 0.5, com.windykindy49.dreamrift.plane.PlaneField.level(net.minecraft.util.math.MathHelper.floor(waiting.x0() + 0.5), net.minecraft.util.math.MathHelper.floor(waiting.z0() + 0.5)) + 1.0, waiting.z0() + 0.5, 0.0F, 0.0F);
        });
        after(5, () -> {
            if (maze == null || spot == null) {
                return;
            }
            BlockPos in = new BlockPos(waiting.x0(), com.windykindy49.dreamrift.plane.PlaneField.level(waiting.x0(), waiting.z0()) + 1, waiting.z0());
            Maze.forced = waitShut;
            Maze.settle(plane, maze, waitShut);
            boolean held = plane.getBlockState(in).get(MazeBlocks.OPEN) && plane.getBlockState(in.up(3)).get(MazeBlocks.OPEN);
            q.teleport(plane, maze.island.x() + 0.5, com.windykindy49.dreamrift.plane.PlaneField.level(net.minecraft.util.math.MathHelper.floor(maze.island.x() + 0.5), net.minecraft.util.math.MathHelper.floor(maze.island.z() + 3.5)) + 1.0, maze.island.z() + 3.5, 0.0F, 0.0F);
            int changed = Maze.settle(plane, maze, waitShut);
            check("a seam someone stands in does not draw tight on them; when they have stepped out, it does", held && changed == 1 && !plane.getBlockState(in).get(MazeBlocks.OPEN)
                && !plane.getBlockState(new BlockPos(waiting.x1(), com.windykindy49.dreamrift.plane.PlaneField.level(waiting.x1(), waiting.z1()) + 4, waiting.z1())).get(MazeBlocks.OPEN)
                && !plane.getBlockState(in).getCollisionShape(plane, in).isEmpty());
            Maze.forced = -1;
            // ---- the knot
            p.getInventory().clear();
            Maze.rareScrap = true;
            boolean gave = Maze.heart(p, maze.heart());
            Maze.rareScrap = null;
            boolean rare = false, onirite = false, dreamsOut = false;
            for (ItemEntity e : plane.getEntitiesByClass(ItemEntity.class, new Box(maze.heart()).expand(4.0), e -> true)) {
                ItemStack stack = e.getStack();
                rare |= stack.isOf(ModItems.DREAM_FRAGMENT) && Riddles.rare(net.minecraft.registry.Registries.ENTITY_TYPE.get(new net.minecraft.util.Identifier(DreamFragmentItem.mob(stack))));
                onirite |= stack.isOf(ModItems.RAW_ONIRITE) && stack.getCount() == 1;
                dreamsOut |= stack.isOf(ModItems.DREAM) && stack.getCount() >= 8;
                e.discard();
            }
            boolean once = !Maze.heart(p, maze.heart());
            check("the knot gives what the memory holds: dreams, one crystal of onirite, a scrap of a rare dream when it has one, and the ninth page of the story; and it gives once", gave && rare && onirite && dreamsOut
                && pagesHeld(9) == 1 && once && pagesHeld(10) == 0 && d().count("mazes_solved") == 1 && Sonnik.knows(d(), "alien_memory"));
            force(plane, maze.island.x(), maze.island.z(), 3, false);

            // ---- the story comes whole
            for (int n = 5; n <= 11; n++) {
                read(n);
            }
            boolean notYet = !FirstDreamer.whole(d()) && !Sonnik.knows(d(), "last_pier");
            force(plane, spot.island().getX(), spot.island().getZ(), 3, true);
            force(plane, spot.pier().getX(), spot.pier().getZ(), 1, true);
            stand(p, spot.pier().getX() + 0.5, spot.pier().getZ() + 0.5);
            stand(q, spot.pier().getX() + 0.5, spot.pier().getZ() + 0.5);
            check("eleven pages are not the story", notYet);
        });
        after(10, () -> {
            if (maze == null || spot == null) {
                return;
            }
            // ---- the last pier and the island, as they stand
            int top = level + 1;
            boolean stood = true;
            // what is laid later lies over what was laid before it
            java.util.Map<BlockPos, BlockState> planned = new java.util.HashMap<>();
            for (Hidden.Put put1 : FirstDream.puts()) {
                planned.put(new BlockPos(put1.x(), put1.y(), put1.z()), put1.state());
            }
            for (java.util.Map.Entry<BlockPos, BlockState> e : planned.entrySet()) {
                stood &= plane.getBlockState(e.getKey()).isOf(e.getValue().getBlock());
            }
            check("the pier and the island stand as they are planned: the reading stand, the stone bed, the headboard, the tree", stood && FirstDream.puts().size() > 300
                && plane.getBlockState(spot.stand()).isOf(ModBlocks.FIRST_LECTERN) && plane.getBlockState(spot.island().up()).isOf(ModBlocks.STONE_BED)
                && plane.getBlockState(spot.tree()).isOf(ModBlocks.SLEEP_LOG));
            int side = 60, x0 = spot.pier().getX() - 30, z0 = spot.pier().getZ() - 30;
            int[] far = walk(x0, z0, side);
            boolean pierWalked = far[30 * side + 30] > 0;
            BlockPos shore = spot.pier().offset(spot.out(), FirstDream.GAP + 2);
            boolean cut = far[(shore.getZ() - z0) * side + shore.getX() - x0] < 0;
            check("one walks onto the pier from the stream, and from the pier there is no way on", pierWalked && cut);
            // eleven pages: the stand weaves nothing
            int none = FirstDream.read(p, spot.stand());
            boolean bare = plane.getBlockState(spot.pier().offset(spot.out(), 1)).isAir();
            // the twelfth
            read(12);
            NbtList posts = PlaneThings.Waypost.known(d());
            boolean pinned = false;
            for (NbtElement e : posts) {
                pinned |= ((NbtCompound)e).getString("name").equals(PlaneThings.Waypost.PINNED) && ((NbtCompound)e).getLong("pos") == spot.pier().up().asLong();
            }
            check("with the twelfth page read the story is whole: it is in the book, and the last pier is on the compass", FirstDreamer.whole(d()) && Sonnik.knows(d(), "last_pier")
                && Sonnik.knows(d(), "page_12") && pinned);
            for (int n = 0; n < PlaneThings.Waypost.CHARTED + 6; n++) {
                PlanePlaces.pin(d(), new BlockPos(n * 50, top, 777), "lake");
            }
            boolean kept = false;
            int charted = 0;
            for (NbtElement e : PlaneThings.Waypost.known(d())) {
                kept |= ((NbtCompound)e).getString("name").equals(PlaneThings.Waypost.PINNED);
                charted += ((NbtCompound)e).getString("name").equals("@lake") ? 1 : 0;
            }
            check("however many places a compass comes to hold, it does not let go of the last pier", kept && charted == PlaneThings.Waypost.CHARTED);
            int laid = FirstDream.read(p, spot.stand()), more = FirstDream.read(p, spot.stand());
            far = walk(x0, z0, side);
            BlockPos landing = spot.island().offset(spot.out(), -(FirstDream.RADIUS - 2));
            boolean over = far[(landing.getZ() - z0) * side + landing.getX() - x0] > 0;
            Dreamrift.LOG.info("SELFTEST note: bridge blocks woven " + laid + ", steps from the stream to the island " + far[(landing.getZ() - z0) * side + landing.getX() - x0]);
            check("the stand weaves nothing for one who has not read it all; for one who has, a bridge two blocks wide to the island, and one can walk over it", none == 0 && bare
                && laid >= FirstDream.GAP * 2 - 4 && more == 0 && over && plane.getBlockState(spot.pier().offset(spot.out(), 1)).isOf(ModBlocks.MOON_BRIDGE));
            // both step onto the island: the one who has read it, and the one who has not
            stand(p, spot.island().getX() + 0.5 - spot.out().getOffsetX() * 3.0, spot.island().getZ() + 0.5 - spot.out().getOffsetZ() * 3.0);
            stand(q, spot.island().getX() + 0.5 - spot.out().getOffsetX() * 4.0, spot.island().getZ() + 0.5 - spot.out().getOffsetZ() * 4.0);
        });
        after(50, () -> {
            if (maze == null || spot == null) {
                return;
            }
            boolean stays = spot.near(p.getX(), p.getZ(), FirstDream.RADIUS);
            boolean turned = !spot.near(q.getX(), q.getZ(), FirstDream.VEIL) && q.getBlockPos().getSquaredDistance(spot.pier().up()) <= 4.0;
            check("the island keeps the one who has read the story and turns the one who has not back to the pier", stays && turned);
            List<FirstDreamerEntity> there = plane.getEntitiesByClass(FirstDreamerEntity.class, new Box(spot.island()).expand(12.0), e -> e.isAlive());
            old = FirstDream.dreamer(plane, spot);
            check("the First Dreamer sits under his tree, and there is one of him", there.size() == 1 && old == there.get(0) && old.squaredDistanceTo(spot.seat()) < 0.01
                && !old.damage(plane.getDamageSources().playerAttack(p), 50.0F) && old.isAlive());
            if (old == null) {
                return;
            }
            p.getInventory().clear();
            boolean spoke = FirstDream.touch(p, old);
            int afterFirst = countItem(ModItems.FIRST_DREAM);
            FirstDream.touch(p, old);
            check("spoken to, he gives away the first dream, once; coming to him is counted by the night", spoke && afterFirst == 1 && countItem(ModItems.FIRST_DREAM) == 1
                && d().count("first_visits") == 1 && d().count("first_spoken") == 2 && Sonnik.knows(d(), "first_island"));
            boolean firm = !p.interactionManager.tryBreakBlock(spot.island().up()) && !p.interactionManager.tryBreakBlock(spot.pier()) && plane.getBlockState(spot.island().up()).isOf(ModBlocks.STONE_BED);
            check("neither the island nor the pier can be taken apart", firm);
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        });
        after(10, () -> {
            // tidying up
            Maze.forced = -1;
            if (spot != null) {
                force(plane, spot.island().getX(), spot.island().getZ(), 3, false);
                force(plane, spot.pier().getX(), spot.pier().getZ(), 1, false);
            }
            q.networkHandler.onDisconnected(Text.literal("done"));
            d().rank = rankWas;
            p.getInventory().clear();
            p.getInventory().readNbt(put[0]);
            p.clearStatusEffects();
            p.setHealth(20.0F);
            d().memory = new NbtCompound();
            d().badDream = false;
            d().earned.clear();
            p.teleport(ow, DevSelfTest.home.getX() + 0.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            DevSelfTest.day();
        });
    }
}
