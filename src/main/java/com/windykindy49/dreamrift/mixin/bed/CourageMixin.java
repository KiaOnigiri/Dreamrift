package com.windykindy49.dreamrift.mixin.bed;

import com.windykindy49.dreamrift.bed.Badges;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Whoever has watched five nights through is not afraid of the dark for long: when it comes before their eyes it stays half the time. */
@Mixin(LivingEntity.class)
public abstract class CourageMixin {
    @ModifyVariable(method = "addStatusEffect(Lnet/minecraft/entity/effect/StatusEffectInstance;Lnet/minecraft/entity/Entity;)Z", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private StatusEffectInstance dreamrift$shorter(StatusEffectInstance effect, StatusEffectInstance same, Entity source) {
        return Badges.dark((LivingEntity)(Object)this, effect);
    }
}
