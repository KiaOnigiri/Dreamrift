package com.windykindy49.dreamrift.item;

import com.google.gson.JsonObject;
import com.windykindy49.dreamrift.registry.ModTags;
import net.minecraft.inventory.RecipeInputInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.ShapedRecipe;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;

/** A shaped recipe that asks for a trophy and gives it back: what is made is made after its likeness, not out of it. */
public class KeepsTrophyRecipe extends ShapedRecipe {
    public static final RecipeSerializer<KeepsTrophyRecipe> SERIALIZER = new RecipeSerializer<>() {
        @Override
        public KeepsTrophyRecipe read(Identifier id, JsonObject json) {
            return new KeepsTrophyRecipe(RecipeSerializer.SHAPED.read(id, json));
        }

        @Override
        public KeepsTrophyRecipe read(Identifier id, PacketByteBuf buf) {
            return new KeepsTrophyRecipe(RecipeSerializer.SHAPED.read(id, buf));
        }

        @Override
        public void write(PacketByteBuf buf, KeepsTrophyRecipe recipe) {
            RecipeSerializer.SHAPED.write(buf, recipe);
        }
    };

    private KeepsTrophyRecipe(ShapedRecipe r) {
        super(r.getId(), r.getGroup(), r.getCategory(), r.getWidth(), r.getHeight(), r.getIngredients(), r.getOutput(DynamicRegistryManager.EMPTY), r.showNotification());
    }

    @Override
    public DefaultedList<ItemStack> getRemainder(RecipeInputInventory inventory) {
        DefaultedList<ItemStack> left = super.getRemainder(inventory);
        for (int i = 0; i < left.size(); i++) {
            ItemStack stack = inventory.getStack(i);
            if (stack.isIn(ModTags.TROPHIES)) {
                left.set(i, stack.copyWithCount(1));
            }
        }
        return left;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER;
    }
}
