package com.windykindy49.dreamrift.mixin.bed;

import com.windykindy49.dreamrift.bed.item.Small;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Whoever has drunk of the vial marked «Small» is half a block high, and sees the world from there. */
@Mixin(PlayerEntity.class)
public abstract class SmallMixin {
    @Unique
    private boolean dreamrift$small;

    @Inject(method = "getDimensions", at = @At("RETURN"), cancellable = true)
    private void dreamrift$smaller(EntityPose pose, CallbackInfoReturnable<EntityDimensions> cir) {
        if (Small.is((PlayerEntity)(Object)this)) {
            cir.setReturnValue(cir.getReturnValue().scaled(Small.SIZE));
        }
    }

    @Inject(method = "getActiveEyeHeight", at = @At("RETURN"), cancellable = true)
    private void dreamrift$lower(EntityPose pose, EntityDimensions dimensions, CallbackInfoReturnable<Float> cir) {
        if (Small.is((PlayerEntity)(Object)this)) {
            cir.setReturnValue(cir.getReturnValue() * Small.SIZE);
        }
    }

    /** (The word of it comes to the other side of the game a little later than one drinks: so it is asked after again and again.) */
    @Inject(method = "tick", at = @At("HEAD"))
    private void dreamrift$changed(CallbackInfo ci) {
        PlayerEntity self = (PlayerEntity)(Object)this;
        boolean small = Small.is(self);
        if (small != this.dreamrift$small) {
            this.dreamrift$small = small;
            self.calculateDimensions();
        }
    }
}
