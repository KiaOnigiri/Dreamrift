package com.windykindy49.dreamrift.mixin.hotel;

import com.windykindy49.dreamrift.hotel.waking.Livery;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** To whoever wears the whole livery of the house doors open without a sound. */
@Mixin(DoorBlock.class)
public abstract class HotelHushMixin {
    @Inject(method = "playOpenCloseSound", at = @At("HEAD"), cancellable = true)
    private void dreamrift$hush(Entity entity, World world, BlockPos pos, boolean open, CallbackInfo ci) {
        if (entity instanceof LivingEntity l && Livery.whole(l)) {
            ci.cancel();
        }
    }
}
