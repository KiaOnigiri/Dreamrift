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

/** The essence of a dream: dreams thickened in the still around the scrap of some creature's dream. It keeps what was particular to that dream. */
public class DreamEssenceItem extends Item {
    public DreamEssenceItem(Settings settings) {
        super(settings);
    }

    public static ItemStack of(String mob) {
        ItemStack stack = new ItemStack(ModItems.DREAM_ESSENCE);
        if (mob != null) {
            stack.getOrCreateNbt().putString("Mob", mob);
        }
        return stack;
    }

    public static ItemStack of(EntityType<?> type) {
        return of(Registries.ENTITY_TYPE.getId(type).toString());
    }

    public static String mob(ItemStack stack) {
        return stack.hasNbt() && stack.getNbt().contains("Mob") ? stack.getNbt().getString("Mob") : null;
    }

    @Override
    public Text getName(ItemStack stack) {
        String mob = mob(stack);
        if (mob == null) {
            return super.getName(stack);
        }
        return Text.translatable("item.dreamrift.dream_essence.of", Registries.ENTITY_TYPE.get(new Identifier(mob)).getName());
    }

    @Override
    public boolean hasGlint(ItemStack stack) {
        return false;
    }

    @Override
    public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.translatable("item.dreamrift.dream_essence.hint").formatted(Formatting.GRAY));
    }
}
