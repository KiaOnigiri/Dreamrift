package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.deep.Diver;
import com.windykindy49.dreamrift.deep.Photos;
import com.windykindy49.dreamrift.deep.net.DeepNet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/**
 * The dark room on the photographer's side: takes the next picture of the world off the screen, before hands and hud are drawn over it, makes it small, packs
 * it and sends it off; and keeps the photographs one has seen, asking the server for those one has not.
 */
public final class PhotoLab {
    static final int W = Photos.WIDE, H = Photos.HIGH;
    /** Half of the height a photograph takes in, as the server reckons it. */
    static final double TALL = Math.tan(Math.toRadians(28.0));
    public static final Identifier STRANGER = DeepClient.picture("entity/deep/stranger"), WHITE = new Identifier("textures/misc/white.png");
    private static final int HOLDS = 160, ASK_AGAIN = 60;

    /** A photograph that is here, or has been asked for. */
    private static final class Kept {
        Identifier texture;
        int asked, used;
        boolean none;
    }

    private static final Map<Integer, Kept> ALL = new HashMap<>();
    private static int now, waiting = -1;
    private static Vec3d stranger;
    /** The flash of the shutter on the screen, counting down. */
    public static int flash;
    /** Half of the height the screen shows, for the finder. */
    static double shown = 0.7;
    private static PlayerEntityModel<LivingEntity> figure;

    private PhotoLab() {
    }

    static void init() {
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (waiting >= 0 && stranger != null && context.consumers() != null) {
                stand(context.matrixStack(), context.consumers(), context.camera().getPos(), stranger);
            }
        });
        WorldRenderEvents.LAST.register(context -> {
            if (context.projectionMatrix().m11() > 0.01F) {
                shown = 1.0 / context.projectionMatrix().m11();
            }
            if (waiting >= 0) {
                int number = waiting;
                waiting = -1;
                stranger = null;
                try {
                    byte[] picture = take();
                    PacketByteBuf buf = PacketByteBufs.create();
                    buf.writeVarInt(number);
                    buf.writeByteArray(picture);
                    ClientPlayNetworking.send(DeepNet.TAKEN, buf);
                    flash = 9;
                } catch (RuntimeException e) {
                    Dreamrift.LOG.warn("A photograph could not be taken", e);
                }
            }
        });
    }

    static void expose(int number, Vec3d who) {
        waiting = number;
        stranger = who;
    }

    static void tick(MinecraftClient client) {
        now++;
        if (flash > 0) {
            flash--;
        }
        if (client.world == null) {
            waiting = -1;
            if (!ALL.isEmpty()) {
                ALL.values().forEach(PhotoLab::drop);
                ALL.clear();
            }
        } else if (ALL.size() > HOLDS && now % 100 == 0) {
            for (Iterator<Kept> it = ALL.values().iterator(); it.hasNext(); ) {
                Kept k = it.next();
                if (now - k.used > 600) {
                    drop(k);
                    it.remove();
                }
            }
        }
    }

    private static void drop(Kept k) {
        if (k.texture != null) {
            MinecraftClient.getInstance().getTextureManager().destroyTexture(k.texture);
        }
    }

    // ---- those that are here
    /** The picture of a photograph, or null while it is on its way or if there is none. */
    public static Identifier texture(int id) {
        Kept k = ALL.computeIfAbsent(id, i -> {
            Kept made = new Kept();
            made.asked = -ASK_AGAIN;
            return made;
        });
        k.used = now;
        if (k.texture == null && !k.none && now - k.asked >= ASK_AGAIN && id > 0 && MinecraftClient.getInstance().getNetworkHandler() != null) {
            k.asked = now;
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeVarInt(id);
            ClientPlayNetworking.send(DeepNet.ASK, buf);
        }
        return k.texture;
    }

    static void come(int id, byte[] picture) {
        Kept k = ALL.computeIfAbsent(id, i -> new Kept());
        k.used = now;
        if (picture.length == 0) {
            k.none = true;
            return;
        }
        NativeImage image = unpack(picture);
        if (image == null) {
            k.none = true;
            return;
        }
        drop(k);
        k.texture = Dreamrift.id("deep_photo/" + id);
        MinecraftClient.getInstance().getTextureManager().registerTexture(k.texture, new NativeImageBackedTexture(image));
    }

    /** For pictures of the screens: lays a photograph in without a server. */
    public static void lay(int id, NativeImage picture) {
        come(id, pack(small(picture, 1.0)));
    }

    public static int id(ItemStack photo) {
        return photo.hasNbt() ? photo.getNbt().getInt("Photo") : 0;
    }

    /** How much of it has faded, 0 to 1. */
    public static float faded(ItemStack photo) {
        return photo.hasNbt() ? MathHelper.clamp(photo.getNbt().getInt("Faded") / (float)Diver.PHOTO_HOLDS, 0.0F, 1.0F) : 0.0F;
    }

    // ---- taking
    private static byte[] take() {
        MinecraftClient client = MinecraftClient.getInstance();
        try (NativeImage whole = ScreenshotRecorder.takeScreenshot(client.getFramebuffer())) {
            client.getFramebuffer().beginWrite(true);
            // the projection tells how much of the height the screen shows; the photograph takes the middle of it
            return pack(small(whole, Math.min(1.0, TALL / shown)));
        }
    }

    /** The middle of a picture, so much of its height, made as small as a photograph: {red, green, blue} by turns, 0 to 255. */
    private static float[] small(NativeImage from, double part) {
        double high = from.getHeight() * part, wide = Math.min(from.getWidth(), high * W / H);
        high = wide * H / W;
        double x0 = (from.getWidth() - wide) / 2.0, y0 = (from.getHeight() - high) / 2.0, sx = wide / W, sy = high / H;
        float[] out = new float[W * H * 3];
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < W; x++) {
                int ax = (int)(x0 + x * sx), bx = Math.max(ax + 1, (int)(x0 + (x + 1) * sx)), ay = (int)(y0 + y * sy), by = Math.max(ay + 1, (int)(y0 + (y + 1) * sy));
                long r = 0, g = 0, b = 0;
                int n = 0, stepX = Math.max(1, (bx - ax) / 4), stepY = Math.max(1, (by - ay) / 4);
                for (int py = ay; py < by; py += stepY) {
                    for (int px = ax; px < bx; px += stepX) {
                        int c = from.getColor(Math.min(px, from.getWidth() - 1), Math.min(py, from.getHeight() - 1));
                        r += c & 255;
                        g += c >> 8 & 255;
                        b += c >> 16 & 255;
                        n++;
                    }
                }
                // printed on paper: black is not quite black there, nor white white, and it is darker towards the corners
                float dx = (x + 0.5F) / W * 2.0F - 1.0F, dy = (y + 0.5F) / H * 2.0F - 1.0F, v = 1.0F - 0.20F * MathHelper.clamp(dx * dx * 0.6F + dy * dy * 0.6F - 0.25F, 0.0F, 1.0F);
                int i = (y * W + x) * 3;
                out[i] = 16.0F + r / (float)n * 0.90F * v;
                out[i + 1] = 15.0F + g / (float)n * 0.90F * v;
                out[i + 2] = 18.0F + b / (float)n * 0.89F * v;
            }
        }
        return out;
    }

    // ---- packing: blocks of four by four with two colours and two between them, and the whole of it deflated
    static byte[] pack(float[] rgb) {
        int bw = W / 4, bh = H / 4;
        byte[] raw = new byte[bw * bh * 8];
        float[][] p = new float[16][3];
        for (int by = 0; by < bh; by++) {
            for (int bx = 0; bx < bw; bx++) {
                float[] mid = new float[3], lo = {255, 255, 255}, hi = {0, 0, 0};
                for (int i = 0; i < 16; i++) {
                    int at = ((by * 4 + i / 4) * W + bx * 4 + i % 4) * 3;
                    for (int c = 0; c < 3; c++) {
                        p[i][c] = MathHelper.clamp(rgb[at + c], 0.0F, 255.0F);
                        mid[c] += p[i][c] / 16.0F;
                        lo[c] = Math.min(lo[c], p[i][c]);
                        hi[c] = Math.max(hi[c], p[i][c]);
                    }
                }
                // the line along which the sixteen differ most
                float[] axis = {hi[0] - lo[0], hi[1] - lo[1], hi[2] - lo[2]};
                for (int turn = 0; turn < 3; turn++) {
                    float[] next = new float[3];
                    for (float[] q : p) {
                        float d = (q[0] - mid[0]) * axis[0] + (q[1] - mid[1]) * axis[1] + (q[2] - mid[2]) * axis[2];
                        for (int c = 0; c < 3; c++) {
                            next[c] += (q[c] - mid[c]) * d;
                        }
                    }
                    float len = MathHelper.sqrt(next[0] * next[0] + next[1] * next[1] + next[2] * next[2]);
                    if (len < 1.0E-3F) {
                        break;
                    }
                    axis = new float[]{next[0] / len, next[1] / len, next[2] / len};
                }
                float len = Math.max(1.0E-4F, MathHelper.sqrt(axis[0] * axis[0] + axis[1] * axis[1] + axis[2] * axis[2])), least = 0.0F, most = 0.0F;
                for (float[] q : p) {
                    float d = ((q[0] - mid[0]) * axis[0] + (q[1] - mid[1]) * axis[1] + (q[2] - mid[2]) * axis[2]) / len;
                    least = Math.min(least, d);
                    most = Math.max(most, d);
                }
                least *= 0.94F;
                most *= 0.94F;
                int a = five(mid, axis, most / len), b = five(mid, axis, least / len);
                if (a < b) {
                    int t = a;
                    a = b;
                    b = t;
                }
                int bits = 0;
                if (a != b) {
                    float[][] four = palette(a, b);
                    for (int i = 0; i < 16; i++) {
                        int best = 0;
                        float off = Float.MAX_VALUE;
                        for (int k = 0; k < 4; k++) {
                            float dr = p[i][0] - four[k][0], dg = p[i][1] - four[k][1], db = p[i][2] - four[k][2], d = dr * dr + dg * dg * 2.0F + db * db;
                            if (d < off) {
                                off = d;
                                best = k;
                            }
                        }
                        bits |= best << i * 2;
                    }
                }
                int n = by * bw + bx, colours = n * 4, ways = bw * bh * 4 + n * 4;
                raw[colours] = (byte)a;
                raw[colours + 1] = (byte)(a >> 8);
                raw[colours + 2] = (byte)b;
                raw[colours + 3] = (byte)(b >> 8);
                for (int i = 0; i < 4; i++) {
                    raw[ways + i] = (byte)(bits >> i * 8);
                }
            }
        }
        Deflater d = new Deflater(9);
        d.setInput(raw);
        d.finish();
        byte[] out = new byte[Photos.BYTES];
        int n = d.deflate(out);
        d.end();
        byte[] cut = new byte[n];
        System.arraycopy(out, 0, cut, 0, n);
        return cut;
    }

    private static int five(float[] mid, float[] axis, float along) {
        int r = Math.round(MathHelper.clamp(mid[0] + axis[0] * along, 0.0F, 255.0F) * 31.0F / 255.0F), g = Math.round(MathHelper.clamp(mid[1] + axis[1] * along, 0.0F, 255.0F) * 63.0F / 255.0F),
            b = Math.round(MathHelper.clamp(mid[2] + axis[2] * along, 0.0F, 255.0F) * 31.0F / 255.0F);
        return r << 11 | g << 5 | b;
    }

    private static float[][] palette(int a, int b) {
        float[] x = {(a >> 11 & 31) * 255.0F / 31.0F, (a >> 5 & 63) * 255.0F / 63.0F, (a & 31) * 255.0F / 31.0F}, y = {(b >> 11 & 31) * 255.0F / 31.0F, (b >> 5 & 63) * 255.0F / 63.0F, (b & 31) * 255.0F / 31.0F};
        return new float[][]{x, y, {(x[0] * 2 + y[0]) / 3, (x[1] * 2 + y[1]) / 3, (x[2] * 2 + y[2]) / 3}, {(x[0] + y[0] * 2) / 3, (x[1] + y[1] * 2) / 3, (x[2] + y[2] * 2) / 3}};
    }

    static NativeImage unpack(byte[] packed) {
        int bw = W / 4, bh = H / 4;
        byte[] raw = new byte[bw * bh * 8];
        Inflater f = new Inflater();
        f.setInput(packed);
        try {
            if (f.inflate(raw) != raw.length) {
                return null;
            }
        } catch (DataFormatException e) {
            return null;
        } finally {
            f.end();
        }
        NativeImage image = new NativeImage(W, H, false);
        for (int n = 0; n < bw * bh; n++) {
            int c = n * 4, w = bw * bh * 4 + n * 4;
            float[][] four = palette(raw[c] & 255 | (raw[c + 1] & 255) << 8, raw[c + 2] & 255 | (raw[c + 3] & 255) << 8);
            for (int i = 0; i < 16; i++) {
                float[] k = four[raw[w + i / 4] >> i % 4 * 2 & 3];
                image.setColor(n % bw * 4 + i % 4, n / bw * 4 + i / 4, 0xFF000000 | Math.round(k[2]) << 16 | Math.round(k[1]) << 8 | Math.round(k[0]));
            }
        }
        return image;
    }

    // ---- showing
    /** Lays a photograph on a flat place of the world, face to -z, from (x0, y0) up to (x1, y1). What has faded of it is white paper. */
    static void lay(MatrixStack matrices, VertexConsumerProvider to, ItemStack photo, int light, float x0, float y0, float x1, float y1, float z) {
        lay(matrices, to, id(photo), faded(photo), light, x0, y0, x1, y1, z);
    }

    static void lay(MatrixStack matrices, VertexConsumerProvider to, int id, float faded, int light, float x0, float y0, float x1, float y1, float z) {
        Identifier picture = texture(id);
        Matrix4f m = matrices.peek().getPositionMatrix();
        if (picture == null) {
            // still in the bath: nothing but a dim shine
            quad(to.getBuffer(RenderLayer.getText(WHITE)), m, x0, y0, x1, y1, z, 0xFF5C6A70, light);
            return;
        }
        quad(to.getBuffer(RenderLayer.getText(picture)), m, x0, y0, x1, y1, z, 0xFFFFFFFF, light);
        if (faded > 0.01F) {
            quad(to.getBuffer(RenderLayer.getText(WHITE)), m, x0, y0, x1, y1, z - 0.003F, (int)(faded * 250.0F) << 24 | 0xE6E0D0, light);
        }
    }

    private static void quad(VertexConsumer v, Matrix4f m, float x0, float y0, float x1, float y1, float z, int argb, int light) {
        int a = argb >>> 24, r = argb >> 16 & 255, g = argb >> 8 & 255, b = argb & 255;
        // seen from -z: right is towards -x
        v.vertex(m, x1, y1, z).color(r, g, b, a).texture(0.0F, 0.0F).light(light).next();
        v.vertex(m, x1, y0, z).color(r, g, b, a).texture(0.0F, 1.0F).light(light).next();
        v.vertex(m, x0, y0, z).color(r, g, b, a).texture(1.0F, 1.0F).light(light).next();
        v.vertex(m, x0, y1, z).color(r, g, b, a).texture(1.0F, 0.0F).light(light).next();
    }

    /** Somebody who is not there. They stand on the ground at a spot and look into the lens, though there is nothing they could look with. */
    private static void stand(MatrixStack matrices, VertexConsumerProvider to, Vec3d eye, Vec3d at) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (figure == null) {
            ModelPart part = client.getEntityModelLoader().getModelPart(EntityModelLayers.PLAYER);
            figure = new PlayerEntityModel<>(part, false);
        }
        figure.setVisible(true);
        figure.child = false;
        for (ModelPart p : List.of(figure.head, figure.hat, figure.body, figure.jacket, figure.leftArm, figure.leftSleeve, figure.rightArm, figure.rightSleeve, figure.leftLeg, figure.leftPants, figure.rightLeg, figure.rightPants)) {
            p.resetTransform();
        }
        figure.head.roll = 0.09F;
        figure.hat.copyTransform(figure.head);
        matrices.push();
        matrices.translate(at.x - eye.x, at.y - eye.y, at.z - eye.z);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation((float)Math.atan2(at.x - eye.x, at.z - eye.z)));
        matrices.scale(-0.9375F, -0.9375F, 0.9375F);
        matrices.translate(0.0F, -1.501F, 0.0F);
        int light = client.world == null ? 0xF000F0 : WorldRenderer.getLightmapCoordinates(client.world, BlockPos.ofFloored(at.add(0.0, 1.0, 0.0)));
        figure.render(matrices, to.getBuffer(figure.getLayer(STRANGER)), light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
        matrices.pop();
    }

    static List<ItemStack> photos(ItemStack album) {
        return new ArrayList<>(com.windykindy49.dreamrift.deep.item.DeepItems.Album.photos(album));
    }
}
