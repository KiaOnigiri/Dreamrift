package com.windykindy49.dreamrift.mixin.waking;

import com.windykindy49.dreamrift.waking.WakingWorld;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Each false morning tells its dreamer the time by itself. */
@Mixin(MinecraftServer.class)
public abstract class OwnTimeMixin {
    @Inject(method = "sendTimeUpdatePackets(Lnet/minecraft/server/world/ServerWorld;)V", at = @At("HEAD"), cancellable = true)
    private void dreamrift$ownTime(ServerWorld world, CallbackInfo ci) {
        if (WakingWorld.passing(world)) {
            ci.cancel();
        }
    }
}
