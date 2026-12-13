package com.windykindy49.dreamrift.mixin;

import com.windykindy49.dreamrift.core.Inner;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Where weight runs the other way, what one is pressed against overhead is the ground one stands on. */
@Mixin(Entity.class)
public abstract class InversionGroundMixin {
    @Shadow
    public boolean verticalCollision;

    @Shadow
    public abstract void setOnGround(boolean onGround);

    @Inject(method = "move(Lnet/minecraft/entity/MovementType;Lnet/minecraft/util/math/Vec3d;)V", at = @At("RETURN"))
    private void dreamrift$groundOverhead(MovementType type, Vec3d movement, CallbackInfo ci) {
        if ((Object)this instanceof LivingEntity living && Inner.inverted(living) && !living.noClip) {
            this.setOnGround(this.verticalCollision && movement.y > 0.0);
        }
    }
}
