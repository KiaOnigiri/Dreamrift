package com.windykindy49.dreamrift.quiet.client;

import com.windykindy49.dreamrift.quiet.entity.ThoughtEntity;
import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

/** A tangle that rolls along, with its end trailing after it, by which it can be taken hold of; and the words it keeps going over come up out of it for a moment. */
final class ThoughtRenderer extends EntityRenderer<ThoughtEntity> {
    private static final Identifier SKIN = QuietRenderers.skin("thought"), THREAD = QuietRenderers.skin("thread");
    /** How many things there are to lie awake over. */
    private static final int WORDS = 16, OWN = 10;
    /** Its model is as large as the least of them is, so that on none a texel is finer than those of the game. */
    private static final float GRAIN = 1.75F;
    private final QuietModels.Thought model;

    ThoughtRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.model = new QuietModels.Thought(context.getPart(QuietRenderers.THOUGHT));
        this.shadowRadius = 0.0F;
    }

    @Override
    public Identifier getTexture(ThoughtEntity e) {
        return SKIN;
    }

    @Override
    public void render(ThoughtEntity e, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
        float big = Math.max(0.1F, MathHelper.lerp(delta, e.bigBefore, e.big)), rolled = MathHelper.lerp(delta, e.rolledBefore, e.rolled), t = e.age + delta;
        this.shadowRadius = big * 0.42F;
        Entity by = e.puller();
        double x = MathHelper.lerp(delta, e.lastRenderX, e.getX()), y = MathHelper.lerp(delta, e.lastRenderY, e.getY()), z = MathHelper.lerp(delta, e.lastRenderZ, e.getZ());
        Vec3d here = new Vec3d(x, y, z), eye = this.dispatcher.camera.getPos().subtract(here);
        double dx = MathHelper.cos(e.way), dz = MathHelper.sin(e.way);
        matrices.push();
        matrices.translate(0.0F, big * 0.5F, 0.0F);
        // it rolls the way it goes
        matrices.multiply(new org.joml.Quaternionf().rotationAxis(rolled, (float)dz, 0.0F, (float)-dx));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(e.getId() * 1.7F));
        matrices.scale(-big * GRAIN, -big * GRAIN, big * GRAIN);
        matrices.translate(0.0F, -1.0F, 0.0F);
        this.model.render(matrices, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN)), light, t, e.getId(), by != null ? MathHelper.sin(t * 1.4F) : 0.0F);
        matrices.pop();

        if (by != null) {
            // somebody has hold of it, and it runs out through their hands
            Vec3d hand = QuietRenderers.hand(this.dispatcher, by, delta).subtract(here), from = hand.subtract(0.0, big * 0.5, 0.0).normalize().multiply(big * 0.42).add(0.0, big * 0.5, 0.0);
            Vec3d[] at = new Vec3d[15];
            for (int n = 0; n < at.length; n++) {
                double f = n / (double)(at.length - 1), hang = Math.sin(f * Math.PI);
                at[n] = from.lerp(hand, f).add(Math.sin(t * 1.9 + f * 11.0) * 0.035 * hang, Math.sin(t * 2.3 + f * 9.0) * 0.045 * hang - 0.10 * hang, Math.cos(t * 1.7 + f * 10.0) * 0.035 * hang);
            }
            QuietRenderers.thread(consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(THREAD)), matrices.peek(), eye, at, 0.030F, 0.024F, 1.0F, 1.0F, light);
        } else {
            // its end: it trails after it along the floor, and curls
            Vec3d[] at = new Vec3d[17];
            for (int n = 0; n < at.length; n++) {
                double f = n / (double)(at.length - 1), far = big * 0.34 + f * (0.55 + big * 0.35), curl = Math.max(0.0, f - 0.62) / 0.38;
                double side = Math.sin(t * 0.16 + f * 7.0) * 0.13 * f + Math.sin(curl * 4.4) * 0.12, up = big * 0.5 * Math.pow(1.0 - f, 2.2) + 0.03 + Math.max(0.0, 1.0 - Math.cos(curl * 4.4)) * 0.085;
                at[n] = new Vec3d(-dx * (far - 0.16 * curl * curl) - dz * side, up, -dz * (far - 0.16 * curl * curl) + dx * side);
            }
            QuietRenderers.thread(consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(THREAD)), matrices.peek(), eye, at, 0.022F, 0.034F, 1.0F, 1.0F, Math.max(light, 0x700070));
        }
        this.words(e, big, t, eye, matrices, consumers);
        super.render(e, yaw, delta, matrices, consumers, light);
    }

    /** By one's own bed they are one's own: where one's things have been lying since one died, how many levels one has, and the gate. */
    private static Text own(int h) {
        net.minecraft.client.network.ClientPlayerEntity me = net.minecraft.client.MinecraftClient.getInstance().player;
        int n = h % (OWN + 2);
        if (n == OWN && me != null && me.getLastDeathPos().isPresent()) {
            net.minecraft.util.math.BlockPos at = me.getLastDeathPos().get().getPos();
            return Text.translatable("quiet.dreamrift.thought.own.died", at.getX(), at.getZ());
        }
        return n == OWN + 1 && me != null && me.experienceLevel > 0 ? Text.translatable("quiet.dreamrift.thought.own.levels", me.experienceLevel) : Text.translatable("quiet.dreamrift.thought.own." + h % OWN);
    }

    /** One after another, never two at once from the same thought: they come up, and are gone before one has quite read them. */
    private void words(ThoughtEntity e, float big, float t, Vec3d eye, MatrixStack matrices, VertexConsumerProvider consumers) {
        if (eye.lengthSquared() > 196.0) {
            return;
        }
        float every = 46.0F, own = t + e.getId() * 13.7F;
        int n = (int)(own / every);
        float f = own / every - n;
        if (f > 0.86F) {
            return;
        }
        f /= 0.86F;
        int h = (n * 7919 + e.getId() * 104729) & 0x7FFFFFFF, a = (int)(255.0F * MathHelper.clamp(Math.min(f / 0.18F, (1.0F - f) / 0.35F), 0.0F, 1.0F) * 0.92F);
        if (a < 12) {
            return;
        }
        TextRenderer font = this.getTextRenderer();
        int whose = QuietClient.ward() == null ? -1 : QuietClient.ward().kind();
        // (he who hears everything thinks of nothing else)
        Text word = whose == WardEntity.SELF && (h >> 13 & 3) != 0 ? own(h >> 15) : Text.translatable(whose == WardEntity.WARDEN ? "quiet.dreamrift.thought.warden." + h % 8 : "quiet.dreamrift.thought." + h % WORDS);
        float side = ((h >> 5 & 15) / 7.5F - 1.0F) * big * 0.5F, s = 0.0125F + 0.0065F * big;
        matrices.push();
        matrices.translate(0.0F, big * 0.75F + f * 0.55F, 0.0F);
        matrices.multiply(this.dispatcher.getRotation());
        matrices.translate(side, 0.0F, 0.0F);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(((h >> 9 & 15) / 7.5F - 1.0F) * 9.0F));
        matrices.scale(-s, -s, s);
        // written in the same ink, with moonlight behind it
        float w = -font.getWidth(word) / 2.0F;
        font.draw(word, w, -4.0F, a << 24 | 0x15121F, false, matrices.peek().getPositionMatrix(), consumers, TextRenderer.TextLayerType.POLYGON_OFFSET, (int)(a * 0.0F) << 24, 15728880);
        matrices.translate(0.0F, 0.0F, 0.02F);
        for (int k = 0; k < 4; k++) {
            font.draw(word, w + (k == 0 ? -1.0F : k == 1 ? 1.0F : 0.0F), -4.0F + (k == 2 ? -1.0F : k == 3 ? 1.0F : 0.0F), (int)(a * 0.72F) << 24 | 0xCFC8EE, false, matrices.peek().getPositionMatrix(), consumers, TextRenderer.TextLayerType.NORMAL, 0, 15728880);
        }
        matrices.pop();
    }
}
