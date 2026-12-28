package com.windykindy49.dreamrift.mixin.quiet;

import com.windykindy49.dreamrift.quiet.Firm;
import com.windykindy49.dreamrift.quiet.QuietWorld;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** On the island of a watch a thing one has set down comes up at a touch, and everything else not at all. */
@Mixin(AbstractBlock.AbstractBlockState.class)
public abstract class FirmBlowMixin {
    @Inject(method = "calcBlockBreakingDelta", at = @At("HEAD"), cancellable = true)
    private void dreamrift$blow(PlayerEntity player, BlockView world, BlockPos pos, CallbackInfoReturnable<Float> cir) {
        if (QuietWorld.is(player.getWorld())) {
            cir.setReturnValue(Firm.blow(player.getWorld(), pos, (BlockState)(Object)this));
        }
    }
}
