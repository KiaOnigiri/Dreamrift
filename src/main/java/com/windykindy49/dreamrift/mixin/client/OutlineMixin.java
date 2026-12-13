package com.windykindy49.dreamrift.mixin.client;

import com.windykindy49.dreamrift.client.ClientDream;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** What this player was told to see through walls is drawn with an outline, for them alone. */
@Mixin(MinecraftClient.class)
public abstract class OutlineMixin {
    @Inject(method = "hasOutline", at = @At("HEAD"), cancellable = true)
    private void dreamrift$outline(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (ClientDream.outlined(entity.getId()) != null) {
            cir.setReturnValue(true);
        }
    }
}
