package com.windykindy49.dreamrift.mixin.deep;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.windykindy49.dreamrift.deep.vigil.Murmur;
import net.minecraft.world.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** For one night the moon may be as somebody asked for it: over every world that counts its days with the first, and for whoever asks how it stands. */
@Mixin(DimensionType.class)
public abstract class MoonMixin {
    @ModifyReturnValue(method = "getMoonPhase", at = @At("RETURN"))
    private int dreamrift$askedFor(int phase, long time) {
        int asked = Murmur.phase(time);
        return asked < 0 ? phase : asked;
    }
}
