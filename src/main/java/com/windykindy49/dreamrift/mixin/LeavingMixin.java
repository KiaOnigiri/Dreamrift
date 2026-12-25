package com.windykindy49.dreamrift.mixin;

import com.windykindy49.dreamrift.core.Leaving;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Whoever leaves the game is taken leave of by the server, and not by their connection. */
@Mixin(ServerPlayNetworkHandler.class)
public abstract class LeavingMixin {
    @Inject(method = "onDisconnected", at = @At("HEAD"))
    private void dreamrift$leaves(Text reason, CallbackInfo ci) {
        Leaving.left((ServerPlayNetworkHandler)(Object)this);
    }
}
