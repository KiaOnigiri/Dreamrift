package com.windykindy49.dreamrift.mixin.dev;

import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Only in the self-test: how long a tick of the server lasts, -Ddreamrift.selftest.pace=<ms>. The steps of a sitting count ticks, so a shorter tick is a shorter sitting. */
@Mixin(MinecraftServer.class)
public class PaceMixin {
    @ModifyConstant(method = "runServer", constant = @Constant(longValue = 50L))
    private long dreamrift$pace(long usual) {
        // (asked every time: a film goes slowly only where it is looked at)
        return Math.max(1L, Long.getLong("dreamrift.selftest.pace", 50L));
    }
}
