package com.windykindy49.dreamrift.mixin.bed.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.bed.client.Night;
import com.windykindy49.dreamrift.bed.client.Shell;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.CameraSubmersionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The child's room is larger than what most let the game draw: there things are lost in haze little by little, and the painted wall stands behind (see {@link Shell}). */
@Mixin(BackgroundRenderer.class)
public class HazeMixin {
    @Inject(method = "applyFog", at = @At("TAIL"))
    private static void dreamrift$haze(Camera camera, BackgroundRenderer.FogType type, float reach, boolean thick, float delta, CallbackInfo ci) {
        // (not when it is fog of another kind: under water, or when it is dark before one's eyes)
        if (type == BackgroundRenderer.FogType.FOG_TERRAIN && Night.in(MinecraftClient.getInstance().world) && camera.getSubmersionType() == CameraSubmersionType.NONE && RenderSystem.getShaderFogEnd() >= reach - 1.0F) {
            Shell.haze(reach);
        }
    }
}
