package com.windykindy49.dreamrift.mixin.deep.client;

import com.windykindy49.dreamrift.deep.client.DeepClient;
import com.windykindy49.dreamrift.deep.client.DeepHud;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.client.gui.screen.ProgressScreen;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** While one is carried off behind the haze there is the haze to be seen, and no screen that says something is being loaded. */
@Mixin({DownloadingTerrainScreen.class, ProgressScreen.class})
public abstract class LoadingMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void dreamrift$onlyHaze(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (DeepClient.veil > 0) {
            Screen self = (Screen)(Object)this;
            DeepHud.haze(context, self.width, self.height, 1.0F, DeepClient.veilWater, delta);
            ci.cancel();
        }
    }
}
