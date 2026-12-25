package com.windykindy49.dreamrift.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * What happened to a dreamer since they last woke. The three brightest events come into the next dream, each once.
 * Only players who have already slept by a headboard are watched.
 */
public final class DayDiary {
    public static final String KILLED_BY = "killed_by", NEAR_DEATH = "near_death", FALL = "fall", ORE = "ore", OTHER_WORLD = "other_world", STORM = "storm",
        KILLED_BY_PLAYER = "killed_by_player", LOST_IN_DARK = "lost_in_dark", TRADED = "traded", BUILT = "built", TAMED = "tamed", VICTORY = "victory";
    private static final java.util.Map<java.util.UUID, int[]> COUNTS = new java.util.HashMap<>();
    public static int PER_DREAM = 3;

    private DayDiary() {
    }

    public static void init() {
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof ServerPlayerEntity player && !DreamWorld.isDreamWorld(player.getWorld())) {
                Entity by = source.getAttacker();
                if (by instanceof ServerPlayerEntity) {
                    note(player, KILLED_BY_PLAYER, "", 100);
                } else if (by != null) {
                    note(player, KILLED_BY, Registries.ENTITY_TYPE.getId(by.getType()).toString(), 100);
                } else if (source.isOf(DamageTypes.FALL)) {
                    note(player, FALL, "", 70);
                }
            }
        });
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (entity instanceof ServerPlayerEntity player && !DreamWorld.isDreamWorld(player.getWorld()) && source.isOf(DamageTypes.FALL) && amount >= 6.0F) {
                note(player, FALL, "", 60);
            }
            return true;
        });
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, be) -> {
            if (player instanceof ServerPlayerEntity sp && !DreamWorld.isDreamWorld(world)
                && (state.isIn(BlockTags.DIAMOND_ORES) || state.isIn(BlockTags.EMERALD_ORES) || state.isOf(net.minecraft.block.Blocks.ANCIENT_DEBRIS))) {
                note(sp, ORE, Registries.BLOCK.getId(state.getBlock()).toString(), 50);
            }
        });
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, from, to) -> {
            if (to.getRegistryKey() == World.NETHER || to.getRegistryKey() == World.END) {
                note(player, OTHER_WORLD, to.getRegistryKey().getValue().toString(), 40);
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 40 != 0) {
                return;
            }
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                if (!player.isAlive() || DreamWorld.isDreamWorld(player.getWorld()) || com.windykindy49.dreamrift.deep.Deep.is(player.getWorld())) {
                    continue;
                }
                if (player.getHealth() <= 2.0F) {
                    note(player, NEAR_DEATH, "", 80);
                }
                BlockPos at = player.getBlockPos();
                // a long while underground with no light at all is a day spent lost in the dark
                int[] c = COUNTS.computeIfAbsent(player.getUuid(), k -> new int[2]);
                if (player.getWorld().getLightLevel(at) == 0 && !player.getWorld().isSkyVisible(at) && at.getY() < player.getWorld().getSeaLevel() - 8) {
                    c[0] += 40;
                    if (c[0] >= 2400) {
                        c[0] = 0;
                        note(player, LOST_IN_DARK, "", 55);
                    }
                } else if (c[0] > 0) {
                    c[0] -= 20;
                }
                if (player.getWorld().isThundering() && player.getWorld().isSkyVisible(at) && player.getWorld().hasRain(at)) {
                    note(player, STORM, "", 20);
                }
            }
        });
    }

    /** Writes an event down; an event of the same kind and subject is kept once, with the greater weight. */
    public static void note(ServerPlayerEntity player, String type, String data, int weight) {
        Dreamer d = DreamerState.peek(player.getServer(), player.getUuid());
        if (d == null || !d.awakened) {
            return;
        }
        for (NbtCompound e : d.diary) {
            if (e.getString("type").equals(type) && e.getString("data").equals(data)) {
                e.putInt("weight", Math.max(weight, e.getInt("weight")));
                return;
            }
        }
        NbtCompound e = new NbtCompound();
        e.putString("type", type);
        e.putString("data", data);
        e.putInt("weight", weight);
        d.diary.add(e);
        DreamerState.of(player.getServer()).markDirty();
    }

    /** Takes the brightest events out of the diary; what is left is forgotten, the day is over. */
    public static List<NbtCompound> take(Dreamer d) {
        List<NbtCompound> all = new ArrayList<>(d.diary);
        // (an event described by data that the data no longer describes brings nothing, and does not take the place of one that would)
        all.removeIf(e -> e.getString("type").equals(DiaryEvents.TYPE) && DiaryEvents.get(e.getString("data")) == null);
        all.sort(Comparator.comparingInt((NbtCompound e) -> e.getInt("weight")).reversed());
        d.diary.clear();
        return all.size() > PER_DREAM ? new ArrayList<>(all.subList(0, PER_DREAM)) : all;
    }

    public static EntityType<?> mob(NbtCompound event) {
        return EntityType.get(event.getString("data")).orElse(EntityType.ZOMBIE);
    }
}
