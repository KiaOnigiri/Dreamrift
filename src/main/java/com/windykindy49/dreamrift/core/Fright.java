package com.windykindy49.dreamrift.core;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.ai.NoPenaltyTargeting;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.Vec3d;

/** Something has been frightened. As long as that lasts it is after nobody, and wants nothing but to be farther off from whatever it was. */
public final class Fright {
    private static final Map<HostileEntity, Of> HAS = new HashMap<>();

    private record Of(Vec3d at, double far, int till) {
    }

    private Fright() {
    }

    /** For so many ticks this one gets away from here, till it is as far as that off. */
    public static void take(HostileEntity m, Vec3d at, double far, int ticks) {
        HAS.put(m, new Of(at, far, m.getServer().getTicks() + ticks));
        forgets(m);
        runs(m, at);
    }

    public static boolean has(HostileEntity m) {
        return HAS.containsKey(m);
    }

    private static void forgets(HostileEntity m) {
        if (m.getTarget() != null) {
            m.setTarget(null);
        }
        m.setAttacker(null);
    }

    /** Of a few places that lie away from it, the farthest: a single one may be no more than a step off. */
    private static void runs(HostileEntity m, Vec3d at) {
        Vec3d best = null;
        double far = m.squaredDistanceTo(at);
        for (int i = 0; i < 5; i++) {
            Vec3d to = NoPenaltyTargeting.findFrom(m, 14, 7, at);
            if (to != null && to.squaredDistanceTo(at) > far) {
                far = to.squaredDistanceTo(at);
                best = to;
            }
        }
        if (best != null) {
            m.getNavigation().startMovingTo(best.x, best.y, best.z, 1.3);
        }
    }

    private static void tick(MinecraftServer server) {
        // (each tick: between two of these words it would remember whom it was after)
        for (Iterator<Map.Entry<HostileEntity, Of>> it = HAS.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<HostileEntity, Of> e = it.next();
            HostileEntity m = e.getKey();
            Of of = e.getValue();
            if (!m.isAlive() || m.isRemoved() || server.getTicks() > of.till) {
                it.remove();
                continue;
            }
            forgets(m);
            if (m.getNavigation().isIdle() && (server.getTicks() + m.getId()) % 5 == 0 && m.squaredDistanceTo(of.at) < of.far * of.far) {
                runs(m, of.at);
            }
        }
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(Fright::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> HAS.clear());
    }
}
