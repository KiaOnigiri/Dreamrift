package com.windykindy49.dreamrift.mixin.deep;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.windykindy49.dreamrift.deep.block.BottomBlocks;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.spawner.PhantomSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Where the sleepless one hangs folded on a wall, those who come for the sleepless do not come. */
@Mixin(PhantomSpawner.class)
public abstract class PhantomMixin {
    @ModifyExpressionValue(method = "spawn", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/network/ServerPlayerEntity;isSpectator()Z"))
    private boolean dreamrift$kept(boolean passed, ServerWorld world, boolean monsters, boolean animals, @Local ServerPlayerEntity player) {
        return passed || BottomBlocks.Folded.keeps(world, player.getBlockPos());
    }
}
