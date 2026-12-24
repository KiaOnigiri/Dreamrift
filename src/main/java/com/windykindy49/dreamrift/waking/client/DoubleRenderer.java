package com.windykindy49.dreamrift.waking.client;

import com.windykindy49.dreamrift.waking.WakingDoubleEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.feature.ElytraFeatureRenderer;
import net.minecraft.client.render.entity.feature.HeadFeatureRenderer;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

/** Somebody with one's own face, drawn as a player is drawn and as nothing else is: the skin of the one whose face it is, what they wear over it, what they hold, their name over the head. */
public final class DoubleRenderer extends LivingEntityRenderer<WakingDoubleEntity, PlayerEntityModel<WakingDoubleEntity>> {
    private final PlayerEntityModel<WakingDoubleEntity> wide, slim;

    public DoubleRenderer(EntityRendererFactory.Context context) {
        super(context, new PlayerEntityModel<>(context.getPart(EntityModelLayers.PLAYER), false), 0.5F);
        this.wide = this.model;
        this.slim = new PlayerEntityModel<>(context.getPart(EntityModelLayers.PLAYER_SLIM), true);
        this.addFeature(new ArmorFeatureRenderer<>(this, new BipedEntityModel<>(context.getPart(EntityModelLayers.PLAYER_INNER_ARMOR)), new BipedEntityModel<>(context.getPart(EntityModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager()));
        this.addFeature(new HeldItemFeatureRenderer<>(this, context.getHeldItemRenderer()));
        this.addFeature(new HeadFeatureRenderer<>(this, context.getModelLoader(), context.getHeldItemRenderer()));
        this.addFeature(new ElytraFeatureRenderer<>(this, context.getModelLoader()));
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
        m.jacket.visible = e.part(2);
        m.leftSleeve.visible = e.part(4);
        m.rightSleeve.visible = e.part(8);
        m.leftPants.visible = e.part(16);
        m.rightPants.visible = e.part(32);
        m.hat.visible = e.part(64);
        m.sneaking = e.isInSneakingPose();
        BipedEntityModel.ArmPose main = pose(e, Hand.MAIN_HAND), other = pose(e, Hand.OFF_HAND);
        if (main.isTwoHanded()) {
            other = e.getOffHandStack().isEmpty() ? BipedEntityModel.ArmPose.EMPTY : BipedEntityModel.ArmPose.ITEM;
        }
        boolean right = e.getMainArm() == Arm.RIGHT;
        m.rightArmPose = right ? main : other;
        m.leftArmPose = right ? other : main;
        super.render(e, yaw, delta, matrices, consumers, light);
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
