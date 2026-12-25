package com.windykindy49.dreamrift.mixin.dev;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.windykindy49.dreamrift.DevTrial;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Only in the self-test: the same for ticks that a block has asked for, and for those that come by chance. */
@Mixin(ServerWorld.class)
public class TrialWorldMixin {
    @WrapOperation(method = "tickBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockState;scheduledTick(Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/random/Random;)V"))
    private void dreamrift$asked(BlockState state, ServerWorld world, BlockPos pos, Random random, Operation<Void> original) {
        try {
            original.call(state, world, pos, random);
        } catch (RuntimeException | Error e) {
            if (!DevTrial.caught("asked tick of " + state + " in " + world.getRegistryKey().getValue(), e)) {
                throw e;
            }
        }
    }

    @WrapOperation(method = "tickChunk", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockState;randomTick(Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/random/Random;)V"))
    private void dreamrift$chance(BlockState state, ServerWorld world, BlockPos pos, Random random, Operation<Void> original) {
        try {
            original.call(state, world, pos, random);
        } catch (RuntimeException | Error e) {
            if (!DevTrial.caught("chance tick of " + state + " in " + world.getRegistryKey().getValue(), e)) {
                throw e;
            }
        }
    }
}
