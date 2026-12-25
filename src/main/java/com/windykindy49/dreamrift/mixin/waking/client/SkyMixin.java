package com.windykindy49.dreamrift.mixin.waking.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.windykindy49.dreamrift.waking.client.LucidView;
import com.windykindy49.dreamrift.waking.client.SkyOddities;
import com.windykindy49.dreamrift.waking.client.WakingClient;
import com.windykindy49.dreamrift.waking.client.WakingEffects;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The sky of a false morning: its clouds stand, its sun may rise where it should set, and there may be something in it that is not there by day. */
@Mixin(WorldRenderer.class)
public abstract class SkyMixin {
    @ModifyExpressionValue(method = "renderClouds(Lnet/minecraft/client/util/math/MatrixStack;Lorg/joml/Matrix4f;FDDD)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/render/WorldRenderer;ticks:I"))
    private int dreamrift$cloudsStand(int ticks) {
        return WakingClient.kind != 0 ? WakingClient.cloudsAt : ticks;
    }

    @ModifyExpressionValue(method = "renderSky(Lnet/minecraft/client/util/math/MatrixStack;Lorg/joml/Matrix4f;FLnet/minecraft/client/render/Camera;ZLjava/lang/Runnable;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/world/ClientWorld;getSkyAngle(F)F"))
    private float dreamrift$sunInTheWest(float angle) {
        return WakingClient.has("sun_west") ? 1.0F - angle : angle;
    }

    @ModifyExpressionValue(method = "renderSky(Lnet/minecraft/client/util/math/MatrixStack;Lorg/joml/Matrix4f;FLnet/minecraft/client/render/Camera;ZLjava/lang/Runnable;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/world/ClientWorld;getSkyAngleRadians(F)F"))
    private float dreamrift$dawnInTheWest(float angle) {
        return WakingClient.has("sun_west") ? (float)(Math.PI * 2.0) - angle : angle;
    }

    /** Over bare canvas there is no sky, neither a sun nor a cloud. */
    @Inject(method = "renderSky(Lnet/minecraft/client/util/math/MatrixStack;Lorg/joml/Matrix4f;FLnet/minecraft/client/render/Camera;ZLjava/lang/Runnable;)V", at = @At("HEAD"), cancellable = true)
    private void dreamrift$noSky(MatrixStack matrices, Matrix4f projectionMatrix, float tickDelta, Camera camera, boolean thickFog, Runnable fogCallback, CallbackInfo ci) {
        if (WakingEffects.white()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderClouds(Lnet/minecraft/client/util/math/MatrixStack;Lorg/joml/Matrix4f;FDDD)V", at = @At("HEAD"), cancellable = true)
    private void dreamrift$noClouds(MatrixStack matrices, Matrix4f projectionMatrix, float tickDelta, double cameraX, double cameraY, double cameraZ, CallbackInfo ci) {
        if (WakingEffects.white()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderSky(Lnet/minecraft/client/util/math/MatrixStack;Lorg/joml/Matrix4f;FLnet/minecraft/client/render/Camera;ZLjava/lang/Runnable;)V", at = @At("RETURN"))
    private void dreamrift$whatHangsThere(MatrixStack matrices, Matrix4f projectionMatrix, float tickDelta, Camera camera, boolean thickFog, Runnable fogCallback, CallbackInfo ci) {
        if (!thickFog) {
            SkyOddities.draw(matrices, tickDelta);
        }
    }

    /** One who stands still in a lucid moment stands still between two steps of the game as well. */
    @ModifyVariable(method = "renderEntity", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float dreamrift$still(float tickDelta, Entity entity, double cameraX, double cameraY, double cameraZ, float delta, MatrixStack matrices, VertexConsumerProvider consumers) {
        return LucidView.holds(entity) ? 1.0F : tickDelta;
    }
}
