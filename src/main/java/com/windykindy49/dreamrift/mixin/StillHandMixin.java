package com.windykindy49.dreamrift.mixin;

import com.windykindy49.dreamrift.guard.Still;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Nothing is set down where everything stands still. */
@Mixin(ItemStack.class)
public abstract class StillHandMixin {
    @Inject(method = "useOnBlock", at = @At("HEAD"), cancellable = true)
    private void dreamrift$still(ItemUsageContext context, CallbackInfoReturnable<ActionResult> cir) {
        if (Still.refuses(context)) {
            cir.setReturnValue(ActionResult.FAIL);
        }
    }
}
