package com.windykindy49.dreamrift.mixin.client.seam;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.windykindy49.dreamrift.client.seam.Seam;
import com.windykindy49.dreamrift.client.sound.Hearing;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.SoundManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** When a world is changed the game makes everything silent at once. On the way into sleep and out of it what sounded is heard a while yet, as its picture is seen. */
@Mixin(MinecraftClient.class)
public abstract class CarryMixin {
    @WrapOperation(method = "reset", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/sound/SoundManager;stopAll()V"))
    private void dreamrift$carried(SoundManager sounds, Operation<Void> silence) {
        if (Seam.carries()) {
            Hearing.carry();
        } else {
            Hearing.letGo();
            silence.call(sounds);
        }
    }
}
