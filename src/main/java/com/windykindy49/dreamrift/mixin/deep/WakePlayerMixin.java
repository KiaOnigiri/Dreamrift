package com.windykindy49.dreamrift.mixin.deep;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.windykindy49.dreamrift.deep.wakeful.Guard;
import com.windykindy49.dreamrift.deep.wakeful.Waits;
import com.windykindy49.dreamrift.deep.wakeful.Wake;
import com.windykindy49.dreamrift.deep.wakeful.Ways;
import com.windykindy49.dreamrift.deep.wakeful.Works;
import net.minecraft.block.BlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** What a woken thing does for a player: how fast one digs, how one's shield is knocked aside, how the road tires. And what vanishes with its owner is not lost either. */
@Mixin(PlayerEntity.class)
public abstract class WakePlayerMixin {
    @ModifyReturnValue(method = "getBlockBreakingSpeed(Lnet/minecraft/block/BlockState;)F", at = @At("RETURN"))
    private float dreamrift$faster(float speed, BlockState state) {
        float k = Works.faster((PlayerEntity)(Object)this, state);
        return k == 1.0F ? speed : speed * k;
    }

    @Inject(method = "disableShield(Z)V", at = @At("TAIL"))
    private void dreamrift$knocked(boolean sprinting, CallbackInfo ci) {
        if ((Object)this instanceof ServerPlayerEntity p && (p.getItemCooldownManager().isCoolingDown(net.minecraft.item.Items.SHIELD))) {
            Guard.knocked(p);
        }
    }

    @ModifyVariable(method = "addExhaustion(F)V", at = @At("HEAD"), argsOnly = true)
    private float dreamrift$tires(float by) {
        return Ways.tires((PlayerEntity)(Object)this, by);
    }

    @Inject(method = "vanishCursedItems()V", at = @At("HEAD"))
    private void dreamrift$vanishes(CallbackInfo ci) {
        if ((Object)this instanceof ServerPlayerEntity p) {
            for (int i = 0; i < p.getInventory().size(); i++) {
                ItemStack s = p.getInventory().getStack(i);
                if (Wake.awake(s) && EnchantmentHelper.hasVanishingCurse(s)) {
                    Waits.lost(p.getServer(), s);
                }
            }
        }
    }
}
