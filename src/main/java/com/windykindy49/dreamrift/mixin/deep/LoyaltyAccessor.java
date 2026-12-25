package com.windykindy49.dreamrift.mixin.deep;

import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.projectile.TridentEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Whether a trident comes back, and how fast. */
@Mixin(TridentEntity.class)
public interface LoyaltyAccessor {
    @Accessor("LOYALTY")
    static TrackedData<Byte> dreamrift$loyalty() {
        throw new AssertionError();
    }
}
