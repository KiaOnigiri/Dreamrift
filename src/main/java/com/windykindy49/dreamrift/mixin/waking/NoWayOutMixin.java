package com.windykindy49.dreamrift.mixin.waking;

import com.windykindy49.dreamrift.waking.WakingWorld;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The doors to other worlds that stand by a home lead nowhere in a dream of it: neither the dreamer nor anything they throw goes through. */
@Mixin(Entity.class)
public abstract class NoWayOutMixin {
    @Shadow
    public abstract World getWorld();

    @Inject(method = "moveToWorld", at = @At("HEAD"), cancellable = true)
    private void dreamrift$nowhere(ServerWorld destination, CallbackInfoReturnable<Entity> cir) {
        if (WakingWorld.passing(this.getWorld())) {
            cir.setReturnValue(null);
        }
    }
}
