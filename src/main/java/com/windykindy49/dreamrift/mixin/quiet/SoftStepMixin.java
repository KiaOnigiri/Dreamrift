package com.windykindy49.dreamrift.mixin.quiet;

import com.windykindy49.dreamrift.quiet.QuietGear;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.event.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** On felt nobody is heard to walk, not by the sculk either; and of somebody with plugs in their ears, who goes about the more softly for hearing so little, only every other sound is. */
@Mixin(ServerWorld.class)
public abstract class SoftStepMixin {
    @Inject(method = "emitGameEvent(Lnet/minecraft/world/event/GameEvent;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/world/event/GameEvent$Emitter;)V", at = @At("HEAD"), cancellable = true)
    private void dreamrift$soft(GameEvent event, Vec3d pos, GameEvent.Emitter emitter, CallbackInfo ci) {
        Entity by = emitter.sourceEntity();
        if (by == null) {
            return;
        }
        if (event == GameEvent.STEP && QuietGear.felted(by) || by instanceof PlayerEntity p && p.getRandom().nextBoolean() && QuietGear.plugged(p)) {
            ci.cancel();
        }
    }
}
