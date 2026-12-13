package com.windykindy49.dreamrift.registry;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.Items;
import net.minecraft.potion.Potion;
import net.minecraft.potion.Potions;
import net.minecraft.recipe.BrewingRecipeRegistry;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** The six potions of the mod. They are brewed from the awkward potion; splash and lingering ones are made as in the ordinary game. */
public final class ModPotions {
    public static final Potion SLEEP = add("sleep", new StatusEffectInstance(ModEffects.DOSE_OF_SLEEP, 1));
    public static final Potion DEEP_SLEEP = add("deep_sleep", new StatusEffectInstance(ModEffects.DOSE_OF_DEEP_SLEEP, 1));
    public static final Potion SLEEPWALKING = add("sleepwalking", new StatusEffectInstance(ModEffects.SLEEPWALKING, 3600));
    public static final Potion LUCIDITY = add("lucidity", new StatusEffectInstance(ModEffects.LUCIDITY, 9600));
    public static final Potion DREAM_SIGHT = add("dream_sight", new StatusEffectInstance(ModEffects.DREAM_SIGHT, 3600));
    public static final Potion QUIET_STEP = add("quiet_step", new StatusEffectInstance(ModEffects.QUIET_STEP, 3600));

    private ModPotions() {
    }

    private static Potion add(String name, StatusEffectInstance effect) {
        return Registry.register(Registries.POTION, Dreamrift.id(name), new Potion(effect));
    }

    public static void init() {
        BrewingRecipeRegistry.registerPotionRecipe(Potions.AWKWARD, ModItems.SLEEPY_SAND, SLEEP);
        BrewingRecipeRegistry.registerPotionRecipe(SLEEP, Items.REDSTONE, DEEP_SLEEP);
        BrewingRecipeRegistry.registerPotionRecipe(SLEEP, Items.FERMENTED_SPIDER_EYE, SLEEPWALKING);
        BrewingRecipeRegistry.registerPotionRecipe(Potions.AWKWARD, ModItems.DREAM, LUCIDITY);
        BrewingRecipeRegistry.registerPotionRecipe(Potions.AWKWARD, ModItems.DREAM_POLLEN, LUCIDITY);
        BrewingRecipeRegistry.registerPotionRecipe(Potions.AWKWARD, Items.AMETHYST_SHARD, DREAM_SIGHT);
        BrewingRecipeRegistry.registerPotionRecipe(Potions.AWKWARD, ModItems.CLOUD_WOOL, QUIET_STEP);
    }
}
