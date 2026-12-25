package com.windykindy49.dreamrift.mixin.deep;

import com.windykindy49.dreamrift.deep.wakeful.Shots;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.util.hit.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** An arrow that has hit nobody tells the bow it came from. */
@Mixin(PersistentProjectileEntity.class)
public abstract class WakeArrowMixin {
    @Inject(method = "onBlockHit(Lnet/minecraft/util/hit/BlockHitResult;)V", at = @At("TAIL"))
    private void dreamrift$missed(BlockHitResult hit, CallbackInfo ci) {
        PersistentProjectileEntity self = (PersistentProjectileEntity)(Object)this;
        if (!self.getWorld().isClient()) {
            Shots.missed(self);
        }
    }
}
