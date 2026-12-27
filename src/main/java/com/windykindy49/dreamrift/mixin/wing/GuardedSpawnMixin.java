package com.windykindy49.dreamrift.mixin.wing;

import com.windykindy49.dreamrift.hotel.wing.ThirteenCat;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.ServerWorldAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Nothing hostile comes up out of the dark where the cat with the number thirteen sleeps. */
@Mixin(SpawnRestriction.class)
public abstract class GuardedSpawnMixin {
    @Inject(method = "canSpawn", at = @At("HEAD"), cancellable = true)
    private static <T extends net.minecraft.entity.Entity> void dreamrift$guarded(EntityType<T> type, ServerWorldAccess world, SpawnReason reason, BlockPos pos, Random random, CallbackInfoReturnable<Boolean> cir) {
        if (reason == SpawnReason.NATURAL && type.getSpawnGroup() == SpawnGroup.MONSTER && world instanceof ServerWorld here && ThirteenCat.guards(here, pos)) {
            cir.setReturnValue(false);
        }
    }
}
