package com.windykindy49.dreamrift.mixin.client.own;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.windykindy49.dreamrift.hotel.own.client.Beyond;

/** Whoever goes through a door of somebody's own goes on in the other world with the step, the look and the things in hand they had in this one. */
@Mixin(ClientPlayNetworkHandler.class)
public abstract class StepMixin {
    @Inject(method = "onPlayerRespawn", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/packet/s2c/play/PlayerRespawnS2CPacket;getDimension()Lnet/minecraft/registry/RegistryKey;"))
    private void dreamrift$leaving(PlayerRespawnS2CPacket packet, CallbackInfo ci) {
        Beyond.leaving(MinecraftClient.getInstance().player);
    }

    @Inject(method = "onPlayerRespawn", at = @At("RETURN"))
    private void dreamrift$landed(PlayerRespawnS2CPacket packet, CallbackInfo ci) {
        Beyond.landed(MinecraftClient.getInstance().player);
    }

    @Inject(method = "onPlayerPositionLook", at = @At("RETURN"))
    private void dreamrift$placed(PlayerPositionLookS2CPacket packet, CallbackInfo ci) {
        Beyond.placed(MinecraftClient.getInstance().player);
    }
}
