package com.windykindy49.dreamrift.waking.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.waking.WakingThings;
import java.util.Random;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL30;

/**
 * The last thing one saw. When a dreamer goes from one morning to another the picture on the screen stays as it was until the other world is there: no
 * screen in between says that anything is being loaded. Then the old picture gives way. Mostly it only fades, as after a blink. When a false morning has
 * been seen through it comes apart: it turns out to be cloth, sewn together of pieces, the threads let go one after another, and piece after piece
 * swings loose and drops away from the true morning behind it.
 */
public final class HeldFrame {
    private static final Identifier CLOTH = Dreamrift.id("textures/misc/waking_cloth.png");
    /** Pieces across and down. */
    private static final int WIDE = 7, TALL = 4;
    /** How long the threads show before the first gives, and until the last piece is gone, in ticks; and how long the plain change takes. */
    private static final float SEWN = 16.0F, WHOLE = 78.0F, BLINK = 14.0F;

    private static Framebuffer kept;
    private static boolean holding, seams, going;
    private static int waited;
    private static float gone, goneBefore;
    /** When it does not come apart: how much of it is to be seen as it begins to go, and how long that takes. */
    private static float thick = 1.0F, lasts = 14.0F;
    /** How much nearer the picture draws with every tick it is held, for whoever was falling when it was taken. */
    private static float nearer;
    private static final float[][] X = new float[WIDE + 1][TALL + 1], Y = new float[WIDE + 1][TALL + 1];
    private static final Piece[] PIECES = new Piece[WIDE * TALL];

    private static final class Piece {
        /** When it lets go, which corner holds the longest, which way it turns, how fast it falls. */
        float at, turn, side, drop;
        int corner;
    }

    private HeldFrame() {
    }

    /** Draws it, if there is anything of it to be seen. */
    public static void show(DrawContext context, float delta) {
        if (kept != null && (holding || going)) {
            draw(context, delta);
        }
    }

    /** A false morning has been seen through, and its picture is held to come apart. */
    public static boolean sewn() {
        return holding && seams;
    }

    /** The other world is before one's eyes from now on, and nobody has been told of it yet. */
    private static boolean opens;

    /** Whether another world has come before one's eyes since this was last asked. */
    static boolean opens() {
        boolean now = opens;
        opens = false;
        return now;
    }

    /** What has been held is let go of slowly: it hangs before the other world yet, so much of it to be seen at first, and is gone after so many ticks. */
    public static void linger(float from, float ticks) {
        opens = true;
        if (kept != null && !seams) {
            holding = false;
            going = true;
            gone = goneBefore = 0.0F;
            thick = from;
            lasts = ticks;
        }
    }

    /** The picture that is held goes on drawing nearer by so much every tick. */
    public static void nearer(float by) {
        nearer = by;
    }

    /** The world as it is before the eyes at this moment, with nothing written over it. */
    private static void bare(MinecraftClient client) {
        if (client.world == null || client.player == null) {
            return;
        }
        boolean hidden = client.options.hudHidden;
        try {
            client.options.hudHidden = true;
            client.gameRenderer.setBlockOutlineEnabled(false);
            client.getFramebuffer().beginWrite(true);
            client.gameRenderer.renderWorld(client.getTickDelta(), net.minecraft.util.Util.getMeasuringTimeNano(), new net.minecraft.client.util.math.MatrixStack());
        } catch (RuntimeException e) {
            // then it is the last picture with everything that was on it
            Dreamrift.LOG.debug("The world could not be drawn once more before it was left", e);
        } finally {
            client.options.hudHidden = hidden;
            client.gameRenderer.setBlockOutlineEnabled(true);
        }
    }

    /** Keeps what is on the screen now. */
    static void take(boolean sewn) {
        take(sewn, false);
    }

    /** Keeps what is on the screen now; {@code bare}: only the world, without what is written over it. */
    public static void take(boolean sewn, boolean bare) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (holding && seams) {
            return;
        }
        if (bare && !holding) {
            bare(client);
        }
        Framebuffer main = client.getFramebuffer();
        if (kept == null || kept.textureWidth != main.textureWidth || kept.textureHeight != main.textureHeight) {
            if (kept != null) {
                kept.delete();
            }
            kept = new SimpleFramebuffer(main.textureWidth, main.textureHeight, false, MinecraftClient.IS_SYSTEM_MAC);
            kept.setTexFilter(9729);
        }
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.fbo);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, kept.fbo);
        GlStateManager._glBlitFrameBuffer(0, 0, main.textureWidth, main.textureHeight, 0, 0, kept.textureWidth, kept.textureHeight, GL30.GL_COLOR_BUFFER_BIT, GL30.GL_NEAREST);
        // (light that was added to a picture leaves it thinner there than elsewhere: the whole of it is made as thick as a picture is)
        GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, kept.fbo);
        RenderSystem.colorMask(false, false, false, true);
        RenderSystem.clearColor(0.0F, 0.0F, 0.0F, 1.0F);
        RenderSystem.clear(GL30.GL_COLOR_BUFFER_BIT, MinecraftClient.IS_SYSTEM_MAC);
        RenderSystem.colorMask(true, true, true, true);
        GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, 0);
        main.beginWrite(true);
        holding = true;
        seams = sewn && WakingOptions.seams();
        going = opens = false;
        waited = 0;
        gone = goneBefore = 0.0F;
        thick = 1.0F;
        lasts = BLINK;
        nearer = 0.0F;
        cut(new Random(System.nanoTime()));
    }

    /** Nothing of it is to be seen any more: what is behind it is before one's eyes at once. */
    public static void drop() {
        opens = true;
        holding = false;
        going = false;
    }

    public static boolean holding() {
        return holding && kept != null;
    }

    /** For whoever stages pictures: the cloth has been coming apart for so long. */
    public static void stage(float ticks, long seed) {
        take(true);
        cut(new Random(seed));
        seams = true;
        holding = false;
        going = true;
        gone = goneBefore = ticks;
    }

    /** Cuts the picture into its pieces: no two alike, and every seam shared by the pieces it holds together. */
    private static void cut(Random r) {
        for (int i = 0; i <= WIDE; i++) {
            for (int j = 0; j <= TALL; j++) {
                X[i][j] = (i + (i > 0 && i < WIDE ? (r.nextFloat() - 0.5F) * 0.62F : 0.0F)) / WIDE;
                Y[i][j] = (j + (j > 0 && j < TALL ? (r.nextFloat() - 0.5F) * 0.56F : 0.0F)) / TALL;
            }
        }
        // it gives first at one spot of one side, and runs from there
        float fx = r.nextBoolean() ? 0.0F : 1.0F, fy = r.nextFloat() * 0.7F;
        for (int j = 0; j < TALL; j++) {
            for (int i = 0; i < WIDE; i++) {
                Piece p = new Piece();
                float cx = (i + 0.5F) / WIDE, cy = (j + 0.5F) / TALL;
                float far = MathHelper.sqrt((cx - fx) * (cx - fx) * 1.4F + (cy - fy) * (cy - fy));
                p.at = SEWN + far * 27.0F + r.nextFloat() * 5.0F;
                p.side = r.nextBoolean() ? 1.0F : -1.0F;
                p.corner = p.side > 0 ? 0 : 1;
                p.turn = 0.35F + r.nextFloat() * 0.65F;
                p.drop = 0.8F + r.nextFloat() * 0.6F;
                PIECES[j * WIDE + i] = p;
            }
        }
    }

    static void tick(MinecraftClient client) {
        if (holding) {
            // the word that one is going somewhere comes a moment before one goes: a little is waited for it, and no more than ten seconds in all
            waited++;
            if (waited > 6 && com.windykindy49.dreamrift.client.seam.Seam.ready() || waited > 200) {
                holding = false;
                // (where the sight is folded shut in between, nothing of what was left is to be seen when it opens)
                going = seams || com.windykindy49.dreamrift.client.ClientDream.fold <= 0;
                gone = goneBefore = 0.0F;
                if (seams) {
                    opens = true;
                    WakingClient.sound(WakingThings.SEAMS, 0.9F, 1.0F);
                }
            }
        } else if (going) {
            goneBefore = gone;
            gone += 1.0F;
            if (gone > (seams ? WHOLE : lasts)) {
                going = false;
            }
        }
    }

    /** Draws the picture that is kept, as whole as it still is, over all the window. */
    public static void draw(DrawContext context, float delta) {
        if (kept == null) {
            return;
        }
        context.draw();
        float w = context.getScaledWindowWidth(), h = context.getScaledWindowHeight();
        float t = holding ? 0.0F : MathHelper.lerp(delta, goneBefore, gone);
        Matrix4f m = context.getMatrices().peek().getPositionMatrix();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        if (!seams || holding) {
            float a = holding ? 1.0F : thick * (1.0F - smooth(t / lasts));
            // (what lingers draws a little nearer as it goes)
            float in = holding ? 0.5F - 0.5F / (1.0F + nearer * Math.min(60.0F, waited + delta)) : thick >= 1.0F ? 0.0F : 0.022F * smooth(t / lasts);
            picture();
            BufferBuilder b = Tessellator.getInstance().getBuffer();
            b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
            quad(b, m, new float[]{0, w, w, 0}, new float[]{0, 0, h, h}, new float[]{in, 1.0F - in, 1.0F - in, in}, new float[]{in, in, 1.0F - in, 1.0F - in}, 1.0F, a);
            BufferRenderer.drawWithGlobalProgram(b.end());
        } else {
            apart(m, w, h, t);
        }
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.defaultBlendFunc();
    }

    private static void picture() {
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.setShaderTexture(0, kept.getColorAttachment());
    }

    private static float smooth(float x) {
        x = MathHelper.clamp(x, 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    private static void quad(BufferBuilder b, Matrix4f m, float[] x, float[] y, float[] u, float[] v, float shade, float a) {
        for (int k = 0; k < 4; k++) {
            b.vertex(m, x[k], y[k], 0.0F).texture(u[k], 1.0F - v[k]).color(shade, shade, shade, a).next();
        }
    }

    /** Where the corners of a piece are at this moment, and how much of it is left to see (in the last cell). */
    private static float[][] now(int i, int j, float w, float h, float t) {
        Piece p = PIECES[j * WIDE + i];
        float[] x = {X[i][j] * w, X[i + 1][j] * w, X[i + 1][j + 1] * w, X[i][j + 1] * w}, y = {Y[i][j] * h, Y[i + 1][j] * h, Y[i + 1][j + 1] * h, Y[i][j + 1] * h};
        float s = t - p.at;
        float seen = 1.0F;
        if (s > 0.0F) {
            // it draws in a little as the threads go, hangs by its last corner and swings, and then drops
            float in = 1.0F - 0.035F * smooth(s / 5.0F);
            float cx = (x[0] + x[2]) / 2.0F, cy = (y[0] + y[2]) / 2.0F;
            float hang = smooth(s / 13.0F) * p.turn * 0.55F * p.side;
            float fall = Math.max(0.0F, s - 11.0F);
            float px = x[p.corner], py = y[p.corner];
            float a = hang + p.side * fall * 0.018F * p.turn;
            float cos = MathHelper.cos(a), sin = MathHelper.sin(a);
            float down = fall * fall * 0.0034F * h * p.drop, away = -p.side * fall * 0.0016F * w;
            float back = 1.0F - Math.min(0.42F, fall * 0.012F);
            for (int k = 0; k < 4; k++) {
                float dx = cx + (x[k] - cx) * in - px, dy = cy + (y[k] - cy) * in - py;
                dx *= back;
                dy *= back;
                x[k] = px + dx * cos - dy * sin + away;
                y[k] = py + dx * sin + dy * cos + down;
            }
            seen = 1.0F - smooth((fall - 12.0F) / 13.0F);
        }
        return new float[][]{x, y, {seen, s}};
    }

    private static void apart(Matrix4f m, float w, float h, float t) {
        Tessellator tess = Tessellator.getInstance();
        float cloth = smooth(t / SEWN);
        // those that have let go are behind those that hold, and a shadow of each lies on what is behind it
        for (int pass = 0; pass < 2; pass++) {
            for (int n = 0; n < PIECES.length; n++) {
                int i = n % WIDE, j = n / WIDE;
                boolean loose = t > PIECES[n].at;
                if (loose != (pass == 0)) {
                    continue;
                }
                float[][] c = now(i, j, w, h, t);
                float seen = c[2][0];
                if (seen <= 0.01F) {
                    continue;
                }
                float[] u = {X[i][j], X[i + 1][j], X[i + 1][j + 1], X[i][j + 1]}, v = {Y[i][j], Y[i + 1][j], Y[i + 1][j + 1], Y[i][j + 1]};
                BufferBuilder b = tess.getBuffer();
                if (loose) {
                    RenderSystem.setShader(GameRenderer::getPositionColorProgram);
                    b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
                    float off = 2.0F + Math.min(7.0F, c[2][1] * 0.35F);
                    for (int k = 0; k < 4; k++) {
                        b.vertex(m, c[0][k] + off * 0.6F, c[1][k] + off, 0.0F).color(0.05F, 0.03F, 0.08F, 0.28F * seen).next();
                    }
                    BufferRenderer.drawWithGlobalProgram(b.end());
                }
                picture();
                b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
                quad(b, m, c[0], c[1], u, v, loose ? 1.0F - Math.min(0.2F, c[2][1] * 0.012F) : 1.0F, seen);
                BufferRenderer.drawWithGlobalProgram(b.end());
                // the weave of it: the threads lie as wide as four of the picture's own dots
                RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
                RenderSystem.setShaderTexture(0, CLOTH);
                b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
                for (int k = 0; k < 4; k++) {
                    b.vertex(m, c[0][k], c[1][k], 0.0F).texture(u[k] * w / 16.0F, v[k] * h / 16.0F).color(1.0F, 1.0F, 1.0F, cloth * 0.42F * seen).next();
                }
                BufferRenderer.drawWithGlobalProgram(b.end());
                hem(m, c, seen, cloth);
            }
        }
        // the threads between those that still hold
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        BufferBuilder b = tess.getBuffer();
        b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        for (int j = 0; j < TALL; j++) {
            for (int i = 0; i < WIDE; i++) {
                float[][] c = now(i, j, w, h, t);
                if (i + 1 < WIDE) {
                    threads(b, m, c, 1, 2, now(i + 1, j, w, h, t), 0, 3, t, Math.min(PIECES[j * WIDE + i].at, PIECES[j * WIDE + i + 1].at), cloth);
                }
                if (j + 1 < TALL) {
                    threads(b, m, c, 3, 2, now(i, j + 1, w, h, t), 0, 1, t, Math.min(PIECES[j * WIDE + i].at, PIECES[(j + 1) * WIDE + i].at), cloth);
                }
            }
        }
        BufferRenderer.drawWithGlobalProgram(b.end());
    }

    /** A turned-in edge about a piece: a line of shade, and a line of light within it. */
    private static void hem(Matrix4f m, float[][] c, float seen, float cloth) {
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        BufferBuilder b = Tessellator.getInstance().getBuffer();
        b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        float cx = (c[0][0] + c[0][2]) / 2.0F, cy = (c[1][0] + c[1][2]) / 2.0F;
        for (int k = 0; k < 4; k++) {
            int n = (k + 1) % 4;
            for (int line = 0; line < 2; line++) {
                float d0 = line * 1.3F, d1 = line * 1.3F + 1.3F;
                float shade = line == 0 ? 0.06F : 1.0F, a = (line == 0 ? 0.5F : 0.16F) * cloth * seen;
                float[] p0 = inward(c[0][k], c[1][k], cx, cy, d0), p1 = inward(c[0][n], c[1][n], cx, cy, d0), q0 = inward(c[0][k], c[1][k], cx, cy, d1), q1 = inward(c[0][n], c[1][n], cx, cy, d1);
                b.vertex(m, p0[0], p0[1], 0.0F).color(shade, shade, shade, a).next();
                b.vertex(m, p1[0], p1[1], 0.0F).color(shade, shade, shade, a).next();
                b.vertex(m, q1[0], q1[1], 0.0F).color(shade, shade, shade, a).next();
                b.vertex(m, q0[0], q0[1], 0.0F).color(shade, shade, shade, a).next();
            }
        }
        BufferRenderer.drawWithGlobalProgram(b.end());
    }

    private static float[] inward(float x, float y, float cx, float cy, float by) {
        float dx = cx - x, dy = cy - y, l = Math.max(1.0F, MathHelper.sqrt(dx * dx + dy * dy));
        return new float[]{x + dx / l * by * 1.35F, y + dy / l * by * 1.35F};
    }

    /** The stitches over one seam: from the edge of the one piece to the edge of the other, golden, each with its two holes. They go one by one as the seam gives. */
    private static void threads(BufferBuilder b, Matrix4f m, float[][] p, int p0, int p1, float[][] q, int q0, int q1, float t, float gives, float cloth) {
        float len = MathHelper.sqrt((p[0][p1] - p[0][p0]) * (p[0][p1] - p[0][p0]) + (p[1][p1] - p[1][p0]) * (p[1][p1] - p[1][p0]));
        int n = Math.max(3, Math.round(len / 9.0F));
        for (int k = 0; k < n; k++) {
            float f = (k + 0.5F) / n;
            // the last of them hold a moment longer than the first
            float left = 1.0F - smooth((t - (gives - 9.0F + f * 11.0F)) / 2.2F);
            float shown = smooth(t / SEWN * 1.8F - f * 0.8F) * left;
            if (shown <= 0.01F) {
                continue;
            }
            float ax = MathHelper.lerp(f, p[0][p0], p[0][p1]), ay = MathHelper.lerp(f, p[1][p0], p[1][p1]), bx = MathHelper.lerp(f, q[0][q0], q[0][q1]), by = MathHelper.lerp(f, q[1][q0], q[1][q1]);
            float sx = (p[0][p1] - p[0][p0]) / len, sy = (p[1][p1] - p[1][p0]) / len, nx = -sy, ny = sx;
            // slantwise over the seam, as a needle goes
            float x0 = ax + nx * 3.4F - sx * 1.6F, y0 = ay + ny * 3.4F - sy * 1.6F, x1 = bx - nx * 3.4F + sx * 1.6F, y1 = by - ny * 3.4F + sy * 1.6F;
            if ((x1 - x0) * (x1 - x0) + (y1 - y0) * (y1 - y0) > 30.0F * 30.0F) {
                continue;
            }
            line(b, m, x0 + 0.5F, y0 + 0.7F, x1 + 0.5F, y1 + 0.7F, 0.9F, 0.08F, 0.05F, 0.04F, 0.45F * shown * cloth);
            line(b, m, x0, y0, x1, y1, 0.75F, 0.98F, 0.86F, 0.55F, 0.95F * shown);
            dot(b, m, x0, y0, 0.9F, 0.8F * shown);
            dot(b, m, x1, y1, 0.9F, 0.8F * shown);
        }
    }

    private static void line(BufferBuilder b, Matrix4f m, float x0, float y0, float x1, float y1, float thick, float r, float g, float bl, float a) {
        float dx = x1 - x0, dy = y1 - y0, l = Math.max(0.01F, MathHelper.sqrt(dx * dx + dy * dy));
        float nx = -dy / l * thick * 0.5F, ny = dx / l * thick * 0.5F;
        b.vertex(m, x0 + nx, y0 + ny, 0.0F).color(r, g, bl, a).next();
        b.vertex(m, x1 + nx, y1 + ny, 0.0F).color(r, g, bl, a).next();
        b.vertex(m, x1 - nx, y1 - ny, 0.0F).color(r, g, bl, a).next();
        b.vertex(m, x0 - nx, y0 - ny, 0.0F).color(r, g, bl, a).next();
    }

    private static void dot(BufferBuilder b, Matrix4f m, float x, float y, float r, float a) {
        b.vertex(m, x - r, y - r, 0.0F).color(0.07F, 0.04F, 0.06F, a).next();
        b.vertex(m, x - r, y + r, 0.0F).color(0.07F, 0.04F, 0.06F, a).next();
        b.vertex(m, x + r, y + r, 0.0F).color(0.07F, 0.04F, 0.06F, a).next();
        b.vertex(m, x + r, y - r, 0.0F).color(0.07F, 0.04F, 0.06F, a).next();
    }
}
