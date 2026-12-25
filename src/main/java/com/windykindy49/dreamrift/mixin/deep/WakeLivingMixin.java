package com.windykindy49.dreamrift.mixin.deep;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.windykindy49.dreamrift.deep.wakeful.Blows;
import com.windykindy49.dreamrift.deep.wakeful.Guard;
import com.windykindy49.dreamrift.deep.wakeful.Wake;
import com.windykindy49.dreamrift.deep.wakeful.Ways;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** What a woken thing does for whoever wears or holds it, where that is done by every living thing alike: blows, falls, how one climbs, swims, slips and breathes, how fast one draws a bow. */
@Mixin(LivingEntity.class)
public abstract class WakeLivingMixin {
    @Shadow
    protected int itemUseTimeLeft;

    @ModifyVariable(method = "damage(Lnet/minecraft/entity/damage/DamageSource;F)Z", at = @At("HEAD"), argsOnly = true)
    private float dreamrift$passes(float amount, DamageSource source) {
        return Blows.passes((LivingEntity)(Object)this, source, amount);
    }

    @Inject(method = "damage(Lnet/minecraft/entity/damage/DamageSource;F)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;damageShield(F)V"))
    private void dreamrift$caught(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        Guard.caught((LivingEntity)(Object)this, source, amount);
    }

    @ModifyVariable(method = "handleFallDamage(FFLnet/minecraft/entity/damage/DamageSource;)Z", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float dreamrift$falls(float far) {
        return Ways.falls((LivingEntity)(Object)this, far);
    }

    @ModifyReturnValue(method = "applyMovementInput(Lnet/minecraft/util/math/Vec3d;F)Lnet/minecraft/util/math/Vec3d;", at = @At("RETURN"))
    private Vec3d dreamrift$climbs(Vec3d way) {
        if (way.y == 0.2) {
            double up = Ways.climbs((LivingEntity)(Object)this, way.y);
            return up == way.y ? way : new Vec3d(way.x, up, way.z);
        }
        return way;
    }

    @ModifyArg(method = "travel(Lnet/minecraft/util/math/Vec3d;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;updateVelocity(FLnet/minecraft/util/math/Vec3d;)V", ordinal = 0), index = 0)
    private float dreamrift$swims(float push) {
        return Ways.swims((LivingEntity)(Object)this, push);
    }

    @ModifyExpressionValue(method = "travel(Lnet/minecraft/util/math/Vec3d;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;getSlipperiness()F"))
    private float dreamrift$slips(float slippery) {
        return Ways.slips((LivingEntity)(Object)this, slippery);
    }

    @ModifyReturnValue(method = "getVelocityMultiplier()F", at = @At("RETURN"))
    private float dreamrift$treads(float k) {
        return k < 1.0F && Ways.treads((LivingEntity)(Object)this) ? 1.0F : k;
    }

    @ModifyReturnValue(method = "getNextAirUnderwater(I)I", at = @At("RETURN"))
    private int dreamrift$breathes(int left, int was) {
        return Ways.breathes((LivingEntity)(Object)this, was, left);
    }

    /** A bow that has often been drawn in haste is drawn a little faster than its string would have it. */
    @Inject(method = "tickItemStackUsage(Lnet/minecraft/item/ItemStack;)V", at = @At("HEAD"))
    private void dreamrift$haste(ItemStack stack, CallbackInfo ci) {
        LivingEntity self = (LivingEntity)(Object)this;
        if (this.itemUseTimeLeft > 2 && Wake.has(self, stack, "haste") && self.age % Math.max(2, 100 / Math.max(1, com.windykindy49.dreamrift.deep.wakeful.Memories.Numbers.HASTE)) == 0) {
            this.itemUseTimeLeft--;
        }
    }
}
