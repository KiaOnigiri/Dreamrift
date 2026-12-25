package com.windykindy49.dreamrift.mixin.dev;

import com.windykindy49.dreamrift.DevSelfTest;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Only in the self-test: whatever the server says to a player is counted, so that a sitting can tell at its end what was said in the chat and what over the hotbar. */
@Mixin(ServerPlayerEntity.class)
public class SaidMixin {
    @Inject(method = "sendMessageToClient", at = @At("HEAD"))
    private void dreamrift$said(Text message, boolean overlay, CallbackInfo ci) {
        DevSelfTest.said(message, overlay);
    }
}
