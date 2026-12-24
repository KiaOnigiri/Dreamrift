package com.windykindy49.dreamrift.client.wonder;

import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Wonders.Active;
import java.util.Random;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** How one of the wonders of a dream looks and sounds to whoever is in that dream. */
abstract class View {
    protected static final MinecraftClient CLIENT = MinecraftClient.getInstance();
    protected Active a;
    protected final Random chance;
    /** How many ticks it has been there. */
    protected int age;

    View(Active a) {
        this.a = a;
        this.chance = new Random(a.seed);
    }

    /** What a stage of the drawing has at hand: the eye is the middle of {@code matrices}, turned as the camera is. */
    record Pen(MatrixStack matrices, Matrix4f projection, VertexConsumerProvider.Immediate buffers, Vec3d eye, float delta) {
        /** Goes to a place of the world; {@code matrices().pop()} goes back. */
        void to(double x, double y, double z) {
            this.matrices.push();
            this.matrices.translate(x - this.eye.x, y - this.eye.y, z - this.eye.z);
        }

        void to(Vec3d p) {
            this.to(p.x, p.y, p.z);
        }
    }

    /** The server has said something new of it. */
    void told(Active now) {
        this.a = now;
    }

    void tick(ClientWorld world, ClientPlayerEntity player) {
    }

    /** Drawn behind everything: what is far off and great. */
    void sky(Pen pen) {
    }

    /** Drawn among the things of the world. */
    void world(Pen pen) {
    }

    /** Drawn over the things of the world: what is of light, or can be seen through. */
    void light(Pen pen) {
    }

    /** Where one has to look to see it, or null while there is nothing to see. */
    Vec3d where(float delta) {
        return null;
    }

    /** How wide it is to the eye that looks at {@link #where}, in degrees to each side; and from how near it can be made out. */
    float width() {
        return 9.0F;
    }

    double reach() {
        return 1000.0;
    }

    /** For how long it has to be looked at to be noticed, in ticks. */
    int gaze() {
        return 30;
    }

    void close() {
    }

    /** For whoever stages pictures: so many ticks go by for it at once. */
    void hurry(int ticks) {
    }

    /** It has been noticed. */
    void met() {
    }

    /** Whether something of it is drawn into the sky, though it is none of the great ones. */
    boolean far() {
        return false;
    }

    /** How long this dream has had it, in ticks: the same for everyone who is there. */
    protected long time() {
        return CLIENT.world == null ? 0L : CLIENT.world.getTime() - this.a.data.getLong("t0");
    }

    // ---- small helps

    protected static Vec3d middle(BlockPos p) {
        return new Vec3d(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
    }

    /** The middle of the dream this wonder is of. */
    protected Vec3d heart() {
        int plot = Math.floorDiv(this.a.at.getX() - 8 + DreamWorld.PLOT / 2, DreamWorld.PLOT);
        return Vec3d.ofBottomCenter(DreamWorld.origin(plot));
    }

    protected static float smooth(float x) {
        x = Math.max(0.0F, Math.min(1.0F, x));
        return x * x * (3.0F - 2.0F * x);
    }

    protected static float smooth(double from, double to, double x) {
        return smooth((float)((x - from) / (to - from)));
    }
}
