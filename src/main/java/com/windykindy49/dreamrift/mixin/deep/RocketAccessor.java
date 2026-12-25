package com.windykindy49.dreamrift.mixin.deep;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(FireworkRocketEntity.class)
public interface RocketAccessor {
    @Accessor("shooter")
    LivingEntity dreamrift$carries();
}
