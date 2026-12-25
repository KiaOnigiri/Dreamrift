package com.windykindy49.dreamrift.mixin.deep;

import com.windykindy49.dreamrift.deep.wakeful.Waits;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A woken thing that lies about: it cannot be lost by that. */
@Mixin(ItemEntity.class)
public abstract class WakeItemMixin {
    /** It is under the world already, and in a moment will be no more. */
    @Inject(method = "tick()V", at = @At("HEAD"))
    private void dreamrift$falls(CallbackInfo ci) {
        ItemEntity self = (ItemEntity)(Object)this;
        if (!self.isRemoved() && self.getY() < self.getWorld().getBottomY() - 64) {
            Waits.swallowed(self);
        }
    }

    /** It has lain about as long as things do: the game puts it away. (Not told by its being gone: a hopper takes it out of the world in this same tick, and has it.) */
    @Inject(method = "tick()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ItemEntity;discard()V", ordinal = 1), require = 0)
    private void dreamrift$ages(CallbackInfo ci) {
        Waits.swallowed((ItemEntity)(Object)this);
    }

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void dreamrift$lies(CallbackInfo ci) {
        ItemEntity self = (ItemEntity)(Object)this;
        if (self.isRemoved()) {
            if (self.getRemovalReason() == net.minecraft.entity.Entity.RemovalReason.DISCARDED && self.getItemAge() >= 6000) {
                Waits.swallowed(self);
            }
        } else {
            Waits.sinks(self);
            Waits.lies(self);
        }
    }

    @Inject(method = "damage(Lnet/minecraft/entity/damage/DamageSource;F)Z", at = @At("RETURN"))
    private void dreamrift$burns(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        ItemEntity self = (ItemEntity)(Object)this;
        if (cir.getReturnValueZ() && self.isRemoved()) {
            Waits.vanished(self);
        }
    }

    @Inject(method = "onPlayerCollision(Lnet/minecraft/entity/player/PlayerEntity;)V", at = @At("HEAD"))
    private void dreamrift$picked(PlayerEntity player, CallbackInfo ci) {
        if (player instanceof ServerPlayerEntity p) {
            Waits.picked((ItemEntity)(Object)this, p);
        }
    }
}
