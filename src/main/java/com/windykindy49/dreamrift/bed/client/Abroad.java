package com.windykindy49.dreamrift.bed.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.entity.DreadEntity;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Dread;
import com.windykindy49.dreamrift.bed.room.Nursery;
import com.windykindy49.dreamrift.bed.room.Theme;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** What one sees and hears in the room of another child, and in a book, that there is not in one's own room: which of them it is, how high the water stands there, the flash and what it shows, the floor that goes, and the paper one stands on in place of a sky. */
public final class Abroad {
    /** 0 one's own room, 1 the room of another child, 2 and on the books. */
    private static int kind, told, ended = -1, seed;
    private static Theme theme = Theme.PIRATES;
    private static Dread dread = Dread.HEIGHT;
    private static int flash = -1;
    private static float deep, deepWas, quiet;

    /** A piece of the floor that falls. */
    private static final class Tile {
        final BlockPos at;
        final BlockState[] of = new BlockState[16];
        int age;

        Tile(BlockPos at) {
            this.at = at;
        }
    }

    private static final List<Tile> TILES = new ArrayList<>();

    private Abroad() {
    }

    static void read(int now, PacketByteBuf buf) {
        if (now != kind) {
            forget();
        }
        kind = now;
        if (kind == 1) {
            theme = Theme.of(buf.readByte());
            dread = Dread.of(buf.readByte());
            seed = buf.readVarInt();
            told = buf.readByte();
        } else if (kind > 1) {
            ended = buf.readVarInt();
        }
    }

    static void forget() {
        kind = 0;
        told = 0;
        ended = -1;
        flash = -1;
        deep = deepWas = 0.0F;
        TILES.clear();
    }

    static int kind() {
        return kind;
    }

    /** Whose room it is, or null when one is in none but one's own. */
    static Theme theme() {
        return kind == 1 ? theme : null;
    }

    static Dread dread() {
        return kind == 1 ? dread : null;
    }

    static boolean book() {
        return kind > 1;
    }

    /** How high the water stands on the floor, in blocks. */
    static double deep() {
        return deep;
    }

    static void event(PacketByteBuf buf) {
        MinecraftClient client = MinecraftClient.getInstance();
        int what = buf.readByte();
        if (client.world == null || client.player == null) {
            return;
        }
        switch (what) {
            case 1 -> {
                int x = buf.readVarInt(), z = buf.readVarInt(), plot = Rooms.plotAt(client.player.getX());
                Tile t = new Tile(Rooms.pos(plot, 1, x, -1, z));
                for (int i = 0; i < 16; i++) {
                    t.of[i] = client.world.getBlockState(t.at.add(i % 4, 0, i / 4));
                }
                if (TILES.size() < 40) {
                    TILES.add(t);
                }
            }
            case 2 -> flash = 0;
            default -> {
            }
        }
    }

    static void tick(MinecraftClient client) {
        if (client.world == null || !Night.in(client.world)) {
            if (kind != 0) {
                forget();
            }
            quiet = 0.0F;
            return;
        }
        if (flash >= 0 && ++flash > 40) {
            flash = -1;
        }
        TILES.removeIf(t -> ++t.age > 60);
        deepWas = deep;
        deep += ((kind == 1 && dread == Dread.WATER ? told : 0) - deep) * 0.1F;
        // near her nothing is to be heard
        float want = 0.0F;
        if (kind == 1 && dread == Dread.SILENCE && Night.phase() == NightRun.Phase.DARK && client.player != null) {
            for (net.minecraft.entity.Entity e : client.world.getEntities()) {
                if (e instanceof DreadEntity d && d.state() < 3) {
                    want = Math.max(want, 1.0F - (float)MathHelper.clamp((client.gameRenderer.getCamera().getPos().distanceTo(d.getPos().add(0.0, 4.0, 0.0)) - 7.0) / 9.0, 0.0, 1.0));
                }
            }
        }
        float was = quiet;
        quiet += (want - quiet) * 0.2F;
        if (quiet < 0.01F) {
            quiet = 0.0F;
        }
        if (Math.abs(quiet - was) > 0.004F) {
            // (what is sounding already has to be told as well)
            for (SoundCategory c : new SoundCategory[]{SoundCategory.AMBIENT, SoundCategory.BLOCKS, SoundCategory.PLAYERS, SoundCategory.NEUTRAL, SoundCategory.MUSIC}) {
                client.getSoundManager().updateSoundVolume(c, client.options.getSoundVolume(c));
            }
        }
    }

    /** How much of everything is to be heard here: all of it, or, close to her who has no mouth, nothing. */
    public static float heard() {
        return 1.0F - quiet;
    }

    /** How bright the flash is just now: it comes twice, as such things do, and what it has shown stays before one's eyes a little longer. */
    static float flash(float delta) {
        if (flash < 0) {
            return 0.0F;
        }
        float t = flash + delta;
        return t < 3.0F ? 1.0F : t < 5.0F ? 0.25F : t < 8.0F ? 0.9F : Math.max(0.0F, 0.9F * (float)Math.exp(-(t - 8.0F) / 4.5F));
    }

    // ------------------------------------------------------------------ the floor that goes
    static void things(WorldRenderContext ctx) {
        if (TILES.isEmpty() || ctx.consumers() == null) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        Vec3d eye = ctx.camera().getPos();
        MatrixStack m = ctx.matrixStack();
        for (Tile t : TILES) {
            float age = t.age + ctx.tickDelta(), down = age * age * 0.045F;
            int turn = (t.at.getX() * 31 + t.at.getZ() * 17 & 7) - 3, light = WorldRenderer.getLightmapCoordinates(ctx.world(), t.at.up());
            m.push();
            m.translate(t.at.getX() + 2.0 - eye.x, t.at.getY() - down - eye.y, t.at.getZ() + 2.0 - eye.z);
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(turn * age * 1.1F));
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((3 - Math.abs(turn)) * age * 1.3F));
            float k = age > 44.0F ? 1.0F - (age - 44.0F) / 16.0F : 1.0F;
            m.scale(k, k, k);
            for (int i = 0; i < 16; i++) {
                if (!t.of[i].isAir()) {
                    m.push();
                    m.translate(i % 4 - 2.0, 0.0, i / 4 - 2.0);
                    client.getBlockRenderManager().renderBlockAsEntity(t.of[i], m, ctx.consumers(), light, OverlayTexture.DEFAULT_UV);
                    m.pop();
                }
            }
            m.pop();
        }
    }

    // ------------------------------------------------------------------ what is behind the window, and round a page
    private static final Identifier RAIN = Dreamrift.id("textures/environment/bed_rain.png");

    private static Identifier view(Theme t) {
        return Dreamrift.id("textures/environment/bed_view_" + t.id + ".png");
    }

    /** The colour of the paper beyond the page, above and below. */
    private static float[][] paper() {
        return switch (kind) {
            case 2 -> new float[][]{{0.55F, 0.72F, 0.80F}, {0.96F, 0.92F, 0.80F}};
            case 3 -> new float[][]{{0.93F, 0.76F, 0.70F}, {0.98F, 0.92F, 0.80F}};
            default -> new float[][]{{0.99F, 0.98F, 0.95F}, {0.93F, 0.91F, 0.87F}};
        };
    }

    static Vec3d air() {
        float[] p = paper()[1];
        return new Vec3d(p[0], p[1], p[2]);
    }

    /** Round a page there is only paper: lighter towards the ground, with the dots of the print on it. */
    static void page(MatrixStack m) {
        float[][] c = paper();
        Matrix4f p = m.peek().getPositionMatrix();
        BufferBuilder b = Tessellator.getInstance().getBuffer();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        float r = 60.0F;
        for (int i = 0; i < 4; i++) {
            float x0 = i == 0 || i == 3 ? -r : r, z0 = i < 2 ? -r : r, x1 = i < 2 ? r : -r, z1 = i == 0 || i == 3 ? -r : r;
            b.vertex(p, x0, r, z0).color(c[0][0], c[0][1], c[0][2], 1.0F).next();
            b.vertex(p, x0, -4.0F, z0).color(c[1][0], c[1][1], c[1][2], 1.0F).next();
            b.vertex(p, x1, -4.0F, z1).color(c[1][0], c[1][1], c[1][2], 1.0F).next();
            b.vertex(p, x1, r, z1).color(c[0][0], c[0][1], c[0][2], 1.0F).next();
            b.vertex(p, x0, -4.0F, z0).color(c[1][0], c[1][1], c[1][2], 1.0F).next();
            b.vertex(p, x0, -r, z0).color(c[1][0] * 0.62F, c[1][1] * 0.56F, c[1][2] * 0.50F, 1.0F).next();
            b.vertex(p, x1, -r, z1).color(c[1][0] * 0.62F, c[1][1] * 0.56F, c[1][2] * 0.50F, 1.0F).next();
            b.vertex(p, x1, -4.0F, z1).color(c[1][0], c[1][1], c[1][2], 1.0F).next();
        }
        for (float y : new float[]{r, -r}) {
            float k = y > 0.0F ? 1.0F : 0.0F;
            float cr = k > 0 ? c[0][0] : c[1][0] * 0.62F, cg = k > 0 ? c[0][1] : c[1][1] * 0.56F, cb = k > 0 ? c[0][2] : c[1][2] * 0.50F;
            b.vertex(p, -r, y, -r).color(cr, cg, cb, 1.0F).next();
            b.vertex(p, -r, y, r).color(cr, cg, cb, 1.0F).next();
            b.vertex(p, r, y, r).color(cr, cg, cb, 1.0F).next();
            b.vertex(p, r, y, -r).color(cr, cg, cb, 1.0F).next();
        }
        BufferRenderer.drawWithGlobalProgram(b.end());
    }

    /** What stands before the sky outside of this child's window; and the rain on the glass. {@code p}: a tenth of the measure of the room. */
    static void view(MatrixStack m, float day, float age, float delta) {
        Matrix4f p = m.peek().getPositionMatrix();
        BufferBuilder b = Tessellator.getInstance().getBuffer();
        float lit = Math.min(1.0F, 0.34F + 0.66F * day + flash(delta) * 0.5F);
        int c = (int)(255.0F * lit);
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        flat(b, p, view(theme), -170.0F, -40.0F, -60.0F, 330.0F, 110.0F, 0.0F, 0.0F, 1.0F, 1.0F, c, 255);
        if (dread == Dread.STORM) {
            for (int i = 0; i < 2; i++) {
                float run = age * (0.055F + i * 0.02F) % 1.0F;
                flat(b, p, RAIN, 20.0F - i * 30.0F, 10.0F, 112.0F - i * 24.0F, 140.0F + i * 30.0F, 90.0F, i * 0.3F, -run, i * 0.3F + 4.0F, -run + 2.6F, (int)(150 + 105 * flash(delta)), 120);
            }
        }
    }

    private static void flat(BufferBuilder b, Matrix4f p, Identifier what, float x0, float y0, float z, float x1, float y1, float u0, float v0, float u1, float v1, int c, int a) {
        RenderSystem.setShaderTexture(0, what);
        b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        b.vertex(p, x0, y1, z).texture(u0, v0).color(c, c, c, a).next();
        b.vertex(p, x0, y0, z).texture(u0, v1).color(c, c, c, a).next();
        b.vertex(p, x1, y0, z).texture(u1, v1).color(c, c, c, a).next();
        b.vertex(p, x1, y1, z).texture(u1, v0).color(c, c, c, a).next();
        BufferRenderer.drawWithGlobalProgram(b.end());
    }

    /** The wall the window is in, for whoever looks past the blocks of it: so nothing of the sky is seen but by the window. */
    static void wall(Matrix4f p, Vec3d air, float delta) {
        float f = flash(delta) * 0.35F;
        float r = (float)Math.min(1.0, air.x + f), g = (float)Math.min(1.0, air.y + f), l = (float)Math.min(1.0, air.z + f), z = Nursery.Z0 - 2.0F, far = 1400.0F;
        float x0 = Nursery.WX0 - 2, x1 = Nursery.WX1 + 3, y0 = Nursery.WY0 - 2, y1 = Nursery.WY1 + 3;
        BufferBuilder b = Tessellator.getInstance().getBuffer();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        for (float[] q : new float[][]{{-far, -far, x0, far}, {x1, -far, far, far}, {x0, -far, x1, y0}, {x0, y1, x1, far}}) {
            b.vertex(p, q[0], q[3], z).color(r, g, l, 1.0F).next();
            b.vertex(p, q[0], q[1], z).color(r, g, l, 1.0F).next();
            b.vertex(p, q[2], q[1], z).color(r, g, l, 1.0F).next();
            b.vertex(p, q[2], q[3], z).color(r, g, l, 1.0F).next();
        }
        BufferRenderer.drawWithGlobalProgram(b.end());
    }

    static boolean storm() {
        return kind == 1 && dread == Dread.STORM;
    }

    static int seed() {
        return seed;
    }

    static boolean over() {
        return ended >= 0;
    }
}
