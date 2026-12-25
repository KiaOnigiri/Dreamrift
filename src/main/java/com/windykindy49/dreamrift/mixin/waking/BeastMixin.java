package com.windykindy49.dreamrift.mixin.waking;

import com.windykindy49.dreamrift.waking.Beast;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Whoever is their own cat this morning is of its size, sees from where it sees, and comes down on their feet. */
@Mixin(PlayerEntity.class)
public abstract class BeastMixin {
    @Inject(method = "getDimensions", at = @At("HEAD"), cancellable = true)
    private void dreamrift$asLarge(EntityPose pose, CallbackInfoReturnable<EntityDimensions> cir) {
        Beast.Shape s = Beast.of((Entity)(Object)this);
        if (s != null) {
            cir.setReturnValue(EntityDimensions.changing(s.kind().wide, s.kind().tall));
        }
    }

    @Inject(method = "getActiveEyeHeight", at = @At("HEAD"), cancellable = true)
    private void dreamrift$fromSoLow(EntityPose pose, EntityDimensions dimensions, CallbackInfoReturnable<Float> cir) {
        Beast.Shape s = Beast.of((Entity)(Object)this);
        if (s != null) {
            cir.setReturnValue(pose == EntityPose.CROUCHING ? s.kind().eye * 0.86F : s.kind().eye);
        }
    }

    @Inject(method = "handleFallDamage", at = @At("HEAD"), cancellable = true)
    private void dreamrift$onItsFeet(float fallDistance, float damageMultiplier, DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (Beast.of((Entity)(Object)this) != null) {
            cir.setReturnValue(false);
        }
    }
}
