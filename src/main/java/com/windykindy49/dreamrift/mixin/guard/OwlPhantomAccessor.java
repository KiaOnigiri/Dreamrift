package com.windykindy49.dreamrift.mixin.guard;

import net.minecraft.entity.mob.PhantomEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Where a phantom flies, and round what it flies. */
@Mixin(PhantomEntity.class)
public interface OwlPhantomAccessor {
    @Accessor("circlingCenter")
    void dreamrift$circle(BlockPos middle);

    @Accessor("targetPosition")
    void dreamrift$heads(Vec3d to);
}
