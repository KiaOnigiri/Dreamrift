package com.windykindy49.dreamrift.mixin;

import com.windykindy49.dreamrift.core.DreamLife;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TameableEntity.class)
public abstract class TameMixin {
    @Inject(method = "setOwner", at = @At("TAIL"))
    private void dreamrift$tamed(PlayerEntity player, CallbackInfo ci) {
        if (player instanceof ServerPlayerEntity sp) {
            DreamLife.onTamed(sp, (TameableEntity)(Object)this);
        }
    }
}
