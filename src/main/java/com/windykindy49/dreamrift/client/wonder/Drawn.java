package com.windykindy49.dreamrift.client.wonder;

import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.world.Build;
import com.windykindy49.dreamrift.world.Build.Sketch;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CandleBlock;
import net.minecraft.block.LanternBlock;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** The drawings the far things of a dream are made by. */
final class Drawn {
    private Drawn() {
    }

    // ------------------------------------------------------------------------------------------------ a ship

    private static double beam(int x) {
        // how wide it is at a place of its length, to each side: full amidships, a cut stern, a drawn-out bow
        return x < -10 ? 4.6 - (-10 - x) * 0.2 : x < 4 ? 4.6 : 4.6 * Math.sqrt(Math.max(0.0, 1.0 - Math.pow((x - 4) / 15.0, 1.9)));
    }

    /** A ship under full sail; its bow points along x, its water line is at nought. */
    static Sketch ship(Random r) {
        Sketch s = new Sketch();
        BlockState planks = Blocks.SPRUCE_PLANKS.getDefaultState(), dark = Blocks.DARK_OAK_PLANKS.getDefaultState(), keel = Build.pillar(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X);
        for (int y = -4; y <= 2; y++) {
            for (int x = -16; x <= 18; x++) {
                double full = beam(x), w = full * (y >= 1 ? 1.0 : 0.30 + 0.70 * Math.pow((y + 4.6) / 5.6, 0.7));
                int lift = x > 10 ? (x - 10) / 3 : 0;
                if (y < -4 + lift || w < 0.3) {
                    continue;
                }
                for (int z = -5; z <= 5; z++) {
                    if (Math.abs(z) > w) {
                        continue;
                    }
                    boolean hull = Math.abs(z) + 1 > w || y == -4 + lift || x == -16 || beam(x + 1) * (y >= 1 ? 1.0 : 0.30 + 0.70 * Math.pow((y + 4.6) / 5.6, 0.7)) < Math.abs(z);
                    if (y == 1) {
                        s.set(x, y, z, hull ? dark : planks);
                    } else if (hull) {
                        s.set(x, y, z, y == -4 + lift ? keel : y == 0 ? Blocks.STRIPPED_DARK_OAK_WOOD.getDefaultState() : y == 2 ? dark : planks);
                    }
                }
            }
        }
        // the rail, and lanterns on it
        for (int x = -8; x <= 17; x++) {
            int w = (int)Math.floor(beam(x));
            for (int side = -1; side <= 1; side += 2) {
                s.add(x, 3, side * w, Blocks.DARK_OAK_FENCE.getDefaultState());
                if (x % 6 == 0) {
                    s.add(x, 4, side * w, Blocks.LANTERN.getDefaultState());
                }
            }
        }
        // the castle aft, with lit windows
        for (int x = -16; x <= -9; x++) {
            int w = (int)Math.floor(beam(x));
            for (int z = -w; z <= w; z++) {
                boolean wall = Math.abs(z) == w || x == -16 || x == -9;
                for (int y = 2; y <= 5; y++) {
                    if (wall) {
                        boolean pane = y == 4 && (Math.abs(z) == w ? x % 2 == 0 && x > -16 && x < -9 : Math.abs(z) % 2 == 1 && x == -16);
                        s.set(x, y, z, pane ? Blocks.OCHRE_FROGLIGHT.getDefaultState() : y == 5 ? dark : planks);
                    }
                }
                s.set(x, 6, z, planks);
                if (wall) {
                    s.set(x, 7, z, Blocks.DARK_OAK_FENCE.getDefaultState());
                }
            }
        }
        s.set(-9, 2, 0, Blocks.AIR).set(-9, 3, 0, Blocks.AIR);
        s.set(-17, 7, 0, Blocks.DARK_OAK_FENCE).set(-17, 8, 0, Blocks.LANTERN).set(-16, 8, 3, Blocks.LANTERN).set(-16, 8, -3, Blocks.LANTERN);
        // the bowsprit, and a figure under it
        for (int k = 0; k < 7; k++) {
            s.set(18 + k, 3 + k / 2, 0, k % 2 == 0 ? Blocks.STRIPPED_SPRUCE_WOOD.getDefaultState() : Build.slab(Blocks.SPRUCE_SLAB, true));
        }
        s.set(19, 1, 0, Blocks.QUARTZ_PILLAR).set(19, 2, 0, Blocks.CHISELED_QUARTZ_BLOCK);
        // the masts, their yards and sails: each sail a little full of wind
        Block[] cloth = r.nextInt(3) == 0 ? new Block[]{Blocks.WHITE_WOOL, Blocks.LIGHT_BLUE_WOOL} : r.nextBoolean() ? new Block[]{Blocks.WHITE_WOOL, Blocks.PINK_WOOL} : new Block[]{Blocks.WHITE_WOOL, Blocks.YELLOW_WOOL};
        mast(s, -5, 2, 25, new int[]{6, 5, 4}, new int[]{7, 6, 4}, cloth);
        mast(s, 6, 2, 28, new int[]{7, 6, 4}, new int[]{8, 6, 5}, cloth);
        mast(s, 14, 2, 20, new int[]{5, 4}, new int[]{6, 5}, cloth);
        // the sail before the mast: a slope of cloth down to the bowsprit
        for (int k = 0; k < 9; k++) {
            for (int y = 0; y <= 9 - k; y++) {
                if (y > 1 || k < 7) {
                    s.add(16 + k, 6 + y + k / 3, 0, cloth[0].getDefaultState());
                }
            }
        }
        return s.join();
    }

    private static void mast(Sketch s, int x, int foot, int high, int[] wide, int[] tall, Block[] cloth) {
        for (int y = foot; y < foot + high; y++) {
            s.set(x, y, 0, y < foot + high * 2 / 3 ? Blocks.STRIPPED_SPRUCE_LOG.getDefaultState() : Blocks.SPRUCE_FENCE.getDefaultState());
        }
        int y = foot + 3;
        for (int n = 0; n < wide.length; n++) {
            int w = wide[n], h = tall[n];
            for (int z = -w - 1; z <= w + 1; z++) {
                s.set(x + 1, y + h, z, Math.abs(z) > w ? Blocks.SPRUCE_FENCE.getDefaultState() : Build.pillar(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z));
            }
            for (int k = 0; k < h; k++) {
                int full = k == 0 || k == h - 1 ? 1 : 2;
                for (int z = -w; z <= w; z++) {
                    int out = Math.abs(z) >= w - 1 ? 1 : full;
                    s.add(x + out, y + k, z, cloth[n == 1 && k > 0 && k < h - 1 && z != 0 && Math.abs(z) < w - 1 ? 1 : 0].getDefaultState());
                }
            }
            y += h + 1;
        }
        s.set(x, foot + high, 0, Blocks.SPRUCE_FENCE);
        for (int k = 1; k <= 3; k++) {
            s.set(x - k, foot + high - (k == 3 ? 1 : 0), 0, Blocks.RED_WOOL);
        }
        s.set(x, foot + high + 1, 0, Blocks.LANTERN);
    }

    // ------------------------------------------------------------------------------------------------ an islet, and the house that is set on it

    static Sketch islet(Random r) {
        Sketch s = new Sketch();
        int R = 13;
        for (int z = -R; z <= R; z++) {
            for (int x = -R; x <= R; x++) {
                double far = Math.sqrt(x * x + z * z) + Math.sin(Math.atan2(z, x) * 5.0) * 0.9;
                if (far > R) {
                    continue;
                }
                int deep = 2 + (int)Math.round(Math.pow((R - far) / R, 0.75) * 11.0);
                for (int k = 1; k <= deep; k++) {
                    s.set(x, -k, z, k == 1 ? Blocks.GRASS_BLOCK.getDefaultState() : k <= 3 ? Blocks.DIRT.getDefaultState() : (x * 7 + z * 13 + k * 5 & 7) == 0 ? Blocks.CALCITE.getDefaultState() : ModBlocks.DREAMSTONE.getDefaultState());
                }
                if (far < R - 1 && far > 7.5 && r.nextInt(5) == 0) {
                    s.set(x, 0, z, r.nextInt(4) == 0 ? (r.nextBoolean() ? Blocks.POPPY : Blocks.OXEYE_DAISY) : Blocks.GRASS);
                }
            }
        }
        // a path to the edge, a fence with a gate, two trees, a pond
        for (int z = 6; z <= 12; z++) {
            s.set(0, -1, z, Blocks.DIRT_PATH).set(z % 3 == 0 ? 1 : 0, -1, z, Blocks.DIRT_PATH);
        }
        s.set(-1, 0, 12, Blocks.OAK_FENCE).set(1, 0, 12, Blocks.OAK_FENCE).set(1, 1, 12, Blocks.LANTERN);
        tree(s, -9, -4, 5, Blocks.CHERRY_LOG, Blocks.CHERRY_LEAVES);
        tree(s, 8, -6, 4, Blocks.BIRCH_LOG, Blocks.BIRCH_LEAVES);
        for (int[] p : new int[][]{{7, 5}, {8, 5}, {8, 6}, {7, 6}, {9, 5}, {8, 4}}) {
            s.set(p[0], -1, p[1], Blocks.LIGHT_BLUE_STAINED_GLASS).set(p[0], 0, p[1], Blocks.AIR);
        }
        return s.join();
    }

    private static void tree(Sketch s, int x, int z, int high, Block log, Block leaves) {
        s.post(x, 0, z, high, log.getDefaultState());
        for (int dy = -2; dy <= 2; dy++) {
            for (int dz = -3; dz <= 3; dz++) {
                for (int dx = -3; dx <= 3; dx++) {
                    if (dx * dx + dz * dz + dy * dy * 1.9 <= 7.6) {
                        s.add(x + dx, high + dy, z + dz, leaves.getDefaultState().with(Properties.PERSISTENT, true));
                    }
                }
            }
        }
    }

    /** A small house; there is more than one of them, for the hand has more than one. */
    static Sketch house(int which) {
        Sketch s = new Sketch();
        Block roof = which == 0 ? Blocks.CUT_COPPER_STAIRS : which == 1 ? Blocks.DARK_PRISMARINE_STAIRS : Blocks.MANGROVE_STAIRS;
        Block top = which == 0 ? Blocks.CUT_COPPER_SLAB : which == 1 ? Blocks.DARK_PRISMARINE_SLAB : Blocks.MANGROVE_SLAB, under = which == 0 ? Blocks.CUT_COPPER : which == 1 ? Blocks.DARK_PRISMARINE : Blocks.MANGROVE_PLANKS;
        Block wall = which == 0 ? Blocks.WHITE_TERRACOTTA : which == 1 ? Blocks.CALCITE : Blocks.BIRCH_PLANKS;
        BlockState beam = Blocks.STRIPPED_DARK_OAK_LOG.getDefaultState(), pane = Blocks.OCHRE_FROGLIGHT.getDefaultState();
        for (int z = -3; z <= 3; z++) {
            for (int x = -4; x <= 4; x++) {
                s.set(x, 0, z, Blocks.COBBLESTONE);
                boolean edge = Math.abs(x) == 4 || Math.abs(z) == 3, post = Math.abs(x) == 4 && Math.abs(z) == 3;
                for (int y = 1; y <= 3; y++) {
                    if (edge) {
                        boolean light = y == 2 && (Math.abs(x) == 4 && z == 0 || Math.abs(z) == 3 && Math.abs(x) == 2);
                        s.set(x, y, z, post ? beam : light ? pane : wall.getDefaultState());
                    }
                }
            }
        }
        for (int k = 0; k <= 4; k++) {
            for (int x = -5; x <= 5; x++) {
                if (k < 4) {
                    s.set(x, 4 + k, 4 - k, Build.stair(roof, Direction.NORTH, false)).set(x, 4 + k, k - 4, Build.stair(roof, Direction.SOUTH, false));
                } else {
                    s.set(x, 4 + k, 0, Build.slab(top, false));
                }
            }
            for (int z = -3 + k; z <= 3 - k; z++) {
                s.add(-4, 4 + k, z, wall.getDefaultState()).add(4, 4 + k, z, wall.getDefaultState());
            }
        }
        s.set(-4, 5, 0, pane).set(4, 5, 0, pane);
        for (int x = -3; x <= 3; x++) {
            s.add(x, 7, 0, under.getDefaultState());
        }
        // the door, a step, the chimney
        s.set(0, 1, 3, Blocks.SPRUCE_DOOR.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.NORTH));
        s.set(0, 2, 3, Blocks.SPRUCE_DOOR.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.NORTH).with(Properties.DOUBLE_BLOCK_HALF, net.minecraft.block.enums.DoubleBlockHalf.UPPER));
        s.set(0, 0, 4, Build.stair(Blocks.COBBLESTONE_STAIRS, Direction.NORTH, false)).set(-1, 1, 4, Blocks.POTTED_AZURE_BLUET).set(1, 3, 4, Blocks.LANTERN.getDefaultState());
        for (int y = 5; y <= 9; y++) {
            s.set(2, y, -2, Blocks.BRICKS);
        }
        s.set(2, 10, -2, Blocks.BRICK_WALL);
        return s.join();
    }

    // ------------------------------------------------------------------------------------------------ a tree stars grow on

    /** Where stars may hang on it is put into {@code tips}. */
    static Sketch tree(Random r, List<Vec3d> tips) {
        Sketch s = new Sketch();
        BlockState bark = Blocks.DARK_OAK_WOOD.getDefaultState(), light = ModBlocks.SLEEP_LOG.getDefaultState();
        // the trunk, turning a little about itself as it goes up, and the roots it stands on
        double lean = r.nextDouble() * 6.28;
        for (int y = -8; y <= 30; y++) {
            double t = Math.max(0, y) / 30.0, rad = y < 0 ? 4.4 + -y * 0.35 : 4.2 - t * 2.3, cx = Math.cos(lean + t * 2.0) * t * 4.0, cz = Math.sin(lean + t * 2.0) * t * 4.0;
            blob(s, cx, y, cz, rad, 0.7, (x2, y2, z2) -> Math.floorMod(x2 * 3 + z2 * 5 + (int)(Math.sin(y2 * 0.4 + x2) * 2), 7) == 0 ? light : bark);
        }
        for (int k = 0; k < 7; k++) {
            double a = k * 0.9 + r.nextDouble() * 0.4;
            limb(s, new Vec3d(Math.cos(a) * 2.6, 3, Math.sin(a) * 2.6), new Vec3d(Math.cos(a) * (10 + r.nextInt(5)), -9, Math.sin(a) * (10 + r.nextInt(5))), 1.9, 0.9, -1.5, bark);
        }
        // the limbs, each with limbs of its own, and at the end of every one a cloud of leaves
        for (int k = 0; k < 9; k++) {
            double a = k * 2.39996 + lean, t = 0.45 + k * 0.06, out = 17.0 - k * 1.1 + r.nextDouble() * 3.0;
            Vec3d from = new Vec3d(Math.cos(lean + t * 2.0) * t * 4.0, t * 30.0, Math.sin(lean + t * 2.0) * t * 4.0), to = from.add(Math.cos(a) * out, 7.0 + r.nextDouble() * 6.0 + k * 0.5, Math.sin(a) * out);
            limb(s, from, to, 1.7 - k * 0.07, 0.7, 2.5, bark);
            crown(s, r, to, 5.2 + r.nextDouble() * 1.8, tips);
            for (int j = 0; j < 2; j++) {
                double b = a + (j == 0 ? 0.8 : -0.8) + r.nextDouble() * 0.3;
                Vec3d mid = from.lerp(to, 0.55 + j * 0.15).add(0.0, 1.2, 0.0), end = mid.add(Math.cos(b) * 8.0, 4.0 + r.nextDouble() * 4.0, Math.sin(b) * 8.0);
                limb(s, mid, end, 0.9, 0.5, 1.0, bark);
                crown(s, r, end, 3.6 + r.nextDouble() * 1.6, tips);
            }
        }
        Vec3d head = new Vec3d(Math.cos(lean + 2.0) * 4.0, 32.0, Math.sin(lean + 2.0) * 4.0);
        crown(s, r, head.add(0.0, 5.0, 0.0), 7.0, tips);
        crown(s, r, head.add(2.0, 10.0, -1.0), 4.6, tips);
        return s;
    }

    private interface Of {
        BlockState at(int x, int y, int z);
    }

    private static void blob(Sketch s, double cx, double cy, double cz, double rad, double flat, Of of) {
        int n = (int)Math.ceil(rad);
        for (int dy = -(int)Math.ceil(rad * flat); dy <= Math.ceil(rad * flat); dy++) {
            for (int dz = -n; dz <= n; dz++) {
                for (int dx = -n; dx <= n; dx++) {
                    int x = (int)Math.round(cx) + dx, y = (int)Math.round(cy) + dy, z = (int)Math.round(cz) + dz;
                    double qx = x - cx, qy = (y - cy) / flat, qz = z - cz;
                    if (qx * qx + qy * qy + qz * qz <= rad * rad) {
                        s.set(x, y, z, of.at(x, y, z));
                    }
                }
            }
        }
    }

    private static void limb(Sketch s, Vec3d a, Vec3d b, double r0, double r1, double sag, BlockState wood) {
        int steps = (int)Math.ceil(a.distanceTo(b) * 1.4);
        for (int i = 0; i <= steps; i++) {
            double t = i / (double)steps;
            Vec3d p = a.lerp(b, t).add(0.0, Math.sin(t * Math.PI) * -sag * 0.5, 0.0);
            blob(s, p.x, p.y, p.z, Math.max(0.6, r0 + (r1 - r0) * t), 1.0, (x, y, z) -> wood);
        }
    }

    private static void crown(Sketch s, Random r, Vec3d at, double rad, List<Vec3d> tips) {
        int n = (int)Math.ceil(rad) + 1;
        BlockState leaf = ModBlocks.SLEEP_LEAVES.getDefaultState().with(Properties.PERSISTENT, true), other = Blocks.CHERRY_LEAVES.getDefaultState().with(Properties.PERSISTENT, true);
        List<Vec3d> rim = new ArrayList<>();
        for (int dy = -n; dy <= n; dy++) {
            for (int dz = -n; dz <= n; dz++) {
                for (int dx = -n; dx <= n; dx++) {
                    double q = Math.sqrt(dx * dx + dz * dz + dy * dy * 2.9);
                    double rough = Math.sin(dx * 1.7 + at.x) * 0.5 + Math.cos(dz * 1.9 + at.z) * 0.5 + Math.sin(dy * 2.3) * 0.3;
                    if (q <= rad + rough * 0.8) {
                        int x = (int)Math.round(at.x) + dx, y = (int)Math.round(at.y) + dy, z = (int)Math.round(at.z) + dz;
                        s.add(x, y, z, r.nextInt(9) == 0 ? other : leaf);
                        if (q > rad - 1.0 && r.nextInt(6) == 0) {
                            // before the leaves, not among them
                            double l = Math.max(0.5, Math.sqrt(dx * dx + dy * dy + dz * dz));
                            rim.add(new Vec3d(x + 0.5 + dx / l * 1.7, y + 0.5 + dy / l * 1.7, z + 0.5 + dz / l * 1.7));
                        }
                    }
                }
            }
        }
        java.util.Collections.shuffle(rim, r);
        tips.addAll(rim.subList(0, Math.min(rim.size(), 6)));
    }

    // ------------------------------------------------------------------------------------------------ the frame of a door as high as a hill

    /** Four of its blocks are one of the door that hangs in it. */
    static Sketch frame() {
        Sketch s = new Sketch();
        BlockState post = Blocks.STRIPPED_DARK_OAK_WOOD.getDefaultState(), trim = Blocks.DARK_OAK_PLANKS.getDefaultState();
        for (int y = -6; y <= 8; y++) {
            for (int z = -1; z <= 0; z++) {
                s.set(-1, y, z, post).set(4, y, z, post);
            }
            s.set(-2, y, 0, y % 4 == 0 ? trim : Build.stair(Blocks.DARK_OAK_STAIRS, Direction.EAST, y % 2 == 0)).set(5, y, 0, y % 4 == 0 ? trim : Build.stair(Blocks.DARK_OAK_STAIRS, Direction.WEST, y % 2 == 0));
        }
        for (int x = -2; x <= 5; x++) {
            s.set(x, 8, 0, trim).set(x, 8, -1, trim).set(x, 9, 0, x == -2 || x == 5 ? Build.slab(Blocks.DARK_OAK_SLAB, false) : trim);
            if (x > -2 && x < 5) {
                s.set(x, 10, 0, Build.slab(Blocks.DARK_OAK_SLAB, false));
            }
            for (int y = -3; y >= -7; y--) {
                s.set(x, y, 0, Blocks.STONE_BRICKS).set(x, y, 1, Blocks.STONE_BRICKS).set(x, y, 2, Blocks.STONE_BRICKS);
                if (y == -3) {
                    s.set(x, y, 3, Build.stair(Blocks.STONE_BRICK_STAIRS, Direction.NORTH, false));
                } else {
                    s.set(x, y, 3, Blocks.STONE_BRICKS);
                }
            }
            s.set(x, -1, 0, Blocks.CHISELED_STONE_BRICKS).set(x, -1, 1, Build.stair(Blocks.STONE_BRICK_STAIRS, Direction.NORTH, false)).set(x, -2, 1, Blocks.STONE_BRICKS)
                .set(x, -2, 2, Build.stair(Blocks.STONE_BRICK_STAIRS, Direction.NORTH, false)).set(x, -2, 0, Blocks.STONE_BRICKS);
        }
        s.set(1, 9, 1, Blocks.CHAIN).set(1, 8, 1, Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true));
        s.set(-2, 0, 1, Blocks.CANDLE.getDefaultState().with(CandleBlock.CANDLES, 4).with(CandleBlock.LIT, true)).set(5, 0, 1, Blocks.POTTED_FERN);
        return s;
    }
}
