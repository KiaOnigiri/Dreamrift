package com.windykindy49.dreamrift.mixin.waking;

import com.windykindy49.dreamrift.waking.WakingWorld;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** In the world of false mornings it is morning, whatever the time is in the others: so whoever lives there gets up and goes about the day. */
@Mixin(World.class)
public abstract class MorningTimeMixin implements WorldAccess {
    @Shadow
    public abstract boolean isClient();

    @Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
    private void dreamrift$morning(CallbackInfoReturnable<Long> cir) {
        if (!this.isClient() && WakingWorld.passing((World)(Object)this)) {
            cir.setReturnValue(WakingWorld.hour((World)(Object)this));
        }
    }

    @Override
    public long getLunarTime() {
        return !this.isClient() && WakingWorld.passing((World)(Object)this) ? WakingWorld.hour((World)(Object)this) : this.getLevelProperties().getTimeOfDay();
    }
}
