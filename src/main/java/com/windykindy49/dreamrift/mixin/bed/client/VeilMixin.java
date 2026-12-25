package com.windykindy49.dreamrift.mixin.bed.client;

import com.windykindy49.dreamrift.bed.client.Crawl;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.client.gui.screen.ProgressScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** One who creeps under the bed sees the dark there, not a wall of earth with words on it. */
@Mixin({DownloadingTerrainScreen.class, ProgressScreen.class})
public class VeilMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void dreamrift$dark(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (Crawl.hides()) {
            Crawl.dark(context);
            ci.cancel();
        }
    }
}
