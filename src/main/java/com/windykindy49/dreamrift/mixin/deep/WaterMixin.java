package com.windykindy49.dreamrift.mixin.deep;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.windykindy49.dreamrift.deep.Deep;
import net.minecraft.block.BlockState;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The water of the deep has no blocks: whoever asks what flows at a spot of open water there is told that water stands there, and swims, floats and drifts in it as
 * in any other. And where something is taken away, water or air closes over the place, by what is about it.
 */
@Mixin(World.class)
public abstract class WaterMixin {
    @Inject(method = "getFluidState", at = @At("HEAD"), cancellable = true)
    private void dreamrift$deepWater(BlockPos pos, CallbackInfoReturnable<FluidState> cir) {
        World self = (World)(Object)this;
        if (Deep.is(self)) {
            cir.setReturnValue(Deep.wet(self, pos) ? Fluids.WATER.getStill(false) : Fluids.EMPTY.getDefaultState());
        }
    }

    @ModifyExpressionValue(method = {"removeBlock", "breakBlock(Lnet/minecraft/util/math/BlockPos;ZLnet/minecraft/entity/Entity;I)Z"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/fluid/FluidState;getBlockState()Lnet/minecraft/block/BlockState;"))
    private BlockState dreamrift$whatIsLeft(BlockState left, BlockPos pos) {
        World self = (World)(Object)this;
        return Deep.is(self) ? Deep.left(self, pos) : left;
    }
}
