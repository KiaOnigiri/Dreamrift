package com.windykindy49.dreamrift.mixin.waking;

import com.windykindy49.dreamrift.waking.Lucid;
import com.windykindy49.dreamrift.waking.WakingWorld;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A false morning has no weather of its own; and while a lucid moment lasts nothing in the dream moves but those who dream it. */
@Mixin(ServerWorld.class)
public abstract class StillWorldMixin {
    @Inject(method = "tickWeather", at = @At("HEAD"), cancellable = true)
    private void dreamrift$noWeather(CallbackInfo ci) {
        if (WakingWorld.passing((World)(Object)this)) {
            ci.cancel();
        }
    }

    @Inject(method = "tickEntity", at = @At("HEAD"), cancellable = true)
    private void dreamrift$still(Entity entity, CallbackInfo ci) {
        if (Lucid.holds(entity)) {
            entity.resetPosition();
            ci.cancel();
        }
    }
}
