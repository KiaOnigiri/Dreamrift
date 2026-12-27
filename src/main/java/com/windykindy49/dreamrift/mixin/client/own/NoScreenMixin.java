package com.windykindy49.dreamrift.mixin.client.own;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.windykindy49.dreamrift.client.seam.Seam;
import com.windykindy49.dreamrift.hotel.own.client.Beyond;

/** Through a door of somebody's own one steps from one world into another as from room to room: the screens the game puts between two worlds do not come up, nor the empty picture it draws before them. */
@Mixin(MinecraftClient.class)
public abstract class NoScreenMixin {
    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void dreamrift$noScreen(Screen screen, CallbackInfo ci) {
        if (Beyond.passing() && Seam.loading(screen)) {
            ci.cancel();
        }
    }

    @WrapOperation(method = "reset", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/MinecraftClient;render(Z)V"))
    private void dreamrift$noBlank(MinecraftClient client, boolean tick, Operation<Void> render) {
        if (!Beyond.passing()) {
            render.call(client, tick);
        }
    }
}
