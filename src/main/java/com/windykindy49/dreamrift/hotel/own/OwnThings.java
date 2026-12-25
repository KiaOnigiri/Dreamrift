package com.windykindy49.dreamrift.hotel.own;

import java.util.List;

import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Rarity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.block.Connects;

/** What there is about a number of one's own: the key and the plate, the plaster behind the wallpaper, the door seen from within. */
public final class OwnThings {
    public static final Block SHELL = Registry.register(Registries.BLOCK, Dreamrift.id("own_shell"), new Shell(FabricBlockSettings.create().mapColor(MapColor.OFF_WHITE).strength(-1.0F, 3600000.0F).nonOpaque().dropsNothing()
        .sounds(BlockSoundGroup.CALCITE).pistonBehavior(PistonBehavior.BLOCK).allowsSpawning((s, w, p, t) -> false).solidBlock((s, w, p) -> !s.get(Shell.CLEAR)).suffocates((s, w, p) -> false).blockVision((s, w, p) -> false)));
    public static final Block DOOR = Registry.register(Registries.BLOCK, Dreamrift.id("own_door"), new InnerDoor(FabricBlockSettings.create().mapColor(MapColor.BROWN).strength(-1.0F, 3600000.0F).nonOpaque().dropsNothing()
        .sounds(BlockSoundGroup.WOOD).pistonBehavior(PistonBehavior.BLOCK)));
    /** Clear glass in thin brass, for the windows of such a number; it can be taken along and made. */
    public static final Block WINDOW = Registry.register(Registries.BLOCK, Dreamrift.id("own_window"), new Window(FabricBlockSettings.create().strength(0.3F).sounds(BlockSoundGroup.GLASS).nonOpaque()));
    public static final BlockEntityType<InnerDoor.Leaf> INNER_DOOR = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("own_door"), FabricBlockEntityTypeBuilder.create(InnerDoor.Leaf::new, DOOR).build());

    public static final EntityType<OwnPlateEntity> PLATE_ENTITY = Registry.register(Registries.ENTITY_TYPE, Dreamrift.id("own_plate"),
        FabricEntityTypeBuilder.<OwnPlateEntity>create(SpawnGroup.MISC, OwnPlateEntity::new).dimensions(EntityDimensions.fixed(0.5F, 0.34F)).trackRangeBlocks(64).trackedUpdateRate(3).disableSaving().fireImmune().build());

    public static final Item KEY = Registry.register(Registries.ITEM, Dreamrift.id("own_key"), new Key(new FabricItemSettings().maxCount(1).rarity(Rarity.EPIC).fireproof()));
    public static final Item SECOND_KEY = Registry.register(Registries.ITEM, Dreamrift.id("own_key_second"), new Key(new FabricItemSettings().maxCount(1).rarity(Rarity.RARE)));
    public static final Item WINDOW_ITEM = Registry.register(Registries.ITEM, Dreamrift.id("own_window"), new BlockItem(WINDOW, new FabricItemSettings()));
    public static final Item PLATE = Registry.register(Registries.ITEM, Dreamrift.id("own_plate"), new Plate(new FabricItemSettings().maxCount(16).rarity(Rarity.RARE)));

    // ---- what is heard of it
    public static final SoundEvent GIVES = add("block.own_door.gives"), STUCK = add("block.own_door.stuck"), OPENS = add("block.own_door.open"), SHUTS = add("block.own_door.shut"), SETTLES = add("block.own_plate.settle"),
        HANGS = add("block.own_plate.hang"), MOVED = add("ambient.own.furniture"), THROWN = add("ambient.own.thrown");

    private OwnThings() {
    }

    private static SoundEvent add(String name) {
        return Registry.register(Registries.SOUND_EVENT, Dreamrift.id(name), SoundEvent.of(Dreamrift.id(name)));
    }

    static void init() {
        ItemGroupEvents.modifyEntriesEvent(RegistryKey.of(RegistryKeys.ITEM_GROUP, Dreamrift.id("hotel"))).register(entries -> {
            entries.add(KEY);
            entries.add(SECOND_KEY);
            entries.add(PLATE);
            entries.addAfter(HotelBlocks.RAIN_PANE, WINDOW_ITEM);
        });
    }

    /** Which number a key or a plate belongs to, by its place on the board; -1 for one that belongs to none yet. */
    public static int slot(ItemStack stack) {
        return stack.hasNbt() && stack.getNbt().contains("Room") ? stack.getNbt().getInt("Room") : -1;
    }

    static ItemStack made(Item item, Suite s, int serial) {
        ItemStack stack = new ItemStack(item);
        stack.getOrCreateNbt().putInt("Room", s.slot);
        stack.getNbt().putInt("Number", s.number);
        if (item != PLATE) {
            stack.getNbt().putInt("Serial", serial);
        }
        return stack;
    }

    private static Text named(ItemStack stack, String key) {
        int n = stack.hasNbt() ? stack.getNbt().getInt("Number") : 0;
        return n > 0 ? Text.translatable(key + ".of", Integer.toString(n)) : Text.translatable(key);
    }

    /** Panes that join one to another and to whatever is beside them, also when a room is laid out. */
    static class Window extends PaneBlock implements Connects {
        Window(Settings settings) {
            super(settings);
        }

        @Override
        public BlockState connected(BlockState state, BlockView world, BlockPos pos) {
            return state.with(NORTH, this.joins(world, pos, Direction.NORTH)).with(SOUTH, this.joins(world, pos, Direction.SOUTH)).with(EAST, this.joins(world, pos, Direction.EAST)).with(WEST, this.joins(world, pos, Direction.WEST));
        }

        private boolean joins(BlockView world, BlockPos pos, Direction d) {
            BlockState st = world.getBlockState(pos.offset(d));
            return this.connectsTo(st, st.isSideSolidFullSquare(world, pos.offset(d), d.getOpposite()));
        }
    }

    /** A key to a number of somebody's own. */
    public static class Key extends Item {
        Key(Settings settings) {
            super(settings);
        }

        public static int serial(ItemStack stack) {
            return stack.hasNbt() ? stack.getNbt().getInt("Serial") : 0;
        }

        @Override
        public Text getName(ItemStack stack) {
            return named(stack, this.getTranslationKey());
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> lines, TooltipContext context) {
            if (stack.hasNbt() && !stack.getNbt().getString("Owner").isEmpty()) {
                lines.add(Text.translatable("tooltip.dreamrift.own_key_second", stack.getNbt().getString("Owner")).formatted(Formatting.GRAY));
            }
        }
    }

    /** A plate with somebody's number, to be hung on a door. */
    public static class Plate extends Item {
        Plate(Settings settings) {
            super(settings);
        }

        @Override
        public Text getName(ItemStack stack) {
            return named(stack, this.getTranslationKey());
        }
    }
}
