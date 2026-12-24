package com.windykindy49.dreamrift.mixin.deep.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.windykindy49.dreamrift.deep.client.Faceless;
import com.windykindy49.dreamrift.deep.client.Forgetting;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Whose face has been forgotten is drawn with none. */
@Mixin(LivingEntityRenderer.class)
public abstract class SkinMixin {
    @Shadow
    protected EntityModel<?> model;

    @ModifyExpressionValue(method = "getRenderLayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/LivingEntityRenderer;getTexture(Lnet/minecraft/entity/Entity;)Lnet/minecraft/util/Identifier;"))
    private Identifier dreamrift$noFace(Identifier skin, LivingEntity entity) {
        return Forgetting.faces() > 0.0F || Forgetting.self() > 0.0F ? Faceless.skin(skin, this.model, entity) : skin;
    }
}
