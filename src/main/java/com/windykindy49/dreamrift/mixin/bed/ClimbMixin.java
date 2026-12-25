package com.windykindy49.dreamrift.mixin.bed;

import com.windykindy49.dreamrift.bed.entity.BogeyEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Whoever is up against him who lives under the bed can climb him by his fur, and goes where he goes. */
@Mixin(LivingEntity.class)
public abstract class ClimbMixin {
    @Shadow
    protected boolean jumping;

    @Inject(method = "isClimbing", at = @At("RETURN"), cancellable = true)
    private void dreamrift$fur(CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && (Object)this instanceof PlayerEntity p && !p.isOnGround() && BogeyEntity.climbed(p) != null) {
            cir.setReturnValue(true);
        }
    }

    /** (a player is moved by their own game, and only there) */
    @Inject(method = "travel", at = @At("HEAD"), cancellable = true)
    private void dreamrift$climb(Vec3d input, CallbackInfo ci) {
        if ((Object)this instanceof PlayerEntity p && p.getWorld().isClient() && p.isMainPlayer()) {
            BogeyEntity b = BogeyEntity.climbed(p);
            if (b != null && b.carries(p, input, this.jumping)) {
                p.updateLimbs(false);
                ci.cancel();
            }
        }
    }
}
