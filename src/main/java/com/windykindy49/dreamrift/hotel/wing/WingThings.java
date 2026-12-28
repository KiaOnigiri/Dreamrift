package com.windykindy49.dreamrift.hotel.wing;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.hotel.Cloakroom;
import com.windykindy49.dreamrift.hotel.Found;
import com.windykindy49.dreamrift.hotel.HotelGuest;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.block.Furniture;
import com.windykindy49.dreamrift.hotel.entity.HotelStaff;

/** What there is beyond the hundredth number and nowhere else: what the management gives, eleven postcards, a tag of brass, and a door that turns. */
public final class WingThings {
    // ---- what is heard there
    public static final SoundEvent STEP_BEHIND = add("ambient.wing.step_behind"), TURNED = add("ambient.wing.turned"), VACATED = add("ambient.wing.vacated"), GIFT_OPENS = add("block.wing_gift.open"), CHAIN_HOLDS = add("block.wing_chain.holds"),
        CHAIN_SLIDES = add("block.wing_chain.slide"), CARD_TURNS = add("item.wing_postcard.turn"), TAG_CLINKS = add("item.wing_tag.clink"), VIEW_WAKES = add("block.wing_view.wake"), DOOR_RISES = add("entity.wing_door.rise"), DOOR_TURNS = add("entity.wing_door.turn"),
        DOOR_SINKS = add("entity.wing_door.sink");

    // ---- blocks
    public static final Block GIFT = Registry.register(Registries.BLOCK, Dreamrift.id("wing_gift"), new Gifts.Parcel(FabricBlockSettings.create().mapColor(MapColor.OFF_WHITE).strength(0.4F).nonOpaque().dropsNothing().sounds(BlockSoundGroup.WOOL)
        .pistonBehavior(PistonBehavior.DESTROY)));
    /** Somebody runs, and there is a door where they run to: it burns with a green light of its own. */
    public static final Block EXIT = Registry.register(Registries.BLOCK, Dreamrift.id("wing_exit"), new Furniture.Hung(FabricBlockSettings.create().mapColor(MapColor.DARK_GREEN).strength(0.6F).nonOpaque().sounds(BlockSoundGroup.LANTERN).luminance(s -> 8)
        .pistonBehavior(PistonBehavior.DESTROY), 0.0, 4.0, 14.0, 16.0, 12.0, 16.0));

    // ---- things
    public static final Item POSTCARD = item("wing_postcard", new Postcards.Card(new FabricItemSettings().maxCount(1).rarity(Rarity.UNCOMMON)));
    public static final Item CASE = item("wing_case", new Case(new FabricItemSettings().maxCount(1).rarity(Rarity.RARE)));
    public static final Item VIEW = item("wing_view", new ViewEntity.Frame(new FabricItemSettings().maxCount(1).rarity(Rarity.RARE)));
    public static final Item CHAIN = item("wing_chain", new ChainEntity.Chain(new FabricItemSettings().rarity(Rarity.UNCOMMON)));
    public static final Item EXIT_ITEM = item("wing_exit", new BlockItem(EXIT, new FabricItemSettings().rarity(Rarity.UNCOMMON)));
    public static final Item TAG = item("wing_tag", new Item(new FabricItemSettings().maxCount(1).rarity(Rarity.EPIC).fireproof()));

    // ---- and what goes about, or hangs
    public static final EntityType<ViewEntity> VIEW_ENTITY = entity("wing_view", FabricEntityTypeBuilder.<ViewEntity>create(SpawnGroup.MISC, ViewEntity::new).dimensions(EntityDimensions.fixed(0.5F, 0.5F)).trackRangeBlocks(64).trackedUpdateRate(Integer.MAX_VALUE).forceTrackedVelocityUpdates(false));
    public static final EntityType<ChainEntity> CHAIN_ENTITY = entity("wing_chain", FabricEntityTypeBuilder.<ChainEntity>create(SpawnGroup.MISC, ChainEntity::new).dimensions(EntityDimensions.fixed(0.4F, 0.3F)).trackRangeBlocks(48).trackedUpdateRate(20));
    public static final EntityType<ThirteenCat> CAT = entity("wing_cat", FabricEntityTypeBuilder.<ThirteenCat>create(SpawnGroup.MISC, ThirteenCat::new).dimensions(EntityDimensions.fixed(0.6F, 0.6F)).trackRangeBlocks(48));
    public static final EntityType<RevolvingDoor> DOOR = entity("wing_door", FabricEntityTypeBuilder.<RevolvingDoor>create(SpawnGroup.MISC, RevolvingDoor::new).dimensions(EntityDimensions.fixed(2.6F, 3.4F)).trackRangeBlocks(96).trackedUpdateRate(2).disableSaving());

    private WingThings() {
    }

    private static SoundEvent add(String name) {
        return Registry.register(Registries.SOUND_EVENT, Dreamrift.id(name), SoundEvent.of(Dreamrift.id(name)));
    }

    private static Item item(String name, Item item) {
        return Registry.register(Registries.ITEM, Dreamrift.id(name), item);
    }

    private static <T extends Entity> EntityType<T> entity(String name, FabricEntityTypeBuilder<T> builder) {
        return Registry.register(Registries.ENTITY_TYPE, Dreamrift.id(name), builder.build());
    }

    static void init() {
        FabricDefaultAttributeRegistry.register(CAT, HotelStaff.attributes(13.0, 0.3));
        ItemGroupEvents.modifyEntriesEvent(RegistryKey.of(RegistryKeys.ITEM_GROUP, Dreamrift.id("hotel"))).register(entries -> {
            entries.add(CASE);
            ViewEntity.both().forEach(entries::add);
            entries.add(CHAIN);
            entries.add(EXIT_ITEM);
            entries.add(TAG);
            for (int i = 1; i <= Postcards.ALL; i++) {
                entries.add(Postcards.of(i));
            }
        });
    }

    // ------------------------------------------------------------------------------------------------ the case

    /** A case whose lining is the cloakroom of the hotel: whoever opens it awake has before them what they have left there, and nobody else's. */
    static final class Case extends Item {
        Case(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
            ItemStack stack = player.getStackInHand(hand);
            if (player instanceof ServerPlayerEntity p) {
                if (SleepManager.isAsleep(p)) {
                    p.sendMessage(Text.translatable("message.dreamrift.hotel.pillow_asleep"), true);
                    return TypedActionResult.fail(stack);
                }
                open(p);
            }
            return TypedActionResult.success(stack, world.isClient());
        }
    }

    static void open(ServerPlayerEntity p) {
        int rows = Cloakroom.places(HotelGuest.of(p)) / 9;
        ScreenHandlerType<?> type = List.of(ScreenHandlerType.GENERIC_9X1, ScreenHandlerType.GENERIC_9X2, ScreenHandlerType.GENERIC_9X3, ScreenHandlerType.GENERIC_9X4, ScreenHandlerType.GENERIC_9X5, ScreenHandlerType.GENERIC_9X6).get(Math.min(6, rows) - 1);
        p.openHandledScreen(new SimpleNamedScreenHandlerFactory((id, inv, who) -> new GenericContainerScreenHandler(type, id, inv, new Store(p, rows * 9), rows), Text.translatable("screen.dreamrift.hotel_call")));
        p.getWorld().playSound(null, p.getBlockPos(), HotelSounds.SUITCASE_OPENS, SoundCategory.PLAYERS, 0.8F, 1.0F);
        com.windykindy49.dreamrift.hotel.Hotel.grant(p, "wing_case");
    }

    /** The cloakroom of one guest while it is open before them. Whatever is moved is written down at once, so that nothing can be in two places. */
    static final class Store extends SimpleInventory {
        private final ServerPlayerEntity whose;
        /** What lay in each place when it was last looked at. */
        private final List<ItemStack> seen = new ArrayList<>();
        private final boolean ready;

        Store(ServerPlayerEntity whose, int places) {
            super(places);
            this.whose = whose;
            List<ItemStack> all = HotelGuest.of(whose).store();
            for (int i = 0; i < places && i < all.size(); i++) {
                // (what lies there bears the mark of the house; out here it is a thing like any other)
                this.setStack(i, Found.clean(all.get(i).copy()));
                this.seen.add(this.getStack(i).copy());
            }
            this.ready = true;
        }

        @Override
        public void markDirty() {
            super.markDirty();
            if (!this.ready) {
                return;
            }
            HotelGuest g = HotelGuest.of(this.whose);
            List<ItemStack> all = g.store();
            for (int i = 0; i < this.seen.size(); i++) {
                ItemStack s = this.getStack(i).copy();
                // (only what has been moved here: a bellhop who could not hand something over hangs it back when the dream goes, and that may be now)
                if (!ItemStack.areEqual(s, this.seen.get(i))) {
                    this.seen.set(i, s.copy());
                    all.set(i, s.isEmpty() ? ItemStack.EMPTY : Found.keep(s));
                }
            }
            g.setStore(all);
            DreamerState.of(this.whose.getServer()).markDirty();
        }

        @Override
        public boolean canPlayerUse(PlayerEntity player) {
            return player == this.whose && player.isAlive() && !SleepManager.isAsleep(this.whose);
        }

        @Override
        public void onClose(PlayerEntity player) {
            this.markDirty();
            player.getWorld().playSound(null, player.getBlockPos(), HotelSounds.SUITCASE_CLOSES, SoundCategory.PLAYERS, 0.8F, 1.0F);
        }
    }
}
