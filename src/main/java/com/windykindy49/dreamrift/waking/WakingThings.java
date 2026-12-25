package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.Dreamrift;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Rarity;

/** The things, the creatures and the sounds of the chapter of false awakenings. */
public final class WakingThings {
    private static final List<Item> ALL = new ArrayList<>();

    public static final Item COIN = item("waking_coin", new WakingCoinItem(new FabricItemSettings().maxCount(1).rarity(Rarity.UNCOMMON)));

    public static final Item FACE = item("waking_face", new WakingFaceItem(new FabricItemSettings().maxCount(1).rarity(Rarity.RARE)));

    public static final EntityType<WakingCoinEntity> COIN_ENTITY = entity("waking_coin",
        FabricEntityTypeBuilder.<WakingCoinEntity>create(SpawnGroup.MISC, WakingCoinEntity::new).dimensions(EntityDimensions.fixed(0.35F, 0.35F)).trackRangeBlocks(32).trackedUpdateRate(2));
    /** Somebody with one's own face: in a false morning, on one's trail in the upper reaches, beside the Dream Eater; and the copy a thrown mask leaves. */
    public static final EntityType<WakingDoubleEntity> DOUBLE = entity("waking_double",
        FabricEntityTypeBuilder.<WakingDoubleEntity>create(SpawnGroup.MISC, WakingDoubleEntity::new).dimensions(EntityDimensions.changing(0.6F, 1.8F)).trackRangeBlocks(96).trackedUpdateRate(1).disableSaving());

    /** The mask, thrown. Neither he nor it is ever written down with a piece of the world: what was gone from there and is back in the hand would come out of it once more. */
    public static final EntityType<WakingFaceEntity> FACE_ENTITY = entity("waking_face",
        FabricEntityTypeBuilder.<WakingFaceEntity>create(SpawnGroup.MISC, WakingFaceEntity::new).dimensions(EntityDimensions.fixed(0.35F, 0.35F)).trackRangeBlocks(64).trackedUpdateRate(4).disableSaving());

    public static final SoundEvent STITCH = sound("waking.stitch");
    public static final SoundEvent SEAMS = sound("waking.seams");
    public static final SoundEvent ROOSTER = sound("waking.rooster");
    public static final SoundEvent COIN_TOSS = sound("item.waking_coin.toss");
    public static final SoundEvent COIN_FALL = sound("item.waking_coin.fall");
    public static final SoundEvent COIN_EDGE = sound("item.waking_coin.edge");
    public static final SoundEvent COIN_PILLOW = sound("item.waking_coin.pillow");
    public static final SoundEvent LUCID = sound("waking.lucid");
    public static final SoundEvent LUCID_END = sound("waking.lucid_end");
    public static final SoundEvent CHECK = sound("waking.check");
    /** One's own figure has felt somebody behind it; it has seen them; a door that yesterday was not opened by anybody else. */
    public static final SoundEvent WARY = sound("waking.wary");
    public static final SoundEvent SEEN = sound("waking.seen");
    public static final SoundEvent HELD = sound("waking.held");
    /** He was sewn, and comes undone. */
    public static final SoundEvent APART = sound("waking.apart");
    /** The quiet of the halls a home is when it is turned inside out; and what is heard in them now and then, a few halls away. */
    public static final SoundEvent HALL = sound("waking.hall");
    public static final SoundEvent HALL_FAR = sound("waking.hall_far");
    public static final SoundEvent FACE_THROWN = sound("item.waking_face.throw");
    public static final SoundEvent FACE_STANDS = sound("item.waking_face.stand");

    /** A golden stitch that shows where a dream has been noticed; a leaf that falls upwards. */
    public static final net.minecraft.particle.DefaultParticleType STITCH_PARTICLE = particle("waking_stitch"), LEAF_PARTICLE = particle("waking_leaf");

    public static final ItemGroup GROUP = Registry.register(Registries.ITEM_GROUP, Dreamrift.id("waking"), FabricItemGroup.builder()
        .displayName(Text.translatable("itemGroup.dreamrift.waking")).icon(() -> new ItemStack(COIN)).entries((context, entries) -> ALL.forEach(entries::add)).build());

    private WakingThings() {
    }

    private static Item item(String name, Item item) {
        ALL.add(item);
        return Registry.register(Registries.ITEM, Dreamrift.id(name), item);
    }

    private static <T extends Entity> EntityType<T> entity(String name, FabricEntityTypeBuilder<T> type) {
        return Registry.register(Registries.ENTITY_TYPE, Dreamrift.id(name), type.build());
    }

    private static net.minecraft.particle.DefaultParticleType particle(String name) {
        return Registry.register(Registries.PARTICLE_TYPE, Dreamrift.id(name), net.fabricmc.fabric.api.particle.v1.FabricParticleTypes.simple());
    }

    private static SoundEvent sound(String name) {
        return Registry.register(Registries.SOUND_EVENT, Dreamrift.id(name), SoundEvent.of(Dreamrift.id(name)));
    }

    static void init() {
        FabricDefaultAttributeRegistry.register(DOUBLE, WakingDoubleEntity.attributes());
    }
}
