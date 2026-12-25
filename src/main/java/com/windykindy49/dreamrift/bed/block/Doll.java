package com.windykindy49.dreamrift.bed.block;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.House;
import com.windykindy49.dreamrift.bed.room.Lumen;
import com.windykindy49.dreamrift.hotel.entity.HotelSeatEntity;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.state.property.Property;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/**
 * What the doll's house is made of within, and what stands in it: all of the size of whoever comes in. It is a house where most things are only painted
 * on; what does work there is the chairs, the bed, the stove, the piano, and the door of the smallest house. Where each thing stands is drawn in {@link House}.
 */
public final class Doll {
    private static final BooleanProperty SHELL = BooleanProperty.of("shell"), CLOTH = BooleanProperty.of("cloth");
    private static final Words PAPERS = Words.of("print", "tiles", "stripes", "lattice", "damask", "roses", "sprigs", "stars"), FLOORS = Words.of("print", floors()), UP = Words.of("part", "low", "mid", "top"),
        SIDE = Words.of("side", "left", "right"), BEDS = Words.of("part", "foot", "mid", "head"), ENDS = Words.of("part", "foot", "head"), SHELVES = Words.of("kind", "jars", "plates", "spools"),
        HALF = Words.of("half", "lower", "upper");
    private static final IntProperty PICTURE = IntProperty.of("kind", 0, 3), FLOWER = IntProperty.of("kind", 0, 2);
    private static final Property<?>[] TURNS = {Mats.FACING};

    public static final Block PAPER = add("paper", Mats.mat(BedBlocks.room(MapColor.OFF_WHITE, BedSounds.CARD), Mats.FACING, UP, PAPERS, SHELL)), FLOOR = add("floor", Mats.mat(BedBlocks.room(MapColor.OAK_TAN, BedSounds.BOARD), FLOORS)),
        RAIL = add("rail", piece(BedSounds.BOARD, true, TURNS, 0, 0, 0, 16, 16, 2)),
        STEP = add("step", piece(BedSounds.BOARD, true, TURNS, 0, 0, 8, 16, 8, 16, 0, 0, 0, 16, 16, 8)), KNOB = add("knob", piece(BedSounds.TIN, false, TURNS, 1, 4, 14, 4, 7, 16)),
        FLOWERS = add("flowers", piece(BedSounds.CARD, false, new Property<?>[]{Mats.FACING, FLOWER}, 0, 0, 10, 16, 6, 16)), LADDER = add("ladder", Mats.make(() -> new Rungs(set(BedSounds.BOARD).noCollision()), Mats.FACING));
    public static final Block CHAIR = add("chair", seat(0.52, 2.5, 0, 2.5, 13.5, 10, 13.5, 2.5, 10, 11.8, 13.5, 22, 13.7)), STOOL = add("stool", seat(0.58, 2, 0, 2, 14, 11, 14)),
        ARMCHAIR = add("armchair", seat(0.52, 0, 0, 1.5, 16, 10, 15.5, 0, 10, 11.5, 16, 22, 15.5, 0, 10, 2, 3, 13, 12, 13, 10, 2, 16, 13, 12)),
        SOFA = add("sofa", Mats.make(() -> new Seat(set(BedSounds.WOOL), 0.52, 0, 0, 1.5, 16, 10, 15.5, 0, 10, 11.5, 16, 20, 15.5), Mats.FACING, SIDE)),
        BED = add("bed", Mats.make(() -> new Bed(set(BedSounds.WOOL), 0, 0, 0, 16, 11, 16), Mats.FACING, BEDS, SIDE));
    public static final Block TABLE = add("table", Mats.make(() -> new Piece(set(BedSounds.BOARD), true, 0, 12, 0, 16, 16, 16), CLOTH, Properties.EAST, Properties.NORTH, Properties.SOUTH, Properties.WEST)),
        STAND = add("stand", piece(BedSounds.BOARD, true, TURNS, 1, 13, 1, 15, 16, 15, 6, 0, 6, 10, 13, 10)), POST = add("post", piece(BedSounds.BOARD, true, new Property<?>[0], 6, 0, 6, 10, 16, 10)),
        CRADLE = add("cradle", piece(BedSounds.BOARD, true, TURNS, 1, 0, 1, 15, 10, 15)), COUNTER = add("counter", cupboard()), SINK = add("sink", cupboard()),
        STOVE = add("stove", Mats.make(() -> new Stove(lit("stove", BedSounds.TIN), 0.5, 0, 1.5, 15.5, 16, 16), Mats.FACING, Properties.LIT)),
        DRESSER = add("dresser", piece(BedSounds.BOARD, true, new Property<?>[]{Mats.FACING, HALF}, 0, 0, 2, 16, 16, 16)), TUB = add("tub", piece(BlockSoundGroup.GLASS, true, new Property<?>[]{Mats.FACING, ENDS}, 0, 0, 0, 16, 10, 16)),
        VANITY = add("vanity", piece(BedSounds.BOARD, true, new Property<?>[]{Mats.FACING, HALF}, 0, 0, 2, 16, 16, 16)), PRESS = add("press", piece(BedSounds.BOARD, true, new Property<?>[]{Mats.FACING, HALF}, 0, 0, 3, 16, 16, 16)),
        BOOKCASE = add("bookcase", piece(BedSounds.BOARD, true, TURNS, 0, 0, 3, 16, 16, 16)), TRUNK = add("trunk", piece(BedSounds.BOARD, true, TURNS, 0.6, 0, 1.6, 15.4, 12.4, 14.4)),
        HATBOX = add("hatbox", piece(BedSounds.CARD, true, TURNS, 2, 0, 2, 14, 11, 14)), ROLLS = add("rolls", piece(BedSounds.WOOL, true, TURNS, 0, 0, 3, 16, 16, 16)),
        SHELF = add("shelf", piece(BedSounds.BOARD, true, new Property<?>[]{Mats.FACING, SHELVES}, 0, 3, 9, 16, 12, 16)), PICTURE_ = add("picture", piece(BedSounds.BOARD, false, new Property<?>[]{Mats.FACING, PICTURE}, 0, 0, 15, 16, 16, 16)),
        BUTTONS = add("buttons", piece(BedSounds.CARD, false, TURNS, 0.5, 0.5, 15, 15.5, 15.5, 16));
    public static final Block PLATES = add("plates", piece(BlockSoundGroup.GLASS, false, TURNS, 1, 0, 1, 15, 3, 15)), TEASET = add("teaset", piece(BlockSoundGroup.GLASS, false, TURNS, 1, 0, 1, 15, 7, 15)),
        CAKE = add("cake", piece(BedSounds.PLASTIC, true, TURNS, 2, 0, 2, 14, 9, 14)), ROAST = add("roast", piece(BedSounds.PLASTIC, true, TURNS, 1, 0, 2, 15, 7, 14)), PLANT = add("plant", piece(BedSounds.CARD, false, TURNS, 4, 0, 4, 12, 14, 12)),
        CANDLES = add("candles", Mats.make(() -> new Piece(lit("candles", BedSounds.TIN).noCollision(), false, 2, 0, 6, 14, 13, 10), Mats.FACING, Properties.LIT)),
        SCONCE = add("sconce", Mats.make(() -> new Piece(lit("sconce", BedSounds.TIN).noCollision(), false, 5, 3, 10, 11, 14, 16), Mats.FACING, Properties.LIT)),
        LAMP = add("lamp", Mats.make(() -> new Piece(lit("lamp", BlockSoundGroup.GLASS), true, 3, 2, 3, 13, 16, 13), Properties.LIT)), HEARTH = add("hearth", Mats.make(() -> new Piece(lit("hearth", BlockSoundGroup.STONE), true, 0, 0, 0, 16, 16, 16), Mats.FACING, Properties.LIT));
    public static final Block CLOCK = add("clock", piece(BedSounds.BOARD, true, new Property<?>[]{Mats.FACING, HALF}, 2, 0, 5, 14, 16, 16)), RACK = add("rack", piece(BedSounds.BOARD, true, new Property<?>[]{Mats.FACING, HALF}, 5, 0, 5, 11, 15, 11)),
        PIANO = add("piano", Mats.make(() -> new Piano(set(BedSounds.BOARD), 0, 0, 7, 16, 22, 16, 0, 7, 1, 16, 10, 7), Mats.FACING, SIDE)), SEWING = add("sewing", piece(BedSounds.BOARD, true, TURNS, 0, 0, 2, 16, 14, 15, 3, 14, 6, 14, 22, 11)),
        CUTTING = add("cutting", piece(BedSounds.WOOL, false, TURNS, 0, 0, 1, 16, 1.5, 14)), PINS = add("pins", piece(BedSounds.WOOL, false, TURNS, 4, 0, 4, 12, 8, 12)),
        FORM = add("form", piece(BedSounds.WOOL, true, new Property<?>[]{Mats.FACING, HALF}, 3, 0, 5, 13, 16, 11)), MIRROR = add("mirror", piece(BlockSoundGroup.GLASS, true, new Property<?>[]{Mats.FACING, HALF}, 1, 0, 6.5, 15, 16, 9.5)),
        TINY = add("tiny", Mats.make(() -> new Tiny(lit("tiny", BedSounds.BOARD), 1, 0, 4, 15, 15, 15), Mats.FACING, Properties.LIT)), BLOCKS = add("blocks", piece(BedSounds.BOARD, true, TURNS, 1, 0, 3, 15, 8, 14)),
        GLASS = add("glass", piece(BlockSoundGroup.GLASS, false, TURNS, 4, 0, 6, 12, 15, 10));

    /** (Of the wardrobe rather than of the house; but it is a thing of the house that hangs there.) */
    public static final Block SEWN = BedBlocks.add("bed_sewn_button", Mats.make(() -> new SewnButton(set(BedSounds.PLASTIC).noCollision()), Mats.FACING));

    private Doll() {
    }

    /** Three ways to lay a floor, and three carpets painted on it, each in nine pieces. */
    private static String[] floors() {
        List<String> all = new ArrayList<>(List.of("parquet", "tiles", "boards"));
        for (String c : new String[]{"red", "blue", "green"}) {
            for (int i = 0; i < 9; i++) {
                all.add(c + "_" + i);
            }
        }
        return all.toArray(new String[0]);
    }

    static void init() {
        BedBlocks.CUTOUT.addAll(List.of(RAIL, LADDER, FLOWERS, TABLE, DRESSER, SHELF, PLATES, PLANT, CANDLES, SCONCE, SEWN));
        BedBlocks.GLASS.add(GLASS);
    }

    private static Block add(String name, Block block) {
        return BedBlocks.add("bed_doll_" + name, block);
    }

    private static FabricBlockSettings set(BlockSoundGroup sounds) {
        return BedBlocks.room(MapColor.OFF_WHITE, sounds).nonOpaque().solidBlock((s, w, p) -> false).suffocates((s, w, p) -> false).blockVision((s, w, p) -> false);
    }

    private static FabricBlockSettings lit(String name, BlockSoundGroup sounds) {
        return set(sounds).luminance(s -> s.get(Properties.LIT) ? Lumen.doll(name) : 0);
    }

    private static Block piece(BlockSoundGroup sounds, boolean firm, Property<?>[] has, double... boxes) {
        return Mats.make(() -> new Piece(firm ? set(sounds) : set(sounds).noCollision(), firm, boxes), has);
    }

    private static Block seat(double high, double... boxes) {
        return Mats.make(() -> new Seat(set(BedSounds.BOARD), high, boxes), TURNS);
    }

    private static Block cupboard() {
        return piece(BedSounds.BOARD, true, TURNS, 0, 0, 1, 16, 16, 16);
    }

    /** A thing with a form of its own, told as it stands when it looks north, six numbers for a box. */
    static class Piece extends Mats.Mat {
        private final Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);
        private final boolean firm;

        Piece(Settings settings, boolean firm, double... boxes) {
            super(settings);
            this.firm = firm;
            for (Direction d : Direction.Type.HORIZONTAL) {
                VoxelShape all = VoxelShapes.empty();
                for (int i = 0; i < boxes.length; i += 6) {
                    double x0 = boxes[i], y0 = boxes[i + 1], z0 = boxes[i + 2], x1 = boxes[i + 3], y1 = boxes[i + 4], z1 = boxes[i + 5];
                    all = VoxelShapes.union(all, switch (d) {
                        case EAST -> cuboid(16 - z1, y0, x0, 16 - z0, y1, x1);
                        case SOUTH -> cuboid(16 - x1, y0, 16 - z1, 16 - x0, y1, 16 - z0);
                        case WEST -> cuboid(z0, y0, 16 - x1, z1, y1, 16 - x0);
                        default -> cuboid(x0, y0, z0, x1, y1, z1);
                    });
                }
                this.shapes.put(d, all);
            }
        }

        private static VoxelShape cuboid(double x0, double y0, double z0, double x1, double y1, double z1) {
            return VoxelShapes.cuboid(x0 / 16.0, y0 / 16.0, z0 / 16.0, x1 / 16.0, y1 / 16.0, z1 / 16.0);
        }

        /** Whoever finds their way through the house goes round it, and over it where it can be stood on. */
        @Override
        public boolean canPathfindThrough(BlockState state, BlockView world, BlockPos pos, net.minecraft.entity.ai.pathing.NavigationType type) {
            return !this.firm;
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return this.shapes.get(state.contains(Mats.FACING) ? state.get(Mats.FACING) : Direction.NORTH);
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return this.firm ? this.getOutlineShape(state, world, pos, context) : VoxelShapes.empty();
        }
    }

    /** What goes up to the attic: a tag of the game says that it can be climbed. */
    static final class Rungs extends Piece {
        Rungs(Settings settings) {
            super(settings, false, 0, 0, 13, 16, 16, 16);
        }
    }

    static class Seat extends Piece {
        private final double high;

        Seat(Settings settings, double high, double... boxes) {
            super(settings, true, boxes);
            this.high = high;
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (player.isSneaking() || player.hasVehicle() || hand == Hand.OFF_HAND) {
                return ActionResult.PASS;
            }
            if (!world.isClient()) {
                HotelSeatEntity.sit(player, pos, this.high, state.get(Mats.FACING), HotelSeatEntity.CHAIR);
            }
            return ActionResult.success(world.isClient());
        }
    }

    /** The bed of the mistress of the house: in it, as in a bed of a matchbox, the evening goes by unnoticed. */
    static final class Bed extends Piece {
        Bed(Settings settings, double... boxes) {
            super(settings, true, boxes);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (hand == Hand.OFF_HAND) {
                return ActionResult.PASS;
            }
            NightRun run = world.isClient() ? null : Rooms.run(player);
            if (run != null && player instanceof ServerPlayerEntity sp) {
                run.rest(sp, pos);
            }
            return ActionResult.success(world.isClient());
        }
    }

    /** On it cocoa is made, a cup at a time, as long as there is a fire in it. */
    static final class Stove extends Piece {
        Stove(Settings settings, double... boxes) {
            super(settings, true, boxes);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            ItemStack held = player.getStackInHand(hand);
            if (!held.isOf(BedItems.CUP) || !state.get(Properties.LIT)) {
                return ActionResult.PASS;
            }
            if (world instanceof ServerWorld sw) {
                held.decrement(1);
                BedThings.give(player, new ItemStack(BedItems.COCOA));
                world.playSound(null, pos, BedSounds.POUR, SoundCategory.BLOCKS, 0.8F, 1.0F);
                sw.spawnParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 1.15, pos.getZ() + 0.5, 4, 0.12, 0.05, 0.12, 0.005);
                if (player instanceof ServerPlayerEntity sp) {
                    com.windykindy49.dreamrift.bed.night.BedLearn.learn(sp, "bed_doll_house");
                }
            }
            return ActionResult.success(world.isClient());
        }
    }

    /** Each key gives a note, from the lowest at the left to the highest at the right, of the scale the music box plays in. */
    static final class Piano extends Piece {
        private static final int[] SCALE = {0, 2, 4, 5, 7, 9, 11, 12};

        Piano(Settings settings, double... boxes) {
            super(settings, true, boxes);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (hand == Hand.OFF_HAND) {
                return ActionResult.PASS;
            }
            if (!world.isClient()) {
                Direction right = state.get(Mats.FACING).rotateYCounterclockwise();
                double at = (hit.getPos().x - pos.getX() - 0.5) * right.getOffsetX() + (hit.getPos().z - pos.getZ() - 0.5) * right.getOffsetZ() + 0.5;
                int key = Math.max(0, Math.min(3, (int)(at * 4.0))) + (state.get(SIDE).equals("right") ? 4 : 0);
                world.playSound(null, pos, BedSounds.TOY_PIANO, SoundCategory.RECORDS, 1.0F, (float)Math.pow(2.0, (SCALE[key] - 5) / 12.0));
                com.windykindy49.dreamrift.bed.night.Child.loud(player, 0.3F);
            }
            return ActionResult.success(world.isClient());
        }
    }

    /** The doll's house of the doll's house. Whoever knocks at its door hears, a little later, somebody knock at the door of the one they are in. */
    static final class Tiny extends Piece {
        Tiny(Settings settings, double... boxes) {
            super(settings, true, boxes);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
            if (hand == Hand.OFF_HAND) {
                return ActionResult.PASS;
            }
            if (!world.isClient() && !world.getBlockTickScheduler().isQueued(pos, this)) {
                world.playSound(null, pos, BedSounds.KNOCK, SoundCategory.BLOCKS, 0.35F, 1.7F);
                world.scheduleBlockTick(pos, this, 34);
            }
            return ActionResult.success(world.isClient());
        }

        @Override
        public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, net.minecraft.util.math.random.Random random) {
            if (Rooms.is(world)) {
                net.minecraft.util.math.Vec3d door = Rooms.at(Rooms.plotAt(pos.getX()), House.DOOR[0], House.DOOR[1] + 1.5, House.DOOR[2]);
                world.playSound(null, door.x, door.y, door.z, BedSounds.KNOCK, SoundCategory.BLOCKS, 3.0F, 0.55F);
            }
        }
    }
}
