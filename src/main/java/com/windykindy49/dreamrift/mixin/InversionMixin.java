package com.windykindy49.dreamrift.mixin;

import com.windykindy49.dreamrift.core.Inner;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** In a dream within a dream weight runs the other way: one falls up, and a jump is a jump down from the ground overhead. */
@Mixin(LivingEntity.class)
public abstract class InversionMixin {
    @ModifyConstant(method = "travel(Lnet/minecraft/util/math/Vec3d;)V", constant = @Constant(doubleValue = 0.08))
    private double dreamrift$weight(double weight) {
        return Inner.inverted((LivingEntity)(Object)this) ? -weight : weight;
    }

    @Inject(method = "jump()V", at = @At("TAIL"))
    private void dreamrift$jumpDown(CallbackInfo ci) {
        LivingEntity self = (LivingEntity)(Object)this;
        if (Inner.inverted(self)) {
            Vec3d v = self.getVelocity();
            self.setVelocity(v.x, -Math.abs(v.y), v.z);
        }
    }
}
