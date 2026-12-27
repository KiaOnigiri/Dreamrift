package com.windykindy49.dreamrift.bed.block;

import com.windykindy49.dreamrift.bed.room.Lumen;
import com.windykindy49.dreamrift.bed.room.Room;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** What the child's room is made of. None of it can be broken: it is somebody's room. The room itself is drawn in {@link Room}. */
public final class Mats {
    static final String[] DYES = {"white", "light_gray", "gray", "black", "red", "orange", "yellow", "lime", "green", "cyan", "light_blue", "blue", "purple", "magenta", "pink", "brown"};
    public static final Words COLOR = Words.of("color", DYES), YARN = Words.of("color", Room.YARN), THREAD = Words.of("color", "white", "yellow", "red"),
        WAX = Words.of("color", "yellow", "brown", "blue", "green", "red", "black", "pink", "white"),
        WOOD = Words.of("tone", "pine", "honey", "walnut", "cherry"), INK = Words.of("ink", "plain", "stripe", "gold", "white", "blue", "rose"),
        SEAM = Words.of("seam", "none", "side", "end", "both"), METAL = Words.of("kind", "brass", "steel", "copper"), GLOW = Words.of("kind", "corridor", "bulb", "moon", "window", "moon_off", "bulb_off", "ember", "lava", "amber", "flame", "crystal"),
        PRINT = Words.of("print", "white", "fold", "red", "house0", "house1", "house2", "house3", "house4", "house5", "house6", "house7", "house8"),
        /** The inks of a picture book. */
        PRINTED = Words.of("ink", "white", "cream", "grass", "leaf", "gray", "red", "rose", "sky", "sea", "gold", "bark", "night", "orange", "violet", "sun", "lamp"),
        /** Cotton wool: the middle of a cloud, and its rim. */
        PUFF = Words.of("part", "mid", "rim"),
        PENCIL = Words.of("part", "body", "end", "cone", "tip"), STICK = Words.of("part", "body", "end", "tip"), PILE = Words.of("part", "low", "mid", "top");
    public static final BooleanProperty LIT = Properties.LIT, CUT = BooleanProperty.of("cut"), GILT = BooleanProperty.of("gilt"), STAR = BooleanProperty.of("star"), FLIP = BooleanProperty.of("flip"), GLINT = BooleanProperty.of("glint");
    public static final IntProperty TONE = IntProperty.of("tone", 0, 2), DEEP = IntProperty.of("deep", 1, 3), CX = IntProperty.of("cx", 0, 1), CY = IntProperty.of("cy", 0, 1), CZ = IntProperty.of("cz", 0, 1),
        PIC = IntProperty.of("pic", 0, 7), PIPS = IntProperty.of("pips", 0, 6), BOOK = IntProperty.of("which", 1, 3);
    public static final EnumProperty<Direction.Axis> AXIS = Properties.AXIS;
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;

    private Mats() {
    }

    // which properties a block has is asked for while it is still being made; so they are laid here first
    private static Property<?>[] making = {};

    /** A plain material with the properties given. */
    static Mat mat(Block.Settings settings, Property<?>... has) {
        return make(() -> new Mat(settings), has);
    }

    static <T extends Block> T make(java.util.function.Supplier<T> block, Property<?>... has) {
        making = has;
        try {
            return block.get();
        } finally {
            making = new Property<?>[]{};
        }
    }

    public static class Mat extends Block {
        Mat(Settings settings) {
            super(settings);
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(making);
        }
    }

    /** The ceiling, which the light of the sky goes through: that light is the air of the room (see {@link com.windykindy49.dreamrift.bed.room.RoomLight}). And panes of glass. */
    static class Clear extends Mat {
        Clear(Settings settings) {
            super(settings);
        }

        @Override
        public boolean isTransparent(BlockState state, BlockView world, BlockPos pos) {
            return true;
        }

        @Override
        public int getOpacity(BlockState state, BlockView world, BlockPos pos) {
            return 0;
        }

        /** Glass casts no shade into the corner it stands in. */
        @Override
        public float getAmbientOcclusionLightLevel(BlockState state, BlockView world, BlockPos pos) {
            return 1.0F;
        }

        @Override
        public boolean isSideInvisible(BlockState state, BlockState from, Direction direction) {
            return from.isOf(this) || super.isSideInvisible(state, from, direction);
        }
    }

    /** Something with a shape of its own: a sheet of paper, dust, a pencil that lies like a log. */
    static class Shaped extends Mat {
        private final java.util.function.Function<BlockState, VoxelShape> shape;
        private final boolean firm;

        Shaped(Settings settings, boolean firm, java.util.function.Function<BlockState, VoxelShape> shape) {
            super(settings);
            this.shape = shape;
            this.firm = firm;
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return this.shape.apply(state);
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return this.firm ? this.shape.apply(state) : VoxelShapes.empty();
        }
    }

    /** The pile of the carpet: yarn as thick as a trunk and higher than one's head. One can push through it, slowly, and it closes behind. */
    static class Pile extends Mat {
        private static final VoxelShape SHAPE = Block.createCuboidShape(3.0, 0.0, 3.0, 13.0, 16.0, 13.0);

        Pile(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            Vec3d by = state.getModelOffset(world, pos);
            return SHAPE.offset(by.x, by.y, by.z);
        }

        @Override
        public void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
            if (!(entity instanceof net.minecraft.entity.LivingEntity) || entity instanceof Small) {
                return;
            }
            entity.slowMovement(state, new Vec3d(0.72, 1.0, 0.72));
            if (world.isClient() && entity instanceof PlayerEntity && entity.age % 7 == 0 && entity.getVelocity().horizontalLengthSquared() > 0.002) {
                world.playSound(entity.getX(), entity.getY(), entity.getZ(), SoundEvents.BLOCK_WOOL_STEP, SoundCategory.BLOCKS, 0.35F, 0.6F + world.random.nextFloat() * 0.3F, false);
            }
        }
    }

    /** Whoever is small enough to run between the threads of the carpet. */
    public interface Small {
    }

    /** What hangs down and can be climbed: which is said by the tag of the game. */
    public static class Climb extends Mat {
        private static final java.util.Map<Direction, VoxelShape> SHAPES = java.util.Map.of(Direction.NORTH, Block.createCuboidShape(0.0, 0.0, 13.0, 16.0, 16.0, 16.0),
            Direction.SOUTH, Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 16.0, 3.0), Direction.WEST, Block.createCuboidShape(13.0, 0.0, 0.0, 16.0, 16.0, 16.0),
            Direction.EAST, Block.createCuboidShape(0.0, 0.0, 0.0, 3.0, 16.0, 16.0));

        Climb(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPES.get(state.get(FACING));
        }
    }

    /** The same with nothing behind it: whoever goes on is held by it, and so goes up, as at a ladder. */
    public static final class Strap extends Climb {
        private static final java.util.Map<Direction, VoxelShape> HOLDS = java.util.Map.of(Direction.NORTH, Block.createCuboidShape(0.0, 0.0, 15.0, 16.0, 16.0, 16.0),
            Direction.SOUTH, Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 16.0, 1.0), Direction.WEST, Block.createCuboidShape(15.0, 0.0, 0.0, 16.0, 16.0, 16.0),
            Direction.EAST, Block.createCuboidShape(0.0, 0.0, 0.0, 1.0, 16.0, 16.0));

        Strap(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return HOLDS.get(state.get(FACING));
        }
    }

    static int glow(BlockState state) {
        return Lumen.glow(state.get(GLOW));
    }

    /** A block of the room, written as {@link Room} writes it. */
    public static BlockState state(String written) {
        int b = written.indexOf('[');
        Block block = net.minecraft.registry.Registries.BLOCK.get(new net.minecraft.util.Identifier(b < 0 ? written : written.substring(0, b)));
        if (block == Blocks.AIR && !written.equals("minecraft:air")) {
            throw new IllegalStateException("the room asks for " + written + ", and there is no such block");
        }
        BlockState state = block.getDefaultState();
        if (b >= 0) {
            for (String one : written.substring(b + 1, written.length() - 1).split(",")) {
                int e = one.indexOf('=');
                Property<?> p = block.getStateManager().getProperty(one.substring(0, e));
                if (p == null) {
                    throw new IllegalStateException(written + ": the block has nothing called " + one.substring(0, e));
                }
                state = with(state, p, one.substring(e + 1), written);
            }
        }
        return state;
    }

    private static <T extends Comparable<T>> BlockState with(BlockState state, Property<T> p, String value, String written) {
        return state.with(p, p.parse(value).orElseThrow(() -> new IllegalStateException(written + ": " + p.getName() + " cannot be " + value)));
    }

    static BlockState facing(Block block, ItemPlacementContext ctx) {
        return block.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
    }
}
