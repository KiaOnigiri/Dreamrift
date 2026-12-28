package com.windykindy49.dreamrift.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.windykindy49.dreamrift.core.Burning;
import net.minecraft.block.BlockState;
import net.minecraft.block.FireBlock;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Where one is only a guest, fire leaves the things of the mod alone: it neither eats them nor catches on them nor lives by them. */
@Mixin(FireBlock.class)
public abstract class FireMixin {
    @WrapOperation(method = "trySpreadingFire", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/FireBlock;getSpreadChance(Lnet/minecraft/block/BlockState;)I"), require = 0)
    private int dreamrift$eats(FireBlock self, BlockState state, Operation<Integer> op, @Local(argsOnly = true) World world) {
        return Burning.spared(world, state) ? 0 : op.call(self, state);
    }

    @WrapOperation(method = "getBurnChance(Lnet/minecraft/world/WorldView;Lnet/minecraft/util/math/BlockPos;)I", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/FireBlock;getBurnChance(Lnet/minecraft/block/BlockState;)I"), require = 0)
    private int dreamrift$catches(FireBlock self, BlockState state, Operation<Integer> op, @Local(argsOnly = true) WorldView world) {
        return Burning.spared(world, state) ? 0 : op.call(self, state);
    }

    @WrapOperation(method = "areBlocksAroundFlammable", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/FireBlock;isFlammable(Lnet/minecraft/block/BlockState;)Z"), require = 0)
    private boolean dreamrift$lives(FireBlock self, BlockState state, Operation<Boolean> op, @Local(argsOnly = true) BlockView world) {
        return !Burning.spared(world, state) && op.call(self, state);
    }
}
