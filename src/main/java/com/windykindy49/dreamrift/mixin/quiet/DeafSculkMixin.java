package com.windykindy49.dreamrift.mixin.quiet;

import com.windykindy49.dreamrift.quiet.QuietWorld;
import com.windykindy49.dreamrift.quiet.block.SleepingHeartBlock;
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

/** Near a heart that sleeps nothing hears as the sculk does: neither what happens there, nor, whoever listens there, what happens elsewhere. */
@Mixin(Vibrations.VibrationListener.class)
public abstract class DeafSculkMixin {
    @Shadow
    public abstract PositionSource getPositionSource();

    @Inject(method = "listen(Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/world/event/GameEvent;Lnet/minecraft/world/event/GameEvent$Emitter;Lnet/minecraft/util/math/Vec3d;)Z", at = @At("HEAD"), cancellable = true)
    private void dreamrift$deaf(ServerWorld world, GameEvent event, GameEvent.Emitter emitter, Vec3d at, CallbackInfoReturnable<Boolean> cir) {
        if (!QuietWorld.is(world) && (SleepingHeartBlock.near(world, at) || this.getPositionSource().getPos(world).map(p -> SleepingHeartBlock.near(world, p)).orElse(false))) {
            cir.setReturnValue(false);
        }
    }
}
