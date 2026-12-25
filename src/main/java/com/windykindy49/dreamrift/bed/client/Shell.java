package com.windykindy49.dreamrift.bed.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.room.Room;
import com.windykindy49.dreamrift.bed.room.Wardrobe;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.FogShape;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/**
 * The bare room, painted behind everything: its walls, floor and ceiling, a dot for a block (see tools/cam/Shell.java). A room of two hundred blocks
 * by two hundred and fifty reaches farther than most let their game draw, and for a moment after one has come out under the bed there is
 * nothing of it yet. So where its blocks are not, its wall is there all the same, farther off in the haze, and the street is seen by the window only.
 */
public final class Shell {
    private static final Identifier NORTH = side("north"), SOUTH = side("south"), WEST = side("west"), EAST = side("east"), FLOOR = side("floor"), CEILING = side("ceiling");
    /** Where the haze begins and where nothing is seen through it, in parts of how far the game draws: where its blocks end it is as thick here as there. */
    private static final float NEAR = 0.35F, FAR = 1.65F;
    /** Whoever has the game draw less than this does not lose the walls of the room in haze for that. */
    private static final float LEAST = 128.0F;
    private static final int STEP = 25;

    private Shell() {
    }

    private static Identifier side(String name) {
        return Dreamrift.id("textures/environment/bed_shell_" + name + ".png");
    }

    /** Has things sink into the air of the room slowly, and not all at once where the game ceases to draw them. Behind the coats the air is thick: there one does not see the wood's end. */
    public static void haze(float reach) {
        float in = wood();
        RenderSystem.setShaderFogStart(MathHelper.lerp(in, Math.max(LEAST, reach) * NEAR, 5.0F));
        RenderSystem.setShaderFogEnd(MathHelper.lerp(in, Math.max(LEAST, reach) * FAR, 66.0F));
    }

    /** The colour of the haze. */
    public static Vec3d air() {
        float in = wood();
        Vec3d air = RoomSky.air();
        return in <= 0.0F ? air : air.multiply(1.0 - 0.62 * in).add(0.022 * in, 0.018 * in, 0.040 * in);
    }

    /** How far one is in behind the coats of the wardrobe, 0 to 1. */
    static float wood() {
        Vec3d at = Rooms.local(MinecraftClient.getInstance().gameRenderer.getCamera().getPos());
        return at.y > Wardrobe.TOP + 4 || at.z < Wardrobe.Z0 - 3 || at.z > Wardrobe.Z1 + 3 ? 0.0F : Look.ease((float)(at.x - (Wardrobe.X0 - 14)) / 20.0F);
    }

    /** {@code p}: the measure of the room, as seen by the eye that is at {@code eye} in it. */
    static void draw(Matrix4f p, Vec3d eye, float delta) {
        if (eye.x < 0.0 || eye.y < 0.0 || eye.z < 0.0 || eye.x > Room.W || eye.y > Room.H || eye.z > Room.L) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        float[] air = new float[3];
        Night.light(delta).at(0, 15, client.options.getGamma().getValue().floatValue(), air);
        haze(client.gameRenderer.getViewDistance());
        RenderSystem.setShaderFogShape(FogShape.CYLINDER);
        RenderSystem.setShader(GameRenderer::getPositionTexColorNormalProgram);
        RenderSystem.disableBlend();
        BufferBuilder b = Tessellator.getInstance().getBuffer();
        // (as dark on each side as the blocks of the room are)
        sheet(b, p, NORTH, air, 0.88F, Room.W, Room.H, (u, v) -> new float[]{u, Room.H - v, 0.0F});
        sheet(b, p, SOUTH, air, 0.88F, Room.W, Room.H, (u, v) -> new float[]{u, Room.H - v, Room.L});
        sheet(b, p, WEST, air, 0.78F, Room.L, Room.H, (u, v) -> new float[]{0.0F, Room.H - v, u});
        sheet(b, p, EAST, air, 0.78F, Room.L, Room.H, (u, v) -> new float[]{Room.W, Room.H - v, u});
        sheet(b, p, FLOOR, air, 1.0F, Room.W, Room.L, (u, v) -> new float[]{u, 0.0F, v});
        sheet(b, p, CEILING, air, 0.62F, Room.W, Room.L, (u, v) -> new float[]{u, Room.H, v});
        RenderSystem.enableBlend();
        BackgroundRenderer.clearFog();
    }

    private interface Place {
        float[] at(float u, float v);
    }

    private static void sheet(BufferBuilder b, Matrix4f p, Identifier what, float[] air, float shade, int w, int h, Place place) {
        RenderSystem.setShaderTexture(0, what);
        b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR_NORMAL);
        int r = (int)(255.0F * air[0] * shade), g = (int)(255.0F * air[1] * shade), l = (int)(255.0F * air[2] * shade);
        for (int v = 0; v < h; v += STEP) {
            for (int u = 0; u < w; u += STEP) {
                int u1 = Math.min(w, u + STEP), v1 = Math.min(h, v + STEP);
                for (int k = 0; k < 4; k++) {
                    int a = k == 0 || k == 1 ? u : u1, c = k == 0 || k == 3 ? v : v1;
                    float[] at = place.at(a, c);
                    b.vertex(p, at[0], at[1], at[2]).texture((float)a / w, (float)c / h).color(r, g, l, 255).normal(0.0F, 1.0F, 0.0F).next();
                }
            }
        }
        BufferRenderer.drawWithGlobalProgram(b.end());
    }
}
