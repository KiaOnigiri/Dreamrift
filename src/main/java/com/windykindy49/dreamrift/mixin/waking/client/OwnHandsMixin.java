package com.windykindy49.dreamrift.mixin.waking.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.windykindy49.dreamrift.waking.Beast;
import com.windykindy49.dreamrift.waking.client.BeastView;
import com.windykindy49.dreamrift.waking.client.Hands;
import com.windykindy49.dreamrift.waking.client.WakingClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** One's own hands, held up to be looked at; and the hand that is this morning on the other side. */
@Mixin(HeldItemRenderer.class)
public abstract class OwnHandsMixin {
    @Inject(method = "renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;Lnet/minecraft/client/network/ClientPlayerEntity;I)V", at = @At("HEAD"), cancellable = true)
    private void dreamrift$look(float tickDelta, MatrixStack matrices, VertexConsumerProvider.Immediate consumers, ClientPlayerEntity player, int light, CallbackInfo ci) {
        Beast.Shape beast = BeastView.own();
        if (beast != null) {
            BeastView.paws(matrices, consumers, player, beast, light, tickDelta);
            consumers.draw();
            ci.cancel();
            return;
        }
        float shown = Hands.shown(tickDelta);
        if (shown > 0.001F) {
            Hands.draw(matrices, consumers, player, light, shown, tickDelta);
            consumers.draw();
            ci.cancel();
        }
    }

    @ModifyExpressionValue(method = "renderFirstPersonItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/AbstractClientPlayerEntity;getMainArm()Lnet/minecraft/util/Arm;"))
    private Arm dreamrift$otherSide(Arm arm) {
        return WakingClient.has("hand_left") ? arm.getOpposite() : arm;
    }
}
