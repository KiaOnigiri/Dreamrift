package com.windykindy49.dreamrift.mixin.deep.client;

import com.windykindy49.dreamrift.deep.Deep;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The deep is two and a half times as high as another world, and one never sees farther in it than its water lets one: nothing is drawn beyond that, however far one likes to look elsewhere. */
@Mixin(GameOptions.class)
public abstract class ReachMixin {
    private static final int dreamrift$REACH = 12;

    @Inject(method = "getClampedViewDistance", at = @At("RETURN"), cancellable = true)
    private void dreamrift$noFartherThanWater(CallbackInfoReturnable<Integer> cir) {
        if (cir.getReturnValueI() > dreamrift$REACH && Deep.is(MinecraftClient.getInstance().world)) {
            cir.setReturnValue(dreamrift$REACH);
        }
    }
}
