package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.quiet.block.ChairBlock;
import com.windykindy49.dreamrift.quiet.block.RockingBedBlock;
import com.windykindy49.dreamrift.quiet.entity.DropEntity;
import com.windykindy49.dreamrift.quiet.entity.LightEntity;
import com.windykindy49.dreamrift.quiet.entity.MosquitoEntity;
import com.windykindy49.dreamrift.quiet.entity.SeatEntity;
import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import com.windykindy49.dreamrift.quiet.entity.WatcherEntity;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Rarity;

/** The things, the creatures and the sounds of the quiet hour. */
public final class QuietThings {
    private static final List<Item> ALL = new ArrayList<>();

    /** What stands guard, in one's hand and on its feet; what else of the mod comes along to the island; and which of its blocks work there. */
    public static final TagKey<Item> GUARDS = TagKey.of(RegistryKeys.ITEM, Dreamrift.id("guards")), BRINGS = TagKey.of(RegistryKeys.ITEM, Dreamrift.id("quiet_brings"));
    public static final TagKey<EntityType<?>> GUARD_FOLK = TagKey.of(RegistryKeys.ENTITY_TYPE, Dreamrift.id("guards"));
    public static final TagKey<Block> WORKS = TagKey.of(RegistryKeys.BLOCK, Dreamrift.id("quiet_works"));

    public static final Block CHAIR = Registry.register(Registries.BLOCK, Dreamrift.id("quiet_chair"),
        new ChairBlock(FabricBlockSettings.create().mapColor(MapColor.OAK_TAN).strength(1.2F).sounds(BlockSoundGroup.WOOD).nonOpaque().burnable().pistonBehavior(PistonBehavior.DESTROY)));
    public static final Block BED = Registry.register(Registries.BLOCK, Dreamrift.id("quiet_bed"),
        new RockingBedBlock(FabricBlockSettings.create().strength(-1.0F, 3600000.0F).sounds(BlockSoundGroup.WOOD).nonOpaque().dropsNothing().pistonBehavior(PistonBehavior.BLOCK)));
    public static final BlockEntityType<ChairBlock.Kept> CHAIR_KEPT = Registry.register(Registries.BLOCK_ENTITY_TYPE, Dreamrift.id("quiet_chair"), FabricBlockEntityTypeBuilder.create(ChairBlock.Kept::new, CHAIR).build());

    public static final Item CHAIR_ITEM = item("quiet_chair", new BlockItem(CHAIR, new FabricItemSettings()));
    /** The pillow off the chair, and what the moon leaves of those who are driven off: they are only of the island, and nobody ever has them elsewhere. */
    public static final Item PILLOW = Registry.register(Registries.ITEM, Dreamrift.id("quiet_pillow"), new PillowItem(new FabricItemSettings().maxCount(1)));
    public static final Item MOONLIGHT = Registry.register(Registries.ITEM, Dreamrift.id("quiet_moonlight"), new Item(new FabricItemSettings().rarity(Rarity.UNCOMMON)));

    public static final EntityType<SeatEntity> SEAT = entity("quiet_seat",
        FabricEntityTypeBuilder.<SeatEntity>create(SpawnGroup.MISC, SeatEntity::new).dimensions(EntityDimensions.fixed(0.1F, 0.1F)).trackRangeBlocks(64).disableSaving().disableSummon());
    /** Whoever sleeps on the island. */
    public static final EntityType<WardEntity> WARD = entity("quiet_ward",
        FabricEntityTypeBuilder.<WardEntity>create(SpawnGroup.MISC, WardEntity::new).dimensions(EntityDimensions.changing(1.3F, 0.75F)).trackRangeBlocks(96).trackedUpdateRate(2).disableSaving().disableSummon());
    public static final EntityType<LightEntity> LIGHT = entity("quiet_light",
        FabricEntityTypeBuilder.<LightEntity>create(SpawnGroup.MISC, LightEntity::new).dimensions(EntityDimensions.fixed(0.3F, 0.3F)).trackRangeBlocks(48).trackedUpdateRate(4).disableSaving().disableSummon());

    /** Those who come. */
    public static final EntityType<WatcherEntity> SLEEPLESS = entity("quiet_sleepless",
        FabricEntityTypeBuilder.<WatcherEntity>create(SpawnGroup.MONSTER, WatcherEntity::new).dimensions(EntityDimensions.changing(0.6F, 1.95F)).trackRangeBlocks(80).trackedUpdateRate(2).disableSaving());
    public static final EntityType<MosquitoEntity> MOSQUITO = entity("quiet_mosquito",
        FabricEntityTypeBuilder.<MosquitoEntity>create(SpawnGroup.MONSTER, MosquitoEntity::new).dimensions(EntityDimensions.changing(0.75F, 0.75F)).trackRangeBlocks(80).trackedUpdateRate(1).disableSaving());
    public static final EntityType<DropEntity> DROP = entity("quiet_drop",
        FabricEntityTypeBuilder.<DropEntity>create(SpawnGroup.MONSTER, DropEntity::new).dimensions(EntityDimensions.changing(0.7F, 0.8F)).trackRangeBlocks(80).trackedUpdateRate(1).disableSaving());

    /** The letters over a sleeper; the dark that comes up where they come from, and the stain where one of them goes into a wall; moonlight; a feather. */
    public static final DefaultParticleType LETTER = particle("quiet_letter"), MIST = particle("quiet_mist"), MOON = particle("quiet_moon"), FEATHER = particle("quiet_feather"), WET = particle("quiet_wet");

    public static final SoundEvent NODS_OFF = sound("quiet.nods_off"), STROKE = sound("quiet.stroke"), GATE = sound("quiet.gate"), STIRS = sound("quiet.stirs"), MUMBLES = sound("quiet.mumbles"), TUCK = sound("quiet.tuck"),
        ROCK = sound("quiet.rock"), WHIMPER = sound("quiet.whimper"), WAKES = sound("quiet.wakes"), MORNING = sound("quiet.morning"), BREATH = sound("quiet.breath"), BREATH_OUT = sound("quiet.breath_out"), SNORE = sound("quiet.snore"), WHISTLE = sound("quiet.whistle"), MELT = sound("quiet.melt"),
        SEEP = sound("quiet.seep"), LIT = sound("quiet.lit"), DIM = sound("quiet.dim"), LIGHT_TAKEN = sound("quiet.light"), PUFF = sound("item.quiet_pillow.puff"), SITS = sound("block.quiet_chair.sit");
    public static final SoundEvent WHISPER = sound("entity.quiet_sleepless.whisper"), WHINE = sound("entity.quiet_mosquito.whine"), BITE = sound("entity.quiet_mosquito.bite"), SQUASHED = sound("entity.quiet_mosquito.death"),
        PLIP = sound("entity.quiet_drop.plip"), BURST = sound("entity.quiet_drop.death");
    /** The lullaby: all of it is played at once, each by somebody else, and who is heard says how deep the sleep is. The last is only the clock. */
    public static final SoundEvent[] LULLABY = {sound("quiet.lullaby.box"), sound("quiet.lullaby.harp"), sound("quiet.lullaby.bow"), sound("quiet.lullaby.hum"), sound("quiet.lullaby.bells"), sound("quiet.lullaby.clock")};
    public static final SoundEvent AIR = sound("quiet.air");

    public static final ItemGroup GROUP = Registry.register(Registries.ITEM_GROUP, Dreamrift.id("part_3_quiet"), FabricItemGroup.builder()
        .displayName(Text.translatable("itemGroup.dreamrift.quiet")).icon(() -> new ItemStack(CHAIR_ITEM)).entries((context, entries) -> ALL.forEach(entries::add)).build());

    private QuietThings() {
    }

    private static Item item(String name, Item item) {
        ALL.add(item);
        return Registry.register(Registries.ITEM, Dreamrift.id(name), item);
    }

    private static <T extends Entity> EntityType<T> entity(String name, FabricEntityTypeBuilder<T> type) {
        return Registry.register(Registries.ENTITY_TYPE, Dreamrift.id(name), type.build());
    }

    private static DefaultParticleType particle(String name) {
        return Registry.register(Registries.PARTICLE_TYPE, Dreamrift.id(name), FabricParticleTypes.simple());
    }

    private static SoundEvent sound(String name) {
        return Registry.register(Registries.SOUND_EVENT, Dreamrift.id(name), SoundEvent.of(Dreamrift.id(name)));
    }

    static void init() {
        FabricDefaultAttributeRegistry.register(SLEEPLESS, WatcherEntity.attributes());
        FabricDefaultAttributeRegistry.register(MOSQUITO, MosquitoEntity.attributes());
        FabricDefaultAttributeRegistry.register(DROP, DropEntity.attributes());
    }

    /** One of them is no more: what was dark goes up like mist. */
    static void melt(ServerWorld world, Entity e) {
        world.spawnParticles(MIST, e.getX(), e.getBodyY(0.5), e.getZ(), 14, e.getWidth() * 0.4, e.getHeight() * 0.3, e.getWidth() * 0.4, 0.02);
        world.playSound(null, e.getX(), e.getY(), e.getZ(), MELT, SoundCategory.HOSTILE, 0.7F, 0.9F + world.random.nextFloat() * 0.2F);
    }
}
