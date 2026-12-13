package com.windykindy49.dreamrift.mixin;

import com.windykindy49.dreamrift.registry.ModEffects;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The morning gift Inspiration: a quarter more experience from every orb picked up. */
@Mixin(ExperienceOrbEntity.class)
public abstract class InspirationMixin {
    @Redirect(method = "onPlayerCollision", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;addExperience(I)V"))
    private void dreamrift$inspired(PlayerEntity player, int amount) {
        if (player.hasStatusEffect(ModEffects.INSPIRATION)) {
            amount += Math.max(1, Math.round(amount * 0.25F));
        }
        player.addExperience(amount);
    }
}
