package com.windykindy49.dreamrift.plane;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Gaze;
import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.entity.EchoEntity;
import com.windykindy49.dreamrift.registry.ModEntities;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;

/**
 * Echoes: whoever is awake in the waking world shows on the common plane as a pale shape at the place where they stand. A walker sees
 * the echoes of the world their own body lies in, players from further off than creatures, and of creatures only the nearest.
 */
public final class Echoes {
    public static double PLAYERS = 64.0, CREATURES = 28.0;
    public static int MOST = 14;
    private static final Map<UUID, EchoEntity> CAST = new HashMap<>();

    private Echoes() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(Echoes::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> CAST.clear());
    }

    private static void tick(MinecraftServer server) {
        ServerWorld plane = Plane.world(server);
        if (plane == null || server.getTicks() % 10 != 5) {
            return;
        }
        CAST.values().removeIf(e -> e.isRemoved());
        for (ServerPlayerEntity walker : plane.getPlayers()) {
            Dreamer d = DreamerState.of(walker);
            ServerWorld below = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(d.bodyWorld)));
            if (!SleepManager.isAsleep(walker) || below == null) {
                continue;
            }
            List<LivingEntity> casters = new ArrayList<>();
            for (ServerPlayerEntity p : below.getPlayers()) {
                if (!SleepManager.isAsleep(p) && !p.isSpectator() && !Gaze.looking(p) && p.isAlive()) {
                    double dx = p.getX() - walker.getX(), dz = p.getZ() - walker.getZ();
                    if (dx * dx + dz * dz < PLAYERS * PLAYERS) {
                        casters.add(p);
                    }
                }
            }
            Box near = new Box(walker.getX() - CREATURES, below.getBottomY(), walker.getZ() - CREATURES, walker.getX() + CREATURES, below.getTopY(), walker.getZ() + CREATURES);
            List<LivingEntity> creatures = below.getEntitiesByClass(LivingEntity.class, near, e -> e.isAlive() && !(e instanceof ServerPlayerEntity) && !(e instanceof ArmorStandEntity) && !Slumber.sleeps(e));
            creatures.sort((a, b) -> Double.compare(flat(a, walker), flat(b, walker)));
            casters.addAll(creatures.subList(0, Math.min(MOST, creatures.size())));
            boolean seen = false;
            for (LivingEntity caster : casters) {
                EchoEntity echo = CAST.get(caster.getUuid());
                double y = PlaneField.level(caster.getBlockX(), caster.getBlockZ()) + 1.0;
                if (echo == null) {
                    if (!Ground.lies(plane, caster.getBlockX() >> 4, caster.getBlockZ() >> 4)) {
                        continue;
                    }
                    echo = ModEntities.ECHO.create(plane);
                    echo.refreshPositionAndAngles(caster.getX(), y, caster.getZ(), 0.0F, 0.0F);
                    echo.follow(caster.getX(), y, caster.getZ(), caster.getHeight());
                    plane.spawnEntity(echo);
                    CAST.put(caster.getUuid(), echo);
                } else {
                    echo.follow(caster.getX(), y, caster.getZ(), caster.getHeight());
                }
                seen |= echo.squaredDistanceTo(walker) < 24.0 * 24.0;
            }
            if (seen) {
                Sonnik.learn(walker, "echoes");
            }
        }
    }

    private static double flat(LivingEntity e, ServerPlayerEntity walker) {
        double dx = e.getX() - walker.getX(), dz = e.getZ() - walker.getZ();
        return dx * dx + dz * dz;
    }

    /** The echo this one casts on the plane now, if any. */
    public static EchoEntity of(UUID caster) {
        EchoEntity echo = CAST.get(caster);
        return echo == null || echo.isRemoved() ? null : echo;
    }
}
