package com.windykindy49.dreamrift.mixin.bed;

import com.windykindy49.dreamrift.bed.Lost;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Whatever a player throws, or drops as they die, is theirs. */
@Mixin(PlayerEntity.class)
public abstract class DropMixin {
    @Inject(method = "dropItem(Lnet/minecraft/item/ItemStack;ZZ)Lnet/minecraft/entity/ItemEntity;", at = @At("RETURN"))
    private void dreamrift$theirs(ItemStack stack, boolean throwRandomly, boolean retainOwnership, CallbackInfoReturnable<ItemEntity> cir) {
        PlayerEntity self = (PlayerEntity)(Object)this;
        if (cir.getReturnValue() != null && !self.getWorld().isClient()) {
            ((Lost.Whose)cir.getReturnValue()).dreamrift$whose(self.getUuid());
        }
    }
}
