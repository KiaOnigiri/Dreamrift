package com.windykindy49.dreamrift.mixin.deep.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.windykindy49.dreamrift.deep.client.Sight;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Whom a helmet with a name sees behind the walls is drawn through them, as somebody who glows is. */
@Mixin(MinecraftClient.class)
public abstract class SightMixin {
    @ModifyReturnValue(method = "hasOutline", at = @At("RETURN"))
    private boolean dreamrift$sees(boolean outlined, Entity entity) {
        return outlined || Sight.sees(entity);
    }
}
