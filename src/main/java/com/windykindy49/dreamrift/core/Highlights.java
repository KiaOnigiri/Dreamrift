package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.registry.ModParticles;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

/** Things a dream has pointed out in the waking world: they glimmer for the one who dreamt of them, and only till the mark runs out. */
public final class Highlights {
    private record Mark(String world, BlockPos pos, long until, boolean dark) {
    }

    private static final Map<UUID, List<Mark>> MARKS = new HashMap<>();

    private Highlights() {
    }

    public static void add(ServerPlayerEntity player, ServerWorld world, BlockPos pos, int ticks, boolean dark) {
        MARKS.computeIfAbsent(player.getUuid(), k -> new ArrayList<>()).add(new Mark(world.getRegistryKey().getValue().toString(), pos.toImmutable(), world.getTime() + ticks, dark));
    }

    public static int count(ServerPlayerEntity player) {
        List<Mark> marks = MARKS.get(player.getUuid());
        return marks == null ? 0 : marks.size();
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 20 != 0 || MARKS.isEmpty()) {
                return;
            }
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                List<Mark> marks = MARKS.get(player.getUuid());
                if (marks == null) {
                    continue;
                }
                ServerWorld world = player.getServerWorld();
                String here = world.getRegistryKey().getValue().toString();
                long now = world.getTime();
                marks.removeIf(m -> m.world.equals(here) && m.until < now);
                for (Mark m : marks) {
                    if (m.world.equals(here) && m.pos.getSquaredDistance(player.getBlockPos()) < 48.0 * 48.0) {
                        world.spawnParticles(player, m.dark ? ModParticles.NIGHTMARE_DUST : ModParticles.DREAM_DUST, true, m.pos.getX() + 0.5, m.pos.getY() + 0.6, m.pos.getZ() + 0.5, 6, 0.3, 0.4, 0.3, 0.0);
                    }
                }
                if (marks.isEmpty()) {
                    MARKS.remove(player.getUuid());
                }
            }
        });
    }
}
