package com.windykindy49.dreamrift.mixin;

import com.windykindy49.dreamrift.core.DreamWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * What lives in a personal dream lives only as long as the dream: it is never written down. A dream that was cut short by the server going
 * down leaves nothing behind that could come back into the next one.
 */
@Mixin(Entity.class)
public abstract class DreamFleetingMixin {
    @Inject(method = "saveNbt", at = @At("HEAD"), cancellable = true)
    private void dreamrift$fleeting(NbtCompound nbt, CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity)(Object)this;
        if (!(self instanceof PlayerEntity) && DreamWorld.isDreamWorld(self.getWorld())) {
            cir.setReturnValue(false);
        }
    }
}
