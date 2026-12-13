package com.windykindy49.dreamrift.mixin;

import com.windykindy49.dreamrift.forge.ForgeEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Every blow passes the properties of the forge before it lands: some of them change how hard it lands, others answer it. */
@Mixin(LivingEntity.class)
public abstract class ForgeDamageMixin {
    @ModifyVariable(method = "damage(Lnet/minecraft/entity/damage/DamageSource;F)Z", at = @At("HEAD"), argsOnly = true)
    private float dreamrift$forge(float amount, DamageSource source) {
        return ForgeEffects.hurt((LivingEntity)(Object)this, source, amount);
    }
}
