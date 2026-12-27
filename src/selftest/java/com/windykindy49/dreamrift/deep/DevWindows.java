package com.windykindy49.dreamrift.deep;

import static com.windykindy49.dreamrift.DevDeepDoor.check;
import static com.windykindy49.dreamrift.DevDeepDoor.note;

import com.windykindy49.dreamrift.deep.block.DeepBlocks;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.chunk.WorldChunk;

/** What there is about the windows of the houses: on paper in many oceans, and laid afterwards in one that was there before. Never shipped. */
final class DevWindows {
    private static final Set<String> HOUSES = Set.of("pier", "house", "station", "office", "halt");

    private DevWindows() {
    }

    private static Map<BlockPos, BlockState> laid(Ocean o, DeepBuild.Piece piece, boolean bare) {
        Map<BlockPos, BlockState> all = new HashMap<>();
        piece.how().lay(new DeepBuild.Pen(new DeepBuild.Canvas() {
            @Override
            public void lay(int x, int y, int z, BlockState state) {
                all.put(new BlockPos(x, y, z), state);
            }

            @Override
            public BlockEntity entity(int x, int y, int z) {
                return null;
            }

            @Override
            public BlockState look(int x, int y, int z) {
                return all.getOrDefault(new BlockPos(x, y, z), DeepBuild.WATER);
            }
        }, o.x(), o.z(), bare));
        return all;
    }

    private static boolean whole(BlockState s) {
        return !s.hasBlockEntity() && s.isOpaque() && s.getCollisionShape(net.minecraft.world.EmptyBlockView.INSTANCE, BlockPos.ORIGIN) == VoxelShapes.fullCube();
    }

    private static boolean pane(BlockState s) {
        return s.isOf(DeepThings.WINDOW) || s.isOf(Blocks.GRAY_STAINED_GLASS);
    }

    /** In many oceans: nothing is in a way, nothing that was there is gone, everything holds on to something, and no two houses have it alike. */
    static void onPaper() {
        java.util.Random random = new java.util.Random(20261227L);
        Map<String, Integer> wrong = new TreeMap<>(), used = new TreeMap<>();
        Set<String> kinds = new java.util.HashSet<>();
        Map<String, Integer> plain = new TreeMap<>();
        int houses = 0, windows = 0, more = 0, street = 0;
        for (int k = 0; k < 24; k++) {
            Ocean o = Ocean.bare(700, random.nextLong(), List.of());
            for (DeepBuild.Piece piece : o.pieces()) {
                if (!HOUSES.contains(piece.name())) {
                    continue;
                }
                Map<BlockPos, BlockState> was = laid(o, piece, true), now = laid(o, piece, false);
                Map<String, Integer> of = new TreeMap<>();
                for (Map.Entry<BlockPos, BlockState> e : now.entrySet()) {
                    BlockPos at = e.getKey();
                    BlockState a = was.getOrDefault(at, DeepBuild.WATER), b = e.getValue();
                    if (a == b) {
                        continue;
                    }
                    String name = Registries.BLOCK.getId(b.getBlock()).getPath();
                    used.merge(name, 1, Integer::sum);
                    of.merge(name, 1, Integer::sum);
                    if (!(a == DeepBuild.WATER || pane(a) && (a.getBlock() == b.getBlock() || piece.name().equals("station") && b.isOf(Blocks.BRICKS)) || a.isOf(Blocks.DARK_OAK_TRAPDOOR) || whole(a) && whole(b))) {
                        wrong.merge(piece.name() + ": instead of " + a + " there is " + b, 1, Integer::sum);
                    }
                    if (a == DeepBuild.WATER) {
                        more++;
                        // it holds on to a wall, to a window, or stands or hangs on something that does
                        boolean holds = false;
                        for (Direction d : Direction.values()) {
                            BlockState n = now.getOrDefault(at.offset(d), DeepBuild.WATER);
                            holds |= !n.isAir() && (d.getAxis() != Direction.Axis.Y || !(b.getBlock() instanceof TrapdoorBlock));
                        }
                        if (!holds) {
                            wrong.merge(piece.name() + ": " + name + " holds on to nothing", 1, Integer::sum);
                        }
                    }
                }
                for (Map.Entry<BlockPos, BlockState> e : now.entrySet()) {
                    BlockState s = e.getValue();
                    if (s.getBlock() instanceof DoorBlock && s.get(DoorBlock.HALF) == DoubleBlockHalf.LOWER) {
                        for (Direction d : new Direction[]{s.get(DoorBlock.FACING), s.get(DoorBlock.FACING).getOpposite()}) {
                            for (int far = 1; far <= 2; far++) {
                                for (int up = 0; up < 2; up++) {
                                    BlockPos b = e.getKey().offset(d, far).up(up);
                                    if (now.getOrDefault(b, DeepBuild.WATER) != was.getOrDefault(b, DeepBuild.WATER)) {
                                        wrong.merge(piece.name() + ": " + now.get(b) + " is before the door", 1, Integer::sum);
                                    }
                                }
                            }
                        }
                    }
                }
                for (Map.Entry<BlockPos, BlockState> e : was.entrySet()) {
                    BlockState n = now.get(e.getKey());
                    if (n == null || e.getValue().hasBlockEntity() && n != e.getValue() || e.getValue().getLuminance() > n.getLuminance() && !piece.name().equals("station")) {
                        wrong.merge(piece.name() + ": " + e.getValue() + " is gone", 1, Integer::sum);
                    }
                }
                // whoever looks at a window sees something about it: panes that touch are one window
                Set<BlockPos> panes = new java.util.HashSet<>();
                was.forEach((b, s) -> {
                    if (pane(s)) {
                        panes.add(b);
                    }
                });
                while (!panes.isEmpty()) {
                    java.util.ArrayDeque<BlockPos> next = new java.util.ArrayDeque<>(List.of(panes.iterator().next()));
                    panes.remove(next.peek());
                    boolean about = false;
                    while (!next.isEmpty()) {
                        BlockPos b = next.poll();
                        windows++;
                        for (Direction d : Direction.values()) {
                            if (panes.remove(b.offset(d))) {
                                next.add(b.offset(d));
                            }
                        }
                        for (BlockPos q : BlockPos.iterate(b.add(-1, -1, -1), b.add(1, 1, 1))) {
                            about |= now.getOrDefault(q, DeepBuild.WATER) != was.getOrDefault(q, DeepBuild.WATER);
                        }
                    }
                    if (!about) {
                        plain.merge(piece.name(), 1, Integer::sum);
                    }
                }
                houses++;
                if (piece.name().equals("house")) {
                    street++;
                    kinds.add(of.toString());
                }
            }
        }
        int w = windows, m = more, k = kinds.size(), of = street;
        note("windows on paper: " + houses + " houses, " + w + " panes, windows with nothing about them " + plain + ", " + m + " blocks more, " + k + " of the " + of + " of the Street unlike any other; laid " + used);
        if (!wrong.isEmpty()) {
            note("wrong about the windows: " + wrong);
        }
        check("whatever is about the windows is in nobody's way, holds on to something, and puts out no light", wrong::isEmpty);
        check("there is something about every window", () -> w > 2000 && plain.isEmpty());
        check("hardly two houses of the Street have it alike", () -> k > of * 9 / 10);
        check("and it is a little, not a gingerbread house: under three blocks for a pane", () -> m < w * 3);
    }

    /** In an ocean that was laid when there was nothing yet about its windows: it is put there once, and only where nobody has changed anything. */
    static void afterwards(ServerWorld deep, Ocean ocean) {
        DeepBuild.Piece house = ocean.pieces().stream().filter(q -> q.name().equals("house")).findFirst().orElseThrow();
        WorldChunk chunk = deep.getChunk(ocean.x() + (house.x0() + house.x1()) / 2 >> 4, ocean.z() + (house.z0() + house.z1()) / 2 >> 4);
        int x0 = chunk.getPos().getStartX(), z0 = chunk.getPos().getStartZ();
        Map<BlockPos, BlockState> was = DeepChunkGenerator.laid(ocean, x0, z0, true), now = DeepChunkGenerator.laid(ocean, x0, z0, false);
        List<BlockPos> new_ = now.keySet().stream().filter(b -> now.get(b) != was.getOrDefault(b, DeepBuild.WATER)).sorted().toList();
        boolean dressed = ocean.dressed;
        Set<Long> in = Set.copyOf(ocean.dressedIn);
        int fresh = 0;
        for (BlockPos b : new_) {
            fresh += deep.getBlockState(b) == now.get(b) ? 1 : 0;
            deep.setBlockState(b, was.getOrDefault(b, DeepBuild.WATER), 18);
        }
        int laidNew = fresh;
        // somebody has built something where a sill would be, and has broken a window
        BlockPos built = new_.stream().filter(b -> !was.containsKey(b) || was.get(b).isAir()).findFirst().orElseThrow(), broken = new_.stream().filter(b -> was.containsKey(b) && was.get(b).isOf(DeepThings.WINDOW)).findFirst().orElse(null);
        deep.setBlockState(built, Blocks.GOLD_BLOCK.getDefaultState(), 18);
        if (broken != null) {
            deep.setBlockState(broken, Blocks.AIR.getDefaultState(), 18);
        }
        ocean.dressed = false;
        ocean.dressedIn.remove(chunk.getPos().toLong());
        long t = System.nanoTime();
        DeepChunkGenerator.dress(deep, chunk);
        double ms = (System.nanoTime() - t) / 1.0e6;
        int got = 0;
        for (BlockPos b : new_) {
            got += deep.getBlockState(b) == now.get(b) ? 1 : 0;
        }
        int has = got, wants = new_.size() - (broken == null ? 1 : 2);
        note("about the windows in one chunk of an older ocean: " + has + " of " + wants + " (" + laidNew + " of " + new_.size() + " were there already), in " + String.format(java.util.Locale.ROOT, "%.1f", ms) + " ms");
        check("a house of the Street is laid with something about its windows", () -> new_.size() > 12 && laidNew > new_.size() * 9 / 10);
        check("in an older ocean it is put there afterwards", () -> has == wants);
        check("but nothing is touched that somebody has changed", () -> deep.getBlockState(built).isOf(Blocks.GOLD_BLOCK) && (broken == null || deep.getBlockState(broken).isAir()));
        // whoever takes a sill away does not find it there again
        BlockPos gone = new_.stream().filter(b -> !b.equals(built) && was.getOrDefault(b, DeepBuild.WATER).isAir()).findFirst().orElseThrow();
        deep.setBlockState(gone, Blocks.AIR.getDefaultState(), 18);
        DeepChunkGenerator.dress(deep, chunk);
        check("and once is enough: what is taken away then stays away", () -> deep.getBlockState(gone).isAir() && ocean.dressedIn.contains(chunk.getPos().toLong()));
        deep.setBlockState(gone, now.get(gone), 18);
        deep.setBlockState(built, now.get(built), 18);
        if (broken != null) {
            deep.setBlockState(broken, now.get(broken), 18);
        }
        ocean.dressed = dressed;
        ocean.dressedIn.clear();
        ocean.dressedIn.addAll(in);
        // (a coral looks about for water when something near it changes, and there is none here)
        note("corals about the windows there: " + new_.stream().filter(b -> now.get(b).getBlock() instanceof net.minecraft.block.DeadCoralFanBlock).count() + ", curtains " + new_.stream().filter(b -> now.get(b).isOf(DeepThings.WINDOW) && now.get(b).get(DeepBlocks.Window.CLOTH) > 0).count());
    }
}
