package com.windykindy49.dreamrift.mixin.hotel;

import com.windykindy49.dreamrift.hotel.waking.QuietRooms;
import net.minecraft.entity.ai.goal.BreakDoorGoal;
import net.minecraft.entity.ai.goal.DoorInteractGoal;
import net.minecraft.entity.mob.MobEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A door with "Do not disturb" on it is not broken down. */
@Mixin(BreakDoorGoal.class)
public abstract class HotelBreakDoorMixin extends DoorInteractGoal {
    private HotelBreakDoorMixin(MobEntity mob) {
        super(mob);
    }

    @Inject(method = "canStart", at = @At("RETURN"), cancellable = true)
    private void dreamrift$quiet(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() && QuietRooms.quiet(this.mob.getWorld(), this.doorPos)) {
            cir.setReturnValue(false);
        }
    }
}
