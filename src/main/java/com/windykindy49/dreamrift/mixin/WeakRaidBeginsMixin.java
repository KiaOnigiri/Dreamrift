package com.windykindy49.dreamrift.mixin;

import com.windykindy49.dreamrift.core.WeakRaid;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.village.raid.Raid;
import net.minecraft.village.raid.RaidManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A raid raised by the omen of a captain who had a seed of nightmare in his dream is a weak raid: see {@link WeakRaid}. */
@Mixin(RaidManager.class)
public abstract class WeakRaidBeginsMixin {
    @Inject(method = "startRaid", at = @At("RETURN"))
    private void dreamrift$raised(ServerPlayerEntity player, CallbackInfoReturnable<Raid> info) {
        WeakRaid.raised(player, info.getReturnValue());
    }
}
