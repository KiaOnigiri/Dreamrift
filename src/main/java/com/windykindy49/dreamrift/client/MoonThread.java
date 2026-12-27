package com.windykindy49.dreamrift.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.block.MoonNailBlock;
import com.windykindy49.dreamrift.entity.SleeplessEntity;
import com.windykindy49.dreamrift.net.Net;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.joml.Matrix4f;

/**
 * The thread the moon hangs by. It is drawn from the head of the nail to the middle of the moon, wherever one looks from; it hums, it has a light running along it, and it
 * shakes when somebody pulls. In a dream the moon hangs by it as well, and there one does not see where it ends.
 */
public final class MoonThread {
    /** Where the nail stands, or null while the moon goes as it always has; and how far it is in. */
    public static BlockPos nail;
    private static int notches;
    /** How many of them sit on the moon, and pull from there. */
    private static int beyond;
    /** Another nail with a thread of its own, or null: from here nobody can tell which of the two it is that holds. */
    private static BlockPos other;
    private static final net.minecraft.util.Identifier PULLERS = com.windykindy49.dreamrift.Dreamrift.id("textures/environment/moon_pullers.png");
    /** How hard the thread shakes, dying away; and since when it has been there, for it is drawn up from the ground. */
    private static float shake;
    private static long since, last;
    private static final int PIECES = 72;

    private MoonThread() {
    }

    public static void init() {
        ClientPlayNetworking.registerGlobalReceiver(Net.NAIL, (client, handler, buf, sender) -> {
            BlockPos pos = buf.readBoolean() ? buf.readBlockPos() : null;
            int n = buf.readVarInt(), far = buf.readVarInt();
            BlockPos second = buf.readBoolean() ? buf.readBlockPos() : null;
            client.execute(() -> {
                if (pos != null && !pos.equals(nail)) {
                    since = net.minecraft.util.Util.getMeasuringTimeMs();
                    shake = 1.0F;
                } else if (n != notches || far > beyond) {
                    shake = 1.0F;
                }
                nail = pos;
                notches = n;
                beyond = pos == null ? 0 : far;
                other = pos == null ? null : second;
            });
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> nail = null));
        com.windykindy49.dreamrift.guard.Still.by((world, pos, what, set) -> world.isClient() && world.getRegistryKey() == World.OVERWORLD ? com.windykindy49.dreamrift.core.BorrowedNight.stands(nail, pos, what) : null);
        WorldRenderEvents.AFTER_TRANSLUCENT.register(MoonThread::draw);
    }

    /** How far the thread shakes now, from 0 to 1: read by the sky of the dream too. */
    public static float shaking() {
        long now = net.minecraft.util.Util.getMeasuringTimeMs();
        if (now != last) {
            shake *= (float)Math.pow(0.998, Math.min(200L, Math.max(0L, now - last)));
            last = now;
        }
        return shake;
    }

    /** How much of its way up the thread has gone, from 0 to 1. */
    public static float grown() {
        return MathHelper.clamp((net.minecraft.util.Util.getMeasuringTimeMs() - since) / 1400.0F, 0.0F, 1.0F);
    }

    private static void draw(WorldRenderContext context) {
        ClientWorld world = context.world();
        if (nail == null || world == null || world.getRegistryKey() != World.OVERWORLD || context.matrixStack() == null) {
            return;
        }
        Vec3d cam = context.camera().getPos();
        float delta = context.tickDelta();
        Vec3d from = head(world, nail, cam), second = other == null ? null : head(world, other, cam);
        if (from == null) {
            return;
        }
        // the moon stands over against the sun, as far off as one can still draw
        float turn = world.getSkyAngle(delta) * MathHelper.TAU;
        double far = Math.min(700.0, context.gameRenderer().getFarPlaneDistance() * 0.9);
        Vec3d moon = new Vec3d(MathHelper.sin(turn), -MathHelper.cos(turn), 0.0).multiply(far);
        if (moon.y < 0.0) {
            return;
        }
        float time = (float)(world.getTime() % 24000L) + delta, shaking = shaking(), grown = grown();
        int tugs = 0;
        MatrixStack matrices = context.matrixStack();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        Matrix4f m = matrices.peek().getPositionMatrix();
        // whoever gets no nearer has a thread of their own in their hands, made fast to this one over their heads
        for (SleeplessEntity s : world.getEntitiesByClass(SleeplessEntity.class, new Box(nail).expand(40.0), e -> e.hands() > 0)) {
            tugs++;
            if (s.hands() == 1) {
                Vec3d p = s.getLerpedPos(delta).subtract(cam), hand = p.add(new Vec3d(0.0, 1.95, 0.45).multiply(s.drawn(delta)).rotateY((float)Math.toRadians(-s.bodyYaw)));
                // (each pulls at the thread it is nearer to)
                Vec3d foot = second != null && p.squaredDistanceTo(second) < p.squaredDistanceTo(from) ? second : from;
                Vec3d knot = along(foot, moon, 0.0, far, 9.0 + (s.getId() & 3) * 1.5, time, shaking);
                strand(buffer, m, k -> hand.lerp(knot, k).add(0.0, -0.9 * k * (1.0 - k) - 0.05 * MathHelper.sin(time * 0.6F + s.getId()) * k, 0.0), 14, 1.0F, 0.55F, time, 1.0F);
            }
        }
        float pulled = Math.min(1.0F, shaking + tugs * 0.12F + heave(time) * Math.min(0.8F, beyond * 0.2F));
        strand(buffer, m, k -> along(from, moon, k, far, -1.0, time, pulled), PIECES, grown, 0.95F, time, 1.0F);
        if (second != null) {
            strand(buffer, m, k -> along(second, moon, k, far, -1.0, time + 37.0F, pulled), PIECES, grown, 0.95F, time, 1.0F);
        }
        if (beyond > 0 && grown >= 1.0F) {
            Vec3d look = moon.normalize(), down = from.subtract(look.multiply(from.dotProduct(look)));
            sitters(buffer, m, moon, down.length() < 1.0E-3 ? new Vec3d(0.0, 0.0, 1.0) : down.normalize(), far * 0.01, time);
        }
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
    }

    /** Where the thread is tied, as one sees it; null if there is no nail where one ought to be. */
    private static Vec3d head(ClientWorld world, BlockPos at, Vec3d cam) {
        BlockState state = world.isChunkLoaded(at) ? world.getBlockState(at) : null;
        boolean there = state != null && state.getBlock() instanceof MoonNailBlock;
        if (state != null && !there && Math.abs(at.getX() - cam.x) < 64.0 && Math.abs(at.getZ() - cam.z) < 64.0) {
            return null;
        }
        return new Vec3d(at.getX() + 0.5 - cam.x, at.getY() + (there ? MoonNailBlock.head(state) : 0.4) - cam.y, at.getZ() + 0.5 - cam.z);
    }

    private interface Way {
        Vec3d at(double k);
    }

    /** How hard those on the moon lean back just now, from 0 to 1: all of them together, twice in a long breath. */
    private static float heave(float time) {
        return beyond <= 0 ? 0.0F : Math.max(0.0F, MathHelper.sin(time * 0.11F));
    }

    /**
     * Those who found nowhere to stand down here. They sit in a row on the face of the moon, one behind another, and lean on the thread; and those there is no room for up there
     * hang on it below. {@code down} is which way the nail lies from the moon, as one sees it, and {@code unit} a hundredth of how far off the moon is: its face is ten of them across.
     */
    private static void sitters(BufferBuilder buffer, Matrix4f m, Vec3d moon, Vec3d down, double unit, float time) {
        // the thread goes on over the face of the moon, dark against it
        Vec3d end = moon.subtract(down.multiply(unit * 4.7));
        strand(buffer, m, k -> moon.lerp(end, k), 6, 1.0F, 1.0F, time, 0.34F);
        float heave = heave(time);
        int frame = heave < 0.25F ? 0 : heave < 0.72F ? 1 : 2;
        Vec3d head = moon.normalize().crossProduct(down).normalize();
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.setShaderTexture(0, PULLERS);
        buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        double size = 2.8 * unit;
        for (int i = 0; i < Math.min(beyond, 10); i++) {
            // four of them on the moon, from its lower edge up, and the next below them, one under another
            double at = (i < 4 ? 3.9 - 2.5 * i : 3.9 + 2.5 * (i - 3)) - 0.45 * heave + 0.12 * MathHelper.sin(time * 0.05F + i * 1.9F);
            // (their hands are half a texel over the middle of the picture, and it is the hands that lie on the thread)
            Vec3d c = moon.add(down.multiply(at * unit)).subtract(head.multiply(size * 0.5 / 12.0)), x = down.multiply(size * 0.5), y = head.multiply(size * 0.5);
            float u = (frame + i % 2) % 3 / 3.0F, light = i < 4 ? 1.0F : 1.6F;
            corner(buffer, m, c.add(x).add(y), u, 0.0F, light);
            corner(buffer, m, c.add(x).subtract(y), u, 1.0F, light);
            corner(buffer, m, c.subtract(x).subtract(y), u + 1.0F / 3.0F, 1.0F, light);
            corner(buffer, m, c.subtract(x).add(y), u + 1.0F / 3.0F, 0.0F, light);
        }
        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }

    private static void corner(BufferBuilder buffer, Matrix4f m, Vec3d p, float u, float v, float light) {
        float l = Math.min(1.0F, light);
        buffer.vertex(m, (float)p.x, (float)p.y, (float)p.z).texture(u, v).color(l, l, l, 1.0F).next();
    }

    /** A spot of the thread: so much of the way, or, if it is asked in blocks, so many up from the nail. It hangs a little, and trembles most in the middle of what one can see of it. */
    private static Vec3d along(Vec3d from, Vec3d moon, double k, double far, double blocks, float time, float shaking) {
        double t = blocks >= 0.0 ? blocks / far : k * k;
        Vec3d p = from.lerp(moon, t);
        double near = t * far, sway = Math.min(1.0, near / 6.0) * (0.02 + near * 0.0012);
        double a = Math.sin(time * 0.05 + near * 0.05) * sway + Math.sin(time * 2.9 - near * 0.7) * sway * 1.6 * shaking;
        double b = Math.cos(time * 0.043 + near * 0.043) * sway + Math.cos(time * 3.3 - near * 0.6) * sway * 1.6 * shaking;
        return p.add(a, 0.0, b);
    }

    /** A thread as wide as a thread is, but never less than one can see. */
    private static void strand(BufferBuilder buffer, Matrix4f m, Way way, int pieces, float grown, float strong, float time, float light) {
        buffer.begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
        Vec3d before = way.at(0.0);
        for (int i = 0; i <= pieces; i++) {
            double k = i / (double)pieces * grown;
            Vec3d p = i == 0 ? before : way.at(k), next = way.at(Math.min(1.0, k + 0.01));
            Vec3d side = next.subtract(p).crossProduct(p);
            double len = side.length();
            side = len < 1.0E-6 ? new Vec3d(1.0, 0.0, 0.0) : side.multiply(1.0 / len);
            double off = p.length(), w = Math.max(0.011, off * 0.00105);
            // lights run up it, one after another
            float run = MathHelper.sin((float)(off * 0.35 - time * 0.45));
            float bright = light * (0.80F + 0.20F * run * run * run), a = strong * (0.72F + 0.28F * run);
            buffer.vertex(m, (float)(p.x + side.x * w), (float)(p.y + side.y * w), (float)(p.z + side.z * w)).color(0.86F * bright, 0.93F * bright, bright, a).next();
            buffer.vertex(m, (float)(p.x - side.x * w), (float)(p.y - side.y * w), (float)(p.z - side.z * w)).color(0.86F * bright, 0.93F * bright, bright, a).next();
        }
        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }

    /**
     * In a dream the moon hangs by it too: drawn in the sky, from the moon straight down into the mist. {@code angle} is how far the moon has been turned, in degrees, and
     * {@code size} half of how large it is.
     */
    public static void inDream(Matrix4f base, float angle, float r, float size, float time) {
        if (nail == null) {
            return;
        }
        float a = angle * 0.017453292F, shaking = shaking();
        Vec3d moon = new Vec3d(-MathHelper.sin(a) * r, MathHelper.cos(a) * r, 0.0);
        if (moon.y < r * 0.05) {
            return;
        }
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        buffer.begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
        Vec3d foot = new Vec3d(moon.x * 0.94 + r * 0.05, -r * 0.35, r * 0.04);
        int n = 40;
        for (int i = 0; i <= n; i++) {
            double k = i / (double)n * grown();
            Vec3d p = moon.lerp(foot, k), next = moon.lerp(foot, k + 0.01), side = next.subtract(p).crossProduct(p).normalize();
            double sway = Math.sin(k * Math.PI) * r * (0.004 * Math.sin(time * 0.04 + k * 5.0) + 0.012 * shaking * Math.sin(time * 2.6 + k * 26.0));
            p = p.add(side.multiply(sway));
            float light = 0.75F + 0.25F * MathHelper.sin((float)(k * 34.0 + time * 0.30F)), clear = (float)(0.85 * (1.0 - k * 0.9));
            double w = r * 0.0016;
            buffer.vertex(base, (float)(p.x + side.x * w), (float)(p.y + side.y * w), (float)(p.z + side.z * w)).color(0.88F * light, 0.94F * light, light, clear).next();
            buffer.vertex(base, (float)(p.x - side.x * w), (float)(p.y - side.y * w), (float)(p.z - side.z * w)).color(0.88F * light, 0.94F * light, light, clear).next();
        }
        BufferRenderer.drawWithGlobalProgram(buffer.end());
        if (beyond > 0) {
            Vec3d look = moon.normalize(), down = foot.subtract(look.multiply(foot.dotProduct(look))).normalize();
            sitters(buffer, base, moon, down, size * 0.2, time);
        }
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
