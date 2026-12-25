package com.windykindy49.dreamrift.mixin.waking.client;

import com.windykindy49.dreamrift.waking.client.HeldFrame;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.client.gui.screen.ProgressScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** While a dreamer goes from one morning to another no screen says that a world is being loaded: the last thing they saw stays before their eyes. */
@Mixin({DownloadingTerrainScreen.class, ProgressScreen.class})
public abstract class HeldPictureMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void dreamrift$held(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (HeldFrame.holding()) {
            com.windykindy49.dreamrift.client.seam.Seam.draw(context, net.minecraft.client.MinecraftClient.getInstance().getTickDelta());
            ci.cancel();
        }
    }
}
