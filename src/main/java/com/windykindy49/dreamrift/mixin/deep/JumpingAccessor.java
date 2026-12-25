package com.windykindy49.dreamrift.mixin.deep;

import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Whether one holds the jump: in the bell that is the way up. */
@Mixin(LivingEntity.class)
public interface JumpingAccessor {
    @Accessor("jumping")
    boolean dreamrift$jumping();
}
