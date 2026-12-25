package com.windykindy49.dreamrift.mixin.deep;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.windykindy49.dreamrift.deep.wakeful.Ways;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Some helmets have met so many eyes that they know how to look past them. */
@Mixin(EndermanEntity.class)
public abstract class WakeStareMixin {
    @ModifyReturnValue(method = "isPlayerStaring(Lnet/minecraft/entity/player/PlayerEntity;)Z", at = @At("RETURN"))
    private boolean dreamrift$stares(boolean stares, PlayerEntity player) {
        return stares && Ways.stared(player, (EndermanEntity)(Object)this);
    }
}
