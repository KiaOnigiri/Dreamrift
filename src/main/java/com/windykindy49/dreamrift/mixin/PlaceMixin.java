package com.windykindy49.dreamrift.mixin;

import com.windykindy49.dreamrift.core.DreamLife;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Blocks laid by hand are counted: a day of much building comes back at night as the thing built, unfinished. */
@Mixin(BlockItem.class)
public abstract class PlaceMixin {
    /** Nothing is built on the common plane: only the few things made to stand there can be set down on it. */
    @Inject(method = "place(Lnet/minecraft/item/ItemPlacementContext;)Lnet/minecraft/util/ActionResult;", at = @At("HEAD"), cancellable = true)
    private void dreamrift$plane(ItemPlacementContext context, CallbackInfoReturnable<ActionResult> cir) {
        net.minecraft.entity.player.PlayerEntity player = context.getPlayer();
        if (player != null && com.windykindy49.dreamrift.plane.Plane.is(context.getWorld()) && !player.getAbilities().creativeMode
            && !((BlockItem)(Object)this).getBlock().getDefaultState().isIn(com.windykindy49.dreamrift.registry.ModTags.PLANE_PLACEABLE)) {
            if (player instanceof ServerPlayerEntity sp) {
                sp.sendMessage(net.minecraft.text.Text.translatable("message.dreamrift.plane.no_building").formatted(net.minecraft.util.Formatting.GRAY), true);
                sp.currentScreenHandler.syncState();
            }
            cir.setReturnValue(ActionResult.FAIL);
        }
    }

    @Inject(method = "place(Lnet/minecraft/item/ItemPlacementContext;)Lnet/minecraft/util/ActionResult;", at = @At("RETURN"))
    private void dreamrift$placed(ItemPlacementContext context, CallbackInfoReturnable<ActionResult> cir) {
        if (cir.getReturnValue().isAccepted() && context.getPlayer() instanceof ServerPlayerEntity player) {
            DreamLife.onPlaced(player, context.getBlockPos());
        }
    }
}
