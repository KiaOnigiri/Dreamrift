package com.windykindy49.dreamrift.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.serialization.Lifecycle;
import com.windykindy49.dreamrift.core.Rules;
import net.minecraft.server.integrated.IntegratedServerLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * The game asks, of a world that has a dimension of a mod's, whether one knows that worlds using experimental settings are not
 * supported: when the world is made, and again every time it is opened. A world with this mod has two such dimensions, so it would
 * ask of every world, always. Unless config/dreamrift.json says world_warning: show, the question is passed over: the game is told
 * the world is an ordinary one at the two places where it decides whether to ask. Nothing else about the world is changed, and the
 * question about worlds of the old customised kind is asked as before.
 */
@Mixin(IntegratedServerLoader.class)
public abstract class WorldWarningMixin {
    /** Opening a world: whether its settings are other than stable. */
    @ModifyExpressionValue(method = "start(Lnet/minecraft/client/gui/screen/Screen;Ljava/lang/String;ZZ)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/SaveProperties;getLifecycle()Lcom/mojang/serialization/Lifecycle;"))
    private Lifecycle dreamrift$openedAsOrdinary(Lifecycle lifecycle) {
        return Rules.hideWorldWarning && lifecycle == Lifecycle.experimental() ? Lifecycle.stable() : lifecycle;
    }

    /** Making a world. */
    @ModifyVariable(method = "tryLoad", at = @At("HEAD"), argsOnly = true)
    private static Lifecycle dreamrift$madeAsOrdinary(Lifecycle lifecycle) {
        return Rules.hideWorldWarning && lifecycle == Lifecycle.experimental() ? Lifecycle.stable() : lifecycle;
    }
}
