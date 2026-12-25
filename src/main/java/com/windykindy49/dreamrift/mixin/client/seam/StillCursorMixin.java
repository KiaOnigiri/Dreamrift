package com.windykindy49.dreamrift.mixin.client.seam;

import com.windykindy49.dreamrift.client.seam.Seam;
import com.windykindy49.dreamrift.waking.client.HeldFrame;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The screens that stand between two worlds are not to be seen while the last picture is held, and so they do not let the arrow of the mouse out over it either. */
@Mixin(MinecraftClient.class)
public abstract class StillCursorMixin {
    @Redirect(method = "setScreen", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Mouse;unlockCursor()V"))
    private void dreamrift$cursorStays(Mouse mouse, Screen screen) {
        if (!HeldFrame.holding() || !Seam.loading(screen)) {
            mouse.unlockCursor();
        }
    }
}
