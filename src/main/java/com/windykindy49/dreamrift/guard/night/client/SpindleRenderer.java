package com.windykindy49.dreamrift.guard.night.client;

import com.windykindy49.dreamrift.guard.night.SpindleEntity;
import com.windykindy49.dreamrift.guard.night.SpindleMotion;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** The spindle, the thread on it, and the thread that has been thrown: to the needle while it flies, round whoever is caught, and on into the ground behind them. */
final class SpindleRenderer implements BlockEntityRenderer<SpindleEntity> {
    private static final Identifier SKIN = NightGuardsClient.skin("spindle"), THREAD = NightGuardsClient.skin("thread");
    /** The colours of the bead: for monsters, for beasts, for strangers, and for whoever comes. */
    private static final int[] BEADS = {0xE84A52, 0x66C86E, 0x5890F0, 0xD8C4FF};
    /** How thick the thread lies on it when there is no room for more, and how thin it begins, in sixteenths of a block. */
    private static final float MOST = 3.0F, CORE = 0.62F;
    private static final int ROUND = 8, ROWS = 7;
    private final SpindleModel model;

    SpindleRenderer(BlockEntityRendererFactory.Context context) {
        this(context.getLayerModelPart(SpindleModel.LAYER));
    }

    private SpindleRenderer(ModelPart root) {
        this.model = new SpindleModel(root);
    }

    @Override
    public boolean rendersOutsideBoundingBox(SpindleEntity e) {
        return true;
    }

    @Override
    public int getRenderDistance() {
        return 80;
    }

    // ---- the thread on it
    /** How far out the thread lies at this height, of what it does where it is thickest: a cone standing on its broad end. */
    private static float shape(float s) {
        s = MathHelper.clamp(s, 0.0F, 1.0F);
        s = s < 0.36F ? s / 0.36F * 0.5F : 0.5F + (s - 0.36F) / 0.64F * 0.5F;
        return (float)Math.pow(Math.max(0.0F, MathHelper.sin(MathHelper.PI * s)), 0.7);
    }

    private static float thick(float throwsLeft) {
        return MOST * (float)Math.pow(MathHelper.clamp(throwsLeft / Math.max(1, SpindleEntity.CAPACITY), 0.0F, 1.0F), 0.62);
    }

    /** Draws what is wound on it. The matrices stand at the foot of the block, upright; {@code shown} is how much is to be seen of it, in throws. */
    private static void cop(MatrixStack matrices, VertexConsumer buf, List<int[]> thread, float shown, float turned, int light, int overlay) {
        if (shown <= 0.05F || thread.isEmpty()) {
            return;
        }
        float full = thick(shown);
        Matrix4f m = matrices.peek().getPositionMatrix();
        Matrix3f k = matrices.peek().getNormalMatrix();
        float px = 1.0F / 16.0F, from = SpindleModel.COP_FROM, tall = SpindleModel.COP_TO - SpindleModel.COP_FROM, a = turned * MathHelper.RADIANS_PER_DEGREE;
        for (int j = 0; j < ROWS; j++) {
            float s0 = shape(j / (float)ROWS), s1 = shape((j + 1) / (float)ROWS), r0 = CORE + full * s0, r1 = CORE + full * s1, deep = full * Math.max(s0, s1);
            // where it is thin, what was wound on first looks out
            int kind = thread.get(thread.size() - 1)[0], run = 0;
            for (int[] t : thread) {
                run += t[1];
                if (deep <= thick(run) + 1.0E-4F) {
                    kind = t[0];
                    break;
                }
            }
            int wide = MathHelper.clamp(Math.round(2.0F * Math.max(r0, r1) * 0.4142F), 1, 3), l = kind == SpindleEntity.MOON ? FlowerRenderer.shining(light, 0.7F) : light;
            float y0 = (from + tall * j / ROWS) * px, y1 = (from + tall * (j + 1) / ROWS) * px, v0 = (kind * 8 + j + 1) / 64.0F, v1 = (kind * 8 + j) / 64.0F, slant = (r0 - r1) / (tall / ROWS), flat = 1.0F / MathHelper.sqrt(1.0F + slant * slant);
            for (int i = 0; i < ROUND; i++) {
                float a0 = a + MathHelper.TAU * i / ROUND, a1 = a + MathHelper.TAU * (i + 1) / ROUND, mid = (a0 + a1) * 0.5F, c0 = MathHelper.cos(a0) * px, z0 = MathHelper.sin(a0) * px, c1 = MathHelper.cos(a1) * px, z1 = MathHelper.sin(a1) * px;
                float nx = MathHelper.cos(mid) * flat, ny = slant * flat, nz = MathHelper.sin(mid) * flat, u0 = i * 3 / 64.0F, u1 = (i * 3 + wide) / 64.0F;
                corner(buf, m, k, c0 * r1, y1, z0 * r1, u0, v1, l, overlay, nx, ny, nz);
                corner(buf, m, k, c1 * r1, y1, z1 * r1, u1, v1, l, overlay, nx, ny, nz);
                corner(buf, m, k, c1 * r0, y0, z1 * r0, u1, v0, l, overlay, nx, ny, nz);
                corner(buf, m, k, c0 * r0, y0, z0 * r0, u0, v0, l, overlay, nx, ny, nz);
            }
        }
    }

    private static void corner(VertexConsumer buf, Matrix4f m, Matrix3f k, float x, float y, float z, float u, float v, int light, int overlay, float nx, float ny, float nz) {
        buf.vertex(m, x, y, z).color(255, 255, 255, 255).texture(u, v).overlay(overlay).light(light).normal(k, nx, ny, nz).next();
    }

    // ---- the thing itself
    /** Draws it standing, the matrices at the foot of the block and upright. All angles in degrees, told as {@link SpindleMotion} tells them. */
    private void body(MatrixStack matrices, VertexConsumerProvider to, int light, int overlay, List<int[]> thread, int mode, float shown, float rest, float whorl, float head, float needle, float tag, boolean needleIn) {
        SpindleModel m = this.model;
        float r = MathHelper.RADIANS_PER_DEGREE;
        matrices.push();
        // (a creature's model hangs head down from a spot a block and a half over the ground)
        matrices.translate(0.0F, 1.5F, 0.0F);
        matrices.scale(-1.0F, -1.0F, 1.0F);
        VertexConsumer buf = to.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN));
        m.stand.yaw = rest * r;
        m.stand.render(matrices, buf, light, overlay);
        m.bob.yaw = rest * r;
        m.bob.roll = -tag * 0.25F * r;
        m.bob.render(matrices, buf, light, overlay);
        m.whorl.yaw = whorl * r;
        m.whorl.render(matrices, buf, light, overlay);
        m.head.yaw = head * r;
        m.needle.visible = needleIn;
        m.needle.pitch = needle * r;
        m.head.render(matrices, buf, light, overlay);
        for (int i = 0; i < m.signs.length; i++) {
            m.signs[i].visible = i == mode;
        }
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(rest));
        m.tag.roll = tag * r;
        m.tag.pitch = -Math.abs(tag) * 0.3F * r;
        m.tag.render(matrices, buf, light, overlay);
        matrices.pop();
        // the bead is told by its colour, and has a little light in it, so that it is told by night too
        int bead = BEADS[mode];
        m.bead.yaw = whorl * 0.5F * r;
        m.bead.render(matrices, buf, FlowerRenderer.shining(light, 0.55F), overlay, (bead >> 16 & 255) / 255.0F, (bead >> 8 & 255) / 255.0F, (bead & 255) / 255.0F, 1.0F);
        matrices.pop();
        cop(matrices, to.getBuffer(RenderLayer.getEntityCutoutNoCull(THREAD)), thread, shown, whorl, light, overlay);
    }

    /** Where the eye of the flyer is, when it is turned so: told from the foot of the block. */
    private static Vec3d eye(float head) {
        double a = Math.toRadians(head);
        return new Vec3d(Math.sin(a) * SpindleModel.EYE_OUT, SpindleModel.EYE_HIGH, -Math.cos(a) * SpindleModel.EYE_OUT);
    }

    @Override
    public void render(SpindleEntity e, float delta, MatrixStack matrices, VertexConsumerProvider to, int light, int overlay) {
        SpindleMotion s = e.motion;
        World world = e.getWorld();
        if (s == null || world == null) {
            return;
        }
        float head = MathHelper.lerp(delta, s.wasHead, s.head), whorl = MathHelper.lerp(delta, s.wasWhorl, s.whorl), needle = MathHelper.lerp(delta, s.wasNeedle, s.needle), quiver = MathHelper.lerp(delta, s.wasQuiver, s.quiver),
            tag = MathHelper.lerp(delta, s.wasTag, s.tag), shown = MathHelper.lerp(delta, s.wasCop, s.cop), t = e.since() + delta, time = world.getTime() % 24000L + delta;
        int state = e.state(), kind = e.kind();
        boolean out = state == SpindleEntity.THROWS || state == SpindleEntity.HELD || state == SpindleEntity.REELING && t < SpindleEntity.REELS - 6;
        // it leans after whoever hangs on it, and shudders with them
        Vec3d eye = eye(head);
        matrices.push();
        matrices.translate(0.5, 0.0, 0.5);
        matrices.push();
        if (state == SpindleEntity.HELD) {
            float lean = 1.6F + MathHelper.sin(time * 2.9F) * quiver * 1.8F;
            matrices.multiply(RotationAxis.of(new org.joml.Vector3f((float)-eye.z, 0.0F, (float)eye.x).normalize()).rotationDegrees(-lean));
        }
        float tilt = MathHelper.lerp(delta, s.wasTilt, Math.max(0.0F, s.tilt));
        if (tilt > 0.01F) {
            // it has been all but thrown over: it stands on two of its legs, and what was on it hangs down
            double side = (e.getPos().hashCode() * 0x9E3779B1L >>> 9 & 7L) * Math.PI / 4.0;
            matrices.translate(Math.cos(side) * -0.10 * tilt, -0.035 * tilt, Math.sin(side) * -0.10 * tilt);
            matrices.multiply(RotationAxis.of(new org.joml.Vector3f((float)Math.sin(side), 0.0F, (float)-Math.cos(side))).rotationDegrees(17.0F * tilt));
        }
        this.body(matrices, to, light, overlay, e.thread(), e.mode(), shown * (1.0F - 0.45F * tilt), s.rest, whorl, head, needle, tag, !out);
        matrices.pop();
        if (tilt > 0.5F && !e.thread().isEmpty()) {
            this.tangle(matrices, to.getBuffer(RenderLayer.getEntityCutoutNoCull(THREAD)), e.getPos(), eye, e.thread().get(e.thread().size() - 1)[0], light);
            matrices.pop();
            return;
        }
        boolean wound = !e.thread().isEmpty() || out;
        VertexConsumer buf = to.getBuffer(RenderLayer.getEntityCutoutNoCull(THREAD));
        int own = kind == SpindleEntity.MOON ? 0xF000F0 : Math.max(light & 0xFFFF, 0x70) | light & 0xFFFF0000;
        if (wound) {
            // from what is wound on it to the eye of the flyer
            int k = out || e.thread().isEmpty() ? kind : e.thread().get(e.thread().size() - 1)[0];
            Vec3d off = eye.multiply(1.0, 0.0, 1.0).normalize().multiply((CORE + thick(shown)) / 16.0 * 0.9);
            Rope.draw(matrices, buf, new Vec3d(off.x, 16.6 / 16.0, off.z), eye, 0.0, quiver * 0.02, time, k, Rope.THICK * 0.8, own, own);
        }
        if (out) {
            this.thrown(e, s, delta, matrices, to, eye, state, kind, t, time, quiver, own);
        }
        matrices.pop();
    }

    /** The thread of one that has been all but thrown over: it has come off, and lies about it in loops. */
    private void tangle(MatrixStack matrices, VertexConsumer buf, BlockPos pos, Vec3d eye, int kind, int light) {
        net.minecraft.util.math.random.Random r = net.minecraft.util.math.random.Random.create(pos.asLong());
        Vec3d was = new Vec3d(eye.x * 0.8, 0.86, eye.z * 0.8), now = new Vec3d(eye.x * 1.7, 0.035, eye.z * 1.7);
        Rope.draw(matrices, buf, was, now, 0.16, 0.0, 0.0F, kind, Rope.THICK, light, light);
        double a = Math.atan2(now.z, now.x), far = 0.62;
        for (int i = 0; i < 26; i++) {
            a += 0.34 + r.nextDouble() * 0.5;
            far = MathHelper.clamp(far + (r.nextDouble() - 0.5) * 0.24, 0.34, 0.86);
            was = now;
            now = new Vec3d(Math.cos(a) * far, 0.03 + i % 3 * 0.012, Math.sin(a) * far);
            Rope.draw(matrices, buf, was, now, 0.0, 0.0, 0.0F, kind, Rope.THICK, light, light);
        }
    }

    /** What is out: the thread, the loop, the needle. Everything is told from the foot of the block. */
    private void thrown(SpindleEntity e, SpindleMotion s, float delta, MatrixStack matrices, VertexConsumerProvider to, Vec3d eye, int state, int kind, float t, float time, float quiver, int own) {
        World world = e.getWorld();
        BlockPos pos = e.getPos();
        Vec3d foot = new Vec3d(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5), end = s.wasEnd.lerp(s.end, delta).subtract(foot);
        Entity at = e.at(world);
        VertexConsumer buf = to.getBuffer(RenderLayer.getEntityCutoutNoCull(THREAD));
        int there = lightAt(world, foot.add(end), kind);
        if (state == SpindleEntity.HELD && at != null) {
            Vec3d p = at.getLerpedPos(delta).subtract(foot);
            double high = at.getHeight() * 0.55, wide = at.getWidth() * 0.5, deep = wide, yaw = 0.0;
            if (at instanceof LivingEntity beast && (at instanceof SpiderEntity || at instanceof AnimalEntity && at.getHeight() < at.getWidth() * 1.7F)) {
                // whoever goes on four legs is longer than they are wide, and whoever goes on eight is that between them
                boolean eight = at instanceof SpiderEntity;
                deep = wide * (eight ? 1.42 : 1.5);
                wide *= eight ? 0.62 : 1.0;
                yaw = Math.toRadians(MathHelper.lerpAngleDegrees(delta, beast.prevBodyYaw, beast.bodyYaw));
            } else if (at instanceof SlimeEntity) {
                wide = deep = wide * 1.34;
            }
            Vec3d mid = p.add(0.0, high, 0.0), out = mid.subtract(eye).multiply(1.0, 0.0, 1.0).normalize();
            // it falls round them wide, and is drawn tight
            float tight = 1.0F - (float)Math.pow(1.0F - MathHelper.clamp((s.wasLoop + delta) / 7.0F, 0.0F, 1.0F), 3.0);
            double a = MathHelper.lerp(tight, wide * 1.45 + 0.55, wide * 1.04 + 0.03), b = MathHelper.lerp(tight, deep * 1.45 + 0.55, deep * 1.04 + 0.03), r = Rope.edge(a, b, yaw, out), shakes = 0.02 + quiver * 0.16;
            double turn = Math.atan2(out.z, out.x);
            Rope.loop(matrices, buf, mid.add(0.0, 0.03, 0.0), a, b, yaw, 0.05 + 0.10 * (1.0 - tight), turn, kind, Rope.THICK * 1.15, there);
            Rope.loop(matrices, buf, mid.add(0.0, -0.07, 0.0), a * 0.98, b * 0.98, yaw, -0.04, turn + 1.0, kind, Rope.THICK * 1.15, there);
            Rope.draw(matrices, buf, eye, mid.subtract(out.multiply(r)), e.leash() ? 0.0 : 0.12 * (1.0 - tight) + 0.04, shakes, time, kind, Rope.THICK, own, there);
            Vec3d stake = e.stake().subtract(foot);
            if (e.leash()) {
                // the needle hangs at the knot
                needle(matrices, to, mid.subtract(out.multiply(r + 0.06)).add(0.0, -0.12, 0.0), new Vec3d(out.x * 0.2, -1.0, out.z * 0.2), there);
            } else {
                Vec3d from = mid.add(out.multiply(r)), down = stake.subtract(from).normalize();
                Rope.draw(matrices, buf, from, stake.subtract(down.multiply(0.42)), 0.0, shakes * 0.7, time * 1.1F + 2.0F, kind, Rope.THICK, there, there);
                needle(matrices, to, stake.subtract(down.multiply(0.16)), down.add(0.0, -0.8, 0.0).normalize(), there);
            }
            return;
        }
        Vec3d tip = end, way = end.subtract(eye).normalize();
        double sag = 0.10;
        if (state == SpindleEntity.REELING) {
            // it comes home by jerks, dragging over the ground at first
            float k = MathHelper.clamp(t / (SpindleEntity.REELS - 8.0F), 0.0F, 1.0F);
            k = k * k * (3.0F - 2.0F * k) + 0.012F * MathHelper.sin(t * 1.3F) * (1.0F - k);
            tip = end.lerp(eye, k);
            sag = 0.55 * (1.0 - k) * MathHelper.clamp(t / 6.0F, 0.0F, 1.0F);
            way = way.add(0.0, -0.35 * k, 0.0).normalize();
        }
        Rope.draw(matrices, buf, eye, tip, sag, state == SpindleEntity.THROWS ? 0.07 : 0.015 + quiver * 0.10, time, kind, Rope.THICK, own, there);
        needle(matrices, to, tip.add(way.multiply(0.12)), way, there);
    }

    private static int lightAt(World world, Vec3d at, int kind) {
        int l = WorldRenderer.getLightmapCoordinates(world, BlockPos.ofFloored(at));
        return kind == SpindleEntity.MOON ? 0xF000F0 : Math.max(l & 0xFFFF, 0x70) | l & 0xFFFF0000;
    }

    /** The needle by itself, its point this way. */
    private void needle(MatrixStack matrices, VertexConsumerProvider to, Vec3d at, Vec3d way, int light) {
        ModelPart n = this.model.needle;
        float px = n.pivotX, py = n.pivotY, pz = n.pivotZ, pitch = n.pitch;
        matrices.push();
        matrices.translate(at.x, at.y, at.z);
        matrices.multiply(RotationAxis.NEGATIVE_Y.rotationDegrees((float)Math.toDegrees(Math.atan2(way.x, -way.z))));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees((float)Math.toDegrees(Math.atan2(way.y, Math.sqrt(way.x * way.x + way.z * way.z)))));
        n.setPivot(0.0F, 0.0F, 3.0F);
        n.pitch = 0.0F;
        n.visible = true;
        n.render(matrices, to.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN)), light, OverlayTexture.DEFAULT_UV);
        n.setPivot(px, py, pz);
        n.pitch = pitch;
        matrices.pop();
    }

    // ---- in the hand and in the pocket
    private static SpindleRenderer held;

    /** In a pocket too one sees how much thread is on it, and whom it has been told to mind. */
    static BuiltinItemRendererRegistry.DynamicItemRenderer inHand() {
        return (stack, mode, matrices, to, light, overlay) -> {
            if (held == null) {
                held = new SpindleRenderer(MinecraftClient.getInstance().getEntityModelLoader().getModelPart(SpindleModel.LAYER));
            }
            held.item(stack, mode, matrices, to, light, overlay);
        };
    }

    /** The models have been read anew. */
    static void forget() {
        held = null;
    }

    private void item(ItemStack stack, ModelTransformationMode mode, MatrixStack matrices, VertexConsumerProvider to, int light, int overlay) {
        NbtCompound n = BlockItem.getBlockEntityNbt(stack);
        List<int[]> thread = new ArrayList<>();
        int minds = 0, left = 0;
        if (n != null) {
            int[] t = n.getIntArray("Thread");
            for (int i = 0; i + 1 < t.length; i += 2) {
                thread.add(new int[]{t[i], t[i + 1]});
                left += t[i + 1];
            }
            minds = MathHelper.clamp(n.getInt("Minds"), 0, 3);
        }
        matrices.push();
        matrices.translate(0.5, 0.0, 0.5);
        this.body(matrices, to, light, overlay, thread, minds, left, 0.0F, 0.0F, 0.0F, 90.0F, 0.0F, true);
        if (!thread.isEmpty()) {
            Vec3d eye = eye(0.0F), off = new Vec3d(0.0, 16.6 / 16.0, -(CORE + thick(left)) / 16.0 * 0.9);
            Rope.draw(matrices, to.getBuffer(RenderLayer.getEntityCutoutNoCull(THREAD)), off, eye, 0.0, 0.0, 0.0F, thread.get(thread.size() - 1)[0], Rope.THICK * 0.8, light, light);
        }
        matrices.pop();
    }
}
