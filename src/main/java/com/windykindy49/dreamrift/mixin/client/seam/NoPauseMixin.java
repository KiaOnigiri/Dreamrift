package com.windykindy49.dreamrift.mixin.client.seam;

import com.windykindy49.dreamrift.client.seam.Seam;
import net.minecraft.client.gui.screen.ProgressScreen;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The screen the game puts up for a moment between two worlds pauses a game that is played alone; and a server that is paused stops to save every world it
 * has, while one waits for it behind closed lids. Between the worlds of the mod the game goes on.
 */
@Mixin(Screen.class)
public abstract class NoPauseMixin {
    @Inject(method = "shouldPause", at = @At("HEAD"), cancellable = true)
    private void dreamrift$goesOn(CallbackInfoReturnable<Boolean> cir) {
        if ((Object)this instanceof ProgressScreen && Seam.crossing()) {
            cir.setReturnValue(false);
        }
    }
}
