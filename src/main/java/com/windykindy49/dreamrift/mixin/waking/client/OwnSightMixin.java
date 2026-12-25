package com.windykindy49.dreamrift.mixin.waking.client;

import com.windykindy49.dreamrift.waking.client.BeastView;
import com.windykindy49.dreamrift.waking.client.WakingEffects;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** On bare canvas it does not grow dark at the edges of one's sight, though there is no lamp there; and a beast is not told how many hearts it has, nor what is in its pockets. */
@Mixin(InGameHud.class)
public abstract class OwnSightMixin {
    @Inject(method = "renderVignetteOverlay", at = @At("HEAD"), cancellable = true)
    private void dreamrift$noDark(DrawContext context, Entity entity, CallbackInfo ci) {
        if (WakingEffects.white()) {
            ci.cancel();
        }
    }

    @Inject(method = {"renderHotbar", "renderStatusBars", "renderExperienceBar"}, at = @At("HEAD"), cancellable = true)
    private void dreamrift$noPockets(CallbackInfo ci) {
        if (BeastView.own() != null) {
            ci.cancel();
        }
    }
}
