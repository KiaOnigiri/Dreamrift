package com.windykindy49.dreamrift.mixin.client.seam;

import com.windykindy49.dreamrift.client.seam.Seam;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilderStorage;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** One's eyes close whether or not anything is written over the picture of the world; and while one lies there are no hands before them. */
@Mixin(GameRenderer.class)
public abstract class OverAllMixin {
    @Shadow
    @Final
    MinecraftClient client;

    @Shadow
    @Final
    private BufferBuilderStorage buffers;

    @Inject(method = "render", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/MinecraftClient;getOverlay()Lnet/minecraft/client/gui/screen/Overlay;", ordinal = 0))
    private void dreamrift$bare(float delta, long start, boolean tick, CallbackInfo ci) {
        if (tick && this.client.world != null && this.client.options.hudHidden && this.client.currentScreen == null) {
            DrawContext context = new DrawContext(this.client, this.buffers.getEntityVertexConsumers());
            Seam.draw(context, delta);
            context.draw();
        }
    }

    @Inject(method = "renderHand", at = @At("HEAD"), cancellable = true)
    private void dreamrift$noHands(MatrixStack matrices, Camera camera, float delta, CallbackInfo ci) {
        if (Seam.lying()) {
            ci.cancel();
        }
    }
}
