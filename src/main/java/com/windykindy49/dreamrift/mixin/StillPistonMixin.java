package com.windykindy49.dreamrift.mixin;

import com.windykindy49.dreamrift.guard.Still;
import net.minecraft.block.BlockState;
import net.minecraft.block.PistonBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Nothing is pushed or pulled where everything stands still. */
@Mixin(PistonBlock.class)
public abstract class StillPistonMixin {
    @Inject(method = "isMovable", at = @At("HEAD"), cancellable = true)
    private static void dreamrift$still(BlockState state, World world, BlockPos pos, Direction direction, boolean canBreak, Direction pistonDir, CallbackInfoReturnable<Boolean> cir) {
        if (!state.isAir() && Still.is(world, pos)) {
            cir.setReturnValue(false);
        }
    }
}
