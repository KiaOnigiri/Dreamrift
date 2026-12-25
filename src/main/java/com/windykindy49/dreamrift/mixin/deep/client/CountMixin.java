package com.windykindy49.dreamrift.mixin.deep.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.windykindy49.dreamrift.deep.client.Forgetting;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** With numbers forgotten one sees that there are several of a thing, but not how many, and not how worn it is. */
@Mixin(DrawContext.class)
public abstract class CountMixin {
    @ModifyVariable(method = "drawItemInSlot(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/item/ItemStack;IILjava/lang/String;)V", at = @At("HEAD"), argsOnly = true)
    private String dreamrift$howMany(String override, TextRenderer font, ItemStack stack, int x, int y) {
        float gone = Forgetting.numbers();
        if (gone <= 0.0F || override == null && stack.getCount() == 1) {
            return override;
        }
        return gone > 0.9F ? "··" : Forgetting.blur(override == null ? Integer.toString(stack.getCount()) : override, 0.0F, gone, x * 31 + y);
    }

    @ModifyExpressionValue(method = "drawItemInSlot(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/item/ItemStack;IILjava/lang/String;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;isItemBarVisible()Z"))
    private boolean dreamrift$howWorn(boolean shown) {
        return shown && Forgetting.numbers() < 0.5F;
    }
}
