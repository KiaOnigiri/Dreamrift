package com.windykindy49.dreamrift.world;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.block.enums.SlabType;
import net.minecraft.block.enums.StairShape;
import net.minecraft.block.enums.WallShape;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.EmptyBlockView;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * What the builders of the mod build with. A thing is first drawn whole as a {@link Sketch}, in its own measure with its middle at
 * nought: rounds and rings, towers that narrow, roofs that come to a point, arches, stairs that wind. Then what must lean on its
 * neighbours (panes, fences, walls, the corners of stairs) is joined up, and only then is it set down in a world, or in the part of
 * a chunk that holds it. So a builder never has to think about where a chunk ends, and a thing can be looked at before it stands anywhere.
 */
public final class Build {
    private Build() {
    }

    /** Where blocks are put. */
    public interface Canvas {
        void lay(int x, int y, int z, BlockState state);
    }

    public static BlockState stair(Block stairs, Direction rises, boolean hanging) {
        return stairs.getDefaultState().with(StairsBlock.FACING, rises).with(StairsBlock.HALF, hanging ? BlockHalf.TOP : BlockHalf.BOTTOM);
    }

    public static BlockState slab(Block slab, boolean upper) {
        return slab.getDefaultState().with(SlabBlock.TYPE, upper ? SlabType.TOP : SlabType.BOTTOM);
    }

    public static BlockState pillar(Block pillar, Direction.Axis axis) {
        return pillar.getDefaultState().with(Properties.AXIS, axis);
    }

    /** The way from a spot toward the middle, along whichever axis it is further out on. */
    public static Direction inward(int dx, int dz) {
        return Math.abs(dx) >= Math.abs(dz) ? (dx > 0 ? Direction.WEST : Direction.EAST) : (dz > 0 ? Direction.NORTH : Direction.SOUTH);
    }

    /** Whether a spot lies in the round of this radius (a half is added, so a round of 3 is seven across with clipped corners). */
    public static boolean round(int dx, int dz, double r) {
        return dx * dx + dz * dz <= (r + 0.5) * (r + 0.5);
    }

    /** Whether a spot lies on the rim of the round of this radius: in it, with something next to it that is not. */
    public static boolean rim(int dx, int dz, double r) {
        return round(dx, dz, r) && !(round(dx + 1, dz, r) && round(dx - 1, dz, r) && round(dx, dz + 1, r) && round(dx, dz - 1, r));
    }

    /** A thing drawn before it is built. */
    public static final class Sketch {
        private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();

        public Sketch set(int x, int y, int z, BlockState state) {
            if (state != null) {
                this.blocks.put(new BlockPos(x, y, z), state);
            }
            return this;
        }

        public Sketch set(int x, int y, int z, Block block) {
            return this.set(x, y, z, block.getDefaultState());
        }

        /** Puts a block only where nothing is drawn yet. */
        public Sketch add(int x, int y, int z, BlockState state) {
            if (state != null) {
                this.blocks.putIfAbsent(new BlockPos(x, y, z), state);
            }
            return this;
        }

        public Sketch clear(int x, int y, int z) {
            this.blocks.remove(new BlockPos(x, y, z));
            return this;
        }

        public BlockState get(int x, int y, int z) {
            return this.blocks.get(new BlockPos(x, y, z));
        }

        public boolean has(int x, int y, int z) {
            return this.blocks.containsKey(new BlockPos(x, y, z));
        }

        public int size() {
            return this.blocks.size();
        }

        public void each(BiConsumer<BlockPos, BlockState> to) {
            this.blocks.forEach(to);
        }

        // ---- shapes

        /** A filled round, one block thick. */
        public Sketch disc(int cx, int y, int cz, double r, BlockState state) {
            int n = (int)Math.ceil(r + 1);
            for (int dz = -n; dz <= n; dz++) {
                for (int dx = -n; dx <= n; dx++) {
                    if (round(dx, dz, r)) {
                        this.set(cx + dx, y, cz + dz, state);
                    }
                }
            }
            return this;
        }

        /** The rim of a round, one block thick. */
        public Sketch ring(int cx, int y, int cz, double r, BlockState state) {
            int n = (int)Math.ceil(r + 1);
            for (int dz = -n; dz <= n; dz++) {
                for (int dx = -n; dx <= n; dx++) {
                    if (rim(dx, dz, r)) {
                        this.set(cx + dx, y, cz + dz, state);
                    }
                }
            }
            return this;
        }

        /** What a wall is made of at a spot of it: how high up, and how far round (0 east, turning by south). Null leaves a gap. */
        public interface Wall {
            BlockState at(int up, double angle, int dx, int dz);
        }

        /** A round wall, hollow, from y up for so many courses. */
        public Sketch tube(int cx, int y, int cz, double r, int height, Wall wall) {
            int n = (int)Math.ceil(r + 1);
            for (int up = 0; up < height; up++) {
                for (int dz = -n; dz <= n; dz++) {
                    for (int dx = -n; dx <= n; dx++) {
                        if (rim(dx, dz, r)) {
                            this.set(cx + dx, y + up, cz + dz, wall.at(up, Math.atan2(dz, dx), dx, dz));
                        }
                    }
                }
            }
            return this;
        }

        /**
         * A roof that comes to a point over a round: rings of stairs that step in and up, each stair rising toward the middle, the
         * corners of each ring filled with whole blocks, a block at the very top. Returns the height of its point.
         */
        public int cone(int cx, int y, int cz, int r, Block stairs, Block whole, Block slabs) {
            int up = 0;
            for (int k = r; k >= 1; k--, up++) {
                for (int dz = -k - 1; dz <= k + 1; dz++) {
                    for (int dx = -k - 1; dx <= k + 1; dx++) {
                        if (!rim(dx, dz, k)) {
                            continue;
                        }
                        boolean corner = Math.abs(Math.abs(dx) - Math.abs(dz)) <= (k >= 3 ? 1 : 0) && k > 1;
                        this.set(cx + dx, y + up, cz + dz, corner ? slab(slabs, false) : stair(stairs, inward(dx, dz), false));
                        // under the eaves of each ring the one below is closed in
                        if (up > 0) {
                            this.add(cx + dx, y + up - 1, cz + dz, whole.getDefaultState());
                        }
                    }
                }
            }
            this.set(cx, y + up, cz, slab(slabs, false));
            this.add(cx, y + up - 1, cz, whole.getDefaultState());
            return y + up;
        }

        /** A dome over a round: shells of blocks, open inside. */
        public Sketch dome(int cx, int y, int cz, double r, double squash, Wall wall) {
            int n = (int)Math.ceil(r + 1);
            for (int up = 0; up <= n; up++) {
                for (int dz = -n; dz <= n; dz++) {
                    for (int dx = -n; dx <= n; dx++) {
                        double d = Math.sqrt(dx * dx + dz * dz + (up / squash) * (up / squash));
                        if (d <= r + 0.5 && d > r - 0.5) {
                            this.set(cx + dx, y + up, cz + dz, wall.at(up, Math.atan2(dz, dx), dx, dz));
                        }
                    }
                }
            }
            return this;
        }

        /** A stair that winds up round a middle, turning by south: one step to a course, each with a slab of landing behind it. */
        public Sketch spiral(int cx, int y, int cz, int r, int height, Block stairs, Block slabs, double from) {
            for (int up = 0; up < height; up++) {
                double a = from + up * (Math.PI * 2.0 / Math.max(8, r * 6));
                int dx = (int)Math.round(Math.cos(a) * r), dz = (int)Math.round(Math.sin(a) * r);
                // a step rises the way the stair turns
                Direction rises = Math.abs(Math.cos(a)) > Math.abs(Math.sin(a)) ? (Math.cos(a) > 0 ? Direction.SOUTH : Direction.NORTH) : (Math.sin(a) > 0 ? Direction.WEST : Direction.EAST);
                this.set(cx + dx, y + up, cz + dz, stair(stairs, rises, false));
            }
            return this;
        }

        /** An upright line of one block. */
        public Sketch post(int x, int y, int z, int height, BlockState state) {
            for (int up = 0; up < height; up++) {
                this.set(x, y + up, z, state);
            }
            return this;
        }

        /** A box filled with one block. */
        public Sketch box(int x0, int y0, int z0, int x1, int y1, int z1, BlockState state) {
            for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++) {
                for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) {
                    for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) {
                        this.set(x, y, z, state);
                    }
                }
            }
            return this;
        }

        /**
         * An arch between two posts that stand along one axis: the posts, and over them stairs hung upside down that step in toward
         * the middle, with whole blocks across the top. The opening is as wide as the span and as high as told.
         */
        public Sketch arch(int x0, int z0, int x1, int z1, int y, int opening, BlockState post, Block stairs, BlockState top) {
            boolean alongX = z0 == z1;
            int span = alongX ? Math.abs(x1 - x0) : Math.abs(z1 - z0);
            Direction toFirst = alongX ? (x0 < x1 ? Direction.WEST : Direction.EAST) : (z0 < z1 ? Direction.NORTH : Direction.SOUTH);
            this.post(x0, y, z0, opening, post).post(x1, y, z1, opening, post);
            for (int k = 0; k <= span; k++) {
                int x = alongX ? x0 + (x1 > x0 ? k : -k) : x0, z = alongX ? z0 : z0 + (z1 > z0 ? k : -k);
                this.set(x, y + opening, z, top);
                if (k == 1 && span >= 4) {
                    this.set(x, y + opening - 1, z, stair(stairs, toFirst, true));
                } else if (k == span - 1 && span >= 4) {
                    this.set(x, y + opening - 1, z, stair(stairs, toFirst.getOpposite(), true));
                }
            }
            return this;
        }

        // ---- joining up

        private static boolean whole(BlockState state) {
            return state != null && state.isFullCube(EmptyBlockView.INSTANCE, BlockPos.ORIGIN);
        }

        /** Panes, fences and walls take hold of what stands next to them; stairs turn their corners. Called once, when the drawing is done. */
        public Sketch join() {
            Map<BlockPos, BlockState> joined = new LinkedHashMap<>();
            for (Map.Entry<BlockPos, BlockState> e : this.blocks.entrySet()) {
                BlockPos p = e.getKey();
                BlockState s = e.getValue();
                Block b = s.getBlock();
                if (b instanceof PaneBlock || b instanceof FenceBlock) {
                    for (Direction d : Direction.Type.HORIZONTAL) {
                        BlockState next = this.blocks.get(p.offset(d));
                        boolean holds = next != null && (whole(next) || next.getBlock() instanceof PaneBlock && b instanceof PaneBlock || next.getBlock() instanceof FenceBlock && b instanceof FenceBlock
                            || next.getBlock() instanceof WallBlock && b instanceof PaneBlock);
                        s = s.with(d == Direction.NORTH ? Properties.NORTH : d == Direction.SOUTH ? Properties.SOUTH : d == Direction.EAST ? Properties.EAST : Properties.WEST, holds);
                    }
                } else if (b instanceof WallBlock) {
                    boolean above = this.blocks.containsKey(p.up());
                    int sides = 0;
                    boolean ns = true, ew = true;
                    for (Direction d : Direction.Type.HORIZONTAL) {
                        BlockState next = this.blocks.get(p.offset(d));
                        boolean holds = next != null && (whole(next) || next.getBlock() instanceof WallBlock || next.getBlock() instanceof PaneBlock);
                        WallShape shape = !holds ? WallShape.NONE : above ? WallShape.TALL : WallShape.LOW;
                        s = s.with(d == Direction.NORTH ? WallBlock.NORTH_SHAPE : d == Direction.SOUTH ? WallBlock.SOUTH_SHAPE : d == Direction.EAST ? WallBlock.EAST_SHAPE : WallBlock.WEST_SHAPE, shape);
                        if (holds) {
                            sides++;
                        }
                        if (d.getAxis() == Direction.Axis.Z) {
                            ns &= holds;
                        } else {
                            ew &= holds;
                        }
                    }
                    // a wall that only runs straight through needs no post; anything else does
                    s = s.with(WallBlock.UP, !(sides == 2 && (ns || ew)) || above && !(this.blocks.get(p.up()).getBlock() instanceof WallBlock));
                } else if (b instanceof StairsBlock) {
                    s = s.with(StairsBlock.SHAPE, this.corner(p, s));
                }
                joined.put(p, s);
            }
            this.blocks.clear();
            this.blocks.putAll(joined);
            return this;
        }

        private StairShape corner(BlockPos p, BlockState s) {
            Direction facing = s.get(StairsBlock.FACING);
            BlockHalf half = s.get(StairsBlock.HALF);
            BlockState front = this.blocks.get(p.offset(facing));
            if (front != null && front.getBlock() instanceof StairsBlock && front.get(StairsBlock.HALF) == half) {
                Direction f = front.get(StairsBlock.FACING);
                if (f.getAxis() != facing.getAxis()) {
                    return f == facing.rotateYCounterclockwise() ? StairShape.OUTER_LEFT : StairShape.OUTER_RIGHT;
                }
            }
            BlockState back = this.blocks.get(p.offset(facing.getOpposite()));
            if (back != null && back.getBlock() instanceof StairsBlock && back.get(StairsBlock.HALF) == half) {
                Direction f = back.get(StairsBlock.FACING);
                if (f.getAxis() != facing.getAxis()) {
                    return f == facing.rotateYCounterclockwise() ? StairShape.INNER_LEFT : StairShape.INNER_RIGHT;
                }
            }
            return StairShape.STRAIGHT;
        }

        /**
         * The same drawing turned about its nought, so that what was drawn towards the south now looks this way. What was to the
         * right of one looking south stays to the right.
         */
        public Sketch turned(Direction front) {
            net.minecraft.util.BlockRotation turn = switch (front) {
                case WEST -> net.minecraft.util.BlockRotation.CLOCKWISE_90;
                case NORTH -> net.minecraft.util.BlockRotation.CLOCKWISE_180;
                case EAST -> net.minecraft.util.BlockRotation.COUNTERCLOCKWISE_90;
                default -> net.minecraft.util.BlockRotation.NONE;
            };
            Sketch out = new Sketch();
            this.blocks.forEach((p, s) -> out.blocks.put(p.rotate(turn), s.rotate(turn)));
            return out;
        }

        /** Sets the drawing down with its nought at this spot. */
        public void into(Canvas canvas, int ox, int oy, int oz) {
            this.blocks.forEach((p, s) -> canvas.lay(ox + p.getX(), oy + p.getY(), oz + p.getZ(), s));
        }
    }

    /** Air, for cutting a way through something drawn. */
    public static final BlockState AIR = Blocks.AIR.getDefaultState();
}
