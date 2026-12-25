package com.windykindy49.dreamrift.mixin.client.seam;

import com.windykindy49.dreamrift.client.seam.Seam;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Whoever is about to sleep by a dreamer's headboard has their own lids fall, not the grey the game lays over the picture for those who only lie there. */
@Mixin(InGameHud.class)
public abstract class NoDuskMixin {
    @Redirect(method = "render", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;getSleepTimer()I"))
    private int dreamrift$noDusk(ClientPlayerEntity player) {
        return Seam.heavy() ? 0 : player.getSleepTimer();
    }
}
