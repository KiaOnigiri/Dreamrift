package com.windykindy49.dreamrift.mixin.quiet;

import com.windykindy49.dreamrift.quiet.Firm;
import com.windykindy49.dreamrift.quiet.QuietWorld;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The island of a watch is as firm as the place it is dreamt after: whatever would change a block of it, a hand, water, fire, or somebody's machine, is asked first. */
@Mixin(World.class)
public abstract class FirmGroundMixin {
    @Inject(method = "setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;II)Z", at = @At("HEAD"), cancellable = true)
    private void dreamrift$firm(BlockPos pos, BlockState state, int flags, int maxUpdateDepth, CallbackInfoReturnable<Boolean> cir) {
        World self = (World)(Object)this;
        if (QuietWorld.is(self) && !self.isClient() && !Firm.may(self, pos, self.getBlockState(pos), state)) {
            cir.setReturnValue(false);
        }
    }

    /** (nor does anything fly about as if it had been) */
    @Inject(method = "breakBlock(Lnet/minecraft/util/math/BlockPos;ZLnet/minecraft/entity/Entity;I)Z", at = @At("HEAD"), cancellable = true)
    private void dreamrift$whole(BlockPos pos, boolean drop, Entity breakingEntity, int maxUpdateDepth, CallbackInfoReturnable<Boolean> cir) {
        World self = (World)(Object)this;
        if (QuietWorld.is(self) && !self.isClient() && !Firm.may(self, pos, self.getBlockState(pos), Blocks.AIR.getDefaultState())) {
            cir.setReturnValue(false);
        }
    }
}
