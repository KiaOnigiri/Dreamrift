package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.block.PlaneBlocks.Glaze;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Snapshot;
import com.windykindy49.dreamrift.deep.block.DeepBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.PillarBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.enums.BedPart;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.block.enums.SlabType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.math.Direction;

/** What stands in the deep: the pier over the water, the wreck in the meadows, the Street with its houses, the bones of the whales. Told from the chain: dx, y, dz. */
public final class DeepBuild {
    private DeepBuild() {
    }

    public interface Canvas {
        void lay(int x, int y, int z, BlockState state);

        BlockEntity entity(int x, int y, int z);

        BlockState look(int x, int y, int z);
    }

    public interface How {
        void lay(Pen p);
    }

    /** Something built, and the box it stays in. */
    public record Piece(String name, int layer, int x0, int z0, int x1, int z1, How how) {
    }

    /** Lays blocks told from the chain. */
    public static final class Pen {
        private final Canvas c;
        private final int ox, oz;

        /** The sheet itself, for whoever reckons with the world and not from the chain. */
        Canvas canvas() {
            return this.c;
        }

        /** Whether the houses are to be as they were laid at first, with nothing about their windows. */
        final boolean bare;
        /** What this pen has laid since it was taken up, wherever: of the sheet itself one sees only as far as the edge of the chunk. */
        private final java.util.Map<Long, BlockState> laid;

        public Pen(Canvas c, int ox, int oz) {
            this(c, ox, oz, false);
        }

        Pen(Canvas c, int ox, int oz, boolean bare) {
            this(c, ox, oz, bare, null);
        }

        private Pen(Canvas c, int ox, int oz, boolean bare, java.util.Map<Long, BlockState> laid) {
            this.c = c;
            this.ox = ox;
            this.oz = oz;
            this.bare = bare;
            this.laid = laid;
        }

        /** The same pen, but from now on it remembers what it lays. */
        Pen remembering() {
            return new Pen(this.c, this.ox, this.oz, this.bare, new java.util.HashMap<>());
        }

        /** What this pen has laid here; water, if nothing. */
        BlockState known(int x, int y, int z) {
            return this.laid.getOrDefault(net.minecraft.util.math.BlockPos.asLong(x, y, z), WATER);
        }

        public void set(int x, int y, int z, BlockState s) {
            this.c.lay(this.ox + x, y, this.oz + z, s);
            if (this.laid != null) {
                this.laid.put(net.minecraft.util.math.BlockPos.asLong(x, y, z), s);
            }
        }

        public void set(int x, int y, int z, Block b) {
            this.set(x, y, z, b.getDefaultState());
        }

        public void fill(int x0, int y0, int z0, int x1, int y1, int z1, BlockState s) {
            for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) {
                for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) {
                    for (int y = y0; y <= y1; y++) {
                        this.set(x, y, z, s);
                    }
                }
            }
        }

        public BlockEntity entity(int x, int y, int z) {
            return this.c.entity(this.ox + x, y, this.oz + z);
        }

        public BlockState look(int x, int y, int z) {
            return this.c.look(this.ox + x, y, this.oz + z);
        }

        void chest(int x, int y, int z, Direction facing, String table, long seed) {
            this.set(x, y, z, Blocks.CHEST.getDefaultState().with(ChestBlock.FACING, facing));
            if (this.entity(x, y, z) instanceof LootableContainerBlockEntity chest) {
                chest.setLootTable(Dreamrift.id("chests/" + table), seed);
            }
        }

        void sign(int x, int y, int z, Direction facing, Text... lines) {
            this.set(x, y, z, Blocks.DARK_OAK_WALL_SIGN.getDefaultState().with(WallSignBlock.FACING, facing));
            if (this.entity(x, y, z) instanceof SignBlockEntity sign) {
                net.minecraft.block.entity.SignText t = sign.getFrontText();
                for (int i = 0; i < lines.length; i++) {
                    t = t.withMessage(i + 1, lines[i]);
                }
                // (it stands in no world yet, so it is written as if read from a file)
                NbtCompound n = new NbtCompound();
                net.minecraft.block.entity.SignText.CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, t.withColor(net.minecraft.util.DyeColor.YELLOW).withGlowing(true)).result().ifPresent(e -> n.put("front_text", e));
                n.putBoolean("is_waxed", true);
                sign.readNbt(n);
            }
        }
    }

    public static final BlockState WATER = Blocks.AIR.getDefaultState(), DRY = Blocks.CAVE_AIR.getDefaultState();

    static BlockState stair(Block b, Direction rises, boolean hanging) {
        return b.getDefaultState().with(StairsBlock.FACING, rises).with(StairsBlock.HALF, hanging ? BlockHalf.TOP : BlockHalf.BOTTOM);
    }

    static BlockState slab(Block b, boolean top) {
        return b.getDefaultState().with(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
    }

    static BlockState along(Block b, Direction.Axis axis) {
        return b.getDefaultState().with(PillarBlock.AXIS, axis);
    }

    // ---- the ground, and what grows and lies on it
    /** What the ground of a layer is made of, under whatever grows on it. */
    static Block soil(int layer) {
        return switch (layer) {
            case 2 -> DeepThings.PALE_SILT;
            case 3 -> DeepThings.SILVER_SILT;
            case 4 -> DeepThings.BLACK_SILT;
            default -> DeepThings.SILT;
        };
    }

    static void ground(Canvas c, long seed, int layer, int x, int z, int dx, int dz) {
        int[] g = DeepField.ground(seed, layer, dx, dz);
        if (g == null) {
            return;
        }
        int top = g[0], under = g[1];
        BlockState soil = soil(layer).getDefaultState(), skin = layer == 0 ? DeepThings.SOD.getDefaultState() : soil, rock = layer == 4 ? soil : DeepThings.SHELLSTONE.getDefaultState();
        int deepSoil = 2 + (int)(DeepField.noise(seed + 31, dx / 6.0, dz / 6.0) * 3.0);
        for (int y = under; y <= top; y++) {
            c.lay(x, y, z, y == top ? skin : y > top - deepSoil ? soil : rock);
        }
        if (layer == 4) {
            // nothing grows there, and nothing lies there that has not been put there
            return;
        }
        if (layer == 3) {
            Anchorage.ground(c, seed, x, z, dx, dz, top, under);
            return;
        }
        // roots and beards of weed hang from the underside
        if (layer < 2 && DeepField.chance(seed + 33 + layer, dx, dz) < 0.05) {
            int long_ = 2 + (int)(DeepField.chance(seed + 34, dx, dz) * 9.0);
            for (int i = 1; i <= long_; i++) {
                c.lay(x, under - i, z, DeepThings.RIBBON.getDefaultState());
            }
        }
        double p = DeepField.chance(seed + 41 + layer, dx, dz), field = DeepField.noise(seed + 43 + layer, dx / 11.0, dz / 11.0);
        boolean edge = Math.sqrt(dx * dx + dz * dz) < DeepField.SHAFT[layer] + 7;
        if (layer == 1 && (Math.abs(dz - DeepField.street(dx)) < 19 && Math.abs(dx) < 136 || dx * dx + dz * dz < 24 * 24) || layer == 1 && Math.abs(dz - DeepField.street(dx)) < 24 && Math.abs(dx) < 140 && p > 0.02) {
            return;
        }
        if (layer == 0) {
            if (p < 0.0007 && !edge) {
                c.lay(x, top + 1, z, DeepThings.LOST.getDefaultState().with(DeepBlocks.Lost.KIND, (int)(DeepField.chance(seed + 47, dx, dz) * 3.0)).with(Properties.HORIZONTAL_FACING, facing(seed, dx, dz)));
            } else if (p < 0.0013 && !edge) {
                c.lay(x, top + 1, z, DeepThings.CLAM.getDefaultState().with(Properties.HORIZONTAL_FACING, facing(seed, dx, dz)));
            } else if (p > 1.0 - 0.06 * field) {
                ribbon(c, x, top + 1, z, 2 + (int)(DeepField.chance(seed + 48, dx, dz) * 7.0));
            } else if (p < 0.12 + field * 0.55) {
                c.lay(x, top + 1, z, DeepThings.GRASS.getDefaultState().with(DeepBlocks.Grass.AGE, field > 0.62 ? 3 : field > 0.4 ? 2 : 1));
            }
        } else if (layer == 1) {
            if (p < 0.0008) {
                c.lay(x, top + 1, z, DeepThings.LOST.getDefaultState().with(DeepBlocks.Lost.KIND, 3).with(Properties.HORIZONTAL_FACING, facing(seed, dx, dz)));
            } else if (p < 0.0012) {
                c.lay(x, top + 1, z, DeepThings.CLAM.getDefaultState().with(Properties.HORIZONTAL_FACING, facing(seed, dx, dz)));
            } else if (p < 0.05 * field + 0.01) {
                c.lay(x, top + 1, z, DeepThings.GRASS.getDefaultState().with(DeepBlocks.Grass.AGE, 1));
            } else if (p > 1.0 - 0.012 * field) {
                ribbon(c, x, top + 1, z, 2 + (int)(DeepField.chance(seed + 48, dx, dz) * 5.0));
            }
        } else {
            if (p < 0.0007) {
                c.lay(x, top + 1, z, DeepThings.CLAM.getDefaultState().with(Properties.HORIZONTAL_FACING, facing(seed, dx, dz)));
            } else if (p < 0.0030) {
                int h = 1 + (int)(DeepField.chance(seed + 49, dx, dz) * 2.4);
                for (int i = 0; i < h; i++) {
                    c.lay(x, top + 1 + i, z, along(Blocks.BONE_BLOCK, Direction.Axis.Y));
                }
            } else if (p < 0.0034) {
                c.lay(x, top + 1, z, DeepThings.LOST.getDefaultState().with(DeepBlocks.Lost.KIND, 3).with(Properties.HORIZONTAL_FACING, facing(seed, dx, dz)));
            } else if (p > 1.0 - 0.03 * Math.max(0.0, field - 0.45)) {
                c.lay(x, top + 1, z, DeepThings.GRASS.getDefaultState().with(DeepBlocks.Grass.AGE, 2));
            }
        }
    }

    private static void ribbon(Canvas c, int x, int y, int z, int tall) {
        for (int i = 0; i < tall; i++) {
            c.lay(x, y + i, z, DeepThings.RIBBON.getDefaultState());
        }
    }

    static Direction facing(long seed, int dx, int dz) {
        return Direction.fromHorizontal((int)(DeepField.hash(seed + 53, dx, dz) & 3));
    }

    /** The small islands over the meadows: a cap of sod on a root of stone, weed hanging from it. */
    static void islets(Canvas c, long seed, double[][] all, int x, int z, int dx, int dz) {
        for (int i = 0; i < all.length; i++) {
            double[] o = all[i];
            double ex = dx - o[0], ez = dz - o[1], r = Math.sqrt(ex * ex + ez * ez) + (DeepField.noise(seed + 61 + i, dx / 3.5, dz / 3.5) - 0.5) * 3.0;
            if (r > o[3]) {
                continue;
            }
            double in = 1.0 - r / o[3];
            int top = (int)Math.round(o[2] + in * 1.6), under = (int)Math.round(o[2] - 1.0 - in * o[3] * 1.15 - DeepField.chance(seed + 62, dx, dz) * 1.4);
            for (int y = under; y <= top; y++) {
                c.lay(x, y, z, y == top ? DeepThings.SOD.getDefaultState() : y > top - 2 ? DeepThings.SILT.getDefaultState() : DeepThings.SHELLSTONE.getDefaultState());
            }
            double p = DeepField.chance(seed + 63, dx, dz);
            if (p < 0.03 && in > 0.25) {
                c.lay(x, top + 1, z, DeepThings.LOST.getDefaultState().with(DeepBlocks.Lost.KIND, (int)(DeepField.chance(seed + 47, dx, dz) * 3.0)).with(Properties.HORIZONTAL_FACING, facing(seed, dx, dz)));
            } else if (p < 0.55) {
                c.lay(x, top + 1, z, DeepThings.GRASS.getDefaultState().with(DeepBlocks.Grass.AGE, 3));
            } else if (p > 0.95) {
                ribbon(c, x, top + 1, z, 2 + (int)(DeepField.chance(seed + 48, dx, dz) * 4.0));
            }
            if (DeepField.chance(seed + 64, dx, dz) < 0.16) {
                for (int k = 1; k <= 2 + (int)(DeepField.chance(seed + 65, dx, dz) * 6.0); k++) {
                    c.lay(x, under - k, z, DeepThings.RIBBON.getDefaultState());
                }
            }
        }
    }

    // ---- the plan
    /** The four corners of the Street where a diver without a name stands; where the umbrella lies; where the whale lies. Told from the chain. */
    public static int[][] divers() {
        return new int[][]{{34, DeepField.street(34)}, {-44, DeepField.street(-44)}, {92, DeepField.street(92)}, {-104, DeepField.street(-104)}};
    }

    /** The wreck in the meadows: {dx, dz, top of the ground}. It reaches so far to each side of that. */
    public static int[] wreck(long seed) {
        return DeepField.nearGround(seed, 0, -70 - (int)(DeepField.chance(seed + 82, 1, 1) * 20.0), 40 - (int)(DeepField.chance(seed + 82, 2, 1) * 80.0));
    }

    public static final int WRECK_X = 16, WRECK_Z = 8;
    /** Where a place of the dreamer's own stands in the meadows, and how far it reaches. */
    public static final int OWN_X = 58, OWN_Z = -64, OWN = 9;

    /** Whether here, or within so many blocks, there stands already what was laid in the meadows first: whatever comes after looks for another spot. */
    private static boolean taken(long seed, int[] at, int room) {
        int[] w = wreck(seed);
        return Math.abs(at[0] - w[0]) <= WRECK_X + room && Math.abs(at[1] - w[1]) <= WRECK_Z + room || Math.abs(at[0] - OWN_X) <= OWN + room && Math.abs(at[1] - OWN_Z) <= OWN + room;
    }

    public static int[] umbrella(long seed) {
        for (int turn = 0; ; turn++) {
            long s = seed + 81 + turn * 17L;
            double a = DeepField.chance(s, 1, 1) * Math.PI * 2.0, far = 62.0 + DeepField.chance(s, 2, 1) * 30.0;
            int[] at = DeepField.nearGround(seed, 0, (int)(Math.cos(a) * far), (int)(Math.sin(a) * far));
            if (turn > 60 || !taken(seed, at, 5)) {
                return at;
            }
        }
    }

    public static final int WHALE_X = -52, WHALE_Z = 44;
    /** The skeletons of the Graveyard: dx, dz, how they are turned, how long and how thick they are. */
    private static final double[][] SKELETONS = {{58, -46, 0.5, 40, 8.5}, {64, 62, 2.4, 34, 7.0}, {-86, -58, 3.7, 46, 9.5}, {-14, -104, 1.7, 28, 6.0}, {118, 6, 1.2, 30, 6.5}};
    /** How many things too big for hands lie in each layer. */
    public static final int FINDS = 3, FIND_LAYERS = 4;

    /** Where one of them lies: a third of the way round from the last, some way off from the chain; {dx, dz, top of the ground}. On the Street behind the houses. */
    public static int[] find(long seed, int layer, int i) {
        for (int turn = 0; ; turn++) {
            long s = seed + 811 + layer * 97 + turn * 13;
            double a = (i + 0.15 + DeepField.chance(s, i, 1) * 0.7) * Math.PI * 2.0 / FINDS + layer, far = 40.0 + DeepField.chance(s, i, 2) * 48.0;
            int dx = (int)(Math.cos(a) * far), dz = (int)(Math.sin(a) * far);
            if (layer == 1) {
                int mid = DeepField.street(dx);
                dz = mid + (dz >= mid ? 1 : -1) * (32 + (int)(DeepField.chance(s, i, 3) * 26.0));
            }
            int[] at = DeepField.nearGround(seed, layer, dx, dz);
            boolean taken = false;
            if (layer == 0) {
                int[] u = umbrella(seed);
                taken = taken(seed, at, 6) || Math.abs(at[0] - u[0]) < 9 && Math.abs(at[1] - u[1]) < 9;
            } else if (layer == 2) {
                taken = Math.hypot(at[0] - WHALE_X, at[1] - WHALE_Z) < 24.0;
                for (double[] w : SKELETONS) {
                    taken |= Math.hypot(at[0] - w[0], at[1] - w[1]) < w[3] / 2.0 + 6.0;
                }
            } else if (layer == 3) {
                taken = Anchorage.taken(at[0], at[1], 6);
            }
            int[] g = DeepField.ground(seed, layer, at[0] + 2, at[1]), h = DeepField.ground(seed, layer, at[0] - 2, at[1]);
            if (turn > 60 || !taken && g != null && h != null && Math.abs(g[0] - at[2]) < 3 && Math.abs(h[0] - at[2]) < 3) {
                return at;
            }
        }
    }

    /** A thing that went down with its ship, or with somebody's house, and what lay by it. */
    static void sunk(Pen p, long seed, int layer, int i, int[] at) {
        // somewhere behind the houses of the Street there is always a piano
        Block[] kinds = {DeepThings.SHIP_BELL, DeepThings.FIGUREHEAD, DeepThings.SHIP_WHEEL, DeepThings.TALL_CLOCK, DeepThings.PIANO};
        boolean piano = layer == 1 && i == 0;
        Block what = kinds[piano ? 4 : layer == 1 ? 3 - i % 2 * (int)(1 + DeepField.chance(seed + 821, i, 1) * 2.0) : (int)(DeepField.chance(seed + 822 + layer, i, 1) * 3.0 + i) % 3];
        BlockState bed = (layer == 0 ? DeepThings.SOD : soil(layer)).getDefaultState();
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int[] g = DeepField.ground(seed, layer, at[0] + dx, at[1] + dz);
                double r = Math.hypot(dx, dz), c = DeepField.chance(seed + 823 + i, dx, dz);
                if (g == null || r > 3.3) {
                    continue;
                }
                // a hollow it has made for itself, planks about it
                for (int y = Math.min(g[0], at[2]) + 1; y <= at[2] + 3; y++) {
                    p.set(at[0] + dx, y, at[1] + dz, WATER);
                }
                for (int y = g[0] + 1; y <= at[2]; y++) {
                    p.set(at[0] + dx, y, at[1] + dz, bed);
                }
                if (piano && (r < 2.6 || r < 3.4 && c < 0.5)) {
                    // it stands on what is left of a drawing-room floor
                    p.set(at[0] + dx, at[2], at[1] + dz, (dx + dz & 1) == 0 ? Blocks.SPRUCE_PLANKS : Blocks.DARK_OAK_PLANKS);
                } else if (r < 1.2) {
                    p.set(at[0] + dx, at[2], at[1] + dz, layer == 1 ? DeepThings.SHELLSTONE_BRICKS.getDefaultState() : Blocks.SPRUCE_PLANKS.getDefaultState());
                } else if (r > 1.6 && c < 0.26) {
                    p.set(at[0] + dx, at[2] + 1, at[1] + dz, c < 0.07 ? Blocks.BARREL.getDefaultState() : c < 0.17 ? slab(Blocks.DARK_OAK_SLAB, false) : slab(Blocks.SPRUCE_SLAB, false));
                }
            }
        }
        Direction front = facing(seed + i, at[0], at[1]);
        p.set(at[0], at[2] + 1, at[1], what.getDefaultState().with(Properties.HORIZONTAL_FACING, front).with(DeepBlocks.Find.SUNK, true));
        p.set(at[0], at[2] + 2, at[1], WATER);
        if (piano) {
            // the chair stands as somebody pushed it back, and the candles have not burned down
            Direction treble = front.rotateYCounterclockwise();
            p.set(at[0] + front.getOffsetX(), at[2] + 1, at[1] + front.getOffsetZ(), stair(Blocks.DARK_OAK_STAIRS, front, false));
            int x = at[0] + treble.getOffsetX() * 2 + front.getOffsetX(), z = at[1] + treble.getOffsetZ() * 2 + front.getOffsetZ();
            p.set(x, at[2] + 1, z, Blocks.BARREL.getDefaultState().with(Properties.FACING, Direction.UP));
            p.set(x, at[2] + 2, z, Blocks.CANDLE.getDefaultState().with(Properties.CANDLES, 4).with(Properties.LIT, true));
        }
    }

    static List<Piece> plan(Ocean ocean) {
        long seed = ocean.seed;
        List<Piece> all = new ArrayList<>();
        all.add(new Piece("chain", -1, -1, -1, 1, 1, p -> {
            for (int y = Bed.CHAIN_ENDS; y < Deep.SURFACE + 11; y++) {
                p.set(0, y, 0, along(DeepThings.CHAIN, Direction.Axis.Y));
            }
        }));
        all.add(new Piece("pier", -1, -8, -16, DeepField.STAIR_FAR + 7, 12, DeepBuild::pier));
        // the wreck in the meadows, with an air pocket in its stern
        int[] w = wreck(seed);
        all.add(new Piece("wreck", 0, w[0] - WRECK_X, w[1] - WRECK_Z, w[0] + WRECK_X, w[1] + WRECK_Z, p -> wreck(p, w[0], w[2], w[1], seed)));
        int[] u = umbrella(seed);
        all.add(new Piece("umbrella", 0, u[0] - 3, u[1] - 3, u[0] + 3, u[1] + 3, p -> {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (dx * dx + dz * dz < 6) {
                        int[] g = DeepField.ground(seed, 0, u[0] + dx, u[1] + dz);
                        if (g != null) {
                            p.set(u[0] + dx, g[0] + 1, u[1] + dz, dx == 0 && dz == 0 ? DeepThings.LOST.getDefaultState().with(DeepBlocks.Lost.KIND, DeepBlocks.Lost.HERS) : WATER);
                        }
                    }
                }
            }
        }));
        for (int layer = 0; layer < FIND_LAYERS; layer++) {
            for (int i = 0; i < FINDS; i++) {
                int l = layer, n = i;
                int[] at = find(seed, layer, i);
                all.add(new Piece("find", l, at[0] - 4, at[1] - 4, at[0] + 4, at[1] + 4, p -> sunk(p, seed, l, n, at)));
            }
        }
        square(all, seed);
        street(all, ocean);
        bones(all, seed);
        Anchorage.plan(all, ocean);
        Stillness.plan(all, ocean);
        White.plan(all, ocean);
        Side.plan(all, ocean);
        // one place of the dreamer's own lies in the meadows, whole in its film
        if (ocean.places.size() > 3) {
            int[] at = DeepField.nearGround(seed, 0, OWN_X, OWN_Z);
            NbtCompound place = ocean.places.get(3);
            all.add(new Piece("place", 0, at[0] - OWN, at[1] - OWN, at[0] + OWN, at[1] + OWN, p -> keep(p, place, at[0], at[2] + 1, at[1], seed)));
        }
        return List.copyOf(all);
    }

    // ---- the pier
    static void pier(Pen pen) {
        Pen p = pen.remembering();
        int deck = Deep.SURFACE + 1;
        BlockState plank = Blocks.SPRUCE_PLANKS.getDefaultState(), log = along(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Y), rail = Blocks.SPRUCE_FENCE.getDefaultState();
        // boards, worn and uneven, on piles that go down out of sight
        for (int x = 4; x <= 38; x++) {
            for (int z = -3; z <= 3; z++) {
                long h = DeepField.hash(77L, x, z);
                boolean gone = Math.abs(z) == 3 && (h & 7) == 0;
                p.set(x, deck, z, gone ? DRY : (h >> 4 & 3) == 0 ? along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X) : plank);
            }
        }
        for (int x = 5; x <= 37; x += 8) {
            for (int z : new int[]{-3, 3}) {
                for (int y = deck - 26; y <= deck + 1; y++) {
                    p.set(x, y, z, log);
                }
                p.set(x, deck + 2, z, x % 16 == 5 ? DeepThings.LAMP.getDefaultState() : slab(Blocks.DARK_OAK_SLAB, false));
            }
        }
        for (int x = 14; x <= 36; x++) {
            if ((x - 5) % 8 != 0) {
                p.set(x, deck + 1, 3, rail.with(Properties.EAST, true).with(Properties.WEST, true));
            }
        }
        // the crane that holds the bell: two legs, a beam out over the water, the wheel the chain runs on
        for (int z : new int[]{-2, 2}) {
            for (int y = deck + 1; y <= deck + 9; y++) {
                p.set(6, y, z, DeepThings.PIPE.getDefaultState().with(PillarBlock.AXIS, Direction.Axis.Y));
            }
            p.set(6, deck + 1, z, DeepThings.BRASS_PLATING);
            for (int x = -1; x <= 8; x++) {
                p.set(x, deck + 9, z, DeepThings.PIPE.getDefaultState().with(PillarBlock.AXIS, Direction.Axis.X));
            }
            p.set(0, deck + 9, z, DeepThings.BRASS_PLATING);
        }
        for (int z = -1; z <= 1; z++) {
            p.set(0, deck + 9, z, DeepThings.BRASS_PLATING);
            p.set(6, deck + 9, z, DeepThings.BRASS_PLATING);
        }
        p.set(6, deck + 8, 0, Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true));
        // the ferrywoman's hut: boards and a tin roof, a window, a stove pipe, nets on the wall
        int x0 = 21, x1 = 28, z0 = -11, z1 = -4;
        p.fill(x0, deck, z0, x1, deck, z1, plank);
        for (int x = x0; x <= x1; x += 7) {
            for (int z = z0; z <= z1; z += 7) {
                p.fill(x, deck - 20, z, x, deck + 4, z, log);
            }
        }
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                boolean cx = x == x0 || x == x1, cz = z == z0 || z == z1;
                for (int y = deck + 1; y <= deck + 4; y++) {
                    if (cx && cz) {
                        continue;
                    }
                    p.set(x, y, z, cx || cz ? (y == deck + 1 ? Blocks.SPRUCE_PLANKS : Blocks.STRIPPED_SPRUCE_WOOD).getDefaultState() : DRY);
                }
            }
        }
        for (int i = 0; i <= 4; i++) {
            for (int x = x0 - 1; x <= x1 + 1; x++) {
                p.set(x, deck + 4 + i, z0 - 1 + i, stair(Blocks.CUT_COPPER_STAIRS, Direction.SOUTH, false));
                p.set(x, deck + 4 + i, z1 + 1 - i, stair(Blocks.CUT_COPPER_STAIRS, Direction.NORTH, false));
            }
            for (int z = z0 + i; z <= z1 - i; z++) {
                p.set(x0, deck + 4 + i, z, Blocks.STRIPPED_SPRUCE_WOOD);
                p.set(x1, deck + 4 + i, z, Blocks.STRIPPED_SPRUCE_WOOD);
            }
        }
        door(p, x0 + 3, deck + 1, z1, Direction.SOUTH, Blocks.SPRUCE_DOOR);
        p.fill(x1, deck + 2, z0 + 3, x1, deck + 3, z0 + 4, DeepThings.WINDOW.getDefaultState());
        p.fill(x0 + 5, deck + 2, z1, x0 + 6, deck + 3, z1, DeepThings.WINDOW.getDefaultState());
        p.set(x0 + 1, deck + 1, z0 + 1, Blocks.SMOKER.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.SOUTH).with(Properties.LIT, true));
        p.fill(x0 + 1, deck + 2, z0 + 1, x0 + 1, deck + 8, z0 + 1, DeepThings.PIPE.getDefaultState());
        p.set(x1 - 1, deck + 1, z0 + 1, Blocks.BARREL);
        p.set(x1 - 1, deck + 2, z0 + 1, Blocks.POTTED_FERN);
        p.set(x1 - 2, deck + 1, z0 + 1, Blocks.CRAFTING_TABLE);
        p.set(x0 + 3, deck + 1, z0 + 1, Blocks.CARTOGRAPHY_TABLE);
        p.set(x0 + 3, deck + 4, z0 + 3, Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true));
        p.set(x0 + 3, deck + 5, z0 + 3, along(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
        for (int z = z0 + 2; z <= z1 - 2; z++) {
            p.set(x0 + 3, deck + 5, z, along(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Z));
        }
        bed(p, x1 - 1, deck + 1, z1 - 2, Direction.SOUTH, Blocks.BLUE_BED);
        if (!p.bare) {
            // her windows: a shutter that she closes for the night and one she has given up on, a fern, a candle for whoever comes late
            Windows.Trim t = new Windows.Trim(Blocks.SPRUCE_SLAB, Blocks.SPRUCE_STAIRS, Blocks.CUT_COPPER_STAIRS, Blocks.STRIPPED_SPRUCE_LOG, Blocks.SPRUCE_TRAPDOOR);
            Windows.Opening south = new Windows.Opening(p, x0 + 5, deck + 2, z1, Direction.SOUTH, 2, 2, true), east = new Windows.Opening(p, x1, deck + 2, z0 + 3, Direction.EAST, 2, 2, true);
            for (Windows.Opening o : List.of(south, east)) {
                Windows.curtain(o, 3);
                Windows.sills(o, t, true);
                Windows.shutter(o, t.shutter(), -1, o == south ? 0 : 10);
                Windows.shutter(o, t.shutter(), 2, o == south ? 8 : 0);
            }
            Windows.stands(south, 0, Blocks.POTTED_FERN.getDefaultState());
            Windows.stands(east, 1, Blocks.CANDLE.getDefaultState().with(Properties.CANDLES, 2).with(Properties.LIT, true));
        }
        // things on the boards: coils of chain, crates, a bench
        p.set(16, deck + 1, -2, Blocks.BARREL.getDefaultState().with(Properties.FACING, Direction.UP));
        p.set(17, deck + 1, -2, Blocks.COMPOSTER);
        p.set(16, deck + 2, -2, Blocks.LANTERN);
        p.set(33, deck + 1, -2, stair(Blocks.SPRUCE_STAIRS, Direction.NORTH, false));
        p.set(34, deck + 1, -2, stair(Blocks.SPRUCE_STAIRS, Direction.NORTH, false));
        p.set(9, deck + 1, 2, along(DeepThings.CHAIN, Direction.Axis.X));
        p.set(10, deck + 1, 2, along(DeepThings.CHAIN, Direction.Axis.X));
        // the stair of light down which one came
        stairOfLight(p, 38, deck, DeepField.STAIR_FAR + 1, DeepField.STAIR_TOP - 2);
    }

    /** Steps of dense light from (x1, y1) down to (x0, y0), three wide; the light in them runs down to the boards, and falls where a step does. */
    static void stairOfLight(Pen p, int x0, int y0, int x1, int y1) {
        for (int x = x0 + 1; x <= x1 + 6; x++) {
            int y = Math.min(y1, y0 + (int)Math.round((double)(x - x0) * (y1 - y0) / (x1 - x0)));
            for (int z = -1; z <= 1; z++) {
                p.set(x, y, z, Glaze.towards(p.ox + x, p.oz + z, -1.0, 0.0));
                if (x <= x1 - 1) {
                    p.set(x, y - 1, z, Glaze.falling(p.ox + x, p.oz + z));
                }
            }
        }
    }

    static void door(Pen p, int x, int y, int z, Direction out, Block door) {
        BlockState s = door.getDefaultState().with(DoorBlock.FACING, out.getOpposite());
        p.set(x, y, z, s.with(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        p.set(x, y + 1, z, s.with(DoorBlock.HALF, DoubleBlockHalf.UPPER));
    }

    static void bed(Pen p, int x, int y, int z, Direction head, Block bed) {
        BlockState s = bed.getDefaultState().with(BedBlock.FACING, head);
        p.set(x, y, z, s.with(BedBlock.PART, BedPart.FOOT));
        p.set(x + head.getOffsetX(), y, z + head.getOffsetZ(), s.with(BedBlock.PART, BedPart.HEAD));
    }

    // ---- a wreck
    static void wreck(Pen p, int cx, int g, int cz, long seed) {
        BlockState rib = along(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Y), plank = Blocks.DARK_OAK_PLANKS.getDefaultState(), old = Blocks.SPRUCE_PLANKS.getDefaultState();
        for (int x = -14; x <= 14; x++) {
            double along = (x + 14) / 28.0, wide = 5.2 * Math.pow(Math.sin(Math.PI * Math.min(1.0, along * 0.86 + 0.10)), 0.55);
            int lift = (int)Math.round(Math.pow(Math.abs(x) / 14.0, 2.2) * 3.0) - (int)Math.round(x * 0.12);
            for (int z = -6; z <= 6; z++) {
                double off = Math.abs(z) / Math.max(0.6, wide);
                if (off > 1.12) {
                    continue;
                }
                int keel = (int)Math.round(off * off * 4.0);
                for (int y = keel; y <= 6 + (x > 8 ? 3 : 0); y++) {
                    boolean skin = y == keel || off > 0.86;
                    double hole = DeepField.noise(seed + 91, x / 3.0, (z + y) / 3.0);
                    if (skin) {
                        if (hole < (x > 5 ? 0.0 : 0.30) && y > keel) {
                            continue;
                        }
                        p.set(cx + x, g + y + lift, cz + z, x % 4 == 0 ? rib : hole > 0.6 ? old : plank);
                    } else if (x > 6) {
                        // the stern is whole and still has its air
                        p.set(cx + x, g + y + lift, cz + z, y == 5 || y == 9 || x == 7 ? plank : DRY);
                    } else {
                        p.set(cx + x, g + y + lift, cz + z, WATER);
                    }
                }
            }
        }
        for (int y = 5; y < 17; y++) {
            p.set(cx - 2, g + y - (y > 13 ? 1 : 0), cz + (y - 5) / 6, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Y));
        }
        for (int z = -4; z <= 5; z++) {
            p.set(cx - 2, g + 12, cz + z + 1, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z));
            if (z != 0 && DeepField.chance(seed + 92, z, 1) > 0.3) {
                p.set(cx - 2, g + 11, cz + z + 1, Blocks.WHITE_WOOL);
                p.set(cx - 2, g + 10, cz + z + 1, DeepField.chance(seed + 92, z, 2) > 0.5 ? Blocks.LIGHT_GRAY_WOOL.getDefaultState() : WATER);
            }
        }
        int l = (int)Math.round(Math.pow(10 / 14.0, 2.2) * 3.0) - 1;
        p.set(cx + 7, g + 1 + l + 1, cz, DeepThings.FILM);
        p.set(cx + 7, g + 1 + l + 2, cz, DeepThings.FILM);
        p.chest(cx + 11, g + 6 + l, cz, Direction.WEST, "deep_wreck", seed + 5);
        p.set(cx + 10, g + 9 + l - 1, cz + 1, Blocks.SOUL_LANTERN);
        p.set(cx + 9, g + 2 + l, cz - 1, Blocks.BARREL);
        p.set(cx + 9, g + 2 + l, cz + 1, DeepThings.LOST.getDefaultState().with(DeepBlocks.Lost.KIND, 1));
    }

    // ---- the square and the Street
    static void square(List<Piece> all, long seed) {
        int g = DeepField.GROUND[1];
        all.add(new Piece("square", 1, -23, -23, 23, 23, p -> {
            for (int x = -22; x <= 22; x++) {
                for (int z = -22; z <= 22; z++) {
                    double r = Math.sqrt(x * x + z * z);
                    if (r > 22.4 || r < 9.6) {
                        continue;
                    }
                    p.set(x, g - 1, z, DeepThings.SHELLSTONE);
                    p.set(x, g, z, r < 11.6 ? DeepThings.BRASS_PLATING.getDefaultState() : paving(seed, x, z));
                    for (int y = g + 1; y < g + 6; y++) {
                        p.set(x, y, z, WATER);
                    }
                    if (r >= 10.6 && r < 11.6) {
                        p.set(x, g + 1, z, Blocks.POLISHED_DEEPSLATE_WALL.getDefaultState());
                    }
                }
            }
            for (int k = 0; k < 8; k++) {
                double a = k * Math.PI / 4.0 + Math.PI / 8.0;
                lamppost(p, (int)Math.round(Math.cos(a) * 18.0), g, (int)Math.round(Math.sin(a) * 18.0));
            }
            for (int[] b : new int[][]{{0, 15, 0}, {0, -15, 2}, {15, 9, 1}, {-15, 9, 3}}) {
                Direction back = b[2] == 0 ? Direction.SOUTH : b[2] == 2 ? Direction.NORTH : b[2] == 1 ? Direction.EAST : Direction.WEST;
                for (int i = -1; i <= 1; i++) {
                    p.set(b[0] + (back.getAxis() == Direction.Axis.Z ? i : 0), g + 1, b[1] + (back.getAxis() == Direction.Axis.X ? i : 0), stair(Blocks.DARK_OAK_STAIRS, back, false));
                }
            }
        }));
    }

    private static BlockState paving(long seed, int x, int z) {
        double c = DeepField.chance(seed + 101, x, z);
        return (c < 0.55 ? Blocks.DEEPSLATE_BRICKS : c < 0.75 ? Blocks.CRACKED_DEEPSLATE_BRICKS : c < 0.93 ? Blocks.COBBLED_DEEPSLATE : DeepThings.SHELLSTONE_BRICKS).getDefaultState();
    }

    static void lamppost(Pen p, int x, int g, int z) {
        p.set(x, g + 1, z, DeepThings.BRASS_PLATING);
        for (int y = g + 2; y <= g + 5; y++) {
            p.set(x, y, z, DeepThings.PIPE.getDefaultState());
        }
        p.set(x, g + 6, z, DeepThings.LAMP);
        p.set(x, g + 7, z, slab(Blocks.DARK_OAK_SLAB, false));
    }

    /** Where the ground of the station begins, at the east end of the Street. */
    private static final int STATION = 118;

    static void street(List<Piece> all, Ocean ocean) {
        long seed = ocean.seed;
        int g = DeepField.GROUND[1];
        // the roadway, laid in lengths so that no piece reaches far
        for (int k = -9; k < 9; k++) {
            int a = k * 15, b = a + 14;
            all.add(new Piece("road", 1, a, -16, b, 16, p -> {
                for (int x = a; x <= b; x++) {
                    if (Math.abs(x) < 20 || Math.abs(x) > 128) {
                        continue;
                    }
                    int mid = DeepField.street(x);
                    for (int z = mid - 6; z <= mid + 6; z++) {
                        boolean kerb = Math.abs(z - mid) >= 4;
                        p.set(x, g - 1, z, DeepThings.SHELLSTONE);
                        p.set(x, g, z, Math.abs(z - mid) == 4 ? Blocks.POLISHED_DEEPSLATE.getDefaultState() : kerb ? Blocks.DEEPSLATE_TILES.getDefaultState() : paving(seed, x, z));
                        for (int y = g + 1; y < g + 7; y++) {
                            p.set(x, y, z, WATER);
                        }
                    }
                    p.set(x, g, mid - 1, DeepThings.PIPE.getDefaultState().with(PillarBlock.AXIS, Direction.Axis.X));
                    p.set(x, g, mid + 1, DeepThings.PIPE.getDefaultState().with(PillarBlock.AXIS, Direction.Axis.X));
                    if (Math.floorMod(x, 18) == 4) {
                        lamppost(p, x, g, mid + 4);
                    }
                    if (Math.floorMod(x, 18) == 13) {
                        lamppost(p, x, g, mid - 4);
                    }
                }
                for (int side = -1; side <= 1; side += 2) {
                    int x = a + 6 + (side > 0 ? 3 : 0);
                    if (Math.abs(x) > 26 && Math.abs(x) < 112) {
                        trifle(p, x, g, DeepField.street(x), side, DeepField.hash(seed + 117, x, side) >>> 9);
                    }
                }
            }));
        }
        // houses on both sides, shoulder to shoulder, each a little unlike the next; the third or fourth on a side is a place of the dreamer's own
        int own = 0, number = 0;
        for (int wing : new int[]{1, -1}) {
            for (int side : new int[]{1, -1}) {
                int at = 27;
                for (int i = 0; at < 116; i++) {
                    long h = DeepField.hash(seed + 111, wing * (i + 1), side);
                    int wide = 9 + (int)(h >>> 3 & 3) + (int)(h >>> 7 & 1), far = 9 + (int)(h >>> 9 & 1) * 2, floors = 2 + ((h >>> 13 & 3) == 0 ? 1 : 0);
                    boolean mine = i == 2 + (side > 0 ? 0 : 1) && own < Math.min(3, ocean.places.size());
                    if (mine) {
                        wide = 17;
                    }
                    if (wing > 0) {
                        // in the east the station ends the Street: the last house takes what room there is before it
                        int left = STATION - 1 - at;
                        if (left < wide) {
                            break;
                        }
                        if (!mine && left - wide < 11) {
                            wide = Math.min(13, left);
                        }
                    }
                    int x0 = wing > 0 ? at : -at - wide + 1, mid = middle(x0, wide), front = mid + side * 7;
                    number++;
                    if (mine) {
                        NbtCompound place = ocean.places.get(own++);
                        int cz = front + side * 8;
                        all.add(new Piece("place", 1, x0 - 1, Math.min(cz - 9, front), x0 + 18, Math.max(cz + 9, front), p -> keep(p, place, x0 + 8, g + 1, cz, seed)));
                    } else {
                        int w = wide, n = 13 * number % 97 + 1;
                        all.add(new Piece("house", 1, x0 - 1, Math.min(front - 2, front + side * far) - 1, x0 + w, Math.max(front + 2, front + side * far) + 1, p -> house(p, x0, g, front, side, w, far, floors, h, n)));
                    }
                    at += wide + 1 + (int)(h >>> 17 & 1);
                }
            }
        }
        all.add(new Piece("tram", 1, 52, DeepField.street(58) - 3, 66, DeepField.street(58) + 3, p -> tram(p, 53, g, DeepField.street(58))));
        all.add(new Piece("station", 1, STATION, DeepField.street(124) - 12, 136, DeepField.street(124) + 12, p -> station(p, 120, g, DeepField.street(124), seed)));
    }

    /** Houses stand along the line the Street takes by their middle. */
    private static int middle(int x0, int wide) {
        return DeepField.street(x0 + wide / 2);
    }

    private static final Block[][] WALLS = {
        {Blocks.BRICKS, Blocks.DARK_OAK_LOG, Blocks.STONE_BRICKS, Blocks.DEEPSLATE_TILE_STAIRS, Blocks.DEEPSLATE_TILES, Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_DOOR},
        {Blocks.WHITE_TERRACOTTA, Blocks.STRIPPED_DARK_OAK_LOG, Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_STAIRS, Blocks.DARK_OAK_PLANKS, Blocks.OAK_PLANKS, Blocks.OAK_STAIRS, Blocks.DARK_OAK_DOOR},
        {Blocks.MUD_BRICKS, Blocks.SPRUCE_LOG, Blocks.PACKED_MUD, Blocks.BRICK_STAIRS, Blocks.BRICKS, Blocks.BIRCH_PLANKS, Blocks.BIRCH_STAIRS, Blocks.OAK_DOOR},
        {Blocks.CYAN_TERRACOTTA, Blocks.STRIPPED_SPRUCE_LOG, Blocks.STONE_BRICKS, Blocks.DARK_PRISMARINE_STAIRS, Blocks.DARK_PRISMARINE, Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_STAIRS, Blocks.SPRUCE_DOOR},
        {Blocks.STONE_BRICKS, Blocks.POLISHED_ANDESITE, Blocks.ANDESITE, Blocks.DEEPSLATE_BRICK_STAIRS, Blocks.DEEPSLATE_BRICKS, Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_STAIRS, Blocks.DARK_OAK_DOOR},
        {Blocks.LIGHT_GRAY_TERRACOTTA, Blocks.DARK_OAK_LOG, Blocks.BRICKS, Blocks.MUD_BRICK_STAIRS, Blocks.MUD_BRICKS, Blocks.OAK_PLANKS, Blocks.OAK_STAIRS, Blocks.OAK_DOOR}};
    private static final Block[] CARPETS = {Blocks.RED_CARPET, Blocks.BLUE_CARPET, Blocks.GREEN_CARPET, Blocks.PURPLE_CARPET, Blocks.BROWN_CARPET, Blocks.CYAN_CARPET};
    private static final Block[] BEDS = {Blocks.RED_BED, Blocks.BLUE_BED, Blocks.GREEN_BED, Blocks.PURPLE_BED, Blocks.WHITE_BED, Blocks.CYAN_BED};

    /** A house of the Street: lights in its windows, air in its rooms, the table laid, and no one in. */
    static void house(Pen pen, int x0, int g, int front, int s, int w, int d, int floors, long h, int number) {
        Pen p = pen.remembering();
        Block[] m = WALLS[(int)Math.floorMod(h >>> 21, (long)WALLS.length)];
        BlockState wall = m[0].getDefaultState(), beam = m[1].getDefaultState(), base = m[2].getDefaultState(), floor = m[5].getDefaultState();
        Direction out = s > 0 ? Direction.NORTH : Direction.SOUTH, in = out.getOpposite();
        int doorAt = 2 + (int)(h >>> 25 & 1) * (w - 5), high = floors * 5;
        for (int u = 0; u < w; u++) {
            for (int v = 0; v < d; v++) {
                int x = x0 + u, z = front + s * v;
                boolean side = u == 0 || u == w - 1, face = v == 0 || v == d - 1, corner = side && face;
                p.set(x, g - 1, z, DeepThings.SHELLSTONE);
                p.set(x, g, z, side || face ? base : floor);
                for (int y = 1; y <= high; y++) {
                    boolean storey = y % 5 == 0;
                    BlockState what = corner ? beam : side || face ? storey ? beam.contains(PillarBlock.AXIS) ? beam.with(PillarBlock.AXIS, side ? Direction.Axis.Z : Direction.Axis.X) : beam : y == 1 ? base : wall : storey && y < high ? floor : DRY;
                    p.set(x, g + y, z, what);
                }
            }
        }
        // the roof: a ridge along the Street, eaves over the walls, gables filled in
        int half = (d + 1) / 2;
        for (int i = 0; i <= half; i++) {
            for (int u = -1; u <= w; u++) {
                int a = front + s * (-1 + i), b = front + s * (d - i), y = g + high + i;
                p.set(x0 + u, y, a, stair(m[3], in, false));
                p.set(x0 + u, y, b, stair(m[3], out, false));
                if (a == b || i == half) {
                    p.set(x0 + u, y, a, m[4]);
                }
                if ((u == 0 || u == w - 1) && i > 0) {
                    for (int z = Math.min(a, b) + 1; z < Math.max(a, b); z++) {
                        p.set(x0 + u, y, z, wall);
                    }
                } else if (u > 0 && u < w - 1 && i > 0) {
                    for (int z = Math.min(a, b) + 1; z < Math.max(a, b); z++) {
                        p.set(x0 + u, y, z, DRY);
                    }
                }
            }
        }
        p.set(x0, g + high + 2, front + s * (d / 2), DeepThings.WINDOW);
        p.set(x0 + w - 1, g + high + 2, front + s * (d / 2), DeepThings.WINDOW);
        int cx = x0 + (h >>> 27 & 1) * (w - 3) > x0 + 1 ? x0 + w - 2 : x0 + 1;
        for (int y = g + high + 1; y <= g + high + half + 2; y++) {
            p.set(cx, y, front + s * (d - 3), Blocks.BRICKS);
        }
        // the front: a door on a step, a lamp over it, the number; windows with boxes of weed under them
        door(p, x0 + doorAt, g + 1, front, out, m[7]);
        p.set(x0 + doorAt, g, front - s, slab(Blocks.POLISHED_DEEPSLATE_SLAB, true));
        p.set(x0 + doorAt, g + 3, front - s, DeepThings.LAMP.getDefaultState().with(DeepBlocks.Lamp.SMALL, true));
        p.sign(x0 + doorAt + 1, g + 2, front - s, out, Text.translatable("sign.dreamrift.deep.street"), Text.translatable("sign.dreamrift.deep.number", number));
        for (int f = 0; f < floors; f++) {
            for (int u = 2; u < w - 2; u++) {
                if (!windowed(f, u, doorAt)) {
                    continue;
                }
                boolean dark = (DeepField.hash(h, f, u / 3) & 7) == 0;
                for (int y = 2; y <= 3; y++) {
                    p.set(x0 + u, g + f * 5 + y, front, dark ? Blocks.GRAY_STAINED_GLASS : DeepThings.WINDOW);
                    p.set(x0 + u, g + f * 5 + y, front + s * (d - 1), dark || u % 2 == 0 ? wall.getBlock() : DeepThings.WINDOW);
                }
                if (f > 0 && p.bare) {
                    p.set(x0 + u, g + f * 5 + 1, front - s, Blocks.DARK_OAK_TRAPDOOR.getDefaultState().with(TrapdoorBlock.FACING, out).with(TrapdoorBlock.OPEN, true));
                }
            }
        }
        if (!p.bare) {
            windows(p, x0, g, front, s, w, d, floors, h, doorAt, out, TRIMS[(int)Math.floorMod(h >>> 21, (long)WALLS.length)]);
        }
        // the ground floor: a table laid for as many as there are chairs, a stove, a shelf
        int tx = x0 + w / 2, tz = front + s * (d / 2);
        BlockState carpet = CARPETS[(int)(h >>> 31 & 3)].getDefaultState();
        for (int u = -2; u <= 2; u++) {
            for (int v = -2; v <= 2; v++) {
                p.set(tx + u, g + 1, tz + s * v, Math.abs(u) == 2 && Math.abs(v) == 2 ? DRY : carpet);
            }
        }
        for (int u = -1; u <= 1; u++) {
            p.set(tx + u, g + 1, tz, slab(m[5] == Blocks.OAK_PLANKS ? Blocks.OAK_SLAB : Blocks.SPRUCE_SLAB, true));
            p.set(tx + u, g + 2, tz, DeepThings.SETTING.getDefaultState().with(DeepBlocks.Setting.KIND, u == 0 ? 2 : (int)(h >>> 33 + u & 1)));
        }
        p.set(tx - 1, g + 1, tz - s, stair(m[6], in, false).with(StairsBlock.FACING, out));
        p.set(tx + 1, g + 1, tz - s, stair(m[6], out, false));
        p.set(tx - 1, g + 1, tz + s, stair(m[6], in, false));
        p.set(tx + 1, g + 1, tz + s, stair(m[6], in, false));
        p.set(tx, g + 4, tz, Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true));
        int back = front + s * (d - 2);
        p.set(x0 + 1, g + 1, back, Blocks.SMOKER.getDefaultState().with(Properties.HORIZONTAL_FACING, out).with(Properties.LIT, (h >>> 35 & 1) == 0));
        p.set(x0 + 2, g + 1, back, Blocks.WATER_CAULDRON.getDefaultState().with(Properties.LEVEL_3, 3));
        p.set(x0 + 3, g + 1, back, Blocks.BARREL);
        p.set(x0 + 3, g + 2, back, (h >>> 36 & 1) == 0 ? Blocks.POTTED_FERN : Blocks.POTTED_BLUE_ORCHID);
        for (int y = 1; y <= 3; y++) {
            p.set(x0 + 1, g + y, front + s * 2, Blocks.BOOKSHELF);
        }
        // a ladder up, and over each other the bedrooms: a bed made, a chest at its foot, a mirror of glass
        int lx = x0 + w - 2;
        for (int y = 1; y <= (floors - 1) * 5; y++) {
            p.set(lx, g + y, back, Blocks.LADDER.getDefaultState().with(LadderBlock.FACING, out));
        }
        for (int f = 1; f < floors; f++) {
            int y = g + f * 5 + 1;
            Block bed = BEDS[(int)Math.floorMod(h >>> 37 + f, 6L)];
            bed(p, x0 + 1, y, back - s, in, bed);
            p.set(x0 + 2, y, back, Blocks.BARREL.getDefaultState().with(Properties.FACING, Direction.UP));
            p.set(x0 + 2, y + 1, back, (h >>> 41 + f & 1) == 0 ? Blocks.CANDLE.getDefaultState().with(Properties.LIT, true) : Blocks.POTTED_AZALEA_BUSH.getDefaultState());
            for (int u = 3; u < w - 3; u++) {
                p.set(x0 + u, y, back - s * 2, CARPETS[(int)(h >>> 43 & 3)]);
            }
            if ((h >>> 45 + f & 3) != 0) {
                p.chest(x0 + 1, y, front + s, in, "deep_house", h + f);
            } else {
                p.set(x0 + 1, y, front + s, DeepThings.LOST.getDefaultState().with(DeepBlocks.Lost.KIND, 1 + (int)(h >>> 47 & 1)).with(Properties.HORIZONTAL_FACING, in));
            }
            p.set(x0 + w - 2, y, front + s, Blocks.DARK_OAK_STAIRS.getDefaultState().with(StairsBlock.FACING, out));
            p.set(x0 + w / 2, y + 3, tz, Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true));
            upstairs(p, x0, y, front, s, w, d, h >>> f, out, m);
        }
        parlour(p, x0, g + 1, front, s, w, d, h, out, doorAt, m);
    }

    /** Whether there is a window in the front of a house here, told from its corner: on the ground floor beside the door, above in pairs. */
    private static boolean windowed(int f, int u, int doorAt) {
        return f == 0 ? Math.abs(u - doorAt) >= 2 && (u - doorAt) % 3 != 1 : (u - 2) % 3 != 2;
    }

    /** Of what the hoods, the sills and the shutters are, for walls of each kind. */
    private static final Windows.Trim[] TRIMS = {
        new Windows.Trim(Blocks.STONE_BRICK_SLAB, Blocks.STONE_BRICK_STAIRS, Blocks.DEEPSLATE_TILE_STAIRS, Blocks.STONE_BRICKS, Blocks.SPRUCE_TRAPDOOR),
        new Windows.Trim(Blocks.DARK_OAK_SLAB, Blocks.DARK_OAK_STAIRS, Blocks.DARK_OAK_STAIRS, Blocks.DARK_OAK_PLANKS, Blocks.MANGROVE_TRAPDOOR),
        new Windows.Trim(Blocks.BRICK_SLAB, Blocks.BRICK_STAIRS, Blocks.BRICK_STAIRS, Blocks.BRICKS, Blocks.OAK_TRAPDOOR),
        new Windows.Trim(Blocks.DARK_PRISMARINE_SLAB, Blocks.DARK_PRISMARINE_STAIRS, Blocks.DARK_PRISMARINE_STAIRS, Blocks.DARK_PRISMARINE, Blocks.SPRUCE_TRAPDOOR),
        new Windows.Trim(Blocks.POLISHED_ANDESITE_SLAB, Blocks.POLISHED_ANDESITE_STAIRS, Blocks.DEEPSLATE_BRICK_STAIRS, Blocks.POLISHED_ANDESITE, Blocks.WARPED_TRAPDOOR),
        new Windows.Trim(Blocks.BRICK_SLAB, Blocks.BRICK_STAIRS, Blocks.MUD_BRICK_STAIRS, Blocks.BRICKS, Blocks.DARK_OAK_TRAPDOOR)};

    /** What there is about the windows of a house of the Street: a way of its own for the front, boards at the back, and a ring of stone about the small ones in the gables. */
    private static void windows(Pen p, int x0, int g, int front, int s, int w, int d, int floors, long h, int doorAt, Direction out, Windows.Trim t) {
        long own = DeepField.hash(h + 211, x0, front);
        int way = (int)Math.floorMod(own >>> 7, (long)Windows.WAYS), cloth = (int)Math.floorMod(own >>> 17, 5L);
        for (int f = 0; f < floors; f++) {
            for (int u = 2; u < w - 2; u++) {
                if (!windowed(f, u, doorAt)) {
                    continue;
                }
                int from = u;
                while (u + 1 < w - 2 && windowed(f, u + 1, doorAt)) {
                    u++;
                }
                long luck = DeepField.hash(own, f, from) >>> 1;
                Windows.Opening o = new Windows.Opening(p, x0 + from, g + f * 5 + 2, front, out, u - from + 1, 2, f == 0);
                if (cloth > 0 && cloth < 4 && (luck >>> 40 & 7) != 0) {
                    Windows.curtain(o, cloth);
                }
                // (a row of panes on the ground floor is the window of a shop, and has a small roof over it)
                Windows.dress(o, t, u - from >= 3 && way != Windows.STONE ? Windows.CANOPY : way, luck);
            }
            for (int u = 3; u < w - 2; u += 2) {
                if (p.known(x0 + u, g + f * 5 + 2, front + s * (d - 1)).isOf(DeepThings.WINDOW)) {
                    Windows.plain(new Windows.Opening(p, x0 + u, g + f * 5 + 2, front + s * (d - 1), out.getOpposite(), 1, 2, f == 0), t, DeepField.hash(own + 3, f, u) >>> 1);
                }
            }
        }
        for (int side = 0; side < 2; side++) {
            Windows.ring(new Windows.Opening(p, x0 + side * (w - 1), g + floors * 5 + 2, front + s * (d / 2), side == 0 ? Direction.WEST : Direction.EAST, 1, 1, false), t.frame());
        }
    }

    private static final Block[] POTS = {Blocks.POTTED_FERN, Blocks.POTTED_BLUE_ORCHID, Blocks.POTTED_AZALEA_BUSH, Blocks.POTTED_CORNFLOWER, Blocks.POTTED_WHITE_TULIP, Blocks.POTTED_BAMBOO, Blocks.POTTED_LILY_OF_THE_VALLEY, Blocks.POTTED_FLOWERING_AZALEA_BUSH};
    private static final Block[] CLOTHS = {Blocks.RED_WOOL, Blocks.LIGHT_BLUE_WOOL, Blocks.YELLOW_WOOL, Blocks.LIME_WOOL, Blocks.PINK_WOOL, Blocks.WHITE_WOOL};

    private static BlockState pot(long h) {
        return POTS[(int)Math.floorMod(h, (long)POTS.length)].getDefaultState();
    }

    /** Whose house it was one sees by what stands along the walls of the room with the table: a tailor's, a scribe's; in one somebody's birthday is not over yet. */
    private static void parlour(Pen p, int x0, int y, int front, int s, int w, int d, long h, Direction out, int doorAt, Block[] m) {
        int right = x0 + w - 2, left = x0 + 1, tx = x0 + w / 2, tz = front + s * (d / 2);
        BlockState barrel = Blocks.BARREL.getDefaultState();
        // a lamp on a stand in the corner the door does not open into, a mat before the door
        int corner = doorAt == 2 ? right : left;
        p.set(corner, y, front + s, Blocks.SPRUCE_FENCE);
        p.set(corner, y + 1, front + s, Blocks.LANTERN);
        p.set(x0 + doorAt, y, front + s, Blocks.GRAY_CARPET);
        // a sideboard under the wall on the left
        for (int v = 4; v <= 5; v++) {
            p.set(left, y, front + s * v, barrel.with(Properties.FACING, Direction.EAST));
        }
        p.set(left, y + 1, front + s * 4, pot(h >>> 5));
        p.set(left, y + 1, front + s * 5, (h >>> 51 & 1) == 0 ? Blocks.CANDLE.getDefaultState().with(Properties.CANDLES, 2).with(Properties.LIT, true) : DeepThings.SETTING.getDefaultState().with(DeepBlocks.Setting.KIND, 1));
        // over the stove a shelf
        p.set(x0 + 2, y + 2, front + s * (d - 2), Blocks.SPRUCE_TRAPDOOR.getDefaultState().with(TrapdoorBlock.FACING, out).with(TrapdoorBlock.HALF, BlockHalf.TOP));
        p.set(x0 + 2, y + 3, front + s * (d - 2), pot(h >>> 11));
        int a = front + s * 3, b = front + s * 4;
        switch ((int)(h >>> 53 & 7)) {
            case 0 -> {
                p.set(right, y, a, Blocks.LOOM.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.WEST));
                p.set(right, y, b, CLOTHS[(int)(h >>> 56) & 3]);
                p.set(right, y + 1, b, CARPETS[(int)(h >>> 58) & 3]);
            }
            case 1 -> {
                p.set(right, y, a, Blocks.LECTERN.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.WEST));
                for (int up = 0; up < 3; up++) {
                    p.set(right, y + up, b, Blocks.BOOKSHELF);
                }
            }
            case 2 -> {
                // the candle on the cake has been lit, and there are presents
                p.set(tx, y + 1, tz, Blocks.CANDLE_CAKE.getDefaultState().with(Properties.LIT, true));
                p.set(right, y, a, CLOTHS[(int)(h >>> 56) & 3]);
                p.set(right, y + 1, a, Blocks.WHITE_CARPET);
                p.set(right, y, b, CLOTHS[4]);
                p.set(right, y + 1, b, Blocks.YELLOW_CARPET);
            }
            case 3 -> {
                if (w >= 11) {
                    p.set(right, y, a, DRY);
                    p.set(right - 1, y, a, DeepThings.PIANO.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.WEST));
                    p.set(right - 2, y, a, stair(m[6], Direction.WEST, false));
                    return;
                }
                p.set(right, y, a, Blocks.JUKEBOX);
                p.set(right, y + 1, a, pot(h >>> 17));
                p.set(right, y, b, Blocks.NOTE_BLOCK);
            }
            case 4 -> {
                p.set(right, y, a, Blocks.COMPOSTER.getDefaultState().with(Properties.LEVEL_8, 5));
                p.set(right, y, b, slab(Blocks.SPRUCE_SLAB, true));
                p.set(right, y + 1, b, pot(h >>> 19));
                p.set(right, y + 1, a, Blocks.FLOWERING_AZALEA);
            }
            case 5 -> {
                p.set(right, y, a, DeepThings.TALL_CLOCK.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.WEST));
                p.set(right, y, b, Blocks.SMITHING_TABLE);
                p.set(right, y + 1, b, Blocks.CANDLE.getDefaultState().with(Properties.LIT, true));
            }
            case 6 -> {
                p.set(right, y, a, barrel.with(Properties.FACING, Direction.UP));
                p.set(right, y + 1, a, barrel.with(Properties.FACING, Direction.WEST));
                p.set(right, y, b, Blocks.FLETCHING_TABLE);
                p.set(right, y + 1, b, pot(h >>> 23));
            }
            default -> {
                // two chairs that were always moved together, and a small table by them
                p.set(right, y, a, stair(m[6], Direction.EAST, false));
                p.set(right, y, b, slab(Blocks.DARK_OAK_SLAB, true));
                p.set(right, y + 1, b, DeepThings.SETTING.getDefaultState());
                p.set(right, y, b + s, stair(m[6], Direction.EAST, false));
            }
        }
    }

    /** A bedroom: a wardrobe, a rug, and by the window a desk with a candle still alight and something begun on it. */
    private static void upstairs(Pen p, int x0, int y, int front, int s, int w, int d, long h, Direction out, Block[] m) {
        int right = x0 + w - 2;
        for (int v = 3; v <= 4; v++) {
            for (int up = 0; up < 2; up++) {
                p.set(right, y + up, front + s * v, Blocks.BARREL.getDefaultState().with(Properties.FACING, Direction.WEST));
            }
        }
        p.set(right, y + 2, front + s * 3, CLOTHS[(int)(h >>> 9) & 3]);
        p.set(right, y + 2, front + s * 4, pot(h >>> 13));
        Block one = CARPETS[(int)(h >>> 15 & 3)], two = CARPETS[((int)(h >>> 15 & 3) + 1 + (int)(h >>> 18 & 1)) % CARPETS.length];
        for (int u = 2; u <= w - 4; u++) {
            for (int v = d - 5; v <= d - 4; v++) {
                p.set(x0 + u, y, front + s * v, u == 2 || u == w - 4 ? two : one);
            }
        }
        int desk = x0 + w / 2;
        p.set(desk, y, front + s, slab(m[5] == Blocks.OAK_PLANKS ? Blocks.OAK_SLAB : Blocks.SPRUCE_SLAB, true));
        p.set(desk - 1, y, front + s, slab(m[5] == Blocks.OAK_PLANKS ? Blocks.OAK_SLAB : Blocks.SPRUCE_SLAB, true));
        p.set(desk, y + 1, front + s, DeepThings.SETTING.getDefaultState().with(DeepBlocks.Setting.KIND, 1));
        p.set(desk - 1, y + 1, front + s, (h >>> 21 & 1) == 0 ? Blocks.CANDLE.getDefaultState().with(Properties.CANDLES, 1 + (int)(h >>> 22 & 1)).with(Properties.LIT, true) : pot(h >>> 24));
        p.set(desk, y, front + s * 2, stair(m[6], out.getOpposite(), false));
    }

    /** What stands on the pavement: a bench, a tub with something in flower, crates, a pillar with notices, a pump. */
    private static void trifle(Pen p, int x, int g, int mid, int side, long h) {
        int z = mid + side * 5;
        Direction wall = side > 0 ? Direction.SOUTH : Direction.NORTH;
        switch ((int)Math.floorMod(h, 6L)) {
            case 0 -> {
                for (int i = 0; i < 3; i++) {
                    p.set(x + i, g + 1, z, stair(Blocks.DARK_OAK_STAIRS, wall, false));
                }
            }
            case 1 -> {
                p.set(x, g + 1, z, Blocks.BARREL.getDefaultState().with(Properties.FACING, Direction.UP));
                p.set(x, g + 2, z, (h >>> 7 & 1) == 0 ? Blocks.FLOWERING_AZALEA : Blocks.AZALEA);
                p.set(x + 1, g + 1, z, pot(h >>> 9));
            }
            case 2 -> {
                p.set(x, g + 1, z, Blocks.BARREL.getDefaultState().with(Properties.FACING, Direction.UP));
                p.set(x + 1, g + 1, z, Blocks.BARREL.getDefaultState().with(Properties.FACING, wall.getOpposite()));
                p.set(x, g + 2, z, DeepThings.LAMP);
            }
            case 3 -> {
                p.set(x, g + 1, z, Blocks.POLISHED_DEEPSLATE);
                p.set(x, g + 2, z, Blocks.WHITE_TERRACOTTA);
                p.set(x, g + 3, z, Blocks.WHITE_TERRACOTTA);
                p.set(x, g + 4, z, slab(Blocks.CUT_COPPER_SLAB, false));
                p.sign(x, g + 3, z - side, wall.getOpposite(), Text.translatable("sign.dreamrift.deep.notice." + (h >>> 5 & 0xFFFF) % 7));
                p.sign(x, g + 2, z - side, wall.getOpposite(), Text.translatable("sign.dreamrift.deep.notice." + (h >>> 11 & 0xFFFF) % 7));
            }
            case 4 -> {
                p.set(x, g + 1, z, DeepThings.PIPE);
                p.set(x, g + 2, z, DeepThings.PIPE);
                p.set(x, g + 3, z, Blocks.LIGHTNING_ROD);
                p.set(x, g + 1, z - side, Blocks.CAULDRON);
            }
            default -> {
            }
        }
    }

    /**
     * A place of the dreamer's own, as it was: it stands in the Street between the houses, dry in a film like a fly in amber. What burns in it burns, what grows
     * in it grows; there are black ribbons on the posts about it and candles before it, for in the Street it is looked on as the place of one who is no more.
     */
    static void keep(Pen p, NbtCompound place, int cx, int y0, int cz, long seed) {
        int r = 7, down = place.getInt("down"), high = place.getInt("sy") - down;
        for (int x = -r - 1; x <= r + 1; x++) {
            for (int z = -r - 1; z <= r + 1; z++) {
                boolean rim = Math.abs(x) == r + 1 || Math.abs(z) == r + 1;
                for (int y = -1; y <= high; y++) {
                    p.set(cx + x, y0 + y, cz + z, y < 0 ? Blocks.DEEPSLATE_TILES.getDefaultState() : rim || y == high ? DeepThings.FILM.getDefaultState() : DRY);
                }
            }
        }
        Snapshot.each(place, (dx, dy, dz, state) -> {
            if (dy >= -1 && dy < high && Math.abs(dx) <= r && Math.abs(dz) <= r && Snapshot.dreamable(state) && state.getFluidState().isEmpty() && !state.hasBlockEntity()) {
                p.set(cx + dx, y0 + dy, cz + dz, state);
            }
        });
        for (int[] c : new int[][]{{-1, -1}, {-1, 1}, {1, -1}, {1, 1}}) {
            int x = cx + c[0] * (r + 1), z = cz + c[1] * (r + 1);
            for (int y = 0; y < 4; y++) {
                p.set(x, y0 + y, z, y % 2 == 0 ? along(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Y) : Blocks.BLACK_WOOL.getDefaultState());
            }
            p.set(x, y0 + 4, z, Blocks.BLACK_CANDLE.getDefaultState().with(Properties.CANDLES, 3).with(Properties.LIT, true));
        }
    }

    static void tram(Pen p, int x0, int g, int z) {
        for (int x = 0; x <= 11; x++) {
            for (int dz = -2; dz <= 2; dz++) {
                boolean end = x == 0 || x == 11, side = Math.abs(dz) == 2;
                p.set(x0 + x, g + 1, z + dz, x == 2 || x == 9 ? Blocks.POLISHED_BLACKSTONE : DeepThings.BRASS_PLATING);
                p.set(x0 + x, g + 2, z + dz, end || side ? Blocks.RED_TERRACOTTA.getDefaultState() : Blocks.OAK_PLANKS.getDefaultState());
                for (int y = 3; y <= 4; y++) {
                    p.set(x0 + x, g + y, z + dz, end && side ? Blocks.STRIPPED_DARK_OAK_LOG.getDefaultState() : end || side ? x % 4 == 2 && side ? Blocks.STRIPPED_DARK_OAK_LOG.getDefaultState() : DeepThings.WINDOW.getDefaultState() : DRY);
                }
                p.set(x0 + x, g + 5, z + dz, end || side ? Blocks.WHITE_TERRACOTTA.getDefaultState() : Blocks.OAK_PLANKS.getDefaultState());
                p.set(x0 + x, g + 6, z + dz, end || side ? slab(Blocks.CUT_COPPER_SLAB, false) : Blocks.CUT_COPPER.getDefaultState());
            }
        }
        for (int x = 2; x <= 9; x += 1) {
            if (x != 5 && x != 6) {
                p.set(x0 + x, g + 3, z - 1, stair(Blocks.OAK_STAIRS, Direction.NORTH, false));
                p.set(x0 + x, g + 3, z + 1, stair(Blocks.OAK_STAIRS, Direction.SOUTH, false));
            }
        }
        for (int y = 3; y <= 4; y++) {
            p.set(x0 + 5, g + y, z - 2, DeepThings.FILM);
            p.set(x0 + 6, g + y, z - 2, DeepThings.FILM);
        }
        p.set(x0 + 4, g + 4, z, DRY);
        p.set(x0 + 9, g + 3, z, DeepThings.LOST.getDefaultState().with(DeepBlocks.Lost.KIND, 0));
        p.sign(x0 - 1, g + 4, z, Direction.WEST, Text.translatable("sign.dreamrift.deep.tram"), Text.translatable("sign.dreamrift.deep.tram2"));
    }

    static void station(Pen pen, int x0, int g, int z, long seed) {
        Pen p = pen.remembering();
        BlockState brick = Blocks.BRICKS.getDefaultState(), stone = Blocks.POLISHED_ANDESITE.getDefaultState();
        for (int x = 0; x <= 13; x++) {
            for (int dz = -10; dz <= 10; dz++) {
                boolean end = x == 0 || x == 13, side = Math.abs(dz) == 10;
                double arch = 8.0 + 5.0 * Math.sqrt(Math.max(0.0, 1.0 - dz * dz / 110.0));
                p.set(x0 + x, g - 1, z + dz, DeepThings.SHELLSTONE);
                p.set(x0 + x, g, z + dz, (x + dz & 1) == 0 ? DeepThings.PEARL_TILE : Blocks.DEEPSLATE_TILES);
                for (int y = 1; y <= (int)arch; y++) {
                    boolean top = y >= (int)arch - 1;
                    BlockState what = top ? (x % 3 == 0 ? DeepThings.COPPER_PLATING.getDefaultState() : DeepThings.GLASS.getDefaultState()) : side ? y < 3 || x % 4 == 0 || x == 13 && !p.bare ? brick : DeepThings.WINDOW.getDefaultState()
                        : end ? y > 5 && y < 9 && Math.abs(dz) < 2 ? DeepThings.WINDOW.getDefaultState() : Math.abs(dz) % 5 == 0 ? stone : brick : DRY;
                    p.set(x0 + x, g + y, z + dz, what);
                }
            }
        }
        for (int dz = -1; dz <= 1; dz++) {
            for (int y = 1; y <= 4 - Math.abs(dz); y++) {
                p.set(x0, g + y, z + dz, DeepThings.FILM);
            }
        }
        for (int dz : new int[]{-6, 6}) {
            for (int x = 3; x <= 10; x++) {
                p.set(x0 + x, g + 1, z + dz, stair(Blocks.DARK_OAK_STAIRS, dz < 0 ? Direction.NORTH : Direction.SOUTH, false));
            }
            p.set(x0 + 2, g + 1, z + dz, DeepThings.LOST.getDefaultState().with(DeepBlocks.Lost.KIND, dz < 0 ? 0 : 2));
        }
        for (int x = 3; x <= 11; x += 4) {
            p.set(x0 + x, g + 10, z, DeepThings.LAMP.getDefaultState());
            p.set(x0 + x, g + 11, z, along(DeepThings.CHAIN, Direction.Axis.Y));
        }
        // the ticket window at the far end, and what was left at the left luggage
        for (int dz = -3; dz <= 3; dz++) {
            p.set(x0 + 11, g + 1, z + dz, Blocks.DARK_OAK_PLANKS);
            p.set(x0 + 11, g + 2, z + dz, dz == 0 ? DRY : Blocks.IRON_BARS.getDefaultState().with(Properties.NORTH, true).with(Properties.SOUTH, true));
            p.set(x0 + 11, g + 3, z + dz, slab(Blocks.DARK_OAK_SLAB, false));
        }
        p.chest(x0 + 12, g + 1, z - 2, Direction.WEST, "deep_station", seed + 7);
        p.chest(x0 + 12, g + 1, z + 2, Direction.WEST, "deep_house", seed + 8);
        // what leaves and when: it says something else each time one looks up
        for (int dz = -4; dz <= 4; dz++) {
            if (dz != 0) {
                p.sign(x0 + 12, g + 5, z + dz, Direction.WEST, Text.translatable("sign.dreamrift.deep.board." + (dz + 4)), Text.translatable("sign.dreamrift.deep.leaves." + (dz + 4) * 2 % 9));
            }
        }
        // luggage that waits, plants that somebody waters, and two clocks that do not agree
        for (int side : new int[]{-1, 1}) {
            p.set(x0 + 12, g + 1, z + side * 6, DeepThings.TALL_CLOCK.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.WEST));
            p.set(x0 + 12, g + 1, z + side * 8, Blocks.BARREL.getDefaultState().with(Properties.FACING, Direction.UP));
            p.set(x0 + 12, g + 2, z + side * 8, side > 0 ? Blocks.FLOWERING_AZALEA : Blocks.AZALEA);
            p.set(x0 + 1, g + 1, z + side * 8, Blocks.BARREL.getDefaultState().with(Properties.FACING, Direction.UP));
            p.set(x0 + 1, g + 2, z + side * 8, side > 0 ? Blocks.AZALEA : Blocks.FLOWERING_AZALEA);
            // suitcases: brown ones, one on another, a blanket strapped to the last
            p.set(x0 + 5, g + 1, z + side * 8, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X));
            p.set(x0 + 6, g + 1, z + side * 8, Blocks.BROWN_WOOL);
            p.set(x0 + 6, g + 2, z + side * 8, Blocks.RED_CARPET);
            p.set(x0 + 5, g + 2, z + side * 8, Blocks.SPRUCE_TRAPDOOR);
            p.set(x0 + 9, g + 1, z + side * 8, Blocks.BARREL.getDefaultState().with(Properties.FACING, Direction.SOUTH));
            p.set(x0 + 9, g + 2, z + side * 8, along(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Z));
        }
        // a stall with yesterday's papers in the middle of the hall
        for (int x = 5; x <= 7; x++) {
            p.set(x0 + x, g + 1, z + 3, Blocks.DARK_OAK_PLANKS);
            p.set(x0 + x, g + 2, z + 3, x == 6 ? Blocks.CANDLE.getDefaultState().with(Properties.CANDLES, 3).with(Properties.LIT, true) : Blocks.WHITE_CARPET.getDefaultState());
        }
        p.set(x0 + 5, g + 1, z + 4, Blocks.BOOKSHELF);
        p.set(x0 + 7, g + 1, z + 4, Blocks.BOOKSHELF);
        p.set(x0 + 5, g + 2, z + 4, Blocks.SPRUCE_FENCE);
        p.set(x0 + 7, g + 2, z + 4, Blocks.SPRUCE_FENCE);
        for (int x = 4; x <= 8; x++) {
            for (int dz = 3; dz <= 4; dz++) {
                p.set(x0 + x, g + 3, z + dz, (x & 1) == 0 ? slab(Blocks.CUT_COPPER_SLAB, false) : slab(Blocks.SMOOTH_QUARTZ_SLAB, false));
            }
        }
        if (!p.bare) {
            // a cornice over each of its tall windows and a ledge under it, and the same about the one over the way in and the one at the far end
            Windows.Trim t = new Windows.Trim(Blocks.POLISHED_ANDESITE_SLAB, Blocks.POLISHED_ANDESITE_STAIRS, Blocks.CUT_COPPER_STAIRS, Blocks.POLISHED_ANDESITE, Blocks.DARK_OAK_TRAPDOOR);
            for (int side : new int[]{-1, 1}) {
                for (int x = 1; x <= 9; x += 4) {
                    Windows.ledges(new Windows.Opening(p, x0 + x, g + 3, z + side * 10, side < 0 ? Direction.NORTH : Direction.SOUTH, 3, 5, false), t);
                }
            }
            Windows.ledges(new Windows.Opening(p, x0, g + 6, z - 1, Direction.WEST, 3, 3, false), t);
            Windows.ledges(new Windows.Opening(p, x0 + 13, g + 6, z - 1, Direction.EAST, 3, 3, false), t);
        }
        p.sign(x0 + 6, g + 1, z + 2, Direction.NORTH, Text.translatable("sign.dreamrift.deep.papers"), Text.translatable("sign.dreamrift.deep.papers2"));
        p.sign(x0 - 1, g + 6, z - 2, Direction.WEST, Text.translatable("sign.dreamrift.deep.station"), Text.translatable("sign.dreamrift.deep.station2"));
        p.sign(x0 + 10, g + 2, z + 1, Direction.WEST, Text.translatable("sign.dreamrift.deep.tickets"), Text.translatable("sign.dreamrift.deep.tickets2"));
    }

    // ---- the whales' graveyard
    /** So far beyond half its length a skeleton reaches: its skull, and what bends. */
    static final int BONES_OVER = 17;

    static void bones(List<Piece> all, long seed) {
        for (int i = 0; i < SKELETONS.length; i++) {
            double[] w = SKELETONS[i];
            int k = i, half = (int)w[3] / 2 + BONES_OVER;
            all.add(new Piece("bones", 2, (int)w[0] - half, (int)w[1] - half, (int)w[0] + half, (int)w[1] + half, p -> skeleton(p, seed + 131 * k, seed, (int)w[0], (int)w[1], w[2], w[3], w[4])));
        }
    }

    private static void bone(Pen p, double x, double y, double z, double thick, Direction.Axis axis) {
        int r = (int)Math.ceil(thick);
        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -r; dy <= r; dy++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (dx * dx + dy * dy + dz * dz <= thick * thick + 0.2) {
                        p.set((int)Math.round(x + dx), (int)Math.round(y + dy), (int)Math.round(z + dz), along(Blocks.BONE_BLOCK, axis));
                    }
                }
            }
        }
    }

    /** A sky whale that came down and was never found: the skull half in the silt, the ribs standing like the arches of a hall, and a garden grown over them. */
    static void skeleton(Pen p, long s, long seed, int cx, int cz, double turn, double len, double r) {
        double c = Math.cos(turn), n = Math.sin(turn);
        int[] g0 = DeepField.nearGround(seed, 2, cx, cz);
        double g = g0[2];
        Direction.Axis spine = Math.abs(c) > Math.abs(n) ? Direction.Axis.X : Direction.Axis.Z;
        List<double[]> tops = new ArrayList<>();
        for (double t = -len / 2.0; t <= len / 2.0 + 10.0; t += 0.5) {
            double along = (t + len / 2.0) / len, y = g + r * 1.75 * Math.sin(Math.PI * Math.min(1.0, 0.24 + along * 0.62)) + Math.sin(t * 0.21) * 0.5 - Math.max(0.0, along - 1.0) * 7.0;
            double bend = Math.sin(along * 2.2) * 3.0, x = cx + c * t - n * bend, z = cz + n * t + c * bend;
            bone(p, x, y, z, along > 0.9 ? 0.6 : 1.0, spine);
            if ((int)(t * 2.0) % 6 == 0) {
                bone(p, x, y + 1.6, z, 0.3, Direction.Axis.Y);
                bone(p, x, y + 2.4, z, 0.3, Direction.Axis.Y);
                tops.add(new double[]{x, y + 1.6, z});
            }
            // ribs, each pair a little out of true; some have fallen
            if (along > 0.16 && along < 0.80 && (int)Math.round(t * 2.0) % 7 == 0) {
                double size = r * (0.55 + 0.45 * Math.sin(Math.PI * (along - 0.05)));
                for (int side = -1; side <= 1; side += 2) {
                    double whole = DeepField.chance(s, (int)(t * 2.0), side) < 0.2 ? 0.45 : 0.98;
                    for (double a = 0.1; a < Math.PI * 0.80 * whole; a += 0.07) {
                        double off = side * size * Math.sin(a) * 1.08, down = size * (1.0 - Math.cos(a)) * 1.05;
                        double by = y - down, slope = a * 0.9;
                        if (by < g - 2.0) {
                            break;
                        }
                        bone(p, x - n * off - c * slope, by, z + c * off - n * slope, a < 1.6 ? 0.55 : 0.3, a < 0.8 ? (spine == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X) : Direction.Axis.Y);
                    }
                }
            }
        }
        // the skull: a long wedge with a socket on either side, and the two halves of the jaw let down on the silt
        double hx = cx - c * (len / 2.0 + r * 0.9), hz = cz - n * (len / 2.0 + r * 0.9), hy = g + r * 0.55;
        for (double t = -r * 1.3; t <= r * 0.9; t += 0.5) {
            double along = (t + r * 1.3) / (r * 2.2), wide = r * (0.28 + 0.52 * along), high = r * (0.14 + 0.42 * along);
            for (double off = -wide; off <= wide; off += 0.5) {
                double e = Math.sqrt(Math.max(0.0, 1.0 - off * off / (wide * wide)));
                boolean socket = along > 0.55 && along < 0.82 && Math.abs(off) > wide * 0.55;
                for (double y = 0; y <= high * e; y += 0.5) {
                    if (y > high * e - 1.2 && !(socket && y < high * e - 0.2)) {
                        p.set((int)Math.round(hx + c * t - n * off), (int)Math.round(hy + y), (int)Math.round(hz + n * t + c * off), along(Blocks.BONE_BLOCK, spine));
                    }
                }
            }
            for (int side = -1; side <= 1; side += 2) {
                double off = side * wide * 1.12;
                bone(p, hx + c * (t - 1.0) - n * off, g + 1.0 + along * 1.2, hz + n * (t - 1.0) + c * off, 0.55, spine);
            }
        }
        for (int k = 0; k < tops.size(); k++) {
            double[] t = tops.get(k);
            for (int i = 0; i < 5; i++) {
                int x = (int)Math.round(t[0]) + (int)(DeepField.chance(s + 7, k, i) * 5.0) - 2, z = (int)Math.round(t[2]) + (int)(DeepField.chance(s + 8, k, i) * 5.0) - 2;
                for (int y = (int)t[1] + 3; y > (int)t[1] - 6; y--) {
                    if (p.look(x, y, z).isOf(Blocks.BONE_BLOCK) && p.look(x, y + 1, z).isAir()) {
                        double q = DeepField.chance(s + 9, k, i);
                        p.set(x, y, z, Blocks.MOSS_BLOCK);
                        p.set(x, y + 1, z, q < 0.3 ? Blocks.MOSS_CARPET.getDefaultState() : q < 0.62 ? DeepThings.GRASS.getDefaultState().with(DeepBlocks.Grass.AGE, 3) : q < 0.74 ? Blocks.FLOWERING_AZALEA.getDefaultState() : q < 0.88 ? Blocks.AZALEA.getDefaultState() : Blocks.LILY_OF_THE_VALLEY.getDefaultState());
                        for (int e = 1; e <= (int)(q * 5.0); e++) {
                            if (p.look(x, y - e, z).isAir()) {
                                p.set(x, y - e, z, DeepThings.RIBBON);
                            }
                        }
                        break;
                    }
                }
            }
        }
        if (len > 38) {
            p.chest((int)Math.round(cx), (int)g + 1, (int)Math.round(cz), Direction.NORTH, "deep_bones", s);
        }
    }
}
