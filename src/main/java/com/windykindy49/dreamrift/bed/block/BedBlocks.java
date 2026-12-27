package com.windykindy49.dreamrift.bed.block;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.block.Mats.Clear;
import com.windykindy49.dreamrift.bed.block.Mats.Climb;
import com.windykindy49.dreamrift.bed.block.Mats.Pile;
import com.windykindy49.dreamrift.bed.block.Mats.Shaped;
import com.windykindy49.dreamrift.bed.room.Lumen;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;

/** Every block of the chapter «Under the bed». */
public final class BedBlocks {
    /** What is drawn with holes in it, and what is seen through: the client is told of them by these lists. */
    public static final List<Block> CUTOUT = new ArrayList<>(), GLASS = new ArrayList<>();

    // ---------------------------------------------------------------- the room
    public static final Block BOARDS = add("bed_boards", Mats.mat(room(MapColor.OAK_TAN, BedSounds.BOARD).luminance(s -> s.get(Mats.LIT) ? Lumen.LIT : 0), Mats.LIT, Mats.SEAM, Mats.TONE));
    public static final Block WALLPAPER = add("bed_wallpaper", Mats.mat(room(MapColor.PALE_YELLOW, BedSounds.CARD), Mats.INK));
    public static final Block PLASTER = add("bed_plaster", Mats.make(() -> new Clear(room(MapColor.OFF_WHITE, BlockSoundGroup.CALCITE).nonOpaque().luminance(s -> s.get(Mats.STAR) ? Lumen.STAR : 0)), Mats.STAR));
    /** The ceilings of other children's rooms: painted, and let through what the plaster of one's own lets through. */
    public static final Block CEILING = add("bed_ceiling", Mats.make(() -> new Clear(room(MapColor.OFF_WHITE, BlockSoundGroup.CALCITE).nonOpaque()), Mats.COLOR));
    /** The canopy over a bed: cloth, and the light comes through it, or whoever lies under it lay in the dark. */
    public static final Block AWNING = add("bed_awning", Mats.make(() -> new Clear(room(MapColor.OFF_WHITE, BedSounds.WOOL).nonOpaque()), Mats.COLOR));
    public static final Block PAINT = add("bed_paint", Mats.mat(room(MapColor.OFF_WHITE, BedSounds.BOARD), Mats.COLOR, Mats.CUT));
    public static final Block WOOD = add("bed_wood", Mats.mat(room(MapColor.OAK_TAN, BedSounds.BOARD), Mats.AXIS, Mats.WOOD));
    public static final Block CLOTH = add("bed_cloth", Mats.mat(room(MapColor.OFF_WHITE, BedSounds.WOOL), Mats.COLOR));
    public static final Block KNIT = add("bed_knit", Mats.mat(room(MapColor.OFF_WHITE, BedSounds.WOOL), Mats.COLOR));
    public static final Block PLUSH = add("bed_plush", Mats.mat(room(MapColor.OFF_WHITE, BedSounds.WOOL), Mats.COLOR));
    public static final Block RUBBER = add("bed_rubber", Mats.mat(room(MapColor.OFF_WHITE, BlockSoundGroup.HONEY), Mats.COLOR));
    public static final Block TIN = add("bed_tin", Mats.mat(room(MapColor.OFF_WHITE, BedSounds.TIN), Mats.COLOR));
    public static final Block COVER = add("bed_cover", Mats.mat(room(MapColor.BROWN, BedSounds.CARD), Mats.COLOR, Mats.GILT));
    public static final Block METAL = add("bed_metal", Mats.mat(room(MapColor.GOLD, BedSounds.TIN), Mats.METAL));
    public static final Block GLOW = add("bed_glow", Mats.mat(room(MapColor.PALE_YELLOW, BlockSoundGroup.GLASS).luminance(Mats::glow), Mats.GLOW));
    public static final Block SHADE = add("bed_shade", Mats.mat(room(MapColor.OFF_WHITE, BedSounds.WOOL).luminance(s -> s.get(Mats.LIT) ? 15 : 0), Mats.LIT));
    public static final Block PAGES = add("bed_pages", Mats.mat(room(MapColor.OFF_WHITE, BedSounds.CARD), Mats.AXIS));
    public static final Block CARD = add("bed_card", Mats.mat(room(MapColor.OAK_TAN, BedSounds.CARD)));
    public static final Block CRUMPLE = add("bed_crumple", Mats.mat(room(MapColor.OFF_WHITE, BedSounds.CARD)));
    public static final Block WICKER = add("bed_wicker", Mats.mat(room(MapColor.OAK_TAN, BedSounds.CARD)));
    public static final Block DARK = add("bed_dark", Mats.mat(room(MapColor.BLACK, BlockSoundGroup.STONE)));
    public static final Block PANE = add("bed_pane", Mats.make(() -> new Clear(room(MapColor.CLEAR, BlockSoundGroup.GLASS).nonOpaque().solidBlock((s, w, p) -> false).suffocates((s, w, p) -> false).blockVision((s, w, p) -> false))));
    public static final Block CARPET = add("bed_carpet", Mats.mat(room(MapColor.DARK_RED, BedSounds.WOOL).luminance(s -> s.get(Mats.LIT) ? Lumen.LIT : 0), Mats.YARN, Mats.LIT));
    public static final Block PILE = add("bed_pile", Mats.make(() -> new Pile(room(MapColor.DARK_RED, BedSounds.WOOL).nonOpaque().noCollision().offset(AbstractBlock.OffsetType.XZ).dynamicBounds()
        .luminance(s -> s.get(Mats.LIT) ? Lumen.LIT - 2 : 0)), Mats.YARN, Mats.LIT, Mats.PILE));
    public static final Block FRINGE = add("bed_fringe", flat(MapColor.OFF_WHITE, BedSounds.WOOL, 1.0, false, Mats.FLIP));
    public static final Block DUST = add("bed_dust", Mats.make(() -> new Shaped(room(MapColor.GRAY, BedSounds.FLUFF).nonOpaque(), false,
        s -> Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, s.get(Mats.DEEP) == 3 ? 5.0 : s.get(Mats.DEEP), 16.0)), Mats.DEEP));
    public static final Block SHEET = add("bed_sheet", flat(MapColor.OFF_WHITE, BedSounds.CARD, 1.0, true, Mats.PRINT));
    public static final Block YARN = add("bed_yarn", flat(MapColor.YELLOW, BedSounds.WOOL, 3.0, false, Mats.THREAD));
    public static final Block YARN_UP = add("bed_yarn_up", Mats.make(() -> new Shaped(room(MapColor.OFF_WHITE, BedSounds.WOOL).nonOpaque(), false, s -> Block.createCuboidShape(7.0, 0.0, 7.0, 9.0, 16.0, 9.0)), Mats.THREAD));
    public static final Block PENCIL = add("bed_pencil", stick(1.0, 14.0, Mats.COLOR, Mats.PENCIL));
    public static final Block WAX = add("bed_wax", stick(2.0, 12.0, Mats.WAX, Mats.STICK));
    public static final Block CUBE = add("bed_cube", Mats.mat(room(MapColor.OAK_TAN, BedSounds.BOARD), Mats.CX, Mats.CY, Mats.CZ, Mats.PIC));
    public static final Block LOOPS = add("bed_loops", climb(MapColor.OFF_WHITE)), RIBBON = add("bed_ribbon", climb(MapColor.RED)), TAPE = add("bed_tape", Mats.make(() -> new Mats.Strap(room(MapColor.YELLOW, BedSounds.WOOL).nonOpaque()), Mats.FACING));
    public static final Block TAPE_FLAT = add("bed_tape_flat", Mats.make(() -> new Shaped(room(MapColor.YELLOW, BedSounds.WOOL).nonOpaque(), true, s -> Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, 1.0, 16.0))));
    public static final Block TAPE_ROLL = add("bed_tape_roll", Mats.mat(room(MapColor.YELLOW, BedSounds.WOOL)));
    public static final Block STREET_LAMP = add("bed_street_lamp", Mats.make(() -> new Shaped(room(MapColor.GOLD, BedSounds.TIN).nonOpaque().luminance(s -> Lumen.STREET), true, s -> Block.createCuboidShape(4.0, 0.0, 4.0, 12.0, 11.0, 12.0))));
    public static final Block PIN = add("bed_pin", Mats.make(() -> new Shaped(room(MapColor.GOLD, BedSounds.TIN).nonOpaque(), true, s -> Block.createCuboidShape(7.0, 0.0, 7.0, 9.0, 16.0, 9.0))));
    // ---------------------------------------------------------------- what there is in the wardrobe only
    /** Camphor: it lies there like snow, and gives a little light, as snow does. */
    public static final Block CAMPHOR = add("bed_camphor", Mats.mat(room(MapColor.OFF_WHITE, BlockSoundGroup.SNOW).luminance(s -> Lumen.CAMPHOR))), CAMPHOR_SNOW = add("bed_camphor_snow", Mats.make(() -> new Shaped(room(MapColor.OFF_WHITE, BlockSoundGroup.SNOW).nonOpaque()
        .luminance(s -> Lumen.CAMPHOR), true, s -> Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, s.get(Mats.DEEP) == 3 ? 4.0 : s.get(Mats.DEEP), 16.0)), Mats.DEEP));
    public static final Block LOOKING_GLASS = add("bed_looking_glass", Mats.mat(room(MapColor.LIGHT_BLUE, BlockSoundGroup.GLASS), Mats.GLINT));
    /** The dark behind the crack in the skirting board: whoever goes into it comes out by the bed of their dream. */
    public static final Block CRACK = add("bed_crack", Mats.make(() -> new Shaped(room(MapColor.BLACK, BlockSoundGroup.STONE).noCollision(), false, s -> VoxelShapes.fullCube()) {
        @Override
        public void onEntityCollision(net.minecraft.block.BlockState state, net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.entity.Entity entity) {
            if (entity instanceof net.minecraft.server.network.ServerPlayerEntity player && !player.isSpectator()) {
                com.windykindy49.dreamrift.bed.Rooms.leaves(player);
            }
        }
    }));

    /** The water of a dream: it stands where it has been let in, and goes nowhere by itself. In all else it is water. */
    public static final Block TIDE = add("bed_tide", new Tide(FabricBlockSettings.create().mapColor(MapColor.WATER_BLUE).replaceable().noCollision().strength(100.0F).dropsNothing().liquid().allowsSpawning((s, w, p, t) -> false)));
    /** What the books are printed on. */
    public static final Block PRINT = add("bed_print", Mats.mat(room(MapColor.OFF_WHITE, BedSounds.CARD).luminance(s -> s.get(Mats.PRINTED).equals("sun") || s.get(Mats.PRINTED).equals("lamp") ? 15 : 0), Mats.PRINTED));
    /** The clouds of the colouring book, once they are something: cotton wool. Whoever jumps on one is thrown up as high as the next. */
    public static final Block CLOUD = add("bed_cloud", Mats.mat(room(MapColor.OFF_WHITE, BedSounds.FLUFF).jumpVelocityMultiplier(2.7F), Mats.PUFF));
    /** What has only been drawn: one walks through it. */
    public static final Block OUTLINE = add("bed_outline", Mats.make(() -> new Shaped(room(MapColor.CLEAR, BedSounds.CARD).nonOpaque().noCollision(), false, s -> VoxelShapes.fullCube()),
        net.minecraft.state.property.Properties.DOWN, net.minecraft.state.property.Properties.EAST, net.minecraft.state.property.Properties.NORTH, net.minecraft.state.property.Properties.SOUTH, net.minecraft.state.property.Properties.UP, net.minecraft.state.property.Properties.WEST));
    /** The pages of a book that lies open: whoever lays a hand on them is in it. */
    public static final Block OPEN_PAGE = add("bed_open_page", Mats.make(() -> new Mats.Mat(room(MapColor.OFF_WHITE, BedSounds.CARD).luminance(s -> 4)) {
        @Override
        public net.minecraft.util.ActionResult onUse(net.minecraft.block.BlockState state, net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.entity.player.PlayerEntity player, net.minecraft.util.Hand hand, net.minecraft.util.hit.BlockHitResult hit) {
            if (hand == net.minecraft.util.Hand.OFF_HAND) {
                return net.minecraft.util.ActionResult.PASS;
            }
            if (player instanceof net.minecraft.server.network.ServerPlayerEntity p) {
                com.windykindy49.dreamrift.bed.other.Elsewhere.reads(p, state.get(Mats.BOOK));
            }
            return net.minecraft.util.ActionResult.success(world.isClient());
        }
    }, Mats.BOOK));
    /** The marks that hang from those books: silk, and it bears one. */
    public static final Block BOOKMARK = add("bed_bookmark", Mats.make(() -> new Mats.Strap(room(MapColor.RED, BedSounds.WOOL).nonOpaque()), Mats.FACING, Mats.BOOK));
    /** The dark in the wardrobe of somebody else's room, behind their coats: whoever goes into it comes out among their own. */
    public static final Block BACK = add("bed_back", Mats.make(() -> new Shaped(room(MapColor.BLACK, BlockSoundGroup.WOOL).noCollision(), false, s -> VoxelShapes.fullCube()) {
        @Override
        public void onEntityCollision(net.minecraft.block.BlockState state, net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.entity.Entity entity) {
            if (entity instanceof net.minecraft.server.network.ServerPlayerEntity player && !player.isSpectator()) {
                com.windykindy49.dreamrift.bed.other.Elsewhere.back(player);
            }
        }
    }));

    private BedBlocks() {
    }

    static FabricBlockSettings room(MapColor color, BlockSoundGroup sounds) {
        return FabricBlockSettings.create().mapColor(color).strength(-1.0F, 3600000.0F).sounds(sounds).dropsNothing().allowsSpawning((s, w, p, t) -> false);
    }

    private static Block flat(MapColor color, BlockSoundGroup sounds, double high, boolean firm, net.minecraft.state.property.Property<?>... has) {
        VoxelShape shape = Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, high, 16.0);
        return Mats.make(() -> new Shaped(room(color, sounds).nonOpaque(), firm, s -> shape), has);
    }

    private static Block stick(double from, double high, Words color, Words part) {
        VoxelShape x = Block.createCuboidShape(0.0, 0.0, from, 16.0, high, 16.0 - from), z = Block.createCuboidShape(from, 0.0, 0.0, 16.0 - from, high, 16.0), y = Block.createCuboidShape(from, 0.0, from, 16.0 - from, 16.0, 16.0 - from);
        return Mats.make(() -> new Shaped(room(MapColor.OAK_TAN, BedSounds.BOARD).nonOpaque(), true, s -> s.get(Mats.AXIS) == Direction.Axis.X ? x : s.get(Mats.AXIS) == Direction.Axis.Z ? z : y), Mats.AXIS, color, part);
    }

    private static Block climb(MapColor color) {
        return Mats.make(() -> new Climb(room(color, BedSounds.WOOL).nonOpaque().noCollision()), Mats.FACING);
    }

    /** For what of the chapter is a block but is not kept here. */
    public static <T extends Block> T mine(String name, T block) {
        return add(name, block);
    }

    static <T extends Block> T add(String name, T block) {
        return Registry.register(Registries.BLOCK, Dreamrift.id(name), block);
    }

    public static void init() {
        CUTOUT.addAll(List.of(FRINGE, SHEET, LOOPS, RIBBON, TAPE, TAPE_FLAT, OUTLINE, BOOKMARK));
        GLASS.add(PANE);
        BedThings.init();
        GlowStar.init();
        Marks.init();
        Doll.init();
    }
}
