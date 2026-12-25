package com.windykindy49.dreamrift.mixin.waking.client;

import com.windykindy49.dreamrift.waking.client.BeastView;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.GameOptions;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A cat opens no door, digs no hole and looks into no pockets: it has a paw, and it has a voice. */
@Mixin(MinecraftClient.class)
public abstract class BeastHandsMixin {
    @Shadow
    public ClientPlayerEntity player;
    @Shadow
    private int itemUseCooldown;
    @Shadow
    @Final
    public GameOptions options;

    @Inject(method = "doAttack", at = @At("HEAD"), cancellable = true)
    private void dreamrift$paw(CallbackInfoReturnable<Boolean> cir) {
        if (this.player != null && BeastView.own() != null) {
            if (!this.player.handSwinging) {
                this.player.swingHand(Hand.MAIN_HAND);
                BeastView.does(true);
            }
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "doItemUse", at = @At("HEAD"), cancellable = true)
    private void dreamrift$voice(CallbackInfo ci) {
        if (this.player != null && BeastView.own() != null) {
            this.itemUseCooldown = 10;
            BeastView.does(false);
            ci.cancel();
        }
    }

    @Inject(method = "handleBlockBreaking", at = @At("HEAD"), cancellable = true)
    private void dreamrift$noDigging(boolean breaking, CallbackInfo ci) {
        if (this.player != null && BeastView.own() != null) {
            ci.cancel();
        }
    }

    @Inject(method = "handleInputEvents", at = @At("HEAD"))
    private void dreamrift$noPockets(CallbackInfo ci) {
        if (this.player != null && BeastView.own() != null) {
            while (this.options.inventoryKey.wasPressed() || this.options.swapHandsKey.wasPressed() || this.options.dropKey.wasPressed()) {
                // (there is nothing in them, and nobody to have put it there)
            }
        }
    }
}
