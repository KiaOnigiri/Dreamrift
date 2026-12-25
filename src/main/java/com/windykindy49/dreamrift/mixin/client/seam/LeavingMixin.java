package com.windykindy49.dreamrift.mixin.client.seam;

import com.windykindy49.dreamrift.client.seam.Seam;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The last moment in a world one is about to be taken out of: what is before the eyes now stays there until the other is ready. */
@Mixin(ClientPlayNetworkHandler.class)
public abstract class LeavingMixin {
    @Inject(method = "onPlayerRespawn", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/packet/s2c/play/PlayerRespawnS2CPacket;getDimension()Lnet/minecraft/registry/RegistryKey;"))
    private void dreamrift$leaving(PlayerRespawnS2CPacket packet, CallbackInfo ci) {
        Seam.leaving(packet.getDimension());
    }

    @Inject(method = "onPlayerPositionLook", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;getVelocity()Lnet/minecraft/util/math/Vec3d;", ordinal = 0))
    private void dreamrift$moved(PlayerPositionLookS2CPacket packet, CallbackInfo ci) {
        if (packet.getFlags().isEmpty()) {
            Seam.moved(packet.getX(), packet.getY(), packet.getZ());
        }
    }
}
