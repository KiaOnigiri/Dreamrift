package com.windykindy49.dreamrift.mixin;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** What sits on somebody's shoulder: the game lets it down only when it sees fit, and never within a second of its having got up there. */
@Mixin(PlayerEntity.class)
public interface ShoulderAccessor {
    @Invoker("dropShoulderEntity")
    void dreamrift$letsDown(NbtCompound who);

    @Invoker("setShoulderEntityLeft")
    void dreamrift$left(NbtCompound who);

    @Invoker("setShoulderEntityRight")
    void dreamrift$right(NbtCompound who);
}
