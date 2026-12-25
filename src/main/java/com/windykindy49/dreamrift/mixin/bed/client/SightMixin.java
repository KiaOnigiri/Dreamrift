package com.windykindy49.dreamrift.mixin.bed.client;

import com.windykindy49.dreamrift.bed.client.Crawl;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** As one comes out under the great bed everything draws nearer and nearer, till it has its true size. */
@Mixin(GameRenderer.class)
public class SightMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void dreamrift$grow(Camera camera, float delta, boolean changing, CallbackInfoReturnable<Double> cir) {
        double by = changing ? Crawl.wide(delta) : 1.0;
        if (by != 1.0) {
            cir.setReturnValue(Math.min(150.0, cir.getReturnValueD() * by));
        }
    }
}
