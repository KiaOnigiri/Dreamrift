package com.windykindy49.dreamrift.registry;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** The effects of the mod. What each one does lives where it is used; here they only get their names, colours and attribute changes. */
public final class ModEffects {
    /** Slows, blurs the edges of the screen; a second dose puts the bearer to sleep. */
    public static final StatusEffect DROWSINESS = add("drowsiness", new Plain(StatusEffectCategory.HARMFUL, 0x9C8FD6)
        .addAttributeModifier(EntityAttributes.GENERIC_MOVEMENT_SPEED, "5b0f0a52-3c59-4c9c-9d57-0d2f0b6e8a01", -0.2, EntityAttributeModifier.Operation.MULTIPLY_TOTAL)
        .addAttributeModifier(EntityAttributes.GENERIC_ATTACK_SPEED, "5b0f0a52-3c59-4c9c-9d57-0d2f0b6e8a02", -0.15, EntityAttributeModifier.Operation.MULTIPLY_TOTAL));
    /** A creature that sleeps: it does not move, does not see, and wakes from damage. */
    public static final StatusEffect SLEEP = add("sleep", new Plain(StatusEffectCategory.HARMFUL, 0x4B3F8F)
        .addAttributeModifier(EntityAttributes.GENERIC_MOVEMENT_SPEED, "5b0f0a52-3c59-4c9c-9d57-0d2f0b6e8a03", -1.0, EntityAttributeModifier.Operation.MULTIPLY_TOTAL));
    /** Cannot be put to sleep; drowsiness for ten seconds when it runs out. */
    public static final StatusEffect VIGOR = add("vigor", new Plain(StatusEffectCategory.BENEFICIAL, 0xE8B34A));
    /** Cannot fall asleep or enter a dream, slight weakness. */
    public static final StatusEffect WEARINESS = add("weariness", new Plain(StatusEffectCategory.HARMFUL, 0x6B6B78)
        .addAttributeModifier(EntityAttributes.GENERIC_ATTACK_DAMAGE, "5b0f0a52-3c59-4c9c-9d57-0d2f0b6e8a04", -1.0, EntityAttributeModifier.Operation.ADDITION));

    /** Neither noise nor an alarm clock wakes the bearer, only harm; more dreams are gathered in such a sleep. */
    public static final StatusEffect DEEP_SLEEP = add("deep_sleep", new Plain(StatusEffectCategory.NEUTRAL, 0x2B2466));
    /** In a dream: flight, and guests and memories seen through walls. What the Lucid always have, for a while. */
    public static final StatusEffect LUCIDITY = add("lucidity", new Plain(StatusEffectCategory.BENEFICIAL, 0xFFE08A));
    /** The next dream will be a nightmare. Until then, weakness. */
    public static final StatusEffect BAD_DREAM = add("bad_dream", new Plain(StatusEffectCategory.HARMFUL, 0x5A0F1C)
        .addAttributeModifier(EntityAttributes.GENERIC_ATTACK_DAMAGE, "5b0f0a52-3c59-4c9c-9d57-0d2f0b6e8a05", -1.0, EntityAttributeModifier.Operation.ADDITION));
    /** The sleeping body gets up and wanders. It opens wooden doors, not iron ones. */
    public static final StatusEffect SLEEPWALKING = add("sleepwalking", new Plain(StatusEffectCategory.HARMFUL, 0x8FA3B8));
    /** In the waking world every sleeper within 24 blocks is seen through walls, and whether their sleep is calm. */
    public static final StatusEffect DREAM_SIGHT = add("dream_sight", new Plain(StatusEffectCategory.BENEFICIAL, 0xC7A6FF));
    /** Steps and deeds wake no sleeper and set off no alarm clock. */
    public static final StatusEffect QUIET_STEP = add("quiet_step", new Plain(StatusEffectCategory.BENEFICIAL, 0xDDE6EE));
    /** A dose of sleep: drunk, it lays the drinker down at once; thrown, it works like a handful of sleepy sand. Never stays on anyone. */
    public static final StatusEffect DOSE_OF_SLEEP = add("dose_of_sleep", new Dose(0x4B3F8F, false));
    public static final StatusEffect DOSE_OF_DEEP_SLEEP = add("dose_of_deep_sleep", new Dose(0x2B2466, true));

    /** Morning gift: woke rested. Digs and strikes faster, till noon. */
    public static final StatusEffect RESTED = add("rested", new Gift(0xFFE08A, net.minecraft.entity.effect.StatusEffects.HASTE)
        .addAttributeModifier(EntityAttributes.GENERIC_ATTACK_SPEED, "5b0f0a52-3c59-4c9c-9d57-0d2f0b6e8a06", 0.1, EntityAttributeModifier.Operation.MULTIPLY_TOTAL));
    /** Morning gift: beat a nightmare. Takes less harm, till noon. */
    public static final StatusEffect FEARLESS = add("fearless", new Gift(0xC98B52, net.minecraft.entity.effect.StatusEffects.RESISTANCE));
    /** Morning gift: saw something new in the dream. A quarter more experience, till noon. */
    /** Weight runs the other way: only in a dream within a dream. */
    public static final StatusEffect INVERSION = add("inversion", new Plain(StatusEffectCategory.NEUTRAL, 0x7FE0C8));
    public static final StatusEffect INSPIRATION = add("inspiration", new Gift(0x9DB7E8, null));

    private ModEffects() {
    }

    private static StatusEffect add(String name, StatusEffect effect) {
        return Registry.register(Registries.STATUS_EFFECT, Dreamrift.id(name), effect);
    }

    public static void init() {
    }

    /** A morning gift: it carries an ordinary effect along with it, hidden, for as long as it lasts. */
    private static final class Gift extends StatusEffect {
        private final StatusEffect carried;

        Gift(int color, StatusEffect carried) {
            super(StatusEffectCategory.BENEFICIAL, color);
            this.carried = carried;
        }

        @Override
        public boolean canApplyUpdateEffect(int duration, int amplifier) {
            return this.carried != null && duration % 40 == 0;
        }

        @Override
        public void applyUpdateEffect(net.minecraft.entity.LivingEntity entity, int amplifier) {
            if (!entity.getWorld().isClient()) {
                entity.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(this.carried, 60, 0, true, false, false));
            }
        }
    }

    private static final class Dose extends StatusEffect {
        private final boolean deep;

        Dose(int color, boolean deep) {
            super(StatusEffectCategory.NEUTRAL, color);
            this.deep = deep;
        }

        @Override
        public boolean isInstant() {
            return true;
        }

        @Override
        public void applyInstantEffect(net.minecraft.entity.Entity source, net.minecraft.entity.Entity attacker, net.minecraft.entity.LivingEntity target, int amplifier, double proximity) {
            boolean byOther = target instanceof net.minecraft.server.network.ServerPlayerEntity && attacker instanceof net.minecraft.server.network.ServerPlayerEntity && attacker != target;
            if (!target.getWorld().isClient() && !(byOther && com.windykindy49.dreamrift.core.Rules.is(com.windykindy49.dreamrift.core.Rules.Row.SLEEP, "no"))) {
                com.windykindy49.dreamrift.core.Slumber.dose(target, source == target || source == null, this.deep);
            }
        }

        @Override
        public void applyUpdateEffect(net.minecraft.entity.LivingEntity entity, int amplifier) {
            this.applyInstantEffect(entity, entity, entity, amplifier, 1.0);
        }
    }

    private static final class Plain extends StatusEffect {
        Plain(StatusEffectCategory category, int color) {
            super(category, color);
        }
    }
}
