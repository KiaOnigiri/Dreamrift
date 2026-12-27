package com.windykindy49.dreamrift.mixin.client.own;

import net.minecraft.block.BlockState;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.windykindy49.dreamrift.hotel.own.client.OwnClient;

/** A picture on a wall behind a door is lit as it is there, not as it would be at that place of the world one looks from. */
@Mixin(WorldRenderer.class)
public abstract class LightBeyondMixin {
    @Inject(method = "getLightmapCoordinates(Lnet/minecraft/world/BlockRenderView;Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/BlockPos;)I", at = @At("HEAD"), cancellable = true)
    private static void dreamrift$beyond(BlockRenderView world, BlockState state, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        int light = OwnClient.lightBeyond(pos);
        if (light >= 0) {
            cir.setReturnValue(light);
        }
    }
}
