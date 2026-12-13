package com.windykindy49.dreamrift.mixin;

import com.windykindy49.dreamrift.forge.ForgeEffects;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.event.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A block broken by a quiet hand makes no sound that sculk hears. */
@Mixin(ServerWorld.class)
public abstract class QuietHandMixin {
    @Inject(method = "emitGameEvent(Lnet/minecraft/world/event/GameEvent;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/world/event/GameEvent$Emitter;)V", at = @At("HEAD"), cancellable = true)
    private void dreamrift$quiet(GameEvent event, Vec3d pos, GameEvent.Emitter emitter, CallbackInfo ci) {
        if (event == GameEvent.BLOCK_DESTROY && emitter.sourceEntity() != null && ForgeEffects.quietHand(emitter.sourceEntity())) {
            ci.cancel();
        }
    }
}
