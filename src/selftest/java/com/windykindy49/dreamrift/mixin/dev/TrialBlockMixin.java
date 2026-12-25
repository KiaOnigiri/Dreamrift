package com.windykindy49.dreamrift.mixin.dev;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.windykindy49.dreamrift.DevTrial;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Only in the self-test: the same for a block with a life of its own. */
@Mixin(targets = "net.minecraft.world.chunk.WorldChunk$DirectBlockEntityTickInvoker")
public class TrialBlockMixin {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/entity/BlockEntityTicker;tick(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;Lnet/minecraft/block/entity/BlockEntity;)V"))
    private void dreamrift$trial(BlockEntityTicker<BlockEntity> how, World world, BlockPos pos, BlockState state, BlockEntity it, Operation<Void> original) {
        try {
            original.call(how, world, pos, state, it);
        } catch (RuntimeException | Error e) {
            if (!DevTrial.caught("tick of the block " + state + " in " + world.getRegistryKey().getValue(), e)) {
                throw e;
            }
        }
    }
}
