package com.windykindy49.dreamrift.mixin.hotel;

import com.windykindy49.dreamrift.hotel.Hotel;
import net.minecraft.block.BlockState;
import net.minecraft.block.FallingBlock;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The last floor of the house is made of what the home of a guest is made of. If that is sand, or gravel, it stays where it is: there is nothing under it but the dark. */
@Mixin(FallingBlock.class)
public abstract class HotelHangsMixin {
    @Inject(method = "scheduledTick", at = @At("HEAD"), cancellable = true)
    private void dreamrift$hangs(BlockState state, ServerWorld world, BlockPos pos, Random random, CallbackInfo ci) {
        if (Hotel.is(world)) {
            ci.cancel();
        }
    }
}
