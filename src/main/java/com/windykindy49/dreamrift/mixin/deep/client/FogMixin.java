package com.windykindy49.dreamrift.mixin.deep.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.client.DeepSky;
import com.windykindy49.dreamrift.deep.client.Warm;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.FogShape;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** In the deep what is far off sinks into the colour the water has at that depth, and one sees as far as the water there lets one. */
@Mixin(BackgroundRenderer.class)
public abstract class FogMixin {
    @Shadow
    private static float red;
    @Shadow
    private static float green;
    @Shadow
    private static float blue;

    @Inject(method = "render", at = @At("TAIL"))
    private static void dreamrift$waterColour(Camera camera, float delta, ClientWorld world, int viewDistance, float skyDarkness, CallbackInfo ci) {
        if (Deep.is(world)) {
            float[] c = DeepSky.fog();
            red = c[0];
            green = c[1];
            blue = c[2];
            RenderSystem.clearColor(red, green, blue, 0.0F);
        } else if (Warm.gilds() > 0.004F) {
            float gold = Warm.gilds(), most = Math.max(red, Math.max(green, blue));
            red += (most - red) * gold;
            green += (most * 0.86F - green) * gold;
            blue += (most * 0.52F - blue) * gold;
            RenderSystem.clearColor(red, green, blue, 0.0F);
        }
    }

    @Inject(method = "applyFog", at = @At("TAIL"))
    private static void dreamrift$waterSight(Camera camera, BackgroundRenderer.FogType type, float viewDistance, boolean thick, float delta, CallbackInfo ci) {
        if (Deep.is(MinecraftClient.getInstance().world)) {
            float far = Math.min(DeepSky.sees(), viewDistance);
            RenderSystem.setShaderFogStart(Math.min(4.0F, far * 0.05F));
            RenderSystem.setShaderFogEnd(far);
            RenderSystem.setShaderFogShape(FogShape.SPHERE);
        } else if (camera.getSubmersionType() == net.minecraft.client.render.CameraSubmersionType.WATER && com.windykindy49.dreamrift.deep.client.DeepClient.sharp()) {
            RenderSystem.setShaderFogEnd(RenderSystem.getShaderFogEnd() * 2.0F);
        }
    }
}
