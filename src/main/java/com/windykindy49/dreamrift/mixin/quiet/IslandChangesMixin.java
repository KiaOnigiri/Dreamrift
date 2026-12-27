package com.windykindy49.dreamrift.mixin.quiet;

import com.windykindy49.dreamrift.quiet.Firm;
import com.windykindy49.dreamrift.quiet.Quiet;
import com.windykindy49.dreamrift.quiet.QuietWorld;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.PistonBlock;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** On the island of a watch something has been set down or taken up, or a door has been opened: the way to the bed may be another now. And nothing comes to be there that has no business there. */
@Mixin(ServerWorld.class)
public abstract class IslandChangesMixin {
    @Inject(method = "onBlockChanged", at = @At("HEAD"))
    private void dreamrift$changed(BlockPos pos, BlockState oldBlock, BlockState newBlock, CallbackInfo ci) {
        ServerWorld self = (ServerWorld)(Object)this;
        if (QuietWorld.is(self)) {
            Quiet.changed(self, pos, oldBlock, newBlock);
        }
    }

    @Inject(method = "spawnEntity", at = @At("HEAD"), cancellable = true)
    private void dreamrift$comes(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (QuietWorld.is((ServerWorld)(Object)this) && !Firm.lives(entity)) {
            cir.setReturnValue(false);
        }
    }

    /** (a piston there does not so much as twitch) */
    @Inject(method = "addSyncedBlockEvent", at = @At("HEAD"), cancellable = true)
    private void dreamrift$twitch(BlockPos pos, Block block, int type, int data, CallbackInfo ci) {
        if (block instanceof PistonBlock && QuietWorld.is((ServerWorld)(Object)this)) {
            ci.cancel();
        }
    }
}
