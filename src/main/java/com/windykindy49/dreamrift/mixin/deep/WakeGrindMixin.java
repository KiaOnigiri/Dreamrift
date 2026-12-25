package com.windykindy49.dreamrift.mixin.deep;

import com.windykindy49.dreamrift.deep.wakeful.Wake;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.GrindstoneScreenHandler;
import net.minecraft.screen.ScreenHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A woken thing is not ground down to mend another. (Another may be ground down to mend it.) */
@Mixin(GrindstoneScreenHandler.class)
public abstract class WakeGrindMixin {
    @Shadow
    @Final
    private Inventory result;
    @Shadow
    @Final
    Inventory input;

    @Inject(method = "updateResult()V", at = @At("RETURN"))
    private void dreamrift$whole(CallbackInfo ci) {
        if (!this.input.getStack(0).isEmpty() && Wake.awake(this.input.getStack(1)) && !this.result.getStack(0).isEmpty()) {
            this.result.setStack(0, ItemStack.EMPTY);
            ((ScreenHandler)(Object)this).sendContentUpdates();
        }
    }
}
