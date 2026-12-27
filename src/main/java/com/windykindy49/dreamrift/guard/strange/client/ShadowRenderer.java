package com.windykindy49.dreamrift.guard.strange.client;

import com.mojang.authlib.GameProfile;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.guard.strange.PinnedShadowEntity;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

/**
 * A pinned shadow. It is the outline of whoever it belongs to, and it has no depth: lying it is on the floor like any other, standing it is a sheet that is turned as they are, and seen from the side a line. All
 * of it is black, but for a seam of violet round it, by which it is found in the dark.
 */
final class ShadowRenderer extends EntityRenderer<PinnedShadowEntity> {
    static final EntityModelLayer LAYER = new EntityModelLayer(Dreamrift.id("shadow_pin"), "main");
    private static final Identifier SKIN = Dreamrift.id("textures/entity/guard/shadow_pin.png");
    private static final int FULL = 0xF000F0;
    /** How deep it is, of what its owner is. */
    private static final float DEEP = 0.045F;
    private final Map<PinnedShadowEntity, Likeness> all = new WeakHashMap<>();
    private final ModelPart pin;

    ShadowRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
        this.pin = context.getPart(LAYER);
    }

    static TexturedModelData texturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData pin = root.addChild("pin", ModelPartBuilder.create().uv(0, 0).cuboid(-0.5F, -8.0F, -0.5F, 1.0F, 9.0F, 1.0F, new Dilation(-0.22F)), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.24F, 0.0F, 0.16F));
        pin.addChild("collar", ModelPartBuilder.create().uv(4, 6).cuboid(-1.0F, -8.4F, -1.0F, 2.0F, 1.0F, 2.0F, new Dilation(-0.25F)), ModelTransform.NONE);
        pin.addChild("head", ModelPartBuilder.create().uv(4, 0).cuboid(-1.5F, -11.0F, -1.5F, 3.0F, 3.0F, 3.0F, new Dilation(-0.15F)), ModelTransform.NONE);
        return TexturedModelData.of(data, 16, 16);
    }

    @Override
    public Identifier getTexture(PinnedShadowEntity e) {
        return SKIN;
    }

    private Likeness of(PinnedShadowEntity e, ClientWorld world) {
        Likeness l = this.all.get(e);
        if (l == null || l.getWorld() != world || !l.getUuid().equals(e.owner())) {
            MinecraftClient client = MinecraftClient.getInstance();
            PlayerListEntry known = client.getNetworkHandler() == null ? null : client.getNetworkHandler().getPlayerListEntry(e.owner());
            l = new Likeness(world, known != null ? known.getProfile() : new GameProfile(e.owner(), "shadow"));
            l.turned(e.getYaw());
            this.all.put(e, l);
        }
        if (l.age != e.age || e.onPage()) {
            l.as(e);
        }
        if (e.onPage()) {
            l.turned(e.getYaw());
        }
        return l;
    }

    @Override
    public void render(PinnedShadowEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider consumers, int light) {
        float shown = MathHelper.lerp(delta, e.wasShown, e.shown);
        if (e.going() != PinnedShadowEntity.WIPED && (e.going() == PinnedShadowEntity.STAYS || shown > 0.5F)) {
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-e.laid()));
            m.scale(1.0F, -1.0F, -1.0F);
            this.pin.render(m, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(SKIN)), light, OverlayTexture.DEFAULT_UV);
            m.pop();
        }
        if (shown <= 0.01F || e.owner() == null || !(e.getWorld() instanceof ClientWorld world)) {
            return;
        }
        Likeness l = this.of(e, world);
        l.setPos(e.getX(), e.getY(), e.getZ());
        float swing = e.swing + delta;
        l.handSwinging = swing < 6.0F;
        l.handSwingProgress = l.lastHandSwingProgress = swing < 6.0F ? swing / 6.0F : 0.0F;
        l.preferredHand = Hand.MAIN_HAND;
        float rise = MathHelper.lerp(delta, e.wasRise, e.rise);
        rise = rise * rise * (3.0F - 2.0F * rise);
        float body = MathHelper.lerpAngleDegrees(delta, l.prevBodyYaw, l.bodyYaw), plane = e.laid() + MathHelper.wrapDegrees(body - e.laid()) * rise;
        // standing it breathes a little, as a flame's shadow does
        float sway = rise * MathHelper.sin((e.age + delta) * 0.11F) * 1.6F;
        Vec3d off = e.lunge;
        if (e.going() == PinnedShadowEntity.BACK) {
            // it slides away over the floor
            double a = Math.toRadians(e.laid());
            off = new Vec3d(-Math.sin(a), 0.0, Math.cos(a)).multiply((1.0 - shown) * 1.8);
        }
        m.push();
        m.translate(off.x, 0.022 + e.hop() * rise, off.z);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-plane));
        m.multiply(RotationAxis.POSITIVE_X.rotationDegrees((1.0F - rise) * 89.0F + sway));
        if (rise < 1.0F) {
            // on the floor it is drawn out a little, like the shadow of somebody with a low light behind them; and a jump takes it off the feet
            m.scale(1.0F, 1.0F + 0.16F * (1.0F - rise), 1.0F);
            m.translate(0.0F, e.hop() * (1.0F - rise) * 0.6F, 0.0F);
        }
        boolean wiped = e.going() == PinnedShadowEntity.WIPED;
        this.sheet(l, delta, m, consumers, plane, DEEP, 1.0F, wiped ? 0.35F * (1.0F - shown) : 0.028F, wiped ? 0.32F * (1.0F - shown) : 0.020F, wiped ? 0.38F * (1.0F - shown) : 0.052F, (0.90F + 0.08F * rise) * shown, -1);
        // the seam: the same a little larger and thinner, so that only its edge looks out
        float seam = (0.20F + 0.40F * rise) * shown;
        if (wiped) {
            this.sheet(l, delta, m, consumers, plane, DEEP * 0.3F, 1.06F + 0.30F * (1.0F - shown), 1.0F, 0.95F, 0.82F, Math.min(1.0F, shown * 1.2F), FULL);
        } else if (seam > 0.02F) {
            this.sheet(l, delta, m, consumers, plane, DEEP * 0.3F, 1.045F, 0.46F, 0.30F, 0.92F, seam, FULL);
        }
        m.pop();
    }

    /** One sheet with their outline; the matrices stand in its plane. */
    private void sheet(Likeness l, float delta, MatrixStack m, VertexConsumerProvider consumers, float plane, float deep, float larger, float r, float g, float b, float a, int light) {
        m.push();
        if (larger != 1.0F) {
            m.translate(0.0F, 0.95F, 0.0F);
            m.scale(larger, larger, 1.0F);
            m.translate(0.0F, -0.95F, 0.0F);
        }
        m.scale(1.0F, 1.0F, deep);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(plane));
        if (l.isInSneakingPose()) {
            m.translate(0.0, -0.125, 0.0);
        }
        EntityRenderer<? super AbstractClientPlayerEntity> by = this.dispatcher.getRenderer((AbstractClientPlayerEntity)l);
        by.render(l, l.headYaw, delta, m, new Blackened(consumers, r, g, b, a, light), 0);
        m.pop();
    }
}
