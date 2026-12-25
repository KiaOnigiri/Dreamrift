package com.windykindy49.dreamrift.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.windykindy49.dreamrift.core.SleepManager;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerChunkManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Whoever goes from their bed into a dream is seen lying there to the last: that they got up on the way is told to their own game alone. */
@Mixin(ServerPlayerEntity.class)
public abstract class SlipOffMixin {
    @WrapOperation(method = "wakeUp", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/world/ServerChunkManager;sendToNearbyPlayers(Lnet/minecraft/entity/Entity;Lnet/minecraft/network/packet/Packet;)V"))
    private void dreamrift$unseen(ServerChunkManager chunks, Entity who, Packet<?> what, Operation<Void> tell) {
        if (SleepManager.slippingOff == who) {
            ((ServerPlayerEntity)(Object)this).networkHandler.sendPacket(what);
        } else {
            tell.call(chunks, who, what);
        }
    }
}
