package com.windykindy49.dreamrift.bed.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.entity.CarEntity;
import com.windykindy49.dreamrift.bed.item.Toys;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.night.Shade;
import com.windykindy49.dreamrift.bed.room.Room;
import com.windykindy49.dreamrift.bed.room.Strip;
import com.windykindy49.dreamrift.bed.room.Track;
import java.lang.reflect.Method;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * What of the room is not made of blocks: the door that turns on its hinges, the toy railway, and light. Light is laid on last, over all
 * that has been drawn: that of a torch where it points; that of the moon and of the lamp in the street, which come in by the window with
 * the shadows of its frame and of the branches before it; that of a car, which goes over the ceiling; and the strip from the door, which
 * stands in the air as well as on the floor. Before all of it come the shadows of those who are here (see {@link Shadows}).
 */
public final class RoomLook {
    private static final Identifier WINDOW = Dreamrift.id("textures/misc/bed_window.png"), MOTE = Dreamrift.id("textures/misc/bed_halo.png");
    private static final Identifier DOOR = Dreamrift.id("textures/block/bed_paint_white.png"), BRASS = Dreamrift.id("textures/block/bed_metal_brass.png"), STEEL = Dreamrift.id("textures/block/bed_metal_steel.png"),
        TIE = Dreamrift.id("textures/block/bed_wood_cherry.png");
    /** The window, in the measure of the room: its sides and how far north its glass is. */
    private static final double WX0 = 88.0, WX1 = 140.0, WY0 = 43.0, WY1 = 108.0, WZ = -2.0;
    /** Where the lamp in the street stands, and which way the moon does. */
    private static final double[] LAMP = {277.0, 98.0, -252.0}, MOON = {0.315, 0.56, -1.0};
    private static final float[] FULL = {1.0F, 0.82F, 0.55F, 0.28F, 0.0F, 0.28F, 0.55F, 0.82F};
    private static ShaderProgram light;
    private static Framebuffer depth;

    private RoomLook() {
    }

    static void init() {
        CoreShaderRegistrationCallback.EVENT.register(ctx -> ctx.register(Dreamrift.id("bed_light"), VertexFormats.POSITION_TEXTURE, p -> light = p));
        WorldRenderEvents.AFTER_ENTITIES.register(RoomLook::things);
        WorldRenderEvents.AFTER_TRANSLUCENT.register(Dreads::shadow);
        WorldRenderEvents.LAST.register(RoomLook::lights);
    }

    // ------------------------------------------------------------------ what stands there
    private static void things(WorldRenderContext ctx) {
        if (!Night.in(ctx.world()) || ctx.consumers() == null) {
            return;
        }
        if (!Night.own()) {
            Abroad.things(ctx);
            if (ctx.consumers() instanceof VertexConsumerProvider.Immediate now) {
                now.draw();
            }
            return;
        }
        Vec3d eye = ctx.camera().getPos();
        int plot = Rooms.plotAt(eye.x);
        Vec3d corner = Rooms.at(plot, 0.0, 0.0, 0.0);
        MatrixStack m = ctx.matrixStack();
        m.push();
        m.translate(corner.x - eye.x, corner.y - eye.y, corner.z - eye.z);
        door(m, ctx.consumers(), ctx.tickDelta());
        rails(m, ctx.consumers(), ctx.world(), corner, eye.subtract(corner));
        m.pop();
        if (ctx.consumers() instanceof VertexConsumerProvider.Immediate now) {
            now.drawCurrentLayer();
        }
    }

    /** How far the leaf of the door has turned into the room, in degrees: so far that its edge just meets the southern side of the light. */
    static float leaf(double open) {
        return open <= 0.0 ? 0.0F : (float)(40.0 * Math.pow(open, 0.82));
    }

    private static void door(MatrixStack m, VertexConsumerProvider to, float delta) {
        float turn = leaf(Night.open(delta));
        int full = LightmapTextureManager.pack(0, 15);
        m.push();
        m.translate(200.0F, 0.0F, 216.0F);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(turn));
        // the leaf: forty wide, a hundred high, with two sunk panels; its hinge is at nought and it goes to the north from there
        VertexConsumer c = to.getBuffer(RenderLayer.getEntitySolid(DOOR));
        MatrixStack.Entry e = m.peek();
        // (what is not made of blocks is shaded otherwise than they are, and a leaf of the same paint stood grey in its frame: tipped by this much it has their shade)
        e.getNormalMatrix().rotateZ(-0.21F);
        float w = -39.95F, h = 99.95F, t = 1.1F;
        int body = 0xFFF2F2F2, sunk = 0xFFD6D3CE, lit = 0xFFFFFFFF, shade = 0xFFBDB8B0, side = 0xFFE2DED8;
        Look.box(c, e, -t, 0.12F, w, 0.0F, h, 0.0F, 0.0F, body, full);
        float[][] panels = {{8.0F, 40.0F}, {50.0F, 92.0F}};
        for (float[] p : panels) {
            // a moulding two wide round a sunk field, broad enough to be seen across the whole room; within it the field stands up again
            float a = -5.0F, b = w + 5.0F, y0 = p[0], y1 = p[1], g = 2.0F, up = -t - 0.6F;
            Look.box(c, e, -t - 0.05F, y0 + g, b + g, -t, y1 - g, a - g, 0.0F, sunk, full);
            Look.box(c, e, up, y0, b, -t, y0 + g, a, 0.0F, lit, full);
            Look.box(c, e, up, y1 - g, b, -t, y1, a, 0.0F, shade, full);
            Look.box(c, e, up, y0 + g, a - g, -t, y1 - g, a, 0.0F, side, full);
            Look.box(c, e, up, y0 + g, b, -t, y1 - g, b + g, 0.0F, shade, full);
            Look.box(c, e, -t - 0.35F, y0 + 5.0F, b + 5.0F, -t - 0.05F, y1 - 5.0F, a - 5.0F, 0.0F, lit, full);
        }
        // the knob, and the plate with the keyhole under it
        VertexConsumer brass = to.getBuffer(RenderLayer.getEntitySolid(BRASS));
        Look.box(brass, e, -t - 0.3F, 40.0F, w + 1.4F, -t, 49.0F, w + 4.2F, 0.0F, 0xFFFFFFFF, full);
        Look.box(brass, e, -t - 1.5F, 46.2F, w + 2.4F, -t - 0.3F, 47.2F, w + 3.2F, 0.0F, 0xFFFFFFFF, full);
        for (float[] k : new float[][]{{1.7F, 1.2F, 1.2F}, {1.2F, 1.7F, 1.2F}, {1.2F, 1.2F, 1.7F}, {1.5F, 1.5F, 1.5F}}) {
            Look.box(brass, e, -t - 2.9F - k[0], 46.7F - k[1], w + 2.8F - k[2], -t - 2.9F + k[0], 46.7F + k[1], w + 2.8F + k[2], 0.0F, 0xFFFFFFFF, full);
        }
        VertexConsumer dark = to.getBuffer(RenderLayer.getEntitySolid(Dreamrift.id("textures/block/bed_dark.png")));
        Look.box(dark, e, -t - 0.34F, 41.2F, w + 2.5F, -t - 0.2F, 42.8F, w + 3.1F, 0.0F, 0xFFFFFFFF, full);
        m.pop();
    }

    private static final double STEP = 0.8;
    private static float[][] line;
    private static int[] shone;
    private static int asked;

    /** Rails of tin on ties of red wood: only as much of them as is near enough to be made out. */
    private static void rails(MatrixStack m, VertexConsumerProvider to, ClientWorld world, Vec3d corner, Vec3d eye) {
        if (line == null) {
            int n = (int)Math.ceil(Track.LONG / STEP);
            line = new float[n][];
            shone = new int[n];
            for (int i = 0; i < n; i++) {
                double[] p = Track.at(i * Track.LONG / n);
                line[i] = new float[]{(float)p[0], (float)p[1], (float)p[2], (float)p[3]};
                shone[i] = LightmapTextureManager.pack(0, 15);
            }
        }
        int n = line.length;
        BlockPos.Mutable at = new BlockPos.Mutable();
        for (int k = 0; k < 24; k++) {
            asked = (asked + 1) % n;
            shone[asked] = WorldRenderer.getLightmapCoordinates(world, at.set(corner.x + line[asked][0], corner.y + 0.5, corner.z + line[asked][1]));
        }
        VertexConsumer steel = to.getBuffer(RenderLayer.getEntitySolid(STEEL));
        for (int i = 0; i < n; i++) {
            float[] a = line[i], b = line[(i + 1) % n];
            double q = (a[0] - eye.x) * (a[0] - eye.x) + (a[1] - eye.z) * (a[1] - eye.z);
            if (q > 9000.0) {
                continue;
            }
            for (int side = -1; side <= 1; side += 2) {
                float o = (float)Track.HALF * side;
                rail(steel, m.peek(), a, b, o - 0.075F, o + 0.075F, 0.13F, (float)Track.HIGH, i * (float)STEP, shone[i]);
            }
        }
        VertexConsumer wood = to.getBuffer(RenderLayer.getEntitySolid(TIE));
        for (int i = 0; i < n; i += 2) {
            float[] a = line[i];
            double q = (a[0] - eye.x) * (a[0] - eye.x) + (a[1] - eye.z) * (a[1] - eye.z);
            if (q > 5200.0) {
                continue;
            }
            m.push();
            m.translate(a[0], 0.0F, a[1]);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)Math.toDegrees(Math.atan2(a[2], a[3]))));
            Look.box(wood, m.peek(), -1.3F, 0.005F, -0.24F, 1.3F, 0.14F, 0.24F, i * 0.31F, 0xFFFFFFFF, shone[i]);
            m.pop();
        }
    }

    private static void rail(VertexConsumer c, MatrixStack.Entry e, float[] a, float[] b, float in, float out, float y0, float y1, float along, int l) {
        // to the side of the line is (-dz, dx)
        float ax0 = a[0] - a[3] * in, az0 = a[1] + a[2] * in, ax1 = a[0] - a[3] * out, az1 = a[1] + a[2] * out, bx0 = b[0] - b[3] * in, bz0 = b[1] + b[2] * in, bx1 = b[0] - b[3] * out, bz1 = b[1] + b[2] * out;
        float u0 = along, u1 = along + (float)STEP;
        int o = net.minecraft.client.render.OverlayTexture.DEFAULT_UV;
        Look.corner(c, e.getPositionMatrix(), e.getNormalMatrix(), ax0, y1, az0, u0, 0.0F, 0xFFFFFFFF, l, o, 0, 1, 0);
        Look.corner(c, e.getPositionMatrix(), e.getNormalMatrix(), bx0, y1, bz0, u1, 0.0F, 0xFFFFFFFF, l, o, 0, 1, 0);
        Look.corner(c, e.getPositionMatrix(), e.getNormalMatrix(), bx1, y1, bz1, u1, 0.15F, 0xFFFFFFFF, l, o, 0, 1, 0);
        Look.corner(c, e.getPositionMatrix(), e.getNormalMatrix(), ax1, y1, az1, u0, 0.15F, 0xFFFFFFFF, l, o, 0, 1, 0);
        // the two sides; the culling of the solid layer is on, so each is wound to look outward
        Look.corner(c, e.getPositionMatrix(), e.getNormalMatrix(), ax1, y1, az1, u0, 0.2F, 0xFFC8C8C8, l, o, 0, 1, 0);
        Look.corner(c, e.getPositionMatrix(), e.getNormalMatrix(), bx1, y1, bz1, u1, 0.2F, 0xFFC8C8C8, l, o, 0, 1, 0);
        Look.corner(c, e.getPositionMatrix(), e.getNormalMatrix(), bx1, y0, bz1, u1, 0.42F, 0xFFC8C8C8, l, o, 0, 1, 0);
        Look.corner(c, e.getPositionMatrix(), e.getNormalMatrix(), ax1, y0, az1, u0, 0.42F, 0xFFC8C8C8, l, o, 0, 1, 0);
        Look.corner(c, e.getPositionMatrix(), e.getNormalMatrix(), bx0, y1, bz0, u1, 0.2F, 0xFFC8C8C8, l, o, 0, 1, 0);
        Look.corner(c, e.getPositionMatrix(), e.getNormalMatrix(), ax0, y1, az0, u0, 0.2F, 0xFFC8C8C8, l, o, 0, 1, 0);
        Look.corner(c, e.getPositionMatrix(), e.getNormalMatrix(), ax0, y0, az0, u0, 0.42F, 0xFFC8C8C8, l, o, 0, 1, 0);
        Look.corner(c, e.getPositionMatrix(), e.getNormalMatrix(), bx0, y0, bz0, u1, 0.42F, 0xFFC8C8C8, l, o, 0, 1, 0);
    }

    // ------------------------------------------------------------------ light
    private static Method iris;
    private static Object irisApi;
    private static boolean irisAsked;

    /** Whether shaders of the player's own draw the world: then what is seen is not finished yet when this would be laid on it. */
    static boolean foreign() {
        if (!irisAsked) {
            irisAsked = true;
            if (FabricLoader.getInstance().isModLoaded("iris")) {
                try {
                    Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                    irisApi = api.getMethod("getInstance").invoke(null);
                    iris = api.getMethod("isShaderPackInUse");
                } catch (ReflectiveOperationException e) {
                    Dreamrift.LOG.warn("Iris is there, but cannot be asked whether shaders are on");
                }
            }
        }
        try {
            return iris != null && (Boolean)iris.invoke(irisApi);
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }

    private static void lights(WorldRenderContext ctx) {
        MinecraftClient client = MinecraftClient.getInstance();
        boolean room = Night.in(ctx.world()) && !Abroad.book();
        if (light == null || client.player == null || foreign()) {
            return;
        }
        boolean torches = false;
        for (AbstractClientPlayerEntity p : ctx.world().getPlayers()) {
            torches |= Toys.Torch.shines(p) && p.squaredDistanceTo(client.player) < 9216.0;
        }
        if (!room && !torches) {
            return;
        }
        float delta = ctx.tickDelta();
        Vec3d eye = ctx.camera().getPos();
        begin(client, ctx);
        light.getUniformOrDefault("Casts").set(0);
        if (room) {
            if (Shadows.tell(light, eye, delta)) {
                // what is there comes out darker by so much of itself
                RenderSystem.blendFuncSeparate(GlStateManager.SrcFactor.ZERO, GlStateManager.DstFactor.ONE_MINUS_SRC_COLOR, GlStateManager.SrcFactor.ZERO, GlStateManager.DstFactor.ONE);
                light.getUniformOrDefault("Kind").set(3);
                light.getUniformOrDefault("Way").set(0.11F - 0.085F * Night.fear(delta), 0.0F, 0.0F, 0.0F);
                over();
                multiply();
            }
            Vec3d in = Rooms.local(eye);
            float age = client.world.getTime() % 240000L + delta;
            float dark = Night.dark(delta) * (1.0F - Night.dawn(delta)) * (1.0F - Night.lamp(delta)), late = MathHelper.clamp((Night.evening(delta) - 0.55F) / 0.45F, 0.0F, 1.0F);
            if (dark > 0.01F) {
                // the night light: one warm spot in all that blue. The more afraid the child is, the less far it reaches; and it breathes a little, as a lamp does that is seen half asleep
                float fear = Night.fear(delta), soft = 0.94F + 0.06F * MathHelper.sin(age * 0.045F);
                light.getUniformOrDefault("Kind").set(4);
                double[] lamp = Night.lamp();
                com.windykindy49.dreamrift.bed.room.Theme whose = Abroad.theme();
                light.getUniformOrDefault("Place").set((float)(lamp[0] - in.x), (float)(lamp[1] - in.y), (float)(lamp[2] - in.z), (whose == null ? 58.0F : 72.0F) - 24.0F * fear);
                // (its shadows are those of a lamp that hangs lower)
                light.getUniformOrDefault("Frame").set(0.0F, (float)-(lamp[1] - Shade.hangs(lamp[1], fear)), 0.0F, 0.0F);
                float strong = dark * soft * (1.0F - 0.4F * fear);
                light.getUniformOrDefault("Tint").set((whose == null ? 1.30F : whose.r) * strong, (whose == null ? 0.74F : whose.g) * strong, (whose == null ? 0.02F : whose.b) * strong, 0.42F * strong);
                RenderSystem.blendFuncSeparate(GlStateManager.SrcFactor.DST_COLOR, GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SrcFactor.ZERO, GlStateManager.DstFactor.ONE);
                over();
                over();
                over();
                multiply();
            }
            float moon = Abroad.storm() ? 0.0F : FULL[Night.moon() & 7] * Math.max(dark, late * 0.35F) * (1.0F - Night.dawn(delta));
            float flash = Abroad.flash(delta);
            if (flash > 0.02F) {
                // the flash comes in by the window, and throws the cross of it over floor and wall
                window(in, new double[]{(frame()[0] + frame()[1]) * 0.5 - 260.0, 420.0, frame()[4] - 700.0}, 0.80F, 0.88F, 1.0F, flash, 0.0F, 0.0F, 0.0F, 2);
            }
            // the branches before the window: they sway, and in the third night they reach
            boolean third = Night.number() >= 3 && Night.phase() == NightRun.Phase.DARK;
            float gust = MathHelper.sin(age * 0.013F) * 0.6F + MathHelper.sin(age * 0.031F + 2.0F) * 0.4F;
            float sx = gust * (third ? 0.05F : 0.022F) + MathHelper.sin(age * 0.11F) * 0.004F, sy = MathHelper.sin(age * 0.019F + 1.0F) * (third ? 0.03F : 0.012F);
            if (moon > 0.01F) {
                double[] w = frame();
                window(in, new double[]{(w[0] + w[1]) * 0.5 + MOON[0] * 3000.0, (w[2] + w[3]) * 0.5 + MOON[1] * 3000.0, w[4] + MOON[2] * 3000.0}, 0.50F, 0.66F, 1.0F, moon * 0.95F, sx, sy, Night.own() ? 0.80F : 0.0F, 1);
            }
            if (dark > 0.01F && Night.own()) {
                window(in, LAMP, 1.0F, 0.66F, 0.36F, dark * 0.62F, sx * 1.5F, sy * 1.3F, 0.92F, 1);
            }
            if (Night.car >= 0) {
                float t = (Night.car + delta) / 110.0F;
                float in_ = MathHelper.clamp(t * 6.0F, 0.0F, 1.0F) * MathHelper.clamp((1.0F - t) * 5.0F, 0.0F, 1.0F);
                if (in_ > 0.0F) {
                    // it comes from the west and goes by; the nearer it is the quicker its lights go over
                    double x = -420.0 + 1060.0 * t;
                    window(in, new double[]{x, -74.0, -300.0}, 1.0F, 0.94F, 0.80F, in_, sx * 0.4F, sy * 0.4F, 0.85F, 2);
                }
            }
            float open = Night.open(delta);
            if (open > 0.003F) {
                RenderSystem.blendFuncSeparate(GlStateManager.SrcFactor.ONE, GlStateManager.DstFactor.ONE, GlStateManager.SrcFactor.ZERO, GlStateManager.DstFactor.ONE);
                light.getUniformOrDefault("Kind").set(2);
                light.getUniformOrDefault("Place").set((float)in.x, (float)in.y, (float)in.z, open);
                light.getUniformOrDefault("Tint").set(1.0F, 0.78F, 0.44F, 0.42F * Math.min(1.0F, open * 5.0F) * (0.55F + 0.45F * Night.evening(delta)));
                light.getUniformOrDefault("Sway").set(age * 0.02F, 0.0F, 0.0F, 0.0F);
                over();
                multiply();
            }
        }
        for (AbstractClientPlayerEntity p : ctx.world().getPlayers()) {
            if (Toys.Torch.shines(p) && p.squaredDistanceTo(client.player) < 9216.0) {
                torch(client, p, eye, ctx.camera(), delta);
            }
        }
        end();
        if (room && Night.own()) {
            motes(ctx, Rooms.at(Rooms.plotAt(eye.x), 0.0, 0.0, 0.0), delta);
        }
    }

    private static void begin(MinecraftClient client, WorldRenderContext ctx) {
        Framebuffer main = client.getFramebuffer();
        if (depth == null) {
            depth = new SimpleFramebuffer(main.textureWidth, main.textureHeight, true, MinecraftClient.IS_SYSTEM_MAC);
        } else if (depth.textureWidth != main.textureWidth || depth.textureHeight != main.textureHeight) {
            depth.resize(main.textureWidth, main.textureHeight, MinecraftClient.IS_SYSTEM_MAC);
        }
        depth.copyDepthFrom(main);
        main.beginWrite(false);
        Matrix4f back = new Matrix4f(ctx.projectionMatrix()).mul(ctx.matrixStack().peek().getPositionMatrix()).invert();
        light.getUniformOrDefault("Back").set(back);
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.setShader(() -> light);
        RenderSystem.setShaderTexture(0, depth.getDepthAttachment());
        RenderSystem.setShaderTexture(1, WINDOW);
        multiply();
    }

    /** What is there comes out brighter by so much of itself: so light shows things in their own colours, and does not lie on them like paint. */
    private static void multiply() {
        RenderSystem.blendFuncSeparate(GlStateManager.SrcFactor.DST_COLOR, GlStateManager.DstFactor.ONE, GlStateManager.SrcFactor.ZERO, GlStateManager.DstFactor.ONE);
    }

    private static void over() {
        BufferBuilder b = Tessellator.getInstance().getBuffer();
        b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
        b.vertex(-1.0, -1.0, 0.0).texture(0.0F, 0.0F).next();
        b.vertex(1.0, -1.0, 0.0).texture(1.0F, 0.0F).next();
        b.vertex(1.0, 1.0, 0.0).texture(1.0F, 1.0F).next();
        b.vertex(-1.0, 1.0, 0.0).texture(0.0F, 1.0F).next();
        BufferRenderer.drawWithGlobalProgram(b.end());
    }

    private static void end() {
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
    }

    private static final double[] OWN = {WX0, WX1, WY0, WY1, WZ}, OTHER = {com.windykindy49.dreamrift.bed.room.Nursery.WX0, com.windykindy49.dreamrift.bed.room.Nursery.WX1 + 1, com.windykindy49.dreamrift.bed.room.Nursery.WY0,
        com.windykindy49.dreamrift.bed.room.Nursery.WY1 + 1, com.windykindy49.dreamrift.bed.room.Nursery.Z0 - 1};

    /** The window of the room one is in: its sides, its sill and its lintel, and how far north its glass is. */
    private static double[] frame() {
        return Night.own() ? OWN : OTHER;
    }

    private static void window(Vec3d eye, double[] from, float r, float g, float b, float strong, float sx, float sy, float twigs, int times) {
        light.getUniformOrDefault("Kind").set(1);
        light.getUniformOrDefault("Place").set((float)(from[0] - eye.x), (float)(from[1] - eye.y), (float)(from[2] - eye.z), 1.0F);
        double[] w = frame();
        light.getUniformOrDefault("Frame").set((float)(w[0] - eye.x), (float)(w[1] - eye.x), (float)(w[2] - eye.y), (float)(w[3] - eye.y));
        light.getUniformOrDefault("Tint").set(r, g, b, strong);
        light.getUniformOrDefault("Sway").set((float)(w[4] - eye.z), sx, sy, twigs);
        for (int i = 0; i < times; i++) {
            over();
        }
    }

    private static void torch(MinecraftClient client, PlayerEntity p, Vec3d eye, Camera camera, float delta) {
        ItemStack stack = Toys.Torch.on(p.getMainHandStack()) ? p.getMainHandStack() : p.getOffHandStack();
        Vec3d at, way;
        if (p == client.player && client.options.getPerspective().isFirstPerson()) {
            Vector3f l = camera.getHorizontalPlane(), u = camera.getVerticalPlane(), d = camera.getDiagonalPlane();
            way = new Vec3d(l.x, l.y, l.z);
            // a little to the side of the eye and below it, as a hand is
            at = new Vec3d(-d.x * 0.22 - u.x * 0.26, -d.y * 0.22 - u.y * 0.26, -d.z * 0.22 - u.z * 0.26);
        } else {
            way = p.getRotationVec(delta);
            at = p.getCameraPosVec(delta).add(way.multiply(0.3)).add(0.0, -0.3, 0.0).subtract(eye);
        }
        // when there is little left in it, it begins to fail: yellower, and now and then it is gone for a moment
        int left = Toys.Torch.charge(stack);
        float weak = left < 240 ? 1.0F - left / 240.0F : 0.0F, t = p.age + delta;
        float flick = weak > 0.0F && MathHelper.sin(t * 1.9F) * MathHelper.sin(t * 0.73F + 1.0F) > 0.55F - weak * 0.4F ? 0.35F : 1.0F;
        light.getUniformOrDefault("Kind").set(0);
        light.getUniformOrDefault("Place").set((float)at.x, (float)at.y, (float)at.z, (float)(Toys.Torch.REACH * 1.55));
        light.getUniformOrDefault("Way").set((float)way.x, (float)way.y, (float)way.z, (float)Toys.Torch.WIDE);
        // where it is light anyway a torch shows for little
        boolean room = Night.in(client.world);
        float dim = room ? 0.38F + 0.62F * Math.max(Night.dark(delta) * (1.0F - Night.dawn(delta)), 0.0F) : client.world.isDay() && client.world.isSkyVisible(p.getBlockPos()) ? 0.38F : 1.0F;
        light.getUniformOrDefault("Tint").set(1.0F, 0.86F - 0.10F * weak, 0.58F - 0.22F * weak, flick * dim * (1.0F - weak * 0.45F));
        // it is held low: behind whatever it falls on, a shadow stands up the wall, the higher the more afraid the child is
        light.getUniformOrDefault("Frame").set(0.0F, -0.55F - 0.5F * Night.fear(delta), 0.0F, 0.0F);
        light.getUniformOrDefault("Skip").set(Shadows.place(p));
        over();
        over();
        over();
        light.getUniformOrDefault("Skip").set(-1);
    }

    /** Dust in the light of the door: it hangs there, and drifts, and each speck has its own time to shine. */
    private static void motes(WorldRenderContext ctx, Vec3d corner, float delta) {
        float open = Night.open(delta);
        if (open < 0.02F) {
            return;
        }
        Vec3d eye = ctx.camera().getPos(), in = eye.subtract(corner);
        MatrixStack m = ctx.matrixStack();
        float t = ctx.world().getTime() % 24000L + delta;
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.setShaderTexture(0, MOTE);
        BufferBuilder b = Tessellator.getInstance().getBuffer();
        b.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        Vector3f u = ctx.camera().getVerticalPlane(), d = ctx.camera().getDiagonalPlane();
        Matrix4f p = m.peek().getPositionMatrix();
        // the air is parted into cells of six blocks; those near by have some specks each
        int cx = MathHelper.floor(in.x / 6.0), cy = MathHelper.floor(in.y / 6.0), cz = MathHelper.floor(in.z / 6.0);
        for (int x = cx - 5; x <= cx + 5; x++) {
            for (int y = Math.max(0, cy - 3); y <= cy + 4; y++) {
                for (int z = cz - 5; z <= cz + 5; z++) {
                    for (int k = 0; k < 3; k++) {
                        int h = (x * 73856093 ^ y * 19349663 ^ z * 83492791 ^ k * 1274126177) * 1103515245 + 12345;
                        float a = (h >>> 8 & 255) / 255.0F, c = (h >>> 16 & 255) / 255.0F, e = (h >>> 24 & 255) / 255.0F;
                        double px = (x + (a + t * 0.0011F * (c - 0.5F) + 8.0F) % 1.0F) * 6.0, py = (y + (c + t * 0.0009F * (e - 0.62F) + 32.0F) % 1.0F) * 6.0, pz = (z + (e + t * 0.0010F * (a - 0.5F) + 8.0F) % 1.0F) * 6.0;
                        if (!Strip.in(px, pz, open)) {
                            continue;
                        }
                        double rx = px - in.x, ry = py - in.y, rz = pz - in.z, q = Math.sqrt(rx * rx + ry * ry + rz * rz);
                        float s = 0.018F + 0.03F * a, fade = (float)MathHelper.clamp((30.0 - q) / 12.0, 0.0, 1.0) * (0.35F + 0.65F * Math.max(0.0F, MathHelper.sin(t * (0.02F + 0.03F * c) + e * 6.28F)));
                        int alpha = (int)(fade * 210.0F * Math.min(1.0F, open * 4.0F));
                        if (alpha < 6 || q < 0.4) {
                            continue;
                        }
                        for (int v = 0; v < 4; v++) {
                            float i = v == 0 || v == 3 ? -s : s, j = v < 2 ? -s : s;
                            b.vertex(p, (float)rx + d.x * i + u.x * j, (float)ry + d.y * i + u.y * j, (float)rz + d.z * i + u.z * j).texture(i < 0 ? 0.0F : 1.0F, j < 0 ? 1.0F : 0.0F).color(255, 226, 168, alpha).next();
                        }
                    }
                }
            }
        }
        BufferRenderer.drawWithGlobalProgram(b.end());
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
    }

    /** One does not walk through the leaf of the door, though it is not made of blocks: whoever comes to it is held off. */
    static void pushOff(MinecraftClient client) {
        if (client.player == null || !Night.in(client.world) || !Night.own() || client.player.isSpectator()) {
            return;
        }
        PlayerEntity who = client.player;
        Vec3d p = Rooms.local(who.getPos());
        float open = Night.open(1.0F), turn = leaf(open);
        if (p.x < 166.0 || p.z < 174.0 || p.z > 220.0 || p.y > 98.0 || who.getVehicle() instanceof CarEntity) {
            return;
        }
        // the leaf goes from its hinge at (200, 216) to the north, turned into the room
        double a = Math.toRadians(turn), dx = -Math.sin(a), dz = -Math.cos(a), rx = p.x - 200.0, rz = p.z - 216.0;
        double along = rx * dx + rz * dz, off = rx * dz - rz * dx;
        double half = 1.1 + who.getWidth() * 0.5;
        if (along > -0.5 && along < 40.4 && Math.abs(off) < half) {
            double by = (off >= 0.0 ? half - off : -half - off);
            who.move(net.minecraft.entity.MovementType.SELF, new Vec3d(dz * by, 0.0, -dx * by));
        } else if (p.x > 199.0 && turn < 1.0F) {
            who.move(net.minecraft.entity.MovementType.SELF, new Vec3d(199.0 - p.x, 0.0, 0.0));
        }
    }

    static double wide() {
        return Room.W;
    }
}
