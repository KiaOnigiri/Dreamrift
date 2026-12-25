package com.windykindy49.dreamrift.mixin.deep.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.windykindy49.dreamrift.deep.client.Forgetting;
import net.minecraft.block.entity.SignText;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.SignBlockEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.OrderedText;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** What is written on signs runs as names are forgotten; and what stands on some of them is not the same when one reads it again. */
@Mixin(SignBlockEntityRenderer.class)
public abstract class SignMixin {
    @ModifyExpressionValue(method = "renderText", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/entity/SignText;getOrderedMessages(ZLjava/util/function/Function;)[Lnet/minecraft/text/OrderedText;"))
    private OrderedText[] dreamrift$runs(OrderedText[] lines, BlockPos pos, SignText text, MatrixStack matrices, VertexConsumerProvider to, int light, int lineHeight, int lineWidth, boolean front) {
        lines = com.windykindy49.dreamrift.deep.client.Shifting.again(lines, pos, text, lineWidth);
        float gone = Forgetting.signs();
        if (gone <= 0.0F) {
            return lines;
        }
        OrderedText[] out = new OrderedText[lines.length];
        for (int i = 0; i < lines.length; i++) {
            out[i] = Forgetting.blur(lines[i], gone, Forgetting.numbers(), pos.hashCode() * 7 + i);
        }
        return out;
    }
}
