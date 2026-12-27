package com.windykindy49.dreamrift.hotel.own.client;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.VertexSorter;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.FogShape;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.TexturedRenderLayers;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.client.seam.Seam;
import com.windykindy49.dreamrift.hotel.own.Own;
import com.windykindy49.dreamrift.hotel.own.OwnNet;
import com.windykindy49.dreamrift.hotel.own.OwnPlateEntity;

/**
 * An open door that leads into another world, for whoever stands before it. What is behind it is drawn as it would be seen from where one stands, and laid into the doorway;
 * one walks through, and for as long as the other world is still on its way that same picture is all round. No screen comes between, and nothing one was doing is broken off.
 * Where the picture cannot be had there is light in the doorway.
 */
public final class Beyond {
    /** A door that stands open, with both its ends. */
    private static final class Door {
        final int id;
        final RegistryKey<World> outer;
        final BlockPos door, inner;
        final Direction in;
        final int room, yard;
        final float turn;
        /** How far the light in it has come up, for whoever only sees that. */
        float glow, glowBefore;

        Door(int id, RegistryKey<World> outer, BlockPos door, Direction in, BlockPos inner, int room, int yard) {
            this.id = id;
            this.outer = outer;
            this.door = door;
            this.in = in;
            this.inner = inner;
            this.room = room;
            this.yard = yard;
            this.turn = MathHelper.wrapDegrees(Direction.SOUTH.asRotation() - in.asRotation());
        }

        /** Which end of it is in this world: 1 the outer, -1 the inner, 0 neither. */
        int end(World world) {
            return world.getRegistryKey() == this.outer ? 1 : Own.is(world) ? -1 : 0;
        }

        BlockPos here(int end) {
            return end > 0 ? this.door : this.inner;
        }

        BlockPos there(int end) {
            return end > 0 ? this.inner : this.door;
        }

        /** Which way one walks through it from this end. */
        Direction way(int end) {
            return end > 0 ? this.in : Direction.NORTH;
        }

        Scene scene(int end) {
            return SCENES.get(end > 0 ? this.room : this.yard);
        }

        float turn(int end) {
            return end > 0 ? this.turn : -this.turn;
        }
    }

    /** Somebody is on their way from the one world to the other. */
    private static final class Passing {
        final Scene scene;
        final int end;
        final Door door;
        int ticks, there;
        /** How many pictures have been drawn since the ground under one is there, how much of what is before one's eyes is drawn up, and since when that has been so. */
        int drawn, up, since;
        boolean told, landed, placed;
        float shown = 1.0F, shownBefore = 1.0F;
        boolean fading;
        /** Where one would be by now, had this side of the door not come to its end behind it, and where a tick ago; how far one goes in a tick, and which way one looked then. */
        Vec3d walked, before, pace;
        float paceYaw;
        // what the one who goes was doing
        Vec3d at, was, velocity;
        float yaw, pitch, bodyYaw, headYaw;

        Passing(Door door, int end, Scene scene) {
            this.door = door;
            this.end = end;
            this.scene = scene;
            ClientPlayerEntity p = MinecraftClient.getInstance().player;
            this.walked = p.getPos();
            this.before = new Vec3d(p.prevX, p.prevY, p.prevZ);
            this.pace = new Vec3d(p.getX() - p.prevX, 0.0, p.getZ() - p.prevZ);
            this.paceYaw = p.getYaw();
        }

        /** By how much farther through the door one would go in a tick at the pace one had, than one does against the wall. */
        private Vec3d more(ClientPlayerEntity p, Vec3d step) {
            Direction w = this.door.way(this.end);
            Vec3d v = Beyond.turned(this.pace, p.getYaw() - this.paceYaw).subtract(step);
            double by = Math.max(0.0, v.x * w.getOffsetX() + v.z * w.getOffsetZ());
            return new Vec3d(w.getOffsetX() * by, 0.0, w.getOffsetZ() * by);
        }

        /**
         * A tick more on the way, till the server has said its word: behind the threshold is a wall, or whatever stands behind a door in somebody's house, and one goes on all the same, by the ground
         * of the other side.
         */
        void walk(ClientPlayerEntity p) {
            this.before = this.walked;
            Vec3d step = new Vec3d(p.getX() - p.prevX, 0.0, p.getZ() - p.prevZ);
            if (p.horizontalCollision) {
                step = step.add(this.more(p, step));
                if (p.input.movementForward == 0.0F && p.input.movementSideways == 0.0F) {
                    // (whoever lets go comes to a stand)
                    this.pace = this.pace.multiply(0.546);
                }
            } else {
                this.pace = step;
                this.paceYaw = p.getYaw();
            }
            Vec3d to = over(this.door, this.end, new Vec3d(this.walked.x + step.x, p.getY(), this.walked.z + step.z)), stands = up(p, this.scene, to);
            if (stands == null) {
                this.pace = Vec3d.ZERO;
                return;
            }
            this.walked = new Vec3d(this.walked.x + step.x, p.getY() + stands.y - to.y, this.walked.z + step.z);
        }
    }

    private static final Map<Integer, Scene> SCENES = new HashMap<>();
    private static final Map<Integer, Integer> UNUSED = new HashMap<>();
    private static final Map<Integer, Door> DOORS = new LinkedHashMap<>();
    private static Passing passing;
    private static Framebuffer picture;
    private static ShaderProgram gate;
    private static VertexConsumerProvider.Immediate hands;

    private Beyond() {
    }

    static void init() {
        CoreShaderRegistrationCallback.EVENT.register(ctx -> ctx.register(Dreamrift.id("own_gate"), VertexFormats.POSITION_COLOR, p -> gate = p));
        WorldRenderEvents.AFTER_ENTITIES.register(Beyond::slits);
        WorldRenderEvents.AFTER_ENTITIES.register(Beyond::doorways);
        WorldRenderEvents.LAST.register(Beyond::around);
        Seam.covers(Beyond::passing);
        ClientPlayNetworking.registerGlobalReceiver(OwnNet.SIGHT, (client, handler, buf, sender) -> {
            int id = buf.readVarInt();
            Scene s = Scene.read(id, buf.readByteArray());
            client.execute(() -> {
                if (s != null) {
                    Scene old = SCENES.put(id, s);
                    if (old != null) {
                        old.close();
                    }
                    s.build();
                }
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(OwnNet.OPEN, (client, handler, buf, sender) -> {
            Door d = new Door(buf.readVarInt(), buf.readRegistryKey(RegistryKeys.WORLD), buf.readBlockPos(), Direction.fromHorizontal(buf.readByte()), buf.readBlockPos(), buf.readVarInt(), buf.readVarInt());
            client.execute(() -> DOORS.put(d.id, d));
        });
        ClientPlayNetworking.registerGlobalReceiver(OwnNet.SHUT, (client, handler, buf, sender) -> {
            int id = buf.readVarInt();
            client.execute(() -> DOORS.remove(id));
        });
        ClientPlayNetworking.registerGlobalReceiver(OwnNet.CROSS, (client, handler, buf, sender) -> {
            int id = buf.readVarInt();
            boolean inwards = buf.readBoolean();
            client.execute(() -> cross(id, inwards));
        });
    }

    static void forget() {
        SCENES.values().forEach(Scene::close);
        SCENES.clear();
        UNUSED.clear();
        DOORS.clear();
        passing = null;
    }

    // ------------------------------------------------------------------------------------------------ on the way

    /** Whether this door stands open and there is another world behind it. */
    static boolean open(World world, BlockPos door) {
        for (Door d : DOORS.values()) {
            if (d.end(world) > 0 && d.door.equals(door)) {
                return true;
            }
        }
        return false;
    }

    /** Whether one is on the way through a door just now, and the next world comes without any screen before it. */
    public static boolean passing() {
        return passing != null && passing.told && !passing.fading;
    }

    /** The server says that one goes through. */
    private static void cross(int id, boolean inwards) {
        Door d = DOORS.get(id);
        int end = inwards ? 1 : -1;
        Scene s = d == null ? null : d.scene(end);
        if (s == null || !s.ready() || OwnClient.foreign()) {
            // (then the last picture is held, as it is anywhere else on the way from one world to another)
            passing = null;
            return;
        }
        if (passing == null || passing.door != d || passing.end != end) {
            passing = new Passing(d, end, s);
        }
        passing.told = true;
        passing.ticks = 0;
    }

    /** The game is about to be told of the other world: what one is doing at this moment goes on there. */
    public static void leaving(ClientPlayerEntity p) {
        if (!passing() || p == null) {
            return;
        }
        Passing g = passing;
        g.at = g.walked;
        g.was = g.before;
        // (whoever stands against a wall has no speed left, but one has been walking on)
        g.velocity = p.horizontalCollision ? p.getVelocity().add(g.more(p, Vec3d.ZERO).multiply(0.546)) : p.getVelocity();
        g.yaw = p.getYaw();
        g.pitch = p.getPitch();
        g.bodyYaw = p.bodyYaw;
        g.headYaw = p.headYaw;
        was = p;
    }

    private static ClientPlayerEntity was;

    /** The other world is there, and one stands in it with nothing in one's hands yet: they are filled with what they held. */
    public static void landed(ClientPlayerEntity p) {
        ClientPlayerEntity old = was;
        was = null;
        if (!passing() || p == null || old == null || old == p) {
            return;
        }
        p.getInventory().clone(old.getInventory());
        p.getHungerManager().setFoodLevel(old.getHungerManager().getFoodLevel());
        p.getHungerManager().setSaturationLevel(old.getHungerManager().getSaturationLevel());
        p.experienceLevel = old.experienceLevel;
        p.experienceProgress = old.experienceProgress;
        p.horizontalSpeed = old.horizontalSpeed;
        p.prevHorizontalSpeed = old.prevHorizontalSpeed;
        p.strideDistance = old.strideDistance;
        p.prevStrideDistance = old.prevStrideDistance;
        p.age = old.age;
        passing.landed = true;
        passing.ticks = 0;
        stand(p, passing, true);
    }

    /** One has been set down: the step one was in the middle of is finished on this side. */
    public static void placed(ClientPlayerEntity p) {
        Passing g = passing;
        if (g == null || !g.landed || g.placed || p == null || g.at == null) {
            return;
        }
        g.placed = true;
        // (the server has set one down where it last knew one to be: that is a step behind)
        stand(p, g, over(g.door, g.end, g.at).squaredDistanceTo(p.getPos()) < 9.0);
    }

    private static void stand(ClientPlayerEntity p, Passing g, boolean at) {
        float turn = g.door.turn(g.end);
        Vec3d to = at ? up(p, g.scene, over(g.door, g.end, g.at)) : null;
        if (to != null) {
            Vec3d was = over(g.door, g.end, g.was);
            p.setPosition(to);
            p.prevX = p.lastRenderX = was.x;
            p.prevY = p.lastRenderY = was.y;
            p.prevZ = p.lastRenderZ = was.z;
        }
        p.setYaw(g.yaw + turn);
        p.setPitch(g.pitch);
        p.prevYaw = p.getYaw();
        p.prevPitch = p.getPitch();
        p.setBodyYaw(g.bodyYaw + turn);
        p.setHeadYaw(g.headYaw + turn);
        p.prevBodyYaw = p.bodyYaw;
        p.prevHeadYaw = p.headYaw;
        p.renderYaw = p.lastRenderYaw = p.getYaw();
        p.renderPitch = p.lastRenderPitch = p.getPitch();
        p.setVelocity(turned(g.velocity, turn));
    }

    /**
     * Where one comes to stand there: up from a carpet or a step that one's feet would be in, for one has walked the last of the way on the ground of this side, and the server will not have
     * anybody stand in a thing. Null if it is something one does not step onto: then one is where the server has put one.
     */
    private static Vec3d up(ClientPlayerEntity p, Scene s, Vec3d to) {
        Box box = p.getDimensions(p.getPose()).getBoxAt(to).contract(1.0E-4);
        double up = to.y;
        for (BlockPos q : BlockPos.iterate(BlockPos.ofFloored(box.minX, box.minY - 1.0, box.minZ), BlockPos.ofFloored(box.maxX, box.maxY, box.maxZ))) {
            if (q.getX() == s.door.getX() && q.getZ() == s.door.getZ()) {
                // (the door itself stands open, whatever it did when it was looked at)
                continue;
            }
            for (Box b : s.getBlockState(q).getCollisionShape(s, q, ShapeContext.of(p)).getBoundingBoxes()) {
                Box at = b.offset(q);
                if (at.intersects(box)) {
                    if (at.maxY > to.y + p.getStepHeight()) {
                        return null;
                    }
                    up = Math.max(up, at.maxY);
                }
            }
        }
        return new Vec3d(to.x, up, to.z);
    }

    private static Vec3d turned(Vec3d v, float degrees) {
        double a = Math.toRadians(degrees), c = Math.cos(a), s = Math.sin(a);
        return new Vec3d(v.x * c - v.z * s, v.y, v.x * s + v.z * c);
    }

    private static Vec3d middle(BlockPos door) {
        return new Vec3d(door.getX() + 0.5, door.getY(), door.getZ() + 0.5);
    }

    /** Where a point of this world is on the other side of a door. */
    private static Vec3d over(Door d, int end, Vec3d at) {
        return middle(d.there(end)).add(turned(at.subtract(middle(d.here(end))), d.turn(end)));
    }

    /** How far behind the threshold a point is, and how far from the middle of it to the side. */
    private static double[] seen(Door d, int end, Vec3d at) {
        Vec3d r = at.subtract(middle(d.here(end)));
        Direction w = d.way(end);
        return new double[]{r.x * w.getOffsetX() + r.z * w.getOffsetZ(), r.x * w.getOffsetZ() - r.z * w.getOffsetX(), r.y};
    }

    static void tick(MinecraftClient client) {
        SCENES.values().forEach(Scene::tick);
        for (Door d : DOORS.values()) {
            d.glowBefore = d.glow;
            d.glow = Math.min(1.0F, d.glow + 0.12F);
        }
        // what nobody looks at any more is let go of after a while
        for (Iterator<Map.Entry<Integer, Scene>> it = SCENES.entrySet().iterator(); it.hasNext();) {
            Map.Entry<Integer, Scene> e = it.next();
            boolean used = passing != null && passing.scene == e.getValue() || DOORS.values().stream().anyMatch(d -> d.room == e.getKey() || d.yard == e.getKey());
            if (used) {
                UNUSED.remove(e.getKey());
            } else if (UNUSED.merge(e.getKey(), 1, Integer::sum) > 100) {
                UNUSED.remove(e.getKey());
                e.getValue().close();
                it.remove();
            }
        }
        if (client.world == null || client.player == null) {
            return;
        }
        Passing g = passing;
        if (g == null) {
            ahead(client);
            return;
        }
        g.shownBefore = g.shown;
        g.ticks++;
        if (!g.landed && g.door.end(client.world) == g.end) {
            g.walk(client.player);
        }
        if (!g.told) {
            // one has stepped over it, and the server has not said so yet: if it does not, or one steps back, it was nothing
            if (g.door.end(client.world) != g.end || seen(g.door, g.end, g.walked)[0] < 0.0 || g.ticks > 30) {
                passing = null;
            }
            return;
        }
        if (!g.landed) {
            if (g.ticks > 100) {
                passing = null;
            }
            return;
        }
        if (g.fading) {
            g.shown -= g.scene.size < 0 ? 0.08F : 0.2F;
            if (g.shown <= 0.0F) {
                passing = null;
            }
            return;
        }
        if (!Seam.ready()) {
            g.there = g.drawn = g.up = g.since = 0;
        } else {
            int[] up = sections(client, g.scene);
            g.since = up[0] == g.up && up[2] == 0 ? g.since + 1 : 0;
            g.up = up[0];
            // (not all of it is ever drawn up: what lies behind a wall is left out. So it is enough if there is nothing more to come;
            // but what one has not even been told of yet nobody would miss, and there would be a hole in the world where one has just seen a wood)
            boolean all = up[2] == 0 && (up[0] == up[1] || client.worldRenderer.isTerrainRenderComplete() || g.since > 24 && g.drawn > 12);
            g.there = all ? g.there + 1 : 0;
        }
        if (g.there > 2 && g.drawn > 3 || g.ticks > 240) {
            g.fading = true;
        }
    }

    /** How much of the ground before one's eyes has been drawn up, how much there is, and how much of it the server has not told of yet. */
    private static int[] sections(MinecraftClient client, Scene s) {
        Vec3d eye = client.gameRenderer.getCamera().getPos();
        double turn = Math.toRadians(client.gameRenderer.getCamera().getYaw()), lx = -Math.sin(turn), lz = Math.cos(turn);
        int up = 0, all = 0, untold = 0, reach = client.options.getClampedViewDistance(), hx = MathHelper.floor(eye.x) >> 4, hz = MathHelper.floor(eye.z) >> 4;
        for (BlockPos p : s.sections(eye, s.size < 0 ? 30.0 : 60.0)) {
            Vec3d to = p.toCenterPos().subtract(eye);
            if (to.x * lx + to.z * lz > -4.0) {
                all++;
                up += client.worldRenderer.isRenderingReady(p) ? 1 : 0;
                int cx = p.getX() >> 4, cz = p.getZ() >> 4;
                untold += Math.max(Math.abs(cx - hx), Math.abs(cz - hz)) < reach && !client.world.getChunkManager().isChunkLoaded(cx, cz) ? 1 : 0;
            }
        }
        return new int[]{up, all, untold};
    }

    /** Whoever steps over a threshold is over it at once, whatever the server says a moment later. */
    private static void ahead(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p.isSpectator() || p.hasVehicle() || OwnClient.foreign()) {
            return;
        }
        for (Door d : DOORS.values()) {
            int end = d.end(client.world);
            Scene s = end == 0 ? null : d.scene(end);
            if (s == null || !s.ready()) {
                continue;
            }
            double[] now = seen(d, end, p.getPos()), before = seen(d, end, new Vec3d(p.prevX, p.prevY, p.prevZ));
            if (before[0] < 0.0 && now[0] >= 0.0 && Math.abs(now[1]) < 0.5 && now[2] > -0.6 && now[2] < 1.6) {
                passing = new Passing(d, end, s);
                return;
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ for windows that show another place

    /** Whether such a picture is here and can be drawn; as long as somebody asks for it, it is kept. */
    public static boolean has(int id) {
        Scene s = SCENES.get(id);
        if (s == null) {
            return false;
        }
        UNUSED.put(id, 0);
        return s.ready() && gate != null && !OwnClient.foreign();
    }

    /** Lays a picture into a window that hangs here, looking this way, so many blocks from its middle to its edges: what one sees in it changes with where one stands, as in any window. */
    public static void window(WorldRenderContext ctx, int id, Vec3d middle, Direction facing, double half, float light) {
        Scene s = SCENES.get(id);
        if (s == null || !has(id)) {
            return;
        }
        Vec3d eye = ctx.camera().getPos();
        float turn = MathHelper.wrapDegrees(s.way.asRotation() - facing.getOpposite().asRotation());
        far = true;
        paint(ctx, s, com.windykindy49.dreamrift.hotel.wing.ViewEntity.middle(s.door, s.way).add(turned(eye.subtract(middle), turn)), turn, true);
        far = false;
        Direction r = facing.getOpposite().rotateYClockwise();
        Vec3d m = middle.subtract(eye).add(facing.getOffsetX() * 0.035, 0.0, facing.getOffsetZ() * 0.035);
        Matrix4f p = ctx.matrixStack().peek().getPositionMatrix();
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.disableCull();
        // (it comes up through the haze on the panes)
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(() -> gate);
        RenderSystem.setShaderTexture(0, picture.getColorAttachment());
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        corner(buf, p, m, r, -half, -half, 1.0F, 1.0F, 1.0F, light);
        corner(buf, p, m, r, half, -half, 1.0F, 1.0F, 1.0F, light);
        corner(buf, p, m, r, half, half, 1.0F, 1.0F, 1.0F, light);
        corner(buf, p, m, r, -half, half, 1.0F, 1.0F, 1.0F, light);
        BufferRenderer.drawWithGlobalProgram(buf.end());
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    /** One sees farther out of a window than out of a door. */
    private static boolean far;

    // ------------------------------------------------------------------------------------------------ the picture

    private static VertexConsumerProvider.Immediate hands() {
        if (hands == null) {
            SortedMap<RenderLayer, BufferBuilder> own = new Object2ObjectLinkedOpenHashMap<>();
            for (RenderLayer l : List.of(TexturedRenderLayers.getEntitySolid(), TexturedRenderLayers.getEntityCutout(), TexturedRenderLayers.getBannerPatterns(), TexturedRenderLayers.getShieldPatterns(), TexturedRenderLayers.getBeds(),
                TexturedRenderLayers.getShulkerBoxes(), TexturedRenderLayers.getSign(), TexturedRenderLayers.getHangingSign(), TexturedRenderLayers.getChest(), RenderLayer.getArmorGlint(), RenderLayer.getArmorEntityGlint(),
                RenderLayer.getGlint(), RenderLayer.getDirectGlint(), RenderLayer.getGlintTranslucent(), RenderLayer.getEntityGlint(), RenderLayer.getDirectEntityGlint(), RenderLayer.getWaterMask())) {
                own.put(l, new BufferBuilder(l.getExpectedBufferSize()));
            }
            hands = VertexConsumerProvider.immediate(own, new BufferBuilder(1 << 15));
        }
        return hands;
    }

    /** Draws a piece of another world as it is seen by an eye that is there, into a picture as large as the window. */
    private static void paint(WorldRenderContext ctx, Scene s, Vec3d eye, float turn, boolean whole) {
        MinecraftClient client = MinecraftClient.getInstance();
        Framebuffer main = client.getFramebuffer();
        if (picture == null) {
            picture = new SimpleFramebuffer(main.textureWidth, main.textureHeight, true, MinecraftClient.IS_SYSTEM_MAC);
        } else if (picture.textureWidth != main.textureWidth || picture.textureHeight != main.textureHeight) {
            picture.resize(main.textureWidth, main.textureHeight, MinecraftClient.IS_SYSTEM_MAC);
        }
        float start = RenderSystem.getShaderFogStart(), end = RenderSystem.getShaderFogEnd();
        FogShape shape = RenderSystem.getShaderFogShape();
        float[] fog = RenderSystem.getShaderFogColor().clone();
        Matrix4f projection = new Matrix4f(RenderSystem.getProjectionMatrix());
        Matrix4f view = new Matrix4f(ctx.matrixStack().peek().getPositionMatrix()).rotateY((float)Math.toRadians(turn));
        float delta = ctx.tickDelta();
        Runnable target = () -> picture.beginWrite(false);
        float[] rim = Outlook.rim(s);
        picture.setClearColor(rim[0], rim[1], rim[2], 1.0F);
        picture.clear(MinecraftClient.IS_SYSTEM_MAC);
        picture.beginWrite(true);
        MatrixStack m = new MatrixStack();
        m.peek().getPositionMatrix().set(view);
        m.peek().getNormalMatrix().set(new Matrix3f(view));
        Outlook.sky(ctx, s, m, eye, turn, projection);
        target.run();
        // (the piece is drawn from its corner, and only as the crow flies the shaders can tell from there how far a thing is)
        RenderSystem.setShaderFogShape(FogShape.SPHERE);
        if (s.size < 0) {
            RenderSystem.setShaderFogStart(far ? 16.0F : 14.0F);
            RenderSystem.setShaderFogEnd(far ? 30.0F : 27.0F);
            RenderSystem.setShaderFogColor(rim[0], rim[1], rim[2], 1.0F);
        } else {
            RenderSystem.setShaderFogStart(Float.MAX_VALUE);
            RenderSystem.setShaderFogEnd(Float.MAX_VALUE);
        }
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        Lamps.begin(s);
        try {
            s.ground(view, projection, eye, whole, false, target);
            DiffuseLighting.enableForLevel(view);
            VertexConsumerProvider.Immediate to = hands();
            s.things(m, to, eye, delta, whole);
            to.draw();
            target.run();
            s.ground(view, projection, eye, whole, true, target);
        } finally {
            Lamps.end();
        }
        DiffuseLighting.enableForLevel(ctx.matrixStack().peek().getPositionMatrix());
        RenderSystem.setShaderFogStart(start);
        RenderSystem.setShaderFogEnd(end);
        RenderSystem.setShaderFogShape(shape);
        RenderSystem.setShaderFogColor(fog[0], fog[1], fog[2], fog[3]);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        main.beginWrite(true);
    }

    /** Light from under the doors that somebody is behind, on whatever lies before them. */
    private static void slits(WorldRenderContext ctx) {
        if (OwnClient.foreign()) {
            return;
        }
        Vec3d eye = ctx.camera().getPos();
        for (OwnPlateEntity e : ctx.world().getEntitiesByClass(OwnPlateEntity.class, net.minecraft.util.math.Box.of(eye, 72.0, 48.0, 72.0), e -> e.glow > 0.02F || e.glowBefore > 0.02F)) {
            BlockState st = ctx.world().getBlockState(e.door());
            if (!(st.getBlock() instanceof DoorBlock) || st.get(DoorBlock.OPEN) || !ctx.frustum().isVisible(new net.minecraft.util.math.Box(e.door()).expand(2.0))) {
                continue;
            }
            float t = e.age + ctx.tickDelta(), l = MathHelper.lerp(ctx.tickDelta(), e.glowBefore, e.glow) * (0.93F + 0.05F * MathHelper.sin(t * 0.09F) + 0.02F * MathHelper.sin(t * 0.37F));
            Direction front = st.get(DoorBlock.FACING);
            Spill.slit(ctx, e.door(), front, 13.0 / 16.0, 0.8F * l);
            Spill.slit(ctx, e.door(), front.getOpposite(), 0.0, 0.8F * l);
        }
    }

    private static void doorways(WorldRenderContext ctx) {
        // (while the picture that was all round fades, what is under it has its open doors already)
        if (DOORS.isEmpty() || passing != null && !passing.fading) {
            return;
        }
        Vec3d eye = ctx.camera().getPos();
        boolean foreign = OwnClient.foreign();
        for (Door d : DOORS.values()) {
            int end = d.end(ctx.world());
            if (end == 0) {
                continue;
            }
            double[] at = seen(d, end, eye);
            if (at[0] > 0.48 || at[0] < -64.0 || Math.abs(at[1]) > 64.0) {
                continue;
            }
            net.minecraft.util.math.Box box = new net.minecraft.util.math.Box(d.here(end)).stretch(0.0, 1.0, 0.0);
            if (end > 0 && !foreign && ctx.frustum().isVisible(box.stretch(d.in.getOffsetX() * -5.0, -2.0, d.in.getOffsetZ() * -5.0).expand(2.0, 0.0, 2.0))) {
                Spill.draw(ctx, d.door, d.in.getOpposite(), 0.62F * MathHelper.lerp(ctx.tickDelta(), d.glowBefore, d.glow));
            }
            if (!ctx.frustum().isVisible(box.expand(0.5))) {
                continue;
            }
            Scene s = d.scene(end);
            boolean clear = s != null && s.ready() && !foreign && gate != null;
            if (clear) {
                paint(ctx, s, over(d, end, eye), d.turn(end), false);
            }
            opening(ctx, d, end, eye, clear);
        }
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    /** The doorway itself, at the far side of the frame: the picture as it is seen through it, or light. */
    private static void opening(WorldRenderContext ctx, Door d, int end, Vec3d eye, boolean clear) {
        Direction w = d.way(end), r = w.rotateYClockwise();
        Vec3d m = middle(d.here(end)).subtract(eye).add(w.getOffsetX() * 0.494, 0.0, w.getOffsetZ() * 0.494);
        Matrix4f p = ctx.matrixStack().peek().getPositionMatrix();
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.disableCull();
        RenderSystem.disableBlend();
        if (clear) {
            RenderSystem.setShader(() -> gate);
            RenderSystem.setShaderTexture(0, picture.getColorAttachment());
        } else {
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        }
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        if (clear) {
            corner(buf, p, m, r, -0.5, 0.0, 1.0F, 1.0F, 1.0F, 1.0F);
            corner(buf, p, m, r, 0.5, 0.0, 1.0F, 1.0F, 1.0F, 1.0F);
            corner(buf, p, m, r, 0.5, 2.0, 1.0F, 1.0F, 1.0F, 1.0F);
            corner(buf, p, m, r, -0.5, 2.0, 1.0F, 1.0F, 1.0F, 1.0F);
        } else {
            // it is brightest where one would look into the room, and warm at the edges; from within there is nothing but the night
            float t = Math.floorMod(Util.getMeasuringTimeMs(), 100000L) / 1000.0F, l = MathHelper.lerp(ctx.tickDelta(), d.glowBefore, d.glow) * (0.94F + 0.04F * MathHelper.sin(t * 2.3F) + 0.02F * MathHelper.sin(t * 7.1F));
            int n = 8;
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n * 2; j++) {
                    double x0 = -0.5 + i / (double)n, x1 = x0 + 1.0 / n, y0 = j / (double)n, y1 = y0 + 1.0 / n;
                    if (end < 0) {
                        dark(buf, p, m, r, x0, y0);
                        dark(buf, p, m, r, x1, y0);
                        dark(buf, p, m, r, x1, y1);
                        dark(buf, p, m, r, x0, y1);
                        continue;
                    }
                    lit(buf, p, m, r, x0, y0, l);
                    lit(buf, p, m, r, x1, y0, l);
                    lit(buf, p, m, r, x1, y1, l);
                    lit(buf, p, m, r, x0, y1, l);
                }
            }
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
        RenderSystem.enableCull();
    }

    private static void corner(BufferBuilder buf, Matrix4f p, Vec3d m, Direction r, double x, double y, float red, float green, float blue, float a) {
        buf.vertex(p, (float)(m.x + r.getOffsetX() * x), (float)(m.y + y), (float)(m.z + r.getOffsetZ() * x)).color(red, green, blue, a).next();
    }

    private static void dark(BufferBuilder buf, Matrix4f p, Vec3d m, Direction r, double x, double y) {
        float k = (float)MathHelper.clamp(y / 2.0, 0.0, 1.0);
        corner(buf, p, m, r, x, y, MathHelper.lerp(k, 0.035F, 0.055F), MathHelper.lerp(k, 0.040F, 0.065F), MathHelper.lerp(k, 0.055F, 0.120F), 1.0F);
    }

    private static void lit(BufferBuilder buf, Matrix4f p, Vec3d m, Direction r, double x, double y, float l) {
        float far = MathHelper.clamp((float)(Math.sqrt(x * x * 3.0 + (y - 1.05) * (y - 1.05) * 0.8)), 0.0F, 1.0F), k = 1.0F - far * far * 0.55F;
        corner(buf, p, m, r, x, y, l * MathHelper.lerp(far, 1.0F, 0.96F) * k, l * MathHelper.lerp(far, 0.93F, 0.66F) * k, l * MathHelper.lerp(far, 0.76F, 0.34F) * k, 1.0F);
    }

    /** On the way: the other world all round, till it is there itself. */
    private static void around(WorldRenderContext ctx) {
        Passing g = passing;
        if (g == null || !g.scene.ready() || gate == null) {
            return;
        }
        Vec3d eye = ctx.camera().getPos();
        boolean there = g.landed || g.door.end(ctx.world()) == -g.end;
        if (!there && g.door.end(ctx.world()) != g.end) {
            return;
        }
        g.drawn++;
        float shown = MathHelper.lerp(ctx.tickDelta(), g.shownBefore, g.shown);
        if (shown <= 0.0F) {
            return;
        }
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        if (!there && p != null) {
            // (one's eye is where one has walked to)
            float k = ctx.tickDelta();
            eye = eye.add(g.before.lerp(g.walked, k).subtract(new Vec3d(p.prevX, p.prevY, p.prevZ).lerp(p.getPos(), k)));
        }
        paint(ctx, g.scene, there ? eye : over(g.door, g.end, eye), there ? 0.0F : g.door.turn(g.end), true);
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(new Matrix4f(), VertexSorter.BY_Z);
        RenderSystem.setShader(() -> gate);
        RenderSystem.setShaderTexture(0, picture.getColorAttachment());
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        for (float[] c : new float[][]{{-1.0F, -1.0F}, {1.0F, -1.0F}, {1.0F, 1.0F}, {-1.0F, 1.0F}}) {
            buf.vertex(c[0], c[1], 0.0F).color(1.0F, 1.0F, 1.0F, shown).next();
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
        RenderSystem.restoreProjectionMatrix();
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
    }
}
