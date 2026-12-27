package com.windykindy49.dreamrift.hotel.own.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.dimension.DimensionTypes;
import org.lwjgl.opengl.GL11;

/**
 * How bright lamps and sky are in a piece of another world. The game reckons that once for the world one stands in; seen from a room without a sky a yard at night would be
 * black, and a lit room would change its light in the moment one steps into it. So each piece has its own, reckoned as the game would there.
 */
public final class Lamps {
    private static Scene here;
    private static NativeImageBackedTexture picture;
    private static Scene done;
    private static float flicker, doneAt = Float.NaN;

    private Lamps() {
    }

    /** From here on everything that asks for light is given that of this piece. */
    static void begin(Scene s) {
        here = s;
    }

    static void end() {
        here = null;
    }

    /** The game is about to lay its own light under what it draws: {@code now} is how its lamps flicker at the moment. Returns whether another has been laid instead. */
    public static boolean laid(float now) {
        if (here == null) {
            flicker = now;
            return false;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return false;
        }
        if (picture == null) {
            picture = new NativeImageBackedTexture(16, 16, false);
        }
        if (done != here || doneAt != flicker + client.player.age) {
            done = here;
            doneAt = flicker + client.player.age;
            reckon(client, here, picture.getImage());
            picture.upload();
        }
        RenderSystem.setShaderTexture(2, picture.getGlId());
        RenderSystem.bindTexture(picture.getGlId());
        RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        return true;
    }

    private static float bright(Scene s, int level) {
        float f = level / 15.0F;
        return MathHelper.lerp(s.ambient, f / (4.0F - 3.0F * f), 1.0F);
    }

    private static void reckon(MinecraftClient client, Scene s, NativeImage to) {
        ClientPlayerEntity p = client.player;
        float day = 1.0F - MathHelper.clamp(1.0F - (MathHelper.cos(Outlook.angle(s.timeOfDay) * MathHelper.TAU) * 2.0F + 0.2F), 0.0F, 1.0F);
        day = day * (1.0F - s.rain * 5.0F / 16.0F) * 0.8F + 0.2F;
        float sky = day * 0.95F + 0.05F, night = p.hasStatusEffect(StatusEffects.NIGHT_VISION) ? GameRenderer.getNightVisionStrength(p, 1.0F) : 0.0F, gamma = client.options.getGamma().getValue().floatValue();
        float red = MathHelper.lerp(0.35F, day, 1.0F);
        boolean end = s.effects.equals(DimensionTypes.THE_END_ID);
        for (int up = 0; up < 16; up++) {
            for (int lamp = 0; lamp < 16; lamp++) {
                float a = bright(s, up) * sky, q = bright(s, lamp) * (flicker + 1.5F);
                float[] c = {q, q * ((q * 0.6F + 0.4F) * 0.6F + 0.4F), q * (q * q * 0.6F + 0.4F)};
                if (end) {
                    float[] over = {0.99F, 1.12F, 1.0F};
                    for (int i = 0; i < 3; i++) {
                        c[i] = MathHelper.clamp(MathHelper.lerp(0.25F, c[i], over[i]), 0.0F, 1.0F);
                    }
                } else {
                    for (int i = 0; i < 3; i++) {
                        c[i] = MathHelper.lerp(0.04F, c[i] + a * (i < 2 ? red : 1.0F), 0.75F);
                    }
                }
                float most = Math.max(c[0], Math.max(c[1], c[2]));
                int packed = 0xFF000000;
                for (int i = 0; i < 3; i++) {
                    float v = night > 0.0F && most < 1.0F ? MathHelper.lerp(night, c[i], c[i] / most) : c[i];
                    v = MathHelper.clamp(v, 0.0F, 1.0F);
                    float h = 1.0F - v;
                    v = MathHelper.lerp(0.04F, MathHelper.lerp(gamma, v, 1.0F - h * h * h * h), 0.75F);
                    packed |= (int)(MathHelper.clamp(v, 0.0F, 1.0F) * 255.0F) << i * 8;
                }
                to.setColor(lamp, up, packed);
            }
        }
    }
}
