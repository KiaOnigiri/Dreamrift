package com.windykindy49.dreamrift.mixin.bed;

import com.windykindy49.dreamrift.bed.block.StarLamp;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.ServerWorldAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Under the stars of the night light nobody comes out of the dark. */
@Mixin(HostileEntity.class)
public abstract class StarsMixin {
    @Inject(method = "canSpawnInDark", at = @At("HEAD"), cancellable = true)
    private static void dreamrift$stars(EntityType<? extends HostileEntity> type, ServerWorldAccess world, SpawnReason reason, BlockPos pos, Random random, CallbackInfoReturnable<Boolean> cir) {
        if ((reason == SpawnReason.NATURAL || reason == SpawnReason.CHUNK_GENERATION) && StarLamp.over(world.toServerWorld(), pos)) {
            cir.setReturnValue(false);
        }
    }
}
