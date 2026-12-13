package com.windykindy49.dreamrift.mixin;

import com.windykindy49.dreamrift.forge.Forge;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** One who treads as a spider does is not slowed by a web. */
@Mixin(Entity.class)
public abstract class CobwebMixin {
    @Inject(method = "slowMovement(Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/Vec3d;)V", at = @At("HEAD"), cancellable = true)
    private void dreamrift$web(BlockState state, Vec3d multiplier, CallbackInfo ci) {
        if (state.isOf(Blocks.COBWEB) && (Object)this instanceof PlayerEntity player && Forge.has(player, "spider_tread")) {
            ci.cancel();
        }
    }
}
