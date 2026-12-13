package com.windykindy49.dreamrift.mixin.client;

import com.windykindy49.dreamrift.client.ClientDream;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class OutlineColorMixin {
    @Inject(method = "getTeamColorValue", at = @At("HEAD"), cancellable = true)
    private void dreamrift$color(CallbackInfoReturnable<Integer> cir) {
        Entity self = (Entity)(Object)this;
        if (self.getWorld().isClient()) {
            Integer color = ClientDream.outlined(self.getId());
            if (color != null) {
                cir.setReturnValue(color);
            }
        }
    }
}
