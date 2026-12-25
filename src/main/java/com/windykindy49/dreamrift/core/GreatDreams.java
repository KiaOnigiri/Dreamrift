package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.item.DreamEssenceItem;
import com.windykindy49.dreamrift.registry.ModEffects;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.ElderGuardianEntity;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

/**
 * The dreams of the great: there is one of each in the world. The Elder Guardian dreams of a drowned temple where water does not choke but pulls down.
 * The Warden's dream is come to on a quiet step, and there is neither light nor sound in it. The dragon's egg dreams of flying over the End.
 * Each gives an essence found nowhere else.
 */
public final class GreatDreams {
    public static final String GUARDIAN = "guardian", WARDEN = "warden", EGG = "egg";

    private GreatDreams() {
    }

    /** Which of the great this sleeper is, or null. */
    public static String of(Entity host) {
        return host instanceof ElderGuardianEntity ? GUARDIAN : host instanceof WardenEntity ? WARDEN : null;
    }

    public static String template(String great) {
        return "great_" + great;
    }

    public static String mob(String great) {
        return great.equals(GUARDIAN) ? "minecraft:elder_guardian" : great.equals(WARDEN) ? "minecraft:warden" : "minecraft:ender_dragon";
    }

    /** The essence lies at the far end of the dream, for one who has not taken it before. */
    static void furnish(DreamWorld.Plan plan, ServerPlayerEntity player, Dreamer d, BlockPos far) {
        if (d.great == null || d.great.isEmpty()) {
            return;
        }
        if (!d.known.contains("great." + d.great)) {
            ItemEntity lying = new ItemEntity(plan.world, far.getX() + 0.5, far.getY() + 0.4, far.getZ() + 0.5, DreamEssenceItem.of(mob(d.great)), 0.0, 0.0, 0.0);
            lying.setNeverDespawn();
            lying.setPickupDelay(10);
            plan.world.spawnEntity(lying);
        }
        player.sendMessage(Text.translatable("message.dreamrift.great." + d.great), false);
        Sonnik.learn(player, "great");
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                Dreamer d = DreamerState.peek(server, player.getUuid());
                if (d == null || !d.asleep || d.great == null || d.great.isEmpty() || !SleepManager.isDreaming(player)) {
                    continue;
                }
                if (d.great.equals(GUARDIAN)) {
                    // water there does not choke, but it pulls down
                    if (server.getTicks() % 40 == 0) {
                        player.addStatusEffect(new StatusEffectInstance(StatusEffects.WATER_BREATHING, 100, 0, true, false, false));
                    }
                    if (player.isTouchingWater() && !player.isOnGround()) {
                        player.setVelocity(player.getVelocity().add(0.0, -0.035, 0.0));
                        player.velocityModified = true;
                    }
                } else if (d.great.equals(WARDEN) && server.getTicks() % 40 == 0) {
                    // (for whoever is not afraid of the dark any more it comes and goes)
                    if (!com.windykindy49.dreamrift.bed.Badges.has(player, 5) || server.getTicks() % 240 == 0) {
                        player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, com.windykindy49.dreamrift.bed.Badges.has(player, 5) ? 240 : 120, 0, true, false, false));
                    }
                    player.addStatusEffect(new StatusEffectInstance(ModEffects.QUIET_STEP, 120, 0, true, false, false));
                }
            }
        });
    }
}
