package com.windykindy49.dreamrift.item;

import com.windykindy49.dreamrift.registry.ModItems;
import java.util.List;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

/** A scrap of a creature's dream. It lies in the dream of every kind of creature, and unlike dreams themselves it comes through into the waking world. */
public class DreamFragmentItem extends Item {
    public DreamFragmentItem(Settings settings) {
        super(settings);
    }

    public static ItemStack of(EntityType<?> type) {
        ItemStack stack = new ItemStack(ModItems.DREAM_FRAGMENT);
        stack.getOrCreateNbt().putString("Mob", Registries.ENTITY_TYPE.getId(type).toString());
        return stack;
    }

    /** The id of the kind of creature whose dream this is a scrap of, or null. */
    public static String mob(ItemStack stack) {
        return stack.hasNbt() && stack.getNbt().contains("Mob") ? stack.getNbt().getString("Mob") : null;
    }

    @Override
    public Text getName(ItemStack stack) {
        String mob = mob(stack);
        if (mob == null) {
            return super.getName(stack);
        }
        EntityType<?> type = Registries.ENTITY_TYPE.get(new Identifier(mob));
        return Text.translatable("item.dreamrift.dream_fragment.of", type.getName());
    }

    @Override
    public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.translatable("item.dreamrift.dream_fragment.hint").formatted(Formatting.GRAY));
    }
}
