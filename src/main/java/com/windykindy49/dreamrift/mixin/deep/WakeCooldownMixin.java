package com.windykindy49.dreamrift.mixin.deep;

import com.windykindy49.dreamrift.deep.wakeful.Lines;
import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** An instrument that has had many rests needs a shorter one. */
@Mixin(ItemCooldownManager.class)
public abstract class WakeCooldownMixin {
    @ModifyVariable(method = "set(Lnet/minecraft/item/Item;I)V", at = @At("HEAD"), argsOnly = true)
    private int dreamrift$rests(int ticks, Item item) {
        return this instanceof CooldownAccessor of ? Lines.rests(of.dreamrift$player(), item, ticks) : ticks;
    }
}
