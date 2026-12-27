package com.windykindy49.dreamrift.hotel.block;

import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.AbstractGlassBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.state.property.Property;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.Hand;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.EmptyBlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

/** What the floors above the twentieth number are made of: sheets on lines, water that stands under the ceiling, furniture that has gone up there, drops that wait. */
public final class Upper {
    private Upper() {
    }

    // ------------------------------------------------------------------------------------------------ the linen floor

    /** A sheet on a line. One walks through it, and it opens before whoever does; nobody sees through it, but under its hem one sees feet. */
    public static class Sheet extends Furniture.Coloured implements Connects {
        public static final EnumProperty<Furniture.Curtain.Height> HEIGHT = Furniture.Curtain.HEIGHT;
        public static final BooleanProperty PARTED = BooleanProperty.of("parted");
        /** For how long it hangs open behind somebody, in ticks. */
        private static final int SWINGS = 12;

        public Sheet(Settings settings) {
            super(settings, 0.0, 0.0, 7.0, 16.0, 16.0, 9.0);
            this.setDefaultState(this.getDefaultState().with(COLOR, net.minecraft.util.DyeColor.WHITE).with(HEIGHT, Furniture.Curtain.Height.SINGLE).with(PARTED, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, COLOR, HEIGHT, PARTED);
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return VoxelShapes.empty();
        }

        @Override
        public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos, NavigationType type) {
            return true;
        }

        private boolean joins(BlockState state, BlockState other) {
            return other.isOf(this) && other.get(FACING).getAxis() == state.get(FACING).getAxis();
        }

        @Override
        public BlockState connected(BlockState state, BlockView world, BlockPos pos) {
            boolean up = this.joins(state, world.getBlockState(pos.up())), down = this.joins(state, world.getBlockState(pos.down()));
            return state.with(HEIGHT, up && down ? Furniture.Curtain.Height.MIDDLE : up ? Furniture.Curtain.Height.BOTTOM : down ? Furniture.Curtain.Height.TOP : Furniture.Curtain.Height.SINGLE);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            return this.connected(super.getPlacementState(ctx), ctx.getWorld(), ctx.getBlockPos());
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction dir, BlockState other, WorldAccess world, BlockPos pos, BlockPos from) {
            return dir.getAxis() == Direction.Axis.Y ? this.connected(state, world, pos) : state;
        }

        /** The whole length of cloth, from the line to the hem. */
        @Override
        protected List<BlockPos> whole(BlockState state, World world, BlockPos pos) {
            List<BlockPos> out = new ArrayList<>();
            BlockPos p = pos.toImmutable();
            while (this.joins(state, world.getBlockState(p.up())) && out.size() < 16) {
                p = p.up();
            }
            for (; this.joins(state, world.getBlockState(p)) && out.size() < 16; p = p.down()) {
                out.add(p);
            }
            return out;
        }

        @Override
        public void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
            if (world.isClient() || state.get(PARTED) || !(entity instanceof LivingEntity) || entity.isSpectator()) {
                return;
            }
            // (only the cloth itself gives way, not the air on either side of it in the same block)
            if (!entity.getBoundingBox().intersects(this.shapes.get(state.get(FACING)).getBoundingBox().offset(pos))) {
                return;
            }
            this.part(state, world, pos, true);
            world.playSound(null, pos, HotelSounds.SHEET, SoundCategory.BLOCKS, 0.4F, 0.95F + world.random.nextFloat() * 0.1F);
        }

        public void part(BlockState state, World world, BlockPos pos, boolean on) {
            for (BlockPos p : this.whole(state, world, pos)) {
                BlockState st = world.getBlockState(p);
                if (st.isOf(this) && st.get(PARTED) != on) {
                    world.setBlockState(p, st.with(PARTED, on), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                    if (on) {
                        world.scheduleBlockTick(p, this, SWINGS);
                    }
                }
            }
        }

        @Override
        public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            if (!state.get(PARTED)) {
                return;
            }
            Box cloth = this.shapes.get(state.get(FACING)).getBoundingBox().offset(pos);
            for (BlockPos p : this.whole(state, world, pos)) {
                cloth = cloth.union(new Box(p));
            }
            if (!world.getEntitiesByClass(LivingEntity.class, cloth, e -> !e.isSpectator()).isEmpty()) {
                world.scheduleBlockTick(pos, this, 6);
                return;
            }
            this.part(state, world, pos, false);
        }
    }

    /** Folded linen, as high as a block: white sheets, and between them others in a colour one can choose. */
    public static class Linen extends Furniture.Coloured {
        public Linen(Settings settings) {
            super(settings, 0.0, 0.0, 0.0, 16.0, 16.0, 16.0);
            this.setDefaultState(this.getDefaultState().with(COLOR, net.minecraft.util.DyeColor.WHITE));
        }
    }

    // ------------------------------------------------------------------------------------------------ the flooded floor

    /**
     * Water that stays where it is put. It is water to whoever is in it, to the eye and to a lamp behind it; only that it does not flow, and so can stand under a ceiling with
     * nothing beneath it. What it lets fall falls upwards.
     */
    public static class HighWater extends Block {
        /** The rod of a chandelier that goes up through it to the ceiling: none, a length of it, its upper end. */
        public static final IntProperty ROD = IntProperty.of("rod", 0, 2);

        public HighWater(Settings settings) {
            super(settings);
            this.setDefaultState(this.getDefaultState().with(ROD, 0));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(ROD);
        }

        @Override
        public FluidState getFluidState(BlockState state) {
            return Fluids.WATER.getStill(false);
        }

        @Override
        public BlockRenderType getRenderType(BlockState state) {
            return state.get(ROD) > 0 ? BlockRenderType.MODEL : BlockRenderType.INVISIBLE;
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return VoxelShapes.empty();
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return VoxelShapes.empty();
        }

        @Override
        public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos, NavigationType type) {
            // (nobody walks up into water that hangs in the air; through what lies on a floor they wade)
            return type != NavigationType.LAND || !world.getBlockState(pos.down()).getCollisionShape(world, pos.down()).isEmpty();
        }

        @Override
        public boolean isSideInvisible(BlockState state, BlockState other, Direction side) {
            return other.getFluidState().isOf(Fluids.WATER) || super.isSideInvisible(state, other, side);
        }

        @Override
        public ItemStack getPickStack(BlockView world, BlockPos pos, BlockState state) {
            return ItemStack.EMPTY;
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (!world.getBlockState(pos.down()).isAir()) {
                if (random.nextInt(90) == 0) {
                    world.addParticle(ParticleTypes.BUBBLE, pos.getX() + random.nextDouble(), pos.getY() + random.nextDouble(), pos.getZ() + random.nextDouble(), 0.0, 0.04, 0.0);
                }
                return;
            }
            // a drop leaves the floor under it and goes home
            if (random.nextInt(26) == 0) {
                int down = 1;
                while (down < 12 && world.getBlockState(pos.down(down)).getCollisionShape(world, pos.down(down)).isEmpty()) {
                    down++;
                }
                world.addParticle(com.windykindy49.dreamrift.registry.ModParticles.RISING_RAIN, pos.getX() + random.nextDouble(), pos.getY() - down + 1.05, pos.getZ() + random.nextDouble(), 0.0, 0.08, 0.0);
            }
        }
    }

    /** One drop of a downpour that has been stopped. It is as wide as a chair, and bears as much. */
    public static class Drop extends Block {
        private static final VoxelShape SHAPE = VoxelShapes.union(Block.createCuboidShape(2.0, 4.0, 2.0, 14.0, 14.0, 14.0), Block.createCuboidShape(4.0, 1.0, 4.0, 12.0, 4.0, 12.0)), STEP = Block.createCuboidShape(1.0, 0.0, 1.0, 15.0, 14.0, 15.0);

        public Drop(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return STEP;
        }

        @Override
        public boolean isTransparent(BlockState state, BlockView world, BlockPos pos) {
            return true;
        }

        @Override
        public float getAmbientOcclusionLightLevel(BlockState state, BlockView world, BlockPos pos) {
            return 1.0F;
        }

        @Override
        public void onSteppedOn(World world, BlockPos pos, BlockState state, Entity entity) {
            if (world.isClient() && entity.getVelocity().horizontalLengthSquared() > 0.002 && world.random.nextInt(3) == 0) {
                world.addParticle(ParticleTypes.SPLASH, entity.getX(), pos.getY() + 0.9, entity.getZ(), 0.0, 0.02, 0.0);
            }
        }
    }

    /** Something so thin that it is in nobody's way: the small drops between the large ones. */
    public static class Thin extends Block {
        public Thin(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return VoxelShapes.empty();
        }

        @Override
        public boolean isTransparent(BlockState state, BlockView world, BlockPos pos) {
            return true;
        }
    }

    // ------------------------------------------------------------------------------------------------ the floor that is upside down

    /**
     * Any piece of furniture, turned over about the way it looks, so that it stands on the ceiling. It is the same thing with the same states, and a picture of the same model; what it
     * was good for it is good for no longer. There is nothing of it to hold in the hand: the house hangs these itself (hotel_rooms.py, turned).
     */
    public static class Turned extends Block {
        /** What is being turned over just now: a block is asked for its states before it has had time to remember anything. */
        private static Block making;
        public final Block of;
        private final Map<BlockState, VoxelShape> shapes = new HashMap<>();

        protected Turned(Block of, Settings settings) {
            super(settings);
            this.of = of;
            BlockState st = this.stateManager.getDefaultState(), was = of.getDefaultState();
            for (Property<?> p : was.getProperties()) {
                st = like(st, was, p);
            }
            this.setDefaultState(st);
        }

        public static Turned make(Block of, Settings settings) {
            making = of;
            Turned t = of instanceof HotelLamp ? new TurnedLamp(of, settings) : new Turned(of, settings);
            making = null;
            return t;
        }

        /** The same in the high water, which goes through it. */
        public static Turned afloat(Block of, Settings settings) {
            making = of;
            Turned t = new Floating(of, settings);
            making = null;
            return t;
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(making.getStateManager().getProperties().toArray(new Property<?>[0]));
        }

        /** By how much it is out of its place: what floats hangs lower than what stands. */
        protected double by(BlockState state) {
            return 0.0;
        }

        private static <T extends Comparable<T>> BlockState like(BlockState to, BlockState from, Property<T> p) {
            return to.contains(p) ? to.with(p, from.get(p)) : to;
        }

        /** The thing as it would stand on the floor. */
        static BlockState straight(Block of, BlockState turned) {
            BlockState st = of.getDefaultState();
            for (Property<?> p : turned.getProperties()) {
                st = like(st, turned, p);
            }
            return st;
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return this.shapes.computeIfAbsent(state, s -> {
                VoxelShape all = VoxelShapes.empty();
                BlockState st = straight(this.of, s);
                boolean x = !st.contains(Properties.HORIZONTAL_FACING) || st.get(Properties.HORIZONTAL_FACING).getAxis() == Direction.Axis.Z;
                for (Box b : st.getOutlineShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN).getBoundingBoxes()) {
                    all = VoxelShapes.union(all, x ? VoxelShapes.cuboid(1.0 - b.maxX, 1.0 - b.maxY, b.minZ, 1.0 - b.minX, 1.0 - b.minY, b.maxZ) : VoxelShapes.cuboid(b.minX, 1.0 - b.maxY, 1.0 - b.maxZ, b.maxX, 1.0 - b.minY, 1.0 - b.minZ));
                }
                return all.offset(0.0, this.by(s), 0.0).simplify();
            });
        }

        @Override
        public boolean isTransparent(BlockState state, BlockView world, BlockPos pos) {
            return true;
        }

        @Override
        public BlockState mirror(BlockState state, BlockMirror mirror) {
            // (what it is a picture of knows best which of its pieces changes with which)
            BlockState st = straight(this.of, state).mirror(mirror), out = state;
            for (Property<?> p : st.getProperties()) {
                out = like(out, st, p);
            }
            return out;
        }

        @Override
        public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos, NavigationType type) {
            return false;
        }

        @Override
        public String getTranslationKey() {
            return this.of.getTranslationKey();
        }

        @Override
        public ItemStack getPickStack(BlockView world, BlockPos pos, BlockState state) {
            return this.of.getPickStack(world, pos, straight(this.of, state));
        }
    }

    /** One that gives light. */
    public static class TurnedLamp extends Turned implements HotelLamp {
        TurnedLamp(Block of, Settings settings) {
            super(of, settings);
        }
    }

    /** One that has gone up with the water: it hangs out of it head down, or has sunk and stands on the ceiling. */
    public static class Floating extends Turned {
        public static final BooleanProperty DEEP = BooleanProperty.of("deep");

        Floating(Block of, Settings settings) {
            super(of, settings);
            this.setDefaultState(this.getDefaultState().with(DEEP, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            super.appendProperties(builder);
            builder.add(DEEP);
        }

        @Override
        protected double by(BlockState state) {
            return state.get(DEEP) ? 0.0 : -0.5;
        }

        @Override
        public FluidState getFluidState(BlockState state) {
            return Fluids.WATER.getStill(false);
        }
    }

    /** A runner of carpet that lies on the ceiling, with nothing to hold it but habit. */
    public static class TurnedRunner extends Block implements Connects {
        private static final VoxelShape SHAPE = Block.createCuboidShape(0.0, 15.0, 0.0, 16.0, 16.0, 16.0);

        public TurnedRunner(Settings settings) {
            super(settings);
            BlockState st = this.stateManager.getDefaultState();
            for (BooleanProperty p : List.of(Fittings.Runner.N, Fittings.Runner.E, Fittings.Runner.S, Fittings.Runner.W, Fittings.Runner.NE, Fittings.Runner.SE, Fittings.Runner.SW, Fittings.Runner.NW)) {
                st = st.with(p, false);
            }
            this.setDefaultState(st);
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(Fittings.Runner.N, Fittings.Runner.E, Fittings.Runner.S, Fittings.Runner.W, Fittings.Runner.NE, Fittings.Runner.SE, Fittings.Runner.SW, Fittings.Runner.NW);
        }

        /** Whether the carpet is seen in this cell, hung there or laid over a thing. */
        private boolean on(BlockView world, BlockPos pos) {
            Block b = world.getBlockState(pos).getBlock();
            return b instanceof TurnedRunner && !(b instanceof TurnedLaid) || b instanceof Climbing || world.getBlockState(pos.up()).getBlock() instanceof TurnedLaid;
        }

        @Override
        public BlockState connected(BlockState state, BlockView world, BlockPos pos) {
            boolean n = this.on(world, pos.north()), e = this.on(world, pos.east()), s = this.on(world, pos.south()), w = this.on(world, pos.west());
            return state.with(Fittings.Runner.N, n).with(Fittings.Runner.E, e).with(Fittings.Runner.S, s).with(Fittings.Runner.W, w).with(Fittings.Runner.NE, n && e && this.on(world, pos.north().east()))
                .with(Fittings.Runner.SE, s && e && this.on(world, pos.south().east())).with(Fittings.Runner.SW, s && w && this.on(world, pos.south().west())).with(Fittings.Runner.NW, n && w && this.on(world, pos.north().west()));
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public ItemStack getPickStack(BlockView world, BlockPos pos, BlockState state) {
            return ItemStack.EMPTY;
        }
    }

    /** A piece of ceiling with the carpet on it over whatever stands there: up there a carpet goes on under the legs of a chair as well (Fittings.Laid). */
    public static class TurnedLaid extends TurnedRunner {
        private static final VoxelShape LOW = VoxelShapes.union(VoxelShapes.fullCube(), Block.createCuboidShape(0.0, -1.0, 0.0, 16.0, 0.0, 16.0));

        public TurnedLaid(Settings settings) {
            super(settings);
        }

        @Override
        public BlockState connected(BlockState state, BlockView world, BlockPos pos) {
            return super.connected(state, world, pos.down());
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return VoxelShapes.fullCube();
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return LOW;
        }

        @Override
        public ItemStack getPickStack(BlockView world, BlockPos pos, BlockState state) {
            return ItemStack.EMPTY;
        }
    }

    /** The same carpet where it goes up a wall as if a wall were nothing out of the way. FACING is where the wall is. */
    public static class Climbing extends Block {
        public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
        /** Whether more of the carpet goes on beside it, to the left and to the right of one who looks at the wall. */
        public static final BooleanProperty LEFT = BooleanProperty.of("left"), RIGHT = BooleanProperty.of("right");
        /** Whether it comes from the floor here, or goes on over the ceiling. */
        public static final EnumProperty<Bend> BEND = EnumProperty.of("bend", Bend.class);
        private static final Map<Direction, VoxelShape> SHAPES = Shapes.of(0.0, 0.0, 0.0, 16.0, 16.0, 1.0);

        public enum Bend implements StringIdentifiable {
            NONE("none"), FOOT("foot"), HEAD("head");

            private final String name;

            Bend(String name) {
                this.name = name;
            }

            @Override
            public String asString() {
                return this.name;
            }
        }

        public Climbing(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH).with(LEFT, false).with(RIGHT, false).with(BEND, Bend.NONE));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, LEFT, RIGHT, BEND);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPES.get(state.get(FACING));
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return VoxelShapes.empty();
        }

        @Override
        public BlockState mirror(BlockState state, BlockMirror mirror) {
            return mirror == BlockMirror.NONE ? state : state.with(FACING, mirror.apply(state.get(FACING))).with(LEFT, state.get(RIGHT)).with(RIGHT, state.get(LEFT));
        }

        @Override
        public ItemStack getPickStack(BlockView world, BlockPos pos, BlockState state) {
            return ItemStack.EMPTY;
        }
    }

    // ------------------------------------------------------------------------------------------------ inside of a picture

    /** A piece of a large painting: which of its squares it is, counted from its lower left corner as one looks at it. The paint of some of it is not dry. */
    public static class Canvas extends Block {
        public static final int WIDE = 5, HIGH = 4;
        public static final IntProperty AT = IntProperty.of("at", 0, WIDE * HIGH - 1);

        public Canvas(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(AT, 0));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(AT);
        }
    }

    /** Paint that has not dried. It holds on to whoever stands on it. */
    public static class Wet extends Block {
        public Wet(Settings settings) {
            super(settings.velocityMultiplier(0.72F).jumpVelocityMultiplier(0.8F));
        }

        @Override
        public void onSteppedOn(World world, BlockPos pos, BlockState state, Entity entity) {
            if (world.isClient() && entity.getVelocity().horizontalLengthSquared() > 0.001 && world.random.nextInt(5) == 0) {
                world.addParticle(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK, state), entity.getX(), pos.getY() + 1.05, entity.getZ(), 0.0, 0.05, 0.0);
            }
        }
    }

    /** A thing of a painted room: it has a front and a back and nothing between. Two blocks high, though it stands in one. */
    public static class Flat extends Furniture {
        public static final IntProperty WHAT = IntProperty.of("what", 0, 5);

        public Flat(Settings settings) {
            super(settings, 1.0, 0.0, 7.5, 15.0, 16.0, 8.5);
            this.setDefaultState(this.getDefaultState().with(WHAT, 0));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, WHAT);
        }
    }

    // ------------------------------------------------------------------------------------------------ the winter garden

    /** Ivy on a wall. */
    public static class Ivy extends Furniture.Hung {
        public static final BooleanProperty BLOOM = BooleanProperty.of("bloom");

        public Ivy(Settings settings) {
            super(settings, 0.0, 0.0, 14.0, 16.0, 16.0, 16.0);
            this.setDefaultState(this.getDefaultState().with(BLOOM, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, BLOOM);
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return VoxelShapes.empty();
        }

        /** Bone meal brings out its flowers, shears take them off again. */
        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            ItemStack held = player.getStackInHand(hand);
            boolean on = state.get(BLOOM);
            if (!player.getAbilities().allowModifyWorld || Hotel.is(world) || !(on ? held.isOf(Items.SHEARS) : held.isOf(Items.BONE_MEAL))) {
                return ActionResult.PASS;
            }
            if (!world.isClient()) {
                world.setBlockState(pos, state.with(BLOOM, !on), Block.NOTIFY_ALL);
                world.playSound(null, pos, on ? SoundEvents.ENTITY_SHEEP_SHEAR : SoundEvents.ITEM_BONE_MEAL_USE, SoundCategory.BLOCKS, 0.8F, 1.0F);
                if (on) {
                    held.damage(1, player, p -> p.sendToolBreakStatus(hand));
                } else if (!player.isCreative()) {
                    held.decrement(1);
                }
            }
            return ActionResult.success(world.isClient());
        }
    }

    /** Glass of the roof of the winter garden, a pane in white iron. */
    public static class Pane extends AbstractGlassBlock {
        public Pane(Settings settings) {
            super(settings);
        }
    }

    /** A door that is not ripe yet. It hangs on its bough, and gets larger when it is watered. */
    public static class Bud extends Block implements BlockEntityProvider {
        public static final IntProperty SIZE = IntProperty.of("size", 0, 2);
        public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
        private static final double[][] AS = {{5.0, 2.0, 7.0, 11.0, 13.0, 9.0}, {3.5, 0.0, 6.5, 12.5, 16.0, 9.5}, {1.0, 0.0, 6.0, 15.0, 16.0, 10.0}};
        private static final List<Map<Direction, VoxelShape>> SHAPES = List.of(Shapes.of(AS[0]), Shapes.of(AS[1]), Shapes.of(AS[2]));

        public Bud(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(SIZE, 0).with(FACING, Direction.NORTH));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(SIZE, FACING);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPES.get(state.get(SIZE)).get(state.get(FACING));
        }

        @Override
        public BlockState mirror(BlockState state, BlockMirror mirror) {
            return state.with(FACING, mirror.apply(state.get(FACING)));
        }

        /** Each of them has a number already, though not the right one. */
        @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new Fittings.Numbered(pos, state);
        }
    }
}
