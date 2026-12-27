package com.windykindy49.dreamrift.mixin.deep.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.windykindy49.dreamrift.deep.client.Sight;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public abstract class SightColourMixin {
    @ModifyReturnValue(method = "getTeamColorValue", at = @At("RETURN"))
    private int dreamrift$colour(int colour) {
        Entity self = (Entity)(Object)this;
        return colour == 0xFFFFFF && self.getWorld().isClient() && Sight.sees(self) ? Sight.colour(self) : colour;
    }
}
