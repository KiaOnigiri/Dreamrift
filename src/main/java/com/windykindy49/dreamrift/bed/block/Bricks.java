package com.windykindy49.dreamrift.bed.block;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.BedSounds;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;

/** The bricks of the toy box: sixteen colours of six shapes. They go on with a click and come off with a click, and nothing burns them. */
public final class Bricks {
    public enum Form {
        CUBE("cube"), PLATE("plate"), SLOPE("slope"), HALF("half"), PILLAR("pillar"), CLEAR("clear");

        public final String id;

        Form(String id) {
            this.id = id;
        }
    }

    /** By shape and by colour. */
    public static final Block[][] BLOCKS = new Block[Form.values().length][DyeColor.values().length];
    public static final Item[][] ITEMS = new Item[Form.values().length][DyeColor.values().length];
    public static final BooleanProperty STUDS = BooleanProperty.of("studs");
    private static final BlockSoundGroup CLICK = new BlockSoundGroup(1.0F, 1.0F, BedSounds.BRICK_OFF, net.minecraft.sound.SoundEvents.BLOCK_BONE_BLOCK_STEP, BedSounds.BRICK_ON, net.minecraft.sound.SoundEvents.BLOCK_BONE_BLOCK_HIT,
        net.minecraft.sound.SoundEvents.BLOCK_BONE_BLOCK_FALL);

    private Bricks() {
    }

    static void init() {
        for (Form form : Form.values()) {
            for (DyeColor color : DyeColor.values()) {
                FabricBlockSettings s = FabricBlockSettings.create().mapColor(color.getMapColor()).strength(0.0F, 6.0F).sounds(CLICK).allowsSpawning((st, w, p, t) -> false);
                Block b = switch (form) {
                    case CUBE -> new Cube(s);
                    case PLATE -> new Plate(s.nonOpaque());
                    case SLOPE -> new Slope(s.nonOpaque());
                    case HALF -> new Half(s.nonOpaque());
                    case PILLAR -> new Pillar(s.nonOpaque());
                    case CLEAR -> new Glassy(s.nonOpaque().solidBlock((st, w, p) -> false).suffocates((st, w, p) -> false).blockVision((st, w, p) -> false));
                };
                String name = "bed_brick_" + form.id + "_" + color.getName();
                BLOCKS[form.ordinal()][color.getId()] = BedBlocks.add(name, b);
                ITEMS[form.ordinal()][color.getId()] = Registry.register(Registries.ITEM, Dreamrift.id(name), new BlockItem(b, new FabricItemSettings().fireproof()));
                if (form == Form.CLEAR) {
                    BedBlocks.GLASS.add(b);
                } else if (form == Form.SLOPE) {
                    BedBlocks.CUTOUT.add(b);
                }
            }
        }
    }

    public static List<Item> all() {
        List<Item> out = new ArrayList<>();
        for (Item[] row : ITEMS) {
            out.addAll(List.of(row));
        }
        return out;
    }

    /** What one's hand closes on in the bucket: some of one shape and colour. */
    public static ItemStack handful(Random random) {
        int[] odds = {0, 0, 0, 0, 1, 1, 2, 3, 3, 4, 5};
        return new ItemStack(ITEMS[odds[random.nextInt(odds.length)]][random.nextInt(16)], 12 + random.nextInt(9));
    }

    static boolean isBrick(BlockState s) {
        return s.getBlock() instanceof Studded;
    }

    /** Has studs on top, which are not drawn where something stands on them. */
    abstract static class Studded extends Block {
        Studded(Settings settings) {
            super(settings);
        }

        static boolean bare(BlockView world, BlockPos pos) {
            BlockState up = world.getBlockState(pos.up());
            return !Block.isFaceFullSquare(up.getCullingShape(world, pos.up()), Direction.DOWN) && !(up.getBlock() instanceof Studded && !(up.getBlock() instanceof Half && up.get(Properties.BLOCK_HALF) == BlockHalf.TOP)
                && !(up.getBlock() instanceof Pillar && up.get(Properties.AXIS) != Direction.Axis.Y));
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            return this.getDefaultState().with(STUDS, bare(ctx.getWorld(), ctx.getBlockPos()));
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState from, WorldAccess world, BlockPos pos, BlockPos fromPos) {
            return direction == Direction.UP ? state.with(STUDS, bare(world, pos)) : state;
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(STUDS);
        }

        @Override
        public BlockState rotate(BlockState state, net.minecraft.util.BlockRotation rotation) {
            return state.contains(Mats.FACING) ? state.with(Mats.FACING, rotation.rotate(state.get(Mats.FACING))) : state;
        }
    }

    static final class Cube extends Studded {
        Cube(Settings settings) {
            super(settings);
        }
    }

    static final class Glassy extends Studded {
        Glassy(Settings settings) {
            super(settings);
        }

        @Override
        public boolean isTransparent(BlockState state, BlockView world, BlockPos pos) {
            return true;
        }

        @Override
        public boolean isSideInvisible(BlockState state, BlockState from, Direction direction) {
            return from.isOf(this) || super.isSideInvisible(state, from, direction);
        }

        @Override
        public VoxelShape getCameraCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return VoxelShapes.empty();
        }

        @Override
        public float getAmbientOcclusionLightLevel(BlockState state, BlockView world, BlockPos pos) {
            return 1.0F;
        }
    }

    static final class Plate extends Studded {
        private static final VoxelShape SHAPE = Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 5.0, 16.0);

        Plate(Settings settings) {
            super(settings);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            return this.getDefaultState().with(STUDS, true);
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState from, WorldAccess world, BlockPos pos, BlockPos fromPos) {
            return state;
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }
    }

    static final class Half extends Studded {
        private static final EnumProperty<BlockHalf> HALF = Properties.BLOCK_HALF;
        private static final VoxelShape LOW = Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), HIGH = Block.createCuboidShape(0.0, 8.0, 0.0, 16.0, 16.0, 16.0);

        Half(Settings settings) {
            super(settings);
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(STUDS, HALF);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            Direction side = ctx.getSide();
            boolean top = side == Direction.DOWN || side != Direction.UP && ctx.getHitPos().y - ctx.getBlockPos().getY() > 0.5;
            return this.getDefaultState().with(HALF, top ? BlockHalf.TOP : BlockHalf.BOTTOM).with(STUDS, !top || bare(ctx.getWorld(), ctx.getBlockPos()));
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState from, WorldAccess world, BlockPos pos, BlockPos fromPos) {
            return direction == Direction.UP && state.get(HALF) == BlockHalf.TOP ? state.with(STUDS, bare(world, pos)) : state;
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return state.get(HALF) == BlockHalf.TOP ? HIGH : LOW;
        }
    }

    static final class Pillar extends Studded {
        private static final VoxelShape X = Block.createCuboidShape(0.0, 3.0, 3.0, 16.0, 13.0, 13.0), Y = Block.createCuboidShape(3.0, 0.0, 3.0, 13.0, 16.0, 13.0), Z = Block.createCuboidShape(3.0, 3.0, 0.0, 13.0, 13.0, 16.0);

        Pillar(Settings settings) {
            super(settings);
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(STUDS, Properties.AXIS);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            return super.getPlacementState(ctx).with(Properties.AXIS, ctx.getSide().getAxis());
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return switch (state.get(Properties.AXIS)) {
                case X -> X;
                case Y -> Y;
                default -> Z;
            };
        }
    }

    /** Rises to the side it faces away from. One walks up it as up a stair, but without the steps. */
    static final class Slope extends Studded {
        private static final java.util.Map<Direction, VoxelShape> SHAPES = new java.util.EnumMap<>(Direction.class);

        static {
            for (Direction d : Direction.Type.HORIZONTAL) {
                VoxelShape s = VoxelShapes.empty();
                for (int k = 0; k < 8; k++) {
                    double a = k * 2.0, h = a + 2.0;
                    s = VoxelShapes.union(s, switch (d) {
                        // it faces d: low there, high at the other side
                        case NORTH -> Block.createCuboidShape(0.0, 0.0, a, 16.0, h, 16.0);
                        case SOUTH -> Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, h, 16.0 - a);
                        case WEST -> Block.createCuboidShape(a, 0.0, 0.0, 16.0, h, 16.0);
                        default -> Block.createCuboidShape(0.0, 0.0, 0.0, 16.0 - a, h, 16.0);
                    });
                }
                SHAPES.put(d, s.simplify());
            }
        }

        Slope(Settings settings) {
            super(settings);
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(Mats.FACING);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            return this.getDefaultState().with(Mats.FACING, ctx.getHorizontalPlayerFacing().getOpposite());
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState from, WorldAccess world, BlockPos pos, BlockPos fromPos) {
            return state;
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPES.get(state.get(Mats.FACING));
        }
    }
}
