package com.windykindy49.dreamrift.registry;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;

public final class ModTags {
    /** Goes with its owner into the dream and back. */
    public static final TagKey<Item> CROSSES_LAYERS = TagKey.of(RegistryKeys.ITEM, Dreamrift.id("crosses_layers"));
    /** Found in dreams and carried out on waking. */
    public static final TagKey<Item> PASSES_TO_WAKING = TagKey.of(RegistryKeys.ITEM, Dreamrift.id("passes_to_waking"));
    /** Anything a recipe accepts as dreams: dreams themselves and the pollen of dream moths. */
    public static final TagKey<Item> DREAMS = TagKey.of(RegistryKeys.ITEM, Dreamrift.id("dreams"));

    /** Made in dreams for dreams: a twin chest will not carry these into the waking world. */
    public static final TagKey<Item> STAYS_IN_DREAMS = TagKey.of(RegistryKeys.ITEM, Dreamrift.id("stays_in_dreams"));
    /** The only blocks that can be set down by hand on the common plane. */
    public static final TagKey<net.minecraft.block.Block> PLANE_PLACEABLE = TagKey.of(RegistryKeys.BLOCK, Dreamrift.id("plane_placeable"));

    /** What is left of a boss. A nail for the moon is made after its likeness, and it stays with its owner. */
    public static final TagKey<Item> TROPHIES = TagKey.of(RegistryKeys.ITEM, Dreamrift.id("trophies"));

    private ModTags() {
    }
}
