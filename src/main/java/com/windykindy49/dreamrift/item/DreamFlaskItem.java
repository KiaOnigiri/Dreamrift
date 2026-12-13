package com.windykindy49.dreamrift.item;

import com.windykindy49.dreamrift.core.Trials;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/**
 * A flask for a dream. Empty, it is held to the chest of one's own trial and takes the dream as it stands. Full, it is one run of that
 * dream for whoever drinks it: their next sleep leads into it. It has onirite in it, so it goes between the layers of itself.
 */
public class DreamFlaskItem extends Item {
    public DreamFlaskItem(Settings settings) {
        super(settings);
    }

    /** The dream that is in a flask, or null if it is empty. */
    public static UUID trial(ItemStack stack) {
        return stack.hasNbt() && stack.getNbt().containsUuid("Trial") ? stack.getNbt().getUuid("Trial") : null;
    }

    public static boolean proof(ItemStack stack) {
        return stack.hasNbt() && stack.getNbt().getBoolean("Proof");
    }

    public static void fill(ItemStack stack, UUID trial, String author, boolean proof, boolean sandman) {
        stack.getOrCreateNbt().putUuid("Trial", trial);
        stack.getNbt().putString("Author", author);
        stack.getNbt().putBoolean("Proof", proof);
        stack.getNbt().putBoolean("Sandman", sandman);
    }

    @Override
    public boolean hasGlint(ItemStack stack) {
        return trial(stack) != null;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!(user instanceof ServerPlayerEntity player)) {
            return TypedActionResult.success(stack);
        }
        if (!Trials.drink(player, stack)) {
            return TypedActionResult.fail(stack);
        }
        if (player.getAbilities().creativeMode) {
            return TypedActionResult.success(stack, false);
        }
        // the dream is drunk; the vial it was bottled in is left
        ItemStack vial = new ItemStack(ModItems.DREAM_VIAL);
        stack.decrement(1);
        if (stack.isEmpty()) {
            return TypedActionResult.success(vial, false);
        }
        if (!player.getInventory().insertStack(vial)) {
            player.dropItem(vial, false);
        }
        return TypedActionResult.success(stack, false);
    }

    @Override
    public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
        if (trial(stack) == null) {
            tooltip.add(Text.translatable(this.getTranslationKey() + ".hint").formatted(Formatting.GRAY));
            return;
        }
        boolean sandman = stack.getNbt().getBoolean("Sandman");
        tooltip.add((sandman ? Text.translatable(this.getTranslationKey() + ".of_sandman") : Text.translatable(this.getTranslationKey() + ".of", stack.getNbt().getString("Author")))
            .formatted(Formatting.LIGHT_PURPLE));
        tooltip.add(Text.translatable(this.getTranslationKey() + (proof(stack) ? ".proof" : ".full")).formatted(Formatting.GRAY));
    }
}
