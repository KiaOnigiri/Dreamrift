package com.windykindy49.dreamrift.mixin.bed.client;

import com.windykindy49.dreamrift.bed.client.Night;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Under a roof light comes from all round: the sides of things in the child's room are not as dark against their tops as in the open. */
@Mixin(ClientWorld.class)
public class ShadeMixin {
    @Inject(method = "getBrightness", at = @At("HEAD"), cancellable = true)
    private void dreamrift$soft(Direction side, boolean shaded, CallbackInfoReturnable<Float> cir) {
        if (shaded && Night.in((ClientWorld)(Object)this)) {
            cir.setReturnValue(switch (side) {
                case UP -> 1.0F;
                case DOWN -> 0.62F;
                case NORTH, SOUTH -> 0.88F;
                default -> 0.78F;
            });
        }
    }
}
