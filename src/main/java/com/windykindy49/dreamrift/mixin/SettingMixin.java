package com.windykindy49.dreamrift.mixin;

import com.windykindy49.dreamrift.core.Onirite;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.SmithingScreenHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A thing lifted off the smithing table in an oniric setting takes whoever lifted it for its owner. */
@Mixin(SmithingScreenHandler.class)
public abstract class SettingMixin {
    @Inject(method = "onTakeOutput(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/item/ItemStack;)V", at = @At("HEAD"))
    private void dreamrift$claim(PlayerEntity player, ItemStack stack, CallbackInfo ci) {
        Onirite.claim(player, stack);
    }
}
