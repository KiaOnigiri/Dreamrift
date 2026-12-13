package com.windykindy49.dreamrift.mixin;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionUtil;
import net.minecraft.recipe.BrewingRecipeRegistry;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The recipes of the potions of dreams are not known from the start: they are found on pages. A brewing stand makes such a potion only
 * while someone who has read its page stands within eight blocks.
 */
@Mixin(BrewingStandBlockEntity.class)
public abstract class BrewingGateMixin {
    @Shadow
    private DefaultedList<ItemStack> inventory;
    @Shadow
    int brewTime;

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private static void dreamrift$gate(World world, BlockPos pos, BlockState state, BrewingStandBlockEntity blockEntity, CallbackInfo ci) {
        if (!(world instanceof ServerWorld sw) || world.getTime() % 5L != 0L) {
            return;
        }
        BrewingGateMixin self = (BrewingGateMixin)(Object)blockEntity;
        ItemStack ingredient = self.inventory.get(3);
        if (ingredient.isEmpty()) {
            return;
        }
        for (int i = 0; i < 3; i++) {
            ItemStack bottle = self.inventory.get(i);
            if (bottle.isEmpty() || !BrewingRecipeRegistry.hasRecipe(bottle, ingredient)) {
                continue;
            }
            Identifier out = Registries.POTION.getId(PotionUtil.getPotion(BrewingRecipeRegistry.craft(ingredient, bottle)));
            Identifier in = Registries.POTION.getId(PotionUtil.getPotion(bottle));
            if (!out.getNamespace().equals("dreamrift") || out.equals(in)) {
                continue;
            }
            String key = "potion." + out.getPath();
            boolean known = false;
            for (ServerPlayerEntity player : sw.getPlayers(p -> p.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0)) {
                Dreamer d = DreamerState.peek(sw.getServer(), player.getUuid());
                if (player.isCreative() || d != null && d.known.contains(key)) {
                    known = true;
                    break;
                }
            }
            if (!known) {
                self.brewTime = 0;
                ci.cancel();
                return;
            }
        }
    }
}
