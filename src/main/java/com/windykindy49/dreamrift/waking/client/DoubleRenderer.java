package com.windykindy49.dreamrift.waking.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.waking.WakingDoubleEntity;
import com.windykindy49.dreamrift.waking.WakingThings;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.feature.ElytraFeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.HeadFeatureRenderer;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

/** Somebody with one's own face, drawn as a player is drawn and as nothing else is: the skin of the one whose face it is, what they wear over it, what they hold, their name over the head. */
public final class DoubleRenderer extends LivingEntityRenderer<WakingDoubleEntity, PlayerEntityModel<WakingDoubleEntity>> {
    private final PlayerEntityModel<WakingDoubleEntity> wide, slim;

    public DoubleRenderer(EntityRendererFactory.Context context) {
        super(context, new Figure(context.getPart(EntityModelLayers.PLAYER), false), 0.5F);
        this.wide = this.model;
        this.slim = new Figure(context.getPart(EntityModelLayers.PLAYER_SLIM), true);
        this.addFeature(new Unpicked(this));
        this.addFeature(new ArmorFeatureRenderer<>(this, new BipedEntityModel<>(context.getPart(EntityModelLayers.PLAYER_INNER_ARMOR)), new BipedEntityModel<>(context.getPart(EntityModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager()));
        this.addFeature(new HeldItemFeatureRenderer<>(this, context.getHeldItemRenderer()));
        this.addFeature(new HeadFeatureRenderer<>(this, context.getModelLoader(), context.getHeldItemRenderer()));
        this.addFeature(new ElytraFeatureRenderer<>(this, context.getModelLoader()));
        this.addFeature(new Belt(this));
    }

    /** A man's figure; and one that can hold out its hand. */
    private static final class Figure extends PlayerEntityModel<WakingDoubleEntity> {
        Figure(ModelPart root, boolean slim) {
            super(root, slim);
        }

        @Override
        public void setAngles(WakingDoubleEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
            super.setAngles(e, limbAngle, limbDistance, age, headYaw, headPitch);
            if (e.holdsOut()) {
                ModelPart arm = e.getMainArm() == Arm.RIGHT ? this.leftArm : this.rightArm, sleeve = arm == this.leftArm ? this.leftSleeve : this.rightSleeve;
                arm.pitch = -1.32F + MathHelper.sin(age * 0.06F) * 0.03F;
                arm.yaw = arm == this.leftArm ? 0.12F : -0.12F;
                arm.roll = arm == this.leftArm ? -0.22F : 0.22F;
                sleeve.copyTransform(arm);
            }
        }
    }

    /** What he has given back of oneself: there is linen in its place, and the thread it was sewn on with. */
    private static final class Unpicked extends FeatureRenderer<WakingDoubleEntity, PlayerEntityModel<WakingDoubleEntity>> {
        private static final String[] WHAT = {"head", "chest", "legs", "feet", "", "", "mouth", "", "face"};

        Unpicked(DoubleRenderer of) {
            super(of);
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumerProvider consumers, int light, WakingDoubleEntity e, float limbAngle, float limbDistance, float delta, float age, float headYaw, float headPitch) {
            if (e.isInvisible()) {
                return;
            }
            for (int i = 0; i < WHAT.length; i++) {
                // (without a face there is no mouth to be sewn up)
                if (!e.lost(i) || i == 6 && e.lost(8) || i == 7) {
                    continue;
                }
                // the weapon goes with the hand that held it, and that is the other than one's own
                String what = i == 4 ? e.getMainArm() == Arm.RIGHT ? "arm_right" : "arm_left" : i == 5 ? e.getMainArm() == Arm.RIGHT ? "arm_left" : "arm_right" : WHAT[i];
                VertexConsumer v = consumers.getBuffer(RenderLayer.getArmorCutoutNoCull(Dreamrift.id("textures/entity/waking_unpicked/" + what + ".png")));
                this.getContextModel().render(matrices, v, light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
            }
        }
    }

    /** The key he has at his belt this morning: it hangs from it by its ring, behind his right hand, and swings as he goes. */
    private static final class Belt extends FeatureRenderer<WakingDoubleEntity, PlayerEntityModel<WakingDoubleEntity>> {
        Belt(DoubleRenderer of) {
            super(of);
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumerProvider consumers, int light, WakingDoubleEntity e, float limbAngle, float limbDistance, float delta, float age, float headYaw, float headPitch) {
            if (!e.hasKey() || e.isInvisible()) {
                return;
            }
            matrices.push();
            this.getContextModel().body.rotate(matrices);
            matrices.translate(-0.27F, 0.70F, 0.10F);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-78.0F));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.sin(limbAngle * 0.6662F) * 24.0F * limbDistance));
            matrices.translate(0.0F, 0.14F, 0.0F);
            matrices.scale(0.42F, -0.42F, 0.42F);
            MinecraftClient.getInstance().getItemRenderer().renderItem(new ItemStack(WakingThings.KEY), ModelTransformationMode.FIXED, light, OverlayTexture.DEFAULT_UV, matrices, consumers, e.getWorld(), 0);
            matrices.pop();
        }
    }

    /** Whose face it is. One that is nobody's in particular, as on a page of the book, has the face of whoever looks at it. */
    private static java.util.UUID whose(WakingDoubleEntity e) {
        MinecraftClient client = MinecraftClient.getInstance();
        return e.who() != null || client.player == null ? e.who() : client.player.getUuid();
    }

    private static PlayerListEntry entry(WakingDoubleEntity e) {
        MinecraftClient client = MinecraftClient.getInstance();
        return whose(e) == null || client.getNetworkHandler() == null ? null : client.getNetworkHandler().getPlayerListEntry(whose(e));
    }

    @Override
    public Identifier getTexture(WakingDoubleEntity e) {
        PlayerListEntry entry = entry(e);
        return entry != null ? entry.getSkinTexture() : whose(e) != null ? DefaultSkinHelper.getTexture(whose(e)) : DefaultSkinHelper.getTexture();
    }

    @Override
    public void render(WakingDoubleEntity e, float yaw, float delta, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
        PlayerListEntry entry = entry(e);
        String kind = entry != null ? entry.getModel() : whose(e) != null ? DefaultSkinHelper.getModel(whose(e)) : "default";
        this.model = kind.equals("slim") ? this.slim : this.wide;
        PlayerEntityModel<WakingDoubleEntity> m = this.model;
        m.setVisible(true);
        // (what lies over the skin goes first with whatever of it he has given back)
        boolean mainRight = e.getMainArm() == Arm.RIGHT;
        m.jacket.visible = e.part(2) && !e.lost(1);
        m.leftSleeve.visible = e.part(4) && !e.lost(mainRight ? 5 : 4);
        m.rightSleeve.visible = e.part(8) && !e.lost(mainRight ? 4 : 5);
        m.leftPants.visible = e.part(16) && !e.lost(2) && !e.lost(3);
        m.rightPants.visible = e.part(32) && !e.lost(2) && !e.lost(3);
        m.hat.visible = e.part(64) && !e.lost(0) && !e.lost(8);
        m.sneaking = e.isInSneakingPose();
        BipedEntityModel.ArmPose main = pose(e, Hand.MAIN_HAND), other = pose(e, Hand.OFF_HAND);
        if (main.isTwoHanded()) {
            other = e.getOffHandStack().isEmpty() ? BipedEntityModel.ArmPose.EMPTY : BipedEntityModel.ArmPose.ITEM;
        }
        boolean right = e.getMainArm() == Arm.RIGHT;
        m.rightArmPose = right ? main : other;
        m.leftArmPose = right ? other : main;
        super.render(e, yaw, delta, matrices, consumers, light);
        if (e.casting() != null) {
            this.line(e, delta, matrices, consumers, light);
        }
    }

    private static final Identifier FLOAT = new Identifier("textures/entity/fishing_hook.png");

    /** The float of his rod, where he has cast it, and the line to it, as anybody's is drawn. */
    private void line(WakingDoubleEntity e, float delta, MatrixStack matrices, VertexConsumerProvider consumers, int light) {
        Vec3d at = Vec3d.ofBottomCenter(e.casting()).add(0.0, 0.86 + MathHelper.sin((e.age + delta) * 0.09F) * 0.03, 0.0), here = e.getLerpedPos(delta), to = at.subtract(here);
        matrices.push();
        matrices.translate(to.x, to.y, to.z);
        matrices.push();
        matrices.scale(0.5F, 0.5F, 0.5F);
        matrices.multiply(this.dispatcher.getRotation());
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
        org.joml.Matrix4f p = matrices.peek().getPositionMatrix();
        org.joml.Matrix3f n = matrices.peek().getNormalMatrix();
        VertexConsumer v = consumers.getBuffer(RenderLayer.getEntityCutout(FLOAT));
        for (int k = 0; k < 4; k++) {
            float x = k == 1 || k == 2 ? 1.0F : 0.0F, y = k > 1 ? 1.0F : 0.0F;
            v.vertex(p, x - 0.5F, y - 0.5F, 0.0F).color(255, 255, 255, 255).texture(x, 1.0F - y).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(n, 0.0F, 1.0F, 0.0F).next();
        }
        matrices.pop();
        // the tip of the rod, before the hand he holds it in
        float turn = MathHelper.lerpAngleDegrees(delta, e.prevBodyYaw, e.bodyYaw) * 0.017453292F;
        double sin = MathHelper.sin(turn), cos = MathHelper.cos(turn), side = e.getMainArm() == Arm.RIGHT ? 0.35 : -0.35;
        float dx = (float)(here.x - cos * side - sin * 0.8 - at.x), dy = (float)(here.y + e.getStandingEyeHeight() - 0.45 - at.y) + 0.25F, dz = (float)(here.z - sin * side + cos * 0.8 - at.z);
        VertexConsumer thread = consumers.getBuffer(RenderLayer.getLineStrip());
        MatrixStack.Entry now = matrices.peek();
        for (int k = 0; k <= 16; k++) {
            float a = k / 16.0F, b = (k + 1) / 16.0F;
            float x = dx * a, y = dy * (a * a + a) * 0.5F + 0.12F, z = dz * a, nx = dx * b - x, ny = dy * (b * b + b) * 0.5F + 0.12F - y, nz = dz * b - z, l = MathHelper.sqrt(nx * nx + ny * ny + nz * nz);
            thread.vertex(now.getPositionMatrix(), x, y, z).color(0, 0, 0, 255).normal(now.getNormalMatrix(), nx / l, ny / l, nz / l).next();
        }
        matrices.pop();
    }

    /** While his line is out, what is at the end of it is to be seen as long as he is, or the other way about. */
    @Override
    public boolean shouldRender(WakingDoubleEntity e, net.minecraft.client.render.Frustum frustum, double x, double y, double z) {
        return super.shouldRender(e, frustum, x, y, z) || e.casting() != null && frustum.isVisible(new net.minecraft.util.math.Box(e.casting()).expand(0.5));
    }

    private static BipedEntityModel.ArmPose pose(WakingDoubleEntity e, Hand hand) {
        ItemStack stack = e.getStackInHand(hand);
        if (stack.isEmpty()) {
            return BipedEntityModel.ArmPose.EMPTY;
        }
        if (e.isUsingItem() && e.getActiveHand() == hand) {
            switch (stack.getUseAction()) {
                case BLOCK -> {
                    return BipedEntityModel.ArmPose.BLOCK;
                }
                case BOW -> {
                    return BipedEntityModel.ArmPose.BOW_AND_ARROW;
                }
                case SPEAR -> {
                    return BipedEntityModel.ArmPose.THROW_SPEAR;
                }
                case CROSSBOW -> {
                    return BipedEntityModel.ArmPose.CROSSBOW_CHARGE;
                }
                default -> {
                }
            }
        } else if (!e.handSwinging && stack.isOf(Items.CROSSBOW) && CrossbowItem.isCharged(stack)) {
            return BipedEntityModel.ArmPose.CROSSBOW_HOLD;
        }
        return BipedEntityModel.ArmPose.ITEM;
    }

    @Override
    public Vec3d getPositionOffset(WakingDoubleEntity e, float delta) {
        return e.isInSneakingPose() ? new Vec3d(0.0, -0.125, 0.0) : super.getPositionOffset(e, delta);
    }

    @Override
    protected void scale(WakingDoubleEntity e, MatrixStack matrices, float delta) {
        matrices.scale(0.9375F, 0.9375F, 0.9375F);
    }

    /** The name is over the head at all times, as another player's would be. */
    @Override
    protected boolean hasLabel(WakingDoubleEntity e) {
        double far = this.dispatcher.getSquaredDistanceToCamera(e), most = e.isSneaky() ? 32.0 : 64.0;
        return far < most * most && e.hasCustomName() && e.isCustomNameVisible() && MinecraftClient.isHudEnabled() && !e.isInvisible();
    }
}
