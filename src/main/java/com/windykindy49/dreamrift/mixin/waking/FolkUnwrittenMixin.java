package com.windykindy49.dreamrift.mixin.waking;

import com.windykindy49.dreamrift.waking.WakingWorld;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.storage.ChunkDataList;
import net.minecraft.world.storage.EntityChunkDataAccess;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Nor is anybody who walked about in it. */
@Mixin(EntityChunkDataAccess.class)
public abstract class FolkUnwrittenMixin {
    @Shadow
    @Final
    private ServerWorld world;

    @Inject(method = "writeChunkData(Lnet/minecraft/world/storage/ChunkDataList;)V", at = @At("HEAD"), cancellable = true)
    private void dreamrift$unwritten(ChunkDataList<Entity> dataList, CallbackInfo ci) {
        if (WakingWorld.passing(this.world)) {
            ci.cancel();
        }
    }
}
