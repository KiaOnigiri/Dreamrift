package com.windykindy49.dreamrift.mixin.deep.client;

import com.windykindy49.dreamrift.deep.client.DeepHud;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.BossBarHud;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.text.TranslatableTextContent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** By the bar of the sleepless one there is an eye, as far open as the one she keeps from sleep. */
@Mixin(BossBarHud.class)
public abstract class LidBarMixin {
    @Inject(method = "renderBossBar(Lnet/minecraft/client/gui/DrawContext;IILnet/minecraft/entity/boss/BossBar;)V", at = @At("TAIL"))
    private void dreamrift$lid(DrawContext context, int x, int y, BossBar bar, CallbackInfo ci) {
        if (bar.getName().getContent() instanceof TranslatableTextContent t && t.getKey().equals("entity.dreamrift.deep_insomnia")) {
            DeepHud.lid(context, x, y);
        }
    }
}
