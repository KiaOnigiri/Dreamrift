package com.windykindy49.dreamrift.mixin.waking;

import com.windykindy49.dreamrift.waking.WakingWorld;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.Stat;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** What one does in a false morning one has not done: it is counted nowhere. Nor does one go from it into any other world. */
@Mixin(ServerPlayerEntity.class)
public abstract class DreamtDeedsMixin {
    private boolean dreamrift$dreamt() {
        return WakingWorld.passing(((Entity)(Object)this).getWorld());
    }

    @Inject(method = "increaseStat", at = @At("HEAD"), cancellable = true)
    private void dreamrift$notCounted(Stat<?> stat, int amount, CallbackInfo ci) {
        if (this.dreamrift$dreamt()) {
            ci.cancel();
        }
    }

    @Inject(method = "resetStat", at = @At("HEAD"), cancellable = true)
    private void dreamrift$notForgotten(Stat<?> stat, CallbackInfo ci) {
        if (this.dreamrift$dreamt()) {
            ci.cancel();
        }
    }

    @Inject(method = "moveToWorld", at = @At("HEAD"), cancellable = true)
    private void dreamrift$nowhere(ServerWorld destination, CallbackInfoReturnable<Entity> cir) {
        if (this.dreamrift$dreamt()) {
            cir.setReturnValue(null);
        }
    }
}
