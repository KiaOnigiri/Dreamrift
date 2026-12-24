package com.windykindy49.dreamrift.mixin.waking.client;

import com.windykindy49.dreamrift.waking.client.Reading;
import net.minecraft.block.entity.SignText;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.SignBlockEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** What stands on a sign the second time one reads it in a dream. */
@Mixin(SignBlockEntityRenderer.class)
public abstract class SecondReadingMixin {
    @ModifyVariable(method = "renderText", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private SignText dreamrift$otherwise(SignText text, BlockPos pos, SignText same, MatrixStack matrices, VertexConsumerProvider consumers, int light, int lineHeight, int lineWidth, boolean front) {
        return Reading.sign(pos, text, front);
    }
}
