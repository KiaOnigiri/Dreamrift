package com.windykindy49.dreamrift.mixin.deep.client;

import com.windykindy49.dreamrift.deep.Deep;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The water of the deep is clear: no film of it lies before one's eyes. */
@Mixin(InGameOverlayRenderer.class)
public abstract class OverlayMixin {
    @Inject(method = "renderUnderwaterOverlay", at = @At("HEAD"), cancellable = true)
    private static void dreamrift$clear(MinecraftClient client, MatrixStack matrices, CallbackInfo ci) {
        if (Deep.is(client.world)) {
            ci.cancel();
        }
    }
}
