package com.windykindy49.dreamrift.bed.item;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.block.Bricks;
import com.windykindy49.dreamrift.bed.block.Fort;
import com.windykindy49.dreamrift.bed.draw.AlbumItem;
import com.windykindy49.dreamrift.bed.draw.CrayonItem;
import com.windykindy49.dreamrift.bed.draw.DrawingItem;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Rarity;

/** Every thing of the chapter that can be held, but for the bricks, which are in {@link Bricks}. */
public final class BedItems {
    /** In the order the tab of the chapter shows them. */
    public static final List<Item> ALL = new ArrayList<>();

    // ---------------------------------------------------------------- small things that lie about
    public static final Item BUTTON = part("bed_button"), THREAD = part("bed_thread"), SPRING = part("bed_spring"), COG = part("bed_cog"), RUBBER = part("bed_rubber_band"), COTTON = part("bed_cotton"),
        BEAD = part("bed_bead"), MARBLE = part("bed_marble"), COIN = part("bed_coin"), CLIP = part("bed_clip"), PAPER = part("bed_paper"), MATCHBOX = part("bed_matchbox"), SPOOL = part("bed_spool");
    public static final Item KEY = add("bed_key", new Toys.Part(new FabricItemSettings().maxCount(1)));
    public static final Item SOCK = add("bed_sock", new Toys.Sock(new FabricItemSettings().maxCount(1)));

    // ---------------------------------------------------------------- out of the doll's house
    public static final Item CUP = add("bed_cup", new Toys.Part(new FabricItemSettings().maxCount(16))), NEEDLE = part("bed_needle"), SCRAP = part("bed_scrap"), BLACK_BUTTON = add("bed_black_button", new Toys.Part(new FabricItemSettings().maxCount(16).rarity(Rarity.UNCOMMON)));
    public static final Item COCOA = add("bed_cocoa", new Toys2.Cocoa(new FabricItemSettings().maxCount(1)));
    public static final Item RAPIER = add("bed_rapier", new Toys2.Rapier(new FabricItemSettings().maxDamage(420)));

    // ---------------------------------------------------------------- out of the wardrobe
    public static final Item FUR = part("bed_fur"), SILK = part("bed_silk"), HOOK = part("bed_hook"), SEED = part("bed_seed");
    public static final Item LAVENDER = add("bed_lavender", new Toys3.Lavender(new FabricItemSettings().maxDamage(240)));
    public static final Item CANDLE = add("bed_candle", new com.windykindy49.dreamrift.bed.block.Candle.CandleItem(new FabricItemSettings().maxCount(8)));
    public static final Item SLIPPERS = add("bed_slippers", new Toys3.Slippers(new FabricItemSettings().maxDamage(260)));
    public static final Item PARACHUTE = add("bed_parachute", new Toys3.Parachute(new FabricItemSettings().maxDamage(300)));
    public static final Item GRAPPLE = add("bed_grapple", new Toys3.Grapple(new FabricItemSettings().maxDamage(420).rarity(Rarity.UNCOMMON)));

    // ---------------------------------------------------------------- off the chair
    public static final Item[] WEAR = new Item[com.windykindy49.dreamrift.bed.entity.SitterEntity.Wear.values().length];

    static {
        for (com.windykindy49.dreamrift.bed.entity.SitterEntity.Wear w : com.windykindy49.dreamrift.bed.entity.SitterEntity.Wear.values()) {
            WEAR[w.ordinal()] = add("bed_wear_" + w.id, new Toys3.Garment(w, new FabricItemSettings().maxCount(1)));
        }
    }

    /** What the child gives for the last of its nights: see {@link com.windykindy49.dreamrift.bed.block.StarLamp}. */
    public static final Item STAR_LAMP = add("bed_star_lamp", new BlockItem(com.windykindy49.dreamrift.bed.block.StarLamp.LAMP, new FabricItemSettings().maxCount(1).rarity(Rarity.UNCOMMON)));
    public static final Item VIAL = add("bed_vial", new Small.Vial(new FabricItemSettings().maxDamage(6).rarity(Rarity.UNCOMMON)));

    // ---------------------------------------------------------------- toys, broken and whole
    public static final Item BROKEN_YOYO = broken("yoyo"), BROKEN_SLINGSHOT = broken("slingshot"), BROKEN_PISTOL = broken("water_pistol"), BROKEN_TOP = broken("top"), BROKEN_CAR = broken("car"), BROKEN_BEAR = broken("bear"),
        BROKEN_SOLDIER = broken("soldier");
    public static final Item TORCH = add("bed_flashlight", new Toys.Torch(new FabricItemSettings().maxCount(1)));
    public static final Item YOYO = add("bed_yoyo", new Toys.Yoyo(new FabricItemSettings().maxDamage(380)));
    public static final Item SLINGSHOT = add("bed_slingshot", new Toys.Slingshot(new FabricItemSettings().maxDamage(320)));
    public static final Item PISTOL = add("bed_water_pistol", new Toys.Pistol(new FabricItemSettings().maxCount(1)));
    public static final Item TOP = add("bed_top", new Toys.Top(new FabricItemSettings().maxDamage(160)));
    public static final Item PLANE = add("bed_paper_plane", new Toys.Plane(new FabricItemSettings().maxCount(4)));
    public static final Item CAR = add("bed_car", new Toys.Placed(new FabricItemSettings().maxCount(1), "car"));
    public static final Item BEAR = add("bed_bear", new Toys.Placed(new FabricItemSettings().maxCount(1), "bear"));
    public static final Item SOLDIER = add("bed_soldier", new Toys.Placed(new FabricItemSettings().maxCount(6), "soldier"));

    // ---------------------------------------------------------------- building
    public static final Item PEG = add("bed_peg", new Fort.PegItem(Fort.PEG, new FabricItemSettings().maxCount(16)));
    public static final Item BLANKET = add("bed_blanket", new Fort.BlanketItem(new FabricItemSettings().maxCount(1)));
    public static final Item TRAVEL_FORT = add("bed_travel_fort", new Fort.TravelItem(new FabricItemSettings().maxCount(1).rarity(Rarity.UNCOMMON)));
    public static final Item MATCHBOX_BED = block("bed_matchbox_bed", BedThings.MATCHBOX_BED), SPOOL_TABLE = block("bed_spool_table", BedThings.SPOOL_TABLE), PENCIL_CASE = block("bed_pencil_case", BedThings.PENCIL_CASE),
        GARLAND = block("bed_garland", BedThings.GARLAND), BOOK_PILE = block("bed_book_pile", BedThings.BOOK_PILE), CALTROPS = block("bed_caltrops", BedThings.CALTROPS), DOMINO = block("bed_domino", BedThings.DOMINO);

    // ---------------------------------------------------------------- drawing
    public static final Item[] CRAYONS = new Item[CrayonItem.Wax.values().length];

    static {
        for (CrayonItem.Wax wax : CrayonItem.Wax.values()) {
            CRAYONS[wax.ordinal()] = add("bed_crayon_" + wax.id, new CrayonItem(wax, new FabricItemSettings().maxDamage(wax.lasts)));
        }
    }

    public static final Item ALBUM = add("bed_album", new AlbumItem(new FabricItemSettings().maxCount(1).rarity(Rarity.UNCOMMON)));
    public static final Item DRAWING = add("bed_drawing", new DrawingItem(new FabricItemSettings().maxCount(1)));

    // ---------------------------------------------------------------- out of other children's rooms, and out of books
    /** What whoever lives in each of those rooms has lost: a ring, a lamp, a plume, a horn, a mouse. */
    public static final Item[] ERRANDS = new Item[com.windykindy49.dreamrift.bed.room.Theme.values().length];

    static {
        for (com.windykindy49.dreamrift.bed.room.Theme t : com.windykindy49.dreamrift.bed.room.Theme.values()) {
            ERRANDS[t.ordinal()] = add("bed_lost_" + t.id, new Item(new FabricItemSettings().maxCount(1)));
        }
    }

    public static final Item PILLOW = add("bed_pillow", new Toys5.Pillow(new FabricItemSettings().maxCount(3))), BOOK_WAX = add("bed_book_wax", new Toys5.BookWax(new FabricItemSettings().maxCount(1)));
    public static final Item PAGE = add("bed_page", new Toys5.Page(new FabricItemSettings().maxCount(16))), BOOKMARK = add("bed_mark", new Toys5.Mark(new FabricItemSettings().maxCount(4)));
    public static final Item STICKER = add("bed_sticker", new com.windykindy49.dreamrift.bed.other.Stickers.StickerItem(new FabricItemSettings().maxCount(16)));
    public static final Item SHIP = add("bed_ship_bottle", new Toys5.Ship(new FabricItemSettings().maxCount(1).rarity(Rarity.UNCOMMON)));
    public static final Item GLOW_STAR = add("bed_glow_star", new BlockItem(com.windykindy49.dreamrift.bed.block.GlowStar.STAR, new FabricItemSettings()));
    public static final Item SHIELD = add("bed_shield", new Toys5.Shield(new FabricItemSettings().maxDamage(280).rarity(Rarity.UNCOMMON)));
    public static final Item PLOUGH = add("bed_plough", new Toys5.Plough(new FabricItemSettings().maxCount(1).rarity(Rarity.UNCOMMON)));
    public static final Item JAM = add("bed_jam", new Toys5.Jam(new FabricItemSettings().maxDamage(Toys5.Jam.SPOONS)));

    /** What each of the rooms is known for: it is given the first time one has watched there. */
    public static ItemStack reward(com.windykindy49.dreamrift.bed.room.Theme t) {
        return switch (t) {
            case PIRATES -> new ItemStack(SHIP);
            case SPACE -> new ItemStack(GLOW_STAR, 32);
            case CASTLE -> new ItemStack(SHIELD);
            case DINOS -> new ItemStack(PLOUGH);
            case DACHA -> new ItemStack(JAM);
        };
    }

    /** What there is for another night there. */
    public static ItemStack[] small(com.windykindy49.dreamrift.bed.room.Theme t, net.minecraft.util.math.random.Random dice) {
        return switch (t) {
            case PIRATES -> new ItemStack[]{new ItemStack(net.minecraft.item.Items.GOLD_NUGGET, 24 + dice.nextInt(16)), new ItemStack(MARBLE, 8)};
            case SPACE -> new ItemStack[]{new ItemStack(GLOW_STAR, 16)};
            case CASTLE -> new ItemStack[]{Bricks.handful(dice), Bricks.handful(dice), new ItemStack(DOMINO, 12)};
            case DINOS -> new ItemStack[]{new ItemStack(net.minecraft.item.Items.BONE_BLOCK, 6), new ItemStack(CRAYONS[dice.nextInt(CRAYONS.length)])};
            case DACHA -> new ItemStack[]{new ItemStack(JAM)};
        };
    }

    // ---------------------------------------------------------------- what a night watched through leaves one
    public static final Item[] BADGES = new Item[com.windykindy49.dreamrift.bed.night.NightRun.TOLD];

    static {
        for (int i = 0; i < BADGES.length; i++) {
            BADGES[i] = add("bed_badge_" + (i + 1), new Item(new FabricItemSettings().maxCount(1).rarity(Rarity.UNCOMMON)));
        }
    }

    /** The stub of black wax with which one draws a door out of a dream, once in a sleep. */
    public static final Item DOOR_WAX = add("bed_door_wax", new Toys.DoorWax(new FabricItemSettings().maxCount(1)));

    static {
        Mending.add(BROKEN_YOYO, YOYO, THREAD, 3);
        Mending.add(BROKEN_SLINGSHOT, SLINGSHOT, RUBBER, 1, THREAD, 2);
        Mending.add(BROKEN_PISTOL, PISTOL, RUBBER, 1, BUTTON, 1);
        Mending.add(BROKEN_TOP, TOP, SPRING, 1, BEAD, 2);
        Mending.add(BROKEN_CAR, CAR, SPRING, 2, COG, 2);
        Mending.add(BROKEN_BEAR, BEAR, COTTON, 3, THREAD, 2, BUTTON, 1);
        Mending.add(BROKEN_SOLDIER, SOLDIER, SPRING, 1);
        // (and what was never whole before)
        Mending.make(NEEDLE, RAPIER, THREAD, 2, BUTTON, 1);
        Mending.make(HOOK, GRAPPLE, SPOOL, 1, THREAD, 4);
    }

    public static final ItemGroup GROUP = Registry.register(Registries.ITEM_GROUP, Dreamrift.id("part_4_bed"), FabricItemGroup.builder().displayName(Text.translatable("itemGroup.dreamrift.bed"))
        .icon(() -> new ItemStack(TORCH)).entries((context, entries) -> {
            ALL.forEach(i -> {
                if (i == SOCK) {
                    for (int p = 0; p < Toys.Sock.PATTERNS; p++) {
                        entries.add(Toys.Sock.of(p));
                    }
                } else if (i == STICKER) {
                    for (int n = 0; n < com.windykindy49.dreamrift.bed.other.Stickers.MANY; n++) {
                        entries.add(com.windykindy49.dreamrift.bed.other.Stickers.stack(n));
                    }
                } else {
                    entries.add(Toys.fresh(i));
                }
            });
            Bricks.all().forEach(entries::add);
        }).build());

    private BedItems() {
    }

    private static Item add(String name, Item item) {
        ALL.add(item);
        return Registry.register(Registries.ITEM, Dreamrift.id(name), item);
    }

    private static Item part(String name) {
        return add(name, new Toys.Part(new FabricItemSettings()));
    }

    private static Item broken(String name) {
        return add("bed_broken_" + name, new Toys.Part(new FabricItemSettings().maxCount(name.equals("soldier") ? 6 : 1)));
    }

    private static Item block(String name, Block block) {
        return add(name, new BlockItem(block, new FabricItemSettings()));
    }

    public static void init() {
    }
}
