package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.DevWakingDoor;
import net.minecraft.server.MinecraftServer;

/** Broad daylight, and where the ground is. */
final class DevWakingDoorDay {
    private DevWakingDoorDay() {
    }

    static void day(MinecraftServer server) {
        server.getOverworld().setTimeOfDay(server.getOverworld().getTimeOfDay() / 24000L * 24000L + 25000L);
    }

    static int ground() {
        return DevWakingDoor.ground();
    }
}
