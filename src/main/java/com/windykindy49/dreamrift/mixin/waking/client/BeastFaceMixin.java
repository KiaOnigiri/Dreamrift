package com.windykindy49.dreamrift.mixin.waking.client;

import com.windykindy49.dreamrift.waking.client.BeastView;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Where somebody is their own cat, a cat is drawn. */
@Mixin(EntityRenderDispatcher.class)
public abstract class BeastFaceMixin {
    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private Entity dreamrift$standIn(Entity entity) {
        return BeastView.standIn(entity);
    }
}
