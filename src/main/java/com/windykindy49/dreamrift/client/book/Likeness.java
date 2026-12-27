package com.windykindy49.dreamrift.client.book;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.entity.Foe;
import com.windykindy49.dreamrift.entity.CompanionEntity;
import com.windykindy49.dreamrift.entity.SkyWhaleEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * How large a creature comes out in a picture of it: the edges of all that is drawn, in blocks, while it looks at the reader. A page needs them to
 * hang each in the middle of its place, for a moth, a whale and a guest in a chair have their feet, or what passes for them, each at a height of its own.
 */
public record Likeness(float left, float right, float low, float high, float back, float front) {
    /** What is thought of one that could not be measured: a person. */
    private static final Likeness SOMEBODY = new Likeness(-0.5F, 0.5F, 0.0F, 1.9F, -0.25F, 0.25F);

    public float wide() {
        return Math.max(0.05F, this.right - this.left);
    }

    public float tall() {
        return Math.max(0.05F, this.high - this.low);
    }

    public float deep() {
        return Math.max(0.05F, this.front - this.back);
    }

    /** The middle of it, when it has turned about so much (in degrees) from where it was measured. */
    public Vector3f middle(float turned) {
        return new Vector3f((this.left + this.right) / 2.0F, (this.low + this.high) / 2.0F, (this.back + this.front) / 2.0F).rotateY(-turned * (float)(Math.PI / 180.0));
    }

    /** Between this and another, for one that is changing. */
    public Likeness towards(Likeness other, float by) {
        return new Likeness(this.left + (other.left - this.left) * by, this.right + (other.right - this.right) * by, this.low + (other.low - this.low) * by, this.high + (other.high - this.high) * by,
            this.back + (other.back - this.back) * by, this.front + (other.front - this.front) * by);
    }

    /** It looks at the reader, its body turned aside by so many degrees and its head by as many more, and its eyes lowered by so many. */
    static void face(Entity e, float turned, float lowered) {
        float body = 180.0F + turned;
        e.setYaw(body);
        e.setPitch(-lowered);
        if (e instanceof LivingEntity living) {
            living.setYaw(body + turned);
            living.bodyYaw = living.prevBodyYaw = body;
            living.headYaw = living.prevHeadYaw = body + turned;
        } else if (e instanceof CompanionEntity companion) {
            // (a little from the side; and a whale, be it ever so small, is all forehead from anywhere else)
            companion.heading = companion.prevHeading = body + (companion.getKind() == CompanionEntity.CALF ? -64.0F : 25.0F);
        } else if (e instanceof SkyWhaleEntity whale) {
            whale.setYaw(body - 64.0F);
            whale.prevSwimYaw = whale.getYaw();
        }
        e.prevYaw = e.getYaw();
        e.prevPitch = e.getPitch();
    }

    /** The edges of a creature through a second or so of its life: wings that go up and down have their room both ways. */
    public static Likeness of(Entity e) {
        EntityRenderDispatcher all = MinecraftClient.getInstance().getEntityRenderDispatcher();
        Rule rule = new Rule();
        int age = e.age;
        try {
            face(e, 0.0F, 0.0F);
            all.setRotation(new Quaternionf());
            all.setRenderShadows(false);
            for (int i = 0; i < 6; i++) {
                e.age = age + i * 4;
                all.render(e, 0.0, 0.0, 0.0, e.getYaw(), 0.0F, new MatrixStack(), rule, 0xF000F0);
            }
        } catch (RuntimeException broken) {
            Dreamrift.LOG.warn("Dreamrift: no picture could be measured of {}", e.getType(), broken);
            return SOMEBODY;
        } finally {
            e.age = age;
            all.setRenderShadows(true);
        }
        return rule.read();
    }

    /** The two looks of one that is a thing by light and something else in the dark: the first of them by light. */
    public static Likeness[] both(Foe foe) {
        foe.pictured(false);
        Likeness[] out = new Likeness[2];
        for (int i = 0; i < 2; i++) {
            foe.up = foe.upWas = i;
            out[i] = of(foe);
        }
        return out;
    }

    /** What is drawn into it is not drawn, only measured. A glow around a thing does not count, unless there is nothing but glow. */
    private static final class Rule implements VertexConsumerProvider, VertexConsumer {
        private final float[] solid = {Float.MAX_VALUE, -Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE}, any = this.solid.clone();
        private float x, y, z;
        private int alpha = 255;

        private void take(float[] edges) {
            edges[0] = Math.min(edges[0], this.x);
            edges[1] = Math.max(edges[1], this.x);
            edges[2] = Math.min(edges[2], this.y);
            edges[3] = Math.max(edges[3], this.y);
            edges[4] = Math.min(edges[4], this.z);
            edges[5] = Math.max(edges[5], this.z);
        }

        private Likeness read() {
            float[] e = this.solid[0] <= this.solid[1] ? this.solid : this.any;
            return e[0] <= e[1] ? new Likeness(e[0], e[1], e[2], e[3], e[4], e[5]) : SOMEBODY;
        }

        @Override
        public VertexConsumer getBuffer(RenderLayer layer) {
            return this;
        }

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            this.x = (float)x;
            this.y = (float)y;
            this.z = (float)z;
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            this.alpha = alpha;
            return this;
        }

        @Override
        public VertexConsumer texture(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer overlay(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer light(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            return this;
        }

        @Override
        public void next() {
            this.take(this.any);
            if (this.alpha > 250) {
                this.take(this.solid);
            }
        }

        @Override
        public void fixedColor(int red, int green, int blue, int alpha) {
        }

        @Override
        public void unfixColor() {
        }
    }
}
