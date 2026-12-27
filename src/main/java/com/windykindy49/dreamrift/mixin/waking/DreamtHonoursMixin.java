package com.windykindy49.dreamrift.mixin.waking;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.waking.WakingWorld;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.PlayerAdvancementTracker;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Nor is anything won by it, but what this mod itself gives for it. */
@Mixin(PlayerAdvancementTracker.class)
public abstract class DreamtHonoursMixin {
    @Shadow
    private ServerPlayerEntity owner;

    @Inject(method = "grantCriterion", at = @At("HEAD"), cancellable = true)
    private void dreamrift$notWon(Advancement advancement, String criterionName, CallbackInfoReturnable<Boolean> cir) {
        if (this.owner != null && WakingWorld.passing(this.owner.getWorld()) && !advancement.getId().getNamespace().equals(Dreamrift.ID)) {
            cir.setReturnValue(false);
        }
    }
}
