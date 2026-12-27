package com.windykindy49.dreamrift.guard.night;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;

/**
 * Whoever has drunk the tea of petals sees by the light of the moon as by day, wherever the sky is over them; under a roof and in a cave it is as dark as before. It lasts until the morning, however long that is
 * in coming: a night that somebody holds is a longer one for it too. (What is seen of it is in {@link com.windykindy49.dreamrift.mixin.client.night.MoonsightMixin}.)
 */
final class Moonsight extends StatusEffect {
    Moonsight() {
        super(StatusEffectCategory.BENEFICIAL, 0xBCD4FF);
    }

    /** It goes with the night it was drunk in, or, drunk by day, with the night that comes. */
    static StatusEffectInstance until(net.minecraft.world.World world) {
        long now = world.getTimeOfDay() % 24000L;
        int left = NightSky.night(world, 0.0F) ? NightSky.untilDawn(world) : (int)((47400L - now) % 24000L);
        return new StatusEffectInstance(NightGuards.MOONSIGHT, Math.max(1200, left), 0, false, false, true);
    }

    @Override
    public boolean canApplyUpdateEffect(int duration, int amplifier) {
        return duration == 40;
    }

    @Override
    public void applyUpdateEffect(LivingEntity e, int amplifier) {
        // it is about to run out, and the night is not over
        if (!e.getWorld().isClient() && NightSky.night(e.getWorld(), 0.0F)) {
            int left = NightSky.untilDawn(e.getWorld());
            if (left > 60) {
                e.addStatusEffect(new StatusEffectInstance(this, Math.min(left, 1200), amplifier, false, false, true));
            }
        }
    }
}
