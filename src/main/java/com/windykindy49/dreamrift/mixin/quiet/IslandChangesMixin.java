package com.windykindy49.dreamrift.mixin.quiet;

import com.windykindy49.dreamrift.quiet.Quiet;
import com.windykindy49.dreamrift.quiet.QuietWorld;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** On the island of a watch something is built or broken: the way to the bed may be another now. */
@Mixin(ServerWorld.class)
public abstract class IslandChangesMixin {
    @Inject(method = "onBlockChanged", at = @At("HEAD"))
    private void dreamrift$changed(BlockPos pos, BlockState oldBlock, BlockState newBlock, CallbackInfo ci) {
        ServerWorld self = (ServerWorld)(Object)this;
        if (QuietWorld.is(self)) {
            Quiet.changed(self, pos, newBlock);
        }
    }
}
