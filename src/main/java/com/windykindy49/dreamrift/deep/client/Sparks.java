package com.windykindy49.dreamrift.deep.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Stillness;
import com.windykindy49.dreamrift.deep.block.AnchorBlocks.Phone;
import com.windykindy49.dreamrift.deep.client.model.SwingModel;
import com.windykindy49.dreamrift.deep.entity.BellEntity;
import com.windykindy49.dreamrift.deep.entity.PassingEntity;
import com.windykindy49.dreamrift.deep.wakeful.Wake;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.BlockState;
import net.minecraft.block.StairsBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/**
 * What can be seen in the Silence, where light gives out after a few steps: sparks. A bell, a bowl, a lamp, a telephone that rings, somebody's lost thing, the bait of an Angler, they are all the same
 * spark from afar, and one has to go there to know. Behind one the steps one has taken go on shining for a minute: by them one finds the way back. And what stands about there is never quite as it was,
 * once one has looked away.
 */
public final class Sparks {
    private static final Identifier SPARK = Dreamrift.id("textures/environment/deep_spark.png"), PRINT = Dreamrift.id("textures/environment/deep_prints.png");
    /** So near a spark turns into what it is, in blocks; and so far it is seen at all. */
    static final float TURNS = 7.0F, SEEN = 130.0F;
    /** How long a step shines, in ticks. */
    public static int SHINES = 1200;

    private record Dot(float x, float y, float z, float half, float r, float g, float b, float a) {
    }

    private record Sheet(Matrix4f at, Identifier skin, float x, float y, float z, float w, float h, float u0, float v0, float u1, float v1, float a) {
    }

    private record Step(double x, double y, double z, float yaw, boolean left, int born, boolean bare) {
    }

    private static final List<Dot> DOTS = new ArrayList<>();
    private static final List<Sheet> SHEETS = new ArrayList<>();
    private static final ArrayDeque<Step> STEPS = new ArrayDeque<>();
    private static final Map<Integer, Step> LAST = new HashMap<>();
    private static List<Step> walk = List.of();
    private static long walkOf = Long.MIN_VALUE;
    private static SwingModel swing;
    private static float sway = 1.0F, prevSway = 1.0F;
    /** Which way everything that hangs in the water is drawn, in blocks a tick. */
    static Vec3d wind = Vec3d.ZERO;
    /** How many times the chairs and the door have been otherwise when one looked again; for the pictures. */
    public static int changed;
    private static int chairsSeen = -1, doorSeen = -1;

    private Sparks() {
    }

    static void leave() {
        DOTS.clear();
        SHEETS.clear();
        STEPS.clear();
        LAST.clear();
        wind = Vec3d.ZERO;
        chairsSeen = doorSeen = -1;
        sway = prevSway = 1.0F;
    }

    // ---- what others hand in while they are drawn: told as it lies before the eye
    /** A light that no darkness swallows: where it is before the eye, half its size in blocks, its colour, how strong, and from how far off it is seen. */
    static void light(float x, float y, float z, float half, int colour, float strong, float reach, boolean grows) {
        light(x, y, z, half, colour, strong, reach, grows, DeepSky.hush());
    }

    private static void light(float x, float y, float z, float half, int colour, float strong, float reach, boolean grows, float hush) {
        float far = MathHelper.sqrt(x * x + y * y + z * z);
        float a = strong * hush * MathHelper.clamp((reach - far) / (reach * 0.35F), 0.0F, 1.0F);
        if (a > 0.01F && DeepClient.here()) {
            DOTS.add(new Dot(x, y, z, grows ? Math.max(half, far * 0.0085F) : Math.max(half, far * 0.004F), (colour >> 16 & 255) / 255.0F, (colour >> 8 & 255) / 255.0F, (colour & 255) / 255.0F, Math.min(1.0F, a)));
        }
    }

    /** What is one's own, and waits for one: that is seen in whatever water it lies. */
    static void own(float x, float y, float z, float phase) {
        float far = MathHelper.sqrt(x * x + y * y + z * z), near = MathHelper.lerp(MathHelper.clamp((far - 2.5F) / (TURNS - 2.5F), 0.0F, 1.0F), 0.30F, 1.0F);
        light(x, y, z, 0.13F + 0.22F * (1.0F - near), 0xFFF2D8, near * (0.80F + 0.20F * MathHelper.sin(phase)), 96.0F, true, 1.0F);
    }

    /** One spark of the many. */
    static void far(float x, float y, float z, float phase, float strong) {
        float far = MathHelper.sqrt(x * x + y * y + z * z);
        // near by it is only a glow about the thing it has turned into
        float near = MathHelper.lerp(MathHelper.clamp((far - 2.5F) / (TURNS - 2.5F), 0.0F, 1.0F), 0.22F, 1.0F);
        light(x, y, z, 0.13F + 0.22F * (1.0F - near), 0xFFEBC4, strong * near * (0.86F + 0.14F * MathHelper.sin(phase)), SEEN, true);
    }

    /** A piece of a picture that shines by itself: where the matrices stand, the picture, the middle of it, half its size, which part of the picture, from how far off it is seen, and how strong it is. */
    static void lay(MatrixStack matrices, Identifier skin, float x, float y, float z, float w, float h, float u0, float v0, float u1, float v1, float reach, float strong) {
        Matrix4f m = new Matrix4f(matrices.peek().getPositionMatrix());
        Vector4f p = m.transform(new Vector4f(x, y, z, 1.0F));
        float far = MathHelper.sqrt(p.x * p.x + p.y * p.y + p.z * p.z), a = strong * MathHelper.clamp((reach - far) / (reach * 0.55F), 0.0F, 1.0F);
        if (a > 0.01F) {
            SHEETS.add(new Sheet(m, skin, x, y, z, w, h, u0, v0, u1, v1, a));
        }
    }

    // ---- every tick
    private static BlockPos at(int x, int up, int z) {
        return new BlockPos(DeepClient.oceanX + x, Stillness.FLOOR + up, 8 + z);
    }

    /** Whether one could see this place now: it is near enough for the light and before one's eyes. */
    private static boolean sees(MinecraftClient client, Vec3d at, double wide) {
        Vec3d way = at.subtract(client.gameRenderer.getCamera().getPos());
        double far = way.length();
        return far < 9.0 + wide && (far < 1.5 || client.player.getRotationVec(1.0F).dotProduct(way.multiply(1.0 / far)) > 0.42 - wide / Math.max(3.0, far) * 0.5);
    }

    static void tick(MinecraftClient client) {
        prevSway = sway;
        if (DeepSky.hush() <= 0.0F) {
            wind = wind.multiply(0.9);
            if (!STEPS.isEmpty() && DeepClient.age - STEPS.peekFirst().born > SHINES) {
                STEPS.pollFirst();
            }
            return;
        }
        ClientWorld world = client.world;
        steps(world);
        winds(client);
        Vec3d seat = Vec3d.ofBottomCenter(at(Stillness.SWING_X, 1, Stillness.SWING_Z));
        sway = MathHelper.clamp(sway + (sees(client, seat, 2.0) ? -0.022F : 0.01F), 0.0F, 1.0F);
        chairs(client, world);
        door(client, world);
        phone(world);
    }

    private static void steps(ClientWorld world) {
        while (!STEPS.isEmpty() && (DeepClient.age - STEPS.peekFirst().born > SHINES || STEPS.size() > 1600)) {
            STEPS.pollFirst();
        }
        for (PlayerEntity p : world.getPlayers()) {
            if (p.isSpectator() || !p.isOnGround() || Deep.layer(p.getY()) != Stillness.LAYER) {
                continue;
            }
            Step last = LAST.get(p.getId());
            double dx = last == null ? 9.0 : p.getX() - last.x, dz = last == null ? 9.0 : p.getZ() - last.z;
            if (dx * dx + dz * dz < 0.55 || !world.getBlockState(BlockPos.ofFloored(p.getX(), p.getY() - 0.2, p.getZ())).isOf(DeepThings.BLACK_SILT)) {
                continue;
            }
            float yaw = last == null || dx * dx + dz * dz > 9.0 ? p.getYaw() : (float)(MathHelper.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
            boolean left = last == null || !last.left;
            LAST.put(p.getId(), new Step(p.getX(), p.getY(), p.getZ(), yaw, left, DeepClient.age, false));
            STEPS.addLast(LAST.get(p.getId()));
        }
    }

    /** Somebody very large is on the way: whatever hangs in the water is drawn along with it, long before it is there. */
    private static void winds(MinecraftClient client) {
        Vec3d to = Vec3d.ZERO;
        for (PassingEntity e : client.world.getEntitiesByClass(PassingEntity.class, client.player.getBoundingBox().expand(150.0), e -> true)) {
            double nose = e.nose(client.player.getPos());
            if (nose < 95.0 && nose > -PassingEntity.LONG - 26.0) {
                double strong = nose > 0.0 ? MathHelper.clamp((95.0 - nose) / 80.0, 0.0, 1.0) : MathHelper.clamp(1.0 + (nose + PassingEntity.LONG) / 26.0, 0.0, 1.0);
                to = e.ahead().multiply(0.17 * strong * strong + 0.02 * strong);
            }
        }
        wind = wind.add(to.subtract(wind).multiply(0.06));
    }

    /** Seven chairs in a row, one of them turned the other way. Which one it is one never catches it at; and now and then all of them have turned to one. */
    private static void chairs(MinecraftClient client, ClientWorld world) {
        Vec3d mid = Vec3d.ofCenter(at(Stillness.CHAIRS_X, 0, Stillness.CHAIRS_Z));
        if (sees(client, mid, 6.0)) {
            chairsSeen = DeepClient.age;
        } else if (chairsSeen >= 0 && DeepClient.age - chairsSeen > 45) {
            chairsSeen = -1;
            changed++;
            boolean all = changed % 4 == 3;
            int one = world.random.nextInt(7);
            Direction to = client.player.getZ() < mid.z ? Direction.NORTH : Direction.SOUTH;
            for (int i = 0; i < 7; i++) {
                BlockPos p = at(Stillness.CHAIRS_X + (i - 3) * 2, 0, Stillness.CHAIRS_Z);
                BlockState s = world.getBlockState(p);
                if (s.getBlock() instanceof StairsBlock) {
                    // (the back of a stair is where it faces: one who sits on it looks the other way)
                    world.setBlockState(p, s.with(StairsBlock.FACING, all ? to.getOpposite() : i == one ? Direction.NORTH : Direction.SOUTH), 18);
                }
            }
        }
    }

    /** The door stands ajar, or is shut; it is never seen to move. */
    private static void door(MinecraftClient client, ClientWorld world) {
        BlockPos p = at(Stillness.DOOR_X, 0, Stillness.DOOR_Z);
        if (sees(client, Vec3d.ofCenter(p.up()), 1.0)) {
            doorSeen = DeepClient.age;
        } else if (doorSeen >= 0 && DeepClient.age - doorSeen > 45) {
            doorSeen = -1;
            changed++;
            for (BlockPos q : new BlockPos[]{p, p.up()}) {
                BlockState s = world.getBlockState(q);
                if (s.getBlock() instanceof net.minecraft.block.DoorBlock) {
                    world.setBlockState(q, s.cycle(Properties.OPEN), 18);
                }
            }
        }
    }

    /** Two rings, and a pause: whether the telephone is ringing at this moment. */
    static boolean rings() {
        int t = DeepClient.age % 96;
        return !DeepClient.gift(Stillness.LAYER) && (t < 18 || t >= 26 && t < 44);
    }

    /** It rings, and nobody hears it; one can only see that it trembles. */
    private static void phone(ClientWorld world) {
        BlockPos p = at(Stillness.PHONE_X, 0, Stillness.PHONE_Z);
        BlockState s = world.getBlockState(p);
        if (s.isOf(DeepThings.PHONE) && s.get(Phone.POSE) != Phone.LIFTED) {
            int pose = rings() ? 1 + DeepClient.age / 2 % 2 : 0;
            if (s.get(Phone.POSE) != pose) {
                world.setBlockState(p, s.with(Phone.POSE, pose), 18);
            }
        }
    }

    // ---- drawing
    /** With what is solid: the swing. Its chains come down out of the dark, and nobody knows what they are made fast to. */
    static void solid(WorldRenderContext context) {
        VertexConsumerProvider to = context.consumers();
        if (to == null || !Deep.is(context.world()) || DeepSky.hush() <= 0.0F) {
            return;
        }
        Vec3d seat = Vec3d.ofBottomCenter(at(Stillness.SWING_X, 0, Stillness.SWING_Z)), cam = context.camera().getPos();
        if (seat.squaredDistanceTo(cam) > 24.0 * 24.0) {
            return;
        }
        if (swing == null) {
            swing = new SwingModel(MinecraftClient.getInstance().getEntityModelLoader().getModelPart(SwingModel.LAYER));
        }
        float t = DeepClient.age + context.tickDelta(), a = MathHelper.lerp(context.tickDelta(), prevSway, sway);
        float turn = 0.17F * a * a * (3.0F - 2.0F * a) * MathHelper.sin(t * 0.058F);
        double up = 16.0;
        MatrixStack matrices = context.matrixStack();
        matrices.push();
        matrices.translate(seat.x - cam.x, seat.y + 0.62 + up - cam.y, seat.z - cam.z);
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(turn));
        int light = 0x20;
        AnchorRenderers.chain(matrices, to, new Vec3d(-0.52, 0.0, 0.0), new Vec3d(-0.52, -up, 0.0), 0.0, 1.0, light, light);
        AnchorRenderers.chain(matrices, to, new Vec3d(0.52, 0.0, 0.0), new Vec3d(0.52, -up, 0.0), 0.0, 1.0, light, light);
        matrices.translate(0.0, -up, 0.0);
        matrices.scale(-1.0F, -1.0F, 1.0F);
        swing.render(matrices, to.getBuffer(RenderLayer.getEntityCutoutNoCull(SwingModel.SKIN)), light, OverlayTexture.DEFAULT_UV);
        matrices.pop();
    }

    /** After all else: the steps on the ground, the eyes that shine, and the sparks. */
    static void render(WorldRenderContext context) {
        float hush = DeepSky.hush();
        left(context);
        if (!Deep.is(context.world()) || hush <= 0.0F && DOTS.isEmpty()) {
            DOTS.clear();
            SHEETS.clear();
            return;
        }
        if (hush <= 0.0F) {
            SHEETS.clear();
            begin();
            RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
            dots();
            end();
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        Vec3d cam = context.camera().getPos();
        Matrix4f m = context.matrixStack().peek().getPositionMatrix();
        float t = DeepClient.age + context.tickDelta();
        // those that stand where they stand
        spark(m, cam, at(Stillness.LAMP_X, 0, Stillness.LAMP_Z), 5.5F, t * 0.11F, 1.0F);
        spark(m, cam, at(Stillness.TRACK_X + 11, 0, Stillness.TRACK_Z + 2), 6.5F, t * 0.10F + 1.0F, 1.0F);
        spark(m, cam, at(Stillness.TRACK_X - 11, 0, Stillness.TRACK_Z + 2), 6.5F, t * 0.12F + 2.0F, 1.0F);
        if (rings()) {
            spark(m, cam, at(Stillness.PHONE_X, 0, Stillness.PHONE_Z), 0.9F, t * 1.6F, 1.0F);
        }
        for (BellEntity bell : context.world().getEntitiesByClass(BellEntity.class, client.player.getBoundingBox().expand(SEEN), b -> b != client.player.getVehicle())) {
            Vec3d p = bell.getLerpedPos(context.tickDelta()).add(0.0, 2.2, 0.0).subtract(cam);
            Vector4f v = m.transform(new Vector4f((float)p.x, (float)p.y, (float)p.z, 1.0F));
            far(v.x, v.y, v.z, t * 0.11F, 1.0F);
        }
        begin();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        prints(m, cam, hush);
        RenderSystem.defaultBlendFunc();
        sheets();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        dots();
        end();
    }

    /** A woken thing that its owner has left lying in the water shines for them, as what has been lost does. */
    private static void left(WorldRenderContext context) {
        PlayerEntity player = MinecraftClient.getInstance().player;
        if (player == null || !Deep.is(context.world())) {
            return;
        }
        Matrix4f m = context.matrixStack().peek().getPositionMatrix();
        Vec3d cam = context.camera().getPos();
        for (ItemEntity e : context.world().getEntitiesByClass(ItemEntity.class, player.getBoundingBox().expand(96.0), e -> Wake.awake(e.getStack()) && player.getUuid().equals(Wake.owner(e.getStack())))) {
            Vec3d p = e.getLerpedPos(context.tickDelta()).add(0.0, 0.35, 0.0).subtract(cam);
            Vector4f v = m.transform(new Vector4f((float)p.x, (float)p.y, (float)p.z, 1.0F));
            own(v.x, v.y, v.z, (e.age + context.tickDelta()) * 0.09F);
        }
    }

    private static void begin() {
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static void end() {
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
    }

    private static void spark(Matrix4f m, Vec3d cam, BlockPos at, float up, float phase, float strong) {
        Vector4f v = m.transform(new Vector4f((float)(at.getX() + 0.5 - cam.x), (float)(at.getY() + up - cam.y), (float)(at.getZ() + 0.5 - cam.z), 1.0F));
        far(v.x, v.y, v.z, phase, strong);
    }

    private static void dots() {
        if (DOTS.isEmpty()) {
            return;
        }
        RenderSystem.setShaderTexture(0, SPARK);
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        for (Dot d : DOTS) {
            // (as they lie before the eye they are turned to it already)
            buf.vertex(d.x - d.half, d.y + d.half, d.z).texture(0.0F, 0.0F).color(d.r, d.g, d.b, d.a).next();
            buf.vertex(d.x - d.half, d.y - d.half, d.z).texture(0.0F, 1.0F).color(d.r, d.g, d.b, d.a).next();
            buf.vertex(d.x + d.half, d.y - d.half, d.z).texture(1.0F, 1.0F).color(d.r, d.g, d.b, d.a).next();
            buf.vertex(d.x + d.half, d.y + d.half, d.z).texture(1.0F, 0.0F).color(d.r, d.g, d.b, d.a).next();
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
        DOTS.clear();
    }

    private static void sheets() {
        for (Sheet s : SHEETS) {
            RenderSystem.setShaderTexture(0, s.skin);
            BufferBuilder buf = Tessellator.getInstance().getBuffer();
            buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
            buf.vertex(s.at, s.x - s.w, s.y - s.h, s.z).texture(s.u0, s.v0).color(1.0F, 1.0F, 1.0F, s.a).next();
            buf.vertex(s.at, s.x - s.w, s.y + s.h, s.z).texture(s.u0, s.v1).color(1.0F, 1.0F, 1.0F, s.a).next();
            buf.vertex(s.at, s.x + s.w, s.y + s.h, s.z).texture(s.u1, s.v1).color(1.0F, 1.0F, 1.0F, s.a).next();
            buf.vertex(s.at, s.x + s.w, s.y - s.h, s.z).texture(s.u1, s.v0).color(1.0F, 1.0F, 1.0F, s.a).next();
            BufferRenderer.drawWithGlobalProgram(buf.end());
        }
        SHEETS.clear();
    }

    /** The steps that lead from the bed to the door, and are there whoever comes: bare feet, close together at first. On the other side of the door there are none. */
    private static List<Step> walk() {
        long of = DeepClient.seed ^ DeepClient.oceanX;
        if (walkOf != of) {
            walkOf = of;
            List<Step> all = new ArrayList<>();
            Vec3d from = Vec3d.ofBottomCenter(at(Stillness.BED_X - 1, 0, Stillness.BED_Z + 1)), to = Vec3d.ofBottomCenter(at(Stillness.DOOR_X, 0, Stillness.DOOR_Z - 1)), was = from;
            double far = from.distanceTo(to), gone = 0.4;
            Vec3d side = new Vec3d(-(to.z - from.z), 0.0, to.x - from.x).normalize();
            for (int i = 0; gone < far - 0.3; i++) {
                double k = gone / far, bow = Math.sin(k * Math.PI) * 6.0 * Math.sin(k * 5.0 + 0.6);
                Vec3d p = from.lerp(to, k).add(side.multiply(bow));
                Vec3d way = p.subtract(was);
                float yaw = (float)(MathHelper.atan2(way.z, way.x) * 180.0 / Math.PI) - 90.0F;
                all.add(new Step(p.x, Stillness.FLOOR, p.z, yaw, i % 2 == 0, 0, true));
                was = p;
                gone += 0.42 + 0.26 * Math.min(1.0, gone / 9.0);
            }
            walk = all;
        }
        return walk;
    }

    private static void prints(Matrix4f m, Vec3d cam, float hush) {
        RenderSystem.setShaderTexture(0, PRINT);
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        for (Iterator<Step> i = STEPS.iterator(); i.hasNext(); ) {
            Step s = i.next();
            float old = MathHelper.clamp(1.0F - (DeepClient.age - s.born) / (float)SHINES, 0.0F, 1.0F);
            print(buf, m, cam, s, 44.0F, hush * 0.85F * (float)Math.pow(old, 0.7));
        }
        if (cam.y < Stillness.FLOOR + 20) {
            for (Step s : walk()) {
                print(buf, m, cam, s, 13.0F, hush * 0.34F);
            }
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }

    private static void print(BufferBuilder buf, Matrix4f m, Vec3d cam, Step s, float reach, float strong) {
        float x = (float)(s.x - cam.x), y = (float)(s.y + 0.012 - cam.y), z = (float)(s.z - cam.z), far = MathHelper.sqrt(x * x + y * y + z * z);
        float a = strong * MathHelper.clamp((reach - far) / (reach * 0.6F), 0.0F, 1.0F);
        if (a < 0.01F) {
            return;
        }
        float w = 0.125F, l = 0.25F, sin = MathHelper.sin(s.yaw * 0.017453292F), cos = MathHelper.cos(s.yaw * 0.017453292F), aside = (s.left ? 1.0F : -1.0F) * 0.13F;
        // ahead is (-sin, cos), to the left of that (cos, sin)
        float cx = x + cos * aside, cz = z + sin * aside, u0 = s.bare ? 0.5F : 0.0F, u1 = u0 + 0.5F;
        if (s.left) {
            float k = u0;
            u0 = u1;
            u1 = k;
        }
        float r = s.bare ? 0.62F : 0.50F, g = s.bare ? 0.74F : 0.92F, b = s.bare ? 1.0F : 0.88F;
        buf.vertex(m, cx - sin * l + cos * w, y, cz + cos * l + sin * w).texture(u0, 0.0F).color(r, g, b, a).next();
        buf.vertex(m, cx + sin * l + cos * w, y, cz - cos * l + sin * w).texture(u0, 1.0F).color(r, g, b, a).next();
        buf.vertex(m, cx + sin * l - cos * w, y, cz - cos * l - sin * w).texture(u1, 1.0F).color(r, g, b, a).next();
        buf.vertex(m, cx - sin * l - cos * w, y, cz + cos * l - sin * w).texture(u1, 0.0F).color(r, g, b, a).next();
    }

    /** For the pictures: how many steps shine just now. */
    public static int steps() {
        return STEPS.size();
    }
}
