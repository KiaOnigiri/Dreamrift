package com.windykindy49.dreamrift.deep.block;

import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Diver;
import com.windykindy49.dreamrift.deep.Domes;
import com.windykindy49.dreamrift.deep.Photos;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.Blocks;
import net.minecraft.block.Fertilizable;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.PlantBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.TransparentBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

/** The blocks of the deep that do something. */
public final class DeepBlocks {
    private DeepBlocks() {
    }

    static void give(PlayerEntity player, ItemStack stack) {
        if (!player.getInventory().insertStack(stack)) {
            player.dropItem(stack, false);
        }
    }

    /** A thing somebody lost: an umbrella, a letter, a toy, a heap of brass; or the ferrywoman's own umbrella. Picked up with a hand. */
    public static class Lost extends HorizontalFacingBlock {
        public static final int HERS = 4;
        public static final IntProperty KIND = IntProperty.of("kind", 0, 4);
        private static final VoxelShape SHAPE = Block.createCuboidShape(2.0, 0.0, 2.0, 14.0, 6.0, 14.0), OPEN = Block.createCuboidShape(1.0, 0.0, 1.0, 15.0, 11.0, 15.0);

        public Lost(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(KIND, 0).with(FACING, Direction.NORTH));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(KIND, FACING);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return state.get(KIND) == 0 ? OPEN : SHAPE;
        }

        public static ItemStack what(BlockState state) {
            return new ItemStack(switch (state.get(KIND)) {
                case 0 -> DeepThings.UMBRELLA;
                case 1 -> DeepThings.LETTER;
                case 2 -> DeepThings.TOY;
                case 3 -> DeepThings.SCRAP;
                default -> DeepThings.HER_UMBRELLA;
            }, state.get(KIND) == 3 ? 3 : 1);
        }

        @Override
        public ItemStack getPickStack(BlockView world, BlockPos pos, BlockState state) {
            return what(state);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!world.isClient()) {
                world.setBlockState(pos, Deep.is(world) && Deep.wet(world, pos) ? Blocks.AIR.getDefaultState() : Deep.is(world) ? Blocks.CAVE_AIR.getDefaultState() : Blocks.AIR.getDefaultState());
                ItemStack found = what(state);
                if (state.get(KIND) == 1) {
                    com.windykindy49.dreamrift.deep.item.DeepItems.Letter.write(found, world.getRandom());
                }
                give(player, found);
                world.playSound(null, pos, DeepSounds.PICK, SoundCategory.BLOCKS, 0.8F, 0.9F + world.getRandom().nextFloat() * 0.2F);
                if (player instanceof ServerPlayerEntity sp && Deep.is(world)) {
                    Diver.log(sp, state.get(KIND) == 3 ? "deep_blocks" : "deep_twilight");
                }
            }
            return ActionResult.success(world.isClient());
        }
    }

    /**
     * A thing too big for hands: what a ship had at her bow, her bell, her wheel, a clock out of somebody's hall. Where it went down it lies until the arm of a
     * bell takes hold of it, and then there is more under it than itself; set up again, by a house or on a wall, it is only what it is.
     */
    public static class Find extends HorizontalFacingBlock {
        public static final BooleanProperty SUNK = BooleanProperty.of("sunk"), TURNED = BooleanProperty.of("turned");
        /** What there is under one of them. */
        public static final net.minecraft.util.Identifier UNDER = com.windykindy49.dreamrift.Dreamrift.id("gameplay/deep_find");
        public static final int FIGURE = 0, BELL = 1, CLOCK = 2, WHEEL = 3, PIANO = 4;
        public final int kind;
        private final VoxelShape shape;

        public Find(Settings settings, int kind, VoxelShape shape) {
            super(settings);
            this.kind = kind;
            this.shape = shape;
            this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH).with(SUNK, false).with(TURNED, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, SUNK, TURNED);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return this.shape;
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            // a clock goes, though not evenly: now two strokes close together, and now none for a long while
            if (this.kind == CLOCK && !(state.get(SUNK) && Deep.is(world))) {
                world.playSound(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, DeepSounds.TICK, SoundCategory.BLOCKS, 0.4F, 1.0F, false);
            }
        }

        /** What the arm brings up with it. */
        public static List<ItemStack> lifted(ServerWorld world, BlockPos pos, BlockState state, ServerPlayerEntity player) {
            List<ItemStack> got = new java.util.ArrayList<>();
            got.add(new ItemStack(state.getBlock()));
            if (state.get(SUNK)) {
                net.minecraft.loot.context.LootContextParameterSet with = new net.minecraft.loot.context.LootContextParameterSet.Builder(world).add(net.minecraft.loot.context.LootContextParameters.ORIGIN, pos.toCenterPos())
                    .add(net.minecraft.loot.context.LootContextParameters.THIS_ENTITY, player).build(net.minecraft.loot.context.LootContextTypes.GIFT);
                got.addAll(world.getServer().getLootManager().getLootTable(UNDER).generateLoot(with));
            }
            return got;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (hand != Hand.MAIN_HAND) {
                return ActionResult.PASS;
            }
            if (state.get(SUNK) && Deep.is(world)) {
                if (!world.isClient()) {
                    player.sendMessage(Text.translatable("message.dreamrift.deep.find"), true);
                }
                return ActionResult.success(world.isClient());
            }
            if (this.kind == FIGURE) {
                return ActionResult.PASS;
            }
            if (!world.isClient()) {
                if (this.kind == WHEEL) {
                    world.setBlockState(pos, state.cycle(TURNED));
                }
                world.playSound(null, pos, this.kind == BELL ? DeepSounds.FIND_BELL : this.kind == CLOCK ? DeepSounds.FIND_CLOCK : DeepSounds.FIND_WHEEL, SoundCategory.BLOCKS, 1.0F, 1.0F);
            }
            return ActionResult.success(world.isClient());
        }
    }

    /**
     * A grand piano, the largest of them. Every texel along its keyboard is a key, half a tone from the next. One that has gone down plays by itself for as long as
     * nobody looks at it (client/Shifting.java): always the lullaby, and never its last note. Whoever strikes that one gets a piece of memory back, once in a sleep.
     */
    public static class Piano extends Find {
        /** How many keys there are; the key the sound was made of; the key that is wanting, told within an octave. The lowest is an E. */
        public static final int KEYS = 22, MIDDLE = 10, WANTING = 8;
        /** The lullaby: a key, and how many beats it is held. */
        public static final int[][] TUNE = {{12, 1}, {15, 1}, {12, 1}, {10, 2}, {8, 1}, {5, 1}, {8, 1}, {10, 1}, {12, 3}, {12, 1}, {15, 1}, {17, 1}, {15, 2}, {12, 1}, {10, 1}, {8, 1}, {10, 3}};
        /** Told of a piano that stands somewhere near: the game of whoever is there. */
        public static java.util.function.BiConsumer<World, BlockPos> near = (world, pos) -> {
        };
        private final VoxelShape[] turned = new VoxelShape[4];

        public Piano(Settings settings, int kind, VoxelShape shape) {
            super(settings, kind, shape);
            for (Direction d : Direction.Type.HORIZONTAL) {
                VoxelShape[] out = {VoxelShapes.empty()};
                shape.forEachBox((x0, y0, z0, x1, y1, z1) -> out[0] = VoxelShapes.union(out[0], switch (d) {
                    case EAST -> VoxelShapes.cuboid(1.0 - z1, y0, x0, 1.0 - z0, y1, x1);
                    case SOUTH -> VoxelShapes.cuboid(1.0 - x1, y0, 1.0 - z1, 1.0 - x0, y1, 1.0 - z0);
                    case WEST -> VoxelShapes.cuboid(z0, y0, 1.0 - x1, z1, y1, 1.0 - x0);
                    default -> VoxelShapes.cuboid(x0, y0, z0, x1, y1, z1);
                }));
                this.turned[d.getHorizontal()] = out[0];
            }
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return this.turned[state.get(FACING).getHorizontal()];
        }

        public static float pitch(int key) {
            return (float)Math.pow(2.0, (key - MIDDLE) / 12.0);
        }

        /** Which key it is that one looks at past the edge of the case; -1 if none. */
        public static int key(BlockState state, BlockPos pos, Vec3d eye, Vec3d hit) {
            Vec3d way = hit.subtract(eye);
            double plane = pos.getY() + 11.0 / 16.0;
            if (way.y > -1.0E-4 || eye.y <= plane) {
                return -1;
            }
            Vec3d at = eye.add(way.multiply((plane - eye.y) / way.y)).subtract(pos.getX() + 0.5, 0.0, pos.getZ() + 0.5);
            Direction front = state.get(FACING), bass = front.rotateYClockwise();
            double along = 8.0 + 16.0 * (at.x * bass.getOffsetX() + at.z * bass.getOffsetZ()), deep = 8.0 - 16.0 * (at.x * front.getOffsetX() + at.z * front.getOffsetZ());
            return deep < -0.5 || deep > 5.0 || along <= -3.0 || along > 19.0 ? -1 : (int)Math.floor(19.0 - along);
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (state.get(SUNK) && Deep.is(world)) {
                near.accept(world, pos);
            }
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (hand != Hand.MAIN_HAND) {
                return ActionResult.PASS;
            }
            int key = key(state, pos, player.getEyePos(), hit.getPos());
            boolean sunk = state.get(SUNK) && Deep.is(world);
            if (key < 0 && sunk) {
                return super.onUse(state, world, pos, player, hand, hit);
            }
            if (world instanceof ServerWorld server) {
                if (key < 0) {
                    world.playSound(null, pos, DeepSounds.PIANO_STRINGS, SoundCategory.BLOCKS, 0.9F, 0.97F + world.getRandom().nextFloat() * 0.06F);
                } else {
                    strike(server, pos, state, key);
                    if (sunk && key % 12 == WANTING && player instanceof ServerPlayerEntity diver) {
                        ends(server, pos, diver);
                    }
                }
            }
            return ActionResult.success(world.isClient());
        }

        /** A key goes down. */
        public static void strike(ServerWorld world, BlockPos pos, BlockState state, int key) {
            world.playSound(null, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, DeepSounds.PIANO, SoundCategory.BLOCKS, 1.4F, pitch(key));
            world.spawnParticles(ParticleTypes.NOTE, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 0, key / 24.0, 0.0, 0.0, 1.0);
        }

        /** The tune has its last note. */
        private static void ends(ServerWorld world, BlockPos pos, ServerPlayerEntity player) {
            Diver diver = Diver.of(player);
            if (diver.tuneEnded) {
                return;
            }
            diver.tuneEnded = true;
            com.windykindy49.dreamrift.deep.Memory.give(player, com.windykindy49.dreamrift.deep.Memory.PEARL_GIVES);
            com.windykindy49.dreamrift.deep.DeepDeeds.give(player, "last_note");
            world.playSound(null, pos, DeepSounds.PIANO_STRINGS, SoundCategory.BLOCKS, 1.2F, 1.0F);
            for (int i = 0; i < 14; i++) {
                double a = i * Math.PI / 7.0;
                world.spawnParticles(DeepThings.SONG, pos.getX() + 0.5 + Math.cos(a) * 0.8, pos.getY() + 1.1, pos.getZ() + 0.5 + Math.sin(a) * 0.8, 0, Math.cos(a), 0.35, Math.sin(a), 0.12);
            }
        }
    }

    /** The grass of the deep. It grows in silt, slowly, and glows once it is grown; a tuft of it is what wakes a whale. */
    public static class Grass extends PlantBlock implements Fertilizable {
        public static final IntProperty AGE = Properties.AGE_3;
        private static final VoxelShape[] SHAPES = {Block.createCuboidShape(3.0, 0.0, 3.0, 13.0, 4.0, 13.0), Block.createCuboidShape(2.0, 0.0, 2.0, 14.0, 8.0, 14.0), Block.createCuboidShape(2.0, 0.0, 2.0, 14.0, 12.0, 14.0),
            Block.createCuboidShape(2.0, 0.0, 2.0, 14.0, 15.0, 14.0)};

        public Grass(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(AGE, 0));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(AGE);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPES[state.get(AGE)];
        }

        @Override
        protected boolean canPlantOnTop(BlockState floor, BlockView world, BlockPos pos) {
            return floor.isIn(DeepThings.GRASS_BED);
        }

        @Override
        public boolean hasRandomTicks(BlockState state) {
            return state.get(AGE) < 3;
        }

        @Override
        public void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            if (state.get(AGE) < 3 && random.nextInt(6) == 0) {
                world.setBlockState(pos, state.with(AGE, state.get(AGE) + 1), 2);
            }
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (state.get(AGE) < 3 || player.getStackInHand(hand).isOf(Items.BONE_MEAL)) {
                return ActionResult.PASS;
            }
            if (!world.isClient()) {
                dropStack(world, pos, new ItemStack(DeepThings.GRASS_ITEM, 1 + world.getRandom().nextInt(2)));
                world.setBlockState(pos, state.with(AGE, 1), 2);
                world.playSound(null, pos, DeepSounds.GRASS, SoundCategory.BLOCKS, 0.8F, 0.9F + world.getRandom().nextFloat() * 0.2F);
            }
            return ActionResult.success(world.isClient());
        }

        @Override
        public boolean isFertilizable(WorldView world, BlockPos pos, BlockState state, boolean client) {
            return state.get(AGE) < 3;
        }

        @Override
        public boolean canGrow(World world, Random random, BlockPos pos, BlockState state) {
            return true;
        }

        @Override
        public void grow(ServerWorld world, Random random, BlockPos pos, BlockState state) {
            world.setBlockState(pos, state.with(AGE, Math.min(3, state.get(AGE) + 1)), 2);
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            if (state.get(AGE) == 3 && random.nextInt(14) == 0) {
                world.addParticle(DeepThings.MOTE, pos.getX() + random.nextDouble(), pos.getY() + 0.7, pos.getZ() + random.nextDouble(), 0.0, 0.01, 0.0);
            }
        }
    }

    /** Long weed: it stands off the ground, or hangs from what is over it. */
    public static class Ribbon extends Block {
        public Ribbon(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return Block.createCuboidShape(3.0, 0.0, 3.0, 13.0, 16.0, 13.0);
        }
    }

    /** A window behind which a lamp burns. In a house there may be a curtain at it: of which cloth, at which side of the window it is drawn aside, and whether this is its upper half. */
    public static class Window extends net.minecraft.block.GlassBlock {
        /** 0: none. */
        public static final IntProperty CLOTH = IntProperty.of("cloth", 0, 3);
        public static final net.minecraft.state.property.DirectionProperty SIDE = Properties.HORIZONTAL_FACING;
        public static final net.minecraft.state.property.EnumProperty<net.minecraft.block.enums.BlockHalf> HALF = Properties.BLOCK_HALF;

        public Window(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(CLOTH, 0).with(SIDE, Direction.NORTH).with(HALF, net.minecraft.block.enums.BlockHalf.BOTTOM));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(CLOTH, SIDE, HALF);
        }

        @Override
        public BlockState rotate(BlockState state, net.minecraft.util.BlockRotation turn) {
            return state.with(SIDE, turn.rotate(state.get(SIDE)));
        }

        @Override
        public BlockState mirror(BlockState state, net.minecraft.util.BlockMirror mirror) {
            return state.with(SIDE, mirror.apply(state.get(SIDE)));
        }
    }

    /** A clam as big as a stool. Now and then it opens; then the pearl in it can be taken, if one is quick enough about it. */
    public static class Clam extends HorizontalFacingBlock {
        public static final BooleanProperty OPEN = Properties.OPEN, PEARL = BooleanProperty.of("pearl");
        private static final VoxelShape SHUT = Block.createCuboidShape(1.0, 0.0, 2.0, 15.0, 7.0, 14.0), WIDE = Block.createCuboidShape(1.0, 0.0, 2.0, 15.0, 13.0, 15.0);

        public Clam(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(OPEN, false).with(PEARL, true).with(FACING, Direction.NORTH));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(OPEN, PEARL, FACING);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite()).with(PEARL, false);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return state.get(OPEN) ? WIDE : SHUT;
        }

        @Override
        public boolean hasRandomTicks(BlockState state) {
            return true;
        }

        @Override
        public void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            if (!state.get(PEARL) && random.nextInt(24) == 0) {
                state = state.with(PEARL, true);
            }
            boolean open = !state.get(OPEN) && random.nextInt(3) != 0;
            world.setBlockState(pos, state.with(OPEN, open));
            world.playSound(null, pos, open ? DeepSounds.CLAM_OPEN : DeepSounds.CLAM_SHUT, SoundCategory.BLOCKS, 0.6F, 1.0F);
            if (open) {
                world.scheduleBlockTick(pos, this, 200 + random.nextInt(200));
            }
        }

        @Override
        public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            if (state.get(OPEN)) {
                world.setBlockState(pos, state.with(OPEN, false));
                world.playSound(null, pos, DeepSounds.CLAM_SHUT, SoundCategory.BLOCKS, 0.7F, 1.0F);
                for (LivingEntity near : world.getEntitiesByClass(LivingEntity.class, new Box(pos).expand(0.1), e -> true)) {
                    near.damage(world.getDamageSources().generic(), 1.0F);
                }
            }
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!state.get(OPEN)) {
                // knocked on, it thinks it over, and as often as not opens
                if (!world.isClient()) {
                    world.playSound(null, pos, DeepSounds.RAP, SoundCategory.BLOCKS, 0.8F, 0.95F + world.getRandom().nextFloat() * 0.1F);
                    if (world.getRandom().nextInt(4) == 0) {
                        world.setBlockState(pos, state.with(OPEN, true));
                        world.playSound(null, pos, DeepSounds.CLAM_OPEN, SoundCategory.BLOCKS, 0.7F, 1.0F);
                        world.scheduleBlockTick(pos, this, 80);
                    }
                }
                return ActionResult.success(world.isClient());
            }
            if (!state.get(PEARL)) {
                return ActionResult.PASS;
            }
            if (!world.isClient()) {
                world.setBlockState(pos, state.with(PEARL, false));
                world.scheduleBlockTick(pos, this, 12);
                give(player, new ItemStack(DeepThings.PEARL));
                world.playSound(null, pos, DeepSounds.PEARL, SoundCategory.BLOCKS, 0.9F, 1.0F);
                if (player instanceof ServerPlayerEntity sp) {
                    Diver.log(sp, "deep_memory");
                }
            }
            return ActionResult.success(world.isClient());
        }
    }

    /** A place laid at a table: a plate and a cup, a plate and a letter, or what stands in the middle. */
    public static class Setting extends Block {
        public static final IntProperty KIND = IntProperty.of("kind", 0, 2);
        private static final VoxelShape SHAPE = Block.createCuboidShape(2.0, 0.0, 2.0, 14.0, 4.0, 14.0);

        public Setting(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(KIND, 0));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(KIND);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!player.getStackInHand(hand).isEmpty()) {
                return ActionResult.PASS;
            }
            if (!world.isClient()) {
                world.setBlockState(pos, state.cycle(KIND));
                world.playSound(null, pos, DeepSounds.CUPS, SoundCategory.BLOCKS, 0.8F, 0.95F + world.getRandom().nextFloat() * 0.1F);
            }
            return ActionResult.success(world.isClient());
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            // the tea has been poured a moment ago
            if (state.get(KIND) == 0 && random.nextInt(5) == 0) {
                world.addParticle(DeepThings.STEAM, pos.getX() + 0.72, pos.getY() + 0.3, pos.getZ() + 0.3, 0.0, 0.015, 0.0);
            }
        }
    }

    /** A lamp of the deep in a cage of brass; the small one hangs over a door. */
    public static class Lamp extends Block {
        public static final BooleanProperty SMALL = BooleanProperty.of("small");
        private static final VoxelShape BIG = Block.createCuboidShape(2.0, 0.0, 2.0, 14.0, 16.0, 14.0), LITTLE = Block.createCuboidShape(5.0, 3.0, 5.0, 11.0, 12.0, 11.0);

        public Lamp(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(SMALL, false));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(SMALL);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            return this.getDefaultState().with(SMALL, ctx.shouldCancelInteraction());
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return state.get(SMALL) ? LITTLE : BIG;
        }
    }

    /** The skin between water and air: one passes through it, and it closes behind. The surface of the ocean is the same skin lying flat. */
    public static class Film extends TransparentBlock {
        public Film(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return VoxelShapes.empty();
        }

        @Override
        public VoxelShape getCameraCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return VoxelShapes.empty();
        }

        @Override
        public void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
            if (world.isClient() && entity.getVelocity().lengthSquared() > 0.002 && world.getRandom().nextInt(3) == 0) {
                world.addParticle(ParticleTypes.BUBBLE_POP, entity.getX(), entity.getY() + world.getRandom().nextDouble() * entity.getHeight(), entity.getZ(), 0.0, 0.05, 0.0);
            }
            if (!world.isClient() && entity instanceof PlayerEntity && entity.age % 12 == 0 && entity.getVelocity().lengthSquared() > 0.004) {
                world.playSound(null, entity.getBlockPos(), DeepSounds.FILM, SoundCategory.BLOCKS, 0.5F, 0.9F + world.getRandom().nextFloat() * 0.2F);
            }
        }
    }

    /** Light without a thing that gives it: where a lantern or a jellyfish shines just now. It goes out by itself unless it is lit again. */
    public static class Glow extends Block {
        public static final IntProperty LEVEL = Properties.LEVEL_15;

        public Glow(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(LEVEL, 12));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(LEVEL);
        }

        @Override
        public BlockRenderType getRenderType(BlockState state) {
            return BlockRenderType.INVISIBLE;
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return VoxelShapes.empty();
        }

        /** Till when each spot is lit. What shines on lights its spots again before they are out, and they burn on without a blink. */
        private static final java.util.Map<ServerWorld, it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap> UNTIL = new java.util.WeakHashMap<>();

        @Override
        public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
            it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap lit = UNTIL.get(world);
            long left = lit == null ? 0L : lit.get(pos.asLong()) - world.getTime();
            if (left > 0L) {
                world.scheduleBlockTick(pos, this, (int)left);
                return;
            }
            if (lit != null) {
                lit.remove(pos.asLong());
            }
            world.setBlockState(pos, Blocks.AIR.getDefaultState(), 2);
        }

        /** Lights a spot of the water for a while. False if there is no water there to light. */
        public static boolean light(ServerWorld world, BlockPos pos, int level, int ticks) {
            BlockState at = world.getBlockState(pos);
            boolean burns = at.isOf(DeepThings.GLOW);
            if (!burns && !at.isOf(Blocks.AIR) || pos.getY() >= Deep.SURFACE) {
                return false;
            }
            it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap lit = UNTIL.computeIfAbsent(world, w -> new it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap());
            long until = world.getTime() + ticks;
            if (until > lit.get(pos.asLong())) {
                lit.put(pos.asLong(), until);
            }
            if (!burns || at.get(LEVEL) < level) {
                world.setBlockState(pos, DeepThings.GLOW.getDefaultState().with(LEVEL, level), 2);
            }
            if (!burns) {
                world.scheduleBlockTick(pos, DeepThings.GLOW, ticks);
            }
            return true;
        }
    }

    /** A buoy on its chain. One in each layer, and the bell remembers where. */
    public static class Buoy extends Block {
        private static final VoxelShape SHAPE = VoxelShapes.union(Block.createCuboidShape(3.0, 3.0, 3.0, 13.0, 11.0, 13.0), Block.createCuboidShape(5.0, 0.0, 5.0, 11.0, 16.0, 11.0));

        public Buoy(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
            // the water rocks it, and one hears it from some way off
            if (random.nextInt(7) == 0) {
                world.playSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, DeepSounds.BUOY, SoundCategory.BLOCKS, 0.28F, 0.94F + random.nextFloat() * 0.1F, false);
            }
        }

        @Override
        public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
            if (placer instanceof ServerPlayerEntity player && Deep.is(world)) {
                int layer = Deep.layer(pos.getY());
                if (layer >= 0 && layer < Deep.LAYERS) {
                    Diver diver = Diver.of(player);
                    diver.buoys[layer] = pos.getY();
                    diver.save();
                    world.playSound(null, pos, DeepSounds.BUOY, SoundCategory.BLOCKS, 1.0F, 1.0F);
                    Diver.log(player, "deep_bell");
                }
            }
        }

        @Override
        public void onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) {
            if (player instanceof ServerPlayerEntity sp && Deep.is(world)) {
                int layer = Deep.layer(pos.getY());
                Diver diver = Diver.of(sp);
                if (layer >= 0 && layer < Deep.LAYERS && diver.buoys[layer] == pos.getY()) {
                    diver.buoys[layer] = 0;
                    diver.save();
                }
            }
            super.onBreak(world, pos, state, player);
        }
    }

    /** The heart of a dome: the lamp under its crown. Whoever set the dome down folds it up again from here. */
    public static class DomeHeart extends Block {
        public DomeHeart(Settings settings) {
            super(settings);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return Block.createCuboidShape(3.0, 2.0, 3.0, 13.0, 16.0, 13.0);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (world.isClient()) {
                return ActionResult.SUCCESS;
            }
            return Domes.touch((ServerPlayerEntity)player, pos) ? ActionResult.SUCCESS : ActionResult.PASS;
        }
    }

    /** The photographer's table: a photograph is laid in the tray; a pearl brings it out anew, a sheet of paper makes a second one like it. */
    public static class PhotoTable extends BlockWithEntity {
        private static final VoxelShape SHAPE = VoxelShapes.union(Block.createCuboidShape(0.0, 10.0, 0.0, 16.0, 13.0, 16.0), Block.createCuboidShape(1.0, 0.0, 1.0, 15.0, 10.0, 15.0));

        public PhotoTable(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.NORTH));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(Properties.HORIZONTAL_FACING);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            return this.getDefaultState().with(Properties.HORIZONTAL_FACING, ctx.getHorizontalPlayerFacing().getOpposite());
        }

        @Override
        public BlockRenderType getRenderType(BlockState state) {
            return BlockRenderType.MODEL;
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPE;
        }

        @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new Holder(pos, state);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!(world.getBlockEntity(pos) instanceof Holder tray)) {
                return ActionResult.PASS;
            }
            ItemStack held = player.getStackInHand(hand);
            boolean here = !tray.photo.isEmpty();
            if (!here && !held.isOf(DeepThings.PHOTO) || hand == Hand.OFF_HAND && here) {
                return ActionResult.PASS;
            }
            if (world.isClient()) {
                return ActionResult.SUCCESS;
            }
            ServerPlayerEntity sp = (ServerPlayerEntity)player;
            if (!here) {
                tray.set(held.split(1));
                world.playSound(null, pos, DeepSounds.TRAY, SoundCategory.BLOCKS, 0.8F, 1.0F);
            } else if (held.isOf(DeepThings.PEARL) && Photos.freshen(tray.photo)) {
                if (!player.isCreative()) {
                    held.decrement(1);
                }
                tray.set(tray.photo);
                world.playSound(null, pos, DeepSounds.DEVELOP, SoundCategory.BLOCKS, 0.9F, 1.0F);
            } else if (held.isOf(Items.PAPER)) {
                if (!player.isCreative()) {
                    held.decrement(1);
                }
                give(player, tray.photo.copyWithCount(1));
                world.playSound(null, pos, DeepSounds.DEVELOP, SoundCategory.BLOCKS, 0.9F, 1.2F);
            } else {
                give(player, tray.photo);
                tray.set(ItemStack.EMPTY);
                world.playSound(null, pos, DeepSounds.TRAY, SoundCategory.BLOCKS, 0.8F, 1.2F);
            }
            Diver.log(sp, "deep_photos");
            return ActionResult.SUCCESS;
        }

        @Override
        public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState now, boolean moved) {
            if (!state.isOf(now.getBlock()) && world.getBlockEntity(pos) instanceof Holder tray && !tray.photo.isEmpty()) {
                dropStack(world, pos, tray.photo);
            }
            super.onStateReplaced(state, world, pos, now, moved);
        }
    }

    /** A frame on a wall with a photograph in it. */
    public static class Frame extends BlockWithEntity {
        public Frame(Settings settings) {
            super(settings);
            this.setDefaultState(this.stateManager.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.NORTH));
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(Properties.HORIZONTAL_FACING);
        }

        @Override
        public BlockRenderType getRenderType(BlockState state) {
            return BlockRenderType.MODEL;
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            Direction side = ctx.getSide().getAxis().isHorizontal() ? ctx.getSide() : ctx.getHorizontalPlayerFacing().getOpposite();
            BlockState s = this.getDefaultState().with(Properties.HORIZONTAL_FACING, side);
            return s.canPlaceAt(ctx.getWorld(), ctx.getBlockPos()) ? s : null;
        }

        @Override
        public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
            Direction d = state.get(Properties.HORIZONTAL_FACING);
            BlockPos on = pos.offset(d.getOpposite());
            return !world.getBlockState(on).getCollisionShape(world, on).isEmpty();
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighbour, WorldAccess world, BlockPos pos, BlockPos from) {
            return direction == state.get(Properties.HORIZONTAL_FACING).getOpposite() && !state.canPlaceAt(world, pos) ? Blocks.AIR.getDefaultState() : state;
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return switch (state.get(Properties.HORIZONTAL_FACING)) {
                case NORTH -> Block.createCuboidShape(0.0, 1.0, 14.5, 16.0, 15.0, 16.0);
                case SOUTH -> Block.createCuboidShape(0.0, 1.0, 0.0, 16.0, 15.0, 1.5);
                case WEST -> Block.createCuboidShape(14.5, 1.0, 0.0, 16.0, 15.0, 16.0);
                default -> Block.createCuboidShape(0.0, 1.0, 0.0, 1.5, 15.0, 16.0);
            };
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return VoxelShapes.empty();
        }

        @Override
        public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
            return new Holder(pos, state);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (!(world.getBlockEntity(pos) instanceof Holder frame)) {
                return ActionResult.PASS;
            }
            ItemStack held = player.getStackInHand(hand);
            if (frame.photo.isEmpty() && !held.isOf(DeepThings.PHOTO)) {
                return ActionResult.PASS;
            }
            if (!world.isClient()) {
                if (frame.photo.isEmpty()) {
                    Photos.keep(player.getServer(), held);
                    frame.set(held.split(1));
                } else if (held.isEmpty()) {
                    player.setStackInHand(hand, frame.photo);
                    frame.set(ItemStack.EMPTY);
                } else {
                    return ActionResult.PASS;
                }
                world.playSound(null, pos, DeepSounds.TRAY, SoundCategory.BLOCKS, 0.8F, 1.3F);
            }
            return ActionResult.success(world.isClient());
        }

        @Override
        public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState now, boolean moved) {
            if (!state.isOf(now.getBlock()) && world.getBlockEntity(pos) instanceof Holder frame && !frame.photo.isEmpty()) {
                dropStack(world, pos, frame.photo);
            }
            super.onStateReplaced(state, world, pos, now, moved);
        }

        @Override
        public BlockState rotate(BlockState state, BlockRotation rotation) {
            return state.with(Properties.HORIZONTAL_FACING, rotation.rotate(state.get(Properties.HORIZONTAL_FACING)));
        }

        @Override
        public BlockState mirror(BlockState state, BlockMirror mirror) {
            return state.rotate(mirror.getRotation(state.get(Properties.HORIZONTAL_FACING)));
        }
    }

    /** What holds one photograph: the tray of the table, and a frame. */
    public static class Holder extends BlockEntity {
        public ItemStack photo = ItemStack.EMPTY;

        public Holder(BlockPos pos, BlockState state) {
            super(DeepThings.HOLDER, pos, state);
        }

        public void set(ItemStack stack) {
            this.photo = stack;
            this.markDirty();
            if (this.world != null) {
                this.world.updateListeners(this.pos, this.getCachedState(), this.getCachedState(), 3);
            }
        }

        @Override
        public void readNbt(NbtCompound nbt) {
            super.readNbt(nbt);
            this.photo = ItemStack.fromNbt(nbt.getCompound("photo"));
        }

        @Override
        protected void writeNbt(NbtCompound nbt) {
            super.writeNbt(nbt);
            nbt.put("photo", this.photo.writeNbt(new NbtCompound()));
        }

        @Override
        public Packet<ClientPlayPacketListener> toUpdatePacket() {
            return BlockEntityUpdateS2CPacket.create(this);
        }

        @Override
        public NbtCompound toInitialChunkDataNbt() {
            return this.createNbt();
        }
    }

}
