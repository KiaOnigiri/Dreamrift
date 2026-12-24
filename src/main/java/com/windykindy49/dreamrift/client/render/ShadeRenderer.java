package com.windykindy49.dreamrift.client.render;

import com.windykindy49.dreamrift.entity.ShadeEntity;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.texture.MissingSprite;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/**
 * A shade has no shape of its own. It is drawn as the creature it stands for, a size too large and with nearly all the light taken out of it,
 * so what walks the dream is that creature's outline in dark violet.
 */
public class ShadeRenderer extends EntityRenderer<ShadeEntity> {
    public static final float SIZE = 1.25F;
    private final Map<ShadeEntity, Entity> shapes = new WeakHashMap<>();

    public ShadeRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.shadowRadius = 0.5F;
        this.shadowOpacity = 0.6F;
    }

    @Override
    public Identifier getTexture(ShadeEntity entity) {
        return MissingSprite.getMissingSpriteId();
    }

    private Entity shape(ShadeEntity shade) {
        Entity shape = this.shapes.get(shade);
        EntityType<?> want = shade.getSource();
        if (shape == null || shape.getType() != want) {
            shape = want.create(shade.getWorld());
            if (shape == null) {
                shape = EntityType.ZOMBIE.create(shade.getWorld());
            }
            this.shapes.put(shade, shape);
        }
        return shape;
    }

    @Override
    public void render(ShadeEntity shade, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        Entity shape = this.shape(shade);
        if (shape == null) {
            return;
        }
        shape.age = shade.age;
        shape.setPos(shade.getX(), shade.getY(), shade.getZ());
        shape.prevX = shade.prevX;
        shape.prevY = shade.prevY;
        shape.prevZ = shade.prevZ;
        shape.setYaw(shade.getYaw());
        shape.prevYaw = shade.prevYaw;
        shape.setPitch(shade.getPitch());
        shape.prevPitch = shade.prevPitch;
        if (shape instanceof LivingEntity living) {
            living.bodyYaw = shade.bodyYaw;
            living.prevBodyYaw = shade.prevBodyYaw;
            living.headYaw = shade.headYaw;
            living.prevHeadYaw = shade.prevHeadYaw;
            living.handSwingProgress = shade.handSwingProgress;
            living.lastHandSwingProgress = shade.lastHandSwingProgress;
            living.hurtTime = shade.hurtTime;
            living.deathTime = shade.deathTime;
            living.limbAnimator.setSpeed(shade.limbAnimator.getSpeed());
            if (shape.getId() != shade.age) {
                // once a tick the borrowed shape takes a step with its owner
                shape.setId(shade.age);
                living.limbAnimator.updateLimbs(shade.limbAnimator.getSpeed(), 1.0F);
            }
        }
        float waver = 1.0F + MathHelper.sin((shade.age + tickDelta) * 0.15F) * 0.02F;
        matrices.push();
        matrices.scale(SIZE * waver, SIZE / waver, SIZE * waver);
        VertexConsumerProvider dark = layer -> new Dark(vertexConsumers.getBuffer(layer));
        this.dispatcher.getRenderer(shape).render(shape, yaw, tickDelta, matrices, dark, 0x00F000F0 & light | 0x00400040);
        matrices.pop();
    }

    /** Lets a model through with its colours crushed to a dark violet. */
    private static final class Dark implements VertexConsumer {
        private final VertexConsumer to;

        Dark(VertexConsumer to) {
            this.to = to;
        }

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            this.to.vertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            this.to.color(red * 66 / 255, green * 40 / 255, blue * 104 / 255, alpha);
            return this;
        }

        @Override
        public VertexConsumer texture(float u, float v) {
            this.to.texture(u, v);
            return this;
        }

        @Override
        public VertexConsumer overlay(int u, int v) {
            this.to.overlay(u, v);
            return this;
        }

        @Override
        public VertexConsumer light(int u, int v) {
            this.to.light(u, v);
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            this.to.normal(x, y, z);
            return this;
        }

        @Override
        public void next() {
            this.to.next();
        }

        @Override
        public void fixedColor(int red, int green, int blue, int alpha) {
            this.to.fixedColor(red * 66 / 255, green * 40 / 255, blue * 104 / 255, alpha);
        }

        @Override
        public void unfixColor() {
            this.to.unfixColor();
        }
    }
}
