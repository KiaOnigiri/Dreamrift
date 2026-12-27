package com.windykindy49.dreamrift.guard.watch;

import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.server.network.ServerPlayerEntity;

/** For the pictures: what of the guards is nobody's business outside their own room. Never shipped. */
public final class WatchDoor {
    private WatchDoor() {
    }

    public static void raise(ServerPlayerEntity p, ArmorStandEntity stand) {
        HollowGuardEntity.raise(p, stand, p.getMainHandStack());
    }

    public static void minds(HollowGuardEntity g, boolean strangers) {
        g.shown(strangers ? 1 : 0, -1);
    }

    public static void hushed(HollowGuardEntity g, boolean on) {
        g.shown(on ? 2 : 3, -1);
    }

    public static void state(HollowGuardEntity g, int state) {
        g.shown(-1, state);
    }
}
