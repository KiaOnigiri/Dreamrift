package com.windykindy49.dreamrift.mixin.deep.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.deep.client.DeepClient;
import com.windykindy49.dreamrift.deep.client.Forgetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** What goes from the hud as one forgets: the numbers of experience, then one's own hearts and hunger, and what one holds is only a shape. Memory hangs where breath would. */
@Mixin(InGameHud.class)
public abstract class HudMixin {
    @Shadow
    private ItemStack currentStack;
    @Shadow
    private int heldItemTooltipFade;

    /** Letters have eaten the name of what one holds, or it has come back: it is shown once more, as when a thing is taken in hand. */
    @Inject(method = "tick()V", at = @At("TAIL"))
    private void dreamrift$nameShown(CallbackInfo ci) {
        if (DeepClient.renamed) {
            DeepClient.renamed = false;
            this.heldItemTooltipFade = 70;
        }
    }

    @ModifyExpressionValue(method = "renderStatusBars", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;isSubmergedIn(Lnet/minecraft/registry/tag/TagKey;)Z"))
    private boolean dreamrift$noBreath(boolean under) {
        return under && !DeepClient.here();
    }

    @Inject(method = "renderStatusBars", at = @At("HEAD"), cancellable = true)
    private void dreamrift$selfGoes(DrawContext context, CallbackInfo ci) {
        float gone = Forgetting.self();
        if (gone >= 1.0F) {
            ci.cancel();
        } else if (gone > 0.0F) {
            RenderSystem.enableBlend();
            context.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F - gone);
        }
    }

    @Inject(method = "renderStatusBars", at = @At("RETURN"))
    private void dreamrift$selfGone(DrawContext context, CallbackInfo ci) {
        if (Forgetting.self() > 0.0F) {
            context.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    @Inject(method = "renderExperienceBar", at = @At("HEAD"), cancellable = true)
    private void dreamrift$numbersGo(DrawContext context, int x, CallbackInfo ci) {
        if (Forgetting.numbers() > 0.5F) {
            ci.cancel();
        }
    }

    @ModifyExpressionValue(method = "renderHeldItemTooltip", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;getName()Lnet/minecraft/text/Text;"))
    private Text dreamrift$nameGoes(Text name) {
        return DeepClient.here() ? Forgetting.blur(name, Forgetting.names(this.currentStack), Forgetting.numbers(), 0) : name;
    }

    @Inject(method = "renderHotbarItem", at = @At("HEAD"))
    private void dreamrift$onlyAShape(DrawContext context, int x, int y, float f, PlayerEntity player, ItemStack stack, int seed, CallbackInfo ci) {
        float gone = Forgetting.self();
        if (gone > 0.0F) {
            float v = 1.0F - gone * 0.96F;
            context.draw();
            context.setShaderColor(v, v, Math.min(1.0F, v + 0.03F), 1.0F);
        }
    }

    @Inject(method = "renderHotbarItem", at = @At("RETURN"))
    private void dreamrift$shapeDrawn(DrawContext context, int x, int y, float f, PlayerEntity player, ItemStack stack, int seed, CallbackInfo ci) {
        if (Forgetting.self() > 0.0F) {
            context.draw();
            context.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
