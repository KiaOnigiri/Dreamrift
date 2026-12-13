package com.windykindy49.dreamrift.mixin;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.registry.ModEffects;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.projectile.thrown.PotionEntity;
import net.minecraft.potion.PotionUtil;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.hit.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The body of a dreamer is not a living thing, so a thrown potion would pass it by. Two potions are meant for it: sleepwalking gets it up, deep sleep makes it deaf to noise. */
@Mixin(PotionEntity.class)
public abstract class PotionOnBodyMixin {
    @Inject(method = "onCollision", at = @At("HEAD"))
    private void dreamrift$body(HitResult hit, CallbackInfo ci) {
        PotionEntity self = (PotionEntity)(Object)this;
        if (self.getWorld().isClient()) {
            return;
        }
        for (StatusEffectInstance effect : PotionUtil.getPotionEffects(self.getStack())) {
            boolean walk = effect.getEffectType() == ModEffects.SLEEPWALKING, deep = effect.getEffectType() == ModEffects.DOSE_OF_DEEP_SLEEP;
            if (!walk && !deep) {
                continue;
            }
            for (SleepingBodyEntity body : self.getWorld().getEntitiesByClass(SleepingBodyEntity.class, self.getBoundingBox().expand(4.0, 2.0, 4.0), e -> !e.isRemoved())) {
                if (walk) {
                    body.walk(Math.max(effect.getDuration() / 2, 600), null);
                } else if (body.getOwner() != null) {
                    ServerPlayerEntity owner = self.getServer().getPlayerManager().getPlayer(body.getOwner());
                    if (owner != null) {
                        Dreamer d = DreamerState.of(owner);
                        d.deep = true;
                    }
                }
            }
        }
    }
}
