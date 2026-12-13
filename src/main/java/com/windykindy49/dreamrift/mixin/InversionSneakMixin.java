package com.windykindy49.dreamrift.mixin;

import com.windykindy49.dreamrift.core.Inner;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * One who sneaks is held back from an edge by what is under their feet. Where weight runs the other way there is nothing under one's
 * feet at all, and that care would hold one to the spot: so there it is let go, and sneaking does not keep one from an edge.
 */
@Mixin(PlayerEntity.class)
public abstract class InversionSneakMixin {
    @Inject(method = "adjustMovementForSneaking(Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/entity/MovementType;)Lnet/minecraft/util/math/Vec3d;", at = @At("HEAD"), cancellable = true)
    private void dreamrift$noLedgeOverhead(Vec3d movement, MovementType type, CallbackInfoReturnable<Vec3d> cir) {
        if (Inner.inverted((PlayerEntity)(Object)this)) {
            cir.setReturnValue(movement);
        }
    }
}
