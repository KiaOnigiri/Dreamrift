package com.windykindy49.dreamrift.mixin.quiet.client;

import com.windykindy49.dreamrift.quiet.Firm;
import com.windykindy49.dreamrift.quiet.QuietWorld;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.client.network.PendingUpdateManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** What one does with one's hands the game shows at once and asks about afterwards. On the island of a watch it knows beforehand what will come of it, and shows nothing that is not so. */
@Environment(EnvType.CLIENT)
@Mixin(ClientWorld.class)
public abstract class FirmGuessMixin {
    @Shadow
    @Final
    private PendingUpdateManager pendingUpdateManager;

    @Inject(method = "setBlockState", at = @At("HEAD"), cancellable = true)
    private void dreamrift$guess(BlockPos pos, BlockState state, int flags, int maxUpdateDepth, CallbackInfoReturnable<Boolean> cir) {
        ClientWorld self = (ClientWorld)(Object)this;
        if (QuietWorld.is(self) && this.pendingUpdateManager.hasPendingSequence() && !Firm.may(self, pos, self.getBlockState(pos), state)) {
            cir.setReturnValue(false);
        }
    }
}
