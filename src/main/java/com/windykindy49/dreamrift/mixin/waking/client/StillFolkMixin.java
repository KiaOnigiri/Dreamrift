package com.windykindy49.dreamrift.mixin.waking.client;

import com.windykindy49.dreamrift.waking.client.LucidView;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** While a dream stands still those in it take no step on the screen either. */
@Mixin(ClientWorld.class)
public abstract class StillFolkMixin {
    @Inject(method = "tickEntity", at = @At("HEAD"), cancellable = true)
    private void dreamrift$still(Entity entity, CallbackInfo ci) {
        if (LucidView.holds(entity)) {
            entity.resetPosition();
            ci.cancel();
        }
    }
}
