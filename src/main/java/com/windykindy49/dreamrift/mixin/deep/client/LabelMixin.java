package com.windykindy49.dreamrift.mixin.deep.client;

import com.windykindy49.dreamrift.deep.client.Forgetting;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Names over heads run as names do, and are gone when faces are. */
@Mixin(EntityRenderer.class)
public abstract class LabelMixin {
    @Inject(method = "renderLabelIfPresent", at = @At("HEAD"), cancellable = true)
    private void dreamrift$nobody(Entity entity, Text text, MatrixStack matrices, VertexConsumerProvider to, int light, CallbackInfo ci) {
        if (Forgetting.faces() > 0.5F) {
            ci.cancel();
        }
    }

    @ModifyVariable(method = "renderLabelIfPresent", at = @At("HEAD"), argsOnly = true)
    private Text dreamrift$runs(Text text, Entity entity) {
        float gone = Forgetting.signs();
        return gone > 0.0F ? Forgetting.blur(text, gone, Forgetting.numbers(), entity.getId()) : text;
    }
}
