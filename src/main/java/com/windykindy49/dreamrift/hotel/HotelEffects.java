package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class HotelEffects {
    /** Hands that shake: the step is shorter, the aim wanders (that part the client sees to), the edges of sight are dark. */
    public static final StatusEffect TREMBLE = Registry.register(Registries.STATUS_EFFECT, Dreamrift.id("hotel_tremble"), new Shaking()
        .addAttributeModifier(EntityAttributes.GENERIC_MOVEMENT_SPEED, "0c9a7f51-6f0e-4a8f-9f2b-13a1d20c1301", -0.06, EntityAttributeModifier.Operation.MULTIPLY_TOTAL)
        .addAttributeModifier(EntityAttributes.GENERIC_ATTACK_SPEED, "0c9a7f51-6f0e-4a8f-9f2b-13a1d20c1302", -0.1, EntityAttributeModifier.Operation.MULTIPLY_TOTAL));

    private HotelEffects() {
    }

    private static final class Shaking extends StatusEffect {
        Shaking() {
            super(StatusEffectCategory.HARMFUL, 0x8C7FA8);
        }

        @Override
        public boolean canApplyUpdateEffect(int duration, int amplifier) {
            return false;
        }
    }

    static void init() {
    }
}
