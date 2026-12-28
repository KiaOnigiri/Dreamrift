package com.windykindy49.dreamrift.mixin.waking;

import com.windykindy49.dreamrift.waking.WakingWorld;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.world.ThreadedAnvilChunkStorage;
import net.minecraft.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Nothing of a false morning is written down: the next one is laid after the home as it will be then. */
@Mixin(ThreadedAnvilChunkStorage.class)
public abstract class ChunksUnwrittenMixin {
    @Shadow
    @Final
    ServerWorld world;

    @Inject(method = "save(Lnet/minecraft/world/chunk/Chunk;)Z", at = @At("HEAD"), cancellable = true)
    private void dreamrift$unwritten(Chunk chunk, CallbackInfoReturnable<Boolean> cir) {
        if (WakingWorld.passing(this.world)) {
            chunk.setNeedsSaving(false);
            cir.setReturnValue(false);
        }
    }
}
