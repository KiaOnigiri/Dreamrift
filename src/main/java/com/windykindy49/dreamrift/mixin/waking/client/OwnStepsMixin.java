package com.windykindy49.dreamrift.mixin.waking.client;

import com.windykindy49.dreamrift.waking.client.Senses;
import com.windykindy49.dreamrift.waking.client.WakingClient;
import net.minecraft.block.BlockState;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** One's own steps, as one hears them oneself in a false morning. */
@Mixin(PlayerEntity.class)
public abstract class OwnStepsMixin {
    @Inject(method = "playStepSound", at = @At("HEAD"), cancellable = true)
    private void dreamrift$step(BlockPos pos, BlockState state, CallbackInfo ci) {
        if (WakingClient.kind != 0 && (Object)this instanceof ClientPlayerEntity player && player.isMainPlayer() && Senses.ownStep(player, pos, state)) {
            ci.cancel();
        }
    }
}
