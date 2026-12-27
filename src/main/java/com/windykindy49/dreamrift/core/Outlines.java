package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.entity.NightmareEntity;
import com.windykindy49.dreamrift.entity.ShadeEntity;
import com.windykindy49.dreamrift.net.Net;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModParticles;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

/**
 * What some see through walls. One who has dream sight sees every sleeper within 24 blocks in the waking world, and whether their sleep is calm;
 * a Lucid dreamer sees in their own dream the shades, the guests and the edge of the dream. The outlines are shown to that player alone.
 */
public final class Outlines {
    /** How long a stranger is in a dream before its dreamer sees them through walls, without the star that shows them at once. */
    public static int SEEN_AFTER = 400;
    public static final int CALM = 0xFFD966, TROUBLED = 0xD6453F, GUEST = 0x9DB7E8, SHADE = 0x8F1F2A;
    public static double SIGHT = 24.0;

    private Outlines() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 20 != 0) {
                return;
            }
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                List<Integer> ids = new ArrayList<>(), colors = new ArrayList<>();
                ServerWorld world = player.getServerWorld();
                if (DreamWorld.isDreamWorld(world)) {
                    Dreamer d = DreamerState.peek(server, player.getUuid());
                    if (d == null || !d.asleep) {
                        continue;
                    }
                    if (!SleepManager.lucid(player, d)) {
                        // in one's own dream whoever came unasked is seen through walls, Lucid or not: after they have been in it a while,
                        // or from the moment they come in by one who has the second star of the Guardian
                        if (d.hostType.isEmpty() && d.guestOf == null && !d.away) {
                            long now = server.getOverworld().getTime();
                            for (ServerPlayerEntity other : world.getPlayers()) {
                                Dreamer od = DreamerState.peek(server, other.getUuid());
                                if (od != null && od.asleep && od.intruder && player.getUuid().equals(od.guestOf)
                                    && (Stars.has(d, "guardian", 2) || now - od.arrivedAt >= SEEN_AFTER)) {
                                    ids.add(other.getId());
                                    colors.add(TROUBLED);
                                }
                            }
                            com.windykindy49.dreamrift.entity.UninvitedEntity uninvited = Uninvited.walker(player.getUuid());
                            if (uninvited != null && uninvited.getWorld() == world && (Stars.has(d, "guardian", 2) || uninvited.age >= SEEN_AFTER)) {
                                ids.add(uninvited.getId());
                                colors.add(TROUBLED);
                            }
                            com.windykindy49.dreamrift.guard.watch.Owls.outlines(player, ids, colors);
                            if (!ids.isEmpty()) {
                                Net.outline(player, ids, colors);
                            }
                        }
                        continue;
                    }
                    BlockPos o = DreamWorld.origin(d.plot);
                    for (Entity e : world.getOtherEntities(player, new Box(o).expand(DreamWorld.EDGE + 12, 90.0, DreamWorld.EDGE + 12),
                        e -> e instanceof ShadeEntity || e instanceof NightmareEntity || e instanceof ServerPlayerEntity
                            || e instanceof com.windykindy49.dreamrift.entity.UninvitedEntity)) {
                        ids.add(e.getId());
                        colors.add(e instanceof ServerPlayerEntity ? GUEST : e instanceof com.windykindy49.dreamrift.entity.UninvitedEntity ? TROUBLED : SHADE);
                    }
                    // the edge of the dream shows where one comes near it
                    double dx = player.getX() - (o.getX() + 0.5), dz = player.getZ() - (o.getZ() + 0.5);
                    double far = Math.sqrt(dx * dx + dz * dz);
                    if (far > DreamWorld.EDGE - 14) {
                        double a = Math.atan2(dz, dx);
                        for (int i = -8; i <= 8; i++) {
                            double b = a + i * 0.045;
                            for (int h = 0; h < 3; h++) {
                                world.spawnParticles(player, ModParticles.EDGE_SHARD, true, o.getX() + 0.5 + Math.cos(b) * DreamWorld.EDGE, player.getY() + h * 1.4 - 0.5 + world.random.nextDouble(),
                                    o.getZ() + 0.5 + Math.sin(b) * DreamWorld.EDGE, 1, 0.0, 0.0, 0.0, 0.0);
                            }
                        }
                    }
                } else if (player.hasStatusEffect(ModEffects.DREAM_SIGHT)) {
                    for (Entity e : world.getOtherEntities(player, player.getBoundingBox().expand(SIGHT), Slumber::sleeps)) {
                        ids.add(e.getId());
                        colors.add(troubled(e) ? TROUBLED : CALM);
                    }
                    // seepage shows too: a pillar of sparks over every headboard that dreams have soaked
                    for (BlockPos p : BlockPos.iterate(player.getBlockPos().add(-16, -6, -16), player.getBlockPos().add(16, 6, 16))) {
                        if (world.getBlockState(p).isOf(com.windykindy49.dreamrift.registry.ModBlocks.DREAMER_HEADBOARD)) {
                            int level = Seepage.dreams(world, p), stains = Seepage.stains(world, p);
                            if (level >= Seepage.LIGHT) {
                                world.spawnParticles(player, ModParticles.DREAM_DUST, true, p.getX() + 0.5, p.getY() + 2.5, p.getZ() + 0.5, level * 2, 0.15, 1.5, 0.15, 0.0);
                            }
                            if (stains > 0) {
                                world.spawnParticles(player, ModParticles.NIGHTMARE_DUST, true, p.getX() + 0.5, p.getY() + 2.5, p.getZ() + 0.5, stains * 4, 0.15, 1.5, 0.15, 0.0);
                            }
                        }
                    }
                } else if (!com.windykindy49.dreamrift.forge.ForgeEffects.sees(player) && !com.windykindy49.dreamrift.guard.watch.Owls.sees(player)) {
                    continue;
                }
                com.windykindy49.dreamrift.forge.ForgeEffects.outlines(player, ids, colors, CALM, TROUBLED);
                com.windykindy49.dreamrift.guard.watch.Owls.outlines(player, ids, colors);
                Net.outline(player, ids, colors);
            }
        });
    }

    /** Whether the sleep of this sleeper is a bad one. */
    public static boolean troubled(Entity e) {
        if (e instanceof LivingEntity living && living.hasStatusEffect(ModEffects.BAD_DREAM)) {
            return true;
        }
        if (e instanceof com.windykindy49.dreamrift.entity.SleepingBodyEntity body && body.getOwner() != null) {
            Dreamer d = DreamerState.peek(e.getServer(), body.getOwner());
            return d != null && !d.nightmare.isEmpty();
        }
        return e instanceof MobEntity mob && Healing.troubled(mob);
    }
}
