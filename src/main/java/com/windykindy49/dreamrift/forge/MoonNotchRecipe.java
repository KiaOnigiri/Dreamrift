package com.windykindy49.dreamrift.forge;

import com.windykindy49.dreamrift.item.DreamVialItem;
import com.windykindy49.dreamrift.registry.ModItems;
import net.minecraft.inventory.RecipeInputInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialCraftingRecipe;
import net.minecraft.recipe.SpecialRecipeSerializer;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.world.World;

/** The moon notch: moon glass, the essence of a dream, and sixteen dreams out of a vial. The vial stays, the dreams go into the notch. */
public class MoonNotchRecipe extends SpecialCraftingRecipe {
    public static final RecipeSerializer<MoonNotchRecipe> SERIALIZER = new SpecialRecipeSerializer<>(MoonNotchRecipe::new);
    public static final int DREAMS = 16;

    public MoonNotchRecipe(Identifier id, CraftingRecipeCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(RecipeInputInventory inventory, World world) {
        int glass = 0, essence = 0, vial = 0;
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack stack = inventory.getStack(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.isOf(ModItems.MOON_GLASS)) {
                glass++;
            } else if (stack.isOf(ModItems.DREAM_ESSENCE)) {
                essence++;
            } else if (stack.getItem() instanceof DreamVialItem && DreamVialItem.dreams(stack) >= DREAMS) {
                vial++;
            } else {
                return false;
            }
        }
        return glass == 1 && essence == 1 && vial == 1;
    }

    @Override
    public ItemStack craft(RecipeInputInventory inventory, DynamicRegistryManager registryManager) {
        return new ItemStack(ModItems.MOON_NOTCH);
    }

    @Override
    public DefaultedList<ItemStack> getRemainder(RecipeInputInventory inventory) {
        DefaultedList<ItemStack> left = DefaultedList.ofSize(inventory.size(), ItemStack.EMPTY);
        for (int i = 0; i < left.size(); i++) {
            ItemStack stack = inventory.getStack(i);
            if (stack.getItem() instanceof DreamVialItem) {
                ItemStack vial = stack.copy();
                DreamVialItem.setDreams(vial, DreamVialItem.dreams(vial) - DREAMS);
                left.set(i, vial);
            }
        }
        return left;
    }

    @Override
    public boolean fits(int width, int height) {
        return width * height >= 3;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER;
    }
}
