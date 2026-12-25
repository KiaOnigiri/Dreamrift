package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.deep.Memory;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.JsonEffectShaderProgram;
import net.minecraft.client.gl.PostEffectPass;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** How colours go: slowly, until the world is grey and blue. The game's own screen effect does it, as {@link com.windykindy49.dreamrift.client.DreamTint} does for dreams. */
final class DeepTint {
    private static final Identifier EFFECT = Dreamrift.id("shaders/post/deep.json");
    private static boolean broken;

    private DeepTint() {
    }

    static void tick(MinecraftClient client) {
        GameRenderer renderer = client.gameRenderer;
        PostEffectProcessor current = renderer.getPostProcessor();
        boolean ours = current != null && EFFECT.toString().equals(current.getName());
        float gone = client.world != null && client.player != null && DeepClient.here() ? DeepClient.gone(Memory.COLOURS) : 0.0F;
        if (broken || gone <= 0.0F) {
            if (ours) {
                renderer.disablePostProcessor();
            }
            return;
        }
        if (!ours) {
            if (current != null) {
                return;
            }
            try {
                renderer.loadPostProcessor(EFFECT);
            } catch (RuntimeException e) {
                broken = true;
                Dreamrift.LOG.warn("The colours of the deep could not be taken away; they stay", e);
                return;
            }
            current = renderer.getPostProcessor();
            if (current == null || !EFFECT.toString().equals(current.getName())) {
                broken = true;
                return;
            }
        }
        for (PostEffectPass pass : current.passes) {
            JsonEffectShaderProgram program = pass.getProgram();
            if (program.getUniformByName("Saturation") == null) {
                continue;
            }
            program.getUniformByName("Saturation").set(MathHelper.lerp(gone, 1.0F, 0.10F));
            program.getUniformByNameOrDummy("RedMatrix").set(1.0F - 0.16F * gone, 0.0F, 0.0F);
            program.getUniformByNameOrDummy("GreenMatrix").set(0.0F, 1.0F - 0.03F * gone, 0.0F);
            program.getUniformByNameOrDummy("BlueMatrix").set(0.0F, 0.0F, 1.0F + 0.20F * gone);
        }
    }
}
