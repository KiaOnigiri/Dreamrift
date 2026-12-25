package com.windykindy49.dreamrift.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.DreamWorld;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.JsonEffectShaderProgram;
import net.minecraft.client.gl.PostEffectPass;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/**
 * The colour of a dream. A quiet dream is a little warmer and richer than the waking world; a nightmare loses its colour, not at a stroke
 * but as the dread comes on. It is done with the game's own screen effect, the one a spectator sees through a creeper's eyes with, so it
 * needs no shader pack and gets out of the way of one.
 */
public final class DreamTint {
    private static final Identifier DREAM = Dreamrift.id("shaders/post/dream.json"), GAZE = Dreamrift.id("shaders/post/gaze.json");
    private static boolean broken;
    private static float storm;

    private DreamTint() {
    }

    /** Once a tick: puts the effect on when one is in a dream, takes it off outside, and sets how strong it is. */
    public static void tick(MinecraftClient client) {
        GameRenderer renderer = client.gameRenderer;
        PostEffectProcessor current = renderer.getPostProcessor();
        // a look into the waking world out of a dream is pale and blurred; that is a screen effect of its own
        boolean gazing = ClientDream.gazing && client.world != null;
        Identifier EFFECT = gazing ? GAZE : DREAM;
        if (current != null && (gazing ? DREAM : GAZE).toString().equals(current.getName())) {
            renderer.disablePostProcessor();
            current = null;
        }
        boolean ours = current != null && EFFECT.toString().equals(current.getName());
        boolean onPlane = client.world != null && com.windykindy49.dreamrift.plane.Plane.is(client.world);
        boolean inHotel = com.windykindy49.dreamrift.hotel.Hotel.is(client.world);
        boolean wanted = !broken && client.world != null && client.player != null && (DreamWorld.isDreamWorld(client.world) || onPlane || inHotel || DreamSky.preview >= 0 || gazing);
        if (!wanted) {
            if (ours) {
                renderer.disablePostProcessor();
            }
            return;
        }
        if (!ours) {
            if (current != null) {
                // something else is looking through the screen already: leave it be
                return;
            }
            try {
                renderer.loadPostProcessor(EFFECT);
            } catch (RuntimeException e) {
                broken = true;
                Dreamrift.LOG.warn("The colour of dreams could not be set up; dreams will keep the colours of the waking world", e);
                return;
            }
            current = renderer.getPostProcessor();
            if (current == null || !EFFECT.toString().equals(current.getName())) {
                broken = true;
                return;
            }
        }
        float dread = ClientDream.dread;
        storm += ((ClientDream.stormy ? 1.0F : 0.0F) - storm) * 0.05F;
        boolean plane = onPlane || DreamSky.preview == DreamSky.PLANE;
        // warm and rich when all is well; nearly without colour, and a shade darker, in a nightmare
        float saturation = MathHelper.lerp(dread, plane ? 1.1F : 1.16F - storm * 0.4F, 0.2F);
        float warm = (plane ? -0.5F : 1.0F - storm * 1.4F) * (1.0F - dread);
        float scale = MathHelper.lerp(dread, 1.0F, 0.9F);
        if (inHotel) {
            // lamplight; and what one is afraid in loses its colour
            float shakes = com.windykindy49.dreamrift.hotel.client.HotelEyes.shaking(1.0F);
            saturation = 1.06F - shakes * 0.62F;
            warm = 0.85F * (1.0F - shakes);
            scale = 1.0F - shakes * 0.06F;
        }
        if (gazing) {
            saturation = 0.38F;
            warm = -0.6F;
            scale = 0.94F;
            dread = 0.0F;
        }
        for (PostEffectPass pass : current.passes) {
            JsonEffectShaderProgram program = pass.getProgram();
            if (program.getUniformByName("Saturation") == null) {
                continue;
            }
            program.getUniformByName("Saturation").set(saturation);
            program.getUniformByNameOrDummy("RedMatrix").set(1.0F + 0.05F * warm + 0.06F * dread, 0.0F, 0.0F);
            program.getUniformByNameOrDummy("GreenMatrix").set(0.0F, 1.0F + 0.01F * warm, 0.0F);
            program.getUniformByNameOrDummy("BlueMatrix").set(0.0F, 0.0F, 1.0F - 0.06F * warm);
            program.getUniformByNameOrDummy("ColorScale").set(scale, scale, scale);
        }
    }
}
