package com.windykindy49.dreamrift;

import java.util.function.BooleanSupplier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

/** Lets the checks of the chapter of false awakenings, which live beside its code, into the frame of the self-test. */
public final class DevWakingDoor {
    private DevWakingDoor() {
    }

    public static void after(int ticks, Runnable run) {
        DevSelfTest.after(ticks, run);
    }

    public static void check(String name, BooleanSupplier ok) {
        DevSelfTest.check(name, ok);
    }

    public static ServerPlayerEntity player() {
        return DevSelfTest.p;
    }

    public static ServerPlayerEntity fake(MinecraftServer server, String name) {
        return DevSelfTest.fake(server, name);
    }

    public static ServerWorld overworld() {
        return DevSelfTest.ow;
    }

    public static int ground() {
        return DevSelfTest.Y;
    }

    public static void night() {
        DevSelfTest.night();
    }

    public static void note(String words) {
        Dreamrift.LOG.info("SELFTEST note: " + words);
    }

    static void shots() {
        com.windykindy49.dreamrift.waking.DevWakingShots.init();
    }

    static void script(MinecraftServer server, java.util.Set<String> skip) {
        com.windykindy49.dreamrift.waking.DevWaking.script(server, skip);
    }
}
