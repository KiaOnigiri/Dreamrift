package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.Snapshot;
import com.windykindy49.dreamrift.core.Visits;
import com.windykindy49.dreamrift.hotel.block.Fittings;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.EmptyBlockView;

/**
 * What somebody's home looks like: of what its walls, its floor and its ceiling are, and which things stand in it. The last floor of the house has no wallpaper of its own any more: from number to
 * number there is more of this in its place.
 */
public final class HomeLook {
    /** Things nobody would look for in a hotel, for whoever has none of them at home. */
    private static final Block[] USUAL = {Blocks.CRAFTING_TABLE, Blocks.FURNACE, Blocks.CHEST, Blocks.BOOKSHELF, Blocks.CAULDRON};
    private static final Set<Block> KNOWN = Set.of(Blocks.CRAFTING_TABLE, Blocks.FURNACE, Blocks.SMOKER, Blocks.BLAST_FURNACE, Blocks.CHEST, Blocks.TRAPPED_CHEST, Blocks.BARREL, Blocks.BOOKSHELF, Blocks.CHISELED_BOOKSHELF, Blocks.LOOM,
        Blocks.CARTOGRAPHY_TABLE, Blocks.FLETCHING_TABLE, Blocks.SMITHING_TABLE, Blocks.STONECUTTER, Blocks.GRINDSTONE, Blocks.ANVIL, Blocks.CHIPPED_ANVIL, Blocks.LECTERN, Blocks.BREWING_STAND, Blocks.ENCHANTING_TABLE, Blocks.CAULDRON, Blocks.JUKEBOX,
        Blocks.NOTE_BLOCK, Blocks.COMPOSTER, Blocks.BEEHIVE, Blocks.ENDER_CHEST, Blocks.BELL, Blocks.PUMPKIN, Blocks.CARVED_PUMPKIN, Blocks.JACK_O_LANTERN, Blocks.HAY_BLOCK, Blocks.TARGET, Blocks.FLOWER_POT);
    public final BlockState wall, low, floor, ceiling;
    public final List<BlockState> things = new ArrayList<>();

    private HomeLook(BlockState wall, BlockState low, BlockState floor, BlockState ceiling) {
        this.wall = wall;
        this.low = low;
        this.floor = floor;
        this.ceiling = ceiling;
    }

    private static boolean cube(BlockState st) {
        return st != null && st.isOpaqueFullCube(EmptyBlockView.INSTANCE, BlockPos.ORIGIN) && !st.hasBlockEntity();
    }

    /** Reads it out of what the mod remembers of this dreamer's bedroom. */
    public static HomeLook of(Dreamer d) {
        Map<BlockPos, BlockState> all = new HashMap<>();
        if (d.bedroom != null) {
            Snapshot.each(d.bedroom, (dx, dy, dz, st) -> all.put(new BlockPos(dx, dy, dz), st));
        }
        Map<BlockState, Integer> walls = new HashMap<>(), floors = new HashMap<>(), ceilings = new HashMap<>();
        all.forEach((p, st) -> {
            if (!cube(st)) {
                return;
            }
            if (p.getY() <= 0 && !cube(all.get(p.up()))) {
                floors.merge(st, 1, Integer::sum);
            }
            if (p.getY() >= 2 && !cube(all.get(p.down()))) {
                ceilings.merge(st, 1, Integer::sum);
            }
            if (p.getY() >= 0 && p.getY() <= 4 && !KNOWN.contains(st.getBlock())) {
                for (Direction f : Direction.Type.HORIZONTAL) {
                    // (what lies on the edge of what is remembered has nothing beside it that is known)
                    BlockPos q = p.offset(f);
                    if (Math.abs(q.getX()) <= 5 && Math.abs(q.getZ()) <= 5 && !cube(all.get(q))) {
                        walls.merge(st, 1, Integer::sum);
                        break;
                    }
                }
            }
        });
        BlockState wall = most(walls, null, Blocks.OAK_PLANKS.getDefaultState());
        HomeLook out = new HomeLook(wall, most(walls, wall, wall), most(floors, null, Blocks.SPRUCE_PLANKS.getDefaultState()), most(ceilings, null, wall));
        things(all.values(), out.things);
        for (Visits.Place p : Visits.top(d, 3)) {
            if (p.snapshot != null) {
                List<BlockState> more = new ArrayList<>();
                Snapshot.each(p.snapshot, (dx, dy, dz, st) -> more.add(st));
                things(more, out.things);
            }
        }
        for (Block b : USUAL) {
            if (out.things.size() < 5 && out.things.stream().noneMatch(st -> st.isOf(b))) {
                out.things.add(b.getDefaultState());
            }
        }
        return out;
    }

    private static void things(Iterable<BlockState> from, List<BlockState> to) {
        for (BlockState st : from) {
            if (KNOWN.contains(st.getBlock()) && to.stream().noneMatch(o -> o.isOf(st.getBlock()))) {
                to.add(st.getBlock().getDefaultState());
            }
        }
    }

    private static BlockState most(Map<BlockState, Integer> n, BlockState but, BlockState otherwise) {
        BlockState best = null;
        for (Map.Entry<BlockState, Integer> e : n.entrySet()) {
            // (of two that are as common the one with the earlier name: the same home always looks the same)
            if (e.getKey() != but && (best == null || e.getValue() > n.get(best)
                || e.getValue().equals(n.get(best)) && Registries.BLOCK.getId(e.getKey().getBlock()).toString().compareTo(Registries.BLOCK.getId(best.getBlock()).toString()) < 0)) {
                best = e.getKey();
            }
        }
        return best == null ? otherwise : best;
    }

    // ------------------------------------------------------------------------------------------------ dressing a room in it

    private static double at(int x, int y, int z, long seed) {
        return new Random(x * 341873128712L + y * 9871231L + z * 132897987541L + seed).nextDouble();
    }

    /** From 0 to 1, and changing slowly from place to place: it comes in patches. */
    private static double patch(int x, int y, int z, long seed) {
        double a = x / 3.0, b = y / 3.0, c = z / 3.0;
        int i = MathHelper.floor(a), j = MathHelper.floor(b), k = MathHelper.floor(c);
        double u = a - i, v = b - j, w = c - k;
        u = u * u * (3.0 - 2.0 * u);
        v = v * v * (3.0 - 2.0 * v);
        w = w * w * (3.0 - 2.0 * w);
        double sum = 0.0;
        for (int n = 0; n < 8; n++) {
            sum += at(i + (n & 1), j + (n >> 1 & 1), k + (n >> 2 & 1), seed) * ((n & 1) == 0 ? 1.0 - u : u) * ((n >> 1 & 1) == 0 ? 1.0 - v : v) * ((n >> 2 & 1) == 0 ? 1.0 - w : w);
        }
        return sum;
    }

    /** The block of a plan as it is on this floor: the house's own, or what stands in its place at home. */
    BlockState dress(BlockState st, String spec, int x, int y, int z, int number, long seed) {
        if (st == null || !cube(st)) {
            return st;
        }
        double k = MathHelper.clamp((number - 90) / 9.0, 0.0, 1.0);
        // (in the middle most patches turn over: a field like this is seldom near its ends)
        if (k < 1.0 && patch(x, y, z, seed) > 0.18 + k * 0.62) {
            return st;
        }
        return st.getBlock() instanceof Fittings.Wallpaper ? this.wall : spec.contains("panel_") ? this.low : spec.equals("{floor}") ? this.floor : spec.equals("{ceiling}") ? this.ceiling : st;
    }
}
