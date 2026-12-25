package com.windykindy49.dreamrift.bed.block;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.night.NightRun;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** What there is in the room to be switched on, from the seventh night on, the cords that lead there, and the coloured lights over the bed. */
public final class Switches {
    public static final Words KIND = Words.of("kind", "rocker", "button", "box", "tassel");
    /** Which cell of a switch it is: a switch is larger than a block, and stands in several. The middle one shows it. */
    public static final IntProperty PART = IntProperty.of("part", 0, 8);
    public static final int MIDDLE = 4;
    public static final IntProperty HUE = IntProperty.of("hue", 0, 5);
    public static final BooleanProperty BULB = BooleanProperty.of("bulb");
    /** How a cord runs: from the left and down a wall; down a wall; down a wall and away from it over the floor; over the floor; over the floor and round to the right; freely down. */
    public static final Words RUN = Words.of("run", "start", "down", "foot", "floor", "turn", "hang"), TONE = Words.of("tone", "green", "white", "gold");
    /** The cells of each kind besides the middle one, in blocks to the right, up and back, as one stands before it. */
    private static final Map<String, List<int[]>> CELLS = Map.of(
        "rocker", List.of(new int[]{-1, -1, 0}, new int[]{0, -1, 0}, new int[]{1, -1, 0}, new int[]{-1, 0, 0}, new int[]{1, 0, 0}, new int[]{-1, 1, 0}, new int[]{0, 1, 0}, new int[]{1, 1, 0}),
        "button", List.of(new int[]{-1, 0, 0}, new int[]{1, 0, 0}, new int[]{-1, 1, 0}, new int[]{0, 1, 0}, new int[]{1, 1, 0}),
        "box", List.of(new int[]{1, 0, 0}),
        "tassel", List.of(new int[]{0, -1, 0}, new int[]{0, 1, 0}));
    /** A switch at the wall, a button on the foot of a lamp, a box on a cord, the tassel of a curtain. A small lamp in it burns while the light that it is for does not. */
    public static final Block SWITCH = BedBlocks.add("bed_switch", Mats.make(() -> new Switch(BedBlocks.room(MapColor.OFF_WHITE, BedSounds.PLASTIC).nonOpaque()
        .luminance(s -> s.get(PART) != MIDDLE ? 0 : s.get(Properties.LIT) ? 2 : 8)), Mats.FACING, KIND, Properties.LIT, PART));
    public static final Block WIRE = BedBlocks.add("bed_wire", Mats.make(() -> new Wire(BedBlocks.room(MapColor.GREEN, BedSounds.PLASTIC).nonOpaque().noCollision()), Mats.FACING, RUN, TONE));
    /** Coloured lights on a cord. */
    public static final Block FAIRY = BedBlocks.add("bed_fairy", Mats.make(() -> new Fairy(BedBlocks.room(MapColor.GREEN, BedSounds.PLASTIC).nonOpaque().noCollision().luminance(s -> s.get(Properties.LIT) && s.get(BULB) ? 12 : 0)), Properties.LIT, HUE, BULB));

    private Switches() {
    }

    static void init() {
        BedBlocks.CUTOUT.add(FAIRY);
        BedBlocks.CUTOUT.add(SWITCH);
        BedBlocks.CUTOUT.add(WIRE);
    }

    /** So far to the right, up and back from a switch that looks that way: right as one stands before it. */
    private static int[] turned(Direction looks, int[] c) {
        Direction right = looks.rotateYCounterclockwise(), back = looks.getOpposite();
        return new int[]{right.getOffsetX() * c[0] + back.getOffsetX() * c[2], c[1], right.getOffsetZ() * c[0] + back.getOffsetZ() * c[2]};
    }

    /** The whole of a switch around the block it is hung at. */
    public static Map<BlockPos, BlockState> whole(BlockPos at, Direction looks, String kind, boolean lit) {
        Map<BlockPos, BlockState> all = new HashMap<>();
        BlockState s = SWITCH.getDefaultState().with(Mats.FACING, looks).with(KIND, kind).with(Properties.LIT, lit);
        all.put(at, s.with(PART, MIDDLE));
        List<int[]> cells = CELLS.get(kind);
        for (int i = 0; i < cells.size(); i++) {
            int[] o = turned(looks, cells.get(i));
            all.put(at.add(o[0], o[1], o[2]), s.with(PART, i < MIDDLE ? i : i + 1));
        }
        return all;
    }

    static final class Fairy extends Mats.Mat {
        private static final VoxelShape SHAPE = Block.createCuboidShape(0.0, 2.0, 0.0, 5.0, 16.0, 16.0);

        Fairy(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }
    }

    /** A cord is only looked at: one reaches through it for what is behind. */
    static final class Wire extends Mats.Mat {
        Wire(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return VoxelShapes.empty();
        }
    }

    static final class Switch extends Mats.Mat {
        /** Its body, in sixteenths of a block round the middle cell, as it looks north. */
        private static final Map<String, double[]> BODY = Map.of("rocker", new double[]{-13, -14, 12, 29, 30, 16}, "button", new double[]{-6, 0, 4, 22, 26, 16},
            "box", new double[]{-12, 0, 1, 16, 13, 15}, "tassel", new double[]{1, -14, 1, 15, 32, 15});
        private final Map<BlockState, VoxelShape> shapes = new HashMap<>();

        Switch(Settings settings) {
            super(settings);
            for (BlockState s : this.getStateManager().getStates()) {
                double[] b = BODY.get(s.get(KIND));
                int part = s.get(PART);
                List<int[]> cells = CELLS.get(s.get(KIND));
                int i = part < MIDDLE ? part : part - 1;
                Direction looks = s.get(Mats.FACING);
                int[] o = part == MIDDLE || i >= cells.size() ? new int[3] : turned(looks, cells.get(i));
                VoxelShape all = switch (looks) {
                    case EAST -> VoxelShapes.cuboid((16 - b[5]) / 16, b[1] / 16, b[0] / 16, (16 - b[2]) / 16, b[4] / 16, b[3] / 16);
                    case SOUTH -> VoxelShapes.cuboid((16 - b[3]) / 16, b[1] / 16, (16 - b[5]) / 16, (16 - b[0]) / 16, b[4] / 16, (16 - b[2]) / 16);
                    case WEST -> VoxelShapes.cuboid(b[2] / 16, b[1] / 16, (16 - b[3]) / 16, b[5] / 16, b[4] / 16, (16 - b[0]) / 16);
                    default -> VoxelShapes.cuboid(b[0] / 16, b[1] / 16, b[2] / 16, b[3] / 16, b[4] / 16, b[5] / 16);
                };
                this.shapes.put(s, all.offset(-o[0], -o[1], -o[2]));
            }
        }

        /** Whichever cell of it one looks at, it is the whole that one has hold of. */
        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return this.shapes.getOrDefault(state, VoxelShapes.fullCube());
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            // (each cell of it holds what is in it; the tassel gives way)
            return state.get(KIND).equals("tassel") ? VoxelShapes.empty() : VoxelShapes.combineAndSimplify(this.getOutlineShape(state, world, pos, context), VoxelShapes.fullCube(), net.minecraft.util.function.BooleanBiFunction.AND);
        }

        @Override
        public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos, net.minecraft.entity.ai.pathing.NavigationType type) {
            return state.get(KIND).equals("tassel");
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (hand == Hand.OFF_HAND) {
                return ActionResult.PASS;
            }
            if (!world.isClient() && player instanceof ServerPlayerEntity sp) {
                NightRun run = Rooms.run(player);
                if (run != null) {
                    run.bogeyman.touched(sp, state.get(KIND));
                }
            }
            return ActionResult.success(world.isClient());
        }
    }
}
