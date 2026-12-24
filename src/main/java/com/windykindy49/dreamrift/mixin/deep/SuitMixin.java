package com.windykindy49.dreamrift.mixin.deep;

import com.windykindy49.dreamrift.deep.item.DeepItems;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ArmorItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** What the diving suit does in water, wherever there is any: in the jacket one works as on land, and trousers and boots walk along the bottom. */
@Mixin(EnchantmentHelper.class)
public abstract class SuitMixin {
    @Inject(method = "hasAquaAffinity", at = @At("RETURN"), cancellable = true)
    private static void dreamrift$works(LivingEntity who, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && DeepItems.Suit.has(who, ArmorItem.Type.CHESTPLATE)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getDepthStrider", at = @At("RETURN"), cancellable = true)
    private static void dreamrift$walks(LivingEntity who, CallbackInfoReturnable<Integer> cir) {
        int strides = (DeepItems.Suit.has(who, ArmorItem.Type.LEGGINGS) ? 2 : 0) + (DeepItems.Suit.has(who, ArmorItem.Type.BOOTS) ? 1 : 0);
        if (strides > cir.getReturnValueI()) {
            cir.setReturnValue(strides);
        }
    }
}
