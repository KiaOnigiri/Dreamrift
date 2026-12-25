package com.windykindy49.dreamrift.plane;

import com.windykindy49.dreamrift.block.PlaneBlocks.Glaze;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.world.Build;
import com.windykindy49.dreamrift.world.Build.Sketch;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;

/**
 * The islets of the plane: small pieces of land that hang in the void off the ways, over the plane and under it, where no stream
 * leads. They are there to be looked at, and for one with a spool, a whale or a long fall to come to; nothing of the plane's life
 * counts on them. Each is drawn from its own number and no two are alike: bare rock, one with a tree, a garden of crystal, a puff
 * of cloud, a piece of a ruin, one that light falls from, one with a lamp left on it, and stones that hang like a stair.
 *
 * <p>They never lie at the height one walks at: the nearest is eight blocks over the plane or fourteen under it, and none hangs
 * over an island or under one. They are found only where the plane rises and falls; a plane that was laid flat stays as it was.
 */
public final class Islets {
    /** How many blocks over the plane the lowest block of an islet lies, on any column. */
    public static final int CLEAR = 5;
    public static final int CELL = 32, BARE = 0, TREE = 1, CRYSTAL = 2, CLOUD = 3, RUIN = 4, LIGHTFALL = 5, LAMP = 6, STAIR = 7;

    /** One islet: the middle of its top, how far it reaches, what kind it is, and its number. */
    public record Islet(int x, int y, int z, int radius, int kind, long seed) {
    }

    private static final Map<Long, Optional<Islet>> KNOWN = new ConcurrentHashMap<>();
    private static final Map<Islet, Sketch> DRAWN = new ConcurrentHashMap<>();
    private static volatile long KNOWN_FOR;

    private Islets() {
    }

    /** The islet of a cell of their lattice, or null: about one cell in two has one. */
    public static Islet islet(int cx, int cz) {
        if (!PlaneField.relief) {
            return null;
        }
        if (KNOWN_FOR != PlaneField.salt) {
            KNOWN.clear();
            DRAWN.clear();
            KNOWN_FOR = PlaneField.salt;
        }
        return KNOWN.computeIfAbsent(((long)cx << 32) ^ (cz & 0xFFFFFFFFL), k -> Optional.ofNullable(think(cx, cz))).orElse(null);
    }

    private static Islet think(int cx, int cz) {
        long h = PlaneField.hash(PlaneField.salt + 2203, cx, cz);
        if (Math.floorMod(h, 100L) >= 55L) {
            return null;
        }
        // (the reach is two to six: the remainder is taken so that it never comes out below nought)
        int kind = (int)(h >>> 8 & 7), radius = 2 + Math.floorMod((int)(h >>> 12), 5);
        radius = kind == TREE ? Math.max(3, radius) : kind == STAIR ? Math.min(3, radius) : radius;
        int x = cx * CELL + 6 + (int)(h >>> 16 & 0xFF) * (CELL - 12) / 255, z = cz * CELL + 6 + (int)(h >>> 24 & 0xFF) * (CELL - 12) / 255;
        // (the stones of a stair hang out as far as fifteen blocks past the islet itself: they too keep off every island)
        double far = kind == STAIR ? 15.0 : 0.0;
        // off every island, with room to spare: an islet does not hang over what stands on one, nor among the roots under one
        for (PlaneField.Island i : PlaneField.islands(x - 40, z - 40, x + 40, z + 40)) {
            double dx = x - i.x(), dz = z - i.z();
            if (Math.sqrt(dx * dx + dz * dz) - (dx == 0 && dz == 0 ? i.radius() : i.reach(dx, dz)) < radius + 5.0 + far) {
                return null;
            }
        }
        if (!PlaneField.FLATS.isEmpty()) {
            List<PlaneField.Flat> flats = new ArrayList<>();
            for (PlaneField.Flats f : PlaneField.FLATS) {
                f.near(x - 40, z - 40, x + 40, z + 40, flats);
            }
            for (PlaneField.Flat f : flats) {
                if (Math.sqrt((x - f.x()) * (x - f.x()) + (z - f.z()) * (z - f.z())) - f.reach() < radius + 8.0 + far) {
                    return null;
                }
            }
        }
        // over the plane more often than under it, and never at the height one walks at
        boolean over = (h >>> 32 & 7) < 5;
        int off = over ? 8 + (int)(h >>> 36 & 31) % 26 : -(14 + (int)(h >>> 36 & 31) % 20 + (kind == STAIR ? 6 : 0));
        int y = PlaneField.level(x, z) + off;
        Islet islet = new Islet(x, y, z, radius, kind, h);
        if (over) {
            // it hangs clear of the plane with all that it is, its rock, its roots, a fall of light, a stair of stones: where any of
            // that would come lower than five blocks over the plane on its own column, the whole islet hangs that much higher
            int[] lift = {0};
            draw(islet).each((p, state) -> lift[0] = Math.max(lift[0], PlaneField.level(x + p.getX(), z + p.getZ()) + CLEAR - (y + p.getY())));
            if (lift[0] > 0) {
                islet = new Islet(x, y + lift[0], z, radius, kind, h);
            }
        }
        // nor in the air a nest of the Eater hangs in while someone is in it
        if (Math.max(Math.abs(x), Math.abs(z)) > Nest.NEAR / 2) {
            Nest.Spot nest = Nest.nearest(x, z);
            if (nest != null && NestRun.air(nest, x, islet.y(), z, radius + far + 4.0, 16.0, 24.0)) {
                return null;
            }
        }
        return islet;
    }

    /** Every islet whose cell reaches into the square from (x0, z0) to (x1, z1). */
    public static List<Islet> islets(int x0, int z0, int x1, int z1) {
        List<Islet> out = new ArrayList<>();
        if (!PlaneField.relief) {
            return out;
        }
        for (int cz = Math.floorDiv(z0, CELL); cz <= Math.floorDiv(z1, CELL); cz++) {
            for (int cx = Math.floorDiv(x0, CELL); cx <= Math.floorDiv(x1, CELL); cx++) {
                Islet i = islet(cx, cz);
                if (i != null) {
                    out.add(i);
                }
            }
        }
        return out;
    }

    /** Lays what of the islets falls into a chunk. */
    public static void fill(Build.Canvas chunk, int chunkX, int chunkZ) {
        int x0 = chunkX << 4, z0 = chunkZ << 4;
        for (Islet i : islets(x0 - 24, z0 - 24, x0 + 39, z0 + 39)) {
            if (DRAWN.size() > 256) {
                DRAWN.clear();
            }
            boolean over = i.y() > PlaneField.level(i.x(), i.z());
            DRAWN.computeIfAbsent(i, Islets::draw).each((p, state) -> {
                int x = i.x() + p.getX(), y = i.y() + p.getY(), z = i.z() + p.getZ();
                if (x >> 4 == chunkX && z >> 4 == chunkZ) {
                    // nothing of an islet hangs where one walks: a rock that is deep, a fall of light or a stair of stones would come down
                    // into a stream or the way of a thread, so whatever of it would lie lower than five blocks over the plane on its own
                    // column is left out; and nothing of one that hangs under the plane comes up to within three blocks of it
                    int level = PlaneField.level(x, z);
                    if (over ? y < level + CLEAR : y > level - 3) {
                        return;
                    }
                    chunk.lay(x, y, z, state);
                }
            });
        }
    }

    /** One rock of an islet: its top at (cx, y, cz), reaching r, as deep in the middle as it is wide, of this stuff on top. */
    private static void rock(Sketch s, long seed, int cx, int y, int cz, int r, BlockState top, boolean cloud) {
        BlockState stone = ModBlocks.DREAMSTONE.getDefaultState(), wool = ModBlocks.CLOUD_WOOL.getDefaultState();
        for (int dz = -r - 2; dz <= r + 2; dz++) {
            for (int dx = -r - 2; dx <= r + 2; dx++) {
                double a = Math.atan2(dz, dx), far = Math.sqrt(dx * dx + dz * dz);
                double reach = r * (0.84 + 0.16 * Math.sin(a * 3.0 + (seed & 63)) + 0.09 * Math.sin(a * 5.0 + (seed >>> 6 & 63))) + 0.4;
                long h = PlaneField.hash(seed + 17, cx + dx, cz + dz);
                if (far > reach) {
                    // cloud caught under the rim
                    if (!cloud && far <= reach + 1.5 && (h & 3) != 0) {
                        s.add(cx + dx, y - 1, cz + dz, wool);
                    }
                    continue;
                }
                double q = far / reach;
                int depth = cloud ? 1 + (int)Math.round((1.0 - q * q) * 1.6) : 1 + (int)Math.round((1.0 - q * q) * r * 1.3 + (h & 1));
                for (int d = 0; d < depth; d++) {
                    s.set(cx + dx, y - d, cz + dz, cloud ? wool : d == 0 ? top : d == 2 && depth >= 4 && (h >>> 3 & 3) != 0 ? Blocks.CALCITE.getDefaultState() : stone);
                }
                if (!cloud && (h >>> 5 & 7) == 0 && depth >= 2) {
                    int more = 1 + (int)(h >>> 8 & 3);
                    for (int d = 0; d < more; d++) {
                        s.set(cx + dx, y - depth - d, cz + dz, stone);
                    }
                    if ((h >>> 10 & 1) == 0) {
                        s.set(cx + dx, y - depth - more, cz + dz, Blocks.AMETHYST_CLUSTER.getDefaultState().with(Properties.FACING, Direction.DOWN));
                    }
                }
            }
        }
    }

    private static Sketch draw(Islet i) {
        Sketch s = new Sketch();
        Random random = Random.create(i.seed());
        BlockState stone = ModBlocks.DREAMSTONE.getDefaultState(), grass = ModBlocks.SLEEP_GRASS.getDefaultState();
        int r = i.radius();
        rock(s, i.seed(), 0, 0, 0, r, stone, i.kind() == CLOUD);
        // where things may stand: the spots of its top
        List<int[]> top = new ArrayList<>();
        for (int dz = -r; dz <= r; dz++) {
            for (int dx = -r; dx <= r; dx++) {
                if (s.has(dx, 0, dz) && !s.has(dx, 1, dz) && dx * dx + dz * dz <= (r - 1) * (r - 1)) {
                    top.add(new int[]{dx, dz});
                }
            }
        }
        switch (i.kind()) {
            case TREE -> Sights.tree(i.seed() >>> 3, 4 + random.nextInt(3)).whole().each((p, state) -> s.add(p.getX(), p.getY() + 1, p.getZ(), state));
            case CRYSTAL -> {
                for (int[] t : top) {
                    int k = random.nextInt(6);
                    if (k <= 1) {
                        s.set(t[0], 0, t[1], Blocks.AMETHYST_BLOCK);
                        s.set(t[0], 1, t[1], k == 0 ? Blocks.AMETHYST_CLUSTER.getDefaultState() : Blocks.LARGE_AMETHYST_BUD.getDefaultState());
                    } else if (k == 2) {
                        s.set(t[0], 1, t[1], Blocks.AMETHYST_BLOCK).set(t[0], 2, t[1], Blocks.AMETHYST_CLUSTER);
                    }
                }
                s.set(0, 0, 0, Blocks.CALCITE).set(0, 1, 0, Blocks.AMETHYST_BLOCK).set(0, 2, 0, Blocks.AMETHYST_BLOCK).set(0, 3, 0, Blocks.AMETHYST_CLUSTER);
            }
            case CLOUD -> {
                // a puff with smaller puffs on it
                for (int[] t : top) {
                    if (random.nextInt(4) == 0) {
                        s.set(t[0], 1, t[1], ModBlocks.CLOUD_WOOL);
                    }
                }
            }
            case RUIN -> {
                BlockState brick = ModBlocks.SHIFTING_BRICK.getDefaultState();
                for (int[] t : top) {
                    if (random.nextInt(3) == 0) {
                        s.set(t[0], 0, t[1], brick);
                    }
                }
                int tall = 2 + random.nextInt(4);
                s.post(0, 1, 0, tall, brick);
                s.set(0, tall + 1, 0, ModBlocks.MOON_GLASS);
                if (r >= 3) {
                    int low = 1 + random.nextInt(2);
                    s.post(r - 2, 1, 0, low, brick);
                    s.set(1, tall, 0, brick);
                }
            }
            case LIGHTFALL -> {
                // light wells up in its middle and goes over its edge, a long way down
                Direction way = Direction.fromHorizontal(random.nextInt(4));
                BlockState light = Glaze.towards(0, 0, way.getOffsetX(), way.getOffsetZ()), falls = Glaze.falling(0, 0);
                int edge = 0;
                while (edge < r + 2 && s.has(way.getOffsetX() * (edge + 1), 0, way.getOffsetZ() * (edge + 1))) {
                    edge++;
                }
                for (int k = 0; k <= edge; k++) {
                    s.set(way.getOffsetX() * k, 0, way.getOffsetZ() * k, light);
                }
                int fall = 7 + random.nextInt(10);
                for (int d = 0; d <= fall; d++) {
                    s.set(way.getOffsetX() * (edge + 1), -d, way.getOffsetZ() * (edge + 1), d == 0 ? light : falls);
                }
                s.set(-way.getOffsetX(), 1, -way.getOffsetZ(), Blocks.END_ROD);
            }
            case LAMP -> {
                if (!top.isEmpty()) {
                    int[] t = top.get(random.nextInt(top.size()));
                    Sights.trinket(random).each((p, state) -> s.set(t[0] + p.getX(), 1 + p.getY(), t[1] + p.getZ(), state));
                }
                s.add(0, 1, 0, ModBlocks.MOTH_LANTERN.getDefaultState());
            }
            case STAIR -> {
                // stones that hang one past another like a stair, each smaller and higher than the last
                double a = random.nextDouble() * Math.PI * 2.0;
                boolean up = random.nextBoolean();
                for (int n = 1; n <= 4; n++) {
                    int x = (int)Math.round(Math.cos(a + n * 0.25) * (r + 2 + n * 3.2)), z = (int)Math.round(Math.sin(a + n * 0.25) * (r + 2 + n * 3.2));
                    rock(s, i.seed() + n, x, (up ? 2 : -2) * n, z, n >= 3 ? 0 : 1, n == 4 ? ModBlocks.MOON_GLASS.getDefaultState() : stone, false);
                }
            }
            default -> {
            }
        }
        // grass on whatever of the top is still bare, a tuft here and there
        if (i.kind() != CLOUD) {
            for (int[] t : top) {
                if (s.get(t[0], 0, t[1]) == stone && !s.has(t[0], 1, t[1]) && random.nextInt(4) == 0) {
                    s.set(t[0], 1, t[1], grass);
                }
            }
        }
        return s.join();
    }
}
