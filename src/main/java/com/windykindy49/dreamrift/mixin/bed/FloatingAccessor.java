package com.windykindy49.dreamrift.mixin.bed;

import net.minecraft.server.network.ServerPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** For how long the server has seen one hang in the air, or what one rides: it puts one out of the game for that, and a paper plane does hang there, and whoever has a bent pin in the ceiling. */
@Mixin(ServerPlayNetworkHandler.class)
public interface FloatingAccessor {
    @Accessor("vehicleFloatingTicks")
    void dreamrift$vehicleFloats(int ticks);

    @Accessor("floatingTicks")
    void dreamrift$floats(int ticks);
}
