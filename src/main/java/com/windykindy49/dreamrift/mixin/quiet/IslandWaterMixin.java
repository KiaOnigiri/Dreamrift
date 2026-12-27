package com.windykindy49.dreamrift.mixin.quiet;

import com.windykindy49.dreamrift.quiet.QuietWorld;
import net.minecraft.block.BlockState;
import net.minecraft.fluid.FlowableFluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Water does not run off the rim of an island into nothing: it stands there as in a drop. */
@Mixin(FlowableFluid.class)
public abstract class IslandWaterMixin {
    @Inject(method = "flow", at = @At("HEAD"), cancellable = true)
    private void dreamrift$stays(WorldAccess world, BlockPos pos, BlockState state, Direction direction, FluidState fluidState, CallbackInfo ci) {
        if (world instanceof World w && !w.isClient() && QuietWorld.is(w) && !QuietWorld.holds(pos)) {
            ci.cancel();
        }
    }
}
