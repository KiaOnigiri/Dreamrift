package com.windykindy49.dreamrift.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.windykindy49.dreamrift.core.Edge;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.border.WorldBorder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Whoever comes into another world is told of the edge of the waking one, whatever world it is. In ours there is none: neither the wall at it nor the red before one's eyes. */
@Mixin(PlayerManager.class)
public abstract class EdgeMixin {
    @ModifyExpressionValue(method = "sendWorldInfo", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/world/ServerWorld;getWorldBorder()Lnet/minecraft/world/border/WorldBorder;"))
    private WorldBorder dreamrift$noEdge(WorldBorder waking, ServerPlayerEntity player, ServerWorld world) {
        return Edge.none(world) ? world.getWorldBorder() : waking;
    }
}
