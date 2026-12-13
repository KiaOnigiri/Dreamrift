package com.windykindy49.dreamrift.mixin;

import com.windykindy49.dreamrift.core.WeakRaid;
import net.minecraft.entity.raid.RaiderEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.village.raid.Raid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A raider that joins a weak raid comes weakened: see {@link WeakRaid}. */
@Mixin(Raid.class)
public abstract class WeakRaidJoinsMixin {
    @Inject(method = "addRaider", at = @At("TAIL"))
    private void dreamrift$joins(int wave, RaiderEntity raider, BlockPos pos, boolean existing, CallbackInfo info) {
        if (raider.getWorld() instanceof ServerWorld world) {
            WeakRaid.joins(world, (Raid)(Object)this, raider);
        }
    }
}
