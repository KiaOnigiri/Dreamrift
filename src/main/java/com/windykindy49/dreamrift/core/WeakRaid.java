package com.windykindy49.dreamrift.core;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.raid.RaiderEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.village.raid.Raid;

/**
 * A seed of nightmare left in the dream of a raid captain. Playing alone, there is no other dreamer to send a nightmare to; the one
 * to send it to is the captain of a patrol, put to sleep by force. He wakes from a bad dream, and the raid that comes of his omen
 * comes weakened: every raider of it has a fifth less of life and comes weak and slow for its first half minute.
 *
 * <p>How it goes: the seed marks the captain; whoever kills a marked captain carries a weak omen; the raid that this player's omen
 * raises is a weak raid, and stays one for as long as it lasts.
 */
public final class WeakRaid {
    /** The mark on a captain whose dream has a seed in it. */
    public static final String SEEDED = "dreamrift.seeded";
    /** How much less of its life a raider of a weak raid has, and for how long it comes weak and slow, in ticks. */
    public static float LESS = 0.2F;
    public static int DAZED = 600;

    private WeakRaid() {
    }

    /** Whether this creature leads a patrol or carries the banner of a raid. */
    public static boolean captain(LivingEntity creature) {
        return creature instanceof RaiderEntity raider && (raider.isPatrolLeader()
            || net.minecraft.item.ItemStack.areEqual(raider.getEquippedStack(net.minecraft.entity.EquipmentSlot.HEAD), Raid.getOminousBanner()));
    }

    public static boolean seeded(LivingEntity creature) {
        return creature.getCommandTags().contains(SEEDED);
    }

    /** In the dream of a captain: the seed takes. False, with a word, if the dreamer of this dream is no captain or has one already. */
    public static boolean seed(ServerPlayerEntity player, Dreamer d) {
        LivingEntity host = d.hostUuid == null ? null : com.windykindy49.dreamrift.plane.Plane.sleeper(player.getServer(), d.hostUuid);
        if (host == null || !captain(host)) {
            player.sendMessage(Text.translatable("message.dreamrift.seed.creature").formatted(Formatting.GRAY), true);
            return false;
        }
        if (seeded(host)) {
            player.sendMessage(Text.translatable("message.dreamrift.seed.captain_has").formatted(Formatting.GRAY), true);
            return false;
        }
        host.addCommandTag(SEEDED);
        player.sendMessage(Text.translatable("message.dreamrift.seed.captain").formatted(Formatting.DARK_PURPLE), false);
        Sonnik.learn(player, "seed");
        return true;
    }

    private static NbtCompound state(MinecraftServer server) {
        return DreamerState.of(server).raids;
    }

    /** Whether this raid was raised by a weak omen. */
    public static boolean weak(ServerWorld world, Raid raid) {
        return raid != null && state(world.getServer()).getBoolean(world.getRegistryKey().getValue() + "#" + raid.getRaidId());
    }

    /** A raid has begun at this player's omen: if the omen was a weak one, so is the raid. */
    public static void raised(ServerPlayerEntity player, Raid raid) {
        Dreamer d = DreamerState.of(player);
        if (raid == null || !d.memory.getBoolean("weak_omen")) {
            return;
        }
        d.memory.remove("weak_omen");
        MinecraftServer server = player.getServer();
        // (the marks of raids long over are swept away as a new one is made)
        NbtCompound s = state(server);
        for (String key : new java.util.ArrayList<>(s.getKeys())) {
            String[] parts = key.split("#");
            ServerWorld world = server.getWorld(net.minecraft.registry.RegistryKey.of(net.minecraft.registry.RegistryKeys.WORLD, new net.minecraft.util.Identifier(parts[0])));
            if (world == null || world.getRaidManager().getRaid(Integer.parseInt(parts[1])) == null) {
                s.remove(key);
            }
        }
        s.putBoolean(player.getServerWorld().getRegistryKey().getValue() + "#" + raid.getRaidId(), true);
        DreamerState.of(server).markDirty();
        player.sendMessage(Text.translatable("message.dreamrift.raid.weak").formatted(Formatting.DARK_PURPLE), false);
    }

    /** A raider joins a raid: one of a weak raid comes with less life, weak and slow. */
    public static void joins(ServerWorld world, Raid raid, RaiderEntity raider) {
        if (!weak(world, raid) || raider.getCommandTags().contains("dreamrift.weak_raider")) {
            return;
        }
        raider.addCommandTag("dreamrift.weak_raider");
        raider.setHealth(Math.max(1.0F, raider.getMaxHealth() * (1.0F - LESS)));
        raider.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, DAZED, 0, false, true, false));
        raider.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, DAZED, 0, false, true, false));
    }

    public static void init() {
        // whoever kills a captain with a seed in his dream carries a weak omen
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (seeded(entity) && captain(entity) && source.getAttacker() instanceof ServerPlayerEntity killer) {
                DreamerState.of(killer).memory.putBoolean("weak_omen", true);
                killer.sendMessage(Text.translatable("message.dreamrift.raid.omen").formatted(Formatting.DARK_PURPLE), true);
            }
        });
    }
}
