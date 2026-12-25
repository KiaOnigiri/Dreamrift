package com.windykindy49.dreamrift.mixin.waking.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.waking.client.WakingEffects;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.CameraSubmersionType;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Where the halls end there is no blue in the distance: the less one sees, the more of its sky the game mixes into the air, and in there is none. And where there is nothing but what
 * one looks at, the distance is of the colour of bare canvas.
 */
@Mixin(BackgroundRenderer.class)
public abstract class DuskMixin {
    @Shadow
    private static float red;
    @Shadow
    private static float green;
    @Shadow
    private static float blue;

    @Inject(method = "render", at = @At("TAIL"))
    private static void dreamrift$dusk(Camera camera, float tickDelta, ClientWorld world, int viewDistance, float skyDarkness, CallbackInfo ci) {
        boolean white = WakingEffects.white();
        float warm = white ? 1.0F : WakingEffects.warm();
        if (warm <= 0.0F || camera.getSubmersionType() != CameraSubmersionType.NONE
            || camera.getFocusedEntity() instanceof LivingEntity l && (l.hasStatusEffect(StatusEffects.BLINDNESS) || l.hasStatusEffect(StatusEffects.DARKNESS))) {
            return;
        }
        Vec3d dusk = white ? WakingEffects.WHITE : WakingEffects.DUSK;
        red = MathHelper.lerp(warm, red, (float)dusk.x);
        green = MathHelper.lerp(warm, green, (float)dusk.y);
        blue = MathHelper.lerp(warm, blue, (float)dusk.z);
        RenderSystem.clearColor(red, green, blue, 0.0F);
    }
}
