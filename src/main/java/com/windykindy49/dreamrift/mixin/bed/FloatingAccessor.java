package com.windykindy49.dreamrift.mixin.bed;

import net.minecraft.server.network.ServerPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** For how long the server has seen what this one rides hang in the air: it puts one out of the game for that, and a paper plane does hang there. */
@Mixin(ServerPlayNetworkHandler.class)
public interface FloatingAccessor {
    @Accessor("vehicleFloatingTicks")
    void dreamrift$vehicleFloats(int ticks);
}
