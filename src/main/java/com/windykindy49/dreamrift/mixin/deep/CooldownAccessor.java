package com.windykindy49.dreamrift.mixin.deep;

import net.minecraft.server.network.ServerItemCooldownManager;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ServerItemCooldownManager.class)
public interface CooldownAccessor {
    @Accessor("player")
    ServerPlayerEntity dreamrift$player();
}
