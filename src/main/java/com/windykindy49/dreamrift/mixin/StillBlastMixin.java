package com.windykindy49.dreamrift.mixin;

import com.windykindy49.dreamrift.guard.Still;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Nothing is blown up where everything stands still. */
@Mixin(Explosion.class)
public abstract class StillBlastMixin {
    @Shadow
    @Final
    private World world;
    @Shadow
    @Final
    private ObjectArrayList<BlockPos> affectedBlocks;

    @Inject(method = "collectBlocksAndDamageEntities", at = @At("TAIL"))
    private void dreamrift$still(CallbackInfo ci) {
        this.affectedBlocks.removeIf(p -> Still.is(this.world, p));
    }
}
