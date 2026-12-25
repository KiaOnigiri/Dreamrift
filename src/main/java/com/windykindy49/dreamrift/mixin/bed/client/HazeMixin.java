package com.windykindy49.dreamrift.mixin.bed.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.bed.client.Night;
import com.windykindy49.dreamrift.bed.client.Shell;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.CameraSubmersionType;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The child's room is larger than what most let the game draw: there things are lost in haze little by little, and the painted wall stands behind (see {@link Shell}). */
@Mixin(BackgroundRenderer.class)
public class HazeMixin {
    @Shadow
    private static float red;
    @Shadow
    private static float green;
    @Shadow
    private static float blue;

    /** The haze has the colour of the air of the room wherever one stands: near the bottom of a world the game would have it go black, and one stands on the floor here. */
    @Inject(method = "render", at = @At("TAIL"))
    private static void dreamrift$air(Camera camera, float delta, ClientWorld world, int reach, float darkness, CallbackInfo ci) {
        if (Night.in(world) && camera.getSubmersionType() == CameraSubmersionType.NONE
            && !(camera.getFocusedEntity() instanceof LivingEntity who && (who.hasStatusEffect(StatusEffects.BLINDNESS) || who.hasStatusEffect(StatusEffects.DARKNESS)))) {
            Vec3d air = Shell.air();
            red = (float)air.x;
            green = (float)air.y;
            blue = (float)air.z;
            RenderSystem.clearColor(red, green, blue, 0.0F);
        }
    }

    @Inject(method = "applyFog", at = @At("TAIL"))
    private static void dreamrift$haze(Camera camera, BackgroundRenderer.FogType type, float reach, boolean thick, float delta, CallbackInfo ci) {
        // (not when it is fog of another kind: under water, or when it is dark before one's eyes)
        if (type == BackgroundRenderer.FogType.FOG_TERRAIN && Night.in(MinecraftClient.getInstance().world) && camera.getSubmersionType() == CameraSubmersionType.NONE && RenderSystem.getShaderFogEnd() >= reach - 1.0F) {
            Shell.haze(reach);
        }
    }
}
