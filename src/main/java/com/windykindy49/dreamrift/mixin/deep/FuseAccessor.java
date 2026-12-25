package com.windykindy49.dreamrift.mixin.deep;

import net.minecraft.entity.mob.CreeperEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(CreeperEntity.class)
public interface FuseAccessor {
    @Accessor("currentFuseTime")
    void dreamrift$fuse(int ticks);

    @Accessor("currentFuseTime")
    int dreamrift$fuse();
}
