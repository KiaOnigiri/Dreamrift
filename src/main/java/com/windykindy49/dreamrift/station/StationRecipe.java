package com.windykindy49.dreamrift.station;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.windykindy49.dreamrift.Dreamrift;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.ShapedRecipe;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import net.minecraft.world.World;

/** A recipe of one of the stations: up to three kinds of things, each in its own slot and in its own number, a result and the time it takes. */
public class StationRecipe implements Recipe<Inventory> {
    public static final RecipeType<StationRecipe> TYPE = Registry.register(Registries.RECIPE_TYPE, Dreamrift.id("station"), new RecipeType<StationRecipe>() {
        @Override
        public String toString() {
            return "dreamrift:station";
        }
    });
    public static final RecipeSerializer<StationRecipe> SERIALIZER = Registry.register(Registries.RECIPE_SERIALIZER, Dreamrift.id("station"), new Serializer());

    public record Part(Ingredient ingredient, int count) {
    }

    private final Identifier id;
    public final String station;
    public final List<Part> parts;
    public final ItemStack result;
    public final int time;

    public StationRecipe(Identifier id, String station, List<Part> parts, ItemStack result, int time) {
        this.id = id;
        this.station = station;
        this.parts = parts;
        this.result = result;
        this.time = time;
    }

    public static void init() {
    }

    /** Which input slot answers each part, or null when the things on the station are not this recipe. Slots beyond the parts must be empty. */
    public int[] assign(Inventory inv) {
        int[] slot = new int[this.parts.size()];
        boolean[] used = new boolean[StationBlockEntity.INPUTS];
        for (int i = 0; i < slot.length; i++) {
            slot[i] = -1;
            Part part = this.parts.get(i);
            for (int s = 0; s < StationBlockEntity.INPUTS; s++) {
                ItemStack stack = inv.getStack(s);
                if (!used[s] && part.ingredient().test(stack) && stack.getCount() >= part.count()) {
                    slot[i] = s;
                    used[s] = true;
                    break;
                }
            }
            if (slot[i] < 0) {
                return null;
            }
        }
        for (int s = 0; s < StationBlockEntity.INPUTS; s++) {
            if (!used[s] && !inv.getStack(s).isEmpty()) {
                return null;
            }
        }
        return slot;
    }

    @Override
    public boolean matches(Inventory inv, World world) {
        return this.assign(inv) != null;
    }

    @Override
    public ItemStack craft(Inventory inv, DynamicRegistryManager registries) {
        return this.result.copy();
    }

    @Override
    public boolean fits(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getOutput(DynamicRegistryManager registries) {
        return this.result;
    }

    @Override
    public Identifier getId() {
        return this.id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public RecipeType<?> getType() {
        return TYPE;
    }

    @Override
    public boolean isIgnoredInRecipeBook() {
        return true;
    }

    private static final class Serializer implements RecipeSerializer<StationRecipe> {
        @Override
        public StationRecipe read(Identifier id, JsonObject json) {
            List<Part> parts = new ArrayList<>();
            JsonArray arr = JsonHelper.getArray(json, "parts");
            for (JsonElement e : arr) {
                JsonObject o = e.getAsJsonObject();
                parts.add(new Part(Ingredient.fromJson(o.get("ingredient")), JsonHelper.getInt(o, "count", 1)));
            }
            return new StationRecipe(id, JsonHelper.getString(json, "station"), parts, ShapedRecipe.outputFromJson(JsonHelper.getObject(json, "result")), JsonHelper.getInt(json, "time", 100));
        }

        @Override
        public StationRecipe read(Identifier id, PacketByteBuf buf) {
            String station = buf.readString();
            int n = buf.readVarInt();
            List<Part> parts = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                Ingredient ing = Ingredient.fromPacket(buf);
                parts.add(new Part(ing, buf.readVarInt()));
            }
            return new StationRecipe(id, station, parts, buf.readItemStack(), buf.readVarInt());
        }

        @Override
        public void write(PacketByteBuf buf, StationRecipe recipe) {
            buf.writeString(recipe.station);
            buf.writeVarInt(recipe.parts.size());
            for (Part p : recipe.parts) {
                p.ingredient().write(buf);
                buf.writeVarInt(p.count());
            }
            buf.writeItemStack(recipe.result);
            buf.writeVarInt(recipe.time);
        }
    }
}
