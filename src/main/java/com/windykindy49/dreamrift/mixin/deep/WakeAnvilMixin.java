package com.windykindy49.dreamrift.mixin.deep;

import com.windykindy49.dreamrift.deep.wakeful.Lines;
import com.windykindy49.dreamrift.deep.wakeful.Wake;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.ForgingScreenHandler;
import net.minecraft.screen.Property;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A thing that has lain on the anvil before costs half as much the next time; and one that is awake is not hammered into another. */
@Mixin(AnvilScreenHandler.class)
public abstract class WakeAnvilMixin extends ForgingScreenHandler {
    @Shadow
    @Final
    private Property levelCost;

    private WakeAnvilMixin(ScreenHandlerType<?> type, int sync, PlayerInventory pockets, ScreenHandlerContext context) {
        super(type, sync, pockets, context);
    }

    @Inject(method = "updateResult()V", at = @At("RETURN"))
    private void dreamrift$asks(CallbackInfo ci) {
        if (Wake.awake(this.input.getStack(1))) {
            this.output.setStack(0, ItemStack.EMPTY);
            this.levelCost.set(0);
            return;
        }
        int now = this.levelCost.get(), asks = Lines.asks(this.player, this.input.getStack(0), now);
        if (asks != now) {
            this.levelCost.set(asks);
        }
    }

    @Inject(method = "onTakeOutput(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/item/ItemStack;)V", at = @At("HEAD"))
    private void dreamrift$mended(PlayerEntity player, ItemStack stack, CallbackInfo ci) {
        if (player instanceof ServerPlayerEntity p) {
            Lines.mended(p, stack);
        }
    }
}
