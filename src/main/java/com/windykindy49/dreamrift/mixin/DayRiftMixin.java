package com.windykindy49.dreamrift.mixin;

import com.mojang.datafixers.util.Either;
import com.windykindy49.dreamrift.core.Compat;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.registry.ModEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Unit;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The day rift of the Sanguine of Windy Origins. A Sanguine rests by day; in a bed with a headboard that rest is a sleep with a dream
 * in it. This looks at the bed before Windy Origins does and stops nothing: the rest itself is still given by the mod it belongs to.
 */
@Mixin(value = ServerPlayerEntity.class, priority = 900)
public abstract class DayRiftMixin {
    @Inject(method = "trySleep", at = @At("HEAD"))
    private void dreamrift$dayRift(BlockPos pos, CallbackInfoReturnable<Either<PlayerEntity.SleepFailureReason, Unit>> cir) {
        ServerPlayerEntity player = (ServerPlayerEntity)(Object)this;
        if (Compat.origin(player, Compat.SANGUINE) && player.getWorld().isDay() && player.getPos().squaredDistanceTo(pos.toCenterPos()) < 16.0
            && !SleepManager.isAsleep(player) && !player.hasStatusEffect(ModEffects.WEARINESS) && SleepManager.headboardNear(player.getWorld(), pos)) {
            SleepManager.fallAsleep(player, true);
        }
    }
}
