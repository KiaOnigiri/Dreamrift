package com.windykindy49.dreamrift.mixin;

import com.windykindy49.dreamrift.forge.ForgeEffects;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A catch landed with a rod is told to the forge: a rod may have a deed to do, or a property that adds to the catch. */
@Mixin(FishingBobberEntity.class)
public abstract class FishedMixin {
    @Inject(method = "use(Lnet/minecraft/item/ItemStack;)I", at = @At("RETURN"))
    private void dreamrift$fished(ItemStack usedItem, CallbackInfoReturnable<Integer> cir) {
        FishingBobberEntity self = (FishingBobberEntity)(Object)this;
        if (cir.getReturnValue() == 1 && self.getPlayerOwner() instanceof ServerPlayerEntity player) {
            ForgeEffects.fished(player, usedItem, self.getPos());
        }
    }
}
