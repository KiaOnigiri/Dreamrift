package com.windykindy49.dreamrift.mixin.deep;

import com.windykindy49.dreamrift.deep.Quiet;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.event.GameEvent;
import net.minecraft.world.event.PositionSource;
import net.minecraft.world.event.Vibrations;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Where a bottle of silence has been broken nothing shakes the ground, and whatever listens there for steps, sculk or the Warden, hears none. */
@Mixin(Vibrations.VibrationListener.class)
public abstract class VibrationMixin {
    @Shadow
    public abstract PositionSource getPositionSource();

    @Inject(method = "listen", at = @At("HEAD"), cancellable = true)
    private void dreamrift$nothing(ServerWorld world, GameEvent event, GameEvent.Emitter emitter, Vec3d at, CallbackInfoReturnable<Boolean> cir) {
        if (Quiet.at(world, at) || Quiet.at(world, this.getPositionSource().getPos(world).orElse(null))) {
            cir.setReturnValue(false);
        }
    }
}
