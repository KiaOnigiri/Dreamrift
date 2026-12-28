package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.block.Fittings;
import com.windykindy49.dreamrift.hotel.block.Furniture;
import com.windykindy49.dreamrift.hotel.block.HotelDoorBlock;
import com.windykindy49.dreamrift.hotel.block.HotelLamp;
import com.windykindy49.dreamrift.hotel.block.Late;
import com.windykindy49.dreamrift.hotel.block.ThroughDoor;
import com.windykindy49.dreamrift.hotel.block.Upper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.PillarBlock;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.DyeColor;
import net.minecraft.util.shape.VoxelShapes;

/** The blocks of the hotel. All of them stand in its rooms, and all that have a recipe can be built with in the waking world. */
public final class HotelBlocks {
    /** Every block of the hotel that is also a thing one can hold, in the order the creative tab shows them. */
    static final Map<String, Block> HELD = new LinkedHashMap<>();
    public static final String[] WOODS = {"mahogany", "walnut", "cream", "navy"};
    /** The six patterns of the wallpaper: damask, stripes, small flowers, diamonds, fans, moths. */
    public static final String[] PATTERNS = {"damask", "stripe", "sprig", "lozenge", "fan", "moth"};
    /** Every block of papered wall, by "pattern_colour". */
    public static final Map<String, Block> WALLPAPERS = new LinkedHashMap<>();
    public static final Map<DyeColor, Block> RUNNERS = new LinkedHashMap<>();
    public static final List<Block> DOORS = new ArrayList<>();

    // ---- doors and numbers
    public static final Block DOOR_MAHOGANY = door("mahogany", MapColor.TERRACOTTA_RED), DOOR_WALNUT = door("walnut", MapColor.BROWN),
        DOOR_CREAM = door("cream", MapColor.OFF_WHITE), DOOR_NAVY = door("navy", MapColor.BLUE);
    public static final Block PLATE = held("hotel_plate", new Fittings.Plate(brass().noCollision(), 3.0, 5.0, 15.0, 13.0, 11.0, 16.0));
    public static final Block DOOR_LAMP = held("hotel_door_lamp", new Fittings.DoorLamp(brass().luminance(s -> s.get(HotelLamp.LIT) ? 12 : 0).pistonBehavior(PistonBehavior.DESTROY), 5.0, 5.0, 9.0, 11.0, 12.0, 16.0));

    // ---- walls and floors
    static {
        for (String p : PATTERNS) {
            for (DyeColor c : DyeColor.values()) {
                String id = p + "_" + c.asString();
                WALLPAPERS.put(id, held("hotel_wallpaper_" + id, new Fittings.Wallpaper(FabricBlockSettings.create().mapColor(c.getMapColor()).strength(1.0F, 2.0F).sounds(BlockSoundGroup.WOOD).burnable())));
            }
        }
        for (String w : WOODS) {
            held("hotel_panel_" + w, new Block(wood(w)));
        }
        for (String w : WOODS) {
            held("hotel_skirting_" + w, new Furniture.Trim(wood(w).nonOpaque(), 0.0, 4.0, 2.0));
        }
        for (String w : WOODS) {
            held("hotel_cornice_" + w, new Furniture.Trim(wood(w).nonOpaque(), 11.0, 16.0, 4.0));
        }
    }
    public static final Block PARQUET_LIGHT = held("hotel_parquet_light", new Block(wood("walnut"))), PARQUET_DARK = held("hotel_parquet_dark", new Block(wood("mahogany"))),
        PARQUET_STAR = held("hotel_parquet_star", new Block(wood("mahogany")));
    public static final Block TILES = held("hotel_tiles", new Block(FabricBlockSettings.create().mapColor(MapColor.OFF_WHITE).strength(1.5F, 4.0F).sounds(BlockSoundGroup.STONE))),
        TILES_GREEN = held("hotel_tiles_green", new Block(FabricBlockSettings.create().mapColor(MapColor.TERRACOTTA_GREEN).strength(1.5F, 4.0F).sounds(BlockSoundGroup.STONE)));
    public static final Block PLASTER = held("hotel_plaster", new Block(FabricBlockSettings.create().mapColor(MapColor.OFF_WHITE).strength(1.2F, 3.0F).sounds(BlockSoundGroup.CALCITE))),
        CEILING = held("hotel_ceiling", new Block(FabricBlockSettings.create().mapColor(MapColor.OFF_WHITE).strength(1.2F, 3.0F).sounds(BlockSoundGroup.CALCITE)));
    public static final Block COLUMN = held("hotel_column", new PillarBlock(FabricBlockSettings.create().mapColor(MapColor.OFF_WHITE).strength(1.8F, 5.0F).sounds(BlockSoundGroup.CALCITE)));
    public static final Block VELVET = held("hotel_velvet", new Block(FabricBlockSettings.create().mapColor(MapColor.DARK_RED).strength(0.8F).sounds(BlockSoundGroup.WOOL).burnable()));

    static {
        for (DyeColor c : DyeColor.values()) {
            RUNNERS.put(c, held("hotel_runner_" + c.asString(), new Fittings.Runner(FabricBlockSettings.create().mapColor(c.getMapColor()).strength(0.1F).sounds(BlockSoundGroup.WOOL).burnable())));
        }
    }
    public static final Block RAIN_PANE = held("hotel_rain_pane", new Fittings.RainPane(FabricBlockSettings.create().strength(0.3F).sounds(BlockSoundGroup.GLASS).nonOpaque()));
    public static final Block MANTEL = held("hotel_mantel", new Furniture.Trim(FabricBlockSettings.create().mapColor(MapColor.OFF_WHITE).strength(1.8F, 5.0F).sounds(BlockSoundGroup.CALCITE).nonOpaque(), 8.0, 10.0, 7.0, 10.0, 12.0, 9.0, 12.0, 14.0, 11.0, 14.0, 16.0, 13.0));

    // ---- light
    public static final Block SCONCE = held("hotel_sconce", new Fittings.Sconce(brass().luminance(s -> s.get(HotelLamp.LIT) ? 12 : 0).pistonBehavior(PistonBehavior.DESTROY), 5.0, 3.0, 9.0, 11.0, 14.0, 16.0));
    public static final Block TABLE_LAMP = held("hotel_table_lamp", new Fittings.TableLamp(brass().luminance(s -> s.get(HotelLamp.LIT) ? 13 : 0), 4.0, 0.0, 4.0, 12.0, 15.0, 12.0));
    public static final Block CHANDELIER = held("hotel_chandelier", new Fittings.Chandelier(brass().luminance(s -> s.get(HotelLamp.LIT) ? 14 : 0).pistonBehavior(PistonBehavior.DESTROY),
        VoxelShapes.union(Block.createCuboidShape(2.0, 1.0, 2.0, 14.0, 9.0, 14.0), Block.createCuboidShape(7.0, 9.0, 7.0, 9.0, 16.0, 9.0))));
    public static final Block HEARTH = held("hotel_hearth", new Fittings.Hearth(FabricBlockSettings.create().mapColor(MapColor.IRON_GRAY).strength(2.0F).sounds(BlockSoundGroup.METAL).nonOpaque()
        .luminance(s -> s.get(HotelLamp.LIT) ? 14 : 0), 1.0, 0.0, 3.0, 15.0, 8.0, 15.0));

    // ---- furniture
    public static final Block ARMCHAIR = held("hotel_armchair", new Furniture.Armchair(cloth(), 0.45, 1.0, 0.0, 1.0, 15.0, 7.0, 15.0, 1.0, 7.0, 11.0, 15.0, 16.0, 15.0, 1.0, 7.0, 2.0, 3.0, 11.0, 11.0, 13.0, 7.0, 2.0, 15.0, 11.0, 11.0));
    public static final Block BANQUETTE = held("hotel_banquette", new Furniture.Banquette(cloth(), 0.4, 0.0, 0.0, 1.0, 16.0, 7.0, 15.0));
    public static final Block BED = held("hotel_bed", new Fittings.HotelBed(FabricBlockSettings.create().mapColor(MapColor.TERRACOTTA_RED).strength(0.6F).sounds(BlockSoundGroup.WOOD).nonOpaque().burnable()
        .pistonBehavior(PistonBehavior.DESTROY)));
    public static final Block NIGHTSTAND = held("hotel_nightstand", new Furniture.Holder(wood("mahogany").nonOpaque(), 1, false, 1.0, 0.0, 2.0, 15.0, 13.0, 16.0));
    public static final Block DRESSER = held("hotel_dresser", new Furniture.Holder(wood("mahogany").nonOpaque(), 2, false, 0.0, 0.0, 2.0, 16.0, 16.0, 16.0));
    public static final Block WARDROBE = held("hotel_wardrobe", new Furniture.Wardrobe(wood("mahogany").nonOpaque()));
    public static final Block TABLE = held("hotel_table", new Furniture(wood("mahogany").nonOpaque(), 1.0, 12.0, 1.0, 15.0, 14.0, 15.0, 6.0, 2.0, 6.0, 10.0, 12.0, 10.0, 3.0, 0.0, 3.0, 13.0, 2.0, 13.0));
    public static final Block TEA_SET = held("hotel_tea_set", new Fittings.TeaSet(brass().strength(0.3F).sounds(BlockSoundGroup.GLASS).ticksRandomly(), 1.0, 0.0, 3.0, 15.0, 6.0, 13.0));
    public static final Block SUITCASE_SMALL = held("hotel_suitcase_small", new Furniture.Holder(leather(), 1, true, 3.0, 0.0, 4.0, 13.0, 5.0, 12.0)),
        SUITCASE_MEDIUM = held("hotel_suitcase_medium", new Furniture.Holder(leather(), 2, true, 1.0, 0.0, 3.0, 15.0, 7.0, 13.0)),
        SUITCASE_LARGE = held("hotel_suitcase_large", new Furniture.Holder(leather(), 3, true, 0.0, 0.0, 2.0, 16.0, 11.0, 14.0));
    public static final Block CURTAIN = held("hotel_curtain", new Furniture.Curtain(FabricBlockSettings.create().mapColor(MapColor.RED).strength(0.4F).sounds(BlockSoundGroup.WOOL).nonOpaque().burnable(), 0.0, 0.0, 12.0, 16.0, 16.0, 16.0));
    public static final Block PORTIERE = held("hotel_portiere", new Furniture.Portiere(FabricBlockSettings.create().mapColor(MapColor.DARK_RED).strength(0.4F).sounds(BlockSoundGroup.WOOL).nonOpaque().burnable(), 0.0, 0.0, 6.0, 16.0, 16.0, 10.0));
    public static final Block RADIATOR = held("hotel_radiator", new Furniture.Radiator(FabricBlockSettings.create().mapColor(MapColor.OFF_WHITE).strength(2.0F).sounds(BlockSoundGroup.METAL).nonOpaque().pistonBehavior(PistonBehavior.DESTROY), 1.0, 1.0, 12.0, 15.0, 13.0, 16.0));
    public static final Block MIRROR = held("hotel_mirror", new Furniture.Hung(brass().strength(0.4F).sounds(BlockSoundGroup.GLASS).pistonBehavior(PistonBehavior.DESTROY), 2.0, 0.0, 15.0, 14.0, 16.0, 16.0));
    public static final Block PICTURE = held("hotel_picture", new Furniture.Picture(brass().strength(0.8F).noCollision().pistonBehavior(PistonBehavior.DESTROY), 0.0, 1.0, 15.0, 16.0, 15.0, 16.0));
    public static final Block PLANT = held("hotel_plant", new Furniture.Tall(FabricBlockSettings.create().mapColor(MapColor.DARK_GREEN).strength(0.6F).sounds(BlockSoundGroup.DECORATED_POT).nonOpaque(),
        new double[]{4.0, 0.0, 4.0, 12.0, 9.0, 12.0, 7.0, 9.0, 7.0, 9.0, 16.0, 9.0}, new double[]{2.0, 0.0, 2.0, 14.0, 14.0, 14.0}));
    public static final Block COAT_RACK = held("hotel_coat_rack", new Furniture.Tall(wood("walnut").nonOpaque(), new double[]{3.0, 0.0, 3.0, 13.0, 2.0, 13.0, 7.0, 2.0, 7.0, 9.0, 16.0, 9.0},
        new double[]{7.0, 0.0, 7.0, 9.0, 13.0, 9.0, 3.0, 9.0, 3.0, 13.0, 13.0, 13.0}));
    public static final Block UMBRELLA_STAND = held("hotel_umbrella_stand", new Furniture(brass(), 4.0, 0.0, 4.0, 12.0, 9.0, 12.0));
    public static final Block BATH = held("hotel_bath", new Fittings.Wide(FabricBlockSettings.create().mapColor(MapColor.WHITE).strength(1.8F).sounds(BlockSoundGroup.CALCITE).nonOpaque(),
        new double[]{0.0, 2.0, 1.0, 15.0, 4.0, 15.0, 13.0, 4.0, 1.0, 15.0, 11.0, 15.0, 0.0, 4.0, 1.0, 13.0, 11.0, 3.0, 0.0, 4.0, 13.0, 13.0, 11.0, 15.0},
        new double[]{1.0, 2.0, 1.0, 16.0, 4.0, 15.0, 1.0, 4.0, 1.0, 3.0, 11.0, 15.0, 3.0, 4.0, 1.0, 16.0, 11.0, 3.0, 3.0, 4.0, 13.0, 16.0, 11.0, 15.0}));
    public static final Block BASIN = held("hotel_basin", new Furniture(FabricBlockSettings.create().mapColor(MapColor.WHITE).strength(1.5F).sounds(BlockSoundGroup.CALCITE).nonOpaque(), 1.0, 9.0, 3.0, 15.0, 14.0, 16.0, 6.0, 0.0, 7.0, 10.0, 9.0, 13.0));
    public static final Block PIANO = held("hotel_piano", new Fittings.Piano(wood("mahogany").nonOpaque(),
        new double[]{0.0, 0.0, 9.0, 16.0, 16.0, 16.0, 0.0, 9.0, 2.0, 16.0, 11.0, 9.0}, new double[]{0.0, 0.0, 9.0, 16.0, 16.0, 16.0, 0.0, 9.0, 2.0, 16.0, 11.0, 9.0}));

    // ---- service
    static {
        for (String w : WOODS) {
            held("hotel_counter_" + w, new Furniture.Counter(wood(w).nonOpaque()));
        }
    }
    public static final Block BELL = held("hotel_bell", new Fittings.DeskBell(brass()));
    public static final Block KEY_RACK = held("hotel_key_rack", new Fittings.KeyRack(wood("walnut").nonOpaque(), 0.0, 0.0, 14.0, 16.0, 16.0, 16.0));
    public static final Block GUEST_BOOK = held("hotel_guest_book", new Fittings.GuestBook(FabricBlockSettings.create().mapColor(MapColor.TERRACOTTA_RED).strength(0.6F).sounds(BlockSoundGroup.CHISELED_BOOKSHELF).nonOpaque(), 2.0, 0.0, 3.0, 14.0, 3.0, 13.0));
    public static final Block BOOKLETS = held("hotel_booklets", new Fittings.Booklets(FabricBlockSettings.create().mapColor(MapColor.OFF_WHITE).strength(0.3F).sounds(BlockSoundGroup.CHISELED_BOOKSHELF).nonOpaque(), 4.0, 0.0, 4.0, 12.0, 5.0, 12.0));
    public static final Block VENDING = held("hotel_vending", new Fittings.Vending(FabricBlockSettings.create().mapColor(MapColor.TERRACOTTA_RED).strength(2.5F).sounds(BlockSoundGroup.METAL).nonOpaque()
        .luminance(s -> s.get(HotelLamp.LIT) ? 9 : 0)));
    public static final Block RADIO = held("hotel_radio", new Fittings.Radio(wood("walnut").nonOpaque().luminance(s -> s.get(HotelLamp.LIT) ? 4 : 0), 2.0, 0.0, 5.0, 14.0, 9.0, 12.0));
    public static final Block CLOCK = held("hotel_clock", new Fittings.ShownHung(brass(), 1.0, 1.0, 14.0, 15.0, 15.0, 16.0));

    // ---- from the floors above the twentieth number
    public static final Block SHEET = held("hotel_sheet", new Upper.Sheet(FabricBlockSettings.create().mapColor(MapColor.WHITE).strength(0.3F).sounds(BlockSoundGroup.WOOL).nonOpaque().burnable()));
    public static final Block LINEN = held("hotel_linen", new Upper.Linen(FabricBlockSettings.create().mapColor(MapColor.WHITE).strength(0.5F).sounds(BlockSoundGroup.WOOL).nonOpaque().burnable()));
    public static final Block GARDEN_GLASS = held("hotel_garden_glass", new Upper.Pane(FabricBlockSettings.create().mapColor(MapColor.OFF_WHITE).strength(0.4F).sounds(BlockSoundGroup.GLASS).nonOpaque()
        .allowsSpawning((s, w, p, t) -> false).solidBlock((s, w, p) -> false).suffocates((s, w, p) -> false).blockVision((s, w, p) -> false)));
    public static final Block IVY = held("hotel_ivy", new Upper.Ivy(FabricBlockSettings.create().mapColor(MapColor.DARK_GREEN).strength(0.2F).sounds(BlockSoundGroup.AZALEA_LEAVES).nonOpaque().burnable().pistonBehavior(PistonBehavior.DESTROY)));
    /** One of two that belong together: it is not in {@link #DOORS}, for none of the rooms of the hotel has it. */
    public static final Block THROUGH_DOOR = held("hotel_through_door", new ThroughDoor(FabricBlockSettings.create().mapColor(MapColor.BLUE).strength(3.0F).nonOpaque().pistonBehavior(PistonBehavior.BLOCK)));
    public static final Block GILT = held("hotel_gilt", new PillarBlock(FabricBlockSettings.create().mapColor(MapColor.GOLD).strength(1.8F, 4.0F).sounds(BlockSoundGroup.WOOD).burnable()));

    // ---- from the floors above the sixtieth
    public static final String[] LEATHERS = {"tan", "oxblood", "green", "navy", "black"};
    public static final Map<String, Block> LEATHER = new LinkedHashMap<>();

    static {
        MapColor[] of = {MapColor.TERRACOTTA_ORANGE, MapColor.TERRACOTTA_RED, MapColor.TERRACOTTA_GREEN, MapColor.TERRACOTTA_BLUE, MapColor.TERRACOTTA_BLACK};
        for (int i = 0; i < LEATHERS.length; i++) {
            LEATHER.put(LEATHERS[i], held("hotel_leather_" + LEATHERS[i], new Late.Leather(FabricBlockSettings.create().mapColor(of[i]).strength(1.0F, 2.0F).sounds(BlockSoundGroup.WOOD).burnable())));
        }
    }
    public static final Block LINING = held("hotel_lining", new Block(FabricBlockSettings.create().mapColor(MapColor.PALE_YELLOW).strength(0.8F).sounds(BlockSoundGroup.WOOL).burnable()));
    public static final Block LUGGAGE = held("hotel_luggage", new Late.Stack(leather()));
    public static final Block COATS = held("hotel_coats", new Late.Coats(FabricBlockSettings.create().mapColor(MapColor.BROWN).strength(0.4F).sounds(BlockSoundGroup.WOOL).nonOpaque().burnable()));
    public static final Block LATCH = held("hotel_latch", new Late.Latch(brass().pistonBehavior(PistonBehavior.DESTROY), 3.0, 2.0, 14.0, 13.0, 14.0, 16.0));
    public static final Block SHELF = held("hotel_shelf", new Furniture(wood("walnut").nonOpaque(), 0.0, 13.0, 0.0, 16.0, 16.0, 16.0));
    public static final Block CORD = held("hotel_cord", new Late.Cord(cloth().strength(0.4F).noCollision().pistonBehavior(PistonBehavior.DESTROY), 6.0, 0.0, 12.0, 10.0, 16.0, 16.0));
    public static final Block BOARDS = held("hotel_boards", new Late.Boards(wood("walnut").nonOpaque()));
    public static final Block RUBBLE = held("hotel_rubble", new Late.Rubble(FabricBlockSettings.create().mapColor(MapColor.OFF_WHITE).strength(0.6F).sounds(BlockSoundGroup.GRAVEL).nonOpaque(), 1.0, 0.0, 1.0, 15.0, 4.0, 15.0));
    public static final Block WIRE = held("hotel_wire", new Late.Wire(brass().noCollision().pistonBehavior(PistonBehavior.DESTROY), 5.0, 5.0, 14.0, 11.0, 11.0, 16.0));
    /** What everything soft here is covered with, and what a knob or the foot of a lamp is cast of, by the block. */
    public static final Block QUILTED = held("hotel_quilted", new Late.Quilted(FabricBlockSettings.create().mapColor(MapColor.RED).strength(0.8F).sounds(BlockSoundGroup.WOOL).burnable()));
    public static final Block BRASS = held("hotel_brass", new PillarBlock(FabricBlockSettings.create().mapColor(MapColor.GOLD).strength(2.0F, 6.0F).sounds(BlockSoundGroup.LANTERN)));
    public static final Block GRAND_CLOCK = held("hotel_grand_clock", new Late.GrandClock(wood("mahogany").nonOpaque()));
    public static final Block MARBLE = held("hotel_marble", new Block(marble(MapColor.OFF_WHITE))), MARBLE_DARK = held("hotel_marble_dark", new Block(marble(MapColor.PURPLE))),
        MARBLE_COLUMN = held("hotel_marble_column", new PillarBlock(marble(MapColor.OFF_WHITE)));
    public static final Block BALUSTRADE = held("hotel_balustrade", new Late.Balustrade(marble(MapColor.OFF_WHITE).nonOpaque()));
    public static final Block CRYSTAL = held("hotel_crystal", new Late.Crystal(FabricBlockSettings.create().mapColor(MapColor.OFF_WHITE).strength(0.3F).sounds(BlockSoundGroup.GLASS).nonOpaque().luminance(s -> 6)));

    // ---- what only the hotel has
    public static final Block SMALL_DOOR = add("hotel_small_door", new Late.SmallDoor(still().sounds(BlockSoundGroup.WOOD)));
    public static final Block NOTE = add("hotel_note", new Late.Note(still().noCollision().sounds(BlockSoundGroup.CHISELED_BOOKSHELF), 4.0, 0.0, 4.0, 12.0, 3.0, 12.0));
    public static final Block HOUR = add("hotel_hour", new Late.Hour(still().mapColor(MapColor.GOLD).sounds(BlockSoundGroup.WOOD).solid().luminance(s -> s.get(Late.Hour.LIT) ? 12 : 0)));
    public static final Block GREAT_CLOCK = add("hotel_great_clock", new Late.GreatClock(still().sounds(BlockSoundGroup.METAL).luminance(s -> 12)));
    public static final Block PHONE = held("hotel_phone", new Fittings.Phone(FabricBlockSettings.create().mapColor(MapColor.BLACK).strength(0.8F).sounds(BlockSoundGroup.METAL).nonOpaque(), 3.0, 0.0, 4.0, 13.0, 8.0, 12.0));
    public static final Block DOLLHOUSE = add("hotel_dollhouse", new Fittings.Shown(still().sounds(BlockSoundGroup.WOOD).luminance(s -> 9), 0.0, 0.0, 0.0, 16.0, 2.0, 16.0));
    static {
        for (DyeColor c : DyeColor.values()) {
            add("hotel_laid_" + c.asString(), new Fittings.Laid(c, still().mapColor(c.getMapColor()).sounds(BlockSoundGroup.WOOL)));
        }
    }
    public static final Block VOID_FLOOR = add("hotel_void_floor", new Fittings.VoidFloor(still().sounds(BlockSoundGroup.AMETHYST_BLOCK).luminance(s -> 7)));
    public static final Block LIFT_DOOR = held("hotel_lift_door", new Fittings.LiftDoor(brass().strength(2.0F, 6.0F).sounds(BlockSoundGroup.METAL)));
    public static final Block LIFT_PANEL = held("hotel_lift_panel", new Fittings.LiftPanel(brass().sounds(BlockSoundGroup.METAL).luminance(s -> 5).pistonBehavior(PistonBehavior.DESTROY), 3.0, 0.0, 15.0, 13.0, 16.0, 16.0));
    public static final Block LIFT_DIAL = held("hotel_lift_dial", new Fittings.ShownHung(brass().sounds(BlockSoundGroup.METAL), 0.0, 4.0, 14.0, 16.0, 12.0, 16.0));

    public static final Block HIGH_WATER = add("hotel_high_water", new Upper.HighWater(still().mapColor(MapColor.WATER_BLUE).noCollision().liquid().sounds(BlockSoundGroup.INTENTIONALLY_EMPTY)));
    public static final Block DROP = add("hotel_drop", new Upper.Drop(still().mapColor(MapColor.WATER_BLUE).luminance(s -> 7).sounds(BlockSoundGroup.SLIME))), DRIZZLE = add("hotel_drizzle", new Upper.Thin(still().mapColor(MapColor.CLEAR).noCollision()));
    public static final Block CANVAS = add("hotel_canvas", new Upper.Canvas(still().mapColor(MapColor.PURPLE).noCollision().sounds(BlockSoundGroup.WOOL)));
    public static final Block FLAT = add("hotel_flat", new Upper.Flat(still().mapColor(MapColor.PURPLE).sounds(BlockSoundGroup.SCAFFOLDING)));
    public static final Block BUD = add("hotel_bud", new Upper.Bud(still().mapColor(MapColor.DARK_GREEN).sounds(BlockSoundGroup.CHERRY_WOOD)));
    /** What a room inside a picture is painted with. */
    public static final Map<String, Block> PAINT = new LinkedHashMap<>();
    /** A piece of furniture, and the same turned over so that it stands on the ceiling; and those that float head down under the high water. */
    public static final Map<Block, Block> TURNED = new LinkedHashMap<>(), FLOATING = new LinkedHashMap<>();
    public static final Map<DyeColor, Block> TURNED_RUNNERS = new LinkedHashMap<>(), CLIMBS = new LinkedHashMap<>();

    static {
        for (String n : List.of("wall", "panel", "floor", "carpet", "ceiling")) {
            PAINT.put(n, add("hotel_paint_" + n, new Upper.Wet(still().mapColor(n.equals("carpet") ? MapColor.RED : n.equals("wall") ? MapColor.PURPLE : MapColor.BROWN).sounds(BlockSoundGroup.HONEY))));
        }
        List<Block> turn = new ArrayList<>(List.of(ARMCHAIR, BANQUETTE, BED, NIGHTSTAND, DRESSER, WARDROBE, TABLE, TEA_SET, SUITCASE_SMALL, SUITCASE_MEDIUM, SUITCASE_LARGE, RADIATOR, MIRROR, PICTURE, PLANT, COAT_RACK, UMBRELLA_STAND,
            BASIN, BATH, PIANO, TABLE_LAMP, SCONCE, CHANDELIER, RADIO, HEARTH, MANTEL, CURTAIN, PORTIERE, PHONE, VENDING));
        for (String kind : List.of("skirting", "cornice", "counter", "door")) {
            for (String w : WOODS) {
                turn.add(Registries.BLOCK.get(Dreamrift.id("hotel_" + kind + "_" + w)));
            }
        }
        for (Block b : turn) {
            TURNED.put(b, add("hotel_turned_" + Registries.BLOCK.getId(b).getPath().substring(6), Upper.Turned.make(b, turned(b))));
        }
        for (Block b : List.of(ARMCHAIR, BED, NIGHTSTAND, TABLE, SUITCASE_SMALL, SUITCASE_MEDIUM, SUITCASE_LARGE)) {
            FLOATING.put(b, add("hotel_float_" + Registries.BLOCK.getId(b).getPath().substring(6), Upper.Turned.afloat(b, turned(b))));
        }
        for (DyeColor c : DyeColor.values()) {
            TURNED_RUNNERS.put(c, add("hotel_turned_runner_" + c.asString(), new Upper.TurnedRunner(still().mapColor(c.getMapColor()).noCollision().sounds(BlockSoundGroup.WOOL))));
            add("hotel_turned_laid_" + c.asString(), new Upper.TurnedLaid(still().mapColor(c.getMapColor()).sounds(BlockSoundGroup.WOOL)));
            CLIMBS.put(c, add("hotel_climb_" + c.asString(), new Upper.Climbing(still().mapColor(c.getMapColor()).noCollision().sounds(BlockSoundGroup.WOOL))));
        }
    }

    // ---- what remembers something
    public static final BlockEntityType<HotelDoorBlock.Entity> DOOR_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("hotel_door"),
        FabricBlockEntityTypeBuilder.<HotelDoorBlock.Entity>create((p, s) -> s.isOf(THROUGH_DOOR) ? new ThroughDoor.Leaf(p, s) : new HotelDoorBlock.Entity(p, s), withThrough()).build());
    public static final BlockEntityType<Furniture.Kept> KEPT = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("hotel_kept"),
        FabricBlockEntityTypeBuilder.create(Furniture.Kept::new, NIGHTSTAND, DRESSER, WARDROBE, SUITCASE_SMALL, SUITCASE_MEDIUM, SUITCASE_LARGE, LUGGAGE).build());
    public static final BlockEntityType<Fittings.Hooks> HOOKS = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("hotel_key_rack"),
        FabricBlockEntityTypeBuilder.create(Fittings.Hooks::new, KEY_RACK).build());
    public static final BlockEntityType<Fittings.Numbered> NUMBERED = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("hotel_plate"),
        FabricBlockEntityTypeBuilder.create(Fittings.Numbered::new, PLATE, BUD, PHONE, SMALL_DOOR).build());
    public static final BlockEntityType<Fittings.Face> FACE = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("hotel_face"),
        FabricBlockEntityTypeBuilder.create(Fittings.Face::new, CLOCK, DOLLHOUSE, LIFT_DIAL, GRAND_CLOCK, GREAT_CLOCK).build());

    private HotelBlocks() {
    }

    private static FabricBlockSettings brass() {
        return FabricBlockSettings.create().mapColor(MapColor.GOLD).strength(1.2F).sounds(BlockSoundGroup.LANTERN).nonOpaque();
    }

    private static FabricBlockSettings wood(String wood) {
        MapColor c = switch (wood) {
            case "walnut" -> MapColor.BROWN;
            case "cream" -> MapColor.OFF_WHITE;
            case "navy" -> MapColor.BLUE;
            default -> MapColor.TERRACOTTA_RED;
        };
        return FabricBlockSettings.create().mapColor(c).strength(1.8F, 3.0F).sounds(BlockSoundGroup.WOOD).burnable();
    }

    private static FabricBlockSettings cloth() {
        return FabricBlockSettings.create().mapColor(MapColor.RED).strength(1.0F).sounds(BlockSoundGroup.WOOL).nonOpaque().burnable();
    }

    private static FabricBlockSettings leather() {
        return FabricBlockSettings.create().mapColor(MapColor.BROWN).strength(0.8F).sounds(BlockSoundGroup.WOOD).nonOpaque().burnable();
    }

    private static FabricBlockSettings marble(MapColor color) {
        return FabricBlockSettings.create().mapColor(color).strength(2.0F, 6.0F).sounds(BlockSoundGroup.CALCITE);
    }

    /** Cannot be broken or moved: it is part of the hotel. */
    private static FabricBlockSettings still() {
        return FabricBlockSettings.create().mapColor(MapColor.GOLD).strength(-1.0F, 3600000.0F).nonOpaque().dropsNothing().pistonBehavior(PistonBehavior.BLOCK);
    }

    private static Block[] withThrough() {
        List<Block> all = new ArrayList<>(DOORS);
        all.add(THROUGH_DOOR);
        return all.toArray(new Block[0]);
    }

    /** As the thing is that is turned over, but part of the house. */
    private static AbstractBlock.Settings turned(Block of) {
        return AbstractBlock.Settings.copy(of).strength(-1.0F, 3600000.0F).nonOpaque().dropsNothing().pistonBehavior(PistonBehavior.BLOCK);
    }

    private static Block door(String wood, MapColor color) {
        Block b = held("hotel_door_" + wood, new HotelDoorBlock(FabricBlockSettings.create().mapColor(color).strength(3.0F).nonOpaque().burnable().pistonBehavior(PistonBehavior.DESTROY)));
        DOORS.add(b);
        return b;
    }

    private static Block held(String name, Block block) {
        HELD.put(name, block);
        return add(name, block);
    }

    private static Block add(String name, Block block) {
        return Registry.register(Registries.BLOCK, Dreamrift.id(name), block);
    }

    static void init() {
    }
}
