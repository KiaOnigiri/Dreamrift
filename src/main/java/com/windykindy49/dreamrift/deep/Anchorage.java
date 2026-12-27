package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.core.Snapshot;
import com.windykindy49.dreamrift.deep.DeepBuild.Canvas;
import com.windykindy49.dreamrift.deep.DeepBuild.Pen;
import com.windykindy49.dreamrift.deep.DeepBuild.Piece;
import com.windykindy49.dreamrift.deep.block.AnchorBlocks.Anchor;
import com.windykindy49.dreamrift.deep.block.AnchorBlocks.Dream;
import com.windykindy49.dreamrift.deep.block.AnchorBlocks.Ledger;
import com.windykindy49.dreamrift.deep.block.AnchorBlocks.Tether;
import com.windykindy49.dreamrift.deep.block.DeepBlocks;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.TripwireHookBlock;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/**
 * The Forest of Anchors: chains that go up from the bottom, and on each of them somebody's dream, so that it does not float away. Between them five anchors as large as houses: three hold a ship that
 * would like to rise, one the place the dreamer knows best, and one nothing any more; and an office where it is written down whose is which.
 */
public final class Anchorage {
    public static final int LAYER = 3, Y = DeepField.GROUND[LAYER];
    /** One chain to a square of so many blocks, and where in it, by chance. */
    public static final int CELL = 8;
    /** How much each kind of dream gives back that is touched for the first time in a sleep. */
    public static int DREAM_GIVES = 4;
    /** Told from the chain: the ship's middle, the dreamer's own place, the office, the great anchor that has lost what it held. */
    public static final int SHIP_X = -62, SHIP_Z = 50, HOME_X = 60, HOME_Z = -46, OFFICE_X = 37, OFFICE_Z = 38, LONE_X = -38, LONE_Z = -80;
    /** How high over the ground the middle of the dreamer's own dream hangs, and how large it is. */
    public static final int HOME_UP = 88, HOME_R = 11;
    /** The number under which the dreamer's own dream stands in the book of the office: the one at which the ferrywoman loses count. */
    public static final int OWN_NUMBER = 207;

    private Anchorage() {
    }

    /** Whether something large stands here, or within so many blocks, or it is a clearing. */
    static boolean taken(int dx, int dz, int room) {
        return in(dx, dz, SHIP_X, SHIP_Z, 20 + room, 9 + room) || in(dx, dz, HOME_X, HOME_Z, 10 + room, 10 + room) || in(dx, dz, OFFICE_X, OFFICE_Z, 10 + room, 10 + room) || in(dx, dz, LONE_X, LONE_Z, 13 + room, 13 + room)
            || DeepField.glade(dx, dz) < DeepField.GLADE + room;
    }

    private static boolean in(int dx, int dz, int x, int z, int wide, int deep) {
        return Math.abs(dx - x) <= wide && Math.abs(dz - z) <= deep;
    }

    /** One of the thin chains: where it stands, how high its dream hangs over the ground, and what is dreamt there (-1: the shackle has come open, and it is gone). */
    public record Chain(int dx, int dz, int tall, int kind) {
    }

    /** The chain of a square, or null if it has none. */
    public static Chain chain(long seed, int cellX, int cellZ) {
        if (DeepField.chance(seed + 301, cellX, cellZ) > 0.88) {
            return null;
        }
        int dx = cellX * CELL + 2 + (int)(DeepField.chance(seed + 302, cellX, cellZ) * 4.0), dz = cellZ * CELL + 2 + (int)(DeepField.chance(seed + 303, cellX, cellZ) * 4.0);
        double r = Math.sqrt((double)dx * dx + (double)dz * dz);
        if (r < DeepField.SHAFT[LAYER] + 9.0 || taken(dx, dz, 3)) {
            return null;
        }
        double p = DeepField.chance(seed + 304, cellX, cellZ), q = DeepField.chance(seed + 305, cellX, cellZ);
        int tall = p < 0.72 ? 68 + (int)(q * 38.0) : p < 0.92 ? 32 + (int)(q * 36.0) : 9 + (int)(q * 22.0);
        double k = DeepField.chance(seed + 306, cellX, cellZ);
        return new Chain(dx, dz, tall, k < 0.05 ? -1 : (int)(DeepField.chance(seed + 307, cellX, cellZ) * Dream.KINDS) % Dream.KINDS);
    }

    static BlockState tether(int link) {
        return DeepThings.TETHER.getDefaultState().with(Tether.LINK, link);
    }

    /** What stands on a column of the ground. */
    static void ground(Canvas c, long seed, int x, int z, int dx, int dz, int top, int under) {
        // here and there the end of a chain has gone right through, and hangs out into what is below
        if (DeepField.chance(seed + 311, dx, dz) < 0.010) {
            for (int i = 1; i <= 2 + (int)(DeepField.chance(seed + 312, dx, dz) * 11.0); i++) {
                c.lay(x, under - i, z, tether(Tether.ALONE));
            }
        }
        Chain chain = chain(seed, Math.floorDiv(dx, CELL), Math.floorDiv(dz, CELL));
        if (chain != null && chain.dx == dx && chain.dz == dz) {
            c.lay(x, top + 1, z, DeepThings.ANCHOR.getDefaultState().with(Anchor.FACING, DeepBuild.facing(seed, dx, dz)));
            hang(c, x, top + 2, z, chain.tall, chain.kind);
            return;
        }
        double p = DeepField.chance(seed + 313, dx, dz);
        if (taken(dx, dz, 1) || Math.sqrt((double)dx * dx + (double)dz * dz) < DeepField.SHAFT[LAYER] + 5.0) {
            return;
        }
        if (p < 0.0010) {
            c.lay(x, top + 1, z, DeepThings.ANCHOR.getDefaultState().with(Anchor.FACING, DeepBuild.facing(seed, dx, dz)).with(Anchor.LIES, true));
        } else if (p < 0.0034) {
            // what is left of one that has given way: a few links that still stand, since they have never been told
            int tall = 1 + (int)(DeepField.chance(seed + 314, dx, dz) * 5.0);
            for (int i = 0; i < tall; i++) {
                c.lay(x, top + 1 + i, z, tether(i == tall - 1 ? Tether.OPEN : Tether.ALONE));
            }
        } else if (p < 0.0041) {
            c.lay(x, top + 1, z, DeepThings.CLAM.getDefaultState().with(Properties.HORIZONTAL_FACING, DeepBuild.facing(seed, dx, dz)));
        } else if (p < 0.0050) {
            c.lay(x, top + 1, z, DeepThings.LOST.getDefaultState().with(DeepBlocks.Lost.KIND, p < 0.0044 ? 1 : 3).with(Properties.HORIZONTAL_FACING, DeepBuild.facing(seed, dx, dz)));
        }
    }

    /** A thin chain of so many links from here up, and the dream on it. */
    static void hang(Canvas c, int x, int y, int z, int tall, int kind) {
        int whole = tall / 3 * 3;
        for (int i = 0; i < tall; i++) {
            c.lay(x, y + i, z, tether(kind < 0 && i == tall - 1 ? Tether.OPEN : i < whole && (kind >= 0 || i < whole - 3) ? i % 3 : Tether.ALONE));
        }
        if (kind >= 0) {
            c.lay(x, y + tall, z, DeepThings.DREAM.getDefaultState().with(Dream.KIND, kind));
        }
    }

    // ---- what is built there
    static void plan(List<Piece> all, Ocean ocean) {
        long seed = ocean.seed;
        for (int i = -1; i <= 1; i++) {
            int n = i, x = SHIP_X + i * 12;
            all.add(new Piece("great_anchor", LAYER, x - 7, SHIP_Z - 10, x + 7, SHIP_Z + 10, p -> great(p, seed + n, x, top(seed, x, SHIP_Z), SHIP_Z, Math.PI / 2.0 + n * 0.12, 0.0, keel(n * 12) - 1)));
        }
        all.add(new Piece("ship", LAYER, SHIP_X - 18, SHIP_Z - 8, SHIP_X + 22, SHIP_Z + 8, p -> ship(p, seed)));
        int home = top(seed, HOME_X, HOME_Z);
        all.add(new Piece("great_anchor", LAYER, HOME_X - 10, HOME_Z - 10, HOME_X + 10, HOME_Z + 10, p -> {
            great(p, seed + 5, HOME_X, home, HOME_Z, 0.7, 0.0, home + HOME_UP - HOME_R);
            number(p, HOME_X, home, HOME_Z);
        }));
        NbtCompound place = ocean.places.isEmpty() ? null : ocean.places.get(0);
        all.add(new Piece("home", LAYER, HOME_X - HOME_R - 1, HOME_Z - HOME_R - 1, HOME_X + HOME_R + 1, HOME_Z + HOME_R + 1, p -> home(p, place, HOME_X, home + HOME_UP, HOME_Z)));
        int lone = top(seed, LONE_X, LONE_Z);
        all.add(new Piece("great_anchor", LAYER, LONE_X - 14, LONE_Z - 14, LONE_X + 14, LONE_Z + 14, p -> great(p, seed + 9, LONE_X, lone, LONE_Z, 2.3, 0.62, Integer.MIN_VALUE)));
        int office = top(seed, OFFICE_X, OFFICE_Z);
        all.add(new Piece("office", LAYER, OFFICE_X - 10, OFFICE_Z - 11, OFFICE_X + 10, OFFICE_Z + 9, p -> office(p, seed, OFFICE_X, office, OFFICE_Z)));
    }

    /** How high the ground lies there. */
    public static int top(long seed, int dx, int dz) {
        int[] g = DeepField.ground(seed, LAYER, dx, dz);
        return g == null ? Y : g[0];
    }

    private static void ball(Pen p, double x, double y, double z, double r, BlockState s) {
        int n = (int)Math.ceil(r);
        for (int dx = -n; dx <= n; dx++) {
            for (int dy = -n; dy <= n; dy++) {
                for (int dz = -n; dz <= n; dz++) {
                    if (dx * dx + dy * dy + dz * dz <= r * r + 0.2) {
                        p.set((int)Math.round(x + dx), (int)Math.round(y + dy), (int)Math.round(z + dz), s);
                    }
                }
            }
        }
    }

    /** An anchor as large as a house, sunk to its crown: the shank, two arms with their palms, a stock of oak across it, the ring; and a chain from the ring up to {@code to}, if it holds anything. */
    static void great(Pen p, long s, int cx, int g, int cz, double turn, double lean, int to) {
        BlockState iron = DeepThings.ANCHOR_IRON.getDefaultState();
        double ux = Math.cos(turn), uz = Math.sin(turn), vx = -uz, vz = ux, deep = 1.5, sl = Math.sin(lean), cl = Math.cos(lean);
        for (double h = 0.0; h <= 15.5; h += 0.5) {
            ball(p, cx + vx * h * sl, g - deep + h * cl, cz + vz * h * sl, h < 4.0 ? 1.25 : 1.0, iron);
        }
        for (double t = -1.16; t <= 1.16; t += 0.05) {
            double a = Math.abs(t), along = 8.5 * Math.sin(t), up = 8.5 * (1.0 - Math.cos(t)), x = cx + ux * along + vx * up * sl, y = g - deep + up * cl, z = cz + uz * along + vz * up * sl;
            ball(p, x, y, z, a < 0.8 ? 1.15 : 0.7, iron);
            if (a > 0.66) {
                // the palms: broad where the arm goes into them, ending in a point
                double wide = 2.6 * (1.0 - (a - 0.66) / 0.52) + 0.2;
                for (double q = -wide; q <= wide; q += 0.5) {
                    p.set((int)Math.round(x + vx * q), (int)Math.round(y), (int)Math.round(z + vz * q), iron);
                }
            }
        }
        BlockState oak = DeepBuild.along(Blocks.STRIPPED_DARK_OAK_LOG, Math.abs(vx) > Math.abs(vz) ? Direction.Axis.X : Direction.Axis.Z);
        double sx = cx + vx * 12.5 * sl, sy = g - deep + 12.5 * cl, sz = cz + vz * 12.5 * sl;
        for (double q = -6.0; q <= 6.0; q += 0.5) {
            ball(p, sx + vx * q * cl, sy - q * sl, sz + vz * q * cl, Math.abs(q) > 5.0 ? 0.6 : 1.0, Math.abs(Math.abs(q) - 3.0) < 0.6 || Math.abs(q) < 1.0 ? iron : oak);
        }
        double rx = cx + vx * 17.6 * sl, ry = g - deep + 17.6 * cl, rz = cz + vz * 17.6 * sl;
        for (double a = 0.0; a < Math.PI * 2.0; a += 0.2) {
            p.set((int)Math.round(rx + ux * Math.cos(a) * 1.9), (int)Math.round(ry + Math.sin(a) * 1.9), (int)Math.round(rz + uz * Math.cos(a) * 1.9), iron);
        }
        for (int y = (int)Math.round(ry) + 1; y <= to; y++) {
            p.set(cx, y, cz, DeepBuild.along(DeepThings.CHAIN, Direction.Axis.Y));
        }
        // it has raised the ground a little round itself
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                if (dx * dx + dz * dz < 9.0 + DeepField.chance(s + 1, dx, dz) * 14.0 && p.look(cx + dx, g + 1, cz + dz).isOf(Blocks.AIR)) {
                    p.set(cx + dx, g + 1, cz + dz, DeepThings.SILVER_SILT);
                }
            }
        }
    }

    /** At the foot of one's own chain: candles that burn, and the number. */
    private static void number(Pen p, int cx, int g, int cz) {
        for (int i = 0; i < 7; i++) {
            double a = 0.5 + i * Math.PI * 2.0 / 7.0;
            int x = cx + (int)Math.round(Math.cos(a) * 7.0), z = cz + (int)Math.round(Math.sin(a) * 7.0);
            for (int y = g + 4; y > g - 4; y--) {
                if (p.look(x, y - 1, z).isOf(DeepThings.SILVER_SILT) && p.look(x, y, z).isOf(Blocks.AIR)) {
                    p.set(x, y, z, Blocks.WHITE_CANDLE.getDefaultState().with(Properties.CANDLES, 1 + i % 4).with(Properties.LIT, true));
                    break;
                }
            }
        }
        int x = cx, z = cz + 9, y = top(g, p, x, z);
        p.set(x, y, z, DeepThings.ANCHOR_IRON);
        p.set(x, y + 1, z, DeepThings.ANCHOR_IRON);
        p.sign(x, y + 1, z + 1, Direction.SOUTH, Text.translatable("sign.dreamrift.deep.tether", OWN_NUMBER));
    }

    private static int top(int g, Pen p, int x, int z) {
        int y = g + 5;
        while (y > g - 6 && p.look(x, y - 1, z).isOf(Blocks.AIR)) {
            y--;
        }
        return y;
    }

    /** The largest dream of all: the place the dreamer knows best, whole, in a ball of still water skin with air in it. Whoever has no such place finds a bed there and a lamp. */
    static void home(Pen p, NbtCompound place, int cx, int cy, int cz) {
        int floor = cy - 3, r = HOME_R;
        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    double far = Math.sqrt(x * x + y * y + z * z);
                    if (far <= r) {
                        boolean skin = far > r - 1.0;
                        p.set(cx + x, cy + y, cz + z, skin ? cy + y < floor - 1 ? DeepThings.GLASS.getDefaultState() : DeepThings.FILM.getDefaultState()
                            : cy + y == floor - 1 ? Blocks.GRASS_BLOCK.getDefaultState() : cy + y < floor - 1 ? cy + y > floor - 4 ? Blocks.DIRT.getDefaultState() : DeepThings.SHELLSTONE.getDefaultState() : DeepBuild.DRY);
                    }
                }
            }
        }
        if (place != null) {
            Snapshot.each(place, (dx, dy, dz, state) -> {
                double far = Math.sqrt(dx * dx + (floor + dy - cy) * (floor + dy - cy) + dz * dz);
                if (dy >= -2 && far < r - 1.2 && Snapshot.dreamable(state) && state.getFluidState().isEmpty() && !state.hasBlockEntity()) {
                    p.set(cx + dx, floor + dy, cz + dz, state);
                }
            });
        } else {
            DeepBuild.bed(p, cx, floor, cz, Direction.NORTH, Blocks.WHITE_BED);
            p.set(cx + 1, floor, cz - 1, Blocks.BARREL.getDefaultState().with(Properties.FACING, Direction.UP));
            p.set(cx + 1, floor + 1, cz - 1, DeepThings.LAMP);
        }
        // a light at the very top, as over a stage
        for (int[] at : new int[][]{{0, r - 2, 0}, {0, 2, 0}}) {
            if (p.look(cx + at[0], cy + at[1], cz + at[2]).isAir()) {
                p.set(cx + at[0], cy + at[1], cz + at[2], DeepThings.GLOW.getDefaultState().with(DeepBlocks.Glow.LEVEL, 13));
            }
        }
        p.set(cx, cy - r - 1, cz, DeepThings.ANCHOR_IRON);
    }

    // ---- the ship
    /** How high the underside of the ship is over a place of its length: she hangs in her chains with her bow up. */
    static int keel(int along) {
        return Y + 58 + (int)Math.round(along * 0.17);
    }

    private static double beam(int along) {
        double t = (along + 17) / 36.0;
        return 5.4 * Math.pow(Math.sin(Math.PI * Math.min(1.0, t * 0.84 + 0.13)), 0.5);
    }

    /** A ship that would like to go up. She is whole, her lanterns are lit, her sails are set, and three chains hold her by the keel. */
    static void ship(Pen p, long seed) {
        BlockState rib = DeepBuild.along(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Y), plank = Blocks.DARK_OAK_PLANKS.getDefaultState(), pale = Blocks.SPRUCE_PLANKS.getDefaultState(), deck = Blocks.BIRCH_PLANKS.getDefaultState();
        int cx = SHIP_X, cz = SHIP_Z;
        // first she is laid down on paper, cell by cell, and every seam looked over: a plank goes wherever the dry would touch the sea
        int low = keel(-17), tall = keel(19) - low + 10;
        BlockState[][][] hull = new BlockState[37][13][tall];
        for (int x = -17; x <= 19; x++) {
            double wide = beam(x);
            int k = keel(x) - low, high = x > 12 ? 8 : x < -9 ? 9 : 7;
            for (int z = -6; z <= 6; z++) {
                double off = Math.abs(z) / Math.max(0.7, wide);
                if (off > 1.08) {
                    continue;
                }
                int bottom = (int)Math.round(off * off * 4.0);
                for (int y = bottom; y <= high; y++) {
                    boolean skin = y == bottom || off > 0.84 || x == -17 || x == 19;
                    int cabin = x < -9 ? 7 : 5;
                    BlockState s = null;
                    if (skin) {
                        s = y >= high - 1 && off > 0.84 ? y == high ? pale : plank : x % 5 == 0 ? rib : y == 5 ? pale : plank;
                    } else if (y == 5 || y == cabin) {
                        s = y == 5 && Math.abs(z) < 2 && x >= 2 && x <= 4 ? DeepThings.FILM.getDefaultState() : deck;
                    } else if (y < 5 || y < cabin && x < -9) {
                        s = y == 1 || y == bottom + 1 && y < 2 ? pale : DeepBuild.DRY;
                    }
                    if (s != null) {
                        hull[x + 17][z + 6][k + y] = s;
                    }
                }
            }
        }
        int[][] about = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
        for (int x = 0; x < 37; x++) {
            for (int z = 0; z < 13; z++) {
                for (int y = 0; y < tall; y++) {
                    BlockState s = hull[x][z][y];
                    if (s == null) {
                        continue;
                    }
                    for (int[] d : s == DeepBuild.DRY ? about : new int[0][]) {
                        int i = x + d[0], j = z + d[1], h = y + d[2];
                        if (i < 0 || i >= 37 || j < 0 || j >= 13 || h < 0 || h >= tall || hull[i][j][h] == null) {
                            s = plank;
                        }
                    }
                    p.set(cx - 17 + x, low + y, cz - 6 + z, s);
                }
            }
        }
        // the bowsprit, two masts with their yards, and sails full of a wind that blows straight up
        for (int i = 0; i < 8; i++) {
            p.set(cx + 19 + i / 2, keel(19) + 8 + i / 2, cz, DeepBuild.along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X));
        }
        for (int[] mast : new int[][]{{8, 19}, {-6, 22}}) {
            int x = mast[0], k = keel(x);
            for (int y = 1; y <= mast[1]; y++) {
                p.set(cx + x, k + y, cz, DeepBuild.along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Y));
            }
            p.set(cx + x, k + mast[1] + 1, cz, Blocks.LANTERN);
            for (int yard = 10; yard < mast[1]; yard += 7) {
                int half = yard > 14 ? 4 : 6;
                for (int z = -half; z <= half; z++) {
                    p.set(cx + x + 1, k + yard, cz + z, DeepBuild.along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z));
                    double belly = 2.6 * Math.cos(z / (half + 0.6) * Math.PI / 2.0);
                    for (int y = 1; y <= 5 && Math.abs(z) < half; y++) {
                        int out = (int)Math.round(belly * Math.sin(y / 6.0 * Math.PI));
                        p.set(cx + x + 1 - out, k + yard + y, cz + z, DeepField.chance(seed + 321, z + yard, y) < 0.10 ? Blocks.LIGHT_GRAY_WOOL : Blocks.WHITE_WOOL);
                    }
                }
            }
        }
        // on deck: the wheel, a lantern at her stern, the hatch with a ladder down into the hold
        int stern = keel(-13);
        p.set(cx - 12, stern + 8, cz, DeepThings.SHIP_WHEEL.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.EAST));
        p.set(cx - 17, keel(-17) + 10, cz, DeepThings.LAMP);
        p.set(cx - 9, keel(-9) + 6, cz + 2, Blocks.BARREL.getDefaultState().with(Properties.FACING, Direction.UP));
        int mid = keel(4);
        for (int y = 2; y <= 4; y++) {
            p.set(cx + 5, mid + y, cz, plank);
            p.set(cx + 4, mid + y, cz, Blocks.LADDER.getDefaultState().with(LadderBlock.FACING, Direction.WEST));
        }
        // in the hold: hammocks nobody lies in, a table that is laid, a chest
        for (int i = 0; i < 3; i++) {
            int x = -8 + i * 3, k = keel(x);
            DeepBuild.bed(p, cx + x, k + 2, cz - 2, Direction.EAST, i == 1 ? Blocks.BLUE_BED : Blocks.WHITE_BED);
        }
        int hold = keel(-3);
        p.set(cx - 3, hold + 2, cz + 2, Blocks.BARREL.getDefaultState().with(Properties.FACING, Direction.UP));
        p.set(cx - 3, hold + 3, cz + 2, DeepThings.SETTING);
        p.set(cx - 5, keel(-5) + 4, cz + 1, Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true));
        p.set(cx + 1, keel(1) + 4, cz - 1, Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true));
        p.chest(cx + 9, keel(9) + 2, cz, Direction.WEST, "deep_anchor_ship", seed + 41);
        p.set(cx + 9, keel(9) + 2, cz + 1, Blocks.BARREL);
        p.set(cx + 9, keel(9) + 2, cz - 1, DeepThings.LOST.getDefaultState().with(DeepBlocks.Lost.KIND, 1).with(Properties.HORIZONTAL_FACING, Direction.WEST));
        // where the chains are made fast to her
        for (int i = -1; i <= 1; i++) {
            p.set(cx + i * 12, keel(i * 12), cz, DeepThings.ANCHOR_IRON);
        }
    }

    // ---- the office
    /** Where the book of the office lies, told from the chain. */
    public static int[] ledger(long seed) {
        return new int[]{OFFICE_X, top(seed, OFFICE_X, OFFICE_Z) + 5, OFFICE_Z + 1};
    }

    /** A hut on piles, with a counter, the book, and a wall of hooks: one hook for each chain, one of them empty. Somebody keeps a dream of their own on its porch, on a short chain. */
    static void office(Pen pen, long seed, int cx, int g, int cz) {
        Pen p = pen.remembering();
        BlockState post = DeepBuild.along(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Y), wall = Blocks.SPRUCE_PLANKS.getDefaultState();
        int f = g + 4;
        // the piles, the floor, the porch before the door
        for (int x = -6; x <= 6; x++) {
            for (int z = -7; z <= 4; z++) {
                boolean porch = z < -4;
                if ((x == -6 || x == 6 || x == 0) && (z == -7 || z == -4 || z == 0 || z == 4)) {
                    for (int y = g - 3; y < f; y++) {
                        p.set(cx + x, y, cz + z, post);
                    }
                }
                p.set(cx + x, f, cz + z, porch ? DeepBuild.along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z) : Blocks.DARK_OAK_PLANKS.getDefaultState());
                for (int y = 1; y <= 7; y++) {
                    p.set(cx + x, f + y, cz + z, porch ? DeepBuild.WATER : DeepBuild.DRY);
                }
            }
        }
        for (int i = 0; i < 4; i++) {
            for (int x = -1; x <= 1; x++) {
                p.set(cx + x, f - i, cz - 8 - i, DeepBuild.stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, false));
                p.set(cx + x, f - i - 1, cz - 8 - i, i == 3 ? DeepThings.SILVER_SILT : Blocks.SPRUCE_PLANKS);
            }
        }
        for (int x = -6; x <= 6; x++) {
            if (Math.abs(x) > 1) {
                p.set(cx + x, f + 1, cz - 7, Blocks.SPRUCE_FENCE.getDefaultState().with(Properties.EAST, x != -2 && x != 6).with(Properties.WEST, x != 2 && x != -6).with(Properties.SOUTH, Math.abs(x) == 6));
            }
        }
        // the walls, with a window to each side of the door and one in each gable end
        for (int y = 1; y <= 4; y++) {
            for (int x = -6; x <= 6; x++) {
                for (int z : new int[]{-4, 4}) {
                    boolean corner = Math.abs(x) == 6, pane = z == -4 && (Math.abs(x) == 3 || Math.abs(x) == 4) && (y == 2 || y == 3);
                    p.set(cx + x, f + y, cz + z, corner ? post : pane ? DeepThings.WINDOW.getDefaultState() : wall);
                }
            }
            for (int z = -3; z <= 3; z++) {
                for (int x : new int[]{-6, 6}) {
                    p.set(cx + x, f + y, cz + z, (z == 0 || z == 1) && (y == 2 || y == 3) ? DeepThings.WINDOW.getDefaultState() : wall);
                }
            }
        }
        // the roof: two slopes with their ridge along the house, eaves over the porch
        for (int x = -7; x <= 7; x++) {
            for (int i = 0; i <= 5; i++) {
                int up = f + 5 + i;
                p.set(cx + x, up - 1, cz - 5 + i, DeepBuild.stair(Blocks.DARK_OAK_STAIRS, Direction.SOUTH, false));
                p.set(cx + x, up - 1, cz + 5 - i, DeepBuild.stair(Blocks.DARK_OAK_STAIRS, Direction.NORTH, false));
                if (Math.abs(x) == 6 && i > 0) {
                    for (int z = -5 + i + 1; z <= 5 - i - 1; z++) {
                        p.set(cx + x, up - 1, cz + z, wall);
                    }
                }
            }
            p.set(cx + x, f + 10, cz, DeepBuild.slab(Blocks.DARK_OAK_SLAB, false));
        }
        for (int x = -5; x <= 5; x++) {
            for (int z = -3; z <= 3; z++) {
                p.set(cx + x, f + 5, cz + z, Blocks.SPRUCE_PLANKS);
            }
        }
        // the way in: a door that stands open, and a skin of water in the opening
        for (int y = 1; y <= 2; y++) {
            p.set(cx, f + y, cz - 4, DeepThings.FILM);
        }
        p.sign(cx + 1, f + 3, cz - 5, Direction.NORTH, Text.translatable("sign.dreamrift.deep.office"), Text.translatable("sign.dreamrift.deep.office2"));
        p.set(cx - 1, f + 3, cz - 5, Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true));
        p.set(cx - 1, f + 4, cz - 5, Blocks.SPRUCE_PLANKS);
        if (!p.bare) {
            // the windows: dark shutters, one of which has long hung by one hinge, and boards for sills; on one of them a candle, so that whoever comes for a dream sees that somebody is in
            Windows.Trim t = new Windows.Trim(Blocks.DARK_OAK_SLAB, Blocks.DARK_OAK_STAIRS, Blocks.DARK_OAK_STAIRS, Blocks.STRIPPED_DARK_OAK_LOG, Blocks.DARK_OAK_TRAPDOOR);
            Windows.Opening[] all = {new Windows.Opening(p, cx - 4, f + 2, cz - 4, Direction.NORTH, 2, 2, true), new Windows.Opening(p, cx + 3, f + 2, cz - 4, Direction.NORTH, 2, 2, true),
                new Windows.Opening(p, cx - 6, f + 2, cz, Direction.WEST, 2, 2, false), new Windows.Opening(p, cx + 6, f + 2, cz, Direction.EAST, 2, 2, false)};
            for (int i = 0; i < all.length; i++) {
                Windows.curtain(all[i], i < 2 ? 1 : 0);
                Windows.sills(all[i], t, false);
                Windows.shutter(all[i], t.shutter(), -1, i == 1 ? 9 : 0);
                Windows.shutter(all[i], t.shutter(), 2, i == 2 ? 7 : 0);
            }
            Windows.stands(all[0], 1, Blocks.CANDLE.getDefaultState().with(Properties.CANDLES, 3).with(Properties.LIT, true));
            Windows.trails(all[3], 0);
        }
        // inside: the counter with the book on it, a stool before it and one behind, the wall of hooks
        for (int x = -5; x <= 3; x++) {
            if (x != 0) {
                p.set(cx + x, f + 1, cz + 1, x == 3 ? post : DeepBuild.slab(Blocks.DARK_OAK_SLAB, true));
            }
        }
        p.set(cx, f + 1, cz + 1, DeepThings.LEDGER.getDefaultState().with(Ledger.FACING, Direction.NORTH));
        p.set(cx - 4, f + 2, cz + 1, DeepThings.LAMP);
        p.set(cx + 2, f + 2, cz + 1, DeepThings.SETTING);
        for (int x = -5; x <= 5; x++) {
            for (int y = 2; y <= 4; y++) {
                if (x != 0 || y != 3) {
                    p.set(cx + x, f + y, cz + 3, Blocks.TRIPWIRE_HOOK.getDefaultState().with(TripwireHookBlock.FACING, Direction.NORTH));
                }
            }
        }
        p.set(cx - 1, f + 1, cz + 2, DeepBuild.stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, false));
        p.set(cx + 5, f + 1, cz + 3, Blocks.SMOKER.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.NORTH).with(Properties.LIT, true));
        p.set(cx + 5, f + 2, cz + 3, DeepBuild.DRY);
        p.set(cx - 5, f + 1, cz + 3, DeepThings.TALL_CLOCK.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.NORTH));
        for (int y = 2; y <= 3; y++) {
            p.set(cx - 5, f + y, cz + 3, DeepBuild.DRY);
        }
        p.chest(cx + 5, f + 1, cz - 2, Direction.WEST, "deep_office", seed + 43);
        p.set(cx + 5, f + 1, cz - 3, Blocks.BARREL.getDefaultState().with(Properties.FACING, Direction.UP));
        p.set(cx - 5, f + 1, cz - 3, DeepThings.LOST.getDefaultState().with(DeepBlocks.Lost.KIND, 0).with(Properties.HORIZONTAL_FACING, Direction.EAST));
        p.set(cx, f + 4, cz - 1, Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true));
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 0; z++) {
                p.set(cx + x, f + 1, cz + z, Math.abs(x) == 2 || z != -1 ? Blocks.BLUE_CARPET : Blocks.LIGHT_BLUE_CARPET);
            }
        }
        // the dream on the porch
        p.set(cx + 5, f + 1, cz - 6, DeepThings.ANCHOR.getDefaultState().with(Anchor.FACING, Direction.NORTH));
        for (int y = 2; y <= 3; y++) {
            p.set(cx + 5, f + y, cz - 6, tether(Tether.ALONE));
        }
        p.set(cx + 5, f + 4, cz - 6, DeepThings.DREAM.getDefaultState().with(Dream.KIND, 5));
        p.set(cx - 5, f + 1, cz - 6, DeepThings.SHIP_WHEEL.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.NORTH));
    }

    // ---- what comes of it
    /** One has listened to a dream: the first of its kind in this sleep gives back a little of one's own. */
    public static void heard(ServerPlayerEntity player, int kind) {
        Diver diver = Diver.of(player);
        if ((diver.heard >> kind & 1) != 0) {
            return;
        }
        diver.heard |= 1 << kind;
        Memory.give(player, DREAM_GIVES);
        Diver.log(player, "deep_anchors");
        if (Integer.bitCount(diver.heard & (1 << Dream.KINDS) - 1) == Dream.KINDS) {
            DeepDeeds.give(player, "dreams");
        }
    }

    /** A crab has let go of the anchor it carried: it lies there on its side, holding nothing, till a dream is brought to it. */
    public static void leave(ServerWorld world, Ocean ocean, BlockPos about) {
        for (int r = 0; r <= 3; r++) {
            for (BlockPos p : BlockPos.iterateOutwards(about, r, 3, r)) {
                BlockPos under = p.down();
                if (world.getBlockState(p).isOf(Blocks.AIR) && world.getBlockState(under).isSideSolidFullSquare(world, under, Direction.UP) && world.getBlockState(p.up()).isOf(Blocks.AIR)) {
                    world.setBlockState(p, DeepThings.ANCHOR.getDefaultState().with(Anchor.FACING, Direction.fromHorizontal(world.getRandom().nextInt(4))).with(Anchor.LIES, true).with(Anchor.FREE, true));
                    ocean.anchor = p.toImmutable();
                    Ocean.dirty();
                    return;
                }
            }
        }
    }

    /** The ferrywoman's dream is on its chain again: she sleeps, and whoever brought it, and whoever was there, has the gift of the Forest. */
    public static void moored(ServerWorld world, Ocean ocean, BlockPos at, ServerPlayerEntity by) {
        ocean.moored = at.toImmutable();
        ocean.anchor = null;
        Ocean.dirty();
        BlockState anchor = world.getBlockState(at);
        if (anchor.isOf(DeepThings.ANCHOR)) {
            world.setBlockState(at, anchor.with(Anchor.LIES, false).with(Anchor.FREE, false));
        }
        world.playSound(null, at.up(12), DeepSounds.DREAMS[Dream.HERS], net.minecraft.sound.SoundCategory.BLOCKS, 2.0F, 1.0F);
        for (ServerPlayerEntity p : Deep.company(world, ocean)) {
            if (p == by || p.getBlockPos().isWithinDistance(at, 40.0)) {
                Diver.log(p, "deep_anchors");
                Diver.of(p).done(p, LAYER);
            }
        }
    }

    /** Whose names stand in the book: the owner's of this ocean, and whether the ferrywoman's dream is back on its chain. */
    public static Kept kept(ServerPlayerEntity reader, BlockPos at) {
        Ocean ocean = Ocean.at(at.getX());
        boolean deep = Deep.is(reader.getWorld()) && ocean != null;
        return new Kept(deep ? ocean.name : reader.getGameProfile().getName(), deep && ocean.moored != null);
    }

    public record Kept(String owner, boolean moored) {
    }
}
