package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.Dreamrift;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.block.Block;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BedItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Rarity;

/** Everything of the hotel that can be held in the hand. */
public final class HotelItems {
    private static final List<Item> SHOWN = new ArrayList<>();
    public static final Map<Block, Item> BLOCKS = new LinkedHashMap<>();

    // ---- the guest's own
    public static final Item CARD = add("hotel_card", new Things.Card(new FabricItemSettings().maxCount(1).rarity(Rarity.UNCOMMON)));
    public static final Item GUEST_CARD = add("hotel_guest_card", new Things.GuestCard(new FabricItemSettings().maxCount(1).rarity(Rarity.RARE)));
    public static final Item BOOKLET = add("hotel_booklet", new Things.Booklet(new FabricItemSettings().maxCount(1)));
    public static final Item TIP = add("hotel_tip", new Item(new FabricItemSettings()));
    public static final Item KEY = add("hotel_key", new Things.Key(new FabricItemSettings().maxCount(1)));

    // ---- what is taken home
    public static final Item SIGN = add("hotel_sign", new Things.Sign(new FabricItemSettings().maxCount(16)));
    public static final Item ROBE = add("hotel_robe", new Things.Worn(ArmorItem.Type.CHESTPLATE, new FabricItemSettings().maxCount(1)));
    public static final Item SLIPPERS = add("hotel_slippers", new Things.Worn(ArmorItem.Type.BOOTS, new FabricItemSettings().maxCount(1)));
    public static final Item TEA = add("hotel_tea", new Things.Drink(new FabricItemSettings().maxCount(16).food(new FoodComponent.Builder().hunger(2).saturationModifier(0.4F).alwaysEdible().build()), 30.0F, false));
    public static final Item COCOA = add("hotel_cocoa", new Things.Drink(new FabricItemSettings().maxCount(16).food(new FoodComponent.Builder().hunger(4).saturationModifier(0.6F).alwaysEdible().build()), 45.0F, true));
    public static final Item SUPPER = add("hotel_supper", new Things.Supper(new FabricItemSettings().maxCount(1).food(new FoodComponent.Builder().hunger(14).saturationModifier(0.9F).alwaysEdible().build())));
    public static final Item UMBRELLA = add("hotel_umbrella", new Things.Umbrella(new FabricItemSettings().maxCount(1).rarity(Rarity.RARE)));
    public static final Item LIGHTER = add("hotel_lighter", new Things.Lighter(new FabricItemSettings().maxCount(1).rarity(Rarity.RARE)));
    public static final Item HAIRPIN = add("hotel_hairpin", new Things.Hairpin(new FabricItemSettings().maxCount(1).rarity(Rarity.RARE)));

    // ---- from the floors above the twentieth number
    public static final Item MINT = add("hotel_mint", new Things.Sweet(new FabricItemSettings().food(new FoodComponent.Builder().hunger(1).saturationModifier(0.2F).alwaysEdible().snack().build()), 20.0F));
    public static final Item LIVERY_CAP = add("hotel_livery_cap", new Things.Worn(ArmorItem.Type.HELMET, new FabricItemSettings().maxCount(1).rarity(Rarity.UNCOMMON))),
        LIVERY_COAT = add("hotel_livery_coat", new Things.Worn(ArmorItem.Type.CHESTPLATE, new FabricItemSettings().maxCount(1).rarity(Rarity.UNCOMMON)));
    public static final Item CAN = add("hotel_watering_can", new Things.Can(new FabricItemSettings().maxCount(1)));

    // ---- from the floors above the sixtieth
    public static final Item LIVERY_TROUSERS = add("hotel_livery_trousers", new Things.Worn(ArmorItem.Type.LEGGINGS, new FabricItemSettings().maxCount(1).rarity(Rarity.UNCOMMON))),
        LIVERY_SHOES = add("hotel_livery_shoes", new Things.Worn(ArmorItem.Type.BOOTS, new FabricItemSettings().maxCount(1).rarity(Rarity.UNCOMMON)));
    public static final Item LUGGAGE_CART = add("hotel_luggage_cart", new Things.LuggageCart(new FabricItemSettings().maxCount(1).rarity(Rarity.RARE)));
    public static final Item STRANGE_KEY = add("hotel_strange_key", new Things.StrangeKey(new FabricItemSettings().maxDamage(9).rarity(Rarity.RARE)));
    public static final Item WATCH = add("hotel_watch", new Things.PocketWatch(new FabricItemSettings().maxCount(1).rarity(Rarity.EPIC)));
    public static final Item CANE = add("hotel_cane", new Things.Cane(new FabricItemSettings().maxDamage(180).rarity(Rarity.UNCOMMON)));

    // ---- for builders
    public static final Item PLAN_DOORS = add("hotel_plan_doors", new Things.Plan(new FabricItemSettings().maxCount(1))), PLAN_WALLS = add("hotel_plan_walls", new Things.Plan(new FabricItemSettings().maxCount(1))),
        PLAN_LIGHTS = add("hotel_plan_lights", new Things.Plan(new FabricItemSettings().maxCount(1))), PLAN_FURNITURE = add("hotel_plan_furniture", new Things.Plan(new FabricItemSettings().maxCount(1))),
        PLAN_SERVICE = add("hotel_plan_service", new Things.Plan(new FabricItemSettings().maxCount(1))), PLAN_LIFT = add("hotel_plan_lift", new Things.Plan(new FabricItemSettings().maxCount(1)));
    public static final Item DIGIT = add("hotel_digit", new Item(new FabricItemSettings()));

    static {
        HotelBlocks.HELD.forEach((name, block) -> {
            Item i = add(name, block == HotelBlocks.THROUGH_DOOR ? new Things.PairedDoor(block, new FabricItemSettings().maxCount(2).rarity(Rarity.RARE)) : block == HotelBlocks.BED ? new BedItem(block, new FabricItemSettings().maxCount(1)) : block instanceof com.windykindy49.dreamrift.hotel.block.HotelDoorBlock
                ? new Things.NumberedDoor(block, new FabricItemSettings()) : new BlockItem(block, new FabricItemSettings()));
            BLOCKS.put(block, i);
        });
    }

    /** Whoever has one of these in a pocket has the chapter about it in the book. */
    static final java.util.Map<Item, String> TEACH = new java.util.HashMap<>();

    static {
        TEACH.put(HotelBlocks.BELL.asItem(), "hotel_bell");
        TEACH.put(SIGN, "hotel_sign");
        TEACH.put(ROBE, "hotel_robe");
        TEACH.put(SLIPPERS, "hotel_robe");
        TEACH.put(LIVERY_CAP, "hotel_livery");
        TEACH.put(LIVERY_COAT, "hotel_livery");
        TEACH.put(CAN, "hotel_watering_can");
        TEACH.put(LIVERY_TROUSERS, "hotel_livery");
        TEACH.put(LIVERY_SHOES, "hotel_livery");
        TEACH.put(LUGGAGE_CART, "hotel_luggage_cart");
        TEACH.put(STRANGE_KEY, "hotel_strange_key");
        TEACH.put(WATCH, "hotel_watch");
        TEACH.put(HotelBlocks.THROUGH_DOOR.asItem(), "hotel_through_door");
        TEACH.put(HotelBlocks.PHONE.asItem(), "hotel_phone");
        TEACH.put(PLAN_DOORS, "hotel_plan_doors");
        TEACH.put(PLAN_WALLS, "hotel_plan_walls");
        TEACH.put(PLAN_LIGHTS, "hotel_plan_lights");
        TEACH.put(PLAN_FURNITURE, "hotel_plan_furniture");
        TEACH.put(PLAN_SERVICE, "hotel_plan_service");
        TEACH.put(PLAN_LIFT, "hotel_plan_lift");
    }

    public static final Item PORTER_EGG = add("hotel_porter_spawn_egg", new SpawnEggItem(HotelEntities.PORTER, 0x1B2340, 0xE0B34C, new FabricItemSettings()));
    public static final Item BELLHOP_EGG = add("hotel_bellhop_spawn_egg", new SpawnEggItem(HotelEntities.BELLHOP, 0x7A4A2C, 0xA32634, new FabricItemSettings()));
    public static final Item PAPERER_EGG = add("hotel_paperer_spawn_egg", new SpawnEggItem(HotelEntities.PAPERER, 0x7B2230, 0xE7C98A, new FabricItemSettings()));
    public static final Item MATRON_EGG = add("hotel_matron_spawn_egg", new SpawnEggItem(HotelEntities.MATRON, 0xD9D6DE, 0x6E7FA8, new FabricItemSettings()));
    public static final Item OVERSLEEPER_EGG = add("hotel_oversleeper_spawn_egg", new SpawnEggItem(HotelEntities.OVERSLEEPER, 0x7D93B8, 0x5A2430, new FabricItemSettings()));
    public static final Item MANAGER_EGG = add("hotel_manager_spawn_egg", new SpawnEggItem(HotelEntities.MANAGER, 0x5A2A1C, 0xE8C25A, new FabricItemSettings()));
    public static final Item CAT_EGG = add("hotel_cat_spawn_egg", new SpawnEggItem(HotelEntities.CAT, 0x17151C, 0xD9A441, new FabricItemSettings()));

    public static final ItemGroup GROUP = Registry.register(Registries.ITEM_GROUP, Dreamrift.id("part_1_hotel"), FabricItemGroup.builder()
        .displayName(Text.translatable("itemGroup.dreamrift.hotel")).icon(() -> new ItemStack(CARD))
        .entries((context, entries) -> SHOWN.forEach(entries::add)).build());

    private HotelItems() {
    }

    private static Item add(String name, Item item) {
        SHOWN.add(item);
        return Registry.register(Registries.ITEM, Dreamrift.id(name), item);
    }

    static void init() {
    }
}
