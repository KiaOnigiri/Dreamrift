package com.windykindy49.dreamrift.mixin.client.night;

import com.windykindy49.dreamrift.guard.strange.client.StrangeGuardsClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.WorldView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Whoever has left their shadow somewhere has none under them, and everybody can see that. */
@Mixin(EntityRenderDispatcher.class)
public abstract class ShadowlessMixin {
    @Inject(method = "renderShadow", at = @At("HEAD"), cancellable = true)
    private static void dreamrift$none(MatrixStack matrices, VertexConsumerProvider consumers, Entity entity, float opacity, float delta, WorldView world, float radius, CallbackInfo ci) {
        if (entity instanceof PlayerEntity && StrangeGuardsClient.without(entity.getUuid())) {
            ci.cancel();
        }
    }
}
