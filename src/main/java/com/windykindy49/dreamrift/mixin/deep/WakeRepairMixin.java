package com.windykindy49.dreamrift.mixin.deep;

import com.windykindy49.dreamrift.deep.wakeful.Wake;
import net.minecraft.inventory.RecipeInputInventory;
import net.minecraft.recipe.RepairItemRecipe;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A woken thing is not taken apart to mend another. */
@Mixin(RepairItemRecipe.class)
public abstract class WakeRepairMixin {
    @Inject(method = "matches(Lnet/minecraft/inventory/RecipeInputInventory;Lnet/minecraft/world/World;)Z", at = @At("HEAD"), cancellable = true)
    private void dreamrift$whole(RecipeInputInventory in, World world, CallbackInfoReturnable<Boolean> cir) {
        for (int i = 0; i < in.size(); i++) {
            if (Wake.awake(in.getStack(i))) {
                cir.setReturnValue(false);
                return;
            }
        }
    }
}
