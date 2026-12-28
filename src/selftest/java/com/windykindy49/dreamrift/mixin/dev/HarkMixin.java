package com.windykindy49.dreamrift.mixin.dev;

import com.windykindy49.dreamrift.quiet.DevHark;
import com.windykindy49.dreamrift.quiet.Duty;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Only in the self-test: what is heard by the bed of a watch, and by whom it is made, for whoever weighs the numbers of it. */
@Mixin(value = Duty.class, remap = false)
public class HarkMixin {
    @Inject(method = "heard", at = @At("HEAD"))
    private void dreamrift$hark(float loud, Vec3d at, Entity who, CallbackInfo ci) {
        DevHark.heard((Duty)(Object)this, loud, at, who);
    }
}
