package com.windykindy49.dreamrift.waking.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.waking.WakingThings;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** What a false morning lays over the world for the eyes of its dreamer: shadows that point at the sun, the shadow of somebody else under the cat, a window with the night in it. */
public final class Decals {
    private static final Identifier SHADE = Dreamrift.id("textures/misc/waking_shade.png"), MAN = Dreamrift.id("textures/misc/waking_shadow.png"), NIGHT = Dreamrift.id("textures/misc/waking_night.png"),
        DEEP = Dreamrift.id("textures/misc/waking_deep.png"), PRINT = Dreamrift.id("textures/misc/waking_print.png"), DROP = Dreamrift.id("textures/misc/waking_drop.png");

    private Decals() {
    }

    static void init() {
        WorldRenderEvents.AFTER_ENTITIES.register(Decals::draw);
    }

    private static void draw(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (WakingClient.kind == 0 || client.world == null || context.matrixStack() == null || context.consumers() == null) {
            return;
        }
        MatrixStack matrices = context.matrixStack();
        Vec3d cam = context.camera().getPos();
        matrices.push();
        matrices.translate(-cam.x, -cam.y, -cam.z);
        Canvases.draw(context, matrices, cam);
        WakingClient.Shown s = WakingClient.odd("shadow_sun");
        if (s != null) {
            shadows(client.world, matrices, context.consumers(), s, context.tickDelta(), cam);
        }
        s = WakingClient.odd("window_night");
        if (s != null) {
            night(client.world, matrices, context.consumers(), s, NIGHT, 0.0F);
        }
        s = WakingClient.odd("window_deep");
        if (s != null) {
            // the light in it wanders a little, as light does under water
            night(client.world, matrices, context.consumers(), s, DEEP, MathHelper.sin((client.world.getTime() % 6283L + context.tickDelta()) * 0.02F) * 0.045F);
        }
        s = WakingClient.odd("footprints");
        if (s != null) {
            prints(client.world, matrices, context.consumers(), s);
        }
        s = WakingClient.odd("drop_hangs");
        if (s != null && !s.at.isEmpty()) {
            drop(client.world, matrices, context, s.at.get(0));
        }
        s = WakingClient.odd("cat_shadow");
        if (s != null) {
            for (int id : s.whom) {
                Entity e = client.world.getEntityById(id);
                if (e != null && e.squaredDistanceTo(cam) < 48.0 * 48.0) {
                    man(client.world, matrices, context.consumers(), e, context.tickDelta());
                }
            }
        }
        matrices.pop();
    }

    // ------------------------------------------------------------------------------------------------ shadows

    /** The height of the ground a shadow would lie on at this column, near this height; NaN if something stands in the way or there is nothing there. */
    private static double ground(ClientWorld world, int x, int z, int y) {
        BlockPos.Mutable p = new BlockPos.Mutable(x, y, z);
        if (world.getBlockState(p).isOpaqueFullCube(world, p)) {
            return Double.NaN;
        }
        for (int d = 0; d < 3; d++) {
            p.setY(y - 1 - d);
            BlockState st = world.getBlockState(p);
            double top = st.getCollisionShape(world, p).getMax(Direction.Axis.Y);
            if (top > 0.4 && !st.isIn(BlockTags.FENCES)) {
                return p.getY() + Math.min(1.0, top);
            }
        }
        return Double.NaN;
    }

    private static void shadows(ClientWorld world, MatrixStack matrices, VertexConsumerProvider consumers, WakingClient.Shown s, float delta, Vec3d cam) {
        float a = world.getSkyAngleRadians(delta);
        double sx = -MathHelper.sin(a), sy = MathHelper.cos(a);
        if (sy < 0.04) {
            return;
        }
        // one block of height throws so much of a shadow: long in the morning, and not for ever
        double reach = MathHelper.clamp(Math.abs(sx) / sy, 0.25, 3.6);
        int to = sx >= 0.0 ? 1 : -1;
        float dark = (float)MathHelper.clamp(sy * 3.0, 0.25, 0.42);
        VertexConsumer v = consumers.getBuffer(RenderLayer.getEntityTranslucent(SHADE));
        for (BlockPos p : s.at) {
            if (p.getSquaredDistance(cam) > 44.0 * 44.0) {
                continue;
            }
            BlockState st = world.getBlockState(p);
            if (st.getBlock() instanceof FenceBlock) {
                strip(world, matrices, v, p, to, to > 0 ? 0.625 : 0.375, reach, 0.375, 0.625, 0.0, 1.0, dark);
                for (double[] rail : new double[][]{{0.375, 0.5625}, {0.75, 0.9375}}) {
                    double z0 = st.get(FenceBlock.NORTH) ? 0.0 : 0.375, z1 = st.get(FenceBlock.SOUTH) ? 1.0 : 0.625;
                    if (z1 - z0 > 0.3) {
                        strip(world, matrices, v, p, to, 0.5, reach, z0, z1, rail[0], rail[1], dark);
                    }
                }
            } else {
                // a tree: its trunk, and the round dark of the crown at the end of it
                int low = p.getY();
                while (world.getBlockState(new BlockPos(p.getX(), low - 1, p.getZ())).isIn(BlockTags.LOGS)) {
                    low--;
                }
                BlockPos foot = new BlockPos(p.getX(), low, p.getZ());
                double tall = p.getY() - low + 1;
                double run = Math.min(9.0, tall * reach);
                strip(world, matrices, v, foot, to, to > 0 ? 1.0 : 0.0, 1.0, 0.12, 0.88, 0.0, run, dark);
                for (int k = 0; k < 5; k++) {
                    double w = new double[]{1.4, 2.1, 2.4, 2.1, 1.4}[k];
                    strip(world, matrices, v, foot, to, (to > 0 ? 1.0 : 0.0) + to * (run - 0.4 + k * 0.9), 1.0, 0.5 - w, 0.5 + w, 0.0, 0.9, dark);
                }
            }
        }
    }

    /**
     * A strip of shadow on the ground beside this block, towards the sun: across from z0 to z1 of it, along from the shadow of the height h0 to that of h1.
     * It is laid block by block, on the ground as it lies.
     */
    private static void strip(ClientWorld world, MatrixStack matrices, VertexConsumer v, BlockPos by, int to, double from, double reach, double z0, double z1, double h0, double h1, float dark) {
        double x0 = by.getX() + (from + to * h0 * reach), x1 = by.getX() + (from + to * h1 * reach);
        double lo = Math.min(x0, x1), hi = Math.max(x0, x1), wz0 = by.getZ() + z0, wz1 = by.getZ() + z1;
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f n = matrices.peek().getNormalMatrix();
        for (int cx = MathHelper.floor(lo); cx < hi; cx++) {
            for (int cz = MathHelper.floor(wz0); cz < wz1; cz++) {
                double y = ground(world, cx, cz, by.getY());
                if (Double.isNaN(y)) {
                    continue;
                }
                float ax = (float)Math.max(lo, cx), bx = (float)Math.min(hi, cx + 1), az = (float)Math.max(wz0, cz), bz = (float)Math.min(wz1, cz + 1);
                if (bx - ax < 0.001F || bz - az < 0.001F) {
                    continue;
                }
                int light = WorldRenderer.getLightmapCoordinates(world, BlockPos.ofFloored(cx, y + 0.01, cz));
                float up = (float)y + 0.012F;
                // it thins towards its end
                float da = dark * fade(ax, by.getX() + 0.5, reach), db = dark * fade(bx, by.getX() + 0.5, reach);
                vertex(v, m, n, ax, up, az, 0.1F, 0.1F, 0.05F, 0.06F, 0.12F, da, light);
                vertex(v, m, n, ax, up, bz, 0.1F, 0.9F, 0.05F, 0.06F, 0.12F, da, light);
                vertex(v, m, n, bx, up, bz, 0.9F, 0.9F, 0.05F, 0.06F, 0.12F, db, light);
                vertex(v, m, n, bx, up, az, 0.9F, 0.1F, 0.05F, 0.06F, 0.12F, db, light);
            }
        }
    }

    private static float fade(double x, double from, double reach) {
        return (float)MathHelper.clamp(1.12 - Math.abs(x - from) / Math.max(3.0, reach * 2.6), 0.3, 1.0);
    }

    private static void vertex(VertexConsumer v, Matrix4f m, Matrix3f n, float x, float y, float z, float u, float w, float r, float g, float b, float a, int light) {
        v.vertex(m, x, y, z).color(r, g, b, a).texture(u, w).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, 0.0F, 1.0F, 0.0F).next();
    }

    /** Not its own: a man's, tall and still, lying away from it over the floor. */
    private static void man(ClientWorld world, MatrixStack matrices, VertexConsumerProvider consumers, Entity e, float delta) {
        Vec3d at = e.getLerpedPos(delta);
        double y = Double.NaN;
        BlockPos p = BlockPos.ofFloored(at.x, at.y + 0.1, at.z);
        for (int d = 0; d < 2 && Double.isNaN(y); d++) {
            y = ground(world, p.getX(), p.getZ(), p.getY() - d);
        }
        if (Double.isNaN(y) || at.y - y > 1.2) {
            return;
        }
        VertexConsumer v = consumers.getBuffer(RenderLayer.getEntityTranslucent(MAN));
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f n = matrices.peek().getNormalMatrix();
        // cut into slices, each laid on the ground where it falls; it stops at a wall as a shadow does not, for it is a flat thing
        double turned = Math.toRadians(e.getId() == manOf ? MathHelper.lerpAngleDegrees(delta, manWas, manYaw) : 180.0F), dx = -Math.sin(turned), dz = Math.cos(turned), half = 0.52;
        for (int k = 0; k < SLICES; k++) {
            double r0 = -0.14 + LONG * k / SLICES, r1 = -0.14 + LONG * (k + 1) / SLICES, mid = (r0 + r1) / 2.0;
            double g = ground(world, MathHelper.floor(at.x + dx * mid), MathHelper.floor(at.z + dz * mid), MathHelper.floor(y + 0.02));
            if (Double.isNaN(g) || Math.abs(g - y) > 1.01) {
                break;
            }
            int light = WorldRenderer.getLightmapCoordinates(world, BlockPos.ofFloored(at.x + dx * mid, g + 0.01, at.z + dz * mid));
            float v0 = 1.0F - (float)k / SLICES, v1 = 1.0F - (float)(k + 1) / SLICES, up = (float)g + 0.014F, a = 0.84F;
            double sx = -dz * half, sz = dx * half;
            vertex(v, m, n, (float)(at.x + dx * r1 + sx), up, (float)(at.z + dz * r1 + sz), 1.0F, v1, 1.0F, 1.0F, 1.0F, a, light);
            vertex(v, m, n, (float)(at.x + dx * r0 + sx), up, (float)(at.z + dz * r0 + sz), 1.0F, v0, 1.0F, 1.0F, 1.0F, a, light);
            vertex(v, m, n, (float)(at.x + dx * r0 - sx), up, (float)(at.z + dz * r0 - sz), 0.0F, v0, 1.0F, 1.0F, 1.0F, a, light);
            vertex(v, m, n, (float)(at.x + dx * r1 - sx), up, (float)(at.z + dz * r1 - sz), 0.0F, v1, 1.0F, 1.0F, 1.0F, a, light);
        }
    }

    private static final int SLICES = 24;
    private static final double LONG = 2.9;
    /** Whose that shadow is, which way it lies, which way it lay a tick ago, and which way it is turning. */
    private static int manOf = -1;
    private static float manYaw, manWas, manTo;

    /** How much of the shadow there is room for if it lies that way. */
    private static int room(ClientWorld world, Entity e, float yaw) {
        double t = Math.toRadians(yaw);
        int y = MathHelper.floor(e.getY() + 0.1), n = 0;
        for (int k = 0; k < SLICES; k++, n++) {
            double r = -0.14 + LONG * (k + 0.5) / SLICES, g = ground(world, MathHelper.floor(e.getX() - Math.sin(t) * r), MathHelper.floor(e.getZ() + Math.cos(t) * r), y);
            if (Double.isNaN(g) || Math.abs(g - e.getY()) > 1.01) {
                break;
            }
        }
        return n;
    }

    /** It lies away from the morning sun, as a shadow would. Where a wall is in its way it goes slowly round to where there is room for it. */
    private static void turn(ClientWorld world, Entity e) {
        if (e.getId() != manOf) {
            manOf = e.getId();
            manTo = best(world, e, 90.0F);
            manYaw = manTo;
        }
        manWas = manYaw;
        if (world.getTime() % 5L == 0L && room(world, e, manTo) < SLICES * 2 / 3) {
            manTo = best(world, e, manTo);
        }
        manYaw += MathHelper.clamp(MathHelper.wrapDegrees(manTo - manYaw), -2.4F, 2.4F);
    }

    private static float best(ClientWorld world, Entity e, float now) {
        float yaw = now;
        int most = room(world, e, now);
        for (int k = 1; k < 8 && most < SLICES; k++) {
            // (the nearest way round first)
            float to = now + (k % 2 == 0 ? -1 : 1) * ((k + 1) / 2) * 45.0F;
            int n = room(world, e, to);
            if (n > most + 3) {
                most = n;
                yaw = to;
            }
        }
        return yaw;
    }

    // ------------------------------------------------------------------------------------------------ the window

    /** It is night in this one window, and in no other. It can be seen from the room only. */
    private static void night(ClientWorld world, MatrixStack matrices, VertexConsumerProvider consumers, WakingClient.Shown s, Identifier picture, float sway) {
        // (to the right of whoever looks out of it: so the picture is the right way round, and its face is towards the room)
        Direction out = Direction.byId(s.told.getInt("out")), along = out.rotateYClockwise();
        int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE, low = Integer.MAX_VALUE, high = Integer.MIN_VALUE;
        for (BlockPos p : s.at) {
            int a = p.getX() * along.getOffsetX() + p.getZ() * along.getOffsetZ();
            lo = Math.min(lo, a);
            hi = Math.max(hi, a);
            low = Math.min(low, p.getY());
            high = Math.max(high, p.getY());
        }
        float size = Math.max(hi - lo + 1, high - low + 1);
        VertexConsumer v = consumers.getBuffer(RenderLayer.getEntitySolid(picture));
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f n = matrices.peek().getNormalMatrix();
        for (BlockPos p : s.at) {
            if (world.getBlockState(p).isAir()) {
                continue;
            }
            int a = p.getX() * along.getOffsetX() + p.getZ() * along.getOffsetZ();
            // the pane is in the middle of its block: the night stands close behind it
            Vec3d mid = Vec3d.ofCenter(p).add(out.getOffsetX() * 0.09, 0.0, out.getOffsetZ() * 0.09);
            // (a window with a sway in it is drawn from a little within the picture, so that its rim never shows)
            float in = sway == 0.0F ? 0.0F : 0.06F, u0 = in + (a - lo) / size * (1.0F - 2.0F * in) + sway, u1 = in + (a - lo + 1) / size * (1.0F - 2.0F * in) + sway, v0 = (high - p.getY()) / size, v1 = (high - p.getY() + 1) / size;
            float ax = along.getOffsetX() * 0.5F, az = along.getOffsetZ() * 0.5F;
            float x = (float)mid.x, y = (float)mid.y, z = (float)mid.z;
            int light = LightmapTextureManager.MAX_LIGHT_COORDINATE;
            float nx = -out.getOffsetX(), nz = -out.getOffsetZ();
            for (float[] c : new float[][]{{-ax, 0.5F, -az, u0, v0}, {-ax, -0.5F, -az, u0, v1}, {ax, -0.5F, az, u1, v1}, {ax, 0.5F, az, u1, v0}}) {
                v.vertex(m, x + c[0], y + c[1], z + c[2]).color(1.0F, 1.0F, 1.0F, 1.0F).texture(c[3], c[4]).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, nx, 0.0F, nz).next();
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ somebody has gone barefoot and wet

    private static void prints(ClientWorld world, MatrixStack matrices, VertexConsumerProvider consumers, WakingClient.Shown s) {
        VertexConsumer v = consumers.getBuffer(RenderLayer.getEntityTranslucent(PRINT));
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f n = matrices.peek().getNormalMatrix();
        net.minecraft.nbt.NbtList all = s.told.getList("prints", net.minecraft.nbt.NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < all.size(); i++) {
            net.minecraft.nbt.NbtCompound one = all.getCompound(i);
            double x = one.getDouble("x") + WakingClient.shift, y = one.getDouble("y"), z = one.getDouble("z");
            float yaw = (float)Math.toRadians(one.getFloat("yaw"));
            boolean left = i % 2 == 0;
            // the way they go, and across it
            float fx = -MathHelper.sin(yaw), fz = MathHelper.cos(yaw), rx = -fz, rz = fx;
            float ox = (float)x + rx * (left ? -0.13F : 0.13F), oz = (float)z + rz * (left ? -0.13F : 0.13F), up = (float)y + 0.011F + (i & 3) * 0.0006F;
            int light = WorldRenderer.getLightmapCoordinates(world, BlockPos.ofFloored(x, y + 0.1, z));
            float half = 0.125F, along = 0.1875F, u0 = left ? 0.0F : 1.0F, u1 = 1.0F - u0;
            vertex(v, m, n, ox - rx * half + fx * along, up, oz - rz * half + fz * along, u0, 0.0F, 1.0F, 1.0F, 1.0F, 0.72F, light);
            vertex(v, m, n, ox - rx * half - fx * along, up, oz - rz * half - fz * along, u0, 1.0F, 1.0F, 1.0F, 1.0F, 0.72F, light);
            vertex(v, m, n, ox + rx * half - fx * along, up, oz + rz * half - fz * along, u1, 1.0F, 1.0F, 1.0F, 1.0F, 0.72F, light);
            vertex(v, m, n, ox + rx * half + fx * along, up, oz + rz * half + fz * along, u1, 0.0F, 1.0F, 1.0F, 1.0F, 0.72F, light);
        }
    }

    /** One drop of water that has not fallen. It trembles a little. */
    private static void drop(ClientWorld world, MatrixStack matrices, WorldRenderContext context, BlockPos at) {
        float t = (world.getTime() % 100000L) + context.tickDelta(), wide = 1.0F + MathHelper.sin(t * 0.21F) * 0.05F;
        matrices.push();
        matrices.translate(at.getX() + 0.5, at.getY() + 0.5 + MathHelper.sin(t * 0.05F) * 0.012, at.getZ() + 0.5);
        matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotationDegrees(-context.camera().getYaw()));
        VertexConsumer v = context.consumers().getBuffer(RenderLayer.getEntityTranslucent(DROP));
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f n = matrices.peek().getNormalMatrix();
        int light = Math.max(WorldRenderer.getLightmapCoordinates(world, at), LightmapTextureManager.pack(9, 0));
        float w = 0.125F * wide, h = 0.15625F / wide;
        vertex(v, m, n, w, h, 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 0.95F, light);
        vertex(v, m, n, w, -h, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.95F, light);
        vertex(v, m, n, -w, -h, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.95F, light);
        vertex(v, m, n, -w, h, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 0.95F, light);
        matrices.pop();
    }

    // ------------------------------------------------------------------------------------------------ and in the air

    static void tick(MinecraftClient client) {
        if (WakingClient.kind == 0 || client.player == null) {
            return;
        }
        var r = client.world.random;
        WakingClient.Shown man = WakingClient.odd("cat_shadow");
        Entity beast = man == null || man.whom.isEmpty() ? null : client.world.getEntityById(man.whom.iterator().next());
        if (beast != null) {
            turn(client.world, beast);
        }
        WakingClient.Shown s = WakingClient.odd("leaves_up");
        if (s != null && !s.at.isEmpty()) {
            for (int k = 0; k < Math.min(3, s.at.size()); k++) {
                BlockPos top = s.at.get(r.nextInt(s.at.size()));
                if (r.nextInt(3) != 0 || top.getSquaredDistance(client.player.getPos()) > 40.0 * 40.0) {
                    continue;
                }
                double x = top.getX() + 0.5 + (r.nextDouble() - 0.5) * 6.0, z = top.getZ() + 0.5 + (r.nextDouble() - 0.5) * 6.0;
                BlockPos.Mutable p = new BlockPos.Mutable(MathHelper.floor(x), top.getY() + 5, MathHelper.floor(z));
                while (p.getY() > top.getY() - 6 && !(client.world.getBlockState(p).getBlock() instanceof LeavesBlock)) {
                    p.move(Direction.DOWN);
                }
                double crown = p.getY();
                while (p.getY() > top.getY() - 14 && client.world.getBlockState(p).getCollisionShape(client.world, p).isEmpty() | client.world.getBlockState(p).getBlock() instanceof LeavesBlock) {
                    p.move(Direction.DOWN);
                }
                if (crown - p.getY() > 2.0) {
                    client.world.addParticle(WakingThings.LEAF_PARTICLE, x, p.getY() + 1.04, z, 0.0, crown + 0.2, 0.0);
                }
            }
        }
        s = WakingClient.odd("rain_alone");
        if (s != null && !s.at.isEmpty()) {
            BlockPos at = s.at.get(0);
            for (int k = 0; k < 5; k++) {
                client.world.addParticle(ModParticles.RISING_RAIN, at.getX() - 1.0 + r.nextDouble() * 3.0, at.getY() + 0.05 + r.nextDouble() * 0.6, at.getZ() - 1.0 + r.nextDouble() * 3.0, 0.0, 0.0, 0.0);
            }
        }
        s = WakingClient.odd("well_up");
        if (s != null && !s.at.isEmpty()) {
            BlockPos at = s.at.get(0);
            for (int k = 0; k < 3; k++) {
                client.world.addParticle(net.minecraft.particle.ParticleTypes.SPLASH, at.getX() + 0.5 + (r.nextDouble() - 0.5) * 0.7, at.getY() + 3.95, at.getZ() + 0.5 + (r.nextDouble() - 0.5) * 0.7, 0.0, 0.12, 0.0);
            }
            if (client.world.getTime() % 27L == 0L) {
                client.world.playSound(at.getX() + 0.5, at.getY() + 2.0, at.getZ() + 0.5, net.minecraft.sound.SoundEvents.BLOCK_BUBBLE_COLUMN_UPWARDS_AMBIENT, net.minecraft.sound.SoundCategory.BLOCKS, 0.7F, 1.0F, false);
            }
        }
    }
}
