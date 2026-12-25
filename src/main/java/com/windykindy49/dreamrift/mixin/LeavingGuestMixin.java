package com.windykindy49.dreamrift.mixin;

import com.windykindy49.dreamrift.core.Leaving;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The guests of a game opened to the network are written down and put away when its host goes, without a word to their connections: they too are awake by then. */
@Mixin(PlayerManager.class)
public abstract class LeavingGuestMixin {
    @Inject(method = "remove", at = @At("HEAD"))
    private void dreamrift$leaves(ServerPlayerEntity player, CallbackInfo ci) {
        Leaving.left(player.networkHandler);
    }
}
