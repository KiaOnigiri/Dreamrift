package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.guard.Comer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;

/** One of those who come by night for whoever sleeps, or for whatever needs a quiet night. */
public interface NightComer extends Comer {
    /** The colour in which one of them is outlined that is in something solid. */
    int SHADE = 0x9A86F0;

    /** How they get along on foot; null for whoever flies. */
    Stride stride();

    /** How many drops of moonlight are left of them when they are driven off. */
    int light();

    /** Driven off without a blow they are driven off all the same, and leave as much. */
    @Override
    default void leaves() {
        if (this instanceof MobEntity e && !e.isRemoved()) {
            Duty duty = Duty.of(e);
            if (duty != null) {
                duty.fell(e);
            }
            if (e.getWorld() instanceof ServerWorld world) {
                QuietThings.melt(world, e);
            }
            e.discard();
        }
    }

    /**
     * Whether they feel this: a blow, or a shot, of whoever watches or whoever stands guard, and nothing else. What burns, stings, drowns, falls or goes off is of another world than they are; and what does no harm does not
     * so much as make them look up.
     */
    static boolean felt(DamageSource source, float amount) {
        if (source.isOf(DamageTypes.GENERIC_KILL) || source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return true;
        }
        if (amount <= 0.0F || source.isIn(DamageTypeTags.IS_EXPLOSION) || source.isIn(DamageTypeTags.IS_FIRE)) {
            return false;
        }
        return source.getAttacker() instanceof PlayerEntity || ours(source.getAttacker()) || ours(source.getSource())
            || source.getTypeRegistryEntry().getKey().map(k -> k.getValue().getNamespace().equals(Dreamrift.ID)).orElse(false);
    }

    private static boolean ours(Entity e) {
        return e != null && (Guards.is(e) || Registries.ENTITY_TYPE.getId(e.getType()).getNamespace().equals(Dreamrift.ID));
    }

    /** Whether something works on them that goes into the blood: only what the night and the guards have; nothing that anybody brews. */
    static boolean takes(StatusEffectInstance effect, Entity source) {
        net.minecraft.util.Identifier id = Registries.STATUS_EFFECT.getId(effect.getEffectType());
        return source == null || ours(source) || id != null && id.getNamespace().equals(Dreamrift.ID);
    }
}
