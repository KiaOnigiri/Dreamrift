package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.deep.net.DeepNet;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Where a bottle of silence has been broken: for half a minute nothing within a few steps of the place makes a sound, nobody there hears one, and nothing that listens for steps hears any. */
public final class Quiet {
    /** How far it reaches, in blocks, and how long it holds, in ticks. */
    public static int REACHES = 6, HOLDS = 600;
    private static final List<Place> ALL = new ArrayList<>();

    private record Place(RegistryKey<World> world, Vec3d at, long until) {
    }

    private Quiet() {
    }

    static void init() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> ALL.clear());
    }

    public static void broken(ServerWorld world, Vec3d at) {
        ALL.removeIf(p -> p.until <= world.getServer().getTicks());
        ALL.add(new Place(world.getRegistryKey(), at, world.getServer().getTicks() + (long)HOLDS));
        DeepNet.hush(world, at, REACHES, HOLDS);
    }

    /** Whether nothing is heard here. */
    public static boolean at(ServerWorld world, Vec3d at) {
        if (ALL.isEmpty() || at == null) {
            return false;
        }
        long now = world.getServer().getTicks();
        for (Place p : ALL) {
            if (p.until > now && p.world == world.getRegistryKey() && p.at.squaredDistanceTo(at) <= (double)REACHES * REACHES) {
                return true;
            }
        }
        return false;
    }
}
