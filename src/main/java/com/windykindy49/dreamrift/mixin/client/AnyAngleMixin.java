package com.windykindy49.dreamrift.mixin.client;

import com.google.gson.JsonObject;
import net.minecraft.util.JsonHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The game lets a part of a block's model stand at five angles only: level, a quarter of a right angle or half of it, either way. The candles on the trophy of the Night Terror lean less than
 * the least of these, and the horns on that of the Eater more than the greatest. Any angle up to a right angle is let through; what the game does with the number afterwards holds for all of them alike.
 */
@Mixin(targets = "net.minecraft.client.render.model.json.ModelElement$Deserializer")
public abstract class AnyAngleMixin {
    @Inject(method = "deserializeRotationAngle", at = @At("HEAD"), cancellable = true)
    private void dreamrift$anyAngle(JsonObject json, CallbackInfoReturnable<Float> cir) {
        float angle = JsonHelper.getFloat(json, "angle");
        if (Math.abs(angle) <= 90.0F) {
            cir.setReturnValue(angle);
        }
    }
}
