package com.windykindy49.dreamrift.mixin.deep;

import com.windykindy49.dreamrift.deep.wakeful.Works;
import com.windykindy49.dreamrift.guard.strange.ScarecrowEntity;
import net.minecraft.block.BlockState;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Whoever carries a hoe that has turned many fields does not trample any; and nobody tramples one that a scarecrow keeps. */
@Mixin(FarmlandBlock.class)
public abstract class WakeFieldMixin {
    @Inject(method = "setToDirt(Lnet/minecraft/entity/Entity;Lnet/minecraft/block/BlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)V", at = @At("HEAD"), cancellable = true)
    private static void dreamrift$lightly(Entity who, BlockState state, World world, BlockPos pos, CallbackInfo ci) {
        if (Works.lightly(who) || who != null && ScarecrowEntity.keeps(world, pos)) {
            ci.cancel();
        }
    }
}
